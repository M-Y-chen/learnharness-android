# 独立验证记录：信息科技（jext-it）

- 分类：信息科技（`jext-it`）
- 范围：8 个锚点 / 51 个细考点；核对 `outline/parts/jext-it-*.json` 共 8 份
- 验证者：outline-v-english-it（未参与本分类写作）
- 日期：2027-01-01
- 记录状态：已复核通过（I-01～I-03 已关闭；全部细点 verified）

## 1. 分类与范围

本记录覆盖 `jext-it` 全部 8 个锚点、51 个细考点。结构基线：`node outline/tools/validate-outline.mjs --only=jext-english,jext-it` 返回 PASS（0 error / 0 warning）；信息科技 8/8 锚点、51/51 细点（目标 51，允许 46–53），难度分布 basic 18 / standard 26 / challenge 7。逐锚点数量与难度如下：

| 锚点 | 目标/实际 | basic | standard | challenge |
|---|---:|---:|---:|---:|
| jext-it-data-encoding | 6/6 | 3 | 3 | 0 |
| jext-it-algorithm-flowchart | 7/7 | 3 | 2 | 2 |
| jext-it-programming-basics | 7/7 | 3 | 4 | 0 |
| jext-it-control-structures | 7/7 | 2 | 4 | 1 |
| jext-it-data-structures | 6/6 | 1 | 4 | 1 |
| jext-it-network | 6/6 | 3 | 2 | 1 |
| jext-it-security | 6/6 | 2 | 3 | 1 |
| jext-it-intelligent-systems | 6/6 | 1 | 4 | 1 |

领域均在分类允许的 5 个领域内；年级均为七至九年级；三种难度在分类层面齐备。`data-encoding`、`programming-basics` 无 challenge，与其基础定位一致；challenge 集中在综合追踪、设计优化、嵌套应用、协议诊断、责任处置与伦理评价，落点见第 4 节。

## 2. 核对方法

1. 通读 `outline/AUTHORING-GUIDE.md`（重点第 4–8 节）、`outline/outline-plan.json` 的 `jext-it`、`extension/taxonomy.json` 中 8 个锚点的 `summary`/`scope`/`keyPoints`/`avoid`，以及 8 份 `outline/parts/jext-it-*.json` 的全部字段；不以标题代替正文。
2. 按“scope 条目 → keyPoints 条目 → 细点”做覆盖矩阵，核对 `avoid` 排除项是否被误收；核对细点间是否互斥、是否遗漏或跨锚点抢占。
3. 逐点核对知识准确与合法合伦理：Python 3 表达式、数据类型与转换、列表/字符串/函数/模块、分支循环与 range、二进制/十六进制与容量/图像/声音公式、流程图符号与循环结构、IPv4/IPv6、DNS、数据包、HTTP/HTTPS、TCP/IP、密码与加密、验证码/二次验证、钓鱼与隐私、物联网/机器学习/AI 生成内容/信息社会责任。
4. 对 Python 语义做实际执行核验：使用本机 Python 3.13.4 运行 `2**3**2`、`-2**2`、`3 and 5`、`0 or 7`、`not 3` 等表达式（只读，不写入文件）；核验结果用于 I-02、I-03 的判断。
5. 独立评估写手自报的四项边界（见第 4 节）；对流程图符号、HTTPS 分层、最小必要分工、challenge 落点逐项给出依据。
6. 用只读脚本扫描占位词、外链、选项/答案式表述、图片依赖、真实品牌与危险操作；确认 `()`、`**`、`*` 等匹配来自函数调用或 Python 运算符，不是题目/外链/Markdown。
7. 仅写本记录，不改 parts、计划、工具或生成物；未运行 build 或 `--write-report`。

## 3. 逐锚点核对说明

### 3.1 jext-it-data-encoding（数据、编码与数字表示，6/6）

- 覆盖：数据与信息（01）、二进制与进制转换（02）、位/字节与存储换算（03）、ASCII/Unicode（04）、图像数字化（05）、声音数字化（06）；keyPoints 1–5 全部覆盖（1→01；2→02；3→03；4→04；5→05–06）。
- scope/keyPoints/avoid 一致性：只涉及非负整数进制转换；只考位/字节与 KB/MB/GB（1024 进率）；ASCII 7 位 128 字符、Unicode 统一编号与不同编码下字节数差异表述准确；图像/声音公式与未压缩限定正确；未考浮点数、补码、有符号数、UTF-8 位模式、编码表、压缩算法、具体文件格式或软件操作。
- MECE：01 数据/信息概念、02 进制、03 容量单位、04 字符编码、05 图像、06 声音，边界清楚；05/06 分别处理图像与声音，公式结构相似但对象不同，不重复。
- 年级/领域/难度：六个细点均为七年级、数据与编码；01–03 basic、04–06 standard；进制转换、单位换算为基础，字符编码与图像/声音计算为常规应用，合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-it-data-encoding-01 数据与信息的含义及关系 | verified；数据是载体、信息是加工解释后的意义、同一数据可有不同解释、原始记录/结论的区分均准确 |
| jfine-it-data-encoding-02 二进制与进制转换 | verified（N-IT-02 已采纳；N-IT-01 保留为非阻塞）；二进制原因、逢二/逢十六进一、1 位十六进制=4 位二进制、非负整数“除 2 取余、逆序排列”、位权展开均正确；G 非合法十六进制数码的反例正确；十进制↔十六进制可由二进制中转 |
| jfine-it-data-encoding-03 位、字节与存储容量换算 | verified；1 Byte=8 bit、1 KB=1024 B、1 MB=1024 KB、1 GB=1024 MB；位/字节混用与按 1000 换算的反例正确 |
| jfine-it-data-encoding-04 ASCII 与 Unicode 字符编码 | verified；ASCII 7 位/128 字符/通常占 1 字节、Unicode 统一编号、不同编码方案字节数可能不同、字符数×字节数的计算提示均准确 |
| jfine-it-data-encoding-05 图像数字化与存储大小 | verified；像素、分辨率、色彩深度定义正确；像素总数×色彩深度÷8（字节）公式正确；忘除 8、把色彩深度当颜色总数等反例合理 |
| jfine-it-data-encoding-06 声音数字化与数据量估算 | verified；采样、量化、采样频率、量化位数、声道数定义正确；采样频率×量化位数×声道数×时长÷8（秒）公式正确；分钟换算秒、漏声道数等提示合理 |

