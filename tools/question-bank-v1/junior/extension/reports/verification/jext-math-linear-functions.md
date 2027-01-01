# 验证记录 · 一次函数（jext-math-linear-functions）

- 验证者：jext-v1-math-a
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-math-linear-functions.json`、`bank/points/jext-math-linear-functions.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立写下答案与关键步骤，并用 Node 实际求解、分类枚举与距离核算；随后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布与范围。验证期间未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **C**。`y=−x+2` 中 k=−1<0、b=2>0；与 y 轴交于 (0,2)、与 x 轴交于 (2,0)，图象经过第一、二、四象限，不经过第三象限。Node 取 x=−1、0、1、3 得 y=3、2、1、−1，对应第二、一、四象限。C 正确。
- **02（single/standard）**：独立答案 **D**。斜率 `k=(3−(−1))/(1−(−1))=4/2=2`；代入 (1,3)：`3=2×1+b` → b=1，故 `y=2x+1`。Node 核对 A 在 A 点得 1、B 在 A 点得 −1、C 在 B 点得 1，均不经过两点；D 满足两点。
- **03（short/standard）**：独立答案 **（1）y=2x−3；（2）(3/2, 0)；（3）9/4**。由 y 轴交点 (0,−3) 得 b=−3；代入 (2,1) 得 `1=2k−3` → k=2。令 y=0：`2x−3=0` → x=3/2。两交点为 (3/2,0) 与 (0,−3)，直角三角形两条直角边长 3/2、3，面积 `1/2×3/2×3=9/4`。Node 检验 k=2、b=−3，x 截距 1.5，面积 2.25。
- **04（multi/standard）**：独立答案 **CD**。`y=−2x+4` 中 k=−2<0，y 随 x 增大而减小，A 错误；b=4>0，与坐标轴交于 (0,4)、(2,0)，经过第一、二、四象限，B 错误；与 x 轴交于 (2,0)，C 正确；x>2 时 `−2x+4<0`，D 正确。Node 取 x=0、1、2、3 得 4、2、0、−2，验证 C、D。
- **05（single/challenge）**：独立答案 **A（4 个）**。令 y=0 得 A(8,0)；令 x=0 得 B(0,6)；AB=√(8²+6²)=10。设 P(p,0)，p≠8，PA=|p−8|，PB=√(p²+36)。分类：①PA=PB：`(p−8)²=p²+36` → p=7/4，得 (7/4,0)；②PA=AB=10：p=18 或 −2，得 (18,0)、(−2,0)；③PB=AB=10：`p²+36=100` → p=±8，p=8 与 A 重合应舍去，得 (−8,0)。共 4 个互异点，且均与 A、B 构成非退化等腰三角形。Node 在 x 轴上步长 0.25 穷举，得 p=−8、−2、7/4、18 共 4 个。B=3（漏 PA=PB）、C=5（多计 p=8）、D=6 均错。

## 对照结果

### 01 · `qb-v1-jext-math-linear-functions-01`

- 结论：**verified**
- 答案一致：`answer=["C"]`，与独立答案 C 一致；`explanation` 以“正确答案：C。”开头。
- 唯一性与干扰项：k<0、b>0 决定经过第一、二、四象限；A、B 含第三象限，D 漏第一象限。C 唯一。
- 解析核对：符号判断、两截距、象限结论与选项逐项排除均正确；与答案一致。
- 难度与范围：basic，一次函数图象与象限的直接判断，属 keyPoints 1；题干自包含、无图。

### 02 · `qb-v1-jext-math-linear-functions-02`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D 一致；解析开头“正确答案：D。”。
- 唯一性与干扰项：两点确定 k=2、b=1；A 不经过 A(1,3)，B 不经过 A，C 不经过 B(−1,−1)；D 唯一，Node 代入验证。
- 解析核对：待定系数法列方程、解出 k、b 并代回两点检验；干扰项排除正确；与答案一致。
- 难度与范围：standard，待定系数法求一次函数解析式，属 keyPoints 2；题干自包含、无图。

