# 职业教育知识网络（网状关联）方案 · 追加

> 日期：2027-01-01  
> 状态：**第一阶段全量关系图已完成（361 个知识节点 / 740 条关系边 / 结构校验 PASS）；独立 QA 已通过（PASS，0 阻塞问题）**。本文件把大学重构方案中的知识网络数据结构引入职业教育阶段；已为第一阶段 361 个知识节点建立只读节点清单与 740 条类型化关系边；**不改动** v1、`extension/`、`v2/`、`jobs/` 的题库、分类或验证结论。落地结果、节点分组与遗留问题见文末第 5–6 节；方案正文保留，其中“尚未创建 / 尚未标注”等表述以文末落地结果为准。

## 1. 当前职教知识点的保存方式

职教部分已有四个层次，本方案先区分“知识节点”和“岗位节点”：

| 层 | 文件/目录 | 节点数 | 节点 ID / 引用形式 | 说明 |
|---|---|---:|---|---|
| v1 种子 | `voc-*/bank/points/*.json` 与 `points/` | 25 | 原种子 ID，如 `voc-*`、`tech-*` 等 | 有静态题（每点 3 题） |
| 通识扩展 | `extension/bank/points/*.json`、`extension/taxonomy.json` | 48 | `ext-*` | 8 大类 / 48 点，有静态题 |
| v2 专业章节 | `v2/points/*.md`、`v2/bank/points/<courseId>/*.json`、`v2/taxonomy.json` | 288 | `v2-<courseId>-<两位章节号>` | 16 方向 / 48 门课程 / 每课 6 章，有静态题；**知识节点主来源** |
| 岗位（jobs） | `jobs/points/<jobId>.md`、`jobs/job-index.json` | 80 个岗位 | `job-*` | 岗位画像；每岗 24 道岗位专项题，并映射 3 门课程（`mappedCourses`）；**是岗位节点，不是知识点** |

与“知识网络”有关的数据现状：

- v1 的 25 个点中，19 个点在共享 `seed_catalog-v3.json` 里有 `relatedPointIds`，共 22 条记录（折合 11 对双向关联）。它是星图用的无类型、同星系、双向对称关联，不等于先修/对比/应用边。
- `extension/` 的 48 个 `ext-*` 点和 `v2/` 的 288 个章节点有范围/题目，但**没有点对点的类型化关系**。
- `jobs/` 已有岗位 → 关联课程的映射（`mappedCourses`、`job-index.json`），但这是“岗位—课程”的业务映射，不是知识点之间的关系，也不是本方案四类关系里的 `appliesTo`；不要直接把它当成知识边。
- v1、extension、v2 之间可能存在主题重叠（同一岗位/课程的不同层次），当前用不同的 ID 和层分开保存；是否及如何做跨层等价映射，需要后续单独确认。

**结论**：职教同样是“多层知识树 + 文本 + 旧星图无类型关联 + 岗位课程映射”，尚无统一的知识点关系图。

## 2. 采用的网络方案

沿用大学方案的四类关系，机器可读注册表已追加到本目录：[graph/relation-types.json](graph/relation-types.json)。

| type | 中文 | 方向 | 说明 |
|---|---|---|---|
| `prerequisite` | 先修/前置 | 有向、必须无环 | 先学 from，再学 to |
| `related` | 主题相关 | 无向 | 横向联系、一起复习 |
| `contrast` | 易混对比 | 无向 | 对比辨析、错因关联 |
| `appliesTo` | 方法/概念应用 | 有向 | from 的方法/概念用于 to |

数据组织与原大学方案一致：

