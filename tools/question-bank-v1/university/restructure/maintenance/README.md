# 大学知识网络持续维护规范

> 适用范围：`university/restructure/`，**仅大学 16 个专业方向**。  
> 基线：2027-01-01（16 方向 / 67 课程 / 466 章 / 949 考点 / 1530 条关系边，快照见 [snapshots/baseline-2027-01-01](snapshots/baseline-2027-01-01)）。  
> 节奏：每天 22:00（Asia/Shanghai）自动执行；每次轮转深审 2 个方向，8 轮覆盖全部 16 个方向。  
> 目标：持续比对权威考试范围/教材结构与现有方案，补充**高置信的课程章节与考点**，同步维护知识网络；题目搜集是可选次要任务。  
> 当前状态：[STATUS.md](STATUS.md)｜日志：[LOG.md](LOG.md)｜结构化新增台账：[ADDITIONS.json](ADDITIONS.json)｜题源台账：[QUESTION-SOURCES.md](QUESTION-SOURCES.md)

## 1. 目标与优先级

1. **方向广度**：该方向的主干考试科目/课程是否齐全（课程是否缺失）。缺课程只提建议，不自动加课程。
2. **课程宽度**：每门课程的章节是否覆盖官方大纲/权威教材的主干模块；缺失核心模块时可自动新增章节。
3. **考点密度**：每章内的考点是否遗漏重要可考主题、是否过粗或过细；可自动增补高置信考点。
4. **知识网络完整性**：新增考点必须有语义关系边并接入主图；先修无环，整图保持 1 个连通分量。
5. **题源线索（可选，次要）**：如能发现公开可访问、许可清晰的题源，登记到 [QUESTION-SOURCES.md](QUESTION-SOURCES.md) 或日报；不能发现就明确写“无”。

> **点数不是越高越好。** “知识点的点数”增长必须是高置信缺口被补齐的结果；禁止为凑数量拆点、造点或加泛泛的“其他”考点。

## 2. 不可逾越的边界

- **不改**：`_shared/`、旧 6 个大学 v1 工作区、`kaoyan/` 旧题库、旧题目/验证记录、junior / senior / vocational 学段内容。
- **不写新题、不改旧题、不迁移工作区、不改旧题映射**；不运行旧题库校验器。
- **不改**：`assignments.json`、`graph/groups.json`、`graph/relation-types.json`、`graph/relations.pilot.json`、`legacy-inventory.json`、`tools/` 下脚本（发现工具问题应停止并写入报告/backlog，不要当场改工具）。
- **不删除/不重命名/不合并/不拆分** 基线 949 个考点及其既有章节标题；发现错误只写建议进 backlog。
- **不自动增删课程/方向**、不改考试代码/卷种/课程定位；这类结构调整只写提案。
- **不改历史报告**：`reports/INDEPENDENT-QA.md`、`reports/GRAPH-QA.md`、`reports/GRAPH-PILOT-VALIDATION.md`、`maintenance/reports/2027-01-01-baseline.md` 及既有每日报告保持原样。`README.md` / `KNOWLEDGE-GRAPH.md` 的 2027-01-01 基线叙述数字保持不变；最新规模看 `STATUS.md`。
- **不改基线快照**：`maintenance/snapshots/baseline-2027-01-01/` 只读。
- 只允许使用四类既有关系：`prerequisite`、`related`、`contrast`、`appliesTo`。

## 3. 轮转与每轮工作量

- 每轮取 `STATE.json.rotation.order` 中从 `rotation.cursor` 起的 2 个方向作为**重点方向**（卷回取模）。
- 每轮先做一次**全量结构快照**（`audit-maintenance.mjs`，9 项总数、方向分布、图结构、不变量）；再对重点方向做来源比对与考点增补。
- 每轮上限（防止自动任务膨胀）：
  - 新增考点 **≤ 8 个**；
  - 新增章节 **≤ 1 个**（新章中的考点计入 8 个上限）；插入新章可调整章节 `no`，但**不得改任何已有考点 ID**；
  - 新增关系边 **≤ 20 条**（且每个新考点至少 1 条）；
  - 不限制阅读/比较的来源数量，但必须记录主要来源与访问日期。
- 若发现缺口超过上限：按“官方大纲明确核心 > 缺失核心章 > 高频主干考点 > 细节”排序，只落地前 8 个，其余写进 `backlog`（带来源），后续轮次继续。
- 本轮无法完成两个方向时：据实记录已完成部分，未完成项与原因写进 `backlog`；不要虚报。`rotation.cursor` 仅在完成一轮（报告已写、台账已登记、校验已过）后前移 2。

## 4. 权威来源与证据标准

