# 验证记录 · 阅读理解：细节、推理与词义猜测（gext-english-reading-detail）

- 验证者：gext-v-en3
- 日期：2027-01-01
- 知识点：`gext-english-reading-detail`（模块：阅读与完形；分类：gext-english）
- 结论：通过（5/5 题 verified；含 2 条非阻塞性文字/依据备注）
- 逐题结论：01、02、03、04、05 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id`、`kind`、`difficulty`、`prompt`、`options`，遮住 `answer`、`reference`、`explanation`；03 为阅读简答，只看题干与四问。完成独立答案与文本依据后才打开完整题目文件对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-reading-detail-01`：**D（At 8:30 a.m.）**。原文 `Volunteers who want to help set up the tables should arrive by 8:30 a.m.`，即摆桌子的志愿者最迟 8:30 到。A 8:00 原文未提；B 9:00 是书市开始时间；C 10:00 是儿童故事角开始时间，均张冠李戴。
- `qb-v1-gext-english-reading-detail-02`：**C**。Ms Parker 紧接着解释 `The idea is that people leave with a fixed object and a new skill`，且前文说志愿者 `teach neighbours how to fix small things`、来访者被要求 `stay and watch`，故“不是免费修理店”指希望来访者学习修理，C 正确。A 与 `pay nothing for the repair`、自愿小额捐款矛盾；B 原文未对物品价值设限；D 与志愿者带工具教修理、已修好 200 多件物品的事实相反。
- `qb-v1-gext-english-reading-detail-03`：独立答案：**(1)** 祖母想让 Nora 走出去，留意/寻找值得记住的事物，并帮助她排解孤独、适应新城镇（依据：Nora 思念旧友、晚上待在房间；祖母递相机说 `Go and find three things worth remembering`）。**(2)** 让坐下等公交车的人有一个明亮、愉快、舒适的坐处（依据：`so that people who sit down have somewhere cheerful to wait for the bus`）。**(3)** 因为她不再只想旁观、拍照，而是想参与、帮忙（依据：`this time without her camera`；男孩 `invited her to help him for an afternoon`；她帮卖柠檬水并用收入买冰淇淋分享）。**(4)** 一种可以折叠起来、不用时收放的桌子（依据：`a boy selling lemonade at a folding table`，folding 由 fold 转化，指“可折叠的”）。
- `qb-v1-gext-english-reading-detail-04`：**ACD**。A 真：`an adult 'driver' walks at the front and a 'conductor' at the back`，前有成人带队、后有领队角色（conductor 为成人属 walking bus 语境下的一步推断，见非阻塞性备注）；B 假：`Children who live too far away to walk the whole route can join at one of the later stops`，并非所有孩子都从第一站走全程；C 真：家长抱怨 `the roads outside the school were crowded with cars at drop-off time`，项目由此开始；D 真：学生 `have made friends with children from other classes`，部分学生在社交上受益。
- `qb-v1-gext-english-reading-detail-05`：**B**。馆长的话 `People come for the seeds, but they stay for the conversations` 意为人们最初为种子而来，却因彼此的交谈而留下；前文每月第一个周六的换种早晨、有经验园艺者解答新手问题，说明种子柜也把邻里聚在一起，B 正确。A 把“停留交谈”曲解为“交谈时间比选种时间长”，原文未作时间比较；C 原文未说“对话活动多于换种活动”；D 与十月归还量为取走量三倍多的事实相反。

## 对照结果

- `qb-v1-gext-english-reading-detail-01`：verified。官方答案 D，与独立答案一致。解析以“正确答案：D。”开头，定位 `arrive by 8:30 a.m.`，并说明 A 无依据、B 是书市开始时间、C 是故事角开始时间。基础单选，应用文时间信息定位；难度 basic 合适。
- `qb-v1-gext-english-reading-detail-02`：verified。官方答案 C，与独立答案一致。解析说明 `leave with a fixed object and a new skill`、志愿者教修理与请来访者观看，并逐项排除 A（与免费及自愿捐款矛盾）、B（未限制价值）、D（与事实不符）。标准单选，需由引语回扣上下文解释；难度 standard 合适。
- `qb-v1-gext-english-reading-detail-03`：verified。参考答案四问与独立答案对应，均能在原文定位：(1) 祖母的意图与 Nora 的孤独背景；(2) `somewhere cheerful to wait for the bus`；(3) `without her camera` 与受邀帮忙的对比；(4) `folding table` 的构词与摆摊语境。评分要点满分 8 分、每问 2 分，逐问列出满分条件、部分给分条件（如 (1) 只照抄引语得 1 分、需再答出意图或效果；(2) 只写让长椅漂亮得 1 分；(4) 写出 `a table that can be folded` 即得 2 分）、零分条件，并说明接受同义改写、拼写小错与语法错误的处理；可操作。解析含“思路/易错点”，与参考答案一致；难度 standard 合适，考查细节、一步推断与词义猜测的配合。
- `qb-v1-gext-english-reading-detail-04`：verified。官方答案 ACD，与独立答案一致。解析以“正确答案：ACD。”开头，说明 A 的 driver/conductor 分工、C 的项目起因、D 的社交收益，并解释 B 与“可在后面站点加入”的原文相反。题干末尾标注“（多选）”，3 个正确项、按字母顺序；难度 standard（跨句细节与推断）合适。A 项 “another adult” 的表述见非阻塞性备注。
- `qb-v1-gext-english-reading-detail-05`：verified。官方答案 B，与独立答案一致。解析说明引语的整体含义与换种早晨的邻里交流，并逐一排除 A（过度推断时间长短）、C（无中生有）、D（与归还量事实相反）。challenge 来自对隐喻性引语的语境推断，而非生词；难度 challenge 可接受，未超纲。

