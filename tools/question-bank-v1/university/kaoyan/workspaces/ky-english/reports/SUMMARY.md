# 大学-考研-考研英语（英语一/英语二）（`ky-english`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 考研英语（英语一/英语二）
- 专业工作区类型：公共课；对应考研科目 / 代码：201；204
- 知识点覆盖：**4/4**；题目数：**16**（single 8 / multi 4 / short 4；basic 0 / standard 4 / challenge 12）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-english.json](../bank/ky-english.json) 由校验器生成）
- 独立验证：**4/4 点、16/16 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 2 / B 2 / C 2 / D 2；多选答案组合：ACD×1、BC×1、AB×1、BCD×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向考研英语一、英语二的公共课复习，覆盖词汇与长难句、阅读理解、英译汉、写作；阅读与翻译材料全部原创，解析与评分要点使用中文，英语题目允许英文题干与选项。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 词汇、长难句与语法 | `ky-english-vocabulary-grammar` | 4 | kw-english | kw-medicine | 4/4 verified |
| 2 | 阅读理解与语篇逻辑 | `ky-english-reading` | 4 | kw-english | kw-medicine | 4/4 verified |
| 3 | 翻译（英译汉） | `ky-english-translation` | 4 | kw-english | kw-medicine | 4/4 verified |
| 4 | 写作（应用文与短文） | `ky-english-writing` | 4 | kw-english | kw-medicine | 4/4 verified |

## 验证与修订

无 issue、无返修。验证者核对英文原创性、语法、七选五唯一性、翻译评分与写作评分；2 条非阻塞措辞建议（R-02、R-04）已记录，未修改题目。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 4 个 JSON，对应上表 4 个 pointId
- 工作区汇总：`bank/ky-english.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（4 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
