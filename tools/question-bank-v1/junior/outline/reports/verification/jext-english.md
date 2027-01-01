# 独立验证记录：英语（jext-english）

- 分类：英语（`jext-english`）
- 范围：12 个锚点 / 86 个细考点；核对 `outline/parts/jext-english-*.json` 共 12 份
- 验证者：outline-v-english-it（未参与本分类写作）
- 日期：2027-01-01
- 记录状态：已复核通过（E-01～E-04 已关闭；全部细点 verified）

## 1. 分类与范围

本记录覆盖 `jext-english` 全部 12 个锚点、86 个细考点。结构基线：`node outline/tools/validate-outline.mjs --only=jext-english,jext-it` 返回 PASS（0 error / 0 warning）；英语 12/12 锚点、86/86 细点（目标 86，允许 81–88），难度分布 basic 26 / standard 50 / challenge 10。逐锚点数量与难度如下：

| 锚点 | 目标/实际 | basic | standard | challenge |
|---|---:|---:|---:|---:|
| jext-english-phonetics-vocabulary | 8/8 | 3 | 4 | 1 |
| jext-english-nouns-pronouns | 7/7 | 4 | 3 | 0 |
| jext-english-adjectives-adverbs | 7/7 | 2 | 4 | 1 |
| jext-english-verb-tenses | 9/9 | 4 | 4 | 1 |
| jext-english-modal-nonfinite | 6/6 | 1 | 4 | 1 |
| jext-english-sentence-patterns | 6/6 | 3 | 3 | 0 |
| jext-english-complex-sentences | 8/8 | 2 | 5 | 1 |
| jext-english-cloze | 7/7 | 1 | 5 | 1 |
| jext-english-reading | 8/8 | 2 | 5 | 1 |
| jext-english-dialogue | 6/6 | 2 | 3 | 1 |
| jext-english-task-reading | 6/6 | 1 | 4 | 1 |
| jext-english-writing | 8/8 | 1 | 6 | 1 |

领域均在分类允许的 6 个领域内；年级均为七至九年级；三种难度在分类层面齐备，challenge 均为综合/迁移或评价类任务，未发现年级明显错位或难度明显失当。

## 2. 核对方法

1. 通读 `outline/AUTHORING-GUIDE.md`（重点第 4–8 节）、`outline/outline-plan.json` 的 `jext-english`、`extension/taxonomy.json` 中 12 个锚点的 `summary`/`scope`/`keyPoints`/`avoid`，以及 12 份 `outline/parts/jext-english-*.json` 的全部字段；不以标题代替正文。
2. 按“scope 条目 → keyPoints 条目 → 细点”做覆盖矩阵，并逐条核对 `avoid` 排除项是否被误收；核对细点间是否互斥、是否遗漏或跨锚点抢占。
3. 逐点核对：知识准确（时态/语态/从句/非谓语/冠词/代词/介词等形式与用法、例句拼写与语法）、是否超出 2022 版课标与初中主流教材共同范围、是否把高中虚拟语气/独立主格/完成式等作为重点、阅读与写作策略是否可迁移、是否出现题目/选项/答案/外链/占位/图片依赖。
4. 独立评估写手自报的四项边界（见第 4 节）；对存疑例证逐句做语法与语义核对（如 `build` 的词形、`quietly/carefully` 是否近义、`must have done` 的合法性）。
5. 用只读脚本扫描占位词、外链、选项/答案式表述和图片依赖；确认“选项/答案”只出现在解题策略说明中，不是题目本身。
6. 仅写本记录，不改 parts、计划、工具或生成物；未运行 build 或 `--write-report`。

## 3. 逐锚点核对说明

### 3.1 jext-english-phonetics-vocabulary（语音、词汇与拼读，8/8）

- 覆盖：scope 的元音/辅音辨音、字母组合、词尾 -s 读音、基本拼读、构词法、词形变化、语境近义词、上下文推断词义分别由 01–08 承载；keyPoints 1–5 均有落点（1→01–03；2→05–06；3→07；4→08；5→05–07 及 03 的词尾规则）。
- scope/keyPoints/avoid 一致性：例词均属初中常见词（tea/head/food/book/think/this/helps/plays/wanted 等）；语音只用文字描述，无音频、图片依赖；未考生僻音标默写、方言口音或地区变体；构词法使用 un-/im-/in-/dis- 与 -er/-or/-ist/-tion/-ful/-less/-ly 等常规词缀，未见过偏内容。
- MECE：01 元音、02 辅音、03 词尾读音、04 音节与拼读、05 构词、06 屈折词形拼写、07 近义词辨析、08 语境词义推断，边界清楚；03 与 06 分别是“读音”与“拼写”，不重复。
- 年级/领域/难度：01–03 七年级 basic，04–07 主要七、八年级 standard，08 八、九年级 challenge；均属“语音与词汇”，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-phonetics-vocabulary-01 元音字母与元音组合读音 | verified（N-06 已采纳）；开闭音节、ea/oo 及 ow 的 /əʊ/（know）与 /aʊ/（now）例证准确 |
| jfine-english-phonetics-vocabulary-02 辅音组合与易混音辨读 | verified；th /θ/ /ð/、sh /ʃ/、ch /tʃ/、ph /f/、wh /w/ 及清浊音例证正确，“常读”留有余地 |
| jfine-english-phonetics-vocabulary-03 词尾-s与-ed读音规则 | verified；-s /s/ /z/ /ɪz/ 与 -ed /t/ /d/ /ɪd/ 规则、helps/plays/wanted 例证正确 |
| jfine-english-phonetics-vocabulary-04 音节划分与按音拼写 | verified；音节与元音音素关系、teach-er/com-put-er、to-day 等例证可接受 |
| jfine-english-phonetics-vocabulary-05 构词法与派生词拼写 | verified；unhappy/impossible/teacher/invention/careful/carefully/football/blackboard/well-known 均正确 |
| jfine-english-phonetics-vocabulary-06 规则词形变化与拼写 | verified；stop→stopped、run→running、make→making、big→bigger、happy→happier 等正确 |
| jfine-english-phonetics-vocabulary-07 语境中的近义词辨析 | verified；borrow/lend、alone/lonely、advice/suggestion、mistake...for... 等区分正确 |
| jfine-english-phonetics-vocabulary-08 上下文线索推断词义 | verified；同义/反义/举例/因果线索、构词法、green 的语境义与代入检验均可迁移，challenge 合理 |

### 3.2 jext-english-nouns-pronouns（名词、代词与冠词，7/7）

