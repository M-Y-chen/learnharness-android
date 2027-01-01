# 验证记录 · 分支、循环与程序调试（jext-it-control-structures）

- 验证者：jext-v1-it-a
- 日期：2027-01-01
- 结论：**通过（5/5 题 verified，无 issue）**
- 验证对象：`taxonomy/points/jext-it-control-structures.json`、`bank/points/jext-it-control-structures.json`（5 题）
- 验证方法：未参与本点写作。先只读 5 题 `prompt`/`options`（第 03 题仅读 `prompt`），独立写出答案、变量追踪与修改方案；用 Python 3.13.4 实际执行第 01、02、05 题程序及第 03 题原程序、修改后程序、调试变体（含评分要点提到的 for 等价写法），并验证 `range(1, 5)` 取值与 `if` 条件不成立时的执行路径；之后才读取 `answer`、`reference`、`explanation` 逐题对照，并核对元数据、答案分布、格式与范围。验证期间未改动题库与元数据。

## 独立求解摘要

- **01（single/basic）**：独立答案 **D（偶数）**。`x=8`，`8 % 2 = 0`，条件 `x % 2 == 0` 成立，执行 if 分支 `print('偶数')`，else 不执行；Python 实际输出 `偶数`。A（奇数）是 else 分支内容，B（8）是 x 的值，C（0）是余数，均非输出。
- **02（single/standard）**：独立答案 **C（6）**。`range(1, 6)` 依次取 1、2、3、4、5；仅偶数满足条件，累加 `2 + 4 = 6`；Python 实际输出 `6`。A=15（1～5 全加）、B=9（累加奇数 1+3+5）、D=4（仅加 4）均错。
- **03（short/standard）**：独立答案：（1）原因是 `print(total)` 缩进在 `while` 循环体内，每轮循环都输出一次部分和，原程序实际输出 `1、4、9、16、25` 五行而非仅最终结果 25；修改为将 `print(total)` 移出循环体（与 `while` 对齐）。Python 实测原程序输出 `1\n4\n9\n16\n25`，修改后输出 `25`。（2）去掉原输出、在 `i = i + 2` 后加 `print(i, total)`，循环依次输出数对 **（3, 1）、（5, 4）、（7, 9）、（9, 16）、（11, 25）**；该方法通常称为“输出中间结果法”或“跟踪调试法”（打印变量跟踪）。Python 实跑输出 `3 1 / 5 4 / 7 9 / 9 16 / 11 25`。评分要点中的 for 等价写法 `for i in range(1, 10, 2)` 实测取 1、3、5、7、9，累加并输出 25，成立。
- **04（multi/standard）**：独立答案 **BCD**。A 错：if 条件不成立只跳过 if 分支，会执行 else 分支或后续语句，不会立即结束程序（实测 `if False` 后仍输出 else 与后续语句）；B 对：while 条件恒真且循环体不改变条件时会无限循环；C 对：输出中间变量、用典型数据与边界数据测试均为有效调试方法；D 对：`range(1, 5)` 实测依次取 1、2、3、4（含头不含尾）。
- **05（single/challenge）**：独立答案 **B（`2 6`）**。逐轮追踪：`n=5274`，`d=4` 为偶数，`total=4`，`n=527`；`d=7` 为奇数，`count=1`，`n=52`；`d=2` 为偶数，`total=6`，`n=5`；`d=5` 为奇数，`count=2`，`n=0`；循环结束，输出 `2 6`。Python 实际运行题面程序确认输出 `'2 6\n'`。

## 对照结果

### 01 · `qb-v1-jext-it-control-structures-01`

- 结论：**verified**
- 答案一致：`answer=["D"]`，与独立答案 D 及实际输出“偶数”一致；解析以“正确答案：D。”开头。
- 唯一性与干扰项：实测输出“偶数”；A 为条件不成立时的分支输出，B、C 为变量值与余数，均非输出内容；解析对三项的错因准确，D 唯一。
- 解析核对：`8 % 2 = 0`、条件成立、else 不执行的推理正确，与实测一致。
- 难度与范围：basic，if-else 分支与取余的直接阅读，属 keyPoint 1；仅顺序与分支，未超纲。

### 02 · `qb-v1-jext-it-control-structures-02`

- 结论：**verified**
- 答案一致：`answer=["C"]`（6），与独立答案及实际运行输出一致；解析以“正确答案：C。”开头。
- 唯一性与干扰项：Python 实测输出 `6`；A=15（未筛选，1～5 全加）、B=9（条件反向，累加 1+3+5）、D=4（漏加 2）均错；解析对三项的错因与数值对应准确，C 唯一。
- 解析核对：`range(1, 6)` 取值 1～5（不含 6）、偶数 i 为 2、4、`total=0+2+4=6`，与实测一致。
- 难度与范围：standard，for 循环结合分支筛选与累加，对应 keyPoints 2、4；含头不含尾是核心考点，未超纲。

