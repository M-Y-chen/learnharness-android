# 验证记录 · 欧姆定律与电功率（jext-physics-ohm-power）

- 验证者：jext-v1-physics-b
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-physics-ohm-power.json`、`bank/points/jext-physics-ohm-power.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题的 `prompt`/`options`（第 03 题仅读 `prompt`），独立写下答案与关键步骤，并用 Node 实际核算欧姆定律、额定/实际功率、灯丝电阻、串并联等效电阻与焦耳定律；之后才读取 `answer`、`reference`、`explanation` 逐题对照，再核对元数据、格式、答案分布、范围与只读校验。验证期间未改动题库、元数据或其他文件。

## 独立求解摘要

- **01（single/basic）**：独立答案 **C（$20\ \Omega$）**。由 $I=U/R$ 得 $R=U/I=6/0.3=20\ \Omega$。A $0.05$ 为 $I/U$，B $1.8$ 为 $U\times I$，D $180$ 为小数点错误，均错。
- **02（single/standard）**：独立答案 **D（$0.75\ \text{W}$）**。额定状态：$R=U_{\text{额}}^2/P_{\text{额}}=(6\ \text{V})^2/3\ \text{W}=12\ \Omega$；接 $3\ \text{V}$ 时 $P_{\text{实}}=U_{\text{实}}^2/R=(3\ \text{V})^2/12\ \Omega=0.75\ \text{W}$（或 $I=3/12=0.25\ \text{A}$，$P=UI=0.75\ \text{W}$）。A 直接取额定功率 $3\ \text{W}$；B 误按电压减半、功率减半得 $1.5\ \text{W}$；C 在 $0.75\ \text{W}$ 上再除以 2 得 $0.375\ \text{W}$；D 正确。
- **03（short/standard）**：独立答案：
  - （1）额定电压 $2.5\ \text{V}$ 时 $I=0.3\ \text{A}$，$P_{\text{额}}=U_{\text{额}}I_{\text{额}}=2.5\times0.3=0.75\ \text{W}$。
  - （2）$2.0\ \text{V}$ 时 $I=0.26\ \text{A}$，$P_{\text{实}}=2.0\times0.26=0.52\ \text{W}$；实际电压 $2.0\ \text{V}<2.5\ \text{V}$（实际功率 $0.52\ \text{W}<0.75\ \text{W}$），不能正常发光（发光较暗）。
  - （3）正常发光时 $R_{\text{额}}=2.5/0.3\approx8.3\ \Omega$；$2.0\ \text{V}$ 时 $R_{\text{实}}=2.0/0.26\approx7.7\ \Omega$。电压降低使实际功率减小、灯丝温度降低，电阻减小；即灯丝电阻随温度升高而增大（随温度降低而减小），不是定值。
- **04（multi/standard）**：独立答案 **AC**。A 正确：由焦耳定律 $Q=I^2Rt$，热量与电流的平方、电阻和通电时间有关；B 错误：消耗电能 $W=Pt$ 还与通电时间及实际工作状态有关，额定功率大不一定耗电多；C 正确：并联时电压相同，由 $P=U^2/R$，阻值较大的电阻消耗功率较小；D 错误：电功率表示电流做功的快慢，电功才表示做功的多少。
- **05（single/challenge）**：独立答案 **A（$2.4\times10^4\ \text{J}$）**。$S$ 闭合时 $R_2$ 被短路，只有 $R_1$，总电阻小、功率大，为加热挡；$S$ 断开时 $R_1$、$R_2$ 串联，总电阻大、功率小，为保温挡。保温时 $R_{\text{总}}=48.4+193.6=242\ \Omega$，$I=220/242=10/11\ \text{A}\approx0.909\ \text{A}$；$t=10\ \text{min}=600\ \text{s}$；$Q_1=I^2R_1t=(10/11)^2\times48.4\times600=2.4\times10^4\ \text{J}$。B 为保温挡总功 $W=UIt=1.2\times10^5\ \text{J}$；C 为 $R_2$ 上热量 $9.6\times10^4\ \text{J}$；D 为误把 $R_1$ 两端电压当作 $220\ \text{V}$ 的 $6.0\times10^5\ \text{J}$；A 正确。

