# 职业教育知识网络第一阶段（361 个知识节点）关系图：独立 QA 报告

- 学段：职业教育（`vocational`）
- 报告日期：2027-01-01（Asia/Shanghai；本次独立复核自 22:32 起）
- 验证者：**本次独立 QA（lead；未参与职教节点清单、关系边标注/合并、校验器或校验报告编写，也未参与职教 `KNOWLEDGE-GRAPH.md` 落地撰写）**；语义分组复核由 6 名独立复核员（semantic-g1～g6）完成，均未参与标注。
- 复核对象：`vocational/graph/nodes.json`、`vocational/graph/relations.json`、`vocational/graph/relation-types.json`、`vocational/tools/validate-graph.mjs`、`vocational/reports/GRAPH-VALIDATION.md`、`vocational/KNOWLEDGE-GRAPH.md`、开工哈希清单 `1.9.6/hash-before-vocational.txt`、归档基线 `learnharness-android/tools/question-bank-v1/vocational`（只读）。
- 写入范围：**仅写入本文件 `vocational/reports/GRAPH-QA.md`**。本次 QA 未修改 `nodes.json`、`relations.json`、`relation-types.json`、`validate-graph.mjs`、`GRAPH-VALIDATION.md`、`KNOWLEDGE-GRAPH.md`、任何节点/题库/范围卡源；独立脚本、抽样与原始结果均在系统临时目录 `C:\Users\67597\AppData\Local\Temp\vocational-graph-qa-20270101\`，未放入仓库。
- 图数据快照（复核前后一致）：
  - `graph/relations.json`：`7b956a0f5e369a6db659f8990b37ba30d50e773818710fc0fd5cd5a3dd772b5d`（205,047 B）
  - `graph/nodes.json`：`ea948345cb8c12717d3991db8e6247a7305c6ce7b583d15f2760bfb9b976f21e`（140,464 B）
  - `graph/relation-types.json`：`0e675e488ecd7e5d571d3939ffc250d6bad4e4e7cf7b232604312128b4107ffb`（1,734 B，未改）
  - `tools/validate-graph.mjs`：`f9fc628475da03a84a18b9cc1ad9d49a042408b82e7fe679d5739fb44fb50fbd`（25,353 B）
  - `reports/GRAPH-VALIDATION.md`：`5921c8781473ef53335a0e96d2669c393074d7f0705d46119d3e60eae0715ca6`（4,673 B）
- **最终结论：FAIL（需修复后复核）**。阻塞项 **5 项**：结构契约 B1（361 个节点 `sourceFile` 路径口径）与语义阻塞 S1–S4（#144、#236、#550、#566）；另有 **95 条 P2 非阻塞建议**。阻塞项均未关闭；本轮 QA 不修改数据，按任务要求退回标注者修复后复核。

## 0. 结论摘要

| 维度 | 独立复核结果 | 判定 |
|---|---|---:|
| 官方校验器 | `node tools/validate-graph.mjs` → PASS；error 0 / warning 0；临时重生成报告与仓库报告逐字节一致 | 通过（0 error） |
| 独立结构重算 | 核心图约束全部通过；361 节点、740 边、四类 370/347/9/14、强度 228/512/0、来源 editorial 740、跨课程 329、跨方向 116、覆盖 100%、连通 1（最大 361）、先修无环、无自环/同型重复/对称乱序/越界/未知字段、`stats` 11 键一致 | 核心通过，但见 B1 |
| 节点源全量回读 | 361/361 ID、标题、layer 与源一致；v1 25、extension 48、v2 288 的 Markdown H1 也全部一致；无缺/多节点；随机 20 节点 20/20 标题一致 | 通过 |
| 越界/哈希（标注产物） | 基线 1,787 文件中仅 `KNOWLEDGE-GRAPH.md` 修改（允许）；新增 4 个标注文件 + 1 个 QA 报告，均在允许路径；无删除、无节点源或题库改动 | 通过（另有并行 QA 越界过程产物，见 §3.4） |
| 语义抽样 | 抽 **447/740（60.4%）**；prerequisite 128、related 296、contrast 9/9、appliesTo 14/14；全部 116 跨方向、全部 229 涉及 v1/extension 的边、全部 0 同对多/0 legacy/0 derived；每方向 ≥17；348 通过 / 95 P2 / 4 P1 | **不通过（4 条语义阻塞）** |
| 节点 `sourceFile` 契约 | 361/361 为学段根相对，按规范题库根解析 0/361 存在；校验器按学段根解析而误 PASS | **B1 阻塞** |
| 既有 QA 报告冲突 | 复核期间出现的并行 PASS 报告未识别 B1 与 4 条语义阻塞；KG 已被更新为“QA 已通过”，该声明不成立 | 见 §7 |
| **最终结论** | **FAIL（需修复后复核）：B1 + S1–S4 共 5 项阻塞未关闭；95 条 P2 保留** | **FAIL** |

- 语义样本实际为 **447 条不同边**，高于最低要求 `max(80, 30%×740)=222`；全部必查项满足。
- 4 条语义阻塞为：**#144**（先修方向与 note 依据相反）、**#236**（先修不成立且 note 与目标章内容不符）、**#550**（related note 把“预付款”写成负债，事实错误）、**#566**（数字推理↔定义判断为度-1节点凑数边）。
- 本轮未修改任何图数据或节点源；所有阻塞均处于“未关闭”，不能给 PASS。修复后需重新校验并由独立 QA 复核。

## 1. QA 范围、时间、独立性与方法

### 1.1 阅读材料

1. `F:\Study\qingxue-work\1.9.6\RELATION-GRAPH-HANDOFF.md`（重点 §3、§4、§5、§6、§10）；
2. `vocational/KNOWLEDGE-GRAPH.md`（方案 §1–§4 与落地 §5–§6）、`graph/nodes.json`、`graph/relations.json`、`graph/relation-types.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`；
3. 节点权威源：`voc-*/bank/points/*.json`（25）、`extension/taxonomy.json`（48）与 `extension/points/*.md`、`v2/taxonomy.json`（288）与 `v2/points/*.md`、`v2/bank/points/<courseId>/*.json`（题目标签/题干仅用于语义核对）；
4. 对照数据：`extension/taxonomy.json` 的 `v1Links`、`_shared/reference/seed_catalog-v3.json` 的旧 `relatedPointIds`、`jobs/job-index.json` 的 `mappedCourses`、归档基线中的方案层 `KNOWLEDGE-GRAPH.md`；
5. 大学参照 `university/restructure/reports/GRAPH-QA.md`（仅作方法参考，未复制其数据或结论）；
6. 复核期间出现的并行 QA 报告 `reports/GRAPH-QA.md`（22:39–22:40，SHA-256 `789756020345e14127b6b3891cf82997b191d5601b41c1a85313755ee6fb187e`；已先保存副本到临时目录，再用本独立报告替换，见 §7）。

### 1.2 独立性与写入控制

- 本次 QA 未参与职教节点清单生成、关系边标注/合并、校验器或校验报告编写、`KNOWLEDGE-GRAPH.md` 方案/落地撰写；在本次复核前未向 `vocational/` 写入任何文件。
- 6 名语义复核员按 from 方向分组，各自独立读取样本与源题/范围，未参与标注；分组结果由本次 QA 汇总、复核争议并确定阻塞级别。
- 结构结果来自系统临时目录中的自写脚本（`audit.mjs`、`prepare.mjs`、`merge.mjs` 等），**没有采信官方校验器的 PASS 作为语义/结构结论**；官方校验器只用于基准复跑、报告一致性与变异对照。
- QA 期间唯一仓库写入是本报告；本报告替换了并行 QA 在同一路径写入的报告（原报告副本已留存，SHA 如上）。节点源、图数据、校验器、校验报告、`relation-types.json`、KG 均未被本次 QA 修改。

### 1.3 独立方法

1. **节点重建**：从 `voc-*/bank/points/*.json`、`extension/taxonomy.json`、`v2/taxonomy.json` 独立重建 361 个节点及层级，逐项比对 `id/title/layer/sourceFile`、分组、H1、源文件存在性；按固定种子 `20270101` 随机抽 20 个节点回读（附录 A）。
2. **结构重算**：独立解析 `relations.json` 与注册表，逐边检查顶层/边字段白名单、六字段齐全、类型/强度/来源枚举、端点、自环、对称 `from<to`、同型重复、同对多、覆盖、无向连通分量、prerequisite 环（Kahn + DFS）、`prerequisite+appliesTo` 混合有向图（额外检查）、degree、note 长度/复述、跨课程/跨方向、`stats` 11 键（`audit-result.json`）。
3. **校验器交叉**：在 `vocational/` 只读运行 `node tools/validate-graph.mjs`，并生成报告到临时路径逐字节比较；另在临时副本构造 11 个用例（8 类违规 + 基线 + 节点标题漂移 + 规范 sourceFile 根路径），验证其拦截边界。
4. **越界/哈希**：对 `hash-before-vocational.txt`（首行含 BOM，已按 BOM 解析）做全量 SHA-256 比对；与归档方案层原文逐行比对 KG；检查禁前缀、已知断链、外部仓库产物。
5. **语义抽样**：固定种子 `20270101`；先取 222 条随机样本，再并入全部必查集（跨方向、涉及 v1/extension、contrast、appliesTo、重复 note、度-1 节点关联边、最长先修链），得到 **447 条**；分 6 组逐条复核并输出 `verdicts/issues`，机器核对 447/447 覆盖、索引集合与计数（`merged-findings.json`）。抽样清单见附录 B，P2 明细见附录 C。

### 1.4 局限

- 语义判断基于节点标题/题目标签/范围卡/题干与 note，不引入外部教材或行业专家签字；部分课程边界（尤其“章节顺序是否构成先修”）属编辑口径，本报告以“是否产生实质学习障碍”及是否属于同课程/同题型凑数为主判据。
- 结构为全量检查；语义为**重点抽查 + 必查全覆盖**，不是 740 条逐条专家签字。未抽查的 prerequisite 为 242 条、related 为 51 条（见 §5.1），其残余风险见 §8。
- 独立哈希基线只覆盖 `vocational/`；外部仓库只能凭归档现状、时间戳和文件清单作有限核对（§3.4）；无法证明并行任务的写入意图。
- 复核期间存在另一并行 QA 活动，导致 KG 与 QA 报告在本次复核中途变化（图数据未变）。本报告对该活动只读，不替其证据负责。

## 2. 独立结构复核

### 2.1 节点清单（361）与源回读

| 检查 | 独立结果 | 判定 |
|---|---|---:|
| 节点总数 | **361**（v1 25 / extension 48 / v2 288） | 通过 |
| 分组 | 16 direction / 75 course / 315 chapter；direction ID 集合与 `v2/taxonomy.json` 16 方向一致；章号课程内唯一 | 通过 |
| 节点字段 | 每条仅 `id/title/layer/sourceFile`；ID/标题非空，layer ∈ {v1,extension,v2} | 通过 |
| ID/标题逐字回读 | 361/361 与权威源一致（v1 25 个 JSON 的 `pointId/topic`；extension 48 个 taxonomy 点；v2 288 个 taxonomy 章节）；无缺/多 | 通过 |
| Markdown H1 交叉核对 | v1 25/25、extension 48/48、v2 288/288 的 `points/<id>.md` H1 与 ID 对应标题一致 | 通过 |
| 禁前缀/跨学段 | 无 `jfine-*`/`gks-*`/`job-*`/`jext-*`/`gext-*`/`junior-*`/`senior-*`/`uni-*` 节点；无其它学段节点 | 通过 |
| `sources` 计数 | 25 + 48 + 288 = 361；各层声明数/实际数一致 | 通过 |
| 随机 20 节点 | 20/20 ID/标题一致；20/20 `sourceFile` 路径口径不符 B1（附录 A） | 标题通过、路径见 B1 |
| 同名节点 | 2 组：`多表连接与子查询`（`v2-soft-db-04`/`v2-data-sql-04`）、`数据增删改与事务`（`v2-soft-db-05`/`v2-data-sql-05`）；ID 唯一，源标题本来相同 | 非阻塞观察 |
| sourceFile | **361/361 为学段根相对；规范题库根下 0/361 存在；仅学段根下 361/361 存在** | **B1 阻塞** |

20 个随机节点明细见附录 A；全量 361 个节点的 ID/标题已全部回读，附录 A 是任务要求的固定种子抽检留痕。

### 2.2 边与结构约束

| 指标 | 文件声明 / 官方报告 | 独立重算 | 一致性 |
|---|---:|---:|---:|
| 节点 | 361 | **361** | 一致 |
| 边 | 740 | **740** | 一致 |
| `byType` | prereq 370 / related 347 / contrast 9 / appliesTo 14 | **370 / 347 / 9 / 14** | 一致 |
| `strength` | strong 228 / medium 512 / weak 0 | **228 / 512 / 0** | 一致 |
| `source` | editorial 740 / legacy-related 0 / derived 0 | **740 / 0 / 0** | 一致 |
| 跨课程 / 跨方向 | 329 / 116 | **329 / 116** | 一致 |
| 同对多 / 孤立 / 连通分量 / 最大分量 | 0 / 0 / 1 / 361 | **0 / 0 / 1 / 361** | 一致 |
| `warnings` | 0 | **0**（无同对多提示） | 一致 |
| 覆盖 | 361/361（100%） | **361/361（100%）** | 一致 |
| degree | 未声明 | 最小 1 / 最大 11；度-1 节点 7 个 | 无孤立点 |
| 字段白名单 | 六字段 | 740/740 仅六字段、全部齐全 | 通过 |
| 自环 / 同型重复 / 对称乱序 | 0 | **0 / 0 / 0** | 通过 |
| 反向同类型有向对 | 0 | **0**（prerequisite、appliesTo） | 通过 |
| prerequisite 环 | 无 | **无**（Kahn 361/361；DFS 无环；最长链 7 边） | 通过 |
| prerequisite+appliesTo 合并有向图 | 未要求 | 384 边、Kahn 361/361、DFS 无环 | 额外通过 |
| note | 100% 非空 | 19–56 字符（均值 31.66）；无 <6/敷衍/复述标题；重复 note 1 组 2 条（#313/#474） | 通过（重复见 P2） |
| v2 同课程 prerequisite | — | 331 条全部 from 章号 < to 章号；无同章、无倒置 | 通过 |
| 跨课程 / 非 v2-v2 prerequisite | — | 37 / 7；非 v2-v2 的 7 条已全部进入抽样；跨课程 37 条中 20 条进入抽样（17 条未抽） | 见 §5 |

- 最长先修链（7 边、8 点）：`v2-elec-circuit-01` → `02` → `03` → `v2-elec-motor-01` → `02` → `04` → `05` → `06`；全部样本内复核，链本身无阻塞，链上 #174/#179 有 P2 建议。
- 跨方向 116 条类型分布：prerequisite 5、related 97、contrast 2、appliesTo 12；5 条跨方向 prerequisite（#164、#237、#239、#241、#330）均为“基础/方法→应用”方向，判定成立。
- 层组合：v1-v1 0、v2-v2 511、extension-extension 34、extension-v1 29、extension-v2 115、v1-v2 51；总数 740。**“涉及 v1/extension”共 229 条**（含 34 条同 extension 层的 ext↔ext），本报告全部纳入抽样；不把它们混称为严格“跨层”。

### 2.3 官方校验器复跑与变异对照

- 只读运行 `node tools/validate-graph.mjs` → `PASS；361 节点（v1 25 / ext 48 / v2 288）；边 740；跨课程 329；跨方向 116；连通分量 1（最大 361）；error 0 / warning 0`。
- 将报告重新生成到临时路径，与仓库 `reports/GRAPH-VALIDATION.md` **逐字节一致**（SHA-256 `5921c878…`）。
- 临时副本 11 个用例的结果：基线 PASS；8 类违规（删边、对称反向、未知类型、缺 note、stats 不一致、先修环、重复边、注入 `job-*` 节点）全部按预期 FAIL；**篡改 v2 节点标题仍 PASS**（校验器不回读源标题/ID，非阻塞 GAP）；**把节点 `sourceFile` 改为规范要求的 `vocational/v2/taxonomy.json` 反而 FAIL**（校验器从学段根解析，见 B1）。
- 结论：官方校验器确实能拦截主要结构违规，但它的 0 error 不能覆盖 B1（路径口径）与标题回读缺口；`sourceFile` 根目录与标题回读均应加固。

### 2.4 阻塞结构项 B1：`sourceFile` 不符合 §3.1 的题库根相对契约

- 规范 §3.1 明定 `sourceFile` 为“相对工作区根的路径”，示例为 `junior/junior-math/bank/points/junior-math-congruent-triangles.json`；本任务的工作区根为 `question-bank-v1`（规范开头“适用工作区”），故职教节点应形如 `vocational/voc-…`、`vocational/extension/taxonomy.json`、`vocational/v2/taxonomy.json`。
- 实测：361/361 个节点均为**学段根相对**：
  - v1 25 个：`voc-…/bank/points/…json`（缺 `vocational/`）；
  - extension 48 个：`extension/taxonomy.json`（缺 `vocational/`）；
  - v2 288 个：`v2/taxonomy.json`（缺 `vocational/`）。
- 独立按题库根解析：0/361 存在；按学段根解析：361/361 存在。附录 A 的 20 个随机节点 20/20 呈同一问题；全量 361/361 已逐一比较。
- `tools/validate-graph.mjs` 第 133–134 行用 `path.join(planDir, p.sourceFile)`（`planDir` 为 `vocational/`）检查存在性；KG §5.1 “sourceFile 0 差异”及并行 QA 的“sourceFile 全部存在且映射正确”均在**学段根**口径下成立，与 §3.1 不符。将任一节点改为规范路径 `vocational/v2/taxonomy.json` 后校验器报“不存在”并 FAIL，专门用例已复现。
- 影响：按规范以题库根读取 `nodes.json` 的下游查询/校验/构建会定位不到任何节点源；该字段是 §3.1 必填契约，不是可选风格。`sources[].path` 也应按 §3.1 示例补 `vocational/` 前缀（或由负责人明确统一口径并修改规范/示例；当前不建议）。
- 修复建议：① 361 个 `sourceFile` 改为含 `vocational/` 的题库根相对路径，`sources[].path` 同步；② 校验器改为以 `path.resolve(planDir, "..")` 为题库根解析并断言 `vocational/` 前缀与源类型；③ 重新生成 `GRAPH-VALIDATION.md`、更新 KG/Writers 后重跑；④ 复跑本报告的 20 节点与 B1 用例。
- 状态：**未关闭（阻塞）**。

## 3. 越界、哈希与写入范围核对

### 3.1 标注产物基线比对

`hash-before-vocational.txt` 共 **1,787** 个既有文件（首行 BOM 已处理）。全量 SHA-256 比对结果：

| 项目 | 复核开始（22:33） | 最终（本报告写入后） | 说明 |
|---|---:|---:|---|
| 基线文件 | 1,787 | 1,787 | 开工哈希清单 |
| 新增 | 4 | **5** | 标注 4 个 + QA 报告 1 个 |
| 修改的既有文件 | 1（KG） | **1（KG）** | 仅 `KNOWLEDGE-GRAPH.md` |
| 删除 | 0 | **0** | 无 |
| 当前文件数 | 1,791 | **1,792** | 1,787 + 5 |

- 新增 5 个：`graph/nodes.json`、`graph/relations.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`、`reports/GRAPH-QA.md`；全部在规范 §1.2 允许路径内。
- 修改的既有文件仅 `KNOWLEDGE-GRAPH.md`（§1.2 允许）；其余 1,786 个基线文件 SHA-256 全部一致，`graph/relation-types.json` 逐字节未变；v1/extension/v2/jobs 题库、范围卡、已有验证报告未改。
- 标注阶段（约 19:50–20:01）新增仅上述 4 个，KG 当时仅为状态行 + 追加 §5–§6；并行 QA 在 22:39–22:40 又改了 KG 的 QA 状态（见 §3.2、§7）。

### 3.2 `KNOWLEDGE-GRAPH.md` 变更边界

- 对照归档基线（标注前原文，SHA-256 `5a4a6e80…`）：原 57 个行段 → 现 122 个行段；第 1–3 行未变；**仅第 4 行状态行改写**；原第 5–57 行逐行保留；第 58 行起为追加的 §5–§6（含并行 QA 后的 QA 状态同步）；§1–§4 正文未改。
- 当前 KG（2027-01-01 22:39:57 后）SHA-256 `31139987bc8f81f5c0d89827b538acc12eae89ec603b7932b30cb6b4c10e036d`，13,813 B；其中第 4 行、第 68/71、112、120 行等已出现“独立 QA 已通过（PASS，0 阻塞问题）”的声明。该声明与本报告冲突，见 §7；本次 QA 未修改 KG。
- 归档基线中 `vocational/graph` 仅有 `relation-types.json`，无 `nodes.json`/`relations.json`；本次未把职教图产物写入 Android/归档；发布目录 `F:\Study\learnharness-release` 自 19:45 后无新写入。`F:\Study\learnharness-android` 的 `README.md` 与 `docs/PREVIEW_1.9.6.md` 于 20:07:16、`F:\Study\learnharness-site\README.md` 于 19:50:38 有并行任务文档更新，非职教图产物；无法据本学段哈希归因，仅记录。

### 3.3 禁前缀、断链与来源字段

- 节点/边中无 `jfine-*`、`gks-*`、`job-*` 或其它学段 ID；80 个岗位节点未入图，`mappedCourses` 未作知识边。
- 既有断链 `ext-tourism-study-tour → voc-tourism-safety`：`voc-tourism-safety` 不在节点集、无任何边；`ext-tourism-study-tour` 有 6 条真实节点边（#513、#533、#534、#535、#536 及 #528），未创建断链目标。已在 KG §6 记录，符合“只记录不修”。
- 旧 `relatedPointIds`（v1 11 对）与图无向边重合 0/11，图中无 `legacy-related` 边；`v1Links` 80 对中 28 对与图边端对重合（3 prerequisite + 24 related + 1 appliesTo，见 §5.5），52 对未成边；未发现批量原样映射。
- 来源分布全部 `editorial`，无 `legacy-related`/`derived`；因此“全部 legacy/derived 必查”在本图为空集（已核 0 条）。

### 3.4 并行 QA 的过程产物与范围限制

- 复核期间另一并行 QA 在 `F:\Study\qingxue-work\1.9.6\qa-vocational\` 建立 **20 个文件、508,712 B** 的证据目录（22:35–22:40），并写入 `reports/GRAPH-QA.md`（原 SHA `789756…`）并更新 KG（`update-voc-kg.py`）。这些**不是标注者 19:50–20:01 的产物**，也不是本次 QA 写入；其中证据目录位于规范 §1.2 允许路径之外（建议移到临时目录或清理后再交付）。
- 本次 QA 未修改该目录；读取并行报告后先保存副本到系统临时目录，再由本报告替换仓库内同一路径的报告。由于工作区被并行活动改写，严格“全仓只有允许路径变更”的结论**不能成立**；就标注交付与本次 QA 的仓库写入而言，均在允许路径内（本次 QA 仅写允许路径内的替代 QA 报告）。
- 现有外部 Android/发布/站点目录存在同日的非图文档更新；无职教图产物，但本学段哈希无法覆盖这些外部目录，故“未写 Android/归档/发布/官网”只能表述为“未发现职教图产物写入”，不能扩大为对所有并行活动的归因证明。

## 4. 校验器交叉验证与工具缺口

| 测试 | 预期 | 实际 | 结论 |
|---|---|---|---:|
| 基线 + 报告重生成 | PASS 且逐字节一致 | PASS，报告一致 | 通过 |
| 删除度-1节点唯一关联边（#3 同类） | FAIL | 覆盖/连通/stats 等 7 error，exit 1 | 通过 |
| related 边反向存储 | FAIL | 对称序 error，exit 1 | 通过 |
| 未知类型 | FAIL | 未知类型 + stats 等 error，exit 1 | 通过 |
| 缺 note | FAIL | 缺字段/note 空 error，exit 1 | 通过 |
| stats.edges 篡改 | FAIL | stats 不一致 error，exit 1 | 通过 |
| 追加反向 prerequisite 构成 2 环 | FAIL | 检出环，exit 1 | 通过 |
| 同型重复边 | FAIL | 重复边 error，exit 1 | 通过 |
| 注入 `job-*` 节点/边 | FAIL | 禁前缀 + 节点数等 error，exit 1 | 通过 |
| 篡改 v2 节点标题 | 应 FAIL | **PASS（exit 0）** | 缺口（P2/N6） |
| 按规范把 sourceFile 改为 `vocational/…` | 应 PASS | **FAIL（exit 1）** | B1 证据 |

- 缺口 N6：校验器只检查标题非空、ID 唯一、`sourceFile` 学段根存在，不回读 v1/ext/v2 源标题/H1，也不在 `sources[].path` 上断言前缀；并行 QA 的 21 项变异也复现了同一标题回读 GAP。当前数据经本次 QA 全量回读 361/361 正确，因此标题缺口本身按非阻塞记录；建议修订校验器时补全（可用 junior/senior 校验器的源回读做法）。
- B1 已在 §2.4 单列；标题回读缺口不改变 B1 的阻塞性。建议将两者一并修复，避免“修好节点路径后校验器反而报 FAIL”。

## 5. 语义复核

### 5.1 抽样设计与数量

- **总体**：740 条边；固定种子 **20270101**；使用 `mulberry32(20270101)` 对 `edges` 的 0–739 索引做 Fisher–Yates 洗牌，取前 **222** 条随机样本；并入全部必查集，得到 **447 条（60.4%）**；无需追加配额填充。随机种子、算法、所有抽样索引与原始分组文件保存在系统临时目录，抽样索引 SHA-256 见附录 B。
- **必查集（320 条唯一）**：全部跨方向 116；全部涉及 v1/extension 的边 229（含 34 条 ext↔ext）；全部 contrast 9；全部 appliesTo 14；全部重复 note 关联边 2（#313/#474）；全部度-1节点关联边 7；最长先修链 7；同对多 0、legacy/derived 0 为空集。必查集与随机样本交集 95，并集 447。
- **类型覆盖**：prerequisite **128/370（34.6%）**、related **296/347（85.3%）**、contrast **9/9（100%）**、appliesTo **14/14（100%）**。每类 ≥15 或全查，满足。
- **方向覆盖（关联边数，均 ≥5）**：soft 29、net 19、data 37、elec 48、mech 40、auto 17、acct 30、ecom 48、log 19、mkt 23、nurse 45、elder 36、tour 46、hotel 42、digi 37、career 47。16/16 方向全覆盖。
- **必查项实际覆盖**：跨方向 116/116；涉及 v1/extension 229/229；contrast 9/9；appliesTo 14/14；同对多 0；legacy-related 0；derived 0。均满足。
- **逐条复核**：6 个组独立逐条判定；机器核对 447/447 条有 verdict、索引与输入完全一致、无重复/缺漏；95 条 minor+4 条 problem 均对应 issue；无“ok 却有 issue”。分组计数如下：

| 组 | from 方向 | 条数 | 通过 | P2 | P1 | 最重问题 |
|---|---|---:|---:|---:|---:|---|
| G1 | soft/net/data | 65 | 48 | 17 | 0 | 多条 note 超出/错配节点范围，个别疑似复用理由（P2） |
| G2 | elec/mech/auto | 88 | 74 | 14 | 0 | #448 疑 v1Links 转写、#445/#511/#641 等弱 related（P2） |
| G3 | acct/ecom/log/mkt | 82 | 71 | 9 | 2 | **#236 先修/note 不符；#550 note 事实错误** |
| G4 | nurse/elder | 64 | 48 | 15 | 1 | **#144 先修方向与 note 相反** |
| G5 | tour/hotel | 65 | 45 | 20 | 0 | #188/#192/#193/#195/#201 等章节顺序型弱先修（P2） |
| G6 | digi/career | 83 | 62 | 20 | 1 | **#566 同课程/同题型凑数（度-1 覆盖边）** |
| **合计** | 16 方向 | **447** | **348** | **95** | **4** | 4 条语义阻塞 |

- 按类型：prerequisite 128（80 通过/46 P2/2 P1）、related 296（248/46/2）、contrast 9（8/1/0）、appliesTo 14（12/2/0）。
- 未抽样残余：prerequisite 242 条、related 51 条；contrast/appliesTo 全查。结构上的 331 条同课程先修章号递增、无环、无倒置已全量核验；语义残余风险见 §8。

### 5.2 关键全查项与语义观察

- **contrast 9/9 全查**：9 条均成立（电子焊接↔机械焊接、存货↔固定/无形资产、负债↔所有者权益、必然性↔可能性推理、模拟↔数字电路、变频/伺服↔液压气压、中餐↔西餐、带/链↔齿轮、带/链↔液压气压）。无方向问题；#717 的“钎焊 vs 机械焊接”表述不严谨（目标章本身含钎焊，应限定为软钎焊/锡焊 vs 熔焊/压焊），P2。
- **appliesTo 14/14 全查**：14 条方向均为“方法/工具→应用场景”，无反向；#729（版式→详情页）与 #737（CPR→客房消防）属间接/偏牵强，P2；其余 12 条通过。
- **跨方向 116/116 全查**：5 条 prerequisite 均成立；2 条 contrast 成立；12 条 appliesTo 方向正确；97 条 related 中 1 条 P1（#550，note 事实错误），其余按 P2/通过处理。跨方向 P2 共 20 条。
- **涉及 v1/extension 的 229 条全查**：无 P1；33 条 P2（多为 related note 范围/模板问题与跨层同题对应偏泛）；其余通过。34 条 ext↔ext 同层边亦全部纳入，P2 包括 #661 等。
- **度-1 节点 7 个的关联边全查**：#3、#288 通过；#204、#240、#343、#661 为 P2；**#566 为 P1**（数字推理↔定义判断，唯一覆盖边，明显凑数）。7 个度-1 节点分别为 `v2-acct-basic-01`、`v2-hotel-house-01`、`v2-mech-base-05`、`v2-net-route-02`、`v2-tour-culture-01`、`v2-career-logic-01`、`v2-mech-base-01`。
- **重复 note**：#313（prerequisite：给药技术基础→内分泌与代谢疾病护理）与 #474（related：安全给药与用药观察↔内分泌与代谢疾病护理）共用同一句 note；两条关系本身成立，#474 的“给药技术”指向前者 from 节点，建议分开改写，P2。
- **`v1Links` 重合**：80 对中 28 对与图边端对重合；52 对未成边，旧 `relatedPointIds` 0/11 重合；无批量原样映射。重合边中存在 note 具体性/范围失配（如 #448 疑转写、#470 无防跌倒内容支撑、#527 复述映射，P2）；不据此判为系统性搬运，但建议后续禁止映射自动导入。
- **related 强度/note 口径**：related 中 `strong` 98/347（28.2%），高于 §3.3“related 建议 weak/medium”的软口径；按本报告关键词口径约 109/347 条 related note 使用“直接对应/核心内容/相互衔接/相通”等概括措辞。子复核逐条阅读后，大多数仍属真实同主题/跨层对应，故按系统性 P2 而非阻塞处理；建议统一强度与 note 具体化政策（详见 §6.3、附录 C）。

### 5.3 语义问题分级口径

- **P1（阻塞）**：明确的类型/方向错误、先修不成立且 note 与目标章内容直接冲突、note 事实错误、为覆盖/连通明显凑数。4 条 P1 全部进入 §6.1 问题表并逐条关闭前不得 PASS。
- **P2（非阻塞建议）**：先修偏弱/章节顺序、目标过宽、强度偏高、note 不准确或空泛、related 偏泛/跨场景、appliesTo 偏间接。保留为编辑优化项，不阻止修复后的修复复核；其明细见附录 C，共 95 条。
- 本报告不把“课程章节相邻”一律判为错误；仅当 note 仅以章节顺序、同域、组成/保障/发生场景为依据且不满足“不先学则实质障碍”时，按 P2（少数与 note 直接矛盾或凑数时按 P1）处理。该口径与并行 QA 的 N1 相近，但本报告对 #144/#236 等给出更严格的阻塞判定，因为其 note 已明确与先修方向/目标内容冲突，而非单纯“偏弱”。

## 6. 问题清单、修复要求与复核条件

### 6.1 阻塞问题（5 项，均未关闭）

| 编号 | 类别 | 边/位置 | 问题（独立复核证据） | 建议修复 | 状态 |
|---|---|---|---|---|---:|
| B1 | 结构契约 | `graph/nodes.json` 361 个 `sourceFile`；`tools/validate-graph.mjs` L133–134 | 全部为学段根相对（`v2/taxonomy.json`、`extension/taxonomy.json`、`voc-…/bank/points/…json`），按 §3.1 题库根解析 0/361 存在；校验器用学段根解析故误 PASS，规范路径反而 FAIL；`sources[].path` 亦缺 `vocational/` 前缀 | 361 个 `sourceFile` 改为题库根相对并加 `vocational/`；`sources[].path` 同步；校验器改为 qbank 根解析、断言前缀/源类型；重生成报告与 KG 后重跑 | **未关闭（阻塞）** |
| S1 | 语义/方向 | **#144** `v2-elder-admin-02`《机构运营与质量管理》→ `v2-elder-admin-05`《人力资源与团队建设》（prerequisite/medium） | note 自称“人力资源与团队建设是机构运营与质量管理的重要保障”，支持 05→02，与边方向 02→05 相反；两者是相互支撑的管理职能，非硬性先后 | 删除该先修或改 related；若保留先修，应按 note 反向为 05→02 并复核全图无环；不得保留现方向 | **未关闭（阻塞）** |
| S2 | 语义/先修 | **#236** `v2-log-warehouse-05`《配送中心与配送路线》→ `v2-log-warehouse-06`《仓储安全与异常处理》（prerequisite/medium） | 目标章考消防、暴雨受潮、盘点差异、货架/危险品泄漏、出库复核少件，不含“配送运输与交接异常”；源章只考配送中心/路线里程；note 作为“仓储异常处理重要组成部分”与两端内容不符，先修不成立 | 删除；如确有联系改 related 并按出库复核/交接差错重写 note；源章需确有相关内容 | **未关闭（阻塞）** |
| S3 | 语义/事实 | **#550** `v2-acct-finance-04`《负债核算》↔ `v2-log-scm-02`《采购与供应商管理》（related/medium） | note 原文“采购与供应商管理形成应付账款、预付款等负债”；**预付款项（预付账款）是资产**，不是负债；目标章标签/样题只涉及应付账款、应付职工薪酬、短期借款、应交增值税、应付票据等 | 保留 related/medium，改写 note 为“应付账款、应付票据、应交税费等负债”；若提预付款须注明其属于资产；重跑校验 | **未关闭（阻塞）** |
| S4 | 语义/凑数 | **#566** `v2-career-logic-01`《数字推理与数列规律》↔ `v2-career-logic-02`《定义判断》（related/medium） | 两端仅同属“判断推理基础题型”/同一课程；from 考差数列、二级差、间隔组合、倍数数列、平方数列，to 考定义关键要件、概念辨析；note 自述“分别考查数量规律与概念界定”；该边是 `v2-career-logic-01` 唯一覆盖边（度-1），属以同课程/同分类凑边 | 删除该边，改连真正相关节点（如 `v2-career-quant-01` 计算与估算技巧等数字/运算类节点，须给出具体依据）；若确无成立边，按规范报告孤立例外，不得用同题型凑数；删除后重算覆盖/统计 | **未关闭（阻塞）** |

- 以上 5 项均未修复；本轮 QA 不直接改图/节点源。S3 只需改 note（边关系本身成立）；B1 与 S1/S2/S4 会改变 `stats`/校验器行为，必须同步重算并由校验器与独立 QA 复核。
- 若 S2/S4 删除边：先检查两端度与连通性（#236 两端均非度-1；#566 的 from 是度-1，需真实替代边），避免制造孤立点/多分量。

### 6.2 非阻塞问题（P2，95 条）

- 95 条 P2 的逐条边、问题、建议见 **附录 C**；分组：G1 17、G2 14、G3 9、G4 15、G5 20、G6 20；按类型：prerequisite 46、related 46、contrast 1、appliesTo 2；跨方向 20 条、涉及 v1/extension 33 条。
- 主要模式：
  1. **课程章节顺序/组成/保障/场景被写成先修**（约一半 P2）：#188、#192、#193、#201、#203、#215、#221、#240、#253、#255、#259、#269、#275、#289、#291、#299、#318、#323、#327、#337、#343、#346、#355 等；建议改 related 或重写 note，不应以“后续用到/组成/支撑”论证硬先修。
  2. **related note 范围失配/复述标题/空泛**：#417、#421、#422、#429、#438、#441、#448、#470、#474、#486、#490、#491、#511、#521、#524、#527、#538、#592、#593、#616、#641、#648、#651、#658、#661、#708、#713 等；建议按原节点题目/范围限定共同机制，避免把不属于 from/to 范围的考点写入 note。
  3. **强度偏高或口径不一**：#90、#204、#343、#513、#587 等；related 全图 strong 98 条，建议统一按 §3.3 校准。
  4. **contrast/appliesTo 的局部措辞/间接性**：#717、#729、#737。
- 95 条 P2 不作为本次 FAIL 的阻塞依据；但修复阻塞项时建议一并处理高价值项，特别是 #448、#470、#486、#490、#491、#474、#553（详见附录 C）。

### 6.3 系统性非阻塞建议

1. **全量 prerequisite 必要性复核**：本报告只对 128/370 条先修做语义复核；全量关键词初筛发现 **33 条**先修 note 使用“有助于/帮助/组成部分/来源/场景/保障/相互衔接/延伸”等弱依赖措辞，其中 13 条在本次样本（2 条 P1、7 条 P2、4 条通过），20 条未抽样（#26、#36、#44、#53、#56、#88、#91、#92、#120、#131、#203、#224、#228、#251、#258、#267、#270、#273、#337、#354）。建议对所有 370 条先修按“不先学是否有实质障碍”统一复核，避免同类问题在未抽样部分残留。
2. **related/strong 与模板化 note**：98/347 条 related 为 `strong`，与 §3.3“related/contrast 建议 weak/medium”不一致；约 109/347 条含概括式措辞。建议形成统一编辑口径：强度按“必要/直接/一般/弱”校准；note 尽量写共同概念、方法、差异或应用场景，少用“直接对应/核心内容”。
3. **校验器加固**：除 B1 根目录修复外，补回读 v1 `pointId/topic`、extension taxonomy+H1、v2 taxonomy+H1，并断言 `sources[].path` 与 `sourceFile` 的 `vocational/` 前缀及层来源类型；当前 `title-drift` 仍 PASS 已复现。建议增加 `sourceFile` 根路径负向用例，防止回归。
4. **同名节点**：2 组同名（`多表连接与子查询`、`数据增删改与事务`）分属软件/数据两课；ID 唯一、源标题一致，不需改标题；若生成 UI/派生索引，应带课程上下文避免歧义。
5. **`v1Links` 使用纪律**：28/80 重合中有 P2 语义修订（#448/#470/#527 等）；建议把 `v1Links`、旧 `relatedPointIds`、`mappedCourses` 仅作候选，禁止自动导入，后续边改须重跑全量校验与独立 QA。

### 6.4 复跑与关闭条件

1. 修复 B1、S1–S4；同步更新 `stats`（如需改类型/删边/替换边，逐项重算 byType/strength/source/crossCourse/crossDirection/multiTypePairs/components/largestComponent/warnings）。
2. 在 `vocational/` 运行 `node tools/validate-graph.mjs --write-report`，须 PASS、error 0、warning 0；重新生成 `GRAPH-VALIDATION.md`；校验器报告与数据一致。
3. 重新执行 20 节点回读 + B1 根路径检查；复跑 #144/#236/#550/#566 原边（或替代边）；对整改后的 prerequisite 全量复核（至少 33 条弱措辞候选与所有度-1节点关联边）。
4. 更新 `KNOWLEDGE-GRAPH.md` 的 QA 状态与统计（当前 KG 的“QA 已通过”声明不成立，见 §7）；由独立 QA 复跑抽样/争议项后更新本报告结论。
5. 只有 5 项阻塞全部关闭且独立 QA 复核通过，才可写 PASS。

## 7. 对并行 PASS 报告与“QA 已通过”KG 声明的复核（任务 E）

> 本次复核开始时（约 22:33）`vocational/reports/GRAPH-QA.md` 不存在，`KNOWLEDGE-GRAPH.md` 为标注者落地稿（SHA-256 `42a06da9…`；状态“独立 QA 待复核”）。复核中途（22:39–22:40）出现另一份署名 lead 的独立 QA 报告，随后 KG 被更新为“独立 QA 已通过（PASS，0 阻塞问题）”。按任务 E，本节记录该冲突，并以本报告的独立复核为准。

### 7.1 并行报告的事实与结论

- 文件：`reports/GRAPH-QA.md`，创建 22:39:43、最后写入 22:40:16，30,711 B，SHA-256 `789756020345e14127b6b3891cf82997b191d5601b41c1a85313755ee6fb187e`（原报告副本在系统临时目录 `prior-GRAPH-QA.md`；本报告已替换该路径文件）。
- 该报告结论 **PASS（0 阻塞问题）**；声称结构 51/51、全量通读 740 条、正式抽样 300 条（40.5%）、21 项变异 20/21、7 组 N1–N7 非阻塞建议；称 `sourceFile` “全部存在且映射正确”；N1 将 #144、#236 等列为“非阻塞课程顺序型先修”；未将 #550、#566 列为问题。
- KG 现被更新为 SHA-256 `31139987…`（13,813 B），第 4 行及第 68/71、112、120 行等写“独立 QA 已通过（PASS，0 阻塞问题）”；并行报告 §8 声称“负责人更新 KG 后只读复核通过”。
- 该并行 QA 还在 `1.9.6/qa-vocational/` 写入 20 个证据文件、508,712 B（22:35–22:40）；该目录不在 §1.2 允许路径内。其 `qa-vocational.mjs` 以 `${STAGE}/${n.sourceFile}` 解析路径，而非题库根；其 300 条样本包含 #144/#236/#550、**不包含 #566**（本报告抽样包含且判 P1）。

### 7.2 两条独立复核的差异与裁定

| 事项 | 并行 PASS 报告 | 本报告独立复核 | 裁定 |
|---|---|---|---|
| `sourceFile` 根路径 | 按学段根解析，判“存在且映射正确” | 按 §3.1 题库根解析，0/361 存在；B1 阻塞 | **本报告**；其脚本未按规范根解析，PASS 前提不成立 |
| #144 方向 | 列入 N1 非阻塞 | note 支持反向 05→02，边 02→05 方向反置；S1 阻塞 | **本报告**；note 与方向直接矛盾，非单纯边界 |
| #236 先修 | 列入 N1 非阻塞 | 目标章无配送运输/交接异常；先修不成立且 note 与目标内容不符；S2 阻塞 | **本报告** |
| #550 note | 未列为问题（样本含该边） | “预付款”是资产不是负债；S3 事实错误，阻塞 | **本报告** |
| #566 凑数 | 其 300 样本未含；报告整体称未发现凑数 | 度-1 唯一覆盖边，数字推理↔定义判断无概念/方法/应用联系；S4 阻塞 | **本报告**；抽样未覆盖，结论不完整 |
| 结构/统计/覆盖/环 | 与本次一致（361/740、0 error、无环等） | 一致（核心结构相同） | 无分歧 |
| 其余 N1–N7 | 非阻塞建议 | 多数对应本报告 P2/工具缺口（#188/#192/#193 等）；建议修订量更大 | 部分一致；阻塞项不因并行 PASS 消失 |

- 裁定：并行报告是详细的独立复核，但**未按 §3.1 的题库根契约验证 `sourceFile`，也未识别 4 条语义阻塞**（其中 #566 不在其样本，#550 在其样本却未发现事实错误），其 PASS 结论不成立。按任务 E，以本报告独立复核为准；不得以并行报告或 KG 的“QA 已通过”替代本报告的 FAIL。KG 的 QA 通过状态属**错误状态声明**，需由负责人在修复后回退/更正；本次 QA 未修改 KG。
- 并行 QA 的 20 文件证据目录是越界的过程产物（不是标注数据），建议移至临时目录或清理；其存在不影响本报告对图数据的独立结论，但破坏了“全仓仅允许路径变更”的清洁性。

## 8. 最终结论与遗留风险

### 8.1 最终结论

**FAIL（需修复后复核）。**

- **阻塞 5 项，均未关闭**：B1（`nodes.json` 361 个 `sourceFile` 路径契约 + 校验器根路径）、S1 #144、S2 #236、S3 #550、S4 #566。
- **非阻塞**：95 条 P2 建议，集中于先修必要性/章节顺序、related note 范围失配/空泛、强度偏高、contrast/appliesTo 个别措辞；另 20 条未抽样弱措辞先修候选建议全量复核。
- 官方校验器 0 error / 0 warning、独立核心结构通过、覆盖/连通/无环/stats 均成立，但这些**不能覆盖** B1 的路径契约与 4 条语义阻塞；并行 PASS 报告及 KG“QA 已通过”声明不成立（§7）。
- 本次 QA 未修改图数据、节点源、校验器、校验报告或 KG；仅写本报告并将原并行报告备份到临时目录。修复后需重新执行本报告 §6.4 的复核。

### 8.2 遗留风险与后续

1. **未抽样语义风险**：242 条 prerequisite、51 条 related 未进入正式样本；全量关键词初筛的 20 条未抽样弱措辞先修（#26 等）提示可能存在同型 P2，需全量复核。contrast/appliesTo 已全查。
2. **编辑边界主观性**：先修必要性与 strength 判定涉及课程口径；本报告已将明显矛盾/事实错误列为 P1，弱边界列为 P2，仍建议内容负责人对 P2 逐条裁定。
3. **并行流程风险**：另一并行 QA 仍可能在后续写入 KG/报告/证据目录；当前 KG 的 QA PASS 声明与本报告冲突，需负责人校正并避免覆盖本报告前未复核。并行证据目录在允许路径外。
4. **外部归因限制**：Android/site 存在同日非图文档更新，本学段哈希无法覆盖外部目录；能确认的是归档 `vocational/graph` 无本次 nodes/relations、发布目录 19:45 后无新写入；不能把并行外部活动全部归因于本标注。
5. **校验器长期维护**：标题/源回读缺口与 sourceFile 根路径问题应一并修复，并补充“规范路径应 PASS”的回归用例；否则修复后仍可能误报。
6. **已知既有数据问题**：`ext-tourism-study-tour → voc-tourism-safety` 断链已记录、未修复；`voc-tourism-safety` 未进入节点/边；后续由负责人处理，不在本次图中擅自补节点。

---

## 附录 A：固定种子随机抽取 20 个节点与源文件比对

随机种子 `20270101`，对 361 个节点 ID 按字典序排序后以 `mulberry32(20270101)` + Fisher–Yates 无放回抽 20 个。全部 361 个节点均已全量回读；20/20 的 `id`/`title` 与源一致，20/20 的 `sourceFile` 均为学段根相对、不符合 §3.1 的题库根相对要求（见 B1）。

| # | 节点 ID | 层 | 节点标题 | 源标题 | ID/标题 | 节点 `sourceFile` | 规范期望（题库根相对） |
|---:|---|---|---|---|---|---|---|
| 1 | `v2-digi-design-05` | v2 | 品牌视觉与VI基础 | 品牌视觉与VI基础 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 2 | `v2-auto-structure-02` | v2 | 发动机结构与工作原理 | 发动机结构与工作原理 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 3 | `v2-acct-basic-04` | v2 | 原始凭证与记账凭证 | 原始凭证与记账凭证 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 4 | `v2-log-scm-01` | v2 | 供应链概念与结构 | 供应链概念与结构 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 5 | `ext-tourism-homestay` | extension | 民宿运营基础 | 民宿运营基础 | 一致 | `extension/taxonomy.json` | `vocational/extension/taxonomy.json` |
| 6 | `v2-hotel-house-06` | v2 | 客房服务与个性化需求 | 客房服务与个性化需求 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 7 | `ext-biz-live-commerce` | extension | 直播电商运营基础 | 直播电商运营基础 | 一致 | `extension/taxonomy.json` | `vocational/extension/taxonomy.json` |
| 8 | `v2-net-route-03` | v2 | 静态路由与默认路由 | 静态路由与默认路由 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 9 | `v2-soft-web-01` | v2 | HTML文档结构与常用标签 | HTML文档结构与常用标签 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 10 | `v2-soft-prog-06` | v2 | 面向对象基础与异常处理 | 面向对象基础与异常处理 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 11 | `voc-health-fall-prevention` | v1 | 老年人防跌倒 | 老年人防跌倒 | 一致 | `voc-health/bank/points/voc-health-fall-prevention.json` | `vocational/voc-health/bank/points/voc-health-fall-prevention.json` |
| 12 | `v2-nurse-basic-05` | v2 | 卧位、搬运与压力性损伤预防 | 卧位、搬运与压力性损伤预防 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 13 | `v2-ecom-ops-01` | v2 | 选品与商品规划 | 选品与商品规划 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 14 | `ext-digital-color-layout` | extension | 色彩与版式设计基础 | 色彩与版式设计基础 | 一致 | `extension/taxonomy.json` | `vocational/extension/taxonomy.json` |
| 15 | `v2-auto-diag-04` | v2 | 底盘与制动系统故障诊断 | 底盘与制动系统故障诊断 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 16 | `v2-data-viz-02` | v2 | 数据清洗与异常值处理 | 数据清洗与异常值处理 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 17 | `voc-mechanical-metals` | v1 | 常用金属材料 | 常用金属材料 | 一致 | `voc-mechanical/bank/points/voc-mechanical-metals.json` | `vocational/voc-mechanical/bank/points/voc-mechanical-metals.json` |
| 18 | `ext-mech-section-view` | extension | 剖视图与零件图识读 | 剖视图与零件图识读 | 一致 | `extension/taxonomy.json` | `vocational/extension/taxonomy.json` |
| 19 | `v2-data-viz-04` | v2 | 图表选择与可视化规范 | 图表选择与可视化规范 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |
| 20 | `v2-hotel-front-01` | v2 | 前厅部组织与岗位职责 | 前厅部组织与岗位职责 | 一致 | `v2/taxonomy.json` | `vocational/v2/taxonomy.json` |

注：20 个样本中包含 v1 2 个、extension 4 个、v2 14 个；三层的路径缺口相同（均缺 `vocational/` 前缀）。

## 附录 B：正式语义抽样 447 条逐条清单与判定

固定种子 `20270101`；抽样方法见 §5.1。总抽样 **447/740**（60.4%）。`抽样` 列：**R** = 222 条随机样本；**M** = 必查集（全部跨方向、全部涉及 v1/extension 的边、全部 contrast、全部 appliesTo、重复 note、度-1 节点关联边、最长先修链）；**R+M** = 两者交集。索引为 `relations.json.edges` 0-based 下标。

| 组 | # | 类型 | from | to | 抽样 | 判定 |
|---|---:|---|---|---|---|---|
| G2 | 0 | prerequisite | `ext-elec-dc-ac` | `ext-elec-components` | M | 通过 |
| G1 | 1 | prerequisite | `ext-it-computer-hardware` | `ext-it-operating-system` | M | 通过 |
| G1 | 2 | prerequisite | `tech-binary` | `ext-it-computer-hardware` | M | 通过 |
| G3 | 3 | prerequisite | `v2-acct-basic-01` | `v2-acct-basic-02` | M | 通过 |
| G3 | 10 | prerequisite | `v2-acct-basic-05` | `v2-acct-basic-06` | R | 通过 |
| G3 | 15 | prerequisite | `v2-acct-finance-03` | `v2-acct-finance-06` | R | 通过 |
| G3 | 24 | prerequisite | `v2-acct-tax-04` | `v2-acct-tax-06` | R | **P2**（附录 C） |
| G2 | 30 | prerequisite | `v2-auto-diag-02` | `v2-auto-diag-04` | R | 通过 |
| G2 | 32 | prerequisite | `v2-auto-elec-01` | `v2-auto-elec-02` | R | 通过 |
| G2 | 33 | prerequisite | `v2-auto-elec-01` | `v2-auto-elec-03` | R | 通过 |
| G2 | 42 | prerequisite | `v2-auto-structure-01` | `v2-auto-diag-01` | R | 通过 |
| G2 | 47 | prerequisite | `v2-auto-structure-02` | `v2-auto-structure-04` | R | 通过 |
| G2 | 49 | prerequisite | `v2-auto-structure-05` | `v2-auto-diag-04` | R | 通过 |
| G6 | 51 | prerequisite | `v2-career-lang-01` | `v2-career-lang-02` | R | **P2**（附录 C） |
| G6 | 54 | prerequisite | `v2-career-lang-03` | `v2-career-lang-04` | R | **P2**（附录 C） |
| G6 | 55 | prerequisite | `v2-career-lang-03` | `v2-career-lang-05` | R | **P2**（附录 C） |
| G6 | 57 | prerequisite | `v2-career-lang-04` | `v2-career-lang-06` | R | **P2**（附录 C） |
| G6 | 59 | prerequisite | `v2-career-logic-03` | `v2-career-logic-04` | R | **P2**（附录 C） |
| G6 | 65 | prerequisite | `v2-career-quant-04` | `v2-career-quant-05` | R | 通过 |
| G6 | 66 | prerequisite | `v2-career-quant-05` | `v2-career-quant-06` | R | 通过 |
| G1 | 68 | prerequisite | `v2-data-python-01` | `v2-data-python-03` | R | 通过 |
| G1 | 69 | prerequisite | `v2-data-python-02` | `v2-data-python-03` | R | 通过 |
| G1 | 70 | prerequisite | `v2-data-python-03` | `v2-data-python-04` | R | 通过 |
| G1 | 71 | prerequisite | `v2-data-python-04` | `v2-data-python-05` | R | **P2**（附录 C） |
| G1 | 74 | prerequisite | `v2-data-sql-01` | `v2-data-sql-05` | R | **P2**（附录 C） |
| G1 | 76 | prerequisite | `v2-data-sql-02` | `v2-data-sql-03` | R | 通过 |
| G1 | 79 | prerequisite | `v2-data-sql-04` | `v2-data-sql-06` | R | **P2**（附录 C） |
| G1 | 82 | prerequisite | `v2-data-viz-01` | `v2-data-viz-04` | R | 通过 |
| G1 | 85 | prerequisite | `v2-data-viz-03` | `v2-data-viz-05` | R | **P2**（附录 C） |
| G6 | 90 | prerequisite | `v2-digi-design-02` | `v2-digi-design-03` | R | **P2**（附录 C） |
| G6 | 97 | prerequisite | `v2-digi-design-04` | `v2-digi-design-06` | R | **P2**（附录 C） |
| G6 | 98 | prerequisite | `v2-digi-design-05` | `v2-digi-design-06` | R | **P2**（附录 C） |
| G6 | 101 | prerequisite | `v2-digi-image-02` | `v2-digi-image-03` | R | 通过 |
| G6 | 105 | prerequisite | `v2-digi-image-03` | `v2-digi-image-05` | R | **P2**（附录 C） |
| G6 | 113 | prerequisite | `v2-digi-video-03` | `v2-digi-video-05` | R | **P2**（附录 C） |
| G3 | 116 | prerequisite | `v2-ecom-basic-01` | `v2-ecom-basic-02` | R | 通过 |
| G3 | 118 | prerequisite | `v2-ecom-basic-01` | `v2-ecom-basic-05` | R | 通过 |
| G3 | 123 | prerequisite | `v2-ecom-basic-03` | `v2-ecom-basic-06` | R | **P2**（附录 C） |
| G3 | 132 | prerequisite | `v2-ecom-ops-01` | `v2-ecom-ops-02` | R | 通过 |
| G3 | 134 | prerequisite | `v2-ecom-ops-02` | `v2-ecom-ops-03` | R | 通过 |
| G3 | 135 | prerequisite | `v2-ecom-ops-02` | `v2-ecom-ops-04` | R | 通过 |
| G3 | 137 | prerequisite | `v2-ecom-ops-04` | `v2-ecom-ops-05` | R | 通过 |
| G4 | 139 | prerequisite | `v2-elder-admin-01` | `v2-elder-admin-02` | R | 通过 |
| G4 | 143 | prerequisite | `v2-elder-admin-02` | `v2-elder-admin-04` | R | **P2**（附录 C） |
| G4 | 144 | prerequisite | `v2-elder-admin-02` | `v2-elder-admin-05` | R | **P1**（§5.3） |
| G4 | 147 | prerequisite | `v2-elder-admin-03` | `v2-elder-admin-06` | R | **P2**（附录 C） |
| G4 | 149 | prerequisite | `v2-elder-care-01` | `v2-elder-care-02` | R | 通过 |
| G4 | 153 | prerequisite | `v2-elder-care-03` | `v2-elder-care-04` | R | 通过 |
| G4 | 156 | prerequisite | `v2-elder-care-05` | `v2-elder-care-06` | R | **P2**（附录 C） |
| G4 | 159 | prerequisite | `v2-elder-rehab-01` | `v2-elder-rehab-06` | R | 通过 |
| G4 | 161 | prerequisite | `v2-elder-rehab-03` | `v2-elder-rehab-04` | R | 通过 |
| G2 | 164 | prerequisite | `v2-elec-circuit-01` | `v2-auto-elec-01` | M | 通过 |
| G2 | 165 | prerequisite | `v2-elec-circuit-01` | `v2-elec-circuit-02` | M | 通过 |
| G2 | 166 | prerequisite | `v2-elec-circuit-01` | `v2-elec-circuit-03` | R | 通过 |
| G2 | 168 | prerequisite | `v2-elec-circuit-02` | `v2-elec-circuit-03` | M | 通过 |
| G2 | 170 | prerequisite | `v2-elec-circuit-03` | `v2-elec-motor-01` | R+M | 通过 |
| G2 | 173 | prerequisite | `v2-elec-motor-01` | `v2-elec-motor-02` | M | 通过 |
| G2 | 174 | prerequisite | `v2-elec-motor-02` | `v2-elec-motor-04` | M | **P2**（附录 C） |
| G2 | 176 | prerequisite | `v2-elec-motor-03` | `v2-elec-motor-04` | R | 通过 |
| G2 | 177 | prerequisite | `v2-elec-motor-03` | `v2-elec-motor-05` | R | 通过 |
| G2 | 178 | prerequisite | `v2-elec-motor-04` | `v2-elec-motor-05` | M | 通过 |
| G2 | 179 | prerequisite | `v2-elec-motor-05` | `v2-elec-motor-06` | R+M | **P2**（附录 C） |
| G2 | 180 | prerequisite | `v2-elec-plc-01` | `v2-elec-plc-02` | R | 通过 |
| G5 | 188 | prerequisite | `v2-hotel-food-01` | `v2-hotel-food-03` | R | **P2**（附录 C） |
| G5 | 192 | prerequisite | `v2-hotel-food-02` | `v2-hotel-food-06` | R | **P2**（附录 C） |
| G5 | 193 | prerequisite | `v2-hotel-food-03` | `v2-hotel-food-04` | R | **P2**（附录 C） |
| G5 | 194 | prerequisite | `v2-hotel-food-04` | `v2-hotel-food-05` | R | **P2**（附录 C） |
| G5 | 195 | prerequisite | `v2-hotel-food-04` | `v2-hotel-food-06` | R | **P2**（附录 C） |
| G5 | 199 | prerequisite | `v2-hotel-front-02` | `v2-hotel-front-06` | R | 通过 |
| G5 | 201 | prerequisite | `v2-hotel-front-03` | `v2-hotel-front-05` | R | **P2**（附录 C） |
| G5 | 202 | prerequisite | `v2-hotel-front-03` | `v2-hotel-front-06` | R | **P2**（附录 C） |
| G5 | 204 | prerequisite | `v2-hotel-house-01` | `v2-hotel-house-02` | M | **P2**（附录 C） |
| G3 | 215 | prerequisite | `v2-log-basic-02` | `v2-log-basic-05` | R | 通过 |
| G3 | 220 | prerequisite | `v2-log-scm-01` | `v2-log-scm-04` | R | 通过 |
| G3 | 221 | prerequisite | `v2-log-scm-01` | `v2-log-scm-05` | R | **P2**（附录 C） |
| G3 | 225 | prerequisite | `v2-log-scm-03` | `v2-log-scm-04` | R | 通过 |
| G3 | 234 | prerequisite | `v2-log-warehouse-03` | `v2-log-warehouse-04` | R | 通过 |
| G3 | 236 | prerequisite | `v2-log-warehouse-05` | `v2-log-warehouse-06` | R | **P1**（§5.3） |
| G2 | 237 | prerequisite | `v2-mech-base-03` | `v2-auto-structure-05` | M | 通过 |
| G2 | 239 | prerequisite | `v2-mech-base-04` | `v2-auto-structure-05` | R+M | 通过 |
| G2 | 240 | prerequisite | `v2-mech-base-04` | `v2-mech-base-05` | M | **P2**（附录 C） |
| G2 | 241 | prerequisite | `v2-mech-base-06` | `v2-auto-structure-06` | M | 通过 |
| G2 | 247 | prerequisite | `v2-mech-drawing-04` | `v2-mech-drawing-06` | R | 通过 |
| G2 | 249 | prerequisite | `v2-mech-sensor-01` | `v2-mech-sensor-02` | R | 通过 |
| G2 | 253 | prerequisite | `v2-mech-sensor-02` | `v2-mech-sensor-06` | R | **P2**（附录 C） |
| G2 | 255 | prerequisite | `v2-mech-sensor-04` | `v2-mech-sensor-06` | R | **P2**（附录 C） |
| G3 | 259 | prerequisite | `v2-mkt-basic-02` | `v2-mkt-basic-04` | R | **P2**（附录 C） |
| G3 | 260 | prerequisite | `v2-mkt-basic-03` | `v2-mkt-basic-04` | R | 通过 |
| G3 | 263 | prerequisite | `v2-mkt-basic-05` | `v2-mkt-basic-06` | R | 通过 |
| G3 | 268 | prerequisite | `v2-mkt-consumer-02` | `v2-mkt-consumer-05` | R | 通过 |
| G3 | 269 | prerequisite | `v2-mkt-consumer-03` | `v2-mkt-consumer-05` | R | **P2**（附录 C） |
| G3 | 275 | prerequisite | `v2-mkt-sales-03` | `v2-mkt-sales-04` | R | **P2**（附录 C） |
| G1 | 281 | prerequisite | `v2-net-basic-02` | `v2-net-basic-03` | R | 通过 |
| G1 | 285 | prerequisite | `v2-net-basic-05` | `v2-net-basic-06` | R | 通过 |
| G1 | 288 | prerequisite | `v2-net-route-01` | `v2-net-route-02` | R+M | 通过 |
| G1 | 289 | prerequisite | `v2-net-route-01` | `v2-net-route-05` | R | **P2**（附录 C） |
| G1 | 291 | prerequisite | `v2-net-route-04` | `v2-net-route-06` | R | **P2**（附录 C） |
| G1 | 292 | prerequisite | `v2-net-route-05` | `v2-net-route-06` | R | 通过 |
| G1 | 293 | prerequisite | `v2-net-route-05` | `v2-net-sec-02` | R | 通过 |
| G1 | 295 | prerequisite | `v2-net-sec-01` | `v2-net-sec-03` | R | 通过 |
| G1 | 296 | prerequisite | `v2-net-sec-01` | `v2-net-sec-05` | R | 通过 |
| G1 | 299 | prerequisite | `v2-net-sec-04` | `v2-net-sec-06` | R | **P2**（附录 C） |
| G4 | 301 | prerequisite | `v2-nurse-basic-01` | `v2-nurse-surgical-01` | R | 通过 |
| G4 | 306 | prerequisite | `v2-nurse-basic-02` | `v2-nurse-internal-01` | R | 通过 |
| G4 | 309 | prerequisite | `v2-nurse-basic-03` | `v2-nurse-basic-05` | R | **P2**（附录 C） |
| G4 | 310 | prerequisite | `v2-nurse-basic-03` | `v2-nurse-internal-06` | R | 通过 |
| G4 | 312 | prerequisite | `v2-nurse-basic-04` | `v2-nurse-internal-02` | R | 通过 |
| G4 | 313 | prerequisite | `v2-nurse-basic-04` | `v2-nurse-internal-04` | M | 通过 |
| G4 | 317 | prerequisite | `v2-nurse-basic-06` | `v2-nurse-internal-03` | R | 通过 |
| G4 | 318 | prerequisite | `v2-nurse-surgical-01` | `v2-nurse-surgical-02` | R | **P2**（附录 C） |
| G4 | 319 | prerequisite | `v2-nurse-surgical-01` | `v2-nurse-surgical-03` | R | 通过 |
| G4 | 323 | prerequisite | `v2-nurse-surgical-02` | `v2-nurse-surgical-03` | R | **P2**（附录 C） |
| G4 | 327 | prerequisite | `v2-nurse-surgical-05` | `v2-nurse-surgical-06` | R | **P2**（附录 C） |
| G1 | 328 | prerequisite | `v2-soft-db-01` | `v2-soft-db-02` | R | 通过 |
| G1 | 329 | prerequisite | `v2-soft-db-01` | `v2-soft-db-06` | R | 通过 |
| G1 | 330 | prerequisite | `v2-soft-db-02` | `ext-it-sql-dml` | M | 通过 |
| G1 | 341 | prerequisite | `v2-soft-web-02` | `v2-soft-web-03` | R | 通过 |
| G1 | 342 | prerequisite | `v2-soft-web-04` | `v2-soft-web-05` | R | 通过 |
| G5 | 343 | prerequisite | `v2-tour-culture-01` | `v2-tour-culture-02` | R+M | **P2**（附录 C） |
| G5 | 345 | prerequisite | `v2-tour-culture-02` | `v2-tour-culture-04` | R | 通过 |
| G5 | 346 | prerequisite | `v2-tour-culture-02` | `v2-tour-culture-05` | R | **P2**（附录 C） |
| G5 | 355 | prerequisite | `v2-tour-guide-05` | `v2-tour-guide-06` | R | **P2**（附录 C） |
| G5 | 358 | prerequisite | `v2-tour-policy-01` | `v2-tour-policy-04` | R | 通过 |
| G5 | 362 | prerequisite | `v2-tour-policy-02` | `v2-tour-policy-06` | R | 通过 |
| G5 | 363 | prerequisite | `v2-tour-policy-03` | `v2-tour-guide-05` | R | 通过 |
| G2 | 367 | prerequisite | `voc-electrical-safety` | `v2-elec-motor-05` | M | 通过 |
| G2 | 368 | prerequisite | `voc-mechanical-three-view` | `ext-mech-section-view` | R+M | 通过 |
| G2 | 369 | prerequisite | `voc-mechanical-turning` | `ext-mech-cnc` | M | 通过 |
| G3 | 370 | related | `ext-biz-ecommerce` | `ext-biz-live-commerce` | M | 通过 |
| G3 | 371 | related | `ext-biz-ecommerce` | `ext-biz-logistics` | M | 通过 |
| G3 | 372 | related | `ext-biz-ecommerce` | `v2-ecom-basic-01` | M | 通过 |
| G3 | 373 | related | `ext-biz-ecommerce` | `v2-ecom-basic-02` | M | 通过 |
| G3 | 374 | related | `ext-biz-ecommerce` | `v2-ecom-ops-01` | M | 通过 |
| G3 | 375 | related | `ext-biz-financial-statements` | `v2-acct-basic-06` | M | 通过 |
| G3 | 376 | related | `ext-biz-financial-statements` | `v2-acct-finance-06` | R+M | 通过 |
| G3 | 377 | related | `ext-biz-financial-statements` | `voc-business-bookkeeping` | R+M | 通过 |
| G6 | 378 | related | `ext-biz-hr` | `ext-career-communication` | M | 通过 |
| G6 | 379 | related | `ext-biz-hr` | `ext-career-job-search` | M | 通过 |
| G6 | 380 | related | `ext-biz-hr` | `v2-career-logic-06` | M | **P2**（附录 C） |
| G6 | 381 | related | `ext-biz-hr` | `v2-elder-admin-05` | M | 通过 |
| G3 | 382 | related | `ext-biz-live-commerce` | `v2-ecom-marketing-01` | R+M | 通过 |
| G3 | 383 | related | `ext-biz-live-commerce` | `v2-ecom-marketing-04` | M | 通过 |
| G3 | 384 | related | `ext-biz-live-commerce` | `v2-ecom-marketing-06` | M | 通过 |
| G3 | 385 | related | `ext-biz-logistics` | `v2-ecom-basic-04` | M | 通过 |
| G3 | 386 | related | `ext-biz-logistics` | `v2-log-basic-01` | R+M | 通过 |
| G3 | 387 | related | `ext-biz-logistics` | `v2-log-basic-02` | M | 通过 |
| G3 | 388 | related | `ext-biz-logistics` | `v2-log-warehouse-02` | M | 通过 |
| G3 | 389 | related | `ext-biz-tax-invoice` | `v2-acct-basic-04` | M | 通过 |
| G3 | 390 | related | `ext-biz-tax-invoice` | `v2-acct-tax-01` | M | 通过 |
| G3 | 391 | related | `ext-biz-tax-invoice` | `v2-acct-tax-02` | M | 通过 |
| G3 | 392 | related | `ext-biz-tax-invoice` | `voc-business-bookkeeping` | R+M | 通过 |
| G6 | 393 | related | `ext-career-communication` | `ext-career-ethics` | M | 通过 |
| G6 | 394 | related | `ext-career-communication` | `ext-career-job-search` | R+M | 通过 |
| G6 | 395 | related | `ext-career-communication` | `ext-career-office-writing` | M | 通过 |
| G6 | 396 | related | `ext-career-communication` | `ext-health-nursing-record` | R+M | 通过 |
| G6 | 397 | related | `ext-career-communication` | `ext-tourism-food-service` | M | 通过 |
| G6 | 398 | related | `ext-career-communication` | `v2-career-lang-06` | M | 通过 |
| G6 | 399 | related | `ext-career-communication` | `v2-hotel-front-04` | R+M | 通过 |
| G6 | 400 | related | `ext-career-communication` | `v2-mkt-sales-01` | R+M | 通过 |
| G6 | 401 | related | `ext-career-communication` | `v2-nurse-basic-01` | M | 通过 |
| G6 | 402 | related | `ext-career-communication` | `v2-tour-guide-03` | R+M | 通过 |
| G6 | 403 | related | `ext-career-data-reasoning` | `ext-career-office-software` | R+M | 通过 |
| G6 | 404 | related | `ext-career-data-reasoning` | `v2-career-logic-04` | R+M | 通过 |
| G6 | 405 | related | `ext-career-data-reasoning` | `v2-career-logic-05` | M | 通过 |
| G6 | 406 | related | `ext-career-data-reasoning` | `v2-career-quant-05` | M | 通过 |
| G6 | 407 | related | `ext-career-data-reasoning` | `v2-career-quant-06` | M | 通过 |
| G6 | 408 | related | `ext-career-ethics` | `ext-career-job-search` | R+M | 通过 |
| G6 | 409 | related | `ext-career-ethics` | `ext-tourism-travel-agency` | M | 通过 |
| G6 | 410 | related | `ext-career-ethics` | `v2-career-logic-06` | R+M | 通过 |
| G6 | 411 | related | `ext-career-ethics` | `v2-ecom-basic-05` | M | 通过 |
| G6 | 412 | related | `ext-career-ethics` | `voc-electrical-safety` | M | 通过 |
| G6 | 413 | related | `ext-career-job-search` | `v2-career-lang-06` | M | 通过 |
| G6 | 414 | related | `ext-career-job-search` | `v2-career-logic-06` | M | 通过 |
| G6 | 415 | related | `ext-career-office-software` | `ext-digital-ai-prompt` | R+M | 通过 |
| G6 | 416 | related | `ext-career-office-software` | `ext-it-operating-system` | M | 通过 |
| G6 | 417 | related | `ext-career-office-software` | `v2-data-python-04` | R+M | **P2**（附录 C） |
| G6 | 418 | related | `ext-career-office-software` | `voc-it-pivot-table` | M | 通过 |
| G6 | 419 | related | `ext-career-office-writing` | `ext-health-nursing-record` | R+M | 通过 |
| G6 | 420 | related | `ext-career-office-writing` | `v2-career-lang-06` | R+M | 通过 |
| G6 | 421 | related | `ext-career-office-writing` | `v2-mkt-sales-05` | R+M | **P2**（附录 C） |
| G6 | 422 | related | `ext-career-office-writing` | `v2-tour-policy-03` | M | **P2**（附录 C） |
| G6 | 423 | related | `ext-digital-ai-prompt` | `ext-digital-image-processing` | M | 通过 |
| G6 | 424 | related | `ext-digital-ai-prompt` | `v2-digi-design-01` | M | 通过 |
| G6 | 425 | related | `ext-digital-ai-prompt` | `v2-digi-image-03` | M | 通过 |
| G6 | 426 | related | `ext-digital-ai-prompt` | `v2-digi-video-01` | M | 通过 |
| G6 | 427 | related | `ext-digital-color-layout` | `v2-digi-design-02` | R+M | 通过 |
| G6 | 428 | related | `ext-digital-color-layout` | `v2-digi-design-03` | M | 通过 |
| G6 | 429 | related | `ext-digital-color-layout` | `v2-digi-image-01` | M | **P2**（附录 C） |
| G6 | 430 | related | `ext-digital-copywriting` | `ext-digital-new-media` | M | 通过 |
| G6 | 431 | related | `ext-digital-copywriting` | `v2-digi-design-01` | M | 通过 |
| G6 | 432 | related | `ext-digital-copywriting` | `v2-ecom-marketing-02` | R+M | 通过 |
| G6 | 433 | related | `ext-digital-copywriting` | `v2-mkt-basic-05` | M | 通过 |
| G6 | 434 | related | `ext-digital-image-processing` | `v2-digi-image-01` | M | 通过 |
| G6 | 435 | related | `ext-digital-image-processing` | `v2-digi-image-02` | M | 通过 |
| G6 | 436 | related | `ext-digital-image-processing` | `v2-digi-image-03` | M | 通过 |
| G6 | 437 | related | `ext-digital-new-media` | `ext-digital-short-video` | M | 通过 |
| G6 | 438 | related | `ext-digital-new-media` | `v2-digi-video-05` | M | **P2**（附录 C） |
| G6 | 439 | related | `ext-digital-new-media` | `v2-digi-video-06` | M | 通过 |
| G6 | 440 | related | `ext-digital-new-media` | `v2-ecom-marketing-05` | R+M | 通过 |
| G6 | 441 | related | `ext-digital-short-video` | `v2-digi-video-01` | M | **P2**（附录 C） |
| G6 | 442 | related | `ext-digital-short-video` | `v2-digi-video-02` | M | 通过 |
| G6 | 443 | related | `ext-digital-short-video` | `v2-digi-video-03` | M | 通过 |
| G6 | 444 | related | `ext-digital-short-video` | `v2-ecom-marketing-03` | R+M | 通过 |
| G2 | 445 | related | `ext-elec-components` | `ext-elec-drawings` | R+M | **P2**（附录 C） |
| G2 | 446 | related | `ext-elec-components` | `ext-elec-soldering` | R+M | 通过 |
| G2 | 447 | related | `ext-elec-components` | `v2-elec-circuit-04` | R+M | 通过 |
| G2 | 448 | related | `ext-elec-components` | `voc-electrical-sensors` | M | **P2**（附录 C） |
| G2 | 449 | related | `ext-elec-dc-ac` | `v2-elec-circuit-01` | M | 通过 |
| G2 | 450 | related | `ext-elec-dc-ac` | `v2-elec-circuit-02` | R+M | 通过 |
| G2 | 451 | related | `ext-elec-dc-ac` | `voc-electrical-multimeter` | M | 通过 |
| G2 | 452 | related | `ext-elec-distribution` | `ext-elec-drawings` | M | 通过 |
| G2 | 453 | related | `ext-elec-distribution` | `v2-elec-circuit-02` | M | 通过 |
| G2 | 454 | related | `ext-elec-distribution` | `voc-electrical-safety` | M | 通过 |
| G2 | 455 | related | `ext-elec-drawings` | `v2-elec-motor-03` | M | 通过 |
| G2 | 456 | related | `ext-elec-drawings` | `voc-electrical-motor-control` | M | 通过 |
| G2 | 457 | related | `ext-elec-plc` | `v2-elec-motor-04` | M | 通过 |
| G2 | 458 | related | `ext-elec-plc` | `v2-elec-plc-01` | M | 通过 |
| G2 | 459 | related | `ext-elec-plc` | `v2-elec-plc-02` | M | 通过 |
| G2 | 460 | related | `ext-elec-soldering` | `v2-elec-circuit-04` | M | **P2**（附录 C） |
| G4 | 461 | related | `ext-health-aseptic` | `v2-nurse-basic-03` | R+M | 通过 |
| G4 | 462 | related | `ext-health-aseptic` | `v2-nurse-surgical-02` | R+M | 通过 |
| G4 | 463 | related | `ext-health-aseptic` | `voc-health-hand-hygiene` | M | 通过 |
| G4 | 464 | related | `ext-health-dementia` | `ext-health-eldercare` | M | 通过 |
| G4 | 465 | related | `ext-health-dementia` | `v2-elder-admin-04` | M | 通过 |
| G4 | 466 | related | `ext-health-dementia` | `v2-elder-care-04` | M | 通过 |
| G4 | 467 | related | `ext-health-dementia` | `v2-elder-rehab-05` | M | 通过 |
| G4 | 468 | related | `ext-health-eldercare` | `v2-elder-care-01` | R+M | 通过 |
| G4 | 469 | related | `ext-health-eldercare` | `v2-elder-care-02` | M | 通过 |
| G4 | 470 | related | `ext-health-eldercare` | `voc-health-fall-prevention` | M | **P2**（附录 C） |
| G4 | 471 | related | `ext-health-medication` | `ext-health-nursing-record` | M | 通过 |
| G4 | 472 | related | `ext-health-medication` | `v2-elder-care-05` | M | 通过 |
| G4 | 473 | related | `ext-health-medication` | `v2-nurse-basic-04` | R+M | 通过 |
| G4 | 474 | related | `ext-health-medication` | `v2-nurse-internal-04` | M | **P2**（附录 C） |
| G4 | 475 | related | `ext-health-nursing-record` | `v2-nurse-basic-01` | M | 通过 |
| G4 | 476 | related | `ext-health-nursing-record` | `v2-nurse-surgical-01` | R+M | 通过 |
| G4 | 477 | related | `ext-health-rehabilitation` | `v2-elder-rehab-02` | M | 通过 |
| G4 | 478 | related | `ext-health-rehabilitation` | `v2-elder-rehab-03` | R+M | 通过 |
| G4 | 479 | related | `ext-health-rehabilitation` | `v2-elder-rehab-04` | M | 通过 |
| G4 | 480 | related | `ext-health-rehabilitation` | `v2-nurse-basic-05` | M | 通过 |
| G4 | 481 | related | `ext-health-rehabilitation` | `voc-health-fall-prevention` | R+M | 通过 |
| G1 | 482 | related | `ext-it-data-visualization` | `v2-data-python-05` | M | 通过 |
| G1 | 483 | related | `ext-it-data-visualization` | `v2-data-viz-04` | M | 通过 |
| G1 | 484 | related | `ext-it-data-visualization` | `v2-data-viz-05` | M | 通过 |
| G1 | 485 | related | `ext-it-data-visualization` | `voc-it-pivot-table` | R+M | 通过 |
| G1 | 486 | related | `ext-it-network-ip` | `ext-it-operating-system` | M | **P2**（附录 C） |
| G1 | 487 | related | `ext-it-network-ip` | `tech-binary` | M | 通过 |
| G1 | 488 | related | `ext-it-network-ip` | `v2-net-basic-01` | R+M | 通过 |
| G1 | 489 | related | `ext-it-network-ip` | `v2-net-basic-04` | R+M | 通过 |
| G1 | 490 | related | `ext-it-network-ip` | `voc-it-wireless-network` | M | **P2**（附录 C） |
| G1 | 491 | related | `ext-it-operating-system` | `v2-soft-prog-01` | R+M | **P2**（附录 C） |
| G1 | 492 | related | `ext-it-software-testing` | `v2-soft-prog-06` | M | 通过 |
| G1 | 493 | related | `ext-it-software-testing` | `v2-soft-web-06` | R+M | **P2**（附录 C） |
| G1 | 494 | related | `ext-it-software-testing` | `voc-it-program-flow` | M | 通过 |
| G1 | 495 | related | `ext-it-sql-dml` | `v2-data-sql-05` | M | **P2**（附录 C） |
| G1 | 496 | related | `ext-it-sql-dml` | `v2-soft-db-05` | R+M | 通过 |
| G1 | 497 | related | `ext-it-sql-dml` | `voc-it-database-query` | M | **P2**（附录 C） |
| G2 | 498 | related | `ext-mech-cnc` | `ext-mech-heat-treatment` | M | 通过 |
| G2 | 499 | related | `ext-mech-cnc` | `ext-mech-measurement` | M | 通过 |
| G2 | 500 | related | `ext-mech-cnc` | `v2-mech-drawing-04` | M | 通过 |
| G2 | 501 | related | `ext-mech-heat-treatment` | `ext-mech-welding` | M | 通过 |
| G2 | 502 | related | `ext-mech-heat-treatment` | `voc-mechanical-metals` | R+M | 通过 |
| G2 | 503 | related | `ext-mech-measurement` | `v2-mech-drawing-05` | M | 通过 |
| G2 | 504 | related | `ext-mech-measurement` | `voc-mechanical-tolerance` | M | 通过 |
| G2 | 505 | related | `ext-mech-measurement` | `voc-mechanical-turning` | M | 通过 |
| G2 | 506 | related | `ext-mech-section-view` | `v2-mech-drawing-03` | M | 通过 |
| G2 | 507 | related | `ext-mech-section-view` | `v2-mech-drawing-06` | R+M | 通过 |
| G2 | 508 | related | `ext-mech-transmission` | `v2-auto-structure-05` | M | 通过 |
| G2 | 509 | related | `ext-mech-transmission` | `v2-mech-base-02` | R+M | 通过 |
| G2 | 510 | related | `ext-mech-transmission` | `v2-mech-base-03` | R+M | 通过 |
| G2 | 511 | related | `ext-mech-welding` | `v2-mech-drawing-06` | M | **P2**（附录 C） |
| G2 | 512 | related | `ext-mech-welding` | `voc-mechanical-metals` | M | 通过 |
| G5 | 513 | related | `ext-tourism-culture` | `ext-tourism-study-tour` | R+M | **P2**（附录 C） |
| G5 | 514 | related | `ext-tourism-culture` | `v2-tour-culture-02` | R+M | 通过 |
| G5 | 515 | related | `ext-tourism-culture` | `v2-tour-culture-05` | R+M | 通过 |
| G5 | 516 | related | `ext-tourism-culture` | `v2-tour-culture-06` | M | 通过 |
| G5 | 517 | related | `ext-tourism-culture` | `v2-tour-guide-03` | M | 通过 |
| G5 | 518 | related | `ext-tourism-culture` | `voc-tourism-guiding` | R+M | 通过 |
| G5 | 519 | related | `ext-tourism-food-service` | `v2-hotel-food-02` | R+M | 通过 |
| G5 | 520 | related | `ext-tourism-food-service` | `v2-hotel-food-03` | M | 通过 |
| G5 | 521 | related | `ext-tourism-food-service` | `v2-hotel-food-06` | M | **P2**（附录 C） |
| G5 | 522 | related | `ext-tourism-food-service` | `v2-tour-guide-04` | M | 通过 |
| G5 | 523 | related | `ext-tourism-homestay` | `ext-tourism-travel-agency` | M | 通过 |
| G5 | 524 | related | `ext-tourism-homestay` | `v2-hotel-front-01` | R+M | **P2**（附录 C） |
| G5 | 525 | related | `ext-tourism-homestay` | `v2-hotel-house-06` | M | 通过 |
| G5 | 526 | related | `ext-tourism-homestay` | `voc-tourism-check-in` | M | 通过 |
| G5 | 527 | related | `ext-tourism-homestay` | `voc-tourism-housekeeping` | M | **P2**（附录 C） |
| G5 | 528 | related | `ext-tourism-safety` | `ext-tourism-study-tour` | M | 通过 |
| G5 | 529 | related | `ext-tourism-safety` | `v2-hotel-house-05` | M | 通过 |
| G5 | 530 | related | `ext-tourism-safety` | `v2-tour-guide-06` | M | 通过 |
| G5 | 531 | related | `ext-tourism-safety` | `v2-tour-policy-04` | M | 通过 |
| G5 | 532 | related | `ext-tourism-safety` | `voc-tourism-lost-guest` | M | 通过 |
| G5 | 533 | related | `ext-tourism-study-tour` | `ext-tourism-travel-agency` | R+M | 通过 |
| G5 | 534 | related | `ext-tourism-study-tour` | `v2-tour-guide-02` | R+M | 通过 |
| G5 | 535 | related | `ext-tourism-study-tour` | `v2-tour-guide-03` | R+M | 通过 |
| G5 | 536 | related | `ext-tourism-study-tour` | `voc-tourism-guiding` | R+M | 通过 |
| G5 | 537 | related | `ext-tourism-travel-agency` | `v2-tour-guide-01` | M | 通过 |
| G5 | 538 | related | `ext-tourism-travel-agency` | `v2-tour-guide-02` | R+M | **P2**（附录 C） |
| G5 | 539 | related | `ext-tourism-travel-agency` | `v2-tour-policy-02` | M | 通过 |
| G1 | 540 | related | `tech-binary` | `v2-soft-prog-01` | M | 通过 |
| G3 | 541 | related | `v2-acct-basic-03` | `voc-business-bookkeeping` | M | 通过 |
| G3 | 542 | related | `v2-acct-basic-04` | `v2-acct-basic-06` | R | 通过 |
| G3 | 543 | related | `v2-acct-basic-04` | `v2-ecom-basic-03` | M | 通过 |
| G3 | 544 | related | `v2-acct-basic-04` | `voc-business-bookkeeping` | M | 通过 |
| G3 | 545 | related | `v2-acct-basic-05` | `voc-business-bookkeeping` | M | 通过 |
| G3 | 546 | related | `v2-acct-finance-01` | `v2-acct-finance-02` | R | 通过 |
| G3 | 547 | related | `v2-acct-finance-02` | `v2-hotel-food-05` | M | 通过 |
| G3 | 548 | related | `v2-acct-finance-02` | `v2-log-warehouse-03` | R+M | 通过 |
| G3 | 549 | related | `v2-acct-finance-02` | `voc-business-costing` | M | 通过 |
| G3 | 550 | related | `v2-acct-finance-04` | `v2-log-scm-02` | R+M | **P1**（§5.3） |
| G3 | 551 | related | `v2-acct-finance-05` | `v2-ecom-ops-05` | M | 通过 |
| G3 | 552 | related | `v2-acct-finance-05` | `v2-hotel-front-06` | M | 通过 |
| G3 | 553 | related | `v2-acct-finance-05` | `v2-log-basic-04` | R+M | **P2**（附录 C） |
| G3 | 554 | related | `v2-acct-finance-05` | `voc-business-costing` | R+M | 通过 |
| G3 | 555 | related | `v2-acct-finance-06` | `v2-acct-tax-06` | R | 通过 |
| G3 | 556 | related | `v2-acct-tax-01` | `v2-ecom-basic-03` | M | 通过 |
| G2 | 558 | related | `v2-auto-diag-04` | `v2-auto-diag-05` | R | 通过 |
| G2 | 560 | related | `v2-auto-diag-06` | `v2-elec-circuit-02` | R+M | 通过 |
| G2 | 562 | related | `v2-auto-elec-04` | `v2-mech-sensor-03` | M | 通过 |
| G2 | 563 | related | `v2-auto-elec-06` | `v2-elec-motor-03` | M | 通过 |
| G2 | 564 | related | `v2-auto-structure-04` | `v2-auto-structure-05` | R | **P2**（附录 C） |
| G6 | 566 | related | `v2-career-logic-01` | `v2-career-logic-02` | M | **P1**（§5.3） |
| G6 | 570 | related | `v2-career-quant-06` | `v2-data-viz-06` | M | 通过 |
| G1 | 571 | related | `v2-data-python-01` | `v2-soft-prog-04` | M | 通过 |
| G1 | 573 | related | `v2-data-python-03` | `v2-data-viz-02` | R | **P2**（附录 C） |
| G1 | 575 | related | `v2-data-python-04` | `v2-data-viz-05` | R | 通过 |
| G1 | 576 | related | `v2-data-python-04` | `voc-it-pivot-table` | M | 通过 |
| G1 | 577 | related | `v2-data-python-05` | `v2-data-viz-04` | R | 通过 |
| G1 | 579 | related | `v2-data-sql-01` | `v2-soft-db-01` | M | 通过 |
| G1 | 580 | related | `v2-data-sql-02` | `v2-soft-db-02` | R+M | 通过 |
| G1 | 581 | related | `v2-data-sql-02` | `voc-it-database-query` | M | **P2**（附录 C） |
| G1 | 582 | related | `v2-data-sql-03` | `v2-data-sql-04` | R | 通过 |
| G1 | 584 | related | `v2-data-sql-03` | `v2-soft-db-03` | M | 通过 |
| G1 | 585 | related | `v2-data-sql-04` | `v2-soft-db-04` | R+M | 通过 |
| G1 | 586 | related | `v2-data-sql-05` | `v2-soft-db-05` | R+M | 通过 |
| G1 | 587 | related | `v2-data-sql-06` | `v2-soft-db-06` | M | **P2**（附录 C） |
| G1 | 589 | related | `v2-data-viz-05` | `voc-it-pivot-table` | M | 通过 |
| G6 | 591 | related | `v2-digi-design-05` | `v2-mkt-basic-05` | R+M | 通过 |
| G6 | 592 | related | `v2-digi-design-06` | `v2-ecom-basic-05` | R+M | **P2**（附录 C） |
| G6 | 593 | related | `v2-digi-image-01` | `v2-mech-drawing-06` | M | **P2**（附录 C） |
| G6 | 595 | related | `v2-digi-video-05` | `v2-ecom-marketing-05` | M | 通过 |
| G6 | 596 | related | `v2-digi-video-06` | `v2-ecom-marketing-06` | M | 通过 |
| G3 | 597 | related | `v2-ecom-basic-01` | `v2-mkt-basic-01` | M | 通过 |
| G3 | 598 | related | `v2-ecom-basic-03` | `v2-net-sec-03` | M | 通过 |
| G3 | 599 | related | `v2-ecom-basic-04` | `v2-log-basic-02` | M | 通过 |
| G3 | 600 | related | `v2-ecom-basic-04` | `v2-log-warehouse-05` | M | 通过 |
| G3 | 602 | related | `v2-ecom-marketing-01` | `v2-mkt-consumer-05` | M | 通过 |
| G3 | 603 | related | `v2-ecom-marketing-01` | `voc-business-marketing-mix` | M | **P2**（附录 C） |
| G3 | 604 | related | `v2-ecom-marketing-02` | `v2-ecom-marketing-03` | R | 通过 |
| G3 | 606 | related | `v2-ecom-marketing-05` | `v2-mkt-consumer-05` | M | 通过 |
| G3 | 607 | related | `v2-ecom-ops-03` | `v2-ecom-ops-06` | R | 通过 |
| G3 | 608 | related | `v2-ecom-ops-03` | `v2-mkt-basic-06` | M | 通过 |
| G3 | 609 | related | `v2-ecom-ops-04` | `v2-log-warehouse-04` | R+M | 通过 |
| G3 | 610 | related | `v2-ecom-ops-04` | `v2-mkt-sales-03` | M | 通过 |
| G3 | 611 | related | `v2-ecom-ops-04` | `voc-business-complaint` | M | 通过 |
| G3 | 612 | related | `v2-ecom-ops-05` | `v2-hotel-front-06` | M | 通过 |
| G3 | 613 | related | `v2-ecom-ops-06` | `v2-mkt-sales-06` | M | 通过 |
| G3 | 614 | related | `v2-ecom-ops-06` | `voc-business-marketing-mix` | M | 通过 |
| G4 | 615 | related | `v2-elder-admin-03` | `v2-nurse-basic-01` | R+M | **P2**（附录 C） |
| G4 | 616 | related | `v2-elder-admin-04` | `v2-nurse-basic-04` | M | **P2**（附录 C） |
| G4 | 619 | related | `v2-elder-care-03` | `v2-nurse-basic-03` | M | **P2**（附录 C） |
| G4 | 620 | related | `v2-elder-care-03` | `v2-nurse-basic-05` | R+M | 通过 |
| G4 | 621 | related | `v2-elder-care-03` | `voc-health-fall-prevention` | R+M | 通过 |
| G4 | 622 | related | `v2-elder-care-05` | `v2-nurse-basic-02` | R+M | 通过 |
| G4 | 623 | related | `v2-elder-care-05` | `v2-nurse-basic-04` | M | 通过 |
| G4 | 624 | related | `v2-elder-care-05` | `voc-health-vitals` | M | **P2**（附录 C） |
| G4 | 625 | related | `v2-elder-care-06` | `v2-nurse-basic-01` | M | 通过 |
| G4 | 626 | related | `v2-elder-rehab-02` | `v2-nurse-basic-05` | R+M | 通过 |
| G4 | 627 | related | `v2-elder-rehab-02` | `voc-health-fall-prevention` | M | 通过 |
| G4 | 628 | related | `v2-elder-rehab-03` | `v2-nurse-basic-05` | M | 通过 |
| G2 | 630 | related | `v2-elec-circuit-01` | `voc-electrical-multimeter` | M | 通过 |
| G2 | 633 | related | `v2-elec-motor-01` | `v2-elec-motor-03` | R | **P2**（附录 C） |
| G2 | 635 | related | `v2-elec-motor-04` | `voc-electrical-motor-control` | M | 通过 |
| G2 | 638 | related | `v2-elec-plc-05` | `v2-mech-sensor-05` | R+M | 通过 |
| G2 | 639 | related | `v2-elec-plc-05` | `voc-electrical-sensors` | M | 通过 |
| G2 | 640 | related | `v2-elec-plc-06` | `v2-mech-sensor-06` | M | 通过 |
| G2 | 641 | related | `v2-elec-plc-06` | `v2-net-basic-06` | M | **P2**（附录 C） |
| G5 | 642 | related | `v2-hotel-food-02` | `v2-tour-culture-06` | M | 通过 |
| G5 | 643 | related | `v2-hotel-food-02` | `v2-tour-guide-04` | M | 通过 |
| G5 | 644 | related | `v2-hotel-food-05` | `v2-mkt-basic-06` | M | 通过 |
| G5 | 645 | related | `v2-hotel-front-02` | `voc-tourism-check-in` | M | 通过 |
| G5 | 646 | related | `v2-hotel-front-03` | `v2-tour-guide-04` | M | 通过 |
| G5 | 647 | related | `v2-hotel-front-03` | `voc-tourism-check-in` | R+M | 通过 |
| G5 | 648 | related | `v2-hotel-front-05` | `v2-hotel-front-06` | R | **P2**（附录 C） |
| G5 | 649 | related | `v2-hotel-front-05` | `v2-tour-guide-05` | R+M | 通过 |
| G5 | 650 | related | `v2-hotel-front-05` | `voc-business-complaint` | M | 通过 |
| G5 | 651 | related | `v2-hotel-front-05` | `voc-tourism-lost-guest` | M | **P2**（附录 C） |
| G5 | 652 | related | `v2-hotel-house-02` | `voc-tourism-housekeeping` | M | 通过 |
| G5 | 654 | related | `v2-hotel-house-03` | `voc-tourism-housekeeping` | M | 通过 |
| G5 | 655 | related | `v2-hotel-house-05` | `v2-tour-guide-06` | M | 通过 |
| G5 | 656 | related | `v2-hotel-house-05` | `v2-tour-policy-04` | M | 通过 |
| G5 | 657 | related | `v2-hotel-house-06` | `voc-tourism-housekeeping` | M | 通过 |
| G3 | 658 | related | `v2-log-basic-04` | `v2-log-basic-05` | R | **P2**（附录 C） |
| G3 | 660 | related | `v2-log-basic-04` | `voc-business-costing` | M | 通过 |
| G2 | 661 | related | `v2-mech-base-01` | `v2-mech-base-02` | M | **P2**（附录 C） |
| G2 | 663 | related | `v2-mech-drawing-02` | `voc-mechanical-three-view` | M | 通过 |
| G2 | 664 | related | `v2-mech-drawing-04` | `voc-mechanical-turning` | M | 通过 |
| G2 | 665 | related | `v2-mech-drawing-05` | `voc-mechanical-tolerance` | R+M | 通过 |
| G2 | 666 | related | `v2-mech-sensor-01` | `voc-electrical-sensors` | M | 通过 |
| G2 | 667 | related | `v2-mech-sensor-02` | `v2-mech-sensor-04` | R | 通过 |
| G3 | 671 | related | `v2-mkt-basic-04` | `voc-business-marketing-mix` | M | 通过 |
| G3 | 673 | related | `v2-mkt-basic-06` | `voc-business-marketing-mix` | M | 通过 |
| G3 | 675 | related | `v2-mkt-sales-05` | `v2-tour-policy-03` | M | 通过 |
| G3 | 676 | related | `v2-mkt-sales-06` | `voc-business-complaint` | R+M | 通过 |
| G1 | 677 | related | `v2-net-basic-03` | `voc-it-wireless-network` | M | 通过 |
| G1 | 680 | related | `v2-net-sec-05` | `voc-it-wireless-network` | M | 通过 |
| G4 | 681 | related | `v2-nurse-basic-02` | `voc-health-vitals` | M | 通过 |
| G4 | 682 | related | `v2-nurse-basic-03` | `voc-health-hand-hygiene` | R+M | 通过 |
| G4 | 683 | related | `v2-nurse-basic-05` | `voc-health-fall-prevention` | R+M | **P2**（附录 C） |
| G4 | 685 | related | `v2-nurse-internal-02` | `v2-nurse-internal-03` | R | 通过 |
| G4 | 687 | related | `v2-nurse-internal-02` | `voc-health-vitals` | M | 通过 |
| G4 | 689 | related | `v2-nurse-internal-03` | `v2-nurse-surgical-03` | R | 通过 |
| G4 | 693 | related | `v2-nurse-surgical-06` | `voc-health-cpr` | M | 通过 |
| G1 | 695 | related | `v2-soft-db-02` | `voc-it-database-query` | M | **P2**（附录 C） |
| G1 | 699 | related | `v2-soft-prog-03` | `v2-soft-web-04` | R | 通过 |
| G1 | 700 | related | `v2-soft-prog-03` | `voc-it-program-flow` | R+M | 通过 |
| G1 | 701 | related | `v2-soft-prog-04` | `v2-soft-prog-05` | R | 通过 |
| G1 | 702 | related | `v2-soft-prog-04` | `v2-soft-web-04` | R | 通过 |
| G1 | 704 | related | `v2-soft-web-03` | `v2-soft-web-06` | R | 通过 |
| G5 | 708 | related | `v2-tour-culture-05` | `v2-tour-culture-06` | R | **P2**（附录 C） |
| G5 | 710 | related | `v2-tour-culture-05` | `voc-tourism-guiding` | M | 通过 |
| G5 | 712 | related | `v2-tour-guide-01` | `v2-tour-policy-02` | R | 通过 |
| G5 | 713 | related | `v2-tour-guide-03` | `voc-tourism-guiding` | R+M | **P2**（附录 C） |
| G5 | 714 | related | `v2-tour-guide-05` | `voc-tourism-lost-guest` | M | 通过 |
| G5 | 715 | related | `v2-tour-guide-06` | `voc-tourism-lost-guest` | R+M | 通过 |
| G2 | 717 | contrast | `ext-elec-soldering` | `ext-mech-welding` | M | **P2**（附录 C） |
| G3 | 718 | contrast | `v2-acct-finance-02` | `v2-acct-finance-03` | R+M | 通过 |
| G3 | 719 | contrast | `v2-acct-finance-04` | `v2-acct-finance-05` | M | 通过 |
| G6 | 720 | contrast | `v2-career-logic-04` | `v2-career-logic-05` | M | 通过 |
| G2 | 721 | contrast | `v2-elec-circuit-05` | `v2-elec-circuit-06` | R+M | 通过 |
| G2 | 722 | contrast | `v2-elec-motor-06` | `v2-mech-base-06` | R+M | 通过 |
| G5 | 723 | contrast | `v2-hotel-food-02` | `v2-hotel-food-03` | M | 通过 |
| G2 | 724 | contrast | `v2-mech-base-02` | `v2-mech-base-03` | M | 通过 |
| G2 | 725 | contrast | `v2-mech-base-02` | `v2-mech-base-06` | M | 通过 |
| G6 | 726 | appliesTo | `v2-career-quant-04` | `v2-data-viz-03` | M | 通过 |
| G6 | 727 | appliesTo | `v2-career-quant-05` | `v2-data-viz-01` | M | 通过 |
| G6 | 728 | appliesTo | `v2-career-quant-05` | `v2-ecom-ops-05` | M | 通过 |
| G6 | 729 | appliesTo | `v2-digi-design-03` | `v2-ecom-ops-02` | M | **P2**（附录 C） |
| G6 | 730 | appliesTo | `v2-digi-image-04` | `v2-ecom-ops-02` | M | 通过 |
| G6 | 731 | appliesTo | `v2-digi-video-01` | `v2-ecom-marketing-03` | R+M | 通过 |
| G2 | 732 | appliesTo | `v2-elec-circuit-04` | `v2-auto-elec-01` | R+M | 通过 |
| G2 | 733 | appliesTo | `v2-elec-circuit-05` | `v2-mech-sensor-05` | M | 通过 |
| G2 | 734 | appliesTo | `v2-elec-plc-05` | `v2-elec-motor-06` | R+M | 通过 |
| G2 | 735 | appliesTo | `voc-electrical-multimeter` | `v2-elec-motor-05` | M | 通过 |
| G4 | 736 | appliesTo | `voc-health-cpr` | `ext-tourism-safety` | M | 通过 |
| G4 | 737 | appliesTo | `voc-health-cpr` | `v2-hotel-house-05` | R+M | **P2**（附录 C） |
| G4 | 738 | appliesTo | `voc-health-cpr` | `v2-tour-guide-06` | M | 通过 |
| G4 | 739 | appliesTo | `voc-health-hand-hygiene` | `v2-hotel-food-06` | R+M | 通过 |

抽样索引集合的 SHA-256（以英文逗号连接 447 个升序索引）：`f643654d269dfa5a8dfe9947d614cfae5f3cc264ba28c551e354b534b85f64c3`。

## 附录 C：P2 非阻塞问题 95 条逐条明细

判定为 P2 的 95 条由 6 个独立语义复核组分别给出；均不阻塞本阶段修复后的交付，但建议随下次修订一并处理。状态均为“非阻塞建议（保留）”。

| 编号 | # | 组 | 类型 | 边 | 问题 | 建议 | 状态 |
|---|---:|---|---|---|---|---|---|
| P2-01 | 24 | G3 | prerequisite | v2-acct-tax-04《企业所得税基础》 → v2-acct-tax-06《纳税申报与税务风险》 | prerequisite 目标过宽、强度偏高：企业所得税基础不足以构成整章“纳税申报与税务风险”的先修。 | 降为 medium 并在 note 限定企业所得税申报/汇算部分；或改 related/medium。 | 非阻塞建议（保留） |
| P2-02 | 51 | G6 | prerequisite | v2-career-lang-01《词语与成语辨析》 → v2-career-lang-02《病句与歧义辨析》 | prerequisite 依据偏弱：词语/成语辨析并非病句、歧义辨析的必要基础，更像同课程并列题型。 | 改 related 或删除；若保留 prerequisite 降为 weak 并重写 note。 | 非阻塞建议（保留） |
| P2-03 | 54 | G6 | prerequisite | v2-career-lang-03《片段阅读与主旨概括》 → v2-career-lang-04《细节判断与词句理解》 | prerequisite 依据偏弱：主旨概括与细节判断/词句理解为并列片段阅读题型，非必要先修。 | 改 related；若坚持先修需写明具体共享方法并降为 weak。 | 非阻塞建议（保留） |
| P2-04 | 55 | G6 | prerequisite | v2-career-lang-03《片段阅读与主旨概括》 → v2-career-lang-05《语句排序与语句衔接》 | prerequisite 依据偏弱：语句排序/衔接不以求主旨概括为先修。 | 改 related，与主旨概括作为片段阅读并列题型一起复习。 | 非阻塞建议（保留） |
| P2-05 | 57 | G6 | prerequisite | v2-career-lang-04《细节判断与词句理解》 → v2-career-lang-06《应用文与职场表达》 | prerequisite 过宽：细节判断/词句理解到应用文写作只是一般读写迁移，无必要先修。 | 改 related 或删除。 | 非阻塞建议（保留） |
| P2-06 | 59 | G6 | prerequisite | v2-career-logic-03《类比推理》 → v2-career-logic-04《逻辑判断：必然性推理》 | prerequisite 依据牵强：类比推理与必然性推理是两类不同题型，无必要先修。 | 改 related 或删除。 | 非阻塞建议（保留） |
| P2-07 | 71 | G1 | prerequisite | v2-data-python-04《Pandas分组聚合与透视》 → v2-data-python-05《数据可视化与图表表达》 | prerequisite 偏工作流/章节顺序：分组聚合不是 matplotlib 基础可视化的必要先修 | 降为 related，或把 from 改为 Python/Pandas 基础；若本课程约定以聚合结果为默认输入，应在 note 明示该课程前提。 | 非阻塞建议（保留） |
| P2-08 | 74 | G1 | prerequisite | v2-data-sql-01《数据库与数据仓库基础》 → v2-data-sql-05《数据增删改与事务》 | note 将 to 章自有的“原子性、一致性”归入 from 节点范围 | 保留先修关系；note 聚焦表结构、主键/外键约束与参照完整性，删去或注明原子性/一致性由 to 章引入。 | 非阻塞建议（保留） |
| P2-09 | 79 | G1 | prerequisite | v2-data-sql-04《多表连接与子查询》 → v2-data-sql-06《索引、分区与查询优化基础》 | prerequisite 偏宽：索引/分区优化目标不依赖多表连接与子查询 | 改 related，或由 data-sql-01/02 承担先修；如保留，note 应把连接/子查询限定为优化器的进阶分析对象，而非学习本章的必要前提。 | 非阻塞建议（保留） |
| P2-10 | 85 | G1 | prerequisite | v2-data-viz-03《描述性统计与对比分析》 → v2-data-viz-05《仪表盘与报表设计》 | prerequisite 必要性偏弱：描述性统计只是仪表盘的部分数据来源，非学习仪表盘设计的前提 | 降为 related，或由 viz-04 承担先修；note 不要把统计结果是数据来源等同于学习前提。 | 非阻塞建议（保留） |
| P2-11 | 90 | G6 | prerequisite | v2-digi-design-02《色彩基础与配色》 → v2-digi-design-03《版式设计与视觉层级》 | strength 偏高：色彩基础是版式层级手段之一，非强先修。 | strength 降为 medium，或改 related。 | 非阻塞建议（保留） |
| P2-12 | 97 | G6 | prerequisite | v2-digi-design-04《字体与图形创意》 → v2-digi-design-06《设计规范与版权》 | prerequisite 依据偏弱：设计规范与版权可独立学习，仅与 from 的字体授权局部重叠。 | 改 related；若保留先修，明确字体授权为前置点并降为 weak。 | 非阻塞建议（保留） |
| P2-13 | 98 | G6 | prerequisite | v2-digi-design-05《品牌视觉与VI基础》 → v2-digi-design-06《设计规范与版权》 | prerequisite 依据与方向错位：note 论证 VI 应用须遵守版权/设计规范，未证明 VI 基础是学习设计规范与版权的先修。 | 改 related（或反向考虑为“设计规范与版权”支撑 VI 应用），并重写 note。 | 非阻塞建议（保留） |
| P2-14 | 105 | G6 | prerequisite | v2-digi-image-03《修图与合成基础》 → v2-digi-image-05《图标与界面元素制作》 | prerequisite 依据偏弱/过宽：修图与合成并非图标与界面元素制作的必要前置。 | 改 related，或改连“位图、矢量图与色彩模式/设计规范”等更直接基础节点。 | 非阻塞建议（保留） |
| P2-15 | 113 | G6 | prerequisite | v2-digi-video-03《剪辑流程与节奏》 → v2-digi-video-05《新媒体内容运营》 | prerequisite 依据偏弱：内容是运营素材不等于剪辑是内容运营的知识先修。 | 改 related，或降为 medium/weak；若保留先修需写出运营对其的具体依赖。 | 非阻塞建议（保留） |
| P2-16 | 123 | G3 | prerequisite | v2-ecom-basic-03《电子支付与结算》 → v2-ecom-basic-06《电子商务安全与数据合规》 | prerequisite 类型偏弱：note 以“重要组成部分”论证，实为部分—整体/相关，而非先学障碍。 | 改 related/medium；若保留 prerequisite，补充支付密码、验证码、证书/交易数据是识别钓鱼与支付欺诈的前置知识并降为 medium。 | 非阻塞建议（保留） |
| P2-17 | 143 | G4 | prerequisite | v2-elder-admin-02《机构运营与质量管理》 → v2-elder-admin-04《安全管理与风险防控》 | prerequisite 必要性偏弱，note 依据与第2章内容错位。 | 改 related，或改写 note 为“质量管理与制度建设为安全管理提供框架”，不再把应急预案/演练归于第2章；若保留先修需给出具体依赖机制。 | 非阻塞建议（保留） |
| P2-18 | 147 | G4 | prerequisite | v2-elder-admin-03《老年人能力评估与照护计划》 → v2-elder-admin-06《智慧养老与信息化管理》 | 以数据来源关系代替必要先修，prerequisite 类型偏弱。 | 改 related（保留“评估/照护计划是照护计划模块与服务记录的数据来源”机制）或删除该先修。 | 非阻塞建议（保留） |
| P2-19 | 156 | G4 | prerequisite | v2-elder-care-05《常见慢病照护》 → v2-elder-care-06《安宁疗护与心理支持》 | prerequisite 以病程连续衔接代替硬性先修，必要性偏弱。 | 改 related（病程连续、症状观察衔接）；若保留先修，note 需说明终末期症状管理为何必须以慢病照护为基础。 | 非阻塞建议（保留） |
| P2-20 | 174 | G2 | prerequisite | v2-elec-motor-02《电动机启动、制动与调速基础》 → v2-elec-motor-04《电动机正反转与顺序控制》 | prerequisite 边界略宽：note 把制动列为必要前提，且 strong 偏满 | note 聚焦启动控制与互锁；strength 可降为 medium，或保留 strong 但说明依赖主要在启动部分。 | 非阻塞建议（保留） |
| P2-21 | 179 | G2 | prerequisite | v2-elec-motor-05《电气控制线路故障排查》 → v2-elec-motor-06《变频器与伺服控制基础》 | prerequisite 偏弱：主要属同课程章节顺序与后续应用，非学习变频/伺服基础的必要前提 | 改 related/medium 或删除；若保留，note 应只写具体共用的安全规程或检测仪表并降低强度。 | 非阻塞建议（保留） |
| P2-22 | 188 | G5 | prerequisite | v2-hotel-food-01《餐饮部组织与岗位职责》 → v2-hotel-food-03《西餐服务与酒水》 | 先修必要性不足：餐饮部组织与岗位职责并非学习西餐服务与酒水的必要基础，note 用部分—整体关系替代先修机制。 | 改为 related 或删除；若保留 prerequisite，需说明岗位服务标准/仪容卫生等具体前置要求对西餐服务的约束，并复核强度。 | 非阻塞建议（保留） |
| P2-23 | 192 | G5 | prerequisite | v2-hotel-food-02《中餐服务与摆台》 → v2-hotel-food-06《餐饮安全、卫生与投诉处理》 | 先修必要性偏弱且目标过宽：卫生安全知识与中餐服务流程并非先后依赖，note 把「先掌握中餐服务流程」作为整章前提。 | 改为 related；若强调投诉场景，仅保留「中餐服务流程→餐饮投诉处理」的具体关联，并把 note 落到服务环节与投诉类型。 | 非阻塞建议（保留） |
| P2-24 | 193 | G5 | prerequisite | v2-hotel-food-03《西餐服务与酒水》 → v2-hotel-food-04《宴会与会议服务》 | 以相关性替代先修：note 只说明西餐/酒水与宴会安排「常结合」，不能推出先学西餐服务才能学宴会与会议服务。 | 改为 related；若保留先修，需指出宴会西餐/酒水服务环节对西餐服务技能的具体依赖并改 note。 | 非阻塞建议（保留） |
| P2-25 | 194 | G5 | prerequisite | v2-hotel-food-04《宴会与会议服务》 → v2-hotel-food-05《餐饮营销与成本控制》 | 先修必要性弱且 note 与 from 章节范围不符：宴会与会议服务并非营销与成本控制的必要基础。 | 删除或改 related；若保留，note 应落到「宴会菜单优化/成本率定价」这一具体交集并说明依赖。 | 非阻塞建议（保留） |
| P2-26 | 195 | G5 | prerequisite | v2-hotel-food-04《宴会与会议服务》 → v2-hotel-food-06《餐饮安全、卫生与投诉处理》 | 类型/方向边界问题：note 表达的是餐饮安全卫生知识在宴会场景的应用，而非宴会服务是先修。 | 改为 related；若要表达应用语义，反向改为 appliesTo（餐饮安全、卫生与投诉处理→宴会与会议服务）并在 note 写明应用场景。 | 非阻塞建议（保留） |
| P2-27 | 201 | G5 | prerequisite | v2-hotel-front-03《入住登记与退房结账》 → v2-hotel-front-05《前厅投诉与突发事件》 | 先修必要性弱：note 只说明投诉与突发事件「常发生在」入住退房环节，属于发生场景而非学习前提。 | 改 related；或收窄为「退房结账/账单异议→宾客投诉处理」的具体关联并改写 note。 | 非阻塞建议（保留） |
| P2-28 | 202 | G5 | prerequisite | v2-hotel-front-03《入住登记与退房结账》 → v2-hotel-front-06《前厅收益管理与数字化系统》 | 先修偏弱：入住登记与退房结账只是收益分析的数据来源，RevPAR/ADR 计算并不要求先掌握入住退房流程。 | 改 related（业务数据来源/衔接），或降为 weak 并把 note 限定为「房价与消费数据口径」。 | 非阻塞建议（保留） |
| P2-29 | 204 | G5 | prerequisite | v2-hotel-house-01《客房部组织与岗位职责》 → v2-hotel-house-02《客房清扫流程与标准》 | 章节顺序型先修且强度失当：客房部组织与岗位职责并非学习清扫流程的必要条件，strong 明显偏高。 | 改 related 或降为 weak/medium；note 可聚焦交接班、遗留物品、工作标准对清扫流程的约束。 | 非阻塞建议（保留） |
| P2-30 | 221 | G3 | prerequisite | v2-log-scm-01《供应链概念与结构》 → v2-log-scm-05《运输与配送管理》 | prerequisite 偏弱：运输方式选择与配送管理可独立学习，供应链结构只是背景。 | 改 related/medium；或补充供应链结构对运输/配送决策的具体作用并降为 medium。 | 非阻塞建议（保留） |
| P2-31 | 240 | G2 | prerequisite | v2-mech-base-04《轴、键与轴承》 → v2-mech-base-05《螺纹连接与联轴器》 | prerequisite 偏弱、以相邻章节顺序为主；note 对轴与轴上零件连接方式的表述不严谨 | 改 related/medium 或删除；若保留，note 限定为联轴器连接两轴、需轴系与对中知识，并修正措辞、降低强度。 | 非阻塞建议（保留） |
| P2-32 | 253 | G2 | prerequisite | v2-mech-sensor-02《位置、位移与接近检测》 → v2-mech-sensor-06《自动化检测系统与抗干扰》 | prerequisite 偏弱：以组成/常用前端论证相关性，非学习自动化检测系统的必要条件 | 改 related/medium；若保留 prerequisite，note 应改为信号接入/检测方式选型等具体依赖并说明强度。 | 非阻塞建议（保留） |
| P2-33 | 255 | G2 | prerequisite | v2-mech-sensor-04《光电检测与视觉检测》 → v2-mech-sensor-06《自动化检测系统与抗干扰》 | prerequisite 偏弱：光电/视觉检测与自动化检测系统是组成与应用相关，非必要前提 | 改 related/medium；若保留先修，限定为检测方式选型或信号来源的具体依赖。 | 非阻塞建议（保留） |
| P2-34 | 259 | G3 | prerequisite | v2-mkt-basic-02《市场营销环境分析》 → v2-mkt-basic-04《市场细分、目标市场与定位》 | prerequisite 偏弱：环境分析影响 STP 决策，但 STP 概念本身可独立学习。 | 改 related/medium；若保留 prerequisite，把 note 落到竞争格局/增长机会等环境结论对目标市场选择的支撑并降为 medium。 | 非阻塞建议（保留） |
| P2-35 | 269 | G3 | prerequisite | v2-mkt-consumer-03《学习、态度与个性》 → v2-mkt-consumer-05《情境与数字消费者行为》 | prerequisite 偏弱：学习/态度/个性是消费者行为一般基础，但目标章未直接依赖。 | 改 related/medium；或把 note 具体到经典条件反射、态度三成分等机制并保留 medium。 | 非阻塞建议（保留） |
| P2-36 | 275 | G3 | prerequisite | v2-mkt-sales-03《产品呈现与异议处理》 → v2-mkt-sales-04《商务谈判准备与策略》 | prerequisite 偏弱：产品呈现与异议处理不是商务谈判准备与策略的必要基础。 | 改 related/medium（销售沟通技能相邻）或删除；若保留先修，应改为具体机制并降为 medium。 | 非阻塞建议（保留） |
| P2-37 | 289 | G1 | prerequisite | v2-net-route-01《交换机基础与VLAN》 → v2-net-route-05《访问控制列表ACL》 | prerequisite 过宽：from 的核心 VLAN/交换内容不是 ACL 规则匹配的必要基础 | 改 related 或删除；如保留 VLAN 部署语境，note 应说明 VLAN 网关只是 ACL 的一种部署位置，必要基础在传输层端口与网络层地址。 | 非阻塞建议（保留） |
| P2-38 | 291 | G1 | prerequisite | v2-net-route-04《动态路由基础（RIP/OSPF）》 → v2-net-route-06《NAT与网络互联配置》 | prerequisite 偏章节顺序：NAT 不依赖 RIP/OSPF 动态路由 | 改 related；或把前置换为静态/默认路由与 IP 地址基础；note 不应把动态路由列为必要前提。 | 非阻塞建议（保留） |
| P2-39 | 299 | G1 | prerequisite | v2-net-sec-04《Web常见攻击与防护》 → v2-net-sec-06《安全运维、日志与应急响应》 | prerequisite 过宽：Web 攻击仅一类事件来源，非应急响应/日志管理的必要基础 | 改 related，或改由 sec-01 安全基础作先修；note 不应将一类事件夸大为整个安全运维的先修。 | 非阻塞建议（保留） |
| P2-40 | 309 | G4 | prerequisite | v2-nurse-basic-03《无菌技术、消毒隔离与感染控制》 → v2-nurse-basic-05《卧位、搬运与压力性损伤预防》 | prerequisite 目标过宽，note 依据只覆盖压力性损伤部分。 | 改 related，或将 note/目标限定在“压力性损伤（皮肤/伤口）护理”，并按实际依赖考虑降为 weak。 | 非阻塞建议（保留） |
| P2-41 | 318 | G4 | prerequisite | v2-nurse-surgical-01《围手术期护理》 → v2-nurse-surgical-02《外科感染与损伤护理》 | 同课程章节顺序凑成先修，必要性弱、note 无具体机制。 | 改 related 或删除；若保留先修，note 应点明术后感染观察、无菌换药等具体交集。 | 非阻塞建议（保留） |
| P2-42 | 323 | G4 | prerequisite | v2-nurse-surgical-02《外科感染与损伤护理》 → v2-nurse-surgical-03《普外科疾病护理》 | 先修依据部分不贴切（“清创”不属普外科疾病护理内容），必要性偏弱。 | 改 related，或删去“清创”、把 note 收窄为“抗感染与切口/引流观察”。 | 非阻塞建议（保留） |
| P2-43 | 327 | G4 | prerequisite | v2-nurse-surgical-05《泌尿外科护理》 → v2-nurse-surgical-06《急危重症与急救护理》 | prerequisite 类型与 note 语义不符（实为 related），属章节顺序搭桥。 | 改 related 或删除；note 本身已符合 related 口径。 | 非阻塞建议（保留） |
| P2-44 | 343 | G5 | prerequisite | v2-tour-culture-01《旅游文化基础》 → v2-tour-culture-02《中国历史文化》 | 章节顺序型先修且强度失当：世界遗产分类等基础概念不是学习中国历史朝代/科举内容的前提，strong 明显偏高。 | 改为 related（medium/weak）或删除先修；如保留，需给出具体前置知识依赖。 | 非阻塞建议（保留） |
| P2-45 | 346 | G5 | prerequisite | v2-tour-culture-02《中国历史文化》 → v2-tour-culture-05《中国建筑与园林》 | 先修泛化且 note 超出 from 范围：to 章具体考点不依赖中国历史文化的朝代/科举内容。 | 改 related；若保留先修，需具体指出依赖（如朝代与建筑/园林风格对应）并降为 weak/medium。 | 非阻塞建议（保留） |
| P2-46 | 355 | G5 | prerequisite | v2-tour-guide-05《游客个别要求与投诉处理》 → v2-tour-guide-06《旅游事故与应急处置》 | 先修必要性不成立：投诉/个别要求处理不当可能升级为事故，属于风险关联，不能推出先学投诉处理才能学应急处置。 | 改为 related（同为导游服务问题处置，存在升级关联）；若保留先修，需补充应急处置对投诉处理知识的实际依赖。 | 非阻塞建议（保留） |
| P2-47 | 380 | G6 | related | ext-biz-hr《人力资源管理基础》 ↔ v2-career-logic-06《职业素养、企业文化与常识判断》 | note 依据与目标内容不符：企业文化/职业道德并非 ext-biz-hr 列明范围，目标节点偏服务场景。 | 收窄 note 到培训开发/员工关系中的职业素养与制度文化等真实交集，或降为 weak/删除。 | 非阻塞建议（保留） |
| P2-48 | 417 | G6 | related | ext-career-office-software《办公软件综合应用》 ↔ v2-data-python-04《Pandas分组聚合与透视》 | note 对 from 内容有误并夸大交集：from 范围未列数据透视。 | note 改为“SUMIF/排序筛选汇总与 groupby 的汇总思维相通”，或把透视对比留给 418/数据透视表节点；边可保留。 | 非阻塞建议（保留） |
| P2-49 | 421 | G6 | related | ext-career-office-writing《常用办公文书写作》 ↔ v2-mkt-sales-05《报价、让步与合同》 | related 偏弱且 note 依据超出 from 范围：目标章重谈判/合同而非文书写作。 | note 收窄到“商务函件/合同文本的书面表达”并降为 weak，或删除该边；保留需说明具体共用文种。 | 非阻塞建议（保留） |
| P2-50 | 422 | G6 | related | ext-career-office-writing《常用办公文书写作》 ↔ v2-tour-policy-03《旅游合同与违约责任》 | related 偏弱且 note 依据超出 from 范围：目标章考合同法律规则而非文书写作。 | 删除或改连更相关节点（如旅行社业务基础/旅游投诉）；若保留，note 只讲“书面合同/通知的规范表达”并降为 weak。 | 非阻塞建议（保留） |
| P2-51 | 429 | G6 | related | ext-digital-color-layout《色彩与版式设计基础》 ↔ v2-digi-image-01《位图、矢量图与色彩模式》 | note 交集错配：from 范围不含 RGB/CMYK/HSB 色彩模式与位图/矢量图。 | note 改为“色彩三要素/明度对比与色彩模式、屏幕/印刷呈色的衔接”，或改连“色彩基础与配色↔位图、矢量图与色彩模式”；保留则降为 weak。 | 非阻塞建议（保留） |
| P2-52 | 438 | G6 | related | ext-digital-new-media《新媒体内容运营基础》 ↔ v2-digi-video-05《新媒体内容运营》 | note 以课程结构代替语义依据（同课程/教材顺序式表述），未说明共同内容机制。 | note 改为具体共同内容并确认跨层同题重复的保留理由；否则合并或删除该边。 | 非阻塞建议（保留） |
| P2-53 | 441 | G6 | related | ext-digital-short-video《短视频拍摄与剪辑基础》 ↔ v2-digi-video-01《短视频创意与脚本》 | note 复述标题+空泛“相互衔接”，未给具体机制。 | note 改为“拍摄剪辑基础与短视频策划、分镜头脚本、开场/卖点设计相互支撑”；边可保留。 | 非阻塞建议（保留） |
| P2-54 | 445 | G2 | related | ext-elec-components《常用电子元器件》 ↔ ext-elec-drawings《电气图识读基础》 | related 偏弱、同课程同占位章凑近；note 的元器件符号/参数/极性与目标范围错位 | 删除；或改挂到常用低压电器与电气识图等含器件符号的节点并重写 note。 | 非阻塞建议（保留） |
| P2-55 | 448 | G2 | related | ext-elec-components《常用电子元器件》 ↔ voc-electrical-sensors《传感器应用》 | related 偏弱，疑由 v1Links（ext-elec-components 到 voc-electrical-sensors）转写；note 机制在两端范围中均无支撑 | 删除；如确要保留，改为连接传感器基础或信号调理/接口电路，并给出具体机制。 | 非阻塞建议（保留） |
| P2-56 | 460 | G2 | related | ext-elec-soldering《电子焊接与装配基础》 ↔ v2-elec-circuit-04《二极管与三极管基础》 | related 泛化偏弱：焊接装配是通用技能，与二极管/三极管特定知识耦合不强 | 删除；或改为与电子焊接关联更直接的节点（如电子装配/实训项目），并在 note 给出具体交集。 | 非阻塞建议（保留） |
| P2-57 | 470 | G4 | related | ext-health-eldercare《老年生活照护基础》 ↔ voc-health-fall-prevention《老年人防跌倒》 | 跨层 related 依据不足，note 所称“防跌倒措施”不在 ext 节点内容中，疑由 v1Links 映射转边。 | 删除该边，或改写 note 仅说明间接联系（活动/体位照护与防跌倒风险相关）；优先改接确实含防跌倒内容的 ext-health-rehabilitation。 | 非阻塞建议（保留） |
| P2-58 | 474 | G4 | related | ext-health-medication《安全给药与用药观察》 ↔ v2-nurse-internal-04《内分泌与代谢疾病护理》 | 与 #313 使用完全相同 note，属复制错配：边成立但 note 未针对本边 from 节点，应单独改写。 | 保留两条关系（#313 先修、#474 相关均成立），单独改写 #474 note，如“糖尿病护理中的降糖药核对、低血糖（用药不良反应）观察与用药健康教育，是安全给药与用药观察的具体应用”，避免与 #313 重复。 | 非阻塞建议（保留） |
| P2-59 | 486 | G1 | related | ext-it-network-ip《计算机网络与IP地址》 ↔ ext-it-operating-system《操作系统与文件管理》 | related note 所述“操作系统中的 IP/DNS/网关网络配置”不在 from 节点考查范围，关联偏泛 | 删除或改挂到覆盖网络配置/ipconfig 的节点；若保留，note 应写两端真实交集（Windows 网络配置/排障与 IP 基础），并先核对 OS 节点范围。 | 非阻塞建议（保留） |
| P2-60 | 490 | G1 | related | ext-it-network-ip《计算机网络与IP地址》 ↔ voc-it-wireless-network《无线网络配置》 | related note 与 to（v1 无线网络配置）内容不符，且“IP 基础直接支撑无线调试”更像 prerequisite/appliesTo | 删除或改挂到覆盖路由器 IP/DHCP 配置的节点；若保留 related，note 改为“无线接入依赖 DHCP/IP 连通性”这一两端实际内容，并按需要调整 type。 | 非阻塞建议（保留） |
| P2-61 | 491 | G1 | related | ext-it-operating-system《操作系统与文件管理》 ↔ v2-soft-prog-01《变量、数据类型与输入输出》 | related note 指向“Python 环境与文件读写”，与 to 节点（变量、数据类型与输入输出）不匹配 | 把 to 换到覆盖 Python 环境/文件读写的节点，或把 note 改为“程序运行环境与标准输入输出依赖操作系统”；现 note 不能支撑到 v2-soft-prog-01 的边。 | 非阻塞建议（保留） |
| P2-62 | 493 | G1 | related | ext-it-software-testing《软件测试基础》 ↔ v2-soft-web-06《浏览器调试与前端工程基础》 | related note 把只属于测试端的用例验证、回归检查、结果记录写成两端共同机制 | note 收窄为“缺陷定位与修复验证”等真实共同点，不要泛化为完整测试流程。 | 非阻塞建议（保留） |
| P2-63 | 495 | G1 | related | ext-it-sql-dml《SQL数据操作与事务基础》 ↔ v2-data-sql-05《数据增删改与事务》 | related note 的课程语境与端点不符，疑为复用 [586] 的理由 | 改为具体机制：“ext 的 INSERT/UPDATE/DELETE、WHERE 限定与 COMMIT/ROLLBACK 是 data-sql-05 事务原子性与维护操作的基础”，去掉“业务数据库课程”表述。 | 非阻塞建议（保留） |
| P2-64 | 497 | G1 | related | ext-it-sql-dml《SQL数据操作与事务基础》 ↔ voc-it-database-query《数据库查询》 | related note 对 DML 的“结果集处理”表述失准 | 改为共享机制：“两者同用表结构与 WHERE 定位数据；ext 的改前 SELECT 确认直接复用查询能力”，删去对 DML 的“结果集处理”。 | 非阻塞建议（保留） |
| P2-65 | 511 | G2 | related | ext-mech-welding《焊接工艺与安全基础》 ↔ v2-mech-drawing-06《装配图与CAD绘图基础》 | related 偏弱、note 依据超出两端范围：焊接符号与焊缝标注不在目标，也不在源范围 | 删除该边；若要连接焊接与制图，应选含焊接图样的节点并核实内容后再写。 | 非阻塞建议（保留） |
| P2-66 | 513 | G5 | related | ext-tourism-culture《旅游文化与目的地服务》 ↔ ext-tourism-study-tour《研学旅行服务基础》 | 强度偏高：研学旅行对文化资源的依托是部分内容关系，标 strong 与关系紧密度不匹配，也与同组 528（安全→研学）的 medium 不一致。 | 降为 medium（或 weak）；关系与 note 可保留。 | 非阻塞建议（保留） |
| P2-67 | 521 | G5 | related | ext-tourism-food-service《餐饮服务基础》 ↔ v2-hotel-food-06《餐饮安全、卫生与投诉处理》 | note 空泛且交集表述失准：仅以「相关」带过，并把不在 ext 餐饮服务基础范围内的「投诉处理」写入交集。 | 改写 note，聚焦「生熟分开、餐具消毒、留样、健康证、忌口过敏确认」等 ext 明确覆盖点；删除或修正「投诉处理」表述。 | 非阻塞建议（保留） |
| P2-68 | 524 | G5 | related | ext-tourism-homestay《民宿运营基础》 ↔ v2-hotel-front-01《前厅部组织与岗位职责》 | 关联偏弱且 note 前提化失准：民宿多为主人/小团队运营，并不以前厅部组织与岗位职责为基础。 | 删除或改指向具体前厅业务章（如入住登记/房态管理）；note 改为「前台接待与岗位职责相通」等准确表述。 | 非阻塞建议（保留） |
| P2-69 | 527 | G5 | related | ext-tourism-homestay《民宿运营基础》 ↔ voc-tourism-housekeeping《客房清洁整理》 | note 复述标题、未给机制，且该对与 ext 的 v1Links 映射一致，语义确认理由不充分。 | 保留 related，但改写 note 列出上述具体交集；可考虑 weak/medium。 | 非阻塞建议（保留） |
| P2-70 | 538 | G5 | related | ext-tourism-travel-agency《旅行社业务基础》 ↔ v2-tour-guide-02《团队接待流程》 | note 以「直接衔接」复述标题，未说明旅行社业务与团队接待流程的具体衔接机制。 | 改写 note 说明上述具体衔接点；关系可保留。 | 非阻塞建议（保留） |
| P2-71 | 553 | G3 | related | v2-acct-finance-05《所有者权益与收入费用利润》 ↔ v2-log-basic-04《物流成本与绩效》 | related 的 note 用“才能…”表述成硬依赖，易读成先修/方法应用；先修必要性不足。 | 保留 related/medium；note 改为“物流成本率与绩效指标可与收入费用利润核算口径衔接，用于分析物流成本对营业利润的影响”；若强调方法应用可改 appliesTo（acct-finance-05→log-basic-04），不建议改 prerequisite。 | 非阻塞建议（保留） |
| P2-72 | 564 | G2 | related | v2-auto-structure-04《燃油供给与进排气系统》 ↔ v2-auto-structure-05《传动系与行驶系》 | related 偏弱：同课程相邻章节的泛化关联，note 机制未落到两端节点内容 | 删除；或改挂到发动机结构与工作原理到传动系与行驶系并写清动力传递机制。 | 非阻塞建议（保留） |
| P2-73 | 573 | G1 | related | v2-data-python-03《Pandas数据读取与清洗》 ↔ v2-data-viz-02《数据清洗与异常值处理》 | related note 夸大重叠：“异常值处理”不在 Pandas 节点 | note 改为“缺失值、重复值与类型清洗对应”，删去异常值；如要保留异常值，需要 Pandas 端有对应内容依据。 | 非阻塞建议（保留） |
| P2-74 | 581 | G1 | related | v2-data-sql-02《SQL查询与条件过滤》 ↔ voc-it-database-query《数据库查询》 | related note 空泛/循环，未说明共享机制 | 具体化为“v1 的 SELECT/WHERE/ORDER BY 等与本章条件过滤语法一致，可互为练习与复习”；related/strong 可保留。 | 非阻塞建议（保留） |
| P2-75 | 587 | G1 | related | v2-data-sql-06《索引、分区与查询优化基础》 ↔ v2-soft-db-06《索引、视图与数据库设计基础》 | related/strong 强度偏高且 note 仅“主题对应” | 降为 medium，note 具体写索引的检索收益与写入/存储代价是两端共同核心、分区与视图为各自扩展；同时说明强度依据。 | 非阻塞建议（保留） |
| P2-76 | 592 | G6 | related | v2-digi-design-06《设计规范与版权》 ↔ v2-ecom-basic-05《电子商务法律法规与消费者权益》 | note 过度延伸目标章内容，related 交集偏细。 | note 收窄为“虚假宣传/广告合规与素材真实、版权合规”，或改连电子商务安全与数据合规/内容营销类节点；保留则降为 weak。 | 非阻塞建议（保留） |
| P2-77 | 593 | G6 | related | v2-digi-image-01《位图、矢量图与色彩模式》 ↔ v2-mech-drawing-06《装配图与CAD绘图基础》 | 跨方向 related 偏弱：仅“CAD 属矢量绘制”的泛概念交集，色彩模式部分基本无关。 | 收窄 note 到“矢量图/图层与 CAD 制图”并降为 weak，或改连更相关的图形/制图节点；仅凭“矢量”类比则删除。 | 非阻塞建议（保留） |
| P2-78 | 603 | G3 | related | v2-ecom-marketing-01《网络营销基础与用户画像》 ↔ voc-business-marketing-mix《营销组合策略》 | note 机制/顺序不准确：用户画像是目标市场分析与 4P 配置的依据，并非以营销组合为基础。 | 保留 related/medium；note 改为“网络营销与用户画像为目标市场选择与营销组合（4P）配置提供依据，营销组合在电商渠道落地，二者相互衔接”。 | 非阻塞建议（保留） |
| P2-79 | 615 | G4 | related | v2-elder-admin-03《老年人能力评估与照护计划》 ↔ v2-nurse-basic-01《护理程序与护患沟通》 | note 对护理程序步骤表述不完整，遗漏“护理诊断”。 | 将 note 改为“评估—诊断—计划—实施—评价五步”，或直接写“护理程序五步”；边本身成立。 | 非阻塞建议（保留） |
| P2-80 | 616 | G4 | related | v2-elder-admin-04《安全管理与风险防控》 ↔ v2-nurse-basic-04《给药技术基础》 | 跨方向 related 关联偏弱，以泛化的用药安全管理原则搭桥，节点内容不支撑。 | 改接到含用药安全的节点（如 v2-elder-care-05 常见慢病照护，已有 #472/#623 路径）或删除；若保留，note 需说明安全管理中用药风险条目与给药查对/观察的具体交集。 | 非阻塞建议（保留） |
| P2-81 | 619 | G4 | related | v2-elder-care-03《压疮、跌倒与误吸预防》 ↔ v2-nurse-basic-03《无菌技术、消毒隔离与感染控制》 | related 以偏概全：感染控制仅与压疮皮肤护理部分相关，跌倒、误吸预防与无菌消毒无关。 | 保留边但将 note 收窄为“压疮/皮肤护理中的感染控制与无菌原则”，或降为 weak；不要声称覆盖跌倒、误吸预防。 | 非阻塞建议（保留） |
| P2-82 | 624 | G4 | related | v2-elder-care-05《常见慢病照护》 ↔ voc-health-vitals《生命体征测量》 | note 把血糖并入与生命体征测量相关的监测，表述不严谨。 | 删去“血糖”，改为“血压、脉搏/心率、呼吸、体温等监测”，或另注血糖为实验室监测；边本身成立。 | 非阻塞建议（保留） |
| P2-83 | 633 | G2 | related | v2-elec-motor-01《三相异步电动机结构与原理》 ↔ v2-elec-motor-03《常用低压电器与电气识图》 | related 偏弱：同课程非相邻章节泛化，note 所称电机符号、接线方式与控制要求不在目标范围 | 删除；若确需连接，改为与电机原理有直接关系的章节，或在 note 中给出目标实际内容支撑。 | 非阻塞建议（保留） |
| P2-84 | 641 | G2 | related | v2-elec-plc-06《PLC通信、组态与系统调试》 ↔ v2-net-basic-06《应用层协议与常见网络服务》 | 跨方向 related 偏弱、泛化；note 的工业以太网/Modbus/TCP 依据不在源节点内容中 | 删除；如保留，改为网络基础中应用层协议/TCP-IP 分层等明确共有概念，并在 note 中只写已核实内容。 | 非阻塞建议（保留） |
| P2-85 | 648 | G5 | related | v2-hotel-front-05《前厅投诉与突发事件》 ↔ v2-hotel-front-06《前厅收益管理与数字化系统》 | 关联偏弱、接近同课程相邻章凑数：投诉/应急与收益管理分属服务质量与收益指标两条线，note 仅以经营泛化联系。 | 删除或降为 weak；若保留，note 需落到具体交集（如投诉/补偿成本、差评对入住率与 RevPAR 的影响、定价与客诉平衡）。 | 非阻塞建议（保留） |
| P2-86 | 651 | G5 | related | v2-hotel-front-05《前厅投诉与突发事件》 ↔ voc-tourism-lost-guest《游客走失处理》 | 跨方向关联偏弱：以「住店宾客失联」类比团队游客走失，两个节点各自范围未直接覆盖该场景，medium 偏高。 | 降为 weak 或删除；若保留，note 应限定为「走失/失联应急的上报、部门协作与协助查找原则相通」，不写成同一场景。 | 非阻塞建议（保留） |
| P2-87 | 658 | G3 | related | v2-log-basic-04《物流成本与绩效》 ↔ v2-log-basic-05《物流标准化与绿色物流》 | note 空泛、机制不足：仅称“都关注物流系统优化与可持续发展”，未说明成本绩效与标准化/绿色物流的具体联系，medium 略高。 | 补充具体机制（如托盘/集装单元标准化降低装卸与货损成本、共同配送/逆向物流影响成本与绩效指标）；否则降为 weak 或删除。 | 非阻塞建议（保留） |
| P2-88 | 661 | G2 | related | v2-mech-base-01《平面连杆机构与凸轮机构》 ↔ v2-mech-base-02《带传动与链传动》 | related 偏弱、同课程相邻章节泛化；note 仅给范畴共性，且该边为度-1 节点关联边 | 删除；或按真实对比/组合应用重写并考虑改 contrast（须确为易混或值得对比）。 | 非阻塞建议（保留） |
| P2-89 | 683 | G4 | related | v2-nurse-basic-05《卧位、搬运与压力性损伤预防》 ↔ voc-health-fall-prevention《老年人防跌倒》 | 跨方向 related 依据偏泛，from 节点无防跌倒内容，仅以“同属安全管理”归类。 | 在 note 中具体化交集（如搬运、翻身、床旁防护防坠床/跌倒），或改接更直接节点（如 v2-elder-care-03、v2-elder-rehab-02 已有防跌倒路径）。 | 非阻塞建议（保留） |
| P2-90 | 695 | G1 | related | v2-soft-db-02《SQL查询与条件筛选》 ↔ voc-it-database-query《数据库查询》 | related note 复述两端标题，无具体机制 | 改为具体重叠机制，例如“v1 的 SELECT/WHERE/ORDER BY 与 v2 的 SELECT/WHERE/IN/LIKE 语法约定一致，结果集与排序规则相通”；strong 可保留。 | 非阻塞建议（保留） |
| P2-91 | 708 | G5 | related | v2-tour-culture-05《中国建筑与园林》 ↔ v2-tour-culture-06《中国饮食、茶文化与非遗》 | 关联偏泛、接近同课程相邻章凑数：仅以「同属旅游文化资源」归类，未给具体交集。 | 删除或降为 weak；若保留，note 落到具体交集（如园林茶室与茶文化、建筑营造/饮食技艺同属非遗、目的地体验线路组合）。 | 非阻塞建议（保留） |
| P2-92 | 713 | G5 | related | v2-tour-guide-03《导游讲解技巧》 ↔ voc-tourism-guiding《导游景点讲解》 | note 复述标题，未说明讲解技巧对景点讲解实践的方法支撑。 | 改写 note 为「虚实结合、因人施讲、讲解节奏等方法直接指导景点讲解实践」；关系与 strong 可保留。 | 非阻塞建议（保留） |
| P2-93 | 717 | G2 | contrast | ext-elec-soldering《电子焊接与装配基础》 ↔ ext-mech-welding《焊接工艺与安全基础》 | contrast 成立但 note 表述不严谨：把钎焊与机械焊接对举，忽略目标范围本身含钎焊分类 | 明确对比对象为电子软钎焊（锡焊）与熔焊（电弧焊），或说明机械焊接章含熔焊/压焊/钎焊而电子焊接属软钎焊；保留 contrast/medium。 | 非阻塞建议（保留） |
| P2-94 | 729 | G6 | appliesTo | v2-digi-design-03《版式设计与视觉层级》 → v2-ecom-ops-02《商品上架与详情页》 | appliesTo 偏间接：目标章题眼在标题关键词与详情页信息完整/合规，版式层级只是呈现手段。 | note 具体到“详情页首屏信息分层、卖点主次呈现”，或改 related/降为 weak；保留 appliesTo 需有更直接对应。 | 非阻塞建议（保留） |
| P2-95 | 737 | G4 | appliesTo | voc-health-cpr《心肺复苏操作》 → v2-hotel-house-05《客房安全与消防》 | appliesTo 方向正确，但应用场景牵强，目标章节无急救/CPR 内容。 | 改接含应急救护内容的节点或删除；若保留，note 应限定为火场烟雾等致心搏骤停的间接场景并说明依据，不宜作为通用急救应用。 | 非阻塞建议（保留） |
