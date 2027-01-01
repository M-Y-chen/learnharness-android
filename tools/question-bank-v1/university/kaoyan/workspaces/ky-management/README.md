# 理阶考研方向 · 管理学（管理学原理与组织管理）（`ky-management`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：专业课
- **对应考研科目 / 代码**：管理学专业课（各校自命题）；199 管理类联考（另列路线）
- **知识点**：4 个；目标题量：16 题（每点 4 题）
- **关联 v1 工作区**：`uni-economics`
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。

## 工作区定位

面向管理学学硕与部分管理类专业课程，覆盖管理学导论、管理思想、决策、组织设计、组织行为、领导激励、沟通、控制、战略管理与人力资源管理；199 管理类联考另列后续路线。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [管理导论、管理思想与决策](points/ky-management-intro-decision.md) | `ky-management-intro-decision` | 4 |
| 2 | [组织设计与组织行为](points/ky-management-organization-behavior.md) | `ky-management-organization-behavior` | 4 |
| 3 | [领导、激励与沟通](points/ky-management-leadership-motivation.md) | `ky-management-leadership-motivation` | 4 |
| 4 | [控制、战略管理与人力资源管理](points/ky-management-control-strategy.md) | `ky-management-control-strategy` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-management/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-management.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-management --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
