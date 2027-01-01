# gks-1.0 持续扩充台账（EXPANSION-LOG）

> 用途：记录每轮“方向/课程广度、模块宽度、知识点点数”的扩充与依据，供跨天续跑、复核与交接。  
> 维护：每日扩充任务 / 负责人。每次追加一轮，不覆盖历史。  
> 相关：[EXPANSION-BACKLOG.md](EXPANSION-BACKLOG.md)（缺口与下一优先项）、[SUMMARY.md](SUMMARY.md)、[../AUTHORING-GUIDE.md](../AUTHORING-GUIDE.md) §9。

## 2027-01-01 · 第 1 轮（首轮，手动启动）

### 1. 基线与目标

- 基线（修改前）：9 门高考科目 / 65 模块 / 396 个知识点（计划目标 358）；gext 162 组 / 810 题，关联 381/396 点；官方 PDF 10 份；验证报告 9 份；全库校验 PASS（0 error / 0 warning），审计通过。
- 本轮目标：在不触碰 9 门高考科目既有内容与验证结论的前提下，新增一个高中拓展/素养方向的首批知识层，验证“方向广度 + 模块宽度 + 知识点点数”扩充流程；优先落 senior v1 方向“计算机与逻辑”。
- 范围定位：拓展方向**不属于统一高考 9 科必考范围**；首批仅纳入有官方课程依据的数据、算法、网络、信息系统与信息安全内容；形式逻辑等留待补权威来源后另批。

### 2. 依据来源

- 新增第 11 份官方 PDF：`sources/official/11.普通高中信息技术课程标准（2017年版2020年修订）.pdf`（83 页；1,506,563 字节；SHA-256 `4e1bf87d1d4903dae8624337cd87bbd947e7d5ef0a20658cc1e41f7ba1dfc677`）。
- 来源仍来自教育部官方压缩包 `W020200603315372317586.zip`（38,598,043 字节；SHA-256 `30204dfd2357c6d6f3bd66e55538f1fbb62a952459aff9c0293e3e2d608d004f`，与 manifest 所记一致）；只提取所需信息技术课程标准，原文未改。
- 抽取文本：`sources/extracted/tech.txt`（`=== PAGE N ===` 物理页；83 页）；本轮各点依据 PDF 物理页 20–31（逐点见 `curriculumRef`）。
- 说明：其他 9 科来源与 9 科内容不变；未把信息技术课程标准当作高考 9 科范围依据。

### 3. 本轮增补

新增方向：`计算机与逻辑`（`id: gks-tech` / `slug: tech` / `layer: "extension"` / `gextCategoryId: null`）。

| 模块 | 模块 ID | 知识点 | 依据页（PDF 物理页） |
|---|---|---|---|
| 数据、算法与程序 | `tech-data-algorithm` | `gks-tech-data-info` 数据、信息与编码 | 20–22 |
| 数据、算法与程序 | `tech-data-algorithm` | `gks-tech-algorithms` 算法与算法描述 | 20–22 |
| 数据、算法与程序 | `tech-data-algorithm` | `gks-tech-programming` 程序设计基础与调试 | 21–22 |
| 数据、算法与程序 | `tech-data-algorithm` | `gks-tech-recursion-enumeration` 枚举与递归 | 21–22、27 |
| 网络与信息系统 | `tech-network-information` | `gks-tech-network-protocols` 计算机网络与 TCP/IP 协议 | 28–29 |
| 网络与信息系统 | `tech-network-information` | `gks-tech-network-devices` 网络设备、拓扑与传输介质 | 29 |
| 网络与信息系统 | `tech-network-information` | `gks-tech-information-systems` 信息系统组成与功能 | 23–24 |
| 网络与信息系统 | `tech-network-information` | `gks-tech-information-security` 信息安全与信息社会责任 | 21、24–25、29 |

- 8 个点均为新写；`relatedGext` 均为 `[]`（本方向暂无 gext 题组映射，不适用 80% 关联率要求；题组缺口登记 backlog）。
- 新增 8 点数据规模：6,239 字（含知识块标题与要点）、31 个知识块、86 条核心知识要点、26 条内容要求、38 条公式/关系、27 条方法、24 条易错点；每点均填写 `boundary` 与 `examFocus`。
- 工具/体系调整：`validate-syllabus.mjs`、`build-syllabus.mjs`、`audit-syllabus.mjs` 扩展为支持“9 门高考科目 + N 个拓展方向”，保留原 9 科严格校验；新增 `layer: "extension"`、`gextCategoryId: null`、拓展方向 `relatedGext` 不适用 80% 关联率、审计按实际 PDF/验证报告数量校验等规则；`plan.json`、`sources/manifest.json`、`sources/README.md`、`AUTHORING-GUIDE.md` 同步更新。
- 题目：本轮未新增题目，未修改 `extension/`、`graph/` 与第一阶段 198 节点关系图；新增点的 v1 题组映射候选列入 backlog。

### 4. 规模对比

