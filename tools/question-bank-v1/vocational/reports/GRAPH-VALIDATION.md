# 职业教育知识网络校验报告

- 图文件：`graph/relations.json`
- 节点来源：`graph/nodes.json`（只读节点清单；节点权威来源仍为现有题库/分类文件）
- 关系类型：`graph/relation-types.json`
- 结论：**PASS**（error 0 / warning 0）
- 节点：361 个（v1 25 / extension 48 / v2 288）；本图涉及节点 361 个（100.0%）；边 740 条
- 未覆盖节点：0 个
- 图状态：`full`；职业教育知识网络第一阶段关系图：361 个知识节点（25 个 v1 种子 + 48 个 ext-* 通识扩展 + 288 个 v2-* 章节），按 prerequisite/related/contrast/appliesTo 四类关系人工逐条标注；80 个 job-* 岗位节点不纳入本阶段。
- 节点数校验：361/361；stats 与实测：一致

## 关系类型统计

| 类型 | 中文 | 方向 | 边数 |
|---|---|---|---:|
| `prerequisite` | 先修/前置 | directed | 370 |
| `related` | 主题相关 | undirected | 347 |
| `contrast` | 易混对比 | undirected | 9 |
| `appliesTo` | 方法/概念应用 | directed | 14 |

## 强度与来源分布

- 强度：strong 228 / medium 512 / weak 0
- 来源：editorial 740 / legacy-related 0 / derived 0
- 跨课程边：329 条；跨方向边：116 条；
- 无向连通分量：1 个；最大分量：361 个节点；
- 同一对节点存在多种关系的对数：0 对。

## 节点分组

| 方向 id | 方向 | 课程数 | 节点层构成 |
|---|---|---:|---|
| soft | 软件技术 | 5 | v1 2 / ext 3 / v2 18 |
| net | 计算机网络技术 | 5 | v1 1 / ext 1 / v2 18 |
| data | 大数据技术 | 5 | v1 2 / ext 2 / v2 18 |
| elec | 电气自动化技术 | 5 | v1 4 / ext 6 / v2 18 |
| mech | 机电一体化技术 | 5 | v1 4 / ext 6 / v2 18 |
| auto | 汽车检测与维修技术 | 3 | v1 0 / ext 0 / v2 18 |
| acct | 大数据与会计 | 5 | v1 2 / ext 2 / v2 18 |
| ecom | 电子商务 | 5 | v1 1 / ext 2 / v2 18 |
| log | 现代物流管理 | 4 | v1 0 / ext 1 / v2 18 |
| mkt | 市场营销 | 4 | v1 1 / ext 0 / v2 18 |
| nurse | 护理 | 5 | v1 3 / ext 3 / v2 18 |
| elder | 智慧健康养老服务与管理 | 5 | v1 1 / ext 3 / v2 18 |
| tour | 旅游管理 | 5 | v1 2 / ext 4 / v2 18 |
| hotel | 酒店管理与数字化运营 | 5 | v1 2 / ext 2 / v2 18 |
| digi | 数字媒体技术 | 4 | v1 0 / ext 6 / v2 18 |
| career | 通用职业能力 | 5 | v1 0 / ext 7 / v2 18 |

## 已执行的校验

- 关系图顶层字段白名单（schemaVersion / generatedAt / status / description / nodeSource / relationTypes / stats / edges）、必填项、schemaVersion=1.0、status=full、generatedAt、nodeSource=nodes.json、relationTypes=relation-types.json；
- 节点清单：阶段 vocational、361 个节点（v1 25 + extension 48 + v2 288）、ID 唯一、标题非空、layer/sourceFile 齐全、sourceFile 存在、无 job-*/jfine-*/gks-* 等越界前缀、sources 计数与节点数一致；
- 关系类型必须来自注册表；from/to 必须是 nodes.json 中的已知节点；不允许自环；
- 对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；不同关系类型允许共存（本图目标为 0 对同对多关系）；
- 边字段白名单（from/to/type/strength/source/note）且六项必填；strength/source 受控枚举；note 非空、≥6 字符、非敷衍词、不复述端点标题；
- 注册表中 acyclic=true 的关系做有向环检测；
- 全量图要求 361 个节点全部至少出现一次（无孤立点）；整图按无向计算必须为 1 个连通分量且 largestComponent=361；
- 重算并比对 stats：nodes、edges、byType、strength、source、crossCourse、crossDirection、multiTypePairs、components、largestComponent、warnings；
- 节点数校验：361/361；

## 错误

无。

## 提示

无。

## 说明

- 本校验只验证结构、端点、方向、无环、覆盖、连通与 stats 一致性，不判断每条关系在学科上是否成立；语义正确性由独立 QA 依据 `GRAPH-QA.md` 复核。
- 本图为第一阶段 361 个知识节点（v1 25 + extension 48 + v2 288）；80 个 `job-*` 岗位节点不纳入节点清单、不作边端点（岗位层独立；如需岗位边须另行审批新类型）。
- `nodes.json` 为只读镜像，节点权威来源仍是 `voc-*/bank/points/*.json`、`extension/taxonomy.json`、`v2/taxonomy.json`；本次未修改节点源、题目、范围卡或 taxonomy。
- 既有数据问题：`extension` 的 `v1Links` 存在断链 `ext-tourism-study-tour → voc-tourism-safety`（目标不存在）；按规范只记录不修复，未创建 `voc-tourism-safety` 节点或边，`ext-tourism-study-tour` 仍按内容与真实存在节点建边。

