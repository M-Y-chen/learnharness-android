package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mychen.learnharness.R
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverAi
import com.mychen.learnharness.domain.discover.DiscoverBasis
import com.mychen.learnharness.domain.discover.DiscoverBasisPoint
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCatalog
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverRecommender
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCluster
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.LearnButton
import com.mychen.learnharness.ui.components.LearnDropdownMenu
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.components.LearnSegment
import com.mychen.learnharness.ui.components.LearnSegmented
import com.mychen.learnharness.ui.components.PrimaryTabHeader
import com.mychen.learnharness.ui.components.latexToReadableText
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.ui.theme.LearnPalette
import com.mychen.learnharness.ui.theme.LocalLearnColors

private const val FILTER_AI = "ai"
private const val FILTER_BASIC = "basic"
private const val FILTER_FAVORITES = "favorites"

/**
 * 发现首页（1.9.4：种子内容库 + 首次规则；沿用 1.9.3 桌面版的单列列表与隐藏说明）。
 *
 * - 种子内容库（[seedCatalog]）：按所选学段与学习方向（[learningProfile]）过滤推荐 / 基础卡 / 分类；
 *   收藏显示全部。推荐 = AI 卡（若有，最新在前）+ 种子推荐卡（不再用基础卡补位）；基础卡 = 非推荐种子卡
 *   （含按学段归入的 32 张经典卡）。无 catalog 时回退旧的内置 32 张卡逻辑（兜底/旧测试）。
 * - 无学习记录（无会话、无知识要点、无复习条目；收藏不算）：所有人默认「推荐」= 所选学段+方向的种子推荐卡，
 *   不调用 AI、零等待。
 * - 有学习记录：Pro / 自定义老师默认「推荐」并按条件自动生成；免费体验（[preferBasic] = true）默认「基础卡」，
 *   仅主动切到「推荐」、点刷新或填写方向时按需生成；从种子卡学习返回不触发免费自动生成。
 * - 顶栏只保留菜单、刷新与「⋯」（想探索的方向 / 推荐说明）；筛选=「推荐 / 基础卡 / 收藏」三段 +「分类」弹层；
 *   切换筛选回到列表顶部。
 * - 单列每行：左侧小缩略图 + 右侧衬线标题、一句话摘要、一行「学科 · 分钟」；右端收藏星标。
 * - 不强调 AI：界面不显示 AI 角标；AI 免责仅在隐藏的推荐说明与生成说明中。
 * - 卡片详情为全屏面板：顶栏关闭/收藏/分享/「⋯」；正文、你的基础、底部主按钮「学习这张卡」。
 * - 收藏仅本机保存；分享生成卡片图片并打开系统分享；不保存“发布”状态，非公共社区。
 */