优先级从高到低：

1. 教育部/教育考试院/研招网/省级教育主管部门发布的**最新适用考试大纲、课程标准、专业教学标准**；目标方向明确为全国统考代码的，以对应统考大纲为准。
2. 目标课程主流权威教材（如马工程教材、国家级规划教材、高教社/人教社等）最新版的**目录/章节**与考试范围说明。
3. 权威高校/学会公开的课程大纲（用于自命题方向交叉核对）。
4. 其他可靠专业资料只能作为辅助线索，不能单独作为自动增补依据。

证据与记录要求：

- 自命题方向（经济学、会计、管理学、电子信息、机械、材料与化学、生物学等）取**共同核心**，不要按单一院校的特色范围扩点；至少 2 个相互独立的权威来源吻合，或 1 个官方范围文件 + 1 本主流教材。
- 每条自动增补的考点须在 `ADDITIONS.json` 有来源：`title`（来源名称/版本）、`locator`（章节/条目）、`url`（可访问链接；纸本可给 ISBN/版次）、`accessed`（访问日期）。
- 必须实际检索/打开来源；不得编造标题、链接、章节或“最新大纲”。无法访问/无法核实的内容一律不自动增补，只能进 backlog 并写明“待核实”。
- 不能用“某培训机构押题”“AI 摘要”“百科/问答”作为唯一依据；来源之间冲突时按更权威/更新者，并在报告说明；无法判定则入 backlog。
- 每次比对至少覆盖：考试大纲/课标中该课程的全部一级模块（用于找缺失章）与该课程现有各章的对应主题（用于找缺失点）；在报告中列出“已核对来源 + 核对范围 + 结论”。

## 5. 高置信、可自动增补的判定

新增**考点**必须同时满足：

1. 权威来源明确属于该课程当前考试范围（或主流教材共同核心）；
2. 现有所有考点（标题+scope+keyPoints）均未覆盖；不是某个已有点的子细节/同义改写；
3. 可独立成一张范围卡、稳定命题（不是冷门史实、边缘名词、纯记忆性细节的堆砌）；
4. 与课程粒度一致（现有 8–24 点/门；新增后超过 25 点时需在报告说明是否仍合理，构建器会给出 warning，可接受但需解释）；
5. 不跨课程抢内容；同名课程在不同方向的范围按各自考试口径处理；
6. 来源与范围边界清楚（标题、scope 尽量 1–2 句，`keyPoints` 3–5 条）。

新增**章节**必须满足：来源显示这是一个完整且重要的考试模块，现有章节无法自然容纳；给出新章标题/依据；新章放在逻辑顺序处（可重排 `no`），至少含 1 个新考点。

默认**不自动增补**（写入 backlog/报告）：

- 新课程/新方向、拆分/合并/删除课程；
- 删除、改名、合并、拆分、改写任何已有考点或章节标题；
- 修改已有关系边（哪怕发现疑似错误）；
- 新增关系类型/字段/schema；
- 仅凭二手资料、单一院校自命题偏好、或无法访问的来源；
- 仅为“扩大规模”的泛化考点（如“其他”“综合应用”之类）。

## 6. 新增的落地规则

### 6.1 稳定 ID（stable-append-only）

- 基线 949 个考点 ID 与其旧题映射**永不重编号**。
- 新考点 ID：`<courseId>-<同课程当前最大序号 + 1>`，至少两位（如 `math-calculus-25`、`english-13`）；全局唯一。即使插入中间章节，也必须使用该课程当前最大值 +1（**允许 ID 与章节顺序不完全单调**）。
- 新考点 `sourceQuestionIds` 必须为 `[]`（不映射旧题）；不要修改 `legacy-inventory.json` 或任何旧题。
- 新章节只使用 `no`（可重排），没有独立 chapterId；不得改已有章节的标题。

### 6.2 修改哪些文件

- 课程/章/考点：`restructure/drafts/group-<...>.json`（通过 `assignments.json` 的 `draftFile` 找到组）；按组归属修改，不能改错组。
- 关系边：`restructure/graph/drafts/group-<...>.json`（新考点所属组）。新考点的所有新边都写进其所属组草稿（跨组边也一样），并保持 `from<to`（对称关系）、字段白名单、`source: "editorial"`、`strength` 为 strong/medium、每条有 `note`。
- 分组归属查询：`graph/groups.json` 的 `courseIds`；起草组归属查询：`assignments.json` 的 `groups[].courseIds`。
- 更新对应草稿的 `notes`：追加本轮维护记录（日期、新增项、来源要点）；若原 notes 中有被本轮改变的总数，需同步改正或注明以当前文件为准。不得删改历史基线报告。
- `taxonomy-plan.json`、`COURSE-*.md`、`MIGRATION-MAP.md`、`question-migration-map.csv`、`graph/relations.json`、`reports/PLAN-VALIDATION.md`、`reports/GRAPH-VALIDATION.md` 都是构建产物，**只能通过脚本重新生成**，不得手改。

