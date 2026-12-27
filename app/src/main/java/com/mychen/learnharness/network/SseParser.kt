package com.mychen.learnharness.network

/** SSE 解析后的帧：一条完整 data 负载，或流结束标记 [DONE]。 */
sealed interface SseFrame {
    data class Data(val payload: String) : SseFrame
    data object Done : SseFrame
}

/**
 * 逐行 SSE 解析器（纯逻辑，便于单元测试）。
 *
 * 支持：
 *  - `data:` 单行与多行（多行以换行拼接，空行才派发）；
 *  - 注释行（以 `:` 开头，如 keep-alive）与 `event:` / `id:` / `retry:` 字段；
 *  - `data: [DONE]`；
 *  - 非流式 JSON 回退：当响应不是 SSE（首行以 `{` 或 `[` 开头）时，把整段 JSON 作为单个 Data 帧返回，
 *    这样即使模型服务忽略 stream=true、直接返回完整 JSON，也能正常展示；
 *  - 各字段冒号后的单个前导空格按 SSE 规范去掉。
 */
class SseLineParser {

    private val dataLines = StringBuilder()
    private var sawDataField = false
    private var rawJson: StringBuilder? = null

    /** 输入一行（不含换行符），返回本次可派发的帧。 */
    fun push(line: String): List<SseFrame> {
        val frames = mutableListOf<SseFrame>()

        val raw = rawJson
        if (raw != null) {
            raw.append('\n').append(line)
            return frames
        }

        if (line.isEmpty()) {
            dispatch(frames)
            return frames
        }
        if (line.startsWith(":")) return frames
        if (line.startsWith("data:")) {
            var value = line.removePrefix("data:")
            if (value.startsWith(" ")) value = value.substring(1)
            if (sawDataField) dataLines.append('\n')
            dataLines.append(value)
            sawDataField = true
            return frames
        }
        if (line.startsWith("event:") || line.startsWith("id:") || line.startsWith("retry:")) {
            return frames
        }

        // 非 SSE 行：首个非空行形如 JSON 对象/数组时，视为非流式回退。
        if (!sawDataField) {
            val trimmed = line.trimStart()
            if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
                rawJson = StringBuilder(line)
            }
        }
        return frames
    }

    /** 输入流结束：派发尚未以空行结束的 data；或返回累积的非流式 JSON。 */
    fun end(): List<SseFrame> {
        val frames = mutableListOf<SseFrame>()
        val raw = rawJson
        if (raw != null) {
            rawJson = null
            val text = raw.toString().trim()
            if (text.isNotEmpty()) {
                if (text == "[DONE]") frames += SseFrame.Done else frames += SseFrame.Data(text)
            }
            return frames
        }
        dispatch(frames)
        return frames
    }

    private fun dispatch(frames: MutableList<SseFrame>) {
        if (!sawDataField) return
        val payload = dataLines.toString().trim()
        dataLines.setLength(0)
        sawDataField = false
        if (payload.isEmpty()) return
        if (payload == "[DONE]") frames += SseFrame.Done else frames += SseFrame.Data(payload)
    }
}
