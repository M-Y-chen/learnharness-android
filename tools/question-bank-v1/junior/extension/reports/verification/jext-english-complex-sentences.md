# 验证记录 · 并列句与复合句（jext-english-complex-sentences）

- 验证者：jext-v1-english-b（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-english-complex-sentences`（分类：`jext-english` 英语；分类内序号 n=7）
- 题目：5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）
- 结论：**通过（5/5 题 verified，无 issue）**
- 问题清单：无

## 独立求解摘要

复核方法：先只读元数据、题干与选项（第 03 题只读题干），独立写下答案与依据；全部盲解完成后再读取 `answer`、`reference`、`explanation` 逐题对照。以下为独立求解记录。

- `qb-v1-jext-english-complex-sentences-01`：独立答案 **B**。后半句 `because they are both busy with work` 说明父母两人都忙，都不能送“我”，用 `neither...nor...`；A `both...and...`、C `either...or...`、D `not only...but also...` 都表示至少一人能送，与“两人都忙”矛盾。
- `qb-v1-jext-english-complex-sentences-02`：独立答案 **A**。`could you tell me` 后接宾语从句，须用陈述语序；答语“乘 8 路公交车，第三站下车”给的是路线，故问的是“怎样去城市博物馆”。B、D 为疑问语序；C 语序正确但问位置，与答语不匹配。
- `qb-v1-jext-english-complex-sentences-03`：独立答案：（1）`The teacher spoke slowly so that the students could understand her.`（2）`Although I was tired after the long walk, I still helped my mother cook dinner.`（3）`The boy who is wearing a blue jacket is my cousin.`（4）`I'm not sure whether they will hold the sports meeting next week or not.` 依据：（1）`so that` 引导目的状语从句，`could understand` 与主句过去时呼应；（2）`although` 引导让步状语从句，主句不再加 `but`；（3）`who` 指人并在从句中作主语，`is wearing` 保持原时态；（4）`whether ... or not` 引导宾语从句，用陈述语序 `they will hold`。
- `qb-v1-jext-english-complex-sentences-04`：独立答案 **ABC**。A 中 `although` 引导让步状语从句，主句不加 `but`，正确；B 中 `who` 指 `the girl` 并在从句中作主语，正确；C 中 `where` 引导宾语从句且用陈述语序，正确；D 中 `because` 与 `so` 同时使用，错误。
- `qb-v1-jext-english-complex-sentences-05`：独立答案 **D**。老师鼓励为演讲比赛紧张的学生，`You will feel nervous ______ you prepare well.` 应表达“除非准备充分，否则会紧张”；后文“练得越多越自信”、比赛时平静、比赛顺利印证这一条件关系。`unless` 相当于 `if ... not`；A `though`、B `because`、C `if` 都与“准备充分就不紧张”的语境相反或不符。

## 对照结果

- `qb-v1-jext-english-complex-sentences-01`：**verified**。`answer=["B"]`，与独立答案一致。“两人都忙”排除 A、C、D，B 唯一；解析说明 `neither...nor...` 的“两者都不”义与就近原则，并逐项排除干扰项，与答案一致；`single/basic` 考并列连词语义与主谓一致，属 keyPoint 1，难度匹配。
- `qb-v1-jext-english-complex-sentences-02`：**verified**。`answer=["A"]`，与独立答案一致。B、D 违反宾语从句陈述语序；C 语法正确但答语给路线而非位置；在“选择最佳选项”的要求下 A 唯一最佳。解析与答案一致，逐项说明错因；`single/standard` 考宾语从句语序与上下文匹配，属 keyPoint 3。
- `qb-v1-jext-english-complex-sentences-03`：**verified**。`reference` 四小题均与独立答案一致，并给出（2）主从句换位、（4）`whether or not` 的等价形式；评分要点共 4 分、每小题 1 分，逐题列明连接词、语序、时态与标点要求，并声明等价表达给分，可操作。解析按“思路/易错点”说明，与答案一致；第（3）题 `who` 指人并在从句作主语，符合 keyPoint 4；整题覆盖 keyPoints 2–4，`short/standard` 难度合适。
- `qb-v1-jext-english-complex-sentences-04`：**verified**。`answer=["A","B","C"]`，与独立答案一致，题干标注“（多选）”。A、B、C 语法与句意均正确，D 中 `because` 与 `so` 不能连用；三个正确项完整，无漏选、多选争议。解析逐项判断并指出 D 的修改办法，与答案一致；`multi/standard` 属 keyPoints 2–5。
- `qb-v1-jext-english-complex-sentences-05`：**verified**。`answer=["D"]`，与独立答案一致。`unless` 使句意为“除非准备充分，否则会紧张”，与后文练习后平静、比赛顺利相合；`if` 会把逻辑变成“准备充分反而紧张”，`because`、`though` 不符老师鼓励意图，D 唯一。解析说明 `unless` 等价于 `if ... not` 并结合后文，与答案一致；`single/challenge` 需跨句整合老师话语与后续结果，属 keyPoint 2，挑战难度恰当，小短文自足、语体自然。

