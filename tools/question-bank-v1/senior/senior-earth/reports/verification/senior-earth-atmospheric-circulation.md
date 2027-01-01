# 验证记录 · 大气环流与气候（senior-earth-atmospheric-circulation）

- 验证者：verify-earth
- 日期：2027-01-01
- 结论：通过（3/3 题 verified，无 issue）

验证对象：`senior-earth/bank/points/senior-earth-atmospheric-circulation.json`。验证者未参与本点写作；本记录只写入 `reports/verification/`，未修改任何题目文件。

## 独立求解摘要

方法：先以只读脚本仅输出 `prompt` 与 `options`（简答题仅 `prompt`），在未见 `answer`、`reference`、`explanation` 时独立求解并记录如下；之后才打开完整 JSON 对照。

- `qb-v1-senior-earth-atmospheric-circulation-01`：独立答案 **B**。理想三圈环流在近地面的气压带：赤道附近为赤道低气压带，南北纬 30° 附近为副热带高气压带，南北纬 60° 附近为副极地低气压带，两极附近为极地高气压带。故副热带高气压带在南北纬 30° 附近；A/C/D 分别是赤道低压、副极地低压、极地高压。仅 B 正确。
- `qb-v1-senior-earth-atmospheric-circulation-02`：独立答案 **A（东北风）**。北半球低纬近地面，气压梯度力由副热带高气压带（约 30°N）指向赤道低气压带，气流总体由北向南；受北半球地转偏向力向右偏转，变为东北风（东北信风）。B（东南风）是南半球东南信风；C（西南风）是北半球中纬西风；D（西北风）与气压梯度方向及偏转结果不符。仅 A 正确。
- `qb-v1-senior-earth-atmospheric-circulation-03`：独立答案：(1) **地中海气候**；主要分布在**南北纬 30°～40° 的大陆西岸**。(2) 夏季受**副热带高气压带**控制，盛行下沉气流，降水少、炎热干燥；冬季受**盛行西风带**控制，西风从海洋带来湿润气流，降水较多、温和。成因：太阳直射点随季节南北移动，气压带、风带随之南北移动；北半球夏季北移，该地受副热带高气压带控制；冬季南移，该地受盛行西风带控制，形成“夏干冬雨”。(3) 除大气环流外，还应考虑**纬度位置、海陆位置、地形、洋流**等（至少两项）。

## 对照结果

- `qb-v1-senior-earth-atmospheric-circulation-01`：**verified**。`answer: ["B"]` 与独立答案一致；四个选项分别对应赤道低压、副热带高压、副极地低压、极地高压，A/C/D 确错且互不歧义；解析列出七个气压带分布并逐项说明 A/C/D 对应气压带，与答案一致；题干用“理想的三圈环流模型”“大致分布”限定，自包含；`single/basic` 符合 01 基线，属知识卡“七个气压带”范围。
- `qb-v1-senior-earth-atmospheric-circulation-02`：**verified**。`answer: ["A"]` 与独立答案一致；北半球低纬近地面风由副高吹向赤道低压、受地转偏向力右偏成东北风，结论与风向约定一致。B 为南半球东南信风、C 为北半球中纬西风、D 与气压梯度及偏转结果不符，均确错；解析说明气压梯度力方向、偏转及三个干扰项；题干限定北半球、低纬、近地面，指向明确；“东北风”即东北信风带风向，无歧义；`single/standard` 需组合气压梯度方向与地转偏向力两步，符合 02 基线，属知识卡气压带、风带与地转偏向力范围。
- `qb-v1-senior-earth-atmospheric-circulation-03`：**verified**。`reference` 的 (1) 地中海气候与 30°～40° 大陆西岸范围、(2) 夏季副高/冬季西风及季节移动成因、(3) 其他气候因素，与独立求解一致。评分要点 4 条可操作：气候类型与分布、夏冬环流与降水成因、气压带风带季节移动、至少两个其他因素，并说明不能只看单一指标；参考答案接受“太阳直射点（或季节）南北移动”的等价表述，第（3）问写出任意两个因素即可。解析与参考答案一致，指出“控制环流写反”和“只答季风、忽略季节移动”等常见错误。题干给出纬度（35°～40°N）、大陆西岸、夏干冬雨特征，条件充分、三问指向明确；`short/standard` 符合 03 基线，地中海气候为知识卡明列类型，未超纲。

## 补充核查（结构、格式与合规）

- **只读结构校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\_shared\tools\validate-bank.mjs F:\Study\qingxue-work\question-bank-v1\senior\senior-earth`（未加 `--write` 参数），结果 **PASS（0 error，0 warning）**；覆盖 3/3 点、9 题（single 6 / short 3；basic 3 / standard 6）；全科单选答案分布 **A 2 / B 2 / C 1 / D 1**。
- **元数据**：`schemaVersion=1`、`bankVersion=v1`、`stageId=senior`、`clusterId=senior-earth`、`pointId=senior-earth-atmospheric-circulation` 均正确；`topic=大气环流与气候` 与种子内容 v3 标题一致；`generatedAt=2027-01-01`。
- **题目格式**：3 题 ID 均为 `qb-v1-senior-earth-atmospheric-circulation-NN`（NN=01–03），全局唯一；01/02 选项恰为 A–D、`answer` 为单字母；03 的 `options=[]`、`answer=[]`，`reference` 含“参考答案 + 评分要点”；`source` 均为“原创”；无重复题干/选项，无“以上都对/都不对”组合项。
- **内容与转义**：字段为合法 UTF-8 JSON；本点无 LaTeX 公式，全部字段 `$` 数量为 0（成对）；无 `§`、`\(...\)`、`\[...\]`、`lh-question`、代码围栏、TODO/待补充/PLACEHOLDER、外部图片或超链接；无答案泄漏或占位内容。
- **原创性**：检索 `question-bank-v1` 工作区，本点 3 道题干均只命中自身文件，未发现与其他题目逐字重复；未使用外部图片、链接或引用；来源标注“原创”。
- **范围与难度**：3 题均围绕三圈环流的气压带、风带及气压带风带季节移动对地中海气候的影响，气候因素（纬度、海陆、地形、洋流）为知识卡明列内容，未超纲；难度序列 basic → standard → standard 与基线一致；本点 2 道单选答案字母为 B、A，不连续重复，不破坏全科均衡。

## 修复与复核

无需修复。3 题均 verified，无 issue；未改动任何题目文件。结论基于当前 `bank/points/senior-earth-atmospheric-circulation.json` 内容。
