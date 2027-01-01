# 验证记录 · 氧化还原反应（gext-chemistry-redox）

- 验证者：gext-v-ch1
- 日期：2027-01-01
- 结论：通过（5/5 题 verified；01 题干经 task-83 修订后复核通过，原跨包题干重复已关闭）
- 复核：2027-01-01（task-83 修订后）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立求解后再打开完整题库对照；本点未提前接触答案。01 题干在最终完整性审计后由 task-83 修订，复核时按新题干重新独立判断并核对新解析。

- **01**：新题干“下列化学反应中，一定有电子转移的是”。A 项 $\mathrm{CaO}+\mathrm{H_2O}=\mathrm{Ca(OH)_2}$ 中 Ca、O、H 化合价均不变，无电子转移；B 项 Na 由 0 价升到 +1 价、H 由 +1 价降到 0 价，有电子转移；C 项 $\mathrm{NaOH}+\mathrm{HCl}=\mathrm{NaCl}+\mathrm{H_2O}$ 为中和反应，无化合价变化；D 项 $\mathrm{CaCO_3}$ 受热分解，Ca、C、O 化合价均不变；故只有 B 一定有电子转移。独立答案：**B**。
- **02**：$2\mathrm{KMnO_4}+16\mathrm{HCl}(\text{浓})=2\mathrm{KCl}+2\mathrm{MnCl_2}+5\mathrm{Cl_2}\uparrow+8\mathrm{H_2O}$。Mn 由 +7 降到 +2，每个 Mn 得 5e⁻，2 mol $\mathrm{KMnO_4}$ 共得 10e⁻；Cl 由 −1 升到 0，生成 5 mol $\mathrm{Cl_2}$ 共失 10e⁻。故生成 1 mol $\mathrm{Cl_2}$ 转移 2 mol 电子，A 正确；16 mol HCl 中 10 mol 被氧化、6 mol 起酸的作用（生成 KCl 与 $\mathrm{MnCl_2}$），浓盐酸既作还原剂又作酸，B 错误；每消耗 1 mol $\mathrm{KMnO_4}$ 转移 5 mol 电子（不是 10 mol），C 错误；被氧化 HCl∶未被氧化 HCl＝10∶6＝5∶3，D 错误。独立答案：**A**。
- **03**：（1）由电子守恒：1 mol Cu 失 2 mol e⁻，需 2 mol $\mathrm{HNO_3}$ 被还原为 $\mathrm{NO_2}$，另有 2 mol $\mathrm{HNO_3}$ 起酸性作用生成 $\mathrm{Cu(NO_3)_2}$，配平为 $\mathrm{Cu}+4\mathrm{HNO_3}(\text{浓})=\mathrm{Cu(NO_3)_2}+2\mathrm{NO_2}\uparrow+2\mathrm{H_2O}$（Cu、N、O、H 均守恒）。双线桥：Cu→$\mathrm{Cu(NO_3)_2}$ 中 Cu，Cu 由 0 价升到 +2 价、失 2e⁻；$\mathrm{HNO_3}$→$\mathrm{NO_2}$，N 由 +5 价降到 +4 价、得 1e⁻（2 mol $\mathrm{NO_2}$ 共得 2 mol e⁻）；每消耗 1 mol Cu 转移 2 mol 电子。（2）氧化剂为浓 $\mathrm{HNO_3}$，还原剂为 Cu；Cu 元素被氧化，N 元素被还原。（3）$n(\mathrm{Cu})=3.2/64=0.050\ \mathrm{mol}$；① 转移电子 $0.050\times2=0.10\ \mathrm{mol}$；② $n(\mathrm{NO_2})=2\times0.050=0.10\ \mathrm{mol}$，标况下 $V=0.10\times22.4=2.24\ \mathrm L$。（4）Cu 与稀硝酸仍生成 $\mathrm{Cu^{2+}}$：$3\mathrm{Cu}+8\mathrm{HNO_3}(\text{稀})=3\mathrm{Cu(NO_3)_2}+2\mathrm{NO}\uparrow+4\mathrm{H_2O}$，0.050 mol Cu 仍失 0.10 mol 电子，故转移电子仍为 0.10 mol；结论：一定量 Cu 完全反应生成 $\mathrm{Cu^{2+}}$ 时，失电子数由 Cu 的物质的量决定，与硝酸被还原为 $\mathrm{NO_2}$ 还是 NO 无关。独立答案：与参考答案一致。
- **04**：A 项化合价升高的是氧化反应，不是还原反应，错误；B 项氧化剂得电子、化合价降低、被还原，正确；C 项如 $\mathrm{Cl_2}+2\mathrm{NaOH}=\mathrm{NaCl}+\mathrm{NaClO}+\mathrm{H_2O}$ 中 $\mathrm{Cl_2}$ 既是氧化剂又是还原剂，正确；D 项元素由化合态变为游离态可能被氧化（如 $2\mathrm{Cl^-}\rightarrow\mathrm{Cl_2}+2\mathrm{e^-}$）也可能被还原（如 $\mathrm{Cu^{2+}}+2\mathrm{e^-}=\mathrm{Cu}$），不一定被还原，错误。独立答案：**BC**。
- **05**：$3\mathrm S+6\mathrm{NaOH}\xrightarrow{\Delta}2\mathrm{Na_2S}+\mathrm{Na_2SO_3}+3\mathrm{H_2O}$。3 mol S 中，2 mol S 由 0 价降到 −2 价生成 $\mathrm{Na_2S}$，共得 4 mol e⁻，被还原，S 作氧化剂；1 mol S 由 0 价升到 +4 价生成 $\mathrm{Na_2SO_3}$，失 4 mol e⁻，被氧化，S 作还原剂。故 S 既作氧化剂又作还原剂（A 错）；每生成 1 mol $\mathrm{Na_2SO_3}$ 转移 4 mol 电子（B 的 2 mol 错）；$\mathrm{Na_2S}$ 是还原产物（C 错）；氧化剂与还原剂物质的量之比＝2∶1（D 对）。独立答案：**D**。

