# 验证记录 · 注意与知觉（uni-psychology-attention-perception）

- 验证者：w-biology
- 日期：2027-01-01
- pointId：uni-psychology-attention-perception
- 验证对象：`uni-psychology/bank/points/uni-psychology-attention-perception.json`（3 题）；范围依据：`uni-psychology/points/uni-psychology-attention-perception.md`
- 独立性声明：验证者未参与 uni-psychology 任何知识点的写作。
- 结论：通过（3/3 题 verified，0 issue）

## 独立求解摘要

先只提取并阅读题干与选项（第 03 题仅读题干），在查看 answer、reference、explanation 之前独立写下答案与要点，再逐题对照。

- `qb-v1-uni-psychology-attention-perception-01`：独立答案 **C**。嘈杂聚会中“从周围多种声音中选取朋友的话语”是选择性注意；注意分配强调同时指向两种或以上活动，恒常性与整体性均不吻合。
- `qb-v1-uni-psychology-attention-perception-02`：独立答案 **A**。同一段录音未变，提示激活了与“校运会报名”相关的知识、经验和期望，使小王对含混语音作出不同组织与解释（自上而下加工）；B 与“同一段录音”矛盾，C 注意分配、D 恒常性均不能解释提示前后的差异。
- `qb-v1-uni-psychology-attention-perception-03`：独立要点：
  - （1）边听讲边记笔记＝注意的分配；从教室杂音中分辨老师声音＝选择性注意；注意资源有限，任务难度增加时分配易出错（也体现注意的指向与集中）。
  - （2）知觉的恒常性：大小恒常性（距离变化而树的大小知觉相对稳定）与颜色恒常性（偏黄灯光下白衬衫仍被知觉为白色）。
  - （3）属于错觉（题干所述为缪勒-莱尔/箭形错觉）；说明知觉不是被动复制，而是主动的组织与解释，受刺激排列、经验、期望和情境影响；实际等长线段因此可被看成不等长。

## 对照结果

- `qb-v1-uni-psychology-attention-perception-01`：**verified**。官方答案 C 与独立答案一致。A 项注意分配、B 项知觉恒常性、D 项知觉整体性均不描述“从多种声音中选取一个来源并加工”，三项确实错误且区分明确。解析以“正确答案：C。”开头，逐项说明 A/B/D 错因，与答案一致。题干自包含、无答案泄漏；作为基本概念辨析题，难度符合 `single/basic`。
- `qb-v1-uni-psychology-attention-perception-02`：**verified**。官方答案 A 与独立答案一致。B 项“录音第二次播放时变得清晰，说明感觉输入本身发生变化”与“同一段录音”直接矛盾；C 项注意分配解释的是同时做多项任务，不是提示带来的理解差异；D 项恒常性关注刺激条件变化时大小、颜色等属性的稳定性，且“缺乏提示也能稳定识别”与题干结果相反。解析对 A 的正确机制（知识经验、期望影响组织与解释）及 B/C/D 错因说明充分，与答案一致；难度符合 `single/standard`。
- `qb-v1-uni-psychology-attention-perception-03`：**verified**。参考答案覆盖三个小问：第（1）问准确区分并说明注意分配与选择性注意，并指出资源有限、难度增加易出错；第（2）问指出知觉恒常性，结合大小与颜色说明；第（3）问指出错觉/主动建构，说明知觉并非被动复制而受经验、期望、情境影响，均与独立要点一致。评分要点分点、可操作，并接受“注意的指向与集中”“从背景中分出对象”“大小恒常性”“颜色恒常性”“自上而下加工”“知觉的解释性”等合理等价表述；未要求必须写出“缪勒-莱尔错觉”名称，不会误扣。解析说明三问主线与常见混淆（注意分配与选择性注意、恒常性与错觉），无事实错误；难度符合 `short/standard`。

## 格式与范围检查

- 顶层字段齐全且值正确：`schemaVersion=1`、`bankVersion="v1"`、`stageId="university"`、`clusterId="uni-psychology"`、`pointId` 与文件名一致、`topic="注意与知觉"` 与知识卡一级标题一致、`generatedAt="2027-01-01"`。
- 3 题的 id 为 `qb-v1-uni-psychology-attention-perception-01/02/03`，kind/difficulty 依次为 single/basic、single/standard、short/standard；单选 options 恰为 A–D 且文本不重复，answer 恰 1 个字母，reference 为空；简答 options 与 answer 均为空数组，reference 含“参考答案”“评分要点”“等价表述”。
- 全部题干、选项、解析无外部链接、图片、代码围栏、占位符与组合项；无 §；题目不涉及公式，`$` 无需使用。题干互不重复，内容均落在知识卡范围内（注意的选择与分配、知觉的主动性与恒常性、错觉）。答案字母分布为 01=C、02=A。

## 修复与复核

无需修复。本点未发现 issue，未改动 `bank/points/` 或 `points/` 任何文件。
