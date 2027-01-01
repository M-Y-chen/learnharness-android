# 验证记录 · 物质的分类、化学用语与物质的量（gext-chemistry-basic-language）

- 验证者：gext-v-ch1
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立求解后再打开完整题库对照；本点未提前接触答案。

- **01**：液氯是液态的 $\mathrm{Cl_2}$，只含一种物质，属于纯净物（A）。漂白粉主要含 $\mathrm{CaCl_2}$ 和 $\mathrm{Ca(ClO)_2}$，生理盐水是 $\mathrm{NaCl}$ 水溶液，洁净空气含 $\mathrm{N_2}$、$\mathrm{O_2}$、$\mathrm{CO_2}$ 等多种物质，均为混合物。独立答案：**A**。
- **02**：A 项常温常压下 $V_m>22.4\ \mathrm{L/mol}$，22.4 L $\mathrm{CO_2}$ 的物质的量小于 1 mol，分子数小于 $N_{\mathrm{A}}$，错误；B 项 $n(\mathrm{H_2O})=1.8/18=0.10\ \mathrm{mol}$，每个水分子含 2 个氢原子，$n(\mathrm H)=0.20\ \mathrm{mol}$，氢原子数为 $0.2N_{\mathrm{A}}$，正确；C 项只给浓度未给溶液体积，无法确定 $\mathrm{Na^+}$ 数目，错误；D 项标准状况下水不是气体，11.2 L 水远大于 0.5 mol，错误。独立答案：**B**。
- **03**：（1）实验室没有 480 mL 规格容量瓶，应选 500 mL 容量瓶并按 500 mL 计算：$n(\mathrm{Na_2CO_3})=0.500\ \mathrm L\times0.10\ \mathrm{mol/L}=0.050\ \mathrm{mol}$，$m=0.050\times106=5.3\ \mathrm g$。（2）$M(\mathrm{Na_2CO_3\cdot10H_2O})=106+180=286\ \mathrm{g/mol}$，$m=0.050\times286=14.3\ \mathrm g$。（3）溶液均一，取出 50 mL 后浓度不变：$c(\mathrm{Na_2CO_3})=0.10\ \mathrm{mol/L}$，$c(\mathrm{Na^+})=0.20\ \mathrm{mol/L}$（50 mL 中 $n(\mathrm{Na^+})=0.010\ \mathrm{mol}$）。（4）俯视容量瓶刻度线定容时，实际液面低于刻度线，所加蒸馏水偏少，溶液体积偏小；溶质物质的量不变，由 $c=n/V$ 知浓度偏高。独立答案：500 mL 容量瓶、5.3 g；14.3 g；0.20 mol/L；偏高，液面低于刻度线、$V$ 偏小。
- **04**：A 项纯碱 $\mathrm{Na_2CO_3}$ 由金属阳离子和酸根阴离子构成，属于盐；$\mathrm{CO_3^{2-}}$ 水解使溶液显碱性，酚酞变红，正确。B 项 $^{18}_{8}\mathrm O$ 的质量数为 18、质子数为 8，中子数 $18-8=10$，正确。C 项胶体区别于其他分散系的本质特征是分散质粒子直径在 1～100 nm 之间，丁达尔效应只是胶体的性质之一，错误。D 项酸性氧化物不一定是非金属氧化物（如 $\mathrm{Mn_2O_7}$ 是金属氧化物），非金属氧化物也不一定是酸性氧化物（如 CO 为不成盐氧化物），错误。独立答案：**AB**。
- **05**：受热只有 $\mathrm{NaHCO_3}$ 分解：$2\mathrm{NaHCO_3}\xrightarrow{\Delta}\mathrm{Na_2CO_3}+\mathrm{H_2O}+\mathrm{CO_2}\uparrow$。固体失重 $19.0-15.9=3.1\ \mathrm g$，即生成 $\mathrm{H_2O}$ 与 $\mathrm{CO_2}$ 的总质量；每 2 mol $\mathrm{NaHCO_3}$ 分解失重 $18+44=62\ \mathrm g$，故 $n(\mathrm{NaHCO_3})=2\times3.1/62=0.10\ \mathrm{mol}$，$m=0.10\times84=8.4\ \mathrm g$；$m(\mathrm{Na_2CO_3})=19.0-8.4=10.6\ \mathrm g$，质量分数 $=10.6/19.0\times100\%\approx55.8\%$。独立答案：**C**。

## 对照结果

