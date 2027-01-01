# 验证记录 · 交变电流与电磁波（gext-physics-ac-em）

- 验证者：gext-v-ph3
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再对照官方答案、参考答案与解析；未参与本点写作。）

- **01**：由 $u=U_m\sin\omega t$ 得 $U_m=220\sqrt{2}\ \mathrm{V}$，有效值 $U=\frac{U_m}{\sqrt{2}}=220\ \mathrm{V}$；角频率 $\omega=100\pi\ \mathrm{rad/s}$，频率 $f=\frac{\omega}{2\pi}=\frac{100\pi}{2\pi}=50\ \mathrm{Hz}$。对照：把最大值当有效值得 A、B；把 $\omega$ 当 $f$ 得 100 Hz（D）。独立答案：C。
- **02**：理想变压器 $\frac{U_1}{U_2}=\frac{n_1}{n_2}$，$U_2=220\times\frac{220}{1100}\ \mathrm{V}=44\ \mathrm{V}$；副线圈接纯电阻 $R=11\ \Omega$，$I_2=\frac{U_2}{R}=\frac{44}{11}\ \mathrm{A}=4.0\ \mathrm{A}$，$P_2=U_2I_2=176\ \mathrm{W}$；由 $P_1=P_2$ 得 $I_1=\frac{176}{220}\ \mathrm{A}=0.80\ \mathrm{A}$，或由 $\frac{I_1}{I_2}=\frac{n_2}{n_1}=\frac15$ 得 $I_1=0.80\ \mathrm{A}$。对照：误用匝数比平方得 0.16 A，把副线圈电流当原线圈电流得 4.0 A，把电流比反用（$\times5$）得 20 A。独立答案：D。
- **03**：（1）$U_2=U_1\frac{n_2}{n_1}=450\times50\ \mathrm{V}=2.25\times10^4\ \mathrm{V}$；升压变压器输入、输出功率均为 $P=45\ \mathrm{kW}$，$I_2=\frac{P}{U_2}=\frac{45\times10^3}{2.25\times10^4}\ \mathrm{A}=2.0\ \mathrm{A}$。（2）$P_{\text{损}}=I_2^2R_0=(2.0)^2\times250\ \mathrm{W}=1.0\times10^3\ \mathrm{W}=1.0\ \mathrm{kW}$；$P_{\text{用户}}=P-P_{\text{损}}=45\ \mathrm{kW}-1.0\ \mathrm{kW}=44\ \mathrm{kW}$。（3）$\Delta U=I_2R_0=2.0\times250\ \mathrm{V}=500\ \mathrm{V}$，降压变压器输入电压 $U_3=U_2-\Delta U=2.25\times10^4-500=2.20\times10^4\ \mathrm{V}$，$\frac{n_3}{n_4}=\frac{U_3}{U_4}=\frac{22000}{220}=\frac{100}{1}$。校验：用户电流 $I_4=\frac{P_{\text{用户}}}{U_4}=\frac{44\times10^3}{220}\ \mathrm{A}=200\ \mathrm{A}$，而 $I_3=I_2=2.0\ \mathrm{A}$，$\frac{n_3}{n_4}=\frac{I_4}{I_3}=\frac{200}{2.0}=100$，与电压比一致；$P_{\text{损}}$ 不能用 $\frac{U_2^2}{R_0}$（$U_2$ 不是输电线电阻两端电压）。独立答案：$U_2=2.25\times10^4\ \mathrm{V}$、$I_2=2.0\ \mathrm{A}$；$P_{\text{损}}=1.0\ \mathrm{kW}$、$P_{\text{用户}}=44\ \mathrm{kW}$；$n_3:n_4=100:1$。
- **04**：A 错：正弦式交变电流有效值为最大值的 $\frac{1}{\sqrt{2}}$ 倍，不是 $\sqrt{2}$ 倍。B 对：理想变压器依赖电磁感应，原线圈中需有变化的电流，不能改变恒定直流电压。C 对：输送功率一定时 $I_{\text{线}}=\frac{P}{U}$，提高输电电压可减小线电流，$P_{\text{损}}=I_{\text{线}}^2R_{\text{线}}$ 随之减小。D 对：电磁波可在真空传播，真空中所有电磁波速度均为 $c$。独立答案：BCD。
- **05**：$E_m=NBS\omega=100\times0.50\times0.020\times100\ \mathrm{V}=100\ \mathrm{V}$。从线圈平面与磁场垂直的位置（中性面，磁通量最大 $\Phi_1=BS$）开始计时，转过 $\frac14$ 周期后线圈平面与磁场平行，$\Phi_2=0$，故 $\Delta\Phi=BS=0.50\times0.020\ \mathrm{Wb}=0.010\ \mathrm{Wb}$；$q=\bar I\Delta t=\frac{N\Delta\Phi}{R}=\frac{100\times0.010}{10}\ \mathrm{C}=0.10\ \mathrm{C}$。求热量必须用有效值：$E=\frac{E_m}{\sqrt{2}}=50\sqrt{2}\ \mathrm{V}$，周期 $T=\frac{2\pi}{\omega}=\frac{\pi}{50}\ \mathrm{s}$，一个周期内 $Q=\frac{E^2}{R}T=\frac{(50\sqrt{2})^2}{10}\times\frac{\pi}{50}\ \mathrm{J}=10\pi\ \mathrm{J}\approx31.4\ \mathrm{J}$。对照：B 项用峰值算热量得 $20\pi\ \mathrm{J}$；C 项把 $\Delta\Phi$ 错算为 $2BS$ 得 $q=0.20\ \mathrm{C}$；D 项按半个周期算热量得 $5\pi\ \mathrm{J}$。独立答案：$0.10\ \mathrm{C}$，$10\pi\ \mathrm{J}$，即 A。

