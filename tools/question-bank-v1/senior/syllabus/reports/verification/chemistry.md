# 验证记录 · 化学知识库（gks-chemistry）

- 验证者：gks-v-chemistry
- 日期：2027-01-01
- 结论：通过
- 复核轮次：第 2 轮（作者修订后复核；初验的 5 项阻塞问题 B1–B5 已全部关闭）

> 核验对象：`syllabus/data/chemistry/` 下 9 个模块、44 个知识点（gks-chemistry）。初验发现 5 项阻塞问题（B1–B5）；作者修订（task-107）后，本轮逐条复核 B1–B5、同步修改的 separation-testing / iron-copper / energy-electrochem / organic-structure-hydrocarbons 等点，并抽核 N1–N15。核验方式为只读检查数据、对照课标抽取文本与 gext 题组信息，并运行只读校验工具；本轮只更新本报告，未改动数据或其他文件。

## 覆盖核对

### 1. 范围、结构与点数

依据 `syllabus/plan.json` 中 `gks-chemistry` 条目（目标 ≥40 点、每模块 ≥3 点，共 9 个模块）和 `syllabus/AUTHORING-GUIDE.md` 第 1–5 节核验。对照 `sources/extracted/chemistry.txt` 的 `=== PAGE N ===` 物理页标记，必修课程五个主题与选择性必修模块 1–3 的内容要求位于 PDF 第 19–61 页；实验要求按各主题“学生必做实验”逐项核对。

| 模块 ID | 模块标题 | 点数 | 覆盖与结论 |
|---|---|---:|---|
| `chemistry-compulsory-1` | 必修·化学科学与实验探究 | 3 | 通过（附非阻塞建议） |
| `chemistry-compulsory-2` | 必修·常见的无机物及其应用 | 9 | 通过（B1 已关闭；附非阻塞建议） |
| `chemistry-compulsory-3` | 必修·物质结构基础与化学反应规律 | 4 | 通过（附非阻塞建议） |
| `chemistry-compulsory-4` | 必修·简单的有机化合物及其应用 | 3 | 通过（附非阻塞建议） |
| `chemistry-compulsory-5` | 必修·化学与社会发展 | 3 | 通过（附非阻塞建议） |
| `chemistry-experiments` | 化学实验与探究 | 4 | 通过（B3、B5 已关闭；附非阻塞建议） |
| `chemistry-selective-1` | 选择性必修1·化学反应原理 | 8 | 通过（附非阻塞建议） |
| `chemistry-selective-2` | 选择性必修2·物质结构与性质 | 5 | 通过（附非阻塞建议） |
| `chemistry-selective-3` | 选择性必修3·有机化学基础 | 5 | 通过（B2、B4 已关闭；附非阻塞建议） |

**总体**：gks-chemistry 共 44 点、9 个模块；44 ≥ 40，各模块 3–9 点，满足每模块 ≥3；点数在目标 +8 以内；模块文件与 plan 一一对应，无多写、少写模块，ID 全局唯一。复核确认 44 点、9 模块、模块文件、ID、`curriculumRef.pages`、`relatedGext` 均未改变。覆盖面无重大遗漏或整章缺失；点数分布（3/9/4/3/3/4/8/5/5）与各模块内容容量和高考权重基本相称，`chemistry-compulsory-2`、`chemistry-selective-1` 较密有合理依据，无凑数或空壳模块。

### 2. 课标条目覆盖

