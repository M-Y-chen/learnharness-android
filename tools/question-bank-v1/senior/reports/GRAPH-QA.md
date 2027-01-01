# 高中知识网络第一阶段关系图：独立 QA 报告（第二轮复核终稿）

- 学段：高中（`senior`）
- 首轮 QA：2027-01-01 20:03–20:16（Asia/Shanghai），结论 **FAIL（需修复）**，报告版本 SHA-256 `97ccc73ffb25986247a2a419aee1e14bd1c58abab9cd8ec36827e52091708c72`（73436 字节）
- **第二轮 QA：2027-01-01 20:19–20:26（Asia/Shanghai）**；本版为**终稿**，结论 **PASS（0 阻塞）**；首轮记录完整保留于 §9
- 验证者：**senior-graph-qa**（独立 QA；未参与节点清单、边标注、校验器编写/加固、校验报告或 `KNOWLEDGE-GRAPH.md` 落地节撰写；首轮与第二轮均由同一独立 QA 完成）
- 复核对象：`senior/graph/nodes.json`、`senior/graph/relations.json`、`senior/tools/validate-graph.mjs`、`senior/reports/GRAPH-VALIDATION.md`、`senior/KNOWLEDGE-GRAPH.md`；对照 `senior/graph/relation-types.json`、开工哈希基线、旧 `relatedPointIds`、`v1Links`、v1 点题库/范围卡、extension taxonomy、大学参照与首轮数据快照。
- 写入范围：**仅本文件 `senior/reports/GRAPH-QA.md`**。第二轮复核未修改 `nodes.json`、`relations.json`、`validate-graph.mjs`、`GRAPH-VALIDATION.md`、`KNOWLEDGE-GRAPH.md`、`relation-types.json`、任何题库/节点源、校验器或文档；未运行 build/部署/Git。第二轮临时脚本与中间结果全部在 `%TEMP%\senior-graph-qa-20270101\`，未放入 `senior/`。
- 当前被审数据快照（第二轮期间未变）：`graph/relations.json` `66e4e71f3f6124ddd17cc26b356df47f507ef5ce376ed180c0238cccee86d051`；`graph/nodes.json` `f6455c8477b60817a59dc6f84a78d8054714e34e0acc4f74ef3787b7da5f6e99`；`tools/validate-graph.mjs` `2dea6e584494a73ad408f3315ee6756ef7c2f4f7dd4a60f60665c4622d1a371a`；`reports/GRAPH-VALIDATION.md` `d1cf029e6e9a35eff5491f1f924482af61181fbe86456cb22b856b4ffe326d54`；`KNOWLEDGE-GRAPH.md` `2f2765f148f0c024868a7704ec42e49100ca6d82a75113d5cf3f6241838e1513`；`graph/relation-types.json` `0e675e488ecd7e5d571d3939ffc250d6bad4e4e7cf7b232604312128b4107ffb`（与基线同哈希，未改）。

## 0. 第二轮结论摘要

| 维度 | 复核结果 |
|---|---|
| 首轮阻塞 | **已关闭**：#153 已由 `prerequisite/strong` 改为 `related/medium` 并重写 note（明确“唯物论部分是基础、认识论不构成整体先修”）；第二轮独立判定语义成立，无阻塞 |
| 结构 | **全部通过**：198 节点（36 v1 + 162 gext，未变）；242 边；byType **93/120/8/21**；strength **56/186/0**；source **234/8/0**；跨课程 47、跨方向 26；同对多 0；连通分量 1（最大 198）；孤立点 0；先修无环（93 条，Kahn/DFS 198/198）；对称边 128 条全部 `from<to`；无自环/同型重复/未知端点；`stats` 11 项与实测、`GRAPH-VALIDATION.md`、`KNOWLEDGE-GRAPH.md §5` 全部一致 |
| 非阻塞 N1 | **已关闭**：19 条 v1↔gext 跨层 related 的 note 已全部具体化（83–124 字符，逐条对应 v1 侧重点与 gext 范围）；#89/#114/#208 新 note 准确，旧模板套语移除；无事实错误 |
| 非阻塞 N2 | **保留为非阻塞观察项**（不影响 PASS）：未新增 v1 独立边；17 个 v1 节点仍仅靠 19 条跨层 related 覆盖，31/36 个 v1 有 v1↔gext 边、23 个 v1 节点的全部边为 v1↔gext、50 个度 1 节点中 22 个为 v1 种子。结构未变；note 具体化后语义依据已成立，覆盖/连通满足规范；是否需要后续补边属可选优化 |
| 非阻塞 N3 | **已关闭**：#40 已由 `related/strong` 降为 `related/medium`；全图无 `related/strong`，无 weak；强度均在建议带内 |
| 非阻塞 N4 | **已关闭**：#53/#54 的 note 已改为语法填空具体任务机制；`appliesTo` 保留，方向与任务依据成立 |
| 非阻塞 N5 | **已关闭**：#6/#7/#18/#58/#60/#237/#139/#141 的 note 已具体化；类型未改；#139/#141 的“知识→实验”方向已写明依据；未发现新的事实错误 |
| 非阻塞 N6 | **已关闭**：加固真实生效并核验；基线 PASS；报告重生成逐字节一致；**48 项变异测试**：44 项应失败全部 FAIL，4 项应通过全部 PASS；未引入新问题（详见 §6） |
| 非阻塞 N7 | **已关闭**：`GRAPH-VALIDATION.md` 已由加固校验器重生成并与代码/数据一致；KG 数字、状态、§5.3/§5.4/§6 已同步；§1–§4 原文未改；KG 状态行/§5.4 现为“待第二轮复核”（复核时点准确，按负责人计划在本报告后更新为最终 QA PASS） |
| 越界 | `senior/` 无越界：基线 933；修改仅 1（`KNOWLEDGE-GRAPH.md`，仅状态行 + 追加块 §5–§6）；新增 5（含 QA 报告）；其余 932 个基线文件一致；`relation-types.json` 逐字节未改；无临时残留。第二轮仅改写本 QA 报告；外部 junior 的 KG/QA 报告于 20:18–20:20 由并行工作更新，与 senior 无关（详见 §3） |
| 语义 | 沿用首轮固定种子 `20270101` 的 118 条样本（重新核验：仍满足全部配额与必查项）；新增定向复核 31 条变更边（其中 27 条在样本内，4 条 #6/#7/#40/#153 在样本外）；第二轮重点复核 **122 条不同边**；未变更的 211 条边与首轮逐字段一致，沿用首轮结论（首轮已全量通读 242 条）。**0 项阻塞** |
| **最终结论** | **PASS（0 阻塞）** |

**关键统计（当前，第二轮独立重算）**

| 指标 | 值 |
|---|---:|
| 节点 | 198（v1 36 + extension 162） |
| 边 | 242（与首轮同 242 个 `(from,to,type)` 键集合；边序/端点数不变；31 条字段变更、无增删） |
| byType | prerequisite 93 / related 120 / contrast 8 / appliesTo 21 |
| strength | strong 56 / medium 186 / weak 0 |
| source | editorial 234 / legacy-related 8 / derived 0 |
| 跨课程 / 跨方向 | 47 / 26 |
| 同对多关系 | 0 对 |
| 覆盖 / 孤立点 | 198/198（100%）/ 0 |
| 连通分量 / 最大分量 | 1 / 198 |
| 先修边 / 环 | 93 / 无（最长链 8；prerequisite+appliesTo 合并有向图也无环） |
| 节点度 | 最小 1 / 最大 8；度 1 节点 50 |
| 对称边 | related+contrast = 128 条，全部 `from<to` |
| 校验 | 作者校验器 PASS（error 0 / warning 0）；独立结构重算 0 error |

---

## 1. 复核范围、独立性、方法与局限

### 1.1 第一轮与第二轮的关系

- 第一轮 QA（20:03–20:16）结论 FAIL：结构/越界全部通过，但语义层 1 项阻塞（#153）与 7 项非阻塞建议（N1–N7）。第一轮报告版本 SHA-256 `97ccc73f…`、73436 字节，已由本终稿原地替换；其完整结论、阻断理由、抽样与越界记录保留于 **§9**。
- 标注者按首轮意见修订了 31 条边（29 条仅 note、#40 仅 strength、#153 type+strength+note）、加固了校验器、重新生成了校验报告并更新了 KG。第二轮 QA 于 20:19 开始；**未采信标注者的修复声明**，逐项独立验证。

### 1.2 第二轮方法

- **差异审计**：用首轮快照（`relations.round1.json`，即首轮 `relations.json`，SHA-256 `05635849…`）与当前文件逐边逐字段比对；确认 242 条边、端点与顺序、节点文件不变；精确列出 31 条变更边及字段。节点文件与首轮哈希相同（`f6455c84…`）。
- **独立结构重算**：重跑自写的 `verify_structure.py`（从原始 JSON/权威源重建，不复用作者校验器代码），重算节点、类型、强度、来源、跨课/跨方向、同对多、度、环、覆盖、连通、`stats` 等。
- **抽样与语义复核**：沿用首轮 118 条样本（种子 `20270101`），并在更新后的总体（242 边、93/120/8/21）上重新核验其类型/方向配额与必查项；对全部 31 条变更边做定向复核（含样本外 4 条），并重点核验 19 条 v1↔gext 跨层 related、#153、#40、#53/#54、#6/#7/#18/#58/#60/#237/#139/#141。将新 note 与 v1 题干、v1 范围卡（`senior-*/points/<id>.md`）及 gext 的 `scope/keyPoints` 对照。
- **校验器独立复测**：完整审阅加固后的 `validate-graph.mjs`（450 行）；复跑基线、重生成报告到临时路径并逐字节比对；在 `%TEMP%` 的独立副本上运行 **48 项变异测试**（不改动 `senior/` 任何被审文件），覆盖首轮 24 项、首轮 9 项 GAP 复测及 14 项新增加固探测。
- **越界与哈希**：对照 `hash-before-senior.txt`（933 条）；核对当前 938 个文件的新增/修改/删除；用归档中与基线哈希一致的 `KNOWLEDGE-GRAPH.md` 原件比对 §1–§4 正文；检查 `senior/` 无临时残留；抽查外部目录近期写入。
- **文档一致性**：逐项核对 `relations.json.stats`、`GRAPH-VALIDATION.md`、`KNOWLEDGE-GRAPH.md §5–§6` 的数值、状态与校验器覆盖声明是否与代码/实测一致。

### 1.3 独立性声明

- 本 QA 未参与首轮与第二轮的节点清单、边标注、校验器加固、校验报告生成或 KG 修订；第二轮未修改任何图/节点/校验器/校验报告/KG 文件。
- 结构统计全部独立重算；作者校验器只作为被审对象运行与变异测试；语义判断基于原始题库题干、v1 范围卡、extension taxonomy 的 scope/keyPoints、node/edge 数据与项目 syllabus 顺序，不采信作者“已修复/已人工确认”的声明本身。

### 1.4 局限

- 语义为“首轮全量通读 + 第二轮变更定向复核”：首轮已通读 242/242；第二轮对 31 条变更边逐条复核，未变更的 211 条因与首轮逐字段一致而沿用首轮结论。未逐题重解全部 198 个点，未请学科教师签字。
- 语义边界存在编辑口径差异（如“同主题不同粒度”与“独立语义边”的边界）；本报告将残余结构性观察列为非阻塞，并给出理由。
- 无法从文件系统证明标注过程（人工/LLM、v1Links 候选确认、是否运行 Git/发布脚本）；只能核验数据层事实。未访问远端官网/发布仓库；外部目录仅做本地 mtime 抽查。
- 第二轮抽样沿用首轮样本，未重新随机抽取；理由与配额复核见 §4.1；样本清单与算法可复现（附录 A）。

---

## 2. 第二轮结构复核（当前状态）

### 2.1 节点（未变）

- `nodes.json` 与首轮**完全一致**（SHA-256 `f6455c84…`）：198 节点（v1 36 + extension 162）；顶层 7 字段；`points[]` 恰 4 字段；`sources` 36 + 162 = 198；13 direction / 17 course / 58 chapter；ID 唯一、标题非空；无 `gks-*`/`jfine-*`/`job-*` 或其它学段节点。
- 首轮 198/198 权威源全量比对与 20 节点随机手核（10 v1 + 10 gext，种子 20270101）结论继续有效；节点源未改。

### 2.2 边与统计（第二轮独立重算）

- 242 条边，端点/顺序与首轮一致；31 条字段变更如下（无增删、无端点改变）：
  - **29 条仅 note**：#6、#7、#18、#41、#42、#43、#53、#54、#58、#60、#86、#87、#88、#89、#90、#111、#112、#113、#114、#115、#139、#141、#142、#143、#144、#145、#146、#208、#237；
  - **#40 仅 strength**：strong → medium；
  - **#153**：type prerequisite → related、strength strong → medium、note 重写。
- 顶层字段仍恰 8 项且值正确（`schemaVersion=1.0`、`generatedAt=2027-01-01`、`status=full`、`nodeSource=nodes.json`、`relationTypes=relation-types.json` 等）；`stats` 11 键齐全、与独立重算逐项一致。
- 逐边硬约束：242 条均六字段且非空；type 仅四类；端点全部存在；0 自环；242 个 `(type, from, to)` 键唯一；对称关系 128 条（related 120 + contrast 8）全部 `from < to`；0 同对多；无未知字段/枚举。`#153` 现 `from<to`（`gext-politics-dialectical-materialism` < `gext-politics-materialist-dialectics`），该节点对仅此一条边。
- 强度（按类型）：prerequisite strong 46 / medium 47；related strong 0 / medium 120；contrast strong 5 / medium 3；appliesTo strong 5 / medium 16；weak 0。**无 `related/strong`**；均在规范建议带内（prerequisite strong/medium；related/contrast medium/strong；appliesTo strong/medium）。
- note：242 条全部非空，长度 24–124（均值 44.2），无重复、无纯泛词；其中 19 条跨层 related 为 83–124 字符（详见 §5.2）；36 条超过 60 字符的“建议上限”（规范为建议，非硬约束；当前长 note 内容具体，可接受）。

