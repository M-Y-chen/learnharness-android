# 验证记录 · 恒定电流与电路分析（gext-physics-circuits）

- 验证者：gext-v-ph2
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：A 错：$R=\frac UI$ 是电阻的定义式（测量式），导体电阻由材料、长度、横截面积及温度等本身性质决定，与两端电压、电流无关；B 对：电阻由导体本身性质决定，与电压、电流无关；C 错：电流是标量，规定正电荷定向移动的方向为电流方向（金属中自由电子定向移动方向与电流方向相反）；D 错：电阻率是材料本身的属性，由材料种类和温度决定，与导体长度、横截面积无关。独立答案：B。
- **02**：$R_1$、$R_2$ 并联电阻 $R=\frac{R_1R_2}{R_1+R_2}=\frac{6.0\times3.0}{6.0+3.0}=2.0\ \Omega$；由闭合电路欧姆定律 $I=\frac{E}{R+r}=\frac{12}{2.0+1.0}=4.0\ \mathrm{A}$；路端电压 $U=IR=4.0\times2.0=8.0\ \mathrm{V}$（或 $U=E-Ir=12-4.0\times1.0=8.0\ \mathrm{V}$）。独立答案：A。
- **03**：（1）$R_{12}=\frac{6.0\times3.0}{6.0+3.0}=2.0\ \Omega$，外电路总电阻 $R=2.0+1.5=3.5\ \Omega$，$I=\frac{E}{R+r}=\frac{12}{3.5+0.50}=3.0\ \mathrm{A}$。（2）$U=E-Ir=12-3.0\times0.50=10.5\ \mathrm{V}$（或 $U=IR=10.5\ \mathrm{V}$）。（3）并联部分电压 $U_{12}=IR_{12}=3.0\times2.0=6.0\ \mathrm{V}$，$I_2=\frac{U_{12}}{R_2}=\frac{6.0}{3.0}=2.0\ \mathrm{A}$，$P_2=U_{12}I_2=6.0\times2.0=12\ \mathrm{W}$（或 $I_2^2R_2=12\ \mathrm{W}$）。（4）$P_{出}=UI=10.5\times3.0=31.5\ \mathrm{W}$，$P_{总}=EI=12\times3.0=36\ \mathrm{W}$，$\eta=\frac{P_{出}}{P_{总}}=\frac{31.5}{36}=87.5\%$。独立答案：$3.0\ \mathrm{A}$；$10.5\ \mathrm{V}$；$2.0\ \mathrm{A}$、$12\ \mathrm{W}$；$31.5\ \mathrm{W}$、$87.5\%$。
- **04**：A 对：给定电源 $E$、$r$ 一定，外电路电阻 $R$ 增大时 $I=\frac{E}{R+r}$ 减小，$U=E-Ir$ 增大；B 对：外电路断开时 $I=0$，内电压为零，路端电压等于电动势；C 错：输出功率 $P_{出}=\frac{E^2R}{(R+r)^2}$ 在 $R=r$ 时最大，此时效率 $\eta=\frac{R}{R+r}=50\%$；$R>r$ 时 $R$ 增大，输出功率减小而效率增大，故输出功率大时效率不一定高；D 错：纯电阻电路 $P=\frac{U^2}{R}$，对同一电阻，电压越大电功率越大。独立答案：AB。
- **05**：电动机正常运转，为非纯电阻元件，不能对其用 $U=IR_M$ 求电压。电源总功率 $P_{总}=EI=12\times2.0=24\ \mathrm{W}$；电源内阻消耗功率 $P_r=I^2r=2.0^2\times0.50=2.0\ \mathrm{W}$；电动机输入功率 $P_M=P_{总}-P_r=22\ \mathrm{W}$（或电动机两端电压 $U_M=E-Ir=12-2.0\times0.50=11\ \mathrm{V}$，$P_M=U_MI=22\ \mathrm{W}$）；线圈发热功率 $P_{热}=I^2R_M=2.0^2\times0.50=2.0\ \mathrm{W}$；电动机输出机械功率 $P_{机}=P_M-P_{热}=22-2.0=20\ \mathrm{W}$。重物匀速上升时 $P_{机}=mgv$，$v=\frac{20}{1.0\times10}=2.0\ \mathrm{m/s}$。独立答案：D。

## 对照结果

