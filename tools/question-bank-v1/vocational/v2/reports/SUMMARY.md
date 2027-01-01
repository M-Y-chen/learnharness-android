# 专业章节题库 v2（企业笔试向）交接总结

- **范围**：16 个专业方向 / 48 门专业课程 / 288 个章节知识点 / 1152 题；每方向 A/B 两套企业笔试模拟卷，共 32 套。
- **题型/难度**：每章 `01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard；single 576（A/B/C/D 各 144）、multi 288（AB/ACD/BC/BCD/AD/CD 各 48）、short 288；basic 288、standard 864。
- **结构校验**：`v2/tools/validate-v2.mjs` **PASS（0 error / 0 warning）**，288/288 点；`v2/reports/VALIDATION.md`。
- **独立验证**：16 位验证者（VE-soft、VE-net、VE-data、VE-elec、VE-mech、VE-auto、VE-acct、VE-ecom、VE-log、VE-mkt、VE-nurse、VE-elder、VE-tour、VE-hotel、VE-digi、VE-career）完成 288 章 1152 题独立复核；288 份验证记录最终结论全部“通过”。
- **问题闭环**：
  - 10 个方向首轮 0 硬伤；6 个方向发现需修正问题并已全部修复、原验证者复核通过：soft 样板 `print` 拼接口径、data 集合元素可变性/柱高倍数、mech 组合体分类/A-D 位置、ecom 评分档位、log 题干缺设问、elder 轮椅踏板安全表述（详见 `../../SUMMARY-V2.md` 第 3 节）。
  - 另采纳 6 处非阻塞修改（soft、mech 的措辞/设问/评分对齐）；其余可选建议保留在验证记录中，不影响入库。
- **模拟卷**：32 套，每套 40 题 / 100 分 / 90 分钟（通用 8 单选 + 专业 18 单选 + 8 多选 + 6 简答）；A 卷专业单选取各章 01/basic，B 卷取 02/standard；A/B 专业题互不重复，每卷覆盖 3 门课程、18 章；全部由已验证题目组装；`v2/reports/MOCK-VALIDATION.md` 组装校验通过；索引见 `v2/mock-papers/INDEX.md`，示例见 `SAMPLE-PAPER.md`。
- **文件清单**：`taxonomy.json`、`TAXONOMY-V2.md`、`courses/*.md`（48）、`points/*.md`（288）、`bank/points/<courseId>/*.json`（288）、`bank/courses/*.json`（48）、`bank/directions/*.json`（16）、`bank/vocational-v2.json`、`mock-papers/*.json`（32）与索引/示例、`reports/VALIDATION.md`、`reports/MOCK-VALIDATION.md`、`reports/verification/**`（288）、本文件。
- **未解决问题**：无。
- **口径与边界**：v2 为独立第三层（`bankVersion: "v2"`、ID `qb-v2-...`），不改 v1/`extension`/`_shared`/种子目录/App/数据库；题目原创，无图片/外链/真实品牌/隐私；安全/医疗/电气/财税/法规等按方向内容注意审慎表述；模拟卷仅为已验证题目的组装，不新增未核验题。
- **复现命令**：`node v2/tools/validate-v2.mjs --write-report --write-cluster`；`node v2/tools/build-mock-papers.mjs`；`node v2/tools/final-audit-v2.mjs`。
- **总交接**：`../../SUMMARY-V2.md`（方向级总报告）；`../SUMMARY.md`（v1+extension 阶段报告）。