### 2.3 覆盖、连通、先修无环、统计一致性

| 项目 | 独立重算 | `relations.json.stats` | `GRAPH-VALIDATION.md` | `KNOWLEDGE-GRAPH.md §5.2` | 一致 |
|---|---:|---:|---:|---:|---|
| nodes | 198 | 198 | 198（v1 36 + ext 162） | 198（36+162） | ✅ |
| edges | 242 | 242 | 242 | 242 | ✅ |
| byType | 93/120/8/21 | 93/120/8/21 | 93/120/8/21 | 93/120/8/21 | ✅ |
| strength strong/medium/weak | 56/186/0 | 56/186/0 | 56/186/0 | 56/186/0 | ✅ |
| source editorial/legacy/derived | 234/8/0 | 234/8/0 | 234/8/0 | 234/8/0 | ✅ |
| crossCourse | 47 | 47 | 47 | 47 | ✅ |
| crossDirection | 26 | 26 | 26 | 26 | ✅ |
| multiTypePairs | 0 | 0 | 0 对 | 0 对 | ✅ |
| components / largest | 1 / 198 | 1 / 198 | 1 / 198 | 1 / 198 | ✅ |
| warnings | 0 | 0 | 0（error 0 / warning 0） | 0 阻塞 warning | ✅ |
| 覆盖 / 孤立点 | 198/198 / 0 | — | 198/198（100.0%）/ 0 | 198/198 / 0 | ✅ |
| 度 min/max；度 1 | 1 / 8；50 | — | 1 / 8 | 1 / 8；50 | ✅ |
| 先修边 / 环 | 93 / 无（最长链 8） | — | 93 / 无 | 93 / 无 | ✅ |
| 分组 direction/course/chapter | 13/17/58 | — | 13/17/58 | 13/17/58 | ✅ |

- 独立 Kahn 与 DFS：prerequisite 93 条，198/198 处理，**无环**；最长先修链 8 条边；额外检查 prerequisite+appliesTo 合并有向图也无环（198/198）。
- 无向连通分量 1（198），孤立点 0；度分布与首轮一致：1:50、2:68、3:41、4:29、5:5、6:2、7:2、8:1。
- 除 `#153` 从 prerequisite 移出外，先修图其余结构与首轮相同；连通性由 `#153` 的 related 关系维持（该节点度仍为 1，未孤立）。
- **数值/文档一致性：第二轮未发现任何数值矛盾或统计不一致。** 首轮的数值（94/119/8/21、58/184/0 等）仅作为首轮记录保留于 §9，不再是当前状态。

### 2.4 作者校验器实跑与报告复现（第二轮）