- **必修主题1（1.1–1.5）**：`gks-chemistry-science-inquiry` 覆盖 1.1、1.2；`gks-chemistry-mole-gas` 覆盖 1.1 中物质的量及相关物理量与学业要求；`gks-chemistry-solution-config` 覆盖 1.3、1.5 的溶液配制；1.4 安全与规则意识、1.3 实验基础由 `chemistry-experiments` 的 `gks-chemistry-lab-instruments-safety` 等承接。1.1–1.5 均有对应内容，无重大缺项。
- **必修主题2（2.1–2.7）**：2.1 → `gks-chemistry-classification-colloid`；2.2 → `gks-chemistry-redox`；2.3 → `gks-chemistry-electrolyte-ionic`；2.4 → `gks-chemistry-sodium`、`gks-chemistry-iron-copper`；2.5 → `gks-chemistry-chlorine`、`gks-chemistry-sulfur`、`gks-chemistry-nitrogen`；2.6 的价值与转化在 `gks-chemistry-silicon-materials`、`gks-chemistry-iron-copper` 等点体现；2.7 三项必做实验（铁及其化合物性质、不同价态含硫物质转化、化学沉淀法去除粗盐杂质离子）在相应元素点、`gks-chemistry-electrolyte-ionic`、`gks-chemistry-separation-testing` 及 `gks-chemistry-quantitative-inquiry` 中落实。铜及其化合物超出 2.4 字面“钠、铁”列举，有 2.5（铜与硝酸、浓硫酸）与 2.6/教材情境支撑；本轮已在 `gks-chemistry-iron-copper.boundary` 说明其属应用拓展、非 2.4 独立必学要求（N11 已处理）。
- **必修主题3（3.1–3.4）**：`gks-chemistry-atomic-periodic`（3.1）、`gks-chemistry-chemical-bond`（3.2）、`gks-chemistry-rate-limit`（3.3）、`gks-chemistry-energy-electrochem`（3.4）逐条对应；3.5 三项必做实验（同周期同主族性质递变、速率影响因素、化学能转化为电能）在对应知识与 `gks-chemistry-quantitative-inquiry` 中体现。
- **必修主题4（4.1–4.3）**：`gks-chemistry-organic-structure-hydrocarbons`、`gks-chemistry-ethanol-acetic` 覆盖 4.1、4.2；`gks-chemistry-bio-macromolecules` 覆盖 4.3；4.4 两项必做实验（搭建球棍模型、乙醇与乙酸主要性质）在对应内容与实验方法清单中体现。
- **必修主题5（5.1–5.5）**：`gks-chemistry-green-sustainability` 覆盖 5.1、5.5；`gks-chemistry-materials-health` 覆盖 5.2；`gks-chemistry-resources-environment` 覆盖 5.3、5.4；主题5无“学生必做实验”条目，教学提示中的情境与活动不作必做实验处理，处理恰当。
- **选择性必修1（3 主题）**：主题1 的 1.1–1.4 → `gks-chemistry-reaction-heat`、`gks-chemistry-hess-law`、`gks-chemistry-electrochemistry`；主题2 的 2.1–2.4 → `gks-chemistry-equilibrium-constant`、`gks-chemistry-reaction-rate`、`gks-chemistry-direction-control` 及平衡移动实验；主题3 的 3.1–3.6 → `gks-chemistry-ionization-ph`、`gks-chemistry-hydrolysis-precipitation`，中和滴定与盐类水解应用均有落点。无重大遗漏。
- **选择性必修2（3 主题）**：主题1 的 1.1–1.3 → `gks-chemistry-atomic-structure`、`gks-chemistry-periodic-properties`；主题2 的 2.1–2.5 → `gks-chemistry-bonding-molecular`、`gks-chemistry-intermolecular-coordination`、`gks-chemistry-crystals-unit-cell`；主题3 的 3.1–3.3（超分子、结构研究方法、结构研究价值）集中在 `gks-chemistry-crystals-unit-cell` 的“结构测定与研究方法”知识块，其中超分子标“（了解）”、X 射线衍射/原子光谱/分子光谱有专门条目。主题3未单列点，但内容要求已覆盖；`curriculumRef.section` 已补列 3.1、3.3（N12 已处理）。
- **选择性必修3（3 主题）**：主题1 的 1.1–1.3 → `gks-chemistry-organic-structure-isomer`；主题2 的 2.1–2.5 → `gks-chemistry-hydrocarbons`、`gks-chemistry-derivatives`、`gks-chemistry-organic-synthesis`；主题3 的 3.1–3.4 → `gks-chemistry-biopolymers`，糖类性质实验在 methods 中专门列出。无重大遗漏。
- **学生必做实验（共 18 项）**：配制一定物质的量浓度溶液；铁及其化合物性质；不同价态含硫物质转化；化学沉淀法去除粗盐杂质离子；同周期同主族元素性质递变；化学反应速率影响因素；化学能转化为电能；搭建球棍模型；乙醇、乙酸主要性质；简单电镀；制作简单燃料电池；探究影响化学平衡移动的因素；强酸强碱中和滴定；盐类水解应用；简单配合物制备；乙酸乙酯制备与性质；有机化合物常见官能团检验；糖类性质。18 项均在 `gks-chemistry-quantitative-inquiry` 的 methods 中点到，并在相应模块知识中有原理、操作、现象或检验落点；实验模块 4 点覆盖仪器与安全、气体制备、分离检验、定量与探究设计，结构合理。本轮 N15 补充了不同价态含硫转化、同周期同主族递变、搭建球棍模型的具体展开示例与指示剂用量说明（已处理）；部分实验仍依赖对应知识点概述而非独立操作条目，属知识库定位下的可接受安排。
- **重复与边界**：模块间存在合理的螺旋递进（如必修速率/平衡 → 选必1 K/Q；必修电化学 → 选必1 电化学；必修基本营养物质 → 选必3 生物大分子；必修材料 → 选必2 晶体/配合物）。初验指出的必修4乙炔/苯性质前置、必修3燃料电池酸碱介质电极反应与 boundary 不一致问题（N11），本轮已在 `gks-chemistry-organic-structure-hydrocarbons.boundary`、`gks-chemistry-energy-electrochem.boundary`、`gks-chemistry-iron-copper.boundary` 明确为选择性必修衔接/拓展或应用拓展，并同步说明同分异构边界；内容仍在“必修+选择性必修共通”范围内，边界与实际内容已一致，无阻塞问题。

### 3. 页码与章节定位

以抽取文本的 `=== PAGE N ===` 物理页为准，对 **44/44 点**核对 `curriculumRef.section` 与 `pages`（超过“每模块至少 2 点、合计 ≥30%”的最低要求），并复核 `plan.json` 的 `sourceNote` 页段说明。复核轮次确认 44 点 `pages` 未变、仍全部与抽取文本一致。

- **页码错误：0 项**。全部 `pages` 均以物理页标注，且能在抽取文本中找到对应内容要求；例如必修 1.1 在 PDF 第 19 页、2.1 在第 22 页、2.2–2.7 在第 23 页、3.1–3.3 在第 26 页、3.4 在第 26–27 页、4.1–4.3 在第 29–30 页、5.1–5.5 在第 31–32 页；选必1 的 1.1–1.4 在第 36 页、2.1 在第 38–39 页、2.2 在第 39 页、3.1–3.6 在第 41–42 页；选必2 的 1.1–1.3 在第 44–45 页、2.1–2.5 在第 47–48 页、3.1–3.3 在第 51 页；选必3 的 1.1–1.3 在第 53–54 页、2.1–2.5 在第 56–57 页、3.1–3.4 在第 58–59 页。未发现把印刷页码当物理页或反向错误。
- **章节错误：0 项**。`section` 的模块、主题与子条目名称均与课标原文一致，未发现引向无关主题或不存在条目。本轮 N12 已把 `gks-chemistry-equilibrium-constant` 补列“2.4 学生必做实验”、`gks-chemistry-crystals-unit-cell` 补列“主题3 3.1、3.3”、`gks-chemistry-biopolymers` 补列“3.1–3.4 学生必做实验”；相关 pages 本已覆盖，补列后页码与子条目均准确。

