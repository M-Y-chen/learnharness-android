package com.mychen.learnharness.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.voice.LocalAsrModelFiles
import com.mychen.learnharness.voice.LocalAsrModelSpec
import com.mychen.learnharness.voice.LocalAsrState

/**
 * 设置 → 高级设置 →「本地语音识别（免费 · 离线）」区域。
 *
 * 未安装 / 下载中（进度 + 取消）/ 校验安装中 / 已就绪（可删除并二次确认）/ 失败（错误 + 重试）/ 删除中。
 * 下载只在用户确认后开始；文案明确来源优先级（自备 Key → 理阶 Pro 语音 → 本地模型）、下载不改变语音开关、
 * 删除后按顺序回退、无来源时输入栏不显示麦克风、本地识别录音不上传。
 */
@Composable
internal fun LocalAsrSection(
    state: LocalAsrState,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var showDownloadConfirm by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    val statusLabel = when (state) {
        LocalAsrState.NotInstalled -> "未安装"
        is LocalAsrState.Downloading -> "下载中"
        LocalAsrState.Verifying -> "校验中"
        LocalAsrState.Ready -> "已就绪"
        LocalAsrState.Deleting -> "删除中"
        is LocalAsrState.Failed -> "下载失败"
    }
    val chipContainer = when (state) {
        LocalAsrState.Ready -> colors.primaryContainer
        is LocalAsrState.Failed -> colors.errorContainer
        else -> colors.surfaceContainerHigh
    }
    val chipContent = when (state) {
        LocalAsrState.Ready -> colors.onPrimaryContainer
        is LocalAsrState.Failed -> colors.onErrorContainer
        else -> colors.onSurfaceVariant
    }

    Surface(
        modifier = modifier.fillMaxWidth().testTag("local_asr_section"),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 标题独占一行，状态徽标另起一行：窄屏（360dp）上「本地语音识别（免费 · 离线）」不会被徽标挤到换行。
            Text(
                text = "本地语音识别（免费 · 离线）",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier.testTag("local_asr_title"),
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                modifier = Modifier.testTag("local_asr_status"),
                shape = RoundedCornerShape(6.dp),
                color = chipContainer,
                contentColor = chipContent,
            ) {
                Text(
                    text = statusLabel,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "下载后，在「设置 → 语音输入」开关开启、且没有填写自备 Key、也未开通高级教师（理阶 Pro）时，App 内语音输入会使用本机模型离线识别：免费、不需要 Key、录音不上传，无网络也可使用。下载模型不会自动打开语音输入开关。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "使用顺序（语音输入开关开启时）：自备 Key → 理阶 Pro 语音 → 本地模型；都没有时输入栏不显示麦克风（仍可使用系统输入法语音）。填写自备 Key 或 Pro 生效时会优先使用云端，本地模型不会被调用；删除本地模型后按此顺序回退；关闭「语音输入」开关则完全隐藏麦克风。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.testTag("local_asr_priority_note"),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${LocalAsrModelSpec.MODEL_NAME}（sherpa-onnx），约 229 MB，仅保存在本机应用私有目录；下载需要网络，下载完成后可离线使用；下载不会改变「语音输入」开关。",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            Spacer(Modifier.height(12.dp))
            when (state) {
                LocalAsrState.NotInstalled -> {
                    Text(
                        text = "尚未下载本地模型。下载完成后，在语音输入开关开启且没有自备 Key / Pro 语音时，可使用本地离线语音输入。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    LearnButton(
                        onClick = { showDownloadConfirm = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("local_asr_download"),
                    ) {
                        Icon(LearnIcons.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("下载模型（约 229 MB）")
                    }
                }

                is LocalAsrState.Downloading -> {
                    Text(
                        text = "正在下载本地语音模型…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .testTag("local_asr_progress"),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "已下载 ${LocalAsrModelFiles.formatMb(state.downloadedBytes)} / 约 229 MB（${state.percent}%）",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.testTag("local_asr_progress_text"),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "下载中请保持网络连接；取消会丢弃已下载的部分。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    LearnOutlinedButton(
                        onClick = onCancelDownload,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("local_asr_cancel"),
                    ) {
                        Text("取消下载")
                    }
                }

                LocalAsrState.Verifying -> {
                    Text(
                        text = "正在校验并安装本地模型…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .testTag("local_asr_verifying_progress"),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "正在校验文件完整性（SHA-256）并安装到应用私有目录，请稍候，不要关闭应用。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                LocalAsrState.Ready -> {
                    Text(
                        text = "本地语音识别已就绪：在「语音输入」开关开启、且没有自备 Key / Pro 语音时，会使用本机离线识别，录音不会上传，也不需要 Key。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "已占用约 229 MB。使用顺序为 自备 Key → 理阶 Pro 语音 → 本地模型；删除本地模型后按此顺序回退，关闭「语音输入」开关则不会使用本地识别。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    LearnOutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("local_asr_delete"),
                    ) {
                        Icon(LearnIcons.Trash, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("删除本地模型")
                    }
                }

                LocalAsrState.Deleting -> {
                    Text(
                        text = "正在删除本地模型…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "正在清理模型文件与未完成的下载，请稍候。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }

                is LocalAsrState.Failed -> {
                    InfoBanner(
                        text = state.message,
                        icon = LearnIcons.Warning,
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                        modifier = Modifier.testTag("local_asr_error"),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "可以重试下载；若因存储空间不足失败，请先清理空间。下载失败不会影响自备 Key、Pro 语音与系统输入法语音。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    LearnButton(
                        onClick = onDownload,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("local_asr_retry"),
                    ) {
                        Icon(LearnIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("重试下载")
                    }
                }
            }
        }
    }

    if (showDownloadConfirm) {
        ConfirmDialog(
            title = "下载本地语音模型？",
            text = "将下载 ${LocalAsrModelSpec.MODEL_NAME} 离线语音识别模型（大小约 229 MB），仅保存在本机应用私有目录。下载会消耗流量，建议在 Wi-Fi 下进行。下载不会打开「语音输入」开关：它只在开关开启、且未填写自备 Key、未开通高级教师（理阶 Pro）时用于离线识别，录音不上传、不需要 Key。",
            confirmLabel = "开始下载",
            onConfirm = {
                showDownloadConfirm = false
                onDownload()
            },
            onDismiss = { showDownloadConfirm = false },
        )
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "删除本地语音模型？",
            text = "删除后会释放约 229 MB 存储空间，且无法离线识别。若已填写自备 Key 或 Pro 生效，会使用对应云端识别（录音会上传）；否则即使「语音输入」开关开启，输入栏也不显示麦克风（仍可使用系统输入法语音）。",
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}