### 3.2 jext-it-algorithm-flowchart（算法与流程图，7/7）

- 覆盖：算法概念与特征（01）、描述方式（02）、流程图符号（03）、顺序与分支（04）、循环（05）、分支循环综合追踪（06）、简单情境设计与优化（07）；keyPoints 1–5 全部覆盖（1→01；2→03；3→04–05；4→06；5→02/07 及 04–06 的伪代码追踪）。
- scope/keyPoints/avoid 一致性：算法特征（有穷性、确定性、可行性、零或多输入、至少一输出）、自然语言/流程图/伪代码、起止/处理/判断/输入输出框、顺序/分支/循环、文字描述下的追踪、评分/筛选/计费情境设计均有落点；未考递归、复杂数据结构、排序效率/复杂度、具体语言语法；未依赖图形；06/07 的数据规模小、结果唯一、情境熟悉。
- MECE：01 概念、02 描述方式、03 符号、04 顺序/分支、05 循环、06 综合追踪、07 设计优化；01–05 是分项基础，06/07 是综合迁移，层次清楚；04 与 05 按结构类型分工。
- 年级/领域/难度：01–04 七年级，05 七、八年级，06/07 八年级；均属算法与程序；01/03/04 basic，02/05 standard，06/07 challenge。06 综合追踪、07 设计并检查边界，符合 challenge 的“综合/迁移”定义；`avoid` 排除的“复杂度分析/算法优化”并未出现，07 的“优化”指补全条件、消除重复与检查边界，不涉及效率证明。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-it-algorithm-flowchart-01 算法的概念与基本特征 | verified；算法定义，有穷性、确定性、可行性，零或多输入、至少一输出，无限执行与“必须有输入”的反例均正确 |
| jfine-it-algorithm-flowchart-02 算法的描述方式 | verified；自然语言、流程图、伪代码的特点与适用；把伪代码当可运行代码、跳过赋值等反例合理 |
| jfine-it-algorithm-flowchart-03 流程图的常用符号 | verified（N-IT-05 保留为非阻塞、第 4 节边界④）；起止框圆角矩形、处理框矩形、判断框菱形（一入口、是/否两出口）、输入输出框平行四边形、流程线带箭头，均为通用画法；只用文字描述，不依赖图形 |
| jfine-it-algorithm-flowchart-04 顺序结构与分支结构 | verified；顺序自上而下、分支先判断再走唯一分支、执行后汇合继续；不执行/两个分支都执行的反例正确 |
| jfine-it-algorithm-flowchart-05 循环结构与边界条件 | verified（I-01 已关闭）：KP1 改为“条件用于决定循环是否继续”，KP2 当型“成立执行、不成立退出”，KP3 直到型“先执行一次，再判断，不成立继续、成立退出”，KP4 强调先分类型再核对先后与边界；commonMistakes 已改为“循环条件或边界判断”并补当型/直到型混淆；与通行教材定义一致 |
| jfine-it-algorithm-flowchart-06 分支循环的综合追踪 | verified；标出初值/更新/终止条件、逐轮分支、表格记录、退出后输出；漏记变量、条件不成立仍多执行等反例正确；challenge 合理 |
| jfine-it-algorithm-flowchart-07 简单情境的算法设计与优化 | verified；输入/输出/规则、补全条件与两分支去向、最小值/最大值/相等/无符合数据等边界、重复步骤/条件遗漏/输出不唯一检查均正确；情境为评分/筛选/计费，未超纲；challenge 合理 |

### 3.3 jext-it-programming-basics（变量、数据类型与顺序结构，7/7）

- 覆盖：变量与赋值（01）、命名与关键字（02）、int/float/str（03）、input() 与类型转换（04）、print() 与字符串运算（05）、算术运算符与优先级（06）、顺序程序阅读与查错（07）；keyPoints 1–5 全部覆盖（1→01；2→02；3→03–04；4→04–05；5→06–07）。
- scope/keyPoints/avoid 一致性：赋值右算左存、命名规则、三种类型、int()/float()/str()、input() 返回字符串、print() 默认空格分隔、+ - * / // % **、顺序结构阅读/编写、常见错误均有落点；未出现 if/for/while、列表/字典/集合、函数定义、import、异常处理、文件读写、复杂格式化输出、OOP 或中文变量名边缘情况；`s[0]="A"` 属列表/字符串锚点，不在本锚点。
- MECE：01 变量/赋值、02 命名、03 类型、04 输入/转换、05 输出/字符串运算、06 运算符/优先级、07 顺序程序综合；04 与 05 分别聚焦输入与输出，07 是顺序结构综合应用，层次清楚。
- 年级/领域/难度：均为算法与程序；01–03 七年级 basic，04–06 七年级 standard，07 七、八年级 standard；顺序程序综合查错标 standard、未强设 challenge，符合本锚点基础定位。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-it-programming-basics-01 变量与赋值语句 | verified；命名容器、右边先算再存左、后赋值覆盖旧值、x=x+1 反例均正确 |
| jfine-it-programming-basics-02 变量命名规范与关键字 | verified（N-IT-04 保留为非阻塞）；英文字母/数字/下划线、不以数字开头、关键字、区分大小写均正确；与 avoid“不考 Unicode 标识符边缘情况”一致 |
| jfine-it-programming-basics-03 整数、浮点数与字符串 | verified；int/float/str、引号界定字符串、7/2=3.5、“5”不能直接与数字相加、4 与 4.0 类型不同均正确 |
| jfine-it-programming-basics-04 input() 输入与类型转换 | verified；input() 返回字符串、int()/float()/str()、int("3.5") 报错、忘转换导致字符串与数字相加报错均正确 |
| jfine-it-programming-basics-05 print() 输出与字符串运算 | verified；逗号多项默认空格分隔、"3"+"5"="35"、"ab"*3="ababab"、拼接与数值运算/逗号分隔区分均正确 |
| jfine-it-programming-basics-06 算术运算符与运算顺序 | verified（I-02 已关闭）：+ - * / // % ** 含义、7//2=3、7%2=1、2**3=8、括号优先均正确；KP2 已补“同级运算从左到右，但连续乘方从右往左算”，examFocus 与 commonMistakes 同步补连续乘方（2**3**2=512，按左到右算成 64 为反例）；与 Python 3 实测一致 |
| jfine-it-programming-basics-07 顺序程序的阅读与查错 | verified；按行执行、逐行记录变量、未赋值使用/类型不匹配/运算符写错/括号不配对、大小写未定义变量等均正确 |