| 指标 | 基线 | 第 1 轮后 | 变化 |
|---|---:|---:|---:|
| 学科/方向 | 9 | 10（9 门高考科目 + 1 个拓展方向） | +1 |
| 模块 | 65 | 67 | +2 |
| 知识点 | 396 | 404 | +8 |
| 计划目标点数 | 358 | 366 | +8 |
| 核心知识字数（含标题与要点） | 433,476 | 439,715 | +6,239 |
| 核心知识要点 | 5,167 | 5,253 | +86 |
| 知识块 | 1,444 | 1,475 | +31 |
| 官方 PDF | 10 | 11 | +1 |
| 独立验证报告 | 9 | 10 | +1 |
| gext 题组 / 已有题 | 162 组 / 810 题 | 162 组 / 810 题 | 0 |
| 关联 gext 的知识点 | 381/396（96.2%） | 381/404（94.3%） | 新增 8 点暂无映射 |

### 5. 校验、审计与独立复核

- `node syllabus/tools/validate-syllabus.mjs --write-report` → **PASS（0 error / 0 warning）**；范围：全部 10 个学科/方向（高考科目 9 + 拓展方向 1）；已写模块 67/67。
- `node syllabus/tools/build-syllabus.mjs` → 成功；生成 `knowledge.json`、10 份 `subjects/*.md`、`INDEX.md`、`reports/COVERAGE.md`。
- `node syllabus/tools/audit-syllabus.mjs` → **0 error**（11 份官方 PDF 与抽取文本、10 个学科/方向、10 份验证报告；首版 9 科数据/报告/手册哈希未变）。
- 独立验证：由未参与写作的独立验证者对照信息技术课标与工具改动复核，报告 [verification/tech.md](verification/tech.md) **结论：通过（0 项阻塞）**；N1–N13 为非阻塞建议/边界说明（已登记至 backlog）。独立验证者另做原 9 科/extension/graph 无回归核对与 16 项工具负向/回归测试，均满足。
- 回归测试（临时副本）：在模拟数据与真实数据上验证了“9 门高考科目 + 拓展方向”校验/构建/审计；并做负向测试（高考科目数量变化、非法 layer、拓展方向 gextCategoryId 非空、页码越界、缺字段、不存在的 relatedGext、审计缺验证报告等均被拒绝）。原 9 科数据 65 个文件、9 份验证报告、9 份手册未改。

### 6. 变动文件

- 新增：`data/tech/tech-data-algorithm.json`、`data/tech/tech-network-information.json`、`sources/official/11.普通高中信息技术课程标准（2017年版2020年修订）.pdf`、`sources/extracted/tech.txt`、`subjects/tech.md`、`reports/EXPANSION-LOG.md`、`reports/EXPANSION-BACKLOG.md`、`reports/verification/tech.md`（独立验证者）。
- 修改：`plan.json`、`sources/manifest.json`、`sources/README.md`、`AUTHORING-GUIDE.md`、`README.md`、`reports/SUMMARY.md`、`reports/WORKLOG.md`、`tools/validate-syllabus.mjs`、`tools/build-syllabus.mjs`、`tools/audit-syllabus.mjs`、生成的 `knowledge.json`、`INDEX.md`、`reports/VALIDATION.md`、`reports/COVERAGE.md`。
- 未改：9 科全部 `data/<slug>/*.json`、9 份原验证报告、9 份原学科手册、`extension/`、`graph/`、`reports/GRAPH-*`、`KNOWLEDGE-GRAPH.md`、`TAXONOMY.md`、其它学段、`_shared/`、v1 工作区、Android/归档/发布仓库/官网；未执行 Git/部署。
- 备份：修改前的 `syllabus/` 全量备份在系统临时目录 `%TEMP%\senior-expansion-20270101\syllabus-before`（非仓库内）。

### 7. 遗留与下一优先项

- 计算机与逻辑：形式逻辑（命题逻辑与真值表、三段论、逻辑谬误）尚缺权威逻辑来源，暂未纳入；数据与数据结构（信息技术选必1）、数据管理与分析（选必3）可由现有信息技术课标支撑，列为下一优先；v1 题组映射尚未设计字段/政策。
- 其他 v1 方向：天文与地球、经济与决策、学习与心理仍为 0→1 待办（来源/边界评估见 backlog）。
- 既有 9 科：继续按日轮转巡检“过粗点/课标更新/跨模块整合点”，只在有依据且不重复时拆点或补点。
- 题目：本轮未新增；有明确可复用来源的题目先入候选清单，不直接改已验收题库；15 个首版无题组点 + 新增 8 点题组缺口继续登记。
- 非阻塞遗留：验证报告 N1（首批仅节选覆盖，AI/数字化学习/信息社会特征/综合搭建/网络服务/物联网等未落点；数据结构/数据管理后置）、N3（两处引用页边界：备份三分类来自 p32、蓝牙/NFC 举例来自 p29）、N4–N9（措辞精度、防火墙实操、Python `sum` 变量名、形式逻辑后置等）、N10（图谱/TAXONOMY 仍为 396 历史口径，留待下游同步）、N12–N13（审计/映射规则加固）等；均不影响本轮通过，按 backlog 后续轮次处理。N11（文档过渡状态）已在本轮收尾中更新。
- 下一步：按 [EXPANSION-BACKLOG.md](EXPANSION-BACKLOG.md) 第 2 节优先队列执行；每日 09:00（Asia/Shanghai）定时任务下一轮将于 2027-01-02 运行。
