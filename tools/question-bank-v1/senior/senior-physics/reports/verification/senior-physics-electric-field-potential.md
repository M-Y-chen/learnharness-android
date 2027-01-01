# 验证记录 · 电场与电势（senior-physics-electric-field-potential）

- 验证者：verify-physics
- 日期：2027-01-01
- 结论：通过（3/3 题 verified；无答案错误、多解或另一选项成立、条件不足、超纲、解析不一致、方向/符号或计算错误）

验证方式：先从 `bank/points/senior-physics-electric-field-potential.json` 仅提取 `prompt` 与 `options`（简答仅提取 `prompt`），遮住 `answer`/`reference`/`explanation` 独立求解并记录如下；之后才读取完整题目文件逐项对照。

## 独立求解摘要

- `qb-v1-senior-physics-electric-field-potential-01`：电场强度是矢量，规定其方向与正电荷在该点所受电场力的方向相同，A 正确；负电荷所受电场力方向与场强方向相反，B 错误；电势是标量（只有大小、正负，没有方向），C 错误；沿电场线方向电势逐渐降低，D 错误。我独立得到的答案为 **A**。
- `qb-v1-senior-physics-electric-field-potential-02`：匀强电场方向水平向右，$E=500\ \mathrm{V/m}$，$AB=0.20\ \mathrm{m}$，连线与电场方向成 $60^\circ$，且 $B$ 在 $A$ 右侧。沿电场方向的距离为 $d=AB\cos60^\circ=0.20\times0.5\ \mathrm{m}=0.10\ \mathrm{m}$。由 $U=Ed$ 得 $U_{AB}=Ed=500\times0.10\ \mathrm{V}=50\ \mathrm{V}$。因 $B$ 在 $A$ 右侧、沿电场线方向电势降低，故 $\varphi_A>\varphi_B$，$U_{AB}=\varphi_A-\varphi_B=+50\ \mathrm{V}$。我独立得到的答案为 **D**（$50\ \mathrm{V}$）。复核：若误用整段长度 $0.20\ \mathrm{m}$ 得 $100\ \mathrm{V}$；若误用 $\sin60^\circ$ 得 $500\times0.20\times\dfrac{\sqrt3}{2}=50\sqrt3\ \mathrm{V}$；若把电势差正负写反得 $-50\ \mathrm{V}$。
- `qb-v1-senior-physics-electric-field-potential-03`：$E=2.0\times10^{2}\ \mathrm{V/m}$，$A$、$B$ 在同一条电场线上，$d=0.30\ \mathrm{m}$，$B$ 在 $A$ 右侧，故 $A\to B$ 沿电场方向。
  - （1）$U_{AB}=Ed=2.0\times10^{2}\times0.30\ \mathrm{V}=60\ \mathrm{V}$；由 $U_{AB}=\varphi_A-\varphi_B$ 得 $\varphi_B=100\ \mathrm{V}-60\ \mathrm{V}=40\ \mathrm{V}$。
  - （2）$W_{AB}=qU_{AB}=+2.0\times10^{-9}\ \mathrm{C}\times60\ \mathrm{V}=1.2\times10^{-7}\ \mathrm{J}$。正电荷沿电场方向移动，电场力向右、位移向右，电场力做正功，电势能减少 $1.2\times10^{-7}\ \mathrm{J}$（$\Delta E_p=-1.2\times10^{-7}\ \mathrm{J}$）。
  - （3）沿另一条曲线路径从 $A$ 到 $B$，电场力做功相同，仍为 $1.2\times10^{-7}\ \mathrm{J}$；静电场中电场力做功只与初、末位置有关，与路径无关（匀强电场中亦可用 $W=qU_{AB}$ 直接判断）。
  - 我独立得到的结果与参考答案（1）$\varphi_B=40\ \mathrm{V}$、$U_{AB}=60\ \mathrm{V}$；（2）$W_{AB}=1.2\times10^{-7}\ \mathrm{J}$、电势能减少 $1.2\times10^{-7}\ \mathrm{J}$；（3）相同、路径无关，逐项一致。

## 对照结果

