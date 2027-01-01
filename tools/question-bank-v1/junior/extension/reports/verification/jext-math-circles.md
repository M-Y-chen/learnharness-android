# 验证记录 · 圆（jext-math-circles）

- 验证者：jext-v1-math-b
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-math-circles.json`、`bank/points/jext-math-circles.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立求解并写下答案与关键步骤，用 Node 做垂径定理、圆周角、切线判定反例与第 05 题坐标建模核算；随后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布、条件充分性与范围。验证期间未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **A（55°）**。AB 为直径 ⇒ ∠ACB=90°；∠ABC=35° ⇒ ∠BAC=180°−90°−35°=55°。B=35° 是 ∠ABC，C=45° 误作等腰直角，D=145°=180°−35°。Node 核对。
- **02（single/standard）**：独立答案 **B（10）**。作 OC⊥AB，垂径定理得 AC=AB/2=8；OC=6；OA=√(8²+6²)=10。A=8 是半弦，C=6 是弦心距，D=2√7 是 √(8²−6²) 的误用。Node 核对。
- **03（short/standard）**：独立答案：**连接 OC；OA=OC ⇒ ∠OAC=∠OCA；AC 平分 ∠DAB ⇒ ∠DAC=∠OAC（O 在 AB 上，∠OAC=∠BAC），故 ∠DAC=∠OCA，内错角相等 ⇒ AD∥OC；AD⊥CD ⇒ OC⊥CD；C 在圆上、OC 为半径 ⇒ CD 是切线**。Node 构造实例核对：取半径 1、A(−1,0)、B(1,0)、C(−0.5,√3/2)，得 D(−1.25,√3/4)，|OD|=√1.75≈1.3229>1（D 在圆外）；AD·CD=0（AD⊥CD）、∠DAC=∠CAB=60°；OC·CD=0 且 AD∥OC，配置存在且结论成立。
- **04（multi/standard）**：独立答案 **BC**。B：同弧所对圆周角相等，对；C：圆的切线垂直于经过切点的半径，对；A：“平分弦的直径垂直于弦”忽略了弦为直径的例外——取圆半径 1，AB 为 x 轴直径、CD 为直线 y=x 上的直径，CD 过圆心且平分 AB，但两直径夹角 45°≠90°，故 A 错；D：任意三点须不共线才能确定圆——取 (0,0)、(1,0)、(2,0)，其垂直平分线 x=0.5 与 x=1 平行，不存在过三点的圆，故 D 错。
- **05（single/challenge）**：独立答案 **C（4）**。坐标建模：A(0,0)、B(10,0)、O(5,0)、r=5；由 AB 为直径得 ∠ACB=90°，AC=6、AB=10 ⇒ BC=8，取 C(3.6,4.8)（满足 AC=6、|OC|=5）。∠BAC 的平分线方向为 (0.6,0.8)+(1,0)，斜率 1/2，交圆于 D(8,4)（|OD|=5，且 ∠BAD=∠DAC≈26.565°）。过 D 作 AC 的垂线，垂足 E=(4.8,6.4)，AE=8>AC=6，故 E 在 AC 延长线上；DE=√((3.2)²+(−2.4)²)=4，且 DE⊥AC。几何解法同样成立：连 OD、BC，AD 平分与 OA=OD 得 ∠ODA=∠DAC ⇒ OD∥AC；OH⊥AC 于 H，则 H 为 AC 中点、OH=BC/2=4，ODEH 为矩形 ⇒ DE=OH=4。A=3 是 AC/2，B=24/5 是 AB 上的高，D=5 是半径。

## 对照结果

### 01 · `qb-v1-jext-math-circles-01`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A（55°）一致；解析以“正确答案：A。”开头。
- 唯一性与干扰项：直径所对圆周角 90°，三角形内角和得 55°；B=35°、C=45°、D=145° 均错，解析对 B、C、D 的归因准确，A 唯一。
- 解析核对：直径所对圆周角为直角、内角和计算均正确。
- 难度与范围：basic，直径所对圆周角+内角和，对应 keyPoints 3；题干自包含、无图。

### 02 · `qb-v1-jext-math-circles-02`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案 B（10）一致；解析以“正确答案：B。”开头。
- 唯一性与干扰项：半弦 8、弦心距 6 ⇒ 半径 10；A=8（半弦）、C=6（弦心距）、D=2√7（勾股关系用错成相减）均错，解析对 D 的归因“把半径当成较小的边”与算式 √(8²−6²)=√28=2√7 准确，B 唯一。
- 解析核对：垂径定理、勾股定理求半径均正确；弦长 16 与圆半径 10 相容。
- 难度与范围：standard，垂径定理+勾股定理，对应 keyPoints 1；题干自包含、无图。