## 独立核验摘要

### 1. 复核方法

1. 对照初验报告（B1–B5、N1–N15）逐项读取 `syllabus/data/chemistry/` 下 44 个点的更新内容，重点核查 `gks-chemistry-sulfur`、`gks-chemistry-organic-synthesis`、`gks-chemistry-gas-preparation`、`gks-chemistry-hydrocarbons`、`gks-chemistry-lab-instruments-safety`，以及同步修改的 `gks-chemistry-separation-testing`、`gks-chemistry-iron-copper`、`gks-chemistry-energy-electrochem`、`gks-chemistry-organic-structure-hydrocarbons`、`gks-chemistry-atomic-periodic`、`gks-chemistry-chemical-bond`、`gks-chemistry-nitrogen`、`gks-chemistry-reaction-heat`、`gks-chemistry-ionization-ph`、`gks-chemistry-hydrolysis-precipitation`、`gks-chemistry-bonding-molecular`、`gks-chemistry-organic-structure-isomer`、`gks-chemistry-quantitative-inquiry` 等。
2. 逐条核对修订后的化学概念、方程式/离子方程式、反应条件与现象、实验操作与安全、合成路线与边界表述；对新增或改写的方程式重新配平并核对电荷、状态与条件。
3. 复核 44 点 `contentRequirements`、`knowledge`、`methods`、`commonMistakes`、`examFocus`、`formulas`、`boundary`、`curriculumRef`；检查是否出现新题/答案/图片/外链/占位及与课标原文的连续重合。
4. 独立统计并比对点数、模块数、ID、`curriculumRef.pages`、`relatedGext`；重新读取 gext 关联并确认 18 个题组均真实存在。
5. 重新运行只读 `node syllabus/tools/validate-syllabus.mjs --subject=chemistry`；未运行 `build-syllabus`，未写入数据或其他文件。

### 2. B1–B5 修改后的直接核验

- **B1（`gks-chemistry-sulfur`）**：`methods` 第 3 条已改为“先加足量稀盐酸酸化（含 Ag⁺ 先过滤除 AgCl），使 CO₃²⁻、SO₃²⁻ 转化为气体除去，再滴 BaCl₂；不能用 HNO₃ 等氧化性酸酸化或先加氧化剂，否则 SO₃²⁻ 被氧化为 SO₄²⁻ 造成假阳性”；`commonMistakes` 第 3 条同步更新。`gks-chemistry-separation-testing` 的 `knowledge` 与 `commonMistakes` 相关表述也同步改为“先加足量稀盐酸、不能用 HNO₃ 或先加氧化剂”；其 `methods` 未涉及 SO₄²⁻ 检验，保持原答题模板。核对后确认：全文剩余“先加氧化剂”均为明确的禁止性表述，不再有要求先加氧化剂的旧错误。
- **B2（`gks-chemistry-organic-synthesis`）**：`knowledge`“有机合成的思路”第 2 条已改为“通过氧化断裂、脱羧等缩短碳链……酯水解属于官能团转化（酯→羧酸和醇），不改变碳骨架的 C—C 连接，不属于缩短碳链”；`boundary` 保持“以教材和题给信息为准”。同时 N4 在“信息迁移与合成实例”补入苯→溴苯→苯酚钠→苯酚的高温高压/NaOH 条件，并说明以题给信息为准。核对后确认：不再把酯水解列为缩短碳链方法，新增条件与化学事实相符。
- **B3（`gks-chemistry-gas-preparation`）**：`knowledge`“典型气体的实验室制法”NO/NO₂ 条已改为“NO 不能点燃处理，应先与空气/O₂ 混合氧化为 NO₂ 后再用 NaOH 溶液吸收；NO 与 NO₂ 按适当比例混合时也可用 NaOH 溶液吸收：NO + NO₂ + 2NaOH = 2NaNO₂ + H₂O”；尾气处理条补充“Cl₂、SO₂、HCl、NO₂ 等用 NaOH 溶液吸收”。复核确认新增方程式配平、电荷与原子守恒正确，不再出现“NO 点燃处理”。
- **B4（`gks-chemistry-hydrocarbons`）**：三处（`knowledge`“炔烃与芳香烃”第 2 条、`methods` 第 3 条、`commonMistakes` 第 3 条）均已统一为“用 CuSO₄ 溶液除去 H₂S、PH₃；NaOH 溶液只能除 H₂S、不能除 PH₃；不可用酸性 KMnO₄ 溶液”。核对后确认：三处表述一致，无残留“PH₃ 用 NaOH 或 CuSO₄”的旧写法（`gks-chemistry-experiments` 中 H₂S 用 CuSO₄ 或 NaOH 是 H₂S 专用，与本点不冲突）。
- **B5（`gks-chemistry-lab-instruments-safety`）**：`knowledge`“实验安全与应急”已改为“酸沾到皮肤上：若是浓硫酸，先用干布迅速拭去，再用大量水冲洗；其他酸直接用大量水冲洗；随后涂 3%～5% 的 NaHCO₃ 溶液……”，保留碱沾皮肤、酒精/钠钾着火、电器着火等正确条目。核对后确认：浓硫酸关键安全特例已补齐，B5 关闭。`methods` 第 3 条仍有“酸碱溅到皮肤先大量水冲洗”的概括语，未再重复浓硫酸特例，作为 N16 非阻塞一致性建议记录。

### 3. 其余同步修改与 N 项抽核

