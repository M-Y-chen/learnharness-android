# 高中知识网络（网状关联）方案 · 追加

> 日期：2027-01-01  
> 状态：**第一阶段已完成（198 个有题锚点 / 242 条边），结构校验 PASS（0 error / 0 warning）；独立 QA 第二轮复核 PASS（0 阻塞；B1 与 N1、N3–N7 已关闭，N2 为非阻塞观察项）**。§1–§4 为方案阶段正文（保留原文），§5–§6 为本轮落地结果与遗留问题；未修改 v1、`extension/`、`syllabus/` 的题库、知识库或验证结论。

## 1. 当前高中知识点的保存方式

高中部分目前有三层知识资产：

| 层 | 文件/目录 | 节点数 | 节点 ID 形式 | 说明 |
|---|---|---:|---|---|
| v1 种子 | `senior-*/bank/points/*.json` 与 `points/` | 36 | 原种子 ID，如 `senior-math-*`、`math-*` | 有静态题（每点 3 题） |
| 全科扩展 | `extension/bank/points/*.json`、`extension/taxonomy.json` | 162 | `gext-*` | 有静态题（每点 5 题）；9 门高考文化科目 |
| 考纲知识库 | `syllabus/data/<subject>/*.json`、`syllabus/knowledge.json` | **396** 条 `points`（9 科 / 65 模块；`plan.json` 计划目标 358，实际 396） | `gks-*` | 知识层，`README` 标为已完成；其中 381/396 个点有 `relatedGext` 指向 gext 锚点，15 个点待补题组；正式节点数 396 |

与“知识网络”有关的数据现状：

- v1 的 36 个点中，28 个点在共享 `seed_catalog-v3.json` 里有 `relatedPointIds`，共 42 条记录（折合 21 对双向关联）。它是星图用的无类型、同星系、双向对称关联，不等于先修/对比/应用边。
- `extension/` 的 162 个 `gext-*` 锚点有范围与题目，但**没有点对点的类型化关系**。
- `syllabus/` 的 `gks-*` 知识层通过 `relatedGext` 指向已有题组锚点；它是“知识层到训练层”的粗粒度映射，**不是**知识点之间的先修/对比/应用关系。该层现已完成（396 点；381/396 有题组映射，15 个待补）。
- 三层题目/知识 JSON 均未保存类型化关系边；范围卡正文的关联提示不能稳定机读。

**结论**：高中同样是“树 + 文本 + 旧星图无类型关联 + 跨层映射”，尚无可计算的完整知识网络。

## 2. 采用的网络方案

沿用大学方案的四类关系，机器可读注册表已追加到本目录：[graph/relation-types.json](graph/relation-types.json)。

| type | 中文 | 方向 | 说明 |
|---|---|---|---|
| `prerequisite` | 先修/前置 | 有向、必须无环 | 先学 from，再学 to |
| `related` | 主题相关 | 无向 | 横向联系、一起复习 |
| `contrast` | 易混对比 | 无向 | 对比辨析、错因关联 |
| `appliesTo` | 方法/概念应用 | 有向 | from 的方法/概念用于 to |

数据组织与原大学方案一致：

- **节点**：从既有三层知识点读取，不重复保存标题/范围；
- **边**：单独存 `graph/relations.json`（尚未创建），只引用节点 ID；一个权威副本，不写进两端；
- **层级/跨层映射**：v1 工作区、`gext` 锚点、`gks` 知识点及 `relatedGext` 继续由原数据表达；四类边只表达知识点之间的语义关系；
- **旧 `relatedPointIds`**：保留原星图用途；若要导入，转成新图的 `related` 边并人工确认目标。

完整 schema、字段、校验规则和查询方式见 [大学知识网络方案](../university/restructure/KNOWLEDGE-GRAPH.md)。

## 3. 建议的落地顺序

