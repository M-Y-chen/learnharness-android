# 验证记录 · 七选五与语法填空（gext-english-seven-five-grammar）

- 验证者：gext-v-en3
- 日期：2027-01-01
- 知识点：`gext-english-seven-five-grammar`（模块：阅读与完形；分类：gext-english）
- 结论：通过（修复后复核：`qb-v1-gext-english-seven-five-grammar-03` 的初验问题已按 task-80 关闭；5/5 题 verified）
- 逐题结论：01、02、03（修复后复核）、04、05 均 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id`、`kind`、`difficulty`、`prompt`、`options`，遮住 `answer`、`reference`、`explanation`；03 为语法填空简答，只看题干、语篇与括号提示。完成独立答案与依据后才打开完整题目文件对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-seven-five-grammar-01`：**C**。空白后一句 `Instead of jumping out of bed the moment the alarm rings, try sitting up slowly and opening the window` 给出的是“怎样起床”的建议；C `The problem is often not the alarm but the way you get up` 把话题从“早起难”引向“起床方式”，与 `Instead of...` 和 `try...` 自然衔接。A 的 `However, some people are naturally night owls` 后文并未围绕“天生夜猫子”展开，转折无着落；B 否认早起的好处，与全文给出早起建议的意图矛盾；D 转向父母示范，脱离“学生怎样起床”的中心。
- `qb-v1-gext-english-seven-five-grammar-02`：**D（chosen）**。句中已有谓语 `were placed`，空白处需非谓语形式作 `books` 的后置定语；books 与 choose 是被动关系（书被各组挑选），且挑选已完成，用过去分词 chosen，相当于 `which were chosen`。A choose 为动词原形/谓语形式，不能直接作后置定语；B choosing 表主动或进行，成了“书在选择”；C to choose 表目的或将来，`to choose by each group` 搭配与语义均不成立。
- `qb-v1-gext-english-seven-five-grammar-03`：独立答案（初验时）：**(1) a (2) beautiful (3) clearing (4) was completed (5) faster (6) that/which (7) of (8) which (9) Although/Though/While (10) visitors**。依据：(1) `such a dry, windy place`，place 为可数名词单数，用不定冠词 a；(2) `become` 后作表语用形容词 beautiful；(3) `spend time (in) doing`，与后面 `building` 并列，用动名词 clearing；(4) garden 与 complete 为被动关系，`In June` 表过去，用一般过去时被动 was completed；(5) 后有 than，用比较级 faster；(6) 引导定语从句修饰 something，在从句中作主语，用 that/which；(7) `be proud of` 固定搭配；(8) 逗号后非限制性定语从句修饰 The roof，用 which；(9) 句首表让步，初验得 Although/Though/While；对照时进一步核对出正式文体中 **Whereas** 同样可引导让步从句，应作为等价答案接受（见初验问题）；(10) invite 后接名词宾语、指人且后文 `they` 指人，用复数 visitors。对照答案亦确认上述 10 空，且满分 15 分、每空 1.5 分。
- `qb-v1-gext-english-seven-five-grammar-04`：**BCD**。A 错：`suggest` 表“建议”时宾语从句谓语用 `(should) + 动词原形`，应为 `suggested that we (should) spend...`，不能用过去式 spent；B 对：`Having finished his homework` 为现在分词完成式作状语，逻辑主语 Tom 与 finish 为主动关系，且“完成作业”先于“出去散步”；C 对：`The reason why... was that...` 结构中 why 引导定语从句修饰 the reason、that 引导表语从句，`had missed` 表示“没赶上早班车”发生在“迟到”之前；D 对：`It was... that...` 强调句，强调地点状语 `in the school library`，去掉框架后 `I first met my best friend in the school library` 仍完整。
- `qb-v1-gext-english-seven-five-grammar-05`：**A**。空白需说明“把心里的事写下来”的目的。后文 `Once the list is on paper, your brain no longer has to keep reminding you of it` 与 `worries... waiting for you on the page instead of circling in your head` 正是“把烦恼从脑中移到纸上”的具体展开，A `not to solve the problems but simply to put them somewhere outside your head` 与之直接呼应。B 与 `write down everything that is on your mind` 矛盾，后文也未讨论条目数量；C 转向手写与手机打字比较，偏离“写下想法”的目的；D 只是重复开头所述的失眠现象，放在 `write down everything` 与 `Once the list is on paper` 之间衔接断裂。

