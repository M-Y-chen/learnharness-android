# 验证记录 · 一元积分学、微分方程与无穷级数（ky-math-integral-ode-series）

- 验证者：kw-psychology
- 日期：2027-01-01
- pointId：ky-math-integral-ode-series
- 结论：通过（4/4 题 verified；无 issue）

## 独立求解摘要

先仅阅读题干与选项完成盲解，再对照答案、参考答案与解析。

- `qb-v1-ky-math-integral-ode-series-01`：独立答案 **D**。分部积分得原函数 $\frac{x}{2}e^{2x}-\frac14e^{2x}$，代入 $0$ 与 $1$ 得 $\frac{e^2+1}{4}$。Node 数值积分得 $2.097264024733$，与 $\frac{e^2+1}{4}$ 一致。
- `qb-v1-ky-math-integral-ode-series-02`：独立答案 **A**。特征方程 $(r+1)^2=0$，通解 $y=e^{-x}(C_1+C_2x+\frac{x^2}{2})$；由 $y(0)=1$ 得 $C_1=1$，由 $y'(0)=0$ 得 $C_2=1$，故 $y=e^{-x}(1+x+\frac{x^2}{2})$。Node 用 RK4 解初值问题得 $y(1)=0.9196986029$，与 A 式一致；另核验 B 满足方程与 $y(0)=1$ 但 $y'(0)=-2$，C、D 满足初值但方程左端分别为 $-e^{-x}$、$2e^{-x}$。
- `qb-v1-ky-math-integral-ode-series-03`：独立结论：由原式取 $x=0$ 得 $f(0)=1$；求导得 $f'(x)-f(x)=e^x$，积分因子 $e^{-x}$，得 $f(x)=e^x(x+1)$；在 $[0,1]$ 上 $f>0$，面积 $S=\int_0^1(x+1)e^x\,dx=e$。Node 核验原积分方程残差为 $0$、面积数值为 $2.718281828459=e$。
- `qb-v1-ky-math-integral-ode-series-04`：独立答案 **A、D**。A 为 $p=\frac54>1$ 的 $p$ 级数，收敛；B 与 $\frac{1}{2n}$ 同阶（且 $u_n\ge\frac{1}{3n}$），发散；C 通项绝对值 $\frac{n}{n+1}\to1\ne0$，通项不趋于零，发散；D 比值 $\frac{a_{n+1}}{a_n}=2\left(\frac{n}{n+1}\right)^n\to\frac2e<1$，收敛。Node 核验 D 在 $n=10^5$ 时比值约 $0.73576<1$，B 的部分和随 $n$ 增长。

## 对照结果

- `qb-v1-ky-math-integral-ode-series-01`：**verified**。官方 `answer` 为 D，与独立答案一致。解析的原函数、上下限代入与四个选项的错因说明均正确；数值复核吻合。
- `qb-v1-ky-math-integral-ode-series-02`：**verified**。官方 `answer` 为 A，与独立答案一致。待定系数 $A=\frac12$、初值 $C_1=C_2=1$ 正确；解析对 B、C、D 的初值与残差判断经复核均成立。
- `qb-v1-ky-math-integral-ode-series-03`：**verified**。官方参考答案与独立解一致；$f(0)=1$、一阶线性方程求解、回代检验与面积 $S=e$ 完整；评分要点按 2+4+4 分设置，含“漏写常数 C”“未说明 $f>0$”等扣分说明及等价表述（分部积分、直接回代检验、$e^1$ 写法）。
- `qb-v1-ky-math-integral-ode-series-04`：**verified**。官方 `answer` 为 A、D，与独立答案一致。解析中 A 的 $p$ 级数、B 的比较判别与放大不等式、C 的收敛必要条件、D 的比值判别法极限 $2/e<1$ 均正确。题干标注“（数学一、数学三）”准确：无穷级数不属于数学二范围。

## 格式与范围检查

- 格式：顶层字段与 `pointId/topic` 正确；4 题依次为 single/standard、single/challenge、short/challenge、multi/challenge；ID、选项 A–D、单选答案 1 项、多选答案 2 项、选择题 `reference` 为空、解析以“正确答案：X。”开头且字母与 `answer` 一致、简答 `options/answer` 为 `[]`、`reference` 以“参考答案：”开头并含“评分要点：”、`tags` 3–5 个、`source` 为“原创”、`$` 成对、无禁用内容/外链/图片，均通过（Node 检查 0 error）。
- 范围：01（定积分）、02（二阶常系数线性微分方程）、03（变限积分与一阶线性方程）均为数一/二/三共同核心；04 已标注“（数学一、数学三）”，未把级数题混入数二范围；范围卡“数二不考无穷级数、涉及级数须注明数一/三”的要求得到满足。全点无不可手算积分或超纲特殊函数。
- 答案分布：本点单选 D、A；多选 A、D；纳入全工作区后单选 A2/B3/C3/D2，符合均衡要求。

## 修复与复核

无 issue，无需修复。验证者未修改 `bank/points/`、`points/`、`taxonomy`、其他工作区或 `_shared/`；本文件为本点唯一写入的验证记录。
