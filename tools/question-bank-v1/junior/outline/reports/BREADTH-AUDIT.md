# 初中知识体系 广度 / 宽度 / 点数盘点

- 生成时间：2027-01-01T15:43:11.475Z
- 口径：广度=学科/方向/锚点/领域覆盖面；宽度=各方向及锚点内的细点数、年级/领域/难度分布；点数=细考点数量（jfine-*）。
- 当前总量：**15 个分类、134 个锚点、1077 个细考点**（计划目标 1077，允许 1047–1107）。
- 难度：basic 347 / standard 554 / challenge 176；年级标注（可多选）：七年级 374 / 八年级 573 / 九年级 427。
- 当前配额余量合计：**75**；达到单锚点上限（10 点）的锚点：**15** 个。
- 冻结的第一阶段关系图：17 个方向 / 169 个节点 / 310 条边（跨方向 38）；本盘点不修改关系图。

## 分类盘点

| 分类 | 锚点 | 细考点 | 目标 | 允许 | 余量 | 点/锚点 | 领域覆盖 | 年级覆盖 | basic | standard | challenge | 达上限锚点 |
|---|---:|---:|---:|---|---:|---:|---|---|---:|---:|---:|---:|
| 语文 (`jext-chinese`) | 12 | 92 | 92 | 87–97 | 5 | 7.7 | 5/5 | 七/八/九 | 26 | 53 | 13 | 2 |
| 数学 (`jext-math`) | 16 | 108 | 108 | 103–113 | 5 | 6.8 | 4/4 | 七/八/九 | 36 | 55 | 17 | 0 |
| 英语 (`jext-english`) | 12 | 92 | 92 | 87–97 | 5 | 7.7 | 6/6 | 七/八/九 | 28 | 54 | 10 | 0 |
| 道德与法治 (`jext-morality`) | 10 | 83 | 83 | 78–88 | 5 | 8.3 | 5/5 | 七/八/九 | 24 | 42 | 17 | 2 |
| 历史 (`jext-history`) | 12 | 103 | 103 | 98–108 | 5 | 8.6 | 6/6 | 七/八/九 | 27 | 60 | 16 | 1 |
| 地理 (`jext-geography`) | 10 | 84 | 84 | 79–89 | 5 | 8.4 | 5/5 | 七/八 | 22 | 46 | 16 | 2 |
| 物理 (`jext-physics`) | 12 | 102 | 102 | 97–107 | 5 | 8.5 | 8/8 | 八/九 | 40 | 47 | 15 | 3 |
| 化学 (`jext-chemistry`) | 10 | 82 | 82 | 77–87 | 5 | 8.2 | 5/5 | 九 | 33 | 34 | 15 | 0 |
| 生物 (`jext-biology`) | 10 | 82 | 82 | 77–87 | 5 | 8.2 | 7/7 | 七/八 | 32 | 39 | 11 | 0 |
| 信息科技 (`jext-it`) | 8 | 56 | 56 | 51–61 | 5 | 7.0 | 5/5 | 七/八/九 | 19 | 29 | 8 | 0 |
| 科学 (`jext-science`) | 4 | 38 | 38 | 33–43 | 5 | 9.5 | 4/4 | 七/八/九 | 8 | 18 | 12 | 2 |
| 体育与健康 (`jext-pe`) | 4 | 36 | 36 | 31–41 | 5 | 9.0 | 4/4 | 七/八/九 | 12 | 18 | 6 | 1 |
| 艺术 (`jext-art`) | 6 | 49 | 49 | 44–54 | 5 | 8.2 | 5/5 | 七/八/九 | 16 | 24 | 9 | 1 |
| 劳动 (`jext-labor`) | 4 | 36 | 36 | 31–41 | 5 | 9.0 | 4/4 | 七/八/九 | 14 | 17 | 5 | 1 |
| 综合实践 (`jext-practice`) | 4 | 34 | 34 | 29–39 | 5 | 8.5 | 4/4 | 七/八/九 | 10 | 18 | 6 | 0 |

## 宽度观察

- **分类配额**：分类配额余量合计 75 点；要继续补充细点，需要先在 `outline` 层按流程调整分类 target/min/max（含 `allowedTotalMin/Max`）并同步生成物。
- **单锚点宽度**：当前每个锚点 4–10 个细点，上限为 10；15 个锚点已达上限；按上限计还有 263 个槽位（仅为容量，不代表真实缺口，需先核课标/考试要求）。
- **年级覆盖**：各分类的年级标签分布见上表；跨年级积累性内容允许标多个年级，化学仅九年级、物理八/九年级、生物七/八年级等属学段设置，不应为统一数字强行改动。
- **学科均衡**：细点最少的分类为 综合实践 34、体育与健康 36、劳动 36、科学 38、艺术 49；补充时应优先按课程标准和考试要求判断真实缺口，而不是单纯拉平数量。

