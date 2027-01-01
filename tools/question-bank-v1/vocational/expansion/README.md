# 职教知识扩充层（expansion）运行规范

> 用途：由定时任务持续执行“对比 → 找缺口 → 补充专业方向/课程/知识点”的循环。  
> 边界：**只新增，不改核心**。本层独立于已验收的 v1 / extension / v2 / jobs 题库与第一阶段 361 节点关系图；所有扩充产物只写入 `vocational/expansion/`。

## 1. 为什么单独设扩充层

核心题库（v1 25 点、extension 48 点、v2 288 章、jobs 80 岗位、graph 361 节点 / 740 边）已经通过结构校验与独立验证，节点数、题目数、图统计都是受控验收值。直接往核心里加点会同时打破 taxonomy、题包、模拟卷、统计、校验与关系图，且新题尚未独立验证。

因此定时任务把新增内容写到 `expansion/`：

- **核心基线保持稳定**；`INDEX.md` 会自动把“核心 + 扩充”合成当前总盘，便于看增长。
- 扩充知识点以“课程 + 知识点 + 卡片 + 来源”为单位积累；成熟后可另行评审、出题、独立验证，再晋升进 v2 与关系图（本层不自动晋升）。
- 题目是**可选项**：能搜集/拟题就记录线索或原创草稿；不能就专注补知识点，不设题目数量门槛。

## 2. 目录与权威文件

```text
vocational/expansion/
  README.md                  # 本规范（每轮先读）
  taxonomy.json              # 扩充层唯一权威清单：方向 → 课程 → 知识点（canonical）
  INDEX.md                   # 自动统计总览（核心 + 扩充）；由校验器 --write-index 生成
  GAP-ANALYSIS.md            # 外部/内部对比、缺口判断、来源（每轮更新）
  BACKLOG.md                 # 待补方向/课程/知识点优先级清单（每轮更新）
  CHANGELOG.md               # 每轮变更记录
  points/<pointId>.md        # 每个扩充知识点的知识卡（规范见 §5）
  question-drafts/           # 可选：原创题目草稿/题型线索（未验证，不入正式题库）
  reports/VALIDATION.md      # 校验器生成
  reports/CYCLE-YYYYMMDD.md  # 每轮运行报告
  tools/validate-expansion.mjs
```

`taxonomy.json` 是扩充层唯一权威清单；`INDEX.md`、`reports/VALIDATION.md` 由校验器生成，不要手改统计表。

## 3. 每轮目标（必须完成的闭环）

每轮（建议单次运行控制在可完成范围内）按以下顺序执行：

1. **读状态**：`README.md`、`INDEX.md`、`GAP-ANALYSIS.md`、`BACKLOG.md`、`CHANGELOG.md`、最近 `reports/CYCLE-*.md`、`taxonomy.json`；只读参考核心 `v2/taxonomy.json`（48 课 / 288 章）、`extension/taxonomy.json`（48 点）、`jobs/taxonomy.json`（80 岗）、`graph/nodes.json`（361 节点）、`graph/relations.json`（740 边）。
2. **做对比**：更新 `GAP-ANALYSIS.md`。至少完成一项新的外部对比与一项内部对比，并记录来源、日期与判断：
   - **外部**：职业教育专业目录/专业大类与专业设置（以官方或权威公开信息为准）、行业标准/职业标准、招聘岗位技能要求、牛客等公开题库/岗位分类的广度线索。
   - **内部**：16 方向 / 48 课 / 288 章 / 48 个 ext 点 / 80 岗位的覆盖矩阵；找出没有覆盖的方向、只有 3 门核心课的薄弱方向、实践/新兴技能缺口、以及单方向知识点密度偏低的领域。
   - 来源记录格式示例：`教育部《职业教育专业目录（2021年）》· 土木建筑大类 · 访问 2027-01-02`；有 URL 时写全 URL + 访问日期。
   - **不得编造来源、URL、统计或“某平台有 X 题”**。未能联网或无法核实的内容明确标“待核实/领域常识”，不写成已证实事实。
3. **选缺口**：依据 `BACKLOG.md` 与对比结果，选本轮要补的对象。优先级：① 当前 16 方向未覆盖的职教大类/岗位族；② 现有方向缺少的核心课程/实践模块；③ 现有扩充课程中未覆盖的关键知识点。每次只做 1–2 个相邻主题，避免拼盘与重复。
4. **落新增**：本轮至少新增 **1 门扩充课程**与 **6–12 个知识点**（资料充分时可加到 2 门课/16–20 个点；下限 4 个点由校验器强制）。建议结构：
   - 典型一轮：1 门课程 × 6–10 个知识点；如该方向是全新空白，可同时建立 1 个新方向 + 1 门入门课程。
   - 允许在现有核心方向下开新课（`kind: "existing"`），也允许在已建扩充课程下继续加点；不要为凑数量拆碎知识点。
   - 每轮新增结束后，`INDEX.md` 的“扩充知识点”应单调增加；不得删除/改写既有扩充点（如确需修订，在 `CHANGELOG.md` 说明并保持 id 稳定；作废用 `status: "deprecated"`）。
