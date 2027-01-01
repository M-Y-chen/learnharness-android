# 验证记录 · 相似三角形与锐角三角函数（jext-math-similarity-trigonometry）

- 验证者：jext-v1-math-b
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-math-similarity-trigonometry.json`、`bank/points/jext-math-similarity-trigonometry.json`（5 题）
- 验证方法：未参与本点写作。先只读取 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立求解并写下答案与关键步骤，用 Node 核算三角函数值、相似比与面积比、仰角方程、SSA 反例与特殊角三角形，并逐项比较选项数值；随后再读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、格式、答案分布、条件充分性与范围。验证期间未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **B（4/5）**。∠C=90°，AB=√(3²+4²)=5；sin A=BC/AB=4/5。A=3/5 为 cos A，C=3/4 为 tan B，D=4/3 为 tan A。Node 核对。
- **02（single/standard）**：独立答案 **A（4:21）**。DE∥BC ⇒ △ADE∽△ABC；AD:DB=2:3 ⇒ AD:AB=2:5，相似比 2:5，面积比 4:25；四边形 DBCE 占 25−4=21 份，故 S△ADE:S四边形DBCE=4:21。B=4:25 是 △ADE 与 △ABC 的比，C=2:3 只是 AD:DB，D=4:9 把 AD:DB 当相似比。Node 核对。
- **03（short/standard）**：独立答案 **10√3 米**。设 PC=h；在 Rt△PAC 中 ∠PAC=30°，AC=h/tan30°=√3h；在 Rt△PBC 中 ∠PBC=60°，BC=h/tan60°=(√3/3)h。B 在 A、C 之间 ⇒ AB=AC−BC=20，即 20=(2√3/3)h ⇒ h=10√3。Node 回代：BC=10、AC=30、AB=20，tan30°=10√3/30=√3/3、tan60°=10√3/10=√3，均吻合；h≈17.32 米，条件充分且解唯一。
- **04（multi/standard）**：独立答案 **AB**。A：相似三角形对应中线之比等于相似比，正确。B：∠A 为锐角，sin A=3/5 ⇒ 对边 3k、斜边 5k、邻边 4k ⇒ cos A=4/5，正确。C：两边成比例且“有一个角相等”若该角不是夹角（SSA）不一定相似；Node 反例：AB=6、BC=4、∠A=30°，由 sin C=6·sin30°/4=0.75 得 C≈48.59° 或 131.41°，对应 B≈101.41° 或 18.59°、AC≈7.8419 或 2.5504，两三角形均成立且第三边不同，不相似 ⇒ C 错。D：∠C=90°、BC=3、AC=4，tan A=BC/AC=3/4≠4/3 ⇒ D 错。
- **05（single/challenge）**：独立答案 **D（5(√6−√2)）**。∠B=45°、∠C=30° ⇒ ∠A=105°，B、C 均为锐角，作 AD⊥BC 于 D 落在 BC 内；设 AD=h，则 BD=h、CD=√3h，h+√3h=10 ⇒ h=10/(1+√3)=5(√3−1)；AB=√2h=5√2(√3−1)=5(√6−√2)≈5.176。独立用正弦定理复核：AB=10·sin30°/sin105°=5.176（仅用于验证，题目解法仍为作高与特殊角）。A≈19.32（分母有理化符号错）、B≈7.071（误取 h=5）、C≈7.320（等于 2h），均错。

## 对照结果

### 01 · `qb-v1-jext-math-similarity-trigonometry-01`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案 B（4/5）一致；解析以“正确答案：B。”开头。
- 唯一性与干扰项：AB=5，sin A=BC/AB=4/5；A=cos A、C=tan B、D=tan A，均与 sin A 不同，解析对三项的对应关系准确，B 唯一。
- 解析核对：勾股定理求斜边、对边/斜边识别、各选项对应函数值均正确。
- 难度与范围：basic，锐角正弦定义直接应用，对应 keyPoints 3；题干自包含、无图。

### 02 · `qb-v1-jext-math-similarity-trigonometry-02`

- 结论：**verified**
- 答案一致：`answer=["A"]`，与独立答案 A（4:21）一致；解析以“正确答案：A。”开头。
- 唯一性与干扰项：面积比 4:25、四边形占比 21 份 ⇒ 4:21；B 是“△ADE:△ABC”、C 是 AD:DB、D 是 (AD:DB)²，解析均说清，A 唯一。
- 解析核对：DE∥BC 得相似、AD:DB 转化为 AD:AB=2:5、面积比等于相似比平方、四边形面积作差，步骤完整正确。
- 难度与范围：standard，平行线分线段成比例+相似三角形面积比，对应 keyPoints 1、2；未涉及梯形或复杂图形；题干自包含、无图。

### 03 · `qb-v1-jext-math-similarity-trigonometry-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，设 h 后给出 AC=√3h、BC=(√3/3)h，由 AC−BC=20 解出 h=10√3 米（约 17.3 米），与独立求解一致；Node 回代验证两处仰角与 AB=20 均吻合。
- 评分要点核对：①表示 AC=√3h 2 分；②表示 BC=(√3/3)h 2 分；③列 AC−BC=20 2 分；④解出 10√3 米并带单位 2 分；合计 8 分，可操作；给出“设 BC=x，AC=x+20，由 √3x=(x+20)/√3”等价解法，核对正确。
- 解析核对：塔高为公共直角边、两个直角三角形中底边与塔高的倍率、由 B 在 A、C 之间作差，均正确；易错点（误用 AC+BC、tan 对应错、根式解方程漏乘）与本题相符。
- 难度与范围：standard，仰角+特殊角三角函数+方程，对应 keyPoints 4、5、6；测量条件（A、B、C 共线、B 在 A、C 之间、PC⊥地面）完整，答案唯一；未用正弦定理，无图、自包含。

