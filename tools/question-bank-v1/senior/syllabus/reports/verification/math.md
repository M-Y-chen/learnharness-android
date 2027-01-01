# 验证记录 · 数学知识库（gks-math）

- 验证者：gks-v-math
- 日期：2027-01-01
- 结论：通过
- 验证对象：`syllabus/data/math/` 下 8 个模块 JSON，共 46 个知识点（`gks-math`）；`plan.json` 目标 `targetPoints=42`、每模块 `minPointsPerModule=4`
- 只读结构校验：`node syllabus/tools/validate-syllabus.mjs --subject=math` → **PASS（0 error / 0 warning）**；46/42 点，8/8 模块，46/46 点关联基准题组，涉及 21 个 gext 题组
- 复核说明：作者按 task-108 修订后，本次复核确认原 B1–B4 已全部关闭、N1–N12 可操作项已修订；未发现新矛盾或新增阻塞问题，结论更新为通过；`task-94` 完成。
- 写入声明：本次复核仅更新本报告（`syllabus/reports/verification/math.md`）；复核过程中未修改 `syllabus/data/math/`、`plan.json`、`sources/`、`tools/`、`extension/`、其他学科数据或其他报告；未运行 `build-syllabus`；未新增题目或答案。

## 覆盖核对

### 一、模块、点数与逐模块结论（复核后）

| 模块 ID | 模块标题 | 点数 | 对应课标内容 | 复核后结论 |
|---|---|---:|---|---|
| `math-comp-preparatory` | 必修·预备知识 | 6 | 必修主题一：集合、常用逻辑用语、相等关系与不等关系、从函数观点看一元二次方程和一元二次不等式 | 覆盖完整；集合、逻辑、不等式、二次关系核对通过；N12 基本不等式“一正”措辞已修正；无阻塞项，通过。 |
| `math-comp-functions` | 必修·函数 | 8 | 必修主题二：函数概念与性质、幂函数/指数函数/对数函数、三角函数、函数应用 | 覆盖完整；指对函数、三角函数、零点与模型核对通过；原 B4（`gks-math-function-zeros` 二分法精度表述）已修复并复核通过；无阻塞项，通过。 |
| `math-comp-geometry` | 必修·几何与代数 | 5 | 必修主题三：平面向量及其应用（含解三角形）、复数、立体几何初步 | 覆盖完整；向量、复数、立体几何定理与公式核对通过；本轮未修改，沿用初检结论；无阻塞项，通过。 |
| `math-comp-probability` | 必修·概率与统计 | 4 | 必修主题四：概率（随机事件与古典概型、独立性）、统计（获取数据、抽样、统计图表、用样本估计总体） | 覆盖完整；古典概型、抽样、方差口径核对通过；原 B2（`gks-math-sample-estimation` 百分位数端点）已修复并复核通过；N3、N12 同步修正；无阻塞项，通过。 |
| `math-sel-functions` | 选择性必修·函数 | 6 | 选择性必修主题一：数列、一元函数导数及其应用 | 覆盖完整；等差/等比数列、求和、导数概念/运算/应用核对通过；原 B1（`gks-math-sequence-sum`）、B3（`gks-math-sequence-geometric`）已修复并复核通过；N1、N2、N9、N11 已修正；无阻塞项，通过。 |
| `math-sel-geometry` | 选择性必修·几何与代数 | 7 | 选择性必修主题二：空间向量与立体几何、平面解析几何（直线、圆、圆锥曲线） | 覆盖完整；空间角/距离、直线与圆、椭圆/双曲线/抛物线、焦点弦/点差法/弦长核对通过；N4、N7、N12 已修正；无阻塞项，通过。 |
| `math-sel-probability` | 选择性必修·概率与统计 | 6 | 选择性必修主题三：计数原理、概率（条件概率、离散型随机变量、正态分布）、统计（成对数据、一元线性回归、2×2列联表） | 覆盖完整；计数原理/二项式、条件概率/全概率、二项/超几何/正态、回归/χ² 检验核对通过；N8 边界口径已修正；无阻塞项，通过。 |
| `math-modeling` | 数学建模与探究 | 4 | 必修主题五 + 选择性必修主题四：数学建模活动与数学探究活动；并与必修主题二 4. 函数应用（2）函数与数学模型衔接 | 覆盖完整，建模流程、课题研究、探究、数据与报告评价设置合理；N5、N6、N10 已修正；无阻塞项，通过。 |

**总体**：46 点，8 模块，46≥42；每模块不低于 4 点（最少 4 点，最多 8 点）；46≤42+8=50；`data/math/` 仅含 `plan.json` 列出的 8 个模块文件，无额外文件；46 个点 ID 全局唯一、标题无重复；8 个模块的 `moduleTitle` 与 `plan.json` 一致；修订后 46 点/8 模块/ID/字段/`relatedGext` 均未变化。共 21 个 gext 题组被引用，46/46 点有至少 1 个关联题组（100%），每个点 1–2 个、无重复。

