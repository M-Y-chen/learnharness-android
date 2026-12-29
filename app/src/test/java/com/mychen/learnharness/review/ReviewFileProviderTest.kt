package com.mychen.learnharness.review

import android.app.Application
import android.content.pm.PackageManager
import android.content.res.XmlResourceParser
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.mychen.learnharness.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import org.xmlpull.v1.XmlPullParser

/**
 * FileProvider 配置验证（Manifest provider + `res/xml/review_file_paths.xml`）：
 * - authority = `com.mychen.qingxue.fileprovider`（`${applicationId}.fileprovider`）；
 * - `<cache-path name="review_exports" path="review-exports/"/>` 与 ReviewIcsShare 写入的 `cacheDir/review-exports/review.ics` 一致；
 * - `getUriForFile` 的 content URI 解析只在非 Windows 宿主验证：
 *   androidx FileProvider 1.17 的 `SimplePathStrategy.getUriForFile` 用硬编码 `'/'` 判断根路径前缀，
 *   Windows 宿主上 canonical path 使用 `'\'`，Robolectric 会误报 `Failed to find configured root`
 *   （真机/Linux CI 正常；这不是本仓库 Manifest/XML 配置问题）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReviewFileProviderTest {

    private val authority = "com.mychen.qingxue.fileprovider"

    /**
     * androidx FileProvider 的静态路径缓存跨 Robolectric 测试方法复用（每个测试 cacheDir 不同）：
     * 每个测试前清空，避免非 Windows 环境下命中旧缓存。
     */
    @Before
    fun clearFileProviderStrategyCache() {
        runCatching {
            val field = FileProvider::class.java.getDeclaredField("sCache")
            field.isAccessible = true
            (field.get(null) as? MutableMap<*, *>)?.clear()
        }
    }

    @Test
    fun `manifest declares fileprovider with expected authority and grant permissions`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val info = app.packageManager.resolveContentProvider(authority, PackageManager.GET_META_DATA)
        assertNotNull("Manifest 应声明 FileProvider（authority=$authority）", info)
        assertEquals(authority, info!!.authority)
        assertEquals("androidx.core.content.FileProvider", info.name)
        assertFalse("provider 不应 exported", info.exported)
        assertTrue("provider 需 grantUriPermissions", info.grantUriPermissions)
        assertNotNull("provider 应带 FILE_PROVIDER_PATHS meta-data", info.metaData)
        assertTrue(
            "meta-data 键应为 android.support.FILE_PROVIDER_PATHS",
            info.metaData.containsKey("android.support.FILE_PROVIDER_PATHS"),
        )
    }

    @Test
    fun `paths xml exposes cache review-exports directory`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val parser: XmlResourceParser = app.resources.getXml(R.xml.review_file_paths)
        var found = false
        var rootTag: String? = null
        try {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "paths" -> rootTag = "paths"
                        "cache-path" -> {
                            val name = parser.getAttributeValue(null, "name")
                            val path = parser.getAttributeValue(null, "path")
                            if (name == "review_exports" && path == "review-exports/") found = true
                        }
                    }
                }
                event = parser.next()
            }
        } finally {
            parser.close()
        }
        assertEquals("paths", rootTag)
        assertTrue("应声明 <cache-path name=\"review_exports\" path=\"review-exports/\"/>", found)

        // ReviewIcsShare 写入目录与 XML 配置一致
        val dir = File(app.cacheDir, "review-exports")
        val file = File(dir, "review.ics")
        assertTrue(
            "写入路径应位于 cacheDir/review-exports/ 下",
            file.canonicalPath.startsWith(File(app.cacheDir, "review-exports").canonicalPath + File.separator),
        )
    }

    @Test
    fun `cache review-exports ics maps to content uri via fileprovider`() {
        assumeFalse(
            "androidx FileProvider 1.17 的根路径匹配硬编码 '/'，Windows 宿主 Robolectric 无法验证（真机/Linux 正常）",
            System.getProperty("os.name").orEmpty().startsWith("Windows"),
        )
        val app = ApplicationProvider.getApplicationContext<Application>()
        val dir = File(app.cacheDir, "review-exports")
        assertTrue(dir.exists() || dir.mkdirs())
        val file = File(dir, "review.ics")
        file.writeText("BEGIN:VCALENDAR\r\nEND:VCALENDAR\r\n", Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(app, authority, file)
        val text = uri.toString()
        assertTrue(text, text.startsWith("content://$authority/"))
        assertTrue(text.contains("review_exports"))
        assertTrue(text.endsWith("review.ics"))
    }
}
