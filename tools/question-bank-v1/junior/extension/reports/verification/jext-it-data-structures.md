# 验证记录 · 列表、字符串与模块化（jext-it-data-structures）

- 验证者：jext-v1-it-b（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`jext-it-data-structures`（分类：`jext-it` 信息科技；`taxonomy-plan.json` 分类内序号 n=5）
- 结论：通过（5/5 题 verified，无 issue）

## 独立求解摘要

复核方法：先只读取 `taxonomy/points/jext-it-data-structures.json`、范围卡与题干、选项（第 03 题只读题干），逐题独立求解并记录；完成盲解后才读取 `answer`、`reference`、`explanation` 逐题对照。代码用 Python 3.13.4 实际执行（临时脚本位于系统临时目录，未写入扩展包）；第 04 题的函数/导入概念另用最小模块与调用示例实际验证。

- `qb-v1-jext-it-data-structures-01`：独立答案 **A**。列表索引从 0 开始，`scores = [85, 92, 78, 90]` 中 `scores[0]=85`、`scores[1]=92`、`scores[2]=78`、`scores[3]=90`，故 `scores[1]` 为 92。
- `qb-v1-jext-it-data-structures-02`：独立答案 **B**。实际执行：`'  Data Science  '.strip()` 得 `'Data Science'`，`.lower()` 得 `'data science'`；`len(clean)=12`（含中间 1 个空格）；`clean.replace('data', '信息')` 得 `'信息 science'`；`print` 以空格分隔三个实参，输出 `data science 12 信息 science`。
- `qb-v1-jext-it-data-structures-03`：独立答案：（1）`(['Cloud', 'Rainbow'], 12)`。`sky`、`sun` 长度 3，不入选；`cloud`（长 5）→ `'Cloud'`，`rainbow`（长 7）→ `'Rainbow'`，累加长度 5+7=12，返回（列表, 12）二元组，实际运行输出与之一致。（2）改为 `len(w) > 5` 后，`cloud` 长度恰为 5 被排除，只剩 `rainbow`，输出变为 `(['Rainbow'], 7)`。（3）函数化的好处（任答两点）：可对不同数据多次调用、避免重复代码；主程序结构更清晰；需求变化时只改函数一处，便于维护和测试；借助参数与返回值便于分工协作和后续处理。
- `qb-v1-jext-it-data-structures-04`：独立答案 **AD**。A、D 正确；B 错误——实际验证在 `def` 之前调用函数会抛出 `NameError`，函数须在调用执行前定义；C 错误——实际导入含顶层 `print` 与 `def` 的模块时，只有顶层语句立即执行，函数体仅在函数被调用时执行，不会因 `import` 而逐个自动执行并输出。
- `qb-v1-jext-it-data-structures-05`：独立答案 **C**。实际执行：`update(['apple', 'apricot', 'banana', 'avocado'], 'ap')` 返回 `(['APPLE', 'APRICOT', 'banana', 'avocado'], 2)`；原列表 `words` 未被修改；`n=2`、`new_words[0]='APPLE'`、`words[-3]='apricot'`（从末尾数：`avocado` 为 -1、`banana` 为 -2、`apricot` 为 -3），输出 `2 APPLE apricot`。

## 对照结果

