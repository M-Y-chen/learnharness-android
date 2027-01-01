# 高中知识网络校验报告

- 图文件：`graph/relations.json`
- 节点来源：`graph/nodes.json`
- 关系类型：`graph/relation-types.json`
- 结论：**PASS**（error 0 / warning 0）
- 节点：198 个（v1 36 + extension 162）；本图涉及节点 198 个（100.0%）；边 242 条
- 未覆盖节点：0 个
- 图状态：`full`；高中知识网络第一阶段关系图：198 个有题锚点（36 个 v1 种子 + 162 个 gext 扩展锚点），按 prerequisite/related/contrast/appliesTo 四类关系人工语义标注。
- 节点分组：13 个 direction / 17 个 course / 58 个 chapter；grouping：direction=高中学科/方向（9 门高考科目 + v1 种子中的天文与地球、经济与决策、学习与心理、计算机与逻辑）；course=来源层（v1 种子 / 全科扩展）；chapter=v1 种子占位章或 gext 模块（主题单元）

## 关系类型与分布

| 类型 | 中文 | 方向 | 边数 |
|---|---|---|---:|
| `prerequisite` | 先修/前置 | directed | 93 |
| `related` | 主题相关 | undirected | 120 |
| `contrast` | 易混对比 | undirected | 8 |
| `appliesTo` | 方法/概念应用 | directed | 21 |

| 强度 | 边数 |
|---|---:|
| strong | 56 |
| medium | 186 |
| weak | 0 |

| 来源 | 边数 |
|---|---:|
| editorial | 234 |
| legacy-related | 8 |
| derived | 0 |

- 跨课程边：47 条；跨方向（跨学科/跨方向）边：26 条
- 同对多关系：0 对
- 无向连通分量：1（最大 198）；孤立点：0；节点度：最小 1 / 最大 8
- 先修边：93 条；先修环：无

## 已执行的校验

- 关系图顶层字段/必填项白名单；schemaVersion、generatedAt、status=full、description、nodeSource=nodes.json、relationTypes=relation-types.json、stats、edges；
- 关系类型注册表四类及 direction/symmetric/acyclic 标志断言；13 个 direction ID 精确断言；
- nodes.json 顶层/方向/课程/章节/节点字段白名单；13 个方向、198 节点（36 v1 + 162 extension）、direction/course ID 唯一、章号连续、sources[].path 与来源计数、节点 ID 唯一、标题/ID 与节点源一致、禁止 gks-/jfine-/job- 前缀、sourceFile 必须位于 senior/ 且 v1/extension 路径映射正确；
- 关系类型仅四类且必须来自注册表；from/to 必须存在于 nodes.json；不允许自环；
- 对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；不同关系类型允许共存；
- 边只允许 from/to/type/strength/source/note 六字段且六项必填；strength/source 受控枚举；note 非空、≥6 字符、非泛词；legacy-related 仅允许用于 related 且 note 须写明原星图依据与复核；derived 的 note 须写明派生规则；
- 注册表中 acyclic=true 的关系做有向环检测（prerequisite 全局无环）；
- 全量图 198 节点 100% 覆盖、无孤立点、整图 1 个无向连通分量；
- stats 逐项重算并与 relations.json 比对（nodes/edges/byType/strength/source/crossCourse/crossDirection/multiTypePairs/components/largestComponent/warnings）。

## 错误

无。

## 提示

无。

## 说明

- 本校验只验证结构、端点、方向、字段、覆盖、连通、无环与统计一致性，不判断每条关系在学科上是否成立；note 的语义充分性由独立 QA 复核（校验器只做非空、长度与泛词检查）。
- 第一阶段只含 198 个有题锚点（36 v1 种子 + 162 gext），不含 396 个 gks-* 知识层；relatedGext 仅作第二阶段候选，本轮未写入图。
- 边来源字段值统计如上：`editorial` 234 条、`legacy-related` 8 条、`derived` 0 条；8 条 legacy-related 均用于 related 边并按校验规则在 note 写明“原星图相关配对、经复核”依据。
- 关于“逐条人工语义标注、未从 v1Links/relatedGext/anchorId 自动转换、未复制大学边、未为凑数造边”的过程性声明不属于本校验器可证明范围，由独立 QA 结合数据与哈希核验（见 `reports/GRAPH-QA.md`）。
- 独立 QA 报告：`reports/GRAPH-QA.md`（由未参与标注的独立 QA 撰写）；本校验报告不替代独立 QA 结论。

