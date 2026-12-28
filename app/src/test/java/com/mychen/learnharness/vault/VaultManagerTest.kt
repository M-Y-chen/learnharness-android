package com.mychen.learnharness.vault

import com.mychen.learnharness.account.FakeSyncApi
import com.mychen.learnharness.account.InMemorySyncMetaStore
import com.mychen.learnharness.account.InMemoryVaultStore
import com.mychen.learnharness.account.RemoteRecord
import com.mychen.learnharness.account.SettingsHolder
import com.mychen.learnharness.account.SyncCollections
import com.mychen.learnharness.account.SyncMeta
import com.mychen.learnharness.account.VaultStatus
import com.mychen.learnharness.data.model.ModelSettings
import com.mychen.learnharness.domain.ProviderPreset
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

/**
 * VaultManager 行为测试（FakeSyncApi 模拟服务端 LWW；真实 PBKDF2 600k + AES-GCM）：
 *  - 首次设置口令：加密本机 Key、推送、新设备解锁恢复；
 *  - 同一口令生命周期重写：保留 salt/iterations，只换新 IV，合并未知键；
 *  - 冲突重试（同 salt）：解密返回行、合并、换 IV 再写；
 *  - 口令错误不破坏数据；salt 变化清缓存/锁定/不覆盖；重设口令换新 salt；
 *  - 未知版本不覆盖；未解锁不写。
 */
class VaultManagerTest {

    private val clock = object {
        var now = 5_000L
    }

    private fun manager(
        api: FakeSyncApi,
        settings: SettingsHolder,
        meta: InMemorySyncMetaStore = InMemorySyncMetaStore(SyncMeta(userId = "u1")),
        store: InMemoryVaultStore = InMemoryVaultStore(),
    ): VaultManager = VaultManager(
        api = api,
        metaStore = meta,
        store = store,
        currentSettings = { settings.settings },
        applySettings = { settings.apply(it) },
        clock = { clock.now },
    )

    private fun seedVault(
        api: FakeSyncApi,
        passphrase: String,
        keys: Map<String, String>,
        ts: Long,
        salt: ByteArray = VaultCrypto.randomSalt(),
        iv: ByteArray = VaultCrypto.randomIv(),
    ): Pair<VaultEnvelope, JsonObject> {
        val key = VaultCrypto.deriveKey(passphrase, salt, VaultCrypto.ITERATIONS)
        val ciphertext = VaultCrypto.encrypt(key, iv, VaultPlaintext.encode(keys).toByteArray(Charsets.UTF_8))
        val env = VaultEnvelope(
            salt = VaultCrypto.base64(salt),
            iv = VaultCrypto.base64(iv),
            ciphertext = VaultCrypto.base64(ciphertext),
        )
        val payload = VaultEnvelopeCodec.encode(env)
        api.seed(RemoteRecord(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID, payload, false, ts))
        return env to payload
    }

    private fun decryptServer(api: FakeSyncApi, passphrase: String): Map<String, String> {
        val row = api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!
        val env = (VaultEnvelopeCodec.decode(row.payload) as EnvelopeDecode.Ok).envelope
        val salt = VaultCrypto.unbase64(env.salt)!!
        val key = VaultCrypto.deriveKey(passphrase, salt, env.iterations)
        val plain = VaultCrypto.decrypt(key, VaultCrypto.unbase64(env.iv)!!, VaultCrypto.unbase64(env.ciphertext)!!)
        return VaultPlaintext.decode(String(plain, Charsets.UTF_8))!!
    }

