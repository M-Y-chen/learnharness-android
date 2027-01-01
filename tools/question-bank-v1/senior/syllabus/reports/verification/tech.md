# 验证记录 · 计算机与逻辑（拓展方向）知识库（gks-tech）

- 验证者：gks-v-tech（独立验证会话 exp-tech-verifier；未参与“计算机与逻辑”首批 8 点写作、工具修改或文档撰写）
- 日期：2027-01-01
- 结论：通过（阻塞性问题 0 项；非阻塞建议与边界说明见“问题清单”，均已记录状态）
- 验证对象：`gks-tech`（`slug=tech`、`layer=extension`、`gextCategoryId=null`）首批 2 模块 / 8 点：`tech-data-algorithm`「数据、算法与程序」、`tech-network-information`「网络与信息系统」；来源为《普通高中信息技术课程标准（2017年版2020年修订）》（PDF 83 页，`sources/extracted/tech.txt`，`=== PAGE N ===` 为 PDF 物理页）。
- 同时复核：`plan.json`、`sources/manifest.json`、`sources/README.md`、`AUTHORING-GUIDE.md`、三个 `tools/*.mjs`、`knowledge.json`、`INDEX.md`、`subjects/*.md`（重点 `subjects/tech.md`）、`reports/VALIDATION.md`、`reports/COVERAGE.md`、`reports/EXPANSION-LOG.md`、`reports/EXPANSION-BACKLOG.md`、`README.md`、`reports/SUMMARY.md`、`reports/WORKLOG.md`，以及原 9 科/`extension/`/`graph/` 无回归。
- 写入边界：仅写本报告；临时脚本与测试副本全部位于 `%TEMP%\verify-tech\`，未写入 `senior/`；未修改 `data/`、`tools/`、`plan.json`、`sources/`、文档或其他验证报告。三工具由负责人要求的命令在正式目录复跑，生成物由工具重建。

## 覆盖核对

### 1. 来源、哈希与物理页

- 来源为教育部官方附件压缩包 `W020200603315372317586.zip`（38,598,043 字节，SHA-256 `30204dfd2357c6d6f3bd66e55538f1fbb62a952459aff9c0293e3e2d608d004f`，与 `manifest.officialNotice` 一致）。压缩包内第 11 份文件即信息技术课程标准；直接计算其成员 SHA-256 为 `4e1bf87d1d4903dae8624337cd87bbd947e7d5ef0a20658cc1e41f7ba1dfc677`。
- `sources/official/11.普通高中信息技术课程标准（2017年版2020年修订）.pdf`：1,506,563 字节，SHA-256 与上项及 `manifest.json` 完全一致；`pypdf` 读取为 **83 页**，与 `manifest.resources[information-tech].pdfPages=83` 一致；`tech.txt` 含 83 个 `=== PAGE N ===` 标记。
- 用 `pypdf` 直接按物理页抽查，确认：第 20 页为“模块1 数据与计算”导语与三部分；第 21 页为 1.1–1.8；第 22 页为教学提示（对比分析法、平均分析法、百钱买百鸡、顺序/选择/循环）；第 23 页为“模块2 信息系统与社会”导语；第 24 页为 2.1–2.8；第 25 页为信息安全教学提示；第 26 页为选必1 导语（含“数据结构应用”）；第 27 页为选必1 1.1–1.7（含迭代与递归）；第 28 页为“模块2 网络基础”导语；第 29 页为网络基础 2.1–2.8（含 SSL、IPsec、防火墙、bluetooth、NFC）；第 30 页为网络教学提示；第 31 页为网络学业要求与模块3导语；第 32 页含 3.6 全备份/增量备份/差异备份。数据点页码均落在 20–31 页范围内，未发现越界或错页。

### 2. 8 个点逐点对照（section / pages / 依据条目）

| # | 知识点（id） | 数据中的 `section` 要点 | `pages` | 课标实际位置与核对结果 |
|---:|---|---|---|---|
| 1 | 数据、信息与编码（`gks-tech-data-info`） | 必修1 数据与计算·数据与信息；1.1、1.2、1.4；教学提示见第 22 页 | PDF 第 20–22 页 | 核对通过。1.1、1.2、1.4 均在第 21 页；第 22 页教学提示含对比分析法、平均分析法与可视化；第 20 页为模块导语。`pages` 扩为 20–22 合理（覆盖导语、内容要求、教学提示三处）。仅 section 把 1.4 归在“数据与信息”下略宽（1.4 属“数据处理与应用”），见 N6；不是错页。 |
| 2 | 算法与算法描述（`gks-tech-algorithms`） | 必修1 数据与计算·算法与程序实现；1.6 | PDF 第 20–22 页 | 核对通过。1.6 在第 21 页；第 20 页模块导语含“算法与程序设计”；第 22 页教学提示含顺序/选择/循环与算法设计。三页对应合理。 |
| 3 | 程序设计基础与调试（`gks-tech-programming`） | 必修1 数据与计算·算法与程序实现；1.7 | PDF 第 21–22 页 | 核对通过。1.7 在第 21 页；第 22 页教学提示含程序设计活动、选课系统/小游戏与调试流程。 |
| 4 | 枚举与递归（`gks-tech-recursion-enumeration`） | 必修1·算法与程序实现（1.6、1.7）；选择性必修1 数据与数据结构·数据结构应用（1.7 迭代与递归） | PDF 第 21–22、27 页 | 核对通过。必修1 1.6/1.7 在第 21 页；第 22 页教学提示明列“枚举法中的‘百钱买百鸡’”；选必1 1.7 在第 27 页（排序、查找、迭代和递归、算法与数据结构关系）；选必1 模块名与“数据结构应用”见第 26 页。`pages` 合理。1.7 中“数据结构关系”仅作提示，未展开数据结构，见 N1。 |
| 5 | 计算机网络与 TCP/IP 协议（`gks-tech-network-protocols`） | 选择性必修2 网络基础·网络基本概念、网络协议与安全；2.1、2.3、2.4 | PDF 第 28–29 页 | 核对通过。第 28 页为模块导语（网络核心概念、发展历程、网络设备、网络命令、发现故障）；第 29 页为 2.1（网络历史/结构/类型/作用）、2.3（TCP/IP 与设备）、2.4（网络操作系统与命令）。分层、TCP/UDP、端口、命令等属于 2.3/2.4 的通行高中展开，见 N2；少数措辞见 N4。 |
| 6 | 网络设备、拓扑与传输介质（`gks-tech-network-devices`） | 选择性必修2 网络基础·网络基本概念、网络协议与安全；2.2、2.3 | PDF 第 29 页 | 核对通过。2.2（传输介质特性、影响传输质量的物理因素、拓扑结构与网络类型）与 2.3（网卡/交换机/路由器作用与原理）均在第 29 页。MAC、ARP、NAT、集线器等为通行展开，见 N2；NAT 措辞见 N5。 |
| 7 | 信息系统组成与功能（`gks-tech-information-systems`） | 必修2 信息系统与社会·信息系统组成与应用；2.2–2.5 | PDF 第 23–24 页 | 核对通过。第 23 页为模块导语（含“信息系统组成与应用”）；第 24 页为 2.2（组成/功能、计算机和移动终端原理）、2.3（物联网、传感与控制）、2.4（网络作用、组建小型无线网络、接入方式/带宽）、2.5（软件与开发网络应用）。第 23–24 页合理。蓝牙/NFC/RFID 等举例超出所引页，见 N3；2.1、2.8 不在本点，见 N1。 |
| 8 | 信息安全与信息社会责任（`gks-tech-information-security`） | 必修1·数据与信息（1.5 数据保护）；必修2·信息安全与信息社会责任（2.6、2.7）；选择性必修2·网络协议与安全（2.6） | PDF 第 21、24–25、29 页 | 核对通过。1.5 在第 21 页；2.6（负责任发布传播、道德与法律）、2.7（风险、安全防范技术、规范操作）在第 24 页；第 25 页安全教学提示（网络购物、公共场所 Wi-Fi、法律法规）；选必2 2.6（SSL/IPsec、简易防火墙、加密）在第 29 页。`pages` 合理。公式中备份分类来自第 32 页，见 N3；2.6 的“配置简易防火墙”实操侧见 N7。 |

**逐点结论**：8 个点的 `curriculumRef.section` 均能在课标中找到对应模块/条目；`pages` 均与内容要求和教学提示的实际物理页对应；未发现错页、错条目、把后续模块页码当作本点依据的“冒充页码”情况。`tech-data-algorithm` 的 `gks-tech-data-info` 将 `pages` 定为 20–22，与“导语＋1.1/1.2/1.4＋第 22 页教学提示”的实际引用结构一致，**合理**。

### 3. 两个新增模块与四个课标模块的覆盖/缺漏

新增模块目标覆盖（对 `plan.json` 的模块 summary 逐项核对）：

- `tech-data-algorithm`「数据、算法与程序」：4 点分别落“数据与信息/编码”“算法与描述”“程序设计基础/调试”“枚举与递归”，与模块摘要五项一一对应，4/4 点齐备、无重复。
- `tech-network-information`「网络与信息系统」：4 点分别落“计算机网络/TCP/IP”“网络设备/拓扑/介质”“信息系统组成与功能”“信息安全与信息社会责任”，与模块摘要一一对应，4/4 点齐备、无重复。

按来源课标模块逐条核对（首批为**节选覆盖**，不是四个课标模块的全量覆盖）：

| 来源模块 | 有落点的内容要求 | 未落地/仅部分落地 | 核对结论 |
|---|---|---|---|
| 必修1 数据与计算（1.1–1.8，p20–23） | 1.1、1.2、1.4（数据、信息与编码点）；1.6（算法点）；1.7（编程点、枚举与递归点）；1.5 的“数据保护”侧面（信息安全点） | 1.3（数字化学习过程）未覆盖；1.8（人工智能）未覆盖；1.5 的“选用工具处理数据、完成分析报告”未展开 | 首批已覆盖数据/编码、算法、编程、调试、递归与数据保护等主要条目；1.3/1.8 与 1.5 应用侧属缺漏，建议入 backlog（N1）。 |
| 必修2 信息系统与社会（2.1–2.8，p23–26） | 2.2（信息系统组成/功能、计算机与移动终端）、2.3（物联网/传感控制）、2.4（网络支撑、无线网络、设备、接入/带宽）、2.5（软件与网络应用开发）、2.6（负责任发布传播、道德法律）、2.7（风险与防范技术） | 2.1（信息社会特征、信息技术影响与发展趋势）未覆盖；2.8（搭建小型信息系统综合活动）未覆盖（该点 boundary 已明确“信息社会特征与综合搭建项目不在本点展开”） | 6/8 有落点，且 2.1/2.8 已在点位边界声明；“信息系统与信息安全”主题覆盖成立，但不应表述为必修2 全量覆盖（N1）。 |
| 选必1 数据与数据结构（1.1–1.7，p26–28） | 1.7（排序/查找、迭代与递归、算法与数据结构关系） | 1.1–1.6（数据价值、数组/链表、线性表、抽象数据类型、二叉树等）未覆盖，按 plan 列入后续批次；1.7 的“算法与数据结构关系”只作提示、未展开数据结构 | 与 plan“数据结构模块列入后续批次”一致；首批仅承接“迭代递归”链条，属预期范围；1.7 的完整性有限（N1）。 |
| 选必2 网络基础（2.1–2.8，p28–31） | 2.1（网络发展/结构/类型/作用）、2.2（传输介质/物理因素/拓扑/网络类型）、2.3（TCP/IP、网络设备）、2.4（网络操作系统与命令）、2.6（SSL/IPsec、防火墙、加密） | 2.5（常见网络服务、资源类型、生成与分享资源）未覆盖；2.7（物联网概念/发展历程/设备与工作原理）未按条目展开；2.8（物联网/“互联网+”应用、蓝牙/NFC 等）仅在必修2 2.3 的物联网举例层面触及，未按选必2 条目落点 | 5/8 有明确落点，另 2.7/2.8 属“举例触及”；网络设备、协议、安全主线完整；网络服务与物联网条目建议入 backlog（N1）。 |

**结论**：两个新增模块自身的目标覆盖完整；对四个来源课标模块属“按首批主题节选覆盖”。未覆盖项主要集中在 AI、数字化学习、信息社会特征、综合搭建、网络服务与物联网展开，以及按计划后置的数据结构/数据管理；这些不影响已落 8 点的准确性与定位，但应在 backlog 明确登记，并把 `scopeNote`/手册中的“覆盖”表述限定为“首批节选覆盖”（N1，非阻塞）。

### 4. `relatedGext` 全为 `[]` 的合理性与题组缺口

- `extension/taxonomy-plan.json` 只有 9 个高考科目类别（chinese/math/…/geography），共 162 个 `gext-*` 点；**不存在 tech/计算机类别**。`relatedGext` 的合法值只能是真实 `gext-*` 点，v1 题组不是 `gext-*`，不能写入。
- `senior-tech` v1 工作区确实有 5 个锚点（`senior-tech-network-layers`、`senior-tech-recursion-enumeration`、`senior-tech-propositional-logic`、`tech-syllogism`、`tech-logical-fallacies`），每点 3 题，共 15 题；其中网络分层、枚举与递归与新增点主题相近，但属于 v1 层，不能冒充 gext 映射。
- `EXPANSION-BACKLOG.md` 的 P2「计算机与逻辑·v1 题组映射」明确记录 5 个 v1 锚点、3 题/点、`relatedGext` 均为 `[]`、待设计 v1 映射字段或候选登记；P3「题目候选池」也登记了新增 8 点无映射。题组缺口已登记。
- 因此 8 点 `relatedGext=[]` **合理且是当前 schema 下唯一不编造映射的选择**；`layer: "extension"` 不适用 80% 关联率，是规则设计而非数据取巧。原 9 科仍执行 80% warning 校验（见“独立核验·工具测试”中的 36/46=78.3% 触发 warning 用例）；`audit` 对高考科目仍单独计算关联比例。未发现为通过校验而放松 9 科要求的迹象。

## 独立核验

### 1. 逐点知识内容核验

**（1）`gks-tech-data-info` 数据、信息与编码**：依据 1.1（数据与信息特征、数据编码基本方式）、1.2（数据/信息/知识关系、数据对生活影响）、1.4（数据采集、分析、可视化）与第 22 页教学提示（对比、平均分析法）。核验二进制位权、n 位状态数、1 B=8 bit、1 KB=1024 B、ASCII 7 位 128 字符、GB2312/GBK/Unicode(UTF-8)、乱码、位图分辨率/颜色深度、JPEG 有损/PNG 无损、声音采样/量化/声道、未压缩图像与音频数据量公式、柱/折/饼/散点图用途，均准确。数据与信息、信息与知识的区分采用通行高中教材口径；未发现事实错误。图像/声音编码细节、文件格式与数据量公式属课标字面之外的常见高中信息素养，点在 `examFocus` 与 `boundary` 已明确非高考必考、不推导压缩算法/信息熵，非阻塞（N2）。

**（2）`gks-tech-algorithms` 算法与算法描述**：依据 1.6 与第 22 页“顺序结构、选择结构和循环结构”。核验算法定义、有穷性/确定性/可行性、输入输出个数、自然语言/流程图/伪代码、起止/输入输出/处理/判断图框、单/双/多分支、当型与直到型、循环变量初始化/判断/更新、分支汇合、唯一入口出口、手工跟踪验证，均准确。流程图符号与当型/直到型属 1.6 的通行展开；`boundary` 明确不要求形式化证明与渐近复杂度，非阻塞（N2）。

**（3）`gks-tech-programming` 程序设计基础与调试**：依据 1.7 与第 22 页教学提示。逐项核验 Python 示例：`input()` 返回字符串、`int()`/`float()` 转换、`print()`、`=` 与 `==`、`if/elif/else`、缩进、`for ... in range(1, n+1)` 取 1..n、`while` 更新条件变量、列表索引从 0 起、函数参数与返回值、语法/运行时/逻辑错误、断点/输出中间变量/单步、正常/边界/特殊数据、循环不变计算外提。未发现语法或语义错误；示例语言在 `boundary` 明确为“以 Python 为例”，非课标字面指定语言，属通行展开（N2）。示例把 `sum` 用作累加变量，会遮蔽 Python 内置 `sum`，属可选教学风格改进（N8）。

**（4）`gks-tech-recursion-enumeration` 枚举与递归**：依据必修1 1.6/1.7、第 22 页“百钱买百鸡”、选必1 1.7（第 27 页）。核验枚举定义、候选范围/检验条件、不重不漏、“百钱买百鸡”枚举公鸡/母鸡后由总数求小鸡再验总价的思路、缩小枚举范围；递归定义、终止条件与递推关系、0!=1、n!=n×(n−1)!、斐波那契 F(1)=F(2)=1、汉诺塔、调用栈保存返回地址/局部变量、后进先出、递归过深、重复子问题；迭代与递归互转、阶乘/累乘、树遍历适用性；冒泡/选择/插入排序、二分查找（有序、可索引、每次减半）、快速/归并排序分治，均准确。枚举来自第 22 页教学提示（非内容要求字面），调用栈、快排/归并、二分查找属选必1 1.7 的常见高中展开；`boundary` 排除回溯/DP/严格复杂度证明，非阻塞（N2）；1.7“算法与数据结构关系”只作提示，数据结构后置（N1）。

**（5）`gks-tech-network-protocols` 计算机网络与 TCP/IP 协议**：依据 2.1/2.3/2.4（p29）与第 28 页导语。核验 LAN/MAN/WAN、网络功能与演进、TCP/IP 四层（应用/传输/网际/网络接口）、逐层封装/解封装、IP 无连接尽力而为、ICMP 差错/探测、ARP 局域网 IP→MAC、IPv4 32 位点分十进制、IPv6 128 位、DNS、TCP 三次握手/确认重传/四次挥手、UDP 无连接低开销、HTTP/HTTPS/FTP/SMTP/POP3/IMAP、端口 80/443/21/25/110/143/53、ipconfig/ping/tracert/nslookup、TTL、故障排查顺序（本机—网关—公网—域名）、网络操作系统，均准确；端口与命令已与 Windows 通行默认值核对。TCP 握手、端口号、IPv4/IPv6、DNS、具体命令属 2.3/2.4 的通行高中展开（N2）；`boundary` 明确不推导拥塞控制/路由算法。措辞上“Linux 下名称不同”过于概括，见 N4；“确认与重传保证按序到达”略简，见 N4。

**（6）`gks-tech-network-devices` 网络设备、拓扑与传输介质**：依据 2.2/2.3（p29）。核验双绞线/同轴/光纤（单模多模）/无线电波/微波/红外、Wi-Fi/蓝牙/移动通信、带宽 bit/s、介质/距离/噪声/拥塞、总线/星/环/网状拓扑优缺点、LAN 星型/交换式扩展星型与 WAN 网状/部分网状、网卡、MAC 48 位 6 组两位十六进制、交换机数据链路层按 MAC 表转发帧/隔离冲突域、集线器物理层共享带宽、路由器网络层按 IP/路由表转发、家用路由器集成交换/无线/NAT、同 LAN ARP+交换机、跨网段默认网关逐跳、IP 端到端/MAC 逐段，均准确。MAC 格式、ARP、集线器、NAT、单模多模等属 2.2/2.3 通行展开（N2）；`boundary` 排除 CSMA/CD、转发算法、RIP/OSPF 计算、电气参数与熔接。NAT 场景下 IP 不总是端到端不变，见 N5。

**（7）`gks-tech-information-systems` 信息系统组成与功能**：依据 2.2–2.5（p24）与第 23 页导语。核验信息系统五要素（人、硬件、软件、数据、网络）、采集/存储/处理/传输/应用、硬件五部件（运算器、控制器、存储器、输入、输出）、CPU=运算器+控制器、系统/应用软件、存储程序与程序控制、取指/译码/执行、移动终端处理芯片/存储/通信/传感器/触摸屏/移动 OS、传感器（物理量→电/数字信号）、控制器判断、执行器动作、物联网接入（Wi-Fi/蓝牙/NFC/RFID/移动通信）、智能家居/智慧农业/车联网/校园一卡通、网络支撑（路由器/交换机/无线 AP、接入方式/带宽/时延/稳定性）、OS/DBMS/应用软件、需求分析→界面→数据→测试→发布、低代码/可视化平台、易用性/安全/合规，均准确。五部件、存储程序、低代码属 2.2/2.5 通行展开（N2）；蓝牙/NFC 等举例在来源第 29 页（选必2 2.8），见 N3。未把 2.1/2.8 写进本点，且 `boundary` 明确排除（N1）。

**（8）`gks-tech-information-security` 信息安全与信息社会责任**：依据 1.5（p21）、2.6/2.7（p24）、第 25 页教学提示、选必2 2.6（p29）。核验 CIA 三要素、病毒/勒索/钓鱼/口令泄露/公共 Wi-Fi 窃听/数据泄露/误删/硬件故障、合法正当必要原则、敏感信息与备份、口令强度与多因素认证、最小权限、对称（同一密钥）/非对称（公钥加密或验签、私钥解密或签名）、哈希/校验码完整性、终端防护/补丁/官方渠道/锁屏、SSL/TLS 与应用层、HTTPS、TLS 为 SSL 后继、IPsec 网络层与 VPN、SSL/TLS 与 IPsec 层次区别、防火墙规则过滤及局限、网络言行/知识产权/不造谣不传谣/数字足迹/账号泄露应急处置、网络安全法/数据安全法/个人信息保护法，均准确。CIA、对称/非对称、哈希、TLS/IPsec 细节属 2.6/2.7 的通行展开（N2）；备份三分类来自第 32 页，见 N3；“WPA2/WPA3 加密”措辞见 N5；“会配置简易防火墙”的实操侧见 N7。`boundary` 排除密码算法数学原理、密钥协商、防火墙规则语法、渗透测试/攻击技术、司法裁判，范围有界。

### 2. 例子、术语与“高考必考”定位

- 例子均可溯源或属通行教材例子：百钱买百鸡（第 22 页教学提示）、阶乘/斐波那契/汉诺塔、冒泡/选择/插入/快排/归并、二分查找、TCP/IP 分层与默认端口、Windows 网络命令、双绞线/同轴/光纤/无线、四种拓扑、集线器/交换机/路由器、电子商务/网络订票/教务管理、智能家居/智慧农业/车联网/校园一卡通、三家法律名称，未发现编造或时代错置。
- 术语总体规范准确；仅发现若干可选精度改进（N4、N5、N8），不改变核心知识正确性。
- **未把拓展方向写成高考必考**：8 个点 `examFocus` 均以“本方向不属于统一高考 9 科必考范围，可用于信息素养培养、学业水平考试或校本拓展”开头（8/8，逐点核对）；`plan.json` 的 `scopeNote`、`subjects/tech.md`、`README.md`、`reports/SUMMARY.md`、`EXPANSION-LOG.md`、`EXPANSION-BACKLOG.md`、`AUTHORING-GUIDE.md` 均反复标注“非统一高考 9 科必考范围”“不得包装为高考必考”。未发现“押题/保分/保证得分”类表述或内部校审口吻。
- **未超纲到大学水平**：递归调用栈、快排/归并、TCP 握手/端口、加密/哈希等虽超课标字面，但均属常见高中信息素养或选必1/选必2 的合理展开；`boundary` 已排除信息熵、复杂度严格证明、拥塞控制/路由算法推导、密码算法数学原理、渗透测试、数据库/SQL 手册等大学或工程内容。按“拓展方向、非高考必考、有边界”的定位，**不构成阻塞**，列入 N2 边界说明。
- **与既有 9 科重复**：将 8 点 `knowledge` 全部要点与 9 科 404 点全部要点做 24 字符滑窗比对，**未命中任何与 9 科要点共享 ≥24 字符的片段**；方向内容（数据编码、算法与程序、网络协议/设备、信息系统、信息安全）与 9 科知识层无实质重复。方向名含“逻辑”，但首批未纳入形式逻辑，`plan.scopeNote`、`AUTHORING-GUIDE` §9、`EXPANSION-BACKLOG` P2 均明确“形式逻辑待补权威来源后另批”，不存在冒充逻辑内容已完成的问题（N9 为非阻塞提示）。

### 3. schema / 合规核验

- **字段一致性**：8 点的字段集合与 9 科完全一致：`id,title,curriculumRef,contentRequirements,knowledge,formulas,methods,commonMistakes,examFocus,relatedGext,boundary`（11 个，均有）；两个模块顶层字段也与 9 科一致：`schemaVersion,syllabusVersion,subjectId,moduleId,moduleTitle,points`（6 个，均有）。无新增/缺失字段，无 `sourceId`、`layer` 等点位级字段误入。
- **数量/条数**：两模块各 4 点（≥`minPointsPerModule=4`），全方向 8 点（=target 8）；每点 `contentRequirements` 3–4 条（限 2–4）、`knowledge` 3–4 块（限 2–5）、每块 2–4 条（限 2–6）、全点 10–11 条（≥6）、`methods` 3–4 条（限 2–4）、`commonMistakes` 3 条（限 1–3）、`formulas` 4–5 条；核心知识字数（含块标题与要点）724–798 字/点（≥320，远高于 220 下限），无 warning。
- **标题/ID/定位**：`subjectId=gks-tech`、`moduleId` 与 `plan.json` 一致、`moduleTitle` 与计划一致；8 个 `id` 均为 `gks-tech-<kebab>`，全局/方向内唯一；8 个标题 4–15 字、方向内唯一；方向与模块定位在 `scopeNote`、`examFocus`、手册中清晰。`schemaVersion=1`、`syllabusVersion=gks-1.0`。
- **`curriculumRef`**：`section` 均非空且能在课标定位；`pages` 均以 `PDF` 开头、含“页”、数值 20–31 且 ≤83；无倒序；逐点页码与物理页核对通过（见上表）。
- **`relatedGext`**：均为 `[]`；合法、非重复、不超 3 个；理由与题组缺口见“覆盖核对”第 4 节。
- **禁止项**：对 8 点全部字段扫描，无 `http(s)://`/`www.`、无 Markdown/HTML 图片、无 `TODO/TBD/待补充/待完善/PLACEHOLDER/占位`、无 `§`、无“答案/解析/故选/选项 A–D/正确答案”类题目答案、无 `qb-v1-`/`gext-*` 题目 ID、无“第 N 题/单选/多选/例题”、无“满分/分值/押题/保分/保证得分”、无“这题有误/待核实/待确认”等内部口吻。检索到的“解析”仅为“域名解析”，非题目解析。
- **原创/无整段照抄**：以 `tech.txt` 为源做最长公共子串检测，8 点 **knowledge 要点** 与源文共享片段均 <14 字符（未达到检测阈值）；`contentRequirements` 最长公共片段 22 字符（“了解数据采集、分析和可视化表达的基本方法，能根据…”），属对 1.4 要求的转述加补充，不是整段照抄；`methods/commonMistakes/examFocus/boundary/formulas` 未出现 ≥14 字符照抄。全库精确长句重复仅见原 9 科数学、英语已有的 4 条（与本次扩充无关），tech 无重复。
- **占位/待补**：数据本体无占位；生成手册中“基准题组：待补/暂无直接对应 gext 题组”为未映射状态的有意展示，且已在 `COVERAGE.md`、`BACKLOG.md` 与手册说明，不构成 TODO 占位。

