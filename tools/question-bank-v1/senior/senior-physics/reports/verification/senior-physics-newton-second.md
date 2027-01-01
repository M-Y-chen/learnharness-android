# 验证记录 · 牛顿第二定律（senior-physics-newton-second）

- 验证者：verify-physics
- 日期：2027-01-01
- 结论：通过（3/3 题 verified；无答案错误、多解或另一选项成立、条件不足、超纲、解析不一致、方向/符号或计算错误）

验证方式：先从 `bank/points/senior-physics-newton-second.json` 仅提取 `prompt` 与 `options`（简答仅提取 `prompt`），遮住 `answer`/`reference`/`explanation` 独立求解并记录如下；之后才读取完整题目文件逐项对照。

## 独立求解摘要

- `qb-v1-senior-physics-newton-second-01`：光滑水平面上物块竖直方向受重力与支持力平衡，水平方向合力即 $F=6.0\ \mathrm{N}$、方向向右。取向右为正，由 $F=ma$ 得 $a=\dfrac{F}{m}=\dfrac{6.0}{2.0}\ \mathrm{m/s^2}=3.0\ \mathrm{m/s^2}$，方向水平向右。我独立得到的答案为 **B**（$3.0\ \mathrm{m/s^2}$，水平向右）。
- `qb-v1-senior-physics-newton-second-02`：拉力可分解为 $F_x=F\cos37^\circ=10\times0.8\ \mathrm{N}=8.0\ \mathrm{N}$、$F_y=F\sin37^\circ=10\times0.6\ \mathrm{N}=6.0\ \mathrm{N}$。竖直方向 $N+F_y-mg=0$，得 $N=20\ \mathrm{N}-6.0\ \mathrm{N}=14\ \mathrm{N}>0$，物块不会离开水平面，竖直加速度为零；题干“始终沿水平面运动”与此自洽。接触面光滑，无摩擦力，水平合力 $F_{\text{合}}=F_x=8.0\ \mathrm{N}$，故 $a=\dfrac{8.0}{2.0}\ \mathrm{m/s^2}=4.0\ \mathrm{m/s^2}$。我独立得到的答案为 **C**（$4.0\ \mathrm{m/s^2}$）。关键是支持力 $N=14\ \mathrm{N}$，不能把重力直接当作 $20\ \mathrm{N}$ 与拉力竖直分量一并忽略。
- `qb-v1-senior-physics-newton-second-03`：取水平向右为正，则 $F_1=+10\ \mathrm{N}$、$F_2=-4.0\ \mathrm{N}$。
  - （1）合力 $F_{\text{合}}=10\ \mathrm{N}-4.0\ \mathrm{N}=6.0\ \mathrm{N}$，为正值，方向水平向右。
  - （2）$a=\dfrac{F_{\text{合}}}{m}=\dfrac{6.0}{2.0}\ \mathrm{m/s^2}=3.0\ \mathrm{m/s^2}$，方向水平向右；此时速度 $v_0=3.0\ \mathrm{m/s}$ 水平向左，加速度与速度方向相反，物块此时做减速运动（不是加速运动；物块之后会先减速到零再反向，但“此时”仍为减速）。
  - （3）经过一段时间后撤去 $F_2$，瞬间只受 $F_1=10\ \mathrm{N}$ 水平向右作用，$a'=\dfrac{10}{2.0}\ \mathrm{m/s^2}=5.0\ \mathrm{m/s^2}$，方向水平向右；加速度与合力瞬时对应，与撤去瞬间物块的速度大小、方向无关。
  - 我独立得到的（1）$6.0\ \mathrm{N}$、水平向右；（2）$3.0\ \mathrm{m/s^2}$、水平向右、减速运动；（3）$5.0\ \mathrm{m/s^2}$、水平向右，与参考答案各项一致。

## 对照结果

