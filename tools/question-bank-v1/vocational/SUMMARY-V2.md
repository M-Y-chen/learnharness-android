# 职业教育专业章节题库 v2 交接总结（企业笔试向）

> 日期：2027-01-01 · 范围：`F:\Study\qingxue-work\question-bank-v1\vocational\v2\`  
> 定位：在已有 v1 种子题库（25 点 / 75 题）与 `extension/`（8 类 48 点 / 192 题）之上，按“专业方向 → 专业课程 → 章节知识点”继续下钻，形成可用于企业笔试模拟的章节题库与模拟卷。

## 1. 最终成果

| 组成 | 规模 | 题量 | 结构校验 | 独立验证 |
|---|---|---:|---|---|
| v1 种子基线（6 工作区） | 6 星系 / 25 点 | 75 | 0 error / 0 warning | 25/25 点、75/75 题 |
| extension（牛客参考通识层） | 8 大类 / 48 点 | 192 | 0 error / 0 warning | 48/48 点、192/192 题 |
| **v2 专业章节层** | **16 方向 / 48 门专业课程 / 288 个章节知识点** | **1152** | **0 error / 0 warning** | **288/288 章、1152/1152 题** |
| **合计** | **361 个知识点** | **1419 题** | **全部通过** | **全部通过** |

- v2 题型/难度：`01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard；每章 4 题；single 576（A/B/C/D 各 144）、multi 288（AB/ACD/BC/BCD/AD/CD 各 48）、short 288；basic 288、standard 864。
- 每门课程 6 章的 01/02/04 答案按固定模式分布（A/B/AB、C/D/ACD、B/A/BC、D/C/BCD、A/D/AD、C/B/CD），保证整库答案分布均衡且可预测。
- **32 套企业笔试模拟卷**：16 个方向各 A/B 两套，每套 **40 题 / 100 分 / 90 分钟**；全部由已独立验证的 v2 与 extension 题目组装，不新增未核验题目。组装校验通过（见 `v2/reports/MOCK-VALIDATION.md`）。

## 2. 专业方向与课程（16 方向 / 48 门课）

| 职业类别 | 专业方向 | 课程（各 6 章） |
|---|---|---|
| 信息技术 | 软件技术 `soft` | 程序设计基础（Python）、数据库应用、Web前端开发 |
| 信息技术 | 计算机网络技术 `net` | 计算机网络基础、路由与交换技术、网络安全技术 |
| 信息技术 | 大数据技术 `data` | Python数据分析、SQL与数据仓库、数据可视化与报表 |
| 电子电气与自动化 | 电气自动化技术 `elec` | 电工电子技术、电机与电气控制、PLC应用技术 |
| 机械制造与智能制造 | 机电一体化技术 `mech` | 机械制图与CAD、机械基础、传感器与检测技术 |
| 机械制造与智能制造 | 汽车检测与维修技术 `auto` | 汽车构造、汽车电气设备、汽车故障诊断与维护 |
| 财经商贸与数字商务 | 大数据与会计 `acct` | 基础会计、财务会计、纳税实务 |
| 财经商贸与数字商务 | 电子商务 `ecom` | 电子商务基础、网店运营、网络营销与直播 |
| 财经商贸与数字商务 | 现代物流管理 `log` | 物流基础、仓储与配送、供应链管理 |
| 财经商贸与数字商务 | 市场营销 `mkt` | 市场营销基础、消费者行为分析、销售与商务谈判 |
| 健康护理与照护 | 护理 `nurse` | 基础护理技术、内科护理、外科护理 |
| 健康护理与照护 | 智慧健康养老服务与管理 `elder` | 老年照护、老年康复、养老机构管理 |
| 旅游服务 | 旅游管理 `tour` | 导游业务、旅游文化、旅游政策与法规 |
| 旅游服务 | 酒店管理与数字化运营 `hotel` | 前厅服务、客房服务、餐饮服务 |
| 数字媒体与设计 | 数字媒体技术 `digi` | 设计基础、图像处理、短视频与新媒体 |
| 公共基础与职业素养 | 通用职业能力 `career` | 言语理解与表达、数量关系与资料分析、判断推理与职业素养 |