### 二、课标内容要求覆盖矩阵

以下按 `sources/extracted/math.txt` 的 `=== PAGE N ===`（物理页）与课标“课程内容”逐条核对；修订未改变覆盖范围，每个官方条目至少被一个点覆盖。

- **必修主题一 预备知识（PDF 第 23–25 页）**：1. 集合 → `gks-math-set-concept`、`gks-math-set-operations`；2. 常用逻辑用语 → `gks-math-logic-basics`；3. 相等关系与不等关系 → `gks-math-inequality-properties`、`gks-math-basic-inequality`；4. 从函数观点看一元二次方程和一元二次不等式 → `gks-math-quadratic-relations`。
- **必修主题二 函数（PDF 第 27–31 页）**：1. 函数概念与性质 → `gks-math-function-concept`、`gks-math-function-properties`；2. 幂函数、指数函数、对数函数 → `gks-math-power-exponential`、`gks-math-logarithm`；3. 三角函数（角与弧度、概念和性质、同角关系、恒等变换、应用）→ `gks-math-trig-concept`、`gks-math-trig-graph`、`gks-math-trig-identities`；4. 函数应用（二分法、函数与数学模型）→ `gks-math-function-zeros`；函数模型另在 `gks-math-modeling-models` 深化。
- **必修主题三 几何与代数（PDF 第 33–37 页）**：1. 平面向量及其应用（概念、运算、基本定理及坐标表示、应用与解三角形）→ `gks-math-plane-vectors`、`gks-math-triangle-solving`；2. 复数（概念、运算）→ `gks-math-complex-numbers`；3. 立体几何初步（基本立体图形、基本图形位置关系）→ `gks-math-solid-figures`、`gks-math-solid-relations`。
- **必修主题四 概率与统计（PDF 第 39–41 页）**：1. 概率（随机事件与概率、随机事件的独立性）→ `gks-math-classical-probability`、`gks-math-event-independence`；2. 统计（获取数据、抽样、统计图表、用样本估计总体）→ `gks-math-sampling-charts`、`gks-math-sample-estimation`。
- **必修主题五 数学建模活动与数学探究活动（PDF 第 42–44 页）**：→ `gks-math-modeling-process`、`gks-math-inquiry-activity`、`gks-math-modeling-data-report`，并与 `gks-math-modeling-models` 衔接。
- **选择性必修主题一 函数（PDF 第 46–47 页）**：1. 数列（数列概念、等差数列、等比数列）→ `gks-math-sequence-arithmetic`、`gks-math-sequence-geometric`、`gks-math-sequence-sum`；2. 一元函数导数及其应用（概念及意义、运算、应用）→ `gks-math-derivative-concept`、`gks-math-derivative-monotonicity`、`gks-math-derivative-applications`。
- **选择性必修主题二 几何与代数（PDF 第 50–52 页）**：1. 空间向量与立体几何（空间直角坐标系、空间向量及其运算、基本定理及坐标表示、空间向量的应用）→ `gks-math-space-vector-basic`、`gks-math-space-vector-applications`；2. 平面解析几何（直线与方程、圆与方程、圆锥曲线与方程）→ `gks-math-line-equations`、`gks-math-circle`、`gks-math-conic-ellipse`、`gks-math-conic-hyperbola-parabola`、`gks-math-conics-comprehensive`。
- **选择性必修主题三 概率与统计（PDF 第 54–56 页）**：1. 计数原理（两个基本计数原理、排列与组合、二项式定理）→ `gks-math-counting-binomial`；2. 概率（随机事件的条件概率、离散型随机变量及其分布列、正态分布）→ `gks-math-conditional-probability`、`gks-math-random-variables`、`gks-math-normal-distribution`；3. 统计（成对数据的统计相关性、一元线性回归模型、2×2列联表）→ `gks-math-correlation-regression`、`gks-math-contingency-table`。
- **选择性必修主题四 数学建模活动与数学探究活动（PDF 第 58 页）**：→ `gks-math-modeling-process`、`gks-math-inquiry-activity`、`gks-math-modeling-data-report`，含必修/选择性必修各完成一个课题、延续课题须说明差异与新结果、报告/答辩/评价等要求。

**覆盖判断**：必修四个内容主题（集合逻辑、函数、几何代数、概率统计）与选择性必修三个内容主题（数列导数、空间向量与解析几何、计数原理与概率统计）均有对应模块；必修主题五与选择性必修主题四单列为 `math-modeling`。统计、概率、计数原理、立体几何、解析几何、数列、导数、三角、向量、复数、不等式等主干全部覆盖；未发现重大遗漏或单纯重复。函数模型在 `gks-math-function-zeros` 与 `gks-math-modeling-models`、课题/报告在 `gks-math-modeling-process`、`gks-math-inquiry-activity`、`gks-math-modeling-data-report` 各有侧重，属有意分层与衔接，不是重复设点。点数分布 6/8/5/4/6/7/6/4 与内容容量大体匹配；必修概率统计和建模各 4 点相对精简，但均覆盖课标全部条目，未因此漏掉主干。