- `node tools/validate-graph.mjs`：**PASS**；`198 个节点（v1 36 + extension 162）；本图涉及 198 个；边 242 条；跨课程边 47 条；跨方向边 26 条；error 0 / warning 0`；退出码 0；类型 93/120/8/21。
- `node tools/validate-graph.mjs --write-report --report=%TEMP%\...\GRAPH-VALIDATION.round2.regen.md`：退出码 0；与正式 `reports/GRAPH-VALIDATION.md` 的 SHA-256 均为 `d1cf029e6e9a35eff5491f1f924482af61181fbe86456cb22b856b4ffe326d54`，**逐字节一致**。
- 校验器覆盖与加固测试详见 §6；`GRAPH-VALIDATION.md` 对 §5.4 应有项目齐全（结论/error-warning、图/节点/注册表、节点/涉及/边、未覆盖、类型/强度/来源、跨课程/跨方向/分量/对多、已执行校验、错误、提示、说明、QA 指路），且“已执行校验”与实现逐项对应（13 个方向 ID、字段白名单、章号连续、sourceFile 映射、legacy/derived 规则等均已实现）。

---

## 3. 第二轮越界检查

### 3.1 SHA-256 基线与当前文件

| 项目 | 结果 |
|---|---|
| 基线文件 | 933 |
| 当前文件（本轮 QA 更新报告前） | 938 |
| 修改的基线文件 | **1**：`KNOWLEDGE-GRAPH.md`（允许；仅状态行 + 追加块 §5–§6，见 §3.2） |
| 删除的基线文件 | 0 |
| 新增文件 | **5**：`graph/nodes.json`、`graph/relations.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`、`reports/GRAPH-QA.md`（均允许） |
| 其它基线文件 | 932 个 SHA-256 与基线一致（0 改动） |
| `graph/relation-types.json` | 与基线同哈希 `0e675e48…`；mtime 15:44:21，未改 |
| `graph/nodes.json` | `f6455c84…`，与首轮/基线允许新文件一致（未在第二轮改动） |
| `senior/` 临时残留 | 无（全部脚本/中间产物在 `%TEMP%\senior-graph-qa-20270101\`） |

- 第二轮期间（20:19–20:24）`senior/` 的图/节点/校验器/校验报告/KG 均未发生变化；本 QA 只会在完成复核后改写 `reports/GRAPH-QA.md`。写入后复核：`senior/` 仍为 938 个文件；相对第二轮开始前快照，唯一变化为 `reports/GRAPH-QA.md`；其它 937 个文件逐一哈希不变。
- 首轮报告本身属于允许新增文件；本终稿原地更新它，故相对基线仍为“新增 5”，而非额外新增第 6 个文件。

### 3.2 `KNOWLEDGE-GRAPH.md` 修改范围（逐字证明）

- 开工原件（归档 `learnharness-android/tools/question-bank-v1/senior/KNOWLEDGE-GRAPH.md`，哈希与基线 `fdb103ae…` 一致，54 行）作为基准。
- 当前版本 116 行、14111 字节，哈希 `2f2765f1…`。逐行比对：
  - 第 1–3 行：一致；
  - 第 4 行（状态行）：已改为“第一阶段已完成（198 个有题锚点 / 242 条边），结构校验 PASS（0 error / 0 warning）；独立 QA 首轮 1 项阻塞已修复，待第二轮复核……”（允许）；
  - 原第 5–54 行（§1–§4 正文）：**逐行完全一致**；
  - 第 55–116 行：为追加块（首轮 58 行，第二轮更新为 62 行，含 §5–§6 落地结果/遗留问题）。相对基线，仍仅“状态行 + 追加 §5–§6”；追加块内容在第二轮有修订（属落地结果更新，规范允许的追加小节范畴）。
- 说明：KG 现状中的“待第二轮复核”在第二轮复核时点准确；按负责人约定，本报告更新为最终 PASS 后再由负责人把 KG 状态/§5.4 更新为最终 QA 结果。§1 第 39 行“尚未创建”、§4 第 53 行“没有生成 relations.json”等仍是方案阶段原文，因规范要求保留正文而保留；读者以状态行/§5 为准。

### 3.3 范围、映射、旧配对与大学边（第二轮复核）

- 节点范围未变：198 个均来自 senior 权威源；0 gks/jfine/job、0 其它学段节点；所有边端点在 198 节点内。
- `relatedGext`（gks→gext）：gks 未入图，0 条由 relatedGext 直接生成的边；`anchorId`（jfine）：未入图；`v1Links`：35 对，34 条 v1↔gext 边；其中 23 对与 `v1Links` 重合、12 对无直接边、11 条 v1↔gext 边不在 `v1Links` 中（#44、#45、#211、#212、#219–#221、#225–#228）；19 条跨层 related 边仍全部落在 `v1Links` 重合对中。结构/配对与首轮一致。
- 旧 `relatedPointIds`：28 点 / 42 记录 / 21 对，与 KG §1 一致；8 条 `legacy-related`（#209、#210、#214、#215、#216、#217、#222、#223）全部命中旧配对、全部为 `related`、note 均含“原星图/经复核”并给出依据；2 对改类型（#213 prerequisite、#224 appliesTo）；11 对未入图。无 `legacy-related` 误用；`derived` 0。
- 大学边：相同 note 0、共享端点 0、相同 `(from,to,type)` 0；未发现复制大学边。
- 旧配对、v1Links、19 条跨层边配对关系未变；无新增/删除配对。

### 3.4 外部写入抽查与局限

- 第二轮扫描（截止 20:15:34，即首轮报告写入时刻）：`question-bank-v1/junior` 有 2 个新写入（`KNOWLEDGE-GRAPH.md` 20:18:17、`reports/GRAPH-QA.md` 20:20:56）——为 **junior 自己的并行交付/QA**，与 senior 图无关；`vocational`、`university`、`_shared`、`1.9.6`、`learnharness-android` 在该窗口 **0** 个写入。首轮曾观察到 junior/vocational/Android/1.9.6 的并行/负责人活动（19:51–20:07），均与本学段图交付无内容关联；Android 归档 `senior/graph` 仍只有 `relation-types.json`。
- 局限：仅凭 mtime 无法确认操作者身份，未访问远端官网/发布仓库、未运行 Git；不能证明标注者“未运行构建/部署/Git”的过程声明。可确认的是：`senior/` 内无越界/无临时残留、`relation-types.json` 未改、Android 归档没有本次 senior 图文件。
- 本 QA 在第二轮未写 `senior/` 以外任何文件（临时脚本仅在 `%TEMP%`）；`reports/GRAPH-QA.md` 是唯一由本 QA 改写/新增的 `senior/` 文件。

---

## 4. 第二轮语义抽样设计与覆盖

### 4.1 沿用首轮 118 条样本及配额复核

- 首轮抽样：总体 242 条、种子 `20270101`；必查集 74 条（全部跨方向 26、全部 contrast 8、全部 appliesTo 21、全部 v1↔gext 34、全部 legacy-related 8、derived 0、同对多 0，去重后 74）+ 分层随机 44 条（非必查 prerequisite 抽 20、非必查 related 抽 24）= **118 条不同边**（48.8%），满足 `≥ max(80, 30%×242)`。首轮样本已对 242 条做全量通读。
- 第二轮**沿用该 118 条样本**（未重新随机抽取），理由：边集合、端点与边序完全未变（仅 31 条字段变化、无增删），样本的可复现性与配额不受影响；重新核验结果：
  - 样本 118/242（48.8%）；按类型：prerequisite **21**/93（22.6%）、related **68**/120（56.7%）、contrast **8**/8（100%）、appliesTo **21**/21（100%）；各类型均 ≥15（contrast 全查）。
  - 必查集仍为 **74 条，且全部包含于样本**：跨方向 26/26、同对多 0/0、legacy-related 8/8、derived 0/0、v1↔gext 34/34、contrast 8/8、appliesTo 21/21。
  - 按方向（关联边口径，任何一端属于该方向即计入；跨方向边同时计入两端）与首轮相同：语文 10/20、数学 15/34、英语 10/17、物理 17/35、化学 14/27、生物 20/36、思想政治 12/24、历史 11/29、地理 13/22、天文与地球 5/5、经济与决策 3/3、学习与心理 7/9、计算机与逻辑 7/7（均 ≥5，不足 5 的全查）。
  - 19 条 v1↔gext 跨层 related 全部在样本内；#89/#114/#208 均在样本内。

### 4.2 第二轮变更边定向复核与覆盖

- 与首轮逐字段 diff：**31 条变更**（29 条仅 note、#40 仅 strength、#153 type+strength+note），无新增/删除边、端点或顺序变化。
- 31 条中 **27 条已在首轮 118 条样本内**；样本外 4 条为 **#6、#7、#40、#153**，全部作为**新增定向必查项**复核。第二轮重点复核的并集为 **122 条不同边**（118 样本 + 4 定向；不含重复计数）。
- 其余 211 条边与首轮逐字段一致（含 note、类型、强度、来源），沿用首轮全量通读结论；首轮已覆盖 242/242。第二轮没有未复核的变更边。
- 首轮节点手动样本（种子 20270101，10 v1 + 10 gext）继续有效：`nodes.json` 哈希与首轮完全相同；20/20 与原始源一致。
- 抽样算法与样本下标见附录 A；变更边清单见附录 E。随机种子固定为 `20270101`，样本可由 `relations.json.edges` 按下标逐条还原。

---

## 5. 第二轮语义复核结果

### 5.1 B1（#153）：阻塞已消除，判定关闭

**现状（独立读取）**

- `relations.json.edges[153]`：`from = gext-politics-dialectical-materialism`（辩证唯物论与认识论）→ `to = gext-politics-materialist-dialectics`（唯物辩证法）；`type = related`、`strength = medium`、`source = editorial`；`from < to` 成立；该节点对仅此一条边。
- note：“两点同属辩证唯物主义哲学体系：其中唯物论关于物质、运动、规律与意识的观点是理解联系、发展、矛盾观点的基础；认识论（实践、认识与真理）不构成唯物辩证法的整体先修，故按主题相关处理，可对照学习。”

**独立判定**

1. **类型/强度**：`related/medium` 与修订后的语义一致。原来作为整锚点 `prerequisite/strong` 的阻塞点（把合并锚点中的认识论部分当作唯物辩证法必要前置）已在 note 与类型中消除；`related/medium` 不再声称认识论是必要前置，且符合 §3.3 对 related 用 medium 的建议。
2. **note 准确性**：唯物论部分（物质、运动、规律、意识）是联系/发展/矛盾观点的基础——与节点 scope、项目知识库内容一致；认识论（实践、认识、真理）不构成唯物辩证法的整体先修——独立判断成立；双方同属辩证唯物主义哲学体系、可对照学习——与两节点 scope 一致。note 给出了实质依据并明确“不构成整体先修”，非空话、非泛化。
3. **方向/顺序**：related 无向，不涉及方向；`from<to` 仅存储规范且满足。原方向争议（统编教材唯物论→唯物辩证法→认识论；项目 `sortOrder` 20/21→22/23）不再影响关系成立。
4. **覆盖/连通/统计**：未删除边；该节点度仍为 1、未孤立；整图仍 1 分量 198；无 multiTypePairs；prerequisite 93 仍无环；byType/strength 更新已反映在 stats 与文档中。
5. **关闭结论**：**B1 已关闭**。第二轮未发现该边的新阻塞问题。

### 5.2 N1（19 条 v1↔gext 跨层 related）：已具体化且准确，关闭

**事实与结构**

- 19 条边（#41、#42、#43、#86、#87、#88、#89、#90、#111、#112、#113、#114、#115、#142、#143、#144、#145、#146、#208）仍全部为 `related/medium`、`editorial`，全部在 `v1Links` 重合对中；本轮全部在 118 条样本内。无增删。
- 新 note 长度 83–124 字符（旧版 40–58 左右）；两两平均相似度 **0.247**、最高 **0.474**（#113 与 #115，均围绕速率/平衡）；旧模板套语“可互相补充/可配套学习/同样覆盖/相互对应”在 19 条中均为 0；“主题直接相关”全图仅剩 1 处（#241，不在这 19 条内）。19 条仍采用“v1 点…扩展点…”的对照句式，但每句均为该对的具体知识点，不再是可以套用的统一模板。
- 结构未变：23 个 v1 节点的全部边为 v1↔gext；17 个 v1 节点仅由这 19 条跨层边覆盖；31/36 个 v1 有 ≥1 条 v1↔gext 边（5 个没有：`learning-deliberate-practice`、`learning-forgetting-curve`、`learning-spaced-repetition`、`senior-economics-game-theory`、`tech-logical-fallacies`）；50 个度 1 节点中 22 个为 v1。N2 的结构观察仍存在，但 note 语义层面已补实。

**准确性核验（重点 #89 / #114 / #208）**

| 边 | 新 note 关键内容 | v1 原始依据 | gext 依据 | 判定 |
|---|---|---|---|---|
| **#89** `gext-physics-induction ↔ physics-electromagnetic-induction` | v1 聚焦磁通量变化产生感应电流、楞次定律、发电机/无线充电实例；gext 加法拉第定律 E=nΔΦ/Δt、E=BLv、自感/涡流、导体棒电路/能量/电荷量 | v1 3 题：现象判断、磁铁/圆环楞次方向、磁铁/线圈插入抽出与能量；v1 范围卡明确“发电机和无线充电都源于此”“楞次定律” | gext scope：磁通量、法拉第定律、楞次/右手定则、自感/涡流、导体棒电路/能量/电荷量 | **准确、具体**，旧“同主题不同深度”的薄 note 已实质化 |
| **#114** `gext-chemistry-redox ↔ senior-chemistry-redox` | v1 聚焦化合价升降判断、常见氧化剂/还原剂、电子得失守恒与简单配平；gext 系统化为电子转移本质、双线桥/单线桥、氧化性/还原性强弱、归中/歧化、电子守恒计算 | v1 3 题：判断氧化还原、MnO₂+HCl 反应分析、CO+Fe₂O₃ 方程式与电子转移/氧化剂还原剂；v1 范围卡覆盖核心概念 | gext scope/keyPoints 全部覆盖上述系统化内容 | **准确、具体**，不再是“同样覆盖该主题”的映射式说明 |
| **#208** `gext-geography-climate ↔ senior-earth-atmospheric-circulation` | v1 聚焦三圈环流、七个气压带与六个风带及季节移动对气候影响；gext 覆盖海陆热力性质差异→气压中心、东亚/南亚季风、主要气候类型成因/特征/分布/判读 | v1 3 题：副热带高压位置、低纬风向、地中海气候成因；v1 范围卡明确“七个气压带、六个风带”、季节移动与气候 | gext scope：三圈环流/气压带风带季节移动、海陆差异、东亚/南亚季风、主要气候类型 | **准确、具体**；同名跨层边已说明 v1 侧重环流机制、gext 侧重季风与气候类型综合 |

**其余 16 条的核验要点（摘要）**

- 均逐条对照 v1 题干、v1 范围卡与 gext scope：例如 #41 的“基底分解/正交分解/坐标化”有 v1 范围卡依据（“向量的正交分解”“坐标运算”）；#86 的“F=ma 矢量性/瞬时性/两类基本应用”对应 v1 题干与范围卡，gext 覆盖牛顿三定律/超重失重/连接体/传送带；#87 “电场线/电势能/U=Ed”有 v1 题干（Q1 选项、Q3 电势能、Q2 U=Ed）依据，gext 增加库仑定律/电容器动态/带电粒子偏转；#88 “碰撞、爆炸”有 v1 范围卡依据，gext 增加冲量/动量定理/弹性与非弹性碰撞/反冲/人船模型/多过程；#90 声波/光波频率与振幅、波速—频率—波长关系与 gext 简谐运动/单摆/机械波/衍射/干涉/多普勒对应；#111 离子键/共价键/金属键有 v1 范围卡依据，gext 加入周期律、极性/非极性键、化合物类型与元素推断；#112/#113/#115/#142/#143/#144/#145/#146 的 v1 侧重与 gext 增量均有题干/范围卡/scope 支持（#142 v1 范围卡明确含胞吞胞吐、细胞膜与转运蛋白；#145 v1 范围卡含 DNA 双螺旋/基因/中心法则；#208 已在表中）。未发现新 note 与源内容事实冲突。
- 个别概括性措辞（如 #42 “v1 点只聚焦最小正周期与 ω 对周期的影响”，而 v1 第 3 题还涉及区间最值与图象平移）属“以周期为核心”的概括；不构成事实错误，不影响关系成立，可不改。其余跨层 note 的“v1 角色/gext 增量”表述均与范围卡和题干相容。

**关闭结论**：**N1 已关闭**。19 条跨层 related 的语义依据已具体化、可复核；#89/#114/#208 不再过薄/模板化；无事实错误或新阻塞。个别概括性措辞不影响结论。note 长度超过“建议 15–60 字”的上限，但内容具体、可读，属可接受的风格选择（规范为建议，非硬约束）。

### 5.3 N2（v1 覆盖依赖）：保留为非阻塞观察项

- 结构事实（与首轮一致）：17 个 v1 节点仅靠 19 条跨层 related 覆盖；23 个 v1 节点的全部边为 v1↔gext；31/36 个 v1 有 ≥1 条 v1↔gext 边，5 个没有；22/50 个度 1 节点是 v1 种子。本轮**未新增** v1 独立先修/应用/对比边（标注者说明：避免为覆盖而加边）。
- 判定：**仍属非阻塞观察项，不阻止 PASS。** 理由：
  1. 规范 §5.3/§3.5 只要求 198/198 覆盖、无孤立、1 连通分量、无环、stats 一致；这些均满足。规范不要求每点 ≥2 条边，也不禁止 v1 种子与扩展锚点之间以 related 相连。
  2. 19 条边的关系本身是真实的“同主题不同粒度、互补学习”（v1 题干/范围卡与 gext scope 已确认）；note 具体化后，语义依据已不再是空泛映射。`v1Links` 在 §4.2 中是允许的“候选线索”，须逐条确认；当前 19 条均有具体确认理由。
  3. 为“让 v1 种子多几条边”而硬加关系，反而违反 §4.1 “拿不准宁可不写”“不要为凑数加边”的底线；因此不加独立边是合理的编辑取舍。
  4. 残余风险仅是结构性的：v1 种子的连接仍集中在扩展锚点上，网络的横向/独立语义丰富度有限；若未来采用更严格的“跨层映射不得作为一类语义边”的口径，17 个 v1 节点的覆盖将需重做。建议在第二阶段或后续迭代中按需补充真正独立的先修/应用/对比边，并记录候选来源；当前不作为缺陷、不影响 PASS。

### 5.4 N3–N5：变更核验，全部关闭

- **N3（#40 强度）**：#40 `gext-math-modeling ↔ gext-math-zeros-models` 现为 `related/medium`；全图 `related/strong` 为 **0**、`weak` 为 0；强度按类型为 prerequisite 46/47/0、related 0/120/0、contrast 5/3/0、appliesTo 5/16/0（strong/medium/weak）。均在规范建议带内。note 未变（“函数零点、函数模型是数学建模的核心工具……”），medium 合适。**已关闭。**
- **N4（#53/#54）**：#53 note 改为“语法填空中提示词为动词时，需根据句子结构与逻辑主语判断用谓语还是非谓语，再确定不定式、动名词或分词形式；非谓语动词知识直接用于该题型的填空判断。”；#54 改为“语法填空中提示词需变形时，依据构词法（前缀、后缀、词性转换）判断所填词形；构词法知识直接用于该类填空的提示词变形与词性判断。” 对照 `gext-english-seven-five-grammar` 的 scope（语法填空有提示词：动词时态语态、非谓语、词性转换等）与 `gext-english-nonfinite`/`gext-english-word-formation` 的 scope，具体、准确；不再以“常设考点”作为主要依据，能区别于 §3.4 的“题目用到该知识点”泛化；`appliesTo` 方向（知识/方法→题型任务）可成立。**已关闭。**
- **N5（若干 note）**：#6 补充病句搭配/语序/成分残缺与标点修辞的语义语气作用；#7 补充句式变换类型与“保持原意、调整句法结构”的共同要求；#18 说明诗歌情感/主旨训练到写作立意的能力迁移；#58 说明应用文目的/格式/交际得体与读后续写情节/人物/细节的共性与文体差异（对照关系具体）；#60 说明听力与阅读细节在信息类型、依赖能力（语音辨识/短时记忆 vs 回看定位）上的共性与差异；#237 说明生态系统能量流动/物质循环与自然环境整体性/差异性均强调系统内物质、能量、要素联系；#139/#141 改为“以知识为依据选择材料/识别结构/解释现象、设计流程与条件；实验又检验和深化认识”，使 `appliesTo`（知识→实验）方向有具体依据。类型均未改；对照相关题目/范围卡，均无事实错误。#139/#141 仍略偏“实验作为学习环节”，但方向说明已充分，可接受。**已关闭。**
- 未变更的 211 条边与首轮一致（含其余 note/类型/强度），首轮语义结论继续适用；未发现新的空话/敷衍 note（全图无重复 note、无纯泛词）。

### 5.5 其余语义与来源检查（第二轮复核）

- 类型/来源：全部 242 条字段合法；contrast 8 条全查仍成立；appliesTo 21 条方向与机制成立；legacy-related 8 条全对应旧配对、note 含依据；跨方向 26 条均能成立；同对多 0。首轮发现的唯一阻塞（#153）已关闭；未发现新的先修方向倒置、先修环、无关边、同章凑数或复制大学边。
- 全量 note 统计：242 条非空、无重复；min 24 / max 124 / mean 44.2；36 条 >60（含 19 条跨层新 note）；14 条 <30（多为简洁的先修/对比短句）。长度超“建议 15–60”不是硬约束；新 note 具体化后整体可复核性提升。
- 结构/来源配对仍与首轮一致：34 条 v1↔gext（related 30、prerequisite 1、appliesTo 3）；19 条跨层 related 仍在 `v1Links` 重合对中；旧配对 8 legacy + 2 改型 + 11 未入图；大学边重叠 0。

---

## 6. 校验器加固（N6）与文档（N7）复核

### 6.1 代码审阅：加固项与实现对应

加固后 `validate-graph.mjs` 450 行（首轮 388 行），SHA-256 `2dea6e58…`。逐项确认实现：

- `nodeSource`/`relationTypes` 固定值断言（第 94–95 行）；注册表仅四类且 `direction/symmetric/acyclic` 断言为预期值（第 46–51、115–119 行）。
- `nodes.json` 顶层/方向/课程/章节/节点字段白名单（第 52、55、124、161、168、177、182 行）；`sources[].layer/nodes/path` 字段、`path` 必须 `senior/` 下且与层对应、计数求和/分层计数（第 132–141、223–231 行）。
- `sourceFile` 必须位于 `senior/` 内（第 194 行）；v1 必须匹配 `senior-*/bank/points/`、文件名与节点 id 一致、pointId/topic 与源一致（第 197–200 行）；extension 必须为 `senior/extension/taxonomy.json` 且 id/title 命中 taxonomy（第 202–205 行）。
- 13 个 direction ID 精确断言（第 45、219–222 行）；direction/course ID 唯一（第 163–173 行）；章号 `1..n` 连续（第 174–175 行）。
- `legacy-related` 只能用于 `related` 且 note 含“原星图”“经复核”（第 271–274 行）；`derived` 的 note 含“规则”（第 275–277 行）。
- 保留首轮全部硬约束（类型/端点/自环/对称顺序/重复/六字段/枚举/note 长度与泛词/先修环/覆盖/连通/stats 11 键/退出码/仅 `--write-report` 写报告）。
- 报告文案：不再硬编码“未从 v1Links 自动转换/未复制大学边”等过程声明，改为明确“过程性声明不属于校验器可证明范围，由独立 QA 核验”（第 433 行）；“已执行校验”逐项对应实现（含 13 方向、字段白名单、章号连续、sourceFile 映射等）。未发现“报告声称已执行但代码未实现”的项目。

### 6.2 独立变异测试（48 项，全部符合预期）

在 `%TEMP%` 的独立副本上运行加固后的校验器；基线对照 PASS。结果：

| 组别 | 项数 | 预期 | 实际 | 结果 |
|---|---:|---|---|---|
| 对照（未变异） | 1 | PASS | exit 0，PASS | ✅ |
| 首轮 24 项硬约束负向用例 | 24 | FAIL | 24/24 exit 1，错误命中 | ✅ |
| 首轮 9 项 GAP 复测 | 9 | 8 FAIL + filler note 1 PASS（预期固有限制） | 8 FAIL + 1 PASS | ✅ |
| 新增加固探测 | 14 | 12 FAIL + 2 个合规正向 PASS | 12 FAIL + 2 PASS | ✅ |
| **合计** | **48** | **44 FAIL + 4 PASS** | **44 FAIL + 4 PASS** | ✅ 全部符合 |

关键新增加固探测的实测错误（原文摘录）：

- `nodeSource` 别名 → `错误：nodeSource 必须为 "nodes.json"`；`relationTypes` 别名 → `错误：relationTypes 必须为 "relation-types.json"`。
- junior 节点替换 → `sourceFile 必须位于 senior/ 内` + `v1 sourceFile 必须位于 senior-*/bank/points/`；v1 文件名不符 → `v1 sourceFile 文件名应与节点 id 一致`；extension 源路径不符 → `extension sourceFile 应为 senior/extension/taxonomy.json`。
- `legacy-related` 用于 prerequisite（即使 note 合规）→ `legacy-related 只能用于 related 边`；用于 related 但 note 缺关键词 → `legacy-related 的 note 必须写明原星图配对依据与人工复核`；合规 note 的正向用例 PASS。
- `derived` 无规则 note → `derived 的 note 必须写明派生规则`；合规“规则”note 正向用例 PASS（校验器只能做字面规则，来源/语义真实性仍由 QA 核验）。
- 节点点字段 `scope` → `未知字段 scope`；nodes 顶层 `extraTop` → `含未知顶层字段 extraTop`；`sources[0].path` 非法 → `sources[0].path 必须为 senior/ 下的相对路径`。
- 注册表标志：related `symmetric=false` → `关系类型 related 的 symmetric 必须为 true`；prerequisite `acyclic=false` → `关系类型 prerequisite 的 acyclic 必须为 true`；related `direction=directed` → `关系类型 related 的 direction 必须为 "undirected"`。
- 方向：改名 → `缺少预期方向 chinese` + `出现未预期方向 chinese-x`；重复/少一个方向（方向数 12）→ `direction id 重复` + `direction 数 12 ≠ 13`；重复 course id → `course id 重复`。
- 章号：断档（1,3,4,5,9）→ `章号应为 1..5 连续整数`；重复（1,1,3,4,5）→ 同样拒绝。
- 首轮 GAP 复测：nodeSource/relationTypes/legacy-on-prereq/derived-without-rule/junior/point-extra/top-extra/sources-path 均转为 FAIL；仅“语义填充 note”仍 PASS（校验器无法判断实质内容，报告已明确由 QA 负责）。

**结论**：N6 加固真实生效，未发现新问题/回归；基线 PASS、报告逐字节可复现；原首轮 9 项 GAP 中 8 项已转为拒绝，剩余 1 项属语义边界且已写入校验报告说明。校验器不能验证 note 语义/来源真实性、literal 关键词规则可被“文字合规”数据满足，这属于职责边界而非新缺陷；真实数据已由独立 QA 核验。

### 6.3 N7 文档复核

- `GRAPH-VALIDATION.md`：65 行、4166 字节、SHA-256 `d1cf029e…`，与当前校验器重生成结果逐字节一致；标题/结论/PASS、error 0 / warning 0、节点 198、edge 242、byType 93/120/8/21、strength 56/186/0、source 234/8/0、跨课 47/跨方向 26、对多 0、分量 1/198、孤立 0、度 1/8、先修 93/无环、13/17/58、§5.4 各项均具备；“已执行校验”与代码一致；过程声明已改为“由 QA 核验”；note 语义边界已说明。**N7 中该报告项已关闭。**
- `KNOWLEDGE-GRAPH.md`：状态行更新为“首轮 1 项阻塞已修复，待第二轮复核”；§5.2 数字更新为 93/120/8/21、56/186/0（其余 198/242/234/8/0/47/26/0/1/198/度/50/PASS 未变）；§5.3 校验器覆盖描述与加固实现一致；§5.4 记录首轮 FAIL/阻塞/N1–N7 及已修复项、当前“待第二轮复核”；§6 新增 v1↔gext 结构观察与校验器边界；§1–§4 原文逐行未改（§3.2 已证明）。**数值/状态与第二轮实测一致**；唯一待办是按负责人约定，在本报告更新为最终 QA PASS 后，由负责人把 KG 状态行与 §5.4 改为最终 QA 结果（复核时点该两处写“待第二轮复核”准确）。无其它不一致。
- 备注（非阻塞）：KG §5.3 仍以“note 非空且非敷衍”概括校验器覆盖；实际校验器只做非空/≥6/泛词检查，语义充分性由 QA 复核（`GRAPH-VALIDATION.md` 已明确）。措辞可后续统一，不影响结论。

---

## 7. 问题清单、关闭状态与剩余观察

### 7.1 首轮问题关闭情况

| 编号 | 首轮问题 | 第二轮复核证据 | 状态 |
|---|---|---|---|
| **B1** | #153 `prerequisite/strong` 过宽（合并锚点的认识论部分并非唯物辩证法必要前置；note 依据不成立） | 现为 `related/medium`；note 明确唯物论基础、认识论不构成整体先修；必要性/类型/强度/note 均成立；覆盖/连通/无环/stats 保持 | **已修复 / 已关闭** |
| **N1** | 19 条 v1↔gext 跨层 related 的 note 模板化/过薄；#89/#114/#208 最弱 | 19 条全部具体化（83–124 字）；#89/#114/#208 逐条与 v1 题干/范围卡、gext scope 核对准确；旧模板套语移除；19 条全在样本内复核 | **已关闭** |
| **N2** | 17 个 v1 节点仅靠跨层 related 覆盖；结构集中 | note 已具体化；未新增独立边；覆盖/连通满足规范；仍为结构性观察（非阻塞），未来可选优化 | **保留为非阻塞观察项（不阻塞 PASS）** |
| **N3** | #40 是唯一 `related/strong`，强度偏高 | 现为 `related/medium`；全图 related/strong=0；强度分布 56/186/0；均在建议带 | **已关闭** |
| **N4** | #53 appliesTo note “常设考点”口吻；题型任务依据偏泛 | #53/#54 note 改为语法填空具体任务机制；对照七选五/语法填空 scope 成立；appliesTo 保留 | **已关闭** |
| **N5** | #6/#7/#18/#58/#60/#237/#139/#141 note 偏概括；#139/#141 方向略偏 | 均改为具体机制/差异/知识→实验依据；类型未改；复核无事实错误 | **已关闭** |
| **N6** | 校验器 9 项 GAP（nodeSource/relationTypes 未钉死、junior 节点可过、legacy/derived 规则未检、字段/路径无白名单、registry 标志/13 方向未断言、note 仅泛词、报告过程声明硬编码） | 代码审阅 + 48 项变异：44 应失败全 FAIL、4 应通过全 PASS；基线 PASS；报告重生成一致；无新问题 | **已关闭** |
| **N7** | 报告“13 个方向”表述过宽、过程声明硬编码、KG 数字/状态待同步、校验报告需重生成 | `GRAPH-VALIDATION.md` 重生成且一致；KG §5.2/§5.3/§5.4/§6/状态行同步；§1–§4 未改；无数字不一致；KG 最终状态待负责人按约定更新 | **已关闭** |

### 7.2 当前阻塞/未关闭问题

- **阻塞问题：0 项。** 首轮唯一阻塞 B1 已关闭；未发现新的阻塞语义/结构问题。
- **未关闭阻塞：0 项。**
- **保留的非阻塞观察**：N2（v1 覆盖依赖跨层边）——不阻止 PASS；其余为可选的后续优化或文档润色（见 §10.2）。

---

## 8. 按规范 §10 验收清单逐项勾选（第二轮终稿）

| # | 验收项 | 结果 | 说明 |
|---:|---|---|---|
| 1 | 文件齐全：`nodes.json`、`relations.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`、`reports/GRAPH-QA.md`、`KNOWLEDGE-GRAPH.md` 落地结果 | ✅ | 6 项齐全；KG 仅状态行 + 追加块 §5–§6（§1–§4 原文未改） |
| 2 | 节点数 198 精确；无 gks/jfine/job；ID/标题与源一致（抽查） | ✅ | 198=36+162；全量 198/198 权威比对；20 节点随机手核 20/20；节点哈希未变 |
| 3 | 校验 PASS：error 0；覆盖 100%；1 个连通分量；先修无环；stats 一致 | ✅ | 作者校验器实跑 PASS 0/0；独立重算一致；当前 198/198、1/198、93 先修无环、stats 11/11 |
| 4 | 边字段六项齐全；note 非空；无未知类型/字段 | ✅ | 242 条六字段；note 全非空、无重复/泛词；19 条跨层 note 已具体化；#153 语义修复 |
| 5 | 同对多关系逐对确认；legacy-related/derived 有依据 | ✅ | 同对多 0；legacy 8/8 为旧配对、related、含依据；derived 0 |
| 6 | QA 独立完成且 **PASS（0 阻塞）**；问题已关闭或明确为非阻塞 | ✅ | 本终稿：PASS（0 阻塞）；B1、N1、N3–N7 已关闭；N2 保留为非阻塞观察项 |
| 7 | 越界检查：既有文件哈希 0 改动；无跨学段/跨仓库写入 | ✅（本学段） | 基线 933 中仅 KG 允许修改；932 个一致；新增 5（含 QA 报告）；relation-types 同哈希；senior 无临时残留；并行 junior 活动不属 senior（§3.4 局限） |
| 8 | 职教断链仅记录、未擅自修复；未创建 `voc-tourism-safety` | N/A（本学段） | 只审 senior；图中无 `voc-*`/`job-*`/其它学段节点；未触碰 vocational；该项由职教 QA 负责 |
| 9 | 负责人独立重跑校验、核对统计后再归档 | 待负责人 | 本 QA 已复跑并独立重算；归档前最终重跑与 KG 状态更新由负责人完成 |

---

## 9. 首轮 QA 记录（2027-01-01，历史；已由第二轮关闭）

> 本节保留首轮结论与证据摘要，便于追溯；首轮报告完整版本（SHA-256 `97ccc73f…`、73436 字节）已被本终稿原地替换。首轮数值（94/119/8/21、58/184/0 等）仅属首轮状态，不是当前状态。

### 9.1 首轮范围与结论

- 首轮复核窗口 2027-01-01 20:03–20:16；方法：独立 Python 脚本全量重算、固定种子抽样（118 条）、242 条全量通读、作者校验器实跑/报告复现、34 项变异测试（24 应失败 + 9 GAP + 1 对照）、20 节点随机手核、哈希基线比对、归档原件逐行 diff。
- 首轮结论：**FAIL（需修复）**。结构/越界全部通过；语义发现 1 项阻塞（#153）及 7 项非阻塞建议（N1–N7）。

### 9.2 首轮结构与越界快照

- 首轮节点 198（36 v1 + 162 gext，全量权威比对 198/198；20 节点手核 20/20）；边 242；byType prerequisite 94 / related 119 / contrast 8 / appliesTo 21；strength strong 58 / medium 184 / weak 0；source editorial 234 / legacy-related 8 / derived 0；跨课程 47、跨方向 26；同对多 0；覆盖 198/198、孤立 0、分量 1（最大 198）、先修 94 无环、度 1/8（度 1 共 50）；对称边 127 全部 `from<to`；`stats` 与 `GRAPH-VALIDATION.md`、KG §5 一致。
- 首轮作者校验器 PASS 0/0；`GRAPH-VALIDATION.md` 版本 SHA-256 `1325ac9c…`；校验器版本 SHA-256 `814907ab…`（388 行）；`relations.json` 版本 SHA-256 `05635849…`；`nodes.json` `f6455c84…`（与当前相同）；`KNOWLEDGE-GRAPH.md` 首轮版本 `22d00120…`（112 行、11844 字节）。
- 首轮越界：基线 933；修改 1（KG）；删除 0；新增 4（nodes/relations/validator/validation）；QA 报告写入后新增 5；其它 932 个基线文件一致；`relation-types.json` 未改；KG 原 §1–§4 第 5–54 行逐行未改、首轮追加 58 行。
- 首轮外部写入：junior/vocational 19:51–20:07、Android 20:07、1.9.6 19:56–20:07 等并行/负责人活动；均已确认与 senior 图交付无关；局限（无法归因操作者）同 §3.4。

### 9.3 首轮语义问题（均已处理）

- **B1（首轮阻塞）**：`#153 gext-politics-dialectical-materialism → gext-politics-materialist-dialectics`，首轮为 `prerequisite/strong`，note“辩证唯物论与认识论是唯物辩证法的基础，唯物辩证法是马克思主义哲学的重要组成部分。”首轮判定：合并锚点中的认识论部分不是唯物辩证法的必要前置，不满足 §4.1 必要性测试；strong 过强；note 依据不成立。首轮说明：统编版教材顺序为唯物论→唯物辩证法→认识论，但项目 gks `sortOrder`（20/21→22/23）与课标条目（1.2 在 1.3/1.4 前）把认识论排在前面，故首轮不按“方向倒置”判定，而按必要性/类型/强度/note 判阻塞；建议改 `related/medium` 并重写 note，勿删除（该节点度 1）。第二轮已按此修复并关闭。
- **N1**：19 条 v1↔gext 跨层 related 模板化，17 个 v1 节点仅靠模板边覆盖；#89/#114/#208 同名三对最弱；建议具体化 note、补充独立边/记录候选来源。
- **N2**：17 个 v1 节点仅靠跨层边覆盖（23 个 v1 节点全部边为 v1↔gext；50 个度 1 节点中 22 个 v1），首轮列为非阻塞观察，建议后续补充独立语义边；第二轮保留为非阻塞观察项。
- **N3**：#40 唯一 `related/strong`，建议 medium。
- **N4**：#53 appliesTo note “常设考点”口吻、题型任务依据偏泛；建议聚焦具体任务。
- **N5**：#6/#7/#18/#58/#60/#237/#139/#141 note 偏概括/边界可商榷；#58 更接近 contrast、#139/#141 方向略偏“用实验学知识”；建议加强依据。
- **N6**：校验器 9 项 GAP（首轮实测：nodeSource/relationTypes 别名、legacy-on-prereq、derived 无规则、junior 节点、节点/顶层额外字段、sources 路径均被放行；filler note 放行；registry 标志/13 方向/notes 语义未覆盖；报告过程声明硬编码）。
- **N7**：`GRAPH-VALIDATION.md`/KG 文案问题：把“13 个方向”列为已执行校验（实际未断言）；过程声明硬编码；KG §1/§4 方案阶段原文保留；首轮时 KG 仍写“QA 待复核”；报告需重生成。

