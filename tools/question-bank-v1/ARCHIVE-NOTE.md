# 题库工作区归档说明（随理阶 Android 2.0.0-preview 发布）

- 本目录是 `F:\Study\qingxue-work\question-bank-v1` 在 **2027-01-01 23:59（Asia/Shanghai）** 的内容快照；随 **2.0.0-preview（versionCode 17）** 归档进 Android 仓库 `tools/question-bank-v1/`，并同时打包为 GitHub 预发布附加资产 `Lijie-question-bank-v1-2027-01-01-2.0.0.zip`（**不覆盖** 1.9.6 的 `Lijie-question-bank-v1-2027-01-01.zip`）。
- 本目录是**独立于 App 的内容制作工作区快照**：包含种子 v1 工作区、初/高扩展与细点、高中课标知识层（含 `gks-tech`）、大学考研与重构草案、职教 v2/扩展/岗位、职教 `expansion/` 持续扩充层（新方向/课程/知识点）、以及关系图第一阶段候选稿与其校验/QA 报告、来源材料与制作记录。它**不等同于** App 内置内容；App 不读取本目录。
- **App 2.0.0 内置内容**来自本快照的**冻结子集**（内容 v4，生成时点 2027-01-01 23:25，早于本归档约 30 分钟；部分工作区文档/报告此后仍有更新，故归档文件与 App 派生物不是逐字节对应）：
  - 4 学段 / **63 分类**（17/13/16/17）/ **416 分组** / **3,205 数据点**（云图可见 **3,173** + 旧大学仅发现卡 32）/ 旧发现卡 128 张 / 树形归属连线 1,425（jfine→锚点 1,004 + gks→gext 421）；
  - 生成物 `app/src/main/assets/seed/seed_catalog.json` 7,390,272 字节，SHA-256 `4d966bfa27b91730485c21c62bef4be8025985411451da8e3ca2a3fcc9e648a7`；生成规格/脚本/校验见仓库外 `F:\Study\qingxue-work\2.0.0\`；
  - App 使用其中的 v1/ext/jfine/gext/gks/restructure/v2/job 知识层与旧 128 卡；**不包含**语义关系边，也**不包含**职教 `expansion/` 持续扩充层（该层尚未晋升核心，另行评审接入）。
- **关系图（重要说明）**：本归档包含 `junior` / `senior` / `vocational` / `university/restructure` 的关系图第一阶段候选文件（`graph/`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`、`reports/GRAPH-QA.md`、更新后的 `KNOWLEDGE-GRAPH.md`），仅作源快照留存；**不构成 2.0.0 的关系图验收声明**：
  - 初中独立 QA **PASS**（0 阻塞）；高中首轮 1 项阻塞修复后二轮 **PASS**（0 阻塞，N2 非阻塞）；**职教独立 QA 于 22:49:50 被并行复核替换为 FAIL（5 项阻塞：B1 `sourceFile` 题库根相对口径 + S1–S4 语义边 #144/#236/#550/#566；另 95 条 P2 建议）**，职教 `KNOWLEDGE-GRAPH.md` 的状态行在归档时仍为旧 PASS（待标注者修复后同步），以 `vocational/reports/GRAPH-QA.md` 为准；大学重构图实际为 **957 节点 / 1,545 边**（旧摘要 949/1,530 作废）；四学段候选图合计 1,685 节点 / 2,837 边。
  - 用户已决定：**2.0.0 只发布知识点扩容、三层分类/分组与单指拖动；云图只画树形归属连线，不展示未复核的语义关系边；关系图 v2（严格规则 + 审核工具 + 教师复核）另行推进**。故 App 2.0.0 不展示、不把关系图 v1 当权威关系；归档保留候选稿用于追溯。详见 `F:\Study\qingxue-work\1.9.6\RELATION-GRAPH-COMPLETION-REPORT.md` 顶部更正。
- 归档时未修改源工作区内容文件；`robocopy /MIR` 同步后仅在本目录根追加本说明。源工作区根 `README.md` 中"不属于某版本"等制作期约定以本说明及 2.0.0 发布说明为准。
- 文件数量、原始大小、ZIP 大小与 SHA-256 见 `F:\Study\qingxue-work\2.0.0\qbank-zip-info.json` / 2.0.0-preview 发布说明 / Release 资产 `SHA256SUMS.txt`。
