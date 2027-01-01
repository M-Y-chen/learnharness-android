# 理阶考研方向 · 会计与财务管理（`ky-accounting`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：专业课
- **对应考研科目 / 代码**：会计学/财务管理专业课（各校自命题）；199 管理类联考（另列路线）
- **知识点**：4 个；目标题量：16 题（每点 4 题）
- **关联 v1 工作区**：`uni-economics`
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。

## 工作区定位

面向会计学硕、财务管理及 MPAcc 专业课基础（不含 199 管理类联考，另列后续路线），覆盖会计基本理论、财务会计、财务报表分析、财务管理与管理会计基础。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [会计基本理论与财务报告](points/ky-accounting-principles-reporting.md) | `ky-accounting-principles-reporting` | 4 |
| 2 | [资产、负债与所有者权益核算](points/ky-accounting-assets-liabilities.md) | `ky-accounting-assets-liabilities` | 4 |
| 3 | [收入、费用、利润与财务报表分析](points/ky-accounting-income-analysis.md) | `ky-accounting-income-analysis` | 4 |
| 4 | [财务管理与管理会计基础](points/ky-accounting-finance-management.md) | `ky-accounting-finance-management` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-accounting/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-accounting.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-accounting --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