- 覆盖：可数/不可数及量词（01）、复数形式（02）、所有格（03）、冠词（04）、人称代词主格/宾格（05）、形容词性/名词性物主代词（06）、不定代词（07）；keyPoints 1–5 全部覆盖。
- scope/keyPoints/avoid 一致性：advice/news/information/homework 的不可数属性、a/an 按读音、play the piano/play basketball、Tom's 与 his、her bag 与 hers 等均准确；未考学术分类术语、生僻复数、冠词文学特例或英美变体；不定代词限于 some/any、both/all、each/every 与复合不定代词等初中常见用法。
- MECE：01 数与量词、02 复数拼写、03 所有格、04 冠词、05 人称代词、06 物主代词、07 不定代词，互斥清楚；01 与 02 分别承载“可数性/量词”与“复数构成”，不重复。
- 年级/领域/难度：01–06 以七年级为主，07 八年级；语法与句型；4 basic/3 standard。物主代词、所有格标 standard 合理（涉及句法位置辨析），未出现 challenge 与该锚点 basic 定位不冲突。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-nouns-pronouns-01 可数名词与不可数名词 | verified；a piece of/a glass of、much water/many books、谓语与量词一致等正确 |
| jfine-english-nouns-pronouns-02 可数名词复数的构成与拼写 | verified；-s/-es、y→i、f/fe 多变 v、child/foot/mouse/tomato/sheep 等正确；photo→photoes、sheep→sheeps 反例正确 |
| jfine-english-nouns-pronouns-03 名词所有格与所属关系 | verified；Tom's、teachers'、共有/各自所有、of 所有格、Tom's bag 与 his bag 的对应关系可接受 |
| jfine-english-nouns-pronouns-04 冠词a、an与the的选用 | verified；an hour、a useful book、the piano、play basketball、have breakfast 等均正确 |
| jfine-english-nouns-pronouns-05 人称代词主格与宾格 | verified；She helps me、Let me help him、between you and me 正确；并列代词格的使用准确 |
| jfine-english-nouns-pronouns-06 形容词性与名词性物主代词 | verified；her bag/hers、This pen is mine、I like yours、its 与 it's 区分正确 |
| jfine-english-nouns-pronouns-07 常见不定代词的基本用法 | verified；some/any、both/all、each/every、复合不定代词及谓语单数、形容词后置等正确 |

### 3.3 jext-english-adjectives-adverbs（形容词、副词与介词，7/7）

- 覆盖：形容词/副词句法功能与系动词（01）、比较级（02）、最高级（03）、-ed/-ing 形容词（04）、时间与地点介词（05）、方式/原因介词与搭配（06）、语境综合（07）；keyPoints 1–5 全部覆盖。
- scope/keyPoints/avoid 一致性：句法功能、比较等级、much + 比较级、one of the + 最高级、-ed/-ing、系动词后接形容词、on Friday afternoon、between...and...、be famous for、thank...for 等均有落点；未考 the more..., the more...、含蓄比较、冷僻 -ly 副词或生僻介词搭配；所举例词为 friendly/lovely 等常规词，未把母语非正式用法当答案。
- MECE：01 句法功能、02 比较级、03 最高级、04 情感形容词、05 时间/地点介词、06 方式/原因介词、07 综合，边界清楚；05/06 按介词功能划分，不重复。
- 年级/领域/难度：05 七、八年级；01/02/04 八年级；03/06 八、九年级；07 九年级 challenge；领域均为语法与句型，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-adjectives-adverbs-01 形容词与副词的句法功能 | verified；定语/表语/宾补、副词修饰、系动词后接形容词、friendly/lovely 例外均正确 |
| jfine-english-adjectives-adverbs-02 形容词与副词比较级的构成与用法 | verified；规则变化、more + 多音节、good/well→better 等不规则形式、much/even 修饰及双重比较级反例均正确 |
| jfine-english-adjectives-adverbs-03 最高级的构成与常见句型 | verified；-est/most、best/worst、the + 最高级、one of the + 最高级 + 复数名词、in/of 范围均正确 |
| jfine-english-adjectives-adverbs-04 -ed与-ing形容词的辨析 | verified；bored/boring、excited/exciting、interested/interesting、surprised/surprising 及 be interested in/be surprised at/be excited about 准确 |
| jfine-english-adjectives-adverbs-05 常用时间与地点介词 | verified；in/on/at、for/since、between/among、in/on/at 地点用法及 on Friday afternoon 等搭配正确 |
| jfine-english-adjectives-adverbs-06 方式、原因介词与固定搭配 | verified；by bus/with a pen、thank sb for、be famous for、be afraid of、be strict with 等搭配准确 |
| jfine-english-adjectives-adverbs-07 语境中的比较与修饰关系辨析 | verified；比较对象、修饰关系、比较等级、介词搭配的综合策略可迁移，challenge 合理 |

### 3.4 jext-english-verb-tenses（动词时态与语态，9/9）

- 覆盖：一般现在时（01）、一般过去时（02）、一般将来时（03）、现在进行时（04）、过去进行时（05）、现在完成时（06）、一般现在时被动（07）、一般过去时被动（08）、一般将来时被动与语篇综合（09）；keyPoints 1–5 全部覆盖：1→01–06；2→02/05/06/09；3→07–09；4→02 OP4、05、06、09；5→09 及 02–08 的语篇视角。
- scope/keyPoints/avoid 一致性：只收一般现在/过去/将来、现在进行、过去进行、现在完成及三种被动；未收过去完成时、过去将来时、现在完成进行时、现在进行时被动、主动表被动、虚拟语气；`open/sell/write` 等特殊用法未出现。过去进行时虽未在 scope 首句列举，但 keyPoints 第 4 条与指南 6.3 明确要求，收录合理。
- MECE：01–06 为时态，07–09 为被动语态；09 兼作语篇综合迁移，与 07/08 的“形式构成”不同；各时态的典型时间状语与用法分工清楚。
- 年级/领域/难度：01–04 七年级 basic；05 八年级 standard；06–08 八、九年级 standard；09 九年级 challenge；领域均为语法与句型，符合先基础后综合的顺序。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-verb-tenses-01 一般现在时的构成与用法 | verified；三单 -s/-es、do/does 疑问与否定还原、时间状语均正确 |
| jfine-english-verb-tenses-02 一般过去时的构成与用法 | verified；规则/不规则过去式、过去时间状语、叙述时态一致均正确 |
| jfine-english-verb-tenses-03 一般将来时的构成与用法 | verified；will/won't、be going to、There will be/There is going to be、in two days 等正确 |
| jfine-english-verb-tenses-04 现在进行时的构成与用法 | verified（含 N-03 备注）；be + -ing、write/run/lie 变化、Look! 例句均正确 |
| jfine-english-verb-tenses-05 过去进行时的构成与用法 | verified（含 N-03 备注）；was/were + -ing、when/while 长短动作对比、双持续动作例句正确 |
| jfine-english-verb-tenses-06 现在完成时的构成与用法 | verified；have/has + 过去分词、since/for、ever 经历问句、与 yesterday/ago 不连用、have been to/gone to 反例均准确 |
| jfine-english-verb-tenses-07 一般现在时被动语态 | verified（含 N-05 备注）；am/is/are + 过去分词、English is spoken 例句、疑问/否定变化正确 |
| jfine-english-verb-tenses-08 一般过去时被动语态 | verified（E-02 已关闭）：构成、时间状语、write/build/make/take 过去分词均正确；commonMistakes 已改为“把过去分词误写成过去式，如 The bridge was wrote in 2010”，标签与例证一致 |
| jfine-english-verb-tenses-09 一般将来时被动语态与语篇运用 | verified（N-02 已采纳）；will be done、won't be done、时态/语态综合判断及 challenge 定位合理；KP3 已改为“叙述过去发生的具体事件用一般过去时；强调对现在的影响或持续到现在用现在完成时” |

