# 校验报告 · 大学考研方向 / 考研数学（数学一/二/三）（ky-math）

- 生成时间：2027-01-01T06:33:38.758Z
- 扩展包：`university/kaoyan/`（考研方向专业工作区；不在种子内容 v3 的 128 点内；不改 `_shared/` 与 6 个 v1 大学工作区）
- 工作区：`ky-math`（公共课；对应考研科目/代码：301；302；303）
- 结果：**PASS（0 error）**，warning 0
- 知识点覆盖：5/5
- 题目总数：20（single 10 / multi 5 / short 5；basic 0 / standard 5 / challenge 15）
- 单选答案字母分布：A 2 / B 3 / C 3 / D 2
- 多选答案组合：AD×1、ABD×1、BD×1、AC×1、BC×1

## 警告

无。

## 按知识点

| pointId | 知识点 | 题数 | single | multi | short | basic | standard | challenge |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| `ky-math-limits-differential` | 极限、连续与一元微分学 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |
| `ky-math-integral-ode-series` | 一元积分学、微分方程与无穷级数 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |
| `ky-math-multivariable` | 多元函数微积分与空间解析几何 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |
| `ky-math-linear-algebra` | 线性代数 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |
| `ky-math-probability-statistics` | 概率论与数理统计 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |

## 说明

- 本扩展包以考研公共课与主流专业课科目结构为参考，由 `kaoyan/taxonomy.json` 与 `workspaces/<id>/points/*.md` 固定范围；题目均为原创，不复制考研真题或任何外部题库原题。
- 本报告只覆盖结构/规则校验；答案正确性、干扰项是否成立、解析一致性、知识范围与考研难度须由独立验证者复核（见 `reports/verification/*.md`）。
- v1 种子题库仍以 `_shared/tools/validate-bank.mjs` 为准；本脚本不修改 6 个 v1 大学工作区。
