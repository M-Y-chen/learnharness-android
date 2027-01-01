# 验证记录 · 未定式：洛必达法则与泰勒展开（ky-math-limits-indeterminate）

- 验证者：kw-english（未参与 ky-math-limits 前 3 点写作）
- 日期：2027-01-01
- pointId：`ky-math-limits-indeterminate`
- 被验证文件：`bank/points/ky-math-limits-indeterminate.json`（4 题）
- 结论：通过（4/4 题 verified；0 issue；原 02 题解析 issue 已由原作者修复并复核关闭）

## 独立求解摘要

先只读题干与选项（简答只读题干），未查看 answer、reference、explanation，独立作答并记录如下：

- `-01`：**D**。$x\to0^+$ 时 $x\ln x$ 为 $0\cdot\infty$ 型，改写为 $\frac{\ln x}{1/x}$ 后用洛必达：$\frac{1/x}{-1/x^2}=-x\to0$。也可令 $t=-\ln x\to+\infty$，$x\ln x=-te^{-t}\to0$。
- `-02`：**B**。展开到 $x^4$：$\cos(2x)=1-2x^2+\frac23x^4+o(x^4)$，$e^{-2x^2}=1-2x^2+2x^4+o(x^4)$，相减得 $-\frac43x^4+o(x^4)$，故极限为 $-\frac43$。
- `-03`（简答）：$1^\infty$ 型。设 $y=(\sin x/x)^{1/(1-\cos x)}$，则 $\ln y=\frac{\ln(\sin x/x)}{1-\cos x}$。由 $\sin x/x=1-\frac{x^2}{6}+o(x^2)$ 得 $\ln(\sin x/x)=-\frac{x^2}{6}+o(x^2)$，又 $1-\cos x=\frac{x^2}{2}+o(x^2)$，故 $\lim\ln y=-\frac13$，$\lim y=e^{-1/3}$。
- `-04`：**A、B**。A 对：$0/0$ 型洛必达法则的标准条件（分子分母趋于 0、去心邻域可导、$g'\ne0$、$g\ne0$、导数之比极限存在或为 $\infty$）；B 对：$\sin x-x\sim-\frac{x^3}{6}$，极限 $-\frac16$；C 错：原极限 $=\lim(1+\frac{\sin x}{x})=1$，而 $1+\cos x$ 极限不存在，只是不满足洛必达“导数之比极限存在”的条件，不能据此判原极限不存在；D 错：$1^\infty$ 型不恒为 $e$，如 $\lim_{x\to0}(1+2x)^{1/x}=e^2$。

Node 数值与级数复算（与手算一致）：

- 01：$x=10^{-6}$ 时 $x\ln x\approx-1.38\times10^{-5}$，$x=10^{-8}$ 时约 $-1.84\times10^{-7}$，趋于 0。
- 02：$x=0.01,0.005$ 时比值分别约 $-1.333209$、$-1.333302$，趋于 $-\frac43\approx-1.333333$；截断幂级数给出 $x^4$ 项系数 $-1.333333$。
- 03：$x=0.01,0.005$ 时函数值分别约 $0.7165285$、$0.7165306$，趋于 $e^{-1/3}\approx0.7165313$；对数之比在 $x=0.01$ 时约 $-0.333337$，截断幂级数常数项为 $-\frac13$。
- 04：$(\sin x-x)/x^3$ 在 $x=0.01$ 时约 $-0.166666$，趋于 $-\frac16$；$(x+\sin x)/x$ 在 $x=10^4$ 时约 $0.999969$，趋于 1，而 $1+\cos x$ 在 $1.86$、$1.56$、$0.05$ 间振荡无极限；$(1+2x)^{1/x}$ 在 $x=10^{-4}$ 时约 $7.38758$，趋于 $e^2\approx7.38906$。

## 逐题对照（verified / issue）

- `qb-v1-ky-math-limits-indeterminate-01`：**verified**。独立答案 D，与 answer 一致。$0\cdot\infty$ 化 $\infty/\infty$ 后用洛必达正确，结果为 0；A（1）、B（-1）、C（$-\infty$）错误，解析对 C 忽略了 $x\to0^+$ 因子的说明准确，单选唯一。
- `qb-v1-ky-math-limits-indeterminate-02`：**verified**。独立答案 B，与 answer 一致：$\cos(2x)-e^{-2x^2}$ 的 $x^4$ 项为 $(\frac23-2)x^4=-\frac43x^4$，极限 $-\frac43$，A（0）、C（$\frac43$，符号错）的说明正确。原解析末句对 D 项 $-\frac23$ 的错因归因有误（曾列为 issue），原作者已修改为“D 项 $-\frac23$ 是 $x^4$ 项系数计算错误所致（例如把 $\cos(2x)$ 或 $e^{-2x^2}$ 的 $x^4$ 项系数误算为 $\frac43$）。”修改后归因准确：把 $\cos(2x)$ 的 $x^4$ 项系数误算为 $\frac43$ 时，$\frac43-2=-\frac23$；把 $e^{-2x^2}$ 的 $x^4$ 项系数误算为 $\frac43$ 时，$\frac23-\frac43=-\frac23$。答案 B、选项唯一性、评分与其余解析均未变；本题现为 verified。
- `qb-v1-ky-math-limits-indeterminate-03`：**verified**。独立结果与参考答案一致：$1^\infty$ 型取对数，$\ln(\sin x/x)=-\frac{x^2}{6}+o(x^2)$，$1-\cos x\sim\frac{x^2}{2}$，极限 $e^{-1/3}$。参考答案和评分要点分 3+4+3=10 分，逐项可操作，含部分分与等价表述（洛必达路径、$\frac{1}{\sqrt[3]{e}}$）；解析与参考答案一致，提示忽略指数、只展开到 $x$ 项、漏分母 $\frac12$、忘记还原指数等常见错误。
- `qb-v1-ky-math-limits-indeterminate-04`：**verified**。独立答案 A、B，与 answer 一致，正确项完整。A 的洛必达条件表述完整（含 $g\ne0$、$g'\ne0$、导数之比极限存在或为 $\infty$）；B 的 $-\frac16$ 正确；C 的原极限为 1、导数之比无极限，解析准确指出洛必达条件不满足；D 以 $(1+2x)^{1/x}\to e^2$ 反驳“恒为 $e$”，并给出正确公式 $\lim u^v=\exp[\lim v(u-1)]$（相应极限存在时）。多选 AB 无漏选多选。