### 3.5 jext-english-modal-nonfinite（情态动词与非谓语动词，6/6）

- 覆盖：can/could/may（01）、must/mustn't/needn't（02）、should/would 与推测（03）、不定式作宾语/宾补（04）、动名词与介词后 -ing（05）、不定式作状语与常见句型（06）；keyPoints 1–5 全部覆盖。
- scope/keyPoints/avoid 一致性：Must I...? 答语、mustn't/needn't、ask/tell/want sb (not) to do、thank...for doing、have fun doing、mind doing、make/let/have sb do、It's + adj + for sb + to do、enough to do 等均有落点；未考情态动词 + have done、完成式/进行式非谓语、独立主格、may/might 推测程度差异；04 的 remember/forget to do vs doing、05 的动名词作主语、06 的 let/have 与 too...to... 属初中常见扩展，未越过 avoid。
- MECE：01–03 情态动词，04–06 非谓语；04 聚焦 to do 作宾语/宾补与否定式，05 聚焦介词后 -ing 与固定结构，06 聚焦状语/句型/使役；04 KP4 虽比较 to do 与 doing，但仅作 remember/forget 的搭配辨析，不侵占 05 的介词/固定结构范围。
- 年级/领域/难度：01 七、八年级 basic；02–05 八年级 standard；06 八、九年级 challenge；语法与句型，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-modal-nonfinite-01 情态动词can、could与may的用法 | verified；can/could 能力与委婉请求、may 许可/推测、Can I...? 答语、情态动词后接原形均正确 |
| jfine-english-modal-nonfinite-02 must、mustn't与needn't的用法 | verified；must 必需、mustn't 禁止、needn't 不必；Must I...? 否定答语 needn't/don't have to 正确 |
| jfine-english-modal-nonfinite-03 should、would与情态动词推测 | verified（E-03 已关闭）：should 建议、would like to do、must/may/can't 推测均正确；KP4 已改为“初中阶段只考查情态动词后接动词原形表推测，不涉及情态动词 + have done 的结构”，与 avoid 一致 |
| jfine-english-modal-nonfinite-04 动词不定式作宾语与宾语补足语 | verified；want/hope/decide/plan/agree + to do、ask/tell/want sb not to do、not to do、remember/forget to do vs doing 均正确 |
| jfine-english-modal-nonfinite-05 动名词与介词后的-ing形式 | verified；thank sb for helping、be good at swimming、enjoy/finish/mind/practice/keep doing、have fun doing、Reading is my hobby 正确 |
| jfine-english-modal-nonfinite-06 不定式作状语与常见句型 | verified；It's important for me to study、old enough to go to school、make/let/have sb do、too...to... 及目的状语例句均正确 |

### 3.6 jext-english-sentence-patterns（句子成分与基本句型，6/6）

- 覆盖：句子成分（01）、S+V/S+V+P（02）、S+V+O/S+V+O+O（03）、S+V+O+C（04）、there be（05）、主谓一致（06）；keyPoints 1–5 全部覆盖。
- scope/keyPoints/avoid 一致性：七种成分、五种基本句型、双宾语与宾补区分、there be 就近原则、一般现在时主谓一致均有落点；未考并列句/复合句从句类型、倒装、强调、独立主格、主语从句或形式主语 it 的扩展用法（非谓语-06 的 It's + adj + to do 属该锚点 scope 明确要求，不属这里的越界）。
- MECE：01 成分识别，02–04 五种句型，05 there be，06 主谓一致；02–04 按句型结构拆分，互不重复；06 与 05 在 there be 一致上轻微呼应，但 06 的主体是主语形式与谓语数，不是重复。
- 年级/领域/难度：01 七、八年级 basic；02 七年级 basic；03 七、八年级 standard；04 八年级 standard；05 七年级 basic；06 八年级 standard；语法与句型，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-sentence-patterns-01 句子成分的识别 | verified；主语/谓语/宾语/表语/定语/状语/宾补及 keep the room clean 的逻辑主谓关系正确 |
| jfine-english-sentence-patterns-02 主谓句式与主系表句式 | verified；The sun rises、She is a teacher、The music sounds nice 及不及物动词用法正确 |
| jfine-english-sentence-patterns-03 主谓宾与双宾语句式 | verified；I like English、give me a book、to/for 的介词选择、give a book for me 反例正确 |
| jfine-english-sentence-patterns-04 宾语补足语句式 | verified；We made him happy、We call him Tom、make/find/keep + adj、ask/tell/want sb to do 正确 |
| jfine-english-sentence-patterns-05 there be句型与就近原则 | verified；There is a book and two pens、否定/疑问、there be 与 have 区分及反例正确 |
| jfine-english-sentence-patterns-06 简单句的主谓一致 | verified；三单/不可数、and 并列、each of/one of/everyone/something、both/all、there be 就近等规则正确 |

### 3.7 jext-english-complex-sentences（并列句与复合句，8/8）

