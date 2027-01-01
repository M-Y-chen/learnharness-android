package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCluster
import com.mychen.learnharness.domain.seed.SeedStage
import com.mychen.learnharness.ui.components.LearnButton
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.components.LearnRadioButton
import com.mychen.learnharness.ui.theme.LearnIcons

/**
 * 1.9.4 首次选择（引导页）：学段单选必选 + 学习方向多选（所选学段的学科大类，默认全选、至少 1 个）。
 *
 * 尚未选择过的用户（含老用户升级后首次）先进入本页；选择保存在本机，之后可在「设置 → 学习阶段与方向」修改。
 * 旧笔记/会话不删除：不在所选范围内的笔记仍以中性白星显示在云图「我的星团」中；收藏始终显示全部。
 */
@Composable
fun LearningStageOnboardingScreen(
    catalog: SeedCatalog,
    onSave: (LearningProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val stages = remember(catalog) { catalog.stages.sortedBy { it.sortOrder } }
    var stageId by rememberSaveable { mutableStateOf("") }
    val clusters = remember(catalog, stageId) {
        if (stageId.isBlank()) emptyList() else catalog.clustersFor(stageId)
    }
    var selectedDirections by rememberSaveable(stageId, stateSaver = directionListSaver) {
        mutableStateOf(clusters.map { it.id })
    }
    val canStart = stageId.isNotBlank() && selectedDirections.isNotEmpty()

    Surface(modifier = modifier.fillMaxSize(), color = colors.background) {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
            ) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "理阶",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "先选择你的学习阶段",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                    modifier = Modifier.testTag("onboarding_heading"),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "推荐、基础卡与知识星系会按你的学段和学习方向准备。之后可在「设置」里随时修改；已有笔记与收藏不受影响。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(26.dp))
                Text(
                    text = "学段",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "单选，必选",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                stages.forEachIndexed { index, stage ->
                    if (index > 0) Spacer(Modifier.height(8.dp))
                    StageOption(
                        stage = stage,
                        selected = stageId == stage.id,
                        onClick = { stageId = stage.id },
                    )
                }

                if (stageId.isNotBlank()) {
                    Spacer(Modifier.height(26.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "学习方向",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "可多选，默认全选；至少保留 1 个",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        TextButton(
                            onClick = { selectedDirections = clusters.map { it.id } },
                            modifier = Modifier.testTag("onboarding_directions_all"),
                        ) {
                            Text("全选")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    DirectionGrid(
                        clusters = clusters,
                        selected = selectedDirections.toSet(),
                        onToggle = { id ->
                            selectedDirections = if (id in selectedDirections) {
                                selectedDirections - id
                            } else {
                                clusters.map { it.id }.filter { it == id || it in selectedDirections }
                            }
                        },
                    )
                    if (selectedDirections.isEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "请至少选择 1 个学习方向。",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                            modifier = Modifier.testTag("onboarding_direction_error"),
                        )
                    }
                }
                Spacer(Modifier.height(28.dp))
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                LearnButton(
                    onClick = { onSave(LearningProfile(stageId = stageId, directions = selectedDirections)) },
                    enabled = canStart,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("onboarding_start"),
                ) {
                    Text(
                        text = when {
                            stageId.isBlank() -> "请先选择学段"
                            selectedDirections.isEmpty() -> "请至少选择 1 个学习方向"
                            else -> "开始学习"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "还没有学习记录时，推荐页会直接显示预置推荐卡，不用等待生成。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * 设置页里的「学习阶段与方向」修改弹窗：初值 = 当前档案；保存后立即按新范围显示种子内容。
 */
@Composable
fun LearningProfileDialog(
    catalog: SeedCatalog,
    initial: LearningProfile,
    onSave: (LearningProfile) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val stages = remember(catalog) { catalog.stages.sortedBy { it.sortOrder } }
    var stageId by rememberSaveable {
        mutableStateOf(initial.stageId.takeIf { catalog.stage(it) != null } ?: "")
    }
    val clusters = remember(catalog, stageId) {
        if (stageId.isBlank()) emptyList() else catalog.clustersFor(stageId)
    }
    // 2.0.0：旧档案方向迁移（职教旧 6 大类 → 新 16 方向；旧大学「物理与工程」→ 电子信息/机械/材料等）。
    val initialDirections = remember(initial, catalog) {
        if (catalog.stage(initial.stageId) != null) {
            catalog.resolveDirections(initial.stageId, initial.directions).toSet()
        } else {
            initial.directions.toSet()
        }
    }
    var selectedDirections by rememberSaveable(stageId, stateSaver = directionListSaver) {
        mutableStateOf(
            if (stageId == initial.stageId) {
                clusters.map { it.id }.filter { it in initialDirections }
            } else {
                clusters.map { it.id }
            },
        )
    }
    val canSave = stageId.isNotBlank() && selectedDirections.isNotEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("learning_profile_dialog"),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "学习阶段与方向",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        LearnIconButton(
                            icon = LearnIcons.Close,
                            contentDescription = "关闭",
                            onClick = onDismiss,
                            tint = colors.onSurfaceVariant,
                            iconSize = 22.dp,
                            buttonSize = 40.dp,
                            modifier = Modifier.testTag("learning_profile_close"),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "只影响推荐、基础卡、分类、知识星系与出题方向；收藏始终显示全部，已有笔记保留。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 500.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = "学段",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(8.dp))
                        stages.forEachIndexed { index, stage ->
                            if (index > 0) Spacer(Modifier.height(8.dp))
                            StageOption(
                                stage = stage,
                                selected = stageId == stage.id,
                                onClick = { stageId = stage.id },
                                tagPrefix = "profile_stage_",
                            )
                        }
                        if (stageId.isNotBlank()) {
                            Spacer(Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "学习方向",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = { selectedDirections = clusters.map { it.id } },
                                    modifier = Modifier.testTag("profile_directions_all"),
                                ) {
                                    Text("全选")
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            DirectionGrid(
                                clusters = clusters,
                                selected = selectedDirections.toSet(),
                                onToggle = { id ->
                                    selectedDirections = if (id in selectedDirections) {
                                        selectedDirections - id
                                    } else {
                                        clusters.map { it.id }.filter { it == id || it in selectedDirections }
                                    }
                                },
                                tagPrefix = "profile_direction_",
                            )
                            if (selectedDirections.isEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "请至少保留 1 个学习方向。",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.error,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("learning_profile_cancel"),
                        ) {
                            Text("取消")
                        }
                        Spacer(Modifier.width(8.dp))
                        LearnButton(
                            onClick = { onSave(LearningProfile(stageId = stageId, directions = selectedDirections)) },
                            enabled = canSave,
                            modifier = Modifier.testTag("learning_profile_save"),
                        ) {
                            Text("保存")
                        }
                    }
                }
            }
        }
    }
}

private val directionListSaver = listSaver<List<String>, String>(
    save = { it },
    restore = { it },
)

@Composable
private fun StageOption(
    stage: SeedStage,
    selected: Boolean,
    onClick: () -> Unit,
    tagPrefix: String = "onboarding_stage_",
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .testTag("$tagPrefix${stage.id}"),
        shape = shape,
        color = if (selected) colors.surfaceContainerHigh else colors.surfaceContainerLow,
        border = BorderStroke(1.dp, if (selected) colors.onSurface else colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(
                    text = stage.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                )
                if (stage.description.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stage.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            LearnRadioButton(selected = selected, onClick = onClick)
        }
    }
}

@Composable
private fun DirectionGrid(
    clusters: List<SeedCluster>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    tagPrefix: String = "onboarding_direction_",
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        clusters.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { cluster ->
                    DirectionChip(
                        cluster = cluster,
                        checked = cluster.id in selected,
                        onClick = { onToggle(cluster.id) },
                        modifier = Modifier.weight(1f).testTag("$tagPrefix${cluster.id}"),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DirectionChip(
    cluster: SeedCluster,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    val domainColor = remember(cluster.color) { parseSeedColor(cluster.color) }
    Surface(
        modifier = modifier
            .clip(shape)
            .selectable(selected = checked, role = Role.Checkbox, onClick = onClick),
        shape = shape,
        color = if (checked) colors.surfaceContainerHigh else colors.surfaceContainerLow,
        border = BorderStroke(1.dp, if (checked) colors.onSurface else colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (domainColor != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (checked) domainColor else domainColor.copy(alpha = 0.45f)),
                )
            }
            Text(
                text = cluster.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (checked) colors.onSurface else colors.onSurfaceVariant,
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            if (checked) {
                Icon(
                    imageVector = LearnIcons.Check,
                    contentDescription = "已选",
                    tint = colors.onSurface,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/** 解析 `#RRGGBB` 领域色；非法返回 null（界面回退中性色）。 */
internal fun parseSeedColor(hex: String?): Color? {
    val raw = hex?.trim().orEmpty()
    if (!raw.startsWith("#")) return null
    val digits = raw.drop(1)
    if (digits.length != 6 && digits.length != 8) return null
    if (digits.any { it !in "0123456789abcdefABCDEF" }) return null
    val value = digits.toLong(16)
    return if (digits.length == 6) Color(0xFF000000L or value) else Color(value)
}