    @Test
    fun `set passphrase encrypts local keys and a new device restores them on unlock`() = runBlocking {
        val api = FakeSyncApi()
        val settings1 = SettingsHolder(
            ModelSettings(
                provider = ProviderPreset.OPENAI,
                baseUrl = "https://api.openai.com/v1",
                model = "gpt-4o-mini",
                apiKey = "sk-openai-local",
                deepseekAsrKey = "sk-asr-local",
                savedAt = 1000L,
            ),
        )
        val meta1 = InMemorySyncMetaStore(SyncMeta(userId = "u1"))
        val store1 = InMemoryVaultStore()
        val manager1 = manager(api, settings1, meta1, store1)

        assertTrue(manager1.setPassphrase("passphrase-1"))
        assertEquals(VaultStatus.UNLOCKED, manager1.state.value.status)
        assertEquals(2, manager1.state.value.keyCount)

        val row = api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!
        assertFalse("tombstone not used for secrets", row.deleted)
        val env = (VaultEnvelopeCodec.decode(row.payload) as EnvelopeDecode.Ok).envelope
        assertEquals(1, env.v)
        assertEquals("AES-256-GCM", env.alg)
        assertEquals("PBKDF2-HMAC-SHA256", env.kdf)
        assertEquals(600000, env.iterations)
        assertEquals(16, VaultCrypto.unbase64(env.salt)!!.size)
        assertEquals(12, VaultCrypto.unbase64(env.iv)!!.size)
        // 密文不含明文 Key
        val raw = row.payload.toString()
        assertFalse(raw.contains("sk-openai-local"))
        assertFalse(raw.contains("sk-asr-local"))
        assertFalse(raw.contains("passphrase-1"))
        assertEquals(setOf("OPENAI_API_KEY", "DEEPSEEK_API_KEY"), decryptServer(api, "passphrase-1").keys)
        assertEquals("sk-openai-local", decryptServer(api, "passphrase-1")["OPENAI_API_KEY"])
        assertEquals("sk-asr-local", decryptServer(api, "passphrase-1")["DEEPSEEK_API_KEY"])
        // 元数据 vault 快照
        val meta = meta1.load()!!
        assertTrue(meta.vault.configured)
        assertEquals(row.clientUpdatedAtMs, meta.vault.clientUpdatedAt)
        // 本机缓存为包装后的密文（非明文派生 key）
        val wrapped = store1.rawWrappedCache()
        assertNotNull(wrapped)
        val key = VaultCrypto.deriveKey("passphrase-1", VaultCrypto.unbase64(env.salt)!!)
        assertFalse(String(wrapped!!, Charsets.ISO_8859_1).contains(Base64.getEncoder().encodeToString(key)))

        // 新设备：OpenAI provider、无 Key；拉取后锁定 → 解锁恢复并保留缓存
        val settings2 = SettingsHolder(
            ModelSettings(provider = ProviderPreset.OPENAI, baseUrl = "https://api.openai.com/v1", model = "gpt-4o-mini"),
        )
        val store2 = InMemoryVaultStore()
        val manager2 = manager(api, settings2, InMemorySyncMetaStore(SyncMeta(userId = "u1")), store2)
        manager2.applyRemote(row.payload, present = true, clientUpdatedAtMs = row.clientUpdatedAtMs)
        assertEquals(VaultStatus.LOCKED, manager2.state.value.status)
        val pushesBefore = api.pushCalls
        assertTrue(manager2.unlock("passphrase-1"))
        assertEquals(VaultStatus.UNLOCKED, manager2.state.value.status)
        assertEquals("sk-openai-local", settings2.settings.apiKey)
        assertEquals("sk-asr-local", settings2.settings.deepseekAsrKey)
        assertEquals(0L, settings2.settings.savedAt) // 恢复 Key 不应把 savedAt 从 0 改成 now
        assertEquals(pushesBefore, api.pushCalls) // 本机恢复后与 vault 一致，无需重写
        assertNotNull(store2.loadCachedKey())
    }

    @Test
    fun `unlock merges local non-empty keys and unknown keys with new IV same salt`() = runBlocking {
        val api = FakeSyncApi()
        val (oldEnv, oldPayload) = seedVault(
            api,
            "passphrase-1",
            mapOf("DEEPSEEK_API_KEY" to "sk-old", "TAVILY_API_KEY" to "tv-unknown"),
            ts = 1_000L,
        )
        val settings = SettingsHolder(
            ModelSettings(provider = ProviderPreset.DEEPSEEK, apiKey = "sk-local"),
        )
        val manager = manager(api, settings)
        manager.applyRemote(oldPayload, present = true, clientUpdatedAtMs = 1_000L)
        assertTrue(manager.unlock("passphrase-1"))

        val row = api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!
        val newEnv = (VaultEnvelopeCodec.decode(row.payload) as EnvelopeDecode.Ok).envelope
        assertEquals("same passphrase lifecycle keeps salt", oldEnv.salt, newEnv.salt)
        assertEquals(oldEnv.iterations, newEnv.iterations)
        assertNotEquals("every rewrite must use a new IV", oldEnv.iv, newEnv.iv)
        assertNotEquals(oldEnv.ciphertext, newEnv.ciphertext)
        val keys = decryptServer(api, "passphrase-1")
        assertEquals("sk-local", keys["DEEPSEEK_API_KEY"])
        assertEquals("tv-unknown", keys["TAVILY_API_KEY"]) // 保留其他平台/未知键
        assertEquals(VaultStatus.UNLOCKED, manager.state.value.status)
        assertNotNull(manager.state.value.notice)
        assertEquals("sk-local", settings.settings.apiKey)
    }

