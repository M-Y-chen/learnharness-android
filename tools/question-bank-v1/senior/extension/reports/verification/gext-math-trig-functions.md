# 验证记录 · 三角函数概念、图象与性质（gext-math-trig-functions）

- 验证者：gext-v-ma2
- 日期：2027-01-01
- 知识点：`gext-math-trig-functions`（模块：三角函数与解三角形；分类：gext-math）
- 结论：通过（5/5 题 verified；含 1 条非阻塞性文字备注）

## 独立求解摘要

盲解方法：先只读导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键推导后再对照官方内容。

- **01（single/basic）**：$P(-3,4)$ 到原点距离 $r=\sqrt{(-3)^2+4^2}=5$，由三角函数定义 $\sin\alpha=\frac45$；由诱导公式 $\sin(\pi-\alpha)=\sin\alpha=\frac45$。独立答案：**D**。
- **02（single/standard）**：向左平移 $\frac\pi6$ 即把 $x$ 换成 $x+\frac\pi6$，$g(x)=2\sin\left[2\left(x+\frac\pi6\right)-\frac\pi3\right]=2\sin2x$。对称轴满足 $2x=\frac\pi2+k\pi$，即 $x=\frac\pi4+\frac{k\pi}{2}$。逐项代入：$g(\frac\pi{12})=1$，$g(\frac\pi6)=g(\frac\pi3)=\sqrt3$，$g(\frac\pi4)=2$；仅 $x=\frac\pi4$ 处取得最值，故为对称轴。独立答案：**C**。
- **03（short/standard）**：$f(0)=2\sin\varphi=1\Rightarrow\sin\varphi=\frac12$；由 $|\varphi|<\frac\pi2$ 得 $\varphi=\frac\pi6$。相邻两条对称轴之间的距离为 $\frac T2=\frac\pi2$，故 $T=\pi$，$\omega=\frac{2\pi}{T}=2$，$f(x)=2\sin\left(2x+\frac\pi6\right)$。当 $x\in[0,\frac\pi2]$ 时 $2x+\frac\pi6\in[\frac\pi6,\frac{7\pi}6]$，递增段为 $2x+\frac\pi6\in[\frac\pi6,\frac\pi2]$，即 $x\in[0,\frac\pi6]$；最大值在 $2x+\frac\pi6=\frac\pi2$ 即 $x=\frac\pi6$ 处取得，$f_{\max}=2$。独立答案：**（1）$f(x)=2\sin(2x+\frac\pi6)$；（2）单调递增区间 $[0,\frac\pi6]$，最大值 $2$**。
- **04（multi/standard）**：A 错误：$\frac\pi4<\frac{3\pi}4$ 而 $\tan\frac\pi4=1>\tan\frac{3\pi}4=-1$，故 $y=\tan x$ 在整个定义域上不是增函数；B 正确：$x=\frac\pi3$ 时 $2x+\frac\pi3=\pi$，$f(\frac\pi3)=\cos\pi=-1$ 为最小值，直线 $x=\frac\pi3$ 是对称轴；C 错误：$x\in[0,\frac\pi2]$ 时 $2x-\frac\pi4\in[-\frac\pi4,\frac{3\pi}4]$，函数先增后减，如 $f(\frac{3\pi}8)=1>f(\frac\pi2)=\frac{\sqrt2}2$；D 正确：$\sin x+\cos x=\sqrt2\sin(x+\frac\pi4)\le\sqrt2$，在 $x=\frac\pi4+2k\pi$ 处取到最大值 $\sqrt2$。独立答案：**BD**。
- **05（single/challenge）**：$f(0)=2\sin\varphi=1$ 且 $|\varphi|<\frac\pi2$，得 $\varphi=\frac\pi6$。图象关于 $x=\frac\pi3$ 对称：$\frac{\omega\pi}{3}+\frac\pi6=\frac\pi2+k\pi$，得 $\omega=1+3k$，正值为 $1,4,7,10,\cdots$。向右平移 $\frac\pi6$ 得 $g(x)=f(x-\frac\pi6)=2\sin\left(\omega x-\frac{\omega\pi}{6}+\frac\pi6\right)$；$g$ 为偶函数需 $-\frac{\omega\pi}{6}+\frac\pi6=\frac\pi2+m\pi$，即 $\omega=-2-6m$，正值为 $4,10,16,\cdots$。两条件交集为 $4,10,16,\cdots$，故 $\omega_{\min}=4$。验证 $\omega=4$：$f(x)=2\sin(4x+\frac\pi6)$，$g(x)=2\sin(4x-\frac\pi2)=-2\cos4x$ 为偶函数，且 $f(\frac\pi3)=2\sin\frac{3\pi}2=-2$，对称轴成立。独立答案：**B**。

## 对照结果

