# 大学-考研-临床医学综合能力（306 西医）（`ky-medicine`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 临床医学综合能力（306 西医）
- 专业工作区类型：专业课；对应考研科目 / 代码：306
- 知识点覆盖：**5/5**；题目数：**20**（single 10 / multi 5 / short 5；basic 0 / standard 5 / challenge 15）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-medicine.json](../bank/ky-medicine.json) 由校验器生成）
- 独立验证：**5/5 点、20/20 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 3 / B 3 / C 2 / D 2；多选答案组合：BC×1、AC×1、ABD×1、ACD×1、BCD×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向临床医学综合能力（西医，306），覆盖生理学、生物化学、病理学、内科学（含诊断学）、外科学（含骨科学）与临床医学人文精神；以基础医学和临床医学核心知识为主，不考具体药物剂量与器械操作细节。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 生理学 | `ky-medicine-physiology` | 4 | kw-medicine | kw-economics | 4/4 verified |
| 2 | 生物化学 | `ky-medicine-biochemistry` | 4 | kw-medicine | kw-economics | 4/4 verified |
| 3 | 病理学 | `ky-medicine-pathology` | 4 | kw-medicine | kw-economics | 4/4 verified |
| 4 | 内科学（含诊断学基础） | `ky-medicine-internal` | 4 | kw-medicine | kw-economics | 4/4 verified |
| 5 | 外科学（含骨科学）与临床医学人文精神 | `ky-medicine-surgery-humanities` | 4 | kw-medicine | kw-economics | 4/4 verified |

## 验证与修订

无阻断 issue。验证者对肺泡通气量、慢性呼吸性酸中毒代偿、肾病综合征、缺铁性贫血铁代谢、休克分期、创伤急救与知情同意、血栓与肺栓塞等逐项复核。1 条非阻断文字建议（内科 02“尚未完全正常”措辞）未修改。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 5 个 JSON，对应上表 5 个 pointId
- 工作区汇总：`bank/ky-medicine.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（5 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
