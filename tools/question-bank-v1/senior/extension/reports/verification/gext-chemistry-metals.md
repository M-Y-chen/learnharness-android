# 验证记录 · 铁、铜等金属及其化合物（gext-chemistry-metals）

- 验证者：gext-v-ch1
- 日期：2027-01-01
- 结论：通过（5/5 题 verified；含 1 条非阻塞性评分口径提示）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立求解后再打开完整题库对照；本点未提前接触答案。

- **01**：$\mathrm{Fe_3O_4}$ 是黑色晶体、具有磁性，俗称磁性氧化铁；FeO 为黑色粉末，$\mathrm{Fe_2O_3}$ 为红棕色粉末（铁红），$\mathrm{Fe(OH)_3}$ 为红褐色沉淀。独立答案：**C**。
- **02**：A 项 Fe 与稀盐酸生成 $\mathrm{Fe^{2+}}$：$\mathrm{Fe}+2\mathrm{H^+}=\mathrm{Fe^{2+}}+\mathrm{H_2}\uparrow$，错误；B 项应为 $\mathrm{Cu}+2\mathrm{Fe^{3+}}=\mathrm{Cu^{2+}}+2\mathrm{Fe^{2+}}$，所给方程式电荷不守恒（左 +3、右 +4），错误；C 项应为 $2\mathrm{Fe^{2+}}+\mathrm{Cl_2}=2\mathrm{Fe^{3+}}+2\mathrm{Cl^-}$，所给方程式电荷不守恒（左 +2、右 +5），错误；D 项 $\mathrm{Fe^{3+}}+3\mathrm{OH^-}=\mathrm{Fe(OH)_3}\downarrow$ 原子、电荷均守恒，正确。独立答案：**D**。
- **03**：（1）$\mathrm{Fe}+2\mathrm{H^+}=\mathrm{Fe^{2+}}+\mathrm{H_2}\uparrow$，所得溶液呈浅绿色。（2）$4\mathrm{Fe(OH)_2}+\mathrm{O_2}+2\mathrm{H_2O}=4\mathrm{Fe(OH)_3}$；Fe 由 +2 价升到 +3 价（被氧化），$\mathrm{O_2}$ 中 O 由 0 价降到 −2 价（被还原）。（3）加入过量铁粉，充分反应后过滤：$2\mathrm{Fe^{3+}}+\mathrm{Fe}=3\mathrm{Fe^{2+}}$。（4）检验 $\mathrm{Fe^{3+}}$：取少量待测液，滴加 KSCN 溶液，变红（血红色）则含 $\mathrm{Fe^{3+}}$；检验 $\mathrm{Fe^{2+}}$（已知不含 $\mathrm{Fe^{3+}}$）：取少量待测液，先滴加 KSCN 溶液不变红，再滴加少量氯水（或 $\mathrm{H_2O_2}$ 溶液），变红则含 $\mathrm{Fe^{2+}}$。也可用 NaOH 观察白色沉淀→灰绿色→红褐色，或铁氰化钾/酸性 $\mathrm{KMnO_4}$（需注意干扰）。独立答案：与参考答案一致。
- **04**：A 项 Fe 与水蒸气高温反应生成 $\mathrm{Fe_3O_4}$ 和 $\mathrm{H_2}$：$3\mathrm{Fe}+4\mathrm{H_2O(g)}\xrightarrow{\text{高温}}\mathrm{Fe_3O_4}+4\mathrm{H_2}$，不是 $\mathrm{Fe_2O_3}$，错误；B 项 $\mathrm{Al(OH)_3}$ 是两性氢氧化物，溶于强酸和强碱，但不溶于氨水，错误；C 项 $\mathrm{Fe^{2+}}$ 处于中间价态，既可被氧化为 $\mathrm{Fe^{3+}}$（还原性）又可被还原为 Fe（氧化性），$\mathrm{Fe^{3+}}$ 通常表现氧化性，正确；D 项过量铁粉与 $\mathrm{CuSO_4}$ 发生 $\mathrm{Fe}+\mathrm{CuSO_4}=\mathrm{FeSO_4}+\mathrm{Cu}$，滤渣含 Fe 和 Cu，滤液主要含 $\mathrm{FeSO_4}$，正确。独立答案：**CD**。
- **05**：$n(\mathrm{Fe})=5.6/56=0.10\ \mathrm{mol}$，$n(\mathrm{Cu})=3.2/64=0.050\ \mathrm{mol}$。若 Fe 有剩余，则 Fe 只部分溶解、Cu 不反应（且 Fe 会把生成的 $\mathrm{Cu^{2+}}$ 置换回去），剩余固体质量应大于 3.2 g；若 $\mathrm{Fe^{3+}}$ 过量使部分 Cu 溶解，剩余固体质量应小于 3.2 g；题给剩余固体恰为 3.2 g，故 Fe 恰好完全反应、Cu 未参加反应。0.10 mol Fe 由 0 价升到 +2 价失去 0.20 mol 电子，恰好被 $\mathrm{Fe^{3+}}$ 得到：$\mathrm{Fe}+2\mathrm{Fe^{3+}}=3\mathrm{Fe^{2+}}$，原溶液 $n(\mathrm{Fe^{3+}})=0.20\ \mathrm{mol}$，$c(\mathrm{FeCl_3})=0.20/0.200=1.0\ \mathrm{mol/L}$，**A 正确**。反应后 $\mathrm{Cu^{2+}}$ 为 0，B 错误；$\mathrm{Fe^{2+}}=0.20+0.10=0.30\ \mathrm{mol}$，C（0.20 mol）错误；$\mathrm{Fe^{3+}}$ 完全反应为 0，D（0.10 mol）错误。独立答案：**A**。

