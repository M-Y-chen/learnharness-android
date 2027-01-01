# 验证记录 · 开普勒行星运动定律（senior-earth-kepler-laws）

- 验证者：verify-earth
- 日期：2027-01-01
- 结论：通过（3/3 题 verified，无 issue）

验证对象：`senior-earth/bank/points/senior-earth-kepler-laws.json`。验证者未参与本点写作；本记录只写入 `reports/verification/`，未修改任何题目文件。

## 独立求解摘要

方法：先以只读脚本仅输出 `prompt` 与 `options`（简答题仅 `prompt`），在未见 `answer`、`reference`、`explanation` 时完成独立求解并记录如下；之后才打开完整 JSON 对照。数值计算用 Node 复核。

- `qb-v1-senior-earth-kepler-laws-01`：独立答案 **D**。依据开普勒第一定律：行星绕太阳的轨道是椭圆，太阳位于其中一个焦点上。A 的“圆 + 太阳位于圆心”不是该定律的表述；B 错把太阳放在椭圆中心；C 错把焦点写成地球（地球是绕行行星，不是中心天体）。仅 D 正确。
- `qb-v1-senior-earth-kepler-laws-02`：独立答案 **A（8 年）**。以地球为参照 $T_0=1$ 年、半长轴 $a_0$，该行星 $a=4a_0$。同一中心天体下 $T^2/a^3$ 相同，故 $T=(a/a_0)^{3/2}T_0=4^{3/2}=8$ 年（核算：$4^3=64$，$\sqrt{64}=8$）。B=4 年相当于误用 $T\propto a$；C=2 年相当于误用 $T\propto\sqrt{a}$；D=16 年相当于误用 $T\propto a^2$，均错。
- `qb-v1-senior-earth-kepler-laws-03`：独立答案：(1) **27 年**；(2) **公转速率逐渐减小**。步骤：设地球 $T_0=1$ 年、$a_0$，行星 $a=9a_0$；由 $\frac{T^2}{(9a_0)^3}=\frac{T_0^2}{a_0^3}$ 得 $T=9^{3/2}T_0=27$ 年（$9^3=729$，$\sqrt{729}=27$）。(2) 从近日点到远日点，行星到太阳距离 $r$ 单调增大；开普勒第二定律说明相等时间内连线扫过相等面积（面积速度 $r^2\dot\theta/2$ 恒定），近日点附近 $r$ 小、速率大，远日点附近 $r$ 大、速率小，因此该过程中速率逐渐减小。另用活力公式 $v=\sqrt{GM(2/r-1/a)}$ 数值核验：取 $GM=1$、$a=9$、$e=0.5$（$r_p=4.5$、$r_a=13.5$），$r$ 由 4.5 增至 13.5 时 $v$ 由 0.57735 单调降至 0.19245，$v_p/v_a=3=(1+e)/(1-e)$，支持“逐渐减小”。

## 对照结果

- `qb-v1-senior-earth-kepler-laws-01`：**verified**。`answer: ["D"]` 与独立答案一致。A/B/C 逐项确错、互不歧义；解析以“正确答案：D”开头，逐一说明 A（圆轨道、太阳在圆心）、B（太阳在中心）、C（焦点写成地球）的错因；题干自包含、直接指向第一定律，未泄漏答案；`single/basic` 与 01 基线一致，内容属知识卡“轨道定律”。
- `qb-v1-senior-earth-kepler-laws-02`：**verified**。`answer: ["A"]` 与独立答案一致，$4^{3/2}=8$ 复核无误；B/C/D 经核算分别对应误用 $T\propto a$、$T\propto\sqrt{a}$、$T\propto a^2$，确为错误干扰项，无第二项成立。解析与答案一致，完整给出比值推导并解释三个干扰项；题干给出比值、地球周期及“绕太阳/忽略其他行星”条件，自包含、条件充分；`single/standard` 符合 02 基线（1 步比例计算）。LaTeX 仅含 `\propto`、`\frac`，转义正确，解析 12 个 `$` 成对。
- `qb-v1-senior-earth-kepler-laws-03`：**verified**。`reference` 的 (1) 27 年、(2) 逐渐减小及等面积理由与独立求解一致。评分要点可操作：比例关系与代入 9、27 年及单位、速率判断、第二定律理由共 4 点；明确“只有结论没有过程酌情扣分”“误用 $T\propto a$ 或 $T\propto a^2$ 等第（1）问不得分”；“$T^2/a^3$ 为定值”等等价表述被接受。解析与参考答案一致，指出“9 倍/81 倍”及“离太阳越远越快”的易错点，并给出正确逻辑。题干条件充分（$a=9a_0$、$T_0=1$ 年、地球轨道近似圆、忽略其他行星），三小问清晰；`short/standard` 符合 03 基线，第（1）问用第三定律、第（2）问用第二定律，均在知识卡范围内。LaTeX：参考答案 20 个 `$`、解析 6 个 `$`，均成对；`\frac`、`\propto` 转义正确。

## 补充核查（结构、格式与合规）

- **只读结构校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\_shared\tools\validate-bank.mjs F:\Study\qingxue-work\question-bank-v1\senior\senior-earth`（未加 `--write` 参数），结果 **PASS（0 error，0 warning）**；覆盖 3/3 点、9 题（single 6 / short 3；basic 3 / standard 6）；全科单选答案分布 **A 2 / B 2 / C 1 / D 1**。
- **元数据**：`schemaVersion=1`、`bankVersion=v1`、`stageId=senior`、`clusterId=senior-earth`、`pointId=senior-earth-kepler-laws` 均正确；`topic=开普勒行星运动定律` 与种子内容 v3 标题一致；`generatedAt=2027-01-01`。
- **题目格式**：3 题 ID 均为 `qb-v1-senior-earth-kepler-laws-NN`（NN=01–03），全局唯一；01/02 选项恰为 A–D、`answer` 为单字母；03 的 `options=[]`、`answer=[]`，`reference` 含“参考答案 + 评分要点”；`source` 均为“原创”；无重复题干/选项，无“以上都对/都不对”组合项。
- **内容与转义**：字段为合法 UTF-8 JSON；`\\frac`、`\\propto` 等源文件转义正确，解析后 `$` 均成对（02 解析 6 对、03 参考答案 10 对、03 解析 3 对）；无 `§`、`\(...\)`、`\[...\]`、`lh-question`、代码围栏、TODO/待补充/PLACEHOLDER、外部图片或超链接；无答案泄漏或占位内容。
- **原创性**：检索 `question-bank-v1` 工作区，9 道题干（含本点 3 题）均只命中各自文件，未发现与其他题目逐字重复；本点题干为通用知识点的自拟表述，未使用外部图片、链接或引用，来源标注“原创”。
- **范围与难度**：3 题均只考开普勒三定律及周期–半长轴关系，未引入知识卡之外的计算或术语；难度序列 basic → standard → standard 与基线一致；本点 2 道单选答案字母为 D、A，无连续重复，不破坏全科均衡。

## 修复与复核

无需修复。3 题均 verified，无 issue；未改动任何题目文件。结论基于当前 `bank/points/senior-earth-kepler-laws.json` 内容（与校验器读取的同一文件）。
