# 验证记录 · 数列求和与递推（gext-math-sequences-sum）

- 验证者：gext-v-ma2
- 日期：2027-01-01
- 知识点：`gext-math-sequences-sum`（模块：数列；分类：gext-math）
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先只读导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键推导后再对照官方内容。

- **01（single/basic）**：当 $n\ge2$ 时 $a_n=S_n-S_{n-1}$，故 $a_5=S_5-S_4=(25+1)-(16+1)=9$。独立答案：**D**。
- **02（single/standard）**：$a_{n+1}-a_n=2n$，用累加法 $a_{10}=a_1+\sum_{k=1}^{9}(a_{k+1}-a_k)=1+2(1+2+\cdots+9)=1+2\times45=91$。独立答案：**C**。
- **03（short/standard）**：$a_n=\frac1{n(n+2)}=\frac12\left(\frac1n-\frac1{n+2}\right)$，故
  $$S_n=\frac12\left[\left(1-\frac13\right)+\left(\frac12-\frac14\right)+\left(\frac13-\frac15\right)+\cdots+\left(\frac1n-\frac1{n+2}\right)\right]=\frac12\left(1+\frac12-\frac1{n+1}-\frac1{n+2}\right)=\frac34-\frac1{2(n+1)}-\frac1{2(n+2)}.$$
  该式也可通分为 $\frac{3n^2+5n}{4(n+1)(n+2)}$。对任意 $n\in\mathbf N^*$，$\frac1{2(n+1)}>0$、$\frac1{2(n+2)}>0$，故 $S_n<\frac34$（且 $S_n$ 严格小于 $\frac34$，$n=1$ 时为 $\frac13$，验证一致）。独立答案：**（1）$S_n=\frac34-\frac1{2(n+1)}-\frac1{2(n+2)}$；（2）证明成立**。
- **04（multi/standard）**：A 正确：$a_n=\frac12\left(\frac1{2n-1}-\frac1{2n+1}\right)$，相消得 $S_n=\frac12\left(1-\frac1{2n+1}\right)=\frac{n}{2n+1}$。B 错误：$a_1=S_1=2$；$n\ge2$ 时 $a_n=(n^2+n)-[(n-1)^2+(n-1)]=2n$，故 $a_n=2n$，不是 $n$。C 正确：$\sum_{k=1}^n2^k=2^{n+1}-2$，$\sum_{k=1}^n(2k-1)=n^2$，故 $S_n=2^{n+1}+n^2-2$。D 正确：由 $a_{n+1}=2a_n+1$ 得 $a_{n+1}+1=2(a_n+1)$，且 $a_1+1=2$，故 $a_n+1=2^n$，即 $a_n=2^n-1$。独立答案：**ACD**。
- **05（single/challenge）**：设 $S_n=1\cdot2^0+2\cdot2^1+\cdots+n\cdot2^{n-1}$，则 $2S_n=1\cdot2^1+2\cdot2^2+\cdots+n\cdot2^n$。两式相减得 $S_n=n\cdot2^n-(2^1+2^2+\cdots+2^{n-1})-1=n\cdot2^n-(2^n-2)-1=(n-1)2^n+1$。检验：$n=1$ 时 $S_1=1$，$n=2$ 时 $S_2=1+4=5$，均符合。独立答案：**B**。

## 对照结果

- `qb-v1-gext-math-sequences-sum-01`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，用 $a_5=S_5-S_4=9$，并说明 $S_n$ 中的常数 $1$ 相减抵消；A（$a_4=7$）、B（误用 $a_n=2n$ 得 $10$）、C（$S_5-S_3=16=a_4+a_5$）的错因与选项对应。无第二正确项。
- `qb-v1-gext-math-sequences-sum-02`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，用累加法求 $a_{10}=1+2(1+\cdots+9)=91$；A（$90$，漏加首项 $a_1$）、B（$73$，只累加到 $2\times8$，漏掉 $k=9$ 的差 $18$）、D（计算错误）的说明与选项对应。无第二正确项。
- `qb-v1-gext-math-sequences-sum-03`：verified。参考答案（1）$S_n=\frac34-\frac1{2(n+1)}-\frac1{2(n+2)}$、（2）证明，与独立答案一致；关键步骤包含正确的裂项系数 $\frac12$、按 $k$ 与 $k+2$ 错位相消后保留 $1+\frac12$ 与最后两项、通项化简与由余项为正得到不等式。评分要点①2＋②2＋③3＋④3＝10 分；写明的等价形式 $\frac{3n^2+5n}{4(n+1)(n+2)}$ 经独立通分验证正确；“只举特殊值验证最多得 1 分”可操作。解析“思路/易错点”与参考答案一致。
- `qb-v1-gext-math-sequences-sum-04`：verified。官方答案 ACD，与独立答案一致；解析以“正确答案：ACD。”开头，A 验证裂项相消结果为 $\frac{n}{2n+1}$；B 指出 $a_1=S_1=2$、$n\ge2$ 时 $a_n=2n$，故 $a_n=2n$ 而非 $n$；C 分组求和得 $2^{n+1}+n^2-2$；D 构造等比数列 $\{a_n+1\}$ 得 $a_n=2^n-1$。四项判断准确，题干有“（多选）”，3 项按字母顺序，无第二正确项。
- `qb-v1-gext-math-sequences-sum-05`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，用错位相减推得 $S_n=(n-1)2^n+1$，并说明 A（$2^n$ 误作 $2^{n+1}$）、C（未减去等比部分）、D（常数项符号错误）；同时用 $n=1$ 排除 C、D，用 $n=2$ 排除 A，检验严格且与选项对应。challenge 难度来自等差乘等比型求和的错位相减与项数对齐，定位合适。

### 元数据、范围与格式

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“数列”，分类 `gext-math`）；`level=advanced`、`recommended=true` 与数列求和、递推的综合定位相符（作为高频核心点标 true 可接受）；`aliases` 6 个、`keyPoints` 6 条；`scope` 所列由 $S_n$ 求 $a_n$（01、04 B）、累加法（02）、构造等比数列（04 D）、公式与分组求和（04 A/C）、裂项相消（03、04 A）、错位相减（05）、简单不等式（03）均有题目对应；`examFocus`、`avoid` 准确；`v1Links=[]`；无 TODO、占位、外链、图片或禁用词。
- 覆盖度备注（非阻塞）：`scope/keyPoints` 中“倒序相加”“数列最值”未单独设题；03 考简单不等式，04 覆盖四类求和方法与两类递推，05 考错位相减，属 5 题容量下的正常抽样，不构成范围冲突或超纲。题目未使用特征根法、分式线性递推、竞赛放缩或数学归纳法，符合 `avoid`。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-sequences-sum-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 各 3–4 个；选择题 `reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；JSON 为 UTF-8、2 空格缩进，无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=D、02=C、04=ACD、05=B；实际答案 D、C、ACD、B，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-2 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、计算或推理错误、评分不可操作、超纲、解析与答案不一致或影响结论的歧义。05 的 $n=1,2$ 检验与 03 的等价通分形式均已独立验证。不确定项：原创性未做全网逐字查重，按题面自拟与通用数学情境判断；其余无。
