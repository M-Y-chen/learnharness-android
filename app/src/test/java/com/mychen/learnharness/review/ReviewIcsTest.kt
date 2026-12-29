package com.mychen.learnharness.review

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** `.ics` 导出：字段、转义、CRLF、全天事件、VALARM、多条目、折叠。 */
class ReviewIcsTest {

    private val now = ReviewTime.atLocalTime("2026-12-29", 8, 30)
    private val dtstamp = "20261229T003000Z" // 08:30 +08:00 → 00:30 UTC；由 nowMs 决定，下面按 UTC 断言

    private fun item(
        id: String,
        dueDay: String,
        title: String = "知识点",
        content: String = "内容",
        suspended: Boolean = false,
        history: List<ReviewHistoryEntry> = emptyList(),
    ): ReviewItem = ReviewItem(
        id = id,
        origin = ReviewLimits.ORIGIN_ANDROID,
        sourceId = id.removePrefix("android:note:"),
        sourceTitle = null,
        title = title,
        content = content,
        createdAt = ReviewTime.iso(now),
        updatedAt = ReviewTime.iso(now),
        fsrs = Fsrs.createCard(dueDay, now),
        suspended = suspended,
        history = history,
    )

    private fun icsNow(ms: Long): String = java.time.format.DateTimeFormatter
        .ofPattern("yyyyMMdd'T'HHmmss'Z'")
        .withZone(java.time.ZoneOffset.UTC)
        .format(java.time.Instant.ofEpochMilli(ms))

    private val defaultSettings = ReviewSettings()

    @Test
    fun `calendar contains crlf version prodid and one all day event per item`() {
        val items = listOf(
            item("android:note:n1", "2027-01-03", title = "贝叶斯定理", content = "先验与后验"),
            item("desktop:graph:n_2", "2026-12-30", title = "极限", content = "ε-δ"),
        )
        val ics = ReviewIcs.build(items, defaultSettings, now)

        assertTrue(ics.startsWith("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//Qingxue//Review//ZH\r\n"))
        assertTrue(ics.contains("CALSCALE:GREGORIAN\r\n"))
        assertTrue(ics.contains("METHOD:PUBLISH\r\n"))
        assertTrue(ics.contains("X-WR-CALNAME:复习计划\r\n"))
        assertTrue(ics.endsWith("END:VCALENDAR\r\n"))
        assertFalse("只能使用 CRLF 换行", ics.replace("\r\n", "").contains("\n"))
        assertFalse("不能有裸 CR", ics.replace("\r\n", "").contains("\r"))

        // 按 dueDay 升序：极限（12-30）在前
        assertTrue(ics.indexOf(" SUMMARY:复习：极限".trim()) < ics.indexOf("SUMMARY:复习：贝叶斯定理"))
        assertTrue(ics.contains("UID:desktop:graph:n_2@learnharness\r\n"))
        assertTrue(ics.contains("DTSTAMP:${icsNow(now)}\r\n"))
        assertTrue(ics.contains("DTSTART;VALUE=DATE:20261230\r\n"))
        assertTrue(ics.contains("DTEND;VALUE=DATE:20261231\r\n"))
        assertTrue(ics.contains("DTSTART;VALUE=DATE:20270103\r\n"))
        assertTrue(ics.contains("DTEND;VALUE=DATE:20270104\r\n"))
        assertTrue(ics.contains("SUMMARY:复习：贝叶斯定理\r\n"))
        assertTrue(ics.contains("DESCRIPTION:先验与后验\r\n"))
        // 两个事件各自 VEVENT + VALARM
        assertEquals(2, Regex("BEGIN:VEVENT").findAll(ics).count())
        assertEquals(2, Regex("BEGIN:VALARM").findAll(ics).count())
    }

