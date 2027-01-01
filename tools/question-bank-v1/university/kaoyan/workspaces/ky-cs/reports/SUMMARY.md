# 大学-考研-计算机学科专业基础（408）（`ky-cs`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 计算机学科专业基础（408）
- 专业工作区类型：专业课；对应考研科目 / 代码：408
- 知识点覆盖：**5/5**；题目数：**20**（single 10 / multi 5 / short 5；basic 0 / standard 5 / challenge 15）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-cs.json](../bank/ky-cs.json) 由校验器生成）
- 独立验证：**5/5 点、20/20 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 2 / B 3 / C 3 / D 2；多选答案组合：AB×1、AC×1、ABD×1、BC×1、BCD×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向计算机考研 408 统考，覆盖数据结构、计算机组成原理、操作系统、计算机网络四门科目，题目对标考研单选题与综合应用题，强调手工推算、复杂度分析与系统综合。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 数据结构：线性结构、树与查找 | `ky-cs-data-structures-linear` | 4 | kw-cs | kw-math | 4/4 verified |
| 2 | 数据结构：图、排序与算法分析 | `ky-cs-data-structures-graph-sort` | 4 | kw-cs | kw-math | 4/4 verified |
| 3 | 计算机组成原理 | `ky-cs-computer-organization` | 4 | kw-cs | kw-math | 4/4 verified |
| 4 | 操作系统 | `ky-cs-operating-systems` | 4 | kw-cs | kw-math | 4/4 verified |
| 5 | 计算机网络 | `ky-cs-computer-networks` | 4 | kw-cs | kw-math | 4/4 verified |

## 验证与修订

无阻断 issue。验证者提出 2 条非阻断解析文字建议，原作者已采纳并复核关闭：线性 03 的 WPL 易错点表述、计组 03 的 Cache 位宽易错点表述。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 5 个 JSON，对应上表 5 个 pointId
- 工作区汇总：`bank/ky-cs.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（5 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
