# 验证记录 · 功、动能定理与机械能守恒（gext-physics-energy）

- 验证者：gext-v-ph1
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：恒力做功 $W=Fx\cos\alpha=10\times2.0\times\cos60^\circ\ \mathrm{J}=10\times2.0\times0.5\ \mathrm{J}=10\ \mathrm{J}$。独立答案：C。
- **02**：斜面光滑，物块从高 $h$ 滑下到水平面停下，重力做功 $mgh$，水平段滑动摩擦力做功 $-\mu mgx$；由动能定理 $mgh-\mu mgx=0$，得 $\mu=\dfrac{h}{x}=\dfrac{5.0}{10}=0.50$。独立答案：D。
- **03**：（1）弧形轨道光滑，$mgh=\frac12mv_1^2$，得 $v_1=\sqrt{2gh}=\sqrt{2\times10\times0.80}\ \mathrm{m/s}=4.0\ \mathrm{m/s}$。（2）水平面滑行 $x=2.0\ \mathrm{m}$ 停下，由 $-fx=0-\frac12mv_1^2$ 得 $f=\dfrac{mv_1^2}{2x}=\dfrac{1.0\times4.0^2}{2\times2.0}\ \mathrm{N}=4.0\ \mathrm{N}$。（3）滑行 $x_1=1.0\ \mathrm{m}$ 时，由 $-fx_1=\frac12mv_2^2-\frac12mv_1^2$ 得 $\frac12mv_2^2=\frac12\times1.0\times4.0^2\ \mathrm{J}-4.0\times1.0\ \mathrm{J}=8.0-4.0\ \mathrm{J}=4.0\ \mathrm{J}$，故 $v_2=\sqrt{\dfrac{2\times4.0}{1.0}}\ \mathrm{m/s}=2\sqrt2\ \mathrm{m/s}\approx2.83\ \mathrm{m/s}$。独立答案：4.0 m/s；4.0 N；2.83 m/s。
- **04**：A 错误：滑动摩擦力对单个物体可以做正功，如物块轻放在匀速运动的传送带上时，滑动摩擦力对物块做正功；B 错误：合外力为零时机械能不一定守恒，如物体在粗糙斜面上匀速下滑，动能不变而重力势能减少，机械能减少；C 正确：重力做正功时重力势能一定减少；D 正确：匀速圆周运动合外力始终垂直于速度，做功为零，动能保持不变。独立答案：CD。
- **05**：小球沿圆轨道内侧运动，通过最高点时受重力 $mg$ 与轨道弹力 $N$，$mg+N=m\dfrac{v^2}{R}$；恰好通过的最高点临界条件为 $N=0$，故 $v^2=gR$。从释放点到最高点机械能守恒：$mgh=mg\cdot2R+\frac12mv^2$，代入 $v^2=gR$ 得 $h=2R+\dfrac{R}{2}=\dfrac52R=2.5\times0.40\ \mathrm{m}=1.0\ \mathrm{m}$。独立答案：A。

## 对照结果

- `qb-v1-gext-physics-energy-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，正确代入 $W=Fx\cos60^\circ=10\ \mathrm{J}$，并说明 A（漏 $\cos60^\circ$）、B（误用 $\sin60^\circ$）、D（把 $60^\circ$ 当 $90^\circ$）的错因；力的夹角与位移条件明确，无第二正确项。
- `qb-v1-gext-physics-energy-02`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，正确由 $mgh=\mu mgx$ 得 $\mu=h/x=0.50$，并解释 A（误列 $\frac12mgh=\mu mgx$）、B（多乘 2）、C（把 $h$、$x$ 写反）的错因；斜面光滑、水平面粗糙、平滑连接、$g=10\ \mathrm{m/s^2}$ 等条件完整。
- `qb-v1-gext-physics-energy-03`：verified。参考答案给出 $v_1=4.0\ \mathrm{m/s}$、$f=4.0\ \mathrm{N}$、$v_2\approx2.83\ \mathrm{m/s}$，与独立结果一致；reference 以“参考答案：”开头并含“评分要点：”，分点 2+3+2+1=8 分，先求加速度再求摩擦力、用运动学公式求 $v_2$ 的等价方法均说明给分；解析与参考答案一致，第（3）问明确保留三位有效数字。
- `qb-v1-gext-physics-energy-04`：verified。官方答案 CD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：CD。”开头，以“物块轻放在匀速传送带上滑动摩擦力做正功”和“粗糙斜面上匀速下滑”两个反例说明 A、B 错误，C、D 正确；无第二正确项；目标组合与 workplan 的 CD 一致。
- `qb-v1-gext-physics-energy-05`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，正确写出内侧轨道最高点临界条件 $mg=mv^2/R$，再由机械能守恒求 $h=2R+\frac{v^2}{2g}=1.0\ \mathrm{m}$，并解释 B（$2R=0.80\ \mathrm{m}$，误认为最高点速度可为零）、C（误取 $v=\sqrt{2gR}$ 得 $3R=1.2\ \mathrm{m}$）、D（只取 $R$）的错因；轨道光滑、内侧运动、释放点与最低点高度关系明确，双临界（最高点临界与能量守恒）分析符合 challenge 难度。

### 元数据与格式检查

- 元数据：`id=gext-physics-energy`、`categoryId=gext-physics`、`module=力学`、`title=功、动能定理与机械能守恒` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true` 与能量综合应用定位相符；`aliases` 5 个（功和功率、动能定理、重力势能、机械能守恒定律、功能关系）合理；`scope` 覆盖恒力做功与功率、动能定理、重力势能与弹性势能、机械能守恒条件与表达式、功能关系及斜面/弧形轨道/圆轨道多过程，并明确不考变力做功微积分、恒定功率启动复杂图像和热学/电磁学能量综合；`keyPoints` 5 条可操作；`examFocus`、`avoid` 准确；`v1Links=[]`；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全正确；5 题 ID 为 `qb-v1-gext-physics-energy-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；`source=原创`、`tags` 3–4 个；选项 A–D 文本不重复，单选 1 项、多选 2 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，全部题目只涉及高中物理必修与选择性必修共通内容，未使用变力做功微积分、恒定功率启动复杂图像等超纲方法；题干与选项未出现答案或解析泄漏，做功正负、方向与有效数字无误。
- 目标与校验：独立核对答案目标 01=C、02=D、04=CD、05=A，全部与 `workplan.json` 的 PH-1 目标一致。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-kinematics,gext-physics-interactions,gext-physics-newton-laws,gext-physics-projectile,gext-physics-circular-gravity,gext-physics-energy`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）；附加只读检查未发现禁用词、图片/图表依赖、外链、选项重复或字段缺失。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、做功正负与能量转化、有效数字、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；无影响结论的疑点。
