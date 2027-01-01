# 验证记录 · 函数的概念与性质（gext-math-functions）

- 验证者：gext-v-ma1
- 日期：2027-01-01
- 知识点：`gext-math-functions`（模块：函数与导数；分类：gext-math）
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先用只读脚本仅导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键推理后再对照官方内容。

- **01（single/basic）**：需 $x+1\ge0$ 且 $x-2\ne0$，即 $x\ge-1$ 且 $x\ne2$，定义域为 $[-1,2)\cup(2,+\infty)$。独立答案：**B**。
- **02（single/standard）**：$f$ 为 $\mathbf R$ 上奇函数，故 $f(0)=0$，$f(-2)=-f(2)=0$。在 $(0,+\infty)$ 上递减且 $f(2)=0$：当 $0<x<2$ 时 $f(x)>0$，当 $x>2$ 时 $f(x)<0$。当 $x<0$ 时 $f(x)=-f(-x)$，由 $-x\in(0,+\infty)$ 与 $f$ 在正半轴递减可得：$x<-2\iff -x>2\Rightarrow f(-x)<0\Rightarrow f(x)>0$，而 $-2<x<0$ 时 $f(x)<0$。故 $f(x)>0$ 的解集为 $(-\infty,-2)\cup(0,2)$。独立答案：**A**。
- **03（short/standard）**：$f(x)=x+\frac1x$，定义域 $\{x\mid x\ne0\}$ 关于原点对称，$f(-x)=-x-\frac1x=-f(x)$，为奇函数。任取 $1<x_1<x_2$，$f(x_1)-f(x_2)=(x_1-x_2)\left(1-\frac1{x_1x_2}\right)$；因 $x_1-x_2<0$、$x_1x_2>1\Rightarrow1-\frac1{x_1x_2}>0$，故 $f(x_1)<f(x_2)$，在 $(1,+\infty)$ 上单调递增。独立作答：**（1）奇函数；（2）按定义证明成立，见上**。
- **04（multi/standard）**：A 错误（$y=\frac1x$ 在 $(-\infty,0)$、$(0,+\infty)$ 上分别递减，但在整个定义域上不是减函数：$-1<1$ 而 $f(-1)=-1<f(1)=1$）；B 正确（$f(-x)=f(x)$ 为偶函数定义，图象关于 $y$ 轴对称）；C 正确（$y=(x-1)^2-1=x^2-2x$）；D 错误（$y=f(-x)$ 与 $y=f(x)$ 关于 $y$ 轴对称，关于 $x$ 轴对称的是 $y=-f(x)$）。独立答案：**BC**。
- **05（single/challenge）**：$f(x)=\begin{cases}(a-1)x+2,&x<1,\\x^2-ax+3,&x\ge1\end{cases}$ 在 $\mathbf R$ 上单调递增需同时满足：①左段一次函数递增，$a-1>0\Rightarrow a>1$（$a=1$ 时为常数 $2$，不合）；②右段在 $[1,+\infty)$ 上递增，对称轴 $\frac a2\le1\Rightarrow a\le2$；③分段点处左侧函数值小于 $f(1)$：$x<1$ 时 $f(x)<a+1$，$f(1)=4-a$，需 $a+1\le4-a\Rightarrow a\le\frac32$。取交集得 $1<a\le\frac32$。独立答案：**D**。

## 对照结果

- `qb-v1-gext-math-functions-01`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，由 $x+1\ge0$ 且 $x-2\ne0$ 得 $[-1,2)\cup(2,+\infty)$，并说明 A 漏 $x>2$、C 漏 $x=-1$、D 既漏 $-1$ 又未除去 $2$，与选项内容完全对应。端点 $x=-1$ 可取、$x=2$ 不可取，处理准确。
- `qb-v1-gext-math-functions-02`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，先由奇函数得 $f(0)=0$，再分 $x>0$、$x<0$ 讨论并用 $f(x)=-f(-x)$ 转化，逐项说明 B 是 $f(x)<0$ 的解集、C 在正半轴取错范围、D 误含 $(-2,0)$ 且漏 $(-\infty,-2)$，错因分析准确。题干“定义在 $\mathbf R$ 上的奇函数”保证 $f(0)=0$ 可用，条件充分，无歧义。
- `qb-v1-gext-math-functions-03`：verified。参考答案（1）奇函数（含定义域对称与 $f(-x)=-f(x)$ 验证）、（2）定义证明与独立作答一致；关键推导为作差后因式分解为 $(x_1-x_2)\left(1-\frac1{x_1x_2}\right)$，并由 $x_1x_2>1$ 判断符号，推导完整。评分要点①3＋②2＋③2＋④2＋⑤1＝10 分，写明“只写奇函数无验证最多 1 分”“未按定义、改用导数说明第（2）问最多 2 分”，对本题“用定义证明”的要求可操作；解析“思路/易错点”与参考答案一致。题干明确要求用定义，未超出本点范围（不依赖导数）。
- `qb-v1-gext-math-functions-04`：verified。官方答案 BC，与独立答案一致；解析以“正确答案：BC。”开头，A 用 $-1<1$ 但 $f(-1)<f(1)$ 的反例说明“在整个定义域上不是减函数”，B 用偶函数定义，C 逐步平移验证，D 指出关于 $x$ 轴对称应为 $y=-f(x)$，四项判断准确。题干末尾有“（多选）”，两项答案按字母顺序，无第二正确项。
- `qb-v1-gext-math-functions-05`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，列出三个条件：$a>1$、$\frac a2\le1$ 即 $a\le2$、分段点 $a+1\le4-a$ 即 $a\le\frac32$，得 $(1,\frac32]$。对 A（只合并①②）、B（误含 $a=1$）、C（既含 $a=1$ 又忽略③）的错因说明与选项一致；并指出忽略③会误得 $(1,2]$。端点 $a=1$（左段常数，不增）与 $a=\frac32$（左段值恒小于 $f(1)$，可取）判断准确，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“函数与导数”）；`level=basic`、`recommended=true` 与基础核心定位相符；`aliases` 6 个、`keyPoints` 5 条；`scope` 所列定义域/值域/对应关系、分段函数求值、单调性与奇偶性判断及应用、幂函数基本性质（03 的 $x+\frac1x$、04 的 $\frac1x$ 均属幂函数/对勾函数范畴）、图象平移与对称（04 C/D）均在 01–05 中有对应；`examFocus` 所述定义域优先、分段函数、奇偶性与单调性综合与 01、02、05 一致；`avoid` 所述不考抽象函数竞赛题、复杂迭代、大学极限、不依赖图象图片均遵守；`v1Links=[]`。未发现 TODO、占位符、外链、图片或禁用词。
- 覆盖度备注（非阻塞）：`scope` 中“值域的求法”与“幂函数的基本性质”在本点主要随定义域、对勾函数单调性与 $\frac1x$ 性质间接涉及（01 定义域、03 对勾函数、04 A/C），未单设值域或幂函数图象题；5 题容量下属正常抽样，不构成范围冲突。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-functions-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 各 3 个；选择题 `reference=""`，03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=B、02=A、04=BC、05=D；实际答案 B、A、BC、D，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-1 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题）。

## 修复与复核

无需修复。5 题均 verified，无 issue。
