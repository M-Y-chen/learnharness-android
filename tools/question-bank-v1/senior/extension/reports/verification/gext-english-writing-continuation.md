# 验证记录 · 读后续写（gext-english-writing-continuation）

- 验证者：gext-v-en3
- 日期：2027-01-01
- 知识点：`gext-english-writing-continuation`（模块：写作；分类：gext-english）
- 结论：通过（5/5 题 verified；含 3 条非阻塞性备注：段落示例细节、故事篇幅、选项长度/类别比例）
- 逐题结论：01、02、03、04、05 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id`、`kind`、`difficulty`、`prompt`、`options`，遮住 `answer`、`reference`、`explanation`；03 为读后续写简答，只看题干故事、两段开头与任务要求。完成独立答案/续写提纲与依据后才打开完整题目文件对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-writing-continuation-01`：**D**。Jake 手冷、心跳快，看着舞台门想离开；随后看到前排妹妹举着 `You can do it!` 的卡片，才 `took a deep breath and stepped into the light`，说明是妹妹的支持让他下定决心，D 正确。A “forgotten his fear” 与手冷、心跳、想离开不符；B 文中未提名次/一等奖；C 文中未出现老师要求他上台。
- `qb-v1-gext-english-writing-continuation-02`：**C**。清单列着“学包饺子、看海、骑马、交一个新朋友”，Emma 一周未和同学说话；C 中她在页底写 `Me too`，既回应“交一个新朋友”，也解释了她随后主动归还笔记本并说 `I can help with the dumplings`（清单第一项），衔接最紧。A 放回原处并离开，与后文主动归还、提出帮忙矛盾；B 交给老师，不能解释她亲自走到女孩桌前并说“我会包饺子”；D 画猫只与封面图案相关，未回应清单，也不能引出“包饺子”互动。
- `qb-v1-gext-english-writing-continuation-03`：独立续写提纲（对照前）：第一段承接 `I took a deep breath and looked at the green paint again.`，写“我”从心疼、抗拒转为接受 Toby 的“河”的提议，两人分工（如勾画河岸、画小桥/纸船、添读书的孩子等），并写出“我”的心情变化；第二段承接 `The next afternoon, the judges stood in front of the finished mural.`，写评委的反应、作品结果与“我”的感悟（意外可以成为新意、合作与分享）。保持第一人称与一般过去时，两段首句原样使用；约 150 词；主题正向；细节前后一致。故事冲突（绿颜料毁掉草地与树根、截稿次日）、人物（Toby 常在门口看画、递来干净画笔）、伏笔（绿色像河、Toby 等待同意）均为续写依据。
- `qb-v1-gext-english-writing-continuation-04`：**CD**。C 正确：原文埋下 `her elderly neighbour, Mr Park, who had helped her practise` 的伏笔，第一段让 Lena 在紧张时想起 Mr Park 的陪伴与练习过程，既呼应伏笔又合理写出由紧张到自信的转变；D 正确：第二段首句“大厅沉默一秒”之后，写热烈掌声与 Mr Park 自豪的笑容，既符合现场由静到动，也自然点出“勇气在练习与他人支持中生长”的正向主题。A 错误：第二段首句 `When she finished` 表明 Lena 最终完成演讲，让她“忘词并离开舞台”会与首句矛盾，也违背她答应并坚持练习的人物发展；B 错误：让 Mr Park 长篇讲述自己会偏离主线、冲淡 Lena 的成长与掌声效果。
- `qb-v1-gext-english-writing-continuation-05`：**B**。空白处需从“无人应答、面临取消”的紧张气氛过渡到 Mia 主动请缨。B 中 `a shy girl who had never stood on a stage made up her mind` 不直接点名，却与下文 `It was Mia, the stagehand...` 及她“在侧台读遍剧本”的描写相呼应，`made up her mind` 紧接“中午前找不到替补就取消”的期限，制造了恰当的转折。A 错误：Daniel 咳得几乎说不出声，不可能再演主角，且下文明确说是 Mia；C 错误：其他演员讨论周末计划与“是否取消”的紧要问题无关；D 错误：Ms Reed 决定取消、学生回家，与下文 Mia 说 `I can do it` 及她随后登台矛盾。

## 对照结果

