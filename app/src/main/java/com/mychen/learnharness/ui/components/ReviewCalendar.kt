package com.mychen.learnharness.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.review.ReviewItem
import com.mychen.learnharness.ui.theme.LocalLearnColors
import java.time.LocalDate
import java.time.YearMonth

/**
 * 复习月历卡片：上/下月、回到今天、选中日期、每日到期数、完成标记、逾期视觉。
 * 支持 360dp 宽度（7 列均分、固定 6 行，无横向滚动）。周一为一周第一天。
 */
@Composable
internal fun ReviewCalendarCard(
    month: YearMonth,
    today: LocalDate,
    selected: LocalDate,
    items: List<ReviewItem>,
    onSelectDate: (LocalDate) -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    val weeks = remember(month, today, selected, items) {
        buildReviewMonth(month = month, today = today, selected = selected, items = items)
    }
    Surface(
        modifier = modifier.fillMaxWidth().testTag("review_calendar"),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    modifier = Modifier.size(36.dp).testTag("review_calendar_prev"),
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "上个月",
                        tint = colors.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${month.year}年${month.monthValue}月",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).testTag("review_calendar_title"),
                )
                TextButton(
                    onClick = onToday,
                    modifier = Modifier.testTag("review_calendar_today"),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text("今天", style = MaterialTheme.typography.labelLarge)
                }
                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.size(36.dp).testTag("review_calendar_next"),
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "下个月",
                        tint = colors.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            weeks.forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        CalendarDayCell(
                            day = day,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectDate(day.date) },
                            correctColor = extended.correct,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CalendarLegendDot(color = colors.primary, label = "到期")
                CalendarLegendDot(color = extended.correct, label = "已完成")
                CalendarLegendDot(color = colors.error, label = "逾期")
            }
        }
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CalendarDayCell(
    day: ReviewCalendarDay,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    correctColor: Color,
) {
    val colors = MaterialTheme.colorScheme
    val description = remember(day) { calendarDayDescription(day) }
    val shape = RoundedCornerShape(10.dp)
    val background = when {
        day.isSelected -> colors.primaryContainer
        day.isToday -> colors.surfaceContainerHigh
        else -> Color.Transparent
    }
    val dayNumberColor = when {
        day.isSelected -> colors.onPrimaryContainer
        day.isToday && day.hasOverdue -> colors.error
        day.isToday -> colors.primary
        day.inMonth -> colors.onSurface
        else -> colors.onSurfaceVariant.copy(alpha = 0.45f)
    }
    Box(
        modifier = modifier
            .height(44.dp)
            .padding(2.dp)
            .clip(shape)
            .background(background)
            .then(
                if (day.isSelected || day.isToday) {
                    Modifier.border(
                        width = if (day.isSelected) 1.5.dp else 1.dp,
                        color = if (day.isToday && day.hasOverdue) colors.error.copy(alpha = 0.75f) else colors.primary.copy(alpha = 0.75f),
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("review_day_${day.date}")
            .semantics(mergeDescendants = true) { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.date.dayOfMonth.toString(),
                color = dayNumberColor,
                fontSize = 13.sp,
                fontWeight = if (day.isToday || day.isSelected) FontWeight.Bold else FontWeight.Normal,
                lineHeight = 16.sp,
                maxLines = 1,
            )
            if (day.completedCount > 0 || day.dueCount > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (day.completedCount > 0) {
                        Text(
                            text = "✓${day.completedCount.coerceAtMost(9)}",
                            color = correctColor,
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                    if (day.dueCount > 0) {
                        Text(
                            text = if (day.dueCount > 99) "99+" else day.dueCount.toString(),
                            color = if (day.overdueCount > 0) colors.error else colors.primary,
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        if (day.isToday && day.hasOverdue && day.overdueCount == 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(colors.error),
            )
        }
    }
}
