# 验证记录 · 平面向量与复数（gext-math-vectors-complex）

- 验证者：gext-v-ma2
- 日期：2027-01-01
- 知识点：`gext-math-vectors-complex`（模块：平面向量与复数；分类：gext-math）
- 结论：通过（5/5 题 verified；含 1 条非阻塞性文字备注）

## 独立求解摘要

盲解方法：先只读导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键推导后再对照官方内容。

- **01（single/basic）**：$z=\dfrac{2+i}{1-i}=\dfrac{(2+i)(1+i)}{(1-i)(1+i)}=\dfrac{2+2i+i+i^2}{2}=\dfrac{1+3i}{2}=\frac12+\frac32i$，虚部为实数 $\frac32$。独立答案：**C**。
- **02（single/standard）**：$\vec a+\vec b=(1+m,1)$；由 $\vec a\perp(\vec a+\vec b)$ 得 $\vec a\cdot(\vec a+\vec b)=1(1+m)+2\times1=m+3=0$，故 $m=-3$。也可 $|\vec a|^2+\vec a\cdot\vec b=5+(m-2)=m+3=0$。独立答案：**D**。
- **03（short/standard）**：$z=(m^2-3m+2)+(m-1)i$。（1）纯虚数需实部为 $0$ 且虚部不为 $0$：$m^2-3m+2=(m-1)(m-2)=0$ 且 $m-1\ne0$，故 $m=2$。（2）对应点 $(m^2-3m+2,m-1)$ 在第二象限需 $m^2-3m+2<0$ 且 $m-1>0$，即 $1<m<2$ 且 $m>1$，取交集得 $1<m<2$。独立答案：**（1）$m=2$；（2）$1<m<2$**。
- **04（multi/standard）**：A 正确：$z\overline z=(a+bi)(a-bi)=a^2+b^2$。B 错误：取 $z_1=1,z_2=i$，则 $z_1^2+z_2^2=1-1=0$，但 $z_1,z_2$ 均不为 $0$。C 正确：由 $|\vec a+\vec b|=|\vec a-\vec b|$ 两边平方得 $|\vec a|^2+2\vec a\cdot\vec b+|\vec b|^2=|\vec a|^2-2\vec a\cdot\vec b+|\vec b|^2$，即 $4\vec a\cdot\vec b=0$，故 $\vec a\cdot\vec b=0$，即 $\vec a\perp\vec b$。D 错误：取 $\vec a=\vec b\ne\vec 0$，则 $\vec a\cdot\vec b=|\vec a|^2>0$，但夹角为 $0$，不是锐角；$\vec a\cdot\vec b>0$ 只说明夹角为锐角或 $0$。独立答案：**AC**。
- **05（single/challenge）**：$\vec a\cdot\vec b=2\times1\times\cos60^\circ=1$。$|\vec c|^2=|\vec a+t\vec b|^2=4+2t\cdot1+t^2=t^2+2t+4=(t+1)^2+3$，由于 $t\in\mathbf R$，最小值在 $t=-1$ 处取得，$|\vec c|_{\min}=\sqrt3$，此时 $\vec c=\vec a-\vec b$。于是 $\vec c\cdot\vec a=(\vec a-\vec b)\cdot\vec a=4-1=3$，$\cos\langle\vec c,\vec a\rangle=\frac{3}{\sqrt3\times2}=\frac{\sqrt3}2$，夹角为 $\frac\pi6$。独立答案：**A**。

## 对照结果

