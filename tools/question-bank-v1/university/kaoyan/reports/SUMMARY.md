# 理阶考研方向扩展题库（university/kaoyan）交接总结

- 扩展包：大学考研方向专业工作区（`university/kaoyan/`）
- 分类依据：[TAXONOMY.md](../TAXONOMY.md) · 机器可读定义：[taxonomy.json](../taxonomy.json) · 使用说明：[README.md](../README.md)
- 工作区：**17/17**（3 个公共课 + 13 个专业课 + 1 个专项强化）
- 知识点：**77/77**；题目数：**308**（single 154 / multi 77 / short 77；basic 0 / standard 77 / challenge 231）
- 结构校验：**17/17 工作区 PASS（0 error / 0 warning）**
- 独立验证：**77/77 点、308/308 题 verified**；最终阻断性 issue 0；全部 issue 已修复并复核关闭
- 全量单选答案字母分布：A 39 / B 41 / C 38 / D 36
- 未解决问题：无
- 生成日期：2027-01-01
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 一、工作区总览

| # | 工作区 | 专业工作区 | 类型 | 知识点 | 题数 | 校验 | 独立验证 | 写手 | 验证者 |
|---:|---|---|---|---:|---:|---|---|---|---|
| 1 | [ky-math](../workspaces/ky-math/reports/SUMMARY.md) | 考研数学（数学一/二/三） | 公共课 | 5/5 | 20 | PASS 0/0 | 5/5 点、20/20 题 | kw-math | kw-psychology |
| 2 | [ky-english](../workspaces/ky-english/reports/SUMMARY.md) | 考研英语（英语一/英语二） | 公共课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-english | kw-medicine |
| 3 | [ky-politics](../workspaces/ky-politics/reports/SUMMARY.md) | 考研政治（101 思想政治理论） | 公共课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-politics | kw-english |
| 4 | [ky-cs](../workspaces/ky-cs/reports/SUMMARY.md) | 计算机学科专业基础（408） | 专业课 | 5/5 | 20 | PASS 0/0 | 5/5 点、20/20 题 | kw-cs | kw-math |
| 5 | [ky-economics](../workspaces/ky-economics/reports/SUMMARY.md) | 经济学（微观与宏观） | 专业课 | 5/5 | 20 | PASS 0/0 | 5/5 点、20/20 题 | kw-economics | kw-cs |
| 6 | [ky-finance](../workspaces/ky-finance/reports/SUMMARY.md) | 金融学综合（431） | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-math | kw-psychology |
| 7 | [ky-accounting](../workspaces/ky-accounting/reports/SUMMARY.md) | 会计与财务管理 | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-cs | kw-math |
| 8 | [ky-management](../workspaces/ky-management/reports/SUMMARY.md) | 管理学 | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-economics | kw-cs |
| 9 | [ky-psychology](../workspaces/ky-psychology/reports/SUMMARY.md) | 心理学专业基础（312） | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-psychology | kw-law |
| 10 | [ky-education](../workspaces/ky-education/reports/SUMMARY.md) | 教育学专业基础（311） | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-medicine | kw-economics |
| 11 | [ky-law](../workspaces/ky-law/reports/SUMMARY.md) | 法律硕士（398/498） | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-law | kw-politics |
| 12 | [ky-medicine](../workspaces/ky-medicine/reports/SUMMARY.md) | 临床医学综合能力（306 西医） | 专业课 | 5/5 | 20 | PASS 0/0 | 5/5 点、20/20 题 | kw-medicine | kw-economics |
| 13 | [ky-ee](../workspaces/ky-ee/reports/SUMMARY.md) | 电子信息（信号、电路与通信） | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-english | kw-medicine |
| 14 | [ky-mechanical](../workspaces/ky-mechanical/reports/SUMMARY.md) | 机械工程（力学与机械设计） | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-politics | kw-english |
| 15 | [ky-materials](../workspaces/ky-materials/reports/SUMMARY.md) | 材料与化学 | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-law | kw-politics |
| 16 | [ky-biology](../workspaces/ky-biology/reports/SUMMARY.md) | 生物学 | 专业课 | 4/4 | 16 | PASS 0/0 | 4/4 点、16/16 题 | kw-psychology | kw-law |
| 17 | [ky-math-limits](../workspaces/ky-math-limits/reports/SUMMARY.md) | 考研数学·极限专项强化 | 专项强化 | 9/9 | 36 | PASS 0/0 | 9/9 点、36/36 题 | kw-math / kw-psychology | kw-english / kw-cs |
| **合计** | **17 个工作区** | — | **3 公共课 + 13 专业课 + 1 专项** | **77/77** | **308** | **17/17 PASS** | **77/77 点、308/308 题** | — | — |