## 锚点细点数 Top / Bottom

### 点数较多的锚点（优先评估是否已充分覆盖；达到 10 点后需先扩上限）

| 锚点 | 分类 | 细点 |
|---|---|---:|
| 中外音乐欣赏（`jext-art-music-appreciation`） | 艺术 | 10 |
| 文学文化常识与名著阅读（`jext-chinese-literary-culture`） | 语文 | 10 |
| 写作与语言综合运用（`jext-chinese-writing`） | 语文 | 10 |
| 地球与地图（`jext-geography-earth-map`） | 地理 | 10 |
| 世界居民、大洲与地区（`jext-geography-world-regions`） | 地理 | 10 |
| 两次世界大战、冷战与当代世界（`jext-history-world-3`） | 历史 | 10 |
| 生活劳动与营养烹饪（`jext-labor-daily-cooking`） | 劳动 | 10 |
| 文化自信与生态文明（`jext-morality-culture-ecology`） | 道德与法治 | 10 |
| 国家机构与民主法治（`jext-morality-state-governance`） | 道德与法治 | 10 |
| 体能发展与运动负荷（`jext-pe-fitness`） | 体育与健康 | 10 |
| 欧姆定律与电功率（`jext-physics-ohm-power`） | 物理 | 10 |
| 光现象与透镜（`jext-physics-optics`） | 物理 | 10 |
| 压强与浮力（`jext-physics-pressure-buoyancy`） | 物理 | 10 |
| 数据处理、图像与证据推理（`jext-science-data`） | 科学 | 10 |
| 科学探究与问题提出（`jext-science-inquiry`） | 科学 | 10 |
| 中国画、书法与传统工艺（`jext-art-chinese-art`） | 艺术 | 9 |
| 遗传、变异与生物进化（`jext-biology-genetics-evolution`） | 生物 | 9 |
| 微生物、生物技术与健康生活（`jext-biology-microbes-biotech`） | 生物 | 9 |
| 光合作用与呼吸作用（`jext-biology-photosynthesis-respiration`） | 生物 | 9 |
| 物质的变化、空气与氧气（`jext-chemistry-matter-oxygen`） | 化学 | 9 |

### 点数较少的锚点（优先核查是否确有缺口；不得为凑数硬加）

| 锚点 | 分类 | 细点 |
|---|---|---:|
| 数学建模与综合应用（`jext-math-modeling`） | 数学 | 4 |
| 反比例函数（`jext-math-inverse-proportion`） | 数学 | 5 |
| 勾股定理与直角三角形（`jext-math-pythagorean`） | 数学 | 5 |
| 图形变换与视图投影（`jext-math-transformations-views`） | 数学 | 5 |
| 议论文阅读（`jext-chinese-argumentative-reading`） | 语文 | 6 |
| 古诗文默写与名句理解（`jext-chinese-classics-recitation`） | 语文 | 6 |
| 情态动词与非谓语动词（`jext-english-modal-nonfinite`） | 英语 | 6 |
| 任务型阅读与信息转换（`jext-english-task-reading`） | 英语 | 6 |
| 数据、编码与数字表示（`jext-it-data-encoding`） | 信息科技 | 6 |
| 密码、加密与网络安全（`jext-it-security`） | 信息科技 | 6 |
| 不等式与不等式组（`jext-math-inequalities`） | 数学 | 6 |
| 一次函数（`jext-math-linear-functions`） | 数学 | 6 |
| 统计与概率（`jext-math-statistics-probability`） | 数学 | 6 |
| 音乐基础与识谱（`jext-art-music-theory`） | 艺术 | 7 |
| 美术造型、色彩与构图（`jext-art-visual-elements`） | 艺术 | 7 |
| 生物多样性、分类与保护（`jext-biology-biodiversity`） | 生物 | 7 |
| 碳和碳的氧化物（`jext-chemistry-carbon`） | 化学 | 7 |
| 化学与生活、材料与能源（`jext-chemistry-life-materials`） | 化学 | 7 |
| 古诗词鉴赏（`jext-chinese-poetry-appreciation`） | 语文 | 7 |
| 字音字形与书写规范（`jext-chinese-pronunciation`） | 语文 | 7 |

## 使用方式

- 本报告只读盘点，不修改任何知识点；持续补充任务按 `outline/EXPANSION-GUIDE.md` 执行。
- 每次补充前重跑本工具，优先处理“课程标准/教材/考试说明确有要求但未覆盖”的缺口，而不是单纯追求数量。
- 题目收集为可选项，不计入本盘点；以知识点覆盖为主。