- 覆盖：并列连词与并列句（01）、并列连词主谓一致（02）、时间/条件状语从句（03）、原因/让步/目的/结果状语从句（04）、宾语从句引导词与语序（05）、宾语从句时态（06）、限制性定语从句（07）、综合辨析（08）；keyPoints 1–5 全部覆盖。
- scope/keyPoints/avoid 一致性：and/but/or/so、both...and/neither...nor/either...or/not only...but also、when/while/as soon as/until、if/unless、because/as/since、although/though、so that/so...that、that/whether/if/wh-、who/which/that/whose 均有落点；未考虚拟语气、倒装、强调句、主语/表语/同位语从句、非限制性定语从句；例句无歧义，无图片依赖。
- MECE：01–02 并列句及一致，03–04 状语从句，05–06 宾语从句，07 定语从句，08 综合；03/04 按逻辑关系分工，05/06 按引导词语序与时态分工，清楚。
- 年级/领域/难度：01 七、八年级 basic；02 八、九年级 standard；03 八年级 basic；04–07 八、九年级 standard；08 九年级 challenge；语法与句型，符合先分项后综合。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-complex-sentences-01 并列连词与并列句 | verified；and/but/or/so 语义、or 在否定句中的“也不”、because/so 与 although/but 不连用均正确 |
| jfine-english-complex-sentences-02 并列连词的主谓一致 | verified；Both Tom and Lily are here、neither...nor/either...or/not only...but also 就近原则、Neither he nor I 的 be 形式正确 |
| jfine-english-complex-sentences-03 时间与条件状语从句 | verified；when/while/as soon as/after/before/until、if/unless、主将从现、unless=if...not 及 If it will rain 反例正确 |
| jfine-english-complex-sentences-04 原因、让步、目的与结果状语从句 | verified；because/as/since、although/though、so that 与 so...that... 区分、连词不重复均正确 |
| jfine-english-complex-sentences-05 宾语从句的引导词与语序 | verified；that 省略、whether/if、wh- 词、陈述语序、whether...or not 及 where does he live 反例正确 |
| jfine-english-complex-sentences-06 宾语从句的时态与主从句一致 | verified；主现从实际、主过从过去、客观真理例外、过去进行时及 said the earth moved 反例正确 |
| jfine-english-complex-sentences-07 限制性定语从句的关系代词 | verified；who/which/that/whose、先行词指人/指物、宾语可省/主语不可省、谓语与先行词一致均正确；who he helped me 反例可识别冗余主语 |
| jfine-english-complex-sentences-08 并列句与复合句的综合辨析 | verified；并列/主从判断、逻辑关系、连词不重复、宾语从句语序、主将从现综合运用；challenge 合理 |

### 3.8 jext-english-cloze（完形填空，7/7）

- 覆盖：通读与主旨（01）、上下文线索（02）、逻辑关系与信号词（03）、近义词与情感色彩（04）、固定搭配（05）、选词填空词形变化（06）、代入复查（07）；keyPoints 1–5 全部覆盖。
- scope/keyPoints/avoid 一致性：上下文/复现/逻辑/常识、动词/名词/形容词/副词/连词辨析、固定搭配、选词填空词形（名词单复数、动词时态、形容词/副词、数词）均有落点；未出现偏词、专业术语、图片/表格依赖或外部背景知识要求；强调唯一答案与代入复查，符合 avoid。
- MECE：01 整体阅读、02 词义推断、03 逻辑关系、04 近义实词辨析、05 固定搭配、06 词形变化、07 复查，按做题过程与能力点分工；02 与 04 分别是“由上下文推断词义”与“选项间近义辨析”，不完全重复；01 与 07 是首尾过程性策略。
- 年级/领域/难度：01 七、八年级 basic；02/03/05 八年级 standard；04/06 八、九年级 standard；07 九年级 challenge；完形填空，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-cloze-01 完形填空的通读与主旨把握 | verified；首句/首尾段作用、记叙文/说明文要素、先通读后作答的策略可迁移 |
| jfine-english-cloze-02 利用上下文线索推断词义 | verified；复现信息、因果/举例/解释线索、情感色彩、说明文特征均正确 |
| jfine-english-cloze-03 逻辑关系与信号词 | verified；but/however/though、so/because/therefore、and/also/besides、for example/such as 等信号词归类准确 |
| jfine-english-cloze-04 近义词与情感色彩辨析 | verified（E-04 已关闭）：动词/名词近义辨析、排除法均正确；KP2 已改为“happy 与 excited、proud 与 arrogant”的褒贬/程度对比，形容词例证成立；副词维度未另配例，但同一辨析原则可迁移，不构成实质问题（arrogant 为拓展词，作为教师示例可接受） |
| jfine-english-cloze-05 固定搭配与习惯表达 | verified（含 N-04 备注）；look after/take care of/give up/take part in、at first/in the end/on time/by accident、be good at/afraid of/proud of/famous for/full of 等搭配正确 |
| jfine-english-cloze-06 选词填空的词性与词形变化 | verified（N-01 已采纳）；成分判断、动词时态/三单、名词单复数/所有格、形容词副词比较等级、数词转换及拼写检查均正确；例证已改为 careful→more careful、carefully→more carefully |
| jfine-english-cloze-07 完形填空的代入复查 | verified；代入通读、语法/指代核对、唯一性确认、首尾呼应等策略可迁移，challenge 合理 |

### 3.9 jext-english-reading（阅读理解，8/8）

- 覆盖：事实细节（01）、应用文信息获取（02）、主旨与标题（03）、推理判断（04）、词义猜测与句意（05）、作者观点/态度/目的（06）、篇章结构与逻辑（07）、选项辨析与排除干扰（08）；keyPoints 1–5 全部覆盖。
- scope/keyPoints/avoid 一致性：记叙文、说明文、应用文（通知/书信/报道）；细节、主旨、推断、词义/指代、作者态度/目的、结构/逻辑、干扰项类型均有落点；未要求图片、地图、图表或外部常识；未出现真实品牌、隐私或争议话题；策略可迁移，不绑定某篇文章答案。
- MECE：01 细节、02 应用文检索、03 主旨、04 推理、05 词义/指代、06 作者、07 结构、08 干扰项；02 是文体/任务维度的基础信息获取，08 是跨题型的综合排除策略，与 01 的细节比对有方法上的呼应但不重复。
- keyPoint 细目说明：锚点 keyPoint 4 提到的“学习策略题”未单列；其依赖的上下文、构词、同义复现与逻辑关系方法已在 05 及 01/04/07 中体现，学习策略题可按细节/推断题的证据路径处理，不构成漏项。
- 年级/领域/难度：01/02 七、八年级 basic；03–07 主要为八、九年级 standard；08 九年级 challenge；阅读理解，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-reading-01 事实细节定位与比对 | verified；定位词、同义改写、偷换概念/数字混淆、except/not 等题干限定词均正确 |
| jfine-english-reading-02 应用文信息获取 | verified；通知/海报/书信/报道的信息重点、匹配题核对方法、宣传语与事实区分均正确 |
| jfine-english-reading-03 主旨大意与最佳标题 | verified；首尾段/主题句/核心词、覆盖全文、标题简洁醒目、记叙文/说明文主旨落点均正确 |
| jfine-english-reading-04 推理判断与隐含信息 | verified；原文依据、人物言行/因果关联、绝对化词核查、多步推理均正确 |
| jfine-english-reading-05 词义猜测与句意理解 | verified；同义/反义/举例/因果、构词线索、代词指代、代入检验均正确 |
| jfine-english-reading-06 作者观点、态度与写作目的 | verified；评价性措辞、目的类型、作者观点与文中他人观点区分、全文态度均正确 |
| jfine-english-reading-07 篇章结构与逻辑关系 | verified；总分/并列/递进/因果/转折、衔接词、句子还原/排序、记叙文/说明文结构均正确 |
| jfine-english-reading-08 选项辨析与排除干扰 | verified；偷换概念、无中生有、过度推断、以偏概全及回文核验的策略准确，challenge 合理 |