## 对照结果

- `qb-v1-gext-physics-ac-em-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，$U_m=220\sqrt{2}\ \mathrm{V}\to U=220\ \mathrm{V}$、$\omega=100\pi\to f=50\ \mathrm{Hz}$ 推导正确；A、B（最大值当有效值）、D（忽略 $2\pi$ 误取 100 Hz）错因准确；选项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-ac-em-02`：verified。官方答案 D（$0.80\ \mathrm{A}$），与独立答案一致；解析以“正确答案：D。”开头，$U_2=44\ \mathrm{V}$、$I_2=4.0\ \mathrm{A}$、$P_2=176\ \mathrm{W}$、$I_1=0.80\ \mathrm{A}$ 计算链完整，匝数比方向正确；A（0.16 A，误用匝数比平方）、B（4.0 A，副线圈电流）、C（20 A，电流比反用）的来源均准确；无第二正确项。
- `qb-v1-gext-physics-ac-em-03`：verified。参考答案与独立结果完全一致：$U_2=2.25\times10^4\ \mathrm{V}$、$I_2=2.0\ \mathrm{A}$、$P_{\text{损}}=1.0\ \mathrm{kW}$、$P_{\text{用户}}=44\ \mathrm{kW}$、$n_3:n_4=100:1$；reference 以“参考答案：”开头并含“评分要点：”，各得分点 $2+2+2+2+1+1=10$ 分，覆盖三问；认可先求 $U_3$ 或用用户电流反求匝数比的等价方法，并明确 $\frac{U_2^2}{R_0}$ 的错误，评分可操作；理想变压器、线电阻 250 Ω、升压比 1:50、用户电压 220 V 等条件完整，线损、电压损失与匝数比前后自洽，无超纲。
- `qb-v1-gext-physics-ac-em-04`：verified。官方答案 BCD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：BCD。”开头；A（有效值与最大值关系写反）错误，B（不能变恒定直流）、C（高压输电减小线损）、D（真空中所有电磁波速度均为 $c$）正确；答案完整、无第二正确项；目标组合 BCD 与 `workplan.json` 一致。
- `qb-v1-gext-physics-ac-em-05`：verified。官方答案 A（$0.10\ \mathrm{C}$，$10\pi\ \mathrm{J}$），与独立答案一致；解析以“正确答案：A。”开头，正确区分“求电荷量用 $\Delta\Phi$ 与平均电动势”和“求热量用有效值”，$E_m=100\ \mathrm{V}$、$\Delta\Phi=BS$、$q=0.10\ \mathrm{C}$、$Q=\frac{E^2}{R}T=10\pi\ \mathrm{J}$ 均正确；B（峰值算热量 20π）、C（$\Delta\Phi=2BS$ 得 0.20 C）、D（半周期得 5π）错因和数值准确；条件完整，电荷量与热量综合属于本点范围内，挑战难度合适。

