package com.mychen.learnharness.domain.protocol

import com.mychen.learnharness.data.model.LearningPlan
import com.mychen.learnharness.data.model.LearningQuestion
import com.mychen.learnharness.data.model.NotePointInput
import com.mychen.learnharness.data.model.PlanStatus
import com.mychen.learnharness.data.model.PlanStep
import com.mychen.learnharness.data.model.QuestionKind
import com.mychen.learnharness.data.model.QuestionOption
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/*
 * 协议 JSON 的严格校验 + 容错解析。
 *
 * 原则：
 *  - 必需字段缺失 / 类型不对 / 取值不合法 → 整个块无效（调用方降级为代码块展示）。
 *  - 额外字段忽略；JSON 前后夹带的少量说明文字会被剥离后重试。
 *  - 绝不因为模型输出不规范而抛异常。
 */

internal val ProtocolJson: Json = Json {
    isLenient = true
    ignoreUnknownKeys = true
}

/** 宽松取值：字符串原样返回，数字/布尔返回其文本；null/对象/数组返回 null。用于 id。 */
internal fun JsonElement?.lenientId(): String? {
    if (this == null || this is JsonNull) return null
    val primitive = this as? JsonPrimitive ?: return null
    return primitive.content
}

/** 严格取值：只接受 JSON 字符串；用于 title/prompt/content 等文本字段。 */
internal fun JsonElement?.strictText(): String? {
    if (this == null || this is JsonNull) return null
    val primitive = this as? JsonPrimitive ?: return null
    return if (primitive.isString) primitive.content else null
}

internal fun parseJsonObjectCandidate(text: String): JsonObject? =
    runCatching { ProtocolJson.parseToJsonElement(text) as? JsonObject }.getOrNull()

/** 解析协议块内的 JSON 对象；容忍 BOM、首尾空白与夹带的说明文字。 */
internal fun parseJsonObject(content: String): JsonObject? {
    val cleaned = content.trim().removePrefix("\uFEFF").trim()
    if (cleaned.isEmpty()) return null
    parseJsonObjectCandidate(cleaned)?.let { return it }
    val start = cleaned.indexOf('{')
    val end = cleaned.lastIndexOf('}')
    if (start >= 0 && end > start) {
        return parseJsonObjectCandidate(cleaned.substring(start, end + 1))
    }
    return null
}

/** 把无效块原文包成 Markdown 代码块，围栏长度自动避开原文中已有的反引号串。 */
fun wrapAsCodeBlock(raw: String): String {
    val content = raw.trimEnd('\n', '\r')
    val longest = Regex("`+").findAll(content).maxOfOrNull { it.value.length } ?: 0
    val fence = "`".repeat(maxOf(3, longest + 1))
    return "$fence\n$content\n$fence"
}

/** lh-plan 校验。steps 非空、id 唯一、status 合法且最多一个 active。 */
object PlanParser {
    const val MAX_STEPS = 50

    fun parse(content: String): LearningPlan? {
        val obj = parseJsonObject(content) ?: return null
        val array = obj["steps"] as? JsonArray ?: return null
        if (array.isEmpty() || array.size > MAX_STEPS) return null
        val steps = ArrayList<PlanStep>(array.size)
        for (element in array) {
            val item = element as? JsonObject ?: return null
            val id = item["id"].lenientId()?.trim().orEmpty()
            if (id.isEmpty()) return null
            val title = item["title"].strictText()?.trim().orEmpty()
            if (title.isEmpty()) return null
            val statusElement = item["status"]
            val status = if (statusElement == null || statusElement is JsonNull) {
                PlanStatus.PENDING
            } else {
                when (statusElement.strictText()?.trim()?.lowercase()) {
                    "pending" -> PlanStatus.PENDING
                    "active" -> PlanStatus.ACTIVE
                    "done" -> PlanStatus.DONE
                    else -> return null
                }
            }
            steps += PlanStep(id = id, title = title, status = status)
        }
        if (steps.map { it.id }.toSet().size != steps.size) return null
        if (steps.count { it.status == PlanStatus.ACTIVE } > 1) return null
        return LearningPlan(steps)
    }
}

