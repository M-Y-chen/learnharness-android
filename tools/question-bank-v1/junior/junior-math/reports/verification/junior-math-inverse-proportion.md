# 验证记录 · 反比例函数（junior-math-inverse-proportion）

- 验证者：writer-economics（独立验证者，未参与 junior-math 写作）
- 日期：2027-01-01
- 结论：通过（3/3 题 verified，无 issue）
- 验证对象：`bank/points/junior-math-inverse-proportion.json`

## 验证方法

先只提取 3 题的 `prompt` 与 `options`（简答只读 `prompt`），独立完成求值、比较与推导并记录；在形成独立判断前未读取 `answer`、`reference`、`explanation`。之后才对照答案与解析，并用 Node 复算所有函数值，检查干扰项、评分要点、难度、知识点归属和格式。

## 独立求解摘要

- `qb-v1-junior-math-inverse-proportion-01`：独立答案 **A**。$y=\frac{8}{x}$ 中 $k=8>0$，图象的两支分别位于第一、第三象限。取 $x=2$ 得 $y=4$（第一象限），取 $x=-2$ 得 $y=-4$（第三象限），符号与所在象限一致。
- `qb-v1-junior-math-inverse-proportion-02`：独立答案 **D**。点 $A(-2,y_1)$ 在 $y=-\frac{6}{x}$ 上，$y_1=-\frac{6}{-2}=3$；点 $B(3,y_2)$ 上，$y_2=-\frac{6}{3}=-2$。因为 $3>-2$，所以 $y_1>y_2$。从图象看，$k=-6<0$，点 A 在第二象限、点 B 在第四象限，不能把两支连起来使用同一支的增减性；直接求值即可确定。
- `qb-v1-junior-math-inverse-proportion-03`：独立结果：**（1）$y=\frac{12}{x}$；（2）$x=-6$；（3）$y_1<y_2$**。设 $y=\frac{k}{x}$（$k\neq0$），代入 $x=3$、$y=4$ 得 $k=12$，故 $y=\frac{12}{x}$。当 $y=-2$ 时，$-2=\frac{12}{x}$，解得 $x=-6$。点 $A(-2,y_1)$ 给出 $y_1=-6$，点 $B(-4,y_2)$ 给出 $y_2=-3$，所以 $y_1<y_2$。另：$k=12>0$，A、B 都在第三象限的同一支上，$y$ 随 $x$ 增大而减小，且 $-2>-4$，同样得到 $y_1<y_2$。

## 对照结果

- `qb-v1-junior-math-inverse-proportion-01`：**verified**。`answer` 为 A，与独立解一致。解析正确指出 $k=8>0$ 时两支在第一、三象限；B 对应 $k<0$ 的情形，C、D 把两支说成位于相邻象限，均与反比例函数图象只分布在两个相对象限的性质不符。基础难度、图象与象限的归属合适；题干与选项无歧义，LaTeX 格式正确。
- `qb-v1-junior-math-inverse-proportion-02`：**verified**。`answer` 为 D，与独立解一致。解析中的代入求值 $y_1=3$、$y_2=-2$ 以及第二象限函数值为正、第四象限函数值为负的判断均正确；对 A 的“跨分支使用增减性”错因分析准确，B 与计算结果不符，C 忽略了表达式已确定、函数值可唯一求出，均错误。standard 难度（求值结合图象/增减性辨析）恰当；无第二正确项。
- `qb-v1-junior-math-inverse-proportion-03`：**verified**。参考答案的待定系数法、$x=-6$、$y_1<y_2$ 及理由均与独立解一致；第（3）问同时给出代入求值和同一支上的增减性两种说明，并强调使用增减性时必须指出两点在同一分支，评分要点可操作，明确接受等价理由。解析的“思路/易错点”（设错函数形式、漏负号、跨分支使用增减性）与答案一致。多问递进的 standard 难度合适；归属反比例函数的表达式、求值与性质，未超纲。

## 结构与格式检查

- 顶层 `schemaVersion=1`、`bankVersion="v1"`、`stageId="junior"`、`clusterId="junior-math"`、`pointId="junior-math-inverse-proportion"`、`topic="反比例函数"`、`generatedAt="2027-01-01"` 均正确。
- 3 题恰为 `01 single/basic`、`02 single/standard`、`03 short/standard`；ID 为 `qb-v1-junior-math-inverse-proportion-01/02/03`；`source="原创"`。
- 选择题均为 A–D 四项、答案恰 1 项、`reference=""`；简答题 `options=[]`、`answer=[]`，`reference` 同时含“参考答案：”与“评分要点：”。
- 选项“无法确定”是合法的干扰项，未使用“以上都对/都不对”等组合项；未出现 `§`、`lh-question`、`TODO`/`待补充`/占位词、图片或外部链接；`$` 定界符成对、LaTeX 命令与花括号平衡。
- 只读运行共享校验器：本工作区 PASS、0 error、0 warning；单选答案分布 A 2 / B 2 / C 2 / D 2。

## 修复与复核

无需修复。3 题全部 verified，未发现答案错误、多解、歧义、超纲、解析不一致或格式问题；本记录未修改 `bank/points/` 或其他文件。
