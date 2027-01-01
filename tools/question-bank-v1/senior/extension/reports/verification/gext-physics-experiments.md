# 验证记录 · 物理实验与探究（gext-physics-experiments）

- 验证者：gext-v-ph3
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再对照官方答案、参考答案与解析；未参与本点写作。）

- **01**：电火花计时器使用 220 V 交流电源，频率 50 Hz 时打点周期 $T=\frac1f=0.02\ \mathrm{s}$，A 对。电磁打点计时器使用低压交流电源（约 8 V，不同型号略有差异），不能接 220 V 交流电源，B 错。纸带记录位移与时间，需用平均速度或逐差法间接求瞬时速度，不能直接读出，C 错。相邻两点时间间隔一定，距离越大说明运动越快，D 错。独立答案：A。
- **02**：电压表视为理想电压表，由闭合电路欧姆定律 $U=E-Ir$，代入两组数据：$1.40=E-0.20r$，$1.25=E-0.50r$；两式相减 $0.15=0.30r$，得 $r=0.50\ \Omega$；代回 $E=1.40+0.20\times0.50=1.50\ \mathrm{V}$。对照：A 把第一组路端电压 1.40 V 直接当电动势；C 误用 $\Delta U/I_2$ 得 0.30 Ω；D 误写 $U=E+Ir$ 得 1.30 V。独立答案：B。
- **03**：（1）$\Delta E_k=\frac12m(v_B^2-v_A^2)=\frac12\times0.20\times(2.20^2-1.00^2)\ \mathrm{J}=\frac12\times0.20\times3.84\ \mathrm{J}=0.384\ \mathrm{J}$。（2）$\Delta E_p=mgh=0.20\times9.80\times0.200\ \mathrm{J}=0.392\ \mathrm{J}$。（3）二者近似相等，相对偏差 $\frac{0.392-0.384}{0.392}\times100\%\approx2.0\%$，在实验误差允许范围内重物机械能守恒；$\Delta E_k$ 略小于 $\Delta E_p$ 的主要原因是重物与纸带下落时受空气阻力，纸带与打点计时器限位孔间存在摩擦阻力，阻力做负功，使部分机械能转化为内能。数据自洽性校验：由 $(v_B^2-v_A^2)=2ah$ 得 $a=\frac{3.84}{2\times0.200}=9.6\ \mathrm{m/s^2}=g-0.2\ \mathrm{m/s^2}$，相当于约 $0.2\ \mathrm{m/s^2}$ 的恒定阻力加速度，对应 $mgh$ 中约 $0.008\ \mathrm{J}$ 的损失，与题给数据吻合，符合真实实验中“略小”的特征。独立答案：$0.384\ \mathrm{J}$；$0.392\ \mathrm{J}$；在误差允许范围内守恒，主要因空气阻力和纸带摩擦做负功。
- **04**：A 对：螺旋测微器分度值为 0.01 mm，读数需估读到 0.001 mm。B 对：平衡摩擦力时不应挂沙桶（或槽码），应让小车拖着纸带在木板上匀速下滑。C 对：多用电表欧姆挡测电阻前要短接表笔欧姆调零，更换倍率后必须重新调零。D 错：应从摆球经过最低点时开始计时以减小计时误差，但应测 30～50 次全振动的时间再求周期，直接测一次全振动时间误差太大。独立答案：ABC。
- **05**：第 1 条到第 6 条亮纹中心间有 $6-1=5$ 个条纹间距，$\Delta x=\frac{x_6-x_1}{5}=\frac{9.120-1.620}{5}\ \mathrm{mm}=\frac{7.500}{5}\ \mathrm{mm}=1.500\ \mathrm{mm}$；由 $\Delta x=\frac{l}{d}\lambda$ 得 $\lambda=\frac{d\Delta x}{l}=\frac{0.250\times10^{-3}\times1.500\times10^{-3}}{0.750}\ \mathrm{m}=5.00\times10^{-7}\ \mathrm{m}=500\ \mathrm{nm}$。若误把 7.500 mm 当作 4 个条纹间距，则 $\Delta x'=\frac{7.500}{4}\ \mathrm{mm}=1.875\ \mathrm{mm}$，$\lambda'=\frac{0.250\times10^{-3}\times1.875\times10^{-3}}{0.750}\ \mathrm{m}=6.25\times10^{-7}\ \mathrm{m}=625\ \mathrm{nm}>500\ \mathrm{nm}$，测量值偏大。对照：A 的 417 nm 是按 6 个间距计算（$7.500/6=1.250\ \mathrm{mm}$），偏差方向也不符；B 正确值应为 500 nm；D 偏差方向应为偏大。独立答案：$500\ \mathrm{nm}$，偏大，即 C。

## 对照结果

