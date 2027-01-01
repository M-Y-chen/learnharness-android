# 验证记录 · 圆周运动与万有引力（gext-physics-circular-gravity）

- 验证者：gext-v-ph1
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：由 $v=\omega r$ 得 $\omega=\dfrac{v}{r}=\dfrac{2.0}{0.50}\ \mathrm{rad/s}=4.0\ \mathrm{rad/s}$。独立答案：A。
- **02**：轻绳模型中，小球恰好通过最高点时绳拉力为零，重力提供向心力：$mg=m\dfrac{v^2}{L}$，得 $v=\sqrt{gL}=\sqrt{10\times0.40}\ \mathrm{m/s}=2.0\ \mathrm{m/s}$。独立答案：B。
- **03**：（1）万有引力提供向心力：$G\dfrac{Mm}{r^2}=m\dfrac{4\pi^2}{T^2}r$，解得 $M=\dfrac{4\pi^2r^3}{GT^2}$。（2）线速度 $v=\dfrac{2\pi r}{T}$。（3）对轨道半径 $4r$ 的卫星，$G\dfrac{Mm'}{(4r)^2}=m'\dfrac{4\pi^2}{T'^2}(4r)$，结合 $GM=\dfrac{4\pi^2r^3}{T^2}$ 得 $\dfrac{T'^2}{T^2}=\dfrac{(4r)^3}{r^3}=64$，故 $T'=8T$。独立答案：$M=\frac{4\pi^2r^3}{GT^2}$；$v=\frac{2\pi r}{T}$；$T'=8T$。
- **04**：A 正确：匀速圆周运动合外力提供向心力，方向指向圆心、大小不变；B 错误：线速度是矢量，大小不变但方向时刻改变，线速度是变化的；C 错误：地球同步卫星轨道平面必须与赤道平面重合，只能定点在赤道上空，不能在地表任意一点正上方；D 正确：由 $G\frac{Mm}{r^2}=m\frac{v^2}{r}$ 得 $v=\sqrt{\frac{GM}{r}}$，轨道半径越大线速度越小。独立答案：AD。
- **05**：轨道半径 $r=R+R=2R$；由地表重力与万有引力关系 $GM=gR^2$。$v=\sqrt{\dfrac{GM}{2R}}=\sqrt{\dfrac{gR}{2}}$，故 A 错；$a=\dfrac{GM}{(2R)^2}=\dfrac{g}{4}$，故 B 错；$\omega=\sqrt{\dfrac{GM}{(2R)^3}}=\sqrt{\dfrac{g}{8R}}$，故 D 错；$T=2\pi\sqrt{\dfrac{(2R)^3}{GM}}=2\pi\sqrt{\dfrac{8R}{g}}=4\pi\sqrt{\dfrac{2R}{g}}$，故 C 对。独立答案：C。

## 对照结果

- `qb-v1-gext-physics-circular-gravity-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，正确使用 $\omega=v/r=4.0\ \mathrm{rad/s}$，并说明 B（误用 $rv$）、C（直接取速度数值）、D（误用 $r/v$）的错因；单位、半径条件完整，无第二正确项。
- `qb-v1-gext-physics-circular-gravity-02`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，正确说明轻绳恰好通过最高点时拉力为零、由 $mg=mv^2/L$ 得 $v=\sqrt{gL}=2.0\ \mathrm{m/s}$，并解释 A（误取 $\sqrt{gL/2}$）、C（误用 $\sqrt{2gL}$）、D（误算为 $2\sqrt{gL}$）的错因；轻绳、竖直平面、恰好通过等临界条件明确，符合竖直面圆周运动的常规模型。
- `qb-v1-gext-physics-circular-gravity-03`：verified。参考答案给出 $M=\frac{4\pi^2r^3}{GT^2}$、$v=\frac{2\pi r}{T}$、$T'=8T$，与独立结果一致；推导先列万有引力提供向心力的方程，再消去卫星质量，并由同一方程或开普勒第三定律求周期比。reference 以“参考答案：”开头、含“评分要点：”，分点 2+2+1+2+1=8 分；结果残留 $m$ 不得分等规则可操作；解析与参考答案一致。
- `qb-v1-gext-physics-circular-gravity-04`：verified。官方答案 AD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：AD。”开头，说明 A、D 正确，B 的线速度矢量方向变化、C 的同步卫星只能定点于赤道上空；无第二正确项；目标组合与 workplan 的 AD 一致。
- `qb-v1-gext-physics-circular-gravity-05`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，先由 $GM=gR^2$ 和 $r=2R$ 统一推导，再逐项核对 A（应为 $\sqrt{gR/2}$）、B（应为 $g/4$）、D（应为 $\sqrt{g/(8R)}$），并算出 $T=4\pi\sqrt{2R/g}$；忽略自转、轨道高度为 $R$ 等条件清楚，四个选项量纲一致、仅 C 正确，难度符合 challenge。

### 元数据与格式检查

- 元数据：`id=gext-physics-circular-gravity`、`categoryId=gext-physics`、`module=力学`、`title=圆周运动与万有引力` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与综合应用定位相符；`aliases` 5 个（匀速圆周运动、向心加速度、向心力、万有引力定律、人造卫星）合理；`scope` 覆盖线速度/角速度/周期/向心加速度/向心力、竖直面临界、万有引力与开普勒定律、中心天体质量、卫星运行参量、同步卫星，并明确不考双星/多星复杂定量、变轨能量定量和相对论效应；`keyPoints` 5 条可操作；`examFocus`、`avoid` 准确；`v1Links=["senior-earth-kepler-laws"]` 经比对 `_shared/reference/seed_catalog-v3.json` 确为真实 senior v1 ID；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全正确；5 题 ID 为 `qb-v1-gext-physics-circular-gravity-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；`source=原创`、`tags` 3–4 个；选项 A–D 文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，全部题目只涉及高中物理必修与选择性必修共通内容，未使用双星/多星复杂定量、变轨能量定量或相对论等超纲内容；题干与选项未出现答案或解析泄漏，公式、方向与单位无误。
- 目标与校验：独立核对答案目标 01=A、02=B、04=AD、05=C，全部与 `workplan.json` 的 PH-1 目标一致。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-kinematics,gext-physics-interactions,gext-physics-newton-laws,gext-physics-projectile,gext-physics-circular-gravity,gext-physics-energy`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）；附加只读检查未发现禁用词、图片/图表依赖、外链、选项重复或字段缺失。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、公式推导与单位、临界条件、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；无影响结论的疑点。
