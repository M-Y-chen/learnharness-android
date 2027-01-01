# 验证记录 · 电磁感应（gext-physics-induction）

- 验证者：gext-v-ph3
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再对照官方答案、参考答案与解析；未参与本点写作。）

- **01**：磁场竖直向下且 $B$ 均匀增大，穿过线圈的磁通量方向向下、大小均匀增大；由楞次定律，感应电流的磁场要阻碍磁通量增大，方向竖直向上；从上往下看，由安培定则（右手螺旋定则），感应电流沿逆时针方向。均匀增大意味着磁通量变化率为非零常量，感应电动势恒定，线圈中存在恒定感应电流；不可能“没有感应电流”或“先顺后逆”。独立答案：A。
- **02**：棒、速度与磁场两两垂直，$E=BLv=0.30\times0.50\times4.0\ \mathrm{V}=0.60\ \mathrm{V}$；回路总电阻 $R+r=2.0+1.0=3.0\ \Omega$，$I=\frac{E}{R+r}=\frac{0.60}{3.0}\ \mathrm{A}=0.20\ \mathrm{A}$。对照：忽略内阻得 $0.30\ \mathrm{A}$，把电动势数值当电流得 $0.60\ \mathrm{A}$，误用 $R+2r$ 得 $0.15\ \mathrm{A}$。独立答案：B。
- **03**：（1）$E=BLv=0.50\times0.40\times2.0\ \mathrm{V}=0.40\ \mathrm{V}$。（2）$I=\frac{E}{R+r}=\frac{0.40}{1.5+0.50}\ \mathrm{A}=0.20\ \mathrm{A}$；$F_A=BIL=0.50\times0.20\times0.40\ \mathrm{N}=0.040\ \mathrm{N}$，由楞次定律（或左手定则），安培力阻碍棒向右运动，方向水平向左。（3）取向右为正，$F-F_A=ma$，$a=\frac{0.40-0.040}{0.20}\ \mathrm{m/s^2}=1.8\ \mathrm{m/s^2}$，方向向右。（4）$P_R=I^2R=(0.20)^2\times1.5\ \mathrm{W}=0.060\ \mathrm{W}$。校验：终端速度 $v_m=\frac{F(R+r)}{B^2L^2}=\frac{0.40\times2.0}{0.50^2\times0.40^2}=20\ \mathrm{m/s}>2.0\ \mathrm{m/s}$，故棒确能加速到 $2.0\ \mathrm{m/s}$；能量上 $Fv=0.40\times2.0=0.80\ \mathrm{W}$，而 $I^2(R+r)+mva=0.20^2\times2.0+0.20\times2.0\times1.8=0.08+0.72=0.80\ \mathrm{W}$，自洽。独立答案：$0.40\ \mathrm{V}$；$0.20\ \mathrm{A}$、$0.040\ \mathrm{N}$ 水平向左；$1.8\ \mathrm{m/s^2}$；$0.060\ \mathrm{W}$。
- **04**：A 错：感应电动势由磁通量变化率决定，与磁通量大小无关，磁通量很大但不变时电动势为零。B 对：楞次定律的“阻碍”既可表现为阻碍磁通量变化，也可表现为阻碍导体间相对运动。C 对：$E=BLv$，总电阻一定时 $I=\frac{BLv}{R_{\text{总}}}\propto v$。D 错：自感电动势 $E=L\frac{\Delta I}{\Delta t}$，由自感系数和电流变化率共同决定，与电流变化快慢有关。独立答案：BC。
- **05**：回路总电阻 $R+r=0.30+0.10=0.40\ \Omega$。设棒从开始到停止通过的位移为 $x$，磁通量变化 $\Delta\Phi=BLx$，电荷量 $q=\frac{\Delta\Phi}{R+r}=\frac{BLx}{R+r}$。对棒取向右为正应用动量定理：$-BLq=0-mv_0$，即 $BLq=mv_0$，得 $x=\frac{mv_0(R+r)}{B^2L^2}=\frac{0.10\times4.0\times0.40}{0.50^2\times0.40^2}\ \mathrm{m}=4.0\ \mathrm{m}$。全程只有安培力做负功，回路总热量等于初动能：$Q=\frac12mv_0^2=\frac12\times0.10\times4.0^2\ \mathrm{J}=0.80\ \mathrm{J}$；串联回路中 $Q_R=\frac{R}{R+r}Q=\frac{0.30}{0.40}\times0.80\ \mathrm{J}=0.60\ \mathrm{J}$。对照：$0.20\ \mathrm{J}$ 是棒电阻 $r$ 上的热量，$0.80\ \mathrm{J}$ 是回路总热量，$3.0\ \mathrm{m}$ 是漏掉 $r$ 后的位移。独立答案：$0.60\ \mathrm{J}$，$4.0\ \mathrm{m}$，即 C。

## 对照结果

