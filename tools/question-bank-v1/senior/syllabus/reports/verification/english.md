# 验证记录 · 英语知识库（gks-english）

- 验证者：gks-v-english
- 日期：2027-01-01
- 复核日期：2027-01-01（task-110 修订后复核）
- 结论：通过
- 验证对象：`gks-english`（英语）8 个模块、46 个知识点；`plan.json` 目标 `targetPoints=40`、每模块 `minPointsPerModule=4`
- 结构校验：`node syllabus/tools/validate-syllabus.mjs --subject=english` → PASS（0 error / 0 warning）；46/40 点，8/8 模块，42/46 点有至少 1 个关联题组，涉及 16 个 gext 英语题组
- 写入声明：本次仅写入本报告；未修改 `syllabus/data/english/`、`plan.json`、`sources/`、`tools/`、`extension/`、其他学科数据或其他报告；未运行 `build-syllabus`

## 覆盖核对

### 一、模块、点数与逐模块结论

| 模块标题 | moduleId | 点数 | 覆盖核对 | 结论 |
|---|---|---:|---|---|
| 听力理解（文字化训练） | `english-listening` | 4 | 场景/身份/关系、事实与数字、意图/态度、信息记录与转述；覆盖课标理解性技能中的听取主要信息、观点、态度和记录信息要求；文字化边界明确 | 通过（仅非阻塞建议） |
| 词汇与构词 | `english-vocabulary` | 5 | 课标词汇分级与话题词块、派生法、合成/转化/缩略法、一词多义与近义辨析、语境猜词与词典运用；覆盖词汇知识表5与构词法 | 通过（仅非阻塞建议） |
| 语法 | `english-grammar` | 13 | 名词/冠词/数词、代词、形副与比较、动词分类与基本句型/主谓一致、一般时态与进行时、完成时/完成进行/将来进行、被动、情态与虚拟、非谓语、定语从句、名词性从句、状语从句、并列/省略/倒装/强调；覆盖表6与附录3主要项目，选修提高类项目已逐点标注 | 通过（B1、B2 已关闭；仅非阻塞建议） |
| 阅读理解与七选五 | `english-reading` | 5 | 细节定位、主旨标题、推理判断、词义猜测与指代、七选五句子还原；覆盖理解性技能与阅读考试形式（句子还原题，PDF 第113页） | 通过（仅非阻塞建议） |
| 完形填空 | `english-cloze` | 4 | 语境与逻辑、词汇复现与近义辨析、人物情感与情节、语法搭配与词性；覆盖语境理解、语篇逻辑与词汇运用 | 通过（仅非阻塞建议） |
| 语法填空 | `english-grammar-fill` | 4 | 谓语时态语态、非谓语、词性转换/复数/比较级、无提示词功能词；覆盖语法知识在语篇中的运用与常见高考题型；选修项目已标“了解/不展开” | 通过（B2 已关闭；仅非阻塞建议） |
| 写作 | `english-writing` | 5 | 应用文审题/格式、应用文语言得体、读后续写情节/人物、读后续写细节/衔接、写作规范/修改/卷面；覆盖表达性技能与读后续写、应用文任务；选修句式已标可选拓展 | 通过（B2 已关闭；仅非阻塞建议） |
| 文化知识与学习策略 | `english-culture-strategy` | 6 | 中外文化知识、跨文化交际与语用、语篇知识与衔接、学习策略与备考；新增 `gks-english-culture-geo-media`（英美地理/媒体/政治经济）与 `gks-english-culture-idioms-poetry`（成语/典故/诗歌韵律/文学欣赏），补足表9必修6/7与选择性必修1/2/3/5/8 | 通过（B2、B3 已关闭；仅非阻塞建议） |

**总体**：8/8 模块齐全，46/40 点达标且未超过建议上限（40+8=48）；各模块点数为 4、5、13、5、4、4、5、6，均不低于 4。分布不均衡但可解释：语法单列 13 点承接表6大量条目，语法填空 4 点承接“语法在语篇中的运用”，词汇与语法填空词形、语法与非谓语存在有意分层；文化模块由 4 点增至 6 点，专门补足文化知识缺口。未发现凑数空泛点；模块标题与 `plan.json`、文件 `moduleTitle` 一致；ID 全局唯一，无额外模块文件或临时文件。

**新增 2 点**（均位于 `english-culture-strategy` 模块）：
- `gks-english-culture-geo-media`（英美地理、媒体与政治经济常识）：5 个知识块、23 条要点、4 条 `contentRequirements`、4 条 `methods`、3 条 `commonMistakes`，约 3399 字符；`relatedGext: []`；`curriculumRef` 为表9 选择性必修第1、2、7、8条＋表2，PDF 第22–23、40–42页。
- `gks-english-culture-idioms-poetry`（英语成语、典故与语言美欣赏）：5 个知识块、23 条要点、4 条 `contentRequirements`、4 条 `methods`、3 条 `commonMistakes`，约 4816 字符；`relatedGext: []`；`curriculumRef` 为表9 必修第6、7条、选择性必修第3、4、5、6、7条＋表4 诗歌韵律，PDF 第28–29、40–41页。

**六要素覆盖**