**选学与范围核查**：贝叶斯公式（PDF 第 55 页标“选学”）、数学归纳法（PDF 第 46 页标“选学”）、复数的三角表示（PDF 第 35 页标“选学”）以及函数/对数/几何/解析几何/微积分的历史发展选学内容，均未列为核心，只在相应 `boundary` 说明不作为核心或考试要求；未把选学内容误列为核心必考。三视图、几何概型、系统抽样、线性规划、定积分、参数方程/极坐标、椭圆/双曲线第二定义与准线等未进入核心（抛物线定义与准线属课标要求，已正确列入）；`boundary` 对范围的处理总体准确。洛必达法则、泰勒展开、拉格朗日中值定理、Schur/Young 不等式、特征方程、生成函数等只在 `boundary` 或 `commonMistakes` 中作为“不使用/不要求”出现，未作为方法或公式列入。本轮修订未改变上述范围边界。

## 独立核验摘要

### 一、复核方法与覆盖面

1. 初检阶段已通读 `AUTHORING-GUIDE.md`（含 5.2 验证协议、3.2 字段与内容质量要求）、`plan.json` 数学条目、`sources/README.md`、`sources/extracted/math.txt` 的课程内容与教学提示（必修主题一至五、选择性必修主题一至四、学业质量开头）及 `extension/taxonomy-plan.json` 的 21 个 `gext-math` 点与对应题组；本轮复核以 task-108 修订后的数据为对象，重读所有受影响点。
2. 本轮复核全部 **19 个有修订的点**：`gks-math-sequence-arithmetic`、`gks-math-sequence-geometric`、`gks-math-sequence-sum`、`gks-math-function-zeros`、`gks-math-sample-estimation`、`gks-math-sampling-charts`、`gks-math-event-independence`、`gks-math-basic-inequality`、`gks-math-derivative-applications`、`gks-math-derivative-concept`、`gks-math-circle`、`gks-math-line-equations`、`gks-math-conics-comprehensive`、`gks-math-counting-binomial`、`gks-math-random-variables`、`gks-math-modeling-process`、`gks-math-modeling-models`、`gks-math-inquiry-activity`、`gks-math-modeling-data-report`；未修改的模块/点沿用初检结论。
3. 逐点检查 B1–B4 的修订是否真正关闭：重推 `S_n` 与 `a_n` 的关系、百分位数在 0<p<100 与端点 p=0/100 的规则、等比数列与指数函数关系的 q 条件、二分法误差界；同时核对 `knowledge`/`formulas`/`methods`/`commonMistakes`/`boundary` 之间是否仍自洽，检查 N1–N12 的同步修改是否引入新矛盾。
4. 复核 46/46 点的 `curriculumRef.section` 与 `pages` 对照 `math.txt` 的 `=== PAGE N ===`（重点复核已改的 `gks-math-derivative-applications`）；复核 46/46 点 `relatedGext` 与 21 个 `gext-math` 题组的对应关系未变。
5. 运行只读 `node syllabus/tools/validate-syllabus.mjs --subject=math`；程序化复核 46 点/8 模块/ID/标题/字段/条数/关联题组；扫描禁用内容（新题、答案、图片、外链、占位、营销/保证表述）；用最长公共子串法（先去空白与标点，按 12 字种子匹配后向两侧延伸）重算 `contentRequirements`、`knowledge`、`methods`、`commonMistakes`、`examFocus` 与课标文本的重合度。
6. 局限：未逐页打开官方 PDF 扫描版比对版式，页码以 `math.txt` 的 `PAGE N` 标记（PDF 物理页）为准；3σ 概率与 χ² 临界值不在课标正文，按现行人教A 口径核对；未重新核验 gext 题库答案与解析（该题库已验收），只核对题组主题、题干与知识点相关性；未做数据库级全文查重，重合度检查为最长公共子串法；“未发现错误”不等于绝对无错。

### 二、逐模块复核结论

