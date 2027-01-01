# 验证记录 · 钠、氯及其化合物（gext-chemistry-sodium-chlorine）

- 验证者：gext-v-ch1
- 日期：2027-01-01
- 结论：通过（5/5 题 verified；03 第(2)问经 task-78 修复后复核通过，原条件不足问题已关闭）
- 复核：2027-01-01（task-78 修订后）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立求解后再打开完整题库对照；本点未提前接触答案。03 第(2)问原用 $\mathrm{CaCl_2}$ 鉴别，初验发现条件不足后由 task-78 改用逐滴稀盐酸；复核时按修订后的新题干重新独立推演，再核对新参考答案、评分要点与解析。

- **01**：A 项少量钠保存在煤油中可隔绝空气和水，正确；B 项钠在空气中燃烧生成淡黄色 $\mathrm{Na_2O_2}$，白色 $\mathrm{Na_2O}$ 是常温缓慢氧化产物，错误；C 项钠密度小于水，与水反应时浮在水面并熔成小球，错误；D 项钠与水剧烈反应生成 $\mathrm{H_2}$，着火不能用水灭，应用干燥沙土盖灭，错误。独立答案：**A**。
- **02**：A 项干燥 $\mathrm{Cl_2}$ 无漂白性，不能使干燥红色布条褪色，错误；B 项新制氯水因溶有 $\mathrm{Cl_2}$ 呈浅黄绿色，正确；C 项漂白粉有效成分是 $\mathrm{Ca(ClO)_2}$ 而非 $\mathrm{CaCl_2}$，错误；D 项实验室用 $\mathrm{MnO_2}$ 与浓盐酸共热制 $\mathrm{Cl_2}$，稀盐酸不能反应，错误。独立答案：**B**。
- **03**：（1）$2\mathrm{NaHCO_3}\xrightarrow{\Delta}\mathrm{Na_2CO_3}+\mathrm{H_2O}+\mathrm{CO_2}\uparrow$；$\mathrm{Na_2CO_3}$ 固体受热不分解。（2）**修订后独立求解**：分别取等体积的两种溶液，各逐滴加入稀盐酸并振荡。$\mathrm{NaHCO_3}$ 溶液中 $\mathrm{HCO_3^-}$ 直接与 $\mathrm{H^+}$ 反应：$\mathrm{HCO_3^-}+\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$，立即产生气泡；$\mathrm{Na_2CO_3}$ 溶液先发生 $\mathrm{CO_3^{2-}}+\mathrm{H^+}=\mathrm{HCO_3^-}$，无明显气泡，继续滴加后发生 $\mathrm{HCO_3^-}+\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$，产生气泡（总反应 $\mathrm{CO_3^{2-}}+2\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$）。故立即产生气泡的是 $\mathrm{NaHCO_3}$ 溶液，开始无明显气泡、继续滴加后产生气泡的是 $\mathrm{Na_2CO_3}$ 溶液。逐滴加酸并振荡可避免局部 $\mathrm{H^+}$ 过量使 $\mathrm{Na_2CO_3}$ 溶液也立即冒泡；该方案不依赖 $\mathrm{CaCl_2}$ 的浓度与用量，原条件不足问题已消除。（3）除去 $\mathrm{Na_2CO_3}$ 固体中的少量 $\mathrm{NaHCO_3}$：充分加热至质量不再变化；除去 $\mathrm{NaHCO_3}$ 溶液中的少量 $\mathrm{Na_2CO_3}$：通入足量 $\mathrm{CO_2}$，$\mathrm{Na_2CO_3}+\mathrm{CO_2}+\mathrm{H_2O}=2\mathrm{NaHCO_3}$。（4）设质量均为 $m$ g：$n(\mathrm{Na_2CO_3})=m/106$，$n(\mathrm{NaHCO_3})=m/84$。消耗 HCl 之比 $=2m/106:m/84=84:53$；生成 $\mathrm{CO_2}$ 体积之比 $=m/106:m/84=42:53$。独立答案：（1）方程式及不分解正确；（2）立即气泡为 $\mathrm{NaHCO_3}$、先无明显气泡后气泡为 $\mathrm{Na_2CO_3}$，分步/总离子方程式正确；（3）加热、通足量 $\mathrm{CO_2}$、方程式正确；（4）84∶53、42∶53。
- **04**：A 项 $2\mathrm{Na_2O_2}+2\mathrm{H_2O}=4\mathrm{NaOH}+\mathrm{O_2}\uparrow$，$\mathrm{Na_2O_2}$ 中 −1 价氧一部分升为 0 价、一部分降为 −2 价，既是氧化剂又是还原剂，正确；B 项漂白粉失效是 $\mathrm{Ca(ClO)_2}$ 与 $\mathrm{CO_2}$、$\mathrm{H_2O}$ 反应生成 $\mathrm{CaCO_3}$ 和 $\mathrm{HClO}$、$\mathrm{HClO}$ 见光分解，不是 $\mathrm{CaCl_2}$ 与 $\mathrm{CO_2}$ 反应，错误；C 项 $\mathrm{Cl_2}$ 通入紫色石蕊溶液先变红后褪色，错误；D 项 $\mathrm{NaHCO_3}$ 可治疗胃酸过多、$\mathrm{Na_2CO_3}$ 溶液碱性可用于除油污，正确。独立答案：**AD**。
- **05**：$\mathrm{Na_2O_2}$ 与水：$2\mathrm{Na_2O_2}+2\mathrm{H_2O}=4\mathrm{NaOH}+\mathrm{O_2}\uparrow$；$\mathrm{Na_2O}+\mathrm{H_2O}=2\mathrm{NaOH}$。$n(\mathrm{O_2})=1.12/22.4=0.050\ \mathrm{mol}$ → $n(\mathrm{Na_2O_2})=0.10\ \mathrm{mol}$，$m=0.10\times78=7.8\ \mathrm g$，A（0.05 mol）错误；$\mathrm{Na_2O}$ 质量 $10.9-7.8=3.1\ \mathrm g$，$n=3.1/62=0.050\ \mathrm{mol}$，B（0.10 mol）错误；生成 NaOH $=4\times0.050+2\times0.050=0.30\ \mathrm{mol}$，C 正确；$\mathrm{Na_2O_2}$ 歧化时 0.10 mol −1 价氧升到 0 价（生成 0.050 mol $\mathrm{O_2}$）失 0.10 mol e⁻，另 0.10 mol −1 价氧降到 −2 价得 0.10 mol e⁻，转移电子 0.10 mol，D（0.20 mol）错误。独立答案：**C**。

