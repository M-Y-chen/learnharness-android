package com.mychen.learnharness.review

import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.store.JsonFileStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** 一次 reconcile 的结果。 */
data class ReconcileResult(
    val changed: Boolean = false,
    val added: Int = 0,
    val updated: Int = 0,
    val removed: Int = 0,
)

/** 一次评分的存储结果。 */
data class ReviewRateResult(
    val item: ReviewItem,
    val preview: Map<Int, FsrsCard>,
    val nextDueDay: String,
)

/**
 * 复习数据存储（`filesDir/learnharness-data/review/state.json`，SPEC §2.4 / §3 / §4）。
 *
 *  - 原子写（临时文件 + fsync + rename），旧版保留 `.bak`；主文件损坏时回退 `.bak`；
 *  - 所有写操作在锁内同步完成并落盘，随后更新 [state]（StateFlow）；ViewModel/SyncEngine/Receiver 共享同一实例；
 *  - `reconcile` 只处理 Android 自己的来源（`android:note:*`），桌面来源条目不受影响；
 *  - 每次本地更新 `updatedAt = max(now, old + 1)`（单调递增，避免同毫秒 LWW 冲突）；
 *  - 同步应用远端条目时“原样保存 payload，不改写字段”；tombstone 采用 → 删除 + suppressedIds；
 *  - 账号清空/换号调用 [clearAll]。
 *
 * 进程内多个调用方（AppContainer 的共享实例、通知 Receiver、同步引擎）通过 [shared] 拿到同一个实例，
 * 避免同一文件多个内存副本互相覆盖。测试可直接构造独立实例模拟不同设备。
 */
