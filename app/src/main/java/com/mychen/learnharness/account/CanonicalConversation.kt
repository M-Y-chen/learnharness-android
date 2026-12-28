package com.mychen.learnharness.account

import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.MessageRole
import com.mychen.learnharness.data.model.MessageStatus
import com.mychen.learnharness.data.model.NotePoint
import com.mychen.learnharness.data.model.NotePointInput
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.Session
import com.mychen.learnharness.data.model.SessionMode
import com.mychen.learnharness.domain.SessionAnalysis
import com.mychen.learnharness.domain.protocol.MessageParser
import com.mychen.learnharness.domain.protocol.MessageSegment
import com.mychen.learnharness.domain.protocol.ParseMode
import com.mychen.learnharness.domain.protocol.ParsedMessage
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

sealed interface CanonicalReadResult {
    data class Ok(val conversation: CloudConversation) : CanonicalReadResult

    /** schemaVersion > 1（或更新的未知版本）：降级为只读跳过，不崩溃、不覆盖。 */
    data object Unsupported : CanonicalReadResult

    data object Invalid : CanonicalReadResult
}

/**
 * `shared.conversation` 跨平台只读 canonical v1：
 *  - 安卓 → canonical：只投影「学习者可见」内容（lh-plan 步骤、lh-question 题干/选项、已作答题的答案/正误/正确答案/解析、
 *    简答仅 AI 点评后显示参考答案/解析、lh-notes 要点、正文 Markdown）；**绝不输出 reasoning、原始 JSON、错误内容**；
 *    未作答题绝不输出 answer/reference/explanation；
 *  - 读取桌面 canonical：只读渲染 `messages[].markdown`；未知字段忽略；schemaVersion>1 不崩溃、不覆盖；
 *  - 时间一律 ISO-8601 UTC 字符串（本地原生模型仍为 epoch ms）。
 */
object CanonicalConversation {
    const val SCHEMA_VERSION = 1
    const val ANDROID_PREFIX = "android:"

    fun canonicalId(sessionId: String): String = "$ANDROID_PREFIX$sessionId"

    /** 从 canonical id 取本机安卓会话 id；仅 `android:<sessionId>` 返回非空，`desktop:*` 等返回 null。 */
    fun androidSessionId(canonicalId: String): String? {
        if (!canonicalId.startsWith(ANDROID_PREFIX)) return null
        return canonicalId.removePrefix(ANDROID_PREFIX).takeIf { it.isNotEmpty() }
    }

    /** 安卓会话 → canonical v1（JsonObject）。[notes] 为当前要点库中属于该会话的要点。 */
    fun build(session: Session, notes: List<NotePoint>): JsonObject {
        val updatedMs = session.updatedAt.takeIf { it > 0L }
            ?: session.createdAt.takeIf { it > 0L }
            ?: System.currentTimeMillis()
        val createdMs = session.createdAt.takeIf { it > 0L } ?: updatedMs
        val messageObjects = ArrayList<JsonObject>()
        for (message in session.messages) {
            val messageMs = message.createdAt.takeIf { it > 0L } ?: createdMs
            when (message.role) {
                MessageRole.USER -> {
                    if (message.content.isNotBlank()) {
                        messageObjects += buildJsonObject {
                            put("id", message.id)
                            put("role", "user")
                            put("createdAt", SyncTime.iso(messageMs))
                            put("markdown", message.content)
                        }
                    }
                }

                MessageRole.ASSISTANT -> {
                    val mode = when (message.status) {
                        MessageStatus.COMPLETE -> ParseMode.COMPLETE
                        MessageStatus.STOPPED -> ParseMode.INTERRUPTED
                        // 错误/流式中的内容不进入 canonical（不泄露错误文本/半截协议块/思考过程）。
                        MessageStatus.ERROR, MessageStatus.STREAMING -> null
                    }
                    if (mode != null) {
                        val parsed = MessageParser.parse(message.content, mode)
                        val markdown = renderAssistant(parsed, session)
                        if (markdown.isNotBlank()) {
                            messageObjects += buildJsonObject {
                                put("id", message.id)
                                put("role", "assistant")
                                put("createdAt", SyncTime.iso(messageMs))
                                put("markdown", markdown)
                            }
                        }
                    }
                }
            }
        }
        val noteObjects = notes
            .filter { it.sessionId == session.id }
            .filter { it.title.isNotBlank() && it.content.isNotBlank() }
            .map { buildJsonObject { put("title", it.title.trim()); put("content", it.content.trim()) } }
        return buildJsonObject {
            put("schemaVersion", SCHEMA_VERSION)
            put("id", canonicalId(session.id))
            put("sourcePlatform", "android")
            put("sourceSessionId", session.id)
            put("title", session.title.trim().ifBlank { UNTITLED })
            put("mode", when (session.mode) {
                SessionMode.LEARN -> "learn"
                SessionMode.PRACTICE -> "practice"
            })
            put("createdAt", SyncTime.iso(createdMs))
            put("updatedAt", SyncTime.iso(updatedMs))
            put("messages", buildJsonArray { messageObjects.forEach { add(it) } })
            if (noteObjects.isNotEmpty()) {
                put("notePoints", buildJsonArray { noteObjects.forEach { add(it) } })
            }
        }
    }

