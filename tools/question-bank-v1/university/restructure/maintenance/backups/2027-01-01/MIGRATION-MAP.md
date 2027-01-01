# 旧知识点与旧题迁移映射（方案）

> 状态：归属方案，不是迁移结果；旧目录尚未改动。迁移时要重新核对题干、答案、解析与目标考点的匹配。

## 1. 总览

- 旧知识点 **109** 个，旧题 **404** 道；全部给出且仅给出一次目标考点映射。
- 新方案共 **949** 个考点，其中 **309** 个有旧题可迁，**640** 个需新写。
- 同一个旧点可以按题拆到多个新考点；一个旧点下的旧题全部保留，题号不改内容、只在新结构中重新定位。

## 2. 按组统计

| 组 | 方向/课程 | 课程 | 章 | 考点 | 旧点 | 旧题 | 需新写考点 |
|---|---|---:|---:|---:|---:|---:|---:|
| A | 数学 | 3 | 21 | 47 | 19 | 71 | 16 |
| B1 | 计算机科学 | 5 | 33 | 80 | 10 | 35 | 53 |
| B2 | 电子信息 | 5 | 40 | 71 | 5 | 19 | 53 |
| C1 | 经济学、金融学 | 5 | 29 | 66 | 17 | 60 | 28 |
| C2 | 会计与财务管理、管理学 | 5 | 38 | 72 | 9 | 35 | 40 |
| D1 | 心理学 | 5 | 32 | 70 | 8 | 28 | 48 |
| D2 | 教育学 | 4 | 40 | 62 | 5 | 19 | 45 |
| E1 | 法学 | 5 | 29 | 71 | 4 | 16 | 56 |
| E2 | 生物学 | 7 | 37 | 105 | 8 | 28 | 78 |
| F | 临床医学 | 6 | 50 | 83 | 5 | 20 | 63 |
| G | 英语、机械工程 | 5 | 33 | 68 | 10 | 38 | 38 |
| H1 | 思想政治理论 | 6 | 49 | 65 | 4 | 16 | 49 |
| H2 | 材料与化学 | 6 | 35 | 89 | 5 | 19 | 73 |

## 3. 按旧工作区的逐点映射

### ky-math

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-math-integral-ode-series` | 一元积分学、微分方程与无穷级数 | 4 | `math-calculus-12` 高等数学·不定积分与定积分的计算（1 题）<br>`math-calculus-15` 高等数学·一阶微分方程与可降阶微分方程（1 题）<br>`math-calculus-16` 高等数学·二阶常系数线性微分方程（1 题）<br>`math-calculus-23` 高等数学·数项级数敛散性判别（1 题） |
| `ky-math-limits-differential` | 极限、连续与一元微分学 | 4 | `math-calculus-03` 高等数学·未定式：洛必达法则与泰勒展开（1 题）<br>`math-calculus-10` 高等数学·微分中值定理与函数性态（3 题） |
| `ky-math-linear-algebra` | 线性代数 | 4 | `math-linear-algebra-05` 线性代数·向量组的线性相关性与极大无关组（1 题）<br>`math-linear-algebra-07` 线性代数·特征值与特征向量（1 题）<br>`math-linear-algebra-08` 线性代数·相似对角化与实对称矩阵（1 题）<br>`math-linear-algebra-09` 线性代数·二次型及其标准形（1 题） |
| `ky-math-multivariable` | 多元函数微积分与空间解析几何 | 4 | `math-calculus-18` 高等数学·多元函数微分学：偏导数、全微分与复合/隐函数求导（1 题）<br>`math-calculus-19` 高等数学·多元函数极值与条件极值（1 题）<br>`math-calculus-20` 高等数学·二重积分及其计算（1 题）<br>`math-calculus-22` 高等数学·曲线积分与曲面积分（数一）（1 题） |
| `ky-math-probability-statistics` | 概率论与数理统计 | 4 | `math-probability-statistics-02` 概率论与数理统计·全概率公式与贝叶斯公式（1 题）<br>`math-probability-statistics-06` 概率论与数理统计·随机变量函数的分布（1 题）<br>`math-probability-statistics-08` 概率论与数理统计·协方差、相关系数与独立性（1 题）<br>`math-probability-statistics-11` 概率论与数理统计·点估计：矩估计、最大似然估计与估计量评价（1 题） |

### ky-math-limits

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-math-limits-closed-interval` | 闭区间上连续函数的性质 | 4 | `math-calculus-08` 高等数学·闭区间上连续函数的性质（4 题） |
| `ky-math-limits-concept-properties` | 极限的概念与性质 | 4 | `math-calculus-01` 高等数学·极限的概念与性质（4 题） |
| `ky-math-limits-continuity` | 连续、间断点与参数讨论 | 4 | `math-calculus-07` 高等数学·连续、间断点与参数讨论（4 题） |
| `ky-math-limits-elementary` | 极限计算：等价无穷小、有理化与因式分解 | 4 | `math-calculus-02` 高等数学·极限计算：等价无穷小、有理化与因式分解（4 题） |
| `ky-math-limits-existence` | 极限存在性证明与综合应用 | 4 | `math-calculus-06` 高等数学·极限存在性证明与综合应用（4 题） |
| `ky-math-limits-indeterminate` | 未定式：洛必达法则与泰勒展开 | 4 | `math-calculus-03` 高等数学·未定式：洛必达法则与泰勒展开（4 题） |
| `ky-math-limits-infinitesimal` | 无穷小与无穷大及其比较 | 4 | `math-calculus-04` 高等数学·无穷小与无穷大及其比较（4 题） |
| `ky-math-limits-integral` | 变限积分、定积分定义与积分型极限 | 4 | `math-calculus-13` 高等数学·变限积分、定积分定义与积分型极限（4 题） |
| `ky-math-limits-sequence` | 数列极限：夹逼、单调有界与递推 | 4 | `math-calculus-05` 高等数学·数列极限：夹逼、单调有界与递推（4 题） |

### uni-math

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `math-bayes` | 贝叶斯定理 | 3 | `math-probability-statistics-02` 概率论与数理统计·全概率公式与贝叶斯公式（3 题） |
| `uni-math-derivative-optimization` | 导数与优化 | 3 | `math-calculus-09` 高等数学·导数与微分的概念、计算与高阶导数（1 题）<br>`math-calculus-10` 高等数学·微分中值定理与函数性态（1 题）<br>`math-calculus-11` 高等数学·导数在最优化与经济中的应用（1 题） |
| `uni-math-hypothesis-testing` | 假设检验 | 3 | `math-probability-statistics-13` 概率论与数理统计·假设检验的基本步骤与两类错误（3 题） |
| `uni-math-limits-continuity` | 极限与连续 | 3 | `math-calculus-07` 高等数学·连续、间断点与参数讨论（2 题）<br>`math-calculus-08` 高等数学·闭区间上连续函数的性质（1 题） |
| `uni-math-matrix-transformation` | 矩阵与线性变换 | 3 | `math-linear-algebra-02` 线性代数·矩阵运算与线性变换（2 题）<br>`math-linear-algebra-06` 线性代数·线性方程组解的结构与求解（1 题） |
| `math-compound-interest` | 复利与指数增长 | 3 | `finance-corporate-02` 公司金融·货币时间价值：复利、终值与现值（3 题） |

