# 大学-考研-考研数学（数学一/二/三）（`ky-math`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 考研数学（数学一/二/三）
- 专业工作区类型：公共课；对应考研科目 / 代码：301；302；303
- 知识点覆盖：**5/5**；题目数：**20**（single 10 / multi 5 / short 5；basic 0 / standard 5 / challenge 15）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-math.json](../bank/ky-math.json) 由校验器生成）
- 独立验证：**5/5 点、20/20 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 2 / B 3 / C 3 / D 2；多选答案组合：AD×1、ABD×1、BD×1、AC×1、BC×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向考研数学一、数学二、数学三公共课复习，覆盖高等数学、线性代数、概率论与数理统计的核心计算、证明与综合应用；题目兼顾三类数学的共同核心与差异范围。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 极限、连续与一元微分学 | `ky-math-limits-differential` | 4 | kw-math | kw-psychology | 4/4 verified |
| 2 | 一元积分学、微分方程与无穷级数 | `ky-math-integral-ode-series` | 4 | kw-math | kw-psychology | 4/4 verified |
| 3 | 多元函数微积分与空间解析几何 | `ky-math-multivariable` | 4 | kw-math | kw-psychology | 4/4 verified |
| 4 | 线性代数 | `ky-math-linear-algebra` | 4 | kw-math | kw-psychology | 4/4 verified |
| 5 | 概率论与数理统计 | `ky-math-probability-statistics` | 4 | kw-math | kw-psychology | 4/4 verified |

## 验证与修订

无 issue、无返修。验证者用 Node 复核了极限、导数、积分、级数、多元、线代、概率统计的全部计算；数一/数三范围标注（级数、概率统计等）已核对。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 5 个 JSON，对应上表 5 个 pointId
- 工作区汇总：`bank/ky-math.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（5 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