- `qb-v1-senior-physics-electric-field-potential-01`：**verified**。答案 `A` 与独立解一致，唯一正确。干扰项核对：B 方向与负电荷受力方向相同，错误（应相反）；C 把电势说成矢量，错误（电势是标量）；D 把沿电场线电势降低说成升高，错误。解析以“正确答案：A”开头，说明场强方向规定、电势标量性及沿电场线电势降低，并逐一指出 B、C、D 的错因，与答案一致。题干为概念辨析，自包含；basic 单选，属本知识点。格式合规，无泄漏。
- `qb-v1-senior-physics-electric-field-potential-02`：**verified**。答案 `D` 与独立解一致，唯一正确。复核计算：$d_\parallel=0.20\cos60^\circ=0.10\ \mathrm{m}$，$U_{AB}=500\times0.10=50\ \mathrm{V}$；方向判断 $\varphi_A>\varphi_B$，$U_{AB}>0$。干扰项核对：A $100\ \mathrm{V}$ 对应把 $0.20\ \mathrm{m}$ 当沿场强距离，错误；B $50\sqrt3\ \mathrm{V}$ 对应误用 $\sin60^\circ$，错误；C $-50\ \mathrm{V}$ 符号相反，错误。三项均不成立。解析与答案一致，逐一说明 A、B、C 的错因；“成 $60^\circ$ 角且 B 在 A 右侧”已唯一确定沿场强投影与电势高低（若 AB 与场强成 $120^\circ$ 则 B 不在右侧，故不存在另一解），题干条件充分。standard 单选，考查 $U=Ed$ 与电势差符号，难度匹配，属本知识点。格式合规，无泄漏。
- `qb-v1-senior-physics-electric-field-potential-03`：**verified**。参考答案与独立求解完全一致：$U_{AB}=60\ \mathrm{V}$、$\varphi_B=40\ \mathrm{V}$、$W_{AB}=1.2\times10^{-7}\ \mathrm{J}$、电势能减少 $1.2\times10^{-7}\ \mathrm{J}$、曲线路径做功相同。复核计算：$2.0\times10^{2}\times0.30=60$；$100-60=40$；$2.0\times10^{-9}\times60=1.2\times10^{-7}$；单位 V、J 正确。评分要点 ①–⑤ 合计 $2+1+2+1+2=8$ 分，与“本题满分 8 分”一致；对 $U_{AB}$、$\varphi_B$、$W_{AB}$ 及单位、正功与电势能减少、路径无关分别赋分，可操作；对“电场力做正功，电势能减少”的表述以及等价写法（如 $\Delta E_p=-1.2\times10^{-7}\ \mathrm{J}$、电场力做功 $1.2\times10^{-7}\ \mathrm{J}$）均可判分。参考明确区分电势 $\varphi_B$ 与电势差 $U_{AB}$，并说明沿电场线电势降低，解析与参考一致且列出主要易错点。题干给出场强方向、大小、$A$ 点电势、$AB$ 距离与相对位置，条件充分；standard 简答，属本知识点，未超纲。格式合规，无泄漏。
- 附加检查：ID 均为 `qb-v1-senior-physics-electric-field-potential-0N` 且唯一；01/02/03 的 kind/difficulty 为 single/basic、single/standard、short/standard；单选均为 A–D 四项且答案 1 个，简答 options/answer 均为空且 reference 非空；全部字段 `$` 成对（本文件 10 个含公式字段均为偶数个 `$`），仅使用 `\circ`、`\cos`、`\frac`、`\mathrm`、`\sin`、`\sqrt`、`\times`、`\varphi` 等标准命令，无 `§`、`\(`、`\[`、`lh-question`、TODO/占位符、外部链接或图片；prompt/options 未出现“正确答案/解析”等泄漏；`source` 均为“原创”，未发现照搬外部题目的文本痕迹。全科只读校验器结果：5/5 知识点、15 题（single 10 / short 5；basic 5 / standard 10），0 error、0 warning；全科单选答案分布 A 3 / B 3 / C 2 / D 2，本点单选答案 A、D，分布正常。

## 修复与复核

无需修复。本点 3 题全部 verified，无 issue、无待复核项。只读校验器（未加 `--write-report`/`--write-cluster`）对 senior-physics 返回 PASS（0 error、0 warning）。
