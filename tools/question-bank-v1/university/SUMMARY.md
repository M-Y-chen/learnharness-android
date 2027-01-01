# 理阶基础题库 v1 · 大学部分（university）交接总览

> 本文件是大学部分负责人（Lead）撰写的**学段级协调总览**，用于一次性看清 6 个工作区的覆盖、校验与验证情况。  
> 各工作区的权威数据与正式交接文件仍在其工作区内：`uni-*/bank/points/*.json`、`bank/<clusterId>.json`、`reports/VALIDATION.md`、`reports/verification/*.md`、`reports/SUMMARY.md`。本文件不包含题目，也不替代任何工作区交付物。

- 学段：大学（`university`）
- 工作区：**6 个**（数学与统计、物理与工程、生命科学、经济与管理、计算机科学、心理学）
- 覆盖知识点：**32/32**；题目数：**96**（single 64 / multi 0 / short 32；basic 32 / standard 64 / challenge 0）
- 结构校验：**6/6 工作区 PASS（0 error / 0 warning）**
- 独立验证：**32/32 点、96/96 题 verified**；issue 0 个；无未关闭问题
- 单选答案字母分布（全学段 64 道单选）：A 17 / B 17 / C 16 / D 14
- 口径：每知识点 3 道基线题（01 基础单选、02 标准单选、03 标准简答）；本轮未追加 multi/challenge；全部题目原创；`generatedAt` 统一为 `2027-01-01`
- 生成日期：2027-01-01

## 一、工作区总览

| 工作区 | 学科 | 知识点 | 题数（single/short；basic/standard） | 校验 | 独立验证 | 单选字母分布 | 交接 |
|---|---|---:|---|---|---|---|---|
| [uni-math](uni-math/reports/SUMMARY.md) | 数学与统计 | 6/6 | 18（12/6；6/12） | PASS 0/0 | 6/6 点、18/18 题 | A3 B4 C3 D2 | [SUMMARY](uni-math/reports/SUMMARY.md) · [VALIDATION](uni-math/reports/VALIDATION.md) |
| [uni-physics](uni-physics/reports/SUMMARY.md) | 物理与工程 | 4/4 | 12（8/4；4/8） | PASS 0/0 | 4/4 点、12/12 题 | A2 B2 C2 D2 | [SUMMARY](uni-physics/reports/SUMMARY.md) · [VALIDATION](uni-physics/reports/VALIDATION.md) |
| [uni-biology](uni-biology/reports/SUMMARY.md) | 生命科学 | 4/4 | 12（8/4；4/8） | PASS 0/0 | 4/4 点、12/12 题 | A2 B2 C2 D2 | [SUMMARY](uni-biology/reports/SUMMARY.md) · [VALIDATION](uni-biology/reports/VALIDATION.md) |
| [uni-economics](uni-economics/reports/SUMMARY.md) | 经济与管理 | 8/8 | 24（16/8；8/16） | PASS 0/0 | 8/8 点、24/24 题 | A4 B4 C4 D4 | [SUMMARY](uni-economics/reports/SUMMARY.md) · [VALIDATION](uni-economics/reports/VALIDATION.md) |
| [uni-cs](uni-cs/reports/SUMMARY.md) | 计算机科学 | 5/5 | 15（10/5；5/10） | PASS 0/0 | 5/5 点、15/15 题 | A3 B2 C3 D2 | [SUMMARY](uni-cs/reports/SUMMARY.md) · [VALIDATION](uni-cs/reports/VALIDATION.md) |
| [uni-psychology](uni-psychology/reports/SUMMARY.md) | 心理学 | 5/5 | 15（10/5；5/10） | PASS 0/0 | 5/5 点、15/15 题 | A3 B3 C2 D2 | [SUMMARY](uni-psychology/reports/SUMMARY.md) · [VALIDATION](uni-psychology/reports/VALIDATION.md) |
| **合计** | **6 学科** | **32/32** | **96（64/32；32/64）** | **6/6 PASS** | **32/32 点、96/96 题** | **A17 B17 C16 D14** | — |

> 校验列“PASS 0/0”表示 0 error / 0 warning。各工作区 `bank/<clusterId>.json` 均由共享校验器 `--write-cluster` 生成。

## 二、知识与题目覆盖

大学部分 32 个知识点全部覆盖，每点 3 道基线题（01 `single/basic`、02 `single/standard`、03 `short/standard`），共 96 题，无缺失、无多余点、无重复题干。知识点清单与逐点题量见各工作区 `reports/VALIDATION.md` 的“按知识点”表与 `reports/SUMMARY.md`。

