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
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.components.EmptyState
import com.mychen.learnharness.ui.components.LearnButton
import com.mychen.learnharness.ui.components.LearnDropdownMenu
import com.mychen.learnharness.ui.components.LearnIconButton
import com.mychen.learnharness.ui.components.LearnSegment
import com.mychen.learnharness.ui.components.LearnSegmented
import com.mychen.learnharness.ui.components.PrimaryTabHeader
import com.mychen.learnharness.ui.theme.LearnIcons
import com.mychen.learnharness.ui.theme.LearnPalette
import com.mychen.learnharness.ui.theme.LocalLearnColors

private const val FILTER_AI = "ai"
private const val FILTER_BASIC = "basic"
private const val FILTER_FAVORITES = "favorites"

/**
 * 发现首页（1.9.3 起对齐 Windows 桌面版：单列列表、黑白灰、说明收进隐藏菜单）。
 *
 * - Pro / 自定义老师默认「推荐」：优先展示由当前老师根据知识云图生成的卡（[DiscoverCard.isAi]），
 *   不足时用内置基础卡补位；学习/云图/收藏变化或超过 24 小时会自动生成一批；也可点右上角
 *   刷新「换一批」，或在「⋯」里填写一次性的「想探索的方向」。
 * - 免费体验（[preferBasic] = true）默认「基础卡」，不自动生成；主动切到「推荐」时才按需生成。
 * - 顶栏只保留菜单、刷新与「⋯」（想探索的方向 / 推荐说明）；筛选=「推荐 / 基础卡 / 收藏」
 *   三段 +「分类」弹层；不再有说明行、页码与轮播。
 * - 单列每行：左侧小缩略图 + 右侧衬线标题、一句话摘要、一行「分类 · 分钟」；右端收藏星标。
 * - 1.9.3 起不强调 AI：界面不显示 AI 角标；「AI」只保留在隐藏说明的免责声明（AI 生成内容仅供学习参考…）。
 * - 卡片详情为全屏面板：顶栏关闭/收藏/分享/「⋯」（生成说明、移除这张卡）；正文、你的基础、
 *   底部主按钮「学习这张卡」；难度、完整内容在详情查看。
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
    var filterKey by rememberSaveable {
        mutableStateOf(if (preferBasic) FILTER_BASIC else FILTER_AI)
    }
    var lastPreferBasic by rememberSaveable { mutableStateOf(preferBasic) }
    var selectedCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAiDialog by rememberSaveable { mutableStateOf(false) }
    var showAiInfo by rememberSaveable { mutableStateOf(false) }
    var showCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var showOverflowMenu by rememberSaveable { mutableStateOf(false) }

    // 从设置切换老师后再回发现页：免费层必须落到「基础卡」，不能恢复成之前保存的「AI 推荐」。
    LaunchedEffect(preferBasic) {
        if (lastPreferBasic != preferBasic) {
            filterKey = if (preferBasic) FILTER_BASIC else FILTER_AI
            lastPreferBasic = preferBasic
        }
    }
    // 非免费层（Pro/自定义）：进入发现即可后台生成 AI 卡。
    LaunchedEffect(autoReady, preferBasic) {
        if (autoReady && !preferBasic) onAutoGenerate()
    }
    // 免费体验：不在进入发现时自动消耗免费额度；用户主动切到「AI 推荐」时才生成。
    LaunchedEffect(autoReady, preferBasic, filterKey, lastPreferBasic) {
        if (autoReady && preferBasic && filterKey == FILTER_AI && lastPreferBasic == preferBasic) onAutoGenerate()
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
    val allCards = remember(aiCards, rankedBuiltIn) { aiCards + rankedBuiltIn }
    val filtered = remember(filterKey, aiFeed, rankedBuiltIn, allCards, favoriteIds) {
        when (filterKey) {
            FILTER_AI -> aiFeed
            FILTER_BASIC -> rankedBuiltIn
            FILTER_FAVORITES -> allCards.filter { it.id in favoriteIds }
            else -> allCards.filter { it.category.id == filterKey }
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
                    onSelect = { filterKey = it },
                    modifier = Modifier.weight(1f).testTag("discover_filter_segments"),
                    testTagPrefix = "discover_filter_",
                )
                Spacer(Modifier.width(8.dp))
                CategoryButton(
                    categoryLabel = if (isCategoryFilter) {
                        DiscoverCategory.fromId(filterKey)?.label ?: "分类"
                    } else {
                        "分类"
                    },
                    active = isCategoryFilter,
                    onClick = { showCategoryDialog = true },
                )
            }

            if (filterKey == FILTER_AI) {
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
                    text = card.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${card.category.label} · ${card.readMinutes} 分钟",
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
                                text = card.category.label,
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
                            text = card.summary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = card.body,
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
            "内置基础卡是固定的原创图文卡，按当前难度与最近学习在本机排序；不调用模型，也不会上传数据。"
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
        text = "推荐会优先展示由当前老师根据知识云图中的要点、收藏与最近学习生成的卡片，每批 4 张（不足由基础卡补位）；" +
            "生成时会把相关标题、摘要与最近学习主题发给当前老师，其余数据只在本机使用。\n\n" +
            "新批次排在最前，最多保留 30 张（收藏不淘汰）；生成的卡片只保存在本机，不进入知识云图，" +
            "也不改变掌握度与复习计划。\n\n" +
            "免费体验默认展示基础卡，切到「推荐」或点刷新才会生成并消耗 1 次免费额度；" +
            "同一上下文自动失败后 10 分钟内不会自动重试。\n\n" +
            "AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。",
        tag = "discover_ai_info_dialog",
        onDismiss = onDismiss,
    )
}

/** 分类选择弹层：8 个分类，替代原先横排的 8 个小标签。 */
@Composable
private fun DiscoverCategoryDialog(
    selected: String?,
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
                    DiscoverCategory.entries.forEach { category ->
                        val isSelected = selected == category.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { onSelect(category.id) },
                                )
                                .testTag("discover_filter_${category.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = category.label,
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
