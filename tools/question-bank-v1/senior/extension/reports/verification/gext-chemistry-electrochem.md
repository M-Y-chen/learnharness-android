# 验证记录 · 电化学（gext-chemistry-electrochem）

- 验证者：gext-v-ch2
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立完成电极判断、电极反应式配平、电子守恒与定量计算后，再打开完整题库对照；本点未提前接触答案或解析。

- **01**：独立答案 **B**。A 项原电池电子从负极经导线流向正极，错误；B 项负极失电子发生氧化反应、正极得电子发生还原反应，正确；C 项电解池阳极发生氧化反应，错误；D 项原电池中阳离子向正极移动、阴离子向负极移动，错误。
- **02**：独立答案 **A**。A 项钢铁潮湿空气中发生吸氧腐蚀，正极 $\mathrm{O_2}+2\mathrm{H_2O}+4\mathrm{e^-}=4\mathrm{OH^-}$，正确；B 项酸性较强时主要发生析氢腐蚀，负极 $\mathrm{Fe}-2\mathrm{e^-}=\mathrm{Fe^{2+}}$ 而非 $\mathrm{Fe^{3+}}$，错误；C 项镀锌铁破损后 Zn 比 Fe 活泼，Zn 作负极被腐蚀、Fe 被保护，错误；D 项外加电流法保护钢闸门时应将钢闸门接电源负极作阴极，错误。
- **03**：（1）阳极 $2\mathrm{Cl^-}-2\mathrm{e^-}=\mathrm{Cl_2}\uparrow$；总反应 $2\mathrm{Cl^-}+2\mathrm{H_2O}\xrightarrow{\text{电解}}2\mathrm{OH^-}+\mathrm{H_2}\uparrow+\mathrm{Cl_2}\uparrow$；阳极产物检验：湿润淀粉-KI 试纸靠近阳极变蓝。（2）粗铜接电源正极（作阳极）；阴极 $\mathrm{Cu^{2+}}+2\mathrm{e^-}=\mathrm{Cu}$；$c(\mathrm{Cu^{2+}})$ 减小，因为阳极上 Zn、Fe、Ni 等较活泼杂质也失电子溶解，而阴极只有 $\mathrm{Cu^{2+}}$ 析出，阳极溶解的 Cu 少于阴极析出的 Cu。（3）通 $\mathrm{H_2}$ 一极为负极，负极 $\mathrm{H_2}-2\mathrm{e^-}+2\mathrm{OH^-}=2\mathrm{H_2O}$；正极 $\mathrm{O_2}+2\mathrm{H_2O}+4\mathrm{e^-}=4\mathrm{OH^-}$。（4）$n(\mathrm{Cu})=0.64/64=0.010\ \mathrm{mol}$，阴极析铜得电子 $0.020\ \mathrm{mol}$；阳极发生 $2\mathrm{H_2O}-4\mathrm{e^-}=\mathrm{O_2}\uparrow+4\mathrm{H^+}$，由电子守恒 $n(\mathrm{O_2})=0.020/4=0.0050\ \mathrm{mol}$，标况体积 $0.0050\times22.4=0.112\ \mathrm{L}=112\ \mathrm{mL}$。
- **04**：独立答案 **AB**。A 项 Zn 比 Cu 活泼，Zn 为负极溶解，Cu 为正极，$\mathrm{H^+}$ 在 Cu 表面得电子放出 $\mathrm{H_2}$，电子由 Zn 经导线流向 Cu，正确；B 项氢氧燃料电池中 $\mathrm{H_2}$ 在负极发生氧化反应，正确；C 项电解池阳极接电源正极、发生氧化反应，错误；D 项电镀时镀件接电源负极作阴极、镀层金属作阳极，错误。
- **05**：独立答案 **D**。$n(\mathrm{Cu^{2+}})=0.20\times0.20=0.040\ \mathrm{mol}$，$n(\mathrm{Cl^-})=0.20\times0.40=0.080\ \mathrm{mol}$。按惰性电极分段放电：阴极先析出 0.040 mol Cu（质量 2.56 g），消耗 0.080 mol 电子；阴极气体为 $\mathrm{H_2}$，$0.448/22.4=0.020\ \mathrm{mol}$，消耗 $0.020\times2=0.040\ \mathrm{mol}$ 电子，故总转移电子 0.120 mol，A、C 错。阳极先氧化全部 $\mathrm{Cl^-}$：生成 0.040 mol $\mathrm{Cl_2}$（标况 0.896 L），耗 0.080 mol 电子；剩余 0.040 mol 电子氧化水生成 0.010 mol $\mathrm{O_2}$（0.224 L），阳极共产生 0.050 mol 气体（1.12 L），并非只产生 $\mathrm{Cl_2}$，B 错。终态 $\mathrm{Cu^{2+}}$、$\mathrm{Cl^-}$ 均恰好耗尽，剩余 0.080 mol $\mathrm{Na^+}$ 与 0.040 mol $\mathrm{SO_4^{2-}}$；阴极析氢生成的 0.040 mol $\mathrm{OH^-}$ 与阳极析氧生成的 0.040 mol $\mathrm{H^+}$ 恰好中和，溶液为 $\mathrm{Na_2SO_4}$ 溶液，呈中性，$c(\mathrm{Na^+})=0.080/0.20=0.40\ \mathrm{mol/L}$，D 对。

