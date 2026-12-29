package com.mychen.learnharness.review

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/**
 * 复习/出题数据模型（跨端契约见 SPEC §1/§2/§5；字段名与 JSON 完全同名）。
 *
 * 约定：
 *  - `shared.review_item` payload = [ReviewItem]（完整字段、显式 null；由 SyncEngine 用 explicitNulls=true 序列化）；
 *  - `shared.review_settings` payload = [ReviewSettings]（overrides 中未设置的字段省略；explicitNulls=false）；
 *  - 本地 `learnharness-data/review/state.json` = [ReviewState]（§2.4）。
 */

/** 出题难度。wire 值为跨端 JSON 字符串；未知值读取时回退 adaptive。 */
@Serializable(with = DifficultySerializer::class)
enum class Difficulty(val wire: String, val label: String) {
    ADAPTIVE("adaptive", "自适应"),
    BASIC("basic", "基础"),
    STANDARD("standard", "标准"),
    CHALLENGE("challenge", "挑战"),
    ;

    companion object {
        val DEFAULT: Difficulty = ADAPTIVE

        fun fromWire(value: String?): Difficulty? = entries.firstOrNull { it.wire == value?.trim() }
    }
}

/** 容错序列化：非法/未知难度回退默认 adaptive（设置读取时“非法值回退默认”）。 */
object DifficultySerializer : KSerializer<Difficulty> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("com.mychen.learnharness.review.Difficulty", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Difficulty) {
        encoder.encodeString(value.wire)
    }

    override fun deserialize(decoder: Decoder): Difficulty = Difficulty.fromWire(decoder.decodeString()) ?: Difficulty.DEFAULT
}

/** 数值范围与默认值（SPEC §1.1 / §1.2）。 */
object ReviewLimits {
    val PROBE_COUNT = 1..8
    val CHECK_COUNT = 1..5
    val PER_POINT_COUNT = 1..10
    val PRACTICE_COUNT = 1..20
    val DAILY_NEW_LIMIT = 1..100
    val QUESTION_OVERRIDE = 1..10
    val SNOOZE_MINUTES = 1..1440

    const val DEFAULT_PROBE_COUNT = 3
    const val DEFAULT_CHECK_COUNT = 1
    const val DEFAULT_PER_POINT_COUNT = 2
    const val DEFAULT_PRACTICE_COUNT = 5
    const val DEFAULT_DAILY_NEW_LIMIT = 20
    const val DEFAULT_REMINDER_TIME = "20:00"

    const val MAX_HISTORY = 50
    const val SCHEMA_VERSION = 1

    const val ORIGIN_ANDROID = "android"
    const val ORIGIN_DESKTOP = "desktop"

    const val KIND_LEARN = "learn"
    const val KIND_PRACTICE = "practice"
    const val KIND_REVIEW = "review"

    private val REMINDER_TIME_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

    /** 规范化提醒时刻：合法 HH:MM 保留，否则回退默认 20:00。 */
    fun normalizeReminderTime(value: String?): String {
        val trimmed = value?.trim().orEmpty()
        return if (REMINDER_TIME_REGEX.matches(trimmed)) trimmed else DEFAULT_REMINDER_TIME
    }

    fun isValidReminderTime(value: String?): Boolean = REMINDER_TIME_REGEX.matches(value?.trim().orEmpty())
}

/** 全局出题默认（同步字段）。 */
@Serializable
data class QuizPrefs(
    val difficulty: Difficulty = Difficulty.DEFAULT,
    val probeCount: Int = ReviewLimits.DEFAULT_PROBE_COUNT,
    val checkCount: Int = ReviewLimits.DEFAULT_CHECK_COUNT,
    val perPointCount: Int = ReviewLimits.DEFAULT_PER_POINT_COUNT,
    val practiceCount: Int = ReviewLimits.DEFAULT_PRACTICE_COUNT,
) {
    /** 非法值回退默认（不是 clamp）。 */
    fun normalized(): QuizPrefs = QuizPrefs(
        difficulty = difficulty,
        probeCount = probeCount.takeIf { it in ReviewLimits.PROBE_COUNT } ?: ReviewLimits.DEFAULT_PROBE_COUNT,
        checkCount = checkCount.takeIf { it in ReviewLimits.CHECK_COUNT } ?: ReviewLimits.DEFAULT_CHECK_COUNT,
        perPointCount = perPointCount.takeIf { it in ReviewLimits.PER_POINT_COUNT } ?: ReviewLimits.DEFAULT_PER_POINT_COUNT,
        practiceCount = practiceCount.takeIf { it in ReviewLimits.PRACTICE_COUNT } ?: ReviewLimits.DEFAULT_PRACTICE_COUNT,
    )
}

