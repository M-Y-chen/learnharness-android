# 参考来源与只读索引

> 题库 v1 基于「理阶种子内容 v3」（2027-01-01）。本目录下的参考文件是当时快照，供内容制作只读使用；不要在本次题库任务中修改它们。

## 本目录中的参考副本

| 文件 | 说明 | 来源 |
|---|---|---|
| `SEED-CONTENT-v3.md` | 完整内容审阅文档（158,834 字节；96 张新增卡原文 + 32 张经典卡归属、39 星座主题名、关联簇） | 复制自 `F:\Study\learnharness-android\docs\SEED_CONTENT_1.9.4.md`（内容 v3） |
| `seed_catalog-v3.json` | 内容 v3 机器可读快照（4 学段 / 28 星系 / 128 点 / 128 卡；version=3） | 复制自 `F:\Study\learnharness-android\tools\seed-catalog\seed_catalog.json` |
| `KNOWLEDGE-POINTS-v3.md` | 由上述快照生成的 128 点索引 | 本任务生成（2027-01-01） |
| `COVERAGE-TRACKER-v3.md` | 由上述快照生成的覆盖清单/看板 | 本任务生成（2027-01-01） |
| `APP-QUESTION-FORMAT.md` | App 题卡协议/模型/难度口径摘要 | 依据 App 仓库现有代码与文档整理 |

## 只读原始来源（不要修改）

- 内容 v3 快照：
  - `F:\Study\learnharness-android\tools\seed-catalog\seed_catalog.json`
  - `F:\Study\learnharness-android\app\src\main\assets\seed\seed_catalog.json`
  - `F:\Study\qingxue-work\seed-1.9.4\seed_catalog.json`
  - `F:\Study\qingxue-work\seed-1.9.4\stage-{junior,senior,university,vocational}.json`（内容源文件）
- 内容审阅文档：
  - `F:\Study\learnharness-android\docs\SEED_CONTENT_1.9.4.md`（内容 v3，文件名沿用 1.9.4）
- App 题卡代码（只读参考，不要改）：
  - `F:\Study\learnharness-android\app\src\main\java\com\mychen\learnharness\domain\prompt\Prompts.kt`
  - `F:\Study\learnharness-android\app\src\main\java\com\mychen\learnharness\domain\protocol\ProtocolValidators.kt`
  - `F:\Study\learnharness-android\app\src\main\java\com\mychen\learnharness\data\model\Models.kt`
  - `F:\Study\learnharness-android\app\src\main\java\com\mychen\learnharness\review\ReviewModels.kt`
- 当前 1.9.5 开发中（不属于本任务，不要动）：
  - `F:\Study\learnharness-android`（App 仓库，含 1.9.5 未提交改动）
  - `F:\Study\learnharness`（桌面/后端仓库，含 Pro 语音服务端改动）
  - `F:\Study\qingxue-work\seed-1.9.4`（内容制作目录）

## 版本与统计（内容 v3）

- 版本：3；发布日期：2027-01-01。
- 学段 4：junior（初中）、senior（高中）、university（大学）、vocational（职业教育）。
- 星系 28；知识点 128；知识卡 128（96 新增 + 32 经典）；种子推荐卡 56 / 基础卡 72。
- 关联边 62（21 个两点簇 + 18 个三点簇 + 32 孤立点）；星座主题名 39（96 点带名，孤立点不带名）。
- 难度层级（内容点 level，不是题目难度）：`basic` 基础 87 点、`advanced` 进阶 41 点；每个星系 2 个推荐点（共 56）。

## 只读约定

- 本目录及 `_shared/` 下所有文件均**只读**；工作区团队不要修改 `points/`、`_shared/reference/`、`_shared/tools/`。
- 若发现参考内容与 App 源文件不一致：本任务以本目录快照 `/seed_catalog-v3.json` 为准，并把发现记录到 `reports/ISSUES.md`；不要自行改参考。
- 若后续内容升级到 v4，应由 1.9.5 开发对话统一更新本目录并通知各工作区；工作区不要自行同步/升级。
