package com.mychen.learnharness.review

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonPrimitive
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Serializes `stability`/`difficulty` exactly like JavaScript's
 * `JSON.stringify` for the FSRS value range: a whole-valued Double loses the
 * `.0` (`0`, `1`, `36500`). kotlinx.serialization's default Double serializer
 * would emit `0.0` / `1.0`, so a new card (stability/difficulty 0) or a card
 * whose difficulty reached the 1.0 clamp would no longer be byte-identical to
 * the desktop payload, and `SyncHashing.canonicalJson` would hash a different
 * numeric token.
 *
 * FSRS keeps these values `round8`-quantized and clamped to [0.001, 36500]
 * (stability) or [1, 10] (difficulty), so JS never switches to exponent
 * notation and Java's shortest round-trip `Double.toString` matches JS for the
 * fractional case. Whole-valued doubles are written as integer JSON numbers.
 */
internal object JsNumberSerializer : KSerializer<Double> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.mychen.learnharness.review.JsNumber", PrimitiveKind.DOUBLE)

    override fun serialize(encoder: Encoder, value: Double) {
        if (encoder is JsonEncoder) {
            encoder.encodeJsonElement(jsNumber(value))
        } else {
            encoder.encodeDouble(value)
        }
    }

    override fun deserialize(decoder: Decoder): Double = decoder.decodeDouble()

    private fun jsNumber(value: Double): JsonPrimitive {
        // Includes -0.0 -> 0, matching JSON.stringify(-0) === "0".
        if (value.isFinite() && value == value.toLong().toDouble()) {
            return JsonPrimitive(value.toLong())
        }
        return JsonPrimitive(value)
    }
}

/**
 * FSRS-6 daily-granularity scheduler core for the review feature (SPEC §2.3).
 *
 * Selectively adapted from ts-fsrs 5.2.3 (FSRS-6) with the 5.3.1 (PR #315)
 * learning-step fix, MIT, Open Spaced Repetition. See FSRS-LICENSE.txt
 * (`app/src/main/assets/licenses/FSRS-LICENSE.txt`). The weights, formulas,
 * clamping, `round8` precision and reference interval ordering are copied from
 * the desktop port (`src/review/fsrs.ts`), which in turn mirrors the bundled
 * Flashcards scheduler (`plugins/flashcards/src/scheduler.cjs`).
 *
 * Scheduling parameters are fixed to:
 *
 *   retention = 0.9, learningSteps = [], relearningSteps = [], dayStart = 0
 *
 * Empty learning/relearning steps mean every grade graduates to a whole-day
 * review interval (`state = 2`) and `dueDay` is always emitted. A new card
 * rated Again/Hard/Good/Easy is scheduled 1/1/2/8 days out.
 *
 * Calendar semantics: `dueDay` is a local civil date (`YYYY-MM-DD`), `due` is
 * the local 00:00 epoch-ms of that date, `last_review` is an epoch-ms instant.
 * Both ends are locked field-for-field by the shared vectors
 * `review-fsrs-vectors.json`; vector inputs are local wall-clock date-times so
 * they do not depend on the device timezone.
 *
 * Wire compatibility (SPEC §2.3): integer fields are `Int` (not `Double`) so
 * kotlinx.serialization emits `0` / `2` exactly like the desktop
 * `JSON.stringify`, and `due`/`last_review` are epoch-millisecond `Long`s.
 * `stability`/`difficulty` use [JsNumberSerializer] so whole-valued doubles
 * encode as `0` / `1` / `36500` like JS instead of `0.0` / `1.0`.
 * Every field has a default so `FsrsCard()` / `copy(...)` are convenient, so
 * **serialize with `Json { encodeDefaults = true; ignoreUnknownKeys = true }`**
 * (the app's store convention): otherwise zero-valued defaults such as
 * `elapsed_days = 0`, `learning_steps = 0` or a null `last_review` would be
 * dropped from the payload and the two ends would stop being byte-identical.
 */
