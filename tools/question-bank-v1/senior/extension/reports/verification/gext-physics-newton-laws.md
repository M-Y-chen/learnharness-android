# 验证记录 · 牛顿运动定律及其应用（gext-physics-newton-laws）

- 验证者：gext-v-ph1
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：惯性是物体保持原来运动状态的性质，是固有属性，大小只由质量决定，与速度、受力及运动状态无关。A、D 把惯性与速度或运动状态变化相联系，错误；C 否认一切物体在任何情况下都有惯性，错误；B 正确。独立答案：B。
- **02**：由 $x=\frac12at^2$ 得 $a=\dfrac{2x}{t^2}=\dfrac{2\times4.0}{2.0^2}\ \mathrm{m/s^2}=2.0\ \mathrm{m/s^2}$。滑动摩擦力 $f=\mu mg=0.20\times2.0\times10\ \mathrm{N}=4.0\ \mathrm{N}$。由 $F-f=ma$ 得 $F=f+ma=4.0+2.0\times2.0\ \mathrm{N}=8.0\ \mathrm{N}$。独立答案：A。
- **03**：（1）沿斜面方向列 $mg\sin37^\circ-\mu mg\cos37^\circ=ma$，得 $a=g(\sin37^\circ-\mu\cos37^\circ)=10\times(0.6-0.25\times0.8)\ \mathrm{m/s^2}=4.0\ \mathrm{m/s^2}$，方向沿斜面向下。（2）$v=at=4.0\times2.0\ \mathrm{m/s}=8.0\ \mathrm{m/s}$，$x=\frac12at^2=\frac12\times4.0\times2.0^2\ \mathrm{m}=8.0\ \mathrm{m}$。（3）2.0 s 末后斜面光滑，摩擦力消失，$a'=g\sin37^\circ=10\times0.6\ \mathrm{m/s^2}=6.0\ \mathrm{m/s^2}$，方向沿斜面向下。独立答案：4.0 m/s²；8.0 m/s、8.0 m；6.0 m/s²。
- **04**：A 错误：作用力与反作用力作用在两个相互作用的物体上，不是同一物体；B 正确：超重时对支持物的压力或对悬挂物的拉力大于自身重力；C 正确：由牛顿第二定律，合外力方向与加速度方向始终相同；D 错误：速度为零时合外力不一定为零，如竖直上抛小球在最高点速度为零但仍受重力。独立答案：BC。
- **05**：物块相对传送带向左滑动，受向右的滑动摩擦力，$a=\mu g=0.20\times10\ \mathrm{m/s^2}=2.0\ \mathrm{m/s^2}$。加速到 $v=4.0\ \mathrm{m/s}$ 需 $t_1=\dfrac{v}{a}=2.0\ \mathrm{s}$，位移 $x_1=\frac12at_1^2=\frac12\times2.0\times2.0^2\ \mathrm{m}=4.0\ \mathrm{m}<L=12\ \mathrm{m}$，故在到达右端前已与传送带共速。之后随带匀速，剩余 $x_2=12-4.0\ \mathrm{m}=8.0\ \mathrm{m}$，$t_2=\dfrac{8.0}{4.0}\ \mathrm{s}=2.0\ \mathrm{s}$。总时间 $t=2.0+2.0\ \mathrm{s}=4.0\ \mathrm{s}$。独立答案：D。

## 对照结果

- `qb-v1-gext-physics-newton-laws-01`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，阐明惯性大小只由质量决定，并说明 A、C、D 错因；概念表述准确，无第二正确项；难度 basic 合适。
- `qb-v1-gext-physics-newton-laws-02`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，正确求得 $a=2.0\ \mathrm{m/s^2}$、$f=4.0\ \mathrm{N}$、$F=8.0\ \mathrm{N}$，并解释 B（只算摩擦力）、C（漏掉 $\frac12$ 得 $a=1.0$）、D（把 4.0 m 当作加速度）的错因；最大静摩擦力等于滑动摩擦力已给定，条件完整。
- `qb-v1-gext-physics-newton-laws-03`：verified。参考答案给出 $a=4.0\ \mathrm{m/s^2}$、$v=8.0\ \mathrm{m/s}$、$x=8.0\ \mathrm{m}$、$a'=6.0\ \mathrm{m/s^2}$，与独立结果一致；受力分析、正方向（沿斜面向下）、摩擦力的消失与重新受力分析均清楚。reference 以“参考答案：”开头并含“评分要点：”，分点 2+2+2+2=8 分（其中第（2）问的 v、x 各 1 分），方向漏写扣分、第（3）问仍用摩擦因数不得分等规则可操作；解析与参考答案一致。
- `qb-v1-gext-physics-newton-laws-04`：verified。官方答案 BC，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：BC。”开头，说明 A 的“同一物体”错误、D 的竖直上抛最高点反例，B、C 表述正确；无第二正确项；目标组合与 workplan 的 BC 一致。
- `qb-v1-gext-physics-newton-laws-05`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，完整给出加速与匀速两阶段，验证 $x_1=4.0\ \mathrm{m}<12\ \mathrm{m}$ 后判断共速，并解释 A（只算加速时间）、B（误认全程 4.0 m/s 匀速）、C（误认全程匀加速 $t=\sqrt{12}\approx3.5\ \mathrm{s}$）的错因；$\mu$、$v$、$L$、最大静摩擦力与滑动摩擦力关系均已给定，多阶段模型完整，难度符合 challenge。

### 元数据与格式检查

- 元数据：`id=gext-physics-newton-laws`、`categoryId=gext-physics`、`module=力学`、`title=牛顿运动定律及其应用` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true` 与核心动力学基础点定位相符；`aliases` 6 个（牛顿第一定律、惯性、牛顿第二定律、牛顿第三定律、超重与失重、连接体）合规；`scope` 覆盖牛顿三定律、惯性、受力分析与正交分解、超重失重、瞬时加速度、斜面/连接体/传送带，并明确不考非惯性系与变质量、微积分问题；`keyPoints` 5 条可操作；`examFocus`、`avoid` 准确；`v1Links=["senior-physics-newton-second"]` 经比对 `_shared/reference/seed_catalog-v3.json` 确为真实 senior v1 ID；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全正确；5 题 ID 为 `qb-v1-gext-physics-newton-laws-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；`source=原创`、`tags` 3–4 个；选项 A–D 文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，全部题目只涉及高中物理必修与选择性必修共通内容，未使用非惯性系、惯性力或微积分等超纲方法；题干与选项未出现答案或解析泄漏，正方向、单位与有效数字无误。
- 目标与校验：独立核对答案目标 01=B、02=A、04=BC、05=D，全部与 `workplan.json` 的 PH-1 目标一致。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-kinematics,gext-physics-interactions,gext-physics-newton-laws,gext-physics-projectile,gext-physics-circular-gravity,gext-physics-energy`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）；附加只读检查未发现禁用词、图片/图表依赖、外链、选项重复或字段缺失。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、受力方向与正方向、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；无影响结论的疑点。
