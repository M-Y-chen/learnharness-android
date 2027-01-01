package com.mychen.learnharness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * 「理阶」自绘图标集（1.9.3 起替代 Material 自带图标）。
 *
 * 造型语言对齐桌面端的线性图标：24dp 网格、1.7dp 圆角线条、单色（由 Icon 的 tint 着色）。
 * 底部导航使用自绘的指南针 / 知识网络 / 对话气泡；不使用 Android/Material 的 Home、Star、Send 等图标。
 * 图形均为本 App 自行绘制，不复制第三方图标库路径。
 */
object LearnIcons {

    // ---------- 导航与通用 ----------
    val Menu: ImageVector = icon("Menu") {
        stroke("M4 7h16")
        stroke("M4 12h11")
        stroke("M4 17h16")
    }
    val Close: ImageVector = icon("Close") {
        stroke("M6 6l12 12")
        stroke("M18 6L6 18")
    }
    val Back: ImageVector = icon("Back") {
        stroke("M19 12H5")
        stroke("M11 6l-6 6l6 6")
    }
    val ChevronDown: ImageVector = icon("ChevronDown") { stroke("M6.5 9.5L12 15l5.5-5.5") }
    val ChevronUp: ImageVector = icon("ChevronUp") { stroke("M6.5 14.5L12 9l5.5 5.5") }
    val ChevronLeft: ImageVector = icon("ChevronLeft") { stroke("M14.5 6.5L9 12l5.5 5.5") }
    val ChevronRight: ImageVector = icon("ChevronRight") { stroke("M9.5 6.5L15 12l-5.5 5.5") }
    val More: ImageVector = icon("More") {
        fill("M10.7 6a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0-2.6 0z")
        fill("M10.7 12a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0-2.6 0z")
        fill("M10.7 18a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0-2.6 0z")
    }
    val Search: ImageVector = icon("Search") {
        stroke("M11 4.6a6.4 6.4 0 1 0 0 12.8a6.4 6.4 0 1 0 0-12.8z")
        stroke("M15.8 15.8L20 20")
    }
    val Refresh: ImageVector = icon("Refresh") {
        stroke("M19.5 12a7.5 7.5 0 1 1-2.2-5.3")
        stroke("M19.5 4.6v4.6h-4.6")
    }
    /** 下载：向下箭头 + 托盘（设置页本地语音模型下载）。 */
    val Download: ImageVector = icon("Download") {
        stroke("M12 4.5v9.8")
        stroke("M8 10.6l4 4l4-4")
        stroke("M5 19.2h14")
    }
    val Filter: ImageVector = icon("Filter") {
        stroke("M4 7h16")
        stroke("M7 12h10")
        stroke("M10 17h4")
    }
    val Sliders: ImageVector = icon("Sliders") {
        stroke("M4 6h2.8"); stroke("M11.2 6H20")
        stroke("M9 3.8a2.2 2.2 0 1 0 0 4.4a2.2 2.2 0 1 0 0-4.4z")
        stroke("M4 12h9.8"); stroke("M18.2 12H20")
        stroke("M16 9.8a2.2 2.2 0 1 0 0 4.4a2.2 2.2 0 1 0 0-4.4z")
        stroke("M4 18h0.8"); stroke("M9.2 18H20")
        stroke("M7 15.8a2.2 2.2 0 1 0 0 4.4a2.2 2.2 0 1 0 0-4.4z")
    }

    // ---------- 底部导航（自绘） ----------
    val Discover: ImageVector = icon("Discover") {
        stroke("M12 3.6a8.4 8.4 0 1 0 0 16.8a8.4 8.4 0 1 0 0-16.8z")
        stroke("M15.8 8.2l-2.2 5.4l-5.4 2.2l2.2-5.4z", 1.6f)
    }
    val Map: ImageVector = icon("Map") {
        stroke("M6 7l6 5.5", 1.5f)
        stroke("M18 7.4L12 12.5", 1.5f)
        stroke("M12 12.5L8.4 18.2", 1.5f)
        stroke("M12 12.5l5.6 5.2", 1.5f)
        fill("M4.3 7a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0-3.4 0z")
        fill("M16.3 7.4a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0-3.4 0z")
        fill("M10.2 12.5a1.8 1.8 0 1 0 3.6 0a1.8 1.8 0 1 0-3.6 0z")
        fill("M6.7 18.2a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0-3.4 0z")
        fill("M16.3 17.7a1.7 1.7 0 1 0 3.4 0a1.7 1.7 0 1 0-3.4 0z")
    }
    val Chat: ImageVector = icon("Chat") {
        stroke("M6.2 5.8h11.6a2.4 2.4 0 0 1 2.4 2.4v6.6a2.4 2.4 0 0 1-2.4 2.4h-5.4L8 20.4v-3.2H6.2a2.4 2.4 0 0 1-2.4-2.4V8.2a2.4 2.4 0 0 1 2.4-2.4z")
    }

