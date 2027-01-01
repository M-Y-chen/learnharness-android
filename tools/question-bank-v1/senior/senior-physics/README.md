# 理阶基础题库 v1 · 高中物理（senior-physics）

> **独立工作区**：只写当前目录；其他工作区、`_shared/`、App/桌面仓库与 `seed-1.9.4` 只读。
> 本工作区与另外 27 个工作区并行；完成后由 1.9.5 开发对话统一汇总。不要修改别处。

## 启动语（新对话负责人直接复制）

```text
你是「理阶基础题库 v1」的工作区负责人，工作目录：F:\Study\qingxue-work\question-bank-v1\senior\senior-physics（高中物理）。
只在这个目录写入，其他路径只读；不要运行 Android Gradle/构建、不要部署/发布、不要 Git 提交/推送。
先读本工作区 README.md（F:\Study\qingxue-work\question-bank-v1\senior\senior-physics\README.md）与 points/ 下全部知识点参考，再读共享规范：F:\Study\qingxue-work\question-bank-v1\_shared\01-TASK-BRIEF.md、02-QUESTION-SPEC.md、03-QUALITY-AND-VALIDATION.md、04-SUBAGENT-PLAYBOOK.md、05-OPEN-DECISIONS.md。若当前工作目录不是本工作区，请直接使用上述绝对路径。
按 _shared 文档的默认口径，组织子代理尽可能并行：每个知识点一个写手（写 bank/points/<pointId>.json），再由未参与写作的验证者独立复核；用 node F:\Study\qingxue-work\question-bank-v1\_shared\tools\validate-bank.mjs F:\Study\qingxue-work\question-bank-v1\senior\senior-physics --write-report --write-cluster 校验并要求 0 error；完成本工作区的 bank、reports/verification、reports/VALIDATION.md 与 reports/SUMMARY.md。
每个知识点默认 3 题：01 基础单选、02 标准单选、03 标准简答（2 单选 + 1 简答）；允许按要求追加多选/挑战题。题目必须原创或充分改写、答案唯一且正确、解析与答案一致；先内部求解、自检、再入库；不要向学习者展示草稿、自错或“这题有误”类内容。
写作用域互不重叠：写手只写自己负责的 bank/points/<pointId>.json，验证者只写 reports/verification/<pointId>.md，负责人负责校验、汇总、报告与修复协调。
按文档默认推进，不需要等待确认；遇到文档无法覆盖的取舍或用户最新指示，以用户指示为准。完成后向用户简短汇报覆盖数、题数、校验/验证结果与遗留问题。
```

## 本工作区范围

- 学段：高中（`senior`）
- 星系 / 学科：物理（`senior-physics`）
- 知识点：**5 个**；默认基线题：**15 题**（每点 3 题：2 单选 + 1 简答）。
- 内容基线：种子内容 v3；只考本星系下列知识点及其知识卡范围。

## 知识点与参考（只读）

| # | 知识点 | pointId | 内容层级 | 推荐卡 | 星座主题名 | 参考 | 写手建议 |
|---|---|---|---|---|---|---|---|
| 1 | [牛顿第二定律](points/senior-physics-newton-second.md) | `senior-physics-newton-second` | 基础 | 是 | 力与动量 | [points/senior-physics-newton-second.md](points/senior-physics-newton-second.md) | W1 |
| 2 | [电场与电势](points/senior-physics-electric-field-potential.md) | `senior-physics-electric-field-potential` | 基础 | 是 | 电磁与波 | [points/senior-physics-electric-field-potential.md](points/senior-physics-electric-field-potential.md) | W2 |
| 3 | [动量守恒](points/senior-physics-momentum-conservation.md) | `senior-physics-momentum-conservation` | 进阶 | 否 | 力与动量 | [points/senior-physics-momentum-conservation.md](points/senior-physics-momentum-conservation.md) | W3 |
| 4 | [电磁感应](points/physics-electromagnetic-induction.md) | `physics-electromagnetic-induction` | 进阶 | 否 | 电磁与波 | [points/physics-electromagnetic-induction.md](points/physics-electromagnetic-induction.md) | W4 |
| 5 | [波与频率](points/physics-wave-frequency.md) | `physics-wave-frequency` | 基础 | 否 | 电磁与波 | [points/physics-wave-frequency.md](points/physics-wave-frequency.md) | W5 |

