# 初中全科细化考点包（jext-fine-1.0）使用说明

> 位置：`junior/outline/` · 学段：初中 · 版本：jext-fine-1.0 · 日期：2027-01-01
>
> 一句话：**把原来的 134 个知识点继续拆成 1077 个「重点卡」；只给重点，题目与讲解由大模型按点实时生成。**

## 1. 这一层解决什么问题

`junior/extension/`（jext-1.0）已经提供 15 个分类、134 个知识点锚点、每点 5 道精题，共 670 题。它适合作为稳定的精题样本，但作为 App 里的「重点/知识点」目录仍然偏粗：一个「有理数与实数」就包含近十个可分开练的重点。

本层（jext-fine-1.0）把 134 个锚点拆成 **1077 个细考点/重点卡**（含第一轮持续补充 73 个），每个细点聚焦一个可单独学习、可单独生成练习的重点。它不写题：题目、选项、答案、详细讲解都留给运行时的大模型；稳定不变的是「拆得细、范围准、重点明确」的目录与提示上下文。

### 与上一层的关系

```text
15 个分类（category）
  └─ 134 个锚点（anchor）：extension/taxonomy.json + extension/bank/points/<anchorId>.json（5 题）
└─ 1077 个细考点（fine point）：outline/fine-points.json（重点卡，无静态题）
```

- 细点的 `anchorId` 指向锚点；细点不会改动锚点的标题、范围、5 道精题。
- 需要现成精题：`extension/bank/points/<anchorId>.json` 或 `extension/bank/junior-extension.json`。
- 需要快速定位：`fine-points.json` 每项带 `categoryId`、`anchorId`、`grades`、`domain`、`difficulty`。

**本包不替代锚点题库，也不替代 App 当前的出题提示与自检流程；它是更细的「重点上下文层」。**

## 2. 文件怎么选

| 用途 | 文件 |
|---|---|
| 程序按分类/锚点读取全部细点 | `fine-points.json`（扁平数组，每项 15 个字段） |
| 保留「分类→锚点→细点」层级 | `outline.json` |
| 只读某一学科 | `categories/<categoryId>.json` |
| 人读/审阅某一学科 | `docs/<categoryId>.md` |
| 全科总览 | `../OUTLINE.md` |
| 写作、拆分、字段约束 | `AUTHORING-GUIDE.md` |
| 计划与目标数（源数据） | `outline-plan.json` |
| 结构校验报告 | `reports/VALIDATION.md` |
| 覆盖审计（锚点/细点分布与验证状态） | `reports/COVERAGE.md` |
| 独立验证记录 | `reports/verification/<categoryId>.md` |
| 交接总结 | `reports/SUMMARY.md` |
| 写手源文件（一般不需要读） | `parts/<anchorId>.json` |

### 细点字段

| 字段 | 含义 | 运行时用途 |
|---|---|---|
| `id` | 细点唯一 ID，如 `jfine-math-real-numbers-01` | 选点、记录、去重 |
| `title` | 细点标题 | 显示重点名 |
| `categoryId` / `categoryTitle` | 学科 | 系统/学段路由 |
| `anchorId` / `anchorTitle` | 所属锚点 | 映射现有题库与范围卡 |
| `grades` | 建议年级（可多个） | 按学段筛选 |
| `domain` | 学科内领域/主题 | 分组展示 |
| `difficulty` | `basic` / `standard` / `challenge` | 选择生成难度 |
| `summary` | 一句话重点 | 提示词核心 |
| `keyPoints` | 2–4 条关键要点 | 提示词主体、讲解骨架 |
| `examFocus` | 常见考法/解题关键 | 出题角度 |
| `commonMistakes` | 1–3 条常见易错 | 干扰项与纠错反馈 |
| `aliases` | 1–4 个检索词 | 搜索/别名 |

难度与生成题量的对应建议（具体以 App 出题设置为准）：

