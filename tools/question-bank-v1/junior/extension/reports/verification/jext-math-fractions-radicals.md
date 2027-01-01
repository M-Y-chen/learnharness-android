# 验证记录 · 分式与二次根式（jext-math-fractions-radicals）

- 验证者：jext-v1-math-a
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-math-fractions-radicals.json`、`bank/points/jext-math-fractions-radicals.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立写下答案与关键步骤，并用 Node 数值核算；随后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布与范围。验证期间未改动题库与元数据。
- 复核更新：作者 jext-w1-math-a 修订第 02 题解析后，验证者于 2027-01-01 只读复核，更新本记录的“修订与复核”和“修复与复核”；结论不变。

## 独立求解摘要

- **01（single/basic）**：独立答案 **B**。分式值为 0 需分子为 0 且分母不为 0：`x−2=0` 得 x=2，此时分母 x+3=5≠0。x=−3 使分母为 0（无意义）；x=3 时值为 1/6≠0；x=−2 时分子为 −4≠0。Node 代入核对。
- **02（single/standard）**：独立答案 **A**。`√12=2√3`，`√27=3√3`，`√(1/3)=√3/3`；原式 `=2√3−3√3+√3/3=−√3+√3/3=−2√3/3≈−1.154701`。A=`−2√3/3`；B=`2√3/3≈1.154701`；C=`−√3≈−1.732051`；D=`−4√3/3≈−2.309401`，仅 A 相等。
- **03（short/standard）**：独立答案 **2**。`(1−1/(x+1))÷x/(x^2−1)=x/(x+1)·((x−1)(x+1)/x)=x−1`；x=3 时原式=2。定义域要求 x≠0、±1，x=3 均满足；Node 直接计算 `(3/4)÷(3/8)=2`，与化简求值一致。
- **04（multi/standard）**：独立答案 **BC**。A 错误：x=1 时分母 `x^2−1=0`，分式无意义（分子也为 0），不可能等于 0；B 正确：`x−2≥0`，即 x≥2；C 正确：`√((−5)^2)=√25=5`（或 `|−5|=5`）；D 错误：约分前提是 x≠0，`x^2/x` 虽约分为 x，但 x 不能取 0。Node 核对 √25=5。
- **05（single/challenge）**：独立答案 **D**。`a=1/(2+√3)=(2−√3)/((2+√3)(2−√3))=2−√3`；`a^2−4a+3=(a−2)^2−1=(−√3)^2−1=3−1=2`。直接代入也得 `(7−4√3)−4(2−√3)+3=2`。Node 数值 a≈0.267949、代数式=2；A≈3.464102、B=4、C≈3.732051、D=2，仅 D 正确。

## 对照结果

### 01 · `qb-v1-jext-math-fractions-radicals-01`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案 B 一致；`explanation` 以“正确答案：B。”开头。
- 唯一性与干扰项：B 使分子为 0 且分母非 0；A 使分母为 0；C 值为 1/6；D 值为 −4。A、C、D 均错，B 唯一。
- 解析核对：先列“分子为 0、分母不为 0”条件，再逐一说明 A、C、D，与答案一致。
- 难度与范围：basic，分式值为零的直接判断，属 keyPoints 1；题干自包含；无争议。

### 02 · `qb-v1-jext-math-fractions-radicals-02`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A 一致；解析开头“正确答案：A。”。
- 唯一性与干扰项：Node 核算原式≈−1.154701；B 为相反数，C 为 −√3（忽略第三项），D 为 −4√3/3；仅 A 正确。D 的确错，不影响唯一性。修订后的解析对 D 错因的说明准确（见“修订与复核”）。
- 解析核对：化简 `√12、√27、√(1/3)` 及合并过程正确；正确理由充分，A、B、C、D 的错因说明均准确；修订后 D 的错因与算式 `2√3−3√3−√3/3=−4√3/3` 一致（复核见文末）。
- 难度与范围：standard，最简二次根式与加减运算，属 keyPoints 4；无分母有理化的复杂情形；题干自包含。

### 03 · `qb-v1-jext-math-fractions-radicals-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，化简得 `x−1`、x=3 时值为 2，与独立答案一致；`explanation` 的化简与直接检验一致。
- 评分要点核对：①括号内通分得 `x/(x+1)` 2 分；②除法转乘法并分解 `x^2−1` 2 分；③约分得 `x−1` 2 分；④代入得 2 1 分；⑤规范完整 1 分；合计 8 分。注明等价方法同等给分、代入计算出错相应步骤不得分，可操作。
- 解析核对：思路（通分→除法化乘法→因式分解约分）与易错点（`1−1/(x+1)` 算错、除法未转乘、漏因式）准确；检验 `(3/4)÷(3/8)=2` 正确。
- 难度与范围：standard，分式化简求值，属 keyPoints 2、5；x=3 使 x+1=4、x²−1=8、x=3 均非 0，原式有意义，满足取值检验要求；无超纲。

### 04 · `qb-v1-jext-math-fractions-radicals-04`

