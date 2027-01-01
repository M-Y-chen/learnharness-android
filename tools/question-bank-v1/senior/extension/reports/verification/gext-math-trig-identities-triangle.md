# 验证记录 · 三角恒等变换与解三角形（gext-math-trig-identities-triangle）

- 验证者：gext-v-ma2
- 日期：2027-01-01
- 知识点：`gext-math-trig-identities-triangle`（模块：三角函数与解三角形；分类：gext-math）
- 结论：通过（5/5 题 verified；含 1 条非阻塞性文字备注）

## 独立求解摘要

盲解方法：先只读导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键推导后再对照官方内容。

- **01（single/basic）**：$\dfrac{2\tan15^\circ}{1-\tan^215^\circ}=\tan30^\circ=\dfrac{\sqrt3}{3}$。独立答案：**A**。
- **02（single/standard）**：令 $\theta=\alpha+\frac\pi6$，则 $\sin\theta=\frac13$，且 $2\alpha+\frac\pi3=2\theta$。由二倍角余弦公式 $\cos2\theta=1-2\sin^2\theta=1-2\times\frac19=\frac79$。独立答案：**B**。
- **03（short/standard）**：（1）由正弦定理 $b\sin A=a\sin B$，代入 $b\sin A=\sqrt3a\cos B$ 得 $a\sin B=\sqrt3a\cos B$；因 $a>0$，得 $\sin B=\sqrt3\cos B$。若 $\cos B=0$ 则 $\sin B=0$，矛盾，故 $\cos B\ne0$，$\tan B=\sqrt3$；又 $0<B<\pi$，所以 $B=\frac\pi3$。（2）由余弦定理 $b^2=a^2+c^2-2ac\cos B=4+9-2\times2\times3\times\frac12=7$，故 $b=\sqrt7$；面积 $S=\frac12ac\sin B=\frac12\times2\times3\times\frac{\sqrt3}{2}=\frac{3\sqrt3}{2}$。独立答案：**（1）$B=\frac\pi3$；（2）$b=\sqrt7$，面积 $\frac{3\sqrt3}{2}$**。
- **04（multi/standard）**：A 正确：在三角形中 $\sin A=\sin B$ 得 $A=B$ 或 $A+B=\pi$，后者会使 $C=0$ 不可能，故 $A=B$；反之显然，所以是充要条件。B 正确：$a\cos B+b\cos A=2R(\sin A\cos B+\sin B\cos A)=2R\sin(A+B)=2R\sin C=c$。C 错误：由正弦定理 $\sin B=\frac{b\sin A}{a}=\frac{3\times\frac12}{2}=\frac34$；在 $(0,\pi)$ 内 $B$ 有两解 $B_1\approx48.59^\circ$、$B_2\approx131.41^\circ$，对应 $C_1\approx101.41^\circ>0$、$C_2\approx18.59^\circ>0$（相应 $c_1\approx3.921$、$c_2\approx1.275$，两组均满足三角形不等式），故有两个满足条件的三角形，“有且只有一个”错误。D 正确：对 $\cos\alpha\ne0$，$\frac{2\tan\alpha}{1+\tan^2\alpha}=\frac{2\frac{\sin\alpha}{\cos\alpha}}{\frac1{\cos^2\alpha}}=2\sin\alpha\cos\alpha=\sin2\alpha$。独立答案：**ABD**。
- **05（single/challenge）**：由正弦定理 $\frac{a}{\sin A}=\frac{2}{\frac{\sqrt3}{2}}=\frac4{\sqrt3}$，故 $b=\frac4{\sqrt3}\sin B$，$c=\frac4{\sqrt3}\sin C$，且 $B+C=\frac{2\pi}3$。于是
  $$b+c=\frac4{\sqrt3}\left[\sin B+\sin\left(\frac{2\pi}3-B\right)\right]=\frac4{\sqrt3}\cdot\sqrt3\sin\left(B+\frac\pi6\right)=4\sin\left(B+\frac\pi6\right).$$
  锐角三角形要求 $0<B<\frac\pi2$ 且 $0<\frac{2\pi}3-B<\frac\pi2$，故 $\frac\pi6<B<\frac\pi2$，从而 $B+\frac\pi6\in(\frac\pi3,\frac{2\pi}3)$，$\sin(B+\frac\pi6)\in(\frac{\sqrt3}2,1]$。因此 $b+c\in(2\sqrt3,4]$；上界 $4$ 在 $B=C=\frac\pi3$（等边三角形）时取到，下界 $2\sqrt3$ 对应 $B=\frac\pi6,C=\frac\pi2$，不是锐角三角形，取不到。独立答案：**C**。

## 对照结果