- `qb-v1-gext-physics-experiments-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，电火花计时器的 220 V 交流电源与 0.02 s 打点周期正确，电磁打点计时器约 8 V 低压交流的说明符合教材通行数据；B、C、D 的错因准确；四项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-experiments-02`：verified。官方答案 B（$1.50\ \mathrm{V}$，$0.50\ \Omega$），与独立答案一致；解析以“正确答案：B。”开头，由两组 $U$、$I$ 列方程解出 $r=0.50\ \Omega$、$E=1.50\ \mathrm{V}$ 正确；A（1.40 V 当电动势）、C（误用 $\Delta U/I_2$ 得 0.30 Ω）、D（$U=E+Ir$ 得 1.30 V）的错因和数值均对应；“电压表视为理想电压表”条件使数据无需修正，无第二正确项。
- `qb-v1-gext-physics-experiments-03`：verified。参考答案与独立结果一致：$\Delta E_k=0.384\ \mathrm{J}$、$\Delta E_p=0.392\ \mathrm{J}$、相对偏差约 2.0%、在误差允许范围内守恒、主要阻力为空气阻力和纸带与限位孔摩擦；reference 以“参考答案：”开头并含“评分要点：”，分点 $2+2+2+2=8$ 分，覆盖三问；明确分别求两点动能再相减同样给分、错用 $\frac12mv_B^2$ 或漏减 $\frac12mv_A^2$ 的扣分，以及结论写成“一定守恒”或“减少 0.008 J 因此不守恒”不给结论分，评分可操作；$g=9.80\ \mathrm{m/s^2}$ 已明确，三位有效数字保留正确，数据物理自洽，无超纲。
- `qb-v1-gext-physics-experiments-04`：verified。官方答案 ABC，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：ABC。”开头；A（估读到 0.001 mm）、B（平衡摩擦力不挂沙桶并拖纸带匀速）、C（欧姆挡调零及换倍率重调）正确，D（应测 30～50 次全振动，不能只测一次）错误且错因清晰；答案完整、无第二正确项；目标组合 ABC 与 `workplan.json` 一致。
- `qb-v1-gext-physics-experiments-05`：verified。官方答案 C（$500\ \mathrm{nm}$，偏大），与独立答案一致；解析以“正确答案：C。”开头，正确识别第 1 到第 6 条亮纹间为 5 个条纹间距，$\Delta x=1.500\ \mathrm{mm}$、$\lambda=500\ \mathrm{nm}$；按 4 个间距得 625 nm 并判断“偏大”正确；A（按 6 个间距得约 417 nm）、B（625 nm 非正确方法结果）、D（偏差方向错）的错因和数值均对应；$d=0.250\ \mathrm{mm}$、$l=0.750\ \mathrm{m}$、读数与“已消除零点误差”条件完整，挑战难度合适。

### 元数据与格式检查

- 元数据：`id=gext-physics-experiments`、`categoryId=gext-physics`、`module=实验与综合`、`title=物理实验与探究` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true` 与实验在高考中的核心地位相符；`aliases` 5 个（力学实验、电学实验、打点计时器、验证机械能守恒、双缝干涉测波长）覆盖检索词；`v1Links=[]` 与 v1 无直接对应点的实际一致；`scope` 覆盖打点计时器、刻度尺、螺旋测微器、多用电表，研究匀变速直线运动、探究加速度与力/质量关系、验证机械能守恒、测电源电动势和内阻、测电阻率、单摆测重力加速度、双缝干涉测波长等实验的原理、操作、数据处理与误差分析，并排除超纲实验、危险操作与复杂拟合；`keyPoints` 5 条可操作；`examFocus`、`avoid` 与题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-experiments`、`topic=物理实验与探究`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-experiments-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 3～5 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 3 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析均以“正确答案：X。”开头并与答案一致；未发现答案泄漏、图片、外链、代码块或禁用占位词。
- 内容边界：逐题核查，均属高中物理基本仪器与必做实验范围；01 只考打点计时器使用，02 测电动势和内阻，03 验证机械能守恒，04 操作与读数规范，05 双缝干涉测波长；实验装置、操作步骤与数据均用文字给出，无危险操作、超纲拟合或装置图依赖。
- 目标与校验：独立核对答案目标 01=A、02=B、04=ABC、05=C，与 `workplan.json` 中 PH-3（n=17）目标一致，且 01/02/05 正确字母 A、B、C 互不相同；运行 `node extension/tools/validate-extension.mjs --only=gext-physics-induction,gext-physics-ac-em,gext-physics-optics,gext-physics-modern,gext-physics-experiments,gext-physics-comprehensive`，结果 PASS（0 error，warning 0；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。
- 原创与重复检查：扩展题库 810 题题干逐字比对未发现重复；与工作区 v1 物理 15 题的题干和选项拼接文本作字符二元组相似度检查，本题组最高约 0.13，属学科通用表述，未发现抄录迹象；5 题解析均针对本题数据与选项个别化编写。未做全网检索（见不确定项）。
- 分类级备注：物理 18 个点中 `recommended=true` 有 17 个（94.4%），高于指南“建议每科约 60%–80%”的参考区间；PH-3 六个点中 5 个为 true、综合建模为 false，逐点看本题组 5 个 true 均属高考高频核心内容，定位合理。该比例属分类级口径问题，供负责人统筹，不影响本题点结论。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、打点计时器与电表/螺旋测微器操作、测电动势和内阻的数据处理、验证机械能守恒的动能与势能计算及误差归因、双缝干涉 5 个条纹间距与偏大判断、03 题评分要点、04 题多选完整性、05 题挑战难度、元数据与格式；5 题均 verified，本题点通过。

不确定项：未做全网查重，原创性依据 `source=原创`、题面与解析的内部证据以及与扩展题库、v1 物理题的比对判断；实验数据为题目给定的合理示意数据（如“某同学”测得），03 的 $v_A$、$v_B$、$h$ 与 $g=9.80\ \mathrm{m/s^2}$ 在考虑约 $0.2\ \mathrm{m/s^2}$ 阻力加速度时彼此自洽，05 的读数与 500 nm 波长在常规双缝实验参数下合理，未发现拼凑或矛盾；未发现其他影响结论的疑点。