- **`math-comp-preparatory`（必修·预备知识，6 点）**：集合概念/表示、集合关系与运算、充要条件与量词命题否定、不等式性质、基本不等式、二次函数/方程/不等式逐点核对。集合与逻辑、基本不等式取等、`1` 的代换、对勾函数单调性、二次不等式各 Δ/a 情形均正确；N12 的“一正”已改为“基本不等式要求 a、b≥0；求最值时通常要求各项为正”，与 `a,b≥0` 的公式一致；无新矛盾，复核通过。
- **`math-comp-functions`（必修·函数，8 点）**：函数概念/三要素/定义域、单调性/最值/奇偶性/周期性、幂指对函数、三角函数概念与图象、三角恒等变换、零点/二分法/函数模型逐点核对。B4 已修复：现表述为“给定精度 ε 时通常以区间长度小于 ε 为停止条件；零点在最终区间内，取区间内任一点（中点或端点）作近似值，误差不超过区间长度，从而小于 ε”，`commonMistakes` 同步改为“误以为区间长度小于精度时误差仍可能超过精度”；增长模型补充“一次函数保持恒定斜率增长”并明确“直线上升”形容一次函数；无新矛盾，复核通过。
- **`math-comp-geometry`（必修·几何与代数，5 点）**：平面向量概念/运算/数量积/投影/基本定理/坐标、解三角形（正弦/余弦定理、解的个数、面积）、复数概念/四则运算/模与共轭/几何意义、基本立体图形与表面积体积、空间点线面位置关系逐点核对。多解分类、复数除法与共轭、斜二测画法、平行垂直判定与性质定理及符号条件均正确；本轮未修改，无阻塞项，复核通过。
- **`math-comp-probability`（必修·概率与统计，4 点）**：获取数据/简单随机抽样/分层抽样/统计图表/样本估计总体、随机事件与古典概型/频率、独立性逐点核对。B2 已修复：百分位数计算规则限定 0<p<100，i 为整数时明确 1≤i≤n−1，并规定 p=0 取最小值、p=100 取最大值；`formulas`/`commonMistakes`/`boundary` 同步，端点不再出现第 0 项/第 n+1 项。N3 已修正为“分层样本均值一般不等于各层样本均值的简单算术平均；各层样本量相等时二者相等”，直方图众数补充“最高矩形唯一/并列最高”的取法；N12 独立性措辞已明确“正概率的独立事件一定可以同时发生，不是互斥事件”。无新矛盾，复核通过。
- **`math-sel-functions`（选择性必修·函数，6 点）**：数列概念、等差/等比数列、数列求和与递推、导数概念/运算/切线、单调性/极值/最值、导数综合应用逐点核对。B1 已修复：现分别给出 `S_n=An²+Bn`（a_n=2An−A+B，n≥1，等差型）与 `S_n=An²+Bn+C（C≠0）`（a1=A+B+C，n≥2 时 a_n=2An−A+B，需分段，一般非等差型），公式、方法、易错点同步；反例 `S_n=n²+1` 已能被正确解释。B3 已修复：限定 q>0 且 q≠1，区分 a1>0/a1<0 的增长、衰减，明确 q=1 为常数列、q<0 为摆动数列且 `q^x` 对非整数 x 无实数意义。N1 的 `S_n` 最值表述已改为“有最大值/最小值”并补 a2≤0 / a2≥0 的边界；N2 已补构造等比数列的 a1≠q/(1−p) 与常数列情形、`a_{n+1}=a_n²` 的 a_n>0 条件；N9 的边界“定积分……大学微积分内容”已改为“选修/非共同核心”；N11 的 `gks-math-derivative-applications` 页码已收窄为 PDF 第 47 页。无新矛盾，复核通过。
- **`math-sel-geometry`（选择性必修·几何与代数，7 点）**：空间直角坐标系、空间向量运算/基本定理/投影、空间向量应用、直线方程、圆、椭圆、双曲线/抛物线、直线与圆锥曲线综合逐点核对。N4 已修正：两圆位置关系补“内切 d=|r1−r2| 且 r1≠r2”“r1=r2 且 d=0 时重合”，两圆方程相减补“相切时得公切线、外离/内含/重合时不能作公共弦”；N7 已补“直线与 x 轴平行或重合时倾斜角为 0°”并给出 α=0° 时 k=0；N12 的“中点是否在曲线内部”已改为椭圆中点须在椭圆内、双曲线需结合中点位置与 Δ>0 判断。空间角/距离、圆与圆锥曲线公式未发现新矛盾，复核通过。
- **`math-sel-probability`（选择性必修·概率与统计，6 点）**：计数原理与排列组合、二项式定理与二项式系数、条件概率/乘法/全概率、离散型随机变量/二项/超几何、正态分布、一元线性回归/相关、2×2列联表与独立性检验逐点核对。N8 已修正：`boundary` 对二项式定理证明的要求改为“掌握用多项式乘法与计数原理证明的思路，不要求复杂技巧”；超几何分布表述改为“课标只要求了解均值，方差公式不作核心要求”，与课标 p55 一致。排列组合、二项式、条件概率/全概率、二项/超几何、正态 3σ、回归/χ² 检验均复核正确；无新矛盾，复核通过。
- **`math-modeling`（数学建模与探究，4 点）**：建模过程、函数模型选择/拟合/检验、探究活动/课题研究、数据与信息技术/成果表达逐点核对。N5 已修正：指数模型补 `y0>0、a>0 且 a≠1`、增长率模型补 `r>−1`，三角函数模型补 `A≠0、ω>0` 且周期 `T=2π/ω`；“直线上升”明确对应一次函数 `y=kx+b（k>0）`。N6 已修正：`modeling-process` 的“纳入综合素质评价”改为“研究成果与评价可存入学生个人学习档案，为招生提供参考”，`inquiry-activity` 与 `modeling-data-report` 同步采用“存入/归入个人学习档案、供招生参考”的表述。N10 已修正：`inquiry-activity` 第 1 条改写为自撰定义，83 字课标定义连续重合已消除；`modeling-process` 的建模定义也已改写。建模流程、课题四环节、数据/误差/报告/评价等与课标 p42–44、p58 一致；无新矛盾，复核通过。

