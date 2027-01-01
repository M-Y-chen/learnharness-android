# 验证记录 · 机械原理（ky-mechanical-theory-of-machines）

- 验证者：kw-english（未参与 ky-mechanical 任何知识点的写作）
- 日期：2027-01-01
- pointId：`ky-mechanical-theory-of-machines`
- 被验证文件：`bank/points/ky-mechanical-theory-of-machines.json`（4 题）
- 结论：通过（4/4 verified，0 issue；非阻塞表述建议已由原作者采纳，复核关闭）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**C**。平面机构自由度 $F=3n-2P_L-P_H=3\times5-2\times6-1=15-12-1=2$。题设已排除复合铰链、局部自由度和虚约束，无需修正。
- `-02`：**A**。转化机构法：$i_{13}^{H}=\frac{n_1-n_H}{n_3-n_H}=-\frac{z_3}{z_1}=-\frac{80}{20}=-4$；代入 $n_1=0$、$n_H=100$：$\frac{0-100}{n_3-100}=-4$，得 $n_3-100=25$，$n_3=125$ r/min。取系杆逆时针为正时 $n_3=+125>0$，与系杆同向（逆时针），故 125 r/min、与系杆转向相同。几何校核：$z_3=z_1+2z_2=20+2\times30=80$。
- `-03`（简答）：$J_F=\frac{\Delta W_{\max}}{\omega_m^2\delta}=\frac{300}{60^2\times0.05}=\frac{5}{3}\approx1.67$ kg·m²。实心圆盘 $J_F=\frac12mR^2$，故 $m=\frac{2J_F}{R^2}=\frac{2\times5/3}{0.5^2}=\frac{40}{3}\approx13.3$ kg。改装于速度为主轴 2 倍的轴：$J_{eq}=J'(\omega'/\omega_m)^2=4J'$，令 $J_{eq}=J_F=5/3$，得 $J'=5/12\approx0.417$ kg·m²（为原来的 1/4）；高速轴转速高，较小实际惯量即可提供相同等效惯量，飞轮尺寸与质量可减小。
- `-04`：**ABC**。A 对：渐开线标准直齿圆柱齿轮正确啮合条件为模数相等、分度圆压力角相等，连续传动条件之一为重合度大于 1；B 对：其余条件不变时增大基圆半径通常减小推程压力角，但凸轮尺寸增大；C 对：极位夹角 $\theta>0$ 时摇杆往复平均速度不等，具急回特性，$K=(180^\circ+\theta)/(180^\circ-\theta)$；D 错：渐开线齿轮中心距略有变化时传动比仍保持不变（由基圆半径/齿数决定）。

## 对照结果

- `qb-v1-ky-mechanical-theory-of-machines-01`：**verified**。独立答案 C，与 answer 一致，为唯一正确项。公式代入与结果 $F=2$ 正确。解析主体推导准确；原末句对 A/B/D 三个数值干扰项错因说明较概括的问题已由原作者按建议修改，复核情况见“修复与复核”，不影响答案正确性与本题 verified 结论。
- `qb-v1-ky-mechanical-theory-of-machines-02`：**verified**。独立答案 A，与 answer 一致。转化机构传动比 $-4$、方程 $(0-100)/(n_3-100)=-4$、$n_3=+125$ r/min 均复算一致，与系杆同向；B（数值对、转向错）、C（80 r/min）、D（20 r/min）均错误。齿数满足 $z_3=z_1+2z_2$，几何条件自洽；转向约定（沿轴线观察、逆时针为正）明确。
- `qb-v1-ky-mechanical-theory-of-machines-03`：**verified**。独立结果与参考答案一致：$J_F=5/3\approx1.67$ kg·m²、$m=40/3\approx13.3$ kg、$J'=5/12\approx0.417$ kg·m²，并说明高速轴等效惯量与速比平方成正比。参考答案和评分要点满分 10 分（①3+②2+③2+④2+⑤1），合计正确，逐点可操作，含等价表述；解析与参考答案一致，提示 $\omega_m$ 误用 r/min、漏 $\omega_m^2$、圆盘惯量公式误用、折算关系写反等常见错误。
- `qb-v1-ky-mechanical-theory-of-machines-04`：**verified**。独立答案 ABC，与 answer 一致，正确项完整。A、B、C 均为机械原理稳定结论；D 关于中心距略变引起传动比明显变化的说法错误，解析以渐开线齿轮中心距可分性准确说明。
- Node 复算：$F=3\times5-2\times6-1=2$；$i_{13}^H=-80/20=-4$、$n_3=125$ r/min；$J_F=1.666667$ kg·m²、$m=13.333333$ kg、$J'=0.416667$ kg·m²、$4J'=1.666667$ kg·m²；$z_1+2z_2=80=z_3$。
- 范围与原创性：自由度、行星轮系、飞轮与速度波动、渐开线齿轮/凸轮/连杆均属范围卡核心；未考超纲空间机构、复杂拓扑综合或冷门机构；参数、齿数与转向条件充分；题目为原创情境与参数组合，未发现与历年真题或教材例题雷同，无外部图片/链接/品牌。