| 课标要素 | 主要落点 | 覆盖判断 |
|---|---|---|
| 主题语境 | 听力四个点、`gks-english-vocab-core`、`gks-english-culture-knowledge`、`gks-english-culture-geo-media`、`gks-english-culture-cross`，以及阅读/写作的语篇任务 | 人与自我、人与社会、人与自然均有落点；涵盖健康、学习、职业、文化、科技、环保、灾害、地理旅游、媒体等主要话题。仍为代表性覆盖、未逐条枚举表2全部32个子主题（R3） |
| 语篇类型 | `gks-english-culture-discourse`、`gks-english-reading-*`、`gks-english-writing-*`、听力材料类型 | 记叙文、说明文、议论文、应用文、新闻报道、新媒体/多模态等主要类型均有落点；`culture-discourse` 已明确“代表性覆盖、不逐条复现全部子类”；表3部分细类未逐一点名（R3） |
| 语言知识 | 语音：`gks-english-listening-attitude`、`gks-english-vocab-context`、`gks-english-culture-idioms-poetry`（诗歌韵律）；词汇：词汇模块 5 点＋`gks-english-grammar-fill-wordform`；语法：语法 13 点＋语法填空；语篇：`gks-english-culture-discourse` 等；语用：`gks-english-culture-cross`、`gks-english-writing-app-language` | 词汇、语法、语篇、语用覆盖充分；语音新增诗歌韵律与语言美欣赏，选择性必修语音要求已有落点；口语输出仍受 `plan.json` scopeNote 限制（R3）；语法选修提高类标注已补齐（B2 已关闭） |
| 文化知识 | `gks-english-culture-knowledge`、`gks-english-culture-geo-media`、`gks-english-culture-idioms-poetry`、`gks-english-culture-cross` | 表9 必修1–9与选择性必修1–10均有落点：原有节日、习俗、体育、文学艺术、科学人物、中华文化、跨文化比较，新增英美地理/旅游、媒体与价值取向、政治经济常识、英语成语俗语、典故传说、诗歌韵律与语言美、文学作品欣赏及文化价值判断（B3 已关闭） |
| 语言技能 | 听：听力 4 点；读：阅读 5 点；写：写作 5 点；说/看：`gks-english-culture-cross`、`gks-english-culture-strategy-learning`、`gks-english-culture-discourse`、`gks-english-culture-idioms-poetry` 部分涉及 | 听、读、写三大高考板块充分；新增诗歌朗读/韵律欣赏，说和看仍仅部分覆盖（“看”主要在多模态语篇说明中体现）；口语/语音受计划 scopeNote 限制（R3） |
| 学习策略 | `gks-english-culture-strategy-learning` 及词汇/阅读/写作/听力点中的方法 | 元认知、认知、交际、情感策略齐全，备考方法具体可操作；定位为间接考查而非独立题型，合理 |

**高考主要板块**：听力（文字化）、词汇与构词、语法、阅读与七选五、完形、语法填空、应用文、读后续写、文化知识与学习策略均有独立模块或明确落点，未发现整块缺失。课标写作考试形式另列“看图写报告、命题作文、概要写作”（PDF 第115–116页）；`gks-english-writing-coherence-revision` 的 `boundary` 已明确本库聚焦应用文与读后续写、其他形式不在重点范围（原 N4 已落实）。

**46 点“可学”程度**：46/46 点均有 3–4 条 `contentRequirements`、3–5 个 `knowledge` 块、12 条以上要点、3–4 条 `methods`、3 条 `commonMistakes` 和 `boundary`；`knowledge` 正文 819–4838 字符（平均 2616），`examFocus` 77–220 字。各点均给出条件、例证、方法、易错点和考查角度，达到“可学”标准；较长语法点使用 5 个知识块和分条编号，结构清楚。新增文化两点信息量大、专名与作品较多，但均以“识别/理解/了解”为主并在 `boundary` 排除生僻典故、专业格律、系统文学史与数据背诵，仍属可学；部分长点建议增加速览/自查（R4）。未发现空泛占位、整段空洞或超出高中范围的必修内容；混成法已标“拓展”，独立主格明确排除；选修提高类项目均已有明确标注（B2 已关闭）。

**重复**：语法与语法填空、词汇构词与语法填空词形、应用文格式与语言、读后续写情节与细节之间属于有意分层，`boundary` 多有说明，不构成整段重复。原 `gks-english-grammar-adverbial` 与 `gks-english-grammar-coordinate-special` 的倒装重复已处理：前者 K2/K5 改为“仅作识别/不展开，详见特殊句式点”，具体倒装例句保留在后者。新增文化两点与既有 `culture-knowledge` 在文学作品名单上有少量交叉，但前者聚焦成语/典故/诗歌韵律/鉴赏方法，后者聚焦文化主题清单，属互补而非重复。

## 独立核验摘要

### 1. 核验方法与范围