1. **第一阶段：198 个有题锚点**（36 个 v1 + 162 个 `gext-*`）。每个节点至少 1 条边；以各科学习顺序补先修边；补少量跨学科相关/对比/应用；先修无环。
2. **第二阶段：并入 `gks-*` 知识层**。`syllabus/` 已完成，正式节点数为 **396**（9 科 / 65 模块；计划目标 358，实际 396）；`relatedGext` 已覆盖 381/396 个点，可作为“知识层—训练层”的映射/候选边，但它不是类型化语义边，需人工确认后再写入图。若 `gks` 的模块/章节层级入图，应使用层级字段或新增 `partOf` 类型，不硬写成 `prerequisite`。
3. **验证**：沿用节点存在、类型白名单、对称边唯一、先修无环、全节点覆盖规则；编写高中版校验器后再写 `relations.json`。

## 4. 本阶段边界

- 本目录只追加了方案文档与 [graph/relation-types.json](graph/relation-types.json)；**没有生成高中版 `relations.json`，没有改动既有题目、知识库、范围卡或验证报告**。
- 高中知识层现已定稿（396 点）；后续全量关系标注应以定稿 `gks-*` 节点为节点源，并同步关注 15 个待补题组的 `relatedGext` 缺口。

---

## 5. 第一阶段落地结果（2027-01-01）

> 本节为落地后追加；§1–§4 为方案阶段正文，保持原文。第一阶段范围为 **198 个有题锚点**（36 个 v1 种子 + 162 个 `gext-*` 扩展锚点）；396 个 `gks-*` 知识层不在本轮，未写入任何 `gks-*` 节点或边。

### 5.1 交付文件

| 文件 | 说明 |
|---|---|
| [graph/nodes.json](graph/nodes.json) | 只读节点清单：198 个节点（v1 36 + extension 162），13 个 direction / 17 个 course / 58 个 chapter。节点 `id`/`title` 逐字取自 v1 的 `pointId`/`topic` 与 `extension/taxonomy.json` 的 `id`/`title`；`sourceFile` 指向节点源；未改任何节点源。 |
| [graph/relations.json](graph/relations.json) | 四类关系边唯一权威副本：**242 条边**，逐条人工语义标注；`stats` 与实测重算一致。 |
| [tools/validate-graph.mjs](tools/validate-graph.mjs) | 从大学版适配的高中校验器；`--write-report` 生成校验报告。 |
| [reports/GRAPH-VALIDATION.md](reports/GRAPH-VALIDATION.md) | 校验器生成：**PASS（error 0 / warning 0）**，无阻塞 warning。 |
| [reports/GRAPH-QA.md](reports/GRAPH-QA.md) | 独立 QA 报告；由未参与标注的独立 QA 撰写（本轮未自写 QA 结论；状态见 §5.4）。 |
| `KNOWLEDGE-GRAPH.md` | 仅更新状态行并追加本节，方案正文未改。 |

### 5.2 图统计（`relations.json` 的 `stats` 与实测一致）

| 项目 | 结果 |
|---|---:|
| 节点 | 198（v1 36 + extension 162） |
| 覆盖 / 孤立点 | 198/198（100%） / 0 |
| 边 | 242 |
| byType | prerequisite 93 / related 120 / contrast 8 / appliesTo 21 |
| strength | strong 56 / medium 186 / weak 0 |
| source | editorial 234 / legacy-related 8 / derived 0 |
| 跨课程边 | 47 |
| 跨方向（跨学科）边 | 26 |
| 同对多关系 | 0 对 |
| 无向连通分量 | 1（最大 198） |
| 先修环 | 无 |
| 节点度 | 最小 1 / 最大 8；度 1 节点 50 个 |
| 校验 | PASS（error 0 / warning 0） |

