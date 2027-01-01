# 验证记录 · 反比例函数（jext-math-inverse-proportion）

- 验证者：jext-v1-math-a
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-math-inverse-proportion.json`、`bank/points/jext-math-inverse-proportion.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立写下答案与关键步骤，并用 Node 实际求解、坐标面积与最短路径穷举核算；随后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布与范围。验证期间未改动题库与元数据。
- 复核更新：作者 jext-w1-math-a 修订第 02 题解析后，验证者于 2027-01-01 只读复核，更新本记录的“修订与复核”和“修复与复核”；结论不变。

## 独立求解摘要

- **01（single/basic）**：独立答案 **B**。反比例函数 `y=12/x` 上点的横纵坐标之积为 12。A：2×4=8；B：3×4=12；C：(−3)×4=−12；D：(−4)×3=−12。仅 B 在图象上。Node 核算。
- **02（single/standard）**：独立答案 **A**。把 (−2,3) 代入 `y=k/x` 得 `k=(−2)×3=−6`，即 `y=−6/x`；把 (1,m) 代入得 `m=−6/1=−6`。A=−6；B=6（漏负号）、C=−3、D=3 均错。Node 核算。
- **03（short/standard）**：独立答案 **（1）k=8，B(2,4)；（2）6**。A(−4,m) 在 `y=x+2` 上：m=−4+2=−2，A(−4,−2)；代入 `y=k/x` 得 k=(−4)×(−2)=8；联立 `x+2=8/x` → `x^2+2x−8=0` → (x+4)(x−2)=0 → x=−4（A）或 x=2，此时 y=4，B(2,4)。直线 `y=x+2` 交 y 轴于 C(0,2)，OC=2；A、B 到 y 轴距离分别为 4、2，`S△AOB=S△AOC+S△BOC=1/2×2×4+1/2×2×2=4+2=6`。Node 用鞋带公式核对面积=6。
- **04（multi/standard）**：独立答案 **ABC**。A：2×3=6，正确；B：k=6>0，两支分别在第一、三象限，正确；C：x<0 的一支在第三象限，k>0 时在每一支上 y 随 x 增大而减小，正确（Node 取 x=−1、−2、−3 得 y=−6、−3、−2）；D：若 (a,b) 在图象上则 ab=6，而 (a,−b) 的乘积为 −ab=−6≠6，不在图象上，错误。
- **05（single/challenge）**：独立答案 **D（2√5）**。联立 `−x+4=3/x`（x>0）得 `x^2−4x+3=0` → x=1 或 3，故 A(1,3)、B(3,1)。作 A 关于 x 轴的对称点 A′(1,−3)，则 PA=PA′，`PA+PB=PA′+PB≥A′B=√((3−1)²+(1−(−3))²)=√20=2√5`。直线 A′B 的斜率为 2、方程为 y=2x−5，交 x 轴于 P(5/2,0)，P 在线段 A′B 上，等号可取。Node 在 x 轴上以 0.001 步长穷举，最小和≈4.472136，出现在 p≈2.500，与 2√5 一致。A=2√2（AB 的长）、B=4（横纵坐标差绝对值之和）、C=√10（OA 或 OB 的长），均非最小值；D 唯一。

## 对照结果

### 01 · `qb-v1-jext-math-inverse-proportion-01`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案 B 一致；`explanation` 以“正确答案：B。”开头。
- 唯一性与干扰项：B 的横纵坐标积为 12；A 积为 8，C、D 积均为 −12，均不在图象上；B 唯一。
- 解析核对：以“图象上点的横纵坐标之积等于 12”逐一计算，A、C、D 的乘积与结论均准确；与答案一致。
- 难度与范围：basic，判断点是否在反比例函数图象上，属 keyPoints 2；题干自包含、无图。

