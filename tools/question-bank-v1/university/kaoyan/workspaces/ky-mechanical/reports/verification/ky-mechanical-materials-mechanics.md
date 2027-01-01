# 验证记录 · 材料力学（ky-mechanical-materials-mechanics）

- 验证者：kw-english（未参与 ky-mechanical 任何知识点的写作）
- 日期：2027-01-01
- pointId：`ky-mechanical-materials-mechanics`
- 被验证文件：`bank/points/ky-mechanical-materials-mechanics.json`（4 题）
- 结论：通过（4/4 verified，0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**B**。$A=20\times10=200$ mm²；$\sigma=F/A=30\times10^3/200=150$ MPa；$\varepsilon=\sigma/E=150/(200\times10^3)=7.5\times10^{-4}$；$\Delta l=\varepsilon l=7.5\times10^{-4}\times1200=0.90$ mm（或 $\Delta l=Fl/(EA)$）。
- `-02`：**D**。对称简支梁反力 $R_A=R_B=(ql+F)/2=(6\times4+8)/2=16$ kN；跨中弯矩为均布载荷与集中力单独作用之和：$M_{\max}=ql^2/8+Fl/4=6\times4^2/8+8\times4/4=12+8=20$ kN·m。矩形截面抗弯系数 $W=bh^2/6=60\times120^2/6=1.44\times10^5$ mm³；$\sigma_{\max}=M_{\max}/W=20\times10^6/1.44\times10^5\approx138.9$ MPa。跨中剪力变号、弯矩取极大，故为全梁最大弯矩。
- `-03`（简答）：两端球铰且任意方向失稳，取弱轴：$I_{\min}=hb^3/12=60\times40^3/12=3.20\times10^5$ mm⁴（$b=40$ mm 为较小边，$h=60$ mm），$A=2400$ mm²，$i_{\min}=\sqrt{I_{\min}/A}\approx11.55$ mm，$\lambda=\mu l/i_{\min}=2000/11.55\approx173.2$。欧拉临界载荷 $P_{cr}=\pi^2EI_{\min}/(\mu l)^2=\pi^2\times2.0\times10^5\times3.20\times10^5/2000^2\approx157913.7$ N $=157.9$ kN；$\sigma_{cr}=P_{cr}/A\approx65.8$ MPa。$\lambda_p=\pi\sqrt{E/\sigma_p}=\pi\sqrt{200\times10^3/200}\approx99.3$，因 $\lambda\approx173.2>\lambda_p$（等价地 $\sigma_{cr}\approx65.8$ MPa $<\sigma_p=200$ MPa），欧拉公式适用。稳定许用载荷 $[P]=P_{cr}/n_{st}=157.9/3.0\approx52.6$ kN。
- `-04`：**ACD**。A 对：实心圆轴纯扭转线弹性下横截面仅切应力，沿半径线性分布，圆心为零、外缘最大；B 错：梁平面弯曲正应力沿高度线性分布，中性轴处为零、离中性轴最远处最大；C 对：弯扭组合圆轴表面点按第三强度理论 $\sigma_{r3}=\sqrt{\sigma^2+4\tau^2}$；D 对：减小计算长度、增大弱轴惯性矩、选 $E$ 较大的材料均可提高稳定性，欧拉范围内 $P_{cr}\propto E$。

## 对照结果

