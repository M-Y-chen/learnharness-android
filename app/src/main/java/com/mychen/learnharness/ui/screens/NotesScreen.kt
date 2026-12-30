package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.domain.TimeFormat
import com.mychen.learnharness.ui.components.ConfirmDialog
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.MarkdownText

/** 要点库中的一个来源分组。 */
private data class NoteGroup(
    val sessionId: String,
    val sessionTitle: String,
    val dateTimestamp: Long,
    val notes: List<NotePoint>,
)

/**
 * 知识要点库：按来源会话分组展示要点（标题 + Markdown 内容），支持搜索、删除单条（确认）、
 * 勾选后“用所选要点练习”（直接开始练习会话，由上层根据是否已配置模型服务决定是否跳转设置）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    notes: List<NotePoint>,
    selectedIds: List<String>,
    onToggleSelect: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onStartPractice: () -> Unit,
    onClearSelection: () -> Unit,
    /** 打开隐藏菜单（根组件传入）；为 null 时不显示菜单按钮，兼容既有调用/测试。 */
    onOpenMenu: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<NotePoint?>(null) }

    val filtered = remember(notes, query) {
        val q = query.trim()
        if (q.isEmpty()) {
            notes
        } else {
            notes.filter { it.title.contains(q, ignoreCase = true) || it.content.contains(q, ignoreCase = true) }
        }
    }
    val groups = remember(filtered) {
        filtered.groupBy { it.sessionId }
            .map { (sessionId, list) ->
                val sorted = list.sortedByDescending { it.updatedAt }
                val date = sorted.first().sessionCreatedAt.takeIf { it > 0L } ?: sorted.first().createdAt
                NoteGroup(
                    sessionId = sessionId,
                    sessionTitle = sorted.first().sessionTitle,
                    dateTimestamp = date,
                    notes = sorted,
                )
            }
            .sortedByDescending { group -> group.notes.maxOf { it.updatedAt } }
    }
    val validSelected = remember(selectedIds, notes) {
        val existing = notes.map { it.id }.toSet()
        selectedIds.filter { it in existing }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            navigationIcon = {
                if (onOpenMenu != null) {
                    IconButton(onClick = onOpenMenu, modifier = Modifier.testTag("notes_open_menu")) {
                        Icon(Icons.Default.Menu, contentDescription = "打开菜单", tint = colors.onSurface)
                    }
                }
            },
            title = {
                Column {
                    Text("知识要点", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = if (query.isNotBlank()) "搜索到 ${filtered.size} 条 · 共 ${notes.size} 条" else "按来源会话整理 · 共 ${notes.size} 条",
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

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("notes_search"),
            placeholder = { Text("搜索要点标题或内容") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "清空搜索")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )

        if (validSelected.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "已选 ${validSelected.size} 条要点",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                )
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = onClearSelection,
                    modifier = Modifier.testTag("notes_clear_selection"),
                ) {
                    Text("清空选择")
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                notes.isEmpty() -> EmptyState(
                    icon = Icons.Default.Star,
                    title = "还没有知识要点",
                    message = "完成一次学习后，AI 会在课程节点自动整理要点。也可以在学习会话中点「查看本课要点」查看。",
                )

                filtered.isEmpty() -> EmptyState(
                    icon = Icons.Default.Search,
                    title = "没有找到匹配的要点",
                    message = "换个关键词试试，或清空搜索。",
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    groups.forEach { group ->
                        item(key = "group-${group.sessionId}") {
                            SourceHeader(group = group)
                        }
                        items(group.notes, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                checked = note.id in validSelected,
                                onToggleSelect = { onToggleSelect(note.id) },
                                onDeleteRequest = { pendingDelete = note },
                            )
                        }
                        item(key = "space-${group.sessionId}") { Spacer(Modifier.height(6.dp)) }
                    }
                }
            }
        }

        // 底部操作条：用所选要点练习
        Surface(color = colors.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (validSelected.isEmpty()) "勾选要点后开始练习" else "已选 ${validSelected.size} 条要点",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                    Text(
                        text = if (validSelected.isEmpty()) "可多选；将直接用所选要点开始练习" else "将直接开始练习，AI 会一次一题",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onStartPractice,
                    enabled = validSelected.isNotEmpty(),
                    modifier = Modifier.height(44.dp).testTag("notes_start_practice"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("用所选要点练习", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    pendingDelete?.let { note ->
        ConfirmDialog(
            title = "删除这条要点？",
            text = "将删除「${note.title}」，且无法恢复。来源会话会保留，其他要点不受影响。",
            confirmLabel = "删除",
            destructive = true,
            onConfirm = {
                onDeleteNote(note.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun SourceHeader(group: NoteGroup) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp)
            .testTag("notes_group_header"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(colors.primary),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = group.sessionTitle,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append("来源会话")
                    val dateText = TimeFormat.formatDate(group.dateTimestamp)
                    if (dateText.isNotEmpty()) append(" · ").append(dateText)
                    append(" · ").append(group.notes.size).append(" 条要点")
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NoteCard(
    note: NotePoint,
    checked: Boolean,
    onToggleSelect: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("note_card_${note.id}"),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(
            width = if (checked) 1.5.dp else 1.dp,
            color = if (checked) colors.primary else colors.outlineVariant.copy(alpha = 0.7f),
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                    .toggleable(
                        value = checked,
                        role = Role.Checkbox,
                        onValueChange = { onToggleSelect() },
                    )
                    .padding(start = 4.dp, top = 4.dp, end = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = null,
                    modifier = Modifier.semantics { contentDescription = "选择要点：${note.title}" },
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDeleteRequest,
                    modifier = Modifier.testTag("note_delete_${note.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除要点：${note.title}",
                        tint = colors.onSurfaceVariant,
                    )
                }
            }
            MarkdownText(
                markdown = note.content,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp, top = 0.dp),
                fontSize = 14.5.sp,
                lineHeightMultiplier = 1.4f,
                throttleMs = 0L,
            )
        }
    }
}
