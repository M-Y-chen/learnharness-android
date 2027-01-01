# 验证记录 · 有机化学：烃（gext-chemistry-organic-hydrocarbons）

- 验证者：gext-v-ch3
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 仅导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立推断后再打开完整题库对照；本人未参与本点写作。

- **01（独立答案 A）**：$\mathrm{CH_4}$ 为正四面体，四个 C—H 键完全等同，A 正确。乙烯只含 1 个碳碳双键，B 中“2 个碳碳双键”错误；苯环六个碳碳键完全相同，不是单双键交替，C 错误；聚乙烯为饱和碳链，不含碳碳双键，不能使溴的四氯化碳溶液褪色，D 错误。
- **02（独立答案 B）**：甲烷与氯气的取代逐步进行，即使体积比 1:1 也得到 $\mathrm{CH_3Cl}$、$\mathrm{CH_2Cl_2}$、$\mathrm{CHCl_3}$、$\mathrm{CCl_4}$ 与 HCl 的混合物，A 错误；苯与液溴在 $\mathrm{FeBr_3}$ 催化下生成溴苯和 HBr，是取代反应，B 正确；乙烯与溴水生成 1,2-二溴乙烷属于加成，C 错误；苯的硝化生成硝基苯属于取代，D 错误。
- **03（独立解答）**：（1）$\mathrm{CH_3CH_2OH}\xrightarrow[\text{170}^\circ\mathrm{C}]{\text{浓硫酸}}\mathrm{CH_2=CH_2}\uparrow+\mathrm{H_2O}$，条件为浓硫酸、170 ℃，浓硫酸作催化剂和脱水剂；（2）$\mathrm{CH_2=CH_2+Br_2=CH_2BrCH_2Br}$，加成反应，乙烯使酸性 $\mathrm{KMnO_4}$ 溶液褪色体现还原性；（3）$n\,\mathrm{CH_2=CH_2}\xrightarrow{\text{一定条件}}\mathrm{[CH_2-CH_2]}_n$，聚乙烯不能使溴水褪色，因为分子中不含碳碳双键；（4）通过足量溴水（或溴的四氯化碳溶液）；若用酸性 $\mathrm{KMnO_4}$ 溶液，乙烯被氧化为 $\mathrm{CO_2}$，会引入新杂质 $\mathrm{CO_2}$，得不到纯净甲烷；（5）石油的裂解，属于化学变化。
- **04（独立答案 BC）**：异戊烷（2-甲基丁烷）有 4 种化学环境的氢，一氯代物 4 种；新戊烷（2,2-二甲基丙烷）12 个氢等效，一氯代物 1 种，二者不同，A 错误。乙烯 6 个原子共面、乙炔 4 个原子共线，二者均含不饱和键，都能与溴加成，B 正确。苯和甲苯均能发生取代，甲苯甲基可被酸性 $\mathrm{KMnO_4}$ 氧化为苯甲酸而褪色，C 正确。等质量 $m$ 时甲烷耗氧 $m/16\times2=m/8\ \mathrm{mol}$，乙烯耗氧 $m/28\times3=3m/28\ \mathrm{mol}$，不相等，D 错误。
- **05（独立答案 C）**：相对分子质量 106 的芳香烃为 $\mathrm{C_8H_{10}}$（$12n+2n-6=106$，$n=8$）。既能使酸性 $\mathrm{KMnO_4}$ 溶液褪色、苯环上一氯代物又只有一种的是对二甲苯（苯环 4 个氢等效）；乙苯环上氢有 3 种，邻、间二甲苯环上氢分别有 2、3 种。故 A 不是邻二甲苯，B 错误；对二甲苯所有原子不可能共面（两个 $\mathrm{sp^3}$ 甲基氢不全在苯环平面内），A 错误；对二甲苯充分氧化得对苯二甲酸，其羧基能与 $\mathrm{NaHCO_3}$ 放出 $\mathrm{CO_2}$，C 正确；$\mathrm{C_8H_{10}}$ 芳香烃中苯环上只有一个取代基的只有乙苯 1 种，D 的“还有 3 种”错误。

## 对照结果

