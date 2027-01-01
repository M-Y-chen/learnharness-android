# 大学知识网络全量关系图：独立 QA 报告

- 报告日期：2027-01-01（第一轮全量 QA + 同日第二轮定向复核更新）
- 验证者：**plan-qa**（独立 QA，未参与关系边起草、合并或校验器编写）
- 复核对象：大学 949 个考点的知识网络全量图（`restructure/graph/`）及相关文档/校验报告
- 复核结论：**PASS（第二轮定向复核后：结构、合并、统计、覆盖、文档数字均通过；无必须修复的结构性问题；第一轮提出的 3 项修正及 1 项 metadata 口径已关闭；其余可商榷项为非阻塞建议）**
- 写入范围：仅写入本报告 `restructure/reports/GRAPH-QA.md`；未修改图、草稿、方案、旧题库或工具
- 数据稳定：复核过程中 README.md、KNOWLEDGE-GRAPH.md 于 16:27 追加独立 QA 摘要/链接；本报告按更新后的最新版本核对；最终 25 个被审文件（图文件、13 组草稿、taxonomy、README、知识网络文档、校验报告、两个构建/校验脚本）快照后至交付无变化

## 0. 第二轮定向复核摘要（2027-01-01）

第一轮报告提交后，负责人按 QA 建议修订：删除 H1 草稿及全图中的 `law-legal-history-10 → politics-history-02`；H1 草稿由 97 条减为 96 条、跨组边 4 条、notes 同步更新；E1 notes 的 128 改为 129；`validate-graph.mjs` 的 warning 完整列出 21 对；`build-full-graph.mjs` 将 `stats.conflicts` 改名为 `duplicateNoteVariants`；README、KNOWLEDGE-GRAPH、GRAPH-VALIDATION 的全部图统计同步为 1530/225/285/70/65（强度 medium 725）。

| 第一轮问题 | 修订情况 | 第二轮复核结论 |
|---|---|---|
| 旧 #1349 `law-legal-history-10 → politics-history-02` 语义不匹配（related medium） | **已删除**：H1 草稿现 96 条、跨组 4 条，notes 明确记录删除理由；H1 仍 65/65 考点覆盖；全图无该边；准确边 `law-legal-history-10 → politics-history-03`（原 #1350，现 **#1349**）保留 | **已关闭** |
| `GRAPH-VALIDATION.md` warning 只列 10/21 对多关系 | **已修正**：`validate-graph.mjs` 去掉 `.slice(0,10)`，warning 标注“共 21 对”并完整列出；报告重新生成 | **已关闭**：独立解析 21/21 对且顺序与图上一致 |
| E1 草稿 notes 边数 128 与实际 129 不一致 | **已修正**：`group-e1-law.json` notes 第 1 条改为“草稿共 129 条边”；实际 129 条 | **已关闭** |
| `relations.json.stats.conflicts=2` 易被误读为关系冲突 | **已修正**：`build-full-graph.mjs` 改为 `duplicateNoteVariants`；全量图 stats 现为 `duplicateNoteVariants=2`，旧 `conflicts` 字段已移除；README/KNOWLEDGE-GRAPH“仅备注差异、无类型/强度冲突”仍准确 | **已关闭** |
| 图统计同步（含强度计数） | **已同步**：README、KNOWLEDGE-GRAPH、GRAPH-VALIDATION 全部为 1530 边、related 225、跨课程 285、跨方向 70、跨组 65、strong 805 / medium 725；无旧数字残留 | **已关闭** |

第二轮独立重算 **0 error**；H1 非法边确认不存在；新计数、先修无环、全节点/13 组覆盖、连通性、2 条重复边与 `duplicateNoteVariants=2` 全部通过；未发现修订引入的新结构/数字/链接矛盾。

补充：README、KNOWLEDGE-GRAPH 此后又追加了 `reports/GRAPH-QA.md` 链接与独立 QA 摘要（530 条边/34.6%、第一轮 3 项修正与 metadata 口径已关闭），均已按最新版本核对，与报告一致；全部文档链接存在。

## 1. 检查范围与方法

### 1.1 阅读材料

- 图数据与注册表：`graph/relations.json`、`graph/relation-types.json`、`graph/groups.json`、`graph/relations.pilot.json`、`graph/drafts/group-*.json`（13 个）。
- 节点来源：`taxonomy-plan.json`（949 考点 / 67 课程 / 16 方向）。
- 文档与报告：[KNOWLEDGE-GRAPH.md](../KNOWLEDGE-GRAPH.md)、[README.md](../README.md)、[GRAPH-VALIDATION.md](GRAPH-VALIDATION.md)、[GRAPH-PILOT-VALIDATION.md](GRAPH-PILOT-VALIDATION.md)、[DRAFTING-GUIDE.md](../graph/DRAFTING-GUIDE.md)。
- 工具脚本（只读理解，未修改）：[validate-graph.mjs](../tools/validate-graph.mjs)、[build-full-graph.mjs](../tools/build-full-graph.mjs)。
- 辅助引用：`_shared/reference/seed_catalog-v3.json`（核对 README/KNOWLEDGE-GRAPH 中旧 `relatedPointIds` 的历史统计）。
- 只读运行官方校验器 `node restructure/tools/validate-graph.mjs`（未加 `--write-report`，不写文件）；**没有运行 `build-full-graph.mjs`**，避免覆盖图文件。

### 1.2 独立重算方法