5. **写文档与报告**：
   - 更新 `BACKLOG.md`（本轮处理项标 `done/doing`，新增缺口入列，保留未完成项）。
   - 更新 `CHANGELOG.md`（日期、新增方向/课程/知识点、来源、校验结果）。
   - 写 `reports/CYCLE-YYYYMMDD.md`：本轮对比结论、来源、新增清单、题目草稿（如有）、校验结果、后续优先项、未解决/待核实问题。
   - 可选：`question-drafts/` 记录题目线索或原创草稿（见 §6）。
6. **自检**：在 `vocational/` 下运行：

   ```powershell
   node expansion/tools/validate-expansion.mjs --write-report --write-index
   ```

   必须 **0 error**；warning 尽量为 0，如出现（如与核心标题同名）须在本轮报告中说明并确认不是重复。校验器会更新 `reports/VALIDATION.md` 与 `INDEX.md`。
7. **回报**：≤12 行摘要：本轮新增方向/课程/知识点数、当前总盘、对比来源、校验结果、题目草稿（有/无）、下一步与阻塞项。

### 3.1 每轮产出量建议

| 项目 | 每轮建议 | 校验/要求 |
|---|---|---|
| 新方向 | 0–2 个（仅当确属 16 方向之外的职教大类/岗位族缺口；资料充分时一轮可建 2 个，各配 1 门入门课） | 必须有 `rationale` + `sources`，不得与核心 16 方向 id/标题冲突 |
| 扩充课程 | 至少 1 门（也可 2 门） | id 以 `exp-` 开头；每门 ≥4 个知识点（目标 6–12） |
| 新知识点 | 6–12 个（资料充分可到 16–20；下限 4/课程） | 六项必填 + 卡片 + 来源；不得与核心章节或已有扩充点重复 |
| 对比记录 | 至少 1 条新外部发现 + 1 条内部缺口 | 更新 `GAP-ANALYSIS.md` |
| 题目草稿 | 0–8 条（可选，不设门槛） | 仅 `question-drafts/`；标注“未验证草稿”；不得复制外部原题 |
| 报告 | `reports/CYCLE-YYYYMMDD.md` 1 份 | 写清来源、新增、校验、下一步 |

## 4. 扩充层 schema（`taxonomy.json`）

顶层只允许：`schemaVersion`（`"1.0"`）、`stageId`（`"vocational"`）、`updatedAt`（`YYYY-MM-DD`）、`description`、`directions`。

```json
{
  "schemaVersion": "1.0",
  "stageId": "vocational",
  "updatedAt": "2027-01-02",
  "description": "职教知识扩充层：只新增方向/课程/知识点，不修改核心题库与第一阶段关系图。",
  "directions": [
    {
      "id": "civil",
      "title": "土木建筑",
      "kind": "new",
      "rationale": "职教专业目录中的土木建筑大类在现有 16 方向中未覆盖……",
      "sources": ["教育部《职业教育专业目录（2021年）》· 土木建筑大类 · 访问 2027-01-02；<URL 如有>"],
      "courses": [
        {
          "id": "exp-civil-construction",
          "title": "建筑构造与施工基础",
          "level": "basic",
          "rationale": "面向建筑施工/造价/装饰岗位的入门课程……",
          "sources": ["同上；行业岗位招聘技能要求 · 访问 2027-01-02"],
          "points": [
            {
              "id": "exp-civil-construction-01",
              "title": "民用建筑的构造组成与分类",
              "level": "basic",
              "scope": "……（≥15 字符，说明考查范围与边界）",
              "keyPoints": ["要点1", "要点2", "要点3"],
              "prerequisites": ["v2-mech-drawing-01"],
              "related": ["v2-...或 exp-..."],
              "contrast": [],
              "sources": ["教材/标准/岗位要求：标题或 URL + 访问日期"],
              "jobTasks": ["施工员识图交底时……"],
              "questionIdeas": ["可围绕……出单选/多选/简答"],
              "addedAt": "2027-01-02",
              "status": "active"
            }
          ]
        }
      ]
    }
  ]
}
```

字段与规则：

- **方向**
  - `id`：小写字母/数字/连字符，2–31 字符。`kind: "existing"` 时必须为核心 16 方向 id（`soft`、`net`、`data`、`elec`、`mech`、`auto`、`acct`、`ecom`、`log`、`mkt`、`nurse`、`elder`、`tour`、`hotel`、`digi`、`career`），且 `title` 与核心一致；`kind: "new"` 时必须为新 slug，不得与核心方向 id/标题重复。
  - 每个方向条目的 `courses` 至少 1 门；同一方向 id 在 `directions` 中只能出现一次。
  - `rationale` ≥10 字符；`sources` ≥1 条、每条 ≥6 字符。