class ReviewStore(
    directory: File,
    private val clock: () -> Long = System::currentTimeMillis,
    private val files: JsonFileStore = JsonFileStore(),
) {
    private val directoryRef = directory
    private val stateFile: File get() = File(directoryRef, "state.json")

    /** 本地 state 文件格式：省略 null（与桌面 state.json/设置 payload 语义一致；item 上云时另用显式 null）。 */
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val _state = MutableStateFlow(ReviewState())
    val state: StateFlow<ReviewState> = _state.asStateFlow()

    @Volatile
    private var loaded = false

    /** 内存中的损坏恢复标记（跨进程持久化在 `state.recovery` 边车文件；由 SyncEngine 消费）。 */
    @Volatile
    private var recoveryPending = false

    /** 损坏恢复边车标记文件：存在表示“上次 main/.bak 都不可读，需先忘掉旧同步快照并重拉云端，绝不发 tombstone”。 */
    private val recoveryMarkerFile: File get() = File(directoryRef, "state.recovery")

    val isLoaded: Boolean get() = loaded

    // -----------------------------------------------------------------------
    // 加载
    // -----------------------------------------------------------------------

    /**
     * 从磁盘加载：
     *  - 主文件可读 → 直接使用；
     *  - 主文件损坏、`.bak` 可读 → 回退上一版并恢复主文件（不算损坏恢复）；
     *  - 主/备都不可读 → 空状态 + 损坏恢复标记（[hasRecoveryPending]）：
     *    不把它当成“本地全部删除”，同步层会忘掉旧 review 快照并重拉云端（避免向云端推送全部 tombstone）；
     *    在恢复完成前 reconcile 不自动新建条目（避免以新 updatedAt 覆盖远端 FSRS/历史）。
     */
    @Synchronized
    fun load(): ReviewState {
        val loadedState = readState()
        if (loadedState.corrupt) {
            recoveryPending = true
            runCatching {
                recoveryMarkerFile.parentFile?.mkdirs()
                recoveryMarkerFile.writeText("1", Charsets.UTF_8)
            }
        }
        // 损坏恢复的空状态：视为已初始化（之后未同步到远端的新来源按 new 排期，而不是存量 stock）。
        val decoded = loadedState.state?.normalized()
            ?: ReviewState(reconcileInitialized = loadedState.corrupt).normalized()
        loaded = true
        _state.value = decoded
        return decoded
    }

    /** 是否存在未处理的损坏恢复标记（内存或边车文件；跨进程有效）。 */
    fun hasRecoveryPending(): Boolean {
        if (!loaded) load()
        return recoveryPending || recoveryMarkerFile.isFile
    }

    /** 同步层在“忘掉旧 review 快照并完成重拉”后消费标记；返回此前是否有待处理标记。 */
    @Synchronized
    fun consumeRecoveryPending(): Boolean {
        val pending = recoveryPending || recoveryMarkerFile.isFile
        recoveryPending = false
        runCatching { if (recoveryMarkerFile.isFile) recoveryMarkerFile.delete() }
        return pending
    }

    /** 当前内存状态；尚未加载时先加载。 */
    fun currentState(): ReviewState = if (loaded) _state.value else load()

    // -----------------------------------------------------------------------
    // reconcile（自动收录/更新/删除 Android 来源）
    // -----------------------------------------------------------------------

    /**
     * 按当前 notes 来源 reconcile Android 侧条目（SPEC §3.1）：
     *  1. 已入队的 Android 来源条目：来源缺失 → 删除 + suppressed；标题/内容/来源会话等变化 → 更新并更新 updatedAt；否则不动；
     *  2. autoEnroll=false：结束（不新增）；
     *  3. autoEnroll=true：对来源存在、无条目、且不在 suppressedIds 的来源：
     *     - reconcileInitialized=false → 本批按 stock 排期，完成后置 true；
     *     - 否则 → new 排期。
     * 返回值表示是否有变化（调用方据此触发同步）。
     */
    @Synchronized
    fun reconcileWithSources(notes: List<NotePoint>, nowMs: Long = clock()): ReconcileResult {
        val current = currentState()
        val sourceMap = LinkedHashMap<String, NotePoint>()
        for (note in notes) sourceMap[ReviewSources.itemIdFor(note.id)] = note

        val items = current.items.toMutableMap()
        val suppressed = current.suppressedIds.toMutableSet()
        var added = 0
        var updated = 0
        var removed = 0
        val nowIso = ReviewTime.iso(nowMs)

        // 1) 已有 Android 来源条目：更新或删除（autoEnroll 关闭也执行）
        for ((id, item) in current.items) {
            if (item.origin != ReviewLimits.ORIGIN_ANDROID) continue
            val source = sourceMap[id]
            if (source == null) {
                items.remove(id)
                suppressed += id
                removed++
                continue
            }
            val title = sourceTitleFor(source)
            val content = source.content
            val sessionId = source.sessionId.trim().ifEmpty { null }
            val sessionTitle = source.sessionTitle.trim().ifEmpty { null }
            val sourceChanged = item.title != title ||
                item.content != content ||
                item.sourceSessionId != sessionId ||
                item.sourceTitle != sessionTitle
            if (sourceChanged) {
                items[id] = item.copy(
                    title = title,
                    content = content,
                    sourceSessionId = sessionId,
                    sourceTitle = sessionTitle,
                    updatedAt = ReviewTime.bump(item.updatedAt, nowMs),
                )
                updated++
            }
        }

        // 损坏恢复待处理（主/备都不可读）：在同步层忘掉旧快照并重拉云端之前，不自动新建条目，
        // 避免以新 updatedAt 覆盖云端已有的 FSRS/历史。现有条目/来源更新/删除逻辑仍照常执行。
        val recoveryBlocked = recoveryPending || recoveryMarkerFile.isFile

        // 2) 自动收录（只新增；已有条目/暂停条目不动）
        var nextInitialized = current.reconcileInitialized
        if (current.settings.review.autoEnroll && !recoveryBlocked) {
            val missing = sourceMap.entries.filter { (id, _) -> id !in items && id !in suppressed }
            val stock = !current.reconcileInitialized
            if (missing.isNotEmpty()) {
                val today = safeStudyDay(nowMs)
                val limit = current.settings.review.dailyNewLimit.coerceAtLeast(1)
                val existing = items.values
                val dueDays = if (stock) {
                    ReviewQueuePlanner.stockSchedule(missing.size, today, limit, existing)
                } else {
                    ReviewQueuePlanner.newSchedule(missing.size, today, limit, existing)
                }
                for ((index, entry) in missing.withIndex()) {
                    val (id, note) = entry
                    val dueDay = dueDays.getOrNull(index) ?: Fsrs.addDays(today, 1)
                    items[id] = newItem(
                        itemId = id,
                        source = note,
                        dueDay = dueDay,
                        nowMs = nowMs,
                        nowIso = nowIso,
                    )
                    added++
                }
            }
            // 与桌面一致：autoEnroll 开启时，本轮 reconcile（即使本批 0 个来源/全部 suppressed）即视为完成初始化。
            // 这样“全新安装/空库先 reconcile 一次 → 之后新学到的知识点”走 new 排期（次日首次复习），
            // 而首批实际回收的存量（升级/已有知识要点）仍按 stock 分散到 7 天。
            nextInitialized = true
        }

        if (added == 0 && updated == 0 && removed == 0 && nextInitialized == current.reconcileInitialized) {
            return ReconcileResult(changed = false)
        }
        val next = current.copy(
            items = items,
            suppressedIds = suppressed.toList(),
            reconcileInitialized = nextInitialized,
        )
        if (next == current) return ReconcileResult(changed = false)
        if (!commit(next)) return ReconcileResult(changed = false)
        return ReconcileResult(changed = true, added = added, updated = updated, removed = removed)
    }

    // -----------------------------------------------------------------------
    // 手动加入 / 移除 / 暂停 / 稍后 / 明天
    // -----------------------------------------------------------------------

    /**
     * 手动加入一个来源（忽略 suppressed 与 autoEnroll；按 new 排期；不清除 reconcile 初始化标记）。
     * 已存在则恢复（清 suppressed）并原样返回；返回 null 表示写入失败。
     */
    @Synchronized
    fun addManual(note: NotePoint, nowMs: Long = clock()): ReviewItem? {
        val current = currentState()
        val id = ReviewSources.itemIdFor(note.id)
        val existing = current.items[id]
        if (existing != null) {
            if (id in current.suppressedIds) {
                if (!commit(current.copy(suppressedIds = current.suppressedIds - id))) return null
            }
            return existing
        }
        val today = safeStudyDay(nowMs)
        val dueDay = ReviewQueuePlanner.nextNewDay(
            today = today,
            dailyNewLimit = current.settings.review.dailyNewLimit,
            existing = current.items.values,
        )
        val item = newItem(
            itemId = id,
            source = note,
            dueDay = dueDay,
            nowMs = nowMs,
            nowIso = ReviewTime.iso(nowMs),
        )
        val next = current.copy(
            items = current.items + (id to item),
            suppressedIds = current.suppressedIds - id,
        )
        return if (commit(next)) item else null
    }

    /** 手动移除条目：删除 + 记入 suppressedIds（防止自动收录再创建）。 */
    @Synchronized
    fun removeItem(itemId: String): Boolean {
        val current = currentState()
        if (itemId !in current.items) return false
        val next = current.copy(
            items = current.items - itemId,
            suppressedIds = if (itemId in current.suppressedIds) {
                current.suppressedIds
            } else {
                current.suppressedIds + itemId
            },
        )
        return commit(next)
    }

    /** 暂停/恢复：只改 suspended 并更新 updatedAt（保留状态/历史/snooze）。 */
    @Synchronized
    fun setSuspended(itemId: String, suspended: Boolean, nowMs: Long = clock()): Boolean {
        val current = currentState()
        val item = current.items[itemId] ?: return false
        if (item.suspended == suspended) return true
        val updated = item.copy(
            suspended = suspended,
            updatedAt = ReviewTime.bump(item.updatedAt, nowMs),
        )
        return commit(current.copy(items = current.items + (itemId to updated)))
    }

    /** 稍后提醒（10 分钟 / 1 小时等）：写 snoozeUntil=now+minutes，更新 updatedAt。 */
    @Synchronized
    fun snooze(itemId: String, minutes: Int, nowMs: Long = clock()): Boolean {
        if (minutes !in ReviewLimits.SNOOZE_MINUTES) return false
        val current = currentState()
        val item = current.items[itemId] ?: return false
        val until = nowMs + minutes * 60_000L
        val updated = item.copy(
            snoozeUntil = ReviewTime.iso(until),
            updatedAt = ReviewTime.bump(item.updatedAt, nowMs),
        )
        return commit(current.copy(items = current.items + (itemId to updated)))
    }

    /**
     * 明天再提醒：仅对当前已到期/逾期的未暂停条目生效；把 dueDay 改到本地明天（fsrs.due = 明天本地 00:00），
     * 清空 snoozeUntil；不改 FSRS 记忆参数/历史。
     */
    @Synchronized
    fun remindTomorrow(itemId: String, nowMs: Long = clock()): Boolean {
        val current = currentState()
        val item = current.items[itemId] ?: return false
        if (item.suspended) return false
        val today = safeStudyDay(nowMs)
        if (!item.isDue(today)) return false
        val tomorrow = Fsrs.addDays(today, 1)
        val fsrs = item.fsrs.copy(
            due = Fsrs.localMidnight(tomorrow),
            dueDay = tomorrow,
        )
        val updated = item.copy(
            fsrs = fsrs,
            snoozeUntil = null,
            updatedAt = ReviewTime.bump(item.updatedAt, nowMs),
        )
        return commit(current.copy(items = current.items + (itemId to updated)))
    }

    /**
     * 复习测试加速：「立即到期」单个条目（只改到期日/清 snooze，不改 FSRS 记忆字段/历史/掌握度）。
     *
     *  - 条目不存在或已暂停 → false，不改数据；
     *  - 已到期（`isDue(today)`，含逾期）且无 snooze → true，不写盘、不更新 updatedAt（已是「立即到期」）；
     *  - 其余情况（未到期，或已到期但有 snooze，无论 snooze 是否到点）→ dueDay = 本地今天、
     *    fsrs.due = 今天本地 00:00，清空 snoozeUntil，更新 updatedAt（逾期且有 snooze 的也归一到今天）；
     *  - stability/difficulty/state/reps/last_review/lapses/history 等其余字段原样保留，之后 [rate] 仍按真实 FSRS 重新排期；
     *  - 通过 [commit] 原子落盘并更新 [state]；写入失败返回 false（内存状态不变）。
     */
    @Synchronized
    fun forceDue(itemId: String, nowMs: Long = clock()): Boolean {
        val current = currentState()
        val item = current.items[itemId] ?: return false
        if (item.suspended) return false
        val updated = forceDueItem(item, safeStudyDay(nowMs), nowMs) ?: return true
        return commit(current.copy(items = current.items + (itemId to updated)))
    }

    /**
     * 复习测试加速：「全部立即到期」。
     *
     * 对所有未暂停条目应用与 [forceDue] 相同的规则：未到期的改为本地今天到期并清 snooze，
     * 已到期但有 snooze 的也归一到今天并清 snooze；已到期且无 snooze 的跳过
     * （不写盘、不 bump updatedAt）；暂停条目完全不动。有变更时只做一次 [commit]；
     * 返回实际修改的条目数。
     * 返回 0 表示没有需要修改的条目，或唯一一次写入失败（失败时内存状态不变）。
     * 不修改 settings / sessions / suppressedIds / reconcileInitialized 等其余状态；重复调用幂等。
     */
    @Synchronized
    fun forceAllDue(nowMs: Long = clock()): Int {
        val current = currentState()
        val today = safeStudyDay(nowMs)
        val items = current.items.toMutableMap()
        var changed = 0
        for ((id, item) in current.items) {
            if (item.suspended) continue
            val updated = forceDueItem(item, today, nowMs) ?: continue
            items[id] = updated
            changed++
        }
        if (changed == 0) return 0
        if (!commit(current.copy(items = items))) return 0
        return changed
    }

    // -----------------------------------------------------------------------
    // 设置 / overrides
    // -----------------------------------------------------------------------

    /**
     * 保存完整设置：规范化、settingsSavedAt=now；autoEnroll 从 false→true 时重置 reconcileInitialized=false。
     * 返回保存后的规范化设置；写入失败返回 null。
     */
    @Synchronized
    fun saveSettings(settings: ReviewSettings, nowMs: Long = clock()): ReviewSettings? {
        val current = currentState()
        val normalized = settings.normalized()
        val turnedOn = !current.settings.review.autoEnroll && normalized.review.autoEnroll
        val next = current.copy(
            settings = normalized,
            // 与桌面一致：settingsSavedAt 单调递增（max(now, old+1)）。
            // 远端 adopt 后 savedAt = 远端时间；下一次本机保存至少 +1，避免同毫秒/时钟回拨/远端时钟略快时被旧远端覆盖。
            settingsSavedAt = ReviewTime.nextUpdatedAtMs(ReviewTime.iso(current.settingsSavedAt), nowMs),
            reconcileInitialized = if (turnedOn) false else current.reconcileInitialized,
        )
        return if (commit(next)) normalized else null
    }

    /** 设置单个知识点覆盖；null 或空覆盖 = 清除。更新 settingsSavedAt=now。 */
    @Synchronized
    fun setOverride(itemId: String, override: Override?, nowMs: Long = clock()): Boolean {
        if (!ReviewSettings.isValidOverrideKey(itemId)) return false
        val current = currentState()
        val overrides = current.settings.overrides.toMutableMap()
        val normalized = override?.normalized()
        if (normalized == null || normalized.isEmpty) {
            overrides.remove(itemId)
        } else {
            overrides[itemId] = normalized
        }
        val nextSettings = current.settings.copy(overrides = overrides).normalized()
        val next = current.copy(
            settings = nextSettings,
            // 同 saveSettings：settingsSavedAt 单调递增（max(now, old+1)），保证本机 override 修改不会被旧远端设置覆盖。
            settingsSavedAt = ReviewTime.nextUpdatedAtMs(ReviewTime.iso(current.settingsSavedAt), nowMs),
        )
        return commit(next)
    }

    // -----------------------------------------------------------------------
    // 复习会话映射 / 评分
    // -----------------------------------------------------------------------

    /** 开始复习会话时记录本地映射（`sessions`；不参与同步）。 */
    @Synchronized
    fun recordSessionStart(
        sessionId: String,
        itemId: String,
        targetCount: Int,
        difficulty: Difficulty,
        nowMs: Long = clock(),
    ): Boolean {
        val current = currentState()
        if (itemId !in current.items) return false
        if (current.sessions.containsKey(sessionId)) return true
        val mapping = ReviewSessionMapping(
            itemId = itemId,
            targetCount = targetCount,
            difficulty = difficulty,
            createdAt = ReviewTime.iso(nowMs),
            completedAt = null,
        )
        return commit(current.copy(sessions = current.sessions + (sessionId to mapping)))
    }

    /**
     * 应用复习自评（SPEC §4）：
     *  - rating 1..4；item 必须存在；同一 sessionId 不可重复评分；
     *  - `before = item.fsrs`；`after = Fsrs.rate(before, rating, now)`；history 追加（≤50，旧→新）；
     *    清空 snoozeUntil；`updatedAt = max(now, old+1)`；写入 Mapping.completedAt。
     * 返回更新后的条目、四档预览、下次到期日；失败返回 null。
     */
    @Synchronized
    fun rate(
        itemId: String,
        rating: Int,
        questionCount: Int,
        correctCount: Int,
        sessionId: String? = null,
        targetCount: Int? = null,
        difficulty: Difficulty? = null,
        nowMs: Long = clock(),
    ): ReviewRateResult? {
        if (rating !in ReviewSelfAssessment.RATING_RANGE) return null
        val current = currentState()
        val item = current.items[itemId] ?: return null
        if (sessionId != null) {
            if (item.history.any { it.sessionId == sessionId }) return null
            if (current.sessions[sessionId]?.completedAt != null) return null
        }
        val before = item.fsrs
        val after = runCatching { Fsrs.rate(before, rating, nowMs) }.getOrNull() ?: return null
        val dueBefore = before.dueDay ?: runCatching { Fsrs.studyDay(before.due) }.getOrDefault("")
        val dueAfter = after.dueDay ?: runCatching { Fsrs.studyDay(after.due) }.getOrDefault("")
        val answered = questionCount.coerceAtLeast(0)
        val correct = correctCount.coerceIn(0, answered)
        val entry = ReviewHistoryEntry(
            at = ReviewTime.iso(nowMs),
            rating = rating,
            questionCount = answered,
            correctCount = correct,
            sessionId = sessionId,
            dueBefore = dueBefore,
            dueAfter = dueAfter,
        )
        val history = (item.history + entry).takeLast(ReviewLimits.MAX_HISTORY)
        val nowIso = ReviewTime.iso(nowMs)
        val nextSessions = if (sessionId != null) {
            val existing = current.sessions[sessionId]
            val mapping = (existing ?: ReviewSessionMapping(
                itemId = itemId,
                targetCount = targetCount ?: 0,
                difficulty = difficulty ?: Difficulty.DEFAULT,
                createdAt = nowIso,
                completedAt = null,
            )).copy(
                itemId = existing?.itemId ?: itemId,
                targetCount = existing?.targetCount?.takeIf { it > 0 } ?: (targetCount ?: 0),
                difficulty = difficulty ?: existing?.difficulty ?: Difficulty.DEFAULT,
                completedAt = nowIso,
            )
            current.sessions + (sessionId to mapping)
        } else {
            current.sessions
        }
        val updated = item.copy(
            fsrs = after,
            history = history,
            snoozeUntil = null,
            updatedAt = ReviewTime.bump(item.updatedAt, nowMs),
        )
        val next = current.copy(items = current.items + (itemId to updated), sessions = nextSessions)
        if (!commit(next)) return null
        // 四档预览基于评分前的卡（各档“下次日期”= 本次选择该档将得到的结果；与桌面 rateReviewItem 语义一致）；
        // 其中 preview[rating].dueDay == nextDueDay。
        val preview = runCatching { Fsrs.preview(before, nowMs) }.getOrDefault(emptyMap())
        return ReviewRateResult(item = updated, preview = preview, nextDueDay = dueAfter)
    }

    /** 该会话是否已评分（history 含同 sessionId 或映射 completedAt 非空）。 */
    fun isSessionRated(sessionId: String, item: ReviewItem?): Boolean {
        if (item != null && item.history.any { it.sessionId == sessionId }) return true
        return currentState().sessions[sessionId]?.completedAt != null
    }

    // -----------------------------------------------------------------------
    // 提醒清空
    // -----------------------------------------------------------------------

    /** 清空指定条目的 snoozeUntil（稍后提醒发出后 / 过期清理）；更新 updatedAt。 */
    @Synchronized
    fun clearSnooze(itemIds: Collection<String>, nowMs: Long = clock()): Boolean {
        val current = currentState()
        var changed = false
        val items = current.items.toMutableMap()
        for (id in itemIds) {
            val item = items[id] ?: continue
            if (item.snoozeUntil == null) continue
            items[id] = item.copy(
                snoozeUntil = null,
                updatedAt = ReviewTime.bump(item.updatedAt, nowMs),
            )
            changed = true
        }
        if (!changed) return false
        return commit(current.copy(items = items))
    }

    /** 清空已过期的 snoozeUntil（应用打开时；不做补发）。返回是否有变化。 */
    @Synchronized
    fun clearExpiredSnoozes(nowMs: Long = clock()): Boolean {
        val expired = currentState().items.values
            .filter { item -> item.snoozeUntilMs()?.let { it <= nowMs } ?: false }
            .map { it.id }
        if (expired.isEmpty()) return false
        return clearSnooze(expired, nowMs)
    }

    // -----------------------------------------------------------------------
    // 同步应用（不触发本地“脏”语义；由 SyncEngine 判断 LWW）
    // -----------------------------------------------------------------------

    /** 应用远端 item：原样保存 payload（不改写任何字段，包括 updatedAt）。内容完全相同则不写盘。 */
    @Synchronized
    fun applyRemoteItem(item: ReviewItem): Boolean {
        val current = currentState()
        if (current.items[item.id] == item) return true
        return commit(current.copy(items = current.items + (item.id to item)))
    }

    /** 采用远端 tombstone：移除本地条目并加入 suppressedIds（防止自动收录再次创建）。 */
    @Synchronized
    fun applyRemoteTombstone(itemId: String): Boolean {
        val current = currentState()
        val suppressed = if (itemId in current.suppressedIds) current.suppressedIds else current.suppressedIds + itemId
        val next = current.copy(items = current.items - itemId, suppressedIds = suppressed)
        if (next == current) return true
        return commit(next)
    }

    /**
     * 应用远端复习设置：规范化后保存；settingsSavedAt = 远端时间；autoEnroll 关→开时重置 reconcileInitialized。
     */
    @Synchronized
    fun applyRemoteSettings(settings: ReviewSettings, savedAtMs: Long): Boolean {
        val current = currentState()
        val normalized = settings.normalized()
        val turnedOn = !current.settings.review.autoEnroll && normalized.review.autoEnroll
        if (current.settings == normalized && current.settingsSavedAt == savedAtMs && !turnedOn) return true
        val next = current.copy(
            settings = normalized,
            settingsSavedAt = savedAtMs,
            reconcileInitialized = if (turnedOn) false else current.reconcileInitialized,
        )
        return commit(next)
    }

    // -----------------------------------------------------------------------
    // 清空（清空本地数据 / 换号）
    // -----------------------------------------------------------------------

    /**
     * 清空本地 review 数据（含 state.json / .bak），重置为空状态；不触碰云端。
     * 空状态视为“首次自动收录已完成”（reconcileInitialized=true）：清空后新学到的知识点走 new 排期（次日首次复习），
     * 而不是被当成存量 stock 分摊；之后若开启 autoEnroll（关→开）仍会重置为 false 重新按存量处理。
     */
    @Synchronized
    fun clearAll(): Boolean {
        val mainDeleted = runCatching { if (stateFile.isFile) stateFile.delete() else true }.getOrDefault(false)
        runCatching { files.backupFile(stateFile).takeIf { it.isFile }?.delete() }
        runCatching { if (recoveryMarkerFile.isFile) recoveryMarkerFile.delete() }
        recoveryPending = false
        loaded = true
        _state.value = ReviewState(reconcileInitialized = true)
        return mainDeleted
    }

    // -----------------------------------------------------------------------
    // 内部实现
    // -----------------------------------------------------------------------

    /**
     * [forceDue] / [forceAllDue] 的单条规则；返回 null 表示无需变更（已到期且无 snooze）或已暂停。
     * 需要变更时统一写入 due/dueDay = 今天、清空 snoozeUntil、bump updatedAt；
     * 绝不触碰 FSRS 记忆字段/history。
     */
    private fun forceDueItem(item: ReviewItem, today: String, nowMs: Long): ReviewItem? {
        if (item.suspended) return null
        if (item.isDue(today) && item.snoozeUntil == null) return null
        return item.copy(
            fsrs = item.fsrs.copy(
                due = Fsrs.localMidnight(today),
                dueDay = today,
            ),
            snoozeUntil = null,
            updatedAt = ReviewTime.bump(item.updatedAt, nowMs),
        )
    }

    private fun commit(next: ReviewState): Boolean {
        val ok = runCatching {
            files.writeAtomically(stateFile, json.encodeToString(ReviewState.serializer(), next))
        }.isSuccess
        if (ok) {
            loaded = true
            _state.value = next
        }
        return ok
    }

    private data class LoadedState(val state: ReviewState?, val corrupt: Boolean)

    private fun readState(): LoadedState {
        val backupFile = files.backupFile(stateFile)
        val mainText = files.readText(stateFile)
        if (mainText != null) {
            val decoded = runCatching { json.decodeFromString(ReviewState.serializer(), mainText) }.getOrNull()
            if (decoded != null) return LoadedState(decoded, corrupt = false)
        }
        val backupText = files.readText(backupFile)
        if (backupText != null) {
            val decoded = runCatching { json.decodeFromString(ReviewState.serializer(), backupText) }.getOrNull()
            if (decoded != null) {
                // 用备份恢复主文件；不能把损坏的主文件再写回备份。
                runCatching { files.writeAtomically(stateFile, backupText, backupCurrent = false) }
                return LoadedState(decoded, corrupt = false)
            }
        }
        // 区分“文件不存在（全新安装/已清空）”与“文件存在但主/备都不可读（损坏）”。
        val corrupt = stateFile.isFile || backupFile.isFile || mainText != null || backupText != null
        return LoadedState(null, corrupt)
    }

    private fun newItem(
        itemId: String,
        source: NotePoint,
        dueDay: String,
        nowMs: Long,
        nowIso: String,
    ): ReviewItem = ReviewItem(
        schemaVersion = ReviewLimits.SCHEMA_VERSION,
        id = itemId,
        origin = ReviewLimits.ORIGIN_ANDROID,
        sourceId = source.id,
        sourceSessionId = source.sessionId.trim().ifEmpty { null },
        sourceTitle = source.sessionTitle.trim().ifEmpty { null },
        title = sourceTitleFor(source),
        content = source.content,
        createdAt = nowIso,
        updatedAt = nowIso,
        fsrs = Fsrs.createCard(dueDay, nowMs),
        suspended = false,
        snoozeUntil = null,
        history = emptyList(),
    )

    private fun sourceTitleFor(source: NotePoint): String {
        val title = source.title.trim()
        if (title.isNotEmpty()) return title
        val firstLine = source.content.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
            .orEmpty()
        return firstLine.take(MAX_FALLBACK_TITLE).ifBlank { "未命名知识点" }
    }

    private fun safeStudyDay(nowMs: Long): String =
        runCatching { Fsrs.studyDay(nowMs) }.getOrElse { ReviewTime.localDay(nowMs) }

    companion object {
        private const val MAX_FALLBACK_TITLE = 60

        private val sharedInstances = ConcurrentHashMap<String, ReviewStore>()

        /**
         * 进程内共享实例（同一目录返回同一 ReviewStore）：ViewModel / SyncEngine / 通知 Receiver 共用，
         * 避免同一 state.json 多个内存副本互相覆盖。测试可用构造器创建独立实例。
         */
        fun shared(directory: File): ReviewStore {
            val key = runCatching { directory.canonicalPath }.getOrDefault(directory.absolutePath)
            return sharedInstances.computeIfAbsent(key) {
                ReviewStore(File(key))
            }
        }
    }
}