### ky-cs

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-cs-computer-networks` | 计算机网络 | 4 | `cs-computer-networks-03` 计算机网络·数据通信基础、编码调制与信道容量（1 题）<br>`cs-computer-networks-08` 计算机网络·IPv4 地址、子网划分与 CIDR（1 题）<br>`cs-computer-networks-13` 计算机网络·TCP 拥塞控制与性能分析（1 题）<br>`cs-computer-networks-14` 计算机网络·域名系统 DNS 与动态主机配置协议 DHCP（1 题） |
| `ky-cs-computer-organization` | 计算机组成原理 | 4 | `cs-computer-organization-02` 计算机组成原理·数制、编码与定点数运算（1 题）<br>`cs-computer-organization-06` 计算机组成原理·Cache 存储器（1 题）<br>`cs-computer-organization-13` 计算机组成原理·指令流水线与冒险（1 题）<br>`cs-computer-organization-16` 计算机组成原理·I/O 控制方式：程序查询、中断与 DMA（1 题） |
| `ky-cs-data-structures-graph-sort` | 数据结构：图、排序与算法分析 | 4 | `cs-data-structures-13` 数据结构·拓扑排序与关键路径（2 题）<br>`cs-data-structures-18` 数据结构·插入排序与交换排序（1 题）<br>`cs-data-structures-20` 数据结构·基数排序、外部排序与排序算法比较（1 题） |
| `ky-cs-data-structures-linear` | 数据结构：线性结构、树与查找 | 4 | `cs-data-structures-05` 数据结构·栈与队列的概念、存储及应用（1 题）<br>`cs-data-structures-10` 数据结构·哈夫曼树与哈夫曼编码（1 题）<br>`cs-data-structures-16` 数据结构·B 树与 B+ 树（1 题）<br>`cs-data-structures-17` 数据结构·散列表（1 题） |
| `ky-cs-operating-systems` | 操作系统 | 4 | `cs-operating-systems-03` 操作系统·进程与线程的基本概念（1 题）<br>`cs-operating-systems-05` 操作系统·处理机调度的概念、指标与典型算法（1 题）<br>`cs-operating-systems-07` 操作系统·死锁与银行家算法（1 题）<br>`cs-operating-systems-10` 操作系统·虚拟内存、页面置换与抖动（1 题） |

### uni-cs

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `tech-algorithm-complexity` | 算法复杂度 | 3 | `cs-data-structures-02` 数据结构·算法与复杂度分析（2 题）<br>`cs-data-structures-14` 数据结构·顺序查找、折半查找与分块查找（1 题） |
| `uni-cs-computer-networks` | 计算机网络基础 | 3 | `cs-computer-networks-02` 计算机网络·网络体系结构、OSI/TCP-IP 模型与封装（1 题）<br>`cs-computer-networks-11` 计算机网络·UDP 与 TCP 基础、复用分用与端口（1 题）<br>`cs-computer-networks-14` 计算机网络·域名系统 DNS 与动态主机配置协议 DHCP（1 题） |
| `uni-cs-data-structures` | 数据结构基础 | 3 | `cs-data-structures-04` 数据结构·链式存储与线性表应用（1 题）<br>`cs-data-structures-05` 数据结构·栈与队列的概念、存储及应用（1 题）<br>`cs-data-structures-17` 数据结构·散列表（1 题） |
| `uni-cs-machine-learning` | 机器学习入门 | 3 | `cs-machine-learning-01` 机器学习·机器学习基本概念与学习范式（1 题）<br>`cs-machine-learning-10` 机器学习·模型评估指标与不平衡数据（1 题）<br>`cs-machine-learning-11` 机器学习·过拟合、偏差-方差与模型选择（1 题） |
| `uni-cs-operating-systems` | 操作系统原理 | 3 | `cs-operating-systems-03` 操作系统·进程与线程的基本概念（1 题）<br>`cs-operating-systems-05` 操作系统·处理机调度的概念、指标与典型算法（1 题）<br>`cs-operating-systems-10` 操作系统·虚拟内存、页面置换与抖动（1 题） |

### ky-ee

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-ee-analog-circuits` | 模拟电子技术 | 4 | `ee-analog-circuits-01` 模拟电子技术·二极管及其基本电路（1 题）<br>`ee-analog-circuits-04` 模拟电子技术·共射放大电路（静态工作点与微变等效分析）（1 题）<br>`ee-analog-circuits-09` 模拟电子技术·反馈类型判断与负反馈作用（1 题）<br>`ee-analog-circuits-11` 模拟电子技术·集成运放线性运算电路（1 题） |
| `ky-ee-communication` | 通信原理与综合应用 | 4 | `ee-communication-03` 通信原理·信道特性、无线信道与信道容量（1 题）<br>`ee-communication-04` 通信原理·线性调制（AM、DSB、SSB）（1 题）<br>`ee-communication-08` 通信原理·二进制数字调制（2ASK、2FSK、2PSK、2DPSK）（1 题）<br>`ee-communication-12` 通信原理·汉明码与线性分组码基础（1 题） |
| `ky-ee-digital-circuits` | 数字电路与数字系统 | 4 | `ee-digital-circuits-02` 数字电子技术·补码、反码与常用编码（1 题）<br>`ee-digital-circuits-07` 数字电子技术·编码器、译码器与数据选择器（1 题）<br>`ee-digital-circuits-09` 数字电子技术·触发器的类型、特性方程与时序特性（1 题）<br>`ee-digital-circuits-11` 数字电子技术·寄存器与计数器（1 题） |
| `ky-ee-signals-systems` | 信号与系统 | 4 | `ee-signals-systems-04` 信号与系统·卷积积分与冲激响应（1 题）<br>`ee-signals-systems-09` 信号与系统·拉普拉斯变换与收敛域（1 题）<br>`ee-signals-systems-10` 信号与系统·连续时间 LTI 系统函数、零极点与稳定性（1 题）<br>`ee-signals-systems-12` 信号与系统·离散时间 LTI 系统函数、零极点与稳定性（1 题） |

### uni-physics

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `uni-physics-circuit-analysis` | 电路分析 | 3 | `ee-circuit-analysis-02` 电路分析·基尔霍夫定律与功率平衡（1 题）<br>`ee-circuit-analysis-03` 电路分析·电阻的串并联、混联与 Y-Δ 等效（2 题） |
| `uni-physics-kinematics-dynamics` | 运动学与动力学 | 3 | `mechanical-theoretical-mechanics-08` 理论力学·质点动力学基本方程（2 题）<br>`mechanical-theoretical-mechanics-09` 理论力学·动量定理与动量守恒（1 题） |
| `uni-physics-stress-strain` | 应力与应变 | 3 | `mechanical-materials-mechanics-01` 材料力学·轴向拉压的轴力、应力与强度条件（1 题）<br>`mechanical-materials-mechanics-03` 材料力学·材料在拉伸与压缩时的力学性能（1 题）<br>`mechanical-materials-mechanics-07` 材料力学·梁的弯曲正应力与抗弯强度（1 题） |
| `uni-physics-thermodynamics-entropy` | 热力学与熵 | 3 | `materials-physical-chemistry-01` 物理化学·热力学基本概念、第一定律与过程计算（1 题）<br>`materials-physical-chemistry-03` 物理化学·卡诺循环、熵与熵增原理（2 题） |

### ky-economics

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-economics-macro-growth-open` | 宏观经济学：AD-AS、失业通胀、增长与开放经济 | 4 | `econ-macroeconomics-08` 宏观经济学·失业、自然失业率与奥肯定律（1 题）<br>`econ-macroeconomics-10` 宏观经济学·菲利普斯曲线与通胀—失业关系（1 题）<br>`econ-macroeconomics-11` 宏观经济学·索洛增长模型与稳态（1 题）<br>`econ-macroeconomics-13` 宏观经济学·汇率、购买力平价与利率平价（1 题） |
| `ky-economics-macro-is-lm` | 宏观经济学：国民收入核算与 IS-LM | 4 | `econ-macroeconomics-01` 宏观经济学·国民收入核算：GDP 与国民收入恒等式（1 题）<br>`econ-macroeconomics-02` 宏观经济学·价格指数、名义与实际变量（1 题）<br>`econ-macroeconomics-05` 宏观经济学·财政政策与挤出效应（1 题）<br>`econ-macroeconomics-06` 宏观经济学·货币政策、政策组合与流动性陷阱（1 题） |
| `ky-economics-micro-demand-consumer` | 微观经济学：需求、供给与消费者行为 | 4 | `econ-microeconomics-03` 微观经济学·弹性、价格管制与税收归宿（2 题）<br>`econ-microeconomics-05` 微观经济学·序数效用、替代效应与收入效应（1 题）<br>`econ-microeconomics-06` 微观经济学·不确定性、风险偏好与信息不对称（1 题） |
| `ky-economics-micro-production-market` | 微观经济学：生产、成本与市场结构 | 4 | `econ-microeconomics-07` 微观经济学·生产理论：短期边际报酬与长期规模报酬（1 题）<br>`econ-microeconomics-09` 微观经济学·完全竞争市场与竞争效率（1 题）<br>`econ-microeconomics-10` 微观经济学·垄断市场、价格歧视与效率损失（1 题）<br>`econ-microeconomics-11` 微观经济学·博弈论与寡头市场（1 题） |
| `ky-economics-micro-welfare-failure` | 微观经济学：一般均衡、福利与市场失灵 | 4 | `econ-microeconomics-13` 微观经济学·要素价格、收入分配与福利衡量（1 题）<br>`econ-microeconomics-14` 微观经济学·一般均衡、帕累托效率与福利经济学（1 题）<br>`econ-microeconomics-15` 微观经济学·外部性、公共物品与微观经济政策（2 题） |

### ky-finance

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-finance-corporate-investment` | 公司金融与投资学基础 | 4 | `finance-corporate-03` 公司金融·资本预算方法：NPV、IRR 与回收期（1 题）<br>`finance-corporate-05` 公司金融·资本成本：CAPM 与 WACC（1 题）<br>`finance-corporate-06` 公司金融·资本结构与 MM 定理（1 题）<br>`finance-investments-04` 投资学·资本资产定价模型（CAPM）（1 题） |
| `ky-finance-markets-institutions` | 金融市场与金融机构 | 4 | `finance-principles-08` 金融学·金融市场体系：货币市场与资本市场（1 题）<br>`finance-investments-07` 投资学·债券定价与到期收益率（2 题）<br>`finance-investments-09` 投资学·股票估值：股利贴现模型与市盈率（1 题） |
| `ky-finance-money-banking` | 货币金融学：货币、信用与利率 | 4 | `finance-principles-01` 金融学·货币职能、信用形式与利率基础（1 题）<br>`finance-principles-02` 金融学·利率计算与费雪效应（1 题）<br>`finance-principles-03` 金融学·利率期限结构与利率风险结构（1 题）<br>`finance-principles-04` 金融学·货币供给、存款创造与货币乘数（1 题） |
| `ky-finance-policy-global` | 货币政策、国际金融与金融风险 | 4 | `finance-principles-07` 金融学·货币政策规则与政策协调（1 题）<br>`finance-principles-10` 金融学·汇率、购买力平价与利率平价（2 题）<br>`finance-principles-12` 金融学·金融风险、宏观审慎与金融稳定（1 题） |

