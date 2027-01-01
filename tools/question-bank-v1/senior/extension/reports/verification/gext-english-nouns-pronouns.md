# 验证记录 · 名词、代词与冠词（gext-english-nouns-pronouns）

- 验证者：gext-v-en1
- 日期：2027-01-01
- 知识点：`gext-english-nouns-pronouns`（模块：语法与词汇；分类：gext-english）
- 结论：通过
- 逐题结论：5/5 verified，无待修复项。

## 独立求解摘要

盲解方法：先仅读取题目的 `id`、`kind`、`difficulty`、`prompt`、`options` 字段，遮住 `answer`、`reference`、`explanation`，完成独立答案后才打开完整题目文件对照。03 为语法填空简答，只看题干；以下为对照前得到的答案与依据。

- `qb-v1-gext-english-nouns-pronouns-01`：**C（advice）**。空格由 much 修饰，需不可数名词；advice 不可数且无复数。A advices、D informations 是错误复数；B suggestion 为可数名词，不能直接由 much 修饰，应为 a suggestion/suggestions。
- `qb-v1-gext-english-nouns-pronouns-02`：**D（Neither）**。问句限定 the two coats（两件外套）；答句 Both were too expensive 说明两件都没选，用 neither 表“两者都不”。A None 按高中规范用于三者及以上；B Either 表“两者中任意一个”，与“两件都太贵”矛盾；C All 用于三者及以上且表肯定。
- `qb-v1-gext-english-nouns-pronouns-03`：独立答案：**(1) families (2) us (3) Our (4) hours (5) an (6) ours**。依据：(1) two 后接可数名词复数，family 变 y 为 i 加 es；(2) told 后作宾语用宾格 us；(3) 修饰 first task 用形容词性物主代词，句首大写 Our；(4) two 后接复数 hours；(5) 无提示词，需不定冠词，unusual 以元音音素 /ʌ/ 开头，用 an；(6) is 后作表语表“我们的（湖）”，用名词性物主代词 ours。
- `qb-v1-gext-english-nouns-pronouns-04`：**ACD**。A 正确：the number of ... 意为“……的数量”，主语为 number，用单数 has risen；B 错误：a number of ... 意为“许多……”，谓语应用复数 have volunteered，不能用 has；C 正确：information 不可数，much of the information 作主语用单数 is；D 正确：either/neither of + 复数名词/代词作主语，按正式语法用单数 is，两句分别用 is acceptable、is cheap。
- `qb-v1-gext-english-nouns-pronouns-05`：**A（were; they）**。neither ... nor ... 连接两个主语时谓语遵循就近原则，与较近的 players（复数）一致，第一空用 were；第二空指代“教练和队员们”，用 they；it 不能指复数的人，was 与 players 不一致。

## 对照结果

- `qb-v1-gext-english-nouns-pronouns-01`：verified。官方答案 C，与独立答案一致；解析说明 advice 不可数、无复数，并正确解释 A、D 的错误复数与 B 的可数性/much 搭配问题。基础单选，单步判断名词可数性；难度 basic 合适。
- `qb-v1-gext-english-nouns-pronouns-02`：verified。官方答案 D，与独立答案一致；解析以 Both were too expensive 为据说明“两者都不”，并解释 None/Either/All 的数量或语义错因。标准单选，需把“the two coats”与“Both”对应到两者否定；难度 standard 合适。口径说明见下。
- `qb-v1-gext-english-nouns-pronouns-03`：verified。参考答案的六个形式与独立答案逐空一致：families、us、Our、hours、an、ours。评分要点满分 6 分、每空 1 分，写明 families 的变 y 规则、told 后宾格、Our 的句首大写（写成 our 扣 0.5 分）、two hours、(5) unusual 以元音音素开头用 an、(6) is 后名词性物主代词 ours，以及词形错误不得分；规则与答案一致，可操作。解析从句子成分与修饰对象入手，列出 familys、we/our/ours 混用、a/an 误用等易错点。语篇自包含，语法填空形式标准；难度 standard 合适。
- `qb-v1-gext-english-nouns-pronouns-04`：verified。官方答案 ACD，与独立答案一致；解析正确说明 the number of 的单数谓语、a number of 的复数谓语、information 不可数以及 either/neither of 的单数谓语，并明确指出 B 的 has 应改为 have。题干末尾标注“（多选）”，3 个正确项符合 2–3 项要求；难度 standard（多个语法点综合判断）合适。
- `qb-v1-gext-english-nouns-pronouns-05`：verified。官方答案 A，与独立答案一致；解析正确使用 neither ... nor ... 的就近原则（players → were），并说明第二空用 they 指代教练和队员、it 不能指复数的人；B/D 的 was 与 players 不一致，C 的 it 指代错误。两个空需同时满足一致与指代，难度 challenge（易混规则综合）定位可接受。

