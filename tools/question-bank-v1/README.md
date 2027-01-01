# 理阶基础题库 v1 · 多工作区总览

> 独立于 App/桌面代码仓库的**内容制作工作区**。题库 v1 不属于 1.9.5-preview；由多个独立对话并行制作，1.9.5 开发对话最后统一汇总、接入。
> 基线：种子内容 v3（4 学段 / 28 星系 / 128 个知识点）；默认每点 3 题（2 单选 + 1 简答），基线合计 384 题。

## 怎么开新对话

1. 在 DeepSeek Harness 新开一个对话，**工作目录设为某个工作区**，例如 `F:\Study\qingxue-work\question-bank-v1\junior\junior-math`。
2. 打开该工作区的 `README.md`，复制其中的 **「启动语（新对话负责人直接复制）」** 粘贴到新对话；或粘贴根目录 `_shared/KICKOFF-PROMPT.md` 的通用版（两种都会让负责人读当前工作区 README 并按文档执行）。
3. 不同学段-学科各开一个对话（最多 28 个并行）；每个对话只写自己的工作区，互不冲突。
4. 完成后把各工作区 `reports/SUMMARY.md` 交给当前 1.9.5 开发对话；由它统一收集、复核、合并为题库 v1，并决定后续 App 接入。

> **集中复制入口**：28 个工作区的预填启动语已汇总在 [OPEN-CONVERSATIONS.md](OPEN-CONVERSATIONS.md)（每个都含绝对路径，可直接复制）。_shared/ 与所有参考文件只读；不要在本根目录或 _shared/ 写入题目。

## 目录结构

```text
question-bank-v1/
  README.md                         # 本文件：总览/开对话方式
  KICKOFF-PROMPT.md                 # 通用启动语（工作区 README 另有带星系名的定制版）
  _shared/
    README.md                       # 共享规范索引
    01-TASK-BRIEF.md / 02-QUESTION-SPEC.md / 03-QUALITY-AND-VALIDATION.md
    04-SUBAGENT-PLAYBOOK.md / 05-OPEN-DECISIONS.md / KICKOFF-PROMPT.md
    reference/                      # 只读参考：内容 v3、知识点索引、覆盖清单、App 题目格式
    tools/validate-bank.mjs         # 共享结构校验器 / 汇总生成器
  <stage>/<cluster>/                # 28 个工作区（见下表）
    README.md                       # 本工作区启动语、范围、知识点、分工、流程
    points/<pointId>.md             # 逐知识点只读参考（含知识卡正文）
    bank/points/<pointId>.json      # 输出：每点一个题目文件
    bank/<clusterId>.json           # 输出：汇总（校验器生成）
    reports/                        # VALIDATION.md / verification/*.md / SUMMARY.md
```

## 28 个工作区

