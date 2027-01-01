# 理阶考研方向 · 金融学综合（431）（`ky-finance`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：专业课
- **对应考研科目 / 代码**：431
- **知识点**：4 个；目标题量：16 题（每点 4 题）
- **关联 v1 工作区**：`uni-economics`
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。

## 工作区定位

面向金融硕士（431 金融学综合）及金融学相关专业课，覆盖货币金融学、金融市场与金融机构、公司金融、投资学、国际金融与金融风险；各校自命题范围有差异，本工作区取共同核心。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [货币金融学：货币、信用与利率](points/ky-finance-money-banking.md) | `ky-finance-money-banking` | 4 |
| 2 | [金融市场与金融机构](points/ky-finance-markets-institutions.md) | `ky-finance-markets-institutions` | 4 |
| 3 | [公司金融与投资学基础](points/ky-finance-corporate-investment.md) | `ky-finance-corporate-investment` | 4 |
| 4 | [货币政策、国际金融与金融风险](points/ky-finance-policy-global.md) | `ky-finance-policy-global` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-finance/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-finance.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-finance --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
