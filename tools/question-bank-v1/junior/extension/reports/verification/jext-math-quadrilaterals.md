# 验证记录 · 四边形（jext-math-quadrilaterals）

- 验证者：jext-v1-math-b
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-math-quadrilaterals.json`、`bank/points/jext-math-quadrilaterals.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立求解并写下答案与关键步骤，用 Node 核算正多边形外角、平行四边形对角线、中点四边形反例、菱形面积与高，并对第 03 题构造具体坐标实例验证；随后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布、条件充分性与范围。验证期间未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **D（10）**。任意多边形外角和 360°，正多边形每个外角相等，n=360°÷36°=10。A=6 对应外角 60°，B=8 对应 45°，C=9 对应 40°。Node 核对。
- **02（single/standard）**：独立答案 **C（15）**。平行四边形对角线互相平分：OC=AC/2=4，OD=BD/2=5；对边相等：CD=AB=6；△OCD 周长=4+5+6=15。Node 核验存在性：△AOB 三边 4、5、6 满足三边关系，可构成平行四边形；D=19（8+5+6，未平分 AC）、A=12（4+5+3）、B=14（4+5+5）与解析一致。
- **03（short/standard）**：独立答案：**连接对角线 AC 与 BD 交于 O；OA=OC、OB=OD；由 B、E、F、D 依次排列及 BE=DF 得 OE=OB−BE、OF=OD−DF，故 OE=OF；四边形 AECF 的对角线 AC、EF 互相平分，故 AECF 是平行四边形**。Node 坐标实例：平行四边形 A(0,0)、B(4,0)、C(5,2)、D(1,2)，O=(2.5,1)，BD=√13≈3.6056；取 BE=DF=1 得 E≈(3.1679,0.5547)、F≈(1.8321,1.4453)，OE=OF≈0.8028，且 AE=FC≈3.2161、AF=EC≈2.3335，四边形 AECF 两组对边分别相等。
- **04（multi/standard）**：独立答案 **ACD**。A：矩形加“对角线互相垂直”⇒ 邻边相等 ⇒ 正方形，对；B：对角线相等的四边形不一定是矩形，反例：等腰梯形 A(0,0)、B(6,0)、C(5,2)、D(1,2) 中 AC=BD=√29≈5.385，但 ∠DAB≈63.43°≠90° 且对角线中点分别为 (2.5,1)、(3.5,1) 不重合，连平行四边形都不是，错；C：一组对边平行且相等 ⇒ 平行四边形，对；D：菱形四边相等、对角线互相垂直平分，对。
- **05（single/challenge）**：独立答案 **B（24/5）**。对角线互相垂直平分，半对角线为 3、4 ⇒ 边长 BC=√(3²+4²)=5；面积 S=½×6×8=24；BC 边上的高 h=S/BC=24/5=4.8。A=5 是边长，C=12/5 是面积一半除以边长，D=48/5 是对角线乘积除以边长。Node 核对。

## 对照结果

### 01 · `qb-v1-jext-math-quadrilaterals-01`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D（10）一致；解析以“正确答案：D。”开头。
- 唯一性与干扰项：360÷36=10；A=6（60°）、B=8（45°）、C=9（40°）均不符，解析对三项的对应外角计算准确，D 唯一。
- 解析核对：外角和 360° 与正多边形外角相等两个依据、边数计算均正确。
- 难度与范围：basic，正多边形外角求边数，对应 keyPoints 1；题干自包含、无图。

### 02 · `qb-v1-jext-math-quadrilaterals-02`

- 结论：**verified**
- 答案一致：`answer=["C"]`，与独立答案 C（15）一致；解析以“正确答案：C。”开头。
- 唯一性与干扰项：OC=4、OD=5、CD=6 ⇒ 15；D=19（未平分 AC）、A=12（CD 误取 3）、B=14（CD 误取 5）均错，解析对 D、A、B 的错因算式核对无误，C 唯一。
- 解析核对：对角线互相平分、对边相等、△OCD 三边求和，步骤正确；题设数据可实现。
- 难度与范围：standard，平行四边形对角线性质+三角形周长，对应 keyPoints 2、5；无图、自包含。

