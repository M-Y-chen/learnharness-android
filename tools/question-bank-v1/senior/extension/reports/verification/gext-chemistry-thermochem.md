# 验证记录 · 反应热与热化学（gext-chemistry-thermochem）

- 验证者：gext-v-ch2
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立完成盖斯定律组合、热化学方程式书写、键能计算与实验误差分析后，再打开完整题库对照；本点未提前接触答案或解析。

- **01**：独立答案 **D**。A 项需加热才能发生的反应不一定是吸热反应（如碳燃烧需引燃但放热），错误；B 项放热反应中反应物总能量高于生成物总能量，错误；C 项热化学方程式化学计量数表示物质的量，可写分数，错误；D 项同种物质不同聚集状态能量不同，书写热化学方程式必须注明聚集状态，正确。
- **02**：独立答案 **C**。目标反应 $\mathrm{C(s)}+\frac{1}{2}\mathrm{O_2(g)}=\mathrm{CO(g)}$ 可由 ① − $\frac{1}{2}$② 得到：①为 $\mathrm{C+O_2=CO_2}$，$\frac{1}{2}$②为 $\mathrm{CO+\frac{1}{2}O_2=CO_2}$，相减消去 $\mathrm{CO_2}$ 得目标反应。$\Delta H=\Delta H_1-\frac{1}{2}\Delta H_2=-393.5-(-283.0)=-110.5\ \mathrm{kJ\cdot mol^{-1}}$，C 对；A 为符号错误，B 为 CO 燃烧的 $\Delta H$，D 为错误相加。
- **03**：（1）$\mathrm{CH_4(g)}+2\mathrm{O_2(g)}=\mathrm{CO_2(g)}+2\mathrm{H_2O(l)}$ $\Delta H=-890.3\ \mathrm{kJ\cdot mol^{-1}}$。（2）目标反应可由 ①+④−②−③ 得到：$\Delta H=(-393.5)+(-44.0)-(-285.8)-(-283.0)=+131.3\ \mathrm{kJ\cdot mol^{-1}}$；核对得 C、H、O 原子及状态均消去正确。（3）偏小；铜导热性好，用铜质搅拌棒代替玻璃搅拌棒会散失更多热量，测得温度差偏小，计算出的中和热数值偏小。（4）$\Delta H=$反应物总键能−生成物总键能$=(436+243)-2\times431=-183\ \mathrm{kJ\cdot mol^{-1}}$。
- **04**：独立答案 **ACD**。A 项等质量碳完全燃烧生成 $\mathrm{CO_2(g)}$ 比生成 $\mathrm{CO(g)}$ 放热多（CO 还可继续燃烧放热），正确；B 项放热反应 $\Delta H=$反应物总键能−生成物总键能$<0$，即反应物总键能小于生成物总键能，错误；C 项方程式系数扩大 2 倍，$\Delta H$ 也扩大 2 倍：$-285.8\times2=-571.6\ \mathrm{kJ\cdot mol^{-1}}$，正确；D 项 0.5 mol $\mathrm{H_2SO_4}$ 在稀溶液中完全电离提供 1 mol $\mathrm{H^+}$，与足量 NaOH 生成 1 mol $\mathrm{H_2O(l)}$，放热 $57.3\ \mathrm{kJ}$，正确。
- **05**：独立答案 **B**。目标反应 $\mathrm{CO(g)}+2\mathrm{H_2(g)}=\mathrm{CH_3OH(l)}$ 可由 ③+2②−① 得到：③（CO 燃烧）、2×②（2 mol $\mathrm{H_2}$ 燃烧）减去①（$\mathrm{CH_3OH}$ 燃烧，即逆向 $\mathrm{CO_2}+2\mathrm{H_2O(l)}\to\mathrm{CH_3OH}+\frac{3}{2}\mathrm{O_2}$），消去 $\mathrm{CO_2}$、2 mol $\mathrm{H_2O(l)}$ 与 $\frac{3}{2}\mathrm{O_2}$。$\Delta H=(-283.0)+2(-285.8)-(-726.5)=-128.1\ \mathrm{kJ\cdot mol^{-1}}$，B 对；A 为符号错误，C 为三式直接相加，D 为错误组合。

