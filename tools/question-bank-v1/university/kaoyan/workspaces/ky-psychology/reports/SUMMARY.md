# 大学-考研-心理学专业基础（312）（`ky-psychology`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 心理学专业基础（312）
- 专业工作区类型：专业课；对应考研科目 / 代码：312
- 知识点覆盖：**4/4**；题目数：**16**（single 8 / multi 4 / short 4；basic 0 / standard 4 / challenge 12）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-psychology.json](../bank/ky-psychology.json) 由校验器生成）
- 独立验证：**4/4 点、16/16 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 2 / B 2 / C 2 / D 2；多选答案组合：BCD×1、ABD×1、AC×1、BC×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向心理学考研 312 专业基础综合，覆盖心理学导论（含社会心理学基础）、发展与教育心理学、实验心理学、心理统计与测量；强调理论辨析、实验设计与统计推断。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 心理学导论（含社会心理学基础） | `ky-psychology-intro` | 4 | kw-psychology | kw-law | 4/4 verified |
| 2 | 发展与教育心理学 | `ky-psychology-development-education` | 4 | kw-psychology | kw-law | 4/4 verified |
| 3 | 实验心理学 | `ky-psychology-experimental` | 4 | kw-psychology | kw-law | 4/4 verified |
| 4 | 心理统计与测量 | `ky-psychology-stat-measurement` | 4 | kw-psychology | kw-law | 4/4 verified |

## 验证与修订

无 issue。验证者重点复核 intro-02 自我服务偏差与行动者—观察者偏差、实验 03 的 2×2 混合设计与测验时间口径，均维持原题；卡方、t 检验、Cohen's d、95%CI 等 Node 复算一致。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 4 个 JSON，对应上表 4 个 pointId
- 工作区汇总：`bank/ky-psychology.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（4 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