- **N1（`gks-chemistry-atomic-periodic`）**：`formulas` 已改为“IVA～VIIA 族非金属元素最低负价 = 主族序数 − 8；H 最低负价为 −1”；`knowledge` 已改为“同周期主族元素（稀有气体除外）……原子半径逐渐减小”。核对正确，H 例外与稀有气体限定已补齐。
- **N2（`gks-chemistry-hydrocarbons`）**：已明确“不能与溴水发生加成反应，也不能使酸性 KMnO₄ 溶液褪色；液态烷烃可萃取溴水使水层褪色，属物理过程”；与必修4苯萃取溴水的区分一致。
- **N3（`gks-chemistry-organic-structure-isomer`）**：命名规则已补“烯烃、炔烃的主链应包含碳碳双键或三键，含官能团的化合物主链应包含主要官能团；从离不饱和键、主要官能团或支链最近的一端编号”，表述正确。
- **N4（`gks-chemistry-organic-synthesis`）**：苯酚合成路线与反应条件已补“溴苯在 NaOH 溶液、高温高压条件下水解生成苯酚钠，再加酸或通入 CO₂ 得到苯酚；以题给信息为准”，处理正确。
- **N5（`gks-chemistry-separation-testing`）**：粗盐提纯知识条已改为“无论用 BaCl₂ 还是 Ba(OH)₂，Na₂CO₃ 都必须在加入 Ba²⁺ 试剂之后加入”；`SO₄²⁻` 检验也同步改为“不能用 HNO₃ 等氧化性酸或先加氧化剂”。处理正确；`methods` 仍以“Na₂CO₃ 在 BaCl₂ 之后”概括标准路线，列 N17 非阻塞一致性建议。
- **N6（`gks-chemistry-nitrogen`）**：`commonMistakes` 第 2 条已改为“误以为 NH₄Cl 受热分解可直接制得 NH₃；实际 NH₃ 与 HCl 在管口重新化合，实验室用 NH₄Cl 与 Ca(OH)₂ 共热制 NH₃”，逻辑已通顺。
- **N7（`gks-chemistry-reaction-heat`）**：`knowledge` 已区分“敞开体系/封闭体系”的物质与能量交换，并把反应热限定为“恒温恒压且只做体积功时 Q_p = ΔH”；`formulas` 新增“Q_p = ΔH（恒温恒压、只做体积功）”。核对正确。
- **N8（`gks-chemistry-ionization-ph`、`gks-chemistry-hydrolysis-precipitation`）**：含氟牙膏已从 pH 调控条移至沉淀溶解平衡应用，并说明与 F⁻ 参与羟基磷灰石的沉淀溶解平衡及同离子效应有关；`ionization-ph` 该条标题改为“离子平衡应用”。处理正确。另 `ionization-ph` 与 `quantitative-inquiry` 均补充“指示剂一般 2～3 滴、不能过多”，与 N15 一并落实。
- **N9（`gks-chemistry-bonding-molecular`）**：`examFocus` 已改为“等电子体多作信息题或拓展，不作为必考”；`knowledge` 仍标“（了解）”、`boundary` 仍限定“只作概念与简单判断”，定位一致。超分子（`crystals-unit-cell`，课标 3.1，了解）、不饱和度（`organic-structure-isomer`，简单推断）、ΔG（`direction-control`，仅定性）边界保持恰当。
- **N10（`gks-chemistry-chemical-bond`）**：电子式表述已改为“NaCl 中 Na⁺ 的电子式为 Na⁺，Cl⁻ 的电子式要在 Cl 周围标出 4 对电子（8 个电子），外加方括号和负电荷，不能简写成 Na⁺[:Cl:]⁻”；不再给出不完整电子式作标准示例。
- **N11（`gks-chemistry-organic-structure-hydrocarbons`、`gks-chemistry-energy-electrochem`、`gks-chemistry-iron-copper`）**：三处 `boundary` 已分别明确：乙炔制取与性质、苯的取代属选必3衔接/拓展，同分异构以碳架为主兼及简单官能团异构；氢氧燃料电池酸/碱介质电极反应属选必1衔接/拓展；铜及其化合物主要结合 2.6 与 2.5 硝酸/浓硫酸情境、属应用拓展而非 2.4 独立必学。内容仍在必修+选必共通范围，边界已与内容一致。`iron-copper.curriculumRef.section` 仍列 2.4、2.6（未补 2.5），建议见 N18，不阻塞。
- **N12（`gks-chemistry-equilibrium-constant`、`gks-chemistry-crystals-unit-cell`、`gks-chemistry-biopolymers`）**：三处 `section` 已分别补列 2.4 学生必做实验、主题3 3.1/3.3、主题3 3.1–3.4 学生必做实验；pages 分别仍为第 38–39、48/51、58–59 页，均正确。
- **N13（relatedGext 宽/空关联）**：作者未改关联；本轮复核映射与初验完全一致，43/44（97.7%）、18 个 gext-chemistry 点均真实且全部被使用，`green-sustainability` 保持 `[]`。维持初验口径：真实、总体相关，宽/空关联可接受；不阻塞。
- **N14（`contentRequirements` 与课标原句重合）**：44 点 `contentRequirements` 已整体改写。只读连续片段比对显示，`contentRequirements` 与课标抽取文本的最长连续重合降至约 23 字（`organic-synthesis` 一处），其余均低于 20 字；`knowledge`/`methods`/`commonMistakes`/`examFocus` 仅保留 `science-inquiry` 科学探究要素列举（约 38 字）与 `reaction-heat` 内能定义（约 22 字）等标准表述，无整段照抄。N14 已处理。
- **N15（实验模块细节、指示剂用量）**：`quantitative-inquiry` 的 methods 已为不同价态含硫转化、同周期同主族递变、搭建球棍模型补充具体展开示例；指示剂用量过大已说明“本身会消耗标准液或使终点颜色判断受影响，一般滴加 2～3 滴”。核对正确；实验模块未新增独立操作条目，仍为跨模块方法设计，属可接受安排。