- **课程**
  - `id` 必须以 `exp-` 开头、唯一、不得与核心课程 id 冲突；`title` 非空；`level` ∈ `basic|standard|advanced`；`rationale` ≥10 字符；`sources` ≥1 条；`points` 至少 4 个（建议 6–12）。
- **知识点**
  - `id` 必须为 `<课程id>-<两位序号>`（如 `exp-civil-construction-01`），全局唯一；不得与核心 361 节点 id 冲突。
  - 必填：`id`、`title`、`level`、`scope`（≥15 字符）、`keyPoints`（≥2 条非空）、`sources`（≥1 条、每条 ≥8 字符）、`addedAt`（YYYY-MM-DD）；`status` 可选 `active|review|deprecated`，默认 active。
  - 可选：`prerequisites`、`related`、`contrast`、`jobTasks`、`questionIdeas`。引用目标必须是**核心 361 节点 id**（见 `graph/nodes.json`）或**已登记的扩充知识点 id**；不得引用自身、不得引用 `job-*` 岗位节点。
  - 同一课程内知识点不重复；标题尽量避免与核心节点完全相同（若同名，校验器会 warning，需在报告中说明是否为不同粒度的新点）。
- **不要**写入题目、范围卡正文、图片、外链（来源记录中的 URL 仅出现在 `sources`/报告中）；不要复制大段教材/标准原文。

## 5. 知识点卡片模板（`points/<pointId>.md`）

每个扩充知识点必须有卡片，校验器检查首行标题与三个固定小节：

```markdown
# <title>

- 知识点 ID：`<id>`
- 所属：<方向 title> / <课程 title>（扩充层）
- 层级：<basic|standard|advanced>
- 加入日期：<YYYY-MM-DD>

## 考查范围

<2–4 句：这个点考什么、边界在哪里、与核心哪些章节区分>

## 核心要点

- <要点 1>
- <要点 2>
- <要点 3>

## 与核心/其他知识点的关联

- 先修：<id 与理由，可无>
- 相关：<id 与理由，可无>
- 易混：<id 与理由，可无>

## 岗位任务/应用场景

- <对应岗位/工作任务，写 1–3 条>

## 来源与依据

- <来源 1：名称/机构/URL + 访问日期 + 用来支撑什么>
- <来源 2>

## 题目机会（可选，未验证）

- <题型/考点角度草稿；不是正式题目>
```

卡片是给人复核的；`taxonomy.json` 是机器读取的权威数据。两者矛盾时以 `taxonomy.json` 为准并修正卡片。

## 6. 题目草稿政策（可选）

- 本轮时间/资料允许时，可在 `question-drafts/<pointId>.md` 记录：
  - **题型线索**（如“适合出单选：区分 ……”）；
  - **原创草稿题**（自拟题干/选项/答案，标注“未验证草稿”）；
  - 如记录了公开来源的题型观察，只写“题型/考点线索+来源”，**不要整题复制外部平台/教材/考试原题**。
- 草稿不是正式题库，不参与 v2 题库、模拟卷、关系图与任何校验统计；后续若晋升，需按 `_shared/02-QUESTION-SPEC.md` 等规范重写、独立验证。
- 没有找到合适题目时直接跳过，**不影响本轮完成**。

## 7. 对比与扩充的边界

- **只写 `vocational/expansion/`**：不得修改 `v1`（voc-*）、`extension/`、`v2/`、`jobs/`、`graph/`、`KNOWLEDGE-GRAPH.md`、`SUMMARY*.md`、`TAXONOMY*.md`、`_shared/`、其它学段、Android 仓库、题库归档、发布仓库或官网；不运行发布/构建脚本；不做 Git 操作。
- 80 个 `job-*` 岗位节点停留在 jobs 层；本层不创建岗位节点、不把 `mappedCourses` 当知识关系。
- 新增知识点不等于已入正式题库/关系图；晋升由后续人工/独立验证流程完成。
- 证据不足时**宁可不写或只写少量有把握的点**，并在 `BACKLOG.md` 保留待补项；严禁为达成数量编造知识点、来源或统计。
- 每轮失败/被阻塞时：把原因写入当轮 `reports/CYCLE-*.md`，保持已有内容与校验 PASS；不要破坏既有扩充数据。
- 每轮必须运行校验并在报告中写明结果；不得修改校验器来放水（如确需扩展规则，先更新 README 说明并在报告中记录）。

## 8. 快速命令

```powershell
# 在 vocational/ 下
node expansion/tools/validate-expansion.mjs --write-report --write-index
```

查看当前总盘：`expansion/INDEX.md`；本轮缺口：`expansion/GAP-ANALYSIS.md` / `BACKLOG.md`；校验：`expansion/reports/VALIDATION.md`。
