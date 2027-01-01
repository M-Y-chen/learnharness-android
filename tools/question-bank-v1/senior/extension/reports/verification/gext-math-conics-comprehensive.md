# 验证记录 · 直线与圆锥曲线综合（gext-math-conics-comprehensive）

- 验证者：gext-v-ma3
- 日期：2027-01-01
- 知识点：`gext-math-conics-comprehensive`（模块：解析几何；分类：gext-math）
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`，遮住 `answer`、`reference`、`explanation`，逐题独立写出答案与关键步骤后再打开完整题库对照；盲解前未接触官方答案。

- **01（single/basic）**：将 $y=x+1$ 代入 $\frac{x^2}{4}+y^2=1$，得 $\frac{x^2}{4}+(x+1)^2=1$，整理为 $5x^2+8x=0$，即 $x(5x+8)=0$，两根 $x=0$、$x=-\frac85$ 不同，分别对应直线上两个公共点。独立答案：**A**。
- **02（single/standard）**：代入得 $\frac{x^2}{4}+(x+m)^2=1$，整理为 $5x^2+8mx+4m^2-4=0$。有两个不同公共点等价于判别式 $\Delta=(8m)^2-4\cdot5(4m^2-4)=80-16m^2>0$，即 $m^2<5$，故 $-\sqrt5<m<\sqrt5$。独立答案：**B**。
- **03（short/standard）**：（1）设 $A(x_1,y_1)$、$B(x_2,y_2)$ 在椭圆上，作差得 $\frac{(x_1-x_2)(x_1+x_2)}4+(y_1-y_2)(y_1+y_2)=0$。因 $P(1,\frac12)$ 为中点，$x_1+x_2=2$、$y_1+y_2=1$，代入得 $\frac{x_1-x_2}{2}+(y_1-y_2)=0$，故斜率 $-\frac12$，直线为 $y-\frac12=-\frac12(x-1)$，即 $x+2y-2=0$。（2）联立消 $y$：$\frac{x^2}{4}+(1-\frac x2)^2=1$，得 $x^2-2x=0$，$x=0$ 或 $2$，交点为 $(0,1)$、$(2,0)$，故 $|AB|=\sqrt{2^2+(-1)^2}=\sqrt5$。独立作答：**（1）$x+2y-2=0$；（2）$\sqrt5$**。
- **04（multi/standard）**：代入 $y=x-1$：$x^2-\frac{(x-1)^2}{2}=1$，整理得 $x^2+2x-3=0$，$x=1$ 或 $-3$，交点为 $(1,0)$、$(-3,-4)$。于是 $|AB|=\sqrt{4^2+4^2}=4\sqrt2$，A 正确；中点 $M(-1,-2)$，B 正确；$S_{\triangle OAB}=\frac12|1\cdot(-4)-(-3)\cdot0|=2$，C 正确；$k_{OM}=\frac{-2}{-1}=2\ne-2$，D 错误。独立答案：**ABC**。
- **05（single/challenge）**：点 $P(0,1)$ 在椭圆上。联立 $y=kx+1$ 与 $x^2+4y^2=4$，得 $(4k^2+1)x^2+8kx=0$；$x=0$ 对应 $P$，另一交点 $Q$ 的横坐标 $x_Q=-\frac{8k}{4k^2+1}$，纵坐标 $y_Q=kx_Q+1=\frac{1-4k^2}{4k^2+1}$。由 $\overrightarrow{OP}=(0,1)$、$\overrightarrow{OQ}=(x_Q,y_Q)$，得 $\overrightarrow{OP}\cdot\overrightarrow{OQ}=y_Q<0$，即 $1-4k^2<0$，解得 $k<-\frac12$ 或 $k>\frac12$；端点 $k=\pm\frac12$ 时数量积为 $0$ 不能取，且此范围内 $k\ne0$、$Q$ 与 $P$ 不重合。独立答案：**C**。

## 对照结果

- `qb-v1-gext-math-conics-comprehensive-01`：verified。官方答案 A，与独立答案一致。解析以“正确答案：A。”开头，联立得到 $5x^2+8x=0$ 及两根 $0,-\frac85$，并说明 $(0,1)$ 处切线为 $y=1$ 而非所给直线，故为两个交点；B（误判相切）、C（误判相离）、D（超过直线与椭圆至多两个公共点的上限）均错误。basic 定位合适。
- `qb-v1-gext-math-conics-comprehensive-02`：verified。官方答案 B，与独立答案一致。解析以“正确答案：B。”开头，判别式计算 $80-16m^2>0$ 完整；A 仅以长半轴 $2$ 为界、C 把 $m=\pm\sqrt5$ 的相切端点计入、D 为相离范围，均与题意不符。端点开闭处理正确，standard 定位合适。
- `qb-v1-gext-math-conics-comprehensive-03`：verified。参考答案与独立结果一致：直线 $x+2y-2=0$、弦长 $\sqrt5$。参考解答用点差法（中点弦）、联立求出 $(0,1)$、$(2,0)$，并给出弦长，关键步骤完整；点 $P$ 在椭圆内且确实为两交点中点，直线唯一。评分要点：(1) 设点列式（2 分）＋作差代入中点求斜率（3 分）＋写直线（2 分）＝7 分；(2) 联立求两交点（2 分）＋求弦长（1 分）＝3 分，共 10 分；中点坐标代错的扣分与等价设点法给分规则明确，可操作。解析“思路/易错点”与参考一致；standard 定位合适。
- `qb-v1-gext-math-conics-comprehensive-04`：verified。官方答案 ABC，与独立答案一致；题干标明“（多选）”，答案按字母顺序且三项完整。解析以“正确答案：ABC。”开头，交点、弦长、中点、面积、中点连线斜率均逐项核对；D 实际斜率为 $2$，解析指出把双曲线中点弦斜率关系误记为椭圆负值会误得 $-2$，错因准确，无第二正确组合。standard 定位合适。
- `qb-v1-gext-math-conics-comprehensive-05`：verified。官方答案 C，与独立答案一致。解析以“正确答案：C。”开头，完整求出另一交点坐标及数量积 $y_Q=\frac{1-4k^2}{4k^2+1}$，由严格小于零得开区间；端点 $k=\pm\frac12$ 数量积为零、$k=0$ 仅切点，均被正确排除，并说明 A/B/D 的错因。范围、端点与“另一交点”条件检查完整，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json`、`workplan.json` 完全一致；`level=advanced`、`recommended=true` 与综合进阶定位相符；`aliases` 6 个、`keyPoints` 5 条，`summary/scope/examFocus/avoid` 齐全。`scope` 所列位置关系、判别式、韦达定理、弦长、中点弦、面积、数量积条件与参数范围均有题内落点或方法落点；`avoid` 明确不考仿射变换、极点极线、复杂齐次化，题目均未使用；`v1Links=[]` 正确。
- 覆盖说明（非阻塞）：5 题覆盖判别式与参数范围（02）、点差法中点弦与弦长（03）、弦长/中点/面积（04）、数量积与端点范围（05），并检验了两交点与端点；`scope/keyPoints` 中的“韦达定理”在本点可由直接求根替代，“斜率不存在/二次项系数为零”未单独设题，`examFocus` 中的定点定值也未在 5 题中出现，均属 5 题容量下的抽样，不构成范围冲突或超纲。
- 题库与格式：顶层字段齐全，`topic=直线与圆锥曲线综合`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-math-conics-comprehensive-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge。`source=原创`、`tags` 各 3–4 个；选择题恰 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；解析前缀与答案一致；无图片、外链、占位符、禁用词、泄漏或额外归属字段。
- 答案目标与分布：本点 targets 为 01=A、02=B、04=ABC、05=C；实际答案 A、B、ABC、C，全部一致；01/02/05 字母互不相同。
- 校验：与其他六点合并只读运行 `validate-extension.mjs --only=...` 为 PASS（0 error、0 warning；7/7 点、35 题）；本点结构、答案前缀、评分与元数据均通过。
- 原创性与边界：题面自包含，情境与数据为常规数学设置，未见外部题源、图片、链接依赖，`source=原创`；未做全网逐字查重。所有方法均为高中解析几何常规方法。

## 修复与复核

无需修复。5 题均 verified，未发现需要修复的问题；本次初验即通过，无待复核项。
