# 验证记录 · 线性代数（ky-math-linear-algebra）

- 验证者：kw-psychology
- 日期：2027-01-01
- pointId：ky-math-linear-algebra
- 结论：通过（4/4 题 verified；无 issue）

## 独立求解摘要

先仅阅读题干与选项完成盲解，再对照答案、参考答案与解析。

- `qb-v1-ky-math-linear-algebra-01`：独立答案 **B**。以 $\alpha_1,\alpha_2,\alpha_3$ 为列的行列式为 $a-2$，线性相关当且仅当 $a=2$；此时 $\alpha_3=\alpha_1+\alpha_2$。Node 核验 $a=0,2,1,-1$ 时行列式分别为 $-2,0,-1,-3$。
- `qb-v1-ky-math-linear-algebra-02`：独立答案 **D**。由 $A^2=A$ 得特征值只能为 $0$ 或 $1$；极小多项式整除 $x(x-1)$，无重根，故 $A$ 可相似对角化；$r(A)=2$ 说明对角线上有两个 $1$、一个 $0$，即特征值为 $1,1,0$。于是 $A+2E$ 的特征值为 $3,3,2$，$|A+2E|=18$。
- `qb-v1-ky-math-linear-algebra-03`：独立结论：二次型矩阵
  $$A=\begin{pmatrix}2&-1&-1\\-1&2&-1\\-1&-1&2\end{pmatrix}=3E-J.$$
  $J$ 的特征值为 $3,0,0$，故 $A$ 的特征值为 $0,3,3$；对应标准正交特征向量可取
  $u_1=\frac{1}{\sqrt3}(1,1,1)^{\mathrm T}$，
  $u_2=\frac{1}{\sqrt2}(1,-1,0)^{\mathrm T}$，
  $u_3=\frac{1}{\sqrt6}(1,1,-2)^{\mathrm T}$。
  以它们为列构成正交矩阵 $Q$，则 $Q^{\mathrm T}AQ=\mathrm{diag}(0,3,3)$，令 $x=Qy$ 得 $f=3y_2^2+3y_3^2$。$A$ 有零特征值（且 $f(1,1,1)=0$），故 $f$ 不正定，特征值均非负，为半正定。Node 核验 $Au_1=0$、$Au_2=3u_2$、$Au_3=3u_3$、$u_i$ 两两正交且均为单位向量、$Q^{\mathrm T}AQ=\mathrm{diag}(0,3,3)$。
- `qb-v1-ky-math-linear-algebra-04`：独立答案 **B、D**。A 错：$A^2=A$ 的特征值只能为 $0$ 或 $1$，例如 $\mathrm{diag}(1,0)$ 不是正定矩阵；B 对：相似矩阵秩相等；C 错：$A=\begin{pmatrix}1&1\\0&1\end{pmatrix}$ 的特征值为 $1,1$，但 $r(A-E)=1<2$，不可相似对角化；D 对：实对称矩阵正交对角化后，若特征值全大于 $0$，则对任意 $x\ne0$ 有 $x^{\mathrm T}Ax>0$。

## 对照结果

- `qb-v1-ky-math-linear-algebra-01`：**verified**。官方 `answer` 为 B，与独立答案一致。解析行列式展开 $a-2$ 正确，对 A、C、D 所对应行列式 $-2,-1,-3$ 的说明与计算吻合。
- `qb-v1-ky-math-linear-algebra-02`：**verified**。官方 `answer` 为 D，与独立答案一致。幂等矩阵可对角化、特征值 $1,1,0$、$|A+2E|=18$ 的推理完整；A、B、C 干扰项对应的 $8,27,12$ 均来自对特征值的不同误判。
- `qb-v1-ky-math-linear-algebra-03`：**verified**。官方参考答案与独立解一致：矩阵、特征值 $0,3,3$、标准正交特征向量组、$Q$、$Q^{\mathrm T}AQ=\mathrm{diag}(0,3,3)$、标准形 $f=3y_2^2+3y_3^2$ 及非正定（半正定）结论均正确；评分要点按 2+3+4+3 分设置，可操作，并明确说明特征向量选取、$Q$ 的列顺序及标准形变量排序的等价性。与写手提示“P4-03 特征向量/标准形变量排序可等价”一致：若把 $Q$ 的列按特征值 $3,3,0$ 排列，标准形相应写作 $3y_1^2+3y_2^2$（或等价坐标形式），同样正确；属于特征值 $3$ 的特征空间 $x_1+x_2+x_3=0$ 的任意标准正交基也均可。故不存在多解或答案不唯一问题。
- `qb-v1-ky-math-linear-algebra-04`：**verified**。官方 `answer` 为 B、D，与独立答案一致。A 的反例 $\mathrm{diag}(1,0)$（$n\ge2$）、C 的二阶 Jordan 块、D 的实对称矩阵谱定理应用均正确；B 的相似矩阵秩不变说明正确。

## 格式与范围检查

- 格式：顶层字段与 `pointId/topic` 正确；4 题依次为 single/standard、single/challenge、short/challenge、multi/challenge；ID、选项 A–D、单选答案 1 项、多选答案 2 项、选择题 `reference` 为空、解析以“正确答案：X。”开头且字母与 `answer` 一致、简答 `options/answer` 为 `[]`、`reference` 以“参考答案：”开头并含“评分要点：”、`tags` 3–5 个、`source` 为“原创”、`$` 成对、无禁用内容/外链/图片，均通过（Node 检查 0 error）。
- 范围：行列式、幂等矩阵与特征值、二次型正交变换与正定性、相似与相似对角化均为数一/二/三线性代数共同核心；未涉及抽象代数、矩阵论深入研究或数值线性代数，计算量适中可手算。
- 答案分布：本点单选 B、D；多选 B、D；纳入全工作区后单选 A2/B3/C3/D2，符合均衡要求。

## 修复与复核

无 issue，无需修复。验证者未修改 `bank/points/`、`points/`、`taxonomy`、其他工作区或 `_shared/`；本文件为本点唯一写入的验证记录。
