# 职业教育岗位分类与岗位画像（jobs-1.0）

> 日期：2027-01-01 · 岗位优先：12 个岗位大类 / 80 个具体岗位；每个岗位 24 道岗位专项题 + 3 门关联课程（72 题）+ A/B 两套岗位模拟卷（每套 40 题 / 100 分 / 90 分钟）。

> 选岗入口见 [../JOB-GUIDE.md](../JOB-GUIDE.md)；岗位专项题库 `bank/points/`、岗位题包 `bank/jobs/`、模拟卷 `mock-papers/`；验证记录 `reports/verification/`。

## 岗位大类总览

| 岗位大类 | familyId | 岗位数 | 岗位 |
|---|---|---:|---|
| 互联网与软件 | `fam-software` | 5 | 后端开发工程师（Python）、前端开发工程师、软件测试工程师、Python数据开发工程师、软件实施与技术支持工程师 |
| 网络与安全 | `fam-network` | 5 | 网络运维工程师、网络工程师（路由交换）、网络安全运维工程师、系统集成工程师、IT技术支持工程师 |
| 数据与人工智能 | `fam-data` | 5 | 数据分析师、大数据开发（ETL）工程师、数据采集工程师、BI与数据可视化工程师、数据运营专员 |
| 电子电气与自动化 | `fam-electrical` | 5 | 电气技术员、维修电工、PLC调试工程师助理、自动化设备调试员、变配电运维员 |
| 机械与汽车制造 | `fam-manufacturing` | 10 | 机械设计助理、机电设备维修员、装配调试员、设备巡检与质量检测员、机械工艺技术员、汽车机电维修技师、新能源汽车维修技师、汽车检测诊断师、汽车售后服务顾问、汽车配件管理员 |
| 财经与税务 | `fam-finance` | 5 | 出纳员、会计助理、成本核算员、税务申报专员、财务文员/财务共享专员 |
| 商贸与电商 | `fam-commerce` | 10 | 电商运营专员、网店客服主管、直播运营专员、电商内容运营、电商数据分析专员、销售代表、市场推广专员、品牌策划助理、客户经理、商务拓展专员 |
| 物流与供应链 | `fam-logistics` | 5 | 仓储管理员、物流调度员、配送主管助理、采购助理、供应链专员 |
| 健康照护与养老服务 | `fam-health` | 10 | 临床护士、社区护士、内科护士、外科护士、康复护理员、养老护理员、失智照护专员、老年康复辅助员、养老机构管理员、社区养老服务专员 |
| 旅游与酒店服务 | `fam-tourism` | 10 | 导游、旅行社计调员、景区服务专员、旅游顾问、研学旅行指导师、前厅接待员、客房服务员、餐饮服务员、宴会会议服务专员、礼宾与宾客关系专员 |
| 数字媒体与设计 | `fam-digital` | 5 | 平面设计师、电商美工、短视频剪辑师、新媒体编辑、UI设计助理 |
| 通用职能与商务支持 | `fam-support` | 5 | 行政文员、人力资源助理、客服专员、销售助理、商务文员 |

## 明细（按岗位大类）

### 互联网与软件（`fam-software`）

#### 后端开发工程师（Python）（`job-soft-backend`）

- **主方向**：软件技术（`soft`）；**别名**：Python后端、后端开发、服务端开发
- **岗位职责**：负责 Python 后端接口、业务逻辑和数据库访问的开发、调试与维护，参与需求评审、联调测试和线上问题排查。
- **核心技能**：Python编程、SQL与数据库、HTTP/REST基础、调试与日志、Git协作
- **证书/准入参考**：计算机等级考试（二级）、1+X Web/软件开发相关证书（如有）
- **成长路径**：初级后端开发 → 中级开发 → 技术负责人
- **关联课程（3 门，72 题）**：程序设计基础（Python）（`soft-prog`）、数据库应用（`soft-db`）、Web前端开发（`soft-web`）
- **岗位专项题**：24 题（`jobs/bank/points/job-soft-backend.json`）；**题包**：`jobs/bank/jobs/job-soft-backend.json`；**模拟卷**：`mock-soft-backend-a.json` / `-b.json`

#### 前端开发工程师（`job-soft-frontend`）

- **主方向**：软件技术（`soft`）；**别名**：Web前端、网页开发、前端开发
- **岗位职责**：负责网页和管理系统的页面结构、样式与交互开发，完成与后端接口联调和浏览器兼容调试。
- **核心技能**：HTML/CSS、JavaScript/DOM、响应式布局、接口联调、浏览器调试
- **证书/准入参考**：计算机等级考试、1+X Web前端开发证书（如有）
- **成长路径**：初级前端 → 中级前端 → 前端负责人
- **关联课程（3 门，72 题）**：Web前端开发（`soft-web`）、程序设计基础（Python）（`soft-prog`）、数据库应用（`soft-db`）
- **岗位专项题**：24 题（`jobs/bank/points/job-soft-frontend.json`）；**题包**：`jobs/bank/jobs/job-soft-frontend.json`；**模拟卷**：`mock-soft-frontend-a.json` / `-b.json`

#### 软件测试工程师（`job-soft-test`）

- **主方向**：软件技术（`soft`）；**别名**：测试工程师、功能测试、测试
- **岗位职责**：负责测试用例设计、功能测试、接口测试和缺陷跟踪，验证系统功能与质量。
- **核心技能**：测试用例设计、等价类/边界值、功能与接口测试、缺陷管理、SQL基础
- **证书/准入参考**：计算机等级考试、1+X 软件测试证书（如有）
- **成长路径**：测试助理 → 测试工程师 → 测试负责人
- **关联课程（3 门，72 题）**：程序设计基础（Python）（`soft-prog`）、数据库应用（`soft-db`）、Web前端开发（`soft-web`）
- **岗位专项题**：24 题（`jobs/bank/points/job-soft-test.json`）；**题包**：`jobs/bank/jobs/job-soft-test.json`；**模拟卷**：`mock-soft-test-a.json` / `-b.json`

#### Python数据开发工程师（`job-soft-pydata`）

- **主方向**：软件技术（`soft`）；**别名**：Python开发、数据开发、数据处理工程师
- **岗位职责**：负责业务数据的采集、清洗、统计与可视化开发，为运营和管理决策提供数据支持。
- **核心技能**：Python数据处理、Pandas/NumPy、SQL查询、数据清洗、图表与报表
- **证书/准入参考**：计算机等级考试、数据分析相关证书（如有）
- **成长路径**：数据开发助理 → 数据开发工程师 → 数据负责人
- **关联课程（3 门，72 题）**：程序设计基础（Python）（`soft-prog`）、Python数据分析（`data-python`）、SQL与数据仓库（`data-sql`）
- **岗位专项题**：24 题（`jobs/bank/points/job-soft-pydata.json`）；**题包**：`jobs/bank/jobs/job-soft-pydata.json`；**模拟卷**：`mock-soft-pydata-a.json` / `-b.json`

#### 软件实施与技术支持工程师（`job-soft-support`）

- **主方向**：软件技术（`soft`）；**别名**：实施工程师、技术支持、软件实施
- **岗位职责**：负责软件产品的部署实施、客户培训、使用答疑和现场/远程技术支持，协调处理系统使用问题。
- **核心技能**：数据库基础、Web/网络基础、部署与配置、客户沟通、问题排查
- **证书/准入参考**：计算机等级考试、1+X 软件实施/运维相关证书（如有）
- **成长路径**：实施助理 → 实施顾问 → 项目经理
- **关联课程（3 门，72 题）**：数据库应用（`soft-db`）、Web前端开发（`soft-web`）、计算机网络基础（`net-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-soft-support.json`）；**题包**：`jobs/bank/jobs/job-soft-support.json`；**模拟卷**：`mock-soft-support-a.json` / `-b.json`

### 网络与安全（`fam-network`）

#### 网络运维工程师（`job-net-ops`）

- **主方向**：计算机网络技术（`net`）；**别名**：网络运维、运维工程师、网络管理员
- **岗位职责**：负责网络设备、链路与机房的日常巡检、配置维护和故障处理，保障网络稳定运行。
- **核心技能**：TCP/IP与路由交换、交换机/路由器配置、网络排障、监控与巡检、文档记录
- **证书/准入参考**：计算机等级考试、网络运维/网络管理员相关证书（如有）
- **成长路径**：网络运维助理 → 网络运维工程师 → 运维主管
- **关联课程（3 门，72 题）**：计算机网络基础（`net-basic`）、路由与交换技术（`net-route`）、网络安全技术（`net-sec`）
- **岗位专项题**：24 题（`jobs/bank/points/job-net-ops.json`）；**题包**：`jobs/bank/jobs/job-net-ops.json`；**模拟卷**：`mock-net-ops-a.json` / `-b.json`

#### 网络工程师（路由交换）（`job-net-engineer`）