> 校验列“PASS 0/0”表示 0 error / 0 warning。每个工作区 `bank/<workspaceId>.json` 均由 `validate-kaoyan.mjs --write-cluster` 生成；全量汇编为 `bank/university-kaoyan.json`。

## 二、分类与知识点

本轮先按考研公共课与主流专业课梳理出 16 个专业工作区、68 个知识点，另设 1 个考研数学·极限专项强化工作区（9 个知识点），共 17 个工作区、77 个知识点；再由 `taxonomy.json` 与 `workspaces/<id>/points/*.md` 固定范围。完整知识点清单、范围摘要、不考边界与关联 v1 工作区见 [TAXONOMY.md](../TAXONOMY.md) 第 4–5 节。

- 公共课（3）：考研数学（数一/二/三）、考研英语（一/二）、考研政治（101）。
- 专业课（13）：计算机 408、经济学、金融 431、会计与财务管理、管理学、心理学 312、教育学 311、法律硕士 398/498、临床医学 306、电子信息、机械工程、材料与化学、生物学。
- 专项强化（1）：考研数学·极限专项强化（`ky-math-limits`）——极限的概念与性质、无穷小与无穷大及其比较、极限计算、未定式、积分型极限、数列极限、连续与间断、存在性证明、闭区间上连续函数的性质 9 个知识点，形成完整的极限与连续专项。
- 各校自命题科目差异较大，本扩展包取共同核心；不声称覆盖任一院校的全部自命题范围，具体以招生单位当年公布为准。
- 第二批路线（`taxonomy.json` 的 `roadmap`）：物理学、应用统计 432、新闻传播、翻译、国际中文教育、历史学 313、管理类联考 199、艺术学、农学、哲学等 10 个方向。
- 大学方向合计：**6 个 v1 工作区 + 17 个考研工作区 = 23 个工作区；32 + 77 = 109 个知识点；96 + 308 = 404 道题**（v1 与考研扩展包各自独立校验、独立汇总）。

## 三、一轮完整验证与修订闭环

- 写手 8 人、验证者 8 人交叉分工：每位写手写 2 个工作区（4–5 点/区），每位验证者独立验证 2 个未参与写作的工作区；极限专项由 kw-math 写 5 点、kw-psychology 写 4 点，kw-english、kw-cs 交叉验证。验证者先盲解、后对照答案，计算题用 Node 脚本复算，逐点写入 `reports/verification/<pointId>.md`。
- 结构校验（`--write-report --write-cluster --require-verification`）结果：**17/17 工作区 PASS（0 error / 0 warning）**，77 个知识点文件、308 题、77 份验证记录；全量报告见 [VALIDATION.md](VALIDATION.md)。
- 独立验证：77/77 点、308/308 题 `verified`；无未关闭 issue。

### 已修复并由验证者复核关闭的问题（7 个工作区）

- **ky-management**（1 处评分要点 issue）：组织行为 03 评分要点③“至少 3 项得 2 分（每项 0.5 分）”分值不一致 → 改为“至少 4 项得 2 分（每项 0.5 分；答出 3 项得 1.5 分）”，验证者复核通过。
- **ky-ee**（2 处解析文字 issue + 1 处顺手建议）：数字 02 的 D 项不符处由 AB=11 改为 AB=10；模拟 03 常见错误“Q 点上移”改为“Q 点下移（向截止区移动）”；数字 01 补码说明改为“连同符号位一起按位取反加 1”。验证者复核通过。
- **ky-politics**（2 条非阻塞建议采纳）：历史 03 的“正确的革命道路”改为“正确的前进方向”（3 处）；马原 03 等价表述补充“以矛盾特殊性/具体问题具体分析为核心”的给分说明。验证者复核通过。
- **ky-law**（2 条非阻塞建议采纳）：法制史 01/03/04 的十恶源流三处改为“北齐重罪十条 → 隋《开皇律》正式确立 → 唐律沿袭完善”；刑法 03 改为“实行终了的中止”。验证者复核通过。
- **ky-cs**（2 条非阻塞建议采纳）：线性 03 的 WPL 易错点表述、计组 03 的 Cache 位宽易错点表述已修订。验证者复核通过。
- **ky-math-limits**（2 处解析/评分口径 issue）：①未定式 02 的 D 项 $-\frac23$ 错因归因改为“$x^4$ 项系数计算错误（如把 $\cos(2x)$ 或 $e^{-2x^2}$ 的 $x^4$ 项系数误算为 $\frac43$）”；②概念与性质 03 的 ε 取值评分范围收紧为 $0<\varepsilon\le A/2$（等价表述 $0<k\le 1/2$），避免把只能推出局部为正的取值误判为能证明 $f(x)>A/2$。两处均由原验证者复核通过。
- **ky-mechanical**（1 条非阻塞建议采纳）：机械原理 01 的干扰项错因改写为可复算的具体数值来源（$P_L=7$、高副按两个约束、漏减高副）。验证者复核通过。