在系统临时目录 `%TEMP%\plan-qa-20270101\` 编写并运行独立 Node 脚本（Node.js v24.14.0）：

- `verify-graph.mjs`：从 `taxonomy-plan.json` 重建 949 节点及课程/方向/组分派；从 `groups.json`、13 个草稿 + pilot 原始边重建 **1532** 条记录（15 pilot + 1517 草稿），按 `(type, canonical(from,to))` 去重为 **1530** 条；逐项与 `relations.json` 比对（端点、字段、强度/来源、排序、去重、覆盖、无向连通分量、prerequisite 拓扑/DAG、跨课程/方向/组、同对多关系、degree、组覆盖、stats 字段），并专项确认 H1 非法边不存在。
- `verify-graph-docs.mjs`：独立解析 README、KNOWLEDGE-GRAPH、GRAPH-VALIDATION、GRAPH-PILOT-VALIDATION、DRAFTING-GUIDE/groups，逐项核对数字、示例边、查询示例、链接、pilot、seed_catalog、全部 21 对 warning、H1/E1 草稿修订及 metadata 口径。
- `dump-graph.mjs`、`list-edges.mjs`、`flag-edges.mjs`、`report-data.mjs`：导出跨组边、全部 21 对多关系、全部 appliesTo/contrast、75 个度-1 节点关联边、最长先修链与候选可疑边，供逐条语义审阅。

**没有采信合并脚本或校验器的 PASS 结论，也没有用其输出回填校验。** 所有结构统计均从原始草稿、taxonomy、注册表和最终 `relations.json` 独立重建；第一轮与第二轮均如此。

### 1.3 局限

- 结构/合并/统计为**全量**检查；语义为**重点抽查**：完整阅读了全部 285 条跨课程边（含 65 条跨组边）、全部 163 条 appliesTo、全部 68 条 contrast、全部 75 个度-1 节点的关联边、全部 21 对多关系的 42 条边、最长先修链 15 条，去重后共 **530 条不同边（34.6%）**（分布：prerequisite 201、related 98、appliesTo 163、contrast 68）；未对剩余 1000 条边逐条做学科审核。
- 语义判断基于 `taxonomy-plan.json` 的 title/scope/keyPoints、边 `note` 与 edge `type/from/to`，不引入外部教材或考试大纲；个别“先修/相关”边界属编辑口径，按“明显问题/可商榷”区分。
- 本报告不替代内容负责人对每条边学科正确性的最终签字；结构 PASS 不等于全部边语义零争议。

## 2. 独立复核统计

### 2.1 节点、组覆盖与草稿规模

949 个 taxonomy 考点全部被至少一条边覆盖（949/949，100%）；13/13 组全部覆盖；degree 最小 1、最大 13。各组原始草稿边数均不少于本组考点数，且每组均有跨组边。第二轮 H1 减少 1 条边后，H1 全部 65 个考点仍均有边：

| 组 | 本组点数 | 全图覆盖 | 草稿原始边数 | 全图涉及边（本组端点） | 跨组边（本组端点计） |
|---|---:|---:|---:|---:|---:|
| A 数学 | 47 | 47/47 | 60 | 91 | 21 |
| B1 计算机科学 | 80 | 80/80 | 120 | 121 | 6 |
| B2 电子信息 | 71 | 71/71 | 108 | 110 | 7 |
| C1 经济学、金融学 | 66 | 66/66 | 105 | 112 | 12 |
| C2 会计与财务管理、管理学 | 72 | 72/72 | 116 | 118 | 7 |
| D1 心理学 | 70 | 70/70 | 108 | 113 | 10 |
| D2 教育学 | 62 | 62/62 | 99 | 102 | 9 |
| E1 法学 | 71 | 71/71 | 129 | 132 | 8 |
| E2 生物学 | 105 | 105/105 | 169 | 176 | 12 |
| F 临床医学 | 83 | 83/83 | 131 | 134 | 8 |
| G 英语、机械工程 | 68 | 68/68 | 132 | 134 | 9 |
| H1 思想政治理论 | 65 | 65/65 | **96** | **104** | **12** |
| H2 材料与化学 | 89 | 89/89 | 144 | 148 | 9 |
| **合计** | **949** | **949/949** | **1517** | **1595** | **130（=2×65）** |

说明：跨组边在两端各计一次，故“跨组边（本组端点计）”合计 130，对应全图 65 条跨组边；E1 由 9→8、H1 由 13→12（删除的是 E1↔H1 的一条边）。A 组草稿另加 pilot 15 条（14 条涉及高数、1 条跨到概率统计），A 草稿+pilot 合计 75 条；其他组写入 A 端点的跨组边另计，故全图涉及 A 端点的边为 91 条。各组 `groups.json` 的 `pointCount`、`courseIds`、owner/label 与 assignments 一致；A 组草稿未重复 pilot 的 15 条边；H1 草稿 notes 已更新为 96 条/跨组 4 条，E1 notes 已更新为 129 条。

### 2.2 原始合并、去重与 2 条重复边

| 项目 | 数值 | 说明 |
|---|---:|---|
| pilot 原始边 | 15 | 全部原样包含于最终 `relations.json`（15/15） |
| 13 组草稿原始边 | **1517** | H1 为 96，其余同 §2.1 |
| 原始边合计 | **1532** | 15 + 1517 |
| 去重后唯一边 | **1530** | 与 `relations.json` 完全一致（集合、字段、排序） |
| 重复边（同 `(type, canonical from,to)`） | **2** | 均为跨组、跨课程、跨方向的 `related`；首现保留 |
| 重复边中有字段差异的条数 / 仅 note 有差异的条数 | **2 / 2** | `duplicateNoteVariants=2`；`strength`、`source` 相同，无类型/强度冲突 |
| 原始跨课程 / 跨方向 / 跨组 | **287 / 72 / 67** | 含 2 条后来被去重的重复记录；不含已删除的 H1 非法边 |
| 最终跨课程 / 跨方向 / 跨组 | **285 / 70 / 65** | 去重后与文档一致 |

两条重复边的完整内容（草稿 `#` 下标为 **0-based**；最终边号为 `relations.json.edges` 0-based 下标；两条均未受本轮删除影响，编号不变）：

| # | 唯一键 | 首现（保留） | 后现（丢弃） | 差异与判定 |
|---:|---|---|---|---|
| 1 | `related`：`cs-computer-networks-03` ↔ `ee-communication-03` | `group-b1-cs.json#93`（最终边 **#1277**），`medium`/`editorial`，note：“计算机网络物理层的数据通信、编码调制与信道容量，和通信原理中的信道特性与信道容量分析同源，适合横向联系。” | `group-b2-ee.json#107`，`medium`/`editorial`，note：“计算机网络的数据通信基础、编码调制与信道容量，与通信原理的信道特性、调制与香农容量高度重合，可横向对照。” | 仅 note 措辞不同；保留 B1 note。语义合理，跨 B1↔B2 桥接边。 |
| 2 | `related`：`accounting-financial-management-06` ↔ `finance-corporate-05` | `group-c1-economics-finance.json#103`（最终边 **#1241**），`strong`/`editorial`，note：“财务管理与公司金融均讨论个别资本成本与 WACC，可相互参照，非严格先后。” | `group-c2-accounting-management.json#113`，`strong`/`editorial`，note：“财务管理个别资本成本与 WACC 同公司金融资本成本（CAPM 与 WACC）直接对应。” | 仅 note 措辞不同；保留 C1 note。语义合理，跨 C1↔C2 桥接边。 |

**合并一致性结论**：原始 1532 条按“pilot 先、13 组按 `groups.json` 顺序”首现保留后，得到的 1530 条边与 `relations.json` 的 from/to/type/strength/source/note 及排序**完全一致**；无原始边丢失、无凭空新增、无字段改写；已删除的 `law-legal-history-10 → politics-history-02` 在 H1 草稿与全图均不存在。`relations.json.stats` 的 `edges=1530`、`duplicateEdgesSkipped=2`、`duplicateNoteVariants=2`、`warnings=0` 与独立重算一致，旧 `conflicts` 字段已移除。13 组草稿自身（不含 pilot）的跨组边原始记录合计 67（65 + 2 条被去重记录），口径自洽。

### 2.3 全图结构与统计

| 指标 | 独立重算 | 文档声明 | 结果 |
|---|---:|---:|---|
| 节点（taxonomy 考点） | 949 | 949 | 一致 |
| 涉及节点 / 覆盖率 | 949（100%） | 949/949（100%） | 一致 |
| 关系边 | **1530** | 1530 | 一致 |
| 类型：prerequisite / related / contrast / appliesTo | **1074 / 225 / 68 / 163** | 同 | 一致 |
| 强度：strong / medium / weak | **805 / 725 / 0** | 805 / 725（文档未声称 weak） | 一致 |
| source 分布 | editorial 1530，其他 0 | 全部 editorial | 一致 |
| 空 note / 未知字段 | 0 / 0 | 未声称存在 | 一致 |
| 跨课程 / 跨方向 / 跨组 | **285 / 70 / 65** | 同 | 一致 |
| 无向连通分量 | **1（949 节点）** | 1（949） | 一致 |
| 最大/最小 degree | 13 / 1 | 未声称 | 无孤立点 |
| 同对多关系 | **21 对** | 21 对 | 一致（warning 完整列出 21 对） |
| prerequisite 边数 / 参与节点 | 1074 / 904 | 1074 | 一致 |
| prerequisite 拓扑处理节点 | 949/949（无环） | 先修无环 | 一致 |
| prerequisite 最长链 | 15 条边（16 点，`materials-inorganic-chemistry-02` → … → `biology-biochemistry-06`） | 未声称 | 可接受 |
| prerequisite + appliesTo 合并有向图 | 无环（额外检查） | 未要求 | 更强通过 |

