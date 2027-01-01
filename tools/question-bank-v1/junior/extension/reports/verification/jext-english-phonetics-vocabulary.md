# 验证记录 · 语音、词汇与拼读（jext-english-phonetics-vocabulary）

- 验证者：jext-v1-english-a（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-english-phonetics-vocabulary`（分类：`jext-english` 英语）
- 题目：5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）
- 结论：通过（5/5 题 verified，无 issue）
- 问题清单：无

## 独立求解摘要

复核方法：先只读范围元数据、题干与选项（第 03 题只读题干），独立写下答案与依据；全部盲解完成后再读取 `answer`、`reference`、`explanation` 逐题对照。以下为独立求解记录。

- `qb-v1-jext-english-phonetics-vocabulary-01`：独立答案 **A**。bread /bred/，元音为 /e/；head /hed/ 同为 /e/。teach /tiːtʃ/、meat /miːt/、clean /kliːn/ 的 ea 均读 /iː/，排除 B、C、D。
- `qb-v1-jext-english-phonetics-vocabulary-02`：独立答案 **B**。由 Sorry、“You look so alike in this photo”“Many people think we are twins”可知是“认错人”；mistake sb for sb（把某人错当成某人）的过去式为 mistook。remembered、thanked、asked 均无法与 you for your sister 构成符合语境的搭配。
- `qb-v1-jext-english-phonetics-vocabulary-03`：独立答案：① **those**（th 发 /ð/；thank、three、think 发 /θ/）；② **cook**（oo 发 /ʊ/；cool、food、school 发 /uː/）；③ **dogs**（词尾 s 在浊辅音 /ɡ/ 后发 /z/；books、cats、maps 发 /s/）；④ **visitors**（two 后接可数名词复数）；⑤ **impolite**（在图书馆大声说话是不礼貌的，It's + 形容词 + to do）；⑥ **slowly**（修饰动词 spoke 用副词）。
- `qb-v1-jext-english-phonetics-vocabulary-04`：独立答案 **AB**。please /pliːz/ 的 ea、receive /rɪˈsiːv/ 的 ei 均发 /iː/；bread /bred/ 为 /e/，great /ɡreɪt/ 为 /eɪ/，均不含 /iː/。
- `qb-v1-jext-english-phonetics-vocabulary-05`：独立答案 **C**。老人说“I'm not looking at the house… I'm visiting the years I spent in it.”，即“不是在看房子，而是在重温/回忆我在那里度过的岁月”。A“想再次买下老屋”、B“等老邻居回来”、D“寻找落下的东西”均无文本依据，D 还与“not looking at the house”相矛盾。

## 对照结果

- `qb-v1-jext-english-phonetics-vocabulary-01`：**verified**。`answer=["A"]`，与独立答案一致。唯一性：只有 head 与 bread 同为 /e/，其余三项均为 /iː/。解析给出的音标、ea 读音归类与排除理由准确；`single/basic` 直接考查常见字母组合读音，属 keyPoint 1；题干只用文字给出单词，不依赖音频。
- `qb-v1-jext-english-phonetics-vocabulary-02`：**verified**。`answer=["B"]`，与独立答案一致。只有 mistook 能同时满足“认错人”的语义和 mistake sb for sb 的固定搭配；干扰项 remembered（记得）、thanked（感谢）、asked（询问/请求）均与 Sorry、look so alike、twins 的语境不符。解析与答案一致，说明了主要干扰项错因；`single/standard` 需要结合语境、搭配与过去式，难度恰当，属 keyPoint 3；题面英语自然。
- `qb-v1-jext-english-phonetics-vocabulary-03`：**verified**。`reference` 六空与独立答案逐项一致：those、cook、dogs、visitors、impolite、slowly。①②③各只有一个异读词；④ two 限定 visitors，⑤语义唯一指向 impolite，⑥修饰 spoke 只能用副词 slowly，均为唯一答案。评分要点“每小题 1 分，共 6 分；单词拼写或词形错误不得分”清晰可操作，未设置歧义扣分点；解析逐项说明依据，并与参考答案一致。`short/standard` 同时覆盖辨音与构词/词形（keyPoints 1、2、5），题面无音频、无图片，所考 /θ/–/ð/、/ʊ/–/uː/、-s 的 /s/–/z/ 在英式与美式标准读音中一致。
- `qb-v1-jext-english-phonetics-vocabulary-04`：**verified**。`answer=["A","B"]`，与独立答案一致，题干以“（多选）”明确标注，复数 contain 与两个正确项相称。please、receive 均含 /iː/，bread、great 不含 /iː/，多选答案完整、无漏选或多选。解析音标准确并逐项排除 C、D；`multi/standard` 属 keyPoint 1，难度恰当。
- `qb-v1-jext-english-phonetics-vocabulary-05`：**verified**。`answer=["C"]`，与独立答案一致；边界点评估见下节。解析指出此处 visit 不是“拜访某人”而是“回忆、重温”，并逐项说明 A、B、D 偏离语境，与答案一致；`single/challenge` 属 keyPoint 4，难度来自语境隐喻与全文推断，而非生僻词或超纲知识。

### 边界点独立评估（写手提示：第 05 题“visiting the years”的语境词义）

- **语义与唯一性**：不构成歧义。Grandpa 几乎每个周日回到老屋前站几分钟，并明确说“I'm not looking at the house… I'm visiting the years I spent in it”。“the years I spent in it”只能指“在老屋度过的岁月”，“visiting”在此为“重访、重温”的比喻用法，C“回忆起在老屋的生活”是唯一得到文本支持的解读。A 无“再买”线索；B 全文未提老邻居；D 的“找落下的东西”既无依据，又与“not looking at the house”和“visiting the years”相悖。
- **语言自然度**：该句是人物口语中的文学化隐喻，语法规范；“visit”带“the years”作宾语是不寻常搭配，但正因如此题干才问“What does Grandpa mean…”，上下文（旧居、两个箱子、几乎每周回去伫立）足以让读者理解为怀旧。这不属于错误或不自然英语，也不要求字面理解。
- **范围与难度**：属于 keyPoint 4“通过上下文线索推断词句在具体语境中的含义，理解常见词语的语境义，而不是只按字面翻译”；只考常见词的语境义，不涉及生僻义项；语篇自包含，无音频、图片、外部材料依赖；`challenge` 难度与“语境隐喻 + 全文推断”相称。
- **结论**：不构成歧义、超纲或不自然表达，作为挑战题成立，**verified**。

## 元数据核对

- **基础字段**：`taxonomy/points/jext-english-phonetics-vocabulary.json` 的 `id=jext-english-phonetics-vocabulary`、`categoryId=jext-english`、`title=语音、词汇与拼读` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 5 个（音标、拼读、词汇辨析、单词拼写、构词法），在 2–6 个范围内；`keyPoints` 5 条；`v1Links=[]` 符合新学科约定；`summary/scope/avoid` 齐全，无 TODO、待补充、外部链接、图片或占位内容。
- **summary/scope**：summary 与 scope 覆盖常见元音/辅音音素辨音、字母组合与词尾 -s 读音、构词法与词形拼写、语境中的近义词辨析和词义推断，均在初中范围。题组对应：01/04 元音辨音，03 辨音 + 构词/词形，02 近义词与搭配，05 语境词义，全部落在 scope 内。
- **keyPoints**：5 条均具体、可独立出题/评分；题组覆盖第 1 条（01、03①②③、04）、第 2 条（03④⑤⑥）、第 3 条（02）、第 4 条（05）、第 5 条（02、03④⑥），无覆盖缺口。
- **avoid**：不考脱离语境的生僻音标默写、不依赖音频/图片、不以英美发音差异或地区变体作为唯一判分依据、不考生僻义项；题组均遵守——所考音素与拼读在标准英式/美式读音中相同，05 考的是常见词的语境义。元数据无明显错误或与题组冲突之处。

## 格式、结构与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`，符合基线；题号均为 `qb-v1-jext-english-phonetics-vocabulary-NN`，无重复。
- 选择题选项均为 A–D 四项且不重复；单选答案 1 项，多选答案 2 项；简答 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀均与答案一致：01“正确答案：A。”、02“正确答案：B。”、04“正确答案：AB。”、05“正确答案：C。”，且均解释主要干扰项；无“以上都对/都不对”类组合项，题干无答案泄露；无外部图片、链接、品牌、真实隐私、代码围栏、`§`、`lh-question`、TODO 或占位内容。
- 答案分布按分类内序号 n=1 取模：01=A、02=B、04=AB、05=C，与《AUTHORING-GUIDE》第 5 节公式一致；01/02/05 三个单选答案互不相同。`tags` 3–4 个，`source="原创"`，`generatedAt="2027-01-01"`。
- 只读运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-english-phonetics-vocabulary,jext-english-nouns-pronouns,jext-english-adjectives-adverbs,jext-english-verb-tenses,jext-english-modal-nonfinite,jext-english-sentence-patterns`：**PASS（0 error），warning 0**；6/6 知识点、30 题（single 18 / multi 6 / short 6；basic 6 / standard 18 / challenge 6），本知识点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程及其他文件。

## 修复与复核

无需修复（本点 0 issue，无需写手修改）。复核方式：对当前 `bank/points/jext-english-phonetics-vocabulary.json` 与元数据逐题对照，并只读运行上述校验；2027-01-01 结果 PASS（0 error，0 warning），验证记录与当前文件内容一致。