完整 288 个章节清单、每章范围卡片与答案目标见 `v2/TAXONOMY-V2.md`、`v2/taxonomy.json`、`v2/courses/*.md`、`v2/points/*.md`。

## 3. 独立验证与问题闭环

- 16 位独立验证者（VE-soft、VE-net、VE-data、VE-elec、VE-mech、VE-auto、VE-acct、VE-ecom、VE-log、VE-mkt、VE-nurse、VE-elder、VE-tour、VE-hotel、VE-digi、VE-career），均未参与对应方向写作；逐方向验证 18 章 72 题，先只读题干/选项独立作答并落盘，再对照答案/参考/解析；记录 288 份，均位于 `v2/reports/verification/<courseId>/<pointId>.md`，最终结论全部“通过”。
- 首轮 10 个方向无硬伤直接通过；6 个方向发现需修正的问题，均已由负责人/原写手修改后交原验证者复核通过：
  1. `v2-soft-prog-01-03`（负责人样板）：原参考答案/评分把 `print(n, '人')` 当作“连接成字符串”的等价写法，实际输出带空格、并非拼接；已改为 `str(n)`/f-string 拼接，注明 `print` 仅用于分列展示。
  2. `v2-data-python-01-03`：参考答案误写“集合元素可变”（应为元素须可哈希/通常不可变，集合本身可变）；已修正。
  3. `v2-data-viz-06-03`：参考答把柱高倍数写反（应为 220 万柱约为 200 万柱的 3 倍）；已修正。
  4. `v2-mech-drawing-02-03`：组合体含贯通孔切割，原答案“叠加式”漏计切割；已改为“综合式（叠加与切割）”，评分/解析同步。
  5. `v2-mech-sensor-05-03`：题干“送入模拟量输入模块前”却要求 A/D 转换（A/D 在模块内）；已改问“进入模块后如何转换为数字量、采样频率原则”，参考/评分/解析同步为模块内 A/D。
  6. `v2-ecom-marketing-06-03`：题干要求“合规原则（至少四点）”，评分原写“答出两点得 2 分”；已改为“答出四点得 2 分（答出两至三点得 1 分）”，总分不变。
  7. `v2-log-basic-04-03`：评分含“管理途径 2 分”但题干未设问；已在题干补“并简要说明物流成本管理可以采取哪些主要途径（至少两点）”，使题干与参考/评分对应。
  8. `v2-elder-rehab-02-03`：参考答案把返回床上前的轮椅踏板写成“展开踏板”（应“收起/翻起踏板”再转移）；已修正，消除与正确选项/解析的矛盾。
- 另采纳 6 处非阻塞建议：`v2-soft-prog-01-02` 解析“2.0 是整数”措辞、`v2-soft-prog-03-03` 题干“本意/现有代码 break”、`v2-soft-db-01-03` 评分外键非空且取已存在值、`v2-mech-sensor-06-03` 题干“写三点”与评分统一、`v2-mech-drawing-03-03` “相邻两零件”术语、`v2-mech-drawing-04-03` “平键槽（封闭槽）”表述。
- 其余验证记录中的可选建议（选项长度、评分细则、个别措辞等）均为非硬伤，已记录在对应验证文件，不阻塞入库；本轮未再扩大修改范围。
- **未解决问题：无**。

## 4. 企业笔试模拟卷

