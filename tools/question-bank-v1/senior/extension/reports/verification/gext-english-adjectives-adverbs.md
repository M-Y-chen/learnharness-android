# 验证记录 · 形容词、副词与比较结构（gext-english-adjectives-adverbs）

- 验证者：gext-v-en1
- 日期：2027-01-01
- 知识点：`gext-english-adjectives-adverbs`（模块：语法与词汇；分类：gext-english）
- 结论：通过
- 逐题结论：5/5 verified，无待修复项。

## 独立求解摘要

盲解方法：先仅读取题目的 `id`、`kind`、`difficulty`、`prompt`、`options` 字段，遮住 `answer`、`reference`、`explanation`，完成独立答案后才打开完整题目文件对照。03 为写作型简答，只看题干；以下为对照前得到的答案/写作要点与依据。

- `qb-v1-gext-english-adjectives-adverbs-01`：**B（good）**。taste 为系动词，后接形容词作表语；good 表“味道好”。A badly、D nicely 为副词，不能作表语；C well 作形容词意为“身体健康的”，不表示“好吃”，作副词时也不作系动词表语。
- `qb-v1-gext-english-adjectives-adverbs-02`：**A（twice the size of）**。“倍数 + the size of ...”是正规倍数结构；代入后为 is twice the size of the old one。B 缺第二个 as（应为 twice as large as the old one）；C 的 than 不能与 the size of 搭配；D 语序错误（应为 twice as large as）。
- `qb-v1-gext-english-adjectives-adverbs-03`：独立写作要点（对照前）：① 写 studying alone 与 studying with classmates 各一利一弊——独自学习安静、专注、效率高；但遇难题易放弃、缺少讨论。结伴学习可讨论、互相纠错、更有趣；但可能耗时更多或互相分心。② 表明倾向并给理由，例如更倾向结伴学习，因为讨论能加深理解、增强信心。③ 使用至少三个比较结构（如 more focused than、as ... as、the more ..., the more ... 或最高级），并用 much/far/even/a little 等修饰一处比较级。④ 约 80 词，以 “Learning can be done in different ways.” 开头，符合校报短文情境。
- `qb-v1-gext-english-adjectives-adverbs-04`：**BC**。B 正确：the + 比较级 ..., the + 比较级 ... 表“越……越……”，harder 与 more confident 均为正确比较级；C 正确：as + 副词原级 + as 构成同级比较，speaks English 与 speaks his native language 比较对象一致。A 的 more brighter 是双重比较（应为 much brighter）；D 的 very better 错误（very 不能修饰比较级 better，应为 much/even better），尽管其前半句 much more quickly 正确。
- `qb-v1-gext-english-adjectives-adverbs-05`：**D（even harder; far more sharply）**。第一空 than before 前需比较级，hard 的比较级为 harder，可用 even 修饰；第二空 than we had expected 前需比较级 more sharply，可用 far 修饰。A 的 more hard、much sharply 均错；B 的 more sharper 是双重比较；C 的 most sharply 为最高级，不能与 than 连用。

## 对照结果

- `qb-v1-gext-english-adjectives-adverbs-01`：verified。官方答案 B，与独立答案一致；解析说明 taste 的系动词属性与 good/well 的区别，并解释 badly、nicely 的副词属性。基础单选，单步判断系动词表语；难度 basic 合适。
- `qb-v1-gext-english-adjectives-adverbs-02`：verified。官方答案 A，与独立答案一致；解析列出“倍数 + the size/length/weight of ...”与“倍数 + as + 形容词原级 + as ...”两个正规结构，并逐一说明 B 缺 as、C 的 than 误用、D 语序错误。标准单选，需识别正规倍数结构并排除残缺形式；难度 standard 合适。
- `qb-v1-gext-english-adjectives-adverbs-03`：verified。参考范文按空白分词恰好 87 词，与“约 87 词”的标注一致。内容核对：独自学习优点 quieter and more focused ... finish difficult exercises faster，缺点 give up more easily；结伴学习优点 livelier、far more interesting、discuss problems、correct each other's mistakes、understand the material better，缺点 It may take a little more time；倾向 studying with classmates，理由为 the more we share our ideas, the more confident we become，四项内容要点齐全。语言形式核对：quieter ... than、more focused than、faster、more easily、livelier、far more interesting、a little more time、better、the best、the more ..., the more ... 等比较结构超过 3 个，其中 far more interesting（及 a little more time）满足“副词修饰比较级”要求，无明显语法错误，开头与情境要求一致。评分要点满分 10 分：内容 3 分（四项利弊 2 分、倾向及理由 1 分）、比较结构 3 分（至少 3 个结构 2 分、至少 1 处副词修饰比较级 1 分，并规定形式/对象/残缺错误的扣分）、语言准确与多样 2 分、连贯与词数 2 分（词数 80 左右，明显少于 60 或多于 120 酌情扣 0.5—1 分）；接受等价比较表达，规则完整可操作。解析给出写作思路与“more easier、more interest、比较对象不一致、very 修饰比较级”等易错点。难度 standard 合适。
- `qb-v1-gext-english-adjectives-adverbs-04`：verified。官方答案 BC，与独立答案一致；解析正确说明 B 的“the + 比较级”结构、C 的同级比较与对象一致，并解释 A 的双重比较与 D 的 very better 错误。题干末尾标注“（多选）”，2 个正确项符合 2–3 项要求；难度 standard（多句比较结构辨析）合适。
- `qb-v1-gext-english-adjectives-adverbs-05`：verified。官方答案 D，与独立答案一致；解析说明 even 修饰 harder、far 修饰 more sharply，并逐一排除 A（more hard、much sharply）、B（more sharper）、C（most sharply 与 than 冲突）。两个空需同时判断比较级形式与修饰语，属易混概念辨别型挑战；难度 challenge 定位可接受，未超纲。

