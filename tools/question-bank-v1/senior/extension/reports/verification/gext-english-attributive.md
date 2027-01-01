# 验证记录 · 定语从句（gext-english-attributive）

- 验证者：gext-v-en2
- 日期：2027-01-01
- 知识点：`gext-english-attributive`（模块：语法与词汇；分类：gext-english）
- 结论：通过（修复后复核：`qb-v1-gext-english-attributive-03` 第(5)(6)空参考答案、评分要点与解析已补充 that 等价项，与独立求解一致；5/5 题 verified）
- 逐题结论：01、02、03、04、05 verified；初验发现的 03 等价答案/评分问题已修复并复核关闭，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 为简答，只看题干），不读取 `answer`、`reference`、`explanation`；完成逐题独立答案与依据后才打开完整题目对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-attributive-01`：**B（where）**。先行词 the small village 表地点；从句 I spent my childhood 结构完整（spend one's childhood in the village），缺地点状语，用关系副词 where。A which、D that 为关系代词，从句不缺主语或宾语（用 which 须加介词作 in which）；C when 指时间，与先行词 village 不符。
- `qb-v1-gext-english-attributive-02`：**A（to whom）**。turn to sb. for help 意为“向某人求助”；从句 I turned ___ for help 缺介词 to 的宾语，指人且置于介词后，用 to whom。B whom、C who 均缺介词 to（turn sb. for help 不成立）；D whose 表所属，不符合句意与结构。
- `qb-v1-gext-english-attributive-03`：独立答案：**(1) which (2) whose (3) who/that (4) where (5) when（限制性时间名词后 that 亦可）(6) why/that (7) which/that**。依据：(1) 非限制性从句指代 library、在从句中作主语，用 which（不能用 that）；(2) 作 name 的定语，用 whose；(3) 先行词 children 指人、作主语，who/that 均可；(4) 先行词 corner 表地点，从句 they could read picture books and draw 结构完整，缺地点状语，用 where（in which 为两词，不符合“每空一词”；单独 that/which 须在从句中保留或补出介词 in）；(5) 先行词 afternoon 表时间，从句 we organized a book-sharing meeting 结构完整，缺时间状语，标准关系副词为 when；限制性定语从句中时间名词后的 when 亦可由 that 替代，故 that 亦为正确的一词答案；(6) 先行词 reason，从句 Ms Lin started the library 结构完整，缺原因状语，标准关系副词为 why；reason 后的 why 可由 that 替代（for which 为两词，不符合“每空一词”），故 that 亦为正确的一词答案；(7) 先行词 week 在从句中作 spent 的宾语（spend the week with her），用 which/that，when 不可。
- `qb-v1-gext-english-attributive-04`：**ABC**。A 正确：who 引导定语从句修饰 the teacher，在从句中作主语，主句谓语 is retiring 与 the teacher 一致。B 正确：先行词 garden 表地点，where 引导非限制性定语从句作地点状语。C 正确：why 引导定语从句修饰 the reason，作原因状语；is that... 为表语从句，结构完整。D 错误：逗号后为非限制性定语从句，关系词指人并在从句中作 seen 的宾语，应用 whom，不能用 that。故正确项为 A、B、C。
- `qb-v1-gext-english-attributive-05`：**D（has been; which）**。第一空：who 引导定语从句修饰先行词 the only one（“唯一的一个”，而非 the students），关系代词作从句主语时谓语与 the only one 一致，用单数；Li Hua 与 choose 为被动关系，用现在完成时被动 has been chosen。第二空：逗号后为非限制性定语从句，指代前面整件事“李华被选中参加全国比赛”，用 which；that 不能引导非限制性定语从句。A、C 的 have been 误与 the students 一致；B 的 that 不能用于非限制性从句；C 两空均错。

## 对照结果

- `qb-v1-gext-english-attributive-01`：**verified**。官方答案 B，与独立答案一致。解析以“正确答案：B。”开头，说明先行词 village 表地点、从句结构完整需 where 作地点状语，并指出 A/D 的关系代词须作主语或宾语（用 which 应作 in which）、C 指时间不合；基础单选，单步关系词判断，basic 定位合适。
- `qb-v1-gext-english-attributive-02`：**verified**。官方答案 A，与独立答案一致。解析以“正确答案：A。”开头，说明 turn to sb. for help 的搭配与“介词+whom”结构，并解释 B/C 缺 to、D 不符合所属关系；标准单选，考查“介词+关系代词”的还原，standard 定位合适。
- `qb-v1-gext-english-attributive-03`：**verified（修复后复核）**。参考答案已更新为 (1) which (2) whose (3) who/that (4) where (5) when/that (6) why/that (7) which/that，七空与独立答案逐空一致。评分要点满分 7 分、每空 1 分，每空只填一个词、填出一个所列正确答案即得 1 分，多填或写错不得分；并逐项明确：(1) 非限制性从句填 that 不得分；(4) 仅填 where 得 1 分，填 that/which 均不得分（若用 which/that 须保留或补出介词 in，本空限一词）；(5)(6) 填 that 与填 when/why 同样得 1 分；(7) which/that 均得 1 分；把 which 当作关系副词填入 (5)(6) 不得分。解析已同步补注“限制性定语从句中 that 可替代 when/why”，并修正 (4)(5)(6) 的易错点说明（(4) 地点状语只能用 where；单独 that/which 须补介词），与参考答案、评分规则一致且可操作。修复后逐空复核：(1) which（非限制性、作主语，that 不可）✓；(2) whose（作 name 的定语）✓；(3) who/that（指人作主语）✓；(4) where（地点状语，限一词）✓；(5) when/that（时间名词 afternoon 后，限制性从句 that 可替代 when）✓；(6) why/that（reason 后，that 可替代 why）✓；(7) which/that（作 spent 的宾语）✓。初验发现的 (5)(6) 空漏列 that 的问题已消除，题干、语篇、题型、总分（7 分）与其余五空未变；standard 定位合适。
- `qb-v1-gext-english-attributive-04`：**verified**。官方答案 ABC，与独立答案一致。题干末尾标注“（多选）”，设问为关系词使用是否正确；解析以“正确答案：ABC。”开头，说明 A 的 who 作主语、B 的非限制性 where、C 的 why 与表语从句，并解释 D 的“非限制性定语从句不能用 that，指人作宾语应用 whom”错因；A/B/C 确实正确，D 确实错误，3 个正确项、按字母顺序，无第二正确项；standard 定位合适。
- `qb-v1-gext-english-attributive-05`：**verified**。官方答案 D，与独立答案一致。解析以“正确答案：D。”开头，说明 the only one 作先行词时 who 从句谓语用单数 has been（被动），以及逗号后指代整句的非限制性 which；逐项排除 A/C 的 have been 与 B 的 that；challenge 定位合适（“the only one of...”主谓一致与“逗号+which 指代整句”两处易错综合），无超纲，无答案泄漏。

### 重点口径复核

- **关系词成分分析**：01（地点状语→where）、02（介词 to 的宾语指人→to whom）、03（缺主语→which/whose/who/that；缺地点状语→where；缺时间状语→when/that；缺原因状语→why/that；缺宾语→which/that）、04（who/where/why 正确，非限制性 that 错误）、05（主谓一致+非限制性 which）均经逐句还原核对，选择型答案唯一。
- **“介词+关系代词”与限一词**：03 的 (4)(5)(6) 中 in which/on which/for which 均为两词，受“每空一词”限制不适用于本题；更新后的参考答案 (4) 只列 where，(5) 列 when/that，(6) 列 why/that，既保持限一词要求，又完整接受限制性从句中 that 替代关系副词的用法；评分明确 (4) 填 that/which 不得分、(5)(6) 填 which 不得分，边界清楚。
- **范围边界**：考查 who/whom/whose/which/that/where/when/why、非限制性从句、介词+关系代词、the only one...who 主谓一致与 which 指代整句，均在本点 scope/keyPoints 内；未考关系代词 that 的罕见古旧用法、生僻介词搭配、同位语从句/强调句核心辨析，符合 avoid。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=语法与词汇，title=定语从句）；`level=basic`、`recommended=true` 与定语从句作为高考高频基础语法点的定位相符；`aliases` 6 个、`keyPoints` 5 条；`summary` 一句话；`scope` 覆盖 who/whom/whose/which/that/as、when/where/why、限制性与非限制性、“介词+关系代词”、主谓一致、关系词省略与 only/all/最高级规则；`keyPoints` 覆盖成分判断、关系副词与介词+which、非限制性、only/all/最高级与主谓一致、与并列句/同位语从句辨析；`examFocus` 说明语法填空、单项选择、短文改错及阅读写作中的考查；`avoid` 明确排除生僻古旧关系结构、争议分析及无先行词/语境的孤立短语；`v1Links=[]` 合法；元数据无违规占位、链接、图片或禁用词；本次修复未改动元数据。
- 题库与格式：顶层字段齐全且 `topic=定语从句`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-attributive-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source=原创`，tags 3–4 个；选择题恰 4 项且文本不重复、`reference=""`；03 的 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀（01“正确答案：B。”、02“正确答案：A。”、04“正确答案：ABC。”、05“正确答案：D。”）均与答案一致；无图片、二维码、外部链接、答案泄漏或禁用词。
- 答案分布：01 B、02 A、04 ABC、05 D，与 `workplan.json` 中 EN-2 的 targets 完全一致；01/02/05 字母 B/A/D 互不相同；04 组合 ABC 为 3 个正确项、按字母顺序，合规。
- 只读校验：修复后复跑 `validate-extension.mjs --only=gext-english-nonfinite,gext-english-attributive,gext-english-noun-clauses,gext-english-adverbial-special,gext-english-word-formation`，结果为 PASS（0 error、0 warning；5/5 点、25 题；single 15 / multi 5 / short 5；basic 5 / standard 15 / challenge 5）。结构校验不替代独立求解；03 的等价答案与评分已由上述逐空复核确认。
- 原创与合规：03 语篇（社区图书馆）、04 校园生活句、05 李华参赛句与 01/02 情境句均为自拟；李华、Ms Lin 为虚构常见人物，无真实品牌、隐私、歧视或争议话题；无外部依赖、图片或答案泄漏。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”建议；本点为高频核心点，`true` 合理。EN 语法点 `examFocus` 中“单项选择/短文改错”属传统/校内题型表述，新高考统一题型以语法填空等为主，建议类别层面统一口径；不影响本点结论。

