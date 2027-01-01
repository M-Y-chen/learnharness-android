# 验证记录 · 构词法与词汇拓展（gext-english-word-formation）

- 验证者：gext-v-en2
- 日期：2027-01-01
- 知识点：`gext-english-word-formation`（模块：语法与词汇；分类：gext-english）
- 结论：通过（5/5 题 verified）
- 逐题结论：01、02、03、04、05 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 为语法填空简答，只看题干），不读取 `answer`、`reference`、`explanation`；完成逐题独立答案与依据后才打开完整题目对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-word-formation-01`：**C（discovery）**。make an important ______ in... 中冠词 a、形容词 important 后需名词，且构成 make a discovery（取得一项发现）；discover 的名词为 discovery。A discover 为动词、B discovered 为过去式/过去分词、D discovering 为动名词/现在分词，均不能构成该名词搭配。句意：“经过多年努力，这位年轻科学家终于在心脏病治疗方面取得了一项重要发现。”
- `qb-v1-gext-english-word-formation-02`：**D（disappointing）**。主语 The news 是物，表“令人失望的”用 -ing 形容词 disappointing 作表语，be disappointing to sb. 表示“对某人来说令人失望”；句意：“那家老电影院将被改建成停车场的消息让许多当地影迷感到失望。”A disappoint 为动词；B disappointed 表“感到失望的”，通常描述人的感受；C disappointingly 为副词，不能作表语。
- `qb-v1-gext-english-word-formation-03`：独立答案：**(1) success (2) organizers (3) smoothly (4) impressive (5) accuracy (6) encouragement (7) creative (8) ability**。依据：(1) a great 后缺名词，succeed 的名词 success；(2) The ______ of the event were a group of students... 指“活动的组织者”，由 were 可知用复数 organizers（organize→organizer→organizers；organisers 亦可）；(3) 修饰动词 went 用副词 smoothly；(4) 主语是 robot，表“令人印象深刻的”用 -ing 形容词 impressive 作表语；(5) 介词 with 后接名词 accuracy（“高精度”）；(6) a letter of ______ 中 of 后接名词 encouragement（“鼓励信”）；(7) 修饰 ideas 用形容词 creative（“有创意的想法”）；(8) a much stronger 后接单数名词 ability（“能力强得多”），to work in teams 作后置定语。
- `qb-v1-gext-english-word-formation-04`：**AC**。A 正确：two-day 为“数词+名词”复合形容词，作定语时名词用单数、中间加连字符，a two-day book fair 正确。B 错误：描述人的感受应用 satisfied，be satisfied with 表示“对……满意”；satisfying 表“令人满意的”，通常修饰事物，was very satisfying with 不成立。C 正确：watered 由名词 water 转化作动词“给……浇水”，与 cleaned 并列，词形和用法正确。D 错误：复合形容词作定语应为 two-day，不能写成 two-days。故正确项为 A、C。
- `qb-v1-gext-english-word-formation-05`：**A（invaluable）**。语境“Although the young man had little money, his practical advice proved ______ to the small team, saving them weeks of work”对 advice 评价为正面，需“极宝贵的、无价的”之义；invaluable 虽带否定前缀 in-，却表示“极宝贵的、无价的”（=extremely valuable），符合 saving them weeks of work。B valueless 与 C worthless 均表“没有价值的、无用的”，与语境相反；D valuably 为副词，不能作 proved 后的表语（主语补足语）。

## 对照结果

- `qb-v1-gext-english-word-formation-01`：**verified**。官方答案 C，与独立答案一致。解析以“正确答案：C。”开头，说明 make a discovery 搭配与 a/important 后的名词需求，并逐项排除 A（动词）、B（过去式/过去分词）、D（动名词/现在分词）；基础单选，单步词性判断，basic 定位合适。
- `qb-v1-gext-english-word-formation-02`：**verified**。官方答案 D，与独立答案一致。解析以“正确答案：D。”开头，说明主语 The news 为物、用 -ing 形容词 disappointing 作表语，并解释 A 为动词、B 描述人的感受、C 为副词不能作表语；同时正确指出 that 引导的是同位语从句（句子成分完整），不影响答案；standard 定位合适。
- `qb-v1-gext-english-word-formation-03`：**verified**。参考答案八空与独立答案逐空一致：success、organizers、smoothly、impressive、accuracy、encouragement、creative、ability。评分要点满分 8 分、每空 1 分，逐空说明词性依据、句法成分、单复数提示（were 提示 organizers；a much stronger 提示单数 ability）与拼写要点（accuracy、encouragement 保留 e、creative 不写 creation），并接受英式 organisers；规则可操作。解析以“判断空格成分→定词性→写派生词并查拼写”为思路，易错点覆盖 succeed/success、impressed/impressive、accurancy、encouragement 漏 e、creation/creative 等，自洽。语篇为自拟校园科技周报道，情境完整、自包含；standard 定位合适。03 中 (2) 的 “organisers 亦可，但全篇须统一” 在本篇只有该空涉及 -ize/-ise 拼写，无冲突；属合理宽松口径。
- `qb-v1-gext-english-word-formation-04`：**verified**。官方答案 AC，与独立答案一致。题干末尾标注“（多选）”，设问为词形使用是否正确；解析以“正确答案：AC。”开头，说明 A 的 two-day 复合形容词、C 的 water 名词转动词，并解释 B（satisfied with 与 satisfying 的 -ed/-ing 区别）、D（two-days 错误）两处主要干扰项错因；A、C 确实正确，B、D 确实错误，2 个正确项、按字母顺序，无第二正确项；standard 定位合适。
- `qb-v1-gext-english-word-formation-05`：**verified**。官方答案 A，与独立答案一致。解析以“正确答案：A。”开头，说明 invaluable 的“极宝贵的、无价的”含义与语境（practical advice 帮团队省下数周工作）的匹配，逐项排除 B valueless、C worthless（均表“无价值的”）与 D valuably（副词不能作 proved 后的主语补足语）；challenge 定位合适，考查否定前缀的语义陷阱与语境判断，未超纲，无答案泄漏。

### 重点口径复核

- **词性—句法对应**：01（a/an+adj+名词）、03 各空（名词/形容词/副词/介词宾语/定语/表语）与 04、05 均先判成分再定词形；解析与评分依据一致。
- **派生与拼写**：succeed→success、organize→organizer(s)、smooth→smoothly、impress→impressive、accurate→accuracy、encourage→encouragement、create→creative、able→ability，均为高中课标常见派生；accuracy（去 e 加 -y）、encouragement（保留 e）等拼写提示正确；无生僻拉丁词根或古旧构词。
- **-ing/-ed 形容词与否定前缀**：02 的 disappointing（物）与 satisfied/satisfying 的辨析正确；05 的 invaluable 是“否定前缀不表否定”的典型词例，解析给出词义并说明语境，属“根据语境与构词知识推断词义、辨别否定前缀”的 range 内，不属生僻超纲；valueless/worthless 作为反义干扰项确实错误。
- **合成法与转化法**：04 的 two-day（复合形容词作定语，名词用单数）与 water→watered（名词转动词）均正确；04A/C 正确项与 B/D 错误项区分明确。
- **范围边界**：5 题覆盖名词/形容词/副词/动词派生、-ing/-ed 形容词、否定前缀、合成法与转化法，均在本点 scope/keyPoints 内；未考生僻词根词缀、古英语构词、形态学理论、英美拼写差异作唯一区分点或生造词，符合 avoid。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=语法与词汇，title=构词法与词汇拓展）；`level=basic`、`recommended=true` 与构词法作为高考高频基础词汇语法点的定位相符；`aliases` 6 个、`keyPoints` 5 条；`summary` 一句话；`scope` 覆盖常见前缀后缀、合成法、转化法、词形转换、否定前缀选择与语境中词性/词义判断；`keyPoints` 覆盖常见前缀后缀表意与词性功能、按句法成分定词性与拼写变化、同根词与 -ing/-ed 等易混辨析、合成法与转化法、语篇语法填空/阅读猜词/写作运用；`examFocus` 说明语法填空、阅读猜词与写作中的考查；`avoid` 排除生僻词根词缀、古旧构词、大学形态学、超课标派生词、无提示一词多填、英美拼写唯一区分与生造词；`v1Links=[]` 合法；元数据无违规占位、链接、图片或禁用词。
- 题库与格式：顶层字段齐全且 `topic=构词法与词汇拓展`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-word-formation-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source=原创`，tags 3–5 个；选择题恰 4 项且文本不重复、`reference=""`；03 的 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀（01“正确答案：C。”、02“正确答案：D。”、04“正确答案：AC。”、05“正确答案：A。”）均与答案一致；无图片、二维码、外部链接、答案泄漏或禁用词。
- 答案分布：01 C、02 D、04 AC、05 A，与 `workplan.json` 中 EN-2 的 targets 完全一致；01/02/05 字母 C/D/A 互不相同；04 组合 AC 为 2 个正确项、按字母顺序，合规。
- 只读校验：`validate-extension.mjs --only=gext-english-nonfinite,gext-english-attributive,gext-english-noun-clauses,gext-english-adverbial-special,gext-english-word-formation` 为 PASS（0 error、0 warning；5/5 点、25 题）。
- 原创与合规：03 的科技周语篇与 01/02/04/05 的语法情境句均为自拟；无真实品牌、隐私、歧视或争议话题；无外部依赖、图片或答案泄漏；03 的 organisers/organizers 处理未把英美拼写差异作唯一区分点。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”建议；本点为高频核心点，`true` 合理。EN 语法点 `examFocus` 中“单项选择/短文改错”属传统/校内题型表述，新高考统一题型以语法填空等为主；本点 `examFocus` 本身未涉及该表述，仅作类别层面提示，不影响本点结论。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、语法口径错误、条件不足、超纲、解析不一致或明显歧义，无待修复项。03 的八空参考答案、拼写与评分要点，05 的 invaluable 词义与 challenge 定位均经独立复核，以上类别级观察不改变本点任何给分结论。
