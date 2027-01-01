package com.mychen.learnharness.voice

import com.mychen.learnharness.network.withCancellableCall
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * 本地语音模型管理器（SenseVoiceSmall + sherpa-onnx）。
 *
 * - 仅在用户主动确认后下载；不自动下载；支持取消；
 * - 共享 OkHttp 流式写入应用私有临时目录（`asr/sensevoice/.download/<op>/`），先校验大小与 SHA-256，
 *   再原子移动到 `asr/sensevoice/{model.int8.onnx,tokens.txt}`；失败保留中文错误并可重试；
 * - 下载/校验/安装运行在 [scope] + IO 调度器（AppContainer 传入应用级作用域），可在页面切换后继续；
 * - App 重启时通过检查最终文件是否存在且大小精确匹配来恢复「已就绪」状态（SHA-256 在安装时已校验）。
 * - 删除模型会清理最终文件与临时文件，并回调 [onModelRemoved] 释放引擎内存；删除后本地不可用。
 */
class DefaultLocalAsrModelManager(
    private val directory: File,
    private val scope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val files: List<LocalModelFile> = LocalAsrModelSpec.files,
    private val httpClient: OkHttpClient = defaultHttpClient(),
    /** 模型被删除/覆盖前回调（释放已加载的原生识别器）；在 IO 线程调用。 */
    private val onModelRemoved: () -> Unit = {},
    private val clockNanos: () -> Long = System::nanoTime,
) : LocalAsrModelManager {

    private val totalBytes: Long = files.sumOf { it.expectedBytes }
    private val lock = Any()
    private val _state = MutableStateFlow<LocalAsrState>(
        if (LocalAsrModelFiles.isInstalled(directory, files)) LocalAsrState.Ready else LocalAsrState.NotInstalled,
    )
    override val state: StateFlow<LocalAsrState> = _state.asStateFlow()

    /** 每次开始下载/取消/删除自增；后台任务只在 token 未变时写状态，旧任务不得覆盖新状态。 */
    private var token = 0L
    private var job: Job? = null

    override fun download() {
        synchronized(lock) {
            val current = _state.value
            if (current !is LocalAsrState.NotInstalled && current !is LocalAsrState.Failed) return
            if (files.isEmpty()) {
                _state.value = LocalAsrState.Failed("下载失败：未配置本地模型文件。")
                return
            }
            val op = ++token
            _state.value = LocalAsrState.Downloading(0L, totalBytes)
            job = scope.launch(ioDispatcher) { runDownload(op) }
        }
    }

    override fun cancelDownload() {
        val cancelToken: Long
        val toCancel: Job?
        synchronized(lock) {
            val current = _state.value
            if (current !is LocalAsrState.Downloading && current !is LocalAsrState.Verifying) return
            cancelToken = ++token
            toCancel = job
            job = null
            _state.value = LocalAsrState.NotInstalled
        }
        toCancel?.cancel()
        // 等旧任务退出后，若期间没有开始新的下载/删除，则清理可能已落位的文件，避免取消后残留成“已安装”。
        scope.launch(ioDispatcher) {
            toCancel?.join()
            val shouldClean = synchronized(lock) { token == cancelToken }
            if (shouldClean) cleanupCancelledFiles()
        }
    }

    override fun delete() {
        val op: Long
        val previous: Job?
        synchronized(lock) {
            if (_state.value is LocalAsrState.Deleting) return
            op = ++token
            previous = job
            job = null
            _state.value = LocalAsrState.Deleting
        }
        previous?.cancel()
        scope.launch(ioDispatcher) {
            previous?.join()
            runCatching { onModelRemoved() }
            runCatching { LocalAsrModelFiles.deleteAll(directory) }
            val stillInstalled = LocalAsrModelFiles.isInstalled(directory, files)
            // 删除失败但模型仍完整可用时保持「已就绪」（用户可再次确认删除），不丢可用状态。
            setState(op, if (stillInstalled) LocalAsrState.Ready else LocalAsrState.NotInstalled)
        }
    }

    private suspend fun runDownload(op: Long) {
        val workRoot = LocalAsrModelFiles.tempRoot(directory)
        val work = File(workRoot, op.toString())
        try {
            prepareWorkDirectory(op, workRoot, work)
            var completed = 0L
            for (spec in files) {
                currentCoroutineContext().ensureActive()
                downloadFile(op, spec, completed, work)
                completed += spec.expectedBytes
                setState(op, LocalAsrState.Downloading(completed, totalBytes))
            }
            setState(op, LocalAsrState.Verifying)
            for (spec in files) {
                currentCoroutineContext().ensureActive()
                verifyFile(File(work, spec.name), spec)
            }
            installFiles(op, work)
            if (!synchronized(lock) { token == op }) throw CancellationException("superseded")
            runCatching { onModelRemoved() } // 覆盖前释放旧引擎（正常路径下此时引擎未加载）
            cleanupWork(work)
            setState(op, LocalAsrState.Ready)
        } catch (e: CancellationException) {
            withContext(NonCancellable + ioDispatcher) { cleanupWork(work) }
            throw e
        } catch (e: Throwable) {
            withContext(NonCancellable + ioDispatcher) {
                cleanupWork(work)
                cleanupPartialInstall(op)
            }
            val installed = LocalAsrModelFiles.isInstalled(directory, files)
            setState(op, if (installed) LocalAsrState.Ready else LocalAsrState.Failed(mapDownloadError(e)))
        } finally {
            synchronized(lock) { if (token == op) job = null }
        }
    }

    private suspend fun prepareWorkDirectory(op: Long, workRoot: File, work: File) {
        if (!synchronized(lock) { token == op }) throw CancellationException("superseded")
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory) {
            throw ModelDownloadException("无法创建模型目录，请检查存储空间后重试。")
        }
        if (!workRoot.exists() && !workRoot.mkdirs() && !workRoot.isDirectory) {
            throw ModelDownloadException("无法创建下载目录，请检查存储空间后重试。")
        }
        // 清理更早代次的临时文件（异常退出/取消后的残留）；不会碰更新的代次。
        workRoot.listFiles()?.forEach { child ->
            val childOp = child.name.toLongOrNull() ?: return@forEach
            if (childOp < op) runCatching { child.deleteRecursively() }
        }
        runCatching { work.deleteRecursively() }
        if (!work.mkdirs() && !work.isDirectory) {
            throw ModelDownloadException("无法创建下载目录，请检查存储空间后重试。")
        }
        // 只有处于未安装/失败才会开始下载；清掉不完整的旧模型文件，避免半成品被误判为已安装。
        files.forEach { spec -> runCatching { File(directory, spec.name).delete() } }
    }

    private suspend fun downloadFile(op: Long, spec: LocalModelFile, completedBefore: Long, work: File) {
        val target = File(work, spec.name)
        var lastFailure: String? = null
        for (url in spec.urls) {
            currentCoroutineContext().ensureActive()
            runCatching { target.delete() }
            setState(op, LocalAsrState.Downloading(completedBefore, totalBytes))
            try {
                downloadFromUrl(op, url, target, spec, completedBefore)
                val actual = target.length()
                if (actual != spec.expectedBytes) {
                    throw ModelDownloadException("下载文件大小不正确（预期 ${spec.expectedBytes} 字节，实际 $actual 字节）")
                }
                return
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                runCatching { target.delete() }
                lastFailure = describeDownloadFailure(e)
            }
        }
        throw ModelDownloadException(
            "下载失败：${lastFailure ?: "未配置下载地址"}。已尝试 ${spec.urls.size} 个下载地址，请检查网络后重试。",
        )
    }

    private suspend fun downloadFromUrl(
        op: Long,
        url: String,
        target: File,
        spec: LocalModelFile,
        completedBefore: Long,
    ) {
        val request = try {
            Request.Builder().url(url).get().build()
        } catch (e: IllegalArgumentException) {
            throw ModelDownloadException("下载地址无效")
        }
        val call = httpClient.newCall(request)
        withCancellableCall(call) {
            call.execute().use { response ->
                if (!response.isSuccessful) throw ModelDownloadException("服务器返回 HTTP ${response.code}")
                val body = response.body ?: throw ModelDownloadException("服务器未返回文件内容")
                val input = body.byteStream()
                var lastReportedBytes = 0L
                var lastReportAt = clockNanos()
                try {
                    target.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var bytes = 0L
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = try {
                                input.read(buffer)
                            } catch (e: IOException) {
                                currentCoroutineContext().ensureActive()
                                throw ModelDownloadException(describeNetworkError(e))
                            }
                            if (read < 0) break
                            if (read == 0) continue
                            bytes += read
                            if (bytes > spec.expectedBytes) {
                                throw ModelDownloadException("下载内容大小超出预期")
                            }
                            try {
                                output.write(buffer, 0, read)
                            } catch (e: IOException) {
                                throw ModelDownloadException("保存模型文件失败，请检查存储空间后重试。")
                            }
                            val now = clockNanos()
                            if (bytes == spec.expectedBytes ||
                                bytes - lastReportedBytes >= PROGRESS_BYTES ||
                                now - lastReportAt >= PROGRESS_INTERVAL_NANOS
                            ) {
                                lastReportedBytes = bytes
                                lastReportAt = now
                                setState(op, LocalAsrState.Downloading(completedBefore + bytes, totalBytes))
                            }
                        }
                        try {
                            output.flush()
                        } catch (e: IOException) {
                            throw ModelDownloadException("保存模型文件失败，请检查存储空间后重试。")
                        }
                    }
                } catch (e: IOException) {
                    // 打开/关闭输出流等文件系统错误；网络读取错误已在上面转成 ModelDownloadException。
                    throw ModelDownloadException("保存模型文件失败，请检查存储空间后重试。")
                }
            }
        }
    }

    private fun verifyFile(file: File, spec: LocalModelFile) {
        if (!file.isFile || file.length() != spec.expectedBytes) {
            throw ModelDownloadException("模型文件校验失败：文件大小不正确，请重试。")
        }
        val digest = MessageDigest.getInstance("SHA-256")
        try {
            file.inputStream().use { input ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    if (read > 0) digest.update(buffer, 0, read)
                }
            }
        } catch (e: IOException) {
            throw ModelDownloadException("读取下载文件失败，请检查存储空间后重试。")
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        if (!actual.equals(spec.sha256, ignoreCase = true)) {
            throw ModelDownloadException("文件校验失败：SHA-256 不匹配，下载内容可能已损坏，请重试。")
        }
    }

    private suspend fun installFiles(op: Long, work: File) {
        for (spec in files) {
            currentCoroutineContext().ensureActive()
            if (!synchronized(lock) { token == op }) throw CancellationException("superseded")
            val src = File(work, spec.name)
            val dst = File(directory, spec.name)
            try {
                if (dst.exists() && !dst.delete()) {
                    throw ModelDownloadException("安装本地语音模型失败，请检查存储空间后重试。")
                }
                moveReplacing(src, dst)
            } catch (e: ModelDownloadException) {
                throw e
            } catch (e: IOException) {
                throw ModelDownloadException("安装本地语音模型失败，请检查存储空间后重试。")
            }
        }
    }

    private fun moveReplacing(src: File, dst: File) {
        try {
            Files.move(src.toPath(), dst.toPath(), StandardCopyOption.ATOMIC_MOVE)
        } catch (e: AtomicMoveNotSupportedException) {
            Files.move(src.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }

    private fun cleanupCancelledFiles() {
        files.forEach { spec -> runCatching { File(directory, spec.name).delete() } }
        val workRoot = LocalAsrModelFiles.tempRoot(directory)
        workRoot.listFiles()?.forEach { child -> runCatching { child.deleteRecursively() } }
        runCatching { workRoot.delete() }
    }

    private fun cleanupPartialInstall(op: Long) {
        val current = synchronized(lock) { token == op }
        if (!current) return
        if (!LocalAsrModelFiles.isInstalled(directory, files)) {
            files.forEach { spec -> runCatching { File(directory, spec.name).delete() } }
        }
    }

    private fun cleanupWork(work: File) {
        runCatching { work.deleteRecursively() }
        val parent = work.parentFile
        if (parent != null && parent.listFiles().isNullOrEmpty()) runCatching { parent.delete() }
    }

    private fun setState(op: Long, next: LocalAsrState) {
        synchronized(lock) {
            if (token != op) return
            if (_state.value != next) _state.value = next
        }
    }

    private fun describeNetworkError(e: IOException): String = when (e) {
        is SocketTimeoutException -> "连接下载服务器超时"
        is UnknownHostException -> "无法解析下载服务器地址"
        is ConnectException -> "无法连接下载服务器"
        is InterruptedIOException -> "下载连接被中断"
        else -> "下载连接中断"
    }

    private fun describeDownloadFailure(e: Throwable): String = when (e) {
        is ModelDownloadException -> e.message ?: "下载失败"
        is IOException -> describeNetworkError(e)
        else -> e.message?.takeIf { it.isNotBlank() } ?: "未知错误"
    }

    private fun mapDownloadError(e: Throwable): String = when (e) {
        is ModelDownloadException -> e.message ?: "下载本地语音模型失败，请重试。"
        is SocketTimeoutException, is InterruptedIOException -> "下载超时，请检查网络后重试。"
        is UnknownHostException -> "无法解析下载服务器地址，请检查网络后重试。"
        is ConnectException -> "无法连接下载服务器，请检查网络后重试。"
        is IOException -> "保存模型文件失败，请检查存储空间后重试。"
        is SecurityException -> "无法访问应用存储目录，请检查系统权限后重试。"
        is OutOfMemoryError -> "内存不足，下载本地语音模型失败，请关闭其他应用后重试。"
        else -> "下载本地语音模型失败：${e.message?.takeIf { it.isNotBlank() } ?: "未知错误"}，请重试。"
    }

    private class ModelDownloadException(message: String) : Exception(message)

    companion object {
        private const val PROGRESS_BYTES = 256L * 1024L
        private const val PROGRESS_INTERVAL_NANOS = 100_000_000L // 100ms

        /** 下载客户端：不设总超时（229MB 可能耗时较长），连接/读写在网络异常时超时；跟随重定向。 */
        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.MILLISECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
