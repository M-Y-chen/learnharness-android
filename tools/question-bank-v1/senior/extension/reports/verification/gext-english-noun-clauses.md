# 验证记录 · 名词性从句（gext-english-noun-clauses）

- 验证者：gext-v-en2
- 日期：2027-01-01
- 知识点：`gext-english-noun-clauses`（模块：语法与词汇；分类：gext-english）
- 结论：通过（5/5 题 verified；含 1 条非阻塞性评分口径说明）
- 逐题结论：01、02、03、04、05 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 为汉译英简答，只看题干），不读取 `answer`、`reference`、`explanation`；完成逐题独立答案与依据后才打开完整题目对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-noun-clauses-01`：**D（What）**。全句缺主语，从句 the old gardener said at the meeting 中 said 缺宾语；用连接代词 what 引导主语从句并在从句中作 said 的宾语，表示“那位老园丁在会上说的话”。A That 在名词性从句中不作成分，无法补足 said 的宾语；B Which 需有选择范围；C It 不能引导从句，作形式主语时句子结构不完整。
- `qb-v1-gext-english-noun-clauses-02`：**C（what）**。wondering 后为宾语从句；从句 he really meant ___ by 'a fresh start' 中 meant 缺宾语，用 what 作 meant 的宾语，表示“他所说的‘重新开始’究竟是什么意思”。A that 不作成分；B which 需选择范围；D whether 表“是否”，不能充当 meant 的宾语，句子不完整。
- `qb-v1-gext-english-noun-clauses-03`：独立译文（对照前）：
  - (1) What surprised us was that the usually quiet boy won first prize in the speech contest.（主语从句 what + 表语从句 that；事情发生在过去，用一般过去时 won；“令我们惊讶的是”也可用形式主语 It surprised us that...）
  - (2) I don't know whether/if he has received our invitation.（“是否”用 whether/if 引导宾语从句；从句陈述语序；“已经收到”用现在完成时 has received）
  - (3) The fact is that she has never been to that small seaside town.（“事实是”后接 that 引导的表语从句，that 不作成分；“从未去过”用现在完成时 has never been to）
  - (4) When we will set off has not been decided yet. / It has not been decided yet when we will set off.（when 引导主语从句，从句用陈述语序；“还没有确定”用现在完成时被动；“出发”亦可用 set out/leave）
  - (5) Please tell me what you said at the meeting yesterday.（what 引导宾语从句并作 said 的宾语；陈述语序；yesterday 用一般过去时）
- `qb-v1-gext-english-noun-clauses-04`：**BD**。A 错误：“是否”应用 whether/if，whether...or not 为固定搭配，that 不能与 or not 连用（I don't know that he will come to the party or not 不成立）。B 正确：What 引导主语从句并在从句中作 said 的宾语，整个主语从句作 made 的主语。C 错误：宾语从句应用陈述语序，应为 where I bought the dictionary，不能用 where did I buy。D 正确：that 引导同位语从句说明 the news 的具体内容，that 不作成分，从句 our team had won the final match 结构完整。故正确项为 B、D。
- `qb-v1-gext-english-noun-clauses-05`：**B（What; that）**。第一空：主语从句 What touched us most，What 作 touched 的主语，表示“最打动我们的事物”；第二空：与 not the gift itself 构成 not...but... 并列，用 that 引导表语从句，that 不作成分，从句 the old couple had kept their promise for forty years 结构完整。A 的 That 不能作 touched 的主语；C 的 which 不能在此引导表语从句说明事实；D 的 It 不能引导主语从句，句子缺主语。

## 对照结果

- `qb-v1-gext-english-noun-clauses-01`：**verified**。官方答案 D，与独立答案一致。解析以“正确答案：D。”开头，说明 what 引导主语从句并在从句中作 said 的宾语，逐项解释 A（that 不作成分，said 缺宾语）、B（which 需选择范围）、C（it 不能引导从句）的错因；基础单选，单步成分判断，basic 定位合适。
- `qb-v1-gext-english-noun-clauses-02`：**verified**。官方答案 C，与独立答案一致。解析以“正确答案：C。”开头，说明 wondering 后宾语从句中 meant 缺宾语，用 what 补足，并排除 that/which/whether；对 D 的说明“whether 不能充当 meant 的宾语”正确（其假设句略嫌绕，但结论与错因成立，不影响答案与解析可理解性）；standard 定位合适。
- `qb-v1-gext-english-noun-clauses-03`：**verified**。参考答案五句与独立译文一致：(1) What surprised us was that the usually quiet boy won first prize in the speech contest.；(2) I don't know whether/if he has received our invitation.；(3) The fact is that she has never been to that small seaside town.；(4) When we will set off has not been decided yet. / It has not been decided yet when we will set off.；(5) Please tell me what you said at the meeting yesterday.。评分要点满分 10 分、每小题 2 分（连接词与结构 1 分＋时态/语序/用词/拼写 1 分），逐项给出可接受结构（(1) It surprised us that...；(3) It is a fact that...；(4) We haven't decided when we will set off. 等含宾语从句的等价表达），并规定疑问语序、误用连接词、改变原意、拼写与大小写的扣分；可操作。解析按“判断从句类型→确定连接词与语序”给思路，易错点覆盖 that/what 混用、疑问语序、时态与拼写，自洽。汉译英句子均为校园/家庭日常情境，自包含；standard 定位合适。
- `qb-v1-gext-english-noun-clauses-04`：**verified**。官方答案 BD，与独立答案一致。题干末尾标注“（多选）”，设问为名词性从句使用是否正确；解析以“正确答案：BD。”开头，说明 B 的 What 主语从句、D 的 that 同位语从句，并解释 A（whether...or not，that 不能与 or not 连用）、C（宾语从句须陈述语序）的错因；A、C 确实错误，B、D 确实正确，2 个正确项、按字母顺序，无第二正确项；standard 定位合适。
- `qb-v1-gext-english-noun-clauses-05`：**verified**。官方答案 B，与独立答案一致。解析以“正确答案：B。”开头，说明 What touched us most 主语从句与 not...but... 并列的 that 表语从句，并逐项排除 A（That 不能作 touched 的主语）、C（which 不能引导该表语从句）、D（It 不能引导主语从句，句子缺主语）；两空综合主语从句连接代词与 not...but... 表语从句，属多步综合型挑战；challenge 定位可接受，未超纲，无答案泄漏。

### 重点口径复核

- **连接词成分判断**：01/02/05 均先看从句缺什么成分：said/meant/touched 缺宾语或主语→what；05 第二空从句成分完整→that；02 排除 whether/that/which 的理由成立。
- **语序与时态**：03 的 (2)(3)(4)(5) 均要求陈述语序，现在完成时（has received / has never been / has not been decided）与一般过去时（won / said）与汉语时间信息对应；参考答案与评分一致；04 的 C 项通过错误语序 set 干扰。
- **同位语从句与定语从句**：04 的 D 项 that 引导同位语从句说明 the news 的内容，that 不作成分、从句完整，判断正确；未把该辨析作为偏僻难题，符合 avoid。
- **范围边界**：5 题均在主语、宾语、表语、同位语从句及 it 形式主语范围；未考多重嵌套、虚拟语气、疑问词+ever 生僻辨析；题题有足够语境，符合 scope/avoid。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=语法与词汇，title=名词性从句）；`level=basic`、`recommended=true` 与名词性从句作为高考高频基础语法点的定位相符；`aliases` 6 个、`keyPoints` 5 条；`summary` 一句话；`scope` 覆盖 that、whether/if、连接代词、连接副词引导四类名词性从句，陈述语序与时态呼应，it 作形式主语/形式宾语，以及同位语从句与定语从句辨析；`keyPoints` 覆盖成分判断、陈述语序与时态、that 与 what 区分、whether 与 if 差别、it 形式结构与同位语/定语辨析；`examFocus` 说明语法填空、单项选择、短文改错及阅读写作中的考查；`avoid` 排除多重嵌套、偏僻辨析、虚拟语气及生僻疑问词辨析；`v1Links=[]` 合法；元数据无违规占位、链接、图片或禁用词。
- 题库与格式：顶层字段齐全且 `topic=名词性从句`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-noun-clauses-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source=原创`，tags 3–4 个；选择题恰 4 项且文本不重复、`reference=""`；03 的 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀（01“正确答案：D。”、02“正确答案：C。”、04“正确答案：BD。”、05“正确答案：B。”）均与答案一致；无图片、二维码、外部链接、答案泄漏或禁用词。
- 答案分布：01 D、02 C、04 BD、05 B，与 `workplan.json` 中 EN-2 的 targets 完全一致；01/02/05 字母 D/C/B 互不相同；04 组合 BD 为 2 个正确项、按字母顺序，合规。
- 只读校验：`validate-extension.mjs --only=gext-english-nonfinite,gext-english-attributive,gext-english-noun-clauses,gext-english-adverbial-special,gext-english-word-formation` 为 PASS（0 error、0 warning；5/5 点、25 题）。
- 原创与合规：03 的五句为常见学习/家庭/校园情境自拟句；其余为自拟单句与校园/社区生活句；无真实品牌、隐私、歧视或争议话题；无外部依赖、图片或答案泄漏。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”建议；本点为高频核心点，`true` 合理。EN 语法点 `examFocus` 中“单项选择/短文改错”属传统/校内题型表述，新高考统一题型以语法填空等为主，建议类别层面统一口径；不影响本点结论。

### 非阻塞性评分口径说明

- `qb-v1-gext-english-noun-clauses-03` 第(1)句评分对 “It surprised us that...” 给满分，对 “We were surprised that...” 扣 0.5 分：两者都含名词性从句，但前者以事件作主语（what 从句或 it 形式主语），保持了“令我们惊讶的是”的名词性主语结构；后者改为描述人的感受，未体现该结构。该宽严差异属评分设计，规则已明示、可操作，且 03 参考满分句 “What surprised us was that...” 正确，不影响本题答案与通过结论；若后续统一润色，可在评分要点中补一句“须以事件/事物作主语（what 从句或 it 形式主语）”，使扣分依据更显性（非必须）。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、语法口径错误、条件不足、超纲、解析不一致或明显歧义，无待修复项。以上非阻塞性评分口径说明与类别级观察不改变任何给分结论，不构成修改要求。
