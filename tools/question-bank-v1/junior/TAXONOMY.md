# 理阶初中全科扩展题库分类与扩展方案（TAXONOMY）

> 版本：jext-1.0 · 日期：2027-01-01  
> 范围：初中（`junior`）学段；在既定 v1 种子题库（8 个学科工作区 / 35 个知识点 / 105 题）之外，补充一套覆盖义务教育初中阶段全科的独立扩展包。  
> 边界：`_shared/`、8 个 v1 工作区的 `points/` 与 `bank/points/`、共享校验器均保持不变；扩展内容独立存放在 `junior/extension/`。
> 知识网络（网状关联）方案：[KNOWLEDGE-GRAPH.md](KNOWLEDGE-GRAPH.md)（方案层；关系边尚未批量标注）。

## 1. 为什么做全科扩展

v1 种子题库覆盖了数学、物理、生物、化学、天文与地球、经济与决策、学习与心理、计算机与逻辑 8 个方向，但知识点数量较少，且缺少语文、英语、道德与法治、历史、地理等初中核心学科的系统覆盖。为满足初中阶段全科学习和中考复习需要，本扩展包：

1. 按国家义务教育课程方案所列学科组织分类，覆盖 15 个分类：语文、数学、英语、道德与法治、历史、地理、物理、化学、生物、信息科技、科学、体育与健康、艺术、劳动、综合实践；
2. 在每个分类下按初中课程与中考常见模块细分知识点，共 134 个扩展点；
3. 每个扩展点编写 5 道原创题（基础单选、标准单选、标准简答、标准多选、挑战题），共 670 道扩展题；
4. 走与 v1 相同的“写手自检 + 未参与写作者独立复核 + 结构校验 + 修复闭环”流程。

与 v1 合计：初中阶段 **169 个知识点 / 775 道题**（v1 35 点 105 题 + 扩展 134 点 670 题）。

## 2. 设计依据与范围口径

