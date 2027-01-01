# 理阶职业教育题库分类与扩展方案（TAXONOMY）

> 版本：ext-1.0 · 日期：2027-01-01  
> 范围：职业教育（`vocational`）方向；在仓库既定 v1 种子题库（6 星系 / 25 知识点 / 75 题）之外，参考[牛客网](https://www.nowcoder.com/)的公开题库分类与题型结构，补充一套面向职教岗位的分类题库扩展包。  
> 边界：`_shared/`、6 个工作区的 `points/` 与 v1 `bank/points/` 契约保持不变；扩展内容独立存放在 `vocational/extension/`，不改共享校验器与种子目录。
>
> **岗位优先分类（最新入口，jobs-1.0）**：题库分类第一入口已调整为“岗位”：**12 个岗位大类 / 80 个具体岗位**，每岗映射 3 门专业课程、24 道岗位专项题与 A/B 两套岗位模拟卷；选岗见 [JOB-GUIDE.md](JOB-GUIDE.md)，完整岗位分类与画像见 [jobs/TAXONOMY-JOBS.md](jobs/TAXONOMY-JOBS.md)，总交接见 [SUMMARY-JOBS.md](SUMMARY-JOBS.md)。原“专业方向 → 课程 → 章节”（v2）与 8 大类通识扩展（extension）保留为岗位关联课程与通用能力的基础层。
>
> **v2 专业章节分类（更新）**：在 8 大类通识扩展之上，按“专业方向 → 专业课程 → 章节知识点”继续下钻，形成 16 方向 / 48 门课程 / 288 章节（1152 题）与 32 套企业笔试模拟卷，见 [v2/TAXONOMY-V2.md](v2/TAXONOMY-V2.md)、[SUMMARY-V2.md](SUMMARY-V2.md)。本文件为牛客参考的 8 大类 48 点扩展分类、来源与映射说明。
>
> **知识网络（网状关联）方案**：[KNOWLEDGE-GRAPH.md](KNOWLEDGE-GRAPH.md)（方案层；关系边尚未批量标注）。

## 1. 为什么做分类与扩展

仓库原计划的职业教育部分为 6 个星系、25 个种子知识点、每点 3 道基线题，合计 75 题。按仓库默认口径，这 75 题作为 v1 基线完整保留并通过共享校验器；但职业教育岗位方向很多，75 题不足以承载可检索、可扩展的岗位分类。因此本轮增加两件事：

1. **先做分类**：参考牛客网“职业方向 → 知识模块/专项 → 知识点 → 题型”的组织方式，结合职教岗位能力，建立 8 个职业大类、48 个扩展知识点的分类体系；
2. **再做内容**：按分类为每个扩展知识点编写 4 道原创题（基础单选、标准单选、标准简答、标准多选），共 192 道扩展题，并走与 v1 相同的“写手自检 + 独立验证 + 结构校验”流程。

最终职业教育方向合计：**8 个职业大类 / 73 个知识点（25 v1 + 48 扩展）/ 267 道题（75 v1 + 192 扩展）**。

## 2. 参考网站与研究方法

### 2.1 参考来源（公开页面）

- [牛客网题库首页](https://www.nowcoder.com/exam/company)：题库分为“专项练习、笔试真题、面试真题、在线编程”，并按“软件开发、考公、国央企”等求职方向组织。
- [牛客网专项练习（软件开发方向）](https://www.nowcoder.com/exam/intelligent?questionJobId=10&subTabName=intelligent_page)：公开页面可见数据结构、基础算法、计算机基础、编程语言、安全/测试、行测、中间件、人工智能、移动端开发、数据分析、框架技术、devops 等模块；每个模块下再分知识点（如计算机基础下有网络基础、数据库、操作系统、软件工程、SQL、Linux 等）。
- [牛客网：专项练习新增产品、运营、行测、通信类题库](https://www.nowcoder.com/discuss/353154807571619840)：说明专项练习覆盖产品、运营、行测、通信等岗位方向。
- [牛客网：2025 春招软件类笔试岗位攻略](https://www.nowcoder.com/discuss/726108165896413184)：公开攻略提到软件类笔试常见题型包含单选、多选、算法编程题、SQL 编程题等。
- [公开整理：互联网校招技术研发岗与非技术岗笔试准备方向](https://blog.csdn.net/qq_33957603/article/details/136889691)：第三方对牛客专项练习分类的整理，用于交叉核对产品、运营、视觉/设计/交互、人力/财务/行政、金融/市场/教育、硬件/通信/机械/制造等方向的完整性。

### 2.2 观察到的牛客结构

1. **按求职方向与岗位组织**：技术研发、产品、运营、设计、职能、金融、市场、硬件/通信/机械/制造等；
2. **专项练习按“模块 → 知识点”下钻**：如计算机基础 → 网络/数据库/操作系统/软件工程/SQL/Linux；数据分析 → SQL、数据思维、分析工具；
3. **题型多样**：单选、多选、简答/主观题、算法编程题、SQL 编程题、行测题；还有笔试真题、面试真题、在线编程等练习形态；
4. **行测与职业通用能力独立成类**：常识判断、数学运算、判断推理、资料分析等，适用于大量非技术岗位；
5. **AI/数据方向更新快**：出现提示词工程、RAG、Agent、大模型开发等新模块，说明分类需要可扩展。

### 2.3 我们如何迁移到职业教育

- **保留结构，不照搬难度与范围**：牛客面向校招/社招笔试，题目偏大厂研发和综合行测；职教题库强调岗位基础、实操规范与安全意识，难度控制在 basic/standard，不引入竞赛算法、复杂系统设计。
- **以职教岗位能力为落点**：把牛客的技术/职能模块映射到职教 6 个既有星系，并补充“数字媒体与设计”“公共基础与职业素养”两个职教通用方向；
- **题型转译**：牛客的编程题、SQL 编程题依赖在线判题，当前 App 题库 v1 题目结构只支持 `single` / `multi` / `short` 文本题。本轮把编程/SQL 知识转译为单选、多选和简答情境题；可执行代码题留作后续 App 支持后的 v2 题型扩展；
- **只参考分类与题型，不复制题目**：所有扩展题均为原创，依据 `extension/points/*.md` 中的岗位知识范围编写，未复制牛客或任何外部题库的题干、选项、答案与解析；题目中不出现外部链接、品牌或平台名。

## 3. 职教分类总览

| 职业大类 | 分类 ID | 对应 v1 星系 | v1 种子点 | 扩展点 | 扩展题 | 主要岗位方向 | 牛客参考模块 |
|---|---|---|---:|---:|---:|---|---|
| 信息技术（软件开发与数据应用） | `ext-it` | `voc-it` | 5 | 6 | 24 | 办公文员、数据处理、网络运维、软件测试、程序设计入门 | 计算机基础、操作系统、网络基础、SQL、软件测试、数据分析、人工智能基础 |
| 电子电气与自动化 | `ext-elec` | `voc-electrical` | 4 | 6 | 24 | 维修电工、电子装配、自动化设备操作与维护 | 电路基础、模拟/数字电路、电气基础、电机控制、焊接/装配 |
| 机械制造与智能制造 | `ext-mech` | `voc-mechanical` | 4 | 6 | 24 | 车工、铣工、数控操作、装配、焊接、质量检验 | 机械制图、机械设计、金属材料、热处理、机械加工、质量管理 |
| 财经商贸与数字商务 | `ext-biz` | `voc-business` | 4 | 6 | 24 | 会计事务、市场营销、电商/直播运营、物流仓储、人力、行政 | 会计学/财务管理、市场营销、电商运营、新媒体运营、物流供应链、人力资源 |
| 健康护理与照护 | `ext-health` | `voc-health` | 4 | 6 | 24 | 护理、养老照护、康复辅助、社区健康服务 | 护理/康养岗位知识（牛客覆盖有限，按职教岗位补充） |
| 旅游服务 | `ext-tourism` | `voc-tourism` | 4 | 6 | 24 | 前厅、客房、餐饮、导游、旅行社、研学、民宿 | 旅游/酒店服务岗位知识（牛客覆盖有限，按职教岗位补充） |
| 数字媒体与设计 | `ext-digital` | —（新增） | 0 | 6 | 24 | 平面设计助理、新媒体运营、短视频制作、电商视觉、AI 内容辅助 | 视觉设计、交互设计、新媒体运营、文案策划、短视频、提示词工程 |
| 公共基础与职业素养 | `ext-career` | —（新增） | 0 | 6 | 24 | 全部职教专业通用 | 行测（常识/判断/资料/数学）、职能岗位通用能力、求职面试 |
| **合计** | **8 类** | **6 星系** | **25** | **48** | **192** | — | — |

> 说明：分类 ID 以 `ext-` 开头，知识点 ID 以 `ext-<类>-` 开头，与 v1 种子点 ID 不冲突，可独立合并。

### 3.1 v1 种子点映射（保持原样）

| 星系 | v1 知识点（种子内容 v3） |
|---|---|
| `voc-it` 信息技术 | 数据透视表、无线网络配置、数据库查询、程序流程设计、二进制 |
| `voc-electrical` 电子电气 | 安全用电与触电急救、万用表使用、电动机正反转控制、传感器应用 |
| `voc-mechanical` 机械制造 | 三视图识读、常用金属材料、公差配合与检测、车削加工基础 |
| `voc-business` 财经商贸 | 借贷记账实务、营销组合策略、客户投诉处理、产品成本核算 |
| `voc-health` 健康护理 | 生命体征测量、七步洗手法、心肺复苏操作、老年人防跌倒 |
| `voc-tourism` 旅游服务 | 前台入住登记、导游景点讲解、客房清洁整理、游客走失处理 |

## 4. 扩展知识点清单与范围

> 每个扩展点的完整范围、核心要点与不考查边界见 `extension/points/<pointId>.md`；机器可读定义见 `extension/taxonomy.json`。

### 4.1 信息技术（`ext-it`）

| # | pointId | 知识点 | 范围摘要 | 关联 v1 |
|---:|---|---|---|---|
| 1 | `ext-it-computer-hardware` | 计算机硬件与存储基础 | 五大部件、CPU/内存/外存、输入输出设备、存储单位换算、性能指标 | `tech-binary` |
| 2 | `ext-it-operating-system` | 操作系统与文件管理 | 操作系统功能、文件与文件夹、路径、扩展名、回收站、任务管理器 | `voc-it-pivot-table` |
| 3 | `ext-it-network-ip` | 计算机网络与IP地址 | LAN/WAN、网络设备、IPv4 格式、私有地址、常用协议/端口、基本排障 | `voc-it-wireless-network` |
| 4 | `ext-it-sql-dml` | SQL数据操作与事务基础 | INSERT/UPDATE/DELETE、WHERE、约束、事务 ACID、COMMIT/ROLLBACK | `voc-it-database-query` |
| 5 | `ext-it-software-testing` | 软件测试基础 | 测试目的、用例要素、黑盒/白盒、等价类与边界值、测试级别、缺陷报告 | `voc-it-program-flow` |
| 6 | `ext-it-data-visualization` | 数据分析与图表表达 | 分析流程、数据清洗、均值/中位数、图表选择、图表规范与误导 | `voc-it-pivot-table` |

### 4.2 电子电气与自动化（`ext-elec`）

| # | pointId | 知识点 | 范围摘要 | 关联 v1 |
|---:|---|---|---|---|
| 1 | `ext-elec-dc-ac` | 直流与交流电路基础 | 电流/电压/电阻、欧姆定律、串并联、电功率与电能、工频交流 | `voc-electrical-multimeter`、`voc-electrical-safety` |
| 2 | `ext-elec-components` | 常用电子元器件 | 电阻、电容、电感、二极管、三极管、LED 的作用与检测 | `voc-electrical-multimeter`、`voc-electrical-sensors` |
| 3 | `ext-elec-drawings` | 电气图识读基础 | 电气图类型、图形/文字符号、主电路与控制电路、常开/常闭触点 | `voc-electrical-motor-control`、`voc-electrical-safety` |
| 4 | `ext-elec-plc` | PLC控制基础 | PLC 组成、循环扫描、梯形图基础、启保停与互锁、接线安全 | `voc-electrical-motor-control`、`voc-electrical-sensors` |
| 5 | `ext-elec-distribution` | 低压配电与照明基础 | 配电箱、断路器、熔断器、漏保、PE 线、照明安全连接 | `voc-electrical-safety`、`voc-electrical-multimeter` |
| 6 | `ext-elec-soldering` | 电子焊接与装配基础 | 手工焊接流程、焊点质量、极性识别、拆焊、防静电、焊接安全 | `voc-electrical-multimeter`、`voc-electrical-safety` |

### 4.3 机械制造与智能制造（`ext-mech`）

| # | pointId | 知识点 | 范围摘要 | 关联 v1 |
|---:|---|---|---|---|
| 1 | `ext-mech-section-view` | 剖视图与零件图识读 | 全剖/半剖/局部剖、剖面线、零件图内容、尺寸标注、粗糙度、形位公差 | `voc-mechanical-three-view`、`voc-mechanical-tolerance` |
| 2 | `ext-mech-transmission` | 常用机械传动与连接 | 带/链/齿轮/螺旋传动、传动比、螺纹防松、键销连接、轴承、联轴器 | `voc-mechanical-turning`、`voc-mechanical-three-view` |
| 3 | `ext-mech-heat-treatment` | 钢的热处理基础 | 退火、正火、淬火、回火、调质、表面热处理与选材 | `voc-mechanical-metals`、`voc-mechanical-turning` |
| 4 | `ext-mech-cnc` | 数控加工基础 | 数控机床组成、坐标系、常用 G/M 代码、对刀与刀补、安全操作 | `voc-mechanical-turning`、`voc-mechanical-three-view` |
| 5 | `ext-mech-welding` | 焊接工艺与安全基础 | 焊接分类、手工电弧焊、焊接位置、常见缺陷、防护与防火 | `voc-mechanical-metals`、`voc-mechanical-turning` |
| 6 | `ext-mech-measurement` | 常用量具与质量检测 | 卡尺/千分尺/百分表/量规、读数与校零、检验流程、误差与保养 | `voc-mechanical-tolerance`、`voc-mechanical-turning` |

### 4.4 财经商贸与数字商务（`ext-biz`）

| # | pointId | 知识点 | 范围摘要 | 关联 v1 |
|---:|---|---|---|---|
| 1 | `ext-biz-financial-statements` | 财务报表阅读基础 | 会计等式、三大报表、报表勾稽、流动比率/资产负债率/毛利率/净利率 | `voc-business-bookkeeping`、`voc-business-costing` |
| 2 | `ext-biz-ecommerce` | 电子商务与网店运营基础 | 电商模式、网店流程、UV/PV/转化率/客单价、推广、评价、合规 | `voc-business-marketing-mix`、`voc-business-complaint` |
| 3 | `ext-biz-live-commerce` | 直播电商运营基础 | 直播要素与分工、播前准备、直播指标、流量来源、广告法合规、复盘 | `voc-business-marketing-mix`、`voc-business-complaint` |
| 4 | `ext-biz-logistics` | 仓储与物流管理基础 | 物流功能、仓储作业、先进先出、盘点、运输方式、单证与安全 | `voc-business-costing` |
| 5 | `ext-biz-hr` | 人力资源管理基础 | 岗位说明书、招聘面试、STAR、培训、绩效 SMART、薪酬福利、劳动合同 | `voc-business-complaint` |
| 6 | `ext-biz-tax-invoice` | 发票与纳税基础 | 主要税种常识、发票类型与开票、专票/普票、虚开风险、价税分离 | `voc-business-bookkeeping`、`voc-business-costing` |

### 4.5 健康护理与照护（`ext-health`）

| # | pointId | 知识点 | 范围摘要 | 关联 v1 |
|---:|---|---|---|---|
| 1 | `ext-health-aseptic` | 无菌技术与消毒隔离 | 清洁/消毒/灭菌、消毒灭菌方法、无菌原则、医疗废物、隔离与职业暴露 | `voc-health-hand-hygiene`、`voc-health-cpr` |
| 2 | `ext-health-medication` | 安全给药与用药观察 | 核对制度、给药途径、口服注意、缓控释/肠溶、药品储存、不良反应 | `voc-health-vitals`、`voc-health-hand-hygiene` |
| 3 | `ext-health-eldercare` | 老年生活照护基础 | 饮食饮水、口腔、皮肤与压疮预防、排泄、穿脱衣、尊严与隐私 | `voc-health-vitals`、`voc-health-fall-prevention` |
| 4 | `ext-health-dementia` | 失智症照护基础 | 认知症表现、以人为本照护、沟通技巧、行为应对、安全环境、照护者支持 | `voc-health-fall-prevention`、`voc-health-cpr` |
| 5 | `ext-health-rehabilitation` | 体位转移与康复护理基础 | 良肢位、翻身、轮椅转移、助行器、关节活动度、渐进训练、无障碍 | `voc-health-fall-prevention`、`voc-health-vitals` |
| 6 | `ext-health-nursing-record` | 护理文书与交接沟通 | 记录原则、体温单/护理记录、规范修改、SBAR、交接班、隐私、不良事件 | `voc-health-vitals`、`voc-health-hand-hygiene` |

### 4.6 旅游服务（`ext-tourism`）

| # | pointId | 知识点 | 范围摘要 | 关联 v1 |
|---:|---|---|---|---|
| 1 | `ext-tourism-food-service` | 餐饮服务基础 | 服务流程、中/西/自助餐常识、点菜复述、上菜与结账、食品安全与礼仪 | `voc-tourism-check-in`、`voc-business-complaint` |
| 2 | `ext-tourism-safety` | 旅游安全与应急处置 | 风险预防、突发疾病/受伤、食物中毒、交通/火灾/自然灾害、报告与保险 | `voc-tourism-lost-guest`、`voc-health-cpr` |
| 3 | `ext-tourism-study-tour` | 研学旅行服务基础 | 研学概念、承办与合同保险、行前行中行后课程、安全与人员、评价 | `voc-tourism-guiding`、`voc-tourism-safety` |
| 4 | `ext-tourism-homestay` | 民宿运营基础 | 民宿特点、合规经营、主题与在地体验、渠道、接待与清洁、评价、安全 | `voc-tourism-check-in`、`voc-tourism-housekeeping` |
| 5 | `ext-tourism-culture` | 旅游文化与目的地服务 | 世界遗产分类、传统文化元素、宗教民俗礼仪、讲解原则、文明旅游、跨文化 | `voc-tourism-guiding` |
| 6 | `ext-tourism-travel-agency` | 旅行社业务基础 | 业务范围、产品与报价、包价合同、组团/地接、导游领队、保险、诚信经营 | `voc-tourism-guiding`、`voc-tourism-lost-guest`、`voc-business-complaint` |

### 4.7 数字媒体与设计（`ext-digital`，新增）

| # | pointId | 知识点 | 范围摘要 | 关联 v1 |
|---:|---|---|---|---|
| 1 | `ext-digital-color-layout` | 色彩与版式设计基础 | 色彩三要素、冷暖与搭配、版式四原则、留白与层级、字体、无障碍 | `voc-it-pivot-table` |
| 2 | `ext-digital-image-processing` | 图像处理与设计工具基础 | 位图/矢量、分辨率、RGB/CMYK、文件格式、图层蒙版、版权与导出 | `voc-it-pivot-table` |
| 3 | `ext-digital-short-video` | 短视频拍摄与剪辑基础 | 策划脚本、景别、构图、运镜、光线、收音、剪辑流程、版权、发布复盘 | `voc-it-pivot-table` |
| 4 | `ext-digital-new-media` | 新媒体内容运营基础 | 平台与目标、用户画像、内容日历、标题封面、数据指标、社群活动、合规 | `voc-business-marketing-mix` |
| 5 | `ext-digital-copywriting` | 文案策划与品牌传播基础 | 文案类型、受众与卖点、AIDA、FAB、标题与正文、品牌调性、广告法合规 | `voc-business-marketing-mix` |
| 6 | `ext-digital-ai-prompt` | 生成式AI与提示词基础 | 生成式 AI 概念、提示词要素、迭代、幻觉与核查、隐私、版权、人类责任 | `voc-it-program-flow` |

### 4.8 公共基础与职业素养（`ext-career`，新增）

| # | pointId | 知识点 | 范围摘要 | 关联 v1 |
|---:|---|---|---|---|
| 1 | `ext-career-ethics` | 职业道德与劳动安全 | 职业道德规范、工匠精神、劳动安全权利义务、事故报告、劳动权益、压力调适 | `voc-electrical-safety`、`voc-mechanical-turning` |
| 2 | `ext-career-communication` | 职场沟通与团队协作 | 沟通要素、倾听复述、口头/书面沟通、反馈、会议协作、冲突与汇报 | `voc-business-complaint`、`voc-tourism-guiding` |
| 3 | `ext-career-office-writing` | 常用办公文书写作 | 通知/请示/报告/函/纪要/总结/计划、文种区别、格式要素、语言规范 | `voc-business-bookkeeping` |
| 4 | `ext-career-office-software` | 办公软件综合应用 | Word/Excel/PPT 核心功能、引用与常用函数、母版、文件管理与信息安全 | `voc-it-pivot-table` |
| 5 | `ext-career-data-reasoning` | 资料分析与逻辑判断 | 增长率/比重/平均数、同比环比、充分必要、逆否命题、削弱加强、逻辑谬误 | `voc-it-pivot-table`、`voc-business-costing` |
| 6 | `ext-career-job-search` | 求职面试与职业适应 | 简历 STAR、面试准备与礼仪、offer 与合同、求职陷阱、入职适应、时间管理、职业规划 | `voc-business-complaint` |

## 5. 题型、题量与难度设计

### 5.1 设计口径

| 项目 | v1 种子题库 | 扩展题库（本轮） |
|---|---|---|
| 覆盖 | 6 星系 / 25 点 | 8 大类 / 48 点 |
| 每点题量 | 3 题 | 4 题 |
| 题型 | 2 单选 + 1 简答 | 2 单选 + 1 简答 + 1 多选 |
| 难度 | 1 basic + 2 standard | 1 basic + 3 standard |
| 合计 | 75 题 | 192 题 |
| 校验 | `_shared/tools/validate-bank.mjs`（0 error） | `extension/tools/validate-extension.mjs`（0 error） |
| ID | `qb-v1-<pointId>-NN` | `qb-v1-<extPointId>-NN`（同规则，全局不冲突） |

### 5.2 题型映射（参考牛客）

| 牛客题型/形态 | 本轮对应 | 说明 |
|---|---|---|
| 单选题 | `single`（v1 01/02 + 扩展 01/02） | 4 选项 A–D，答案唯一 |
| 多选题 | `multi`（扩展 04） | 题干明确“（多选）”，4 选项，2–3 个正确项，干扰项明确错误 |
| 简答/主观题 | `short`（v1 03 + 扩展 03） | 参考答案 + 分点评分要点，解析讲思路与易错点 |
| 算法/编程题 | 文本情境题（本轮） | 当前 App 题库结构无在线判题字段；本轮以单选/多选/简答考查编程与 SQL 概念，未来可加 `code`/`sql` 题型 |
| 行测 | `ext-career` 资料分析与逻辑判断等 | 控制在职教基础难度，不考高难行测与时政 |
| 笔试/面试真题 | 不复制，作为分类参考 | 所有题目原创；不使用外部题原文、截图、链接 |

### 5.3 答案分布与公平性

- 单选答案 A–D 按类别均衡：每个扩展类 12 道单选，目标 A/B/C/D 各 3 道；v1 各工作区 A/B/C/D 各 2 道（voc-it 为 A3/B3/C2/D2）。
- 多选正确项组合尽量分散（目标示例：AB、ACD、BC、BCD、AD、CD），避免全卷固定组合。
- 干扰项须对应真实易错点，不使用“以上都对/以上都不对”等组合选项；题干不依赖图片、不出现外部链接、不泄露答案。
- 涉及计算（电路、公差、成本、增长/占比、存储换算等）必须给出充分条件并核算；涉及安全/医疗/电气/焊接内容按审慎原则表述，避免危险操作建议。

## 6. 质量与验证流程

1. **分类先行**：先确定 8 大类 48 个扩展点及范围卡片（`extension/points/*.md`），写手在固定范围内出题，防止越界和重复；
2. **写手自检**：每点 4 题，写手先独立求解/验算，再落稿；检查答案唯一、干扰项错误、解析一致、格式与原创性；
3. **独立验证**：另一位未参与该点写作的验证者先只读题干与选项独立作答，再对照答案与解析，逐题写入 `extension/reports/verification/<pointId>.md`；发现问题交回原写手修复并复核；
4. **结构校验**：`extension/tools/validate-extension.mjs` 检查分类/字段/基线/选项/答案/ID/重复/禁用内容/链接/分布等，要求 0 error；
5. **汇总交接**：生成 `extension/bank/<categoryId>.json`、`extension/bank/vocational-extension.json`、`extension/reports/VALIDATION.md`、`extension/reports/SUMMARY.md`。

> 独立验证应覆盖全部 267 题（v1 75 + 扩展 192）；v1 验证记录在 6 个工作区的 `reports/verification/`，扩展验证记录在 `extension/reports/verification/`。

## 7. 目录与命令

```text
vocational/
  TAXONOMY.md                         # 本文件：分类、来源、映射与扩展方案
  extension/
    README.md                         # 扩展包使用说明
    taxonomy.json                     # 8 大类 / 48 点的机器可读定义
    points/<pointId>.md               # 48 个扩展知识点范围卡片（只读参考）
    tools/build-point-cards.mjs       # 由 taxonomy.json 生成范围卡片
    tools/validate-extension.mjs      # 扩展包结构校验 / 汇总生成
    bank/points/<pointId>.json        # 写手产出：每点 4 题
    bank/<categoryId>.json            # 校验器生成的分类汇总
    bank/vocational-extension.json    # 校验器生成的全量扩展汇总
    reports/VALIDATION.md             # 扩展包结构校验报告
    reports/verification/<pointId>.md # 独立验证记录
    reports/SUMMARY.md                # 扩展包交接总结
  voc-it/ ... voc-tourism/            # 6 个 v1 工作区（原契约不变）
```

```powershell
# v1 工作区校验（在各自工作区目录执行）
node ../../_shared/tools/validate-bank.mjs . --write-report --write-cluster

# 扩展包校验（任意目录执行）
node extension/tools/validate-extension.mjs --write-report --write-cluster
```

## 8. 后续扩展路线（本轮不做，供 v2 评估）

根据“职业教育有很多东西”的实际，以及牛客分类中尚未覆盖的职教岗位，建议后续按同样方法扩展：

- **汽车与交通服务**：汽车构造、维护保养、检测诊断、新能源汽车安全、交通服务礼仪；
- **建筑施工与安全**：建筑识图、施工工艺、安全防护、测量放线、绿色施工；
- **烹饪与营养**：食品安全、刀工火候、营养配餐、中西面点、厨房卫生；
- **幼儿保育与学前教育**：幼儿发展、卫生保健、游戏活动、家园沟通、安全防护；
- **现代农业与园艺**：作物栽培、病虫害防治、农机安全、农产品电商；
- **AI 应用与数字技能深化**：可执行 SQL/编程题、数据分析项目、AI 工作流与合规；
- **心理健康与社会服务**：基础心理支持、沟通陪伴、危机识别与转介、社工服务。

这些方向需要先补种子知识点与范围卡片，再按“写手自检 + 独立验证 + 结构校验”流程生产，不在本轮 v1 扩展包中强行加入未定义的内容。

## 9. 参考来源（访问日期：2027-01-01）

1. 牛客网 · 题库：<https://www.nowcoder.com/exam/company>
2. 牛客网 · 专项练习（软件开发方向）：<https://www.nowcoder.com/exam/intelligent?questionJobId=10&subTabName=intelligent_page>
3. 牛客网 · 专项练习新增产品、运营、行测、通信类题库：<https://www.nowcoder.com/discuss/353154807571619840>
4. 牛客网 · 2025 春招软件类笔试岗位攻略：<https://www.nowcoder.com/discuss/726108165896413184>
5. 公开整理（CSDN）· 互联网校招技术研发岗与非技术岗笔试准备方向：<https://blog.csdn.net/qq_33957603/article/details/136889691>

> 以上链接仅出现在分类研究文档中，用于说明分类依据；不进入任何面向学习者的题目字段。题目、选项、答案与解析均为原创。
