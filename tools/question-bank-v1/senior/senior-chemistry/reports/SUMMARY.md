# 高中-化学（senior-chemistry）题库 v1 交接总结

> 学段：高中（senior）｜星系：化学（senior-chemistry）｜制作日期：2027-01-01｜内容基线：种子内容 v3

## 总览

- 覆盖知识点：5/5
- 题目总数：15（single 10 / multi 0 / short 5；basic 5 / standard 10 / challenge 0）
- 单选答案分布：A 3 / B 3 / C 2 / D 2
- 结构校验：**PASS，0 error / 0 warning**（见 [VALIDATION.md](VALIDATION.md)）
- 独立验证：5/5 个知识点、15/15 道题均 verified；0 issue；终检两处润色已复核通过
- 未解决问题：无

## 覆盖与独立验证

| # | 知识点 | pointId | 题数 | 验证结论 | 验证记录 |
|---:|---|---|---:|---|---|
| 1 | 化学反应速率 | `senior-chemistry-reaction-rate` | 3 | 通过（润色后复核） | [查看](verification/senior-chemistry-reaction-rate.md) |
| 2 | 氧化还原反应 | `senior-chemistry-redox` | 3 | 通过（润色后复核） | [查看](verification/senior-chemistry-redox.md) |
| 3 | 化学平衡与平衡移动 | `senior-chemistry-equilibrium` | 3 | 通过（3/3 verified） | [查看](verification/senior-chemistry-equilibrium.md) |
| 4 | 化学键 | `chemistry-chemical-bond` | 3 | 通过（3/3 verified） | [查看](verification/chemistry-chemical-bond.md) |
| 5 | 元素周期律 | `chemistry-periodic-law` | 3 | 通过（3/3 verified） | [查看](verification/chemistry-periodic-law.md) |

## 验证要点

- 独立验证者逐题先遮住答案独立求解，再对照答案、参考答案与解析；已重新核算速率换算与比较、氧化还原配平与电子转移、平衡移动方向（含恒容充惰性气体）、电负性/键型与周期律递变。
- 全部答案唯一且与解析一致，干扰项均确错；化学式、配平、电子转移与单位均准确；简答题参考答案与评分要点完整、可操作；未发现答案错误、多解、超纲、解析不一致或事实/计算错误。
- 终检阶段对反应速率-03 的“放热升温与 H⁺ 浓度下降竞争”解释、氧化还原-03 的评分口径做了严谨性润色；独立复核确认答案、解析、分值不变，均仍为 verified。
- 单选答案 A/B/C/D 分布均衡；题目均为简体中文、原创或充分改写，无图片、外链、协议围栏或草稿/自错内容。

## 文件清单

- `bank/points/`：5 份知识点题目 JSON（`senior-chemistry-reaction-rate.json`、`senior-chemistry-redox.json`、`senior-chemistry-equilibrium.json`、`chemistry-chemical-bond.json`、`chemistry-periodic-law.json`）
- `bank/senior-chemistry.json`：学科汇总（由共享校验器 `--write-cluster` 生成）
- `reports/VALIDATION.md`：结构校验报告（由共享校验器 `--write-report` 生成）
- `reports/verification/`：5 份独立验证记录（见上表）
- `reports/SUMMARY.md`：本交接总结

## 分工与流程备注

- 本学段负责人统一协调 8 个学科；受并发上限约束，采用“每学科 1 名写手 + 1 名独立验证者”模式。写手与验证者角色分离，验证者未参与写作，写作用域互不重叠。
- 遵循默认口径：每知识点 3 道基线题（`01` 基础单选、`02` 标准单选、`03` 标准简答），本轮未追加多选或挑战题；`source` 均为“原创”，未使用外部图片/链接，未修改 `_shared/`、`points/` 或其他工作区，未运行构建、部署或 Git 操作。
- 终检润色闭环（2027-01-01）：反应速率-03 已补充“早期 H⁺ 浓度下降有减弱作用，但放热升温的促进作用占主导”；氧化还原-03 已明确“还原剂是 CO、氧化剂是 Fe₂O₃”，不再将“CO 中的 C”单独直接当作还原剂，总分仍为 8 分。两项修改经 verify-chemistry 独立复核通过，详见对应验证记录的“终检润色复核”小节。
