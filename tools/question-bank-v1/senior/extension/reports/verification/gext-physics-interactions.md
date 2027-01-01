# 验证记录 · 相互作用与共点力平衡（gext-physics-interactions）

- 验证者：gext-v-ph1
- 日期：2027-01-01
- 结论：通过（5 题均 verified）

## 独立求解摘要

（先只读题干与选项，遮住 answer、reference、explanation 独立求解，完成后再与官方答案、参考答案和解析对照。）

- **01**：弹簧伸长量 $x=12.0\ \mathrm{cm}-10.0\ \mathrm{cm}=2.0\ \mathrm{cm}=0.020\ \mathrm{m}$。钩码静止时弹簧弹力大小等于钩码重力 $F=2.0\ \mathrm{N}$，由胡克定律 $k=\dfrac{F}{x}=\dfrac{2.0}{0.020}\ \mathrm{N/m}=100\ \mathrm{N/m}$。独立答案：C。
- **02**：物块匀速运动，合力为零。竖直方向 $N+F\sin37^\circ=mg$，得 $N=3.0\times10\ \mathrm{N}-10\times0.6\ \mathrm{N}=24\ \mathrm{N}$；水平方向 $f=F\cos37^\circ=10\times0.8\ \mathrm{N}=8.0\ \mathrm{N}$；由 $f=\mu N$ 得 $\mu=\dfrac{8.0}{24}=\dfrac13\approx0.33$。独立答案：D。
- **03**：（1）对重物，$T_{OC}=mg=2.0\times10\ \mathrm{N}=20\ \mathrm{N}$。（2）对结点 O 正交分解：竖直方向 $T_{OB}\cos37^\circ=T_{OC}$，得 $T_{OB}=\dfrac{20}{0.8}\ \mathrm{N}=25\ \mathrm{N}$。（3）水平方向 $T_{OA}=T_{OB}\sin37^\circ=25\times0.6\ \mathrm{N}=15\ \mathrm{N}$。独立答案：20 N、25 N、15 N。
- **04**：A 正确：滑动摩擦力方向与物体相对运动方向相反；B 错误：静止物体也可能受滑动摩擦力，例如物块在静止长木板上滑动时，木板静止但受到物块施加的滑动摩擦力；C 正确：静摩擦力大小可在零与最大静摩擦力之间变化；D 正确：由 $f=\mu N$，动摩擦因数一定时滑动摩擦力与正压力成正比。独立答案：ACD。
- **05**：重力沿斜面向下的分力 $mg\sin37^\circ=2.0\times10\times0.6\ \mathrm{N}=12\ \mathrm{N}$；垂直斜面的分力即支持力 $N=mg\cos37^\circ=2.0\times10\times0.8\ \mathrm{N}=16\ \mathrm{N}$；最大静摩擦力 $f_{\max}=\mu N=0.50\times16\ \mathrm{N}=8.0\ \mathrm{N}$。推力最小时物块有下滑趋势，静摩擦力沿斜面向上：$F_{\min}+f_{\max}=12\ \mathrm{N}$，得 $F_{\min}=4.0\ \mathrm{N}$；推力最大时物块有上滑趋势，静摩擦力沿斜面向下：$F_{\max}=12+8.0\ \mathrm{N}=20\ \mathrm{N}$。故 $4.0\ \mathrm{N}\le F\le20\ \mathrm{N}$。独立答案：A。

## 对照结果

