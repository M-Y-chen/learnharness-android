# 理阶基础题库 v1 · 题目文件规范

> 机器可读输出为 JSON；本文件与 `03-QUALITY-AND-VALIDATION.md` 是写手/验证者/负责人的共同契约。  
> 默认口径：每知识点 3 题（`01` 基础单选、`02` 标准单选、`03` 标准简答）；允许追加题，但须遵守同样格式与验证。

## 1. 文件布局

每个工作区（一个学段-星系）内：

```text
<stage>/<cluster>/
  README.md                       # 本工作区任务、知识点清单、子代理分工
  points/<pointId>.md             # 只读参考：该知识点的简介、卡片正文、别名等
  bank/
    points/<pointId>.json         # 写手产出：每个知识点一个文件（权威数据）
    <clusterId>.json              # 负责人用校验器生成：本工作区汇总
  reports/
    VALIDATION.md                 # 校验器生成的报告
    verification/<pointId>.md     # 独立验证记录
    SUMMARY.md                    # 负责人交接总结
    ISSUES.md                     # 可选：遗留问题
```

- `bank/points/` 下一个知识点恰好一个 JSON；不要用别的文件名。
- 不要手写 `bank/<clusterId>.json`；运行校验器 `--write-cluster` 生成。  
- 所有 JSON 使用 UTF-8、合法 JSON（无注释、无尾随逗号）；建议 2 空格缩进。
- 题目与解析可以使用 Markdown/LaTeX；JSON 中反斜杠要正确转义（例如 `\\frac` 表示 `\frac`）。

## 2. 知识点文件（`bank/points/<pointId>.json`）

顶层字段：

| 字段 | 类型 | 要求 |
|---|---|---|
| `schemaVersion` | number | 固定 `1` |
| `bankVersion` | string | 固定 `"v1"` |
| `stageId` | string | 必须是 `junior` / `senior` / `university` / `vocational`，与所在目录一致 |
| `clusterId` | string | 与本工作区目录名一致（如 `junior-math`） |
| `pointId` | string | 必须等于 `_shared/reference` 里本知识点的 id，也与文件名一致 |
| `topic` | string | 必须与该知识点在内容 v3 中的 `title` 完全一致 |
| `generatedAt` | string | 生成日期，建议 `YYYY-MM-DD`（如 `2027-01-01`） |
| `questions` | array | 题目数组；至少包含基线 3 题，可追加题 |

题目对象字段：

| 字段 | 类型 | 要求 |
|---|---|---|
| `id` | string | 全局唯一；格式 `qb-v1-<pointId>-NN`，NN 从 `01` 起两位数字（`01`、`02`、`03`…） |
| `kind` | string | `single`（单选）、`multi`（多选）或 `short`（简答） |
| `difficulty` | string | `basic`（基础）、`standard`（标准）或 `challenge`（挑战） |
| `prompt` | string | 题干，非空；可含 Markdown/LaTeX；不得泄露答案 |
| `options` | array | 选择题：恰好 4 个选项，id 必须依次为 `A`、`B`、`C`、`D`，text 非空；简答题必须为 `[]` |
| `answer` | array | 单选恰好 1 个选项 id；多选 2–3 个（不重复、且属于 options）；简答必须为 `[]` |
| `reference` | string | 简答题必填：参考答案 + 评分要点；选择题必须为空字符串 `""` |
| `explanation` | string | 解析，非空；须与 `answer`/`reference` 一致，说明正确理由，选择题还要解释主要干扰项错因 |
| `tags` | array | 可选；字符串数组，如 `["消元法"]`，用于检索 |
| `source` | string | 必填，非空；默认 `"原创"`；如为改编请写 `"原创改编"` |

> 题目对象不重复写 `pointId/topic/stageId/clusterId`：归属由顶层文件元数据确定。后续 App 接入时会由程序补齐。

### 2.1 基线三题（必需）

| id 后缀 | kind | difficulty | 说明 |
|---|---|---|---|
| `01` | `single` | `basic` | 基础单选：直接回忆/单步理解；考查核心概念或最基础技能 |
| `02` | `single` | `standard` | 标准单选：理解与应用，1–2 步推理；可设置更有迷惑性但公平的干扰项 |
| `03` | `short` | `standard` | 标准简答：要求写出关键步骤/解释/判断；`reference` 给出参考答案与评分要点 |

