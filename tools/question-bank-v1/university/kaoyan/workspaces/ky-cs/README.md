# 理阶考研方向 · 计算机学科专业基础（408）（`ky-cs`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：专业课
- **对应考研科目 / 代码**：408
- **知识点**：5 个；目标题量：20 题（每点 4 题）
- **关联 v1 工作区**：`uni-cs`
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。

## 工作区定位

面向计算机考研 408 统考，覆盖数据结构、计算机组成原理、操作系统、计算机网络四门科目，题目对标考研单选题与综合应用题，强调手工推算、复杂度分析与系统综合。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [数据结构：线性结构、树与查找](points/ky-cs-data-structures-linear.md) | `ky-cs-data-structures-linear` | 4 |
| 2 | [数据结构：图、排序与算法分析](points/ky-cs-data-structures-graph-sort.md) | `ky-cs-data-structures-graph-sort` | 4 |
| 3 | [计算机组成原理](points/ky-cs-computer-organization.md) | `ky-cs-computer-organization` | 4 |
| 4 | [操作系统](points/ky-cs-operating-systems.md) | `ky-cs-operating-systems` | 4 |
| 5 | [计算机网络](points/ky-cs-computer-networks.md) | `ky-cs-computer-networks` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-cs/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-cs.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-cs --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
