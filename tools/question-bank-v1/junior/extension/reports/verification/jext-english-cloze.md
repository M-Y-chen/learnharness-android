# 验证记录 · 完形填空（jext-english-cloze）

- 验证者：jext-v1-english-b（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-english-cloze`（分类：`jext-english` 英语；分类内序号 n=8）
- 题目：5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）
- 结论：**通过（5/5 题 verified，无 issue）**
- 问题清单：无

## 独立求解摘要

复核方法：先只读元数据、题干与选项（第 03 题只读题干与方框），独立写下答案与依据；全部盲解完成后再读取 `answer`、`reference`、`explanation` 逐题对照。以下为独立求解记录。

- `qb-v1-jext-english-cloze-01`：独立答案 **D（relaxed）**。前文“担心没人跟自己说话”，Lily 主动微笑、招呼“我”同坐，`Her warm words` 使紧张缓解，故感到放松；`lonely` 与热情接待相反，`angry`、`bored` 均无依据。
- `qb-v1-jext-english-cloze-02`：独立答案 **C（happier）**。Mike 把钱包交到警察局，失主次日来道谢；`but` 引出转折——没得到钱，但做了诚实的事，内心比以往更快乐。`poorer` 与“没得到钱”同向，不能与 `but` 构成合理转折；`busier`、`quieter` 无依据。
- `qb-v1-jext-english-cloze-03`：独立答案：（1）**encouragement**（With her 后接名词）；（2）**first**（the first prize，序数词）；（3）**proud**（be proud of）；（4）**thanks**（thanks to 固定短语，用复数）；（5）**successful**（修饰 experience 用形容词）。多余词为 **forget**。每词只用一次，五空均需变形成正确形式。
- `qb-v1-jext-english-cloze-04`：独立答案 **BD**。义卖中“我”站柜台三小时、腿酸嗓哑，`However` 引出积极结果——为儿童医院筹到 2,000 元，此时既自豪（proud）又满足（satisfied），两词均符合语境与 `felt + adj.` 结构；`bored` 与义卖意义及积极结果矛盾，`nervous` 没有文本依据。
- `qb-v1-jext-english-cloze-05`：独立答案 **B（chance）**。Ryan 平时安静、少有人注意，合作做海报时展现出绘画才能，海报成为全班最佳，他感谢“我”给了他一个展示能力的机会；`give sb. a chance to do sth.` 搭配与语境吻合，`lesson`、`reason`、`promise` 均不能与 `to show what I can do` 构成此处合理的语义。

## 对照结果

- `qb-v1-jext-english-cloze-01`：**verified**。`answer=["D"]`，与独立答案一致。`warm words` 与“担心没人说话”的反差指向 relaxed，其余三项均与热情接待相悖或无依据，答案唯一；解析逐项说明错因，与答案一致；`single/basic` 考记叙文语境中的形容词辨析，属 keyPoints 2、3，难度匹配。
- `qb-v1-jext-english-cloze-02`：**verified**。`answer=["C"]`，与独立答案一致。`but` 转折、失主道谢与“没得到钱”共同指向 happier，poorer/busier/quieter 均不成立；解析抓住 `but` 的转折方向并排除干扰项，与答案一致；`single/standard` 需整合事件、转折与情感，属 keyPoints 2、3。
- `qb-v1-jext-english-cloze-03`：**verified**。`reference` 五空与独立答案逐项一致：encouragement、first、proud、thanks、successful；五空分别由 With her、the ... prize、be ... of、... to、修饰 experience 唯一确定词性与词形，多余词 forget 不占空。评分要点 5 分、每空 1 分，明确词形或拼写错误不得分，并逐空说明依据，可操作。解析与答案一致，指出把 encourage 直接填入、把 thank 写成 thank to 等易错点；`short/standard` 考选词填空与词形转换，属 keyPoints 4、5。
- `qb-v1-jext-english-cloze-04`：**verified**。`answer=["B","D"]`，与独立答案一致，题干明确“（多选）”；proud、satisfied 均成立，bored、nervous 均不成立，两项正确项完整；解析与答案一致，说明两词均可并排除 A、C；`multi/standard` 属 keyPoints 2、3。边界点评估见下节。
- `qb-v1-jext-english-cloze-05`：**verified**。`answer=["B"]`，与独立答案一致。`chance` 与 `give me a ... to show what I can do` 及“被发现绘画才能”的语境唯一匹配，其余三项搭配与语义不通；解析逐项解释，与答案一致；`single/challenge` 需跨全文理解人物变化与感谢缘由，属 keyPoints 1、3、5，故事自足、连贯，难度合适。

### 边界点独立评估（写手提示：第 04 题“多选变体”，不构成 issue）

- **契约依据**：指南 4.1 要求每个知识点 `04` 都是 `multi/standard`，且题干明确“（多选）”、4 个选项、2–3 个正确项；完形点若把 04 写成单选会违反强制题型。因此写手把 04 设计为“一个空格 + 选出所有可填选项”的多选变体，考查点仍是依据上下文推断情感形容词，归属完形填空。
- **题干与选项**：题干写明“选出可以填入空白处的所有正确选项（多选）”，选项为 A–D 四项，正确项 2 个（B、D），符合 multi 的结构要求；学生被明确告知是多选，不存在“按单选作答却多解”的误导。
- **唯一性与完整性**：语境为站柜台三小时、腿酸嗓哑，但为儿童医院筹到 2,000 元；`However` 后是积极结果，proud 与 satisfied 都表示积极情感，`felt proud/satisfied` 搭配自然；bored 与义卖意义及积极结果矛盾，nervous 无法由“疲惫”或“筹款结果”推出。没有第三个选项可成立，BD 完整，无答案不唯一问题。
- **是否偏离题型**：该空依然考“依据上下文情感线索辨析形容词”，属于完形核心能力；多选只是作答形式随 04 强制类型调整，整点其余 4 题仍为标准完形/选词填空，未整体偏离。若在“传统完形只取最佳单项”的框架下看，多选形式非典型，但在本扩展包题型契约下这是必要且透明的适配，不造成歧义或超纲。结论：合理，verified。

### 核对说明（不构成 issue）

- 第 03 题多余词 forget 恰好在末句 `I will never forget this ______ experience.` 中以原形出现；学生可据此较快识别多余词，稍降低“找多余词”的干扰度，但不占用空格、不影响每词限用一次与五空答案唯一性，解析也如实说明。该设计可接受。
- 材料原创性与自洽：01–05 的五段短文（含 03 的选词短文）均为自拟校园/家庭生活故事，无真实学校、品牌、人物、网址或外部图片；时间、人物与数据前后一致（如 04 的“三小时、2,000 元”，03 的“得奖—同学自豪—感谢老师—难忘经历”链条）。所有空格答案均可由短文信息推出，不需外部背景知识。

## 元数据核对

- **标识与字段**：`taxonomy/points/jext-english-cloze.json` 的 `id`、`categoryId=jext-english`、`title=完形填空` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 5 个（完形填空、完形、短文填空、选词填空、语境填空），在 2–6 个范围内；`keyPoints` 5 条；`v1Links=[]`；`summary/scope/avoid` 齐全，无 TODO、待补充、外链、图片或占位内容。
- **scope 与题组**：`scope` 覆盖记叙文/说明文短文中的上下文推断、复现与逻辑线索、动词/名词/形容词/副词/连词辨析、固定搭配，以及选词填空中按句子成分改变词形（名词单复数、动词时态、形容词、副词、数词等）。题组对应：01、02、04、05 为语境完形（形容词比较级/名词辨析，均属上下文推断），03 为选词填空与词形转换；全部在 scope 内。
- **keyPoints 覆盖**：第 1 条（01、05 通读与人物变化）；第 2 条（02 的 `but`、04 的 `However`）；第 3 条（01、02、04、05 的语境词义与情感色彩）；第 4 条（03 的词性判断与词形变化）；第 5 条（03、04 的代入与唯一性检查）。无覆盖缺口。
- **avoid 核对**：未考生僻词或专业术语；encouragement、successful、satisfied、chance 等均在初中常见词/构词范围内；无图片、附件或外部背景依赖；所有空格答案唯一；短文长度与生词量适中。元数据无明显错误或与题组冲突之处。

## 格式、规则与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`，符合基线；ID 为 `qb-v1-jext-english-cloze-01` 至 `-05`。
- 选择题均为 A–D 四个互异选项、单选答案 1 项；04 题干含“（多选）”，答案 2 项且按字母序；无“以上都对/都不对”等组合项。03 为 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀与答案一致：01“正确答案：D。”、02“正确答案：C。”、04“正确答案：BD。”、05“正确答案：B。”，均说明正确理由并解释主要干扰项；题面无答案泄露、禁用词、外链、图片、品牌或真实隐私。
- 答案分布按分类内序号 n=8 核对：01 应为 D、02 应为 C、04 应为 BD、05 应为 B，实际一致；01/02/05 答案 D/C/B 互不相同。`tags` 均为 4 个、`source="原创"`、`generatedAt="2027-01-01"`；JSON 为 UTF-8、无 BOM、LF、2 空格缩进、无制表符。
- 只读运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-english-complex-sentences,jext-english-cloze,jext-english-reading,jext-english-dialogue,jext-english-task-reading,jext-english-writing`：**PASS（0 error），warning 0**；覆盖 6/6 个知识点、30 题（single 17 / multi 6 / short 7；basic 6 / standard 18 / challenge 6），本点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。

## 修复与复核

无需修复（本点 0 issue，无需写手修改）。复核方式：对当前 `bank/points/jext-english-cloze.json` 与对应元数据逐题对照，并只读运行上述校验；2027-01-01 结果 PASS（0 error，0 warning），本记录与当前文件内容一致。验证者：jext-v1-english-b；复核日期：2027-01-01。
