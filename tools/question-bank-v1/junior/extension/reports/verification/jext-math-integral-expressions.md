# 验证记录 · 整式与因式分解（jext-math-integral-expressions）

- 验证者：jext-v1-math-a
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-math-integral-expressions.json`、`bank/points/jext-math-integral-expressions.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立写下答案与关键步骤，并用 Node 代入多个数值核算；随后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布与范围。验证期间未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **C**。同底数幂相乘指数相加，A 应为 `a^5`；幂的乘方指数相乘，B 应为 `a^6`；同底数幂相除指数相减，C=`a^(6−2)=a^4` 正确；D 为同类项合并，应为 `2a^3`。Node 代入 a=2、3、5 检验，仅 C 恒成立。
- **02（single/standard）**：独立答案 **D**。先提公因式 x：`x^3−4x=x(x^2−4)`，再用平方差公式：`x(x+2)(x−2)`。A 只提公因式未分解彻底；B 展开为 `x^3−4x^2+4x`；C 漏掉因式 x（展开为 `x^2−4`）。Node 取 x=3：原式=15，D=3×5×1=15，B=3×1=3。
- **03（short/standard）**：独立答案 **−6**。展开：`(2x+1)^2=4x^2+4x+1`，`(2x+1)(2x−1)=4x^2−1`，`2x(x+2)=2x^2+4x`；原式 `=(4x^2+4x+1)−(4x^2−1)−(2x^2+4x)=2−2x^2`。当 x=−2 时，`2−2×4=−6`。Node 直接代入：`(−3)^2−(−3)(−5)−2(−2)(0)=9−15−0=−6`，与化简结果一致。
- **04（multi/standard）**：独立答案 **ACD**。A 为完全平方公式逆用，`(x−1)^2=x^2−2x+1`，正确；B 错误，平方差应为 `(a+b)(a−b)`，而 `(a−b)^2=a^2−2ab+b^2`，取 a=3、b=1 得左 8、右 4；C 先提公因式 2 得 `2(x^2−4)=2(x+2)(x−2)`，正确；D 先提公因式 a 得 `a(x^2+2x+1)=a(x+1)^2`，正确。Node 多组取值核对，A、C、D 恒成立、B 不成立。
- **05（single/challenge）**：独立答案 **A**。`a^3b+2a^2b^2+ab^3=ab(a^2+2ab+b^2)=ab(a+b)^2`；整体代入 `a+b=2`、`ab=−3`，得 `(−3)×2^2=−12`。条件可解出 `{a,b}={3,−1}`（满足和为 2、积为 −3），Node 代入得 −12。B=12（符号错）、C=−6（只算到 `ab(a+b)`）、D=6（符号与因式均错），均不正确。

## 对照结果

### 01 · `qb-v1-jext-math-integral-expressions-01`

- 结论：**verified**
- 答案一致：`answer=["C"]`，与独立答案 C 一致；`explanation` 以“正确答案：C。”开头。
- 唯一性与干扰项：A 混淆同底数幂相乘与乘方（应为 a⁵）；B 混淆幂的乘方与同底数幂相乘（应为 a⁶）；D 合并同类项应为 2a³；C 唯一正确。Node 在 a=2、3、5 下验证仅 C 成立。
- 解析核对：逐项给出正确法则与结果，与答案一致，覆盖 A、B、D 三个干扰项错因。
- 难度与范围：basic，幂的四条基本运算直接辨析，属 keyPoints 1；题干自包含、无图；无超纲。

### 02 · `qb-v1-jext-math-integral-expressions-02`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D 一致；解析开头“正确答案：D。”。
- 唯一性与干扰项：D=`x(x+2)(x−2)` 在有理数范围内分解彻底；A 仍含可分解的 `x^2−4`；B 展开不还原原式；C 缺因式 x。Node 取 x=3 验证 D 与原式均为 15，B 为 3。
- 解析核对：先提公因式、再用平方差，步骤完整；逐一指出 A 不彻底、B 展开不符、C 漏因式，均准确。
- 难度与范围：standard，提公因式+平方差两步分解，属 keyPoints 4；符合“分解到不能再分解”与有理数范围要求；无图、自包含。

