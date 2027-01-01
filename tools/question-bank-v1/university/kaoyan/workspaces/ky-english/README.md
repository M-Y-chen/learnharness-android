# 理阶考研方向 · 考研英语（英语一/英语二）（`ky-english`）

> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。

- **类型**：公共课
- **对应考研科目 / 代码**：201；204
- **知识点**：4 个；目标题量：16 题（每点 4 题）
- **关联 v1 工作区**：无（公共课或新增方向）
- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）
- **语言**：英语题干、选项与英文材料可以使用英文；解析、参考答案与评分要点使用中文。英文材料必须原创，不得复制考研真题、教材或培训机构题目。

## 工作区定位

面向考研英语一、英语二的公共课复习，覆盖词汇与长难句、阅读理解、英译汉、写作；阅读与翻译材料全部原创，解析与评分要点使用中文，英语题目允许英文题干与选项。

## 知识点清单

| # | 知识点 | pointId | 题数 |
|---:|---|---|---:|
| 1 | [词汇、长难句与语法](points/ky-english-vocabulary-grammar.md) | `ky-english-vocabulary-grammar` | 4 |
| 2 | [阅读理解与语篇逻辑](points/ky-english-reading.md) | `ky-english-reading` | 4 |
| 3 | [翻译（英译汉）](points/ky-english-translation.md) | `ky-english-translation` | 4 |
| 4 | [写作（应用文与短文）](points/ky-english-writing.md) | `ky-english-writing` | 4 |

点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。

## 写作与验证

- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。
- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。
- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。

## 文件结构

```text
ky-english/
  README.md                     # 本文件
  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）
  bank/points/<pointId>.json    # 写手产出：每点 4 题
  bank/ky-english.json            # 校验器生成的工作区汇总
  reports/VALIDATION.md         # 校验器生成的结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录
  reports/SUMMARY.md            # 负责人交接总结
```

## 校验命令

```powershell
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-english --write-report --write-cluster
```

要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。
