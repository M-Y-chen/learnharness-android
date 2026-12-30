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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCatalog
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverRecommender
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.components.EmptyState

private const val FILTER_RECOMMEND = "recommend"
private const val FILTER_FAVORITES = "favorites"
private const val FILTER_PUBLISHED = "published"
private const val CARDS_PER_PAGE = 4

/**
 * 发现首页：每屏 4 张（2×2）原创图文知识卡，按当前难度与最近学习内容在本地排序。
 *
 * - 「为你推荐」按 [DiscoverRecommender] 排序；左右滑动看下一屏。
 * - 可按分类、我的收藏、我的发布筛选。
 * - 收藏/发布均仅本机保存；发布同时打开系统分享（个人发布/分享，非公共社区）。
 * - 卡片详情以全屏对话框展示完整文字；无需网络。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    cards: List<DiscoverCard> = DiscoverCatalog.cards,
    favoriteIds: Set<String> = emptySet(),
    publishedIds: Set<String> = emptySet(),
    sessions: List<Session> = emptyList(),
    notes: List<NotePoint> = emptyList(),
    review: ReviewUiState = ReviewUiState(),
    difficulty: Difficulty = Difficulty.ADAPTIVE,
    onToggleFavorite: (String) -> Unit = {},
    onPublish: (DiscoverCard) -> Unit = {},
    onOpenMenu: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var filterKey by rememberSaveable { mutableStateOf(FILTER_RECOMMEND) }
    var selectedCardId by rememberSaveable { mutableStateOf<String?>(null) }

    val ranked = remember(cards, sessions, notes, review, difficulty) {
        DiscoverRecommender.rank(
            cards = cards,
            context = DiscoverRecommender.contextFrom(sessions, notes, review, difficulty),
        )
    }
    val filtered = remember(ranked, filterKey, favoriteIds, publishedIds) {
        when (filterKey) {
            FILTER_FAVORITES -> ranked.filter { it.id in favoriteIds }
            FILTER_PUBLISHED -> ranked.filter { it.id in publishedIds }
            FILTER_RECOMMEND -> ranked
            else -> ranked.filter { it.category.id == filterKey }
        }
    }
    val pages = remember(filtered) { filtered.chunked(CARDS_PER_PAGE) }
    val pageCount = pages.size
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    LaunchedEffect(filterKey, pageCount) { if (pageCount > 0) pagerState.scrollToPage(0) }

    val selectedCard = selectedCardId?.let { id -> cards.firstOrNull { it.id == id } }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = onOpenMenu, modifier = Modifier.testTag("discover_open_menu")) {
                    Icon(Icons.Default.Menu, contentDescription = "打开菜单", tint = colors.onSurface)
                }
            },
            title = {
                Column {
                    Text("发现", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = "每天一点，把基础打牢",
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

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 2.dp, bottom = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DiscoverFilterChip(
                    label = "为你推荐",
                    selected = filterKey == FILTER_RECOMMEND,
                    tag = "discover_filter_recommend",
                    onClick = { filterKey = FILTER_RECOMMEND },
                )
                DiscoverFilterChip(
                    label = "收藏" + if (favoriteIds.isNotEmpty()) " ${favoriteIds.size}" else "",
                    selected = filterKey == FILTER_FAVORITES,
                    tag = "discover_filter_favorites",
                    onClick = { filterKey = FILTER_FAVORITES },
                )
                DiscoverFilterChip(
                    label = "发布" + if (publishedIds.isNotEmpty()) " ${publishedIds.size}" else "",
                    selected = filterKey == FILTER_PUBLISHED,
                    tag = "discover_filter_published",
                    onClick = { filterKey = FILTER_PUBLISHED },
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
                    text = discoverFilterDescription(filterKey),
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
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                DiscoverEmptyFilter(
                    filterKey = filterKey,
                    onShowRecommend = { filterKey = FILTER_RECOMMEND },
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
            isPublished = selectedCard.id in publishedIds,
            onToggleFavorite = { onToggleFavorite(selectedCard.id) },
            onPublish = { onPublish(selectedCard) },
            onDismiss = { selectedCardId = null },
        )
    }
}

private fun discoverFilterDescription(filterKey: String): String = when (filterKey) {
    FILTER_RECOMMEND -> "按当前难度与最近学习内容推荐 · 左右滑动看下一屏"
    FILTER_FAVORITES -> "我收藏的知识卡 · 仅保存在本机"
    FILTER_PUBLISHED -> "我发布的知识卡 · 本机记录 + 系统分享"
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
            DiscoverArtwork(
                art = card.art,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.38f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            )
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
private fun DiscoverEmptyFilter(filterKey: String, onShowRecommend: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val title = when (filterKey) {
        FILTER_FAVORITES -> "还没有收藏"
        FILTER_PUBLISHED -> "还没有发布"
        else -> "这一类暂时没有知识卡"
    }
    val message = when (filterKey) {
        FILTER_FAVORITES -> "点卡片右下角的星标，就能把喜欢的知识卡收在这里。"
        FILTER_PUBLISHED -> "打开一张知识卡点「发布并分享」，它会记在「我的发布」里。"
        else -> "换一个分类或回到「为你推荐」看看。"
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
        if (filterKey != FILTER_RECOMMEND) {
            Button(
                onClick = onShowRecommend,
                modifier = Modifier.testTag("discover_empty_recommend"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("去看推荐")
            }
        }
    }
}

@Composable
private fun DiscoverDetailDialog(
    card: DiscoverCard,
    isFavorite: Boolean,
    isPublished: Boolean,
    onToggleFavorite: () -> Unit,
    onPublish: () -> Unit,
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
                                Button(
                                    onClick = onPublish,
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("discover_detail_publish"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isPublished) "已发布 · 再分享" else "发布并分享", maxLines = 1)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "收藏只保存在本机；发布后会记入「我的发布」并打开系统分享面板。",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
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