### 03 · `qb-v1-jext-it-control-structures-03`

- 结论：**verified**
- 参考答案核对：`reference` 以“参考答案：”开头，指出 `print(total)` 缩进在循环体内、每轮输出导致实际输出 1、4、9、16、25 而非仅 25，修改为移出循环体后只输出 25；Python 实跑原程序与修改后程序均与参考答案一致。第（2）问五组数对（3, 1）、（5, 4）、（7, 9）、（9, 16）、（11, 25）与调试变体实跑输出 `3 1 / 5 4 / 7 9 / 9 16 / 11 25` 一致；方法名称“输出中间结果法”“跟踪调试法”“打印变量跟踪”属通行等价说法。
- 评分要点核对（修订后）：①指出输出语句在循环体内、每轮都输出 2 分，②修改后移出循环/等价写法且只输出 25 得 2 分，③五组数对全对 2 分（四组及以下酌情 1 分），④方法名称 1 分，满分 7 分；明确接受 for 等价写法，修改方式合理、结果正确即可。①—④均与题干两问对应，原评分要点⑤已删除，评分完整、可操作。
- 解析核对：思路（i 取 1、3、5、7、9，total 依次为 1、4、9、16、25；原输出语句在循环内）与易错点（只看最终 25 忽略输出次数、误改 `i = i + 2`、写数对时把 i 写成本轮累加前的值）准确；与参考答案及实测一致。参考答案指出原程序输出“五个数”，与实跑 `1、4、9、16、25` 一致；`explanation` 中“调试时在循环体内输出 i 和 total，可以清楚看到每轮变量如何变化”保留为学习提示，不再作为独立评分点。
- 难度与范围：standard，while 循环追踪、输出位置导致的调试问题及中间结果观察，对应 keyPoints 3、4、5；修改点仅为输出语句位置，不涉及 `break`/`continue`、函数等，符合 `avoid`；题干已给出预期结果 25，条件充分。

### 04 · `qb-v1-jext-it-control-structures-04`

- 结论：**verified**
- 答案一致：`answer=["B","C","D"]`，与独立答案 BCD 一致；解析以“正确答案：BCD。”开头。
- 完整性与干扰项：A 错（if 不成立不会结束程序，实测会继续执行 else 与后续语句）；B、C、D 均成立（`range(1, 5)` 实测为 `[1, 2, 3, 4]`）；答案完整，仅 A 错误。
- 解析核对：对 A 的分支/后续执行、B 的无限循环条件、C 的调试方法、D 的 range 含头不含尾均说明准确，与实测和 Python 语义一致。
- 难度与范围：standard，分支、循环与调试方法的综合辨析，属 keyPoints 1、2、3、5；题干标注“（多选）”，无组合项；B 仅作“可能陷入无限循环”的定性判断，未要求执行死循环。

### 05 · `qb-v1-jext-it-control-structures-05`

- 结论：**verified**
- 答案一致：`answer=["B"]`（`2 6`），与独立答案及实际运行输出一致；解析以“正确答案：B。”开头。
- 唯一性与干扰项：Python 实测输出 `2 6`；A=`4 18`、C=`2 12`、D=`1 6` 均错。解析对 A（对全部数字计数并求和：4 与 18）、C（奇偶分支处理互换：偶数个数 2 与奇数之和 12）、D（漏掉最高位 5，仅 4、7、2：奇数个数 1 与偶数之和 6）的错因与数值一一对应，B 唯一。
- 解析核对：逐位处理 5274 的追踪（4 偶→total=4；7 奇→count=1；2 偶→total=6；5 奇→count=2；n 变为 0 结束）与实跑一致；`n // 10` 去个位、`n % 10` 取个位的说明正确。
- 难度与范围：challenge，while 循环+取位+奇偶分支+双累加器的综合追踪，属 keyPoints 3、4；数据规模小、结果唯一；无函数、递归、`break`/`continue`，符合 `avoid`。

## 核对说明（原非阻塞性建议，已闭环）

- **第 03 题评分要点⑤（首次验证提出，已落实）**：首次验证时指出第（2）问只要求写出五组数对并答出调试方法名称，原评分要点⑤（1 分）“说明通过观察 i 和 total 的变化可以判断循环是否按预期结束”属延伸解释，按题干完整作答仅对应 7/8。原作者 jext-w3-it-a 已删除评分要点⑤，总分改为 7 分；`explanation` 保留相关表述作为学习提示，不单独计分。复核：当前 7 分与题干两问一一对应，无新增问题；原建议已闭环。

## 元数据核对

