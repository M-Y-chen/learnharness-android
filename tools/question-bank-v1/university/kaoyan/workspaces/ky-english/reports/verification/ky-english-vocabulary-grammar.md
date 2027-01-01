# 验证记录 · 词汇、长难句与语法（ky-english-vocabulary-grammar）

- 验证者：kw-medicine
- 日期：2027-01-01
- pointId：ky-english-vocabulary-grammar
- 验证文件：bank/points/ky-english-vocabulary-grammar.json
- 结论：通过（4/4 题 verified；无 issue）

说明：验证者未参与 ky-english 的写作。先仅阅读题干与选项（第 03 题仅读题干）独立作答并记录，再对照 answer、reference、explanation；英文材料、译文与评分要点均独立核对。本次只写入本验证记录，未修改任何 bank/points、points、taxonomy、其他工作区或 _shared 文件。

## 独立求解摘要

- `qb-v1-ky-english-vocabulary-grammar-01`：选 B。entertain 在此与 idea 搭配，意为“考虑、抱有（想法）”；后文 but concluded... 表明委员会只是短暂考虑，并非“招待”“娱乐”或“热情欢迎”。
- `qb-v1-ky-english-vocabulary-grammar-02`：选 D。句首 Only when 引导状语从句，主句发生部分倒装 did the researchers ... feel；主语 the researchers 后插入了 whose... 与 who... 两个定语从句；that the effect was real 为 announce 的宾语从句。去掉状语从句与插入语后，主句为 the researchers felt confident enough to announce that the effect was real。
- `qb-v1-ky-english-vocabulary-grammar-03`：主句主干为 its supporters point to evidence（主语 its supporters，谓语 point to，宾语 evidence）；While 引导让步状语从句（尽管/虽然），与主句构成批评者观点与支持者证据的让步/对比；evidence 后的 that 从句说明证据内容（同位语从句）。rather than 连接宾语从句中 it 的两个并列谓语 channels young people into narrow jobs 与 equips them with the broad education they need；where they trained 修饰 the regions，they 指 graduates。全句逻辑为让步/对比。独立译文：“尽管对新学徒制的批评者认为，该计划把年轻人引入狭窄的工作岗位，而不是让他们接受所需的广泛教育，但支持者指出，有证据表明，该计划的毕业生更有可能留在他们接受培训的地区就业。”
- `qb-v1-ky-english-vocabulary-grammar-04`：选 A、B。A 为省略 if 的过去虚拟条件句倒装（Had the committee known..., it would have postponed...）；B 中 not only... but also... 连接两个并列谓语 identifies 与 proposes；C 为悬垂分词（Being exhausted 的逻辑主语应为 travelers，而非 the hotel room）；D 主谓不一致（The number 为单数，谓语应为 has increased）。

## 对照结果

- `qb-v1-ky-english-vocabulary-grammar-01`：verified。answer 为 B，与独立答案一致；explanation 以“正确答案：B。”开头，准确说明 entertain 的“考虑”义，并逐项排除 A（招待）、C（使娱乐）、D（热情欢迎）的干扰；题干与选项无答案泄漏。
- `qb-v1-ky-english-vocabulary-grammar-02`：verified。answer 为 D，与独立答案一致；explanation 正确识别 Only when 状语从句、did the researchers ... feel 的部分倒装、whose/who 两个定语从句及 that 宾语从句；D 是去掉状语从句和插入定语从句后的主句（规范语序为 felt），为唯一正确项；A、B、C 分别被正确判为状语从句、定语从句、宾语从句。
- `qb-v1-ky-english-vocabulary-grammar-03`：verified。reference 的主干、While 功能、rather than 并列成分、where 修饰对象与逻辑关系均与独立求解一致；参考译文准确、通顺，覆盖“让步—批评者观点—rather than 对比—支持者证据—毕业生留在受训地区就业”的全部信息；评分要点采用 10 分制（第（1）问 2 分 + 第（2）问 3 分 + 第（3）问 5 分），分点明确，含漏译/误译扣分、部分分与等价译法（While、critics、channels...into、narrow jobs、broad education 等），可操作。全句 rather than equips 为并列谓语用法，语法可接受（正式文体亦可见 rather than equip/equipping 的变体），不构成歧义。
- `qb-v1-ky-english-vocabulary-grammar-04`：verified。answer 为 A、B，与独立答案一致；explanation 正确说明 A 的虚拟倒装、B 的 not only...but also... 并列谓语，并准确指出 C 悬垂分词、D 主谓不一致；多选正确项完整（2 项），无漏选或多选。

## 格式与范围检查

- 结构与字段：每点 4 题；01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge；单选答案 B、D（01/02 字母不同），多选答案 A、B；tags 均为 4 个，source 均为“原创”；解析、参考答案与评分要点使用中文，英文题干、材料与选项使用英文，符合工作区语言要求。
- 选项与答案：01、02、04 均为 A–D 四项、id 顺序正确、文本无重复、无“以上都对/都不对”等组合项；04 题干含“（多选）”，答案 2 个合法字母；单选答案各 1 个字母；选择题 reference 均为空字符串；解析均以“正确答案：X。”开头且与 answer 一致，并解释主要干扰项错因。
- 简答：03 的 options/answer 均为 []；reference 以“参考答案：”开头并含“评分要点：”；explanation 说明主要思路与常见错误。
- 禁止内容：未出现禁用公式定界符、lh-question、代码围栏、TODO/待补充、外部链接、图片、品牌、机构名或真实个人信息；无否定式题干。
- 范围与难度：01 考熟词僻义 entertain；02 考主句识别与倒装/从句；03 考长难句拆分、连接词逻辑与句子英译汉；04 考虚拟倒装、并列结构、悬垂分词、主谓一致，均属范围卡核心要点；未考 GRE/专八冷僻词、音标或孤立拼写；句子为原创、自包含，未发现与考研真题、教材或培训机构题目的可识别雷同；难度为考研基础至综合。
- 只读自检：JSON 可解析，题数、ID、kind/difficulty、选项、答案、解析前缀、reference、tags、source 与禁用内容检查全部通过。

## 修复与复核

无 issue，无需修复；4/4 题 verified。未修改任何题目或其他文件，无需复核修改。
