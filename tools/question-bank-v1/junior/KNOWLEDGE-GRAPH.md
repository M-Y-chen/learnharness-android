# 初中知识网络（网状关联）方案 · 追加

> 日期：2027-01-01  
> 状态：**第一阶段已落地（169 个有题锚点 / 310 条关系边 / 结构校验 PASS）；独立 QA 已通过（PASS，0 阻塞问题）**。节点清单、关系边、校验器、校验报告与独立 QA 报告见 `graph/`、`tools/`、`reports/`；不修改 v1、`extension/`、`outline/` 的题库、范围卡或验证结论。

## 1. 当前初中知识点的保存方式

初中部分目前有三层知识点：

| 层 | 文件/目录 | 节点数 | 节点 ID 形式 | 是否带静态题 |
|---|---|---:|---|---|
| v1 种子 | `junior-*/bank/points/*.json` 与 `points/` | 35 | 原种子 ID，如 `junior-math-*`、`math-*` | 是（每点 3 题） |
| 全科扩展 | `extension/bank/points/*.json`、`extension/taxonomy.json` | 134 | `jext-*` | 是（每点 5 题） |
| 细化重点卡 | `outline/fine-points.json` | 1004 | `jfine-*`，每项带 `anchorId` 指向一个 `jext-*` 锚点 | 否（重点卡，运行时生成讲解/练习） |

与“知识网络”有关的数据现状：

- v1 的 35 个点中，28 个点在共享 `seed_catalog-v3.json` 里有 `relatedPointIds`，共 36 条记录（折合 18 对双向关联）。它是星图用的**无类型、同星系、双向对称**关联，不是先修/对比/应用语义边。
- `extension/` 的 134 个 `jext-*` 锚点有 `scope`、`keyPoints` 等文字范围，但**没有点对点的类型化关系**。
- `outline/` 的 1004 个 `jfine-*` 细点通过 `anchorId` 挂在锚点下；这是“锚点 → 细点”的层级/细化关系，不是知识点之间的先修或相关关系。
- 现有 v1/extension/outline 的题目 JSON 不保存关系边；范围卡正文可能提到“前置/关联”，但程序无法稳定读取。

**结论**：初中目前也是“树 + 文本 + 旧星图无类型关联”，没有可计算的完整知识网络。

## 2. 采用的网络方案

沿用大学方案的四类关系，机器可读注册表已追加到本目录：[graph/relation-types.json](graph/relation-types.json)。

| type | 中文 | 方向 | 说明 |
|---|---|---|---|
| `prerequisite` | 先修/前置 | 有向、必须无环 | 先学 from，再学 to |
| `related` | 主题相关 | 无向 | 适合横向联系/一起复习 |
| `contrast` | 易混对比 | 无向 | 适合辨析、错因关联 |
| `appliesTo` | 方法/概念应用 | 有向 | from 的方法/概念用于 to |

数据组织与原大学方案一致：

- **节点**：从既有知识点数据读取，不重复保存标题/范围；
- **边**：单独存 `graph/relations.json`（尚未创建），只引用节点 ID；一个权威副本，不写进两端；
- **层级**：v1 工作区、`jext` 分类/锚点、`jfine` 细点的层级继续由原有数据表达；本方案的四类边只表达知识点之间的语义关系。
- **旧 `relatedPointIds`**：保留原星图用途，不改语义；若要导入，转成新图中的 `related` 边并在锚点层面人工确认。

完整 schema、字段、校验规则和查询方式见 [大学知识网络方案](../university/restructure/KNOWLEDGE-GRAPH.md)。

## 3. 建议的落地顺序

1. **第一阶段：169 个有题锚点**（35 个 v1 + 134 个 `jext-*`）。先在这 169 个节点间补关系：每个节点至少 1 条边；`prerequisite` 覆盖各学科学习顺序；补少量跨学科 `related`/`contrast`/`appliesTo`；先修无环。
2. **第二阶段：1004 个 `jfine-*` 细点**。细点先保留 `anchorId` 层级。若需要把细点纳入网络，应先确认是继续用 `anchorId` 表达上下位关系，还是另行批准 `partOf`/`refines` 类型；**不要把上下位层级硬写成 `prerequisite`**。
3. **验证**：沿用“节点存在、类型白名单、对称边唯一、先修无环、全节点覆盖”的规则；编写初中版校验器后再写 `relations.json`，不要直接复制大学边数据。

## 4. 本阶段边界

- 本目录只追加了方案文档与 [graph/relation-types.json](graph/relation-types.json)（四个关系类型的机器可读定义）；**没有生成初中版 `relations.json`，没有改动既有题目、范围卡或验证报告**。
- 待大学版全量关系与校验通过后，可按同一流程推进初中；若需先做单科试点，建议从数学/物理/化学等依赖关系较明确的学科开始。