### uni-economics

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `economics-inflation` | 通胀与购买力 | 3 | `econ-macroeconomics-09` 宏观经济学·通货膨胀的衡量、成因与成本（3 题） |
| `economics-marginal-utility` | 边际效用 | 3 | `econ-microeconomics-04` 微观经济学·基数效用、边际效用与消费者均衡（3 题） |
| `economics-opportunity-cost` | 机会成本 | 3 | `econ-microeconomics-01` 微观经济学·稀缺性、机会成本与经济决策（3 题） |
| `economics-supply-demand` | 供需关系 | 3 | `econ-microeconomics-02` 微观经济学·需求、供给与市场均衡（3 题） |
| `uni-economics-corporate-finance` | 公司金融基础 | 3 | `finance-corporate-03` 公司金融·资本预算方法：NPV、IRR 与回收期（2 题）<br>`finance-corporate-05` 公司金融·资本成本：CAPM 与 WACC（1 题） |
| `uni-economics-game-theory` | 博弈论基础 | 3 | `econ-microeconomics-11` 微观经济学·博弈论与寡头市场（3 题） |
| `uni-economics-market-structure` | 市场结构 | 3 | `econ-microeconomics-09` 微观经济学·完全竞争市场与竞争效率（1 题）<br>`econ-microeconomics-10` 微观经济学·垄断市场、价格歧视与效率损失（1 题）<br>`econ-microeconomics-12` 微观经济学·市场结构比较与竞争政策（1 题） |
| `uni-economics-accounting-bookkeeping` | 会计基础与复式记账 | 3 | `accounting-principles-02` 会计学·会计要素、会计等式与计量属性（1 题）<br>`accounting-principles-03` 会计学·会计科目、账户与借贷记账法（2 题） |

### ky-accounting

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-accounting-assets-liabilities` | 资产、负债与所有者权益核算 | 4 | `accounting-principles-05` 会计学·货币资金与应收款项（1 题）<br>`accounting-principles-06` 会计学·存货（1 题）<br>`accounting-principles-08` 会计学·固定资产（1 题）<br>`accounting-principles-09` 会计学·无形资产、投资性房地产与资产减值（1 题） |
| `ky-accounting-finance-management` | 财务管理与管理会计基础 | 4 | `accounting-financial-management-05` 财务管理·资本预算决策指标与投资决策（1 题）<br>`accounting-financial-management-06` 财务管理·个别资本成本与加权平均资本成本（1 题）<br>`accounting-management-03` 管理会计·本量利分析与保本点、保利点（1 题）<br>`accounting-management-04` 管理会计·变动成本法与完全成本法（1 题） |
| `ky-accounting-income-analysis` | 收入、费用、利润与财务报表分析 | 4 | `accounting-principles-13` 会计学·收入、费用与利润（1 题）<br>`accounting-financial-management-12` 财务管理·财务比率分析（1 题）<br>`accounting-financial-management-13` 财务管理·杜邦分析体系与综合财务分析（2 题） |
| `ky-accounting-principles-reporting` | 会计基本理论与财务报告 | 4 | `accounting-principles-02` 会计学·会计要素、会计等式与计量属性（1 题）<br>`accounting-principles-04` 会计学·会计循环与财务报表勾稽（1 题）<br>`accounting-principles-14` 会计学·财务报表体系与现金流量表（1 题）<br>`accounting-principles-15` 会计学·会计政策、会计估计变更与差错更正（1 题） |

### ky-management

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-management-control-strategy` | 控制、战略管理与人力资源管理 | 4 | `management-principles-07` 管理学原理·战略管理过程与战略分析（1 题）<br>`management-principles-08` 管理学原理·竞争战略与公司层战略（1 题）<br>`management-principles-10` 管理学原理·人力资源管理（1 题）<br>`management-principles-14` 管理学原理·控制过程、类型与控制系统（1 题） |
| `ky-management-intro-decision` | 管理导论、管理思想与决策 | 4 | `management-principles-01` 管理学原理·管理的概念、职能与管理者角色技能（1 题）<br>`management-principles-02` 管理学原理·管理理论演进（1 题）<br>`management-principles-04` 管理学原理·决策过程、理性与有限理性（1 题）<br>`management-principles-05` 管理学原理·决策方法与决策树（1 题） |
| `ky-management-leadership-motivation` | 领导、激励与沟通 | 4 | `management-organizational-behavior-05` 组织行为学·内容型激励理论（1 题）<br>`management-organizational-behavior-06` 组织行为学·过程型激励理论（1 题）<br>`management-organizational-behavior-07` 组织行为学·领导理论（1 题）<br>`management-organizational-behavior-08` 组织行为学·沟通（1 题） |
| `ky-management-organization-behavior` | 组织设计与组织行为 | 4 | `management-principles-09` 管理学原理·组织设计与组织结构（1 题）<br>`management-organizational-behavior-03` 组织行为学·知觉与归因（1 题）<br>`management-organizational-behavior-11` 组织行为学·群体决策与群体思维（1 题）<br>`management-organizational-behavior-15` 组织行为学·组织变革与发展（1 题） |

### ky-psychology

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-psychology-development-education` | 发展与教育心理学 | 4 | `psychology-development-02` 发展心理学·发展研究设计：横断、纵向与聚合交叉（1 题）<br>`psychology-development-04` 发展心理学·皮亚杰认知发展阶段与阶段论评价（1 题）<br>`psychology-education-07` 教育心理学·自我效能与成败归因（1 题）<br>`psychology-education-09` 教育心理学·学习迁移：理论、影响因素与教学促进（1 题） |
| `ky-psychology-experimental` | 实验心理学 | 4 | `psychology-experimental-03` 实验心理学·变量、操作定义与因变量测量（1 题）<br>`psychology-experimental-04` 实验心理学·实验设计类型：被试间、被试内与混合设计（1 题）<br>`psychology-experimental-06` 实验心理学·实验效度与额外变量控制（1 题）<br>`psychology-experimental-10` 实验心理学·信号检测论与心理物理学基础（1 题） |
| `ky-psychology-intro` | 心理学导论（含社会心理学基础） | 4 | `psychology-general-06` 普通心理学·记忆系统、遗忘与提取（1 题）<br>`psychology-general-10` 普通心理学·情绪与情感（1 题）<br>`psychology-general-14` 普通心理学·社会认知、态度与归因（1 题）<br>`psychology-general-15` 普通心理学·社会影响、从众与群体行为（1 题） |
| `ky-psychology-stat-measurement` | 心理统计与测量 | 4 | `psychology-statistics-measurement-01` 心理统计与测量·集中趋势与离散程度（1 题）<br>`psychology-statistics-measurement-07` 心理统计与测量·t 检验、效应量与置信区间（1 题）<br>`psychology-statistics-measurement-09` 心理统计与测量·卡方检验（1 题）<br>`psychology-statistics-measurement-11` 心理统计与测量·信度与效度（1 题） |

### uni-psychology

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `uni-psychology-attention-perception` | 注意与知觉 | 3 | `psychology-general-04` 普通心理学·注意的种类、品质与选择性注意（1 题）<br>`psychology-general-05` 普通心理学·感觉与知觉的特性及加工（2 题） |
| `uni-psychology-cognitive-development` | 认知发展理论 | 3 | `psychology-development-03` 发展心理学·皮亚杰：图式、同化、顺应与平衡化（1 题）<br>`psychology-development-04` 发展心理学·皮亚杰认知发展阶段与阶段论评价（2 题） |
| `uni-psychology-research-methods` | 心理学研究方法 | 3 | `psychology-experimental-07` 实验心理学·实验设计综合：假设、变量、控制与因果推断（1 题）<br>`psychology-experimental-08` 实验心理学·心理学研究的信度与效度（1 题）<br>`psychology-experimental-09` 实验心理学·相关研究、准实验与因果推断（1 题） |
| `uni-psychology-social-influence` | 社会影响与从众 | 3 | `psychology-general-15` 普通心理学·社会影响、从众与群体行为（3 题） |
| `learning-cognitive-load` | 认知负荷 | 3 | `education-psychology-07` 教育心理学·认知负荷理论与信息加工学习（3 题） |

### ky-education

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-education-history` | 中外教育史 | 4 | `education-history-02` 中外教育史·孔子的教育思想（1 题）<br>`education-history-09` 中外教育史·中国近代教育体制的变革与 1922 年“新学制”（1 题）<br>`education-history-12` 中外教育史·东方文明古国与古希腊教育（1 题）<br>`education-history-18` 中外教育史·杜威、现代欧美教育思潮与主要国家现代教育制度（1 题） |
| `ky-education-principles` | 教育学原理 | 4 | `education-principles-02` 教育学原理·教育的界定、本质属性、起源与历史发展（1 题）<br>`education-principles-04` 教育学原理·教育的社会功能、当代挑战与教育现代化（1 题）<br>`education-principles-08` 教育学原理·课程类型与课程理论（1 题）<br>`education-principles-13` 教育学原理·德育过程及其规律（1 题） |
| `ky-education-psychology` | 教育心理学 | 4 | `education-psychology-04` 教育心理学·学习的实质、分类与行为主义学习理论（1 题）<br>`education-psychology-08` 教育心理学·学习动机的内涵、分类与主要理论（1 题）<br>`education-psychology-11` 教育心理学·学习迁移的理论、影响因素与教学促进（1 题）<br>`education-psychology-13` 教育心理学·学习策略的分类、教学与训练（1 题） |
| `ky-education-research-methods` | 教育研究方法 | 4 | `education-research-methods-03` 教育研究方法·研究对象确定与抽样方法（1 题）<br>`education-research-methods-05` 教育研究方法·教育观察法的类型、实施程序与记录方法（1 题）<br>`education-research-methods-06` 教育研究方法·问卷调查的特点、设计、实施与资料分析（1 题）<br>`education-research-methods-09` 教育研究方法·教育实验的效度与评价（1 题） |

