# 验证记录 · 矩阵与线性变换（`uni-math-matrix-transformation`）

- 验证者：w-physics
- 日期：2027-01-01
- pointId：`uni-math-matrix-transformation`
- 结论：通过（3/3 题 verified；无 issue；无需修复）
- 独立性声明：验证者未参与本知识点的写作。先用脚本仅提取题干与选项（简答题仅提取题干），独立完成矩阵表示、变换复合、特征值与特征向量、逆矩阵及方程组求解后再查看 `answer`、`reference`、`explanation`；矩阵乘法、特征值验证、$AA^{-1}$ 与 $A\mathbf{x}=\mathbf{b}$ 均用 Node 脚本复算。

## 独立求解摘要

- `qb-v1-uni-math-matrix-transformation-01`：矩阵的第一列为 $T(\mathbf{e}_1)$ 的坐标，第二列为 $T(\mathbf{e}_2)$ 的坐标。$T(1,0)=(2,1)$，$T(0,1)=(-1,3)$，故矩阵为 $\begin{pmatrix} 2 & -1 \\ 1 & 3 \end{pmatrix}$。独立选 **B**。
- `qb-v1-uni-math-matrix-transformation-02`：正交投影到 $x$ 轴的矩阵 $P=\begin{pmatrix} 1 & 0 \\ 0 & 0 \end{pmatrix}$，绕原点逆时针旋转 $90^\circ$ 的矩阵 $R=\begin{pmatrix} 0 & -1 \\ 1 & 0 \end{pmatrix}$。先投影后旋转对应乘积 $RP=\begin{pmatrix} 0 & 0 \\ 1 & 0 \end{pmatrix}$，即 $T(x,y)=(0,x)$。独立选 **A**；脚本抽查 $T(3,7)=(0,3)$、$T(-2,5)=(0,-2)$，与矩阵作用一致。$PR=\begin{pmatrix} 0 & -1 \\ 0 & 0 \end{pmatrix}$（先旋转后投影，对应 B 项），$C$ 项仅为 $R$，$D$ 项仅为 $P$。
- `qb-v1-uni-math-matrix-transformation-03`：
  - （1）$\det(A-\lambda I)=\begin{vmatrix}2-\lambda & 1\\ 1 & 2-\lambda\end{vmatrix}=(2-\lambda)^2-1=\lambda^2-4\lambda+3=(\lambda-1)(\lambda-3)$，特征值 $\lambda_1=1$、$\lambda_2=3$。$\lambda=1$ 时 $(A-I)\mathbf{x}=\mathbf{0}$ 给出 $x_1+x_2=0$，取 $\mathbf{v}_1=(1,-1)^{\mathrm{T}}$；$\lambda=3$ 时 $(A-3I)\mathbf{x}=\mathbf{0}$ 给出 $x_1=x_2$，取 $\mathbf{v}_2=(1,1)^{\mathrm{T}}$。脚本验证 $A\mathbf{v}_1=\mathbf{v}_1$、$A\mathbf{v}_2=3\mathbf{v}_2$。
  - （2）$\det A=2\times2-1\times1=3\ne0$，故 $A$ 可逆，$A^{-1}=\dfrac{1}{3}\begin{pmatrix} 2 & -1 \\ -1 & 2 \end{pmatrix}$；脚本验证 $AA^{-1}=I$。
  - （3）$\mathbf{x}=A^{-1}\mathbf{b}=\dfrac{1}{3}\begin{pmatrix} 2 & -1 \\ -1 & 2 \end{pmatrix}\begin{pmatrix} 5 \\ 4 \end{pmatrix}=\dfrac{1}{3}\begin{pmatrix} 6 \\ 3 \end{pmatrix}=\begin{pmatrix} 2 \\ 1 \end{pmatrix}$，即 $x_1=2$、$x_2=1$；回代得 $A\mathbf{x}=(5,4)^{\mathrm{T}}=\mathbf{b}$。由于 $\det A=3\ne0$（$A$ 可逆，等价地两个特征值 $1,3$ 均非零），方程组解唯一。

## 对照结果

- `qb-v1-uni-math-matrix-transformation-01`：**verified**。题库答案 B 与独立答案一致；A 项为正确矩阵的转置（把两个像向量写成行），C 项漏掉 $-y$ 中的负号，D 项第二行写反、第一列与 $T(\mathbf{e}_1)=(2,1)$ 不符，三个干扰项均确实错误；解析按列构造矩阵并逐项说明干扰项错误，与答案一致；basic 难度恰当。
- `qb-v1-uni-math-matrix-transformation-02`：**verified**。题库答案 A 与独立答案一致；B 项对应 $PR$（先旋转后投影），C 项只做旋转，D 项只做投影，均确实错误；解析同时用矩阵乘法 $RP$ 和基向量作用 $T(x,y)=(0,x)$ 两种方式验证，明确指出“先投影后旋转”对应左乘 $R$ 右乘 $P$，无顺序歧义，与答案一致；standard 难度恰当。
- `qb-v1-uni-math-matrix-transformation-03`：**verified**。参考答案与独立求解一致：特征多项式与特征值 $1,3$、特征向量 $(1,-1)^{\mathrm{T}}$ 与 $(1,1)^{\mathrm{T}}$、$\det A=3$、$A^{-1}$ 及解 $(2,1)^{\mathrm{T}}$ 全部正确；唯一性说明指出 $\det A\ne0$ / $A$ 可逆，充分且准确。评分要点分 4 点，覆盖特征方程、特征向量、行列式与逆矩阵、解与唯一性，可操作；等价表述接受特征向量的任意非零倍数、行消元解法及“系数矩阵行列式不为零”等唯一性表述，合理。题目只涉及二阶矩阵的特征值/特征向量、逆矩阵与二元线性方程组，属于知识卡范围，未超纲；standard 难度恰当。
- 归属与难度：三题分别考查线性变换的矩阵表示、变换复合（投影与旋转）、特征值与特征向量/可逆性/线性方程组，均紧扣知识卡；难度符合 single/basic、single/standard、short/standard；题干自包含，无歧义。
- 格式与结构（只读脚本核对）：3 题分别为 `single/basic`、`single/standard`、`short/standard`；ID 为 `qb-v1-uni-math-matrix-transformation-01/02/03`；单选选项均为 A–D 四项且文本不重复，答案均为单个合法字母；简答 `options=[]`、`answer=[]`，`reference` 含“参考答案”“评分要点”“等价表述”；解析均以“正确答案：X。”开头，简答解析含“主要思路/易错点”；`$` 与 `$$` 定界符成对，LaTeX 命令（如 `\begin{pmatrix}`、`\begin{vmatrix}`、`\mathbb`、`\mathbf`、`\circ`、`\det`）均为常用命令；无 `§`、占位内容、外部链接、图片或代码围栏；tags 3/4/4 个、source 为“原创”，topic 与知识卡标题一致。只读检查 0 error（未运行共享校验器，未修改 `bank/points/`）。

## 修复与复核

无需修复。本点 3 题全部 verified，未发现答案错误、多解、歧义、超纲、解析矛盾或格式问题。