    /** 读取 canonical（本地构建或来自桌面/其他安卓设备）。未知字段忽略；版本过高返回 Unsupported。 */
    fun read(payload: JsonElement?): CanonicalReadResult {
        val obj = payload as? JsonObject ?: return CanonicalReadResult.Invalid
        val schema = (obj["schemaVersion"] as? JsonPrimitive)?.takeIf { !it.isString }?.intOrNull
            ?: return CanonicalReadResult.Invalid
        if (schema > SCHEMA_VERSION) return CanonicalReadResult.Unsupported
        if (schema != SCHEMA_VERSION) return CanonicalReadResult.Invalid
        val id = obj.string("id")?.takeIf { it.isNotBlank() } ?: return CanonicalReadResult.Invalid
        val platform = obj.string("sourcePlatform")?.takeIf { it.isNotBlank() } ?: return CanonicalReadResult.Invalid
        val sourceSessionId = obj.string("sourceSessionId") ?: return CanonicalReadResult.Invalid
        val title = obj.string("title")?.trim()?.takeIf { it.isNotEmpty() } ?: UNTITLED
        val mode = when (obj.string("mode")) {
            "learn" -> "learn"
            "practice" -> "practice"
            else -> "unknown"
        }
        val createdMs = SyncTime.parseMillis(obj.string("createdAt")) ?: return CanonicalReadResult.Invalid
        val updatedMs = SyncTime.parseMillis(obj.string("updatedAt")) ?: return CanonicalReadResult.Invalid
        val messageArray = obj["messages"] as? JsonArray ?: return CanonicalReadResult.Invalid
        val messages = ArrayList<CloudMessage>()
        for (element in messageArray) {
            val messageObject = element as? JsonObject ?: continue
            val messageId = messageObject.string("id")?.takeIf { it.isNotBlank() } ?: continue
            val role = messageObject.string("role")
            if (role != "user" && role != "assistant") continue
            val messageCreated = SyncTime.parseMillis(messageObject.string("createdAt")) ?: continue
            val markdown = messageObject.string("markdown") ?: continue
            messages += CloudMessage(
                id = messageId,
                role = role,
                createdAtMs = messageCreated,
                markdown = markdown,
            )
        }
        val notePoints = ArrayList<CloudNotePoint>()
        val noteArray = obj["notePoints"] as? JsonArray
        if (noteArray != null) {
            for (element in noteArray) {
                val noteObject = element as? JsonObject ?: continue
                val title = noteObject.string("title")?.trim().orEmpty()
                val content = noteObject.string("content")?.trim().orEmpty()
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    notePoints += CloudNotePoint(title = title, content = content)
                }
            }
        }
        return CanonicalReadResult.Ok(
            CloudConversation(
                id = id,
                sourcePlatform = platform,
                sourceSessionId = sourceSessionId,
                title = title,
                mode = mode,
                createdAtMs = createdMs,
                updatedAtMs = updatedMs,
                messages = messages,
                notePoints = notePoints,
            ),
        )
    }

    // -----------------------------------------------------------------------
    // 安卓 → canonical 的学习者可见投影
    // -----------------------------------------------------------------------

    private fun renderAssistant(parsed: ParsedMessage, session: Session): String {
        val parts = ArrayList<String>()
        for (segment in parsed.segments) {
            when (segment) {
                is MessageSegment.Markdown -> if (segment.markdown.isNotBlank()) parts += segment.markdown.trim()
                is MessageSegment.QuestionCard -> parts += renderQuestion(segment.question, session)
                is MessageSegment.PlanNotice -> parts += renderPlan(segment.plan)
                is MessageSegment.NotesNotice -> parts += renderNotes(segment.points)
                // 不输出原始 JSON / 未完成内容 / 错误文本。
                is MessageSegment.InvalidBlock -> parts += "（此处有一处结构化内容格式不完整，已省略）"
                is MessageSegment.PendingBlock -> parts += "（此处内容尚未生成完成，已省略）"
            }
        }
        return parts.joinToString("\n\n").trim()
    }

    private fun renderPlan(plan: LearningPlan): String {
        if (plan.steps.isEmpty()) return ""
        val builder = StringBuilder("**学习计划**")
        plan.steps.forEachIndexed { index, step ->
            val status = when (step.status) {
                PlanStatus.DONE -> "已完成"
                PlanStatus.ACTIVE -> "进行中"
                PlanStatus.PENDING -> "待学习"
            }
            builder.append("\n").append(index + 1).append(". [").append(status).append("] ").append(step.title.trim())
        }
        return builder.toString()
    }

    private fun renderNotes(points: List<NotePointInput>): String {
        if (points.isEmpty()) return ""
        val builder = StringBuilder("**本课要点**")
        for (point in points) {
            builder.append("\n- **").append(point.title.trim()).append("**：").append(point.content.trim())
        }
        return builder.toString()
    }

    /**
     * 题卡投影：
     *  - 未作答：只输出题干与选项（绝不输出 answer/reference/explanation）；
     *  - 选择题已作答：你的答案、正误、正确答案、解析；
     *  - 简答题已作答：仅当 AI 已点评（[SessionAnalysis.isShortFeedbackReceived]）后输出参考答案/解析；
     *    等待点评时只显示题干与等待提示。
     */
    private fun renderQuestion(question: LearningQuestion, session: Session): String {
        val builder = StringBuilder()
        builder.append("**题目**\n\n").append(question.prompt.trim())
        if (question.options.isNotEmpty()) {
            builder.append("\n\n")
            question.options.forEachIndexed { index, option ->
                if (index > 0) builder.append("\n")
                builder.append("- ").append(option.id).append(". ").append(option.text.trim())
            }
        }
        val answer = session.answers[question.id]
        if (answer == null) return builder.toString()

        if (question.kind == QuestionKind.SHORT) {
            if (SessionAnalysis.isShortFeedbackReceived(session, answer)) {
                if (question.reference.isNotBlank()) {
                    builder.append("\n\n**参考答案：** ").append(question.reference.trim())
                }
                if (question.explanation.isNotBlank()) {
                    builder.append("\n\n**解析：** ").append(question.explanation.trim())
                }
            } else {
                builder.append("\n\n（简答题已提交，等待 AI 点评；参考答案与解析将在点评后显示。）")
            }
            return builder.toString()
        }

        builder.append("\n\n**你的答案：** ").append(renderSelection(question, answer.selected))
        val correct = when (answer.correct) {
            true -> "正确"
            false -> "错误"
            null -> "未判分"
        }
        builder.append("\n\n**结果：** ").append(correct)
        builder.append("\n\n**正确答案：** ").append(renderSelection(question, question.answer))
        if (question.explanation.isNotBlank()) {
            builder.append("\n\n**解析：** ").append(question.explanation.trim())
        }
        return builder.toString()
    }

    private fun renderSelection(question: LearningQuestion, ids: List<String>): String {
        if (ids.isEmpty()) return "（未选择）"
        val byId = question.options.associateBy { it.id }
        return ids.joinToString("；") { id ->
            byId[id]?.let { option -> "$id. ${option.text.trim()}" } ?: id
        }
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

    private const val UNTITLED = "未命名会话"
}