| 细点 `difficulty` | 建议默认 |
|---|---|
| `basic` | 难度「基础」，直接回忆/单步理解，例题 1 道，练习 1–2 道 |
| `standard` | 难度「标准」，理解与应用 1–2 步，练习 1–3 道 |
| `challenge` | 难度「挑战」，多步应用/迁移/综合，练习 1–2 道，必要时配 1 道分步提示题 |

> 建议仍由 App 的全局/单点设置覆盖细点默认；不要把这里的 difficulty 当成硬性锁定。每次最多生成 1–3 题，生成后先自检再展示。

## 3. 运行时如何让大模型出题

### 3.1 取上下文

1. 用户选定分类/锚点/细点；或按 `grades`、`domain`、`difficulty` 筛出候选。
2. 读取该细点的 `title`、`summary`、`keyPoints`、`examFocus`、`commonMistakes`。
3. 可选补充：读 `extension/taxonomy.json` 中该 `anchorId` 的 `summary`、`scope`、`keyPoints`、`avoid`，作为范围边界；但要提醒模型「本细点只聚焦 `title`，不要扩散到整个锚点」。
4. 若 App 需要引用精题，传入 `extension/bank/points/<anchorId>.json` 中的对应题目；不要把所有锚点题都塞进提示词。

### 3.2 可直接用的提示词骨架

```text
你是一位初中{categoryTitle}老师，正在为{年级}学生围绕一个「细化考点」生成学习与练习内容。

【学科】{categoryTitle}（{categoryId}）
【锚点】{anchorTitle}（{anchorId}）
【细考点】{title}（{id}）
【一句话重点】{summary}
【关键要点】{keyPoints，逐条换行}
【常见考法】{examFocus}
【常见易错】{commonMistakes，逐条换行}
【建议难度】{difficulty}（basic=基础/standard=标准/challenge=挑战）
【本次要求】生成 {n} 道题（或：先用 3–5 句话讲清本点，再给 1 道例题 + {n} 道练习）。

请遵守：
1. 只考本细点，不考其他细点，不超出初中课程范围，不把高中/竞赛内容下沉。
2. 单选题恰好 4 个选项且只有 1 个正确；多选题明确标注“（多选）”，有 2–3 个正确项；简答题给参考答案与可操作的评分要点。
3. 题干信息自足，不依赖图片、音频或教材页码；用词准确、无歧义；不使用“以上都对”类选项。
4. 解析必须与答案一致，说明正确理由并解释主要干扰项错因；先内部求解与自检，再只输出最终题卡，不展示草稿或自我纠错过程。
5. 事实、数据、法条、实验现象、历史年代必须可靠；不确定的内容不要编造。
6. 涉及安全、健康、法律、伦理的内容要审慎、正向，符合初中生认知。
7. 如果要求与上述约束冲突，以约束为准，并在生成前先用一句话说明调整（仅对教师端可见时）。
```

如果 App 已经有统一的出题系统提示词与自检流程，只需把本包的字段作为「本次出题配置/细点上下文」注入，不要重复堆叠冲突的格式要求。

### 3.3 生成后的验收

大模型生成的内容在展示前至少检查：

- 是否只围绕本细点，是否越界到高中/竞赛或相邻细点；
- 单选是否唯一、多选是否 2–3 项、简答评分要点是否覆盖题干；
- 解析与答案是否一致，计算/事实是否自洽；
- 是否出现危险操作、不适龄内容、真实隐私或商业品牌；
- 是否出现“必考”“唯一”“绝对”等不审慎表述。

本包不实现 App；生成服务的接入、缓存、审核与埋点由 App 侧统一完成。

## 4. 数据读取示例

### 4.1 读取全部细点（Node.js）

```js
import fs from "node:fs";
const flat = JSON.parse(fs.readFileSync("junior/outline/fine-points.json", "utf8"));
const math = flat.points.filter((p) => p.categoryId === "jext-math");
const quadratics = math.filter((p) => p.anchorId === "jext-math-quadratic-functions");
console.log(math.length, quadratics.map((p) => p.title));
```

