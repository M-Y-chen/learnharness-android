# 大学-考研-材料与化学（材料科学基础、物理化学、有机与无机分析化学）（`ky-materials`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 材料与化学（材料科学基础、物理化学、有机与无机分析化学）
- 专业工作区类型：专业课；对应考研科目 / 代码：材料与化工/材料科学与工程专业课（各校自命题）；化学专业课（各校自命题）
- 知识点覆盖：**4/4**；题目数：**16**（single 8 / multi 4 / short 4；basic 0 / standard 4 / challenge 12）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-materials.json](../bank/ky-materials.json) 由校验器生成）
- 独立验证：**4/4 点、16/16 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 2 / B 2 / C 2 / D 2；多选答案组合：BCD×1、AC×1、BC×1、ABD×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向材料科学与工程、材料与化工及化学相关考研专业课，覆盖材料科学基础、材料力学性能与表征、物理化学、有机化学与无机/分析化学；各校科目不同，本工作区取材料与化学的共同核心。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 材料科学基础 | `ky-materials-materials-science` | 4 | kw-law | kw-politics | 4/4 verified |
| 2 | 材料力学性能与表征基础 | `ky-materials-mechanical-properties` | 4 | kw-law | kw-politics | 4/4 verified |
| 3 | 物理化学 | `ky-materials-physical-chemistry` | 4 | kw-law | kw-politics | 4/4 verified |
| 4 | 有机化学与无机/分析化学 | `ky-materials-organic-inorganic` | 4 | kw-law | kw-politics | 4/4 verified |

## 验证与修订

无 issue。验证者对 FCC 致密度/面密度/理论密度、断裂韧度、拉伸指标、一级反应/Ea、滴定与分光光度、配合物构型等复核。非阻塞说明（四氨合铜构型限定、简答未设数字分值、MS-03 等价计数）记录在验证记录中。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 4 个 JSON，对应上表 4 个 pointId
- 工作区汇总：`bank/ky-materials.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（4 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
