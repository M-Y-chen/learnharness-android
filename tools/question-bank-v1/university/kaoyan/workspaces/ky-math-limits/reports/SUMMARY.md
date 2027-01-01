# 大学-考研-考研数学·极限专项强化（`ky-math-limits`）题库 v1 交接总结

- 学段 / 方向：大学 / 考研 / 考研数学·极限专项强化
- 专业工作区类型：专项强化；对应考研科目 / 代码：301；302；303
- 知识点覆盖：**9/9**；题目数：**36**（single 18 / multi 9 / short 9；basic 0 / standard 9 / challenge 27）
- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/ky-math-limits.json](../bank/ky-math-limits.json) 由校验器生成）
- 独立验证：**9/9 点、36/36 题 verified**；最终阻断性 issue 0；全部 issue 已闭环
- 单选答案字母分布：A 5 / B 5 / C 4 / D 4；多选答案组合：CD×1、AD×1、BCD×2、ABD×1、AB×1、BC×1、ACD×1、AC×1
- 未解决问题：无
- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目

## 工作区定位

面向考研数学一/二/三的极限与连续专题强化：在 ky-math 基础上，按极限的概念与性质、无穷小与无穷大及其比较、极限计算、未定式、积分型极限、数列极限、连续与间断、存在性证明、闭区间上连续函数的性质九个子专题集中训练；题目定位为考研强化至综合，适合专项突破与查漏补缺。

## 知识点与验证

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---:|---|---|---:|---|---|---|
| 1 | 极限计算：等价无穷小、有理化与因式分解 | `ky-math-limits-elementary` | 4 | kw-math | kw-english | 4/4 verified |
| 2 | 未定式：洛必达法则与泰勒展开 | `ky-math-limits-indeterminate` | 4 | kw-math | kw-english | 4/4 verified |
| 3 | 变限积分、定积分定义与积分型极限 | `ky-math-limits-integral` | 4 | kw-math | kw-english | 4/4 verified |
| 4 | 数列极限：夹逼、单调有界与递推 | `ky-math-limits-sequence` | 4 | kw-psychology | kw-cs | 4/4 verified |
| 5 | 连续、间断点与参数讨论 | `ky-math-limits-continuity` | 4 | kw-psychology | kw-cs | 4/4 verified |
| 6 | 极限存在性证明与综合应用 | `ky-math-limits-existence` | 4 | kw-psychology | kw-cs | 4/4 verified |
| 7 | 极限的概念与性质 | `ky-math-limits-concept-properties` | 4 | kw-math | kw-cs | 4/4 verified |
| 8 | 无穷小与无穷大及其比较 | `ky-math-limits-infinitesimal` | 4 | kw-math | kw-cs | 4/4 verified |
| 9 | 闭区间上连续函数的性质 | `ky-math-limits-closed-interval` | 4 | kw-psychology | kw-english | 4/4 verified |

## 验证与修订

发现 2 处解析/评分口径 issue 并均已闭环：①未定式 02 的 D 项 −2/3 错因归因改为“$x^4$ 项系数计算错误（如把 $\cos(2x)$ 或 $e^{-2x^2}$ 的 $x^4$ 项系数误算为 4/3）”；②概念与性质 03 的 ε 取值评分范围收紧为 $0<\varepsilon\le A/2$（等价表述 $0<k\le 1/2$），避免把只能推出局部为正的取值误判为能证明 $f(x)>A/2$。验证者复核通过，4/4 verified。其余 7 点无 issue；数列、连续、存在性、闭区间连续函数性质及极限计算/积分型极限均经 Node 采样或符号复算。

独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 9 个 JSON，对应上表 9 个 pointId
- 工作区汇总：`bank/ky-math-limits.json`（校验器生成）
- 范围卡与工作区说明：`points/*.md`、`README.md`
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（9 份）：`reports/verification/`
- 交接总结：`reports/SUMMARY.md`（本文件）

## 边界

- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。
- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。
