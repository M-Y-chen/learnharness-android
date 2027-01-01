# 职教知识扩充层总览（自动统计）

> 更新时间：2027-01-01 · 自动生成：`expansion/tools/validate-expansion.mjs --write-index`（请勿手工改统计表；说明性文字在 README/GAP-ANALYSIS/BACKLOG）

## 当前总盘

| 维度 | 核心基线 | 扩充增量 | 当前合计 |
|---|---:|---:|---:|
| 专业方向 | 16 | 新方向 4（另在现有方向增设 2 个扩充条目） | **20** |
| 专业课程 | 48 门 v2 课程（另有 v1/ext 归入课程） | 6 门扩充课程 | **54** |
| 知识节点 | 361（v1 25 + ext 48 + v2 288） | 48 | **409** |
| 岗位节点 | 80 | 0（岗位层独立，不写入本层） | **80** |
| 第一阶段关系图边 | 740 | 不新增（扩充层不自动入图） | 740 |

- 扩充知识点层级：basic 17 / standard 31 / advanced 0
- 扩充知识点卡片：48 份（`points/`）；题目草稿：0 份（`question-drafts/`，未验证可选）

## 方向覆盖与扩充分布

| 方向 id | 方向 | 来源 | 核心 v2 课程数 | 核心 v2 章节节点 | 扩充课程数 | 扩充知识点数 | 扩充层级（basic/standard/advanced） |
|---|---|---|---:|---:|---:|---:|---|
| soft | 软件技术 | core+扩充 | 3 | 18 | 1 | 8 | 2/6/0 |
| net | 计算机网络技术 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| data | 大数据技术 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| elec | 电气自动化技术 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| mech | 机电一体化技术 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| auto | 汽车检测与维修技术 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| acct | 大数据与会计 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| ecom | 电子商务 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| log | 现代物流管理 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| mkt | 市场营销 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| nurse | 护理 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| elder | 智慧健康养老服务与管理 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| tour | 旅游管理 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| hotel | 酒店管理与数字化运营 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| digi | 数字媒体技术 | core+扩充 | 3 | 18 | 1 | 8 | 3/5/0 |
| career | 通用职业能力 | core | 3 | 18 | 0 | 0 | 0/0/0 |
| civil | 土木建筑 | new | 0 | 0 | 1 | 8 | 3/5/0 |
| edu-sport | 教育与体育 | new | 0 | 0 | 1 | 8 | 4/4/0 |
| food | 食品药品与粮食 | new | 0 | 0 | 1 | 8 | 2/6/0 |
| transport | 交通运输 | new | 0 | 0 | 1 | 8 | 3/5/0 |

## 导航与流程

- 规则、schema、每轮流程与边界：[README.md](README.md)
- 外部/内部对比与缺口分析：[GAP-ANALYSIS.md](GAP-ANALYSIS.md)
- 待补清单与优先级：[BACKLOG.md](BACKLOG.md)
- 变更记录：[CHANGELOG.md](CHANGELOG.md)
- 最近一次校验：[reports/VALIDATION.md](reports/VALIDATION.md)
- 每轮报告：`reports/CYCLE-YYYYMMDD.md`；知识点卡：`points/<pointId>.md`；题目草稿（可选、未验证）：`question-drafts/`

> 说明：扩充层为独立新增层；核心 v1/extension/v2/jobs 题库、第一阶段 361 节点关系图与既有验证报告不被本层的自动运行修改。扩充知识点进入正式题库/关系图前需另行完成题目编制、独立验证与接入。

