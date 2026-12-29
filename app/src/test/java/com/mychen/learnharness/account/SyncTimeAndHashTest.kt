package com.mychen.learnharness.account

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class SyncTimeAndHashTest {

    @Test
    fun `parseMillis tolerates PostgREST plus zero offset and Z`() {
        val expected = Instant.parse("2026-12-27T10:00:01.123Z").toEpochMilli()
        assertEquals(expected, SyncTime.parseMillis("2026-12-27T10:00:01.123Z"))
        assertEquals(expected, SyncTime.parseMillis("2026-12-27T10:00:01.123+00:00"))
        assertEquals(expected, SyncTime.parseMillis(" 2026-12-27T10:00:01.123+00:00 "))
        // 非 UTC 偏移按时刻换算
        assertEquals(expected, SyncTime.parseMillis("2026-12-27T18:00:01.123+08:00"))
        // 无小数、微秒（Postgres 6 位）
        assertEquals(Instant.parse("2026-12-27T10:00:01Z").toEpochMilli(), SyncTime.parseMillis("2026-12-27T10:00:01+00:00"))
        assertEquals(
            Instant.parse("2026-12-27T10:00:01.123456Z").toEpochMilli(),
            SyncTime.parseMillis("2026-12-27T10:00:01.123456+00:00"),
        )
    }

    @Test
    fun `parseMillis returns null for invalid input`() {
        assertNull(SyncTime.parseMillis(null))
        assertNull(SyncTime.parseMillis(""))
        assertNull(SyncTime.parseMillis("   "))
        assertNull(SyncTime.parseMillis("not-a-date"))
        assertNull(SyncTime.parseMillis("2026-12-27T10:00:01")) // 无时区
        assertNull(SyncTime.parseMillis("1700000000000"))
    }

    @Test
    fun `iso formats UTC with Z and roundtrips to epoch millis`() {
        val ms = 1_700_000_000_123L
        val iso = SyncTime.iso(ms)
        assertEquals("2023-11-14T22:13:20.123Z", iso)
        assertTrue(iso.endsWith("Z"))
        assertEquals(ms, SyncTime.parseMillis(iso))
        // 与 Instant.toString() 一致（服务端接受）
        assertEquals(Instant.ofEpochMilli(ms).toString(), iso)
    }

    @Test
    fun `isoMillis always formats three millisecond digits like js toISOString`() {
        // 整秒：iso 省略 .000；isoMillis 固定 .000（review payload.updatedAt 与 client_updated_at 需字符串相等）
        val wholeSecond = Instant.parse("2026-12-29T01:02:03Z").toEpochMilli()
        assertEquals("2026-12-29T01:02:03Z", SyncTime.iso(wholeSecond))
        assertEquals("2026-12-29T01:02:03.000Z", SyncTime.isoMillis(wholeSecond))
        assertEquals(wholeSecond, SyncTime.parseMillis(SyncTime.isoMillis(wholeSecond)))
        // 毫秒非零：与 iso 相同
        val withMillis = Instant.parse("2026-12-29T01:02:03.456Z").toEpochMilli()
        assertEquals("2026-12-29T01:02:03.456Z", SyncTime.isoMillis(withMillis))
        assertEquals(SyncTime.iso(withMillis), SyncTime.isoMillis(withMillis))
    }

    @Test
    fun `hash is independent of object key order like Postgres jsonb`() {
        val a = Json.parseToJsonElement("{\"id\":\"s1\",\"title\":\"标题\",\"nested\":{\"b\":2,\"a\":1},\"messages\":[{\"role\":\"user\",\"content\":\"hi\"}]}")
        val b = Json.parseToJsonElement("{\"messages\":[{\"content\":\"hi\",\"role\":\"user\"}],\"nested\":{\"a\":1,\"b\":2},\"title\":\"标题\",\"id\":\"s1\"}")
        assertEquals(SyncHashing.hashElement(a), SyncHashing.hashElement(b))
        assertEquals("{\"id\":\"s1\",\"messages\":[{\"content\":\"hi\",\"role\":\"user\"}],\"nested\":{\"a\":1,\"b\":2},\"title\":\"标题\"}", SyncHashing.canonicalJson(a))
    }

    @Test
    fun `hash detects content changes and array order`() {
        val base = Json.parseToJsonElement("{\"a\":1,\"b\":\"x\",\"arr\":[1,2]}")
        val changed = Json.parseToJsonElement("{\"a\":1,\"b\":\"y\",\"arr\":[1,2]}")
        val reorderedArray = Json.parseToJsonElement("{\"a\":1,\"b\":\"x\",\"arr\":[2,1]}")
        assertNotEquals(SyncHashing.hashElement(base), SyncHashing.hashElement(changed))
        assertNotEquals(SyncHashing.hashElement(base), SyncHashing.hashElement(reorderedArray))
        // 数字 1 与字符串 "1" 必须不同
        assertNotEquals(
            SyncHashing.hashElement(Json.parseToJsonElement("{\"a\":1}")),
            SyncHashing.hashElement(Json.parseToJsonElement("{\"a\":\"1\"}")),
        )
    }

    @Test
    fun `sha256 hex is 64 lowercase chars and matches known value`() {
        val hash = SyncHashing.sha256Hex("abc")
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", hash)
        assertEquals(64, hash.length)
        assertFalse(hash.any { it.isUpperCase() })
        assertEquals("deleted", SyncHashing.DELETED_HASH)
    }
}