### ky-law

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-law-civil` | 民法学 | 4 | `law-civil-03` 民法学·民事法律行为（1 题）<br>`law-civil-06` 民法学·物权变动与善意取得（1 题）<br>`law-civil-09` 民法学·合同终止、解除与违约责任（1 题）<br>`law-civil-14` 民法学·侵权责任构成与归责原则（1 题） |
| `ky-law-criminal` | 刑法学 | 4 | `law-criminal-01` 刑法学·刑法概说、解释、效力与基本原则（1 题）<br>`law-criminal-08` 刑法学·犯罪中止（1 题）<br>`law-criminal-12` 刑法学·刑罚裁量制度（2 题） |
| `ky-law-jurisprudence-constitution` | 法理学与宪法学 | 4 | `law-jurisprudence-05` 法理学·法律规则、原则与概念（1 题）<br>`law-jurisprudence-14` 法理学·法治与全面依法治国（1 题）<br>`law-constitution-07` 宪法学·民族区域自治制度（1 题）<br>`law-constitution-11` 宪法学·中央国家机构（1 题） |
| `ky-law-legal-history` | 中国法制史 | 4 | `law-legal-history-02` 中国法制史·春秋战国成文法与《法经》（1 题）<br>`law-legal-history-10` 中国法制史·清末修律与预备立宪（1 题）<br>`law-legal-history-13` 中国法制史·中国古代司法制度专题（1 题）<br>`law-legal-history-14` 中国法制史·礼法结合与中华法系专题（1 题） |

### ky-biology

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-biology-biochemistry` | 生物化学 | 4 | `biology-biochemistry-02` 生物化学·蛋白质的理化性质与变性复性（1 题）<br>`biology-biochemistry-05` 生物化学·酶的催化特性与酶促反应动力学（1 题）<br>`biology-biochemistry-06` 生物化学·酶抑制作用与酶活性调节（1 题）<br>`biology-biochemistry-10` 生物化学·呼吸链、氧化磷酸化与ATP计量（1 题） |
| `ky-biology-cell-biology` | 细胞生物学 | 4 | `biology-cell-01` 细胞生物学·细胞膜的结构与流动镶嵌模型（1 题）<br>`biology-cell-04` 细胞生物学·细胞器的结构与功能（1 题）<br>`biology-cell-08` 细胞生物学·细胞周期及其分子调控（1 题）<br>`biology-cell-15` 细胞生物学·细胞凋亡、坏死与自噬（1 题） |
| `ky-biology-ecology-evolution` | 生态学与生物进化 | 4 | `biology-ecology-03` 生态学·种群数量动态：指数增长与逻辑斯谛增长（1 题）<br>`biology-ecology-07` 生态学·群落演替与顶极群落（1 题）<br>`biology-ecology-10` 生态学·能量传递效率与营养级定量计算（1 题）<br>`biology-evolution-07` 进化生物学·现代进化理论与物种形成（1 题） |
| `ky-biology-molecular-genetics` | 分子生物学与遗传学 | 4 | `biology-molecular-02` 分子生物学·DNA复制的基本规律与酶系（1 题）<br>`biology-molecular-07` 分子生物学·遗传密码与翻译机器（1 题）<br>`biology-genetics-05` 遗传学·连锁互换与重组率（1 题）<br>`biology-genetics-13` 遗传学·Hardy-Weinberg平衡与群体基因频率（1 题） |

### uni-biology

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `uni-biology-cell-signaling` | 细胞信号转导 | 3 | `biology-cell-10` 细胞生物学·细胞信号转导概述与膜受体（1 题）<br>`biology-cell-11` 细胞生物学·G蛋白偶联受体与cAMP-PKA信号通路（1 题）<br>`biology-cell-13` 细胞生物学·信号转导的级联放大、负反馈与整合（1 题） |
| `uni-biology-ecosystem-energy-flow` | 生态系统与能量流动 | 3 | `biology-ecology-09` 生态学·生态系统的结构、初级生产与能量流动特点（1 题）<br>`biology-ecology-10` 生态学·能量传递效率与营养级定量计算（1 题）<br>`biology-ecology-11` 生态学·能量金字塔、食物链长度与营养级效应（1 题） |
| `uni-biology-gene-expression` | 基因表达调控 | 3 | `biology-molecular-09` 分子生物学·原核基因表达调控：乳糖操纵子与操纵子模型（1 题）<br>`biology-molecular-10` 分子生物学·真核基因表达调控与细胞分化（1 题）<br>`biology-molecular-11` 分子生物学·表观遗传调控：DNA甲基化与组蛋白修饰（1 题） |
| `uni-biology-immune-response-vaccines` | 免疫应答与疫苗 | 3 | `biology-immunology-10` 免疫学·免疫记忆与二次免疫应答（1 题）<br>`biology-immunology-11` 免疫学·疫苗学基础与免疫预防（1 题）<br>`biology-immunology-12` 免疫学·抗原变异、免疫逃逸与疫苗保护失效（1 题） |