@Serializable
data class FsrsCard(
    val due: Long = 0L,
    @Serializable(with = JsNumberSerializer::class)
    val stability: Double = 0.0,
    @Serializable(with = JsNumberSerializer::class)
    val difficulty: Double = 0.0,
    val elapsed_days: Int = 0,
    val scheduled_days: Int = 0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val learning_steps: Int = 0,
    val state: Int = 0,
    val last_review: Long? = null,
    /** Local civil due date (`YYYY-MM-DD`); produced by `createCard` and `rate`. */
    val dueDay: String? = null,
)

object Fsrs {

    /** Fixed scheduling parameters (SPEC §2.3). Exposed so tests can lock them. */
    const val RETENTION: Double = 0.9
    val LEARNING_STEPS: List<Int> = emptyList()
    val RELEARNING_STEPS: List<Int> = emptyList()
    const val DAY_START: Int = 0

    /** FSRS-6 default weights, identical to the desktop core. */
    val WEIGHTS: List<Double> = listOf(
        0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001, 1.8722, 0.1666,
        0.796, 1.4835, 0.0614, 0.2629, 1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658,
        0.1542,
    )

    private const val OUT_OF_RANGE = "Resulting date is outside 0000-01-01..9999-12-31"

    private val W: DoubleArray = WEIGHTS.toDoubleArray()
    private val DECAY: Double = -W[20]
    private val FACTOR: Double = round8(exp(DECAY.pow(-1.0) * ln(0.9)) - 1.0)

    // `settingsFor()` in the reference scheduler: retention 0.9 yields modifier 1.
    private val MODIFIER: Double = round8((RETENTION.pow(1.0 / DECAY) - 1.0) / FACTOR)

    private val LOCAL_DATE_PATTERN = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    // ---------------------------------------------------------------------
    // Local civil-date helpers (dayStart = 0; independent of DST details)
    // ---------------------------------------------------------------------

    /** Strictly parse a local civil date (`YYYY-MM-DD`); rejects rollover dates. */
    private fun parseLocalDate(date: String): LocalDate {
        if (!LOCAL_DATE_PATTERN.matches(date)) {
            throw IllegalArgumentException("Expected a YYYY-MM-DD local date")
        }
        return try {
            LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (error: DateTimeParseException) {
            throw IllegalArgumentException("Invalid local date: $date", error)
        }
    }

    private fun localDay(epochMs: Long): LocalDate =
        Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).toLocalDate()

    /** Whole civil-day index; `elapsed_days` is the difference of two indices. */
    private fun ordinal(epochMs: Long): Long = localDay(epochMs).toEpochDay()