## 对照结果

- `qb-v1-gext-english-seven-five-grammar-01`：verified。官方答案 C，与独立答案一致。解析以“正确答案：C。”开头，说明 `Instead of...` 与 `try...` 给出的“怎样起床”建议如何由 C 引出，并逐一排除 A（转折无着落）、B（否认早起益处）、D（转向父母示范）。基础单选，七选五语篇衔接；难度 basic 合适。
- `qb-v1-gext-english-seven-five-grammar-02`：verified。官方答案 D，与独立答案一致。解析说明 `were placed` 为谓语、空白需非谓语后置定语、books 与 choose 的被动关系与完成义，并解释 A/B/C 的结构或语义错误。标准单选，非谓语动词作定语；难度 standard 合适。
- `qb-v1-gext-english-seven-five-grammar-03`：**verified（修复后复核）**。初验的参考答案/评分问题已按 task-80 关闭，详见“修复与复核”。修订后核对：题干要求“每空不超过两个词；有括号的用括号内单词的正确形式，必要时注意时态和语态；无提示词的空填一个合适单词”；参考答案十空为 (1) a (2) beautiful (3) clearing (4) was completed (5) faster (6) that/which (7) of (8) which (9) Although/Though/While/Whereas (10) visitors，与独立答案一致；(9) 已接受 Whereas 并在评分与解析中说明其为正式文体的让步连词；(4) was completed 为两词，符合“不超过两个词”，且评分说明已与题干统一；满分 15 分、每空 1.5 分、10 空与其余答案均未变，可操作。
- `qb-v1-gext-english-seven-five-grammar-04`：verified。官方答案 BCD，与独立答案一致。解析以“正确答案：BCD。”开头，说明 A 的虚拟语气错误（suggest 后应为 (should) spend，不能用 spent），并解释 B 的分词完成式、C 的 `The reason why... was that...` 与过去完成时、D 的强调句结构。题干末尾标注“（多选）”，3 个正确项、按字母顺序；难度 standard（多句语法辨析）合适。
- `qb-v1-gext-english-seven-five-grammar-05`：verified。官方答案 A，与独立答案一致。解析说明 A 与后文“把烦恼放在纸上、不再在脑中打转”的呼应，并逐一排除 B（与 write down everything 矛盾）、C（偏离目的）、D（重复问题、衔接断裂）。challenge 来自对指代、复现与因果/目的逻辑的综合判断；难度 challenge 可接受，未超纲。

### 重点口径复核