- 首轮验证阅读了 `AUTHORING-GUIDE.md` 第 1–5 节、`plan.json` 的 english 条目、`sources/README.md`、`sources/extracted/english.txt` 的课程内容（PDF 第20–59页）、考试形式（第108–116页）、词汇表（第129–186页）、语法项目一览（第187–191页）及目录/相关实施建议段落，并通读全部 8 模块 44 点。本轮针对 task-110 修订逐项复核：重读变更点与新增两点，重新运行只读校验，重查全部 46 点的选修项目标注、考试频率表述、引用页码、关联题组及合规性；同时复核新增两点的内容准确性、覆盖与范围。
- **课标定位全量核对**：46/46 点的 `section`、`pages` 逐条对照抽取文本的 `=== PAGE N ===` 物理页标记（100%，高于“每模块至少 2 点、合计 ≥30%”的最低要求）；本轮重点复核所有变更与新增的 ref（含新增两点）。全部页码均为 PDF 物理页，未发现把印刷页码当物理页；例如附录3 位于物理页 187–191（印刷页 179–183），数据引用正确。
- **准确性核对**：逐点检查语法规则、时态/语态/非谓语/从句/虚拟/特殊句式的形式、条件、例句与常见错误；核对词汇构词、拼写表、近义词辨析；核对听力数字/时间/折扣与同义转述；核对阅读、七选五、完形、语法填空的解题方法与考试形式表述；核对写作格式、常用句式、续写例句与修改建议；核对文化节日、日期、赛事、文学作品、科学家、文化遗产、地理、媒体、政治经济、成语典故、诗歌引文与翻译等事实；核对语用功能表达。高风险/不确定处均回到课标页或按英语语法通行规则独立判断。
- **关联核对**：全部 42 个有关联点的 `relatedGext` 逐项核对是否为真实 `gext-english` 点、是否与点主题相关、是否超过 2 个；核对 `extension/taxonomy-plan.json` 中 16 个 gext-english 点及 `extension/bank/points/gext-english-*.json`（16 组、每组 5 题，共 80 题）的存在性、主题与题干；未逐题重解 80 题答案。新增两点均为 `[]`，核对是否确无对应题组。
- **格式/合规**：运行只读 `validate-syllabus --subject=english`；检查字段、条数、字数、ID/标题唯一、页码格式、`relatedGext` 合法性、外链/图片/占位/题答模式；用后缀自动机计算与课标抽取文本的最长公共子串；未运行构建、未改数据。

### 2. 逐模块核验结论

- **听力理解（文字化训练）（`english-listening`，4 点，通过，仅非阻塞建议）**：场景、事实与数字、意图/态度、信息记录与转述均核对，未发现事实性错误；`listening-facts` 的 `half past three`、`a quarter to four`、`20% off` 等换算正确；`listening-attitude` 的语调/重音/委婉表达判断合理；`listening-notes` 的文字化训练、正误判断、信息匹配与转述边界清楚。引用已按 N5 补至 PDF 第108–113页（含口语考试形式与口头复述，第112–113页），准确。
- **词汇与构词（`english-vocabulary`，5 点，通过，仅非阻塞建议）**：`vocab-core` 的词汇分级、话题词块与正式/非正式表达符合表5和附录2；`vocab-derivation` 的前缀、后缀、词性转换、拼写变化与例词逐项核对，未见错误拼写或不存在的派生形式；`vocab-compounding` 的合成、转化、截短、首字母缩略及混成法（已标拓展）正确；`vocab-polysemy` 的近义辨析、熟词生义与搭配准确，原 N3 的 contentRequirement 已改写为自拟表述；`vocab-context` 的上下文线索、指代与词典使用可操作，引用已补 PDF 第28页（表4 音标）。未发现新问题。
- **语法（`english-grammar`，13 点，通过：B1、B2 已关闭，仅非阻塞建议）**：13 点覆盖词法、时态语态、非谓语、三大从句、特殊句式，广度与深度充足。逐项核对一般时态/进行时、完成时/完成进行时、将来进行时、被动语态各形式与不及物动词限制、情态动词推测与虚拟、非谓语逻辑主语与形式、定语从句关系词、名词性从句引导词与语序、状语从句连接词、并列/省略/倒装/强调，未发现错误规则或病句。**B1 已修复**：`gks-english-grammar-attributive` 第4块已改为“只用 that 的情形与 which/whom 的使用条件”，非限制性定语从句单列“不用 that；指人用 who/whom/whose，指物用 which/whose，关系副词用 when/where”，并把“My mother, who is a nurse...”移入非限制性例句；规则与例句一致。**B2 已修复**：虚拟/倒装/强调/同位语及零散 `(should) do` 等均有选修提高类/拓展标注；原“语法填空常考倒装/强调/虚拟”已改写为“可能涉及/部分省份/以当地试卷为准”；adverbial 与 coordinate-special 的倒装重复已处理。`this/these` 指代（N1）、`whose` 归类（N2）、`be used to` 知识说明（N4）已修正；仅 `grammar-coordinate-special` 的 `contentRequirements` 与 `boundary` 措辞略有张力（R2，非阻塞）。
- **阅读理解与七选五（`english-reading`，5 点，通过，仅非阻塞建议）**：细节定位、同义转述、干扰项类型、主旨与标题、态度与推理、词义猜测、七选五位置功能与衔接手段均核对；七选五“五个空白、七个选项、两项多余”与课标 PDF 第113页“句子还原题”完全对应，引用已收窄为第113页（N5）。`reading-wordmeaning` 的 `this/these` 指代表述已按 N1 改为“this/that 均可回指前文，this/these 也可下指后文；that/those 常替代上文名词”，与本点例句及词汇点一致。`reading-detail` 的“未提及”已补引 PDF 第110页并注明出自听力正误判断（N5）。未发现错误方法或虚构题型。
- **完形填空（`english-cloze`，4 点，通过，仅非阻塞建议）**：语境与逻辑标志、词汇复现、人物情感线、语法搭配与词性判断均准确；三遍法、先易后难、干扰项类型等方法可操作；题量“15–20 空、首句通常不设空”等表述有“通常/以当地为准”限定。`cloze-grammar` 的 knowledge 已补充“be used to do 表示‘被用来做’时正确”，N4 基本落实；但同点 `commonMistakes` 仍保留“写出 *look forward to do、*be used to do”，与 knowledge 的澄清不完全同步（R1，非阻塞）。四个完形点共用唯一 `gext-english-cloze` 组，属可用基准但练习面较窄（R5）。
- **语法填空（`english-grammar-fill`，4 点，通过：B2 已关闭，仅非阻塞建议）**：约200词、10空、有提示词/无提示词等题型描述与通行新高考一致，并以“以当地试卷为准”限定；谓语时态语态、非谓语、词性转换/复数/比较级、无提示词功能词四大类覆盖完整；不规则动词、拼写、改错例逐项核对正确。`grammar-fill-function` 已移除“that 引导同位语从句不可省/There is no doubt that...”例句，改为“that 引导主语从句、表语从句时不可省”，并在 ref/examFocus/boundary 标明同位语从句等属选修提高类、本点不展开；`grammar-fill-verbs` 的 Hardly/No sooner 已标选修拓展；原 N2 的 `whose` 归类已改正，N4 的 `be used to` 知识说明已补。未发现新问题。
- **写作（`english-writing`，5 点，通过：B2 已关闭，仅非阻塞建议）**：应用文审题、格式、要点、常用句式、语用得体、读后续写两段首句/情节/人物/细节/结尾、修改与卷面均有具体可操作建议；范例句自然、准确，未发现英语病句；“字数、分值与题型以当地考试说明为准”“不押题、不承诺分数”等边界合规。`writing-app-format` 已将“建议常用……虚拟语气”改为“建议常用情态动词或较委婉的句式”，并注明虚拟语气仅作了解；`writing-app-language`、`writing-continuation-detail` 的倒装/强调/虚拟已标选修拓展、仅作可选；`writing-coherence-revision` 的“Seen from the hill...（正确）”已删去错误星号（N2），`boundary` 已补写作范围说明（N4）。`writing-continuation-detail` 的“小人物相视而笑”已改为“相视而笑”（N2）。未发现新问题。
- **文化知识与学习策略（`english-culture-strategy`，6 点，通过：B2、B3 已关闭，仅非阻塞建议）**：原有 `culture-knowledge`、`culture-cross`、`culture-discourse`、`culture-strategy-learning` 事实与策略内容复核无新问题；`culture-cross` 的“Would you mind ...?”回应已明确“Of course not./Not at all.”接受、“I'm afraid I do./Sorry, I'd rather not.”拒绝，并提示不要用 Of course. 泛答（N2）；`culture-discourse` 的“报道”已移出应用文主列（N2），倒装/强调已标选修拓展；`culture-strategy-learning` 的“写作写作与修改结合”已改正（N2）。新增 `culture-geo-media`、`culture-idioms-poetry` 的内容核查见下；两点 `relatedGext: []` 合理（无文化/地理/媒体/文学专门题组），未强行挂靠。B3 已关闭。

