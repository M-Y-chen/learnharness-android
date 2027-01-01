# 验证记录 · 听力理解与情景交际（文本化训练）（gext-english-listening）

- 验证者：gext-v-en1
- 日期：2027-01-01
- 知识点：`gext-english-listening`（模块：听力与交际；分类：gext-english）
- 结论：通过
- 逐题结论：5/5 verified，无待修复项。

## 独立求解摘要

盲解方法：先仅读取题目的 `id`、`kind`、`difficulty`、`prompt`、`options` 字段，遮住 `answer`、`reference`、`explanation`，完成独立答案后才打开完整题目文件对照。以下为对照前得到的答案与依据；本点全部语篇均已完整印在题干中，不依赖音频。

- `qb-v1-gext-english-listening-01`：**A（At 3:30）**。女士问是否仍按四点（at four）在图书馆见面；男士嫌四点晚，因为科学报告五点截止（due at five），提议改成三点半（three thirty）；女士回答 Sure 并说 See you at the library then，说明同意 3:30。B 是最初提议、被否定；C 未出现；D 是报告截止时间。
- `qb-v1-gext-english-listening-02`：**B（50 yuan）**。女士问是否每节课 45 元；男士说明非会员 50 元、会员 45 元；女士最后说女儿还不是会员，故按非会员价 50 元。A（40 元）、D（55 元）无依据；C（45 元）是会员价。
- `qb-v1-gext-english-listening-03`：独立答案：(1) To tell Mr. Chen that the book he reserved, *A Short History of Greenfield*, has arrived and can be collected at the front desk. (2) From 9:00 a.m. to 6:00 p.m., Tuesday to Sunday. (3) His library card and the reservation number 4-2-7-6. 依据：开头点明来电目的；from nine in the morning to six in the evening, Tuesday to Sunday 给出开放时间；When you come, please bring ... 给出携带物品。
- `qb-v1-gext-english-listening-04`：**AB**。A 真：女士回答 I did，并讲述进山、走小路上湖、鞋子被淋湿，说明周末在山里徒步；B 真：因周六上午下雨不得不改变计划，等到中午雨停才出发，即比原计划晚；C 假：她手机中途没电，多数照片是 Daniel 拍的；D 假：他们走到湖边并在天黑前返回，还提到山顶风景，未失败。
- `qb-v1-gext-english-listening-05`：**C**。Lily 说 I'd rather not take over his part without talking to him first，但“如果 Sam 到明天中午还没发来任何内容（if he hasn't sent anything by tomorrow noon）”，就请 Hall 老师把 Sam 调到资料部分、由自己做幻灯片。她的条件句以“明天中午”为期限，故接下来最可能是等到明天中午再决定。A 被她“不愿未经沟通就接手”否定；B 中 Mark 只提议一起做幻灯片或周四晚检查，并未提议找 Sam 谈；D 把原文的“把 Sam 调到资料部分”误读为把 Lily 调走。

## 对照结果

- `qb-v1-gext-english-listening-01`：verified。官方答案 A，与独立答案一致；解析准确指出 three thirty 与 3:30 的对应，并逐项说明 B（最初提议）、C（未出现）、D（报告截止时间）的错因。题干为自包含短对话，时间信息唯一；难度 basic（单步时间信息）与 01 定位相符。
- `qb-v1-gext-english-listening-02`：verified。官方答案 B，与独立答案一致；解析说明非会员 50 元、会员 45 元的价差，并正确排除 C 及无依据的 A、D。标准单选需两步（识别“非会员”→选择 50 元）；难度 standard 合适。对话完整，无音频依赖。
- `qb-v1-gext-english-listening-03`：verified。参考答案三问与独立答案对应：(1) 预订的书已到并可在前台领取（reference 的 waiting for him at the front desk 是对 collect it at the front desk 的合理转述）；(2) 9:00–18:00，周二至周日；(3) 借书证与预约号 4-2-7-6。评分要点满分 6 分（每问 2 分），写明 (1) 完整答案与笼统答案的给分差异、(2) 时段与开放日各 1 分及 Tuesday through Sunday 等价表达、(3) 证件与号码各 1 分、号码错误扣 1 分，并规定英语作答与拼写小错处理；参考答案以完整句给出，三问信息均见原文。解析定位关键句并提醒勿把“周一归还总馆”误作开放日。语篇为完整电话留言，信息充分、自包含；难度 standard 合适。
- `qb-v1-gext-english-listening-04`：verified。官方答案 AB，与独立答案一致；A、B 均有对话依据，C、D 与原文相反；解析逐项引用原文。题干末尾标注“（多选）”，2 个正确项符合 2–3 项要求；难度 standard（跨轮信息判断与推断）合适。
- `qb-v1-gext-english-listening-05`：verified。官方答案 C，与独立答案一致；解析准确区分 A（Lily 未同意替 Sam 做）、B（Mark 未提议找 Sam 谈）、D（原文是 move Sam to the research part，不是把 Lily 调去资料组），并说明 C 的“等到明天中午”来自 if he hasn't sent anything by tomorrow noon 的条件句。完整对话自包含，推断依据均在文本内；难度 challenge（意图推断+多选项辨误）合适。

