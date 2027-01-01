# 验证记录 · 运动的描述与匀变速直线运动（gext-physics-kinematics）

- 验证者：gext-v-ph1
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：A 项正确：研究跳水翻转动作需要关注身体各部分的转动和姿态差异，不能把运动员看成质点；B 项错误：地球直径远小于公转轨道半径，研究地球绕太阳公转周期时可以看成质点；C 项错误：参考系可以任意选取；D 项错误：运动具有相对性，同一物体相对不同参考系的运动情况一般不同。独立答案：A。
- **02**：取初速度方向为正方向，由 $x=v_0t+\frac12at^2$ 得 $15=2.0t+\frac12\times2.0t^2$，整理为 $t^2+2t-15=0$，解得 $t=3.0\ \mathrm{s}$（$t=-5.0\ \mathrm{s}$ 舍去）。初速度与加速度同向，速度始终为正，位移大小单调增大，故该根唯一。独立答案：B。
- **03**：（1）反应时间内的匀速位移 $x_1=v_0t_0=20\times0.5\ \mathrm{m}=10\ \mathrm{m}$；（2）刹车末速度为零，$x_2=\dfrac{v_0^2}{2a}=\dfrac{20^2}{2\times5.0}\ \mathrm{m}=40\ \mathrm{m}$；（3）从发现障碍物到停下的总位移 $x_1+x_2=50\ \mathrm{m}>30\ \mathrm{m}$；等价地，刹车开始时剩余距离 $30-10=20\ \mathrm{m}<40\ \mathrm{m}$。故汽车不能在障碍物前停下，会与障碍物相撞。独立答案：10 m、40 m、不能。
- **04**：A 正确：加速度描述速度变化的快慢，速度变化越快，加速度越大；B 正确：匀减速直线运动中加速度方向与速度方向相反；C 错误：加速度为零时物体可能静止，也可能做匀速直线运动；D 错误：当加速度方向与速度方向相同时，加速度逐渐减小只表示速度增大得越来越慢，速度仍在增大。独立答案：AB。
- **05**：甲、乙位移分别为 $x_甲=v_1t=10t$、$x_乙=x_0+\frac12at^2=16+t^2$。追上时 $10t=16+t^2$，即 $t^2-10t+16=0$，解得 $t=2.0\ \mathrm{s}$ 或 $t=8.0\ \mathrm{s}$。第一次追上为 $t=2.0\ \mathrm{s}$，此时 $v_乙=at=4.0\ \mathrm{m/s}$；$t=8.0\ \mathrm{s}$ 是甲车超越后乙车再次追上甲车的时刻，此时 $v_乙=16\ \mathrm{m/s}$；$t=5.0\ \mathrm{s}$ 时两车速度相等、均为 $10\ \mathrm{m/s}$，间距最大而非相遇。独立答案：C（2.0 s，4.0 m/s）。

## 对照结果

- `qb-v1-gext-physics-kinematics-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，逐项说明 B、C、D 错因；四个选项互斥，无第二正确项；难度 basic 合适。
- `qb-v1-gext-physics-kinematics-02`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，给出正方向规定和 $t^2+2t-15=0$ 的求解，并解释 C（忽略初速度得 $\sqrt{15}\approx3.9\ \mathrm{s}$）、A（代入得 8.0 m）、D（代入得 35 m）的来源；单位、有效数字和方向条件完整，无歧义。
- `qb-v1-gext-physics-kinematics-03`：verified。参考答案给出 $x_1=10\ \mathrm{m}$、$x_2=40\ \mathrm{m}$、总位移 50 m 并与 30 m 比较，结论为不能停下、会相撞；同时给出“40 m 与剩余 20 m 比较”的等价判断。reference 以“参考答案：”开头并含“评分要点：”，分点 2+2+2+2=8 分，等价方法给分与只写结论不得分等规则可操作；解析与参考答案一致，未引入题外知识。
- `qb-v1-gext-physics-kinematics-04`：verified。官方答案 AB，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：AB。”开头，说明 A、B 正确及 C、D 错因；C、D 均确实错误，无第二正确项；目标组合与 workplan 的 AB 一致。
- `qb-v1-gext-physics-kinematics-05`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，说明两个正根取舍，并逐一解释 A（第二次相遇）、B（共速时最大间距）、D（速度 8.0 m/s 算错）；“第一次追上”与“再次相遇”的区分清楚，追及临界分析正确；作为多步追及相遇题难度符合 challenge。

### 元数据与格式检查

- 元数据：`id=gext-physics-kinematics`、`categoryId=gext-physics`、`module=力学`、`title=运动的描述与匀变速直线运动` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true` 与高考高频基础点定位相符；`aliases` 5 个（质点与参考系、位移与路程、速度与加速度、匀变速直线运动规律、追及相遇问题）覆盖检索词；`scope` 覆盖质点与参考系、位移/路程、速度/速率、加速度、匀变速公式、自由落体、运动图像与追及相遇；`keyPoints` 5 条可直接用于出题与评分；`examFocus`、`avoid` 与题目边界一致；`v1Links=[]`；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全且 `pointId`、`topic=运动的描述与匀变速直线运动`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-physics-kinematics-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；各题字段齐全、`source=原创`、`tags` 3–4 个；选项恰为 A–D 且文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，全部题目只涉及高中物理必修与选择性必修共通内容，未使用微积分、非惯性系、力矩平衡等超纲方法；题干与选项未出现答案或解析泄漏，正方向、单位与有效数字无误。
- 目标与校验：独立核对答案目标 01=A、02=B、04=AB、05=C，全部与 `workplan.json` 的 PH-1 目标一致。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-kinematics,gext-physics-interactions,gext-physics-newton-laws,gext-physics-projectile,gext-physics-circular-gravity,gext-physics-energy`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）；附加只读检查未发现禁用词、图片/图表依赖、外链、选项重复或字段缺失。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、正方向与单位、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；无影响结论的疑点。