- **主方向**：计算机网络技术（`net`）；**别名**：网络工程师、路由交换工程师、网络实施
- **岗位职责**：负责局域网/广域网方案实施、VLAN、路由与访问控制等配置调试，以及网络优化。
- **核心技能**：子网划分、VLAN/STP、静态/动态路由、ACL/NAT、网络测试
- **证书/准入参考**：网络工程师/网络管理员相关证书（如有）
- **成长路径**：网络助理工程师 → 网络工程师 → 网络架构师
- **关联课程（3 门，72 题）**：计算机网络基础（`net-basic`）、路由与交换技术（`net-route`）、网络安全技术（`net-sec`）
- **岗位专项题**：24 题（`jobs/bank/points/job-net-engineer.json`）；**题包**：`jobs/bank/jobs/job-net-engineer.json`；**模拟卷**：`mock-net-engineer-a.json` / `-b.json`

#### 网络安全运维工程师（`job-net-security`）

- **主方向**：计算机网络技术（`net`）；**别名**：安全运维、网络安全、安全工程师
- **岗位职责**：负责网络安全设备与策略维护、漏洞排查、日志分析和安全事件应急处置。
- **核心技能**：防火墙/ACL、常见攻击与防护、加密与证书、日志分析、应急响应
- **证书/准入参考**：网络安全相关证书（如有）
- **成长路径**：安全运维助理 → 网络安全工程师 → 安全负责人
- **关联课程（3 门，72 题）**：网络安全技术（`net-sec`）、计算机网络基础（`net-basic`）、路由与交换技术（`net-route`）
- **岗位专项题**：24 题（`jobs/bank/points/job-net-security.json`）；**题包**：`jobs/bank/jobs/job-net-security.json`；**模拟卷**：`mock-net-security-a.json` / `-b.json`

#### 系统集成工程师（`job-net-integration`）

- **主方向**：计算机网络技术（`net`）；**别名**：系统集成、弱电工程师、集成实施
- **岗位职责**：负责服务器、网络、存储及弱电系统的集成实施、联调测试和交付验收。
- **核心技能**：网络与服务器基础、综合布线、系统部署、联调测试、项目文档
- **证书/准入参考**：系统集成/网络相关证书（如有）
- **成长路径**：集成助理 → 系统集成工程师 → 项目经理
- **关联课程（3 门，72 题）**：计算机网络基础（`net-basic`）、路由与交换技术（`net-route`）、网络安全技术（`net-sec`）
- **岗位专项题**：24 题（`jobs/bank/points/job-net-integration.json`）；**题包**：`jobs/bank/jobs/job-net-integration.json`；**模拟卷**：`mock-net-integration-a.json` / `-b.json`

#### IT技术支持工程师（`job-net-helpdesk`）

- **主方向**：计算机网络技术（`net`）；**别名**：IT支持、桌面运维、Helpdesk
- **岗位职责**：负责办公网络、终端设备与常用软件的安装配置、故障响应和用户支持。
- **核心技能**：Windows/网络基础、终端维护、故障排查、服务礼仪、工单记录
- **证书/准入参考**：计算机等级考试、1+X 运维/技术支持证书（如有）
- **成长路径**：IT支持 → IT技术支持工程师 → IT主管
- **关联课程（3 门，72 题）**：计算机网络基础（`net-basic`）、网络安全技术（`net-sec`）、Web前端开发（`soft-web`）
- **岗位专项题**：24 题（`jobs/bank/points/job-net-helpdesk.json`）；**题包**：`jobs/bank/jobs/job-net-helpdesk.json`；**模拟卷**：`mock-net-helpdesk-a.json` / `-b.json`

### 数据与人工智能（`fam-data`）

#### 数据分析师（`job-data-analyst`）

- **主方向**：大数据技术（`data`）；**别名**：数据分析、业务分析、数据分析师
- **岗位职责**：负责业务数据提取、清洗、指标计算与可视化分析，输出分析结论和报表。
- **核心技能**：SQL、Python/Pandas、指标体系、图表表达、业务分析
- **证书/准入参考**：数据分析/计算机等级相关证书（如有）
- **成长路径**：数据分析助理 → 数据分析师 → 数据分析负责人
- **关联课程（3 门，72 题）**：Python数据分析（`data-python`）、SQL与数据仓库（`data-sql`）、数据可视化与报表（`data-viz`）
- **岗位专项题**：24 题（`jobs/bank/points/job-data-analyst.json`）；**题包**：`jobs/bank/jobs/job-data-analyst.json`；**模拟卷**：`mock-data-analyst-a.json` / `-b.json`

#### 大数据开发（ETL）工程师（`job-data-etl`）

- **主方向**：大数据技术（`data`）；**别名**：ETL工程师、数据开发、数仓开发
- **岗位职责**：负责数据抽取、清洗转换、入库调度和数据质量检查，建设与维护数据仓库/数据管道。
- **核心技能**：SQL与数据仓库、Python/ETL、数据建模基础、调度与监控、数据质量
- **证书/准入参考**：大数据/数据库相关证书（如有）
- **成长路径**：ETL助理 → 数据开发工程师 → 数据平台负责人
- **关联课程（3 门，72 题）**：SQL与数据仓库（`data-sql`）、Python数据分析（`data-python`）、数据可视化与报表（`data-viz`）
- **岗位专项题**：24 题（`jobs/bank/points/job-data-etl.json`）；**题包**：`jobs/bank/jobs/job-data-etl.json`；**模拟卷**：`mock-data-etl-a.json` / `-b.json`

#### 数据采集工程师（`job-data-collector`）

- **主方向**：大数据技术（`data`）；**别名**：数据采集、爬虫工程师、采集开发
- **岗位职责**：负责网页/接口/设备数据采集、数据清洗与入库，维护采集任务与数据质量。
- **核心技能**：Python采集、HTTP/网络基础、数据处理、SQL入库、异常排查
- **证书/准入参考**：计算机等级考试、大数据相关证书（如有）
- **成长路径**：采集助理 → 数据采集工程师 → 数据负责人
- **关联课程（3 门，72 题）**：Python数据分析（`data-python`）、SQL与数据仓库（`data-sql`）、计算机网络基础（`net-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-data-collector.json`）；**题包**：`jobs/bank/jobs/job-data-collector.json`；**模拟卷**：`mock-data-collector-a.json` / `-b.json`

#### BI与数据可视化工程师（`job-data-bi`）

- **主方向**：大数据技术（`data`）；**别名**：BI工程师、数据可视化、报表工程师
- **岗位职责**：负责 BI 报表、仪表盘设计与数据可视化，将业务指标转化为可读的图表和报告。
- **核心技能**：SQL、图表选择、仪表盘设计、指标口径、数据故事
- **证书/准入参考**：数据分析/BI相关证书（如有）
- **成长路径**：BI助理 → BI工程师 → 数据产品负责人
- **关联课程（3 门，72 题）**：数据可视化与报表（`data-viz`）、SQL与数据仓库（`data-sql`）、Python数据分析（`data-python`）
- **岗位专项题**：24 题（`jobs/bank/points/job-data-bi.json`）；**题包**：`jobs/bank/jobs/job-data-bi.json`；**模拟卷**：`mock-data-bi-a.json` / `-b.json`

#### 数据运营专员（`job-data-ops`）

- **主方向**：大数据技术（`data`）；**别名**：数据运营、运营分析、业务数据专员
- **岗位职责**：负责运营数据的日常监控、活动复盘、指标跟踪和增长分析，支持业务决策。
- **核心技能**：数据分析、电商/运营指标、Excel/SQL、可视化、复盘表达
- **证书/准入参考**：数据分析相关证书（如有）
- **成长路径**：数据运营助理 → 数据运营专员 → 运营分析负责人
- **关联课程（3 门，72 题）**：数据可视化与报表（`data-viz`）、Python数据分析（`data-python`）、网店运营（`ecom-ops`）
- **岗位专项题**：24 题（`jobs/bank/points/job-data-ops.json`）；**题包**：`jobs/bank/jobs/job-data-ops.json`；**模拟卷**：`mock-data-ops-a.json` / `-b.json`

### 电子电气与自动化（`fam-electrical`）

#### 电气技术员（`job-elec-tech`）

- **主方向**：电气自动化技术（`elec`）；**别名**：电气技术员、电气助理工程师、设备电气员
- **岗位职责**：负责电气设备安装、调试、巡检和维护，按图施工并处理常见电气故障。
- **核心技能**：电工基础、电气识图、电机与拖动、PLC基础、安全用电
- **证书/准入参考**：低压电工证、维修电工职业技能等级证书（如有）
- **成长路径**：电气学徒 → 电气技术员 → 电气工程师
- **关联课程（3 门，72 题）**：电工电子技术（`elec-circuit`）、电机与电气控制（`elec-motor`）、PLC应用技术（`elec-plc`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elec-tech.json`）；**题包**：`jobs/bank/jobs/job-elec-tech.json`；**模拟卷**：`mock-elec-tech-a.json` / `-b.json`

#### 维修电工（`job-elec-maintenance`）

- **主方向**：电气自动化技术（`elec`）；**别名**：电工、维修电工、电气维修
- **岗位职责**：负责工厂/楼宇电气线路与设备的维修保养、故障排查和安全隐患整改。
- **核心技能**：低压电器、正反转控制、万用表/仪表、线路排查、电气安全
- **证书/准入参考**：低压电工证、维修电工职业技能等级证书（如有）
- **成长路径**：维修电工 → 高级维修电工 → 设备主管
- **关联课程（3 门，72 题）**：电机与电气控制（`elec-motor`）、电工电子技术（`elec-circuit`）、PLC应用技术（`elec-plc`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elec-maintenance.json`）；**题包**：`jobs/bank/jobs/job-elec-maintenance.json`；**模拟卷**：`mock-elec-maintenance-a.json` / `-b.json`

