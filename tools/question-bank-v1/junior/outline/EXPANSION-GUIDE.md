# 初中知识体系持续补充指南（广度 / 宽度 / 知识点）

> 版本：v1.1 · 日期：2027-01-01（第一轮补充后）  
> 适用：`F:\Study\qingxue-work\question-bank-v1\junior\`  
> 用途：定时任务每次运行的操作手册；只做知识点的盘点、比对与补充。题目为可选项，不是本任务的门槛。

## 1. 目标

持续把初中阶段的知识点做得**更全、更细、更贴近课程标准和中考要求**：

- **广度**：15 个学科分类、17 个方向（初中知识网络）、134 个锚点及其领域/模块是否覆盖完整，是否有整块缺失或明显薄弱；
- **宽度**：每个方向/锚点内部的细考点数量、年级分布、领域分布、难度分布、能力/题型覆盖是否足够；
- **点数**：`jfine-*` 细考点数量持续增长（第一轮后为 1077），并保持每个细点可单独学习、可单独让大模型生成讲解与练习。

**主要补充对象：`junior/outline/` 的 `jfine-*` 细考点（重点卡）。** 题目不是硬性目标：能稳妥搜集/原创就记入候选题池；不能就不做，不影响知识点补充。

## 2. 当前基线（2027-01-01，第一轮补充后）

| 项目 | 数量 | 状态 |
|---|---:|---|
| 分类 / 方向 | 15 类 / 17 方向 | 稳定 |
| 扩展锚点 | 134（`jext-*`） | 稳定；每点 5 题 |
| 扩展题库 | 670 题 | 稳定 |
| v1 种子 | 35 点 / 105 题 | 稳定；不得改 |
| 细考点（`jfine-*`） | 1077（第一轮新增 73） | **可持续补充** |
| 第一阶段关系图 | 169 节点 / 310 边 | 稳定；本任务不改 |
| 当前分类配额余量 | 75 点 | 补充前需按 §5 扩配额；实际数字以 `audit-breadth.mjs` 为准 |
| 单锚点范围 | 4–10 点 | 当前 4–10 点，15 个锚点已达 10 点上限；上限可控制地提高 |

- 节点来源与现有工具：`outline-plan.json`、`fine-points.json`、`outline.json`、`outline/tools/*.mjs`。
- 盘点基线：`reports/BREADTH-AUDIT.md`（运行 `audit-breadth.mjs --write-report` 可刷新）。
- 每次运行记录：`reports/EXPANSION-LOG.md`。
- 候选题池（可选）：`reports/EXPANSION-QUESTIONS.md`；不写入现有题库。

## 3. 铁边界（必须遵守）

1. **只处理 `junior/`**；不修改高中、职教、大学、`_shared/`，不写 Android 仓库、题库归档、发布仓库、官网、App、数据库。
2. **冻结层不改**：v1 的 35 点/105 题、`extension/` 的 134 锚点/670 题及其题库/验证记录、`graph/` 的 169 节点/310 边——持续补充任务不改这些内容。
   - 如发现其中存在知识错误、断链、与课标冲突：**只记录到 `EXPANSION-LOG.md` 的“遗留/待批”**，不擅自修改。
   - **唯一受限例外：范围元数据同步（scope sync）**。当 2022 年义务教育课程标准或 2024 修订版教材明确要求、锚点标题/主题已覆盖，而旧 `scope` 字面未写到时，可只为**本轮确实新增了细点的锚点**在 `extension/taxonomy/points/<anchorId>.json` 的 `scope` 末尾追加一句说明，并同步生成物。必须同时满足：
     1. 只改 `scope` 文本；不改锚点 ID、标题、`summary`、`keyPoints`、`avoid`、`aliases`、`v1Links`，不改 `taxonomy-plan.json`，不增删锚点；
     2. 不改 `extension/bank/` 的题目、答案、解析或题量，不改 `extension/reports/verification/` 旧记录，不改 v1 与 `graph/`；
     3. 追加句必须能追溯到具体课标条目或现行教材内容，只写本轮新增细点所需的最小范围，不得借机扩成整块新内容；
     4. 运行 `node extension/tools/build-taxonomy.mjs`、`node extension/tools/build-taxonomy-doc.mjs`、`node extension/tools/validate-extension.mjs --write-report --write-cluster`，确认 134 锚点 / 670 题不变、校验通过；
     5. 在 `EXPANSION-LOG.md` 记录本轮 scope 同步汇总（锚点与追加句/关联细点），并在 `reports/EXPANSION-SCOPE-SYNC.md` 逐锚点记录“旧 scope → 追加句”、依据与影响；独立验证须同时复核；
     6. 需要新增锚点才能承载的整块内容不适用本例外，仍按 §4.4 只写提案。
3. **不删除、不改写既有细点**：只追加新细点；既有 `jfine-*` 的 ID/字段保持原样。确需纠错时单列“纠错”并说明理由，不混在增量里。
4. **新增内容必须来自可靠依据**：2022 年义务教育课程标准、现行统编/人教版等教材、当地中考考试说明/真题（注明来源、年份、链接/出处）；不得凭感觉、不得编造数据、不得照搬题海内容。没有依据的候选宁可不写。
5. **不批量灌水**：不按标题相似度、不把一句话拆成多个细点、不跨锚点抢内容、不超纲（高中/竞赛/大学内容不下沉）。每个新细点都应对应“一节课左右能讲清、可单独考查/练习的重点”。
6. **题目不强行入正式题库**：候选题只能进 `EXPANSION-QUESTIONS.md`，必须标明来源/是否原创、适用范围、待审核状态；不得直接写入 670/105 题库，不得复制受版权保护的长文本、试卷或解析。
7. **验证门槛**：结构校验必须 PASS；新增细点必须由未参与本批撰写的独立验证者复核（可在本会话内用独立验证子代理/另开验证子任务完成）；未完成独立验证的，最多写入 `reports/EXPANSION-CANDIDATES.json`，不得进入正式 `parts/` 或计数。

## 4. 比对什么、怎么找缺口

### 4.1 先看内部盘点

每次先运行：

```powershell
node outline/tools/audit-breadth.mjs --write-report
```

重点看：

- 分类点数、配额余量、锚点平均细点数；
- 细点较少的分类/锚点（优先核查是否有真实缺口，但不是一律补到同一数字）；
- 年级/领域覆盖是否合理（化学仅九年级、物理八/九、生物七/八等属学段设置，不强行改）；
- 难度结构是否缺少 challenge 或基础支撑；
- 既有锚点 `scope`/`keyPoints`/`avoid` 是否已有明确要求但细点未承载。

### 4.2 再对照外部依据

按优先级：

1. 教育部《义务教育课程方案和课程标准（2022 年版）》对应学科的内容要求/学业要求；
2. 现行统编/人教版等初中教材（注意 2024 修订版口径，如语文名著、道法国家机构等）；
3. 当地中考考试说明、近 2–3 年中考真题中的高频模块（仅作“常见考法”证据，不照搬题目）；
4. 权威教育机构/出版社的公开目录或考试要求（需记录 URL/日期；非权威自媒体不作为依据）。

### 4.3 缺口优先级

1. 课标/教材明确要求但细点完全缺失的模块；
2. 锚点 `scope` 已写、但现有细点覆盖不足的考点；
3. 中考常见、学生易错且可由现有锚点承载的重点（补 width）；
4. 学有余力的拓展/跨学科/探究内容（补 challenge，但不得超纲）。

不按“所有分类必须一样多”来补；**有依据才加，宁缺毋滥**。

### 4.4 新锚点/新方向（广度）怎么处理

- 若确需新增**锚点或学科方向**（现有 134 锚点覆盖不到的整块内容）：先在 `EXPANSION-LOG.md` 写“新增方向/锚点提案”，说明来源依据、范围、和现有锚点的边界、预计细点数、对题库/关系图的影响；**不要直接改 `extension/` 或 `graph/`**，等待负责人/用户批准后另开专项。
- 当前阶段的日常补充优先落在现有锚点的细点宽度与配额的合理扩展上。

## 5. 配额/上限扩增流程（预计很快会遇到）

第一轮补充后分类配额余量为 75 点（各分类 `maxPoints − 实际点数`，以 `audit-breadth.mjs` 为准）；补充前先决定是否扩配额：

1. 先判断真实缺口与批次大小；**不为了凑数扩配额**。
2. 需要扩配额时，只改 `outline` 层：
   - `outline/tools/build-outline-plan.mjs` 的 `TARGETS`：各分类 `target`、`min`、`max`；同时更新 `allowedTotalMin`/`allowedTotalMax`。
   - 如某锚点确有超过 10 个独立重点，再调高 `rules.maxPerAnchor`（建议每次 +2，最高按实际需要逐步提高）；同步更新 `outline/tools/validate-outline.mjs` 依赖的规则（它读 plan）与 `AUTHORING-GUIDE.md` 中的 4–10 及规模表。
   - 运行 `node outline/tools/build-outline-plan.mjs` 重新生成 `outline-plan.json`（注意：它会重写 plan；确认既有锚点/领域/年级配置未被意外改动）。
3. 配额扩增本身也要在 `EXPANSION-LOG.md` 记录原因、旧值 → 新值，并确保全量校验/构建通过。
4. 不要通过删除既有细点、改分类或合并锚点来“腾配额”。

## 6. 每个细点的写法

沿用 `AUTHORING-GUIDE.md` 第 5–7 节字段约束（必须全部通过 `validate-outline.mjs`）：

- `id`：`jfine-<subject>-<anchorSlug>-NN`，在所属锚点内**顺序追加**，从当前最大编号 +1 开始，保持连续；不得改旧 ID；
- `title` 3–26 字符、不重复、不带句末标点；
- `grades` 取该分类 `allowedGrades`，按七→八→九排序；
- `domain` 取该分类 `domains`（如需新增 domain，先改 `outline-plan.json` 的分类 domain 列表、`build-outline-plan.mjs` 的配置并记录）；
- `difficulty` basic/standard/challenge，分类三种都保持存在；
- `summary` 18–95 字、以句号结尾；`keyPoints` 2–4 条、每条 8–80 字、以句号结尾；`examFocus` 15–100 字、以句号结尾；`commonMistakes` 1–3 条、每条 8–65 字、以句号结尾；`aliases` 1–4 个、每个 2–20 字；
- 不写题目/选项/答案，不写外部链接、占位词、图片或 Markdown。

写入位置：`outline/parts/<anchorId>.json` 的 `points` 数组末尾；只追加，不改其他字段。

## 7. 每次运行的标准流程

1. 读本指南、`EXPANSION-LOG.md` 最新记录、`BREADTH-AUDIT.md`、相关锚点范围（`extension/taxonomy.json` 的 `summary/scope/keyPoints/avoid`）；确认当前状态没有未处理的候选/遗留。
2. 运行 `audit-breadth.mjs --write-report`，结合课标/教材/考试说明做一轮缺口分析，选出本批 5–20 个高价值细点（质量优先；确有较大可靠批次可多于 20，但须控制在本轮可验证范围内）。
3. 如需扩配额，按 §5 先调整 plan/工具/指南并重建；再追加细点到 `outline/parts/`。
4. 运行结构校验与生成：
   ```powershell
   node outline/tools/validate-outline.mjs --only=<变更分类>
   node outline/tools/validate-outline.mjs --write-report
   node outline/tools/build-outline.mjs
   node outline/tools/audit-outline.mjs --write-report
   node outline/tools/audit-verification.mjs --write-report
   node outline/tools/build-summary.mjs
   node outline/tools/audit-breadth.mjs --write-report
   ```
   要求 0 error / 0 warning；若失败，修复到通过或回退本批未完成改动。
5. **独立验证**：请未参与本批撰写的独立验证者（独立子代理/独立任务）逐点核对新增细点的知识准确性、锚点范围、MECE、字段与难度，并复核本轮 scope 同步是否只包含必需且可追溯的最小追加、是否改动了其他元数据；通过后，在受影响分类的 `reports/verification/<categoryId>.md` 中追加“增量复核”记录（写清新增细点 ID、结论、验证者、日期）。`audit-verification.mjs` 仍须 15/15 通过。若本轮无法完成独立验证，不写入正式 parts；候选另存 `reports/EXPANSION-CANDIDATES.json`。
6. 追加 `EXPANSION-LOG.md`：日期、依据来源（标准/教材/考试说明 + URL/版本）、发现的缺口、新增细点（ID/标题/锚点/难度）、配额变化、校验/独立验证结果、题目候选、待批准的新方向/锚点提案、下一轮建议；`scope` 同步明细写入 `reports/EXPANSION-SCOPE-SYNC.md`，新锚点/范围提案写入 `reports/EXPANSION-PROPOSALS.json`。
7. 如发现既有题库/范围卡/关系图问题，只记录在日志的“遗留/待批”，不改冻结层。
8. 结束时向用户/负责人报告：新增数量、涉及分类/锚点、来源依据、验证结果、累计总数、下一轮重点。

## 8. 题目收集（可选，不阻塞知识点）

- 只记录到 `reports/EXPANSION-QUESTIONS.md`（如文件不存在可创建）：字段建议 `date / stage / category / anchorId / finePointId / kind / difficulty / prompt / answer / source / license / status(pending)`。
- 来源必须可靠且允许使用；优先原创/充分改写；不整段复制教材、教辅、试卷、真题解析；不收集含个人隐私/真实品牌/不当内容。
- 候选题不入 670/105 题库、不计入正式题量；后续若要并入题库，按 `extension/AUTHORING-GUIDE.md` 或 v1 对应规范另做完整校验与独立验证。
- 若本轮没有可靠题目可收集，直接跳过，不影响知识点补充的完成。

## 9. 运行节奏与记录

- 定时任务每个周期做一个**可验证的小批次**；不追求一次补完，重在持续、准确、可追溯。
- 每轮无论是否有新增，都必须追加 `EXPANSION-LOG.md`（没有可靠缺口就记录“本轮无新增”及原因/下一步检索方向）。
- 累计数字以 `audit-breadth.mjs` 和 `outline.json`/`fine-points.json` 为准；日志中的数字必须与工具重算一致。
- 新方向/新锚点、题库增补、关系图更新都属于需要另行批准的变更，不在本日常任务中直接实施。
