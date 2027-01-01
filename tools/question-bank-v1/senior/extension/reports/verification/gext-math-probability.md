# 验证记录 · 概率与随机变量（gext-math-probability）

- 验证者：gext-v-ma3
- 日期：2027-01-01
- 知识点：`gext-math-probability`（模块：概率与统计；分类：gext-math）
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`，遮住 `answer`、`reference`、`explanation`，逐题独立写出答案与关键步骤后再打开完整题库对照；盲解前未接触官方答案。

- **01（single/basic）**：同时抛两枚骰子共 $36$ 个等可能结果；和为 $7$ 的有 $(1,6),(2,5),(3,4),(4,3),(5,2),(6,1)$ 共 $6$ 个，概率 $\frac6{36}=\frac16$。独立答案：**C**。
- **02（single/standard）**：第一次为偶数，即取到 $2$ 或 $4$；无论哪一个，余下四球为 $1,3,5$ 和另一个偶数，奇数占 $3$ 个，故第二次取到奇数的条件概率为 $\frac34$。用条件概率复核：$P(A)=\frac25$，$P(AB)=\frac{2\times3}{5\times4}=\frac3{10}$，$P(B\mid A)=\frac{3/10}{2/5}=\frac34$。独立答案：**D**。
- **03（short/standard）**：$X\sim B(3,\frac23)$，$P(X=k)=\mathrm C_3^k(\frac23)^k(\frac13)^{3-k}$。分布列为 $P(X=0)=\frac1{27}$、$P(X=1)=\frac6{27}=\frac29$、$P(X=2)=\frac{12}{27}=\frac49$、$P(X=3)=\frac8{27}$，和为 $1$。于是 $E(X)=np=3\cdot\frac23=2$，$D(X)=np(1-p)=3\cdot\frac23\cdot\frac13=\frac23$。独立作答：**分布列如上，$E(X)=2$，$D(X)=\frac23$**。
- **04（multi/standard）**：$A,B$ 独立，$P(AB)=0.4\times0.5=0.2$，A 错误；$P(A\cup B)=0.4+0.5-0.2=0.7$，B 正确；$P(AB)=0.2\ne0$，不互斥，C 错误；$P(A\mid B)=\frac{P(AB)}{P(B)}=\frac{0.2}{0.5}=0.4$，D 正确。独立答案：**BD**。
- **05（single/challenge）**：按首次摸到白球的位置求分布：$P(X=0)=\frac25$；$P(X=1)=\frac35\cdot\frac24=\frac3{10}$；$P(X=2)=\frac35\cdot\frac24\cdot\frac23=\frac15$；$P(X=3)=\frac35\cdot\frac24\cdot\frac13=\frac1{10}$（前三球全红后余下两球均为白球，游戏必在下一球结束）。四概率之和为 $1$，$E(X)=0\cdot\frac25+1\cdot\frac3{10}+2\cdot\frac15+3\cdot\frac1{10}=1$。另以 $120$ 个等可能摸球顺序穷举复核：$X=0,1,2,3$ 分别有 $48,36,24,12$ 种，期望仍为 $1$。独立答案：**A**。

## 对照结果

- `qb-v1-gext-math-probability-01`：verified。官方答案 C，与独立答案一致。解析以“正确答案：C。”开头，列出 $36$ 个基本事件与 $6$ 个有利事件，并核对 A、B、D 分别对应有利事件数 $3,5,4$，错因准确；古典概型等可能性成立，basic 定位合适。
- `qb-v1-gext-math-probability-02`：verified。官方答案 D，与独立答案一致。解析以“正确答案：D。”开头，既用缩小样本空间（余下四球三奇一偶）说明，又用条件概率公式验证；A 误用第一次取偶概率、B 为未利用条件的第二球奇数概率、C 误判剩余奇偶各半，均为确实错误项。条件“已知”含义明确，standard 定位合适。
- `qb-v1-gext-math-probability-03`：verified。参考答案的分布列、$E(X)=2$、$D(X)=\frac23$ 与独立求解一致；四个概率和为 $1$，公式与定义法均可复核。评分要点：分布列每个正确概率 $1$ 分共 $4$ 分，期望 $3$ 分，方差 $3$ 分，合计 $10$ 分；表格等表示与直接按定义计算同样给分，漏组合数、概率和不为 $1$ 的扣分规则可操作。解析“思路/易错点”与参考一致；standard 定位合适。
- `qb-v1-gext-math-probability-04`：verified。官方答案 BD，与独立答案一致；题干标明“（多选）”，答案按字母顺序且完整。解析以“正确答案：BD。”开头，逐项用独立性求积事件、容斥求并事件、条件概率公式求 $P(A\mid B)$，并说明 $P(AB)>0$ 故不互斥及 A 误把积事件概率当和；无第二正确组合，standard 定位合适。
- `qb-v1-gext-math-probability-05`：verified。官方答案 A，与独立答案一致。解析以“正确答案：A。”开头，列出 $X=0,1,2,3$ 的概率，说明 $X=3$ 时剩下两个白球、游戏必结束，计算期望为 $1$，概率和亦校验为 $1$；B（$6/5$）对应“任取两球红球个数”的超几何期望，C、D 为误解终止条件所得。解析另给“每个红球在其与两白球中排最前概率 $\frac13$”的线性性校验，思路正确且不替代主解。终止条件、样本空间与离散取值均清晰，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json`、`workplan.json` 完全一致；`level=advanced`、`recommended=true` 与概率随机变量综合应用定位相符；`aliases` 6 个、`keyPoints` 5 条，`summary/scope/examFocus/avoid` 齐全准确。`scope` 覆盖古典概型、互斥与独立、条件概率、有限分布列/期望/方差、二项与超几何模型及简单决策；`scope` 排除连续型密度积分、复杂概率测度与竞赛递推概率，`avoid` 明确不考复杂贝叶斯推断与连续型密度积分，题目未越界；`v1Links=[]` 正确。
- 覆盖说明（非阻塞）：5 题覆盖古典概型、条件概率、二项分布与期望方差、独立/互斥/条件概率辨析、有限终止过程的分布列与期望；`scope` 中的超几何分布、全概率公式与基于期望的方案决策未单独设题，属 5 题容量下的正常抽样；05 仅用有限分布列与对称性校验，不涉及复杂递推或概率测度。
- 题库与格式：顶层字段齐全，`topic=概率与随机变量`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-math-probability-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge。`source=原创`、`tags` 各 3–4 个；选择题 4 项、文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；解析前缀与答案一致；无图片、外链、占位符、禁用词、泄漏或额外归属字段。
- 答案目标与分布：本点 targets 为 01=C、02=D、04=BD、05=A；实际答案 C、D、BD、A，全部一致；01/02/05 字母互不相同。
- 校验：与其他六点合并只读运行 `validate-extension.mjs --only=...` 为 PASS（0 error、0 warning；7/7 点、35 题）；本点结构、答案前缀、评分与元数据均通过。
- 原创性与边界：题面与数据为自拟常规情境，无真实敏感数据或外部依赖，`source=原创`；未做全网逐字查重。随机变量、期望方差与分布列的表述均在高中范围内。

## 修复与复核

无需修复。5 题均 verified，未发现需要修复的问题；本次初验即通过，无待复核项。