#### PLC调试工程师助理（`job-elec-plc`）

- **主方向**：电气自动化技术（`elec`）；**别名**：PLC调试、PLC助理工程师、自动化调试助理
- **岗位职责**：协助 PLC 程序调试、I/O 接线、参数设置和自动化设备联调，记录调试问题。
- **核心技能**：PLC基础、梯形图、传感器接线、变频器基础、调试记录
- **证书/准入参考**：PLC/自动化相关证书（如有）
- **成长路径**：PLC助理 → PLC调试工程师 → 自动化工程师
- **关联课程（3 门，72 题）**：PLC应用技术（`elec-plc`）、电机与电气控制（`elec-motor`）、传感器与检测技术（`mech-sensor`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elec-plc.json`）；**题包**：`jobs/bank/jobs/job-elec-plc.json`；**模拟卷**：`mock-elec-plc-a.json` / `-b.json`

#### 自动化设备调试员（`job-elec-automation`）

- **主方向**：电气自动化技术（`elec`）；**别名**：自动化调试、设备调试员、产线调试
- **岗位职责**：负责自动化产线/设备的安装调试、运行维护和故障处理，配合工艺优化。
- **核心技能**：电气控制、PLC/传感器、机械基础、设备调试、安全规程
- **证书/准入参考**：低压电工证、工业机器人/自动化相关证书（如有）
- **成长路径**：调试员 → 自动化工程师 → 设备主管
- **关联课程（3 门，72 题）**：PLC应用技术（`elec-plc`）、传感器与检测技术（`mech-sensor`）、电机与电气控制（`elec-motor`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elec-automation.json`）；**题包**：`jobs/bank/jobs/job-elec-automation.json`；**模拟卷**：`mock-elec-automation-a.json` / `-b.json`

#### 变配电运维员（`job-elec-substation`）

- **主方向**：电气自动化技术（`elec`）；**别名**：配电值班员、变配电运维、值班电工
- **岗位职责**：负责变配电设备巡视、倒闸操作辅助、运行记录和异常上报，落实安全规程。
- **核心技能**：配电系统、变压器/开关柜、安全工器具、运行记录、应急处置
- **证书/准入参考**：高压电工证/低压电工证（按岗位要求）
- **成长路径**：配电值班员 → 变配电运维工程师 → 运维主管
- **关联课程（3 门，72 题）**：电工电子技术（`elec-circuit`）、电机与电气控制（`elec-motor`）、PLC应用技术（`elec-plc`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elec-substation.json`）；**题包**：`jobs/bank/jobs/job-elec-substation.json`；**模拟卷**：`mock-elec-substation-a.json` / `-b.json`

### 机械与汽车制造（`fam-manufacturing`）

#### 机械设计助理（`job-mech-design`）

- **主方向**：机电一体化技术（`mech`）；**别名**：机械设计助理、绘图员、机械制图员
- **岗位职责**：负责机械零件/夹具的二维绘图、三维建模、尺寸标注和设计文档整理。
- **核心技能**：机械制图/CAD、公差配合、机械基础、三维建模基础、设计规范
- **证书/准入参考**：CAD/机械制图相关证书（如有）
- **成长路径**：绘图员 → 机械设计助理 → 机械设计师
- **关联课程（3 门，72 题）**：机械制图与CAD（`mech-drawing`）、机械基础（`mech-base`）、传感器与检测技术（`mech-sensor`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mech-design.json`）；**题包**：`jobs/bank/jobs/job-mech-design.json`；**模拟卷**：`mock-mech-design-a.json` / `-b.json`

#### 机电设备维修员（`job-mech-maintenance`）

- **主方向**：机电一体化技术（`mech`）；**别名**：机电维修、设备维修工、机修工
- **岗位职责**：负责机电设备的点检、润滑、维修和故障排除，保障设备正常运转。
- **核心技能**：机械基础、电气控制、传感器、故障诊断、维护记录
- **证书/准入参考**：维修电工/机修钳工相关证书（如有）
- **成长路径**：维修学徒 → 机电维修员 → 设备主管
- **关联课程（3 门，72 题）**：机械基础（`mech-base`）、传感器与检测技术（`mech-sensor`）、电机与电气控制（`elec-motor`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mech-maintenance.json`）；**题包**：`jobs/bank/jobs/job-mech-maintenance.json`；**模拟卷**：`mock-mech-maintenance-a.json` / `-b.json`

#### 装配调试员（`job-mech-assembly`）

- **主方向**：机电一体化技术（`mech`）；**别名**：装配工、装配钳工、调试员
- **岗位职责**：负责机械部件/整机的装配、调试、精度检查和现场安装。
- **核心技能**：机械识图、装配工艺、常用工具/量具、调试、安全操作
- **证书/准入参考**：装配钳工/机修钳工证书（如有）
- **成长路径**：装配工 → 装配调试员 → 装配主管
- **关联课程（3 门，72 题）**：机械制图与CAD（`mech-drawing`）、机械基础（`mech-base`）、传感器与检测技术（`mech-sensor`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mech-assembly.json`）；**题包**：`jobs/bank/jobs/job-mech-assembly.json`；**模拟卷**：`mock-mech-assembly-a.json` / `-b.json`

#### 设备巡检与质量检测员（`job-mech-inspection`）

- **主方向**：机电一体化技术（`mech`）；**别名**：质检员、巡检员、质量检测员
- **岗位职责**：负责设备/产品的巡检、测量与质量记录，发现异常并及时上报。
- **核心技能**：量具使用、公差检测、传感器基础、巡检流程、质量记录
- **证书/准入参考**：质检员/长度计量相关证书（如有）
- **成长路径**：巡检员 → 质量检测员 → 质量主管
- **关联课程（3 门，72 题）**：传感器与检测技术（`mech-sensor`）、机械基础（`mech-base`）、机械制图与CAD（`mech-drawing`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mech-inspection.json`）；**题包**：`jobs/bank/jobs/job-mech-inspection.json`；**模拟卷**：`mock-mech-inspection-a.json` / `-b.json`

#### 机械工艺技术员（`job-mech-process`）

- **主方向**：机电一体化技术（`mech`）；**别名**：工艺技术员、工艺助理、制造工艺
- **岗位职责**：负责机械加工/装配工艺文件执行、工装夹具配合、工艺改进与现场技术支持。
- **核心技能**：机械制图、工艺基础、加工设备、现场改善、质量意识
- **证书/准入参考**：机械加工/工艺相关证书（如有）
- **成长路径**：工艺助理 → 工艺技术员 → 工艺工程师
- **关联课程（3 门，72 题）**：机械制图与CAD（`mech-drawing`）、机械基础（`mech-base`）、传感器与检测技术（`mech-sensor`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mech-process.json`）；**题包**：`jobs/bank/jobs/job-mech-process.json`；**模拟卷**：`mock-mech-process-a.json` / `-b.json`

#### 汽车机电维修技师（`job-auto-mechanic`）

- **主方向**：汽车检测与维修技术（`auto`）；**别名**：汽车维修、机电维修技师、汽修技师
- **岗位职责**：负责汽车发动机、底盘、电气等系统的保养、维修和故障排除。
- **核心技能**：汽车构造、汽车电气、故障诊断、维修工具、安全操作
- **证书/准入参考**：汽车维修工职业技能等级证书（如有）
- **成长路径**：维修学徒 → 汽车机电维修技师 → 技术主管
- **关联课程（3 门，72 题）**：汽车构造（`auto-structure`）、汽车电气设备（`auto-elec`）、汽车故障诊断与维护（`auto-diag`）
- **岗位专项题**：24 题（`jobs/bank/points/job-auto-mechanic.json`）；**题包**：`jobs/bank/jobs/job-auto-mechanic.json`；**模拟卷**：`mock-auto-mechanic-a.json` / `-b.json`

#### 新能源汽车维修技师（`job-auto-nev`）

- **主方向**：汽车检测与维修技术（`auto`）；**别名**：新能源汽修、电动车维修、新能源维修
- **岗位职责**：负责新能源汽车常规维护、电气系统检查与故障诊断，遵守高压安全规范。
- **核心技能**：新能源汽车基础、高压安全、汽车电气、诊断设备、维护流程
- **证书/准入参考**：新能源汽车维修/低压电工相关证书（如有）
- **成长路径**：新能源维修助理 → 新能源维修技师 → 技术主管
- **关联课程（3 门，72 题）**：汽车电气设备（`auto-elec`）、汽车故障诊断与维护（`auto-diag`）、汽车构造（`auto-structure`）
- **岗位专项题**：24 题（`jobs/bank/points/job-auto-nev.json`）；**题包**：`jobs/bank/jobs/job-auto-nev.json`；**模拟卷**：`mock-auto-nev-a.json` / `-b.json`

#### 汽车检测诊断师（`job-auto-inspector`）