### 重点口径复核

- **细节定位**：01 的时间、04 的项目起因、人数/路线限制、05 的归还量均有明确原文依据；B/C/D 等干扰项均能明确排除，无“表述不完整但正确”被当作错误项的情况。
- **推断限度**：02 的引语含义、05 的馆长话语均要求回扣上下文，不能作字面时间比较或无依据引申；04 A 的 conductor 成人身份属 walking bus 语境下的一步合理推断，原文只明确 driver 为 adult，已在非阻塞性备注中提示可润色。
- **词义猜测**：03 (4) 的 folding table 由 fold 构词与“摆摊卖柠檬水”语境双重支持；05 的引语由后文换种活动与“邻居交流”支持，均非生僻词或外部知识依赖。
- **简答表达与评分**：03 四问均要求英语作答，参考答案完整，评分要点覆盖满分、部分分、零分及等价表达；未要求照搬范文句式，可操作。
- **范围边界**：五篇材料分别为应用文通知、社区项目介绍、记叙文、校园项目说明、社区种子库报道；未考图片、图表附件、外部网址或专业背景知识，符合 scope/avoid。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=阅读与完形，title=阅读理解：细节、推理与词义猜测）；`level=basic`、`recommended=true` 与细节/推断/词义猜测作为高考阅读高频基础点的定位相符；`aliases` 5 个（要求 2–6）；`keyPoints` 5 条（要求 4–6），覆盖关键词定位与同义替换、直接陈述与一步推理、上下文/构词猜词、排除过度推断、英语简答，均与题目对应；`scope` 覆盖记叙文、说明文、应用文的细节、推理与词义猜测，`examFocus` 说明高考阅读细节/推断占比与词义猜测的构词、上下文路径，`avoid` 排除图片/图表/外部网址、脱离原文臆断、专业或生僻词与依据不足的推断，均与题目一致；`v1Links=[]` 合法。
- 题库与格式：顶层字段齐全，`topic=阅读理解：细节、推理与词义猜测`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-reading-detail-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source` 均为“原创”，tags 4–5 个；选择型 `reference` 为空；03 的 `options`/`answer` 为空，`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析均以“正确答案：X。”开头且与答案一致；03 解析含“思路/易错点”。5 题均落在本点 scope 内，未发现越界或超纲。
- 答案分布：01 D、02 C、04 ACD、05 B，与 `workplan.json` EN-3 的 targets 完全一致；01/02/05 答案字母 D/C/B 互不相同；04 组合 ACD 合规。
- 只读运行 `validate-extension.mjs --only=gext-english-cloze,gext-english-reading-detail,gext-english-reading-main,gext-english-seven-five-grammar,gext-english-writing-app,gext-english-writing-continuation`：PASS，0 error、0 warning；6/6 点、30 题。
- 原创与合规：对“Westbrook Library will hold a second-hand book fair”“The community centre on Hill Road”“When twelve-year-old Nora moved to a new town”“Every Wednesday morning, a bright orange line of children”“The public library in the small town of Elmwood”等独特句段做公开网页检索，未检索到相同语篇（搜索抽查，非全文查重）；与扩展包及 v1 题库内部 8 词 shingle 比对，未见与其他题目的语段复用；无真实品牌、真实个人隐私、歧视或争议性内容；无图片、二维码、外部链接、答案泄漏或禁用占位词。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”的建议；本点为高考高频核心点，`true` 合理，类别整体比例由负责人统筹。

### 非阻塞性备注

- **`qb-v1-gext-english-reading-detail-04` A 项“another adult”的依据表述（非阻塞）**：原文只把 `driver` 明确为 `adult`（`an adult 'driver' walks at the front and a 'conductor' at the back`），conductor 的成人身份属对 walking bus 角色与“children 为乘客”语境的一步合理推断，符合本点 scope 允许的“合理推断”；B 明确错误，C、D 有直接原文依据，故不构成第二答案或条件不足。若后续统一润色，建议把原文改为 “two adults: a 'driver' walks at the front and a 'conductor' at the back”，或把 A 项改为 “The walking bus has an adult leader at the front and a conductor at the back”，使 A 项依据更显性（非必须，不阻塞本次通过）。
- **`qb-v1-gext-english-reading-detail-01` 解析措辞（非阻塞）**：解析把 `arrive by 8:30 a.m.` 转述为“最迟应在 8:30 前到达”。“by 8:30”含 8:30 这一时刻，答案 D 即 8:30；建议后续润色为“最迟应在 8:30（含）前到达/不晚于 8:30”，避免“前”字被读成不含 8:30。答案与给分判断不受影响（非阻塞）。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、条件不足、材料不足以推出答案、超纲、解析不一致或影响结论的歧义。A 项 “another adult” 属语境下的一步合理推断，01 解析中“8:30 前”的转述属措辞细化，均不构成修改要求，不影响本次通过结论。不确定项：原创性未做全网逐字查重，依据公开网页抽查、内部 n-gram 比对与题面证据判断；英语类 `recommended=true` 占比 100% 为类别级观察，交负责人统筹。