### 03 · `qb-v1-jext-math-integral-expressions-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，化简得 `2−2x^2`、代入得 −6，与独立答案一致；`explanation` 过程一致。
- 评分要点核对：①展开 `(2x+1)^2` 1 分；②平方差公式计算 `(2x+1)(2x−1)` 1 分；③展开 `2x(x+2)` 1 分；④去括号、合并得 `2−2x^2` 2 分；⑤代入 x=−2 得 −6 2 分；⑥规范完整 1 分；合计 8 分。注明“等价化简同等给分”“(−2)²误算成 −4 导致结果错误后续步骤不得分”，可操作。
- 解析核对：思路、易错点（去括号变号、`−2x(x+2)` 符号、负数代入加括号）与检验（直接代入 9−15−0=−6）均与答案一致。
- 难度与范围：standard，整式混合运算+化简求值，属 keyPoints 2、3、5；无超纲；公式、转义正常。

### 04 · `qb-v1-jext-math-integral-expressions-04`

- 结论：**verified**
- 答案一致：`answer=["A","C","D"]`，与独立答案 ACD 一致；解析开头“正确答案：ACD。”。
- 完整性与干扰项：A、C、D 均为正确恒等变形且分解彻底；B 确错，解析用 a=3、b=1 的反例（左 8、右 4）说明。多选无漏选、无多选。
- 解析核对：对 A、C、D 的公式依据与 B 的反例均准确；与答案一致。
- 难度与范围：standard，因式分解正误辨析（含提公因式与两公式），属 keyPoints 3、4；题干标注“（多选）”；无争议、无超纲。

### 05 · `qb-v1-jext-math-integral-expressions-05`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A 一致；解析开头“正确答案：A。”。
- 唯一性与干扰项：整体因式分解 `ab(a+b)^2` 后代入得 −12；B=12、C=−6、D=6 均错。Node 用满足条件的 a=3、b=−1 代入原式得 −12。答案唯一。
- 解析核对：提取公因式 ab 与完全平方公式、整体代入步骤完整；对 B（符号）、C（漏一个 `(a+b)` 因式）、D 的错因有说明；指出“不必分别求 a、b”，与整体代入思路一致。
- 难度与范围：challenge，需先因式分解再整体代入，属 keyPoints 3、4、5；无条件不足或争议；无图、自包含。

## 元数据核对

- **标识与计划**：`id`、`categoryId`、`title` 与 `taxonomy-plan.json` 完全一致；`level: basic`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: []` 合理；`summary` 准确；`keyPoints` 5 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖同底数幂乘除、幂的乘方、积的乘方、整式乘除、平方差/完全平方公式、提公因式与公式法分解、化简求值与整体代入；`avoid` 排除超初中多项式除法、复杂十字相乘、高次方程、无理数背景分解。题 01 对应幂运算，02、04 对应因式分解，03 对应化简求值，05 对应整体代入，5 条 keyPoints 均有题目对应，**全部在 scope 内**，与 avoid 无冲突。
- 元数据无明显错误；未发现题目超纲、条件依赖图形或表述与范围不一致。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为数学分类第 2 个知识点。按指南第 5 节公式：01 应为 C、02 应为 D、04 应为 ACD、05 应为 A；实际答案分别为 C、D、ACD、A，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、3 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：ACD。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–4 个；题 ID 为 `qb-v1-jext-math-integral-expressions-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-math-real-numbers,jext-math-integral-expressions,jext-math-fractions-radicals,jext-math-equations,jext-math-inequalities,jext-math-linear-functions,jext-math-inverse-proportion,jext-math-quadratic-functions`，结果 **PASS（0 error，0 warning）**，覆盖 8/8 个知识点、40 题；本点 5 题全部计入。

## 修复与复核

无需修复。5/5 题 verified，无 issue；本轮仅写入 `reports/verification/` 下 8 份数学验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。复核方式：对当前文件重新读取并复核独立核算与只读校验，结果一致。验证者：jext-v1-math-a；复核日期：2027-01-01。