/** 全局复习默认（同步字段）。 */
@Serializable
data class ReviewPrefs(
    val autoEnroll: Boolean = true,
    val reminderEnabled: Boolean = true,
    val reminderTime: String = ReviewLimits.DEFAULT_REMINDER_TIME,
    val dailyNewLimit: Int = ReviewLimits.DEFAULT_DAILY_NEW_LIMIT,
) {
    fun normalized(): ReviewPrefs = ReviewPrefs(
        autoEnroll = autoEnroll,
        reminderEnabled = reminderEnabled,
        reminderTime = ReviewLimits.normalizeReminderTime(reminderTime),
        dailyNewLimit = dailyNewLimit.takeIf { it in ReviewLimits.DAILY_NEW_LIMIT } ?: ReviewLimits.DEFAULT_DAILY_NEW_LIMIT,
    )
}

/**
 * 单个知识点的覆盖（题量/难度；未设置字段省略）。
 *
 * 线上容错（与桌面 `normalizeOverride` 一致）：
 *  - 未设置字段省略（不写 null）；
 *  - 未知/非法 difficulty 字符串丢弃为 null（不要回退成 adaptive 覆盖掉全局难度）；
 *  - 非整数 / 越界 questionCount 由 [normalized] 丢弃；
 *  - 空 override 在 [ReviewSettings.normalized] 中整项删除。
 */
@Serializable(with = OverrideSerializer::class)
data class Override(
    val questionCount: Int? = null,
    val difficulty: Difficulty? = null,
) {
    fun normalized(): Override = Override(
        questionCount = questionCount?.takeIf { it in ReviewLimits.QUESTION_OVERRIDE },
        difficulty = difficulty,
    )

    val isEmpty: Boolean get() = questionCount == null && difficulty == null
}

/** 容错的 Override 序列化器（见 [Override] 注释）。 */
object OverrideSerializer : KSerializer<Override> {
    @Serializable
    private data class Surrogate(
        val questionCount: JsonElement? = null,
        val difficulty: JsonElement? = null,
    )

    override val descriptor: SerialDescriptor = Surrogate.serializer().descriptor

    override fun serialize(encoder: Encoder, value: Override) {
        val surrogate = Surrogate(
            questionCount = value.questionCount?.let { JsonPrimitive(it) },
            difficulty = value.difficulty?.let { JsonPrimitive(it.wire) },
        )
        encoder.encodeSerializableValue(Surrogate.serializer(), surrogate)
    }

    override fun deserialize(decoder: Decoder): Override {
        val surrogate = decoder.decodeSerializableValue(Surrogate.serializer())
        val count = (surrogate.questionCount as? JsonPrimitive)?.let { primitive ->
            primitive.content.trim().toIntOrNull()
        }
        val difficulty = (surrogate.difficulty as? JsonPrimitive)
            ?.takeIf { it.isString }
            ?.let { Difficulty.fromWire(it.content) }
        return Override(questionCount = count, difficulty = difficulty)
    }
}

/**
 * 完整出题/复习设置（`shared.review_settings` payload；不含本地 savedAt）。
 * 保存与读取都走 [normalized]：补默认值、丢未知字段（序列化器 ignoreUnknownKeys）、清理 overrides。
 */
@Serializable
data class ReviewSettings(
    val schemaVersion: Int = ReviewLimits.SCHEMA_VERSION,
    val quiz: QuizPrefs = QuizPrefs(),
    val review: ReviewPrefs = ReviewPrefs(),
    val overrides: Map<String, Override> = emptyMap(),
) {
    fun normalized(): ReviewSettings {
        val clean = LinkedHashMap<String, Override>()
        for ((key, value) in overrides) {
            if (!isValidOverrideKey(key)) continue
            val normalizedValue = value.normalized()
            if (!normalizedValue.isEmpty) clean[key] = normalizedValue
        }
        return ReviewSettings(
            schemaVersion = ReviewLimits.SCHEMA_VERSION,
            quiz = quiz.normalized(),
            review = review.normalized(),
            overrides = clean,
        )
    }

    companion object {
        const val ANDROID_NOTE_PREFIX = "android:note:"
        const val DESKTOP_GRAPH_PREFIX = "desktop:graph:"

        /** overrides 键仅接受 `desktop:graph:` / `android:note:` 前缀且后缀非空。 */
        fun isValidOverrideKey(key: String): Boolean {
            val android = key.startsWith(ANDROID_NOTE_PREFIX) && key.length > ANDROID_NOTE_PREFIX.length
            val desktop = key.startsWith(DESKTOP_GRAPH_PREFIX) && key.length > DESKTOP_GRAPH_PREFIX.length
            return android || desktop
        }
    }
}

/** 本次会话临时覆盖（不持久化进 Session，只解析进 StudyConfig）。 */
@Serializable
data class StudyOverrides(
    val difficulty: Difficulty? = null,
    val probeCount: Int? = null,
    val checkCount: Int? = null,
    val perPointCount: Int? = null,
    val practiceCount: Int? = null,
)

/** 练习/复习中单个知识点的目标（id 为 itemId 形式：desktop:graph:x / android:note:x）。 */
@Serializable
data class StudyPoint(
    val id: String,
    val title: String,
    val count: Int = 1,
    val difficulty: Difficulty = Difficulty.DEFAULT,
)

