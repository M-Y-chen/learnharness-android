# gks-1.0 高考考纲与课标知识库 · 写作与验证契约

> 面向：9 个学科的写手、独立验证者与后续维护者  
> 适用范围：`senior/syllabus/`

> **2027-01-01 持续扩充说明**：在首版 9 门高考科目（65 模块 / 396 个知识点）基础上，本指南新增“拓展方向（`layer: "extension"`）”规则，用于 senior 知识网络的 v1 方向（天文与地球、经济与决策、学习与心理、计算机与逻辑）。首批落库“计算机与逻辑”（slug=`tech`）。拓展方向不属于统一高考 9 科必考范围，须在 `scopeNote`、手册与验证报告中明确标注；其 `gextCategoryId` 为 `null`、`relatedGext` 可为空，不适用 80% 题组关联率要求；题组/题目缺口登记在 `reports/EXPANSION-BACKLOG.md`。9 门高考科目的原有字段、校验标准与独立验证要求保持不变。持续扩充记录见 `reports/EXPANSION-LOG.md`。

## 1. 目标与边界

本库要解决的不是“再多出几道题”，而是先把 **9 门高考文化科目的知识点做全、做细、做成可学的内容**，并逐步补齐 senior 网络中的高中拓展/素养方向：

- 以《普通高中课程标准（2017 年版 2020 年修订）》的**必修 + 选择性必修**内容要求为主要范围依据；
- 以《中国高考评价体系》的“一核四层四翼”作为能力与情境参照（它不是考试大纲，也不是范围规范）；
- 每个知识点写清楚“是什么、包含什么、怎么用、易错在哪、高考怎么考”，而不是只列标题；
- 先做知识层，**基准题沿用已验收的 gext-1.0 题组（810 题）**，本轮不按每点 5 题重新出题，也不新增题组；一个新知识库点可关联 1–2 个已有 `gext-*` 题组作为基准练习，没有直接对应题组的可标 `[]`（后续再补题）。

范围限制：

1. 不超出普通高中必修与选择性必修共通要求；不把大学先修、竞赛、课标明确标注为“选学/不作考试要求”的内容列为核心考点。
2. 不针对某一省份押题；不编造考试说明、政策、数据或引文。具体考试范围、题型、分值、选考规则以考生所在省份当年考试说明和官方样卷为准。
3. 不把《中国高考评价体系》当作考纲；不把“覆盖知识点”宣传为“保证得分”。
4. 英语按英语语种；听力采用文字化材料，不替代真实音频与口语训练；其他小语种不在本库范围。

## 2. 官方来源与定位方法

### 2.1 已入库来源

- 原始通知：<http://www.moe.gov.cn/srcsite/A26/s8001/202006/t20200603_462199.html>（教材〔2020〕3号）
- 官方附件：<http://www.moe.gov.cn/srcsite/A26/s8001/202006/W020200603315372317586.zip>
- 本库留存：`sources/official/` 下 11 份 PDF（课程方案 + 9 门高考科目课程标准 + 拓展方向所用的信息技术课程标准），来源、SHA-256、页数见 `sources/manifest.json` 与 `sources/README.md`。
- 检索文本：`sources/extracted/<subject>.txt`，由 PDF 抽取，含 `=== PAGE N ===` 分页标记。**PAGE N 是 PDF 文件的物理页序号（从 1 起）**，不是书上印刷页码；`curriculumRef.pages` 可用“PDF 第 N 页 / 第 N–M 页”定位。
- 参考框架：教育部《中国高考评价体系》答记者问（<http://www.moe.gov.cn/jyb_xwfb/s271/202001/t20200107_414613.html>）；中国教育考试网考试大纲栏目（<https://www.neea.cn/xhtml1/folder/1509/4950-1.htm>，抓取时可见最新条目为 2019 年；国家层面近年未发布统一现行高考考纲，故不能把 2019 大纲直接当现行范围）。

> 抽取文本可能有公式字体/表格顺序噪声，**以 PDF 原文和官方课程内容为准**；找不到准确页码时，至少写清官方章节/主题名，并在验证时由验证者核对。不得编造页码或课标引文。

### 2.2 每个点的依据格式

`curriculumRef` 必填：

```json
"curriculumRef": {
  "section": "必修课程·主题一 预备知识·1. 集合",
  "pages": "PDF 第 25–27 页"
}
```