### 元数据与格式检查

- 元数据：`id=gext-physics-ac-em`、`categoryId=gext-physics`、`module=电磁学`、`title=交变电流与电磁波` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true` 与交变电流核心内容定位相符；`aliases` 5 个（正弦交流电、交变电流的有效值、理想变压器、远距离输电、电磁场与电磁波）覆盖检索词；`v1Links=["physics-wave-frequency"]` 为真实存在的 senior v1 知识点 ID；`scope` 覆盖正弦交流电产生、瞬时值、峰值与有效值、周期频率、理想变压器、远距离输电及麦克斯韦电磁场理论与电磁波谱，并排除非正弦有效值积分、三相交流电、LC 振荡微分方程和复杂定量推导；`keyPoints` 5 条可操作；`examFocus`、`avoid` 与题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-ac-em`、`topic=交变电流与电磁波`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-ac-em-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 4～5 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 3 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析均以“正确答案：X。”开头并与答案一致；未发现答案泄漏、图片、外链、代码块或禁用占位词。
- 内容边界：逐题核查，均只涉及高中交变电流、理想变压器、远距离输电与电磁波基本内容；05 用 $NBS\omega$、平均电动势求电荷量、有效值求热量，均在本点 keyPoints 与高中范围；无三相电、非正弦有效值积分、LC 微分方程或超纲定量推导。
- 目标与校验：独立核对答案目标 01=C、02=D、04=BCD、05=A，与 `workplan.json` 中 PH-3（n=14）目标一致，且 01/02/05 正确字母 C、D、A 互不相同；运行 `node extension/tools/validate-extension.mjs --only=gext-physics-induction,gext-physics-ac-em,gext-physics-optics,gext-physics-modern,gext-physics-experiments,gext-physics-comprehensive`，结果 PASS（0 error，warning 0；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。
- 原创与重复检查：扩展题库 810 题题干逐字比对未发现重复；与工作区 v1 物理 15 题的题干和选项拼接文本作字符二元组相似度检查，本题组最高约 0.16，属学科通用表述，未发现抄录迹象；5 题解析均针对本题数值和选项个别化编写。未做全网检索（见不确定项）。
- 分类级备注：物理 18 个点中 `recommended=true` 有 17 个（94.4%），高于指南“建议每科约 60%–80%”的参考区间；PH-3 六个点中 5 个为 true、综合建模为 false，逐点看本题组 5 个 true 均属高考高频核心内容，定位合理。该比例属分类级口径问题，供负责人统筹，不影响本题点结论。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、有效值与峰值的使用场景、理想变压器与远距离输电计算及匝数比方向、04 题多选完整性、05 题电荷量与热量综合、挑战难度、元数据与格式；5 题均 verified，本题点通过。

不确定项：未做全网查重，原创性依据 `source=原创`、题面与解析的内部证据以及与扩展题库、v1 物理题的比对判断；01 题以表达式给出瞬时电压，未依赖图像，符合元数据 avoid 的约定；未发现其他影响结论的疑点。
