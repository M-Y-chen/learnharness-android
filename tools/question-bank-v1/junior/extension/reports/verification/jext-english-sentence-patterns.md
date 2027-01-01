# 验证记录 · 句子成分与基本句型（jext-english-sentence-patterns）

- 验证者：jext-v1-english-a（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-english-sentence-patterns`（分类：`jext-english` 英语）
- 题目：5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）
- 结论：通过（5/5 题 verified，无 issue）
- 问题清单：无

## 独立求解摘要

复核方法：先只读范围元数据、题干与选项（第 03 题只读题干），独立写下答案与依据；全部盲解完成后再读取 `answer`、`reference`、`explanation` 逐题对照。以下为独立求解记录。

- `qb-v1-jext-english-sentence-patterns-01`：独立答案 **C**。there be 句型表“某处有某物”，不能与 have/has 混用；be 按就近原则与最近的主语 a pen 一致，用单数 is。
- `qb-v1-jext-english-sentence-patterns-02`：独立答案 **D**。题干“The news made us very happy”结构为 S+V+O+C（made 谓语，us 宾语，very happy 宾补）。A“The soup tastes delicious”为 S+V+P；B“She gave me a nice present”为 S+V+O+O；C“The children are playing football”为 S+V+O；D“The story made the children laugh”为 make + 宾语 + 不带 to 的不定式，laugh 作宾补，同属 S+V+O+C。
- `qb-v1-jext-english-sentence-patterns-03`：独立答案：① **主语**（【The old man under the tree】是整个主语，under the tree 是其中修饰 the old man 的后置定语）；② **谓语**（cooked）；③ **宾语**（reading 的对象 a story book）；④ **表语**（tastes 为系动词，a little salty 说明主语 The soup）；⑤ **定语**（in the blue hat 修饰 The girl）；⑥ **宾语补足语**（very interesting 补充说明宾语 the story）；⑦ **状语**（happily 修饰 cleaning）。
- `qb-v1-jext-english-sentence-patterns-04`：独立答案 **CD**。A there be 应遵循就近原则，最近的主语是单数 a book，应为 There is a book and two pens…，错误；B 主语 My sister and I 为两个人，谓语应用 are，错误；C each of + 复数名词作主语，谓语用单数 has，正确；D The news 为不可数/单数主语，made 为谓语，everyone in the room 为宾语，happy 为宾补，正确。
- `qb-v1-jext-english-sentence-patterns-05`：独立答案 **A**。A 中 asked 为谓语，us 为宾语，to hand in our homework on time 补充说明 us 要做的动作，作宾补，属 S+V+O+C；B 中 sent me a postcard（me 间接宾语、a postcard 直接宾语）、C 中 brought us two cups of tea、D 中 told me an interesting story 均为双宾语 S+V+O+O。故 A 与其他三句句型不同。

## 对照结果

- `qb-v1-jext-english-sentence-patterns-01`：**verified**。`answer=["C"]`，与独立答案一致。there be 句型不能用 have/has；a pen 为最近主语，用 is；are 与最近主语单复数不一致，唯一性成立。解析说明 there be 不与 have/has 混用及就近原则，与答案一致；`single/basic` 属 keyPoint 3，难度恰当。
- `qb-v1-jext-english-sentence-patterns-02`：**verified**。`answer=["D"]`，与独立答案一致。题干与 D 均为 S+V+O+C（make + 宾语 + 形容词/不带 to 的不定式作宾补）；A 为 S+V+P，B 为 S+V+O+O，C 为 S+V+O，均不同。解析对四个选项的句型分析准确，与答案一致；`single/standard` 属 keyPoints 2、5，需区分双宾语与宾补并匹配句型。
- `qb-v1-jext-english-sentence-patterns-03`：**verified**。`reference` 七项与独立答案逐项一致：主语、谓语、宾语、表语、定语、宾语补足语（宾补）、状语。评分要点“每小题 1 分，共 7 分；术语正确或使用公认的等义表述（如‘宾语补足语’写作‘宾补’）均可给分”可操作，并说明①中 under the tree 是主语内部的后置定语、不单独计分；每处【 】成分唯一，无歧义。解析逐步说明主干与修饰关系并给出易错点（①误答定语、④误判宾语、⑥误判表语、⑦误判定语），与参考答案一致。`short/standard` 覆盖主语、谓语、宾语、表语、定语、状语、宾补（keyPoints 1、2），全部为短语层面成分，未涉及从句。
- `qb-v1-jext-english-sentence-patterns-04`：**verified**。`answer=["C","D"]`，与独立答案一致，题干以“（多选）”明确标注。A 违反 there be 就近原则；B 并列主语主谓不一致；C each of 接单数谓语 has，正确；D 为 S+V+O+C 且 news 作单数主语，正确。正确项 C、D 完整，无漏选或多选。解析逐项说明，与答案一致；`multi/standard` 属 keyPoints 2、3、4。
- `qb-v1-jext-english-sentence-patterns-05`：**verified**。`answer=["A"]`，与独立答案一致。A 为 ask sb to do 的 S+V+O+C；B、C、D 均为 give/send/tell 类双宾语 S+V+O+O，故 A 为不同句型，唯一性成立。解析准确标出各句的间接宾语与直接宾语、宾补，与答案一致；`single/challenge` 属 keyPoints 2、5，需要对四句逐一归类比较，难度恰当。

### 核对说明（不构成 issue）

- 第 03 题①中【The old man under the tree】整体作主语，under the tree 是主语内部的后置定语；评分要点已明确“不单独计分”，参考答案给“主语”正确，不构成歧义。②中【cooked】单独作谓语（句子的谓语动词），虽然后面还有宾语和状语，但括号只标出 cooked，答案“谓语”唯一。④中 a little salty 说明主语 The soup，是表语；⑥中 very interesting 说明宾语 the story，是宾补，二者不可互换。
- 第 04 题 C 与 `jext-english-nouns-pronouns` 第 04 题 C 均使用“Each of the students in our class has a…”句式，但宾语分别为 a library card 与 a new dictionary，题干、选项组合与考点均不同，不属于重复题；`each` 的不定代词用法与主谓一致同时落在本点 keyPoint 4，交叉复现合理。
- 第 04 题 D“The news made everyone in the room happy”中 news 为不可数名词（单数概念），谓语用 made（一般过去时，与单数主语一致），everyone in the room 为宾语、happy 为宾补，结构正确；不涉及复合句或从句。

## 元数据核对

- **基础字段**：`id=jext-english-sentence-patterns`、`categoryId=jext-english`、`title=句子成分与基本句型` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 5 个（句子成分、基本句型、五种基本句型、there be 句型、主谓一致）；`keyPoints` 5 条；`v1Links=[]`；`summary/scope/avoid` 齐全，无 TODO、待补充、外部链接、图片或占位内容。
- **summary/scope**：scope 覆盖主语、谓语、宾语、表语、定语、状语、宾补的识别，五种基本句型的判断/匹配/运用，there be 就近原则，以及一般现在时主谓一致。题组对应：01 there be；02 句型匹配（S+V+O+C 与 S+V+P、S+V+O+O、S+V+O）；03 七种成分识别（含定语、状语）；04 there be、主谓一致、双宾语/宾补结构；05 双宾语与宾补的句型比较。全部在 scope 内。
- **keyPoints**：5 条可独立评分；题组覆盖第 1 条（03）、第 2 条（02、05）、第 3 条（01、04A）、第 4 条（04B/C）、第 5 条（02、05），无覆盖缺口。
- **avoid**：不考并列句/复合句的从句类型与连接词、不考倒装/强调句/独立主格、不考复杂长难句、不考主语从句或形式主语 it 的扩展用法；题组均为简单句，03 中的定语/状语均为短语层面（介词短语、副词），04、05 未涉及从句或倒装，均遵守 avoid。元数据无明显错误或与题组冲突之处。

## 格式、结构与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`，符合基线；题号均为 `qb-v1-jext-english-sentence-patterns-NN`，无重复。
- 选择题选项均为 A–D 四项且不重复；单选答案 1 项，多选答案 2 项；简答 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀均与答案一致：01“正确答案：C。”、02“正确答案：D。”、04“正确答案：CD。”、05“正确答案：A。”，且均解释主要干扰项；无“以上都对/都不对”类组合项，题干无答案泄露；无外部图片、链接、品牌、真实隐私、代码围栏、`§`、`lh-question`、TODO 或占位内容。
- 答案分布按分类内序号 n=6 取模：01=C、02=D、04=CD、05=A，与规定公式一致；01/02/05 三个单选答案互不相同。`tags` 3–4 个，`source="原创"`，`generatedAt="2027-01-01"`。
- 只读运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-english-phonetics-vocabulary,jext-english-nouns-pronouns,jext-english-adjectives-adverbs,jext-english-verb-tenses,jext-english-modal-nonfinite,jext-english-sentence-patterns`：**PASS（0 error），warning 0**；6/6 知识点、30 题（single 18 / multi 6 / short 6；basic 6 / standard 18 / challenge 6），本知识点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程及其他文件。

## 修复与复核

无需修复（本点 0 issue，无需写手修改）。复核方式：对当前 `bank/points/jext-english-sentence-patterns.json` 与元数据逐题对照，并只读运行上述校验；2027-01-01 结果 PASS（0 error，0 warning），验证记录与当前文件内容一致。