- `section` 应能在对应课程标准中找到对应模块/主题/条目；历史可用“1.7 晚清时期的内忧外患与救亡图存”等条目号；地理可用“必修1 1.6 大气受热过程”等。
- `pages` 至少给出一个 PDF 物理页或页码范围；格式统一以 `PDF` 开头。
- 若一个知识点来自多个课标条目，合并写清条目号与页码，不夸大来源。

## 3. 数据文件与字段

每个学科一个目录，**每个模块一个 JSON 文件**：

```text
syllabus/data/<slug>/<moduleId>.json
```

`slug` 与 `plan.json` 一致：`chinese`、`math`、`english`、`physics`、`chemistry`、`biology`、`politics`、`history`、`geography`；`moduleId` 必须使用 `plan.json` 中该学科的模块 id（例如 `math-comp-preparatory`）。每个目录只能包含 plan 中列出的模块文件，不得放临时文件、草稿或额外文件。

### 3.1 模块文件顶层结构

```json
{
  "schemaVersion": 1,
  "syllabusVersion": "gks-1.0",
  "subjectId": "gks-math",
  "moduleId": "math-comp-preparatory",
  "moduleTitle": "必修·预备知识",
  "points": [
    { "id": "gks-math-set-concept", "title": "集合的概念与表示", "...": "见 3.2" }
  ]
}
```

- `points` 数量必须 ≥ 该学科的 `minPointsPerModule`（见 plan.json）。
- 全学科点数必须 ≥ `targetPoints`，建议不要超过 `targetPoints + 8`；宁可在目标附近精细拆分，不要凑重复条目。
- 全学科 `points` 的 `id` 必须全局唯一，格式 `gks-<slug>-<kebab>`，小写字母/数字/连字符，不以连字符结尾。
- 一门学科的所有模块写完后，才构成完整学科数据；建设过程中可每写完一个模块就运行 `--subject=<slug> --module=<moduleId>` 局部自检（此时允许其他模块尚未写入）。

### 3.2 知识点对象

```json
{
  "id": "gks-math-set-concept",
  "title": "集合的概念与表示",
  "curriculumRef": {
    "section": "必修课程·主题一 预备知识·1. 集合",
    "pages": "PDF 第 25–27 页"
  },
  "contentRequirements": [
    "理解集合的含义，会用符号语言表示集合，能判断元素与集合的关系。",
    "掌握集合的常用表示方法，能根据对象特征选择恰当的表示方式。"
  ],
  "knowledge": [
    {
      "heading": "集合与元素",
      "bullets": [
        "集合是把某些确定的、互异的对象作为一个整体来研究；对象称为元素。",
        "元素与集合只有“属于”和“不属于”两种关系，分别记作 ∈ 与 ∉。"
      ]
    },
    {
      "heading": "表示方法",
      "bullets": [
        "常用表示方法：自然语言、列举法、描述法、区间与 Venn 图；表示时要注意元素的确定性与互异性。",
        "用描述法表示集合时，要写清代表元素的取值范围与共同特征，例如 {x | x²−1=0, x∈R}。"
      ]
    }
  ],
  "formulas": [],
  "methods": [
    "判断对象能否组成集合时，先看确定性，再看互异性。",
    "含参数的集合问题，先根据元素互异性与属于关系列式，再回代检验。"
  ],
  "commonMistakes": [
    "把空集与 {0} 混淆；忽略集合元素的互异性。"
  ],
  "examFocus": "常以选择题/填空题考查集合表示、元素与集合关系、含参集合的互异性；也在集合运算与逻辑用语中作为基础步骤出现。",
  "relatedGext": ["gext-math-sets-logic"],
  "boundary": "不涉及集合论公理、无穷集合的势或大学抽象代数内容。"
}
```

必填字段与下限：

| 字段 | 要求 |
|---|---|
| `id` | 见 3.1；全局唯一 |
| `title` | 2–30 个汉字左右，具体、可检索，不与其他点重复 |
| `curriculumRef` | `section`、`pages` 均非空；pages 以 `PDF` 开头 |
| `contentRequirements` | 2–4 条，概括对应课标条目要求，可用自己的话转述，避免整段照抄 |
| `knowledge` | 2–5 个块；每块 `heading` + `bullets`（2–6 条）；全点至少 6 条实质要点，不能只列名词；核心知识字数 ≥220（低于 320 会警告，建议 350–600 字） |
| `formulas` | 字符串数组（可为空；数学/物理/化学的公式型要点应列出关键公式/关系式；用纯文本或 `$...$` 均可） |
| `methods` | 2–4 条，具体可操作的方法/步骤 |
| `commonMistakes` | 1–3 条，明确的易错点或边界 |
| `examFocus` | 非空，说明高考常见考查方式、设问角度与能力要求（建议 40 字以上） |
| `relatedGext` | 数组；每项为真实 `gext-*` 知识点 ID（见 `extension/taxonomy-plan.json`）。没有合适题组时为 `[]`；能对应时尽量关联，建议全科 ≥ 80% 的点有至少 1 个关联题组 |
| `boundary` | 可选；该点不考/不纳入的内容，建议填写，避免范围无限扩大 |