- 节点度分布（删边后）：1 度 **75**、2 度 280、3 度 264、4 度 159、5 度 90、6 度 45、7 度 20、8 度 12、9 度 2、10 度 1、13 度 1；合计 949。无孤立节点（degree≥1）；75 个度-1 节点未因本轮删边改变（被删边的两个端点均有其他关联边）。
- 校验器对 21 对多关系输出一条 warning（error 0）；`GRAPH-VALIDATION.md` 的“error 0 / warning 1”与独立结果一致。warning 现标注“共 21 对”，完整列出全部 21 对，与独立清单逐对、顺序一致；第一轮的“只列 10 对”问题已关闭。

### 2.4 21 对同对多关系（warning 现完整列出）

21 对全部为不同类型的合法共存（无重复同型边；无反向 prerequisite 环）；类型组合为 prerequisite+related 3 对、prerequisite+contrast 16 对、prerequisite+appliesTo 1 对、appliesTo+related 1 对。删边后多关系对仍为 21 对，端点/顺序不变；因删除的边位于 related 区段，旧编号 >1349 的 related/contrast 边号整体前移 1（下表均为**修订后边号**）：

| # | 端点对 | 关系（强度，边号） | 语义判断 |
|---:|---|---|---|
| 1 | `biology-immunology-13` ↔ `medicine-pathology-05` | prerequisite·强（#149）+ related·中（#1274） | 合理：先修+跨课程对照 |
| 2 | `econ-macroeconomics-05` ↔ `econ-macroeconomics-06` | prerequisite·中（#270）+ contrast·强（#1478） | 合理：课程顺序 + 财政/货币政策对比 |
| 3 | `econ-microeconomics-04` ↔ `econ-microeconomics-05` | prerequisite·强（#286）+ contrast·强（#1479） | 合理：基数/序数效用先后与范式对比 |
| 4 | `ee-analog-circuits-04` ↔ `ee-analog-circuits-05` | prerequisite·中（#380）+ contrast·中（#1484） | 合理：共射→共集/共基；组态对比 |
| 5 | `ee-circuit-analysis-04` ↔ `ee-circuit-analysis-08` | prerequisite·强（#400）+ contrast·中（#1486） | 合理：等效变换→戴维宁/诺顿；方法易混 |
| 6 | `ee-communication-04` ↔ `ee-communication-05` | prerequisite·中（#412）+ contrast·中（#1488） | 合理：线性调制→角度调制；对比 |
| 7 | `english-05` ↔ `english-07` | prerequisite·中（#467）+ contrast·强（#1491） | 合理：细节→主旨；题型辨析 |
| 8 | `finance-corporate-06` ↔ `finance-corporate-08` | prerequisite·中（#481）+ contrast·中（#1493） | **可商榷**：股利 MM 与资本结构 MM 共享完美市场假设，contrast 合理；`prerequisite` 主要依据“先理解资本结构框架”的课程顺序，非严格依赖（见 §5.3） |
| 9 | `law-constitution-09` ↔ `law-constitution-10` | prerequisite·强（#540）+ contrast·中（#1497） | 合理：权利→义务/限制；对比 |
| 10 | `law-criminal-07` ↔ `law-criminal-08` | prerequisite·强（#553）+ contrast·强（#1498） | 合理：未遂/预备→中止；高频易混 |
| 11 | `law-criminal-12` ↔ `law-criminal-13` | prerequisite·强（#556）+ contrast·强（#1499） | 合理：裁量→执行/消灭；缓刑 vs 假释 |
| 12 | `law-jurisprudence-03` ↔ `law-jurisprudence-04` | prerequisite·强（#562）+ related·强（#1343） | 合理：法的作用→价值；横向关联 |
| 13 | `law-jurisprudence-05` ↔ `law-jurisprudence-11` | prerequisite·中（#566）+ appliesTo·中（#1138） | **可商榷**：规则/原则是解释的对象，`appliesTo` 方向（规则→解释）与 note 末句“解释方法用于规则适用”方向不完全一致；可只保留 prerequisite，或改写 appliesTo 理由（见 §5.3） |
| 14 | `law-legal-history-03` ↔ `law-legal-history-04` | prerequisite·强（#580）+ contrast·强（#1500） | 合理：秦→汉；法家/儒家化对比 |
| 15 | `materials-organic-chemistry-08` ↔ `materials-organic-chemistry-09` | prerequisite·强（#672）+ contrast·强（#1509） | 合理：醛酮→羧酸衍生物；羰基反应类型对比 |
| 16 | `biology-biochemistry-01` ↔ `materials-organic-chemistry-13` | prerequisite·中（#681）+ related·中（#1257） | 合理：有机化学→生物化学；跨课程对照 |
| 17 | `math-calculus-07` ↔ `math-calculus-09` | prerequisite·强（#730）+ contrast·强（#1511） | 合理：连续→可导；连续/可导易混 |
| 18 | `mechanical-theory-of-machines-10` ↔ `mechanical-theory-of-machines-11` | prerequisite·强（#857）+ contrast·中（#1519） | 合理：定轴→周转；两类轮系对比 |
| 19 | `medicine-biochemistry-04` ↔ `medicine-biochemistry-05` | prerequisite·强（#864）+ contrast·强（#1520） | 合理：糖酵解/TCA→糖异生/PPP；方向对比 |
| 20 | `medicine-pathology-01` ↔ `medicine-pathology-02` | prerequisite·强（#882）+ contrast·强（#1522） | 合理：损伤/坏死→凋亡/修复；坏死/凋亡对比 |
| 21 | `law-legal-history-13` ↔ `law-legal-history-14` | appliesTo·中（#1142）+ related·中（#1352） | 合理：礼法原则用于司法分析；两专题横向关联；appliesTo 方向 14→13 正确 |

**复核确认**：`GRAPH-VALIDATION.md` 第 37 行 warning 以“共 21 对”开头并完整列出全部 21 对；独立解析结果与本表 21 对及组合/顺序一致，无遗漏。第一轮“只列 10/21 对”的展示缺陷已关闭。

## 3. 结构 / 规则逐项检查

