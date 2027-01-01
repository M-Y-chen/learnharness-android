# 初中全科扩展题库（jext-1.0）写作与验证指南

> 本文件是 `junior/extension/` 扩展包的团队契约，优先级高于一般写作习惯；若与 `_shared/02-QUESTION-SPEC.md` 不一致，以本文件为准（扩展包独立于 v1 共享校验器）。

## 1. 目标与范围

- 在 v1 种子题库（8 个初中工作区、35 个知识点、105 题）之外，建立一套独立、可合并的初中全科扩展题库。
- 覆盖 15 个分类：语文、数学、英语、道德与法治、历史、地理、物理、化学、生物、信息科技、科学、体育与健康、艺术、劳动、综合实践。
- 分类、知识点 ID 与标题以 `taxonomy-plan.json` 为唯一合同。每个知识点必须有 1 份范围元数据（`taxonomy/points/<pointId>.json`）和 1 个题库文件（`bank/points/<pointId>.json`）。
- 每个知识点 5 题：`01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 challenge`（`single` 或 `short` 均可）。
- 面向初中生和中考复习：题目要有中考常见题型意识（材料分析、情境应用、实验探究、综合计算、读写任务），但不得超出初中课程范围。

## 2. 目录与写入边界

```text
junior/
  TAXONOMY.md
  extension/
    README.md
    AUTHORING-GUIDE.md
    taxonomy-plan.json
    taxonomy.json                      # 由 tools/build-taxonomy.mjs 生成
    taxonomy/points/<pointId>.json     # 写手产出：范围元数据
    points/<pointId>.md                # 由 build-taxonomy.mjs 生成的范围卡
    tools/build-taxonomy.mjs
    tools/validate-extension.mjs
    bank/points/<pointId>.json         # 写手产出：5 题
    bank/<categoryId>.json             # 校验器生成
    bank/junior-extension.json         # 校验器生成
    reports/VALIDATION.md
    reports/verification/<pointId>.md  # 独立验证者写
    reports/SUMMARY.md
```

- 写手只写自己任务中列出的 `taxonomy/points/<pointId>.json` 与 `bank/points/<pointId>.json`；不要修改 `taxonomy-plan.json`、`taxonomy.json`、`points/`、其他写手的文件、v1 工作区、`_shared/` 或 App 仓库。
- 验证者只写 `reports/verification/<pointId>.md`；不得修改 `bank/`、范围卡、元数据或其他文件。
- 不运行 Android 构建、不部署、不修改 App/数据库、不执行 git。

## 3. 知识点元数据格式

`taxonomy/points/<pointId>.json` 示例（字段必须齐全）：

```json
{
  "id": "jext-chinese-pronunciation",
  "categoryId": "jext-chinese",
  "title": "字音字形与书写规范",
  "level": "basic",
  "recommended": true,
  "aliases": ["字音", "字形", "错别字"],
  "summary": "一句话说明本知识点考什么。",
  "v1Links": [],
  "scope": "用完整句列出本知识点的考查范围：……；……；……。",
  "keyPoints": [
    "要点一（可独立出题/评分）",
    "要点二",
    "要点三",
    "要点四"
  ],
  "avoid": "明确不考的内容或容易超纲、争议、依赖外部材料的部分。"
}
```

要求：

- `id`、`categoryId`、`title` 必须与 `taxonomy-plan.json` 完全一致。
- `level` 取 `basic` 或 `advanced`；`recommended` 为布尔值。
- `aliases` 2–6 个，含常见别名/检索词。
- `summary` 一句话简介；`scope` 写清知识与能力范围；`keyPoints` 4–6 条，是出题与评分的直接依据；`avoid` 写明边界。
- `v1Links` 可写本学科相关 v1 知识点 ID（必须真实存在），没有则写 `[]`。
- 元数据不得出现 TODO、待补充、外部链接、图片或“待定”。

## 4. 题库文件格式

顶层对象：

```json
{
  "schemaVersion": 1,
  "bankVersion": "v1-ext",
  "stageId": "junior",
  "categoryId": "jext-chinese",
  "categoryTitle": "语文",
  "pointId": "jext-chinese-pronunciation",
  "topic": "字音字形与书写规范",
  "generatedAt": "2027-01-01",
  "questions": [ ... ]
}
```

