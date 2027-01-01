package com.mychen.learnharness.ui.screens

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCluster
import com.mychen.learnharness.domain.seed.SeedPoint
import com.mychen.learnharness.domain.seed.SeedStage
import com.mychen.learnharness.review.Difficulty
import com.mychen.learnharness.review.ReviewUiState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 1.9.4 发现页首次规则与种子内容：
 *  - 无学习记录：所有人默认「推荐」= 种子推荐卡，不调用 AI；收藏不算学习记录；
 *  - 有记录后恢复分层：Pro/自定义默认推荐并自动生成，免费默认基础卡、仅主动切到推荐时生成；
 *  - 从种子卡学习返回（无记录 → 有记录）免费层回基础卡且不自动生成；
 *  - 按学段+方向过滤推荐/基础卡/分类；收藏显示全部；推荐 = AI 卡 + 种子卡（不再用基础卡补位）。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class DiscoverSeedTest {

    @get:Rule
    val composeRule = createComposeRule()

    // ---- 测试种子库：2 学段 / 3 星系 / 7 个种子点 ----
    private fun card(
        id: String,
        title: String,
        category: DiscoverCategory,
        subject: String,
        clusterId: String,
    ) = DiscoverCard(
        id = id,
        title = title,
        summary = "$title 的一句话导语，用来验证列表与详情。",
        body = "$title 的正文第一段。\n\n$title 的正文第二段，用来验证详情展示。",
        category = category,
        level = DiscoverLevel.BASIC,
        tags = listOf("种子"),
        art = DiscoverArt.TRIANGLE,
        readMinutes = 1,
        isAi = false,
        basis = null,
        subjectLabel = subject,
        seedClusterId = clusterId,
    )

    private fun point(id: String, clusterId: String, title: String, recommended: Boolean, order: Int) = SeedPoint(
        id = id,
        clusterId = clusterId,
        cardId = id,
        title = title,
        summary = "$title 的简介。",
        aliases = emptyList(),
        level = DiscoverLevel.BASIC,
        recommended = recommended,
        sortOrder = order,
    )

    private val seedCatalog = SeedCatalog(
        version = 1,
        publishedAt = "2026-12-31",
        stages = listOf(
            SeedStage("junior", "初中", "初中内容", 1),
            SeedStage("senior", "高中", "高中内容", 2),
        ),
        clusters = listOf(
            SeedCluster("junior-math", "junior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
            SeedCluster("junior-physics", "junior", "物理", DiscoverCategory.PHYSICS, "#5B9CF6", 2),
            SeedCluster("senior-math", "senior", "数学", DiscoverCategory.MATH, "#E6B450", 1),
        ),
        points = listOf(
            point("jm-1", "junior-math", "数学·推荐一", true, 1),
            point("jm-2", "junior-math", "数学·推荐二", true, 2),
            point("jm-3", "junior-math", "数学·基础一", false, 3),
            point("jp-1", "junior-physics", "物理·推荐一", true, 1),
            point("jp-2", "junior-physics", "物理·基础一", false, 2),
            point("sm-1", "senior-math", "高中·推荐一", true, 1),
            point("sm-2", "senior-math", "高中·基础一", false, 2),
        ),
        cards = listOf(
            card("jm-1", "数学·推荐一", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jm-2", "数学·推荐二", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jm-3", "数学·基础一", DiscoverCategory.MATH, "数学", "junior-math"),
            card("jp-1", "物理·推荐一", DiscoverCategory.PHYSICS, "物理", "junior-physics"),
            card("jp-2", "物理·基础一", DiscoverCategory.PHYSICS, "物理", "junior-physics"),
            card("sm-1", "高中·推荐一", DiscoverCategory.MATH, "数学", "senior-math"),
            card("sm-2", "高中·基础一", DiscoverCategory.MATH, "数学", "senior-math"),
        ),
    )

    private val juniorProfile = LearningProfile("junior", listOf("junior-math", "junior-physics"))

    private val recordSession = Session(
        id = "learned-session",
        mode = SessionMode.LEARN,
        title = "占位学习记录",
        goal = "占位学习记录",
    )

    private fun aiCard(
        id: String,
        category: DiscoverCategory = DiscoverCategory.MATH,
        title: String = "生成卡·$id",
    ) = DiscoverCard(
        id = id,
        title = title,
        summary = "由老师根据云图生成的导语。",
        body = "生成卡正文第一段。\n\n生成卡正文第二段。",
        category = category,
        level = DiscoverLevel.BASIC,
        tags = listOf("云图"),
        art = DiscoverArt.PROBABILITY,
        readMinutes = 1,
        isAi = true,
        basis = null,
    )

    private val learned = mutableListOf<DiscoverCard>()
    private val generated = mutableListOf<String?>()
    private var autoGenerateCalls = 0

    private fun setSeedDiscover(
        preferBasic: Boolean = false,
        hasRecords: Boolean = false,
        aiCards: List<DiscoverCard> = emptyList(),
        favoriteIds: Set<String> = emptySet(),
        profile: LearningProfile? = juniorProfile,
        notes: List<NotePoint> = emptyList(),
        sessions: List<Session> = emptyList(),
    ) {
        learned.clear()
        generated.clear()
        autoGenerateCalls = 0
        val effectiveSessions = when {
            sessions.isNotEmpty() -> sessions
            hasRecords -> listOf(recordSession)
            else -> emptyList()
        }
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                DiscoverScreen(
                    cards = seedCatalog.cards,
                    aiCards = aiCards,
                    favoriteIds = favoriteIds,
                    sessions = effectiveSessions,
                    notes = notes,
                    review = ReviewUiState(),
                    difficulty = Difficulty.ADAPTIVE,
                    aiLoading = false,
                    aiError = null,
                    aiAvailable = true,
                    autoReady = true,
                    preferBasic = preferBasic,
                    seedCatalog = seedCatalog,
                    learningProfile = profile,
                    onLearnCard = { learned += it },
                    onGenerateAi = { generated += it },
                    onAutoGenerate = { autoGenerateCalls += 1 },
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `first use defaults to recommended seed cards for pro and never calls ai`() {
        setSeedDiscover(preferBasic = false, hasRecords = false)

        composeRule.onNodeWithTag("discover_filter_ai").assertIsSelected()
        // 推荐 = 所选学段+方向的种子推荐卡（2 数学 + 1 物理），不混入基础卡或其它学段。
        composeRule.onNodeWithTag("discover_card_jm-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-2").assertExists()
        composeRule.onNodeWithTag("discover_card_jp-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-3").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_jp-2").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_sm-1").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_sm-2").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals("首次无记录不应自动生成", 0, autoGenerateCalls) }
        composeRule.onNodeWithTag("discover_ai_status").assertDoesNotExist()
    }

    @Test
    fun `first use free tier also defaults to recommended seeds and makes zero ai calls`() {
        setSeedDiscover(preferBasic = true, hasRecords = false)

        composeRule.onNodeWithTag("discover_filter_ai").assertIsSelected()
        composeRule.onNodeWithTag("discover_card_jm-1").assertExists()
        composeRule.runOnIdle { assertEquals(0, autoGenerateCalls) }

        // 切到基础卡：只显示所选方向的基础种子卡；仍不触发 AI。
        composeRule.onNodeWithTag("discover_filter_basic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_card_jm-3").assertExists()
        composeRule.onNodeWithTag("discover_card_jp-2").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-1").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals(0, autoGenerateCalls) }

        // 即使主动切回推荐，首次（无记录）仍零 AI 调用。
        composeRule.onNodeWithTag("discover_filter_ai").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(0, autoGenerateCalls) }
        composeRule.onNodeWithTag("discover_card_jm-1").assertExists()
    }

    @Test
    fun `free tier with records defaults to base cards and generates only after explicit ai switch`() {
        val ai = aiCard("ai-1", DiscoverCategory.MATH)
        setSeedDiscover(preferBasic = true, hasRecords = true, aiCards = listOf(ai))

        composeRule.onNodeWithTag("discover_filter_basic").assertIsSelected()
        composeRule.onNodeWithTag("discover_card_jm-3").assertExists()
        composeRule.onNodeWithTag("discover_card_jp-2").assertExists()
        composeRule.onNodeWithTag("discover_card_ai-1").assertDoesNotExist()
        composeRule.runOnIdle { assertEquals("免费默认不自动生成", 0, autoGenerateCalls) }

        composeRule.onNodeWithTag("discover_filter_ai").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_filter_ai").assertIsSelected()
        composeRule.runOnIdle { assertEquals("主动切到推荐后生成一次", 1, autoGenerateCalls) }
        // 推荐 = AI 卡在前 + 种子推荐卡；基础卡不补位。
        composeRule.onNodeWithTag("discover_card_ai-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-2").assertExists()
        composeRule.onNodeWithTag("discover_card_jp-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-3").assertDoesNotExist()
    }

    @Test
    fun `pro with records auto generates and merges ai cards before seed recommendations without base fill`() {
        val ai = aiCard("ai-1", DiscoverCategory.MATH)
        setSeedDiscover(preferBasic = false, hasRecords = true, aiCards = listOf(ai))

        composeRule.runOnIdle { assertEquals(1, autoGenerateCalls) }
        composeRule.onNodeWithTag("discover_filter_ai").assertIsSelected()
        composeRule.onNodeWithTag("discover_card_ai-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-2").assertExists()
        composeRule.onNodeWithTag("discover_card_jp-1").assertExists()
        // 不再用基础卡/旧内置卡把 AI 卡补到 4 张。
        composeRule.onNodeWithTag("discover_card_jm-3").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_sm-1").assertDoesNotExist()
        val aiTop = composeRule.onNodeWithTag("discover_card_ai-1").getUnclippedBoundsInRoot().top
        val seedTop = composeRule.onNodeWithTag("discover_card_jm-1").getUnclippedBoundsInRoot().top
        assertTrue("AI 卡应排在种子推荐卡之前", aiTop < seedTop)
    }

    @Test
    fun `returning from a seed card on free tier switches to base cards without auto generation`() {
        val hasRecord = mutableStateOf(false)
        autoGenerateCalls = 0
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                DiscoverScreen(
                    cards = seedCatalog.cards,
                    aiCards = emptyList(),
                    favoriteIds = emptySet(),
                    sessions = if (hasRecord.value) listOf(recordSession) else emptyList(),
                    notes = emptyList(),
                    review = ReviewUiState(),
                    difficulty = Difficulty.ADAPTIVE,
                    aiAvailable = true,
                    autoReady = true,
                    preferBasic = true,
                    seedCatalog = seedCatalog,
                    learningProfile = juniorProfile,
                    onAutoGenerate = { autoGenerateCalls += 1 },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_filter_ai").assertIsSelected()
        composeRule.runOnIdle { assertEquals(0, autoGenerateCalls) }

        // 模拟：从种子卡学习完成返回 → 产生第一条学习记录。
        composeRule.runOnIdle { hasRecord.value = true }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_filter_basic").assertIsSelected()
        composeRule.onNodeWithTag("discover_card_jm-3").assertExists()
        composeRule.runOnIdle {
            assertEquals("从种子卡学习返回不应触发免费自动生成", 0, autoGenerateCalls)
        }

        // 之后用户主动点「推荐」→ 免费层按需生成一次。
        composeRule.onNodeWithTag("discover_filter_ai").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_filter_ai").assertIsSelected()
        composeRule.runOnIdle { assertEquals(1, autoGenerateCalls) }
    }

    @Test
    fun `favorites show cards from all stages and directions while recommendations stay scoped`() {
        val ai = aiCard("ai-x", DiscoverCategory.MATH)
        setSeedDiscover(
            preferBasic = false,
            hasRecords = true,
            aiCards = listOf(ai),
            favoriteIds = setOf("sm-1", "jp-1", "jm-3", "ai-x"),
            profile = LearningProfile("junior", listOf("junior-math")),
        )
        // 推荐只含所选方向（初中数学）的种子推荐卡。
        composeRule.onNodeWithTag("discover_card_jm-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-2").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-3").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_jp-1").assertDoesNotExist()

        composeRule.onNodeWithTag("discover_filter_favorites").performClick()
        composeRule.waitForIdle()
        // 收藏显示全部：跨学段/方向与 AI 卡都保留。
        composeRule.onNodeWithTag("discover_card_sm-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jp-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-3").assertExists()
        composeRule.onNodeWithTag("discover_card_ai-x").assertExists()
    }

    @Test
    fun `category dialog lists only selected stage clusters and filters seed and ai cards`() {
        val aiMath = aiCard("ai-math", DiscoverCategory.MATH)
        val aiPhys = aiCard("ai-phys", DiscoverCategory.PHYSICS)
        setSeedDiscover(
            preferBasic = false,
            hasRecords = true,
            aiCards = listOf(aiMath, aiPhys),
            profile = juniorProfile,
        )
        composeRule.onNodeWithTag("discover_filter_category").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_category_dialog").assertExists()
        composeRule.onNodeWithTag("discover_filter_junior-math").assertExists()
        composeRule.onNodeWithTag("discover_filter_junior-physics").assertExists()
        // 未选学段（高中）与旧 8 类 id 不出现在分类弹层。
        composeRule.onNodeWithTag("discover_filter_senior-math").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_filter_math").assertDoesNotExist()

        // 选「物理」：种子卡按星系归属，AI 卡按 8 类映射到同 category 的星系。
        composeRule.onNodeWithTag("discover_filter_junior-physics").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_category_dialog").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_jp-1").assertExists()
        composeRule.onNodeWithTag("discover_card_jp-2").assertExists()
        composeRule.onNodeWithTag("discover_card_ai-phys").assertExists()
        composeRule.onNodeWithTag("discover_card_jm-1").assertDoesNotExist()
        composeRule.onNodeWithTag("discover_card_ai-math").assertDoesNotExist()
    }

    @Test
    fun `seed card detail shows subject label content info note and learn callback`() {
        setSeedDiscover(preferBasic = false, hasRecords = false)
        composeRule.onNodeWithTag("discover_card_jm-1").performClick()
        composeRule.waitForIdle()

        composeRule.onNode(
            hasTestTag("discover_detail") and hasAnyDescendant(hasText("数学·推荐一")) and
                hasAnyDescendant(hasText("数学")) and hasAnyDescendant(hasText("基础", substring = true)),
        ).assertExists()
        composeRule.onNodeWithText("数学·推荐一 的正文第二段", substring = true).assertExists()

        // 非 AI 卡说明：来自预置内容库（不需要解释“生成”）。
        composeRule.onNodeWithTag("discover_detail_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail_info").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_detail_info_dialog").assertExists()
        composeRule.onNodeWithText("预置内容库", substring = true).assertExists()
        composeRule.onNodeWithTag("discover_info_close").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("discover_detail_learn").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle { assertEquals(listOf("jm-1"), learned.map { it.id }) }
        composeRule.onNodeWithTag("discover_detail").assertDoesNotExist()
    }

    @Test
    fun `new ai cards prepended when generation finishes become visible without switching tabs`() {
        val oldAi = aiCard("ai-old", DiscoverCategory.MATH, "旧推荐卡")
        val aiCardsState = mutableStateOf(listOf(oldAi))
        val aiLoadingState = mutableStateOf(false)
        autoGenerateCalls = 0
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                DiscoverScreen(
                    cards = seedCatalog.cards,
                    aiCards = aiCardsState.value,
                    favoriteIds = emptySet(),
                    sessions = listOf(recordSession),
                    notes = emptyList(),
                    review = ReviewUiState(),
                    difficulty = Difficulty.ADAPTIVE,
                    aiLoading = aiLoadingState.value,
                    aiError = null,
                    aiAvailable = true,
                    autoReady = true,
                    preferBasic = false,
                    seedCatalog = seedCatalog,
                    learningProfile = juniorProfile,
                    onAutoGenerate = { autoGenerateCalls += 1 },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_card_ai-old").assertIsDisplayed()

        // 生成开始（此时用户在列表顶部），随后新批次插到最前、旧卡与种子卡后移。
        composeRule.runOnIdle { aiLoadingState.value = true }
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            aiCardsState.value = listOf(
                aiCard("ai-new-1", DiscoverCategory.MATH, "新推荐卡一"),
                aiCard("ai-new-2", DiscoverCategory.PHYSICS, "新推荐卡二"),
                oldAi,
            )
            aiLoadingState.value = false
        }
        composeRule.waitForIdle()

        // 生成结束后应自动回到顶部，让新 AI 卡立即可见（不切换标签页）。
        composeRule.onNodeWithTag("discover_card_ai-new-1").assertIsDisplayed()
        composeRule.onNodeWithTag("discover_card_ai-new-2").assertIsDisplayed()
        val newTop = composeRule.onNodeWithTag("discover_card_ai-new-1").getUnclippedBoundsInRoot().top
        val oldTop = composeRule.onNodeWithTag("discover_card_ai-old").getUnclippedBoundsInRoot().top
        assertTrue("新 AI 卡应排在旧卡之前", newTop < oldTop)
    }
}