### 4.2 细点 → 锚点精题

```js
const bank = JSON.parse(
  fs.readFileSync(`junior/extension/bank/points/${point.anchorId}.json`, "utf8"),
);
// bank.questions 为该锚点的 5 道精题；细点本身不携带静态题。
```

### 4.3 按年级/难度筛选

```js
const grade = "八年级";
const candidates = flat.points.filter(
  (p) => p.grades.includes(grade) && p.difficulty !== "challenge",
);
```

## 5. 数据边界与审慎说明

- 本包 15 个分类沿用上一层的 15 类；年级、领域、难度是**学习定位建议**，不是各地中考的正式考试要求。各地教材版本与教学进度不同，以当地教材和考试说明为准。
- 细点拆分的依据是 2022 年版义务教育课程标准、统编/人教版等初中主流教材的公共内容；写作与验证按 `AUTHORING-GUIDE.md` 执行。
- 本包不含教材原文、图片、音频、外部链接、商业品牌、真实个人隐私；举例用的作品名、人名只限公共知识。
- 本包不修改现有 `extension/` 的 134 个锚点、670 道精题与 v1 的 35 点、105 题；不修改 App/数据库/`_shared/`。
- 以后要加细点，按 `AUTHORING-GUIDE.md` 写 `parts/<anchorId>.json`，再运行校验/合并/审计；不要直接改 `outline.json`、`fine-points.json`、`categories/`、`docs/`、`OUTLINE.md`。

## 6. 维护命令

```powershell
# 只校验一个学科（写手自检）
node outline/tools/validate-outline.mjs --only=jext-math

# 全量结构校验 + 生成 VALIDATION.md
node outline/tools/validate-outline.mjs --write-report

# 合并生成 outline.json / fine-points.json / categories / docs / OUTLINE.md
node outline/tools/build-outline.mjs

# 覆盖审计（锚点 134/134、细点分布、验证状态）
node outline/tools/audit-outline.mjs --write-report

# 独立验证记录审计
node outline/tools/audit-verification.mjs

# 生成交接总结
node outline/tools/build-summary.mjs
```

## 7. 质量流程

1. 写手按 `outline-plan.json` 与 `AUTHORING-GUIDE.md` 写 `parts/<anchorId>.json`，先自检并运行 `--only=<categoryId>`，0 error；
2. 未参与写作的验证者逐分类复核后写 `reports/verification/<categoryId>.md`；问题退回原作者修订并由原验证者复核；
3. 全量校验：锚点 134/134、细点实际 1077（目标 1077，允许 1047–1107）、ID/字段/长度/占位/分类范围内；0 error / 0 warning；
4. 合并生成与文档同步；运行 `audit-outline.mjs` 审计覆盖与分布、`audit-verification.mjs` 审计验证覆盖率；生成 `reports/SUMMARY.md`；
5. 最终核对上一层的 134 点 / 670 题与 v1 的 35 点 / 105 题未被改动。

最终实际数量、难度分布、验证与修订闭环见 `reports/SUMMARY.md` 与 `../OUTLINE.md`。

## 8. 持续补充（定时任务）

- 持续比对与补充的专门指引：[EXPANSION-GUIDE.md](EXPANSION-GUIDE.md)。
- 每轮记录：[reports/EXPANSION-LOG.md](reports/EXPANSION-LOG.md)；广度/宽度/点数盘点：[reports/BREADTH-AUDIT.md](reports/BREADTH-AUDIT.md)，可用 `node outline/tools/audit-breadth.mjs --write-report` 刷新。
- 补充对象以 `jfine-*` 细考点为主；题目为可选项，候选题池见 `reports/EXPANSION-QUESTIONS.md`（按需创建）。v1、`extension/` 题库与第一阶段关系图属冻结层，不在日常补充中改动。
