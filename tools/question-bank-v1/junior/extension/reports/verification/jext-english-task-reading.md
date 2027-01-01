# 验证记录 · 任务型阅读与信息转换（jext-english-task-reading）

- 验证者：jext-v1-english-b（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-english-task-reading`（分类：`jext-english` 英语；分类内序号 n=11）
- 题目：5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）
- 结论：**通过（5/5 题 verified，无 issue）**
- 问题清单：无

## 独立求解摘要

复核方法：先只读元数据、题干与选项（第 03 题只读题干与短文/表格），独立写下答案与依据；全部盲解完成后再读取 `answer`、`reference`、`explanation` 逐题对照。以下为独立求解记录。

- `qb-v1-jext-english-task-reading-01`：独立答案 **B**。海报写明时间为 next Friday, 2:00 p.m.–4:30 p.m.，信息卡 Time 应填“next Friday afternoon, 2:00–4:30”。A 的上午 9:00–11:30 文中未提；C 是报名截止时间（Tuesday, May 9 前）；D 的周二晚上也不符。
- `qb-v1-jext-english-task-reading-02`：独立答案 **A**。原文 `leave a note in the book to tell the next reader what they think`，摘要中的 `share their ideas about a book` 是其同义改写，`by` 后接动名词 leaving a note in the book for the next reader。B“午饭时口头告诉下一位读者”无依据；C“在封面画画”、D“给校报写报道”均未提及。
- `qb-v1-jext-english-task-reading-03`：独立答案（每空不超过 6 词）：（1）**Dealing with a nosebleed**（或 How to deal with a nosebleed / Nosebleed first aid）；（2）**a small bag**（或 a small bag they could carry）；（3）**First aid for small cuts**（或 How to deal with small cuts）；（4）**yearly**。依据：周三课程为流鼻血时该怎么做；周四把重要物品放在“a small bag they could carry with them”；周五为 small cuts 的 first-aid lesson；末段 `make Life Skills Week a yearly event`。
- `qb-v1-jext-english-task-reading-04`：独立答案 **AB**。A 对应 `Every morning before class, two students from each class took turns to record the temperature, wind and rain on a chart`（气象站在科学楼顶）；B 对应 `The data was sent to a website so that the whole school could see it`；C 错，数据帮助学校改选凉爽的日子，并未取消运动会；D 错，第二个气象站将建在 school farm 附近。
- `qb-v1-jext-english-task-reading-05`：独立答案 **D**。下午安排为 1:30 篮球赛、3:00 闭幕会，故（1）填 a basketball game and a closing meeting；提醒“To keep the school clean, please put rubbish in the bins”，故（2）填 Visitors should put rubbish in the bins。A 把上午的欢迎会放入下午且“自带午餐”无依据；B 把上午安排放入下午且“校服”未提；C 的午餐地点错为附近餐馆。

## 对照结果

- `qb-v1-jext-english-task-reading-01`：**verified**。`answer=["B"]`，与独立答案一致。信息卡 Time 与海报时间一一对应；C 是报名截止而非活动时间，A、D 无原文依据，B 唯一。解析逐项核对时间信息，与答案一致；`single/basic` 考应用文信息卡的时间定位，属 keyPoints 1、3、5，难度匹配。
- `qb-v1-jext-english-task-reading-02`：**verified**。`answer=["A"]`，与独立答案一致。摘要句 `share their ideas about a book by...` 需要对 `leave a note in the book to tell the next reader what they think` 作同义转换，A 的动名词结构与 `by` 搭配正确；B、C、D 均无文本依据。解析说明同义改写与排除理由，与答案一致；`single/standard` 考摘要填空与同义转换，属 keyPoints 2、3。
- `qb-v1-jext-english-task-reading-03`：**verified**。`reference` 四空与独立答案一致：Dealing with a nosebleed（及等价概括）、a small bag、First aid for small cuts（及等价概括）、yearly。评分要点 4 分、每空 1 分、每空不超过 6 词，逐空说明信息要求：第（1）（3）空接受意思正确、语法合理的概括；第（2）空须答出 a small bag，只写 bag 得 0.5 分；第（4）空填 yearly；超词数、拼写错误或信息不符不得分或酌情扣分，可操作。解析与答案一致，提示“写成完整长句超词数”“只写 bag”“yearly 写成 year”等易错点；`short/standard` 考表格概括、细节提取与词数控制，属 keyPoints 1–3。
- `qb-v1-jext-english-task-reading-04`：**verified**。`answer=["A","B"]`，与独立答案一致，题干标注“（多选）”。A、B 与原文对应；C 把“帮助改选日期”偷换为“阻止举办”；D 把“农场附近”偷换为“科学楼顶”；两项正确项完整。解析逐项核对原文并指出 C、D 的偷换，与答案一致；`multi/standard` 考信息核对与细节辨析，属 keyPoints 1、5。
- `qb-v1-jext-english-task-reading-05`：**verified**。`answer=["D"]`，与独立答案一致。两个空分别对应下午时段与“what to remember”，D 两项均准确；A、B、C 各含一处时间、地点或携带物品错误。解析逐项点明错处，与答案一致；`single/challenge` 需同时整合活动安排与注意事项两处信息并核对两个空，属 keyPoints 1、3、5，挑战难度恰当。

### 核对说明（不构成 issue）

- 第 03 题第（4）空参考答案为 yearly，与原文 `a yearly event` 直接对应；若学生写 annual 等语义、语法等价的形容词，按通行阅卷做法可接受（题面未限定必须使用原文词），建议阅卷时从宽把握；这不影响标准答案的唯一性与评分要点的可操作性。
- 第 03 题第（2）空参考答案为 a small bag；若写 a small bag they could carry（6 词）也在词数内且含关键信息，按“须答出 a small bag”的要点应可接受。第（1）（3）空列出的 How to deal with a nosebleed、What to do for a nosebleed、How to deal with small cuts 均为 6 词或以内，符合词数限制。
- 第 04 题 A 的“在楼顶记录”由“气象站建在科学楼顶”与“每天课前记录温度、风、雨”自然推得，属于对原文的合理转述，不是过度推断；B、C、D 的原文对应关系明确，AB 唯一。
- 五则材料均为自拟原创任务型文本：活动海报、Reading Tree 说明、Life Skills Week 报道式短文、校园气象站说明、Exchange Day 活动安排；学校与人名为泛称（Greenfield Middle School、Maple Hill Middle School、Sunshine Middle School、Zhang Hao、Miss Liu、Mr. Lin 等），无真实学校、品牌、人物隐私、网址或图片；电话 555-0123 为虚构号码。事实自洽：01 活动时间与报名截止、02 借阅规则与 200 本书/300 本次阅读、03 周一至周五的技能与安全做法（流鼻血前倾按压、重物置底、小伤口清水冲洗覆盖）、04 气象数据用途与下学期计划、05 日程与提醒、家长 3:30 接回，均无矛盾；急救建议属常识性安全做法，不依赖外部专业材料。

## 元数据核对

- **标识与字段**：`taxonomy/points/jext-english-task-reading.json` 的 `id`、`categoryId=jext-english`、`title=任务型阅读与信息转换` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true`；`aliases` 5 个（任务型阅读、信息转换、阅读表达、表格填空、信息匹配），在 2–6 个范围内；`keyPoints` 5 条；`v1Links=[]`；`summary/scope/avoid` 齐全，无 TODO、待补充、外链、图片或占位内容。
- **scope 与题组**：`scope` 覆盖通知、海报、报道、说明文等材料，提取时间/地点/人物/原因/做法/数据，转换为表格、信息卡、摘要或完整句子，进行同义改写、词性转换、概括归纳、结构梳理，按词数限制填写，并简短回答细节/推断/主旨。题组对应：01 海报→信息卡；02 说明文→摘要；03 报道→表格与句子补全（≤6 词）；04 说明文→信息核对（多选）；05 活动安排→双空信息卡。全部在 scope 内。
- **keyPoints 覆盖**：第 1 条（01、02、03、05 先读任务再定位）；第 2 条（02 摘要同义改写、03 概括与短语转换）；第 3 条（01、03、05 的表格/信息卡词数与形式）；第 4 条（简答）与第 5 条（主旨/目的/标题类转换）未在本点 5 题中单独设题，本点 03 为表格/句子填空而非完整简答，04 涉及全文信息核对；这是 5 题核心交付下的题型分布取舍，简答与主旨类在阅读理解点中另有覆盖，与本点 scope 不冲突，也不构成超纲或元数据错误。
- **avoid 核对**：不依赖图片、地图、图表附件或网页；无专业报告或复杂统计数据；每空均可由原文直接定位或合理概括；未要求超过规定词数的长段写作。`level=advanced` 与信息转换、多任务整合的要求相称。