### 三、高风险公式、条件与统计口径专项（含复核）

| 核查对象 | 独立核对与复核结论 |
|---|---|
| 集合与逻辑 | `p⇒q ⇔ A⊆B`、`A⊊B`/`A⊋B` 对应充分不必要/必要不充分、量词否定（`¬∀=∃¬`、`¬∃=∀¬`）、恒成立/能成立方向均正确。 |
| 不等式与基本不等式 | `√(ab)≤(a+b)/2` 的 `a,b≥0` 与 `a=b` 取等、`a²+b²≥2ab`（a,b∈R）、`1/x+1/y≥a+b+2√(ab)`（ax+by=1）、对勾函数单调性、二次不等式各 Δ/a 情形均正确；N12 的“一正”已与 `a,b≥0` 统一。 |
| 函数与指对 | 函数三要素/相同函数判定、定义域条件、指对定义域值域、换底公式、指对反函数、复合函数单调性、幂函数图象分类均正确。 |
| 三角与解三角形 | 弧度/扇形公式、同角关系、诱导公式、和差/二倍角/降幂/辅助角、`y=A sin(ωx+φ)` 变换与对称性、正弦/余弦定理、已知两边及一边对角解的个数分类、面积公式均正确。 |
| 向量与复数 | 数量积/投影数量与投影向量、共线/垂直坐标条件、向量三角不等式、复数四则运算/模/共轭/复平面、实系数二次方程虚根公式均正确。 |
| 数列与求和 | 等差/等比通项与求和、片段和、等差/等比数列与一次/指数函数联系、累加/累乘/构造等比/取倒数、裂项/错位相减/倒序相加/分组求和均核对；B1 的 `S_n=An²+Bn+C` 情形、B3 的 q 条件已按上述修正并复核；`S_n` 最值判据及边界已同步；其余公式与判据正确。 |
| 导数及其应用 | 导数定义与公式（含 `f(ax+b)` 型复合）、切线“在点/过点”、单调性与 `f′≥0` 的等号、极值必要/充分条件、闭区间最值、恒成立/存在性最值转化、零点个数、`e^x≥x+1`、`ln x≤x−1`、`sin x<x` 均正确；未将超纲工具作为方法；页码已收窄至 p47。 |
| 空间向量与立体几何 | 空间角（异面直线角、线面角、二面角）公式与范围、点面距 `|AB·n|/|n|`、点线距投影公式、线面/面面平行垂直的向量条件均正确。 |
| 直线与圆 | 倾斜角/斜率（含水平线 0° 约定）、点斜/两点/截距/一般式及各自适用条件、平行垂直一般式条件、点线距/平行线距、圆一般方程与半径、弦长、切线、两圆位置关系（含重合/相切）核对正确。 |
| 圆锥曲线 | 椭圆/双曲线定义与条件、焦点位置与 `a,b,c` 关系、离心率、焦半径、焦点三角形面积 `b² tan(θ/2)`、双曲线渐近线、抛物线四种标准方程/准线、焦点弦 `x1x2=p²/4`、`y1y2=−p²`、点差法斜率、弦长公式均正确；中点弦存在性表述已修正。 |
| 概率 | 条件概率、乘法公式、全概率公式、独立性与条件概率关系、二项分布 `E=np,D=np(1−p)`、超几何分布列与均值 `nM/N`、正态 `3σ`（0.6827/0.9545/0.9973）及对称性均正确；贝叶斯仅选学；独立性措辞已修正。 |
| 统计 | 集中趋势/离散程度、数据变换 `ax+b` 的均值/方差/标准差、频率分布直方图、回归系数与相关系数、残差、`χ²` 统计量与临界值（2.706/3.841/6.635/7.879/10.828）均正确；B2 的百分位数规则与端点约定已修复；分层均值/众数措辞已修正。 |
| 计数原理与二项式 | 分类/分步原理、排列数/组合数公式、捆绑/插空/倍缩/隔板、二项式定理/通项、二项式系数性质/最大项、赋值法均正确；证明深度口径已与课标一致。 |
| 建模 | 建模流程、函数模型增长比较、参数确定、拟合/检验/预测、误差/残差、报告与答辩、课题评价均合理；`直线上升`对应、周期/参数条件、综合素质评价表述已修正。 |

**数值/口径专项**：`1 rad=(180/π)°≈57°18′` 正确；`3σ` 概率 0.6827/0.9545/0.9973 与现行教材一致；`χ²` 自由度 1 的临界值 2.706/3.841/6.635/7.879/10.828 与标准表一致；样本方差采用 `1/n`（2019 人教A 口径），与旧教材 `1/(n−1)` 不同但自洽；排列组合采用 `A(n,m)`/`C(n,m)` 函数式记号，与教材 `A_n^m`/`C_n^m` 写法不同但含义一致，均属非阻塞口径说明。未发现错误数值或统计临界值；本轮修订未改动这些口径。