    // ---------- 操作 ----------
    val Send: ImageVector = icon("Send") {
        stroke("M12 19V5")
        stroke("M6 11l6-6l6 6")
    }
    val Mic: ImageVector = icon("Mic") {
        stroke("M9 6a3 3 0 0 1 6 0v5a3 3 0 0 1-6 0z")
        stroke("M5.5 11.5a6.5 6.5 0 0 0 13 0")
        stroke("M12 18v3")
        stroke("M8.5 21h7")
    }
    val Star: ImageVector = icon("Star") { stroke(starPath) }
    val StarFilled: ImageVector = icon("StarFilled") { solidRound(starPath, 1.2f) }
    val Share: ImageVector = icon("Share") {
        stroke("M8.1 10.9l7.3-4.2")
        stroke("M8.1 13.1l7.3 4.2")
        stroke("M3.7 12a2.3 2.3 0 1 0 4.6 0a2.3 2.3 0 1 0-4.6 0z")
        stroke("M15.2 5.5a2.3 2.3 0 1 0 4.6 0a2.3 2.3 0 1 0-4.6 0z")
        stroke("M15.2 18.5a2.3 2.3 0 1 0 4.6 0a2.3 2.3 0 1 0-4.6 0z")
    }
    val Play: ImageVector = icon("Play") { solidRound("M8.6 5.6L18.6 12L8.6 18.4z", 1.4f) }
    val Check: ImageVector = icon("Check") { stroke("M5 12.6l4.8 4.8L19 6.8", 1.8f) }
    val CheckCircle: ImageVector = icon("CheckCircle") {
        stroke(circle(12f, 12f, 8.2f))
        stroke("M8.2 12.2l2.6 2.6l5-5.4")
    }
    val Info: ImageVector = icon("Info") {
        stroke(circle(12f, 12f, 8.2f))
        stroke("M12 11v5.6")
        fill("M10.85 7.7a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0-2.3 0z")
    }
    val Warning: ImageVector = icon("Warning") {
        stroke("M12 4.4l8.8 15.2H3.2z")
        stroke("M12 9.6v4.6")
        fill("M10.85 17.4a1.15 1.15 0 1 0 2.3 0a1.15 1.15 0 1 0-2.3 0z")
    }
    val Lock: ImageVector = icon("Lock") {
        stroke("M6.5 10.5h11a2 2 0 0 1 2 2v6.5a2 2 0 0 1-2 2h-11a2 2 0 0 1-2-2v-6.5a2 2 0 0 1 2-2z")
        stroke("M8.5 10.5V8a3.5 3.5 0 0 1 7 0v2.5")
        fill("M10.7 15.3a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0-2.6 0z")
    }
    val Trash: ImageVector = icon("Trash") {
        stroke("M4.5 7h15")
        stroke("M9.5 7V5.6a1.6 1.6 0 0 1 1.6-1.6h1.8a1.6 1.6 0 0 1 1.6 1.6V7")
        stroke("M6.5 7l0.8 12.2a1.8 1.8 0 0 0 1.8 1.8h5.8a1.8 1.8 0 0 0 1.8-1.8L17.5 7")
        stroke("M10.2 11v5.5")
        stroke("M13.8 11v5.5")
    }
    val Edit: ImageVector = icon("Edit") {
        stroke("M4.5 19.5l0.7-3.9L15.8 5l3.2 3.2L8.4 18.8z")
        stroke("M13.8 7l3.2 3.2")
    }
    val Calendar: ImageVector = icon("Calendar") {
        stroke("M5.5 6.5h13a2 2 0 0 1 2 2v9.5a2 2 0 0 1-2 2h-13a2 2 0 0 1-2-2V8.5a2 2 0 0 1 2-2z")
        stroke("M8.5 4v4")
        stroke("M15.5 4v4")
        stroke("M3.5 11h17")
        fill("M10.8 15.3a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0-2.4 0z")
    }
    val Bell: ImageVector = icon("Bell") {
        stroke("M6 17.5h12l-1.3-2.1v-3.9a4.7 4.7 0 0 0-9.4 0v3.9z")
        stroke("M10.2 20a2 2 0 0 0 3.6 0")
    }
    val List: ImageVector = icon("List") {
        fill("M3.8 7a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0-2.4 0z")
        fill("M3.8 12a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0-2.4 0z")
        fill("M3.8 17a1.2 1.2 0 1 0 2.4 0a1.2 1.2 0 1 0-2.4 0z")
        stroke("M9 7h11")
        stroke("M9 12h11")
        stroke("M9 17h11")
    }
    val History: ImageVector = icon("History") {
        stroke(circle(12f, 12f, 8.2f))
        stroke("M12 7.6V12l3 1.8")
    }
    val Book: ImageVector = icon("Book") {
        stroke("M12 6.6C9.6 5.1 6.7 4.9 4.7 5.3V18c2-.4 4.9-.2 7.3 1.3c2.4-1.5 5.3-1.7 7.3-1.3V5.3c-2-.4-4.9-.2-7.3 1.3z")
        stroke("M12 6.6v12.7")
    }
    val Practice: ImageVector = icon("Practice") {
        stroke("M6.5 12h11")
        stroke("M6 7.5v9")
        stroke("M3.5 9.5v5")
        stroke("M18 7.5v9")
        stroke("M20.5 9.5v5")
    }
    val Cloud: ImageVector = icon("Cloud") {
        stroke("M7 18.5h10.2a3.9 3.9 0 0 0 .5-7.75A5.5 5.5 0 0 0 6.9 9.9A4.4 4.4 0 0 0 7 18.5z")
    }
    val User: ImageVector = icon("User") {
        stroke("M12 4.2a3.7 3.7 0 1 0 0 7.4a3.7 3.7 0 1 0 0-7.4z")
        stroke("M4.8 20.2a7.2 7.2 0 0 1 14.4 0")
    }
    val Logout: ImageVector = icon("Logout") {
        stroke("M10 4.5H6.5a2 2 0 0 0-2 2v11a2 2 0 0 0 2 2H10")
        stroke("M14.5 8l4 4l-4 4")
        stroke("M18.5 12H9.5")
    }
    val Copy: ImageVector = icon("Copy") {
        stroke("M8.5 8.5h9a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-9a2 2 0 0 1-2-2v-9a2 2 0 0 1 2-2z")
        stroke("M5.5 15.5H5a1.5 1.5 0 0 1-1.5-1.5V5A1.5 1.5 0 0 1 5 3.5h9A1.5 1.5 0 0 1 15.5 5v0.5")
    }
    val External: ImageVector = icon("External") {
        stroke("M13.5 4.5h6V10.5")
        stroke("M19.5 4.5L11 13")
        stroke("M18 13.5V18a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4.5")
    }

    private const val starPath =
        "M12 4l2.29 5.44l5.89 0.5l-4.47 3.87l1.35 5.75L12 16.5l-5.06 3.06l1.35-5.75L3.82 9.94l5.89-0.5z"

    private fun circle(cx: Float, cy: Float, r: Float): String =
        "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0z"
}

private const val STROKE_WIDTH = 1.7f

private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = "LearnIcons.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

private fun ImageVector.Builder.stroke(d: String, width: Float = STROKE_WIDTH) {
    addPath(
        pathData = PathParser().parsePathString(d).toNodes(),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}

private fun ImageVector.Builder.fill(d: String) {
    addPath(
        pathData = PathParser().parsePathString(d).toNodes(),
        fill = SolidColor(Color.Black),
        stroke = null,
    )
}

/** 实心 + 同色圆角描边：让实心图形（星标、播放三角）带圆角，仍随 Icon tint 着色。 */
private fun ImageVector.Builder.solidRound(d: String, width: Float) {
    addPath(
        pathData = PathParser().parsePathString(d).toNodes(),
        fill = SolidColor(Color.Black),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    )
}