## 子代理分工建议（尽可能并行）

- **写手**：建议 5 人（W1–W5），每个知识点一人；每人只写自己的 `bank/points/<pointId>.json`。并发不足时也可 1 人负责 2 点（自行合并，但同一文件只能一人写）。
- **验证者**：2 人（V1/V2），写手完成并通过结构校验后独立复核；验证者只写 `reports/verification/<pointId>.md`。

| 写手 | 负责知识点 | 写入文件 |
|---|---|---|
| W1 | 牛顿第二定律（`senior-physics-newton-second`） | `bank/points/senior-physics-newton-second.json` |
| W2 | 电场与电势（`senior-physics-electric-field-potential`） | `bank/points/senior-physics-electric-field-potential.json` |
| W3 | 动量守恒（`senior-physics-momentum-conservation`） | `bank/points/senior-physics-momentum-conservation.json` |
| W4 | 电磁感应（`physics-electromagnetic-induction`） | `bank/points/physics-electromagnetic-induction.json` |
| W5 | 波与频率（`physics-wave-frequency`） | `bank/points/physics-wave-frequency.json` |

- **V1** 验证：牛顿第二定律（`senior-physics-newton-second`）、电场与电势（`senior-physics-electric-field-potential`）、动量守恒（`senior-physics-momentum-conservation`）
- **V2** 验证：电磁感应（`physics-electromagnetic-induction`）、波与频率（`physics-wave-frequency`）

> 写手不得验证自己写的题；验证者不得修改 `bank/`；负责人负责把验证问题转给原作者修复后再复核。

## 工作流程

1. 负责人读 `README.md`、`points/*.md`、`../../_shared/01`–`05`。
2. 先可让一个写手完成 1 个知识点作为格式样板，跑一次校验器；确认后并行其余写手。
3. 写手完成后，负责人运行校验器；把 error 发回对应写手修复，直到 0 error。
4. 派验证者独立复核；问题（题号+原因+建议）写进 `reports/verification/<pointId>.md`，负责人转给原作者修复，再请验证者复核闭环。
5. 重新运行校验器，生成 `bank/<clusterId>.json` 与 `reports/VALIDATION.md`；写 `reports/SUMMARY.md`。
6. 向用户简短汇报：覆盖数、题数、校验/验证结果、遗留问题。

## 校验命令（在本工作区目录执行）

```powershell
node ../../_shared/tools/validate-bank.mjs . --write-report --write-cluster
```

要求：**0 error**；warning 逐条解释/修复。校验器只查结构与规则；答案正确性与解析一致性由独立验证者负责。

## 输出目录

- `bank/points/<pointId>.json` — 每个知识点一个题目文件（写手产出；权威数据）。
- `bank/<clusterId>.json` — 由校验器 `--write-cluster` 生成的汇总（不要手写）。
- `reports/VALIDATION.md` — 校验器报告。
- `reports/verification/<pointId>.md` — 独立验证记录（验证者写）。
- `reports/SUMMARY.md` — 负责人交接总结；`reports/ISSUES.md` — 如有遗留问题。

## 边界（必须遵守）

- 只写本工作区；不改 `_shared/`、别的工区、`F:\Study\learnharness-android`、`F:\Study\learnharness`、`F:\Study\qingxue-work\seed-1.9.4`。
- 不要运行 Android Gradle / 构建、不要部署/发布/数据库操作、不要 Git 提交/推送。
- 不抄外部题/教材/考试题；不使用外部图片或链接；题目必须原创或充分改写。
- 内部核验后再入库；不向学习者展示草稿、自错或“这题有误”类内容。

## 共享文档

- [任务书](../../_shared/01-TASK-BRIEF.md)
- [题目规范](../../_shared/02-QUESTION-SPEC.md)
- [质量与验证](../../_shared/03-QUALITY-AND-VALIDATION.md)
- [子代理协作手册](../../_shared/04-SUBAGENT-PLAYBOOK.md)
- [默认口径与待确认事项](../../_shared/05-OPEN-DECISIONS.md)
- [只读参考索引](../../_shared/reference/README.md)
