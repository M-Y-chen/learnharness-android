# 验证记录 · 名词、代词与冠词（jext-english-nouns-pronouns）

- 验证者：jext-v1-english-a（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-english-nouns-pronouns`（分类：`jext-english` 英语）
- 题目：5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）
- 结论：通过（5/5 题 verified，无 issue）
- 问题清单：无

## 独立求解摘要

复核方法：先只读范围元数据、题干与选项（第 03 题只读题干），独立写下答案与依据；全部盲解完成后再读取 `answer`、`reference`、`explanation` 逐题对照。以下为独立求解记录。

- `qb-v1-jext-english-nouns-pronouns-01`：独立答案 **C**。hour 读 /ˈaʊə(r)/，以元音音素开头，“大约一小时”用 an hour；a 用于辅音音素前，the 表特指，hour 为单数可数名词不能零冠词。
- `qb-v1-jext-english-nouns-pronouns-02`：独立答案 **D**。空格作主语且后无名词，指“她的书包”，用名词性物主代词 Hers（= Her schoolbag）；Her 后须接名词，She 表示人，She's = She is，均不符合。
- `qb-v1-jext-english-nouns-pronouns-03`：独立答案：(1) **an**（old 以元音音素开头，首次提到“一位老妇人”）；(2) **her**（作 thanked 的宾语，用 she 的宾格，指上前帮忙的 Mia）；(3) **a**（small 以辅音音素开头，首次提到“一只小木船”）；(4) **toys**（some 后接可数名词复数）；(5) **our**（修饰名词短语 first time，用形容词性物主代词）。
- `qb-v1-jext-english-nouns-pronouns-04`：独立答案 **ACD**。A 中 children 是 child 的复数，a boy and a girl 作同位语，正确；B 中 sheep 复数同形，sheeps 错误；C 中 each of + 复数名词作主语，谓语用单数 has，正确；D 中 advice 不可数，some advice 正确，on how to learn English well 作后置定语。故 B 排除。
- `qb-v1-jext-english-nouns-pronouns-05`：独立答案 **A（mine）**。表姐带着自己戴围巾的照片来认领，并说“I thought I would never see it again”，说明围巾就是她本人的；直接引语中说话人正是失主，应说“It's mine”。hers 只在转述（She said it was hers）或他人指称她时成立，不能用于失主本人的直接引语；yours、theirs 与语境不符。

## 对照结果

- `qb-v1-jext-english-nouns-pronouns-01`：**verified**。`answer=["C"]`，与独立答案一致。hour 的 h 不发音，以元音音素 /aʊ/ 开头，故用 an；a（辅音音素前）、the（特指）、不填（单数可数名词缺限定词）均错，唯一性成立。解析说明读音依据并逐项排除；`single/basic` 属 keyPoint 2，难度恰当。
- `qb-v1-jext-english-nouns-pronouns-02`：**verified**。`answer=["D"]`，与独立答案一致。空格为主语，Hers 相当于 Her schoolbag，句意“她的（书包）是椅子上那个蓝色的”；Her 缺中心名词，She 指人，She's 造成“She is is…”结构错误，唯一性成立。解析与答案一致，覆盖主要干扰项；`single/standard` 需要代词句法位置与省略判断，属 keyPoints 3、4；对话英语自然。
- `qb-v1-jext-english-nouns-pronouns-03`：**verified**。`reference` 五空与独立答案逐项一致：an、her、a、toys、our。每空唯一：old 前用 an；thanked 后作宾语用 her；small 前用 a；some 后 toys 用复数；first time 前用 our。评分要点“每空 1 分，共 5 分；冠词、代词或词形错误、拼写错误均不得分”可操作；解析逐空说明并指出易错点，与参考答案一致。`short/standard` 覆盖冠词、代词、名词复数（keyPoints 1、2、4），语篇自包含、英语自然。
- `qb-v1-jext-english-nouns-pronouns-04`：**verified**。`answer=["A","C","D"]`，与独立答案一致，题干以“（多选）”明确标注。A 同位语结构正确；C each of + 复数名词用单数 has；D advice 不可数、some advice 正确；B sheeps 错误。三个正确项完整，无漏选或多选。解析逐项正确说明，`multi/standard` 属 keyPoints 1、5。
- `qb-v1-jext-english-nouns-pronouns-05`：**verified**。`answer=["A"]`，与独立答案一致；边界点评估见下节。解析明确“说话人正是围巾主人，用 mine”，并解释 hers 与说话人身份不符，yours/theirs 与语境不符，与答案一致；`single/challenge` 属 keyPoints 3、4、5。

### 边界点独立评估（写手提示：第 05 题“It's mine”）

- **直接引语的人称**：不构成歧义。题干为 `“It's ______,” she said with a big smile.`，是表姐（cousin）本人的直接引语。她带着自己戴围巾的照片来认领，又说“I thought I would never see it again”，围巾的所有者就是说话人自己，故只能用第一人称名词性物主代词 **mine**。
- **hers 为何不成立**：hers 表示“她的（围巾）”，用于第三人称指称；在直接引语中若说“It's hers”，等于表姐以第三人称指自己或指另一位女性，与说话人身份以及“I thought I would never see it again”所表达的失而复得心情不符。hers 只适合转述句“She said it was hers”或由别人说“It's hers”。C（yours）、D（theirs）与任何语境线索都不相符。因此 A 是唯一正确项，而非“mine/hers 都说得通”。
- **盲解与干扰强度**：盲解初判时，我曾被“围巾属于表姐（第三人称女性）”这一线索引向 B（hers）；复核直接引语中“she said”的说话人就是表姐本人后，在打开答案字段前改判 A（mine）。这说明 B 是强干扰项但确实错误，题目考的正是直接引语的人称转换，区分度良好。
- **范围与难度**：属 keyPoint 3“名词所有格与名词性物主代词的对应理解”和 keyPoint 4“物主代词的指代对象”；语篇自包含，无图片/音频；`challenge` 难度来自语境指代与直接引语人称的综合判断，不是超纲知识。
- **结论**：不构成歧义，A 唯一，解释与评分依据充分，**verified**。

