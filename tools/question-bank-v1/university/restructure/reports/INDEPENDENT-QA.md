# 大学课程工作区重构方案：独立 QA 报告

- 报告日期：2027-01-01（第一轮独立 QA；同日第二轮复核更新）
- 验证者：**plan-qa**（独立 QA，未参与方案起草）
- 复核对象：`restructure/` 下的大学课程/章节/考点方案与旧题迁移映射
- 复核结论：**PASS**（第二轮复核后：0 个阻塞问题；0 项结构/映射错误；3 条 warning 均为容量提示；第一轮 4 组非阻塞提示均已修正/复核闭环，无新增阻塞问题）
- 写入范围：仅写入本报告 `restructure/reports/INDEPENDENT-QA.md`；未修改方案、旧题库、旧工作区、草稿或工具
- 复核轮次：第一轮完整 QA（2027-01-01）+ 第二轮针对负责人修订的快速复核（2027-01-01）；第二轮只读复核了 `build-plan.mjs`、README、taxonomy-plan、MIGRATION-MAP、COURSE-CHAPTERS 等，并更新本报告

## 0. 第二轮复核摘要（2027-01-01）

第一轮报告提交后，负责人按非阻塞提示修订了 `build-plan.mjs` 及方案输出：估算改为“按考点容量逐点补齐”主口径（2460/3396），保留总量下界（2443/3392）；同步修正 README warning 表述、`ky-math-limits` 工作区表述，并补充独立 QA 链接与 8 道跨考点综合题提示。第二轮复核结果：**PASS**。

| 第一轮提示 | 处理情况 | 第二轮复核结论 |
|---|---|---|
| 1 估算口径（2443/3392 与逐点值 2460/3396 的差异） | **已修正**：`build-plan.mjs` 改用 `capacityNewQuestions(course, perPoint)` 逐点计算；`taxonomy-plan.json` 同时保存主口径与 LowerBound；README §0/§8、COURSE-CHAPTERS 规模行、MIGRATION-MAP §5 已同步；§5 新增“按 3 题补齐新增 / 按 4 题补齐新增”两列 | **已复核**：独立重算 2460/3396、下界 2443/3392，高数 32/46；67 行逐行一致，无残留口径矛盾 |
| 2 综合题主归属（8 道，2 道最弱） | **已复核/已披露**：README §8.2 第 4 条已点名 `qb-v1-ky-mechanical-materials-mechanics-04`、`qb-v1-ky-materials-organic-inorganic-04`，并链接 QA 报告 §4.4；404 题映射本身按 proposal 口径未改 | **已复核**：与报告 §4.4 一致；拆题/改写或另设综合点仍属迁移/定稿阶段确认事项，不阻塞 |
| 3 三条 warning 的表述与定稿处理 | **已复核**：README §0 已改为“高等数学第 1 章‘函数、极限与连续’的 3 个考点（未定式、连续与间断、闭区间连续函数性质）”；warning 仍为 3 条 | **已复核**：与 `math-calculus-03/07/08` 及 5/6/5 题一致，仍是容量提示；是否拆点仍待确认 |
| 4 README 文案与引用精度 | **已修正**：`ky-math-limits` 改为“工作区的 9 个知识点”（§4、§8.1）；MIGRATION-MAP §5 已同时列出 3 题/4 题；README §7/§0 已加入 QA 报告链接；§8.2 增补综合题提示 | **已复核**：旧文案已清除；新数字与引用均能落实；无新增矛盾 |

第二轮独立重算 0 error；核心规模、覆盖、ID/规则、404 映射、CSV 与草稿一致性均保持第一轮结果。详细记录见 §6。

## 1. 检查范围与方法

### 1.1 阅读与核对材料

- 方案文档：`restructure/README.md`、`taxonomy-plan.json`、`COURSE-OUTLINE.md`、`COURSE-CHAPTERS.md`、`MIGRATION-MAP.md`、`question-migration-map.csv`、`assignments.json`、`legacy-inventory.json`、`reports/PLAN-VALIDATION.md`。
- 工具脚本（只读，未执行，以免覆盖方案输出）：`restructure/tools/build-plan.mjs`、`build-plan-inputs.mjs`。
- 草稿：`restructure/drafts/group-*.json`（13 个）。
- 旧题库原始文件：
  - `kaoyan/taxonomy.json` 与 `kaoyan/workspaces/<17 个工作区>/bank/points/*.json`；
  - 6 个 v1 工作区 `uni-math`、`uni-physics`、`uni-biology`、`uni-economics`、`uni-cs`、`uni-psychology` 的 `bank/points/*.json`；
  - 核对 23 个工作区、109 个旧点、404 道旧题的原始文件，抽查其中 66 道题的题干、选项、答案、参考答案/解析。
- 旧题抽查覆盖全部 13 个组；读取 34 个目标考点的 `title`、`scope`、`keyPoints` 与对应旧题。

### 1.2 独立重算方法

