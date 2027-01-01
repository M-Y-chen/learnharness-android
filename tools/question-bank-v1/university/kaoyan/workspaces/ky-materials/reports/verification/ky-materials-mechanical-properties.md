# 验证记录 · 材料力学性能与表征基础（ky-materials-mechanical-properties）

- 验证者：kw-politics（未参与 ky-materials 任何知识点的写作）
- 日期：2027-01-01
- pointId：`ky-materials-mechanical-properties`
- 被验证文件：`bank/points/ky-materials-mechanical-properties.json`（4 题；SHA-256：`7dbec10b525467724bf2a5e8ce7b6eaa5bcd5dbbab78a49fc3ccb7e8a4b8df16`）
- 结论：通过（4/4 verified，0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**B**。弹性阶段直线斜率即弹性模量 210 GPa；断后伸长率 25% 表明断裂前有明显塑性变形，材料具有一定塑性；抗拉强度为最大工程应力 520 MPa。A 单位错位；C 把伸长率误作能量（J）；D 把抗拉强度误当屈服强度。
- `-02`：**D**。由 $K_{IC}=Y\sigma\sqrt{\pi a}$ 得 $a_c=\frac{1}{\pi}\left(\frac{K_{IC}}{Y\sigma}\right)^2$。代入 $K_{IC}=60\ \text{MPa}\cdot\text{m}^{1/2}$、$Y=1.12$、$\sigma=300\ \text{MPa}$：$a_c=\frac{1}{\pi}(60/(1.12\times300))^2\ \text{m}=0.01015\ \text{m}=10.15\ \text{mm}$，最接近 10 mm，选 D。
- `-03`（简答）：$A_0=\pi(10.00)^2/4=78.54\ \text{mm}^2$；工程应力 $\sigma=15.71\times10^3/78.54=200\ \text{MPa}$；工程应变 $\varepsilon=0.050/50.00=1.00\times10^{-3}$；弹性模量 $E=\sigma/\varepsilon=2.00\times10^5\ \text{MPa}=200\ \text{GPa}$；抗拉强度 $\sigma_b=35.34\times10^3/78.54=450\ \text{MPa}$；断后伸长率 $\delta=(60.00-50.00)/50.00\times100\%=20.0\%$；断口面积 $A_f=\pi(8.00)^2/4=50.27\ \text{mm}^2$，断面收缩率 $\psi=(78.54-50.27)/78.54\times100\%=36.0\%$；$\delta$ 与 $\psi$ 均较大，塑性较好。工程应力/应变以原始尺寸 $A_0$、$L_0$ 为基准，真应力/真应变以瞬时截面 $A_i$、瞬时长度 $L_i$ 为基准（真应变 $\varepsilon_t=\ln(L_i/L_0)$）；颈缩后载荷下降而局部截面收缩更快，故工程应力下降，但按瞬时面积计算的真应力仍可能上升。
- `-04`：**A、C**。A XRD 物相定性依据特征晶面间距与衍射强度，非晶态通常出现弥散峰；C DSC/DTA 可测熔融、结晶、玻璃化转变等热转变或热效应，BET 依据气体吸附估比表面积。B 错，SEM 观察块状试样表面，不要求电子透明（TEM 才需减薄）；D 错，EDS 给出元素组成，不能直接测化学价态和晶体结构。

## 对照结果