- `qb-v1-gext-physics-circuits-01`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，正确区分电阻定义式与决定因素，说明惯性（电阻）与电压、电流无关，电流为标量、方向规定为正电荷定向移动方向，电阻率与长度、横截面积无关；A、C、D 错因准确；四项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-circuits-02`：verified。官方答案 A（$8.0\ \mathrm{V}$），与独立答案一致；解析以“正确答案：A。”开头，正确求出并联电阻 $2.0\ \Omega$、干路电流 $4.0\ \mathrm{A}$、路端电压 $8.0\ \mathrm{V}$；B（只取 $R_2=3.0\ \Omega$ 得 9.0 V）、C（忽略内阻得 12 V）、D（$Ir=4.0\ \mathrm{V}$，为内电压）的错因和数值均对应；无第二正确项。
- `qb-v1-gext-physics-circuits-03`：verified。参考答案 $I=3.0\ \mathrm{A}$、$U=10.5\ \mathrm{V}$、$I_2=2.0\ \mathrm{A}$、$P_2=12\ \mathrm{W}$、$P_{出}=31.5\ \mathrm{W}$、$\eta=87.5\%$，与独立结果一致；reference 以“参考答案：”开头并含“评分要点：”，分点 2+2+2+2=8 分，说明并联分流求 $I_2$、用 $P_{出}=I^2R$ 求输出功率等等价方法，评分可操作；$U=E-Ir$ 与 $U=IR$ 双路径验算一致，$P_{出}/P_{总}$ 效率定义正确，串并联结构与导线电阻不计条件完整。
- `qb-v1-gext-physics-circuits-04`：verified。官方答案 AB，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：AB。”开头，A（$R$ 增大时 $I$ 减小、$U$ 增大）、B（断路时 $U=E$）正确，C（输出功率最大时 $R=r$、效率 50%；$R>r$ 时输出功率与效率变化方向相反）、D（纯电阻 $P=U^2/R$，同一电阻电压越大功率越大）错误；无第二正确项；目标组合 AB 与 workplan 一致。
- `qb-v1-gext-physics-circuits-05`：verified。官方答案 D（$2.0\ \mathrm{m/s}$），与独立答案一致；解析以“正确答案：D。”开头，先明确电动机为非纯电阻、不能用 $U=IR_M$，再按“电源总功率→内阻损耗→电动机输入功率→线圈发热→机械输出”求 $P_{机}=20\ \mathrm{W}$，由 $P_{机}=mgv$ 得 $v=2.0\ \mathrm{m/s}$；A（把输入功率 22 W 当机械功率）、B（把总功率 24 W 当机械功率）、C（把线圈发热 2.0 W 当机械功率）的来源和数值均准确；理想电流表、匀速提升、不计绳重/摩擦/空气阻力等条件完整，非纯电阻电路与能量守恒综合符合挑战难度。

### 元数据与格式检查

- 元数据：`id=gext-physics-circuits`、`categoryId=gext-physics`、`module=电磁学`、`title=恒定电流与电路分析` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与电路分析的高考核心定位相符；`aliases` 5 个（恒定电流、闭合电路欧姆定律、电阻定律、电功率与焦耳定律、电路动态分析）覆盖检索词；`v1Links=[]` 符合无对应种子点的实际；`scope` 覆盖电流/电阻/电阻率/电动势/内阻概念、电阻定律与串并联、闭合电路欧姆定律、路端电压与外电阻关系、电功/电功率/焦耳定律/电源效率、电路动态分析、含电动机等非纯电阻电路，并排除复杂网络方程、基尔霍夫方程组、交流电路与电容暂态；`keyPoints` 5 条可操作；`examFocus`、`avoid` 与本题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-circuits`、`topic=恒定电流与电路分析`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-circuits-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 4 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，均只涉及高中物理恒定电流与闭合电路共通内容，未使用基尔霍夫方程组、复杂网络等效或交流/暂态；非纯电阻电动机的能量转化处理正确；电路连接关系、电表理想条件、电源参数和单位均完整；无答案泄漏、图片依赖、外链、代码块或禁用占位词。
- 目标与校验：独立核对答案目标 01=B、02=A、04=AB、05=D，全部与 `workplan.json` 的 PH-2 目标一致，且 01/02/05 正确字母互不相同。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-momentum,gext-physics-vibration-wave,gext-physics-thermal,gext-physics-electrostatics,gext-physics-circuits,gext-physics-magnetic-field`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、串并联与闭合电路计算、非纯电阻能量转化、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；未发现影响结论的疑点。