### 核对说明（不构成 issue）

- 第 01 题谓语是情态动词 `can`，单复数同形，因此“就近原则”在本句不产生可观察的形态差异，题目实际主要考 `neither...nor...` 的语义；解析的规则表述本身正确，答案与唯一性不受影响。
- 第 02 题 C “where the city museum is” 语法正确，但在“问路—指路”对话中，答语 “Take Bus No. 8 and get off at the third stop.” 回答的是“怎样去”，不是“在哪里”；A 是唯一最佳项，题干“选择最佳选项”的限定消除了潜在争议。

## 元数据核对

- **标识与字段**：`taxonomy/points/jext-english-complex-sentences.json` 的 `id`、`categoryId=jext-english`、`title=并列句与复合句` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 6 个（并列句、复合句、状语从句、宾语从句、定语从句、并列连词），在 2–6 个范围内；`keyPoints` 5 条；`v1Links=[]` 合理；`summary/scope/avoid` 齐全，无 TODO、待补充、外链、图片或占位内容。
- **scope 与题组**：`scope` 覆盖并列连词及主谓一致、时间/原因/条件/让步/目的/结果状语从句、宾语从句语序与引导词/时态、限制性定语从句 who/which/that/whose、`although` 与 `but`/`because` 与 `so` 不连用。题组对应：01 `neither...nor...`；02 宾语从句语序与问路；03 `so that`/`although`/`who`/`whether...or not`；04 连词规范及宾语、定语从句；05 `unless` 条件状语从句。全部在 scope 内，未出现虚拟语气、倒装、强调句、同位语/表语从句或非限制性定语从句。
- **keyPoints 覆盖**：第 1 条（01 的并列连词与主谓一致）；第 2 条（03①②、04A、05 的 so that/although/unless）；第 3 条（02、03④、04C 的宾语从句）；第 4 条（03③、04B 的 who 定语从句）；第 5 条（03②、04D 的 although 不与 but、because 不与 so 连用）。无覆盖缺口。
- **avoid 核对**：未考冷僻连词、术语记忆、虚拟语气或非限制性定语从句；句子与短文自包含、无图片依赖；英语自然，如 `although ... still ...` 并用符合现代英语用法（不与 `but` 连用）。

## 格式、规则与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`，符合基线；ID 为 `qb-v1-jext-english-complex-sentences-01` 至 `-05`。
- 选择题均为 A–D 四个互异选项、单选答案 1 项；04 题干含“（多选）”，答案 3 项且按字母序；无“以上都对/以上都不对”等组合项。03 为 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀与答案一致：01“正确答案：B。”、02“正确答案：A。”、04“正确答案：ABC。”、05“正确答案：D。”，均说明正确理由并解释主要干扰项；题面无答案泄露、禁用词、外链、图片、品牌或真实隐私。
- 答案分布按分类内序号 n=7 核对：01 应为 B、02 应为 A、04 应为 ABC、05 应为 D，实际一致；01/02/05 答案 B/A/D 互不相同。`tags` 为 4–5 个、`source="原创"`、`generatedAt="2027-01-01"`；JSON 为 UTF-8、无 BOM、LF、2 空格缩进、无制表符。
- 只读运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-english-complex-sentences,jext-english-cloze,jext-english-reading,jext-english-dialogue,jext-english-task-reading,jext-english-writing`：**PASS（0 error），warning 0**；覆盖 6/6 个知识点、30 题（single 17 / multi 6 / short 7；basic 6 / standard 18 / challenge 6），本点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。

## 修复与复核

无需修复（本点 0 issue，无需写手修改）。复核方式：对当前 `bank/points/jext-english-complex-sentences.json` 与对应元数据逐题对照，并只读运行上述校验；2027-01-01 结果 PASS（0 error，0 warning），本记录与当前文件内容一致。验证者：jext-v1-english-b；复核日期：2027-01-01。