### 核对说明（不构成 issue）

- 第 03 题 (2) 的 her 指代上前帮忙的 Mia：前句“Mia ran over and helped her. The woman thanked her…”中，the woman 为主语、her 为另一女性宾语，指代清楚；题给词是 (she)，考的是 she → her 的宾格形式，不构成指代歧义。
- 第 04 题 C 与 `jext-english-sentence-patterns` 第 04 题 C 均使用“Each of the students in our class has a…”句式，但宾语分别为 a library card 与 a new dictionary，题干、选项组合与考点均不同，不属于重复题；`each` 的不定代词用法与主谓一致同时落在本点 keyPoint 5 与句型点 keyPoint 4，交叉复现合理。

## 元数据核对

- **基础字段**：`id=jext-english-nouns-pronouns`、`categoryId=jext-english`、`title=名词、代词与冠词` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 5 个（名词单复数、代词、冠词、物主代词、主谓一致）；`keyPoints` 5 条；`v1Links=[]`；`summary/scope/avoid` 齐全，无 TODO、待补充、外部链接、图片或占位内容。
- **summary/scope**：scope 覆盖可数与不可数名词、单复数与量词、名词所有格与名词性物主代词的对应、a/an 的读音依据、the 与零冠词、人称代词主宾格、形容词性与名词性物主代词、常见不定代词及主谓一致。题组对应：01 冠词 a/an；02 名词性物主代词与名词所有格对应；03 冠词、宾格代词、名词复数、形容词性物主代词；04 不规则复数、不可数名词、each 与主谓一致；05 语篇中的物主代词指代。全部在 scope 内。
- **keyPoints**：5 条可独立评分；题组覆盖第 1 条（03④、04A/B/D）、第 2 条（01、03①③）、第 3 条（02、05）、第 4 条（02、03②⑤、05）、第 5 条（04C、05），无覆盖缺口。
- **avoid**：不考名词学术分类与生僻复数、不考冠词特殊文学用法、不以英美用法差异为唯一答案、不定代词只考常见用法；题组均遵守（children、sheep、toys、advice 均为初中常见词；a/an 依据读音，英式与美式一致；each 为主谓一致常规用法）。元数据无明显错误或与题组冲突之处。

## 格式、结构与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`，符合基线；题号均为 `qb-v1-jext-english-nouns-pronouns-NN`，无重复。
- 选择题选项均为 A–D 四项且不重复；单选答案 1 项，多选答案 3 项；简答 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀均与答案一致：01“正确答案：C。”、02“正确答案：D。”、04“正确答案：ACD。”、05“正确答案：A。”，且均解释主要干扰项；无“以上都对/都不对”类组合项，题干无答案泄露；无外部图片、链接、品牌、真实隐私、代码围栏、`§`、`lh-question`、TODO 或占位内容。
- 答案分布按分类内序号 n=2 取模：01=C、02=D、04=ACD、05=A，与规定公式一致；01/02/05 三个单选答案互不相同。`tags` 3–4 个，`source="原创"`，`generatedAt="2027-01-01"`。
- 只读运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-english-phonetics-vocabulary,jext-english-nouns-pronouns,jext-english-adjectives-adverbs,jext-english-verb-tenses,jext-english-modal-nonfinite,jext-english-sentence-patterns`：**PASS（0 error），warning 0**；6/6 知识点、30 题（single 18 / multi 6 / short 6；basic 6 / standard 18 / challenge 6），本知识点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程及其他文件。

## 修复与复核

无需修复（本点 0 issue，无需写手修改）。复核方式：对当前 `bank/points/jext-english-nouns-pronouns.json` 与元数据逐题对照，并只读运行上述校验；2027-01-01 结果 PASS（0 error，0 warning），验证记录与当前文件内容一致。