## 对照结果

- `qb-v1-gext-chemistry-thermochem-01`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，说明聚集状态与能量关系，并逐项指出“需加热≠吸热”、放热反应能量高低、化学计量数可取分数；无第二正确项，basic 定位合适。
- `qb-v1-gext-chemistry-thermochem-02`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，明确目标反应为 ①−$\frac{1}{2}$②，代入 $\Delta H_1-\frac{1}{2}\Delta H_2=-110.5\ \mathrm{kJ\cdot mol^{-1}}$，并说明 A/B/D 的符号或数值来源；无第二正确项，standard 定位合适。
- `qb-v1-gext-chemistry-thermochem-03`：verified。参考答案与独立解答一致：（1）甲烷燃烧热化学方程式的计量数、状态（$\mathrm{H_2O(l)}$）、$\Delta H$ 数值/符号/单位正确；（2）①+④−②−③ 组合正确，逐项代入得 $+131.3\ \mathrm{kJ\cdot mol^{-1}}$；（3）铜导热强、热量散失、温度差偏小、结果偏小，因果链完整；（4）键能关系式与 $-183\ \mathrm{kJ\cdot mol^{-1}}$ 正确。评分要点 ①3＋②3＋③3＋④3＝12 分，含状态/符号/单位扣分与等价组合或键能公式给分规则，可操作；解析与参考一致。standard 定位合适。
- `qb-v1-gext-chemistry-thermochem-04`：verified。官方答案 ACD，与独立答案一致；题干明确标注“（多选）”；解析以“正确答案：ACD。”开头，说明等质量碳完全/不完全燃烧的放热比较、放热反应键能大小关系、热化学方程式系数与 $\Delta H$ 同倍变化、0.5 mol 硫酸提供 1 mol $\mathrm{H^+}$ 对应 57.3 kJ，准确排除 B；ACD 按字母顺序，3 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-thermochem-05`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，明确目标反应为 ③+2②−①，给出 $-283.0+2(-285.8)-(-726.5)=-128.1\ \mathrm{kJ\cdot mol^{-1}}$，并说明 A 符号错误、C 为直接相加、D 为组合/符号错误；计算、状态与单位准确，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json`、`workplan.json` 一致（`module=反应原理`）；`level=advanced`、`recommended=true` 与反应热、热化学方程式、盖斯定律、键能及中和热实验的高频核心定位相符；`aliases` 5 个、`keyPoints` 5 条，`summary/scope/examFocus/avoid` 齐全，覆盖反应热与焓变、热化学方程式正误、盖斯定律、键能、燃烧热/中和热及误差分析；`avoid` 明确排除标准摩尔生成焓查表、熵变/吉布斯自由能、量热计精密构造与大学公式；`v1Links=[]`；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=反应热与热化学`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-thermochem-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 3–5 个；选择题恰 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；解析前缀与答案一致；无额外归属字段。
- 答案目标：01=D、02=C、04=ACD、05=B，与 `workplan.json` 的 CH-2 targets 一致；01/02/05 字母 D/C/B 互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...`（CH-2 六点）为 PASS（0 error、0 warning；6/6 点、30 题）；另用只读脚本逐题核对题型/难度、选项、答案目标、解析前缀、评分要点、禁用词、图片/外链与 `v1Links`，均无异常。
- 内容边界：5 题均落在本点 scope 内，未考标准摩尔生成焓查表、熵变/吉布斯判据或量热计精密构造；热化学方程式状态、系数、$\Delta H$ 符号/单位及盖斯定律组合准确；中和热实验仅作原理与定性误差分析，未编造数据；无图片/外部依赖、无答案泄漏。原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、盖斯定律/键能/反应热计算错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未进行全网查重，原创性依据 `source=原创` 及题面自编证据判断；其余无影响结论的疑点。