    @Test
    fun `valarm uses reminder time relative to midnight and is omitted when reminders disabled`() {
        val enabled = ReviewIcs.build(listOf(item("a", "2027-01-03")), defaultSettings, now)
        assertTrue(enabled.contains("BEGIN:VALARM\r\nACTION:DISPLAY\r\nDESCRIPTION:复习：知识点\r\nTRIGGER;RELATED=START:PT20H0M0S\r\nEND:VALARM\r\n"))

        val seven = ReviewSettings(review = ReviewPrefs(reminderTime = "07:05"))
        val ics = ReviewIcs.build(listOf(item("a", "2027-01-03")), seven, now)
        assertTrue(ics.contains("TRIGGER;RELATED=START:PT7H5M0S\r\n"))

        val midnight = ReviewSettings(review = ReviewPrefs(reminderTime = "00:00"))
        assertTrue(ReviewIcs.build(listOf(item("a", "2027-01-03")), midnight, now).contains("TRIGGER;RELATED=START:PT0H0M0S\r\n"))

        val disabled = ReviewSettings(review = ReviewPrefs(reminderEnabled = false))
        val noAlarm = ReviewIcs.build(listOf(item("a", "2027-01-03")), disabled, now)
        assertFalse(noAlarm.contains("BEGIN:VALARM"))
        assertTrue(noAlarm.contains("BEGIN:VEVENT"))
    }

    @Test
    fun `suspended items are excluded and empty list still yields valid empty calendar`() {
        val items = listOf(
            item("a", "2027-01-03", title = "未暂停"),
            item("b", "2027-01-04", title = "已暂停", suspended = true),
        )
        val ics = ReviewIcs.build(items, defaultSettings, now)
        assertTrue(ics.contains("SUMMARY:复习：未暂停"))
        assertFalse(ics.contains("已暂停"))
        assertEquals(1, Regex("BEGIN:VEVENT").findAll(ics).count())

        val empty = ReviewIcs.build(emptyList(), defaultSettings, now)
        assertTrue(empty.startsWith("BEGIN:VCALENDAR"))
        assertTrue(empty.endsWith("END:VCALENDAR\r\n"))
        assertFalse(empty.contains("BEGIN:VEVENT"))
    }

    @Test
    fun `text escaping covers backslash semicolon comma and newlines`() {
        assertEquals("a\\\\b\\;c\\,d\\ne", ReviewIcs.escapeText("a\\b;c,d\ne"))
        assertEquals("line1\\nline2", ReviewIcs.escapeText("line1\r\nline2"))
        assertEquals("line1\\nline2\\nline3", ReviewIcs.escapeText("line1\rline2\nline3"))
        val ics = ReviewIcs.build(
            listOf(item("a", "2027-01-03", title = "标题;含,逗号\\反斜杠", content = "第一行\n第二行; 和, 逗号")),
            defaultSettings,
            now,
        )
        assertTrue(ics.contains("SUMMARY:复习：标题\\;含\\,逗号\\\\反斜杠\r\n"))
        assertTrue(ics.contains("DESCRIPTION:第一行\\n第二行\\; 和\\, 逗号\r\n"))
    }

    @Test
    fun `long lines are folded to 75 octets without splitting utf8 sequences`() {
        val longContent = "复习内容".repeat(80) + "\n" + "abc".repeat(100)
        val ics = ReviewIcs.build(
            listOf(item("a", "2027-01-03", title = "长标题", content = longContent)),
            defaultSettings,
            now,
        )
        // 所有物理行（不含 CRLF）≤ 75 octets
        val physicalLines = ics.split("\r\n").filter { it.isNotEmpty() }
        for (line in physicalLines) {
            assertTrue("行超长：${line.toByteArray(Charsets.UTF_8).size} octets", line.toByteArray(Charsets.UTF_8).size <= 75)
        }
        // 存在续行（以单个空格开头）
        assertTrue(physicalLines.any { it.startsWith(" ") })
        // 折叠后反折叠还原逻辑内容（去掉 CRLF + 单个空格）
        val unfolded = ics.replace("\r\n ", "")
        assertTrue(unfolded.contains("DESCRIPTION:" + ReviewIcs.escapeText(longContent) + "\r\n"))
        // 中文没有被拆坏：每个物理行都是合法 UTF-8 字符串（Kotlin String 已保证），且还原后内容完整
        assertTrue(unfolded.contains("复习内容".repeat(80)))
    }

    @Test
    fun `escape and fold helpers are pure`() {
        assertEquals("short", ReviewIcs.foldLine("short"))
        val folded = ReviewIcs.foldLine("a".repeat(200))
        val parts = folded.split("\r\n")
        assertTrue(parts.size > 1)
        assertTrue(parts.drop(1).all { it.startsWith(" ") })
        assertEquals(200, parts.sumOf { it.trimStart().length })
        assertTrue(parts.all { it.toByteArray(Charsets.UTF_8).size <= 75 })
    }
}