- **分组口径**：`direction` = 9 门高考科目（语文、数学、英语、物理、化学、生物学、思想政治、历史、地理）+ v1 种子中的 4 个方向（天文与地球、经济与决策、学习与心理、计算机与逻辑），共 13 个；`course` = 来源层，共 17 门：9 科全科扩展课程 + 8 门 v1 种子课程（v1 的数学、物理、化学、生物并入对应科目，另 4 个 v1 方向各 1 门）；`chapter` = 50 个 gext 模块 + 8 个 v1 占位章，共 58 个。分组只用于校验统计与报告，不改变节点 ID/标题。
- **覆盖与连通**：198/198 节点至少 1 条边，无孤立点；整图 1 个无向连通分量（最大 198）；`prerequisite` 子图无环；无自环、无同型重复边、无同对多关系；对称边均按 `from < to` 只存一次。
- **跨学科与来源**：跨课程 47 条、跨方向 26 条。跨方向边均为人工确认的真实联系，覆盖 数学→物理/化学/生物/地理/技术、物理→天文与地球/化学/技术、化学→生物、生物→地理/学习与心理、历史↔思想政治/语文、思想政治↔经济与决策/技术、地理↔天文与地球、学习与心理→英语 等。`source` 为 editorial 234 条、legacy-related 8 条、derived 0 条；8 条 `legacy-related` 是旧星图配对中经复核确认语义成立后保留为 `related` 的边，note 已写明原关联依据。全部边为逐条人工标注，未从 `v1Links` / `relatedGext` / `anchorId` / 旧 `relatedPointIds` 自动转换，未复制大学边，也未为凑覆盖或连通造边；`v1Links` 等只作候选线索，数据层核对（含旧 `relatedPointIds` 命中、`v1Links` 重合情况）及过程声明的局限见独立 QA 报告。
- **类型口径**：`prerequisite` 均为学习顺序 `from`→`to`；`related` 只表示横向联系、不表示先后；`contrast` 限于确易混的 8 对；`appliesTo` 方向为方法/概念→应用场景（含少量跨学科应用）。

### 5.3 校验与越界

- 运行：`node tools/validate-graph.mjs --write-report` → PASS（error 0 / warning 0），报告写入 [reports/GRAPH-VALIDATION.md](reports/GRAPH-VALIDATION.md)。
- 校验器覆盖（首轮 QA 后已加固）：顶层字段/必填项白名单，`nodeSource`/`relationTypes` 钉死；注册表 4 类及 `direction`/`symmetric`/`acyclic` 标志断言；`nodes.json` 顶层/方向/课程/章节/节点字段白名单、13 个 direction ID 精确断言、direction/course ID 唯一、章号连续、`sources[].path` 与来源计数、`sourceFile` 限 `senior/` 且与 v1/extension 源类型匹配、198 节点精确、ID 唯一、标题/ID 与源一致、禁止 `gks-` 等非本阶段前缀；关系类型注册表；端点存在；无自环；对称边 `from < to` 且唯一；同型重复；六字段白名单与必填；`strength`/`source` 枚举；`note` 非空且非敷衍；`legacy-related` 仅允许用于 `related` 且 note 须写明原星图依据与复核、`derived` 须写明派生规则；`prerequisite` DFS 无环；全节点覆盖；整图连通；`stats` 11 键逐项重算比对。
- 越界：开工前已将 senior/ 既有 **933** 个文件的 SHA-256 记录到 `F:\Study\qingxue-work\1.9.6\hash-before-senior.txt`；收尾比对显示，既有文件中仅 `KNOWLEDGE-GRAPH.md` 被修改（仅状态行与本节追加），其余 932 个基线文件 SHA-256 全部一致，`graph/relation-types.json` 未改；新增文件仅为规范允许的 `graph/nodes.json`、`graph/relations.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md` 及独立 QA 的 `reports/GRAPH-QA.md`。未改动题目、范围卡、taxonomy、`extension/` 数据、`syllabus/`、`_shared/` 或 v1 工作区；未写其它学段、Android、归档、发布仓库或官网；未运行构建/部署/Git。

### 5.4 独立 QA 状态