### 3.4 jext-it-control-structures（分支、循环与程序调试，7/7）

- 覆盖：比较与逻辑运算（01）、if/elif/else（02）、for 与 range()（03）、while（04）、累加/计数/条件筛选（05）、常见错误与调试（06）、分支循环综合（07）；keyPoints 1–5 全部覆盖（1→01–02；2→03；3→04；4→05/07；5→06）。
- scope/keyPoints/avoid 一致性：比较运算符、and/or/not、if/elif/else、for/range（含头不含尾）、while 与变量更新、累加/计数/筛选、代码追踪、常见错误（比较运算符误用、边界、缩进、循环变量未更新、输出位置）及调试（输出中间结果、测试数据）均有落点；未出现递归、函数定义、异常处理、OOP、GUI、break/continue 或复杂嵌套优化；07 的“嵌套”限于分支/循环的简单嵌套追踪，不涉复杂度优化；数据规模小。
- MECE：01 运算符、02 分支、03 for、04 while、05 循环模式、06 调试、07 综合；03/04 按循环类型分工，05 是两类循环共用的任务模式，06 聚焦错误与调试，07 为综合迁移，清楚。
- 年级/领域/难度：均为算法与程序；01/03 八年级 basic；02/04/05/06 八年级 standard；07 八、九年级 challenge。07 综合运用分支循环并手工追踪嵌套、补全代码，符合 challenge；其余 standard 合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-it-control-structures-01 比较运算符与逻辑运算 | verified（I-03 已关闭）：==、!=、>、<、>=、<= 与 and/or/not 的真值规则、not>and>or 优先级均正确；KP2 已限定“在条件判断中”，KP3 已改为“比较运算的结果是布尔值；当 and、or、not 的操作数为布尔值时，逻辑运算的结果也是 True 或 False”，与 Python 3 实测一致 |
| jfine-it-control-structures-02 if、elif 与 else 分支 | verified；条件成立执行/否则跳过、elif 顺序判断且后续不再判断、缩进与冒号、else 配对等均正确 |
| jfine-it-control-structures-03 for 循环与 range() | verified（N-IT-03 已采纳）；KP1 已写明 n 为非负整数；range(n) 取 0..n-1（n 次）、range(start,stop) 默认步长 1 且 start 不小于 stop 时为空、负步长递减、range(1,5) 反例均正确 |
| jfine-it-control-structures-04 while 循环与循环条件 | verified；条件为真执行、回判、条件为假退出、修改变量避免死循环、初值不成立时零次执行均正确 |
| jfine-it-control-structures-05 累加、计数与条件筛选 | verified；total=0/count=0 初值、循环内 if 筛选、输出语句在循环内/外的区别及缩进反例均正确 |
| jfine-it-control-structures-06 常见错误与程序调试 | verified；比较运算符误用、边界不当、缩进、循环变量未更新、输出中间结果、最小/边界/典型/特殊数据测试均正确 |
| jfine-it-control-structures-07 分支循环程序的综合应用 | verified；外层每轮/内层分支分析、输入输出与条件设计、手工运行核对；外层/内层次数混淆、漏缩进等反例正确；challenge 合理，未涉 break/continue、函数或复杂度优化 |

### 3.5 jext-it-data-structures（列表、字符串与模块化，6/6）

- 覆盖：列表创建/索引/遍历（01）、列表方法与 len/sum（02）、字符串索引/切片/不可变（03）、字符串方法与文本处理（04）、函数定义/参数/返回值（05）、模块化与代码复用（06）；keyPoints 1–6 全部覆盖（1→01/03；2→02；3→03/04；4→05；5→06；6→05/06）。
- scope/keyPoints/avoid 一致性：0 起始索引、负索引、切片含头不含尾、append/insert/remove/pop、len/sum、upper/lower/strip/replace/split/startswith、字符串不可变、def/参数/return/调用、import 标准库、封装与复用均有落点；未考列表推导式、嵌套列表复杂操作、生成器、装饰器、OOP、递归、异常、文件读写、第三方库或复杂度；`import math` / `math.sqrt` 属标准库基础用法。
- MECE：01 列表基础、02 列表方法、03 字符串基础、04 字符串方法、05 函数、06 模块化；列表与字符串各分“索引/切片/不可变”和“方法/函数”两层，函数与模块化按“定义/调用”与“组织/复用”分工，清楚。
- 年级/领域/难度：均为算法与程序；01 八年级 basic；02–04 八年级 standard；05 八、九年级 standard；06 九年级 challenge。06 需理解模块化价值、用 import 调用标准库、重构重复代码并检查调用处，属评价/迁移，challenge 合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-it-data-structures-01 列表的创建、索引与遍历 | verified；方括号/逗号/元素类型可不同、0 起始与负索引、for 遍历元素而非下标、a[1] 与 -1 反例均正确 |
| jfine-it-data-structures-02 列表常用方法与函数 | verified；append/insert/remove/pop 语义、len/sum、原地修改返回 None、remove 与 pop 混淆等均正确 |
| jfine-it-data-structures-03 字符串索引、切片与不可变性 | verified；索引/负索引、s[start:stop:step]、含头不含尾、s[0]="A" 报错、upper/replace 返回新串均正确 |
| jfine-it-data-structures-04 字符串常用方法与文本处理 | verified；upper/lower/strip/replace、split 返回列表、startswith、strip 只去首尾空白、方法不改变原串均正确 |
| jfine-it-data-structures-05 函数的定义、参数与返回值 | verified；def 与缩进、实参按位置传参、return 结束函数并返回、无 return 得 None、调用时才执行、return 与 print 区分均正确 |
| jfine-it-data-structures-06 模块化与代码复用 | verified；函数/模块封装、复用/维护/测试/协作、import math 与 math.sqrt、提取重复逻辑并检查调用处；challenge 合理 |

