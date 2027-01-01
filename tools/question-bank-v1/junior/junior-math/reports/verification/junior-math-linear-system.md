# 验证记录 · 二元一次方程组（junior-math-linear-system）

- 验证者：writer-economics（独立验证者，未参与 junior-math 写作）
- 日期：2027-01-01
- 结论：通过（3/3 题 verified，无 issue）
- 验证对象：`bank/points/junior-math-linear-system.json`

## 验证方法

先只提取 3 题的 `prompt` 与 `options`（简答只读 `prompt`），完成独立求解并记录答案与关键步骤，并用 Node 脚本做代入、消元核算；在形成独立判断前未读取 `answer`、`reference`、`explanation`。之后才对照答案与解析，并检查干扰项、评分要点、难度、知识点归属和格式。

## 独立求解摘要

- `qb-v1-junior-math-linear-system-01`：独立答案 **B**。两式相加得 $3x=9$，所以 $x=3$；代入 $x-y=2$ 得 $y=1$。逐项代入检验：A 代入第一式得 $2\times1+3=5\neq7$；B 满足 $2\times3+1=7$ 且 $3-1=2$；C 满足第一式（$2\times2+3=7$），但 $2-3=-1\neq2$；D 代入第一式得 $2\times3+2=8\neq7$。只有 B 同时满足两式。
- `qb-v1-junior-math-linear-system-02`：独立答案 **C（$-1$）**。将两式相减：$(2x+y)-(x+2y)=x-y=7-8=-1$。另用消元求得 $x=2$、$y=3$，同样得 $x-y=-1$。选项 A 的 $1$ 对应反序相减的符号错误；B 的 $5$ 是 $x+y$；D 的 $-5$ 是 $x+y$ 的相反数。
- `qb-v1-junior-math-linear-system-03`：独立结果 **$x=18$，$y=22$**。设书签 $x$ 张、明信片 $y$ 张，列式 $x+y=40$、$3x+5y=164$。由 $x=40-y$ 代入得 $3(40-y)+5y=164$，即 $120+2y=164$，所以 $y=22$，$x=18$。检验：$18+22=40$，$3\times18+5\times22=54+110=164$，且张数为非负整数。Node 用消元/Cramer 法则复核，结果一致。

## 对照结果

- `qb-v1-junior-math-linear-system-01`：**verified**。`answer` 为 B，与独立解一致。解析的相加消元过程正确；对 C 只满足第一式（$2\times2+3=7$，但 $2-3=-1\neq2$）及 A、D 代入第一式分别得 $5$、$8$ 的判断均经复核属实。四选项代入检验后仅 B 成立，无第二正确项。基础难度（直接消元/代入）与“方程组的解”知识点归属匹配；题干自包含，LaTeX 的 `cases` 环境与转义正确。
- `qb-v1-junior-math-linear-system-02`：**verified**。`answer` 为 C，与独立解一致。解析给出的整体相减 $x-y=-1$ 正确，备选求解 $x=2,y=3$ 亦正确；干扰项 B（$x+y=5$）、A（$1$，反序相减）、D（$-5$）的错因说明与核算一致。综合运用消元与整体思想，standard 难度恰当；无歧义。
- `qb-v1-junior-math-linear-system-03`：**verified**。参考答案的列式、代入消元、回代与检验全部正确，最终 $x=18,y=22$ 与独立解一致。评分要点①—④覆盖“设元列式—消元—回代—检验作答”，分值合计 8 分，并接受先消 $x$ 或变量角色互换的等价处理，具有可操作性。解析中的思路与易错点（单价对应、回代、检验实际意义）与答案一致。题干条件充分、答案唯一，standard 应用题难度合适；归属二元一次方程组的实际应用，未超出知识卡范围。

## 结构与格式检查

- 顶层 `schemaVersion=1`、`bankVersion="v1"`、`stageId="junior"`、`clusterId="junior-math"`、`pointId="junior-math-linear-system"`、`topic="二元一次方程组"`、`generatedAt="2027-01-01"` 均正确。
- 3 题恰为 `01 single/basic`、`02 single/standard`、`03 short/standard`；ID 为 `qb-v1-junior-math-linear-system-01/02/03`；`source="原创"`。
- 选择题均为 A–D 四项、答案恰 1 项、`reference=""`；简答题 `options=[]`、`answer=[]`，`reference` 同时含“参考答案：”与“评分要点：”。
- 未出现 `§`、`lh-question`、`TODO`/`待补充`/占位词、图片或外部链接、组合选项；`$` 定界符成对、LaTeX 命令与花括号平衡。
- 只读运行共享校验器：本工作区 PASS、0 error、0 warning；单选答案分布 A 2 / B 2 / C 2 / D 2。

## 修复与复核

无需修复。3 题全部 verified，未发现答案错误、多解、歧义、超纲、解析不一致或格式问题；本记录未修改 `bank/points/` 或其他文件。
