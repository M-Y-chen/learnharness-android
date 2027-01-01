# 职业教育方向题库交接总结（v1 基线 + 牛客参考扩展包）

> 日期：2027-01-01 · 范围：`F:\Study\qingxue-work\question-bank-v1\vocational\`  
> 说明：本文件是职业教育方向总交接；各工作区另有 `reports/SUMMARY.md`，扩展包另有 `extension/reports/SUMMARY.md`。
>
> **2027-01-01 最新入口（岗位优先题库 jobs）**：以“岗位”为第一入口——**12 个岗位大类 / 80 个具体岗位 / 1920 道岗位专项题 / 80 个岗位题包（每岗 96 题）/ 160 套岗位模拟卷（每套 40 题 / 100 分 / 90 分钟）**；全方向合计 **3339 道题库题**（v1 75 + extension 192 + v2 1152 + jobs 1920）。请先看 [JOB-GUIDE.md](JOB-GUIDE.md) 选岗，再看 [SUMMARY-JOBS.md](SUMMARY-JOBS.md)、[jobs/README.md](jobs/README.md)、[jobs/TAXONOMY-JOBS.md](jobs/TAXONOMY-JOBS.md)。以下 v2 / extension / v1 内容作为岗位关联课程与通用能力的基础题库保留。
>
> **2027-01-01 更新（v2 专业章节层）**：新增 `v2/`：16 个专业方向 / 48 门专业课程 / 288 个章节知识点 / 1152 题 + 32 套企业笔试模拟卷（每套 40 题 / 100 分 / 90 分钟）；全方向合计 **361 个知识点 / 1419 道题库题**。详见 [SUMMARY-V2.md](SUMMARY-V2.md) 与 [v2/TAXONOMY-V2.md](v2/TAXONOMY-V2.md)。本文件以下为 v1 + extension 阶段交接内容。

## 1. 最终成果

| 组成 | 覆盖 | 题量 | 题型/难度 | 校验 | 独立验证 |
|---|---|---|---|---|---|
| v1 种子基线（6 个工作区） | 6 星系 / 25 点 | 75 | single 50 + short 25；basic 25 + standard 50 | 共享校验器 PASS，0 error / 0 warning | 25/25 点、75/75 题 |
| 扩展题库（牛客参考分类） | 8 大类 / 48 点 | 192 | single 96 + multi 48 + short 48；basic 48 + standard 144 | 扩展校验器 PASS，0 error / 0 warning | 48/48 点、192/192 题 |
| **职业教育合计** | **8 大类 / 73 点** | **267** | **single 146 + multi 48 + short 73；basic 73 + standard 194** | 全部 0 error / 0 warning | **73/73 点、267/267 题** |

- 单选题答案分布：v1 为 A 13 / B 13 / C 12 / D 12（各工作区无单一字母超过 50%）；扩展包为 A 24 / B 24 / C 24 / D 24；合计 A 37 / B 37 / C 36 / D 36。
- 扩展包 8 类均为 12 单选（A/B/C/D 各 3）+ 6 多选 + 6 简答；每类多选组合均为 AB、ACD、BC、BCD、AD、CD 各 1 次。
- 所有 73 个知识点均有 1 份独立验证记录，结论全部为“通过”，无未关闭 issue；全部 267 题均经过独立求解后对照答案/解析。

## 2. 分类与覆盖

以[牛客网](https://www.nowcoder.com/)公开题库的“职业方向 → 专项模块 → 知识点 → 题型”结构为参考，结合职教岗位能力，形成 8 个职业大类：

| 职业大类 | 分类 ID | v1 工作区 | v1 点数/题数 | 扩展点数/题数 | 主要岗位方向 |
|---|---|---|---:|---:|---|
| 信息技术（软件开发与数据应用） | `ext-it` | `voc-it` | 5 / 15 | 6 / 24 | 办公文员、数据处理、网络运维、软件测试、程序设计入门 |
| 电子电气与自动化 | `ext-elec` | `voc-electrical` | 4 / 12 | 6 / 24 | 维修电工、电子装配、自动化设备操作与维护 |
| 机械制造与智能制造 | `ext-mech` | `voc-mechanical` | 4 / 12 | 6 / 24 | 车工、铣工、数控操作、装配、焊接、质量检验 |
| 财经商贸与数字商务 | `ext-biz` | `voc-business` | 4 / 12 | 6 / 24 | 会计事务、市场营销、电商/直播运营、物流仓储、人力、行政 |
| 健康护理与照护 | `ext-health` | `voc-health` | 4 / 12 | 6 / 24 | 护理、养老照护、康复辅助、社区健康服务 |
| 旅游服务 | `ext-tourism` | `voc-tourism` | 4 / 12 | 6 / 24 | 前厅、客房、餐饮、导游、旅行社、研学、民宿 |
| 数字媒体与设计（新增） | `ext-digital` | — | 0 | 6 / 24 | 平面设计助理、新媒体运营、短视频制作、电商视觉、AI 内容辅助 |
| 公共基础与职业素养（新增） | `ext-career` | — | 0 | 6 / 24 | 全部职教专业通用 |
| **合计** | **8 类** | **6 星系** | **25 / 75** | **48 / 192** | — |

- 分类依据、牛客参考来源、48 个扩展知识点范围与“后续可扩展方向（汽车、建筑、烹饪、幼保、现代农业等）”详见 [`TAXONOMY.md`](TAXONOMY.md)。
- 扩展设计：v1 保持默认 3 题/点（01 基础单选、02 标准单选、03 标准简答）不变；扩展包为 4 题/点（增加 04 标准多选），参考牛客的单选题、多选题、简答题与岗位专项结构；牛客的编程/SQL 编程题当前转译为文本情境题，未来 App 支持后可扩展为可执行题型。

## 3. 校验与验证结果

### 3.1 结构校验

- 6 个 v1 工作区逐一运行共享校验器 `_shared/tools/validate-bank.mjs --write-report --write-cluster`：均 **PASS（0 error / 0 warning）**，共 25/25 点、75 题。
- 扩展包运行 `extension/tools/validate-extension.mjs --write-report --write-cluster`：**PASS（0 error / 0 warning）**，8/8 类、48/48 点、192 题。
- 补充审计：
  - `tools/audit-v1.mjs`：v1 答案位置、解析前缀、评分要点、禁用表述、外链/图片/占位等自动审计 0 问题（3 条“不确定”字样提示为正文合法表述，如“量程不确定”“不确定的内容宁可不说”，已人工确认）。
  - `extension/tools/audit-extension-targets.mjs`：扩展目标答案位置/多选组合与内容规范 0 问题。
- 共享校验器、`_shared/`、各工作区 `points/` 参考与种子目录均未修改；未运行 Gradle/构建、未做数据库/部署/Git 操作。

### 3.2 独立验证与问题闭环

- **v1**：7 位独立验证者（V1–V7，未参与写作）覆盖 25 点 75 题；首轮硬伤 0 项。负责人根据验证建议对 5 个工作区共 12 道题做了“最终小修”（去除答案提示、修正解析措辞、补全条件/评分要点、优化安全表述），逐项交回原验证者复核并更新记录；全部通过。其中 `voc-tourism-lost-guest-03` 的评分要点在第二轮复核时被发现新增得分点后分值不闭合，负责人按“全题 10 分”统一口径修复，第三轮复核确认通过。
- **扩展包**：8 位独立验证者（EV1–EV8）各验证 1 个分类，覆盖 48 点 192 题。发现 2 处硬伤，均出在财经商贸类：
  1. `ext-biz-financial-statements-03` 参考答案把“购建资产、偿还债务”误归为“非付现费用”——已改为分别说明“折旧、摊销等非付现费用”与“投资、筹资活动现金收支”；
  2. `ext-biz-logistics-02` 解析对干扰项 B 的错因与选项不符——已改为“甲批次共 120 件却只发 70 件、尚余 50 件，同时发出乙批次 180 件，未先发完甲批次”。
  两处由原写手修复、重新生成汇总与校验报告、EV4 复核通过；其余 46 点无硬伤直接通过。
- 各工作区与扩展包的验证记录、结论、修复说明均在对应 `reports/verification/*.md` 中，可逐题追溯独立答案与对照结果。

### 3.3 未解决问题

- **无**（无 `reports/ISSUES.md`）。
- 验证记录中的“可选建议”均为非硬伤优化（如选项长度平衡、评分细则细化、个别措辞），不阻塞入库；汇总在各 `reports/SUMMARY.md` 与 `extension/reports/SUMMARY.md`。主要类型包括：部分正确项偏长带来的应试线索；多小问简答的评分口径可再细化；个别题目可补充更精确的限定语（如 SQL“按标准 SQL 一般语义”）。为保持已验证版本一致，本轮未再改动这些题面。

## 4. 交付物与命令

```text
vocational/
  SUMMARY.md                          # 本文件：方向总交接
  TAXONOMY.md                         # 牛客参考的职教分类、映射与扩展方案
  tools/audit-v1.mjs                  # v1 补充审计
  voc-it/ ... voc-tourism/            # 6 个 v1 工作区（原契约不变）
    bank/points/*.json                # 25 个知识点文件（75 题）
    bank/<clusterId>.json             # 6 个星系汇总（校验器生成）
    reports/VALIDATION.md             # 6 份结构校验报告
    reports/verification/*.md         # 25 份独立验证记录
    reports/SUMMARY.md                # 6 份工作区交接总结
  extension/                          # 扩展题库独立目录
    README.md、taxonomy.json、points/*.md
    bank/points/*.json                # 48 个知识点文件（192 题）
    bank/<categoryId>.json            # 8 个分类汇总
    bank/vocational-extension.json    # 全量扩展汇总
    reports/VALIDATION.md、verification/*.md（48 份）、SUMMARY.md
    tools/validate-extension.mjs、audit-extension-targets.mjs、build-point-cards.mjs
```

复现命令：

```powershell
# v1：在各自工作区目录执行（6 个）
node ../../_shared/tools/validate-bank.mjs . --write-report --write-cluster

# 扩展包：在 vocational 目录或任意目录执行
node extension/tools/validate-extension.mjs --write-report --write-cluster

# 补充审计
node tools/audit-v1.mjs
node extension/tools/audit-extension-targets.mjs
```

## 5. 给 1.9.5 汇总/接入的说明

- **v1 合并入口不变**：按仓库约定读取 6 个工作区的 `bank/points/*.json`（权威数据）与 `bank/<clusterId>.json`、`reports/`；本轮的 v1 文件均满足原共享校验器。
- **扩展包是独立候选**：位于 `vocational/extension/`，未进入 28 个工作区的 `bank/points/`，不会改变 v1 覆盖/合并结果；其顶层字段为 `bankVersion: "v1-ext"`、`categoryId`、`categoryTitle`，题目对象与 v1 相同。是否并入内容 v4/后续版本、如何映射 `categoryId` 与 App 数据结构，请 1.9.5 汇总对话决定。
- **新增分类**：数字媒体与设计（`ext-digital`）、公共基础与职业素养（`ext-career`）为 v1 六个职教星系之外的方向；如只接 v1，可仅取 6 个工作区；如接扩展，可按 8 个 `bank/<categoryId>.json` 或 `bank/vocational-extension.json` 读取。
- **未做**：未改 App 代码、数据库、发布流程、Git、`_shared/`、种子目录或其他学段工作区；未复制牛客或外部题库原题；研究来源仅用于分类、岗位方向与题型结构参考，未进入学习者题目字段。
- **可选后续**：按 `TAXONOMY.md` 第 8 节补汽车、建筑、烹饪、幼保、现代农业等方向，先补范围卡片再出题；若 App 支持可执行编程/SQL 题，再扩展题型。

## 6. 主要参考来源（访问日期 2027-01-01）

1. [牛客网 · 题库](https://www.nowcoder.com/exam/company)
2. [牛客网 · 专项练习（软件开发方向）](https://www.nowcoder.com/exam/intelligent?questionJobId=10&subTabName=intelligent_page)
3. [牛客网 · 专项练习新增产品、运营、行测、通信类题库](https://www.nowcoder.com/discuss/353154807571619840)
4. [牛客网 · 2025 春招软件类笔试岗位攻略](https://www.nowcoder.com/discuss/726108165896413184)
5. [公开整理 · 互联网校招技术研发岗与非技术岗笔试准备方向](https://blog.csdn.net/qq_33957603/article/details/136889691)

> 以上链接仅出现在分类研究文档中；所有学习者可见题目字段均无外部链接/图片/品牌。完整分类说明见 [`TAXONOMY.md`](TAXONOMY.md)。
