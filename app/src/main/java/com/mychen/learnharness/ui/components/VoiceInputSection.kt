package com.mychen.learnharness.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.voice.VoiceInputSource

/**
 * 设置主页（TeacherPicker 之后）的「语音输入」总开关与当前来源说明。
 *
 * - 开关默认跟随是否高级教师（由 MainViewModel 计算后传入）；手动切换后以用户选择为准；
 * - 开关关：完全隐藏麦克风；开关开但没有来源：仍隐藏麦克风，并在此提示如何配置；
 * - 来源优先级：自备 Key → 理阶 Pro 语音 → 本地模型。
 */
@Composable
internal fun VoiceInputSection(
    enabled: Boolean,
    source: VoiceInputSource,
    onEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth().testTag("settings_voice_section")) {
        Text(
            text = "语音输入",
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "允许 App 内语音输入",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (enabled) {
                                "已开启：有可用来源时输入栏显示麦克风。"
                            } else {
                                "已关闭：输入栏完全隐藏麦克风，系统输入法语音仍可用。"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.testTag("settings_voice_enabled_state"),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    LearnSwitch(
                        checked = enabled,
                        onCheckedChange = onEnabledChange,
                        modifier = Modifier.testTag("settings_voice_enabled"),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "默认规则：选择「高级教师」时默认开启并直接使用理阶 Pro 语音；切回初级教师或自定义老师时默认关闭。你手动切换后，以你的选择为准。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.testTag("settings_voice_default_note"),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "可用来源按以下顺序使用：自备 DeepSeek 语音识别 Key → 理阶 Pro 语音 → 本地语音模型。自备 Key 可在「高级设置」填写，本地模型可在「高级设置」下载（免费、离线）；关闭开关会完全隐藏麦克风，系统输入法语音不受影响。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                if (enabled) {
                    Spacer(Modifier.height(10.dp))
                    when (source) {
                        VoiceInputSource.CLOUD -> InfoBanner(
                            text = "当前使用：自备 DeepSeek 语音识别 Key（直连 DeepSeek 云端，按量计费，单次最长 120 秒）。",
                            icon = LearnIcons.CheckCircle,
                            modifier = Modifier.testTag("settings_voice_source"),
                        )

                        VoiceInputSource.PRO -> InfoBanner(
                            text = "当前使用：理阶 Pro 语音（经发布者代理转写，单次最长 60 秒，计入 Pro 请求额度）。",
                            icon = LearnIcons.CheckCircle,
                            modifier = Modifier.testTag("settings_voice_source"),
                        )

                        VoiceInputSource.LOCAL -> InfoBanner(
                            text = "当前使用：本地语音模型 SenseVoiceSmall（离线识别，录音不上传，单次最长 120 秒）。",
                            icon = LearnIcons.CheckCircle,
                            modifier = Modifier.testTag("settings_voice_source"),
                        )

                        VoiceInputSource.NONE -> InfoBanner(
                            text = "语音输入已开启，但当前没有可用来源：请在「高级设置」填写自己的 DeepSeek 语音识别 Key、开通高级教师（理阶 Pro），或下载本地语音模型。否则输入栏仍不会显示麦克风；也可以继续使用系统输入法语音。",
                            icon = LearnIcons.Info,
                            modifier = Modifier.testTag("settings_voice_no_source"),
                        )
                    }
                }
            }
        }
    }
}