- `qb-v1-gext-math-trig-functions-01`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，由 $r=5$、$\sin\alpha=\frac45$ 与诱导公式 $\sin(\pi-\alpha)=\sin\alpha$ 得 $\frac45$；A 项符号错误，B、C 两项分别为 $-\cos\alpha$、$\cos\alpha$ 的值，干扰项说明与选项对应。无第二正确项。
- `qb-v1-gext-math-trig-functions-02`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，正确使用 $x\mapsto x+\frac\pi6$ 得 $g(x)=2\sin2x$，求得对称轴 $x=\frac\pi4+\frac{k\pi}{2}$，并代入验证 A、B、D 均非最值点。答案唯一；B 项来源的一句措辞见文末非阻塞备注，不影响判断。
- `qb-v1-gext-math-trig-functions-03`：verified。参考答案（1）$f(x)=2\sin(2x+\frac\pi6)$、（2）单调递增区间 $[0,\frac\pi6]$、最大值 $2$，与独立答案一致。关键推导完整：$\varphi$ 的取舍、相邻对称轴距离与周期的关系、整体代换求递增区间并与给定区间取交集、最大值点验证。评分要点①3＋②2＋③1＋④2＋⑤2＝10 分，并明确“只写 $[-\frac\pi3,\frac\pi6]$ 而未与给定区间取交集扣 1 分”，可操作。解析“思路/易错点”与参考答案一致，未引入题外知识。
- `qb-v1-gext-math-trig-functions-04`：verified。官方答案 BD，与独立答案一致；解析以“正确答案：BD。”开头，A 用 $\tan\frac\pi4>\tan\frac{3\pi}4$ 反例，B 验证 $x=\frac\pi3$ 处取最小值，C 用 $f(\frac{3\pi}8)>f(\frac\pi2)$ 说明在 $[0,\frac\pi2]$ 上不单调递增，D 用辅助角公式求最大值，四项判断准确。题干末尾有“（多选）”，答案按字母顺序且恰为 2 项，无第二正确项。
- `qb-v1-gext-math-trig-functions-05`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，完整推得对称轴条件 $\omega=1+3k$ 与平移后为偶函数条件 $\omega=-2-6m$，交集为 $4,10,16,\cdots$，最小值 $4$；A（$\omega=1$ 时 $g=2\sin x$ 为奇函数）、C（$\omega=7$ 时 $g=-2\sin7x$ 为奇函数）、D（$\omega=10$ 是下一个满足值，不是最小值）的说明均准确。challenge 难度来自“对称轴＋偶函数＋最小正值”三重约束的整体处理，定位合适。

### 元数据、范围与格式

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“三角函数与解三角形”，分类 `gext-math`）；`level=basic`、`recommended=true` 与三角函数基础核心点定位相符；`aliases` 6 个、`keyPoints` 5 条；`scope` 所列定义、诱导公式、图象性质、$y=A\sin(\omega x+\varphi)$ 变换与参数、区间最值均有题目对应（01、02、03、04、05）；`examFocus`、`avoid` 准确；`v1Links=["senior-math-trig-periodic"]` 为真实 senior v1 知识点；无 TODO、占位、外链、图片或禁用词。
- 覆盖度备注（非阻塞）：`scope/keyPoints` 中“弧度制、象限角符号、同角基本关系、解简单三角不等式与比较大小”未单独设题；01 用终边坐标与诱导公式、03 求区间最值、04 判单调性体现了性质应用，属 5 题容量下的正常抽样，不构成范围冲突或超纲。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-trig-functions-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 各 3–4 个；选择题 `reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；JSON 为 UTF-8、2 空格缩进，无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=D、02=C、04=BD、05=B；实际答案 D、C、BD、B，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-2 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题；single 21/multi 7/short 7；basic 7/standard 21/challenge 7）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。

### 非阻塞性文字备注

- `qb-v1-gext-math-trig-functions-02` 解析称“B 项是把 $x=\frac\pi6$ 误当作平移后的零点”。实际上 $g(\frac\pi6)=2\sin\frac\pi3=\sqrt3\ne0$，$g$ 的零点为 $x=0,\frac\pi2$；$x=\frac\pi6$ 是原函数 $f$ 的零点。该句只是对 B 项来源的措辞不准确；解析同时代值 $1,\sqrt3,\sqrt3$ 严格排除了 A、B、D，答案 C、正确推导与主要干扰项判断均不受影响。建议后续润色为“B 项是误把原函数零点 $x=\frac\pi6$ 当作平移后的对称轴（或把非最值点当作对称轴）”，非阻塞。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、计算或推理错误、评分不可操作、超纲、解析与答案不一致或影响结论的歧义。以上文字备注不构成修改要求，不影响本次通过结论。不确定项：原创性未做全网逐字查重，按题面自拟与通用数学情境判断；其余无。
