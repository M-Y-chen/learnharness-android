# 初中天文与地球（junior-earth）题库 v1 交接总结

- 学段 / 星系：初中 / 天文与地球（`junior` / `junior-earth`）
- 覆盖知识点：7/7
- 题目数：21（single 14 / multi 0 / short 7；basic 7 / standard 14 / challenge 0）
- 单选答案字母分布：A 4 / B 4 / C 3 / D 3
- 结构校验：PASS，0 error / 0 warning（详见 [reports/VALIDATION.md](reports/VALIDATION.md)）
- 独立验证：7/7 个知识点、21/21 道题均独立复核并判定 verified；验证者：writer-physics（前 4 点）、writer-biology（后 3 点）；两人均未参与天文与地球写作
- 修改闭环：无验证 issue，无需修复。
- 未解决问题：无（不需要 `reports/ISSUES.md`）
- 交接日期：2027-01-01

## 知识点与验证结果

| # | 知识点 | pointId | 题数 | 独立验证 |
|---:|---|---|---:|---|
| 1 | 昼夜交替与时区 | `junior-earth-day-night-time-zones` | 3 | 3/3 verified（通过） |
| 2 | 天气与气候 | `junior-earth-weather-climate` | 3 | 3/3 verified（通过） |
| 3 | 太阳系与八大行星 | `junior-earth-solar-system` | 3 | 3/3 verified（通过） |
| 4 | 月相 | `earth-moon-phases` | 3 | 3/3 verified（通过） |
| 5 | 四季成因 | `earth-seasons` | 3 | 3/3 verified（通过） |
| 6 | 水循环 | `earth-water-cycle` | 3 | 3/3 verified（通过） |
| 7 | 板块运动 | `earth-plate-tectonics` | 3 | 3/3 verified（通过） |

## 文件清单

- `bank/points/*.json`（7 个知识点文件，权威数据）
- `bank/junior-earth.json`（校验器生成的星系汇总）
- `reports/VALIDATION.md`（校验器报告）
- `reports/verification/*.md`（7 份独立验证记录）
- `reports/SUMMARY.md`（本文件）

## 口径与备注

- 按共享规范默认口径：每知识点 3 道基线题（01 基础单选、02 标准单选、03 标准简答），不追加题；全部 `source="原创"`。
- 题目与解析为原创内容，未使用外部图片、链接或教材/考试原题；只考各知识点知识卡及初中范围。
- 独立验证由未参与本工作区写作的成员完成，先独立求解/推导，再对照答案与解析；证据见各验证记录。
- 本题库仅制作内容；未修改 `_shared/`、`points/`、其他工作区、App 代码或数据库。
- 验证/复核备注：太阳系分类按知识卡“类地行星/巨行星”两类口径设问，评分要点对类别名称从宽，不构成歧义。
