# 验证记录 · 函数与模块（v2-soft-prog-05）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：程序设计基础（Python）（soft-prog）· 第 5 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；用 Python 3.13.4 实测）

- `qb-v2-soft-prog-05-01`：A。Python 用 `def` 定义函数；`function`、`define`、`fun` 均非关键字。
- `qb-v2-soft-prog-05-02`：D。`calc(3)` 使用默认 `b=2`，得 `3 * 2 + 1 = 7`；`calc(3, 4)` 得 `3 * 4 + 1 = 13`；输出 `7 13`。
- `qb-v2-soft-prog-05-03`：（1）3 个形式参数；`count=1`、`discount=0` 带默认值，`price` 无默认值。（2）`total_price(20, 3) = 20 * 3 - 0 = 60`；`total_price(20, 3, discount=5) = 60 - 5 = 55`。（3）不能正常运行；实测报 `SyntaxError: parameter without a default follows parameter with a default`，非默认参数不能位于默认参数之后。（4）`from price_utils import total_price`。
- `qb-v2-soft-prog-05-04`：AD。A 对（无 `return` 时返回 `None`）；B 错（函数内赋值默认创建局部变量，需 `global` 声明才修改全局变量）；C 错（默认参数可省略，实参个数在必填个数与形参总数之间即可，各题中 `calc(3)` 即省略默认参数）；D 对（`import math` 用 `math.sqrt(16)`，`from math import sqrt` 可直接 `sqrt(16)`，实测得 `4.0`）。

## 对照结果
- `qb-v2-soft-prog-05-01`：通过。`answer=["A"]`；Python 定义函数用 `def`，B/C/D 均非定义函数关键字；解析一致。
- `qb-v2-soft-prog-05-02`：通过。`answer=["D"]`；实测 `calc(3) = 7`、`calc(3, 4) = 13`，输出 `7 13`；解析对默认参数及 A/B/C 错算说明成立。
- `qb-v2-soft-prog-05-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，覆盖 4 问：3 个形参及默认值、`60` 与 `55`、`SyntaxError` 及原因、`from price_utils import total_price`；实测 `60 55`，修改定义后确报 `SyntaxError: parameter without a default follows parameter with a default`；评分 1+2+2+1=6 分可操作。
- `qb-v2-soft-prog-05-04`：通过。`answer=["A","D"]`；A 对（无 `return` 返回 `None`）、D 对（`import math` 用 `math.sqrt`、`from math import sqrt` 可直调）；B 错（函数内赋值创建局部变量）、C 错（默认参数可省略）；解析准确；题干含“（多选）”，正确项 2 个。
- 格式与合规：答案位置 A/D、多选 AD 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
