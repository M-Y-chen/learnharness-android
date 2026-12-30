package com.mychen.learnharness.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DiscoverShareImageTest {

    private val card = DiscoverCard(
        id = "ai-share-1",
        title = "贝叶斯思维",
        summary = "用新证据更新原来的判断。",
        body = "先验概率给出初始判断，新证据通过似然修正它，得到后验概率。\n\n它提醒我们：证据越可靠，越应该改变看法。",
        category = DiscoverCategory.MATH,
        level = DiscoverLevel.ADVANCED,
        tags = listOf("概率", "贝叶斯"),
        art = DiscoverArt.PROBABILITY,
        isAi = true,
    )

    @Test
    fun `share image renders as 1080 wide png in cache and is valid image`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = DiscoverShareImage.render(context, card)
        assertEquals(1080, bitmap.width)
        assertTrue("分享图应包含插画、标题与正文，高度应大于 800", bitmap.height > 800)
        bitmap.recycle()

        val file = DiscoverShareImage.writeToCache(context, card)
        try {
            assertTrue("分享图应写入缓存", file.exists())
            assertTrue("分享图应有内容", file.length() > 1_000)
            val head = file.readBytes().take(8)
            assertEquals("PNG 魔数", listOf(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A), head.map { it.toInt() and 0xFF })
            assertEquals(DiscoverShareImage.CACHE_SUBDIR, file.parentFile?.name)
            assertEquals("discover-ai-share-1.png", file.name)
        } finally {
            file.delete()
        }
    }

    @Test
    fun `share intent sends image stream with read permission and caption`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val uri = Uri.parse("content://com.mychen.qingxue.fileprovider/discover_shares/discover-ai-share-1.png")
        val chooser = DiscoverShareImage.buildSendIntent(context, uri, card)

        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertTrue("chooser 需授予读权限", chooser.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull(send)
        assertEquals(Intent.ACTION_SEND, send!!.action)
        assertEquals("image/png", send.type)
        @Suppress("DEPRECATION")
        val stream = send.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        assertEquals(uri, stream)
        assertTrue("send 需授予读权限", send.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertNotNull("需要 ClipData 以兼容各分享目标", send.clipData)
        val text = send.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        assertTrue("附带文字应包含标题", text.contains("贝叶斯思维"))
        assertTrue("附带文字应包含来源", text.contains("来自理阶 App「发现」"))
        assertTrue(send.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty().contains("贝叶斯思维"))
    }

    @Test
    fun `writing another card replaces old share images to bound cache`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val first = DiscoverShareImage.writeToCache(context, card)
        val second = DiscoverShareImage.writeToCache(context, card.copy(id = "ai-share-2", title = "第二个主题"))
        try {
            assertTrue(second.exists())
            assertTrue("旧分享图应被清理", !first.exists() || first.name == second.name)
        } finally {
            second.delete()
            first.delete()
        }
    }
}