- `qb-v1-gext-chemistry-organic-hydrocarbons-01`：verified。官方答案 A，与独立解答一致；解析以“正确答案：A。”开头，逐项说明 A 正确及 B（乙烯只有 1 个双键）、C（苯环键完全相同）、D（聚乙烯不含双键）的错因；四个选项互斥，无第二正确项；结构表述准确，basic 定位合适。
- `qb-v1-gext-chemistry-organic-hydrocarbons-02`：verified。官方答案 B，与独立解答一致；解析以“正确答案：B。”开头，说明甲烷逐步取代的产物多样性、乙烯加成与苯的硝化反应类型，A、C、D 错因均成立；反应条件（液溴、$\mathrm{FeBr_3}$；浓硝酸、浓硫酸、加热）准确，standard 定位合适。
- `qb-v1-gext-chemistry-organic-hydrocarbons-03`：verified。参考答案与独立解答逐点一致：乙醇消去制乙烯的方程式、170 ℃ 条件及浓硫酸“催化剂和脱水剂”作用正确；乙烯与溴的加成方程式、还原性正确；加聚方程式链节与 $n$ 规范；除杂试剂与酸性 $\mathrm{KMnO_4}$ 引入 $\mathrm{CO_2}$ 的理由正确；裂解及化学变化判断正确。评分要点为 ① 3 分＋② 3 分＋③ 3 分＋④ 3 分＋⑤ 2 分＝14 分，含 170 ℃、溴水状态、加聚链节、除杂试剂等等价与扣分规则，可操作；解析“思路/易错点”与参考答案一致。standard 定位合适。
- `qb-v1-gext-chemistry-organic-hydrocarbons-04`：verified。官方答案 BC，与独立解答一致；题干明确标注“（多选）”，解析以“正确答案：BC。”开头；A 项异戊烷 4 种/新戊烷 1 种一氯代物、D 项耗氧量计算均经独立复算，B、C 正确且无第二正确项；同分异构体与燃烧计算属本点 keyPoint 5，standard 定位合适。
- `qb-v1-gext-chemistry-organic-hydrocarbons-05`：verified。官方答案 C，与独立解答一致；解析以“正确答案：C。”开头，给出 $\mathrm{C_8H_{10}}$ 的推导、对二甲苯的判定、对苯二甲酸与 $\mathrm{NaHCO_3}$ 的反应，并说明 A（甲基氢不共面）、B（不是邻二甲苯）、D（只有一个取代基的只有乙苯）的错因。选项 D 的“还有 3 种”经穷举为乙苯 1 种，确错；挑战难度（结构推断＋同分异构体＋羧酸性质）符合 05 定位。

### 元数据、格式与校验

- 元数据：`module=有机化学`、`title=有机化学：烃`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 一致；`level=basic`、`recommended=true` 符合高考高频基础点定位；`aliases` 5 个（要求 2–6）；`keyPoints` 6 条（要求 4–6），覆盖甲烷、乙烯、乙炔、苯及同系物、同分异构体与燃烧推断、石油加工；`summary`、`scope`、`examFocus`、`avoid` 与题面一致，无超纲承诺；`v1Links=[]` 合法；无 TODO、占位符、外链、图片（`avoid` 中“不依赖图片”为边界说明）或禁用词。
- 题库：`schemaVersion=1`、`bankVersion=v1-ext`、`stageId=senior`、`generatedAt=2027-01-01` 等顶层字段齐全；题目 ID 为 `qb-v1-gext-chemistry-organic-hydrocarbons-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；单选恰 4 项且文本不重复，`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；04 题干标注“（多选）”；选择题解析均以“正确答案：X。”开头并与答案一致；`source=原创`，`tags` 5 个；无额外归属字段、无图片/外部依赖、无答案泄漏。
- 答案目标：01=A、02=B、04=BC、05=C，与 `workplan.json` CH-3 的 targets 一致；01/02/05 答案字母 A/B/C 互不相同；全组单选分布均衡。
- 校验：只读运行 `validate-extension.mjs --only=gext-chemistry-organic-hydrocarbons,gext-chemistry-organic-derivatives,gext-chemistry-organic-synthesis,gext-chemistry-structure,gext-chemistry-experiments,gext-chemistry-comprehensive`，结果 PASS（0 error、0 warning；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示化学 18/18 点目标全部通过；另以只读脚本核对 ID、选项、解析前缀、评分要点、禁用词与 `v1Links`，均无异常。
- 内容边界：5 题均在 `scope`/`keyPoints` 内；05 由烃的分子式与苯环一氯代物数推断结构，氧化产物对苯二甲酸仅作为性质推断的落点，属“苯的同系物的氧化”，未超纲；无复杂机理、竞赛计数或图片依赖；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、结构/反应/方程式错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断；无其他影响结论的疑点。