- `qb-v1-gext-english-writing-continuation-01`：verified。官方答案 D，与独立答案一致。解析以“正确答案：D。”开头，说明妹妹举卡片与 Jake 深呼吸上台的因果，并解释 A（紧张未消失、仍想离开）、B（未提名次）、C（未出现老师要求）错因。基础单选，故事理解与人物动机；难度 basic 合适。
- `qb-v1-gext-english-writing-continuation-02`：verified。官方答案 C，与独立答案一致。解析说明 `Me too` 回应“交一个新朋友”并解释后文“我会包饺子”，并逐一排除 A（与主动归还矛盾）、B（不能解释亲自归还并帮忙）、D（未回应清单、不能引出包饺子）。标准单选，句子衔接与情节推断；难度 standard 合适。
- `qb-v1-gext-english-writing-continuation-03`：verified。参考内容与独立提纲对应：原文分析（第一人称、冲突、伏笔、主题）、两段续写思路、段落示例、评分要点与分档。故事核对：正文约 242 词（不含两段开头与任务说明），包含设计壁画、因饿/心急（此处为事故）打翻绿颜料、Toby 建议把绿色变成河、截稿次日等完整信息；两段开头与示例首句完全一致。示例核对：第一段写“我”接受“河”的提议、说“树需要桥”、Toby 勾画河岸而“我”画小桥、工作到六点、心情从“只属于我的设计”转为“不那么在意是否只属于我”；第二段写 Ms Alvarez 询问桥的创意、Toby 脸红、校长宣布特等奖、“我”领悟“最好的部分不是计划中的树，而是意外的河”，主题正向、首尾呼应。按空白分词两段共 169 词（第一段约 87、第二段约 82），与标注“约 170 词”一致，属“约 150 词”的可接受范围；评分说明 25 分（内容 10、语言 8、衔接 4、规范与词数 3），逐项给出满分/扣分条件、词数（少于 120 或多于 200 扣 1–2 分）、只写一段或未用首句的封顶规则及五档参考，并明确允许不同合作细节与结尾（如提名、展出、同学称赞，不要求一定获奖），可操作、可迁移。解析含“思路/易错点”，与参考答案一致；难度 standard 合适。
- `qb-v1-gext-english-writing-continuation-04`：verified。官方答案 CD，与独立答案一致。解析以“正确答案：CD。”开头，说明 C 的伏笔呼应（Mr Park 帮她练习）与 D 的掌声、自豪笑容及成长主题，并解释 A（与 `When she finished` 及人物发展矛盾）、B（长篇自述偏离主线）错因。题干末尾标注“（多选）”，2 个正确项、按字母顺序；难度 standard（续写逻辑与人物一致性判断）合适。
- `qb-v1-gext-english-writing-continuation-05`：verified。官方答案 B，与独立答案一致。解析说明 B 的“不点名—下文揭晓 Mia”与“截止压力—下定决心”的衔接，并逐一排除 A（Daniel 失声、下文是 Mia）、C（讨论周末破坏紧张）、D（与下文矛盾）。challenge 来自对叙事转折与下文线索的综合判断；难度 challenge 可接受，未超纲。

### 重点口径复核

