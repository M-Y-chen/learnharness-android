# 验证记录 · 极限计算：等价无穷小、有理化与因式分解（ky-math-limits-elementary）

- 验证者：kw-english（未参与 ky-math-limits 前 3 点写作）
- 日期：2027-01-01
- pointId：`ky-math-limits-elementary`
- 被验证文件：`bank/points/ky-math-limits-elementary.json`（4 题）
- 结论：通过（4/4 题 verified；0 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**C**。$x\to2$ 时为 $0/0$ 型，分母有理化：$\frac{x^2-4}{\sqrt{x+2}-2}=\frac{(x^2-4)(\sqrt{x+2}+2)}{(x+2)-4}=(x+2)(\sqrt{x+2}+2)\to4\times4=16$。
- `-02`：**A**。分子有理化得 $\frac{\tan x-\sin x}{x^3(\sqrt{1+\tan x}+\sqrt{1+\sin x})}$；$\tan x-\sin x=\tan x(1-\cos x)\sim x\cdot\frac{x^2}{2}=\frac{x^3}{2}$，分母根式和 $\to2$，故极限为 $\frac{1/2}{2}=\frac14$。
- `-03`（简答）：左极限（$x\to0^-$）：通分 $\frac1x-\frac1{e^x-1}=\frac{e^x-1-x}{x(e^x-1)}$，由 $e^x-1-x=\frac{x^2}{2}+o(x^2)$、$x(e^x-1)=x^2(1+o(1))$，得左极限 $\frac12$。右极限（$x\to0^+$）：$\frac{\sqrt{1+x}-\sqrt{1-x}}{x}=\frac{2}{\sqrt{1+x}+\sqrt{1-x}}\to1$。左右极限都存在但 $\frac12\ne1$，故 $\lim_{x\to0}f(x)$ 不存在（$f(0)=0$ 不影响极限）。
- `-04`：**B、C、D**。A 错：等价无穷小代换只适用于独立乘除因子，加减项中把 $\sin x$ 换成 $x$ 不合法，实际 $\lim_{x\to0}\frac{\sin x-x}{x^3}=-\frac16\ne0$；B 对：$\frac{f(x)}{\sin x}=\frac{f(x)}{x}\cdot\frac{x}{\sin x}\to A$；C 对：$\sqrt{1+x}-1=\frac{x}{\sqrt{1+x}+1}\sim\frac{x}{2}$；D 对：左右极限都存在且相等是极限存在的充要条件。

Node 复算与级数核验（与手算一致）：

- 01：$x=2+10^{-4}$ 时比值 $16.0005$；$x=2+10^{-5}$ 时 $16.00005$，趋于 16；有理化恒等变形精确。
- 02：$x=\pm0.001$ 时分别约 $0.249875$、$0.250125$；截断幂级数算得分子 $x^3$ 项系数为 $0.250000$，除以 $x^3$ 后常数项 $\frac14$。
- 03：$x=-10^{-3},-10^{-4}$ 时左支分别约 $0.500083$、$0.500008$；$x=10^{-3},10^{-4}$ 时右支分别约 $1.000000125$、$1.000000001$；级数核验左支常数项 $0.5$、右支极限 $1$。
- 04：$(\sin x-x)/x^3$ 在 $x=0.01$ 时约 $-0.166666$，趋于 $-\frac16$；$\frac{\sqrt{1+x}-1}{x/2}$ 在 $x=0.02$ 时约 $0.4975\to1$。

## 逐题对照（verified / issue）

- `qb-v1-ky-math-limits-elementary-01`：**verified**。独立答案 C，与 answer 一致。有理化与约分正确，答案为 16；A（0）、B（4）、D（8）的错因说明与复算一致（D 可由把 $\sqrt{x+2}+2$ 误取为 2 得 $(x+2)\cdot2\to8$），单选唯一。
- `qb-v1-ky-math-limits-elementary-02`：**verified**。独立答案 A，与 answer 一致。$\tan x-\sin x\sim x^3/2$ 与根式和趋于 2 的使用正确（乘除因子，合法），极限 $\frac14$；B（漏掉分母因子 2）、C（系数错误）、D（误判高阶）均错误。左右两侧均趋于 $\frac14$，解析与答案一致。
- `qb-v1-ky-math-limits-elementary-03`：**verified**。独立结果与参考答案一致：左极限 $\frac12$、右极限 $1$、极限不存在；通分、泰勒展开、有理化与左右极限比较均正确。参考答案和评分要点分 4+3+3=10 分，逐项可操作，含部分分与等价表述；解析与参考答案一致，提示 $\infty-\infty$ 需通分、$e^x$ 展开要保留 $x^2/2$ 项、右支有理化勿漏系数 2、勿把 $f(0)=0$ 与极限存在混淆。
- `qb-v1-ky-math-limits-elementary-04`：**verified**。独立答案 B、C、D，与 answer 一致，正确项完整。A 关于加减项直接等价替换的错误及 $\lim(\sin x-x)/x^3=-1/6$ 正确；B、C、D 均为正确命题，解析对极限存在充要条件、$\sqrt{1+x}-1$ 有理化及 $\frac{x}{\sin x}\to1$ 的说明准确。多选答案 BCD 无漏选多选。

## 格式与范围检查

- 结构：合法 JSON；共 4 题，ID 为 `qb-v1-ky-math-limits-elementary-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge；顶层字段、clusterId=ky-math-limits、clusterTitle=考研数学·极限专项强化、pointId、topic=极限计算：等价无穷小、有理化与因式分解、generatedAt=2027-01-01 均正确。
- 选项与答案：01/02/04 选项 A–D 四项、文本不重复、无组合式模糊项；单选 answer 各 1 个字母且唯一；04 题干含“（多选）”、answer 为 BCD（3 个，符合 2–3 个）；单选解析以“正确答案：X。”开头并与 answer 一致；选择题 reference 为空。
- 简答：options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”；有逐项分值（4+3+3）、部分分与等价表述；解析与参考答案一致。
- 公式与内容：全文 `$`/`$$` 定界符成对、数学段花括号平衡；无 §、lh-question、代码围栏、TODO/待补充、外链、图片、品牌或真实个人信息；无编造数据；不依赖图片；未考冷门等价无穷小、数值逼近或超纲内容；所有极限的趋近方式明确，分段函数左右极限分别讨论。
- 范围：等价无穷小代换条件、根式有理化、因式分解、通分、左右极限与分段点极限、$0\cdot\infty$/$\infty-\infty$ 初步转化均在本点范围卡内；未涉及数二不考内容。
- 原创性：题目为自拟函数、参数与情境组合，未发现与历年真题或教材例题相同或高度雷同。

## 修复与复核

- 未发现 issue，无需修复；本次验证未改动 `bank/points`、`points`、`taxonomy` 或其他文件。
- 复核结论：4/4 题 verified，本知识点通过。