- **主方向**：汽车检测与维修技术（`auto`）；**别名**：汽车检测、诊断技师、二手车检测
- **岗位职责**：负责车辆检测、故障诊断、检测报告和维修建议，使用检测设备完成诊断。
- **核心技能**：汽车构造、检测设备、故障诊断、数据分析、检测报告
- **证书/准入参考**：汽车检测/维修相关证书（如有）
- **成长路径**：检测助理 → 汽车检测诊断师 → 技术专家
- **关联课程（3 门，72 题）**：汽车故障诊断与维护（`auto-diag`）、汽车构造（`auto-structure`）、汽车电气设备（`auto-elec`）
- **岗位专项题**：24 题（`jobs/bank/points/job-auto-inspector.json`）；**题包**：`jobs/bank/jobs/job-auto-inspector.json`；**模拟卷**：`mock-auto-inspector-a.json` / `-b.json`

#### 汽车售后服务顾问（`job-auto-service`）

- **主方向**：汽车检测与维修技术（`auto`）；**别名**：服务顾问、售后顾问、维修接待
- **岗位职责**：负责客户接待、维修需求确认、报价交车和售后跟踪，协调维修进度。
- **核心技能**：汽车基础知识、服务流程、客户沟通、工单/报价、投诉处理
- **证书/准入参考**：汽车维修/服务顾问相关证书（如有）
- **成长路径**：服务助理 → 售后服务顾问 → 服务经理
- **关联课程（3 门，72 题）**：汽车构造（`auto-structure`）、汽车电气设备（`auto-elec`）、汽车故障诊断与维护（`auto-diag`）
- **岗位专项题**：24 题（`jobs/bank/points/job-auto-service.json`）；**题包**：`jobs/bank/jobs/job-auto-service.json`；**模拟卷**：`mock-auto-service-a.json` / `-b.json`

#### 汽车配件管理员（`job-auto-parts`）

- **主方向**：汽车检测与维修技术（`auto`）；**别名**：配件管理员、配件仓管、汽车配件专员
- **岗位职责**：负责汽车配件入库、保管、盘点、领用和供应商对接，保障配件供应。
- **核心技能**：汽车构造基础、仓储管理、配件识别、库存盘点、ERP/台账
- **证书/准入参考**：仓储/汽车相关证书（如有）
- **成长路径**：配件员 → 配件主管 → 售后经理
- **关联课程（3 门，72 题）**：汽车构造（`auto-structure`）、汽车电气设备（`auto-elec`）、仓储与配送（`log-warehouse`）
- **岗位专项题**：24 题（`jobs/bank/points/job-auto-parts.json`）；**题包**：`jobs/bank/jobs/job-auto-parts.json`；**模拟卷**：`mock-auto-parts-a.json` / `-b.json`

### 财经与税务（`fam-finance`）

#### 出纳员（`job-acct-cashier`）

- **主方向**：大数据与会计（`acct`）；**别名**：出纳、资金专员、收银出纳
- **岗位职责**：负责现金/银行存款收付、票据管理、日记账登记与对账，办理报销和银行业务。
- **核心技能**：现金银行结算、票据审核、日记账、对账、财务制度
- **证书/准入参考**：初级会计职称/会计相关证书（如有）
- **成长路径**：出纳 → 资金专员 → 财务主管
- **关联课程（3 门，72 题）**：基础会计（`acct-basic`）、财务会计（`acct-finance`）、纳税实务（`acct-tax`）
- **岗位专项题**：24 题（`jobs/bank/points/job-acct-cashier.json`）；**题包**：`jobs/bank/jobs/job-acct-cashier.json`；**模拟卷**：`mock-acct-cashier-a.json` / `-b.json`

#### 会计助理（`job-acct-assistant`）

- **主方向**：大数据与会计（`acct`）；**别名**：会计助理、记账会计、会计
- **岗位职责**：协助记账凭证编制、账簿登记、发票管理和基础报表编制，完成会计日常事务。
- **核心技能**：借贷记账、凭证/账簿、发票管理、财务报表基础、财务软件
- **证书/准入参考**：初级会计职称（如有）
- **成长路径**：会计助理 → 会计 → 财务主管
- **关联课程（3 门，72 题）**：基础会计（`acct-basic`）、财务会计（`acct-finance`）、纳税实务（`acct-tax`）
- **岗位专项题**：24 题（`jobs/bank/points/job-acct-assistant.json`）；**题包**：`jobs/bank/jobs/job-acct-assistant.json`；**模拟卷**：`mock-acct-assistant-a.json` / `-b.json`

#### 成本核算员（`job-acct-cost`）

- **主方向**：大数据与会计（`acct`）；**别名**：成本会计、成本核算、成本专员
- **岗位职责**：负责材料、人工、制造费用归集与分配，核算产品成本和单位成本。
- **核心技能**：成本归集、费用分配、成本核算、存货盘点、报表分析
- **证书/准入参考**：初级会计职称（如有）
- **成长路径**：成本助理 → 成本会计 → 成本主管
- **关联课程（3 门，72 题）**：财务会计（`acct-finance`）、基础会计（`acct-basic`）、纳税实务（`acct-tax`）
- **岗位专项题**：24 题（`jobs/bank/points/job-acct-cost.json`）；**题包**：`jobs/bank/jobs/job-acct-cost.json`；**模拟卷**：`mock-acct-cost-a.json` / `-b.json`

#### 税务申报专员（`job-acct-tax`）

- **主方向**：大数据与会计（`acct`）；**别名**：税务专员、办税员、税务会计
- **岗位职责**：负责发票开具认证、各税种计算申报和税务资料归档，跟进涉税事项。
- **核心技能**：发票管理、增值税/所得税基础、纳税申报、税务风险、办税系统
- **证书/准入参考**：初级会计职称/税务相关证书（如有）
- **成长路径**：税务助理 → 税务专员 → 税务主管
- **关联课程（3 门，72 题）**：纳税实务（`acct-tax`）、基础会计（`acct-basic`）、财务会计（`acct-finance`）
- **岗位专项题**：24 题（`jobs/bank/points/job-acct-tax.json`）；**题包**：`jobs/bank/jobs/job-acct-tax.json`；**模拟卷**：`mock-acct-tax-a.json` / `-b.json`

#### 财务文员/财务共享专员（`job-acct-clerk`）

- **主方向**：大数据与会计（`acct`）；**别名**：财务文员、财务共享、财务助理
- **岗位职责**：负责财务单据审核、凭证整理、报销核对、数据录入和财务档案管理。
- **核心技能**：财务单据、报销审核、Excel、财务系统、档案管理
- **证书/准入参考**：会计/财务数字化相关证书（如有）
- **成长路径**：财务文员 → 财务共享专员 → 财务主管
- **关联课程（3 门，72 题）**：基础会计（`acct-basic`）、财务会计（`acct-finance`）、纳税实务（`acct-tax`）
- **岗位专项题**：24 题（`jobs/bank/points/job-acct-clerk.json`）；**题包**：`jobs/bank/jobs/job-acct-clerk.json`；**模拟卷**：`mock-acct-clerk-a.json` / `-b.json`

### 商贸与电商（`fam-commerce`）

#### 电商运营专员（`job-ecom-ops`）

- **主方向**：电子商务（`ecom`）；**别名**：网店运营、电商运营、店铺运营
- **岗位职责**：负责网店日常运营、商品上架、活动策划、数据监测和售后协同，提升店铺销量。
- **核心技能**：平台规则、商品运营、活动策划、数据分析、客户服务
- **证书/准入参考**：电子商务师/1+X 电商运营证书（如有）
- **成长路径**：运营助理 → 电商运营专员 → 运营经理
- **关联课程（3 门，72 题）**：电子商务基础（`ecom-basic`）、网店运营（`ecom-ops`）、网络营销与直播（`ecom-marketing`）
- **岗位专项题**：24 题（`jobs/bank/points/job-ecom-ops.json`）；**题包**：`jobs/bank/jobs/job-ecom-ops.json`；**模拟卷**：`mock-ecom-ops-a.json` / `-b.json`

#### 网店客服主管（`job-ecom-service`）

- **主方向**：电子商务（`ecom`）；**别名**：电商客服、客服主管、网店客服
- **岗位职责**：负责售前咨询、订单跟进、退换货处理和客户投诉，维护店铺评分和客户满意度。
- **核心技能**：商品知识、客服话术、售后流程、投诉处理、平台规则
- **证书/准入参考**：客服/电子商务相关证书（如有）
- **成长路径**：客服 → 客服主管 → 客服经理
- **关联课程（3 门，72 题）**：电子商务基础（`ecom-basic`）、网店运营（`ecom-ops`）、言语理解与表达（`career-lang`）
- **岗位专项题**：24 题（`jobs/bank/points/job-ecom-service.json`）；**题包**：`jobs/bank/jobs/job-ecom-service.json`；**模拟卷**：`mock-ecom-service-a.json` / `-b.json`

#### 直播运营专员（`job-ecom-live`）

- **主方向**：电子商务（`ecom`）；**别名**：直播运营、直播场控、直播助理
- **岗位职责**：负责直播选品、脚本、场控、互动和复购，跟踪直播数据并复盘优化。
- **核心技能**：直播流程、选品/排品、脚本话术、数据指标、合规
- **证书/准入参考**：直播电商/电子商务相关证书（如有）
- **成长路径**：直播助理 → 直播运营 → 直播负责人
- **关联课程（3 门，72 题）**：网络营销与直播（`ecom-marketing`）、网店运营（`ecom-ops`）、电子商务基础（`ecom-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-ecom-live.json`）；**题包**：`jobs/bank/jobs/job-ecom-live.json`；**模拟卷**：`mock-ecom-live-a.json` / `-b.json`

