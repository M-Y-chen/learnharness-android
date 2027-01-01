# 验证记录 · 概率论与数理统计（ky-math-probability-statistics）

- 验证者：kw-psychology
- 日期：2027-01-01
- pointId：ky-math-probability-statistics
- 结论：通过（4/4 题 verified；无 issue）

## 独立求解摘要

先仅阅读题干与选项完成盲解，再对照答案、参考答案与解析。

- `qb-v1-ky-math-probability-statistics-01`：独立答案 **C**。设 $A$ 为来自甲线、$D$ 为次品：$P(D)=0.6\times0.02+0.4\times0.05=0.032$，$P(A\mid D)=\frac{0.012}{0.032}=\frac38$。Node 核验 $P(D)=0.032$、$P(A\mid D)=0.375=3/8$。
- `qb-v1-ky-math-probability-statistics-02`：独立答案 **B**。$X+Y$ 的密度为 $z e^{-z}$（$z>0$），$P(X+Y>2)=\int_2^{+\infty}z e^{-z}\,dz=3e^{-2}$。Node 数值积分与直接分解均得 $0.4060058497=3e^{-2}$。
- `qb-v1-ky-math-probability-statistics-03`：独立结论：（1）$E(X)=\frac{\theta}{\theta+1}$，令其等于 $\bar X$ 得 $\hat\theta_M=\frac{\bar X}{1-\bar X}$；（2）$L(\theta)=\theta^n(\prod X_i)^{\theta-1}$，$\ln L=n\ln\theta+(\theta-1)\sum\ln X_i$，令导数为零得 $\hat\theta_L=-\frac{n}{\sum_{i=1}^n\ln X_i}$，且二阶导数为负、估计为正，确为最大值点；（3）$U_i=-\ln X_i\sim\mathrm{Exp}(\theta)$，$S=\sum U_i\sim\Gamma(n,\theta)$，$E(1/S)=\frac{\theta}{n-1}$（$n\ge2$），故 $E(\hat\theta_L)=\frac{n\theta}{n-1}\ne\theta$，$\hat\theta_L$ 有偏（偏高）；无偏估计可取 $\tilde\theta=\frac{n-1}{n}\hat\theta_L=-\frac{n-1}{\sum\ln X_i}$。Node 对 $n=3,\theta=2$ 数值积分得 $E(1/S)\approx1.00000017=\theta/(n-1)$、$E(\hat\theta_L)=3\ne2$，与推导一致。
- `qb-v1-ky-math-probability-statistics-04`：独立答案 **B、C**。独立必推出协方差为零，故不相关，B 对；$D(X+Y)=D(X)+D(Y)\iff\mathrm{Cov}(X,Y)=0$，在方差非零时等价于不相关，C 对。A、D 错：不相关不能推出独立。反例 $X\sim U(-1,1)$、$Y=X^2$：$\mathrm{Cov}(X,Y)=E(X^3)=0$，但 $P(X>\frac12,Y>\frac12)=\frac12(1-\frac{1}{\sqrt2})\approx0.1464466$，而 $P(X>\frac12)P(Y>\frac12)=\frac14(1-\frac{1}{\sqrt2})\approx0.0732233$，两者不等，故不独立；Node 复核一致。

## 对照结果

- `qb-v1-ky-math-probability-statistics-01`：**verified**。官方 `answer` 为 C，与独立答案一致。全概率与贝叶斯计算正确；A（联合概率 $P(A\cap D)$）、B（$P(D)$）、D（$P(B\mid D)$）的错因与数值均正确。题干标注“（数学一、数学三）”准确。
- `qb-v1-ky-math-probability-statistics-02`：**verified**。官方 `answer` 为 B，与独立答案一致。卷积密度 $ze^{-z}$、两种积分路径及 $3e^{-2}$ 均正确；A、C、D 的错因说明合理；题干标注“（数学一、数学三）”准确。
- `qb-v1-ky-math-probability-statistics-03`：**verified**。官方参考答案与独立解一致；矩估计、最大似然估计、$-\ln X_i$ 的指数分布、$S$ 的密度、$E(1/S)$、有偏性判断及无偏估计均完整正确；评分要点按 3+4+5 分设置，含“直接断言有偏而无期望计算最多得部分分”、$n\ge2$ 条件及等价表述，可操作。题干标注“（数学一、数学三）”准确。
- `qb-v1-ky-math-probability-statistics-04`：**verified**。官方 `answer` 为 B、C，与独立答案一致。解析对 B、C 的推导与 A、D 的反例（均匀分布与平方）均正确，反例中两个概率数值经复核无误；题干标注“（数学一、数学三）”准确。

## 格式与范围检查

- 格式：顶层字段与 `pointId/topic` 正确；4 题依次为 single/standard、single/challenge、short/challenge、multi/challenge；ID、选项 A–D、单选答案 1 项、多选答案 2 项、选择题 `reference` 为空、解析以“正确答案：X。”开头且字母与 `answer` 一致、简答 `options/answer` 为 `[]`、`reference` 以“参考答案：”开头并含“评分要点：”、`tags` 3–5 个、`source` 为“原创”、`$` 成对、无禁用内容/外链/图片，均通过（Node 检查 0 error）。
- 范围：4 题均标注“（数学一、数学三）”，符合范围卡“数二不考概率统计、涉及概率统计的题目须面向数学一/三或注明范围”的要求；内容为贝叶斯公式、指数分布卷积、矩估计/最大似然/无偏性、协方差与独立性，均在数一/数三考试范围；未考假设检验查表或高级统计，无超纲内容。写手提示“P2-04 与概率统计 4 题标注数一/数三”经检查属实。
- 答案分布：本点单选 C、B；多选 B、C；纳入全工作区后单选 A2/B3/C3/D2，符合均衡要求。

## 修复与复核

无 issue，无需修复。验证者未修改 `bank/points/`、`points/`、`taxonomy`、其他工作区或 `_shared/`；本文件为本点唯一写入的验证记录。