### 04 · `qb-v1-jext-math-similarity-trigonometry-04`

- 结论：**verified**
- 答案一致：`answer=["A","B"]`，与独立答案 AB 一致；解析以“正确答案：AB。”开头。
- 完整性与干扰项：A 为相似三角形性质；B 由 sin A=3/5 得 cos A=4/5；C 以 SSA 反例（AB=6、BC=4、∠A=30° 的两解）验证不相似；D tan A=BC/AC=3/4，非 4/3。多选无漏选、无多选。
- 解析核对：A 的“对应中线之比等于相似比”、B 的 3k/4k/5k 设定、C 的“非夹角时不一定相似”、D 的对边/邻边识别均正确。
- 难度与范围：standard，相似判定与性质+同角三角函数关系辨析，对应 keyPoints 2、3；选项 C 只要求辨析“边边角”不成立，未要求复杂反例；题干标注“（多选）”，无图、自包含。

### 05 · `qb-v1-jext-math-similarity-trigonometry-05`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D（5(√6−√2)）一致；解析以“正确答案：D。”开头。
- 唯一性与干扰项：作高 AD=h，BD=h、CD=√3h，h=5(√3−1)，AB=√2h=5(√6−√2)；数值复核 AB≈5.176，与 D 一致。A 为有理化符号错、B 为 h=5 误值、C 为 2h，解析对三项错因的算式均能复现，D 唯一。
- 解析核对：∠B、∠C 为锐角保证 D 在 BC 上；45°、30° 两个直角三角形关系、方程 h+√3h=10、分母有理化与 √2 倍均正确；未使用正弦/余弦定理。
- 难度与范围：challenge，作辅助线构造直角三角形+特殊角+方程，对应 keyPoints 4、5；三角形由 ASA 唯一确定，答案唯一；条件全部文字给出，无图。

## 元数据核对

- **标识与计划**：`id`、`categoryId`、`title` 与 `taxonomy-plan.json` 完全一致；`level: advanced`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: []`（v1 数学无对应“相似+锐角三角函数”点，合理）；`summary` 准确；`keyPoints` 6 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖比例线段与平行线分线段成比例、相似判定（两角/两边成比例且夹角/三边）与性质（对应边、中线、周长比、面积比）、锐角三角函数定义与同角关系、30°/45°/60° 特殊值、解直角三角形与辅助线、测量/坡度应用及检验；`avoid` 排除正弦定理、余弦定理、非特殊角精确值或查表、依赖图形的测量、复杂航海定位与多解争议。题 01 对应 keyPoints 3；02 对应 1、2；03 对应 4、5、6；04 对应 2、3；05 对应 4、5，**6 条 keyPoints 均有覆盖**，全部在 scope 内；05 用辅助线与特殊角求解，未用正弦定理；04 选项 C 为辨析题、不要求计算非特殊角，符合 avoid。
- **抽样说明（不构成 issue）**：scope 中的“俯角、坡度”未单独设题，属 5 题容量抽样；T03 已覆盖仰角测量，元数据本身准确，无超纲或错误。
- 元数据无明显错误；几何与测量条件全部文字给出，无图依赖。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为数学分类第 11 个知识点。按指南第 5 节公式：01 应为 B、02 应为 A、04 应为 AB、05 应为 D；实际答案分别为 B、A、AB、D，全部一致；01、02、05 答案字母互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、2 个正确项；无组合项；03 为 `options: []`、`answer: []`。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：AB。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”；解析与参考一致。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–4 个；题 ID 为 `qb-v1-jext-math-similarity-trigonometry-01` 至 `-05`；顶层字段与计划一致；UTF-8、2 空格缩进、LF、无 BOM、无制表符；无 TODO、占位、外链、图片、代码围栏或禁用组合项；`$` 定界符成对，未见 `\\(`、`\\[`、`§` 等格式问题；题干无“如图”类依赖。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-math-triangles-congruence,jext-math-pythagorean,jext-math-similarity-trigonometry,jext-math-quadrilaterals,jext-math-circles,jext-math-transformations-views,jext-math-statistics-probability,jext-math-modeling`，结果 **PASS（0 error，0 warning）**，覆盖 8/8 个知识点、40 题；本点 5 题全部计入。

## 修复与复核

无需修复。5/5 题 verified，无 issue。复核方式：对当前文件重新读取并复核独立核算、逐题对照与只读校验，结果一致；验证前后本点 bank/meta 文件内容未变。本轮仅写入 `reports/verification/` 下 8 份数学验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。验证者：jext-v1-math-b；复核日期：2027-01-01。