### 9.4 首轮抽样与测试摘要

- 首轮抽样 118（种子 20270101；必查集 74 + 随机 44；按类型 21/68/8/21；按方向 13 个均 ≥5；必查项 26/26、0/0、8/8、0/0、34/34、8/8、21/21）；全量通读 242。
- 首轮 34 项变异：24 项严格负向全部被拒绝；9 项 GAP 中 8 项被放行（成为 N6 加固依据）、1 项 filler note 放行（语义局限）；1 项对照 PASS。
- 首轮语义结论：除 B1 外，其余 93 条 prerequisite 方向/必要性无阻塞；contrast 8、appliesTo 21、legacy 8、跨方向 26 均成立；related 除跨层模板问题外未发现批量凑数；未复制大学边，未从 relatedGext/anchorId 生成边，旧配对 8 legacy + 2 改型 + 11 未入图。

### 9.5 首轮 → 第二轮关闭映射

| 首轮项 | 首轮状态 | 第二轮状态 | 依据 |
|---|---|---|---|
| B1 #153 | 阻塞/未关闭 | **已关闭** | 5.1；现 related/medium + 新 note；必要性/准确性通过 |
| N1 19 条跨层 | 非阻塞建议 | **已关闭** | 5.2；notes 83–124 字具体化；#89/#114/#208 准确 |
| N2 v1 覆盖依赖 | 非阻塞观察 | **保留为非阻塞观察** | 5.3；无新边；覆盖/连通达标；note 已具体化；可选后续优化 |
| N3 #40 | 非阻塞建议 | **已关闭** | 5.4；现 related/medium；无 related/strong |
| N4 #53/#54 | 非阻塞建议 | **已关闭** | 5.4；具体任务 note；核对 scope |
| N5 8 条 note | 非阻塞建议 | **已关闭** | 5.4；具体化；无事实错误 |
| N6 校验器 GAP | 非阻塞建议 | **已关闭** | 6.1–6.2；48 项测试；基线 PASS；报告一致 |
| N7 文档/报告 | 非阻塞建议 | **已关闭** | 6.3；重生成/同步；§1–§4 未改；KG 最终状态待负责人更新 |