### 03 · `qb-v1-jext-math-linear-functions-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，三问答案与独立答案一致（y=2x−3；(3/2,0)；9/4）；解题过程与 `explanation` 一致。
- 评分要点核对：①由 y 轴交点得 b=−3 1 分；②代入求 k=2 并写解析式 2 分；③求 x 轴交点坐标 2 分；④识别直角边并求面积 2 分；⑤规范完整 1 分；合计 8 分。第（2）问只写横坐标扣 1 分、第（3）问等价方法同等给分，可操作。
- 解析核对：思路（待定系数、令 y=0、两坐标轴围成直角三角形）、易错点（把纵坐标当 k、令 x=0 求 x 轴交点、忘绝对值或漏乘 1/2）、检验均正确。
- 难度与范围：standard，含三小问的待定系数、截距与面积，属 keyPoints 2、3；无图、自包含；三小问条件充分。

### 04 · `qb-v1-jext-math-linear-functions-04`

- 结论：**verified**
- 答案一致：`answer=["C","D"]`，与独立答案 CD 一致；解析开头“正确答案：CD。”。
- 完整性与干扰项：A、B 确错（k<0 递减、图象经过第一、二、四象限）；C 由 y=0 得 x=2，正确；D 由递减性且 x=2 时 y=0 得 x>2 时 y<0，正确。多选无漏选、无多选。
- 解析核对：增减性、象限、交点、不等式关系逐项说明，与答案一致。
- 难度与范围：standard，一次函数性质与方程/不等式关系，属 keyPoints 1、3、4；题干标注“（多选）”；不涉及分段函数；无图、自包含。

### 05 · `qb-v1-jext-math-linear-functions-05`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A 一致；解析开头“正确答案：A。”。
- 唯一性与干扰项：三类等腰情形分别解得 p=7/4；p=18、−2；p=−8（p=8 舍去），共 4 个；Node 穷举验证数值与个数。B=3、C=5、D=6 均错；解析对 B（漏 PA=PB）、C（计入与 A 重合的 p=8）的说明与分类吻合。
- 解析核对：求 A、B 坐标与 AB 长、设 P、勾股定理表示 PA、PB、三种等腰情形分类、排除退化、计数结论均正确完整；与答案一致。
- **条件充分性与唯一性**：直线与两轴交点唯一确定 A、B；“P 在 x 轴上且异于 A”保证 P 不与 A 重合，从而三角形非退化；“等腰”分 PA=PB、PA=AB、PB=AB 三种且无遗漏；唯一重复候选 p=8 被“异于 A”排除。四点互异，答案唯一为 4 个。条件充分，无需额外限制。
- 难度与范围：challenge，一次函数坐标几何+等腰三角形存在性分类讨论，属 keyPoints 2、3、5；分类结果排除退化情形，符合 avoid；全部条件文字给出，不依赖图形；勾股定理属初中范围，未超纲。

## 元数据核对

- **标识与计划**：`id`、`categoryId`、`title` 与 `taxonomy-plan.json` 完全一致；`level: basic`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: ["junior-math-linear-system"]`，该 ID 在 v1 `junior-math` 题库中真实存在；`summary` 准确；`keyPoints` 5 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖一次函数（含正比例函数）概念、图象与性质、待定系数法、平移与交点、与一元一次方程/不等式的关系、坐标轴围成图形与等腰三角形存在性；`avoid` 排除分段函数复杂建模、含绝对值的一次函数、复杂平移、依赖图形、退化情形。题 01 对应 k、b 与象限，02、03 对应待定系数与交点/面积，04 对应性质、方程与不等式，05 对应坐标几何分类，5 条 keyPoints 均覆盖，**全部在 scope 内**，与 avoid 无冲突。
- **抽样说明（不构成 issue）**：scope 中的“图象的平移”与“正比例函数”未在 5 题中直接单独设题；题 02、03 的函数均非正比例，平移未考。此为 5 题抽样限制，元数据本身准确，题目未超纲，不影响 verified。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为数学分类第 6 个知识点。按指南第 5 节公式：01 应为 C、02 应为 D、04 应为 CD、05 应为 A；实际答案分别为 C、D、CD、A，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、2 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：CD。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–5 个；题 ID 为 `qb-v1-jext-math-linear-functions-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-math-real-numbers,jext-math-integral-expressions,jext-math-fractions-radicals,jext-math-equations,jext-math-inequalities,jext-math-linear-functions,jext-math-inverse-proportion,jext-math-quadratic-functions`，结果 **PASS（0 error，0 warning）**，覆盖 8/8 个知识点、40 题；本点 5 题全部计入。

## 修复与复核

无需修复。5/5 题 verified，无 issue；本轮仅写入 `reports/verification/` 下 8 份数学验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。复核方式：对当前文件重新读取并复核独立核算与只读校验，结果一致。验证者：jext-v1-math-a；复核日期：2027-01-01。
