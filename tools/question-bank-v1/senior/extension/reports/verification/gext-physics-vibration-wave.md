# 验证记录 · 机械振动与机械波（gext-physics-vibration-wave）

- 验证者：gext-v-ph2
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：A 错：简谐运动回复力 $F=-kx$，大小随位移变化、方向与位移相反，不是恒力；B 错：加速度始终指向平衡位置，向平衡位置运动时与速度同向，远离平衡位置时与速度反向；C 错：单摆周期 $T=2\pi\sqrt{L/g}$ 与摆球质量无关；D 对：弹簧振子通过平衡位置时 $x=0$，回复力与加速度为零，速度最大。独立答案：D。
- **02**：波沿 $x$ 轴正方向传播，$t=0$ 时 A（$x=0$）在波峰。从 A 向右，经过 $\lambda/4$ 的质点位于平衡位置且向上运动，经过 $3\lambda/4$ 的质点位于平衡位置且向下运动；B 位于平衡位置且沿 $y$ 轴负方向运动，故 $x_B=3\lambda/4+n\lambda$。又 A、B 之间（不含端点）只有一个波谷，$n=0$ 时区间 $(0,3\lambda/4)$ 内只有 $x=\lambda/2$ 一个波谷，$n\ge1$ 时波谷数至少为 2，故 $3\lambda/4=1.5\ \mathrm{m}$，$\lambda=2.0\ \mathrm{m}$。波速 $v=\lambda/T=2.0/0.40=5.0\ \mathrm{m/s}$。独立答案：C。
- **03**：（1）$L=l+\frac d2=0.980+\frac{0.020}{2}=0.990\ \mathrm{m}$。（2）$T=\frac tn=\frac{80.0}{40}=2.00\ \mathrm{s}$。（3）$g=\frac{4\pi^2L}{T^2}=\frac{4\times9.86\times0.990}{2.00^2}=9.7614\ \mathrm{m/s^2}\approx9.76\ \mathrm{m/s^2}$。（4）漏加摆球半径时，代入的摆长由 $0.990\ \mathrm{m}$ 变为 $0.980\ \mathrm{m}$，周期不变，$g\propto L$，故测得值偏小。独立答案：$0.990\ \mathrm{m}$；$2.00\ \mathrm{s}$；$9.76\ \mathrm{m/s^2}$；偏小。
- **04**：A 错：机械波在介质中的传播速度由介质本身性质决定，频率由波源决定；B 对：介质质点只在各平衡位置附近振动，不随波迁移，波传播的是振动形式和能量；C 错：同种均匀介质中波速一定，由 $v=\lambda f$ 知波长越长频率越低；D 对：障碍物或孔的尺寸跟波长差不多，或比波长更小时，能发生明显的衍射现象。独立答案：BD。
- **05**：波传到 $x=6.0\ \mathrm{m}$ 处需 $t_1=\frac{x}{v}=\frac{6.0}{20}=0.30\ \mathrm{s}$，故 $t=0.45\ \mathrm{s}$ 时该质点已振动 $\Delta t=0.45-0.30=0.15\ \mathrm{s}=\frac34T$。波源从平衡位置沿 $y$ 轴正方向起振，介质中各质点起振方向均沿 $+y$；从平衡位置向上起振，经 $\frac14T$ 到波峰、再经 $\frac14T$ 回到平衡位置、再经 $\frac14T$ 到波谷，故位移为 $-A=-4.0\ \mathrm{cm}$，路程为 $3A=12\ \mathrm{cm}$。独立答案：B（$-4.0\ \mathrm{cm}$，$12\ \mathrm{cm}$）。

## 对照结果

