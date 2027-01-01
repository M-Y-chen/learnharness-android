# 岗位优先题库（jobs）交接摘要

- **范围**：12 个岗位大类 / 80 个具体岗位 / 16 个主方向（每个方向 5 个岗位）；每岗 24 道岗位专项题 + 3 门关联课程 72 道章节题 + A/B 两套岗位模拟卷；共 **1920 道岗位专项题、80 个岗位题包、160 套岗位模拟卷**；加上 v1（75）、extension（192）、v2（1152），全方向合计 **3339 道题库题**。
- **入口原则**：先选岗位，再确定方向、关联课程、题包与模拟卷。顶层选岗入口为 [../../JOB-GUIDE.md](../../JOB-GUIDE.md)，岗位分类与画像为 [../TAXONOMY-JOBS.md](../TAXONOMY-JOBS.md)，使用说明为 [../README.md](../README.md)。
- **结构校验**：`jobs/tools/validate-jobs.mjs --write-report --write-cluster` → **PASS（0 error / 0 warning）**，80/80 岗、1920 题：single 960（A/B/C/D 各 240）、multi 480（AB/ACD/BC/BCD/AD/CD 各 80）、short 480；basic 480、standard 1440；每岗 12 单选（A/B/C/D 各 3）、6 多选（六组合各 1）、6 简答；报告见 [VALIDATION.md](VALIDATION.md)。
- **独立验证**：20 位验证者（JV-01 ～ JV-20）按 20 个批次完成 80 岗 1920 题独立复核，均先只读题干/选项盲解并落盘独立答案，再对照 answer / reference / explanation；80 份验证记录见 [verification/](verification/)，最终结论全部“通过”。计算、分录、指标与逻辑题使用 node 独立复算；并与 v2/extension/v1 及岗位间进行去重与场景复用检查。
- **硬伤与闭环**：初验发现若干课程题复用、跨岗同构、参考答案计算/口径错误、设问与评分不一致等问题，已由原写手（或负责人小修）修订，并由原验证者复核关闭；其中“课程题整题/成组复用”按硬伤口径处理，另有少量重点建议按从严口径一并修订。所有硬伤最终均为 0；非阻塞可选建议保留在各验证记录中。主要问题与处理见 [../../SUMMARY-JOBS.md](../../SUMMARY-JOBS.md) 第 6 节。
- **模拟卷组装**：`jobs/tools/build-job-packs.mjs` 逐卷校验通过：160 套 × 40 题 / 100 分 / 90 分钟；通用 8 单选、专业单选 18（岗位 6 + 课程 12）、专业多选 8（岗位 3 + 课程 5）、专业简答 6（岗位 3 + 课程 3）；A/B 专业题不重复；两卷合计覆盖该岗全部 24 道岗位专项题；每卷覆盖 3 门关联课程；题目、选项、答案与来源逐项一致。报告见 [MOCK-VALIDATION.md](MOCK-VALIDATION.md)。
- **岗位题包**：80 个 `jobs/bank/jobs/<jobId>.json`，每包 96 题（岗位专项 24 + 关联课程 72），扁平 `questions` 带 `origin` 与来源元数据；`jobs/job-index.json` / `.csv` 汇总 80 岗的画像索引、关联课程、题量与题包/模拟卷路径。
- **岗位卡**：80 份 `jobs/points/<jobId>.md`，含岗位画像、关联课程、24 题逐题答案目标与出题要求。
- **文件清单**：`taxonomy.json`、`TAXONOMY-JOBS.md`、`batches.json`、`WRITING-SPEC.md`、`VERIFICATION-SPEC.md`、`README.md`、`bank/points/*.json`（80）、`bank/job-specific-all.json`、`bank/jobs/*.json`（80）、`mock-papers/mock-*.json`（160）+ `INDEX.md` + `SAMPLE-PAPER.md`、`job-index.json/.csv`、`points/*.md`（80）、`reports/VALIDATION.md`、`reports/MOCK-VALIDATION.md`、`reports/verification/*.md`（80）、本文件、`tools/*.mjs`（4）。
- **未解决硬伤**：无。少量非阻塞可选建议（如知识点同域、评分口径可再细化、个别岗位内情境可进一步分散等）保留在验证记录中，供后续迭代；不影响入库与使用。
- **口径与边界**：jobs 为独立第四层（`bankVersion: "jobs-v1"`，题目 ID 以 `qb-job-` 开头）；岗位专项题全部原创，无外链/图片/真实品牌/隐私/代码围栏/占位符/`§`/禁用组合选项；敏感行业按岗位安全与合规原则审慎表述。未改 `_shared/`、种子目录、v1/extension/v2 已交付题库、App/数据库；未执行 Git/构建/部署。模拟卷为文本型笔试（单选/多选/简答），不含在线编程或 SQL 执行判题；需要图片的图形推理不进入题库。通用题池 48 题中，3 个映射全部 3 门 career 课程的岗位（`job-career-admin`、`job-career-hr`、`job-career-clerk`）过滤后剩 12 道 ext-career 单选，其 A/B 卷通用题重合 4 题，专业题与岗位专项题仍完全不重复；其余岗位 A/B 通用题不重合。
- **复现命令**：`node jobs/tools/build-job-docs.mjs`；`node jobs/tools/validate-jobs.mjs --write-report --write-cluster`；`node jobs/tools/build-job-packs.mjs`；`node jobs/tools/final-audit-jobs.mjs`。
- **总交接**：[../../SUMMARY-JOBS.md](../../SUMMARY-JOBS.md)（岗位层总报告）；[../README.md](../README.md)（使用说明）；[../../JOB-GUIDE.md](../../JOB-GUIDE.md)（选岗入口）。
