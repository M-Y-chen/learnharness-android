package com.mychen.learnharness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.mychen.learnharness.ui.components.PrimaryTabHeader

private const val FILTER_AI = "ai"
private const val FILTER_BASIC = "basic"
private const val FILTER_FAVORITES = "favorites"
private const val CARDS_PER_PAGE = 4

/**
 * 发现首页：每屏 4 张（2×2）原创图文知识卡。
 *
 * - Pro / 自定义老师默认「AI 推荐」：优先展示 AI 根据知识云图生成的卡（[DiscoverCard.isAi]），
 *   不足 4 张的整数页时用内置基础卡补位；还没有 AI 卡时回退为内置推荐，避免空白。
 *   学习/云图/收藏变化或超过 24 小时，进入发现会由 ViewModel 自动生成一批；也可手动
 *   「换一批」或填写一次性的「想探索的方向」。
 * - 免费体验（[preferBasic] = true）默认「基础卡」，不自动生成；用户主动切到「AI 推荐」时
 *   才按需生成，避免免费模型质量波动与额度消耗影响第一印象。
 * - 主 Tab 使用紧凑顶栏（只保留菜单入口），不再重复页面大标题与 slogan。
 * - 「基础卡」保留内置 32 张（按 [DiscoverRecommender] 在本机排序）；左右滑动看下一屏。
 * - 可按分类、我的收藏筛选（会同时覆盖 AI 卡与内置卡）。
 * - 收藏仅本机保存；分享会生成卡片图片并打开系统分享（不保存“发布”状态，非公共社区）。
 * - 卡片详情可「学习这张卡」：一键创建并打开学习会话，自动带入卡片内容与系统记录的基础；
 *   详情中的「你的基础」：AI 卡显示生成时记录，内置卡/旧 AI 卡显示当前知识云图与复习记录。
 * - 卡片详情以全屏对话框展示完整文字；AI 卡带「AI 生成」标记、免责声明与移除入口。
 * - AI 只在生成时调用当前老师，展示/筛选/收藏均在本机完成；AI 卡只保存在本机，不改云图。
 */
@OptIn(ExperimentalMaterial3Api::class)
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
    // 免费体验：不进入发现就自动消耗免费额度；用户主动切到「AI 推荐」时才生成。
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
    val pages = remember(filtered) { filtered.chunked(CARDS_PER_PAGE) }
    val pageCount = pages.size
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    LaunchedEffect(filterKey, pageCount) { if (pageCount > 0) pagerState.scrollToPage(0) }

    val selectedCard = selectedCardId?.let { id -> allCards.firstOrNull { it.id == id } }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabHeader(
            onOpenMenu = onOpenMenu,
            menuTag = "discover_open_menu",
            modifier = Modifier.statusBarsPadding(),
        )

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 2.dp, bottom = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DiscoverFilterChip(
                    label = "AI 推荐",
                    selected = filterKey == FILTER_AI,
                    tag = "discover_filter_ai",
                    onClick = { filterKey = FILTER_AI },
                )
                DiscoverFilterChip(
                    label = "基础卡",
                    selected = filterKey == FILTER_BASIC,
                    tag = "discover_filter_basic",
                    onClick = { filterKey = FILTER_BASIC },
                )
                DiscoverFilterChip(
                    label = "收藏" + if (favoriteIds.isNotEmpty()) " ${favoriteIds.size}" else "",
                    selected = filterKey == FILTER_FAVORITES,
                    tag = "discover_filter_favorites",
                    onClick = { filterKey = FILTER_FAVORITES },
                )
                DiscoverCategory.entries.forEach { category ->
                    DiscoverFilterChip(
                        label = category.label,
                        selected = filterKey == category.id,
                        tag = "discover_filter_${category.id}",
                        onClick = { filterKey = category.id },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = discoverFilterDescription(
                        filterKey = filterKey,
                        aiAvailable = aiAvailable,
                        aiLoading = aiLoading,
                        aiError = aiError,
                        aiCount = aiCards.size,
                        builtInCount = cards.size,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f).testTag("discover_filter_description"),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (pageCount > 1) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${pagerState.currentPage + 1} / $pageCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                        modifier = Modifier.testTag("discover_page_indicator"),
                    )
                }
            }
            if (filterKey == FILTER_AI) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DiscoverActionChip(
                        label = "想探索的方向",
                        tag = "discover_ai_direction",
                        enabled = true,
                        onClick = { showAiDialog = true },
                    )
                    DiscoverActionChip(
                        label = if (aiLoading) "生成中…" else "换一批",
                        tag = "discover_ai_refresh",
                        enabled = aiAvailable && !aiLoading,
                        onClick = { onGenerateAi(null) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                DiscoverEmptyFilter(
                    filterKey = filterKey,
                    onShowAi = { filterKey = FILTER_AI },
                )
            }
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth().weight(1f).testTag("discover_pager"),
                pageSpacing = 8.dp,
            ) { pageIndex ->
                val page = pages.getOrNull(pageIndex).orEmpty()
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (row in 0 until 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (column in 0 until 2) {
                                val card = page.getOrNull(row * 2 + column)
                                if (card == null) {
                                    Spacer(modifier = Modifier.weight(1f).fillMaxHeight())
                                } else {
                                    DiscoverGridCard(
                                        card = card,
                                        isFavorite = card.id in favoriteIds,
                                        onOpen = { selectedCardId = card.id },
                                        onToggleFavorite = { onToggleFavorite(card.id) },
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                    )
                                }
                            }
                        }
                    }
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
            aiCardCount = aiCards.size,
            onGenerate = { direction ->
                onGenerateAi(direction)
                showAiDialog = false
            },
            onDismiss = { showAiDialog = false },
        )
    }
}