- **节点**：从既有知识层读取，不重复保存标题/范围；建议先以 `v2-*` 章节知识点为第一优先（口径最整齐、字段最完整），再加入 v1 与 `ext-*`。
- **边**：单独存 `graph/relations.json`（尚未创建），只引用节点 ID；一个权威副本，不写进两端；
- **层级/跨层**：方向 → 课程 → 章节、岗位 → 课程 → 章节等继续由原有 v2/jobs 数据表达；四类边只表达知识点之间的语义关系；
- **岗位节点**：80 个 `job-*` 建议保留为独立节点类型/独立岗位图；若要表达“岗位需要哪些知识点”，应新增关系类型（例如 `jobRequires`）并另行审批，不能借用 `appliesTo` 造成语义错位；
- **旧 `relatedPointIds`**：保留原星图用途；若要导入，转成新图的 `related` 边并人工确认。

完整 schema、字段、校验规则和查询方式见 [大学知识网络方案](../university/restructure/KNOWLEDGE-GRAPH.md)。

## 3. 建议的落地顺序

1. **第一阶段：361 个知识节点**（v1 25 + `ext-*` 48 + `v2-*` 288）。建议先从 v2 的 288 个章节点补齐，先修边严格遵循“课程内章节顺序 + 真实先修”；再补 v1/extension 的跨层关系。
2. **第二阶段：岗位层**。先独立维护 `job-*` 岗位节点与 `jobRequires` 类映射（需要新增类型与校验），不要把岗位节点混入知识点的 `prerequisite` 图。
3. **验证**：沿用节点存在、类型白名单、对称边唯一、先修无环、全节点覆盖规则；编写职教版校验器后再写 `relations.json`。

## 4. 本阶段边界

- 本目录只追加了方案文档与 [graph/relation-types.json](graph/relation-types.json)；**没有生成职教版 `relations.json`，没有改动既有题目、范围卡、v2/jobs 分类或验证报告**。
- 岗位特殊字段（岗位画像、证书、模拟卷）与知识网络无关，继续按 jobs 层现有约定保存。

## 5. 第一阶段落地结果（2027-01-01）

### 5.1 产物与状态

| 文件 | 状态 | 说明 |
|---|---|---|
| [graph/nodes.json](graph/nodes.json) | 已生成 | 只读节点清单：361 个知识节点（25 个 v1 种子 + 48 个 `ext-*` + 288 个 `v2-*`），按 16 个方向 / 75 门课程 / 315 章分组；节点源未改动 |
| [graph/relations.json](graph/relations.json) | 已生成 | 边唯一权威副本：740 条，`status: "full"`，四类关系，`source` 全部为 `editorial` |
| [tools/validate-graph.mjs](tools/validate-graph.mjs) | 已新增 | 从大学版适配的校验器（六字段必填、361 节点、无环、覆盖、连通、stats 重算比对等） |
| [reports/GRAPH-VALIDATION.md](reports/GRAPH-VALIDATION.md) | 已生成 | 校验器生成：**PASS（error 0 / warning 0）** |
| [reports/GRAPH-QA.md](reports/GRAPH-QA.md) | 已生成 | 独立 QA 报告（由未参与标注的独立 QA 撰写；结论 **PASS（0 阻塞问题）**；7 组非阻塞建议见报告 §6） |

- 校验命令：`node tools/validate-graph.mjs --write-report`（在 `vocational/` 下运行）；终端与报告均为 PASS。
- 独立 QA：**已完成，结论 PASS（0 阻塞问题）**；独立重算全部结构、全量回读 361 个节点源、越界/哈希核对、校验器交叉验证与 21 项变异测试、全量通读 740 条边并正式抽样 300 条（40.5%，含全部 116 条跨方向、全部 9 条 contrast、全部 14 条 appliesTo）；7 组非阻塞建议保留，无返修项；报告见 [reports/GRAPH-QA.md](reports/GRAPH-QA.md)。
- 节点 ID / 标题逐字来自现有源：v1 取 `voc-*/bank/points/*.json` 的 `pointId` / `topic`；`ext-*` 取 `extension/taxonomy.json` 的 `id` / `title`；`v2-*` 取 `v2/taxonomy.json` 的 `v2-<courseId>-<两位章号>` 与章 `title`。已全量比对 361 个节点的 ID、标题与 `sourceFile`，0 差异。

