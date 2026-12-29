package com.mychen.learnharness.ui.components

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.mychen.learnharness.BuildConfig
import java.io.File
import java.nio.charset.StandardCharsets

/**
 * 复习计划 `.ics` 分享：把 core 生成的 ICS 文本写入应用 cache 子目录，经 FileProvider 暴露只读 URI，
 * 再用 ACTION_SEND 交给系统分享面板（不会把文件写到公共存储，也不申请存储权限）。
 *
 * 目录/authority 与 AndroidManifest 中 android-core 声明的 provider 保持一致：
 * - authority: `${applicationId}.fileprovider`（即 `com.mychen.qingxue.fileprovider`）
 * - cache 路径: `cacheDir/review-exports/review.ics`（`res/xml/review_file_paths.xml`）
 * 仅导出快照：之后复习计划变化需要重新导出。
 */
object ReviewIcsShare {

    const val CACHE_SUBDIR = "review-exports"
    const val FILE_NAME = "review.ics"
    const val MIME_TYPE = "text/calendar"
    const val SHARE_TITLE = "分享复习计划"

    /** FileProvider authority：与 Manifest 的 `${applicationId}.fileprovider` 一致（用 BuildConfig 而非 packageName，避免测试/多进程环境差异）。 */
    internal fun authority(): String = "${BuildConfig.APPLICATION_ID}.fileprovider"

    /** 写入 `cacheDir/review-exports/review.ics`（UTF-8），返回文件；失败抛异常由调用方转为界面提示。 */
    fun writeToCache(context: Context, icsContent: String): File {
        val dir = File(context.cacheDir, CACHE_SUBDIR)
        if (!dir.exists() && !dir.mkdirs()) {
            throw IllegalStateException("无法创建缓存目录：${dir.absolutePath}")
        }
        val file = File(dir, FILE_NAME)
        file.writeText(icsContent, StandardCharsets.UTF_8)
        return file
    }

    /** 构造 ACTION_SEND Intent（text/calendar + EXTRA_STREAM + 读权限），便于单测直接检查。 */
    fun buildSendIntent(context: Context, uri: Uri): Intent {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "LearnHarness 复习计划")
            putExtra(Intent.EXTRA_TEXT, "由 LearnHarness 导出的复习计划快照（.ics）。后续计划变化需重新导出。")
            clipData = ClipData.newRawUri(FILE_NAME, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, SHARE_TITLE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return chooser
    }

    /** 写入缓存、生成 FileProvider URI 并打开系统分享面板；异常向上抛出（供测试定位，界面用 [share]）。 */
    internal fun shareOrThrow(context: Context, icsContent: String) {
        val file = writeToCache(context, icsContent)
        val uri = FileProvider.getUriForFile(context, authority(), file)
        context.startActivity(buildSendIntent(context, uri))
    }

    /**
     * 写入缓存、生成 FileProvider URI 并打开系统分享面板。
     * 返回 true 表示分享面板已启动；任何步骤失败返回 false（调用方显示错误，不崩溃）。
     */
    fun share(context: Context, icsContent: String): Boolean = runCatching {
        shareOrThrow(context, icsContent)
    }.isSuccess
}
