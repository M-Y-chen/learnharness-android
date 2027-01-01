# 验证记录 · 物质结构与性质（gext-chemistry-structure）

- 验证者：gext-v-ch3
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先仅导出题干与选项（03 仅题干），遮住 `answer`、`reference`、`explanation`，独立完成电子排布、杂化与构型判断、晶体类型比较及晶胞计算后再打开对照；本人未参与本点写作。

- **01（独立答案 D）**：基态 Na 为 $1s^22s^22p^63s^1$，有 K、L、M 三个能层，最外层 3s 有 1 个电子，D 正确。根据洪特规则，基态碳原子 2p 的两个电子分占两个 2p 轨道且自旋平行，A 错误；同周期主族元素第一电离能总体增大但有反常（如 N>O、Mg>Al），B 错误；电负性 F>O>N>C，C 错误。
- **02（独立答案 C）**：$\mathrm{NH_3}$ 中 N 为 $\mathrm{sp^3}$ 杂化，含 1 对孤对电子，构型为三角锥形，正负电荷中心不重合，是极性分子，C 正确。$\mathrm{SO_2}$ 为 V 形、S 为 $\mathrm{sp^2}$ 杂化，A 错误；氢键属于分子间作用力，不是化学键，B 错误；$\mathrm{CH_4}$ 与 $\mathrm{CCl_4}$ 均为对称正四面体，是非极性分子，D 错误。
- **03（独立解答）**：（1）N：$1s^22s^22p^3$，2p 有 3 个未成对电子。（2）$\mathrm{NH_3}$ 三角锥形、N 为 $\mathrm{sp^3}$ 杂化；$\mathrm{NH_4^+}$ 正四面体形、N 为 $\mathrm{sp^3}$ 杂化。（3）$\mathrm{NH_3}$ 中 N 的 4 个 $\mathrm{sp^3}$ 杂化轨道有 1 个被孤对电子占据，孤对电子对成键电子对的排斥大于成键电子对之间的排斥，键角由 $109^\circ28'$ 压缩到约 $107^\circ$；$\mathrm{NH_4^+}$ 中 4 个 $\mathrm{sp^3}$ 轨道全部成键、无孤对电子，键角为 $109^\circ28'$。（4）N>O：N 的 2p 为半充满 $2p^3$，较稳定；O 为 $2p^4$，失去 1 个电子后达 $2p^3$ 半充满，故 O 的第一电离能较小。（5）$\mathrm{NH_3}$ 分子间存在氢键，$\mathrm{PH_3}$ 分子间只有范德华力，氢键较强使 $\mathrm{NH_3}$ 沸点更高。（6）深蓝色阳离子为 $[\mathrm{Cu(NH_3)_4}]^{2+}$，中心离子 $\mathrm{Cu^{2+}}$，配体 $\mathrm{NH_3}$。
- **04（独立答案 CD）**：NaCl 熔融破坏离子键，A 错误；$\mathrm{CO_2}$ 为分子晶体、$\mathrm{SiO_2}$ 为共价晶体，B 错误；石墨为混合型晶体，层内共价键、层间范德华力，层内离域电子使其导电、层间易滑动使其质软，C 正确；金刚石与晶体硅均为共价晶体，C—C 键比 Si—Si 键短且强，金刚石熔点更高，D 正确。
- **05（独立答案 B）**：A 的微粒数 $8\times\frac18+6\times\frac12=4$，B 的微粒数 $12\times\frac14+1=4$，化学式为 AB，A 错误。该晶胞即 NaCl 型：A 在顶点/面心，B 在棱心/体心，A 与 B 的配位数均为 6，B 正确。晶胞体积 $(a\times10^{-10}\ \mathrm{cm})^3=a^3\times10^{-30}\ \mathrm{cm^3}$，质量 $\frac{4(M_A+M_B)}{N_A}\ \mathrm g$，密度 $\frac{4(M_A+M_B)\times10^{30}}{N_A a^3}\ \mathrm{g\cdot cm^{-3}}$，C 漏掉 $10^{30}$，错误。A—B 最短距离为棱长一半 $a/2$；$\frac{\sqrt2}{2}a$ 是 A—A（或 B—B）的最近距离，D 错误。

## 对照结果

