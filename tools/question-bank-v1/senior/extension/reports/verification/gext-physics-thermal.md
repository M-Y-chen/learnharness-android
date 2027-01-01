# 验证记录 · 分子动理论、气体定律与热力学定律（gext-physics-thermal）

- 验证者：gext-v-ph2
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：A 对：布朗运动是悬浮在液体（或气体）中的固体微粒的无规则运动，由液体（或气体）分子对微粒的不平衡碰撞引起，间接反映液体分子的无规则运动；B 错：布朗运动是固体微粒的运动，不是液体分子运动本身；C 错：分子间距离增大时，引力和斥力都减小（斥力减小得更快）；D 错：温度是分子平均动能的标志，温度升高时并非每个分子的动能都增大。独立答案：A。
- **02**：等温压缩过程 $T_2=T_1=300\ \mathrm{K}$，由玻意耳定律 $p_1V_1=p_2V_2$，$p_2=\frac{1.0\times10^5\times3.0}{1.0}=3.0\times10^5\ \mathrm{Pa}$；等容升温过程 $V_3=V_2=1.0\ \mathrm{L}$，由查理定律 $\frac{p_2}{T_2}=\frac{p_3}{T_3}$，$p_3=3.0\times10^5\times\frac{400}{300}=4.0\times10^5\ \mathrm{Pa}$。独立答案：B。
- **03**：（1）活塞缓慢上升为等压过程，对活塞有 $pS=p_0S+mg$，$p=1.0\times10^5+\frac{2.0\times10}{20\times10^{-4}}=1.0\times10^5+1.0\times10^4=1.1\times10^5\ \mathrm{Pa}$；$\Delta V=Sh=20\times10^{-4}\times0.10=2.0\times10^{-4}\ \mathrm{m^3}$，$V_2=2.0\times10^{-3}+2.0\times10^{-4}=2.2\times10^{-3}\ \mathrm{m^3}$，由 $\frac{V_1}{T_1}=\frac{V_2}{T_2}$ 得 $T_2=300\times\frac{2.2}{2.0}=330\ \mathrm{K}$。（2）$W=p\Delta V=1.1\times10^5\times2.0\times10^{-4}=22\ \mathrm{J}$。（3）$\Delta U=2.0\times(330-300)=60\ \mathrm{J}$，由 $\Delta U=Q-W$ 得 $Q=60+22=82\ \mathrm{J}$。独立答案：$330\ \mathrm{K}$；$22\ \mathrm{J}$；$82\ \mathrm{J}$。
- **04**：A 对：一定质量理想气体等压膨胀，由 $\frac VT=$ 常量知温度升高；B 对：理想气体等温压缩 $\Delta U=0$，外界对气体做正功，气体放出的热量等于外界做的功；C 错：热量不能**自发**地从低温物体传到高温物体，在外界做功时可以从低温物体传到高温物体（如制冷机）；D 对：物体内能增加时温度不一定升高，如晶体熔化吸热、内能增加而温度不变。独立答案：ABD。
- **05**：A→B 等容：$V_B=V_A=2.0\times10^{-3}\ \mathrm{m^3}$，由 $\frac{p_A}{T_A}=\frac{p_B}{T_B}$ 得 $T_B=300\times\frac{2.0}{1.0}=600\ \mathrm{K}$；B→C 等压：$p_C=p_B=2.0\times10^5\ \mathrm{Pa}$，由 $\frac{V_B}{T_B}=\frac{V_C}{T_C}$ 得 $T_C=600\times\frac{3.0}{2.0}=900\ \mathrm{K}$。由 $U\propto T$ 及 $U_A=300\ \mathrm{J}$、$T_A=300\ \mathrm{K}$ 得 $U=1.0T$，故 $U_B=600\ \mathrm{J}$、$U_C=900\ \mathrm{J}$。A→B 不做功（$W_{AB}=0$）；B→C 气体对外做功 $W_{BC}=p_B(V_C-V_B)=2.0\times10^5\times1.0\times10^{-3}=200\ \mathrm{J}$。总内能变化 $\Delta U=900-300=600\ \mathrm{J}$，由热力学第一定律 $Q=\Delta U+W=600+200=800\ \mathrm{J}$。数据自洽性复核：A、B、C 三态的 $\frac{pV}{T}$ 均为 $\frac23\ \mathrm{J/K}$，且三态均有 $\frac{U}{pV}=\frac32$，与单原子理想气体 $U=\frac32pV$ 的模型一致，题给“理想化数据”无矛盾。独立答案：C（800 J）。

## 对照结果