### 3.6 jext-it-network（互联网、IP 地址与网络协议，6/6）

- 覆盖：互联网组成与作用（01）、IPv4（02）、IPv6（03）、IP 寻址与数据包传输（04）、域名与 DNS（05）、协议分工与故障诊断（06）；keyPoints 1–6 全部覆盖（1→02；2→03；3→04；4→05；5→04；6→04–06）。
- scope/keyPoints/avoid 一致性：IPv4 32 位、四组 0–255、英文句点；IPv6 128 位、十六进制冒号分隔、地址空间优势；IP 标识位置/寻址；路由器逐包选路；数据包不同路径、故障绕行、按序重组；域名/DNS/访问网站过程；HTTP/HTTPS、TCP/IP 分工、直接 IP 可访问而域名不可访问的诊断均有落点；未考子网划分、掩码、网关、端口、MAC、OSI、路由算法、报文格式、DNS 记录类型、IP 逐位换算；未涉及具体运营商/网站/设备/真实地址；无扫描/入侵/绕过内容；无拓扑图依赖。
- MECE：01 互联网组成、02 IPv4、03 IPv6、04 IP/数据包、05 域名/DNS、06 协议与诊断；02/03 按协议版本分工，04/06 分别聚焦数据包传输与协议职责/故障判断，05/06 在 DNS 诊断上有自然衔接但不重复。
- 年级/领域/难度：均为网络与安全；01–03 八年级 basic；04–05 八年级 standard；06 八、九年级 challenge。06 需区分 HTTP/HTTPS、IP/TCP 并结合现象提出 DNS 诊断，属综合判断，challenge 合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-it-network-01 互联网的组成与作用 | verified；网络互联、共同协议、终端/路由器/交换机、服务与用网规则；把互联网当某台服务器、把路由器当终端等反例正确 |
| jfine-it-network-02 IPv4 地址的格式与判断 | verified；32 位、点分十进制四组 0–255、英文句点；256、3 组、中文句点等反例正确 |
| jfine-it-network-03 IPv6 地址与地址空间 | verified；128 位、远大于 IPv4、十六进制冒号分隔、地址数量优势；128 误记 64/32、混用句点等反例正确；未要求复杂换算 |
| jfine-it-network-04 IP 地址寻址与数据包传输 | verified（N-IT-06 保留为非阻塞）；IP 标识位置、数据包分组、路由器逐包选路、不同路径/故障绕行/到达后按序重组；同路径与到达顺序一致的反例正确 |
| jfine-it-network-05 域名与 DNS 解析 | verified；域名便于记忆、DNS 解析为 IP、浏览器连接服务器、访问网站步骤、一个域名可对应多个地址；DNS 与网页传输混淆的反例正确 |
| jfine-it-network-06 协议分工与网络故障诊断 | verified；HTTP 网页传输、HTTPS 加密、降低窃听/篡改风险、TCP 可靠传输（确认/重发）、IP 寻址与选路、DNS 故障判断；HTTPS 仅前缀、TCP/IP 职责颠倒等反例正确；challenge 合理 |

### 3.7 jext-it-security（密码、加密与网络安全，6/6）