---

## 10. 最终结论、剩余风险与后续

### 10.1 最终结论

**PASS（0 阻塞）。**

- 结构层：198/198 节点、242 边、byType 93/120/8/21、strength 56/186/0、source 234/8/0、跨课程 47、跨方向 26、同对多 0、覆盖 198/198、孤立 0、连通 1（最大 198）、先修 93 无环、对称 128 全部规范、stats 11 项与实测/校验报告/KG 一致；作者校验器 PASS（error 0 / warning 0）且报告逐字节可复现；独立重算 0 error。
- 越界：`senior/` 基线 933 中仅 `KNOWLEDGE-GRAPH.md` 允许修改（仅状态行 + 追加块；§1–§4 逐行未改），932 个基线文件一致；新增 5（含本 QA 报告）；`relation-types.json` 未改；无临时残留；第二轮仅改写本 QA 报告。
- 语义：首轮阻塞 B1 已关闭；N1、N3–N7 已关闭；N2 保留为非阻塞观察项；第二轮复核 122 条重点边（含全部 31 条变更边、全部 19 条跨层 related、#153/#40/#53/#54/#6/#7/#18/#58/#60/#237/#139/#141）未发现新阻塞；首轮已通读 242/242，未变更的 211 条沿用首轮结论。无未关闭阻塞问题。
- 文件/状态：KG 状态行与 §5.4 仍写“待第二轮复核”（复核时点准确）；按负责人约定，收到本终稿后将更新为最终 QA PASS；该更新不改变本报告结论。

