# 验证记录 · 应用文写作（gext-english-writing-app）

- 验证者：gext-v-en3
- 日期：2027-01-01
- 知识点：`gext-english-writing-app`（模块：写作；分类：gext-english）
- 结论：通过（5/5 题 verified；含 1 条非阻塞性词数容差备注）
- 逐题结论：01、02、03、04、05 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id`、`kind`、`difficulty`、`prompt`、`options`，遮住 `answer`、`reference`、`explanation`；03 为应用文写作简答，只看题干与三条要点。完成独立答案/写作提纲与依据后才打开完整题目文件对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-writing-app-01`：**B（Yours sincerely, Li Hua）**。写信人是 Li Hua，收信人是外教 Ms Green；虽未见过面，但称呼中已用对方姓名（Ms Green），正式申请邮件应以 `Yours sincerely` 收束并另起署名。A `Cheers!` 过于随意，多用于熟人；C `Love` 过于亲密；D `Catch you later` 是口语化的“回头见”，均不适合正式申请邮件。
- `qb-v1-gext-english-writing-app-02`：**A**。邮件主线为“感谢上周五急救讲座—说明效果—邀请六月再来做基础生命支持培训”。空白处应承接感谢并具体说明讲座效果、自然引出邀请。A 以“几位成员已因此报名急救课程”具体肯定讲座的实用价值，语气真诚，与下文邀请衔接自然。B 以 Li Hua 口吻说“自己不能参加六月培训”，与写信人邀请对方来访的身份和目的矛盾；C 泛谈急救是必修课，与感谢、邀请主线无关；D 询问收费，不符合学生志愿团队致谢并邀请公益培训的语境。
- `qb-v1-gext-english-writing-app-03`：独立写作提纲（对照前）：文体为申请邮件，读者为 Ms Green，目的为申请英语书展志愿者；第一段自我介绍并点明申请；第二段写明申请岗位（如引导、整理书籍或介绍图书）及理由，并用一两条经历或能力证明适合；第三段说明准备行动并礼貌收尾。格式 `Dear Ms Green,` 开头、`Yours sincerely, Li Hua` 结尾；正文约 80–100 词；语气礼貌、自信不过分自夸；人称第一人称，时态以现在时、将来时为主，经历用过去时。
- `qb-v1-gext-english-writing-app-04`：**AD**。A 明确对象（all senior students）、报名地点（club office）与截止日期（before May 10），信息具体、语气得体，适合通知；D 说明奖励（prizes and certificates）与演讲展示（posted on the school website），信息清楚、客观，适合通知。B `You'd better not..., or you'll regret it for the rest of your life` 夸张、带施压/威胁意味，不符合校园通知语体；C `I think it's going to be a lot of fun, maybe` 过于口语化且表达不确定，通知应明确、肯定。
- `qb-v1-gext-english-writing-app-05`：**D**。空白是邀请信收尾段，应表达期待、请对方回复并交代下一步安排。D `I do hope you can come` 表达诚意，`Please let me know by Thursday` 给出回复期限，`so that I can book a place for you` 说明原因，与上文课程免费、材料提供、课后午餐的安排衔接自然。A 突然说“有数学考试、改天再约”，与邀请目的矛盾；B 介绍艺术中心楼层与礼品店，偏离邀请；C 泛谈书法历史与流行，未完成“邀请并请回复”的交际任务。

## 对照结果

- `qb-v1-gext-english-writing-app-01`：verified。官方答案 B，与独立答案一致。解析以“正确答案：B。”开头，说明正式申请邮件的结尾要求，并逐一解释 A（随意）、C（过于亲密）、D（口语化）不得体。基础单选，单步判断邮件结尾得体性；难度 basic 合适。
- `qb-v1-gext-english-writing-app-02`：verified。官方答案 A，与独立答案一致。解析说明空白处需承接感谢、具体说明讲座效果并引出邀请，并解释 B（与写信人身份/目的矛盾）、C（泛谈必修课，偏离主线）、D（询问收费不合语境）错因。标准单选，需理解邮件结构与语气；难度 standard 合适。题干为完整感谢+邀请邮件，自包含。
- `qb-v1-gext-english-writing-app-03`：verified。参考内容与独立提纲对应：审题分析（文体、读者、目的、人称、时态、语气）、三段式结构提纲、申请/理由/经历/准备/收尾表达要点、参考范文、评分要点与分档。范文核对：申请岗位为 guide 并给理由（enjoy meeting people; can introduce books in both English and Chinese）；适合性有读书节引导经历（guided visitors and answered questions）与阅读英文小说、能推荐图书两处；准备行动为 familiarise with the layout and practise spoken English；称呼、落款齐全；按空白分词正文 105 词，与标注“约 105 词”一致，属“about 80–100 words”的可接受范围。评分满分 15 分：内容 6 分（岗位及理由 2、经历或能力 2、准备 2）、语言 5 分、结构 2 分、格式与得体性 2 分；另设词数（70–130 词外扣分）、分档（13–15/10–12/7–9/4–6/1–3）与“范文不是唯一答案、不因未用高级词压低分数”的说明，可操作。解析含“思路/易错点”，与参考答案一致；难度 standard 合适。
- `qb-v1-gext-english-writing-app-04`：verified。官方答案 AD，与独立答案一致。解析以“正确答案：AD。”开头，说明 A 的报名信息、D 的奖励与展示信息适合通知，并解释 B（夸张/施压）、C（口语化、不确定）错因。题干末尾标注“（多选）”，2 个正确项、按字母顺序；难度 standard（通知语体判断）合适。
- `qb-v1-gext-english-writing-app-05`：verified。官方答案 D，与独立答案一致。解析说明空白为邀请信收尾段，D 表达期待、回复期限与订位安排，并逐一排除 A（与邀请矛盾）、B（像广告宣传、偏离目的）、C（泛谈书法、未完成交际任务）。challenge 来自对邀请信收尾交际功能与语篇衔接的判断；难度 challenge 可接受，未超纲。