- 位置：`v2/mock-papers/`；索引 `INDEX.md`；示例 `SAMPLE-PAPER.md`；组装校验 `v2/reports/MOCK-VALIDATION.md`。
- 每套 40 题、100 分、90 分钟：
  - 一、通用职业能力：8 道单选 × 2 分 = 16 分（从 v2 `career` 与 `extension/ext-career` 已核验题中轮转抽取；career 方向只用 ext-career，避免与专业部分重叠）；
  - 二、专业单项选择：18 道 × 2 分 = 36 分（A 卷取各章 01/basic，B 卷取各章 02/standard；覆盖 3 门课程 × 6 章 = 18 章）；
  - 三、专业多项选择：8 道 × 3 分 = 24 分（A/B 奇偶拆分，各覆盖 6 章）；
  - 四、专业简答/案例：6 道 × 4 分 = 24 分（A/B 分题，各覆盖 6 章）。
- A/B 两套专业题互不重复；卷内无重复题；每题答案、解析/参考答案直接来自已验证题目；组装脚本逐卷校验题数、分值、来源存在性、答案一致性、A/B 不重复、课程/章节覆盖等并全部通过。
- 使用方式：按方向取 `mock-<direction>-a.json` / `-b.json`；每卷含 `paperId`、`title`、`durationMinutes`、`totalScore`、`sections`、`questions`（含 `no`、`sectionId`、`score`、`questionId`、`sourceBank`、`pointId`、`topic`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`）、`answerKey`。

## 5. 文件与校验命令

```text
v2/
  README.md、TAXONOMY-V2.md、taxonomy.json
  courses/*.md（48）、points/*.md（288）
  bank/points/<courseId>/<pointId>.json（288 个文件，1152 题）
  bank/courses/*.json（48）、bank/directions/*.json（16）、bank/vocational-v2.json
  mock-papers/*.json（32 套）+ INDEX.md + SAMPLE-PAPER.md
  reports/VALIDATION.md、reports/MOCK-VALIDATION.md、reports/SUMMARY.md
  reports/verification/<courseId>/<pointId>.md（288 份）
  tools/build-v2-docs.mjs、validate-v2.mjs、build-mock-papers.mjs、final-audit-v2.mjs
```

```powershell
# 单方向自检（写手/验证者）
node v2/tools/validate-v2.mjs --direction=soft

# 全量结构校验 + 汇总 + 报告
node v2/tools/validate-v2.mjs --write-report --write-cluster

# 重建 32 套模拟卷（依赖已核验题库）
node v2/tools/build-mock-papers.mjs

# v2 总审计
node v2/tools/final-audit-v2.mjs

# 既有 v1+extension 总审计
node tools/final-audit.mjs
```

## 6. 与既有内容 / 1.9.5 接入说明

- v1 6 个工作区与 `extension/` 保持原文件与契约不变；v2 是独立第三层（`bankVersion: "v2"`，方向/课程/章节字段，ID 为 `qb-v2-...`）。
- 全方向合计 361 个知识点 / 1419 道题库题（不含模拟卷复用）；模拟卷为 32 套组装产物，用于企业笔试模拟。
- 若 1.9.5 接入：v1 按原 6 星系读取；extension 作为通识/岗位基础层；v2 可按 `v2/bank/directions/<directionId>.json`、`v2/bank/vocational-v2.json` 或模拟卷读取；题型仍为 single/multi/short，字段与 v1 兼容，顶层新增 direction/course/chapter 元数据，需在接入时映射。
- 未改 `_shared/`、种子目录、v1 工作区 `bank/points`、`points/` 参考、App/数据库；未执行 Git/构建/部署/联网上传。题目全部原创；所有计算/编程题均独立验算或实测；无外部图片/链接/真实品牌/个人隐私。

## 7. 后续可继续扩展

- 可继续增加新专业方向（如应用电子技术、数控技术、建筑工程、烹饪工艺与营养、学前教育等）或为现有方向增加更多章节/套卷；方法沿用“方向 → 课程 → 章节 → 4 题/章 + 独立验证 + 模拟卷组装”。
- 当前 288 个章节已覆盖 16 个方向、48 门职教专业核心课程；题库与模拟卷已可用于企业笔试模拟、章节练习和专项复习。
