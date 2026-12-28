package com.mychen.learnharness.ui.screens

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.mychen.learnharness.account.AccountUiState
import com.mychen.learnharness.account.AuthSession
import com.mychen.learnharness.account.AuthUser
import com.mychen.learnharness.account.CloudConversation
import com.mychen.learnharness.account.CloudMessage
import com.mychen.learnharness.account.CloudNotePoint
import com.mychen.learnharness.account.LocalDataSummary
import com.mychen.learnharness.account.PendingConfirmation
import com.mychen.learnharness.account.PendingKind
import com.mychen.learnharness.account.SyncPhase
import com.mychen.learnharness.account.SyncSummary
import com.mychen.learnharness.account.SyncUiState
import com.mychen.learnharness.account.UserProfile
import com.mychen.learnharness.account.VaultStatus
import com.mychen.learnharness.account.VaultUiState
import com.mychen.learnharness.ui.theme.LearnHarnessTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w411dp-h891dp")
class AccountScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val signIns = mutableListOf<Pair<String, String>>()
    private val signUps = mutableListOf<Triple<String, String, String>>()
    private var confirmPendingCalls = 0
    private var cancelPendingCalls = 0
    private var logoutCalls = 0
    private var syncCalls = 0
    private val names = mutableListOf<String>()
    private val setPassCalls = mutableListOf<String>()
    private val unlockCalls = mutableListOf<String>()
    private var lockCalls = 0
    private val resetCalls = mutableListOf<String>()
    private var dismissCalls = 0

    private fun setContent(
        account: AccountUiState,
        sync: SyncUiState = SyncUiState(),
        vault: VaultUiState = VaultUiState(),
        cloud: List<CloudConversation> = emptyList(),
    ) {
        composeRule.setContent {
            LearnHarnessTheme(darkTheme = false) {
                AccountScreen(
                    account = account,
                    sync = sync,
                    vault = vault,
                    cloudConversations = cloud,
                    onBack = {},
                    onSignIn = { email, password -> signIns += email to password },
                    onSignUp = { email, password, name -> signUps += Triple(email, password, name) },
                    onConfirmPending = { confirmPendingCalls++ },
                    onCancelPending = { cancelPendingCalls++ },
                    onLogout = { logoutCalls++ },
                    onSyncNow = { syncCalls++ },
                    onUpdateDisplayName = { names += it },
                    onSetPassphrase = { setPassCalls += it },
                    onUnlockVault = { unlockCalls += it },
                    onLockVault = { lockCalls++ },
                    onResetPassphrase = { resetCalls += it },
                    onDismissMessages = { dismissCalls++ },
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun authSession(email: String = "a@example.com", name: String = "Alice") = AuthSession(
        accessToken = "access",
        refreshToken = "refresh",
        expiresAtMs = 1_800_000_000_000L,
        user = AuthUser("u1", email, name),
    )

    private fun profile(name: String = "Alice", email: String = "a@example.com") = UserProfile("u1", email, name)

    private fun signedIn(name: String = "小明", email: String = "a@example.com"): AccountUiState = AccountUiState(
        configured = true,
        signedIn = true,
        user = AuthUser("u1", email, name),
        profile = profile(name, email),
    )

    private val desktopConversation = CloudConversation(
        id = "desktop:c1",
        sourcePlatform = "desktop",
        sourceSessionId = "c1",
        title = "桌面会话",
        mode = "learn",
        createdAtMs = 1_700_000_000_000L,
        updatedAtMs = 1_700_000_600_000L,
        messages = listOf(
            CloudMessage("m1", "user", 1_700_000_000_000L, "我的问题"),
            CloudMessage("m2", "assistant", 1_700_000_300_000L, "**桌面回答**"),
        ),
        notePoints = listOf(CloudNotePoint("桌面要点", "要点内容")),
    )

    // -----------------------------------------------------------------------

    @Test
    fun `unconfigured account service shows notice and privacy card without login form`() {
        setContent(AccountUiState(configured = false))

        composeRule.onNodeWithTag("account_unconfigured").assertExists()
        composeRule.onNodeWithText("账号服务未配置", substring = true).assertExists()
        composeRule.onNodeWithText("本地学习、语音与设置不受影响", substring = true).assertExists()
        composeRule.onNodeWithTag("account_email").assertDoesNotExist()
        composeRule.onNodeWithTag("account_submit").assertDoesNotExist()
        composeRule.onNodeWithText("账号、数据与隐私").performScrollTo().assertExists()
        composeRule.onNodeWithText("云端不保存", substring = true).assertExists()
        composeRule.onNodeWithText("切换账号必须先确认", substring = true).assertExists()
        composeRule.onNodeWithText("不会删除云端数据", substring = true).assertExists()
    }

    @Test
    fun `login form validates email and password then calls signIn`() {
        setContent(AccountUiState(configured = true))

        composeRule.onNodeWithTag("account_submit").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("请输入正确的邮箱地址").assertExists()

        composeRule.onNodeWithTag("account_email").performTextInput("a@example.com")
        composeRule.onNodeWithTag("account_submit").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("请输入密码").assertExists()
        assertTrue(signIns.isEmpty())

        composeRule.onNodeWithTag("account_password").performTextInput("secret1")
        composeRule.onNodeWithTag("account_submit").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("a@example.com" to "secret1"), signIns)
        // 密码默认掩码
        composeRule.onNodeWithTag("account_toggle_password").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("隐藏").assertExists()
    }

    @Test
    fun `register form validates password nickname and calls signUp`() {
        setContent(AccountUiState(configured = true))

        composeRule.onNodeWithTag("account_tab_register").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_display_name").assertExists()
        composeRule.onNodeWithText("至少 6 位；由 Supabase Auth 处理，不保存在本机", substring = true).assertExists()

        composeRule.onNodeWithTag("account_email").performTextInput("b@example.com")
        composeRule.onNodeWithTag("account_password").performTextInput("123")
        composeRule.onNodeWithTag("account_display_name").performTextInput("小明")
        composeRule.onNodeWithTag("account_submit").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("密码至少 6 位").assertExists()
        assertTrue(signUps.isEmpty())

        composeRule.onNodeWithTag("account_password").performTextReplacement("secret1")
        composeRule.onNodeWithTag("account_display_name").performTextClearance()
        composeRule.onNodeWithTag("account_submit").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("请输入昵称（1–30 个字符）").assertExists()

        composeRule.onNodeWithTag("account_display_name").performTextInput("小明")
        composeRule.onNodeWithTag("account_submit").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(Triple("b@example.com", "secret1", "小明")), signUps)
    }

    @Test
    fun `forgot password dialog explains admin reset and closes`() {
        setContent(AccountUiState(configured = true))

        composeRule.onNodeWithTag("account_forgot").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_forgot_close").assertExists()
        composeRule.onNodeWithText("Authentication", substring = true).assertExists()
        composeRule.onNodeWithText("本地学习数据不受影响", substring = true).assertExists()
        composeRule.onNodeWithTag("account_forgot_close").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Authentication", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("account_forgot_close").assertDoesNotExist()
    }

    @Test
    fun `server error and expired session are shown on signed out screen`() {
        setContent(
            AccountUiState(
                configured = true,
                sessionExpired = true,
                error = "邮箱或密码不正确",
            ),
        )

        composeRule.onNodeWithTag("account_expired").assertExists()
        composeRule.onNodeWithText("登录已过期，请重新登录；本机数据与待同步内容均已保留。", substring = true).assertExists()
        composeRule.onNodeWithTag("account_error").assertExists()
        composeRule.onNodeWithText("邮箱或密码不正确").assertExists()
    }

    @Test
    fun `merge local data confirmation shows summary and privacy notes and calls callbacks`() {
        setContent(
            AccountUiState(
                configured = true,
                pending = PendingConfirmation(
                    kind = PendingKind.MERGE_LOCAL,
                    session = authSession(),
                    profile = profile(),
                    summary = LocalDataSummary(sessions = 2, notes = 3, settingsSaved = true),
                ),
            ),
        )

        composeRule.onNodeWithText("合并本机数据并登录？").assertExists()
        composeRule.onNodeWithText("2 个会话、3 条知识要点、已保存的模型设置", substring = true).assertExists()
        composeRule.onNodeWithText("API Key 不会以明文上传", substring = true).assertExists()
        composeRule.onNodeWithText("取消将放弃本次登录", substring = true).assertExists()
        composeRule.onNodeWithTag("account_pending_confirm").performClick()
        composeRule.waitForIdle()
        assertEquals(1, confirmPendingCalls)
        composeRule.onNodeWithTag("account_pending_cancel").performClick()
        composeRule.waitForIdle()
        assertEquals(1, cancelPendingCalls)
    }

    @Test
    fun `switch account confirmation warns about clearing local data`() {
        setContent(
            AccountUiState(
                configured = true,
                pending = PendingConfirmation(
                    kind = PendingKind.SWITCH_ACCOUNT,
                    session = authSession(email = "b@example.com", name = "Bob"),
                    profile = profile("Bob", "b@example.com"),
                    summary = LocalDataSummary(sessions = 1, notes = 0, settingsSaved = false),
                ),
            ),
        )

        composeRule.onNodeWithText("切换账号？").assertExists()
        composeRule.onNodeWithText("清除本机旧账号的全部会话、知识要点、设置、API Key 与本地保险库缓存", substring = true).assertExists()
        composeRule.onNodeWithText("云端旧账号数据不受影响", substring = true).assertExists()
        composeRule.onNodeWithText("取消将放弃本次登录，保留本机旧账号数据与绑定", substring = true).assertExists()
        composeRule.onNodeWithTag("account_pending_confirm").performClick()
        composeRule.waitForIdle()
        assertEquals(1, confirmPendingCalls)
        composeRule.onNodeWithTag("account_pending_cancel").performClick()
        composeRule.waitForIdle()
        assertEquals(1, cancelPendingCalls)
    }

    @Test
    fun `signed in shows profile sync status summary and cloud conversations read only`() {
        setContent(
            account = signedIn(),
            sync = SyncUiState(
                phase = SyncPhase.SUCCESS,
                lastSyncedAt = 1_700_000_700_000L,
                summary = SyncSummary(pushed = 2, pulled = 1, deleted = 0, cloudConversations = 1),
            ),
            cloud = listOf(desktopConversation),
        )

        composeRule.onNodeWithTag("account_display_name_text").assertTextEquals("小明")
        composeRule.onNodeWithText("a@example.com").assertExists()
        composeRule.onNodeWithTag("sync_phase").assertTextEquals("已同步")
        composeRule.onNodeWithTag("sync_summary").assertExists()
        composeRule.onNodeWithText("本次：上传 2 条 · 采用远端 1 条 · 删除 0 条 · 云端会话 1 条").assertExists()
        composeRule.onNodeWithTag("sync_last_time").assertExists()

        composeRule.onNodeWithTag("account_sync_now").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, syncCalls)

        composeRule.onNodeWithTag("account_cloud_entry").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cloud_info").assertExists()
        composeRule.onNodeWithText("桌面会话").assertExists()
        composeRule.onNodeWithText("来自电脑 · 2 条消息 · 1 条要点").assertExists()
        composeRule.onNodeWithText("电脑").assertExists()
        composeRule.onNodeWithText("学习").assertExists()

        composeRule.onNodeWithTag("cloud_item_desktop:c1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cloud_detail").assertExists()
        composeRule.onNodeWithText("桌面会话").assertExists()
        composeRule.onNodeWithText("本课要点").performScrollTo().assertExists()
        composeRule.onNodeWithText("桌面要点").performScrollTo().assertExists()
        composeRule.onNodeWithText("只读：这是来自电脑的云端会话", substring = true).assertExists()
        // 只读：没有输入框/发送按钮
        composeRule.onNodeWithTag("chat_input").assertDoesNotExist()
        composeRule.onNodeWithText("发送").assertDoesNotExist()

        composeRule.onNodeWithTag("cloud_detail_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cloud_item_desktop:c1").assertExists()
        composeRule.onNodeWithTag("cloud_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_sync_now").performScrollTo().assertExists()
    }

    @Test
    fun `cloud conversation list empty state and back navigation`() {
        setContent(account = signedIn(), cloud = emptyList())

        composeRule.onNodeWithTag("account_cloud_entry").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("还没有云端会话").assertExists()
        composeRule.onNodeWithText("云端会话只读，不会改动本机会话", substring = true).assertExists()
        composeRule.onNodeWithTag("cloud_refresh").performClick()
        composeRule.waitForIdle()
        assertEquals(1, syncCalls)
        composeRule.onNodeWithTag("cloud_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_cloud_entry").assertExists()
    }

    @Test
    fun `vault none validates matching passphrases and calls set`() {
        setContent(signedIn())

        composeRule.onNodeWithTag("vault_set").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithTag("vault_new_passphrase").performScrollTo().performTextInput("short")
        composeRule.onNodeWithTag("vault_confirm_passphrase").performScrollTo().performTextInput("short")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vault_set").performScrollTo().assertIsNotEnabled()

        composeRule.onNodeWithTag("vault_new_passphrase").performScrollTo().performTextReplacement("passphrase-1")
        composeRule.onNodeWithTag("vault_confirm_passphrase").performScrollTo().performTextReplacement("passphrase-2")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vault_mismatch").assertExists()
        composeRule.onNodeWithTag("vault_set").performScrollTo().assertIsNotEnabled()
        assertEquals(emptyList<String>(), setPassCalls)

        composeRule.onNodeWithTag("vault_confirm_passphrase").performScrollTo().performTextReplacement("passphrase-1")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vault_mismatch").assertDoesNotExist()
        composeRule.onNodeWithTag("vault_set").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("passphrase-1"), setPassCalls)
    }

    @Test
    fun `vault locked shows changed hint unlocks and supports forgot passphrase reset`() {
        setContent(
            signedIn(),
            vault = VaultUiState(
                status = VaultStatus.LOCKED,
                remotePassphraseChanged = true,
                error = "云端同步口令已更改，请输入新口令解锁。",
            ),
        )

        composeRule.onNodeWithTag("vault_error").performScrollTo().assertExists()
        composeRule.onNodeWithTag("vault_locked_hint").performScrollTo().assertExists()
        composeRule.onNodeWithText("云端同步口令已更改（与本机缓存不一致）", substring = true).assertExists()
        composeRule.onNodeWithTag("vault_unlock").performScrollTo().assertIsNotEnabled()

        composeRule.onNodeWithTag("vault_passphrase").performScrollTo().performTextInput("passphrase-1")
        composeRule.onNodeWithTag("vault_unlock").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("passphrase-1"), unlockCalls)

        composeRule.onNodeWithTag("vault_open_reset").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vault_reset_title").performScrollTo().assertTextEquals("重设同步口令")
        composeRule.onNodeWithText("忘记口令只能重设：旧密文不可恢复", substring = true).assertExists()
        composeRule.onNodeWithTag("vault_reset_confirm_button").assertIsNotEnabled()
        composeRule.onNodeWithTag("vault_reset_new").performScrollTo().performTextInput("new-passphrase")
        composeRule.onNodeWithTag("vault_reset_confirm").performScrollTo().performTextInput("new-passphrase")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vault_reset_confirm_button").performScrollTo().assertIsEnabled().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("new-passphrase"), resetCalls)
        composeRule.onNodeWithTag("vault_reset_title").assertDoesNotExist()
    }

    @Test
    fun `vault unlocked shows key count supports lock and change passphrase`() {
        setContent(
            signedIn(),
            vault = VaultUiState(
                status = VaultStatus.UNLOCKED,
                keyCount = 2,
                notice = "已解锁，并已合并本机 API Key。",
            ),
        )

        composeRule.onNodeWithTag("vault_unlocked_hint").performScrollTo().assertExists()
        composeRule.onNodeWithText("已解锁：云端保险库中有 2 个 API Key", substring = true).assertExists()
        composeRule.onNodeWithTag("vault_notice").assertExists()

        composeRule.onNodeWithTag("vault_lock").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(1, lockCalls)

        composeRule.onNodeWithTag("vault_open_reset").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vault_reset_title").performScrollTo().assertTextEquals("修改同步口令")
        composeRule.onNodeWithText("将生成新的 salt 与新 IV", substring = true).assertExists()
        composeRule.onNodeWithTag("vault_reset_new").performScrollTo().performTextInput("new-passphrase")
        composeRule.onNodeWithTag("vault_reset_confirm").performScrollTo().performTextInput("new-passphrase")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vault_reset_confirm_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("new-passphrase"), resetCalls)
    }

    @Test
    fun `vault unsupported shows upgrade notice without actions`() {
        setContent(
            signedIn(),
            vault = VaultUiState(status = VaultStatus.UNSUPPORTED, error = "云端同步口令版本不受支持，请升级应用后再试。"),
        )
        composeRule.onNodeWithTag("vault_unsupported").performScrollTo().assertExists()
        composeRule.onNodeWithText("不会覆盖云端内容", substring = true).assertExists()
        composeRule.onNodeWithTag("vault_set").assertDoesNotExist()
        composeRule.onNodeWithTag("vault_unlock").assertDoesNotExist()
        composeRule.onNodeWithTag("vault_lock").assertDoesNotExist()
    }

    @Test
    fun `edit nickname validates and calls callback and logout requires confirmation`() {
        setContent(signedIn())

        composeRule.onNodeWithTag("account_edit_name").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("account_name_input").performScrollTo().assertExists()
        composeRule.onNodeWithTag("account_name_input").performScrollTo().performTextReplacement("")
        composeRule.onNodeWithTag("account_name_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("昵称需为 1–30 个字符").assertExists()
        assertTrue(names.isEmpty())

        composeRule.onNodeWithTag("account_name_input").performScrollTo().performTextReplacement("新名字")
        composeRule.onNodeWithTag("account_name_save").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("新名字"), names)
        composeRule.onNodeWithTag("account_name_input").assertDoesNotExist()

        composeRule.onNodeWithTag("account_logout").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("退出登录？").assertExists()
        composeRule.onNodeWithText("本机的会话、知识要点、设置与 API Key 会保留", substring = true).assertExists()
        composeRule.onNodeWithTag("account_logout_confirm").performClick()
        composeRule.waitForIdle()
        assertEquals(1, logoutCalls)
    }

    @Test
    fun `sync failure and warning states are shown honestly`() {
        setContent(
            account = signedIn(),
            sync = SyncUiState(
                phase = SyncPhase.FAILED,
                lastSyncedAt = 1_700_000_700_000L,
                error = "网络不可用，请检查网络后重试。",
                summary = SyncSummary(
                    pushed = 0,
                    pulled = 0,
                    deleted = 0,
                    recordErrors = listOf("云端会话记录无法应用（canonical 版本过高（schemaVersion>1），需要升级应用），已跳过，下轮会重试。"),
                ),
            ),
        )
        composeRule.onNodeWithTag("sync_phase").assertTextEquals("同步失败")
        composeRule.onNodeWithTag("sync_error").assertExists()
        composeRule.onNodeWithText("网络不可用，请检查网络后重试。").assertExists()
        composeRule.onNodeWithTag("sync_warnings").assertExists()
        composeRule.onNodeWithText("schemaVersion>1", substring = true).assertExists()
        // 失败不清空上次成功时间
        composeRule.onNodeWithTag("sync_last_time").assertExists()
    }

    @Test
    fun `dismiss messages is called when editing login inputs`() {
        setContent(AccountUiState(configured = true, error = "邮箱或密码不正确"))
        composeRule.onNodeWithTag("account_email").performTextInput("x@example.com")
        composeRule.waitForIdle()
        assertTrue(dismissCalls >= 1)
    }
}
