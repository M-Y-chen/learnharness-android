# 理阶考研方向 · 考研数学·极限专项强化（`ky-math-limits`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：专项强化
- **对应考研科目 / 代码**：301；302；303
- **知识点**：9 个；目标题量：36 题（每点 4 题）
- **关联 v1 工作区**：`uni-math`
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。

## 工作区定位

面向考研数学一/二/三的极限与连续专题强化：在 ky-math 基础上，按极限的概念与性质、无穷小与无穷大及其比较、极限计算、未定式、积分型极限、数列极限、连续与间断、存在性证明、闭区间上连续函数的性质九个子专题集中训练；题目定位为考研强化至综合，适合专项突破与查漏补缺。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [极限计算：等价无穷小、有理化与因式分解](points/ky-math-limits-elementary.md) | `ky-math-limits-elementary` | 4 |
| 2 | [未定式：洛必达法则与泰勒展开](points/ky-math-limits-indeterminate.md) | `ky-math-limits-indeterminate` | 4 |
| 3 | [变限积分、定积分定义与积分型极限](points/ky-math-limits-integral.md) | `ky-math-limits-integral` | 4 |
| 4 | [数列极限：夹逼、单调有界与递推](points/ky-math-limits-sequence.md) | `ky-math-limits-sequence` | 4 |
| 5 | [连续、间断点与参数讨论](points/ky-math-limits-continuity.md) | `ky-math-limits-continuity` | 4 |
| 6 | [极限存在性证明与综合应用](points/ky-math-limits-existence.md) | `ky-math-limits-existence` | 4 |
| 7 | [极限的概念与性质](points/ky-math-limits-concept-properties.md) | `ky-math-limits-concept-properties` | 4 |
| 8 | [无穷小与无穷大及其比较](points/ky-math-limits-infinitesimal.md) | `ky-math-limits-infinitesimal` | 4 |
| 9 | [闭区间上连续函数的性质](points/ky-math-limits-closed-interval.md) | `ky-math-limits-closed-interval` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-math-limits/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-math-limits.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-math-limits --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