### 4. 全量准确性核查结果

- **化学用语与方程式**：全部化学方程式、离子方程式、电极反应式、热化学方程式逐条检查配平、电荷、状态和条件；**未发现配平、电荷或状态标注错误**。复核重点包括新增的 `NO + NO₂ + 2NaOH = 2NaNO₂ + H₂O`、B1/B4 修订后的检验/除杂表述、B2 的合成路线与条件、`Q_p = ΔH`、`NO` 尾气处理等，均正确。
- **计算与守恒**：ΔH=−285.8/−571.6/−57.3/−92.4 kJ·mol⁻¹、C/CO 燃烧热组合 −110.5 kJ·mol⁻¹、Na₂O₂ 每 1 mol O₂ 转移 2 mol e⁻、NaCl/CsCl/干冰晶胞微粒数、金刚石/石墨环与键数、1 pm=10⁻¹⁰ cm、1 nm=10⁻⁷ cm、25 ℃ K_w=1.0×10⁻¹⁴、100 ℃ 中性 pH≈6、1 mol HCHO→4 mol Ag、滴定误差方向等均正确；未发现单位、符号、有效数字或数值错误。
- **结构、晶胞与配合物**：Cr/Cu 电子排布特例、Fe²⁺/Fe³⁺/Cr³⁺/Cu²⁺ 电子排布、VSEPR/杂化/极性/手性、[Cu(NH₃)₄]²⁺/[Ag(NH₃)₂]⁺/[Fe(SCN)]²⁺/[Fe(CN)₆]³⁻/[AlF₆]³⁻、NaCl/CsCl/干冰/金刚石/石墨、石墨六元环 2 C+3 C—C、氢键与分子间作用力等均正确；电子式已改为完整文字说明（N10 已处理），未发现结构表述错误。
- **元素化合物与实验**：Na、Cl、Fe、Cu、S、N、Si 的主要性质、现象、转化与除杂检验整体准确；B1（SO₄²⁻ 检验）、B3（NO 尾气处理）、B4（PH₃ 除杂）均已修正，未发现其他阻塞错误。同步修改的 `gks-chemistry-separation-testing`、`gks-chemistry-nitrogen`、`gks-chemistry-iron-copper` 未引入新问题。
- **实验操作与安全**：仪器选择、加热、过滤、蒸发、蒸馏、萃取分液、重结晶、气密性、净化/干燥/收集/尾气、粗盐提纯顺序、离子检验、滴定操作、误差分类等正确覆盖；B5（浓硫酸沾皮肤先干布拭去）已修正，未发现其他安全阻塞问题。`gks-chemistry-gas-preparation` 的尾气处理、`gks-chemistry-quantitative-inquiry` 的实验评价与指示剂说明同步核对无误。
- **有机化学**：官能团、系统命名、同分异构（碳架/位置/官能团/顺反/对映）、烷烃/烯烃/炔烃/芳香烃、卤代烃/醇/酚/醛/酮/羧酸/酯/胺/酰胺/醚、糖类/油脂/蛋白质/核酸、加聚/缩聚、单体/链节互推、合成路线与条件（卤代烃水解/消去、醇消去/氧化、酯化、苯硝化、银镜/Cu(OH)₂、苯酚与 CO₂ 等）整体准确；B2、B4 已修正，N2、N3、N4、N11、N14 已处理，未发现新阻塞。
- **课标范围**：未发现把大学有机机理、量子化学、R/S、旋光定量、晶体场/稳定常数、电极电势定量、K–ΔG 关系等作为必考；等电子体已明确“信息题/拓展、不作必考”（N9），超分子、不饱和度、ΔG、手性、XRD 等边界保持恰当；N11 的必修/选必衔接表述已在 boundary 明确。无超纲阻塞。
- **可学性**：44 点知识正文 493–1420 字（平均约 891 字），每点 3–4 个知识块、9–16 条实质要点，methods 2–4 条、commonMistakes 1–3 条、examFocus 58–94 字；概念、条件、方法、易错点、高考考查方式齐全，无空泛凑字或内部自相矛盾的整点。修订后各点内容仍达到“可学”标准。

### 5. 逐模块结论与高风险核验（复核后）