@Composable
fun DiscoverScreen(
    cards: List<DiscoverCard> = DiscoverCatalog.cards,
    aiCards: List<DiscoverCard> = emptyList(),
    favoriteIds: Set<String> = emptySet(),
    sessions: List<Session> = emptyList(),
    notes: List<NotePoint> = emptyList(),
    review: ReviewUiState = ReviewUiState(),
    difficulty: Difficulty = Difficulty.ADAPTIVE,
    aiLoading: Boolean = false,
    aiError: String? = null,
    aiAvailable: Boolean = true,
    autoReady: Boolean = true,
    /** 免费体验：默认展示基础卡；AI 推荐仅在用户主动切到该 Tab 时生成（Pro/自定义仍默认 AI）。 */
    preferBasic: Boolean = false,
    /** 1.9.4 种子内容库；null 时回退旧的 32 张内置卡逻辑（兼容旧测试）。 */
    seedCatalog: SeedCatalog? = null,
    /** 首次选择的学习档案（学段 + 学习方向）；null 时不做学段/方向过滤（兼容旧测试）。 */
    learningProfile: LearningProfile? = null,
    onToggleFavorite: (String) -> Unit = {},
    onShareCard: (DiscoverCard) -> Unit = {},
    onLearnCard: (DiscoverCard) -> Unit = {},
    onGenerateAi: (String?) -> Unit = {},
    onDeleteAiCard: (String) -> Unit = {},
    onAutoGenerate: () -> Unit = {},
    onOpenMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    // 1.9.4：「无学习记录」= 无会话、无知识要点、无复习条目；收藏不算。
    val hasLearningRecords = sessions.isNotEmpty() || notes.isNotEmpty() || review.items.isNotEmpty()

    // 种子范围：所选学段 + 所选方向（catalog 存在但档案为空时展示全库，容错/测试）。
    val seedActive = seedCatalog != null && !seedCatalog.isEmpty
    val scopedClusters: List<SeedCluster> = remember(seedCatalog, learningProfile) {
        val catalog = seedCatalog ?: return@remember emptyList<SeedCluster>()
        val profile = learningProfile
        val stageId = profile?.stageId?.takeIf { catalog.stage(it) != null }
        if (stageId == null) {
            catalog.clusters
        } else {
            // 2.0.0：旧学习档案方向迁移（职教旧大类 → 新方向；旧大学物理 → 电子信息/机械/材料等）。
            val dirs = catalog.resolveDirections(stageId, profile.directions).toSet()
            catalog.clustersFor(stageId, dirs.takeIf { it.isNotEmpty() })
        }
    }
    val scopedClusterIds = remember(scopedClusters) { scopedClusters.map { it.id }.toSet() }
    val scopedPoints = remember(seedCatalog, scopedClusterIds) {
        seedCatalog?.points?.filter { it.clusterId in scopedClusterIds }.orEmpty()
    }
    val seedRecommended = remember(seedCatalog, scopedPoints) {
        if (!seedActive) emptyList() else scopedPoints.filter { it.recommended }.mapNotNull { seedCatalog?.card(it.cardId) }
    }
    val seedBase = remember(seedCatalog, scopedPoints) {
        if (!seedActive) emptyList() else scopedPoints.filter { !it.recommended }.mapNotNull { seedCatalog?.card(it.cardId) }
    }

    // 首次/无学习记录：所有人默认「推荐」（种子推荐卡），不自动生成；有记录后恢复 免费=基础卡 / Pro=推荐 的分层。
    var filterKey by rememberSaveable {
        mutableStateOf(if (preferBasic && hasLearningRecords) FILTER_BASIC else FILTER_AI)
    }
    var lastPreferBasic by rememberSaveable { mutableStateOf(preferBasic) }
    // 用户是否主动点过「推荐」分段；首次无记录默认落在「推荐」不算主动（从种子卡学习返回不触发免费自动生成）。
    var aiTabExplicit by rememberSaveable { mutableStateOf(false) }
    var lastHasRecords by rememberSaveable { mutableStateOf(hasLearningRecords) }
    var selectedCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAiDialog by rememberSaveable { mutableStateOf(false) }
    var showAiInfo by rememberSaveable { mutableStateOf(false) }
    var showCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showOverflowMenu by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    var lastFilterKey by rememberSaveable { mutableStateOf(filterKey) }
    // 切换「推荐 / 基础卡 / 收藏 / 分类」时回到列表顶部，避免从长列表底部切过去落在中间。
    LaunchedEffect(filterKey) {
        if (lastFilterKey != filterKey) {
            listState.scrollToItem(0)
            lastFilterKey = filterKey
        }
    }
    // 新一批 AI 卡插入「推荐」最前面时，LazyColumn 会按 key 锚定原来的首项，把新卡留在视口上方；
    // 若生成开始时用户就在列表顶部，生成结束后回到顶部，让新卡立即可见（在下方浏览时不打断）。
    var scrollToTopForNewAi by remember { mutableStateOf(false) }
    var wasAiLoading by remember { mutableStateOf(aiLoading) }
    LaunchedEffect(aiLoading, filterKey, listState) {
        if (aiLoading && !wasAiLoading) {
            scrollToTopForNewAi = filterKey == FILTER_AI && listState.firstVisibleItemIndex == 0
        } else if (!aiLoading && wasAiLoading) {
            if (scrollToTopForNewAi && filterKey == FILTER_AI) {
                listState.scrollToItem(0)
            }
            scrollToTopForNewAi = false
        }
        wasAiLoading = aiLoading
    }

    // 从设置切换老师后再回发现页：免费层必须落到「基础卡」，不能恢复成之前保存的「AI 推荐」。
    LaunchedEffect(preferBasic) {
        if (lastPreferBasic != preferBasic) {
            filterKey = if (preferBasic && hasLearningRecords) FILTER_BASIC else FILTER_AI
            lastPreferBasic = preferBasic
        }
    }
    // 首次无记录 → 产生第一条学习记录后恢复分层：免费层回到「基础卡」，不自动生成；Pro 留在「推荐」自动生成。
    LaunchedEffect(hasLearningRecords) {
        if (hasLearningRecords && !lastHasRecords && preferBasic && filterKey == FILTER_AI && !aiTabExplicit) {
            filterKey = FILTER_BASIC
        }
        lastHasRecords = hasLearningRecords
    }
    // 非免费层（Pro/自定义）：有学习记录后进入发现即可后台生成；首次无记录零 AI 调用。
    LaunchedEffect(autoReady, preferBasic, hasLearningRecords) {
        if (autoReady && !preferBasic && hasLearningRecords) onAutoGenerate()
    }
    // 免费体验：有学习记录且用户主动切到「推荐」时才按需生成；从种子卡学习返回不触发。
    LaunchedEffect(autoReady, preferBasic, filterKey, lastPreferBasic, hasLearningRecords, aiTabExplicit) {
        if (autoReady && preferBasic && hasLearningRecords && aiTabExplicit &&
            filterKey == FILTER_AI && lastPreferBasic == preferBasic
        ) {
            onAutoGenerate()
        }
    }

    val rankedBuiltIn = remember(cards, sessions, notes, review, difficulty) {
        DiscoverRecommender.rank(
            cards = cards,
            context = DiscoverRecommender.contextFrom(sessions, notes, review, difficulty),
        )
    }
    // 内置卡与旧 AI 卡没有保存生成时基础：打开时按当前知识云图/复习记录计算。
    val currentBasis = remember(notes, review, difficulty) {
        DiscoverAi.currentBasis(notes, review, difficulty)
    }
    val aiFeed = remember(aiCards, rankedBuiltIn) { DiscoverAi.aiFeed(aiCards, rankedBuiltIn) }
    val catalogCards = remember(seedCatalog) { seedCatalog?.cards.orEmpty() }
    // 收藏显示全部（不按学段/方向过滤）。
    val allCards = remember(aiCards, rankedBuiltIn, seedActive, catalogCards) {
        if (seedActive) aiCards + catalogCards else aiCards + rankedBuiltIn
    }
    // 推荐 = AI 卡（若有，最新在前）+ 种子推荐卡；不再用基础卡补位（基础卡独立在「基础卡」）。
    // 注意：aiFeed 会用内置卡把 AI 卡补到 4 的整数倍（旧逻辑），有种子库时不能走它，否则会混入未选方向的旧卡。
    val recommendedFeed = remember(aiCards, aiFeed, seedRecommended, seedActive) {
        if (seedActive) aiCards + seedRecommended else aiFeed
    }
    val baseFeed = remember(rankedBuiltIn, seedBase, seedActive) {
        if (seedActive) seedBase else rankedBuiltIn
    }
    val selectedCluster = seedCatalog?.cluster(filterKey)
    val filtered = remember(filterKey, recommendedFeed, baseFeed, allCards, favoriteIds, seedActive, selectedCluster) {
        when (filterKey) {
            FILTER_AI -> recommendedFeed
            FILTER_BASIC -> baseFeed
            FILTER_FAVORITES -> allCards.filter { it.id in favoriteIds }
            else -> if (seedActive) {
                val cluster = selectedCluster
                if (cluster != null) {
                    // 种子卡按所属星系归属；AI 卡按 8 类映射到同 category 的星系。
                    allCards.filter { card ->
                        card.seedClusterId == cluster.id || (card.isAi && card.category == cluster.category)
                    }
                } else {
                    val old = DiscoverCategory.fromId(filterKey)
                    allCards.filter { card -> card.isAi && old != null && card.category == old }
                }
            } else {
                allCards.filter { it.category.id == filterKey }
            }
        }
    }
    val selectedCard = selectedCardId?.let { id -> allCards.firstOrNull { it.id == id } }
    val isCategoryFilter = filterKey !in setOf(FILTER_AI, FILTER_BASIC, FILTER_FAVORITES)

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabHeader(
            onOpenMenu = onOpenMenu,
            menuTag = "discover_open_menu",
            modifier = Modifier.statusBarsPadding(),
        ) {
            LearnIconButton(
                icon = LearnIcons.Refresh,
                contentDescription = "换一批",
                onClick = { onGenerateAi(null) },
                enabled = aiAvailable && !aiLoading,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("discover_ai_refresh"),
            )
            Box {
                LearnIconButton(
                    icon = LearnIcons.More,
                    contentDescription = "更多",
                    onClick = { showOverflowMenu = true },
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("discover_more"),
                )
                LearnDropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("想探索的方向…") },
                        onClick = {
                            showOverflowMenu = false
                            showAiDialog = true
                        },
                        modifier = Modifier.testTag("discover_ai_direction"),
                    )
                    DropdownMenuItem(
                        text = { Text("推荐说明") },
                        onClick = {
                            showOverflowMenu = false
                            showAiInfo = true
                        },
                        modifier = Modifier.testTag("discover_ai_info"),
                    )
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LearnSegmented(
                    segments = listOf(
                        LearnSegment(tag = FILTER_AI, label = "推荐"),
                        LearnSegment(tag = FILTER_BASIC, label = "基础卡"),
                        LearnSegment(tag = FILTER_FAVORITES, label = "收藏"),
                    ),
                    selectedTag = if (filterKey in setOf(FILTER_AI, FILTER_BASIC, FILTER_FAVORITES)) filterKey else null,
                    onSelect = {
                        filterKey = it
                        if (it == FILTER_AI) aiTabExplicit = true
                    },
                    modifier = Modifier.weight(1f).testTag("discover_filter_segments"),
                    testTagPrefix = "discover_filter_",
                )
                Spacer(Modifier.width(8.dp))
                CategoryButton(
                    categoryLabel = when {
                        !isCategoryFilter -> "分类"
                        selectedCluster != null -> selectedCluster.title
                        else -> DiscoverCategory.fromId(filterKey)?.label ?: "分类"
                    },
                    active = isCategoryFilter,
                    onClick = { showCategoryDialog = true },
                )
            }

            if (filterKey == FILTER_AI &&
                (hasLearningRecords || aiLoading || !aiError.isNullOrBlank() || !aiAvailable)
            ) {
                val status = when {
                    !aiAvailable -> "尚未配置老师，配置后可生成推荐。"
                    aiLoading -> "正在生成…"
                    !aiError.isNullOrBlank() -> "生成失败：$aiError"
                    else -> null
                }
                if (status != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (aiLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colors.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = status,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (!aiAvailable) colors.onSurfaceVariant else if (!aiLoading && !aiError.isNullOrBlank()) colors.error else colors.onSurfaceVariant,
                            modifier = Modifier.testTag("discover_ai_status"),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                DiscoverEmptyFilter(filterKey = filterKey, onShowAi = { filterKey = FILTER_AI })
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("discover_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id }) { card ->
                    DiscoverListRow(
                        card = card,
                        isFavorite = card.id in favoriteIds,
                        onOpen = { selectedCardId = card.id },
                        onToggleFavorite = { onToggleFavorite(card.id) },
                    )
                }
            }
        }
    }

    if (selectedCard != null) {
        DiscoverDetailDialog(
            card = selectedCard,
            isFavorite = selectedCard.id in favoriteIds,
            currentBasis = currentBasis,
            onToggleFavorite = { onToggleFavorite(selectedCard.id) },
            onShare = { onShareCard(selectedCard) },
            onLearn = {
                selectedCardId = null
                onLearnCard(selectedCard)
            },
            onDeleteAi = { onDeleteAiCard(selectedCard.id) },
            onDismiss = { selectedCardId = null },
        )
    }

    if (showAiDialog) {
        DiscoverAiDialog(
            aiAvailable = aiAvailable,
            aiLoading = aiLoading,
            aiError = aiError,
            onGenerate = { direction ->
                onGenerateAi(direction)
                showAiDialog = false
            },
            onDismiss = { showAiDialog = false },
        )
    }

    if (showAiInfo) {
        DiscoverAiInfoDialog(onDismiss = { showAiInfo = false })
    }

    if (showCategoryDialog) {
        DiscoverCategoryDialog(
            selected = if (isCategoryFilter) filterKey else null,
            clusters = if (seedActive) scopedClusters else emptyList(),
            onSelect = { categoryId ->
                filterKey = categoryId
                showCategoryDialog = false
            },
            onDismiss = { showCategoryDialog = false },
        )
    }
}

