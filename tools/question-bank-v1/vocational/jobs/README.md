# 岗位优先题库（jobs）使用与结构说明

> 版本：jobs-1.0 · 日期：2027-01-01 · 第一入口：[../JOB-GUIDE.md](../JOB-GUIDE.md)  
> 定位：职业教育题库的**岗位优先入口**。先选岗位，再确定方向、关联课程、岗位题包与岗位模拟卷；解决此前“只能按专业方向/课程找题、无法通过选岗确定方向”的问题。  
> 规模：**12 个岗位大类 / 80 个具体岗位 / 1920 道岗位专项题 / 160 套岗位模拟卷**；加上 v1、extension、v2，全方向合计 **3339 道题库题**。

## 1. 选岗与刷题路径

1. **选岗位**：打开 [../JOB-GUIDE.md](../JOB-GUIDE.md)（或 [TAXONOMY-JOBS.md](TAXONOMY-JOBS.md)），按岗位大类找到具体岗位；程序接入读取 [job-index.json](job-index.json) 或 [job-index.csv](job-index.csv)。
2. **看画像**：[points/<jobId>.md](points/) 是岗位卡，含岗位职责、核心技能、证书参考、成长路径、关联的 3 门课程，以及 24 道岗位专项题的逐题答案目标。
3. **做专项**：[bank/points/<jobId>.json](bank/points/) 是 24 道岗位专项题（12 单选、6 多选、6 简答）。
4. **学关联课程**：[bank/jobs/<jobId>.json](bank/jobs/) 是岗位题包，除 24 道专项题外，还带该岗映射的 3 门 v2 专业课程共 72 道章节题（3 课 × 6 章 × 4 题）；题包 `questions` 为 96 道题的扁平列表，方便直接读取。
5. **做模拟卷**：[mock-papers/](mock-papers/) 下每个岗位 A/B 两套 40 题 / 100 分 / 90 分钟模拟卷；索引见 [mock-papers/INDEX.md](mock-papers/INDEX.md)，示例见 [mock-papers/SAMPLE-PAPER.md](mock-papers/SAMPLE-PAPER.md)。

> 每岗可练的不重复题量：核心题包 96 题（专项 24 + 关联课程 72）+ 两卷通用题 12–16 题 = **108–112 题**；模拟卷专业题为这些题目的重新组合，不新增题目。

## 2. 12 个岗位大类 / 80 个岗位

| 岗位大类 | familyId | 岗位数 | 主方向 |
|---|---|---:|---|
| 互联网与软件 | `fam-software` | 5 | 软件技术 |
| 网络与安全 | `fam-network` | 5 | 计算机网络技术 |
| 数据与人工智能 | `fam-data` | 5 | 大数据技术 |
| 电子电气与自动化 | `fam-electrical` | 5 | 电气自动化技术 |
| 机械与汽车制造 | `fam-manufacturing` | 10 | 机电一体化技术、汽车检测与维修技术 |
| 财经与税务 | `fam-finance` | 5 | 大数据与会计 |
| 商贸与电商 | `fam-commerce` | 5 | 电子商务 |
| 物流与供应链 | `fam-logistics` | 5 | 现代物流管理 |
| 健康照护与养老服务 | `fam-health` | 10 | 护理、智慧健康养老服务与管理 |
| 旅游与酒店服务 | `fam-tourism` | 10 | 旅游管理、酒店管理与数字化运营 |
| 数字媒体与设计 | `fam-digital` | 5 | 数字媒体技术 |
| 通用职能与商务支持 | `fam-support` | 5 | 通用职业能力 |

完整岗位名单、画像、关联课程与逐题答案目标见 [TAXONOMY-JOBS.md](TAXONOMY-JOBS.md) 与 [points/](points/)；机器可读分类见 [taxonomy.json](taxonomy.json)。

## 3. 目录结构