### 3.10 jext-english-dialogue（补全对话与情景交际，6/6）

- 覆盖：问候/介绍/告别（01）、感谢/道歉及应答（02）、邀请/建议/请求（03）、问路/购物/点餐/就医（04）、打电话/祝愿祝贺/提醒与警告/安慰与鼓励（05）、补全对话综合衔接（06）。锚点 scope 所列功能均已覆盖：点餐并入 -04，提醒与警告并入 -05 与 -06（E-01 已关闭）。
- scope/keyPoints/avoid 一致性：问候/介绍/告别、感谢/道歉、邀请/建议/请求、问路/指路、购物、点餐、就医、打电话、祝愿/祝贺、提醒/警告、安慰/鼓励等 scope 功能与应答语（Never mind/It doesn't matter、You're welcome/That's all right、No problem、Good idea 等）均有落点；点餐（What would you like? / I'd like...）与提醒/警告（Be careful!/Look out!/Don't.../You'd better...）表达准确，I'd like have、You'd better to 反例正确；未考生僻俚语、方言、网络用语、地域文化细节或不礼貌/争议性交际；未出现复杂商务信函；不依赖图片/语音。
- MECE：01–05 按交际功能分组，06 为综合补全；01 与 05 均涉及电话开头，属“介绍自己”与“电话场景”的自然交叉，不影响整体互斥；03 与 06 均涉及拒绝/建议，但 06 是跨场景综合运用。
- 年级/领域/难度：01/02 七年级 basic；03–05 八年级 standard；06 九年级 challenge；情景交际，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-dialogue-01 问候、介绍与告别 | verified；How are you 的回应、This is.../Nice to meet you、电话开头 This is... speaking 均正确；“只答 Fine”作为考试语境下的不完整应答可接受 |
| jfine-english-dialogue-02 感谢、道歉与应答 | verified；You're welcome/My pleasure、That's all right/Never mind、Excuse me/Sorry、回应请求用语及张冠李戴反例均正确 |
| jfine-english-dialogue-03 邀请、建议与请求 | verified；Would you like to...?/Yes, I'd love to、Why don't you/Why not、Could you...?、Would you mind...?→Not at all、委婉拒绝均正确 |
| jfine-english-dialogue-04 问路、购物、点餐与就医 | verified（E-01 已关闭）：标题、summary、KP3、commonMistakes 均已加入点餐内容（What would you like? / I'd like... / I'd like have 反例）；问路/指路/购物/就医表达仍准确 |
| jfine-english-dialogue-05 打电话、祝愿祝贺、提醒与警告 | verified（E-01 已关闭）：标题与 summary 已加入提醒与警告；KP1 合并电话与留言，KP4 补 Be careful!/Look out!/Don't.../You'd better... 及 You'd better to 反例；祝愿/祝贺/安慰/鼓励仍准确 |
| jfine-english-dialogue-06 补全对话的上下文衔接 | verified（E-01 已关闭）：KP4 已补“提醒”场景；场景判断、问答匹配、完整句、语气共情等策略正确，challenge 合理 |

### 3.11 jext-english-task-reading（任务型阅读与信息转换，6/6）

- 覆盖：审题定位（01）、同义改写（02）、表格/信息卡规范（03）、摘要/标题/概括（04）、词性转换与语法形式（05）、简答与开放表达（06）；keyPoints 1–5 全部覆盖。
- scope/keyPoints/avoid 一致性：通知/海报/报道/说明文信息提取、表格/信息卡/摘要/完整句转换、同义改写/词性转换/概括/结构梳理、词数限制、简答（细节/推断/主旨）均有落点；未依赖图片/地图/图表/网页；未要求专业报告或长段写作；强调答案可由原文定位或合理改写。
- MECE：01 定位、02 同义改写、03 表格规范、04 概括、05 词性转换、06 简答；02/05 分别处理句/短语层面的同义转换与词形转换，04 处理上位概括与结构标题，分工清楚。
- 年级/领域/难度：01 八年级 basic；02/03 八年级 standard；04/05 九年级 standard；06 九年级 challenge；阅读理解领域，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-task-reading-01 任务型阅读的审题与定位 | verified；题干/表头/摘要信息类型、限定词、定位标志、带任务定位均正确 |
| jfine-english-task-reading-02 信息提取与同义改写 | verified；be good at=do well in、take care of=look after、more than=over 及语法结构适配、人称/时态/单复数核对均正确 |
| jfine-english-task-reading-03 表格与信息卡的填写规范 | verified；行列标题对应、形式一致、大小写/单复数/时态/拼写、词数限制均正确 |
| jfine-english-task-reading-04 摘要、标题与概括归纳 | verified；上位词概括、段落小标题、摘要连贯与原文一致均正确 |
| jfine-english-task-reading-05 词性转换与语法形式匹配 | verified；care→careful→carefully、success→successful→successfully、develop→developed 及单复数/比较级反例均正确 |
| jfine-english-task-reading-06 简答题与开放任务表达 | verified；why→because、时间/地点介词短语、推断/主旨完整句、答句人称时态、开放任务要求均正确；challenge 合理 |

### 3.12 jext-english-writing（书面表达，8/8）