### 四、课标定位（页码与章节）

- 逐点核对 46/46 个 `curriculumRef`，全部能在 `math.txt` 的 `PAGE` 标记中找到对应章节；未发现章节归属错误或页码落在错误主题。页码使用 PDF 物理页而非印刷页，例如：课标印刷页 15（集合）对应物理页 23，数据写 `PDF 第 23 页`；印刷页 19（函数概念）对应物理页 27；印刷页 38（数列）对应物理页 46；选择性必修概率统计在物理页 54–56；建模主题在物理页 42–44、58。数据写法正确。
- 本轮复核重点确认 `gks-math-derivative-applications` 的页码已由“PDF 第 47–48 页”收窄为“PDF 第 47 页”，与其章节“（3）导数在研究函数中的应用”在 p47 的实际位置一致；p48 为教学提示与选学“（4）微积分的创立与发展”，不再被误作内容要求页。其余 45 点页码与初检一致，未改动。
- `gks-math-sequence-sum` 的括号“（通项公式与前 n 项和公式的关系）”、`gks-math-conics-comprehensive` 的括号“（直线与圆锥曲线的位置关系）”不是课标原小标题，而是对课标要求的说明；其内容分别对应物理页 46 和 51–52（单元导语“位置关系”+（3）圆锥曲线），不构成页码/章节错误，必要时可简化括号表述（非阻塞）。
- `plan.json` 数学 `sourceNote` 已由“物理 PDF”更正为“数学 PDF”，与 `sources/README.md` 及 `math.txt` 一致；其“必修主题一至四”后文已列“数学建模与探究”，不影响范围，若按课标章节全称可补“主题五”（非阻塞文档建议）。
- 抽查覆盖面为 46/46（100%），覆盖全部 8 模块；高风险点（集合逻辑、基本不等式、解三角形、数列、导数、圆锥曲线、概率统计、计数原理、建模）全部核对，本轮并复核 19 个修订点相关页码。

### 五、基准题关联（relatedGext）

- 修订后 `relatedGext` 未变化：全部为真实存在的 `gext-math` 点，未发现 `[]`、非法 ID、跨学科 ID、重复或超过 2 个的点；46/46 点关联（100%），共涉及 21 个 `gext` 题组，恰好覆盖 `taxonomy-plan.json` 中全部 21 个 `gext-math` 点。
- 相关性总体良好：集合逻辑、函数、指对、三角、向量复数、数列、立体几何、空间向量、直线圆、圆锥曲线、计数、概率、统计、建模等均有对应主题题组；例如 `gext-math-sequences-sum` 覆盖由 `S_n` 求通项、累加、裂项、错位相减、构造等比；`gext-math-statistics` 覆盖分层抽样、均值方差、回归、相关系数、独立性检验；`gext-math-probability` 覆盖古典概型、条件概率、二项分布、独立性、离散型随机变量。
- 最相近关联的可接受性与保留说明（非阻塞）：
  1. `gks-math-normal-distribution` → `gext-math-probability`：该题组 5 题无正态分布专属题，但与“概率与随机变量”主题最接近；按“不强求精确对应”可接受，建议后续补正态分布题组。
  2. `gks-math-conditional-probability` → `gext-math-probability`：有第 2、4 题条件概率/独立性，无全概率公式专属题；可接受。
  3. `gks-math-sample-estimation` → `gext-math-statistics`：有均值方差/回归/独立性检验，无百分位数专属题；可接受。
  4. `gks-math-modeling-process`、`gks-math-inquiry-activity`、`gks-math-modeling-data-report` → `gext-math-modeling`：题组是应用建模题，不是“建模流程/课题报告”本身，但为唯一建模题组，可接受为最相近关联。
  5. `gks-math-line-equations` → `gext-math-line-circle`：题组以直线与圆综合为主，无纯直线方程题；可接受。
  6. `gks-math-modeling-models` → `gext-math-modeling` 相关度较高（阶梯水价、利润、指数增长、气温三角模型、测量）；`gks-math-quadratic-relations` 同时关联 `gext-math-equations-inequalities` 与 `gext-math-zeros-models`，合理。
- 未重新核验 gext 题库答案（已验收），以上只判断题组主题与知识点相关性；本轮修订未改变任何关联。

### 六、格式、合规、原创性与内容深度