- `qb-v1-jext-it-data-structures-01`：**verified**。`answer=["A"]`，与独立答案一致。解析以“正确答案：A。”开头，正确说明 0 起始索引，并逐项指出 B、C、D 分别误取索引 0、2、3；`single/basic` 直接考列表索引，属 keyPoint 1，难度恰当；四个选项互斥，无第二正确项。
- `qb-v1-jext-it-data-structures-02`：**verified**。`answer=["B"]`，与独立答案及实际运行输出一致。解析以“正确答案：B。”开头，逐步说明 `strip()`、`lower()`、`len()`、`replace()` 的结果，指出 A（未执行替换）、C（未去首尾空格且长度误用 16）、D（漏数中间空格，长度 11）的错因，与代码行为相符；`single/standard` 综合字符串方法与长度统计，属 keyPoints 2、3，难度恰当；选项格式统一，无歧义。
- `qb-v1-jext-it-data-structures-03`：**verified**。`reference` 覆盖三问：第（1）问给出 `(['Cloud', 'Rainbow'], 12)` 并接受“列表 `['Cloud', 'Rainbow']` 和数值 12”等等价表述，与实际运行一致；第（2）问给出 `(['Rainbow'], 7)`，并准确说明 `cloud` 长度为 5、不满足 `> 5`，`sky`、`sun` 长度不足，只有 `rainbow` 保留，理由充分；第（3）问给出三点好处并允许任答两点。评分要点满分 6 分（①2 分、②2 分、③2 分），对部分正确、只写结论、只写“方便”等情形均有可操作的分档，并声明接受等价表述。`explanation` 的“思路/易错点”与参考答案一致，未引入范围外知识；`short/standard` 与 keyPoints 3、4、5、6 对应，难度恰当。
- `qb-v1-jext-it-data-structures-04`：**verified**。`answer=["A","D"]`，与独立答案一致，题干明确标注“（多选）”，两个正确项完整。解析以“正确答案：AD。”开头，正确说明 A、D 的复用、维护与分工价值，并解释 B（函数须先定义后调用，否则报错）、C（导入只执行模块顶层代码，函数体在调用时才执行）的错因；实际执行验证了 B、C 所述错误。`multi/standard` 与 keyPoints 4、5 对应，干扰项来自真实概念误区，无多选或漏选争议。
- `qb-v1-jext-it-data-structures-05`：**verified**。`answer=["C"]`，与独立答案及实际运行一致。解析以“正确答案：C。”开头，完整说明 `startswith('ap')` 筛选出 `apple`、`apricot` 并转成 `'APPLE'`、`'APRICOT'`，`count=2`，原列表未被修改，`words[-3]='apricot'`、`new_words[0]='APPLE'`；并解释 A（把新列表首项 `new_words[0]` 的 `'APPLE'` 误当成原列表 `words[-3]`，实际 `words[-3]` 为 `'apricot'`）、B（漏数 `apricot`）、D（误计全部 4 项）的错因，修订后的错因说明与代码行为一致。`single/challenge` 需同时跟踪函数返回、原列表是否改变、负索引与列表元素，是多步程序阅读与状态追踪，难度定位合理；所有语法均在 scope 内（`startswith`、`upper`、`append`、负索引、元组解包），未超纲。

### 核对说明（不构成 issue）

- 第 03 题参考答案同时给出元组的 `print` 表示与文字等价表述，评分要点对“只写对一部分”“只写结论未说明理由”“只笼统写方便”均有部分分说明，满分 6 分可操作。
- `scope` 列出的 `insert`、`remove`、`pop`、`sum`、`split` 等未单独设题；题组已覆盖索引、切片、负索引、`append`、`len`、`strip`、`lower`、`replace`、`startswith`、`upper`、函数参数与返回值、`import` 与模块化，所有考点均在 `scope`/`keyPoints` 内，未触及 `avoid`；字符串不可变特点未单独设题，05 中 `w.upper()` 不改变原列表元素、字符串方法返回新值可间接印证。未单独设题项属于范围上限，不构成超纲或漏题。

## 范围元数据核对

- **基础字段**：`id=jext-it-data-structures`、`categoryId=jext-it`、`title=列表、字符串与模块化` 与 `taxonomy-plan.json` 完全一致；`level=advanced`、`recommended=true`；`aliases` 5 个（列表、字符串、函数、模块化、代码复用），在 2–6 个内；`keyPoints` 6 条；`v1Links=["junior-tech-variable-assignment"]`，已核实 `junior/junior-tech/bank/points/junior-tech-variable-assignment.json` 真实存在。
- **summary/scope**：summary 与 scope 覆盖 Python 3 列表与字符串的索引、切片、常用方法、函数定义/参数/返回值/调用、`import` 与模块化，以及按执行顺序推演和改造条件；5 题分别落在索引（01）、字符串方法（02）、函数与列表/字符串综合（03）、函数与模块化概念（04）、函数、原列表与负索引（05），均属初中信息科技算法与程序主线，无超范围内容。
- **keyPoints**：6 条表述准确、可独立评分。题组覆盖对应关系：索引与负索引（01、05）；列表操作及原列表是否改变（03、05）；字符串常用方法（02、03、05），字符串不可变特点未单独设题、由 05 中原列表未被 `w.upper()` 改变间接印证；函数参数、返回值与调用（03、04、05）；模块化作用（03 第（3）问、04）；改造条件并解释输出变化（03 第（2）问）。
- **avoid**：5 题均未使用列表推导式、嵌套列表的复杂操作、生成器、装饰器、面向对象、递归、异常处理、文件读写或第三方库；第 04 题只以概念方式考 `import`，不要求任何范围外语法的推演。元数据无 TODO、待补充、外部链接、图片或占位内容，无明显错误。

## 格式、结构与只读校验

