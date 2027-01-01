# 验证记录 · 计算机网络的分层（senior-tech-network-layers）

- 验证者：verify-tech
- 日期：2027-01-01
- 结论：通过（3/3 题 verified；未发现答案错误、多解、条件不足、超纲、解析不一致或格式问题）

## 独立求解摘要

验证方法：先用只读脚本仅提取 `prompt` 与 `options`（简答题仅提取 `prompt`），遮住 `answer`、`reference`、`explanation` 完成独立求解并记录如下；之后才读取完整 JSON 对照答案与解析。

- `qb-v1-senior-tech-network-layers-01`：题干问五层结构中主要工作在传输层的协议。逐项判断：A. TCP 是传输层协议，与 UDP 同为端到端传输；B. HTTP 是网页请求/响应使用的应用层协议；C. IP 负责网络层寻址与选路；D. Ethernet（以太网）主要对应数据链路层及底层物理传输。唯一符合“传输层”的是 **A**。
- `qb-v1-senior-tech-network-layers-02`：逐项判断封装/拆封方向与职责：
  - A 错：IP 地址首部由网络层添加，数据链路层添加帧首部（含 MAC 地址等）与帧尾部，以便相邻设备间传递；
  - B 错：把比特转换成电信号在介质上传输是物理层的任务；
  - C 对：发送端自上而下逐层封装，接收端从下层起按相反顺序逐层拆封，再向上交付；
  - D 错：根据 MAC 地址处理、转发数据帧是数据链路层的职责，应用层对应网页、邮件、域名解析等具体应用。
  独立答案为 **C**。
- `qb-v1-senior-tech-network-layers-03`：
  - （1）自下而上：物理层 → 数据链路层 → 网络层 → 传输层 → 应用层。
  - （2）HTTP 主要属于应用层；TCP 主要属于传输层；IP 主要属于网络层；“把数据组成帧、处理相邻设备之间传递”属于数据链路层。
  - （3）可答两个好处：①各层分工明确、每层只专注一类任务并向上层提供服务，从而降低复杂系统的设计与实现难度；②各层相对独立、便于替换升级，例如更换网线或无线技术不必重写浏览器等上层应用；③便于按层定位和排查故障。答出其中任意两点并各用一句话说明即可。

## 对照结果

- `qb-v1-senior-tech-network-layers-01`：verified。独立答案 A 与 `answer=["A"]` 一致；B（应用层）、C（网络层）、D（数据链路层及物理层）均确实不属于传输层，不存在第二个正确项。`explanation` 以“正确答案：A。”开头，逐一说明 B/C/D 的错因，与答案一致；题干自包含、条件充分，难度 `basic` 与 01 基础单选相符；内容严格属于本知识点（网络分层与协议归属）。
- `qb-v1-senior-tech-network-layers-02`：verified。独立答案 C 与 `answer=["C"]` 一致。A 将 IP 首部错归数据链路层、B 将比特—电信号转换错归传输层、D 将按 MAC 地址转发帧错归应用层，三项均确实错误；C 对“发送端逐层向下封装、接收端反向逐层拆封再向上交付”的表述准确，封装方向无误。`explanation` 与答案一致，逐项解释 A/B/D；难度 `standard` 与 02 标准单选相符；内容属本知识点。
- `qb-v1-senior-tech-network-layers-03`：verified。独立求解的三问与 `reference` 完全一致：五层名称及自下而上顺序正确；HTTP/TCP/IP 的层次归属与数据链路层职责正确；两个好处可从“分工降复杂度、层间解耦可替换、便于排障”中任取两点。`reference` 覆盖全部小问，给出满分 10 分的评分要点（①3 分 + ②4 分 + ③2 分 + ④1 分），各小项可操作，并明确“答出任意两点、言之有理即可”及“接受意思正确的等价表述，如‘处理相邻设备之间传递’写作‘处理相邻结点之间的数据传递’”。`explanation` 与参考答案一致，指出典型错归层及“只写方便、无具体说明”的失分点；难度 `standard`、题型 `short` 符合 03 标准简答基线。

### 格式与合规检查（本知识点）

- 只读结构校验：`node F:\Study\qingxue-work\question-bank-v1\_shared\tools\validate-bank.mjs F:\Study\qingxue-work\question-bank-v1\senior\senior-tech`（未加 `--write` 参数）结果 **PASS（0 error，0 warning）**；知识点覆盖 5/5，题目 15 题（single 10 / multi 0 / short 5；basic 5 / standard 10 / challenge 0）；全科单选答案分布 A 3 / B 3 / C 2 / D 2，与要求一致。
- 本文件 3 题依次为 `single/basic`、`single/standard`、`short/standard`；选项恰为 A–D 四项且文本不重复（简答 `options=[]`）；单选 `answer` 恰 1 项且属于选项，简答 `answer=[]`、`reference` 非空并含参考答案与评分要点。
- ID 均为 `qb-v1-senior-tech-network-layers-NN`，与文件名、`pointId`、`topic` 一致；`stageId=senior`、`clusterId=senior-tech`、`generatedAt=2027-01-01`；JSON 可解析、转义正确。
- 本文件题干/选项/解析/参考答案均不含 `$` 公式，故无需 `$` 配对；无 `lh-question`、`§`、TODO/待补充/占位符、外部图片或链接；题干与选项不含“正确答案”等答案泄漏；未使用“以上都对/都不对”类选项。
- `source` 均为“原创”；情境与表述为自编，未发现照搬外部题目、引用文献或链接的痕迹。
- 未修改 `bank/`、`points/`、`_shared/` 或其他任何文件。

## 修复与复核

无需修复。3 题均为 verified，无待修复问题，无待复核项。
