package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * 新入口页：进入应用只看到一句“你想学什么？”和对话框（外加左上角隐藏菜单）。
 * 发送后创建学习会话：首条用户消息就是用户原话，首轮由 AI 确认/澄清目标与基础，
 * 学习者回复后再开始摸底与授课。
 *
 * @param onStartLearning 返回 true 表示会话已创建（清空输入）；false 时保留输入便于修改。
 * @param currentModel 自带模型名；仅在非免费/Pro 时用于底部披露。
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
            .background(colors.background)
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 20.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("landing_open_menu"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "打开菜单",
                        tint = colors.onSurface,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "理阶",
                    modifier = Modifier.semantics { contentDescription = "理阶" }.testTag("landing_brand"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                    maxLines = 1,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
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
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "直接说说你想学的内容，我们先聊两句，确认目标和基础后再开始。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 480.dp),
                    )
                    Spacer(Modifier.height(28.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth().testTag("landing_composer"),
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.75f)),
                        tonalElevation = 1.dp,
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
                                shape = RoundedCornerShape(18.dp),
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
                                ),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = when {
                                        !configured -> "先配置模型服务"
                                        input.isBlank() -> "先聊两句，再开始学习"
                                        else -> "发送后先确认学习目标"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                FilledIconButton(
                                    onClick = { submit() },
                                    enabled = configured && input.isNotBlank(),
                                    modifier = Modifier.size(48.dp).testTag("landing_send"),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "开始对话",
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().testTag("landing_plan_hint"),
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                !configured -> "尚未配置模型服务"
                                usingProTier -> "理阶 Pro · deepseek-v4-pro（经发布者代理）"
                                usingFreeTier -> "免费体验 · 智谱 GLM（经发布者代理，每日限额）"
                                currentModel.isNotBlank() -> "当前模型：$currentModel"
                                else -> "已配置模型服务"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        if (!configured) {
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
