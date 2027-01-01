package com.mychen.learnharness.debug

import android.app.Activity
import android.os.Bundle
import com.mychen.learnharness.account.SupabaseConfig
import com.mychen.learnharness.data.store.SharedPreferencesProStore
import com.mychen.learnharness.voice.AsrError
import com.mychen.learnharness.voice.AsrResult
import com.mychen.learnharness.voice.LocalAsrModelFiles
import com.mychen.learnharness.voice.ProAsrClient
import com.mychen.learnharness.voice.SherpaLocalAsrEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 仅存在于 **debug** 构建的语音端到端自测入口（不进入 release APK，不出现在 UI 中）。
 *
 * 用途：在模拟器/真机上用预置 WAV 验证真实的本地 SenseVoice 推理或 Pro 语音代理链路；
 * 因为 headless 模拟器无法把 TTS 音频注入麦克风。音频从应用外部私有目录
 * `Android/data/com.mychen.qingxue/files/voice-test.wav` 读取；结果写到同目录的
 * `voice-debug-result.txt`（只含文本/状态，不打印 token/音频）。
 *
 * 触发：
 *   adb shell am start -n com.mychen.qingxue/com.mychen.learnharness.debug.VoiceDebugActivity --es mode local
 *   adb shell am start -n com.mychen.qingxue/com.mychen.learnharness.debug.VoiceDebugActivity --es mode pro
 * mode=local 使用 filesDir/asr/sensevoice/ 下已安装的 SenseVoice 模型；mode=pro 使用本机 ProStore 的
 * Pro 凭证调用当前构建配置的 Pro 语音代理（需先在 App 内启用高级教师）。
 */
class VoiceDebugActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mode = intent?.getStringExtra("mode")?.trim()?.lowercase().orEmpty().ifEmpty { "local" }
        val externalDir = getExternalFilesDir(null) ?: filesDir
        val wavFile = File(externalDir, "voice-test.wav")
        val outFile = File(externalDir, "voice-debug-result.txt")
        val appContext = applicationContext
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            val result: AsrResult = try {
                if (!wavFile.isFile) {
                    AsrResult.Failure(AsrError("未找到 voice-test.wav（${wavFile.absolutePath}）"))
                } else {
                    val wav = wavFile.readBytes()
                    when (mode) {
                        "pro" -> {
                            val token = SharedPreferencesProStore(appContext).token().orEmpty()
                            if (token.isBlank()) {
                                AsrResult.Failure(AsrError("本机没有 Pro 凭证，请先在 App 内登录并启用高级教师后再测"))
                            } else {
                                ProAsrClient(supabaseUrl = SupabaseConfig.fromBuildConfig().normalizedUrl)
                                    .transcribe(token, wav, "voice-test.wav")
                            }
                        }

                        "local" -> {
                            val engine = SherpaLocalAsrEngine(modelDir = LocalAsrModelFiles.rootDir(filesDir))
                            try {
                                engine.transcribe(wav)
                            } finally {
                                engine.release()
                            }
                        }

                        else -> AsrResult.Failure(AsrError("未知 mode=$mode（支持 local / pro）"))
                    }
                }
            } catch (e: Exception) {
                AsrResult.Failure(AsrError("debug 自测异常：${e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName}"))
            }
            val body = when (result) {
                is AsrResult.Success -> buildString {
                    appendLine("status=SUCCESS")
                    appendLine("mode=$mode")
                    appendLine("duration_ms=${result.durationMs ?: -1}")
                    appendLine("text=${result.text}")
                }

                is AsrResult.Failure -> buildString {
                    appendLine("status=FAILURE")
                    appendLine("mode=$mode")
                    appendLine("http=${result.error.httpStatus ?: -1}")
                    appendLine("message=${result.error.message}")
                }
            }
            runCatching { outFile.writeText(body) }
            withContext(Dispatchers.Main) { finish() }
        }
    }
}
