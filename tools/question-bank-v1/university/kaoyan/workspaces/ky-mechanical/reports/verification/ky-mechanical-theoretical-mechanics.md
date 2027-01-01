# 验证记录 · 理论力学（ky-mechanical-theoretical-mechanics）

- 验证者：kw-english（未参与 ky-mechanical 任何知识点的写作）
- 日期：2027-01-01
- pointId：`ky-mechanical-theoretical-mechanics`
- 被验证文件：`bank/points/ky-mechanical-theoretical-mechanics.json`（4 题）
- 结论：通过（4/4 verified，0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**A**。取梁 AB 为研究对象，对固定铰支座 A 取矩：拉索张力 $F$ 的竖直分量为 $F\sin30^\circ$、力臂为 $L=2$ m，水平分量作用线通过 A 不产生力矩；均质梁重力 $W=200$ N 作用于中点（力臂 1 m），重物 $P=300$ N 力臂 1.2 m。由 $\sum M_A=0$：$F\times0.5\times2=200\times1+300\times1.2=560$，得 $F=560$ N。
- `-02`：**C**。纯滚动：$\omega=v/R=1.5/0.2=7.5$ rad/s，$\alpha=a/R=0.8/0.2=4$ rad/s²。轮缘上瞬时接触点相对轮心的切向加速度 $\alpha R=0.8$ m/s² 向左，与轮心加速度 $a=0.8$ m/s² 向右抵消；法向加速度 $\omega^2R=v^2/R=1.5^2/0.2=11.25$ m/s² 向上。故接触点加速度大小为 11.25 m/s²（方向竖直向上）。
- `-03`（简答）：圆盘 $I=\frac12MR^2=\frac12\times8\times0.2^2=0.16$ kg·m²。设重物向下加速 $a$、绳张力 $T$：$mg-T=ma$，$TR=I\alpha$，$a=R\alpha$。联立得 $a=\frac{mg}{m+M/2}=\frac{4\times9.8}{4+4}=4.9$ m/s²，$T=m(g-a)=19.6$ N；$\alpha=a/R=24.5$ rad/s²；由静止下降 $h=0.5$ m：$v=\sqrt{2ah}=\sqrt{4.9}\approx2.214$ m/s；此时重力功率 $P=mgv=4\times9.8\times\sqrt{4.9}\approx86.77$ W。能量校验：$mgh=19.6$ J $=\frac12mv^2+\frac12I(v/R)^2$。
- `-04`：**BD**。A 错：静摩擦力可以充当动力，其方向不一定与物体运动方向相反（如加速车厢中货箱所受静摩擦向前）；B 对：静摩擦力在 $0\le F_s\le F_{\max}=\mu_sF_N$ 内随主动力变化，临界滑动时全反力与法线夹角等于摩擦角；C 错：质点系内力不能改变总动量，但可以改变总动能（如爆炸、弹簧释放）；D 对：速度瞬心瞬时速度为零，但该点加速度一般不为零（纯滚动轮接触点加速度为 $v^2/R$）。

## 对照结果

- `qb-v1-ky-mechanical-theoretical-mechanics-01`：**verified**。独立答案 A，与 answer 一致，为唯一正确项。解析取 A 点力矩平衡、正确分解 $F\sin30^\circ$ 并计入梁自重与重物力臂；B（漏乘 $\sin30^\circ$ 得 280 N）、C（漏计梁自重得 360 N）、D（把 P 的力臂误取为 2 m 得 800 N）均经复算可复现且错误明确。
- `qb-v1-ky-mechanical-theoretical-mechanics-02`：**verified**。独立答案 C，与 answer 一致。解析对纯滚动角速度、角加速度及接触点切向/法向加速度的分解正确；A（把速度为零当作加速度为零）、B（仅取轮心加速度）、D（误将 $v^2/R$ 与 $a$ 作矢量合成，$\sqrt{11.25^2+0.8^2}\approx11.28$ m/s²）均错误。
- `qb-v1-ky-mechanical-theoretical-mechanics-03`：**verified**。独立结果与参考答案一致：$I=0.16$ kg·m²、$a=4.9$ m/s²、$T=19.6$ N、$\alpha=24.5$ rad/s²、$v\approx2.21$ m/s、$P\approx86.8$ W。参考答案和评分要点满分 10 分（①1+②2+③2+④1+⑤2+⑥2），合计正确，逐点可操作，给出等价表述与能量法替代解法；解析与参考答案一致，对滑轮无质量、误用 $I=MR^2$、漏计转动动能等常见错误的提示合理。
- `qb-v1-ky-mechanical-theoretical-mechanics-04`：**verified**。独立答案 BD，与 answer 一致，正确项完整。B（静摩擦与摩擦角）、D（速度瞬心加速度）表述准确；A（静摩擦总是阻碍运动）、C（内力可改变动量/不可改变动能）均明确错误，解析对二者的反驳准确。
- Node 复算：$F=560.0000$ N；$v^2/R=11.25$ m/s²，$\sqrt{11.25^2+0.8^2}=11.2784$ m/s²；$I=0.16$ kg·m²、$a=4.9$ m/s²、$T=19.6$ N、$\alpha=24.5$ rad/s²、$v=2.213594$ m/s、$P=86.7729$ W；能量核验 $mgh=19.6$ J 与末动能 19.6 J 一致。
- 范围与原创性：静力学平衡、纯滚动运动学、刚体定轴转动与机械能、摩擦与速度瞬心均属范围卡核心内容；未考分析力学、复杂空间力系或偏怪运动学综合；题设几何、载荷、质量与单位充分；题目为原创组合，未发现与历年真题或教材例题雷同，无外部图片/链接/品牌。

## 格式与范围检查

- 结构：共 4 题，ID 为 `qb-v1-ky-mechanical-theoretical-mechanics-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge。顶层字段为 schemaVersion=1、bankVersion=v1-kaoyan、stageId=university、clusterId=ky-mechanical、clusterTitle=机械工程（力学与机械设计）、pointId=ky-mechanical-theoretical-mechanics、topic=理论力学、generatedAt=2027-01-01、questions；tags 每道 4–5 个；source 均为“原创”。
- 选择题：01/02/04 选项均为 A–D 四项、文本不重复、无“以上都对/都不对/A 和 B 都对”等组合项；单选 answer 各 1 个字母；04 题干含“（多选）”、answer 为 BD（2 个，符合 2–3 个）；单选解析均以“正确答案：X。”开头且与 answer 一致；选择题 reference 均为空字符串。
- 简答：options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”；有满分 10 分、逐点分值（合计 10 分）、等价表述与舍入处理说明；解析说明主要思路与易错点，与参考答案一致。
- 公式与技术：全部字段 `$` 成对、花括号平衡、反斜杠转义正常；无 §、lh-question、代码围栏、TODO/待补充。
- 内容与安全：无外链、图片、品牌、具体标准或型号、真实个人信息；无编造数据；未要求查表；不依赖图片。
- 答案分布：本点 01=A、02=C、04=BD；全工作区 8 道单选 A/B/C/D 各 2，4 道多选组合为 BD、ACD、ABC、BC（4 种，均 2–3 个正确项），已跨 4 文件核对。

## 修复与复核

无 issue，无需修复与复核。
