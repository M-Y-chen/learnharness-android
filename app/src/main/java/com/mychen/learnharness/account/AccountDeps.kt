package com.mychen.learnharness.account

import com.mychen.learnharness.vault.VaultStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient

/**
 * 账号/同步依赖集合（由 AppContainer 懒加载构建；测试注入内存实现 + MockWebServer 客户端）。
 * 不包含回调/ViewModel 相关逻辑，避免循环依赖；AccountManager 由 MainViewModel 组装。
 */
data class AccountDeps(
    val config: SupabaseConfig,
    val tokenStore: TokenStore,
    val metaStore: SyncMetaStore,
    val vaultStore: VaultStore,
    val httpClient: OkHttpClient = SupabaseHttp.defaultHttpClient(),
    val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
)