- `qb-v1-gext-chemistry-structure-01`：verified。官方答案 D，与独立解答一致；解析以“正确答案：D。”开头，给出 Na 的电子排布与能层，并解释 A（洪特规则）、B（N>O、Mg>Al 反常）、C（F>O>N>C）的错因；电子排布与周期律表述准确，basic 定位合适。
- `qb-v1-gext-chemistry-structure-02`：verified。官方答案 C，与独立解答一致；解析以“正确答案：C。”开头，说明 $\mathrm{NH_3}$ 的杂化、孤对电子、构型与极性，并指出 A（$\mathrm{SO_2}$ 为 V 形、$\mathrm{sp^2}$）、B（氢键不是化学键）、D（$\mathrm{CH_4}$、$\mathrm{CCl_4}$ 为非极性分子）的错误；无第二正确项，standard 定位合适。
- `qb-v1-gext-chemistry-structure-03`：verified。参考答案与独立解答一致：N 的电子排布与 3 个未成对电子；$\mathrm{NH_3}$/$\mathrm{NH_4^+}$ 的构型与杂化；用孤对电子排斥解释 $107^\circ$ 与 $109^\circ28'$ 的差异；N>O 及 $2p^3$ 半充满理由；$\mathrm{NH_3}$ 氢键与 $\mathrm{PH_3}$ 范德华力的沸点解释；$[\mathrm{Cu(NH_3)_4}]^{2+}$ 的中心离子与配体。评分要点为 ① 2 分＋② 4 分＋③ 2 分＋④ 2 分＋⑤ 2 分＋⑥ 2 分＝14 分，含电子排布等价写法、构型/杂化用词、理由分点与“等表述均可”的规则，可操作；解析与参考答案一致。standard 定位合适。
- `qb-v1-gext-chemistry-structure-04`：verified。官方答案 CD，与独立解答一致；题干标注“（多选）”，解析以“正确答案：CD。”开头；A 的离子键、B 的 $\mathrm{SiO_2}$ 共价晶体判断、C 的石墨混合型晶体与导电/质软原因、D 的键长键能与熔点比较均准确；无第二正确项，standard 定位合适。
- `qb-v1-gext-chemistry-structure-05`：verified。官方答案 B，与独立解答一致；解析以“正确答案：B。”开头，完整给出 A、B 微粒数（各 4）、AB 型化学式、NaCl 型配位数 6、含 $10^{30}$ 单位换算的密度式以及最短 A—B 距离 $a/2$ 与 $\frac{\sqrt2}{2}a$ 的归属；C 项漏 $10^{30}$ 的判断和 D 项错因均成立。经独立复算：$8\times\frac18+6\times\frac12=4$，$12\times\frac14+1=4$；A—A/B—B 最近距离为面对角线一半 $\frac{\sqrt2}{2}a$；挑战难度（微粒数、配位数、密度单位换算、最短距离辨析）符合 05 定位。

### 元数据、格式与校验

- 元数据：`module=实验与综合`、`title=物质结构与性质`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 一致；`level=advanced`、`recommended=true` 符合高考结构综合题的高阶定位；`aliases` 5 个；`keyPoints` 6 条，覆盖电子排布、电离能/电负性、VSEPR/杂化/极性、晶体类型与熔点、晶胞计数/配位数/最短距离/密度、配合物；`summary`、`scope`、`examFocus`、`avoid` 与题面相符；`v1Links=["chemistry-chemical-bond","chemistry-periodic-law"]` 经 `seed_catalog-v3.json` 核对，二者均为真实 senior v1 知识点（cluster 为 `senior-chemistry`），合法；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全；题目 ID 为 `qb-v1-gext-chemistry-structure-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；单选 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；04 题干标注“（多选）”；选择题解析均以“正确答案：X。”开头并与答案一致；`source=原创`，`tags` 5 个；无额外归属字段、无图片/外部依赖、无答案泄漏。
- 答案目标：01=D、02=C、04=CD、05=B，与 `workplan.json` CH-3 targets 一致；01/02/05 答案字母 D/C/B 互不相同；全组单选分布均衡。
- 校验：只读运行 `validate-extension.mjs --only=gext-chemistry-organic-hydrocarbons,gext-chemistry-organic-derivatives,gext-chemistry-organic-synthesis,gext-chemistry-structure,gext-chemistry-experiments,gext-chemistry-comprehensive`，结果 PASS（0 error、0 warning；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示化学 18/18 点目标全部通过；另以只读脚本核对 ID、选项、解析前缀、评分要点、禁用词与 `v1Links`，均无异常。
- 内容边界：5 题均在 `scope`/`keyPoints` 内；晶胞限定为 NaCl 型立方结构，密度换算与最短距离属高中常规晶胞计算，未涉及空间利用率推导、复杂分数坐标或分子轨道理论；$\mathrm{NH_3}$/$\mathrm{NH_4^+}$ 键角与 $[\mathrm{Cu(NH_3)_4}]^{2+}$ 均为高中教材范围；无图片依赖；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、结构/晶胞计算/方程式错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断；无其他影响结论的疑点。