## 对照结果

- `qb-v1-gext-chemistry-electrochem-01`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，明确原电池负极氧化、正极还原，并逐项指出电子流向、电解池阳极反应类型、阳离子移动方向的错误；无第二正确项，basic 定位合适。
- `qb-v1-gext-chemistry-electrochem-02`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，给出吸氧腐蚀正极反应式，指出析氢腐蚀负极产物应为 $\mathrm{Fe^{2+}}$、镀锌层破损后 Zn 保护 Fe、外加电流法中钢闸门接负极，逐项排除 B/C/D；无第二正确项，standard 定位合适。
- `qb-v1-gext-chemistry-electrochem-03`：verified。参考答案与独立解答一致：阳极与总反应离子方程式配平、电荷守恒、条件与气体符号正确，淀粉-KI 试纸检验方法与现象对应；粗铜接正极、阴极反应式、$c(\mathrm{Cu^{2+}})$ 减小的原因正确；碱性氢氧燃料电池正负极及电极反应式正确；0.64 g Cu 对应 0.020 mol 电子、0.0050 mol $\mathrm{O_2}$、0.112 L 计算准确。评分要点 ①5＋②4＋③3＋④2＝14 分，含总反应写化学方程式、电极反应式等价形式给分规则，可操作；解析与参考一致。standard 定位合适。
- `qb-v1-gext-chemistry-electrochem-04`：verified。官方答案 AB，与独立答案一致；题干明确标注“（多选）”；解析以“正确答案：AB。”开头，说明锌铜原电池电子流向与铜表面析氢、燃料电池氢气负极氧化，并指出电解池阳极接正极氧化、电镀中镀件作阴极；AB 按字母顺序，2 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-electrochem-05`：verified。官方答案 D，与独立解答一致；解析以“正确答案：D。”开头，完整列出 Cu、Cl、H₂、O₂ 的物质的量与电子守恒，说明阳极先析氯后析氧、总气体 1.12 L，逐一排除 A（应为 2.56 g）、B（还生成 0.224 L $\mathrm{O_2}$）、C（应为 0.12 mol），并导出终态 $\mathrm{Na_2SO_4}$ 中性及 $c(\mathrm{Na^+})=0.40\ \mathrm{mol/L}$。按终态理解“$\mathrm{Cu^{2+}}$ 恰好全部析出”，分段放电数据自洽、答案唯一；challenge 定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json`、`workplan.json` 一致（`module=反应原理`）；`level=advanced`、`recommended=true` 与电化学原理、电极反应、电解应用及电子守恒计算的核心定位相符；`aliases` 5 个、`keyPoints` 6 条，`summary/scope/examFocus/avoid` 齐全，覆盖原电池、化学电源/燃料电池、电解池、氯碱工业/精炼/电镀、腐蚀与防护及电子守恒计算；`avoid` 明确排除能斯特方程、电极电势定量、超电势和装置图依赖；`v1Links=["senior-chemistry-redox"]` 已在 v1 种子目录核实存在；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=电化学`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-electrochem-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 4–5 个；选择题恰 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；解析前缀与答案一致；无额外归属字段。
- 答案目标：01=B、02=A、04=AB、05=D，与 `workplan.json` 的 CH-2 targets 一致；01/02/05 字母 B/A/D 互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...`（CH-2 六点）为 PASS（0 error、0 warning；6/6 点、30 题）；另用只读脚本逐题核对题型/难度、选项、答案目标、解析前缀、评分要点、禁用词、图片/外链与 `v1Links`，均无异常。
- 内容边界：5 题均落在本点 scope 内，装置与连接关系用文字给出、不依赖装置图，未考能斯特方程或电极电势定量；电极反应式电荷、原子守恒和电子守恒计算准确；无图片/外部依赖、无答案泄漏或超纲内容。原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、电极反应/电子转移/计算错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未进行全网查重，原创性依据 `source=原创` 及题面自编证据判断；其余无影响结论的疑点。