private fun discoverFilterDescription(
    filterKey: String,
    aiAvailable: Boolean,
    aiLoading: Boolean,
    aiError: String?,
    aiCount: Int,
    builtInCount: Int,
): String = when (filterKey) {
    FILTER_AI -> when {
        !aiAvailable -> "配置老师后，AI 会根据你的云图生成发现卡 · 当前展示基础卡"
        aiLoading && aiCount == 0 -> "AI 正在根据你的云图生成… 可先看基础卡"
        aiLoading -> "AI 正在生成新一批… 可先看已有卡片"
        !aiError.isNullOrBlank() && aiCount == 0 -> "AI 生成失败：$aiError · 当前展示基础卡"
        !aiError.isNullOrBlank() -> "AI 生成失败：$aiError · 已保留原卡片"
        aiCount > 0 -> "AI 根据云图生成 · $aiCount 张 · 左右滑动看更多"
        else -> "AI 将根据你的云图生成 · 当前展示基础卡"
    }
    FILTER_BASIC -> "内置基础卡 $builtInCount 张 · 按当前难度与最近学习排序"
    FILTER_FAVORITES -> "我收藏的知识卡 · 仅保存在本机"
    else -> "分类 · ${DiscoverCategory.fromId(filterKey)?.label ?: "知识卡"}"
}

@Composable
private fun DiscoverFilterChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primary else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onPrimary else colors.onSurfaceVariant,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.7f)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            maxLines = 1,
        )
    }
}

