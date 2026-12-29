package com.mychen.learnharness.review

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * `.ics` 导出快照（SPEC §6.1 `.ics`；与桌面 `src/core/review-ics.ts` 约定对齐）：
 *  - 导出所有未暂停 items（含未来；不按 due 过滤），按 dueDay 升序再 id；
 *  - 全天事件：`DTSTART;VALUE=DATE:yyyyMMdd`，`DTEND;VALUE=DATE:dueDay+1`；
 *  - `UID:<item.id>@learnharness`；`SUMMARY:复习：<title>`；`DESCRIPTION:` 正文（RFC 5545 转义）；
 *  - `VALARM` 仅当 `reminderEnabled == true`：`TRIGGER;RELATED=START:PT{H}H{M}M0S`（H/M 取自 reminderTime，相对午夜）；
 *  - CRLF 全行、75 octet 折叠（续行以单个空格开头，不拆 UTF-8 多字节）、结尾 CRLF。
 * 仅生成快照；后续变化需重新导出（不做系统日历双向同步）。
 */
object ReviewIcs {

    const val PRODID = "-//Qingxue//Review//ZH"
    const val CALENDAR_NAME = "复习计划"
    private const val CRLF = "\r\n"
    private const val MAX_LINE_OCTETS = 75

    private val DTSTAMP_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC)

    /** 生成完整 VCALENDAR 文本（可能没有 VEVENT；调用方通常在没有可导出条目时不导出）。 */
    fun build(items: Collection<ReviewItem>, settings: ReviewSettings, nowMs: Long): String {
        val sorted = items.asSequence()
            .filter { !it.suspended }
            .filter { item -> runCatching { Fsrs.addDays(item.dueDay, 1) }.isSuccess }
            .sortedWith(compareBy({ it.dueDay }, { it.id }))
            .toList()
        val reminderEnabled = settings.review.reminderEnabled
        val normalizedTime = ReviewLimits.normalizeReminderTime(settings.review.reminderTime)
        val hour = normalizedTime.substring(0, 2).toInt()
        val minute = normalizedTime.substring(3, 5).toInt()
        val trigger = "TRIGGER;RELATED=START:PT${hour}H${minute}M0S"
        val dtstamp = DTSTAMP_FORMAT.format(Instant.ofEpochMilli(nowMs))

        val lines = ArrayList<String>()
        lines += "BEGIN:VCALENDAR"
        lines += "VERSION:2.0"
        lines += "PRODID:$PRODID"
        lines += "CALSCALE:GREGORIAN"
        lines += "METHOD:PUBLISH"
        lines += "X-WR-CALNAME:$CALENDAR_NAME"
        for (item in sorted) {
            val start = icsDate(item.dueDay)
            val end = icsDate(Fsrs.addDays(item.dueDay, 1))
            val summary = "复习：${item.title}"
            lines += "BEGIN:VEVENT"
            lines += "UID:${item.id}@learnharness"
            lines += "DTSTAMP:$dtstamp"
            lines += "DTSTART;VALUE=DATE:$start"
            lines += "DTEND;VALUE=DATE:$end"
            lines += "SUMMARY:${escapeText(summary)}"
            lines += "DESCRIPTION:${escapeText(item.content)}"
            if (reminderEnabled) {
                lines += "BEGIN:VALARM"
                lines += "ACTION:DISPLAY"
                lines += "DESCRIPTION:${escapeText(summary)}"
                lines += trigger
                lines += "END:VALARM"
            }
            lines += "END:VEVENT"
        }
        lines += "END:VCALENDAR"
        return lines.joinToString(separator = CRLF) { foldLine(it) } + CRLF
    }

    /** RFC 5545 TEXT 转义：反斜杠、分号、逗号、换行（`\n`）；CRLF/CR 归一为 `\n`。 */
    fun escapeText(text: String): String {
        val normalized = text.replace("\r\n", "\n").replace('\r', '\n')
        val out = StringBuilder(normalized.length + 8)
        for (ch in normalized) {
            when (ch) {
                '\\' -> out.append("\\\\")
                ';' -> out.append("\\;")
                ',' -> out.append("\\,")
                '\n' -> out.append("\\n")
                else -> out.append(ch)
            }
        }
        return out.toString()
    }

    /** "YYYY-MM-DD" → "YYYYMMDD"（本地日历日；不涉及时区换算）。 */
    private fun icsDate(date: String): String = date.replace("-", "")

    /**
     * 75 octet 行折叠：首行 75 octet 上限，续行以单个空格开头（内容再 74 octet），按 code point 切分不拆多字节。
     */
    fun foldLine(line: String): String {
        if (line.toByteArray(Charsets.UTF_8).size <= MAX_LINE_OCTETS) return line
        val out = StringBuilder(line.length + 8)
        var used = 0
        var first = true
        var index = 0
        while (index < line.length) {
            val codePoint = line.codePointAt(index)
            val piece = String(Character.toChars(codePoint))
            val size = piece.toByteArray(Charsets.UTF_8).size
            val limit = if (first) MAX_LINE_OCTETS else MAX_LINE_OCTETS - 1
            if (used + size > limit) {
                out.append(CRLF).append(' ')
                first = false
                used = 0
            }
            out.append(piece)
            used += size
            index += Character.charCount(codePoint)
        }
        return out.toString()
    }
}
