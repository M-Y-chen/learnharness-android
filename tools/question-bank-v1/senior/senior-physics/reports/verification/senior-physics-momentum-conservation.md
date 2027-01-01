# 验证记录 · 动量守恒（senior-physics-momentum-conservation）

- 验证者：verify-physics
- 日期：2027-01-01
- 结论：通过（3/3 题 verified；无答案错误、多解或另一选项成立、条件不足、超纲、解析不一致、方向/符号或计算错误）

验证方式：先从 `bank/points/senior-physics-momentum-conservation.json` 仅提取 `prompt` 与 `options`（简答仅提取 `prompt`），遮住 `answer`/`reference`/`explanation` 独立求解并记录如下；之后才读取完整题目文件逐项对照。

## 独立求解摘要

- `qb-v1-senior-physics-momentum-conservation-01`：动量 $p=mv$ 是矢量，方向与速度方向相同，C 正确；A 把动量说成标量，错误（尽管其大小确为 $m$ 与速度大小的乘积）；B 说动量方向与合外力方向相同，错误——合外力决定加速度方向和动量变化（冲量）方向，不决定动量本身的方向，例如向右运动而受向左合力的减速物体，动量向右、合外力向左；D 说动量方向与位移方向相同，错误，曲线运动中速度方向与位移方向可以不同。我独立得到的答案为 **C**。
- `qb-v1-senior-physics-momentum-conservation-02`：取水平向右为正。碰前总动量 $p_i=m_1v_0=1.0\times6.0\ \mathrm{kg\cdot m/s}=6.0\ \mathrm{kg\cdot m/s}$；碰后 $v_1'=-2.0\ \mathrm{m/s}$，设 $m_2$ 碰后速度为 $v_2'$，则 $p_f=m_1v_1'+m_2v_2'=1.0\times(-2.0)+4.0v_2'$。水平面光滑、碰撞时间极短，系统水平方向动量守恒：$6.0=-2.0+4.0v_2'$，解得 $v_2'=2.0\ \mathrm{m/s}>0$，方向水平向右。我独立得到的答案为 **A**。物理自洽性复核：碰前动能 $E_{k1}=\frac12\times1.0\times6.0^2=18\ \mathrm{J}$，碰后 $E_{k2}=\frac12\times1.0\times2.0^2+\frac12\times4.0\times2.0^2=2.0+8.0=10\ \mathrm{J}$，动能减少 $8\ \mathrm{J}$ 而非增加，符合碰撞规律；恢复系数 $e=\dfrac{2.0-(-2.0)}{6.0-0}=\dfrac23\in(0,1)$，是可能的非弹性碰撞，不违背动量守恒，也不存在“动能增加”的物理矛盾。
- `qb-v1-senior-physics-momentum-conservation-03`：取水平向右为正，则 $v_A=+5.0\ \mathrm{m/s}$，$v_B=-1.0\ \mathrm{m/s}$，碰后粘在一起，共同速度设为 $v$。
  - （1）水平方向动量守恒：$m_Av_A+m_Bv_B=(m_A+m_B)v$，即 $2.0\times5.0+1.0\times(-1.0)=3.0v$，$9.0=3.0v$，解得 $v=3.0\ \mathrm{m/s}>0$，方向水平向右。
  - （2）碰前 $E_{k1}=\frac12\times2.0\times5.0^2+\frac12\times1.0\times1.0^2=25.0+0.5=25.5\ \mathrm{J}$；碰后 $E_{k2}=\frac12\times3.0\times3.0^2=13.5\ \mathrm{J}$；损失 $\Delta E_k=25.5-13.5=12.0\ \mathrm{J}$。
  - （3）对小车 A 用动量定理，水平方向合冲量即 B 对 A 的冲量：$I_{BA}=\Delta p_A=m_Av-m_Av_A=2.0\times3.0-2.0\times5.0=-4.0\ \mathrm{kg\cdot m/s}=-4.0\ \mathrm{N\cdot s}$，故大小 $4.0\ \mathrm{N\cdot s}$、方向水平向左。反向核对：B 的动量变化 $\Delta p_B=1.0\times[3.0-(-1.0)]=+4.0\ \mathrm{kg\cdot m/s}=+4.0\ \mathrm{N\cdot s}$（水平向右），与 A 所受冲量等大反向，符合牛顿第三定律与系统动量守恒；A 从 $5.0\ \mathrm{m/s}$ 向右减速到 $3.0\ \mathrm{m/s}$ 向右，动量减少 $4.0\ \mathrm{kg\cdot m/s}$，冲量向左，方向判断合理。
  - 我独立得到的结果与参考答案（1）$3.0\ \mathrm{m/s}$、水平向右；（2）$12.0\ \mathrm{J}$；（3）$4.0\ \mathrm{N\cdot s}$、水平向左，逐项一致。

