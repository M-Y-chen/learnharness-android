# 初中知识体系持续补充日志

> 用途：记录每轮“广度 / 宽度 / 知识点”盘点、补充、验证与遗留事项。  
> 操作手册：`outline/EXPANSION-GUIDE.md`。  
> 统计口径与明细：`reports/BREADTH-AUDIT.md`、`outline.json`、`fine-points.json`。

## 2027-01-01 · 初始化（基线，非补充批次）

- 初始基线：**15 个分类 / 17 个方向 / 134 个锚点 / 1004 个细考点**（`jfine-*`）；题库为 v1 35 点 105 题 + 扩展 134 点 670 题（本任务不修改）；第一阶段关系图 169 节点 / 310 边（本任务不修改）。
- 当前配额：分类余量合计 **26** 点；单锚点 4–9 点（上限 10）；尚无达到单锚点上限的锚点。
- 盘点工具：`outline/tools/audit-breadth.mjs`（输出 `reports/BREADTH-AUDIT.md`）；校验/构建仍使用 `validate-outline.mjs`、`build-outline.mjs`、`audit-outline.mjs`、`audit-verification.mjs`、`build-summary.mjs`。
- 题目策略：题目为可选项，候选题只记入 `reports/EXPANSION-QUESTIONS.md`（未创建则按需创建），不直接进入 670/105 题库。
- 本轮未做外部比对与新增；首次定时运行应从“2022 年义务教育课程标准 / 现行教材 / 中考考试说明”开始做缺口比对，并按 `EXPANSION-GUIDE.md` 第 7 节完成闭环。
- 待办：首次运行先判断是否需要扩充分配额（当前余量仅 26 点），再决定本批补点范围；不得为凑数扩配额或硬加细点。

## 2027-01-01 · 定时任务创建

- 任务 ID：`schedule-3e96e3a0-d48f-42cb-9178-ec2415ed757b`；标题：初中知识体系持续补充（广度/宽度/知识点）。
- 运行节奏：每天 03:30（Asia/Shanghai），首次 2027-01-02 03:30；独立专用会话（`new_once`，新会话保留连续上下文）；下一轮起按 `EXPANSION-GUIDE.md` 执行。
- 初期范围：初中（`junior`）知识体系的 `outline` 细考点；题目为可选候选题池；v1、`extension/` 题库、第一阶段关系图冻结，不在日常任务中改动。

## 2027-01-01 · 第一轮实际补充（广度 / 宽度 / 点数）

> 触发：用户已授权“现在就开始补充”，并明确会离开一段时间、不要提问。本轮先于定时任务首跑（2027-01-02 03:30）手动执行第一轮；后续由 `schedule-3e96e3a0-d48f-42cb-9178-ec2415ed757b` 接续。

### 1. 本轮结果

- 细考点：**1004 → 1077（+73）**，覆盖 **15 个分类、61 个锚点**；134 个锚点全部保留，每锚点 4–10 点，**15 个锚点达到 10 点上限**。
- 分类配额：分类允许区间由合计 930–1030 扩充为 **1047–1107**；目标 1000→1077；分类余量合计 **26→75**；单锚点上限仍为 10；未删除、合并或改写既有细点。
- 范围同步：按 `EXPANSION-GUIDE.md` v1.1 §3 受限例外，为 **47 个锚点**追加本轮新增点所需的最小 `scope` 说明；只改 scope，锚点 ID/标题/summary/keyPoints/avoid/aliases 未改；逐条见 [EXPANSION-SCOPE-SYNC.md](EXPANSION-SCOPE-SYNC.md)。
- 校验：`validate-outline.mjs` **PASS（0 error / 0 warning）**，15/15 分类、134/134 锚点、1077 点；`audit-outline`、`audit-verification` 通过；扩展层 **134 锚点 / 670 题** 校验通过，题库/旧验证记录/v1/关系图哈希未变。
- 独立验证：**7 组独立验证，73/73 新增细点通过，15/15 分类验证记录含增量复核**；范围同步与冻结层另有独立报告 [EXPANSION-SCOPE-REVIEW.md](EXPANSION-SCOPE-REVIEW.md)。
- 题目：本轮**未收集候选题**（0 个候选；按用户要求与指南，题目为可选项，不阻塞知识点补充；未写入 670/105 题库）。
- 新锚点/范围提案：**52 个新增锚点/方向提案 + 16 个现有锚点范围扩展提案**，全部待批，见 [EXPANSION-PROPOSALS.json](EXPANSION-PROPOSALS.json)；均未并入 `extension/` 或 `graph/`。
- 机器可读交付与清单：[EXPANSION-ROUND-1.json](EXPANSION-ROUND-1.json)（73 个新增点、47 条 scope 同步、配额变化、验证状态）。

### 2. 外部依据、缺口与新增细点

本轮以《义务教育课程方案和课程标准（2022 年版）》各学科课标、现行教材（重点为 2024 修订版统编/人教版，兼顾主流版本公共内容）、中考/学业水平考试常见考法为依据，重点补齐三类缺口：

1. **2024 修订教材新增或强化、旧范围卡/细点未承载的内容**：历史东汉兴衰、隋唐科技与思想、明清社会经济、中法战争与台湾建省、20 世纪 50 年代外交、苏联改革与东欧剧变；道法自尊、中华优秀传统文化核心思想理念与人文精神、中央军委；英语 as...as 等。
2. **2022 课标明确、旧 scope 只写一半或未落到细点的内容**：物理必做实验、分子动理论与扩散、流体压强与流速、伏安法测电阻；化学化合/分解反应、元素周期表；数学乘法公式几何背景、二次函数系数与近似解、三角形三线与重心稳定性；语文议论文写作、名著专题探究；地理五带、亚洲/西亚、海洋权益、地理实验等。
3. **中考/学业水平高频且能由现有锚点承载的易错重点**：数学黄金分割、信息科技列表/字符串方法、枚举法、域名与 URL、艺术梅兰芳/聂耳/山水画、劳动食材储存与家电保养、综合实践文献检索等。

### 2.1 分类摘要