1. **必修·化学科学与实验探究（`chemistry-compulsory-1`，3 点）——通过（附非阻塞建议）**。物质的量/N_A/摩尔质量/气体摩尔体积/阿伏加德罗定律、c 与溶液配制步骤、容量瓶、误差分析核对正确；c=1000ρw/M、c₁V₁=c₂V₂、480 mL→500 mL 容量瓶等表述规范；`contentRequirements` 已按 N14 改写。未发现阻塞问题，同步复核无新问题。
2. **必修·常见的无机物及其应用（`chemistry-compulsory-2`，9 点）——通过（附非阻塞建议；B1 已关闭）**。分类/胶体、氧化还原、电解质电离/离子反应/共存/检验、粗盐提纯、Na/Cl/Fe/Cu/S/N/Si 的方程式、条件、现象与计算整体准确；B1 的 SO₄²⁻ 检验已改为先稀盐酸酸化、排除 SO₃²⁻/CO₃²⁻、禁止氧化性酸/先加氧化剂，`commonMistakes` 同步修正；N5 的 Ba(OH)₂ 表述、N6 的 NH₄Cl 易错点、N11 的铜边界已处理。复核未发现新问题。
3. **必修·物质结构基础与化学反应规律（`chemistry-compulsory-3`，4 点）——通过（附非阻塞建议）**。核素/同位素、1–20 号原子结构、周期表结构、同周期/同主族递变、金属性/非金属性判据、离子键/共价键、空间构型、键能与反应热、速率与平衡限度、原电池/化学电源/燃料电池、吸放热与 ΔH 核对正确；N1 的 H 例外与主族/稀有气体限定、N10 的电子式表述、N11 的燃料电池边界均已修正。无新问题。
4. **必修·简单的有机化合物及其应用（`chemistry-compulsory-4`，3 点）——通过（附非阻塞建议）**。甲烷/烷烃、乙烯/乙炔/苯结构、同分异构、乙醇/乙酸/酯化与水解、葡萄糖银镜反应、淀粉/纤维素、油脂/蛋白质、加聚/缩聚、尼龙-66、PET 等核对正确；N11 已在 boundary 明确乙炔制取/性质、苯的取代属选必3衔接/拓展，同分异构以碳架为主兼及简单官能团异构；`contentRequirements` 改写后无新问题。
5. **必修·化学与社会发展（`chemistry-compulsory-5`，3 点）——通过（附非阻塞建议）**。绿色化学/原子经济性/清洁生产、材料分类与合金、药物合成与健康、补铁剂/抗酸药/维生素 C、海水提溴提镁、金属冶炼、煤/石油综合利用、合成氨、硫酸工业、氯碱、酸雨/富营养化/石灰石—石膏法、CO₂ 与酸雨区分等均正确；`contentRequirements` 已按 N14 改写；N13 宽/空关联维持可接受。无新问题。
6. **化学实验与探究（`chemistry-experiments`，4 点）——通过（附非阻塞建议；B3、B5 已关闭）**。仪器与加热操作、安全标识与应急、过滤/蒸发/蒸馏/萃取分液/重结晶、气体制备、离子检验、粗盐提纯、定量实验、误差分类与探究设计整体扎实；B3 已删除“NO 点燃处理”，改为氧化/碱液吸收并给出正确吸收方程式；B5 已补齐浓硫酸沾皮肤“先干布拭去”的关键步骤；N5、N15 已处理。`methods` 中“酸碱溅到皮肤先大量水冲洗”的概括语见 N16，不阻塞。
7. **选择性必修1·化学反应原理（`chemistry-selective-1`，8 点）——通过（附非阻塞建议）**。焓变/热化学方程式/燃烧热/中和热、盖斯定律、速率与活化能/催化剂、K/Q/三段式/转化率、勒夏特列与合成氨条件、电离平衡/K_a/K_w/pH/中和滴定/指示剂/误差、盐类水解/双水解/化肥混用、K_sp/Q_c/沉淀转化、原电池/电解池/铅蓄电池/燃料电池/氯碱/腐蚀与防护均核对正确；N7 的敞开/封闭体系与 Q_p=ΔH、N8 的含氟牙膏归类、N12 的 section 2.4、指示剂 2～3 滴均已落实。无新问题。
8. **选择性必修2·物质结构与性质（`chemistry-selective-2`，5 点）——通过（附非阻塞建议）**。1–36 号电子排布、Cr/Cu 特例、Fe²⁺/Fe³⁺/Cr³⁺/Cu²⁺、构造原理顺序、第一电离能反常、电负性、周期表分区（He 在 s 区）、σ/π 键、VSEPR/杂化、键角、极性、手性、配合物组成与实验、范德华力/氢键、金属键、四类晶体、晶胞均摊与密度、石墨/金刚石/干冰/NaCl/CsCl、原子/分子光谱与 XRD、超分子“了解”等均正确；N9 的等电子体 examFocus 表述、N12 的 section 3.1/3.3 已落实。无新问题。
9. **选择性必修3·有机化学基础（`chemistry-selective-3`，5 点）——通过（附非阻塞建议；B2、B4 已关闭）**。官能团/命名/同分异构/不饱和度/谱图、烃的结构与性质、烯烃顺反异构、乙炔燃烧与制备、苯及同系物、卤代烃水解/消去、醇/酚/醛/酮/羧酸/酯/胺/酰胺/醚、银镜/新制 Cu(OH)₂/苯酚与 CO₂、糖类/核酸/氨基酸/蛋白质、加聚/缩聚/单体链节互推等整体准确；B2 已把“酯水解”从缩短碳链中剔除并说明其为官能团转化；B4 三处已统一为 CuSO₄ 除 H₂S/PH₃；N2、N3、N4、N12、N14 已落实。无新问题。

### 6. 基准题关联（relatedGext）

