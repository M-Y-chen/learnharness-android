package com.mychen.learnharness.voice

import com.mychen.learnharness.domain.ProTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.Locale

/** 语音识别路由（总开关 → 自备 Key → Pro 代理 → 本地模型）与模型清单/安装判定的纯 JVM 测试。 */
class LocalAsrRoutingTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun source(
        enabled: Boolean = true,
        ownKey: Boolean = false,
        pro: Boolean = false,
        local: Boolean = false,
    ): VoiceInputSource = VoiceRouting.source(enabled, ownKey, pro, local)

    @Test
    fun `priority is own key then pro then local`() {
        assertEquals(VoiceInputSource.CLOUD, source(ownKey = true, pro = true, local = true))
        assertEquals(VoiceInputSource.PRO, source(ownKey = false, pro = true, local = true))
        assertEquals(VoiceInputSource.LOCAL, source(ownKey = false, pro = false, local = true))
    }

    @Test
    fun `single source routes`() {
        assertEquals(VoiceInputSource.CLOUD, source(ownKey = true))
        assertEquals(VoiceInputSource.PRO, source(pro = true))
        assertEquals(VoiceInputSource.LOCAL, source(local = true))
    }

    @Test
    fun `switch off forces none and hides microphone regardless of available sources`() {
        assertEquals(VoiceInputSource.NONE, source(enabled = false, ownKey = true, pro = true, local = true))
        assertFalse(VoiceRouting.micVisible(enabled = false, ownKeyAvailable = true, proAvailable = true, localReady = true))
    }

    @Test
    fun `switch on with no source hides microphone`() {
        assertEquals(VoiceInputSource.NONE, source(enabled = true))
        assertFalse(VoiceRouting.micVisible(enabled = true, ownKeyAvailable = false, proAvailable = false, localReady = false))
        assertTrue(VoiceRouting.micVisible(enabled = true, ownKeyAvailable = false, proAvailable = false, localReady = true))
        assertTrue(VoiceRouting.micVisible(enabled = true, ownKeyAvailable = false, proAvailable = true, localReady = false))
        assertTrue(VoiceRouting.micVisible(enabled = true, ownKeyAvailable = true, proAvailable = false, localReady = false))
    }

    @Test
    fun `pro source is capped at 60 seconds while others keep 120 seconds`() {
        assertEquals(60_000L, VoiceRouting.recordingLimitMs(VoiceInputSource.PRO))
        assertEquals(120_000L, VoiceRouting.recordingLimitMs(VoiceInputSource.CLOUD))
        assertEquals(120_000L, VoiceRouting.recordingLimitMs(VoiceInputSource.LOCAL))
        assertEquals(120_000L, VoiceRouting.recordingLimitMs(VoiceInputSource.NONE))
        assertEquals(60_000L, WavEncoder.PRO_MAX_DURATION_MS)
        assertEquals(60_000L, ProTier.ASR_MAX_SECONDS * 1000L)
    }

    @Test
    fun `only Ready model state counts as local ready`() {
        assertTrue(VoiceRouting.isLocalReady(LocalAsrState.Ready))
        assertFalse(VoiceRouting.isLocalReady(LocalAsrState.NotInstalled))
        assertFalse(VoiceRouting.isLocalReady(LocalAsrState.Downloading(1L, 10L)))
        assertFalse(VoiceRouting.isLocalReady(LocalAsrState.Verifying))
        assertFalse(VoiceRouting.isLocalReady(LocalAsrState.Deleting))
        assertFalse(VoiceRouting.isLocalReady(LocalAsrState.Failed("x")))
    }

    @Test
    fun `sensevoice model spec matches expected assets and fallback order`() {
        val spec = LocalAsrModelSpec
        assertEquals(239_233_841L, spec.MODEL_BYTES)
        assertEquals(315_894L, spec.TOKENS_BYTES)
        assertEquals(239_549_735L, spec.TOTAL_BYTES)
        assertEquals("c71f0ce00bec95b07744e116345e33d8cbbe08cef896382cf907bf4b51a2cd51", spec.MODEL_SHA256)
        assertEquals("f449eb28dc567533d7fa59be34e2abca8784f771850c78a47fb731a31429a1dc", spec.TOKENS_SHA256)
        assertEquals("约 229 MB", spec.SIZE_LABEL)

        assertEquals(listOf("model.int8.onnx", "tokens.txt"), spec.files.map { it.name })
        assertEquals(spec.MODEL_BYTES, spec.files[0].expectedBytes)
        assertEquals(spec.TOKENS_BYTES, spec.files[1].expectedBytes)
        assertEquals(spec.MODEL_SHA256, spec.files[0].sha256)
        assertEquals(spec.TOKENS_SHA256, spec.files[1].sha256)
        // 每个文件先 hf-mirror，失败后再回退 huggingface 官方地址；只下这两个文件。
        spec.files.forEach { file ->
            assertEquals(2, file.urls.size)
            assertTrue("主地址应为 hf-mirror：${file.urls[0]}", file.urls[0].startsWith("https://hf-mirror.com/"))
            assertTrue("备用地址应为 huggingface：${file.urls[1]}", file.urls[1].startsWith("https://huggingface.co/"))
            assertTrue(file.urls[0].endsWith("/${file.name}"))
            assertTrue(file.urls[1].endsWith("/${file.name}"))
            assertTrue(file.urls.any { it.contains("sherpa-onnx-sense-voice-zh-en-ja-ko-yue-2024-07-17") })
        }
    }

    @Test
    fun `install detection requires both files with exact size`() {
        val root = LocalAsrModelFiles.rootDir(tempFolder.root)
        val files = listOf(
            LocalModelFile("a.bin", 4L, "00", emptyList()),
            LocalModelFile("b.txt", 2L, "00", emptyList()),
        )
        assertFalse(LocalAsrModelFiles.isInstalled(root, files))
        root.mkdirs()
        File(root, "a.bin").writeBytes(ByteArray(4))
        assertFalse("缺少词表不算安装", LocalAsrModelFiles.isInstalled(root, files))
        File(root, "b.txt").writeBytes(ByteArray(1))
        assertFalse("大小不符不算安装", LocalAsrModelFiles.isInstalled(root, files))
        File(root, "b.txt").writeBytes(ByteArray(2))
        assertTrue(LocalAsrModelFiles.isInstalled(root, files))

        // 删除整个目录（含 .download 临时目录）
        val temp = File(LocalAsrModelFiles.tempRoot(root), "99").apply { mkdirs() }
        File(temp, "partial").writeBytes(ByteArray(10))
        assertTrue(LocalAsrModelFiles.deleteAll(root))
        assertFalse(root.exists())
    }

    @Test
    fun `format mb and download progress helpers`() {
        assertEquals("0.0 MB", LocalAsrModelFiles.formatMb(0))
        assertEquals("1.0 MB", LocalAsrModelFiles.formatMb(1024L * 1024L))
        assertEquals("12.3 MB", LocalAsrModelFiles.formatMb((12.3 * 1024 * 1024).toLong()))
        assertEquals("0.0 MB", LocalAsrModelFiles.formatMb(-5))

        val half = LocalAsrState.Downloading(LocalAsrModelSpec.TOTAL_BYTES / 2, LocalAsrModelSpec.TOTAL_BYTES)
        assertEquals(0.5f, half.progress, 0.001f)
        assertEquals(50, half.percent)
        assertEquals(0, LocalAsrState.Downloading(0, 0).percent)
        assertEquals(100, LocalAsrState.Downloading(200, 100).percent)
        assertEquals(0, LocalAsrState.Downloading(-5, 100).percent)
        // 不依赖系统 Locale 的小数点
        assertEquals("1.5 MB", String.format(Locale.ROOT, "%.1f MB", 1.5))
    }

    @Test
    fun `noop manager stays not installed and noop engine fails in chinese`() {
        assertEquals(LocalAsrState.NotInstalled, NoOpLocalAsrModelManager.state.value)
        NoOpLocalAsrModelManager.download()
        NoOpLocalAsrModelManager.cancelDownload()
        NoOpLocalAsrModelManager.delete()
        assertEquals(LocalAsrState.NotInstalled, NoOpLocalAsrModelManager.state.value)

        val result = kotlinx.coroutines.runBlocking { NoOpLocalAsrEngine().transcribe(ByteArray(0)) }
        assertTrue(result is AsrResult.Failure)
        assertTrue((result as AsrResult.Failure).error.message.contains("本地语音识别模型未安装"))
    }
}
