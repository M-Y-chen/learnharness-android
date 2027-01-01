# 大学知识网络（Knowledge Graph）方案与全量关系图

> 日期：2027-01-01（基线；持续维护自 2027-01-01 起）  
> 状态：**全量关系图基线已完成**——13 个起草组补齐，949 个考点、1530 条关系边，全部考点覆盖，整图连通；结构校验 PASS（0 error / 1 warning），独立 QA PASS。此后每日按 [maintenance/README.md](maintenance/README.md) 比对并增补高置信考点与关系边；**本文数字为 2027-01-01 基线，最新规模/增量/校验见 [maintenance/STATUS.md](maintenance/STATUS.md)**。  
> 范围：基线为大学 949 个考点；**基线阶段未改动旧 6 个 v1 工作区、`kaoyan/`、`_shared/` 或题目数据；方案本体自 2027-01-01 起按维护规范持续增补高置信考点与关系边（见 [maintenance/STATUS.md](maintenance/STATUS.md)）。**
>
> 本文说明知识点原来怎么存、为什么需要显式的关联数据结构、当前全量图的结果与使用方式。其他学段（junior / senior / vocational）的追加方案见各自目录下的 `KNOWLEDGE-GRAPH.md`。

## 0. 全量结果（2027-01-01）

| 项目 | 结果 |
|---|---:|
| 节点（考点） | 949 |
| 关系边 | 1530 |
| 有边节点 | 949 / 949（100%） |
| 关系类型 | prerequisite 1074、related 225、contrast 68、appliesTo 163 |
| 有边组 | 13 / 13 |
| 跨课程边 | 285 |
| 跨方向边 | 70 |
| 跨组边 | 65 |
| 无向连通分量 | 1（覆盖全部 949 个节点） |
| 同对多关系 | 21 对（如先修 + 易混对比，校验器列为提示） |
| 合并去重 | 2 条重复边（仅备注措辞不同，无类型/强度冲突） |

- 全量图文件：[graph/relations.json](graph/relations.json)；关系类型注册表：[graph/relation-types.json](graph/relation-types.json)。
- 数据来自 13 个组的关系草稿（`graph/drafts/group-*.json`）与已验证的高数 pilot（[graph/relations.pilot.json](graph/relations.pilot.json)，15 条边均包含在全量图中）；分派见 [graph/groups.json](graph/groups.json)。
- 每个考点至少有一条边；全图无孤立点、无未知端点、无自环、无重复 `(type, from, to)`；先修边全局无环；所有边均有 `note`、`source: editorial`，强度为 strong（805）或 medium（725）。
- 校验报告：[reports/GRAPH-VALIDATION.md](reports/GRAPH-VALIDATION.md)。校验 PASS（error 0 / warning 1）；唯一 warning 是 21 对“同一对考点存在多种关系”的提示，用于人工确认，不是结构错误。
- 独立 QA：[reports/GRAPH-QA.md](reports/GRAPH-QA.md)。PASS；独立重算全部统计/合并/覆盖/连通性，语义抽查 530 条不同边（34.6%，含全部跨组边、appliesTo、contrast 与多关系边）；第一轮 3 项修正及 metadata 口径均已复核关闭，剩余仅为非阻塞语义建议。

## 1. 原来的知识点是怎么保存的

在进行本轮关系图标注之前，知识点的权威数据分在几层，但**都没有“带类型、带方向的知识点关系边”**：

| 层 | 文件 | 实际保存内容 | 关系能力 |
|---|---|---|---|
| 共享种子目录 | `_shared/reference/seed_catalog-v3.json` | 4 学段 / 28 星系 / 128 个点；点含 `id`、`clusterId`、`title`、`summary`、`aliases`、`level`、`constellationName`、`relatedPointIds` 等 | 只有 `relatedPointIds`：无类型、双向对称、同星系；原用途是“星图”小簇，不是通用知识图谱 |
| 旧 v1 题库 | `university/uni-*/bank/points/*.json`；`university/uni-*/points/*.md` | 每点一个 JSON（题目）+ 一张 Markdown 范围卡；题干/解析/范围在文本里 | 题目 JSON 没有关系字段；范围卡正文可能提到“前置/关联”，但程序无法稳定读取 |
| 旧考研扩展包 | `university/kaoyan/taxonomy.json`；`university/kaoyan/workspaces/*/points/*.md`；`bank/points/*.json` | 工作区 → 知识点列表；点有 `title`、`scope`、`keyPoints`、`avoid`；题目按点汇总 | 只有工作区归属、点顺序和文字描述，没有点对点语义关系 |
| 大学重构方案 | `university/restructure/taxonomy-plan.json` | 方向 → 课程 → 教材章 → 考点；考点含 `id`、`title`、`scope`、`keyPoints`、`sourcePointIds`、`sourceQuestionIds`、`mappingNote` | `sourcePointIds` / `sourceQuestionIds` 是“旧→新迁移来源”，不是知识点之间的概念关系；仍不含关系边 |