### 02 · `qb-v1-jext-math-inverse-proportion-02`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A 一致；解析开头“正确答案：A。”。
- 唯一性与干扰项：k=−6、m=−6；A 正确，B（6）为符号错误，C=−3、D=3 均不满足 `xy=−6`；Node 核对。
- 解析核对：待定系数法与“横纵坐标积为 k”两种方法均得 m=−6；修订后对 B（漏负号得 6）、C（−3 与正确的 k=−6 不符）、D（符号与代入计算错误得到 3）的说明与选项数值、正确答案一致，无新问题（复核见文末）。
- 难度与范围：standard，求 k 与函数值，属 keyPoints 1、2；题干自包含、无图。

### 03 · `qb-v1-jext-math-inverse-proportion-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，结论 k=8、B(2,4)、面积 6，与独立答案一致；求 m、k、联立求解、分割求面积的过程与 `explanation` 一致。
- 评分要点核对：①求 m=−2 得 A 坐标 1 分；②求 k=8 得 1 分；③联立求另一交点 B(2,4) 得 2 分；④分割求面积 6 得 3 分；⑤规范完整 1 分；合计 8 分。注明等价割补方法同等给分、只写结果无过程酌扣 1 分，可操作。
- 解析核对：思路（待定系数、联立转一元二次、用 y 轴交点分割）、易错点（符号、漏排除已知交点、点到 y 轴距离取绝对值）、检验均准确；与答案一致。
- 难度与范围：standard，一次函数与反比例函数交点及面积，属 keyPoints 2、3；无图、自包含；条件充分、B 唯一。方程 `x^2+2x−8=0` 的根 −4、2 分别对应 A、B，未遗漏或增根。

### 04 · `qb-v1-jext-math-inverse-proportion-04`

- 结论：**verified**
- 答案一致：`answer=["A","B","C"]`，与独立答案 ABC 一致；解析开头“正确答案：ABC。”。
- 完整性与干扰项：A、B、C 正确；D 由 `ab=6` 得 `a(−b)=−6≠6`，确错。多选无漏选、无多选。
- 解析核对：点坐标乘积、象限、同一支上的增减性、点对称性逐项说明；特别指出“只在同一支上”这一关键条件；与答案一致。
- 难度与范围：standard，反比例函数图象与性质辨析，属 keyPoints 1、2、4；不涉及跨支比较增减性或双曲线渐近线；题干标注“（多选）”；无图、自包含。

### 05 · `qb-v1-jext-math-inverse-proportion-05`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D 一致；解析开头“正确答案：D。”。
- 唯一性与干扰项：联立解得 A(1,3)、B(3,1)；轴对称得 `A′B=2√5`，且交点 P(5/2,0) 在 x 轴上、等号可取；Node 穷举最小和≈4.472136 与 2√5 一致。A=2√2 是 AB 长（线段 AB 不与 x 轴相交，P 不能取在 AB 上），B=4 为横纵坐标差绝对值之和，C=√10 为 OA（或 OB）长，均非所求；D 唯一。
- 解析核对：求交点、作对称点、勾股定理求 A′B、求 P 坐标、比较选项均正确；对 A、B、C 的来源说明经核对成立（AB=2√2、OA=OB=√10）；与答案一致。
- **条件充分性与唯一性**：`x>0` 限定两支中的第一象限分支，保证交点恰为 A、B；A、B 横坐标 1<3，顺序明确；P 为 x 轴上任意动点，反射后 `A′B` 为最短距离，交点在 x 轴上故最小值可取到；最小值与取到位置唯一。条件充分，无歧义。
- 难度与范围：challenge，反比例函数与一次函数交点+轴对称最短路径+勾股定理，属 keyPoints 3、4、5；距离用勾股定理与坐标差解决，未使用高中解析几何；全部文字条件，不依赖图形；未涉及复杂二次函数或渐近线，符合 avoid。

## 元数据核对