- [教育部关于印发义务教育课程方案和课程标准（2022年版）的通知](https://www.gov.cn/zhengce/zhengceku/2022-04/21/content_5686535.htm)：国家课程设置涵盖道德与法治、语文、数学、外语、历史、地理、科学、物理、化学、生物学、信息科技、体育与健康、艺术、劳动、综合实践活动；本扩展包据此覆盖初中阶段全科范围，并参考各地中考常见模块组织知识点。

- 本扩展包按“学科 → 知识模块 → 扩展知识点”的三层结构组织，模块名称与顺序参考初中课程标准和中考复习中的常见分类，但均由本团队自行编写范围卡和题目，不复制任何教材、教辅、考试真题或网络题库。
- 各地中考的考试科目、分值、题型与范围不同：语文、数学、英语、道德与法治、历史、地理、物理、化学、生物是初中阶段的主要文化学科；信息科技、体育与健康、艺术、劳动、综合实践在部分地区以考查、实验操作、过程性评价或综合素质评价方式实施。本包均提供基础与标准内容，具体中考要求以当地考试说明为准。
- “科学”分类面向初中跨学科科学与探究实践，不替代物理、化学、生物、地理的分科知识；两者可互相参照。
- 每个知识点的具体范围、核心要点和“不考查”边界，以 `extension/points/<pointId>.md` 范围卡与 `extension/taxonomy/points/<pointId>.json` 元数据为准。

## 3. 分类总览

| 分类 | ID | 扩展点 | 题目 | v1 关联 | 定位 |
|---|---|---:|---:|---|---|
| 语文 | `jext-chinese` | 12 | 60 | 新增 | 覆盖初中语文积累与运用、古诗文阅读、现代文阅读和写作四大板块，对应中考语文基础知识、阅读理解与表达能力的核心要求。 |
| 数学 | `jext-math` | 16 | 80 | `junior-math` | 系统覆盖初中数学数与代数、图形与几何、统计与概率、综合与实践四条主线，强调运算、推理、建模与中考综合应用。 |
| 英语 | `jext-english` | 12 | 60 | 新增 | 覆盖初中英语语音词汇、语法、听说交际、阅读理解和书面表达，对应中考英语基础语法、完形阅读与写作的核心题型。 |
| 道德与法治 | `jext-morality` | 10 | 50 | 新增 | 围绕初中道德与法治的成长、交往、法治、国情与世界五大主题，覆盖中考常见的价值判断、法律理解、材料分析与实践探究。 |
| 历史 | `jext-history` | 12 | 60 | 新增 | 按时间顺序覆盖中国古代史、中国近现代史、中华人民共和国史和世界史，突出时序定位、史料实证与因果分析等中考历史核心能力。 |
| 地理 | `jext-geography` | 10 | 50 | `junior-earth` | 覆盖地球与地图、世界地理、中国地理和人地协调发展，训练区域认知、综合思维、地理实践力与读图分析能力。 |
| 物理 | `jext-physics` | 12 | 60 | `junior-physics` | 覆盖初中物理力学、热学、光学、声学和电学核心内容，重视概念理解、实验探究、图像分析与中考综合计算。 |
| 化学 | `jext-chemistry` | 10 | 50 | `junior-chemistry` | 覆盖初中化学物质构成、化学变化、常见物质、化学计算与实验探究，突出宏观辨识、微观理解、符号表征和证据推理。 |
| 生物 | `jext-biology` | 10 | 50 | `junior-biology` | 覆盖细胞、生物体结构层次、绿色植物、人体生理、遗传进化、生态系统与生物技术，突出生命观念、科学思维和探究实践。 |
| 信息科技 | `jext-it` | 8 | 40 | `junior-tech` | 覆盖数据编码、算法与程序、网络与安全、物联网与人工智能，强调计算思维、数字化学习与信息社会责任。 |
| 科学 | `jext-science` | 4 | 20 | 新增 | 面向初中科学探究与跨学科实践，覆盖问题提出、实验设计、测量误差、数据处理与工程实践，衔接物理、化学、生物和地理学习。 |
| 体育与健康 | `jext-pe` | 4 | 20 | 新增 | 覆盖体能发展、运动技能、损伤预防与健康生活方式，帮助学生理解中考体育项目训练原则和终身体育所需的基础知识。 |
| 艺术 | `jext-art` | 6 | 30 | 新增 | 融合音乐与美术的核心基础知识、欣赏方法与创意实践，强调审美感知、艺术表现和文化理解。 |
| 劳动 | `jext-labor` | 4 | 20 | 新增 | 覆盖日常生活劳动、生产劳动和服务性劳动，强调劳动安全、规范操作、劳动习惯与职业启蒙。 |
| 综合实践 | `jext-practice` | 4 | 20 | 新增 | 覆盖研究性学习与项目式实践的全过程，训练选题、调研、实施、表达与反思能力，可与其他学科知识综合运用。 |
| **合计** | **15 类** | **134** | **670** | — | — |

## 4. 扩展知识点清单

### 4.1 语文（`jext-chinese`）

定位：覆盖初中语文积累与运用、古诗文阅读、现代文阅读和写作四大板块，对应中考语文基础知识、阅读理解与表达能力的核心要求。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-chinese-pronunciation` | 字音字形与书写规范 | [范围卡](extension/points/jext-chinese-pronunciation.md) |
| 2 | `jext-chinese-vocabulary` | 词语、成语与近义辨析 | [范围卡](extension/points/jext-chinese-vocabulary.md) |
| 3 | `jext-chinese-sentence` | 病句辨析与修改 | [范围卡](extension/points/jext-chinese-sentence.md) |
| 4 | `jext-chinese-punctuation-rhetoric` | 标点符号与修辞手法 | [范围卡](extension/points/jext-chinese-punctuation-rhetoric.md) |
| 5 | `jext-chinese-literary-culture` | 文学文化常识与名著阅读 | [范围卡](extension/points/jext-chinese-literary-culture.md) |
| 6 | `jext-chinese-classics-recitation` | 古诗文默写与名句理解 | [范围卡](extension/points/jext-chinese-classics-recitation.md) |
| 7 | `jext-chinese-classical-reading` | 文言实词、虚词与翻译 | [范围卡](extension/points/jext-chinese-classical-reading.md) |
| 8 | `jext-chinese-poetry-appreciation` | 古诗词鉴赏 | [范围卡](extension/points/jext-chinese-poetry-appreciation.md) |
| 9 | `jext-chinese-narrative-reading` | 记叙文阅读 | [范围卡](extension/points/jext-chinese-narrative-reading.md) |
| 10 | `jext-chinese-expository-reading` | 说明文与非连续性文本阅读 | [范围卡](extension/points/jext-chinese-expository-reading.md) |
| 11 | `jext-chinese-argumentative-reading` | 议论文阅读 | [范围卡](extension/points/jext-chinese-argumentative-reading.md) |
| 12 | `jext-chinese-writing` | 写作与语言综合运用 | [范围卡](extension/points/jext-chinese-writing.md) |

### 4.2 数学（`jext-math`）

定位：系统覆盖初中数学数与代数、图形与几何、统计与概率、综合与实践四条主线，强调运算、推理、建模与中考综合应用。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-math-real-numbers` | 有理数与实数 | [范围卡](extension/points/jext-math-real-numbers.md) |
| 2 | `jext-math-integral-expressions` | 整式与因式分解 | [范围卡](extension/points/jext-math-integral-expressions.md) |
| 3 | `jext-math-fractions-radicals` | 分式与二次根式 | [范围卡](extension/points/jext-math-fractions-radicals.md) |
| 4 | `jext-math-equations` | 方程与方程组 | [范围卡](extension/points/jext-math-equations.md) |
| 5 | `jext-math-inequalities` | 不等式与不等式组 | [范围卡](extension/points/jext-math-inequalities.md) |
| 6 | `jext-math-linear-functions` | 一次函数 | [范围卡](extension/points/jext-math-linear-functions.md) |
| 7 | `jext-math-inverse-proportion` | 反比例函数 | [范围卡](extension/points/jext-math-inverse-proportion.md) |
| 8 | `jext-math-quadratic-functions` | 二次函数 | [范围卡](extension/points/jext-math-quadratic-functions.md) |
| 9 | `jext-math-triangles-congruence` | 三角形与全等 | [范围卡](extension/points/jext-math-triangles-congruence.md) |
| 10 | `jext-math-pythagorean` | 勾股定理与直角三角形 | [范围卡](extension/points/jext-math-pythagorean.md) |
| 11 | `jext-math-similarity-trigonometry` | 相似三角形与锐角三角函数 | [范围卡](extension/points/jext-math-similarity-trigonometry.md) |
| 12 | `jext-math-quadrilaterals` | 四边形 | [范围卡](extension/points/jext-math-quadrilaterals.md) |
| 13 | `jext-math-circles` | 圆 | [范围卡](extension/points/jext-math-circles.md) |
| 14 | `jext-math-transformations-views` | 图形变换与视图投影 | [范围卡](extension/points/jext-math-transformations-views.md) |
| 15 | `jext-math-statistics-probability` | 统计与概率 | [范围卡](extension/points/jext-math-statistics-probability.md) |
| 16 | `jext-math-modeling` | 数学建模与综合应用 | [范围卡](extension/points/jext-math-modeling.md) |

### 4.3 英语（`jext-english`）

定位：覆盖初中英语语音词汇、语法、听说交际、阅读理解和书面表达，对应中考英语基础语法、完形阅读与写作的核心题型。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-english-phonetics-vocabulary` | 语音、词汇与拼读 | [范围卡](extension/points/jext-english-phonetics-vocabulary.md) |
| 2 | `jext-english-nouns-pronouns` | 名词、代词与冠词 | [范围卡](extension/points/jext-english-nouns-pronouns.md) |
| 3 | `jext-english-adjectives-adverbs` | 形容词、副词与介词 | [范围卡](extension/points/jext-english-adjectives-adverbs.md) |
| 4 | `jext-english-verb-tenses` | 动词时态与语态 | [范围卡](extension/points/jext-english-verb-tenses.md) |
| 5 | `jext-english-modal-nonfinite` | 情态动词与非谓语动词 | [范围卡](extension/points/jext-english-modal-nonfinite.md) |
| 6 | `jext-english-sentence-patterns` | 句子成分与基本句型 | [范围卡](extension/points/jext-english-sentence-patterns.md) |
| 7 | `jext-english-complex-sentences` | 并列句与复合句 | [范围卡](extension/points/jext-english-complex-sentences.md) |
| 8 | `jext-english-cloze` | 完形填空 | [范围卡](extension/points/jext-english-cloze.md) |
| 9 | `jext-english-reading` | 阅读理解 | [范围卡](extension/points/jext-english-reading.md) |
| 10 | `jext-english-dialogue` | 补全对话与情景交际 | [范围卡](extension/points/jext-english-dialogue.md) |
| 11 | `jext-english-task-reading` | 任务型阅读与信息转换 | [范围卡](extension/points/jext-english-task-reading.md) |
| 12 | `jext-english-writing` | 书面表达 | [范围卡](extension/points/jext-english-writing.md) |

### 4.4 道德与法治（`jext-morality`）

定位：围绕初中道德与法治的成长、交往、法治、国情与世界五大主题，覆盖中考常见的价值判断、法律理解、材料分析与实践探究。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-morality-growth` | 青春成长与自我认识 | [范围卡](extension/points/jext-morality-growth.md) |
| 2 | `jext-morality-relationships` | 友谊、师生与家庭交往 | [范围卡](extension/points/jext-morality-relationships.md) |
| 3 | `jext-morality-life-emotions` | 生命教育与情绪管理 | [范围卡](extension/points/jext-morality-life-emotions.md) |
| 4 | `jext-morality-collective-rules` | 集体生活、规则与社会秩序 | [范围卡](extension/points/jext-morality-collective-rules.md) |
| 5 | `jext-morality-law-constitution` | 法律基础与宪法 | [范围卡](extension/points/jext-morality-law-constitution.md) |
| 6 | `jext-morality-rights-obligations` | 公民权利与义务 | [范围卡](extension/points/jext-morality-rights-obligations.md) |
| 7 | `jext-morality-state-governance` | 国家机构与民主法治 | [范围卡](extension/points/jext-morality-state-governance.md) |
| 8 | `jext-morality-culture-ecology` | 文化自信与生态文明 | [范围卡](extension/points/jext-morality-culture-ecology.md) |
| 9 | `jext-morality-development-innovation` | 富强发展与创新驱动 | [范围卡](extension/points/jext-morality-development-innovation.md) |
| 10 | `jext-morality-world-future` | 世界舞台与中国担当 | [范围卡](extension/points/jext-morality-world-future.md) |

### 4.5 历史（`jext-history`）

定位：按时间顺序覆盖中国古代史、中国近现代史、中华人民共和国史和世界史，突出时序定位、史料实证与因果分析等中考历史核心能力。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-history-ancient-1` | 史前时期与夏商周 | [范围卡](extension/points/jext-history-ancient-1.md) |
| 2 | `jext-history-ancient-2` | 春秋战国与秦汉 | [范围卡](extension/points/jext-history-ancient-2.md) |
| 3 | `jext-history-ancient-3` | 三国两晋南北朝与隋唐 | [范围卡](extension/points/jext-history-ancient-3.md) |
| 4 | `jext-history-ancient-4` | 宋元明清 | [范围卡](extension/points/jext-history-ancient-4.md) |
| 5 | `jext-history-modern-1` | 列强侵略与近代化探索 | [范围卡](extension/points/jext-history-modern-1.md) |
| 6 | `jext-history-modern-2` | 辛亥革命与新民主主义革命 | [范围卡](extension/points/jext-history-modern-2.md) |
| 7 | `jext-history-modern-3` | 抗日战争与解放战争 | [范围卡](extension/points/jext-history-modern-3.md) |
| 8 | `jext-history-prc-1` | 新中国成立与社会主义建设 | [范围卡](extension/points/jext-history-prc-1.md) |
| 9 | `jext-history-prc-2` | 改革开放与中国特色社会主义 | [范围卡](extension/points/jext-history-prc-2.md) |
| 10 | `jext-history-world-1` | 古代亚非欧文明与中古世界 | [范围卡](extension/points/jext-history-world-1.md) |
| 11 | `jext-history-world-2` | 走向近代、资本主义制度与工业革命 | [范围卡](extension/points/jext-history-world-2.md) |
| 12 | `jext-history-world-3` | 两次世界大战、冷战与当代世界 | [范围卡](extension/points/jext-history-world-3.md) |

### 4.6 地理（`jext-geography`）

定位：覆盖地球与地图、世界地理、中国地理和人地协调发展，训练区域认知、综合思维、地理实践力与读图分析能力。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-geography-earth-map` | 地球与地图 | [范围卡](extension/points/jext-geography-earth-map.md) |
| 2 | `jext-geography-land-sea` | 陆地和海洋 | [范围卡](extension/points/jext-geography-land-sea.md) |
| 3 | `jext-geography-weather-climate` | 天气与气候 | [范围卡](extension/points/jext-geography-weather-climate.md) |
| 4 | `jext-geography-world-regions` | 世界居民、大洲与地区 | [范围卡](extension/points/jext-geography-world-regions.md) |
| 5 | `jext-geography-china-territory` | 中国疆域、人口与民族 | [范围卡](extension/points/jext-geography-china-territory.md) |
| 6 | `jext-geography-china-terrain` | 中国地形、地势与气候 | [范围卡](extension/points/jext-geography-china-terrain.md) |
| 7 | `jext-geography-china-rivers` | 中国河流、湖泊与自然灾害 | [范围卡](extension/points/jext-geography-china-rivers.md) |
| 8 | `jext-geography-china-resources` | 中国自然资源与经济发展 | [范围卡](extension/points/jext-geography-china-resources.md) |
| 9 | `jext-geography-china-regions` | 中国区域差异与区域发展 | [范围卡](extension/points/jext-geography-china-regions.md) |
| 10 | `jext-geography-sustainability` | 人地协调与地理实践 | [范围卡](extension/points/jext-geography-sustainability.md) |

### 4.7 物理（`jext-physics`）

定位：覆盖初中物理力学、热学、光学、声学和电学核心内容，重视概念理解、实验探究、图像分析与中考综合计算。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-physics-motion` | 机械运动与参照物 | [范围卡](extension/points/jext-physics-motion.md) |
| 2 | `jext-physics-sound` | 声现象 | [范围卡](extension/points/jext-physics-sound.md) |
| 3 | `jext-physics-thermal` | 物态变化与内能 | [范围卡](extension/points/jext-physics-thermal.md) |
| 4 | `jext-physics-optics` | 光现象与透镜 | [范围卡](extension/points/jext-physics-optics.md) |
| 5 | `jext-physics-mass-density` | 质量与密度 | [范围卡](extension/points/jext-physics-mass-density.md) |
| 6 | `jext-physics-force-motion` | 力、运动和力 | [范围卡](extension/points/jext-physics-force-motion.md) |
| 7 | `jext-physics-pressure-buoyancy` | 压强与浮力 | [范围卡](extension/points/jext-physics-pressure-buoyancy.md) |
| 8 | `jext-physics-work-energy` | 功、机械能与简单机械 | [范围卡](extension/points/jext-physics-work-energy.md) |
| 9 | `jext-physics-circuits` | 电流、电路与电压电阻 | [范围卡](extension/points/jext-physics-circuits.md) |
| 10 | `jext-physics-ohm-power` | 欧姆定律与电功率 | [范围卡](extension/points/jext-physics-ohm-power.md) |
| 11 | `jext-physics-electromagnetism` | 电与磁、信息与能源 | [范围卡](extension/points/jext-physics-electromagnetism.md) |
| 12 | `jext-physics-experiments` | 物理实验与科学探究 | [范围卡](extension/points/jext-physics-experiments.md) |

### 4.8 化学（`jext-chemistry`）

定位：覆盖初中化学物质构成、化学变化、常见物质、化学计算与实验探究，突出宏观辨识、微观理解、符号表征和证据推理。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-chemistry-matter-oxygen` | 物质的变化、空气与氧气 | [范围卡](extension/points/jext-chemistry-matter-oxygen.md) |
| 2 | `jext-chemistry-particles-elements` | 分子、原子与元素 | [范围卡](extension/points/jext-chemistry-particles-elements.md) |
| 3 | `jext-chemistry-water-solutions` | 水与溶液 | [范围卡](extension/points/jext-chemistry-water-solutions.md) |
| 4 | `jext-chemistry-equations-mass` | 化学方程式与质量守恒 | [范围卡](extension/points/jext-chemistry-equations-mass.md) |
| 5 | `jext-chemistry-carbon` | 碳和碳的氧化物 | [范围卡](extension/points/jext-chemistry-carbon.md) |
| 6 | `jext-chemistry-metals` | 金属与金属材料 | [范围卡](extension/points/jext-chemistry-metals.md) |
| 7 | `jext-chemistry-acids-bases` | 常见的酸和碱 | [范围卡](extension/points/jext-chemistry-acids-bases.md) |
| 8 | `jext-chemistry-salts` | 盐、化肥与酸碱盐综合 | [范围卡](extension/points/jext-chemistry-salts.md) |
| 9 | `jext-chemistry-life-materials` | 化学与生活、材料与能源 | [范围卡](extension/points/jext-chemistry-life-materials.md) |
| 10 | `jext-chemistry-experiments` | 化学实验、计算与探究 | [范围卡](extension/points/jext-chemistry-experiments.md) |

### 4.9 生物（`jext-biology`）

定位：覆盖细胞、生物体结构层次、绿色植物、人体生理、遗传进化、生态系统与生物技术，突出生命观念、科学思维和探究实践。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-biology-cells-levels` | 细胞与生物体结构层次 | [范围卡](extension/points/jext-biology-cells-levels.md) |
| 2 | `jext-biology-ecosystems` | 生物与环境、生态系统 | [范围卡](extension/points/jext-biology-ecosystems.md) |
| 3 | `jext-biology-plants` | 绿色植物的类群与生活 | [范围卡](extension/points/jext-biology-plants.md) |
| 4 | `jext-biology-photosynthesis-respiration` | 光合作用与呼吸作用 | [范围卡](extension/points/jext-biology-photosynthesis-respiration.md) |
| 5 | `jext-biology-human-nutrition-respiration` | 人体营养、呼吸与循环 | [范围卡](extension/points/jext-biology-human-nutrition-respiration.md) |
| 6 | `jext-biology-human-regulation` | 人体排泄、神经与激素调节 | [范围卡](extension/points/jext-biology-human-regulation.md) |
| 7 | `jext-biology-reproduction-development` | 生殖、发育与青春期 | [范围卡](extension/points/jext-biology-reproduction-development.md) |
| 8 | `jext-biology-genetics-evolution` | 遗传、变异与生物进化 | [范围卡](extension/points/jext-biology-genetics-evolution.md) |
| 9 | `jext-biology-microbes-biotech` | 微生物、生物技术与健康生活 | [范围卡](extension/points/jext-biology-microbes-biotech.md) |
| 10 | `jext-biology-biodiversity` | 生物多样性、分类与保护 | [范围卡](extension/points/jext-biology-biodiversity.md) |

### 4.10 信息科技（`jext-it`）

定位：覆盖数据编码、算法与程序、网络与安全、物联网与人工智能，强调计算思维、数字化学习与信息社会责任。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-it-data-encoding` | 数据、编码与数字表示 | [范围卡](extension/points/jext-it-data-encoding.md) |
| 2 | `jext-it-algorithm-flowchart` | 算法与流程图 | [范围卡](extension/points/jext-it-algorithm-flowchart.md) |
| 3 | `jext-it-programming-basics` | 变量、数据类型与顺序结构 | [范围卡](extension/points/jext-it-programming-basics.md) |
| 4 | `jext-it-control-structures` | 分支、循环与程序调试 | [范围卡](extension/points/jext-it-control-structures.md) |
| 5 | `jext-it-data-structures` | 列表、字符串与模块化 | [范围卡](extension/points/jext-it-data-structures.md) |
| 6 | `jext-it-network` | 互联网、IP 地址与网络协议 | [范围卡](extension/points/jext-it-network.md) |
| 7 | `jext-it-security` | 密码、加密与网络安全 | [范围卡](extension/points/jext-it-security.md) |
| 8 | `jext-it-intelligent-systems` | 物联网、人工智能与信息社会责任 | [范围卡](extension/points/jext-it-intelligent-systems.md) |

### 4.11 科学（`jext-science`）

定位：面向初中科学探究与跨学科实践，覆盖问题提出、实验设计、测量误差、数据处理与工程实践，衔接物理、化学、生物和地理学习。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-science-inquiry` | 科学探究与问题提出 | [范围卡](extension/points/jext-science-inquiry.md) |
| 2 | `jext-science-measurement` | 测量、误差与实验规范 | [范围卡](extension/points/jext-science-measurement.md) |
| 3 | `jext-science-data` | 数据处理、图像与证据推理 | [范围卡](extension/points/jext-science-data.md) |
| 4 | `jext-science-engineering` | 跨学科实践与工程设计 | [范围卡](extension/points/jext-science-engineering.md) |

### 4.12 体育与健康（`jext-pe`）

定位：覆盖体能发展、运动技能、损伤预防与健康生活方式，帮助学生理解中考体育项目训练原则和终身体育所需的基础知识。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-pe-fitness` | 体能发展与运动负荷 | [范围卡](extension/points/jext-pe-fitness.md) |
| 2 | `jext-pe-track-ball` | 田径与球类运动技能 | [范围卡](extension/points/jext-pe-track-ball.md) |
| 3 | `jext-pe-injury-health` | 运动损伤预防与急救 | [范围卡](extension/points/jext-pe-injury-health.md) |
| 4 | `jext-pe-healthy-life` | 健康生活方式与心理调适 | [范围卡](extension/points/jext-pe-healthy-life.md) |

### 4.13 艺术（`jext-art`）

定位：融合音乐与美术的核心基础知识、欣赏方法与创意实践，强调审美感知、艺术表现和文化理解。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-art-music-theory` | 音乐基础与识谱 | [范围卡](extension/points/jext-art-music-theory.md) |
| 2 | `jext-art-music-appreciation` | 中外音乐欣赏 | [范围卡](extension/points/jext-art-music-appreciation.md) |
| 3 | `jext-art-visual-elements` | 美术造型、色彩与构图 | [范围卡](extension/points/jext-art-visual-elements.md) |
| 4 | `jext-art-chinese-art` | 中国画、书法与传统工艺 | [范围卡](extension/points/jext-art-chinese-art.md) |
| 5 | `jext-art-world-art` | 世界美术与设计鉴赏 | [范围卡](extension/points/jext-art-world-art.md) |
| 6 | `jext-art-creativity` | 艺术表现与创意实践 | [范围卡](extension/points/jext-art-creativity.md) |

### 4.14 劳动（`jext-labor`）

定位：覆盖日常生活劳动、生产劳动和服务性劳动，强调劳动安全、规范操作、劳动习惯与职业启蒙。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-labor-daily-cooking` | 生活劳动与营养烹饪 | [范围卡](extension/points/jext-labor-daily-cooking.md) |
| 2 | `jext-labor-home-maintenance` | 家居整理与常见工具使用 | [范围卡](extension/points/jext-labor-home-maintenance.md) |
| 3 | `jext-labor-planting-craft` | 种植养护与手工制作 | [范围卡](extension/points/jext-labor-planting-craft.md) |
| 4 | `jext-labor-service-career` | 服务性劳动与职业体验 | [范围卡](extension/points/jext-labor-service-career.md) |

### 4.15 综合实践（`jext-practice`）

定位：覆盖研究性学习与项目式实践的全过程，训练选题、调研、实施、表达与反思能力，可与其他学科知识综合运用。

| # | pointId | 知识点 | 范围卡 |
|---:|---|---|---|
| 1 | `jext-practice-topic-design` | 选题与方案设计 | [范围卡](extension/points/jext-practice-topic-design.md) |
| 2 | `jext-practice-research-methods` | 访谈、问卷与信息搜集 | [范围卡](extension/points/jext-practice-research-methods.md) |
| 3 | `jext-practice-implementation` | 实施、安全与团队协作 | [范围卡](extension/points/jext-practice-implementation.md) |
| 4 | `jext-practice-presentation` | 成果表达、展示与反思 | [范围卡](extension/points/jext-practice-presentation.md) |

## 5. 题型与难度结构

每个扩展点 5 题：

| 后缀 | 题型 | 难度 | 说明 |
|---|---|---|---|
| `01` | `single` | `basic` | 基础单选，直接回忆或单步理解 |
| `02` | `single` | `standard` | 标准单选，理解与应用，干扰项有区分度 |
| `03` | `short` | `standard` | 标准简答，参考答案 + 评分要点 |
| `04` | `multi` | `standard` | 标准多选，2–3 个正确项，题干标注多选 |
| `05` | `single` 或 `short` | `challenge` | 挑战题，中考情境、材料分析、实验探究或综合推理 |

扩展题目总数 670 道；具体题型/难度分布与答案字母分布以 `extension/reports/VALIDATION.md` 为准。

## 6. 文件结构与交付

```text
junior/
  TAXONOMY.md                          # 本文件
  extension/
    README.md                          # 扩展包说明与交接
    AUTHORING-GUIDE.md                 # 写作、答案分布与验证契约
    taxonomy-plan.json                 # 分类与知识点计划（源数据）
    taxonomy.json                      # 合并元数据后的机器可读分类（生成）
    taxonomy/points/<pointId>.json     # 每个扩展点的范围元数据
    points/<pointId>.md                # 范围卡（由工具生成）
    tools/                             # 合并、校验、审计与文档生成工具
    bank/points/<pointId>.json         # 每个扩展点的 5 道题
    bank/<categoryId>.json             # 分类汇总（校验器生成）
    bank/junior-extension.json         # 全量扩展汇总（校验器生成）
    reports/VALIDATION.md              # 结构校验报告
    reports/verification/<pointId>.md  # 独立验证记录
    reports/SUMMARY.md                 # 交接总结
```

## 7. 质量与维护

- **原创**：所有题目、材料与解析均为本扩展包原创或充分改写，不复制教材/真题/网络题；题目不含外部图片、链接、品牌和个人隐私。
- **独立验证**：每个知识点由未参与写作的验证者先盲解再对照答案/解析，验证记录保存在 `extension/reports/verification/`。
- **结构校验**：`extension/tools/validate-extension.mjs` 校验分类/知识点覆盖、元数据、题目字段、答案规则、解析/评分要点、禁用表述与分布；要求 0 error。
- **与 v1 隔离**：扩展包使用 `jext-` 前缀与 `bankVersion: "v1-ext"`，不改变 v1 的 `bank/points/`、`points/`、`_shared/` 和共享校验器结果。是否并入 App 内容版本、如何映射新学科，由后续开发/内容汇总统一决定。
- **后续扩展**：可在 `taxonomy-plan.json` 中追加知识点与分类，沿用同一元数据与 5 题结构；新增内容须重新走独立验证与校验。