| 分类 | 新增 | 点数变化 | 涉及锚点数 | 主要内容 | 依据要点 |
|---|---:|---|---:|---|---|
| 语文（`jext-chinese`） | 5 | 87→92 | 5 | 叙述人称与视角；简单议论文写作；名著专题探究与跨作品比较；说明文开头与引用材料；概念并列不当、主客颠倒、前后矛盾 | 2022 语文课标第四学段“阅读与鉴赏”“表达与交流”“整本书阅读”；统编教材九上议论文写作序列、九上/九下小说叙事视角、名著导读；中考记叙文/说明文/病句常见考法 |
| 数学（`jext-math`） | 6 | 102→108 | 5 | 科学记数法表示小于 1 的正数；乘法公式几何背景；二次函数图象与系数关系、用图象求方程近似解；三角形的高/中线/角平分线；黄金分割与黄金比 | 2022 数学课标“数与式”“函数”“图形的性质/变化”；人教版八上、九上、九下；中考选择/填空与探究题 |
| 英语（`jext-english`） | 6 | 86→92 | 4 | other/another/others 辨析；频度副词位置与用法；as...as 原级比较；祈使句；感叹句 What/How；同意、不同意与观点表达 | 2022 英语课标语法与交际功能项目；现行主流教材；中考单项选择、句型转换与补全对话 |
| 道德与法治（`jext-morality`） | 6 | 77→83 | 4 | 自尊；中华优秀传统文化核心思想理念、中华人文精神；维护国家统一和民族团结；人民代表大会职权；中央军事委员会性质与职权 | 2022 道法课标；2024 修订版统编教材七下（自尊、核心思想理念、人文精神）、八下（人大职权、中央军委）、九上（民族团结与祖国统一）；中考 |
| 历史（`jext-history`） | 6 | 97→103 | 6 | 东汉兴衰与光武中兴；隋唐科技与思想；明清社会经济；中法战争与台湾建省；和平共处五项原则与万隆会议；苏联改革与东欧剧变 | 2022 历史课标；2024 统编教材七下、八上、八下、九下新增/强化内容；中考材料与时序题 |
| 地理（`jext-geography`） | 6 | 78→84 | 5 | 五带划分与极昼极夜；亚洲地形/河流/气候；西亚石油与水资源；我国濒临海洋与岛屿；新疆“三山夹两盆”与坎儿井；地理实验方案与变量控制 | 2022 地理课标“地球的运动”“认识大洲/地区”“认识中国”“地理实践”；2024 人教版/湘教版七上、七下、八上、八下；中考 |
| 物理（`jext-physics`） | 6 | 96→102 | 6 | 密度与温度及水的反常膨胀；分子动理论与扩散；探究平面镜成像特点；流体压强与流速；伏安法测电阻；电磁继电器与控制电路 | 2022 物理课标（含必做实验）；人教版八上/九上/九下；中考实验与生活应用 |
| 化学（`jext-chemistry`） | 5 | 77→82 | 5 | 化合反应与分解反应；元素周期表与单元格；金属与盐溶液反应后滤渣滤液；碳酸氢钠性质与用途；仪器识别、连接与气密性检查 | 2022 化学课标；人教版九上/九下；中考基本操作、元素周期表与酸碱盐综合 |
| 生物（`jext-biology`） | 3 | 79→82 | 3 | 探究二氧化碳是光合作用的原料；花的结构与果实种子的形成；心血管疾病、癌症与健康生活方式 | 2022 生物学课标；2024 人教版（七上植物生殖、八上健康生活等）；中考实验与健康情境 |
| 信息科技（`jext-it`） | 5 | 51→56 | 4 | 列表排序/反转/最值；字符串 find/count/join；枚举法；域名层级与 URL 组成；智能推荐与信息茧房 | 2022 信息科技课标第三/四学段；人教版（2024）七上/八下、大连理工版七上、浙教版八上；学业水平考试 |
| 科学（`jext-science`） | 4 | 34→38 | 3 | 观察/调查/模拟实验的选用；证据充分性与多证据印证；基于证据与原理的科学解释；设计方案的模拟分析与预测 | 2022 科学课标 7～9 年级学业质量与学段目标；浙教版（2024）七上/八下；中考科学探究 |
| 体育与健康（`jext-pe`） | 4 | 32→36 | 2 | 坐位体前屈与柔韧性练习；肌肉力量与耐力练习；BMI 体重评价与脊柱侧弯预防；体育运动与心理健康 | 2022 体育与健康课标水平四；2024 人教版；《国家学生体质健康标准（2014 年修订）》；部分地区中考体育项目 |
| 艺术（`jext-art`） | 5 | 44→49 | 4 | 梅兰芳与四大名旦；聂耳与《义勇军进行曲》；《千里江山图》与《富春山居图》；标志设计；节奏创编与音响探索 | 2022 艺术课标；人美版八上、苏少版七上、人教版七上等；中考/艺术素养测评 |
| 劳动（`jext-labor`） | 4 | 32→36 | 3 | 食材选购、储存与解冻；家用电器规范使用与保养；现代服务业劳动项目体验；服务成效评估与反馈改进 | 2022 劳动课标第四学段任务群 2、3、8、9；现行劳动教材与教学实际 |
| 综合实践（`jext-practice`） | 2 | 32→34 | 2 | 文献检索与观点归纳；研究结论的宣传转化 | 《中小学综合实践活动课程指导纲要》（教材〔2017〕4 号）；研究性学习/项目式学习教学实际 |

### 2.2 新增细点逐点清单（73 个）

