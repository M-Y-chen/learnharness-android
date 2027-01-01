# 验证记录 · 极限的概念与性质（ky-math-limits-concept-properties）

- 验证者：kw-cs（未参与 ky-math-limits 新 2 点写作）
- 日期：2027-01-01
- pointId：ky-math-limits-concept-properties
- 结论：通过（4/4 题 verified；0 issue；原评分/解析口径 issue 已修复并复核闭环）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答结果如下：

- `-01`：B。极限存在具局部有界性，存在 $x_0$ 的某去心邻域使 $f$ 有界；A 错（极限与 $x_0$ 处函数值无关）；C 错（$f>0$ 只能推出 $A\ge0$，如 $f=x^2$ 在 0 处）；D 错（保号性只保证“存在”某去心邻域，而非任意邻域）。
- `-02`：D。取 $x_n=\frac1{\pi/2+2n\pi}\to0$，$f(x_n)=1$；取 $y_n=\frac1{n\pi}\to0$，$f(y_n)=0$；两个趋于 0 的数列对应函数值极限不同，故 $\lim_{x\to0}\sin\frac1x$ 不存在。A（有界推极限 0）、B（最大值推极限 1）、C（$x\to0^-$ 时 $\frac1x\to-\infty$ 从而 $\sin\frac1x\to-1$）均错误。
- `-03`：（1）$\forall\varepsilon>0,\ \exists\delta>0$，当 $0<|x-x_0|<\delta$ 时 $|f(x)-A|<\varepsilon$。（2）取 $\varepsilon=\frac A2>0$，由定义得 $\delta>0$，当 $0<|x-x_0|<\delta$ 时 $|f(x)-A|<\frac A2$，即 $f(x)>\frac A2>0$。（3）若 $A=0$，取 $x_0=0$、$f(x)=-x^2$（$x\ne0$），则 $\lim_{x\to0}f(x)=0$，但 $x\ne0$ 时 $f(x)<0$，不存在去心邻域使 $f(x)>0$；这体现极限的局部保号性。
- `-04`：A、D。

Node 采样与反例核验（与手算一致）：

- 02：$n=1,2,5,10$ 时 $x_n\approx0.1273,0.0707,0.0303,0.0155$，$f(x_n)=1$；$y_n\approx0.3183,0.1592,0.0637,0.0318$，$f(y_n)\approx0$；沿 $x\to0^-$ 取点函数值在 $1,-1$ 间交替，说明 C 的“趋于 $-1$”错误。
- 01：反例 $f(x)=x^2$ 在 0 的去心邻域为正但极限 0（C 错）；分段函数 $f=1$（$|x|<1/2$）、$f=-1$（$1/2\le|x|<1$）在 0 处极限为 1>0，但在半径大于 $1/2$ 的去心邻域含负值（D 错）。
- 03：取 $A=2$、$f(x)=2+0.5x$，取 $\varepsilon=A/2=1$ 时可取 $\delta=2$，当 $0<|x|<2$ 时 $f(x)>1=A/2$；反例 $f(x)=-x^2$ 在 $x=\pm0.1$ 处均为 $-0.01<0$，极限为 0。若取 $\varepsilon=0.8A$，只能得 $f>A-0.8A=0.2A$，不能推出 $f>A/2$。
- 04：反例 $f(x)=0$（$x\ne0$）、$f(0)=1$ 极限存在但不连续（B 错）；$f(x)=\sin\frac1x$ 取 $x_n=\frac1{n\pi}$ 时函数值为 0 但极限不存在（C 错）。

## 逐题对照（verified / issue）

