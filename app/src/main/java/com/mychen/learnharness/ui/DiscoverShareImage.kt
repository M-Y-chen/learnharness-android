package com.mychen.learnharness.ui

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.mychen.learnharness.BuildConfig
import com.mychen.learnharness.R
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverShare
import java.io.File
import java.io.FileOutputStream

/**
 * 发现卡「分享图」：把卡片绘制成一张 1080px 宽的 PNG（Ivory 暖白卡片：小插画 + 分类/难度 + 衬线标题 + 导语 + 正文 + 来源），
 * 写入 cacheDir/discover-shares/，经 FileProvider 只读 URI 交给系统分享面板，可分享到支持图片的 App / 社交媒体。
 * 不保存“发布”状态，不写公共存储，不申请存储权限。
 */
object DiscoverShareImage {

    const val CACHE_SUBDIR = "discover-shares"
    const val MIME_TYPE = "image/png"
    const val SHARE_TITLE = "分享这张知识卡"
    const val WIDTH = 1080

    private const val PAD = 76
    private const val ART_TOP = 64
    private const val ART_HEIGHT = 380
    private const val ART_RADIUS = 28f
    private val BG = 0xFFFAF9F5.toInt()
    private val INK = 0xFF3D3D3A.toInt()
    private val MUTED = 0xFF6B6962.toInt()
    private val DISCLAIMER = 0xFF6B6962.toInt()
    private val DIVIDER = 0xFFE0DDD2.toInt()
    private val CARD_BORDER = 0xFFE0DDD2.toInt()

    internal fun authority(): String = "${BuildConfig.APPLICATION_ID}.fileprovider"

