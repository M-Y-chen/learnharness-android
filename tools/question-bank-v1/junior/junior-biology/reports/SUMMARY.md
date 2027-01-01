# 初中生物（junior-biology）题库 v1 交接总结

- 学段 / 星系：初中 / 生物（`junior` / `junior-biology`）
- 覆盖知识点：5/5
- 题目数：15（single 10 / multi 0 / short 5；basic 5 / standard 10 / challenge 0）
- 单选答案字母分布：A 2 / B 3 / C 3 / D 2
- 结构校验：PASS，0 error / 0 warning（详见 [reports/VALIDATION.md](reports/VALIDATION.md)）
- 独立验证：5/5 个知识点、15/15 道题均独立复核并判定 verified；验证者：writer-earth（未参与生物写作）
- 修改闭环：无验证 issue，无需修复。
- 未解决问题：无（不需要 `reports/ISSUES.md`）
- 交接日期：2027-01-01

## 知识点与验证结果

| # | 知识点 | pointId | 题数 | 独立验证 |
|---:|---|---|---:|---|
| 1 | 细胞的基本结构 | `junior-biology-cell-structure` | 3 | 3/3 verified（通过） |
| 2 | 血液循环 | `junior-biology-blood-circulation` | 3 | 3/3 verified（通过） |
| 3 | 基因的显性与隐性 | `junior-biology-heredity-dominance` | 3 | 3/3 verified（通过） |
| 4 | 光合作用 | `biology-photosynthesis` | 3 | 3/3 verified（通过） |
| 5 | 细胞呼吸 | `biology-cellular-respiration` | 3 | 3/3 verified（通过） |

## 文件清单

- `bank/points/*.json`（5 个知识点文件，权威数据）
- `bank/junior-biology.json`（校验器生成的星系汇总）
- `reports/VALIDATION.md`（校验器报告）
- `reports/verification/*.md`（5 份独立验证记录）
- `reports/SUMMARY.md`（本文件）

## 口径与备注

- 按共享规范默认口径：每知识点 3 道基线题（01 基础单选、02 标准单选、03 标准简答），不追加题；全部 `source="原创"`。
- 题目与解析为原创内容，未使用外部图片、链接或教材/考试原题；只考各知识点知识卡及初中范围。
- 独立验证由未参与本工作区写作的成员完成，先独立求解/推导，再对照答案与解析；证据见各验证记录。
- 本题库仅制作内容；未修改 `_shared/`、`points/`、其他工作区、App 代码或数据库。
- 验证/复核备注：验证记录另有一处非阻塞措辞润色建议（细胞结构 Q02 解析末句指代），不构成事实错误或歧义，未改动题库。
