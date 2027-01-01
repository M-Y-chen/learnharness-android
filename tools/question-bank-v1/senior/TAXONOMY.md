# 理阶高中高考全科扩展题库分类与考纲映射（TAXONOMY）

> 版本：gext-1.0 · 日期：2027-01-01  
> 范围：高中（`senior`）学段；在既定 v1 种子题库（8 个方向 / 36 个知识点 / 108 题）之外，补充一套面向中国高考的 9 门文化科目独立扩展包。  
> 边界：`_shared/`、v1 工作区的 `points/`、`bank/points/`、共享校验器均保持不变；扩展内容独立存放在 `senior/extension/`。
> 知识层（更细的 9 科知识点）：[高考考纲与课标知识库（gks-1.0）](syllabus/INDEX.md)（官方课标 PDF 入库，396 个知识点；基准题沿用本扩展包 810 题）。  
> 知识网络（网状关联）方案：[KNOWLEDGE-GRAPH.md](KNOWLEDGE-GRAPH.md)（方案层；关系边尚未批量标注）。

## 1. 为什么做高考全科扩展

v1 种子题库覆盖了数学、物理、生物、化学、天文与地球、经济与决策、学习与心理、计算机与逻辑 8 个方向，但高中部分只有 36 个知识点、108 道题，且缺少语文、英语、思想政治、历史、地理等高考核心科目的系统覆盖；数学、物理、化学、生物的考点也远未覆盖高考要求。为支持高中阶段的高考复习与选科组合，本扩展包：

1. 按新高考共通的文化科目组织为 9 个分类：语文、数学、英语、物理、化学、生物、思想政治、历史、地理；
2. 按“学科 → 知识模块 → 扩展知识点”三层结构，细化出 162 个高考知识点；
3. 每个知识点编写 5 道原创题（基础单选、标准单选、标准简答、标准多选、挑战题），共 810 道扩展题；
4. 走与 v1 相同的“写手自检 + 未参与写作者独立复核 + 结构校验 + 修复闭环”流程。

与 v1 合计：高中学段 **198 个知识点条目 / 918 道题**（v1 36 点 108 题 + 扩展 162 点 810 题；扩展与 v1 在少数主题上存在衔接和适度重叠，合计条目数不等于互不重复的概念数）。

## 2. 设计依据与范围口径

