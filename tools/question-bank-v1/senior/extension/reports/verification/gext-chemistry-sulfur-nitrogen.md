# 验证记录 · 硫、氮及其化合物（gext-chemistry-sulfur-nitrogen）

- 验证者：gext-v-ch2
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立完成答案、方程式配平与电子守恒计算后，再打开完整题库对照；本点未提前接触答案或解析。

- **01**：独立答案 **B**。A 项硫在空气中燃烧生成 $\mathrm{SO_2}$，不能直接生成 $\mathrm{SO_3}$，错误；B 项常温下铁遇浓硫酸钝化，表面致密氧化膜阻止反应继续，可用铁制容器盛装，正确；C 项浓硫酸与 $\mathrm{NH_3}$ 反应生成铵盐，不能干燥氨气，错误；D 项反应为 $3\mathrm{NO_2}+\mathrm{H_2O}=2\mathrm{HNO_3}+\mathrm{NO}$，N 元素由 +4 价歧化为 +5 价和 +2 价，$\mathrm{NO_2}$ 不是酸性氧化物，错误。
- **02**：独立答案 **A**。A 项 $\mathrm{SO_2}$ 与品红结合生成不稳定无色物质，加热后分解恢复红色，正确；B 项 $\mathrm{SO_2}$ 通入 $\mathrm{BaCl_2}$ 溶液，不能生成稳定的 $\mathrm{BaSO_3}$（盐酸酸性强于亚硫酸），无白色沉淀，错误；C 项过量铁粉将 $\mathrm{Fe^{3+}}$ 还原为 $\mathrm{Fe^{2+}}$，溶液呈浅绿色而非黄色，错误；D 项铜与稀硝酸生成无色 $\mathrm{NO}$，在管口遇空气才变为红棕色，不能直接观察到红棕色气体，错误。
- **03**：（1）$2\mathrm{SO_2}+\mathrm{O_2}\rightleftharpoons 2\mathrm{SO_3}$（催化剂、加热）；用水吸收 $\mathrm{SO_3}$ 放热剧烈，易形成酸雾，吸收不充分，用 98.3% 浓硫酸吸收可避免酸雾。（2）$n(\mathrm{SO_2})=2.24/22.4=0.10\ \mathrm{mol}$，$n(\mathrm{NaOH})=0.100\ \mathrm{L}\times1.0\ \mathrm{mol/L}=0.10\ \mathrm{mol}$，按 1:1 反应：$\mathrm{SO_2}+\mathrm{NaOH}=\mathrm{NaHSO_3}$，溶质为 $\mathrm{NaHSO_3}$。（3）$2\mathrm{NH_4Cl}+\mathrm{Ca(OH)_2}\xrightarrow{\Delta}\mathrm{CaCl_2}+2\mathrm{NH_3}\uparrow+2\mathrm{H_2O}$；向下排空气法收集，管口湿润红色石蕊试纸变蓝（或蘸浓盐酸玻璃棒靠近产生白烟）即已集满。（4）$\mathrm{NO_2}+\mathrm{NO}+2\mathrm{NaOH}=2\mathrm{NaNO_2}+\mathrm{H_2O}$。两种气体各 0.10 mol，恰好完全反应，消耗 $\mathrm{NaOH}$ 0.20 mol；$\mathrm{NO_2}$ 中 N 由 +4→+3 得 0.10 mol 电子，NO 中 N 由 +2→+3 失 0.10 mol 电子，转移电子 0.10 mol。
- **04**：独立答案 **ABC**。A 项 $\mathrm{Cu}+2\mathrm{H_2SO_4}(\text{浓})\xrightarrow{\Delta}\mathrm{CuSO_4}+\mathrm{SO_2}\uparrow+2\mathrm{H_2O}$，一部分硫酸被还原为 $\mathrm{SO_2}$（氧化性），一部分生成硫酸盐（酸性），正确；B 项常温铁、铝遇浓硝酸钝化，可用其容器盛装，正确；C 项铵盐与碱共热制氨气，正确；D 项 $\mathrm{SO_2}$ 使溴水褪色是还原性：$\mathrm{SO_2}+\mathrm{Br_2}+2\mathrm{H_2O}=\mathrm{H_2SO_4}+2\mathrm{HBr}$，不是漂白性，错误。
- **05**：独立答案 **D**。$n(\mathrm{Cu})=19.2/64=0.30\ \mathrm{mol}$，完全溶解失电子 $0.30\times2=0.60\ \mathrm{mol}$；$n(\text{混合气体})=8.96/22.4=0.40\ \mathrm{mol}$。设 $\mathrm{NO_2}$、NO 分别为 $x$、$y$：$x+y=0.40$、$x+3y=0.60$，解得 $x=0.30\ \mathrm{mol}$、$y=0.10\ \mathrm{mol}$。故 $\mathrm{NO_2}:\mathrm{NO}=3:1$、$\mathrm{NO_2}$ 体积分数 $0.30/0.40=75\%$，B 错、D 对；转移电子为 0.60 mol，A 错；参加反应的硝酸为 $2n(\mathrm{Cu(NO_3)_2})+n(\mathrm{NO_2})+n(\mathrm{NO})=0.60+0.40=1.00\ \mathrm{mol}$，C 错。

