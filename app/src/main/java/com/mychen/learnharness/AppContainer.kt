package com.mychen.learnharness

import android.content.Context
import com.mychen.learnharness.account.AccountDeps
import com.mychen.learnharness.account.KeystoreTokenStore
import com.mychen.learnharness.account.PrefsSyncMetaStore
import com.mychen.learnharness.account.SupabaseConfig
import com.mychen.learnharness.data.store.LearnRepository
import com.mychen.learnharness.data.store.SettingsStorage
import com.mychen.learnharness.data.store.SharedPreferencesSettingsStorage
import com.mychen.learnharness.network.ChatService
import com.mychen.learnharness.network.OpenAiClient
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

    val chatService: ChatService = OpenAiClient()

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