| 分类 | 锚点 | 新增细点（ID、标题、年级、难度） |
|---|---|---|
| 语文 | `jext-chinese-narrative-reading` 记叙文阅读（8→9） | `jfine-chinese-narrative-reading-09` 叙述人称与视角的作用（八年级/九年级，standard） |
| 语文 | `jext-chinese-writing` 写作与语言综合运用（9→10） | `jfine-chinese-writing-10` 简单议论文的写作（九年级，standard） |
| 语文 | `jext-chinese-literary-culture` 文学文化常识与名著阅读（9→10） | `jfine-chinese-literary-culture-10` 名著专题探究与跨作品比较（七年级/八年级/九年级，standard） |
| 语文 | `jext-chinese-expository-reading` 说明文与非连续性文本阅读（7→8） | `jfine-chinese-expository-reading-08` 说明文开头与引用材料的作用（八年级/九年级，standard） |
| 语文 | `jext-chinese-sentence` 病句辨析与修改（6→7） | `jfine-chinese-sentence-07` 概念并列不当、主客颠倒与前后矛盾（八年级/九年级，standard） |
| 数学 | `jext-math-real-numbers` 有理数与实数（8→9） | `jfine-math-real-numbers-09` 科学记数法表示小于1的正数（八年级，basic） |
| 数学 | `jext-math-integral-expressions` 整式与因式分解（7→8） | `jfine-math-integral-expressions-08` 乘法公式的几何背景（八年级，basic） |
| 数学 | `jext-math-quadratic-functions` 二次函数（7→9） | `jfine-math-quadratic-functions-08` 二次函数图象与系数的关系（九年级，standard）；`jfine-math-quadratic-functions-09` 用二次函数图象求方程近似解（九年级，standard） |
| 数学 | `jext-math-triangles-congruence` 三角形与全等（7→8） | `jfine-math-triangles-congruence-08` 三角形的高、中线与角平分线（八年级，basic） |
| 数学 | `jext-math-similarity-trigonometry` 相似三角形与锐角三角函数（7→8） | `jfine-math-similarity-trigonometry-08` 黄金分割与黄金比（九年级，basic） |
| 英语 | `jext-english-nouns-pronouns` 名词、代词与冠词（7→8） | `jfine-english-nouns-pronouns-08` other、another与others的辨析（八年级/九年级，standard） |
| 英语 | `jext-english-adjectives-adverbs` 形容词、副词与介词（7→9） | `jfine-english-adjectives-adverbs-08` 频度副词的位置与用法（七年级/八年级，basic）；`jfine-english-adjectives-adverbs-09` as...as原级比较句型（八年级，standard） |
| 英语 | `jext-english-sentence-patterns` 句子成分与基本句型（6→8） | `jfine-english-sentence-patterns-07` 祈使句的构成与否定形式（七年级，basic）；`jfine-english-sentence-patterns-08` 感叹句What与How的用法（八年级，standard） |
| 英语 | `jext-english-dialogue` 补全对话与情景交际（6→7） | `jfine-english-dialogue-07` 同意、不同意与观点表达（八年级/九年级，standard） |
| 道德与法治 | `jext-morality-growth` 青春成长与自我认识（8→9） | `jfine-morality-growth-09` 自尊的内涵与做自尊的人（七年级，standard） |
| 道德与法治 | `jext-morality-culture-ecology` 文化自信与生态文明（8→10） | `jfine-morality-culture-ecology-09` 中华优秀传统文化的核心思想理念（七年级，basic）；`jfine-morality-culture-ecology-10` 中华人文精神（七年级，standard） |
| 道德与法治 | `jext-morality-rights-obligations` 公民权利与义务（8→9） | `jfine-morality-rights-obligations-09` 维护国家统一和民族团结（八年级/九年级，standard） |
| 道德与法治 | `jext-morality-state-governance` 国家机构与民主法治（8→10） | `jfine-morality-state-governance-09` 人民代表大会的职权（八年级，standard）；`jfine-morality-state-governance-10` 中央军事委员会的性质与职权（八年级，standard） |
| 历史 | `jext-history-ancient-2` 春秋战国与秦汉（8→9） | `jfine-history-ancient-2-09` 东汉的兴衰与光武中兴（七年级，standard） |
| 历史 | `jext-history-ancient-3` 三国两晋南北朝与隋唐（8→9） | `jfine-history-ancient-3-09` 隋唐科技与思想成就（七年级，standard） |
| 历史 | `jext-history-ancient-4` 宋元明清（8→9） | `jfine-history-ancient-4-09` 明清时期社会经济的发展（七年级，standard） |
| 历史 | `jext-history-modern-1` 列强侵略与近代化探索（8→9） | `jfine-history-modern-1-09` 中法战争与台湾建省（八年级，standard） |
| 历史 | `jext-history-prc-1` 新中国成立与社会主义建设（8→9） | `jfine-history-prc-1-09` 和平共处五项原则与万隆会议（八年级，standard） |
| 历史 | `jext-history-world-3` 两次世界大战、冷战与当代世界（9→10） | `jfine-history-world-3-10` 苏联改革与东欧剧变（九年级，standard） |
| 地理 | `jext-geography-earth-map` 地球与地图（9→10） | `jfine-geography-earth-map-10` 五带的划分与极昼极夜（七年级，standard） |
| 地理 | `jext-geography-world-regions` 世界居民、大洲与地区（8→10） | `jfine-geography-world-regions-09` 亚洲的地形、河流与气候（七年级，standard）；`jfine-geography-world-regions-10` 西亚的石油资源与水资源（七年级，standard） |
| 地理 | `jext-geography-china-territory` 中国疆域、人口与民族（7→8） | `jfine-geography-china-territory-08` 我国濒临的海洋与岛屿（八年级，basic） |
| 地理 | `jext-geography-china-regions` 中国区域差异与区域发展（8→9） | `jfine-geography-china-regions-09` 新疆的三山夹两盆与坎儿井（八年级，standard） |
| 地理 | `jext-geography-sustainability` 人地协调与地理实践（7→8） | `jfine-geography-sustainability-08` 地理实验方案设计与变量控制（七年级/八年级，challenge） |
| 物理 | `jext-physics-mass-density` 质量与密度（7→8） | `jfine-physics-mass-density-08` 密度与温度及水的反常膨胀（八年级，standard） |
| 物理 | `jext-physics-thermal` 物态变化与内能（8→9） | `jfine-physics-thermal-09` 分子动理论与扩散现象（九年级，basic） |
| 物理 | `jext-physics-optics` 光现象与透镜（9→10） | `jfine-physics-optics-10` 探究平面镜成像的特点（八年级，standard） |
| 物理 | `jext-physics-pressure-buoyancy` 压强与浮力（9→10） | `jfine-physics-pressure-buoyancy-10` 流体压强与流速的关系（八年级，standard） |
| 物理 | `jext-physics-ohm-power` 欧姆定律与电功率（9→10） | `jfine-physics-ohm-power-10` 伏安法测电阻实验（九年级，standard） |
| 物理 | `jext-physics-electromagnetism` 电与磁、信息与能源（8→9） | `jfine-physics-electromagnetism-09` 电磁继电器及其控制电路（九年级，standard） |
| 化学 | `jext-chemistry-matter-oxygen` 物质的变化、空气与氧气（8→9） | `jfine-chemistry-matter-oxygen-09` 化合反应与分解反应（九年级，basic） |
| 化学 | `jext-chemistry-particles-elements` 分子、原子与元素（8→9） | `jfine-chemistry-particles-elements-09` 元素周期表与单元格信息（九年级，basic） |
| 化学 | `jext-chemistry-metals` 金属与金属材料（8→9） | `jfine-chemistry-metals-09` 金属与盐溶液反应后滤渣滤液分析（九年级，challenge） |
| 化学 | `jext-chemistry-salts` 盐、化肥与酸碱盐综合（8→9） | `jfine-chemistry-salts-09` 碳酸氢钠的性质与用途（九年级，standard） |
| 化学 | `jext-chemistry-experiments` 化学实验、计算与探究（7→8） | `jfine-chemistry-experiments-08` 实验仪器的识别、连接与气密性检查（九年级，basic） |
| 生物 | `jext-biology-photosynthesis-respiration` 光合作用与呼吸作用（8→9） | `jfine-biology-photosynthesis-respiration-09` 探究二氧化碳是光合作用的原料（七年级，standard） |
| 生物 | `jext-biology-reproduction-development` 生殖、发育与青春期（7→8） | `jfine-biology-reproduction-development-08` 花的结构与果实种子的形成（七年级，standard） |
| 生物 | `jext-biology-microbes-biotech` 微生物、生物技术与健康生活（8→9） | `jfine-biology-microbes-biotech-09` 心血管疾病、癌症与健康生活方式（八年级，standard） |
| 信息科技 | `jext-it-data-structures` 列表、字符串与模块化（6→8） | `jfine-it-data-structures-07` 列表排序、反转与最值（八年级，standard）；`jfine-it-data-structures-08` 字符串查找、计数与拼接（八年级，standard） |
| 信息科技 | `jext-it-algorithm-flowchart` 算法与流程图（7→8） | `jfine-it-algorithm-flowchart-08` 枚举法设计简单算法（八年级，challenge） |
| 信息科技 | `jext-it-network` 互联网、IP 地址与网络协议（6→7） | `jfine-it-network-07` 域名层级与 URL 组成（八年级，basic） |
| 信息科技 | `jext-it-intelligent-systems` 物联网、人工智能与信息社会责任（6→7） | `jfine-it-intelligent-systems-07` 智能推荐与信息茧房（九年级，standard） |
| 科学 | `jext-science-inquiry` 科学探究与问题提出（9→10） | `jfine-science-inquiry-10` 观察、调查与模拟实验的选用（七年级/八年级，standard） |
| 科学 | `jext-science-data` 数据处理、图像与证据推理（8→10） | `jfine-science-data-09` 证据的充分性与多证据印证（八年级/九年级，challenge）；`jfine-science-data-10` 基于证据与原理的科学解释（八年级/九年级，challenge） |
| 科学 | `jext-science-engineering` 跨学科实践与工程设计（8→9） | `jfine-science-engineering-09` 设计方案的模拟分析与预测（八年级/九年级，challenge） |
| 体育与健康 | `jext-pe-fitness` 体能发展与运动负荷（8→10） | `jfine-pe-fitness-09` 坐位体前屈与柔韧性练习（七年级/八年级，standard）；`jfine-pe-fitness-10` 肌肉力量与耐力练习（八年级/九年级，standard） |
| 体育与健康 | `jext-pe-healthy-life` 健康生活方式与心理调适（7→9） | `jfine-pe-healthy-life-08` 体重评价与脊柱侧弯预防（七年级/八年级，standard）；`jfine-pe-healthy-life-09` 体育运动与心理健康（八年级/九年级，standard） |
| 艺术 | `jext-art-music-appreciation` 中外音乐欣赏（8→10） | `jfine-art-music-appreciation-09` 梅兰芳与京剧四大名旦（八年级/九年级，basic）；`jfine-art-music-appreciation-10` 聂耳与《义勇军进行曲》（七年级/八年级，standard） |
| 艺术 | `jext-art-chinese-art` 中国画、书法与传统工艺（8→9） | `jfine-art-chinese-art-09` 《千里江山图》与《富春山居图》（八年级，standard） |
| 艺术 | `jext-art-world-art` 世界美术与设计鉴赏（7→8） | `jfine-art-world-art-08` 标志设计的识别性与适用性（八年级/九年级，standard） |
| 艺术 | `jext-art-creativity` 艺术表现与创意实践（7→8） | `jfine-art-creativity-08` 节奏创编与音响探索（七年级/八年级，standard） |
| 劳动 | `jext-labor-daily-cooking` 生活劳动与营养烹饪（9→10） | `jfine-labor-daily-cooking-10` 食材选购、储存与解冻（七年级/八年级，basic） |
| 劳动 | `jext-labor-home-maintenance` 家居整理与常见工具使用（8→9） | `jfine-labor-home-maintenance-09` 家用电器规范使用与保养（八年级，standard） |
| 劳动 | `jext-labor-service-career` 服务性劳动与职业体验（7→9） | `jfine-labor-service-career-08` 现代服务业劳动项目体验（八年级/九年级，standard）；`jfine-labor-service-career-09` 服务成效评估与反馈改进（八年级/九年级，challenge） |
| 综合实践 | `jext-practice-research-methods` 访谈、问卷与信息搜集（8→9） | `jfine-practice-research-methods-09` 文献检索与观点归纳（八年级/九年级，standard） |
| 综合实践 | `jext-practice-presentation` 成果表达、展示与反思（8→9） | `jfine-practice-presentation-09` 研究结论的宣传转化（八年级/九年级，challenge） |