- `qb-v1-ky-math-limits-concept-properties-01`：**verified**。独立答案 B，与 answer 一致。极限存在时函数在充分靠近 $x_0$ 的去心邻域内有界（局部有界性），B 正确；A 混淆极限与函数值，C 把 $A\ge0$ 加强为 $A>0$，D 把“存在某个邻域”误为“任意邻域”，解析均给出明确反例，单选唯一。
- `qb-v1-ky-math-limits-concept-properties-02`：**verified**。独立答案 D，与 answer 一致。$x_n=\frac1{\pi/2+2n\pi}$、$y_n=\frac1{n\pi}$ 均趋于 0 且对应函数值极限分别为 1 与 0，由海涅定理（归结原则）知极限不存在；A 把有界性误当极限存在且值为 0，B 把最大值误当极限，C 把 $\sin t$ 在 $t\to-\infty$ 的振荡误判为趋于 $-1$。C 项结论“极限为 $-1$”确为错误，解析与答案一致，单选唯一。
- `qb-v1-ky-math-limits-concept-properties-03`：**verified**（原评分/解析口径 issue 已修复并复核闭环）。
  - 独立解答与参考答案一致：$\varepsilon$-$\delta$ 定义完整；取 $\varepsilon=A/2$ 得 $f(x)>A/2$ 的证明正确；$A=0$ 的反例 $f(x)=-x^2$ 有效，并正确指出局部保号性；评分总分 10 分（3+4+3）结构合理。
  - **修复与复核**：写手已将原评分要点②的“（或 $0<\varepsilon<A$）”修正为“（或 $0<\varepsilon\le\frac A2$）”；等价表述修正为“取 $\varepsilon=kA$（$0<k\le\frac12$）得到 $f(x)>(1-k)A\ge\frac A2>0$ 同样正确”，并补充说明 $\frac12<k<1$ 时只能得到 $f(x)>(1-k)A<\frac A2$、仅说明局部为正，$k=1$ 只能得 $0<f(x)<2A$，$k>1$ 连 $f(x)>0$ 也不能保证；易错点②改为“取 $\varepsilon=A$ 时只能得到 $f(x)>0$，不能推出 $f(x)>\frac A2$；应取 $0<\varepsilon\le\frac A2$（如 $\frac A2$）”。复核结果：新表述与 $|f-A|<\varepsilon$ 的逻辑一致，原“$0<\varepsilon<A$”“$0<k<1$ 同样正确”“$\varepsilon=A$ 虽也可行”等过宽表述已不存在；评分要点仍为①3+②4+③3=10 分；题干、主参考答案、反例、答案与其他各题经重新解析核对均未变，结构、`$` 成对、无控制字符与禁用内容检查通过。原 issue 已关闭。
- `qb-v1-ky-math-limits-concept-properties-04`：**verified**。独立答案 A、D，与 answer 一致。A 项局部有界性正确；D 项由 $\lim[f(x)-A]=0$ 知 $f(x)-A$ 为无穷小，正确；B 项错（极限存在不保证 $x_0$ 处有定义或 $f(x_0)=A$，如 $f(x)=0$（$x\ne0$）、$f(0)=1$）；C 项错（一个数列不足以保证所有数列，反例 $f(x)=\sin\frac1x$ 取 $x_n=\frac1{n\pi}$）。多选 A、D 完整，B、C 错因明确，题干标“（多选）”，解析一致。

## 格式与范围检查

- 结构：合法 JSON；每点 4 题，题型/难度符合 01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge；ID 与 pointId 对应；选择题 A–D 四项、文本不重复；单选答案唯一、多选 2 项；简答 options/answer 为空、reference 以“参考答案：”开头且含“评分要点：”；explanation 均以“正确答案：”开头并与 answer 一致；tags 3～5 个、source“原创”；`$` 成对；无 §、lh-question、代码围栏、TODO/待补充、外链、图片或品牌。
- 范围：极限的局部有界性与保号性、左右/双侧极限、海涅定理与子列、极限与无穷小关系、$\varepsilon$-$\delta$ 定义的简单保号性证明均在本点范围卡内；$\varepsilon$-$\delta$ 仅限概念理解与简单保号性证明，未考复杂证明或实分析深水区；无反例遗漏、无图片依赖。
- 选项与答案质量：两道单选唯一正确；多选 A、D 完整，B、C 错因明确；简答主答案、反例、评分与等价表述均已修正；当前 4/4 题 verified，无 issue。

## 修复与复核

- 修复内容：写手仅修正 `qb-v1-ky-math-limits-concept-properties-03` 的评分要点②、等价表述与易错点②，将可证明 $f(x)>A/2$ 的 $\varepsilon$ 范围由过宽的 $(0,A)$ 收紧为 $(0,A/2]$，等价表述限定 $0<k\le1/2$ 并说明 $k>1/2$ 的局限；题干、主参考答案、反例与答案未变。
- 复核过程与结论：验证者重新读取并解析 `ky-math-limits-concept-properties.json`（SHA256 前 12 位 `641b513d8148`），确认新表述存在、旧过宽表述不存在，评分要点 3+4+3=10 分不变，答案与结构检查通过。原 issue 已关闭，本知识点结论更新为**通过（4/4 题 verified，0 issue）**。
- 本次仅更新本验证记录，未改动 `bank/points`、`points`、`taxonomy` 或其他文件。
