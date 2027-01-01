# 大学-考研-电子信息（信号、电路与通信）（`ky-ee`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 电子信息（信号、电路与通信）
- 专业工作区类型：专业课；对应考研科目 / 代码：0854 电子信息专业课（各校自命题）
- 知识点覆盖：**4/4**；题目数：**16**（single 8 / multi 4 / short 4；basic 0 / standard 4 / challenge 12）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-ee.json](../bank/ky-ee.json) 由校验器生成）
- 独立验证：**4/4 点、16/16 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 2 / B 2 / C 2 / D 2；多选答案组合：BD×1、BCD×1、ACD×1、ABC×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向电子信息/通信/电子科学与技术相关考研专业课，覆盖信号与系统、数字电路、模拟电子技术、通信原理四门常见核心课程；具体考试科目因院校而异，本工作区取共同核心。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 信号与系统 | `ky-ee-signals-systems` | 4 | kw-english | kw-medicine | 4/4 verified |
| 2 | 数字电路与数字系统 | `ky-ee-digital-circuits` | 4 | kw-english | kw-medicine | 4/4 verified |
| 3 | 模拟电子技术 | `ky-ee-analog-circuits` | 4 | kw-english | kw-medicine | 4/4 verified |
| 4 | 通信原理与综合应用 | `ky-ee-communication` | 4 | kw-english | kw-medicine | 4/4 verified |

## 验证与修订

发现 2 处解析文字 issue 并已闭环：数字 02 的 D 项不符处由 AB=11 改为 AB=10；模拟 03 的常见错误“Q 点上移”改为“Q 点下移（向截止区移动）”；并顺手修正数字 01 的补码说明。验证者复核通过，4/4 verified。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 4 个 JSON，对应上表 4 个 pointId
- 工作区汇总：`bank/ky-ee.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（4 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
