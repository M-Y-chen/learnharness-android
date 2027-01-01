# 验证记录 · 静电场与带电粒子在电场中的运动（gext-physics-electrostatics）

- 验证者：gext-v-ph2
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：A 错：电场强度为零处电势不一定为零（如等量同种正电荷连线的中点，场强为零而电势为正）；B 错：电势为零处场强不一定为零（如等量异种电荷连线的中垂线，电势为零而场强不为零）；C 对：沿电场线方向电势逐渐降低；D 错：场强大小与电势高低无必然对应关系。独立答案：C。
- **02**：A（+4.0 nC）与 B（−9.0 nC）异号，合场强为零的点只能在二者连线的延长线上、且靠近电荷量较小的 A，即 A 的左侧。设该点到 A 的距离为 $d$，则到 B 的距离为 $6.0+d$，令场强大小相等：$k\frac{4.0\times10^{-9}}{d^2}=k\frac{9.0\times10^{-9}}{(6.0+d)^2}$，即 $\frac{2.0}{d}=\frac{3.0}{6.0+d}$，解得 $d=12\ \mathrm{m}$，故 $x=-12\ \mathrm{m}$。方向与唯一性核验：A 左侧 A 的场强向左、B 的场强向右，可抵消；A、B 之间两场强均向右，不能抵消；B 右侧两场强方向相反，但 $E_B/E_A=\frac94\left(\frac{x}{x-6.0}\right)^2>1$，不能抵消。独立答案：D。
- **03**：（1）加速过程由动能定理 $qU_1=\frac12mv_0^2$，$v_0=\sqrt{2\frac qm U_1}=\sqrt{2\times1.0\times10^8\times5000}=1.0\times10^6\ \mathrm{m/s}$。（2）偏转电场 $E=\frac{U_2}{d}=\frac{200}{0.040}=5.0\times10^3\ \mathrm{V/m}$；$a=\frac qm E=1.0\times10^8\times5.0\times10^3=5.0\times10^{11}\ \mathrm{m/s^2}$。（3）$t=\frac{L}{v_0}=\frac{0.20}{1.0\times10^6}=2.0\times10^{-7}\ \mathrm{s}$，$y=\frac12at^2=\frac12\times5.0\times10^{11}\times(2.0\times10^{-7})^2=1.0\times10^{-2}\ \mathrm{m}=0.010\ \mathrm{m}$；因 $0.010\ \mathrm{m}<\frac d2=0.020\ \mathrm{m}$，粒子能射出。上极板电势较高，正粒子受力向下，故偏转方向向下。（4）$v_y=at=5.0\times10^{11}\times2.0\times10^{-7}=1.0\times10^5\ \mathrm{m/s}$，$\tan\theta=\frac{v_y}{v_0}=\frac{1.0\times10^5}{1.0\times10^6}=0.10$。独立答案：$1.0\times10^6\ \mathrm{m/s}$；$5.0\times10^{11}\ \mathrm{m/s^2}$；$0.010\ \mathrm{m}$（向下）；$0.10$。
- **04**：A 对：电场力做功等于电势能的减少量，做正功时电势能一定减少；B 错：场强大处电势不一定高；C 对：电容器与电源断开后 $Q$ 不变，只增大板间距 $d$，由 $C=\frac{\varepsilon S}{4\pi kd}$ 知 $C$ 减小，由 $U=\frac QC$ 知 $U$ 增大；D 错：负电荷所受电场力与电场线方向相反，沿电场线方向移动负电荷时电场力做负功。独立答案：AC。
- **05**：初始 $E=\frac Ud=\frac{400}{0.020}=2.0\times10^4\ \mathrm{V/m}$，电场力 $qE=1.0\times10^{-9}\times2.0\times10^4=2.0\times10^{-5}\ \mathrm{N}$，重力 $mg=2.0\times10^{-6}\times10=2.0\times10^{-5}\ \mathrm{N}$，恰好平衡。保持开关闭合，$U=400\ \mathrm{V}$ 不变；A 板下移 $\Delta d=0.005\ \mathrm{m}$ 后 $d'=0.020-0.005=0.015\ \mathrm{m}$，$E'=\frac{U}{d'}=\frac{400}{0.015}\approx2.67\times10^4\ \mathrm{V/m}$，方向仍竖直向上；电场力 $qE'=1.0\times10^{-9}\times2.67\times10^4\approx2.67\times10^{-5}\ \mathrm{N}$。由牛顿第二定律 $qE'-mg=ma$，$a=\frac{2.67\times10^{-5}-2.0\times10^{-5}}{2.0\times10^{-6}}\approx3.3\ \mathrm{m/s^2}$，方向竖直向上。独立答案：A（$3.3\ \mathrm{m/s^2}$，竖直向上）。

## 对照结果

- `qb-v1-gext-physics-electrostatics-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，正确说明沿电场线电势降低，并用“等量同种正电荷连线中点”和“等量异种电荷连线中垂线”分别说明 A、B 不成立，D 的场强与电势无必然大小关系也正确；四项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-electrostatics-02`：verified。官方答案 D（$x=-12\ \mathrm{m}$），与独立答案一致；解析以“正确答案：D。”开头，正确判断零点在 A 左侧，列式 $k\frac{Q_A}{d^2}=k\frac{|Q_B|}{(6.0+d)^2}$ 得 $d=12\ \mathrm{m}$，并检验 B 右侧不合；A（$x=2.4\ \mathrm{m}$，误在两点电荷之间列式）、B（$x=3.6\ \mathrm{m}$，电荷量大小与位置颠倒）、C（$x=12\ \mathrm{m}$，误取 B 右侧且未核对大小）的错因和数值均对应；场叠加方向与唯一性论证完整，无第二正确项。
- `qb-v1-gext-physics-electrostatics-03`：verified。参考答案 $v_0=1.0\times10^6\ \mathrm{m/s}$、$a=5.0\times10^{11}\ \mathrm{m/s^2}$、$y=0.010\ \mathrm{m}$、$\tan\theta=0.10$，与独立结果一致；reference 以“参考答案：”开头并含“评分要点：”，分点 2+2+2+2=8 分，写出 $E=U_2/d$、时间 $t=L/v_0$、$y=\frac12at^2$、$v_y=at$ 及等价公式，并说明未写 $y<d/2$ 检验但结果正确不扣分，评分可操作；题干明确“不计重力”“沿中线垂直于板间电场方向射入”“上极板电势较高”，初速度与电场垂直、上下极板电势及出射条件完整，粒子向下偏转且未碰板；$q/m=1.0\times10^8\ \mathrm{C/kg}$ 与 $U_1=5000\ \mathrm{V}$ 代入正确，无超纲。
- `qb-v1-gext-physics-electrostatics-04`：verified。官方答案 AC，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：AC。”开头，A（电场力做正功电势能减少）、C（断开电源后 $Q$ 不变，$d$ 增大使 $C$ 减小、$U$ 增大）正确，B（场强大处电势不一定高）、D（负电荷沿电场线移动时电场力做负功）错误；无第二正确项；目标组合 AC 与 workplan 一致。
- `qb-v1-gext-physics-electrostatics-05`：verified。官方答案 A（$3.3\ \mathrm{m/s^2}$，竖直向上），与独立答案一致；解析以“正确答案：A。”开头，先核算初始 $qE=mg=2.0\times10^{-5}\ \mathrm{N}$ 的平衡，再由开关闭合 $U$ 不变、$d'=0.015\ \mathrm{m}$ 得 $E'\approx2.67\times10^4\ \mathrm{V/m}$，由 $qE'-mg=ma$ 得 $a\approx3.3\ \mathrm{m/s^2}$ 向上；B（误认为场强不变）、C（合力方向判断反）、D（漏掉重力，$qE'/m\approx13.3\ \mathrm{m/s^2}$）的错因和数值准确；极板极性、电场方向、油滴正电、移动后仍在板间等条件完整；电容器动态与牛顿第二定律综合符合挑战难度。

### 元数据与格式检查

- 元数据：`id=gext-physics-electrostatics`、`categoryId=gext-physics`、`module=电磁学`、`title=静电场与带电粒子在电场中的运动` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与静电场综合应用的定位相符；`aliases` 5 个（静电场、库仑定律、电场强度、电势与电势差、带电粒子在电场中的运动）覆盖检索词；`v1Links=["senior-physics-electric-field-potential"]` 经核对为 `seed_catalog-v3.json` 中 senior 集群的真实 v1 点；`scope` 覆盖电荷守恒与库仑定律、场强与电场线、电势/电势差/等势面、电场力做功与电势能、平行板电容器动态分析、带电粒子加速/偏转、带电微粒在电场力和重力共同作用下的平衡与加速，并排除高斯定理、电势叠加积分、复杂非匀强电场和电磁场综合；`keyPoints` 6 条可操作；`examFocus`、`avoid` 与本题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-electrostatics`、`topic=静电场与带电粒子在电场中的运动`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-electrostatics-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 为 4–5 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，均只涉及高中物理静电场与电容器共通内容，未使用高斯定理、电势叠加积分、复杂变力电场等超纲方法；题给“不计重力”“中线垂直射入”“上极板电势较高”“开关闭合”“油滴仍在板间”等条件充分，偏转方向和加速度方向均已核对；比荷、电压、距离、面积与单位换算无误；无答案泄漏、图片依赖、外链、代码块或禁用占位词。
- 目标与校验：独立核对答案目标 01=C、02=D、04=AC、05=A，全部与 `workplan.json` 的 PH-2 目标一致，且 01/02/05 正确字母互不相同。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-momentum,gext-physics-vibration-wave,gext-physics-thermal,gext-physics-electrostatics,gext-physics-circuits,gext-physics-magnetic-field`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、场强叠加方向、偏转运动与比荷计算、电容器动态、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；未发现影响结论的疑点。
