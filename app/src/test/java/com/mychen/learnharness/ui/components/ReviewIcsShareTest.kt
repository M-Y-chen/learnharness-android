package com.mychen.learnharness.ui.components

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.ui.screens.resetFileProviderCache
import org.junit.Before
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File

/** .ics 导出分享：cache 写入 + FileProvider URI + ACTION_SEND/chooser 标志。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReviewIcsShareTest {

    private val ics = "BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//LearnHarness//Review//ZH\r\nEND:VCALENDAR\r\n"

    private fun isWindows(): Boolean = System.getProperty("os.name").orEmpty().startsWith("Windows")

    @Before
    fun resetFileProviderStrategyCache() {
        // FileProvider 静态 PathStrategy 缓存跨测试方法共享，而每个测试的临时 cacheDir 不同。
        resetFileProviderCache()
    }

    @Test
    fun `writeToCache writes utf8 ics into review-exports under cacheDir`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val file = ReviewIcsShare.writeToCache(app, ics)

        assertEquals(File(app.cacheDir, "review-exports/review.ics"), file)
        assertTrue(file.exists())
        assertEquals(ics, file.readText(Charsets.UTF_8))
        // 不是公共存储：位于应用 cacheDir 下
        assertTrue(file.canonicalPath.startsWith(app.cacheDir.canonicalPath))
    }

    @Test
    fun `buildSendIntent sets calendar mime stream clip and read permission`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val uri = Uri.parse("content://com.mychen.qingxue.fileprovider/review_exports/review.ics")

        val chooser = ReviewIcsShare.buildSendIntent(app, uri)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertEquals(ReviewIcsShare.SHARE_TITLE, chooser.getStringExtra(Intent.EXTRA_TITLE))
        assertTrue("application context 启动分享需 NEW_TASK", (chooser.flags and Intent.FLAG_ACTIVITY_NEW_TASK) != 0)
        assertTrue((chooser.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)

        val send = IntentCompat.getParcelableExtra(chooser, Intent.EXTRA_INTENT, Intent::class.java)
        assertNotNull(send)
        assertEquals(Intent.ACTION_SEND, send!!.action)
        assertEquals("text/calendar", send.type)
        assertTrue((send.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
        assertEquals(uri, IntentCompat.getParcelableExtra(send, Intent.EXTRA_STREAM, Uri::class.java))
        assertNotNull(send.clipData)
        assertEquals(uri, send.clipData!!.getItemAt(0).uri)
        assertTrue(send.getStringExtra(Intent.EXTRA_SUBJECT)!!.contains("复习计划"))
    }

    @Test
    fun `share returns true and starts chooser for valid cache content`() {
        // androidx.core 1.17.0 FileProvider 的 SimplePathStrategy 用字面量 '/' 做根路径前缀判断；
        // Windows 宿主上 Robolectric 的 canonicalPath 是 '\'，必然报 Failed to find configured root。
        // 真机/Linux 正常；该用例仅在非 Windows 环境执行（buildSendIntent 用例跨平台覆盖 Intent 结构）。
        Assume.assumeFalse(
            "FileProvider 1.17 在 Windows 宿主 Robolectric 下无法解析 URI（真机/Linux 正常）",
            isWindows(),
        )
        val app = ApplicationProvider.getApplicationContext<Application>()
        val result = runCatching { ReviewIcsShare.shareOrThrow(app, ics) }
        assertTrue(
            "shareOrThrow 失败：${result.exceptionOrNull()?.stackTraceToString() ?: "未知原因"}",
            result.isSuccess,
        )
        assertTrue(ReviewIcsShare.share(app, ics))

        val chooser = Shadows.shadowOf(app).nextStartedActivity
        assertNotNull(chooser)
        assertEquals(Intent.ACTION_CHOOSER, chooser!!.action)
        val send = IntentCompat.getParcelableExtra(chooser, Intent.EXTRA_INTENT, Intent::class.java)
        assertNotNull(send)
        assertEquals(Intent.ACTION_SEND, send!!.action)
        assertEquals("text/calendar", send.type)
        val stream = IntentCompat.getParcelableExtra(send, Intent.EXTRA_STREAM, Uri::class.java)
        assertNotNull(stream)
        assertTrue(stream.toString().startsWith("content://com.mychen.qingxue.fileprovider/review_exports/review.ics"))
        // 文件实际存在且可读（FileProvider 仅暴露 cache/review-exports/）
        val file = File(app.cacheDir, "review-exports/review.ics")
        assertTrue(file.exists())
        assertEquals(ics, file.readText(Charsets.UTF_8))
    }

    @Test
    fun `share fails gracefully when uri cannot be resolved`() {
        // 仅 Windows/Robolectric 会走 FileProvider 解析失败分支：share 返回 false 且不崩溃、文件仍写入。
        // 真机/非 Windows 环境跳过（此时 share 成功，由上一个用例覆盖）。
        Assume.assumeTrue("仅验证 Windows 宿主 Robolectric 的 FileProvider 限制分支", isWindows())
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertFalse(ReviewIcsShare.share(app, ics))
        val file = File(app.cacheDir, "review-exports/review.ics")
        assertTrue(file.exists())
        assertEquals(ics, file.readText(Charsets.UTF_8))
    }
}