### 3. 高风险内容核对记录

- **语法规则/例句**：除首轮已核对的时态、语态、非谓语、从句、虚拟、特殊句式外，本轮重点复核修订后的 `grammar-attributive` 第4块、`grammar-adverbial` 倒装交叉引用、`grammar-fill-function` 连接词规则、`grammar-fill-verbs` 固定句型、`grammar-coordinate-special` 标注与 `grammar-pronouns`/`tenses-perfect` 零散强调/倒装。B1 已修复；B2 标注已补齐；未发现其他错误规则、病句、错误改错例或不存在的派生形式。不规则动词表、拼写表、固定搭配表复核仍正确。部分表述采用中国高中英语通行考试口径（如 that 在表语从句中不省略、只用 that 的若干情形、强调句判断）；除已修复的 B1 外，本报告不按大学语法严格性逐一否定。
- **写作建议与例句**：核对应用文格式（书信/邮件/通知/演讲稿/倡议书/报道）、开头结尾、功能句、时态人称、衔接词、续写动作链/心理/对话/神态/环境/结尾与修改清单；例句自然、无拼写或语法错误；“Seen from the hill...”体例已修正；“小人物相视而笑”已修正；`app-format` 不再把虚拟语气列为建议常用；写作模块边界已说明概要写作等其他考试形式不在重点范围。评分表述与通行要求一致，未作分数保证。
- **文化事实（原有）**：核对了圣诞节、感恩节（美11月第四个星期四、加10月第二个星期一）、万圣节、复活节；春节、元宵、清明、端午、中秋、重阳；2008/2022北京奥运与“首个双奥城市”；莎士比亚、狄更斯、奥斯汀、奥威尔、马克·吐温、海明威、菲茨杰拉德、哈珀·李及中英文学作品；达·芬奇、梵高、毕加索、莫奈、贝多芬、莫扎特、巴赫；牛顿、爱因斯坦、居里夫人、达尔文、爱迪生、弗莱明、霍金；屠呦呦、袁隆平、钱学森、蔡伦、毕昇、张衡、祖冲之；四大发明、神舟、嫦娥、天宫、FAST、北斗；京剧、书法、剪纸、二十四节气等非遗与长城、故宫、兵马俑、大运河、苏州园林等遗产；均未发现事实错误。
- **文化事实（新增两点）**：
  - `culture-geo-media`：英国四部分与首都、英吉利海峡、Thames/Severn、温带海洋性气候与农牧业；美国50州（48本土＋Alaska/Hawaii）、Yellowstone 1872年与 Old Faithful、Grand Canyon 与 Colorado River、Niagara Falls、主要城市与地标、世界遗产与代表性动植物（bald eagle、2016年 bison、rose）；BBC 执照费与英国主要报刊、美国主要报纸/通讯社/电视广播/新闻杂志、新闻选择五要素与媒体素养；英国君主立宪制、美国联邦总统共和制、主要政党、中国基本政治制度与比较视角；英美经济概况、相互依存与共同发展理念。逐项核对未发现事实错误；政治经济内容采用教材/通行基本事实与我国官方表述，`boundary` 明确不考系统政治学/经济学理论、不涉及党派竞争、敏感时政或争议性评价、不要求精确人口/面积/GDP 等数据。
  - `culture-idioms-poetry`：英语成语/谚语/文化联想（break the ice、white elephant、red tape、green with envy 等）；希腊罗马神话、圣经文化典故、历史与文学典故（Achilles' heel、Pandora's box、Good Samaritan、meet one's Waterloo、Catch-22、Scrooge、Frankenstein、Jekyll and Hyde 等）；英汉成语/典故比较与翻译方法（spring up like mushrooms、as strong as a horse、Love me, love my dog 等）；诗歌声音手段（rhyme/rhythm/alliteration/assonance/consonance/onomatopoeia）与 Frost、Blake、Wordsworth、Shakespeare Sonnet 18、Dickinson 等引文；文学作品欣赏（Dickens、Austen、Hemingway、Harper Lee；The Analects、Journey to the West、A Dream of Red Mansions）与价值判断方法。逐项核对未发现事实或引文错误；圣经/神话典故明确“只作文化来源、不作宗教教义学习”，诗歌赏析不要求专业格律分析或创作，翻译不要求唯一标准答案；`boundary` 明确不考宗教教义、系统神话学/文学史、生僻典故与专业格律分析，不涉及敏感宗教、民族或政治争议。
