package com.mychen.learnharness.voice

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * 本地引擎的无原生依赖路径（模型缺失、非法录音、原生库不可用）必须返回中文 Failure 而不是崩溃。
 * 真实 sherpa-onnx 推理由 lead 在真机验证；JVM 单测不依赖 .so。
 */
class SherpaLocalAsrEngineTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun validWav(): ByteArray = WavEncoder.encode(ByteArray(6400))

    @Test
    fun `missing model returns chinese not-installed error without loading native runtime`() = runBlocking {
        val dir = File(tempFolder.root, "asr/sensevoice")
        val engine = SherpaLocalAsrEngine(modelDir = dir)
        val result = engine.transcribe(validWav())
        assertTrue(result is AsrResult.Failure)
        val message = (result as AsrResult.Failure).error.message
        assertTrue("应提示本地模型未安装：$message", message.contains("本地语音识别模型未安装或已被删除"))
        assertTrue("应引导到设置下载或改用云端：$message", message.contains("设置") && message.contains("DeepSeek 语音识别 Key"))
    }

    @Test
    fun `only model file present is treated as not installed`() = runBlocking {
        val dir = File(tempFolder.root, "asr/sensevoice").apply { mkdirs() }
        File(dir, LocalAsrModelSpec.MODEL_FILE).writeBytes(ByteArray(10))
        val engine = SherpaLocalAsrEngine(modelDir = dir)
        val result = engine.transcribe(validWav()) as AsrResult.Failure
        assertTrue(result.error.message.contains("本地语音识别模型未安装或已被删除"))
    }

    @Test
    fun `invalid audio is rejected locally in chinese`() = runBlocking {
        val engine = SherpaLocalAsrEngine(modelDir = File(tempFolder.root, "asr/sensevoice"))
        val tooShort = engine.transcribe(ByteArray(10)) as AsrResult.Failure
        assertTrue(tooShort.error.message.contains("录音数据无效"))

        // 合法 WAV 头但非 16k（校验在解码前拦截）
        val wav = validWav()
        val wrongRate = wav.copyOf().also { it[24] = 0x40; it[25] = 0x1F }
        val unsupported = engine.transcribe(wrongRate) as AsrResult.Failure
        assertTrue(unsupported.error.message.contains("录音格式不受支持"))
    }

    @Test
    fun `model files present but native runtime unavailable fails gracefully in chinese`() = runBlocking {
        // 极小文件让“已安装”判定通过，从而走到加载原生库的路径；桌面 JVM 没有安卓 .so，
        // 无论加载失败还是模型无效都应返回中文 Failure，而不是抛出异常/崩溃。
        val files = listOf(
            LocalModelFile("m.onnx", 4L, "00", emptyList()),
            LocalModelFile("t.txt", 2L, "00", emptyList()),
        )
        val dir = File(tempFolder.root, "dummy-model").apply { mkdirs() }
        File(dir, "m.onnx").writeBytes(byteArrayOf(1, 2, 3, 4))
        File(dir, "t.txt").writeBytes(byteArrayOf(5, 6))
        val engine = SherpaLocalAsrEngine(modelDir = dir, modelFiles = files)
        val result = engine.transcribe(validWav())
        assertTrue("原生库不可用时应返回 Failure：$result", result is AsrResult.Failure)
        val message = (result as AsrResult.Failure).error.message
        assertTrue("失败提示应为中文并包含本地语音识别：$message", message.contains("本地语音识别") || message.contains("本地推理库"))
        engine.release()
    }

    @Test
    fun `release is idempotent before any model is loaded`() {
        val engine = SherpaLocalAsrEngine(modelDir = File(tempFolder.root, "never"))
        engine.release()
        engine.release()
    }

    @Test
    fun `engine error copy is user facing and safe`() {
        assertTrue(LocalAsrErrors.notInstalled().contains("设置"))
        assertTrue(LocalAsrErrors.failed("boom").contains("本地语音识别失败"))
        assertTrue(LocalAsrErrors.failed(null).contains("重新下载"))
        assertTrue(LocalAsrErrors.outOfMemory().contains("内存不足"))
    }
}
