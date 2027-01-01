# 验证记录 · 压强与浮力（jext-physics-pressure-buoyancy）

- 验证者：jext-v1-physics-b
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-physics-pressure-buoyancy.json`、`bank/points/jext-physics-pressure-buoyancy.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题的 `prompt`/`options`（第 03 题仅读 `prompt`），独立写下答案与关键步骤，并用 Node 逐项核算数值、单位与受力方向；之后才读取 `answer`、`reference`、`explanation` 逐题对照，再核对元数据、格式、答案分布、范围与只读校验。验证期间未改动题库、元数据或其他文件。

## 独立求解摘要

- **01（single/basic）**：独立答案 **B（$2000\ \text{Pa}$）**。物块平放，$F=G=20\ \text{N}$；棱长 $10\ \text{cm}=0.1\ \text{m}$，受力面积 $S=(0.1\ \text{m})^2=0.01\ \text{m}^2$；$p=F/S=20/0.01=2000\ \text{Pa}$。A 为 $20/0.1=200\ \text{Pa}$，C 为把压力数值当作压强，D 为 $20000\ \text{Pa}$，均错。
- **02（single/standard）**：独立答案 **A（$1.6\ \text{N}$）**。$V=200\ \text{cm}^3=2.0\times10^{-4}\ \text{m}^3$，$m=\rho V=0.8\times10^3\times2.0\times10^{-4}=0.16\ \text{kg}$，$G=mg=1.6\ \text{N}$。$\rho_{\text{木}}<\rho_{\text{水}}$，木块静止时漂浮，$F_{\text{浮}}=G=1.6\ \text{N}$。若误用浸没法，$F_{\text{浮}}=\rho_{\text{水}}gV=2.0\ \text{N}$（B）；C 为 $2.0-1.6=0.4\ \text{N}$；D 数量级错误。
- **03（short/standard）**：独立答案：
  - （1）$p_1=\rho_{\text{水}}gh_1=1.0\times10^3\times10\times0.20=2000\ \text{Pa}$；$S=200\ \text{cm}^2=0.02\ \text{m}^2$，$F_1=p_1S=2000\times0.02=40\ \text{N}$。
  - （2）放入木块前，$V_{\text{水}}=Sh_1=0.02\times0.20=4.0\times10^{-3}\ \text{m}^3$，$G_{\text{水}}=1.0\times10^3\times4.0\times10^{-3}\times10=40\ \text{N}$；$F_2=4+40=44\ \text{N}$，$p_2=44/0.02=2200\ \text{Pa}$。
  - （3）木块漂浮，$F_{\text{浮}}=G_{\text{木}}=0.8\ \text{N}$；$V_{\text{排}}=0.8/(1.0\times10^3\times10)=8\times10^{-5}\ \text{m}^3=80\ \text{cm}^3$；$\Delta h=80/200=0.4\ \text{cm}$，$h_2=20.4\ \text{cm}=0.204\ \text{m}$；水对容器底压力 $F_{\text{水}}'=1.0\times10^3\times10\times0.204\times0.02=40.8\ \text{N}$；容器对桌面压力 $F_3=4+40.8=44.8\ \text{N}$（整体法：$4+40+0.8=44.8\ \text{N}$），$p_3=44.8/0.02=2240\ \text{Pa}$。物块密度 $0.8\ \text{g/cm}^3$，漂浮时浸入 $80\ \text{cm}^3<100\ \text{cm}^3$，自洽；水深上升 $0.4\ \text{cm}$，题干已说明水未溢出。
