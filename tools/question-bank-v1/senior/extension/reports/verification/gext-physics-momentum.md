# 验证记录 · 动量、冲量与动量守恒（gext-physics-momentum）

- 验证者：gext-v-ph2
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：逐项判断：惯性只由质量决定，动量大小不能决定惯性，A 错；速度是矢量，速度变化时动量 $p=mv$ 一定变化，B 对；合外力冲量为零只说明动量变化量为零，动量可以不为零（如匀速运动），C 错；动量变化的快慢由合外力决定，冲量大小表示动量变化量大小，D 错。独立答案：B。
- **02**：取向右为正方向，$p_0=mv_0=0.50\times2.0\ \mathrm{kg\cdot m/s}=1.0\ \mathrm{kg\cdot m/s}$；向左恒力冲量 $I=-Ft=-2.0\times2.0\ \mathrm{N\cdot s}=-4.0\ \mathrm{N\cdot s}$；由动量定理 $p=p_0+I=1.0-4.0=-3.0\ \mathrm{kg\cdot m/s}$，故撤去恒力时动量大小为 $3.0\ \mathrm{kg\cdot m/s}$、方向向左。独立答案：A。
- **03**：（1）滑块与木板系统水平方向不受外力，$mv_0=(m+M)v$，$v=\frac{1.0}{1.0+3.0}\times4.0\ \mathrm{m/s}=1.0\ \mathrm{m/s}$。（2）$\Delta E=\frac12mv_0^2-\frac12(m+M)v^2=\frac12\times1.0\times4.0^2-\frac12\times4.0\times1.0^2=8.0-2.0=6.0\ \mathrm{J}$。（3）摩擦生热 $Q=fd=\Delta E$，$d=\frac{6.0}{2.0}\ \mathrm{m}=3.0\ \mathrm{m}$。运动学复核：滑块 $a_1=-2.0\ \mathrm{m/s^2}$、木板 $a_2=2/3\ \mathrm{m/s^2}$，相对速度减为零用 $t=1.5\ \mathrm{s}$，相对位移 $\frac{4.0+0}{2}\times1.5=3.0\ \mathrm{m}$，一致。独立答案：$1.0\ \mathrm{m/s}$；$6.0\ \mathrm{J}$；$3.0\ \mathrm{m}$。
- **04**：A 对（系统合外力为零，总动量守恒）；B 对（碰撞、爆炸内力远大于外力且时间极短，外冲量可忽略，近似守恒）；C 对（按高中弹性碰撞模型，碰撞过程动量守恒、动能也守恒）；D 错（合外力不为零只说明总动量不守恒，若某方向合外力分量为零，该方向动量仍可守恒，例如仅受竖直外力时水平方向动量守恒）。独立答案：ABC。
- **05**：下落为自由落体，$v_1=\sqrt{2gh_1}=\sqrt{2\times10\times1.25}=5.0\ \mathrm{m/s}$，方向向下；反弹上升 $h_2$，$v_2=\sqrt{2gh_2}=\sqrt{2\times10\times0.80}=4.0\ \mathrm{m/s}$，方向向上。取向上为正，碰前速度 $-5.0\ \mathrm{m/s}$，碰后速度 $+4.0\ \mathrm{m/s}$，$\Delta p=m(v_2-v_1)=0.20\times[4.0-(-5.0)]=1.8\ \mathrm{kg\cdot m/s}$。碰撞过程受重力与地面平均作用力，$(F-mg)\Delta t=\Delta p$，$F=mg+\frac{\Delta p}{\Delta t}=0.20\times10+\frac{1.8}{0.050}=2.0+36=38\ \mathrm{N}$。独立答案：D。

## 对照结果