- `qb-v1-gext-math-trig-identities-triangle-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，用二倍角正切公式得 $\tan30^\circ=\frac{\sqrt3}3$；B（$\tan60^\circ$）、C（$\sin30^\circ$）、D（$\sin60^\circ$）的错因说明与选项数值相符。无第二正确项。
- `qb-v1-gext-math-trig-identities-triangle-02`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，用整体代换 $\theta=\alpha+\frac\pi6$ 与 $\cos2\theta=1-2\sin^2\theta$ 得 $\frac79$；A 符号、C 系数、D 兼有符号与系数错误的说明准确。无第二正确项。
- `qb-v1-gext-math-trig-identities-triangle-03`：verified。参考答案（1）$B=\frac\pi3$、（2）$b=\sqrt7$ 与面积 $\frac{3\sqrt3}{2}$ 均与独立答案一致；关键推导包含正弦定理化边为角、由 $a>0$ 约去 $a$、$\tan B=\sqrt3$ 与 $0<B<\pi$ 的取舍、余弦定理求 $b$、面积公式。评分要点①2＋②2＋③1＋④3＋⑤2＝10 分，并说明“只列式未求出得 2 分”“第（2）问用其他正确方法同等给分”，可操作。解析的“思路/易错点”与参考答案一致。
- `qb-v1-gext-math-trig-identities-triangle-04`：verified。官方答案 ABD，与独立答案一致；解析以“正确答案：ABD。”开头，A 讨论 $\sin A=\sin B$ 的两支并排除 $A+B=\pi$，B 用正弦定理证明投影式，C 由 $\sin B=\frac34$ 判断两解且两解对应 $C>0$，D 用 $\tan\alpha=\frac{\sin\alpha}{\cos\alpha}$ 证明。**SSA 专项复核（writer 提示）**：$a=2<b=3$，$b\sin A=\frac32<a$，属两解情形；独立算出 $B\approx48.59^\circ$ 与 $131.41^\circ$ 时 $C\approx101.41^\circ$ 与 $18.59^\circ$ 均为正，$c\approx3.921$ 与 $1.275$，两组均构成三角形，故 C 项“有且只有一个”确实错误，答案 ABD 完整。题干有“（多选）”，3 项按字母顺序，无第二正确项。
- `qb-v1-gext-math-trig-identities-triangle-05`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，用正弦定理化 $b+c$ 为 $4\sin(B+\frac\pi6)$，再由锐角条件得 $\frac\pi6<B<\frac\pi2$、$B+\frac\pi6\in(\frac\pi3,\frac{2\pi}3)$，从而范围 $(2\sqrt3,4]$；上界 $4$ 可取（等边三角形）、下界 $2\sqrt3$ 不可取（对应 $B=\frac\pi6,C=\frac\pi2$ 的直角三角形）的端点讨论准确。A（仅用两边之和大于第三边，范围过宽）、B（漏掉 $4$）、D（区间端点错误）的排除与范围推导一致。challenge 难度来自边角互化、锐角约束与端点取舍的综合，定位合适。

### 元数据、范围与格式

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“三角函数与解三角形”，分类 `gext-math`）；`level=basic`、`recommended=true` 与三角恒等变换、解三角形作为基础核心点的定位相符；`aliases` 6 个、`keyPoints` 5 条；`scope` 所列两角和差、二倍角、辅助角、正弦定理、余弦定理、面积、解的个数、边角互化、范围最值均有题目对应（01、02、03、04、05）；`examFocus`、`avoid` 准确；`v1Links=[]`；无 TODO、占位、外链、图片或禁用词。
- 范围一致性复核（非阻塞说明）：`avoid` 写“解三角形解答题的条件保证答案唯一，不设置需舍去的多解（多选可考查解的个数判断）”。本点 03 为解答题型简答，由 $b\sin A=\sqrt3a\cos B$ 唯一得 $B=\frac\pi3$；04 为多选题，C 项考查 SSA 解的个数判断，且判断结果是“两解”，两解都保留、不涉及舍弃，属于 `avoid` 明确允许的多选考法，与元数据不冲突。
- 覆盖度备注（非阻塞）：`scope/keyPoints` 中“辅助角公式独立求值/最值”“给值求角”“简单测量应用”未单独设题；05 的 $\sin B+\sin C$ 化为单一正弦使用了和角/辅助角变形，01、02 覆盖和差与二倍角，03、04、05 覆盖解三角形与范围；属 5 题容量下的正常抽样，不构成范围冲突或超纲。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-trig-identities-triangle-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 各 3–4 个；选择题 `reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；JSON 为 UTF-8、2 空格缩进，无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=A、02=B、04=ABD、05=C；实际答案 A、B、ABD、C，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-2 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。

### 非阻塞性文字备注

- `qb-v1-gext-math-trig-identities-triangle-05` 解析用“D 项把上界与下界弄反”概括 D 的错因；严格说 D 项为 $(2,2\sqrt3]$，是把三角形不等式下界 $2$ 与 C 项不取到的下界 $2\sqrt3$ 拼成区间，并非简单交换 C 的上下界。该句属概括性措辞；C 的范围推导、端点 $4$ 可取与 $2\sqrt3$ 不可取的判断、A/B/D 的排除均正确，不影响答案与通过结论，非阻塞。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、计算或推理错误、评分不可操作、超纲、解析与答案不一致或影响结论的歧义。SSA 判断（04）与锐角范围端点（05）均已独立数值复核，writer 提示的两点均通过。以上文字备注不构成修改要求。不确定项：原创性未做全网逐字查重，按题面自拟与通用数学情境判断；其余无。
