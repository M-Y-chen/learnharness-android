# 验证记录 · 算法复杂度（tech-algorithm-complexity）

- 验证者：w-econ-b
- 日期：2027-01-01
- pointId：`tech-algorithm-complexity`
- 结论：通过（3/3 题 verified，无 issue）

## 独立求解摘要

先只读题干与选项（简答只读题干）独立求解，再对照 answer/reference/explanation。

- `qb-v1-tech-algorithm-complexity-01`：长度为 $n$ 的有序数组上二分查找，每次比较后区间减半，最多约 $\log_2 n$ 次折半后区间缩小到常数规模，时间复杂度为 $O(\log n)$。独立答案：B。
- `qb-v1-tech-algorithm-complexity-02`：工作量为 $f(n)=n\log_2 n$。$f(8)=8\log_2 8=8\times 3=24$；$f(64)=64\log_2 64=64\times 6=384$；倍数为 $384/24=16$。独立答案：C。
- `qb-v1-tech-algorithm-complexity-03`：（1）顺序查找最坏情况下（目标在末尾或不存在）比较 $n$ 次，时间复杂度 $O(n)$。（2）$n=1024=2^{10}$，折半序列为 $1024\rightarrow 512\rightarrow 256\rightarrow 128\rightarrow 64\rightarrow 32\rightarrow 16\rightarrow 8\rightarrow 4\rightarrow 2\rightarrow 1$，共 10 次折半；二分查找复杂度为 $O(\log n)$。（3）算法 A 的 $3n^2+20n+50$ 保留最高次项并去掉常数，为 $O(n^2)$；算法 B 的 $100n\log_2 n$ 去掉常数因子 $100$，为 $O(n\log n)$。当 $n$ 很大时 $\log_2 n$ 远小于 $n$，故 $n\log n$ 增长慢于 $n^2$，算法 B 增长更慢；大 O 记号忽略常数与低次项。独立要点与参考答案一致。

## 对照结果

- `qb-v1-tech-algorithm-complexity-01`：**verified**。独立答案 B 与 `answer` 的 B 一致。解析正确给出 $O(\log n)$，并指出 $O(n^2)$、$O(n)$（顺序查找）、$O(1)$ 均不符合二分查找的比较次数增长；三个干扰项确实错误，basic 难度匹配。
- `qb-v1-tech-algorithm-complexity-02`：**verified**。独立答案 C 与 `answer` 的 C 一致；已用脚本复算 $f(8)=24$、$f(64)=384$、$384/24=16$。解析逐项说明 A（按线性增长估计）、D（按平方增长估计）、B（不符合计算）错因，计算与答案一致；standard 难度匹配。
- `qb-v1-tech-algorithm-complexity-03`：**verified**。参考答案正确回答三问：顺序查找最坏 $n$ 次、$O(n)$；$1024$ 折半到 $1$ 为 10 次、$O(\log n)$；算法 A 为 $O(n^2)$、算法 B 为 $O(n\log n)$，$n$ 很大时 B 增长更慢。评分要点分点、可操作，等价表述（$O(\log_2 n)$、$2^{10}=1024$ 说明等）合理。已用脚本复核：折半次数 10；$n=1024$ 时 A=3,166,258、B=1,024,000，随 $n$ 增大 A/B 增大；$n$ 较小时常数项可能使 B 更大（如 $n=64$ 时 A=13,618、B=38,400），题干限定“当 $n$ 很大时”且解析已提示小规模常数影响，故结论无歧义。解析还提醒“把折半 10 次误算成 11 次”的易错点，与本问“折半次数”的限定一致；standard 难度匹配。

## 格式与规范核查

- 顶层字段：`schemaVersion=1`、`bankVersion="v1"`、`stageId="university"`、`clusterId="uni-cs"`、`pointId` 与文件名一致、`topic="算法复杂度"`（与 seed_catalog-v3 一致）、`generatedAt="2027-01-01"`。
- 题量与基线：恰好 3 题，01 为 single/basic、02 为 single/standard、03 为 short/standard；ID 为 `qb-v1-tech-algorithm-complexity-01/02/03`。
- 选择题：options 恰为 A–D、文本不重复、无组合项；answer 恰为 1 个字母，reference 为空字符串；解析以“正确答案：X。”开头且与答案一致。简答题：options、answer 为 `[]`，reference 含“参考答案”“评分要点”及等价表述。
- 公式：`$O(\log n)$`、`$n\log_2 n$`、`$3n^2+20n+50$`、`$1024=2^{10}$` 等行内公式的 `$` 成对、反斜杠转义正确；无 §、代码围栏、外部链接/图片、TODO/待补充或答案泄漏。题干自包含，难度与题型符合基线。

## 修复与复核

无 issue，未修改题目文件；首次独立验证即通过。若后续题目有修订，请通知复核。