### 6.3 关系边要求（每个新考点）

- 至少 1 条语义正确的边接入现有图；优先 `prerequisite`（明确前置/后续）或 `related`；确有易混/应用关系才用 `contrast` / `appliesTo`。不要为连通性硬编先修边。
- 新点之间的内部链 + 至少一条连回基线图的桥接边；全图必须保持 **1 个无向连通分量**、`prerequisite` 全局无环。
- 不新增既有的 `(type, from, to)` 重复边；添加前扫描全部 `graph/drafts/group-*.json`。若同一对节点已有其他类型关系，确认多关系语义成立并在 note 说明（此类会触发 warning，允许）。
- 不修改/删除任何既有边；若发现既有边有问题，写进 backlog/报告。

## 7. 每轮执行流程（按顺序）

以 `university/` 为工作目录（自动任务开始前先 `cd` 或确认当前目录）：

1. **读状态**：`maintenance/STATE.json`、`LOG.md`、`ADDITIONS.json`、`STATUS.md`、最近一次日报、`backlog`；运行 `node restructure/tools/audit-maintenance.mjs` 查看当前状态与下一轮重点方向。
2. **备份**：`node restructure/tools/maintenance-backup.mjs`（在任何写入前）。
3. **来源比对**：按重点方向阅读 `taxonomy-plan.json`、`COURSE-CHAPTERS.md`、`COURSE-OUTLINE.md`；检索并核对权威来源；形成缺口表（来源 → 课程 → 章 → 缺失主题 → 现有覆盖情况 → 置信度 → 是否自动增补）。
4. **落地增补**：按第 5、6 节规则修改 `drafts/` 与 `graph/drafts/`；最多 8 点/1 章/20 边。
5. **校验**（有增补时全部运行；无增补时可只跑审计）：
   ```powershell
   node restructure/tools/build-plan.mjs
   node restructure/tools/check-graph-draft.mjs --group=<受影响组，如 A；可多次>
   node restructure/tools/build-full-graph.mjs
   node restructure/tools/validate-graph.mjs --write-report
   ```
   必须：`build-plan` 退出码 0（warning 允许）；受影响组 `error 0`；合并 `error 0` 且分量 1；`validate-graph` PASS、error 0（唯一预期 warning 是“同对多关系”，新产生的多关系需有 note 说明）。`build-plan` 的每课程 >25 点 warning 如出现，需在报告解释。
6. **登记台账**：把本轮新增考点/章节/边逐项写入 `ADDITIONS.json`（格式见第 9 节）；更新 `STATE.json`（`lastRun`、`runsCompleted`、`rotation.cursor` 前移 2、`nextFocus`、`nextScheduledRun`、`backlog`）；在 `LOG.md` 追加一行（无增补也记）。
7. **写日报**：`maintenance/reports/<YYYY-MM-DD>.md`（同一天已有则用 `-2` 等后缀，不改旧报告），按第 8 节模板；没做完/无来源的部分必须诚实写进 backlog。
8. **审计与状态面板**：`node restructure/tools/audit-maintenance.mjs --write-status`，必须 **PASS（0 违规）**；它会核对基线保留、台账完整、连通/无环、统计一致，并更新 `maintenance/STATUS.md`。
9. **最终回复**：中文简短：日期、重点方向、新增考点/章/边、校验结果、backlog、日报路径。不要只报“已处理”而没有具体数字。

> 若校验失败：先修复自己本轮引入的问题；若无法在不违反边界的前提下修复，恢复最近备份中的相关文件，撤销本轮写入，把原因写入报告/backlog，并在最终回复中明确失败与未增补。**绝不把失败状态留在方案里。**

## 8. 日报模板