### 保留为记录的非阻塞观察（未改动题库，不影响入库）

- **ky-economics**：生产 03 参考答案可补 P>90 分支检验；IS-LM 03、福利 03 的评分点与题干显式小问对应可再明确。
- **ky-finance**：公司金融 03 回收期判断以项目寿命 5 年为隐含基准，可在题干另设最高可接受回收期。
- **ky-accounting**：4 处比较符号使用纯文本（不影响渲染与理解）；应收周转率按题干唯一营业收入口径。
- **ky-medicine**：内科 02 解析“尚未完全正常”可改为“回落至正常范围下限”。
- **ky-english**：R-02、R-04 两处英文措辞可更直白；写作范文段落安排不构成问题。
- **ky-materials**：四氨合铜构型按考研无机通行口径限定；简答未设数字分值；MS-03 允许多种等价计数过程。
- **ky-management**：可补充勒温/科特变革步骤与班组长管理培训；均为内容增强建议。
- **ky-education / ky-psychology / ky-math / ky-law / ky-politics / ky-biology / ky-ee / ky-mechanical**：重点复核项与等价表述均已在验证记录中说明；无遗留问题。

详见各工作区 `reports/verification/*.md` 与 `reports/SUMMARY.md`。

## 四、交付物

```text
university/kaoyan/
  README.md                          # 扩展包使用说明
  TAXONOMY.md                        # 分类依据、17 个工作区、77 个知识点、后续路线
  taxonomy.json                      # 机器可读定义
  tools/
    build-point-cards.mjs            # 生成范围卡与工作区 README
    validate-kaoyan.mjs              # 结构校验与汇总生成
    build-summaries.mjs              # 生成各工作区 SUMMARY
  workspaces/<workspaceId>/
    README.md
    points/<pointId>.md              # 77 份范围卡
    bank/points/<pointId>.json       # 77 个权威题目文件、308 题
    bank/<workspaceId>.json          # 17 个校验器生成的工作区汇总
    reports/VALIDATION.md            # 17 份校验报告
    reports/verification/<pointId>.md# 77 份独立验证记录
    reports/SUMMARY.md               # 17 份工作区交接总结
  bank/university-kaoyan.json        # 全量扩展汇总（校验器生成）
  reports/VALIDATION.md              # 全量校验报告（校验器生成）
  reports/SUMMARY.md                 # 本文件
```

校验命令（任意目录）：

```powershell
# 单工作区
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-math --write-report --write-cluster

# 全量（收尾，要求 0 error 且验证记录齐全）
node university/kaoyan/tools/validate-kaoyan.mjs --write-report --write-cluster --require-verification
```

## 五、边界与说明

- 仅写 `university/kaoyan/`（及更新大学部分总览 `university/SUMMARY.md`）；未改 `_shared/`、6 个大学 v1 工作区、其他学段工作区、App/桌面仓库或 `seed-1.9.4`。
- 未运行 Gradle/构建、未部署/发布、未做数据库/App 接入、未 Git 提交/推送。
- 全部题目原创；不复制考研真题、教材、培训机构题目或网络题；题目字段不含外部链接、图片、品牌、机构名、真实个人信息；医学/法律/金融题不构成诊疗、法律或投资建议。
- 政治方向只考稳定基本理论、基本判断与重要历史事件；未使用未核实的时政数字、会议日期或领导人语录。
- 分类仅用于内容组织，不代表官方考试大纲；具体院校、年份的科目与范围以当年招生单位公布为准。

**未解决问题：无。** 后续统一汇总可按需读取 `workspaces/*/bank/points/*.json` 或 `bank/university-kaoyan.json`；是否并入 App 内容与数据库由 1.9.5 汇总对话决定。