- **听力/阅读/完形/语法填空的方法与主张**：核对数字/时间/折扣、同义转述、正误判断“未提及”、七选五位置功能、阅读干扰项、完形情感线与逻辑、语法填空谓语/非谓语/词形/功能词判断；未发现错误规则。原“语法填空常考倒装/强调/虚拟”等无出处断言已全部改写或降级为“可能涉及/部分省份/以当地说明为准”，本轮检查未再发现此类断言。

### 4. 课标定位与关联题组

- **页码/章节**：46/46 点全量核对，未发现模块、主题、表号或条目张冠李戴，未发现页码/章节错误。所有引用页码均在 PDF 物理页 1–220 范围内，且以 `=== PAGE N ===` 为准。首轮 N5 的引用精度问题均已落实：`vocab-context` 补第28页/表4（词典音标）；`listening-notes` 补第108–113页（听力与口语考试形式、口头复述）；`reading-detail` 补第110页并注明“未提及”出自听力正误判断；`reading-seven-five` 收窄为第113页；`writing-continuation-plot` 补第115页“故事续写”。新增两点：`geo-media` 第22–23、40–42页（表2、表9及文化知识教学提示）；`idioms-poetry` 第28–29、40–41页（表4 语音、表9）均能定位对应内容。`geo-media` 页码含第42页教学提示、表9主体在40–41页，属范围略宽而非错误。
- **关联基准题**：42/46 点有关联（91.3%，≥80%），全部 `relatedGext` 均为真实 `gext-english` 点，无跨学科、无效 ID、重复或超过 2 个/点。16 个 gext-english 点全部被使用（80 题）。四个空关联：`gks-english-culture-knowledge`、`gks-english-culture-geo-media`、`gks-english-culture-idioms-poetry`、`gks-english-culture-strategy-learning` 均合理：现有 gext 无文化知识、地理/媒体、成语/文学、学习策略专门题组，未强行挂靠（R5）。
- 关联相关度总体成立：听力四点→`gext-english-listening`；词汇构词三点→`gext-english-word-formation`；词汇核心/多义/语境→`gext-english-cloze`、`gext-english-reading-detail`；语法各点一一对应；阅读→细节/主旨组；七选五→七选五与语法填空组；完形四点→完形组；写作应用文/续写→应用文/续写组；语篇知识→主旨+七选五组；跨文化交际→听力+应用文组。宽口径关联（`clause-elements`→`adverbial-special`＋`nouns-pronouns`、`grammar-fill-function`→`attributive`＋`seven-five-grammar`、四个完形点共用一组 5 题）仍属可接受的基准复用，不构成乱关联（R5）。

### 5. 格式与合规

- 只读校验：`node syllabus/tools/validate-syllabus.mjs --subject=english` → **PASS，0 error / 0 warning**；46/40 点，8/8 模块，42/46 关联，16 个 gext 题组。校验器覆盖字段、条数、字数下限、ID/标题唯一、页码合法性、`relatedGext` 真实性与学科归属、外链/图片/占位等模式。
- 逐点字段：46 点均含 `id`、`title`、`curriculumRef`、`contentRequirements`（3–4 条）、`knowledge`（3–5 块、12 条以上要点）、`formulas`（非空）、`methods`（3–4 条）、`commonMistakes`（3 条）、`examFocus`（77–220 字）、`relatedGext`、`boundary`；无空字段或占位。新增两点均为 4 条 `contentRequirements`、5 个知识块、23 条要点、4 条 `methods`、3 条 `commonMistakes`、非空 `formulas` 与 `boundary`。
- 合规：未发现外链、图片/图表链接、TODO/待补充/PLACEHOLDER、营销或分数保证；未发现新编题目、选项、答案或题目 ID（“答案”仅为 `listening-facts` 中“最终答案”这一方法用语）；未把“常考”写成“必考”；原无依据频率断言已改写。未发现整段照抄课标：最长公共子串最大 44 字，为附录3 语法术语/例句（如“关系代词 that、which、who、whom、whose 和关系副词 when、where、why 引导…”，“Most students have found her helpful.”等），属术语/例句合理使用；新增两点最长公共子串分别约 23 字、14 字，未发现整段重合；`vocab-polysemy` 的 contentRequirement 已按 N3 改写，不再与学业质量 2-11 高度重合。
- 新增两点无外链/图片/新题/占位；`relatedGext` 均为 `[]`；页码、模块归属、schema 均正确；总点数 46≤48。未运行 `build-syllabus`；未修改任何数据、计划、来源、工具、题库或其他报告。