- [教育部关于印发普通高中课程方案和语文等学科课程标准（2017年版2020年修订）的通知](http://www.moe.gov.cn/srcsite/A26/s8001/202006/t20200603_462199.html)：普通高中课程方案及语文、数学、英语、物理、化学、生物学、思想政治、历史、地理等学科课程标准的范围依据；扩展点不超出必修与选择性必修的共通核心内容。
- [教育部考试中心负责人就《中国高考评价体系》答记者问](http://www.moe.gov.cn/jyb_xwfb/s271/202001/t20200107_414613.html)：高考评价体系强调核心价值、学科素养、关键能力、必备知识，以及基础性、综合性、应用性、创新性；扩展题按这些能力维度设计，但高考评价体系本身不是考试大纲或考试范围规范文件。

- 以普通高中课程标准（2017年版2020年修订）为范围依据，参照中国高考评价体系的考查要求，按新高考 3+1+2 / 3+3 共通的 9 门文化科目组织；不针对某一省份的试卷结构、选考组合或地方考试说明做押题，具体考试范围以考生所在省份当年考试说明为准。
- 本扩展包按新高考 3+1+2 / 3+3 的共通要求组织：语文、数学、英语为共同科目；物理、历史为首选科目；化学、生物、思想政治、地理为再选科目。学生可按自己的选科组合使用对应学科，不必九科全学。
- 英语按英语语种纳入；英语听力以文字化对话/独白材料训练信息获取与推理，不替代真实音频听力训练；其他小语种、口语听说考试不在本包范围。
- 4 类题型说明：`04` 多选与 `05` 挑战题为题库训练题型，用于强化概念辨析、综合应用与高阶思维，不表示每个省份每科试卷都使用这些题型；具体题型、题量与分值以当地当年考试说明和样卷为准。
- 本扩展包提供知识梳理与配套练习的内容底座，不承诺仅凭刷完题库即可获得某一具体分数；高考高分还取决于选科组合、当地卷种、完整模拟训练、写作与听力等专项训练及考场发挥。
- 每个知识点的具体范围、核心要点、高考考查方式与“不考查”边界，以 `extension/points/<pointId>.md` 范围卡与 `extension/taxonomy/points/<pointId>.json` 元数据为准。

## 3. 分类总览

| 分类 | ID | 扩展点 | 题目 | v1 关联 | 对应高考内容 |
|---|---|---:|---:|---|---|
| 语文 | `gext-chinese` | 17 | 85 | 新增 | 现代文阅读、古诗文阅读、语言文字运用、写作、整本书阅读 |
| 数学 | `gext-math` | 21 | 105 | `senior-math` | 集合与常用逻辑用语、函数与导数、三角函数与解三角形、平面向量与复数、数列、立体几何、解析几何、概率与统计、计数原理、数学建模 |
| 英语 | `gext-english` | 16 | 80 | 新增 | 听力理解、阅读理解、七选五、完形填空、语法填空、应用文写作、读后续写 |
| 物理 | `gext-physics` | 18 | 90 | `senior-physics` | 力学、热学、电磁学、光学、近代物理、物理实验、综合计算 |
| 化学 | `gext-chemistry` | 18 | 90 | `senior-chemistry` | 化学基本概念与计量、元素化合物、化学反应原理、有机化学基础、物质结构与性质、化学实验 |
| 生物 | `gext-biology` | 20 | 100 | `senior-biology` | 分子与细胞、遗传与进化、稳态与调节、生物与环境、生物技术与工程、实验与探究 |
| 思想政治 | `gext-politics` | 17 | 85 | 新增 | 中国特色社会主义、经济与社会、政治与法治、哲学与文化、当代国际政治与经济、法律与生活、逻辑与思维 |
| 历史 | `gext-history` | 19 | 95 | 新增 | 中国古代史、中国近现代史、世界史、国家制度与社会治理、经济与社会生活、文化交流与传播 |
| 地理 | `gext-geography` | 16 | 80 | `senior-earth` | 自然地理、人文地理、区域发展、资源、环境与国家安全、地理实践与信息技术 |
| **合计** | **9 类** | **162** | **810** | — | — |

## 4. 知识模块与知识点清单

### 4.1 语文（`gext-chinese`）

定位：覆盖新高考语文现代文阅读、古诗文阅读、语言文字运用、写作与整本书阅读五大板块，强化信息筛选、文本细读、文言翻译、诗歌鉴赏、语境表达和任务驱动型写作能力。

高考对应：现代文阅读、古诗文阅读、语言文字运用、写作、整本书阅读

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 现代文阅读 | 1 | `gext-chinese-info-reading` | 信息类文本阅读 | [范围卡](extension/points/gext-chinese-info-reading.md) |
| 现代文阅读 | 2 | `gext-chinese-fiction-reading` | 文学类文本阅读·小说 | [范围卡](extension/points/gext-chinese-fiction-reading.md) |
| 现代文阅读 | 3 | `gext-chinese-essay-reading` | 文学类文本阅读·散文 | [范围卡](extension/points/gext-chinese-essay-reading.md) |
| 现代文阅读 | 4 | `gext-chinese-comparative-reading` | 多文本比较与探究 | [范围卡](extension/points/gext-chinese-comparative-reading.md) |
| 古诗文阅读 | 5 | `gext-chinese-classical-words` | 文言实词、虚词与断句 | [范围卡](extension/points/gext-chinese-classical-words.md) |
| 古诗文阅读 | 6 | `gext-chinese-classical-translation` | 文言翻译与内容概括 | [范围卡](extension/points/gext-chinese-classical-translation.md) |
| 古诗文阅读 | 7 | `gext-chinese-poetry-image` | 古代诗歌的形象、语言与手法 | [范围卡](extension/points/gext-chinese-poetry-image.md) |
| 古诗文阅读 | 8 | `gext-chinese-poetry-emotion` | 古代诗歌的情感、主旨与比较 | [范围卡](extension/points/gext-chinese-poetry-emotion.md) |
| 古诗文阅读 | 9 | `gext-chinese-dictation` | 名篇名句情境默写 | [范围卡](extension/points/gext-chinese-dictation.md) |
| 语言文字运用 | 10 | `gext-chinese-idioms-syntax` | 成语、词语与病句辨析 | [范围卡](extension/points/gext-chinese-idioms-syntax.md) |
| 语言文字运用 | 11 | `gext-chinese-rhetoric` | 标点、修辞与表达效果 | [范围卡](extension/points/gext-chinese-rhetoric.md) |
| 语言文字运用 | 12 | `gext-chinese-coherence` | 语句衔接、补写与压缩 | [范围卡](extension/points/gext-chinese-coherence.md) |
| 语言文字运用 | 13 | `gext-chinese-sentence-transform` | 句式变换、仿写与逻辑连贯 | [范围卡](extension/points/gext-chinese-sentence-transform.md) |
| 写作 | 14 | `gext-chinese-writing-theme` | 审题立意与论点提炼 | [范围卡](extension/points/gext-chinese-writing-theme.md) |
| 写作 | 15 | `gext-chinese-writing-structure` | 结构布局与论证方法 | [范围卡](extension/points/gext-chinese-writing-structure.md) |
| 写作 | 16 | `gext-chinese-writing-task` | 任务驱动型作文与语言表达 | [范围卡](extension/points/gext-chinese-writing-task.md) |
| 整本书阅读与积累 | 17 | `gext-chinese-reading-culture` | 整本书阅读与文学文化常识 | [范围卡](extension/points/gext-chinese-reading-culture.md) |

### 4.2 数学（`gext-math`）

定位：覆盖新高考数学集合与逻辑、函数与导数、三角函数与解三角形、平面向量与复数、数列、立体几何、解析几何、概率与统计、计数原理和数学建模，强调概念理解、通性通法与综合推理。

高考对应：集合与常用逻辑用语、函数与导数、三角函数与解三角形、平面向量与复数、数列、立体几何、解析几何、概率与统计、计数原理、数学建模

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 集合、逻辑与不等式 | 1 | `gext-math-sets-logic` | 集合与常用逻辑用语 | [范围卡](extension/points/gext-math-sets-logic.md) |
| 集合、逻辑与不等式 | 2 | `gext-math-equations-inequalities` | 等式与不等式 | [范围卡](extension/points/gext-math-equations-inequalities.md) |
| 函数与导数 | 3 | `gext-math-functions` | 函数的概念与性质 | [范围卡](extension/points/gext-math-functions.md) |
| 函数与导数 | 4 | `gext-math-exp-log` | 指数函数与对数函数 | [范围卡](extension/points/gext-math-exp-log.md) |
| 函数与导数 | 5 | `gext-math-zeros-models` | 函数零点与函数模型 | [范围卡](extension/points/gext-math-zeros-models.md) |
| 函数与导数 | 6 | `gext-math-derivative-basic` | 导数及其应用（单调性、极值最值） | [范围卡](extension/points/gext-math-derivative-basic.md) |
| 函数与导数 | 7 | `gext-math-derivative-comprehensive` | 导数综合（恒成立、零点、不等式证明） | [范围卡](extension/points/gext-math-derivative-comprehensive.md) |
| 三角函数与解三角形 | 8 | `gext-math-trig-functions` | 三角函数概念、图象与性质 | [范围卡](extension/points/gext-math-trig-functions.md) |
| 三角函数与解三角形 | 9 | `gext-math-trig-identities-triangle` | 三角恒等变换与解三角形 | [范围卡](extension/points/gext-math-trig-identities-triangle.md) |
| 平面向量与复数 | 10 | `gext-math-vectors-complex` | 平面向量与复数 | [范围卡](extension/points/gext-math-vectors-complex.md) |
| 数列 | 11 | `gext-math-sequences-basic` | 等差数列与等比数列 | [范围卡](extension/points/gext-math-sequences-basic.md) |
| 数列 | 12 | `gext-math-sequences-sum` | 数列求和与递推 | [范围卡](extension/points/gext-math-sequences-sum.md) |
| 立体几何 | 13 | `gext-math-solid-basic` | 空间几何体与点线面关系 | [范围卡](extension/points/gext-math-solid-basic.md) |
| 立体几何 | 14 | `gext-math-solid-vector` | 空间向量与立体几何 | [范围卡](extension/points/gext-math-solid-vector.md) |
| 解析几何 | 15 | `gext-math-line-circle` | 直线与圆 | [范围卡](extension/points/gext-math-line-circle.md) |
| 解析几何 | 16 | `gext-math-conics` | 圆锥曲线（椭圆、双曲线、抛物线） | [范围卡](extension/points/gext-math-conics.md) |
| 解析几何 | 17 | `gext-math-conics-comprehensive` | 直线与圆锥曲线综合 | [范围卡](extension/points/gext-math-conics-comprehensive.md) |
| 概率与统计 | 18 | `gext-math-probability` | 概率与随机变量 | [范围卡](extension/points/gext-math-probability.md) |
| 概率与统计 | 19 | `gext-math-statistics` | 统计与统计案例 | [范围卡](extension/points/gext-math-statistics.md) |
| 概率与统计 | 20 | `gext-math-counting` | 计数原理与二项式定理 | [范围卡](extension/points/gext-math-counting.md) |
| 数学建模与创新 | 21 | `gext-math-modeling` | 数学建模与创新综合 | [范围卡](extension/points/gext-math-modeling.md) |

### 4.3 英语（`gext-english`）

定位：覆盖新高考英语听力与情景交际、语法与词汇、完形与阅读、七选五与语法填空、应用文写作和读后续写，强调在真实语篇中准确理解与表达。

高考对应：听力理解、阅读理解、七选五、完形填空、语法填空、应用文写作、读后续写

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 听力与交际 | 1 | `gext-english-listening` | 听力理解与情景交际（文本化训练） | [范围卡](extension/points/gext-english-listening.md) |
| 语法与词汇 | 2 | `gext-english-nouns-pronouns` | 名词、代词与冠词 | [范围卡](extension/points/gext-english-nouns-pronouns.md) |
| 语法与词汇 | 3 | `gext-english-adjectives-adverbs` | 形容词、副词与比较结构 | [范围卡](extension/points/gext-english-adjectives-adverbs.md) |
| 语法与词汇 | 4 | `gext-english-tense-voice` | 动词时态与语态 | [范围卡](extension/points/gext-english-tense-voice.md) |
| 语法与词汇 | 5 | `gext-english-modal-subjunctive` | 情态动词与虚拟语气 | [范围卡](extension/points/gext-english-modal-subjunctive.md) |
| 语法与词汇 | 6 | `gext-english-nonfinite` | 非谓语动词 | [范围卡](extension/points/gext-english-nonfinite.md) |
| 语法与词汇 | 7 | `gext-english-attributive` | 定语从句 | [范围卡](extension/points/gext-english-attributive.md) |
| 语法与词汇 | 8 | `gext-english-noun-clauses` | 名词性从句 | [范围卡](extension/points/gext-english-noun-clauses.md) |
| 语法与词汇 | 9 | `gext-english-adverbial-special` | 状语从句、并列句与特殊句式 | [范围卡](extension/points/gext-english-adverbial-special.md) |
| 语法与词汇 | 10 | `gext-english-word-formation` | 构词法与词汇拓展 | [范围卡](extension/points/gext-english-word-formation.md) |
| 阅读与完形 | 11 | `gext-english-cloze` | 完形填空 | [范围卡](extension/points/gext-english-cloze.md) |
| 阅读与完形 | 12 | `gext-english-reading-detail` | 阅读理解：细节、推理与词义猜测 | [范围卡](extension/points/gext-english-reading-detail.md) |
| 阅读与完形 | 13 | `gext-english-reading-main` | 阅读理解：主旨大意与观点态度 | [范围卡](extension/points/gext-english-reading-main.md) |
| 阅读与完形 | 14 | `gext-english-seven-five-grammar` | 七选五与语法填空 | [范围卡](extension/points/gext-english-seven-five-grammar.md) |
| 写作 | 15 | `gext-english-writing-app` | 应用文写作 | [范围卡](extension/points/gext-english-writing-app.md) |
| 写作 | 16 | `gext-english-writing-continuation` | 读后续写 | [范围卡](extension/points/gext-english-writing-continuation.md) |

### 4.4 物理（`gext-physics`）

定位：覆盖新高考物理力学、热学、电磁学、光学、近代物理、实验与综合建模，强调物理模型、受力与过程分析、能量与动量观念以及实验探究能力。

高考对应：力学、热学、电磁学、光学、近代物理、物理实验、综合计算

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 力学 | 1 | `gext-physics-kinematics` | 运动的描述与匀变速直线运动 | [范围卡](extension/points/gext-physics-kinematics.md) |
| 力学 | 2 | `gext-physics-interactions` | 相互作用与共点力平衡 | [范围卡](extension/points/gext-physics-interactions.md) |
| 力学 | 3 | `gext-physics-newton-laws` | 牛顿运动定律及其应用 | [范围卡](extension/points/gext-physics-newton-laws.md) |
| 力学 | 4 | `gext-physics-projectile` | 曲线运动与抛体运动 | [范围卡](extension/points/gext-physics-projectile.md) |
| 力学 | 5 | `gext-physics-circular-gravity` | 圆周运动与万有引力 | [范围卡](extension/points/gext-physics-circular-gravity.md) |
| 力学 | 6 | `gext-physics-energy` | 功、动能定理与机械能守恒 | [范围卡](extension/points/gext-physics-energy.md) |
| 力学 | 7 | `gext-physics-momentum` | 动量、冲量与动量守恒 | [范围卡](extension/points/gext-physics-momentum.md) |
| 力学 | 8 | `gext-physics-vibration-wave` | 机械振动与机械波 | [范围卡](extension/points/gext-physics-vibration-wave.md) |
| 热学 | 9 | `gext-physics-thermal` | 分子动理论、气体定律与热力学定律 | [范围卡](extension/points/gext-physics-thermal.md) |
| 电磁学 | 10 | `gext-physics-electrostatics` | 静电场与带电粒子在电场中的运动 | [范围卡](extension/points/gext-physics-electrostatics.md) |
| 电磁学 | 11 | `gext-physics-circuits` | 恒定电流与电路分析 | [范围卡](extension/points/gext-physics-circuits.md) |
| 电磁学 | 12 | `gext-physics-magnetic-field` | 磁场与带电粒子在磁场中的运动 | [范围卡](extension/points/gext-physics-magnetic-field.md) |
| 电磁学 | 13 | `gext-physics-induction` | 电磁感应 | [范围卡](extension/points/gext-physics-induction.md) |
| 电磁学 | 14 | `gext-physics-ac-em` | 交变电流与电磁波 | [范围卡](extension/points/gext-physics-ac-em.md) |
| 光学与近代物理 | 15 | `gext-physics-optics` | 几何光学与光的波动性 | [范围卡](extension/points/gext-physics-optics.md) |
| 光学与近代物理 | 16 | `gext-physics-modern` | 波粒二象性、原子结构与原子核 | [范围卡](extension/points/gext-physics-modern.md) |
| 实验与综合 | 17 | `gext-physics-experiments` | 物理实验与探究 | [范围卡](extension/points/gext-physics-experiments.md) |
| 实验与综合 | 18 | `gext-physics-comprehensive` | 物理综合建模与多过程问题 | [范围卡](extension/points/gext-physics-comprehensive.md) |

### 4.5 化学（`gext-chemistry`）

定位：覆盖新高考化学基本概念与计量、元素化合物、反应原理、有机化学、物质结构与化学实验，强调宏微结合、证据推理、方程式书写和实验探究能力。

高考对应：化学基本概念与计量、元素化合物、化学反应原理、有机化学基础、物质结构与性质、化学实验

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 基本概念与计量 | 1 | `gext-chemistry-basic-language` | 物质的分类、化学用语与物质的量 | [范围卡](extension/points/gext-chemistry-basic-language.md) |
| 基本概念与计量 | 2 | `gext-chemistry-ionic` | 离子反应 | [范围卡](extension/points/gext-chemistry-ionic.md) |
| 基本概念与计量 | 3 | `gext-chemistry-redox` | 氧化还原反应 | [范围卡](extension/points/gext-chemistry-redox.md) |
| 物质结构与元素化合物 | 4 | `gext-chemistry-periodic-bonding` | 元素周期律与化学键 | [范围卡](extension/points/gext-chemistry-periodic-bonding.md) |
| 物质结构与元素化合物 | 5 | `gext-chemistry-sodium-chlorine` | 钠、氯及其化合物 | [范围卡](extension/points/gext-chemistry-sodium-chlorine.md) |
| 物质结构与元素化合物 | 6 | `gext-chemistry-metals` | 铁、铜等金属及其化合物 | [范围卡](extension/points/gext-chemistry-metals.md) |
| 物质结构与元素化合物 | 7 | `gext-chemistry-sulfur-nitrogen` | 硫、氮及其化合物 | [范围卡](extension/points/gext-chemistry-sulfur-nitrogen.md) |
| 物质结构与元素化合物 | 8 | `gext-chemistry-silicon-materials` | 硅与无机非金属材料 | [范围卡](extension/points/gext-chemistry-silicon-materials.md) |
| 反应原理 | 9 | `gext-chemistry-rate-equilibrium` | 化学反应速率与化学平衡 | [范围卡](extension/points/gext-chemistry-rate-equilibrium.md) |
| 反应原理 | 10 | `gext-chemistry-solution-equilibrium` | 水溶液中的离子平衡 | [范围卡](extension/points/gext-chemistry-solution-equilibrium.md) |
| 反应原理 | 11 | `gext-chemistry-electrochem` | 电化学 | [范围卡](extension/points/gext-chemistry-electrochem.md) |
| 反应原理 | 12 | `gext-chemistry-thermochem` | 反应热与热化学 | [范围卡](extension/points/gext-chemistry-thermochem.md) |
| 有机化学 | 13 | `gext-chemistry-organic-hydrocarbons` | 有机化学：烃 | [范围卡](extension/points/gext-chemistry-organic-hydrocarbons.md) |
| 有机化学 | 14 | `gext-chemistry-organic-derivatives` | 有机化学：烃的衍生物 | [范围卡](extension/points/gext-chemistry-organic-derivatives.md) |
| 有机化学 | 15 | `gext-chemistry-organic-synthesis` | 有机合成与推断 | [范围卡](extension/points/gext-chemistry-organic-synthesis.md) |
| 实验与综合 | 16 | `gext-chemistry-structure` | 物质结构与性质 | [范围卡](extension/points/gext-chemistry-structure.md) |
| 实验与综合 | 17 | `gext-chemistry-experiments` | 化学实验基础与探究 | [范围卡](extension/points/gext-chemistry-experiments.md) |
| 实验与综合 | 18 | `gext-chemistry-comprehensive` | 化学计算与综合应用 | [范围卡](extension/points/gext-chemistry-comprehensive.md) |

### 4.6 生物（`gext-biology`）

定位：覆盖新高考生物学分子与细胞、遗传与进化、稳态与调节、生物与环境、生物技术与实验探究，强调生命观念、科学思维、遗传计算和实验设计能力。

高考对应：分子与细胞、遗传与进化、稳态与调节、生物与环境、生物技术与工程、实验与探究

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 分子与细胞 | 1 | `gext-biology-molecules` | 细胞的分子组成 | [范围卡](extension/points/gext-biology-molecules.md) |
| 分子与细胞 | 2 | `gext-biology-cell-structure` | 细胞的结构与功能 | [范围卡](extension/points/gext-biology-cell-structure.md) |
| 分子与细胞 | 3 | `gext-biology-transport` | 物质跨膜运输 | [范围卡](extension/points/gext-biology-transport.md) |
| 分子与细胞 | 4 | `gext-biology-enzymes-atp` | 酶与ATP | [范围卡](extension/points/gext-biology-enzymes-atp.md) |
| 分子与细胞 | 5 | `gext-biology-energy` | 细胞呼吸与光合作用 | [范围卡](extension/points/gext-biology-energy.md) |
| 分子与细胞 | 6 | `gext-biology-cell-cycle` | 细胞增殖与生命周期 | [范围卡](extension/points/gext-biology-cell-cycle.md) |
| 遗传与进化 | 7 | `gext-biology-meiosis` | 减数分裂与受精作用 | [范围卡](extension/points/gext-biology-meiosis.md) |
| 遗传与进化 | 8 | `gext-biology-mendel` | 孟德尔遗传规律 | [范围卡](extension/points/gext-biology-mendel.md) |
| 遗传与进化 | 9 | `gext-biology-sex-linked` | 伴性遗传与人类遗传病 | [范围卡](extension/points/gext-biology-sex-linked.md) |
| 遗传与进化 | 10 | `gext-biology-gene` | 基因的本质、表达与中心法则 | [范围卡](extension/points/gext-biology-gene.md) |
| 遗传与进化 | 11 | `gext-biology-variation` | 基因突变、基因重组与染色体变异 | [范围卡](extension/points/gext-biology-variation.md) |
| 遗传与进化 | 12 | `gext-biology-breeding-evolution` | 育种与现代生物进化理论 | [范围卡](extension/points/gext-biology-breeding-evolution.md) |
| 稳态与调节 | 13 | `gext-biology-homeostasis` | 内环境与稳态 | [范围卡](extension/points/gext-biology-homeostasis.md) |
| 稳态与调节 | 14 | `gext-biology-neural` | 神经调节 | [范围卡](extension/points/gext-biology-neural.md) |
| 稳态与调节 | 15 | `gext-biology-humoral-immune` | 体液调节与免疫调节 | [范围卡](extension/points/gext-biology-humoral-immune.md) |
| 稳态与调节 | 16 | `gext-biology-plant-hormone` | 植物激素调节 | [范围卡](extension/points/gext-biology-plant-hormone.md) |
| 生物与环境 | 17 | `gext-biology-population-community` | 种群与群落 | [范围卡](extension/points/gext-biology-population-community.md) |
| 生物与环境 | 18 | `gext-biology-ecosystem` | 生态系统与生态工程 | [范围卡](extension/points/gext-biology-ecosystem.md) |
| 生物技术与实验 | 19 | `gext-biology-biotech` | 生物技术与工程 | [范围卡](extension/points/gext-biology-biotech.md) |
| 生物技术与实验 | 20 | `gext-biology-experiments` | 实验与探究 | [范围卡](extension/points/gext-biology-experiments.md) |

### 4.7 思想政治（`gext-politics`）

定位：覆盖新高考思想政治中国特色社会主义、经济与社会、政治与法治、哲学与文化、当代国际政治与经济、法律与生活、逻辑与思维，强调教材术语准确、材料分析与规范表达。

高考对应：中国特色社会主义、经济与社会、政治与法治、哲学与文化、当代国际政治与经济、法律与生活、逻辑与思维

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 中国特色社会主义 | 1 | `gext-politics-socialism` | 社会主义与中国特色社会主义 | [范围卡](extension/points/gext-politics-socialism.md) |
| 经济与社会 | 2 | `gext-politics-ownership-market` | 生产资料所有制与市场经济 | [范围卡](extension/points/gext-politics-ownership-market.md) |
| 经济与社会 | 3 | `gext-politics-development-common-prosperity` | 经济发展与共同富裕 | [范围卡](extension/points/gext-politics-development-common-prosperity.md) |
| 政治与法治 | 4 | `gext-politics-party-leadership` | 中国共产党的领导 | [范围卡](extension/points/gext-politics-party-leadership.md) |
| 政治与法治 | 5 | `gext-politics-people-democracy` | 人民当家作主 | [范围卡](extension/points/gext-politics-people-democracy.md) |
| 政治与法治 | 6 | `gext-politics-rule-of-law` | 全面依法治国 | [范围卡](extension/points/gext-politics-rule-of-law.md) |
| 哲学与文化 | 7 | `gext-politics-dialectical-materialism` | 辩证唯物论与认识论 | [范围卡](extension/points/gext-politics-dialectical-materialism.md) |
| 哲学与文化 | 8 | `gext-politics-materialist-dialectics` | 唯物辩证法 | [范围卡](extension/points/gext-politics-materialist-dialectics.md) |
| 哲学与文化 | 9 | `gext-politics-historical-materialism` | 历史唯物主义与价值选择 | [范围卡](extension/points/gext-politics-historical-materialism.md) |
| 哲学与文化 | 10 | `gext-politics-culture` | 文化传承与文化创新 | [范围卡](extension/points/gext-politics-culture.md) |
| 当代国际政治与经济 | 11 | `gext-politics-international` | 当代国际政治与经济 | [范围卡](extension/points/gext-politics-international.md) |
| 当代国际政治与经济 | 12 | `gext-politics-china-diplomacy` | 中国外交与人类命运共同体 | [范围卡](extension/points/gext-politics-china-diplomacy.md) |
| 法律与生活 | 13 | `gext-politics-civil-rights` | 民事权利与义务 | [范围卡](extension/points/gext-politics-civil-rights.md) |
| 法律与生活 | 14 | `gext-politics-family-employment` | 家庭、就业与社会争议解决 | [范围卡](extension/points/gext-politics-family-employment.md) |
| 逻辑与思维 | 15 | `gext-politics-formal-logic` | 形式逻辑与科学思维 | [范围卡](extension/points/gext-politics-formal-logic.md) |
| 逻辑与思维 | 16 | `gext-politics-dialectical-logic` | 辩证思维与创新思维 | [范围卡](extension/points/gext-politics-dialectical-logic.md) |
| 综合探究 | 17 | `gext-politics-comprehensive` | 综合材料分析与规范表达 | [范围卡](extension/points/gext-politics-comprehensive.md) |

### 4.8 历史（`gext-history`）

定位：覆盖新高考历史中国古代史、中国近现代史、世界史、国家制度与社会治理、经济与社会生活、文化交流与传播，强调时空定位、史料实证、历史解释和开放性论述。

高考对应：中国古代史、中国近现代史、世界史、国家制度与社会治理、经济与社会生活、文化交流与传播

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 中国古代史 | 1 | `gext-history-ancient-early` | 中华文明起源与先秦 | [范围卡](extension/points/gext-history-ancient-early.md) |
| 中国古代史 | 2 | `gext-history-ancient-qin-han` | 秦汉统一多民族国家 | [范围卡](extension/points/gext-history-ancient-qin-han.md) |
| 中国古代史 | 3 | `gext-history-ancient-sui-tang` | 三国两晋南北朝与隋唐 | [范围卡](extension/points/gext-history-ancient-sui-tang.md) |
| 中国古代史 | 4 | `gext-history-ancient-song-yuan` | 宋元经济与社会 | [范围卡](extension/points/gext-history-ancient-song-yuan.md) |
| 中国古代史 | 5 | `gext-history-ancient-ming-qing` | 明清统一多民族国家与近代前夜 | [范围卡](extension/points/gext-history-ancient-ming-qing.md) |
| 中国近现代史 | 6 | `gext-history-modern-late-qing` | 晚清列强侵略与近代化探索 | [范围卡](extension/points/gext-history-modern-late-qing.md) |
| 中国近现代史 | 7 | `gext-history-modern-republic` | 辛亥革命与中华民国 | [范围卡](extension/points/gext-history-modern-republic.md) |
| 中国近现代史 | 8 | `gext-history-modern-cpc` | 新民主主义革命与中国共产党 | [范围卡](extension/points/gext-history-modern-cpc.md) |
| 中国近现代史 | 9 | `gext-history-prc-socialism` | 中华人民共和国成立与社会主义建设 | [范围卡](extension/points/gext-history-prc-socialism.md) |
| 中国近现代史 | 10 | `gext-history-prc-reform` | 改革开放与新时代 | [范围卡](extension/points/gext-history-prc-reform.md) |
| 世界史 | 11 | `gext-history-world-ancient` | 古代世界文明与中古世界 | [范围卡](extension/points/gext-history-world-ancient.md) |
| 世界史 | 12 | `gext-history-world-modern` | 走向近代与资本主义制度确立 | [范围卡](extension/points/gext-history-world-modern.md) |
| 世界史 | 13 | `gext-history-world-industrial` | 工业革命、马克思主义与世界市场 | [范围卡](extension/points/gext-history-world-industrial.md) |
| 世界史 | 14 | `gext-history-world-wars` | 两次世界大战与冷战 | [范围卡](extension/points/gext-history-world-wars.md) |
| 世界史 | 15 | `gext-history-world-contemporary` | 当代世界发展与全球化 | [范围卡](extension/points/gext-history-world-contemporary.md) |
| 选择性必修专题 | 16 | `gext-history-institutions` | 国家制度与社会治理 | [范围卡](extension/points/gext-history-institutions.md) |
| 选择性必修专题 | 17 | `gext-history-economy-society` | 经济与社会生活 | [范围卡](extension/points/gext-history-economy-society.md) |
| 选择性必修专题 | 18 | `gext-history-culture-exchange` | 文化交流与传播 | [范围卡](extension/points/gext-history-culture-exchange.md) |
| 方法与论证 | 19 | `gext-history-methods` | 史料实证、历史解释与开放性论述 | [范围卡](extension/points/gext-history-methods.md) |

### 4.9 地理（`gext-geography`）

定位：覆盖新高考地理自然地理、人文地理、区域发展、资源环境与国家安全、地理信息技术与地理实践，强调区域认知、综合思维、图表判读和人地协调观。

高考对应：自然地理、人文地理、区域发展、资源、环境与国家安全、地理实践与信息技术

| 模块 | # | pointId | 知识点 | 范围卡 |
|---|---:|---|---|---|
| 自然地理 | 1 | `gext-geography-earth-motion` | 地球运动与地理意义 | [范围卡](extension/points/gext-geography-earth-motion.md) |
| 自然地理 | 2 | `gext-geography-atmosphere` | 大气受热过程与热力环流 | [范围卡](extension/points/gext-geography-atmosphere.md) |
| 自然地理 | 3 | `gext-geography-climate` | 大气环流与气候 | [范围卡](extension/points/gext-geography-climate.md) |
| 自然地理 | 4 | `gext-geography-weather` | 天气系统 | [范围卡](extension/points/gext-geography-weather.md) |
| 自然地理 | 5 | `gext-geography-water-ocean` | 水循环与洋流 | [范围卡](extension/points/gext-geography-water-ocean.md) |
| 自然地理 | 6 | `gext-geography-geomorphology` | 地质作用与地貌 | [范围卡](extension/points/gext-geography-geomorphology.md) |
| 自然地理 | 7 | `gext-geography-environment` | 自然环境的整体性与差异性 | [范围卡](extension/points/gext-geography-environment.md) |
| 自然地理 | 8 | `gext-geography-vegetation-soil` | 植被与土壤 | [范围卡](extension/points/gext-geography-vegetation-soil.md) |
| 自然地理 | 9 | `gext-geography-hazards` | 自然灾害与防灾减灾 | [范围卡](extension/points/gext-geography-hazards.md) |
| 人文地理 | 10 | `gext-geography-population` | 人口分布与迁移 | [范围卡](extension/points/gext-geography-population.md) |
| 人文地理 | 11 | `gext-geography-urban` | 城镇化与乡村聚落 | [范围卡](extension/points/gext-geography-urban.md) |
| 人文地理 | 12 | `gext-geography-industry` | 农业、工业与服务业区位 | [范围卡](extension/points/gext-geography-industry.md) |
| 人文地理 | 13 | `gext-geography-transport` | 交通运输与区域联系 | [范围卡](extension/points/gext-geography-transport.md) |
| 区域发展与国家安全 | 14 | `gext-geography-regional` | 区域发展与区域协调 | [范围卡](extension/points/gext-geography-regional.md) |
| 区域发展与国家安全 | 15 | `gext-geography-security` | 资源、环境与国家安全 | [范围卡](extension/points/gext-geography-security.md) |
| 地理实践与综合 | 16 | `gext-geography-practice` | 地理信息技术、图表判读与地理实践 | [范围卡](extension/points/gext-geography-practice.md) |

## 5. 题型与难度结构

每个扩展点 5 题：

| 后缀 | 题型 | 难度 | 说明 |
|---|---|---|---|
| `01` | `single` | `basic` | 基础单选，直接回忆或单步理解 |
| `02` | `single` | `standard` | 标准单选，理解与应用，干扰项有区分度 |
| `03` | `short` | `standard` | 标准简答，参考答案 + 评分要点 |
| `04` | `multi` | `standard` | 标准多选，2–3 个正确项，题干标注多选 |
| `05` | `single` 或 `short` | `challenge` | 挑战题，高考情境、材料分析、实验探究或综合推理 |

扩展题目总数 810 道；具体题型/难度分布与答案字母分布以 `extension/reports/VALIDATION.md` 为准。

## 6. 高分使用路径（建议）

1. **先定选科组合**：按所在省份的 3+1+2 / 3+3 规则，把语文、数学、英语 + 首选科目 + 两门再选科目作为主线；其余科目可按学业水平合格性考试或兴趣使用。
2. **按模块建立知识框架**：先读每个知识点的范围卡，掌握 `scope` 与 `keyPoints`；每科先过 `recommended=true` 的高频核心点，再补充常规与进阶点。
3. **每点完成 5 题闭环**：先做 `01`、`02`、`04` 检验概念与辨析，再做 `03` 检验规范表达与步骤，最后做 `05` 综合迁移；错题回到范围卡定位原因。
4. **阶段复盘**：按学科模块而非零散题号复习；对语文、英语写作，数学、物理、化学综合题，以及实验探究题，使用参考答案中的评分要点自查，并配合完整模拟卷与教师反馈。
5. **补足题库之外的训练**：英语听力需要音频输入与听说练习；语文、英语作文需要整篇限时写作与批改；高考真题、当地模拟卷和考试说明是最终校准依据。

## 7. 文件结构与交付

```text
senior/
  TAXONOMY.md                          # 本文件
  extension/
    README.md                          # 扩展包说明与交接
    AUTHORING-GUIDE.md                 # 写作、答案分布与验证契约
    taxonomy-plan.json                 # 分类、模块与知识点计划（源数据）
    taxonomy.json                      # 合并元数据后的机器可读分类（生成）
    workplan.json                      # 写作/验证分组与每点答案目标（内部计划）
    taxonomy/points/<pointId>.json     # 每个扩展点的范围元数据
    points/<pointId>.md                # 范围卡（由工具生成）
    tools/                             # 合并、校验、审计与文档生成工具
    bank/points/<pointId>.json         # 每个扩展点的 5 道题
    bank/<categoryId>.json             # 分类汇总（校验器生成，9 个）
    bank/senior-extension.json         # 全量扩展汇总（校验器生成）
    reports/VALIDATION.md              # 结构校验报告
    reports/verification/<pointId>.md  # 独立验证记录
    reports/SUMMARY.md                 # 交接总结
    reports/WORKLOG.md                 # 内部进度日志
```

## 8. 质量与维护

- **原创**：所有题目、材料与解析均为原创或充分改写，不复制教材、教辅、高考真题或网络题库；题目不含外部图片、链接、品牌、个人隐私和未公开的考试信息。
- **独立验证**：每个知识点由未参与写作的验证者先盲解再对照答案/解析，验证记录保存在 `extension/reports/verification/`。
- **结构校验**：`extension/tools/validate-extension.mjs` 校验分类/知识点覆盖、模块元数据、题目字段、答案规则、解析/评分要点、禁用表述与分布；要求 0 error。
- **与 v1 隔离**：扩展包使用 `gext-` 前缀与 `bankVersion: "v1-ext"`，不改变 v1 的 `bank/points/`、`points/`、`_shared/` 和共享校验器结果。是否并入 App 内容版本、如何映射新学科，由后续开发/内容汇总统一决定。
- **后续扩展**：可在 `taxonomy-plan.json` 中追加知识点与分类，沿用同一元数据与 5 题结构；新增内容须重新走独立验证与校验。