### 3. 配额与计划变更

本轮实际新增 73 点，超出原分类余量 26 点，按 `EXPANSION-GUIDE.md` §5 仅调整 `outline` 层：`outline/tools/build-outline-plan.mjs` 的 `TARGETS`（各分类 target/min/max 与 anchorTargets）、全局 `allowedTotalMin/Max`，再由 `build-outline-plan.mjs` 重建 `outline-plan.json`。未提高单锚点上限（仍 10），未改锚点/领域/年级，未删旧点或合并锚点。

### 3.1 配额变化

| 分类 | 旧实际→新实际 | 旧目标→新目标 | 旧允许→新允许 | 旧余量→新余量 |
|---|---:|---:|---|---:|
| 语文（`jext-chinese`） | 87→92 | 86→92 | 81–88→87–97 | 1→5 |
| 数学（`jext-math`） | 102→108 | 101→108 | 96–103→103–113 | 1→5 |
| 英语（`jext-english`） | 86→92 | 86→92 | 81–88→87–97 | 2→5 |
| 道德与法治（`jext-morality`） | 77→83 | 77→83 | 72–79→78–88 | 2→5 |
| 历史（`jext-history`） | 97→103 | 97→103 | 92–99→98–108 | 2→5 |
| 地理（`jext-geography`） | 78→84 | 78→84 | 73–80→79–89 | 2→5 |
| 物理（`jext-physics`） | 96→102 | 96→102 | 91–98→97–107 | 2→5 |
| 化学（`jext-chemistry`） | 77→82 | 77→82 | 72–79→77–87 | 2→5 |
| 生物（`jext-biology`） | 79→82 | 77→82 | 72–79→77–87 | 0→5 |
| 信息科技（`jext-it`） | 51→56 | 51→56 | 46–53→51–61 | 2→5 |
| 科学（`jext-science`） | 34→38 | 34→38 | 30–36→33–43 | 2→5 |
| 体育与健康（`jext-pe`） | 32→36 | 32→36 | 28–34→31–41 | 2→5 |
| 艺术（`jext-art`） | 44→49 | 44→49 | 40–46→44–54 | 2→5 |
| 劳动（`jext-labor`） | 32→36 | 32→36 | 28–34→31–41 | 2→5 |
| 综合实践（`jext-practice`） | 32→34 | 32→34 | 28–34→29–39 | 2→5 |