@Serializable
data class StudyReviewRef(
    val itemId: String,
    val targetCount: Int = 1,
)

/**
 * 会话创建时解析并冻结的出题配置（Session.study；旧会话为 null → 保持旧行为）。
 * kind: "learn" | "practice" | "review"。
 */
@Serializable
data class StudyConfig(
    val schemaVersion: Int = ReviewLimits.SCHEMA_VERSION,
    val kind: String = ReviewLimits.KIND_LEARN,
    val difficulty: Difficulty = Difficulty.DEFAULT,
    val probeCount: Int = 0,
    val checkCount: Int = 0,
    val practiceCount: Int = 0,
    val points: List<StudyPoint> = emptyList(),
    val review: StudyReviewRef? = null,
) {
    val isReview: Boolean get() = kind == ReviewLimits.KIND_REVIEW
    val isLearn: Boolean get() = kind == ReviewLimits.KIND_LEARN
    val isPractice: Boolean get() = kind == ReviewLimits.KIND_PRACTICE
}

/** 一次自评的历史记录（旧→新，最多 50 条）。 */
@Serializable
data class ReviewHistoryEntry(
    val at: String,
    val rating: Int,
    val questionCount: Int = 0,
    val correctCount: Int = 0,
    val sessionId: String? = null,
    val dueBefore: String = "",
    val dueAfter: String = "",
)

/**
 * 复习条目（`shared.review_item` payload，SPEC §2.2）。
 * 同步时显式写 null（sourceSessionId/sourceTitle/snoozeUntil/history[].sessionId/fsrs.last_review）。
 */
@Serializable
data class ReviewItem(
    val schemaVersion: Int = ReviewLimits.SCHEMA_VERSION,
    val id: String,
    val origin: String,
    val sourceId: String,
    val sourceSessionId: String? = null,
    val sourceTitle: String? = null,
    val title: String,
    val content: String = "",
    val createdAt: String,
    val updatedAt: String,
    val fsrs: FsrsCard,
    val suspended: Boolean = false,
    val snoozeUntil: String? = null,
    val history: List<ReviewHistoryEntry> = emptyList(),
) {
    /** 到期日（本地日历日）：优先 fsrs.dueDay；缺失时由 due 推导。 */
    val dueDay: String
        get() = fsrs.dueDay ?: runCatching { Fsrs.studyDay(fsrs.due) }.getOrDefault("")

    val updatedAtMs: Long get() = ReviewTime.parseMs(updatedAt) ?: 0L

    fun snoozeUntilMs(): Long? = ReviewTime.parseMs(snoozeUntil)

    /** 是否到期（未暂停且 dueDay <= today）。 */
    fun isDue(today: String): Boolean = !suspended && runCatching { Fsrs.isDue(fsrs, today) }.getOrDefault(false)

    /** 是否逾期（未暂停且 dueDay < today）。 */
    fun isOverdue(today: String): Boolean = !suspended && dueDay.isNotEmpty() && dueDay < today

    /** 当前是否处于“稍后提醒”窗口（snoozeUntil 未来）。 */
    fun isSnoozed(nowMs: Long): Boolean = snoozeUntilMs()?.let { it > nowMs } ?: false
}

/** 复习会话本地映射（state.json `sessions`；不参与同步）。 */
@Serializable
data class ReviewSessionMapping(
    val itemId: String,
    val targetCount: Int = 0,
    val difficulty: Difficulty = Difficulty.DEFAULT,
    val createdAt: String = "",
    val completedAt: String? = null,
)

/**
 * 本地 review state 文件（`learnharness-data/review/state.json`，SPEC §2.4）。
 * `settingsSavedAt` / `suppressedIds` / `sessions` / `reconcileInitialized` 仅本地，不进云。
 */
@Serializable
data class ReviewState(
    val version: Int = 1,
    val items: Map<String, ReviewItem> = emptyMap(),
    val settings: ReviewSettings = ReviewSettings(),
    val settingsSavedAt: Long = 0L,
    val suppressedIds: List<String> = emptyList(),
    val sessions: Map<String, ReviewSessionMapping> = emptyMap(),
    val reconcileInitialized: Boolean = false,
) {
    fun normalized(): ReviewState = copy(
        version = 1,
        settings = settings.normalized(),
        suppressedIds = suppressedIds.distinct(),
    )
}

/** Android note ↔ itemId 规则（`android:note:<noteId>`）。 */
object ReviewSources {
    const val ANDROID_PREFIX = "android:note:"

    fun itemIdFor(noteId: String): String = "$ANDROID_PREFIX$noteId"

    /** 接受 note.id 或完整 `android:note:<noteId>`，返回 note.id。 */
    fun noteIdOf(input: String): String {
        val trimmed = input.trim()
        return if (trimmed.startsWith(ANDROID_PREFIX)) trimmed.removePrefix(ANDROID_PREFIX) else trimmed
    }
}