### 03 · `qb-v1-jext-math-circles-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，连接 OC→等腰得等角→角平分线转化→内错角相等得 AD∥OC→AD⊥CD 得 OC⊥CD→说明 C 在圆上、OC 为半径，判定切线；与独立证明一致，坐标实例验证条件可实现。
- 评分要点核对：①OA=OC 得 ∠OAC=∠OCA 2 分；②结合角平分线得 ∠DAC=∠OCA 2 分；③内错角相等判 AD∥OC 2 分；④转化 OC⊥CD 并说明切线判定条件 2 分；合计 8 分，可操作；注明其他等价证法同等给分。
- 解析核对：思路（连半径、证垂直、说明经过半径外端点）完整；易错点（漏说明 C 在圆上、平行依据错、漏切线判定条件）与本题相符。
- 难度与范围：standard，切线判定+等腰+角平分线+平行线，对应 keyPoints 4；条件充分（D 在圆外且 AD⊥CD 的配置可实现，实例 |OD|≈1.3229>1），结论唯一；无图、自包含。

### 04 · `qb-v1-jext-math-circles-04`

- 结论：**verified**
- 答案一致：`answer=["B","C"]`，与独立答案 BC 一致；解析以“正确答案：BC。”开头。
- 完整性与干扰项：B（同弧圆周角相等）、C（切线垂直于过切点的半径）正确；A 因“弦为直径”的例外不成立，解析明确“平分弦（不是直径）的直径”这一条件；D 因三点共线不存在圆而不成立。多选无漏选、无多选。
- 解析核对：A 的直径反例、D 的共线反例均与我的构造一致；B、C 的定理表述准确。
- 难度与范围：standard，垂径定理推论、圆周角、切线性质、确定圆的条件辨析，对应 keyPoints 2、3、4；属于“点、直线与圆的位置关系/圆的基本性质”范围，未使用相交弦、切割线、圆幂等定理；题干标注“（多选）”，无图、自包含。

### 05 · `qb-v1-jext-math-circles-05`

- 结论：**verified**
- 答案一致：`answer=["C"]`，与独立答案 C（4）一致；解析以“正确答案：C。”开头。
- 唯一性与干扰项：坐标与几何两路均得 DE=4；D 是 ∠BAC 平分线与圆的唯一交点（不含 A 的弧 BC 的中点），E 为垂足且 AE=8>6 落在 AC 延长线上，DE 唯一；A=3、B=24/5、D=5 分别对应 AC 一半、AB 上高、半径，解析归因准确。
- 解析核对：连 OD、BC；∠ODA=∠DAC 得 OD∥AC；H 为 AC 中点、OH=BC/2=4；OD∥EH、DE∥OH 得矩形 ODEH，DE=OH=4；所有平行/垂直/矩形依据与数值均正确；条件充分（AB=10、AC=6 确定 △ABC 的两边与直角，C 的位置关于 AB 对称但 DE 不变），答案唯一。
- 难度与范围：challenge，圆周角、角平分线、平行线、矩形综合，对应 keyPoints 1、2、4、6；未用相交弦/切割线/圆幂定理，未用圆的方程或解析几何（坐标仅用于验证）；无图、自包含。

## 元数据核对

- **标识与计划**：`id`、`categoryId`、`title` 与 `taxonomy-plan.json` 完全一致；`level: advanced`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: []`（v1 数学无“圆”点，合理）；`summary` 准确；`keyPoints` 6 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖垂径定理及推论、圆心角/弧/弦关系、圆周角定理及推论（直径对直角、同弧/等弧圆周角相等）、点/直线与圆的位置关系、切线判定与性质、切线长定理、弧长/扇形面积/圆锥侧面积、常用辅助线与简单分类；`avoid` 排除相交弦定理、切割线定理、圆幂定理、四点共圆、托勒密定理、圆的方程与解析几何、依赖图形的复杂阴影面积。题 01 对应 keyPoints 3；02 对应 1；03 对应 4；04 对应 2、3、4（并涉及“不在同一直线上的三点确定圆”这一圆的基本性质）；05 对应 1、2、4、6，全部在 scope 内；未使用相交弦、切割线、圆幂等被排除定理，符合 avoid。元数据本身准确、无明显错误。
- **抽样说明（不构成 issue）**：keyPoint 5“弧长、扇形面积及圆锥侧面积”在本点 5 题中未单独设题，属 5 题容量抽样限制；其余 keyPoints 均有题覆盖或体现（keyPoint 6 在 05 的圆中辅助线与 04 的直径例外辨析中体现），不影响 5 题合规与 verified。
- 几何条件全部文字给出，无图依赖。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为数学分类第 13 个知识点。按指南第 5 节公式：01 应为 A、02 应为 B、04 应为 BC、05 应为 C；实际答案分别为 A、B、BC、C，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、2 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：BC。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–5 个；题 ID 为 `qb-v1-jext-math-circles-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对，未见 `\\(`、`\\[`、`§` 等格式问题；题干无“如图”类依赖。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-math-triangles-congruence,jext-math-pythagorean,jext-math-similarity-trigonometry,jext-math-quadrilaterals,jext-math-circles,jext-math-transformations-views,jext-math-statistics-probability,jext-math-modeling`，结果 **PASS（0 error，0 warning）**，覆盖 8/8 个知识点、40 题；本点 5 题全部计入。

## 修复与复核

无需修复。5/5 题 verified，无 issue。复核方式：对当前文件重新读取并复核独立核算、逐题对照与只读校验，结果一致；验证前后本点 bank/meta 文件内容未变。本轮仅写入 `reports/verification/` 下 8 份数学验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。验证者：jext-v1-math-b；复核日期：2027-01-01。