## 对照结果

### 01 · `qb-v1-jext-physics-ohm-power-01`

- 结论：**verified**
- 答案一致：`answer=["C"]`，与独立答案 C 一致；解析以“正确答案：C。”开头。
- 唯一性与干扰项：$R=20\ \Omega$；A、B、D 分别为误用 $I/U$、误乘 $U\times I$、小数点错误，解析均准确；C 唯一。
- 解析核对：欧姆定律变形与代入正确，与答案一致。
- 难度与范围：basic；欧姆定律一步计算，对应 keyPoint 1；题干自包含、无图。

### 02 · `qb-v1-jext-physics-ohm-power-02`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D 一致；解析以“正确答案：D。”开头。
- 唯一性与干扰项：先求 $R=12\ \Omega$，再由 $P=U^2/R$ 得 $0.75\ \text{W}$；A、B、C 分别为直接取额定功率、按电压正比于功率、重复除以 2，解析的错因与数值准确；D 唯一。
- 解析核对：额定状态求电阻、实际状态求功率，以及 $P=I^2R$ 的路径均一致；题干明确“不考虑温度对灯丝电阻的影响”，与 `avoid` 要求一致。
- 难度与范围：standard；额定功率与实际功率的转换，对应 keyPoint 3；题干自包含、无图。

### 03 · `qb-v1-jext-physics-ohm-power-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，三问分别给出 $0.75\ \text{W}$；$0.52\ \text{W}$ 且不能正常发光；$8.3\ \Omega$、$7.7\ \Omega$ 及灯丝电阻随温度降低而减小，与独立求解一致；按题意保留一位小数。
- 评分要点核对：（1）$P=UI$ 与 $0.75\ \text{W}$ 2 分；（2）$0.52\ \text{W}$ 2 分、正常发光判断及理由 1 分；（3）两个电阻各 1 分、温度与电阻关系 2 分；合计 9 分。注明其他等价表述给分、未保留一位小数酌情扣分，评分可操作，覆盖全部设问。
- 数据与解析核对：$2.5\ \text{V}$、$0.3\ \text{A}$ 对应 $R=8.33\ \Omega$；$2.0\ \text{V}$、$0.26\ \text{A}$ 对应 $R=7.69\ \Omega$；随电压、功率降低，温度降低、电阻减小，数据物理上自洽（灯丝电阻并非常数）。思路、易错点（把 $2.0\ \text{V}$ 时电流与 $2.5\ \text{V}$ 相乘、把额定电阻用于所有电压）与参考一致。
- 条件与安全：题干交代规范连接、开关断开、滑片置于最大阻值处；电流 $0.3\ \text{A}$、电压 $2.5\ \text{V}$ 属常规小灯泡实验范围；不考虑电表影响已说明；无超量程或危险操作。
- 难度与范围：standard；测小灯泡电功率的数据处理、额定/实际功率与温度对电阻的影响，对应 keyPoints 3、6；题干自包含、无图。

### 04 · `qb-v1-jext-physics-ohm-power-04`

- 结论：**verified**
- 答案一致：`answer=["A","C"]`，与独立答案 AC 一致；题干标注“（多选）”，解析以“正确答案：AC。”开头。
- 完整性与干扰项：A（焦耳定律）与 C（并联功率与电阻反比）正确；B（额定功率大耗电必多）忽略时间与实际状态，D（功率表示做功多少）混淆功率与电功，均确错；解析对 B、D 的纠正准确。
- 解析核对：$Q=I^2Rt$、$P=U^2/R$、$W=Pt$、功率物理意义均正确，与答案一致。
- 难度与范围：standard；电功率、焦耳定律、并联电路功率比较，对应 keyPoints 3、5；题干标注多选、自包含、无图。