- `qb-v1-ky-mechanical-materials-mechanics-01`：**verified**。独立答案 B，与 answer 一致，为唯一正确项。解析的应力、应变与伸长计算准确；A（相当于面积 400 mm²）、C（相当于面积 100 mm²）、D（小数点错误）错因说明与数值复算一致。
- `qb-v1-ky-mechanical-materials-mechanics-02`：**verified**。独立答案 D，与 answer 一致。反力 16 kN、跨中最大弯矩 20 kN·m、$W=1.44\times10^5$ mm³、$\sigma_{\max}\approx138.9$ MPa 均复算一致；B（仅均布载荷 83.3 MPa）、C（仅集中力 55.6 MPa）、A（误用 $W=bh^2/3$ 得 69.4 MPa）均可复现且错误明确。题设无自重、对称受载、$h$ 沿竖向等条件充分。
- `qb-v1-ky-mechanical-materials-mechanics-03`：**verified**。独立结果与参考答案一致：$I_{\min}=3.20\times10^5$ mm⁴、$i_{\min}\approx11.55$ mm、$\lambda\approx173.2$、$P_{cr}\approx157.9$ kN、$\sigma_{cr}\approx65.8$ MPa、$\lambda_p\approx99.3$、$[P]\approx52.6$ kN，欧拉公式适用。参考答案和评分要点满分 10 分（①2+②1+③3+④2+⑤2），合计正确，逐点可操作，含等价表述与合理舍入区间；解析与参考答案一致，提示误用强轴、单位不统一、未检验适用范围等常见错误。题设“两端可在任意方向失稳”明确弱轴控制，参数充分。
- `qb-v1-ky-mechanical-materials-mechanics-04`：**verified**。独立答案 ACD，与 answer 一致，正确项完整。A、C、D 均为材料力学稳定基本结论；B 关于中性轴处正应力最大的说法错误，解析已准确指出中性轴处正应力为零、外缘最大。
- Node 复算：$A=200$ mm²、$\sigma=150$ MPa、$\varepsilon=7.5\times10^{-4}$、$\Delta l=0.90$ mm；$R_A=R_B=16$ kN、$M_{\max}=20$ kN·m、$W=1.44\times10^5$ mm³、$\sigma=138.8889$ MPa（干扰项 69.44、83.33、55.56 MPa 均复现）；$I_{\min}=320000$ mm⁴、$i=11.5470$ mm、$\lambda=173.2051$、$\lambda_p=99.3459$、$P_{cr}=157.9137$ kN、$\sigma_{cr}=65.7974$ MPa、$[P]=52.6379$ kN；若误用强轴 $I_{\max}=720000$ mm⁴ 则 $P_{cr}=355.31$ kN，与参考答案提示一致。
- 范围与原创性：轴向拉压、弯曲正应力、压杆稳定与强度理论均在范围卡内；未考弹性力学、有限元、复杂超静定或查表经验系数；题目为原创参数组合，未发现与历年真题或教材例题雷同，无外部图片/链接/品牌。

## 格式与范围检查

- 结构：共 4 题，ID 为 `qb-v1-ky-mechanical-materials-mechanics-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge。顶层字段为 schemaVersion=1、bankVersion=v1-kaoyan、stageId=university、clusterId=ky-mechanical、clusterTitle=机械工程（力学与机械设计）、pointId=ky-mechanical-materials-mechanics、topic=材料力学、generatedAt=2027-01-01、questions；tags 每道 4–5 个；source 均为“原创”。
- 选择题：01/02/04 选项均为 A–D 四项、文本不重复、无“以上都对/都不对/A 和 B 都对”等组合项；单选 answer 各 1 个字母；04 题干含“（多选）”、answer 为 ACD（3 个，符合 2–3 个）；单选解析均以“正确答案：X。”开头且与 answer 一致；选择题 reference 均为空字符串。
- 简答：options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”；有满分 10 分、逐点分值（合计 10 分）、等价表述与舍入说明；解析说明主要思路与易错点，与参考答案一致。
- 公式与技术：全部字段 `$` 成对、花括号平衡、反斜杠转义正常；无 §、lh-question、代码围栏、TODO/待补充。
- 内容与安全：无外链、图片、品牌、具体标准或材料牌号、真实个人信息；无编造数据；不要求查表；不依赖图片。
- 答案分布：本点 01=B、02=D、04=ACD；全工作区 8 道单选 A/B/C/D 各 2，4 道多选组合为 BD、ACD、ABC、BC（4 种，均 2–3 个正确项），已跨 4 文件核对。

## 修复与复核

无 issue，无需修复与复核。
