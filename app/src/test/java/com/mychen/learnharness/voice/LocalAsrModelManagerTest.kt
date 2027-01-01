package com.mychen.learnharness.voice

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * 本地语音模型管理器测试：下载进度、SHA-256 校验、镜像回退、失败重试、取消清理、安装检测与删除。
 * 使用小文件 + 自定义模型清单（真实清单/大小由 LocalAsrRoutingTest 覆盖），MockWebServer 模拟下载源。
 */
class LocalAsrModelManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var server: MockWebServer
    private lateinit var scope: CoroutineScope
    private lateinit var dir: File

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        dir = File(tempFolder.root, "asr/sensevoice")
    }

    @After
    fun tearDown() {
        scope.cancel()
        runCatching { server.shutdown() }
    }

    // -----------------------------------------------------------------------
    // helpers
    // -----------------------------------------------------------------------

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun spec(
        modelContent: ByteArray,
        tokensContent: ByteArray,
        modelUrls: List<String>? = null,
        tokensUrls: List<String>? = null,
        modelSha: String? = null,
        tokensSha: String? = null,
    ): List<LocalModelFile> = listOf(
        LocalModelFile(
            name = LocalAsrModelSpec.MODEL_FILE,
            expectedBytes = modelContent.size.toLong(),
            sha256 = modelSha ?: sha256(modelContent),
            urls = modelUrls ?: listOf(server.url("/${LocalAsrModelSpec.MODEL_FILE}").toString()),
        ),
        LocalModelFile(
            name = LocalAsrModelSpec.TOKENS_FILE,
            expectedBytes = tokensContent.size.toLong(),
            sha256 = tokensSha ?: sha256(tokensContent),
            urls = tokensUrls ?: listOf(server.url("/${LocalAsrModelSpec.TOKENS_FILE}").toString()),
        ),
    )

    private fun manager(
        files: List<LocalModelFile>,
        onModelRemoved: () -> Unit = {},
    ): DefaultLocalAsrModelManager = DefaultLocalAsrModelManager(
        directory = dir,
        scope = scope,
        ioDispatcher = Dispatchers.IO,
        files = files,
        httpClient = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build(),
        onModelRemoved = onModelRemoved,
    )

    private fun enqueueBytes(bytes: ByteArray, code: Int = 200) {
        server.enqueue(MockResponse().setResponseCode(code).setBody(Buffer().write(bytes)))
    }

    private fun enqueueCode(code: Int) {
        server.enqueue(MockResponse().setResponseCode(code))
    }

    private suspend fun awaitReady(m: LocalAsrModelManager): LocalAsrState.Ready =
        withTimeout(15_000) { m.state.first { it is LocalAsrState.Ready } } as LocalAsrState.Ready

    private suspend fun awaitFailed(m: LocalAsrModelManager): LocalAsrState.Failed =
        withTimeout(15_000) { m.state.first { it is LocalAsrState.Failed } } as LocalAsrState.Failed

    private suspend fun awaitProgress(m: LocalAsrModelManager): LocalAsrState.Downloading =
        withTimeout(15_000) {
            m.state.first { it is LocalAsrState.Downloading && it.downloadedBytes > 0L }
        } as LocalAsrState.Downloading

    private suspend fun waitUntil(timeoutMs: Long = 8_000, condition: () -> Boolean) {
        withTimeout(timeoutMs) {
            while (!condition()) delay(20)
        }
    }

    private fun assertNotInstalledOnDisk(files: List<LocalModelFile>) {
        files.forEach { assertFalse("不应残留模型文件 ${it.name}", File(dir, it.name).exists()) }
        val tempRoot = LocalAsrModelFiles.tempRoot(dir)
        assertTrue("不应残留下载临时文件", tempRoot.listFiles().isNullOrEmpty())
    }

    // -----------------------------------------------------------------------
    // 成功 / 进度 / 重启检测
    // -----------------------------------------------------------------------

    @Test
    fun `download streams reports progress verifies and installs atomically`() = runBlocking {
        val model = ByteArray(300_000) { (it % 251).toByte() }
        val tokens = "tokens-content-v1".toByteArray()
        val files = spec(model, tokens)
        val removed = AtomicInteger()
        val m = manager(files, onModelRemoved = { removed.incrementAndGet() })

        // 构造时不联网、不下载；只检测本地文件
        assertEquals(LocalAsrState.NotInstalled, m.state.value)
        assertEquals("不得自动下载", 0, server.requestCount)

        // model 限速返回，确保能观察到中间进度状态；tokens 正常返回。
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(Buffer().write(model))
                .throttleBody(16L * 1024, 20, TimeUnit.MILLISECONDS),
        )
        enqueueBytes(tokens)
        // 下载进度至少出现一次“已下载 > 0”的中间/完成状态。
        val progress = async(start = CoroutineStart.UNDISPATCHED) { awaitProgress(m) }
        m.download()
        val firstProgress = progress.await()
        assertTrue(firstProgress.downloadedBytes > 0L)
        assertEquals(model.size + tokens.size.toLong(), firstProgress.totalBytes)
        assertTrue(firstProgress.progress in 0f..1f)

        awaitReady(m)
        assertEquals(LocalAsrState.Ready, m.state.value)
        assertArrayEquals(model, File(dir, LocalAsrModelSpec.MODEL_FILE).readBytes())
        assertArrayEquals(tokens, File(dir, LocalAsrModelSpec.TOKENS_FILE).readBytes())
        assertEquals(2, server.requestCount)
        val paths = listOf(server.takeRequest().path, server.takeRequest().path)
        assertEquals(listOf("/model.int8.onnx", "/tokens.txt"), paths)
        // 安装完成前释放旧引擎、清理临时目录
        assertTrue("安装完成应回调释放引擎", removed.get() >= 1)
        waitUntil { LocalAsrModelFiles.tempRoot(dir).listFiles().isNullOrEmpty() }

        // App 重启：新实例仅凭文件存在且大小精确匹配恢复 Ready；不会重新下载。
        val restarted = manager(files)
        assertEquals(LocalAsrState.Ready, restarted.state.value)
        assertEquals("重启检测不应发起网络请求", 2, server.requestCount)
    }

    @Test
    fun `startup with incomplete or wrong sized files is not installed`() {
        val files = spec("model".toByteArray(), "tokens".toByteArray())
        dir.mkdirs()
        File(dir, LocalAsrModelSpec.MODEL_FILE).writeBytes("model".toByteArray())
        File(dir, LocalAsrModelSpec.TOKENS_FILE).writeBytes("tok".toByteArray()) // 大小不符
        val m = manager(files)
        assertEquals(LocalAsrState.NotInstalled, m.state.value)
    }

    // -----------------------------------------------------------------------
    // 失败 / 回退 / 重试
    // -----------------------------------------------------------------------

    @Test
    fun `checksum mismatch fails with chinese error and retry re-downloads`() = runBlocking {
        val goodModel = ByteArray(1024) { it.toByte() }
        val tokens = "tokens".toByteArray()
        val corrupted = goodModel.copyOf().also { it[10] = (it[10] + 1).toByte() }
        val files = spec(goodModel, tokens)
        val m = manager(files)

        // 第一次下载：内容大小正确但 SHA-256 不一致。
        enqueueBytes(corrupted)
        enqueueBytes(tokens)
        m.download()
        val failed = awaitFailed(m)
        assertTrue("应给出中文校验失败提示：${failed.message}", failed.message.contains("文件校验失败"))
        assertTrue(failed.message.contains("SHA-256"))
        assertNotInstalledOnDisk(files)
        waitUntil { LocalAsrModelFiles.tempRoot(dir).listFiles().isNullOrEmpty() }

        // 重试：用户再次触发后才重新下载，成功后进入 Ready。
        enqueueBytes(goodModel)
        enqueueBytes(tokens)
        m.download()
        awaitReady(m)
        assertArrayEquals(goodModel, File(dir, LocalAsrModelSpec.MODEL_FILE).readBytes())
        assertEquals(4, server.requestCount)
    }

    @Test
    fun `mirror failure falls back to second url in order`() = runBlocking {
        val model = "model-from-official".toByteArray()
        val tokens = "tokens-from-mirror".toByteArray()
        val mirrorModel = server.url("/mirror/model.int8.onnx").toString()
        val officialModel = server.url("/official/model.int8.onnx").toString()
        val mirrorTokens = server.url("/mirror/tokens.txt").toString()
        val officialTokens = server.url("/official/tokens.txt").toString()
        val files = spec(
            modelContent = model,
            tokensContent = tokens,
            modelUrls = listOf(mirrorModel, officialModel),
            tokensUrls = listOf(mirrorTokens, officialTokens),
        )
        val m = manager(files)

        enqueueCode(503) // 主镜像 model 失败
        enqueueBytes(model) // 回退官方 model
        enqueueBytes(tokens) // tokens 主镜像成功
        m.download()
        awaitReady(m)

        assertEquals(3, server.requestCount)
        val paths = listOf(server.takeRequest().path, server.takeRequest().path, server.takeRequest().path)
        assertEquals(listOf("/mirror/model.int8.onnx", "/official/model.int8.onnx", "/mirror/tokens.txt"), paths)
        assertArrayEquals(model, File(dir, LocalAsrModelSpec.MODEL_FILE).readBytes())
        assertArrayEquals(tokens, File(dir, LocalAsrModelSpec.TOKENS_FILE).readBytes())
    }

    @Test
    fun `all urls failing reports chinese error without leftover files then manual retry works`() = runBlocking {
        val model = "model".toByteArray()
        val tokens = "tokens".toByteArray()
        val files = spec(
            modelContent = model,
            tokensContent = tokens,
            modelUrls = listOf(
                server.url("/mirror/model.int8.onnx").toString(),
                server.url("/official/model.int8.onnx").toString(),
            ),
        )
        val m = manager(files)

        enqueueCode(503)
        enqueueCode(500)
        m.download()
        val failed = awaitFailed(m)
        assertTrue("错误应为中文：${failed.message}", failed.message.contains("下载失败"))
        assertTrue(failed.message.contains("已尝试 2 个下载地址"))
        assertTrue(failed.message.contains("HTTP 500"))
        assertEquals("失败后不自动重试", 2, server.requestCount)
        assertNotInstalledOnDisk(files)
        waitUntil { LocalAsrModelFiles.tempRoot(dir).listFiles().isNullOrEmpty() }

        // 失败状态允许用户主动重试。
        enqueueBytes(model)
        enqueueBytes(tokens)
        m.download()
        awaitReady(m)
        assertEquals(4, server.requestCount)
    }

    @Test
    fun `oversized body is rejected and falls back`() = runBlocking {
        val model = "model".toByteArray()
        val tokens = "tokens".toByteArray()
        val files = spec(
            modelContent = model,
            tokensContent = tokens,
            modelUrls = listOf(
                server.url("/mirror/model.int8.onnx").toString(),
                server.url("/official/model.int8.onnx").toString(),
            ),
        )
        val m = manager(files)
        enqueueBytes(ByteArray(2048) { 7 }) // 超出预期大小
        enqueueBytes(model) // 回退地址正常
        enqueueBytes(tokens)
        m.download()
        awaitReady(m)
        assertArrayEquals(model, File(dir, LocalAsrModelSpec.MODEL_FILE).readBytes())
    }

    // -----------------------------------------------------------------------
    // 取消 / 删除
    // -----------------------------------------------------------------------

    @Test
    fun `cancel during download clears partial files and returns to not installed`() = runBlocking {
        val model = ByteArray(512 * 1024) { (it % 200).toByte() }
        val tokens = "tokens".toByteArray()
        val files = spec(model, tokens)
        val m = manager(files)
        // 限速响应，确保取消时仍在下载中。
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(Buffer().write(model))
                .throttleBody(8L * 1024, 50, TimeUnit.MILLISECONDS),
        )

        val progress = async(start = CoroutineStart.UNDISPATCHED) { awaitProgress(m) }
        m.download()
        val seen = progress.await()
        assertTrue(seen.downloadedBytes > 0L)
        assertTrue(seen.downloadedBytes < model.size.toLong())

        m.cancelDownload()
        assertEquals("取消应立即回到未安装", LocalAsrState.NotInstalled, m.state.value)

        waitUntil {
            LocalAsrModelFiles.tempRoot(dir).listFiles().isNullOrEmpty() &&
                !File(dir, LocalAsrModelSpec.MODEL_FILE).exists() &&
                !File(dir, LocalAsrModelSpec.TOKENS_FILE).exists()
        }
        assertNotInstalledOnDisk(files)
        assertEquals(LocalAsrState.NotInstalled, m.state.value)
    }

    @Test
    fun `cancel then a fresh download succeeds`() = runBlocking {
        val model = ByteArray(256 * 1024) { (it % 199).toByte() }
        val tokens = "tokens".toByteArray()
        val files = spec(model, tokens)
        val m = manager(files)
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(Buffer().write(model))
                .throttleBody(8L * 1024, 50, TimeUnit.MILLISECONDS),
        )
        m.download()
        awaitProgress(m)
        m.cancelDownload()
        assertEquals(LocalAsrState.NotInstalled, m.state.value)
        waitUntil {
            LocalAsrModelFiles.tempRoot(dir).listFiles().isNullOrEmpty() &&
                !File(dir, LocalAsrModelSpec.MODEL_FILE).exists()
        }

        // 重新下载：之前被取消的限速响应已出队，新的两次请求拿到成功响应。
        enqueueBytes(model)
        enqueueBytes(tokens)
        m.download()
        awaitReady(m)
        assertArrayEquals(model, File(dir, LocalAsrModelSpec.MODEL_FILE).readBytes())
        assertArrayEquals(tokens, File(dir, LocalAsrModelSpec.TOKENS_FILE).readBytes())
    }

    @Test
    fun `delete removes installed model and temp files and invokes release callback`() = runBlocking {
        val model = "model-bytes".toByteArray()
        val tokens = "tokens".toByteArray()
        val files = spec(model, tokens)
        dir.mkdirs()
        File(dir, LocalAsrModelSpec.MODEL_FILE).writeBytes(model)
        File(dir, LocalAsrModelSpec.TOKENS_FILE).writeBytes(tokens)
        val tempFile = File(LocalAsrModelFiles.tempRoot(dir), "old/partial.bin").apply { parentFile?.mkdirs() }
        tempFile.writeBytes(ByteArray(32))

        val removed = AtomicInteger()
        val m = manager(files, onModelRemoved = { removed.incrementAndGet() })
        assertEquals(LocalAsrState.Ready, m.state.value)

        m.delete()
        withTimeout(10_000) { m.state.first { it is LocalAsrState.NotInstalled } }
        assertFalse("模型目录应被清理", dir.exists())
        assertTrue("删除应回调释放引擎", removed.get() >= 1)
        assertEquals(LocalAsrState.NotInstalled, m.state.value)

        // 重启后仍为未安装（不会残留 Ready）。
        val restarted = manager(files)
        assertEquals(LocalAsrState.NotInstalled, restarted.state.value)
    }

    @Test
    fun `delete on not installed stays not installed`() = runBlocking {
        val files = spec("m".toByteArray(), "t".toByteArray())
        val m = manager(files)
        m.delete()
        withTimeout(10_000) {
            // 删除任务在后台完成后仍为 NotInstalled（中间 Deleting 允许被观测到，也可能很快结束）。
            m.state.first { it is LocalAsrState.NotInstalled }
        }
        assertEquals(LocalAsrState.NotInstalled, m.state.value)
        assertFalse(dir.exists())
    }

    @Test
    fun `duplicate download while active is ignored`() = runBlocking {
        val model = ByteArray(256 * 1024) { (it % 197).toByte() }
        val tokens = "tokens".toByteArray()
        val files = spec(model, tokens)
        val m = manager(files)
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody(Buffer().write(model))
                .throttleBody(16L * 1024, 50, TimeUnit.MILLISECONDS),
        )
        m.download()
        awaitProgress(m)
        m.download()
        m.download()
        m.cancelDownload()
        assertEquals(LocalAsrState.NotInstalled, m.state.value)
        waitUntil {
            LocalAsrModelFiles.tempRoot(dir).listFiles().isNullOrEmpty() &&
                !File(dir, LocalAsrModelSpec.MODEL_FILE).exists()
        }
    }
}