- `qb-v1-gext-physics-vibration-wave-01`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，说明回复力与位移成正比、方向相反而非恒力，加速度与速度可同向或反向，单摆周期与摆球质量无关，并正确说明平衡位置处速度最大、加速度为零；四个选项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-vibration-wave-02`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，正确利用波沿 $+x$ 传播时 $\lambda/4$ 处向上、$3\lambda/4$ 处向下的振动方向，并结合“只有一个波谷”确定 $x_B=3\lambda/4=1.5\ \mathrm{m}$、$\lambda=2.0\ \mathrm{m}$，再得 $v=5.0\ \mathrm{m/s}$；A（误取 $\lambda/4=1.5\ \mathrm{m}$ 得 15 m/s）、B（误取 $\lambda/2$ 得 7.5 m/s）、D（把 1.5 m 当波长得 3.75 m/s）的错因和数值均对应；条件充分且解唯一，无第二正确项。
- `qb-v1-gext-physics-vibration-wave-03`：verified。参考答案 $L=0.990\ \mathrm{m}$、$T=2.00\ \mathrm{s}$、$g=9.76\ \mathrm{m/s^2}$、偏小，与独立结果一致；reference 以“参考答案：”开头并含“评分要点：”，分点 2+2+3+1=8 分，明确第（3）问结果 9.75～9.77 m/s² 内均可、第（1）问错误但后续方法正确时酌情给分，可操作；第（4）问由 $g\propto L$ 判断偏小，误差方向正确；摆球半径、全振动次数与总时间、$\pi^2=9.86$ 及三位有效数字要求均明确；摆角以“很小的角度”“小角度摆动”给出，符合高中单摆实验常规条件；未发现阻断问题。
- `qb-v1-gext-physics-vibration-wave-04`：verified。官方答案 BD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：BD。”开头，B、D 正确理由完整，A（波速由介质决定）、C（同种介质中波长越长频率越低）错因正确；无第二正确项；目标组合 BD 与 workplan 一致。
- `qb-v1-gext-physics-vibration-wave-05`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，先求波到达时间 $t_1=0.30\ \mathrm{s}$ 和已振动时间 $\Delta t=0.15\ \mathrm{s}=3T/4$，再由起振方向沿 $+y$ 推得末位置为波谷（位移 $-4.0\ \mathrm{cm}$）、路程 $3A=12\ \mathrm{cm}$；A（误判为波峰）、C（只算 $\frac14T$ 路程 4.0 cm）、D（误认为回到平衡位置）的错因合理；波源起振方向、周期、波速、振幅和质点平衡位置均给出，时空对应关系唯一；作为波的传播与振动过程结合的挑战题难度合适。

### 元数据与格式检查

- 元数据：`id=gext-physics-vibration-wave`、`categoryId=gext-physics`、`module=力学`、`title=机械振动与机械波` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与振动波在高考中的核心地位相符；`aliases` 5 个（简谐运动、单摆、机械波、波长与波速、波的衍射与干涉）合理；`v1Links=["physics-wave-frequency"]` 经核对为 `seed_catalog-v3.json` 中 senior 集群的真实 v1 点（36 个 senior v1 点之一）；`scope` 覆盖简谐运动特征、弹簧振子与单摆周期、受迫振动与共振、波的形成传播、波长频率波速关系、振动方向判断、衍射/干涉/多普勒，并排除简谐运动微分方程、复杂波叠加和相量法；`keyPoints` 5 条可操作；`examFocus`、`avoid` 与本题组边界一致；`avoid` 中“不依赖图片”为否定性边界说明，不是图片依赖；无 TODO、占位符、外链或图片语法。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-vibration-wave`、`topic=机械振动与机械波`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-vibration-wave-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 4 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，均只涉及高中物理机械振动与机械波共通内容，未使用微分方程、相量法或复杂多解讨论；波的传播方向、质点振动方向、起振方向、正负位移与路程均无歧义；无答案泄漏、图片依赖、外链、代码块或禁用占位词。
- 目标与校验：独立核对答案目标 01=D、02=C、04=BD、05=B，全部与 `workplan.json` 的 PH-2 目标一致，且 01/02/05 正确字母互不相同。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-momentum,gext-physics-vibration-wave,gext-physics-thermal,gext-physics-electrostatics,gext-physics-circuits,gext-physics-magnetic-field`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、波传播方向与位移/路程、单摆实验评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；未发现影响结论的疑点。