### 重点口径复核

- **倍数表达**：A “twice the size of”为高中通行正规结构；B 必须写成 twice as large as the old one（选项缺 as，不能视为省略）；C 用 than 与 the size of 混杂；D 语序错误。A 唯一。
- **as ... as 与比较对象**：04 C 的 as fluently as 连接两个方式状语（speaks English / speaks his native language），比较对象一致，不是“副词与名词比较”；因此 C 正确。
- **比较级修饰语**：much/far/even/a little 可修饰比较级，very 不可直接修饰比较级（04 D 的 very better 错）；more + 已含 -er 的比较级构成双重比较（04 A 的 more brighter、05 B 的 more sharper 错）。05 D 的 even harder、far more sharply 均正确。
- **写作任务与评分点**：03 的“至少 3 个比较结构 + 至少 1 处副词修饰比较级”与题干要求逐项对应；评分标准用具体扣分规则与等价表达说明，范文 87 词落在“约 80 词”及评分允许的 60—120 词区间内。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致；module 为“语法与词汇”，title 为“形容词、副词与比较结构”；aliases 6 个、keyPoints 5 条，符合数量要求；`level=basic`、`recommended=true` 与高考高频基础语法点定位相符；`scope` 覆盖形容词/副词句法功能、-ed/-ing 形容词、比较级/最高级、同级比较、倍数表达与比较级修饰语，`examFocus` 说明单选/语法填空/短文改错及写作中的考查，`avoid` 排除生僻排序规则、争议口语形式与非常见副词辨析，均准确；`v1Links=[]` 合法。
- 题库与格式：顶层与题目字段齐全；5 题 ID 连续唯一；`source` 均为“原创”，tags 2–4 个；选择型 `reference` 为空；03 的 `options`/`answer` 为空，`reference` 以“参考答案：”开头并含“评分要点：”及参考范文；选择型解析均以“正确答案：X。”/“正确答案：BC。”开头且与答案一致；03 解析含“思路/易错点”。5 题均落在本点 scope 内，覆盖系动词表语、倍数、比较写作、比较结构判断与比较级修饰语等核心考点，未发现越界或超纲。
- 答案分布：01 B、02 A、04 BC、05 D，与 workplan 中 EN-1 的 targets 完全一致；01/02/05 答案字母互不相同；04 组合 BC 合规。
- 只读运行 `validate-extension.mjs --only=gext-english-listening,gext-english-nouns-pronouns,gext-english-adjectives-adverbs,gext-english-tense-voice,gext-english-modal-subjunctive`：PASS，0 error、0 warning；5/5 点、25 题（single 15 / multi 5 / short 5；basic 5 / standard 15 / challenge 5）。
- 原创与合规：03 为自拟校报短文情境，范文为原创学习习惯话题；01/02/04/05 为自拟单句语法情境；无真实品牌、隐私、歧视或争议性内容；无图片、二维码、外部链接、答案泄漏或禁用占位词。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、语法口径错误、条件不足、超纲、解析不一致或明显歧义，无待修复项。03 的范文与评分要点完整可操作，05 的挑战定位有比较级修饰语与双重比较的易混辨误支撑。