## 工具扩展、无回归与生成物数字

### 1. 工具与计划改动的代码审阅

- `validate-syllabus.mjs`：改为按 `layer !== "extension"` 识别高考科目，并强制 `gaokaoSubjects.length === 9`；新增 `allSubjects.length >= 9`、非法 `layer`（仅允许省略/`gaokao`/`extension`）报错、`gextCategoryId` 对扩展方向必须为 `null`、对高考科目必须真实存在、目标点数和按全部方向汇总、slug/id 唯一性检查；`checkPoint` 的字段/字数/条数/页码/ID/标题/`relatedGext` 存在性检查**未放宽**；`relatedGext` 类别归属对高考科目仍强制，只有扩展方向放行“任意真实 gext 点”（当前为 `[]`）；80% 关联率 warning 仅对非扩展方向生效，且 `--write-report` 的说明如实声明该例外。页码上限仍取 `manifest.resources[].pdfPages`（tech 83），不是硬编码旧页数。
- `build-syllabus.mjs`：在保留原 9 科路径的同时，为扩展方向输出“高中拓展方向知识手册”、`方向范围`、`考查与应用方式`、`0/N` 题组映射说明；`layer` 写入 `knowledge.json`；`totals` 增加 `gaokaoSubjects/extensionDirections`；`INDEX.md`、`COVERAGE.md` 增加“层次/拓展方向”列与说明；9 科来源文本改由 `data.source.extractedText` 取（对 9 科等于原路径），其余 9 科输出逻辑未改。
- `audit-syllabus.mjs`：由“恰好 10 份 PDF / 9 科 / 9 份报告”改为“至少保留 10 份必需来源、9 门高考科目、验证报告数=方向数”；新增非法 `layer` 检查、扩展方向 `gextCategoryId` 与 80% 关联率例外；对高考科目的 `relatedGext` 跨学科检查、来源哈希/字节数、生成物点数/ID、报告结论与关键词检查均保留；`requiredResourceIds` 确保原 10 份不可被替换。
- 审阅结论：数据驱动改动**没有降低原 9 科的字段、数量、页码、来源、关联题组与验证报告要求**；扩展方向只获得规则明示的 `relatedGext` 空值与 80% 例外。审核中另发现一个非阻塞工具建议：`audit` 本身未直接校验 `plan.sourceResourceId` 存在性（`validate` 已校验；本次 10 个方向均真实存在），见 N12。

