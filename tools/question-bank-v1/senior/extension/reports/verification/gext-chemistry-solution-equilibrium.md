# 验证记录 · 水溶液中的离子平衡（gext-chemistry-solution-equilibrium）

- 验证者：gext-v-ch2
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立完成电离、水解、离子浓度比较、滴定与 $K_{sp}$ 计算后，再打开完整题库对照；本点未提前接触答案或解析。

- **01**：独立答案 **C**。A 项常温 pH=0 时 $c(\mathrm{H^+})=1\ \mathrm{mol/L}$，呈强酸性而非中性，错误；B 项纯水升温至 100℃ 时 $K_w$ 增大，$c(\mathrm{H^+})$、$c(\mathrm{OH^-})$ 均增大，pH 减小（仍中性），错误；C 项加 HCl 增大 $c(\mathrm{H^+})$，水的电离平衡逆向移动，但温度不变则 $K_w$ 不变，正确；D 项醋酸部分电离，$c(\mathrm{H^+})<0.1\ \mathrm{mol/L}$，错误。
- **02**：独立答案 **D**。A 项加 $\mathrm{CH_3COONa}$ 增大乙酸根浓度、抑制醋酸电离，$c(\mathrm{H^+})$ 减小，pH 增大，错误；B 项 pH=3 的盐酸稀释 100 倍 pH=5，醋酸稀释时继续电离，pH 小于 5（约 4），错误；C 项 $\mathrm{NH_4^+}$ 水解消耗部分铵根，故 $c(\mathrm{Cl^-})>c(\mathrm{NH_4^+})$，错误；D 项白色 AgCl 转化为淡黄色 AgBr，说明 AgBr 更难溶，$K_{sp}(\mathrm{AgBr})<K_{sp}(\mathrm{AgCl})$，正确。
- **03**：（1）$\mathrm{CH_3COOH}\rightleftharpoons\mathrm{CH_3COO^-}+\mathrm{H^+}$，电离程度小，近似 $K_a\approx c^2(\mathrm{H^+})/c_0$：$c(\mathrm{H^+})\approx\sqrt{1.8\times10^{-5}\times0.10}=1.3\times10^{-3}\ \mathrm{mol/L}$（精确二次式约 $1.33\times10^{-3}$），pH≈2.9。（2）$\mathrm{CH_3COO^-}+\mathrm{H_2O}\rightleftharpoons\mathrm{CH_3COOH}+\mathrm{OH^-}$；水解程度很小，故 $c(\mathrm{Na^+})>c(\mathrm{CH_3COO^-})>c(\mathrm{OH^-})>c(\mathrm{H^+})$。（3）等体积等浓度盐酸与氨水恰好生成 $\mathrm{NH_4Cl}$，$\mathrm{NH_4^+}$ 水解：$\mathrm{NH_4^+}+\mathrm{H_2O}\rightleftharpoons\mathrm{NH_3\cdot H_2O}+\mathrm{H^+}$，溶液呈酸性。（4）开始沉淀时 $Q_c=c(\mathrm{Ag^+})c(\mathrm{Cl^-})=K_{sp}$，$c(\mathrm{Ag^+})=1.8\times10^{-10}/0.10=1.8\times10^{-9}\ \mathrm{mol/L}$。
- **04**：独立答案 **AC**。A 项加水稀释促进醋酸电离，电离程度增大，但体积增大更多，$c(\mathrm{H^+})$ 减小，正确；B 项 pH=11 氨水 $c(\mathrm{OH^-})=10^{-3}\ \mathrm{mol/L}$，由 $K_b$ 估得原浓度约 0.056 mol/L，稀释 100 倍后 $c(\mathrm{OH^-})$ 约 $9.2\times10^{-5}\ \mathrm{mol/L}$，pH≈10 而非 9，错误；C 项 AgCl 在 0.1 mol/L NaCl 中受同离子效应抑制，溶解度小于纯水，正确；D 项加入 $\mathrm{CaCl_2}$ 生成 $\mathrm{CaCO_3}$ 沉淀，$c(\mathrm{CO_3^{2-}})$ 减小使碳酸根水解平衡逆向移动，$c(\mathrm{OH^-})$ 减小、pH 减小，错误。
- **05**：独立答案 **A**。A 加 20.00 mL NaOH 恰好完全中和，生成 $\mathrm{CH_3COONa}$，总体积 40.00 mL，$c(\mathrm{CH_3COONa})=0.0500\ \mathrm{mol/L}$；乙酸根水解使溶液呈碱性，$\mathrm{CH_3COO^-}$ 略减少且 $c(\mathrm{OH^-})>c(\mathrm{H^+})$，故 $c(\mathrm{Na^+})>c(\mathrm{CH_3COO^-})>c(\mathrm{OH^-})>c(\mathrm{H^+})$，正确。B 加 10.00 mL 时为等物质的量醋酸/醋酸钠缓冲体系，$c(\mathrm{H^+})\approx K_a=1.8\times10^{-5}\ \mathrm{mol/L}$，pH≈4.7，呈酸性，错误。C 加入 20.00 mL 时由物料守恒，$c(\mathrm{CH_3COO^-})+c(\mathrm{CH_3COOH})=0.0500\ \mathrm{mol/L}$ 而非 0.1000 mol/L，错误。D 加 10.00 mL 时醋酸电离抑制水的电离，加 20.00 mL 时乙酸根水解促进水的电离，故 20.00 mL 时水的电离程度更大，错误。

