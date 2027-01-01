# 初中经济与决策（junior-economics）题库 v1 交接总结

- 学段 / 星系：初中 / 经济与决策（`junior` / `junior-economics`）
- 覆盖知识点：3/3
- 题目数：9（single 6 / multi 0 / short 3；basic 3 / standard 6 / challenge 0）
- 单选答案字母分布：A 1 / B 2 / C 2 / D 1
- 结构校验：PASS，0 error / 0 warning（详见 [reports/VALIDATION.md](reports/VALIDATION.md)）
- 独立验证：3/3 个知识点、9/9 道题均独立复核并判定 verified；验证者：writer-learning（未参与经济与决策写作）
- 修改闭环：初验发现 `risk-insurance-02` 中“如实告知健康状况”超出知识卡范围；原作者已删除相关题干、选项、解析与标签，并同步清理 `risk-insurance-03` 同类表述，答案仍唯一为 C。验证者复核确认卡外考点清除、无新歧义，关闭 issue。
- 未解决问题：无（不需要 `reports/ISSUES.md`）
- 交接日期：2027-01-01

## 知识点与验证结果

| # | 知识点 | pointId | 题数 | 独立验证 |
|---:|---|---|---:|---|
| 1 | 收支与预算 | `junior-economics-budget` | 3 | 3/3 verified（通过） |
| 2 | 广告与消费决策 | `junior-economics-advertising` | 3 | 3/3 verified（通过） |
| 3 | 风险与保险 | `junior-economics-risk-insurance` | 3 | 3/3 verified（通过） |

## 文件清单

- `bank/points/*.json`（3 个知识点文件，权威数据）
- `bank/junior-economics.json`（校验器生成的星系汇总）
- `reports/VALIDATION.md`（校验器报告）
- `reports/verification/*.md`（3 份独立验证记录）
- `reports/SUMMARY.md`（本文件）

## 口径与备注

- 按共享规范默认口径：每知识点 3 道基线题（01 基础单选、02 标准单选、03 标准简答），不追加题；全部 `source="原创"`。
- 题目与解析为原创内容，未使用外部图片、链接或教材/考试原题；只考各知识点知识卡及初中范围。
- 独立验证由未参与本工作区写作的成员完成，先独立求解/推导，再对照答案与解析；证据见各验证记录。
- 本题库仅制作内容；未修改 `_shared/`、`points/`、其他工作区、App 代码或数据库。
- 验证/复核备注：`advertising-03` 中“预算”仅作可选判断理由，不是必答项或考查点，验证者确认不构成知识点归属问题；`risk-insurance` 最终 3/3 题 verified。
