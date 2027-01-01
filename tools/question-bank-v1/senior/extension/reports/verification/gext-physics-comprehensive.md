# 验证记录 · 物理综合建模与多过程问题（gext-physics-comprehensive）

- 验证者：gext-v-ph3
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再对照官方答案、参考答案与解析；未参与本点写作。）

- **01**：光滑弧形轨道上下滑只有重力做功，机械能守恒：$mgh=\frac12mv^2$，$v=\sqrt{2gh}=\sqrt{2\times10\times0.20}\ \mathrm{m/s}=2.0\ \mathrm{m/s}$。水平面上滑动摩擦力做负功，由动能定理 $-\mu mgx=0-\frac12mv^2$，$\mu=\frac{v^2}{2gx}=\frac{2.0^2}{2\times10\times0.50}=0.40$。对照：误用 $v^2=gh$ 得 0.20；漏掉动能定理的 $\frac12$ 得 0.80。独立答案：C。
- **02**：滑块与木板系统在水平方向不受外力，动量守恒：$mv_0=(M+m)v$，$v=\frac{1.0\times6.0}{2.0+1.0}\ \mathrm{m/s}=2.0\ \mathrm{m/s}$。系统机械能损失转化为摩擦生热：$Q=\frac12mv_0^2-\frac12(M+m)v^2=\frac12\times1.0\times6.0^2-\frac12\times3.0\times2.0^2=18-6.0=12\ \mathrm{J}$。又 $Q=\mu mg\Delta x$，$\Delta x=\frac{Q}{\mu mg}=\frac{12}{0.20\times1.0\times10}\ \mathrm{m}=6.0\ \mathrm{m}$。运动学校验：滑块减速度 $a_1=\mu g=2.0\ \mathrm{m/s^2}$，木板加速度 $a_2=\frac{\mu mg}{M}=\frac{2.0}{2.0}=1.0\ \mathrm{m/s^2}$；达到共同速度历时 $t=\frac{6.0}{2.0+1.0}=2.0\ \mathrm{s}$，相对位移为滑块位移 $6.0\times2.0-\frac12\times2.0\times2.0^2=8.0\ \mathrm{m}$ 减木板位移 $\frac12\times1.0\times2.0^2=2.0\ \mathrm{m}$，得 $6.0\ \mathrm{m}$，与能量法一致；摩擦力做功 $\mu mg\Delta x=2.0\times6.0=12\ \mathrm{J}$ 与 $Q$ 一致。独立答案：D。
- **03**：（1）恰好通过圆轨道最高点时轨道弹力为零，重力提供向心力：$mg=m\frac{v^2}{R}$，$v=\sqrt{gR}=\sqrt{10\times0.40}\ \mathrm{m/s}=2.0\ \mathrm{m/s}$。（2）从释放点到最高点只有重力做功，以最低点所在水平面为重力势能零点，机械能守恒：$mgh=mg\cdot2R+\frac12mv^2$，$h=2R+\frac{v^2}{2g}=2\times0.40+\frac{2.0^2}{2\times10}=0.80+0.20=1.0\ \mathrm{m}$。（3）从最高点水平飞出做平抛运动，下落高度为 $2R=0.80\ \mathrm{m}$：$2R=\frac12gt^2$，$t=\sqrt{\frac{2\times0.80}{10}}\ \mathrm{s}=0.40\ \mathrm{s}$；水平距离 $x=vt=2.0\times0.40\ \mathrm{m}=0.80\ \mathrm{m}$。校验：初始势能 $mgh=0.50\times10\times1.0=5.0\ \mathrm{J}$，最高点势能 $mg\cdot2R=4.0\ \mathrm{J}$、动能 $\frac12mv^2=1.0\ \mathrm{J}$，合计 5.0 J，能量自洽。独立答案：$2.0\ \mathrm{m/s}$；$1.0\ \mathrm{m}$；$0.80\ \mathrm{m}$。
- **04**：A 错：动量守恒只说明总动量不变，机械能不一定守恒，完全非弹性碰撞即动量守恒而机械能减少。B 对：滑块在粗糙面上滑行至停止，动能通过摩擦转化为内能，系统总能量守恒。C 错：人沿水平方向跳上岸时消耗化学能做功，初始系统动能为零，最终人和船都有动能，系统机械能增加，不守恒。D 对：只有重力和弹簧弹力做功时，动能、重力势能和弹性势能相互转化，系统机械能守恒。独立答案：BD。
- **05**：棒下滑切割磁感线，产生感应电流并受向上安培力；当重力与安培力平衡时速度达到最大（此前加速度向下，速度继续增大；此后加速度为零）。设最大速度 $v_m$，则 $E=BLv_m$，$I=\frac{BLv_m}{R+r}$，$F_A=BIL=\frac{B^2L^2v_m}{R+r}$；由 $mg=\frac{B^2L^2v_m}{R+r}$ 得 $v_m=\frac{mg(R+r)}{B^2L^2}=\frac{0.10\times10\times(0.15+0.05)}{0.50^2\times0.40^2}\ \mathrm{m/s}=\frac{0.20}{0.040}=5.0\ \mathrm{m/s}$。此时 $I=\frac{0.50\times0.40\times5.0}{0.15+0.05}\ \mathrm{A}=\frac{1.0}{0.20}\ \mathrm{A}=5.0\ \mathrm{A}$，$P_R=I^2R=5.0^2\times0.15\ \mathrm{W}=3.75\ \mathrm{W}$。校验：最大速度时总电功率 $mgv_m=0.10\times10\times5.0=5.0\ \mathrm{W}$，$P_R+P_r=3.75+5.0^2\times0.05=3.75+1.25=5.0\ \mathrm{W}$，能量守恒；磁场垂直导轨平面向里、棒下滑时安培力向上，与阻碍相对运动的结论一致。对照：B 的 5.0 W 是回路总功率；C 的 $3.75\ \mathrm{m/s}$ 是漏掉 $r$ 所得速度；D 的 1.25 W 是棒电阻上功率。独立答案：$5.0\ \mathrm{m/s}$，$3.75\ \mathrm{W}$，即 A。