/** 筛选行右侧的「分类」按钮：显示当前分类或默认文案；选中时用主色实底。 */
@Composable
private fun CategoryButton(
    categoryLabel: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("discover_filter_category"),
        shape = RoundedCornerShape(10.dp),
        color = if (active) colors.primary else colors.surfaceContainerLow,
        contentColor = if (active) colors.onPrimary else colors.onSurfaceVariant,
        border = BorderStroke(1.dp, if (active) colors.primary else colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(LearnIcons.Filter, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = categoryLabel,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 单列列表的一行：小缩略图 + 衬线标题 + 一句话摘要 + 元信息 + 收藏星标。 */
@Composable
private fun DiscoverListRow(
    card: DiscoverCard,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.Button, onClick = onOpen)
            .testTag("discover_card_${card.id}"),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DiscoverArtwork(
                art = card.art,
                modifier = Modifier.size(76.dp).clip(RoundedCornerShape(8.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    // 卡片刻意保持纯文本（不启用 Markdown 渲染）；AI 若违背纯文本约定带出公式，
                    // 这里兜底转成可读符号，不让 `$...$` / `\frac` 源码直接显示。
                    text = latexToReadableText(card.summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${card.subjectLabel ?: card.category.label} · ${card.readMinutes} 分钟",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(2.dp))
            LearnIconButton(
                icon = if (isFavorite) LearnIcons.StarFilled else LearnIcons.Star,
                contentDescription = if (isFavorite) "取消收藏 ${card.title}" else "收藏 ${card.title}",
                onClick = onToggleFavorite,
                tint = if (isFavorite) colors.onSurface else colors.onSurfaceVariant,
                iconSize = 22.dp,
                buttonSize = 44.dp,
                modifier = Modifier.testTag("discover_favorite_${card.id}"),
            )
        }
    }
}

@Composable
private fun DiscoverEmptyFilter(filterKey: String, onShowAi: () -> Unit) {
    val title = when (filterKey) {
        FILTER_AI -> "还没有推荐卡片"
        FILTER_BASIC -> "暂无内置基础卡"
        FILTER_FAVORITES -> "还没有收藏"
        else -> "这一类暂时没有知识卡"
    }
    val message = when (filterKey) {
        FILTER_AI -> "点右上角刷新，生成一批推荐。"
        FILTER_BASIC -> "内置基础卡暂时不可用，请稍后再试。"
        FILTER_FAVORITES -> "点卡片右侧的星标，就能收在这里。"
        else -> "换一个分类或回到「推荐」看看。"
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        EmptyState(
            icon = if (filterKey == FILTER_FAVORITES) LearnIcons.Star else LearnIcons.Book,
            title = title,
            message = message,
        )
        if (filterKey != FILTER_AI) {
            Spacer(Modifier.height(4.dp))
            LearnButton(
                onClick = onShowAi,
                modifier = Modifier.testTag("discover_empty_ai"),
            ) {
                Text("去看推荐")
            }
        }
    }
}

@Composable
private fun DiscoverBasisPanel(card: DiscoverCard, currentBasis: DiscoverBasis) {
    val colors = MaterialTheme.colorScheme
    val basis = card.basis ?: currentBasis
    val sourceLabel = when {
        card.basis != null -> "系统记录 · 生成时"
        card.isAi -> "系统记录 · 当前（生成时未记录）"
        else -> "系统记录 · 当前"
    }
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("discover_detail_basis"),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "你的基础",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = sourceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            if (basis.isEmpty) {
                Text(
                    text = "系统暂无学习记录，将从基础入门开始。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                BasisLine(label = "已掌握", points = basis.mastered, dot = LearnPalette.Success, withStability = false)
                BasisLine(label = "学习中", points = basis.learning, dot = LearnPalette.Warning, withStability = true)
                BasisLine(label = "未开始", points = basis.notStarted, dot = colors.outline, withStability = false)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "出题难度：${basis.difficulty.label}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
            if (basis.direction.isNotBlank()) {
                Text(
                    text = "生成时的探索方向：${basis.direction}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BasisLine(label: String, points: List<DiscoverBasisPoint>, dot: Color, withStability: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Row(
            modifier = Modifier.width(96.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "$label（${points.size}）",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        Text(
            text = if (points.isEmpty()) {
                "暂无"
            } else {
                points.joinToString("、") { point ->
                    if (withStability && point.stabilityDays > 0) {
                        "${point.title}（${point.stabilityDays} 天）"
                    } else {
                        point.title
                    }
                }
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (points.isEmpty()) colors.onSurfaceVariant else colors.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DiscoverDetailDialog(
    card: DiscoverCard,
    isFavorite: Boolean,
    currentBasis: DiscoverBasis,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onLearn: () -> Unit,
    onDeleteAi: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var showMenu by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(top = 28.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxSize()
                    .testTag("discover_detail"),
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                color = colors.background,
                tonalElevation = 0.dp,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LearnIconButton(
                            icon = LearnIcons.Close,
                            contentDescription = "关闭",
                            onClick = onDismiss,
                            modifier = Modifier.testTag("discover_detail_close"),
                        )
                        Spacer(Modifier.weight(1f))
                        LearnIconButton(
                            icon = if (isFavorite) LearnIcons.StarFilled else LearnIcons.Star,
                            contentDescription = if (isFavorite) "取消收藏" else "收藏",
                            onClick = onToggleFavorite,
                            tint = if (isFavorite) colors.onSurface else colors.onSurfaceVariant,
                            modifier = Modifier.testTag("discover_detail_favorite"),
                        )
                        LearnIconButton(
                            icon = LearnIcons.Share,
                            contentDescription = "分享卡片",
                            onClick = onShare,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.testTag("discover_detail_share"),
                        )
                        Box {
                            LearnIconButton(
                                icon = LearnIcons.More,
                                contentDescription = "更多",
                                onClick = { showMenu = true },
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.testTag("discover_detail_more"),
                            )
                            LearnDropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                            ) {
                                if (card.isAi) {
                                    DropdownMenuItem(
                                        text = { Text("生成说明") },
                                        onClick = {
                                            showMenu = false
                                            showInfo = true
                                        },
                                        modifier = Modifier.testTag("discover_detail_ai_info"),
                                    )
                                    DropdownMenuItem(
                                        text = { Text("移除这张卡", color = colors.error) },
                                        onClick = {
                                            showMenu = false
                                            onDeleteAi()
                                            onDismiss()
                                        },
                                        modifier = Modifier.testTag("discover_detail_delete_ai"),
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = { Text("说明") },
                                        onClick = {
                                            showMenu = false
                                            showInfo = true
                                        },
                                        modifier = Modifier.testTag("discover_detail_info"),
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                    ) {
                        DiscoverArtwork(
                            art = card.art,
                            modifier = Modifier.fillMaxWidth().height(208.dp).clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = card.subjectLabel ?: card.category.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "  ·  ${card.level.label}  ·  ${card.readMinutes} 分钟",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = latexToReadableText(card.summary),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = latexToReadableText(card.body),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface,
                        )
                        Spacer(Modifier.height(20.dp))
                        DiscoverBasisPanel(card = card, currentBasis = currentBasis)
                        Spacer(Modifier.height(16.dp))
                    }

                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                        LearnButton(
                            onClick = onLearn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("discover_detail_learn"),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(LearnIcons.Play, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("学习这张卡", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    if (showInfo) {
        val infoText = if (card.isAi) {
            "这张卡由当前老师根据知识云图中的要点、收藏与最近学习生成；新卡排在最前，最多保留 30 张（收藏不淘汰）。" +
                "卡片只保存在本机，不进入知识云图，也不改变掌握度与复习计划。"
        } else {
            "这张卡来自预置内容库（按当前学段与学习方向展示），按当前难度与最近学习在本机排序；不调用模型，也不会上传数据。"
        }
        val disclaimer = "AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。"
        LearnInfoDialog(
            title = if (card.isAi) "生成说明" else "说明",
            text = infoText,
            disclaimer = if (card.isAi) disclaimer else null,
            tag = "discover_detail_info_dialog",
            onDismiss = { showInfo = false },
        )
    }
}

/** 隐藏菜单里的说明弹层：15sp 正文，统一 14dp 圆角。 */
@Composable
private fun LearnInfoDialog(
    title: String,
    text: String,
    disclaimer: String? = null,
    tag: String,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag(tag),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                    if (disclaimer != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = disclaimer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.error,
                            modifier = Modifier.testTag("discover_detail_ai_note"),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("discover_info_close"),
                        ) {
                            Text("知道了")
                        }
                    }
                }
            }
        }
    }
}

/** 「想探索的方向」弹窗：一次性输入，不写入设置；留空则按云图自动选题。 */
@Composable
private fun DiscoverAiDialog(
    aiAvailable: Boolean,
    aiLoading: Boolean,
    aiError: String?,
    onGenerate: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val focus = LocalLearnColors.current.focus
    var direction by rememberSaveable { mutableStateOf("") }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("discover_ai_dialog"),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "想探索的方向",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "可选填；留空则根据云图选题。每次生成 4 张新卡，会消耗当前老师 1 次请求。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (!aiAvailable) {
                        Text(
                            text = "尚未配置老师，请先到「设置」配置后再生成。",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                            modifier = Modifier.testTag("discover_ai_dialog_unavailable"),
                        )
                    }
                    if (!aiError.isNullOrBlank()) {
                        Text(
                            text = "上次失败：$aiError",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                            modifier = Modifier.testTag("discover_ai_dialog_error"),
                        )
                    }
                    OutlinedTextField(
                        value = direction,
                        onValueChange = { if (it.length <= DiscoverAi.MAX_DIRECTION_CHARS) direction = it },
                        modifier = Modifier.fillMaxWidth().testTag("discover_ai_direction_input"),
                        placeholder = { Text("例如：概率在日常决策中的应用") },
                        singleLine = true,
                        enabled = aiAvailable && !aiLoading,
                        shape = RoundedCornerShape(8.dp),
                        textStyle = MaterialTheme.typography.bodyLarge,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = focus,
                            cursorColor = focus,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("discover_ai_dialog_cancel"),
                        ) {
                            Text("取消")
                        }
                        Spacer(Modifier.width(8.dp))
                        LearnButton(
                            onClick = { onGenerate(direction.trim().ifBlank { null }) },
                            enabled = aiAvailable && !aiLoading,
                            modifier = Modifier.testTag("discover_ai_generate"),
                        ) {
                            Text(if (aiLoading) "生成中…" else "生成")
                        }
                    }
                }
            }
        }
    }
}

/** 「推荐说明」：原先散落在发现页的说明行全部收进这个隐藏弹层。 */
@Composable
private fun DiscoverAiInfoDialog(onDismiss: () -> Unit) {
    LearnInfoDialog(
        title = "推荐说明",
        text = "推荐会先展示由当前老师根据知识云图中的要点、收藏与最近学习生成的卡片（每批 4 张），随后是预置内容库的推荐卡；" +
            "还没有学习记录时只展示预置推荐卡，不调用模型、不等待生成。\n\n" +
            "有学习记录后：Pro 与自定义老师默认展示推荐并按需自动生成；免费体验默认展示基础卡，主动切到「推荐」、点刷新或填写方向才会生成并消耗 1 次免费额度；" +
            "从预置卡学习返回不会自动生成。同一上下文自动失败后 10 分钟内不会自动重试。\n\n" +
            "生成时会把相关标题、摘要与最近学习主题发给当前老师，其余数据只在本机使用；新批次排在最前，最多保留 30 张（收藏不淘汰）。" +
            "生成与预置的卡片只在本机使用，不进入知识云图，也不改变掌握度与复习计划。\n\n" +
            "AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。",
        tag = "discover_ai_info_dialog",
        onDismiss = onDismiss,
    )
}

/** 分类选择弹层：8 个分类，替代原先横排的 8 个小标签。 */
@Composable
private fun DiscoverCategoryDialog(
    selected: String?,
    clusters: List<SeedCluster> = emptyList(),
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().testTag("discover_category_dialog"),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "选择分类",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    val options: List<Pair<String, String>> = if (clusters.isNotEmpty()) {
                        clusters.map { it.id to it.title }
                    } else {
                        DiscoverCategory.entries.map { it.id to it.label }
                    }
                    options.forEach { (optionId, optionLabel) ->
                        val isSelected = selected == optionId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { onSelect(optionId) },
                                )
                                .testTag("discover_filter_$optionId"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = optionLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) colors.onSurface else colors.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = LearnIcons.Check,
                                    contentDescription = "已选",
                                    tint = colors.onSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("discover_category_dialog_close"),
                        ) {
                            Text("关闭")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverArtwork(art: DiscoverArt, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(discoverArtRes(art)),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

private fun discoverArtRes(art: DiscoverArt): Int = when (art) {
    DiscoverArt.PROBABILITY -> R.drawable.discover_probability
    DiscoverArt.TRIANGLE -> R.drawable.discover_triangle
    DiscoverArt.GROWTH -> R.drawable.discover_growth
    DiscoverArt.FORCE -> R.drawable.discover_force
    DiscoverArt.WAVE -> R.drawable.discover_wave
    DiscoverArt.LEAF -> R.drawable.discover_leaf
    DiscoverArt.CELL -> R.drawable.discover_cell
    DiscoverArt.DNA -> R.drawable.discover_dna
    DiscoverArt.ATOM -> R.drawable.discover_atom
    DiscoverArt.FLASK -> R.drawable.discover_flask
    DiscoverArt.PERIODIC -> R.drawable.discover_periodic
    DiscoverArt.MOON -> R.drawable.discover_moon
    DiscoverArt.EARTH -> R.drawable.discover_earth
    DiscoverArt.WATER -> R.drawable.discover_water
    DiscoverArt.BALANCE -> R.drawable.discover_balance
    DiscoverArt.SUPPLY -> R.drawable.discover_supply
    DiscoverArt.MEMORY -> R.drawable.discover_memory
    DiscoverArt.FOCUS -> R.drawable.discover_focus
    DiscoverArt.BINARY -> R.drawable.discover_binary
    DiscoverArt.LOGIC -> R.drawable.discover_logic
}