- `qb-v1-gext-math-vectors-complex-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，分母有理化得 $\frac12+\frac32i$，并强调虚部是实数 $\frac32$；A 符号错误、B 为实部、D 的说明属概括性表述。答案唯一，无第二正确项。
- `qb-v1-gext-math-vectors-complex-02`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，用 $\vec a\cdot(\vec a+\vec b)=0$ 或 $|\vec a|^2+\vec a\cdot\vec b=0$ 得 $m=-3$；C 项 $m=2$ 确为误把条件当作 $\vec a\cdot\vec b=0$ 的结果（$\vec a\cdot\vec b=m-2$），A 项符号错误；B 项的说明为概括性计算错误。答案唯一。
- `qb-v1-gext-math-vectors-complex-03`：verified。参考答案（1）$m=2$、（2）$1<m<2$ 与独立答案一致；关键步骤包含“实部为零、虚部不为零”的纯虚数完整条件、舍去 $m=1$、第二象限“实部小于零、虚部大于零”的列式与交集。评分要点①2＋②3＋③2＋④3＝10 分，含“未舍去 $m=1$ 得 1 分”“写成 $1\le m\le2$ 或只解一个不等式扣 2 分”，可操作。解析“思路/易错点”与参考答案一致。
- `qb-v1-gext-math-vectors-complex-04`：verified。官方答案 AC，与独立答案一致；解析以“正确答案：AC。”开头，A 用共轭复数乘积，B 用 $z_1=1,z_2=i$ 反例，C 用模长平方展开推出 $\vec a\cdot\vec b=0$，D 用同向非零向量说明夹角为 $0$ 的情形。C 按高中通行约定“$\vec a\cdot\vec b=0\iff\vec a\perp\vec b$”处理（含零向量的退化情形），无歧义。题干有“（多选）”，2 项按字母顺序，无第二正确项。
- `qb-v1-gext-math-vectors-complex-05`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，化为二次函数 $(t+1)^2+3$ 求最小值点 $t=-1$，再算 $\vec c=\vec a-\vec b$ 与 $\vec a$ 的夹角为 $\frac\pi6$；C 项对应 $\vec c$ 与 $\vec b$ 的夹角 $\frac\pi2$、B 项为原 $\vec a,\vec b$ 的夹角 $\frac\pi3$、D 项为错误结果，说明与选项对应。$t\in\mathbf R$ 保证最小值点可取，challenge 难度来自模长最值与夹角计算的两步综合，定位合适。

### 元数据、范围与格式

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“平面向量与复数”，分类 `gext-math`）；`level=basic`、`recommended=true` 与平面向量、复数运算作为基础核心点的定位相符；`aliases` 6 个、`keyPoints` 5 条；`scope` 所列线性运算与坐标、数量积、模与夹角、平行垂直、复数概念与四则运算、复平面与共轭均有题目对应（01、02、03、04、05）；`examFocus`、`avoid` 准确；`v1Links=["senior-math-vector-decomposition"]` 为真实 senior v1 知识点；无 TODO、占位、外链、图片或禁用词。
- 覆盖度备注（非阻塞）：`scope/keyPoints` 中“投影向量”“解简单复数方程”未单独设题；03 考纯虚数与象限、04 B 以复数平方和为零的判断涉及复数方程思想、05 综合数量积与模的最值，属 5 题容量下的正常抽样，不构成范围冲突或超纲。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-vectors-complex-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 各 3–4 个；选择题 `reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；JSON 为 UTF-8、2 空格缩进，无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=C、02=D、04=AC、05=A；实际答案 C、D、AC、A，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-2 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题）；只读运行 `audit-targets.mjs` 显示目标答案位置、组合与单选分布全部通过。

### 非阻塞性文字备注

- `qb-v1-gext-math-vectors-complex-01` 的 D 项（$-\frac12$）与 `02` 的 B 项（$-1$）在解析中仅以“把实部符号也弄错”“移项或约分时的计算错误”概括，未展开可复算的错误路径；01 的 A（符号错误）、B（实部 $\frac12$）与 02 的 C（误作 $\vec a\cdot\vec b=0$）说明准确，两题的正确推导、答案唯一性与主要干扰项排除均不受影响。属文字细化建议，非阻塞。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、计算或推理错误、评分不可操作、超纲、解析与答案不一致或影响结论的歧义。以上文字备注不构成修改要求，不影响本次通过结论。不确定项：原创性未做全网逐字查重，按题面自拟与通用数学情境判断；其余无。