## 对照结果

- `qb-v1-gext-chemistry-sodium-chlorine-01`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，说明钠的保存及与水、氧气反应的现象，逐项解释 B（燃烧产物 $\mathrm{Na_2O_2}$）、C（密度小于水、浮于水面）、D（不能用水灭火，用干燥沙土）错因；四个选项互斥，无第二正确项；basic 定位合适。
- `qb-v1-gext-chemistry-sodium-chlorine-02`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，说明新制氯水颜色来自 $\mathrm{Cl_2}$、干燥 $\mathrm{Cl_2}$ 无漂白性、漂白粉有效成分为 $\mathrm{Ca(ClO)_2}$，并给出 $\mathrm{MnO_2}+4\mathrm{HCl}(\text{浓})\xrightarrow{\Delta}\mathrm{MnCl_2}+\mathrm{Cl_2}\uparrow+2\mathrm{H_2O}$，指出稀盐酸不能与 $\mathrm{MnO_2}$ 制氯气；方程式配平、条件正确；standard 定位合适。
- `qb-v1-gext-chemistry-sodium-chlorine-03`：verified（task-78 修复后复核）。task-78 将第(2)问由 $\mathrm{CaCl_2}$ 鉴别改为“逐滴加入稀盐酸”鉴别；复核逐项确认如下：
  - **条件与现象唯一性**：新题干明确“等物质的量浓度”“逐滴加入稀盐酸”；参考答案要求取等体积两种溶液、边滴加边振荡，现象为“立即产生气泡的是 $\mathrm{NaHCO_3}$；开始无明显气泡、继续滴加后产生气泡的是 $\mathrm{Na_2CO_3}$”。该现象由 $\mathrm{CO_3^{2-}}$ 分步质子化（先 $\mathrm{HCO_3^-}$、后 $\mathrm{CO_2}$）与 $\mathrm{HCO_3^-}$ 直接放气的差异决定，不依赖 $\mathrm{CaCl_2}$ 浓度/用量；解析并提醒“一次性加入或滴加过快”会使局部 $\mathrm{H^+}$ 过量而误判，操作条件充分，原条件不足/现象不唯一问题已解决。
  - **方程式**：$\mathrm{CO_3^{2-}}+\mathrm{H^+}=\mathrm{HCO_3^-}$（C、O、H 守恒；电荷左 −2+1＝−1、右 −1）；$\mathrm{HCO_3^-}+\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$（H 2、C 1、O 3；电荷 0）；总反应 $\mathrm{CO_3^{2-}}+2\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$（电荷 0）；$\mathrm{NaHCO_3}$ 组 $\mathrm{HCO_3^-}+\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$。均正确。
  - **评分与解析**：评分要点 ② 3 分（操作 1＋现象与结论 1＋离子方程式 1），明确分步或总反应均可、化学式/配平/电荷守恒正确即可；①2＋②3＋③3＋④4＝12 分，与修订前一致；解析已改为分步反应思路，并解释不用 $\mathrm{CaCl_2}$ 的原因（$\mathrm{NaHCO_3}$ 在浓度较大或 $\mathrm{CaCl_2}$ 过量时也可生成 $\mathrm{CaCO_3}$ 浑浊/沉淀，现象不唯一），与参考答案、评分一致。
  - **不变性与范围**：(1)(3)(4)问与 01、02、04、05 题内容未变，核算仍正确；修订后仍在 scope 内“鉴别”要求，属高中常见操作，无超纲；standard 难度合适。原初验问题已关闭，判定 verified。