- **标识与计划**：`id: jext-it-control-structures`、`categoryId: jext-it`、`title: 分支、循环与程序调试` 与 `taxonomy-plan.json` 完全一致；`level: basic`、`recommended: true`；`aliases` 5 个（2–6）；`v1Links: ["junior-tech-variable-assignment"]`，该 ID 在 v1 `junior-tech/bank/points/junior-tech-variable-assignment.json` 中真实存在且主题相关；`summary` 准确；`keyPoints` 5 条（4–6）；无 TODO、外部链接、图片或占位内容。
- **scope/keyPoints/avoid**：scope 覆盖 if/elif/else、比较与逻辑运算符、for 与 range、while 与循环条件、累加/计数/筛选、变量追踪，以及比较运算误用、循环条件或边界不当、缩进错误、循环变量未更新、输出语句位置不当等调试点；题 01→keyPoint 1，02→keyPoints 2、4，03→keyPoints 3、4、5，04→keyPoints 1、2、3、5，05→keyPoints 3、4，全部在 scope 内。`avoid` 排除递归、函数、复杂嵌套优化、异常处理、面向对象、图形界面、`break`/`continue` 及真实软件环境/性能调优；5 题均未触碰。`scope` 列出的 `elif`、逻辑运算符等未在 5 题中单独设题，属 5 题容量下的正常抽样，元数据本身准确。
- 元数据无明显错误；`keyPoints` 第 5 条关于中间输出、典型数据与边界数据调试的表述由题 03、04 覆盖。

## 格式、规则与只读校验

- **题量与题型**：5 题；01 `single/basic`、02 `single/standard`、03 `short/standard`、04 `multi/standard`、05 `single/challenge`。
- **答案分布**：本点为信息科技分类第 4 个知识点。按指南第 5 节公式：01 应为 D、02 应为 C、04 应为 BCD、05（single）应为 B；实际答案分别为 D、C、BCD、B，全部一致；01、02、05 答案字母 D/C/B 互不相同；多选按字母顺序。
- **选项与标注**：01、02、05 各有 4 个互异 A–D 选项且仅 1 个正确项；04 题干标注“（多选）”，4 个选项、3 个正确项；无组合项；03 为 `options: []`、`answer: []`、`reference` 非空。代码及输出选项均用行内代码标示，清晰无歧义。
- **解析/参考**：单选解析均以“正确答案：X。”开头且与 `answer` 一致；多选以“正确答案：BCD。”开头；03 `reference` 以“参考答案：”开头并含“评分要点：”，解析用“思路/易错点”组织。
- **文本与格式**：`source` 均为“原创”；`tags` 为 3–4 个；题 ID 为 `qb-v1-jext-it-control-structures-01` 至 `-05`；顶层字段（`schemaVersion: 1`、`bankVersion: v1-ext`、`stageId: junior`、`categoryId`、`categoryTitle`、`pointId`、`topic`、`generatedAt: 2027-01-01`）符合契约；UTF-8、2 空格缩进、LF、无 BOM、无制表符、文件末尾有换行；无 TODO、占位、外链、图片、代码围栏或禁用表述；代码以行内代码呈现而非代码围栏；`$` 定界符成对（本题组未使用 `$`）。
- **只读校验**：运行 `node F:\Study\qingxue-work\question-bank-v1\junior\extension\tools\validate-extension.mjs --only=jext-it-data-encoding,jext-it-algorithm-flowchart,jext-it-programming-basics,jext-it-control-structures`，结果 **PASS（0 error，0 warning）**，覆盖 4/4 个知识点、20 题；报告显示 single 12 / multi 4 / short 4，单选答案分布 A 3 / B 3 / C 3 / D 3，多选组合 AB×1、ACD×1、BC×1、BCD×1；本点 5 题全部计入。

## 修复与复核

- **首次验证**：5/5 题 verified，无阻断性 issue；另提出 1 条非阻塞性建议（第 03 题评分要点⑤超出第（2）问直接要求）。
- **作者修订**：jext-w3-it-a 按建议修订 `bank/points/jext-it-control-structures.json` 第 03 题：删除评分要点⑤，总分改为 7 分；`explanation` 中的调试说明保留为学习提示；题干、选项、答案（简答均为空）与参考程序、五组数对均未变。
- **复核结论**：重读修订后的全 5 题，第 01、02、04、05 题与首次验证完全一致；第 03 题评分要点①2+②2+③2+④1=7 分，与题干（1）（2）两问一一对应，参考程序、修改后程序与调试数对经 Python 重跑仍为原值（原程序输出 1、4、9、16、25，修改后输出 25；数对 (3,1)、(5,4)、(7,9)、(9,16)、(11,25)），未发现新问题。重新运行只读校验（`--only=` 本组 4 点），结果 **PASS（0 error，0 warning）**，覆盖 4/4 点、20 题。维持 **通过（5/5 题 verified，无 issue）**；原建议已落实，复核后无需修复。
- 本轮仅更新 `reports/verification/jext-it-data-encoding.md`、`jext-it-algorithm-flowchart.md`、`jext-it-control-structures.md` 3 份验证记录，未修改 `bank/`（修订由原作者完成）、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件；`jext-it-programming-basics.md` 未改。验证者：jext-v1-it-a；复核日期：2027-01-01。
