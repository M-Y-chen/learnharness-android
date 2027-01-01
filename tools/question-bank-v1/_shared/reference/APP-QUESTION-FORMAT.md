# 参考：App 题卡格式与用途（只读）

> 来源：安卓 App 仓库 `F:\Study\learnharness-android` 的现有题卡协议与数据模型（2027-01-01 快照）。  
> 本文件帮助题库写手/验证者理解题库将来接入的目标格式；**题库 v1 的输出格式以 `02-QUESTION-SPEC.md` 为准**，比 App 会话题卡多一层知识点元数据。接入时由 App 侧程序映射。

## 1. App 当前题卡协议（`lh-question`）

AI 在对话中输出围栏代码块 `lh-question`，块内是 JSON；App 用 `QuestionParser` 解析，校验通过后渲染成题卡。字段：

```json
{
  "id": "q1",
  "kind": "single",
  "prompt": "题干，可用 Markdown",
  "options": [{"id": "A", "text": "选项内容"}, {"id": "B", "text": "选项内容"}],
  "answer": ["A"],
  "reference": "",
  "explanation": "解析，可用 Markdown",
  "topic": "知识点"
}
```

App 的解析/校验规则（`ProtocolValidators.QuestionParser`）：

- `id`：非空字符串（会话内唯一、递增 q1、q2……；题库里由 App 接入时重映射，不要求与 `qb-v1-...` 相同）。
- `kind`：`single`、`multi`、`short` 三者之一。
- `prompt`：非空字符串。
- `options`：选择题（single/multi）至少 2 个选项，选项 `id` 与 `text` 均非空，`id` 不重复；简答题不读取 options（题库规范要求写 `[]`）。
- `answer`：
  - `single`：恰好 1 个选项 id，且存在于 options；
  - `multi`：至少 1 个选项 id，全部存在于 options；
  - `short`：不读取（题库规范要求写 `[]`）。
- `reference`：仅简答题必填（非空）；选择题可为空。
- `explanation`：可选字符串，非空时展示解析。
- `topic`：可选字符串，通常为知识点标题。
- 题卡、学习计划、知识要点由 App 原生卡片展示；无效协议块会降级显示，因此协议必须合法。

**题库 v1 的默认单选/多选均使用 4 个选项 A–D，比 App 最低要求（≥2）更严格**，以便统一质量与答案分布。

## 2. App 数据模型 `LearningQuestion`

```kotlin
data class LearningQuestion(
    val id: String,
    val kind: QuestionKind,       // single / multi / short
    val prompt: String,
    val options: List<QuestionOption> = emptyList(),
    val answer: List<String> = emptyList(),   // 选择题正确选项 id；简答为空
    val reference: String = "",   // 简答参考答案
    val explanation: String = "", // 解析
    val topic: String = "",
)
```

- `QuestionOption(id: String, text: String)`。
- 作答前 App 不展示 `answer`、`reference`、`explanation`；作答后显示正确答案、解析与参考答案。
- 主观题（short）由 AI 点评；题库中的 `reference` 将作为评分/参考答案依据。

## 3. 难度口径（`Difficulty`）

App 的难度枚举含 `ADAPTIVE`（自适应，仅用于会话策略）、`BASIC`、`STANDARD`、`CHALLENGE`。题目本身使用后三者，与题库 v1 的 `difficulty` 对齐：

| 题库值 | App 标签 | App 对难度的说明 |
|---|---|---|
| `basic` | 基础 | 直接回忆与单步理解；干扰项明显但不荒谬。 |
| `standard` | 标准 | 理解与应用，1–2 步推理；干扰项有迷惑性但公平可解。 |
| `challenge` | 挑战 | 多步应用/迁移、易混概念辨别；干扰项更具迷惑性但仍公平可解。 |

题库 v1 基线：每点 `basic` 单选 1 + `standard` 单选 1 + `standard` 简答 1；`challenge`/`multi` 只作为可选追加题。

## 4. 题卡在 App 中的使用场景

- **学习模式（learn）**：摸底、每步讲解后的检查题、阶段练习；题卡一次一道，作答后点评再继续。
- **练习模式（practice）**：按主题/参考要点出题，一次一道，目标题量可配置；有难度档位。
- **复习模式（review）**：围绕一个复习知识点出题并自评，目标题量/难度可配置；用于 FSRS 排期。
- 目前题目由当前所选模型**实时生成**（DeepSeek / 免费体验代理 / 自备模型）；尚未接入预置题库。

## 5. 为什么需要题库（背景）

- 实测/反馈：模型出题（即使简单内容）可能在输出/思考中出现错误、事后在思考中纠正；这会带来不好的体验，也影响题目可信度。
- 1.9.5 已计划在提示词上增加“内部先求解、自检、再出题”，并默认收起流式思考；但提示词不能保证 100% 正确，也不能替代高质量的固定内容。
- 因此后续方向是：**对 128 个种子知识点建立经人工/独立验证的题库**；练习/复习可优先使用题库，AI 负责开放主题与个性化补充。题库的答案/解析必须预先核验，不能把草稿或“题目可能有误”的提示暴露给学习者。
- 本任务只做**内容**（题目、答案、解析、验证记录）；App 接入、数据库、抽题策略与发布由 1.9.5 开发对话在之后统一处理。

## 6. 题库与 App 题卡的字段对应（后续接入参考）

| 题库 v1 字段 | App `LearningQuestion` / 会话题卡 | 说明 |
|---|---|---|
| `id`（`qb-v1-...`） | 会话内重映射为 `q1`、`q2`… 或保留题库 id 作为来源 id | 题库 id 是稳定来源标识；接入层处理。 |
| `kind` | 同名 | `single` / `multi` / `short` |
| `prompt` | `prompt` | 支持 Markdown/LaTeX |
| `options` | `options` | 题库要求 A–D 四个；App 接受 ≥2 |
| `answer` | `answer` | 单选 1 个；多选 2–3 个；简答 [] |
| `reference` | `reference` | 简答必填；选择题为空串 |
| `explanation` | `explanation` | 解析 |
| top-level `topic` / `pointId` | `topic` / 来源元数据 | 题库顶层有；接入时补到每道题或保存来源。 |
| `difficulty` | 出题难度/题卡元数据 | App 题卡协议本身无 difficulty 字段，接入层可映射为出题配置/题库检索。 |
| `stageId`/`clusterId`/`pointId` | 来源/知识点筛选 | 供题库检索/按知识点抽题；App 现有题卡 schema 无这些字段。 |

> 题库输出**不要**包含 `lh-question` 围栏或额外协议块；它只是题目数据，接入时由程序生成 App 所需结构。