### 5.2 图统计（与 `relations.json` 的 `stats` 及校验器实测一致）

| 项目 | 结果 |
|---|---:|
| 节点 | 361（v1 25 / extension 48 / v2 288） |
| 边 | 740 |
| 关系类型 | prerequisite 370、related 347、contrast 9、appliesTo 14 |
| 强度 | strong 228、medium 512、weak 0 |
| 来源 | editorial 740、legacy-related 0、derived 0 |
| 跨课程边 | 329 |
| 跨方向（跨学科）边 | 116 |
| 无向连通分量 | 1（最大分量 361，覆盖全部节点） |
| 孤立点 / 未覆盖节点 | 0 / 0 |
| prerequisite 有向环 | 无 |
| 同一对节点多种关系 | 0 对 |
| stats 与实测 | 一致 |

### 5.3 节点分组口径

- `direction`：直接采用 `v2/taxonomy.json` 的 16 个专业方向（`soft`、`net`、`data`、`elec`、`mech`、`auto`、`acct`、`ecom`、`log`、`mkt`、`nurse`、`elder`、`tour`、`hotel`、`digi`、`career`）。
- `course`：v2 的 48 门课程原样保留；v1 种子按专业方向归入 12 门 `v1-*` 课程（如 `v1-soft` 程序与数据基础、`v1-elec` 电工电子与电气控制）；`extension` 按方向归入 15 门 `ext-*` 课程（`ext-it` 拆入软件/网络/数据，`ext-biz` 拆入会计/电商/物流/职业素养，`ext-health` 拆入护理/养老，`ext-tourism` 拆入旅游/酒店；`ext-hr` 单独成课）；合计 **75 门课程**。
- `chapter`：v2 的 288 个章节原样保留；v1 与 extension 各用 1 个占位章（“v1 种子知识点”“通识扩展知识点”），共 **315 章**。
- 分组仅用于节点清单读取、全量覆盖与跨课程/跨方向统计，不改变节点 ID、标题或归属源文件；v1/ext 的归入是“按专业方向就近分组”，不是新增业务分类。
- 各方向节点层构成见 [reports/GRAPH-VALIDATION.md](reports/GRAPH-VALIDATION.md) 的“节点分组”表。

### 5.4 语义标注与边界

- 740 条边全部经人工逐条核对并标注理由（`source: "editorial"`）；没有使用标题相似度、词向量或自动生成规则产出边；`legacy-related` 与 `derived` 均为 0 条。
- 未把 `v1Links`、旧 `relatedPointIds`、`anchorId`、`mappedCourses`、同章/同题组关系直接当作语义边；v1/ext 节点只按内容与真实存在的 v2/ext/v1 节点建立 prerequisite / related / contrast / appliesTo 关系。
- 未复制大学边（ID 体系与学段不同，全部独立标注）；未跨学段建边；未新增或修改 `graph/relation-types.json`，仅使用注册表中的四类关系。
- 80 个 `job-*` 岗位节点未写入 `nodes.json`、未作边端点；`jobs/` 的 `mappedCourses` 未被用作知识边；岗位层留待第二阶段（如需岗位边，另审批 `jobRequires` 等新类型）。
- 未修改任何题目、范围卡、`taxonomy*.json`、`v2/`、`extension/`、`jobs/` 及既有验证/报告文件；`nodes.json` 只是只读镜像，节点权威来源仍是现有题库与分类文件。
- `ext-tourism-study-tour` 仍按内容与真实节点建边（6 条：`ext-tourism-culture`、`ext-tourism-safety`、`ext-tourism-travel-agency`、`v2-tour-guide-02`、`v2-tour-guide-03`、`voc-tourism-guiding`），未使用断链目标，也未创建 `voc-tourism-safety`。
- 独立 QA 已按本节口径通读全部 740 条边并抽查；对“课程顺序型先修”的严格性提出 N1 非阻塞建议（详见 `reports/GRAPH-QA.md` §6），当前不要求返修。