在系统临时目录 `%TEMP%\plan-qa-20270101\` 编写并运行 4 个只读 Node 脚本（Node.js v24.14.0）：

- `verify.mjs`：从旧题库原始 JSON 重建旧点/旧题全集，再与 `legacy-inventory.json`、`assignments.json`、`taxonomy-plan.json` 双向比对；重算规模、覆盖、拆分、ID 连续性、标题唯一性、规则与 warning。
- `outputs.mjs`：独立解析 CSV（含 BOM/引号/行数）、README 与各 Markdown 输出，逐项对照 `taxonomy-plan.json` 与旧题索引；并核对 13 个草稿与最终方案是否一致。
- `mapping-overview.mjs`：导出全部 109 个旧点到新考点/新课程的归属总览，逐组审阅是否存在跨课程异常。
- `dump-points.mjs`：导出抽查/警告考点的目标范围与旧题题干、选项、答案、参考解析（长解析截取关键部分），供逐题语义判断。

**没有采信 build-plan 的 PASS 结论，没有运行两份 build-plan 脚本，也没有用其输出回填校验结果。** 统计均从旧题原始文件、最终 JSON 与各最终输出文件重新计算；临时脚本全部位于系统临时目录，未写入工作区。

第二轮复核（2027-01-01）在负责人修订后重新读取 `build-plan.mjs` 并再次运行更新后的临时脚本（`verify.mjs`、`outputs.mjs`），重点核对：新旧两套估算口径、`taxonomy-plan.json` 的 `stats` 新字段、MIGRATION-MAP 第 5 节双列、README/COURSE-CHAPTERS 的同步文案、旧表述是否清除、QA 链接与综合题提示；结果 0 error。

### 1.3 局限

- 语义抽查是**非随机、偏高风险**的（全部 3 个 warning 点、跨课程调整点、旧大点拆分点、综合题），共阅读 66/404 道旧题（16.3%），不构成全部 404 题的逐题内容审查，也不构成试题答案正确性校验。
- 工作目录不是 git 仓库，没有迁移前基线 commit；关于“旧目录未改动”，本报告只能核对原始文件存在且与 inventory 一致，并以文件修改时间作为佐证，不能做历史字节级比对。
- 本方案是 proposal；每点题量模板、课程边界重叠与部分综合题的主归属仍属于 README 已列明的待确认事项。本报告判断的是“结构、覆盖、映射归属与输出一致性”，不是替负责人做课程定稿决策。

## 2. 独立复核统计

### 2.1 总规模与旧内容覆盖

| 项目 | 方案/README 声明 | 独立重算 | 结果 |
|---|---:|---:|---|
| 方向 | 16 | 16 | 一致 |
| 课程工作区 | 67 | 67 | 一致 |
| 教材章 | 466 | 466 | 一致 |
| 考点 | 949 | 949 | 一致 |
| 旧知识点 | 109 | 109 | 一致 |
| 旧题 | 404 | 404 | 一致 |
| 已映射旧题 | 404 | 404（且仅一次） | 一致 |
| 有旧题可迁的考点 | 309 | 309 | 一致 |
| 需新写考点 | 640 | 640 | 一致 |
| 拆分到多个新考点的旧点 | 90 | 90 | 一致 |
| 与新考点一一对应的旧点 | 19 | 19 | 一致 |
| 按 3 题/点容量补齐新增（主口径） | 2460 | 2460（`Σmax(0, 3−n)`） | 一致 |
| 按 4 题/点容量补齐新增（主口径） | 3396 | 3396（`Σmax(0, 4−n)`） | 一致 |
| 总量下界：按 3 题 / 按 4 题 | 2443 / 3392 | 2443 / 3392（`949×k−404`） | 一致（仅作下界） |

> 第二轮更新：`taxonomy-plan.json` 的 `stats` 现以 `estimatedNewQuestionsAt3/4` 表示容量主口径（2460/3396），并新增 `estimatedNewQuestionsAt3LowerBound/4LowerBound` 保留总量下界（2443/3392）；两套口径在 README、COURSE-CHAPTERS、MIGRATION-MAP 与本报告已统一说明。

旧内容分层独立核对：

| 旧层 | 工作区数 | 旧知识点 | 旧题 | 结果 |
|---|---:|---:|---:|---|
| `kaoyan/` | 17 | 77 | 308 | 与原始 taxonomy/点文件一致 |
| 6 个 v1 工作区 | 6 | 32 | 96 | 与原始点文件一致 |
| **合计** | **23** | **109** | **404** | **无遗漏、无重复、无孤儿点文件** |

- `kaoyan` 17 个工作区的 `bank/points` 文件与 taxonomy 逐一对齐：缺失文件 0、多出文件 0。
- 原始 404 个题号在 `legacy-inventory.json`、`taxonomy-plan.json` 的 `sourceQuestionIds`、CSV 三处集合完全相等，且各处均无重复。
- 109 个旧点全部至少有一个目标考点；90 个旧点拆到 2 个及以上新考点，19 个一一对应；90 + 19 = 109。

### 2.2 旧题在 949 个考点上的分布

| 每点承接旧题数 | 0 | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---:|---:|---:|---:|---:|---:|---:|
| 考点数 | 640 | 254 | 32 | 10 | 10 | 2 | 1 |

- 有旧题考点合计 309（254+32+10+10+2+1），新写考点 640；两者合计 949。
- 旧题合计 254×1 + 32×2 + 10×3 + 10×4 + 2×5 + 1×6 = 404。
- 只有 1 道旧题的考点有 254 个，说明“有旧题”不等于“题量已达标”；方案已在 `MIGRATION-MAP.md` 缺口表中提示。
- >4 道旧题的考点恰好 3 个：`math-calculus-03`（5）、`math-calculus-07`（6）、`math-calculus-08`（5）；没有第 4 个。

### 2.3 原“极限专项”9 个旧点的保留情况

按旧工作区 `ky-math-limits`（而非仅按 pointId 字符串前缀）统计，9 个旧点均映射到**互不相同**的 `math-calculus` 独立考点，且没有两个专项点被合并到同一新考点：

| 旧点（`ky-math-limits` 工作区） | 目标新考点 | 新考点所在章 |
|---|---|---|
| `ky-math-limits-concept-properties` | `math-calculus-01` | 第 1 章 函数、极限与连续 |
| `ky-math-limits-elementary` | `math-calculus-02` | 第 1 章 函数、极限与连续 |
| `ky-math-limits-indeterminate` | `math-calculus-03` | 第 1 章 函数、极限与连续 |
| `ky-math-limits-infinitesimal` | `math-calculus-04` | 第 1 章 函数、极限与连续 |
| `ky-math-limits-sequence` | `math-calculus-05` | 第 1 章 函数、极限与连续 |
| `ky-math-limits-existence` | `math-calculus-06` | 第 1 章 函数、极限与连续 |
| `ky-math-limits-continuity` | `math-calculus-07` | 第 1 章 函数、极限与连续 |
| `ky-math-limits-closed-interval` | `math-calculus-08` | 第 1 章 函数、极限与连续 |
| `ky-math-limits-integral` | `math-calculus-13` | 第 3 章 一元函数积分学 |

- README 所称“其中 1 个按内容归入积分章”对应 `ky-math-limits-integral` → `math-calculus-13`，核实无误。
- 说明：旧 `ky-math` 工作区另有一个 `ky-math-limits-differential`（“极限、连续与一元微分学”），其 Q1 归入 `math-calculus-03`，其余归入 `math-calculus-10`。它不是“极限专项”9 点之一；因此若只用 `pointId.startsWith("ky-math-limits-")` 会数到 10 个旧点。9 个专项点的保留结论不受影响，表述建议见提示 4。

### 2.4 13 组分派独立重算

课程 ID 在 13 组间无重复、并集为 67 门课程；旧点在 13 组间无重复、并集为 109 个；旧题在 13 组间无重复、并集为 404 道。每组统计与 `assignments.json`、`legacy-inventory.json`、`PLAN-VALIDATION.md` 完全一致：

| 组 | 课程 | 章 | 考点 | 旧点 | 旧题 | 需新写考点 |
|---|---:|---:|---:|---:|---:|---:|
| A 数学 | 3 | 21 | 47 | 19 | 71 | 16 |
| B1 计算机科学 | 5 | 33 | 80 | 10 | 35 | 53 |
| B2 电子信息 | 5 | 40 | 71 | 5 | 19 | 53 |
| C1 经济学、金融学 | 5 | 29 | 66 | 17 | 60 | 28 |
| C2 会计与财务管理、管理学 | 5 | 38 | 72 | 9 | 35 | 40 |
| D1 心理学 | 5 | 32 | 70 | 8 | 28 | 48 |
| D2 教育学 | 4 | 40 | 62 | 5 | 19 | 45 |
| E1 法学 | 5 | 29 | 71 | 4 | 16 | 56 |
| E2 生物学 | 7 | 37 | 105 | 8 | 28 | 78 |
| F 临床医学 | 6 | 50 | 83 | 5 | 20 | 63 |
| G 英语、机械工程 | 5 | 33 | 68 | 10 | 38 | 38 |
| H1 思想政治理论 | 6 | 49 | 65 | 4 | 16 | 49 |
| H2 材料与化学 | 6 | 35 | 89 | 5 | 19 | 73 |
| **合计** | **67** | **466** | **949** | **109** | **404** | **640** |

另外逐题核对：每组旧题的目标课程都属于本组 `courseIds`；不存在“旧题属于 A 组却映射到 B 组课程”的情况。13 个组草稿文件齐全，`groupId`、课程集合与 `assignments.json` 一致；`PLAN-VALIDATION.md` 的 13 行统计表逐格相同。

### 2.5 输出文件一致性与草稿追溯

| 文件 | 核对内容 | 结果 |
|---|---|---|
| `taxonomy-plan.json` | `stats` 全部字段与重算一致；16 方向 / 67 课程 / 466 章 / 949 考点；方向、课程、`examCodes` 与 `assignments.json` 一致 | 通过 |
| `README.md` | 16 行方向-课程表逐行与 plan 一致；16/67/466/949、109/404、90/19、309/640、容量口径 2460/3396（下界 2443/3392）、v1 32/96、kaoyan 77/308、9 个工作区极限点、新 warning 表述、独立 QA 摘要与链接、8 道综合题提示等声明均能落实；全部 Markdown 链接与交付物存在 | 通过（第二轮已按新口径复核） |
| `COURSE-CHAPTERS.md` | 67 个课程标题、466 个章标题、949 个考点行、949 条“要点”、640 条“迁移说明”（298 个有旧题点 + 342 个新点）逐项与 plan 比对；方向总览 16 行 + 合计、每课程规模与旧题来源均一致；规模行已更新为容量口径 2460/3396 + 下界 2443/3392 | 通过 |
| `COURSE-OUTLINE.md` | 方向表 16 行 + 合计（309/640）；67 课程规模；466 条章目录及 949 个考点标题列表逐项与 plan 一致 | 通过 |
| `MIGRATION-MAP.md` | 总览数字；13 组统计表；第 3 节 109 个旧点逐行（旧标题、旧题数、目标点与各目标题数）；第 4 节 90 条拆分逐条（目标点与题数）；第 5 节 67 门课程缺口表已改为“按 3 题补齐新增 / 按 4 题补齐新增”双列，逐点计算、超量不倒扣，合计 2460/3396，高等数学 32/46；总量下界 2443/3392 保留于表注 | 通过 |
| `reports/PLAN-VALIDATION.md` | PASS、0 error / 3 warnings；规模/覆盖/309/640；13 行组统计表；3 条警告的考点、标题、题数 | 通过 |
| `question-migration-map.csv` | UTF-8 BOM；物理行 405（表头 + 404 数据）；8 列；题号无重复且与 404 旧题全集相等；旧点字段、目标课程/考点字段均与 inventory/plan 一致 | 通过 |
| `drafts/group-*.json` | 13 个文件；67 课程 / 466 章 / 949 考点的 `title`、`positioning`、`scope`、`keyPoints`、`sourceQuestionIds`、`mappingNote` 与 plan 完全一致；107 条 notes 与 `taxonomy-plan.json` 一致 | 通过 |
| 日期与编码 | 方案文件 `generatedAt` 与报告日期均为 `2027-01-01`；主文件均以 UTF-8 读取，无替换字符 U+FFFD | 通过 |

补充：`README.md`“多数课程 12–15 个考点”有数据支撑——67 门课中 57 门在 12–15 个考点区间；考点数最少的 8 个为当代世界经济与政治、临床医学人文精神，最多 24 个为高等数学；数据结构 20、中外教育史 18，均与 README 声明一致。

## 3. 规则检查

| 规则 | 独立检查结果 |
|---|---|
| 课程工作区 id/title 不含“考研” | 67 个课程 `id`、`title` 中出现 0 次；方向/章/考点标题、`scope`、`keyPoints` 中也均为 0 次。“考研”只出现在说明性文字：3 门课程的 `positioning`、6 条 `mappingNote`、5 条 `plan.notes`；按“工作区名称”规则不构成违规 |
| 每课程有定位 | 67/67 非空，最短 66 字符 |
| 每章 ≥1 考点 | 466/466 章均有考点，0 个空章 |
| 章号连续、无重复 | 每课程章号严格 1..n；无缺号、无重复；章标题课程内不重名 |
| 考点 ID 连续、无重复 | 949 个考点均满足 `<courseId>-NN`，按课程内顺序从 01 连续递增；全库 ID 唯一 |
| 每考点 scope 非空 | 949/949 非空、无首尾空白；长度 23–146 字符 |
| 每考点 keyPoints 3–5 条 | 949/949；全部为 4 条（245 个）或 5 条（704 个）；无空项、无重复项 |
| 考点标题课程内不重复 | 949/949 满足；跨课程同名仅“生物化学”（临床医学/生物学）与“教育心理学”（心理学/教育学）各 2 个，均有不同课程 ID 与方向，与 README 说明一致 |
| 每旧点、每旧题全部且仅映射一次 | 109/109 旧点、404/404 旧题；`sourceQuestionIds` 无重复、无未知题号、无遗漏；`sourcePointIds` 与由旧题反推的旧点集合逐点相等 |
| 13 组分派一致 | 课程 67 门、旧点 109 个、旧题 404 道在 13 组间不重不漏；组内目标课程约束全部满足；与 assignments/inventory 一致 |
| CSV 404 行 | 405 物理行含表头；404 数据行；题号无重复；目标字段与 plan 一致 |
| README 引用文件存在 | 全部 Markdown 链接目标存在（含新增的 `reports/INDEPENDENT-QA.md`）；README 第 7 节列出的 13 个草稿、9 个方案交付物（含 QA 报告）均存在 |
| 旧目录保持存在且未被移动 | 6 个 v1 + `kaoyan/` 17 个工作区均在；旧点/旧题与 inventory 一致。文件修改时间佐证：旧目录最新修改时间为 14:34:52，`restructure/` 最早文件为 15:07:39、方案输出为 15:17:51、README 为 15:18:13；旧文件未在方案产出阶段被写入（无 git 基线，见 1.3） |

## 4. 抽查清单与语义结论

### 4.1 抽样覆盖

- 共抽查 **34 个目标考点、66 道旧题**，覆盖 **全部 13 个组**，占旧题 404 道的 **16.3%**。
- 其中：3 个 warning 点共 16 道旧题**全部阅读**；另选 31 个考点共 50 道旧题**全部阅读**。
- 选题偏向高风险场景：跨课程调整（`uni-math→公司金融`、`uni-physics→电路/理论力学/材料力学/物理化学`、`uni-economics→会计学`、`uni-psychology→教育心理学`）、旧大点按题拆分（`ky-law-jurisprudence-constitution`、`ky-politics-mao-socialism`、`ky-materials-organic-inorganic`）、跨章/跨点综合题与 warning 点；因此结论对“明显错配”偏保守。

### 4.2 三个 warning 点（16 题全查）

| 考点（课程·章） | 题数与来源 | 内容核对 | 是否可接受为容量提示 |
|---|---|---|---|
| `math-calculus-03` 未定式：洛必达法则与泰勒展开（高等数学·第 1 章） | 5 题：`ky-math-limits-indeterminate` 4 题（`-01`～`-04`）+ `ky-math-limits-differential-01` 1 题 | 5 题均为 0·∞、泰勒展开首项抵消、1^∞ 取对数、洛必达条件/失效等；全部落在该点 scope 与 keyPoints 内，无离题题 | **可接受**。确有 5 题集中；若严格限 4 题，可按“洛必达/未定式”与“泰勒展开/幂指函数”拆为两个子点，或保留为 5 题综合组 |
| `math-calculus-07` 连续、间断点与参数讨论（高等数学·第 1 章） | 6 题：`ky-math-limits-continuity` 4 题（`-01`～`-04`）+ `uni-math-limits-continuity` 2 题（`-01`、`-02`） | 全部考连续、间断点分类、分段函数参数、极限式定义函数的连续/可导；`-04` 为多选，其中 B/C 两项实际考零点定理、最值定理（与 `math-calculus-08` 交叉），A/D 仍属连续/可导综合 | **可接受**。6 题确实集中；`-04` 是跨点综合题，宜在迁移时改写/拆项。仅把 `-04` 移到 08 会使 08 变成 6 题，不能单独消除 warning；建议按“概念/间断点”与“参数讨论/可导性”拆点，或明确保留 5–6 题综合组 |
| `math-calculus-08` 闭区间上连续函数的性质（高等数学·第 1 章） | 5 题：`ky-math-limits-closed-interval` 4 题（`-01`～`-04`）+ `uni-math-limits-continuity-03` 1 题 | 5 题均为有界性/最值/介值/零点定理、根的存在与唯一性、二分法；最后一题来自 v1 基础题（零点定理 + 二分法），与该点 scope 直接对应 | **可接受**。确有 5 题集中；可按“定理与反例”与“零点/二分法应用”拆分，或保留为 5 题综合组 |

结论：**3 条 warning 都是真实的容量提示，不是结构错误或映射遗漏**。除这 3 个点外没有其他 >4 题考点；课程考点数 8–24，也未触发工具对 <6 或 >25 考点的警告。warning 点对应的 16 道旧题均已在 `taxonomy-plan.json` 中映射一次，未发现重复映射。

### 4.3 其他 31 个抽查考点（50 题全查）

> 表中“已读旧题”为该目标考点下全部旧题；均为逐题查看题干、选项、答案与参考答案/解析后判断。参考题号后缀以 `～` 表示连续范围（均属同一前缀）。

| # | 组 | 目标考点（课程） | 已读旧题（题数） | 主归属判断 |
|---:|---|---|---|---|
| 1 | A | `math-probability-statistics-13` 假设检验的基本步骤与两类错误（概率论与数理统计） | `qb-v1-uni-math-hypothesis-testing-01`～`-03`（3） | 贴合：p 值含义、显著性水平下的结论、两类错误/效应量均在 scope 内 |
| 2 | B1 | `cs-data-structures-02` 算法与复杂度分析（数据结构） | `qb-v1-tech-algorithm-complexity-02`～`-03`（2） | 贴合：n log n 增长计算、顺序/二分查找与排序复杂度比较 |
| 3 | B1 | `cs-operating-systems-10` 虚拟内存、页面置换与抖动（操作系统） | `qb-v1-ky-cs-operating-systems-03`、`qb-v1-uni-cs-operating-systems-03`（2） | 贴合：LRU 地址转换/缺页率，以及缺页、TLB、抖动缓解 |
| 4 | B2 | `ee-circuit-analysis-03` 电阻的串并联、混联与 Y-Δ 等效（电路分析） | `qb-v1-uni-physics-circuit-analysis-01`～`-02`（2） | 贴合：原 v1 电路题归入电路分析，并联/混联等效电阻计算正确对应 |
| 5 | B2 | `ee-signals-systems-09` 拉普拉斯变换与收敛域（信号与系统） | `qb-v1-ky-ee-signals-systems-02`（1） | 贴合：双边拉普拉斯反变换与收敛域判断 |
| 6 | C1 | `finance-corporate-02` 货币时间价值：复利、终值与现值（公司金融） | `qb-v1-math-compound-interest-01`～`-03`（3） | 贴合；原 v1 数学“复利与指数增长”跨课程调整到公司金融，分派规则与 README/teachingNote 一致 |
| 7 | C1 | `finance-principles-10` 汇率、购买力平价与利率平价（金融学） | `qb-v1-ky-finance-policy-global-01`～`-02`（2） | 贴合：相对购买力平价与抛补利率平价计算 |
| 8 | C2 | `accounting-principles-03` 会计科目、账户与借贷记账法（会计学） | `qb-v1-uni-economics-accounting-bookkeeping-02`～`-03`（2） | 贴合：会计恒等式、借贷分录与月末权益计算 |
| 9 | C2 | `accounting-financial-management-13` 杜邦分析体系与综合财务分析（财务管理） | `qb-v1-ky-accounting-income-analysis-02`、`-04`（2） | `-02` 贴合（ROE 三因子）；`-04` 为综合多选（A/B 偏会计学，C/D 为杜邦与比率分析），`mappingNote` 已说明建议保留 C/D 或改写；**基本合理，综合题见 4.4** |
| 10 | D1 | `psychology-statistics-measurement-11` 信度与效度（心理统计与测量） | `qb-v1-ky-psychology-stat-measurement-04`（1） | 贴合：分半信度、效度类型、项目难度/区分度 |
| 11 | D1 | `psychology-general-15` 社会影响、从众与群体行为（普通心理学） | `qb-v1-ky-psychology-intro-04`、`qb-v1-uni-psychology-social-influence-01`～`-03`（4） | 贴合：从众、服从、社会促进/惰化、群体极化与信息性/规范性影响 |
| 12 | D2 | `education-psychology-07` 认知负荷理论与信息加工学习（教育心理学） | `qb-v1-learning-cognitive-load-01`～`-03`（3） | 贴合；原 `uni-psychology` 认知负荷按 `POINT_GROUP_EXCEPTIONS` 归教育心理学，属分组规则明示的跨组调整 |
| 13 | D2 | `education-history-18` 杜威、现代欧美教育思潮与主要国家现代教育制度（中外教育史） | `qb-v1-ky-education-history-03`（1） | 贴合：赫尔巴特/杜威比较，杜威教育本质、课程教学与思维五步在 scope 内 |
| 14 | E1 | `law-constitution-11` 中央国家机构（宪法学） | `qb-v1-ky-law-jurisprudence-constitution-04`（1） | C/D 项直接对应全国人大/常委会职权，A 项为人大制度、B 项为公民权利；`mappingNote` 已说明跨点并建议改写/拆项；**基本合理，综合题见 4.4** |
| 15 | E1 | `law-criminal-12` 刑罚裁量制度（刑法学） | `qb-v1-ky-law-criminal-02`、`-04`（2） | 贴合：缓刑考验期满与累犯、自首与立功 |
| 16 | E1 | `law-civil-06` 物权变动与善意取得（民法学） | `qb-v1-ky-law-civil-02`（1） | 贴合：借用物无权处分、动产善意取得与赔偿 |
| 17 | E2 | `biology-immunology-11` 疫苗学基础与免疫预防（免疫学） | `qb-v1-uni-biology-immune-response-vaccines-03`（1） | 贴合：灭活疫苗原理、免疫记忆/二次应答、保护效果影响因素 |
| 18 | E2 | `biology-molecular-09` 原核基因表达调控：乳糖操纵子与操纵子模型（分子生物学） | `qb-v1-uni-biology-gene-expression-03`（1） | 第（1）问乳糖操纵子贴合；第（2）（3）问分别涉表观遗传与癌基因（跨 `-11`/`-12`），`mappingNote` 已说明；**综合题见 4.4** |
| 19 | E2 | `biology-genetics-13` Hardy-Weinberg 平衡与群体基因频率（遗传学） | `qb-v1-ky-biology-molecular-genetics-03`（1） | 贴合：HWE 基因频率、携带者频率、近亲婚配影响 |
| 20 | F | `medicine-internal-11` 肾病综合征（内科学） | `qb-v1-ky-medicine-internal-03`（1） | 贴合：诊断标准、“三高一低”、并发症 |
| 21 | F | `medicine-surgery-13` 骨折急救、固定与愈合（外科学） | `qb-v1-ky-medicine-surgery-humanities-03`（1） | 前两问骨折急救与愈合贴合；第（3）问知情同意属人文，`mappingNote` 已说明建议拆出；**综合题见 4.4** |
| 22 | F | `medicine-humanities-03` 知情同意与患者自主权（临床医学人文精神） | `qb-v1-ky-medicine-surgery-humanities-04`（1） | A/B/D 项知情同意与自主决定贴合；C 项隐私保护不在该点 scope 明列范围，`mappingNote` 已说明改写/移出；**综合题见 4.4** |
| 23 | G | `english-05` 传统阅读：细节理解与信息定位（英语） | `qb-v1-ky-english-reading-01`、`-04`（2） | 贴合：细节同义转述；`-04` 多选含细节+推理，`mappingNote` 已说明主归本点 |
| 24 | G | `english-09` 句子翻译：结构转换与忠实表达（英语） | `qb-v1-ky-english-translation-01`、`-02`、`-04`（3） | 贴合：同位语/比较结构、主语从句/被动、让步结构的长句英译汉 |
| 25 | G | `mechanical-materials-mechanics-11` 强度理论与弯扭组合强度计算（材料力学） | `qb-v1-ky-mechanical-materials-mechanics-04`（1） | 跨章综合多选：C 项第三强度理论等效应力直击本点，A/B/D 属扭转、弯曲、压杆稳定；`mappingNote` 已注明“主考点选择待负责人确认”；**主归属偏弱，见 4.4 提示** |
| 26 | G | `mechanical-theoretical-mechanics-10` 动量矩定理与转动惯量（理论力学） | `qb-v1-ky-mechanical-theoretical-mechanics-03`（1） | 贴合：圆盘滑轮转动惯量、定轴转动微分方程、能量/功率 |
| 27 | H1 | `politics-xi-thought-02` 中国式现代化的中国特色、本质要求与重大原则（习近平新时代中国特色社会主义思想概论） | `qb-v1-ky-politics-mao-socialism-04`（1） | 贴合：中国式现代化本质要求；原毛中特合并点按题拆到习思想，对应正确 |
| 28 | H1 | `politics-history-05` 中国共产党成立的历史意义与历史和人民的选择（中国近现代史纲要） | `qb-v1-ky-politics-history-03`（1） | 贴合：近代主要矛盾、救亡探索失败原因、建党意义与历史选择 |
| 29 | H2 | `materials-physical-chemistry-13` 可逆电池、Nernst 方程与电极过程（物理化学） | `qb-v1-ky-materials-physical-chemistry-02`（1） | 贴合：Cu²⁺/Cu 电极 Nernst 方程计算 |
| 30 | H2 | `materials-inorganic-chemistry-08` 配位化合物（无机化学） | `qb-v1-ky-materials-organic-inorganic-04`（1） | 跨课程综合多选：仅 C 项配位化合物直击本点，A/B 属有机、D 属分析；`mappingNote` 明确“迁移时须拆题或改写”；**主归属偏弱，见 4.4 提示** |
| 31 | H2 | `materials-analytical-chemistry-09` 紫外—可见分光光度法（分析化学） | `qb-v1-ky-materials-organic-inorganic-02`（1） | 贴合：比尔定律、稀释倍数与浓度计算 |

### 4.4 综合题/跨点题归属观察（8 道，均已阅读）

以下题目本身横跨多个考点，旧题只能映射一次；方案已通过 `mappingNote` 披露，其中多数明确建议迁移时拆题/改写。**这些不是映射遗漏或重复，但主归属的强度不同：**

| 旧题 | 当前目标考点 | 跨点情况 | 评估与建议 |
|---|---|---|---|
| `qb-v1-ky-mechanical-materials-mechanics-04` | `mechanical-materials-mechanics-11` | 4 个选项分属扭转、弯曲、强度理论、压杆稳定；仅 C 项直击强度理论 | **最弱项之一**；`mappingNote` 自注“主考点选择待负责人确认”。建议定稿前确认：保留为强度理论综合题（迁移时改为纯强度理论多选/拆分）或另设综合复习点 |
| `qb-v1-ky-materials-organic-inorganic-04` | `materials-inorganic-chemistry-08` | A/B 项有机、C 项配位、D 项分析；仅 C 项直击目标点 | **最弱项之一**；`mappingNote` 已明示“须拆题或改写为纯配位化合物题”。迁移时按 A/B/C/D 拆项归有机/无机/分析各点，或改写 |
| `qb-v1-ky-medicine-surgery-humanities-03` | `medicine-surgery-13` | 三问中前两问骨折急救/愈合，第（3）问医患沟通与知情同意 | `mappingNote` 已建议拆出第（3）问；主归属前两问，合理但迁移需拆/改写 |
| `qb-v1-ky-medicine-surgery-humanities-04` | `medicine-humanities-03` | A/B/D 项知情同意，C 项隐私保护；目标 scope 未列隐私 | `mappingNote` 已建议将 C 项改写或移出；迁移时处理即可 |
| `qb-v1-ky-accounting-income-analysis-04` | `accounting-financial-management-13` | 多选：A/B 收入确认与期间费用（偏会计学），C/D 杜邦与流动比率局限（偏财务管理） | `mappingNote` 已建议保留 C/D 或改写为财务分析专项；可接受但需处理 A/B 超范围 |
| `qb-v1-ky-law-jurisprudence-constitution-04` | `law-constitution-11` | A 项人大制度、B 项公民基本权利、C/D 项全国人大及常委会职权 | `mappingNote` 已说明并建议改写 B 项或拆到 `law-constitution-09`；主归属 C/D，基本合理 |
| `qb-v1-uni-biology-gene-expression-03` | `biology-molecular-09` | 三问分别涉乳糖操纵子、DNA 甲基化/组蛋白修饰、原癌基因/抑癌基因，跨 `-09`/`-11`/`-12` | `mappingNote` 已建议按小问拆分或保留综合题；主归属第（1）问，可接受 |
| `qb-v1-ky-math-limits-continuity-04` | `math-calculus-07` | 多选 A/D 连续与可导、无穷小乘有界，B/C 闭区间零点/最值定理（偏 `math-calculus-08`） | 未在 `mappingNote` 单列；属 warning 点内综合题，建议迁移时拆分或将 B/C 项改写为连续/间断点情境 |

### 4.5 抽查结论

- 在 66 道已读旧题中，**未发现“主归属明显错误、必须重映射”的题目**：题干的主题、正确选项涉及的知识与目标考点标题/scope/keyPoints 均有直接对应。
- 8 道跨点综合题（含 warning 中的 `qb-v1-ky-math-limits-continuity-04`）中，2 道（`mechanical-materials-mechanics-11` 的 `-04`、`materials-inorganic-chemistry-08` 的 `-04`）只有 1 个选项直击目标点，主归属明显偏弱；其余 6 道中，`medicine-surgery-13` 与 `medicine-humanities-03` 的多数小问/选项落在目标点，`accounting-financial-management-13`、`law-constitution-11`、`biology-molecular-09`、`math-calculus-07` 则只有部分小问/选项落在目标点（其余跨到相邻考点）。这些均已在 `mappingNote` 中披露（数学 `-04` 除外），属于 README 已提示的“迁移时逐题核对、改写/拆分”范围，**不构成方案级阻塞**。
- 分域结论：数学（含 3 个 warning 点）均贴合；政治中毛中特合并点拆到习思想、近现代史纲题目归类正确；金融/会计中复利跨入公司金融、购买力平价/利率平价归金融学、借贷记账归会计学、杜邦分析归财务管理均合理；心理/教育中信效度、社会影响、认知负荷归教育心理学、Dewey 等归类正确；法学中“法理学与宪法学”合并点按题拆开正确，刑法/民法题目贴合；医学内外科与人文题总体正确，综合题需拆；生物疫苗、HWE 等贴合，分子生物学综合简答需拆；机械与材料题目主题明确，综合多选归属偏弱；英语阅读/翻译均贴合；CS、EE 的抽查题也均贴合。经济学未纳入本轮 66 题的逐题抽查，但已对全部 109 个旧点做“旧点→目标课程/考点”总览核对：`ky-economics` 及 `uni-economics` 的微观/宏观相关旧点均归入微观经济学、宏观经济学对应主题，未见课程级错位（其会计、公司金融等交叉旧点按既定例外归入对应课程）。

## 5. 问题与提示

### 5.1 阻塞问题

**无。** 第一轮独立重算未发现结构错误、ID/章号断裂、标题规则违背、旧点/旧题遗漏或重复映射、CSV 行数不符、输出数字自相矛盾、README 引用缺失等问题；第二轮复核也未发现修订引入的新问题。

### 5.2 非阻塞提示（供定稿与迁移阶段参考）

1. **估算口径与数字边界（README、COURSE-CHAPTERS、MIGRATION-MAP 第 5 节）【已修正并复核】**
   - 第一轮问题：原 README/COURSE-CHAPTERS 只给 2443（按 3 题）/3392（按 4 题）总量估算，未区分逐点容量口径；`MIGRATION-MAP.md` 第 5 节只列“按 4 题”单列，且高等数学列 42、逐点为 46。
   - 第二轮修正与复核：`build-plan.mjs` 已以 `capacityNewQuestions(course, perPoint)` 按考点逐点计算主口径；`taxonomy-plan.json` 的 `stats.estimatedNewQuestionsAt3/4` = **2460/3396**，`estimatedNewQuestionsAt3LowerBound/4LowerBound` = **2443/3392**；独立按 `Σmax(0, k−n)` 重算完全一致。README §0 与 COURSE-CHAPTERS 规模行均改为容量主口径 2460/3396 并标注总量下界 2443/3392，README §8.2 第 2 条同步为 2460/3396；MIGRATION-MAP 第 5 节现有“按 3 题补齐新增 / 按 4 题补齐新增”双列，67/67 行逐行与独立重算一致，两列合计 **2460/3396**，高等数学 **32/46**；表注写明“超过该题量不倒扣”及“2443/3392 为总量下界”。
   - 复核结论：**已修正并复核**。2443/3392 现仅作为下界出现（已扫描 README、COURSE-CHAPTERS、MIGRATION-MAP、COURSE-OUTLINE、PLAN-VALIDATION，相关行均带“下界”语境），不存在新旧口径并存矛盾；题量模板待确认、拆点后需重算的提示仍适用。

2. **综合题主归属与迁移改写（含具体题号）【已复核；迁移/定稿阶段事项】**
   - 第一轮指出 8 道跨考点综合题，其中 `qb-v1-ky-mechanical-materials-mechanics-04` → `mechanical-materials-mechanics-11`、`qb-v1-ky-materials-organic-inorganic-04` → `materials-inorganic-chemistry-08` 仅 1 个选项直击目标点。第二轮复核：README §8.2 第 4 条已增补该 8 道题提示、点名上述两个最弱题号，并链接本报告 §4.4；§0 也增加了独立 QA 摘要与链接。
   - 方案未改动这 8 道题的映射（仍为 404 题各映射一次），与 README 的“迁移前需确认拆题/改写或另设综合点”一致；本轮核对 README 提示、报告 §4.4 与 `mappingNote` 三者内容一致，无新增矛盾。
   - 复核结论：**已复核（已披露）**。8 道题均应在迁移/定稿阶段按报告 §4.4 处理：前述两道最弱题分别需拆题/改写或另设综合点；`qb-v1-ky-math-limits-continuity-04` 建议拆分或改写 B/C 项（`mappingNote` 未单列）；其余 5 道（`qb-v1-ky-medicine-surgery-humanities-03`、`qb-v1-ky-medicine-surgery-humanities-04`、`qb-v1-ky-accounting-income-analysis-04`、`qb-v1-ky-law-jurisprudence-constitution-04`、`qb-v1-uni-biology-gene-expression-03`）建议拆项/改写，或在目标范围卡中明确“综合题”定位；本轮不要求改方案，若未来拆题需按新题数重新核对 404 覆盖口径。

3. **3 条 warning 的定稿处理【已复核】**
   - README §0 已将 warning 表述改为“高等数学第 1 章‘函数、极限与连续’的 3 个考点（未定式、连续与间断、闭区间连续函数性质）承接了 5–6 道旧题”，§8.2 第 4 条相应改为“高等数学第 1 章承接 5–6 道旧题的 3 个考点”；与 `math-calculus-03/07/08` 及 5/6/5 题一致。
   - 三条 warning 仍成立、仍为容量提示。若要求严格每点 ≤4 题，第一轮建议继续适用：`math-calculus-03` 可分为“洛必达/未定式”与“泰勒/幂指”，`math-calculus-07` 可分为“概念/间断点”与“参数/可导性”（仅把 `-04` 移到 08 会让 08 变成 6 题），`math-calculus-08` 可分为“定理与反例”与“零点/二分应用”；拆分后需同步更新统计、CSV/MD 与新增题量估算。
   - 复核结论：**已复核**，不阻塞。

4. **README 文案与引用精度【已修正并复核】**
   - warning 表述已按上述修正；`ky-math-limits` 表述已在 §4 第 4 条与 §8.1 改为“原 `ky-math-limits` 工作区的 9 个极限知识点”，不再按 pointId 前缀误写为 `ky-math-limits-*` 9 个；9 个专项点独立保留的结论不变（`ky-math` 工作区的 `ky-math-limits-differential` 另行映射至 `math-calculus-03` 与 `-10`）。
   - README §7 已新增 `reports/INDEPENDENT-QA.md` 交付物行、§0 增加独立 QA 摘要链接；§8.2 第 4 条已添加 QA 报告 §4.4 链接；这些链接目标均存在，且报告内容与 README 摘要一致（66 题 / 34 考点 / 13 组、8 道综合题）。
   - README 第 10 行对 3 题/4 题估算的引用已改为“见 MIGRATION-MAP 第 5 节”，第 5 节现有两列，引用成立；旧文案（“极限考点承接”“ky-math-limits-*”“按 4 题估算新增题数”“若每考点按 3 题补齐”）在 README、COURSE-CHAPTERS、MIGRATION-MAP、COURSE-OUTLINE、PLAN-VALIDATION 中扫描均为 0。
   - 复核结论：**已修正并复核**。

## 6. 第二轮复核记录（2027-01-01）

### 6.1 本轮触发与核对文件

- 负责人按第一轮非阻塞提示修订方案输出后要求快速复核。当前修订文件时间：`build-plan.mjs` 15:27:00；`taxonomy-plan.json`、`question-migration-map.csv`、`COURSE-CHAPTERS.md`、`COURSE-OUTLINE.md`、`MIGRATION-MAP.md`、`reports/PLAN-VALIDATION.md` 15:27:03；`README.md` 15:27:15。
- 本轮只读核对：`restructure/tools/build-plan.mjs`、`README.md`、`taxonomy-plan.json`、`MIGRATION-MAP.md`、`COURSE-CHAPTERS.md`、`COURSE-OUTLINE.md`、`question-migration-map.csv`、`reports/PLAN-VALIDATION.md`，并重新运行独立脚本；未运行 `build-plan.mjs`，未改动方案、旧题库、草稿或工具。

### 6.2 第二轮独立重算与交叉检查

| 检查项 | 第二轮结果 |
|---|---|
| `build-plan.mjs` 实现 | `capacityNewQuestions(course, perPoint)` 按 `Σmax(0, perPoint − sourceQuestionIds.length)` 逐点计算；`estimatedNewQuestionsAt3/4` 使用该主口径；`estimatedNewQuestionsAt3/4LowerBound` 保留 `points×k − legacyQuestions` |
| `taxonomy-plan.json` 的 `stats` | 2460 / 3396（容量主口径）、2443 / 3392（总量下界）；独立重算与逐点容量、总量公式均一致 |
| 容量口径逐点重算 | 按 3 题 `Σmax(0,3−n)` = **2460**；按 4 题 `Σmax(0,4−n)` = **3396**；与 `plan.stats` 一致 |
| MIGRATION-MAP 第 5 节 | 表头含“按 3 题补齐新增 / 按 4 题补齐新增”两列；67/67 行与独立逐点值逐行一致；两列合计 **2460 / 3396**；高等数学 **32 / 46**；表注明确逐点计算、超量不倒扣、下界 2443/3392 |
| README | §0 已同时给出容量主口径 2460/3396 与总量下界 2443/3392；§8.2 第 2 条为“按容量补齐约 2460 题或 3396 题”；§0 warning 表述、§4/§8.1 的 `ky-math-limits` 工作区表述均已修正；§0 增加独立 QA 摘要、§7 增加 QA 交付物行、§8.2 增加 8 道综合题提示并链接本报告 §4.4 |
| COURSE-CHAPTERS 规模行 | 已更新为“若按每考点容量补齐：每点 3 题需新增 2460 题，每点 4 题需新增 3396 题（总量下界公式为 2443 / 3392 题；题量模板待确认）”，其余 67 课程 / 466 章 / 949 考点明细仍与 plan 逐项一致 |
| 旧表述清除 | “极限考点承接”“ky-math-limits-*”“按 4 题估算新增题数”“若每考点按 3 题补齐”在 README/COURSE-CHAPTERS/MIGRATION-MAP/COURSE-OUTLINE/PLAN-VALIDATION 中均为 0 处；2443/3392 在各文档中均仅在“下界”语境出现 |
| 核心口径保持 | 16 方向 / 67 课程 / 466 章 / 949 考点；109 旧点 / 404 旧题全部且仅映射一次；90 拆分 / 19 一一对应；309 有旧题考点 / 640 新写考点；13 组分派一致；CSV 405 行（404 数据）且题号无重复；草稿与 plan 逐项一致；均与第一轮相同 |
| 综合题提示与 QA 链接 | README §8.2 点名的两个最弱题号及“8 道跨考点综合题”与本报告 §4.4 完全对应；README 中的所有 Markdown 链接（含 QA 报告）目标存在；QA 报告 §4.4 保留不变 |
| 旧目录 | 旧工作区、旧点/旧题仍保持原样；本轮未写入旧目录或其他方案文件 |

### 6.3 第二轮新发现问题

**无。** 未发现修订引入的新数字/引用矛盾、结构变化、映射变化或名称规则变化。核心结构、覆盖和映射与第一轮一致；本轮核对到的内容变化集中在估算口径细化及 README 文案/引用补充。

### 6.4 仍需在后续阶段处理的事项（非阻塞）

- 8 道跨考点综合题（含 `qb-v1-ky-mechanical-materials-mechanics-04`、`qb-v1-ky-materials-organic-inorganic-04` 两道最弱归属）在迁移时拆项/改写或另设综合点；README §8.2 与本报告 §4.4 已明确。
- 3 条 warning（`math-calculus-03/07/08`，5/6/5 题）是否拆点或保留为综合题组，留待负责人确认；若拆点，需按新考点数重算容量缺口。
- 题量模板（3 题/点或 4 题/点、题型组合）仍为 README 已列明的待确认事项；当前两套数字已分别标注为容量主口径与总量下界。

## 7. 最终结论

**PASS（第二轮复核后）。**

独立复核确认：16 方向 / 67 课程 / 466 章 / 949 考点；109 个旧知识点与 404 道旧题全部且仅映射一次；309 个考点有旧题可迁、640 个考点需新写；课程/章/考点 ID 连续无重复；13 组分派与 assignments/inventory 一致；README、JSON、Markdown、CSV 数字与明细互相对应；名称、定位、章节、scope、keyPoints、标题唯一性规则均满足。3 条 warning 经 16 道题全查，确认为容量提示而非结构性错误。抽样 66 道题（34 个考点、13 个组）未发现必须重映射的明显错配。

第二轮复核确认：第一轮 4 组非阻塞提示均已处理并复核——估算口径已修正为容量主口径 **2460/3396**（总量下界保留 **2443/3392**，高等数学 32/46，67 行双列逐项核对一致）；综合题归属已由 README §8.2 增补披露，仍属迁移/定稿阶段确认项；warning 与 `ky-math-limits` 表述已修正；README 已补充独立 QA 链接和 8 道跨点综合题提示。修订未引入新的数字/引用矛盾或结构变化。剩余事项（8 道综合题拆题/改写、3 条 warning 是否拆点、题量模板）均为迁移/定稿阶段确认项，不构成本轮阻塞，建议按本报告 §4.4 与 §5.2 继续处理。