### ky-medicine

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-medicine-biochemistry` | 生物化学 | 4 | `medicine-biochemistry-01` 生物化学·蛋白质的结构与功能（1 题）<br>`medicine-biochemistry-03` 生物化学·酶的催化特性、动力学与调节（1 题）<br>`medicine-biochemistry-05` 生物化学·糖异生、磷酸戊糖途径与血糖调节（1 题）<br>`medicine-biochemistry-10` 生物化学·DNA 复制与修复（1 题） |
| `ky-medicine-internal` | 内科学（含诊断学基础） | 4 | `medicine-internal-05` 内科学·呼吸衰竭（含动脉血气与酸碱平衡）（1 题）<br>`medicine-internal-06` 内科学·心力衰竭（1 题）<br>`medicine-internal-11` 内科学·肾病综合征（1 题）<br>`medicine-internal-13` 内科学·贫血（1 题） |
| `ky-medicine-pathology` | 病理学 | 4 | `medicine-pathology-01` 病理学·细胞适应、变性与坏死（1 题）<br>`medicine-pathology-03` 病理学·充血、淤血、血栓、栓塞与梗死（1 题）<br>`medicine-pathology-04` 病理学·炎症基本病理与炎细胞（1 题）<br>`medicine-pathology-07` 病理学·良恶性肿瘤鉴别与分级分期（1 题） |
| `ky-medicine-physiology` | 生理学 | 4 | `medicine-physiology-01` 生理学·细胞膜物质转运与生物电（1 题）<br>`medicine-physiology-06` 生理学·肺通气、肺换气及其调节（1 题）<br>`medicine-physiology-10` 生理学·尿生成的调节与清除率（1 题）<br>`medicine-physiology-12` 生理学·神经元与突触传递、反射（1 题） |
| `ky-medicine-surgery-humanities` | 外科学（含骨科学）与临床医学人文精神 | 4 | `medicine-surgery-02` 外科学·水、电解质与酸碱平衡紊乱（1 题）<br>`medicine-surgery-04` 外科学·外科休克（1 题）<br>`medicine-surgery-13` 外科学·骨折急救、固定与愈合（1 题）<br>`medicine-humanities-03` 临床医学人文精神·知情同意与患者自主权（1 题） |

### ky-english

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-english-reading` | 阅读理解与语篇逻辑 | 4 | `english-05` 英语·传统阅读：细节理解与信息定位（2 题）<br>`english-06` 英语·传统阅读：推理判断与作者态度（1 题）<br>`english-08` 英语·新题型：七选五、排序与小标题（1 题） |
| `ky-english-translation` | 翻译（英译汉） | 4 | `english-09` 英语·句子翻译：结构转换与忠实表达（3 题）<br>`english-10` 英语·段落翻译：语篇连贯与整体忠实（1 题） |
| `ky-english-vocabulary-grammar` | 词汇、长难句与语法 | 4 | `english-01` 英语·词汇与语境词义（1 题）<br>`english-02` 英语·长难句与句法分析（2 题）<br>`english-03` 英语·语法准确性与特殊句式（1 题） |
| `ky-english-writing` | 写作（应用文与短文） | 4 | `english-11` 英语·应用文写作：书信、邮件与通知（2 题）<br>`english-12` 英语·短文写作：图画/图表描述与议论文（2 题） |

### ky-mechanical

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-mechanical-machine-design` | 机械设计 | 4 | `mechanical-machine-design-03` 机械设计·带传动（1 题）<br>`mechanical-machine-design-05` 机械设计·齿轮传动的失效形式与设计准则（1 题）<br>`mechanical-machine-design-08` 机械设计·螺栓连接与螺栓组强度计算（1 题）<br>`mechanical-machine-design-11` 机械设计·滚动轴承（1 题） |
| `ky-mechanical-materials-mechanics` | 材料力学 | 4 | `mechanical-materials-mechanics-02` 材料力学·轴向拉压的变形与胡克定律（1 题）<br>`mechanical-materials-mechanics-07` 材料力学·梁的弯曲正应力与抗弯强度（1 题）<br>`mechanical-materials-mechanics-11` 材料力学·强度理论与弯扭组合强度计算（1 题）<br>`mechanical-materials-mechanics-13` 材料力学·压杆稳定与欧拉公式（1 题） |
| `ky-mechanical-theoretical-mechanics` | 理论力学 | 4 | `mechanical-theoretical-mechanics-02` 理论力学·平面力系的简化与平衡（1 题）<br>`mechanical-theoretical-mechanics-03` 理论力学·滑动摩擦、摩擦角与自锁（1 题）<br>`mechanical-theoretical-mechanics-07` 理论力学·刚体的平面运动（1 题）<br>`mechanical-theoretical-mechanics-10` 理论力学·动量矩定理与转动惯量（1 题） |
| `ky-mechanical-theory-of-machines` | 机械原理 | 4 | `mechanical-theory-of-machines-01` 机械原理·平面机构的结构分析与自由度（1 题）<br>`mechanical-theory-of-machines-07` 机械原理·渐开线齿轮的啮合原理与几何计算（1 题）<br>`mechanical-theory-of-machines-11` 机械原理·周转轮系与行星轮系传动比（1 题）<br>`mechanical-theory-of-machines-12` 机械原理·机械的运转与速度波动调节（1 题） |

### ky-politics

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-politics-history` | 中国近现代史纲要 | 4 | `politics-history-03` 中国近现代史纲要·辛亥革命的历史意义与失败原因（1 题）<br>`politics-history-04` 中国近现代史纲要·五四运动与马克思主义在中国的传播（1 题）<br>`politics-history-05` 中国近现代史纲要·中国共产党成立的历史意义与历史和人民的选择（1 题）<br>`politics-history-06` 中国近现代史纲要·新民主主义革命理论与中国革命新道路（1 题） |
| `ky-politics-mao-socialism` | 毛泽东思想和中国特色社会主义理论体系 | 4 | `politics-mao-socialism-03` 毛泽东思想和中国特色社会主义理论体系概论·毛泽东思想活的灵魂（1 题）<br>`politics-xi-thought-02` 习近平新时代中国特色社会主义思想概论·中国式现代化的中国特色、本质要求与重大原则（1 题）<br>`politics-xi-thought-05` 习近平新时代中国特色社会主义思想概论·发展全过程人民民主（1 题）<br>`politics-xi-thought-06` 习近平新时代中国特色社会主义思想概论·全面深化改革开放与推动高质量发展（1 题） |
| `ky-politics-marxism` | 马克思主义基本原理 | 4 | `politics-marxism-02` 马克思主义基本原理·唯物辩证法的基本规律与辩证思维方法（1 题）<br>`politics-marxism-07` 马克思主义基本原理·商品二因素、劳动二重性与价值规律（1 题）<br>`politics-marxism-08` 马克思主义基本原理·剩余价值生产与资本积累（1 题）<br>`politics-marxism-11` 马克思主义基本原理·社会主义从空想到科学及其发展规律（1 题） |
| `ky-politics-morality-contemporary` | 思想道德与法治、当代世界经济与政治 | 4 | `politics-morality-law-05` 思想道德与法治·社会主义核心价值观（1 题）<br>`politics-morality-law-08` 思想道德与法治·法律权利与法律义务（1 题）<br>`politics-morality-law-09` 思想道德与法治·法治思维与法治素养（1 题）<br>`politics-contemporary-world-06` 当代世界经济与政治·人类命运共同体理念（1 题） |

### ky-materials

| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |
|---|---|---:|---|
| `ky-materials-materials-science` | 材料科学基础 | 4 | `materials-science-02` 材料科学基础·典型金属晶体结构与堆垛（1 题）<br>`materials-science-03` 材料科学基础·晶体几何与密度计算（1 题）<br>`materials-science-08` 材料科学基础·固体扩散机制、Fick 定律与柯肯达尔效应（1 题）<br>`materials-science-11` 材料科学基础·二元相图与杠杆定律（1 题） |
| `ky-materials-mechanical-properties` | 材料力学性能与表征基础 | 4 | `materials-mechanical-properties-01` 材料力学性能·材料力学性能测试与微观表征基础（1 题）<br>`materials-mechanical-properties-04` 材料力学性能·拉伸性能指标与真应力—真应变（2 题）<br>`materials-mechanical-properties-08` 材料力学性能·断裂韧性与断裂力学基础（1 题） |
| `ky-materials-organic-inorganic` | 有机化学与无机/分析化学 | 4 | `materials-organic-chemistry-09` 有机化学·羧酸及其衍生物（1 题）<br>`materials-inorganic-chemistry-08` 无机化学·配位化合物（1 题）<br>`materials-analytical-chemistry-03` 分析化学·酸碱滴定法（1 题）<br>`materials-analytical-chemistry-09` 分析化学·紫外—可见分光光度法（1 题） |
| `ky-materials-physical-chemistry` | 物理化学 | 4 | `materials-physical-chemistry-04` 物理化学·Gibbs 自由能、自发性判据与热力学基本方程（2 题）<br>`materials-physical-chemistry-09` 物理化学·反应速率方程与简单级数反应（1 题）<br>`materials-physical-chemistry-13` 物理化学·可逆电池、Nernst 方程与电极过程（1 题） |

## 4. 旧点拆分情况

共 **90** 个旧知识点被拆到多个新考点。以下列出这些点，迁移实施时需逐题核对：