- 覆盖：审题要素（01）、要点与细节（02）、结构与衔接（03）、人称/时态与时态一致（04）、词汇/句型/句式（05）、文体格式与语体（06）、病句修改与拼写标点（07）、评析与升格（08）；keyPoints 1–6 全部覆盖（1→01；2→02；3→03；4→04/05/07；5→06/03/07；6→08/07）。
- scope/keyPoints/avoid 一致性：邮件/书信、演讲稿、通知、倡议等文体在 06 有明确格式与语体落点；记叙文、说明文由 01 审题、04 时态、03 结构、05 语言等通用技能承载（见第 4 节边界说明），未要求看图作文、真实隐私/学校信息、商业广告或学术论文；不鼓励模板化套作，08 明确“升格不是堆砌难词长句”。
- MECE：01 审题、02 内容、03 结构、04 人称时态、05 语言、06 格式、07 校对修改、08 评析升格；07 偏句子层面的语法/拼写/标点校对，08 偏内容/语言/结构的分项评价与升格，二者有交集但任务层次不同，可接受。
- 年级/领域/难度：01 八、九年级 basic；02–04/06 八、九年级 standard；05/07 九年级 standard；08 九年级 challenge；书面表达，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-english-writing-01 审题与写作要素确定 | verified；文体/读者/人称/时态/要点、语气、提纲均正确 |
| jfine-english-writing-02 要点覆盖与细节拓展 | verified；逐条落实、细节补充、详略得当、不编造矛盾信息均正确 |
| jfine-english-writing-03 三段结构与段落衔接 | verified；开头/主体/结尾、组织顺序、过渡词、分段规范均正确 |
| jfine-english-writing-04 人称、时态与时态一致 | verified；记叙过去/介绍现状/计划愿望的时态、第一/第二人称、主谓一致、直接引语与客观事实例外均正确 |
| jfine-english-writing-05 词汇、句型与句式变化 | verified；准确优先、并列句/状语从句/宾语从句/定语从句、it's + adj + to do/so...that.../not only...but also...、避免中式英语均正确 |
| jfine-english-writing-06 文体格式与语体得体 | verified；邮件/书信、演讲稿、通知、倡议书的格式与语体、正式文体避免缩写均正确 |
| jfine-english-writing-07 病句修改与拼写标点检查 | verified；主谓/时态/语态/非谓语/介词、单复数/冠词/代词/形副、拼写/大小写/标点、要点/词数/格式检查均正确 |
| jfine-english-writing-08 评析与升格习作 | verified；内容/语言/结构三维评析、修改优先级、升格不堆砌难词长句均正确；challenge 合理 |

## 4. 写手自报边界独立评估

1. **时态 9 点未单列“时态一致”而是融入语篇——接受。** 锚点 keyPoint 4 要求“在语篇叙述中保持时态一致，正确区分过去进行时与一般过去时、现在完成时与一般过去时”；该要求在 `-02` KP4、`-05`、`-06`、`-09` KP3–KP4 及 examFocus 中均有明确落点，`-09` 还把“时态一致”写入考法，写作锚点 `-04` 另从写作角度强化。9 个细点已覆盖 6 种时态 + 3 类被动语态，再单列“时态一致”会与 `-09` 重复；融合处理符合 MECE 与 targetPoints=9 的约束。
2. **非谓语仅不定式/动名词/常见使役——接受。** `-04`–`-06` 覆盖 to do/not to do 作宾语、宾补、状语，介词后 doing、enjoy/mind/have fun 等固定结构，ask/tell/want sb (not) to do、make/let/have sb do、It's + adj + for sb + to do、enough to do；未出现现在分词/完成式/独立主格/情态动词 + have done。`remember/forget to do vs doing`、`too...to...`、动名词作主语、let/have 属初中常见扩展，未越过 avoid；范围边界合理。
3. **名词代词未单列反身代词——接受（不构成漏项）。** 锚点 scope 与 keyPoints 只列人称代词主格/宾格、形容词性/名词性物主代词、不定代词，未列反身代词；反身代词虽是初中内容，但不在本锚点合同范围内。当前 7 点已完整承载合同内容，无需为“未单列”补点。
4. **阅读“应用文信息获取”basic 前置——接受。** `reading-02` 为七、八年级 basic，紧接事实细节定位（01）之后、主旨/推断之前；应用文的信息检索本质上是基础细节获取的文体化应用，难度与认知顺序合理。它未挤占锚点 keyPoints：细节、主旨、推理、词义、作者、结构、干扰项分别由 01、03–08 承载；按“先基础后综合”而非逐条照抄 keyPoints 顺序安排，符合指南“尽量一致”的弹性（见指南 4.2）。

## 5. 问题清单（E-01～E-04 均已修订关闭）

以下为初次核对发现的问题及修订后的关闭情况；逐项复核见第 7 节。

| 编号 | 分类/锚点 | 细点 id | 严重度 | 问题 | 修订建议 | 状态 |
|---|---|---|---|---|---|---|
| E-01 | 英语 / jext-english-dialogue | jext-english-dialogue 锚点；jfine-english-dialogue-04、-05（必要时含 -06） | 中 | 锚点 `scope` 明确列出“购物与点餐”中的“点餐”和“提醒与警告”，但 01–06 的全部字段中均无点餐表达（如点餐/点菜、What would you like to order? 等），也无提醒/警告功能（如 Be careful! / Look out! / Don't... / You'd better...）；锚点 scope 的这两项没有对应细点承载 | 并入现有卡片或增设细点：① 在 `-04` 增加点餐场景（可把标题改为“问路、购物、点餐与就医”），补 1 条点餐常用表达；② 在 `-05` 或 `-06` 增加提醒与警告（注意场合与语气，避免生硬命令）。注意每卡 keyPoints 最多 4 条，需合并现有条目；若新增 1 个细点，分类合计 87，仍在 81–88 内，但优先并入以保持 target 86 | 已关闭（复核通过） |
| E-02 | 英语 / jext-english-verb-tenses | jfine-english-verb-tenses-08 | 低—中 | commonMistakes 第 2 条“把过去分词误写成过去式，如 The bridge was build in 2010”中，`build` 是动词原形，不是过去式；build 的过去式和过去分词同形（built），“过去式 vs 过去分词”的标签与例证不符 | 二选一：改为“把过去分词误写成过去式，如 The bridge was wrote in 2010。”（write→wrote/written，例证与标签一致）；或改为“把过去分词误写成动词原形，如 The bridge was build in 2010。” | 已关闭（复核通过） |
| E-03 | 英语 / jext-english-modal-nonfinite | jfine-english-modal-nonfinite-03 | 中 | KP4“情态动词表推测时后接动词原形，不能与完成结构混用”把 must/may/might/could + have done 这一合法英语结构说成“不能”，属错误绝对化；同时与本锚点 avoid“不考情态动词 + have done 的推测或虚拟用法”的边界表述不一致 | 改为“初中阶段只考查情态动词后接动词原形表推测，不涉及情态动词 + have done 的结构。”或“本知识点不考情态动词与 have done 连用的推测。”保留考点边界，不否定英语事实 | 已关闭（复核通过） |
| E-04 | 英语 / jext-english-cloze | jfine-english-cloze-04 | 低 | KP2“近义形容词、副词要结合语境的褒贬色彩和程度轻重，如 happy 与 excited、quietly 与 carefully”中，quietly（安静地）与 carefully（仔细地）不是近义词，也不构成褒贬或程度对比，例证不能支撑“近义形容词、副词”的辨析要点 | 换成真正的近义/近义副词对，如 happy 与 excited（程度轻重）、proud 与 arrogant（褒贬色彩）或 quietly 与 silently，并保证形容词、副词各有对应；也可改写为“近义形容词、副词要结合语境辨析词义轻重与感情色彩” | 已关闭（复核通过） |