- `qb-v1-gext-physics-interactions-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，正确换算形变量 0.020 m，并说明 A（误取 4.0 cm）、B（误用原长 10.0 cm）、D（误取 1.0 cm）的错因；轻质弹簧、弹性限度内、静止等条件充分，无第二正确项。
- `qb-v1-gext-physics-interactions-02`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，正确列出 $N=24\ \mathrm{N}$、$f=8.0\ \mathrm{N}$、$\mu=1/3\approx0.33$，并解释 A（误用 $\sin37^\circ$）、B（漏掉拉力的竖直分力）、C（误取 $f=F$）的错因；取 $g=10\ \mathrm{m/s^2}$ 与三角函数值已给定，条件完整。
- `qb-v1-gext-physics-interactions-03`：verified。参考答案给出 $T_{OC}=20\ \mathrm{N}$、$T_{OB}=25\ \mathrm{N}$、$T_{OA}=15\ \mathrm{N}$，与独立结果一致；明确取结点 O 为研究对象及三力方向，竖直、水平两个平衡方程正确，等价方法（$T_{OA}=mg\tan37^\circ$、$T_{OB}=mg/\cos37^\circ$）亦说明给分。reference 以“参考答案：”开头、含“评分要点：”，分点 2+2+2+2=8 分，扣分口径可操作；几何关系（OA 水平、OB 与竖直成 $37^\circ$、OC 竖直）文字描述完整。
- `qb-v1-gext-physics-interactions-04`：verified。官方答案 ACD，与独立答案一致；题干明确标注“（多选）”，解析以“正确答案：ACD。”开头，说明 A、C、D 正确，并以静止木板受滑动摩擦力的实例说明 B 错误；各选项表述无歧义，无第二正确项；目标组合与 workplan 的 ACD 一致。
- `qb-v1-gext-physics-interactions-05`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，正确计算重力分力 12 N、最大静摩擦力 8.0 N，并分别讨论下滑与上滑两种临界，得到 $4.0\ \mathrm{N}\le F\le20\ \mathrm{N}$，同时解释 B、C、D 的错因；题干已给 $\mu$、最大静摩擦力等于滑动摩擦力及推力方向，条件充分；双临界、双方向的综合分析符合 challenge 难度。

### 元数据与格式检查

- 元数据：`id=gext-physics-interactions`、`categoryId=gext-physics`、`module=力学`、`title=相互作用与共点力平衡` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true` 与核心基础点定位相符；`aliases` 5 个（重力与弹力、摩擦力、力的合成与分解、共点力平衡、动态平衡）合理；`scope` 覆盖重力、弹力、摩擦力、胡克定律、合成与分解、共点力平衡、正交分解、静摩擦与最大静摩擦、斜面与轻绳结点模型，且明确不考力矩和空间力系；`keyPoints` 5 条与题目对应；`examFocus`、`avoid` 准确；`v1Links=["senior-physics-newton-second"]` 经比对 `_shared/reference/seed_catalog-v3.json` 确为真实 senior v1 ID；无 TODO、占位符、外链或图片依赖。
- 题库：顶层字段齐全正确；5 题 ID 为 `qb-v1-gext-physics-interactions-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge 合规；`source=原创`、`tags` 3–4 个；选项 A–D 文本不重复，单选 1 项、多选 3 项且按字母顺序；03 题 `options=[]`、`answer=[]`、`reference` 非空；选择题解析均以“正确答案：X。”开头并与答案一致。
- 内容边界：逐题核查，全部题目只涉及高中物理必修与选择性必修共通内容，未使用力矩平衡、空间力系等超纲方法；题干与选项未出现答案或解析泄漏，力的方向、正负号与单位无误。
- 目标与校验：独立核对答案目标 01=C、02=D、04=ACD、05=A，全部与 `workplan.json` 的 PH-1 目标一致。运行 `node extension/tools/validate-extension.mjs --only=gext-physics-kinematics,gext-physics-interactions,gext-physics-newton-laws,gext-physics-projectile,gext-physics-circular-gravity,gext-physics-energy`，结果 PASS（0 error，0 warning；6/6 知识点、30 题）；附加只读检查未发现禁用词、图片/图表依赖、外链、选项重复或字段缺失。

## 修复与复核

无需修复。已逐题复核独立求解、官方答案与解析一致性、干扰项错因、受力方向与单位、03 题评分要点、难度、元数据与格式；5 题均 verified，本题点通过。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断，未发现抄录或外部依赖痕迹；无影响结论的疑点。
