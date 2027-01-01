# 验证记录 · 三角形与全等（jext-math-triangles-congruence）

- 验证者：jext-v1-math-b
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-math-triangles-congruence.json`、`bank/points/jext-math-triangles-congruence.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立写下答案与关键步骤，并用 Node 做三角形不等式检验、折叠坐标构造、全等反例数值核算、倍长中线范围验证；随后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布、条件充分性与范围。验证期间未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **A**。三边能组成三角形当且仅当两短边之和大于最长边：A 中 `3+4=7>5`，能组成；B 中 `1+2=3`，C 中 `2+3=5<6`，D 中 `4+5=9<10`，均不能。Node 逐项核对。
- **02（single/standard）**：独立答案 **B（30°）**。AB=AC、∠A=40° ⇒ ∠ABC=∠C=70°。折叠得 △BCD≌△BED，BD 平分 ∠ABC，故 ∠CBD=35°；在 △BCD 中 ∠BDC=180°−70°−35°=75°，于是 ∠BDE=75°；D 在 AC 上，∠ADE+∠EDB+∠BDC=180°，∠ADE=180°−75°−75°=30°。Node 坐标验证：取 AB=AC=1，A(0,0)、B(1,0)、C(cos40°,sin40°)，角平分线交点 D 的 AD≈0.5938<1，折叠后 E≈(0.3160,0) 确在边 AB 上；算得 ∠ABC=70°、∠CBD=∠ABD=35°、∠BDC=75°、∠ADE=30°，条件可实现且 D、E 唯一。
- **03（short/standard）**：独立答案：**（1）SSS 证 △ABC≌△DEF；（2）由对应角 ∠ABC=∠DEF 及 A、D 同侧得同位角相等，故 AB∥DE**。由 B、E、C、F 依次共线，BC=BE+EC、EF=EC+CF，又 BE=CF ⇒ BC=EF；配合 AB=DE、AC=DF，SSS 得 △ABC≌△DEF。Node 数值验证：取 B(0,0)、E(1,0)、C(2.5,0)、F(3.5,0)、A(0.8,2)，构造 D(1.8,2)，则 AB=DE≈2.1541、AC=DF≈2.6249、BC=EF=2.5，∠ABC=∠DEF≈68.1986°，且 AB∥DE。
- **04（multi/standard）**：独立答案 **ABD**。AD 平分 ∠BAC、DE⊥AB、DF⊥AC ⇒ ∠EAD=∠FAD、∠AED=∠AFD=90°，AD 公共 ⇒ △AED≌△AFD（AAS），故 AE=AF、DE=DF、∠ADE=∠ADF，A、B、D 恒成立。C 不一定：取锐角三角形 AB=5、AC=6、∠A=60°（BC=√31≈5.5678，最大边平方 36<25+31=56，为锐角三角形），算得 DE=DF=15√3/11≈2.3619，而 BE=10/11≈0.9091、CF=21/11≈1.9091，BD=5√31/11≈2.5308、CD=6√31/11≈3.0370，△BDE 与 △CDF 不全等 ⇒ C 错。
- **05（single/challenge）**：独立答案 **C（1<AD<5）**。延长 AD 到 E 使 DE=AD，连 BE；由 BD=CD、∠BDE=∠CDA、DE=DA 得 △BDE≌△CDA（SAS），故 BE=CA=4。在 △ABE 中 AB=6、BE=4、AE=2AD，由三边关系 6−4<2AD<6+4 ⇒ 1<AD<5。Node 核算：由中线公式 BD²=26−AD²、BC=2BD，△ABC（边长 6、4、BC）须满足 2<BC<10 ⇔ 1<BD<5 ⇔ 1<AD<5；AD=0.9 时 BC≈10.038 不成立，AD=1.1/2.5/4.9 均可构成三角形，AD=1、5 分别退化为 BC=10、BC=2，AD=5.1 无实解。区间内每个值均可构造，端点取不到。

## 对照结果

### 01 · `qb-v1-jext-math-triangles-congruence-01`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A 一致；解析以“正确答案：A。”开头。
- 唯一性与干扰项：A 满足 3+4>5；B（1+2=3）、C（2+3=5<6）、D（4+5=9<10）均不满足两边之和大于第三边，A 唯一；解析对 B、C、D 的判断准确。
- 解析核对：逐项用两短边之和与最长边比较，逻辑与结论正确。
- 难度与范围：basic，三边关系直接判断，对应 keyPoints 1；题干自包含、无图。

### 02 · `qb-v1-jext-math-triangles-congruence-02`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案 B（30°）一致；解析以“正确答案：B。”开头。
- 唯一性与干扰项：坐标构造确认 D、E 存在且唯一，∠ADE=30°；A（40°）为顶角 ∠A，C（35°）为 ∠CBD，D（70°）为底角 ∠C，均非所求，B 唯一；解析对 A、C、D 的错因说明准确。
- 解析核对：等腰底角 70°→折叠得 BD 平分→∠CBD=35°→∠BDC=75°→∠BDE=75°→平角求 30°，步骤完整；折叠对应关系（C↔E、B、D 不动）与 △BCD≌△BED 表述正确。
- 难度与范围：standard，折叠+等腰+全等性质两步以上推理，对应 keyPoints 1、4；无相似、三角函数或圆，条件全部文字给出，无图。

