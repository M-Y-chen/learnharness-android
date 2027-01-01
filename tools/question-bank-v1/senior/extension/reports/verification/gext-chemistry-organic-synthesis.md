# 验证记录 · 有机合成与推断（gext-chemistry-organic-synthesis）

- 验证者：gext-v-ch3
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先仅导出题干与选项（03 仅题干），遮住 `answer`、`reference`、`explanation`，独立完成反应类型判断、试剂条件选择、路线推断与方程式书写后再打开对照；本人未参与本点写作。

- **01（独立答案 B）**：乙烯使溴的四氯化碳溶液褪色是加成；苯与浓硝酸在浓硫酸催化、加热下生成硝基苯，是取代（硝化）；乙醛与新制 $\mathrm{Cu(OH)_2}$ 共热是被氧化；乙烯加聚生成聚乙烯属于加成聚合。只有 B 属于取代反应。
- **02（独立答案 A）**：铜丝灼烧生成 CuO，插入乙醇后 CuO 将乙醇氧化为乙醛，反复操作可提高转化，A 的试剂与操作正确。溴乙烷在 NaOH 水溶液中加热水解为乙醇，制乙烯需 NaOH 乙醇溶液加热，B 错误；苯与溴水不反应，溴苯需液溴与 $\mathrm{FeBr_3}$，C 错误；乙酸乙酯碱性水解生成乙酸钠和乙醇，要得乙酸需酸化，D 错误。
- **03（独立解答）**：乙烯与 $\mathrm{Cl_2}$ 加成得 A：$\mathrm{CH_2ClCH_2Cl}$（1,2-二氯乙烷）；A 在 NaOH 乙醇溶液中加热消去 HCl 得 B：$\mathrm{CH_2=CHCl}$（氯乙烯）；B 加聚得聚氯乙烯。（2）$\mathrm{CH_2=CH_2+Cl_2\rightarrow CH_2ClCH_2Cl}$，加成反应。（3）$\mathrm{CH_2ClCH_2Cl+NaOH\xrightarrow[\Delta]{\text{乙醇}}\mathrm{CH_2=CHCl+NaCl+H_2O}$，消去反应。（4）$n\,\mathrm{CH_2=CHCl}\xrightarrow{\text{一定条件}}\mathrm{[CH_2-CHCl]}_n$，加聚反应。（5）$\mathrm{CH_2=CH_2}\xrightarrow{\mathrm{Br_2/CCl_4}}\mathrm{CH_2BrCH_2Br}\xrightarrow[\Delta]{\mathrm{NaOH}\text{水溶液}}\mathrm{HOCH_2CH_2OH}$；也可先与 $\mathrm{Cl_2}$ 加成再碱性水解。
- **04（独立答案 AD）**：乙醇浓硫酸加热制乙烯、溴乙烷 NaOH 乙醇溶液加热制乙烯均为消去反应，A 正确。酸性 $\mathrm{KMnO_4}$ 将乙烯氧化为 $\mathrm{CO_2}$，给乙烷引入新杂质，不能得纯净乙烷，B 错误。乙酸乙酯碱性水解生成乙酸钠和乙醇，不是乙酸和乙醇，C 错误。苯酚与甲醛在酸或碱催化下缩聚得酚醛树脂，D 正确。
- **05（独立答案 D）**：甲苯在光照下与 $\mathrm{Cl_2}$ 发生侧链取代，A 为 $\mathrm{C_6H_5CH_2Cl}$（氯化苄，不是氯苯，A 错误）；水解得 B 为苯甲醇，催化氧化得 C 为苯甲醛，继续氧化得 D 为苯甲酸；D 与 B 酯化得 E 为苯甲酸苄酯 $\mathrm{C_6H_5COOCH_2C_6H_5}$，分子式 $\mathrm{C_{14}H_{12}O_2}$。B→C 中 Cu 是催化剂、$\mathrm{O_2}$ 是氧化剂，B 错误；D 无醛基、不能发生银镜反应，C 错误；E 在 NaOH 溶液中加热水解生成苯甲酸钠和苯甲醇，D 正确。

## 对照结果

- `qb-v1-gext-chemistry-organic-synthesis-01`：verified。官方答案 B，与独立解答一致；解析以“正确答案：B。”开头，指出 A 为加成、C 为氧化、D 为加聚，并说明苯的硝化属于取代；反应类型划分准确，无第二正确项，basic 定位合适。
- `qb-v1-gext-chemistry-organic-synthesis-02`：verified。官方答案 A，与独立解答一致；解析以“正确答案：A。”开头，说明铜丝表面 CuO 将乙醇催化氧化为乙醛，并逐项指出 B（水解条件）、C（溴水不反应、需液溴与 $\mathrm{FeBr_3}$）、D（生成乙酸钠、需酸化）的错误；试剂与条件准确，standard 定位合适。
- `qb-v1-gext-chemistry-organic-synthesis-03`：verified。参考答案与独立解答一致：A、B 结构简式与名称正确；乙烯加成为 1,2-二氯乙烷；1,2-二氯乙烷的消去方程式（NaOH、乙醇、加热）配平且产物为氯乙烯；氯乙烯加聚方程式链节与 $n$ 正确；乙二醇路线两步试剂与条件完整（Br₂/CCl₄ 加成、NaOH 水溶液加热水解），用 Cl₂ 的等价路线亦成立。评分要点为 ① 4 分＋② 3 分＋③ 3 分＋④ 3 分＋⑤ 2 分＝15 分，含条件、链节、等价路线与扣分说明，可操作；解析与参考答案一致。standard 定位合适。
- `qb-v1-gext-chemistry-organic-synthesis-04`：verified。官方答案 AD，与独立解答一致；题干标注“（多选）”，解析以“正确答案：AD。”开头；A 的两个消去反应判断正确，B 的 $\mathrm{KMnO_4}$ 除杂引入 $\mathrm{CO_2}$、C 的碱性水解产物为乙酸钠、D 的酚醛缩聚均准确；答案 2 项完整，无第二正确项，standard 定位合适。
- `qb-v1-gext-chemistry-organic-synthesis-05`：verified。官方答案 D，与独立解答一致；解析以“正确答案：D。”开头，逐步给出 A（氯化苄）、B（苯甲醇）、C（苯甲醛）、D（苯甲酸）、E（苯甲酸苄酯）的结构，核对 E 的分子式 $\mathrm{C_{14}H_{12}O_2}$ 及碱性水解产物为苯甲酸钠和苯甲醇；A、B、C 的错因（不是氯苯、Cu 为催化剂而非氧化剂、D 无醛基）均成立；挑战难度（多步推断＋酯化＋水解＋分子式）符合 05 定位。

### 元数据、格式与校验

- 元数据：`module=有机化学`、`title=有机合成与推断`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 一致；`level=advanced`、`recommended=true` 符合综合推断与路线设计的高阶定位；`aliases` 5 个；`keyPoints` 6 条，覆盖分子式与结构推断、官能团转化、反应类型与方程式、路线设计与评价、限定同分异构体、加聚/缩聚；`summary`、`scope`、`examFocus`、`avoid` 与题面相符；`v1Links=["senior-chemistry-redox"]` 为真实 senior v1 知识点 ID（氧化还原反应），符合规则；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全；题目 ID 为 `qb-v1-gext-chemistry-organic-synthesis-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；单选 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；04 题干标注“（多选）”；选择题解析均以“正确答案：X。”开头并与答案一致；`source=原创`，`tags` 5 个；无额外归属字段、无图片/外部依赖、无答案泄漏。
- 答案目标：01=B、02=A、04=AD、05=D，与 `workplan.json` CH-3 targets 一致；01/02/05 答案字母 B/A/D 互不相同；全组单选分布均衡。
- 校验：只读运行 `validate-extension.mjs --only=gext-chemistry-organic-hydrocarbons,gext-chemistry-organic-derivatives,gext-chemistry-organic-synthesis,gext-chemistry-structure,gext-chemistry-experiments,gext-chemistry-comprehensive`，结果 PASS（0 error、0 warning；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示化学 18/18 点目标全部通过；另以只读脚本核对 ID、选项、解析前缀、评分要点、禁用词与 `v1Links`，均无异常。
- 内容边界：5 题均在 `scope`/`keyPoints` 内；路线只使用高中通行的卤代烃取代/消去、醇氧化、酯化、加聚等反应，未引入 Diels–Alder、Grignard、臭氧化或复杂波谱解析；第 05 题信息充分（A 的分子式、各步试剂条件），各中间体唯一；无图片依赖；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、结构/反应/方程式错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断；无其他影响结论的疑点。
