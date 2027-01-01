# 验证记录 · 几何光学与光的波动性（gext-physics-optics）

- 验证者：gext-v-ph3
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再对照官方答案、参考答案与解析；未参与本点写作。）

- **01**：肥皂膜上、下表面反射的两列光频率相同、相位差恒定，在薄膜表面叠加形成彩色干涉条纹，属薄膜干涉；雨后彩虹是水滴对太阳光的折射与色散，泊松亮斑是光绕过不透明圆板边缘的衍射，立体电影利用两片透振方向不同的偏振片，属偏振。独立答案：B。
- **02**：由折射定律 $n=\frac{\sin i}{\sin r}=\frac{\sin45^\circ}{\sin30^\circ}=\frac{\sqrt2/2}{1/2}=\sqrt2$；光在介质中速度 $v=\frac{c}{n}=\frac{3.0\times10^8}{\sqrt2}\ \mathrm{m/s}=1.5\sqrt2\times10^8\ \mathrm{m/s}\approx2.12\times10^8\ \mathrm{m/s}$。对照：误取 $n=1.5$ 得 B，误用 $v=cn$ 得 C，误取 $n=2$ 得 D。独立答案：A。
- **03**：（1）光从水射向空气，临界角满足 $\sin C=\frac1n=\frac1{\sqrt2}$，故 $C=45^\circ$。（2）透光区域边缘光线到达水面时的入射角恰为临界角，由几何关系 $r=h\tan C=2.0\times\tan45^\circ\ \mathrm{m}=2.0\ \mathrm{m}$（也可用 $r=\frac{h\sin C}{\sqrt{1-\sin^2C}}$ 得同一结果）。（3）区域为圆形，$S=\pi r^2=\pi\times(2.0)^2\ \mathrm{m^2}=4\pi\ \mathrm{m^2}\approx12.6\ \mathrm{m^2}$（三位有效数字）。（4）该光线从水射向空气，入射角 $60^\circ>C=45^\circ$，满足全反射条件，不能从水面射出。独立答案：$C=45^\circ$；$r=2.0\ \mathrm{m}$；$S\approx12.6\ \mathrm{m^2}$；不能射出，因发生全反射。
- **04**：A 对：同一装置 $\Delta x=\frac{L}{d}\lambda$，红光波长大于紫光，故红光相邻亮条纹间距更大。B 错：偏振现象说明光是横波，不是纵波。C 错：光导纤维利用全反射，光须从光密介质射向光疏介质，内芯折射率应大于外套。D 对：衍射是波特有的现象，说明光具有波动性；波长越长衍射越明显。独立答案：AD。
- **05**：光从空气射入玻璃，$\sin r=\frac{\sin i}{n}=\frac{\sin60^\circ}{\sqrt3}=\frac{\sqrt3/2}{\sqrt3}=\frac12$，故 $r=30^\circ$。玻璃内路程 $s=\frac{d}{\cos r}=\frac{3.0\times10^{-2}}{\cos30^\circ}\ \mathrm{m}=0.020\sqrt3\ \mathrm{m}\approx3.464\ \mathrm{cm}$；光在玻璃中速度 $v=\frac{c}{n}=\frac{3.0\times10^8}{\sqrt3}\ \mathrm{m/s}=\sqrt3\times10^8\ \mathrm{m/s}$；传播时间 $t=\frac{s}{v}=\frac{0.020\sqrt3}{\sqrt3\times10^8}\ \mathrm{s}=2.0\times10^{-10}\ \mathrm{s}$。上、下表面平行，出射光与入射光平行；由几何关系，两平行光线间垂直距离（侧移量）$\Delta x=\frac{d\sin(i-r)}{\cos r}=\frac{3.0\times\sin(60^\circ-30^\circ)}{\cos30^\circ}\ \mathrm{cm}=\frac{1.5}{\sqrt3/2}\ \mathrm{cm}=\sqrt3\ \mathrm{cm}\approx1.73\ \mathrm{cm}$。校验：下表面入射角仍为 $r=30^\circ$，小于玻璃对空气的临界角 $\arcsin\frac1{\sqrt3}\approx35.3^\circ$，故光确能从下表面射出。对照：A 的 $1.0\times10^{-10}\ \mathrm{s}$ 是误用 $\frac{d}{c}$；B 的 $1.50\ \mathrm{cm}$ 是漏除 $\cos r$，得 $d\sin(i-r)$；C 的 $3.00\ \mathrm{cm}$ 是把分母误作 $\cos i$。独立答案：$2.0\times10^{-10}\ \mathrm{s}$，$1.73\ \mathrm{cm}$，即 D。

## 对照结果