- 5 题类型/难度依次为 `01 single/basic`、`02 single/standard`、`03 short/standard`、`04 multi/standard`、`05 single/challenge`；题号均为 `qb-v1-jext-it-data-structures-NN`；题目字段完整（`id`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`、`tags`、`source`），无额外归属字段。
- 选择题选项均为 A–D 四项且文本不重复；01、02、05 单选各恰 1 个答案；04 题干含“（多选）”且答案 2 项；03 为 `options=[]`、`answer=[]`，`reference` 以“参考答案：”开头并含“评分要点：”；选择题 `reference=""`。
- 解析前缀与答案逐题一致：01“正确答案：A。”、02“正确答案：B。”、04“正确答案：AD。”、05“正确答案：C。”，且均说明理由并解释主要干扰项；无“以上都对/都不对”等组合项，无答案泄露，无外部图片、链接、品牌或真实隐私，无代码围栏、`§`、`lh-question`、TODO 或占位内容。`tags` 3–4 个，`source="原创"`。
- 答案分布按分类内序号 n=5 取模：01=A、02=B、04=AD、05=C，与 `AUTHORING-GUIDE.md` 第 5 节及只读 `audit-targets.mjs` 的核验结果一致；同点单选字母 A/B/C 互不相同。
- 只读运行 `node extension/tools/validate-extension.mjs --only=jext-it-data-structures,jext-it-network,jext-it-security,jext-it-intelligent-systems`：**PASS（0 error），warning 0**；4/4 知识点、20 题（single 12 / multi 4 / short 4；basic 4 / standard 12 / challenge 4），其中本知识点 5 题（single 3 / multi 1 / short 1；basic 1 / standard 3 / challenge 1）。另运行只读 `audit-targets.mjs`：目标答案位置、组合与单选分布全部通过；只读比对扩展包 670 题题干与 ID，并与 v1 种子题库 105 题（分点与汇总文件共 210 条题干记录）比对，未发现重复题干或重复 ID。
- 本次仅写入本验证记录，未修改 `bank/`、`taxonomy/`、`tools/`、`taxonomy-plan.json`、教程或其他文件。

## 修复与复核

### 修订与复核（作者修订后）

- **修订事项**：初验时记录了一处非阻塞的措辞观察：第 05 题原解析称“A 误以为 `w.upper()` 会直接修改原列表，把 `words[-3]` 变成 `'APPLE'`”，其错误机制表述不够严密（若原列表真被改写，`words[-3]` 应为 `'APRICOT'` 而非 `'APPLE'`）。原作者 jext-w3-it-b 已修订该题 A 项错因说明，改为：“A 把新列表的第一个元素 `new_words[0]`（`'APPLE'`）误当成了原列表 `words` 的倒数第 3 个元素 `words[-3]`；实际上 `words` 未被修改，`words[-3]` 是 `'apricot'`，第三个输出项应为 `apricot`”。
- **变更范围核对**：复核更新后的 `bank/points/jext-it-data-structures.json`：第 05 题题干、A–D 选项、`answer=["C"]`、`reference=""`、`kind=single`、`difficulty=challenge`、`tags`、`source="原创"` 均与初验时一致；仅 `explanation` 中 A 项错因表述更新，B、D 错因与正确推导未变；其余 4 题的题干、选项、答案、解析未发现变化。
- **新解析准确性复核**：Python 3.13.4 复跑第 05 题代码，输出仍为 `2 APPLE apricot`；`new_words=['APPLE', 'APRICOT', 'banana', 'avocado']`，`words` 保持 `['apple', 'apricot', 'banana', 'avocado']`，`new_words[0]='APPLE'`、`words[-3]='apricot'`。据此，A 项 `2 APPLE APPLE` 正是把 `new_words[0]` 的 `'APPLE'` 误当成 `words[-3]`，新说明准确；B、D 的错因说明与输出一致；修订后解析仍以“正确答案：C。”开头，结论唯一为 C，未引入新知识或新错误，无新问题。
- **只读复核**：重跑 `validate-extension.mjs --only=jext-it-data-structures,jext-it-network,jext-it-security,jext-it-intelligent-systems`：**PASS（0 error），warning 0**（4/4 知识点、20 题）；重跑 `audit-targets.mjs`：目标答案位置、组合与单选分布全部通过；`audit-verification.mjs` 中本记录无 issue-like 行，jext-it 8/8 记录齐全且结论通过。本次复核未改动 `bank/`、`meta/`、`tools/`、`taxonomy-plan.json` 或其余 3 份记录。
- **结论**：修订已复核准确、无新问题；记录结论维持“通过（5/5 题 verified，无 issue）”，无需进一步修复。
