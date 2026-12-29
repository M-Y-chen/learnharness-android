package com.mychen.learnharness.review

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.TimeZone

/**
 * FSRS-6 review core — Android half of the shared contract (SPEC §2.3).
 *
 * `app/src/test/resources/review-fsrs-vectors.json` is byte-identical to the
 * desktop `tests/fixtures/review-fsrs-vectors.json` (17 curated scenarios + 24
 * deterministic sweep cases). Inputs are LOCAL wall-clock date-times and
 * expected `last_review` values are local date-times; `due` is always checked
 * as `Fsrs.localMidnight(dueDay)`. The same suite is re-run under UTC,
 * America/New_York and Asia/Shanghai to prove the vectors do not depend on the
 * device timezone.
 *
 * The legacy `plugins/flashcards/tests/scheduler.test.cjs` fixtures are locked
 * with their empty-step adaptation: the review feature fixes retention=0.9,
 * learningSteps=[], relearningSteps=[], dayStart=0, so sub-day learning and
 * relearning states disappear and the Again outcome of a review card becomes a
 * 1-day review interval.
 */
class FsrsTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Serializable
    private data class VectorsFile(
        val schema: Int,
        val description: String,
        val fixed: Fixed,
        val weights: List<Double>,
        val vectors: List<Vector>,
    )

    @Serializable
    private data class Fixed(
        val retention: Double,
        val learningSteps: List<Int>,
        val relearningSteps: List<Int>,
        val dayStart: Int,
    )

    @Serializable
    private data class Vector(
        val name: String,
        val comment: String = "",
        val create: String,
        val setup: List<Step> = emptyList(),
        val now: String,
        val card: ExpectedCard,
        val outcomes: Map<String, ExpectedCard>,
    )

    @Serializable
    private data class Step(val rating: Int, val at: String)

    @Serializable
    private data class ExpectedCard(
        val dueDay: String,
        val stability: Double,
        val difficulty: Double,
        val elapsed_days: Int,
        val scheduled_days: Int,
        val reps: Int,
        val lapses: Int,
        val learning_steps: Int,
        val state: Int,
        val last_review: String? = null,
    )

    private fun fixture(): VectorsFile {
        val text = javaClass.classLoader!!
            .getResource("review-fsrs-vectors.json")!!
            .readText(Charsets.UTF_8)
        return json.decodeFromString(text)
    }

    /** Parse a vector's local wall-clock date-time ("YYYY-MM-DDTHH:MM:SS"). */
    private fun localMs(localDateTime: String): Long =
        LocalDateTime.parse(localDateTime)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    /** Format an epoch-ms instant as local wall-clock date-time of the current zone. */
    private fun formatLocal(ms: Long): String =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(ms), ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss"))

    // Numeric fixture columns are compared as Doubles on both sides (the
    // JavaScript fixtures are typeless numbers; Kotlin would otherwise compare
    // boxed Int 1 against boxed Double 1.0).
    private fun nums(vararg values: Number): List<Double> = values.map { it.toDouble() }

    // [stability, difficulty, elapsed_days, scheduled_days, reps, lapses, learning_steps, state]
    private fun numeric(card: FsrsCard): List<Double> = nums(
        card.stability,
        card.difficulty,
        card.elapsed_days,
        card.scheduled_days,
        card.reps,
        card.lapses,
        card.learning_steps,
        card.state,
    )

    private fun numeric(card: ExpectedCard): List<Double> = nums(
        card.stability,
        card.difficulty,
        card.elapsed_days,
        card.scheduled_days,
        card.reps,
        card.lapses,
        card.learning_steps,
        card.state,
    )

    private val wireFields = setOf(
        "due",
        "stability",
        "difficulty",
        "elapsed_days",
        "scheduled_days",
        "reps",
        "lapses",
        "learning_steps",
        "state",
        "last_review",
        "dueDay",
    )

    private fun assertExpected(actual: FsrsCard, expected: ExpectedCard, context: String) {
        assertEquals("$context dueDay", expected.dueDay, actual.dueDay)
        assertEquals("$context stability", expected.stability, actual.stability, 0.0)
        assertEquals("$context difficulty", expected.difficulty, actual.difficulty, 0.0)
        assertEquals("$context elapsed_days", expected.elapsed_days, actual.elapsed_days)
        assertEquals("$context scheduled_days", expected.scheduled_days, actual.scheduled_days)
        assertEquals("$context reps", expected.reps, actual.reps)
        assertEquals("$context lapses", expected.lapses, actual.lapses)
        assertEquals("$context learning_steps", expected.learning_steps, actual.learning_steps)
        assertEquals("$context state", expected.state, actual.state)
        assertEquals(
            "$context last_review",
            expected.last_review?.let { localMs(it) },
            actual.last_review,
        )
        // `due` is the local midnight of the logical due day, never a UTC day.
        assertEquals("$context due = localMidnight(dueDay)", Fsrs.localMidnight(expected.dueDay), actual.due)
        assertEquals("$context studyDay(due)", expected.dueDay, Fsrs.studyDay(actual.due))
        // Wire shape: exactly the SPEC fields, whole-valued doubles without `.0`,
        // valid JSON that round-trips through the same @Serializable card.
        val encoded = json.encodeToString(actual)
        assertEquals(
            "$context wire fields",
            wireFields,
            Json.parseToJsonElement(encoded).jsonObject.keys,
        )
        assertEquals("$context JSON round trip", actual, json.decodeFromString<FsrsCard>(encoded))
        assertTrue("$context integer elapsed_days token", encoded.contains("\"elapsed_days\":${expected.elapsed_days},"))
        assertTrue("$context integer state token", encoded.contains("\"state\":${expected.state},"))
        if (expected.stability == expected.stability.toLong().toDouble()) {
            assertTrue(
                "$context whole-valued stability token",
                encoded.contains("\"stability\":${expected.stability.toLong()},"),
            )
        }
        if (expected.difficulty == expected.difficulty.toLong().toDouble()) {
            assertTrue(
                "$context whole-valued difficulty token",
                encoded.contains("\"difficulty\":${expected.difficulty.toLong()},"),
            )
        }
    }

    /** Run the whole shared-vector suite against the current default timezone. */
    private fun assertVectorSuite() {
        val fixture = fixture()
        assertEquals(41, fixture.vectors.size)
        for (vector in fixture.vectors) {
            var card = Fsrs.createCard(vector.create)
            if (vector.setup.isEmpty()) {
                assertExpected(card, vector.card, "${vector.name}: initial card")
                assertEquals(0, card.state)
                assertNull(card.last_review)
                assertEquals(0, card.reps)
            }
            for (step in vector.setup) {
                assertTrue("${vector.name}: setup rating", step.rating in 1..4)
                val before = card.copy()
                val next = Fsrs.rate(card, step.rating, localMs(step.at))
                assertEquals("${vector.name}: rate must not mutate its input", before, card)
                assertNotEquals(next, card)
                card = next
            }
            assertExpected(card, vector.card, "${vector.name}: base card")

            val now = localMs(vector.now)
            val before = card.copy()
            val preview = Fsrs.preview(card, now)
            assertEquals("${vector.name}: preview keys", listOf(1, 2, 3, 4), preview.keys.toList())
            assertNotEquals(preview.getValue(1), preview.getValue(2))
            assertNotEquals(preview.getValue(2), preview.getValue(3))
            assertNotEquals(preview.getValue(3), preview.getValue(4))
            for (rating in 1..4) {
                val expected = vector.outcomes.getValue(rating.toString())
                val previewed = preview.getValue(rating)
                assertExpected(previewed, expected, "${vector.name}/$rating: preview")
                val direct = Fsrs.rate(card, rating, now)
                assertExpected(direct, expected, "${vector.name}/$rating: rate")
                assertEquals("${vector.name}/$rating: preview === rate", previewed, direct)
                assertEquals(now, direct.last_review)
                assertNotEquals(direct, card)
                // Empty steps always graduate to a whole-day review card.
                assertEquals(2, direct.state)
                assertEquals(0, direct.learning_steps)
                assertTrue(direct.scheduled_days >= 1)
            }
            assertEquals("${vector.name}: preview must not mutate its input", before, card)
        }
    }

    // ---------------------------------------------------------------------
    // Fixed parameters and shared vectors
    // ---------------------------------------------------------------------

    @Test
    fun `fixed scheduling parameters and weights match the shared vectors`() {
        val fixture = fixture()
        assertEquals(1, fixture.schema)
        // 17 curated scenarios + 24 deterministic sweep cases.
        assertEquals(41, fixture.vectors.size)
        assertEquals(24, fixture.vectors.count { it.name.startsWith("sweep-") })
        assertEquals(fixture.vectors.size, fixture.vectors.map { it.name }.toSet().size)
        assertEquals(fixture.weights, Fsrs.WEIGHTS)
        assertEquals(21, Fsrs.WEIGHTS.size)
        assertEquals(0.9, Fsrs.RETENTION, 0.0)
        assertTrue(Fsrs.LEARNING_STEPS.isEmpty())
        assertTrue(Fsrs.RELEARNING_STEPS.isEmpty())
        assertEquals(0, Fsrs.DAY_START)
        assertEquals(fixture.fixed.retention, Fsrs.RETENTION, 0.0)
        assertEquals(fixture.fixed.learningSteps, Fsrs.LEARNING_STEPS)
        assertEquals(fixture.fixed.relearningSteps, Fsrs.RELEARNING_STEPS)
        assertEquals(fixture.fixed.dayStart, Fsrs.DAY_START)
        val names = fixture.vectors.map { it.name }.toSet()
        for (name in listOf("new", "afterAgain", "review", "reviewSameDay", "reviewOneDay", "relearning")) {
            assertTrue("missing vector $name", name in names)
        }
    }

    @Test
    fun `shared vectors match field for field`() {
        assertVectorSuite()
    }

    @Test
    fun `shared vectors are timezone independent`() {
        val original = TimeZone.getDefault()
        try {
            for (zone in listOf("UTC", "America/New_York", "Asia/Shanghai")) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone))
                assertVectorSuite()
                // Local civil-day helpers stay correct in every zone, including
                // across the US DST transitions on 2026-03-08 and 2026-11-01.
                assertEquals("2026-03-07", Fsrs.studyDay(Fsrs.localMidnight("2026-03-08") - 1))
                assertEquals("2026-10-31", Fsrs.studyDay(Fsrs.localMidnight("2026-11-01") - 1))
                assertEquals(
                    "2026-11-01",
                    Fsrs.studyDay(Fsrs.localMidnight("2026-11-01") + 86_400_000L - 1),
                )
            }
            // Prove the zone switch really took effect: Jan 1 2026 is EST (UTC-5).
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
            assertEquals(-300 * 60_000, TimeZone.getDefault().getOffset(localMs("2026-01-01T12:00:00")))
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            assertEquals(0, TimeZone.getDefault().getOffset(localMs("2026-01-01T12:00:00")))
        } finally {
            TimeZone.setDefault(original)
        }
    }

    // ---------------------------------------------------------------------
    // Legacy fixtures, adapted to fixed empty steps
    // ---------------------------------------------------------------------

    // Copied verbatim from plugins/flashcards/tests/scheduler.test.cjs (default
    // learning steps [1, 10] / relearning [10]). Columns: stability, difficulty,
    // elapsed_days, scheduled_days, reps, lapses, learning_steps, state.
    private val legacyFixtures: Map<String, List<List<Double>>> = mapOf(
        "new" to listOf(
            nums(0.212, 6.4133, 0, 0, 1, 0, 0, 1),
            nums(1.2931, 5.11217071, 0, 0, 1, 0, 0, 1),
            nums(2.3065, 2.11810397, 0, 0, 1, 0, 1, 1),
            nums(8.2956, 1, 0, 8, 1, 0, 0, 2),
        ),
        "learning" to listOf(
            nums(0.08335672, 8.80630447, 0, 0, 2, 0, 0, 1),
            nums(0.14339875, 7.60420977, 0, 0, 2, 0, 0, 1),
            nums(0.24668919, 6.40211507, 0, 0, 2, 0, 1, 1),
            nums(0.42437996, 5.20002037, 0, 1, 2, 0, 0, 2),
        ),
        "review" to listOf(
            nums(1.38863246, 7.02698957, 8, 0, 2, 1, 0, 3),
            nums(26.70418346, 4.01060897, 8, 27, 2, 0, 0, 2),
            nums(38.90515015, 1, 8, 39, 2, 0, 0, 2),
            nums(65.62422648, 1, 8, 66, 2, 0, 0, 2),
        ),
        "reviewSameDay" to listOf(
            nums(1.18242352, 7.02698957, 0, 0, 2, 1, 0, 3),
            nums(8.2956, 4.01060897, 0, 8, 2, 0, 0, 2),
            nums(8.2956, 1, 0, 9, 2, 0, 0, 2),
            nums(8.2956, 1, 0, 10, 2, 0, 0, 2),
        ),
        "reviewOneDay" to listOf(
            nums(1.21617837, 7.02698957, 1, 0, 2, 1, 0, 3),
            nums(11.4165426, 4.01060897, 1, 11, 2, 0, 0, 2),
            nums(13.48506225, 1, 1, 13, 2, 0, 0, 2),
            nums(18.01494386, 1, 1, 18, 2, 0, 0, 2),
        ),
        "relearning" to listOf(
            nums(0.48248377, 9.00802006, 0, 0, 3, 1, 0, 3),
            nums(0.83001791, 8.01160551, 0, 0, 3, 1, 0, 3),
            nums(1.42788168, 7.01519095, 0, 1, 3, 1, 0, 2),
            nums(2.45638806, 6.01877639, 0, 2, 3, 1, 0, 2),
        ),
    )

    // The same six scenarios re-evaluated by the reference scheduler with
    // retention=0.9, learningSteps=[], relearningSteps=[], dayStart=0, and
    // locked by the shared vectors. Columns are identical. `learning` becomes
    // `afterAgain`; both it and `relearning` graduate straight to state 2
    // because there are no sub-day steps.
    private val emptyStepFixtures: Map<String, List<List<Double>>> = mapOf(
        "new" to listOf(
            nums(0.212, 6.4133, 0, 1, 1, 0, 0, 2),
            nums(1.2931, 5.11217071, 0, 1, 1, 0, 0, 2),
            nums(2.3065, 2.11810397, 0, 2, 1, 0, 0, 2),
            nums(8.2956, 1, 0, 8, 1, 0, 0, 2),
        ),
        "afterAgain" to listOf(
            nums(0.06862175, 8.80630447, 0, 1, 2, 1, 0, 2),
            nums(0.212, 7.60420977, 0, 1, 2, 0, 0, 2),
            nums(0.212, 6.40211507, 0, 2, 2, 0, 0, 2),
            nums(0.212, 5.20002037, 0, 3, 2, 0, 0, 2),
        ),
        "review" to listOf(
            nums(1.38863246, 7.02698957, 8, 1, 2, 1, 0, 2),
            nums(26.70418346, 4.01060897, 8, 27, 2, 0, 0, 2),
            nums(38.90515015, 1, 8, 39, 2, 0, 0, 2),
            nums(65.62422648, 1, 8, 66, 2, 0, 0, 2),
        ),
        "reviewSameDay" to listOf(
            nums(1.18242352, 7.02698957, 0, 1, 2, 1, 0, 2),
            nums(8.2956, 4.01060897, 0, 8, 2, 0, 0, 2),
            nums(8.2956, 1, 0, 9, 2, 0, 0, 2),
            nums(8.2956, 1, 0, 10, 2, 0, 0, 2),
        ),
        "reviewOneDay" to listOf(
            nums(1.21617837, 7.02698957, 1, 1, 2, 1, 0, 2),
            nums(11.4165426, 4.01060897, 1, 11, 2, 0, 0, 2),
            nums(13.48506225, 1, 1, 13, 2, 0, 0, 2),
            nums(18.01494386, 1, 1, 18, 2, 0, 0, 2),
        ),
        "relearning" to listOf(
            nums(0.33854864, 9.00802006, 0, 1, 3, 2, 0, 2),
            nums(1.38863246, 8.01160551, 0, 1, 3, 1, 0, 2),
            nums(1.38863246, 7.01519095, 0, 2, 3, 1, 0, 2),
            nums(1.38863246, 6.01877639, 0, 3, 3, 1, 0, 2),
        ),
    )

    @Test
    fun `empty-step adaptation of the legacy FSRS-6 fixtures keeps their field precision`() {
        val vectors = fixture().vectors.associateBy { it.name }
        for ((name, rows) in emptyStepFixtures) {
            val vector = vectors.getValue(name)
            for (rating in 1..4) {
                val outcome = vector.outcomes.getValue(rating.toString())
                assertEquals("$name/$rating", rows[rating - 1], numeric(outcome))
            }
        }

        // The review family keeps legacy stability, difficulty, elapsed_days,
        // reps and lapses unchanged; empty steps only change how the Again /
        // lapse outcome graduates.
        for (name in listOf("review", "reviewSameDay", "reviewOneDay")) {
            for (rating in 1..4) {
                val legacy = legacyFixtures.getValue(name)[rating - 1]
                val columns = numeric(vectors.getValue(name).outcomes.getValue(rating.toString()))
                assertEquals(
                    "$name/$rating unchanged legacy columns",
                    listOf(legacy[0], legacy[1], legacy[2], legacy[4], legacy[5]),
                    listOf(columns[0], columns[1], columns[2], columns[4], columns[5]),
                )
            }
        }
        // New-card columns other than scheduled_days/learning_steps/state are
        // legacy-exact; the whole-day empty-step schedule is 1/1/2/8.
        for (rating in 1..4) {
            val legacy = legacyFixtures.getValue("new")[rating - 1]
            val columns = numeric(vectors.getValue("new").outcomes.getValue(rating.toString()))
            assertEquals(
                "new/$rating unchanged legacy columns",
                listOf(legacy[0], legacy[1], legacy[2], legacy[4], legacy[5]),
                listOf(columns[0], columns[1], columns[2], columns[4], columns[5]),
            )
        }
        assertEquals(
            listOf("2026-01-02", "2026-01-02", "2026-01-03", "2026-01-09"),
            (1..4).map { vectors.getValue("new").outcomes.getValue(it.toString()).dueDay },
        )
        assertEquals(
            listOf(1, 1, 2, 8),
            (1..4).map { vectors.getValue("new").outcomes.getValue(it.toString()).scheduled_days },
        )

        // `learning` and `relearning` used sub-day states (1/3) in the legacy
        // fixtures. With empty steps those states no longer exist, so they are
        // replaced by afterAgain/relearning, evaluated in full above.
        assertEquals(2, vectors.getValue("afterAgain").card.state)
        assertEquals(2, vectors.getValue("relearning").card.state)
    }

    // ---------------------------------------------------------------------
    // Direct behavioural tests
    // ---------------------------------------------------------------------

    @Test
    fun `createCard returns the SPEC initial new card`() {
        val create = "2026-01-01"
        val card = Fsrs.createCard(create)
        assertEquals(Fsrs.localMidnight(create), card.due)
        assertEquals(create, card.dueDay)
        assertEquals(0.0, card.stability, 0.0)
        assertEquals(0.0, card.difficulty, 0.0)
        assertEquals(0, card.elapsed_days)
        assertEquals(0, card.scheduled_days)
        assertEquals(0, card.reps)
        assertEquals(0, card.lapses)
        assertEquals(0, card.learning_steps)
        assertEquals(0, card.state)
        assertNull(card.last_review)
        assertEquals(create, Fsrs.studyDay(card.due))
        assertEquals(
            FsrsCard(due = Fsrs.localMidnight(create), dueDay = create),
            card,
        )
        // nowMs is optional and does not change the initial card.
        assertEquals(card, Fsrs.createCard(create, 123_456_789L))
        assertEquals(card, Fsrs.createCard(create, null))
        assertEquals(card, Fsrs.createCard(create, 0L))
        // The default constructor and copy() are usable for callers/deserializers.
        val blank = FsrsCard()
        assertEquals(0, blank.state)
        assertEquals(0L, blank.due)
        assertNull(blank.last_review)
        assertNull(blank.dueDay)
        assertEquals(card, blank.copy(due = card.due, dueDay = card.dueDay))
    }

    @Test
    fun `a new card is scheduled 1 1 2 8 whole days for Again Hard Good Easy`() {
        val now = localMs("2026-01-01T12:00:00")
        val card = Fsrs.createCard("2026-01-01")
        val preview = Fsrs.preview(card, now)
        assertEquals(listOf(1, 2, 3, 4), preview.keys.toList())
        assertEquals(
            listOf("2026-01-02", "2026-01-02", "2026-01-03", "2026-01-09"),
            (1..4).map { preview.getValue(it).dueDay },
        )
        assertEquals(listOf(1, 1, 2, 8), (1..4).map { preview.getValue(it).scheduled_days })
        for (rating in 1..4) {
            val outcome = preview.getValue(rating)
            assertEquals(2, outcome.state)
            assertEquals(0, outcome.learning_steps)
            assertEquals(1, outcome.reps)
            assertEquals(0, outcome.lapses)
            assertEquals(0, outcome.elapsed_days)
            assertEquals(now, outcome.last_review)
            assertEquals(Fsrs.localMidnight(outcome.dueDay!!), outcome.due)
            assertEquals(Fsrs.addDays("2026-01-01", outcome.scheduled_days), outcome.dueDay)
            assertEquals(outcome, Fsrs.rate(card, rating, now))
            // A new card read at any hour of the same local day schedules
            // identically (only last_review, the grading instant, differs).
            val early = Fsrs.rate(card, rating, localMs("2026-01-01T00:00:01"))
            val late = Fsrs.rate(card, rating, localMs("2026-01-01T23:59:59"))
            assertEquals(localMs("2026-01-01T00:00:01"), early.last_review)
            assertEquals(localMs("2026-01-01T23:59:59"), late.last_review)
            assertEquals(early.copy(last_review = null), late.copy(last_review = null))
        }
    }

    @Test
    fun `new-card and review due days cross month ends leap years and year boundaries`() {
        val cases = listOf(
            "2026-01-31" to listOf("2026-02-01", "2026-02-01", "2026-02-02", "2026-02-08"),
            "2024-02-28" to listOf("2024-02-29", "2024-02-29", "2024-03-01", "2024-03-07"),
            "2023-02-28" to listOf("2023-03-01", "2023-03-01", "2023-03-02", "2023-03-08"),
            "2024-02-29" to listOf("2024-03-01", "2024-03-01", "2024-03-02", "2024-03-08"),
            "2026-12-28" to listOf("2026-12-29", "2026-12-29", "2026-12-30", "2027-01-05"),
            "2026-12-31" to listOf("2027-01-01", "2027-01-01", "2027-01-02", "2027-01-08"),
        )
        for ((create, dueDays) in cases) {
            val preview = Fsrs.preview(Fsrs.createCard(create), localMs("${create}T12:00:00"))
            assertEquals("new card created $create", dueDays, (1..4).map { preview.getValue(it).dueDay })
            assertEquals(
                "new card created $create",
                listOf(1, 1, 2, 8),
                (1..4).map { preview.getValue(it).scheduled_days },
            )
            for (rating in 1..4) {
                val dueDay = preview.getValue(rating).dueDay!!
                assertEquals(Fsrs.localMidnight(dueDay), preview.getValue(rating).due)
                assertEquals(dueDay, Fsrs.studyDay(preview.getValue(rating).due))
            }
        }
    }

    @Test
    fun `multi-round reviews accumulate reps and lapses and move dueDay across the calendar`() {
        val steps = listOf(
            3 to "2026-01-01T20:00:00",
            3 to "2026-01-03T12:00:00",
            2 to "2026-01-14T12:00:00",
            4 to "2026-02-15T12:00:00",
            1 to "2026-07-11T12:00:00",
            3 to "2026-07-15T12:00:00",
        )
        val expectedDueDays = listOf(
            "2026-01-03", "2026-01-14", "2026-02-15", "2026-07-11", "2026-07-15", "2026-07-25",
        )
        val expectedColumns = listOf(
            nums(2.3065, 2.11810397, 0, 2, 1, 0, 0, 2),
            nums(10.96433194, 2.11121424, 2, 11, 2, 0, 0, 2),
            nums(32.20330398, 4.74828477, 11, 32, 3, 0, 0, 2),
            nums(145.60759844, 2.97863464, 32, 146, 4, 0, 0, 2),
            nums(4.43627113, 7.67735332, 146, 4, 5, 1, 0, 2),
            nums(10.18528366, 7.66490434, 4, 10, 6, 1, 0, 2),
        )
        var card = Fsrs.createCard("2026-01-01")
        steps.forEachIndexed { index, (rating, atText) ->
            val at = localMs(atText)
            card = Fsrs.rate(card, rating, at)
            val label = "step ${index + 1}"
            assertEquals("$label columns", expectedColumns[index], numeric(card))
            assertEquals("$label dueDay", expectedDueDays[index], card.dueDay)
            assertEquals("$label due", Fsrs.localMidnight(expectedDueDays[index]), card.due)
            assertEquals("$label last_review", at, card.last_review)
            assertEquals("$label reps", index + 1, card.reps)
        }
        assertEquals(1, card.lapses)
        // Preview two days late: elapsed_days counts from last_review, not dueDay.
        val late = localMs("2026-07-27T09:15:00")
        val latePreview = Fsrs.preview(card, late)
        val lateDueDays = listOf("2026-07-28", "2026-08-15", "2026-08-20", "2026-09-01")
        val lateColumns = listOf(
            nums(1.3952571, 9.21769831, 12, 1, 7, 2, 0, 2),
            nums(18.57280942, 8.43508306, 12, 19, 7, 1, 0, 2),
            nums(24.13195104, 7.6524678, 12, 24, 7, 1, 0, 2),
            nums(36.30599699, 6.86985255, 12, 36, 7, 1, 0, 2),
        )
        for (rating in 1..4) {
            val outcome = latePreview.getValue(rating)
            assertEquals("late preview $rating columns", lateColumns[rating - 1], numeric(outcome))
            assertEquals("late preview $rating dueDay", lateDueDays[rating - 1], outcome.dueDay)
            assertEquals(late, outcome.last_review)
        }
    }

    @Test
    fun `local date helpers use local civil days and pure calendar arithmetic`() {
        assertEquals(
            LocalDate.parse("2026-01-01").atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            Fsrs.localMidnight("2026-01-01"),
        )
        assertEquals("2026-01-01", Fsrs.studyDay(Fsrs.localMidnight("2026-01-01")))
        assertEquals("2025-12-31", Fsrs.studyDay(Fsrs.localMidnight("2026-01-01") - 1))
        assertEquals("2026-01-01", Fsrs.studyDay(Fsrs.localMidnight("2026-01-01") + 1))
        assertEquals("2024-02-29", Fsrs.studyDay(Fsrs.localMidnight("2024-02-29")))
        assertEquals("2026-12-31", Fsrs.studyDay(Fsrs.localMidnight("2027-01-01") - 1))

        assertEquals("2026-01-01", Fsrs.addDays("2026-01-01", 0))
        assertEquals("2026-01-02", Fsrs.addDays("2026-01-01", 1))
        assertEquals("2025-12-31", Fsrs.addDays("2026-01-01", -1))
        assertEquals("2024-02-29", Fsrs.addDays("2024-02-28", 1))
        assertEquals("2024-03-01", Fsrs.addDays("2024-02-28", 2))
        assertEquals("2023-03-01", Fsrs.addDays("2023-02-28", 1))
        assertEquals("2024-03-01", Fsrs.addDays("2024-02-29", 1))
        assertEquals("2026-02-01", Fsrs.addDays("2026-01-31", 1))
        assertEquals("2027-01-01", Fsrs.addDays("2026-12-31", 1))
        assertEquals("2027-01-01", Fsrs.addDays("2026-01-01", 365))
        assertEquals("2025-01-01", Fsrs.addDays("2024-01-01", 366))
        assertEquals("2024-01-01", Fsrs.addDays("2023-01-01", 365))
        assertEquals("2026-02-28", Fsrs.addDays("2026-03-01", -1))

        for (date in listOf(
            "2024-02-28", "2024-02-29", "2024-12-31", "2026-12-31", "2027-01-01", "2026-03-08", "2026-11-01",
        )) {
            val next = Fsrs.addDays(date, 1)
            assertEquals("round trip $date", date, Fsrs.addDays(next, -1))
            assertEquals(next, Fsrs.studyDay(Fsrs.localMidnight(next)))
            // The last millisecond of `date` is still `date`, the first of
            // `next` is `next`; using the next local midnight keeps this true
            // across DST days too.
            assertEquals("end of $date", date, Fsrs.studyDay(Fsrs.localMidnight(next) - 1))
            assertEquals(next, Fsrs.studyDay(Fsrs.localMidnight(next)))
        }
        // Local midnight of a DST-transition day still round-trips as a civil date.
        for (date in listOf("2026-03-08", "2026-11-01")) {
            assertEquals(date, Fsrs.studyDay(Fsrs.localMidnight(date)))
        }
    }

    @Test
    fun `isDue compares the logical dueDay and falls back to studyDay of due`() {
        val card = Fsrs.rate(Fsrs.createCard("2026-01-01"), 4, localMs("2026-01-01T12:00:00"))
        assertEquals("2026-01-09", card.dueDay)
        assertFalse(Fsrs.isDue(card, "2026-01-08"))
        assertTrue(Fsrs.isDue(card, "2026-01-09"))
        assertTrue(Fsrs.isDue(card, "2026-01-10"))
        assertTrue(Fsrs.isDue(card, "2026-02-01"))

        // dueDay wins even when the stored epoch is stale (e.g. a timezone change).
        val staleEpoch = card.copy(due = Fsrs.localMidnight("2025-01-01"))
        assertFalse(Fsrs.isDue(staleEpoch, "2026-01-08"))
        assertTrue(Fsrs.isDue(staleEpoch, "2026-01-09"))

        // Cards without dueDay fall back to studyDay(card.due).
        val withoutDueDay = card.copy(dueDay = null)
        assertFalse(Fsrs.isDue(withoutDueDay, "2026-01-08"))
        assertTrue(Fsrs.isDue(withoutDueDay, "2026-01-09"))
        assertTrue(Fsrs.isDue(withoutDueDay, "2026-01-10"))
        val fallbackEpoch = withoutDueDay.copy(due = Fsrs.localMidnight("2026-01-15"))
        assertFalse(Fsrs.isDue(fallbackEpoch, "2026-01-14"))
        assertTrue(Fsrs.isDue(fallbackEpoch, "2026-01-15"))
        // The fallback uses the local civil day, not the raw epoch cutoff.
        val noonDue = withoutDueDay.copy(due = Fsrs.localMidnight("2026-01-15") + 12 * 3_600_000L)
        assertTrue(Fsrs.isDue(noonDue, "2026-01-15"))

        // Fresh new cards are due on their queue day.
        val fresh = Fsrs.createCard("2026-01-10")
        assertFalse(Fsrs.isDue(fresh, "2026-01-09"))
        assertTrue(Fsrs.isDue(fresh, "2026-01-10"))

        // Year boundary.
        val nextYear = Fsrs.createCard("2027-01-05")
        assertFalse(Fsrs.isDue(nextYear, "2026-12-31"))
        assertFalse(Fsrs.isDue(nextYear, "2027-01-04"))
        assertTrue(Fsrs.isDue(nextYear, "2027-01-05"))
    }

    @Test
    fun `rate and preview are pure fresh objects and JSON-safe`() {
        val base = Fsrs.createCard("2026-01-01")
        val now = localMs("2026-01-01T12:00:00")
        val snapshot = base.copy()
        val preview = Fsrs.preview(base, now)
        for (rating in 1..4) {
            val outcome = preview.getValue(rating)
            assertNotEquals(base, outcome)
            assertEquals(snapshot, base)
            assertTrue(outcome.stability.isFinite())
            assertTrue(outcome.difficulty.isFinite())
            assertTrue(outcome.last_review != null)
            assertTrue(outcome.dueDay != null)
            assertEquals(outcome, json.decodeFromString<FsrsCard>(json.encodeToString(outcome)))
        }
        assertNotEquals(preview.getValue(1), preview.getValue(2))
        assertNotEquals(preview.getValue(3), preview.getValue(4))
        // Grading returns a new card and leaves the input alone.
        val graded = Fsrs.rate(base, 3, now)
        assertNotEquals(base, graded)
        assertEquals(snapshot, base)
        assertEquals(0, base.reps)
        assertEquals(0, base.state)
        assertEquals(1, graded.reps)
        // Mutating one outcome (or a copy) never leaks into another or the input.
        preview.getValue(1).copy(stability = 999.0)
        assertTrue(preview.getValue(2).stability != 999.0)
        assertEquals(0.0, base.stability, 0.0)
        // Serialized form is stable across a decode/encode round trip.
        val encoded = json.encodeToString(graded)
        assertEquals(encoded, json.encodeToString(json.decodeFromString<FsrsCard>(encoded)))
    }

    @Test
    fun `invalid ratings states and dates fail explicitly`() {
        val card = Fsrs.createCard("2026-01-01")
        val now = localMs("2026-01-01T12:00:00")
        for (rating in listOf(0, 5, -1, 99)) {
            assertThrows(IllegalArgumentException::class.java) { Fsrs.rate(card, rating, now) }
            assertThrows(IllegalArgumentException::class.java) { Fsrs.rateFsrs(card, rating, now) }
        }
        for (state in listOf(-1, 4, 9)) {
            assertThrows(IllegalArgumentException::class.java) {
                Fsrs.rate(card.copy(state = state), 3, now)
            }
        }
        for (badDate in listOf(
            "2026-02-30", "2023-02-29", "2026-13-01", "2026-00-10", "2026-01-00",
            "2026-01-32", "2026-1-1", "2026-01-01T00:00:00", " 2026-01-01", "not-a-date", "",
        )) {
            assertThrows("createCard $badDate", IllegalArgumentException::class.java) { Fsrs.createCard(badDate) }
            assertThrows("localMidnight $badDate", IllegalArgumentException::class.java) { Fsrs.localMidnight(badDate) }
            assertThrows("addDays $badDate", IllegalArgumentException::class.java) { Fsrs.addDays(badDate, 1) }
            assertThrows("isDue $badDate", IllegalArgumentException::class.java) { Fsrs.isDue(card, badDate) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            Fsrs.isDue(card.copy(dueDay = "2026-02-30"), "2026-03-01")
        }
        // Out-of-range civil-date arithmetic fails instead of rolling the year.
        assertThrows(IllegalArgumentException::class.java) { Fsrs.addDays("9999-12-31", 1) }
        assertThrows(IllegalArgumentException::class.java) { Fsrs.addDays("0000-01-01", -1) }
    }

    @Test
    fun `wire encoding matches desktop JSON stringify for whole-valued doubles`() {
        val card = Fsrs.createCard("2026-01-01")
        val encoded = json.encodeToString(card)
        // Field order matches the desktop createFsrsCard/JSON.stringify order and
        // whole-valued doubles are `0`, not `0.0`; null last_review is explicit.
        assertEquals(
            "{\"due\":${Fsrs.localMidnight("2026-01-01")},\"stability\":0,\"difficulty\":0," +
                "\"elapsed_days\":0,\"scheduled_days\":0,\"reps\":0,\"lapses\":0,\"learning_steps\":0," +
                "\"state\":0,\"last_review\":null,\"dueDay\":\"2026-01-01\"}",
            encoded,
        )
        // Rating outcomes: 8.2956 keeps its shortest decimal digits, while the
        // 1.0 difficulty clamp encodes as `1` exactly like JS.
        val easy = Fsrs.rate(card, 4, localMs("2026-01-01T12:00:00"))
        val easyEncoded = json.encodeToString(easy)
        assertTrue(easyEncoded.contains("\"stability\":8.2956,"))
        assertTrue(easyEncoded.contains("\"difficulty\":1,"))
        assertTrue(easyEncoded.contains("\"dueDay\":\"2026-01-09\""))
        val review = Fsrs.rate(easy, 3, localMs("2026-01-09T12:00:00"))
        assertEquals(1.0, review.difficulty, 0.0)
        assertTrue(json.encodeToString(review).contains("\"difficulty\":1,"))
        val good = Fsrs.rate(card, 3, localMs("2026-01-01T12:00:00"))
        assertTrue(json.encodeToString(good).contains("\"difficulty\":2.11810397,"))
        // Decoding desktop JSON with integer tokens (0 / 1 / null) yields the same cards.
        assertEquals(easy, json.decodeFromString<FsrsCard>(easyEncoded))
        val fromDesktop = "{\"due\":${Fsrs.localMidnight("2026-01-09")},\"stability\":8.2956," +
            "\"difficulty\":1,\"elapsed_days\":0,\"scheduled_days\":8,\"reps\":1,\"lapses\":0," +
            "\"learning_steps\":0,\"state\":2,\"last_review\":${localMs("2026-01-01T12:00:00")}," +
            "\"dueDay\":\"2026-01-09\"}"
        assertEquals(easy, json.decodeFromString<FsrsCard>(fromDesktop))
    }

    @Test
    fun `desktop-style aliases delegate to the SPEC functions`() {
        val card = Fsrs.createFsrsCard("2026-01-01")
        assertEquals(Fsrs.createCard("2026-01-01"), card)
        val now = localMs("2026-01-01T12:00:00")
        for (rating in 1..4) {
            assertEquals(Fsrs.rate(card, rating, now), Fsrs.rateFsrs(card, rating, now))
            assertEquals(
                Fsrs.preview(card, now).getValue(rating),
                Fsrs.previewFsrs(card, now).getValue(rating),
            )
        }
        assertEquals(Fsrs.isDue(card, "2026-01-01"), Fsrs.isFsrsDue(card, "2026-01-01"))
        assertEquals(Fsrs.isDue(card, "2025-12-31"), Fsrs.isFsrsDue(card, "2025-12-31"))
    }
}