- `qb-v1-gext-physics-induction-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，正确用楞次定律判定感应磁场向上、再用安培定则得逆时针；B（把“阻碍增大”误判为感应磁场向下）、C（误认为均匀变化不产生感应电流）、D（误认为电流方向周期性改变）的错因均准确；四项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-induction-02`：verified。官方答案 B（$0.20\ \mathrm{A}$），与独立答案一致；解析以“正确答案：B。”开头，$E=0.60\ \mathrm{V}$、$I=\frac{E}{R+r}=0.20\ \mathrm{A}$ 的计算正确；A（忽略内阻得 0.30 A）、C（把电动势当电流或误用 $E/r$）、D（误用 $R+2r$ 得 0.15 A）的错因和数值均对应；无第二正确项。
- `qb-v1-gext-physics-induction-03`：verified。参考答案与独立结果完全一致：$E=0.40\ \mathrm{V}$、$I=0.20\ \mathrm{A}$、$F_A=0.040\ \mathrm{N}$ 水平向左、$a=1.8\ \mathrm{m/s^2}$、$P_R=0.060\ \mathrm{W}$；reference 以“参考答案：”开头并含“评分要点：”，五得分点 $2+2+2+2+2=10$ 分，覆盖全部四问，安培力方向与牛顿第二定律的扣分规则具体，$P=\frac{R}{R+r}F_Av$ 与 $P=I^2R$ 两种方法均认可，评分可操作；$R+r$ 串接、导轨光滑、棒电阻与电源内阻式处理、恒力方向等条件完整，计算自洽，无超纲。
- `qb-v1-gext-physics-induction-04`：verified。官方答案 BC，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：BC。”开头；B（“阻碍”的双重表现）和 C（$I\propto v$，总电阻一定）正确，A（磁通量大小不等于变化率）、D（自感电动势与电流变化快慢无关）错误且错因清晰；答案完整、无第二正确项；目标组合 BC 与 `workplan.json` 一致。
- `qb-v1-gext-physics-induction-05`：verified。官方答案 C（$0.60\ \mathrm{J}$，$4.0\ \mathrm{m}$），与独立答案一致；解析以“正确答案：C。”开头，完整给出 $\bar E$、$\bar I$、$q=\frac{BLx}{R+r}$、动量定理求位移和能量分配；A（把 $r$ 上热量 0.20 J 当作 $R$ 上热量）、B（把总热量 0.80 J 当作 $R$ 上热量）、D（漏掉 $r$ 得 3.0 m）的错因与数值均准确；条件“光滑、只受安培力、磁场与导轨足够长”完整，动量定理与电荷量关系属本点 keyPoint 5 范围内，作为压轴综合题难度合适。

### 元数据与格式检查

- 元数据：`id=gext-physics-induction`、`categoryId=gext-physics`、`module=电磁学`、`title=电磁感应` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与电磁感应的高考核心定位相符；`aliases` 5 个（法拉第电磁感应定律、楞次定律、磁通量、自感与涡流、导体棒切割磁感线）覆盖检索词；`v1Links=["physics-electromagnetic-induction"]` 为真实存在的 senior v1 知识点 ID；`scope` 覆盖磁通量、法拉第定律、楞次定律与右手定则、自感与涡流、导体棒切割的电路/安培力/能量及电荷量与位移分析，并排除感生电场定量计算、复杂变力微积分和超纲电磁场理论；`keyPoints` 5 条可操作；`examFocus`、`avoid` 与题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-induction`、`topic=电磁感应`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-induction-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 3～5 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析均以“正确答案：X。”开头并与答案一致；未发现答案泄漏、图片、外链、代码块或禁用占位词。
- 内容边界：逐题核查，均只涉及高中电磁感应共通内容；01/02/03/04/05 分别对应磁通量与楞次定律、导体棒切割与闭合电路、棒在导轨上的力电综合、自感与感应电流概念、动量定理与电荷量/热量综合，未出现感生电场定量计算、微积分或超纲模型。
- 目标与校验：独立核对答案目标 01=A、02=B、04=BC、05=C，与 `workplan.json` 中 PH-3（n=13）目标一致，且 01/02/05 正确字母 A、B、C 互不相同；运行 `node extension/tools/validate-extension.mjs --only=gext-physics-induction,gext-physics-ac-em,gext-physics-optics,gext-physics-modern,gext-physics-experiments,gext-physics-comprehensive`，结果 PASS（0 error，warning 0；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。
- 原创与重复检查：扩展题库 810 题题干逐字比对未发现重复；与工作区 v1 物理 15 题的题干和选项拼接文本作字符二元组相似度检查，本题组最高约 0.22，属“关于……下列说法正确的是”等学科通用表述，未发现抄录迹象；5 题解析均针对本题数值和选项个别化编写。未做全网检索（见不确定项）。
- 分类级备注：物理 18 个点中 `recommended=true` 有 17 个（94.4%），高于指南“建议每科约 60%–80%”的参考区间；PH-3 六个点中 5 个为 true、综合建模为 false，逐点看本题组 5 个 true 均属高考高频核心内容，定位合理。该比例属分类级口径问题，供负责人统筹，不影响本题点结论。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、楞次定律方向、导体棒切割与闭合电路计算、安培力与牛顿第二定律、动量定理与电荷量/热量分配、03 题评分要点、04 题多选完整性、05 题挑战难度、元数据与格式；5 题均 verified，本题点通过。

不确定项：未做全网查重，原创性依据 `source=原创`、题面与解析的内部证据以及与扩展题库、v1 物理题的比对判断；05 题“最终停止”是无摩擦理想化表述（速度渐近衰减、位移有限），属于高中电磁感应常规处理，不影响位移与热量结果；未发现其他影响结论的疑点。
