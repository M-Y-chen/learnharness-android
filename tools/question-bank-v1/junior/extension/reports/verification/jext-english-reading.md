# 验证记录 · 阅读理解（jext-english-reading）

- 验证者：jext-v1-english-b（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-english-reading`（分类：`jext-english` 英语；分类内序号 n=9）
- 题目：5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）
- 结论：**通过（5/5 题 verified，无 issue）**
- 问题清单：无

## 独立求解摘要

复核方法：先只读元数据、题干与选项（第 03 题只读题干与短文），独立写下答案与依据；全部盲解完成后再读取 `answer`、`reference`、`explanation` 逐题对照。以下为独立求解记录。

- `qb-v1-jext-english-reading-01`：独立答案 **A**。通知说明 Robot Day 本周六 9:00 a.m.–11:30 a.m. 举行，物理老师 Mr. Zhao 于 10:00 a.m. 作简短讲座，故选 A。B 是活动开始时间；C 把“周四前报名”误作讲座时间；D 是活动结束时间。
- `qb-v1-jext-english-reading-02`：独立答案 **B**。Ella 认真摘草莓、与 Mr. Hill 的妻子一起做果酱，尝到自己参与制作的果酱时笑了；回家路上迫不及待要告诉父母，并提议在家再做，说明她喜欢这次农场之行并愿意分享收获。A 文中无据；C 做果酱时 Mr. Hill 的妻子在场，Mr. Hill 教的是摘草莓；D 未提及其父母去过农场。
- `qb-v1-jext-english-reading-03`：独立答案：（1）**On the school roof.**（2）**Because they got more sunlight.**（3）**They plan to grow strawberries and invite younger students to join them.**（4）**Good results need time and patience.**（可补充：学生们每周浇水、除草、记录，直到秋天才收获。）依据分别为第一句、`grew better because they got more sunlight`、`This term, they plan to...` 及末句“good things take time”与前文数月劳动、秋天收获的呼应。
- `qb-v1-jext-english-reading-04`：独立答案 **ABD**。A 对应 `To cut down on plastic waste`；B 对应售价 15 元及自带杯减 0.5 元；C 偷换数字：前三周卖出 400 个杯子，3,000 是食堂少用的塑料杯数量；D 对应 `plans to share their experience with other schools next term`。
- `qb-v1-jext-english-reading-05`：独立答案 **C**。全文围绕 Ms. Green 让同学们整理“错题本”，重点写“我”借错题本发现反复犯的错误、放慢检查并做对题目，最终不再害怕犯错；C 准确概括内容。A 范围过大；B 与“没有多留作业、而是让我们考前看错题本”不符；D 只是部分同学最初的想法，不是主旨。

## 对照结果

- `qb-v1-jext-english-reading-01`：**verified**。`answer=["A"]`，与独立答案一致。通知明确 Mr. Zhao 的讲座在 10:00 a.m.，B（9:00 开始）、D（11:30 结束）与 C（周四报名截止）均被原文排除，A 唯一；解析逐项对应原文时间，与答案一致；`single/basic` 考应用文时间细节定位，属 keyPoint 1，难度匹配。
- `qb-v1-jext-english-reading-02`：**verified**。`answer=["B"]`，与独立答案一致。Ella 的微笑、想告诉父母并在家再做果酱，支持“喜欢这次旅行并想分享所学”；A 无据，C 人物错位，D 无据。解析准确指出做果酱的是 Mr. Hill 的妻子，与原文一致；`single/standard` 考推理判断，属 keyPoint 3，难度合适。
- `qb-v1-jext-english-reading-03`：**verified**。`reference` 四小题均与独立答案一致：（1）地点、（2）原因 `more sunlight`、（3）两要点 `grow strawberries` + `invite younger students`、（4）好结果需要时间与耐心。评分要点 4 分、每小题 1 分，（3）缺一要点扣 0.5 分，（4）接受意思等价的英文表达，并说明只照抄原句而不解释应酌情扣分，可操作。解析定位准确，对第（4）题结合数月劳动与秋天收获说明，不要求字面翻译；`short/standard` 覆盖细节、原因、计划与句意推断，属 keyPoints 1、3、5，语篇自足。
- `qb-v1-jext-english-reading-04`：**verified**。`answer=["A","B","D"]`，与独立答案一致，题干标注“（多选）”；A、B、D 均能在原文逐句对应，C 是数字偷换，三项正确项完整、无多选争议。解析逐项核对并点明 400 与 3,000 的区别，与答案一致；`multi/standard` 属 keyPoints 1、5。
- `qb-v1-jext-english-reading-05`：**verified**。`answer=["C"]`，与独立答案一致。全文以错题本带来学习方式和心态变化为主线，C 概括准确；A 过度扩大，B 误读“多留作业”，D 以偏概全且与文末态度相反。解析逐项排除，与答案一致；`single/challenge` 需综合全文、辨析标题范围，属 keyPoints 2、5，挑战难度恰当。

### 核对说明（不构成 issue）

- 第 02 题 B 的 “wanted to share what she learned” 有文本支撑：她参与了摘草莓和做果酱，并在回家路上主动想告诉父母、提议在家再做；这不是脱离文本的主观推断。
- 第 03 题第（4）问的参考答案给出“需要时间与耐心”，并补以“学生劳动数月才有收获”的语境解释；若学生只把 “good things take time” 照抄或只作字面直译，评分要点明确要求酌情扣分，标准清晰。第（3）问的两个并列要点均已写入参考答案，部分给分规则明确。
- 第 04 题 B 的 “pay 0.5 yuan less” 是对 `give a 0.5-yuan discount to anyone who brought the reusable cup` 的同义转述，金额与对象一致，不构成偷换概念。

### 阅读材料原创性与自洽性核对（不构成 issue）

- 01 通知、02 农场记叙、03 屋顶花园记叙、04 “One Less Cup” 说明文、05 “错题本” 记叙均为自拟原创文本；人物、学校为泛称（Hill Farm、Sunshine Middle School、Li Hua、Wang Mei 等），无真实学校、品牌、人物隐私或网址，无图片、地图、图表附件。
- 内部事实自洽：01 活动 9:00–11:30、讲座 10:00、报名截止周四，时间关系一致；02 Mr. Hill 教摘草莓、其妻带做果酱，Ella 参与制作并想告知父母，情节连贯；03 屋顶与教室对照、阳光差异、30 公斤蔬菜、下学期种草莓并邀请低年级，前后一致；04 三周卖出 400 个杯子、15 元售价、0.5 元折扣、食堂少用 3,000 个塑料杯、款项捐给动物收容所，数据互不冲突；05 错题本要求、同一错误犯三次、考前复习后做对，学习过程合理。全部答案可由文本推出，不需外部常识。
- 语言为规范自然的初中英语，语气中性，无文化刻板印象；避免项中的图片依赖、生僻词、真实品牌/隐私、争议话题均未出现。

## 元数据核对

- **标识与字段**：`taxonomy/points/jext-english-reading.json` 的 `id`、`categoryId=jext-english`、`title=阅读理解` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 6 个（阅读理解、阅读、细节理解、推理判断、主旨大意、词义猜测），在 2–6 个范围内；`keyPoints` 5 条；`v1Links=[]`；`summary/scope/avoid` 齐全，无 TODO、待补充、外链、图片或占位内容。
- **scope 与题组**：`scope` 覆盖记叙文、说明文、应用文（通知、书信、报道等）的事实细节、主旨与标题、词义/句意/隐含信息推断、作者观点与写作目的、篇章结构/指代/逻辑、选项辨析。题组对应：01 通知细节；02 记叙文推断；03 记叙文细节 + 句意（阅读表达）；04 说明文细节多选与数字辨析；05 记叙文主旨标题。全部在 scope 内；03 虽为简答，但只要求直接定位与句意解释，未涉及表格/信息卡转换或词数限制，归属阅读理解而非任务型阅读合理。
- **keyPoints 覆盖**：第 1 条（01、03、04）；第 2 条（05）；第 3 条（02、03④）；第 4 条（03、05 的上下文理解）；第 5 条（02、04、05 的选项核对与排除）。无覆盖缺口。
- **avoid 核对**：不依赖图片、地图、图表附件或外部常识；文本生词量适中、句式不过分复杂；无真实品牌、真实人物隐私或争议性评价；无文化背景依赖。`level=basic` 与以基础细节、推断为主的题组相称，05 的标题题为挑战提升。

## 格式、规则与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`，符合基线；ID 为 `qb-v1-jext-english-reading-01` 至 `-05`。
- 选择题均为 A–D 四个互异选项、单选答案 1 项；04 题干含“（多选）”，答案 3 项且按字母序；无“以上都对/都不对”等组合项。03 为 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀与答案一致：01“正确答案：A。”、02“正确答案：B。”、04“正确答案：ABD。”、05“正确答案：C。”，均说明正确理由并解释主要干扰项；题面无答案泄露、禁用词、外链、图片、品牌或真实隐私。
- 答案分布按分类内序号 n=9 核对：01 应为 A、02 应为 B、04 应为 ABD、05 应为 C，实际一致；01/02/05 答案 A/B/C 互不相同。`tags` 均为 4 个、`source="原创"`、`generatedAt="2027-01-01"`；JSON 为 UTF-8、无 BOM、LF、2 空格缩进、无制表符。
- 只读运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-english-complex-sentences,jext-english-cloze,jext-english-reading,jext-english-dialogue,jext-english-task-reading,jext-english-writing`：**PASS（0 error），warning 0**；覆盖 6/6 个知识点、30 题（single 17 / multi 6 / short 7；basic 6 / standard 18 / challenge 6），本点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。

## 修复与复核

无需修复（本点 0 issue，无需写手修改）。复核方式：对当前 `bank/points/jext-english-reading.json` 与对应元数据逐题对照，并只读运行上述校验；2027-01-01 结果 PASS（0 error，0 warning），本记录与当前文件内容一致。验证者：jext-v1-english-b；复核日期：2027-01-01。