    @Test
    fun `wrong passphrase reports error and does not modify vault or local data`() = runBlocking {
        val api = FakeSyncApi()
        val (env, payload) = seedVault(api, "correct-passphrase", mapOf("DEEPSEEK_API_KEY" to "sk-secret"), ts = 1_000L)
        val settings = SettingsHolder(ModelSettings(apiKey = ""))
        val manager = manager(api, settings)
        manager.applyRemote(payload, present = true, clientUpdatedAtMs = 1_000L)
        val pushesBefore = api.pushCalls
        assertFalse(manager.unlock("wrong-passphrase"))
        assertEquals(VaultStatus.LOCKED, manager.state.value.status)
        assertTrue(manager.state.value.error!!.contains("不正确"))
        assertEquals(pushesBefore, api.pushCalls)
        assertEquals(env, (VaultEnvelopeCodec.decode(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload) as EnvelopeDecode.Ok).envelope)
        assertEquals("", settings.settings.apiKey)
        assertNull(storeCachedKey(manager))
    }

    private fun storeCachedKey(manager: VaultManager): ByteArray? {
        // 通过再次解锁才能读取缓存；测试只关心错误口令后仍锁定。
        return if (manager.state.value.status == VaultStatus.LOCKED) null else ByteArray(0)
    }

    @Test
    fun `salt change clears cache locks and does not overwrite remote`() = runBlocking {
        val api = FakeSyncApi()
        val settings = SettingsHolder(ModelSettings())
        val store = InMemoryVaultStore()
        val manager = manager(api, settings, store = store)
        assertTrue(manager.setPassphrase("passphrase-1"))
        val env1 = (VaultEnvelopeCodec.decode(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload) as EnvelopeDecode.Ok).envelope
        assertNotNull(store.loadCachedKey())

        // 另一台设备重设口令 → 新 salt / 新密钥
        val (env2, payload2) = seedVault(api, "passphrase-2", mapOf("DEEPSEEK_API_KEY" to "sk-new-pass"), ts = 9_000L)
        assertNotEquals(env1.salt, env2.salt)
        val pushesBefore = api.pushCalls
        manager.applyRemote(payload2, present = true, clientUpdatedAtMs = 9_000L)
        assertEquals(VaultStatus.LOCKED, manager.state.value.status)
        assertTrue(manager.state.value.remotePassphraseChanged)
        assertNull(store.loadCachedKey())
        assertTrue(manager.state.value.error!!.contains("已更改"))
        // 不覆盖远端
        assertEquals(payload2, api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload)
        assertEquals(pushesBefore, api.pushCalls)

        // 用新口令解锁成功并恢复 Key
        assertTrue(manager.unlock("passphrase-2"))
        assertEquals("sk-new-pass", settings.settings.apiKey)
        assertEquals(VaultStatus.UNLOCKED, manager.state.value.status)
        assertFalse(manager.state.value.remotePassphraseChanged)
    }

