# 验证记录 · 勾股定理（math-pythagorean）

- 验证者：writer-economics（独立验证者，未参与 junior-math 写作）
- 日期：2027-01-01
- 结论：通过（3/3 题 verified，无 issue）
- 验证对象：`bank/points/math-pythagorean.json`

## 验证方法

先只提取 3 题的 `prompt` 与 `options`（简答只读 `prompt`），独立完成计算、判断与面积/高的推导并记录；在形成独立判断前未读取 `answer`、`reference`、`explanation`。之后才对照答案与解析，并用 Node 复算各边长、面积与高，检查干扰项、评分要点、难度、知识点归属和格式。

## 独立求解摘要

- `qb-v1-math-pythagorean-01`：独立答案 **A**。$\angle C=90^\circ$，所以 $AB$ 是斜边，$AB=\sqrt{AC^2+BC^2}=\sqrt{6^2+8^2}=\sqrt{100}=10$。B 的 $2\sqrt{7}$ 对应把 6 当作斜边所得 $\sqrt{8^2-6^2}=\sqrt{28}$；C 的 14 是两边直接相加；D 的 100 是只算到平方而忘记开方。
- `qb-v1-math-pythagorean-02`：独立答案 **D**。$AD$ 是 $BC$ 边上的高，$\triangle ABD$、$\triangle ACD$ 均为直角三角形，且 $AB=13$、$AC=15$、$AD=12$。$BD=\sqrt{13^2-12^2}=\sqrt{25}=5$，$CD=\sqrt{15^2-12^2}=\sqrt{81}=9$。因点 $D$ 在边 $BC$ 上，$BC=BD+DC=5+9=14$。追加一致性核算：边长为 13、15、14 的三角形由海伦公式得面积 84，其 14 边上的高为 $2\times84/14=12$，与题设一致；A 的 4 是 $9-5$（把 D 当作在延长线上），B、C 分别只是 $BD$、$CD$。
- `qb-v1-math-pythagorean-03`：独立结果：**（1）直角三角形，最长边 25 米为斜边；（2）$150$ 平方米；（3）最长边上的高为 $12$ 米**。因为 $15^2+20^2=225+400=625=25^2$，由勾股定理的逆定理，该三角形是直角三角形，25 米边所对的角为直角。两直角边为 15 米、20 米，面积 $S=\frac{1}{2}\times15\times20=150$（平方米）；再由等面积关系 $\frac{1}{2}\times25\times h=150$，得 $h=12$（米）。

## 对照结果

- `qb-v1-math-pythagorean-01`：**verified**。`answer` 为 A，与独立解一致。解析明确 $AB$ 为斜边并正确计算 $AB^2=100$、$AB=10$；对 B（误把 6 当斜边，$\sqrt{8^2-6^2}=\sqrt{28}=2\sqrt{7}$）、C（直角边相加 14）、D（100 未开方）的错因说明均经复核属实。basic 难度（直接求斜边）与归属合适；题干、单位与 LaTeX 格式正确。
- `qb-v1-math-pythagorean-02`：**verified**。`answer` 为 D，与独立解一致。解析正确识别两个直角三角形，分别求出 $BD=5$、$CD=9$，并依据“点 D 在边 BC 上”取和得 $BC=14$；对 A（$CD-BD=4$，误按延长线）、B（仅 BD）、C（仅 CD）的错因分析准确。独立海伦公式核算的 13-15-14 三角形及高 12 与题设自洽。standard 难度（双直角三角形）与归属合适；无歧义。
- `qb-v1-math-pythagorean-03`：**verified**。参考答案的逆定理判断、面积 150 平方米及最长边上的高 12 米均与独立解一致。评分要点①—④覆盖平方计算与逆定理、面积及单位、等面积法求高、结论与单位，合计 8 分，并明确接受设三边字母或其他等价面积关系，可操作。解析中的思路（先找最长边检验平方和、用同一面积列等式）与易错点（未判断直角、误把高当直角边、单位写错）均正确。standard 综合应用难度合适；归属勾股定理及其逆定理，未超出知识卡范围；单位与 LaTeX 格式正确。

## 结构与格式检查

- 顶层 `schemaVersion=1`、`bankVersion="v1"`、`stageId="junior"`、`clusterId="junior-math"`、`pointId="math-pythagorean"`、`topic="勾股定理"`、`generatedAt="2027-01-01"` 均正确。
- 3 题恰为 `01 single/basic`、`02 single/standard`、`03 short/standard`；ID 为 `qb-v1-math-pythagorean-01/02/03`；`source="原创"`。
- 选择题均为 A–D 四项、答案恰 1 项、`reference=""`；简答题 `options=[]`、`answer=[]`，`reference` 同时含“参考答案：”与“评分要点：”。
- 未出现 `§`、`lh-question`、`TODO`/`待补充`/占位词、图片或外部链接、组合选项；`$` 定界符成对、LaTeX 命令与花括号平衡。
- 只读运行共享校验器：本工作区 PASS、0 error、0 warning；单选答案分布 A 2 / B 2 / C 2 / D 2。

## 修复与复核

无需修复。3 题全部 verified，未发现答案错误、多解、歧义、超纲、解析不一致或格式问题；本记录未修改 `bank/points/` 或其他文件。
