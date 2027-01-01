# 验证记录 · 变量、数据类型与顺序结构（jext-it-programming-basics）

- 验证者：jext-v1-it-a
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-it-programming-basics.json`、`bank/points/jext-it-programming-basics.json`（5 题）
- 验证方法：未参与本点写作。先只读 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立写出答案、程序运行结果与参考程序；用 Python 3.13.4 实际执行：对第 01 题逐项 `compile()` 检验变量名；对第 02、05 题以标准输入实际运行题面程序并捕获屏幕输出；对第 03 题运行参考程序并测试 365、100、999、507；对第 04 题逐项执行表达式与 `type()`/`input()` 类型检查。之后才读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、答案分布、格式与范围。验证期间未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **B**。Python 变量名由字母、数字、下划线组成，不能以数字开头，不能使用关键字。`2score` 以数字开头（`compile("2score = 1")` 报 `SyntaxError: invalid decimal literal`）；`total_score` 合法（编译通过）；`for` 是关键字（`keyword.iskeyword("for")` 为 True，`compile("for = 1")` 报错）；`my-score` 含减号，不能作变量名（`compile("my-score = 1")` 报 `cannot assign to expression`）。
- **02（single/standard）**：独立答案 **A（1230）**。`input()` 返回字符串，故 `a='12'`、`b='30'`；`print(a + b)` 做字符串连接，屏幕输出 `1230`（Python 实际运行结果 `'1230\n'`）。B（42）是整数相加；C（`12 30`）相当于 `print(a, b)`；D（`3012`）连接顺序颠倒。
- **03（short/standard）**：独立参考程序：`n = int(input('请输入一个三位正整数：'))`，`hundreds = n // 100`、`tens = n // 10 % 10`、`ones = n % 10`，再依次输出三个数字与 `hundreds + tens + ones`。Python 运行参考程序：输入 365 输出 `百位数字 3`、`十位数字 6`、`个位数字 5`、`数字之和 14`；另测 100→1、0、0、和 1；999→9、9、9、和 27；507→5、0、7、和 12。核对 `365 // 100 = 3`、`365 // 10 % 10 = 36 % 10 = 6`、`365 % 10 = 5`、和为 14。
- **04（multi/standard）**：独立答案 **BC**。Python 实测：`7 / 2 = 3.5`、`7 // 2 = 3`，B 对；`'3' + '4' = '34'`、`int('3') + int('4') = 7`，C 对；`input()` 返回 `str`（实测类型 `<class 'str'>`），不是整数，A 错；`type(3.0)` 为 `<class 'float'>`，3.0 是浮点数，D 错。
- **05（single/challenge）**：独立答案 **D（`6 2 2032`）**。输入 `20`：`s='20'`、`n=20`；`books = 20 // 3 = 6`；`left = 20 % 3 = 2`；`points = 6×5 + 2 = 32`；`code = '20' + str(32) = '2032'`；`print(books, left, code)` 以空格分隔输出 `6 2 2032`。Python 实际运行题面程序确认输出 `'6 2 2032\n'`。A 的兑换码 `32` 丢失原集章数，B 的 `2030` 漏加余章 2 分，C 的 `20` 只保留原集章数，均错。

## 对照结果

### 01 · `qb-v1-jext-it-programming-basics-01`

- 结论：**verified**
- 答案一致：`answer=["B"]`，与独立答案 B 一致；解析以“正确答案：B。”开头。
- 唯一性与干扰项：`compile()` 实测 `total_score` 合法，其余三项分别因数字开头、关键字、含减号而不合法；解析对 A/C/D 的错因说明与实测一致，B 唯一。
- 解析核对：命名规则（字母/数字/下划线、不以数字开头、不用关键字、区分大小写）与 keyPoint 2 一致；`for` 为关键字、`my-score` 会被解析为减法表达式而不能作为变量名，说明准确。
- 难度与范围：basic，变量命名规则直接判断，属 keyPoint 2；不涉及中文变量名等 Unicode 标识符边缘情况，符合 `avoid`；题干用行内代码标示候选名，自包含。

### 02 · `qb-v1-jext-it-programming-basics-02`

- 结论：**verified**
- 答案一致：`answer=["A"]`（1230），与独立答案及实际运行输出一致；解析以“正确答案：A。”开头。
- 唯一性与干扰项：Python 实测输出 `1230`；B=42 为整数加法，C=`12 30` 为 `print(a, b)` 的空格分隔输出，D=`3012` 为反序连接；解析对三项错因与结果均准确，A 唯一。
- 解析核对：`input()` 返回字符串、`+` 对字符串做连接、`print` 输出不带引号也不额外加空格，与实测一致。
- 难度与范围：standard，`input()` 返回值类型与字符串连接的典型易错应用，属 keyPoints 3、4；题干说明两次输入顺序及回车，自包含；仅顺序结构。

### 03 · `qb-v1-jext-it-programming-basics-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，程序用 `int(input(...))` 读入整数，`n // 100` 取百位、`n // 10 % 10` 取十位、`n % 10` 取个位，并输出四个结果；Python 运行参考程序，输入 365 得到 `百位数字 3`、`十位数字 6`、`个位数字 5`、`数字之和 14`，与独立答案及题干示例一致；程序对 100、999、507 亦正确。
- 评分要点核对：①读入并转为整数 1 分、②`n // 100` 求百位 1 分、③`n // 10 % 10` 求十位 2 分、④`n % 10` 求个位 1 分、⑤求三个数字之和并输出 2 分、⑥程序完整且按顺序输出四个结果 1 分，合计 8 分；明确接受空格式/逗号分隔、f-string、`n // 100 % 10`、`n % 100 // 10` 等等价写法，评分可操作且与题干要求对应。
- 解析核对：思路“先转整数→用整除和取余拆位”与易错点（忘转整数、十位写错、输出顺序不符）准确；`365 // 100 = 3`、`365 // 10 % 10 = 6`、`365 % 10 = 5`、和 14 的示例计算无误。参考程序中 `input()` 自带中文提示语属交互式输入的常规写法，不影响按题意输出四个结果。
- 难度与范围：standard，顺序结构+整除/取余+输入输出综合编写，对应 keyPoints 1、4、5；题给示例不依赖外部材料，无控制语句，未超纲。

