# 验证记录 · 机械设计（ky-mechanical-machine-design）

- 验证者：kw-english（未参与 ky-mechanical 任何知识点的写作）
- 日期：2027-01-01
- pointId：`ky-mechanical-machine-design`
- 被验证文件：`bank/points/ky-mechanical-machine-design.json`（4 题）
- 结论：通过（4/4 verified，0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**D**。弹性滑动由带的弹性变形差引起，是带传动正常工作时不可避免的现象；打滑由过载（所需圆周力超过极限摩擦力）引起，属于失效现象。A 把二者成因颠倒；B 把可避免性颠倒；C 称二者只发生在从动轮上，错误（弹性滑动在接触弧上均可能发生，打滑通常先发生在小带轮）。
- `-02`：**B**。紧螺栓连接承受轴向工作载荷：$F_2=F_0+\frac{C_b}{C_b+C_m}F=10+\frac{1.0\times10^6}{1.0\times10^6+2.0\times10^6}\times9=10+3=13$ kN。残余预紧力 $F_1=F_0-\frac{C_m}{C_b+C_m}F=10-6=4$ kN $>0$，与“结合面不分离”一致。A（10 kN）忽略附加拉力；C（19 kN）把工作载荷全部加上；D（16 kN）把刚度分担比例弄反。
- `-03`（简答）：纯径向载荷、深沟球轴承取 $X=1$、$Y=0$：$P=f_pF_r=1.2\times5=6$ kN。$L_{10}=\left(\frac{f_tC}{P}\right)^\varepsilon=\left(\frac{1.0\times60}{6}\right)^3=1000$（单位 $10^6$ 转）；$L_{10h}=\frac{10^6L_{10}}{60n}=\frac{10^6\times1000}{60\times1200}\approx13889$ h。因 $13889$ h $<15000$ h，该轴承不满足要求。要求 $L_{10h}\ge15000$ h 时，所需 $L_{10,\text{req}}=\frac{15000\times60\times1200}{10^6}=1080$；$C'\ge\frac{P}{f_t}\sqrt[3]{1080}=6\times10.2599\approx61.56$ kN，即至少约 61.6 kN。
- `-04`：**BC**。A 错：应力比一定时，应力循环次数增加，材料能承受的疲劳极限降低（并在一定循环次数后趋于稳定），而非越高；B 对：普通平键两侧面为工作面、靠侧面挤压传转矩，静连接主要失效形式为工作面压溃；C 对：闭式软齿面齿轮传动通常按齿面接触疲劳强度设计、校核齿根弯曲疲劳强度，满足强度时小齿轮齿数宜取多；D 错：滚动轴承基本额定寿命 $L_{10}$ 是其中 90% 的轴承能达到而不发生疲劳点蚀的转数（或小时数），不是 10%。

## 对照结果

- `qb-v1-ky-mechanical-machine-design-01`：**verified**。独立答案 D，与 answer 一致，为唯一正确项。解析对弹性滑动（正常、不可避免）与打滑（过载、失效）的区分准确；A、B、C 错因明确，且“打滑通常先发生在小带轮”表述合理。
- `qb-v1-ky-mechanical-machine-design-02`：**verified**。独立答案 B，与 answer 一致。$F_2=13$ kN、残余预紧力 4 kN 复算一致；解析公式与刚度分担正确，A/C/D（10、19、16 kN）错因明确。题设“结合面不分离、弹性范围”充分，结果唯一。
- `qb-v1-ky-mechanical-machine-design-03`：**verified**。独立结果与参考答案一致：$P=6$ kN、$L_{10}=1000$（$10^6$ 转）、$L_{10h}\approx13889$ h、不满足 15000 h、所需 $C'\approx61.6$ kN。参考答案和评分要点满分 10 分（①2+②2+③2+④1+⑤3），合计正确，逐点可操作，含等价表述与舍入区间；解析与参考答案一致，提示漏乘 $f_p$、$L_{10}$ 单位、换算漏乘 $10^6$ 等常见错误。
- `qb-v1-ky-mechanical-machine-design-04`：**verified**。独立答案 BC，与 answer 一致，正确项完整。B（平键工作面与静连接失效）、C（闭式软齿面齿轮设计准则与小齿轮齿数）表述准确；A（疲劳极限随循环次数升高）与 D（把 90% 写成 10%）均明确错误，解析反驳准确。
- Node 复算：$F_2=13$ kN，$F_1=4$ kN $>0$；$P=6$ kN、$L_{10}=1000$、$L_{10h}=13888.89$ h $<15000$ h、$L_{10,\text{req}}=1080$、$C'=61.5591$ kN；以 61.5591 kN 反算 $L_{10h}=15000.00$ h，自洽；若漏乘 $f_p$ 则 $P=5$ kN、$L_{10h}=24000$ h、$C'=51.30$ kN，与参考答案的扣分说明一致。
- 范围与原创性：带传动失效、紧螺栓连接、滚动轴承寿命、疲劳/平键/齿轮/轴承基本概念均属范围卡核心；未考具体标准型号、查表经验系数、有限元或优化设计；参数、工况与系数给定充分；题目为原创参数与情境组合，未发现与历年真题或教材例题雷同，无外部图片/链接/品牌。

## 格式与范围检查

- 结构：共 4 题，ID 为 `qb-v1-ky-mechanical-machine-design-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge。顶层字段为 schemaVersion=1、bankVersion=v1-kaoyan、stageId=university、clusterId=ky-mechanical、clusterTitle=机械工程（力学与机械设计）、pointId=ky-mechanical-machine-design、topic=机械设计、generatedAt=2027-01-01、questions；tags 每道 4–5 个；source 均为“原创”。
- 选择题：01/02/04 选项均为 A–D 四项、文本不重复、无“以上都对/都不对/A 和 B 都对”等组合项；单选 answer 各 1 个字母；04 题干含“（多选）”、answer 为 BC（2 个，符合 2–3 个）；单选解析均以“正确答案：X。”开头且与 answer 一致；选择题 reference 均为空字符串。
- 简答：options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”；有满分 10 分、逐点分值（合计 10 分）、等价表述与部分分说明；解析说明主要思路与易错点，与参考答案一致。
- 公式与技术：全部字段 `$` 成对、花括号平衡、反斜杠转义正常；无 §、lh-question、代码围栏、TODO/待补充。
- 内容与安全：无外链、图片、品牌、具体标准或型号、真实个人信息；无编造数据；无具体标准查表；不依赖图片。
- 答案分布：本点 01=D、02=B、04=BC；全工作区 8 道单选 A/B/C/D 各 2，4 道多选组合为 BD、ACD、ABC、BC（4 种，均 2–3 个正确项），已跨 4 文件核对。

## 修复与复核

无 issue，无需修复与复核。