| 工作区 | 知识点（pointId） |
|---|---|
| uni-math（6） | `uni-math-limits-continuity`、`uni-math-derivative-optimization`、`uni-math-matrix-transformation`、`uni-math-hypothesis-testing`、`math-bayes`、`math-compound-interest` |
| uni-physics（4） | `uni-physics-kinematics-dynamics`、`uni-physics-circuit-analysis`、`uni-physics-stress-strain`、`uni-physics-thermodynamics-entropy` |
| uni-biology（4） | `uni-biology-immune-response-vaccines`、`uni-biology-ecosystem-energy-flow`、`uni-biology-gene-expression`、`uni-biology-cell-signaling` |
| uni-economics（8） | `uni-economics-market-structure`、`uni-economics-game-theory`、`uni-economics-accounting-bookkeeping`、`uni-economics-corporate-finance`、`economics-opportunity-cost`、`economics-supply-demand`、`economics-marginal-utility`、`economics-inflation` |
| uni-cs（5） | `uni-cs-data-structures`、`uni-cs-computer-networks`、`uni-cs-operating-systems`、`uni-cs-machine-learning`、`tech-algorithm-complexity` |
| uni-psychology（5） | `uni-psychology-attention-perception`、`uni-psychology-cognitive-development`、`uni-psychology-social-influence`、`uni-psychology-research-methods`、`learning-cognitive-load` |

## 三、协作与验证分工

写作用域互不重叠：8 位写手按知识点分工只写自己的 `bank/points/<pointId>.json`（数学、经济各拆为 2 人，物理/生物/计算机/心理各 1 人）；全部写完后由负责人运行共享校验器，再派 8 位验证者交叉独立验证，**验证者均未参与其所验证知识点的写作**。

| 工作区 | 写手 | 独立验证者（负责点数） |
|---|---|---|
| uni-math | w-math-a（前 3 点）、w-math-b（后 3 点） | w-physics（前 3 点）、w-econ-a（后 3 点） |
| uni-physics | w-physics | w-math-a（4 点） |
| uni-biology | w-biology | w-psych（4 点） |
| uni-economics | w-econ-a（前 4 点）、w-econ-b（后 4 点） | w-math-b（前 4 点）、w-cs（后 4 点） |
| uni-cs | w-cs | w-econ-b（5 点） |
| uni-psychology | w-psych | w-biology（5 点） |

验证方式：验证者先只读题干/选项（简答只读题干）独立求解并记录，再对照 `answer`/`reference`/`explanation`；对计算题用 Node 脚本复算；逐题检查唯一性、干扰项、简答评分要点、解析一致性、知识点归属、难度、格式与无泄漏。每个知识点均有一份 `reports/verification/<pointId>.md`（共 32 份，见各工作区 `reports/verification/`）。

## 四、质量结论

1. **结构校验**：6 个工作区全部 `PASS（0 error / 0 warning）`；覆盖 32/32 点、96/96 题；基线题型/难度、ID、topic、选项、答案、解析、公式定界符、无占位/禁用内容、无重复题干均通过。报告见各工作区 `reports/VALIDATION.md`。
2. **独立验证**：32/32 点、96/96 题全部 `verified`；正式 issue **0 个**；无需返修或二次复核。验证记录均为“通过（3/3 题 verified，无 issue）”。
3. **修改闭环**：无 issue，无未关闭问题；写手自检阶段的修订已包含在验证时的最终文件中，验证者核对过文件内容/哈希未变。
4. **原创与边界**：全部 `source` 为“原创”，未抄教材/考试/网络题，未使用外部图片/链接；仅写入 `university/` 下 6 个工作区与本总览文件，未修改 `_shared/`、其他学段工作区、App/桌面仓库或 `seed-1.9.4`；未运行 Android Gradle、未部署/发布、未 Git 提交/推送、未做数据库/App 接入。

### 非阻塞观察（均不构成 issue，已写入对应验证记录）

- 数学：复利 03 的等价评分允许中间舍入差异，规范答案以 35,816.95 元为准；极限 03 按第 5 次二分区间的中点得 0.45；假设检验 02 干扰项说明采用逐项文字表述。
- 物理：电路 02 解析中的“（A 项）”“（B 项）”为干扰项数值来源标注，正确项仍为 C；热力学 03 第（4）问以“保持高、低热源温度不变”为前提；应力 03 按题干约定取 $\pi\approx3.14$。
- 生物：免疫 03、基因 03 含大学基础课必要细节，评分以核心要点为准并接受简化/等价表述；生态 03 第（3）问对食物网与自我调节的迁移从宽评分。
- 经济：市场结构 03 的反垄断审查按知识卡口径，可接受合理补充“垄断协议”；会计 03 的漏记按整笔业务未入账口径；机会成本 02 的 D 项结论相同但归因错误；边际效用 03 离散单位无 $MU=0$；通胀 02 按题干近似公式作答，通胀 03 接受按四舍五入 CPI 计算的等价结果。
- 计算机：机器学习 02 的“健康为正类时精确率 99%”混淆点已在解析说明，D 为唯一最合理项；操作系统 03 未展开脏页写回细节；算法复杂度 03 明确问“折半次数”（10 次）。
- 心理：心理学研究方法 03 的假设示例写“大学生”而样本为“大学一年级学生”，参考答案已说明不能直接外推到所有大学生并接受更具体假设，验证者列为非阻塞观察；部分 03 题为 4–5 小问综合简答，难度仍为 standard。