#### 电商内容运营（`job-ecom-content`）

- **主方向**：电子商务（`ecom`）；**别名**：内容运营、电商内容、图文运营
- **岗位职责**：负责商品内容策划、图文/短视频制作与发布、内容投放和用户互动。
- **核心技能**：内容策划、文案、短视频基础、平台规则、数据复盘
- **证书/准入参考**：新媒体/电子商务相关证书（如有）
- **成长路径**：内容助理 → 内容运营 → 内容负责人
- **关联课程（3 门，72 题）**：网络营销与直播（`ecom-marketing`）、网店运营（`ecom-ops`）、短视频与新媒体（`digi-video`）
- **岗位专项题**：24 题（`jobs/bank/points/job-ecom-content.json`）；**题包**：`jobs/bank/jobs/job-ecom-content.json`；**模拟卷**：`mock-ecom-content-a.json` / `-b.json`

#### 电商数据分析专员（`job-ecom-data`）

- **主方向**：电子商务（`ecom`）；**别名**：电商数据、运营数据分析、电商分析
- **岗位职责**：负责电商经营数据分析、指标看板、活动效果评估与运营建议。
- **核心技能**：电商指标、SQL/Excel、可视化、活动复盘、业务分析
- **证书/准入参考**：数据分析/电子商务相关证书（如有）
- **成长路径**：数据助理 → 电商数据分析师 → 运营分析负责人
- **关联课程（3 门，72 题）**：网店运营（`ecom-ops`）、数据可视化与报表（`data-viz`）、电子商务基础（`ecom-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-ecom-data.json`）；**题包**：`jobs/bank/jobs/job-ecom-data.json`；**模拟卷**：`mock-ecom-data-a.json` / `-b.json`

#### 销售代表（`job-mkt-sales`）

- **主方向**：市场营销（`mkt`）；**别名**：销售、业务员、销售专员
- **岗位职责**：负责客户开发、产品推介、报价谈判、合同签订和回款跟进，完成销售目标。
- **核心技能**：客户开发、产品介绍、报价谈判、合同/回款、客户维护
- **证书/准入参考**：营销/销售相关证书（如有）
- **成长路径**：销售助理 → 销售代表 → 销售经理
- **关联课程（3 门，72 题）**：市场营销基础（`mkt-basic`）、消费者行为分析（`mkt-consumer`）、销售与商务谈判（`mkt-sales`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mkt-sales.json`）；**题包**：`jobs/bank/jobs/job-mkt-sales.json`；**模拟卷**：`mock-mkt-sales-a.json` / `-b.json`

#### 市场推广专员（`job-mkt-promotion`）

- **主方向**：市场营销（`mkt`）；**别名**：市场推广、市场专员、活动执行
- **岗位职责**：负责市场活动策划执行、渠道推广、物料准备和活动数据复盘。
- **核心技能**：活动策划、推广执行、渠道合作、预算/物料、数据复盘
- **证书/准入参考**：市场营销相关证书（如有）
- **成长路径**：推广助理 → 市场推广专员 → 市场经理
- **关联课程（3 门，72 题）**：市场营销基础（`mkt-basic`）、消费者行为分析（`mkt-consumer`）、网络营销与直播（`ecom-marketing`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mkt-promotion.json`）；**题包**：`jobs/bank/jobs/job-mkt-promotion.json`；**模拟卷**：`mock-mkt-promotion-a.json` / `-b.json`

#### 品牌策划助理（`job-mkt-brand`）

- **主方向**：市场营销（`mkt`）；**别名**：品牌策划、品牌助理、品牌专员
- **岗位职责**：协助品牌定位、文案策划、内容传播和品牌活动执行，维护品牌形象。
- **核心技能**：品牌策划、文案创意、传播渠道、活动执行、效果评估
- **证书/准入参考**：营销/品牌相关证书（如有）
- **成长路径**：品牌助理 → 品牌策划 → 品牌经理
- **关联课程（3 门，72 题）**：市场营销基础（`mkt-basic`）、消费者行为分析（`mkt-consumer`）、网络营销与直播（`ecom-marketing`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mkt-brand.json`）；**题包**：`jobs/bank/jobs/job-mkt-brand.json`；**模拟卷**：`mock-mkt-brand-a.json` / `-b.json`

#### 客户经理（`job-mkt-account`）

- **主方向**：市场营销（`mkt`）；**别名**：客户经理、大客户经理、KA
- **岗位职责**：负责重点客户的维护、需求挖掘、方案沟通、续约和满意度管理。
- **核心技能**：客户关系、需求分析、方案/演示、商务谈判、客户满意度
- **证书/准入参考**：市场营销/客户管理相关证书（如有）
- **成长路径**：客户助理 → 客户经理 → 大客户经理
- **关联课程（3 门，72 题）**：销售与商务谈判（`mkt-sales`）、市场营销基础（`mkt-basic`）、消费者行为分析（`mkt-consumer`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mkt-account.json`）；**题包**：`jobs/bank/jobs/job-mkt-account.json`；**模拟卷**：`mock-mkt-account-a.json` / `-b.json`

#### 商务拓展专员（`job-mkt-bd`）

- **主方向**：市场营销（`mkt`）；**别名**：BD、商务拓展、渠道拓展
- **岗位职责**：负责新渠道/新客户拓展、商务洽谈、合作方案和合作伙伴关系维护。
- **核心技能**：市场拓展、商务谈判、合作方案、行业分析、关系维护
- **证书/准入参考**：营销/商务相关证书（如有）
- **成长路径**：商务助理 → 商务拓展专员 → 商务经理
- **关联课程（3 门，72 题）**：销售与商务谈判（`mkt-sales`）、市场营销基础（`mkt-basic`）、消费者行为分析（`mkt-consumer`）
- **岗位专项题**：24 题（`jobs/bank/points/job-mkt-bd.json`）；**题包**：`jobs/bank/jobs/job-mkt-bd.json`；**模拟卷**：`mock-mkt-bd-a.json` / `-b.json`

### 物流与供应链（`fam-logistics`）

#### 仓储管理员（`job-log-warehouse`）

- **主方向**：现代物流管理（`log`）；**别名**：仓管员、仓库管理员、仓储专员
- **岗位职责**：负责货物入库验收、储位管理、保管、盘点和出库复核，保持账实相符。
- **核心技能**：入库验收、储位管理、库存盘点、出库复核、仓储安全
- **证书/准入参考**：物流/仓储相关证书（如有）
- **成长路径**：仓管员 → 仓储主管 → 仓储经理
- **关联课程（3 门，72 题）**：物流基础（`log-basic`）、仓储与配送（`log-warehouse`）、供应链管理（`log-scm`）
- **岗位专项题**：24 题（`jobs/bank/points/job-log-warehouse.json`）；**题包**：`jobs/bank/jobs/job-log-warehouse.json`；**模拟卷**：`mock-log-warehouse-a.json` / `-b.json`

#### 物流调度员（`job-log-dispatch`）

- **主方向**：现代物流管理（`log`）；**别名**：调度员、运输调度、物流调度
- **岗位职责**：负责运输任务安排、车辆调度、在途跟踪和异常处理，保障配送时效。
- **核心技能**：调度流程、路线规划、运输单证、在途跟踪、异常处理
- **证书/准入参考**：物流管理相关证书（如有）
- **成长路径**：调度助理 → 物流调度员 → 调度主管
- **关联课程（3 门，72 题）**：仓储与配送（`log-warehouse`）、供应链管理（`log-scm`）、物流基础（`log-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-log-dispatch.json`）；**题包**：`jobs/bank/jobs/job-log-dispatch.json`；**模拟卷**：`mock-log-dispatch-a.json` / `-b.json`

#### 配送主管助理（`job-log-delivery`）

- **主方向**：现代物流管理（`log`）；**别名**：配送助理、站点助理、配送管理
- **岗位职责**：协助配送站点日常管理、配送员排班、订单分拣和时效/质量管理。
- **核心技能**：配送流程、分拣复核、人员排班、时效管理、客户沟通
- **证书/准入参考**：物流/供应链相关证书（如有）
- **成长路径**：配送助理 → 配送主管助理 → 站点主管
- **关联课程（3 门，72 题）**：仓储与配送（`log-warehouse`）、物流基础（`log-basic`）、数量关系与资料分析（`career-quant`）
- **岗位专项题**：24 题（`jobs/bank/points/job-log-delivery.json`）；**题包**：`jobs/bank/jobs/job-log-delivery.json`；**模拟卷**：`mock-log-delivery-a.json` / `-b.json`

#### 采购助理（`job-log-procurement`）

