# 验证记录 · 材料科学基础（ky-materials-materials-science）

- 验证者：kw-politics（未参与 ky-materials 任何知识点的写作）
- 日期：2027-01-01
- pointId：`ky-materials-materials-science`
- 被验证文件：`bank/points/ky-materials-materials-science.json`（4 题；SHA-256：`a3f1d794f7641b0224810a2696b5330e4cbc7914c7697d3b98c8199fb266541e`）
- 结论：通过（4/4 verified，0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**A**。FCC 晶胞中 8 个顶点原子各贡献 $1/8$、6 个面心原子各贡献 $1/2$，晶胞原子数为 $8\times1/8+6\times1/2=4$；FCC 配位数为 12。B（8、2）为 BCC，C（12、6）为 HCP，D 错误。
- `-02`：**C**。杠杆定律以组元 B 质量分数表示：$w_\alpha=0.10$、$w_L=0.60$、$w_0=0.30$，$f_\alpha=(w_L-w_0)/(w_L-w_\alpha)=0.30/0.50=0.60$，即 60%；液相为 40%。A 把合金成分当相分数，B 为液相分数，D 错误。
- `-03`（简答）：
  - （1）FCC 的 $r=\frac{\sqrt{2}}{4}a$，$APF=\frac{4\times(4/3)\pi r^3}{a^3}=\frac{\pi\sqrt{2}}{6}=0.740$（74.0%）。
  - （2）独立用二维密排面法：FCC (111) 面内最近邻距离 $d=a/\sqrt{2}$，面内为三角格子；每个原子占面积 $\frac{\sqrt{3}}{2}d^2=\frac{\sqrt{3}}{4}a^2$，故面密度 $=4/(\sqrt{3}a^2)=4/(\sqrt{3}\times0.361^2)\approx17.72\ \text{atoms/nm}^2$。也可取边长 $\sqrt{2}a$ 的正三角形：顶点 3 个各计 $1/6$、边中点 3 个面心原子各计 $1/2$，净含 $3\times1/6+3\times1/2=2$ 个原子，面积 $\frac{\sqrt{3}}{2}a^2$，结果相同。面内原子不可按完整原子简单相加，须按共用关系计数。
  - （3）理论密度 $\rho=\frac{4M}{N_Aa^3}$，$a=0.361\ \text{nm}=3.61\times10^{-8}\ \text{cm}$，$a^3=4.7046\times10^{-23}\ \text{cm}^3$，得 $\rho\approx8.97\ \text{g/cm}^3$；相对密度 $8.90/8.97\approx99.2\%$，说明试样较致密，实测略低可能源于少量孔隙、缺陷或测量误差。
- `-04`：**B、C、D**。B 空位为点缺陷、平衡浓度随温度升高而增大；C 柯肯达尔标记面净迁移说明两组元扩散速率可不等；D 再结晶形成新等轴晶、加工硬化基本消除、强硬度下降而塑性提高。A 错：Hume-Rothery 规则指出原子半径差越小（通常小于约 15%）越有利于宽范围固溶，半径差越大越不利于无限固溶。

## 对照结果

- `qb-v1-ky-materials-materials-science-01`：**verified**。独立答案 A，与 `answer` 一致，为唯一正确项。解析对 FCC 顶点/面心原子共用及配位数 12 的说明正确，B（BCC 8/2）、C（HCP 12/6）的干扰项归属清楚，D 明显错误。
- `qb-v1-ky-materials-materials-science-02`：**verified**。独立答案 C，与 `answer` 一致。解析给出的杠杆定律表达式、分子分母方向及液相 40% 的计算均正确；A、B、D 错因明确，无歧义。
- `qb-v1-ky-materials-materials-science-03`：**verified**。独立计算的 APF=0.740、面密度 17.72 atoms/nm²、理论密度 8.97 g/cm³、相对密度约 99.2% 与参考答案一致。重点核对 (111) 面原子计数：参考答案取边长 $\sqrt{2}a$ 的三角形，顶点 3 个各按 1/6、边中点 3 个面心原子各按 1/2 计，净得 2 个原子；该计数及面积 $\frac{\sqrt{3}}{2}a^2$ 正确，与独立采用的二维密排三角格子法结果一致，不存在把面心原子按完整原子重复计入的问题。理论密度公式、nm→cm 换算（$1\ \text{nm}=10^{-7}\ \text{cm}$）和相对密度判断均正确；评分要点分点明确，含部分分与等价表述，可操作（未设数字分值，ky-materials 范围卡与共享规范未强制数字分值，不计为 issue）。
- `qb-v1-ky-materials-materials-science-04`：**verified**。独立答案 B、C、D，与 `answer` 一致，正确项完整。解析对空位平衡浓度、柯肯达尔效应、再结晶组织与性能变化的表述符合稳定基本理论；A 项错因（Hume-Rothery 尺寸因素方向）说明准确。无漏选、多选。
- 稳定性与范围核对：FCC 结构、杠杆定律、致密度/面密度/理论密度计算、点缺陷、柯肯达尔效应、再结晶与 Hume-Rothery 规则均为材料科学基础稳定核心内容；未考三元相图识图、复杂合金牌号、冷门表征或能带理论。题干给出 $a$、原子数、$M$、$N_A$、nm 与 cm 换算关系，条件充分。未发现编造数据、文献或依赖图片之处。

## 格式与范围检查

- 结构：共 4 题，ID 为 `qb-v1-ky-materials-materials-science-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge；顶层字段精确为 schemaVersion=1、bankVersion=v1-kaoyan、stageId=university、clusterId=ky-materials、clusterTitle=材料与化学（材料科学基础、物理化学、有机与无机分析化学）、pointId=ky-materials-materials-science、topic=材料科学基础、generatedAt=2027-01-01、questions；source 均为“原创”；tags 分别 4、4、5、5 个。
- 选择题：01/02/04 选项均为 A–D 四项、文本不重复、无“以上都对/以上都不对/A 和 B 都对”等组合项；单选 01=A、02=C 各 1 个正确项；04 题干含“（多选）”、answer=BCD（3 个，符合 2–3 个）；三道选择题 reference 均为空字符串；解析均以“正确答案：X。”开头，且与 answer 一致。
- 简答：03 的 options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”“等价表述：”；解析说明主要思路与常见错误，与参考答案一致。
- 内容与安全：bank 全文无 `$` 奇偶问题（逐字段核对均成对）、无 `§`、lh-question、代码围栏、TODO/待补充、外链、图片、品牌或真实个人信息；无“如图/见图/图示”依赖；公式花括号配对、单位与符号前后一致；未发现编造文献、标准号或案例。
- 答案分布（跨 4 文件核对）：本点 01=A、02=C、04=BCD；全 ky-materials 8 道单选为 A/C/B/D/C/A/D/B，A/B/C/D 各 2 题；4 道多选为 BCD、AC、ABD、BC（4 种不同组合，均 2–3 个正确项）。
- 原创性：FCC 晶胞/致密度/面密度/理论密度、二元合金杠杆定律与晶体缺陷等均为自设数据与设问，未发现复制公开真题、教材或培训题的明显痕迹。

## 修复与复核

无 issue，无需修复与复核。

非阻塞教学提示（未计为 issue）：第 03 题 (111) 面密度的“三角形共用计数法”步骤较多，参考答案已同时给出等价二维密排面法；两种方法结果一致，评分时宜允许任一等价计数过程，只要原子数与面积正确即可。
