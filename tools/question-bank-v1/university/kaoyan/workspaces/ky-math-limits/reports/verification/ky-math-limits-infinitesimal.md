# 验证记录 · 无穷小与无穷大及其比较（ky-math-limits-infinitesimal）

- 验证者：kw-cs（未参与 ky-math-limits 新 2 点写作）
- 日期：2027-01-01
- pointId：ky-math-limits-infinitesimal
- 结论：通过（4/4 题 verified；0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答结果如下：

- `-01`：A。$\ln(1+2x)\sim2x$，与 $x$ 之比趋于 2（非零且不等于 1），同阶但不等价；$\sin x\sim x$ 为等价；$1-\cos x\sim x^2/2$、$x^2+x^3\sim x^2$ 均比 $x$ 高阶。
- `-02`：C。$x\to+\infty$ 时，$x^3/(x^2\ln x)=x/\ln x\to+\infty$；$e^{\sqrt x}/x^3\to+\infty$；$2^x/e^{\sqrt x}=e^{x\ln2-\sqrt x}\to+\infty$，故 $2^x$ 增长最快。
- `-03`：（1）$\alpha=e^x-1-x=\frac{x^2}{2}+o(x^2)$，二阶，主部 $\frac{x^2}{2}$；$\beta=\ln(1+x^2)=x^2+o(x^2)$，二阶，主部 $x^2$；$\gamma=\tan x-x=\frac{x^3}{3}+o(x^3)$，三阶，主部 $\frac{x^3}{3}$。（2）$\alpha$ 与 $\beta$ 同阶（比值趋于 $\frac12$，不等价）；$\gamma$ 阶数最高。（3）$\gamma=o(\alpha)$，故 $\alpha+\gamma\sim\alpha\sim\frac{x^2}{2}$，$\beta\sim x^2$，原极限为 $\frac12$；分子为加减项时必须比较各无穷小的阶，因为低阶项主导，若低阶项相消则需由更高阶项决定极限，不能不做阶的比较就逐项等价代换。
- `-04`：B、C。

Node 采样与展开复核（与手算一致）：

- 01：$x=10^{-5}$ 时 $\frac{\ln(1+2x)}x\approx1.99998$、$\frac{\sin x}x\approx0.99999999998$、$\frac{1-\cos x}x\approx5.0\times10^{-6}$、$\frac{x^2+x^3}x\approx1.0\times10^{-5}$，分别对应同阶不等价、等价、高阶、高阶。
- 02：对数尺度比较 $x=10^6$ 时 $\ln(x^2\ln x)\approx30.26$、$\ln(x^3)\approx41.45$、$\ln(e^{\sqrt x})=1000$、$\ln(2^x)\approx6.93\times10^5$，增长阶依次升高，$2^x$ 最高；$2^x/e^{\sqrt x}$ 的对数在 $x=10^6$ 时约 $6.92\times10^5$，趋于无穷。
- 03：$x=10^{-4}$ 时 $\alpha/x^2\approx0.5000167$、$\beta/x^2\approx0.99999999$、$\gamma/x^3\approx0.33333334$、$(\alpha+\gamma)/\beta\approx0.5000500$；$x=10^{-5}$ 时分别约 $0.5000007$、$1.0000001$、$0.3333329$、$0.5000040$，均趋于 $\frac12$、1、$\frac13$、$\frac12$。
- 04：C 项 $x=10^{-4}$ 时 $(\ln(1+x)-x)/x^2\approx-0.4999667$，趋于 $-\frac12$；D 项 $\ln(2^x/x^{100})=x\ln2-100\ln x$ 在 $x=10^4$ 时约 6010、$x=10^5$ 时约 68163，$2^x/x^{100}\to+\infty$，故 $2^x$ 是更高阶无穷大。

## 逐题对照（verified / issue）

