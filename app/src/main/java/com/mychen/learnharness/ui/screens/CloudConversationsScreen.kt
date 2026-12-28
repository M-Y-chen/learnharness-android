package com.mychen.learnharness.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.account.CloudConversation
import com.mychen.learnharness.domain.TimeFormat
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.InfoBanner
import com.mychen.learnharness.ui.components.MarkdownText
import com.mychen.learnharness.ui.theme.LocalLearnColors

/**
 * 云端会话只读列表：读取 `shared.conversation` 全部（电脑 + 手机），带来源标识；不提供跨端继续作答/提问。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudConversationsScreen(
    conversations: List<CloudConversation>,
    syncing: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val colors = MaterialTheme.colorScheme
    val sorted = conversations.sortedByDescending { it.updatedAtMs }
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("云端会话", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = "只读 · 来自电脑与手机",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("cloud_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                }
            },
            actions = {
                IconButton(
                    onClick = onRefresh,
                    enabled = !syncing,
                    modifier = Modifier.testTag("cloud_refresh"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "刷新云端会话")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
            ),
        )
        if (syncing) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text(
                text = "正在同步云端会话…",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )
        }
        if (sorted.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            ) {
                Spacer(Modifier.height(8.dp))
                InfoBanner(
                    text = "只读：这里显示电脑和手机同步到云端的会话，不能在此继续作答或提问。",
                    modifier = Modifier.testTag("cloud_info"),
                )
                EmptyState(
                    icon = Icons.Default.List,
                    title = "还没有云端会话",
                    message = "点击右上角刷新，或先在设备上开始学习并完成一次同步。云端会话只读，不会改动本机会话。",
                )
            }
            return
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "cloud_info") {
                InfoBanner(
                    text = "只读：这里显示电脑和手机同步到云端的会话，不能在此继续作答或提问。",
                    modifier = Modifier.testTag("cloud_info"),
                )
            }
            items(sorted, key = { it.id }) { conversation ->
                CloudConversationCard(conversation = conversation, onClick = { onOpen(conversation.id) })
            }
            item(key = "cloud_bottom_space") { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CloudConversationCard(conversation: CloudConversation, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val extended = LocalLearnColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cloud_item_${conversation.id}")
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TagChip(text = conversation.sourceLabel, color = extended.brandGradient.first())
                Spacer(Modifier.width(6.dp))
                TagChip(text = conversation.modeLabel, color = colors.primary)
                Spacer(Modifier.weight(1f))
                Text(
                    text = TimeFormat.formatUpdatedAt(conversation.updatedAtMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = conversation.title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "来自${conversation.sourceLabel} · ${conversation.messages.size} 条消息" +
                    if (conversation.notePoints.isNotEmpty()) " · ${conversation.notePoints.size} 条要点" else "",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TagChip(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/**
 * 云端会话只读详情：按角色标注 + Markdown 渲染 canonical 的 `messages[].markdown`；无输入框，不能作答/提问。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudConversationDetailScreen(
    conversation: CloudConversation,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = conversation.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "只读 · 来自${conversation.sourceLabel} · ${conversation.modeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("cloud_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(top = 6.dp, bottom = 30.dp)
                .testTag("cloud_detail"),
        ) {
            InfoBanner(
                text = "只读：这是来自${conversation.sourceLabel}的云端会话，不能在此继续作答或提问；更新于 " +
                    TimeFormat.formatUpdatedAt(conversation.updatedAtMs) + "。",
            )
            Spacer(Modifier.height(10.dp))
            if (conversation.messages.isEmpty()) {
                Text(
                    text = "（此会话没有可显示的正文消息）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            conversation.messages.forEach { message ->
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (message.role == "assistant") "AI 助手" else "你",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (message.role == "assistant") colors.primary else colors.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = TimeFormat.formatUpdatedAt(message.createdAtMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
                if (message.role == "assistant") {
                    MarkdownText(markdown = message.markdown, fontSize = 15.sp, lineHeightMultiplier = 1.45f)
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        MarkdownText(
                            markdown = message.markdown,
                            fontSize = 15.sp,
                            lineHeightMultiplier = 1.4f,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
                if (message.id != conversation.messages.lastOrNull()?.id) {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                }
            }
            if (conversation.notePoints.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = colors.outlineVariant)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "本课要点",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(8.dp))
                conversation.notePoints.forEach { point ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = point.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            MarkdownText(markdown = point.content, fontSize = 14.sp, lineHeightMultiplier = 1.4f)
                        }
                    }
                }
            }
        }
    }
}