- `qb-v1-gext-physics-momentum-01`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，逐项说明 A（惯性只由质量决定）、C（冲量为零只表示动量不变）、D（动量变化快慢由合外力决定）的错因；四个选项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-momentum-02`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，正方向、冲量符号、动量定理及方向说明完整；B（方向错）、C（误把初动量大小与冲量大小相加得 5.0）两项主要干扰项的来源解释正确。D 为 1.0 kg·m/s 向左，解析中“漏掉冲量，误认为动量不变”只解释了大小 1.0、未解释方向为何取向左，错因说明略松；但不影响 D 项确实错误、答案唯一性与主要干扰项说明，列为非阻断备注。
- `qb-v1-gext-physics-momentum-03`：verified。参考答案为 $1.0\ \mathrm{m/s}$、$6.0\ \mathrm{J}$、$3.0\ \mathrm{m}$，与独立解答及运动学复核一致；reference 以“参考答案：”开头并含“评分要点：”，分点 2+3+3=8 分，给出牛顿定律加运动学的等价解法与部分给分规则，可操作；$Q=fd$ 对应相对位移 $d$、而非滑块对地位移，解析与参考答案一致；水平方向动量守恒条件、木板足够长条件成立。非阻断备注：题干给出的 $g=10\ \mathrm{m/s^2}$ 在摩擦力 $f=2.0\ \mathrm{N}$ 已直接给出时并未参与计算，属冗余条件，不影响条件充分性、答案或评分。
- `qb-v1-gext-physics-momentum-04`：verified。官方答案 ABC，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：ABC。”开头，A、B、C 正确理由与 D 错因（某方向合外力分量为零时该方向动量可守恒，并给出只受竖直外力的例子）均正确；C 按高中“弹性碰撞”标准模型（碰撞瞬间动量守恒、动能也守恒）判断，无第二正确项；目标组合 ABC 与 workplan 一致。
- `qb-v1-gext-physics-momentum-05`：verified。官方答案 D（38 N），与独立答案一致；解析以“正确答案：D。”开头，正确求出碰前速率 5.0 m/s 与碰后速率 4.0 m/s，按向上为正处理速度符号，并由 $(F-mg)\Delta t=\Delta p$ 计入碰撞过程重力的冲量；A（34 N，重力冲量方向处理反）、B（36 N，漏重力冲量）、C（42 N，误取反弹速率为 5.0 m/s）的错因和数值均对应；把自由落体、反弹和含重力冲量的动量定理结合，作为挑战题难度合适。

### 元数据与格式检查

- 元数据：`id=gext-physics-momentum`、`categoryId=gext-physics`、`module=力学`、`title=动量、冲量与动量守恒` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与动量综合应用的高考定位相符；`aliases` 5 个（动量、冲量、动量定理、动量守恒定律、碰撞与反冲）覆盖检索词；`v1Links=["senior-physics-momentum-conservation"]` 经核对为 `seed_catalog-v3.json` 中 senior 集群的真实 v1 点；`scope` 覆盖动量与冲量矢量性、动量定理、守恒条件、一维弹性/完全非弹性碰撞、反冲与人船模型、动量能量综合，并明确排除二维碰撞定量计算、角动量和大学内容；`keyPoints` 5 条可直接用于出题与评分；`examFocus`、`avoid` 与本题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-momentum`、`topic=动量、冲量与动量守恒`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-momentum-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 4 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 3 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，均只涉及高中物理力学共通内容，未使用二维碰撞、角动量、质心系等超纲方法；题干与选项无答案或解析泄漏；正方向、单位、有效数字与重力冲量方向无误；无图片、外链、代码块或禁用占位词。
- 目标与校验：独立核对答案目标 01=B、02=A、04=ABC、05=D，全部与 `workplan.json` 的 PH-2 目标一致，且 01/02/05 正确字母互不相同。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-momentum,gext-physics-vibration-wave,gext-physics-thermal,gext-physics-electrostatics,gext-physics-circuits,gext-physics-magnetic-field`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、正方向与单位、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。非阻断备注：02 题解析对 D 项错因的措辞较简，03 题的 $g$ 为冗余条件；两者均不影响答案唯一性、干扰项错误性、条件充分性与评分可操作性，不建议为此返工，若后续统一润色可优化。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；未发现影响结论的疑点。