- `ky-math-integral-ode-series` 一元积分学、微分方程与无穷级数：`math-calculus-12`（1 题）、`math-calculus-15`（1 题）、`math-calculus-16`（1 题）、`math-calculus-23`（1 题）
- `ky-math-limits-differential` 极限、连续与一元微分学：`math-calculus-03`（1 题）、`math-calculus-10`（3 题）
- `ky-math-linear-algebra` 线性代数：`math-linear-algebra-05`（1 题）、`math-linear-algebra-07`（1 题）、`math-linear-algebra-08`（1 题）、`math-linear-algebra-09`（1 题）
- `ky-math-multivariable` 多元函数微积分与空间解析几何：`math-calculus-18`（1 题）、`math-calculus-19`（1 题）、`math-calculus-20`（1 题）、`math-calculus-22`（1 题）
- `ky-math-probability-statistics` 概率论与数理统计：`math-probability-statistics-02`（1 题）、`math-probability-statistics-06`（1 题）、`math-probability-statistics-08`（1 题）、`math-probability-statistics-11`（1 题）
- `uni-math-derivative-optimization` 导数与优化：`math-calculus-09`（1 题）、`math-calculus-10`（1 题）、`math-calculus-11`（1 题）
- `uni-math-limits-continuity` 极限与连续：`math-calculus-07`（2 题）、`math-calculus-08`（1 题）
- `uni-math-matrix-transformation` 矩阵与线性变换：`math-linear-algebra-02`（2 题）、`math-linear-algebra-06`（1 题）
- `ky-cs-computer-networks` 计算机网络：`cs-computer-networks-03`（1 题）、`cs-computer-networks-08`（1 题）、`cs-computer-networks-13`（1 题）、`cs-computer-networks-14`（1 题）
- `ky-cs-computer-organization` 计算机组成原理：`cs-computer-organization-02`（1 题）、`cs-computer-organization-06`（1 题）、`cs-computer-organization-13`（1 题）、`cs-computer-organization-16`（1 题）
- `ky-cs-data-structures-graph-sort` 数据结构：图、排序与算法分析：`cs-data-structures-13`（2 题）、`cs-data-structures-18`（1 题）、`cs-data-structures-20`（1 题）
- `ky-cs-data-structures-linear` 数据结构：线性结构、树与查找：`cs-data-structures-05`（1 题）、`cs-data-structures-10`（1 题）、`cs-data-structures-16`（1 题）、`cs-data-structures-17`（1 题）
- `ky-cs-operating-systems` 操作系统：`cs-operating-systems-03`（1 题）、`cs-operating-systems-05`（1 题）、`cs-operating-systems-07`（1 题）、`cs-operating-systems-10`（1 题）
- `tech-algorithm-complexity` 算法复杂度：`cs-data-structures-02`（2 题）、`cs-data-structures-14`（1 题）
- `uni-cs-computer-networks` 计算机网络基础：`cs-computer-networks-02`（1 题）、`cs-computer-networks-11`（1 题）、`cs-computer-networks-14`（1 题）
- `uni-cs-data-structures` 数据结构基础：`cs-data-structures-04`（1 题）、`cs-data-structures-05`（1 题）、`cs-data-structures-17`（1 题）
- `uni-cs-machine-learning` 机器学习入门：`cs-machine-learning-01`（1 题）、`cs-machine-learning-10`（1 题）、`cs-machine-learning-11`（1 题）
- `uni-cs-operating-systems` 操作系统原理：`cs-operating-systems-03`（1 题）、`cs-operating-systems-05`（1 题）、`cs-operating-systems-10`（1 题）
- `ky-ee-analog-circuits` 模拟电子技术：`ee-analog-circuits-01`（1 题）、`ee-analog-circuits-04`（1 题）、`ee-analog-circuits-09`（1 题）、`ee-analog-circuits-11`（1 题）
- `ky-ee-communication` 通信原理与综合应用：`ee-communication-03`（1 题）、`ee-communication-04`（1 题）、`ee-communication-08`（1 题）、`ee-communication-12`（1 题）
- `ky-ee-digital-circuits` 数字电路与数字系统：`ee-digital-circuits-02`（1 题）、`ee-digital-circuits-07`（1 题）、`ee-digital-circuits-09`（1 题）、`ee-digital-circuits-11`（1 题）
- `ky-ee-signals-systems` 信号与系统：`ee-signals-systems-04`（1 题）、`ee-signals-systems-09`（1 题）、`ee-signals-systems-10`（1 题）、`ee-signals-systems-12`（1 题）
- `uni-physics-circuit-analysis` 电路分析：`ee-circuit-analysis-02`（1 题）、`ee-circuit-analysis-03`（2 题）
- `ky-economics-macro-growth-open` 宏观经济学：AD-AS、失业通胀、增长与开放经济：`econ-macroeconomics-08`（1 题）、`econ-macroeconomics-10`（1 题）、`econ-macroeconomics-11`（1 题）、`econ-macroeconomics-13`（1 题）
- `ky-economics-macro-is-lm` 宏观经济学：国民收入核算与 IS-LM：`econ-macroeconomics-01`（1 题）、`econ-macroeconomics-02`（1 题）、`econ-macroeconomics-05`（1 题）、`econ-macroeconomics-06`（1 题）
- `ky-economics-micro-demand-consumer` 微观经济学：需求、供给与消费者行为：`econ-microeconomics-03`（2 题）、`econ-microeconomics-05`（1 题）、`econ-microeconomics-06`（1 题）
- `ky-economics-micro-production-market` 微观经济学：生产、成本与市场结构：`econ-microeconomics-07`（1 题）、`econ-microeconomics-09`（1 题）、`econ-microeconomics-10`（1 题）、`econ-microeconomics-11`（1 题）
- `ky-economics-micro-welfare-failure` 微观经济学：一般均衡、福利与市场失灵：`econ-microeconomics-13`（1 题）、`econ-microeconomics-14`（1 题）、`econ-microeconomics-15`（2 题）
- `ky-finance-corporate-investment` 公司金融与投资学基础：`finance-corporate-03`（1 题）、`finance-corporate-05`（1 题）、`finance-corporate-06`（1 题）、`finance-investments-04`（1 题）
- `ky-finance-markets-institutions` 金融市场与金融机构：`finance-principles-08`（1 题）、`finance-investments-07`（2 题）、`finance-investments-09`（1 题）
- `ky-finance-money-banking` 货币金融学：货币、信用与利率：`finance-principles-01`（1 题）、`finance-principles-02`（1 题）、`finance-principles-03`（1 题）、`finance-principles-04`（1 题）
- `ky-finance-policy-global` 货币政策、国际金融与金融风险：`finance-principles-07`（1 题）、`finance-principles-10`（2 题）、`finance-principles-12`（1 题）
- `uni-economics-corporate-finance` 公司金融基础：`finance-corporate-03`（2 题）、`finance-corporate-05`（1 题）
- `uni-economics-market-structure` 市场结构：`econ-microeconomics-09`（1 题）、`econ-microeconomics-10`（1 题）、`econ-microeconomics-12`（1 题）
- `ky-accounting-assets-liabilities` 资产、负债与所有者权益核算：`accounting-principles-05`（1 题）、`accounting-principles-06`（1 题）、`accounting-principles-08`（1 题）、`accounting-principles-09`（1 题）
- `ky-accounting-finance-management` 财务管理与管理会计基础：`accounting-financial-management-05`（1 题）、`accounting-financial-management-06`（1 题）、`accounting-management-03`（1 题）、`accounting-management-04`（1 题）
- `ky-accounting-income-analysis` 收入、费用、利润与财务报表分析：`accounting-principles-13`（1 题）、`accounting-financial-management-12`（1 题）、`accounting-financial-management-13`（2 题）
- `ky-accounting-principles-reporting` 会计基本理论与财务报告：`accounting-principles-02`（1 题）、`accounting-principles-04`（1 题）、`accounting-principles-14`（1 题）、`accounting-principles-15`（1 题）
- `ky-management-control-strategy` 控制、战略管理与人力资源管理：`management-principles-07`（1 题）、`management-principles-08`（1 题）、`management-principles-10`（1 题）、`management-principles-14`（1 题）
- `ky-management-intro-decision` 管理导论、管理思想与决策：`management-principles-01`（1 题）、`management-principles-02`（1 题）、`management-principles-04`（1 题）、`management-principles-05`（1 题）
- `ky-management-leadership-motivation` 领导、激励与沟通：`management-organizational-behavior-05`（1 题）、`management-organizational-behavior-06`（1 题）、`management-organizational-behavior-07`（1 题）、`management-organizational-behavior-08`（1 题）
- `ky-management-organization-behavior` 组织设计与组织行为：`management-principles-09`（1 题）、`management-organizational-behavior-03`（1 题）、`management-organizational-behavior-11`（1 题）、`management-organizational-behavior-15`（1 题）
- `uni-economics-accounting-bookkeeping` 会计基础与复式记账：`accounting-principles-02`（1 题）、`accounting-principles-03`（2 题）
- `ky-psychology-development-education` 发展与教育心理学：`psychology-development-02`（1 题）、`psychology-development-04`（1 题）、`psychology-education-07`（1 题）、`psychology-education-09`（1 题）
- `ky-psychology-experimental` 实验心理学：`psychology-experimental-03`（1 题）、`psychology-experimental-04`（1 题）、`psychology-experimental-06`（1 题）、`psychology-experimental-10`（1 题）
- `ky-psychology-intro` 心理学导论（含社会心理学基础）：`psychology-general-06`（1 题）、`psychology-general-10`（1 题）、`psychology-general-14`（1 题）、`psychology-general-15`（1 题）
- `ky-psychology-stat-measurement` 心理统计与测量：`psychology-statistics-measurement-01`（1 题）、`psychology-statistics-measurement-07`（1 题）、`psychology-statistics-measurement-09`（1 题）、`psychology-statistics-measurement-11`（1 题）
- `uni-psychology-attention-perception` 注意与知觉：`psychology-general-04`（1 题）、`psychology-general-05`（2 题）
- `uni-psychology-cognitive-development` 认知发展理论：`psychology-development-03`（1 题）、`psychology-development-04`（2 题）
- `uni-psychology-research-methods` 心理学研究方法：`psychology-experimental-07`（1 题）、`psychology-experimental-08`（1 题）、`psychology-experimental-09`（1 题）
- `ky-education-history` 中外教育史：`education-history-02`（1 题）、`education-history-09`（1 题）、`education-history-12`（1 题）、`education-history-18`（1 题）
- `ky-education-principles` 教育学原理：`education-principles-02`（1 题）、`education-principles-04`（1 题）、`education-principles-08`（1 题）、`education-principles-13`（1 题）
- `ky-education-psychology` 教育心理学：`education-psychology-04`（1 题）、`education-psychology-08`（1 题）、`education-psychology-11`（1 题）、`education-psychology-13`（1 题）
- `ky-education-research-methods` 教育研究方法：`education-research-methods-03`（1 题）、`education-research-methods-05`（1 题）、`education-research-methods-06`（1 题）、`education-research-methods-09`（1 题）
- `ky-law-civil` 民法学：`law-civil-03`（1 题）、`law-civil-06`（1 题）、`law-civil-09`（1 题）、`law-civil-14`（1 题）
- `ky-law-criminal` 刑法学：`law-criminal-01`（1 题）、`law-criminal-08`（1 题）、`law-criminal-12`（2 题）
- `ky-law-jurisprudence-constitution` 法理学与宪法学：`law-jurisprudence-05`（1 题）、`law-jurisprudence-14`（1 题）、`law-constitution-07`（1 题）、`law-constitution-11`（1 题）
- `ky-law-legal-history` 中国法制史：`law-legal-history-02`（1 题）、`law-legal-history-10`（1 题）、`law-legal-history-13`（1 题）、`law-legal-history-14`（1 题）
- `ky-biology-biochemistry` 生物化学：`biology-biochemistry-02`（1 题）、`biology-biochemistry-05`（1 题）、`biology-biochemistry-06`（1 题）、`biology-biochemistry-10`（1 题）
- `ky-biology-cell-biology` 细胞生物学：`biology-cell-01`（1 题）、`biology-cell-04`（1 题）、`biology-cell-08`（1 题）、`biology-cell-15`（1 题）
- `ky-biology-ecology-evolution` 生态学与生物进化：`biology-ecology-03`（1 题）、`biology-ecology-07`（1 题）、`biology-ecology-10`（1 题）、`biology-evolution-07`（1 题）
- `ky-biology-molecular-genetics` 分子生物学与遗传学：`biology-molecular-02`（1 题）、`biology-molecular-07`（1 题）、`biology-genetics-05`（1 题）、`biology-genetics-13`（1 题）
- `uni-biology-cell-signaling` 细胞信号转导：`biology-cell-10`（1 题）、`biology-cell-11`（1 题）、`biology-cell-13`（1 题）
- `uni-biology-ecosystem-energy-flow` 生态系统与能量流动：`biology-ecology-09`（1 题）、`biology-ecology-10`（1 题）、`biology-ecology-11`（1 题）
- `uni-biology-gene-expression` 基因表达调控：`biology-molecular-09`（1 题）、`biology-molecular-10`（1 题）、`biology-molecular-11`（1 题）
- `uni-biology-immune-response-vaccines` 免疫应答与疫苗：`biology-immunology-10`（1 题）、`biology-immunology-11`（1 题）、`biology-immunology-12`（1 题）
- `ky-medicine-biochemistry` 生物化学：`medicine-biochemistry-01`（1 题）、`medicine-biochemistry-03`（1 题）、`medicine-biochemistry-05`（1 题）、`medicine-biochemistry-10`（1 题）
- `ky-medicine-internal` 内科学（含诊断学基础）：`medicine-internal-05`（1 题）、`medicine-internal-06`（1 题）、`medicine-internal-11`（1 题）、`medicine-internal-13`（1 题）
- `ky-medicine-pathology` 病理学：`medicine-pathology-01`（1 题）、`medicine-pathology-03`（1 题）、`medicine-pathology-04`（1 题）、`medicine-pathology-07`（1 题）
- `ky-medicine-physiology` 生理学：`medicine-physiology-01`（1 题）、`medicine-physiology-06`（1 题）、`medicine-physiology-10`（1 题）、`medicine-physiology-12`（1 题）
- `ky-medicine-surgery-humanities` 外科学（含骨科学）与临床医学人文精神：`medicine-surgery-02`（1 题）、`medicine-surgery-04`（1 题）、`medicine-surgery-13`（1 题）、`medicine-humanities-03`（1 题）
- `ky-english-reading` 阅读理解与语篇逻辑：`english-05`（2 题）、`english-06`（1 题）、`english-08`（1 题）
- `ky-english-translation` 翻译（英译汉）：`english-09`（3 题）、`english-10`（1 题）
- `ky-english-vocabulary-grammar` 词汇、长难句与语法：`english-01`（1 题）、`english-02`（2 题）、`english-03`（1 题）
- `ky-english-writing` 写作（应用文与短文）：`english-11`（2 题）、`english-12`（2 题）
- `ky-mechanical-machine-design` 机械设计：`mechanical-machine-design-03`（1 题）、`mechanical-machine-design-05`（1 题）、`mechanical-machine-design-08`（1 题）、`mechanical-machine-design-11`（1 题）
- `ky-mechanical-materials-mechanics` 材料力学：`mechanical-materials-mechanics-02`（1 题）、`mechanical-materials-mechanics-07`（1 题）、`mechanical-materials-mechanics-11`（1 题）、`mechanical-materials-mechanics-13`（1 题）
- `ky-mechanical-theoretical-mechanics` 理论力学：`mechanical-theoretical-mechanics-02`（1 题）、`mechanical-theoretical-mechanics-03`（1 题）、`mechanical-theoretical-mechanics-07`（1 题）、`mechanical-theoretical-mechanics-10`（1 题）
- `ky-mechanical-theory-of-machines` 机械原理：`mechanical-theory-of-machines-01`（1 题）、`mechanical-theory-of-machines-07`（1 题）、`mechanical-theory-of-machines-11`（1 题）、`mechanical-theory-of-machines-12`（1 题）
- `uni-physics-kinematics-dynamics` 运动学与动力学：`mechanical-theoretical-mechanics-08`（2 题）、`mechanical-theoretical-mechanics-09`（1 题）
- `uni-physics-stress-strain` 应力与应变：`mechanical-materials-mechanics-01`（1 题）、`mechanical-materials-mechanics-03`（1 题）、`mechanical-materials-mechanics-07`（1 题）
- `ky-politics-history` 中国近现代史纲要：`politics-history-03`（1 题）、`politics-history-04`（1 题）、`politics-history-05`（1 题）、`politics-history-06`（1 题）
- `ky-politics-mao-socialism` 毛泽东思想和中国特色社会主义理论体系：`politics-mao-socialism-03`（1 题）、`politics-xi-thought-02`（1 题）、`politics-xi-thought-05`（1 题）、`politics-xi-thought-06`（1 题）
- `ky-politics-marxism` 马克思主义基本原理：`politics-marxism-02`（1 题）、`politics-marxism-07`（1 题）、`politics-marxism-08`（1 题）、`politics-marxism-11`（1 题）
- `ky-politics-morality-contemporary` 思想道德与法治、当代世界经济与政治：`politics-morality-law-05`（1 题）、`politics-morality-law-08`（1 题）、`politics-morality-law-09`（1 题）、`politics-contemporary-world-06`（1 题）
- `ky-materials-materials-science` 材料科学基础：`materials-science-02`（1 题）、`materials-science-03`（1 题）、`materials-science-08`（1 题）、`materials-science-11`（1 题）
- `ky-materials-mechanical-properties` 材料力学性能与表征基础：`materials-mechanical-properties-01`（1 题）、`materials-mechanical-properties-04`（2 题）、`materials-mechanical-properties-08`（1 题）
- `ky-materials-organic-inorganic` 有机化学与无机/分析化学：`materials-organic-chemistry-09`（1 题）、`materials-inorganic-chemistry-08`（1 题）、`materials-analytical-chemistry-03`（1 题）、`materials-analytical-chemistry-09`（1 题）
- `ky-materials-physical-chemistry` 物理化学：`materials-physical-chemistry-04`（2 题）、`materials-physical-chemistry-09`（1 题）、`materials-physical-chemistry-13`（1 题）
- `uni-physics-thermodynamics-entropy` 热力学与熵：`materials-physical-chemistry-01`（1 题）、`materials-physical-chemistry-03`（2 题）