### 6. 方法局限与不确定项

- 本次以 `sources/extracted/english.txt` 的 `PAGE` 标记为页码依据，未逐页目视核对原 PDF 渲染；抽取文本的表格/公式字体可能存在顺序噪声，但英语课程内容、语法项目表、词汇表、文化知识表与考试形式文字清晰，46 点页码/章节核对不受影响。
- 课标是课程内容与学业质量依据，不是年度考试说明；本报告不针对任何省份押题，不把“覆盖知识点”表述为“保证得分”。具体题型、题量、分值、选考规则以考生所在省份当年考试说明和官方样卷为准。
- 修订后对选修提高类项目的“常考”断言已全部改写；对主流语法项目（时态、语态、词形、冠词、介词、代词、关系词等）仍保留“语法填空常考”等一般经验表述，未逐省统计历年真题，具体频率以当地试卷为准；未发现其与选修定位冲突。
- 关联题组的相关性判断主要依据点标题、题组主题、题干与标签，未逐题重解 80 题；按“基准题复用、不要求精确对应”的口径接受宽口径关联；四个空关联已核对：其中两点为原有文化知识/学习策略，另两点为新增文化点，确无对应题组。
- 新增文化两点的史实、日期、作品、人物、诗歌引文、政治经济常识依据课标、通行教材与一般文化常识核对，并参考我国官方表述；未另行查阅专业政治学/经济学/文学研究资料或逐版校勘诗歌原文。个别名称存在变体或时效（如 Snowdonia 的威尔士语名 Eryri、The Independent 现以线上为主），数据采用教材/通行称谓，不构成事实错误；`boundary` 已排除生僻典故、专业格律、系统文学史与精确数据背诵。
- 语法部分采用中国高中英语通行考试口径；对“表语从句中 that 不可省”“只用 that 的若干情形”等简化规则未按大学语法严格性逐一否定；R2 的 `contentRequirements` 措辞张力属于表述统一问题，不影响 B2 关闭。
- 未检查英语以外的其他学科；未把课标选修提高类内容当作必修共同必考（B2 已补齐标注）；R1–R5 为复核后仍存的非阻塞建议，不影响“通过”结论。

## 问题清单

### 阻塞性问题

**无阻塞性问题（B1–B3 已关闭）。**

- B1 `gks-english-grammar-attributive` 的“只用 which/whom”错误规则已修正为“非限制性定语从句不用 that”，并单列 who/whom/whose/which/where 的用法与例句；规则与例句一致。
- B2 选修提高类标注/考试断言：全部 46 点经正则与人工复查，虚拟/倒装/强调/同位语及 `Hardly/No sooner/If I were/should do` 等出现点均有选修提高类/拓展/不作必修共同必考的明确标注；“语法填空常考倒装/强调/虚拟”等无依据表述已改写；adverbial 与 coordinate-special 的倒装重复已通过交叉引用处理。
- B3 文化知识：新增 `gks-english-culture-geo-media`、`gks-english-culture-idioms-poetry`，覆盖表9必修6/7与选择性必修1/2/3/5/8（并兼顾4/6/7等），内容核查无事实、争议或超纲阻塞问题；模块增至 6 点、全科 46 点，仍≤48。

### 非阻塞建议（复核后仍存，不影响“通过”）

1. **R1（原 N4 残留）— `gks-english-cloze-grammar` 的 `commonMistakes` 仍将 `*be used to do` 作为泛化错误**：该点 `knowledge` 已正确写明“表示‘习惯于’时用 be used to doing；表示‘被用来做’时用 be used to do”，但 `commonMistakes` 仍写“写出 *look forward to do、*be used to do”。建议改为“表示‘习惯于’时 *be used to do → be used to doing”，与 `knowledge` 完全一致；因知识正文已澄清，不影响整体判断。
2. **R2（表述统一）— `gks-english-grammar-coordinate-special` 的 `contentRequirements` 与选修定位略有张力**：第2/3条仍写“能识别并运用常见结构”“写作中恰当使用倒装、强调”，而同点 `examFocus`/`boundary` 明确“写作中不要求使用”“不作必修共同必考”。该点在 ref/examFocus/boundary 已明确标注选修提高类，B2 已关闭；建议将 `contentRequirements` 同步写成“了解/识别……选修拓展”，进一步消除表述张力。
3. **R3（原 N4 范围说明）— 语音/口语/看仍为部分覆盖**：新增 `culture-idioms-poetry` 补足了诗歌韵律、语言美与朗读欣赏（表4 选择性必修要求），但系统性口语输出任务仍受 `plan.json` scopeNote 限制；“看”主要由 `culture-discourse` 的多模态/图表说明体现。建议在模块或计划说明中明确口语只作基本要求、不替代真实听说训练，或后续补简短“语音与口语基础”点；表3/表2 的细类/子主题仍为代表性覆盖，已在 `culture-discourse` boundary 说明。
4. **R4（原 N6）— 长点信息密度**：46 点 `knowledge` 正文 819–4838 字符、平均 2616；语法 13 点平均约 3800 字符，新增两点为 3399/4816 字符，均高于写作契约“建议 350–600 字”。各点均有 3–5 个标题块与分条要点，结构清楚、仍属可学；建议对最长的 `grammar-modal-subjunctive`、`grammar-nonfinite`、`grammar-adverbial`、`grammar-coordinate-special`、`grammar-fill-wordform`、`grammar-fill-nonfinite`、`culture-idioms-poetry` 等增加“速览/自查”或后续拆分，降低查阅负担。
5. **R5（原 N7）— 关联题组口径**：42/46（91.3%）有关联、16/16 gext 点全覆盖；四个空关联（culture-knowledge、culture-geo-media、culture-idioms-poetry、culture-strategy-learning）因无专门文化/学习策略题组而合理；`clause-elements`、`grammar-fill-function` 属宽口径对应，四个完形点共用同一组 5 题。后续补题时可优先补这些缺口；现有不构成乱关联。