- `qb-v1-senior-physics-newton-second-01`：**verified**。答案 `B` 与独立解一致，唯一正确。干扰项核对：A 的 $12\ \mathrm{m/s^2}$ 来自 $Fm=6.0\times2.0=12$ 而非 $F/m$，错误；C 大小 $3.0\ \mathrm{m/s^2}$ 对但方向向左，与合力方向相反，错误；D 的 $0.33\ \mathrm{m/s^2}$ 来自 $m/F=2.0/6.0$，错误。解析以“正确答案：B”开头，给出 $a=F/m=3.0\ \mathrm{m/s^2}$、方向向右及竖直方向平衡，并逐一说明 A、C、D 的错因，与答案一致。题干给出光滑、恒力大小方向与正方向，条件充分；basic 单选，只考 $F=ma$ 的单步应用，严格属于本知识点。选项 A–D 顺序与文本、答案格式合规，无答案泄漏。
- `qb-v1-senior-physics-newton-second-02`：**verified**。答案 `C` 与独立解一致，唯一正确。复核计算：$F\cos37^\circ=8.0\ \mathrm{N}$、$F\sin37^\circ=6.0\ \mathrm{N}$、$N=mg-F\sin37^\circ=14\ \mathrm{N}>0$、$a=F\cos37^\circ/m=4.0\ \mathrm{m/s^2}$。干扰项核对：A $5.0\ \mathrm{m/s^2}=F/m$，未分解拉力，错误；B $3.0\ \mathrm{m/s^2}=F\sin37^\circ/m$，误把竖直分量当水平合力，错误；D $8.0\ \mathrm{m/s^2}=F\cos37^\circ$，求出 8.0 N 后漏除以质量，错误。三项均确实错误且不成立。解析与答案一致，完整说明支持力 $N=14\ \mathrm{N}$、不离开水平面及三个干扰项错因；“斜向上”的水平指向虽未明说（向上偏左或偏右），但所求为加速度大小，两种指向下水平分力大小均为 $8.0\ \mathrm{N}$，不产生歧义。题干给出 $\sin37^\circ$、$\cos37^\circ$、$g$ 及“始终沿水平面运动”，条件充分；standard 单选，考查受力分解与牛顿第二定律，难度匹配，属本知识点。格式合规，无泄漏。
- `qb-v1-senior-physics-newton-second-03`：**verified**。参考答案（1）合力 $6.0\ \mathrm{N}$、水平向右；（2）$a=3.0\ \mathrm{m/s^2}$、水平向右、减速运动；（3）$a'=5.0\ \mathrm{m/s^2}$、水平向右，与独立求解逐项一致，且明确写出正方向与带符号运算。评分要点 ①–④ 合计 $2+2+1+3=8$ 分，与“本题满分 8 分”一致；合力、加速度、方向、减速判断、撤去后重新求合力与瞬时性均有独立赋分，可操作；常见等价表达（如“向右”“与 $F_1$ 同向”、加速度大小与方向分写）均可据要点判分。参考对“此时做减速运动”的依据（速度向左、加速度向右）说明清楚，对撤去 $F_2$ 后的加速度只依赖瞬时合力而不依赖当时速度的物理含义也交代完整；第（3）问无论经过一段时间后速度是否已反向，$a'=5.0\ \mathrm{m/s^2}$ 向右的结论都不变，不会产生多解。解析与参考答案一致，并列出把分力当合力、由运动方向误判加速度方向、撤去 $F_2$ 后沿用原合力等主要易错点。题干给出光滑、初速度方向、两力大小方向、正方向及撤去条件，条件充分；standard 简答，属本知识点。格式合规，无泄漏。
- 附加检查：ID 均为 `qb-v1-senior-physics-newton-second-0N` 且唯一；01/02/03 的 kind/difficulty 为 single/basic、single/standard、short/standard；单选均为 A–D 四项且答案 1 个，简答 options/answer 均为空且 reference 非空；全部字段 `$` 成对（本文件 15 个含公式字段均为偶数个 `$`），仅使用 `\frac`、`\mathrm`、`\times`、`\circ`、`\sin`、`\cos` 等标准命令，无 `§`、`\(`、`\[`、`lh-question`、TODO/占位符、外部链接或图片；prompt/options 未出现“正确答案/解析”等泄漏；`source` 均为“原创”，未发现照搬外部题目的文本痕迹。全科只读校验器结果：5/5 知识点、15 题（single 10 / short 5；basic 5 / standard 10），0 error、0 warning；全科单选答案分布 A 3 / B 3 / C 2 / D 2，本点单选答案 B、C，分布正常。

## 修复与复核

无需修复。本点 3 题全部 verified，无 issue、无待复核项。只读校验器（未加 `--write-report`/`--write-cluster`）对 senior-physics 返回 PASS（0 error、0 warning）。