- **故事理解与伏笔**：01 的妹妹卡片、02 的清单与“包饺子”、04 的 Mr Park 帮练、05 的 Mia 读遍剧本，均为原文或题干明示信息；03 的续写提纲直接回扣“绿颜料像河—Toby 等待同意—截稿次日”三处伏笔，未要求超自然反转。
- **段落开头约束**：03 两段开头与示例首句一致；04 的 C/D 均与两段开头（`began to speak`、`When she finished, the hall was silent for a second`）相容；05 的 B 与下文 `It was Mia` 相容。未发现与首句冲突的“正确”项。
- **人物与时态一致性**：03 示例保持第一人称、一般过去时，Toby 的害羞（turned red）与“我”从抗拒到合作的成长一致；04 的 C/D 保持 Lena 的成长线与 Mr Park 的配角定位；05 的 B 以“a shy girl”引出 Mia，与后文 quiet voice 一致。
- **写作评分可操作性**：03 的 25 分覆盖内容、语言、衔接、规范与词数；明确“只写一段/未用首句总分不得进入第五档”“让 Toby 直接替‘我’完成扣 2–4 分”“两段缺少呼应扣 1–3 分”等，且强调范文非唯一、不要求一定获奖，规则完整、可执行。
- **范围边界**：材料均为原创校园/家庭生活故事，无恐怖、暴力、歧视、家庭悲剧或争议性话题；无图片、外部链接；续写任务不依赖图片或外部背景。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=写作，title=读后续写）；`level=advanced`、`recommended=true` 与读后续写作为高考高阶写作点的定位相符；`aliases` 5 个（要求 2–6）；`keyPoints` 5 条（要求 4–6），覆盖故事人物/冲突/伏笔、两段开头确定重点、动作/对话/心理/环境细节、人物与时态一致及正向主题、约 150 词篇幅内的完整与衔接，均与题目对应；`scope` 覆盖故事理解、两段开头续写、正向主题、约 150 词、衔接与人物一致性判断，`examFocus` 说明新高考约 300 词故事+两段开头+约 150 词续写及本点训练方式，`avoid` 排除图片依赖、恐怖/暴力/歧视/家庭悲剧/争议话题、脱离原文的反转或超自然情节、唯一样文与套作押题，均与题目一致；`v1Links=[]` 合法。
- 题库与格式：顶层字段齐全，`topic=读后续写`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-writing-continuation-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source` 均为“原创”，tags 3–4 个；选择型 `reference` 为空；03 的 `options`/`answer` 为空，`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析均以“正确答案：X。”开头且与答案一致；03 解析含“思路/易错点”。5 题均落在本点 scope 内，未发现越界或超纲。
- 答案分布：01 D、02 C、04 CD、05 B，与 `workplan.json` EN-3 的 targets 完全一致；01/02/05 答案字母 D/C/B 互不相同；04 组合 CD 合规。
- 只读运行 `validate-extension.mjs --only=gext-english-cloze,gext-english-reading-detail,gext-english-reading-main,gext-english-seven-five-grammar,gext-english-writing-app,gext-english-writing-continuation`：PASS，0 error、0 warning；6/6 点、30 题。
- 原创与合规：对“Jake had practised the piano piece for six weeks”“Emma had not spoken to anyone in her new class all week”“When our school announced a competition to design a mural”“The afternoon before the final check”“Lena had always been afraid of speaking in public”“The Spring Play was only two days away”等独特句段做公开网页检索，未检索到相同语篇（搜索抽查，非全文查重）；内部 8 词 shingle 比对未见与其他题目语段复用；无真实品牌、真实个人隐私、歧视或争议性内容；无图片、二维码、外部链接、答案泄漏或禁用占位词。
- 选项长度：01 正确项 D 为 7 词、其余 5–6 词；02 正确项 C 为 14 词、其余 12–13 词；05 正确项 B 为 18 词、其余 12–15 词；正确项略长主要因需完整表达情节/衔接，正确项未呈系统性最长/最短规律，干扰项错误明确，无直接答案泄漏（非阻塞）。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”的建议；本点为高考高频核心点，`true` 合理，类别整体比例由负责人统筹。

### 非阻塞性备注

- **`qb-v1-gext-english-writing-continuation-03` 段落示例第二段“桥的创意归属”（非阻塞）**：第一段示例中“我”先说 `'A river,' I said slowly. 'Then the tree needs a bridge.'`，是“我”提出桥；第二段示例却写 Ms Alvarez 问 `whose idea the bridge was`，而“我”答 `'That's Toby's,' I said`。从字面看，桥的创意归属与第一段有轻微张力；也可理解为“我”已学会分享功劳，把“河—桥”这一整体方案归功于 Toby，Toby 因此脸红，与“我”的成长主题并不矛盾。示例仍完整满足内容要点与评分维度，不影响题目、参考要点与评分可操作性。若后续统一润色，建议把第二段问句改为 `whose idea the river was`，或改为 `'The river is Toby's; the bridge is mine,' I said.`，既保留合作主题，又使前后事实完全一致（非必须，不阻塞本次通过）。
- **`qb-v1-gext-english-writing-continuation-03` 故事篇幅与示例词数（非阻塞）**：故事正文约 242 词（不含两段开头与任务说明），较元数据 `examFocus` 所述“通常提供约 300 词”偏短约两成；示例两段 169 词，较“约 150 词”高约 13%，评分规定 120–200 词内不扣分。两者均在“约/左右”的可接受范围，不影响续写任务、要点与评分；若后续希望与典型高考篇幅更贴近，可在故事中补充一处环境或人物细节，并把示例压缩到 150 词左右（非必须，不阻塞本次通过）。
- **选项长度（非阻塞）**：见上，01/02/05 正确项略长，但均为完整表达情节或衔接所需，干扰项错误明确，不构成答案线索。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、条件不足、与两段开头冲突、超纲、解析不一致或评分不可操作。03 的示例与评分整体一致，桥的创意归属属可解释的分享功劳/轻微字面张力，故事篇幅与示例词数属“约”的容差；以上非阻塞性备注不构成修改要求，不影响本次通过结论。不确定项：原创性未做全网逐字查重，依据公开网页抽查、内部 n-gram 比对与题面证据判断；英语类 `recommended=true` 占比 100% 为类别级观察，交负责人统筹。
