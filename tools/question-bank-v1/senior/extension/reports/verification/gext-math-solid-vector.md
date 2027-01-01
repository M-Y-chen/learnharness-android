# 验证记录 · 空间向量与立体几何（gext-math-solid-vector）

- 验证者：gext-v-ma2
- 日期：2027-01-01
- 知识点：`gext-math-solid-vector`（模块：立体几何；分类：gext-math）
- 结论：通过（5/5 题 verified；05 二面角符号复核为负值、选 A；含 1 条非阻塞性文字备注）

## 独立求解摘要

盲解方法：先只读导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键推导后再对照官方内容。

- **01（single/basic）**：$\vec a\cdot\vec b=1\times2+2m+(-1)\times1=2m+1=0$，故 $m=-\frac12$。独立答案：**C**。
- **02（single/standard）**：设线面角为 $\theta$，则 $\sin\theta=\frac{|\vec u\cdot\vec n|}{|\vec u||\vec n|}=\frac{|1+1+2|}{\sqrt3\cdot\sqrt6}=\frac4{\sqrt{18}}=\frac{2\sqrt2}{3}$。独立答案：**D**。（$\vec u$ 与 $\vec n$ 的夹角 $\varphi$ 满足 $\cos\varphi=\frac{2\sqrt2}{3}$、$\sin\varphi=\frac13$，线面角与 $\varphi$ 互余，故 $\sin\theta=|\cos\varphi|$。）
- **03（short/standard）**：以 $A$ 为原点建系，$A(0,0,0)$、$B(2,0,0)$、$D(0,2,0)$、$A_1(0,0,2)$、$C_1(2,2,2)$。（1）$\overrightarrow{AC_1}=(2,2,2)$，$\overrightarrow{A_1B}=(2,0,-2)$，$\overrightarrow{A_1D}=(0,2,-2)$，故 $\overrightarrow{AC_1}\cdot\overrightarrow{A_1B}=4+0-4=0$、$\overrightarrow{AC_1}\cdot\overrightarrow{A_1D}=0+4-4=0$，即 $AC_1\perp A_1B$、$AC_1\perp A_1D$；又 $A_1B\cap A_1D=A_1$，两线均在平面 $A_1BD$ 内，所以 $AC_1\perp$ 平面 $A_1BD$。（2）设平面 $A_1BD$ 的法向量 $\vec n=(x,y,z)$，由 $\vec n\cdot\overrightarrow{A_1B}=2x-2z=0$、$\vec n\cdot\overrightarrow{A_1D}=2y-2z=0$，取 $\vec n=(1,1,1)$；$\overrightarrow{A_1C_1}=(2,2,0)$，故点 $C_1$ 到平面 $A_1BD$ 的距离 $d=\frac{|\overrightarrow{A_1C_1}\cdot\vec n|}{|\vec n|}=\frac{4}{\sqrt3}=\frac{4\sqrt3}{3}$；也可由平面 $x+y+z=2$ 与 $C_1(2,2,2)$ 直接得 $d=\frac{|2+2+2-2|}{\sqrt3}=\frac{4\sqrt3}{3}$。独立答案：**（1）证明成立；（2）$\frac{4\sqrt3}{3}$**。
- **04（multi/standard）**：A 错误：取 $\vec a=-\vec b\ne\vec 0$，则 $\vec a\cdot\vec b=-|\vec a|^2<0$，但夹角为 $\pi$（平角），不是钝角。B 正确：$\vec a\cdot\vec b=1$，$|\vec a|=|\vec b|=\sqrt2$，$\cos\langle\vec a,\vec b\rangle=\frac1{\sqrt2\cdot\sqrt2}=\frac12$。C 正确：$\vec u=(2,2,2)=2(1,1,1)=2\vec n$，方向向量与法向量平行，故 $l\perp\alpha$。D 正确：$d=\frac{|\overrightarrow{AP}\cdot\vec n|}{|\vec n|}=\frac{|1\times1+2\times2+2\times2|}{\sqrt{1+4+4}}=\frac93=3$。独立答案：**BCD**。
- **05（single/challenge）**：取 $D(0,0,0)$、$A(2,0,0)$、$B(2,2,0)$、$C(0,2,0)$、$P(0,0,2)$（满足正方形底面与 $PD\perp$ 底面），$E$ 为 $PC$ 中点，故 $E(0,1,1)$。平面 $ABD$ 即 $z=0$，法向量 $\vec n_2=(0,0,1)$；平面 $EBD$ 中 $\overrightarrow{DE}=(0,1,1)$、$\overrightarrow{DB}=(2,2,0)$，设其法向量 $\vec n_1=(x,y,z)$，由 $y+z=0$、$2x+2y=0$ 取 $\vec n_1=(1,-1,1)$，则 $|\cos\langle\vec n_1,\vec n_2\rangle|=\frac1{\sqrt3}=\frac{\sqrt3}{3}$。**符号判断（writer 提示专项）**：在垂直于棱 $BD$ 的截面内，从 $D$ 出发，底面 $ABD$ 内指向 $A$ 的射线方向为 $\vec u_A=(1,-1,0)$（因 $\overrightarrow{DA}=(2,0,0)$ 减去在 $\overrightarrow{DB}$ 方向上的投影 $(1,1,0)$ 得 $(1,-1,0)$）；平面 $EBD$ 内指向 $E$ 的射线方向为 $\vec u_E=(-1,1,2)$（$\overrightarrow{DE}=(0,1,1)$ 减去投影 $(\frac12,\frac12,0)$ 得 $(-\frac12,\frac12,1)$，同向放大）。$\cos\langle\vec u_A,\vec u_E\rangle=\frac{-1-1+0}{\sqrt2\cdot\sqrt6}=\frac{-2}{2\sqrt3}=-\frac{\sqrt3}{3}<0$，夹角约 $125.26^\circ$，为钝角。也可由 $E$ 在底面的射影 $F(0,1,0)$（$CD$ 中点）与 $A(2,0,0)$ 位于直线 $BD$（$y=x$）两侧，判断二面角为钝角。故二面角 $E-BD-A$ 的余弦值为 $-\frac{\sqrt3}{3}$。独立答案：**A**。

