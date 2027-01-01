# 职教知识扩充层入口（持续增长）

> 定位：在核心 v1 / extension / v2 / jobs 题库与第一阶段 361 节点关系图之外，持续补全**专业方向广度、课程宽度与知识点数量**的独立扩充层。  
> 原则：只新增、不改核心；先补知识点，题目为可选项；每轮有对比、有来源、有校验、有记录。

- **实时统计总盘（核心 + 扩充）**：[expansion/INDEX.md](expansion/INDEX.md)
- **运行规范、schema、每轮流程**：[expansion/README.md](expansion/README.md)
- **外部/内部对比与缺口分析**：[expansion/GAP-ANALYSIS.md](expansion/GAP-ANALYSIS.md)
- **待补方向/课程优先级**：[expansion/BACKLOG.md](expansion/BACKLOG.md)
- **变更记录**：[expansion/CHANGELOG.md](expansion/CHANGELOG.md)
- **最近一次校验**：[expansion/reports/VALIDATION.md](expansion/reports/VALIDATION.md)
- **知识点卡**：`expansion/points/<pointId>.md`；**题目草稿（未验证、可选）**：`expansion/question-drafts/`

## 截至 2027-01-01 的核心基线

- 16 个专业方向 / 48 门 v2 专业课程 / 288 个 v2 章节节点；另有 v1 种子 25 点、extension 通识 48 点、80 个岗位节点（独立层）。
- 第一阶段知识网络：361 个知识节点、740 条关系边（结构校验 PASS；独立 QA 报告 [reports/GRAPH-QA.md](reports/GRAPH-QA.md) 已生成，综合结论为 FAIL，含 B1 与 S1–S4 共 5 项阻塞及 95 条 P2 建议，待修复后重新复核。本扩充层不改动关系图，详情见独立 QA 报告与 [KNOWLEDGE-GRAPH.md](KNOWLEDGE-GRAPH.md)）。
- 扩充层累计（实时）：以 [expansion/INDEX.md](expansion/INDEX.md) 自动统计为准。2027-01-01 已按轮次补充：第 1 轮新增「土木建筑」「教育与体育」2 个新方向；第 2 轮在现有「软件技术」「数字媒体技术」方向下增设 2 门岗位化课程（软件测试与质量保证、AIGC与数字内容创作基础）；第 3 轮新增「食品药品与粮食」「交通运输」2 个新方向（食品安全与检验基础、城市轨道交通运营基础）。当前累计 **4 个新方向 / 6 门扩充课程 / 48 个知识点**，总盘 20 方向 / 54 门课程 / 409 个知识节点；详见 [CHANGELOG.md](expansion/CHANGELOG.md) 与各轮 `expansion/reports/CYCLE-*.md`。

## 扩充层与核心层的关系

- 扩充层数据独立存放在 `expansion/`，**不修改** `voc-*`、`extension/`、`v2/`、`jobs/`、`graph/`、既有报告与 `_shared/`；不会自动把新知识点写入正式题库或关系图。
- 新知识点以“方向 → 扩充课程 → 知识点（6–12 个/课）”为单位积累；每个点包含考查范围、核心要点、关联核心节点、岗位任务与来源；卡片在 `expansion/points/`。
- 每轮由定时任务对比外部职教专业目录/行业岗位要求与内部覆盖矩阵，选择空白或薄弱方向补充；资料不足时如实少补并保留待办，不编造。
- 题目：能搜集/拟题时记录题型线索或原创草稿在 `expansion/question-drafts/`（标注未验证）；不设门槛；不复制外部原题。
- 成熟后的扩充点，可由后续评审另行完成出题、独立验证、课程卡/点卡与关系图接入，再晋升进核心层。