- **04（multi/standard）**：独立答案 **ABC**。A 正确：同种液体深度越大压强越大，坝体上窄下宽；B 正确：潜水艇靠水舱充排水改变自身重力实现浮沉；C 正确：浸没后 $V_{\text{排}}$ 与 $\rho_{\text{液}}$ 不变，浮力与深度无关（未触底）；D 错误：机翼上方空气流速大、压强小，下方流速小、压强大，选项把关系说反。
- **05（single/challenge）**：独立答案 **D（$1800\ \text{Pa}$）**。$V_{\text{水}}=100\ \text{cm}^2\times10\ \text{cm}=1000\ \text{cm}^3=1.0\times10^{-3}\ \text{m}^3$，$G_{\text{水}}=10\ \text{N}$，$G_{\text{容}}=6\ \text{N}$。物块全浸没，$V_{\text{排}}=200\ \text{cm}^3=2.0\times10^{-4}\ \text{m}^3$，$F_{\text{浮}}=1.0\times10^3\times10\times2.0\times10^{-4}=2\ \text{N}$；细线拉力 $T=4-2=2\ \text{N}$，物块对水向下的作用力为 $2\ \text{N}$（手不接触容器）。桌面压力 $F=6+10+2=18\ \text{N}$，$p=18/0.01=1800\ \text{Pa}$。整体法：$6+10+4-2=18\ \text{N}$。A 漏掉物块影响（$1600\ \text{Pa}$），B 多计重力与浮力（$2200\ \text{Pa}$），C 只加物块重力（$2000\ \text{Pa}$），均错。

## 对照结果

### 01 · `qb-v1-jext-physics-pressure-buoyancy-01`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案 B 一致；`explanation` 以“正确答案：B。”开头。
- 唯一性与干扰项：B 为 $2000\ \text{Pa}$；A、C、D 的计算错因（面积误取、忽略面积、数量级）在解析中均准确；无第二正确项。
- 解析核对：$F=G$、面积换算、$p=F/S$ 步骤完整，与答案一致。
- 难度与范围：basic；固体压强直接计算，对应 keyPoint 1；题干自包含、无图。

### 02 · `qb-v1-jext-physics-pressure-buoyancy-02`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A 一致；解析以“正确答案：A。”开头。
- 唯一性与干扰项：A 为漂浮浮力 $1.6\ \text{N}$；B 为全浸没浮力 $2.0\ \text{N}$，C 为 $0.4\ \text{N}$，D 为 $16\ \text{N}$，均确错；解析准确指出 B 的“全浸没”错因及 C 的相减错因。
- 解析核对：质量、重力、漂浮条件、$F_{\text{浮}}=G$ 层次清楚，与答案一致。
- 难度与范围：standard；需先由密度判浮沉再求浮力，对应 keyPoints 3、4；题干自包含、无图。

### 03 · `qb-v1-jext-physics-pressure-buoyancy-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，三问结果分别为 $2000\ \text{Pa}$、$40\ \text{N}$；$2200\ \text{Pa}$；$2240\ \text{Pa}$，与独立求解一致；液面上升量、整体法均给出，计算与单位正确。
- 评分要点核对：①液体压强与容器底压力共 2 分；②水的重力、容器对桌面压力与压强共 2 分；③漂浮判断、排开体积/液面上升/整体法、最终压强共 4 分；合计 8 分。注明“其他等价方法同样给分”“漏写单位酌情扣分”，评分可操作，覆盖全部设问。
- 解析核对：“水对容器底”与“容器对桌面”两条主线、木块对水向下作用力、漏加容器自重/漏计木块影响等易错点均与参考答案一致。
- 条件与自洽性：圆柱形容器壁厚不计，内底面积即受力面积；木块密度 $0.8\ \text{g/cm}^3$、漂浮浸入 $80\ \text{cm}^3$；$V_{\text{排}}=80\ \text{cm}^3$ 与 $100\ \text{cm}^3$ 木块体积相容；水深升至 $20.4\ \text{cm}$ 且题干明确水未溢出；数据自洽、条件充分。
- 难度与范围：standard；压强、浮力、整体法综合，对应 keyPoints 1、3、4、5；未依赖装置图。

### 04 · `qb-v1-jext-physics-pressure-buoyancy-04`

- 结论：**verified**
- 答案一致：`answer=["A","B","C"]`，与独立答案 ABC 一致；题干标注“（多选）”，解析以“正确答案：ABC。”开头。
- 完整性与干扰项：A、B、C 均正确且完整；D 的流速—压强关系颠倒，确错。解析对潜水艇、浸没后浮力不变、机翼升力均解释准确。
- 解析核对：与答案一致；A 的液体压强依据、B 的重力改变、C 的 $V_{\text{排}}$ 不变均正确。
- 难度与范围：standard；压强、浮力应用与流体压强定性判断。D 涉及“流速大压强小”的定性关系，属初中压强应用；`avoid` 只排除伯努利方程定量计算，不排除此定性判断，未超范围；题干自包含、无图。

