package com.mychen.learnharness

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.mychen.learnharness.account.SupabaseConfig
import com.mychen.learnharness.ui.LearnHarnessApp
import com.mychen.learnharness.ui.MainViewModel
import com.mychen.learnharness.ui.theme.LearnHarnessTheme

/**
 * 单 Activity 容器。
 *
 * 通知点击：复习提醒的 PendingIntent 通过 Intent extra [EXTRA_OPEN_REVIEW]=true 打开本 Activity。
 * - 冷启动：onCreate 中读取并消费 extra，调用 [MainViewModel.requestOpenReview]；根组件收集
 *   `viewModel.openReview` 后切到「复习」tab（即使仍在加载本地数据，加载完成后也会落在复习页）。
 * - 已运行：Manifest 声明 `singleTop`，系统回调 onNewIntent；同样消费 extra 并请求打开复习
 *   （若正在会话页/账号页，会退出到复习页）。
 * - 消费后从 Intent 移除 extra，避免配置变更/重建时重复触发；请求状态由 ViewModel 持有，跨配置变更可靠。
 */
class MainActivity : ComponentActivity() {

    /** 供 Robolectric 测试观察请求状态/发起 onNewIntent；生产代码仅通过 ViewModel 使用。 */
    internal val viewModel: MainViewModel by viewModels {
        val app = application as LearnHarnessApplication
        MainViewModel.Factory(
            repository = app.container.repository,
            settingsStorage = app.container.settingsStorage,
            chatService = app.container.chatService,
            voiceRecorder = app.container.voiceRecorder,
            asrService = app.container.asrService,
            localAsrEngine = app.container.localAsrEngine,
            localAsrManager = app.container.localAsrManager,
            proAsrService = app.container.proAsrService,
            voiceSettingsStore = app.container.voiceSettingsStore,
            accountDeps = app.container.accountDeps,
            reviewStore = app.container.reviewStore,
            reviewTestModeStore = app.container.reviewTestModeStore,
            reminderScheduling = app.container.reviewReminderScheduler,
            reviewNotifier = app.container.reviewNotifier,
            freeTierSupabaseUrl = SupabaseConfig.fromBuildConfig().url,
            proStore = app.container.proStore,
            discoverStore = app.container.discoverStore,
            seedCatalogStore = app.container.seedCatalogStore,
            seedLinkStore = app.container.seedLinkStore,
            learningProfileStore = app.container.learningProfileStore,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        handleOpenReviewIntent(intent)
        enableEdgeToEdge()
        setContent {
            LearnHarnessTheme {
                LearnHarnessApp(viewModel = viewModel)
            }
        }
    }

    // 放宽为 public：便于 Robolectric 集成测试直接模拟“已运行时收到通知点击”；生产行为不变（singleTop 仍由系统回调）。
    public override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenReviewIntent(intent)
    }

    /** 读取并消费 `open_review` extra；只有显式 true 才请求切到复习页。 */
    private fun handleOpenReviewIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(EXTRA_OPEN_REVIEW, false)) {
            viewModel.requestOpenReview()
        }
        // 无论值真假都清掉，避免 Activity 重建时重复切页。
        if (intent.hasExtra(EXTRA_OPEN_REVIEW)) {
            intent.removeExtra(EXTRA_OPEN_REVIEW)
        }
    }

    companion object {
        /** 通知点击打开复习页的 Intent extra 名（与 android-core 的通知 PendingIntent 约定一致）。 */
        const val EXTRA_OPEN_REVIEW = "open_review"
    }
}