### 2. 负向与回归测试（均在 `%TEMP%\verify-tech\test-root` 独立副本；正式目录未污染）

**基线与原 9 科无回归**

- 副本基线 `validate-syllabus.mjs`：`PASS（0 error），warning 0`，10 个方向、8 个 tech 点、9 科 381/396 关联、162 组；与正式目录预检一致。
- 副本运行新版 `build-syllabus.mjs`：成功生成 10 份手册；**9 科手册与开工备份 9/9 字节级一致**；`knowledge.json` 中 9 个高考科目的对象与备份**9/9 完全一致（仅新增 `layer:"gaokao"` 字段）**；新 `totals` 为 10 方向/67 模块/404 点/目标 366/关联 381（94.3%）/162 组/810 题，9 科本身仍 396 点、381 关联。
- 正式目录最终运行后复核：9 科手册与备份仍 9/9 一致（见下“最终三工具结果”与“哈希核对”）。

**校验器负向与告警用例：16/16 预期满足**

| 用例（副本改动） | 预期/实际结果 |
|---|---|
| baseline-all | exit 0，PASS（0 error），warning 0；tech 8/8、2/2、0/8、0 组 |
| math-marked-extension（把数学 `layer` 改为 `extension`） | exit 1：`高考科目应保持 9 门（layer 非 extension），实际 8`；另报 `math 为拓展方向，gextCategoryId 应为 null` |
| tech-illegal-layer（tech `layer=elective`） | exit 1：`layer 仅允许省略、gaokao 或 extension（非法：tech）`、`实际 10`、`gextCategoryId 不存在`；并触发 0/8 关联率 warning 1 |
| tech-gextCategoryId-non-null（`gext-math`） | exit 1：`tech 为拓展方向，gextCategoryId 应为 null` |
| tech-page-out-of-range-84 / page-zero / reversed | 分别 exit 1：`页码超出 PDF 页数（83）`、`页码超出 PDF 页数（83）`、`页码范围顺序异常` |
| tech-missing-examFocus | exit 1：`examFocus 需不少于 30 字` |
| tech-missing-title | exit 1：`title 应为 2–40 字` |
| tech-relatedGext-nonexistent（`gext-tech-does-not-exist`） | exit 1：`relatedGext 含不存在的 gext 点 gext-tech-does-not-exist` |
| math-relatedGext-nonexistent | exit 1：`gks-math-set-concept: relatedGext 含不存在的 gext 点 …`（9 科同样严格） |
| math-relatedGext-cross-subject（改为 chinese 的 gext 点） | exit 1：`relatedGext gext-chinese-info-reading 不属于本学科（gext-math）` |
| nine-gaokao-removed-geography（删除一科） | exit 1：`高考科目应保持 9 门…实际 8`、目标点数和 326≠366、总点数 360<366 |
| math-below-80-warning（数学 10 点清空 `relatedGext`，36/46） | exit 0，`PASS（0 error），warning 1`：`math: 有基准题组关联的知识点比例 78.3% < 80%（当前 36/46）`——证明 80% 例外不适用于 9 科 |
| tech-min-points-and-target（tech 删至 3 点） | exit 1：`tech/tech-data-algorithm: 点数 3 < 下限 4`、`tech: 知识点总数 7 < 目标 8` |
| tech-relatedGext-existing-gext-allowed（设计性验证） | exit 0，PASS：扩展方向引用真实 gext 点时仅校验存在性（当前数据仍为 `[]`，未使用该宽松分支；后续若映射需人工复核，见 N13） |

