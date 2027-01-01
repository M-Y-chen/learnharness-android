# 职教知识扩充层校验报告

- 生成时间：2027-01-01T15:13:54.557Z
- 校验器：`expansion/tools/validate-expansion.mjs`
- 扩充清单：`expansion/taxonomy.json`（updatedAt 2027-01-01）
- 结论：**PASS**（error 0 / warning 0）
- 核心基线（只读）：16 方向 / 48 门 v2 课程 / 288 个 v2 章节 / v1 25 / ext 48 / 361 个知识节点 / 80 个岗位 / 740 条关系边
- 扩充增量：新增方向 4 个（另在现有方向增设 2 个方向条目）/ 扩充课程 6 门 / 扩充知识点 48 个
- 当前总盘：**20 个方向 / 48 门核心课程 + 6 门扩充课程 = 54 门课程 / 409 个知识节点（核心 361 + 扩充 48）/ 80 个岗位**
- 扩充知识点层级：basic 17 / standard 31 / advanced 0
- 卡片：48 份（points/）；题目草稿：0 份（question-drafts/，均可选、未验证）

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

## 已执行的校验

- 扩充层顶层字段白名单（schemaVersion/stageId/updatedAt/description/directions）、schemaVersion=1.0、stageId=vocational、updatedAt、description；
- 方向：kind=new 不得与核心 16 方向 id/标题冲突；kind=existing 必须是核心方向且标题一致；id 命名、title、rationale、sources 完整；
- 课程：id 以 exp- 开头且不与核心课程冲突、level 枚举、rationale、sources 完整、每门课至少 4 个知识点；
- 知识点：id 以课程 id + 两位序号结尾且唯一、不与核心节点冲突；title/level/scope/keyPoints/sources/addedAt 必填；prerequisites/related/contrast 只能引用核心知识节点或扩充知识点，不得引用自身或 job-*；
- 卡片：每个扩充知识点必须有 points/<id>.md，首行标题匹配，含“考查范围 / 核心要点 / 来源与依据”小节；无孤儿卡片；
- 题目草稿仅提示检查“未验证/草稿”标注，不纳入 PASS 条件；
- 统计：核心基线实时读取 v2/taxonomy.json、graph/nodes.json、graph/relations.json、jobs/taxonomy.json；扩充计数由 taxonomy.json 重算；
- 标题与核心节点重复仅作 warning 提示，不阻塞（不同粒度点需 QA/人工确认）；
- 本校验不评价知识点内容的学科正确性与来源真实性；新增内容仍须由后续 QA/人工复核，题目草稿不是正式题库。

## 错误

无。

## 提示

无。

## 说明

- 扩充层与核心题库分离：本层只新增方向/课程/知识点，不修改 v1/extension/v2/jobs 题库、taxonomy、第一阶段 361 节点关系图或既有验证报告。
- 扩充知识点进入正式题库/关系图前，需要另行完成题目编制、独立验证、课程卡/点卡与图节点接入；本层新增不代表已入正式题库。
- 每轮扩充的对比依据、缺口清单、变更与下一步见 `GAP-ANALYSIS.md`、`BACKLOG.md`、`CHANGELOG.md` 与 `reports/CYCLE-*.md`。