## 对照结果

- `qb-v1-gext-chemistry-redox-01`：verified（task-83 修订后复核）。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，先说明“判断化学反应中是否有电子转移，可看反应前后元素化合价是否发生变化”，再标出 B 中 Na 0→+1、H +1→0、有电子转移（属于氧化还原反应），并逐项说明 A、C、D 各元素化合价均未变化、无电子转移；四个选项互斥，无第二正确项；basic 定位合适。新题干“下列化学反应中，一定有电子转移的是（　　）”表述准确，与选项、答案、解析一致；A–D 选项未变。
  - **原 issue（已关闭）**：最终完整性审计发现原题干“下列反应中，属于氧化还原反应的是（　　）”与 v1 `senior-chemistry-redox-01` 题干完全相同（选项不同）。task-83 已将题干改为“下列化学反应中，一定有电子转移的是（　　）”，解析同步微调；复核确认：v1 题干为“下列反应中，属于氧化还原反应的是（　　）”，选项为碳酸钙受热分解/铁与硫酸铜溶液/氢氧化钠与盐酸/二氧化碳通入澄清石灰水，本点新题干与选项均不同；`audit-completeness.mjs` 的题干全局唯一性检查通过（0 error，不再报该题与 v1 重复）。原跨包题干重复问题已关闭。
