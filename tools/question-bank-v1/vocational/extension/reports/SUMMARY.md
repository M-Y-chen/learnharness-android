# 职业教育扩展题库（牛客参考分类 · ext-1.0）交接总结

- **定位**：在仓库 v1 种子题库（职教 6 星系 / 25 点 / 75 题）之外，以[牛客网](https://www.nowcoder.com/)公开题库的分类与题型结构为参考，补充的职业教育岗位分类题库扩展包。
- **分类**：8 个职业大类 / 48 个扩展知识点（见 `../TAXONOMY.md`、`taxonomy.json`、`points/*.md`）。
- **题目数**：192（single 96 / multi 48 / short 48；basic 48 / standard 144 / challenge 0）；每点 4 题：`01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard。
- **结构校验**：**PASS（0 error / 0 warning）**（`reports/VALIDATION.md`，`extension/tools/validate-extension.mjs` 生成）；8/8 类、48/48 点覆盖。
  - 每类 12 道单选，答案 A/B/C/D 各 3 道；6 道多选组合均为 AB、ACD、BC、BCD、AD、CD 各 1 次；目标位置/组合审计 0 问题。
  - 题型分布：单选 96 道（A/B/C/D 各 24）、多选 48 道、简答 48 道。
- **独立验证**：**48/48 点、192/192 题全部独立验证通过**；8 位验证者（EV1–EV8）各验证一个分类，均未参与写作；验证记录见 `reports/verification/*.md`（48 份，结论均为“通过”）；验证者先只读题干/选项独立作答并落盘，再对照 `answer`/`reference`/`explanation`。
- **问题与修复闭环**：
  - EV4（财经商贸）发现 2 处硬伤，均已由原写手修复并复核通过：
    1. `ext-biz-financial-statements-03` 参考答案第（2）点原将“购建资产、偿还债务”归入“非付现费用”，属会计分类错误；已改为“折旧、摊销等非付现费用”与“购建资产、偿还债务等投资、筹资活动的现金收支”分述，计算答案与评分不变。
    2. `ext-biz-logistics-02` 解析对干扰项 B 的错因描述与选项“甲 70 件、乙 180 件”不符；已改为“甲批次共 120 件却只发出 70 件、尚余 50 件，同时发出乙批次 180 件，未先发完甲批次，不符合先进先出”，答案 C 不变。
  - 修复后重新运行扩展校验器并生成汇总、VALIDATION；EV4 复核两题并更新记录为“通过（修复后复核通过）”；其余 46 点为 0 硬伤直接通过。全包无未关闭 issue。
- **可选优化（非硬伤、不阻塞、未改动最终题面；详见各验证记录）**：
  - 若干“判断并说明理由”类简答（尤其 ext-it、ext-health、ext-mech、ext-career）的评分要点只对错误项强制要求理由，比题干“逐条说明理由”略宽，可统一口径；
  - `ext-it-sql-dml-04` 可补“按标准 SQL 的一般语义”以排除个别数据库安全更新模式差异（当前按标准 SQL 判 BCD 正确）；
  - 部分题目正确项偏长，存在“最长即正确”的应试线索，可在后续润色时平衡；
  - `ext-career-office-writing-03` 示例落款 2026-03-01 为周日，可调整为工作日并细化要素计分；`ext-career-communication-03`、`ext-career-job-search-03` 等评分措辞可再精确；
  - `ext-digital` 新媒体-03 复盘仅占 2/10，可提高或拆分；文案-03 的参与机制示例可改为“到店消费优惠或公开报名”；
  - `ext-tourism` 多个 03 的评分点可再拆分/对齐题干；`ext-mech` transmission-03 题干可补“并简述理由”，`ext-health` eldercare-03 可补“翻身避免拖、拉、拽，受压发红部位不宜按摩”等。
- **内容与合规**：
  - 全部题目原创或充分改写；仅参考牛客的公开分类结构、岗位方向与题型分布，**未复制任何牛客或外部题库的题干、选项、答案、解析**；题目字段无外部链接/图片/平台或品牌名/个人隐私/占位内容。
  - 安全/医疗/电气/焊接/旅游应急等内容按范围卡片审慎表述，危险做法只出现在被否定的干扰项中；财务/税务/广告/AI/版权类属原则性表述，不引用会过时的具体税率、政策文号或法条编号。
  - 扩展字段与 v1 兼容：`schemaVersion: 1`、`bankVersion: "v1-ext"`、`stageId: "vocational"`、`categoryId`、`categoryTitle`、`pointId`、`topic`、`generatedAt: "2027-01-01"`、`questions`；题目对象与 v1 相同；ID 为 `qb-v1-<pointId>-NN`。
- **文件清单**：
  - `taxonomy.json`、`points/*.md`（48 个扩展点范围卡片）、`../TAXONOMY.md`
  - `bank/points/*.json`（48 个知识点文件，共 192 题）
  - `bank/ext-it.json`、`ext-elec.json`、`ext-mech.json`、`ext-biz.json`、`ext-health.json`、`ext-tourism.json`、`ext-digital.json`、`ext-career.json`（分类汇总，校验器生成）
  - `bank/vocational-extension.json`（全量扩展汇总，校验器生成）
  - `reports/VALIDATION.md`、`reports/verification/*.md`（48 份）、`reports/SUMMARY.md`
  - `tools/build-point-cards.mjs`、`tools/validate-extension.mjs`、`tools/audit-extension-targets.mjs`
- **未解决问题**：无（无 `reports/ISSUES.md`）。
- **接入建议（不由本轮执行）**：
  - 本扩展包独立于仓库 28 个工作区的 v1 校验与合并；未改 `_shared/`、种子目录、v1 `bank/points/` 或 App/数据库。是否并入内容 v4/后续版本、以及 `v1-ext` 与 `categoryId` 如何映射到 App 数据结构，由 1.9.5 汇总对话决定。
  - 若接入，可按 `bank/<categoryId>.json` 或 `bank/vocational-extension.json` 读取 8 类 48 点 192 题；v1 仍按原有 6 个 `bank/<clusterId>.json` / `bank/points/` 读取，互不影响。
  - 后续可按 `TAXONOMY.md` 第 8 节扩展汽车、建筑、烹饪、幼保、现代农业等职教方向（本轮未出题，避免无范围卡片的内容）。
- **角色与流程**：负责人（lead）负责分类、范围卡片、样板 `ext-it-computer-hardware`、校验器/审计、汇总、小修协调与最终复核；写手 ew-it、ew-elec、ew-mech、ew-biz、ew-health、ew-tourism、ew-digital、ew-career；独立验证者 EV1–EV8。所有验证记录保留在 `extension/reports/verification/`。
- **复现校验命令**（任意目录）：
  ```powershell
  node extension/tools/validate-extension.mjs --write-report --write-cluster
  node extension/tools/audit-extension-targets.mjs
  ```
