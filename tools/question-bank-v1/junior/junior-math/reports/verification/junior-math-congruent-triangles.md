# 验证记录 · 全等三角形（junior-math-congruent-triangles）

- 验证者：writer-economics（独立验证者，未参与 junior-math 写作）
- 日期：2027-01-01
- 结论：通过（3/3 题 verified，无 issue）
- 验证对象：`bank/points/junior-math-congruent-triangles.json`

## 验证方法

先只提取 3 题的 `prompt` 与 `options`（简答只读 `prompt`），独立完成判定与证明，并用 Node 构造反例核算“边边角”等条件；在形成独立判断前未读取 `answer`、`reference`、`explanation`。之后才对照答案与解析，并检查对应顶点、全等依据、评分要点、难度、知识点归属和格式。

## 独立求解摘要

- `qb-v1-junior-math-congruent-triangles-01`：独立答案 **C**。C 是“两角及其中一角的对边分别相等”，即 AAS，能判定全等。A（AAA）只能保证形状相同，例如边长 3、4、5 与 6、8、10 的两个三角形三个角分别相等但不全等；B（SSA）不能保证全等，取两边为 6 和 4、其中边 4 的对角为 $30^\circ$，第三边可约为 $7.84$ 或 $2.55$，得到两个不全等的三角形；D 只有两边相等，条件不足。故只有 C 正确。
- `qb-v1-junior-math-congruent-triangles-02`：独立答案 **B**。已知 $AB=DE$、$\angle A=\angle D$；$\angle A$ 是 $AB$ 与 $AC$ 的夹角，$\angle D$ 是 $DE$ 与 $DF$ 的夹角，因此补充 $AC=DF$ 后满足 SAS。A 补充后为 ASA；D 补充后为 AAS（二者也能判定全等，但依据不是边角边）；C 中 $BC$、$EF$ 分别是 $\angle A$、$\angle D$ 的对边，属于 SSA。用 $AB=DE=6$、$BC=EF=4$、$\angle A=\angle D=30^\circ$ 可构造 $AC/DF\approx7.84$ 或 $2.55$ 两个不全等的三角形，验证 C 不能保证全等。因此唯一符合“边角边”的是 B。
- `qb-v1-junior-math-congruent-triangles-03`：独立证明：在 $\triangle ABC$ 与 $\triangle ADE$ 中，$AB=AD$，$\angle BAC=\angle DAE$，$AC=AE$，满足 SAS，所以 $\triangle ABC\cong\triangle ADE$；再由全等三角形对应边相等得 $BC=DE$。对应顶点为 $A\leftrightarrow A$、$B\leftrightarrow D$、$C\leftrightarrow E$，故 $BC$ 与 $DE$ 对应。

## 对照结果

- `qb-v1-junior-math-congruent-triangles-01`：**verified**。`answer` 为 C，与独立解一致。解析用“第三组角也相等”把 AAS 转化为 ASA 的思路正确：已知两角相等后，第三角也相等，而对边仍是另外两角之间的边；A（AAA）、B（SSA）、D（两边）均不能判定全等，反例核验与解析一致。basic 难度（四种判定条件的直接辨析）与归属合适；题干自包含，无歧义。
- `qb-v1-junior-math-congruent-triangles-02`：**verified**。`answer` 为 B，与独立解一致。解析准确指出 $\angle A$ 是 $AB$ 与 $AC$ 的夹角、$\angle D$ 是 $DE$ 与 $DF$ 的夹角，补充 $AC=DF$ 即得 SAS；A 对应 ASA、D 对应 AAS 的判断正确（二者可判定全等但并非依据 SAS），C 属于 SSA、不能作为一般判定依据，反例已复核。standard 难度（判定依据与对应边角辨析）合适；唯一正确项。
- `qb-v1-junior-math-congruent-triangles-03`：**verified**。参考答案的证明结构完整：先指明 $\triangle ABC$ 与 $\triangle ADE$，按“边—角—边”列出 $AB=AD$、$\angle BAC=\angle DAE$、$AC=AE$，得出 SAS 全等，再由对应边相等得 $BC=DE$。评分要点覆盖三角形识别、条件与夹角说明、全等结论及依据、对应边结论，合计 8 分；并说明写成 $\triangle ACB$ 与 $\triangle AED$ 时按对应顺序列条件同样给分，具有可操作性。解析中的对应顶点、对应边与易错点（误认夹角、对应边找错）均正确。standard 证明题难度与归属合适；题干条件充分，无需图形即可完成证明；LaTeX 中 `\triangle`、`\angle`、`\cong`、`cases` 环境均正确转义。

## 结构与格式检查

- 顶层 `schemaVersion=1`、`bankVersion="v1"`、`stageId="junior"`、`clusterId="junior-math"`、`pointId="junior-math-congruent-triangles"`、`topic="全等三角形"`、`generatedAt="2027-01-01"` 均正确。
- 3 题恰为 `01 single/basic`、`02 single/standard`、`03 short/standard`；ID 为 `qb-v1-junior-math-congruent-triangles-01/02/03`；`source="原创"`。
- 选择题均为 A–D 四项、答案恰 1 项、`reference=""`；简答题 `options=[]`、`answer=[]`，`reference` 同时含“参考答案：”与“评分要点：”。
- 未出现 `§`、`lh-question`、`TODO`/`待补充`/占位词、图片或外部链接、组合选项；`$` 定界符成对、LaTeX 命令与花括号平衡。
- 只读运行共享校验器：本工作区 PASS、0 error、0 warning；单选答案分布 A 2 / B 2 / C 2 / D 2。

## 修复与复核

无需修复。3 题全部 verified，未发现答案错误、多解、歧义、超纲、解析不一致或格式问题；本记录未修改 `bank/points/` 或其他文件。