## 格式与范围检查

- 结构：合法 JSON；共 4 题，ID 为 `qb-v1-ky-math-limits-indeterminate-01..04`；题型/难度依次为 single/standard、single/challenge、short/challenge、multi/challenge；顶层字段、clusterId=ky-math-limits、clusterTitle=考研数学·极限专项强化、pointId、topic=未定式：洛必达法则与泰勒展开、generatedAt=2027-01-01 均正确。
- 选项与答案：01/02/04 选项 A–D 四项、文本不重复、无组合式模糊项；单选 answer 各 1 个字母且唯一；04 题干含“（多选）”、answer 为 AB（2 个，符合 2–3 个）；单选解析以“正确答案：X。”开头并与 answer 一致；选择题 reference 为空。
- 简答：options=[]、answer=[]；reference 以“参考答案：”开头并含“评分要点：”；有逐项分值（3+4+3）、部分分与等价表述；解析与参考答案一致。
- 公式与内容：全文 `$`/`$$` 定界符成对、数学段花括号平衡；无 §、lh-question、代码围栏、TODO/待补充、外链、图片、品牌或真实个人信息；无编造数据；不依赖图片；泰勒展开阶数（$x^4$、$x^2$）与 $1^\infty$ 型处理恰当；未考级数收敛性理论、冷门展开或复杂高阶计算；题设极限过程与可导性条件充分。
- 范围：$0\cdot\infty$、$0/0$、$1^\infty$ 型，洛必达法则条件与失效情形，泰勒展开、幂指函数取对数、重要极限 $e$ 均在本点范围卡内。
- 原创性：题目为自拟函数与参数组合，未发现与历年真题或教材例题相同或高度雷同。

## 修复与复核

- 复核日期：2027-01-01（原作者修改后复核）。
- 原发现 1 条 issue：`qb-v1-ky-math-limits-indeterminate-02` 解析中对 D 项 $-\frac23$ 的错因归因有误（答案 B、主体推导、A/C 错因与评分均正确）；已立即向负责人回报并给出修改建议，该 issue 现**已修复并复核关闭**。
- 原作者修改（仅文字，未动题干、选项、答案 B、reference、评分与结构）：解析末句改为“D 项 $-\frac23$ 是 $x^4$ 项系数计算错误所致（例如把 $\cos(2x)$ 或 $e^{-2x^2}$ 的 $x^4$ 项系数误算为 $\frac43$）。”旧句已完全移除。
- 复核核验：已重新读取当前 `bank/points/ky-math-limits-indeterminate.json`，JSON 可解析；顶层字段与元数据、4 题 ID/题型/难度、题干、选项、答案（01=D、02=B、03=简答、04=AB）、tags、其余 3 题解析（长度 386/287/487）及第 02 题其余文字均未变。当前文件 7723 B（修改前记录为 7703 B，+20 B）；第 02 题 explanation 由 386 字符增至 392 字符，其余 3 题 prompt 长度 32/54/71/26 与简答 reference 长度 966 均未变；将新增末句逆向替换为旧句后文件恰恢复为 7703 B，与修改前大小一致。当前文件 SHA-256 为 `EA8560F13D2206DE725F2E44545BDFCC4D089868CDA1CC49B4397ED950BC3856`。
- 新归因复核：把 $\cos(2x)$ 的 $x^4$ 项系数误算为 $\frac43$ 时，极限为 $\frac43-2=-\frac23$；把 $e^{-2x^2}$ 的 $x^4$ 项系数误算为 $\frac43$ 时，极限为 $\frac23-\frac43=-\frac23$。新句举例与 D 项数值一致，且不改变答案 B（$-\frac43$）、选项唯一性与评分。
- 处理结论：`qb-v1-ky-math-limits-indeterminate-02` 由 issue 更新为 **verified**，该 issue 标记为**已修复并复核关闭**；本知识点结论更新为“通过（4/4 题 verified；0 issue）”。其余 3 题（01、03、04）记录不变。本次验证未改动 `bank/points`、`points`、`taxonomy` 或其他文件。