## 修复与复核

- **复核结论：通过。** B1–B3 全部关闭；原 N1–N5 已落实（N4 的 R1 `commonMistakes` 措辞残留与 R3 范围说明为非阻塞）；原 N6/N7 仍为非阻塞建议（R4/R5）。本次仅改写本报告，未改动其他文件。
- **B1 复核**：`gks-english-grammar-attributive` 第4块现为“只用 that 的情形与 which/whom 的使用条件”：
  - 第1条保留“通常只用 that”的各类情形；
  - 第2条改为“通常只用 which（指物）或 whom（指人）：介词后（in which、to whom、with which）；先行词为整个主句时用 which（或 as）”，例句 `in which`、`to whom`、`which made...`、`As is known...` 均正确；
  - 第3条单列“非限制性定语从句不用 that；指人用 who/whom/whose，指物用 which/whose，关系副词用 when/where”，并把“My mother, who is a nurse...”移入该条；
  - 第4条 `whose` 转换保留；未发现旧“只用 which/whom”表述残留。B1 关闭。
- **B2 复核**：对 46 点做全量关键词扫描（虚拟/倒装/强调/同位语，Hardly/No sooner/If I were/should do 等）并逐点人工核对：
  - 既有正确标注保留：`grammar-modal-subjunctive`（ref/examFocus/boundary）、`grammar-noun-clauses`（boundary 及新增 ref/examFocus/contentRequirements 说明）、`grammar-coordinate-special`（ref/examFocus/boundary）。
  - 原核心未标点全部补标：`grammar-adverbial`（ref/examFocus/boundary；K2/K5 改为交叉引用、不再展开倒装）；`grammar-fill-function`（ref/examFocus/boundary；K3 删除同位语规则与“There is no doubt that...”例句，改为 that 引导主语/表语从句的规则）；`grammar-fill-verbs`（ref/examFocus/boundary；K2 标 Hardly/No sooner 属选修拓展）。
  - 原同批点全部补标：`grammar-pronouns`（ref/examFocus/boundary/K4/K5）、`grammar-tenses-perfect`（K2/examFocus/boundary）、`writing-app-format`（K1/examFocus/boundary）、`writing-app-language`（K1/K3/ref/examFocus/boundary）、`writing-continuation-detail`（K3/examFocus/boundary）、`culture-discourse`（K3/K4/ref/examFocus/boundary）；零散虚拟/情态句式（`culture-cross`、`writing-app-language`、`grammar-noun-clauses` 的 should/were 例句）已加注或改写；`grammar-nonfinite`/`grammar-fill-nonfinite` 已删除改错答案中的 `suggest that we (should) go`，仅保留 `suggest going`。
  - 考试断言：原 `grammar-adverbial`“语法填空常考……倒装与省略”、`grammar-coordinate-special`“语法填空常考 Not until/Only 倒装、强调句……”、`grammar-modal-subjunctive`“语法填空常考……虚拟语气……”均已改写为“可能考查/可能涉及/部分省份/以当地考试说明和试卷为准”；`grammar-fill-verbs`、`grammar-fill-function` 也改为“部分省份可能涉及/本点不展开”。全量扫描未再发现把倒装/强调/虚拟/同位语称为“语法填空常考”的表述。
  - 重复处理：`grammar-adverbial` 原 K2/K5 的详细倒装例句已移出，改为“属选修提高类拓展、本点不展开、常见形式见特殊句式点”；`grammar-coordinate-special` 保留系统讲解，重复已消除。
  - 复核残余：`grammar-coordinate-special` 的 `contentRequirements` 仍用“能识别并运用/写作中恰当使用”，与 `boundary` 的“不要求使用”有措辞张力（R2，非阻塞；ref/examFocus/boundary 已明确选修定位）。B2 关闭。
- **B3 复核**：新增两点与既有内容共同覆盖表9必修/选择性必修条目，逐项对照如下：