### 03 · `qb-v1-jext-math-quadrilaterals-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，先得 OA=OC、OB=OD；再由 BE=DF 作差得 OE=OF；最后按“对角线互相平分的四边形是平行四边形”判定 AECF，与独立证明及坐标实例一致。
- 评分要点核对：①OA=OC、OB=OD 2 分；②由 BE=DF 与依次排列推 OE=OF 3 分；③指出 AC、EF 交于 O 且互相平分 2 分；④依据定理得出结论 1 分；合计 8 分，可操作；给出用全等证 AE=CF、AE∥CF 等等价方法，核对可行。
- 解析核对：思路（证对角线互相平分）清晰；易错点（把 BE=DF 直接当 OE=OF、忽略依次排列、只证一组对边相等）与本题相符；由 BE=DF 及 B、E、F、D 依次排列可得 BE=DF<BD/2=OB=OD，故 E、F 分居 O 两侧且 OE=OB−BE、OF=OD−DF，参考证明成立。
- 难度与范围：standard，平行四边形性质与判定+全等/对角线法，对应 keyPoints 2、5；条件充分（B、E、F、D 依次排列保证 E、F 在 BD 上且分居 O 两侧），结论唯一；无图、自包含。

### 04 · `qb-v1-jext-math-quadrilaterals-04`

- 结论：**verified**
- 答案一致：`answer=["A","C","D"]`，与独立答案 ACD 一致；解析以“正确答案：ACD。”开头。
- 完整性与干扰项：A（矩形+对角线垂直⇒菱形⇒正方形）、C（一组对边平行且相等）、D（菱形边与对角线性质）均正确；B 错，数值反例 AC=BD=√29 的四边形不是矩形（对角线不互相平分）。多选无漏选、无多选。
- 解析核对：A 的“矩形+菱形⇒正方形”、C 的判定定理、D 的菱形性质均准确；B 用“两条长度相等但不互相平分的线段作对角线”构造反例，思路成立（我的等腰梯形实例即为具体化）。
- 难度与范围：standard，矩形/菱形/正方形的判定与性质辨析，对应 keyPoints 3；未要求梯形中位线或等腰梯形判定，B 的反例只用一般四边形构造，符合 avoid；题干标注“（多选）”，无图、自包含。

### 05 · `qb-v1-jext-math-quadrilaterals-05`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案 B（24/5）一致；解析以“正确答案：B。”开头。
- 唯一性与干扰项：半对角线 3、4 ⇒ 边长 5；面积 24；高 24/5。A=5（边长）、C=12/5（面积一半除以边长）、D=48/5（对角线乘积除以边长）均错，解析对对 A、C、D 的归因与数值核算一致，B 唯一。
- 解析核对：对角线互相垂直平分→半对角线→勾股定理求边→对角线乘积一半求面积→面积法求高，步骤完整正确。
- 难度与范围：challenge，菱形对角线+勾股定理+面积法，对应 keyPoints 2、5；条件充分（AC=6、BD=8 确定菱形，边长 5、面积 24、高 24/5 唯一）；无图、自包含。

## 元数据核对

- **标识与计划**：`id`、`categoryId`、`title` 与 `taxonomy-plan.json` 完全一致；`level: basic`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: []`（v1 数学无四边形点，合理）；`summary` 准确；`keyPoints` 5 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖多边形内角和与外角和、平行四边形判定与性质、矩形/菱形/正方形判定与性质及包含转化、三角形中位线与中点四边形、对角线/全等/面积法；`avoid` 排除梯形中位线、等腰梯形判定、圆内接四边形、复杂辅助线竞赛题，并要求文字给全条件。题 01 对应 keyPoints 1；02 对应 2、5；03 对应 2、5；04 对应 3；05 对应 5，全部在 scope 内，未超纲、无 avoid 冲突；未涉及梯形中位线或圆内接四边形。元数据本身准确、无明显错误。
- **抽样说明（不构成 issue）**：keyPoint 4“三角形中位线与中点四边形的形状判断”在本点 5 题中未单独设题，属 5 题容量抽样限制；其余 4 条 keyPoints 均有题覆盖，不影响 5 题合规与 verified。
- 几何条件全部文字给出，无图依赖。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为数学分类第 12 个知识点。按指南第 5 节公式：01 应为 D、02 应为 C、04 应为 ACD、05 应为 B；实际答案分别为 D、C、ACD、B，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、3 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：ACD。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–4 个；题 ID 为 `qb-v1-jext-math-quadrilaterals-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对，未见 `\\(`、`\\[`、`§` 等格式问题；题干无“如图”类依赖。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-math-triangles-congruence,jext-math-pythagorean,jext-math-similarity-trigonometry,jext-math-quadrilaterals,jext-math-circles,jext-math-transformations-views,jext-math-statistics-probability,jext-math-modeling`，结果 **PASS（0 error，0 warning）**，覆盖 8/8 个知识点、40 题；本点 5 题全部计入。

## 修复与复核

无需修复。5/5 题 verified，无 issue。复核方式：对当前文件重新读取并复核独立核算、逐题对照与只读校验，结果一致；验证前后本点 bank/meta 文件内容未变。本轮仅写入 `reports/verification/` 下 8 份数学验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。验证者：jext-v1-math-b；复核日期：2027-01-01。