### 04 · `qb-v1-jext-it-programming-basics-04`

- 结论：**verified**
- 答案一致：`answer=["B","C"]`，与独立答案 BC 一致；解析以“正确答案：BC。”开头。
- 完整性与干扰项：B（`7 / 2 = 3.5`、`7 // 2 = 3`）、C（`'34'` 与 `int('3') + int('4') = 7`）经 Python 实测均成立；A 错在 `input()` 返回字符串，D 错在 `type(3.0)` 为 `float`；答案完整，无多选漏选。
- 解析核对：对 B、C 的计算与对 A、D 的类型判断均与实测一致，说明准确。
- 难度与范围：standard，`/`、`//`、字符串连接、`int()` 转换、`input()` 与 `type()` 的类型辨析，属 keyPoints 3、4、5；题干标注“（多选）”，无组合项。

### 05 · `qb-v1-jext-it-programming-basics-05`

- 结论：**verified**
- 答案一致：`answer=["D"]`（`6 2 2032`），与独立答案及实际运行输出一致；解析以“正确答案：D。”开头。
- 唯一性与干扰项：Python 实际运行题面程序（输入 20）输出 `6 2 2032`；A=`6 2 32`、B=`6 2 2030`、C=`6 2 20` 均错；解析对 A（兑换码漏掉原集章数）、B（积分漏加余章 2 分）、C（兑换码漏积分）的错因与数值路径一一对应，D 唯一。
- 解析核对：`s` 为字符串 `'20'`、`n=20`、`books=6`、`left=2`、`points=32`、`code='2032'`、`print` 以空格分隔输出，逐步计算与运行结果一致；对 A/B/C 的说明准确。
- 难度与范围：challenge，需连续追踪六个语句并综合整除、取余、乘加、类型转换与字符串连接，属于多步综合应用，对应 keyPoints 1、3、4、5；仅顺序结构，未使用 if/for/while、列表、函数等，符合 scope 与 `avoid`；情境原创、无品牌与外部依赖，挑战性来自推理链而非超纲知识。

## 元数据核对

- **标识与计划**：`id: jext-it-programming-basics`、`categoryId: jext-it`、`title: 变量、数据类型与顺序结构` 与 `taxonomy-plan.json` 完全一致；`level: basic`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: ["junior-tech-variable-assignment"]`，该 ID 在 v1 `junior-tech/bank/points/junior-tech-variable-assignment.json` 中真实存在且主题相关；`summary` 准确；`keyPoints` 5 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖变量概念与命名、赋值、int/float/str 识别与转换、`input()`/`print()`、七种算术运算及顺序、顺序结构阅读编写、常见类型与运算错误；题 01→keyPoint 2，02→keyPoints 3、4，03→keyPoints 1、4、5，04→keyPoints 3、4、5，05→keyPoints 1、3、4、5，全部在 scope 内。`avoid` 限定只考顺序结构、不考控制语句/列表/字典/函数/异常/文件/复杂格式化/中文变量名；5 题均无控制语句，参考程序亦仅用顺序结构与输入输出，未触碰 `avoid`。
- 元数据无明显错误；`keyPoints` 与 5 题对应，未出现只写不考或范围冲突。`scope` 中的“乘方”未在 5 题中单独设题，属 5 题容量下的正常抽样，不影响元数据准确性。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为信息科技分类第 3 个知识点。按指南第 5 节公式：01 应为 B、02 应为 A、04 应为 BC、05（single）应为 D；实际答案分别为 B、A、BC、D，全部一致；01、02、05 答案字母 B/A/D 互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、2 个正确项；无组合项；03 为 `options: []`、`answer: []`、`reference` 非空。选项与题干中的代码均用行内代码标示，清晰无歧义。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：BC。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”，解析用“思路/易错点”组织。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–5 个；题 ID 为 `qb-v1-jext-it-programming-basics-01` 至 `-05`；顶层字段（`schemaVersion: 1`、`bankVersion: v1-ext`、`stageId: junior`、`categoryId`、`categoryTitle`、`pointId`、`topic`、`generatedAt: 2027-01-01`）符合契约；UTF-8、2 空格缩进、LF、无 BOM、无制表符、文件末尾有换行；无 TODO、占位、外链、图片、代码围栏或禁用表述；代码以行内代码呈现而非代码围栏；`$` 定界符成对（本题组未使用 `$`）。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-it-data-encoding,jext-it-algorithm-flowchart,jext-it-programming-basics,jext-it-control-structures`，结果 **PASS（0 error，0 warning）**，覆盖 4/4 个知识点、20 题；报告显示 single 12 / multi 4 / short 4，单选答案分布 A 3 / B 3 / C 3 / D 3，多选组合 AB×1、ACD×1、BC×1、BCD×1；本点 5 题全部计入。

## 修复与复核

无需修复。5/5 题 verified，无 issue。本轮仅写入 `reports/verification/` 下 4 份信息科技验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。复核方式：对当前文件重新读取并复核独立核算与只读校验，结果一致。验证者：jext-v1-it-a；复核日期：2027-01-01。