- 覆盖：强密码与账号管理（01）、验证码与二次验证（02）、加密/解密/简单规则（03）、HTTPS 与公共网络（04）、网络诈骗与安全习惯（05）、账号异常处置与责任（06）；keyPoints 1–6 全部覆盖（1→01；2→03；3→03；4→02/04/05；5→04/05；6→06）。
- scope/keyPoints/avoid 一致性：强密码、不同网站不同密码、不共用账号/不透露密码验证码；明文/密文/加密/解密/密钥；凯撒移位、数字运算后倒序、回绕、古典密码局限；HTTP/HTTPS、公共 WiFi 风险；钓鱼/虚假中奖或客服/陌生链接/二维码；系统更新、官方下载、必要权限；账号异常改密、检查复用密码、联系官方、告知家长老师、不越权；均有落点。未考 AES/RSA/哈希/数字签名/密钥交换；未提供漏洞利用、破解、钓鱼制作、绕过登录等操作；未规定具体密码长度/更换周期；未涉及真实网站/账号/事件；明确简单密码只用于教学且安全性有限。
- MECE：01 密码、02 验证码/二次验证、03 加密原理与规则、04 传输安全、05 诈骗识别与习惯、06 异常处置与责任；01/02 按认证因素分工，03/04 按“加密概念/简单规则”与“HTTPS/公共网络实践”分工，05/06 按预防与事后处置分工，清楚。
- 年级/领域/难度：均为网络与安全；01/02 八年级 basic；03–05 八、九年级 standard；06 九年级 challenge。06 需综合改密止损、检查复用密码、官方渠道、告知家长老师与合法边界，属综合判断/评价，challenge 合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-it-security-01 强密码与账号密码管理 | verified；长度/字符组合/避开个人信息、不同网站不同密码、不透露密码验证码、不共用账号、公共设备不保存登录；生日加数字、多站复用等反例正确；未写具体长度或更换周期 |
| jfine-it-security-02 验证码与二次验证 | verified；验证码确认本人/授权设备、二次验证增加短信/验证器因素、任何索要验证码均应拒绝并官方核实；把验证码告诉“客服”、设置复杂密码就不需要二次验证等反例正确 |
| jfine-it-security-03 加密、解密与简单密码规则 | verified；明文/密文/密钥、凯撒移位加密/解密反向/越界回绕、数字运算后倒序、古典规则仅教学且安全性有限、加密不能保证不丢失；同向移位、z 后移不回绕、绝对安全等反例正确 |
| jfine-it-security-04 HTTPS 与公共网络传输安全 | verified；HTTPS 加密传输、HTTP 不加密、不在 HTTP 页面或公共 WiFi 提交敏感信息、公共 WiFi 可能被搭建/监听、确认来源/关闭自动连接；只看网页能打开等反例正确；与锚点 keyPoint 5 一致 |
| jfine-it-security-05 网络诈骗识别与安全用网习惯 | verified；钓鱼信息特征、不点不明链接/二维码/附件、官方渠道核实、官方商店/官网下载、及时更新、只授予必要权限；看“官方/中奖”就信、随意授予通讯录/相册权限等反例正确 |
| jfine-it-security-06 账号异常处置与网络安全责任 | verified；异常/泄露后改密、检查复用密码、联系官方、保留证据、告知家长老师、不越权/不传播破解攻击方法；隐瞒、使用代查/破解服务等反例正确；challenge 合理 |

### 3.8 jext-it-intelligent-systems（物联网、人工智能与信息社会责任，6/6）

- 覆盖：物联网含义与典型应用（01）、感知/传输/处理/控制与传感器/执行器（02）、人工智能与机器学习（03）、AI 生成内容识别与核实（04）、智能应用隐私保护（05）、伦理边界与责任（06）；keyPoints 1–6 全部覆盖（1→01–02；2→03；3→04；4→05；5→06；6→04/06）。
- scope/keyPoints/avoid 一致性：物联网概念/应用/过程/传感器/执行器；AI 应用、数据与模型、训练数据数量/多样性/标注质量、输出误差与局限；AI 生成图片/语音/视频的可信度、官方/交叉核实、不造谣不信谣不传谣；合法、正当、必要、诚信原则、知情同意、最小必要、不公开他人信息、过度收集/强制授权的应对；人脸识别/课堂行为分析/智能推荐的数据来源、准确性、算法偏差、标签化、人格尊严；AI 工具的知识产权/肖像/身份/虚假信息与法律伦理；均有落点。未考 MQTT/NB-IoT、传感器参数、网络拓扑、神经网络结构、深度学习数学、具体 AI 产品/新闻、真实个人/学校/企业隐私案例；未把 AI 写成万能或必然可靠；未提供规避管理、侵犯隐私或制假的操作方法。
- MECE：01 物联网含义/应用、02 过程/器件、03 AI/ML、04 AI 内容核实、05 隐私、06 伦理边界；01/02 按“是什么/怎么运行”分工，03/04 按“原理/内容辨别”分工，05/06 按“个人信息保护/应用边界与责任”分工，清楚。
- 年级/领域/难度：01 八、九年级 basic（物联网与人工智能）；02/03 九年级 standard（物联网与人工智能）；04/05 九年级 standard（信息社会责任）；06 九年级 challenge（信息社会责任）。04–06 归入“信息社会责任”合理；06 需评价数据来源、准确性、算法偏差、标签化与人格尊严并提出建议，属评价类 challenge；01 为 basic、02/03 为 standard，难度梯度合理。
- 逐点核对：

| 细点 | 核对结果 |
|---|---|
| jfine-it-intelligent-systems-01 物联网的含义与典型应用 | verified；物与物/物与人连接、传感器/网络/处理/控制、智能家居/智慧农业/智慧交通、感知与协同；物联网=互联网、只用于家庭等反例正确 |
| jfine-it-intelligent-systems-02 感知、传输、处理与控制过程 | verified；传感器采集温度/湿度/光照并转信号、网络传输、处理判断、执行器开关/加热/调速、自动浇花流程；传感器/执行器混淆、漏处理环节等反例正确 |
| jfine-it-intelligent-systems-03 人工智能与机器学习的基本思想 | verified；语音/图像/推荐/翻译、数据训练模型、数量/多样性/标注质量、输出非总正确；机器天生聪明、数据越多越好等反例正确；未神化 AI |
| jfine-it-intelligent-systems-04 AI 生成内容的识别与核实 | verified；AI 可生成逼真图片/语音/视频、换脸/拟声需官方或多源核实、AI 伪造声音影像诈骗违法、借钱转账当面/电话核实、不造谣不信谣不传谣；有图即真、立刻转发等反例正确；无真实个案 |
| jfine-it-intelligent-systems-05 智能应用中的隐私保护 | verified；智能音箱/摄像头/可穿戴采集语音/图像/位置、告知用途并同意、只收集必要信息、不公开他人信息、过度收集/强制授权的应对；随意上传、全部授权等反例正确；与 summary 的合法/正当/必要/诚信原则一致 |
| jfine-it-intelligent-systems-06 智能应用的伦理边界与责任 | verified；数据来源/准确性/算法偏差/标签化、课堂行为分析与人脸识别的知情同意/人格尊严、AI 工具尊重知识产权/肖像/不冒用身份/不制假、侵权时告知家长老师；技术越先进越好、AI 恶搞他人等反例正确；challenge 合理 |