## 5. 各课程新写缺口

| 课程 | 章节 | 考点 | 旧题 | 有旧题考点 | 需新写考点 | 按 3 题补齐新增 | 按 4 题补齐新增 |
|---|---:|---:|---:|---:|---:|---:|---:|
| 高等数学（`math-calculus`） | 8 | 24 | 54 | 20 | 4 | 32 | 46 |
| 线性代数（`math-linear-algebra`） | 5 | 10 | 7 | 6 | 4 | 23 | 33 |
| 概率论与数理统计（`math-probability-statistics`） | 8 | 13 | 10 | 5 | 8 | 30 | 42 |
| 数据结构（`cs-data-structures`） | 7 | 20 | 14 | 10 | 10 | 46 | 66 |
| 计算机组成原理（`cs-computer-organization`） | 7 | 16 | 4 | 4 | 12 | 44 | 60 |
| 操作系统（`cs-operating-systems`） | 7 | 14 | 7 | 4 | 10 | 35 | 49 |
| 计算机网络（`cs-computer-networks`） | 6 | 15 | 7 | 6 | 9 | 38 | 53 |
| 机器学习（`cs-machine-learning`） | 6 | 15 | 3 | 3 | 12 | 42 | 57 |
| 电路分析（`ee-circuit-analysis`） | 9 | 15 | 3 | 2 | 13 | 42 | 57 |
| 信号与系统（`ee-signals-systems`） | 8 | 15 | 4 | 4 | 11 | 41 | 56 |
| 模拟电子技术（`ee-analog-circuits`） | 6 | 13 | 4 | 4 | 9 | 35 | 48 |
| 数字电子技术（`ee-digital-circuits`） | 9 | 14 | 4 | 4 | 10 | 38 | 52 |
| 通信原理（`ee-communication`） | 8 | 14 | 4 | 4 | 10 | 38 | 52 |
| 微观经济学（`econ-microeconomics`） | 6 | 15 | 27 | 14 | 1 | 19 | 33 |
| 宏观经济学（`econ-macroeconomics`） | 6 | 15 | 11 | 9 | 6 | 34 | 49 |
| 金融学（`finance-principles`） | 5 | 12 | 9 | 8 | 4 | 27 | 39 |
| 公司金融（`finance-corporate`） | 5 | 11 | 9 | 4 | 7 | 24 | 35 |
| 投资学（`finance-investments`） | 7 | 13 | 4 | 3 | 10 | 35 | 48 |
| 会计学（`accounting-principles`） | 8 | 15 | 12 | 10 | 5 | 33 | 48 |
| 财务管理（`accounting-financial-management`） | 8 | 14 | 5 | 4 | 10 | 37 | 51 |
| 管理会计（`accounting-management`） | 8 | 13 | 2 | 2 | 11 | 37 | 50 |
| 管理学原理（`management-principles`） | 8 | 15 | 9 | 9 | 6 | 36 | 51 |
| 组织行为学（`management-organizational-behavior`） | 6 | 15 | 7 | 7 | 8 | 38 | 53 |
| 普通心理学（`psychology-general`） | 9 | 15 | 10 | 6 | 9 | 36 | 50 |
| 发展心理学（`psychology-development`） | 7 | 13 | 5 | 3 | 10 | 34 | 47 |
| 教育心理学（`psychology-education`） | 7 | 15 | 2 | 2 | 13 | 43 | 58 |
| 实验心理学（`psychology-experimental`） | 5 | 14 | 7 | 7 | 7 | 35 | 49 |
| 心理统计与测量（`psychology-statistics-measurement`） | 4 | 13 | 4 | 4 | 9 | 35 | 48 |
| 教育学原理（`education-principles`） | 10 | 15 | 4 | 4 | 11 | 41 | 56 |
| 中外教育史（`education-history`） | 11 | 18 | 4 | 4 | 14 | 50 | 68 |
| 教育心理学（`education-psychology`） | 9 | 15 | 7 | 5 | 10 | 38 | 53 |
| 教育研究方法（`education-research-methods`） | 10 | 14 | 4 | 4 | 10 | 38 | 52 |
| 刑法学（`law-criminal`） | 6 | 15 | 4 | 3 | 12 | 41 | 56 |
| 民法学（`law-civil`） | 5 | 15 | 4 | 4 | 11 | 41 | 56 |
| 法理学（`law-jurisprudence`） | 6 | 14 | 2 | 2 | 12 | 40 | 54 |
| 宪法学（`law-constitution`） | 6 | 13 | 2 | 2 | 11 | 37 | 50 |
| 中国法制史（`law-legal-history`） | 6 | 14 | 4 | 4 | 10 | 38 | 52 |
| 生物化学（`biology-biochemistry`） | 6 | 15 | 4 | 4 | 11 | 41 | 56 |
| 细胞生物学（`biology-cell`） | 5 | 15 | 7 | 7 | 8 | 38 | 53 |
| 分子生物学（`biology-molecular`） | 5 | 15 | 5 | 5 | 10 | 40 | 55 |
| 遗传学（`biology-genetics`） | 5 | 15 | 2 | 2 | 13 | 43 | 58 |
| 生态学（`biology-ecology`） | 5 | 15 | 6 | 5 | 10 | 39 | 54 |
| 进化生物学（`biology-evolution`） | 5 | 15 | 1 | 1 | 14 | 44 | 59 |
| 免疫学（`biology-immunology`） | 6 | 15 | 3 | 3 | 12 | 42 | 57 |
| 生理学（`medicine-physiology`） | 11 | 15 | 4 | 4 | 11 | 41 | 56 |
| 生物化学（`medicine-biochemistry`） | 10 | 15 | 4 | 4 | 11 | 41 | 56 |
| 病理学（`medicine-pathology`） | 14 | 15 | 4 | 4 | 11 | 41 | 56 |
| 内科学（`medicine-internal`） | 7 | 15 | 4 | 4 | 11 | 41 | 56 |
| 外科学（`medicine-surgery`） | 4 | 15 | 3 | 3 | 12 | 42 | 57 |
| 临床医学人文精神（`medicine-humanities`） | 4 | 8 | 1 | 1 | 7 | 23 | 31 |
| 英语（`english`） | 5 | 12 | 16 | 10 | 2 | 20 | 32 |
| 理论力学（`mechanical-theoretical-mechanics`） | 5 | 13 | 7 | 6 | 7 | 32 | 45 |
| 材料力学（`mechanical-materials-mechanics`） | 7 | 15 | 7 | 6 | 9 | 38 | 53 |
| 机械原理（`mechanical-theory-of-machines`） | 10 | 14 | 4 | 4 | 10 | 38 | 52 |
| 机械设计（`mechanical-machine-design`） | 6 | 14 | 4 | 4 | 10 | 38 | 52 |
| 马克思主义基本原理（`politics-marxism`） | 7 | 12 | 4 | 4 | 8 | 32 | 44 |
| 毛泽东思想和中国特色社会主义理论体系概论（`politics-mao-socialism`） | 9 | 11 | 1 | 1 | 10 | 32 | 43 |
| 习近平新时代中国特色社会主义思想概论（`politics-xi-thought`） | 11 | 12 | 3 | 3 | 9 | 33 | 45 |
| 中国近现代史纲要（`politics-history`） | 11 | 12 | 4 | 4 | 8 | 32 | 44 |
| 思想道德与法治（`politics-morality-law`） | 7 | 10 | 3 | 3 | 7 | 27 | 37 |
| 当代世界经济与政治（`politics-contemporary-world`） | 4 | 8 | 1 | 1 | 7 | 23 | 31 |
| 材料科学基础（`materials-science`） | 8 | 15 | 4 | 4 | 11 | 41 | 56 |
| 材料力学性能（`materials-mechanical-properties`） | 7 | 14 | 4 | 3 | 11 | 38 | 52 |
| 物理化学（`materials-physical-chemistry`） | 6 | 15 | 7 | 5 | 10 | 38 | 53 |
| 有机化学（`materials-organic-chemistry`） | 5 | 15 | 1 | 1 | 14 | 44 | 59 |
| 无机化学（`materials-inorganic-chemistry`） | 4 | 15 | 1 | 1 | 14 | 44 | 59 |
| 分析化学（`materials-analytical-chemistry`） | 5 | 15 | 2 | 2 | 13 | 43 | 58 |

> 新增题数按“每个考点补齐到 3 / 4 题”逐点计算；已有旧题超过该题量的考点不倒扣。若改用总量公式 `949×k−404`，按 3 / 4 题的下界分别为 2443 / 3392 题。以上均不含旧题改写与验证返修，实际题量以下一阶段确认的题量模板为准。