| 要求 | 独立检查结果（第二轮） | 判定 |
|---|---|---|
| 节点 949、边 1530 | taxonomy 949；`relations.json` 1530；原始 1532 去重 2 | 通过 |
| 节点 100% 覆盖、13/13 组 | 949/949 有边；13 组本组点全部覆盖；每点 degree≥1 | 通过 |
| 无未知端点 | 1530 条边的 from/to 均在 taxonomy 949 节点内 | 通过 |
| 无自环 | 0 条 from===to | 通过 |
| 无重复同型边 | 全图 1530 个 `(type, canonical from,to)` 键唯一；原始重复 2 条已去重 | 通过 |
| 对称关系 `from < to` | related 225 + contrast 68 共 **293** 条全部满足；无反向存储 | 通过 |
| 字段/枚举合法 | 全部边仅含 from/to/type/strength/source/note 六字段；type 属注册表 4 类；strength 仅 strong/medium；source 仅 editorial；note 均非空 | 通过 |
| 全局 prerequisite 无环 | 1074 条 prerequisite 边，节点 904；Kahn 拓扑处理 949/949，最长链 15 边；无环；额外检查 prerequisite+appliesTo 合并有向图也无环 | 通过 |
| 整图按无向连通分量=1 | BFS 从任一节点得到 949 节点单分量；无孤立分量 | 通过 |
| 字段/顶层 metadata | schemaVersion 1.0、generatedAt 2027-01-01、status full、nodeSource `../taxonomy-plan.json`、relationTypes `relation-types.json`；stats 含 `duplicateEdgesSkipped=2`、`duplicateNoteVariants=2`、无旧 `conflicts` | 通过 |
| 合并结果 = 13 草稿 + pilot 去重 | 1532 raw → 1530 dedup；与 `relations.json` 边集合、字段、排序完全一致；15/15 pilot 原样保留；A 草稿不重复 pilot；H1 已删边 | 通过 |
| 统计 | 类型 1074/225/68/163；强度 805/725；跨课程 285、跨方向 70、跨组 65；21 对多关系；2 重复；1 分量 | 通过 |
| 文档数字/链接 | README、KNOWLEDGE-GRAPH 图相关数字/链接一致；pilot 报告/校验报告数字一致；seed 声明一致；warning 完整 21 对；E1 notes 129 已修正；H1 notes 96/跨组 4 已同步；README/KG 已链接 GRAPH-QA.md 并载明 530 条/34.6% 与关闭项摘要，与报告一致 | 通过 |
| 其他 | 旧库/草稿/文档/工具未被本 QA 修改；复核前后 25 个被审文件哈希不变 | 通过 |

## 4. 语义抽查清单与结论

### 4.1 抽查覆盖与方法

- 阅读 **530 条不同边（34.6%）**：全部 285 条跨课程边（含全部 65 条跨组边）、全部 163 条 appliesTo、全部 68 条 contrast、全部 75 个度-1 节点的关联边、全部 21 对多关系的 42 条边、最长先修链 15 条；另抽查同课程 prerequisite/related 若干条。按类型：prerequisite 201、related 98、appliesTo 163、contrast 68。
- 覆盖全部 13 个组；重点检查桥接边：教育学原理↔政治、英语↔心理/教育、色谱↔分析化学其余点，以及 2 条重复边。第一轮抽查的旧 #1349 已删除；其余边的语义判断沿用第一轮并已按当前图重新定位边号；本轮对全部 21 对多关系、桥接边、低度节点边及相关文档再次核对。
- 判断标准：`prerequisite` 是否确有先学后学依赖/合理课程顺序；`appliesTo` 是否 from 的方法/概念用于 to；`related` 是否确为主题关联且没有夸大为硬依赖；`contrast` 是否易混/可对比；方向是否与真实依赖一致；note 是否与端点 title/scope/keyPoints 相容。

### 4.2 跨组边全量清单（65 条）

边号为**修订后** `relations.json.edges` 0-based 下标。删除旧 #1349（`law-legal-history-10→politics-history-02`，E1↔H1）后，旧 numbering >1349 的 related/contrast 边号均 −1；当前 #1349 为 `law-legal-history-10→politics-history-03`（旧 #1350）。下面三张表按类型分列；表内 21+12+32=65 条。

#### 4.2.1 跨组 prerequisite（21 条，边号未变）

| 边号 | 组 | 强度 | 边 | 判断 |
|---:|---|---|---|---|
| 64 | E2→F | medium | `biology-cell-02` → `medicine-physiology-01` | 合理：跨膜运输→生理学物质转运/生物电 |
| 149 | E2→F | strong | `biology-immunology-13` → `medicine-pathology-05` | 合理；与 #1274 为同对多关系（先修+相关）可并存 |
| 155 | E2→F | medium | `biology-molecular-02` → `medicine-biochemistry-10` | 合理：DNA 复制规律→医学 DNA 复制/修复 |
| 423 | B2→B1 | strong | `ee-digital-circuits-02` → `cs-computer-organization-02` | 合理：补码/编码→定点数表示与运算 |
| 434 | B2→B1 | strong | `ee-digital-circuits-08` → `cs-computer-organization-04` | 合理：加法器/组合逻辑→ALU/运算器 |
| 681 | H2→E2 | medium | `materials-organic-chemistry-13` → `biology-biochemistry-01` | 合理：氨基酸/肽/蛋白质有机基础→生物化学；与 #1257 同对 |
| 695 | H2→E2 | medium | `materials-physical-chemistry-10` → `biology-biochemistry-05` | 合理：Arrhenius/活化能→酶催化与动力学 |
| 731 | A→B2 | strong | `math-calculus-09` → `ee-circuit-analysis-10` | 合理：导数/微分→动态电路暂态 |
| 737 | A→G | medium | `math-calculus-09` → `mechanical-theoretical-mechanics-08` | 合理：导数/加速度→质点动力学方程 |
| 746 | A→B2 | strong | `math-calculus-16` → `ee-circuit-analysis-11` | 合理：二阶常系数 ODE→RLC 二阶电路 |
| 749 | A→B1 | strong | `math-calculus-18` → `cs-machine-learning-02` | 合理：偏导/梯度/链式法则→损失与优化 |
| 754 | A→B2 | strong | `math-calculus-24` → `ee-signals-systems-07` | 合理：幂级数/傅里叶级数→连续时间傅里叶级数 |
| 768 | A→B1 | strong | `math-linear-algebra-07` → `cs-machine-learning-09` | 合理：特征值/向量→PCA/LDA 降维 |
| 775 | A→B1 | strong | `math-probability-statistics-02` → `cs-machine-learning-06` | 基本合理：贝叶斯→朴素贝叶斯；目标点同时含 kNN，依赖只覆盖其中一部分（轻微过宽，可接受） |
| 776 | A→B2 | strong | `math-probability-statistics-03` → `ee-communication-02` | 合理：分布/概率密度→随机过程与白噪声 |
| 785 | A→C1 | strong | `math-probability-statistics-07` → `finance-investments-01` | 合理：期望/方差→风险收益衡量 |
| 789 | A→C1 | strong | `math-probability-statistics-08` → `finance-investments-02` | 合理：协方差/相关系数→组合风险 |
| 794 | A→D1 | strong | `math-probability-statistics-10` → `psychology-statistics-measurement-04` | 合理：抽样分布→标准误 |
| 796 | A→D1 | strong | `math-probability-statistics-11` → `psychology-statistics-measurement-05` | 合理：点估计→参数估计 |
| 797 | A→D1 | strong | `math-probability-statistics-13` → `psychology-statistics-measurement-06` | 合理：假设检验/两类错误→心理统计假设检验 |
| 935 | F→D1 | strong | `medicine-physiology-12` → `psychology-general-02` | 合理：神经元/突触/反射→神经系统与心理功能基础 |