## 五、交付物位置

```text
university/
  SUMMARY.md                          # 本文件：大学部分总览
  uni-math/                           # 同构于其余 5 个工作区
    bank/points/*.json                # 6 个权威题目文件
    bank/uni-math.json                # 校验器生成的汇总
    reports/VALIDATION.md             # 结构校验报告
    reports/verification/*.md         # 6 份独立验证记录
    reports/SUMMARY.md                # 工作区交接总结
  uni-physics/  (4 点 / 12 题)
  uni-biology/  (4 点 / 12 题)
  uni-economics/(8 点 / 24 题)
  uni-cs/       (5 点 / 15 题)
  uni-psychology/(5 点 / 15 题)
```

**未解决问题：无。** 后续统一汇总请以各工作区 `bank/points/*.json` 为权威来源；App 接入、数据库与抽题策略不在本任务范围。

## 六、2027-01-01 新增：考研方向专业工作区扩展包 + 极限专项（`university/kaoyan/`）

> 背景：原大学部分只有 6 个宽口径学科工作区（32 点 / 96 题），学科与专业方向偏少、难度定位在“大学基础”。本轮参照全国硕士研究生招生考试的公共课与主流专业课结构，先梳理专业工作区与知识点，再按考研难度出题。扩展包独立于 6 个 v1 工作区与 `_shared/`，v1 内容与校验结果保持不变。

- 总览与分类：[kaoyan/README.md](kaoyan/README.md) · [kaoyan/TAXONOMY.md](kaoyan/TAXONOMY.md) · [kaoyan/taxonomy.json](kaoyan/taxonomy.json)
- 规模：**17 个工作区**（3 个公共课 + 13 个专业课 + 1 个“考研数学·极限专项强化”）、**77 个知识点**、**308 道考研级原创题**（single 154 / multi 77 / short 77；standard 77 / challenge 231）
- 结构校验：**17/17 工作区 PASS（0 error / 0 warning）**（全量报告：[kaoyan/reports/VALIDATION.md](kaoyan/reports/VALIDATION.md)）
- 独立验证：**77/77 点、308/308 题 verified**；最终阻断性 issue 0；发现并修复的评分要点、解析文字与史实表述问题均已由原验证者复核关闭（详见 [kaoyan/reports/SUMMARY.md](kaoyan/reports/SUMMARY.md)）
- 大学方向合计：**23 个工作区（v1 6 + 考研 17）、109 个知识点（32 + 77）、404 道题（96 + 308）**

| 类型 | 工作区 | 名称 | 知识点 | 题数 |
|---|---|---|---:|---:|
| 公共课 | `ky-math` | 考研数学（数一/二/三） | 5 | 20 |
| 公共课 | `ky-english` | 考研英语（一/二） | 4 | 16 |
| 公共课 | `ky-politics` | 考研政治（101） | 4 | 16 |
| 专业课 | `ky-cs` | 计算机 408 | 5 | 20 |
| 专业课 | `ky-economics` | 经济学（微观+宏观） | 5 | 20 |
| 专业课 | `ky-finance` | 金融 431 | 4 | 16 |
| 专业课 | `ky-accounting` | 会计与财务管理 | 4 | 16 |
| 专业课 | `ky-management` | 管理学 | 4 | 16 |
| 专业课 | `ky-psychology` | 心理学 312 | 4 | 16 |
| 专业课 | `ky-education` | 教育学 311 | 4 | 16 |
| 专业课 | `ky-law` | 法律硕士 398/498 | 4 | 16 |
| 专业课 | `ky-medicine` | 临床医学 306 | 5 | 20 |
| 专业课 | `ky-ee` | 电子信息 | 4 | 16 |
| 专业课 | `ky-mechanical` | 机械工程 | 4 | 16 |
| 专业课 | `ky-materials` | 材料与化学 | 4 | 16 |
| 专业课 | `ky-biology` | 生物学 | 4 | 16 |
| 专项强化 | `ky-math-limits` | 考研数学·极限专项强化 | 9 | 36 |
| **合计** | **17** | — | **77** | **308** |

第二批规划（`taxonomy.json` 的 `roadmap`）：物理学、应用统计（432）、新闻传播、翻译、国际中文教育、历史学（313）、管理类联考（199）、艺术学、农学、哲学等 10 个方向。各专业工作区范围卡、题目、验证记录与交接总结见 `kaoyan/workspaces/<id>/`；**未解决问题：无**。
