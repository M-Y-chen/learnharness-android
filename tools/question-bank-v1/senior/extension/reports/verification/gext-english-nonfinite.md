# 验证记录 · 非谓语动词（gext-english-nonfinite）

- 验证者：gext-v-en2
- 日期：2027-01-01
- 知识点：`gext-english-nonfinite`（模块：语法与词汇；分类：gext-english）
- 结论：通过（5/5 题 verified）
- 逐题结论：01、02、03、04、05 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 为简答，只看题干），不读取 `answer`、`reference`、`explanation`；逐题写出独立答案与依据后，才打开完整题目对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-nonfinite-01`：**C（asking）**。keep doing sth. 表示“反复做、一直做某事”；空处在 kept 后作宾语，须用动名词 asking。A ask 为动词原形、B asked 为过去式/过去分词、D to ask 为不定式，均不能构成 keep 的宾语搭配。句意：“尽管妈妈已经把问题回答了两遍，小女孩还是不停地问同一个问题。”
- `qb-v1-gext-english-nonfinite-02`：**D（teaching）**。devote oneself to sth./doing sth. 中 to 是介词，后接动名词 teaching；A teach、B taught 不能作介词宾语，C be teaching 紧接介词 to 不成立。句意：“退休后，这位老教师致力于教村里的孩子们读书写字。”
- `qb-v1-gext-english-nonfinite-03`：独立答案：**(1) Invited (2) to tie (3) putting (4) Standing (5) to return (6) planted**。依据：(1) students and parents 与 invite 为被动关系，用过去分词作状语，句首大写；(2) advise sb. to do sth.，用不定式作宾语补足语；(3) suggest doing sth.，用动名词作宾语；(4) everyone 与 stand 为主动关系，且与后面的 looking 并列作状语，用现在分词，句首大写；(5) remind sb. to do sth.，用不定式作宾语补足语；(6) trees 与 plant 为被动关系，用过去分词作后置定语（相当于 which were planted）。
- `qb-v1-gext-english-nonfinite-04`：**CD**。A 错误：Tom 是“被拿来比较”的对象，应用过去分词 Compared with...；现在分词 Comparing 会使 Tom 成为主动比较别人者，且 compare with 在此无宾语，属典型悬垂/主动误用。B 错误：novel 与 write 为被动关系，应用 written 作后置定语，writing by 不能表示“由……所写”。C 正确：built last year 为过去分词短语作后置定语；make it easier for sb. to do sth. 中 it 为形式宾语、不定式为真正宾语。D 正确：Not knowing what to say 为现在分词短语作原因状语，逻辑主语 the boy 与 know 主动一致；with his face turning red 为 with+宾语+现在分词的复合结构，表示伴随的状态变化。故正确项为 C、D。
- `qb-v1-gext-english-nonfinite-05`：**A（Brought up; going; to be）**。第一空：Mei 与 bring up 为被动关系（她从小山村里被抚养长大），用过去分词 Brought up 作状语；第二空：look forward to 中 to 为介词，后接动名词 going；第三空：make up one's mind to do sth. 用不定式，Mei 与 be 为主动关系，用 to be。B 的 Bringing up 变成 Mei 主动抚养别人；C 的 go 不能作介词 to 的宾语、being 不符合 make up one's mind to do；D 的 Bringing up 与 to go 均不合。

## 对照结果

- `qb-v1-gext-english-nonfinite-01`：**verified**。官方答案 C，与独立答案一致。解析以“正确答案：C。”开头，说明 keep doing 的“反复、一直”含义，并逐项排除 A（原形不能直接作 kept 宾语）、B（过去式/过去分词不能作 kept 宾语）、D（keep 后不接不定式）；干扰项对应典型非谓语形式误区，无第二正确项。基础单选，单步固定搭配判断；basic 定位合适。
- `qb-v1-gext-english-nonfinite-02`：**verified**。官方答案 D，与独立答案一致。解析以“正确答案：D。”开头，指出 devote oneself to 中 to 为介词、后接动名词，并说明 A/B 不能作介词宾语、C 的 be teaching 紧接 to 不成立；标准单选，考查“to 是介词还是不定式符号”的常见易错点；standard 定位合适。
- `qb-v1-gext-english-nonfinite-03`：**verified**。参考答案六空与独立答案逐空一致：Invited、to tie、putting、Standing、to return、planted。评分要点满分 6 分、每空 1 分，逐空说明逻辑主语、主被动关系、句法功能（状语/宾补/宾语/后置定语），并规定首字母未大写扣 0.5 分、其余词形或句法错误该空不得分，规则可操作；解析以“找逻辑主语→判主被动/先后→定形式”为思路，并提醒 advised tying、reminded returning、planting 等易错点。语篇为自拟校园植树活动，情境完整、自包含，六空全部落在本点 scope/keyPoints 内；以 Invited 为最简正确形式，标准形与评分口径一致；standard 定位合适。
- `qb-v1-gext-english-nonfinite-04`：**verified**。官方答案 CD，与独立答案一致。题干末尾标注“（多选）”且以“句法正确”设问，4 个选项均自足；解析以“正确答案：CD。”开头，分别说明 C 的过去分词后置定语与形式宾语结构、D 的现在分词原因状语与 with 复合结构，并解释 A（Compared with 的被动态）、B（written 的被动定语）两处主要干扰项错因；A、B 确实不合语法，C、D 合规，2 个正确项、按字母顺序，无第二正确项或歧义；standard 定位合适。
- `qb-v1-gext-english-nonfinite-05`：**verified**。官方答案 A，与独立答案一致。解析以“正确答案：A。”开头，逐空说明 Brought up 的被动状语、going 的介词宾语、to be 的不定式，并逐项排除 B（Bringing up 主动误用）、C（go 作介词宾语、being 不合 make up one's mind to do）、D（Bringing up 与 to go 均错）。三空在同一语境中综合考查非谓语被动分词、介词 to+动名词、不定式固定搭配，属多步综合型挑战；challenge 定位可接受，未超纲，无答案泄漏。

### 重点口径复核

- **主被动与逻辑主语**：03 的 (1)(6) 均先判被动再用过去分词，(4) 判主动且与 looking 并列；(05) 的 Brought up 同理。解析与参考答案口径一致。
- **固定搭配**：keep doing、devote to doing、suggest doing、advise sb. to do、remind sb. to do、look forward to doing、make up one's mind to be 均为高中通行搭配；02 的 to 为介词、05 的 look forward to 同理，解析均明确指出。
- **04 的 with 复合结构**：with his face turning red 为“with+宾语+现在分词”，表伴随的状态变化，成立；A 的 Comparing with 与 B 的 writing by 分别是主被动误用与定语形式误用，错因明确。
- **范围边界**：5 题均落在不定式、动名词、现在/过去分词作宾语、补语、状语、定语及 with 复合结构范围内；未考悬垂分词边缘用法、独立主格罕见变体、复杂省略，未把情态动词、虚拟语气或时态系统作为本点考点；题目均给出语境或搭配线索，无“无上下文孤立短语”情况，符合 metadata 的 scope/avoid。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=语法与词汇，title=非谓语动词）；`level=advanced`、`recommended=true` 与非谓语动词难度较高、属高考高频语法点的定位相符；`aliases` 6 个、`keyPoints` 5 条（均 4–6 条要求内）；`summary` 一句话；`scope` 覆盖不定式、动名词、现在/过去分词作主语、宾语、表语、定语、状语、补语，被动式与完成式，独立主格与 with 复合结构；`keyPoints` 覆盖主被动与先后、常见动词搭配、句法功能、完成式/被动式、独立主格与 with 复合结构；`examFocus` 说明语法填空、单项选择、短文改错及阅读写作中的考查；`avoid` 明确排除悬垂分词边缘用法、罕见独立主格变体、复杂省略及情态/虚拟/时态系统；`v1Links=[]` 合法；元数据无 TODO、待补充、外链、图片、占位符或禁用词。
- 题库与格式：顶层字段齐全，`categoryId=gext-english`、`categoryTitle=英语`、`stageId=senior`、`schemaVersion=1`、`bankVersion=v1-ext`、`pointId/topic` 与计划一致、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-nonfinite-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段与顺序完整，无额外归属字段；`source=原创`，tags 3–5 个；选择题恰 4 项且文本不重复、`reference=""`；03 的 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀（01“正确答案：C。”、02“正确答案：D。”、04“正确答案：CD。”、05“正确答案：A。”）均与答案一致；无图片、二维码、外部链接、答案泄漏或禁用占位词。
- 答案分布：01 C、02 D、04 CD、05 A，与 `workplan.json` 中 EN-2 的 targets 完全一致；01/02/05 答案字母 C/D/A 互不相同；04 组合 CD 为 2 个正确项、按字母顺序，合规。
- 只读校验：`node extension/tools/validate-extension.mjs --only=gext-english-nonfinite,gext-english-attributive,gext-english-noun-clauses,gext-english-adverbial-special,gext-english-word-formation` 运行结果为 PASS（0 error、0 warning；5/5 点、25 题；single 15 / multi 5 / short 5；basic 5 / standard 15 / challenge 5）。结构校验不替代上述独立求解与逐题核对。
- 原创与合规：03 的植树活动语篇与 01/02/04/05 的语法情境句均为自拟；人物（Mei 等）与校园情境为虚构普通情境，无真实品牌、真实个人隐私、歧视性刻板印象或争议性话题；无听力依赖、无外部材料依赖。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点的 `recommended` 均为 `true`（100%），高于指南“约 60%–80%”的建议区间；本点为高频核心语法点，单独标 `true` 合理，是否在类别层面调整由负责人决定。另 EN 语法点 `examFocus` 中“单项选择/短文改错”属传统及校内常用题型表述，新高考英语统一题型以语法填空等为主（category 的 gaokaoRefs 亦未列这两项），建议类别层面统一核对口径；以上均不影响本点范围、题目、答案与结论。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、语法口径错误、条件不足、超纲、解析不一致或明显歧义，无待修复项。以上类别级观察不改变本点任何给分结论。