## 对照结果

- `qb-v1-gext-physics-comprehensive-01`：verified。官方答案 C（0.40），与独立答案一致；解析以“正确答案：C。”开头，$v=2.0\ \mathrm{m/s}$、$\mu=\frac{v^2}{2gx}=0.40$ 正确；A（误用 $v^2=gh$ 得 0.20）、D（漏掉 $\frac12$ 得 0.80）、B（运算错误）的错因和数值均对应；$g=10\ \mathrm{m/s^2}$ 已明确，光滑弧形轨道与粗糙水平面条件清晰，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-comprehensive-02`：verified。官方答案 D（$6.0\ \mathrm{m}$），与独立答案一致；解析以“正确答案：D。”开头，共同速度 $2.0\ \mathrm{m/s}$、能量损失 $12\ \mathrm{J}$、相对滑动距离 $6.0\ \mathrm{m}$ 正确；A（误取共同速度 3.0 m/s 得 2.25 m）、B（误用 $\frac12m(v_0-v)^2=8\ \mathrm{J}$ 得 4.0 m）、C（忽略木板运动、误用总初动能 18 J 得 9.0 m）的错因和数值均对应；木板足够长、滑块未滑离、光滑水平面等条件完整，能量法与运动学结果一致，无第二正确项。
- `qb-v1-gext-physics-comprehensive-03`：verified。参考答案与独立结果一致：$v=2.0\ \mathrm{m/s}$、$h=1.0\ \mathrm{m}$、$x=0.80\ \mathrm{m}$；reference 以“参考答案：”开头并含“评分要点：”，分点 $3+3+2+2=10$ 分，覆盖三问；正确区分“恰好通过最高点”时重力提供向心力而非速度为零，说明机械能守恒需计入 $2mgR$，并认可动能定理等价解法；平抛下落高度取 $2R$、水平距离用最高点速度，评分可操作；$g=10\ \mathrm{m/s^2}$、轨道最高点结束、落地点与最低点等高条件完整，无超纲。
- `qb-v1-gext-physics-comprehensive-04`：verified。官方答案 BD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：BD。”开头；A（动量守恒不保证机械能守恒，举完全非弹性碰撞反例）、C（人消耗化学能做功，系统机械能增加）错误，B（动能转内能、总能量守恒）、D（只有重力与弹簧弹力做功时系统机械能守恒）正确；答案完整、无第二正确项；目标组合 BD 与 `workplan.json` 一致。
- `qb-v1-gext-physics-comprehensive-05`：verified。官方答案 A（$5.0\ \mathrm{m/s}$，$3.75\ \mathrm{W}$），与独立答案一致；解析以“正确答案：A。”开头，完整给出 $E=BLv_m$、$I=\frac{BLv_m}{R+r}$、$F_A=\frac{B^2L^2v_m}{R+r}$、$mg=F_A$ 求 $v_m=5.0\ \mathrm{m/s}$，再求 $I=5.0\ \mathrm{A}$、$P_R=3.75\ \mathrm{W}$；B（总功率 5.0 W）、C（漏 $r$ 得 3.75 m/s）、D（$r$ 上功率 1.25 W）的错因和数值均准确；安培力向上、$R+r$ 串接、磁场足够大、$g=10\ \mathrm{m/s^2}$ 等条件完整，能量校验 $3.75+1.25=5.0\ \mathrm{W}$ 自洽；力电综合最大速度与功率分配属本点 keyPoint 5，挑战难度合适。

### 元数据与格式检查

- 元数据：`id=gext-physics-comprehensive`、`categoryId=gext-physics`、`module=实验与综合`、`title=物理综合建模与多过程问题` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=false` 与综合建模作为综合应用/非独立核心知识点的定位相符；`aliases` 5 个（多过程问题、板块模型、动量与能量综合、力电综合、临界与极值问题）覆盖检索词；`v1Links=["senior-physics-momentum-conservation"]` 为真实存在的 senior v1 知识点 ID；`scope` 覆盖滑块—木板、斜面与圆轨道、弹簧连接体等多过程力学模型，动量与能量综合，牛顿定律与运动学综合，以及导体棒在导轨上的力电综合，并排除需微积分/微分方程求解的变力问题；`keyPoints` 5 条可操作；`examFocus`、`avoid` 与题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-comprehensive`、`topic=物理综合建模与多过程问题`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-comprehensive-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 4～5 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析均以“正确答案：X。”开头并与答案一致；未发现答案泄漏、图片、外链、代码块或禁用占位词。
- 内容边界：逐题核查，均为高中多过程力学与力电综合建模：01 弧形轨道+粗糙水平面，02 板块相对滑动，03 竖直圆轨道临界+平抛，04 动量与机械能守恒条件辨析，05 竖直导轨导体棒最大速度与功率；全部用文字给足初态、摩擦因数、光滑条件、正方向或磁场方向，未使用微积分、微分方程、三体以上连续碰撞或刚体转动，符合 `avoid` 与高中范围。
- 目标与校验：独立核对答案目标 01=C、02=D、04=BD、05=A，与 `workplan.json` 中 PH-3（n=18）目标一致，且 01/02/05 正确字母 C、D、A 互不相同；运行 `node extension/tools/validate-extension.mjs --only=gext-physics-induction,gext-physics-ac-em,gext-physics-optics,gext-physics-modern,gext-physics-experiments,gext-physics-comprehensive`，结果 PASS（0 error，warning 0；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。
- 原创与重复检查：扩展题库 810 题题干逐字比对未发现重复；与工作区 v1 物理 15 题的题干和选项拼接文本作字符二元组相似度检查，本题组最高约 0.25，属“光滑水平面”“动量守恒”等学科通用表述，未发现抄录迹象；5 题解析均针对本题数据与选项个别化编写。未做全网检索（见不确定项）。
- 分类级备注：物理 18 个点中 `recommended=true` 有 17 个（94.4%），高于指南“建议每科约 60%–80%”的参考区间；PH-3 六个点中 5 个为 true、综合建模为 false，本题点标为 false 与其非独立核心知识点的定位相符；其余五点是否全部优先属分类级口径问题，供负责人统筹，不影响本题点结论。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、弧形轨道与摩擦、板块动量能量与运动学、竖直圆轨道临界与平抛、动量守恒与机械能守恒条件辨析、竖直导轨导体棒最大速度与功率分配、03 题评分要点与 2R 几何关系、04 题多选完整性、05 题挑战难度、元数据与格式；5 题均 verified，本题点通过。

不确定项：未做全网查重，原创性依据 `source=原创`、题面与解析的内部证据以及与扩展题库、v1 物理题的比对判断；02 题相对滑动距离 6.0 m 在“木板足够长、滑块始终未滑离”条件下成立，数值由动量/能量与运动学双路径互证；03 题“圆轨道在最高点处结束”使小球从最高点做平抛的模型明确，属高中常规理想化；05 题“最大速度”即加速度为零的终端速度，由安培力随速度增大而增大的过程唯一确定；未发现其他影响结论的疑点。