- 允许追加 `04` 及以后题目（如多选、挑战题、额外应用题）；**不得用追加题替换 01/02/03**，除非用户明确要求调整。追加题同样必须通过校验与独立验证。
- 校验器会核对 01/02/03 的题型和难度与上表一致。
- 若无特别说明，追加题也写在同一个知识点文件的 `questions` 里。

### 2.2 选项与答案规则

- `single`：4 个选项，`answer` 恰好 1 个；每题只有一个正确选项；其余 3 个必须是确实错误的干扰项（不能有“也算对”的表述/歧义）。
- `multi`（仅追加题，可选）：4 个选项，`answer` 为 2–3 个选项 id；题干要明确“多选/正确的有（多选）”，避免让学习者误以为是单选。
- `short`：`options: []`、`answer: []`；`reference` 非空，包含完整参考答案与可操作的评分要点；`explanation` 给出主要推导/理由。
- 选项文本不得重复（去除首尾空白后比较）；选项 id 顺序固定 A–D。
- 正确答案位置要打散：同一星系内单选正确答案 A/B/C/D 分布尽量均衡；避免连续多题同一字母或整组明显偏向某一项。
- 不要使用“以上都对”“以上都不对”“A 和 B 都对”等依赖组合的选项（除非题目确有需要且不会造成歧义；默认禁用）。

### 2.3 题型与难度示例（仅示意格式，不是正式题目）

```json
{
  "schemaVersion": 1,
  "bankVersion": "v1",
  "stageId": "junior",
  "clusterId": "junior-math",
  "pointId": "junior-math-linear-system",
  "topic": "二元一次方程组",
  "generatedAt": "2027-01-01",
  "questions": [
    {
      "id": "qb-v1-junior-math-linear-system-01",
      "kind": "single",
      "difficulty": "basic",
      "prompt": "下列选项中，哪一组是方程组…的解？",
      "options": [
        {"id": "A", "text": "…"},
        {"id": "B", "text": "…"},
        {"id": "C", "text": "…"},
        {"id": "D", "text": "…"}
      ],
      "answer": ["B"],
      "reference": "",
      "explanation": "正确答案：B。将各组数值代入两个方程…",
      "tags": ["二元一次方程组", "方程组的解"],
      "source": "原创"
    },
    {
      "id": "qb-v1-junior-math-linear-system-03",
      "kind": "short",
      "difficulty": "standard",
      "prompt": "用加减消元法解方程组…，写出主要步骤。",
      "options": [],
      "answer": [],
      "reference": "参考答案：…。评分要点：①正确消元；②求出一个未知数；③回代求另一个未知数；④写出解并检验。",
      "explanation": "正确思路是…；常见错误是…",
      "tags": ["加减消元"],
      "source": "原创"
    }
  ]
}
```

（上面示例省略了 `-02`，实际文件必须包含 `-01`、`-02`、`-03` 三道基线题。）

## 3. 汇总文件（`bank/<clusterId>.json`）

由负责人运行：

```powershell
node ../../_shared/tools/validate-bank.mjs . --write-report --write-cluster
```

在**本工作区目录**执行。校验无 error 时生成：

```json
{
  "schemaVersion": 1,
  "bankVersion": "v1",
  "stageId": "junior",
  "clusterId": "junior-math",
  "clusterTitle": "数学",
  "generatedAt": "2027-01-01",
  "points": [
    { "...": "把 bank/points/<pointId>.json 的对象按知识点顺序放入" }
  ]
}
```

- `points` 数组按种子内容顺序排列；每个元素就是该知识点的完整文件对象。
- 汇总文件只由校验器生成；如需改动题目，改 `bank/points/` 后重新运行。
- 后续全局合并会以各工作区的 `bank/points/*.json` 为权威来源；汇总文件方便查看与交接。

## 4. 内容与公式规范

### 4.1 语言与风格

- 使用简体中文；语言准确、简洁、面向学习者；避免口语化歧义和双关。
- 题干自包含：不依赖“上文”“如上图”或外部资料；不使用图片、二维码、超链接。
- 题干不得暗示答案；选项不出现“以上都对/都不对”（见 2.2）；避免“以下哪项不正确”这类否定题（确有必要时须加粗“不正确”并保持选项清晰，默认少用）。
- 不抄教材、练习册、考试原题或网络题目；可以原创或充分改写通用知识点；`source` 默认 `"原创"`。
- 不编造数据、文献、人物或链接；模拟情境要合理；避免广告、品牌、个人隐私、争议性话题。
- 若为职业教育情境题，情境要符合常见岗位实际；涉及安全/医疗/电气等内容必须准确、审慎，避免危险操作建议。