### 重点口径复核

- 文本化听力：01/02/04/05 使用 Read ...，03 使用 Read the phone message；所有对话、留言均完整印出，无“听录音”要求或外部音频依赖，信息足以独立作答，符合本点“文本化训练”定位与 avoid。
- 情景交际：02 的预约/问价、05 的提议（Why don't you ...）与委婉拒绝（I'd rather not ...）均通过对话内容体现；作答依据是话语信息，不依赖语气、语速等真实录音环境细节，符合 avoid 中“不把需要真实录音环境才能判断的语气细节作为唯一依据”。
- 多选：04 题干末尾有“（多选）”，答案 AB 按字母顺序；解析以“正确答案：AB。”开头，并解释 C、D 两个错误项。
- 难度：01 basic、02 standard、03 standard、04 standard、05 challenge，与 01–05 定位及 workplan 一致。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致；module 为“听力与交际”，title 为“听力理解与情景交际（文本化训练）”；aliases 5 个（要求 2–6）、keyPoints 5 条（要求 4–6）；`level=basic`、`recommended=true` 与听力基础核心点的定位相符；`scope` 覆盖文本化短对话、长对话、独白及事实获取、身份/意图/态度推断和情景功能，`examFocus` 说明高考听力与文本化训练的关系，`avoid` 排除了语音语调、方言俚语、真实人名品牌与依赖真实录音的细节，均准确；`v1Links=[]` 合法。
- 题库与格式：顶层字段与题目字段齐全；5 题 ID 连续唯一；`source` 均为“原创”，tags 2–4 个；选择型 `reference` 均为空字符串；03 的 `options`/`answer` 为空数组，`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析均以“正确答案：X。”/“正确答案：AB。”开头且与答案一致；03 解析以“思路/易错点”组织。
- 答案分布：01 A、02 B、04 AB、05 C，与 workplan 中 EN-1 的 targets 完全一致；01/02/05 答案字母互不相同；04 组合 AB 合规。
- 只读运行 `validate-extension.mjs --only=gext-english-listening,gext-english-nouns-pronouns,gext-english-adjectives-adverbs,gext-english-tense-voice,gext-english-modal-subjunctive`：PASS，0 error、0 warning；5/5 点、25 题（single 15 / multi 5 / short 5；basic 5 / standard 15 / challenge 5）。
- 原创与合规：语篇为自拟的图书馆、社区运动中心、校园学习等生活场景，无真实品牌、真实个人隐私、歧视或争议性内容；对若干独特句段做公开网页抽查未检索到相同语篇（搜索抽查，非全文查重）；无图片、二维码、外部链接、外部音频依赖、答案泄漏或禁用占位词。

### 非阻塞性备注

- `qb-v1-gext-english-listening-03` 的评分要点对“只写零散关键词、不能成句”每处酌扣 0.5 分，而题干只要求“answer the three questions in English”，参考答案均以完整句呈现。该扣分属评分严格度设置，三问信息点与满分 6 分规则完整、可操作，不影响答案唯一性、自包含性或入库；若后续统一润色，可在题干补 “in complete sentences” 使要求更显性（非必须，不阻塞本次通过）。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、条件不足、超纲、解析不一致或明显歧义，无待修复项。以上非阻塞性备注不构成修改要求，不影响本次通过结论。