- `qb-v1-ky-math-limits-infinitesimal-01`：**verified**。独立答案 A，与 answer 一致。$\ln(1+2x)$ 与 $x$ 的比值趋于 2，同阶但非等价；$\sin x$ 与 $x$ 等价，$1-\cos x\sim x^2/2$、$x^2+x^3\sim x^2$ 均比 $x$ 高阶；解析对四个选项的阶判断准确，单选唯一。
- `qb-v1-ky-math-limits-infinitesimal-02`：**verified**。独立答案 C，与 answer 一致。按 $x\to+\infty$ 的渐近阶比较，$x^2\ln x$ 低于 $x^3$，$x^3$ 低于 $e^{\sqrt x}$，$e^{\sqrt x}$ 低于 $2^x=e^{x\ln2}$（因 $x\ln2-\sqrt x\to+\infty$）；解析用比值极限/对数说明四者增长速度，正确且与题干“阶数最高（增长最快）”一致，单选唯一。选项 D 的 $e^{\sqrt x}$ 虽快于多项式，但最终仍慢于 $2^x$，干扰项设置有明确依据。
- `qb-v1-ky-math-limits-infinitesimal-03`：**verified**。独立结果与参考答案一致：三个泰勒展开及阶数、主部均正确；$\alpha,\beta$ 同为二阶但比值趋于 $\frac12$ 故同阶不等价，$\gamma$ 为三阶、阶数最高；$\alpha+\gamma\sim\frac{x^2}{2}$ 且 $\beta\sim x^2$，极限 $\frac12$。第（3）问说明加减项中低阶项主导、低阶相消时需看更高阶，正确解释了不能盲目逐项等价代换的条件。评分要点共 10 分（6+2+2），含部分分与等价表述；参考答案与解析一致，无多解、无超纲。
- `qb-v1-ky-math-limits-infinitesimal-04`：**verified**。独立答案 B、C，与 answer 一致。A 项“两个无穷小的商必为无穷小”错误：如 $x\to0$ 时 $x$ 与 $x^2$ 均为无穷小，但 $x/x^2=1/x\to\infty$，商不一定为无穷小；B 项有界函数乘无穷小仍为无穷小，由绝对值放缩可得，正确；C 项 $\ln(1+x)-x=-\frac{x^2}{2}+o(x^2)$，与 $x^2$ 之比趋于 $-\frac12$，同阶但不等价，正确；D 项 $2^x$ 比任何多项式 $x^{100}$ 增长更快，$\frac{2^x}{x^{100}}\to+\infty$，应为更高阶无穷大而非低阶，错误。多选正确项 B、C 完整，干扰项 A、D 错因明确，题干标“（多选）”，解析一致。

## 格式与范围检查

- 结构：合法 JSON；每点 4 题，题型/难度符合 01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge；ID 与 pointId 对应；选择题 A–D 四项、文本不重复；单选答案唯一、多选 2 项；简答 options/answer 为空、reference 以“参考答案：”开头且含“评分要点：”；explanation 均以“正确答案：”开头并与 answer 一致；tags 3～5 个、source“原创”；`$` 成对；无 §、lh-question、代码围栏、TODO/待补充、外链、图片或品牌。
- 范围：无穷小阶比较、常见等价无穷小、加减项代换陷阱、无穷大阶与增长速度、主部与泰勒展开首项均在本点范围卡内；趋近过程明确（$x\to0$ 或 $x\to+\infty$）；未考冷门阶比较、非标准分析或复杂无穷小展开；无图片依赖。
- 选项与答案质量：两道单选唯一正确；多选 B、C 完整，A、D 错因明确；简答参考答案完整、评分可操作、含部分分与等价表述；未发现题干泄漏答案、歧义、多解、超纲或不当内容。

## 修复与复核

- 未发现 issue，无需修复；本次验证未改动 `bank/points`、`points`、`taxonomy` 或其他文件。
- 复核结论：4/4 题 verified，本知识点通过。