- **主方向**：现代物流管理（`log`）；**别名**：采购助理、采购专员、采购文员
- **岗位职责**：负责采购订单执行、询价比价、供应商跟进、到货对账和采购资料整理。
- **核心技能**：采购流程、询比价、合同/订单、供应商沟通、Excel
- **证书/准入参考**：采购/供应链相关证书（如有）
- **成长路径**：采购助理 → 采购专员 → 采购主管
- **关联课程（3 门，72 题）**：供应链管理（`log-scm`）、物流基础（`log-basic`）、基础会计（`acct-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-log-procurement.json`）；**题包**：`jobs/bank/jobs/job-log-procurement.json`；**模拟卷**：`mock-log-procurement-a.json` / `-b.json`

#### 供应链专员（`job-log-scm`）

- **主方向**：现代物流管理（`log`）；**别名**：供应链专员、供应链管理、计划专员
- **岗位职责**：负责需求计划、采购/库存/物流协同、供应商绩效和供应链数据分析。
- **核心技能**：供应链流程、需求预测、库存控制、供应商管理、数据分析
- **证书/准入参考**：供应链/物流相关证书（如有）
- **成长路径**：供应链助理 → 供应链专员 → 供应链经理
- **关联课程（3 门，72 题）**：供应链管理（`log-scm`）、仓储与配送（`log-warehouse`）、物流基础（`log-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-log-scm.json`）；**题包**：`jobs/bank/jobs/job-log-scm.json`；**模拟卷**：`mock-log-scm-a.json` / `-b.json`

### 健康照护与养老服务（`fam-health`）

#### 临床护士（`job-nurse-clinical`）

- **主方向**：护理（`nurse`）；**别名**：护士、临床护理、病房护士
- **岗位职责**：负责患者基础护理、病情观察、治疗配合、健康宣教和护理记录。
- **核心技能**：基础护理、生命体征、无菌技术、给药安全、护患沟通
- **证书/准入参考**：护士执业资格（按岗位准入要求）
- **成长路径**：护士 → 护师 → 主管护师
- **关联课程（3 门，72 题）**：基础护理技术（`nurse-basic`）、内科护理（`nurse-internal`）、外科护理（`nurse-surgical`）
- **岗位专项题**：24 题（`jobs/bank/points/job-nurse-clinical.json`）；**题包**：`jobs/bank/jobs/job-nurse-clinical.json`；**模拟卷**：`mock-nurse-clinical-a.json` / `-b.json`

#### 社区护士（`job-nurse-community`）

- **主方向**：护理（`nurse`）；**别名**：社区护理、社区护士、公卫护士
- **岗位职责**：负责社区居民健康档案、慢病随访、健康宣教、疫苗接种辅助和转诊协调。
- **核心技能**：社区护理、慢病管理、健康评估、健康教育、沟通协调
- **证书/准入参考**：护士执业资格（按岗位准入要求）
- **成长路径**：社区护士 → 社区护理主管 → 社区健康管理负责人
- **关联课程（3 门，72 题）**：基础护理技术（`nurse-basic`）、内科护理（`nurse-internal`）、老年照护（`elder-care`）
- **岗位专项题**：24 题（`jobs/bank/points/job-nurse-community.json`）；**题包**：`jobs/bank/jobs/job-nurse-community.json`；**模拟卷**：`mock-nurse-community-a.json` / `-b.json`

#### 内科护士（`job-nurse-internal`）

- **主方向**：护理（`nurse`）；**别名**：内科护理、内科护士、病房内科
- **岗位职责**：负责内科患者病情观察、用药护理、饮食活动指导和健康教育。
- **核心技能**：内科护理、慢病护理、病情观察、用药观察、健康宣教
- **证书/准入参考**：护士执业资格（按岗位准入要求）
- **成长路径**：内科护士 → 护师 → 内科护理主管
- **关联课程（3 门，72 题）**：内科护理（`nurse-internal`）、基础护理技术（`nurse-basic`）、外科护理（`nurse-surgical`）
- **岗位专项题**：24 题（`jobs/bank/points/job-nurse-internal.json`）；**题包**：`jobs/bank/jobs/job-nurse-internal.json`；**模拟卷**：`mock-nurse-internal-a.json` / `-b.json`

#### 外科护士（`job-nurse-surgical`）

- **主方向**：护理（`nurse`）；**别名**：外科护理、外科护士、手术室护士
- **岗位职责**：负责围手术期护理、伤口/引流观察、疼痛管理和术后康复指导。
- **核心技能**：围手术期护理、无菌操作、伤口观察、疼痛评估、康复指导
- **证书/准入参考**：护士执业资格（按岗位准入要求）
- **成长路径**：外科护士 → 护师 → 外科护理主管
- **关联课程（3 门，72 题）**：外科护理（`nurse-surgical`）、基础护理技术（`nurse-basic`）、内科护理（`nurse-internal`）
- **岗位专项题**：24 题（`jobs/bank/points/job-nurse-surgical.json`）；**题包**：`jobs/bank/jobs/job-nurse-surgical.json`；**模拟卷**：`mock-nurse-surgical-a.json` / `-b.json`

#### 康复护理员（`job-nurse-rehab`）

- **主方向**：护理（`nurse`）；**别名**：康复护理、康复护士、康复助理
- **岗位职责**：协助康复护理、体位转移、日常活动训练和照护指导，预防并发症。
- **核心技能**：基础护理、体位转移、康复训练、压疮预防、照护指导
- **证书/准入参考**：护士执业资格/康复护理相关证书（如有）
- **成长路径**：康复护理员 → 康复护士 → 康复护理主管
- **关联课程（3 门，72 题）**：基础护理技术（`nurse-basic`）、老年康复（`elder-rehab`）、老年照护（`elder-care`）
- **岗位专项题**：24 题（`jobs/bank/points/job-nurse-rehab.json`）；**题包**：`jobs/bank/jobs/job-nurse-rehab.json`；**模拟卷**：`mock-nurse-rehab-a.json` / `-b.json`

#### 养老护理员（`job-elder-caregiver`）

- **主方向**：智慧健康养老服务与管理（`elder`）；**别名**：养老护理、老年照护员、护理员
- **岗位职责**：负责老年人生活照料、饮食清洁、排泄照护、安全防护和情绪陪伴。
- **核心技能**：生活照护、饮食协助、清洁照护、防跌倒/压疮、沟通陪伴
- **证书/准入参考**：养老护理员职业技能等级证书（如有）
- **成长路径**：养老护理员 → 高级护理员 → 照护主管
- **关联课程（3 门，72 题）**：老年照护（`elder-care`）、老年康复（`elder-rehab`）、养老机构管理（`elder-admin`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elder-caregiver.json`）；**题包**：`jobs/bank/jobs/job-elder-caregiver.json`；**模拟卷**：`mock-elder-caregiver-a.json` / `-b.json`

#### 失智照护专员（`job-elder-dementia`）

- **主方向**：智慧健康养老服务与管理（`elder`）；**别名**：失智照护、认知症照护、认知症护理
- **岗位职责**：负责失智老年人的日常照护、沟通安抚、走失/误食/跌倒防范和照护者支持。
- **核心技能**：失智照护、沟通技巧、行为应对、安全环境、照护记录
- **证书/准入参考**：失智照护/养老护理相关证书（如有）
- **成长路径**：失智照护员 → 照护主管 → 照护顾问
- **关联课程（3 门，72 题）**：老年照护（`elder-care`）、老年康复（`elder-rehab`）、基础护理技术（`nurse-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elder-dementia.json`）；**题包**：`jobs/bank/jobs/job-elder-dementia.json`；**模拟卷**：`mock-elder-dementia-a.json` / `-b.json`

#### 老年康复辅助员（`job-elder-rehab`）

- **主方向**：智慧健康养老服务与管理（`elder`）；**别名**：康复辅助、老年康复、康复照护员
- **岗位职责**：协助老年人康复训练、体位转移、助行辅具使用和居家无障碍改造。
- **核心技能**：康复基础、转移技术、关节活动、辅具使用、安全防护
- **证书/准入参考**：康复辅助/养老护理相关证书（如有）
- **成长路径**：康复辅助员 → 康复照护师 → 康复主管
- **关联课程（3 门，72 题）**：老年康复（`elder-rehab`）、老年照护（`elder-care`）、基础护理技术（`nurse-basic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elder-rehab.json`）；**题包**：`jobs/bank/jobs/job-elder-rehab.json`；**模拟卷**：`mock-elder-rehab-a.json` / `-b.json`

#### 养老机构管理员（`job-elder-manager`）

- **主方向**：智慧健康养老服务与管理（`elder`）；**别名**：养老机构管理、养老院主管、养老运营
- **岗位职责**：负责养老机构运营、质量与安全管理、人员排班、服务评估和家属沟通。
- **核心技能**：机构管理、服务质量、风险防控、人员管理、政策标准
- **证书/准入参考**：养老机构管理/健康管理相关证书（如有）
- **成长路径**：主管助理 → 养老机构管理员 → 院长/负责人
- **关联课程（3 门，72 题）**：养老机构管理（`elder-admin`）、老年照护（`elder-care`）、老年康复（`elder-rehab`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elder-manager.json`）；**题包**：`jobs/bank/jobs/job-elder-manager.json`；**模拟卷**：`mock-elder-manager-a.json` / `-b.json`

#### 社区养老服务专员（`job-elder-community`）

