# 验证记录 · 化学实验基础与探究（gext-chemistry-experiments）

- 验证者：gext-v-ch3
- 日期：2027-01-01
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先仅导出题干与选项（03 仅题干），遮住 `answer`、`reference`、`explanation`，独立完成操作规范判断、除杂方案评价、氯气制备与净化、检验现象分析及滴定误差推导后再打开对照；本人未参与本点写作。

- **01（独立答案 A）**：甲烷可燃，点燃前必须验纯，A 正确。稀释浓硫酸应将浓硫酸沿器壁缓慢倒入水中并搅拌，不能把水倒入浓硫酸，B 错误；浓硫酸沾到皮肤应先用干布拭去、再用大量水冲洗并涂 $\mathrm{NaHCO_3}$ 溶液，不能用 NaOH 溶液，C 错误；给试管中液体加热，体积不超过试管容积的 $1/3$，不是 $1/2$，D 错误。
- **02（独立答案 B）**：乙酸与饱和 $\mathrm{Na_2CO_3}$ 溶液反应生成易溶的乙酸钠，乙酸乙酯难溶于饱和 $\mathrm{Na_2CO_3}$ 溶液且密度小于水，振荡分液可除去乙酸，B 正确。饱和 $\mathrm{Na_2CO_3}$ 溶液还能吸收 $\mathrm{CO_2}$（生成 $\mathrm{NaHCO_3}$），A 错误；加 NaOH 会将 $\mathrm{NaHCO_3}$ 转化为 $\mathrm{Na_2CO_3}$，C 错误；灼热 CuO 将 CO 氧化为 $\mathrm{CO_2}$，消耗主要成分，D 错误。
- **03（独立解答）**：（1）$\mathrm{MnO_2}+4\mathrm{HCl}(\text{浓})\xrightarrow{\Delta}\mathrm{MnCl_2}+\mathrm{Cl_2}\uparrow+2\mathrm{H_2O}$；$\mathrm{MnO_2}$ 为氧化剂，HCl 为还原剂（浓盐酸还表现酸性）。（2）先通过饱和氯化钠溶液（饱和食盐水）除去 HCl，再通过浓硫酸干燥；若颠倒，气体先被干燥、再经食盐水时又带出水蒸气，收集不到干燥氯气。（3）向上排空气法；$\mathrm{Cl_2}$ 密度比空气大，且能溶于水并与水反应，不能用排水法；湿润淀粉-KI 试纸变蓝；$\mathrm{Cl_2+2I^-=2Cl^-+I_2}$。（4）用 NaOH 溶液吸收；$\mathrm{Cl_2+2OH^-=Cl^-+ClO^-+H_2O}$。（5）HCl 极易溶于水，而 $\mathrm{Cl_2}$ 在饱和食盐水中溶解度很小，饱和食盐水还抑制 $\mathrm{Cl_2}$ 与水的反应，可减少 $\mathrm{Cl_2}$ 损失。
- **04（独立答案 ABC）**：羊毛主要成分为蛋白质，灼烧有烧焦羽毛气味；腈纶为合成纤维，无此气味，A 正确。$\mathrm{Fe(OH)_3}$ 胶体有丁达尔效应，$\mathrm{FeCl_3}$ 溶液没有，B 正确。苯不溶于水且密度比水小，苯在上层、水在下层，分液时先放出下层水，再从分液漏斗上口倒出苯，C 正确。氨气溶于水显碱性，能使湿润红色石蕊试纸变蓝；湿润蓝色石蕊试纸遇氨气不会变红，D 错误。
- **05（独立答案 C）**：$c(\mathrm{HCl})=\dfrac{c(\mathrm{NaOH})V(\mathrm{NaOH})}{V(\mathrm{HCl})}$，$V(\mathrm{HCl})=20.00\ \mathrm{mL}$。A：酸式滴定管未用待测盐酸润洗，残水稀释盐酸，消耗 NaOH 体积偏小，测得浓度偏低；B：锥形瓶残水不改变 HCl 的物质的量，无影响；C：碱式滴定管滴定前尖嘴有气泡、滴定后气泡消失，读出的 NaOH 体积偏大，测得浓度偏高；D：终点时俯视滴定管读数，末读数偏小，算得 NaOH 体积偏小，测得浓度偏低。故使结果偏高的是 C。

## 对照结果