## 修复与复核

已修复并复核通过。2027-01-01 初验发现 `qb-v1-gext-english-attributive-03` 第(5)(6)空的参考答案与评分未接受标准等价关系词 that：`The reason that Ms Lin started the library is simple...` 与 `the afternoon that we organized...` 均为正确英语，满足“a suitable relative word / one word”，而原评分会把写 that 的正确作答判错；初验据此判定该题为有修改后通过，并建议 (6) 改为 why/that、(5) 改为 when/that，(4) 仍只接受 where、非限制性从句填 that 仍不得分，同步修正解析。作者已完成 task-79 修订（仅改该题 reference 与 explanation）：参考答案更新为 (1) which (2) whose (3) who/that (4) where (5) when/that (6) why/that (7) which/that；评分明确每空一词、填出一个所列答案得 1 分，(5)(6) 填 that 与 when/why 同样得分、(4) 仅 where、(1) 非限制性 that 不得分、which 不得作关系副词填入 (5)(6)；解析补注限制性从句 that 可替代 when/why，并相应修正 (4)(5)(6) 的易错点说明。复核时逐空重解并与新答案核对：七空全部一致，无新增歧义或第二正确项；(1)(2)(3)(4)(7) 原判正确保持不变，(5)(6) 的 that 等价项已可得分；总分仍 7 分，题干、语篇、其余五空与 01、02、04、05 均未变（答案 B、A、ABC、D 与结构字段核对一致）。复跑只读校验为 PASS（0 error、0 warning）。本题点结论由“有修改后通过”更新为“通过”；全部 5 题（01–05）verified，无待修复项；可按流程将 task-60 置为 complete。