- `qb-v1-gext-chemistry-sodium-chlorine-04`：verified。官方答案 AD，与独立答案一致；题干标注“（多选）”；解析以“正确答案：AD。”开头，说明 A 中 $\mathrm{Na_2O_2}$ 歧化（−1 价氧一半升 0 价、一半降 −2 价）与 D 的用途，以及 B（失效原因是 $\mathrm{Ca(ClO)_2}$ 与 $\mathrm{CO_2}$、$\mathrm{H_2O}$ 反应生成 $\mathrm{HClO}$ 后分解，而非 $\mathrm{CaCl_2}$）、C（先变红后褪色）错因；AD 按字母顺序，2 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-sodium-chlorine-05`：verified。官方答案 C，与独立答案一致；解析给出 $n(\mathrm{O_2})=0.050\ \mathrm{mol}$、$n(\mathrm{Na_2O_2})=0.10\ \mathrm{mol}$、$m=7.8\ \mathrm g$、$n(\mathrm{Na_2O})=0.050\ \mathrm{mol}$、NaOH 共 0.30 mol、转移电子 0.10 mol 的完整计算，并逐项说明 A、B、D 的错误数值来源；差量/守恒核算正确，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`module=物质结构与元素化合物`、`title=钠、氯及其化合物`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 一致；`level=basic`、`recommended=true` 与基础高频点定位相符；`aliases` 5 个、`keyPoints` 5 条、`scope/examFocus/avoid` 齐全，scope 覆盖钠的保存与性质、$\mathrm{Na_2O/Na_2O_2/NaOH}$、$\mathrm{Na_2CO_3/NaHCO_3}$ 的差异与鉴别除杂、氯气性质与实验室制法、氯水/次氯酸、漂白粉、$\mathrm{Cl^-}$ 检验；avoid 明确不考氯的含氧酸盐复杂转化、电解食盐水工艺定量计算与漂白粉生产细节；`v1Links=[]`；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=钠、氯及其化合物`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-sodium-chlorine-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 4–5 个；选择题恰 4 项、文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析前缀与答案一致；无额外归属字段。
- 答案目标：01=A、02=B、04=AD、05=C，与 `workplan.json` 的 CH-1 targets 一致；01/02/05 字母互不相同。
- 校验：task-78 修订后只读运行 `validate-extension.mjs --only=gext-chemistry-sodium-chlorine`：PASS（0 error、0 warning；1/1 点、5 题）；再运行 CH-1 六点合并校验：PASS（0 error、0 warning；6/6 点、30 题）。结构与格式无异常；并已对修订后的 03 第(2)问重新独立核查化学原理、方程式与评分，条件与现象唯一性已满足。
- 修订范围核对：task-78 仅修改 `extension/bank/points/gext-chemistry-sodium-chlorine.json` 第 03 题的 prompt 第(2)问、reference、评分要点与 explanation；复核 01、02、04、05 的题干/选项/答案/解析与枚举字段未见变化，元数据未变，5 题答案目标与 `workplan.json` 仍一致。
- 内容边界：01、02、04、05 均在 scope 内，无超纲、图片/外部依赖或答案泄漏；03 修订后为逐滴稀盐酸鉴别 $\mathrm{Na_2CO_3/NaHCO_3}$，仍属 scope 内“鉴别”内容，为高中常见操作，无超纲；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