/**
 * lh-question 校验。
 *  - single：answer 恰一个且属于 options；
 *  - multi：answer 至少一个且都在 options 中；
 *  - short：reference 必填（options/answer 可为空）。
 */
object QuestionParser {
    fun parse(content: String): LearningQuestion? {
        val obj = parseJsonObject(content) ?: return null
        val id = obj["id"].lenientId()?.trim().orEmpty()
        if (id.isEmpty()) return null
        val kind = when (obj["kind"].strictText()?.trim()?.lowercase()) {
            "single" -> QuestionKind.SINGLE
            "multi" -> QuestionKind.MULTI
            "short" -> QuestionKind.SHORT
            else -> return null
        }
        val prompt = obj["prompt"].strictText()?.trim().orEmpty()
        if (prompt.isEmpty()) return null

        val options: List<QuestionOption> = if (kind == QuestionKind.SHORT) {
            emptyList()
        } else {
            val array = obj["options"] as? JsonArray ?: return null
            if (array.size < 2) return null
            val parsed = ArrayList<QuestionOption>(array.size)
            for (element in array) {
                val option = element as? JsonObject ?: return null
                val optionId = option["id"].lenientId()?.trim().orEmpty()
                val optionText = option["text"].strictText()?.trim().orEmpty()
                if (optionId.isEmpty() || optionText.isEmpty()) return null
                parsed += QuestionOption(id = optionId, text = optionText)
            }
            if (parsed.map { it.id }.toSet().size != parsed.size) return null
            parsed
        }

        val optionIds = options.map { it.id }.toSet()
        val answer: List<String> = when (kind) {
            QuestionKind.SINGLE -> {
                val array = obj["answer"] as? JsonArray ?: return null
                if (array.size != 1) return null
                val value = array[0].lenientId()?.trim() ?: return null
                if (value !in optionIds) return null
                listOf(value)
            }

            QuestionKind.MULTI -> {
                val array = obj["answer"] as? JsonArray ?: return null
                if (array.isEmpty()) return null
                val values = ArrayList<String>(array.size)
                for (element in array) {
                    val value = element.lenientId()?.trim() ?: return null
                    if (value !in optionIds) return null
                    values += value
                }
                values.distinct()
            }

            QuestionKind.SHORT -> emptyList()
        }

        val reference = obj["reference"].strictText()?.trim().orEmpty()
        if (kind == QuestionKind.SHORT && reference.isEmpty()) return null
        val explanation = obj["explanation"].strictText()?.trim().orEmpty()
        val topic = obj["topic"].strictText()?.trim().orEmpty()

        return LearningQuestion(
            id = id,
            kind = kind,
            prompt = prompt,
            options = options,
            answer = answer,
            reference = reference,
            explanation = explanation,
            topic = topic,
        )
    }
}

/** lh-notes 校验：points 非空；每条 title、content 必填；id 可选。 */
object NotesParser {
    const val MAX_POINTS = 60

    fun parse(content: String): List<NotePointInput>? {
        val obj = parseJsonObject(content) ?: return null
        val array = obj["points"] as? JsonArray ?: return null
        if (array.isEmpty() || array.size > MAX_POINTS) return null
        val points = ArrayList<NotePointInput>(array.size)
        for (element in array) {
            val item = element as? JsonObject ?: return null
            val title = item["title"].strictText()?.trim().orEmpty()
            if (title.isEmpty()) return null
            val body = item["content"].strictText()?.trim().orEmpty()
            if (body.isEmpty()) return null
            val id = item["id"].lenientId()?.trim()?.takeIf { it.isNotEmpty() }
            points += NotePointInput(id = id, title = title, content = body)
        }
        return points
    }
}
