# 校验报告 · 大学考研方向 / 生物学（生物化学、细胞、分子遗传与生态进化）（ky-biology）

- 生成时间：2027-01-01T06:33:38.764Z
- 扩展包：`university/kaoyan/`（考研方向专业工作区；不在种子内容 v3 的 128 点内；不改 `_shared/` 与 6 个 v1 大学工作区）
- 工作区：`ky-biology`（专业课；对应考研科目/代码：生物学/生物与医药专业课（各校自命题））
- 结果：**PASS（0 error）**，warning 0
- 知识点覆盖：4/4
- 题目总数：16（single 8 / multi 4 / short 4；basic 0 / standard 4 / challenge 12）
- 单选答案字母分布：A 2 / B 2 / C 2 / D 2
- 多选答案组合：ABD×1、AC×1、BC×1、BCD×1

## 警告

无。

## 按知识点

| pointId | 知识点 | 题数 | single | multi | short | basic | standard | challenge |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| `ky-biology-biochemistry` | 生物化学 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |
| `ky-biology-cell-biology` | 细胞生物学 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |
| `ky-biology-molecular-genetics` | 分子生物学与遗传学 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |
| `ky-biology-ecology-evolution` | 生态学与生物进化 | 4 | 2 | 1 | 1 | 0 | 1 | 3 |

## 说明

- 本扩展包以考研公共课与主流专业课科目结构为参考，由 `kaoyan/taxonomy.json` 与 `workspaces/<id>/points/*.md` 固定范围；题目均为原创，不复制考研真题或任何外部题库原题。
- 本报告只覆盖结构/规则校验；答案正确性、干扰项是否成立、解析一致性、知识范围与考研难度须由独立验证者复核（见 `reports/verification/*.md`）。
- v1 种子题库仍以 `_shared/tools/validate-bank.mjs` 为准；本脚本不修改 6 个 v1 大学工作区。