## 对照结果

- `qb-v1-senior-physics-momentum-conservation-01`：**verified**。答案 `C` 与独立解一致，唯一正确。干扰项核对：A 标量说法错误；B 把动量方向与合外力方向混淆，作为普遍结论不成立（可举向右减速物体的反例，解析亦点明合外力决定的是加速度与动量变化方向）；D 位移方向与速度方向不一定相同，错误。解析以“正确答案：C”开头，说明 $p=mv$ 的矢量性，并逐一解释 A、B、D，与答案一致。题干为概念辨析，自包含；basic 单选，属本知识点。格式合规，无泄漏。
- `qb-v1-senior-physics-momentum-conservation-02`：**verified**。答案 `A` 与独立解一致，唯一正确。复核动量方程得 $v_2'=2.0\ \mathrm{m/s}$ 向右；能量核算 $18\ \mathrm{J}\to10\ \mathrm{J}$、损失 $8\ \mathrm{J}$，解析据此说明属非弹性碰撞，与动量守恒不矛盾，事实与计算均正确。干扰项核对：B $2.0\ \mathrm{m/s}$ 向左，符号错误，会使总动量变成 $-10\ \mathrm{kg\cdot m/s}$，不守恒；C $1.0\ \mathrm{m/s}$ 向右，对应把 $m_1$ 碰后速度误取为 $+2.0\ \mathrm{m/s}$，错误；D $1.5\ \mathrm{m/s}$ 向右，对应漏掉碰后 $m_1$ 的动量，错误。三项均不成立。为什么碰后 $m_1$ 反弹而 $m_2$ 向右不违反动量守恒已由上述守恒式计算与能量检验确认；题干给出光滑、对心碰撞、正方向及碰后 $m_1$ 速度方向，条件充分，$m_2$ 速度唯一确定。standard 单选，考查带符号的动量守恒，难度匹配，属本知识点。格式合规，无泄漏。
- `qb-v1-senior-physics-momentum-conservation-03`：**verified**。参考答案与独立求解完全一致：共同速度 $3.0\ \mathrm{m/s}$ 水平向右；损失动能 $12.0\ \mathrm{J}$；B 对 A 冲量大小 $4.0\ \mathrm{N\cdot s}$、方向水平向左。复核计算：$9.0=3.0v\to v=3.0$；$25.5-13.5=12.0$；$2.0\times3.0-2.0\times5.0=-4.0$；冲量参考明确写为 $-4.0\ \mathrm{kg\cdot m/s}=-4.0\ \mathrm{N\cdot s}$，量纲与方向正确。评分要点 ①–⑤ 合计 $1+1+2+2+2=8$ 分，与“本题满分 8 分”一致；选系统与守恒条件、正方向与 B 的初速度取负、守恒方程与共同速度、碰前碰后动能与损失、A 的动量变化或 B 对 A 冲量及方向分别赋分，可操作；等价表述（如冲量写 $4.0\ \mathrm{kg\cdot m/s}$ 或 $4.0\ \mathrm{N\cdot s}$、方向写“向左”“与 A 初速度方向相反”）均可判分。参考明确“水平方向只受 B 对 A 的作用力”、方向向左及与 A 初速度方向相反，解析与参考一致，并列出漏负号、误用动能守恒、漏算 B 初动能、冲量方向弄反等易错点。题干给出光滑、两车质量与初速度方向、正方向及“粘在一起、碰撞时间极短”，条件充分；standard 简答，属本知识点（动量守恒、完全非弹性碰撞、冲量与动量定理均在知识卡范围内），未超纲。格式合规，无泄漏。
- 附加检查：ID 均为 `qb-v1-senior-physics-momentum-conservation-0N` 且唯一；01/02/03 的 kind/difficulty 为 single/basic、single/standard、short/standard；单选均为 A–D 四项且答案 1 个，简答 options/answer 均为空且 reference 非空；全部字段 `$` 成对（本文件 9 个含公式字段均为偶数个 `$`），仅使用 `\cdot`、`\Delta`、`\frac`、`\mathrm`、`\times` 等标准命令，无 `§`、`\(`、`\[`、`lh-question`、TODO/占位符、外部链接或图片；prompt/options 未出现“正确答案/解析”等泄漏；`source` 均为“原创”，未发现照搬外部题目的文本痕迹。全科只读校验器结果：5/5 知识点、15 题（single 10 / short 5；basic 5 / standard 10），0 error、0 warning；全科单选答案分布 A 3 / B 3 / C 2 / D 2，本点单选答案 C、A，分布正常。

## 修复与复核

无需修复。本点 3 题全部 verified，无 issue、无待复核项。只读校验器（未加 `--write-report`/`--write-cluster`）对 senior-physics 返回 PASS（0 error、0 warning）。