| 课标表9要求（PDF 第40–41页） | 新增/既有落点 |
|---|---|
| 必修6：常用英语成语、俗语的文化内涵及中英对比 | `culture-idioms-poetry` K1（成语/谚语/文化联想）、K3（英汉比较与翻译） |
| 必修7：感知和体验英语语言的美 | `culture-idioms-poetry` K3/K4/K5（语言美、诗歌韵律、文学语言） |
| 选必1：英美地理概况、旅游资源、人与自然 | `culture-geo-media` K1（英国）、K2（美国及代表性动植物/国家公园） |
| 选必2：英美政治经济基本知识、中外比较 | `culture-geo-media` K4（英美政治制度基本常识与中国制度比较）、K5（英美经济概况与共同发展） |
| 选必3：常用英语典故和传说及中英比较 | `culture-idioms-poetry` K2（希腊罗马神话、圣经文化典故、历史文学典故）、K3（比较） |
| 选必4：常用英语词语文化背景 | `culture-idioms-poetry` K1（颜色/动物等文化联想）；`culture-cross` 的 dragon/red/white 等 |
| 选必5：英语语言表达形式（韵律等）的美 | `culture-idioms-poetry` K4（押韵、节奏、头韵等与诗歌示例） |
| 选必6：优秀英语文学作品欣赏 | `culture-idioms-poetry` K4（诗歌）、K5（小说与文学鉴赏方法；戏剧作品见既有 `culture-knowledge` 的莎士比亚作品清单） |
| 选必7：区分鉴别社会文化现象并作价值判断 | `culture-idioms-poetry` K5（事实/观点/价值判断）；`culture-geo-media` K3（媒体素养）、K4（制度比较的尊重与互鉴） |
| 选必8：主要大众传媒及价值取向 | `culture-geo-media` K3（BBC/英美主要媒体、新闻选择、媒体素养） |
| 选必9：中外文化差异与融通；选必10：用英语简述中华文化 | 既有 `culture-cross`、`culture-knowledge` 及新增点的比较/中华文化表达 |
| 必修1–5、8、9（节日、习俗、体育、文学艺术家、文化元素、行为举止异同、介绍中华文化） | 既有 `culture-knowledge`、`culture-cross` 及 `culture-idioms-poetry` 的文学/语言内容 |

  - 内容与范围：已核对英美地理、旅游、世界遗产、代表性动植物、媒体机构与新闻选择、政治制度、经济概况、成语/典故/诗歌/文学事实与引文；未发现事实错误。政治经济内容为教材常见基本事实与官方表述，`boundary` 排除系统理论、党派竞争、敏感时政、争议性评价与精确数据背诵；圣经/神话典故明确只作文化来源、不作宗教教义学习；诗歌/文学以欣赏与文本证据为限，不要求专业格律分析或创作。未发现争议性或超出高中范围的内容。
  - 覆盖与结构：表9 必修6/7与选择性必修1/2/3/5/8 全部落点；4/6/7等亦由新增点与原有 `culture-cross`/`culture-knowledge` 补足；必修1–5/8/9与选必9/10原有覆盖保持。新增两点 schema、页码、字段、`relatedGext: []`、`boundary` 均通过校验；模块点数 4/5/13/5/4/4/5/6，全科 46≤48。B3 关闭。
- **N1–N5 复核**：
  - N1 已关闭：`reading-wordmeaning` 与 `grammar-pronouns` 的 `this/these` 表述均已改为“this/that 均可回指前文，this/these 也可下指后文；that/those 常替代上文名词；不要机械按行文上下判断”，与例句及 `vocab-context` 一致。
  - N2 已关闭（除 R1 残留）：`culture-cross` 已明确 `Would you mind ...?` 的接受/拒绝答语并提示不要用 `Of course.`；`grammar-fill-function` 已改“缺主语/宾语用 who/which/that/whom，缺定语用 whose”；`grammar-nonfinite`/`grammar-fill-nonfinite`/`cloze-grammar` 的知识点已说明 `be used to do`（被用来做）与 `be used to doing`（习惯于）的区别；`writing-coherence-revision` 的 `*Seen...（正确）` 已去掉错误星号；`culture-strategy-learning` 的“写作写作”已改为“写作与修改结合”；`writing-continuation-detail` 的“小人物相视而笑”已改为“相视而笑”；`culture-discourse` 的“报道”已从应用文主列移至“新闻类应用文”说明。
  - N3 已关闭：`vocab-polysemy` 的 `contentRequirements[0]` 已改写为“能在具体语境中判断词语的指称、内涵和感情色彩，体会作者用词的态度与意图”，不再与学业质量 2-11 高度重合。
  - N4 基本关闭：`grammar-clause-elements` 已补“五类短语”（名词/动词/形容词/副词/介词短语）及“英汉语法主要差异”块；`writing-coherence-revision` 的 `boundary` 已补写作范围说明；`culture-discourse` 的 `boundary` 已说明语篇类型“代表性覆盖、不逐条复现全部子类”；语音方面新增诗歌韵律/语言美（表4）。残余为 R1（`cloze-grammar` 的 `commonMistakes` 措辞）与 R3（口语/看仍受范围限制）。
  - N5 已关闭：`vocab-context`（补第28页/表4）、`listening-notes`（第108–113页，含口头复述）、`reading-detail`（补第110页并注明听力正误判断）、`reading-seven-five`（收窄至第113页）、`writing-continuation-plot`（补第115页故事续写）均已在 ref 中落实；核对抽取文本，对应内容页码正确。
- **最终检查**：重跑 `node syllabus/tools/validate-syllabus.mjs --subject=english` → **PASS，0 error / 0 warning**；46/40 点、8/8 模块、42/46 关联、16 个 gext 题组。全量合规扫描无外链/图片/占位/新题/答案（“答案”仅为方法用语）；最长公共子串检查 46 点最大 44 字（附录3 术语/例句），新增两点 23/14 字，无整段照抄；新增两点无题目、无图片、无外链。未运行 `build-syllabus`；仅修改本报告。
- **最终结论：通过。** B1–B3 已关闭，无阻塞性问题；R1–R5 为后续维护建议，不改变“通过”结论。按流程将 `task-95` 标记完成。