## 对照结果

- `qb-v1-gext-chemistry-sulfur-nitrogen-01`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，正确解释钝化，并逐项指出 A（产物为 $\mathrm{SO_2}$）、C（不能干燥 $\mathrm{NH_3}$）、D（氧化还原反应、非酸性氧化物）的错因；四个选项互斥，无第二正确项；basic 定位合适。
- `qb-v1-gext-chemistry-sulfur-nitrogen-02`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，说明品红褪色与加热复原、$\mathrm{BaSO_3}$ 在酸性条件下不稳定、过量铁将 $\mathrm{Fe^{3+}}$ 还原为 $\mathrm{Fe^{2+}}$、稀硝酸生成 NO 等要点；所给铁与稀硝酸、铜与稀硝酸方程式均配平并有条件/状态标注；无第二正确项，standard 定位合适。
- `qb-v1-gext-chemistry-sulfur-nitrogen-03`：verified。参考答案与独立解答逐问一致：催化氧化方程式配平、可逆号与条件正确；98.3% 浓硫酸吸收理由正确；1:1 生成 $\mathrm{NaHSO_3}$ 的判断及 0.10 mol 计算正确；氨气制取方程式配平、条件与气体符号完整，验满操作—现象—结论对应；$\mathrm{NO_2}+\mathrm{NO}+2\mathrm{NaOH}=2\mathrm{NaNO_2}+\mathrm{H_2O}$ 原子与电荷守恒，0.20 mol NaOH、转移 0.10 mol 电子的电子守恒分析正确。评分要点 ①3＋②2＋③3＋④4＝12 分，分点给分、等价表述（如 (4) 写离子方程式）与扣分规则可操作；解析与参考答案一致。standard 定位合适。
- `qb-v1-gext-chemistry-sulfur-nitrogen-04`：verified。官方答案 ABC，与独立答案一致；题干明确标注“（多选）”；解析以“正确答案：ABC。”开头，给出浓硫酸反应方程式及氧化性/酸性分析、钝化、氨气制法与 $\mathrm{SO_2}$ 还原性方程式，准确排除 D；ABC 按字母顺序，3 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-sulfur-nitrogen-05`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，完整给出 Cu 失电子、混合气体物质的量与电子守恒方程、$x=0.30$、$y=0.10$ 的求解，并分别说明 A（应 0.60 mol）、B（应 3:1）、C（应 1.00 mol）的错因；计算与单位准确，challenge 的多步守恒计算定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json`、`workplan.json` 一致（`module=物质结构与元素化合物`）；`level=basic`、`recommended=true` 与硫、氮高频基础知识定位相符；`aliases` 6 个、`keyPoints` 5 条，`summary/scope/examFocus/avoid` 齐全；`scope` 覆盖 SO2/SO3、浓硫酸、NOx、NH3/铵盐、HNO3 的性质、转化、尾气吸收及环境问题，`avoid` 明确排除复杂含氧酸盐、工业工艺参数与超范围计算；`v1Links=["senior-chemistry-redox"]` 已在 v1 种子目录核实存在；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=硫、氮及其化合物`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-sulfur-nitrogen-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 4–5 个；选择题恰 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；解析前缀与答案一致；无额外归属字段。
- 答案目标：01=B、02=A、04=ABC、05=D，与 `workplan.json` 的 CH-2 targets 一致；01/02/05 字母 B/A/D 互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...`（CH-2 六点）为 PASS（0 error、0 warning；6/6 点、30 题）；另用只读脚本逐题核对题型/难度、选项、答案目标、解析前缀、评分要点、禁用词、图片/外链与 `v1Links`，均无异常。
- 内容边界：5 题均落在本点 scope 内，围绕硫、氮重要化合物性质、方程式、实验现象与电子守恒计算；未涉及复杂含氧酸盐或工业工艺参数，无图片/外部依赖、无答案泄漏或超纲内容。原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、方程式配平/电子转移/计算错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未进行全网查重，原创性依据 `source=原创` 及题面自编证据判断；其余无影响结论的疑点。
