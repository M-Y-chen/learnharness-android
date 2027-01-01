# 验证记录 · 完形填空（gext-english-cloze）

- 验证者：gext-v-en3
- 日期：2027-01-01
- 知识点：`gext-english-cloze`（模块：阅读与完形；分类：gext-english）
- 结论：通过（5/5 题 verified；含 1 条非阻塞性文字备注）
- 逐题结论：01、02、03、04、05 verified，无待修复项。

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id`、`kind`、`difficulty`、`prompt`、`options`，遮住 `answer`、`reference`、`explanation`；03 为词库型简答，只看题干与词库。完成独立答案与文本依据后才打开完整题目文件对照。以下为对照前得到的答案与依据。

- `qb-v1-gext-english-cloze-01`：**B（nervous）**。前文 `used to be shy`、`seldom raised her hand`，后文 `wanted to give up`，可见初入辩论社时是紧张不安；队友陪练、她最终在全校面前发言，说明她逐渐克服紧张。A excited 与“想放弃”矛盾；C proud 是进步或成功后的感受，不能接 `wanted to give up`；D bored 与语境不符。
- `qb-v1-gext-english-cloze-02`：**A（hesitation）**。Liam `had always been afraid of water`，被邀请时 `made up an excuse` 推辞，说明他犹豫、不敢加入；Ben `noticed the ______ in his voice and did not push him`，只有 hesitation 能解释他“听出迟疑、没有强求”并改用陪同观看。B excitement 与怕水、推辞矛盾；C anger 无引发线索；D pride 与害怕游泳及找借口不符。
- `qb-v1-gext-english-cloze-03`：独立答案：**(1) task (2) encouraged (3) carefully (4) However (5) proud (6) reward**。依据：(1) `the ______ seemed terrifying` 作主语，指“参加英语演讲比赛”这项任务，用单数 task；(2) 作谓语，叙述过去，`Her words encouraged me to try`；(3) 修饰 practised，用副词 carefully；(4) 前句“镇定下来”与后句“没有获得一等奖”构成转折，句首用 However；(5) `felt proud rather than disappointed`，与 disappointed 对比；(6) `the real reward was not the prize but the courage to take the stage`。词库中 celebrate、instead 两个干扰词均无法填入任一空（Instead 不能修饰“没有获得一等奖”这一既成事实，且与下一句“只得了三等奖”的递进关系不合）。
- `qb-v1-gext-english-cloze-04`：**AB**。A 真：第一次盐放得太多，第二次忘记搅拌导致粘锅，前两次都不成功；后文 `He did not give up. He washed the pot and started again` 也印证这是两次失败尝试。B 真：母亲看到略咸的汤和感谢纸条后 `laughed and finished every drop`，说明她理解并珍惜儿子的心意。C 假：原文明确 `He did not give up`；D 假：汤只是 `slightly salty`，并非完美。
- `qb-v1-gext-english-cloze-05`：**D（rush）**。女孩连续两周 `walked past without looking up`，Mr Owen `did not ______ her`，随后 `simply moved the book to a small table outside the door` 并留纸条，把选择权留给她；次日书被取走、留下压叶，说明女孩接受了这份安静的善意。rush 在此意为“催促、催逼”，与“不催促—换方式”的对照吻合。A punish、B interview、C warn 均与老人送书的情境和善意不合。

## 对照结果

- `qb-v1-gext-english-cloze-01`：verified。官方答案 B，与独立答案一致。解析以“正确答案：B。”开头，说明 shy、wanted to give up 与 nervous 的对应，并逐一排除 A（与想放弃矛盾）、C（成功后感受）、D（厌烦）。基础单选，单步语境情感判断；难度 basic 合适。
- `qb-v1-gext-english-cloze-02`：verified。官方答案 A，与独立答案一致。解析说明怕水、找借口与 hesitation 的关系，并指出 B 与“怕水”矛盾、C 无引发线索、D 与情境不符。标准单选，需综合“找借口—Ben 没有强求—陪同观看”的语境链；难度 standard 合适。
- `qb-v1-gext-english-cloze-03`：verified。参考答案六空与独立答案逐空一致：task、encouraged、carefully、However、proud、reward。评分要点满分 6 分、每空 1 分，明确“需要时变化词形”“形式与拼写均正确才得分”，并逐空说明词性、时态、转折、对比与句意依据，可操作；对 (2) 过去时、(4) 首字母大写与 instead 干扰词均有说明。解析按“词性→时态→意义”给出思路，含“思路/易错点”，与参考答案一致。语篇自包含，词库 8 词对 6 空、2 个干扰词均无第二落点；难度 standard 合适。
- `qb-v1-gext-english-cloze-04`：verified。官方答案 AB，与独立答案一致。解析以“正确答案：AB。”开头，说明 A 的两次失败与 B 的母亲反应，并解释 C（与 did not give up 矛盾）、D（slightly salty 并非完美）错因。题干末尾标注“（多选）”，2 个正确项、按字母顺序；难度 standard（跨句信息判断）合适。
- `qb-v1-gext-english-cloze-05`：verified。官方答案 D，与独立答案一致。解析说明 did not rush her 与后文“不催促—移书—留纸条”的对照，并解释 A/B/C 不合情理或无关。challenge 来自对 rush 在语境中“催促”义的推断以及对整篇善意线索的把握，属语境推理型挑战，未超纲，无答案泄漏。

### 重点口径复核

- **词库型唯一性**：03 逐空核对词性与句意，(1) task、(2) encouraged、(3) carefully、(4) However、(5) proud、(6) reward 均唯一；celebrate、instead 与任一空均不搭配。instead 若放入 (4) 会与下句“只得了三等奖”的让步转折重复且逻辑不顺，评分说明已明确排除，口径正确。
- **词形变化**：03 要求 (2) 用过去式 encouraged、(4) 首字母大写 However；评分说明“写 encourage 属时态错误”“写 however 或 instead 不得分”可操作，符合规范。
- **情感与动作线索**：01、02、05 均需结合人物情感或动作链判断；04 为对语篇事实的整体判断，不是孤立词义题。全点未考脱离语境的词典式辨析，符合 scope/avoid。
- **范围边界**：材料均为校园或社区生活记叙/夹叙夹议类原创短文；未涉及真实品牌、隐私、歧视或争议话题；《The Secret Garden》为公版经典书名，仅作情节道具，作答不依赖对其内容的了解；无图片、外部链接或音频依赖。

### 元数据、格式与校验

- 元数据：`id`/`categoryId`/`module`/`title` 与 `taxonomy-plan.json` 完全一致（module=阅读与完形，title=完形填空）；`level=basic`、`recommended=true` 与完形填空作为高考高频基础技能的定位相符；`aliases` 5 个（要求 2–6）；`keyPoints` 5 条（要求 4–6），覆盖通读语篇、上下文复现/逻辑、近义词辨析、情感动作线索与词库型词形变化，均与题目对应；`scope` 覆盖单空语境、多空词库型与语篇语境判断，`examFocus` 说明高考多空完形与本点单空/多空/词库训练的关系，`avoid` 排除孤立词义、生僻词、外部依赖与两个均可填入的词库题，均与题目一致；`v1Links=[]` 合法。
- 题库与格式：顶层字段齐全，`topic=完形填空`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-english-cloze-01` 至 `-05`，题型/难度依次为 single/basic、single/standard、short/standard、multi/standard、single/challenge；每题字段完整、无额外归属字段；`source` 均为“原创”，tags 3–4 个；选择型 `reference` 为空；03 的 `options`/`answer` 为空，`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析均以“正确答案：X。”开头且与答案一致；03 解析含“思路/易错点”。5 题均落在本点 scope 内，未发现越界或超纲。
- 答案分布：01 B、02 A、04 AB、05 D，与 `workplan.json` EN-3 的 targets 完全一致；01/02/05 答案字母 B/A/D 互不相同；04 组合 AB 合规。
- 只读运行 `node extension/tools/validate-extension.mjs --only=gext-english-cloze,gext-english-reading-detail,gext-english-reading-main,gext-english-seven-five-grammar,gext-english-writing-app,gext-english-writing-continuation`：PASS，0 error、0 warning；6/6 点、30 题（single 18 / multi 6 / short 6；basic 6 / standard 18 / challenge 6）。
- 原创与合规：对“Mr Owen had run the little bookshop on Maple Street”“Ben's mother had been working late all week”等独特句段做公开网页检索，未检索到相同语篇（搜索抽查，非全文查重）；与扩展包及 v1 题库 206 个 bank 文件做 8 词 shingle 比对，未发现与其他题目的语段复用；无真实品牌、真实个人隐私、歧视或争议性内容；无图片、二维码、外部链接、答案泄漏或禁用占位词。
- 类别级观察（非本点问题，供负责人统筹）：英语类 16 个点 `recommended` 全为 `true`（100%），高于指南“约 60%–80%”的建议；本点为高考高频核心点，`true` 合理，类别整体比例由负责人统筹。

### 非阻塞性文字备注

- `qb-v1-gext-english-cloze-04` 首句 “The first time he added salt, he put in too much; the second time, he forgot to stir the pot...” 中 “the first time he added salt” 略易被读成“第一次加盐”，而实际指第一次尝试；由后文 “He did not give up. He washed the pot and started again” 仍可确定前两次是两次失败尝试，A 项成立，不构成歧义或第二答案。若后续统一润色，建议改为 “The first time, he added too much salt; the second time, he forgot to stir the pot...”，使 A 项依据更直接（非必须，不阻塞本次通过）。
- `qb-v1-gext-english-cloze-01`、`-02` 为单空微语篇，与高考多空完形在篇幅上不同；元数据 `examFocus` 已说明本点用单空、多空与词库型练习训练“先语境、后词汇”，属该点范围内的训练型设计，不构成范围不符（非阻塞）。

## 修复与复核

无需修复。全部 5 题（01–05）均为 verified；未发现答案错误、第二正确项、条件不足、超纲、解析不一致或影响结论的歧义。以上非阻塞性备注不构成修改要求，不影响本次通过结论。不确定项：原创性未做全网逐字查重，依据公开网页抽查、内部 n-gram 比对与题面证据判断；英语类 `recommended=true` 占比 100% 为类别级观察，已按其他英语验证记录的口径交负责人统筹。