- **主方向**：智慧健康养老服务与管理（`elder`）；**别名**：社区养老、居家养老专员、养老顾问
- **岗位职责**：负责社区养老需求评估、服务计划、资源链接、上门服务和活动组织。
- **核心技能**：需求评估、服务计划、资源协调、活动组织、档案管理
- **证书/准入参考**：养老服务/社会工作相关证书（如有）
- **成长路径**：社区养老专员 → 项目主管 → 社区养老负责人
- **关联课程（3 门，72 题）**：老年照护（`elder-care`）、养老机构管理（`elder-admin`）、老年康复（`elder-rehab`）
- **岗位专项题**：24 题（`jobs/bank/points/job-elder-community.json`）；**题包**：`jobs/bank/jobs/job-elder-community.json`；**模拟卷**：`mock-elder-community-a.json` / `-b.json`

### 旅游与酒店服务（`fam-tourism`）

#### 导游（`job-tour-guide`）

- **主方向**：旅游管理（`tour`）；**别名**：导游、全陪、地陪
- **岗位职责**：负责团队/散客导游服务、景点讲解、行程组织、安全提示和突发情况协助处理。
- **核心技能**：导游讲解、行程组织、服务礼仪、安全应急、文化知识
- **证书/准入参考**：导游资格证（按岗位准入要求）
- **成长路径**：实习导游 → 导游 → 金牌导游/领队
- **关联课程（3 门，72 题）**：导游业务（`tour-guide`）、旅游文化（`tour-culture`）、旅游政策与法规（`tour-policy`）
- **岗位专项题**：24 题（`jobs/bank/points/job-tour-guide.json`）；**题包**：`jobs/bank/jobs/job-tour-guide.json`；**模拟卷**：`mock-tour-guide-a.json` / `-b.json`

#### 旅行社计调员（`job-tour-operator`）

- **主方向**：旅游管理（`tour`）；**别名**：计调、旅行社计调、团队计调
- **岗位职责**：负责旅游线路报价、资源预订、行程确认、出团准备和团队跟踪协调。
- **核心技能**：线路设计、报价核算、资源预订、单证/合同、应急协调
- **证书/准入参考**：导游/旅行社相关证书（如有）
- **成长路径**：计调助理 → 计调员 → 计调主管
- **关联课程（3 门，72 题）**：导游业务（`tour-guide`）、旅游政策与法规（`tour-policy`）、旅游文化（`tour-culture`）
- **岗位专项题**：24 题（`jobs/bank/points/job-tour-operator.json`）；**题包**：`jobs/bank/jobs/job-tour-operator.json`；**模拟卷**：`mock-tour-operator-a.json` / `-b.json`

#### 景区服务专员（`job-tour-scenic`）

- **主方向**：旅游管理（`tour`）；**别名**：景区服务、景区讲解、游客中心
- **岗位职责**：负责景区游客接待、咨询导览、票务/检票、秩序维护和投诉协助处理。
- **核心技能**：景区服务、咨询导览、票务流程、秩序维护、应急处置
- **证书/准入参考**：导游/景区服务相关证书（如有）
- **成长路径**：景区服务员 → 景区服务主管 → 运营经理
- **关联课程（3 门，72 题）**：导游业务（`tour-guide`）、旅游文化（`tour-culture`）、旅游政策与法规（`tour-policy`）
- **岗位专项题**：24 题（`jobs/bank/points/job-tour-scenic.json`）；**题包**：`jobs/bank/jobs/job-tour-scenic.json`；**模拟卷**：`mock-tour-scenic-a.json` / `-b.json`

#### 旅游顾问（`job-tour-consultant`）

- **主方向**：旅游管理（`tour`）；**别名**：旅游顾问、旅游销售、门店顾问
- **岗位职责**：负责旅游产品咨询、线路推荐、报价签约、行前说明和售后跟进。
- **核心技能**：产品知识、客户咨询、报价签约、行程说明、售后跟进
- **证书/准入参考**：导游/旅游顾问相关证书（如有）
- **成长路径**：旅游顾问助理 → 旅游顾问 → 门店经理
- **关联课程（3 门，72 题）**：导游业务（`tour-guide`）、旅游文化（`tour-culture`）、旅游政策与法规（`tour-policy`）
- **岗位专项题**：24 题（`jobs/bank/points/job-tour-consultant.json`）；**题包**：`jobs/bank/jobs/job-tour-consultant.json`；**模拟卷**：`mock-tour-consultant-a.json` / `-b.json`

#### 研学旅行指导师（`job-tour-study`）

- **主方向**：旅游管理（`tour`）；**别名**：研学导师、研学旅行、研学指导师
- **岗位职责**：负责研学课程实施、行前准备、行程组织、安全管理和学生评价。
- **核心技能**：研学课程、活动组织、安全管理、讲解表达、评价反馈
- **证书/准入参考**：研学旅行指导师/导游相关证书（如有）
- **成长路径**：研学助教 → 研学指导师 → 研学项目负责人
- **关联课程（3 门，72 题）**：导游业务（`tour-guide`）、旅游文化（`tour-culture`）、旅游政策与法规（`tour-policy`）
- **岗位专项题**：24 题（`jobs/bank/points/job-tour-study.json`）；**题包**：`jobs/bank/jobs/job-tour-study.json`；**模拟卷**：`mock-tour-study-a.json` / `-b.json`

#### 前厅接待员（`job-hotel-front`）

- **主方向**：酒店管理与数字化运营（`hotel`）；**别名**：前台接待、酒店前台、前厅接待
- **岗位职责**：负责宾客迎送、预订/入住/退房办理、房态管理、问询和投诉处理。
- **核心技能**：预订/入住、房态管理、收银结账、服务礼仪、投诉处理
- **证书/准入参考**：酒店服务/前厅相关证书（如有）
- **成长路径**：前台接待 → 前厅主管 → 前厅经理
- **关联课程（3 门，72 题）**：前厅服务（`hotel-front`）、客房服务（`hotel-house`）、餐饮服务（`hotel-food`）
- **岗位专项题**：24 题（`jobs/bank/points/job-hotel-front.json`）；**题包**：`jobs/bank/jobs/job-hotel-front.json`；**模拟卷**：`mock-hotel-front-a.json` / `-b.json`

#### 客房服务员（`job-hotel-house`）

- **主方向**：酒店管理与数字化运营（`hotel`）；**别名**：客房服务、客房清扫、楼层服务员
- **岗位职责**：负责客房及公共区域清洁、布草更换、客用品补充、设备检查和安全报告。
- **核心技能**：客房清扫、铺床、布草管理、卫生消毒、安全报告
- **证书/准入参考**：客房服务相关证书（如有）
- **成长路径**：客房服务员 → 客房领班 → 客房主管
- **关联课程（3 门，72 题）**：客房服务（`hotel-house`）、前厅服务（`hotel-front`）、餐饮服务（`hotel-food`）
- **岗位专项题**：24 题（`jobs/bank/points/job-hotel-house.json`）；**题包**：`jobs/bank/jobs/job-hotel-house.json`；**模拟卷**：`mock-hotel-house-a.json` / `-b.json`

#### 餐饮服务员（`job-hotel-food`）

- **主方向**：酒店管理与数字化运营（`hotel`）；**别名**：餐厅服务员、餐饮服务、中餐服务员
- **岗位职责**：负责餐前准备、迎宾点菜、上菜服务、酒水服务、结账和餐后整理。
- **核心技能**：餐饮服务流程、点菜/上菜、酒水服务、结账、食品安全
- **证书/准入参考**：餐饮服务相关证书（如有）
- **成长路径**：餐饮服务员 → 餐厅领班 → 餐厅主管
- **关联课程（3 门，72 题）**：餐饮服务（`hotel-food`）、客房服务（`hotel-house`）、前厅服务（`hotel-front`）
- **岗位专项题**：24 题（`jobs/bank/points/job-hotel-food.json`）；**题包**：`jobs/bank/jobs/job-hotel-food.json`；**模拟卷**：`mock-hotel-food-a.json` / `-b.json`

#### 宴会会议服务专员（`job-hotel-banquet`）

- **主方向**：酒店管理与数字化运营（`hotel`）；**别名**：宴会服务、会议服务、宴会服务员
- **岗位职责**：负责宴会/会议场地布置、席位安排、服务流程执行和现场协调。
- **核心技能**：宴会布置、服务流程、礼仪、现场协调、安全卫生
- **证书/准入参考**：宴会/餐饮服务相关证书（如有）
- **成长路径**：宴会服务员 → 宴会领班 → 宴会主管
- **关联课程（3 门，72 题）**：餐饮服务（`hotel-food`）、前厅服务（`hotel-front`）、客房服务（`hotel-house`）
- **岗位专项题**：24 题（`jobs/bank/points/job-hotel-banquet.json`）；**题包**：`jobs/bank/jobs/job-hotel-banquet.json`；**模拟卷**：`mock-hotel-banquet-a.json` / `-b.json`

#### 礼宾与宾客关系专员（`job-hotel-guest`）

