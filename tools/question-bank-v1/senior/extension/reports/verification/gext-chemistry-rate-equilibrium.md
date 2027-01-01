# 验证记录 · 化学反应速率与化学平衡（gext-chemistry-rate-equilibrium）

- 验证者：gext-v-ch2
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立完成速率、三段式、平衡常数与平衡移动分析后，再打开完整题库对照；本点未提前接触答案或解析。

- **01**：独立答案 **A**。A 项增大反应物浓度，单位体积内活化分子数增多，有效碰撞频率增大，速率加快，正确；B 项催化剂降低活化能、同等加快正逆反应，平衡不移动，错误；C 项化学平衡是动态平衡，正逆速率相等且不为零，错误；D 项对有气体参加的反应，压缩体积增大压强时正、逆反应速率均增大（平衡正向移动），不是逆反应速率减小，错误。
- **02**：独立答案 **B**。平衡时 $n(\mathrm{Z})=0.4\ \mathrm{mol/L}\times2\ \mathrm{L}=0.8\ \mathrm{mol}$，由 X+2Y⇌2Z 得 $\Delta n(\mathrm{X})=0.4\ \mathrm{mol}$、$\Delta n(\mathrm{Y})=0.8\ \mathrm{mol}$。$v(\mathrm{X})=0.4/(2\times5)=0.04\ \mathrm{mol\cdot L^{-1}\cdot min^{-1}}$，B 对；Y 转化率 $0.8/2.0=40\%$，A 错；平衡 X 为 $1.0-0.4=0.6\ \mathrm{mol}$，浓度 $0.6/2=0.3\ \mathrm{mol/L}$，C 错；平衡时 X、Y、Z 分别为 0.6、1.2、0.8 mol，总物质的量 2.6 mol，D 错。
- **03**：（1）生成 $\mathrm{CO_2}$ 0.06 mol，则消耗 CO、$\mathrm{H_2O}$ 各 0.06 mol，生成 $\mathrm{H_2}$ 0.06 mol；$\mathrm{H_2O}$ 转化率 $0.06/0.10=60\%$。容器 1 L，平衡浓度 $c(\mathrm{CO})=c(\mathrm{H_2O})=0.04\ \mathrm{mol/L}$、$c(\mathrm{CO_2})=c(\mathrm{H_2})=0.06\ \mathrm{mol/L}$，$K=(0.06\times0.06)/(0.04\times0.04)=2.25$。（2）再充入 0.10 mol $\mathrm{H_2O(g)}$ 后 $c(\mathrm{H_2O})=0.14\ \mathrm{mol/L}$，$Q=(0.06\times0.06)/(0.04\times0.14)=0.64<2.25$，平衡正向移动，CO 转化率增大；温度不变，K 不变。（3）升温 K 减小，说明平衡逆向移动，正反应放热，$\Delta H<0$；升温时正、逆反应速率均增大，逆反应速率增大更多。
- **04**：独立答案 **ABD**。A 项压缩 $2\mathrm{NO_2}\rightleftharpoons\mathrm{N_2O_4}$ 体系，$\mathrm{NO_2}$ 浓度瞬间增大、颜色变深，随后平衡正移颜色变浅；由 $K_c=c(\mathrm{N_2O_4})/c^2(\mathrm{NO_2})$ 与 N 原子守恒可知最终 $c(\mathrm{NO_2})$ 仍大于原平衡，颜色比原平衡深，正确。B 项恒容充入 He，各反应物、生成物浓度不变，正逆速率均不变，平衡不移动，正确。C 项放热反应升温，正、逆速率均增大，仅逆反应增大更多，错误。D 项催化剂降低活化能、增大单位时间有效碰撞次数，同等加快正逆反应，不改变平衡转化率，正确。
- **05**：独立答案 **C**。平衡时 $n(\mathrm{SO_3})=1.2\ \mathrm{mol}$，则消耗 $\mathrm{SO_2}$ 1.2 mol、$\mathrm{O_2}$ 0.6 mol，平衡时 $\mathrm{SO_2}$ 0.8 mol、$\mathrm{O_2}$ 0.4 mol；$\mathrm{SO_2}$ 转化率 $1.2/2.0=60\%$，A 错。浓度分别为 $c(\mathrm{SO_2})=0.4$、$c(\mathrm{O_2})=0.2$、$c(\mathrm{SO_3})=0.6\ \mathrm{mol/L}$，$K=0.6^2/(0.4^2\times0.2)=11.25$，B 的 5.625 是漏除体积、直接用物质的量计算所得，错误。平衡总物质的量 $0.8+0.4+1.2=2.4\ \mathrm{mol}$，$\mathrm{SO_3}$ 体积分数 $1.2/2.4=50\%$，C 对。改充 2.0 mol $\mathrm{SO_3}$，设逆向反应进度为 $x$ mol，则平衡 $\mathrm{SO_3}=2.0-2x$、$\mathrm{SO_2}=2x$、$\mathrm{O_2}=x$，代入 K 解得 $x=0.4$，$\mathrm{SO_3}$ 转化率 $2x/2.0=40\%$，D 的 60% 错。