## 4. 写手自报边界独立评估

1. **HTTPS 在 network 与 security 的分层——接受。** 两个锚点的 scope 都明确要求 HTTP/HTTPS：`network-06` 从协议功能出发，比较 HTTP 与 HTTPS、说明 TCP/IP 分工，并用于 DNS 故障诊断，定位为 challenge；`security-04` 从安全行为出发，要求识别 HTTPS、不在 HTTP 页面/不可信公共网络提交敏感信息、认识公共 WiFi 风险，定位为 standard。两者共享“HTTPS 加密传输”这一最小事实，但一为协议与诊断、一为安全习惯与风险应对，重点和难度不同，未出现同义重复。
2. **“最小必要”在 security 与 intelligent-systems 的分工——接受。** 两锚点 scope 均含“最小必要”：`security-05` 落在软件安装与权限授予（官方渠道、及时更新、只授予与功能相关的必要权限），属安全用网习惯；`intelligent-05` 落在智能设备和 AI 应用中的个人信息收集与使用（告知用途、取得同意、只收集实现功能所必需的信息、最小必要原则、不过度收集），属个人信息保护。前者是“权限”，后者是“信息收集与使用”，与两锚点各自 scope 对应；共同点仅是最小化原则，不构成重复设点。
3. **challenge 落点与难度——接受。** 全分类 7 个 challenge：`algorithm-06`（分支循环综合追踪）、`algorithm-07`（简单情境算法设计与边界检查）、`control-07`（嵌套分支循环程序综合与补全）、`data-structures-06`（模块化、import、提取重复逻辑并检查调用）、`network-06`（HTTP/HTTPS、TCP/IP 分工与 DNS 诊断）、`security-06`（账号异常处置与合法边界）、`intelligent-06`（智能应用伦理边界与责任）。它们分别对应“综合追踪/设计迁移/评价与责任”，符合 challenge 定义；`data-encoding` 与 `programming-basics` 作为基础锚点未设 challenge，未把高中算法复杂度、加密算法或神经网络数学下沉来制造难度。各 challenge 的年级（八或九年级）与内容匹配，未见仅因篇幅长或术语多而虚标 challenge。
4. **流程图符号通用画法——接受。** `algorithm-03` 采用起止框圆角矩形、处理框矩形、判断框菱形、输入输出框平行四边形、流程线带箭头，判断框一入口、“是/否”两出口，属教材与 ISO 常用画法（起止框也常见椭圆/跑道形，圆角矩形是常见变体）；全部用文字描述符号与方向关系，无图片依赖，符合锚点 `avoid`“流程图题均用文字完整描述执行流程，不依赖图形”。

## 5. 问题清单（I-01～I-03 均已修订关闭）

以下为初次核对发现的问题及修订后的关闭情况；逐项复核见第 7 节。

| 编号 | 分类/锚点 | 细点 id | 严重度 | 问题 | 修订建议 | 状态 |
|---|---|---|---|---|---|---|
| I-01 | 信息科技 / jext-it-algorithm-flowchart | jfine-it-algorithm-flowchart-05 | 中 | KP1“循环结构……条件成立时重复执行循环体，不成立时退出循环”只适用于当型循环；KP2 引入“直到型循环先执行一次循环体再判断条件”，却未说明直到型的退出条件。按通行教材定义，直到型是“先执行一次循环体，再判断条件，条件不成立时继续循环、条件成立时退出”；现文容易让学生误以为直到型也只是“条件成立继续、不成立退出”，只是判断位置不同。另 commonMistakes 中“忽略‘含头不含尾’或边界判断”把 Python `range()` 的规则移植到流程图/伪代码循环，流程图应按循环条件和边界逐轮核对。 | 建议把 KP1、KP2 改写为：①“当型循环先判断条件，条件成立时执行循环体，不成立时退出循环。”②“直到型循环先执行一次循环体，再判断条件，条件不成立时继续循环，条件成立时退出循环。”KP3（核对最后一次是否执行与退出时条件取值）保留；commonMistakes 改为“忽略循环条件或边界判断，把循环次数多算或少算一次”（或“把循环终止条件看错”）。若作者采用“条件＝继续循环的条件”的约定，需在 KP1 明确说明，避免与通行“直到条件成立退出”的约定冲突；总条数保持 ≤4。 | 已关闭（复核通过） |
| I-02 | 信息科技 / jext-it-programming-basics | jfine-it-programming-basics-06 | 低 | KP2“优先级从高到低为乘方、乘除与整除取余、加减，同级从左到右，有括号先算括号”中“同级从左到右”对 Python 3 的 `**` 不成立：`**` 右结合（实测 `2**3**2` 为 512，而非按左到右的 64）；此外一元负号优先级低于 `**`（实测 `-2**2` 为 -4）。作为通用运算顺序规则表述不准确。 | 建议改为“优先级从高到低为乘方、乘除与整除取余、加减；同级从左到右（乘方连续运算从右往左）；有括号先算括号”，或明确“本阶段只考单个乘方，不考连续乘方/一元负号与乘方的组合”。如不想增加复杂度，至少给“同级从左到右”加“乘方除外”的限定。 | 已关闭（复核通过） |
| I-03 | 信息科技 / jext-it-control-structures | jfine-it-control-structures-01 | 低 | KP3“比较运算和逻辑运算的结果是布尔值 True 或 False”在 Python 3 中只对比较运算、`not` 以及布尔操作数的 `and/or` 成立；`and/or` 返回操作数之一（实测 `3 and 5` 为 5、`0 or 7` 为 7），并非总是 True/False。该表述在“条件判断”的课堂语境下可按真/假理解，但作为 Python 语义的一般规则不准确。 | 建议改为“比较运算的结果是布尔值 True 或 False；条件判断中的 and/or/not 按真值规则组合（本阶段以比较表达式或布尔值作为操作数）”，或“当操作数为布尔值时，逻辑运算的结果为 True 或 False”。不必引入短路求值/操作数返回等进阶内容，只需避免“逻辑运算结果总是布尔值”的绝对表述。 | 已关闭（复核通过） |

