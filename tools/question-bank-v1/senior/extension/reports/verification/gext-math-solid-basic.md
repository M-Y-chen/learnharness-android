# 验证记录 · 空间几何体与点线面关系（gext-math-solid-basic）

- 验证者：gext-v-ma2
- 日期：2027-01-01
- 知识点：`gext-math-solid-basic`（模块：立体几何；分类：gext-math）
- 结论：通过（5/5 题 verified；含 1 条非阻塞性文字备注）

## 独立求解摘要

盲解方法：先只读导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键推导后再对照官方内容。

- **01（single/basic）**：圆锥底面半径 $r=1$、高 $h=3$，体积 $V=\frac13\pi r^2h=\frac13\times\pi\times1^2\times3=\pi$。独立答案：**A**。
- **02（single/standard）**：A 错误：$m\parallel\alpha$、$n\parallel\alpha$ 时 $m,n$ 可相交（如在与 $\alpha$ 平行的同一平面内取两条相交直线）、平行或异面；B 正确：垂直于同一平面的两条直线平行；C 错误：取两相交平面 $\alpha,\beta$ 的交线 $l$，在平面外取 $m\parallel l$，则 $m\parallel\alpha$ 且 $m\parallel\beta$，但 $\alpha,\beta$ 相交；D 错误：$\alpha\perp\beta$、$m\subset\alpha$ 时，只有 $m$ 垂直于交线才有 $m\perp\beta$，$m$ 也可平行于交线。独立答案：**B**。
- **03（short/standard）**：（1）$ABCD$ 为正方形，故 $BD\perp AC$；$PA\perp$ 平面 $ABCD$，$BD\subset$ 平面 $ABCD$，故 $PA\perp BD$；又 $PA\cap AC=A$，$PA,AC\subset$ 平面 $PAC$，由线面垂直判定定理得 $BD\perp$ 平面 $PAC$。（2）$S_{\triangle ABD}=\frac12\cdot AB\cdot AD=\frac12\times2\times2=2$；因 $PA\perp$ 平面 $ABCD$，$PA$ 即三棱锥 $P-ABD$ 的高，$h=PA=2$，故 $V_{P-ABD}=\frac13\times2\times2=\frac43$。独立答案：**（1）证明成立；（2）$\frac43$**。
- **04（multi/standard）**：A 错误：若 $l$ 与 $\alpha$ 相交且交点是 $l$ 上两点所连线段的中间点，则这两点到 $\alpha$ 距离相等，但 $l$ 与 $\alpha$ 相交；$l\subset\alpha$ 时距离均为 $0$ 也不平行。B 正确：两个不同平面都垂直于同一条直线，则它们的法向量都平行于该直线，两平面平行。C 正确：$\alpha\parallel\beta$ 且 $l\perp\alpha$，则 $l\perp\beta$。D 错误：$l\subset\alpha$ 时，$l$ 与 $\alpha$ 内垂直于 $l$ 的无数条平行直线都垂直，但 $l$ 不垂直于 $\alpha$；也可取 $l$ 垂直于 $\alpha$ 内一族平行线而不垂直于 $\alpha$。独立答案：**BC**。
- **05（single/challenge）**：由 $PA\perp$ 平面 $ABC$ 得 $PA\perp AB$、$PA\perp BC$；又 $AB\perp BC$，故 $AB,BC,PA$ 两两垂直。以 $A$ 为原点、$AB,BC,PA$ 方向为 $x,y,z$ 轴，可取 $A(0,0,0)$、$B(2,0,0)$、$C(2,2\sqrt2,0)$、$P(0,0,2)$，这四点是长、宽、高分别为 $2,2\sqrt2,2$ 的长方体的顶点。该长方体的体对角线 $PC=\sqrt{2^2+(2\sqrt2)^2+2^2}=\sqrt{16}=4$，即外接球直径 $2R=4$，$R=2$；也可直接求得球心为 $PC$ 中点 $(1,\sqrt2,1)$，到 $A,B,C,P$ 距离均为 $2$。表面积 $S=4\pi R^2=16\pi$。独立答案：**C**。

## 对照结果