- **标识与计划**：`id`、`categoryId`、`title` 与 `taxonomy-plan.json` 完全一致；`level: advanced`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: ["junior-math-inverse-proportion"]`，该 ID 在 v1 `junior-math` 题库中真实存在；`summary` 准确；`keyPoints` 5 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖反比例函数概念、图象象限与增减性、待定系数与比较函数值、与一次函数交点、由图象点确定 k 或坐标、与坐标轴/面积/轴对称最短路径等综合应用；`avoid` 排除与复杂二次函数综合、渐近线、跨支比较增减性、复杂物理公式、依赖图形、高中解析几何方法。题 01、02 对应点在图象上/待定系数，03 对应交点与面积，04 对应图象性质与增减性，05 对应轴对称最短路径，5 条 keyPoints 均覆盖，**全部在 scope 内**，无超纲、无 avoid 冲突。
- 元数据无明显错误；advanced 定位与 05 的多步综合难度相符；题目条件、交点范围与最值可取性均已核对。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为数学分类第 7 个知识点。按指南第 5 节公式：01 应为 B、02 应为 A、04 应为 ABC、05 应为 D；实际答案分别为 B、A、ABC、D，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、3 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：ABC。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–5 个；题 ID 为 `qb-v1-jext-math-inverse-proportion-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-math-real-numbers,jext-math-integral-expressions,jext-math-fractions-radicals,jext-math-equations,jext-math-inequalities,jext-math-linear-functions,jext-math-inverse-proportion,jext-math-quadratic-functions`，结果 **PASS（0 error，0 warning）**，覆盖 8/8 个知识点、40 题；本点 5 题全部计入。

## 修订与复核（原非阻塞性建议，已解决）

- 原验证记录曾指出：`qb-v1-jext-math-inverse-proportion-02` 的 `explanation` 称“选项 C 是把横坐标 −2 误当成 k 的值”。若 k=−2，则 `y=−2/x`，x=1 时 m=−2，并非选项 C 的 −3；该错因归因与选项数值不符。原记录将其列为非阻塞性编辑建议（不构成 issue），并建议改述 C 的错因、使 D 的说明更具体。
- 作者修订（jext-w1-math-a）：已仅修改 `qb-v1-jext-math-inverse-proportion-02` 的 `explanation`；C 的说明改为“−3 是乘积计算错误的结果，与正确的 k=−6 不符”；B（漏负号得 6）、D（符号与代入计算错误共同作用得到 3）的说明保留。
- 复核：重新读取当前 `bank/points/jext-math-inverse-proportion.json`，并用 Node 核算：`k=(−2)×3=−6`、`m=−6/1=−6`（A 正确）；B=6、C=−3、D=3 均不满足 `1×m=−6`。新解析不再出现“误把 −2 当作 k 得 −3”的错误推导；C 被明确定位为与正确 `k=−6` 不符的乘积计算错误，D 为符号与代入错误所得，二者确错且不再含与数值矛盾的归因；B 的符号错因明确。C、D 的说明较概括，但 B 已给出具体错因，解析满足“说明正确理由并解释至少一个主要干扰项错因”；正确项 A 的推导、解析开头“正确答案：A。”及数值均未改变，未发现新问题。Q02 的 `prompt`、`options`、`answer`、`reference`、`tags`、`source` 与首次验证一致；复核 5 题的题号、题型、答案、解析开头及第 03 题 `reference` 均与首次验证一致；元数据文件未修改（修改时间仍为 13:48:55），其余 6 个数学 bank 文件未修改；只读校验 **PASS（0 error，0 warning）**。原建议已关闭。

## 修复与复核

- 首次验证结论为 5/5 题 verified、无阻断性 issue，另有 1 条非阻塞性解析文字建议；作者 jext-w1-math-a 已按建议修订。
- 修订与复核结论：仅 `qb-v1-jext-math-inverse-proportion-02` 的 `explanation` 变更（C 改为“乘积计算错误的结果，与正确的 k=−6 不符”；B、D 说明保留），答案 A、题干、选项、`reference` 等未变。Node 核算确认 `k=−6`、`m=−6`，B=6、C=−3、D=3 均错；新解析不再有“k=−2 得 −3”的错误归因，未引入新问题；解析开头“正确答案：A。”与 `answer` 一致。只读校验 **PASS（0 error，0 warning）**，覆盖 8/8 点、40 题。
- 复核后维持 **通过（5/5 题 verified，无 issue）**。本轮只读复核并更新本记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件；其余 6 份数学记录未改。验证者：jext-v1-math-a；复核日期：2027-01-01。
