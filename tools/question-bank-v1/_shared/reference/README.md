# 只读参考资料索引

> 本目录包含内容 v3 的参考快照，供所有工作区共用。**只读，请勿修改**；如发现参考与源文件不一致，以本目录快照为避免冲突的当前基线，并在报告中注明。

| 文件 | 内容 | 主要用途 |
|---|---|---|
| [KNOWLEDGE-POINTS-v3.md](./KNOWLEDGE-POINTS-v3.md) | 128 个知识点按学段/星系索引：id、标题、简介、别名、内容层级、推荐卡、星座主题名、关联点 | 快速确认知识点范围；写手/验证者核对 `pointId`、`topic` 与出题边界 |
| [COVERAGE-TRACKER-v3.md](./COVERAGE-TRACKER-v3.md) | 全库 128 点覆盖清单/看板（含建议写手与状态列） | 进度跟踪；确认没有漏点；各工作区可据此对照 |
| [SEED-CONTENT-v3.md](./SEED-CONTENT-v3.md) | 内容 v3 的完整审阅文档：96 张新增卡原文 + 32 张经典卡归属、星座主题名、关联簇等 | 深入阅读某知识点的完整知识卡内容 |
| [seed_catalog-v3.json](./seed_catalog-v3.json) | 内容 v3 的完整机器可读快照（4 学段/28 星系/128 点卡，含 `constellationName`、`relatedPointIds`） | 程序/脚本校验、后续合并、精确字段核对 |
| [APP-QUESTION-FORMAT.md](./APP-QUESTION-FORMAT.md) | App 现有 `lh-question` 题卡结构、`LearningQuestion` 字段、题型/难度口径、校验规则与用途 | 让题库格式与 App 将来接入兼容；理解“为什么做题库” |
| [SOURCE-INDEX.md](./SOURCE-INDEX.md) | 只读源文件与副本关系、版本信息、哪些路径不要改 | 追溯参考来源 |

## 本工作区还需读

每个工作区自己的 `points/<pointId>.md` 已包含该知识点的：
- 基本信息（pointId、学段/星系、内容层级、是否推荐卡、星座名、别名、关联点、cardId）；
- 一句话简介；
- **知识卡正文**（只读参考）；
- 出题范围与输出路径提示。

> 推荐写手以本工作区 `points/<pointId>.md` 为主，必要时对照 `SEED-CONTENT-v3.md` / `seed_catalog-v3.json`；不要引入知识卡之外的无关知识。
