# 验证记录 · 字音字形与书写规范（jext-chinese-pronunciation）

- 验证者：jext-v1-chinese-a
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-chinese-pronunciation.json`、`bank/points/jext-chinese-pronunciation.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立写下答案与依据；完成后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布、原创性与范围。初检后原作者修订了第 01 题 A 项及解析，本记录已按修订后的当前文件复核更新。验证期间仅写入本验证记录，未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **A**。A 项：粗犷（guǎng，指“犷”）、莅临（lì，指“莅”）、拮（jié）据（指“拮”；“据”读 jū）、箴言（zhēn，指“箴”），四字注音均正确。B 项“狡黠”的“黠”应读 xiá（非 xié）、“恪守”的“恪”应读 kè（非 gè）；C 项“潜移默化”的“潜”应读 qián（非 qiǎn）、“锐不可当”的“当”应读 dāng（非 dǎng）、“戛然而止”的“戛”应读 jiá（非 gá）；D 项“颔首”的“颔”应读 hàn（非 hán）、“风雪载途”的“载”应读 zài（非 zǎi）。仅 A 项全对。
- **02（single/standard）**：独立答案 **B**。A 项“有条不絮”应为“有条不紊”；C 项“契而不舍”应为“锲而不舍”；D 项“再接再励”应为“再接再厉”；B 项“数据准确，论证严谨”“与会专家”“一致好评”均书写规范，无错别字。
- **03（short/standard）**：独立要点：（1）三处错别字为“领阅”应作“领略”、“心无旁鹜”应作“心无旁骛”、“持之以衡”应作“持之以恒”。（2）“骛”下部是“马”，本义与马奔跑有关，引申为“追求”，“心无旁骛”指心思专注、没有别的追求；“鹜”下部是“鸟”，指鸭子，“趋之若鹜”比喻许多人争着去追逐（多含贬义）。（3）如：用规范简化字，不写繁体字、异体字和不规范简化字；笔画清楚、不连笔草写；间架结构匀称、字的大小一致；行列整齐、修改使用规范符号、保持卷面整洁。答出两条具体做法即可。
- **04（multi/standard）**：独立答案 **AB**。A 正确：“犷”读 guǎng 不读 kuàng，“恪”读 kè 不读 gè。B 正确：“迫不及待”不能写作“迫不急待”，“一筹莫展”不能写作“一愁莫展”。C 错误：“锐不可当”的“当”应读 dāng（意为“抵挡”），不是 dàng；后半句“风雪载途”的“载”读 zài、意为“充满”正确，但选项整体错误。D 错误：“气冲斗牛”的“斗”读 dǒu，指星宿；“忍俊不禁”的“禁”读 jīn，意为“忍住、抑制”，不是 jìn、不是“禁止”。
- **05（single/challenge）**：独立答案 **C**。①“悄然而逝”的“悄”应读 qiǎo（“悄然”读 qiǎo rán，非 qiāo）；②“欢呼雀跃”的“跃”读 yuè；③“心无旁鹜”应改为“心无旁骛”，“骛”下部是“马”，本义与马奔跑有关；④“再接再励”应改为“再接再厉”。A、D 均错在把“悄”注为 qiāo；B 错在认为“鹜”有“追求”之意、“心无旁鹜”无错别字；C 的修改与说明全部正确。

## 对照结果

### 01 · `qb-v1-jext-chinese-pronunciation-01`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案一致；`explanation` 以“正确答案：A。”开头，与 `answer` 一致。
- 唯一性与干扰项：A 项四处注音分别对应“犷 guǎng、莅 lì、拮 jié、箴 zhēn”（修订后“拮（jié）据”已直接把注音标在“拮”后），均正确；B、C、D 各有 2–3 处确错（见上），排除后仅 A 正确，单选唯一。
- 解析核对：解析对 B、C、D 的错因（黠 xiá、恪 kè、潜 qián、当 dāng、戛 jiá、颔 hàn、载 zài）逐一说明，读音准确；对 A 项明确写“‘拮’读 jié（‘拮据’读 jié jū）”，与选项“拮（jié）据”的注音位置一一对应，释义与读音均准确；解析与答案一致。
- 难度与范围：basic，直接辨读多音字、形近字与成语易错字；所列词语均属教材或初中常用词语，未见生僻字、异体字、方言读音或争议异读；对应 keyPoint 1。