内容质量要求：

1. **准确**：概念定义、分类、定理条件、公式、史实、制度、术语必须准确；物理量符号、单位、方向、条件要写全；化学方程式/条件/守恒要准确；历史年代与评价符合统编高中教材和主流共识；政治术语使用现行统编教材与课标表述。
2. **具体**：每条 bullet 应是能直接用于理解和作答的完整陈述，尽量带条件、适用范围或小例子；避免“要掌握……”“很重要”一类空话。
3. **自洽**：一个点内部的 `contentRequirements`、`knowledge`、`methods`、`commonMistakes`、`examFocus` 要互相呼应；不要在 one point 内混入另一个点的核心内容。
4. **不重叠、不漏项**：同一学科各点之间边界清楚；通过模块覆盖课标内容要求，不能只挑“常考点”而漏掉课标中的主要条目。高考低频但属于必修/选择性必修共通要求的内容也要保留，可在 `examFocus` 说明频率。
5. **不超纲**：不写大学课程、竞赛技巧、课标选学内容为必考；必要的拓展要明确标为“拓展/不要求”。
6. **原创表达**：官方课标只作范围依据；`knowledge`/`methods`/`commonMistakes`/`examFocus` 要用自己的话重组，不能整段摘抄课标或教辅。短术语、公式、定理名称不受此限。
7. **不写题**：本轮不新增题目，不在知识点中编造题目、答案、题目 ID；基准练习通过 `relatedGext` 关联。
8. **不得含**：外部链接、图片/图表链接、TODO/占位、营销性表述、保证分数承诺；来源 URL 只出现在 `sources/`、README、验证报告等说明文档中。

### 3.3 模块级覆盖建议

- 先读对应 PDF 的“课程结构”和“课程内容”全部内容要求，列出该模块的条目清单，再决定如何聚合成 4–8 个点；每个官方条目至少被一个点覆盖。
- 语文：把 18 个“学习任务群”按高考阅读/语用/写作/整本书的实际考查方式重组，但不能只覆盖常考文体而忽略课标任务群（如跨媒介、当代文化参与、科学与文化论著等，可在相关阅读点或整本书点中体现）。
- 英语：覆盖“主题语境—语篇类型—语言知识—文化知识—语言技能—学习策略”六要素，尤其不要漏时态语态、非谓语、三大从句、虚拟语气、特殊句式、构词法、七选五、应用文与读后续写。
- 数学：按必修四主题 + 选择性必修三主题 + 建模活动展开；每个主题都要有点，不能只做函数/导数/圆锥曲线。
- 物理/化学/生物：必修与选择性必修每个模块都要有点；实验探究单列，但知识内容中的实验思想也应在对应模块体现。
- 政治/历史/地理：覆盖必修各模块与选择性必修各模块；历史还要有世界史、中国近现代史；政治注意近现代史/新时代表述准确；地理注意选择性必修自然地理基础、区域发展、资源环境安全均覆盖。

## 4. 基准题关联

- 基准题库位置：`extension/bank/points/gext-*.json`（每个 `gext` 点 5 题，均已通过验证）。`relatedGext` 填 `gext` 的 **知识点 ID**，不是 `qb-v1-...` 题目 ID。
- 每个知识库点可关联 1–2 个 `gext` 题组；不要为了“凑题”乱关联不相关题组。若一个点对应多个题组，按相关度排序。
- 本轮不要求每个新点都有专属新题；`relatedGext: []` 是允许的，表示该细分点暂无对应基准题，后续按缺口补。全科建议 ≥80% 的知识点至少关联 1 个题组（验证报告会记录比例）。
- 写手如需核对题组内容，只读 `extension/taxonomy-plan.json` 和 `extension/bank/points/<id>.json`，不要改题库。

## 5. 自检与验证流程

### 5.1 写手自检

写手只写本学科的 `data/<slug>/<moduleId>.json` 模块文件；可每完成一个模块运行局部校验，全部模块完成后再运行整科校验：

