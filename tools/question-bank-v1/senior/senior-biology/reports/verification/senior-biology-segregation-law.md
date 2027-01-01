# 验证记录 · 基因的分离定律（senior-biology-segregation-law）

- 验证者：verify-biology
- 日期：2027-01-01
- 结论：通过（3/3 题 verified；未发现 issue，无需修复）

## 独立求解摘要

验证方法：先从 `bank/points/senior-biology-segregation-law.json` 仅提取 `prompt` 与 `options`（`-03` 仅题干），遮住 `answer`、`reference`、`explanation`；独立作答并记录后，再逐题对照答案字段。

- `qb-v1-senior-biology-segregation-law-01`：纯种高茎 DD × 矮茎 dd → 子一代全为 Dd 高茎；Dd 自交时产生 D、d 两种各占 1/2 的配子，随机结合 → DD∶Dd∶dd = 1∶2∶1；DD、Dd 均表现高茎，dd 表现矮茎 → 高茎∶矮茎 = 3∶1。A 项 1∶1 为测交表型比；B 项 1∶2∶1 为基因型比；D 项 9∶3∶3∶1 为两对相对性状独立遗传时 F₂ 的表型比。**独立答案：C。**
- `qb-v1-senior-biology-segregation-law-02`：杂合红果 Rr 自交，所得 F₁ 基因型为 RR∶Rr∶rr = 1∶2∶1；F₁ 红果中 RR 占 1/3、Rr 占 2/3。RR 自交后代全为红果；Rr 自交后代中黄果占 1/4。让 F₁ 红果分别自交并汇总所有后代，黄果比例 = (2/3)×(1/4) = **1/6**。A 项 1/4 是误把 F₁ 红果全部当作 Rr；C 项 1/3 是 Rr 占 F₁ 红果的比例，不是黄果在后代中的比例；D 项 1/12 是误按 (1/3)×(1/4) 计算。**独立答案：B。**
- `qb-v1-senior-biology-segregation-law-03`：独立方案与要点：（1）让待测高茎豌豆与矮茎豌豆（dd）杂交（测交），统计足够多后代中高茎与矮茎的个体数。（2）若待测亲本为 DD：DD×dd，DD 只产生 D 配子，dd 只产生 d 配子，后代全为 Dd，表现高茎 → 结论为 DD；若待测亲本为 Dd：Dd×dd，Dd 产生 D、d 两种比例相等的配子，dd 只产生 d 配子，后代 Dd∶dd = 1∶1，即高茎∶矮茎≈1∶1 → 结论为 Dd。遗传图解应含亲本、配子及后代的基因型与表现型。（3）Dd 产生 D、d 两种比例相等的配子，是形成配子时成对的等位基因 D、d 彼此分离、分别进入不同配子的结果；dd 只产生 d 配子，雌雄配子随机结合 → Dd∶dd = 1∶1，即高茎∶矮茎≈1∶1，体现分离定律。自估：第（1）问 1 分；第（2）问 DD 图解 2 分、Dd 图解 2 分；第（3）问等比例配子 1 分、分离实质 1 分、随机结合或“后代足够多”1 分；共 8 分。

## 对照结果

- `qb-v1-senior-biology-segregation-law-01`：**verified**。答案 C 与独立答案一致。A（测交表型比）、B（基因型比）、D（两对相对性状的 F₂ 表型比）均确实错误且无歧义；解析逐项解释，与答案一致。basic 直接回忆孟德尔一对相对性状实验，难度匹配；归属“分离定律/一对相对性状”，不超纲。
- `qb-v1-senior-biology-segregation-law-02`：**verified**。答案 B（1/6）由独立概率推导得出，并用精确分数复核：(2/3)×(1/4)=1/6。A、C、D 均为把 Rr 比例、自交黄果率或分母用错所得的典型错值，解析对三项错因的解释正确且与答案一致。题中 F₁ 由题干自行界定为杂合红果自交所得子代，“分别自交并统计所有后代”指汇总各株 F₁ 红果的自交后代，按等量后代统计，题意唯一、无歧义。standard 为理解与应用的两步概率推理，难度匹配；严格属于分离定律。
- `qb-v1-senior-biology-segregation-law-03`：**verified**。方案、两种遗传图解要点、预期结果与结论、分离定律解释均与独立作答一致。评分要点共 8 分（1+2+2+1+1+1），分项可操作；明确“遗传图解中亲本基因型、配子、后代基因型与表现型齐全即可，书写形式可不同”，并接受“测交后代出现矮茎即可判定为 Dd”等合理表述；对“后代数量足够多”“雌雄配子随机结合”也设置了 1 分。解析与参考答案一致并列出常见错误（用自交或高茎×高茎代替测交、混淆基因型比与表型比、漏写配子形成过程等）。standard 简答，归属“测交/基因型鉴定/遗传图解/分离定律实质”，不超纲。

## 格式与合规核查

- 结构：JSON 合法、UTF-8 无 BOM；`schemaVersion=1`、`bankVersion="v1"`、`stageId="senior"`、`clusterId="senior-biology"`、`pointId` 与文件名一致、`topic="基因的分离定律"`、`generatedAt="2027-01-01"`。
- 题型/答案：`-01/-02` 为 single/basic、single/standard，均 4 个选项 A–D、`answer` 恰 1 项、`reference=""`；`-03` 为 short/standard，`options=[]`、`answer=[]`、`reference` 含参考答案与评分要点。ID 符合 `qb-v1-<pointId>-NN` 且全科唯一，无重复题干、无重复选项文本。
- 文本/格式：本点无 `$`/LaTeX 公式（比例使用“∶”）；无 `§`、`\(...\)`、代码围栏、`lh-question`；无 TODO、待补充、PLACEHOLDER 等占位内容；无答案或解析泄漏；选项无组合式表述；解析均从“正确答案：X。”开始，并覆盖全部 3 个干扰项。
- 合规：`source="原创"`；逐题阅读为通用遗传规律的原创表述与原创情境，未发现与教材/外部题逐字复制、外部图片、超链接、品牌、隐私或争议性内容。
- 只读校验：运行 `validate-bank.mjs`（未加 `--write`、`--write-report`、`--write-cluster`）对 senior-biology 全科输出 **PASS（0 error，0 warning）**；全科 15 题（single 10 / short 5；basic 5 / standard 10），单选答案分布 A3/B3/C2/D2，本点 3 题在覆盖范围内。

## 修复与复核

无需修复。3 题均为 verified，无待修复、待复核项。
