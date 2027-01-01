# 初中化学（junior-chemistry）题库 v1 交接总结

- 学段 / 星系：初中 / 化学（`junior` / `junior-chemistry`）
- 覆盖知识点：5/5
- 题目数：15（single 10 / multi 0 / short 5；basic 5 / standard 10 / challenge 0）
- 单选答案字母分布：A 2 / B 3 / C 3 / D 2
- 结构校验：PASS，0 error / 0 warning（详见 [reports/VALIDATION.md](reports/VALIDATION.md)）
- 独立验证：5/5 个知识点、15/15 道题均独立复核并判定 verified；验证者：writer-physics（未参与化学写作）
- 修改闭环：无验证 issue，无需修复。
- 未解决问题：无（不需要 `reports/ISSUES.md`）
- 交接日期：2027-01-01

## 知识点与验证结果

| # | 知识点 | pointId | 题数 | 独立验证 |
|---:|---|---|---:|---|
| 1 | 物理变化与化学变化 | `junior-chemistry-physical-chemical-change` | 3 | 3/3 verified（通过） |
| 2 | 溶解与溶液 | `junior-chemistry-solution` | 3 | 3/3 verified（通过） |
| 3 | 质量守恒定律 | `junior-chemistry-conservation-of-mass` | 3 | 3/3 verified（通过） |
| 4 | 原子结构 | `chemistry-atomic-structure` | 3 | 3/3 verified（通过） |
| 5 | 酸碱中和 | `chemistry-acid-base` | 3 | 3/3 verified（通过） |

## 文件清单

- `bank/points/*.json`（5 个知识点文件，权威数据）
- `bank/junior-chemistry.json`（校验器生成的星系汇总）
- `reports/VALIDATION.md`（校验器报告）
- `reports/verification/*.md`（5 份独立验证记录）
- `reports/SUMMARY.md`（本文件）

## 口径与备注

- 按共享规范默认口径：每知识点 3 道基线题（01 基础单选、02 标准单选、03 标准简答），不追加题；全部 `source="原创"`。
- 题目与解析为原创内容，未使用外部图片、链接或教材/考试原题；只考各知识点知识卡及初中范围。
- 独立验证由未参与本工作区写作的成员完成，先独立求解/推导，再对照答案与解析；证据见各验证记录。
- 本题库仅制作内容；未修改 `_shared/`、`points/`、其他工作区、App 代码或数据库。
- 验证/复核备注：验证者已重点核对知识卡中“酸碱恰好完全反应时溶液不一定呈中性”等特殊表述；对属初中范围但未逐字出现在卡面的说明（如 CO₂ 与 NaOH 反例、Al(OH)₃ 与盐酸方程式）评估为不超纲、不构成实质不公平。