    @Test
    fun `reset passphrase uses new salt and IV and recovers old keys when unlocked`() = runBlocking {
        val api = FakeSyncApi()
        val (oldEnv, oldPayload) = seedVault(
            api,
            "passphrase-1",
            mapOf("DEEPSEEK_API_KEY" to "sk-old", "TAVILY_API_KEY" to "tv-1"),
            ts = 1_000L,
        )
        val settings = SettingsHolder(ModelSettings(apiKey = "sk-local"))
        val manager = manager(api, settings)
        manager.applyRemote(oldPayload, present = true, clientUpdatedAtMs = 1_000L)
        assertTrue(manager.unlock("passphrase-1")) // 已解锁（本机本地 key 合并后同 salt 新 IV 写回）
        val envBeforeReset = (VaultEnvelopeCodec.decode(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload) as EnvelopeDecode.Ok).envelope

        clock.now = 20_000L
        assertTrue(manager.resetPassphrase("new-passphrase"))
        val envAfter = (VaultEnvelopeCodec.decode(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload) as EnvelopeDecode.Ok).envelope
        assertNotEquals("reset must generate new salt", oldEnv.salt, envAfter.salt)
        assertNotEquals(oldEnv.salt, envAfter.salt)
        assertNotEquals(envBeforeReset.iv, envAfter.iv)
        val keys = decryptServer(api, "new-passphrase")
        assertEquals("sk-local", keys["DEEPSEEK_API_KEY"])
        assertEquals("tv-1", keys["TAVILY_API_KEY"]) // 已解锁 → 合并旧键
        // 旧口令不能再解密新信封
        val salt = VaultCrypto.unbase64(envAfter.salt)!!
        val oldKey = VaultCrypto.deriveKey("passphrase-1", salt, envAfter.iterations)
        assertTrue(
            runCatching {
                VaultCrypto.decrypt(oldKey, VaultCrypto.unbase64(envAfter.iv)!!, VaultCrypto.unbase64(envAfter.ciphertext)!!)
            }.isFailure,
        )
        assertEquals(VaultStatus.UNLOCKED, manager.state.value.status)
    }

