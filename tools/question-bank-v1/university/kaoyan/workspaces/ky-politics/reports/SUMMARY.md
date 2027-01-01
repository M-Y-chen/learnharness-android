# 大学-考研-考研政治（101 思想政治理论）（`ky-politics`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 考研政治（101 思想政治理论）
- 专业工作区类型：公共课；对应考研科目 / 代码：101
- 知识点覆盖：**4/4**；题目数：**16**（single 8 / multi 4 / short 4；basic 0 / standard 4 / challenge 12）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-politics.json](../bank/ky-politics.json) 由校验器生成）
- 独立验证：**4/4 点、16/16 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 2 / B 2 / C 2 / D 2；多选答案组合：BC×1、ABD×1、BCD×1、ACD×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向考研思想政治理论（101），覆盖马克思主义基本原理、毛泽东思想和中国特色社会主义理论体系、中国近现代史纲要、思想道德与法治、当代世界经济与政治。以稳定的基本理论、基本判断与材料分析为主，避免押题式时政与未核实表述。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 马克思主义基本原理 | `ky-politics-marxism` | 4 | kw-politics | kw-english | 4/4 verified |
| 2 | 毛泽东思想和中国特色社会主义理论体系 | `ky-politics-mao-socialism` | 4 | kw-politics | kw-english | 4/4 verified |
| 3 | 中国近现代史纲要 | `ky-politics-history` | 4 | kw-politics | kw-english | 4/4 verified |
| 4 | 思想道德与法治、当代世界经济与政治 | `ky-politics-morality-contemporary` | 4 | kw-politics | kw-english | 4/4 verified |

## 验证与修订

无阻断 issue。验证者提出 2 条非阻塞建议，原作者已采纳并复核关闭：①历史 03 的“正确的革命道路”改为“正确的前进方向”（3 处）；②马原 03 等价表述补充“以矛盾特殊性/具体问题具体分析为核心”的给分说明。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 4 个 JSON，对应上表 4 个 pointId
- 工作区汇总：`bank/ky-politics.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（4 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