- 全局：目标 **1000→1077**；允许合计 **930–1030→1047–1107**；`rules.maxPerAnchor` 保持 **10**。
- 锚点：新增后 4–10 点；**15 个锚点达 10 点上限**（可在 `BREADTH-AUDIT.md` 查看清单）。按上限计仍有 263 个槽位，但仅为容量，**不代表真实缺口**。
- 同步更新：`AUTHORING-GUIDE.md` 规模与分类表、`README.md` 计数、`EXPANSION-GUIDE.md` 基线、`outline-plan.json` 及所有生成物（`outline.json`、`fine-points.json`、`docs/`、`OUTLINE.md`、`reports/SUMMARY.md`、`reports/BREADTH-AUDIT.md` 等）。

### 4. scope 范围元数据同步（47 个锚点）

- 依据：`EXPANSION-GUIDE.md` v1.1 §3 第 2 条受限例外——只为本轮确有新增细点、且 2022 课标/现行教材明确要求、锚点标题/主题已覆盖的锚点，在 `scope` 末尾追加本轮所需的最小说明。
- 影响：47 个锚点（14 个分类；综合实践 2 个新增点均落在原 scope 内）；未涉及锚点 87 个未改；只改 `scope`，未改 `id/categoryId/title/level/recommended/aliases/summary/v1Links/keyPoints/avoid`；未改 `extension/bank/**` 670 题、旧扩展验证记录、`v1` 与 `graph/`。
- 生成物：`extension/taxonomy.json`、`extension/points/*.md`（47 个随 scope 更新）、`TAXONOMY.md`、`extension/reports/VALIDATION.md` 由脚本重建；扩展校验 PASS（134 锚点/670 题）。
- 逐锚点“旧 scope→追加句”、依据、缺口说明与关联新增点全文：[EXPANSION-SCOPE-SYNC.md](EXPANSION-SCOPE-SYNC.md)（47 节）。下表为索引。

### 4.1 scope 同步锚点与追加句（47 个）

