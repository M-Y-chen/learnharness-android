package com.mychen.learnharness

import android.content.Context
import com.mychen.learnharness.account.AccountDeps
import com.mychen.learnharness.account.KeystoreTokenStore
import com.mychen.learnharness.account.PrefsSyncMetaStore
import com.mychen.learnharness.account.SupabaseConfig
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.DiscoverStore
import com.mychen.learnharness.data.store.ProStore
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.data.store.SharedPreferencesProStore
import com.mychen.learnharness.data.store.SharedPreferencesDiscoverStore
import com.mychen.learnharness.data.store.SharedPreferencesSettingsStorage
import com.mychen.learnharness.data.seed.LearningProfileStore
import com.mychen.learnharness.data.seed.SeedCatalogStore
import com.mychen.learnharness.data.seed.SeedLinkStore
import com.mychen.learnharness.domain.ProTier
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.OpenAiClient
import com.mychen.learnharness.review.AndroidReviewNotifier
import com.mychen.learnharness.review.ReviewNotifier
import com.mychen.learnharness.review.ReviewReminderScheduler
import com.mychen.learnharness.review.ReviewReminderScheduling
import com.mychen.learnharness.review.ReviewStore
import com.mychen.learnharness.voice.AndroidVoiceRecorder
import com.mychen.learnharness.voice.AsrService
import com.mychen.learnharness.voice.DeepSeekAsrClient
import com.mychen.learnharness.voice.VoiceRecorder
import com.mychen.learnharness.vault.AndroidKeystoreSecretCipher
import com.mychen.learnharness.vault.PrefsVaultStore
import java.io.File

/** 手动依赖容器（无 Hilt/Dagger）：仓库、设置存储、模型客户端各一个。 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val repository: LearnRepository = LearnRepository(
        directory = File(appContext.filesDir, "learnharness-data"),
    )

    val settingsStorage: SettingsStorage = SharedPreferencesSettingsStorage(appContext)

    /** 理阶 Pro 的本机凭证与回退快照（独立 prefs，不参与设置/账号同步与 API Key 保险库）。 */
    val proStore: ProStore = SharedPreferencesProStore(appContext)

/** 「发现」收藏（独立 prefs，仅本机，不参与账号同步）。 */
    val discoverStore: DiscoverStore = SharedPreferencesDiscoverStore(appContext)

    /**
     * 1.9.4 种子内容库：内置快照 + 按版本从 Supabase 只读表更新（离线可用，不需要登录）。
     * 懒加载：仅真正进入主界面时读取 assets；Robolectric 账号/复习测试不触碰。
     */
    val seedCatalogStore: SeedCatalogStore by lazy { SeedCatalogStore(appContext) }

    /** 会话 → 种子点的显式关联（本机 prefs，不参与同步）。 */
    val seedLinkStore: SeedLinkStore by lazy { SeedLinkStore(appContext) }

    /** 首次选择的学习档案（学段 + 学习方向；本机 prefs）。 */
    val learningProfileStore: LearningProfileStore by lazy { LearningProfileStore(appContext) }

    /**
     * 复习数据（`filesDir/learnharness-data/review/state.json`）：进程内共享实例，
     * ViewModel、SyncEngine、通知 Receiver 通过 [ReviewStore.shared] 读取同一份内存状态 + 同一文件。
     * 首次访问时才加载；不触碰 Keystore，Robolectric UI 测试可安全创建。
     */
    val reviewStore: ReviewStore by lazy {
        ReviewStore.shared(ReviewReminderScheduler.reviewDirectory(appContext))
    }

    /** 通知点击/测试通知 + 提醒调度（AlarmManager；Receiver 独立读取 state 文件，不依赖 UI 存活）。 */
    val reviewNotifier: ReviewNotifier by lazy { AndroidReviewNotifier(appContext) }

    val reviewReminderScheduler: ReviewReminderScheduling by lazy {
        ReviewReminderScheduler(appContext, reviewStore)
    }

    /**
     * 模型客户端：Pro 托管地址使用 proStore 中的 Pro 凭证，且仅当 Base URL 与当前构建配置的
     * Supabase Pro 代理地址完全一致时才注入（避免把凭证发到用户自定义的其它地址）。
     */
    val chatService: ChatService = run {
        val proBaseUrl = ProTier.expectedBaseUrl(SupabaseConfig.fromBuildConfig().normalizedUrl)
        OpenAiClient(
            proTokenProvider = { baseUrl ->
                if (proBaseUrl != null && baseUrl.trim().trimEnd('/') == proBaseUrl) proStore.token() else null
            },
        )
    }

    /** 应用内语音：Android AudioRecord 录音（不落盘）+ DeepSeek 云端 ASR（不做本地模型）。 */
    val voiceRecorder: VoiceRecorder = AndroidVoiceRecorder()

    val asrService: AsrService = DeepSeekAsrClient(baseUrl = BuildConfig.DEEPSEEK_ASR_BASE_URL)

    /**
     * 账号/云同步依赖（懒加载：仅真正打开/使用账号功能时才创建，避免 Robolectric UI 测试触碰真实 Keystore）。
     * - token 与 Vault 派生密钥缓存分别用不同 alias 的 Android Keystore AES-GCM 包装；
     * - 元数据存私有 SharedPreferences；不参与系统备份（allowBackup=false）。
     */
    val accountDeps: AccountDeps by lazy {
        AccountDeps(
            config = SupabaseConfig.fromBuildConfig(),
            tokenStore = KeystoreTokenStore(
                context = appContext,
                cipher = AndroidKeystoreSecretCipher("qingxue_token_wrap_v1"),
            ),
            metaStore = PrefsSyncMetaStore(appContext),
            vaultStore = PrefsVaultStore(
                context = appContext,
                cipher = AndroidKeystoreSecretCipher("qingxue_vault_wrap_v1"),
            ),
        )
    }
}