- 结论：**verified**
- 答案一致：`answer=["B","C"]`，与独立答案 BC 一致；解析开头“正确答案：BC。”。
- 完整性与干扰项：A 在 x=1 时分母为 0，确错（解析指出分子虽为 0 但分式无意义，该分式值不可能为 0）；D 误在忽略 x≠0，确错；B、C 正确，答案完整。
- 解析核对：B 依据被开方数非负，C 用 `√(a^2)=|a|` 或 √25=5，A、D 的错因准确；与答案一致。
- 难度与范围：standard，分式有意义/值为零、二次根式有意义与性质、约分条件的综合辨析，属 keyPoints 1、3、5；题干标注“（多选）”；无超纲。

### 05 · `qb-v1-jext-math-fractions-radicals-05`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D 一致；解析开头“正确答案：D。”。
- 唯一性与干扰项：分母有理化得 a=2−√3；配方得 `(a−2)^2−1=2`；Node 数值核对为 2；A≈3.464、B=4、C≈3.732、D=2，D 唯一。解析对 B（配方时常数项符号错）、C（为 1/a）的说明准确。
- 解析核对：有理化、配方、直接代入三种路径结果一致；“a≈0.268 估算代数式≈0.072−1.072+3=2”可排除 A、B、C，与答案一致。
- 难度与范围：challenge，分母有理化+完全平方公式/整体代入，属 keyPoints 4、5；分母有理化限于简单共轭二次根式，符合 avoid；条件充分、答案唯一；无图、自包含。

## 元数据核对

- **标识与计划**：`id`、`categoryId`、`title` 与 `taxonomy-plan.json` 完全一致；`level: basic`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: []` 合理；`summary` 准确；`keyPoints` 5 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖分式有意义/值为零、基本性质与约分通分、四则与乘方、二次根式有意义条件、最简二次根式、乘除加减与分母有理化、化简求值及取值检验；`avoid` 排除高次分式方程、复杂根式恒等变形、复杂分母有理化、计算器近似。题 01、04 对应分式意义与性质，03 对应分式化简求值，02、05 对应二次根式化简与有理化，全部在 scope 内，5 条 keyPoints 均有覆盖。
- **抽样说明（不构成 issue）**：scope 中的“分式的乘方”未单独设题；题目容量为 5，属抽样限制，元数据本身无错误，不影响 verified。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为数学分类第 3 个知识点。按指南第 5 节公式：01 应为 B、02 应为 A、04 应为 BC、05 应为 D；实际答案分别为 B、A、BC、D，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、2 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：BC。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–4 个；题 ID 为 `qb-v1-jext-math-fractions-radicals-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-math-real-numbers,jext-math-integral-expressions,jext-math-fractions-radicals,jext-math-equations,jext-math-inequalities,jext-math-linear-functions,jext-math-inverse-proportion,jext-math-quadratic-functions`，结果 **PASS（0 error，0 warning）**，覆盖 8/8 个知识点、40 题；本点 5 题全部计入。

## 修订与复核（原非阻塞性建议，已解决）

- 原验证记录曾指出：`qb-v1-jext-math-fractions-radicals-02` 的 `explanation` 对选项 D 的错因写为“在化简 √(1/3) 时把它误当作 √3，从而算成 −√3−√3/3”。若把 √(1/3) 当作 √3，原式应为 `2√3−3√3+√3=0`，并不能得到 D 的 `−4√3/3`；D 实际对应第三项符号写错。原记录将该问题列为非阻塞性编辑建议（不构成 issue）。
- 作者修订（jext-w1-math-a）：已仅修改 `qb-v1-jext-math-fractions-radicals-02` 的 `explanation`，改为“选项 D 是把第三项 √(1/3) 前的加号误当作减号，算成 `2√3−3√3−√3/3=−√3−√3/3=−4√3/3`”。
- 复核：重新读取当前 `bank/points/jext-math-fractions-radicals.json`，并用 Node 核算：原式 `=2√3−3√3+√3/3=−2√3/3≈−1.154701`（A）；D 的算式 `2√3−3√3−√3/3≈−2.309401=−4√3/3`，B=`2√3/3`、C=`−√3`，各选项与解析一致。新解析对 D 的错因归因与算式推导均准确；Q02 的 `prompt`、`options`、`answer`、`reference`、`tags`、`source` 与首次验证一致。复核 5 题的题号、题型、答案、解析开头及第 03 题 `reference` 均与首次验证一致；元数据文件未修改（修改时间仍为 13:48:55），其余 6 个数学 bank 文件未修改；只读校验 **PASS（0 error，0 warning）**。原建议已关闭，未发现新问题。

## 修复与复核

- 首次验证结论为 5/5 题 verified、无阻断性 issue，另有 1 条非阻塞性解析文字建议；作者 jext-w1-math-a 已按建议修订。
- 修订与复核结论：仅 `qb-v1-jext-math-fractions-radicals-02` 的 `explanation` 变更（D 错因改为把第三项前的加号误当作减号，算式 `2√3−3√3−√3/3=−4√3/3`），答案 A、题干、选项、`reference` 等未变。Node 核算确认新算式正确、D 确为 `−4√3/3`；正确项 A 与 B、C、D 的错因说明均准确，解析开头“正确答案：A。”与 `answer` 一致；未发现新问题。只读校验 **PASS（0 error，0 warning）**，覆盖 8/8 点、40 题。
- 复核后维持 **通过（5/5 题 verified，无 issue）**。本轮只读复核并更新本记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件；其余 6 份数学记录未改。验证者：jext-v1-math-a；复核日期：2027-01-01。