```powershell
node syllabus/tools/validate-syllabus.mjs --subject=<slug> --module=<moduleId>
node syllabus/tools/validate-syllabus.mjs --subject=<slug>
```

要求 0 error / 0 warning（warning 如“关联题组比例不足”需说明或补充关联）。同时自行核对：

- 课标模块/条目全覆盖；点数、模块分布、ID 唯一；`relatedGext` 均为真实存在的 `gext` 点；
- `curriculumRef` 的章节与页码能在 `sources/extracted/<subject>.txt` 中定位；
- 公式、年代、制度、术语、方程式、方向/单位等逐条自查；
- 没有整段照抄课标、没有图片/外链/占位、没有新题；
- 不改本学科 `data/<slug>/` 以外的任何文件。

### 5.2 独立验证

- 由**未参与该学科写作**的验证者负责；每科只写一份报告：`syllabus/reports/verification/<slug>.md`；不改 `data/`、`plan.json`、`sources/`、`tools/`、`extension/`。
- 验证者必须：
  1. 阅读该学科课标原文/抽取文本与 `plan.json`，列出官方模块和内容要求；
  2. 逐点核查覆盖、准确性、完整性、术语与范围；对公式/计算/年代/制度等高风险点重新推导或查证；
  3. 核对 `curriculumRef` 页码/章节是否与来源一致（可抽样，但至少覆盖每个模块和 30% 点；页码错误须全部列出）；
  4. 核对 `relatedGext` 关联是否真实、相关；检查基准题总覆盖比例；
  5. 检查 JSON 字段、字数/条数、ID、无外链/图片/占位/整段抄录等；
  6. 写验证报告，记录各模块结论、发现的问题（题号/点 ID、原因、建议修改）、不确定项与方法局限。
- 报告格式：

```markdown
# 验证记录 · <学科> 知识库（gks-<slug>）
- 验证者：gks-v-<slug>
- 日期：2027-01-01
- 结论：通过 / 有修改后通过 / 未通过

## 覆盖核对
（对照课标模块/条目，列出各模块点数和覆盖结论）

## 独立核验摘要
（逐模块或逐点列出你的独立判断，至少说明高风险内容与核对依据）

## 问题清单
（无则写“无阻塞性问题”；有则逐条列点 ID、问题、依据、修改建议）

## 修复与复核
（全通过写“无需修复”；有 issue 写“待修复后复核”并在修复后更新）
```

- 验证者逐点核查后，如发现错误/漏项，报告结论标“未通过/有修改后通过（待修复后复核）”；写手修订后由原验证者复核并更新报告；只有全部关闭后才可算通过。
- 最终审计会检查每个学科/方向一份验证报告齐全、五个字段/结论/关联覆盖等；报告中的“issue”类行需明确是已关闭或非阻塞，便于审计区分。

## 6. 生成与最终交付

全部学科数据通过验证后，由负责人运行：

```powershell
node syllabus/tools/validate-syllabus.mjs
node syllabus/tools/build-syllabus.mjs
node syllabus/tools/audit-syllabus.mjs
```

生成：

- `syllabus/knowledge.json`：全部学科/方向合并的机器可读知识库；
- `syllabus/subjects/<slug>.md`：每个学科/方向一份人读知识手册；
- `syllabus/INDEX.md`：全部知识点索引；
- `syllabus/reports/VALIDATION.md`、`COVERAGE.md`、`SUMMARY.md`、`WORKLOG.md`。

**注意**：`validate-syllabus.mjs` 通过后不会自动写 `data/`；写手不要把生成物当源文件改。生成物由负责人/工具从 `data/` 重建。

## 7. 禁止事项

- 不写 `extension/`、`_shared/`、8 个 v1 工作区、`TAXONOMY.md`、`README.md` 以外内容；不写其他学科。
- 不伪造官方链接、页码、课标条文、真题、数据、历史引文；不把“常考”写成“必考”。
- 不在知识库中新增题目；不把未经验证的题组当作基准题。
- 不运行构建、部署、Git 操作；不改 `sources/` 里的原始 PDF。

## 8. 参考文件

- 计划与模块：`syllabus/plan.json`
- 来源清单：`syllabus/sources/manifest.json`、`syllabus/sources/README.md`
- 原 PDF：`syllabus/sources/official/`
- 检索文本：`syllabus/sources/extracted/`
- 已验收题库：`extension/taxonomy-plan.json`、`extension/bank/points/`
- 现有总览：`TAXONOMY.md`、`extension/README.md`

## 9. 拓展方向（`layer: "extension"`）与持续扩充（2027-01-01 起）