### 05 · `qb-v1-jext-physics-ohm-power-05`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A 一致；解析以“正确答案：A。”开头。
- 唯一性与干扰项：保温挡 $R_{\text{总}}=242\ \Omega$、$I=10/11\ \text{A}$、$Q_1=2.4\times10^4\ \text{J}$；B 为总功 $1.2\times10^5\ \text{J}$、C 为 $R_2$ 热量 $9.6\times10^4\ \text{J}$、D 为误用 $220\ \text{V}$ 加在 $R_1$ 上的 $6.0\times10^5\ \text{J}$，解析的数值与错因均准确；A 唯一。
- 解析核对：挡位判断（$S$ 闭合仅 $R_1$ 为高温/加热挡，$S$ 断开串联为低温/保温挡）、串联电流、焦耳定律与 $10\ \text{min}=600\ \text{s}$ 换算均正确。
- 安全与范围说明：$S$ 与 $R_2$ 并联、闭合时将 $R_2$ 短路，是该电饭锅电路的挡位切换（局部短路），并非电源短路或违规操作；$R_1$、$R_2$ 均为纯电阻，题干明确不计温度对电阻的影响，未出现电动机等非纯电阻的复杂分配，符合 `avoid`。题干用文字给出电路连接，条件充分、无图。
- 难度与范围：challenge；需先判断挡位、求串联电流，再用焦耳定律求指定电阻的热量，对应 keyPoints 2、3、5；属初中电热综合，未涉及复杂一元二次方程极值；难度匹配。

## 元数据核对

- **标识与计划**：`id=jext-physics-ohm-power`、`categoryId=jext-physics`、`title=欧姆定律与电功率` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true`；`aliases` 5 个（欧姆定律、电功率、焦耳定律、额定功率、测小灯泡电功率），在 2–6 个范围内；`v1Links=["junior-physics-series-parallel-circuits"]`，为指南所列真实 v1 ID；`summary` 准确；`keyPoints` 6 条（4–6）；无 TODO、待补充、外部链接、图片或占位内容。
- **scope/keyPoints/avoid 与题组对应**：01→KP1；02→KP3；03→KP3、KP6；04→KP3、KP5；05→KP2、KP3、KP5。`scope` 所列欧姆定律、额定与实际功率、串并联总电阻与分配、电功/电功率、焦耳定律、纯电阻电热、测小灯泡电功率均有题对应；`avoid` 所列非纯电阻复杂分配、交流电、变压器、复杂极值求解、超量程/危险操作均未出现；额定/实际功率与温度影响均已明确说明。
- **抽样说明（不构成 issue）**：`scope`/KP2 的并联等效电阻计算与电流分配、KP4 的电能单位（焦与千瓦时）换算及 $W=UIt=Pt$ 的独立计算未单独设题（05 用到串联等效电阻与总功作干扰项）；KP3 的安全范围/挡位分析通过 05 体现。5 题容量下属正常抽样，元数据表述准确，不影响本点 5 题合规与 verified。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为物理分类第 10 个知识点。按指南第 5 节公式：01 应为 C、02 应为 D、04 应为 AC、05 应为 A；实际答案分别为 C、D、AC、A，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各 4 个互异 A–D 选项、仅 1 个正确项；04 题干标注“（多选）”、4 个选项、2 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：AC。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致，均解释了主要干扰项。
- **文本与格式**：`source` 均为“原创”；`tags` 为 2–4 个（均在 2–5 范围）；ID 为 `qb-v1-jext-physics-ohm-power-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对；本组 30 题与物理分类其余 6 点合计 60 题题干互不重复（Node 检查），无“如图”依赖。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-physics-pressure-buoyancy,jext-physics-work-energy,jext-physics-circuits,jext-physics-ohm-power,jext-physics-electromagnetism,jext-physics-experiments`，结果 **PASS（0 error，0 warning）**；`--only` 范围内分类覆盖 1/1、知识点覆盖 6/6、题目 30（single 18 / multi 6 / short 6；basic 6 / standard 18 / challenge 6）。本点 5 题全部计入。另以 Node 审计题干/选项/解析/元数据、答案分布与禁用词，6 点均 OK。

## 修复与复核

无需修复。5/5 题 verified，无 issue；上述抽样说明为非阻断观察。本轮仅写入 `reports/verification/` 下 6 份物理验证记录（本文件为其中之一），未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。复核方式：对当前文件重新读取、重跑独立核算与只读校验，结果一致。验证者：jext-v1-physics-b；复核日期：2027-01-01。
