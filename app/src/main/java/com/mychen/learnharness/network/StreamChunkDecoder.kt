package com.mychen.learnharness.network

/**
 * 把 SSE 行/非流式 JSON 解码为 [StreamEvent] 序列。
 * 纯逻辑、无网络依赖，便于用分片文本做单元测试。
 */
class StreamChunkDecoder {

    private val lineParser = SseLineParser()
    private var finishReason: String? = null
    private var done = false
    private var failed = false
    private var meaningful = false
    private var malformed = 0

    /** 输入一行（不含换行）。返回本轮产生的事件。 */
    fun feed(line: String): List<StreamEvent> {
        if (done) return emptyList()
        return handle(lineParser.push(line))
    }

    /** 输入流结束。必要时补齐 Finished 或错误事件。 */
    fun finish(): List<StreamEvent> {
        if (done) return emptyList()
        val events = handle(lineParser.end()).toMutableList()
        if (!done && !failed) {
            when {
                meaningful || finishReason != null -> {
                    done = true
                    events += StreamEvent.Finished(finishReason)
                }

                malformed > 0 -> {
                    failed = true
                    done = true
                    events += StreamEvent.Failed(ApiErrors.unparseableStream())
                }

                else -> {
                    failed = true
                    done = true
                    events += StreamEvent.Failed(ApiErrors.emptyResponse())
                }
            }
        }
        return events
    }

    private fun handle(frames: List<SseFrame>): List<StreamEvent> {
        if (done) return emptyList()
        val events = mutableListOf<StreamEvent>()
        for (frame in frames) {
            when (frame) {
                is SseFrame.Done -> {
                    done = true
                    events += StreamEvent.Finished(finishReason)
                    break
                }

                is SseFrame.Data -> {
                    val chunk = CompletionChunkParser.parse(frame.payload)
                    if (chunk == null) {
                        malformed++
                        continue
                    }
                    if (chunk.errorMessage != null) {
                        failed = true
                        done = true
                        events += StreamEvent.Failed(ApiErrors.fromStreamError(chunk.errorMessage))
                        break
                    }
                    chunk.reasoning?.let {
                        meaningful = true
                        events += StreamEvent.Reasoning(it)
                    }
                    chunk.content?.let {
                        meaningful = true
                        events += StreamEvent.Content(it)
                    }
                    chunk.finishReason?.let { finishReason = it }
                }
            }
        }
        return events
    }
}
