# 验证记录 · 极限存在性证明与综合应用（ky-math-limits-existence）

- 验证者：kw-cs（未参与 ky-math-limits 后 3 点写作）
- 日期：2027-01-01
- pointId：ky-math-limits-existence
- 结论：通过（4/4 题 verified；0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答结果如下：

- `-01`：A。$1-\cos x=2\sin^2\frac x2$，$\sqrt{1-\cos x}=\sqrt2|\sin\frac x2|\sim\frac{|x|}{\sqrt2}$，$\sin x\sim x$，故原式 $\sim\sqrt2\frac{x}{|x|}$；右极限 $\sqrt2$、左极限 $-\sqrt2$，左右极限存在但不相等，双侧极限不存在。
- `-02`：B。由 $f$ 在 0 可导且 $f(0)=0$、$f'(0)=2$，有 $f(u)=2u+o(u)$（$u\to0$）；$f(x^2)=2x^2+o(x^2)$，$f(2x)=4x+o(x)$，故 $\frac{f(x^2)+f(2x)}{x}\to4$。
- `-03`：（1）令 $x=y=0$ 得 $f(0)=0$；令 $y=-x$ 得 $f(-x)=-f(x)$。（2）先由归纳法得 $f(nx)=nf(x)$（正整数），再由 $f(-nx)=-nf(x)$ 得负整数情形；对 $r=m/n\in\mathbb{Q}$，$n f(m/n)=f(m)=m f(1)$，故 $f(r)=r f(1)$。（3）对任意 $x_0$，$f(x_0+h)-f(x_0)=f(h)\to f(0)=0$（$h\to0$），故 $f$ 在 $\mathbb{R}$ 上连续；取有理数列 $r_n\to x$，则 $f(x)=\lim f(r_n)=\lim r_n f(1)=x f(1)$，令 $k=f(1)$ 即得 $f(x)=kx$。（4）$f(2)=2k=6$，故 $k=3$；$\lim_{x\to0}\frac{f(x)}x=\lim_{x\to0}\frac{3x}{x}=3$，$f(\sqrt2)=3\sqrt2$。
- `-04`：A、B、D。

Node 复算与反例核验（与手算一致）：

- 01：$f(-10^{-3})\approx-1.4142134$、$f(10^{-3})\approx1.4142134$，$f(-10^{-5})\approx-1.4142135$、$f(10^{-5})\approx1.4142135$，左右极限分别趋于 $-\sqrt2$ 与 $\sqrt2$。
- 02：分别取满足条件的 $f(x)=2x$、$f(x)=2x+x^2$、$f(x)=2x+\sin x^2$ 抽样，$x=\pm10^{-3}$ 时 $\frac{f(x^2)+f(2x)}x$ 分别为 $4.002/3.998$、$4.006/3.994$、$4.006/3.994$，均趋于 4。
- 03：取 $k=3$ 的线性函数核验：$f(2)=6$，$f(x)/x=3$（$x\ne0$），$f(\sqrt2)=3\sqrt2\approx4.2426407$；函数方程 $f(x+y)=f(x)+f(y)$ 成立。
- 04：A 项若 $f+g$ 连续则 $g=(f+g)-f$ 连续，与 $g$ 不连续矛盾；C 项反例 $f(x)=|x-\frac12|$ 在 $[0,1]$ 连续且 $f(0)=f(1)=\frac12$，但 $f'$ 在 $(0,\frac12)$ 与 $(\frac12,1)$ 分别为 $-1$ 与 $+1$，在 $\frac12$ 处不可导，不存在 $\xi$ 使 $f'(\xi)=0$。

## 逐题对照（verified / issue）

