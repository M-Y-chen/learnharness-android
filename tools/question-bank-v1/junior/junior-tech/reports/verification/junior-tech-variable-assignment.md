# 验证记录 · 变量与赋值（junior-tech-variable-assignment）

- 验证者：writer-biology（独立验证者，未参与 junior-tech 写作）
- 日期：2027-01-01
- 所验证 pointId：`junior-tech-variable-assignment`
- 结论：**通过**（3/3 题 verified，未发现 issue）

## 独立求解摘要

先只读题干与选项/设问，在查看 `answer`、`reference`、`explanation` 之前独立作答并记录依据：

- `qb-v1-junior-tech-variable-assignment-01`：独立答案 **A**。`score = 0` 是赋值语句，把等号右边的数值 0 存入（赋给）变量 `score`；它不表示数学上的相等判断（判断相等用 `==`），也不会清空变量或使变量永远等于 0。赋值后 `score` 的值就是 0，可在后续语句中改变。
- `qb-v1-junior-tech-variable-assignment-02`：独立答案 **C**（`a = 12`，`b = 6`）。逐步推导：`a = 4` 后 a 为 4；`b = a + 2` 得 4 + 2 = 6，b 为 6；`a = b * 2` 得 6 × 2 = 12，a 为 12（b 仍为 6）；`b = a - b` 得 12 − 6 = 6，b 为 6。最终 a = 12、b = 6。
- `qb-v1-junior-tech-variable-assignment-03`：独立结果 **`score = 15`，`bonus = 30`**。逐步：`score = 10` → score 为 10；`score = score + 5` → 取出 10，算 10 + 5 = 15，存回 score；`bonus = score * 2` → 取出 score 当前值 15，算 15 × 2 = 30，存入 bonus（score 仍为 15）；`score = bonus - score` → 取出 bonus 当前值 30 与 score 当前值 15，算 30 − 15 = 15，存回 score（bonus 仍为 30）。“取出—计算—存回”即每句先读取变量当前值算出右边，再把结果存入左边变量，右边用到的总是当时最新的值。

**实际执行核对**：使用 Python 3.13 直接执行题干中的原始赋值语句（仅在之后追加 `print` 输出），得到 `a = 12 | b = 6` 与 `score = 15 | bonus = 30`；另用 Node 执行等价语句复核，结果相同（`a=12 b=6`；`score=15 bonus=30`）。`score = 0` 执行后 `score` 为 0（且 `score == 0` 为真），说明赋值是“存入”而非“清空/恒等”。

## 对照结果

- `qb-v1-junior-tech-variable-assignment-01`：**verified**。`answer` 为 A，与独立答案一致。A 正确描述赋值；B 描述的是相等判断（`==`）；C 错在变量中存入的是数值 0，并非不再存放数据；D 错在赋值不表示“永远相等”，变量值运行中可以改变。解析以“正确答案：A。”开头，对 B、C、D 的错因逐一说明，与知识卡“等号表示‘存入’，不是数学上的‘相等’；变量值可在运行中改变”一致。难度为基础直接回忆，归属 `junior-tech-variable-assignment`。
- `qb-v1-junior-tech-variable-assignment-02`：**verified**。`answer` 为 C，与独立推导及 Python、Node 实际执行结果一致（a = 12、b = 6）。逐项核对干扰项：A（a = 12，b = 0）来自误把第三句后 b 也当作 12，再用 12 − 12 = 0；B（a = 12，b = 12）来自误把 `b = a - b` 当作把 a 直接赋给 b；D（a = 6，b = 0）来自第三句漏掉乘 2 后把 a 当作 6，再算 6 − 6 = 0，均确实错误。解析逐步演算与选项错因分析一致，无计算或表述错误。难度为标准（按执行顺序追踪两次变量更新，且 `b = a - b` 同时读取两者当前值），归属正确。
- `qb-v1-junior-tech-variable-assignment-03`：**verified**。`reference` 给出的 `score = 15`、`bonus = 30` 与独立推导及实际执行结果一致；四步过程完整，特别说明第 3 句只给 bonus 赋值、score 仍为 15，第 4 句使用更新后的 bonus = 30 与当前 score = 15，且只把结果存回 score。评分要点满分 4 分，分别对应最终值、第 2 句取旧值计算并存回、第 3 句只改 bonus、第 4 句使用更新后的两个值；明确“等价表述同样给分”“只写结果无过程只给 1 分”，可操作。解析指出把 `bonus = score * 2` 误当作会改 score（从而算成 30 − 30 = 0）及把赋值当数学等式等常见错误，与参考答案一致。难度为标准，仅涉及知识卡中的顺序赋值与“取出—计算—存回”，无超纲。
- **格式与归属检查**：顶层 `schemaVersion=1`、`bankVersion="v1"`、`stageId="junior"`、`clusterId="junior-tech"`、`pointId="junior-tech-variable-assignment"`、`topic="变量与赋值"`、`generatedAt="2027-01-01"` 与目录及种子目录一致；3 题 ID 为 `qb-v1-junior-tech-variable-assignment-01/02/03`，题型/难度依次为 single/basic、single/standard、short/standard；单选题 4 个选项 A–D、答案 1 项、`reference=""`，简答题 `options=[]`、`answer=[]`、`reference` 非空；`source` 均为“原创”，`tags` 为非空字符串数组；代码片段仅使用行内反引号，无围栏代码块、无 `§`、`lh-question`、占位符、组合项或未闭合 `$`；本点两题单选答案为 A、C，不相同。

## 修复与复核

无需修复。本点 3 题全部 verified，计算过程已用 Python 与 Node 实际执行复核；建议负责人运行结构校验器复核本工作区整体结构，并按统一流程汇总。