## 对照结果

- `qb-v1-gext-chemistry-metals-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，说明 $\mathrm{Fe_3O_4}$ 为黑色晶体、具磁性、俗称磁性氧化铁，并逐一指出 FeO（黑色粉末）、$\mathrm{Fe_2O_3}$（红棕色、铁红）、$\mathrm{Fe(OH)_3}$（红褐色沉淀）无此俗称；四个选项互斥，无第二正确项；basic 定位合适。
- `qb-v1-gext-chemistry-metals-02`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，给出 D 的正确拆写，并逐项给出 A、B、C 的正确离子方程式，指出 A 生成 $\mathrm{Fe^{2+}}$、B 与 C 电荷不守恒；原子、电荷守恒核查正确；standard 定位合适。
- `qb-v1-gext-chemistry-metals-03`：verified。参考答案与独立解答逐点一致：Fe 与稀硫酸的离子方程式及浅绿色；$\mathrm{Fe(OH)_2}$ 被氧化为 $\mathrm{Fe(OH)_3}$ 的配平方程式及 Fe、O 化合价变化；除杂用过量铁粉后过滤及 $2\mathrm{Fe^{3+}}+\mathrm{Fe}=3\mathrm{Fe^{2+}}$；$\mathrm{Fe^{3+}}$ 用 KSCN 检验、$\mathrm{Fe^{2+}}$ 用“KSCN 不变红→加氯水/$\mathrm{H_2O_2}$ 后变红”检验。评分要点为 ① 3 分＋② 3 分＋③ 2 分＋④ 4 分＝12 分，含方程式配平/电荷与气体符号、颜色“绿色/浅绿色”均可、铁氰化钾或酸性 $\mathrm{KMnO_4}$ 等价检验、直接加 KSCN 不变红不能证明含 $\mathrm{Fe^{2+}}$ 等规则，可操作；解析“思路/易错点”与参考答案一致。standard 定位合适。
- `qb-v1-gext-chemistry-metals-04`：verified。官方答案 CD，与独立答案一致；题干标注“（多选）”；解析以“正确答案：CD。”开头，说明 C 中 $\mathrm{Fe^{2+}}$ 的中间价态、D 的置换反应与过量铁粉，并给出 A 的正确方程式 $3\mathrm{Fe}+4\mathrm{H_2O(g)}\xrightarrow{\text{高温}}\mathrm{Fe_3O_4}+4\mathrm{H_2}$（不是 $\mathrm{Fe_2O_3}$）、B 中 $\mathrm{Al(OH)_3}$ 不溶于氨水；CD 按字母顺序，2 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-metals-05`：verified。官方答案 A，与独立答案一致；解析用“若 Fe 剩余则固体＞3.2 g、若 $\mathrm{Fe^{3+}}$ 过量使 Cu 溶解则固体＜3.2 g”的极限/守恒分析锁定“Fe 恰好完全反应、Cu 未反应”，再由 Fe 失 0.20 mol 电子得 $n(\mathrm{Fe^{3+}})=0.20\ \mathrm{mol}$、$c=1.0\ \mathrm{mol/L}$；并给出 $\mathrm{Cu^{2+}}$ 0、$\mathrm{Fe^{2+}}$ 0.20＋0.10＝0.30 mol、$\mathrm{Fe^{3+}}$ 0 的正确结果，逐一排除 B、C、D。固体质量 3.2 g 的条件唯一确定反应程度，无第二解；challenge 定位合适。

