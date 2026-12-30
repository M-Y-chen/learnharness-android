package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.domain.SessionProgress
import com.mychen.learnharness.domain.TimeFormat
import com.mychen.learnharness.ui.components.ConfirmDialog
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.ModeBadge

/**
 * 历史对话（收进隐藏菜单）：以往的学习 / 练习 / 复习会话列表，可继续或删除。
 * 首页不再展示会话列表，避免一进来就被“过去”占满；需要时从菜单进入。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    sessions: List<Session>,
    generatingSessionId: String?,
    onOpenSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onOpenMenu: () -> Unit,
    onNewLearning: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val sortedSessions = remember(sessions) { sessions.sortedByDescending { it.updatedAt } }
    var pendingDelete by remember { mutableStateOf<Session?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = onOpenMenu, modifier = Modifier.testTag("history_open_menu")) {
                    Icon(Icons.Default.Menu, contentDescription = "打开菜单", tint = colors.onSurface)
                }
            },
            title = {
                Column {
                    Text("历史对话", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = "以往的学习与复习 · 共 ${sortedSessions.size} 个",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
            ),
        )

        if (sortedSessions.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                EmptyState(
                    icon = Icons.Default.Edit,
                    title = "还没有学习对话",
                    message = "从「新的学习」开始，和 AI 聊两句确定目标后，对话与复习都会收在这里。",
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onNewLearning,
                    modifier = Modifier.testTag("history_new_learning"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("开始新的学习")
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.fillMaxHeight().widthIn(max = 760.dp).fillMaxWidth().testTag("history_list"),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(sortedSessions, key = { it.id }) { session ->
                        HistorySessionCard(
                            session = session,
                            generating = generatingSessionId == session.id,
                            onClick = { onOpenSession(session.id) },
                            onDeleteRequest = { pendingDelete = session },
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { session ->
        ConfirmDialog(
            title = "删除会话？",
            text = "删除「${session.title}」后，该会话的消息以及它生成的知识要点都会一并删除，且无法恢复。",
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                onDeleteSession(session.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistorySessionCard(
    session: Session,
    generating: Boolean,
    onClick: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var menuOpen by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onDeleteRequest)
            .testTag("session_card_${session.id}"),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ModeBadge(session.mode)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = TimeFormat.formatUpdatedAt(session.updatedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (generating) {
                        Spacer(Modifier.width(8.dp))
                        CircularProgressIndicator(
                            modifier = Modifier.size(11.dp),
                            strokeWidth = 1.5.dp,
                            color = colors.primary,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "生成中",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = SessionProgress.subtitle(session),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "会话更多操作：${session.title}",
                        tint = colors.onSurfaceVariant,
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("删除会话") },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onDeleteRequest()
                        },
                    )
                }
            }
        }
    }
}