- 独立 QA 首轮结论：**FAIL（需修复）**（首轮报告 SHA-256 `97ccc73ffb25986247a2a419aee1e14bd1c58abab9cd8ec36827e52091708c72`，完整记录保留于终稿 §9）。结构、越界、统计全部通过；语义层 1 项阻塞（`gext-politics-dialectical-materialism`（辩证唯物论与认识论）→ `gext-politics-materialist-dialectics`（唯物辩证法）按 `prerequisite/strong` 过宽）+ 7 项非阻塞建议（N1–N7）。
- 修复与复核：阻塞项已改为 `related / medium` 并重写 note（明确认识论不构成唯物辩证法整体先修）；N1（含 #89/#114/#208）及全部 19 条 v1↔gext 互补边 note 已具体化，N3（唯一 `related/strong` 降为 medium）、N4（#53/#54 题型任务 note）、N5（#6/#7/#18/#58/#60/#237/#139/#141 note）已修订，N6 校验器已按首轮 GAP 加固，N7 校验报告与本节数字/状态已同步；统计相应为 prerequisite 93 / related 120、strong 56 / medium 186。
- **第二轮独立 QA 结论：PASS（0 阻塞）**；B1 与 N1、N3–N7 已关闭；N2（部分 v1 节点依赖跨层 `related` 覆盖）保留为非阻塞观察项。终稿见 [reports/GRAPH-QA.md](reports/GRAPH-QA.md)（2027-01-01，SHA-256 `5fb377eab36fb38a93bb72a8a725aeeac4ccb8e8969cf7ceb2ad2fe3a598119d`）。结构校验 PASS 不替代独立 QA 结论，语义结论以 QA 终稿为准。

## 6. 遗留问题（第一阶段结束后）

1. **第二阶段：396 个 `gks-*` 知识层**。本轮未纳入。该层 396 点 / 65 模块，381/396 点有 `relatedGext`、15 个点待补题组；`relatedGext` 仅作候选跨层映射，第二阶段需人工逐条确认后再按四类写边，不得直接转成 `prerequisite`/`appliesTo`，也不得以 `relatedGext` 作边。
2. **15 个待补 `relatedGext` 的 gks 点**（第二阶段补题/补映射参考）：语文 4（`gks-chinese-modern-poetry`、`gks-chinese-drama-reading`、`gks-chinese-pronunciation-orthography`、`gks-chinese-writing-narrative`）；英语 4（`gks-english-culture-knowledge`、`gks-english-culture-geo-media`、`gks-english-culture-idioms-poetry`、`gks-english-culture-strategy-learning`）；物理 2（`gks-physics-relativity-intro`、`gks-physics-energy-sustainability`）；化学 1（`gks-chemistry-green-sustainability`）；历史 2（`gks-history-sel1-law`、`gks-history-sel3-world-culture-migration`）；地理 2（`gks-geography-universe-sun`、`gks-geography-earth-spheres-evolution`）。
3. **网络密度**：本图 242 条边 / 198 点 ≈ 1.22 条/点，低于大学参照约 1.6 条/点；50 个节点度为 1。规范不设硬性边数下限，本轮未为凑密度添加弱边；后续如发现语义充分的新联系，可按四类规范补充并重新校验。
4. **旧星图配对**：8 条 `legacy-related` 仅是旧 `relatedPointIds` 配对中人工复核后确认成立的部分；其余旧配对未全部照搬（部分按更准确的类型改写或未纳入），后续可按需逐对复核。
5. **使用与验收**：本图是第一阶段有题锚点的结构关系图，结构校验 PASS；语义结论以独立 QA 报告为准，最终归档由负责人复核后处理。
6. **v1 种子与扩展锚点的同主题对应**：图中 v1↔gext 边共 34 条，其中 19 条是同主题不同粒度的 `related`（已逐条写明 v1 侧重与 gext 覆盖范围，如 v1 只考 F=ma、扩展覆盖牛顿三定律与典型模型）；部分 v1 节点主要依靠跨层互补边覆盖。`v1Links` 等仅作候选线索并逐条人工确认；独立 QA 复核保留为 **N2 非阻塞观察项**，后续可补充真正独立的先修/应用/对比边，当前不作为结构缺陷。
7. **校验器边界与语义责任**：校验器负责结构、来源字段规则、字段白名单、覆盖/连通/无环与统计；note 语义充分性、`v1Links` 候选确认过程等不能由校验器证明，须以独立 QA 抽样/通读与复核结论为准（见 `reports/GRAPH-QA.md`）。
