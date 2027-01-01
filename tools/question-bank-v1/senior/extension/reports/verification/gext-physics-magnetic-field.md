# 验证记录 · 磁场与带电粒子在磁场中的运动（gext-physics-magnetic-field）

- 验证者：gext-v-ph2
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：A 错：磁感应强度是矢量，既有大小又有方向；B 错：磁感线是为形象描述磁场而假想的曲线，不是真实存在的；C 错：某点磁感应强度的方向规定为放在该点的小磁针 N 极受力方向（静止时 N 极所指方向），与选项“相反”不符；D 对：磁感应强度描述磁场的强弱和方向，其大小由磁场本身决定，与是否放入试探电流元无关。独立答案：D。
- **02**：洛伦兹力提供向心力，$qvB=m\frac{v^2}{r}$，$r=\frac{mv}{qB}=\frac{v}{(q/m)B}=\frac{2.0\times10^6}{1.0\times10^8\times0.20}=0.10\ \mathrm{m}$；周期 $T=\frac{2\pi m}{qB}=\frac{2\pi}{(q/m)B}=\frac{2\pi}{1.0\times10^8\times0.20}=\pi\times10^{-7}\ \mathrm{s}$。速度垂直于磁场，做匀速圆周运动。独立答案：C（$0.10\ \mathrm{m}$，$\pi\times10^{-7}\ \mathrm{s}$）。
- **03**：（1）磁场垂直斜面向上，电流沿导体棒，故安培力沿斜面方向；棒静止，安培力必须沿斜面向上，与重力沿斜面向下的分力平衡：$F_A=mg\sin\theta=0.10\times10\times\sin30^\circ=0.50\ \mathrm{N}$。（2）$F_A=BIL$，$B=\frac{F_A}{IL}=\frac{0.50}{2.0\times0.50}=0.50\ \mathrm{T}$。（3）仅电流反向，安培力反向为沿斜面向下，大小仍为 $0.50\ \mathrm{N}$；沿斜面方向合力 $F_A+mg\sin\theta=0.50+0.50=1.0\ \mathrm{N}$ 向下，$a=\frac{1.0}{0.10}=10\ \mathrm{m/s^2}$，方向沿斜面向下。独立答案：$0.50\ \mathrm{N}$；$0.50\ \mathrm{T}$；$10\ \mathrm{m/s^2}$，沿斜面向下。
- **04**：A 对：安培力由左手定则确定，垂直于电流方向和磁场方向所决定的平面（电流与磁场平行时安培力为零，按教材常规非零情形表述）；B 错：运动电荷在磁场中不一定受洛伦兹力，当速度方向与磁场方向平行时洛伦兹力为零；C 对：洛伦兹力始终与速度方向垂直，不做功，只改变速度方向；D 对：带电粒子以垂直于磁场方向的速度射入匀强磁场且只受洛伦兹力时做匀速圆周运动，动能不变，动量大小不变而方向不断改变。独立答案：ACD。
- **05**：由 $r=\frac{mv}{qB}=\frac{v}{(q/m)B}=\frac{2.0\times10^6}{1.0\times10^8\times0.20}=0.10\ \mathrm{m}$，$T=\frac{2\pi m}{qB}=\frac{2\pi}{(q/m)B}=\pi\times10^{-7}\ \mathrm{s}$。粒子带正电，磁场垂直纸面向里，初速度沿与 $MN$ 成 $30^\circ$ 斜向右上方；由左手定则，洛伦兹力指向左上方，圆心在 $O$ 点左上方，轨迹为边界上方的大圆弧。取 $O$ 为原点、$MN$ 为 $x$ 轴、向上为 $y$ 轴，圆心坐标为 $(-r\sin30^\circ,r\cos30^\circ)=(-0.05,\ 0.0866)\ \mathrm{m}$。圆与 $y=0$ 的交点满足 $(x+0.05)^2+(0-0.0866)^2=0.10^2$，解得 $x=0$ 或 $x=-0.10\ \mathrm{m}$：$O$ 为入射点，$P(-0.10,0)$ 为出射点，弦长 $OP=0.10\ \mathrm{m}$。入射线与弦 $OP$ 方向的夹角为 $30^\circ$，由弦切角定理，弦 $OP$ 所对的小圆心角为 $60^\circ$；实际轨迹在边界上方，转过的圆心角为 $360^\circ-60^\circ=300^\circ$（或由圆心到 $O$、$P$ 的半径方向分别为 $-60^\circ$、$240^\circ$，逆时针转过 $300^\circ$ 验证）。运动时间 $t=\frac{300^\circ}{360^\circ}T=\frac56T=\frac{5\pi}{6}\times10^{-7}\ \mathrm{s}$。轨迹圆最低点 $y=0.0866-0.10=-0.0134\ \mathrm{m}$，只有 $60^\circ$ 小弧在边界下方，粒子实际经过的是边界上方的 $300^\circ$ 大圆弧，故在 $P$ 点再次从 $MN$ 射出。独立答案：B（$\frac{5\pi}{6}\times10^{-7}\ \mathrm{s}$，$0.10\ \mathrm{m}$）。

## 对照结果

