# 验证记录 · 计算机网络基础（uni-cs-computer-networks）

- 验证者：w-econ-b
- 日期：2027-01-01
- pointId：`uni-cs-computer-networks`
- 结论：通过（3/3 题 verified，无 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干）独立求解，再对照 answer/reference/explanation。

- `qb-v1-uni-cs-computer-networks-01`：把域名翻译为 IP 地址的系统是域名系统（DNS）；TCP 是传输层协议，HTTP 是应用层协议，IP 负责按 IP 地址寻址和转发分组，本身不做域名到 IP 的翻译。独立答案：D。
- `qb-v1-uni-cs-computer-networks-02`：实时语音能容忍少量丢失，但重视低时延与低协议开销，应选 UDP：无需建立连接、无需等待确认与重传，时延通常更低、开销更小。TCP 的确认重传会造成等待，且 TCP 需要建立连接；UDP 不提供确认、重传、流量控制和按序保证。独立答案：A。
- `qb-v1-uni-cs-computer-networks-03`：（1）传输层在源、目的应用进程之间提供端到端传输（TCP 负责分段、编号、确认、重传和流量控制）；网络层用 IP 地址寻址，依据路由信息选路并逐跳转发分组；数据链路层把分组封装成帧，在相邻节点之间传送并完成差错检测等。（2）分组可能经过不同路径，经历不同的排队和转发时延，到达顺序可能与发送顺序不同，因此接收端需依据序号等信息按序重组。（3）TCP 为数据编号并依靠接收方确认；发送方在超时时间内未收到确认就重传丢失数据，重复确认等机制可帮助更快发现丢包。独立要点与参考答案一致。

## 对照结果

- `qb-v1-uni-cs-computer-networks-01`：**verified**。独立答案 D 与 `answer` 的 D 一致。解析以“正确答案：D。”开头，正确说明 DNS 的域名解析功能，并指出 TCP、HTTP、IP 各自职责，A、B、C 三项均确实错误；DNS 属于知识卡明确提及的内容，basic 难度匹配。
- `qb-v1-uni-cs-computer-networks-02`：**verified**。独立答案 A 与 `answer` 的 A 一致。A 对 UDP 的取舍表述准确，并采用“通常更低”的恰当限定；B 的“确保语音数据全部可靠到达”与“时延一定更低”、C 的“TCP 不需要建立连接”、D 的“UDP 通过确认重传和流量控制保证按序到达”均确实错误。解析逐项指出错因，未发现事实错误；standard 难度匹配。
- `qb-v1-uni-cs-computer-networks-03`：**verified**。参考答案逐层答出传输层、网络层、数据链路层的主要工作，并正确回答乱序原因与 TCP 丢包发现/恢复；评分要点分点、可操作，对“链路层/超时重发”等等价表述有说明。解析与参考答案一致，并指出分层封装与常见混淆点；知识点归属、standard 难度均匹配。

## 格式与规范核查

- 顶层字段：`schemaVersion=1`、`bankVersion="v1"`、`stageId="university"`、`clusterId="uni-cs"`、`pointId` 与文件名一致、`topic="计算机网络基础"`（与 seed_catalog-v3 一致）、`generatedAt="2027-01-01"`。
- 题量与基线：恰好 3 题，01 为 single/basic、02 为 single/standard、03 为 short/standard；ID 为 `qb-v1-uni-cs-computer-networks-01/02/03`。
- 选择题：options 恰为 A–D、文本不重复、无组合项；answer 恰为 1 个字母，reference 为空字符串；解析以“正确答案：X。”开头且与答案一致。简答题：options、answer 为 `[]`，reference 含“参考答案”“评分要点”及等价表述。
- 本点无需数学公式，未出现 `$` 金额符号或公式定界问题；无 §、代码围栏、外部链接/图片、TODO/待补充或答案泄漏。题干与选项语义清楚，难度与题型符合基线。

## 修复与复核

无 issue，未修改题目文件；首次独立验证即通过。若后续题目有修订，请通知复核。
