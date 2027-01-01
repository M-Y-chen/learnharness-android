# 知识网络校验报告（试点）

- 图文件：`graph/relations.pilot.json`
- 节点来源：`taxonomy-plan.json`
- 关系类型：`graph/relation-types.json`
- 结论：**PASS**（error 0 / warning 1）
- 节点：949 个；本图涉及节点 17 个（1.8%）；边 15 条
- 图状态：`pilot`；关系图试点：以高等数学为主，并含 1 条到概率论与数理统计的跨课程先修边；用于验证 schema，不代表 949 个考点的全量关系。

## 关系类型统计

| 类型 | 中文 | 方向 | 边数 |
|---|---|---|---:|
| `prerequisite` | 先修/前置 | directed | 11 |
| `related` | 主题相关 | undirected | 2 |
| `contrast` | 易混对比 | undirected | 1 |
| `appliesTo` | 方法/概念应用 | directed | 1 |

- 跨课程边：1 条；跨方向边：0 条；
- 同一对节点存在多种关系的对数：1 对。

## 已执行的校验

- 关系类型必须来自注册表；from/to 必须是 taxonomy 中的已知知识点；不允许自环；
- 对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；不同关系类型允许共存；
- strength/source 使用受控枚举；字段必须为白名单字段；
- 注册表中 acyclic=true 的关系做有向环检测。

## 错误

无。

## 提示

- 同一对知识点存在多种关系（允许，需确认语义）：math-calculus-07|math-calculus-09 → prerequisite+contrast

## 说明

- 本校验只验证结构、端点、方向和环，不判断每条关系在学科上是否成立；关系语义需由内容负责人/验证者审核。
- 试点图只覆盖部分高数考点与 1 条跨课程先修边，不要求覆盖 949 个考点；覆盖率不是试点 PASS 的条件。

