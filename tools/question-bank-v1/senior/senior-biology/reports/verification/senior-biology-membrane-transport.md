# 验证记录 · 细胞膜与物质运输（senior-biology-membrane-transport）

- 验证者：verify-biology
- 日期：2027-01-01
- 结论：通过（3/3 题 verified；未发现 issue，无需修复）

## 独立求解摘要

验证方法：先从 `bank/points/senior-biology-membrane-transport.json` 仅提取 `prompt` 与 `options`（`-03` 仅题干），遮住 `answer`、`reference`、`explanation`；独立作答并记录后，再逐题对照答案字段。

- `qb-v1-senior-biology-membrane-transport-01`：O₂ 属于小分子，顺浓度梯度直接穿过磷脂双分子层，不需要转运蛋白和细胞代谢释放的能量 → 自由扩散。**独立答案：A。**
- `qb-v1-senior-biology-membrane-transport-02`：抑制呼吸后 K⁺ 吸收速率显著下降、水分吸收速率基本不变 → K⁺ 吸收依赖呼吸供能，为主动运输；水吸收为被动运输、不耗能。逐项判断：A 协助扩散不耗能，无法解释吸收速率显著下降；C 水吸收不耗能，与“基本不变”矛盾；D “载体蛋白全部失活”缺乏依据，主要限制是供能不足；B 正确。**独立答案：B。**
- `qb-v1-senior-biology-membrane-transport-03`：独立作答要点：（1）主动运输。依据：①土壤溶液中 K⁺ 浓度远低于细胞内，K⁺ 仍被吸收并在细胞内积累，属逆浓度梯度运输；②需要细胞膜上相应载体蛋白协助，并消耗细胞代谢释放的能量（由呼吸作用供能）。（2）呼吸抑制剂使细胞供能减少，K⁺ 吸收速率下降。（3）细胞膜上 K⁺ 载体等相关转运蛋白的种类、数量和活性受细胞调控，控制 K⁺ 的吸收与排出，使细胞内 K⁺ 浓度保持相对稳定。自估要点：第（1）问 3 分、第（2）问 2 分、第（3）问 2 分，共 7 分。

## 对照结果

- `qb-v1-senior-biology-membrane-transport-01`：**verified**。答案 A 与独立答案一致。B 需要转运蛋白、C 通常逆浓度进行且需载体并耗能、D 用于大分子或颗粒物，三项均确实错误且无歧义；解析逐项说明，与答案一致。basic 为直接回忆，难度匹配；题干对象（氧气、组织细胞）明确，归属本点“自由扩散/被动运输”，不超纲。
- `qb-v1-senior-biology-membrane-transport-02`：**verified**。答案 B 唯一正确：由“抑制呼吸后 K⁺ 吸收显著下降、水分基本不变”可判定 K⁺ 为耗能的主动运输、水为不耗能的被动运输；A、C 与实验结果矛盾，D 的“全部失活”绝对化且与“供能不足”这一主因不符。解析覆盖全部选项并给出正确推导，与答案一致；standard 需 1–2 步推理；题干自包含、条件充分。
- `qb-v1-senior-biology-membrane-transport-03`：**verified**。参考答案与独立要点一致：（1）主动运输及两条依据；（2）吸收速率下降及呼吸供能减少的理由；（3）转运蛋白种类、数量（及活性）受调控，吸收与排出相对平衡。评分要点共 7 分（1+2+1+1+1+1），分问可操作；明确接受“主动运输需要 ATP”“载体蛋白数量有限”等合理表述，并规定只写“主动运输”而无依据时第（1）问最多得 1 分。解析与参考答案一致，并点出漏答“逆浓度梯度”或“载体蛋白”、误判为协助扩散等易错点。第（1）问中“逆浓度梯度”可由题干直接判定，“需载体并消耗能量”是主动运输的固有特征且与第（2）问呼吸抑制剂相呼应，不构成条件不足。standard 简答，归属“主动运输/转运蛋白/选择透过性”，不超纲。

## 格式与合规核查

- 结构：JSON 合法、UTF-8 无 BOM；`schemaVersion=1`、`bankVersion="v1"`、`stageId="senior"`、`clusterId="senior-biology"`、`pointId` 与文件名一致、`topic="细胞膜与物质运输"`、`generatedAt="2027-01-01"`。
- 题型/答案：`-01/-02` 为 single/basic、single/standard，均为 4 个选项 A–D、`answer` 恰 1 项、`reference=""`；`-03` 为 short/standard，`options=[]`、`answer=[]`、`reference` 含参考答案与评分要点。ID 符合 `qb-v1-<pointId>-NN` 且全科唯一，无重复题干、无重复选项文本。
- 文本/格式：本点无 `$`/LaTeX 公式；无 `§`、`\(...\)`、代码围栏、`lh-question`；无 TODO、待补充、PLACEHOLDER 等占位内容；无答案或解析泄漏；选项无“以上都对/以上都不对”等组合式表述；解析均从“正确答案：X。”开始并覆盖全部 3 个干扰项（自动检查 + 人工阅读）。
- 合规：`source="原创"`；逐题阅读为常规概念的原创表述，未发现与教材/外部题逐字复制、外部图片、超链接、品牌、隐私或争议性内容。
- 只读校验：运行 `validate-bank.mjs`（未加 `--write`、`--write-report`、`--write-cluster`）对 senior-biology 全科输出 **PASS（0 error，0 warning）**；全科 15 题（single 10 / short 5；basic 5 / standard 10），单选答案分布 A3/B3/C2/D2，本点 3 题在覆盖范围内。

## 修复与复核

无需修复。3 题均为 verified，无待修复、待复核项。