- `qb-v1-ky-math-limits-existence-01`：**verified**。独立答案 A，与 answer 一致。利用 $1-\cos x=2\sin^2\frac x2$ 化得 $\sqrt{1-\cos x}=\sqrt2|\sin\frac x2|$，分别考察 $x\to0^\pm$ 得右极限 $\sqrt2$、左极限 $-\sqrt2$；左右极限都存在但不相等，故双侧极限不存在。B、C 只取单侧极限，D 错误地把分母视为一阶无穷小但忽略其绝对值符号；解析与答案一致，单选唯一。
- `qb-v1-ky-math-limits-existence-02`：**verified**。独立答案 B，与 answer 一致。由导数定义得 $f(u)=2u+o(u)$，分别得 $f(x^2)=2x^2+o(x^2)$、$f(2x)=4x+o(x)$，合并除以 $x$ 得极限 4；也可分为 $\frac{f(2x)}x\to2f'(0)=4$ 与 $\frac{f(x^2)}x=x\cdot\frac{f(x^2)}{x^2}\to0$。A、C、D 的 2、6、8 分别对应漏链式系数、错加 $f(x^2)$ 贡献或错算阶数；解析充分，答案唯一。注意此题只给 $f$ 在 0 可导，不能对分子整体使用洛必达法则，参考答案用导数定义/Peano 展开是恰当的。
- `qb-v1-ky-math-limits-existence-03`：**verified**。独立解答与参考答案一致。证明仅使用可加性 $f(x+y)=f(x)+f(y)$ 与 $f$ 在 0 处连续（未假设可导），与题目所给条件及范围卡一致：先得 $f(0)=0$ 与 $f(-x)=-f(x)$；再证整数及有理数齐次性 $f(r)=rf(1)$；进一步由 $f(x_0+h)-f(x_0)=f(h)$ 推得处处连续，借助有理数稠密性取 $r_n\to x$ 得 $f(x)=x f(1)$，令 $k=f(1)$ 即得线性结论；最后 $f(2)=6$ 得 $k=3$，极限 3、$f(\sqrt2)=3\sqrt2$。评分要点共 12 分（2+3+4+3），含部分分与等价表述（包括 $\varepsilon-\delta$ 或有理数稠密性表述），无超纲、无循环论证（未用待证的 $f(x)=kx$ 或可导性）。
- `qb-v1-ky-math-limits-existence-04`：**verified**。独立答案 A、B、D，与 answer 一致。A 项正确：若 $f+g$ 在 $x_0$ 连续，又 $f$ 连续，则 $g=(f+g)-f$ 连续，矛盾，故 $f+g$ 必不连续；B 项左右极限存在且相等是双侧极限存在的充分必要条件，正确；D 项为导数定义，且可导必连续，正确；C 项错误：罗尔定理还需 $f$ 在 $(a,b)$ 内可导，仅有连续性不能推出存在 $f'(\xi)=0$，反例 $f(x)=|x-\frac12|$ 在 $[0,1]$ 连续、端点值相等但无导数为零的点，解析给出的反例准确。多选正确项完整，C 错因明确，题干标“（多选）”，解析一致。

## 格式与范围检查

- 结构：合法 JSON；每点 4 题，题型/难度符合 01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge；ID 与 pointId 对应；选择题 A–D 四项、文本不重复；单选答案唯一、多选 3 项；简答 options/answer 为空、reference 以“参考答案：”开头且含“评分要点：”；explanation 均以“正确答案：”开头并与 answer 一致；tags 3～5 个、source“原创”；`$` 成对；无 §、lh-question、代码围栏、TODO/待补充、外链、图片或品牌。
- 范围：左右极限与存在性、导数定义、连续条件下的函数方程与可加性、有理数逼近、无穷小乘有界量、连续与可导/罗尔定理条件的辨析均在本点范围卡内；未考柯西收敛准则、一致连续或实分析深水区；函数方程题给足连续条件且未假设可导；无反例遗漏、无多解、无图片依赖。
- 选项与答案质量：两道单选唯一正确；多选 A、B、D 完整，C 错因明确并有严谨反例；简答证明链完整、评分可操作、含部分分与等价表述；未发现题干泄漏答案、歧义、超纲或循环论证。

## 修复与复核

- 未发现 issue，无需修复；本次验证未改动 `bank/points`、`points`、`taxonomy` 或其他文件。
- 复核结论：4/4 题 verified，本知识点通过。