**图谱 `nodes`/source 校验（副本；图谱文件未改）**

- 正式目录与副本运行 `node tools/validate-graph.mjs`：`知识网络：PASS；198 个节点（v1 36 + extension 162）；边 242 条；error 0 / warning 0`；`nodes.json` 的 `sources` 为 v1 36 + extension 162 两条、`sourceFile` 可回溯；无 `gks-*` 节点（符合图谱校验器禁止 `gks-` 前缀、第一阶段仅收 198 个有题锚点的设计）。
- 副本负向 6/6 满足：加入 `gks-tech-data-info` 节点 → FAIL（199 节点、error 9，含禁止前缀）；`sources[1].path` 非法 → FAIL（1 error）；`sources[].layer` 非法 → FAIL（2 error）；删除 extension source → FAIL（2 error）；多加一个 v1 节点 → FAIL（199 节点、error 10）。证明 nodes/source 校验未被本次扩展削弱，且新增 gks 点不会误入图谱。

**审计负向（正式目录预检 + 副本）**

- 写入本报告前，正式目录 `audit-syllabus.mjs` 报 2 errors：`验证报告数 9 ≠ 学科/方向数 10`、`缺少验证报告：reports/verification/tech.md`；其余（11 份 PDF 哈希、404 点、381/404、162 组、10 份手册、9 科模块统计）均已通过。写入本报告后复跑 0 error（见下）。该结果同时验证审计对“每个方向一份验证报告”的强制要求，且报告缺失不会被静默放过。