- **七选五干扰句**：01 的 A 虽以 However 开头，但后文未展开“夜猫子”，转折无落点；B 与全文意图相反；D 话题转为父母。05 的 B 与 `everything` 矛盾，C 转向书写工具比较，D 只是重复问题。两个空白处的正确项均与前后句形成明确的指代/复现/逻辑衔接，干扰句不构成可接受的等价衔接，符合 avoid。
- **语法填空唯一性**：02 的 `chosen` 由 `were placed` 与被动关系唯一确定；03 各空按“词性、时态语态、非谓语、比较级、关系词、介词、让步连词、名词复数”逐空核对。(6) that/which 均接受；(8) 逗号后非限制性从句只接受 which，that 不得分；(4) In June 指向一般过去时被动 was completed，completed（漏被动）与 has been completed（与 In June 不符且超三词）不得分；(9) 接受 Although/Though/While/Whereas（均须首字母大写），But/Because/If 不得分。口径明确。
- **两词新口径复核**：修订后题干与评分统一为“每空不超过两个词”；10 个标准答案中仅 (4) was completed 为两词，其余均为一词；(1)(6)(7)(8)(9) 为无提示词空，题干仍要求“fill in one suitable word”，与学生逐词作答一致。(2) more beautiful、(5) much faster、(10) some visitors 等均在括号词之外添加比较/程度/数量修饰语，原句没有相应比较对象或数量线索，不符合“write the correct form of the word”，不作为等价答案；(4) got completed 属非正式 get-passive，本题以“using the correct tense and voice”指向标准被动，was completed 为标准答案；has been completed 为三词且与 In June 不符，评分已排除。未发现因两词口径产生新的标准等价答案或第二正确项。
- **范围边界**：七选五两题分别考“问题—建议”衔接与“问题—办法—解释”逻辑；语法填空覆盖冠词、形容词、动名词、时态语态、比较级、关系词、介词、让步连词、名词复数；04 考 suggest 虚拟、分词完成式、表语从句/定语从句、强调句，均在本点 scope/keyPoints 内；未考偏僻语法、方言或有争议用法（Whereas 属正式文体让步连词，已接受），符合 avoid。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=阅读与完形，title=七选五与语法填空）；`level=basic`、`recommended=true` 与两类题型作为高考高频基础点的定位相符；`aliases` 5 个（要求 2–6）；`keyPoints` 5 条（要求 4–6），覆盖语篇层次/段落功能、代词指代与词汇复现/逻辑、无提示词的关系词/连词/介词/冠词、时态语态/非谓语/主谓一致、词性转换/比较级/名词复数，均与题目对应；`scope` 覆盖七选五与语法填空两类语篇题型，`examFocus` 说明新高考固定题型与本点“短篇选择、10 空语法填空、语法辨析多选”的训练方式，`avoid` 排除偏僻语法/方言/争议用法、七选五等价干扰句、语法填空多答案与外部依赖，均与题目一致；`v1Links=[]` 合法。
- 题库与格式：顶层字段齐全，`topic=七选五与语法填空`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-seven-five-grammar-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source` 均为“原创”，tags 3–4 个；选择型 `reference` 为空；03 的 `options`/`answer` 为空，`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析均以“正确答案：X。”开头且与答案一致；03 解析含“思路/易错点”。5 题均落在本点 scope 内，未发现越界或超纲。
- 答案分布：01 C、02 D、04 BCD、05 A，与 `workplan.json` EN-3 的 targets 完全一致；01/02/05 答案字母 C/D/A 互不相同；04 组合 BCD 合规。
- 只读校验：修订后运行 `validate-extension.mjs --only=gext-english-seven-five-grammar` 为 PASS（0 error、0 warning；1/1 点、5 题）；六点合并 `--only=gext-english-cloze,gext-english-reading-detail,gext-english-reading-main,gext-english-seven-five-grammar,gext-english-writing-app,gext-english-writing-continuation` 为 PASS（0 error、0 warning；6/6 点、30 题）。
- 原创与合规：对“Last spring, our school decided to turn an unused roof into a garden”“Most of us have had the experience of lying in bed at night”等独特句段做公开网页检索，未检索到相同语篇（搜索抽查，非全文查重）；内部 8 词 shingle 比对未见与其他题目语段复用；无真实品牌、真实个人隐私、歧视或争议性内容；无图片、二维码、外部链接、答案泄漏或禁用占位词。
- 选项长度：01 正确项 C 为 13 词、其余 7–9 词；02 正确项 D 为 1 词；05 正确项 A 为 17 词、其余 13–14 词；正确项略长主要因需完整表达衔接/目的，正确项未呈系统性最长/最短规律，干扰项错误明确，无直接答案泄漏（非阻塞）。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”的建议；本点为高考高频核心点，`true` 合理，类别整体比例由负责人统筹。

### 非阻塞性备注