#### 4.2.2 跨组 appliesTo（12 条，边号未变）

| 边号 | 组 | 强度 | 边 | 判断 |
|---:|---|---|---|---|
| 1086 | E2→F | medium | `biology-cell-15` → `medicine-pathology-02` | 合理：凋亡形态/Caspase→病理学凋亡与损伤修复 |
| 1113 | D2→G | medium | `education-psychology-13` → `english-05` | 基本合理（桥接边）：学习策略的精加工/元认知用于阅读细节定位与理解监控；note 明示非先修，属方法迁移 |
| 1155 | H2→E2 | medium | `materials-physical-chemistry-11` → `biology-biochemistry-05` | 合理：复杂反应近似/催化→酶促动力学 |
| 1163 | A→C1 | strong | `math-calculus-11` → `econ-microeconomics-08` | 合理：导数最优化/边际分析→成本理论 |
| 1164 | A→C1 | strong | `math-calculus-11` → `econ-microeconomics-10` | 合理：导数/边际→垄断定价与效率损失 |
| 1165 | A→G | strong | `math-calculus-12` → `mechanical-materials-mechanics-07` | 合理：定积分→截面惯性矩/弯曲正应力 |
| 1166 | A→C1 | strong | `math-calculus-14` → `econ-microeconomics-09` | 合理：定积分→消费者/生产者剩余与福利 |
| 1167 | A→H2 | strong | `math-calculus-18` → `materials-physical-chemistry-04` | 合理：偏导/全微分→热力学基本方程 |
| 1168 | A→C1 | strong | `math-calculus-19` → `econ-microeconomics-05` | 合理：条件极值/拉格朗日→效用最大化 |
| 1169 | A→G | medium | `math-linear-algebra-06` → `mechanical-theoretical-mechanics-02` | 合理：线性方程组→平面力系平衡求解 |
| 1171 | A→E2 | medium | `math-probability-statistics-01` → `biology-genetics-13` | 合理：概率乘法/条件概率→HWE 与携带者风险 |
| 1221 | D1→D2 | strong | `psychology-experimental-07` → `education-research-methods-08` | 合理：实验设计/变量控制→教育实验设计 |

#### 4.2.3 跨组 related（32 条；已删 1 条，旧号>1349 的边号 −1）

| 边号 | 组 | 强度 | 边 | 判断 |
|---:|---|---|---|---|
| 1238 | C2→C1 | strong | `accounting-financial-management-03` → `finance-investments-04` | 合理：两课程 CAPM 同主题 |
| 1240 | C2→C1 | strong | `accounting-financial-management-05` → `finance-corporate-03` | 合理：资本预算指标同主题 |
| 1241 | C2→C1 | strong | `accounting-financial-management-06` → `finance-corporate-05` | 合理；**重复边保留首现**（C1 note，详见 §2.2） |
| 1244 | C2→C1 | strong | `accounting-financial-management-08` → `finance-corporate-06` | 合理：资本结构/MM 同主题 |
| 1257 | E2→H2 | medium | `biology-biochemistry-01` → `materials-organic-chemistry-13` | 合理：蛋白质/核酸结构跨课程对应；与 #681 同对 |
| 1258 | E2→F | strong | `biology-biochemistry-01` → `medicine-biochemistry-01` | 合理：蛋白质结构层次对应 |
| 1259 | E2→F | strong | `biology-biochemistry-08` → `medicine-biochemistry-04` | 合理：三羧酸循环对应 |
| 1274 | E2→F | medium | `biology-immunology-13` → `medicine-pathology-05` | 合理：免疫病理对照；与 #149 同对 |
| 1277 | B1→B2 | medium | `cs-computer-networks-03` → `ee-communication-03` | 合理；**重复边保留首现**（B1 note，详见 §2.2） |
| 1286 | C1→C2 | medium | `econ-microeconomics-12` → `management-principles-07` | 合理：市场结构/竞争政策→五力/战略分析 |
| 1287 | C1→C2 | medium | `econ-microeconomics-12` → `management-principles-08` | 合理：行业结构→竞争战略 |
| 1289 | D2→H1 | strong | `education-history-08` → `politics-history-02` | 基本合理：洋务/戊戌主体重叠；清末新政超出目标 02 的 scope，note 已作背景说明，可接受但宜限定 |
| 1291 | D2→H1 | medium | `education-history-09` → `politics-history-04` | 合理：新文化运动/五四背景；目标 04 含新文化运动 |
| 1293 | D2→H1 | strong | `education-principles-04` → `politics-xi-thought-07` | 合理（桥接边）：教育现代化/教育公平↔教育科技人才战略，主题直接相关 |
| 1299 | D2→D1 | strong | `education-psychology-02` → `psychology-development-04` | 合理：皮亚杰认知发展共同核心 |
| 1300 | D2→D1 | strong | `education-psychology-11` → `psychology-education-09` | 合理：学习迁移同主题 |
| 1301 | D2→D1 | strong | `education-psychology-15` → `psychology-development-08` | 合理：品德发展/道德发展对应 |
| 1303 | D2→D1 | strong | `education-research-methods-09` → `psychology-experimental-06` | 合理：实验效度/额外变量控制对应 |
| 1322 | G→D1 | strong | `english-02` → `psychology-general-08` | **偏宽/强度偏高**：句法分析与“语言与言语”的句子加工确有交集，但跨学科相关不足以评为 strong；建议降为 medium/weak 或在 note 限定共同子主题（桥接边；note 已声明非先修） |
| 1331 | E1→H1 | strong | `law-civil-15` → `politics-morality-law-08` | 合理：侵权责任/网络侵权→法律权利与义务、网络空间法治 |
| 1335 | E1→H1 | strong | `law-constitution-04` → `politics-xi-thought-05` | 合理：人民代表大会制度↔全过程人民民主 |
| 1338 | E1→H1 | strong | `law-constitution-13` → `politics-morality-law-10` | 合理：宪法监督/合宪性审查→宪法基本制度与依法治国 |
| 1346 | E1→H1 | strong | `law-jurisprudence-12` → `politics-morality-law-06` | 合理：法与道德↔道德基本理论 |
| 1347 | E1→H1 | strong | `law-jurisprudence-14` → `politics-xi-thought-08` | 合理：法治/依法治国同主题 |
| **1349** | E1→H1 | strong | `law-legal-history-10` → `politics-history-03` | 合理：清末新政/预备立宪→辛亥革命历史背景；即第一轮的旧 #1350（旧号整体 −1）；第一轮指出的旧 #1349 `→ politics-history-02` 已删除，本边保留 |
| 1350 | E1→H1 | medium | `law-legal-history-11` → `politics-history-03` | 合理：辛亥革命→民国法制/六法全书 |
| 1351 | E1→H1 | strong | `law-legal-history-12` → `politics-history-06` | 合理：革命根据地法制↔新民主主义革命道路/三大法宝 |
| 1367 | C2→H1 | medium | `management-principles-03` → `politics-morality-law-07` | 合理：企业社会责任/管理伦理↔职业道德 |
| 1382 | H2→G | strong | `materials-mechanical-properties-04` → `mechanical-materials-mechanics-03` | 合理：拉伸性能指标↔材料拉压力学性能 |
| 1383 | H2→G | medium | `materials-mechanical-properties-08` → `mechanical-materials-mechanics-11` | 合理：断裂韧性↔强度理论（互补失效判据） |
| 1384 | H2→G | strong | `materials-mechanical-properties-09` → `mechanical-machine-design-02` | 合理：疲劳性能/设计↔交变应力/疲劳强度 |
| 1390 | H2→G | medium | `materials-science-09` → `mechanical-materials-mechanics-03` | 合理：滑移/孪生/塑性变形↔拉伸力学性能 |