### 3. 原 9 科、来源与 `extension/`/`graph/` 哈希核对

- **开工备份对照**（`%TEMP%\senior-expansion-20270101\syllabus-before`，117 个文件）：当前 103 个未变、14 个改动、0 缺失；另有 7 个新增（本报告写入前）。14 个改动全部是计划/手册/生成物/工具类：`AUTHORING-GUIDE.md`、`README.md`、`INDEX.md`、`knowledge.json`、`plan.json`、`reports/{VALIDATION,COVERAGE,SUMMARY,WORKLOG}.md`、`sources/{manifest.json,README.md}`、`tools/{validate,build,audit}-syllabus.mjs`。7 个新增为：`data/tech/tech-data-algorithm.json`、`data/tech/tech-network-information.json`、`sources/official/11.普通高中信息技术课程标准（2017年版2020年修订）.pdf`、`sources/extracted/tech.txt`、`subjects/tech.md`、`reports/EXPANSION-LOG.md`、`reports/EXPANSION-BACKLOG.md`（本报告 `reports/verification/tech.md` 为验证者新增，审计要求）。
- **原 9 科未改**：9 科 **65 个数据 JSON 全部 SHA-256 一致**；9 份原验证报告全部一致；9 份原学科手册全部一致；9 科来源的 20 个文件（10 份原 PDF + 10 份抽取文本）全部一致。9 科在 `knowledge.json` 中除新增 `layer` 外对象级一致（9/9），新生成 9 份手册字节级一致（9/9）。**9 科 396 点、381 点关联（96.2%）、162 组/810 题不变**；全库 381/404（94.3%）。
- **`extension/`、`graph/`、图谱报告、`KNOWLEDGE-GRAPH.md`、`TAXONOMY.md`**：以图谱 QA 在扩充前留下的 `%TEMP%\senior-graph-qa-20270101\senior_hash_snapshot_round2_pre.json`（2027-01-01 20:19 本地）为基线，938 个条目中 922 个当前哈希一致；16 个差异 = 本次应有改动的 14 个 `syllabus/` 文件 + `KNOWLEDGE-GRAPH.md` + `reports/GRAPH-QA.md`。后两者修改时间为 20:25（图谱第二轮 QA 终稿），早于本次扩充最早改动（`plan.json` 等 23:06）；当前内容为图谱第一阶段 198 节点/242 边口径，无 `gks-tech` 字样。**`extension/**` 全部 673 个文件、`graph/nodes.json`、`graph/relations.json`、`graph/relation-types.json`、`tools/validate-graph.mjs`、`reports/GRAPH-VALIDATION.md`、`TAXONOMY.md` 以及全部 `senior-*` v1 工作区均与快照一致**。`KNOWLEDGE-GRAPH.md`/`TAXONOMY.md` 仍写 396 点/9 科/65 模块，是图谱第一阶段历史口径（见 N10），本次按要求未改。
- **来源**：11 份 PDF 哈希/字节数全部通过审计（11/11），11 份抽取文本存在；信息技术 PDF 与压缩包成员哈希一致，83 页；原 10 份来源未改。