- `categoryId`/`categoryTitle`/`pointId`/`topic` 必须与 `taxonomy-plan.json` 完全一致；`topic` 等于 `title`。
- 题目 ID：`qb-v1-<pointId>-NN`，NN 从 `01` 开始两位数字。
- 题目对象字段：`id`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`、`tags`、`source`。
- `source` 固定为 `"原创"`；`tags` 为非空字符串数组，2–5 个为宜。
- 不得增加题目归属字段（如 `pointId`/`topic`），顶层元数据已说明归属。

### 4.1 每题类型与难度（强制）

| 后缀 | kind | difficulty | 要求 |
|---|---|---|---|
| `01` | `single` | `basic` | 基础单选：直接回忆/单步理解，4 个选项 A–D，1 个正确项 |
| `02` | `single` | `standard` | 标准单选：理解与应用，1–2 步推理，干扰项有迷惑性但可排除 |
| `03` | `short` | `standard` | 标准简答：`options: []`、`answer: []`，参考答案 + 可操作评分要点 |
| `04` | `multi` | `standard` | 标准多选：题干明确“（多选）”；4 个选项，2–3 个正确项 |
| `05` | `single` 或 `short` | `challenge` | 挑战题：中考情境/综合应用/多步推理；选择型按 A–D 规则，简答型按简答规则 |

允许在 `05` 之后追加 `06` 及以后题目（须同样合规），但本扩展包核心交付是 01–05。不得删减或替换 01–05。

### 4.2 选项与答案

- 单选 / 多选 / 挑战选择型：`options` 必须恰好为 A、B、C、D 四项，`text` 非空且不重复；单选 `answer` 恰好 1 项；多选 `answer` 2–3 项且不重复。
- 简答：`options: []`、`answer: []`、`reference` 非空；`reference` 必须以“参考答案：”开头，含“评分要点：”（可分点给分、说明等价表述）。
- 选择题 `reference` 必须为空字符串 `""`。
- 不要使用“以上都对/以上都不对/A 和 B 都对”等组合项或依赖组合的选项。
- 题干不得暗示答案；不得出现“正确答案是”等泄露解析的句子。
- 尽量使用正向设问；确需否定设问时，须清晰、无歧义，并规范使用“不正确/错误”等词（不要用多个否定叠加）。

### 4.3 解析

- 单选解析必须以“正确答案：X。”开头（X 为实际答案字母）；多选解析必须以“正确答案：AB。”形式开头（按字母顺序拼写实际答案）；解析要与答案一致，说明正确理由，并解释至少一个主要干扰项错因。
- 简答 `explanation` 可用“思路：……；易错点：……”组织，与参考答案一致，不引入题外新知识。
- 解析要能让学习者独立理解，不要只复述答案。

## 5. 答案分布指令（必须执行）

为避免同一分类答案明显偏向某一字母，按每个分类内知识点顺序（`taxonomy-plan.json` 中从 1 开始）取模：

- `01` 单选答案字母：`["A", "C", "B", "D"][(n - 1) % 4]`
- `02` 单选答案字母：`["B", "D", "A", "C"][(n - 1) % 4]`
- `04` 多选答案组合：`["AB", "ACD", "BC", "BCD", "AD", "CD", "ABC", "BD", "ABD", "AC"][(n - 1) % 10]`（答案数组按字母顺序）
- 若 `05` 写为 `single`，答案字母：`["C", "A", "D", "B"][(n - 1) % 4]`；若写为 `short`，不受此限。

同一知识点的 01、02 以及（若为单选的）05 正确答案字母必须互不相同；如果按上述公式无法做到（不会发生在本计划中），以公式为准并保证同点不重复。正确选项位置必须与上述目标一致；干扰项要围绕常见错因设计。若写手因内容需要认为目标字母不合适，可在不破坏整组均衡的前提下微调，但须在回报中说明；最终以校验器/负责人统计为准。

## 6. 内容质量红线

1. **原创**：所有题目、阅读材料、情境、选项、解析必须原创或充分改写；不得复制教材、教辅、考试真题、网络题库或他人作品。语文现代文阅读材料、英语完形/阅读材料必须自己写；古诗文引用只用公版经典且题目原创。
2. **正确且唯一**：先独立求解/推导/核对，再落成题目；单选只有一个正确项，多选答案完整无争议，简答参考答案与评分要点可操作。计算题实际核算（可用 Node/Python/计算器逻辑复核），科学事实、历史年代、法律常识、地理数据、公式单位必须准确。
3. **难度与范围**：01 基础、02 标准、03 标准、04 标准、05 挑战；挑战题要以多步推理、材料分析、综合应用体现，不是偏题怪题或超纲知识。只考元数据 `scope`/`keyPoints` 及初中范围。
4. **自包含、无图**：题干不依赖外部图片、地图、表格附件、网页或“如图”；需要数据/材料时，直接写在题干里。可以使用 Markdown 表格、行内代码和数学公式。不使用外部图片、二维码、网址、品牌、真实个人隐私。
5. **学科审慎**：
   - 语文：字词读音以现代汉语规范词典/通用规范为准；古诗文不考偏僻异体字；名著题只考课标推荐范围且题干给足信息。
   - 数学：几何题必须用文字给出全部条件（不得依赖图）；答案唯一；函数/方程题注意定义域与实际意义；公式正确转义。
   - 英语：使用规范、自然的英语；阅读/完形材料原创；答案必须能从题面信息推出；避免文化刻板印象和商业品牌。
   - 道德与法治：使用规范法治术语，价值导向正确，避免争议性话题、具体法律意见和真实案例隐私；不考未成熟的时事细节。
   - 历史：年代、人物、事件、因果表述准确；以主流教材共识为准；不考争议评价、野史和需要死记的超纲细节；材料分析题自拟材料。
   - 地理：地图题用文字描述关键位置/经纬度/图例；数据合理并标明单位；不考实时天气、最新行政区划调整等时效信息。
   - 物理/化学/生物：单位、符号、公式、化学式、方程式、生物学术语准确；实验须安全、可行、初中范围；不提供危险操作，不编造实验数据。
   - 信息科技：代码题必须明确语言（Python 3 或伪代码）并按顺序执行，实际运行核对；不提供攻击、绕过、诈骗等危险操作细节；不考具体软硬件型号/实时产品。
   - 体育/艺术/劳动/综合实践：安全、可操作、无医疗夸大；急救题遵循“先求助/呼救、不盲目搬动”等常识；艺术鉴赏不依赖未提供的图片细节。
6. **格式**：JSON 合法，UTF-8、2 空格缩进；公式用 `$...$` / `$$...$$`，不用 `§`、`\\(...\\)` 或 `\\[...\\]`；不要代码围栏、`lh-question`、TODO、待补充、占位符；金额用“元/美元”避免 `$` 冲突。
7. **不暴露内部信息**：题目字段不能出现“这题有误/可能有误/待验证/内部备注”等；验证记录才写核验过程。

## 7. 参考：v1 知识点 ID（可用于 `v1Links`）

- 数学：`junior-math-linear-system`、`junior-math-inverse-proportion`、`junior-math-congruent-triangles`、`math-pythagorean`
- 物理：`junior-physics-density`、`junior-physics-sound`、`junior-physics-series-parallel-circuits`、`physics-newton-first`、`physics-energy-conservation`
- 生物：`junior-biology-cell-structure`、`junior-biology-blood-circulation`、`junior-biology-heredity-dominance`、`biology-photosynthesis`、`biology-cellular-respiration`
- 化学：`junior-chemistry-physical-chemical-change`、`junior-chemistry-solution`、`junior-chemistry-conservation-of-mass`、`chemistry-atomic-structure`、`chemistry-acid-base`
- 地理/天文：`junior-earth-day-night-time-zones`、`junior-earth-weather-climate`、`junior-earth-solar-system`、`earth-moon-phases`、`earth-seasons`、`earth-water-cycle`、`earth-plate-tectonics`
- 信息科技：`junior-tech-internet-ip`、`junior-tech-variable-assignment`、`junior-tech-password-security`
- 经济/学习/天文素养：`junior-economics-budget`、`junior-economics-advertising`、`junior-economics-risk-insurance`、`junior-learning-sleep-memory`、`junior-learning-growth-mindset`、`junior-learning-metacognition`

新学科（语文、英语、道德与法治、历史、科学、体育与健康、艺术、劳动、综合实践）一般写 `[]`；若确实与 v1 有关，可引用上述 ID。

## 8. 验证者协议

- 验证者不得验证自己参与写作的知识点。
- 先盲解：只读范围卡/元数据与题干、选项（简答只读题干），自己写下答案/关键步骤；完成之前不要看 `answer`、`reference`、`explanation`。
- 再对照检查：答案是否一致、唯一性、干扰项错因、解析与答案一致、计算/事实、难度、知识点范围、是否超纲、格式/ID/禁用词/链接等；同时检查元数据 `scope/keyPoints` 是否覆盖、准确、无明显错误。
- 验证记录格式见 v1 `_shared/03-QUALITY-AND-VALIDATION.md`，至少包含：知识点标题与 pointId、验证者、日期 2027-01-01、结论、独立求解摘要（逐题给出答案/要点证据）、对照结果（每题 `verified` 或 `issue+原因+建议`）、修复与复核。
- 发现问题时，只记录并回报负责人，不修改 `bank/` 或元数据；由原作者修复后再次复核并更新记录。

## 9. 校验命令与文件自检

写作过程中只校验自己负责的知识点：

```powershell
node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=id1,id2,id3
```

全部完成后由负责人运行：

```powershell
node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --write-report --write-cluster
```

要求最终 0 error；warning 逐条解释/修复。校验器只查结构与规则，不替代独立验证。

完成回报请写清：状态、写入文件、题数、校验结果、答案分布/自查要点、任何不确定项。不要粘贴整份 JSON。