### 重点口径复核

- **应用文格式与得体性**：01 考正式邮件结尾；02 考感谢/邀请邮件的衔接；03 考完整申请邮件格式（Dear Ms Green, / Yours sincerely, Li Hua）；04 考通知语体；05 考邀请信收尾。五题覆盖“格式—衔接—得体—完整写作—语篇判断”，与 scope/keyPoints 对应。
- **标题与对象**：01 收信人已用姓名 Ms Green，故 `Yours sincerely` 合适；若为不知姓名的 `Dear Sir/Madam` 才用 `Yours faithfully`，选项中并无后者，B 为唯一正式得体的结尾。未发现第二正确项。
- **写作任务可操作性**：03 情境、岗位示例、三条要点、词数与格式要求清楚；范文覆盖全部要点，105 词与“about 80–100 words”兼容；评分维度、分值、分档与词数规则齐全，允许不同岗位与经历，未把范文当唯一标准。
- **范围边界**：五题均围绕申请、感谢/邀请、通知等应用文及语篇判断；未考真实学校、真实人物、真实品牌或隐私信息；“Li Hua”“Ms Green”“Mr Davis”“Xinghua High School”“City Art Centre”为通用虚拟名称，情境不指向具体真实机构；无图片、外部链接或专业背景知识依赖。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=写作，title=应用文写作）；`level=basic`、`recommended=true` 与高考高频基础写作点的定位相符；`aliases` 5 个（要求 2–6）；`keyPoints` 5 条（要求 4–6），覆盖文体/读者/目的判断、要点覆盖与细节补充、邮件/书信/通知格式、礼貌克制语气、句式与时态人称及词数控制，均与题目对应；`scope` 覆盖申请信、邀请信、感谢信、建议信、通知等及语篇中合适句式/衔接/修改判断，`examFocus` 说明新高考 80 词左右应用文与真实情境交际，`avoid` 明确不押题、不使用真实学校/人物/品牌信息、不要求泄露真实个人信息、不以华丽辞藻或超纲词为高分标准、不把唯一范文当标准，均与题目一致；`v1Links=[]` 合法。
- 题库与格式：顶层字段齐全，`topic=应用文写作`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-writing-app-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source` 均为“原创”，tags 3–4 个；选择型 `reference` 为空；03 的 `options`/`answer` 为空，`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析均以“正确答案：X。”开头且与答案一致；03 解析含“思路/易错点”。5 题均落在本点 scope 内，未发现越界或超纲。
- 答案分布：01 B、02 A、04 AD、05 D，与 `workplan.json` EN-3 的 targets 完全一致；01/02/05 答案字母 B/A/D 互不相同；04 组合 AD 合规。
- 只读运行 `validate-extension.mjs --only=gext-english-cloze,gext-english-reading-detail,gext-english-reading-main,gext-english-seven-five-grammar,gext-english-writing-app,gext-english-writing-continuation`：PASS，0 error、0 warning；6/6 点、30 题。
- 原创与合规：对“I am Li Hua, chair of the student volunteers' team”“I am writing to apply to be a volunteer at the English Book Fair”“I do hope you can come. Please let me know by Thursday”等独特句段做公开网页检索，未检索到相同语篇（搜索抽查，非全文查重）；“Li Hua”、申请邮件、英语书展为通用高考情境，范文与要点为自拟；内部 8 词 shingle 比对未见与其他题目语段复用；无真实品牌、真实个人隐私、歧视或争议性内容；无图片、二维码、外部链接、答案泄漏或禁用占位词。
- 选项长度：01 正确项 B 为 4 词、其余 3–5 词；02 正确项 A 为 17 词、其余 13–16 词；05 正确项 D 为 25 词、其余 16–20 词；正确项略长主要因需完整表达交际功能，未呈系统性最长/最短规律，且干扰项的语体/衔接错误明确，无直接答案泄漏（非阻塞）。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”的建议；本点为高考高频核心点，`true` 合理，类别整体比例由负责人统筹。

### 非阻塞性备注

- **`qb-v1-gext-english-writing-app-03` 词数容差（非阻塞）**：题干为 “Write about 80–100 words”，范文正文 105 词（标注“约 105 词”，说明属“80–100 词左右”可接受范围），评分要点规定“少于 70 词或多于 130 词酌情扣 1 分”。以 “about” 理解，105 词与“左右”兼容，评分区间偏宽但可操作，不构成与题干的实质冲突；若后续统一润色，可将评分区间收紧为“少于 80 词或多于 120 词”，并把范文压缩到 100 词内，使示例与题干数字严格对齐（非必须，不阻塞本次通过）。
- **选项长度（非阻塞）**：见上，正确项在个别题略长（02 A、05 D），但均为完整表达交际功能所需，干扰项错误明确，不构成答案线索。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、条件不足、格式或得体性错误、超纲、解析不一致或评分不可操作。03 的范文与评分核对一致，词数容差属放宽而非排斥正确作答；以上非阻塞性备注不构成修改要求，不影响本次通过结论。不确定项：原创性未做全网逐字查重，依据公开网页抽查、内部 n-gram 比对与题面证据判断；英语类 `recommended=true` 占比 100% 为类别级观察，交负责人统筹。