- `qb-v1-gext-chemistry-experiments-01`：verified。官方答案 A，与独立解答一致；解析以“正确答案：A。”开头，说明甲烷验纯的必要性，并逐项指出 B（应酸入水）、C（不能滥用 NaOH，应先干布拭去、大量水冲洗、涂碳酸氢钠溶液）、D（应为 $1/3$）的错误；操作规范与事故处理准确，basic 定位合适。
- `qb-v1-gext-chemistry-experiments-02`：verified。官方答案 B，与独立解答一致；解析以“正确答案：B。”开头，说明乙酸乙酯与饱和 $\mathrm{Na_2CO_3}$ 溶液的分层分液原理，并解释 A（$\mathrm{Na_2CO_3}$ 吸收 $\mathrm{CO_2}$）、C（NaOH 转化 $\mathrm{NaHCO_3}$）、D（CuO 氧化 CO）的错因；除杂原则“不引入新杂质、不消耗主体”明确，standard 定位合适。
- `qb-v1-gext-chemistry-experiments-03`：verified。参考答案与独立解答一致：制氯气方程式配平、条件与气体符号正确，氧化剂/还原剂判断正确；净化顺序为饱和食盐水后浓硫酸，顺序颠倒导致重新带水；向上排空气法的密度与溶解性理由、淀粉-KI 变蓝及 $\mathrm{Cl_2+2I^-=2Cl^-+I_2}$、NaOH 尾气吸收及 $\mathrm{Cl_2+2OH^-=Cl^-+ClO^-+H_2O}$ 均正确；饱和食盐水的原因完整。评分要点为 ① 3 分＋② 3 分＋③ 4 分＋④ 2 分＋⑤ 2 分＝14 分，含试剂名称须写“饱和”、离子方程式等价形式、尾气不用澄清石灰水等说明，可操作；解析与参考答案一致。standard 定位合适。
- `qb-v1-gext-chemistry-experiments-04`：verified。官方答案 ABC，与独立解答一致；题干标注“（多选）”，解析以“正确答案：ABC。”开头；A（羊毛/腈纶灼烧鉴别）、B（丁达尔效应）、C（苯与水密度、分液操作）均正确，D 的错因（应使湿润红色石蕊试纸变蓝，蓝色石蕊不会变红）准确；无第二正确项，standard 定位合适。
- `qb-v1-gext-chemistry-experiments-05`：verified。官方答案 C，与独立解答一致；解析以“正确答案：C。”开头，先给出计算式，再逐项分析 A（稀释→V 偏小→偏低）、B（无影响）、C（气泡使读数体积偏大→偏高）、D（俯视使末读数偏小→V 偏小→偏低）。“滴定管俯视读数偏小、仰视读数偏大”的读数规律与中和滴定误差方向经独立推导一致；酚酞指示剂选择、酸式/碱式滴定管使用均正确；挑战难度（四情景误差分析，需区分气泡与俯视读数两个易错点）符合 05 定位。

### 元数据、格式与校验

- 元数据：`module=实验与综合`、`title=化学实验基础与探究`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 一致；`level=basic`、`recommended=true` 符合高考实验基础的高频定位；`aliases` 5 个；`keyPoints` 6 条，覆盖基本操作与安全、气体制备/净化/收集/尾气、分离提纯、检验与鉴别、中和滴定与误差、方案设计评价；`summary`、`scope`、`examFocus`、`avoid` 与题面相符；`v1Links=[]` 合法；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全；题目 ID 为 `qb-v1-gext-chemistry-experiments-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；单选 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；04 题干标注“（多选）”；选择题解析均以“正确答案：X。”开头并与答案一致；`source=原创`，`tags` 5 个；无额外归属字段、无图片/外部依赖、无答案泄漏。
- 答案目标：01=A、02=B、04=ABC、05=C，与 `workplan.json` CH-3 targets 一致；01/02/05 答案字母 A/B/C 互不相同；全组单选分布均衡。
- 校验：只读运行 `validate-extension.mjs --only=gext-chemistry-organic-hydrocarbons,gext-chemistry-organic-derivatives,gext-chemistry-organic-synthesis,gext-chemistry-structure,gext-chemistry-experiments,gext-chemistry-comprehensive`，结果 PASS（0 error、0 warning；6/6 知识点、30 题）；只读运行 `audit-targets.mjs` 显示化学 18/18 点目标全部通过；另以只读脚本核对 ID、选项、解析前缀、评分要点、禁用词与 `v1Links`，均无异常。
- 内容边界：5 题均在 `scope`/`keyPoints` 内；第 01 题只把“用 NaOH 冲洗皮肤”作为错误操作辨识，未提供危险操作；第 03 题为教材常规 $\mathrm{MnO_2}$ 与浓盐酸制氯气并含尾气处理，未给出危险物质精确配比；第 05 题只给滴定操作情景、不编造实验数据；无图片依赖；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、实验操作/安全/现象/方程式错误、评分不可操作、超纲、解析不一致或歧义。不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断；无其他影响结论的疑点。
