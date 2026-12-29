package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.domain.ProviderPreset
import com.mychen.learnharness.domain.SessionRecovery
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.review.ReviewLimits
import com.mychen.learnharness.review.ReviewSettings
import com.mychen.learnharness.review.ReviewStore
import com.mychen.learnharness.review.ReviewTime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

data class SyncRunResult(
    val success: Boolean,
    val error: String? = null,
    val retryable: Boolean = false,
    val summary: SyncSummary = SyncSummary(),
    val cloudConversations: List<CloudConversation> = emptyList(),
    /** 本次拉取是否看到了 account.secrets（即使为空/失败之前已拉取完成）。 */
    val vaultSeen: Boolean = false,
    val remoteVaultPresent: Boolean = false,
    val remoteVaultPayload: JsonElement? = null,
    val remoteVaultClientUpdatedAtMs: Long? = null,
    /** 本轮是否应用/删除了远端 review 数据（或采用推送返回的 review 行）：调用方据此刷新 Review UI 并重排提醒。 */
    val reviewChanged: Boolean = false,
)

/**
 * 安卓端云同步引擎（docs/account-sync-architecture.md §7/§8）：
 *
 * 同步周期：拉取全量 → 合并远端（推送前）→ 推送本地脏记录（≤200/批）→ 处理返回行 → 记录 lastSyncedAt。
 *  - 元数据是「上次已同步快照」；本地删除保持旧快照，本地缺失 + 快照非删除 → 推送 tombstone；
 *    tombstone 成功后才写 deleted=true 快照并保留（空设备不会误复活）；
 *  - LWW：整条记录；采用远端条件 `R.ts > L.ts` 或（`R.ts == L.ts` 且 L 非 dirty）；无 L 时总采用 R；
 *    `client_updated_at` 为上次同步时刻（tombstone 取本次 now）；同时间戳 dirty 本地推送以 `>=` 胜出；
 *  - 推送返回与本地状态不一致（被拒/远端较新）→ 采用返回行；
 *  - 远端 payload 无法解析/版本过高 → 不覆盖本地、不更新元数据，记录错误下轮重试；
 *  - 未知 collection（含 desktop.*）忽略；settings/secrets 永不产生 tombstone，远端 tombstone 忽略且不自动回推；
 *  - 换账号硬门槛：metadata.userId 必须等于当前登录 uid，否则不运行；
 *  - `shared.conversation` 为只读云列表：不修改本机原生会话；接受远端 canonical tombstone 后，若本地会话后续更新
 *    （updatedAt > tombstone 时间）才重新生成并复活。
 *
 * 调用方（AccountManager）保证同一时刻只运行一个周期，并负责把 account.secrets 交给 VaultManager。
 */