### 05 · `qb-v1-jext-physics-pressure-buoyancy-05`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D 一致；解析以“正确答案：D。”开头。
- 唯一性与干扰项：D 为 $1800\ \text{Pa}$；A、B、C 分别为 $1600$、$2200$、$2000\ \text{Pa}$，对应漏物块、重力和浮力双计、只加物块重力三种错因，解析均准确。细线拉力 $2\ \text{N}$、物块对水向下 $2\ \text{N}$、手对细线向上 $2\ \text{N}$ 的方向关系正确，$18\ \text{N}$ 唯一。
- 解析核对：整体法与隔离法结论一致；未将手的外部拉力误计入桌面压力，与答案一致。
- 难度与范围：challenge；需区分物块重力、浮力、绳拉力与桌面压力，对应 keyPoints 5、6；属初中压强浮力综合，未涉及弹簧测力计或滑轮组合；题干自包含、无图。

## 元数据核对

- **标识与计划**：`id=jext-physics-pressure-buoyancy`、`categoryId=jext-physics`、`title=压强与浮力` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true`；`aliases` 5 个（压强、液体压强、浮力、阿基米德原理、物体浮沉条件），在 2–6 个范围内；`v1Links=["junior-physics-density"]`，为指南所列真实 v1 ID；`summary` 准确；`keyPoints` 6 条（4–6）；无 TODO、待补充、外部链接、图片或占位内容。
- **scope/keyPoints/avoid 与题组对应**：01→KP1；02→KP3、KP4；03→KP1、KP3、KP4、KP5；04→KP1、KP2、KP4；05→KP5、KP6。`scope` 所列固体压强、液体压强、阿基米德原理、浮沉条件、容器底与桌面压力区分、综合计算均有题对应；`avoid` 所列伯努利定量计算、帕斯卡液压计算、浮力与测力计/滑轮复杂组合、气体压强复杂计算均未出现，题 05 的细线提物块不属于被排除的测力计/滑轮组合。
- **抽样说明（不构成 issue）**：`scope`/KP2 的连通器与大气压测量、KP3 的浮力产生原因与称重法、KP4 的轮船与密度计未单独设题；压力作用效果的影响因素也未单独设实验题（04 A 涉及液体压强应用）。5 题容量下属正常抽样，元数据表述准确，不影响本点 5 题合规与 verified。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为物理分类第 7 个知识点。按指南第 5 节公式：01 应为 B、02 应为 A、04 应为 ABC、05 应为 D；实际答案分别为 B、A、ABC、D，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各 4 个互异 A–D 选项、仅 1 个正确项；04 题干标注“（多选）”、4 个选项、3 个正确项；无“以上都对/都不对”等组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：ABC。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致，均解释了主要干扰项。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–4 个；ID 为 `qb-v1-jext-physics-pressure-buoyancy-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对；本组 30 题与物理分类其余 6 点合计 60 题题干互不重复（Node 检查），无“如图”依赖。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-physics-pressure-buoyancy,jext-physics-work-energy,jext-physics-circuits,jext-physics-ohm-power,jext-physics-electromagnetism,jext-physics-experiments`，结果 **PASS（0 error，0 warning）**；`--only` 范围内分类覆盖 1/1、知识点覆盖 6/6、题目 30（single 18 / multi 6 / short 6；basic 6 / standard 18 / challenge 6）。本点 5 题全部计入。另以 Node 审计题干/选项/解析/元数据、答案分布与禁用词，6 点均 OK。

## 修复与复核

无需修复。5/5 题 verified，无 issue；上述抽样说明为非阻断观察。本轮仅写入 `reports/verification/` 下 6 份物理验证记录（本文件为其中之一），未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。复核方式：对当前文件重新读取、重跑独立核算与只读校验，结果一致。验证者：jext-v1-physics-b；复核日期：2027-01-01。