### 重点口径复核

- **neither ... nor ... 就近原则**：neither the coach nor the players 中靠后主语 players 为复数，谓语用 were；指代“教练和队员们”用 they。故 A（were; they）唯一，B/D（was）与 C（it）均不成立。按高中通行规范处理，无第二正确项。
- **a number of / the number of**：A 中 the number of visitors 主语是 number，用单数 has risen，正确；B 中 a number of students 意为“许多学生”，应用复数 have volunteered，has 错误。writer 提示的“a number of + 复数谓语”口径在题目与解析中贯彻一致。
- **none / neither**：按高中通行语法，neither 用于两者、none 用于三者及以上；本题 the two coats 与 Both 明确限定两者，D 唯一。现代英语个别口语语境中 none 偶可泛指两者，但本点 keyPoints 明确要求区分 both/either/neither 与 all/none 的数量差异，按高考通行规范及本题语境不构成第二正确项；解析的口径说明与之一致。
- **冠词 an 的元音音素规则**：unusual 虽以字母 u 开头，但读音以元音音素 /ʌ/ 开头，故用 an；评分要点与解析均按“元音音素”而非“元音字母”说明，正确。
- **Our 的大小写**：(3) 位于句首，参考答案为 Our，评分要点写明写 our 扣 0.5 分，属对书写规范的分档处理，不与答案冲突。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致；module 为“语法与词汇”，title 为“名词、代词与冠词”；aliases 6 个、keyPoints 5 条，符合数量要求；`level=basic`、`recommended=true` 与高考高频基础语法点定位相符；`scope` 覆盖可数/不可数、复数、所有格、人称/物主/反身/不定代词、冠词，`examFocus` 说明单选/语法填空/短文改错与写作中的考查，`avoid` 排除名词性从句、定语从句、特殊修辞与生僻搭配，均准确；`v1Links=[]` 合法。
- 题库与格式：顶层与题目字段齐全；5 题 ID 连续唯一；`source` 均为“原创”，tags 2–4 个；选择型 `reference` 为空；03 的 `options`/`answer` 为空，`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析均以“正确答案：X。”/“正确答案：ACD。”开头且与答案一致；03 解析含“思路/易错点”。5 题均落在本点 scope 内，覆盖名词的数、代词/不定代词、冠词与主谓一致等核心考点，未发现越界或超纲。
- 答案分布：01 C、02 D、04 ACD、05 A，与 workplan 中 EN-1 的 targets 完全一致；01/02/05 答案字母互不相同；04 组合 ACD 合规。
- 只读运行 `validate-extension.mjs --only=gext-english-listening,gext-english-nouns-pronouns,gext-english-adjectives-adverbs,gext-english-tense-voice,gext-english-modal-subjunctive`：PASS，0 error、0 warning；5/5 点、25 题（single 15 / multi 5 / short 5；basic 5 / standard 15 / challenge 5）。
- 原创与合规：03 语篇为自拟的湖边清洁志愿活动，04/05 为自拟语法情境句，无真实品牌、隐私、歧视或争议性内容；无图片、二维码、外部链接、答案泄漏或禁用占位词；未发现需外部音频、背景知识或超出高中范围的作答条件。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、语法口径错误、条件不足、超纲、解析不一致或明显歧义，无待修复项。none/neither、a number of、neither ... nor ... 等口径均已按高中通行规范复核，与题目、答案及解析一致。