### 9.1 定位与范围

- senior 知识网络包含 9 门高考科目和 4 个 v1 方向（天文与地球、经济与决策、学习与心理、计算机与逻辑）。v1 方向尚未全部进入 gks 知识层；拓展方向按“高中拓展/素养方向”定位，**不属于统一高考 9 科必考范围**。
- 首批拓展方向为“计算机与逻辑”（`id: gks-tech`、`slug: tech`），首批只纳入《普通高中信息技术课程标准（2017年版2020年修订）》可支撑的数据、算法、网络、信息系统与信息安全模块；形式逻辑（命题逻辑与真值表、三段论、常见逻辑谬误）待补权威来源后另批纳入，不得用不存在的来源硬写。
- 9 门高考科目的 `layer` 省略或写 `gaokao`；拓展方向写 `layer: "extension"`。不得改变现有 9 科 slug、ID 与既有内容。

### 9.2 计划与字段

- `plan.json`：每新增一个拓展方向，须有 `id`（`gks-<slug>`）、`slug`、`title`、`layer: "extension"`、`gextCategoryId: null`、`sourceResourceId`（必须在 `sources/manifest.json` 中）、`targetPoints`、`minPointsPerModule`、`scopeNote`、`sourceNote` 与 `modules`；同步更新 `totalTargetPoints`。
- 知识点数据文件仍为 `data/<slug>/<moduleId>.json`，模块内字段、字数、条数、`curriculumRef`、`contentRequirements`、`knowledge`、`formulas`、`methods`、`commonMistakes`、`examFocus`、`boundary` 与首版一致；`id` 为 `gks-<slug>-<kebab>`，标题在方向内唯一。
- 拓展方向首批暂不映射 `gext-*` 题组（`relatedGext` 均为 `[]`），不得为了关联率编造映射；如后续确有语义对应的已有 gext 题组，经人工确认并独立复核后可少量映射，但不适用 80% 关联率要求。题目/题组缺口登记到 `reports/EXPANSION-BACKLOG.md`；原有 9 门高考科目仍按 `relatedGext` 规则校验与统计。
- `examFocus` 仍为必填（≥30 字），但对拓展方向须写明“不属于统一高考 9 科必考范围”，说明可用于信息素养/学业水平/校本拓展等场景；不得写成高考必考承诺。

### 9.3 来源与校验

- 每个拓展方向的首要依据应录入 `sources/official/` 与 `sources/extracted/`，更新 `sources/manifest.json`（含标题、机构、URL/SHA-256、PDF 页数、抽取文本与用途说明）和 `sources/README.md`；`curriculumRef.pages` 使用 PDF 物理页，页码不得超过该来源页数。需要多来源时，先扩展计划/校验/构建/审计（如 `sourceResourceIds` 与逐点 `sourceId`），不得用单一来源页码冒充多来源引文。
- 工具已支持 `layer: "extension"`：`validate-syllabus.mjs`、`build-syllabus.mjs`、`audit-syllabus.mjs` 以 9 门高考科目 + N 个拓展方向为校验对象，保留原有 9 科的严格校验；`audit-syllabus.mjs` 校验每个学科/方向一份验证报告。不得把 9 门高考科目改成其他数量，也不得为通过校验而放宽字段、页码、覆盖或完整性要求。
- 新增拓展方向须由未参与写作者独立验证，报告写入 `reports/verification/<slug>.md`，须含验证者、日期、结论、覆盖核对、独立核验、问题清单、修复与复核，结论为“通过”；审计要求报告提到 `gks-<slug>` 及该方向各模块。若新增来源/工具逻辑，验证者也应复核这些改动及对原 9 科的无回归。

### 9.4 持续扩充流程与台账

- 每次扩充前先跑基线校验/构建/审计；记录修改前备份到系统临时目录；失败可回滚。
- 每轮将规模、来源、增补/修改清单、校验与独立复核结论、题目缺口、下一优先项追加到 `reports/EXPANSION-LOG.md`；维护 `reports/EXPANSION-BACKLOG.md`。
- 优先顺序：现有 9 科中有权威依据的缺口/过粗点；4 个 v1 方向从 0 到 1 的知识层；其他有权威依据的新方向/课程；题目候选与已有题组映射。不要为凑点数或关联率硬加内容/题组。
- 如扩展方向/课程或新增多来源，须同步更新本指南、`README.md`、`reports/SUMMARY.md`、`reports/WORKLOG.md` 与审计说明；新增方向未经验证前只可进入 backlog，不得写入正式 `data/`。
