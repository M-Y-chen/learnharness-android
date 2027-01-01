# 验证记录 · 元素周期律与化学键（gext-chemistry-periodic-bonding）

- 验证者：gext-v-ch1
- 日期：2027-01-01
- 结论：通过（5/5 题 verified；含 1 条非阻塞性评分细化备注）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`（03 只导出题干），遮住 `answer`、`reference`、`explanation`，逐题独立求解后再打开完整题库对照；本点未提前接触答案。

- **01**：Cl、Al、Mg、Na 均位于第三周期，同周期主族元素从左到右原子半径逐渐减小，故 $r(\mathrm{Na})>r(\mathrm{Mg})>r(\mathrm{Al})>r(\mathrm{Cl})$，Na 最大。独立答案：**D**。
- **02**：X 为原子半径最小的元素 → H；Y 为地壳中含量最多的元素 → O；Z 的单质在空气中燃烧生成淡黄色固体 → Na（生成 $\mathrm{Na_2O_2}$）；W 的单质常温下为黄绿色气体 → Cl；原子序数 1＜8＜11＜17，符合递增。A 项 Na 与 Cl 同处第三周期，$r(\mathrm{Na})>r(\mathrm{Cl})$，即 W＞Z 错误；B 项 $\mathrm{O^{2-}}$ 与 $\mathrm{Na^+}$ 均 10 电子，$\mathrm{O^{2-}}$ 核电荷数（8）较小、离子半径较大，故“Y 的离子＜Z 的离子”错误；C 项 W 的简单氢化物 HCl 水溶液呈强酸性，正确；D 项 Z 的最高价氧化物对应水化物 NaOH 是强碱，不是两性氢氧化物，错误。独立答案：**C**。
- **03**：X 的最外层电子数是电子层数的 2 倍，周期 2 时最外层 4 个电子（C），周期 3 时为 S；因 Y 为 O（原子序数 8）且原子序数依次增大，X 只能为 C（6），S（16）不合。Y 为 O；Z 是短周期主族元素中原子半径最大者 → Na；W 的最高价氧化物对应水化物酸性在短周期主族元素中最强 → $\mathrm{HClO_4}$ → Cl。（1）X=C、Y=O、Z=Na、W=Cl；W 位于第三周期第ⅦA族。（2）X 与 Y 按 1∶2 形成 $\mathrm{CO_2}$，结构式 O=C=O，含极性共价键（C=O 双键）。（3）Z 与 Y 按 1∶1 形成淡黄色固体 $\mathrm{Na_2O_2}$，由 $\mathrm{Na^+}$ 与 $\mathrm{O_2^{2-}}$ 构成，含离子键和非极性共价键（O—O 键）。（4）简单离子半径 $r(\mathrm{Cl^-})>r(\mathrm{Na^+})$：$\mathrm{Cl^-}$ 核外 3 个电子层、18 个电子，$\mathrm{Na^+}$ 核外 2 个电子层、10 个电子，$\mathrm{Cl^-}$ 电子层数更多，半径更大。（5）$\mathrm{Cl_2}+2\mathrm{OH^-}=\mathrm{Cl^-}+\mathrm{ClO^-}+\mathrm{H_2O}$（电荷：左 −2，右 −1−1＝−2，守恒）。独立答案：与参考答案一致。
- **04**：A 项含共价键的化合物不一定是共价化合物，如 NaOH、$\mathrm{Na_2O_2}$、$\mathrm{NH_4Cl}$ 均含共价键但属离子化合物，错误；B 项同周期主族元素从左到右原子半径渐减，同周期金属元素从左到右金属性减弱，最高价氧化物对应水化物碱性减弱（NaOH＞$\mathrm{Mg(OH)_2}$＞$\mathrm{Al(OH)_3}$），正确；C 项同主族从上到下电子层数增多、半径增大、失电子能力增强、金属性增强，正确；D 项干冰升华只破坏分子间作用力，不破坏分子内共价键，正确。独立答案：**BCD**。
- **05**：X 的最外层电子数是最内层电子数的 2 倍，最内层为 2 个电子，最外层为 4 个 → C 或 Si；Y 的简单氢化物使湿润红色石蕊试纸变蓝 → $\mathrm{NH_3}$ → Y=N（7），原子序数 X＜Y，故 X=C（6），Si（14）不合。Z 的单质燃烧生成淡黄色固体 → Na；W 的单质为黄绿色气体 → Cl；即 C、N、Na、Cl。A 项同周期 $r(\mathrm{Na})>r(\mathrm{Cl})$，W＞Z 错误；B 项 $\mathrm{Cl^-}$（3 层 18 电子）半径大于 $\mathrm{Na^+}$（2 层 10 电子），正确；C 项最高价氧化物对应水化物酸性 $\mathrm{HClO_4}>\mathrm{HNO_3}$，Y＞W 错误；D 项 $\mathrm{H_2CO_3}$ 酸性弱于 $\mathrm{HNO_3}$，错误。独立答案：**B**。

## 对照结果

- `qb-v1-gext-chemistry-periodic-bonding-01`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，指出四元素均处第三周期、同周期从左到右原子半径减小，给出 Na＞Mg＞Al＞Cl 的正确顺序并排除 A、B、C；无第二正确项，basic 定位合适。
- `qb-v1-gext-chemistry-periodic-bonding-02`：verified。官方答案 C，与独立答案一致；解析逐一推断 H、O、Na、Cl 并核对原子序数递增，说明 A（Na＞Cl）、B（$\mathrm{O^{2-}}>\mathrm{Na^+}$，同 10 电子、氧核电荷数小）、D（NaOH 为强碱）错因；C 的 HCl 强酸性正确；standard 定位合适。
- `qb-v1-gext-chemistry-periodic-bonding-03`：verified。参考答案与独立解答一致：元素符号 C、O、Na、Cl 与 W 的位置；$\mathrm{CO_2}$ 结构式 O=C=O 及极性共价键；$\mathrm{Na_2O_2}$ 的离子键与非极性共价键；$r(\mathrm{Cl^-})>r(\mathrm{Na^+})$ 及电子层数理由；$\mathrm{Cl_2}+2\mathrm{OH^-}=\mathrm{Cl^-}+\mathrm{ClO^-}+\mathrm{H_2O}$ 均正确。评分要点为 ① 3 分＋② 2 分＋③ 2 分＋④ 3 分＋⑤ 2 分＝12 分，含元素符号错 1～2 个得 1 分、只答“共价键”得 0.5 分、漏答一种化学键不得分、化学方程式未写成离子方程式最多 1 分、等价表述给分等规则，可操作；解析“思路/易错点”与参考答案一致。standard 定位合适。**非阻塞性评分细化备注**：第(4)问评分要点写“指出 $\mathrm{Cl^-}$ 有 3 个电子层、$\mathrm{Na^+}$ 有 2 个电子层，或从核电荷数对电子吸引角度说明，1 分”。对 $\mathrm{Cl^-}$ 与 $\mathrm{Na^+}$ 这一对（电子层数不同、并非等电子离子），半径差异的主因是电子层数，核电荷数（Cl 17＞Na 11）若单独作为“吸引强”的理由反而会推出半径更小，不能作为正确理由单独给分。主答案与主评分路径（电子层数）正确，该备选表述不改变答案与主要判分，不构成阻塞；建议后续修订时删去该“或”分支，或明确限定其仅用于等电子离子比较。
- `qb-v1-gext-chemistry-periodic-bonding-04`：verified。官方答案 BCD，与独立答案一致；题干标注“（多选）”；解析以“正确答案：BCD。”开头，说明 A 的反例（NaOH、$\mathrm{Na_2O_2}$、$\mathrm{NH_4Cl}$），B 的同周期递变与 NaOH＞$\mathrm{Mg(OH)_2}$＞$\mathrm{Al(OH)_3}$ 实例，C 的同主族递变，D 的干冰升华只克服分子间作用力；BCD 按字母顺序，3 个正确项，无第二正确项；standard 定位合适。
- `qb-v1-gext-chemistry-periodic-bonding-05`：verified。官方答案 B，与独立答案一致；解析先由“最外层＝最内层×2”与原子序数关系排除 Si、确定 X=C，再由 Y 的氢化物使红色石蕊变蓝确定 Y=N，Z=Na、W=Cl；逐项说明 A（Na＞Cl）、C（$\mathrm{HClO_4}>\mathrm{HNO_3}$）、D（$\mathrm{H_2CO_3}<\mathrm{HNO_3}$）错因；B 的 $\mathrm{Cl^-}>\mathrm{Na^+}$ 理由与 03 一致；元素推断条件充分、唯一，challenge 定位合适。

### 元数据、格式与校验

- 元数据：`module=物质结构与元素化合物`、`title=元素周期律与化学键`、`categoryId=gext-chemistry`，与 `taxonomy-plan.json`、`workplan.json` 一致；`level=basic`、`recommended=true` 与基础高频点定位相符；`aliases` 6 个、`keyPoints` 5 条、`scope/examFocus/avoid` 齐全，scope 覆盖周期表结构与位置、同周期/同主族半径与金属性/非金属性递变、最高价氧化物对应水化物酸碱性、简单氢化物稳定性、离子半径、离子键/共价键与化合物类型、元素推断；avoid 明确不考电离能/电负性精细计算、杂化轨道/VSEPR/晶胞参数、镧系锕系与超重元素；`v1Links=["chemistry-periodic-law","chemistry-chemical-bond"]` 已在 v1 种子目录中核实存在；无 TODO、占位符、外链、图片或禁用词。
- 题库：顶层字段齐全且 `topic=元素周期律与化学键`、`generatedAt=2027-01-01` 正确；5 题 ID 为 `qb-v1-gext-chemistry-periodic-bonding-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 3–5 个；选择题恰 4 项、文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择题解析前缀与答案一致；无额外归属字段。
- 答案目标：01=D、02=C、04=BCD、05=B，与 `workplan.json` 的 CH-1 targets 一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...`（CH-1 六点），PASS（0 error、0 warning；6/6 点、30 题）；附加只读脚本核对 ID、题型/难度、选项、答案、解析前缀、评分要点、禁用词与 `v1Links`，均无异常。
- 内容边界：5 题均围绕短周期主族元素推断、周期律与化学键，属于本点 scope；未涉及电离能、电负性数值、杂化轨道、VSEPR 或晶胞计算；元素推断条件充分；无图片/外部依赖、无答案泄漏；原创性依据 `source=原创` 与题面内部证据判断，未做全网查重。
- 覆盖说明（非阻塞）：`keyPoints` 所列“简单氢化物稳定性”未单独设题，但 02、05 已考简单氢化物水溶液酸性与最高价氧化物对应水化物酸性，属 5 题容量下的覆盖侧重，未发现范围外内容或元数据失实。

## 修复与复核

无需修复。5 题（01–05）均 verified；未发现答案错误、第二正确项、条件不足、方程式/电子转移/计算错误、评分不可操作、超纲、解析不一致或歧义。上述 03 第(4)问评分要点中的备选理由属非阻塞性评分细化备注，建议后续统一润色时修订，不影响本次通过；不确定项：未做全网查重，原创性依据 `source=原创` 与题面内部证据判断。
