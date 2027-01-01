# 验证记录 · 密度与物质鉴别（junior-physics-density）

- 验证者：writer-math
- 日期：2027-01-01
- 结论：通过（3 题均 verified；无 issue、无需修复）
- 验证方式：先只读题干与选项独立作答，再对照 `answer` / `reference` / `explanation`；数值与单位换算用 Node 脚本实际核算。

## 独立求解摘要

- `qb-v1-junior-physics-density-01`：独立答案 **B**。密度是物质的一种特性，同种物质状态不变时密度一般不随质量、体积改变，B 正确。A（质量越大密度越大）、C（切去一半密度减半）都把密度与质量/体积绑定，错误；D 中水的密度 $1.0\times 10^3\ \mathrm{kg/m^3}=1.0\ \mathrm{g/cm^3}$，不是 $1.0\times 10^3\ \mathrm{g/cm^3}$（后者等于 $10^6\ \mathrm{kg/m^3}$）。
- `qb-v1-junior-physics-density-02`：独立答案 **C**。核算：$\rho=m/V=54\ \mathrm{g}\div 20\ \mathrm{cm^3}=2.7\ \mathrm{g/cm^3}$；$2.7\ \mathrm{g/cm^3}=2.7\times 10^3\ \mathrm{kg/m^3}$（$2.7\times 1000=2700$）。该值与铝相符、与铁（$7.9\times 10^3\ \mathrm{kg/m^3}$）不符，可能是铝。A 数值正确但物质判断错；B 为 $20/54\approx 0.37\ \mathrm{g/cm^3}$ 的颠倒计算；D 漏掉千倍单位换算（$2.7\ \mathrm{kg/m^3}$ 比真值小约 1000 倍）。
- `qb-v1-junior-physics-density-03`：独立答案要点：（1）$\rho=m/V=27\ \mathrm{g}\div 10\ \mathrm{cm^3}=2.7\ \mathrm{g/cm^3}=2.7\times 10^3\ \mathrm{kg/m^3}$（即 $2700\ \mathrm{kg/m^3}$）。（2）先测体积后石块表面沾水，天平读数包含附着水的质量，测得质量偏大；体积已按排水法正确测得 $10\ \mathrm{cm^3}$，石块体积不变，由 $\rho=m/V$ 知算出的密度偏大。

## 对照结果

- `qb-v1-junior-physics-density-01`：**verified**。题库答案 B 与独立答案一致。A、C 均与“密度是物质特性、状态不变时密度与质量体积无关”矛盾；D 换算错误（水的密度应为 $1.0\ \mathrm{g/cm^3}$），三个干扰项确实错误。解析以“正确答案：B。”开头，逐项说明 A、C、D 错因，与答案一致；基础单选难度匹配；只考密度特性与单位换算，属于本知识点；无组合选项，题干自包含。
- `qb-v1-junior-physics-density-02`：**verified**。答案 C 与独立答案一致；核算 $\rho=2.7\ \mathrm{g/cm^3}=2.7\times 10^3\ \mathrm{kg/m^3}$。A 的密度数值虽对，但铁密度为 $7.9\times 10^3\ \mathrm{kg/m^3}$，不能判为“可能是铁”；B 把质量、体积颠倒成 $20/54$；D 漏掉 $\times 10^3$ 换算；三项均错误。解析的计算、单位换算、物质鉴别与干扰项说明同答案 C 一致；标准单选难度（计算＋换算＋鉴别）匹配；题干给出质量、体积及铝、铁密度，条件充分、自包含；按初中密度鉴别题常规默认（金属块材质均匀、实心）理解无歧义。
- `qb-v1-junior-physics-density-03`：**verified**。独立结果与参考答案一致：$\rho=2.7\times 10^3\ \mathrm{kg/m^3}$；沾水使质量偏大、体积不变，算出密度偏大。参考答案给出公式、代入、换算，并提供国际单位制计算路径；评分要点覆盖公式、代入、换算、误差判断及理由，并明确等价表述（写 $2700\ \mathrm{kg/m^3}$ 同样给分、直接用国际单位计算也得分、带水/附着水质量被计入等均可）；解析指出换算方向与“先测体积后测质量”的沾水误差，同参考答案一致。标准简答难度（测量＋计算＋误差分析）匹配；三问均属密度测量、计算与误差范围，题干“不吸水、形状不规则”保证排水法适用，条件充分。

- **原创与合规**：未发现外部图片、链接、引用或逐字复制痕迹；情境为通用物理实验/概念题的原创表述。**格式核验**：3 题分别为 single/basic、single/standard、short/standard；ID、选项 A–D、answer、reference、explanation、tags、source 齐全；无禁用公式定界符、代码围栏、占位符或组合选项；只读复跑共享校验器 PASS（0 error / 0 warning，5/5 点、15 题）。

## 修复与复核

无需修复。本次复核未发现 issue，3 题均判 verified；未修改题库或任何其他文件。