- `qb-v1-gext-physics-magnetic-field-01`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，正确说明磁感应强度是矢量、磁感线是假想曲线、磁场方向为小磁针 N 极受力（指向）方向，以及 $B$ 的大小由磁场本身决定；A、B、C 错因准确；四项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-magnetic-field-02`：verified。官方答案 C（$0.10\ \mathrm{m}$，$\pi\times10^{-7}\ \mathrm{s}$），与独立答案一致；解析以“正确答案：C。”开头，正确使用 $r=\frac{mv}{qB}=\frac{v}{(q/m)B}$ 与 $T=\frac{2\pi m}{qB}=\frac{2\pi}{(q/m)B}$ 求得半径和周期；A（周期多乘 2）、B（比荷误取 $5.0\times10^7\ \mathrm{C/kg}$ 使半径、周期均变为 2 倍）、D（只把半径算成 $0.20\ \mathrm{m}$）的错因和数值均对应；比荷、速度、磁感应强度及“垂直射入”“不计重力”条件齐全，粒子电性不影响半径与周期，无第二正确项。
- `qb-v1-gext-physics-magnetic-field-03`：verified。参考答案 $F_A=0.50\ \mathrm{N}$、$B=0.50\ \mathrm{T}$、$a=10\ \mathrm{m/s^2}$ 且方向沿斜面向下，与独立结果一致；reference 以“参考答案：”开头并含“评分要点：”，分点 2+2+2+2=8 分，说明 $a=g\sin\theta+\frac{F_A}{m}$ 的等价解法；光滑斜面、导轨间距 $L=0.50\ \mathrm{m}$、导体棒质量、电流大小、磁场垂直斜面向上、导体棒静止等条件完整，磁场方向与安培力沿斜面的关系正确；安培力 $F=BIL$ 中 $L$ 取导轨间距而非斜面长度，电流反向后安培力与重力分力同向，合力与加速度方向均正确，评分可操作。
- `qb-v1-gext-physics-magnetic-field-04`：verified。官方答案 ACD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：ACD。”开头，A（安培力方向垂直电流与磁场）、C（洛伦兹力不做功）、D（垂直射入匀强磁场只受洛伦兹力时做匀速圆周运动，动能不变、动量方向改变）正确，B（速度与磁场平行时洛伦兹力为零）错误；A 项按高中教材常规“安培力非零”情形表述，电流与磁场平行时安培力为零、无方向，属退化情形，不构成第二正确项；目标组合 ACD 与 workplan 一致。
- `qb-v1-gext-physics-magnetic-field-05`：verified。官方答案 B（$\frac{5\pi}{6}\times10^{-7}\ \mathrm{s}$，$0.10\ \mathrm{m}$），与独立答案一致；解析以“正确答案：B。”开头，正确求得 $r=0.10\ \mathrm{m}$、$T=\pi\times10^{-7}\ \mathrm{s}$，判断圆心在 $O$ 点左上方、轨迹为边界上方大圆弧，并由弦切角关系得小圆心角 $60^\circ$、实际圆心角 $300^\circ$，从而 $t=\frac56T$，弦长 $OP=2r\sin30^\circ=0.10\ \mathrm{m}$；独立数值复核圆心 $(-0.05,\ 0.0866)\ \mathrm{m}$、交点 $x=0$ 与 $x=-0.10\ \mathrm{m}$、圆心角 $300^\circ$、时间 $2.618\times10^{-7}\ \mathrm{s}$ 均与解析一致。A（误按 $60^\circ$ 小圆弧得 $\frac{\pi}{6}\times10^{-7}\ \mathrm{s}$）、C（把弦长误作直径得 $0.20\ \mathrm{m}$）、D（误取圆心角 $120^\circ$ 得 $\frac{\pi}{3}\times10^{-7}\ \mathrm{s}$）的错因和数值对应；粒子带正电、磁场向里、入射方向与边界成 $30^\circ$ 斜向右上方、边界上方有界磁场等条件完整；大圆弧轨迹的识别与几何关系是本组重点复核项，结论正确；作为有界磁场圆周运动的挑战题难度合适。

### 元数据与格式检查

- 元数据：`id=gext-physics-magnetic-field`、`categoryId=gext-physics`、`module=电磁学`、`title=磁场与带电粒子在磁场中的运动` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与磁场综合应用的定位相符；`aliases` 5 个（磁场、磁感应强度、安培力、洛伦兹力、带电粒子在磁场中的运动）覆盖检索词；`v1Links=[]` 符合无对应种子点的实际；`scope` 覆盖磁感应强度与磁感线、安培力大小和方向、洛伦兹力大小和方向、带电粒子在匀强磁场中匀速圆周运动的半径/周期/时间、有界磁场几何关系，以及质谱仪/回旋加速器等简单应用，并排除磁场叠加定量计算、三维复杂轨迹、霍尔效应定量推导和电磁场综合；`keyPoints` 5 条可操作；`examFocus`、`avoid` 与本题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-magnetic-field`、`topic=磁场与带电粒子在磁场中的运动`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-magnetic-field-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 为 3–4 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 3 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，均只涉及高中物理磁场共通内容，未使用磁场叠加定量计算、三维螺旋运动、霍尔效应定量推导或电磁场综合；带电粒子题均明确“匀强磁场”“不计重力”，05 题边界位置、磁场方向、入射方向均用文字写清，无轨迹图依赖；左手定则方向、安培力沿斜面判断、大圆弧与小圆弧取舍均正确；比荷 $1.0\times10^8\ \mathrm{C/kg}$、速度 $2.0\times10^6\ \mathrm{m/s}$、$B=0.20\ \mathrm{T}$ 等数据核算无误；无答案泄漏、图片依赖、外链、代码块或禁用占位词。
- 目标与校验：独立核对答案目标 01=D、02=C、04=ACD、05=B，全部与 `workplan.json` 的 PH-2 目标一致，且 01/02/05 正确字母互不相同。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-momentum,gext-physics-vibration-wave,gext-physics-thermal,gext-physics-electrostatics,gext-physics-circuits,gext-physics-magnetic-field`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、左手定则与安培力方向、比荷与半径/周期计算、05 题大圆弧圆心与交点几何、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；未发现影响结论的疑点。
