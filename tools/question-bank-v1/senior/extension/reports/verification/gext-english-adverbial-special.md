# 验证记录 · 状语从句、并列句与特殊句式（gext-english-adverbial-special）

- 验证者：gext-v-en2
- 日期：2027-01-01
- 知识点：`gext-english-adverbial-special`（模块：语法与词汇；分类：gext-english）
- 结论：通过（5/5 题 verified）
- 逐题结论：01、02、03、04、05 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 为句子改写简答，只看题干），不读取 `answer`、`reference`、`explanation`；完成逐题独立答案与依据后才打开完整题目对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-adverbial-special-01`：**A（as soon as）**。句意“你一到家就给我打电话，我会等你的电话”，需时间状语从句连接词 as soon as（一……就……）。B as long as（只要）表条件、C as if（好像）表方式、D even though（尽管）表让步，均不符合“到家后立即打电话”的逻辑与请求语气。
- `qb-v1-gext-english-adverbial-special-02`：**B（did he realize）**。Not until... 置于句首时，主句用部分倒装：助动词 did 提到主语 he 前，实义动词还原为 realize；until 引导的时间状语从句本身不倒装。A he realized、C he did realize 未倒装；D realized he 把实义动词直接提前，不是部分倒装。
- `qb-v1-gext-english-adverbial-special-03`：独立改写（对照前）：
  - (1) Not until he read the letter again did he realize his mistake.（Not until 从句不倒装，主句部分倒装 did he realize）
  - (2) Tired as/though he was, he continued to help the volunteers.（表语 Tired 提前，as/though 置于主语 he 前、was 后）
  - (3) It was because of the heavy snow that the flight was cancelled.（被强调的原因状语 because of the heavy snow 置于 It was 与 that 之间）
  - (4) Not only did the old man lend me his bike, but he also showed me the way.（Not only 置于句首，其所在分句部分倒装 did the old man lend；后半句 he also... 不倒装）
  - (5) If necessary, we will ask the teacher for help.（省略从句主语 it 和 be 动词 is，保留 If necessary）
- `qb-v1-gext-english-adverbial-special-04`：**ABD**。A 正确：It was not until midnight that... 为强调句，强调时间状语 not until midnight，主句 the volunteers finished cleaning up the hall 结构完整。B 正确：the number of students 意为“学生的数量”，谓语用单数 is；who take part in the reading programme 修饰 students，从句谓语用复数 take；is increasing year by year 正确。C 错误：not only...but also... 连接并列主语时谓语遵循就近原则，应与 their teacher 一致，用单数 was，不能用 were。D 正确：but 连接两个并列分句，前后时态一致（tried...was），too short to get it 结构正确。故正确项为 A、B、D。
- `qb-v1-gext-english-adverbial-special-05`：**C（However; that）**。第一空：However 修饰形容词 difficult，引导让步状语从句，语序为 However+形容词+主语+谓语，即 However difficult the task was；Whatever 不能直接修饰形容词 difficult。第二空：It was her determination that... 为强调句，强调主语 her determination，被强调部分指物，用 that；what 不能用于强调句。A 的 Whatever 不能修饰 difficult、第二空 what 不合；B 的 what 不合强调句；D 的 Whatever 不合。

## 对照结果

- `qb-v1-gext-english-adverbial-special-01`：**verified**。官方答案 A，与独立答案一致。解析以“正确答案：A。”开头，说明 as soon as 的时间状语含义，并分别说明 B（只要，条件）、C（好像，方式）、D（尽管，让步）与“到家后立即打电话”的逻辑不符；基础单选，单步连接词辨析，basic 定位合适。
- `qb-v1-gext-english-adverbial-special-02`：**verified**。官方答案 B，与独立答案一致。解析以“正确答案：B。”开头，说明 Not until 句首时主句部分倒装（did he realize）、从句不倒装，并解释 A/C 未倒装、D 为实义动词直接提前；同时确认 that 从句中 had left 先于 rang 的时态安排。标准单选，考查 not until 倒装这一高频易错结构，standard 定位合适。
- `qb-v1-gext-english-adverbial-special-03`：**verified**。参考答案五句与独立改写一致：(1) Not until he read the letter again did he realize his mistake.；(2) Tired as/though he was, he continued to help the volunteers.；(3) It was because of the heavy snow that the flight was cancelled.；(4) Not only did the old man lend me his bike, but he also showed me the way.（but also showed me the way 亦可）；(5) If necessary, we will ask the teacher for help.。评分要点满分 10 分、每小题 2 分（指定结构 1 分＋时态/语序/拼写/标点 1 分），逐题说明结构、扣分与错误示例；可操作。解析按“判断指定结构→按固定语序改写”给思路，易错点覆盖 Not until 从句不倒装、Though tired he was 语序、后半句关联结构、省略过度等，自洽。(4) 的“but also showed me the way”省略主语、与前面的 the old man 共主语，属可接受变体（如 “Not only did he read the book, but also remembered what he had read.” 类结构），参考已注明“亦可”，无误；standard 定位合适。
- `qb-v1-gext-english-adverbial-special-04`：**verified**。官方答案 ABD，与独立答案一致。题干末尾标注“（多选）”，设问为结构与主谓一致是否正确；解析以“正确答案：ABD。”开头，说明 A 的 not until 强调句、B 的 the number of 单数谓语与 who 从句复数谓语、D 的并列分句与 too...to... 结构，并解释 C 的 not only...but also... 就近原则（与 their teacher 一致，应为 was）错因；A、B、D 确实正确，C 确实错误，3 个正确项、按字母顺序，无第二正确项；standard 定位合适。
- `qb-v1-gext-english-adverbial-special-05`：**verified**。官方答案 C，与独立答案一致。解析以“正确答案：C。”开头，说明 However 修饰形容词 difficult 的让步从句语序、It was...that... 强调句的 that，并逐项排除 A（Whatever 不能修饰 difficult、what 不合强调句）、B（what 错）、D（Whatever 错）；两空综合 however+形容词+主谓的让步结构与强调句，属多步综合型挑战；challenge 定位可接受，未超纲，无答案泄漏。

### 重点口径复核

- **倒装结构**：02 的 Not until 前置只倒装主句、从句用陈述语序；03(1) 与 04A（强调句 not until）分别从改写与辨误两角度覆盖，口径一致；03(4) 的 Not only 前置只倒装前一分句，后一分句不倒装；05 第一空 However 修饰形容词、不倒装（However difficult the task was），解析表述准确。以上均为高中通行规范。
- **强调句与省略**：03(3) 的 It was because of the heavy snow that... 与 05 的 It was her determination that... 均为强调句，that 不作成分；04A 的 It was not until midnight that... 正确；03(5) 的 If necessary 为 If it is necessary 的状语从句省略，参考答案与评分一致。未把虚拟语气倒装（Had I...）或 as if 虚拟作为考点。
- **主谓一致与并列句**：04B 的 the number of + 复数名词作主语谓语用单数，who 从句谓语与 students 一致用复数，解析两处均说明；04C 的就近原则与 04D 的并列分句时态一致均判断正确；“not only...but also”连接主语时不倒装，04C 语境处理正确。
- **范围边界**：5 题覆盖时间/条件/让步等状语从句连接词（01）、not until/not only 倒装（02、03）、as/though 让步倒装（03）、强调句（03、04、05）、省略（03）、并列句与主谓一致（04）及 however 引导让步（05），均在本点 scope/keyPoints 内；未考倒装古旧/文学变体、多重否定歧义，未系统考虚拟语气、非谓语独立主格或名词性从句连接词，符合 avoid。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=语法与词汇，title=状语从句、并列句与特殊句式）；`level=advanced`、`recommended=true` 与特殊句式难度较高、属高考高频语法点的定位相符；`aliases` 6 个、`keyPoints` 5 条；`summary` 一句话；`scope` 覆盖时间/条件/让步/原因/结果/目的/方式/比较状语从句连接词、并列连词与并列结构、否定词/only 句首部分倒装、It is/was...that... 强调句、状语从句省略、主谓一致与常见特殊句式；`keyPoints` 覆盖、并列连词与关联结构、not until/not only 倒装、强调句判断、省略与主谓一致；`examFocus` 说明语法填空、单项选择、短文改错及写作中的考查；`avoid` 排除古旧倒装、多重否定歧义、虚拟语气倒装及非谓语/名词性从句系统辨析；`v1Links=[]` 合法；元数据无违规占位、链接、图片或禁用词。
- 题库与格式：顶层字段齐全且 `topic=状语从句、并列句与特殊句式`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-adverbial-special-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source=原创`，tags 3–5 个；选择题恰 4 项且文本不重复、`reference=""`；03 的 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀（01“正确答案：A。”、02“正确答案：B。”、04“正确答案：ABD。”、05“正确答案：C。”）均与答案一致；无图片、二维码、外部链接、答案泄漏或禁用词。
- 答案分布：01 A、02 B、04 ABD、05 C，与 `workplan.json` 中 EN-2 的 targets 完全一致；01/02/05 字母 A/B/C 互不相同；04 组合 ABD 为 3 个正确项、按字母顺序，合规。
- 只读校验：`validate-extension.mjs --only=gext-english-nonfinite,gext-english-attributive,gext-english-noun-clauses,gext-english-adverbial-special,gext-english-word-formation` 为 PASS（0 error、0 warning；5/5 点、25 题）。
- 原创与合规：03 的五句改写题与 01/02/04/05 的校园/日常情境句均为自拟；无真实品牌、隐私、歧视或争议话题；无外部依赖、图片或答案泄漏。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”建议；本点为高频核心点，`true` 合理。EN 语法点 `examFocus` 中“单项选择/短文改错”属传统/校内题型表述，新高考统一题型以语法填空等为主，建议类别层面统一口径；不影响本点结论。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、语法口径错误、条件不足、超纲、解析不一致或明显歧义，无待修复项。03 的五个改写句与评分要点、04 的三个正确项与 C 项错因、05 的 however 让步与强调句均经独立复核，以上类别级观察不改变本点任何给分结论。