- **结构校验**：复核运行 `validate-syllabus.mjs --subject=math` 输出 PASS（0 error / 0 warning）；46/42 点、8/8 模块、46/46 关联、21 个题组；无错误或警告。46 点/8 模块/ID/字段/`relatedGext` 与修订前一致。
- **字段与深度**：46 点均满足必填字段、`curriculumRef.pages` 以 `PDF` 开头、`knowledge` 2–5 块（实为 3–5 块）、每块 bullets 2–6 条（共 9–15 条/点）、核心知识字数 550–1227（高于 320 阈值）、`methods` 3–4 条、`commonMistakes` 3 条、`examFocus` 63–109 字、`formulas` 3–6 条；每点均有概念/定理、公式、方法、易错点、考查方式，达到“可学”标准。未发现空泛占位、只有名词的条目或内部目的不明确的内容；修订点的修订未降低上述深度。
- **无新题/无答案/无图片/外链/占位/营销**：复核扫描未发现 `qb-`/`qb-v1-` 题目 ID、选项、答案、解析、“故选/正确答案”等（两处“答案”仅为“答案不一定唯一/模型与答案不唯一”，不是题目答案）；未发现 http/www 外链、图片或图表链接、TODO/TBD/待补/占位（“待定系数法”不是占位）；未发现“保证得分/押题/秒杀/提分”等营销或分数承诺；未新增题目。`commonMistakes` 中提到的“洛必达/泰勒”是错误做法提示，不是方法教学。
- **原创表达/课标重合（复核重算）**：`contentRequirements` 132 条中 19 条与课标连续重合 ≥30 字（最长 44 字，`gks-math-sequence-arithmetic`），属逐条要求概括；`knowledge` 563 条 bullet 中 4 条 ≥30 字（最长 43 字，均为 `gks-math-solid-relations` 的基本事实/定理陈述）；`methods` 141 条、`commonMistakes` 138 条、`examFocus` 46 条未检出 ≥30 字重合。`gks-math-inquiry-activity` 原 83 字课标定义重合已消除；未发现整点或整段成段照抄。`contentRequirements` 的 19 条较长概括可作为后续查重优化项（N10 残余，非阻塞）。
- **选学/超纲**：见“覆盖核对”选学核查；未将贝叶斯公式、数学归纳法、复数三角表示、微积分史等选学内容列为核心；未将洛必达、泰勒、中值定理、定积分、竞赛不等式等作为方法；`boundary` 对超纲/选学/拓展的说明总体充分；N9 已把定积分等从“大学微积分内容”改为“选修/非共同核心”。
- **修订一致性**：19 个修订点的 `knowledge`/`formulas`/`methods`/`commonMistakes`/`boundary` 已互相核对；未发现修订新引入的公式、条件、端点或口径矛盾；未修改数据、计划、来源、工具、题库或其他报告；只更新本报告。

## 问题清单

### 阻塞性问题

**无阻塞性问题（B1–B4 已关闭）。**

| 原编号 | 点 ID | 复核结果 |
|---|---|---|
| B1 | `gks-math-sequence-sum` | 已关闭。`S_n=An²+Bn` 与 `S_n=An²+Bn+C（C≠0）` 分情形给出，首项、n≥2 表达式、分段表示及“一般非等差型”均正确；`formulas`、`methods`、`commonMistakes` 同步；反例 `S_n=n²+1` 可被正确解释。 |
| B2 | `gks-math-sample-estimation` | 已关闭。百分位数规则限定 0<p<100，i 为整数时 1≤i≤n−1，p=0/100 取最小值/最大值；`formulas`、`commonMistakes`、`boundary` 同步，不再出现第 0 项或第 n+1 项。 |
| B3 | `gks-math-sequence-geometric` | 已关闭。限定 q>0 且 q≠1；区分 a1>0/a1<0 的增长/衰减；明确 q=1 常数列、q<0 摆动且 `q^x` 对非整数 x 无实数意义；`commonMistakes` 同步。 |
| B4 | `gks-math-function-zeros` | 已关闭。明确以区间长度小于 ε 为停止条件，零点在区间内时取区间内任一点误差不超过区间长度（小于 ε）；`commonMistakes` 改为“误以为……误差仍可能超过精度”；增长模型“直线上升”对应一次函数。 |

### 非阻塞建议（复核后残留/可选，不影响通过）

1. **口径说明（非问题）**：`A(n,m)`/`C(n,m)` 与现行人教A 的 `A_n^m`/`C_n^m` 写法不同、样本方差 `1/n` 与旧教材 `1/(n−1)` 不同，均不影响正确性；`3σ` 概率 0.6827/0.9545/0.9973 与 χ² 临界值 2.706/3.841/6.635/7.879/10.828 已核对正确。
2. **`gks-math-sequence-sum` 的 p=0 退化边界（可选补充）**：构造等比数列处现要求 `p≠1`，并已处理 `a1=q/(1−p)`；但 `p=0` 时 `a_{n+1}=q`，从第 2 项起恒为 q，变换后的 `{a_n+q/(p−1)}` 首项后为 0，严格说不是等比数列。建议后续补“p≠0”或说明 p=0 单独处理；属退化边界，不影响本轮通过。
3. **`contentRequirements` 查重优化（可选）**：修订后仍有 19/132 条与课标连续重合 ≥30 字（最长 44 字），属逐条要求概括，未构成整段照抄；如后续进一步降低查重，可再改写这些条目。
4. **`plan.json` 文档措辞（可选）**：数学 `sourceNote` 已改“数学 PDF”；“必修主题一至四”后文已列“数学建模与探究”，不影响范围，若按课标章节全称可补“主题五”（非阻塞文档建议）。

