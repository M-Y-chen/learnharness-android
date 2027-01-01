# 理阶考研方向 · 考研数学（数学一/二/三）（`ky-math`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：公共课
- **对应考研科目 / 代码**：301；302；303
- **知识点**：5 个；目标题量：20 题（每点 4 题）
- **关联 v1 工作区**：`uni-math`
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。

## 工作区定位

面向考研数学一、数学二、数学三公共课复习，覆盖高等数学、线性代数、概率论与数理统计的核心计算、证明与综合应用；题目兼顾三类数学的共同核心与差异范围。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [极限、连续与一元微分学](points/ky-math-limits-differential.md) | `ky-math-limits-differential` | 4 |
| 2 | [一元积分学、微分方程与无穷级数](points/ky-math-integral-ode-series.md) | `ky-math-integral-ode-series` | 4 |
| 3 | [多元函数微积分与空间解析几何](points/ky-math-multivariable.md) | `ky-math-multivariable` | 4 |
| 4 | [线性代数](points/ky-math-linear-algebra.md) | `ky-math-linear-algebra` | 4 |
| 5 | [概率论与数理统计](points/ky-math-probability-statistics.md) | `ky-math-probability-statistics` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-math/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-math.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-math --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
