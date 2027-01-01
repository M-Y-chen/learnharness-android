# 知识网络校验报告

- 图文件：`graph/relations.json`
- 节点来源：`taxonomy-plan.json`
- 关系类型：`graph/relation-types.json`
- 结论：**PASS**（error 0 / warning 1）
- 节点：949 个；本图涉及节点 949 个（100.0%）；边 1530 条
- 未覆盖节点：0 个
- 图状态：`full`；大学知识网络全量关系图：以 949 个考点为节点，按 prerequisite/related/contrast/appliesTo 四类关系标注；由高数 pilot 与 13 个分组草稿合并去重，并按维护规范持续增补。

## 关系类型统计

| 类型 | 中文 | 方向 | 边数 |
|---|---|---|---:|
| `prerequisite` | 先修/前置 | directed | 1074 |
| `related` | 主题相关 | undirected | 225 |
| `contrast` | 易混对比 | undirected | 68 |
| `appliesTo` | 方法/概念应用 | directed | 163 |

- 跨课程边：285 条；跨方向边：70 条；
- 同一对节点存在多种关系的对数：21 对。
- 无向连通分量：1 个（最大分量 949 个节点）。

## 已执行的校验

- 关系类型必须来自注册表；from/to 必须是 taxonomy 中的已知知识点；不允许自环；
- 对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；不同关系类型允许共存；
- strength/source 使用受控枚举；字段必须为白名单字段；
- 注册表中 acyclic=true 的关系做有向环检测。
- 全量图要求 949 个节点全部至少出现一次，且整体为 1 个无向连通分量。

## 错误

无。

## 提示

- 同一对知识点存在多种关系（允许，需确认语义；共 21 对）：biology-immunology-13|medicine-pathology-05 → prerequisite+related；econ-macroeconomics-05|econ-macroeconomics-06 → prerequisite+contrast；econ-microeconomics-04|econ-microeconomics-05 → prerequisite+contrast；ee-analog-circuits-04|ee-analog-circuits-05 → prerequisite+contrast；ee-circuit-analysis-04|ee-circuit-analysis-08 → prerequisite+contrast；ee-communication-04|ee-communication-05 → prerequisite+contrast；english-05|english-07 → prerequisite+contrast；finance-corporate-06|finance-corporate-08 → prerequisite+contrast；law-constitution-09|law-constitution-10 → prerequisite+contrast；law-criminal-07|law-criminal-08 → prerequisite+contrast；law-criminal-12|law-criminal-13 → prerequisite+contrast；law-jurisprudence-03|law-jurisprudence-04 → prerequisite+related；law-jurisprudence-05|law-jurisprudence-11 → prerequisite+appliesTo；law-legal-history-03|law-legal-history-04 → prerequisite+contrast；materials-organic-chemistry-08|materials-organic-chemistry-09 → prerequisite+contrast；biology-biochemistry-01|materials-organic-chemistry-13 → prerequisite+related；math-calculus-07|math-calculus-09 → prerequisite+contrast；mechanical-theory-of-machines-10|mechanical-theory-of-machines-11 → prerequisite+contrast；medicine-biochemistry-04|medicine-biochemistry-05 → prerequisite+contrast；medicine-pathology-01|medicine-pathology-02 → prerequisite+contrast；law-legal-history-13|law-legal-history-14 → appliesTo+related

## 说明

- 本校验只验证结构、端点、方向和环，不判断每条关系在学科上是否成立；关系语义需由内容负责人/验证者审核。
- 全量图做结构、端点、方向、无环、全节点覆盖与整体连通校验；分组覆盖、跨组连接和关系语义由合并脚本、内容负责人和独立 QA 进一步检查。