- **选项长度（非阻塞）**：见上，01 C、05 A 略长，但均为完整表达衔接或目的所需，干扰项错误明确，不构成答案线索。
- **Whereas/Whilst 口径边界（非阻塞）**：修订后已接受 Whereas（正式文体让步连词，与 Although/Though/While 同等接受）；英式正式变体 Whilst 在部分语法体系中亦可表让步，若后续希望进一步放宽，可在评分说明中一并注明；按“不考偏僻用法、以课标常用词为主”的口径，目前已列出的四种形式已覆盖高中通行答案，不构成遗留问题。

## 修复与复核

**初验问题（已关闭）**：2027-01-01 初验时，`qb-v1-gext-english-seven-five-grammar-03` 存在两处问题：(1) 第(9)空参考答案与评分只列 `Although/Though/While`，未接受同样成立的让步连词 `Whereas`。`Whereas` 可引导让步状语从句（多用于正式文体），在 `Whereas the garden is small, it has already changed the way students think about the roof.` 中与 Although/Though/While 语义、句法相同，满足“one suitable word”且首字母大写；依据：[Longman Dictionary of Contemporary English: whereas](https://www.ldoceonline.com/Law-topic/whereas)（formal: used to say that although something is true of one thing, it is not true of another）；[Quirk et al., A University Grammar of English（archive 全文）](https://archive.org/stream/EastwoodJohnOxfordPracticeGrammarWithAnswers/Quirk.%20R.%20Greenbaum.%20S.%20-%20A%20University%20Grammar%20of%20English_djvu.txt)（让步从句 “Other conjunctions include while, whereas (chiefly formal), even if, and occasionally if.”）；原“其余各空只给所列答案”会把写 Whereas 的正确作答判错。初验结论为“有修改后通过（待修复后复核）”。(2) 评分说明“每空只填一个词”与第(4)空 `was completed`（两词）矛盾，且与题干“For blanks with a word in brackets, use the correct form of the word”不一致。

**task-80 修订内容**：作者将 `qb-v1-gext-english-seven-five-grammar-03` 的题干统一为“Write no more than two words for each blank. For blanks with a word in brackets, write the correct form of the word, using the correct tense and voice where necessary. For the other blanks, fill in one suitable word.”；参考答案第(9)空改为 `Although/Though/While/Whereas`；评分要点与评分说明统一为“每空不超过两个词”，明确第(4)空 `was completed`（两词）符合要求、无提示词各空只填一个词、Whereas 作为正式文体让步连词与前三者同等接受；解析第(4)空与第(9)空同步说明两词与 Whereas。总 15 分、10 空、每空 1.5 分及其余九个答案未变；01、02、04、05 的题干、选项、答案与解析未变；元数据未变。

**复核结论**：逐项复核修订后的题干、参考答案、评分要点、评分说明与解析：(1) 第(9)空已接受 Whereas，评分与解析一致，正确作答不再被误判；Although/Though/While 仍接受，首字母大写要求明确。(2) 词数口径已统一：“每空不超过两个词”与第(4)空 was completed 一致；无提示词空仍限一词；2 个词的新上限未引入新的标准等价答案（见“重点口径复核”）。(3) 其余九空答案、总分 15、每空 1.5、10 空结构均未变；03 语篇、题型、难度未变；01、02、04、05 未受影响。(4) 修订后只读校验 `--only=gext-english-seven-five-grammar` 与六点合并校验均为 PASS（0 error、0 warning）。初验两处问题均已关闭，03 及本点 5 题均 verified；本点结论由“有修改后通过（待修复后复核）”更新为“通过”。复核过程仅阅读与校验，未修改 bank/元数据/其他文件。不确定项：原创性未做全网逐字查重，依据公开网页抽查、内部 n-gram 比对与题面证据判断；`Whilst` 属英式正式变体，是否列入更宽口径由负责人统筹，不影响本次通过；英语类 `recommended=true` 占比 100% 为类别级观察，交负责人统筹。