## 修复与复核

- **复核对象与依据**：作者按 task-108 修订；复核范围为 `syllabus/data/math/` 下全部 8 个模块（重点为 19 个有修订的点）及 `plan.json` 数学条目；复核只读数据，仅更新本报告；未运行 build。
- **B1–B4 复核结果**：
  - **B1**：`gks-math-sequence-sum` 已改为分情形表述并补公式、方法、易错点；复核 `S_n=An²+Bn`（a_n=2An−A+B，n≥1）、`S_n=An²+Bn+C`（a1=A+B+C，n≥2 时 a_n=2An−A+B，分段）、反例 `S_n=n²+1` 均正确，B1 关闭。
  - **B2**：`gks-math-sample-estimation` 已限定 0<p<100，明确 i 为整数时 1≤i≤n−1，p=0/100 取最小值/最大值；复核端点、公式、易错点、边界一致，B2 关闭。
  - **B3**：`gks-math-sequence-geometric` 已补 q>0 且 q≠1，区分增长/衰减及 q=1/q<0；复核反例 q=−2、q=1 与 a1<0 情形均正确，B3 关闭。
  - **B4**：`gks-math-function-zeros` 已改为区间长度停止条件、误差不超过区间长度（<ε），常见误区同步修正；复核逻辑与课标 p30–31 一致，B4 关闭。
- **N1–N12 复核结果（均已按建议修订或保留为可选口径说明）**：
  - N1（`gks-math-sequence-arithmetic`）：`S_n` 最值改为“有最大值/最小值”，补 a2≤0 / a2≥0 的边界；无新矛盾。
  - N2（`gks-math-sequence-sum`）：构造等比数列补 `a1≠q/(1−p)` 与常数列情形，`a_{n+1}=a_n²` 补 `a_n>0`；p=0 退化边界作为可选建议保留。
  - N3（`gks-math-sampling-charts`/`sample-estimation`）：分层均值改为“一般不等于”，等权时相等；直方图众数补唯一/并列最高说明。
  - N4（`gks-math-circle`）：内切补 `r1≠r2`，重合单独列出；相切相减为公切线、外离/内含/重合不能作公共弦。
  - N5（`gks-math-modeling-models`/`function-zeros`）：`y0>0`、`r>−1`、`A≠0、ω>0` 等条件补齐；“直线上升”明确对应一次函数。
  - N6（`gks-math-modeling-process`/`inquiry-activity`/`modeling-data-report`）：改为“研究成果/评价可存入个人学习档案，供招生参考”，不再直接写“纳入综合素质评价”。
  - N7（`gks-math-line-equations`）：补水平线/与 x 轴重合时倾斜角为 0°，并补 α=0° 时 k=0。
  - N8（`gks-math-counting-binomial`/`random-variables`）：二项式证明要求改为“掌握用多项式乘法与计数原理证明的思路”；超几何方差改为“课标只要求均值，方差公式不作核心”。
  - N9（`gks-math-derivative-concept` 等）：定积分、牛顿—莱布尼茨公式改为“选修/非共同核心”，不再称“大学微积分内容”。
  - N10（`gks-math-inquiry-activity` 等）：83 字课标定义已改写；`knowledge` 最长重合降为 43 字（基本事实/定理），`contentRequirements` 19 条 ≥30 字（最长 44）保留为可选的查重优化。
  - N11（`gks-math-derivative-applications`/`plan.json`）：页码已收窄为 PDF 第 47 页；plan 数学 `sourceNote` 已改“数学 PDF”；“必修主题一至四”为可选的文档措辞建议。
  - N12（`gks-math-event-independence`/`conics-comprehensive`/`basic-inequality`）：独立性措辞明确“正概率独立事件不是互斥事件”；中点弦表述改为按圆锥曲线分别检验；`一正` 改为 `a,b≥0`、求最值通常要求各项为正。
- **结构校验复核**：重跑 `node syllabus/tools/validate-syllabus.mjs --subject=math` → **PASS（0 error / 0 warning）**；46/42 点，8/8 模块，46/46 点关联，21 个 gext 题组；46 点/8 模块/ID/字段/`relatedGext` 与修订前一致。
- **附加检查**：修订未新增题目、答案、图片、外链或占位；未发现新超纲内容或选学内容误列为核心；`curriculumRef` 46/46 复核正确；`relatedGext` 未变且 46/46 有效；`knowledge`/`methods`/`commonMistakes`/`examFocus` 与课标最长重合均低于“整段照抄”阈值；未发现修订引入的新矛盾。
- **复核结论**：通过（B1–B4 已关闭，无阻塞性问题）；`task-94` 完成。
