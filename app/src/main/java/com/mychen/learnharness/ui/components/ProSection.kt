package com.mychen.learnharness.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.account.ProUiState
import com.mychen.learnharness.ui.theme.LearnIcons
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * 设置页「高级设置」里的「高级教师（理阶 Pro）」区域：账号状态、有效期、月度额度、兑换码开通与启用/切回原设置。
 *
 * 支付尚未接入；内测期用兑换码开通。Pro 请求经发布者代理转发给 DeepSeek deepseek-v4-pro，
 * 代理记录 token 用量用于额度统计，不保存对话正文。
 */
@Composable
internal fun ProSection(
    proState: ProUiState,
    usingPro: Boolean,
    onOpenAccount: (() -> Unit)?,
    onRefresh: () -> Unit,
    onRedeem: (String) -> Unit,
    onUsePro: () -> Unit,
    onStopPro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var code by rememberSaveable { mutableStateOf("") }
    var showHelp by rememberSaveable { mutableStateOf(false) }
    val status = when {
        !proState.available -> "未配置"
        !proState.signedIn -> "未登录"
        usingPro && proState.active -> "使用中"
        proState.active -> "已开通"
        usingPro -> "已失效"
        proState.busy -> "读取中"
        proState.loaded -> "未开通"
        else -> "待读取"
    }

    Surface(
        modifier = modifier.fillMaxWidth().testTag("pro_section"),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "高级教师",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    modifier = Modifier.testTag("pro_status_chip"),
                    shape = RoundedCornerShape(6.dp),
                    color = if (proState.active || proState.busy) colors.primaryContainer else colors.surfaceContainerHigh,
                    contentColor = if (proState.active || proState.busy) colors.onPrimaryContainer else colors.onSurfaceVariant,
                ) {
                    Text(
                        text = status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.weight(1f))
                LearnIconButton(
                    icon = LearnIcons.Info,
                    contentDescription = "高级教师说明",
                    onClick = { showHelp = true },
                    modifier = Modifier.testTag("pro_help"),
                    tint = colors.onSurfaceVariant,
                )
                TextButton(
                    onClick = onRefresh,
                    enabled = proState.signedIn && !proState.busy,
                    modifier = Modifier.testTag("pro_refresh"),
                ) {
                    Text(if (proState.busy) "刷新中…" else "刷新")
                }
            }

            proState.error?.let { message ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message,
                    modifier = Modifier.testTag("pro_error"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }
            proState.notice?.let { message ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message,
                    modifier = Modifier.testTag("pro_notice"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.primary,
                )
            }

            Spacer(Modifier.height(8.dp))

            when {
                !proState.available -> {
                    Text(
                        text = "账号服务未配置，暂时无法开通高级教师；本地学习、初级教师与自定义老师不受影响。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                !proState.signedIn -> {
                    Text(
                        text = "登录后可用兑换码开通（内测中）；初级教师与自定义老师不受影响。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (usingPro) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                        text = "当前模型设置仍指向高级教师；若本机凭证仍有效可继续使用。登录后可查看额度或重新获取凭证。",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        LearnOutlinedButton(
                            onClick = onStopPro,
                            modifier = Modifier.fillMaxWidth().testTag("pro_stop"),
                        ) {
                            Text("切回原设置")
                        }
                    }
                    if (onOpenAccount != null) {
                        Spacer(Modifier.height(8.dp))
                        LearnButton(
                            onClick = onOpenAccount,
                            modifier = Modifier.fillMaxWidth().testTag("pro_open_account"),
                        ) {
                            Text("去登录账号")
                        }
                    }
                }

                else -> {
                    if (proState.active) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = proState.planName,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = proState.activeUntilMs?.let { "有效期至 ${formatDate(it)}" } ?: "有效期未知",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        UsageMeter(
                            label = "输入 tokens",
                            used = proState.usage.inputTokens,
                            limit = proState.limits.inputTokens,
                            tag = "pro_usage_input",
                        )
                        Spacer(Modifier.height(8.dp))
                        UsageMeter(
                            label = "输出 tokens",
                            used = proState.usage.outputTokens,
                            limit = proState.limits.outputTokens,
                            tag = "pro_usage_output",
                        )
                        Spacer(Modifier.height(8.dp))
                        UsageMeter(
                            label = "请求次数",
                            used = proState.usage.requests.toLong(),
                            limit = proState.limits.requests.toLong(),
                            tag = "pro_usage_requests",
                        )
                        if (proState.usage.cachedTokens > 0L) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "其中输入缓存命中 ${formatCount(proState.usage.cachedTokens)} tokens（已包含在输入用量内，实际成本更低）。",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        if (usingPro) {
                            if (proState.hasLocalToken) {
                                Text(
                                    text = "当前模型：deepseek-v4-pro（高级教师）。",
                                    modifier = Modifier.testTag("pro_using"),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary,
                                )
                                TextButton(
                                    onClick = onUsePro,
                                    enabled = !proState.busy,
                                    modifier = Modifier.testTag("pro_reissue"),
                                ) {
                                    Text("凭证失效？重新获取高级教师凭证")
                                }
                            } else {
                                Text(
                                    text = "当前模型设置指向高级教师，但本机还没有高级教师凭证（可能来自设置同步或旧数据）。请先获取凭证，或切回原设置。",
                                    modifier = Modifier.testTag("pro_missing_token"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.error,
                                )
                                Spacer(Modifier.height(8.dp))
                                LearnButton(
                                    onClick = onUsePro,
                                    enabled = !proState.busy,
                                    modifier = Modifier.fillMaxWidth().testTag("pro_use"),
                                ) {
                                    Text(if (proState.busy) "处理中…" else "获取高级教师凭证并启用")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LearnOutlinedButton(
                                onClick = onStopPro,
                                modifier = Modifier.fillMaxWidth().testTag("pro_stop"),
                            ) {
                                Text("切回原设置")
                            }
                        } else {
                            LearnButton(
                                onClick = onUsePro,
                                enabled = !proState.busy,
                                modifier = Modifier.fillMaxWidth().testTag("pro_use"),
                            ) {
                                Text(if (proState.busy) "处理中…" else "使用高级教师")
                            }
                        }
                    } else {
                        if (usingPro) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "高级教师已到期或未开通，但当前模型设置仍指向高级教师；请切回原设置，或重新兑换后再使用。",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.error,
                            )
                            Spacer(Modifier.height(8.dp))
                            LearnOutlinedButton(
                                onClick = onStopPro,
                                modifier = Modifier.fillMaxWidth().testTag("pro_stop"),
                            ) {
                                Text("切回原设置")
                            }
                        }
                        if (proState.limits.inputTokens > 0L) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = planSummary(proState),
                                modifier = Modifier.testTag("pro_plan_limits"),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "内测开通：输入兑换码",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = code,
                            onValueChange = { input -> code = input.uppercase(Locale.ROOT).take(40) },
                            modifier = Modifier.fillMaxWidth().testTag("pro_code_input"),
                            label = { Text("高级教师兑换码") },
                            placeholder = { Text("LJPRO-XXXX-XXXX-XXXX") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (code.isNotBlank() && !proState.busy) onRedeem(code.trim())
                                },
                            ),
                        )
                        Spacer(Modifier.height(10.dp))
                        LearnButton(
                            onClick = { onRedeem(code.trim()) },
                            enabled = !proState.busy && code.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().testTag("pro_redeem"),
                        ) {
                            Text(if (proState.busy) "处理中…" else "兑换并启用高级教师")
                        }
                    }
                }
            }
        }
    }

    if (showHelp) {
        ProHelpDialog(onDismiss = { showHelp = false })
    }
}