| # | 分类 | 锚点 | 追加句 | 关联新增细点 |
|---:|---|---|---|---|
| 1 | 语文 | `jext-chinese-literary-culture` 文学文化常识与名著阅读 | 考查开展名著专题探究与跨作品比较，建构整本书阅读经验。 | `jfine-chinese-literary-culture-10` |
| 2 | 语文 | `jext-chinese-narrative-reading` 记叙文阅读 | 考查辨析叙述人称与叙述视角，并分析其对情节、人物和主题表达的作用。 | `jfine-chinese-narrative-reading-09` |
| 3 | 语文 | `jext-chinese-expository-reading` 说明文与非连续性文本阅读 | 考查分析说明文开头、引用材料等的作用。 | `jfine-chinese-expository-reading-08` |
| 4 | 语文 | `jext-chinese-writing` 写作与语言综合运用 | 考查写简单的议论性文章，做到观点明确、有理有据。 | `jfine-chinese-writing-10` |
| 5 | 数学 | `jext-math-integral-expressions` 整式与因式分解 | 考查平方差公式与完全平方公式的几何背景。 | `jfine-math-integral-expressions-08` |
| 6 | 数学 | `jext-math-triangles-congruence` 三角形与全等 | 考查三角形的高、中线与角平分线的概念与性质。 | `jfine-math-triangles-congruence-08` |
| 7 | 数学 | `jext-math-similarity-trigonometry` 相似三角形与锐角三角函数 | 考查黄金分割与黄金比。 | `jfine-math-similarity-trigonometry-08` |
| 8 | 英语 | `jext-english-adjectives-adverbs` 形容词、副词与介词 | 考查 as...as 等原级比较句型的结构与用法。 | `jfine-english-adjectives-adverbs-08`、`jfine-english-adjectives-adverbs-09` |
| 9 | 英语 | `jext-english-sentence-patterns` 句子成分与基本句型 | 考查祈使句的构成与否定形式，以及 what 与 how 引导的感叹句。 | `jfine-english-sentence-patterns-07`、`jfine-english-sentence-patterns-08` |
| 10 | 道德与法治 | `jext-morality-growth` 青春成长与自我认识 | 考查自尊的内涵、表现以及做自尊的人的要求。 | `jfine-morality-growth-09` |
| 11 | 道德与法治 | `jext-morality-rights-obligations` 公民权利与义务 | 考查铸牢中华民族共同体意识、维护国家统一和民族团结的要求。 | `jfine-morality-rights-obligations-09` |
| 12 | 道德与法治 | `jext-morality-state-governance` 国家机构与民主法治 | 考查中央军事委员会的性质、产生、领导体制与职权。 | `jfine-morality-state-governance-09`、`jfine-morality-state-governance-10` |
| 13 | 道德与法治 | `jext-morality-culture-ecology` 文化自信与生态文明 | 考查中华优秀传统文化的核心思想理念与中华人文精神。 | `jfine-morality-culture-ecology-09`、`jfine-morality-culture-ecology-10` |
| 14 | 历史 | `jext-history-ancient-2` 春秋战国与秦汉 | 了解东汉建立、光武中兴、外戚宦官交替专权与黄巾起义等史实，认识东汉由盛转衰的基本脉络。 | `jfine-history-ancient-2-09` |
| 15 | 历史 | `jext-history-ancient-3` 三国两晋南北朝与隋唐 | 知道雕版印刷术、僧一行、孙思邈与《唐本草》等隋唐科技成就，以及韩愈、柳宗元的思想主张。 | `jfine-history-ancient-3-09` |
| 16 | 历史 | `jext-history-ancient-4` 宋元明清 | 了解明清时期农业恢复与发展、高产作物传入推广、人口增长、手工工场、商业市镇、晋商徽商与白银流入等社会经济新变化。 | `jfine-history-ancient-4-09` |
| 17 | 历史 | `jext-history-modern-1` 列强侵略与近代化探索 | 了解中法战争、台湾建省等19世纪中后期的边疆危机。 | `jfine-history-modern-1-09` |
| 18 | 历史 | `jext-history-prc-1` 新中国成立与社会主义建设 | 了解和平共处五项原则、万隆会议等20世纪50年代新中国的外交成就。 | `jfine-history-prc-1-09` |
| 19 | 历史 | `jext-history-world-3` 两次世界大战、冷战与当代世界 | 了解苏联改革（赫鲁晓夫改革、勃列日涅夫改革、戈尔巴乔夫改革）与东欧剧变。 | `jfine-history-world-3-10` |
| 20 | 地理 | `jext-geography-earth-map` 地球与地图 | 考查五带的划分及太阳直射、极昼极夜现象。 | `jfine-geography-earth-map-10` |
| 21 | 地理 | `jext-geography-world-regions` 世界居民、大洲与地区 | 考查亚洲的位置、地形、河流与气候特征，以及西亚的石油资源、水资源与节水农业。 | `jfine-geography-world-regions-09`、`jfine-geography-world-regions-10` |
| 22 | 地理 | `jext-geography-china-territory` 中国疆域、人口与民族 | 考查我国濒临的海洋、内海、主要岛屿、领海及南海诸岛、钓鱼岛。 | `jfine-geography-china-territory-08` |
| 23 | 地理 | `jext-geography-sustainability` 人地协调与地理实践 | 考查简单地理实验（含模拟实验）的方案设计、变量控制与对照设置。 | `jfine-geography-sustainability-08` |
| 24 | 物理 | `jext-physics-thermal` 物态变化与内能 | 考查分子动理论的基本观点，能用扩散现象说明分子在不停地做无规则运动。 | `jfine-physics-thermal-09` |
| 25 | 物理 | `jext-physics-optics` 光现象与透镜 | 考查探究平面镜成像特点的实验过程、数据处理与结论归纳。 | `jfine-physics-optics-10` |
| 26 | 物理 | `jext-physics-mass-density` 质量与密度 | 考查温度对密度的影响以及水的反常膨胀。 | `jfine-physics-mass-density-08` |
| 27 | 物理 | `jext-physics-pressure-buoyancy` 压强与浮力 | 考查流体压强与流速的关系及其在生活中的应用。 | `jfine-physics-pressure-buoyancy-10` |
| 28 | 物理 | `jext-physics-ohm-power` 欧姆定律与电功率 | 考查用伏安法测量电阻的原理、电路连接、数据处理与误差分析。 | `jfine-physics-ohm-power-10` |
| 29 | 物理 | `jext-physics-electromagnetism` 电与磁、信息与能源 | 考查电磁继电器的构造、工作原理及其在控制电路中的应用。 | `jfine-physics-electromagnetism-09` |
| 30 | 化学 | `jext-chemistry-matter-oxygen` 物质的变化、空气与氧气 | 考查化合反应、分解反应等基本反应类型的判断。 | `jfine-chemistry-matter-oxygen-09` |
| 31 | 化学 | `jext-chemistry-particles-elements` 分子、原子与元素 | 考查元素周期表的结构与单元格信息。 | `jfine-chemistry-particles-elements-09` |
| 32 | 化学 | `jext-chemistry-experiments` 化学实验、计算与探究 | 考查常见实验仪器的识别、连接与装置气密性检查。 | `jfine-chemistry-experiments-08` |
| 33 | 生物 | `jext-biology-photosynthesis-respiration` 光合作用与呼吸作用 | 考查探究二氧化碳是光合作用原料等实验的设计与对照分析。 | `jfine-biology-photosynthesis-respiration-09` |
| 34 | 生物 | `jext-biology-reproduction-development` 生殖、发育与青春期 | 考查花的结构、传粉与受精过程，以及果实和种子的形成。 | `jfine-biology-reproduction-development-08` |
| 35 | 信息科技 | `jext-it-algorithm-flowchart` 算法与流程图 | 考查用枚举法确定枚举对象与范围、逐一检验条件并设计简单算法。 | `jfine-it-algorithm-flowchart-08` |
| 36 | 信息科技 | `jext-it-network` 互联网、IP 地址与网络协议 | 考查域名的层级结构与常见顶级域名，以及 URL 中协议、域名和路径等组成。 | `jfine-it-network-07` |
| 37 | 信息科技 | `jext-it-intelligent-systems` 物联网、人工智能与信息社会责任 | 考查个性化推荐依据行为数据形成兴趣画像，认识信息茧房的成因、风险与应对。 | `jfine-it-intelligent-systems-07` |
| 38 | 科学 | `jext-science-inquiry` 科学探究与问题提出 | 考查根据问题需要选择观察、调查、实验或模拟等方法收集证据，并说明其适用条件与局限。 | `jfine-science-inquiry-10` |
| 39 | 科学 | `jext-science-data` 数据处理、图像与证据推理 | 考查判断证据是否充分、多来源证据相互印证，以及基于证据与科学原理建构解释。 | `jfine-science-data-09`、`jfine-science-data-10` |
| 40 | 科学 | `jext-science-engineering` 跨学科实践与工程设计 | 考查对选定的设计方案进行模拟分析、估算与预测。 | `jfine-science-engineering-09` |
| 41 | 体育与健康 | `jext-pe-fitness` 体能发展与运动负荷 | 考查坐位体前屈等柔韧性测试与练习方法，以及发展肌肉力量、肌肉耐力的常用练习与安全负荷安排。 | `jfine-pe-fitness-09`、`jfine-pe-fitness-10` |
| 42 | 体育与健康 | `jext-pe-healthy-life` 健康生活方式与心理调适 | 考查用体质指数等初步评价体重、预防超重肥胖与脊柱侧弯，以及体育运动对促进大脑健康、调控情绪、释放压力和预防焦虑抑郁的作用。 | `jfine-pe-healthy-life-08`、`jfine-pe-healthy-life-09` |
| 43 | 艺术 | `jext-art-music-appreciation` 中外音乐欣赏 | 了解梅兰芳等京剧表演艺术家及四大名旦的代表剧目，能结合唱腔、身段等特点欣赏京剧名家艺术。 | `jfine-art-music-appreciation-09`、`jfine-art-music-appreciation-10` |
| 44 | 艺术 | `jext-art-world-art` 世界美术与设计鉴赏 | 能对标志等视觉传达设计方案作出有依据的评价。 | `jfine-art-world-art-08` |
| 45 | 劳动 | `jext-labor-daily-cooking` 生活劳动与营养烹饪 | 考查食材选购与标签识别、分类密封储存和安全解冻。 | `jfine-labor-daily-cooking-10` |
| 46 | 劳动 | `jext-labor-home-maintenance` 家居整理与常见工具使用 | 考查阅读说明书、规范使用和保养常见家用电器，做到断电清洁、异常停用报修。 | `jfine-labor-home-maintenance-09` |
| 47 | 劳动 | `jext-labor-service-career` 服务性劳动与职业体验 | 考查现代服务业劳动项目（如食堂信息化、旅游路线设计、家乡特产营销等）的体验与反思，以及服务结束后对照需求评估成效、收集反馈并提出改进或后续服务建议。 | `jfine-labor-service-career-08`、`jfine-labor-service-career-09` |

