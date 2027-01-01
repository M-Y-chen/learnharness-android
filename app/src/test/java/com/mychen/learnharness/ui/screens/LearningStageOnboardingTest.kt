package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.mychen.learnharness.domain.discover.DiscoverArt
import com.mychen.learnharness.domain.discover.DiscoverCard
import com.mychen.learnharness.domain.discover.DiscoverCategory
import com.mychen.learnharness.domain.discover.DiscoverLevel
import com.mychen.learnharness.domain.seed.LearningProfile
import com.mychen.learnharness.domain.seed.SeedCatalog
import com.mychen.learnharness.domain.seed.SeedCluster
import com.mychen.learnharness.domain.seed.SeedPoint
import com.mychen.learnharness.domain.seed.SeedStage
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * 1.9.4 首次选择：学段单选必选 + 学习方向多选（默认全选、至少 1 个）；设置里的修改弹窗保留已选方向。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class LearningStageOnboardingTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun cluster(id: String, stageId: String, title: String, category: DiscoverCategory, order: Int) =
        SeedCluster(id, stageId, title, category, "#E6B450", order)

    private fun point(id: String, clusterId: String, title: String, order: Int) = SeedPoint(
        id = id,
        clusterId = clusterId,
        cardId = id,
        title = title,
        summary = "$title 简介",
        aliases = emptyList(),
        level = DiscoverLevel.BASIC,
        recommended = true,
        sortOrder = order,
    )

    private fun card(id: String, title: String, category: DiscoverCategory, clusterId: String) = DiscoverCard(
        id = id,
        title = title,
        summary = "$title 简介",
        body = "$title 正文",
        category = category,
        level = DiscoverLevel.BASIC,
        tags = listOf("测试"),
        art = DiscoverArt.TRIANGLE,
        readMinutes = 1,
        subjectLabel = "",
        seedClusterId = clusterId,
    )

    private val catalog = SeedCatalog(
        version = 1,
        stages = listOf(
            SeedStage("junior", "初中", "打基础、建立直觉", 1),
            SeedStage("senior", "高中", "深化概念与推理", 2),
        ),
        clusters = listOf(
            cluster("junior-math", "junior", "数学", DiscoverCategory.MATH, 1),
            cluster("junior-physics", "junior", "物理", DiscoverCategory.PHYSICS, 2),
            cluster("senior-math", "senior", "数学", DiscoverCategory.MATH, 1),
        ),
        points = listOf(
            point("jm-1", "junior-math", "二元一次方程组", 1),
            point("jp-1", "junior-physics", "密度与物质鉴别", 1),
            point("sm-1", "senior-math", "导数与优化", 1),
        ),
        cards = listOf(
            card("jm-1", "二元一次方程组", DiscoverCategory.MATH, "junior-math"),
            card("jp-1", "密度与物质鉴别", DiscoverCategory.PHYSICS, "junior-physics"),
            card("sm-1", "导数与优化", DiscoverCategory.MATH, "senior-math"),
        ),
    )

    private fun setOnboarding(onSave: (LearningProfile) -> Unit) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                LearningStageOnboardingScreen(catalog = catalog, onSave = onSave)
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `onboarding requires a stage and defaults all directions of that stage`() {
        val saved = mutableListOf<LearningProfile>()
        setOnboarding { saved += it }

        composeRule.onNodeWithTag("onboarding_heading").assertExists()
        composeRule.onNodeWithText("先选择你的学习阶段").assertExists()
        // 学段必选：初始没有默认学段，方向区不显示，按钮禁用。
        composeRule.onNodeWithTag("onboarding_start").assertIsNotEnabled()
        composeRule.onNodeWithTag("onboarding_direction_junior-math").assertDoesNotExist()
        composeRule.onNodeWithTag("onboarding_stage_junior").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("onboarding_stage_junior").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_direction_junior-math").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_direction_junior-physics").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_start").assertIsEnabled()
        composeRule.onNodeWithText("开始学习").assertExists()

        // 可只保留部分方向。
        composeRule.onNodeWithTag("onboarding_direction_junior-physics").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_direction_junior-math").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_direction_junior-physics").assertIsNotSelected()
        composeRule.onNodeWithTag("onboarding_start").assertIsEnabled()

        // 至少保留 1 个方向：全部取消后报错并禁用。
        composeRule.onNodeWithTag("onboarding_direction_junior-math").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_direction_error").assertExists()
        composeRule.onNodeWithTag("onboarding_start").assertIsNotEnabled()

        // 全选恢复。
        composeRule.onNodeWithTag("onboarding_directions_all").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_direction_junior-math").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_direction_junior-physics").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_direction_error").assertDoesNotExist()

        // 切换学段：方向重置为新学段的默认全选。
        composeRule.onNodeWithTag("onboarding_stage_senior").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_stage_senior").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_direction_junior-math").assertDoesNotExist()
        composeRule.onNodeWithTag("onboarding_direction_senior-math").assertIsSelected()
        composeRule.onNodeWithTag("onboarding_start").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(listOf(LearningProfile("senior", listOf("senior-math"))), saved)
        }
    }

    @Test
    fun `onboarding saves chosen stage and partial directions`() {
        val saved = mutableListOf<LearningProfile>()
        setOnboarding { saved += it }
        composeRule.onNodeWithTag("onboarding_stage_junior").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_direction_junior-physics").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("onboarding_start").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(listOf(LearningProfile("junior", listOf("junior-math"))), saved)
        }
    }

    @Test
    fun `settings dialog keeps current selection and saves changes`() {
        val saved = mutableListOf<LearningProfile>()
        var dismissed = false
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                LearningProfileDialog(
                    catalog = catalog,
                    initial = LearningProfile("junior", listOf("junior-math")),
                    onSave = { saved += it },
                    onDismiss = { dismissed = true },
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_profile_dialog").assertExists()
        composeRule.onNodeWithTag("profile_stage_junior").assertIsSelected()
        composeRule.onNodeWithTag("profile_direction_junior-math").assertIsSelected()
        composeRule.onNodeWithTag("profile_direction_junior-physics").assertIsNotSelected()

        composeRule.onNodeWithTag("profile_direction_junior-physics").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_direction_junior-physics").assertIsSelected()
        composeRule.onNodeWithTag("learning_profile_save").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(listOf(LearningProfile("junior", listOf("junior-math", "junior-physics"))), saved)
            assertFalse("保存后由外部关闭，不应触发取消", dismissed)
        }
    }

    @Test
    fun `settings dialog cancel discards and switching stage resets directions to all`() {
        val saved = mutableListOf<LearningProfile>()
        var dismissed = false
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                LearningProfileDialog(
                    catalog = catalog,
                    initial = LearningProfile("junior", listOf("junior-math")),
                    onSave = { saved += it },
                    onDismiss = { dismissed = true },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("profile_stage_senior").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_stage_senior").assertIsSelected()
        composeRule.onNodeWithTag("profile_direction_junior-math").assertDoesNotExist()
        composeRule.onNodeWithTag("profile_direction_senior-math").assertIsSelected()

        composeRule.onNodeWithTag("learning_profile_cancel").performClick()
        composeRule.waitForIdle()
        composeRule.runOnIdle {
            assertEquals(0, saved.size)
            assertEquals(true, dismissed)
        }
    }
}