### 02 · `qb-v1-jext-chinese-pronunciation-02`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案一致；解析以“正确答案：B。”开头。
- 唯一性与干扰项：A“有条不絮”应作“有条不紊”；C“契而不舍”应作“锲而不舍”；D“再接再励”应作“再接再厉”；B 项各词书写均规范，唯一正确。
- 解析核对：“紊”意为纷乱、“锲”意为雕刻、“厉”有磨快、奋勉之意，字形与字义对应准确；B 项“与会专家”“孜孜不倦”“气馁”等均无误，解析与答案一致。
- 难度与范围：standard，在句子语境中辨析同音字、形近字；四个成语均属常见易错字形，对应 keyPoints 2、3。

### 03 · `qb-v1-jext-chinese-pronunciation-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，三处错别字“领阅→领略”“心无旁鹜→心无旁骛”“持之以衡→持之以恒”与独立答案一致；宣传稿中“书籍像一盏灯”“积跬步以至千里”“沉淀思想、涵养品格”等均书写正确，确为三处。
- 评分要点核对：（1）三处找对并改对得 3 分（每处 1 分），只找未改不得分；（2）从形旁（马/鸟）和意义（追求/鸭子）两方面辨析得 2 分，只指出不同不得分，意思对即可；（3）写出两条具体可行的书写或卷面要求得 1 分；合计 6 分，分点清晰、可操作，并接受等价表述。
- 解析核对：“骛”下部为“马”、本义与奔跑有关、引申为“追求”，“鹜”下部为“鸟”、指鸭子，“趋之若鹜”含贬义，均与工具书义项一致；“持之以恒”“领略”的易错点提示与参考答案对应，未引入题外知识。
- 难度与范围：standard，错别字识别、形近字形义辨析、书写规范三项综合；材料为原创“校园读书节”宣传稿，对应 keyPoints 2、3、4。

### 04 · `qb-v1-jext-chinese-pronunciation-04`

- 结论：**verified**
- 答案一致：`answer=["A","B"]`，与独立答案 AB 一致；解析以“正确答案：AB。”开头。
- 完整性与干扰项：A、B 均正确；C 把“锐不可当”的“当”误读为 dàng（应为 dāng），故整项错误；D 把“气冲斗牛”的“斗”误读为 dòu（应为 dǒu，星宿名），把“忍俊不禁”的“禁”误解为“禁止”（应为 jīn，忍住、抑制），故整项错误。正确项未漏选、未多选。
- 解析核对：解析准确说明 C 中“当”应读 dāng、意为“抵挡”，D 中“斗”读 dǒu、指星宿，“禁”读 jīn、意为“忍住、抑制”；对 B“迫不及待”“一筹莫展”的规范写法说明正确，与答案一致。
- 难度与范围：standard，字音、字形、字义综合判断；涉及“气冲斗牛”“忍俊不禁”“风雪载途”等初中常见成语，对应 keyPoints 1、2、3。

### 05 · `qb-v1-jext-chinese-pronunciation-05`

- 结论：**verified**
- 答案一致：`answer=["C"]`，与独立答案一致；解析以“正确答案：C。”开头。
- 唯一性与干扰项：A 把“悄”误注为 qiāo；B 认为“心无旁鹜”无错别字、且把“鹜”误解为“追求”；D 把“悄”误注为 qiāo，且称“全文没有其他错别字”（实际还有“再接再励”）；C 正确指出“心无旁鹜→心无旁骛”（“骛”从马，本义与马奔跑有关）和“再接再励→再接再厉”。仅 C 全对。
- 解析核对：“悄然”的“悄”读 qiǎo、“跃”读 yuè、“骛”从马、“厉”有奋勉努力之意，均准确；“悄然而逝”“欢呼雀跃”书写无误，解析与答案一致。
- 难度与范围：challenge，在纪念册卷首语情境中综合辨音、辨形、辨义并判断审稿意见；对应 keyPoints 1–4；“悄然”读 qiǎo 属初中易错多音字，非偏僻异读。

## 初检建议与修订落实（2027-01-01）

