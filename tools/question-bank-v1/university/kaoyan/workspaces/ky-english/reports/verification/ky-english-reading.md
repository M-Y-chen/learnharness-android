# 验证记录 · 阅读理解与语篇逻辑（ky-english-reading）

- 验证者：kw-medicine
- 日期：2027-01-01
- pointId：ky-english-reading
- 验证文件：bank/points/ky-english-reading.json
- 结论：通过（4/4 题 verified；无 issue）

说明：验证者未参与 ky-english 的写作。先仅阅读题干与选项（第 03 题仅读题干及 A–G 选项）独立作答并记录，再对照 answer、reference、explanation；四篇英文材料、选项与语篇衔接均独立核对。本次只写入本验证记录，未修改任何题目或其他文件。

## 独立求解摘要

- `qb-v1-ky-english-reading-01`：选 A。第一段写明访客“bring a broken object, sit down with a volunteer, and try to mend it together”，A 为同义转述。B 与“和志愿者一起动手修”矛盾；C 与“Nothing is sold here”直接矛盾；D 文中无据，文章讲的是修理延长物品寿命，不是把电子垃圾送厂回收。
- `qb-v1-ky-english-reading-02`：选 C。作者先承认人们对四天工作制的热情“可以理解”，随后指出试验多为自愿参加、规模较小且事先重组了会议与文书，成效未必全来自缩短工时；末段明确说“None of this means the four-day week is a fantasy”，并指出能否持久取决于雇主是否愿意认真审视工作本身能否重做，属于“有保留地支持”。A“完全否定”、B“完全热情”、D“完全中立”均与全文评价性立场不符。
- `qb-v1-ky-english-reading-03`：独立答案为（1）F（2）A（3）C（4）G（5）D；不用的两项是 B、E。线索：第 1 空前的“remember neither the argument nor where they found it”需要一个概括问题的句子，F 的“The problem... in other words”承接，且“one's own”与后文“in their own words”“one's own thinking”呼应；第 2 空处在“收集—比较—写作”的步骤链中，A 的“copied, classified and rearranged”复现前句动作，“Only then”把它与后句“compose arguments”锁定；第 3 空前的 objection 与空后的“After all”需要“回应+解释”，C 以“Yet a search engine...”回应，并由后句解释“searching a phrase works only if you remember the phrase”；第 4 空前的“unread excerpts / unopened letters”与空后的“Reviewing a page now and then...”之间，G 的“Its value depends on what is done with it afterwards”搭桥；第 5 空位于末段开头，D 的“In the end”和“nostalgia”收束全文，并与后句“not to abandon digital tools”呼应。
- `qb-v1-ky-english-reading-04`：选 A、C、D。A 由第一段末“一个研究团队也许只能调查少数地点，而志愿者能覆盖数百个地点，并且年复一年回到同一地点”支持；C 由第二段“early projects did produce errors that took months to spot”支持；D 由第三段末“explaining their methods to newcomers has made their own questions sharper”支持；B 与末段“None of this means that professional expertise has become unnecessary”直接矛盾，属于过度推断。

## 对照结果

