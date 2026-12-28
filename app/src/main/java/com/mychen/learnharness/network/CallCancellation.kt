package com.mychen.learnharness.network

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import okhttp3.Call

/**
 * 在阻塞式 OkHttp 调用（`call.execute()` + 阻塞读）期间，保证协程取消能**立即** `call.cancel()`。
 *
 * 仅靠 `Job.invokeOnCompletion` 不够：它要等 Job 真正完成才回调，而阻塞读会让 Job 迟迟无法完成，
 * 导致用户点“停止/取消”后连接仍被占用、直到读超时才释放（甚至继续上传/扣费）。
 * 这里启动一个挂起的监听子协程，父协程取消时立刻触发 `finally { call.cancel() }`，强制解除阻塞。
 */
internal suspend fun <T> withCancellableCall(call: Call, block: suspend () -> T): T = coroutineScope {
    val watcher = launch(start = CoroutineStart.UNDISPATCHED) {
        try {
            awaitCancellation()
        } finally {
            call.cancel()
        }
    }
    try {
        block()
    } finally {
        watcher.cancel()
    }
}