| 学段 | 星系 / 学科 | 工作区目录 | 知识点 | 基线题 | 启动（打开工作区 README） |
|---|---|---|---:|---:|---|
| 初中 | 数学 | `junior/junior-math` | 4 | 12 | [README](junior/junior-math/README.md) |
| 初中 | 物理 | `junior/junior-physics` | 5 | 15 | [README](junior/junior-physics/README.md) |
| 初中 | 生物 | `junior/junior-biology` | 5 | 15 | [README](junior/junior-biology/README.md) |
| 初中 | 化学 | `junior/junior-chemistry` | 5 | 15 | [README](junior/junior-chemistry/README.md) |
| 初中 | 天文与地球 | `junior/junior-earth` | 7 | 21 | [README](junior/junior-earth/README.md) |
| 初中 | 经济与决策 | `junior/junior-economics` | 3 | 9 | [README](junior/junior-economics/README.md) |
| 初中 | 学习与心理 | `junior/junior-learning` | 3 | 9 | [README](junior/junior-learning/README.md) |
| 初中 | 计算机与逻辑 | `junior/junior-tech` | 3 | 9 | [README](junior/junior-tech/README.md) |
| 高中 | 数学 | `senior/senior-math` | 4 | 12 | [README](senior/senior-math/README.md) |
| 高中 | 物理 | `senior/senior-physics` | 5 | 15 | [README](senior/senior-physics/README.md) |
| 高中 | 生物 | `senior/senior-biology` | 5 | 15 | [README](senior/senior-biology/README.md) |
| 高中 | 化学 | `senior/senior-chemistry` | 5 | 15 | [README](senior/senior-chemistry/README.md) |
| 高中 | 天文与地球 | `senior/senior-earth` | 3 | 9 | [README](senior/senior-earth/README.md) |
| 高中 | 经济与决策 | `senior/senior-economics` | 3 | 9 | [README](senior/senior-economics/README.md) |
| 高中 | 学习与心理 | `senior/senior-learning` | 6 | 18 | [README](senior/senior-learning/README.md) |
| 高中 | 计算机与逻辑 | `senior/senior-tech` | 5 | 15 | [README](senior/senior-tech/README.md) |
| 大学 | 数学与统计 | `university/uni-math` | 6 | 18 | [README](university/uni-math/README.md) |
| 大学 | 物理与工程 | `university/uni-physics` | 4 | 12 | [README](university/uni-physics/README.md) |
| 大学 | 生命科学 | `university/uni-biology` | 4 | 12 | [README](university/uni-biology/README.md) |
| 大学 | 经济与管理 | `university/uni-economics` | 8 | 24 | [README](university/uni-economics/README.md) |
| 大学 | 计算机科学 | `university/uni-cs` | 5 | 15 | [README](university/uni-cs/README.md) |
| 大学 | 心理学 | `university/uni-psychology` | 5 | 15 | [README](university/uni-psychology/README.md) |
| 职业教育 | 信息技术 | `vocational/voc-it` | 5 | 15 | [README](vocational/voc-it/README.md) |
| 职业教育 | 电子电气 | `vocational/voc-electrical` | 4 | 12 | [README](vocational/voc-electrical/README.md) |
| 职业教育 | 机械制造 | `vocational/voc-mechanical` | 4 | 12 | [README](vocational/voc-mechanical/README.md) |
| 职业教育 | 财经商贸 | `vocational/voc-business` | 4 | 12 | [README](vocational/voc-business/README.md) |
| 职业教育 | 健康护理 | `vocational/voc-health` | 4 | 12 | [README](vocational/voc-health/README.md) |
| 职业教育 | 旅游服务 | `vocational/voc-tourism` | 4 | 12 | [README](vocational/voc-tourism/README.md) |

## 共享文档

- [任务书](_shared/01-TASK-BRIEF.md) · [题目规范](_shared/02-QUESTION-SPEC.md) · [质量与验证](_shared/03-QUALITY-AND-VALIDATION.md) · [子代理协作手册](_shared/04-SUBAGENT-PLAYBOOK.md) · [默认口径](_shared/05-OPEN-DECISIONS.md)
- [知识点索引](_shared/reference/KNOWLEDGE-POINTS-v3.md) · [覆盖清单](_shared/reference/COVERAGE-TRACKER-v3.md) · [完整内容卡](_shared/reference/SEED-CONTENT-v3.md) · [App 题目格式](_shared/reference/APP-QUESTION-FORMAT.md)
- 通用启动语：[KICKOFF-PROMPT.md](KICKOFF-PROMPT.md)

## 隔离与汇总

- 28 个工作区是 28 个独立写入边界（独立子仓/工作区），彼此不共享文件；不需要 Git 也不会互相覆盖。
- 不要在当前 1.9.5 开发工作树里做题库内容；本树与 `F:\Study\learnharness-android`、`F:\Study\learnharness`、`F:\Study\qingxue-work\seed-1.9.4` 完全分离。
- 每个工作区完成后把 `reports/SUMMARY.md`、`reports/VALIDATION.md` 和 `bank/` 留给用户/1.9.5 开发对话；统一汇总时由当前开发对话读取本树全部 28 个工作区的 `bank/points/*.json`。

## 默认口径速记

- 每知识点 3 道基线题：`01 single/basic`、`02 single/standard`、`03 short/standard`；可追加多选/挑战题。
- 每点一个 JSON；每星系一个汇编；每点一份独立验证记录。
- 题目原创或充分改写；答案唯一/正确；解析一致；先内部求解自检，再由独立验证者复核，最后结构校验 0 error。
- 不向学习者展示草稿/自错/“这题有误”；题库只收经过核验的最终内容。