```text
jobs/
  README.md                      # 本文件：使用与结构说明
  WRITING-SPEC.md                # 岗位专项题写作规范（写手/验证者/维护者）
  VERIFICATION-SPEC.md           # 独立验证规范与记录格式（验证者）
  taxonomy.json                  # 12 大类 / 80 岗位 / 关联课程 / 岗位画像（机器可读）
  TAXONOMY-JOBS.md               # 分类与岗位画像总览（人读）
  batches.json                   # 20 个写作/验证批次（每批 4 岗）
  points/<jobId>.md              # 80 份岗位画像与答案目标卡
  bank/points/<jobId>.json       # 80 个岗位专项题库（24 题/岗，1920 题；canonical 源）
  bank/job-specific-all.json     # 80 岗 1920 道岗位专项题合集
  bank/jobs/<jobId>.json         # 80 个岗位题包（专项 24 + 关联课程 72 = 96 题 + 2 套模拟卷引用）
  mock-papers/
    mock-<jobSuffix>-a.json      # 80 个岗位 A 卷
    mock-<jobSuffix>-b.json      # 80 个岗位 B 卷（共 160 套）
    INDEX.md                     # 160 套模拟卷索引
    SAMPLE-PAPER.md              # 示例卷（后端开发工程师（Python）A 卷，含答案解析）
  job-index.json                 # 岗位索引（岗位、大类、方向、关联课程、题量、题包与模拟卷路径）
  job-index.csv                  # 同上，表格版（UTF-8 带 BOM）
  reports/
    VALIDATION.md                # 岗位专项题库结构校验报告
    MOCK-VALIDATION.md           # 160 套模拟卷组装校验报告
    SUMMARY.md                   # jobs 层交接摘要
    verification/<jobId>.md      # 80 份独立验证记录
  tools/
    build-job-docs.mjs           # 生成岗位卡、TAXONOMY-JOBS.md、JOB-GUIDE.md、batches.json
    validate-jobs.mjs            # 岗位专项题库结构校验器（支持 --jobs= 局部）
    build-job-packs.mjs          # 生成岗位题包、岗位索引、160 套模拟卷与索引/示例/组装报告
    final-audit-jobs.mjs         # 岗位层交接前总审计（含全局唯一性）
```

`<jobSuffix>` 为 `jobId` 去掉 `job-` 前缀：如 `job-soft-backend` → `mock-soft-backend-a.json`。

## 4. 数据口径

### 4.1 岗位专项题库（canonical）

- 文件：`bank/points/<jobId>.json`；每题 ID：`qb-<jobId>-NN`（NN = 01–24）。
- 题号结构：`01–06` single/basic、`07–12` single/standard、`13–18` multi/standard、`19–24` short/standard。
- 答案目标：每岗 12 道单选按岗位顺序轮转，A/B/C/D 各 3 次；每岗 6 道多选按 AB、ACD、BC、BCD、AD、CD 各一次。选择解析以“正确答案：X。”开头并解释干扰项；简答参考答案以“参考答案：”开头且含“评分要点：”（10 分制，与设问一一对应）。
- 顶层字段：`schemaVersion / bankVersion("jobs-v1") / stageId("vocational") / jobId / jobTitle / familyId / familyTitle / directionId / directionTitle / mappedCourses / generatedAt / questions`。
- 题目字段与 v1/v2 兼容：`id / kind / difficulty / prompt / options / answer / reference / explanation / tags / source`；`source` 均为“原创”。

### 4.2 岗位题包

- 文件：`bank/jobs/<jobId>.json`；`packVersion: "jobs-pack-1.0"`。
- 结构：`job`（岗位画像）、`summary`（计数/题型/难度/模拟卷 ID）、`jobSpecific`（24 题 ID 与来源）、`mappedCourses`（3 门课程摘要与题目 ID）、`mockPapers`（A/B 引用）、`questions`（96 道扁平题）。
- `questions` 每题带 `origin`：`job-specific`（岗位专项）或 `mapped-course`（关联课程）；关联课程题另带 `courseId / courseTitle / pointId / chapterNo / topic`。
- 关联课程直接取自 v2 章节题：`v2/bank/points/<courseId>/<pointId>.json`；3 门课程 × 6 章 × 4 题 = 72 题。

### 4.3 岗位模拟卷

- 文件：`mock-papers/mock-<jobSuffix>-a.json` / `-b.json`；`paperVersion: "jobs-mock-1.0"`。
- 每套 **40 题 / 100 分 / 90 分钟**：

| 部分 | 题数 | 每题分值 | 小计 | 构成 |
|---|---:|---:|---:|---|
| 一、通用职业能力（单项选择） | 8 | 2 | 16 | v2 career 单选 + extension ext-career 单选（排除本岗题包内题目，按岗位轮转） |
| 二、岗位专业单项选择 | 18 | 2 | 36 | A：岗位专项 01–06（basic）+ 关联课程 12（basic）；B：岗位专项 07–12（standard）+ 关联课程 12（standard） |
| 三、岗位专业多项选择 | 8 | 3 | 24 | A：岗位专项 13–15 + 关联课程 5；B：岗位专项 16–18 + 关联课程 5；关联课程 A/B 不重复 |
| 四、岗位专业简答/案例 | 6 | 4 | 24 | A：岗位专项 19–21 + 关联课程 3；B：岗位专项 22–24 + 关联课程 3；关联课程 A/B 不重复 |