### 10.2 剩余风险与局限（均为非阻塞/已知边界）

1. **N2 结构性观察**：17 个 v1 节点仍仅靠 19 条跨层 related 覆盖；31/36 个 v1 有 v1↔gext 边；23 个 v1 节点全部边为 v1↔gext；50 个度 1 节点中 22 个 v1。当前满足规范，note 已具体化；若后续采用更严格“跨层映射不得作为语义边”的口径，需为这些 v1 节点补独立边并重做覆盖；建议后续按需优化，不作为当前缺陷。
2. **语义判断与继承**：未逐题重解全部题目/未请教师逐条签字；未变更的 211 条边沿用首轮结论（首轮已全量通读 242 条）；编辑口径边界（“同主题不同粒度” vs “独立语义边”）存在合理差异。个别 note 为概括性措辞（如 #42 的“只聚焦”），不影响关系成立。
3. **过程/来源不可证明**：无法验证“逐条人工标注”、`v1Links` 候选确认过程、是否运行 Git/构建/未写远端；数据层仅能确认：无大学边复制、无 relatedGext/anchorId 成边、旧配对 8+2+11 可核对、19 条跨层边均有具体来源依据；过程声明由 QA 结合数据与哈希核验（`GRAPH-VALIDATION.md` 已明确边界）。
4. **校验器职责边界**：加固后校验器可验证结构/字段/路径/registry 标志/legacy/derived 字面规则/覆盖/连通/无环/stats，但不能判断 note 语义是否真实、来源是否真实；字面关键词可被“文字合规”数据满足；当前真实数据已独立核验。`generatedAt` 仅做格式正则、sources 未断言每条 layer 唯一等极细项未纳入本轮，当前数据正确，不影响结论。
5. **外部写入不可归因**：首轮 / 第二轮的 junior/vocational/Android/1.9.6 活动仅凭 mtime 无法确认操作者；未检查远端官网/发布仓库；已确认 senior 内无越界、Android 归档无本次 senior 图文件、第二轮窗口 senior 图产物未变。
6. **KG 最终状态待更新**：当前 KG 状态行/§5.4 为“待第二轮复核”（复核时点准确）；负责人将在本报告后更新为最终 QA 结果。若更新 KG 时同时改动 §5.2/§5.3 数字，应以当前实测为准（93/120/8/21、56/186/0 等）。
7. **后续变更**：任何对 `relations.json`/`nodes.json`/`validate-graph.mjs`/`GRAPH-VALIDATION.md`/`KNOWLEDGE-GRAPH.md` 的修改都应重新运行独立复核；本报告结论对应上述数据快照（relations `66e4e71f…`、nodes `f6455c84…`、validator `2dea6e58…`、validation `d1cf029e…`、KG `2f2765f1…`、relation-types `0e675e48…`）。