本轮新增的是**独立的知识网络层**（`graph/relations.json`）；它与上述基础数据分开存储，不改变原有文件。

### 1.1 现有 `relatedPointIds` 能做什么、不能做什么

- `seed_catalog-v3.json` 的 128 个点中，96 个点有 `relatedPointIds`；124 条记录折合 62 对无向关联（每条边两端各记一次）。
- 这些关联全部是**双向对称**、**同星系**、没有关系类型，也没有方向；它的约束来自星图规则：每点最多 2 个关联对象、连通分量 2–3 点、只在同星系内连接（见 `_shared/reference/SEED-CONTENT-v3.md`“星图关联”一节）。
- 它表达的是“适合在星图上放在一起的点”，不能区分“前置知识”“易混对比”“方法应用到场景”“跨课程依赖”。它只覆盖旧星图点，**不覆盖新方案的 949 个考点**。

### 1.2 结论

仅靠“同课程/同章、数组顺序、`scope`/`keyPoints` 自然语言、旧 `relatedPointIds`”，不能支撑一个可计算的知识网络。因此新增了独立、显式、可校验的**关系边数据结构**；模型可以参与离线起草，但读取、查询、排序、校验都不依赖大模型理解文字。

## 2. 数据结构：树 + 图，分层保存

保留现有层级树（方向 → 课程 → 章 → 考点）作为**节点的权威来源**；另加一层关系图，只保存**点对点的边**。两者职责分开：

```text
taxonomy-plan.json（节点与层级，树）
    └─ 提供 pointId、title、courseId、chapterNo 等

graph/relation-types.json（关系类型注册表）
graph/relations.json（边，唯一权威副本）
    └─ 通过 from / to 引用 pointId；可跨课程、跨方向

由程序生成的派生视图（不作为权威数据）
    ├─ 每个考点的“前置/后续/关联/对比/应用”列表
    └─ 前端星图、学习路径、错题关联、推荐
```

为什么不把边塞进每个考点的 JSON：边是成对的，而且可以跨课程；写进两端会产生两份数据，容易不一致。统一边文件只有一个权威副本，便于全量校验、改类型和生成各种视图。

## 3. 关系类型（4 类，已全量使用）

全部登记在 [graph/relation-types.json](graph/relation-types.json)，脚本不能使用未登记的类型。

| type | 中文 | 方向 | 语义 | 例子 |
|---|---|---|---|---|
| `prerequisite` | 先修/前置 | 有向 | `from` 是学 `to` 前应掌握的基础；全体必须无环 | `math-calculus-01 → math-calculus-02`（极限概念 → 极限计算） |
| `related` | 主题相关 | 无向 | 主题、方法或应用相关，适合一起复习；不表示硬性先后 | `math-calculus-05 ↔ math-calculus-06`（数列极限方法 ↔ 存在性证明） |
| `contrast` | 易混对比 | 无向 | 容易混淆、适合对比辨析；用于错因/辨析 | `math-calculus-07 ↔ math-calculus-09`（连续 ↔ 可导/可微） |
| `appliesTo` | 方法/概念应用 | 有向 | `from` 的方法/定理/概念用于解决 `to` 的问题 | `math-calculus-03 → math-calculus-13`（未定式方法 → 积分型极限） |

- 同一对知识点允许不同关系类型共存：全量图中有 21 对这样的节点，例如 `07 ↔ 09` 既是“先修”（07 是 09 的基础），也是“易混对比”（连续 vs 可导）。校验器将“同对多关系”作为 warning 提示，供人工确认。
- 关系类型表可扩展；新增类型需同时更新注册表、校验器和查询代码，不靠自由文本约定。
- 旧 `relatedPointIds` 不直接复用为新的边字段：它是星图契约数据，修改语义可能影响现有星图。若要导入旧关联，应在新图中转成 `related` 边，并在旧点拆分映射后人工确认目标点。

## 4. 边文件的字段与约束

全量图：[graph/relations.json](graph/relations.json)；早期 15 条高数试点保留在 [graph/relations.pilot.json](graph/relations.pilot.json)，其边均包含在全量图中。全量图顶层：

```json
{
  "schemaVersion": "1.0",
  "generatedAt": "2027-01-01",
  "status": "full",
  "nodeSource": "../taxonomy-plan.json",
  "relationTypes": "relation-types.json",
  "stats": { "...": "统计摘要" },
  "edges": []
}
```

一条边：

```json
{
  "from": "math-calculus-01",
  "to": "math-calculus-02",
  "type": "prerequisite",
  "strength": "strong",
  "source": "editorial",
  "note": "极限的概念与性质是极限计算的基础。"
}
```