- 特别说明：`jext-math-triangles-congruence` 的追加句在独立验证后由“考查三角形的高、中线与角平分线的概念与性质”补为“考查三角形的高、中线与角平分线的概念与性质，了解三角形的重心与稳定性”，以覆盖该新增点中 2022 课标明确要求的重心与稳定性；仍为单句、最小补充，其余元数据未改。
- 本轮**未实施** 16 个“现有锚点范围扩展提案”（如数学根与系数关系、地理气温与降水统计图等）；其中地理“气温与降水的时间变化及统计图”涉及同时调整 `avoid`，须另批后实施。

### 5. 校验与独立验证

**结构与生成物**

- `node outline/tools/validate-outline.mjs --write-report` → **PASS（0 error / 0 warning）**：15/15 分类、134/134 锚点、1077 细点（目标 1077，允许 1047–1107）；difficulty basic 347 / standard 554 / challenge 176。
- `build-outline.mjs` 生成 15 分类、`outline.json`、`fine-points.json`（1077 点）、`docs/` 与 `OUTLINE.md`；`audit-outline.mjs --write-report` → **PASS**（15/15、134/134、1077）；`audit-verification.mjs --write-report` → **15/15 PASS**；`build-summary.mjs`、`audit-breadth.mjs --write-report` 已刷新（分类余量 75、达上限锚点 15、关系图只读盘点 169/310）。
- 扩展层：`build-taxonomy.mjs`、`build-taxonomy-doc.mjs`、`validate-extension.mjs --write-report --write-cluster` 均成功；**134 锚点 / 670 题**、PASS；`extension/bank/**`、旧 `extension/reports/verification/**`、`graph/**`、v1 工作区哈希 **0 变化**；仅 47 个 scope 追加及其生成物（`extension/taxonomy.json`、`extension/points/*.md`、`TAXONOMY.md`、`extension/reports/VALIDATION.md`）变化。
- 旧点保护：当前 `fine-points.json`/`outline.json` 与补充前备份逐 ID 比对，旧 **1004 点全字段 0 变化、0 缺失**；新增恰好 73 点；无重复 ID/标题；新增点均位于对应 parts 末尾，ID 连续，单锚点 ≤10。

**独立验证（验证者未参与本轮起草、合并、范围同步或校验器编写）**

- 7 个独立验证子代理按分类复核 **73 个新增细点**：**73/73 通过**；15/15 分类在 `reports/verification/<categoryId>.md` 追加 `## 增量复核（2027-01-01 第一轮持续补充）`（含验证者、日期、逐点 ID 与结论、scope 同步复核、旧点/题库未改核对、结论：通过）。
- 分工：`verify-r1-chinese-morality`（语文 5 + 道法 6）；`verify-r2-math-physics`（数学 6 + 物理 6）；`verify-r3-english-history`（英语 6 + 历史 6）；`verify-r4-chem-bio-science`（化学 5 + 生物 3 + 科学 4）；`verify-r5-geography-art`（地理 6 + 艺术 5）；`verify-r6-it-pe`（信息科技 5 + 体育 4）；`verify-r7-labor-practice-scope`（劳动 4 + 综合实践 2，另做全局范围与冻结层审计）。
- 验证中发现并已关闭的阻塞项（均由负责人修订、原验证者复核后通过）：
  1. 地理 `jfine-geography-world-regions-09` 的 `examFocus` 写“区域图情境”，与该锚点 `avoid`“不依赖地图”冲突 → 改为“文字材料为情境”。
  2. 体育 `jfine-pe-fitness-10` 将“前抛实心球”归为“力量耐力项目”，分类不准确 → 按 2022 课标删去“的力量耐力”，改为“部分地区中考体育项目”。
  3. 数学 `jext-math-triangles-congruence` 新增点含“重心、稳定性”，原 scope 追加句未覆盖 → 追加句补为“考查三角形的高、中线与角平分线的概念与性质，了解三角形的重心与稳定性”，并重建扩展层。
  4. 历史 `jfine-history-ancient-3-09` 雕版印刷沿旧口径把佛经印制放到“唐末” → 按 2024 统编七下改为“唐朝时已有雕版印刷的佛经、日历和书籍等，雕版印刷术至迟在唐朝前期已经出现”；`jfine-history-ancient-4-09` 把一条鞭法写成“明末” → 改为“明朝后期张居正推行的‘一条鞭法’”；另将 `jfine-history-prc-1-09` 万隆会议表述补“西方”（2024 统编八下口径）。
- 另采纳非阻塞严谨性建议：物理 `optics-10` 补“连接物像对应点并检验连线与镜面垂直”；`mass-density-08` 补“在压强不变时”；`EXPANSION-SCOPE-SYNC.md` 中数学教材章节（八上 16.3、13.2.1/13.2.2、九上第 25 章、九下 27.1）与历史 prc-1 课号（八下第 4 课）已按 2024 人教版/统编校正。
- 独立范围与冻结层审计：`verify-r7-labor-practice-scope` 独立重算并复核 47 条 scope 同步、旧 1004 点、73 个新增点、配额、冻结层哈希与改动清单；**结论 PASS（0 阻塞问题）**，报告见 [EXPANSION-SCOPE-REVIEW.md](EXPANSION-SCOPE-REVIEW.md)（最终快照 690 未变 / 220 变更 / 4 新增 / 0 缺失，全部为允许改动；详见报告 §8）。
- 合并结果：**15/15 分类**有增量复核记录，**0 个未通过/未验证新增点留在 parts**；`audit-verification.mjs` 最终 **15/15 PASS**（`missing=0, metaMissing=0, nonPass=0`）。

### 6. 候选题（可选）

- 本轮未收集候选题（0 个），未创建 `EXPANSION-QUESTIONS.md`，未改 670/105 题库。原因：本轮以知识点广度/宽度/点数补充为主，题目为用户所述可选项；未找到可稳妥、合法且经过独立核验的候选题，不强行凑题。后续可在知识点补充完成后尝试候选题池，只记入候选文件。