已修复并复核，无需进一步修复。2027-01-01 task-78 仅修订 `qb-v1-gext-chemistry-sodium-chlorine-03`：

- **初验问题（已关闭）**：原第(2)问用 $\mathrm{CaCl_2}$ 鉴别等浓度 $\mathrm{Na_2CO_3/NaHCO_3}$，未限定浓度与用量，而 $\mathrm{CaCl_2}$ 与 $\mathrm{NaHCO_3}$ 可生成 $\mathrm{CaCO_3}$ 沉淀（如 0.10 mol/L $\mathrm{CaCl_2}$ 与 0.10 mol/L $\mathrm{NaHCO_3}$ 即产生沉淀），原参考答案“$\mathrm{NaHCO_3}$ 无明显现象”现象不唯一、评分会误判；初验结论为“有修改后通过（待修复后复核）”。
- **修复内容**：第(2)问改为“可选用稀盐酸”，要求简述逐滴加入时的操作、现象和结论并写离子方程式；参考答案给出等体积取样、边滴加边振荡、$\mathrm{NaHCO_3}$ 立即冒泡、$\mathrm{Na_2CO_3}$ 先无明显气泡后冒泡，以及 $\mathrm{CO_3^{2-}}+\mathrm{H^+}=\mathrm{HCO_3^-}$、$\mathrm{HCO_3^-}+\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$（总反应 $\mathrm{CO_3^{2-}}+2\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$）与 $\mathrm{NaHCO_3}$ 的 $\mathrm{HCO_3^-}+\mathrm{H^+}=\mathrm{H_2O}+\mathrm{CO_2}\uparrow$；评分要点同步改为逐滴加稀盐酸的操作、现象与结论（2 分）＋离子方程式（1 分），解析同步更新并说明不用 $\mathrm{CaCl_2}$ 的原因；总分仍 12 分，(1)(3)(4)与他题未变。
- **复核结论**：修订后现象唯一、操作条件充分，分步/总离子方程式及电荷/原子守恒均正确，评分口径可操作，原条件不足问题已关闭；03 及本点 5 题均 verified，本点结论由“有修改后通过”更新为“通过”。只读复跑 `validate-extension.mjs --only=gext-chemistry-sodium-chlorine` 与 CH-1 六点合并校验均为 PASS（0 error、0 warning）；`audit-verification.mjs` 复核本报告 QID/章节齐全、结论为通过，不再将本点列为 non-pass。其余 5 点维持此前“通过”结论。