- `qb-v1-ky-materials-mechanical-properties-01`：**verified**。独立答案 B，与 `answer` 一致，为唯一正确项。解析准确说明弹性模量、抗拉强度、断后伸长率三个指标的含义，A（单位）、C（能量）、D（屈服强度与抗拉强度混淆）错因明确。
- `qb-v1-ky-materials-mechanical-properties-02`：**verified**。独立答案 D，与 `answer` 一致。题干已明确给出所用公式 $K_{IC}=Y\sigma\sqrt{\pi a}$，并以 $a_c$ 表示该公式中的临界裂纹尺寸，未把 $a$ 与半裂纹长度混用；$Y=1.12$ 也已给定，故无 $a$ 定义或几何因子歧义。计算 $a_c=10.15\ \text{mm}$，D“约 10 mm”最接近；A（约 1.0 mm）、B（约 3.2 mm）、C（约 5.6 mm）均偏离。解析与数值一致。未要求具体标准查表，未引用外部标准号。
- `qb-v1-ky-materials-mechanical-properties-03`：**verified**。独立计算的 $A_0=78.54\ \text{mm}^2$、工程应力 200 MPa、工程应变 $1.00\times10^{-3}$、弹性模量 200 GPa、抗拉强度 450 MPa、断后伸长率 20.0%、断面收缩率 36.0% 与参考答案一致。题干给出原始直径/标距、弹性阶段载荷与伸长、最大载荷、断后标距与断口直径，条件充分；弹性阶段取值明确，抗拉强度按原始截面积计算，未用断口面积；第（4）问工程/真应力—应变的定义与颈缩后变化原因解释准确。评分要点分档给分、含部分分与等价表述，可操作（未设数字分值，范围卡与共享规范未强制数字分值，不计为 issue）。
- `qb-v1-ky-materials-mechanical-properties-04`：**verified**。独立答案 A、C，与 `answer` 一致，正确项完整。解析准确说明 XRD、DSC/DTA、BET 的原理与适用性；B（SEM 需减薄至电子透明）实际是 TEM 的要求，D（EDS 可测价态和晶体结构）把 EDS 与 XPS/XRD/电子衍射混淆，干扰项明确错误。
- 稳定性与范围核对：拉伸指标、断裂韧度、XRD、SEM/TEM、DSC/DTA、BET、EDS 均为材料力学性能与表征基础的稳定核心内容；未考仪器型号、操作细节、复杂断口图、具体材料牌号或冷门表征技术；未要求谱图/图像识读。题干参数、单位与假设（脆性断裂、线弹性断裂力学公式、均匀拉伸）明确。未发现编造数据、文献、标准号或依赖图片之处。

## 格式与范围检查

- 结构：共 4 题，ID 为 `qb-v1-ky-materials-mechanical-properties-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge；顶层字段精确为 schemaVersion=1、bankVersion=v1-kaoyan、stageId=university、clusterId=ky-materials、clusterTitle=材料与化学（材料科学基础、物理化学、有机与无机分析化学）、pointId=ky-materials-mechanical-properties、topic=材料力学性能与表征基础、generatedAt=2027-01-01、questions；source 均为“原创”；tags 分别 4、4、5、5 个。
- 选择题：01/02/04 选项均为 A–D 四项、文本不重复、无“以上都对/以上都不对/A 和 B 都对”等组合项；单选 01=B、02=D 各 1 个正确项；04 题干含“（多选）”、answer=AC（2 个，符合 2–3 个）；三道选择题 reference 均为空字符串；解析均以“正确答案：X。”开头，且与 answer 一致。
- 简答：03 的 options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”“等价表述：”；解析说明主要思路与常见错误，与参考答案一致。
- 内容与安全：bank 全文无 `$` 奇偶问题（逐字段核对均成对）、无 `§`、lh-question、代码围栏、TODO/待补充、外链、图片、品牌或真实个人信息；无“如图/见图/图示”依赖；公式花括号配对、单位与符号前后一致；未发现编造仪器型号、标准号或案例。
- 答案分布（跨 4 文件核对）：本点 01=B、02=D、04=AC；全 ky-materials 8 道单选为 A/C/B/D/C/A/D/B，A/B/C/D 各 2 题；4 道多选为 BCD、AC、ABD、BC（4 种不同组合，均 2–3 个正确项）。
- 原创性：拉伸指标、断裂韧度、XRD/SEM/TEM/DSC/BET/EDS 等题目均为自主设定的数据与选项，未发现复制公开真题、教材或培训题的明显痕迹。

## 修复与复核

无 issue，无需修复与复核。

非阻塞说明（未计为 issue）：第 02 题按题干给出的 $K_{IC}=Y\sigma\sqrt{\pi a}$ 与 $a_c$ 定义求解，$a_c=10.15\ \text{mm}$；若教学中有教材把 $a$ 定义为半裂纹长或采用不同表面裂纹模型，应以本题明确给出的公式与 $a_c$ 定义为准，答案 D 不受影响。