### 4. 生成物与台账数字核对

| 声明 | 独立计算结果 | 结论 |
|---|---|---|
| 10 个学科/方向（9 高考 + 1 拓展） | `plan.subjects=10`，gaokao=9，extension=1 | 一致 |
| 67 模块 | 9 科 65 + tech 2 = 67；各模块 JSON 均存在 | 一致 |
| 404 点（396 + 8）、目标 366 | 9 科 396 + tech 8 = 404；target 36+42+40×7+8=366 | 一致 |
| 11 份 PDF、10 份验证报告 | PDF 11；本报告写入后 verification/*.md = 10 | 一致（写入后） |
| 9 科 381/396、162 组/810 题 | gaokao 关联 381；gext 唯一组 162；每组 5 题=810；9 科对象与备份一致 | 一致 |
| 全库 381/404（94.3%） | 381/404=94.306…%，四舍五入 94.3%；`knowledge.json.totals` 一致 | 一致 |
| tech 新增 6,239 字/86 要点/31 块/26 要求/38 公式/27 方法/24 易错 | 逐项计算：439,715−433,476=6,239；5,253−5,167=86；1,475−1,444=31；tech 26/38/27/24；8 点均含 boundary/examFocus | 一致 |
| 全库合计 439,715 字/5,253 要点/1,475 块/1,211 要求/1,319 公式/1,307 方法/1,155 易错 | 逐项计算一致；404 点均含 boundary（404/404）与 examFocus（404/404） | 一致 |
| SUMMARY 分科知识字数 | 语文 21,784、数学 47,196、英语 120,357、物理 32,060、化学 43,046、生物学 48,480、思想政治 38,793、历史 34,193、地理 47,567、tech 6,239；合计 439,715 | 逐科一致 |
| `knowledge.json` 中 tech 的 `stats.knowledgeChars=5,982` | 该字段沿用原 9 科口径“只计要点、不含块标题”；tech 6,239−标题 257=5,982；文档的 6,239/439,715 为“含标题与要点”口径 | 口径差异已核明，与原 9 科一致，不构成不一致 |
| `VALIDATION.md` | 写入后 `PASS（0 error），warning 0`，10/10 方向，404 点，67/67 模块 | 一致 |
| `COVERAGE.md` | 67 行模块；tech 两行 4+4；381/404、162 组/810 题 | 一致 |
| `INDEX.md` / `subjects/tech.md` | 10 份手册；404 个 ID 全索引；tech 手册 8 点、模块标题、非高考定位、0 组题组、待补说明齐全；`考查与应用方式`/`方向范围` 标签正确 | 一致 |
| `README.md` / `SUMMARY.md` / `EXPANSION-LOG.md` / `EXPANSION-BACKLOG.md` / `WORKLOG.md` | 规模、来源、增补、缺漏、题组缺口、下一优先项与实测一致；interim 状态见 N11 | 一致（interim 待 lead 更新） |

### 5. 台账/说明的 interim 状态

`README.md` 第 5 行、`reports/SUMMARY.md` 第 5 行与 §8、`reports/WORKLOG.md` §9、`reports/EXPANSION-LOG.md` §5 仍把本报告标为“复核中/待写入后确认”，`audit` 仍写“待新增方向验证报告写入后通过”。经核对，这是扩充者在验证完成前的正常 interim 状态，**不构成数据/工具/审计问题**；本报告写入并复跑三工具后，应由 lead 将其更新为最终状态（N11）。当前审计不依赖这些文字，`VALIDATION.md`、`COVERAGE.md`、`knowledge.json`、`INDEX.md` 已由工具重建。

## 问题清单

**阻塞性问题：0 项。** 本次核验未发现需要改数据、改工具或阻断交付的阻塞问题。

| 编号 | 类型 | 问题 | 依据与建议 | 状态 |
|---|---|---|---|---|
| P1 | 事务性（已关闭） | 写入本报告前，audit 因缺 `reports/verification/tech.md` 报 2 errors（9/10、缺少 tech.md） | 写入本报告后复跑 audit = 0 error（10/10）；属验证流程的正常中间状态 | 已关闭 |
| N1 | 覆盖/台账（非阻塞建议） | 首批 8 点未全量覆盖四个来源课标模块：必修1 1.3、1.8；必修2 2.1、2.8；选必2 2.5、2.7、2.8；选必1 1.1–1.6 按计划后置；1.5 应用侧、选必1 1.7“数据结构关系”仅部分 | 不影响已落 8 点准确性与“首批”定位；建议把这些条目补入 `EXPANSION-BACKLOG.md`，并将 `plan.scopeNote`/手册中的“覆盖”限定为“首批节选覆盖”；不在本轮阻塞 | 非阻塞建议（未改；后续批次） |
| N2 | 边界说明（非阻塞） | 编码/图像/声音、流程图符号、算法调用栈/快排归并、TCP 握手/端口/IP/DNS、计算机五部件/存储程序、加密/哈希/CIA、MAC/ARP/NAT、低代码等超出课标字面，属常见高中信息素养拓展 | 内容准确、未到大学层次；8 点均已标注拓展方向与非高考必考，`boundary` 有界；建议在指南或 `boundary` 统一注明“课标字面之外、按通行高中教材补充”，对 TCP 握手、调用栈等可加“只作了然”，不阻塞 | 非阻塞边界说明 |
| N3 | 引用页边界（非阻塞建议） | ① `gks-tech-information-security` 公式“全备份、增量备份、差异备份”来自 PDF 第 32 页（选必3《数据管理与分析》3.6），不在该点引用页 21、24–25、29 内，且数据管理模块按 plan 属后续批次；② `gks-tech-information-systems` 的蓝牙/NFC/RFID 举例中，蓝牙/NFC 见第 29 页（选必2 2.8），RFID 非课标明列，不在引用页 23–24 内 | 内容准确、属常见信息安全/物联网常识，不构成阻塞；建议补“拓展常识”标注或把相关条目与选必2 2.8/选必3 3.6 建立来源说明；后续数据管理批次正式覆盖备份分类 | 非阻塞建议（未改；后续优化） |
| N4 | 措辞精度（非阻塞建议） | `gks-tech-network-protocols` 的 `boundary` 称“Linux 下名称不同”，过于概括：`ping`、`nslookup` 在 Linux 同名，`ipconfig`→`ip`/`ifconfig`、`tracert`→`traceroute` 才是常见差异；知识条“确认与重传保证按序到达”把按序与可靠略合并；ARP 实际对应 IPv4（IPv6 用 NDP） | 不影响 Windows 场景下的命令用途与核心结论；建议改为“部分命令名称/参数不同（列举对应关系）”，把“按序”归因于序号/重组，ARP 注明 IPv4 | 非阻塞建议（未改；再版修订） |
| N5 | 措辞精度（非阻塞建议） | `gks-tech-network-devices` 公式“IP 地址端到端通常不变”未提 NAT 转换场景（前文已提家用路由器集成 NAT）；`gks-tech-information-security` 的“WPA2/WPA3 加密”严格说是 Wi-Fi 安全认证/加密协议套件 | “通常”已作限定，NAT 也在设备点出现；建议补“经 NAT 时源 IP 会被转换”，把 WPA2/WPA3 表述为“安全协议/加密方式” | 非阻塞建议（未改；再版修订） |
| N6 | 定位精度（非阻塞建议） | `gks-tech-data-info` 的 `section` 写“数据与信息”但并列 1.4；1.4“数据采集、分析和可视化表达”按课标三部分划分更贴近“数据处理与应用” | 页码 20–22 与条目号 1.4 均正确，不影响定位；建议 `section` 改为“数据与信息、数据处理与应用（1.1、1.2、1.4）”，`pages` 维持 20–22 | 非阻塞建议（未改） |
| N7 | 实操侧（非阻塞建议） | `gks-tech-information-security` 的 `contentRequirements` 写“会配置简易防火墙”，`methods` 仅提“开启防火墙、开启更新/杀毒、设置 WPA2/WPA3 等”，未给简易防火墙设置步骤；`boundary` 又排除规则语法 | 2.6 原文为“能够设置及使用简易防火墙”，当前知识只到原理与意识层面；建议补一个“在系统防火墙中允许/阻止某应用或端口”的简易步骤，或把内容要求改为“了解简易防火墙的设置与使用” | 非阻塞建议（未改；再版补强） |
| N8 | 示例风格（非阻塞建议） | `gks-tech-programming` 的累加示例用 `sum = 0`/`sum = sum + …`，遮蔽 Python 内置函数 `sum` | 不构成知识错误；教学上建议改用 `total`，并注明不要用内置名作变量 | 非阻塞建议（未改；可选） |
| N9 | 定位提示（非阻塞） | 方向名“计算机与逻辑”含“逻辑”，首批 8 点均为计算机/信息技术内容，无命题逻辑/三段论/谬误点 | `plan.scopeNote`、`AUTHORING-GUIDE` §9、`EXPANSION-BACKLOG` P2 已明确形式逻辑缺权威来源、后续批次；手册/README 可再醒目提示，不构成冒充 | 非阻塞建议（未改） |
| N10 | 历史口径（非阻塞） | `KNOWLEDGE-GRAPH.md`、`TAXONOMY.md`、`reports/GRAPH-VALIDATION.md` 仍写 396 点/9 科/65 模块/381/396（图谱第一阶段口径），未反映当前 404/10 方向 | 本次按要求未改图谱与 TAXONOMY；图谱仍只含 198 个有题锚点、明确不含 `gks-*` 节点，故不阻塞；建议图谱第二阶段/文档同步时更新或注明“截至首版 9 科”，以免与 syllabus 当前口径混淆 | 非阻塞建议（未改；图谱下阶段） |
| N11 | interim 台账（非阻塞） | `README.md`、`SUMMARY.md`、`WORKLOG.md`、`EXPANSION-LOG.md` 仍保留“复核中/待报告写入/审计待确认”表述 | 验证前的正常 interim；本报告写入并三工具通过后由 lead 统一更新为最终状态；不影响审计 | 非阻塞建议（待 lead 更新） |
| N12 | 工具完备性（非阻塞建议） | `audit-syllabus.mjs` 未直接校验 `plan.sourceResourceId` 是否存在于 manifest（validator 已校验；本次 10 个方向均存在） | 属审计可加强项，不影响本次结论；建议后续让 audit 也检查 `plan` 来源引用与 `manifest` 对应，防止单独运行 audit 时漏检 | 非阻塞建议（未改） |
| N13 | 规则说明（非阻塞） | 扩展方向 `relatedGext` 只校验“真实 gext 点”，不限制类别；当前 tech 全为 `[]` | 与 GUIDE §9.2“后续确有语义对应者经人工确认后可少量映射”一致；建议后续映射时在验证报告/台账记录人工确认依据，避免被当作默认可跨科映射 | 非阻塞建议（未改） |

## 修复与复核

- **阻塞问题修复**：无。本次未要求、也未实施任何 `data/`、`tools/`、`plan.json`、`sources/`、文档或其他验证报告的修改；不存在“修复后复核”的数据轮次。N1–N13 均为非阻塞建议/边界说明，已记录状态供后续批次处理。
- **事务性修复（P1）**：写入本报告 `syllabus/reports/verification/tech.md`，补齐第 10 份验证报告；随后在正式目录依次执行 `node syllabus/tools/validate-syllabus.mjs --write-report`、`node syllabus/tools/build-syllabus.mjs`、`node syllabus/tools/audit-syllabus.mjs`。审计由写入前 2 errors（缺 report）变为 0 error；`validate` 与 `audit` 均 warning 0。复核后再次核对 9 科 65 个数据、9 份原验证报告、9 份原手册与备份哈希一致，9 份手册仍 9/9 字节级一致；`extension/`、`graph/` 与 396 口径历史文件未被工具触碰。
- **复核方法**：独立验证者未参与写作/工具/文档；先读课标原文与全部对象，再做逐点核对、哈希对照、代码审阅、独立脚本统计与正负向测试，最后写报告并复跑三工具。临时脚本/副本在 `%TEMP%\verify-tech\`，正式目录除本报告与三工具重建的生成物外未新增/改动文件。
- **复核结论**：**通过**。P1 已关闭；无未关闭阻塞问题；N1–N13 为非阻塞建议/边界说明，不改变交付结论。

## 最终三工具结果（2027-01-01，正式目录复跑）

```text
node syllabus/tools/validate-syllabus.mjs --write-report
  PASS（0 error），warning 0
  范围：全部 10 个学科/方向（高考科目 9 + 拓展方向 1）
  已写模块文件 67/67；知识点 404（目标 366）
  计算机与逻辑（tech，拓展方向）：8/8 点，2/2 模块；关联基准题组 0/8 点，涉及 0 个 gext 题组；error 0 / warning 0
  已写入 syllabus/reports/VALIDATION.md

node syllabus/tools/build-syllabus.mjs
  已生成 knowledge.json、10 份 subjects/*.md、INDEX.md、reports/COVERAGE.md
  合计：404 个知识点，67 个模块（高考科目 9 + 拓展方向 1）；关联 381/404 点，162 个 gext 题组 / 810 道已有题

node syllabus/tools/audit-syllabus.mjs
  来源：11 份官方 PDF（哈希核验）；11 份抽取文本
  数据：10 个学科/方向（高考科目 9 + 拓展方向 1）/ 67 模块 / 404 个知识点（目标 366）；关联 381/404 点（94.3%），162 个 gext 题组
  计算机与逻辑：8 点 / 2 模块；关联基准题组 0/8；模块 4/4
  生成物：knowledge.json、10 份学科/方向手册、INDEX.md、COVERAGE.md、VALIDATION.md；验证报告 10/10
  最终完整性审计：全部通过（0 error）。
```

## 遗留不确定项与验证边界

1. **PDF 未逐页目视渲染**：以 `pypdf` 抽取文本与 `tech.txt` 的 `=== PAGE N ===` 为主，并用 `pypdf` 按物理页抽查了 20–29、32 页的关键条目/例子（含第 22 页教学提示、第 27 页 1.7、第 29 页 2.1–2.8 与 SSL/IPsec/bluetooth/NFC、第 32 页备份分类），未逐页做视觉渲染核对；信息技术课标文字型内容为主，抽取噪声对本次判断影响有限。
2. **`extension/`/`graph/`/图谱文档的开工基线**：没有发现这些目录在扩充开工时刻的独立全量备份；使用图谱 QA 20:19 的哈希快照、当前目录哈希与文件 mtime 交叉核对。`extension/**`、`graph` 数据、`tools/validate-graph.mjs`、`GRAPH-VALIDATION.md`、`TAXONOMY.md`、`senior-*` 均一致；`KNOWLEDGE-GRAPH.md`/`GRAPH-QA.md` 与快照的差异已由 20:25 的图谱第二轮 QA 时间线解释（早于 23:06 扩充），但严格意义上无法用开工备份逐字节证明其未被 20:25 之后的外部操作触碰。
3. **原 9 科内容未重审**：仅按哈希确认 65 个数据文件、9 份验证报告、9 份手册、9 科来源未改，并复核其结论仍为“通过”；原 9 科报告中的 28 项已关闭问题与各科自述的 396/396 页码核对未在本轮重新逐点验证（超出本轮范围）。
4. **`relatedGext` 的 v1 映射政策**：当前 schema 只能填 `gext-*`，5 个 v1 tech 锚点（15 题）暂无合法映射字段；`EXPANSION-BACKLOG` 已登记，后续需题库/映射政策确定后再评估，不能直接写入 v1 ID。
5. **边界判断的裁量性**：N2/N3 中“课标字面之外的常见高中信息素养”被判定为非阻塞，依据是拓展方向定位、`examFocus` 明示非高考必考、`boundary` 有界、内容准确且未到大学层次；若后续把拓展方向改为“仅限课标字面”的严格口径，应重新审视 TCP 握手/端口、调用栈/快排归并、备份三分类等条目。
6. **图谱/TAXONOMY 的 396 口径与 interim 台账**：这两类文字需在图谱下一阶段或 lead 交付收尾时更新（N10、N11），不影响当前数据、工具与三工具校验。

**最终结论：通过。** gks-tech 首批 2 模块 / 8 点与 `数据、算法与程序`、`网络与信息系统` 的知识内容、来源定位、合规性、工具扩展与原 9 科无回归均经独立核验；0 阻塞性问题，0 error / 0 warning，10 份验证报告齐全，最终完整性审计 0 error。
