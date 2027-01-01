# 理阶基础题库 v1 · 共享规范与只读参考

> 本目录属于 `F:\Study\qingxue-work\question-bank-v1\`，是全部 28 个工作区共用的**只读规范与参考**。  
> 所有工作区团队：**只读本目录，不要修改这里任何文件**；各工作区只写自己的目录。

## 文档阅读顺序

| 顺序 | 文件 | 作用 |
|---:|---|---|
| 1 | [01-TASK-BRIEF.md](./01-TASK-BRIEF.md) | 目标、28 个工作区拆分、默认交付、写入边界、工作流程、DoD |
| 2 | [02-QUESTION-SPEC.md](./02-QUESTION-SPEC.md) | JSON 文件结构、字段、题型、选项/答案规则、ID、公式/LaTeX 规范、示例 |
| 3 | [03-QUALITY-AND-VALIDATION.md](./03-QUALITY-AND-VALIDATION.md) | 质量红线、写手自检、独立验证协议、校验器用法、报告格式 |
| 4 | [04-SUBAGENT-PLAYBOOK.md](./04-SUBAGENT-PLAYBOOK.md) | 团队角色、写入范围、并发建议、写手/验证者提示词模板 |
| 5 | [05-OPEN-DECISIONS.md](./05-OPEN-DECISIONS.md) | 已定口径、默认值、可调整项、后续待确认事项 |
| 参考 | [reference/README.md](./reference/README.md) | 只读参考索引：知识点索引、完整内容卡、App 题目格式、源文件 |
| 启动 | [KICKOFF-PROMPT.md](./KICKOFF-PROMPT.md) | 通用启动语（每个工作区 README 也有带星系名的定制版，可直接复制） |

## 核心规则（先记住）

- 一个工作区 = 一个学段-学科 = 一个独立对话；工作区之间不共享写入文件。
- 只写当前工作区；不改 `_shared/`、别的工区、App 仓库、桌面仓库、`seed-1.9.4`。
- 默认：每知识点 3 题（2 单选 + 1 简答：01 基础单选、02 标准单选、03 标准简答），允许追加多选/挑战题；全库 128 点、基线 384 题。
- 题目必须原创或充分改写；先独立求解、自检，再经独立验证；不展示草稿/自错/“这题有误”。
- 机器可读格式是 JSON；规范、参考和报告是 Markdown。
- 不运行 Gradle、不部署、不发布、不 git 提交；题库最终由 1.9.5 开发对话统一汇总接入。

## 共享校验器

`tools/validate-bank.mjs`：在**本工作区目录**执行：

```powershell
node ../../_shared/tools/validate-bank.mjs . --write-report --write-cluster
```

校验通过（0 error）后会生成 `reports/VALIDATION.md`（如加 `--write-report`）和 `bank/<clusterId>.json`（如加 `--write-cluster`）。详见 03。

## 参考文件

- `reference/SEED-CONTENT-v3.md`：完整种子内容（128 张知识卡正文、知识点、星座名、关联簇）。
- `reference/KNOWLEDGE-POINTS-v3.md`：128 个知识点的紧凑索引（按学段/星系，含 id、标题、简介、别名、难度层级、星座名、关联点）。
- `reference/COVERAGE-TRACKER-v3.md`：全库 128 点覆盖清单（可做进度看板）。
- `reference/seed_catalog-v3.json`：内容 v3 机器可读快照（只读）。
- `reference/APP-QUESTION-FORMAT.md`：App 现有题卡协议、题型、难度口径与后续接入说明。
- `reference/SOURCE-INDEX.md`：参考来源路径与版本说明（只读）。