## 格式、规则与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`，符合基线；ID 为 `qb-v1-jext-english-task-reading-01` 至 `-05`。
- 选择题均为 A–D 四个互异选项、单选答案 1 项；04 题干含“（多选）”，答案 2 项且按字母序；无“以上都对/都不对”等组合项。03 为 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀与答案一致：01“正确答案：B。”、02“正确答案：A。”、04“正确答案：AB。”、05“正确答案：D。”，均说明正确理由并解释主要干扰项；题面无答案泄露、禁用词、外链、图片、品牌或真实隐私。
- 答案分布按分类内序号 n=11 核对：01 应为 B、02 应为 A、04 应为 AB、05 应为 D，实际一致；01/02/05 答案 B/A/D 互不相同。`tags` 均为 4 个、`source="原创"`、`generatedAt="2027-01-01"`；JSON 为 UTF-8、无 BOM、LF、2 空格缩进、无制表符。
- 只读运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-english-complex-sentences,jext-english-cloze,jext-english-reading,jext-english-dialogue,jext-english-task-reading,jext-english-writing`：**PASS（0 error），warning 0**；覆盖 6/6 个知识点、30 题（single 17 / multi 6 / short 7；basic 6 / standard 18 / challenge 6），本点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。

## 修复与复核

无需修复（本点 0 issue，无需写手修改）。复核方式：对当前 `bank/points/jext-english-task-reading.json` 与对应元数据逐题对照，并只读运行上述校验；2027-01-01 结果 PASS（0 error，0 warning），本记录与当前文件内容一致。验证者：jext-v1-english-b；复核日期：2027-01-01。
