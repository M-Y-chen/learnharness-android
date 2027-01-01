# 验证记录 · 动词时态与语态（gext-english-tense-voice）

- 验证者：gext-v-en1
- 日期：2027-01-01
- 知识点：`gext-english-tense-voice`（模块：语法与词汇；分类：gext-english）
- 结论：通过
- 逐题结论：5/5 verified，无待修复项。

## 独立求解摘要

盲解方法：先仅读取题目的 `id`、`kind`、`difficulty`、`prompt`、`options` 字段，遮住 `answer`、`reference`、`explanation`，完成独立答案后才打开完整题目文件对照。03 为语法填空简答，只看题干；以下为对照前得到的答案与依据。

- `qb-v1-gext-english-tense-voice-01`：**D（was built）**。library 与 build 是被动关系，且 last year 指过去，故用一般过去时被动语态 was built。A builds 为主动现在时；B built 为主动过去时；C is built 为现在时被动，与 last year 不符。
- `qb-v1-gext-english-tense-voice-02`：**C（have been preparing）**。说话人现在看起来疲惫，since seven o'clock this morning 表示动作从过去持续到现在且仍在进行，用现在完成进行时最贴切。A 一般现在时不能表持续；B 一般过去时与 since 的持续含义不符；D 过去完成时需要过去的参照时间，本句以现在为参照。
- `qb-v1-gext-english-tense-voice-03`：独立答案：**(1) was used (2) is cleaned (3) is being built (4) will be finished（is going to be finished 亦可）(5) have been donated (6) were painting**。依据：(1) last Monday 过去时，room 与 use 被动；(2) Now 与 every evening 表现在习惯，it 与 clean 被动；(3) at the moment 表现在进行，room 与 build 被动；(4) next month 与 before the new term begins 表将来，it 与 finish 被动；(5) So far 表现在完成，books 复数与 donate 被动，用 have been donated；(6) while 引导过去某一时刻正在进行的动作，workers 是执行者，用主动过去进行时 were painting。
- `qb-v1-gext-english-tense-voice-04`：**BCD**。A 错误：yesterday 是明确过去时间，不能与现在完成时 have finished 连用，应改为 finished；B 正确：is being repaired 为现在进行时被动，表旧桥正在修缮；C 正确：by the time + 一般过去时，主句表更早完成用过去完成时 had prepared；D 正确：will be built 为一般将来时被动。
- `qb-v1-gext-english-tense-voice-05`：**B（had been on; were still laughing）**。begin 是短暂性动词，不能用 had begun for ten minutes；表“上演、持续”要用延续性的 be on，故用 had been on for ten minutes，与 arrived 的过去参照一致；后半句表当时正在持续的动作，用过去进行时 were still laughing。A 的 had begun 不能与 for ten minutes 连用；C 的现在完成时/现在进行时与过去语境冲突；D 的 had still laughed 不能表“仍在笑”，was on for ten minutes 也不表“已开演十分钟”。

## 对照结果

- `qb-v1-gext-english-tense-voice-01`：verified。官方答案 D，与独立答案一致；解析说明 library 与 build 的被动关系及 last year 的过去时间，并解释 A/B/C 的时态或语态错误。基础单选，单步判断过去被动；难度 basic 合适。
- `qb-v1-gext-english-tense-voice-02`：verified。官方答案 C，与独立答案一致；解析说明 since 表持续至现在、说话时仍进行，并指出 A/B/D 的时间参照问题。标准单选，需结合语境与 since 判断时态；难度 standard 合适。题干有对话语境和 since 时间参照，不是孤立句。
- `qb-v1-gext-english-tense-voice-03`：verified。参考答案六空与独立答案逐空一致：was used、is cleaned、is being built、will be finished（is going to be finished 亦可）、have been donated、were painting。评分要点满分 6 分、每空 1 分，逐空说明时间状语、主被动关系与正确形式，并规定时态或语态任一错误该空不得分、主谓一致错误不得分、书写不规范但词形完全正确可给分；可操作。解析按“时间状语→主被动关系”给出思路，提醒 So far、while、by 等易错点。语篇为完整校园阅读室介绍，自包含；难度 standard 合适。
- `qb-v1-gext-english-tense-voice-04`：verified。官方答案 BCD，与独立答案一致；解析正确说明 A 的现在完成时与 yesterday 冲突，并解释 B 的现在进行时被动、C 的过去完成时呼应、D 的一般将来时被动。题干末尾标注“（多选）”，3 个正确项符合 2–3 项要求；难度 standard（多句时态/语态判断）合适。
- `qb-v1-gext-english-tense-voice-05`：verified。官方答案 B，与独立答案一致；解析正确指出 begin 为短暂性动词、不能与 for ten minutes 连用，be on 表延续，以及 arrived 的过去参照和 were still laughing 的持续含义，并排除 A/C/D。两个空综合考查过去完成时、延续性动词与过去进行时，属易混概念辨别型挑战；难度 challenge 定位可接受，未超纲。