### 4.3 指定桥接边（8 条）与连接背景

草稿 notes 记录三次“补桥”：D2 教育学原理原为孤立分量，新增 3 条 related（其中 #1293 跨组到政治）；G 英语 12 点原为独立分量，新增 2 条跨组边（#1113、#1322）；H2 色谱原为独立分量，新增 2 条内部边（#617、#1373）。删边后最终全图仍为 1 个连通分量，桥接边全部保留：

| 边号 | 桥接类别 | 边 | 判断 |
|---:|---|---|---|
| 1293 | 教育学原理↔政治 | `education-principles-04` ↔ `politics-xi-thought-07`（related strong） | 合理：两端分别从教育社会功能/现代化与教育科技人才战略谈教育，主题直接；strong 可接受 |
| 1113 | 英语↔教育 | `education-psychology-13` → `english-05`（appliesTo medium） | 基本合理：学习策略（精加工、组织、元认知）可用于阅读细节定位/信息整合/理解监控；note 明确不表示先修；属方法迁移而非硬依赖 |
| 1322 | 英语↔心理 | `english-02` ↔ `psychology-general-08`（related strong） | **偏宽**：句法层级分析与语言/言语的句子加工、语言理解有交集，但“strong”偏高；建议 medium/weak 或缩小 note 的共同主题（见 §5.3） |
| 617 | 色谱↔分析化学其余点 | `materials-analytical-chemistry-01` → `-13`（prerequisite medium） | 合理：误差/有效数字/数据处理→色谱定量（标准曲线、内标/外标、峰面积） |
| 624 | 色谱↔分析化学其余点 | `materials-analytical-chemistry-13` → `-14`（prerequisite strong） | 合理：色谱保留/塔板/分离度→气相色谱条件优化 |
| 625 | 色谱↔分析化学其余点 | `materials-analytical-13` → `-15`（prerequisite strong） | 合理：色谱理论→HPLC 方法开发 |
| 1373 | 色谱↔分析化学其余点 | `materials-analytical-chemistry-09` ↔ `-13`（related medium） | 合理：UV-Vis 与色谱为互补的分离/检测手段（HPLC-UV 联用） |
| 1505 | 色谱↔分析化学其余点 | `materials-analytical-chemistry-14` ↔ `-15`（contrast strong） | 合理：气相色谱与 HPLC 在流动相、固定相、检测器与适用范围上差异明显 |

色谱三个点（`-13` 色谱分析基础、`-14` 气相色谱法、`-15` HPLC）在图中全部关联边恰好是上述 5 条，均在同一课程 `materials-analytical-chemistry` 内、无跨课程/跨组边；语义完整、方向合理。桥接边中仅 #1322 的强度值得复核，其余均合理。删边无关桥接，连通性不变。

### 4.4 低度节点抽查（全部 75 个度-1 节点的关联边均已阅读）

选择 15 条有代表性的度-1 节点关联边（边号为修订后编号；其余 60 条同样全部阅读；未发现必须修复的问题）：

| 边号 | 类型/强度 | 边 | 判断 |
|---:|---|---|---|
| 478 | prerequisite / medium | `finance-corporate-04` → `finance-corporate-10` | **偏弱**：note 仅称“项目现金流中的营运资本变动与短期财务管理相互衔接”，更像 related，且先修方向可商榷（营运资金概念亦可先于项目现金流）；建议复核 |
| 1305 | related / medium | `ee-analog-circuits-02` → `ee-analog-circuits-03` | 基本合理；note 称“可类比对比”，更贴近 contrast；与已有 contrast 类型边界略模糊，可考虑改成 contrast |
| 1503 | contrast / medium | `materials-analytical-chemistry-09` → `-10`（UV-Vis ↔ AAS） | 合理：分子吸收 vs 原子吸收，易混 |
| 1504 | contrast / medium | `materials-analytical-chemistry-09` → `-12`（UV-Vis ↔ 分子荧光） | 合理：吸收 vs 发射，适合对比 |
| 852 | prerequisite / medium | `mechanical-theory-of-machines-06` → `-14` | **偏宽**：目标 14 含棘轮、槽轮、不完全齿轮、凸轮式四类机构，只有凸轮式依赖凸轮设计；note 已限定“凸轮式间歇运动机构”，但 prerequisite 指向整点；建议改写 note/限定或改 related |
| 1424 | related / medium | `medicine-physiology-11` → `-13`（感受器/视听觉 ↔ 神经调节） | 合理：感觉器官与神经调节横向关联 |
| 1407 | related / medium | `medicine-biochemistry-12` → `-13`（基因表达调控 ↔ 信号转导） | 合理：信号通路调控基因表达，方向/类型合适 |
| 1375 | related / medium | `materials-inorganic-chemistry-01` → `materials-physical-chemistry-05` | 合理：稀溶液依数性↔多组分热力学/化学势 |
| 801 | prerequisite / medium | `mechanical-machine-design-02` → `-14`（交变应力/疲劳 → 弹簧） | 合理：弹簧疲劳强度校核需要交变应力知识 |
| 1214 | appliesTo / medium | `psychology-education-02` → `-11`（行为主义 → 技能形成） | 合理：练习/强化/反馈用于技能训练 |
| 317 | prerequisite / strong | `education-principles-01` → `-02`（研究对象/发展 → 教育概念） | 合理：学科框架先于基本理论 |
| 833 | prerequisite / strong | `mechanical-theoretical-mechanics-01` → `-02`（静力学公理/受力 → 平面力系） | 合理：受力分析先于平衡方程 |
| 470 | prerequisite / medium | `finance-corporate-01` → `-07`（目标/代理 → 杠杆/资本结构权衡） | 合理：目标与代理问题是权衡理论的基础 |
| 673 | prerequisite / medium | `materials-organic-chemistry-08` → `-12`（醛酮 → 糖类） | 合理：单糖含羰基/多羟基，糖类以醛酮化学为基础 |
| 975 | prerequisite / strong | `politics-mao-socialism-10` → `-11`（“三个代表” → 科学发展观） | 合理：中国特色社会主义理论体系脉络顺序 |

- 全部 75 个度-1 节点中，多数为课程末端/专门专题点（如 `materials-analytical-chemistry-10` 原子吸收、`mechanical-machine-design-14` 弹簧、`politics-mao-socialism-11` 科学发展观等），仅有一条先修或对比边在覆盖上可接受，不违反“每节点至少一条边”与连通要求。度-1 现象是网络密度选择，不是结构错误（提示见 §5.4）。

### 4.5 其他语义检查

