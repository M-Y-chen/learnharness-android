# 理阶考研方向 · 机械工程（力学与机械设计）（`ky-mechanical`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：专业课
- **对应考研科目 / 代码**：机械工程专业课（各校自命题）
- **知识点**：4 个；目标题量：16 题（每点 4 题）
- **关联 v1 工作区**：`uni-physics`
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。

## 工作区定位

面向机械工程、机械设计制造及其自动化等考研专业课，覆盖理论力学、材料力学、机械原理、机械设计四门常见核心课程；各校科目不同，本工作区取共同核心，题目需给出充分力学条件。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [理论力学](points/ky-mechanical-theoretical-mechanics.md) | `ky-mechanical-theoretical-mechanics` | 4 |
| 2 | [材料力学](points/ky-mechanical-materials-mechanics.md) | `ky-mechanical-materials-mechanics` | 4 |
| 3 | [机械原理](points/ky-mechanical-theory-of-machines.md) | `ky-mechanical-theory-of-machines` | 4 |
| 4 | [机械设计](points/ky-mechanical-machine-design.md) | `ky-mechanical-machine-design` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-mechanical/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-mechanical.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-mechanical --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