- `qb-v1-gext-chemistry-redox-02`：verified。官方答案 A，与独立答案一致；解析给出 Mn +7→+2、Cl −1→0 的完整电子得失，说明生成 1 mol $\mathrm{Cl_2}$ 转移 2 mol e⁻；逐项解释 B（浓盐酸既作还原剂又起酸的作用，10 mol 被氧化、6 mol 未被氧化）、C（每 mol $\mathrm{KMnO_4}$ 得 5 mol e⁻）、D（5∶3）的错因，与方程式计量关系一致；standard 定位合适。
- `qb-v1-gext-chemistry-redox-03`：verified。参考答案与独立解答一致：配平系数 1、4、1、2、2 及“(浓)”“↑”正确；双线桥文字说明（Cu 0→+2 失 2e⁻、N +5→+4 得 1e⁻、2 mol $\mathrm{NO_2}$ 共得 2 mol e⁻、1 mol Cu 转移 2 mol e⁻）完整；氧化剂/还原剂、被氧化/被还原元素正确；$n(\mathrm{Cu})=0.050\ \mathrm{mol}$、转移电子 0.10 mol、$\mathrm{NO_2}$ 0.10 mol、2.24 L 均正确；第(4)问 0.10 mol 及“失电子数由 Cu 的量决定、与还原产物是 $\mathrm{NO_2}$ 还是 NO 无关”的结论与稀硝酸方程式一致。评分要点为 ① 4 分＋② 2 分＋③ 4 分＋④ 2 分＝12 分，含系数/条件/气体符号、双线桥文字说明不要求画图、$\mathrm{NO_2}$ 量错时仅给体积方法分等规则，可操作；解析“思路/易错点”与参考答案一致。standard 定位合适。
- `qb-v1-gext-chemistry-redox-04`：verified。官方答案 BC，与独立答案一致；题干标注“（多选）”；解析以“正确答案：BC。”开头，说明 A 中化合价升高是氧化反应，B 正确，C 以 $\mathrm{Cl_2}$ 与 NaOH 的歧化反应为例，D 分别以 $\mathrm{Cl^-}\rightarrow\mathrm{Cl_2}$（被氧化）和 $\mathrm{Cu^{2+}}\rightarrow\mathrm{Cu}$（被还原）反驳“一定被还原”；BC 按字母顺序，2 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-redox-05`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，明确 2 mol S 得 4 mol e⁻、1 mol S 失 4 mol e⁻，氧化剂∶还原剂＝2∶1，并逐项说明 A（S 既作氧化剂又作还原剂）、B（每生成 1 mol $\mathrm{Na_2SO_3}$ 转移 4 mol 电子）、C（$\mathrm{Na_2S}$ 是还原产物）的错因；歧化反应电子守恒核算正确，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`module=基本概念与计量`、`title=氧化还原反应`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 一致；`level=basic`、`recommended=true` 与基础高频点定位相符；`aliases` 5 个、`keyPoints` 5 条、`scope/examFocus/avoid` 齐全，scope 覆盖本质与特征、氧化剂/还原剂与产物判断、双线桥、配平与电子守恒计算、强弱比较、归中/歧化；avoid 明确不考电极电势、能斯特方程、复杂缺项配平，归中/歧化限定在硫、氯、过氧化氢等常见物质；`v1Links=["senior-chemistry-redox"]` 已在 v1 种子目录中核实存在；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=氧化还原反应`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-redox-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 3–5 个；选择题恰 4 项、文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析前缀与答案一致；无额外归属字段。
- 答案目标：01=B、02=A、04=BC、05=D，与 `workplan.json` 的 CH-1 targets 一致；01/02/05 字母互不相同。
- 修订范围：task-83 仅修订 `qb-v1-gext-chemistry-redox-01` 的题干与解析；该题选项 A–D、答案 B、`kind=single`、`difficulty=basic`、tags、source 均未变，02–05 题与元数据未变（与初验记录复核一致）。
- 校验：task-83 修订后只读运行 `validate-extension.mjs --only=gext-chemistry-redox`：PASS（0 error、0 warning；1/1 点、5 题）；只读运行 `audit-completeness.mjs`：全部通过（0 error；全局 810 条题干与 v1 108 条题干无重复，不再报该题与 v1 重复；仅余 `SUMMARY.md` 尚未生成的非本题点 warning）；只读运行 `audit-verification.mjs`：本报告及 CH-1 六点均计为通过（`gext-chemistry: 18/18`，`non-pass conclusions=0`）。
- 内容边界：5 题均围绕氧化还原基本概念、电子转移与守恒、常见氧化剂/还原剂和 S 的歧化，属于本点 scope；01 改为“一定有电子转移”后仍在基本概念/电子转移判断范围内；未涉及电极电势、复杂缺项配平等超纲内容；方程式均配平、状态与条件标注必要；无图片/外部依赖、无答案泄漏；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

已复核，无需进一步修复。2027-01-01 最终完整性审计发现 `qb-v1-gext-chemistry-redox-01` 原题干与 v1 `senior-chemistry-redox-01` 题干完全相同（选项不同）；作者按 task-83 修订后，复核如下：

- **原 issue（已关闭）**：原题干“下列反应中，属于氧化还原反应的是（　　）”与 v1 题干逐字相同。task-83 将本题题干改为“下列化学反应中，一定有电子转移的是（　　）”，解析同步改为“判断化学反应中是否有电子转移，可看反应前后元素化合价是否发生变化……”，仍以“正确答案：B。”开头；选项 A–D、答案 B、01 single/basic、02–05 题与元数据均未变。
- **复核要点**：① 新题干准确、无歧义：A（CaO 与水）、C（NaOH 与 HCl）、D（CaCO3 受热分解）均无化合价变化、无电子转移，B（Na 与水）中 Na 0→+1、H +1→0，有电子转移，答案 B 唯一；② 解析与答案、选项一致，解释了 A、C、D 无电子转移的错因，前缀“正确答案：B。”符合规范；③ 与 v1 比对：v1 题干为“下列反应中，属于氧化还原反应的是（　　）”，选项为 CaCO3 分解/Fe+CuSO4/NaOH+HCl/CO2+Ca(OH)2；本点题干、选项均不同；`audit-completeness.mjs` 全局题干唯一性检查通过（0 error），不再报该题与 v1 重复；④ 01 的选项、答案、题型/难度与他题未受影响；全点 5 题仍均 verified。
- **校验与审计**：只读运行 `validate-extension.mjs --only=gext-chemistry-redox`：PASS（0 error、0 warning；1/1 点、5 题）；`audit-completeness.mjs`：全部通过（0 error；仅余不属本题点的 `SUMMARY.md` 未生成 warning）；`audit-verification.mjs`：本报告及 CH-1 六点均计为通过，无未关闭 issue。原 issue 已关闭，本点结论维持“通过”；无需重开已完成的 task-40。