- **真实性与覆盖**：复核确认关联未变：44 点中 43 点有 `relatedGext`，关联率 **43/44 = 97.7%**；共引用 **18 个**不同的 `gext-chemistry-*` 题组，18 个均为 `extension/taxonomy-plan.json` 中真实存在的化学点，且各自 `extension/bank/points/<id>.json` 存在；无虚构 ID、无跨学科/其他 gext 点，无重复凑数。全库 18 个化学 gext 点均被至少引用一次。仅 `gks-chemistry-green-sustainability` 为 `[]`，符合“没有合适题组允许为空”的规则（97.7% ≥ 80%）。
- **相关性**：题组主题/标签与点主题总体紧密对应：如物质的量/溶液配制→`gext-chemistry-basic-language`、`gext-chemistry-comprehensive`；氧化还原/离子→`gext-chemistry-redox`、`gext-chemistry-ionic`；Na/Cl、Fe/Cu、S/N、Si→同名元素题组；速率平衡、水溶液、电化学、热化学、结构、有机烃/衍生物/合成、实验题组均与点主题相符。`science-inquiry`→`gext-chemistry-experiments`、`bio-macromolecules`/`derivatives`/`biopolymers`→`gext-chemistry-organic-derivatives`+`gext-chemistry-organic-synthesis`、`energy-electrochem`→`gext-chemistry-thermochem`+`gext-chemistry-electrochem` 等属合理近邻关联。
- **略宽/空关联**：`gks-chemistry-materials-health` 仅关联 `gext-chemistry-silicon-materials`，题组只覆盖无机非金属材料；`gks-chemistry-resources-environment` 关联 `gext-chemistry-sulfur-nitrogen`，题组侧重硫氮化合物性质与工业制备，对海水/金属冶炼/煤石油综合利用覆盖有限。按“不强求精确对应、允许 1–2 个近邻题组”的口径，**可以接受**；如需优化，可为 materials-health 补第二个 `gext-chemistry-organic-derivatives` 或 `gext-chemistry-experiments`，为 resources-environment 补 `gext-chemistry-silicon-materials`/`gext-chemistry-comprehensive`；green-sustainability 维持 `[]` 合理。N13 维持非阻塞。
- **结论**：真实、总体相关、覆盖率高；无阻塞问题。

### 7. 格式与合规

- 运行 `node syllabus/tools/validate-syllabus.mjs --subject=chemistry`：**PASS，0 error / 0 warning**；输出“化学（chemistry）：44/40 点，9/9 模块；关联基准题组 43/44 点，涉及 18 个 gext 题组”。独立计数与之一致。
- 字段/体量：每点 `contentRequirements` 3 条、`knowledge` 3–4 块、每块 2–6 条、全点 9–16 条；`methods` 2–4 条；`commonMistakes` 1–3 条；`examFocus` 均非空且 58–94 字；`formulas` 按点需要 0–5 条；`boundary` 44 点均填写。知识正文 493–1420 字（平均约 891 字），均高于 320 预警线；ID 均符合 `gks-chemistry-*` 小写连字符规范且唯一。
- 禁用内容扫描：全部 JSON 未发现 `http`/`www`、图片或图片链接、`TODO`/待补/占位、答案/解析/例题/真题/模拟题、`![]`、`.png`/`.jpg` 等；没有编造题目、答案、题目 ID，没有外部链接或营销/保分表述。正文有“如……”“例：……”用于知识举例或热化学方程式示例，不是新题。
- 原创性：44 点 `contentRequirements` 已整体改写，连续重合最长约 23 字（`organic-synthesis` 一处），其余低于 20 字；`knowledge`/`methods`/`commonMistakes`/`examFocus` 与课标抽取文本基本为 0 连续重合，仅 `science-inquiry` 科学探究要素列举（约 38 字）与 `reaction-heat` 内能定义（约 22 字）等标准表述接近，不构成整段照抄。N14 已关闭。
- 修改边界：本轮只读复核并更新本报告；未改 `syllabus/data/chemistry/`、`plan.json`、`sources/`、`tools/`、`extension/`、其他学科或其他报告；未运行构建。作者修订的数据变更由 task-107 记录，本报告仅记录复核结论。

### 8. 验证方法局限与不确定项

1. **来源形态**：页码/章节以 `sources/extracted/chemistry.txt` 的 PAGE 标记和文本内容为准，未逐页目视 PDF 版式；抽取文本的公式字体/表格顺序噪声不影响本次核对的内容要求、实验条目与页码判断，但若 PDF 原页排版与抽取顺序不同，个别 section 的视觉位置可能略有差异。
2. **准确性依据**：化学正确性依据高中课标、通用高中化学教材与标准实验室规范独立判断，未使用官方答案卷、某一省份考试说明或教辅；对“浓硫酸沾皮肤”“PH₃ 除杂”“SO₃²⁻/SO₄²⁻ 检验”“NO 尾气处理”“酯水解与碳链缩短”等，采用通用高中化学与实验室安全规范判断，不同地区/教材的表述可能略有差异，但本轮关闭的 B1–B5 均有明确化学/安全依据，不属地区差异。
3. **relatedGext**：相关性依据 gext 点标题、题组主题与题目标签/部分题干判断，未逐题通读全部 90 道题；宽关联的可接受性基于“不强求精确对应”的验证口径，不代表每道题都适配。
4. **“可学”判断**：以知识结构、字数、条数、概念—条件—方法—易错点—examFocus 的完整性衡量，未进行课堂试用或学生测试。
5. **模块边界判断**：乙炔/苯性质前置、燃料电池电极反应、铜及其化合物是否属于必修模块，属“模块定位/衔接”的范围解释；本轮已在 boundary 说明为衔接/拓展或应用拓展，列为非阻塞，若负责人采用更严格的逐模块课标口径，可进一步调整。
6. **残留非阻塞项**：`gks-chemistry-lab-instruments-safety` 的 methods 概括语、`gks-chemistry-separation-testing` 的 methods 标准路线概括、`gks-chemistry-iron-copper` 的 section 未补 2.5，分别作为 N16–N18 记录；不影响通过结论。
7. **状态**：本报告为 2027-01-01 第 2 轮复核快照；作者修订后未发现新的阻塞问题。

## 问题清单

**无阻塞性问题（B1–B5 已关闭）。**

### 已关闭的阻塞问题复核（原 B1–B5）