## 6. 非阻塞核对备注（处理情况）

以下为初次核对时的表述/可优化项，均不构成 issue；修订后处理情况如下：

- N-IT-01（保留为非阻塞）`jfine-it-data-encoding-02` 十进制↔十六进制未单列步骤，仍可由二进制中转；考法已提及互化，接受。
- N-IT-02（已采纳）`jfine-it-data-encoding-02` KP3 已改为“非负整数转二进制可用‘除 2 取余、逆序排列’法”，与 summary 和 avoid 一致。
- N-IT-03（已采纳）`jfine-it-control-structures-03` KP1 已写明“n 为非负整数”；KP2 还补充了“start 不小于 stop 时为空”，与 range() 语义一致。
- N-IT-04（保留为非阻塞）`jfine-it-programming-basics-02`“变量名只能由英文字母、数字和下划线组成”仍为教学简化；与 avoid“不考中文变量名等 Unicode 标识符边缘情况”一致，接受。
- N-IT-05（保留为非阻塞）`jfine-it-algorithm-flowchart-03`“起止框用圆角矩形”属通用画法（椭圆/跑道形也常见），接受。
- N-IT-06（保留为非阻塞）`jfine-it-network-04`“到达后再按序重组”由 `network-06` 的 TCP 可靠传输承接，接受。

## 7. 修复与复核

- 2027-01-01 初次核对：逐点核对 8 锚点/51 细点，发现 I-01～I-03 并向负责人回报，两份记录先记“待修订”；未修改任何 part。
- 2027-01-01 修订后复核：原作者 outline-w-it 完成修订，本验证者重新读取 `jext-it-algorithm-flowchart.json`、`jext-it-programming-basics.json`、`jext-it-control-structures.json`、`jext-it-data-encoding.json` 的修订点，并逐条核对：
  - I-01（algorithm-flowchart-05）：KP 已改为 4 条：①条件用于决定是否继续；②当型先判断，成立执行、不成立退出；③直到型先执行一次再判断，不成立继续、成立退出；④追踪先分类型再核对先后与边界。summary/examFocus/commonMistakes/aliases 同步更新；“含头不含尾”改为“循环条件或边界判断”，并补“当型/直到型混淆”反例。与通行教材定义一致，未新增超纲内容。关闭。
  - I-02（programming-basics-06）：KP2 已补“同级运算从左到右，但连续乘方从右往左算”；examFocus 与 commonMistakes 同步补“连续乘方”说明与 2**3**2=512（误算 64 为反例）。经 Python 3.13.4 实测 2**3**2=512，修订正确；一元负号优先级不属本卡列举的二元运算符范围，未纳入，不构成未关闭问题。关闭。
  - I-03（control-structures-01）：KP2 已限定“在条件判断中”，KP3 已改为“比较运算的结果是布尔值；当 and、or、not 的操作数为布尔值时，逻辑运算的结果也是 True 或 False”；summary 同步为“组合布尔条件”。经 Python 3.13.4 实测 3 and 5=5、0 or 7=7（非布尔操作数不保证返回布尔值），限定后表述准确。关闭。
  - 非阻塞备注：N-IT-02、N-IT-03 已采纳；N-IT-01、N-IT-04、N-IT-05、N-IT-06 保留为非阻塞，不影响结论。
- 复核时重新运行 `node outline/tools/validate-outline.mjs --only=jext-english,jext-it`：PASS（0 error / 0 warning）；信息科技仍为 8/8 锚点、51/51 细点，难度分布 basic 18 / standard 26 / challenge 7，与修订前一致。
- 复核未发现修订引入的新实质问题；全部 51 个细点逐点复核为 verified，I-01～I-03 全部关闭，无未关闭 issue。（非阻塞备注 N-IT-01、N-IT-04～N-IT-06 保留于第 6 节，不构成 issue。）

## 8. 结论

结论：**通过（全部细点 verified，无未关闭 issue）**

---

## 增量复核（2027-01-01 第一轮持续补充）

- 验证者：verify-r6-it-pe（独立验证子代理，未参与本轮起草、合并、范围同步与校验器编写）
- 日期：2027-01-01
- 分类：信息科技（`jext-it`）
- 范围：本轮新增 5 个细点：`jfine-it-data-structures-07`、`jfine-it-data-structures-08`、`jfine-it-algorithm-flowchart-08`、`jfine-it-network-07`、`jfine-it-intelligent-systems-07`；scope 同步锚点 3 个：`jext-it-algorithm-flowchart`、`jext-it-network`、`jext-it-intelligent-systems`；`jext-it-data-structures` 本轮未改 scope。

### 方法与依据

1. 通读 `EXPANSION-GUIDE.md`（v1.1）、`AUTHORING-GUIDE.md`、`outline-plan.json`、最新 handoff（73 个新增点 / 47 个 scope 同步）、`EXPANSION-SCOPE-SYNC.md`、`BREADTH-AUDIT.md`、`SUMMARY.md`，并完整读取 `jext-it` 全部 8 份 part 的既有 51 点与新增 5 点（共 56 点）。
2. 依据 2022 年义务教育信息科技课程标准与现行初中信息科技教材/教学指南核对知识内容；用本机 Python 3.13.4 实测 `sort/sorted/reverse/max/min`、`find/count/join`、`split/join` 及枚举例题的行为，核对返回值、原地/新列表语义与边界。网络与 AI 伦理内容核对域名层级、URL 组成、DNS 与推荐/信息茧房表述是否审慎、是否依赖特定平台或版本。
3. 只读运行 `node outline/tools/validate-outline.mjs --only=jext-it,jext-pe`（PASS，0 error / 0 warning）；对照 `before/fine-points.json` 全量深比较旧 1004 点，核对新增 73 点与 handoff、parts/fine-points 一致性；对照 `before/taxonomy.json` 核对 47 个 scope 同步与其余元数据；对照 `hash-before-expansion.json` 核对冻结层哈希。