## 5. 第一阶段落地结果（2027-01-01）

> 本节记录第一阶段落地后的实际状态；§1–4 为追加方案时的原始说明（其中“尚未生成 relations.json”等表述以本节为准）。方案正文未改动。

### 5.1 规模与结构

| 项目 | 结果 |
|---|---:|
| 节点 | 169（35 个 v1 种子 + 134 个 `jext-*` 扩展锚点） |
| 关系边 | 310 |
| 类型分布 | prerequisite 116 / related 102 / contrast 16 / appliesTo 76 |
| 强度分布 | strong 109 / medium 201 / weak 0 |
| 来源分布 | editorial 310（无 legacy-related / derived） |
| 跨课程边 | 84 |
| 跨方向（跨学科）边 | 38 |
| 同对多关系 | 0 对 |
| 无向连通分量 | 1（最大 169） |
| 孤立点 | 0 |
| prerequisite 环 | 无 |
| 结构校验 | PASS（0 error / 0 warning） |

- 节点分组：`direction` 为 17 个学科/领域（15 个扩展学科 + v1 的“经济与决策”“学习与心理”；v1 天文与地球归入地理，v1 计算机与逻辑归入信息科技）；`course` 为来源层（v1 种子 / 全科扩展）；`chapter` 为占位来源章。分组只用于统计，不改节点 ID/标题。
- 节点 ID/标题逐字取自 `junior-*/bank/points/*.json` 的 `pointId/topic` 与 `extension/taxonomy.json` 的 `categories[].points[]`；`nodes.json` 的 `sourceFile` 指向这些只读源，校验器逐节点回读比对。
- 本阶段**不纳入** 1,004 个 `jfine-*` 细点；它们继续通过 `anchorId` 表达与 `jext-*` 锚点的层级关系，不作 `nodes.json` 节点或边端点。
- 四类边只表达知识点之间的语义关系；未把 `v1Links`、`relatedPointIds`、`anchorId`、同分类/同来源层直接当作语义边；边均来自逐条编辑判断，未复制大学边，不跨学段。
- 每条边均有 `from/to/type/strength/source/note` 六字段；`note` 说明关系机制/依据（非空、非占位、非复述标题），便于学科老师复核。`related`/`contrast` 均按 `from < to` 唯一存储；同一对节点只保留一种主要关系。

### 5.2 文件清单

- [graph/nodes.json](graph/nodes.json)：169 个节点只读清单（17 个方向、来源层、sourceFile）。
- [graph/relations.json](graph/relations.json)：310 条边的唯一权威副本，`stats` 与实测一致。
- [tools/validate-graph.mjs](tools/validate-graph.mjs)：初中版校验器（`node tools/validate-graph.mjs --write-report`）。
- [reports/GRAPH-VALIDATION.md](reports/GRAPH-VALIDATION.md)：结构校验报告（PASS，0 error / 0 warning）。
- [reports/GRAPH-QA.md](reports/GRAPH-QA.md)：独立 QA 报告（由未参与标注的独立 QA 撰写；结论 **PASS（0 阻塞问题）**）。
- 既有节点源、题目、范围卡、`extension/`、`outline/`、v1 工作区均未因本阶段改动；开工前哈希清单为 `F:\Study\qingxue-work\1.9.6\hash-before-junior.txt`。

### 5.3 校验与 QA 状态

- 全量校验：169/169 节点覆盖、310 条边、无孤立点、整图 1 个连通分量、`prerequisite` 无环、无自环/重复/未知类型/未知字段/格式不符；`stats` 重算一致；PASS（error 0 / warning 0）。
- 独立 QA：**已完成，结论 PASS（0 阻塞问题）**。QA 未参与标注/合并/校验器编写，独立重算全部结构、核对越界与哈希、全量通读 310 条边并正式抽样 124 条（40.0%，含全部 38 条跨方向边、全部 16 条 contrast、全部同名/近义节点关联边与度-1 节点边）；报告与抽样清单见 [reports/GRAPH-QA.md](reports/GRAPH-QA.md)。

### 5.4 遗留与后续

- **第一阶段已完成并已通过独立 QA（PASS，0 阻塞问题）**。QA 提出 5 条非阻塞编辑建议（见 `GRAPH-QA.md` §6.3），不改变边类型/方向的成立性，保留供后续运营确认；无未关闭阻塞问题。
- **第二阶段**：1,004 个 `jfine-*` 细点尚未纳入关系图；需先确定继续使用 `anchorId` 层级还是申请 `partOf`/`refines` 等新类型。
- 若后续运营中发现某条边类型/强度可商榷，按“同对单类型”原则调整并在校验/QA 记录中说明；不为增加密度或连通硬造边。