## 6. 非阻塞核对备注（处理情况）

以下为初次核对时的表述/例证可优化项，均不构成 issue；修订后处理情况如下：

- N-01（已采纳）`jfine-english-cloze-06` KP3 已改为“careful→more careful、carefully→more carefully”，比较等级示例更清楚。
- N-02（已采纳）`jfine-english-verb-tenses-09` KP3 已改为“叙述过去发生的具体事件用一般过去时；强调对现在的影响或持续到现在用现在完成时”，不再与现在完成时的“经历”用法冲突。
- N-03（保留为非阻塞）`jfine-english-verb-tenses-04` KP4“不能与 every day、usually 等连用”与 `-05` commonMistakes“when he was coming in”仍为初中阶段典型对比，未改；属教学语境下的简化，接受，不构成实质错误。
- N-04（保留为非阻塞）`jfine-english-cloze-05` 将 be interested in 列在“常见动词搭配”、make friends with 列在“介词短语和习惯表达”，分类略宽，未改；均为固定搭配，不影响考查，接受。
- N-05（保留为非阻塞）`jfine-english-verb-tenses-07` KP2 例句“English is spoken in many countries”未带 every day/usually/often，未改；被动结构本身正确，接受。
- N-06（已采纳）`jfine-english-phonetics-vocabulary-01` KP3 已改为“oa 常读 /əʊ/，ow 可读 /əʊ/（know）或 /aʊ/（now）”，避免单一对应。

## 7. 修复与复核

- 2027-01-01 初次核对：逐点核对 12 锚点/86 细点，发现 E-01～E-04 并向负责人回报，两份记录先记“待修订”；未修改任何 part。
- 2027-01-01 修订后复核：原作者 outline-w-english 完成修订，本验证者重新读取 `jext-english-dialogue.json`、`jext-english-verb-tenses.json`、`jext-english-modal-nonfinite.json`、`jext-english-cloze.json`、`jext-english-phonetics-vocabulary.json` 的修订点，并逐条核对：
  - E-01（dialogue）：-04 标题改“问路、购物、点餐与就医”，summary/KP3/commonMistakes 补点餐；-05 标题改“打电话、祝愿祝贺、提醒与警告”，合并电话/留言、KP4 补提醒与警告、commonMistakes 补 You'd better to；-06 KP4 补“提醒”场景；仍为 6 点，KP 均 ≤4 条，scope 所列功能均有承载。关闭。
  - E-02（verb-tenses-08）：commonMistakes 已改为“把过去分词误写成过去式，如 The bridge was wrote in 2010”，write→wrote/written 的标签与例证一致。关闭。
  - E-03（modal-nonfinite-03）：KP4 已改为“初中阶段只考查情态动词后接动词原形表推测，不涉及情态动词 + have done 的结构”，既保留 avoid 边界，又不否定英语事实。关闭。
  - E-04（cloze-04）：KP2 已改为“happy 与 excited、proud 与 arrogant”，褒贬/程度对比成立；arrogant 略高于初中核心词，作为教师示例可接受，不构成超纲考点。副词维度未另配例，但同一辨析原则可迁移；不构成实质问题。关闭。
  - 非阻塞备注：N-01（cloze-06 例证）、N-02（verb-tenses-09 措辞）、N-06（phonetics-01 ow 读音）已采纳；N-03、N-04、N-05 保留为非阻塞，不影响结论。
- 复核时重新运行 `node outline/tools/validate-outline.mjs --only=jext-english,jext-it`：PASS（0 error / 0 warning）；英语仍为 12/12 锚点、86/86 细点，难度分布 basic 26 / standard 50 / challenge 10，与修订前一致。
- 复核未发现修订引入的新实质问题；全部 86 个细点逐点复核为 verified，E-01～E-04 全部关闭，无未关闭 issue。（非阻塞备注 N-03～N-05 保留于第 6 节，不构成 issue。）

## 8. 结论

结论：**通过（全部细点 verified，无未关闭 issue）**

## 增量复核（2027-01-01 第一轮持续补充）

- 验证者：verify-r3-english-history（独立验证子代理，未参与本轮候选起草、合并、范围同步与校验器编写）
- 日期：2027-01-01
- 分类：英语（`jext-english`）
- 复核范围：本轮新增 6 个细点：`jfine-english-nouns-pronouns-08` other、another与others的辨析；`jfine-english-adjectives-adverbs-08` 频度副词的位置与用法；`jfine-english-adjectives-adverbs-09` as...as原级比较句型；`jfine-english-sentence-patterns-07` 祈使句的构成与否定形式；`jfine-english-sentence-patterns-08` 感叹句What与How的用法；`jfine-english-dialogue-07` 同意、不同意与观点表达。scope 同步锚点 2 个：`jext-english-adjectives-adverbs`、`jext-english-sentence-patterns`。
- 方法与依据：完整重读 4 个受影响 part（nouns-pronouns 8 点、adjectives-adverbs 9 点、sentence-patterns 8 点、dialogue 7 点，共 32 点，其中旧点 26、新点 6），逐点核对形式、用法、例句、搭配、语用、年级/领域/难度、MECE 与 avoid；对照《义务教育英语课程标准（2022年版）》附录 4 语法项目表（形容词/副词比较等级、祈使句、感叹句等）及现行人教版（2024）七下 Unit 2 No Rules, No Order、Unit 3 Keep Fit，八上 Unit 3、Unit 5 What a Delicious Meal! 等教材内容；对照 `before/fine-points.json` 旧 1004 点、`before/taxonomy.json` 元数据、`verification-handoff.json` 与 `outline-plan.json`；只读运行 `node outline/tools/validate-outline.mjs --only=jext-english,jext-history`；核对扩展层 134 锚点/670 题与题库、图、v1 哈希。负责人修订历史两处阻塞项及 prc-1 非阻塞建议后，本记录在最新文件上重新校验；英语新增 6 点与草稿逐字段比对 0 处差异，修订未影响英语字段。

### 逐点结论