/** 发现页 AI 生成操作小按钮（想探索的方向 / 换一批），比筛选 chip 更紧凑。 */
@Composable
private fun DiscoverActionChip(
    label: String,
    tag: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) colors.primaryContainer.copy(alpha = 0.72f) else colors.surfaceContainerLow,
        contentColor = if (enabled) colors.onPrimaryContainer else colors.onSurfaceVariant.copy(alpha = 0.55f),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun DiscoverGridCard(
    card: DiscoverCard,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onOpen)
            .testTag("discover_card_${card.id}"),
        shape = shape,
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.38f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            ) {
                DiscoverArtwork(art = card.art, modifier = Modifier.fillMaxSize())
                if (card.isAi) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .testTag("discover_ai_badge_${card.id}"),
                        shape = RoundedCornerShape(8.dp),
                        color = colors.primary.copy(alpha = 0.94f),
                        contentColor = colors.onPrimary,
                        tonalElevation = 2.dp,
                    ) {
                        Text(
                            text = "AI",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(start = 10.dp, end = 8.dp, top = 7.dp, bottom = 6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = card.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = card.level.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = card.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${card.readMinutes} 分钟",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("discover_favorite_${card.id}")
                            .semantics {
                                contentDescription = if (isFavorite) "取消收藏 ${card.title}" else "收藏 ${card.title}"
                            },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (isFavorite) Color(0xFFE0A100) else colors.onSurfaceVariant.copy(alpha = 0.75f),
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverEmptyFilter(filterKey: String, onShowAi: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val title = when (filterKey) {
        FILTER_AI -> "还没有 AI 知识卡"
        FILTER_BASIC -> "暂无内置基础卡"
        FILTER_FAVORITES -> "还没有收藏"
        else -> "这一类暂时没有知识卡"
    }
    val message = when (filterKey) {
        FILTER_AI -> "可以点「换一批」让 AI 根据你的云图生成；也可以先看基础卡。"
        FILTER_BASIC -> "内置基础卡暂时不可用，请稍后再试。"
        FILTER_FAVORITES -> "点卡片右下角的星标，就能把喜欢的知识卡收在这里。"
        else -> "换一个分类或回到「AI 推荐」看看。"
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        EmptyState(
            icon = Icons.Default.Star,
            title = title,
            message = message,
        )
        if (filterKey != FILTER_AI) {
            Button(
                onClick = onShowAi,
                modifier = Modifier.testTag("discover_empty_ai"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("去看 AI 推荐")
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
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "你的基础",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = sourceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(6.dp))
            if (basis.isEmpty) {
                Text(
                    text = "系统暂无学习记录，将从基础入门开始。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            } else {
                BasisLine(label = "已掌握", points = basis.mastered, withStability = false)
                BasisLine(label = "学习中", points = basis.learning, withStability = true)
                BasisLine(label = "未开始", points = basis.notStarted, withStability = false)
            }
            Spacer(Modifier.height(4.dp))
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
private fun BasisLine(label: String, points: List<DiscoverBasisPoint>, withStability: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "$label（${points.size}）",
            style = MaterialTheme.typography.labelSmall,
            color = colors.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(86.dp),
        )
        Text(
            text = if (points.isEmpty()) {
                "（暂无）"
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
            lineHeight = 19.sp,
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
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(top = 36.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.94f)
                    .testTag("discover_detail"),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.surface,
                tonalElevation = 8.dp,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.55f)
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                        ) {
                            DiscoverArtwork(art = card.art, modifier = Modifier.fillMaxSize())
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surface.copy(alpha = 0.82f))
                                    .testTag("discover_detail_close"),
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "关闭", tint = colors.onSurface)
                            }
                        }
                        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (card.isAi) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.primary.copy(alpha = 0.12f),
                                        contentColor = colors.primary,
                                        modifier = Modifier.testTag("discover_detail_ai_badge"),
                                    ) {
                                        Text(
                                            text = "AI 生成",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = card.category.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "  ·  ${card.level.label}  ·  ${card.readMinutes} 分钟",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = card.summary,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant,
                                lineHeight = 23.sp,
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = card.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                                lineHeight = 23.sp,
                            )
                            Spacer(Modifier.height(18.dp))
                            DiscoverBasisPanel(card = card, currentBasis = currentBasis)
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onLearn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("discover_detail_learn"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("学习这张卡")
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedButton(
                                    onClick = onToggleFavorite,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("discover_detail_favorite"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isFavorite) Color(0xFFE0A100) else colors.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isFavorite) "已收藏" else "收藏")
                                }
                                OutlinedButton(
                                    onClick = onShare,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("discover_detail_share"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("分享卡片", maxLines = 1)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            if (card.isAi) {
                                Text(
                                    text = "AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.error,
                                    modifier = Modifier.testTag("discover_detail_ai_note"),
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                text = "收藏只保存在本机；分享会生成一张卡片图片并打开系统分享面板（不保存发布状态）。",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                            if (card.isAi) {
                                Spacer(Modifier.height(4.dp))
                                TextButton(
                                    onClick = {
                                        onDeleteAi()
                                        onDismiss()
                                    },
                                    modifier = Modifier.testTag("discover_detail_delete_ai"),
                                ) {
                                    Text("移除这张 AI 卡", color = colors.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 「想探索的方向」弹窗：一次性输入，不写入设置；「生成」会按当前方向生成一批（留空则按云图自动选题）。 */
@Composable
private fun DiscoverAiDialog(
    aiAvailable: Boolean,
    aiLoading: Boolean,
    aiError: String?,
    aiCardCount: Int,
    onGenerate: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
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
                shape = RoundedCornerShape(24.dp),
                color = colors.surface,
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Text(
                        "AI 生成发现卡",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                    )
                Text(
                    "会把云图中的知识要点标题/摘要、收藏与最近学习主题发给当前老师，用于生成 4 张新卡；卡片保存在本机，插图继续从原创插图库匹配。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    "生成会使用当前老师，消耗 1 次模型请求；同一上下文自动失败后 10 分钟内不会自动重试。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                if (!aiAvailable) {
                    Text(
                        "尚未配置老师，请先到「设置」配置后再生成。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                        modifier = Modifier.testTag("discover_ai_dialog_unavailable"),
                    )
                }
                if (!aiError.isNullOrBlank()) {
                    Text(
                        "上次失败：$aiError",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                        modifier = Modifier.testTag("discover_ai_dialog_error"),
                    )
                }
                OutlinedTextField(
                    value = direction,
                    onValueChange = { if (it.length <= DiscoverAi.MAX_DIRECTION_CHARS) direction = it },
                    modifier = Modifier.fillMaxWidth().testTag("discover_ai_direction_input"),
                    label = { Text("想探索的方向（可选）") },
                    placeholder = { Text("例如：概率在日常决策中的应用") },
                    singleLine = true,
                    enabled = aiAvailable && !aiLoading,
                )
                if (aiCardCount > 0) {
                    Text(
                        "已有 $aiCardCount 张 AI 卡；新一批会排在最前，旧卡保留（收藏的不会被自动淘汰）。",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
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
                        Button(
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