- 初检时，`qb-v1-jext-chinese-pronunciation-01` 的 A 项原为“拮据（jié）”。按“括号内注音对应所考字”的常规读法，可判 A 正确，但注音对象不够显豁；当时提出可选编辑建议：改为“拮（jié）据”或“拮据（jié jū）”，并在解析中直接说明“拮”读 jié、“据”读 jū。
- 原作者已按建议修订：A 项现为“粗犷（guǎng）　莅临（lì）　拮（jié）据　箴言（zhēn）”，解析现为“A项中‘犷’读guǎng，‘莅’读lì，‘拮’读jié（‘拮据’读jié jū），‘箴’读zhēn，均正确”；其余选项、答案与解析未变。
- 复核确认：修订后注音对象明确，选项与解析一一对应；B、C、D 均仍有 2–3 处明确错误，A 仍为唯一正确项；未引入新错字、错音或格式问题。原编辑建议已落实并关闭，不再保留为待办。

## 元数据核对

- **标识与计划**：`id=jext-chinese-pronunciation`、`categoryId=jext-chinese`、`title=字音字形与书写规范` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 5 个（字音、字形、错别字、书写规范、多音字），在 2–6 个范围内；`v1Links=[]` 合理；`summary` 准确；`keyPoints` 4 条（4–6 条范围内）；无 TODO、待补充、外部链接、图片或占位内容。本次修订未改动本点元数据，复核仍一致。
- **scope/keyPoints/avoid**：`scope` 覆盖多音字、形近字及成语易错字读音，同音字、形近字辨析与错别字修改，形旁与字义辨析，书写规范（笔画、结构、规范简化字、卷面整洁）；`avoid` 排除生僻字、异体字、方言读音、争议异读，以及书法风格、图片判断和“书写美观”等主观判断。题组中 01、04、05 考字音，02、03、05 考字形，03（2）考形旁辨义，03（3）考书写规范，**全部落在 scope 内**，未与 avoid 冲突；keyPoints 1–4 均有对应题。
- **范围边界**：所采用的字音均为规范词典/教材常见读音，未涉及生僻字、异体字、方言音或争议异读，无超纲内容。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`，符合指南第 4.1 节。
- **答案分布**：本点为语文分类第 1 个知识点。按指南第 5 节公式：01 应为 A、02 应为 B、04 应为 AB、05 应为 C；实际答案分别为 A、B、AB、C，全部一致；01、02、05 答案字母互不相同（A/B/C）；多选答案按字母顺序。
- **选项与标注**：01、02、05 均有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、2 个正确项；无“以上都对/都不对”等组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：AB。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–4 个；题 ID 为 `qb-v1-jext-chinese-pronunciation-01` 至 `-05`；顶层 `schemaVersion/bankVersion/stageId/categoryId/categoryTitle/pointId/topic/generatedAt` 与计划一致；JSON 合法、UTF-8、LF、无 BOM、无制表符、2 空格缩进；无 TODO、占位符、外链、图片、代码围栏或禁用组合项；`$` 定界符 0 处，无转义问题。
- **只读校验**：首轮运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-chinese-pronunciation,jext-chinese-vocabulary,jext-chinese-sentence,jext-chinese-punctuation-rhetoric,jext-chinese-literary-culture,jext-chinese-classics-recitation`，结果 **PASS（0 error，0 warning）**，覆盖 6/6 个知识点、30 题（single 18 / multi 6 / short 6；basic 6 / standard 18 / challenge 6）；本点 5 题全部计入。修订复核运行 `--only=jext-chinese-pronunciation,jext-chinese-vocabulary`，结果 **PASS（0 error，0 warning）**，覆盖 2/2 个知识点、10 题（single 6 / multi 2 / short 2；basic 2 / standard 6 / challenge 2）。

## 修订与复核

原作者已按初检建议完成第 01 题 A 项与解析的修订，复核通过，**无需修复**（原建议已落实，当前无待修项）。5/5 题 verified，无 issue；原注音对象不显豁的问题已消除。修订后重新读取 `bank/points/jext-chinese-pronunciation.json` 与 `taxonomy/points/jext-chinese-pronunciation.json`，复核第 01 题及全套 5 题、元数据与答案分布；重新运行只读校验 `--only=jext-chinese-pronunciation,jext-chinese-vocabulary`，结果 **PASS（0 error，0 warning）**，2/2 个知识点、10 题。本轮复核仅更新 `reports/verification/jext-chinese-pronunciation.md` 与 `reports/verification/jext-chinese-vocabulary.md`，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。验证者：jext-v1-chinese-a；复核日期：2027-01-01。