| 字段 | 必填 | 说明 |
|---|---|---|
| `from` | 是 | 起点 `pointId`，必须是 taxonomy 中存在的考点 |
| `to` | 是 | 终点 `pointId`，必须是已知考点，且不能等于 `from` |
| `type` | 是 | 必须来自关系类型注册表 |
| `strength` | 否 | `strong` / `medium` / `weak`；用于排序和展示，不用自由数值 |
| `source` | 否 | `editorial`（人工标注）/ `legacy-related`（旧 relatedPointIds 导入）/ `derived`（脚本派生） |
| `note` | 否 | 给人和审核者看的简短理由；计算不依赖它，语义由 `type` 决定 |

- **边的唯一键**：`(type, from, to)`；对称关系必须按 `from < to` 的字典序保存。不同 `type` 的同一对节点允许共存。
- **节点不重复存**：节点的标题、课程、章节从 `taxonomy-plan.json` 读取；边文件只引用 ID。图中不写课程/章的“包含边”，层级关系直接由 taxonomy 读取。
- **跨课程/跨方向**：全量图含 285 条跨课程边、70 条跨方向边；查询时可从节点元数据知道端点的课程/章节。
- **可扩展**：`source` 可记录来源批次；若图继续增大，边文件可改用 JSONL，但需固定字段与校验规则。

## 5. 不使用大模型也能查询

读取方只需按字段过滤；不需要理解 `scope` 的文字，也不需要调用模型。例如查 `math-calculus-07`：

```js
const g = JSON.parse(fs.readFileSync("graph/relations.json", "utf8"));
const id = "math-calculus-07";
const prereqs = g.edges.filter(e => e.type === "prerequisite" && e.to === id).map(e => e.from);
const dependents = g.edges.filter(e => e.type === "prerequisite" && e.from === id).map(e => e.to);
const contrasts = g.edges.filter(e => e.type === "contrast" && (e.from === id || e.to === id))
  .map(e => (e.from === id ? e.to : e.from));
```

在全量图上，这段逻辑得到：

- 先修：`math-calculus-01`
- 后续依赖：`math-calculus-08`、`math-calculus-09`
- 易混对比：`math-calculus-09`

这些结果是确定的、可缓存、可建索引、可导入 SQL/图数据库，也可以直接用于“先学什么”“这个点还和什么有关”的界面；模型的角色只限于离线帮助起草边的候选，不参与运行时解释。

## 6. 校验与结果

校验器：[tools/validate-graph.mjs](tools/validate-graph.mjs)。合并器：[tools/build-full-graph.mjs](tools/build-full-graph.mjs)。

```powershell
# 全量校验（默认读取 graph/relations.json，写入 reports/GRAPH-VALIDATION.md）
node restructure/tools/validate-graph.mjs --write-report

# 分组草稿自检（作者阶段使用，A 组自动含 pilot）
node restructure/tools/check-graph-draft.mjs --group=A
```

已校验：

- `type` 必须来自注册表；`from`/`to` 必须存在；不允许自环；
- 对称关系按 `from < to` 唯一存储；同类型重复边报错；不同关系类型允许共存；
- `strength` / `source` 使用受控枚举；未知字段报错；
- `prerequisite` 按有向图检查无环；跨课程边不报错；
- 全量图要求 949 个节点全部至少出现一次；合并器另检查每组覆盖、整图连通与去重。

全量结果（2027-01-01）：**PASS，error 0 / warning 1**；涉及 949/949 个节点，1530 条边；跨课程 285、跨方向 70、跨组 65；整图 1 个连通分量。唯一 warning 为 21 对“同对多关系”的提示，详见 [reports/GRAPH-VALIDATION.md](reports/GRAPH-VALIDATION.md)。早期试点报告保留于 [reports/GRAPH-PILOT-VALIDATION.md](reports/GRAPH-PILOT-VALIDATION.md)。

校验只保证结构、端点、方向、环、覆盖和一致性，不替代逐条学科审核；各边理由由原起草组在 `note` 中说明。独立 QA 报告见 [reports/GRAPH-QA.md](reports/GRAPH-QA.md)：结构/合并/覆盖全量独立重算，语义抽查 530 条边；第一轮发现的 1 条语义不匹配边已删除，其余问题已关闭或列为非阻塞建议。

## 7. 边界与后续

- 全量关系图已完成；**没有修改旧题库、旧 6 个 v1 工作区、`kaoyan/`、`_shared/` 或 949 点方案本体**。
- 13 组关系草稿和分组自检结果保留在 `graph/drafts/` 与 [graph/DRAFTING-GUIDE.md](graph/DRAFTING-GUIDE.md)，用于追溯，不是第二份权威数据。
- 后续可基于 `relations.json` 生成各考点范围卡的“前置/后续/关联/易混/应用”区块、学习路径、错题关联和推荐；这些派生视图应按需生成，不反向修改边文件。
- 如需新增关系类型（例如上位/下位），须先审批并同步更新注册表、校验器和查询代码。
- 其他学段（junior / senior / vocational）已追加同版方案与 `graph/relation-types.json`；其节点范围和未完成项见各学段 `KNOWLEDGE-GRAPH.md`。旧 `relatedPointIds` 只在需要时作为种子导入，不能直接替代新图。