| 细点 ID | 逐点结论 |
|---|---|
| `jfine-english-nouns-pronouns-08` other、another与others的辨析 | 通过。other 作形容词后接复数名词或不可数名词、others=other+复数名词泛指、the other 表两者中的另一个/the others 表一定范围内其余全部、another 表三者及以上中的另一个及 another+数词+复数名词表“再……个”、one...the other.../some...others.../each other 等均准确；例句与 commonMistakes（another books、others students、两者中的另一个误用 another）对应真实误区。年级八、九，领域语法与句型，难度 standard 合理。落在旧 scope“常见不定代词的基本用法”内，与 07（some/any、both/all、each/every、复合不定代词）不实质重复；未触及 avoid。 |
| `jfine-english-adjectives-adverbs-08` 频度副词的位置与用法 | 通过。always、usually、often、sometimes、seldom、hardly ever、never 的频率顺序，be 动词/情态动词/第一个助动词之后与实义动词之前的位置，sometimes 置句首/句末/实义动词前，How often 与 How long 的区分，once/twice 等答语与拼写均准确；例句及错误例证（plays always football、always is late、How long 问频率等）成立。年级七、八，难度 basic 合理。落在旧 scope“副词修饰动词、形容词等的句法功能”内，与旧 01/02/03/07 不实质重复；未触及 avoid。 |
| `jfine-english-adjectives-adverbs-09` as...as原级比较句型 | 通过。as+形容词/副词原级+as、not as/so+原级+as、as...as possible、as...as 中必须用原级而非比较级、比较对象同类等结构、例句与错误例证（as taller as、as tall than、My bike is as new as you）均准确。年级八，难度 standard 合理。scope 已同步追加“as...as 等原级比较句型的结构与用法”，新增点落在 scope 内；未触及 avoid。 |
| `jfine-english-sentence-patterns-07` 祈使句的构成与否定形式 | 通过。祈使句以动词原形开头并省略主语 you、Don't+动词原形、Let's+动词原形/Let's not...、Please 表请求、No+动名词表禁止（No smoke→No smoking）等均准确；错误例证（误加 you、Don't+doing、Let's to go 等）符合常见误区。年级七，难度 basic 合理。scope 已同步追加祈使句，属于简单句基本规则；avoid 排除的是并列句、复合句、倒装、强调句、独立主格等，未排除祈使句；与旧 01–06 不重复。 |
| `jfine-english-sentence-patterns-08` 感叹句What与How的用法 | 通过。What+(a/an)+形容词+名词+主语+谓语、How+形容词或副词+主语+谓语、按中心词判断 What/How、复数或不可数名词前不用 a/an、What a nice day 与 How nice the day is 的转换均准确；错误例证（How a nice day、What beautiful the flowers are、What a nice weather、How nice day 等）对应真实误区。年级八，难度 standard 合理。scope 已同步追加 what/how 感叹句，新增点落在 scope 内；未触及 avoid；与旧 01–07 不重复。 |
| `jfine-english-dialogue-07` 同意、不同意与观点表达 | 通过。What do you think of...?/How do you like...?/What's your opinion、I agree (with you)/I think so/You're right、I don't agree/I don't think so/I'm afraid not、I think/believe (that).../In my opinion 等表达及礼貌、委婉程度准确；commonMistakes（用 I think so 回答 What do you think of...?、把 I don't think so 当同意、直接 You're wrong）符合情景交际常见误区。年级八、九，领域情景交际，难度 standard 合理。落在旧 scope 的“等”交际功能内，与旧 03（邀请、建议与请求）、05（电话/祝愿/提醒等）、06（上下文衔接）不实质重复；未触及 avoid。 |

### scope 同步复核

本分类 2 个 scope 同步锚点均只在旧 scope 末尾追加一句；旧句末句号改为分号，其余文字保留，锚点 ID/标题/summary/keyPoints/avoid/aliases/v1Links/level 等元数据全部未变。

| 锚点 | 追加句 | 必要性与可追溯性 | 最小性判断 |
|---|---|---|---|
| `jext-english-adjectives-adverbs` 形容词、副词与介词 | 考查 as...as 等原级比较句型的结构与用法 | 旧 scope 只列比较级和最高级，新增 09 需原级比较；可追溯至 2022 年版英语课标附录 4 比较等级及现行人教版八上 Unit 3。 | 只补原级比较一句；频度副词已由旧 scope“副词……句法功能”覆盖，未借机追加其他内容。必要、最小、可追溯。 |
| `jext-english-sentence-patterns` 句子成分与基本句型 | 考查祈使句的构成与否定形式，以及 what 与 how 引导的感叹句 | 旧 scope 未列这两类简单句；2022 年版英语课标附录 4“句子种类”列祈使句、感叹句，现行人教版七下 Unit 2 与八上 Unit 5 分别承载；锚点 summary“等简单句基本规则”与 keyPoint 5“比较、归类句型”可覆盖，avoid 未排除这两类。 | 只补两类简单句一句；未扩成并列句/复合句或超纲结构。必要、最小、可追溯。 |

全库 47 个 scope 同步锚点经比对仅 `scope` 变化，其他元数据 0 变化；本分类 2 个追加句与 `verification-handoff.json` 及 `EXPANSION-SCOPE-SYNC.md` 一致，未发现越权扩块或改动其他元数据。

### 旧点与题库未改核对

- 旧 1004 个细点与 `before/fine-points.json` 全量比对：0 缺失、0 改写；旧点顺序保持，新点仅在锚点末尾追加。新增 73 点与 handoff 完全一致；本分类 92/92 点（允许 87–97），12 个锚点，各锚点 4–10 点（最大 9），ID 连续，旧点/新点字段长度、年级、领域、难度均合规。
- 当前 `outline.json`、`fine-points.json`、`categories/jext-english.json` 与 `docs/jext-english.md` 均包含 6 个新增点，且 revised 内容与 parts 一致；英语 6 点与草稿逐字段比对 0 处差异。
- 扩展层仍为 134 锚点/670 题；`extension/bank/` 150 个文件哈希与 `hash-before-expansion.json` 一致，134 个点文件各 5 题、合计 670 题；`extension/reports/verification/` 134 文件、`extension/reports/SUMMARY.md`、`graph/` 3 文件、v1/`_shared` 137 文件哈希未变；`extension/reports/VALIDATION.md` 为 PASS（134/134、670 题、0 error/0 warning）。
- 只读运行 `node outline/tools/validate-outline.mjs --only=jext-english,jext-history`：PASS（0 error / 0 warning）；`outline/reports/VALIDATION.md` 未被本次校验改写。

### 问题

初次复核英语 6 点未发现需修订问题。非阻塞完善建议（感叹句 What 公式可把“主语+谓语”标为可省略、`the other + 复数名词` 与 any/some/no + other + 单数名词等例外可补全）仅记录于工作笔记，不作为修订要求，不影响通过。复查时英语 6 点字段未发生变化，无未关闭问题。

结论：通过（6/6 新增细点 verified；2 个 scope 同步锚点合规；旧点与题库未改；无未关闭问题）