    /** Local midnight of the civil day `days` after the day containing `nowMs`. */
    private fun reviewDue(nowMs: Long, days: Int): Long {
        val dueDate = localDay(nowMs).plusDays(days.toLong())
        return dueDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    /**
     * Local civil date of an epoch-ms instant (`YYYY-MM-DD`, dayStart 0).
     * This is the local calendar day, not a UTC day.
     */
    fun studyDay(nowMs: Long): String = localDay(nowMs).toString()

    /** Epoch ms of local 00:00 on a local civil date (`YYYY-MM-DD`). */
    fun localMidnight(date: String): Long =
        parseLocalDate(date).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    /**
     * Pure civil-date arithmetic: add [days] to [date] (`YYYY-MM-DD`) using the
     * proleptic Gregorian calendar, independent of timezone/DST.
     */
    fun addDays(date: String, days: Int): String {
        val start = parseLocalDate(date)
        val result = try {
            start.plusDays(days.toLong())
        } catch (error: DateTimeException) {
            throw IllegalArgumentException(OUT_OF_RANGE, error)
        }
        if (result.year < 0 || result.year > 9999) {
            throw IllegalArgumentException(OUT_OF_RANGE)
        }
        return result.toString()
    }

    // ---------------------------------------------------------------------
    // FSRS-6 formulas (copied from the desktop/reference implementation)
    // ---------------------------------------------------------------------

    private fun round8(value: Double): Double =
        BigDecimal(value).setScale(8, RoundingMode.HALF_UP).toDouble()

    private fun clamp(value: Double, min: Double, max: Double): Double =
        min(max(value, min), max)

    private fun initDifficulty(rating: Int): Double =
        round8(W[4] - exp((rating - 1) * W[5]) + 1.0)

    private fun nextDifficulty(difficulty: Double, rating: Int): Double {
        val delta = round8(-W[6] * (rating - 3) * (10.0 - difficulty) / 9.0)
        return clamp(round8(W[7] * initDifficulty(4) + (1.0 - W[7]) * (difficulty + delta)), 1.0, 10.0)
    }

    // Used only for legacy cards still in a sub-day state (1/3); the review
    // feature never produces those states because its step lists are empty.
    private fun shortStability(stability: Double, rating: Int): Double {
        val increase = stability.pow(-W[19]) * exp(W[17] * (rating - 3 + W[18]))
        return round8(clamp(stability * (if (rating >= 3) max(increase, 1.0) else increase), 0.001, 36500.0))
    }

    private fun reviewStability(card: FsrsCard, rating: Int, elapsed: Int): Double {
        val d = card.difficulty
        val s = card.stability
        val r = round8((1.0 + FACTOR * elapsed / s).pow(DECAY))
        if (rating == 1) {
            val forgotten = round8(
                clamp(
                    W[11] * d.pow(-W[12]) * ((s + 1.0).pow(W[13]) - 1.0) * exp((1.0 - r) * W[14]),
                    0.001,
                    36500.0,
                ),
            )
            return clamp(round8(s / exp(W[17] * W[18])), 0.001, forgotten)
        }
        val hard = if (rating == 2) W[15] else 1.0
        val easy = if (rating == 4) W[16] else 1.0
        return round8(
            clamp(
                s * (1.0 + exp(W[8]) * (11.0 - d) * s.pow(-W[9]) * (exp((1.0 - r) * W[10]) - 1.0) * hard * easy),
                0.001,
                36500.0,
            ),
        )
    }

    /** Whole-day interval from stability; `modifier` is 1 at retention 0.9. */
    private fun interval(stability: Double): Int =
        clamp(Math.round(stability * MODIFIER).toDouble(), 1.0, 36500.0).toInt()

    // ---------------------------------------------------------------------
    // Public API (SPEC §2.3 canonical names)
    // ---------------------------------------------------------------------

    /**
     * Initial new card for a queue day: `state = 0`, all counters zero,
     * `last_review = null`, `due` = local midnight of [dueDay] (also stored as
     * `dueDay`). [nowMs] is accepted for API symmetry with the desktop
     * scheduler but does not change the initial card: a new item's first due
     * day comes from the queue schedule, not from the current clock.
     */
    @Suppress("UNUSED_PARAMETER")
    fun createCard(dueDay: String, nowMs: Long? = null): FsrsCard {
        val due = localMidnight(dueDay)
        return FsrsCard(due = due, dueDay = dueDay)
    }

    /**
     * Grade a card with FSRS-6 ([rating] 1 Again / 2 Hard / 3 Good / 4 Easy) at
     * [nowMs]. Returns a new card (the input is immutable and never changed).
     * Output always carries `dueDay` and `last_review = nowMs`; with empty
     * steps it is always `state = 2, learning_steps = 0, scheduled_days >= 1`.
     */
    fun rate(card: FsrsCard, rating: Int, nowMs: Long): FsrsCard {
        require(rating in 1..4) { "rating must be 1–4" }
        require(card.state in 0..3) { "Invalid schedule state" }

        // The reference scheduler clamps stale learning-step indexes when step
        // lists were shortened. Both lists are fixed empty here, so there is no
        // step bookkeeping and no outstanding sub-day due to move.
        val elapsed = if (card.state == 0 || card.last_review == null) {
            0
        } else {
            max(0L, ordinal(nowMs) - ordinal(card.last_review))
                .coerceAtMost(Int.MAX_VALUE.toLong())
                .toInt()
        }
        var next = card.copy(
            elapsed_days = elapsed,
            reps = card.reps + 1,
            last_review = nowMs,
        )

        if (card.state == 0) {
            // New card: initial stability/difficulty from the rating (W[0..5]).
            next = next.copy(
                stability = max(W[rating - 1], 0.1),
                difficulty = clamp(initDifficulty(rating), 1.0, 10.0),
            )
        } else {
            next = next.copy(
                difficulty = nextDifficulty(card.difficulty, rating),
                stability = if (card.state == 2) {
                    reviewStability(card, rating, elapsed)
                } else {
                    shortStability(card.stability, rating)
                },
            )
        }

        if (card.state != 2 || rating == 1) {
            if (card.state == 2) next = next.copy(lapses = next.lapses + 1)
            // `applySteps()` with empty steps always takes the graduation
            // branch: state 2, no learning steps, whole-day interval from the
            // new stability.
            val scheduled = interval(next.stability)
            next = next.copy(
                learning_steps = 0,
                state = 2,
                scheduled_days = scheduled,
                due = reviewDue(nowMs, scheduled),
            )
        } else {
            // Compute all passing intervals together to preserve the reference
            // ordering (hard < good < easy) after the 36500-day clamp.
            val hard = min(
                interval(reviewStability(card, 2, elapsed)),
                interval(reviewStability(card, 3, elapsed)),
            )
            val good = max(interval(reviewStability(card, 3, elapsed)), hard + 1)
            val easy = max(interval(reviewStability(card, 4, elapsed)), good + 1)
            val scheduled = when (rating) {
                2 -> hard
                3 -> good
                else -> easy
            }
            next = next.copy(
                scheduled_days = scheduled,
                state = 2,
                learning_steps = 0,
                due = reviewDue(nowMs, scheduled),
            )
        }

        // Empty steps always graduate to state 2, so a logical dueDay is always
        // emitted. `scheduled_days` is at least 1 by construction (interval
        // clamp plus the hard/good/easy ordering above).
        return next.copy(dueDay = studyDay(next.due))
    }

    /**
     * Preview the four rating outcomes at [nowMs] without touching the card,
     * for the self-rating dialog's “next: YYYY-MM-DD”. Keys are 1..4 in order;
     * each value is exactly what [rate] would return.
     */
    fun preview(card: FsrsCard, nowMs: Long): Map<Int, FsrsCard> = mapOf(
        1 to rate(card, 1, nowMs),
        2 to rate(card, 2, nowMs),
        3 to rate(card, 3, nowMs),
        4 to rate(card, 4, nowMs),
    )

    /**
     * Whether a card is due on local civil date [today]: the logical `dueDay`
     * wins over the stored epoch, falling back to `studyDay(due)` when
     * `dueDay` is absent. Both dates are validated as local `YYYY-MM-DD`.
     */
    fun isDue(card: FsrsCard, today: String): Boolean {
        val todayDate = parseLocalDate(today)
        val dueDate = parseLocalDate(card.dueDay ?: studyDay(card.due))
        return !dueDate.isAfter(todayDate)
    }

    // ---------------------------------------------------------------------
    // Thin aliases using the desktop function names (kept for callers that
    // mirror the TypeScript API). `createCard/rate/preview/isDue` above are the
    // canonical SPEC §2.3 names; these delegate to them.
    // ---------------------------------------------------------------------

    fun createFsrsCard(dueDay: String, nowMs: Long? = null): FsrsCard = createCard(dueDay, nowMs)

    fun rateFsrs(card: FsrsCard, rating: Int, nowMs: Long): FsrsCard = rate(card, rating, nowMs)

    fun previewFsrs(card: FsrsCard, nowMs: Long): Map<Int, FsrsCard> = preview(card, nowMs)

    fun isFsrsDue(card: FsrsCard, today: String): Boolean = isDue(card, today)
}