## 对照结果

- `qb-v1-gext-math-solid-vector-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，由 $\vec a\cdot\vec b=2+2m-1=1+2m=0$ 得 $m=-\frac12$；A 项符号错误；B、D 两项错因的措辞见文末非阻塞备注。答案唯一，无第二正确项。
- `qb-v1-gext-math-solid-vector-02`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，用 $\sin\theta=\frac{|\vec u\cdot\vec n|}{|\vec u||\vec n|}=\frac4{\sqrt{18}}=\frac{2\sqrt2}{3}$，并说明线面角与方向向量、法向量夹角互余；A（误用夹角正弦 $\sin\varphi=\frac13$）、B、C（模长或数量积错误）的说明与选项可对应，A 项是主要干扰项。无第二正确项。
- `qb-v1-gext-math-solid-vector-03`：verified。参考答案（1）证明、（2）$\frac{4\sqrt3}{3}$ 与独立答案一致；坐标、向量、两个数量积为零、$A_1B\cap A_1D=A_1$ 且两线在平面内、法向量 $(1,1,1)$、距离公式等关键步骤完整。评分要点①2＋②2＋③1＋④2＋⑤3＝10 分，并说明“用等体积法正确求得同样给分”，可操作。解析“思路/易错点”与参考答案一致。
- `qb-v1-gext-math-solid-vector-04`：verified。官方答案 BCD，与独立答案一致；解析以“正确答案：BCD。”开头，A 用反向共线向量夹角为 $\pi$ 的反例，B 用数量积与模长求余弦，C 由 $\vec u=2\vec n$ 得线面垂直，D 用点到平面距离公式得 $3$；四项判断准确。题干有“（多选）”，3 项按字母顺序，无第二正确项。
- `qb-v1-gext-math-solid-vector-05`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，建系后求得 $\vec n_1=(1,-1,1)$、$\vec n_2=(0,0,1)$，并指出 $E$ 的射影 $F$ 与 $A$ 位于 $BD$ 两侧，从而二面角为钝角、余弦为 $-\frac{\sqrt3}{3}$。**二面角符号专项复核**：法向量绝对值只给出 $\frac{\sqrt3}{3}$，方向由截面射线（$A$ 侧 $(1,-1,0)$ 与 $E$ 侧 $(-1,1,2)$ 的数量积为负）或射影两侧判定，均为钝角，故负号正确，选 A；B 是忽略钝角符号的错项，C、D 的 $\frac{\sqrt6}{3}$ 由法向量或模长错误产生。challenge 难度来自建系、法向量、锐钝角判断的综合，定位合适。

### 元数据、范围与格式

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“立体几何”，分类 `gext-math`）；`level=advanced`、`recommended=true` 与空间向量法求角、距离的综合定位相符（作为高频核心点标 true 可接受）；`aliases` 6 个、`keyPoints` 5 条；`scope` 所列空间向量坐标运算、数量积、共线与垂直判断、法向量、线面角、二面角（含锐钝判断）、点到平面距离均有题目对应（01、02、03、04、05）；`examFocus`、`avoid` 准确；`v1Links=[]`；无 TODO、占位、外链、图片或禁用词。
- 覆盖度备注（非阻塞）：`scope/keyPoints` 中“异面直线所成角”“共面判断”“简单探索性问题”未单独设题；01、04 考坐标与共线/垂直，02 考线面角，03、04 D 考查点到平面距离，05 考二面角，属 5 题容量下的正常抽样，不构成范围冲突或超纲。题目未使用叉积、混合积，未设置复杂截面探索，二面角设问明确为“二面角 $E-BD-A$”，符合 `avoid`。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-solid-vector-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 各 3–4 个；选择题 `reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；JSON 为 UTF-8、2 空格缩进，无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=C、02=D、04=BCD、05=A；实际答案 C、D、BCD、A，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-2 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。

### 非阻塞性文字备注

- `qb-v1-gext-math-solid-vector-01` 解析对 B（$2$）与 D（$-2$）的错因写作“漏掉 $1\times2$ 或移项错误”“符号错误”。按 $\vec a\cdot\vec b=1\times2+2m+(-1)\times1=2m+1$ 复算：漏掉 $1\times2$ 得 $2m-1=0$，对应 $m=\frac12$（即 A 项）；$-\frac12$ 的符号错误对应 $\frac12$（也是 A 项），均不能得到 $m=2$ 或 $m=-2$。因此 B、D 的错因描述与选项数值不能一一对应，B、D 实为缺乏明确错误路径的干扰项。正确的推导 $2m+1=0\Rightarrow m=-\frac12$、A 项的符号错误说明与答案唯一性均不受影响；建议后续把 B、D 的说明改为“代入或计算失误所得”，或替换为可由移项、符号错误稳定得到的干扰项（如 $\frac32$、$-\frac32$），非阻塞。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、计算或几何关系错误、评分不可操作、超纲、解析与答案不一致或影响结论的歧义。二面角 $E-BD-A$ 的符号已用截面射线数量积与射影位置两种方法独立复核，确为钝角、余弦 $-\frac{\sqrt3}{3}$，答案 A 正确；writer 提示的二面角符号问题通过。以上文字备注不构成修改要求，不影响本次通过结论。不确定项：原创性未做全网逐字查重，按题面自拟与通用几何情境判断；其余无。
