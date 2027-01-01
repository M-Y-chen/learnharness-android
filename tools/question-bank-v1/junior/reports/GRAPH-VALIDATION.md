# 初中知识网络校验报告

- 图文件：`graph/relations.json`
- 节点来源：`graph/nodes.json`
- 关系类型：`graph/relation-types.json`
- 结论：**PASS**（error 0 / warning 0）
- 节点：169 个（v1 35 + extension 134）；本图涉及节点 169 个（100.0%）；边 310 条
- 未覆盖节点：0 个
- 图状态：`full`；初中知识网络第一阶段关系图：以 169 个有题锚点为节点，按 prerequisite/related/contrast/appliesTo 四类关系标注；覆盖 35 个 v1 种子点与 134 个 jext-* 扩展锚点。

## 关系类型统计

| 类型 | 中文 | 方向 | 边数 |
|---|---|---|---:|
| `prerequisite` | 先修/前置 | directed | 116 |
| `related` | 主题相关 | undirected | 102 |
| `contrast` | 易混对比 | undirected | 16 |
| `appliesTo` | 方法/概念应用 | directed | 76 |

## 强度、来源与结构

| 指标 | 数值 |
|---|---:|
| strong | 109 |
| medium | 201 |
| weak | 0 |
| editorial | 310 |
| legacy-related | 0 |
| derived | 0 |
| 跨课程边 | 84 |
| 跨方向（跨学科）边 | 38 |
| 无向连通分量 | 1（最大分量 169/169） |
| 同对多关系 | 0 对 |

## 已执行的校验

- 顶层字段白名单、schema/status/nodeSource/relationTypes 固定值；
- 节点清单：169 个节点、ID 唯一、layer 合法、sourceFile 存在、ID/标题与现有源逐字一致、无 `jfine-*` 等本阶段禁止前缀；v1 35 + extension 134；
- 边字段白名单六字段齐全；type 来自注册表；from/to 存在；不允许自环；对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；
- strength/source 受控枚举；note 必填、非空（≥6 字符）、非敷衍词、非复制标题；
- prerequisite 按有向图做无环检测；全量图 169 个节点全部至少出现一次；
- 整图按无向图计算连通分量，要求 1 个分量且最大分量 169；
- 重算并比对 stats：nodes/edges/byType/strength/source/crossCourse/crossDirection/multiTypePairs/components/largestComponent/warnings。

## 错误

无。

## 提示

无。

## 说明

- 本校验只验证结构、端点、方向、无环、覆盖、连通与统计，不判断每条关系在学科上是否成立；关系语义由内容负责人/独立 QA 审核。
- 独立 QA 报告见 `reports/GRAPH-QA.md`；结构 PASS 不替代语义审核，也不表示 QA 已通过。

