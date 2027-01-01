# 验证记录 · 曲线运动与抛体运动（gext-physics-projectile）

- 验证者：gext-v-ph1
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：A 错误：曲线运动速度方向变化，必有加速度，合外力不为零；B 错误：速度方向一定变化，但速度大小不一定变化，如匀速圆周运动；C 错误：两个直线运动的合运动可能是曲线运动，如水平匀速直线运动与竖直自由落体运动合成平抛运动；D 正确：曲线运动中速度方向沿轨迹在该点的切线方向。独立答案：D。
- **02**：平抛运动 $v_x=v_0=10\ \mathrm{m/s}$，$v_y=gt$。速度方向与水平方向成 $45^\circ$ 时 $\tan45^\circ=\dfrac{v_y}{v_x}=1$，故 $v_y=v_0=10\ \mathrm{m/s}$，$t=\dfrac{v_0}{g}=1.0\ \mathrm{s}$。水平位移 $x=v_0t=10\times1.0\ \mathrm{m}=10\ \mathrm{m}$。独立答案：C。
- **03**：（1）船头垂直河岸时渡河时间最短，$t_{\min}=\dfrac{d}{v_2}=\dfrac{60}{5.0}\ \mathrm{s}=12\ \mathrm{s}$；沿水流方向偏移 $x=v_1t_{\min}=3.0\times12\ \mathrm{m}=36\ \mathrm{m}$，即到达对岸时在出发点下游 36 m。（2）因 $v_2=5.0\ \mathrm{m/s}>v_1=3.0\ \mathrm{m/s}$，可使合速度垂直河岸，最短位移等于河宽 $d=60\ \mathrm{m}$；此时 $v_2\cos\theta=v_1$（$\theta$ 为船头斜向上游与河岸的夹角），$\cos\theta=0.6$，$\theta=53^\circ$；合速度 $v=\sqrt{v_2^2-v_1^2}=\sqrt{25-9}\ \mathrm{m/s}=4.0\ \mathrm{m/s}$，渡河时间 $t=\dfrac{60}{4.0}\ \mathrm{s}=15\ \mathrm{s}$。独立答案：最短时间 12 s、偏移 36 m；最短位移 60 m、时间 15 s。
- **04**：A 错误：平抛速度大小 $v=\sqrt{v_0^2+g^2t^2}$，随时间不是均匀增大，均匀增大的只是竖直分速度 $gt$；B 正确：平抛可分解为水平匀速直线运动和竖直自由落体运动；C 正确：由 $h=\frac12gt^2$ 得 $t=\sqrt{2h/g}$，在同一地点 $g$ 一定时，运动时间只由抛出点高度决定，与初速度无关；D 正确：斜抛只受重力，加速度恒为 $g$、方向竖直向下。独立答案：BCD。
- **05**：建立水平向右为 $x$ 轴、竖直向下为 $y$ 轴的坐标，$x=v_0t$，$y=\frac12gt^2$。落点在倾角 $30^\circ$ 的斜面上，位移方向与水平方向夹角为 $30^\circ$，故 $\tan30^\circ=\dfrac{y}{x}=\dfrac{gt}{2v_0}$，得 $t=\dfrac{2v_0\tan30^\circ}{g}=\dfrac{2\times10\times\frac{\sqrt3}{3}}{10}\ \mathrm{s}=\dfrac{2}{\sqrt3}\ \mathrm{s}\approx1.15\ \mathrm{s}$。此时 $x=v_0t\approx11.5\ \mathrm{m}$，$y=\frac12gt^2\approx6.67\ \mathrm{m}$；$AB=\sqrt{x^2+y^2}=\dfrac{x}{\cos30^\circ}\approx13.3\ \mathrm{m}$。独立答案：B（1.15 s，13.3 m）。

## 对照结果

- `qb-v1-gext-physics-projectile-01`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，说明曲线运动条件，并以匀速圆周运动、平抛运动反例解释 A、B、C 错因；概念边界清楚，无第二正确项；难度 basic 合适。
- `qb-v1-gext-physics-projectile-02`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，正确由 $gt=v_0$ 得 $t=1.0\ \mathrm{s}$、$x=10\ \mathrm{m}$，并说明 A（5.0 m 为下落高度）、B（11.2 m 为总位移）、D（把水平位移与竖直高度相加）的错因；不计空气阻力、$g$ 值均已给出，条件完整。
- `qb-v1-gext-physics-projectile-03`：verified。参考答案给出最短时间 12 s、下游偏移 36 m、最短位移 60 m、合速度 4.0 m/s、时间 15 s，与独立结果一致；明确船头垂直河岸与船头斜向上游成 $53^\circ$ 的几何关系，并先判断 $v_2>v_1$ 再取最短位移等于河宽。reference 以“参考答案：”开头、含“评分要点：”，分点 2+2+2+2=8 分，误用 $t=d/v_2$ 不得分、等价表述给分等规则可操作；解析与参考答案一致。
- `qb-v1-gext-physics-projectile-04`：verified。官方答案 BCD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：BCD。”开头，说明 B、C、D 正确及 A 的“速度大小均匀增大”错误；按同一地点重力加速度一定的常规语境，C 项“只由高度决定”指与初速度无关，成立且无歧义；目标组合与 workplan 的 BCD 一致。
- `qb-v1-gext-physics-projectile-05`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，正确由位移方向倾角 $30^\circ$ 列 $\tan30^\circ=\frac{gt}{2v_0}$ 求时间，再求 $x$、$y$ 与斜面距离 $AB=x/\cos30^\circ$，并解释 A（漏 $\frac12$ 得 0.577 s、6.67 m）、C（把竖直高度当 $AB$）、D（把水平位移当 $AB$）的错因；$g$、$\sqrt3$ 与保留三位有效数字要求已明确，结果 1.15 s、13.3 m 符合要求，难度符合 challenge。

### 元数据与格式检查

- 元数据：`id=gext-physics-projectile`、`categoryId=gext-physics`、`module=力学`、`title=曲线运动与抛体运动` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与抛体综合内容定位相符；`aliases` 5 个（曲线运动、运动的合成与分解、平抛运动、斜抛运动、小船渡河）合理；`scope` 覆盖曲线运动条件与速度方向、运动的合成与分解、小船渡河、平抛时间/水平位移/落地速度/斜面平抛及斜抛基本规律，并明确不考空气阻力不可忽略的定量问题、复杂关联速度和竞赛级包络线；`keyPoints` 5 条覆盖各题；`examFocus`、`avoid` 准确；`v1Links=[]`；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全正确；5 题 ID 为 `qb-v1-gext-physics-projectile-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；`source=原创`、`tags` 3–4 个；选项 A–D 文本不重复，单选 1 项、多选 3 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，全部题目只涉及高中物理必修与选择性必修共通内容，未使用复杂关联速度微元、竞赛级包络线等超纲方法；题干与选项未出现答案或解析泄漏，角度、方向和有效数字无误。
- 目标与校验：独立核对答案目标 01=D、02=C、04=BCD、05=B，全部与 `workplan.json` 的 PH-1 目标一致。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-kinematics,gext-physics-interactions,gext-physics-newton-laws,gext-physics-projectile,gext-physics-circular-gravity,gext-physics-energy`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）；附加只读检查未发现禁用词、图片/图表依赖、外链、选项重复或字段缺失。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、几何与单位、有效数字、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；第 04 题 C 项按高中“同一地点 $g$ 视为常量”的常规语境理解，无影响结论的疑点。
