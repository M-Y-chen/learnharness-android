# 大学知识网络全量标注指南（给 13 个起草组）

> 目标：在已批准的 4 类关系下，为 949 个考点补齐知识网络边；只写本组草稿，不改其他文件。  
> 先读：`restructure/graph/relation-types.json`、`restructure/KNOWLEDGE-GRAPH.md`、`restructure/taxonomy-plan.json`、`restructure/graph/relations.pilot.json`。

## 1. 分组与输出

每组只写自己的文件（见 `graph/groups.json`）：

- A 数学 → `graph/drafts/group-a-math.json`
- B1 计算机科学 → `graph/drafts/group-b1-cs.json`
- B2 电子信息 → `graph/drafts/group-b2-ee.json`
- C1 经济学、金融学 → `graph/drafts/group-c1-economics-finance.json`
- C2 会计与财务管理、管理学 → `graph/drafts/group-c2-accounting-management.json`
- D1 心理学 → `graph/drafts/group-d1-psychology.json`
- D2 教育学 → `graph/drafts/group-d2-education.json`
- E1 法学 → `graph/drafts/group-e1-law.json`
- E2 生物学 → `graph/drafts/group-e2-biology.json`
- F 临床医学 → `graph/drafts/group-f-medicine.json`
- G 英语、机械工程 → `graph/drafts/group-g-english-mechanical.json`
- H1 思想政治理论 → `graph/drafts/group-h1-politics.json`
- H2 材料与化学 → `graph/drafts/group-h2-materials.json`

输出格式（UTF-8 JSON，2 空格缩进）：

```json
{
  "groupId": "B2",
  "label": "电子信息",
  "edges": [
    {
      "from": "ee-circuit-analysis-01",
      "to": "ee-circuit-analysis-02",
      "type": "prerequisite",
      "strength": "strong",
      "source": "editorial",
      "note": "电路模型与基本定律是等效变换和电路分析的基础。"
    }
  ],
  "notes": ["可选：跨组边来源/待决说明"]
}
```

## 2. 覆盖与数量要求

1. **全组考点覆盖**：本组负责的每一个考点都必须在最终草稿（A 组含已保留的 pilot 15 条边）中至少出现一次。优先在本组课程内形成先修/后续链，再用跨组边补强；不允许留下孤立考点。
2. **总边数**：合并 pilot 后，本组边数不少于本组考点数（A 组 47、B1 80、B2 71、C1 66、C2 72、D1 70、D2 62、E1 71、E2 105、F 83、G 68、H1 65、H2 89）。建议为点数的 1.0–1.6 倍；超过 2 倍时请说明理由。
3. **跨组边**：每组至少提供 1 条、建议 2–5 条高置信度的跨组/跨方向边；可指向 949 个考点中的任何点。不要为凑数建立空泛关系。
4. **A 组特别说明**：`graph/relations.pilot.json` 的 15 条边已经通过校验并会保留。A 组草稿**不必重复**这 15 条；请补齐其余数学考点关系，并可将已有边继续扩展。最终合并后仍需满足全组 47 个考点有边、总边数 ≥47。

## 3. 关系类型（只用这 4 种）

- `prerequisite`：有向，且 `from` 是先修/基础、`to` 是后续；**不得形成环**。
- `appliesTo`：有向，`from` 的方法/概念用于解决 `to` 的问题；不替代先修。
- `related`：无向、对称、同主题；存储时 `from < to`（按字符串字典序）。
- `contrast`：无向、对称、易混/适合对比辨析；存储时 `from < to`。

不要使用其他类型。先修边应占主要部分，应用边用于章节/课程之间的方法迁移，相关/对比边控制在有意义、可解释的范围内。允许同一对考点有不同类型（例如先修 + 易混对比），但要在 note 里说明理由。

## 4. 端点与字段规则

- `from` / `to` 必须存在于 `taxonomy-plan.json` 的 `pointId` 中；全部使用现有 ID，不改写、不新建 ID。
- 每条边可带 `strength`（strong/medium/weak）、`source`（editorial/legacy-related/derived）、`note`（简短理由，建议写）；只有 `from`、`to`、`type` 是必填。
- 不允许自环；同一 `(type, from, to)` 不重复；未知字段会被校验器报错。
- 无向关系（related、contrast）必须按 `from < to` 存储；有向关系不要倒置语义。
- 先修边要尊重真实学习顺序；不能为了覆盖而编造依赖（如把“相关”硬写成“先修”）。
- 跨组边要确认目标考点确实在自己的课程里用到/依赖；优先选数学/统计→工程、数学/统计→经济金融、化学→材料/生物、生物→医学、心理学↔教育学、经济学↔会计/管理、政治↔法学等真实交叉。

## 5. 自检

写完后运行：

```powershell
node restructure/tools/check-graph-draft.mjs --group=A
# 或 --group=B2 等
```

该检查会输出：本组覆盖考点数、未覆盖考点、边数与类型统计、跨组边数、重复边/未知端点/自环/对称方向/先修环错误。把错误修到 0，并尽量让未覆盖考点为 0。  

同时请确认：JSON 可解析、field 只有 from/to/type/strength/source/note、所有边均有 `note`；不要修改 `relations.pilot.json`、`relation-types.json`、`groups.json`、taxonomy 或其他组草稿；不要运行 build/迁移脚本。完成后 complete 任务并回报：新增边数（按类型）、pilot 之外覆盖的数学考点数（A 组）、未覆盖考点、跨组边、待决问题。
