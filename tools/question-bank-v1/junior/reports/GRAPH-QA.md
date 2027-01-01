# 初中知识网络第一阶段（169 个有题锚点）关系图：独立 QA 报告

- 报告日期：2027-01-01
- 报告版本：v2（首轮 QA + 2027-01-01 最终状态同步复核）
- 复核时段：首轮 2027-01-01 20:08–20:17:55；最终状态同步复核 20:18 起（Asia/Shanghai）；本报告更新于 2027-01-01T20:20:56+08:00
- 验证者：**graph-qa-junior**（独立 QA；未参与节点清单、关系边起草/合并、校验器编写或校验报告生成）
- 复核对象：`junior/graph/nodes.json`、`junior/graph/relations.json`、`junior/graph/relation-types.json`、`junior/tools/validate-graph.mjs`、`junior/reports/GRAPH-VALIDATION.md`、`junior/KNOWLEDGE-GRAPH.md`（最终状态同步后 §5 落地结果）、开工哈希清单 `1.9.6/hash-before-junior.txt`
- 复核结论：**PASS（0 阻塞问题）**（最终状态同步复核后维持）
- 写入范围：首轮 QA 仅写入本报告 `junior/reports/GRAPH-QA.md`；最终状态同步复核也只更新本报告。图数据、节点清单、校验器、校验报告与所有节点源均未被本 QA 修改；`KNOWLEDGE-GRAPH.md` 首轮 QA 期间只读，首轮后由负责人按流程同步，第二轮由本 QA 只读复核（§8）。独立脚本、篡改副本与原始输出位于系统临时目录 `C:\Users\67597\AppData\Local\Temp\junior-graph-qa\`，未写入仓库。
- 初始快照：相对 `hash-before-junior.txt`（901 个既有文件），本 QA 开始时的状态为新增 4 个（`graph/nodes.json`、`graph/relations.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`）、修改 1 个（`KNOWLEDGE-GRAPH.md`）、删除 0 个；本报告写入后新增第 5 个（即本报告），其余不变。详见 §4。
- 最终状态同步（2027-01-01 20:18）：首轮 PASS 后负责人仅同步更新了 `KNOWLEDGE-GRAPH.md`；本 QA 只读复核确认 §1–4 仍未被改写（与开工前归档原文逐行比对）、数字与报告一致、5 条非阻塞建议保留；状态行/§5.2/§5.3/§5.4 已同步为“独立 QA 已通过（PASS，0 阻塞问题）”。本报告已将首轮记录的“待复核”状态与首轮哈希同步为最终状态，并保留首轮历史证据（§2.7/§4.2/§8）。

## 0. 结论摘要

- **独立结构复核：53/53 项通过（0 error）。** 从节点清单、边文件、关系类型注册表独立重建：169 个节点（35 v1 + 134 extension）、310 条边；byType = prerequisite 116 / related 102 / contrast 16 / appliesTo 76；strength = strong 109 / medium 201 / weak 0；source = editorial 310（legacy-related 0 / derived 0）；crossCourse 84；crossDirection 38；multiTypePairs 0；无向连通分量 1（最大 169）；孤立点 0；prerequisite 有向子图无环（DFS 三色 + Kahn 169/169）；`relations.json.stats` 11 个键与独立重算逐键一致。
- **节点源回读：全量通过。** v1 35/35 的 `pointId`/`topic`/`sourceFile` 与 35 个 `bank/points/*.json` 一致；extension 134/134 与 `extension/taxonomy.json` 的标题一致，且 134/134 的 `extension/points/<id>.md` H1 一致；固定种子 20270101 随机抽 20 个节点，20/20 回读一致（清单见附录 A）。无 `jfine-*`/`gks-*`/`gexd-*`/`gext-*`/`v2-*`/`job-*`/`voc-*`/`ext-*` 节点，无跨学段节点/边。
- **官方校验器与报告：通过交叉验证。** 官方 `GRAPH-VALIDATION.md` 的 PASS、error 0 / warning 0、全部统计与本独立重算一致；将报告重新生成到临时路径后与仓库报告**逐字节一致**。另构造 27 个应报错篡改副本 + 1 个同对多关系 warning 副本 + 基线 + 报告重生成，共 30 项测试 **30/30 符合预期**（27 个违规副本全部 exit 1 且命中目标错误；基线 exit 0；同对多测试 exit 0 / warning 1；仓库校验报告哈希在测试前后未变）。
- **越界检查：通过。** 既有 901 个文件中 900 个哈希未变；唯一被修改的既有文件是 `KNOWLEDGE-GRAPH.md`，且与开工前归档副本逐行比较，仅第 4 行状态行改写 + 第 56–101 行追加 §5，§1–4 正文逐行未改。`graph/relation-types.json`、8 个 v1 工作区（137 文件）、`extension/`（565 文件）、`outline/`（195 文件）均 0 改动。新增文件全部在规范 §1.2 允许的 5 个路径内。
- **最终状态同步复核（第二轮，只读）：通过。** 首轮 PASS 后负责人仅更新 `KNOWLEDGE-GRAPH.md`；与开工前归档原文逐行比对，§1–4 仍逐行未改、仍仅第 4 行 + §5 落地区；相对首轮版本，仅状态行与 §5.2/§5.3/§5.4 的 QA 状态文字同步（`独立 QA 已通过（PASS，0 阻塞问题）`），§5.1 数字未变、5 条非阻塞建议保留；图数据/校验器/校验报告未变。详见 §8。
- **语义复核：通过。** 本 QA 实际逐条阅读了全部 **310/310** 条边（100%）的端点、类型、强度与 note，并对必查项结合节点源 scope/keyPoints 重点复核。正式抽样 **124 条**（40.0%）：强制全查/重点集 92 条（含全部 38 条跨方向、全部 16 条 contrast、全部同名/近义节点关联边 26 条、全部 10 个度-1 节点关联边、最长先修链 8 条、economics 3 条与 learning 4 条），另以固定种子 20270101 随机补 32 条；每类 26/47/16/35（均 ≥15），每个方向 ≥5 条或全查（economics 3/3、learning 4/4 为全查）。详见 §5 与附录 B。
- **问题：0 阻塞、0 未关闭阻塞、0 需返修。** 未发现错边、方向倒置、先修环、凑数边、空泛 note、未知端点、重复、自环、跨层/跨学段节点或 stats 不一致。另有 **5 条非阻塞编辑建议**（#114、#164、#220、#260、#270，详见 §6），均不改变边类型/方向的成立性，不阻断 PASS。
- **遗留风险：** 语义判断为编辑口径、未引入外部教材/课标逐条复核；10 个度-1 节点为单边叶子；跨方向无 prerequisite；v1 与 extension 存在 4 组同名/近义节点；外部目录写入归因受并行发布任务与哈希清单范围限制。详见 §7。

## 1. QA 范围、时间、独立性与方法

### 1.1 阅读材料

1. `F:\Study\qingxue-work\1.9.6\RELATION-GRAPH-HANDOFF.md`（重点 §2–§6、§10；最高约束）；
2. `junior/KNOWLEDGE-GRAPH.md`（§1–4 方案正文与 §5 落地结果）；
3. `junior/graph/nodes.json`、`graph/relations.json`、`graph/relation-types.json`；
4. `junior/tools/validate-graph.mjs`、`junior/reports/GRAPH-VALIDATION.md`；
5. 大学参照 `university/restructure/reports/GRAPH-QA.md`（QA 做法参考，未复制其数据或结论）；
6. 开工哈希清单 `1.9.6/hash-before-junior.txt`（901 条）；
7. 归档副本 `F:\Study\learnharness-android\tools\question-bank-v1\junior\KNOWLEDGE-GRAPH.md`（其 SHA-256 与开工清单中 `KNOWLEDGE-GRAPH.md` 的原始哈希完全相同，作为 §1–4 原文比对基准）。

### 1.2 独立性

- 本 QA 未参与本学段节点清单生成、边标注/合并、校验器编写或官方校验报告生成；在本次复核前没有写入过 `junior/` 下任何文件。
- QA 期间唯一写入仓库的文件是本报告；图、节点清单、校验器、校验报告、节点源及 `KNOWLEDGE-GRAPH.md` 均只读（`KNOWLEDGE-GRAPH.md` 首轮后由负责人同步状态/§5，本 QA 第二轮只读复核，见 §8；关键文件哈希见 §2.7/§4）。
- 结构结论来自在系统临时目录自行编写的脚本重算，**没有以官方校验器的 PASS 输出回填或替代独立重算**；官方校验器是被审对象之一，仅用于基线复跑、篡改测试与报告一致性验证。
- 未派生子代理、未向用户提问；独立脚本、篡改副本全部位于 `C:\Users\67597\AppData\Local\Temp\junior-graph-qa\`。

### 1.3 独立方法与随机种子

- 使用 Node.js v24.14.0，在临时目录编写 `verify.mjs`、`tamper-tests.mjs`、`sample.mjs`、`dump.mjs`、`external-check.mjs`。
- 节点：从 `nodes.json` 的 `directions[].courses[].chapters[].points[]` 独立重建 169 个节点与分组；从 `junior/junior-*/bank/points/*.json` 独立枚举 35 个 v1 源；从 `junior/extension/taxonomy.json` 独立枚举 134 个扩展锚点，并比对 `extension/points/<id>.md` 的 H1；核验 `sourceFile` 存在、位于题库根内、层路径符合约定。
- 边：从 `relations.json` 独立重建 310 条边；六字段白名单、类型注册表、端点、自环、对称 `from < to`、重复、枚举、note、同对多、无向/有向图、连通分量、覆盖、跨课程/跨方向、stats 全部独立重算，使用 DFS 三色与 Kahn 双算法检环，BFS 计算连通分量。
- 随机抽样：**节点与边的种子均为 `20270101`**。伪随机算法为 `mulberry32(seed)`；节点抽样先对 169 个 ID 字典序排序，再做 Fisher–Yates 无放回抽取 20 个；边抽样对 310 条边（下标 0–309，按 `relations.json.edges` 顺序）做 Fisher–Yates 排列，先取强制全查/重点集，再用同一种子补齐：先补至 120 条，再按“每类 ≥15、每方向 ≥5（不足全查）”补入 4 条，最终 124 条（强制 92 + 随机 32）。抽样清单与理由见附录 B，汇总见 §5.1。
- 篡改测试：把 `nodes.json`、`relation-types.json` 与篡改后的 `relations.json` 复制到临时用例目录，调用官方校验器 `--graph=<临时用例>`；`--write-report` 仅用于把报告写到临时路径，从未写仓库报告。所有临时用例结束后清理/覆盖仅限临时目录。

### 1.4 局限

- 结构为**全量**检查；`relations.json`、节点清单、注册表、校验器与报告为全量读取/重算。语义为**全量逐条阅读 + 必查项结合 scope 重点复核**，不是外部教材、课标或命题专家逐条签字；type/strength 的边界仍属编辑口径。
- 仅依据图内 `from/to/type/strength/source/note`、节点 `title`、扩展节点 `scope/keyPoints`、v1 点文档与题库源；未引入校外教材版本对照。
- 无法从最终 JSON 反证“每条边均由人工逐条确认”的创作过程，只能验证：310 条全部 `editorial`、无 legacy/derived、note 具体且互不重复、无自动映射痕迹；本报告不以过程推断代替数据证据。
- 其他学段、Android 归档、发布与官网不在本学段哈希清单覆盖范围；能核对的证据与不能核对的局限见 §4.4。

## 2. 独立结构复核

### 2.1 节点清单（169）

| 检查项 | 规范要求 | 独立复核结果 | 判定 |
|---|---|---|---:|
| 节点总数 | 169 | **169** | 通过 |
| 分层构成 | 35 v1 + 134 extension | **35 + 134** | 通过 |
| ID 唯一/非空 | 全清单唯一、非空 | 169 个 ID 唯一、非空；v1 与 extension 无碰撞 | 通过 |
| 标题非空 | 非空 | 169/169 非空，逐字回读一致 | 通过 |
| `layer` | 仅 `v1`/`extension` | 35/134，无其它值 | 通过 |
| `sourceFile` | 相对工作区根、只读源存在 | 169/169 存在，均在 `question-bank-v1` 根内，v1 为 `junior/junior-*/bank/points/*.json`，extension 为 `junior/extension/taxonomy.json` | 通过 |
| 禁前缀 | 无 `jfine-*` 等跨层/跨学段前缀 | 0 个；实际节点 ID 只含 v1 源 ID 与 `jext-*` | 通过 |
| `sources` 合计 | =169；v1 35 / extension 134 | 35 + 134 = **169**；声明计数与实际分层完全一致 | 通过 |
| 节点结构 | `directions[].courses[].chapters[].points[]` | 17 个方向、23 个课程、23 个章节（每课程 1 个来源占位章，`no=1`），结构完整 | 通过 |
| 节点来源回读 | 只读镜像，不改源 | 35 个 v1 源文件与 35 个 v1 节点一一对应；134 个扩展 taxonomy 点与 134 个节点一一对应；均无多余/遗漏 | 通过 |
| 文档一致性 | 节点标题/ID 与源逐字一致 | v1 35/35、extension 134/134 全量回读一致；随机 20 个节点 20/20 一致（附录 A） | 通过 |

- 同名/近义情况：存在 2 组完全同名（v1「反比例函数」↔extension「反比例函数」；v1「天气与气候」↔extension「天气与气候」）与 2 组包含/近义（「勾股定理」↔「勾股定理与直角三角形」；「光合作用」↔「光合作用与呼吸作用」）；4 组均有显式编辑边且已重点复核（§5.5），不是未处理的重复节点。
- 扩展 H1 核验：134/134 个 `extension/points/<id>.md` 的 H1 与节点标题一致，无缺失、无不一致。

### 2.2 节点分组与方向/课程统计

| 方向（id，中文） | 节点 | 关联边（内部/跨向） | 正式样本中关联边（端点计） | 说明 |
|---|---:|---:|---:|---|
| 语文（`chinese`） | 12 | 27（内部 22 / 跨向 5） | 12 | 样本 ≥5 |
| 数学（`math`） | 20 | 41（内部 35 / 跨向 6） | 20 | 样本 ≥5 |
| 英语（`english`） | 12 | 25（内部 22 / 跨向 3） | 10 | 样本 ≥5 |
| 道德与法治（`morality`） | 10 | 25（内部 16 / 跨向 9） | 11 | 样本 ≥5 |
| 历史（`history`） | 12 | 26（内部 21 / 跨向 5） | 18 | 样本 ≥5 |
| 地理（`geography`） | 17 | 36（内部 32 / 跨向 4） | 16 | 样本 ≥5 |
| 物理（`physics`） | 17 | 31（内部 25 / 跨向 6） | 9 | 样本 ≥5 |
| 化学（`chemistry`） | 15 | 28（内部 24 / 跨向 4） | 7 | 样本 ≥5 |
| 生物（`biology`） | 15 | 35（内部 26 / 跨向 9） | 18 | 样本 ≥5 |
| 信息科技（`it`） | 11 | 18（内部 16 / 跨向 2） | 5 | 样本 ≥5 |
| 科学（`science`） | 4 | 13（内部 5 / 跨向 8） | 9 | 样本 ≥5 |
| 体育与健康（`pe`） | 4 | 9（内部 5 / 跨向 4） | 5 | 样本 ≥5 |
| 艺术（`art`） | 6 | 12（内部 9 / 跨向 3） | 5 | 样本 ≥5 |
| 劳动（`labor`） | 4 | 6（内部 4 / 跨向 2） | 5 | 样本 ≥5 |
| 综合实践（`practice`） | 4 | 9（内部 6 / 跨向 3） | 5 | 样本 ≥5 |
| 经济与决策（`economics`） | 3 | 3（内部 2 / 跨向 1） | 3 | 总边数 3 <5，全查 |
| 学习与心理（`learning`） | 3 | 4（内部 2 / 跨向 2） | 4 | 总边数 4 <5，全查 |
| **合计** | **169** | 内部边 272 + 跨方向 38 = **310** | — | 表中“关联边”按方向端点计，跨方向边在两端各计 1 次；样本列同理，故不横向相加为 310 |

- 17 个方向 = 15 个扩展学科 + 2 个 v1 独有方向（`economics` 经济与决策、`learning` 学习与心理）；v1 天文与地球归入 `geography`，v1 计算机与逻辑归入 `it`，与 `KNOWLEDGE-GRAPH.md` §5.1 和 `nodes.json.grouping` 一致。
- 23 个课程 = 15 个扩展课程 + 8 个 v1 来源课程；`extension` 层 134 点、`v1` 层 35 点；`chapter` 全部为来源占位章（`no=1`、标题为“全科扩展锚点/v1 种子”类），不承载语义章节顺序，与 HANDOFF §2.3 建议口径一致。
- 各方向均有 ≥3 条关联边；economics 总边数 3（<5）、learning 总边数 4（<5），按规则**全查**；其余方向正式样本中均覆盖 ≥5 条（见上表与 §5.2）。

### 2.3 边与结构硬约束（310 条）

| 检查项 | 规范要求 | 独立复核结果 | 判定 |
|---|---|---|---:|
| 边总数 | 310（交付声明） | **310** | 通过 |
| 六字段 | 恰好 `from/to/type/strength/source/note` | 310/310 六字段齐全、无额外字段（每个字段出现 310 次） | 通过 |
| 类型来源 | 仅注册表四类 | prerequisite 116 / related 102 / contrast 16 / appliesTo 76；未知类型 0 | 通过 |
| 端点存在 | 均存在于 169 节点 | 未知端点 0；全部 from/to ∈ 169 | 通过 |
| 自环 | 0 | 0 | 通过 |
| 对称存储 | related/contrast 全部 `from < to` 且只存一条 | 118 条对称边（102 + 16）全部 `from < to`；反向存储 0 | 通过 |
| 同型重复 | 同 `(type,from,to)` 0 | 0；310 条键唯一 | 通过 |
| 同对多关系 | 0 对（如有须逐对确认） | **0 对**；且 310 条边恰好对应 310 个不同无向节点对，无任何一对多边/反向双边 | 通过 |
| strength | strong/medium/weak | strong 109 / medium 201 / weak 0，全部合法 | 通过 |
| source | editorial/legacy-related/derived | editorial 310；legacy-related 0；derived 0 | 通过 |
| note | 非空、非敷衍、不复述标题 | 310/310 非空；长度 33–59 字（平均 43.8）；310 条 note 文本互不重复；无占位/外链/标题复述；人工逐条阅读均具理由 | 通过 |
| 跨课程 | 独立重算 | **84** | 通过 |
| 跨方向（跨学科） | 独立重算 | **38** | 通过 |
| 先修无环 | prerequisite 有向子图无环 | DFS 三色无环；Kahn 处理 169/169；无 2 环/长环；额外检查 prerequisite+appliesTo 合并有向图也无环 | 通过 |
| 覆盖 | 169/169 至少一条边，无孤立点 | 169/169（100%）；孤立点 0 | 通过 |
| 连通 | 无向整图 1 个分量，最大 169 | 1 个分量，最大 169；BFS 独立计算 | 通过 |
| 无向连通分量/孤立点 | 1 / 0 | 1 / 0 | 通过 |

**类型 × 课程/方向分布（独立重算）：**

| 类型 | 总数 | 同课程 | 跨课程 | 其中跨方向 | 说明 |
|---|---:|---:|---:|---:|---|
| prerequisite | 116 | 95 | 21 | 0 | 跨课程 21 = v1→extension 15 + extension→v1 6；无跨方向先修 |
| related | 102 | 60 | 42 | 22 | 同课程 60 条逐条复核，均有具体概念/方法/应用交集，非“同章凑数” |
| contrast | 16 | 13 | 3 | 1 | 全部 16 条逐条复核（§5.4） |
| appliesTo | 76 | 58 | 18 | 15 | 全部 76 条逐条阅读；跨方向 15 条均为“方法/概念→应用场景” |
| **合计** | **310** | **226** | **84** | **38** | 跨方向为跨课程子集 |

补充：层间分布为 v1↔v1 13 条、v1↔extension 50 条、extension↔extension 247 条。84 条跨课程边 = 46 条同方向 v1↔extension + 38 条跨方向（34 条 extension↔extension + 4 条 extension→v1）；跨方向 38 条 = related 22 + appliesTo 15 + contrast 1 + prerequisite 0，全部跨课程。

### 2.4 prerequisite 结构、最长链与度分布

- prerequisite：116 条，涉及 114 个节点；DFS 三色无环，Kahn 拓扑处理 **169/169** 个节点（含无先修边的点）；最长先修链 **8 条边 / 9 个节点**：`jext-history-ancient-1 → jext-history-ancient-2 → jext-history-ancient-3 → jext-history-ancient-4 → jext-history-modern-1 → jext-history-modern-2 → jext-history-modern-3 → jext-history-prc-1 → jext-history-prc-2`；逐条阅读见 §5.6。没有 prerequisite 跨方向边；21 条跨课程 prerequisite 按内容判定（15 条 v1→extension、6 条 extension→v1），不是按来源层机械定向。
- 度分布（按全部 310 条边）：度 1 有 10 个节点、度 2 有 35、度 3 有 44、度 4 有 28、度 5 有 27、度 6 有 16、度 7 有 8、度 9 有 1；合计 169。最小度 1、最大度 9（`jext-chinese-writing` 写作与语言综合运用）；平均度 620/169 = **3.67**；无孤立点。10 个度-1 节点占 5.9%，均为单边叶子（§5.6 全查）。
- 所有 17 个方向都有跨方向边（每方向 1–9 条），无仅靠内部边成孤岛的方向；整图单连通由 272 条内部边与 38 条跨方向边共同形成。

### 2.5 `relations.json.stats` 逐键一致性

| stats 键 | 文件声明 | 独立重算 | 一致 |
|---|---:|---:|---:|
| nodes | 169 | 169 | 是 |
| edges | 310 | 310 | 是 |
| byType | prerequisite 116 / related 102 / contrast 16 / appliesTo 76 | 同左 | 是 |
| strength | strong 109 / medium 201 / weak 0 | 同左 | 是 |
| source | editorial 310 / legacy-related 0 / derived 0 | 同左 | 是 |
| crossCourse | 84 | 84 | 是 |
| crossDirection | 38 | 38 | 是 |
| multiTypePairs | 0 | 0 | 是 |
| components | 1 | 1 | 是 |
| largestComponent | 169 | 169 | 是 |
| warnings | 0 | 0（无同对多 warning） | 是 |

- 顶层字段恰好 8 个（`schemaVersion/generatedAt/status/description/nodeSource/relationTypes/stats/edges`）；`schemaVersion=1.0`、`generatedAt=2027-01-01`、`status=full`、`nodeSource=nodes.json`、`relationTypes=relation-types.json`；`stats` 恰好 11 个规定键，无缺键、无多键。
- 类型注册表：四类齐全、方向/对称/无环标志符合规范（prerequisite directed/acyclic；related、contrast undirected/symmetric；appliesTo directed、非 acyclic）。

### 2.6 官方校验报告核对

- 官方 `reports/GRAPH-VALIDATION.md`：结论 **PASS（error 0 / warning 0）**；节点 169（v1 35 + extension 134）、涉及 169（100.0%）、边 310、未覆盖 0；类型表 116/102/16/76；强度 109/201/0；来源 310/0/0；跨课程 84、跨方向 38；连通分量 1（169/169）；同对多 0；错误“无”、提示“无”；包含全部规范 §5.4 要求的小节与“结构校验不替代语义审核”说明。
- 12 项报告声明全部与独立重算一致（节点数、边数、类型/强度/来源、跨课程/方向、分量、同对多、错误/提示、章节、语义声明/QA 链接）。
- 用官方校验器将报告重新生成到临时路径（`--write-report --report=<temp>`，默认图路径），与仓库 `reports/GRAPH-VALIDATION.md` **逐字节一致**（1464 字符/2392 字节）；报告生成行为可复现，文本/结构无误。
- `node tools/validate-graph.mjs` 基线复跑（不带 `--write-report`）：exit 0，stdout 为 `初中知识网络：PASS；169 个节点（v1 35 / extension 134）；涉及 169 个；边 310 条；跨课程 84 条；跨方向 38 条；连通分量 1（最大 169）；error 0 / warning 0`。

### 2.7 QA 前后关键文件完整性

| 文件 | 首轮 QA 开始时 SHA-256（前 16 位） | 首轮 QA 结束时 SHA-256（前 16 位） | 最终状态同步后 SHA-256（前 16 位） | 结论 |
|---|---|---|---|---|
| `graph/nodes.json` | `06364f7aed09d152` | `06364f7aed09d152` | `06364f7aed09d152` | 未变 |
| `graph/relations.json` | `2dcabd3b22310247` | `2dcabd3b22310247` | `2dcabd3b22310247` | 未变 |
| `graph/relation-types.json` | `0e675e488ecd7e5d` | `0e675e488ecd7e5d` | `0e675e488ecd7e5d` | 未变 |
| `tools/validate-graph.mjs` | `337a42c6b914fd29` | `337a42c6b914fd29` | `337a42c6b914fd29` | 未变 |
| `reports/GRAPH-VALIDATION.md` | `362691353e690da8` | `362691353e690da8` | `362691353e690da8` | 未变 |
| `KNOWLEDGE-GRAPH.md` | `ebfc8dc13691e31e` | `ebfc8dc13691e31e` | `6e7f4b1045c17253` | 首轮后仅同步状态/§5；§1–4 未变 |

- 上表前两列为**首轮 QA** 时点（开始与结束时哈希一致）；第四列为**最终状态同步复核后**（2027-01-01 20:18 起）。首轮后仅 `KNOWLEDGE-GRAPH.md` 发生状态/§5 同步（§1–4 未变，见 §4.2/§8）；节点清单、边文件、注册表、校验器、官方校验报告均未变；本报告是首轮 QA 期间唯一新增文件。
- 官方校验报告的测试前后哈希相同（tamper-tests 记录 `repoReportUnchanged=true`）。
- 文件系统时间佐证：首轮 QA 时段（20:08–20:17:55）`junior/` 下仅本报告被创建/写入（首轮写入 20:17:55）；最终状态同步时（20:18:17）仅 `KNOWLEDGE-GRAPH.md` mtime 更新；本次 v2 更新仅写本报告。除 `KNOWLEDGE-GRAPH.md`（负责人同步）与本报告外，其余 904 个文件在 20:08 后 mtime 未变。

## 3. 校验器覆盖与篡改测试

### 3.1 `validate-graph.mjs` 对 §5.1 / §3.5 硬约束的覆盖

| 规范约束 | 校验器位置（行号） | 独立判断 | 对应篡改测试 |
|---|---|---|---|
| 顶层字段白名单、schema/status/固定值 | L65–72；L390–401 | 覆盖；额外顶层字段、错误 schemaVersion 报错 | bad-schema、unknown-top-field、unknown-stats-key |
| 节点数必须 169 | L35、L153 | 覆盖 | node-count-168 |
| 节点 ID 唯一、标题非空、layer 合法 | L127–131、L133–134 | 覆盖 | duplicate-node-id、invalid-layer |
| 禁前缀 `jfine-*` 等 | L36、L132 | 覆盖本阶段所有实际跨层/跨学段前缀（含 `jfine-/gks-/gext-/v2-/job-/voc-/ext-`） | forbidden-prefix-jfine |
| 节点 `sourceFile` 存在、v1/ext ID/标题回读 | L156–181 | 覆盖；v1 比对 pointId/topic，extension 比对 taxonomy 标题 | title-mismatch-v1、title-mismatch-ext、sourcefile-missing |
| `sources` 合计、v1 35 / extension 134 | L183–196 | 覆盖 | sources-mismatch |
| 边六字段齐全/白名单 | L39、L214–223 | 覆盖 | missing-field-note、extra-field |
| 类型来自注册表 | L86–88、L227–230 | 覆盖（要求注册表四类齐全且无未批准类型） | unknown-type |
| from/to 存在、不允许自环 | L235–240 | 覆盖 | unknown-endpoint、self-loop |
| strength/source 枚举 | L37–38、L241–242 | 覆盖 | bad-strength、bad-source |
| 对称关系 `from < to`、同型重复 | L258–265 | 覆盖 | symmetric-order、duplicate-edge |
| note 必填、≥6 字、非敷衍/占位/标题复述 | L210–212、L243–255 | 覆盖规范 §3.5 第 12 条；“非敷衍/非复述标题”另由 QA 全量人工复核补强 | note-short-generic、note-placeholder、note-title-repeat |
| prerequisite 无环（DFS） | L298–336（按注册表 `acyclic` 标记检查） | 覆盖；发现环即 error | prereq-cycle |
| 全量覆盖、无孤立点 | L338–340 | 覆盖 | isolated-leaf |
| 整图无向 1 分量、最大=节点数 | L342–368 | 覆盖 | disconnected-bridge（2 分量，最大 167/169） |
| stats 全量重算比对 | L370–401 | 覆盖 nodes/edges/byType/strength/source/crossCourse/crossDirection/multiTypePairs/components/largestComponent/warnings | stats-byType-mismatch、multi-type-warning |
| 同对多关系 warning（允许但须确认） | L292–296 | 覆盖；warning 计入 `stats.warnings` | multi-type-warning（exit 0 / warning 1，且更新 stats 后通过） |
| 报告结构/说明/退出码 | L403–483 | 覆盖 §5.4；PASS=0/FAIL=1；仅 `--write-report` 才写报告 | report-regeneration（byte-identical）；基线 exit 0 |

### 3.2 篡改测试结果（30/30）

- 在临时目录构造 **27 个违规副本**（节点数、禁前缀、v1/ext 标题、sourceFile、sources、layer、ID 重复、schema、stats、顶层/统计未知键、端点/自环/对称/重复、类型/枚举/字段/note、先修环、覆盖、连通），27/27 均被官方校验器以 exit 1 拦截并命中预期错误信息（逐例明细见 `tamper-results.json`/`tamper-output.txt`）。
- 关键实例：删除非叶子桥 `jext-chemistry-water-solutions → jext-chemistry-salts` 后，校验器报 `整图必须为 1 个无向连通分量，实际为 2 个（最大分量 167/169）`；移除 `junior-chemistry-solution` 唯一关联边后报 `全量图存在未覆盖节点：junior-chemistry-solution 溶解与溶液`；对 `biology-photosynthesis → jext-biology-photosynthesis-respiration` 追加反向 prerequisite 后报 `要求无环，但发现环：biology-photosynthesis → ... → biology-photosynthesis`；反转 related 边后报对称顺序错误；重复边、自环、未知端点、未知类型、缺字段、额外字段、非法枚举、过短/占位/复述标题 note 均分别命中对应报错。
- **同对多关系**：基线为 0；临时给一对已有 prerequisite 的节点追加一条 related（同步更新 stats）后，校验器输出 **PASS（error 0 / warning 1）**，并正确给出“同一对知识点存在多种关系”的提示；`stats.multiTypePairs=1`、`stats.warnings=1`、`crossCourse` 随新边 +1 后仍与实测一致。说明 warning 机制和 stats 重算真实生效（该临时候选不是本数据，仅用于测试）。
- 基线副本 exit 0、PASS；报告重生成 **逐字节一致**；仓库 `GRAPH-VALIDATION.md` 在全部测试前后 SHA-256 未变（`repoReportUnchanged=true`）。
- 所有篡改副本、报告输出仅在 `C:\Users\67597\AppData\Local\Temp\junior-graph-qa\tamper-cases\` 与临时报告文件；仓库未写入。

### 3.3 非阻塞的校验器加固观察（不要求修改）

- 校验器未显式断言 `edges.length === 310`（规范 §3.5 未把固定边数列为硬约束，`stats.edges` 重算可保证文件声明与实际一致；本数据实测 310，**无问题**）。
- `sourceFile` 只检查存在与内容回读，未断言 extension 必须为 `junior/extension/taxonomy.json`、v1 路径必须为 `bank/points` 形态；本 QA 独立断言并全量通过（169/169）。可作为后续硬化项。
- 禁前缀表覆盖现行所有实际跨层/跨学段前缀；对假想前缀 `gexd-` 未列入，但本数据 0 次出现，且所有节点均需通过 junior 源回读，不构成本数据风险。
- note 的自动“复述标题”检测是精确匹配（标题、A与B、A和B），对换述式空话依赖人工；本 QA 已逐条人工复核 310 条，未发现敷衍/复述式 note。

## 4. 越界检查

### 4.1 哈希清单结果

- 开工清单：`hash-before-junior.txt`（含 BOM；去掉 BOM 后 901 行、901 个唯一路径、0 行格式错误；SHA-256 均为 64 位十六进制）。`junior/` 递归文件数：**905**（首轮 QA 开始前）/ **906**（首轮报告写入后；最终状态同步后仍 906）。
- **首轮 QA 开始前快照：**新增 **4**、修改 **1**、删除 **0**、既有未改 **900/901**。新增 = `graph/nodes.json`、`graph/relations.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`；修改 = `KNOWLEDGE-GRAPH.md`。
- **首轮报告写入后快照：**新增 **5**（上述 4 个 + 本报告 `reports/GRAPH-QA.md`）、修改 **1**（`KNOWLEDGE-GRAPH.md`）、删除 **0**、既有未改 **900/901**；文件数 **906**。全部 5 个新增均在 HANDOFF §1.2 允许的 5 个路径内；唯一修改的既有文件也在允许列表内。未发现任何未授权新增/修改/删除。
- **最终状态同步复核后（20:18 起）：** 文件集合不变，仍 **906** 个文件；新增 **5**、修改 **1**（仍为 `KNOWLEDGE-GRAPH.md`，负责人同步状态/§5 后仍计修改）、删除 **0**、既有未改 **900/901**；无新增/删除文件，图数据、注册表、校验器与校验报告未变；`KNOWLEDGE-GRAPH.md` 最终 SHA-256 见 §4.2/§8。

| 既有文件类别 | 清单文件数 | 修改数 | 结论 |
|---|---:|---:|---|
| `extension/` | 565 | 0 | 0 改动 |
| `outline/` | 195 | 0 | 0 改动 |
| `junior-biology/`（v1） | 19 | 0 | 0 改动 |
| `junior-chemistry/`（v1） | 19 | 0 | 0 改动 |
| `junior-earth/`（v1） | 25 | 0 | 0 改动 |
| `junior-economics/`（v1） | 13 | 0 | 0 改动 |
| `junior-learning/`（v1） | 13 | 0 | 0 改动 |
| `junior-math/`（v1） | 16 | 0 | 0 改动 |
| `junior-physics/`（v1） | 19 | 0 | 0 改动 |
| `junior-tech/`（v1） | 13 | 0 | 0 改动 |
| `graph/relation-types.json` | 1 | 0 | 0 改动（SHA-256 `0e675e48…4107ffb` 与清单一致） |
| 根 `OUTLINE.md`、`TAXONOMY.md` | 2 | 0 | 0 改动 |
| 根 `KNOWLEDGE-GRAPH.md` | 1 | 1 | 仅允许的状态行/§5 落地区（含最终 QA 状态同步；见 §4.2/§8） |
| **合计** | **901** | **1** | 900 个既有文件逐字节未变；删除 0 |

- 8 个 v1 工作区合计 137 个既有文件，全部哈希未变；`extension/` 565 个、`outline/` 195 个、`graph/relation-types.json` 均未变；无删除。
- 新增文件哈希（v2 复核，SHA-256）：`graph/nodes.json` `06364f7a…f622f61a`；`graph/relations.json` `2dcabd3b…4a836bf`；`tools/validate-graph.mjs` `337a42c6…c1b6db`；`reports/GRAPH-VALIDATION.md` `36269135…60460cf`；`reports/GRAPH-QA.md` 由本报告产生（v2 最终哈希见交付回报）。

### 4.2 `KNOWLEDGE-GRAPH.md` 改动范围与最终状态同步

- 开工前归档副本：`F:\Study\learnharness-android\tools\question-bank-v1\junior\KNOWLEDGE-GRAPH.md`，SHA-256 `eee926b4…479816`，与 `hash-before-junior.txt` 中 `KNOWLEDGE-GRAPH.md` 原始哈希完全一致（作为逐行比对基准，未变）。
- **与开工前原文逐行比对（最终状态）：** 原文 55 行（4273 字节）；首轮 QA 时 101 行（8143 字节，SHA-256 `ebfc8dc13691e31ea3e14b8e88881ec969622783cd769441fa94379990ab2755`）；最终状态同步后 101 行（8505 字节，SHA-256 `6e7f4b1045c17253e15b3466cc4af8e057d667e72e43d5a2477a43d3c78211f8`）。结果：
  - 第 1–3 行：逐行一致；
  - 第 4 行：状态行由“方案层已追加……尚未为初中节点批量标注关系边”改为“第一阶段已落地（169 个有题锚点 / 310 条关系边 / 结构校验 PASS）；独立 QA 已通过（PASS，0 阻塞问题）……”；
  - 第 5–55 行：逐行一致（**§1–4 方案正文未被改写**）；
  - 第 56–101 行：`## 5. 第一阶段落地结果（2027-01-01）`（含 5.1–5.4，共 46 行）。
- **相对首轮 QA 版本的同步范围：** 行数仍为 101 行；仅第 4 行状态行与 §5.2（QA 报告结论，第 89 行）、§5.3（独立 QA 状态，第 95 行）、§5.4（PASS 与 5 条非阻塞建议保留，第 99 行）三处 QA 状态文字更新；§5.1 全部数字、§5.2 文件清单与链接、§5.4 第二阶段说明未变。未新增/删除文件，未改动图数据。
- 结论：与开工前原文相比，**仍仅第 4 行状态 + §5 落地区被改动，§1–4 逐行未改**；最终同步仅把 QA 状态改为“独立 QA 已通过（PASS，0 阻塞问题）”，并保留 5 条非阻塞建议（§5.4 指向 `GRAPH-QA.md` §6.3）。§5 中节点/边/类型/强度/来源/跨课程/跨方向/同对多/分量/孤立/环/校验 PASS 数字均与独立重算一致（169、310、116/102/16/76、109/201/0、editorial 310、84/38、0、1（169）、0、无环、PASS 0/0）；5 个文件链接目标均存在（已复核）。
- 首轮报告中记录的“独立 QA 待复核”与首轮哈希（`ebfc8dc13691e31e…`）已在本 v2 报告同步为最终状态（`6e7f4b1045c17253…`）；首轮历史记录保留于 §2.7 与 §8；最终状态同步复核见 §8。

### 4.3 图内容跨层/跨学段检查

- 节点 ID 禁前缀命中：`jfine-*` 0、`gks-*` 0、`gexd-*` 0、`gext-*` 0、`v2-*` 0、`job-*` 0、`voc-*` 0、`ext-*` 0；无任何非 junior 源节点。
- 边端点：全部 310 条 from/to 均在 169 个 junior 节点内；禁前缀端点 0；跨学段边 0。图内不存在 `jfine-*` 细点（1,004 个细点未纳入）。
- 未把 `v1Links`、`relatedPointIds`、`anchorId` 作为边端点或图节点；无 `legacy-related`/`derived` 来源边（全部 `editorial`）；无复制大学边（大学节点 ID/前缀均不在图中）。

### 4.4 其他学段、Android/归档/发布/官网与局限

- **Android 归档快照（可核对；20:18 左右复查仍相同）：** `F:\Study\learnharness-android\tools\question-bank-v1\junior\` 仍为 901 个文件；`graph/` 仅有 `relation-types.json`（1734 字节），无 `nodes.json`/`relations.json`/校验器/校验报告；`KNOWLEDGE-GRAPH.md` 仍为开工前哈希 `eee926b4…`；该目录最新文件时间为 2027-01-01 15:59（本任务图产出开始于 19:51 之后）。这说明本次 junior 关系图产出**未写入/未同步到 Android 归档副本**（负责人后续归档刷新是独立步骤）。
- **发布/官网相关目录（能核对的范围）：** 在 `1.9.6/`、`seed-1.9.6/`、`site-review-v0196/`、`learnharness-android/`、`1.9.5/`、`seed-1.9.5/` 下检索 junior 的 `relations.json` / `GRAPH-VALIDATION.md`，均未发现；上述目录不含本次 junior 新增图产物。未运行任何 `finalize-qbank-*`、`build-sign-*` 或发布脚本。
- **其他学段（并行任务；首轮检查时点 20:14 左右）：** senior 相对其清单新增 4 个允许文件、修改 `KNOWLEDGE-GRAPH.md`（933→937）；vocational 同样新增 4 个、修改 `KNOWLEDGE-GRAPH.md`（1787→1791）；二者图中 `jext-*`/`jfine-*` 端点均为 0。20:18 左右复查：senior 为 938（新增 5，含其后续 QA 报告）、vocational 为 1791（新增 4），属并行任务继续推进。文件集合与各自任务允许的交付模式一致，未见 junior 内容；由于并行写入，不能仅凭当前目录状态做作者归因，但未发现 junior 内容/端点跨学段污染。
- **局限：** `hash-before-junior.txt` 只覆盖 `junior/`；没有 git 仓库或 OS 级审计日志可证明“本任务进程在 junior 之外绝对零写入”。能核对的证据是：本 QA 只写本报告；本任务全部允许交付物均在 `junior/`；Android 归档 junior 快照保持开工前状态；发布/官网相关目录未出现 junior 图产物。检查时点（首轮 20:14 左右）`1.9.6/` 与 `learnharness-android/README.md` 等有其它任务的发布/回填活动（约 20:07），故不把外部同时间段改动归因于本任务，也不能宣称对本任务之外的目录完成逐文件哈希证明。最终状态同步复核（20:18 左右）只读复查了 Android 归档 junior 快照（未变）与 `reports/GRAPH-QA.md` 范围，未对外部目录逐个重审；建议负责人在最终归档/发布前按既有发布流程再做一次外部目录复核。

## 5. 语义复核

### 5.1 抽样设计与数量

- **抽样框：** `relations.json.edges` 下标 0–309，共 310 条不同边（310 个不同无向节点对）。
- **随机种子：** `20270101`（节点、边相同；`mulberry32` 伪随机 + Fisher–Yates 无放回）。边抽样先构造强制全查/重点集，再以种子随机补足；抽取结果与理由完整列于附录 B（124 条）。
- **正式样本量：** **124 条（40.0%）**，满足 `max(80, 30% × 310 = 93)`。其中强制集去重后 **92 条**，随机补充 **32 条**。强制规则：全部跨方向 38 条、全部 contrast 16 条、全部同名/近义节点关联边 26 条、全部度-1 节点关联边 10 条、最长先修链 8 条、economics 3 条、learning 4 条；按类别命中数相加为 105，去重后 92 条（重叠如跨方向/同名/度-1）。同对多 0、legacy-related/derived 0，故无该类必查边。
- **实际阅读范围：** 本 QA 除正式抽样 124 条外，**逐条阅读了全部 310/310 条边**（100%）的 from/to/type/strength/source/note，并对重点类别结合源 scope/keyPoints 复核；正式抽样清单用于满足可复现的抽样验收要求，不替代全量通读。
- **类型覆盖（正式样本）：** prerequisite 26、related 47、contrast 16、appliesTo 35，均 ≥15。
- **方向覆盖（正式样本）：** 见 §2.2 方向表；所有方向均 ≥5 条或全查。economics（总 3 条）与 learning（总 4 条）**全查**；其余方向样本覆盖 5–20 条。
- **随机补足规则（可复现）：** 对 0..309 用 `mulberry32(20270101)` 做 Fisher–Yates 全排列，在强制集 92 条基础上按排列顺序补至 120 条（补入 28 条）；此时 labor 4/6、pe 4/9、practice 3/9 尚未达到每方向 ≥5，按同一排列顺序依次补入 #173（labor）、#212（practice）、#293（pe）、#300（practice），最终 **124 条**（强制 92 + 随机 32）。最终类型 26/47/16/35，全部方向 ≥5 或全查。
- 抽样脚本与结果：临时目录 `sample.mjs`、`sample-result.json`、`sample-appendix.md`；脚本不写入仓库。

### 5.2 必查项清单

| 必查项 | 要求 | 实际完成 | 证据位置 |
|---|---|---|---:|
| 抽检不同边 | ≥ max(80, 93) = 93 | 正式抽样 **124**；另全量通读 **310** | 附录 B、§5.1 |
| 每类关系 | ≥15（不足全查） | prerequisite 26 / related 47 / contrast 16 / appliesTo 35 | 附录 B；§5.3–5.7 |
| 每个方向 | ≥5（不足全查） | 15 个方向 5–20 条；economics 3/3、learning 4/4 **全查** | 附录 B；方向表 §5.1 |
| 全部跨方向边 | 38 条全查 | **38/38** | §5.3、附录 B |
| 全部同对多关系 | 应为 0 | **0**（且无任何一对多边/反向双边） | §2.3 |
| 全部 legacy-related/derived | 应为 0 | **0**（310/310 editorial） | §2.3 |
| 同名/近义节点关联边 | 重点抽查 | 4 组节点、全部 **26** 条关联边；直接边 4 条 | §5.5 |
| 低度节点 | 重点抽查 | 全部 **10** 个度-1 节点及其 10 条边 | §5.6 |
| 长先修链 | 重点抽查 | 8 边/9 点最长链全部 | §5.6 |
| 随机种子记录 | 固定并记录 | 节点/边均 `20270101`；算法/清单见 §5.1、附录 A/B | §5.1 |
| contrast | 全部 16 条逐条判断易混/对比 | **16/16**，均有具体对比点；1 条属“适合对比”而非典型易混（非阻塞） | §5.4 |
| appliesTo 方向 | 方法/概念→应用场景 | **76/76** 阅读；跨方向 15/15 方向正确；未发现反置 | §5.7 |
| prerequisite | 必要性、方向、无环 | **116/116** 阅读；无环；方向均能用 note+scope 解释；1 条同名层间边可商榷（非阻塞） | §2.4、§5.6、§6 |
| related | 是否同章/同层凑数 | **102/102** 阅读；同课程 60 条均有具体机制，未发现凑数 | §5.7 |

### 5.3 全部 38 条跨方向（跨学科）边逐条判断

> 下表覆盖全部 38 条 crossDirection 边；箭头对 directed 类型为 from→to，对 related/contrast 为存储顺序（无向，语义两端等价）。边号 = `relations.json.edges` 0-based 下标；均为正式样本强制项。

| 边号 | 类型/强度 | 跨方向边（from ↔/→ to） | 检查判断 |
|---:|---|---|---|
| 126 | related/medium | 中国画、书法与传统工艺（`jext-art-chinese-art`）↔ 古诗词鉴赏（`jext-chinese-poetry-appreciation`） | 合理：诗书画印与留白意境相通 |
| 127 | related/strong | 中国画、书法与传统工艺（`jext-art-chinese-art`）↔ 文化自信与生态文明（`jext-morality-culture-ecology`） | 合理：传统艺术/工艺承载文化自信 |
| 130 | related/medium | 世界美术与设计鉴赏（`jext-art-world-art`）↔ 走向近代、资本主义制度与工业革命（`jext-history-world-2`） | 合理：文艺复兴美术与人文主义互证 |
| 134 | related/strong | 生物多样性、分类与保护（`jext-biology-biodiversity`）↔ 文化自信与生态文明（`jext-morality-culture-ecology`） | 合理：生物多样性保护与生态文明相互支撑 |
| 137 | related/strong | 生物与环境、生态系统（`jext-biology-ecosystems`）↔ 人地协调与地理实践（`jext-geography-sustainability`） | 合理：生态系统原理→人地协调/可持续 |
| 139 | related/strong | 人体营养、呼吸与循环（`jext-biology-human-nutrition-respiration`）↔ 化学与生活、材料与能源（`jext-chemistry-life-materials`） | 合理：六大营养素与消化吸收对应 |
| 142 | related/strong | 光合作用与呼吸作用（`jext-biology-photosynthesis-respiration`）↔ 碳和碳的氧化物（`jext-chemistry-carbon`） | 合理：光合/呼吸与 CO₂、碳氧平衡直接对应 |
| 148 | related/medium | 文学文化常识与名著阅读（`jext-chinese-literary-culture`）↔ 宋元明清（`jext-history-ancient-4`） | 合理：明清小说与宋元明清社会背景互证 |
| 149 | related/strong | 文学文化常识与名著阅读（`jext-chinese-literary-culture`）↔ 文化自信与生态文明（`jext-morality-culture-ecology`） | 合理：优秀传统文化是文化自信基础 |
| 150 | related/medium | 记叙文阅读（`jext-chinese-narrative-reading`）↔ 阅读理解（`jext-english-reading`） | 合理：记叙文阅读方法跨语言迁移 |
| 152 | related/medium | 写作与语言综合运用（`jext-chinese-writing`）↔ 书面表达（`jext-english-writing`） | 合理：写作谋篇/衔接/读者意识迁移 |
| 154 | related/strong | 人地协调与地理实践（`jext-geography-sustainability`）↔ 文化自信与生态文明（`jext-morality-culture-ecology`） | 合理：资源环保国策与生态文明共同内容 |
| 155 | related/medium | 世界居民、大洲与地区（`jext-geography-world-regions`）↔ 古代亚非欧文明与中古世界（`jext-history-world-1`） | 合理：古文明与区域地理分布对应 |
| 164 | related/strong | 改革开放与中国特色社会主义（`jext-history-prc-2`）↔ 富强发展与创新驱动（`jext-morality-development-innovation`） | 基本合理、措辞可商榷：note 用“历史前提”；见 N2（非阻塞） |
| 165 | related/medium | 两次世界大战、冷战与当代世界（`jext-history-world-3`）↔ 世界舞台与中国担当（`jext-morality-world-future`） | 合理：多极化/全球化与人类命运共同体衔接 |
| 167 | related/medium | 物联网、人工智能与信息社会责任（`jext-it-intelligent-systems`）↔ 跨学科实践与工程设计（`jext-science-engineering`） | 合理：物联网流程与工程设计流程对应 |
| 170 | related/medium | 密码、加密与网络安全（`jext-it-security`）↔ 法律基础与宪法（`jext-morality-law-constitution`） | 合理：网络安全/个人信息保护需法治 |
| 174 | related/strong | 生活劳动与营养烹饪（`jext-labor-daily-cooking`）↔ 健康生活方式与心理调适（`jext-pe-healthy-life`） | 合理：膳食原则在营养烹饪与健康生活中一致 |
| 191 | related/strong | 青春成长与自我认识（`jext-morality-growth`）↔ 成长型思维（`junior-learning-growth-mindset`） | 合理：自我接纳与成长型思维呼应 |
| 193 | related/strong | 生命教育与情绪管理（`jext-morality-life-emotions`）↔ 健康生活方式与心理调适（`jext-pe-healthy-life`） | 合理：作息/运动/求助与生命教育互补 |
| 198 | related/strong | 健康生活方式与心理调适（`jext-pe-healthy-life`）↔ 睡眠与记忆（`junior-learning-sleep-memory`） | 合理：睡眠作息与记忆巩固一致 |
| 203 | related/strong | 物理实验与科学探究（`jext-physics-experiments`）↔ 测量、误差与实验规范（`jext-science-measurement`） | 合理：实验与测量/误差/规范高度重合 |
| 233 | contrast/medium | 物态变化与内能（`jext-physics-thermal`）↔ 物理变化与化学变化（`junior-chemistry-physical-chemical-change`） | 合理：吸放热≠化学变化（contrast 典型易混） |
| 238 | appliesTo/medium | 人体营养、呼吸与循环（`jext-biology-human-nutrition-respiration`）→ 健康生活方式与心理调适（`jext-pe-healthy-life`） | 合理：营养/呼吸循环→运动能量与健康生活方式 |
| 240 | appliesTo/medium | 绿色植物的类群与生活（`jext-biology-plants`）→ 种植养护与手工制作（`jext-labor-planting-craft`） | 合理：萌发/吸水/蒸腾→种植养护措施 |
| 268 | appliesTo/medium | 书面表达（`jext-english-writing`）→ 成果表达、展示与反思（`jext-practice-presentation`） | 合理：写作审题/结构/衔接→成果展示讲稿 |
| 278 | appliesTo/medium | 反比例函数（`jext-math-inverse-proportion`）→ 欧姆定律与电功率（`jext-physics-ohm-power`） | 合理：反比例模型→电压一定时 I-R 反比 |
| 280 | appliesTo/medium | 一次函数（`jext-math-linear-functions`）→ 数据处理、图像与证据推理（`jext-science-data`） | 合理：一次函数线性关系/图象→实验数据 |
| 281 | appliesTo/medium | 数学建模与综合应用（`jext-math-modeling`）→ 跨学科实践与工程设计（`jext-science-engineering`） | 合理：建模变量/关系式/检验→工程设计 |
| 287 | appliesTo/medium | 统计与概率（`jext-math-statistics-probability`）→ 遗传、变异与生物进化（`jext-biology-genetics-evolution`） | 合理：概率/树状图→遗传比例推算 |
| 289 | appliesTo/medium | 统计与概率（`jext-math-statistics-probability`）→ 访谈、问卷与信息搜集（`jext-practice-research-methods`） | 合理：抽样/统计图表→问卷数据处理 |
| 290 | appliesTo/strong | 统计与概率（`jext-math-statistics-probability`）→ 风险与保险（`junior-economics-risk-insurance`） | 合理：频率估计概率→风险与保险 |
| 298 | appliesTo/medium | 光现象与透镜（`jext-physics-optics`）→ 人体排泄、神经与激素调节（`jext-biology-human-regulation`） | 合理：凸透镜成像→眼球折光/视力矫正 |
| 299 | appliesTo/medium | 物态变化与内能（`jext-physics-thermal`）→ 天气与气候（`jext-geography-weather-climate`） | 合理：物态变化→云雨雪/降水 |
| 302 | appliesTo/medium | 科学探究与问题提出（`jext-science-inquiry`）→ 光合作用与呼吸作用（`jext-biology-photosynthesis-respiration`） | 合理：单一变量/对照/重复→光合呼吸实验 |
| 303 | appliesTo/strong | 科学探究与问题提出（`jext-science-inquiry`）→ 物理实验与科学探究（`jext-physics-experiments`） | 合理：探究方法→物理实验设计与评价 |
| 304 | appliesTo/medium | 科学探究与问题提出（`jext-science-inquiry`）→ 访谈、问卷与信息搜集（`jext-practice-research-methods`） | 合理：提出问题/证据/反思→调查研究 |
| 306 | appliesTo/strong | 测量、误差与实验规范（`jext-science-measurement`）→ 化学实验、计算与探究（`jext-chemistry-experiments`） | 合理：天平量筒读数/误差→化学定量实验 |

- 38 条全部跨课程；其中 related 22、appliesTo 15、contrast 1、prerequisite 0。未发现为凑连通/凑学科覆盖而写的空泛边：每条 note 都给出共同概念、方法迁移、历史/文化互证或应用场景；`appliesTo` 15 条全部方向正确（数学、科学、物理、生物、英语等的方法/概念→其它学科或实践场景，详见 §5.7）。
- 桥接观察：38 条跨方向边覆盖 17 个方向，无方向只靠一条空泛边接入；部分方向对存在 2 条互证（生物↔化学、语文↔英语、历史↔道德与法治、物理↔科学、数学↔科学），其余方向对为单桥但 note 具体。未发现“跨学科硬造 prerequisite”（跨方向 prerequisite 为 0，避免不必要跨科先修依赖）。

### 5.4 全部 16 条 contrast 逐条判断

| 边号 | 边（无向） | 强度 | 对比点/易混点判断 |
|---:|---|---|---|
| 218 | 细胞呼吸（`biology-cellular-respiration`）↔ 光合作用（`biology-photosynthesis`） | strong | 典型易混：场所、条件、原料产物、能量变化相反 |
| 219 | 酸碱中和（`chemistry-acid-base`）↔ 盐、化肥与酸碱盐综合（`jext-chemistry-salts`） | medium | 易混：中和生成盐，但盐溶液不一定呈中性 |
| 220 | 板块运动（`earth-plate-tectonics`）↔ 水循环（`earth-water-cycle`） | medium | 可对比：内力（地球内部）vs 外力（太阳辐射/重力）；非典型易混，接受（N3 非阻塞） |
| 221 | 四季成因（`earth-seasons`）↔ 昼夜交替与时区（`junior-earth-day-night-time-zones`） | strong | 典型易混：自转→昼夜，公转+地轴倾斜→四季 |
| 222 | 中国画、书法与传统工艺（`jext-art-chinese-art`）↔ 世界美术与设计鉴赏（`jext-art-world-art`） | medium | 适合对比：线造型/留白 vs 焦点透视/明暗 |
| 223 | 议论文阅读（`jext-chinese-argumentative-reading`）↔ 说明文与非连续性文本阅读（`jext-chinese-expository-reading`） | strong | 易混：说明方法 vs 论证方法（举例/对比/比喻） |
| 224 | 议论文阅读（`jext-chinese-argumentative-reading`）↔ 记叙文阅读（`jext-chinese-narrative-reading`） | medium | 易混：议论文中记叙作论据 vs 记叙文情节形象 |
| 225 | 议论文阅读（`jext-chinese-argumentative-reading`）↔ 标点符号与修辞手法（`jext-chinese-punctuation-rhetoric`） | medium | 易混：修辞手法（比喻/对比）vs 论证方法 |
| 226 | 说明文与非连续性文本阅读（`jext-chinese-expository-reading`）↔ 记叙文阅读（`jext-chinese-narrative-reading`） | medium | 易混：说明方法 vs 描写方法 |
| 227 | 完形填空（`jext-english-cloze`）↔ 阅读理解（`jext-english-reading`） | medium | 适合对比：完形侧重语境词汇/逻辑，阅读侧重篇章理解 |
| 228 | 史前时期与夏商周（`jext-history-ancient-1`）↔ 古代亚非欧文明与中古世界（`jext-history-world-1`） | medium | 适合对比：中华文明多元一体 vs 古埃及/两河/古印度 |
| 229 | 春秋战国与秦汉（`jext-history-ancient-2`）↔ 古代亚非欧文明与中古世界（`jext-history-world-1`） | medium | 适合对比：秦朝君主集权 vs 雅典直接民主 |
| 230 | 辛亥革命与新民主主义革命（`jext-history-modern-2`）↔ 走向近代、资本主义制度与工业革命（`jext-history-world-2`） | strong | 适合对比：辛亥革命 vs 英美法资产阶级革命条件/结果 |
| 231 | 反比例函数（`jext-math-inverse-proportion`）↔ 一次函数（`jext-math-linear-functions`） | strong | 典型易混：直线 vs 双曲线；增减性/跨分支 |
| 232 | 相似三角形与锐角三角函数（`jext-math-similarity-trigonometry`）↔ 全等三角形（`junior-math-congruent-triangles`） | strong | 典型易混：全等=相似比 1；判定条件/对应书写 |
| 233 | 物态变化与内能（`jext-physics-thermal`）↔ 物理变化与化学变化（`junior-chemistry-physical-chemical-change`） | medium | 典型易混：吸放热≠化学变化 |

- 16/16 均给出可识别的混淆点或对比维度：呼吸/光合、中和/盐溶液、自转/公转、说明/论证/记叙方法、完形/阅读能力、东西方制度、反比例/一次函数、相似/全等、物态变化/化学变化等。未发现“同章任意两点写成对比”的凑数项。
- #220（板块运动↔水循环）属“内力/外力过程”的**适合对比**，不是最典型的“易混”；note 有具体能量来源依据，contrast 定义包含“适合对比辨析”，接受为非阻塞可商榷项（§6）。

### 5.5 v1 与 extension 同名/近义节点

4 组同名/近义节点的全部 26 条关联边已逐条阅读；直接跨层边如下（其余 22 条为这些节点与其它节点的边，均在正式样本强制集中）：

| 组 | v1 节点 | extension 节点 | 直接边（边号/类型/强度） | 判断 |
|---|---|---|---|---:|
| 反比例函数（同名） | `junior-math-inverse-proportion`「反比例函数」 | `jext-math-inverse-proportion`「反比例函数」 | #178 related/strong | 合理：extension scope 含 v1 的图象象限/增减性/待定系数，并延伸到交点、面积、轴对称最短路径；note 准确说明“包含+延伸”，不是重复节点凑边 |
| 天气与气候（同名） | `junior-earth-weather-climate`「天气与气候」 | `jext-geography-weather-climate`「天气与气候」 | #114 prerequisite/medium | 基本合理但可商榷：v1 为基本区别与预报判读，extension 进一步系统化气温降水分布/气候类型；extension scope 也覆盖基础定义，存在层间内容重叠；作为“基础→系统归纳”先修可接受（N1 非阻塞） |
| 勾股定理/直角三角形（近义） | `math-pythagorean`「勾股定理」 | `jext-math-pythagorean`「勾股定理与直角三角形」 | #180 related/strong | 合理：extension 补全斜边中线、特殊角、勾股数、折叠方程与分类讨论；note 与两端 scope 一致 |
| 光合作用/呼吸作用（近义） | `biology-photosynthesis`「光合作用」 | `jext-biology-photosynthesis-respiration`「光合作用与呼吸作用」 | #0 prerequisite/medium | 合理：v1 为原料/条件/产物/光能转化基础，extension 增加实验、呼吸作用、环境因素、生产应用；note 与 scope 一致 |

- 26 条关联边中，正式抽样全部覆盖（附录 B 理由列标“同名/近义节点关联边”）；未发现层间映射被机械转成边、或同义主题被重复写成多条同对边（同对多 0）。
- 下游使用提示：4 组节点标题相同/相近，建议按 `id` + `layer` 展示，避免去重合并；这属于展示层注意事项，不是图数据缺陷。

### 5.6 低度节点、最长先修链、economics/learning 全查

**（1）10 个度-1 节点及其唯一关联边（全查）：**

| 度-1 节点（ID / 标题） | 唯一关联边（边号 / 类型 / 强度） | 对端 | 判断 |
|---|---|---|---|
| `junior-chemistry-solution` 溶解与溶液 | #113 prerequisite/strong | → 水与溶液（`jext-chemistry-water-solutions`） | 合理：溶液/饱和概念→溶解度/质量分数/配制 |
| `junior-biology-blood-circulation` 血液循环 | #140 related/strong | ↔ 人体营养、呼吸与循环（`jext-biology-human-nutrition-respiration`） | 合理：循环途径/血液成分是核心 |
| `junior-tech-variable-assignment` 变量与赋值 | #169 related/strong | ↔ 变量、数据类型与顺序结构（`jext-it-programming-basics`） | 合理：赋值机制与语法互相印证 |
| `junior-math-linear-system` 二元一次方程组 | #176 related/strong | ↔ 方程与方程组（`jext-math-equations`） | 合理：二元一次方程组是方程的一类 |
| `junior-math-inverse-proportion` 反比例函数 | #178 related/strong | ↔ 反比例函数（`jext-math-inverse-proportion`） | 合理：extension 包含种子并延伸综合 |
| `math-pythagorean` 勾股定理 | #180 related/strong | ↔ 勾股定理与直角三角形（`jext-math-pythagorean`） | 合理：extension 补全中线/特殊角/勾股数/折叠 |
| `junior-physics-sound` 声音的产生与传播 | #209 related/strong | ↔ 声现象（`jext-physics-sound`） | 合理：同主题基础→声特性/噪声/应用 |
| `jext-english-dialogue` 补全对话与情景交际 | #260 appliesTo/medium | ← 情态动词与非谓语动词（`jext-english-modal-nonfinite`） | 基本合理；note 仅覆盖情态动词（N4 非阻塞） |
| `jext-labor-service-career` 服务性劳动与职业体验 | #275 appliesTo/medium | ← 家居整理与常见工具使用（`jext-labor-home-maintenance`） | 合理：收纳/清洁/分类→服务性劳动 |
| `junior-economics-advertising` 广告与消费决策 | #308 appliesTo/strong | ← 收支与预算（`junior-economics-budget`） | 合理：预算分类/记账比价→识别冲动消费 |

- 10 个度-1 节点占 169 的 5.9%；它们均有且仅有 1 条有效边，无孤立点。其中 6 条 related/strong 多为 v1 种子与 extension 同主题“基础↔深化”连接；1 条 prerequisite/strong（#113）；3 条 appliesTo（#260、#275 为 medium，#308 为 strong）语义清楚。度-1 本身是网络密度选择，不是结构缺陷；若未来希望提高可推荐性，可在不破坏“宁可不写”的前提下考虑补充少量高质量边（非必须）。

**（2）最长先修链（8 条边，9 个节点；边号 #57–#64）：**

`jext-history-ancient-1` 史前时期与夏商周 → `jext-history-ancient-2` 春秋战国与秦汉 → `jext-history-ancient-3` 三国两晋南北朝与隋唐 → `jext-history-ancient-4` 宋元明清 → `jext-history-modern-1` 列强侵略与近代化探索 → `jext-history-modern-2` 辛亥革命与新民主主义革命 → `jext-history-modern-3` 抗日战争与解放战争 → `jext-history-prc-1` 新中国成立与社会主义建设 → `jext-history-prc-2` 改革开放与中国特色社会主义。

- 8 条边均逐条阅读：按时间顺序与因果/制度继承关系组织（分封制→春秋战国变法/郡县制；秦汉统一→魏晋隋唐重建；江南开发/科举→宋元明清；闭关专制→近代侵略背景；侵略/戊戌失败/新文化→五四；长征/统一战线→全民族抗战；抗战胜利/解放战争→新中国成立；社会主义制度与建设经验→改革开放）。链上无方向倒置、无环；与同课程其它先修边组合也无环。
- 注：最长链处于历史学科内部；其它较长链在全量 DFS/Kahn 中检验，并在全量 310 条通读中检查。

**（3）economics（总 3 条）与 learning（总 4 条）全查：**

| 方向 | 边号 | 边 | 类型/强度 | 判断 |
|---|---:|---|---|---|
| economics 经济与决策 | 214 | 收支与预算（`junior-economics-budget`）↔ 风险与保险（`junior-economics-risk-insurance`） | related/strong | 合理：预算留应急/保险→完整风险管理 |
| economics 经济与决策 | 290 | 统计与概率（`jext-math-statistics-probability`）→ 风险与保险（`junior-economics-risk-insurance`） | appliesTo/strong | 合理：频率/样本估计→风险与保险（跨方向应用） |
| economics 经济与决策 | 308 | 收支与预算（`junior-economics-budget`）→ 广告与消费决策（`junior-economics-advertising`） | appliesTo/strong | 合理：预算分类/比价→识别广告制造的冲动消费 |
| learning 学习与心理 | 191 | 青春成长与自我认识（`jext-morality-growth`）↔ 成长型思维（`junior-learning-growth-mindset`） | related/strong | 合理：自我接纳/发展视角与成长型思维相通 |
| learning 学习与心理 | 198 | 健康生活方式与心理调适（`jext-pe-healthy-life`）↔ 睡眠与记忆（`junior-learning-sleep-memory`） | related/strong | 合理：规律作息/约九小时睡眠与记忆巩固一致 |
| learning 学习与心理 | 215 | 成长型思维（`junior-learning-growth-mindset`）↔ 元认知与自我检查（`junior-learning-metacognition`） | related/strong | 合理：成长型思维→元认知计划/监控/反思 |
| learning 学习与心理 | 216 | 元认知与自我检查（`junior-learning-metacognition`）↔ 睡眠与记忆（`junior-learning-sleep-memory`） | related/medium | 合理：睡眠巩固记忆与主动回忆自测相互支撑 |

- economics 3 个节点（budget、risk-insurance、advertising）由 #214、#290、#308 全部覆盖并接入主图（#290 跨方向）；learning 3 个节点（growth-mindset、metacognition、sleep-memory）由 #191、#198、#215、#216 全部覆盖；两组无孤立点，方向与类型均清楚，未发现为凑连通而硬写。
- 其余小方向：labor 6 条（样本 5）、pe 9 条（样本 5）、practice 9 条（样本 5）、art 12 条（样本 5）、science 13 条（样本 9）、it 18 条（样本 5）均达到要求；全量 310 条也已通读。

### 5.7 其它语义检查结论

- **prerequisite（116/116 阅读）：** 绝大多数为明确的知识/方法依赖或合理课程顺序（如整式→分式/方程、方程→函数、三角形全等→勾股/相似、力与运动→压强/功、细胞结构/层次→呼吸/光合、质量守恒→化学方程式、串并联规律→欧姆定律等）。跨课程 21 条按内容而非来源层定向（15 条 v1→extension、6 条 extension→v1）；例如 `jext-biology-cells-levels → biology-cellular-respiration`（线粒体结构→呼吸）、`jext-chemistry-equations-mass → jext-chemistry-acids-bases`（方程式/守恒→酸碱盐）、`jext-geography-weather-climate → jext-geography-china-terrain`（气候类型→中国气候）等均成立。未发现仅“主题相关”被写成硬先修的重大错配；可商榷的层间同名边见 #114（非阻塞）。
- **related（102/102 阅读）：** 同课程 60 条全部有具体交集或互证机制（如生物多样性↔生态系统、碳↔金属、电磁↔光学、欧姆电功率↔内能、生态系统↔微生物、青春成长↔生命教育等），不是“同章/同来源层”自动转边；跨课程 42 条中 22 条跨方向，均给出可迁移方法或共同主题（如记叙文阅读↔英语阅读、中国写作↔英语书面表达，见 §5.3）。未发现把硬先修误标 related 的明显案例；#164 的“历史前提”措辞见 N2（非阻塞）。
- **contrast（16/16 阅读）：** 见 §5.4；均有具体易混/对比依据。#220 为可商榷的“适合对比”项。
- **appliesTo（76/76 阅读）：** 全部按“方法/概念来源 → 应用场景”方向检查，未发现方向反置或把纯先修冒充应用。跨方向 15 条方向正确，例：反比例函数→欧姆定律/电功率（#278）、一次函数→科学数据（#280）、统计概率→遗传（#287）/问卷（#289）/风险保险（#290）、透镜→眼球调节（#298）、物态变化→天气气候（#299）、科学探究→光合呼吸/物理实验/问卷/工程（#302–#305）、测量→化学实验/工程设计（#306–#307）。#260、#270 为目标点较宽导致的 note 部分覆盖，非方向错误（§6）。
- **note：** 310/310 非空、长度 33–59 字、平均 43.8 字、310 条文本唯一；无空泛词、无占位/外链、无标题复述；人工逐条阅读均有可复核的理由（机制、对比点、应用方式、历史因果等），未发现敷衍空话。端点 title/scope 与 note 在必查项与全量阅读中相容；非阻塞的 5 处措辞/范围提示见 §6。
- **语义总结：** 310 条边中未发现需要删除、改类型或反转方向的错误；未发现环/凑数/空 note/重复；0 阻塞问题；5 项可商榷属编辑口径或 note 范围表述，不影响关系成立。

## 6. 问题清单与非阻塞建议

### 6.1 阻塞问题

**无（0 条）。** 未发现需要修复后才能通过的问题；没有未关闭的阻塞问题。

### 6.2 已关闭项

**无。** 首轮独立 QA 未提出阻塞修复项；第二轮最终状态同步复核亦未提出阻塞项。因此没有阻塞项的“已关闭”返修记录；首轮 QA 未修改任何图数据/文档，第二轮只更新本报告，`KNOWLEDGE-GRAPH.md` 的同步由负责人完成。

### 6.3 非阻塞建议（保留，不阻断 PASS）

| # | 边号 | 边（from ↔/→ to） | 类型/强度 | 问题/观察 | 建议 | 状态 |
|---:|---:|---|---|---|---|---|
| N1 | 114 | `junior-earth-weather-climate` 天气与气候 → `jext-geography-weather-climate` 天气与气候 | prerequisite/medium | 同名 v1→extension；extension scope 同样覆盖“天气与气候的含义及区别”，与 v1 基础内容有层间重叠；“基础→系统归纳”作为先修可成立但边界可商榷 | 保留可接受；如修订，可在 note 明示“v1 基础定义→扩展系统归纳/气候类型”，或考虑 related；不要求本轮修改 | 非阻塞 |
| N2 | 164 | `jext-history-prc-2` 改革开放与中国特色社会主义 → `jext-morality-development-innovation` 富强发展和创新驱动 | related/strong | note 用“历史前提”措辞，语义偏 prerequisite；作为跨学科 related（历史背景支撑理解）成立，强度 strong 可接受 | 保留可接受；如后续打磨，确认是否改为 prerequisite，或将 note 改为“历史背景/相互印证”以匹配 related；不要求本轮修改 | 非阻塞 |
| N3 | 220 | `earth-plate-tectonics` 板块运动 ↔ `earth-water-cycle` 水循环 | contrast/medium | 属“内力 vs 外力”的适合对比，不是最典型“易混”；note 有能量来源依据，contrast 定义包含“适合对比辨析” | 保留可接受；若严格限定“易混”，可考虑 related；不要求本轮修改 | 非阻塞 |
| N4 | 260 | `jext-english-modal-nonfinite` 情态动词与非谓语动词 → `jext-english-dialogue` 补全对话与情景交际 | appliesTo/medium | 目标点同时含情态动词与非谓语动词，note 只覆盖情态动词的请求/允许/建议/禁止用法；非谓语在对话中的用法未展开 | 可在 note 补一句非谓语（如不定式/动名词）在情景交际中的用法，或表示该边主要覆盖情态动词部分；不要求本轮修改 | 非阻塞 |
| N5 | 270 | `jext-it-algorithm-flowchart` 算法与流程图 → `jext-it-intelligent-systems` 物联网、人工智能与信息社会责任 | appliesTo/medium | 目标点含物联网/AI/信息社会责任，note 仅说明物联网“采集—判断—控制”的流程图表达；对 AI 与责任部分覆盖较窄 | 可扩展 note 到 AI 处理流程/AI 应用场景，或说明只覆盖物联网部分；不要求本轮修改 | 非阻塞 |

- 说明：N1/N2/N3 已在正式抽样中标记为“可商榷（非阻塞）”；N4 在正式样本（#260 为度-1 强制项）；N5 在正式样本之外，但已在全量 310 条通读中逐条检查。所有 5 项的关系本身成立，无错向/错配，故不构成阻塞。
- 其它非阻塞观察（非问题）：
  1. **度-1 节点 10 个（5.9%）**：均为单边叶子，覆盖与连通合格；若下游推荐/路径功能希望更丰富，可在后续版本评估补充高质量边，但不应为增加密度硬造边；
  2. **跨方向 prerequisite = 0**：跨学科关系用 related/appliesTo/contrast 表达；若下游“跨学科先修路径”查询期望 prerequisite，当前图不会提供，需产品层明确口径（不是数据错误）；
  3. **同名/近义 4 组**：见 §5.5，下游展示应按 ID/layer 区分；
  4. **校验器加固**：见 §3.3（当前数据无问题，可后续加强）；
  5. **文档状态同步（已完成）**：首轮后负责人已同步 `KNOWLEDGE-GRAPH.md` 状态行及 §5.2/§5.3/§5.4 为“独立 QA 已通过（PASS，0 阻塞问题）”；5 条非阻塞建议保留；最终状态同步复核见 §8；不修改本报告 PASS 结论。

## 7. 最终结论与遗留风险

### 7.1 最终结论

**PASS（0 阻塞问题）。**

判定依据：

1. **独立结构复核 53/53 项通过**：169 节点（35+134）、310 边、类型 116/102/16/76、强度 109/201/0、来源 310 editorial、跨课程 84、跨方向 38、同对多 0、1 个连通分量（最大 169）、孤立点 0、prerequisite 无环（DFS + Kahn 169/169）、全量覆盖、stats 11 键逐键一致、节点/标题全量回读与 20 节点随机回读全部一致；
2. **官方校验器与报告可复现且能真实拦截违规**：报告文本/数字与独立重算一致，重新生成逐字节一致；27 个违规副本全部报错，基线 PASS，同对多 warning 机制正常，30/30 测试符合预期；
3. **越界检查通过**：901 个既有文件中 900 个逐字节未变，唯一既有修改为允许的 `KNOWLEDGE-GRAPH.md`（仅状态行 + §5 追加，§1–4 未改）；新增均落在允许的 5 个路径；删除 0；无 jfine/跨学段节点/边；`relation-types.json`、8 个 v1 工作区、`extension/`、`outline/` 均 0 改动；
4. **语义复核通过**：全量 310 条逐条阅读 + 正式抽样 124 条（含全部 38 跨方向、全部 16 contrast、同名/近义、度-1、最长链、economics/learning 全查）；未发现错误边/方向倒置/环/凑数/空 note；仅 5 条非阻塞编辑建议。
5. **最终状态同步复核通过**：首轮 PASS 后负责人仅同步 `KNOWLEDGE-GRAPH.md`；与开工前原文逐行比对 §1–4 仍未被改写，数字与报告一致，5 条非阻塞建议保留；图数据、校验器、校验报告未变；`独立 QA 已通过（PASS，0 阻塞问题）` 与首轮结论一致（§8）。

本结论不依赖官方校验器的 PASS 输出替代独立重算，也不以“结构通过”替代语义审核；上述结构重算、哈希比对、篡改测试、语义通读与最终状态同步复核均为本次独立执行。最终状态同步复核后维持 **PASS（0 阻塞问题）**。

### 7.2 遗留风险与后续

- **语义口径风险：** 图的 type/strength/note 由编辑判断；本 QA 逐条通读并做重点 scope 复核，但未引入外部教材/课标逐条比对；5 条非阻塞可商榷项（§6.3）可能在后续教学评审中调整。当前无阻塞错误。
- **网络形态风险：** 10 个度-1 节点（5.9%）为单边叶子，局部路径较薄；economics（3 边）、learning（4 边）节点数/边数较少但全查且接入主图；不违反覆盖/连通要求，后续扩图时需继续避免“为稠密而造边”。
- **跨学科先修缺口（口径风险）：** 跨方向 prerequisite 为 0；跨学科关系全部由 related/appliesTo/contrast 承担。若下游需要“跨学科先修”路径，应确认采用 appliesTo 还是另立规则（非本轮缺陷）。
- **同名/近义节点展示风险：** 2 组同名 + 2 组近义 v1/extension 节点并存，下游若按标题去重可能误合并；应按 ID/layer 区分（§5.5）。
- **文档状态同步（已关闭，非阻塞）：** 首轮 QA 后负责人已同步 `KNOWLEDGE-GRAPH.md` 状态行与 §5.2/§5.3/§5.4；本 QA 只读复核确认 §1–4 仍未改写、数字一致、5 条非阻塞建议保留（§8）；首轮“待复核”记录已在本 v2 报告更新为最终状态，无残留阻塞项。
- **越界归因局限：** 仅 `junior/` 有开工哈希清单；Android 归档 junior 快照和发布/官网相关目录在本次检查时未发现 junior 图产物；但其他学段、1.9.6 发布/回填等存在并行任务（检查时点 20:14 左右），无法用单份哈希清单对 junior 之外的所有写入做作者归因或绝对零写入证明。建议负责人在最终归档/发布前按既定流程复核外部目录（§4.4）。
- **过程证明局限：** 最终 JSON 无法反证每条边的人工确认过程；可验证的是全部 editorial、无 legacy/derived、note 唯一具体且与 scope 相容、无自动映射痕迹。本报告基于数据与独立复核，不对未留痕的创作过程作超出证据的声称。
- **后续建议：** `KNOWLEDGE-GRAPH.md` 文档状态已同步（§8）；若未来修订 `relations.json`，须重新运行官方校验并请独立 QA 复核相应变更（本报告针对哈希 `2dcabd3b…4a836bf` 的 `relations.json`）；归档/发布前按 §4.4 复核外部目录。

## 8. 最终状态同步复核（第二轮，只读，2027-01-01）

- **触发与范围：** 首轮 QA 报告 PASS（0 阻塞问题）交付后，负责人仅同步更新了 `KNOWLEDGE-GRAPH.md`；本轮只读复核该同步，不修改图、节点、校验器、校验报告或 `KNOWLEDGE-GRAPH.md`，仅更新本 QA 报告；首轮 PASS 结论与 5 条非阻塞建议保持不变。
- **复核方法：** 读取当前 `KNOWLEDGE-GRAPH.md`；与开工前归档副本（SHA-256 `eee926b4…479816`，与哈希清单原始条目一致）逐行 diff；与首轮 QA 时的哈希/记录（`ebfc8dc13691e31ea3e14b8e88881ec969622783cd769441fa94379990ab2755`，101 行/8143 字节）比对；复跑 `verify.mjs`（53/53，含 `kg-diff`、`kg-numbers`、哈希清单、stats、DAG 等，输出 `verify-sync-output.txt`）；复核图数据、校验器、官方校验报告哈希未变；复查 `junior/` 文件计数与 mtime。
- **状态同步事实：**

| 项目 | 首轮 QA 时 | 最终状态同步后 |
|---|---|---|
| `KNOWLEDGE-GRAPH.md` SHA-256 | `ebfc8dc13691e31ea3e14b8e88881ec969622783cd769441fa94379990ab2755` | `6e7f4b1045c17253e15b3466cc4af8e057d667e72e43d5a2477a43d3c78211f8` |
| 行数 | 101 | 101 |
| 字节 | 8143 | 8505 |
| 状态行 | “第一阶段已落地……；独立 QA 待复核” | “第一阶段已落地……；独立 QA 已通过（PASS，0 阻塞问题）” |
| §5.2 文件清单 | QA 报告“当前待复核，完成后以该报告为准” | QA 报告“结论 **PASS（0 阻塞问题）**” |
| §5.3 校验与 QA 状态 | 独立 QA 待复核 | 独立 QA **已完成，结论 PASS（0 阻塞问题）**；保留 124 条/40.0%、38 跨方向、16 contrast、同名/近义与度-1 等说明 |
| §5.4 遗留与后续 | 第一阶段完成、待独立 QA 出具报告 | 第一阶段完成并已通过独立 QA；**5 条非阻塞编辑建议保留**（指向 `GRAPH-QA.md` §6.3）；无未关闭阻塞 |

- **仅状态/落地结果更新：** 相对开工前原文，逐行 diff 仍只有第 4 行不同 + 第 56–101 行 §5（原第 1–3、5–55 行逐行一致）；相对首轮 QA 版本，仅第 4 行与 §5.2/§5.3/§5.4 三处 QA 状态文字更新，行数仍 101；§5.1 规模与结构数字全部保持。**§1–4 仍未被改写。**
- **数字/口径一致：** §5.1 的 169、310、116/102/16/76、109/201/0、editorial 310、84/38、0、1（169）、0、无环、PASS（0 error / 0 warning）与本报告 §2 独立重算一致；§5.3 的 QA 抽样 124 条（40.0%）、38 跨方向、16 contrast、同名/近义、度-1 等与本报告 §0/§5/附录 B 一致；§5.2 QA 报告结论与本报告 §7.1 一致。未出现新增或改变的图数字。
- **5 条非阻塞建议保留：** N1 #114、N2 #164、N3 #220、N4 #260、N5 #270 在本报告 §6.3 原样保留；`KNOWLEDGE-GRAPH.md` §5.4 明确“QA 提出 5 条非阻塞编辑建议（见 `GRAPH-QA.md` §6.3）……保留”；未新增阻塞问题，未要求返修。
- **其它文件未变（只读哈希）：** `nodes.json` `06364f7a…f622f61a`、`relations.json` `2dcabd3b…4a836bf`、`relation-types.json` `0e675e48…4107ffb`、`validate-graph.mjs` `337a42c6…c1b6db`、`GRAPH-VALIDATION.md` `36269135…60460cf` 与首轮记录一致；`reports/GRAPH-QA.md` 首轮哈希 `386bea76…64d1e1` 仅因本次更新报告而变化（v2 最终哈希见交付回报）。哈希清单复核：906 文件、5 新增、1 修改（KG）、0 删除、900 既有未改；`verify.mjs` 复跑 53/53。
- **外部范围（本轮不扩权）：** 本轮只针对 `KNOWLEDGE-GRAPH.md` 同步；20:18 左右复查 Android 归档 junior 快照（901 文件、KG `eee926b4…`、graph 无本次产物）仍与首轮一致；未对外部目录重做逐文件审计，首轮 §4.4 的并行任务/归因局限仍适用。
- **结论：** 最终状态同步复核 **通过**；`KNOWLEDGE-GRAPH.md` 的 QA 状态、数字、§1–4 完整性均符合首轮报告；本报告维持 **PASS（0 阻塞问题）**，5 条非阻塞建议保留。

## 附录 A：节点随机抽样 20 个（种子 20270101）

抽样方法：169 个节点 ID 按字典序排序；`mulberry32(20270101)` + Fisher–Yates 无放回取前 20 个。源回读：v1 对照 `junior-*/bank/points/*.json` 的 `pointId/topic/sourceFile`；extension 对照 `extension/taxonomy.json` 的 `title` 与 `extension/points/<id>.md` 的 H1（全量 134/134 已核验；下表为抽中 20 个）。

| # | 节点 ID | 标题 | 层 | 方向 | 回读源与结果 |
|---:|---|---|---|---|---|
| 1 | `jext-labor-home-maintenance` | 家居整理与常见工具使用 | extension | 劳动（labor） | extension/taxonomy.json + extension/points/jext-labor-home-maintenance.md（taxonomy title/H1）；一致 |
| 2 | `jext-english-sentence-patterns` | 句子成分与基本句型 | extension | 英语（english） | extension/taxonomy.json + extension/points/jext-english-sentence-patterns.md（taxonomy title/H1）；一致 |
| 3 | `jext-morality-relationships` | 友谊、师生与家庭交往 | extension | 道德与法治（morality） | extension/taxonomy.json + extension/points/jext-morality-relationships.md（taxonomy title/H1）；一致 |
| 4 | `jext-biology-genetics-evolution` | 遗传、变异与生物进化 | extension | 生物（biology） | extension/taxonomy.json + extension/points/jext-biology-genetics-evolution.md（taxonomy title/H1）；一致 |
| 5 | `earth-moon-phases` | 月相 | v1 | 地理（geography） | junior/junior-earth/bank/points/earth-moon-phases.json（pointId/topic）；一致 |
| 6 | `jext-geography-earth-map` | 地球与地图 | extension | 地理（geography） | extension/taxonomy.json + extension/points/jext-geography-earth-map.md（taxonomy title/H1）；一致 |
| 7 | `junior-math-linear-system` | 二元一次方程组 | v1 | 数学（math） | junior/junior-math/bank/points/junior-math-linear-system.json（pointId/topic）；一致 |
| 8 | `jext-geography-sustainability` | 人地协调与地理实践 | extension | 地理（geography） | extension/taxonomy.json + extension/points/jext-geography-sustainability.md（taxonomy title/H1）；一致 |
| 9 | `physics-newton-first` | 牛顿第一定律 | v1 | 物理（physics） | junior/junior-physics/bank/points/physics-newton-first.json（pointId/topic）；一致 |
| 10 | `jext-history-prc-2` | 改革开放与中国特色社会主义 | extension | 历史（history） | extension/taxonomy.json + extension/points/jext-history-prc-2.md（taxonomy title/H1）；一致 |
| 11 | `jext-science-engineering` | 跨学科实践与工程设计 | extension | 科学（science） | extension/taxonomy.json + extension/points/jext-science-engineering.md（taxonomy title/H1）；一致 |
| 12 | `jext-history-ancient-4` | 宋元明清 | extension | 历史（history） | extension/taxonomy.json + extension/points/jext-history-ancient-4.md（taxonomy title/H1）；一致 |
| 13 | `jext-physics-mass-density` | 质量与密度 | extension | 物理（physics） | extension/taxonomy.json + extension/points/jext-physics-mass-density.md（taxonomy title/H1）；一致 |
| 14 | `jext-chemistry-matter-oxygen` | 物质的变化、空气与氧气 | extension | 化学（chemistry） | extension/taxonomy.json + extension/points/jext-chemistry-matter-oxygen.md（taxonomy title/H1）；一致 |
| 15 | `jext-history-ancient-1` | 史前时期与夏商周 | extension | 历史（history） | extension/taxonomy.json + extension/points/jext-history-ancient-1.md（taxonomy title/H1）；一致 |
| 16 | `jext-physics-optics` | 光现象与透镜 | extension | 物理（physics） | extension/taxonomy.json + extension/points/jext-physics-optics.md（taxonomy title/H1）；一致 |
| 17 | `junior-biology-heredity-dominance` | 基因的显性与隐性 | v1 | 生物（biology） | junior/junior-biology/bank/points/junior-biology-heredity-dominance.json（pointId/topic）；一致 |
| 18 | `jext-history-modern-2` | 辛亥革命与新民主主义革命 | extension | 历史（history） | extension/taxonomy.json + extension/points/jext-history-modern-2.md（taxonomy title/H1）；一致 |
| 19 | `jext-math-real-numbers` | 有理数与实数 | extension | 数学（math） | extension/taxonomy.json + extension/points/jext-math-real-numbers.md（taxonomy title/H1）；一致 |
| 20 | `jext-science-inquiry` | 科学探究与问题提出 | extension | 科学（science） | extension/taxonomy.json + extension/points/jext-science-inquiry.md（taxonomy title/H1）；一致 |

- 结论：**20/20 回读一致**；全量节点回读为 v1 35/35、extension 134/134（taxonomy 与 H1 均一致）。

## 附录 B：语义 QA 正式抽样 124 条清单

- 强制集 92 条：全部 38 条跨方向、全部 16 条 contrast、全部 26 条同名/近义节点关联边、全部 10 条度-1 节点关联边、最长链 8 条、economics 3 条、learning 4 条（按类别命中数 105，去重 92）。
- 随机补充 32 条：在强制 92 条基础上，以 `mulberry32(20270101)` 的同一 Fisher–Yates 全排列补至 120 条（+28），再按“每方向 ≥5（方向总边数 ≥5 时）”补入 #173、#212、#293、#300；最终 124 条。按类型 26/47/16/35，按方向均 ≥5 或全查（见 §5.1）。
- 下表为全部 124 条；“依据”列说明该边进入正式样本的原因（强制项或随机种子）；“QA 判断”只标注可商榷项，其余均为通过。未列入此表但已在全量通读中检查的 186 条同样纳入本报告语义结论（全量 310/310 通读）。

- 正式样本边号（0-based，共 124 条）：`0, 5, 6, 11, 17, 29, 35, 36, 44, 53, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 72, 75, 87, 98, 113, 114, 116, 117, 119, 123, 124, 125, 126, 127, 130, 134, 135, 137, 139, 140, 142, 148, 149, 150, 152, 154, 155, 157, 163, 164, 165, 167, 169, 170, 172, 173, 174, 176, 178, 179, 180, 182, 191, 193, 198, 202, 203, 209, 212, 213, 214, 215, 216, 218, 219, 220, 221, 222, 223, 224, 225, 226, 227, 228, 229, 230, 231, 232, 233, 235, 238, 239, 240, 253, 254, 257, 260, 262, 264, 268, 272, 275, 278, 280, 281, 282, 283, 284, 285, 287, 288, 289, 290, 291, 292, 293, 298, 299, 300, 302, 303, 304, 306, 308`
- 类型覆盖：prerequisite 26 / related 47 / contrast 16 / appliesTo 35
- 方向覆盖（关联边按端点计）：biology 18、geography 16、english 10、history 18、it 5、math 20、physics 9、chemistry 7、art 5、chinese 12、morality 11、science 9、labor 5、pe 5、learning 4、practice 5、economics 3
- 强制构成：强制集 92 条（去重） + 随机 32 条 = 124 条

| 边号 | 类型/强度 | 边 | 在本抽样中的依据 | QA 判断 |
|---:|---|---|---|---|
| 0 | prerequisite/medium | 光合作用（biology-photosynthesis）→ 光合作用与呼吸作用（jext-biology-photosynthesis-respiration） | 同名/近义节点关联边 | 通过 |
| 5 | prerequisite/strong | 水循环（earth-water-cycle）→ 中国河流、湖泊与自然灾害（jext-geography-china-rivers） | 随机种子 20270101 | 通过 |
| 6 | prerequisite/medium | 水循环（earth-water-cycle）→ 天气与气候（jext-geography-weather-climate） | 同名/近义节点关联边 | 通过 |
| 11 | prerequisite/medium | 细胞与生物体结构层次（jext-biology-cells-levels）→ 光合作用（biology-photosynthesis） | 同名/近义节点关联边 | 通过 |
| 17 | prerequisite/medium | 绿色植物的类群与生活（jext-biology-plants）→ 光合作用与呼吸作用（jext-biology-photosynthesis-respiration） | 同名/近义节点关联边 | 通过 |
| 29 | prerequisite/medium | 形容词、副词与介词（jext-english-adjectives-adverbs）→ 句子成分与基本句型（jext-english-sentence-patterns） | 随机种子 20270101 | 通过 |
| 35 | prerequisite/strong | 句子成分与基本句型（jext-english-sentence-patterns）→ 并列句与复合句（jext-english-complex-sentences） | 随机种子 20270101 | 通过 |
| 36 | prerequisite/medium | 句子成分与基本句型（jext-english-sentence-patterns）→ 情态动词与非谓语动词（jext-english-modal-nonfinite） | 随机种子 20270101 | 通过 |
| 44 | prerequisite/strong | 中国河流、湖泊与自然灾害（jext-geography-china-rivers）→ 中国自然资源与经济发展（jext-geography-china-resources） | 随机种子 20270101 | 通过 |
| 53 | prerequisite/medium | 陆地和海洋（jext-geography-land-sea）→ 天气与气候（jext-geography-weather-climate） | 同名/近义节点关联边 | 通过 |
| 55 | prerequisite/strong | 天气与气候（jext-geography-weather-climate）→ 中国地形、地势与气候（jext-geography-china-terrain） | 同名/近义节点关联边 | 通过 |
| 56 | prerequisite/strong | 天气与气候（jext-geography-weather-climate）→ 世界居民、大洲与地区（jext-geography-world-regions） | 同名/近义节点关联边 | 通过 |
| 57 | prerequisite/medium | 史前时期与夏商周（jext-history-ancient-1）→ 春秋战国与秦汉（jext-history-ancient-2） | 最长先修链 | 通过 |
| 58 | prerequisite/medium | 春秋战国与秦汉（jext-history-ancient-2）→ 三国两晋南北朝与隋唐（jext-history-ancient-3） | 最长先修链 | 通过 |
| 59 | prerequisite/strong | 三国两晋南北朝与隋唐（jext-history-ancient-3）→ 宋元明清（jext-history-ancient-4） | 最长先修链 | 通过 |
| 60 | prerequisite/medium | 宋元明清（jext-history-ancient-4）→ 列强侵略与近代化探索（jext-history-modern-1） | 最长先修链 | 通过 |
| 61 | prerequisite/strong | 列强侵略与近代化探索（jext-history-modern-1）→ 辛亥革命与新民主主义革命（jext-history-modern-2） | 最长先修链 | 通过 |
| 62 | prerequisite/strong | 辛亥革命与新民主主义革命（jext-history-modern-2）→ 抗日战争与解放战争（jext-history-modern-3） | 最长先修链 | 通过 |
| 63 | prerequisite/strong | 抗日战争与解放战争（jext-history-modern-3）→ 新中国成立与社会主义建设（jext-history-prc-1） | 最长先修链 | 通过 |
| 64 | prerequisite/strong | 新中国成立与社会主义建设（jext-history-prc-1）→ 改革开放与中国特色社会主义（jext-history-prc-2） | 最长先修链 | 通过 |
| 72 | prerequisite/strong | 变量、数据类型与顺序结构（jext-it-programming-basics）→ 分支、循环与程序调试（jext-it-control-structures） | 随机种子 20270101 | 通过 |
| 75 | prerequisite/medium | 方程与方程组（jext-math-equations）→ 一次函数（jext-math-linear-functions） | 随机种子 20270101 | 通过 |
| 87 | prerequisite/strong | 三角形与全等（jext-math-triangles-congruence）→ 勾股定理与直角三角形（jext-math-pythagorean） | 同名/近义节点关联边 | 通过 |
| 98 | prerequisite/strong | 力、运动和力（jext-physics-force-motion）→ 功、机械能与简单机械（jext-physics-work-energy） | 随机种子 20270101 | 通过 |
| 113 | prerequisite/strong | 溶解与溶液（junior-chemistry-solution）→ 水与溶液（jext-chemistry-water-solutions） | 度-1 节点关联边 | 通过 |
| 114 | prerequisite/medium | 天气与气候（junior-earth-weather-climate）→ 天气与气候（jext-geography-weather-climate） | 同名/近义节点关联边 | 可商榷：同名 v1→extension，先修/深化边界（非阻塞） |
| 116 | related/medium | 细胞呼吸（biology-cellular-respiration）↔ 人体营养、呼吸与循环（jext-biology-human-nutrition-respiration） | 随机种子 20270101 | 通过 |
| 117 | related/medium | 细胞呼吸（biology-cellular-respiration）↔ 光合作用与呼吸作用（jext-biology-photosynthesis-respiration） | 同名/近义节点关联边 | 通过 |
| 119 | related/medium | 原子结构（chemistry-atomic-structure）↔ 分子、原子与元素（jext-chemistry-particles-elements） | 随机种子 20270101 | 通过 |
| 123 | related/medium | 四季成因（earth-seasons）↔ 太阳系与八大行星（junior-earth-solar-system） | 随机种子 20270101 | 通过 |
| 124 | related/medium | 水循环（earth-water-cycle）↔ 天气与气候（junior-earth-weather-climate） | 同名/近义节点关联边 | 通过 |
| 125 | related/medium | 中国画、书法与传统工艺（jext-art-chinese-art）↔ 艺术表现与创意实践（jext-art-creativity） | 随机种子 20270101 | 通过 |
| 126 | related/medium | 中国画、书法与传统工艺（jext-art-chinese-art）↔ 古诗词鉴赏（jext-chinese-poetry-appreciation） | 跨方向 | 通过 |
| 127 | related/strong | 中国画、书法与传统工艺（jext-art-chinese-art）↔ 文化自信与生态文明（jext-morality-culture-ecology） | 跨方向 | 通过 |
| 130 | related/medium | 世界美术与设计鉴赏（jext-art-world-art）↔ 走向近代、资本主义制度与工业革命（jext-history-world-2） | 跨方向 | 通过 |
| 134 | related/strong | 生物多样性、分类与保护（jext-biology-biodiversity）↔ 文化自信与生态文明（jext-morality-culture-ecology） | 跨方向 | 通过 |
| 135 | related/medium | 生物与环境、生态系统（jext-biology-ecosystems）↔ 微生物、生物技术与健康生活（jext-biology-microbes-biotech） | 随机种子 20270101 | 通过 |
| 137 | related/strong | 生物与环境、生态系统（jext-biology-ecosystems）↔ 人地协调与地理实践（jext-geography-sustainability） | 跨方向 | 通过 |
| 139 | related/strong | 人体营养、呼吸与循环（jext-biology-human-nutrition-respiration）↔ 化学与生活、材料与能源（jext-chemistry-life-materials） | 跨方向 | 通过 |
| 140 | related/strong | 人体营养、呼吸与循环（jext-biology-human-nutrition-respiration）↔ 血液循环（junior-biology-blood-circulation） | 度-1 节点关联边 | 通过 |
| 142 | related/strong | 光合作用与呼吸作用（jext-biology-photosynthesis-respiration）↔ 碳和碳的氧化物（jext-chemistry-carbon） | 跨方向、同名/近义节点关联边 | 通过 |
| 148 | related/medium | 文学文化常识与名著阅读（jext-chinese-literary-culture）↔ 宋元明清（jext-history-ancient-4） | 跨方向 | 通过 |
| 149 | related/strong | 文学文化常识与名著阅读（jext-chinese-literary-culture）↔ 文化自信与生态文明（jext-morality-culture-ecology） | 跨方向 | 通过 |
| 150 | related/medium | 记叙文阅读（jext-chinese-narrative-reading）↔ 阅读理解（jext-english-reading） | 跨方向 | 通过 |
| 152 | related/medium | 写作与语言综合运用（jext-chinese-writing）↔ 书面表达（jext-english-writing） | 跨方向 | 通过 |
| 154 | related/strong | 人地协调与地理实践（jext-geography-sustainability）↔ 文化自信与生态文明（jext-morality-culture-ecology） | 跨方向 | 通过 |
| 155 | related/medium | 世界居民、大洲与地区（jext-geography-world-regions）↔ 古代亚非欧文明与中古世界（jext-history-world-1） | 跨方向 | 通过 |
| 157 | related/medium | 宋元明清（jext-history-ancient-4）↔ 走向近代、资本主义制度与工业革命（jext-history-world-2） | 随机种子 20270101 | 通过 |
| 163 | related/medium | 改革开放与中国特色社会主义（jext-history-prc-2）↔ 两次世界大战、冷战与当代世界（jext-history-world-3） | 随机种子 20270101 | 通过 |
| 164 | related/strong | 改革开放与中国特色社会主义（jext-history-prc-2）↔ 富强发展与创新驱动（jext-morality-development-innovation） | 跨方向 | 可商榷：related 的 note 用“历史前提”措辞（非阻塞） |
| 165 | related/medium | 两次世界大战、冷战与当代世界（jext-history-world-3）↔ 世界舞台与中国担当（jext-morality-world-future） | 跨方向 | 通过 |
| 167 | related/medium | 物联网、人工智能与信息社会责任（jext-it-intelligent-systems）↔ 跨学科实践与工程设计（jext-science-engineering） | 跨方向 | 通过 |
| 169 | related/strong | 变量、数据类型与顺序结构（jext-it-programming-basics）↔ 变量与赋值（junior-tech-variable-assignment） | 度-1 节点关联边 | 通过 |
| 170 | related/medium | 密码、加密与网络安全（jext-it-security）↔ 法律基础与宪法（jext-morality-law-constitution） | 跨方向 | 通过 |
| 172 | related/medium | 生活劳动与营养烹饪（jext-labor-daily-cooking）↔ 家居整理与常见工具使用（jext-labor-home-maintenance） | 随机种子 20270101 | 通过 |
| 173 | related/medium | 生活劳动与营养烹饪（jext-labor-daily-cooking）↔ 种植养护与手工制作（jext-labor-planting-craft） | 随机种子 20270101 | 通过 |
| 174 | related/strong | 生活劳动与营养烹饪（jext-labor-daily-cooking）↔ 健康生活方式与心理调适（jext-pe-healthy-life） | 跨方向 | 通过 |
| 176 | related/strong | 方程与方程组（jext-math-equations）↔ 二元一次方程组（junior-math-linear-system） | 度-1 节点关联边 | 通过 |
| 178 | related/strong | 反比例函数（jext-math-inverse-proportion）↔ 反比例函数（junior-math-inverse-proportion） | 度-1 节点关联边、同名/近义节点关联边 | 通过 |
| 179 | related/medium | 勾股定理与直角三角形（jext-math-pythagorean）↔ 图形变换与视图投影（jext-math-transformations-views） | 同名/近义节点关联边 | 通过 |
| 180 | related/strong | 勾股定理与直角三角形（jext-math-pythagorean）↔ 勾股定理（math-pythagorean） | 度-1 节点关联边、同名/近义节点关联边 | 通过 |
| 182 | related/medium | 集体生活、规则与社会秩序（jext-morality-collective-rules）↔ 青春成长与自我认识（jext-morality-growth） | 随机种子 20270101 | 通过 |
| 191 | related/strong | 青春成长与自我认识（jext-morality-growth）↔ 成长型思维（junior-learning-growth-mindset） | 跨方向、learning 全查(<5) | 通过 |
| 193 | related/strong | 生命教育与情绪管理（jext-morality-life-emotions）↔ 健康生活方式与心理调适（jext-pe-healthy-life） | 跨方向 | 通过 |
| 198 | related/strong | 健康生活方式与心理调适（jext-pe-healthy-life）↔ 睡眠与记忆（junior-learning-sleep-memory） | 跨方向、learning 全查(<5) | 通过 |
| 202 | related/medium | 电与磁、信息与能源（jext-physics-electromagnetism）↔ 能量守恒（physics-energy-conservation） | 随机种子 20270101 | 通过 |
| 203 | related/strong | 物理实验与科学探究（jext-physics-experiments）↔ 测量、误差与实验规范（jext-science-measurement） | 跨方向 | 通过 |
| 209 | related/strong | 声现象（jext-physics-sound）↔ 声音的产生与传播（junior-physics-sound） | 度-1 节点关联边 | 通过 |
| 212 | related/medium | 成果表达、展示与反思（jext-practice-presentation）↔ 选题与方案设计（jext-practice-topic-design） | 随机种子 20270101 | 通过 |
| 213 | related/medium | 科学探究与问题提出（jext-science-inquiry）↔ 测量、误差与实验规范（jext-science-measurement） | 随机种子 20270101 | 通过 |
| 214 | related/strong | 收支与预算（junior-economics-budget）↔ 风险与保险（junior-economics-risk-insurance） | economics 全查(<5) | 通过 |
| 215 | related/strong | 成长型思维（junior-learning-growth-mindset）↔ 元认知与自我检查（junior-learning-metacognition） | learning 全查(<5) | 通过 |
| 216 | related/medium | 元认知与自我检查（junior-learning-metacognition）↔ 睡眠与记忆（junior-learning-sleep-memory） | learning 全查(<5) | 通过 |
| 218 | contrast/strong | 细胞呼吸（biology-cellular-respiration）↔ 光合作用（biology-photosynthesis） | contrast 全查、同名/近义节点关联边 | 通过 |
| 219 | contrast/medium | 酸碱中和（chemistry-acid-base）↔ 盐、化肥与酸碱盐综合（jext-chemistry-salts） | contrast 全查 | 通过 |
| 220 | contrast/medium | 板块运动（earth-plate-tectonics）↔ 水循环（earth-water-cycle） | contrast 全查 | 可商榷：属“适合对比”而非典型易混（非阻塞） |
| 221 | contrast/strong | 四季成因（earth-seasons）↔ 昼夜交替与时区（junior-earth-day-night-time-zones） | contrast 全查 | 通过 |
| 222 | contrast/medium | 中国画、书法与传统工艺（jext-art-chinese-art）↔ 世界美术与设计鉴赏（jext-art-world-art） | contrast 全查 | 通过 |
| 223 | contrast/strong | 议论文阅读（jext-chinese-argumentative-reading）↔ 说明文与非连续性文本阅读（jext-chinese-expository-reading） | contrast 全查 | 通过 |
| 224 | contrast/medium | 议论文阅读（jext-chinese-argumentative-reading）↔ 记叙文阅读（jext-chinese-narrative-reading） | contrast 全查 | 通过 |
| 225 | contrast/medium | 议论文阅读（jext-chinese-argumentative-reading）↔ 标点符号与修辞手法（jext-chinese-punctuation-rhetoric） | contrast 全查 | 通过 |
| 226 | contrast/medium | 说明文与非连续性文本阅读（jext-chinese-expository-reading）↔ 记叙文阅读（jext-chinese-narrative-reading） | contrast 全查 | 通过 |
| 227 | contrast/medium | 完形填空（jext-english-cloze）↔ 阅读理解（jext-english-reading） | contrast 全查 | 通过 |
| 228 | contrast/medium | 史前时期与夏商周（jext-history-ancient-1）↔ 古代亚非欧文明与中古世界（jext-history-world-1） | contrast 全查 | 通过 |
| 229 | contrast/medium | 春秋战国与秦汉（jext-history-ancient-2）↔ 古代亚非欧文明与中古世界（jext-history-world-1） | contrast 全查 | 通过 |
| 230 | contrast/strong | 辛亥革命与新民主主义革命（jext-history-modern-2）↔ 走向近代、资本主义制度与工业革命（jext-history-world-2） | contrast 全查 | 通过 |
| 231 | contrast/strong | 反比例函数（jext-math-inverse-proportion）↔ 一次函数（jext-math-linear-functions） | contrast 全查、同名/近义节点关联边 | 通过 |
| 232 | contrast/strong | 相似三角形与锐角三角函数（jext-math-similarity-trigonometry）↔ 全等三角形（junior-math-congruent-triangles） | contrast 全查 | 通过 |
| 233 | contrast/medium | 物态变化与内能（jext-physics-thermal）↔ 物理变化与化学变化（junior-chemistry-physical-chemical-change） | 跨方向、contrast 全查 | 通过 |
| 235 | appliesTo/medium | 水循环（earth-water-cycle）→ 人地协调与地理实践（jext-geography-sustainability） | 随机种子 20270101 | 通过 |
| 238 | appliesTo/medium | 人体营养、呼吸与循环（jext-biology-human-nutrition-respiration）→ 健康生活方式与心理调适（jext-pe-healthy-life） | 跨方向 | 通过 |
| 239 | appliesTo/medium | 光合作用与呼吸作用（jext-biology-photosynthesis-respiration）→ 生物与环境、生态系统（jext-biology-ecosystems） | 同名/近义节点关联边 | 通过 |
| 240 | appliesTo/medium | 绿色植物的类群与生活（jext-biology-plants）→ 种植养护与手工制作（jext-labor-planting-craft） | 跨方向 | 通过 |
| 253 | appliesTo/medium | 古诗词鉴赏（jext-chinese-poetry-appreciation）→ 写作与语言综合运用（jext-chinese-writing） | 随机种子 20270101 | 通过 |
| 254 | appliesTo/medium | 标点符号与修辞手法（jext-chinese-punctuation-rhetoric）→ 记叙文阅读（jext-chinese-narrative-reading） | 随机种子 20270101 | 通过 |
| 257 | appliesTo/medium | 病句辨析与修改（jext-chinese-sentence）→ 写作与语言综合运用（jext-chinese-writing） | 随机种子 20270101 | 通过 |
| 260 | appliesTo/medium | 情态动词与非谓语动词（jext-english-modal-nonfinite）→ 补全对话与情景交际（jext-english-dialogue） | 度-1 节点关联边 | 可商榷：目标点含非谓语，note 仅覆盖情态动词（非阻塞） |
| 262 | appliesTo/medium | 语音、词汇与拼读（jext-english-phonetics-vocabulary）→ 书面表达（jext-english-writing） | 随机种子 20270101 | 通过 |
| 264 | appliesTo/medium | 阅读理解（jext-english-reading）→ 书面表达（jext-english-writing） | 随机种子 20270101 | 通过 |
| 268 | appliesTo/medium | 书面表达（jext-english-writing）→ 成果表达、展示与反思（jext-practice-presentation） | 跨方向 | 通过 |
| 272 | appliesTo/medium | 列表、字符串与模块化（jext-it-data-structures）→ 物联网、人工智能与信息社会责任（jext-it-intelligent-systems） | 随机种子 20270101 | 通过 |
| 275 | appliesTo/medium | 家居整理与常见工具使用（jext-labor-home-maintenance）→ 服务性劳动与职业体验（jext-labor-service-career） | 度-1 节点关联边 | 通过 |
| 278 | appliesTo/medium | 反比例函数（jext-math-inverse-proportion）→ 欧姆定律与电功率（jext-physics-ohm-power） | 跨方向、同名/近义节点关联边 | 通过 |
| 280 | appliesTo/medium | 一次函数（jext-math-linear-functions）→ 数据处理、图像与证据推理（jext-science-data） | 跨方向 | 通过 |
| 281 | appliesTo/medium | 数学建模与综合应用（jext-math-modeling）→ 跨学科实践与工程设计（jext-science-engineering） | 跨方向 | 通过 |
| 282 | appliesTo/medium | 勾股定理与直角三角形（jext-math-pythagorean）→ 圆（jext-math-circles） | 同名/近义节点关联边 | 通过 |
| 283 | appliesTo/medium | 勾股定理与直角三角形（jext-math-pythagorean）→ 一次函数（jext-math-linear-functions） | 同名/近义节点关联边 | 通过 |
| 284 | appliesTo/medium | 勾股定理与直角三角形（jext-math-pythagorean）→ 四边形（jext-math-quadrilaterals） | 同名/近义节点关联边 | 通过 |
| 285 | appliesTo/medium | 勾股定理与直角三角形（jext-math-pythagorean）→ 相似三角形与锐角三角函数（jext-math-similarity-trigonometry） | 同名/近义节点关联边 | 通过 |
| 287 | appliesTo/medium | 统计与概率（jext-math-statistics-probability）→ 遗传、变异与生物进化（jext-biology-genetics-evolution） | 跨方向 | 通过 |
| 288 | appliesTo/medium | 统计与概率（jext-math-statistics-probability）→ 数学建模与综合应用（jext-math-modeling） | 随机种子 20270101 | 通过 |
| 289 | appliesTo/medium | 统计与概率（jext-math-statistics-probability）→ 访谈、问卷与信息搜集（jext-practice-research-methods） | 跨方向 | 通过 |
| 290 | appliesTo/strong | 统计与概率（jext-math-statistics-probability）→ 风险与保险（junior-economics-risk-insurance） | 跨方向、economics 全查(<5) | 通过 |
| 291 | appliesTo/medium | 图形变换与视图投影（jext-math-transformations-views）→ 反比例函数（jext-math-inverse-proportion） | 同名/近义节点关联边 | 通过 |
| 292 | appliesTo/medium | 生命教育与情绪管理（jext-morality-life-emotions）→ 友谊、师生与家庭交往（jext-morality-relationships） | 随机种子 20270101 | 通过 |
| 293 | appliesTo/medium | 运动损伤预防与急救（jext-pe-injury-health）→ 田径与球类运动技能（jext-pe-track-ball） | 随机种子 20270101 | 通过 |
| 298 | appliesTo/medium | 光现象与透镜（jext-physics-optics）→ 人体排泄、神经与激素调节（jext-biology-human-regulation） | 跨方向 | 通过 |
| 299 | appliesTo/medium | 物态变化与内能（jext-physics-thermal）→ 天气与气候（jext-geography-weather-climate） | 跨方向、同名/近义节点关联边 | 通过 |
| 300 | appliesTo/medium | 访谈、问卷与信息搜集（jext-practice-research-methods）→ 成果表达、展示与反思（jext-practice-presentation） | 随机种子 20270101 | 通过 |
| 302 | appliesTo/medium | 科学探究与问题提出（jext-science-inquiry）→ 光合作用与呼吸作用（jext-biology-photosynthesis-respiration） | 跨方向、同名/近义节点关联边 | 通过 |
| 303 | appliesTo/strong | 科学探究与问题提出（jext-science-inquiry）→ 物理实验与科学探究（jext-physics-experiments） | 跨方向 | 通过 |
| 304 | appliesTo/medium | 科学探究与问题提出（jext-science-inquiry）→ 访谈、问卷与信息搜集（jext-practice-research-methods） | 跨方向 | 通过 |
| 306 | appliesTo/strong | 测量、误差与实验规范（jext-science-measurement）→ 化学实验、计算与探究（jext-chemistry-experiments） | 跨方向 | 通过 |
| 308 | appliesTo/strong | 收支与预算（junior-economics-budget）→ 广告与消费决策（junior-economics-advertising） | 度-1 节点关联边、economics 全查(<5) | 通过 |

## 附录 C：可复现方法与证据文件

- 临时目录：`C:\Users\67597\AppData\Local\Temp\junior-graph-qa\`
- 脚本：
  - `verify.mjs`：独立结构/哈希/节点回读/随机 20 点/stats/官方报告断言；输出 `audit-result.json`、`verify-output.txt`、最终同步复核输出 `verify-sync-output.txt`（53 项检查全部通过）；
  - `tamper-tests.mjs`：30 项校验器篡改/基线/报告重生成测试；输出 `tamper-results.json`、`tamper-output.txt`；
  - `sample.mjs`：固定种子节点/边抽样；输出 `sample-result.json`、`sample-appendix.md`；
  - `dump.mjs`：按类型/跨方向/同名节点导出可读边表，用于 310 条逐条语义阅读；
  - `external-check.mjs`：其他学段/Android 归档/外部目录范围核对；输出 `external-check.json`。
- 复现要点：
  1. 结构：`node verify.mjs`（路径常量指向本仓库 junior 与哈希清单；只读仓库）；
  2. 语义抽样：`node sample.mjs`；节点种子/边种子 `20270101`，算法 `mulberry32` + Fisher–Yates；
  3. 校验器：`node tools/validate-graph.mjs`（基线，不写报告）；篡改测试仅把临时用例传给 `--graph=<temp>/relations.json`，报告用 `--write-report --report=<temp>`，不覆盖仓库报告；
  4. 哈希：SHA-256 逐文件比对 `hash-before-junior.txt`；`KNOWLEDGE-GRAPH.md` 另与归档原始副本逐行 diff。
- 本报告 v1（首轮）写入后快照：`junior/` 906 个文件；相对 901 条清单新增 5（`graph/nodes.json`、`graph/relations.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`、`reports/GRAPH-QA.md`）、修改 1（`KNOWLEDGE-GRAPH.md`）、删除 0；900 个既有文件未变；`reports/GRAPH-QA.md` 链接目标已存在。
- 本报告 v2（最终状态同步复核）更新后最终快照：`junior/` 仍 906 个文件；新增 5、修改 1（`KNOWLEDGE-GRAPH.md`，最终哈希 `6e7f4b1045c17253e15b3466cc4af8e057d667e72e43d5a2477a43d3c78211f8`，101 行/8505 字节）、删除 0、既有未改 900/901；图数据、注册表、校验器、官方校验报告哈希与首轮一致；`verify.mjs` 复跑 53/53；首轮报告哈希 `386bea76…64d1e1`，v2 最终哈希见交付回报。

---

**独立 QA 最终结论：PASS（0 阻塞问题）。** 本报告仅代表独立 QA 的结构、越界与语义复核结论；图数据未修改。