- `qb-v1-ky-english-reading-01`：verified。answer 为 A，与独立答案一致；explanation 准确引用第一段“bring a broken object...mend it together”并逐项说明 B（与“一起修”及“离开时发现自己也能动手”相悖）、C（与“Nothing is sold here”矛盾）、D（无中生有）的错因；四个选项中只有 A 得到原文支持。
- `qb-v1-ky-english-reading-02`：verified。answer 为 C，与独立答案一致；explanation 准确抓住“热情可以理解—证据需细看—并非幻想—取决于是否重组工作”的态度链；C 的“cautiously supportive”概括准确；A、B、D 均因绝对化或与原文评价性语言不符而错误，作者态度明确，无模棱两可。
- `qb-v1-ky-english-reading-03`：verified。reference 的答案序列 F、A、C、G、D 与独立答案完全一致，未用项 B、E 亦一致。逐空唯一性核对：第 1 空只有 F 能概括前句的“记不住”问题并引出 commonplace book，B 的“the trend”与“libraries”此前无着落，D 的“In the end/nostalgia”不适合段首，E 的“published their notebooks”与前后不衔接；第 2 空只有 A 能承接“gather...under headings and compare”，并满足后句“Only then”的先整理后写作顺序，E 的现在完成时与“发表笔记”不能构成写作前提；第 3 空只有 C 直接回应“search engine”的反对意见并由“After all”解释，G 的“Its value”不能指代 search engine，也不能承接“After all”；第 4 空只有 G 以“Its value...afterwards”承接“未读摘录/未拆信件”并引出“Reviewing...”；第 5 空只有 D 以“In the end”作结论并与“digital tools”对照，B、E 均不能收束全文。B、E 两项在五空中均无法形成连贯逻辑，答案唯一。评分要点为每空 1 分、共 5 分，答对几空得几分，错选/多选该空不得分，并说明以指代、复现词和逻辑标记为依据，操作明确；不存在同义改写式等价答案。
- `qb-v1-ky-english-reading-04`：verified。answer 为 A、C、D，与独立答案一致；explanation 逐项对应第一段末、第二段“took months to spot”、第三段末“made their own questions sharper”，并准确指出 B 与末段“professional expertise has become unnecessary”相矛盾；多选正确项完整（3 项），无漏选或多选。

## 格式与范围检查

- 结构与字段：每点 4 题；01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge；单选答案 A、C（01/02 字母不同），03 七选五答案 F-A-C-G-D，04 多选 A、C、D；tags 分别为 3、3、4、4 个，source 均为“原创”；解析与参考答案使用中文。
- 选项与答案：01、02、04 均为 A–D 四项、id 顺序正确、文本无重复、无组合项；04 题干含“（多选）”、答案 3 个合法字母；01、02 单选答案各 1 个字母；03 为 short，options/answer 均为 []，A–G 选项置于题干内并在 reference 给出答案序列与评分要点；选择题 reference 均为空；解析均以“正确答案：X。”开头且与 answer 一致，并解释主要干扰项错因。
- 英文材料原创性与自包含：四篇短文分别围绕 repair café、four-day week、commonplace book、citizen science，均以普通读者可理解的方式在文内交代背景、例证与观点，不依赖外部图片、数据或背景知识；行文风格、结构与措辞未见与历年考研真题、教材或培训机构题目的可识别雷同，判断为原创。全文无外部链接、图片、品牌、真实人名或机构名（文中未出现具体机构、地名和受访者全名）。
- 阅读文章词数（仅正文，不含题干与选项）：R-01 约 203 词、R-02 约 227 词、R-03 约 282 词、R-04 约 244 词，均在范围卡“以 150–300 词为宜”之内；阅读材料纯文字、不依赖图片；R-03 未用项 B、E 与正确项区分清楚。
- 难度：01 细节理解（标准）、02 作者态度（挑战）、03 七选五语篇衔接（挑战）、04 多选细节与推断（挑战），符合考研英语一/二基础至综合水平；未考依赖外部背景的 Passage。
- 禁止内容：未出现禁用公式定界符、lh-question、代码围栏、TODO/待补充、外部链接或图片；无否定式题干。只读自检：JSON 可解析，字段、题数、ID、选项、答案、reference、解析前缀、tags、source 与禁用内容检查全部通过。
- 非阻断性文字观察（不影响理解、答案与评分，不要求修改，不列为 issue）：R-02 末段“the fifth day of rest”结合“four longer days”可理解为“第五天成了休息日”，若改为“the extra day off”或“the fifth day, now a rest day,”会更直白；R-04 首句“recording the first leaves of trees”若改为“recording the first leaves on trees”或“recording when trees first come into leaf”会更自然。两处现表达均可理解，未造成歧义，未影响任何题目答案。

## 修复与复核

无 issue，无需修复；4/4 题 verified。未修改任何题目或其他文件，无需复核修改。