class SyncEngine(
    private val repository: LearnRepository,
    private val metaStore: SyncMetaStore,
    private val settingsProvider: () -> ModelSettings,
    private val applySettings: (ModelSettings) -> Unit,
    private val clock: () -> Long = System::currentTimeMillis,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    /** 复习数据存储（可选；为 null 时忽略 shared.review_* 集合，既有行为不变）。 */
    private val reviewStore: ReviewStore? = null,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = true
    }

    /** 复习设置 payload：overrides 中未设置的字段省略（与桌面一致，不写 null）。 */
    private val settingsJson = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    private data class LocalRecord(val ts: Long, val payload: JsonElement, val hash: String)

    private data class LocalEffective(val ts: Long, val dirty: Boolean)

    private data class Applied(
        val ok: Boolean,
        val hash: String = "",
        val error: String = "",
        /** 是否真的改变了本地状态（用于 reviewChanged：同内容重复采用不触发 UI 刷新/提醒重排）。 */
        val changed: Boolean = true,
    )

    suspend fun sync(api: SyncApi, expectedUserId: String): SyncRunResult = withContext(ioDispatcher) {
        val loadedMeta = metaStore.load() ?: SyncMeta()
        if (loadedMeta.userId != expectedUserId) {
            // 账号隔离硬门槛：绝不把旧账号/未绑定的本机数据上传到当前账号。
            return@withContext SyncRunResult(
                success = false,
                error = "账号绑定不一致，已停止同步以保护本机数据。请重新登录并确认。",
            )
        }
        var meta = loadedMeta
        val errors = ArrayList<String>()
        var pulled = 0
        var pushed = 0
        var deleted = 0
        var reviewChanged = false

        // 损坏恢复（review state.json 与 .bak 同时不可读）：不能把空状态当成“本地全部删除”。
        // 与桌面 syncReset 对齐：忘掉旧 review 快照（不推 tombstone），本轮从云端重新拉取回填；
        // 成功落盘新元数据后消费恢复标记（若 pull 失败/元数据保存失败则保留标记，下轮继续保护）。
        var reviewRecoveryPending = reviewStore != null &&
            runCatching { reviewStore!!.hasRecoveryPending() }.getOrDefault(false)
        if (reviewRecoveryPending) {
            meta = meta.copy(
                records = meta.records - SyncCollections.SHARED_REVIEW_ITEM - SyncCollections.SHARED_REVIEW_SETTINGS,
            )
        }

        // 1) 拉取全量
        val pull = api.pullAll()
        if (pull is ApiOutcome.Failure) {
            return@withContext SyncRunResult(
                success = false,
                error = pull.message.ifBlank { "同步失败，请稍后重试。" },
                retryable = pull.retryable,
            )
        }
        val rows = (pull as ApiOutcome.Success).value
        val remoteMap: Map<String, Map<String, RemoteRecord>> = rows
            .filter { it.collection in SyncCollections.ANDROID_COLLECTIONS }
            .groupBy { it.collection }
            .mapValues { (_, list) -> list.associateBy { it.recordId } }
        val vaultRow = remoteMap[SyncCollections.ACCOUNT_SECRETS]?.get(SyncCollections.SECRETS_RECORD_ID)
        val vaultPresent = vaultRow != null && !vaultRow.deleted && vaultRow.payload != null
        val vaultPayload = if (vaultPresent) vaultRow?.payload else null
        val vaultTs = vaultRow?.clientUpdatedAtMs

        val now = clock()

        // 2) 合并远端（在推送之前）：会话 → 要点 → 云端只读会话 → 复习条目
        for (collection in DELETABLE_ORDER) {
            if (collection == SyncCollections.SHARED_REVIEW_ITEM && reviewStore == null) continue
            val remote = remoteMap[collection].orEmpty()
            if (remote.isEmpty()) continue
            var snapshots = meta.records[collection].orEmpty().toMutableMap()
            val alive = collectLocalAliveMap(collection, meta, now)
            for ((id, row) in remote) {
                val local = alive[id]
                val snapshot = snapshots[id]
                // 只读拉取到的他端 canonical（desktop:* 或没有本地 android.session 快照的 android:*）
                // 没有「本地已删除」语义：本地无记录时视为无本地状态，绝不当成待推 tombstone，也不因 L.ts=now 拒绝采用更新的远端。
                val effective = effectiveLocal(local, snapshot, now, deletable = true).let { effective ->
                    if (collection == SyncCollections.SHARED_CONVERSATION &&
                        local == null &&
                        !isLocallyOwned(collection, id, meta)
                    ) {
                        null
                    } else {
                        effective
                    }
                }
                // 同一时间戳且内容完全相同（例如新设备刚拉回的会话重新生成的 canonical 与云端一致）：
                // 采用远端等同于 no-op，可直接标记为已同步，避免无意义回推。
                val remoteHash = if (!row.deleted) row.payload?.let { SyncHashing.hashElement(it) } else null
                val sameContent = local != null && remoteHash != null && remoteHash == local.hash
                val adopt = effective == null ||
                    row.clientUpdatedAtMs > effective.ts ||
                    (row.clientUpdatedAtMs == effective.ts && (!effective.dirty || sameContent))
                if (!adopt) continue
                if (row.deleted) {
                    val tombstoneChanged = applyTombstone(collection, id)
                    if (collection == SyncCollections.SHARED_REVIEW_ITEM && tombstoneChanged) reviewChanged = true
                    snapshots[id] = RecordSnapshot(row.clientUpdatedAtMs, SyncHashing.DELETED_HASH, true)
                    deleted++
                } else {
                    val payload = row.payload
                    if (payload == null) {
                        errors += "云端${SyncCollections.label(collection)}记录缺少内容，已跳过（不会覆盖本地）。"
                        continue
                    }
                    val applied = applyAlive(collection, id, payload, row.clientUpdatedAtMs, now)
                    if (applied.ok) {
                        snapshots[id] = RecordSnapshot(row.clientUpdatedAtMs, applied.hash, false)
                        pulled++
                        if (collection == SyncCollections.SHARED_REVIEW_ITEM && applied.changed) reviewChanged = true
                    } else {
                        errors += "云端${SyncCollections.label(collection)}记录无法应用（${applied.error}），已跳过，下轮会重试。"
                    }
                }
            }
            meta = meta.copy(records = meta.records + (collection to snapshots))
        }

        // 设置：仅非敏感字段；远端 tombstone 忽略（记录元数据、不删除本机、不自动回推）。
        val remoteSettings = remoteMap[SyncCollections.ANDROID_SETTINGS]?.get(SyncCollections.SETTINGS_RECORD_ID)
        if (remoteSettings != null) {
            val current = settingsProvider()
            val localAlive = if (current.savedAt > 0L) {
                val payload = settingsPayload(current)
                LocalRecord(current.savedAt, payload, SyncHashing.hashElement(payload))
            } else {
                null
            }
            val snapshot = meta.records[SyncCollections.ANDROID_SETTINGS]?.get(SyncCollections.SETTINGS_RECORD_ID)
            if (remoteSettings.deleted) {
                meta = withSnapshot(
                    meta,
                    SyncCollections.ANDROID_SETTINGS,
                    SyncCollections.SETTINGS_RECORD_ID,
                    RecordSnapshot(remoteSettings.clientUpdatedAtMs, SyncHashing.DELETED_HASH, true),
                )
            } else {
                val effective = effectiveLocal(localAlive, snapshot, now, deletable = false)
                val adopt = effective == null ||
                    remoteSettings.clientUpdatedAtMs > effective.ts ||
                    (remoteSettings.clientUpdatedAtMs == effective.ts && !effective.dirty)
                if (adopt) {
                    val payload = remoteSettings.payload
                    if (payload == null) {
                        errors += "云端设置记录缺少内容，已跳过（不会覆盖本地）。"
                    } else {
                        val applied = applyRemoteSettings(payload, remoteSettings.clientUpdatedAtMs)
                        if (applied.ok) {
                            meta = withSnapshot(
                                meta,
                                SyncCollections.ANDROID_SETTINGS,
                                SyncCollections.SETTINGS_RECORD_ID,
                                RecordSnapshot(remoteSettings.clientUpdatedAtMs, applied.hash, false),
                            )
                            pulled++
                        } else {
                            errors += "云端设置记录无法应用（${applied.error}），已跳过。"
                        }
                    }
                }
            }
        }

        // 复习设置（settings 类）：与 android.settings 同语义——无本地保存只拉不推；
        // 远端 tombstone 忽略且不覆盖本地（记录元数据，不自动回推）。
        val remoteReviewSettings = remoteMap[SyncCollections.SHARED_REVIEW_SETTINGS]?.get(SyncCollections.SETTINGS_RECORD_ID)
        if (reviewStore != null && remoteReviewSettings != null) {
            val reviewState = runCatching { reviewStore.currentState() }.getOrNull()
            val localReviewAlive = if (reviewState != null && reviewState.settingsSavedAt > 0L) {
                val payload = reviewSettingsPayload(reviewState.settings)
                LocalRecord(reviewState.settingsSavedAt, payload, SyncHashing.hashElement(payload))
            } else {
                null
            }
            val reviewSnapshot = meta.records[SyncCollections.SHARED_REVIEW_SETTINGS]?.get(SyncCollections.SETTINGS_RECORD_ID)
            if (remoteReviewSettings.deleted) {
                meta = withSnapshot(
                    meta,
                    SyncCollections.SHARED_REVIEW_SETTINGS,
                    SyncCollections.SETTINGS_RECORD_ID,
                    RecordSnapshot(remoteReviewSettings.clientUpdatedAtMs, SyncHashing.DELETED_HASH, true),
                )
            } else {
                val effective = effectiveLocal(localReviewAlive, reviewSnapshot, now, deletable = false)
                val adopt = effective == null ||
                    remoteReviewSettings.clientUpdatedAtMs > effective.ts ||
                    (remoteReviewSettings.clientUpdatedAtMs == effective.ts && !effective.dirty)
                if (adopt) {
                    val payload = remoteReviewSettings.payload
                    if (payload == null) {
                        errors += "云端复习设置记录缺少内容，已跳过（不会覆盖本地）。"
                    } else {
                        val applied = applyRemoteReviewSettings(payload, remoteReviewSettings.clientUpdatedAtMs)
                        if (applied.ok) {
                            meta = withSnapshot(
                                meta,
                                SyncCollections.SHARED_REVIEW_SETTINGS,
                                SyncCollections.SETTINGS_RECORD_ID,
                                RecordSnapshot(remoteReviewSettings.clientUpdatedAtMs, applied.hash, false),
                            )
                            pulled++
                            if (applied.changed) reviewChanged = true
                        } else {
                            errors += "云端复习设置记录无法应用（${applied.error}），已跳过。"
                        }
                    }
                }
            }
        }

        // 合并结果先落盘（即使随后推送失败，已采用的远端/已删除的本地不会重复处理）。
        val metaSavedAfterPull = metaStore.save(meta)
        if (!metaSavedAfterPull) {
            errors += "无法保存同步元数据，本次仍会尝试上传；若失败请检查存储空间。"
        }
        if (reviewRecoveryPending && metaSavedAfterPull) {
            // 旧 review 快照已在 meta 中遗忘并落盘、远端 review 条目/设置已在 pull 阶段尝试回填 → 消费恢复标记。
            runCatching { reviewStore?.consumeRecoveryPending() }
            reviewRecoveryPending = false
            // 视为一次 review 状态变化：通知调用方刷新 UI + reconcile（回填后为尚未同步过的新来源补建条目）+ 重排提醒。
            reviewChanged = true
        }

        // 3) 推送本地脏记录
        val pushTs = clock()
        val candidates = ArrayList<PushRecord>()
        val expectedHashes = HashMap<Pair<String, String>, String>()
        val returnedCanonical = HashMap<String, JsonElement>()

        for (collection in DELETABLE_ORDER) {
            if (collection == SyncCollections.SHARED_REVIEW_ITEM && reviewStore == null) continue
            val alive = collectLocalAliveMap(collection, meta, pushTs)
            val snapshots = meta.records[collection].orEmpty()
            for ((id, record) in alive) {
                val snapshot = snapshots[id]
                // 已采用更新的远端 canonical（例如其他设备编辑）时不回推本地旧版本；本地会话后续更新会重新生成。
                if (collection == SyncCollections.SHARED_CONVERSATION &&
                    snapshot != null && !snapshot.deleted && record.ts < snapshot.clientUpdatedAt
                ) {
                    continue
                }
                val dirty = snapshot == null || snapshot.hash != record.hash || snapshot.deleted
                if (dirty) {
                    candidates += PushRecord(collection, id, record.payload, false, record.ts)
                    expectedHashes[collection to id] = record.hash
                }
            }
            // 本地缺失 + 上次已同步快照非删除 → 待推 tombstone（时间取本次 now）。
            for ((id, snapshot) in snapshots) {
                if (id in alive) continue
                if (snapshot.deleted) continue
                // 只有本机/本平台拥有的记录才能因本地缺失而发 tombstone：
                //  - shared.conversation 仅限 android:<sessionId> 且元数据里确有对应 android.session 快照（曾在本机存在）；
                //  - desktop:* 以及仅从云端只读拉取到的他端 canonical 一律只读保留，绝不推送 tombstone；
                //  - settings/secrets 不在 DELETABLE_ORDER 中，永不产生 tombstone。
                if (!isLocallyOwned(collection, id, meta)) continue
                candidates += PushRecord(collection, id, null, true, pushTs)
                expectedHashes[collection to id] = SyncHashing.DELETED_HASH
            }
        }

        // 设置：仅用户显式保存过（savedAt > 0）才上传；不产生 tombstone。
        val currentSettings = settingsProvider()
        if (currentSettings.savedAt > 0L) {
            val payload = settingsPayload(currentSettings)
            val hash = SyncHashing.hashElement(payload)
            val snapshot = meta.records[SyncCollections.ANDROID_SETTINGS]?.get(SyncCollections.SETTINGS_RECORD_ID)
            val suppressedByRemoteTombstone = snapshot != null && snapshot.deleted &&
                currentSettings.savedAt <= snapshot.clientUpdatedAt
            val dirty = snapshot == null || snapshot.hash != hash ||
                (snapshot.deleted && currentSettings.savedAt > snapshot.clientUpdatedAt)
            if (dirty && !suppressedByRemoteTombstone) {
                candidates += PushRecord(
                    SyncCollections.ANDROID_SETTINGS,
                    SyncCollections.SETTINGS_RECORD_ID,
                    payload,
                    false,
                    currentSettings.savedAt,
                )
                expectedHashes[SyncCollections.ANDROID_SETTINGS to SyncCollections.SETTINGS_RECORD_ID] = hash
            }
        }

        // 复习设置：仅本地显式保存过（settingsSavedAt > 0）才上传；不产生 tombstone。
        if (reviewStore != null) {
            val reviewState = runCatching { reviewStore.currentState() }.getOrNull()
            if (reviewState != null && reviewState.settingsSavedAt > 0L) {
                val payload = reviewSettingsPayload(reviewState.settings)
                val hash = SyncHashing.hashElement(payload)
                val snapshot = meta.records[SyncCollections.SHARED_REVIEW_SETTINGS]?.get(SyncCollections.SETTINGS_RECORD_ID)
                val suppressedByRemoteTombstone = snapshot != null && snapshot.deleted &&
                    reviewState.settingsSavedAt <= snapshot.clientUpdatedAt
                val dirty = snapshot == null || snapshot.hash != hash ||
                    (snapshot.deleted && reviewState.settingsSavedAt > snapshot.clientUpdatedAt)
                if (dirty && !suppressedByRemoteTombstone) {
                    candidates += PushRecord(
                        SyncCollections.SHARED_REVIEW_SETTINGS,
                        SyncCollections.SETTINGS_RECORD_ID,
                        payload,
                        false,
                        reviewState.settingsSavedAt,
                    )
                    expectedHashes[SyncCollections.SHARED_REVIEW_SETTINGS to SyncCollections.SETTINGS_RECORD_ID] = hash
                }
            }
        }

        candidates.sortWith(
            compareBy<PushRecord>({ collectionOrder(it.collection) }, { it.recordId }),
        )

        var pushFailure: ApiOutcome.Failure? = null
        for (chunk in candidates.chunked(PUSH_BATCH_SIZE)) {
            when (val outcome = api.push(chunk)) {
                is ApiOutcome.Failure -> {
                    pushFailure = outcome
                }

                is ApiOutcome.Success -> {
                    val returnedByKey = outcome.value.associateBy { it.collection to it.recordId }
                    for (candidate in chunk) {
                        val key = candidate.collection to candidate.recordId
                        val row = returnedByKey[key] ?: continue
                        val coll = candidate.collection
                        val expected = expectedHashes[key] ?: continue
                        val sameTime = row.clientUpdatedAtMs == candidate.clientUpdatedAtMs
                        val sameDeleted = row.deleted == candidate.deleted
                        val samePayload = if (candidate.deleted) {
                            row.deleted
                        } else {
                            row.payload != null && SyncHashing.hashElement(row.payload) == expected
                        }
                        if (sameTime && sameDeleted && samePayload) {
                            // 推送成功：快照 = 推送的状态（tombstone 保留 deleted=true 快照，避免空设备误复活）。
                            meta = withSnapshot(
                                meta,
                                coll,
                                candidate.recordId,
                                RecordSnapshot(
                                    clientUpdatedAt = row.clientUpdatedAtMs,
                                    hash = if (row.deleted) SyncHashing.DELETED_HASH else expected,
                                    deleted = row.deleted,
                                ),
                            )
                            if (row.deleted) deleted++ else pushed++
                            if (coll == SyncCollections.SHARED_CONVERSATION && !row.deleted) {
                                row.payload?.let { returnedCanonical[candidate.recordId] = it }
                            }
                        } else {
                            // 被拒（远端较新）或状态不一致：采用返回行。
                            if (row.deleted) {
                                if (coll != SyncCollections.ANDROID_SETTINGS && coll != SyncCollections.SHARED_REVIEW_SETTINGS) {
                                    val tombstoneChanged = applyTombstone(coll, candidate.recordId)
                                    deleted++
                                    if (coll == SyncCollections.SHARED_REVIEW_ITEM && tombstoneChanged) reviewChanged = true
                                }
                                meta = withSnapshot(
                                    meta,
                                    coll,
                                    candidate.recordId,
                                    RecordSnapshot(row.clientUpdatedAtMs, SyncHashing.DELETED_HASH, true),
                                )
                                if (coll == SyncCollections.SHARED_CONVERSATION) returnedCanonical.remove(candidate.recordId)
                            } else {
                                val payload = row.payload
                                if (payload == null) {
                                    errors += "云端返回的${SyncCollections.label(coll)}记录缺少内容，未采用（下轮重试）。"
                                    continue
                                }
                                val applied = if (coll == SyncCollections.ANDROID_SETTINGS) {
                                    applyRemoteSettings(payload, row.clientUpdatedAtMs)
                                } else {
                                    applyAlive(coll, candidate.recordId, payload, row.clientUpdatedAtMs, pushTs)
                                }
                                if (applied.ok) {
                                    meta = withSnapshot(
                                        meta,
                                        coll,
                                        candidate.recordId,
                                        RecordSnapshot(row.clientUpdatedAtMs, applied.hash, false),
                                    )
                                    pulled++
                                    if (coll == SyncCollections.SHARED_CONVERSATION) {
                                        returnedCanonical[candidate.recordId] = payload
                                    }
                                    if ((coll == SyncCollections.SHARED_REVIEW_ITEM || coll == SyncCollections.SHARED_REVIEW_SETTINGS) &&
                                        applied.changed
                                    ) {
                                        reviewChanged = true
                                    }
                                } else {
                                    errors += "云端返回的${SyncCollections.label(coll)}记录无法应用（${applied.error}），未更新同步状态，下轮重试。"
                                }
                            }
                        }
                    }
                    metaStore.save(meta)
                }
            }
            if (pushFailure != null) break
        }

        if (pushFailure != null) {
            return@withContext SyncRunResult(
                success = false,
                error = pushFailure.message.ifBlank { "同步失败，请稍后重试。" },
                retryable = pushFailure.retryable,
                summary = SyncSummary(
                    pushed = pushed,
                    pulled = pulled,
                    deleted = deleted,
                    cloudConversations = 0,
                    recordErrors = errors,
                ),
                vaultSeen = true,
                remoteVaultPresent = vaultPresent,
                remoteVaultPayload = vaultPayload,
                remoteVaultClientUpdatedAtMs = vaultTs,
                reviewChanged = reviewChanged,
            )
        }

        // 4) 记录 lastSyncedAt
        meta = meta.copy(lastSyncedAt = clock())
        metaStore.save(meta)

        val cloud = buildCloudConversations(meta, remoteMap[SyncCollections.SHARED_CONVERSATION].orEmpty(), returnedCanonical, pushTs)
        SyncRunResult(
            success = true,
            summary = SyncSummary(
                pushed = pushed,
                pulled = pulled,
                deleted = deleted,
                cloudConversations = cloud.size,
                recordErrors = errors,
            ),
            cloudConversations = cloud,
            vaultSeen = true,
            remoteVaultPresent = vaultPresent,
            remoteVaultPayload = vaultPayload,
            remoteVaultClientUpdatedAtMs = vaultTs,
            reviewChanged = reviewChanged,
        )
    }

    // -----------------------------------------------------------------------
    // 本地有效状态
    // -----------------------------------------------------------------------

    private fun effectiveSession(session: Session, now: Long): Session {
        val updated = session.updatedAt.takeIf { it > 0L } ?: session.createdAt.takeIf { it > 0L } ?: now
        val created = session.createdAt.takeIf { it > 0L } ?: updated
        return session.copy(
            createdAt = created,
            updatedAt = updated,
            messages = session.messages.map { message ->
                if (message.createdAt > 0L) message else message.copy(createdAt = created)
            },
        )
    }

    private fun effectiveNote(note: NotePoint, now: Long): NotePoint {
        val updated = note.updatedAt.takeIf { it > 0L } ?: note.createdAt.takeIf { it > 0L } ?: now
        val created = note.createdAt.takeIf { it > 0L } ?: updated
        return note.copy(createdAt = created, updatedAt = updated)
    }

    /** 当前本机某集合的「本地有效记录」（payload + 时间戳 + 哈希）。settings/secrets 不在此生成。 */
    private fun collectLocalAliveMap(collection: String, meta: SyncMeta, now: Long): Map<String, LocalRecord> {
        val out = LinkedHashMap<String, LocalRecord>()
        when (collection) {
            SyncCollections.ANDROID_SESSION -> {
                for (session in repository.sessions.value) {
                    val effective = effectiveSession(session, now)
                    val payload = json.encodeToJsonElement(Session.serializer(), effective)
                    out[effective.id] = LocalRecord(effective.updatedAt, payload, SyncHashing.hashElement(payload))
                }
            }

            SyncCollections.ANDROID_NOTE -> {
                for (note in repository.notes.value) {
                    val effective = effectiveNote(note, now)
                    val payload = json.encodeToJsonElement(NotePoint.serializer(), effective)
                    out[effective.id] = LocalRecord(effective.updatedAt, payload, SyncHashing.hashElement(payload))
                }
            }

            SyncCollections.SHARED_CONVERSATION -> {
                val notes = repository.notes.value
                for (session in repository.sessions.value) {
                    val effective = effectiveSession(session, now)
                    val id = CanonicalConversation.canonicalId(session.id)
                    val snapshot = meta.records[SyncCollections.SHARED_CONVERSATION]?.get(id)
                    // 云端 canonical 已被删除（例如另一台设备删除会话）且本机会话此后未更新：
                    // 不重新生成/回推，直到本机会话 updatedAt 晚于 tombstone 时间才复活。
                    if (snapshot != null && snapshot.deleted && effective.updatedAt <= snapshot.clientUpdatedAt) continue
                    val payload = CanonicalConversation.build(effective, notes)
                    out[id] = LocalRecord(effective.updatedAt, payload, SyncHashing.hashElement(payload))
                }
            }

            SyncCollections.ANDROID_SETTINGS -> {
                val settings = settingsProvider()
                if (settings.savedAt > 0L) {
                    val payload = settingsPayload(settings)
                    out[SyncCollections.SETTINGS_RECORD_ID] =
                        LocalRecord(settings.savedAt, payload, SyncHashing.hashElement(payload))
                }
            }

            SyncCollections.SHARED_REVIEW_ITEM -> {
                val store = reviewStore ?: return out
                val state = runCatching { store.currentState() }.getOrNull() ?: return out
                for (item in state.items.values) {
                    // 本地记录时间取 payload.updatedAt；本地每次修改保证 updatedAt = client_updated_at（单调递增）。
                    val ts = SyncTime.parseMillis(item.updatedAt)
                    val payload = json.encodeToJsonElement(ReviewItem.serializer(), item)
                    out[item.id] = LocalRecord(ts ?: 0L, payload, SyncHashing.hashElement(payload))
                }
            }

            SyncCollections.SHARED_REVIEW_SETTINGS -> {
                val store = reviewStore ?: return out
                val state = runCatching { store.currentState() }.getOrNull() ?: return out
                if (state.settingsSavedAt > 0L) {
                    val payload = reviewSettingsPayload(state.settings)
                    out[SyncCollections.SETTINGS_RECORD_ID] =
                        LocalRecord(state.settingsSavedAt, payload, SyncHashing.hashElement(payload))
                }
            }

            else -> Unit
        }
        return out
    }

    private fun effectiveLocal(
        alive: LocalRecord?,
        snapshot: RecordSnapshot?,
        now: Long,
        deletable: Boolean,
    ): LocalEffective? {
        if (alive != null) {
            val dirty = snapshot == null || snapshot.hash != alive.hash || snapshot.deleted
            return LocalEffective(alive.ts, dirty)
        }
        if (snapshot == null) return null
        if (!deletable) return null
        return if (!snapshot.deleted) {
            // 本地缺失 + 旧快照非删除：待推 tombstone（L.ts 取本次 now；元数据保持旧快照直到推送成功）。
            LocalEffective(now, dirty = true)
        } else {
            LocalEffective(snapshot.clientUpdatedAt, dirty = false)
        }
    }

    /**
     * 记录是否由本机/本平台拥有（决定本地缺失时能否按「本地删除」推 tombstone）：
     *  - android.session / android.note：由安卓端创建与维护，元数据中的非删除快照代表本机同步过的记录；
     *  - shared.conversation：仅本机 `android:<sessionId>`，且元数据里存在对应 `android.session` 的同步快照
     *    （证明确实曾在本机存在对应会话）。`desktop:*` 或没有本地会话快照的他端 canonical 不属于本机，只读保留；
     *  - settings / secrets 永不因本地缺失而删除。
     */
    private fun isLocallyOwned(collection: String, id: String, meta: SyncMeta): Boolean = when (collection) {
        SyncCollections.ANDROID_SESSION, SyncCollections.ANDROID_NOTE -> true
        SyncCollections.SHARED_CONVERSATION -> {
            val sessionId = CanonicalConversation.androidSessionId(id)
            sessionId != null &&
                meta.records[SyncCollections.ANDROID_SESSION]?.containsKey(sessionId) == true
        }

        // 复习条目两端均可写/可删：本地缺失 + 非删除快照 → 推 tombstone（tombstone 快照保留，空设备不复活）。
        SyncCollections.SHARED_REVIEW_ITEM -> true

        else -> false
    }

    // -----------------------------------------------------------------------
    // 应用远端 / 删除本地
    // -----------------------------------------------------------------------

    /** 应用远端 tombstone；返回是否真的改变了本地状态（review 用：仅实际删除/新 suppress 才算变化）。 */
    private fun applyTombstone(collection: String, id: String): Boolean {
        when (collection) {
            SyncCollections.ANDROID_SESSION -> {
                if (repository.session(id) != null) {
                    // 本机逻辑：删除会话级联删除其知识要点（这些要点会在本轮或下轮按「本地缺失 + 旧快照」推送 tombstone）。
                    repository.deleteSession(id)
                }
                return true
            }

            SyncCollections.ANDROID_NOTE -> {
                if (repository.notes.value.any { it.id == id }) repository.deleteNote(id)
                return true
            }

            SyncCollections.SHARED_REVIEW_ITEM -> {
                // 远端 tombstone 采用：移除本地条目并加 suppressedIds（防止自动收录再次创建）。
                val store = reviewStore ?: return false
                val before = runCatching { store.currentState() }.getOrNull() ?: return false
                val hadItem = before.items.containsKey(id)
                val wasSuppressed = id in before.suppressedIds
                val ok = runCatching { store.applyRemoteTombstone(id) }.getOrDefault(false)
                return ok && (hadItem || !wasSuppressed)
            }

            // canonical 不改本机原生会话；settings 类远端 tombstone 忽略（仅记元数据）；review 设置不在 DELETABLE_ORDER。
            else -> return false
        }
    }

    private fun applyAlive(collection: String, id: String, payload: JsonElement, rowTs: Long, now: Long): Applied =
        when (collection) {
            SyncCollections.ANDROID_SESSION -> applyRemoteSession(id, payload, rowTs)
            SyncCollections.ANDROID_NOTE -> applyRemoteNote(id, payload, rowTs)
            SyncCollections.ANDROID_SETTINGS -> applyRemoteSettings(payload, rowTs)
            SyncCollections.SHARED_CONVERSATION -> applyRemoteCanonical(id, payload)
            SyncCollections.SHARED_REVIEW_ITEM -> applyRemoteReviewItem(id, payload, rowTs)
            SyncCollections.SHARED_REVIEW_SETTINGS -> applyRemoteReviewSettings(payload, rowTs)
            else -> Applied(false, error = "未知集合")
        }

    private fun applyRemoteSession(id: String, payload: JsonElement, rowTs: Long): Applied {
        val parsed = runCatching { json.decodeFromJsonElement(Session.serializer(), payload) }.getOrNull()
            ?: return Applied(false, error = "会话数据无法解析")
        if (parsed.id != id) return Applied(false, error = "会话 id 与记录不一致")
        // 与启动加载一致：远端残留的 STREAMING 恢复为 ERROR（不覆盖已完成的会话数据）。
        val normalized = SessionRecovery.normalize(listOf(parsed)).first()
        val updated = normalized.updatedAt.takeIf { it > 0L } ?: rowTs
        val created = normalized.createdAt.takeIf { it > 0L } ?: updated
        val fixed = normalized.copy(
            createdAt = created,
            updatedAt = updated,
            messages = normalized.messages.map { message ->
                if (message.createdAt > 0L) message else message.copy(createdAt = created)
            },
        )
        if (!repository.addSession(fixed)) return Applied(false, error = "写入本地会话失败")
        val localPayload = json.encodeToJsonElement(Session.serializer(), fixed)
        return Applied(true, hash = SyncHashing.hashElement(localPayload))
    }

    private fun applyRemoteNote(id: String, payload: JsonElement, rowTs: Long): Applied {
        val parsed = runCatching { json.decodeFromJsonElement(NotePoint.serializer(), payload) }.getOrNull()
            ?: return Applied(false, error = "知识要点数据无法解析")
        if (parsed.id != id) return Applied(false, error = "知识要点 id 与记录不一致")
        val updated = parsed.updatedAt.takeIf { it > 0L } ?: parsed.createdAt.takeIf { it > 0L } ?: rowTs
        val created = parsed.createdAt.takeIf { it > 0L } ?: updated
        val fixed = parsed.copy(createdAt = created, updatedAt = updated)
        if (!repository.upsertNote(fixed)) return Applied(false, error = "写入本地知识要点失败")
        val localPayload = json.encodeToJsonElement(NotePoint.serializer(), fixed)
        return Applied(true, hash = SyncHashing.hashElement(localPayload))
    }

    private fun applyRemoteCanonical(id: String, payload: JsonElement): Applied =
        when (val read = CanonicalConversation.read(payload)) {
            is CanonicalReadResult.Ok -> {
                if (read.conversation.id != id) {
                    Applied(false, error = "canonical id 与记录不一致")
                } else {
                    Applied(true, hash = SyncHashing.hashElement(payload))
                }
            }

            CanonicalReadResult.Unsupported -> Applied(false, error = "canonical 版本过高（schemaVersion>1），需要升级应用")
            CanonicalReadResult.Invalid -> Applied(false, error = "canonical 数据无法解析")
        }

    /** 应用远端 android.settings 的非敏感字段：保留本机 apiKey/deepseekAsrKey；savedAt = 远端时间。 */
    private fun applyRemoteSettings(payload: JsonElement, rowTs: Long): Applied {
        val obj = payload as? JsonObject ?: return Applied(false, error = "设置数据不是对象")
        val providerName = obj.string("provider") ?: return Applied(false, error = "设置缺少 provider")
        val provider = ProviderPreset.entries.firstOrNull { it.name == providerName }
            ?: return Applied(false, error = "未知的服务商，已跳过")
        val baseUrl = obj.string("base_url")?.trim().orEmpty()
        val model = obj.string("model")?.trim().orEmpty()
        if (baseUrl.isEmpty() || model.isEmpty()) return Applied(false, error = "设置缺少 base_url 或 model")
        val current = settingsProvider()
        val next = current.copy(
            provider = provider,
            baseUrl = baseUrl,
            model = model,
            savedAt = rowTs,
        )
        if (next != current) {
            val applied = runCatching { applySettings(next) }
            if (applied.isFailure) return Applied(false, error = "写入本地设置失败")
        }
        val localPayload = settingsPayload(settingsProvider())
        return Applied(true, hash = SyncHashing.hashElement(localPayload))
    }

    // -----------------------------------------------------------------------
    // 复习数据（shared.review_item / shared.review_settings）
    // -----------------------------------------------------------------------

    /**
     * 应用远端复习条目：校验 id/schemaVersion/updatedAt 后**原样保存 payload**（不改写字段/updatedAt）。
     * 返回本地实际保存的规范化 JSON 哈希（与本地推送时的编码一致，避免重复推送）。
     */
    private fun applyRemoteReviewItem(id: String, payload: JsonElement, rowTs: Long): Applied {
        val store = reviewStore ?: return Applied(false, error = "复习数据存储不可用")
        val parsed = runCatching { json.decodeFromJsonElement(ReviewItem.serializer(), payload) }.getOrNull()
            ?: return Applied(false, error = "复习条目数据无法解析")
        if (parsed.id != id) return Applied(false, error = "复习条目 id 与记录不一致")
        if (parsed.schemaVersion > ReviewLimits.SCHEMA_VERSION) {
            return Applied(false, error = "复习条目版本过高（schemaVersion>1），需要升级应用")
        }
        if (parsed.title.isBlank()) return Applied(false, error = "复习条目标题为空")
        if (SyncTime.parseMillis(parsed.updatedAt) == null) {
            return Applied(false, error = "复习条目 updatedAt 无效")
        }
        val before = runCatching { store.currentState().items[id] }.getOrNull()
        if (!runCatching { store.applyRemoteItem(parsed) }.getOrDefault(false)) {
            return Applied(false, error = "写入本地复习数据失败")
        }
        val stored = runCatching { store.currentState().items[id] }.getOrNull() ?: parsed
        val localPayload = json.encodeToJsonElement(ReviewItem.serializer(), stored)
        return Applied(
            ok = true,
            hash = SyncHashing.hashElement(localPayload),
            changed = before != stored,
        )
    }

    /** 应用远端复习设置：规范化后保存，settingsSavedAt = 远端时间；不覆盖更新/未保存的本机设置（LWW 由调用方判断）。 */
    private fun applyRemoteReviewSettings(payload: JsonElement, rowTs: Long): Applied {
        val store = reviewStore ?: return Applied(false, error = "复习数据存储不可用")
        val parsed = runCatching { json.decodeFromJsonElement(ReviewSettings.serializer(), payload) }.getOrNull()
            ?: return Applied(false, error = "复习设置数据无法解析")
        if (parsed.schemaVersion > ReviewLimits.SCHEMA_VERSION) {
            return Applied(false, error = "复习设置版本过高（schemaVersion>1），需要升级应用")
        }
        val normalized = parsed.normalized()
        val before = runCatching { store.currentState() }.getOrNull()
        if (!runCatching { store.applyRemoteSettings(normalized, rowTs) }.getOrDefault(false)) {
            return Applied(false, error = "写入本地复习设置失败")
        }
        val after = runCatching { store.currentState() }.getOrNull()
        val stored = after?.settings ?: normalized
        val localPayload = reviewSettingsPayload(stored)
        val changed = before == null || after == null ||
            before.settings != after.settings || before.settingsSavedAt != after.settingsSavedAt
        return Applied(
            ok = true,
            hash = SyncHashing.hashElement(localPayload),
            changed = changed,
        )
    }

    /** 复习设置 payload（完整字段；overrides 未设置字段省略）。 */
    private fun reviewSettingsPayload(settings: ReviewSettings): JsonObject =
        settingsJson.encodeToJsonElement(ReviewSettings.serializer(), settings.normalized()).jsonObject

    // -----------------------------------------------------------------------
    // 云端只读会话列表
    // -----------------------------------------------------------------------

    private fun buildCloudConversations(
        meta: SyncMeta,
        remoteConversations: Map<String, RemoteRecord>,
        returnedCanonical: Map<String, JsonElement>,
        now: Long,
    ): List<CloudConversation> {
        val snapshots = meta.records[SyncCollections.SHARED_CONVERSATION].orEmpty()
        val localAlive = collectLocalAliveMap(SyncCollections.SHARED_CONVERSATION, meta, now)
        val ids = LinkedHashSet<String>()
        ids.addAll(snapshots.keys)
        ids.addAll(localAlive.keys)
        ids.addAll(remoteConversations.keys)
        ids.addAll(returnedCanonical.keys)
        val out = ArrayList<CloudConversation>()
        for (id in ids) {
            val snapshot = snapshots[id] ?: continue
            if (snapshot.deleted) continue
            val local = localAlive[id]
            val remote = remoteConversations[id]
            val returned = returnedCanonical[id]
            val payload: JsonElement? = when {
                local != null && local.hash == snapshot.hash && local.ts == snapshot.clientUpdatedAt -> local.payload
                returned != null && SyncHashing.hashElement(returned) == snapshot.hash -> returned
                remote != null && !remote.deleted && remote.payload != null &&
                    SyncHashing.hashElement(remote.payload) == snapshot.hash -> remote.payload
                local != null && local.hash == snapshot.hash -> local.payload
                remote != null && !remote.deleted -> remote.payload
                else -> local?.payload
            }
            val conversation = (CanonicalConversation.read(payload) as? CanonicalReadResult.Ok)?.conversation
                ?: continue
            if (conversation.id != id) continue
            out += conversation
        }
        return out.sortedByDescending { it.updatedAtMs }
    }

    // -----------------------------------------------------------------------
    // 载荷
    // -----------------------------------------------------------------------

    private fun settingsPayload(settings: ModelSettings): JsonObject = buildJsonObject {
        put("provider", settings.provider.name)
        put("base_url", settings.baseUrl)
        put("model", settings.model)
        putJsonObject("asr") { put("engine", "deepseek_cloud") }
    }

    private fun withSnapshot(meta: SyncMeta, collection: String, id: String, snapshot: RecordSnapshot): SyncMeta {
        val records = meta.records[collection].orEmpty().toMutableMap()
        records[id] = snapshot
        return meta.copy(records = meta.records + (collection to records))
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

    private fun collectionOrder(collection: String): Int = when (collection) {
        SyncCollections.ANDROID_SESSION -> 0
        SyncCollections.ANDROID_NOTE -> 1
        SyncCollections.SHARED_CONVERSATION -> 2
        SyncCollections.ANDROID_SETTINGS -> 3
        SyncCollections.SHARED_REVIEW_ITEM -> 4
        SyncCollections.SHARED_REVIEW_SETTINGS -> 5
        else -> 9
    }

    companion object {
        const val PUSH_BATCH_SIZE = 200
        private val DELETABLE_ORDER = listOf(
            SyncCollections.ANDROID_SESSION,
            SyncCollections.ANDROID_NOTE,
            SyncCollections.SHARED_CONVERSATION,
            SyncCollections.SHARED_REVIEW_ITEM,
        )
    }
}