- `qb-v1-gext-math-solid-basic-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，正确代入 $V=\frac13\pi r^2h=\pi$；B（$3\pi$）漏 $\frac13$，C（$\frac\pi3$）漏乘高，D 为计算错误；C 项原因措辞见文末非阻塞备注。无第二正确项。
- `qb-v1-gext-math-solid-basic-02`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，B 用线面垂直性质，A 给出两相交直线反例，C 说明两平面可相交且存在与二者都平行的直线，D 指出 $m$ 可平行于交线；四项判断准确，无第二正确项。
- `qb-v1-gext-math-solid-basic-03`：verified。参考答案（1）证明、（2）$\frac43$ 与独立答案一致；证明包含 $BD\perp AC$、$PA\perp BD$、$PA\cap AC=A$ 且两线在平面 $PAC$ 内三个必要条件，体积计算中 $S_{\triangle ABD}=2$、高为 $PA=2$、结果 $\frac43$ 均正确。评分要点①2＋②2＋③1＋④2＋⑤3＝10 分，明确指出漏写“相交”或“线在平面内”的条件与误把 $PB$、$PD$ 当作高的常见错误，可操作。解析“思路/易错点”与参考答案一致。
- `qb-v1-gext-math-solid-basic-04`：verified。官方答案 BC，与独立答案一致；解析以“正确答案：BC。”开头，A 用“交点为两点连线中点”的反例，B 用两平面同垂直于一直线的性质，C 用线面垂直与面面平行的性质，D 用 $l\subset\alpha$ 时垂直于 $\alpha$ 内无数条直线的反例；四项判断准确。题干有“（多选）”，2 项按字母顺序，无第二正确项。
- `qb-v1-gext-math-solid-basic-05`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，由 $PA\perp$ 平面 $ABC$ 与 $AB\perp BC$ 得到三条两两垂直的棱，补成长方体，体对角线为外接球直径 $4$，$R=2$，表面积 $16\pi$；A（把 $BC$ 等棱长当直径，$R=\sqrt2$，$8\pi$）、B（把底面斜边 $AC$ 当直径，$R=\sqrt3$，$12\pi$）、D（$32\pi$，模长或半径错误）的说明与常见错误类型相符。球心坐标法与补形法结果一致，challenge 难度来自补形与外接球半径的转化，定位合适。

### 元数据、范围与格式

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“立体几何”，分类 `gext-math`）；`level=basic`、`recommended=true` 与空间几何体、点线面关系作为基础核心点的定位相符；`aliases` 6 个、`keyPoints` 5 条；`scope` 所列柱锥结构、体积、外接球、点线面位置关系、线面与面面平行垂直的判定与性质均有题目对应（01、02、03、04、05）；`examFocus`、`avoid` 准确；`v1Links=[]`；无 TODO、占位、外链、图片或禁用词。
- 覆盖度备注（非阻塞）：`scope/keyPoints` 中“表面积”“简单空间角与距离计算”“简单组合体”未单独设题；01、03 考体积，05 考外接球表面积，02、04 考点线面位置关系，属 5 题容量下的正常抽样，不构成范围冲突或超纲。题目未涉及复杂截面、展开图最值、三视图还原或空间向量法，符合 `avoid`。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-solid-basic-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 各 3–4 个；选择题 `reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；JSON 为 UTF-8、2 空格缩进，无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=A、02=B、04=BC、05=C；实际答案 A、B、BC、C，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-2 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。

### 非阻塞性文字备注

- `qb-v1-gext-math-solid-basic-01` 解析称“C 项 $\frac\pi3$ 是把 $r^2$ 误当成 $r$ 或漏乘高”。本题 $r=1,h=3$，若只把 $r^2$ 误当成 $r$，得 $\frac13\pi\cdot1\cdot3=\pi$（即 A 项），并不能得到 $\frac\pi3$；能得到 $\frac\pi3$ 的是“漏乘高/把高当作 $1$”（$\frac13\pi r^2=\frac\pi3$）。建议删去“把 $r^2$ 误当成 $r$”这一分支，只保留“漏乘高”。该句不涉及正确答案 $\pi$ 的推导，答案为 A 且唯一，非阻塞。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、证明条件缺失、计算或几何关系错误、评分不可操作、超纲、解析与答案不一致或影响结论的歧义。外接球（05）已用补形法与球心坐标两种方法互相验证。以上文字备注不构成修改要求，不影响本次通过结论。不确定项：原创性未做全网逐字查重，按题面自拟与通用几何情境判断；其余无。