---

## 附录 A：语义样本清单（沿用首轮，种子 20270101）

- 首轮必查集 74 条 + 随机补充 44 条 = **118 条**（在 242 条中占 48.8%）。第二轮重新核验：必查集仍 74 且全部在样本内；类型 21/68/8/21；方向均 ≥5。
- 随机补充规则（首轮）：在非必查边中，`prerequisite` 池 93 条取 20 条、`related` 池 75 条取 24 条（`random.Random(20270101)` 打乱后取前 N）；`contrast`、`appliesTo` 全查。当前边集合未变，样本仍可按同一下标还原。
- 118 条下标（0-based，按当前类型分组；第二轮仅 #153 改类型且不在样本内，故分组不变）：

**prerequisite（21）**：2, 4, 11, 25, 44, 46, 49, 50, 73, 75, 96, 118, 120, 122, 126, 150, 155, 167, 171, 172, 199

**related（68）**：5, 8, 9, 18, 36, 39, 41, 42, 43, 45, 52, 58, 60, 76, 81, 86, 87, 88, 89, 90, 91, 103, 108, 111, 112, 113, 114, 115, 121, 133, 142, 143, 144, 145, 146, 181, 185, 186, 192, 193, 198, 200, 201, 203, 205, 207, 208, 209, 210, 211, 212, 214, 215, 216, 217, 219, 220, 222, 223, 225, 227, 228, 229, 237, 238, 239, 240, 241

