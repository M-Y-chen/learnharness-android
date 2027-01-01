# 职业教育岗位优先题库（jobs）总交接

> 日期：2027-01-01 · 范围：`F:\Study\qingxue-work\question-bank-v1\vocational\`  
> 本轮目标：回应用户反馈——“数量仍少、需要超过牛客网的规模感；职业教育应针对专业/工作/岗位方向出题；之前按‘方向→课程→章节’的分类不对，无法通过选岗来确定方向”。  
> 调整结果：**以岗位为第一入口**——先选岗位，再确定方向、关联课程、岗位题包与模拟卷；在既有 1419 题基础上新增 **1920 道岗位专项题 + 160 套岗位模拟卷**，全方向合计 **3339 道题库题**。

## 1. 最终成果

| 组成 | 规模 | 题量 | 结构校验 | 独立验证 |
|---|---|---:|---|---|
| v1 种子基线（6 工作区） | 6 星系 / 25 点 | 75 | 0 error / 0 warning | 25/25 点、75/75 题 |
| extension（牛客参考通识层） | 8 大类 / 48 点 | 192 | 0 error / 0 warning | 48/48 点、192/192 题 |
| v2 专业章节层 | 16 方向 / 48 课程 / 288 章 | 1152 | 0 error / 0 warning | 288/288 章、1152/1152 题 |
| **jobs 岗位优先层（本轮新增）** | **12 岗位大类 / 80 具体岗位 / 16 主方向** | **1920 专项题** | **0 error / 0 warning** | **80/80 岗、1920/1920 题** |
| **合计** | **12 岗位大类 / 80 岗位 / 361 知识点** | **3339 题** | **全部通过** | **全部通过** |

- **80 个岗位**每个含：岗位画像卡 + **24 道岗位专项题** + **3 门关联课程 72 道章节题**（核心题包 96 题）+ **A/B 两套岗位模拟卷**（每套 40 题 / 100 分 / 90 分钟）。
- 岗位专项题：single 960（A/B/C/D 各 240）、multi 480（AB/ACD/BC/BCD/AD/CD 各 80）、short 480；basic 480、standard 1440；每岗 12 单选（各字母 3 次）、6 多选（六组合各 1 次）、6 简答（10 分制）。
- 岗位题包 80 个（每包 96 题 = 24 专项 + 72 关联课程）；岗位模拟卷 **160 套**；岗位索引 `job-index.json` / `.csv`；80 份岗位卡；80 份独立验证记录。
- 每岗可练不重复题量：核心题包 96 题 + 两卷通用题 12–16 题 = **108–112 题**；模拟卷专业题为这些题目的重新组合，不新增题目。
- 全局唯一性：v1 75 + extension 192 + v2 1152 + jobs 1920 = **3339 题**，题目 ID 与标准化题干全局无重复。

## 2. 为什么这样改：从“课程优先”调整为“岗位优先”

- 旧入口是“专业方向 → 专业课程 → 章节知识点”，适合系统复习课程，但用户无法通过“我想做某岗位的题”来选择方向与题包。
- 新入口是“**岗位大类 → 具体岗位 → 岗位画像 → 岗位专项题 → 关联课程题 → 岗位模拟卷**”：
  - 顶层选岗：[JOB-GUIDE.md](JOB-GUIDE.md)（12 大类、80 岗位、逐岗关联课程与模拟卷）；
  - 岗位分类与画像：[jobs/TAXONOMY-JOBS.md](jobs/TAXONOMY-JOBS.md)；
  - 岗位画像卡：[jobs/points/](jobs/points/)（80 份，含 24 题逐题答案目标）；
  - 机器可读索引：[jobs/job-index.json](jobs/job-index.json)、[jobs/job-index.csv](jobs/job-index.csv)。
- “方向”仍保留，但改为岗位的属性与课程映射：每个岗位标注主方向（16 个方向各 5 个岗位）并映射 3 门 v2 专业课程；岗位专项题考岗位工作场景、职责边界、流程、工具、服务对象、异常处理和安全合规，关联课程题提供岗位所需专业基础。
- 既有 v2 专业章节层保留为关联课程内容池，extension 通用职业能力题进入模拟卷通用部分；v1 保持仓库原契约。

## 3. 12 个岗位大类 / 80 个岗位

| 岗位大类 | 岗位数 | 岗位 |
|---|---:|---|
| 互联网与软件（`fam-software`） | 5 | 后端开发工程师（Python）、前端开发工程师、软件测试工程师、Python数据开发工程师、软件实施与技术支持工程师 |
| 网络与安全（`fam-network`） | 5 | 网络运维工程师、网络工程师（路由交换）、网络安全运维工程师、系统集成工程师、IT技术支持工程师 |
| 数据与人工智能（`fam-data`） | 5 | 数据分析师、大数据开发（ETL）工程师、数据采集工程师、BI与数据可视化工程师、数据运营专员 |
| 电子电气与自动化（`fam-electrical`） | 5 | 电气技术员、维修电工、PLC调试工程师助理、自动化设备调试员、变配电运维员 |
| 机械与汽车制造（`fam-manufacturing`） | 10 | 机械设计助理、机电设备维修员、装配调试员、设备巡检与质量检测员、机械工艺技术员、汽车机电维修技师、新能源汽车维修技师、汽车检测诊断师、汽车售后服务顾问、汽车配件管理员 |
| 财经与税务（`fam-finance`） | 5 | 出纳员、会计助理、成本核算员、税务申报专员、财务文员/财务共享专员 |
| 商贸与电商（`fam-commerce`） | 10 | 电商运营专员、网店客服主管、直播运营专员、电商内容运营、电商数据分析专员、销售代表、市场推广专员、品牌策划助理、客户经理、商务拓展专员 |
| 物流与供应链（`fam-logistics`） | 5 | 仓储管理员、物流调度员、配送主管助理、采购助理、供应链专员 |
| 健康照护与养老服务（`fam-health`） | 10 | 临床护士、社区护士、内科护士、外科护士、康复护理员、养老护理员、失智照护专员、老年康复辅助员、养老机构管理员、社区养老服务专员 |
| 旅游与酒店服务（`fam-tourism`） | 10 | 导游、旅行社计调员、景区服务专员、旅游顾问、研学旅行指导师、前厅接待员、客房服务员、餐饮服务员、宴会会议服务专员、礼宾与宾客关系专员 |
| 数字媒体与设计（`fam-digital`） | 5 | 平面设计师、电商美工、短视频剪辑师、新媒体编辑、UI设计助理 |
| 通用职能与商务支持（`fam-support`） | 5 | 行政文员、人力资源助理、客服专员、销售助理、商务文员 |

主方向映射：软件 5、网络 5、数据 5、电气 5、机电 5、汽车 5、会计 5、电商 5、物流 5、营销 5、护理 5、养老 5、旅游 5、酒店 5、数字媒体 5、通用职业能力 5。每岗的 3 门映射课程、岗位职责、技能、证书参考与成长路径见 [jobs/taxonomy.json](jobs/taxonomy.json) 与 [jobs/TAXONOMY-JOBS.md](jobs/TAXONOMY-JOBS.md)。

## 4. 每岗结构与模拟卷

### 4.1 岗位专项题库（canonical）

- 文件：`jobs/bank/points/<jobId>.json`；题目 ID：`qb-<jobId>-NN`；`bankVersion: "jobs-v1"`。
- 题号结构：`01–06` single/basic；`07–12` single/standard；`13–18` multi/standard；`19–24` short/standard。
- 答案目标：每岗 12 道单选按岗位序列轮转，A/B/C/D 各 3 次；6 道多选按 AB、ACD、BC、BCD、AD、CD 各 1 次。
- 格式：单选/多选解析以“正确答案：X。”开头并说明干扰项；多选题干明确标注“多选”；简答 `reference` 以“参考答案：”开头且含“评分要点：”（10 分制，设问与评分一一对应）。
- 岗位专项题全部原创，落到岗位工作场景；不与 v1/extension/v2、其他岗位或同岗其他题重复；敏感行业（医疗护理、养老、电气、机械、汽车新能源、财税、法规、广告与个人信息等）按安全与合规原则审慎表述，危险/违规做法只能出现在被否定项。

### 4.2 岗位题包

- 文件：`jobs/bank/jobs/<jobId>.json`；每包 96 题（岗位专项 24 + 关联课程 72），扁平 `questions` 每题带 `origin`（`job-specific` / `mapped-course`）；关联课程题另带 `courseId`、`pointId`、`chapterNo`、`topic`。
- 关联课程题直接取自 v2 章节题库（3 门课程 × 6 章 × 4 题）；岗位专项题取自 jobs 专项题库。
- 每包还含岗位画像、`summary` 计数、`mappedCourses` 摘要与 A/B 模拟卷引用。

### 4.3 岗位模拟卷（160 套）

文件：`jobs/mock-papers/mock-<jobSuffix>-a.json` / `-b.json`（`jobSuffix` 为 jobId 去掉 `job-`，如 `mock-soft-backend-a.json`）；每套 **40 题 / 100 分 / 90 分钟**：

| 部分 | 题数 | 每题分值 | 小计 | 构成 |
|---|---:|---:|---:|---|
| 一、通用职业能力（单项选择） | 8 | 2 | 16 | v2 career 单选 + extension ext-career 单选；排除本岗题包内同 ID 题目后按岗位轮转 |
| 二、岗位专业单项选择 | 18 | 2 | 36 | A：岗位专项 01–06（basic）+ 关联课程 12（basic）；B：岗位专项 07–12（standard）+ 关联课程 12（standard） |
| 三、岗位专业多项选择 | 8 | 3 | 24 | A：岗位专项 13–15 + 关联课程 5；B：岗位专项 16–18 + 关联课程 5；关联课程 A/B 不重复 |
| 四、岗位专业简答/案例 | 6 | 4 | 24 | A：岗位专项 19–21 + 关联课程 3；B：岗位专项 22–24 + 关联课程 3；关联课程 A/B 不重复 |

- 两卷合计覆盖该岗全部 24 道岗位专项题（01–24）；A/B 专业题完全不重复；每卷内题目不重复；每卷专业部分覆盖 3 门关联课程；答案、选项、题干与来源逐项核对一致。
- 所有题目来自已校验的岗位专项题库 + 已独立验证的 v2 章节题 + 通用职业能力题，组装不新增题目、不改答案。
- 通用题池 48 题（v2 career 36 单选 + ext-career 12 单选）。对映射 career 课程的岗位，已排除题包内同 ID 题目；其中 `job-career-admin`、`job-career-hr`、`job-career-clerk` 三岗映射全部 3 门 career 课程，过滤后剩 12 道 ext-career 单选，A/B 通用题重合 4 题（专业题与岗位专项仍完全不重复）；其余岗位通用池 ≥16，A/B 通用题不重合。
- 索引：[jobs/mock-papers/INDEX.md](jobs/mock-papers/INDEX.md)（160 套）；示例：[jobs/mock-papers/SAMPLE-PAPER.md](jobs/mock-papers/SAMPLE-PAPER.md)（`mock-soft-backend-a`，含答案解析）；组装校验：[jobs/reports/MOCK-VALIDATION.md](jobs/reports/MOCK-VALIDATION.md)。

## 5. 规模与“超过牛客”的落点

| 对比维度 | 本轮结果 |
|---|---|
| 岗位数量 | 12 岗位大类 / 80 个具体岗位，每个岗位独立成题包 |
| 岗位专项题 | 1920 道（每岗 24 道），全部为岗位场景原创题 |
| 关联课程题 | 80 岗 × 3 门 × 6 章 × 4 题 = 5760 题位（来自 1152 道 v2 章节题，按岗位映射复用） |
| 题包总题位 | 7680 题位（每岗 96 题），不重复去重后与 1419 题既有题库共同构成 3339 道题库题 |
| 模拟卷 | 160 套 × 40 题 = 6400 个卷面题位；每套 100 分 / 90 分钟 |
| 题型覆盖 | 单选、多选、简答/案例、计算、流程判断、合规与情景处置；每岗 24 道专项题覆盖岗位职责、流程、工具、服务、安全合规、异常处理、沟通协作与改进 |
| 可练题量 | 每岗 108–112 道不重复题（核心题包 96 + 通用 12–16），并能按 A/B 卷进行 40 题限时模拟 |

> 说明：数量之外，本轮把重点放在“岗位优先的可用性”与“原创与独立验证”。不复制牛客或其他网站原题；规模来自原创岗位题、岗位关联课程题与模拟卷的组合，以及既有 v1/extension/v2 题库。

## 6. 质量与验证

### 6.1 结构校验

- `node jobs/tools/validate-jobs.mjs --write-report --write-cluster` → **PASS（0 error / 0 warning）**，80/80 岗、1920 题；报告 [jobs/reports/VALIDATION.md](jobs/reports/VALIDATION.md)。
- 校验内容包括：分类与映射、每岗 24 题题号/题型/难度、01–12 与 13–18 答案目标、单选项/多选项结构与唯一性、多选题干“多选”标注、解析首句与答案一致、简答“参考答案：”+“评分要点：”、内容禁用项（外链/图片/代码围栏/占位符/`§`/品牌隐私等）、题干唯一性与跨层去重、元数据与文件完整性。
- 候选人工修订后均重跑校验并通过；全量校验最终为 80/80、1920 题、0 error / 0 warning。

### 6.2 独立验证

- 20 位验证者（JV-01 ～ JV-20）按 20 个批次（每批 4 岗 96 题）独立复核：先只读题干/选项盲解并落盘独立答案，再对照 `answer / reference / explanation`；计算、分录、指标、逻辑与安全口径用 node 或严密推导独立核算；同时核对岗位贴合、原创性、与 v2 课程题的场景复用、跨岗同构与合规审慎。
- 80 份验证记录位于 [jobs/reports/verification/](jobs/reports/verification/)（文件名 `<jobId>.md`），最终结论全部“通过”；原验证者对修订后的题目重新盲解复核，并在记录中保留初验—返修—复核过程。
- 规范：[jobs/WRITING-SPEC.md](jobs/WRITING-SPEC.md)（写手）、[jobs/VERIFICATION-SPEC.md](jobs/VERIFICATION-SPEC.md)（验证者）、[jobs/batches.json](jobs/batches.json)（20 批次）。

### 6.3 硬伤清单与闭环（共 21 处，全部已修复并由原验证者复核关闭）

**A. 课程题/既有题复用、换名改写或跨岗同构（16 处）**

| 岗位 · 题号 | 问题 | 处理结果 |
|---|---|---|
| `job-net-engineer-10` | 与 v2 `net-route-05-03` 同场景同对象链、仅换网段/端口；部署位置说明不严谨 | 改为运维管理网→监控服务器 8080/8443 新情境，明确服务器区入口入方向；复核通过 |
| `job-data-bi-19` | 与 v2 `data-viz-05-03` 同为全国销售日报/管理层与区域经理早上查看 | 改为制造企业生产线质量与产出看板（口径与延迟、异常告警、验收迭代）；复核通过 |
| `job-soft-frontend-02` | 与 v2 `soft-web-02-03` 第(3)问同盒模型模板、仅换 padding | 改为 375px 移动端横向滚动排查（content-box 总宽 396px）；复核通过 |
| `job-soft-test-02` | 与 `ext-it-software-testing-02` 近同题（年龄 18–60 边界值、选项逐字相同） | 改为考勤补卡每月 3 次上限边界判断；复核通过 |
| `job-mech-maintenance-09` | 与 v2 `mech-base-02-02` 同数据同答案同干扰项（576/3600） | 改为带传动检修后实测转速判断（理论 480、实测 432，滑动率 10%>2%）；复核通过 |
| `job-mech-inspection-11` | 与 v2 `mech-sensor-05-02` 同为 4～20 mA 线性换算换量 | 改为变送器 2.8 mA 低于活零点、工艺压力正常的仪表异常判断；复核通过 |
| `job-acct-cashier-20` | 与 v2 `acct-finance-01-03` 四类未达账项、调节表及第(2)问逐字复用 | 改为新对账情境（含 1500 元不明扣款待查、9000 误记 900 差错）；复核通过 |
| `job-acct-cashier-21` | 与 `job-acct-clerk-21` 报销单缺陷、金额与设问同质 | 改为供应商维修费付款审核（收款人、审批、金额、账号不一致）；复核通过 |
| `job-acct-assistant-10` | 与 v2 `acct-basic-05-01` 同考点并复用红字/补充/划线选项 | 改为制造费用误记管理费用的科目用错情形；复核通过 |
| `job-acct-assistant-15` | 与 v2 `acct-basic-05-04` 仅“做法/说法”一字之差且选项复用 | 改为明细账岗位情境多选（隔页、账实不符、少记补记）；复核通过 |
| `job-acct-tax-20` | 组装自 v2 `acct-tax-02-02/02-03`，运输进项整句照搬 | 改为设备销售+安装服务、进项转出、留抵的申报计算与核对；复核通过 |
| `job-acct-tax-21` | 与 v2 `acct-tax-04-03` 同模板且第(2)(3)问逐字相同 | 改为福利费、招待费、捐赠、滞纳金、财政性资金等汇算调整；复核通过 |
| `job-ecom-service-20` | 与 v2 `ecom-ops-04-03` 同情境同三问（超无理由期质量故障→处理/沟通/超权限赔偿） | 改为同批次多台小家电故障、评价区聚集投诉的核实、方案与口径处置；复核通过 |
| `job-log-warehouse-07` | 与 v2 `log-warehouse-02-02` 高度同构（包装破损/少件验收处理） | 改为冷链到货 9℃ 超 2～6℃ 标准、温控记录不完整的验收异常；复核通过 |
| `job-nurse-rehab-12` | 与 v2 `elder-care-03-02` 同场景同处置（进食呛咳、面色发红、尚能发声） | 换新情境并重写四选项（保持答案 B），不再复用课程题；复核通过 |
| `job-elder-community-04` | 与 v2 `elder-admin-03-02` 照护/服务计划要素换名改写 | 改为社区居家服务申请、上门评估与共同商定服务计划情境；复核通过 |

**B. 答案/参考/解析内容错误（3 处）**

| 岗位 · 题号 | 问题 | 处理结果 |
|---|---|---|
| `job-elec-tech-20` | 电流不平衡度约 18% 计算错误（正确口径约 31.6% / 42.0%） | 标注 A/B/C 相并改正参考答案、评分与解析；复核通过 |
| `job-ecom-content-24` | 播放成交转化率 800÷500000 误写 1.6%（应 0.16%）、1200÷600000 误写 2%（应 0.20%） | 改正参考答案、评分、解析与第(3)问；其余数值复算不变；复核通过 |
| `job-log-dispatch-23` | 第(3)问参考称“原方案不可行”，但按载重/时效能同时满足，且题干缺发车与距离前提 | 改为“原方案仍可行”，补 7:30 同时发车、甲 12 公里等前提，重写参考、评分与解析（6+1+3=10）；复核通过 |

**C. 设问与参考答案/评分不一致（2 处）**

| 岗位 · 题号 | 问题 | 处理结果 |
|---|---|---|
| `job-elec-tech-21` | 第(2)问要求“验电、防误合及挂牌”，参考/评分却把防误合挂牌放在第(1)问 | 重排第(1)(2)问为“停电、隔离及防误合挂牌”“验电、放电及作业防护”，与参考/评分逐项对齐；复核通过 |
| `job-elec-maintenance-19` | 第(1)问“安全事项”却包含询问故障、准备工具等非安全项 | 第(1)问改为“接报和到场后应确认哪些事项”，与参考/评分三项一致；复核通过 |

### 6.4 从严修订与重点建议采纳（非硬伤、已修订并复核）

除硬伤外，对验证者提出的“课程题影子/同模板”“岗位内情境重复”“设问点数与评分上限不一致”“参考答案措辞与事实前提”“跨岗同构”等重点建议，多数按从严口径一并修订，例如：

- 课程/既有题场景复用进一步消除：`job-soft-pydata-20`（换为物流运单清洗场景）、`job-ecom-content-22`（换为好物测评栏目合规）、`job-career-sales-07`（改阶梯折扣变式）、`job-digi-graphic-19/20`（换多物料统筹与 500×700 mm 数据）、`job-mech-process-07`（修正干扰项数值口径）、`job-ecom-data`（统一“成交转化率/支付转化率”命名）、`job-log-procurement-21`（与 log-scm 的供应延误场景错开，改为来料不合格退换/让步接收）。
- 设问—评分对齐：`job-tour-scenic-23`（第(2)问改“至少四点”）、`job-career-admin-21`（第(4)问改“至少三点”）、`job-career-service-22`（两类升级信息均须覆盖才得满分）、`job-data-etl-19`（评分“答出两点得 2 分”）、`job-ecom-content-20`（理由至少两点与 5 分制对齐）。
- 参考答案与题干依据：`job-tour-guide-11`（题干补古碑为清代所立，正确项有据）、`job-hotel-food-19`（“不吃海鲜”不再直接等同“过敏”，补确认与过敏原处理）、`job-net-helpdesk-20`（“会议室”改为“三楼办公区及周边”）、`job-data-ops-12`（不再把姓名+手机号+地址直接定性为“敏感个人信息”）、`job-career-hr-12/19`（扣考勤奖表述、背景调查经授权且限必要信息）。
- 其他重点处理：`job-net-engineer-08/23、job-net-security-19`；`job-data-bi-22`、`job-data-analyst-03/06`；`job-soft-pydata-07/08/10`、`job-soft-frontend-03/21/23`、`job-soft-test-19`；`job-mech-design-14/15/20/21`、`job-mech-assembly-10/20/23`、`job-mech-maintenance-10/22`、`job-mech-inspection-15/22`；`job-elec-tech-07/19`、`job-elec-maintenance-20`、`job-elec-plc-08/10/15/21/23`、`job-elec-automation-08/23`；`job-acct-cashier-10`、`job-acct-tax-13`；`job-ecom-service-03/17`、`job-ecom-content-19/20/21`、`job-ecom-live-07`；`job-log-warehouse-19`、`job-log-dispatch-06/20`、`job-log-procurement-09/10`；`job-hotel-guest-12`（遗失手机与可疑背包区分）、`job-career-clerk-05`（改为来访接待，与会议纪要多选错开）。
- 未采纳的非阻塞建议（如个别知识点同域、评分可再细化、部分岗位内主题分布可进一步分散等）保留在各验证记录中，供后续迭代；不影响最终结论与入库。

### 6.5 验证记录与审计

- 80/80 份验证记录最终结论“通过”（部分标注“修复后复核通过”）；硬伤 0、待修复 0。
- 总审计：`node jobs/tools/final-audit-jobs.mjs` 校验 80 岗 1920 题、21 处硬伤闭环、80 份验证记录、80 个题包、160 套卷（40 题/100 分/90 分钟、A/B 专业题不重复、两卷覆盖 24 道专项题、3 门关联课程、答案与来源一致）、岗位卡/索引/文档齐全，以及全局 3339 题 ID/题干唯一。
- 既有三层复核：`node tools/final-audit.mjs`、`node v2/tools/final-audit-v2.mjs` 通过；v1/extension/v2 题库与报告未改。

## 7. 交付文件与入口

| 用途 | 文件 |
|---|---|
| 选岗与刷题指南（第一入口） | [JOB-GUIDE.md](JOB-GUIDE.md) |
| 岗位分类与 80 份岗位画像 | [jobs/TAXONOMY-JOBS.md](jobs/TAXONOMY-JOBS.md)、[jobs/points/](jobs/points/) |
| 使用与结构说明 | [jobs/README.md](jobs/README.md) |
| 岗位专项题库（canonical，1920 题） | `jobs/bank/points/<jobId>.json`；合集 [jobs/bank/job-specific-all.json](jobs/bank/job-specific-all.json) |
| 岗位题包（80 个，每包 96 题） | `jobs/bank/jobs/<jobId>.json` |
| 岗位索引 | [jobs/job-index.json](jobs/job-index.json)、[jobs/job-index.csv](jobs/job-index.csv) |
| 160 套模拟卷 | `jobs/mock-papers/mock-<jobSuffix>-a|b.json`；[INDEX.md](jobs/mock-papers/INDEX.md)、[SAMPLE-PAPER.md](jobs/mock-papers/SAMPLE-PAPER.md) |
| 结构校验报告 | [jobs/reports/VALIDATION.md](jobs/reports/VALIDATION.md) |
| 模拟卷组装报告 | [jobs/reports/MOCK-VALIDATION.md](jobs/reports/MOCK-VALIDATION.md) |
| 独立验证记录（80 份） | [jobs/reports/verification/](jobs/reports/verification/) |
| 岗位层交接摘要 | [jobs/reports/SUMMARY.md](jobs/reports/SUMMARY.md) |
| 写作/验证规范与批次 | [jobs/WRITING-SPEC.md](jobs/WRITING-SPEC.md)、[jobs/VERIFICATION-SPEC.md](jobs/VERIFICATION-SPEC.md)、[jobs/batches.json](jobs/batches.json) |
| 工具 | `jobs/tools/build-job-docs.mjs`、`validate-jobs.mjs`、`build-job-packs.mjs`、`final-audit-jobs.mjs` |
| 既有层总交接 | [SUMMARY-V2.md](SUMMARY-V2.md)（v2）、[SUMMARY.md](SUMMARY.md)（v1+extension，顶部含岗位入口）、[TAXONOMY.md](TAXONOMY.md)（顶部含岗位入口） |

## 8. 复现命令

```powershell
# 1) 生成岗位卡、TAXONOMY-JOBS.md、JOB-GUIDE.md、batches.json
node jobs/tools/build-job-docs.mjs
# 2) 岗位专项题结构校验 + 报告 + 合集
node jobs/tools/validate-jobs.mjs --write-report --write-cluster
# 3) 生成 80 个岗位题包、岗位索引、160 套模拟卷与索引/示例/组装报告
node jobs/tools/build-job-packs.mjs
# 4) 岗位层总审计（含全局 3339 题唯一性）
node jobs/tools/final-audit-jobs.mjs
# 5) 既有三层只读审计
node tools/final-audit.mjs
node v2/tools/final-audit-v2.mjs
```

> 修改任何岗位专项题后，必须重新运行第 2、3、4 步，使 `job-specific-all.json`、`jobs/bank/jobs/`、模拟卷、索引与报告同步；否则会出现“题库已改、题包/模拟卷仍是旧版”的不一致。

## 9. 边界、限制与后续

- **只写 `vocational/`**：新增 `jobs/`、根 `JOB-GUIDE.md`、`SUMMARY-JOBS.md` 及根 `SUMMARY.md` / `TAXONOMY.md` 顶部入口说明；未改 `_shared/`、种子目录、v1/extension/v2 已交付题库、App/数据库；未执行 Git/构建/部署。v2 交付后仅做了少量必要的质量修复（前面阶段已交接并复核），其校验、模拟卷与审计最终均已重新通过。
- **题目原创与合规**：不复制牛客、教材、练习册或网络原题；不出现外链、图片、真实品牌/平台/企业/景区/酒店、个人隐私、代码围栏、占位符、`§`、禁用组合选项；安全、医疗、养老、电气、汽车新能源、财税、劳动、广告与个人信息等按岗位审慎表述。
- **模拟卷形态**：文本型笔试（单选/多选/简答），不含在线编程判题、SQL 执行判题或需要图片的图形推理；通用题池为 48 题（career 通用能力），其中 3 个 career 全映射岗位 A/B 通用题重合 4 题（详见 4.3）。
- **验证口径**：硬伤指课程题整题/成组复用、跨岗同构、答案/参考错误、设问与评分不一致等影响正确性或可用性的问题；可选建议（知识点同域、评分可更细、岗位内主题分布等）记录在验证文件中，不阻塞。少量非阻塞建议仍可作为后续优化方向。
- **后续可扩展**：按同一方法可继续增加岗位（如建筑、烹饪、学前教育、数控、应用电子等）、增加每岗专项题量（例如每岗 40/60 题）或增加 C/D 套卷；也可为现有岗位补充更多关联课程、视频/实操类题型（需修改仓库规范与能力范围）；App 接入可直接读取 `jobs/job-index.json`、`jobs/bank/jobs/<jobId>.json` 与 `jobs/mock-papers/*.json`。