```markdown
# 知识网络维护日报 · YYYY-MM-DD

- 轮次：第 N 轮；重点方向：X、Y（方向 ID）
- 上一轮/基线：当前为 …（规模）
- 本轮结论：新增 X 考点 / X 章 / X 边（或“本轮未增补”）

## 1. 全量结构
（方向/课程/章/考点/边/连通/零边/度-1/多关系等；来自 audit 输出；记录与基线的增量）

## 2. 来源比对
| 方向 | 课程 | 核对来源（标题/版本/条目/URL/访问日期） | 现有覆盖 | 结论/缺口 |
（未发现缺口的也写明“已核对，覆盖完整”）

## 3. 本轮增补
| 考点 ID | 课程/章 | 标题 | 来源与依据 | 新边（type → from→to） |
（章节增补另列；未自动落地的候选写“未增补原因”）

## 4. 关系边与图状态
（新增边、涉及的组、连通分量、先修无环、warning 数）

## 5. 验证结果
（build-plan / check-graph-draft / build-full-graph / validate-graph / audit 的结论与警告）

## 6. 待办 backlog 与需确认项
（结构化 backlog 已同步进 STATE.json；新课程/删改既有考点/疑似既有问题等）

## 7. 题源线索（可选）
（看到的公开/许可清晰题源；没有则写“无”；不得复制题目入库）

## 8. 改动文件与备份
（列出本轮修改的文件、备份目录）
```

## 9. `ADDITIONS.json` 与 `STATE.json` 字段

`ADDITIONS.json` 的 `entries[]` 每轮一条（无增补可不加空条目）：

```json
{
  "date": "YYYY-MM-DD",
  "focus": ["math", "english"],
  "points": [
    {
      "id": "math-calculus-25",
      "courseId": "math-calculus",
      "chapterTitle": "一元函数微分学",
      "title": "……",
      "evidence": "大纲/教材对应条目说明",
      "sources": [
        { "title": "来源名/版次", "locator": "第X章/条目", "url": "https://…", "accessed": "YYYY-MM-DD" }
      ]
    }
  ],
  "chapters": [
    { "courseId": "math-calculus", "title": "新章标题", "no": 7, "reason": "……", "sources": [] }
  ],
  "edges": [
    { "from": "math-calculus-24", "to": "math-calculus-25", "type": "prerequisite", "note": "……" }
  ]
}
```

- `points[].chapterTitle` 必须是新增后的章标题；`chapters[]` 可省略空数组；`edges[]` 仅列本轮新增边。
- 审计脚本会核对：当前较基线新增的所有点/章/边都在台账中，且台账没有记录未新增的对象。

`STATE.json` 关键字段：

- `rotation.cursor`：下一轮起点；完成后 `rotation.cursor = (rotation.cursor + 2) % 16`；`nextFocus` 按新 cursor 计算。
- `runsCompleted`：完成轮数（基线为 0）。
- `lastRun`：`{ "date": "YYYY-MM-DD", "finishedAt": "2027-…T…+08:00", "focus": ["math","english"], "addedPoints": n, "addedChapters": n, "addedEdges": n, "report": "maintenance/reports/YYYY-MM-DD.md", "note": "简述" }`；无增补时数字为 0。
- `backlog`：数组；建议元素 `{ "date": "YYYY-MM-DD", "directionId": "…", "courseId": "…", "title": "…", "reason": "…", "priority": "high|medium|low", "evidence": "…", "sources": [] }`。已完成的条目从 backlog 移除。
- `nextScheduledRun`：下一次 22:00（Asia/Shanghai）的 ISO 时间；不改变每日节律。
- 不得删除 `baseline`、`rotation.order` 等字段；`scope` 保持 `university-16-directions`。

## 10. 备份、回滚与历史

- 每次写入前：`node restructure/tools/maintenance-backup.mjs`，默认保留最近 30 份，位置 `maintenance/backups/<日期>/`，含 `manifest.json`（SHA-256）；`snapshots/baseline-2027-01-01/` 是永久基线，不在清理范围。
- 若需回滚本轮：从最近一次备份目录按相对路径复制回原位置（不要覆盖基线）；重新运行校验/审计。
- 日报与基线报告是审计证据，不得事后修饰；如发现之前报告有误，新增一份更正报告并说明，同时修正数据状态。
- 不修改 `STATE.json` 中的 `baseline` 与 `rotation.order`（轮转顺序变化需用户确认）。

## 11. 题源（可选）与界限

- 题源不是主目标；检索题源以不挤占知识点核对与校验为前提。没有合适来源就写“无”，不得为完成题源项降低标准。
- 仅登记公开可访问、许可/授权清晰的题源（官方公开样题、开放许可题目等）；记录到 [QUESTION-SOURCES.md](QUESTION-SOURCES.md) 或日报，不复制整本题库、不绕过付费/登录、不把题目直接写入 `bank/points/`，不声称已入库。
- 不因题目搜集而修改旧题、旧验证记录或任何题目文件；题目正式入库需要另行确认许可与验证流程。

## 12. 本规范的维护

- 本规范由用户确认的范围（仅大学 16 方向 / 每天 22:00 / 自动增补高置信缺口）约束；修改范围、频率、自动/人工模式或上限，需用户明确同意并另记变更。
- 本文件自 2027-01-01 起生效；基线为当日不可变快照。