### 7. 待批提案（本轮未实施）

- 共 **68 项**：新增锚点/方向 **52 项**、现有锚点范围扩展 **16 项**；含依据、边界、影响、预计点数、优先级的结构化清单见 [EXPANSION-PROPOSALS.json](EXPANSION-PROPOSALS.json)。
- 新增锚点/方向（52）按分类：道法 12、数学 6、艺术 5、历史 4、地理 3、信息科技 3、化学 3、语文 3、科学 3、体育 3、英语 2、物理 2、生物 2、劳动 1。重点：
  - **道法**：2024 修订教材新增/强化单元（八上“走进社会生活与网络生活”“文明有礼、诚信与友善”“自由平等、公平正义与责任担当”“国家利益与国家安全”；八下“多党合作、民族区域自治与基本经济制度”“民法典与民事权利”“违法犯罪与预防”；九上“坚持党的全面领导与进入新时代”“中国式现代化与中华民族伟大复兴”；“少年有梦与人生规划”“建设法治中国”“走向未来的少年”）；
  - **数学**：2022 课标明确但无锚点承载的几何图形初步、相交线与平行线、等腰三角形与线段垂直平分线、函数概念与表示法、平面直角坐标系、尺规作图；
  - **地理**：地球的宇宙环境与太空探索、世界发展差异与国际合作、世界主要国家；
  - **信息科技**：互联网创新应用与云服务、人工智能基础与实现方式、网络生态与数字公民责任；
  - **英语**：听力理解与口语表达、数词与时间日期表达；**物理**：生活用电与安全用电、内能的利用与热机；**化学**：燃烧与灭火、物质的分类与多样性、化学跨学科实践；**历史**：马克思主义诞生与国际共产主义运动、殖民地人民的反抗、亚非拉民族民主运动的高涨、近代科学与文化；**语文**：新闻阅读与新闻写作、现代诗歌与戏剧阅读、专题学习活动；**生物**：人体运动系统与运动健康、生命的起源与人类起源；**科学**：技术、工程与社会（含科技伦理）、模型建构与科学论证、科学本质与科技史；**体育**：体育文化/体育精神与观赛礼仪、健康促进/疾病预防与安全避险、体操与中华传统体育等专项运动技能；**艺术**：中国近现代美术、中外民族民间音乐与戏曲曲艺、世界多元美术、音乐结构与曲式、舞蹈戏剧（含戏曲）与影视；**劳动**：工业生产与新技术体验。
- 现有锚点范围扩展（16）：数学 5（一元二次方程根与系数的关系、图形的位似、正多边形与圆、扇形统计图与频数分布直方图制作、简单方向角应用）；生物 4（单细胞生物、芽与叶片、急救常识、生态系统物质循环）；地理 5（世界地形与海洋影响、气温与降水的时间变化及统计图、科技在农业与工业中的作用、交通运输线分布、认识家乡）；信息科技 2（物联网安全与自主可控、算法执行次数与效率比较）。
- 建议：先处理 2022 课标/2024 教材明确而完全无锚点承载的高优先项（道法新增单元、数学几何/函数基础、地理宇宙环境/世界国家、信息科技 AI/互联网、英语听说）；新增锚点涉及 `extension/` 题库、范围卡、验证、`graph/` 节点/边与配额，须另开专项并保持独立验证，不在日常细点补充中直接做。

### 8. 遗留 / 待核（冻结层，只记录未改）

- **历史** `jext-history-ancient-4`：现有细点用“重文轻武”“闭关锁国”，2024 统编教材口径为“崇文抑武”“闭关政策”；本轮未改旧点，待后续专项核定。
- **道法** `jext-morality-state-governance`：现有 01 用“国家元首”表述；2024 八下第八课以“中华人民共和国主席是中华人民共和国代表，是国家机构的重要组成部分”表述；另“国家主席”职权仍是锚点缺口，已记入提案池，待后续处理。
- **物理** `jext-physics-force-motion`：`avoid` 排除“同一直线上二力的合成的定量计算”，与 2022 物理课标相关要求可能口径不一致，待核（未改）。
- **生物** `jext-biology-ecosystems`：现有细点多标七年级，而 2024 人教版相关单元在八年级上册；若实施“生态系统物质循环”等范围扩展，需统一跨版本年级口径（已写入提案影响，未改）。
- **地理** `jext-geography-weather-climate`：`avoid` 含“不依赖气候统计图”；若实施“气温与降水时间变化及统计图”提案，需同步调整 `avoid`（已写入提案，未实施）。
- **命题注意（非阻塞）**：化学滤液检验在混合离子情境下需限定试剂、用量与现象；生物光合原料实验注意教师演示安全边界；信息科技 `count()` 为非重叠计数、枚举示例多解时题面应明确输出要求；以上均见验证记录的非阻塞提示，本轮未改细点正文（除验证修订项外）。
- 上述遗留均未改冻结层；后续若需修订旧点/旧范围卡，应按指南另开“纠错”专项并独立验证，不混入增量。

### 9. 下一轮建议与任务基线

- 当前基线：**15 类 / 134 锚点 / 1077 细点**；分类余量 **75**；15 个锚点达 10 点上限；扩展层 134 锚点/670 题、v1 35 点/105 题、关系图 169 节点/310 边冻结。
- 下一轮（定时任务 2027-01-02 03:30 起）建议：
  1. 满 10 点的 15 个锚点不再硬加；优先评估其真实缺口能否由新锚点承载（见提案池），或是否需按课标另批提高单锚点上限；
  2. 优先评估 16 个“现有锚点范围扩展提案”：其中确属 2022 课标/2024 教材、锚点主题可承载的，按 `EXPANSION-GUIDE.md` §3 受限例外先做最小 scope 同步与细点补充，逐点独立验证；涉及 `avoid` 变化的（如地理气候统计图）须先单独核准；
  3. 对 52 个新增锚点提案按优先级细化专项方案，等待批准后再改 `extension/`、题库、`graph/` 与配额；日常任务不擅自实施；
  4. 继续按课标/教材/中考找现有锚点内的真实缺口，保持“有依据才加、宁缺毋滥”；题目可开始尝试候选池（只记 `EXPANSION-QUESTIONS.md`，不入正式题库）；
  5. 关注 15 个满额锚点与跨版本年级/avoid 口径问题，先把课标依据与边界核清再动。
- 定时任务 prompt 已同步为最新基线（1077 点、余量 75、47 个 scope 同步、验证通过）与受限 scope 例外；`new_once` 会话续用；首次自动运行 2027-01-02 03:30。