    /** 渲染分享图（纯内存，不写文件；便于测试/调试）。牌面尺寸由内容高度决定。 */
    fun render(context: Context, card: DiscoverCard): Bitmap {
        val contentWidth = WIDTH - PAD * 2
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = MUTED
            textSize = 30f
            letterSpacing = 0.02f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 66f
            // 对齐桌面版衬线标题（Android 自带 Noto Serif CJK）。
            typeface = Typeface.create("serif", Typeface.BOLD)
        }
        val summaryPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = MUTED
            textSize = 38f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = INK
            textSize = 36f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = MUTED
            textSize = 28f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        val disclaimerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = DISCLAIMER
            textSize = 28f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }

        // 1.9.3 起界面不强调 AI：封面只保留分类/难度/时长；AI 声明仅在文末免责句中出现。
    val meta = "${card.subjectLabel ?: card.category.label} · ${card.level.label} · 约 ${card.readMinutes} 分钟"
        val titleLayout = textLayout(card.title.trim(), titlePaint, contentWidth, spacing = 8f)
        val summaryLayout = textLayout(card.summary.trim(), summaryPaint, contentWidth, spacing = 8f)
        val bodyLayout = textLayout(card.body.trim(), bodyPaint, contentWidth, spacing = 12f)
        val disclaimerLayout = if (card.isAi) {
            textLayout("AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。", disclaimerPaint, contentWidth, spacing = 6f)
        } else {
            null
        }

        var y = ART_TOP + ART_HEIGHT + 44
        val metaTop = y
        y += 44
        val titleTop = y
        y += titleLayout.height + 20
        val summaryTop = y
        y += summaryLayout.height + 30
        val bodyTop = y
        y += bodyLayout.height + 34
        val disclaimerTop = if (disclaimerLayout != null) {
            val top = y
            y += disclaimerLayout.height + 22
            top
        } else {
            -1
        }
        val dividerY = y
        y += 30
        val footerTop = y
        y += 40
        val height = y + 64

        val bitmap = Bitmap.createBitmap(WIDTH, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(BG)

        // 顶部小插画：内缩圆角（centerCrop 到 928×380），不再通栏满铺。
        val artBmp = runCatching { BitmapFactory.decodeResource(context.resources, artRes(card.art)) }.getOrNull()
        if (artBmp != null) {
            val artRect = RectF(PAD.toFloat(), ART_TOP.toFloat(), (WIDTH - PAD).toFloat(), (ART_TOP + ART_HEIGHT).toFloat())
            canvas.save()
            val clip = Path().apply { addRoundRect(artRect, ART_RADIUS, ART_RADIUS, Path.Direction.CW) }
            canvas.clipPath(clip)
            drawCenterCrop(canvas, artBmp, artRect)
            canvas.restore()
            artBmp.recycle()
        }

        canvas.drawText(meta, PAD.toFloat(), (metaTop + 30).toFloat(), metaPaint)
        drawLayout(canvas, titleLayout, titleTop)
        drawLayout(canvas, summaryLayout, summaryTop)
        drawLayout(canvas, bodyLayout, bodyTop)
        if (disclaimerLayout != null && disclaimerTop >= 0) drawLayout(canvas, disclaimerLayout, disclaimerTop)

        val divider = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DIVIDER; strokeWidth = 2f }
        canvas.drawLine(PAD.toFloat(), dividerY.toFloat(), (WIDTH - PAD).toFloat(), dividerY.toFloat(), divider)

        canvas.drawText("来自理阶 App「发现」", PAD.toFloat(), (footerTop + 30).toFloat(), footerPaint)
        val brand = "LearnHarness 非官方二创版"
        val brandWidth = footerPaint.measureText(brand)
        canvas.drawText(brand, (WIDTH - PAD) - brandWidth, (footerTop + 30).toFloat(), footerPaint)

        // 1.9.3：整张图是一张 Ivory 暖白卡片，四周 1dp 细边框（不再有紫色/彩色标签）。
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CARD_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(24f, 24f, WIDTH - 24f, height - 24f), 32f, 32f, borderPaint)

        return bitmap
    }

    /** 渲染并写入 cacheDir/discover-shares/，返回 PNG 文件。 */
    fun writeToCache(context: Context, card: DiscoverCard): File {
        val dir = File(context.cacheDir, CACHE_SUBDIR)
        if (!dir.exists() && !dir.mkdirs()) {
            throw IllegalStateException("无法创建缓存目录：${dir.absolutePath}")
        }
        val file = File(dir, fileName(card))
        // 清理旧分享图，避免缓存累积（只保留本次分享的图片）。
        dir.listFiles()?.forEach { old -> if (old.isFile && old.name != file.name) old.delete() }
        val bitmap = render(context, card)
        try {
            FileOutputStream(file).use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw IllegalStateException("无法编码分享图")
                }
            }
        } finally {
            bitmap.recycle()
        }
        return file
    }

    /** 构造 ACTION_SEND（image/png + EXTRA_STREAM + 读权限），便于单测检查。 */
    fun buildSendIntent(context: Context, uri: Uri, card: DiscoverCard): Intent {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, DiscoverShare.subject(card))
            putExtra(Intent.EXTRA_TEXT, DiscoverShare.text(card))
            // 用 newRawUri 避免在构造 Intent 时查询 ContentResolver；类型由 Intent.type 与
            // FileProvider 的只读 URI 授权共同决定。部分分享目标（如微信）需要 ClipData 才能读到图。
            clipData = ClipData.newRawUri("发现知识卡", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, SHARE_TITLE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    /** 写入缓存、生成 FileProvider URI 并打开系统分享面板；异常向上抛出。 */
    internal fun shareOrThrow(context: Context, card: DiscoverCard) {
        val file = writeToCache(context, card)
        val uri = FileProvider.getUriForFile(context, authority(), file)
        context.startActivity(buildSendIntent(context, uri, card))
    }

    /** 返回 true 表示分享面板已启动；失败返回 false（不崩溃）。 */
    fun share(context: Context, card: DiscoverCard): Boolean = runCatching {
        shareOrThrow(context, card)
    }.isSuccess

    internal fun fileName(card: DiscoverCard): String {
        val safe = card.id.filter { it.isLetterOrDigit() || it == '-' }.take(32).ifBlank { "card" }
        return "discover-$safe.png"
    }

    private fun textLayout(text: String, paint: TextPaint, width: Int, spacing: Float): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .setLineSpacing(spacing, 1f)
            .build()

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, top: Int) {
        canvas.save()
        canvas.translate(PAD.toFloat(), top.toFloat())
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawCenterCrop(canvas: Canvas, bitmap: Bitmap, dst: RectF) {
        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        if (bw <= 0f || bh <= 0f) return
        val scale = maxOf(dst.width() / bw, dst.height() / bh)
        val visibleW = dst.width() / scale
        val visibleH = dst.height() / scale
        val left = ((bw - visibleW) / 2f).coerceAtLeast(0f)
        val top = ((bh - visibleH) / 2f).coerceAtLeast(0f)
        val src = Rect(
            left.toInt(),
            top.toInt(),
            (left + visibleW).toInt().coerceAtMost(bitmap.width),
            (top + visibleH).toInt().coerceAtMost(bitmap.height),
        )
        canvas.drawBitmap(bitmap, src, dst, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun artRes(art: DiscoverArt): Int = when (art) {
        DiscoverArt.PROBABILITY -> R.drawable.discover_probability
        DiscoverArt.TRIANGLE -> R.drawable.discover_triangle
        DiscoverArt.GROWTH -> R.drawable.discover_growth
        DiscoverArt.FORCE -> R.drawable.discover_force
        DiscoverArt.WAVE -> R.drawable.discover_wave
        DiscoverArt.LEAF -> R.drawable.discover_leaf
        DiscoverArt.CELL -> R.drawable.discover_cell
        DiscoverArt.DNA -> R.drawable.discover_dna
        DiscoverArt.ATOM -> R.drawable.discover_atom
        DiscoverArt.FLASK -> R.drawable.discover_flask
        DiscoverArt.PERIODIC -> R.drawable.discover_periodic
        DiscoverArt.MOON -> R.drawable.discover_moon
        DiscoverArt.EARTH -> R.drawable.discover_earth
        DiscoverArt.WATER -> R.drawable.discover_water
        DiscoverArt.BALANCE -> R.drawable.discover_balance
        DiscoverArt.SUPPLY -> R.drawable.discover_supply
        DiscoverArt.MEMORY -> R.drawable.discover_memory
        DiscoverArt.FOCUS -> R.drawable.discover_focus
        DiscoverArt.BINARY -> R.drawable.discover_binary
        DiscoverArt.LOGIC -> R.drawable.discover_logic
    }
}