## 格式与范围检查

- 结构：共 4 题，ID 为 `qb-v1-ky-mechanical-theory-of-machines-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge。顶层字段为 schemaVersion=1、bankVersion=v1-kaoyan、stageId=university、clusterId=ky-mechanical、clusterTitle=机械工程（力学与机械设计）、pointId=ky-mechanical-theory-of-machines、topic=机械原理、generatedAt=2027-01-01、questions；tags 每道 4–5 个；source 均为“原创”。
- 选择题：01/02/04 选项均为 A–D 四项、文本不重复、无“以上都对/都不对/A 和 B 都对”等组合项；单选 answer 各 1 个字母；04 题干含“（多选）”、answer 为 ABC（3 个，符合 2–3 个）；单选解析均以“正确答案：X。”开头且与 answer 一致；选择题 reference 均为空字符串。
- 简答：options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”；有满分 10 分、逐点分值（合计 10 分）、等价表述与部分分说明；解析说明主要思路与易错点，与参考答案一致。
- 公式与技术：全部字段 `$` 成对、花括号平衡、反斜杠转义正常；无 §、lh-question、代码围栏、TODO/待补充。
- 内容与安全：无外链、图片、品牌、具体标准或型号、真实个人信息；无编造数据；不要求查表或复杂机构拓扑；不依赖图片。
- 答案分布：本点 01=C、02=A、04=ABC；全工作区 8 道单选 A/B/C/D 各 2，4 道多选组合为 BD、ACD、ABC、BC（4 种，均 2–3 个正确项），已跨 4 文件核对。

## 修复与复核

- 复核日期：2027-01-01（原作者修改后复核）。
- 原验证结论与建议：无 issue；附 1 条非阻塞表述建议——`qb-v1-ky-mechanical-theory-of-machines-01` 解析末句“A、B、D 分别对应漏算活动构件、误用系数或把低副按一个约束计算等错误”对三个数值干扰项的错因说明较概括，且所列“漏算活动构件”“把低副按一个约束计算”不能直接得到选项中的 0 或 1；建议改为具体错因（漏减高副得 3、重复扣减高副约束得 1、多计一个低副约束得 0）或中性表述。
- 原作者修改（仅文字，未动题干、选项、答案、结构与其余题）：explanation 末句改为“A 项 0 可由多计一个低副（$P_L=7$）得到；B 项 1 可由把高副按两个约束扣除得到；D 项 3 可由漏减高副得到，均属公式代入或约束统计错误。”原句已完全移除。
- 复核核验：已重新读取当前 `bank/points/ky-mechanical-theory-of-machines.json`，JSON 可解析；顶层字段与元数据、4 题 ID/题型/难度、题干、选项、答案（01=C、02=A、03=简答、04=ABC）、tags、其余 3 题 explanation 均未改变。当前文件 9731 B（修改前记录为 9668 B，+63 B）；Q01 explanation 由 207 字增至 240 字，其余 3 题 prompt/ref/explanation 长度仍为 148/0/386、302/1244/467、37/0/318；将新增末句逆向替换为旧句后文件恰恢复为 9668 B，与修改前大小一致。当前文件 SHA-256 为 `B89E22FADEE45490445F67D1A415D65681E02CE29137D2D024EA95CCF4F3DC54`。
- 新末句公式核对：$P_L=7$ 时 $F=3\times5-2\times7-1=0$（A 项）；高副按两个约束扣除时 $F=3\times5-2\times6-2=1$（B 项）；漏减高副时 $F=3\times5-2\times6=3$（D 项）；正确结果仍为 $F=3\times5-2\times6-1=2$（C 项）。0、1、3 分别对应 A、B、D，错因说明与选项数值一一吻合，答案 C 正确唯一。
- 处理结论：`qb-v1-ky-mechanical-theory-of-machines-01` 保持 **verified**；该非阻塞建议标记为**已采纳并关闭**，0 issue、无需进一步修改；其余 3 题（02、03、04）的独立求解、对照结果与格式检查记录不受影响。4/4 verified、0 issue 的总体结论不变；bank/points 未由验证者改动。