- **appliesTo 全量 163 条**：全部阅读。方向整体遵循“方法/概念来源 → 应用场景”；未发现方向反置或把先修冒充应用的明确错配。可商榷的轻项：`#1109`（德育原则/方法 → 教师专业发展/师生关系，appliesTo 语义偏宽，更像 related）；`#1138`（法理学规则/原则 → 法律解释，方向见 §2.4 第 13 对）；`#1113`（学习策略 → 英语阅读，桥接、note 已声明非先修）。这些均属可接受或待确认，不是必须修复。
- **contrast 全量 68 条**：全部阅读。均有明确对比/易混理由（如自然选择/遗传漂变、UV-Vis/AAS、GC/HPLC、秦/汉法制、行为主义/认知理论、t 检验/方差分析等）；`#1468` note 用“辨析”表述对比自然选择/遗传漂变，语义成立；未发现明显错配。
- **最长 prerequisite 链 15 条**：全部阅读（`materials-inorganic-chemistry-02` → `-03` → `-09` → `materials-organic-chemistry-01` → … → `biology-biochemistry-06`）；内容上从化学热力学→平衡→酸碱→有机基础→烃→卤代烃→含氧衍生物→含氮→氨基酸/蛋白质→酶动力学/抑制，链条合理。3 条“跨章逆向”先修边（#57、#58、#59）单独见下。
- **章节顺序与先修方向不一致（3 条，待确认）**：`#57` `biology-biochemistry-12`（第 6 章 脂肪酸氧化与酮体）→ `-11`（第 5 章 物质代谢的整合与调节）；`#58` `-13`（第 6 章 脂质合成）→ `-11`；`#59` `-14`（第 6 章 氨基酸代谢）→ `-11`。内容上“整合与调节”确实需要脂质/氨基酸代谢知识，note 也这样解释，故不构成无环或语义错误；但若学习者按教材章序（第 5 章先于第 6 章）使用先修路径，会从第 6 章回到第 5 章。建议负责人确认是否将“物质代谢的整合与调节”后移/改章序，或将这 3 条改为 related/在范围卡注明“先学第 6 章后再整合”。
- **同课程/跨课程未纳入 530 重点集的其余 prerequisite/related**：结构上均已通过端点/无环/连边检查；未逐条做学科审核。已抽查的同课程先修顺序（如会计/金融、法学、心理学、机械、材料、生物等）未见明显倒置；短链/局部边均围绕“先基础后应用”组织。

### 4.6 语义抽查结论

- 在 530 条已读边中，**未发现新的结构性错接、方向反置或把明显无关主题写成先修的重大错误**；绝大多数边的 type/方向/note 与端点 title/scope/keyPoints 相符。
- **第一轮唯一的明确语义建议修正**（旧 #1349 `law-legal-history-10 → politics-history-02`）已于本轮删除并关闭；当前图中没有 `law-legal-history-10 → politics-history-02`，保留其准确替代边 `law-legal-history-10 → politics-history-03`（现 #1349，strong）。删除后 H1 仍 65/65 覆盖、全图仍单连通。
- **强度或类型可商榷、建议确认（非阻塞）**：`#1322`（跨学科 related 评为 strong 偏高，且是英语接入主图的桥接边）；`#481`/`#1493`（资本结构 MM → 股利政策 MM 的 prerequisite 依据偏弱，已有 contrast）；`#1138`（规则/原则 → 法律解释的 appliesTo 方向与 note 末句不完全一致）；`#478`、`#852`、`#482`、`#374` 等 prerequisite 理由偏弱/目标偏宽；`#1305`（related 与 contrast 边界）；`#1109`（appliesTo 偏宽）。这些均未达到“必须重映射/阻断”的程度，建议内容负责人在定稿时逐条确认。
- **结构观察**：3 条跨章逆向先修（#57–#59）内容可解释但与教材章序相反；75 个度-1 节点（7.9%）为单边叶子（网络密度选择，无孤立点）；两项均不违反任务规则。
- **桥接边**：#1293、色谱 5 条均语义合理；#1113 方法迁移合理；仅 #1322 强度偏高。桥接不是“为连通而硬凑”，但 #1322 应特别复核强度/范围。
- **重复边**：2 条均为 note 措辞差异、保留首现；没有类型/强度冲突；`relations.json.stats.duplicateNoteVariants=2` 已准确命名，旧 `conflicts` 字段已移除，第一轮的字段误读问题已关闭。

## 5. 问题清单与提示

### 5.1 阻塞问题（必须修复）

**无。** 第二轮复核及独立重算未发现任何节点/边数不符、未覆盖节点或组、未知端点、自环、同型重复边、对称关系未规范化、非法字段/枚举、prerequisite 环、非单连通、合并丢失/多出边、pilot 未纳入、关键文档数字或链接错误；也未发现本轮修订引入新问题。

### 5.2 已关闭项（第一轮 QA 提出，本轮确认修正）

| # | 第一轮问题 | 本轮复核证据 | 状态 |
|---:|---|---|---|
| 1 | 旧 #1349 `law-legal-history-10 → politics-history-02`（related medium）目标 02 的 scope 不含清末修律/预备立宪，属语义目标不匹配 | H1 草稿 97→96 条、跨组 5→4；H1 notes 第 1/2 条已记录删除理由；H1 草稿与全图均无该边；H1 仍 65/65 覆盖；全图 1530 边；准确边 `law-legal-history-10 → politics-history-03` 保留（现 #1349，strong） | **已关闭** |
| 2 | `GRAPH-VALIDATION.md` warning 只列 10/21 对多关系 | `validate-graph.mjs` 已去掉 `.slice(0,10)`，warning 标注“共 21 对”并完整列出；报告已重生成；独立解析 21/21 对，与图上顺序/类型一致 | **已关闭** |
| 3 | `group-e1-law.json` notes 写 128 条、实际 129 条 | notes 第 1 条已改“草稿共 129 条边”，与 `edges.length=129` 及同 notes 后续 83/129 一致 | **已关闭** |
| 4 | `relations.json.stats.conflicts=2` 易误读为关系冲突 | `build-full-graph.mjs` 改为 `duplicateNoteVariants`；全图 stats 现 `duplicateNoteVariants=2`、无 `conflicts`；两条重复边仅 note 不同、strength/source 相同，README/KNOWLEDGE-GRAPH“无类型/强度冲突”仍准确 | **已关闭** |
| 5 | 图统计与强度数需同步（1530 等） | README/KNOWLEDGE-GRAPH/GRAPH-VALIDATION 全部同步：1530 边、related 225、跨课程 285、跨方向 70、跨组 65、strong 805 / medium 725；旧数字无残留；README/KG 另追加 GRAPH-QA 链接与 530 条/34.6%、关闭项摘要，与报告一致 | **已关闭** |

### 5.3 仍开放的非阻塞建议（供定稿/迁移阶段确认）

1. **多关系对的两处较弱判断**
   - `#481`/`#1493`：`finance-corporate-06 ↔ finance-corporate-08` 的 `prerequisite` 以“同基于完美市场假设、先理解资本结构框架”为依据；股利 MM 与资本结构 MM 更像并列主题。建议确认是否只保留 `contrast`（#1493），或将 `prerequisite` 改为 `related`/补充更直接的依赖理由。C1 草稿 notes 第 4 条也把“MM 资本结构↔MM 股利政策”列为待审核边界。
   - `#566`/`#1138`：`law-jurisprudence-05 → law-jurisprudence-11` 的 `appliesTo` 方向（规则/原则 → 解释/推理）与 note 末句“解释方法用于规则适用”方向相反；`prerequisite` 已足以表达先修。建议只保留 `prerequisite`，或改写 appliesTo note/方向后再保留。
   - 其余 19 对多关系：先修/对比/相关/应用两种关系均能成立，属有意保留（与校验器 21 对计数一致）。