- **主方向**：酒店管理与数字化运营（`hotel`）；**别名**：礼宾员、宾客关系、GRO
- **岗位职责**：负责礼宾接待、行李/问询、宾客关系维护、VIP 服务和投诉协助。
- **核心技能**：礼宾服务、沟通礼仪、宾客关系、问题处理、信息协调
- **证书/准入参考**：酒店/礼宾相关证书（如有）
- **成长路径**：礼宾员 → 宾客关系主管 → 前厅经理
- **关联课程（3 门，72 题）**：前厅服务（`hotel-front`）、餐饮服务（`hotel-food`）、客房服务（`hotel-house`）
- **岗位专项题**：24 题（`jobs/bank/points/job-hotel-guest.json`）；**题包**：`jobs/bank/jobs/job-hotel-guest.json`；**模拟卷**：`mock-hotel-guest-a.json` / `-b.json`

### 数字媒体与设计（`fam-digital`）

#### 平面设计师（`job-digi-graphic`）

- **主方向**：数字媒体技术（`digi`）；**别名**：平面设计、视觉设计、设计师
- **岗位职责**：负责海报、品牌物料、宣传册等平面设计，完成排版、配色、图片处理和输出交付。
- **核心技能**：版式设计、色彩搭配、图像处理、字体创意、输出规范
- **证书/准入参考**：设计/Adobe相关证书（如有）
- **成长路径**：设计助理 → 平面设计师 → 设计主管
- **关联课程（3 门，72 题）**：设计基础（`digi-design`）、图像处理（`digi-image`）、短视频与新媒体（`digi-video`）
- **岗位专项题**：24 题（`jobs/bank/points/job-digi-graphic.json`）；**题包**：`jobs/bank/jobs/job-digi-graphic.json`；**模拟卷**：`mock-digi-graphic-a.json` / `-b.json`

#### 电商美工（`job-digi-ecommerce`）

- **主方向**：数字媒体技术（`digi`）；**别名**：电商美工、淘宝美工、视觉美工
- **岗位职责**：负责商品主图、详情页、活动海报和店铺视觉设计，提升页面转化。
- **核心技能**：电商视觉、主图/详情页、修图合成、版式、平台规范
- **证书/准入参考**：电商美工/设计相关证书（如有）
- **成长路径**：美工助理 → 电商美工 → 视觉主管
- **关联课程（3 门，72 题）**：图像处理（`digi-image`）、设计基础（`digi-design`）、短视频与新媒体（`digi-video`）
- **岗位专项题**：24 题（`jobs/bank/points/job-digi-ecommerce.json`）；**题包**：`jobs/bank/jobs/job-digi-ecommerce.json`；**模拟卷**：`mock-digi-ecommerce-a.json` / `-b.json`

#### 短视频剪辑师（`job-digi-video`）

- **主方向**：数字媒体技术（`digi`）；**别名**：短视频剪辑、剪辑师、视频剪辑
- **岗位职责**：负责短视频拍摄/剪辑、镜头组接、字幕音效、封面制作和导出交付。
- **核心技能**：剪辑流程、景别构图、运镜、字幕音效、封面/导出
- **证书/准入参考**：短视频/新媒体相关证书（如有）
- **成长路径**：剪辑助理 → 短视频剪辑师 → 视频主管
- **关联课程（3 门，72 题）**：短视频与新媒体（`digi-video`）、图像处理（`digi-image`）、设计基础（`digi-design`）
- **岗位专项题**：24 题（`jobs/bank/points/job-digi-video.json`）；**题包**：`jobs/bank/jobs/job-digi-video.json`；**模拟卷**：`mock-digi-video-a.json` / `-b.json`

#### 新媒体编辑（`job-digi-newmedia`）

- **主方向**：数字媒体技术（`digi`）；**别名**：新媒体编辑、新媒体运营、内容编辑
- **岗位职责**：负责新媒体账号内容策划、图文/短视频编辑、发布互动和数据复盘。
- **核心技能**：内容策划、文案编辑、新媒体平台、互动运营、数据复盘
- **证书/准入参考**：新媒体运营相关证书（如有）
- **成长路径**：新媒体助理 → 新媒体编辑 → 新媒体运营主管
- **关联课程（3 门，72 题）**：短视频与新媒体（`digi-video`）、设计基础（`digi-design`）、网络营销与直播（`ecom-marketing`）
- **岗位专项题**：24 题（`jobs/bank/points/job-digi-newmedia.json`）；**题包**：`jobs/bank/jobs/job-digi-newmedia.json`；**模拟卷**：`mock-digi-newmedia-a.json` / `-b.json`

#### UI设计助理（`job-digi-ui`）

- **主方向**：数字媒体技术（`digi`）；**别名**：UI设计、UI助理、界面设计
- **岗位职责**：协助界面原型、图标、组件和视觉规范设计，配合产品/开发完成交付。
- **核心技能**：界面设计、图标/组件、交互基础、设计规范、标注交付
- **证书/准入参考**：UI/交互设计相关证书（如有）
- **成长路径**：UI助理 → UI设计师 → 设计负责人
- **关联课程（3 门，72 题）**：图像处理（`digi-image`）、设计基础（`digi-design`）、短视频与新媒体（`digi-video`）
- **岗位专项题**：24 题（`jobs/bank/points/job-digi-ui.json`）；**题包**：`jobs/bank/jobs/job-digi-ui.json`；**模拟卷**：`mock-digi-ui-a.json` / `-b.json`

### 通用职能与商务支持（`fam-support`）

#### 行政文员（`job-career-admin`）

- **主方向**：通用职业能力（`career`）；**别名**：行政助理、行政文员、办公室文员
- **岗位职责**：负责公文与办公文书、会议组织、档案管理、办公用品和日常行政事务。
- **核心技能**：办公文书、会议/日程、档案管理、办公软件、沟通协调
- **证书/准入参考**：办公软件/行政管理相关证书（如有）
- **成长路径**：行政助理 → 行政文员 → 行政主管
- **关联课程（3 门，72 题）**：言语理解与表达（`career-lang`）、数量关系与资料分析（`career-quant`）、判断推理与职业素养（`career-logic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-career-admin.json`）；**题包**：`jobs/bank/jobs/job-career-admin.json`；**模拟卷**：`mock-career-admin-a.json` / `-b.json`

#### 人力资源助理（`job-career-hr`）

- **主方向**：通用职业能力（`career`）；**别名**：人事助理、HR助理、招聘助理
- **岗位职责**：协助招聘、入离职办理、员工档案、培训组织和考勤薪酬等日常人力资源工作。
- **核心技能**：招聘流程、员工关系、劳动法规基础、办公软件、沟通协调
- **证书/准入参考**：人力资源管理/相关职业技能证书（如有）
- **成长路径**：人事助理 → 人力资源专员 → HR主管
- **关联课程（3 门，72 题）**：言语理解与表达（`career-lang`）、数量关系与资料分析（`career-quant`）、判断推理与职业素养（`career-logic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-career-hr.json`）；**题包**：`jobs/bank/jobs/job-career-hr.json`；**模拟卷**：`mock-career-hr-a.json` / `-b.json`

#### 客服专员（`job-career-service`）

- **主方向**：通用职业能力（`career`）；**别名**：客服、客户服务、在线客服
- **岗位职责**：负责客户咨询、订单/售后问题处理、投诉跟进和客户满意度维护。
- **核心技能**：沟通表达、客服流程、投诉处理、情绪管理、系统录入
- **证书/准入参考**：客服/电子商务相关证书（如有）
- **成长路径**：客服 → 客服主管 → 客服经理
- **关联课程（3 门，72 题）**：网店运营（`ecom-ops`）、言语理解与表达（`career-lang`）、判断推理与职业素养（`career-logic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-career-service.json`）；**题包**：`jobs/bank/jobs/job-career-service.json`；**模拟卷**：`mock-career-service-a.json` / `-b.json`

#### 销售助理（`job-career-sales`）

- **主方向**：通用职业能力（`career`）；**别名**：销售助理、业务助理、销售文员
- **岗位职责**：协助销售订单、报价、合同、客户资料和回款跟进，支持销售团队日常事务。
- **核心技能**：销售流程、订单/合同、报价/回款、客户沟通、Excel
- **证书/准入参考**：营销/商务相关证书（如有）
- **成长路径**：销售助理 → 销售专员 → 销售主管
- **关联课程（3 门，72 题）**：销售与商务谈判（`mkt-sales`）、言语理解与表达（`career-lang`）、数量关系与资料分析（`career-quant`）
- **岗位专项题**：24 题（`jobs/bank/points/job-career-sales.json`）；**题包**：`jobs/bank/jobs/job-career-sales.json`；**模拟卷**：`mock-career-sales-a.json` / `-b.json`

#### 商务文员（`job-career-clerk`）

- **主方向**：通用职业能力（`career`）；**别名**：商务文员、商务助理、文秘
- **岗位职责**：负责商务文书、数据录入、合同档案、会议记录和跨部门事务协调。
- **核心技能**：商务文书、数据录入、档案管理、办公软件、沟通协调
- **证书/准入参考**：办公软件/商务相关证书（如有）
- **成长路径**：商务文员 → 商务主管 → 行政商务经理
- **关联课程（3 门，72 题）**：言语理解与表达（`career-lang`）、数量关系与资料分析（`career-quant`）、判断推理与职业素养（`career-logic`）
- **岗位专项题**：24 题（`jobs/bank/points/job-career-clerk.json`）；**题包**：`jobs/bank/jobs/job-career-clerk.json`；**模拟卷**：`mock-career-clerk-a.json` / `-b.json`

