# 验证记录 · 互联网、IP 地址与网络协议（jext-it-network）

- 验证者：jext-v1-it-b（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-it-network`（分类：`jext-it` 信息科技；`taxonomy-plan.json` 分类内序号 n=6）
- 结论：通过（5/5 题 verified，无 issue）

## 独立求解摘要

复核方法：先只读取 `taxonomy/points/jext-it-network.json`、范围卡与题干、选项（第 03 题只读题干），逐题独立求解并记录；完成盲解后才读取 `answer`、`reference`、`explanation` 对照。IPv4/IPv6 写法与题中地址用 Python 3.13.4 的 `ipaddress` 模块实际校验；协议事实逐项对照 RFC 等权威资料（见下节）。

- `qb-v1-jext-it-network-01`：独立答案 **C**。IPv4 地址为 32 位，通常写成 4 组十进制数，每组 0～255，组间用英文句点分隔；A 的“6 组、冒号”错误（IPv6 通常为 8 组十六进制、以冒号分隔），B 的“0～999”超出单组上限，D 把 IP 地址与设备出厂写入、通常不变的物理地址（MAC 地址）混为一谈。Python 校验 `192.168.1.20` 合法、`10.0.0.300` 报 `AddressValueError`，印证每组上界。
- `qb-v1-jext-it-network-02`：独立答案 **D**。IPv4 为 32 位、IPv6 为 128 位，地址数量之比为 2^128 ÷ 2^32 = 2^96，IPv6 地址空间大得多；Python 实测 IPv4 的 `max_prefixlen=32`、IPv6 为 `128`。A 的组数与进制写错（IPv4 通常 4 组十进制，IPv6 通常 8 组十六进制）；B 把 32 位与 128 位说反；C 错在 IPv6 同样可借助 DNS 用域名访问。
- `qb-v1-jext-it-network-03`：独立答案：（1）`192.168.2.15` 合法；`10.0.0.300` 不合法（一组 300 超出 0～255），可改为 `10.0.0.30`；`172.16.8` 不合法（只有 3 组，IPv4 须为 4 组），可改为 `172.16.0.8`。Python `ipaddress` 实测：`192.168.2.15`、`10.0.0.30`、`172.16.0.8` 合法，`10.0.0.300`、`172.16.8` 均抛出异常。（2）域名是便于人记忆的服务器名称；DNS 把域名解析成对应的 IP 地址；IP 地址标识服务器在网络中的位置，数据包依据目标 IP 地址被寻址、转发，浏览器据此与服务器通信。（3）应选 HTTPS；HTTPS 在 HTTP 基础上加密传输，可降低姓名、联系电话在传输中被窃听或篡改的风险；HTTP 明文传输，不适合提交个人信息。
- `qb-v1-jext-it-network-04`：独立答案 **CD**。A 错：HTTP 主要用于浏览器与网站之间传输网页等资源，电子邮件通常使用 SMTP 等专门协议；B 错：DNS 负责把域名解析为 IP 地址，保存并提供网页的是网站服务器；C 对：HTTPS 对传输内容加密，可降低被窃听风险；D 对：TCP/IP 是互联网通信的基础协议族，IP 负责寻址与路由，TCP 负责可靠传输。
- `qb-v1-jext-it-network-05`：独立答案 **A**。证据链：②笔记本直连 IP 能打开、⑤服务器未维护且未换 IP → 网站与服务器工作正常，B 不成立；③同一路由器下手机用域名能打开 → 路由器转发与学校域名的正常解析可用，C 不成立；④笔记本访问其他网站正常 → 并非整体断网；综合 ①②③④，故障最可能局部位于笔记本对该域名的解析环节（如本地 DNS 缓存或设置），A 最合理；D 无任何证据，且 ② 已表明笔记本可访问该服务器。

## 对照结果

- `qb-v1-jext-it-network-01`：**verified**。`answer=["C"]`，与独立答案一致。解析以“正确答案：C。”开头，准确给出 IPv4 的 32 位、4 组、每组 0～255、英文句点分隔，并逐项说明 A（组数和分隔符错误，附 IPv6 正确写法）、B（0～999）、D（混淆逻辑地址与物理地址）的错因；`single/basic` 属 keyPoint 1，难度恰当，无第二正确项。
- `qb-v1-jext-it-network-02`：**verified**。`answer=["D"]`，与独立答案一致。解析以“正确答案：D。”开头，说明 IPv4 32 位、IPv6 128 位及 2^96 倍地址空间，逐项指出 A（写法）、B（位数说反）、C（IPv6 仍可用 DNS）的错误；`single/standard` 属 keyPoints 1、2，难度恰当，无歧义。
- `qb-v1-jext-it-network-03`：**verified**。`reference` 覆盖三问：（1）准确判定 `10.0.0.300`（超 255）与 `172.16.8`（仅 3 组）不合法，`192.168.2.15` 合法，并给出 `10.0.0.30`、`172.16.0.8` 两种合法改正，与独立求解及 Python 校验一致；（2）准确说明域名、DNS、IP 地址三者的作用及数据包按 IP 寻址转发；（3）选择 HTTPS 并说明加密传输降低窃听/篡改风险、HTTP 为明文。评分要点满分 6 分（①2 分、②2 分、③2 分），对指认、理由、改正、DNS 解析对象、选 HTTPS 但未说明加密等均有分档说明，可操作。`explanation` 的“思路/易错点”与参考答案一致，未引入范围外知识；`short/standard` 综合 IPv4 规则、DNS 与 HTTPS，属 keyPoints 1、3、4、6，难度恰当。
- `qb-v1-jext-it-network-04`：**verified**。`answer=["C","D"]`，与独立答案一致，题干明确标注“（多选）”，两个正确项完整。解析以“正确答案：CD。”开头，说明 HTTPS 的加密作用与 TCP/IP 中 IP、TCP 的分工，并指出 A（HTTP 不主要用于邮件，邮件协议如 SMTP）、B（DNS 不保存网页）的错因；解析补充 SMTP 仅作事实举例，不增加作答要求。`multi/standard` 属 keyPoints 6，难度恰当，无多选或漏选争议。
- `qb-v1-jext-it-network-05`：**verified**。`answer=["A"]`，与独立答案一致。解析以“正确答案：A。”开头，按 ②、③、④、⑤ 逐条排除 B、C，指出 A 的证据支持，并说明 D 无依据；`single/challenge` 需对五条记录作对照推理，区分服务器故障、路由器故障、域名解析故障与访问限制，属多步诊断，难度定位合理，对应 keyPoint 6 与 scope 中的“常见网络现象的诊断”。A 项对“本地 DNS 设置”的措辞理解见下节说明，不影响唯一性。

### 核对说明（不构成 issue）

- 第 05 题 A 项的“本地 DNS 设置或缓存”应理解为只影响该学校域名的本地解析配置/缓存（如 hosts 记录、过期缓存或仅对该域名出错的解析设置）；若理解为“整台电脑的 DNS 服务器配置整体错误”，则与 ④“笔记本访问其他网站正常”不符。考虑到设问为“最合理”，且 B、C、D 均被题干直接否定或无依据，A 仍为唯一合理项，不构成歧义，也不构成 issue。
- 第 05 题正确项 A 较长、限定语较完整，而 B、C、D 均为简短绝对化或无依据的判断，存在一定的选项长度/措辞线索，可能降低部分学生的排除难度；但本题仍需把五条记录逐一对照服务器、路由器、DNS 与单机解析才能确认 A，干扰项分别对应典型误判，答案唯一，作为 challenge 的考查价值成立。属非阻塞的命题优化提示，不构成 issue。
- 第 03 题 ① 的 2 分把“准确指认两个不合法地址”（1 分）与“分别说明理由”（1 分）合并评定，并以“改正后的地址写法合法”作为给分条件；阅卷按此合并把握即可，参考答案、改正示例与总分配置一致，不构成 issue。
- 题中 `192.168.2.15`、`10.0.0.x`、`172.16.x.x` 与解析中的 `192.168.1.20` 均属 RFC 1918 私有地址范围，是通用教学示例，不对应真实主机，符合“不涉及真实网络地址”的边界。
- `scope`/keyPoints 中的“数据包分组、可能走不同路径、到达后重组”和“互联网的基本组成”未单独设题；题组覆盖 IPv4 格式、IPv4/IPv6、DNS/域名、HTTP/HTTPS、TCP/IP 与故障诊断，所有题目均在范围内；未单独设题项属于范围上限，不构成超纲或漏题。

## 事实核验（对照依据）

- **IPv4 结构**：RFC 791《Internet Protocol》明确地址为 4 个八位组（32 位），并说明 IP 的两项基本功能是寻址（addressing）与分片/重组，路由选择（routing）指为传输选择路径，IP 本身不提供端到端可靠性；点分十进制、每组 0～255 为通行写法，Python `ipaddress.IPv4Address` 按此校验。[RFC 791](https://www.rfc-editor.org/rfc/rfc791.txt)
- **IPv6 结构**：RFC 4291《IP Version 6 Addressing Architecture》定义 IPv6 地址为 128 位，首选文本形式为 8 组、每组 1～4 位十六进制数并以冒号分隔，允许用 `::` 压缩零组；因此 IPv6 地址空间为 IPv4 的 2^96 倍。[RFC 4291](https://www.rfc-editor.org/rfc/rfc4291.txt)
- **DNS 与域名**：DNS 将域名映射为 IP 地址（RFC 1034/1035）；浏览器取得地址后再与对应服务器通信；IPv6 网络同样可以使用域名与 DNS，故 02-C、04-B 错误。
- **HTTP 与 HTTPS**：HTTPS 即 HTTP over TLS（RFC 2818，现由 RFC 9110 涵盖），TLS 为传输提供机密性与完整性保护，故 04-C、03（3）的 HTTPS 判断正确；HTTP 本身不加密。
- **TCP/IP 与邮件协议**：TCP/IP 是互联网基础协议族；IP 负责寻址、转发与路由，TCP 在 IP 之上提供可靠、有序传输（RFC 9293）；电子邮件通常使用 SMTP（RFC 5321）等专用协议，故 04-A 错误、04-D 正确。
- **实测记录**：Python 3.13.4 `ipaddress`：`192.168.2.15`、`10.0.0.30`、`172.16.0.8` 均合法且为私有地址；`10.0.0.300`、`172.16.8` 均抛出 `AddressValueError`；IPv4 最大前缀长度 32、IPv6 为 128。

## 范围元数据核对

- **基础字段**：`id=jext-it-network`、`categoryId=jext-it`、`title=互联网、IP 地址与网络协议` 与 `taxonomy-plan.json` 完全一致；`level=basic`、`recommended=true`；`aliases` 6 个（IP地址、IPv4、IPv6、网络协议、DNS、互联网），在 2–6 个内；`keyPoints` 6 条；`v1Links=["junior-tech-internet-ip"]`，已核实 `junior/junior-tech/bank/points/junior-tech-internet-ip.json` 真实存在。
- **summary/scope**：summary 与 scope 覆盖互联网组成与作用、IPv4 32 位与点分十进制、IPv6 128 位与地址空间、IP 的标识/寻址/路由作用、域名与 DNS、数据包传输、HTTP/HTTPS、TCP/IP 分工及故障诊断；题组覆盖 IPv4 格式（01、03）、IPv4/IPv6 比较（02）、DNS/HTTPS（03）、协议族（04）、DNS 故障诊断（05），均属范围内容，未超纲。数据包分组/不同路径/重组与互联网组成未单独设题，属于范围上限而非命题承诺。
- **keyPoints**：6 条表述准确、可独立评分。题组覆盖：IPv4 格式与合法性（01、03）；IPv6 128 位与地址空间（02）；IP 标识、寻址转发与路由器（03、05）；域名易记、DNS 解析（03、05）；数据包多路径/故障仍可能送达（05 间接涉及，未单独设题）；HTTP/HTTPS、TCP/IP 分工与故障判断（04、05）。
- **avoid**：5 题均未考子网划分、子网掩码、默认网关配置、端口号、物理地址格式、OSI 七层模型、路由算法、协议报文格式、DNS 记录类型或 IP 逐位二进制换算（01 的 D 项仅辨析 IP 与物理地址概念）；无具体运营商、网站、设备型号或真实主机；无扫描、入侵或绕过操作；不依赖拓扑图，均以文字和地址数据呈现。元数据无 TODO、待补充、外部链接、图片或占位内容，无明显错误。

## 格式、结构与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`；题号均为 `qb-v1-jext-it-network-NN`；题目字段完整（`id`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`、`tags`、`source`），无额外归属字段。
- 选择题选项均为 A–D 四项且文本不重复；01、02、05 单选各恰 1 个答案；04 题干含“（多选）”且答案 2 项；03 为 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀与答案逐题一致：01“正确答案：C。”、02“正确答案：D。”、04“正确答案：CD。”、05“正确答案：A。”，且均说明理由并解释主要干扰项；无“以上都对/都不对”等组合项，无答案泄露，无外部图片、链接、品牌或真实隐私，无代码围栏、`§`、`lh-question`、TODO 或占位内容。`tags` 3–4 个，`source="原创"`。
- 答案分布按分类内序号 n=6 取模：01=C、02=D、04=CD、05=A，与 `AUTHORING-GUIDE.md` 第 5 节及只读 `audit-targets.mjs` 的核验结果一致；同点单选字母 C/D/A 互不相同。
- 只读运行 `node extension/tools/validate-extension.mjs --only=jext-it-data-structures,jext-it-network,jext-it-security,jext-it-intelligent-systems`：**PASS（0 error），warning 0**；4/4 知识点、20 题（single 12 / multi 4 / short 4；basic 4 / standard 12 / challenge 4），其中本知识点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。另运行只读 `audit-targets.mjs`：目标答案位置、组合与单选分布全部通过；只读比对扩展包 670 题题干与 ID，并与 v1 种子题库 105 题（分点与汇总文件共 210 条题干记录）比对，未发现重复题干或重复 ID。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。

## 修复与复核

无需修复。本次未发现影响答案、解析、评分要点、范围或元数据的问题；只读复核通过，结论维持“通过（5/5 题 verified，无 issue）”。