## 对照结果

- `qb-v1-gext-chemistry-rate-equilibrium-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，说明浓度对活化分子数与有效碰撞的影响，并逐项指出催化剂不移动平衡、平衡时速率不为零、加压时正逆速率均增大；无第二正确项，basic 定位合适。
- `qb-v1-gext-chemistry-rate-equilibrium-02`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，完整给出 Z 的物质的量、X/Y 的转化量、$v(\mathrm{X})=0.04$、Y 转化率 40%、X 平衡浓度 0.3 mol/L、总物质的量 2.6 mol，逐项排除 A/C/D；单位与三段式准确，standard 定位合适。
- `qb-v1-gext-chemistry-rate-equilibrium-03`：verified。参考答案与独立解答一致：（1）60%、$K=2.25$，浓度代入与近似条件无误；（2）$Q\approx0.64<K$、正向移动、CO 转化率增大、K 不变；（3）$\Delta H<0$、正逆速率均增大且逆反应增大更多。评分要点 ①4＋②3＋③3＝10 分，明确未写 K 单位不扣分及 1 L 下直接代入物质的量的等价处理，可操作；解析与参考一致。standard 定位合适。
- `qb-v1-gext-chemistry-rate-equilibrium-04`：verified。官方答案 ABD，与独立答案一致；题干明确标注“（多选）”；解析以“正确答案：ABD。”开头，说明加压颜色变化及最终浓度比较、恒容充 He 不影响反应物浓度、升温对放热反应正逆速率的影响、催化剂对有效碰撞与平衡转化率的作用；ABD 按字母顺序，3 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-rate-equilibrium-05`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，给出平衡浓度与 $K=11.25$，明确指出 B 的 5.625 系误用物质的量，计算 C 的体积分数 50%，并由等效平衡与 K 方程求得充入纯 $\mathrm{SO_3}$ 时转化率 40%，逐项排除 A/B/D；方程式配平、单位与三段式正确，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json`、`workplan.json` 一致（`module=反应原理`）；`level=advanced`、`recommended=true` 与速率、平衡、$K$ 计算及等效平衡的高频核心定位相符；`aliases` 5 个、`keyPoints` 6 条，`summary/scope/examFocus/avoid` 齐全，覆盖速率定量与影响因素、平衡状态、$K/Q$、勒夏特列原理与三段式计算；`avoid` 明确排除基元反应速率方程、反应级数、活化能定量及图像题；`v1Links=["senior-chemistry-reaction-rate","senior-chemistry-equilibrium"]` 均已在 v1 种子目录核实存在；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=化学反应速率与化学平衡`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-rate-equilibrium-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 4–5 个；选择题恰 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；解析前缀与答案一致；无额外归属字段。
- 答案目标：01=A、02=B、04=ABD、05=C，与 `workplan.json` 的 CH-2 targets 一致；01/02/05 字母 A/B/C 互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...`（CH-2 六点）为 PASS（0 error、0 warning；6/6 点、30 题）；另用只读脚本逐题核对题型/难度、选项、答案目标、解析前缀、评分要点、禁用词、图片/外链与 `v1Links`，均无异常。
- 内容边界：5 题均在本点 scope 内，无速率/平衡图像、基元反应速率方程、反应级数或活化能定量计算；方程式状态与可逆号正确、$K$ 与浓度单位一致；无图片/外部依赖、无答案泄漏或超纲内容。原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、速率/平衡计算错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未进行全网查重，原创性依据 `source=原创` 及题面自编证据判断；其余无影响结论的疑点。