/** 「高级教师」说明弹窗：代理边界、限额口径与内测期开通方式收进信息按钮，不常驻设置表单。 */
@Composable
private fun ProHelpDialog(onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val notes = listOf(
        "高级教师（理阶 Pro）使用 deepseek-v4-pro（发布者代理转发至 DeepSeek），按 30 天周期限额；请求仅记录 token 用量用于额度统计，不保存对话正文。",
        "高级教师为发布者托管的付费模型服务；内测期以兑换码开通，支付（应用商店订阅/内购）尚未接入。初级教师与自定义老师始终保留。",
    )
    LearnAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("pro_help_dialog"),
        title = { Text("高级教师说明", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                notes.forEach { note ->
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("关闭") }
        },
    )
}

@Composable
private fun UsageMeter(
    label: String,
    used: Long,
    limit: Long,
    tag: String,
) {
    val colors = MaterialTheme.colorScheme
    val fraction = if (limit > 0L) (used.toDouble() / limit.toDouble()).coerceIn(0.0, 1.0).toFloat() else 0f
    Column(modifier = Modifier.testTag(tag)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${formatCount(used)} / ${formatCount(limit)}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(colors.surfaceContainerHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceAtLeast(0.0001f))
                    .height(5.dp)
                    .background(if (fraction >= 0.9f) colors.error else colors.primary),
            )
        }
    }
}

private fun planSummary(state: ProUiState): String {
    val limits = state.limits
    val price = state.priceCny?.takeIf { it > 0.0 }?.let { " · 参考价 ¥${formatPrice(it)}/30 天" } ?: ""
    return "每 30 天额度：输入 ${formatCount(limits.inputTokens)} tokens · 输出 ${formatCount(limits.outputTokens)} tokens · 最多 ${formatCount(limits.requests.toLong())} 次请求$price。"
}

private fun formatCount(value: Long): String = when {
    value >= 100_000_000L -> String.format(Locale.CHINA, "%.2f 亿", value / 100_000_000.0)
    value >= 10_000L -> {
        val wan = value / 10_000.0
        if (wan >= 100.0 || wan == wan.toLong().toDouble()) {
            String.format(Locale.CHINA, "%.0f 万", wan)
        } else {
            String.format(Locale.CHINA, "%.1f 万", wan)
        }
    }
    else -> String.format(Locale.CHINA, "%,d", value)
}

private fun formatDate(epochMs: Long): String =
    Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).toLocalDate().toString()

private fun formatPrice(value: Double): String =
    if (value == value.toLong().toDouble()) value.toLong().toString() else String.format(Locale.CHINA, "%.2f", value)
