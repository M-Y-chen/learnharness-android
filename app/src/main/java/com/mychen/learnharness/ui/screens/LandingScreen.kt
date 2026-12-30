package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.ui.components.PrimaryTabHeader
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.ui.theme.LocalLearnColors

/**
 * 新入口页（1.9.3 对齐桌面版）：只保留一句衬线大字「你想学什么？」、一句说明和一个大输入区；
 * 不再显示输入框内的小字提示与底部的老师/代理说明（老师信息在抽屉与设置里）。
 * 发送后创建学习会话：首条用户消息就是用户原话，首轮由 AI 确认/澄清目标与基础。
 *
 * @param onStartLearning 返回 true 表示会话已创建（清空输入）；false 时保留输入便于修改。
 */
@Composable
fun LandingScreen(
    configured: Boolean,
    usingFreeTier: Boolean,
    usingProTier: Boolean,
    currentModel: String,
    onOpenMenu: () -> Unit,
    onStartLearning: (String) -> Boolean,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val focus = LocalLearnColors.current.focus
    var input by rememberSaveable { mutableStateOf("") }

    fun submit() {
        val text = input.trim()
        if (text.isNotEmpty() && onStartLearning(text)) {
            input = ""
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            // 主 Tab 不重复标题/slogan：保留菜单入口即可（底部导航已标明「对话」）。
            PrimaryTabHeader(
                onOpenMenu = onOpenMenu,
                menuTag = "landing_open_menu",
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "你想学什么？",
                        modifier = Modifier.testTag("landing_heading"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "说说你想学的内容，我们先聊两句，确认起点。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(28.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth().testTag("landing_composer"),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        tonalElevation = 0.dp,
                    ) {
                        Column(modifier = Modifier.padding(start = 8.dp, end = 10.dp, top = 8.dp, bottom = 10.dp)) {
                            OutlinedTextField(
                                value = input,
                                onValueChange = { input = it },
                                modifier = Modifier.fillMaxWidth().testTag("landing_input"),
                                placeholder = {
                                    Text("例如：我想理解贝叶斯定理，并能用它解决实际问题")
                                },
                                enabled = configured,
                                minLines = 3,
                                maxLines = 6,
                                shape = RoundedCornerShape(12.dp),
                                textStyle = MaterialTheme.typography.bodyLarge,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { submit() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    disabledBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    cursorColor = focus,
                                ),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Spacer(Modifier.weight(1f))
                                SendIconButton(
                                    enabled = configured && input.isNotBlank(),
                                    onClick = { submit() },
                                )
                            }
                        }
                    }

                    if (!configured) {
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "尚未配置老师。",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                            TextButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("landing_open_settings"),
                            ) {
                                Text("去设置")
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 自绘发送按钮：白/深色主按钮底 + 自绘箭头；未输入或无老师时弱化为中性底。 */
@Composable
private fun SendIconButton(enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) colors.primary else colors.surfaceContainerHighest)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .testTag("landing_send")
            .semantics { contentDescription = "开始对话" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = LearnIcons.Send,
            contentDescription = null,
            tint = if (enabled) colors.onPrimary else colors.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(22.dp),
        )
    }
}