- `qb-v1-gext-physics-thermal-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，正确说明布朗运动是固体微粒的运动并间接反映分子无规则运动，B（把布朗运动当作液体分子运动）、C（分子力随距离增大而减小）、D（温度是平均动能标志而非每个分子）的错因均正确；四项互斥，无第二正确项，基础难度合适。
- `qb-v1-gext-physics-thermal-02`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，正确分步使用玻意耳定律和查理定律，中间压强 $3.0\times10^5\ \mathrm{Pa}$ 与最终压强 $4.0\times10^5\ \mathrm{Pa}$ 无误；A（只完成等温压缩）、C（温度比倒置得 $2.25\times10^5\ \mathrm{Pa}$）、D（漏体积变化得约 $1.33\times10^5\ \mathrm{Pa}$）的错因和数值均对应；体积单位换算一致，无第二正确项。
- `qb-v1-gext-physics-thermal-03`：verified。参考答案 $T_2=330\ \mathrm{K}$、$W=22\ \mathrm{J}$、$Q=82\ \mathrm{J}$，与独立结果一致；reference 以“参考答案：”开头并含“评分要点：”，分点 2+2+2+2=8 分，明确 $\Delta U=Q+W_{外}$（$W_{外}=-22\ \mathrm{J}$）等价写法同样给分；活塞质量、横截面积、无摩擦不漏气、大气压、缓慢加热、$g=10\ \mathrm{m/s^2}$ 等条件充分；$20\ \mathrm{cm^2}$ 到 $\mathrm{m^2}$ 的换算、气体对外做功的正负号、内能增量与吸热的符号均正确，评分可操作。
- `qb-v1-gext-physics-thermal-04`：verified。官方答案 ABD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：ABD。”开头，A（等压膨胀温度升高）、B（等温压缩 $\Delta U=0$，放热等于外界做功）、D（晶体熔化时内能增加而温度不变）正确，C 因缺少“自发”限定而错误，并用制冷机说明外界做功时热量可从低温传到高温；C 项错误原因与热力学第二定律表述一致，无第二正确项；目标组合 ABD 与 workplan 一致。
- `qb-v1-gext-physics-thermal-05`：verified。官方答案 C（800 J），与独立答案一致；解析以“正确答案：C。”开头，正确求出 $T_B=600\ \mathrm{K}$、$T_C=900\ \mathrm{K}$、$U_B=600\ \mathrm{J}$、$U_C=900\ \mathrm{J}$，分过程求 $Q_{AB}=300\ \mathrm{J}$、$Q_{BC}=500\ \mathrm{J}$ 并求和；A（200 J，总功）、B（500 J，仅 B→C 吸热）、D（600 J，总内能增量）的来源准确；三态 $pV/T$ 一致、$U/pV=3/2$ 与单原子理想气体一致，热学理想化数据自洽；多过程综合与热力学第一定律应用符合挑战难度。

### 元数据与格式检查

- 元数据：`id=gext-physics-thermal`、`categoryId=gext-physics`、`module=热学`、`title=分子动理论、气体定律与热力学定律` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true` 与本题组以分子动理论、气体实验定律、热力学第一/第二定律基础应用为主的定位相符；`aliases` 5 个（分子动理论、布朗运动、理想气体状态方程、热力学第一定律、热力学第二定律）覆盖检索词；`v1Links=[]` 符合无对应种子点的实际；`scope` 覆盖分子动理论、布朗运动与扩散、分子力与内能、理想气体状态参量与实验定律、状态方程、热力学第一定律与能量守恒、热力学第二定律方向性、汽缸活塞综合分析，并明确不考速率分布定量统计、熵的定量计算和真实气体方程；`keyPoints` 6 条可操作；`examFocus`、`avoid` 与题目边界一致（汽缸题已给活塞质量、面积、无摩擦、大气压；温度均用 K）；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`categoryId=gext-physics`、`categoryTitle=物理`、`pointId=gext-physics-thermal`、`topic=分子动理论、气体定律与热力学定律`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-thermal-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题 `source=原创`、`tags` 各 4 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 3 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，均只涉及高中物理热学共通内容，未使用熵的定量计算、真实气体方程或制冷循环定量分析；C 项仅对热力学第二定律作定性辨析，不超纲；题干与选项无答案泄漏，温度单位、压强单位、体积单位、功与热量的符号及有效数字无误；无图片、外链、代码块或禁用占位词。
- 目标与校验：独立核对答案目标 01=A、02=B、04=ABD、05=C，全部与 `workplan.json` 的 PH-2 目标一致，且 01/02/05 正确字母互不相同。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-momentum,gext-physics-vibration-wave,gext-physics-thermal,gext-physics-electrostatics,gext-physics-circuits,gext-physics-magnetic-field`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、气体过程与热力学第一定律符号、03 题评分要点、05 题理想化数据自洽性、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；未发现影响结论的疑点。