### 逐点结论（5/5 通过）

| 细点 ID | 结论 | 核对要点 |
|---|---|---|
| `jfine-it-data-structures-07` 列表排序、反转与最值 | 通过 | `a.sort()` 原地升序返回 None、`a.sort(reverse=True)` 降序、`sorted(a)` 返回新列表且原列表不变、`a.reverse()` 原地反转返回 None、`max()/min()` 求最值；元素需可比较；原地修改与返回新列表的区分准确，已实测。 |
| `jfine-it-data-structures-08` 字符串查找、计数与拼接 | 通过 | `find()` 返回首次出现索引、找不到返回 -1；`count()` 找不到返回 0；分隔符 `.join()` 仅连接字符串元素、原列表不变；`split()` 与 `join()` 对象类型、方法不改变原字符串均准确，已实测。 |
| `jfine-it-algorithm-flowchart-08` 枚举法设计简单算法 | 通过 | 枚举对象与全部可能取值、逐一检验、保留满足条件解、范围不重复、循环加分支/流程图或伪代码表达、合理缩小范围减少检验次数均准确；鸡兔同笼、百钱买鸡、水仙花数属熟悉情境，未涉递归、复杂度证明或具体语言语法。 |
| `jfine-it-network-07` 域名层级与 URL 组成 | 通过 | 域名从右向左层级升高、`www.example.com` 中 `com` 为顶级域名、常见 gTLD/ccTLD 举例、URL 的协议/域名（主机名）/路径、域名先经 DNS 解析为 IP 再请求资源均准确；使用保留示例域名，不涉及真实网站、端口或子网等 `avoid` 排除项。 |
| `jfine-it-intelligent-systems-07` 智能推荐与信息茧房 | 通过 | 以浏览、点赞、停留等行为数据推测兴趣、个性化推荐便利与局限、信息茧房对观点接触的影响、主动搜索/多来源核实/调整设置等应对、平台算法与设置责任均审慎；未点名具体平台，未神化或绝对化 AI，未提供规避管理或侵犯隐私的操作。 |

### scope 同步复核

- 全库 47 个 scope 同步锚点与 handoff 一致：除 `scope` 外所有元数据（id、title、summary、keyPoints、avoid、aliases、v1Links 等）0 变化；生成 `extension/taxonomy.json` 与 134 个源锚点 0 差异。
- IT 3 个追加句均为单句、只覆盖本轮新增点：`algorithm-flowchart` 追加“考查用枚举法确定枚举对象与范围、逐一检验条件并设计简单算法”；`network` 追加“考查域名的层级结构与常见顶级域名，以及 URL 中协议、域名和路径等组成”；`intelligent-systems` 追加“考查个性化推荐依据行为数据形成兴趣画像，认识信息茧房的成因、风险与应对”。均能追溯到 2022 课标或现行教材，未扩成整块新内容。
- `jext-it-data-structures` 未改 scope：两个新点位于旧 scope “列表常用方法（如 append、insert、remove、pop）、常用函数（如 len、sum）”“字符串常用方法（如 upper、lower、strip、replace、split、startswith）”的开放列举，以及锚点 keyPoints “……等”“掌握字符串常用方法”的范围内；`avoid` 未排除排序/反转/最值或查找/计数/拼接，无需追加 scope。
- PE 两锚点 scope 在重建后的 `extension/taxonomy.json`、`extension/points/jext-pe-*.md` 中已同步；本记录 PE 部分详细复核。

### 旧点与题库未改核对

- 旧 1004 点逐点深比较：0 缺失、0 字段变化；当前 1077 点 = 旧 1004 + 本轮 73 新增，新增点均与 handoff 及 part 一致；IT 类旧点 51 个前缀与内容保持不变，新增 5 点后为 56 点，8 个锚点全部 ≤10（最大 8）。全库 134 锚点均 ≤10，ID 连续。
- IT/PE 共 12 份 part 与 `fine-points.json` 一致，旧 part 内容未被改写；9 个新点 10 字段、长度、年级/领域/难度、别名均通过检查；无占位词、外链、Markdown/题目答案痕迹。
- 扩展层 134 个 point 题库文件 / 670 题；`extension/bank/**`、`graph/**`、v1 各工作区、旧 `extension/reports/verification/**` 的 SHA-256 与 `hash-before-expansion.json` 一致；扩展层只读校验 PASS（0 error，134/134，670 题）；`extension/reports/VALIDATION.md` 重建后仍为 PASS/134/670。

### 问题

- 无阻塞问题，无未关闭 issue。
- 非阻塞备注（保留供命题/后续维护参考，不影响逐点通过）：① `jfine-it-data-structures-08` “count() 返回子串出现次数”为初中常见简化，Python 实际为非重叠计数（实测 `"aaa".count("aa")==1`）；涉及重叠子串的题目宜避开或注明“不重叠”。② `jfine-it-algorithm-flowchart-08` 的百钱买鸡、水仙花数均有多个合法解（实测各 4 个）；为落实锚点 `avoid` 的“结果唯一”，命题应明确输出全部解/解的个数及固定顺序；卡片本身未声称唯一解。③ `jfine-it-intelligent-systems-07` 的“兴趣画像”出现在 scope 与 examFocus，keyPoints 以“推测兴趣”表述，概念已覆盖，属术语对齐的可选优化。

结论：通过（本轮新增 5 个细点逐点 verified，scope 同步、旧点与题库核对通过，无未关闭 issue）