**contrast（8，全查）**：1, 55, 68, 79, 94, 161, 170, 191

**appliesTo（21，全查）**：10, 53, 54, 107, 109, 138, 139, 140, 141, 162, 206, 221, 224, 226, 230, 231, 232, 233, 234, 235, 236

- 第二轮新增定向复核（首轮样本外变更边）：**#6、#7、#40、#153**。第二轮重点复核并集 = 118 + 4 = **122 条**；31 条变更边全部覆盖；其余 211 条未变更边沿用首轮结论（首轮已通读 242）。
- 样本还原：读取 `graph/relations.json` 的 `edges` 数组，按下标取边；完整展开见首轮临时目录 `sample_edges.txt`（首轮）与 `round2_*` 文件；样本脚本/元数据在 `%TEMP%\senior-graph-qa-20270101\`。

## 附录 B：随机 20 节点手动核对名单（节点未变，沿用首轮；种子 20270101）

方法：`random.Random(20270101)`；排序后 v1 抽 10、gext 抽 10；逐项读原始源核对；`nodes.json` 哈希未变，首轮 20/20 结论继续有效。

- v1（10）：`tech-logical-fallacies`、`senior-chemistry-redox`、`senior-tech-network-layers`、`biology-dna-gene`、`senior-chemistry-reaction-rate`、`senior-biology-membrane-transport`、`senior-math-trig-periodic`、`senior-economics-externalities-public-goods`、`chemistry-periodic-law`、`physics-electromagnetic-induction`
- gext（10）：`gext-math-vectors-complex`、`gext-math-statistics`、`gext-english-listening`、`gext-math-modeling`、`gext-politics-formal-logic`、`gext-math-sequences-sum`、`gext-english-nouns-pronouns`、`gext-chinese-fiction-reading`、`gext-chinese-classical-words`、`gext-chemistry-redox`

## 附录 C：第二轮独立复核脚本与临时产物

均在 `%TEMP%\senior-graph-qa-20270101\`，未写入 `senior/`：

- 首轮：`inspect_sources.py`、`verify_structure.py`、`build_samples.py`、`targeted_analysis.py`、`coverage_and_legacy.py`、`validator_mutants.py`、`misc_checks.py` 及输出（`round1_*` 备份）。
- 第二轮：`round2_prep.py`（旧/新 diff、哈希/边界、KG 原件比对）、`verify_structure.py`（重跑）、`validator_mutants_round2.py`（48 项）、`round2_semantic_pack.py`（19 条跨层/变更 note 对照 v1 题干与 gext scope）、`round2_analysis.py`（抽样/覆盖/结构/外部）、`round2_check.py`（写报告前后快照比对）。
- 关键输出：`relations.round1.json`、`relations.round2.json`、`nodes.round1.json`、`nodes.round2.json`、`structure_report.txt`、`validator_mutants_round2.txt/.json`、`round2_crosslayer_notes_full.txt`、`round2_other_changed_notes.txt`、`round2_analysis.txt`、`KNOWLEDGE-GRAPH.round2.md`、`GRAPH-VALIDATION.round2.md`、`GRAPH-VALIDATION.round2.regen.md`、`validator_mutants_round2.*`、`senior_hash_snapshot_round2_pre.json` 等。

## 附录 D：关键哈希与文件清单（第二轮终稿数据快照）

| 文件 | SHA-256 / 说明 |
|---|---|
| `graph/nodes.json` | `f6455c8477b60817a59dc6f84a78d8054714e34e0acc4f74ef3787b7da5f6e99`（63381 字节；未变） |
| `graph/relations.json` | `66e4e71f3f6124ddd17cc26b356df47f507ef5ce376ed180c0238cccee86d051`（80487 字节） |
| `tools/validate-graph.mjs` | `2dea6e584494a73ad408f3315ee6756ef7c2f4f7dd4a60f60665c4622d1a371a`（29384 字节；450 行） |
| `reports/GRAPH-VALIDATION.md` | `d1cf029e6e9a35eff5491f1f924482af61181fbe86456cb22b856b4ffe326d54`（4166 字节；与临时重生成逐字节一致） |
| `graph/relation-types.json` | 基线/当前均 `0e675e488ecd7e5d571d3939ffc250d6bad4e4e7cf7b232604312128b4107ffb`（未改） |
| `KNOWLEDGE-GRAPH.md` | 基线 `fdb103ae…`；当前 `2f2765f148f0c024868a7704ec42e49100ca6d82a75113d5cf3f6241838e1513`（116 行、14111 字节；仅状态行 + 追加块 §5–§6） |
| `reports/GRAPH-QA.md` | 本终稿（SHA-256 见交付回报；不写入报告自身，避免自指）；首轮版本 `97ccc73f…` |
| 基线/新增 | 基线 933；修改 1（KG）；删除 0；新增 5（含本报告）；当前 938；其余 932 个基线与基线一致；第二轮仅改写 `reports/GRAPH-QA.md` |

---

*报告完（第二轮终稿）。最终结论：**PASS（0 阻塞）**；首轮 B1 与 N1、N3–N7 已关闭，N2 保留为非阻塞观察项；无未关闭阻塞问题。*
