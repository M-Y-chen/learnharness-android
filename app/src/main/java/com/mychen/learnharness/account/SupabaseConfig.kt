package com.mychen.learnharness.account

import com.mychen.learnharness.BuildConfig

/**
 * 账号/云同步的后端配置（用户/发布者自建的 Supabase 项目）。
 *
 * 只包含 Project URL 与 anon/publishable key（二者都可公开，数据安全依赖 RLS）；绝不包含 service_role 或数据库密码。
 * 构建时从环境变量或 local.properties 读入 BuildConfig；缺省为空时账号功能显示「未配置」，本地功能不受影响。
 */
data class SupabaseConfig(
    val url: String = "",
    val anonKey: String = "",
) {
    val normalizedUrl: String get() = url.trim().trimEnd('/')

    val isConfigured: Boolean get() = normalizedUrl.isNotEmpty() && anonKey.isNotBlank()

    companion object {
        fun fromBuildConfig(): SupabaseConfig = SupabaseConfig(
            url = BuildConfig.SUPABASE_URL,
            anonKey = BuildConfig.SUPABASE_ANON_KEY,
        )
    }
}