- `qb-v1-gext-physics-optics-01`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，正确识别肥皂膜彩色条纹为薄膜干涉；A（彩虹为折射、色散）、C（泊松亮斑为衍射）、D（立体电影为偏振）错因准确；现象归属清晰、四项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-optics-02`：verified。官方答案 A（$1.5\sqrt2\times10^8\ \mathrm{m/s}$），与独立答案一致；解析以“正确答案：A。”开头，$n=\sqrt2$、$v=\frac{c}{n}=1.5\sqrt2\times10^8\ \mathrm{m/s}$ 正确；B（$n=1.5$）、C（误用 $cn$）、D（$n=2$）的错因和结果均对应；无第二正确项。
- `qb-v1-gext-physics-optics-03`：verified。参考答案与独立结果完全一致：$C=45^\circ$、$r=2.0\ \mathrm{m}$、$S=4\pi\ \mathrm{m^2}\approx12.6\ \mathrm{m^2}$、$60^\circ$ 光线发生全反射不能射出；reference 以“参考答案：”开头并含“评分要点：”，分点 $2+3+2+3=10$ 分，说明透光区域边缘入射角等于临界角、给出等价半径公式、对不带单位的扣分与第（4）问理由分值均有明确规定，评分可操作；水深、折射率、空气折射率取 1、只考虑首次到达水面等条件完整，三位有效数字符合要求，无超纲。
- `qb-v1-gext-physics-optics-04`：verified。官方答案 AD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：AD。”开头；A（红光波长长、条纹间距大）和 D（衍射表明波动性、波长越长越明显）正确，B（偏振说明横波而非纵波）、C（内芯折射率应大于外套）错误且错因清晰；答案完整、无第二正确项；目标组合 AD 与 `workplan.json` 一致。
- `qb-v1-gext-physics-optics-05`：verified。官方答案 D（$2.0\times10^{-10}\ \mathrm{s}$，$1.73\ \mathrm{cm}$），与独立答案一致；解析以“正确答案：D。”开头，完整给出 $r=30^\circ$、$s=\frac{d}{\cos r}$、$v=\frac{c}{n}$、$t=2.0\times10^{-10}\ \mathrm{s}$ 与 $\Delta x=\frac{d\sin(i-r)}{\cos r}=\sqrt3\ \mathrm{cm}$，侧移量取两平行光线间的垂直距离，定义与公式一致；A、B、C 的错因与数值均对应，补充的两种时间错解数量级也正确；下表面入射角 $30^\circ$ 小于临界角 $35.3^\circ$，与“光从下表面射出”条件自洽；作为挑战题步骤与计算量合适。

### 元数据与格式检查

- 元数据：`id=gext-physics-optics`、`categoryId=gext-physics`、`module=光学与近代物理`、`title=几何光学与光的波动性` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true` 与光学核心内容定位相符；`aliases` 5 个（光的折射、全反射、双缝干涉、光的波动性、光的偏振）覆盖检索词；`v1Links=["physics-wave-frequency"]` 为真实存在的 senior v1 知识点 ID；`scope` 覆盖折射定律与折射率、光速、全反射与临界角、光导纤维与平行玻璃砖光路、双缝干涉、薄膜干涉、衍射、偏振与色散，并排除薄透镜成像公式、偏振定量计算（马吕斯定律）、电磁说定量推导和复杂棱镜作图；`keyPoints` 5 条可操作；`examFocus`、`avoid` 与题组边界一致；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-optics`、`topic=几何光学与光的波动性`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-optics-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 4 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析均以“正确答案：X。”开头并与答案一致；未发现答案泄漏、图片、外链、代码块或禁用占位词。
- 内容边界：逐题核查，均只涉及高中几何光学与光的波动性共通内容；05 的平行玻璃砖光路、03 的全反射与透光区域均用文字给足几何条件，不依赖光路图；未使用薄透镜成像公式、马吕斯定律或复杂棱镜作图，符合 `avoid` 与高中范围。
- 目标与校验：独立核对答案目标 01=B、02=A、04=AD、05=D，与 `workplan.json` 中 PH-3（n=15）目标一致，且 01/02/05 正确字母 B、A、D 互不相同；运行 `node extension/tools/validate-extension.mjs --only=gext-physics-induction,gext-physics-ac-em,gext-physics-optics,gext-physics-modern,gext-physics-experiments,gext-physics-comprehensive`，结果 PASS（0 error，warning 0；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。
- 原创与重复检查：扩展题库 810 题题干逐字比对未发现重复；与工作区 v1 物理 15 题的题干和选项拼接文本作字符二元组相似度检查，本题组最高约 0.19，属学科通用表述，未发现抄录迹象；5 题解析均针对本题数据与选项个别化编写。未做全网检索（见不确定项）。
- 分类级备注：物理 18 个点中 `recommended=true` 有 17 个（94.4%），高于指南“建议每科约 60%–80%”的参考区间；PH-3 六个点中 5 个为 true、综合建模为 false，逐点看本题组 5 个 true 均属高考高频核心内容，定位合理。该比例属分类级口径问题，供负责人统筹，不影响本题点结论。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、折射定律与折射率、全反射临界条件、透光区域几何与有效数字、双缝干涉与偏振概念、平行玻璃砖侧移量公式与下表面出射条件、03 题评分要点、04 题多选完整性、05 题挑战难度、元数据与格式；5 题均 verified，本题点通过。

不确定项：未做全网查重，原创性依据 `source=原创`、题面与解析的内部证据以及与扩展题库、v1 物理题的比对判断；05 题“侧移量”按“入射光线与出射光线两平行线间的垂直距离”理解，与公式 $\frac{d\sin(i-r)}{\cos r}$ 及 1.73 cm 一致，属于平行玻璃砖侧移量的通行定义；未发现其他影响结论的疑点。
