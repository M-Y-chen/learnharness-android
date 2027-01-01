# 理阶考研方向 · 经济学（微观经济学与宏观经济学）（`ky-economics`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：专业课
- **对应考研科目 / 代码**：各校自命题（常见 801/802/803 等）；396 经济类综合能力（部分专硕）
- **知识点**：5 个；目标题量：20 题（每点 4 题）
- **关联 v1 工作区**：`uni-economics`
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。

## 工作区定位

面向经济学学硕与部分经济类专硕的专业课复习，覆盖微观经济学与宏观经济学的核心理论、图形分析、计算与政策评价；不针对单一院校自命题风格。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [微观经济学：需求、供给与消费者行为](points/ky-economics-micro-demand-consumer.md) | `ky-economics-micro-demand-consumer` | 4 |
| 2 | [微观经济学：生产、成本与市场结构](points/ky-economics-micro-production-market.md) | `ky-economics-micro-production-market` | 4 |
| 3 | [微观经济学：一般均衡、福利与市场失灵](points/ky-economics-micro-welfare-failure.md) | `ky-economics-micro-welfare-failure` | 4 |
| 4 | [宏观经济学：国民收入核算与 IS-LM](points/ky-economics-macro-is-lm.md) | `ky-economics-macro-is-lm` | 4 |
| 5 | [宏观经济学：AD-AS、失业通胀、增长与开放经济](points/ky-economics-macro-growth-open.md) | `ky-economics-macro-growth-open` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-economics/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-economics.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-economics --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