## 对照结果

- `qb-v1-gext-chemistry-solution-equilibrium-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，说明加酸抑制水电离而 $K_w$ 不变，并逐项指出 pH=0 为强酸性、升温 pH 减小仍中性、醋酸不完全电离；无第二正确项，basic 定位合适。
- `qb-v1-gext-chemistry-solution-equilibrium-02`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，说明同离子效应使 pH 增大、盐酸与醋酸稀释后的 pH 差异、$\mathrm{NH_4^+}$ 水解及 AgCl→AgBr 转化与 $K_{sp}$ 关系；四个选项互斥，无第二正确项，standard 定位合适。
- `qb-v1-gext-chemistry-solution-equilibrium-03`：verified。参考答案与独立解答一致：（1）$c(\mathrm{H^+})\approx1.3\times10^{-3}\ \mathrm{mol/L}$、pH≈2.9，近似合理并接受 2.87；（2）水解离子方程式可逆号、配平、电荷正确，四种离子顺序正确；（3）酸性判断与 $\mathrm{NH_4^+}$ 水解方程式正确；（4）$1.8\times10^{-9}\ \mathrm{mol/L}$ 及单位正确。评分要点 ①3＋②4＋③2＋④3＝12 分，明确可逆号、电荷、有效数字与等价表述规则，可操作；解析与参考一致。standard 定位合适。
- `qb-v1-gext-chemistry-solution-equilibrium-04`：verified。官方答案 AC，与独立答案一致；题干明确标注“（多选）”；解析以“正确答案：AC。”开头，说明稀释对弱酸电离度与 $c(\mathrm{H^+})$ 的影响、氨水稀释后 pH≈10、AgCl 同离子效应、$\mathrm{CaCO_3}$ 生成使碳酸根水解逆向移动；AC 按字母顺序，2 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-solution-equilibrium-05`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，计算恰好中和时浓度 0.0500 mol/L 与水解顺序，给出半中和时 pH≈4.7、物料守恒 0.0500 mol/L、10 mL 与 20 mL 时水的电离程度比较，逐项排除 B/C/D；方程式与守恒关系准确，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json`、`workplan.json` 一致（`module=反应原理`）；`level=advanced`、`recommended=true` 与电离平衡、pH、盐类水解、离子浓度比较、滴定及 $K_{sp}$ 的高频核心定位相符；`aliases` 5 个、`keyPoints` 5 条，`summary/scope/examFocus/avoid` 齐全，覆盖弱电解质电离、$K_w$/pH、中和滴定与指示剂、水解、三大守恒、沉淀溶解平衡；`avoid` 明确排除缓冲溶液定量、多元弱酸分步定量、活度/离子强度及滴定曲线图像；`v1Links=[]`；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=水溶液中的离子平衡`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-solution-equilibrium-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 4 个；选择题恰 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；解析前缀与答案一致；无额外归属字段。
- 答案目标：01=C、02=D、04=AC、05=A，与 `workplan.json` 的 CH-2 targets 一致；01/02/05 字母 C/D/A 互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...`（CH-2 六点）为 PASS（0 error、0 warning；6/6 点、30 题）；另用只读脚本逐题核对题型/难度、选项、答案目标、解析前缀、评分要点、禁用词、图片/外链与 `v1Links`，均无异常。
- 内容边界：5 题均落在本点 scope 内，无缓冲溶液定量、滴定曲线图像或活度等超纲内容；电离/水解方程式、电荷与物料守恒、$K$ 与 $K_{sp}$ 单位和有效数字准确；无图片/外部依赖、无答案泄漏。原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、电离/水解/守恒/溶度积计算错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未进行全网查重，原创性依据 `source=原创` 及题面自编证据判断；其余无影响结论的疑点。