### 元数据、格式与校验

- 元数据：`module=物质结构与元素化合物`、`title=铁、铜等金属及其化合物`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 一致；`level=basic`、`recommended=true` 与基础高频点定位相符；`aliases` 5 个、`keyPoints` 5 条、`scope/examFocus/avoid` 齐全，scope 以铁、铜为主，兼顾铝及其化合物（$\mathrm{Al_2O_3}$、$\mathrm{Al(OH)_3}$ 两性）和金属活动性顺序；avoid 明确不考铝土矿提铝流程、电化学腐蚀定量计算和未知金属复杂推断；`v1Links=[]`；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=铁、铜等金属及其化合物`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-metals-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 3–5 个；选择题恰 4 项、文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析前缀与答案一致；无额外归属字段。
- 答案目标：01=C、02=D、04=CD、05=A，与 `workplan.json` 的 CH-1 targets 一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...`（CH-1 六点），PASS（0 error、0 warning；6/6 点、30 题）；附加只读脚本核对 ID、题型/难度、选项、答案、解析前缀、评分要点、禁用词与 `v1Links`，均无异常。
- 内容边界：5 题均围绕铁、铜单质及其化合物、$\mathrm{Fe^{2+}/Fe^{3+}}$ 转化检验、铝的两性和 Fe/Cu/$\mathrm{Fe^{3+}}$ 反应，属于本点 scope；未涉及铝土矿提铝流程、电化学腐蚀定量或未知金属推断；方程式配平、条件（高温、浓/稀等）与现象描述准确；无图片/外部依赖、无答案泄漏；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。
- **非阻塞性评分口径提示**：03 第(4)问评分口径允许用酸性 $\mathrm{KMnO_4}$ 溶液褪色检验 $\mathrm{Fe^{2+}}$；若待测液含 $\mathrm{Cl^-}$ 等还原性阴离子，酸性 $\mathrm{KMnO_4}$ 可能因氧化 $\mathrm{Cl^-}$ 而褪色，干扰判断。本题只限定“只含 $\mathrm{Fe^{2+}}$ 而不含 $\mathrm{Fe^{3+}}$”、未限定阴离子，主答案（KSCN＋氯水/$\mathrm{H_2O_2}$）正确，该备选属高中常见拓展，不构成答案错误；建议后续统一润色时在评分口径中注明“无 $\mathrm{Cl^-}$ 等还原性阴离子干扰时可用酸性 $\mathrm{KMnO_4}$”。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、方程式配平/电子转移/计算错误、评分不可操作、超纲、解析不一致或歧义。上述 03 第(4)问的酸性 $\mathrm{KMnO_4}$ 备选属非阻塞性评分口径提示，建议后续润色时补充干扰说明，不影响本次通过；不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断。