- 两卷合计覆盖该岗全部 24 道岗位专项题（01–24）；A/B 专业题完全不重复；每卷内题目不重复；每卷覆盖 3 门关联课程。
- 每题带答案与解析/参考答案（`answerKey` 另列题号、题目 ID、题型、答案与简答题参考答案）；`questions` 每题带 `questionId / sourceBank / origin / pointId / topic / courseId? / chapterNo?`，可与来源题库逐项对照。
- 组装不新增题目、不改答案：通用题来自 `v2` career 与 `extension/ext-career` 已核验单选；专业题来自岗位专项题库与 v2 章节题库。

## 5. 校验、验证与复现

```powershell
# 1) 结构校验（可先局部）
node jobs/tools/validate-jobs.mjs --jobs=job-soft-backend,job-soft-frontend
node jobs/tools/validate-jobs.mjs --write-report --write-cluster

# 2) 生成岗位题包、索引、160 套模拟卷与组装报告
node jobs/tools/build-job-packs.mjs

# 3) 岗位层总审计（80 岗 1920 题 / 80 题包 / 160 套卷 / 80 份验证记录 / 全局 3339 题唯一性）
node jobs/tools/final-audit-jobs.mjs

# 4) 既有三层复核（只读）
node tools/final-audit.mjs
node v2/tools/final-audit-v2.mjs
```

- **结构校验**：`validate-jobs.mjs` 全量 **PASS（0 error / 0 warning）**，80/80 岗；报告见 [reports/VALIDATION.md](reports/VALIDATION.md)。
- **独立验证**：20 位验证者按 20 个批次完成 80 岗 1920 题独立复核；验证记录见 [reports/verification/](reports/verification/)，全部最终结论“通过”。发现的问题由原写手修复后由原验证者复核关闭，详见 [../SUMMARY-JOBS.md](../SUMMARY-JOBS.md)。
- **模拟卷组装**：`build-job-packs.mjs` 逐卷校验题数、分值、章节覆盖、A/B 不重复、两卷合计覆盖 24 道岗位专项题、答案与来源一致；报告见 [reports/MOCK-VALIDATION.md](reports/MOCK-VALIDATION.md)。
- **总审计**：`final-audit-jobs.mjs` 通过；全局 v1 75 + extension 192 + v2 1152 + jobs 1920 = **3339 题**，ID/题干无重复。

## 6. 质量要求与边界

- **原创**：全部岗位专项题原创，不复制教材、牛客、网络原题；与 v1/extension/v2 及岗位之间题干不重复（校验器与总审计均会检查）。
- **合规**：无外链、图片、真实品牌/平台/企业/个人隐私、代码围栏、占位符、`§`、禁用组合选项；医疗护理/养老/电气/机械/汽车新能源/财税/劳动/广告与个人信息等按岗位安全与合规原则审慎表述，危险或违规做法只能出现在被否定项中。
- **岗位贴合**：题目落到岗位工作场景、职责边界、流程、工具、服务对象、异常处理与沟通协作，不是通用课程题的简单改名；关联课程仅作为岗位所需专业基础。
- **边界**：岗位模拟卷为文本型笔试（单选/多选/简答），不含在线编程判题或 SQL 执行判题；需要图片的图形推理不进入题库（仓库规范禁止图片）。通用题池 48 题中，3 个映射全部 3 门 career 课程的岗位（`job-career-admin`、`job-career-hr`、`job-career-clerk`）过滤后剩 12 道 ext-career 单选，其 A/B 卷通用题重合 4 题，但专业题与岗位专项题仍完全不重复；其余岗位 A/B 通用题不重合。
- **范围**：本轮只新增/修改 `vocational/jobs/`、根 `JOB-GUIDE.md`、根 `SUMMARY-JOBS.md` 与根 `SUMMARY.md` / `TAXONOMY.md` 顶部入口说明；未改 `_shared/`、种子目录、v1/extension/v2 已交付题库、App/数据库；未执行 Git/构建/部署。

## 7. 相关入口

- [../JOB-GUIDE.md](../JOB-GUIDE.md)：岗位优先选岗与刷题指南（顶层入口）
- [TAXONOMY-JOBS.md](TAXONOMY-JOBS.md)：12 大类 / 80 岗位分类与岗位画像
- [reports/SUMMARY.md](reports/SUMMARY.md)：jobs 层交接摘要
- [../SUMMARY-JOBS.md](../SUMMARY-JOBS.md)：岗位优先题库总交接
- [../SUMMARY-V2.md](../SUMMARY-V2.md)：v2 专业章节层（16 方向 / 48 课程 / 288 章 / 1152 题 + 32 套卷）
- [../SUMMARY.md](../SUMMARY.md)：v1 + extension 阶段总交接