### 4.2 公式（LaTeX / Markdown）

- 行内公式用 `$...$`；独立公式用 `$$...$$`（与 App 现有约定一致）。**不要使用 `§...§`、`\\(...\\)` 或 `\\[...\\]`。**
- 只用常见 LaTeX 命令（`\frac`、`\sqrt`、`^`、`_`、`\times`、`\div`、`\le`、`\ge`、`\neq`、`\pi`、`\angle`、`\triangle`、`\sin`、`\cos`、`\log` 等）；LaTeX 命令与 `$` 之间保持合理空格。
- 单位、符号、有效数字、角度/弧度、概率记号等要前后一致；题干和解析使用同一套记号。
- 如果内容不需要公式，不要为了“看起来高级”硬加 LaTeX。
- 金额符号用“美元/元”等文字表达，避免与数学 `$` 定界符混淆；如果必须用美元符号，请转义 `\$`。
- Markdown 可用加粗、列表、行内代码；避免在 `prompt`/`options` 中放围栏代码块；不要把 `lh-question` 协议围栏写进任何字段。
- JSON 转义：`\frac` 写成 `\\frac`；换行可用 `\n`；`$$` 不用额外转义 `$`。

### 4.3 难度口径（与 App 一致）

- `basic`（基础）：直接回忆与单步理解；干扰项明显但不荒谬。
- `standard`（标准）：理解与应用，1–2 步推理；干扰项具有迷惑性但要公平可解。
- `challenge`（挑战，仅追加题可选）：多步应用/迁移、易混概念辨别；干扰项更有迷惑性但仍可解。

每个知识点基线：1 道 `basic` 单选 + 1 道 `standard` 单选 + 1 道 `standard` 简答。可以追加 `challenge` 或 `multi`，但不要为了“难”牺牲准确性与公平性。

### 4.4 解析与参考答案

- 选择题 `explanation` 必须以明确结论开头（如“正确答案：B。”），再给出关键推导/判断；至少解释一个主要干扰项为什么错。
- 简答题 `reference` 给出可对照的参考答案与评分要点（分点）；`explanation` 解释主要思路/易错点。
- 解析不要只重复答案，也不要引入与题干无关的新知识；若引用知识卡外的必要背景，须准确且在本知识点范围内。

## 5. 值域与检查速查

- `stageId` ∈ {`junior`,`senior`,`university`,`vocational`}
- `clusterId` = 本工作区目录名（如 `junior-math`、`uni-economics`、`voc-economics`）
- `kind` ∈ {`single`,`multi`,`short`}
- `difficulty` ∈ {`basic`,`standard`,`challenge`}（题库不写 `adaptive`）
- 选项 id 固定 `A`、`B`、`C`、`D`；单选答案 1 个、多选答案 2–3 个、简答答案空数组。
- 题干、选项、解析禁止出现 `lh-question` 协议围栏、`§`、`TODO`、`待补充`、`PLACEHOLDER` 等占位内容（校验器会拦截部分，最终以人工/验证者核对为准）。
- 每个知识点最少 3 题；整个工作区所有题目 id 唯一，题干不得重复。

## 6. 常见不合格示例（会在验证/校验阶段被退回）

- 题干是“下列说法正确的是”，但两个选项都成立 → 答案不唯一。
- 干扰项其实也正确，或需要额外假设才能排除 → 歧义。
- 用“以上都对/都不对”凑选项；选项文本重复或只差一个标点。
- 计算题答案算错、单位漏写、近似值与精确值混用。
- 简答题没有参考答案/评分要点，或解析与答案矛盾。
- 公式 command 未转义、`$` 不成对、使用 `§` 或 `\\(...\\)`。
- 题干/选项/解析中泄漏答案或解析内容。
- 复制教材/考试原题；或题目超出本知识点/学段范围。
- 一道题写成多道题、或使用其他知识点的题冒充本知识点。

> 遇到校验器报错时，先修正题目文件；**不要修改校验器或 `_shared` 规则**。若规则与内容确有冲突，记录到 `reports/ISSUES.md` 并报告负责人/用户。