- `qb-v1-gext-chemistry-basic-language-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，说明液氯只含 $\mathrm{Cl_2}$ 一种物质，并逐一指出漂白粉（$\mathrm{CaCl_2}$ 与 $\mathrm{Ca(ClO)_2}$）、生理盐水（$\mathrm{NaCl}$ 水溶液）、洁净空气（多种气体）为混合物，补充“液氯是纯净物、氯水是混合物”的易混点。四个选项互斥，无第二正确项；basic 定位合适。
- `qb-v1-gext-chemistry-basic-language-02`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，给出 $1.8\div18=0.10\ \mathrm{mol}$、氢原子 0.20 mol 的关键步骤，并逐项说明 A（常温常压 $V_m$ 大于 22.4 L/mol）、C（未给体积）、D（标况下水非气体）的错因；单位与 $N_{\mathrm A}$ 使用规范，无歧义；standard 定位合适。
- `qb-v1-gext-chemistry-basic-language-03`：verified。参考答案与独立解答完全一致：500 mL 容量瓶及理由、5.3 g、14.3 g、0.20 mol/L、偏高及“液面低于刻度线、$V$ 偏小、$n$ 不变”的理由。评分要点分值为 ① 4 分（规格 1＋按 500 mL 计算的理由 1＋$n$ 1＋$m$ 1）＋② 2 分＋③ 2 分＋④ 2 分＋⑤ 2 分＝12 分，含“误按 480 mL 得 13.7 g 不得分”“只答 50 mL 中 $\mathrm{Na^+}$ 为 0.010 mol 而未答浓度最多 1 分”“等价表述同样给分”等规则，可操作；解析与参考答案一致。standard 定位合适。
- `qb-v1-gext-chemistry-basic-language-04`：verified。官方答案 AB，与独立答案一致；题干明确标注“（多选）”；解析以“正确答案：AB。”开头，说明 A（纯碱是盐、水解显碱性）、B（中子数 10）正确，并解释 C（本质特征是粒子直径 1～100 nm，而非丁达尔效应）、D（$\mathrm{Mn_2O_7}$ 与 CO 两个反例）错因。AB 按字母顺序，2 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-basic-language-05`：verified。官方答案 C，与独立答案一致；解析给出差量法全过程（失重 3.1 g、$n(\mathrm{NaHCO_3})=0.10\ \mathrm{mol}$、$m(\mathrm{Na_2CO_3})=10.6\ \mathrm g$、55.8%），并解释 A（44.2%，误把 8.4 g 当作所求碳酸钠质量分数）、B（37.7%，把 3.1 g 失重全部当作 $\mathrm{CO_2}$）、D（77.9%，计算 $n(\mathrm{NaHCO_3})$ 时漏乘计量数 2）的来源；经独立复算，三个干扰项数值均与所述错因吻合。挑战难度（差量法＋质量分数）符合 05 定位。

### 元数据、格式与校验

- 元数据：`module=基本概念与计量`、`title=物质的分类、化学用语与物质的量`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 完全一致；`level=basic`、`recommended=true` 与基础高频点定位相符；`aliases` 6 个（要求 2–6）；`keyPoints` 5 条（要求 4–6），覆盖分类、化学用语、物质的量换算、溶液配制与误差、$N_{\mathrm A}$ 判断；`scope` 与题面范围一致，`examFocus`、`avoid` 准确；`v1Links=[]` 合法；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId`、`categoryTitle`、`pointId`、`topic`（等于 title）、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-basic-language-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 3–5 个；选择题恰 4 项、文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析均以“正确答案：X。”开头并与答案一致；无额外归属字段。
- 答案目标：01=A、02=B、04=AB、05=C，与 `workplan.json` 中 CH-1 的 targets 完全一致；01/02/05 答案字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=gext-chemistry-basic-language,gext-chemistry-ionic,gext-chemistry-redox,gext-chemistry-periodic-bonding,gext-chemistry-sodium-chlorine,gext-chemistry-metals`，结果 PASS（0 error、0 warning；6/6 知识点、30 题）。另以只读脚本独立核对 ID、题型/难度、选项、答案目标、解析前缀、评分要点、禁用词与 `v1Links`，均无异常。
- 内容边界：5 题均落在 `scope`/`keyPoints` 内；05 题虽以 $\mathrm{Na_2CO_3}$、$\mathrm{NaHCO_3}$ 为素材，但考查核心是化学方程式中的物质的量计算（本点 keyPoint 4），属于本点范围；无超纲内容、无图片/外部依赖、题干未暗示答案；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、方程式/计算错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断；无其他影响结论的疑点。
