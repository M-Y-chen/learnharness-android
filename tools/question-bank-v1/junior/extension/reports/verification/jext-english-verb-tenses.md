# 验证记录 · 动词时态与语态（jext-english-verb-tenses）

- 验证者：jext-v1-english-a（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-english-verb-tenses`（分类：`jext-english` 英语）
- 题目：5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）
- 结论：通过（5/5 题 verified，无 issue）
- 问题清单：无

## 独立求解摘要

复核方法：先只读范围元数据、题干与选项（第 03 题只读题干），独立写下答案与依据；全部盲解完成后再读取 `answer`、`reference`、`explanation` 逐题对照。以下为独立求解记录。

- `qb-v1-jext-english-verb-tenses-01`：独立答案 **D**。句末 now 表示此刻正在进行，且 Please keep quiet 提供语境；主语 My sister 为第三人称单数，用 is doing。do/does 为一般现在时，did 为一般过去时，均与 now 不符。
- `qb-v1-jext-english-verb-tenses-02`：独立答案 **C**。since he moved here in 2018 表示从 2018 年持续到现在，用现在完成时；主语 Mr. Wang 为第三人称单数，用 has taught。teaches 不能体现持续；taught 与 since 的持续到现在不符；is teaching 不能与 since 引导的持续时间连用。
- `qb-v1-jext-english-verb-tenses-03`：独立答案：① **are playing**（Look! 表现在进行，The children 为复数）；② **walks**（every morning 表习惯，第三人称单数）；③ **visited**（last Sunday 表过去）；④ **is cleaned**（every afternoon 表经常，classroom 与 clean 为被动关系，一般现在时被动）；⑤ **will be built / is going to be built**（next year 表将来，library 与 build 为被动关系，一般将来时被动）。
- `qb-v1-jext-english-verb-tenses-04`：独立答案 **BCD**。A“I have finished my homework two hours ago”中 two hours ago 是明确过去时间，不能与现在完成时连用，应改为 finished，错误；B“When I got home yesterday, my mother was cooking dinner”过去时间点 + 过去进行时，正确；C“The new supermarket will be opened next month”next month + 一般将来时被动，open 在此作及物动词“开设”，正确；D“English is spoken in many countries around the world”客观事实 + 一般现在时被动，正确。
- `qb-v1-jext-english-verb-tenses-05`：独立答案 **B**。主语 The new city library 与 build 为被动关系，且 last year 是明确过去时间，用一般过去时被动 was built。A built 为主动；C has been built 为现在完成时被动，不能与 last year 连用；D is built 为一般现在时被动，与 last year 不符。

## 对照结果

- `qb-v1-jext-english-verb-tenses-01`：**verified**。`answer=["D"]`，与独立答案一致。now、Please keep quiet 共同指向正在进行的动作，is doing 唯一；do/does/did 均与语境冲突。解析说明时态、主谓一致和语境依据，与答案一致；`single/basic` 属 keyPoint 1，难度恰当。
- `qb-v1-jext-english-verb-tenses-02`：**verified**。`answer=["C"]`，与独立答案一致。since + 过去时间点从句是现在完成时的典型标志，has taught 唯一；teaches 无法表达“自 2018 年以来一直”，taught 不能与 since 的持续到现在搭配，is teaching 不能与 since 引导的持续时间连用。解析与答案一致；`single/standard` 属 keyPoints 1、2。备注见“核对说明（不构成 issue）”。
- `qb-v1-jext-english-verb-tenses-03`：**verified**。`reference` 五空与独立答案一致：are playing、walks、visited、is cleaned、will be built，并明确接受 is going to be built。①–④形式唯一；⑤的两种将来时被动形式均被评分要点接受，等价表达处理充分。评分要点“每空 1 分，共 5 分；时态、语态或拼写错误不得分”可操作；解析逐空说明时间状语、主被动与主谓一致，并注明 is going to be built 也可，与参考答案完全一致。`short/standard` 覆盖一般现在/过去/将来时、现在进行时与三类被动语态（keyPoints 1–3、5）。边界点评估见下节。
- `qb-v1-jext-english-verb-tenses-04`：**verified**。`answer=["B","C","D"]`，与独立答案一致，题干以“（多选）”明确标注。A 是唯一错误项（现在完成时 + 明确过去时间）；B 时态搭配正确；C 将来时被动正确；D 一般现在时被动正确。三个正确项完整，无漏选或多选。解析逐项说明，与答案一致；`multi/standard` 属 keyPoints 2、3、4。
- `qb-v1-jext-english-verb-tenses-05`：**verified**。`answer=["B"]`，与独立答案一致。last year 限定一般过去时，library 与 build 为被动关系，was built 唯一；A 主动语态、C 现在完成时被动（与 last year 冲突）、D 一般现在时被动均错。解析说明主被动与时间状语，与答案一致；`single/challenge` 属 keyPoints 2、3，需在语篇中综合时间线索与语态。

### 边界点独立评估（写手提示：第 03 题“两种将来时被动”）

- **⑤ 的两种正确形式**：“A new library ______ (build) in our town next year.”中，next year 表将来，library 与 build 为被动关系，标准形式为 **will be built**；**is going to be built** 同样表示将来被动（计划/即将发生），语法正确、语义通顺，也完全符合初中“be going to + be + 过去分词”的将来时被动用法。两者均不应判错。
- **评分要点是否接受等价表达**：`reference` 明确写“⑤ …用一般将来时被动语态 will be built；若写成 is going to be built 且语法正确，同样给分”，`explanation` 也注明“（is going to be built 也可）”。因此两种主流等价形式均被接受，不存在“答案只认一种、误伤合理表达”的问题。
- **其他形式核对**：“is to be built”属 be to do 的计划将来结构，语法上成立，但不是本知识点“一般将来时被动语态（will be / be going to be + 过去分词）”的目标形式，初中评分通常不要求学生以此作答，评分要点未列出不构成缺漏；“shall be built”在现代英语第三人称中少见且偏正式，亦非必需。④“The classroom ______ (clean) by Tom and Jack every afternoon.”的 be 型被动标准形式为 is cleaned，唯一；get 型被动“gets cleaned”不是本点 be + done 目标结构，不列入评分要点合理。①–③时态与形式唯一。
- **难度与范围**：①–⑤分别落在现在进行时、一般现在时、一般过去时、一般现在时被动、一般将来时被动，均属 keyPoints 1–3、5 与课程范围，无 avoid 所列时态；`short/standard` 难度合适。
- **结论**：⑤两种将来时被动均被正确接受，评分要点完整、无等价表达遗漏，**verified**。

### 核对说明（不构成 issue）

- **第 04 题 C“will be opened”**：open 可作及物动词表示“开设、开放（某场所）”，场所作主语时用被动“will be opened”是规范用法（如新超市由商家开设）；“will open”也可表达开业，但两种说法都正确，C 不因此成为错误项。题干问“use the correct tense or voice”，四个选项中只有 A 明确错误，B、C、D 均正确，答案 BCD 完整。
- **第 02 题解析表述**：解析称“taught 是一般过去时，暗示现在已不再教”，这是中考备考语境的简化说法；严格说一般过去时本身不必然表示“现在不教”，但本题的决定性依据是 since 引导的持续时间要求现在完成时，taught 无法表达“自 2018 年以来一直教”，故不影响答案与判分。属非阻断性的表述简化，不构成答案或解析错误。
- **范围枚举**：`scope` 枚举时态为“一般现在时、一般过去时、一般将来时、现在进行时和现在完成时”，未单列过去进行时；但 `keyPoints` 第 4 条明确写“正确区分过去进行时与一般过去时”，`summary` 亦为“初中常见时态”，`avoid` 未排除过去进行时。第 04 题 B 正是由 keyPoint 4 直接支持，且“when + 一般过去时，主句过去进行时”属初中常见结构，范围成立。建议（非必须、非 issue）后续可将过去进行时补入 scope 枚举，使两处表述完全一致。

## 元数据核对

- **基础字段**：`id=jext-english-verb-tenses`、`categoryId=jext-english`、`title=动词时态与语态` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 5 个（时态、被动语态、一般现在时、现在完成时、一般过去时）；`keyPoints` 5 条；`v1Links=[]`；`summary/scope/avoid` 齐全，无 TODO、待补充、外部链接、图片或占位内容。
- **summary/scope**：scope 覆盖五类常见时态的结构与时间状语、主谓一致、一般现在/过去/将来时被动语态的构成与主被动判断；题组对应：01 现在进行时；02 现在完成时；03 现在进行/一般现在/一般过去/一般现在被动/一般将来被动；04 现在完成时与过去时间冲突、过去进行时与一般过去时、一般将来被动、一般现在被动；05 一般过去被动。全部落在 scope/keyPoints 内（04B 由 keyPoint 4 覆盖，见上）。
- **keyPoints**：5 条均可独立评分；题组覆盖第 1 条（01、02、03①②③、04C/D）、第 2 条（02、04A、05）、第 3 条（03④⑤、04C/D、05）、第 4 条（04B）、第 5 条（03、05 语篇/单句中的时态语态综合），无覆盖缺口。
- **avoid**：不考过去完成时、过去将来时、现在完成进行时、现在进行时被动语态、open/sell/write 等主动表被动特殊用法，也不以虚拟语气或复杂从句时态呼应作考点；题组均遵守——未出现所禁时态；04C 的 open 是及物动词的被动，不是“主动表被动”；04B 的 when 从句是过去时间点状语，不涉及复杂时态呼应。元数据无明显错误或与题组冲突之处。

## 格式、结构与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`，符合基线；题号均为 `qb-v1-jext-english-verb-tenses-NN`，无重复。
- 选择题选项均为 A–D 四项且不重复；单选答案 1 项，多选答案 3 项；简答 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀均与答案一致：01“正确答案：D。”、02“正确答案：C。”、04“正确答案：BCD。”、05“正确答案：B。”，且均解释主要干扰项；无“以上都对/都不对”类组合项，题干无答案泄露；无外部图片、链接、品牌、真实隐私、代码围栏、`§`、`lh-question`、TODO 或占位内容。
- 答案分布按分类内序号 n=4 取模：01=D、02=C、04=BCD、05=B，与规定公式一致；01/02/05 三个单选答案互不相同。`tags` 3–4 个，`source="原创"`，`generatedAt="2027-01-01"`。
- 只读运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-english-phonetics-vocabulary,jext-english-nouns-pronouns,jext-english-adjectives-adverbs,jext-english-verb-tenses,jext-english-modal-nonfinite,jext-english-sentence-patterns`：**PASS（0 error），warning 0**；6/6 知识点、30 题（single 18 / multi 6 / short 6；basic 6 / standard 18 / challenge 6），本知识点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程及其他文件。

## 修复与复核

无需修复（本点 0 issue，无需写手修改）。复核方式：对当前 `bank/points/jext-english-verb-tenses.json` 与元数据逐题对照，并只读运行上述校验；2027-01-01 结果 PASS（0 error，0 warning），验证记录与当前文件内容一致。