2. **3 条跨章逆向先修（#57、#58、#59，均 `biology-biochemistry` 第 6 章 → 第 5 章）**
   - 内容上 `-11` 物质代谢整合与调节依赖 `-12` 脂肪酸氧化、`-13` 脂质合成、`-14` 氨基酸代谢；notes 与 scope 支持这种依赖。但若按教材章序学习，先修边会从第 6 章回指第 5 章。
   - 建议：确认是否把整合点/章序后移，或将 3 条改为 related/在范围卡注明“先学第 6 章后再整合”；不构成 DAG 错误。

3. **可商榷/建议降级或补充理由的其他边**
   - `#1322` `english-02 ↔ psychology-general-08`：related **strong** 偏宽，建议 medium/weak 或限定共同主题（句子加工/语言理解）。
   - `#478` `finance-corporate-04 → finance-corporate-10`：prerequisite 理由仅为“相互衔接”，方向可商榷（更像 related）。
   - `#852` `mechanical-theory-of-machines-06 → -14`：目标点含四类间歇机构，仅凸轮式依赖凸轮设计；prerequisite 指向整点偏宽。
   - `#482` `finance-corporate-06 → finance-corporate-09`：note 仅称“相关”，资本结构理论与融资工具顺序在不同教材可不同；建议补直接依据或改 related。
   - `#374` `education-research-methods-11 → -14`：note 为“直接相关”，叙事研究报告是报告类型之一，依赖较弱。
   - `#1305` `ee-analog-circuits-02 → -03`：related note 偏“类比对比”，可考虑 `contrast`；`#1109` `education-principles-14 → -15`：appliesTo 偏宽（更像 related）。
   - `#775` `math-probability-statistics-02 → cs-machine-learning-06`：目标点同时含 kNN，贝叶斯先修仅覆盖朴素贝叶斯部分；属常见目标点合并导致的轻度过宽，可接受。
   - 以上属编辑取舍，均未达到“明显错配/必须修复”，不影响图结构与覆盖；建议内容负责人定稿时一并确认。

4. **`stats.warnings` 字段来源区分（未改，但非阻塞）**
   - `relations.json.stats.warnings=0` 是合并脚本的“组覆盖/跨组边”警告计数（本轮无）；校验器 `GRAPH-VALIDATION.md` 的 warning=1 是“同对多关系”提示，两者不是同一统计。字段 `conflicts` 已改名关闭；建议在字段说明/文档中注明 `warnings` 的来源，避免读者把 `warnings:0` 与“0 error / 1 warning”视为矛盾。

### 5.4 非阻塞观察与提示

- **度-1 节点 75 个（7.9%）**：没有孤立节点、没有覆盖缺口；这些点多为课程末端专题（如原子吸收、分子荧光、弹簧、科学发展观等），仅由一条先修/对比边接图可以接受。若希望后续学习路径/推荐更丰富，可按 §4.4 的偏弱边复核后适当补边；当前无需为“每点多条边”额外造边。
- **原始 1532 vs 最终 1530**：差值完全由 2 条跨组重复 `related` 边造成（两条均跨课程、跨方向）；文档的 285/70/65 与最终图一致，不要用原始草稿合计误读为文档错误。原始跨课程/方向/组为 287/72/67。
- **H1 修订后**：H1 草稿 96 条、跨组边 4 条；H1 65 个考点全部覆盖；E1→H1 准确边保留；全图仍单连通；H1 组 notes 与图一致。未发现删边导致新的覆盖/连通/重复问题。
- **桥接合理性**：教育学原理、英语、色谱三处此前分量的接入均有草稿 notes 记录，最终图连通且桥接内容大多可解释；仅 #1322 强度偏高，建议一并向内容负责人确认。
- **文档与查询示例**：KNOWLEDGE-GRAPH 的 `math-calculus-07` 查询示例与全图实际精确一致（先修 `math-calculus-01`、后续 `math-calculus-08/09`、易混 `math-calculus-09`）；README/KNOWLEDGE-GRAPH 中的示例边（01→02 prerequisite、05↔06 related、07↔09 contrast、03→13 appliesTo）均存在；seed_catalog 的 4 学段/28 星系/128 点、96 点有链接/124 记录/62 对/每点最多 2/双向同星系均核对成立。
- **pilot**：15 条全部原样保留；17 个涉及节点（1.8%）与 15 条边的类型 11/2/1/1、跨课程 1、跨方向 0、1 对多关系均与 GRAPH-PILOT-VALIDATION 一致。
- **草稿规模**：13 组草稿原始边数均 ≥ 本组点数；A 草稿未重复 pilot；`groups.json` 的 13 组点数与 taxonomy 实际一致；H1 96/跨组 4、E1 129 的 notes 与草稿实际一致；其余草稿边数/类型统计与 notes 相符。
- **本报告仅做 QA**：未改任何边、草稿、文档或脚本；建议修订项由对应负责人决定后在后续小轮次处理。

## 6. 最终结论

**PASS（第二轮定向复核后；结构、合并、统计、文档数字与覆盖均通过；无必须修复的结构性问题，无新增问题）。**

独立复核确认：949 个节点全部被边覆盖（100%）、13/13 组覆盖；**1530** 条边，类型 prerequisite 1074 / related 225 / contrast 68 / appliesTo 163，强度 strong 805 / medium 725；无未知端点、无自环、无重复同型边；对称关系全部 `from < to`；字段/枚举合法；全局 prerequisite 无环（额外检查 prerequisite+appliesTo 合并有向图也无环）；整图 1 个无向连通分量（949 节点）；原始 1532 条（15 pilot + 1517 草稿）去重 2 条后与 `relations.json` 完全一致；跨课程 **285**、跨方向 **70**、跨组 **65**、21 对多关系与 2 条重复边均与文档一致（重复边仅 note 差异，保留首现；`duplicateNoteVariants=2`，无旧 `conflicts` 字段）。README、KNOWLEDGE-GRAPH、GRAPH-VALIDATION、GRAPH-PILOT-VALIDATION、DRAFTING-GUIDE、seed 相关声明与全部文档链接均通过独立核对；校验 warning 完整列出 21 对。

本轮关闭项：**旧 #1349 H1 语义不匹配边已删除且不再存在**（H1 96 条/跨组 4、全图无该边、准确替代边保留）；**warning 已完整列出全部 21 对**；**E1 notes 128→129 已修正**；**`stats.conflicts` 已更名 `duplicateNoteVariants`**；**1530/225/285/70/65 及 strong 805 / medium 725 等统计已全部同步**。

仍开放的非阻塞建议：多关系对 #481/#1493、#566/#1138 的较弱判断；#57–#59 跨章逆向先修；#1322/#478/#852/#482/#374/#1305/#1109 等偏弱边；`stats.warnings` 字段来源说明；75 个度-1 节点的网络密度观察。这些均可局部处理/确认，不改变本报告的 PASS 结论。