### 5.5 越界与哈希核对

- 开工前已记录 `vocational/` 既有 1787 个文件的 SHA-256 清单：`F:\Study\qingxue-work\1.9.6\hash-before-vocational.txt`。
- 本次新增：标注者产出 4 个（`graph/nodes.json`、`graph/relations.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`，均属规范 §1.2 允许）+ 独立 QA 报告 `reports/GRAPH-QA.md`（第 5 个，允许）；修改（1 个，允许）：`KNOWLEDGE-GRAPH.md`（仅状态行与本节/第 6 节追加，以及 QA 通过后的 QA 状态同步）。其余既有文件 0 改动、0 删除。独立 QA 的哈希核对结果：基线 1787 个既有文件中仅 `KNOWLEDGE-GRAPH.md` 被修改，新增 4 个（QA 报告写入后第 5 个），归档基线与源一致，§1–§4 正文逐行未改。
- 未改动 `_shared/`、其它学段目录、`jobs/`、v1/extension/v2 题库或验证报告；未写入 Android 仓库、题库归档、发布仓库或官网；未运行任何发布/构建脚本。

## 6. 遗留问题与后续

1. **既有数据断链（只记录、未修复）**：`extension/taxonomy.json` 的 `v1Links` 中 `ext-tourism-study-tour → voc-tourism-safety` 指向不存在的 `voc-tourism-safety`（`TAXONOMY.md` 与 `extension/points/ext-tourism-study-tour.md` 也引用了该目标）。本阶段未创建 `voc-tourism-safety` 节点或任何相关边，也未修改 `v1Links`；`ext-tourism-study-tour` 仍正常按内容与真实节点建边（见 5.4）。该问题需由负责人另行处理既有数据，建议同时记录到独立 QA 报告。
2. **旧 `relatedPointIds`**：v1 的 25 点中 19 点保留旧星图的无类型双向关联（11 对），本阶段未导入为 `legacy-related` 边；旧星图用途不变。若后续需要导入，应人工确认目标节点并保持 `source: "legacy-related"`，不得标为 `prerequisite`。
3. **80 个 `job-*` 岗位节点**：保留在独立岗位层；未将 `mappedCourses` 当作语义边。第二阶段如需“岗位—知识/课程”图，须先审批新关系类型并同步更新注册表、校验器与查询代码。
4. **独立 QA（已完成）**：由未参与标注的独立 QA 执行并出具 `reports/GRAPH-QA.md`；结论 **PASS（0 阻塞问题）**。独立重算结构（361 节点 / 740 边 / 四类分布 / 覆盖 / 连通 / 无环 / stats 一致）、全量回读 361 节点源、越界与归档基线哈希、校验器交叉与 21 项变异测试（20/21，唯一 GAP 为非阻塞的 v2 标题回读）、全量通读 740/740 条边、正式抽样 300 条（40.5%）。7 组非阻塞建议（N1 先修边界、N2 note 重复、N3 同名节点、N4 v1Links 重合观察、N5 note 具体化、N6 校验器标题回读缺口、N7 语义口径/外部核验风险）保留，无未关闭阻塞、无返修项；后续如调整边/节点清单/校验器，需重跑校验与独立 QA。
5. **语义口径提示（供 QA 重点抽查）**：同一课程内“章节顺序”仅在确有先修依赖时标为 `prerequisite`，其余相邻主题用 `related`/`contrast`；v1 种子与 v2 章节的同主题进阶关系按 `related` 处理而非硬先修；v1/ext 的方向归入仅用于分组统计。上述口径如 QA 认为需调整，可按 QA 意见修订边或分组说明，但不应改动节点源文件。