### 03 · `qb-v1-jext-math-triangles-congruence-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，第（1）问由 BE=CF 加公共线段 EC 推 BC=EF，再按 SSS 规范给出三组对应边；第（2）问由全等得 ∠ABC=∠DEF，结合 A、D 同侧判同位角相等得 AB∥DE。与独立证明一致；赋值核对边长与角相等。
- 评分要点核对：①推 BC=EF 2 分；②SSS 规范判定 2 分；③得对应角相等 2 分；④结合同侧说明同位角、得平行 2 分，合计 8 分，可操作；注明等价书写/判定同等给分。
- 解析核对：指出公共线段 EC 的转化作用、同侧条件对角位置的作用，以及把 ∠ABC 误对应为 ∠DFE 的易错点；与参考证明一致。
- 难度与范围：standard，SSS 全等证明+平行线判定，对应 keyPoints 2、3；无超纲定理；条件充分（B、E、C、F 依次排列保证 BC=BE+EC、EF=EC+CF），结论成立。
- 条件充分性与唯一性：A、D 在同侧保证同位角位置；若不给出同侧，平行结论的角位置不明确。题设完整，证明目标唯一。

### 04 · `qb-v1-jext-math-triangles-congruence-04`

- 结论：**verified**
- 答案一致：`answer=["A","B","D"]`，与独立答案 ABD 一致；解析以“正确答案：ABD。”开头。
- 完整性与干扰项：由 AAS 全等可得 A、B、D；C 需额外条件（BD=CD 或 BE=CF 等），反例 AB=5、AC=6、∠A=60° 为锐角三角形且 △BDE 与 △CDF 对应边不相等，C 确错。多选无漏选、无多选。
- 解析核对：AAS 条件（∠AED=∠AFD、∠EAD=∠FAD、AD 公共）列出完整；对 C 的“还需 BD=CD 或 BE=CF 等条件”“未给 AB=AC”说明与反例一致。
- 难度与范围：standard，角平分线+垂线构造全等与多选辨析，对应 keyPoints 3、4；“锐角”保证垂足 E、F 落在边上，条件充分；无超纲内容，无图。

### 05 · `qb-v1-jext-math-triangles-congruence-05`

- 结论：**verified**
- 答案一致：`answer=["C"]`，与独立答案 C（1<AD<5）一致；解析以“正确答案：C。”开头。
- 唯一性与干扰项：倍长中线得 BE=AC=4，三边关系 2<2AD<10 得 1<AD<5；D=1 或 5 时 A、B、E 共线退化，不能取等，B 错；A 是 AE=2AD 的范围，D 缺少下界，均错。解析还给出“区间内每个值可构造”的说明，与 Node 检验一致，C 唯一。
- 解析核对：SAS 全等（BD=CD、∠BDE=∠CDA、DE=DA）对应正确；三边关系与反例构造准确；干扰项 A、B、D 的错因说明与数值核对一致。
- 难度与范围：challenge，倍长中线辅助线+全等+三边关系求范围，对应 keyPoints 5；不涉及相似、三角函数、圆；条件充分、范围严格，答案唯一；无图。

## 元数据核对

- **标识与计划**：`id`、`categoryId`、`title` 与 `taxonomy-plan.json` 完全一致；`level: basic`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: ["junior-math-congruent-triangles"]`，该 ID 在 v1 `junior-math` 题库中真实存在；`summary` 准确；`keyPoints` 5 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖内角和/外角/三边关系、全等性质与 SSS/SAS/ASA/AAS/HL、对应顶点规范书写、角平分线/中线/高线/折叠全等模型、倍长中线与范围；`avoid` 排除全等与相似/三角函数/圆综合、复杂辅助线、正弦定理与余弦定理、依赖图形和尺规作图操作。题 01 对应 keyPoints 1；02 对应 4；03 对应 2、3；04 对应 3、4；05 对应 5，**5 条 keyPoints 均有覆盖**，全部在 scope 内；未使用正弦/余弦定理，未涉及相似、三角函数或圆，符合 avoid。
- 元数据无明显错误；几何条件全部文字给出，无图依赖。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为数学分类第 9 个知识点。按指南第 5 节公式：01 应为 A、02 应为 B、04 应为 ABD、05 应为 C；实际答案分别为 A、B、ABD、C，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、3 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：ABD。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–4 个；题 ID 为 `qb-v1-jext-math-triangles-congruence-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对，未见 `\\(`、`\\[`、`§` 等格式问题；题干无“如图”类依赖。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-math-triangles-congruence,jext-math-pythagorean,jext-math-similarity-trigonometry,jext-math-quadrilaterals,jext-math-circles,jext-math-transformations-views,jext-math-statistics-probability,jext-math-modeling`，结果 **PASS（0 error，0 warning）**，覆盖 8/8 个知识点、40 题；本点 5 题全部计入。

## 修复与复核

无需修复。5/5 题 verified，无 issue。复核方式：对当前文件重新读取并复核独立核算、逐题对照与只读校验，结果一致；验证前后本点 bank/meta 文件内容未变。本轮仅写入 `reports/verification/` 下 8 份数学验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。验证者：jext-v1-math-b；复核日期：2027-01-01。