### 重点口径复核

- **时态与时间参照**：5 题均有明确时间参照（last year；since seven o'clock this morning；last Monday / Now / at the moment / next month / So far / while；yesterday / by the time / next year；When we arrived / for ten minutes / still），没有“无时间参照的孤立句子考时态”的情况，符合 avoid。
- **被动语态判断**：01、03、04 均需先判断主语与动作的主被动关系，再定时态；03 第 (6) 空 workers 是动作执行者，故用主动 were painting，解析特别提醒不能“见 by 就用被动”，口径正确。
- **过去完成时与延续性动词**：05 的 had been on for ten minutes 正确；had begun for ten minutes 不成立，因为 begin 是短暂性动词；D 的 had still laughed 不能表持续。解析与答案一致。
- **范围边界**：未考将来完成时、过去将来完成时、非谓语动词的时态/语态、情态动词推测或虚拟语气，符合本点 avoid 与 scope；难度与题型对应 01 basic / 02 standard / 03 standard / 04 multi / 05 challenge。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致；module 为“语法与词汇”，title 为“动词时态与语态”；aliases 6 个、keyPoints 5 条，符合数量要求；`level=basic`、`recommended=true` 与高考高频基础语法点定位相符；`scope` 覆盖一般时、进行时、完成时、现在完成进行时、被动语态、主谓一致与时态呼应，`examFocus` 说明单选/语法填空/短文改错及写作中的考查，`avoid` 排除将来完成时、非谓语、情态推测、虚拟语气及无时间参照孤立句，均与题目一致；`v1Links=[]` 合法。
- 题库与格式：顶层与题目字段齐全；5 题 ID 连续唯一；`source` 均为“原创”，tags 2–4 个；选择型 `reference` 为空；03 的 `options`/`answer` 为空，`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析均以“正确答案：X。”/“正确答案：BCD。”开头且与答案一致；03 解析含“思路/易错点”。5 题均落在本点 scope 内，未发现越界或超纲。
- 答案分布：01 D、02 C、04 BCD、05 B，与 workplan 中 EN-1 的 targets 完全一致；01/02/05 答案字母互不相同；04 组合 BCD 合规。
- 只读运行 `validate-extension.mjs --only=gext-english-listening,gext-english-nouns-pronouns,gext-english-adjectives-adverbs,gext-english-tense-voice,gext-english-modal-subjunctive`：PASS，0 error、0 warning；5/5 点、25 题（single 15 / multi 5 / short 5；basic 5 / standard 15 / challenge 5）。
- 原创与合规：语篇为自拟的校园阅读室使用与建设报道，其余为自拟语法情境句；无真实品牌、隐私、歧视或争议性内容；无图片、二维码、外部链接、答案泄漏或禁用占位词。

### 非阻塞性文字建议

- `qb-v1-gext-english-tense-voice-03` 的评分要点写“主谓一致错误（如写 is being build、has been donated）该小题不得分”。严格说，`is being build` 属于过去分词形式/被动语态构成错误，`has been donated` 才属于主谓一致错误；两类错误按规则均不得分，任何给分判断与答案均不受影响。若后续润色，建议改为“形式或主谓一致错误（如写 is being build、has been donated）”。此项属文字归类瑕疵，不构成答案、评分或解析错误，不影响本次通过。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、语法口径错误、条件不足、超纲、解析不一致或明显歧义，无待修复项。以上非阻塞性文字建议不改变任何给分结论，不构成修改要求。
