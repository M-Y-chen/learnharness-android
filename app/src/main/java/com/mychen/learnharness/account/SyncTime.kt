package com.mychen.learnharness.account

import java.time.Instant
import java.time.OffsetDateTime

/**
 * 同步时间格式（互操作重点）：
 *  - 上传：ISO-8601 UTC，`Instant.toString()`（`Z` 结尾）；
 *  - 下载：PostgREST 的 timestamptz 常返回 `...+00:00`，**必须容错解析**；
 *  - 本地 Session/NotePoint/ChatMessage 保持 epoch 毫秒 Long；比较一律用毫秒。
 */
object SyncTime {
    /** 容错解析 ISO-8601 时间（`Z` 或 `+00:00` 等偏移）；失败返回 null。 */
    fun parseMillis(text: String?): Long? {
        val raw = text?.trim().orEmpty()
        if (raw.isEmpty()) return null
        val instant = runCatching { Instant.parse(raw) }
            .getOrElse { runCatching { OffsetDateTime.parse(raw).toInstant() }.getOrNull() }
            ?: return null
        return instant.toEpochMilli()
    }

    /** epoch ms → ISO-8601 UTC（`Z`）。 */
    fun iso(ms: Long): String = Instant.ofEpochMilli(ms).toString()

    /**
     * 固定 3 位毫秒的 ISO-8601 UTC（`yyyy-MM-dd'T'HH:mm:ss.SSS'Z'`），与 JS `toISOString()` 及桌面 review payload 一致。
     * `Instant.toString()` 在整秒时会省略 `.000`；`shared.review_*` 的 `client_updated_at` 用本格式，
     * 保证与 payload.updatedAt（ReviewTime.iso）字符串完全相等（SPEC §2.1）。
     */
    fun isoMillis(ms: Long): String {
        val instant = Instant.ofEpochMilli(ms)
        val utc = java.time.format.DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .withZone(java.time.ZoneOffset.UTC)
        return utc.format(instant)
    }
}