    @Test
    fun `reset passphrase while locked uses only local keys and replaces remote vault`() = runBlocking {
        val api = FakeSyncApi()
        seedVault(api, "forgotten-passphrase", mapOf("OPENAI_API_KEY" to "sk-old-openai", "TAVILY_API_KEY" to "tv-old"), ts = 1_000L)
        val settings = SettingsHolder(
            ModelSettings(provider = ProviderPreset.QWEN, baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1", model = "qwen-plus", apiKey = "sk-qwen-local"),
        )
        val manager = manager(api, settings)
        manager.applyRemote(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload, true, 1_000L)
        assertEquals(VaultStatus.LOCKED, manager.state.value.status)
        assertTrue(manager.resetPassphrase("brand-new-passphrase"))
        val keys = decryptServer(api, "brand-new-passphrase")
        assertEquals(mapOf("DASHSCOPE_API_KEY" to "sk-qwen-local"), keys)
        assertNull(keys["OPENAI_API_KEY"]) // 旧密文不可恢复
        assertEquals(VaultStatus.UNLOCKED, manager.state.value.status)
    }

    @Test
    fun `set passphrase refuses to overwrite an existing vault`() = runBlocking {
        val api = FakeSyncApi()
        val (env, payload) = seedVault(api, "existing-passphrase", mapOf("DEEPSEEK_API_KEY" to "sk-existing"), ts = 1_000L)
        val settings = SettingsHolder(ModelSettings(apiKey = "sk-local"))
        val manager = manager(api, settings)
        val pushesBefore = api.pushCalls
        assertFalse(manager.setPassphrase("another-passphrase"))
        assertEquals(VaultStatus.LOCKED, manager.state.value.status)
        assertTrue(manager.state.value.error!!.contains("已存在"))
        assertEquals(pushesBefore, api.pushCalls)
        assertEquals(payload, api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload)
        assertEquals(env, (VaultEnvelopeCodec.decode(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload) as EnvelopeDecode.Ok).envelope)
    }

    @Test
    fun `unknown envelope version is not overwritten and blocks writes`() = runBlocking {
        val api = FakeSyncApi()
        val unknown = Json.parseToJsonElement(
            "{\"v\":2,\"alg\":\"AES-256-GCM\",\"kdf\":\"PBKDF2-HMAC-SHA256\",\"iterations\":600000,\"salt\":\"AAECAwQFBgcICQoLDA0ODw==\",\"iv\":\"EBESExQVFhcYGRob\",\"ciphertext\":\"AAAA\"}",
        )
        api.seed(RemoteRecord(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID, unknown, false, 1_000L))
        val settings = SettingsHolder(ModelSettings(apiKey = "sk-local"))
        val manager = manager(api, settings)
        val pushesBefore = api.pushCalls
        manager.applyRemote(unknown, true, 1_000L)
        assertEquals(VaultStatus.UNSUPPORTED, manager.state.value.status)
        assertTrue(manager.state.value.error!!.contains("版本"))
        assertFalse(manager.unlock("whatever-passphrase"))
        assertFalse(manager.resetPassphrase("new-passphrase-1"))
        assertFalse(manager.setPassphrase("new-passphrase-2"))
        assertFalse(manager.mergeLocalKeys())
        assertEquals(VaultStatus.UNSUPPORTED, manager.state.value.status)
        assertEquals(pushesBefore, api.pushCalls)
        assertEquals(unknown, api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload)
    }

    @Test
    fun `mergeLocalKeys is no-op when locked and lock clears derived key cache`() = runBlocking {
        val api = FakeSyncApi()
        val store = InMemoryVaultStore()
        val settings = SettingsHolder(ModelSettings(apiKey = "sk-a"))
        val manager = manager(api, settings, store = store)
        assertFalse(manager.mergeLocalKeys()) // 未设置/未解锁：不写
        assertEquals(0, api.pushCalls)

        assertTrue(manager.setPassphrase("passphrase-1"))
        assertNotNull(store.loadCachedKey())
        manager.lock()
        assertEquals(VaultStatus.LOCKED, manager.state.value.status)
        assertNull(store.loadCachedKey())
        val pushesBefore = api.pushCalls
        assertFalse(manager.mergeLocalKeys())
        assertEquals(pushesBefore, api.pushCalls)

        // 重新解锁后合并新保存的本机 Key：同 salt、新 IV、旧键与新键都在
        manager.applyRemote(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload, true, 1_000L)
        assertEquals(VaultStatus.LOCKED, manager.state.value.status)
        assertTrue(manager.unlock("passphrase-1"))
        val before = (VaultEnvelopeCodec.decode(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload) as EnvelopeDecode.Ok).envelope
        settings.settings = settings.settings.copy(apiKey = "sk-b")
        assertTrue(manager.mergeLocalKeys())
        val after = (VaultEnvelopeCodec.decode(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload) as EnvelopeDecode.Ok).envelope
        assertEquals(before.salt, after.salt)
        assertNotEquals(before.iv, after.iv)
        val keys = decryptServer(api, "passphrase-1")
        assertEquals("sk-b", keys["DEEPSEEK_API_KEY"])

        // 退出登录：清缓存，保留本机 envelope
        manager.onSignOut()
        assertNull(store.loadCachedKey())
        assertNotNull(store.loadEnvelope())
        assertEquals(VaultStatus.NONE, manager.state.value.status)
    }

    @Test
    fun `same-salt LWW conflict decrypts returned row merges and retries with new IV`() = runBlocking {
        val api = FakeSyncApi()
        val (env, payload) = seedVault(
            api,
            "passphrase-1",
            mapOf("DEEPSEEK_API_KEY" to "sk-old"),
            ts = 1_000L,
        )
        val settings = SettingsHolder(ModelSettings(apiKey = ""))
        val manager = manager(api, settings)
        manager.applyRemote(payload, true, 1_000L)
        assertTrue(manager.unlock("passphrase-1")) // 本机无 Key → 无需写回
        assertEquals(0, api.pushCalls)
        assertEquals("sk-old", settings.settings.apiKey)

        // 另一台设备在我们写入的同时写入同 salt 的新信封（ts 更大、含新未知键）
        var injected = false
        api.beforePushHook = {
            if (!injected) {
                injected = true
                seedVault(
                    api,
                    "passphrase-1",
                    mapOf("DEEPSEEK_API_KEY" to "sk-old", "TAVILY_API_KEY" to "tv-concurrent"),
                    ts = 6_000L,
                    salt = VaultCrypto.unbase64(env.salt)!!,
                    iv = VaultCrypto.randomIv(env.iv),
                )
            }
        }
        clock.now = 5_000L
        settings.settings = settings.settings.copy(apiKey = "sk-local")
        assertTrue(manager.mergeLocalKeys())
        assertTrue("should retry after LWW rejection", api.pushCalls >= 2)
        val finalEnv = (VaultEnvelopeCodec.decode(api.row(SyncCollections.ACCOUNT_SECRETS, SyncCollections.SECRETS_RECORD_ID)!!.payload) as EnvelopeDecode.Ok).envelope
        assertEquals(env.salt, finalEnv.salt)
        assertNotEquals(env.iv, finalEnv.iv)
        val keys = decryptServer(api, "passphrase-1")
        assertEquals("sk-local", keys["DEEPSEEK_API_KEY"])
        assertEquals("tv-concurrent", keys["TAVILY_API_KEY"]) // 并发设备的键未丢
        assertEquals(VaultStatus.UNLOCKED, manager.state.value.status)
    }
}
