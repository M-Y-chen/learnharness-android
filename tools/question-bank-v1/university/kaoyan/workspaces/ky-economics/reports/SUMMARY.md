# 大学-考研-经济学（微观经济学与宏观经济学）（`ky-economics`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 经济学（微观经济学与宏观经济学）
- 专业工作区类型：专业课；对应考研科目 / 代码：各校自命题（常见 801/802/803 等）；396 经济类综合能力（部分专硕）
- 知识点覆盖：**5/5**；题目数：**20**（single 10 / multi 5 / short 5；basic 0 / standard 5 / challenge 15）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-economics.json](../bank/ky-economics.json) 由校验器生成）
- 独立验证：**5/5 点、20/20 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 3 / B 3 / C 2 / D 2；多选答案组合：ABC×1、AC×1、ACD×1、BCD×1、ABD×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向经济学学硕与部分经济类专硕的专业课复习，覆盖微观经济学与宏观经济学的核心理论、图形分析、计算与政策评价；不针对单一院校自命题风格。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 微观经济学：需求、供给与消费者行为 | `ky-economics-micro-demand-consumer` | 4 | kw-economics | kw-cs | 4/4 verified |
| 2 | 微观经济学：生产、成本与市场结构 | `ky-economics-micro-production-market` | 4 | kw-economics | kw-cs | 4/4 verified |
| 3 | 微观经济学：一般均衡、福利与市场失灵 | `ky-economics-micro-welfare-failure` | 4 | kw-economics | kw-cs | 4/4 verified |
| 4 | 宏观经济学：国民收入核算与 IS-LM | `ky-economics-macro-is-lm` | 4 | kw-economics | kw-cs | 4/4 verified |
| 5 | 宏观经济学：AD-AS、失业通胀、增长与开放经济 | `ky-economics-macro-growth-open` | 4 | kw-economics | kw-cs | 4/4 verified |

## 验证与修订

无 issue。验证者对限价、从量税、希克斯分解、古诺/价格歧视、基尼/庇古税、IS-LM、奥肯定律、UIP、索洛等全部复算通过。保留 3 条非阻塞建议（生产 03 补充 P>90 分支检验；IS-LM 03、福利 03 的评分点与题干小问对应），未改动题库。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 5 个 JSON，对应上表 5 个 pointId
- 工作区汇总：`bank/ky-economics.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（5 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
