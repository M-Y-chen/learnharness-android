# 验证记录 · 物理化学（ky-materials-physical-chemistry）

- 验证者：kw-politics（未参与 ky-materials 任何知识点的写作）
- 日期：2027-01-01
- pointId：`ky-materials-physical-chemistry`
- 被验证文件：`bank/points/ky-materials-physical-chemistry.json`（4 题；SHA-256：`090b28e8490529be1502960dec2aa9cfd47e36f6328a15927bd8d76ddb578ff8`）
- 结论：通过（4/4 verified，0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**C**。恒温恒压、非体积功为零时，封闭系统过程自发性判据为 $\Delta G<0$；$\Delta G=0$ 平衡、$\Delta G>0$ 非自发。A 错：焓是状态函数但绝对值不可确定；B 错：吸热过程若熵增足够大仍可自发（如冰熔化）；D 错：可逆过程系统熵变不一定为零，只有总熵变（系统+环境）为零，可逆绝热过程系统熵变才为零。
- `-02`：**A**。对 $\mathrm{Cu^{2+}+2e^-\rightarrow Cu}$，$E=E^\circ+\frac{0.0592}{2}\log a(\mathrm{Cu^{2+}})$；$a=0.010$，$\log a=-2$，$E=0.34+\frac{0.0592}{2}\times(-2)=0.2808\ \text{V}\approx0.281\ \text{V}$。
- `-03`（简答）：（1）一级反应 $t_{1/2}=\ln2/k_1=0.6931/(2.0\times10^{-3})\approx346.6\ \text{min}$（约 $3.47\times10^2\ \text{min}$），与初始浓度无关。（2）$c=c_0e^{-k_1t}=0.100\times e^{-2.0\times10^{-3}\times500}=0.100\times e^{-1}\approx0.0368\ \text{mol/L}$。（3）由 $\ln(k_2/k_1)=\frac{E_a}{R}\left(\frac{1}{T_1}-\frac{1}{T_2}\right)$，$T_1=298.15\ \text{K}$、$T_2=313.15\ \text{K}$、$k_2/k_1=10$，得 $E_a=\frac{8.314\ln10}{1/298.15-1/313.15}\approx1.19\times10^5\ \text{J/mol}=119\ \text{kJ/mol}$。升温使速率常数 $k$ 增大（本范围约增大为 10 倍），反应加快；按题设指前因子和活化能在该温度范围内不变，$E_a$ 近似不随温度变化，并非升温使 $E_a$ 增大。
- `-04`：**A、B、D**。A 恒温恒压无非体积功时 $\Delta G<0$ 自发、$\Delta G>0$ 非自发；B 单组分 $f=3-P$，水三相点 $P=3$、$f=0$；D 可逆电池 $\Delta G=-nFE$，标准态 $\Delta G^\circ=-nFE^\circ$。C 错：表面张力是强度性质，一定温度下纯液体表面张力不随表面积增大而增大；加入表面活性剂通常显著降低水的表面张力，而非升高。

## 对照结果

- `qb-v1-ky-materials-physical-chemistry-01`：**verified**。独立答案 C，与 `answer` 一致，为唯一正确项。解析准确限定“恒温恒压、非体积功为零、封闭系统”的判据条件，并正确区分系统熵变与总熵变（可逆过程总熵变为零、系统熵变不一定为零）；A（焓绝对值）、B（吸热过程自发性）、D（可逆过程系统熵变）错因明确。表述已收紧，无歧义。
- `qb-v1-ky-materials-physical-chemistry-02`：**verified**。独立答案 A，与 `answer` 一致。解析正确使用能斯特方程（$n=2$、固体 Cu 活度取 1、$\log a=-2$），算得 0.2808 V≈0.281 V；B（仅标准态 0.340 V）、C（符号取反 0.399 V）、D（能斯特项错误加倍 0.222 V）错因准确。条件、近似值与单位充分。
- `qb-v1-ky-materials-physical-chemistry-03`：**verified**。独立计算的半衰期 346.6 min、500 min 后浓度 0.0368 mol/L、活化能约 119 kJ/mol 与参考答案一致；热力学温度换算、阿伦尼乌斯公式的温差项形式正确。对温度影响的说明符合题设“$A$ 与 $E_a$ 在该温度范围内不随温度变化”的约定：升温主要增大速率常数，而非增大 $E_a$。评分要点分点、含部分分与等价表述，可操作（未设数字分值，范围卡与共享规范未强制数字分值，不计为 issue）。
- `qb-v1-ky-materials-physical-chemistry-04`：**verified**。独立答案 A、B、D，与 `answer` 一致，正确项完整。A 的自发性判据条件、B 的单组分相律与三相点自由度、D 的电池电动势与吉布斯自由能关系均准确；C 把表面张力当作随面积增大的量并称表面活性剂升高表面张力，两处均错误，解析已明确指出。无漏选、多选。
- 稳定性与范围核对：热力学判据、能斯特方程、一级反应半衰期与积分速率方程、阿伦尼乌斯活化能、相律、表面张力、电池电动势均为物理化学稳定核心内容；未考统计热力学推导、量子化学、复杂电化学器件或冷门公式；未依赖图表查数。题干给出温度、速率常数、浓度、电势、$R$ 与 $2.303RT/F$ 近似值，条件充分；未发现编造数据、文献或案例。

## 格式与范围检查

- 结构：共 4 题，ID 为 `qb-v1-ky-materials-physical-chemistry-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge；顶层字段精确为 schemaVersion=1、bankVersion=v1-kaoyan、stageId=university、clusterId=ky-materials、clusterTitle=材料与化学（材料科学基础、物理化学、有机与无机分析化学）、pointId=ky-materials-physical-chemistry、topic=物理化学、generatedAt=2027-01-01、questions；source 均为“原创”；tags 分别 4、4、5、4 个。
- 选择题：01/02/04 选项均为 A–D 四项、文本不重复、无“以上都对/以上都不对/A 和 B 都对”等组合项；单选 01=C、02=A 各 1 个正确项；04 题干含“（多选）”、answer=ABD（3 个，符合 2–3 个）；三道选择题 reference 均为空字符串；解析均以“正确答案：X。”开头，且与 answer 一致。
- 简答：03 的 options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”“等价表述：”；解析说明主要思路与常见错误，与参考答案一致。
- 内容与安全：bank 全文无 `$` 奇偶问题（逐字段核对均成对）、无 `§`、lh-question、代码围栏、TODO/待补充、外链、图片、品牌或真实个人信息；无“如图/见图/图示”依赖；公式花括号配对、单位与符号前后一致；未发现编造数据、文献或案例。
- 答案分布（跨 4 文件核对）：本点 01=C、02=A、04=ABD；全 ky-materials 8 道单选为 A/C/B/D/C/A/D/B，A/B/C/D 各 2 题；4 道多选为 BCD、AC、ABD、BC（4 种不同组合，均 2–3 个正确项）。
- 原创性：热力学判据、能斯特电极、一级反应/阿伦尼乌斯、相律与表面张力等均为自主设问，数据自设，未发现复制公开真题、教材或培训题的明显痕迹。

## 修复与复核

无 issue，无需修复与复核。