| 编号 | 点 ID（模块） | 复核结果 |
|---|---|---|
| B1 | `gks-chemistry-sulfur`（必修·常见的无机物及其应用） | **已关闭**。`methods` 与 `commonMistakes` 已改为先加足量稀盐酸酸化、排除 CO₃²⁻/SO₃²⁻、禁止 HNO₃ 或先加氧化剂；`gks-chemistry-separation-testing` 同步更新。全文剩余“先加氧化剂”均为禁止性正确表述，无旧错误残留。 |
| B2 | `gks-chemistry-organic-synthesis`（选择性必修3·有机化学基础） | **已关闭**。已改为“氧化断裂、脱羧等缩短碳链”，并明确“酯水解属于官能团转化，不改变 C—C 骨架，不属于缩短碳链”；同时补充苯酚合成条件（N4）。 |
| B3 | `gks-chemistry-gas-preparation`（化学实验与探究） | **已关闭**。已改为“NO 不能点燃处理”，先氧化为 NO₂ 后用 NaOH 吸收；补充 NO+NO₂+2NaOH=2NaNO₂+H₂O，方程式配平/电荷/原子守恒正确；尾气处理条同步补 NO₂。 |
| B4 | `gks-chemistry-hydrocarbons`（选择性必修3·有机化学基础） | **已关闭**。`knowledge`、`methods`、`commonMistakes` 三处统一为 CuSO₄ 溶液除 H₂S、PH₃；明确 NaOH 只能除 H₂S、不能除 PH₃，且不可用酸性 KMnO₄。 |
| B5 | `gks-chemistry-lab-instruments-safety`（化学实验与探究） | **已关闭**。`knowledge` 已改为“浓硫酸先用干布迅速拭去，再用大量水冲洗，随后涂 3%～5% NaHCO₃；其他酸直接用大量水冲洗”；碱、Na/K、电器着火等条目保留。`methods` 概括语见 N16，非阻塞。 |

### 非阻塞建议（不阻塞通过）

- **N1–N12、N14、N15 复核结果**：均已按修订落实（详见“独立核验摘要”第 3 节）：N1 公式 H 例外与原子半径限定、N2 液态烷烃溴水萃取区分、N3 命名主链限定、N4 苯酚合成条件、N5 Ba(OH)₂/Ba²⁺ 试剂顺序、N6 NH₄Cl 制 NH₃ 易错点、N7 敞开/封闭体系与 Q_p=ΔH、N8 含氟牙膏归类、N9 等电子体信息题/拓展定位、N10 电子式完整说明、N11 模块边界、N12 section 子条目、N14 contentRequirements 改写、N15 实验展开示例与指示剂用量。**N13** 维持初验口径：43/44 关联、18 个 gext 真实且全被使用，宽/空关联可接受，可选优化。
- **N16（可选，安全表述一致性）**：`gks-chemistry-lab-instruments-safety.methods` 第 3 条仍写“酸碱溅到皮肤先大量水冲洗，再按性质处理，不能先中和”。`knowledge` 已明确浓硫酸先干布拭去，建议 methods 同步加一句“浓硫酸先干布拭去”，避免断章取义；不阻塞。
- **N17（可选，表述一致性）**：`gks-chemistry-separation-testing.methods` 第 2 条仍以“Na₂CO₃ 在 BaCl₂ 之后”概括标准粗盐路线；`knowledge` 已覆盖 BaCl₂/Ba(OH)₂ 两种情形。建议改为“Na₂CO₃ 在 Ba²⁺ 试剂之后”，与知识条一致；不阻塞。
- **N18（可选，溯源完整性）**：`gks-chemistry-iron-copper.curriculumRef.section` 仍列“2.4 金属及其化合物、2.6 物质性质及物质转化的价值”；`boundary` 已说明铜主要来自 2.6 与 2.5 硝酸/浓硫酸情境。建议 section 补列 2.5，便于溯源；不阻塞。

## 修复与复核

- **复核轮次与范围**：2027-01-01 第 2 轮复核（作者修订 task-107 完成后）。初验 5 项阻塞问题 B1–B5 逐条核查，同时复核同步修改的 `gks-chemistry-separation-testing`、`gks-chemistry-iron-copper`、`gks-chemistry-energy-electrochem`、`gks-chemistry-organic-structure-hydrocarbons`、`gks-chemistry-atomic-periodic`、`gks-chemistry-chemical-bond`、`gks-chemistry-nitrogen`、`gks-chemistry-reaction-heat`、`gks-chemistry-ionization-ph`、`gks-chemistry-hydrolysis-precipitation`、`gks-chemistry-bonding-molecular`、`gks-chemistry-organic-structure-isomer`、`gks-chemistry-quantitative-inquiry` 等，并抽核 N1–N15。
- **复核结果**：B1–B5 全部关闭；N1–N12、N14、N15 的可操作项均已落实；N13 维持可接受；同步修改点未引入新的化学事实错误、方程式错误、配平/电荷错误或安全表述错误。44 点、9 模块、ID、`curriculumRef.pages`、`relatedGext` 均未改变；页码错误 0、章节错误 0。
- **校验结果**：重新运行 `node syllabus/tools/validate-syllabus.mjs --subject=chemistry` 为 **PASS，0 error / 0 warning**（44/40 点、9/9 模块、43/44 关联、18 个 gext 题组）；禁用内容扫描仍全部无命中；知识正文 493–1420 字（平均约 891 字），`contentRequirements` 与课标最长连续重合降至约 23 字；44 点 boundary 均填写。
- **复核结论**：**通过**。**无阻塞性问题（B1–B5 已关闭）**；无需进一步修复。N16–N18 为可选一致性/溯源建议，不阻塞通过；如后续修订可按普通完善处理。
- **记录**：本轮验证者只读复核并更新本报告 `syllabus/reports/verification/chemistry.md`，未改数据、其他学科或其他文件，未运行 `build-syllabus`；作者修订内容由 task-107 记录。复核通过，task-97 已按流程标记 complete。
