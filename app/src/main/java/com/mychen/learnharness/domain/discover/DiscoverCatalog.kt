package com.mychen.learnharness.domain.discover

/**
 * 「发现」内置知识卡内容库（离线可用，不依赖网络或模型）。
 *
 * 共 32 张卡，8 个分类各 4 张，按分类顺序排列；每张卡是一幅原创插图配一段
 * 大众基础科普文字。正文为纯文本，用空行分段，不含 Markdown 语法或链接。
 * 插图键对应 `res/drawable-nodpi/discover_<key>.png`，同一幅插图可在同主题
 * 卡片间复用。
 *
 * id 为稳定标识（kebab-case）：收藏、发布、推荐去重与测试都依赖它，请勿
 * 随意改动。summary 约 18–32 个汉字，body 约 150–260 个汉字（2–3 段）。
 */
object DiscoverCatalog {

    /**
     * 全部知识卡，顺序为：数学、物理、生物、化学、天文与地球、经济与决策、
     * 学习与心理、计算机与逻辑，每个分类 4 张。
     */
    val cards: List<DiscoverCard> = listOf(
        DiscoverCard(
            id = "math-bayes",
            title = "贝叶斯定理",
            summary = "新证据出现后，原来的判断该改多少？贝叶斯定理给出一种算法。",
            body = """
                贝叶斯定理讲的是：拿到新证据后，怎样修正判断。它把“事情原本有多大的可能”和“如果事情为真，这份证据有多容易出现”结合起来，得到新的概率。公式写作 P(A|B) = P(B|A)P(A) / P(B)。

                最容易被忽略的是基础概率。假设一种病每一千人里约有一人患病，检测对患者灵敏度为九成九，对健康人有百分之一的假阳性。一千人里会查出十来个阳性，真正患病的却只有一人左右。所以阳性不等于确诊。

                越少见的病，阳性结果越可能是误报；证据越有区分度，判断改变得越多。贝叶斯思维不是固执或轻信，而是随新信息调整判断。
            """.trimIndent(),
            category = DiscoverCategory.MATH,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("贝叶斯定理", "条件概率", "基础概率", "概率更新"),
            art = DiscoverArt.PROBABILITY,
            readMinutes = 2,
        ),
        DiscoverCard(
            id = "math-pythagorean",
            title = "勾股定理",
            summary = "直角三角形两条直角边的平方和，恰好等于斜边的平方。",
            body = """
                在一个直角三角形里，两条直角边的平方和，正好等于斜边的平方，写成式子就是 a² + b² = c²，其中 c 是直角所对的斜边。例如两条直角边分别是 3 和 4，斜边就是 5。

                这条定理古已有之。中国古代把较短的直角边叫“勾”，较长的叫“股”，斜边叫“弦”，《周髀算经》里记载了“勾三股四弦五”。人们也常用拼图或面积关系来证明它。

                使用时要注意，它只适用于直角三角形，斜边一定对着直角。反过来，如果三角形三边满足 a² + b² = c²，它一定是直角三角形，这个逆定理常用来判断墙角是否成直角。
            """.trimIndent(),
            category = DiscoverCategory.MATH,
            level = DiscoverLevel.BASIC,
            tags = listOf("勾股定理", "直角三角形", "面积证明"),
            art = DiscoverArt.TRIANGLE,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "math-compound-interest",
            title = "复利与指数增长",
            summary = "利息也会生利息，这就是复利；它的力量来自持续的时间。",
            body = """
                复利说的是“利息也能生利息”。假设把 1000 元存入年利率 10% 的账户，第一年变成 1100 元；第二年按 1100 元计息，变成 1210 元，而不是 1200 元。时间越长，多出的部分越明显。

                线性增长每次加固定的量，指数增长每次乘以一个大于一的倍数：开始慢，后来突然显得很快。“72 法则”是常用估算：用 72 除以年化收益率，约等于本金翻倍的年数。

                复利也适用于债务和通胀，并受利率变化、税费等干扰。值得重视的是两条：收益率要稳定，时间要够长。也正因为后期增长惊人，任何“保证高收益”的承诺都值得警惕。
            """.trimIndent(),
            category = DiscoverCategory.MATH,
            level = DiscoverLevel.BASIC,
            tags = listOf("复利", "指数增长", "时间价值", "翻倍效应"),
            art = DiscoverArt.GROWTH,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "math-law-of-large-numbers",
            title = "大数定律",
            summary = "试验次数越多，事件发生的频率就越接近它的理论概率。",
            body = """
                抛一枚均匀硬币，正面朝上的概率是二分之一。只抛几次，结果可能一边倒；抛得足够多，正面出现的频率会稳定在二分之一附近。这种“次数越多，频率越接近概率”的规律，就是大数定律。

                严格地说，大数定律描述的是样本平均值随样本量增大而趋近总体期望值。它要求每次试验相互独立、分布相同，且期望值存在。它不是“抛了十次反面，接下来就该轮到正面”。硬币没有记忆，这就是赌徒谬误。

                大数定律也解释了为什么调查要讲样本量。样本太小时，偶然波动很容易被当成规律，有人称之为“小数定律”陷阱。看到小样本的惊人结论时，先问一句：样本够大吗？
            """.trimIndent(),
            category = DiscoverCategory.MATH,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("大数定律", "概率", "样本量", "赌徒谬误"),
            art = DiscoverArt.PROBABILITY,
            readMinutes = 2,
        ),
        DiscoverCard(
            id = "physics-newton-first",
            title = "牛顿第一定律",
            summary = "物体所受合力为零时，会保持静止或匀速直线运动。",
            body = """
                牛顿第一定律说：如果物体受到的合力为零，它就会保持静止，或者以恒定速度沿直线运动。物体不需要力来“维持”运动，力改变的是运动状态。这种保持原有运动状态的性质叫惯性，质量越大，惯性越大。

                日常生活中，摩擦力和空气阻力常常让我们以为“不推就会停”。其实停下来的原因正是这些阻力。公交车刹车时，乘客的身体仍想按原来的速度前进，于是向前倾；安全带正是用来约束这种惯性运动的。

                要注意，定律说的是合力为零，而不是完全不受力。物体匀速运动时可能受到多个力，只是相互抵消。牛顿第一定律也定义了惯性参考系，是经典力学的起点。
            """.trimIndent(),
            category = DiscoverCategory.PHYSICS,
            level = DiscoverLevel.BASIC,
            tags = listOf("牛顿第一定律", "惯性", "合力", "参考系"),
            art = DiscoverArt.FORCE,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "physics-energy-conservation",
            title = "能量守恒",
            summary = "能量不会凭空产生或消失，只会在不同形式之间转化。",
            body = """
                能量守恒定律说：孤立系统的能量总量保持不变。能量不会凭空产生或消失，只会从一种形式转化成另一种形式，或者从一个物体转移到另一个物体。势能、动能和化学能都是它的不同形式。

                生活中的“耗能”其实不是能量消失。电灯把电能变成光和热，汽车把燃料的化学能变成运动、热量和声音，最终很多能量以低温热能散到环境里。能量还在，却变得更难利用，所以我们觉得它被“用掉”了。

                爱因斯坦的质能关系式 E=mc² 说明，质量和能量是等价的，核反应中微小的质量变化会释放出巨大能量。现实中的能量转化总有损耗，工程师关心的是效率和能量的品质。
            """.trimIndent(),
            category = DiscoverCategory.PHYSICS,
            level = DiscoverLevel.BASIC,
            tags = listOf("能量守恒", "能量转化", "质能等价", "效率"),
            art = DiscoverArt.FORCE,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "physics-electromagnetic-induction",
            title = "电磁感应",
            summary = "变化的磁场会在闭合回路中激起电流，发电机和无线充电都源于此。",
            body = """
                电磁感应说的是：穿过闭合回路的磁通量变化时，回路中会出现感应电动势，进而产生感应电流。磁通量可以简单理解为穿过回路的磁感线数量。磁铁靠近或远离线圈，都会让它改变。

                这一现象由法拉第在 1831 年发现。感应电流的方向遵循楞次定律：它产生的磁场总是阻碍原磁通量的变化。推着磁铁靠近线圈时会感到一股“抵抗”的力，要得到电能就得克服它做功。

                电磁感应是电力工业的基础。发电机让线圈在磁场中转动，把机械能变成电能；无线充电靠变化的磁场在接收线圈里感应出电流。恒定磁场不会让静止线圈持续产生电流，关键在于“变化”。
            """.trimIndent(),
            category = DiscoverCategory.PHYSICS,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("电磁感应", "法拉第", "楞次定律", "发电机"),
            art = DiscoverArt.WAVE,
            readMinutes = 2,
        ),
        DiscoverCard(
            id = "physics-wave-frequency",
            title = "波与频率",
            summary = "波把振动和能量传出去，频率决定它每秒起伏多少次。",
            body = """
                波是振动或扰动在空间中的传播。把石子丢进水里，水面起伏向外扩散，水本身却没有跟着一路跑远，传播出去的是振动的状态和能量。波每秒完成全振动的次数叫频率，单位是赫兹；相邻波峰之间的距离叫波长。

                波速等于频率乘以波长。以声波为例，频率决定音调，频率越高声音越尖；振幅决定响度，振幅越大声音越响。可见光的频率从低到高大致对应从红到紫。

                声波依靠介质的振动传播，在真空中无法传播；光属于电磁波，不需要介质，真空中的光速是已知最快的速度。理解频率和振幅各决定什么，就能读懂很多关于声音、光和无线通信的说法。
            """.trimIndent(),
            category = DiscoverCategory.PHYSICS,
            level = DiscoverLevel.BASIC,
            tags = listOf("波动", "频率", "波长", "振幅"),
            art = DiscoverArt.WAVE,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "biology-photosynthesis",
            title = "光合作用",
            summary = "植物利用光能，把二氧化碳和水合成有机物并放出氧气。",
            body = """
                光合作用是绿色植物、藻类和某些细菌利用光能，把二氧化碳和水转变成有机物并释放氧气的过程。它把光能储存为化学能，也为几乎所有生态系统提供食物和氧气。

                光合作用主要发生在叶绿体中，分两大步骤。光反应需要光，在类囊体膜上进行，把水分解并释放氧气；随后的阶段不需要光，在叶绿体基质中利用前一步产生的能量，把二氧化碳固定成糖。植物呈绿色，是因为叶绿素吸收红光和蓝紫光较多，反射绿光。

                释放的氧气来自水而不是二氧化碳，这已由同位素示踪实验证实。植物自身也在不停进行细胞呼吸，白天光合作用通常强于呼吸作用，表现为净释放氧气。
            """.trimIndent(),
            category = DiscoverCategory.BIOLOGY,
            level = DiscoverLevel.BASIC,
            tags = listOf("光合作用", "叶绿体", "光反应", "氧气来源"),
            art = DiscoverArt.LEAF,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "biology-cellular-respiration",
            title = "细胞呼吸",
            summary = "细胞把有机物氧化分解，释放能量并制造通用的能量货币。",
            body = """
                细胞呼吸是细胞分解有机物，释放能量并储存在 ATP 中的过程。以葡萄糖为例，有氧时它最终被氧化成二氧化碳和水。它和燃烧很像，但细胞把能量分步释放，一部分存进 ATP，一部分变成热量。

                有氧呼吸主要在线粒体进行：葡萄糖先在细胞质中分解成丙酮酸，这一步叫糖酵解；产物进入线粒体后被彻底氧化，电子最终交给氧气生成水。氧气是电子传递链的最终受体，缺氧时链就停。

                缺氧或剧烈运动时，细胞能无氧呼吸，动物细胞产生乳酸，酵母菌产生酒精和二氧化碳，产能效率远低于有氧呼吸。日常说的“呼吸”指肺部气体交换，细胞呼吸却发生在每个活细胞。
            """.trimIndent(),
            category = DiscoverCategory.BIOLOGY,
            level = DiscoverLevel.BASIC,
            tags = listOf("细胞呼吸", "线粒体", "糖酵解", "无氧呼吸"),
            art = DiscoverArt.CELL,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "biology-dna-gene",
            title = "DNA 与基因",
            summary = "DNA 像一本说明书，基因是其中能指导合成蛋白质的段落。",
            body = """
                DNA 是大多数生物储存遗传信息的分子，多呈双螺旋结构，碱基按 A 与 T、C 与 G 配对。基因是 DNA 上的一段序列，其顺序决定制造哪些蛋白质，或调控其他基因。

                真核生物的 DNA 主要在核内，与蛋白质结合成染色体。遗传信息先转录成 RNA，再翻译成蛋白质，这被称为中心法则。不过基因并非决定一切：表达还受环境影响，许多性状由多个基因控制。

                人类大部分 DNA 并不编码蛋白质，不少序列调控基因表达。人与人的序列高度相似，正是微小差异与环境造就了个体间的不同。基因检测能提供线索，却无法凭一两个基因预言全部。
            """.trimIndent(),
            category = DiscoverCategory.BIOLOGY,
            level = DiscoverLevel.BASIC,
            tags = listOf("遗传信息", "基因表达", "双螺旋", "中心法则"),
            art = DiscoverArt.DNA,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "biology-natural-selection",
            title = "自然选择",
            summary = "适应环境的个体留下更多后代，有利的变异便在种群中增多。",
            body = """
                自然选择是演化的重要机制。同一物种的个体之间本来就存在可遗传的差异。资源有限时，更适应环境的个体往往留下更多后代，相关基因在种群中逐渐变多。

                变异不是“按照需要”产生的，而是随机出现，再被环境筛选。细菌抗药性就是例子：少数细菌原本就带抗性变异，用药后敏感细菌被大量杀死，抗性细菌反而获得空间并大量繁殖。

                “适者生存”的“适”指适应特定环境，而非强壮或聪明；环境改变后，优势也可能变成负担。自然选择作用于个体，改变的却是整个种群的特征分布，通常很缓慢。人工选择则按人类偏好筛选，狗和农作物品种多样就是这样来的。
            """.trimIndent(),
            category = DiscoverCategory.BIOLOGY,
            level = DiscoverLevel.BASIC,
            tags = listOf("自然选择", "演化", "遗传变异", "抗药性"),
            art = DiscoverArt.DNA,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "chemistry-atomic-structure",
            title = "原子结构",
            summary = "原子由原子核和核外电子组成，元素的区别在于质子数。",
            body = """
                原子是化学变化中不再分割的基本单位。中心是很小的原子核，由带正电的质子和不带电的中子组成；核外是带负电的电子。原子核占的空间极小，却集中了原子绝大部分的质量。

                决定元素种类的是质子数。质子数相同、中子数不同的原子互为同位素，例如氢的氕、氘、氚，中子数依次为零、一、二，化学性质相近，质量却不同。中性原子里电子数等于质子数；失去或得到电子后，原子就变成离子。

                电子并不像行星那样沿固定轨道绕核运行，而是在核周围形成按能级排布的电子云。最外层电子的数量对化学性质影响最大，这也解释了为什么同一族元素往往性质相似。
            """.trimIndent(),
            category = DiscoverCategory.CHEMISTRY,
            level = DiscoverLevel.BASIC,
            tags = listOf("原子结构", "质子", "同位素", "电子云"),
            art = DiscoverArt.ATOM,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "chemistry-chemical-bond",
            title = "化学键",
            summary = "原子通过得失或共享电子结合，形成离子键、共价键和金属键。",
            body = """
                化学键是原子间强烈的相互作用。离子键靠电子得失：金属原子失电子，非金属原子得电子，变成正负离子后靠静电吸引，如氯化钠。共价键靠共享电子对，如水分子。金属键靠金属原子交出价电子形成电子海，所以金属能导电、易延展。

                成键方式与最外层电子数和电负性有关。电负性相差大时易形成离子键，相差不大时往往形成共价键；电负性差异还会让化学键带极性，使分子一端偏正、另一端偏负。

                键的强弱不等于熔沸点高低。石墨层内的共价键很强，但层间作用较弱，所以容易滑动；水分子内是共价键，分子间还有更弱的氢键。决定物质宏观性质的常是分子间作用力。
            """.trimIndent(),
            category = DiscoverCategory.CHEMISTRY,
            level = DiscoverLevel.BASIC,
            tags = listOf("化学键", "离子键", "共价键", "金属键"),
            art = DiscoverArt.ATOM,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "chemistry-acid-base",
            title = "酸碱中和",
            summary = "酸和碱相遇生成盐和水，本质是氢离子与氢氧根离子结合。",
            body = """
                酸和碱是两类性质相对的物质。酸能给出氢离子，碱能结合氢离子。酸溶液里氢离子浓度较高，能使紫色石蕊变红；碱溶液里氢氧根离子浓度较高，能使石蕊变蓝。酸碱绝不能品尝或接触皮肤。

                中和反应中，氢离子与氢氧根离子结合成水，其余离子组成盐。像盐酸和氢氧化钠反应，生成氯化钠和水。恰好完全反应时溶液不一定呈中性；常温下 pH 等于七才表示中性。

                胃酸过多时，会用含氢氧化铝或碳酸氢钠的胃药，小苏打也能中和面团发酵产生的酸。酸碱强弱看电离程度，浓稀则指浓度，两者不同。强酸强碱腐蚀性强，溅到皮肤或眼睛应立即用大量清水冲洗并就医。
            """.trimIndent(),
            category = DiscoverCategory.CHEMISTRY,
            level = DiscoverLevel.BASIC,
            tags = listOf("酸碱中和", "氢离子", "指示剂", "胃酸"),
            art = DiscoverArt.FLASK,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "chemistry-periodic-law",
            title = "元素周期律",
            summary = "元素性质随质子数递增呈周期性变化，周期表是它的地图。",
            body = """
                元素周期律说的是：元素性质随质子数递增，呈现周期性变化。1869 年，门捷列夫按相对原子质量排列已知元素，发现性质按一定间隔重复出现，还在表中留下空位，预测了未知元素的性质，后来不少被证实。

                现代周期表按质子数排列：电子层数相同的元素在同一横行，即周期；最外层电子数相近的元素在同一纵列，即族。同一族元素化学性质相似，例如卤素易得电子，碱金属易失电子。

                同一周期从左到右，原子半径总体减小，金属性减弱、非金属性增强；同一主族从上到下，原子半径增大，金属性增强。根源是核电荷数与电子层数的变化。周期表能预测元素性质。
            """.trimIndent(),
            category = DiscoverCategory.CHEMISTRY,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("元素周期律", "周期表", "门捷列夫", "同族性质"),
            art = DiscoverArt.PERIODIC,
            readMinutes = 2,
        ),
        DiscoverCard(
            id = "earth-moon-phases",
            title = "月相",
            summary = "月亮本身不发光，月相变化源于我们观看受光半球的角度不同。",
            body = """
                月亮本身不发光，月光是它反射的太阳光。任何时候，太阳只能照亮月球面向它的一半。随着月球绕地球公转，日、地、月三者的相对位置不断改变，我们看到的被照亮部分随之变化，这就是月相。

                月相循环大致经历新月、蛾眉月、上弦月、凸月、满月、下弦月和残月，再回到新月，一个周期约 29.5 天。新月时月亮位于太阳和地球之间，亮面背对我们，几乎看不见；满月时地球在太阳和月亮之间，我们几乎看到整个亮面。月相不是地球影子遮挡造成的，那是月食。

                月亮每天大约比前一天晚升起五十分钟。月球自转与公转周期相同，因此始终以同一面朝着地球。
            """.trimIndent(),
            category = DiscoverCategory.EARTH,
            level = DiscoverLevel.BASIC,
            tags = listOf("月相", "朔望月", "地月关系", "潮汐锁定"),
            art = DiscoverArt.MOON,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "earth-seasons",
            title = "四季成因",
            summary = "四季更替主要因为地轴倾斜，使阳光直射点南北移动。",
            body = """
                四季更替的主因不是地球离太阳远近，而是地轴倾斜。地轴相对公转轨道面的垂线倾斜约 23.5 度，倾斜方向在公转中基本不变。北半球朝向太阳时，阳光更直射、白昼更长，接收热量更多；南半球则是冬季。

                地球一月初过近日点，七月初过远日点，恰与北半球冬夏相反，说明距离不是主因。阳光更直射时，同样一束光摊开面积更小，地面得到更多能量；白昼更长，加热时间也更长。两者叠加，造成季节差异。

                春分秋分时太阳直射赤道，全球昼夜大致等长。南北半球季节总是相反；赤道附近全年阳光变化小，季节差异不明显，高纬度冬季白昼很短，季节反差更大。
            """.trimIndent(),
            category = DiscoverCategory.EARTH,
            level = DiscoverLevel.BASIC,
            tags = listOf("四季", "地轴倾角", "直射点", "昼夜长短"),
            art = DiscoverArt.EARTH,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "earth-water-cycle",
            title = "水循环",
            summary = "水在海洋、大气和陆地之间循环，太阳能和重力驱动着它。",
            body = """
                水循环是水在地球各圈层之间迁移转化的过程。太阳照射使海洋、湖泊和土壤中的水蒸发，植物也通过蒸腾把水汽送入大气。水汽上升冷却凝结成云，云滴增大到空气托不住时，就以雨、雪降落。落到陆地的水，一部分渗入地下，一部分汇成河流，最终流回海洋。

                驱动循环的能量来自太阳，重力让降水和径流回到低处。它把热量从低纬度带向高纬度，也把水从海洋输送到陆地，是淡水资源更新的基础。

                水循环各环节都可能受人类活动影响：硬化地面会减少下渗、增加径流，砍伐森林影响蒸腾，污染则会降低可用水量。淡水更新速度和分布有限，节约用水和保护水源始终重要。
            """.trimIndent(),
            category = DiscoverCategory.EARTH,
            level = DiscoverLevel.BASIC,
            tags = listOf("水循环", "蒸发", "降水", "径流"),
            art = DiscoverArt.WATER,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "earth-plate-tectonics",
            title = "板块运动",
            summary = "岩石圈分为若干板块，它们的相对运动塑造了地震、山脉和大陆。",
            body = """
                地球最外层的岩石圈分成许多板块，漂浮在较软的地幔之上，随地幔对流和自身重力缓慢移动，每年只移动几厘米。大陆漂移的想法由魏格纳在二十世纪初提出，后来海底扩张和古地磁证据支持了板块构造学说。

                板块边界是地质活动最活跃的地方。板块相互分离时形成大洋中脊和裂谷；碰撞时，密度大的大洋板块俯冲到另一板块之下，形成海沟和火山弧，大陆板块相撞则隆起成高大山脉，喜马拉雅山就是这样形成的；板块错动滑过时易发生地震。

                板块运动还解释了大西洋在变宽、红海正孕育新的大洋。它的能量来自地球内部，与太阳辐射关系不大，和气候系统是两套驱动。
            """.trimIndent(),
            category = DiscoverCategory.EARTH,
            level = DiscoverLevel.BASIC,
            tags = listOf("板块构造", "地幔对流", "俯冲带", "地震带"),
            art = DiscoverArt.EARTH,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "economics-opportunity-cost",
            title = "机会成本",
            summary = "选择一件事的代价，是放弃的其他选项中最有价值的那一个。",
            body = """
                经济学里的成本不只有花出去的钱，还包括机会成本，也就是为了做这件事而放弃的其他选择中，价值最高的那一个。比如周末看电影，代价除了票价，还有这几个小时本可用来学习或兼职的价值。

                机会成本提醒我们，所谓“免费”往往只是成本换了一种形式。排队领赠品，付出的是时间；把钱放活期，放弃的是其他投资的回报。做决策时应比较全部收益和全部成本。

                已经发生且无法收回的支出叫沉没成本，它不该影响当前决策。电影票已经买了，电影却很难看，继续看完并不会让票钱回来，反而搭上更多时间。
            """.trimIndent(),
            category = DiscoverCategory.ECONOMICS,
            level = DiscoverLevel.BASIC,
            tags = listOf("机会成本", "沉没成本", "决策", "取舍"),
            art = DiscoverArt.BALANCE,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "economics-supply-demand",
            title = "供需关系",
            summary = "价格由供给和需求共同决定，涨价与降价又在反过来调节它们。",
            body = """
                价格和买卖数量相互影响。需求指消费者在不同价格下愿意且能够购买的数量，一般价格越高，需求量越少；供给指生产者愿意出售的数量，价格越高，供给量越大。两者相等时的价格叫均衡价格。

                价格低于均衡水平时，需求大于供给，出现短缺，涨价压力随之而来；价格高于均衡水平时，供给大于需求，出现过剩，卖方会降价。这种调节让短缺或过剩逐渐缓解。

                价格变化引起沿曲线的数量变化，而收入、技术、政策等变化会让整条曲线移动。现实中，垄断、信息不对称、外部性和政府管制都会让结果偏离完全竞争模型；比如房租限价短期帮助租客，长期可能减少房源。
            """.trimIndent(),
            category = DiscoverCategory.ECONOMICS,
            level = DiscoverLevel.BASIC,
            tags = listOf("供需关系", "均衡价格", "短缺", "过剩"),
            art = DiscoverArt.SUPPLY,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "economics-marginal-utility",
            title = "边际效用",
            summary = "每多得到一件，带来的满足感往往递减，这就是边际效用递减。",
            body = """
                效用是消费带来的满足感，边际效用是每多消费一单位带来的额外满足。口渴时第一杯水很解渴，第二杯仍舒服，第三杯就平淡。每多得到一件，新增满足往往递减，这叫边际效用递减。

                总效用是每单位边际效用的累加。消费增加时，总效用先上升，边际效用为零时最大，继续消费可能下降。这也解释了水与钻石的悖论：水对生命极其重要，但水多，边际效用不高；钻石用处有限却稀少，边际效用反而高。

                边际思维很有用。理性消费者会调整支出，让每一元钱带来的边际效用大致相等；商家定价、政府收税也要考虑边际激励。重要的不是总数多少，而是再增加一单位会怎样。
            """.trimIndent(),
            category = DiscoverCategory.ECONOMICS,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("边际效用", "效用递减", "总效用", "边际思维"),
            art = DiscoverArt.GROWTH,
            readMinutes = 2,
        ),
        DiscoverCard(
            id = "economics-inflation",
            title = "通胀与购买力",
            summary = "物价持续上涨，同样多的钱能买到的东西变少，购买力随之下降。",
            body = """
                通货膨胀指大多数商品和服务的价格在一段时间里持续上涨。物价上涨后，同样一百元能买到的东西变少，购买力就下降。衡量通胀通常看消费者价格指数，它追踪一篮子商品和服务的价格。

                通胀原因有需求拉动、成本推动和货币因素：需求旺盛而供给跟不上，价格会被推高；能源和工资成本上升，也会传导到售价；货币供给增长过快，则可能带来普遍涨价。温和通胀通常无碍，恶性通胀则会扰乱储蓄、工资和合同。

                通胀还影响借贷和储蓄。名义利率减去通胀率，大致就是实际利率；存款利率低于通胀率时，购买力就会缩水。理解通胀有助于读懂利率、工资和回报的含义。
            """.trimIndent(),
            category = DiscoverCategory.ECONOMICS,
            level = DiscoverLevel.BASIC,
            tags = listOf("通货膨胀", "购买力", "实际利率", "物价指数"),
            art = DiscoverArt.GROWTH,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "learning-forgetting-curve",
            title = "遗忘曲线",
            summary = "学过的内容会先快后慢地淡忘，及时复习能明显减缓遗忘。",
            body = """
                遗忘曲线描述的是记忆随时间流逝而减弱的过程。心理学家艾宾浩斯在十九世纪用无意义音节做实验，发现刚学完时遗忘最快，之后逐渐变慢：不复习的话，很多内容会在最初一段时间迅速淡忘。

                不过，它不是适用于所有人的统一公式。无意义音节很难与已有知识建立联系，遗忘得更快；有意义的材料、带情绪的事件和反复使用的技能，保持时间会长得多。遗忘也不全是坏事，它能帮我们筛掉无关信息。

                对学习而言，最有价值的启示有两点：一是及时复习，在快要忘记时重新回忆，比一次性长时间重复更有效；二是用主动回忆和间隔安排来加固记忆。睡个好觉也有帮助。
            """.trimIndent(),
            category = DiscoverCategory.LEARNING,
            level = DiscoverLevel.BASIC,
            tags = listOf("遗忘曲线", "艾宾浩斯", "记忆", "及时复习"),
            art = DiscoverArt.MEMORY,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "learning-spaced-repetition",
            title = "间隔重复",
            summary = "把复习分散到逐渐拉长的时间间隔里，比集中突击记得更久。",
            body = """
                间隔重复是把复习分散到不同时间点，并随记忆变牢逐渐拉长间隔。集中突击能在短期取得不错成绩，但遗忘也快；间隔重复在快要忘记时重新提取，记忆保持时间会明显延长。

                为什么有效？记忆模糊时，主动回想需要更多努力，这种费力的提取会强化记忆痕迹；连续重复同一内容时，大脑觉得太熟悉，往往只是“我早已记住”的错觉。搭配自测，效果通常比单纯重读更好，这就是测试效应。

                实用做法是制作问答卡片，按答对拉长间隔、答错缩短间隔的规则复习；同时把不同主题穿插练习，避免只熟悉一种顺序。它适合记单词、公式和概念，但技能仍要配合实际练习。
            """.trimIndent(),
            category = DiscoverCategory.LEARNING,
            level = DiscoverLevel.BASIC,
            tags = listOf("间隔重复", "主动回忆", "测试效应", "记忆卡片"),
            art = DiscoverArt.MEMORY,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "learning-deliberate-practice",
            title = "刻意练习",
            summary = "没有目标的重复只是熟练，刻意练习要有明确目标、反馈和针对性。",
            body = """
                刻意练习是一种有明确目标、高度专注、能获得及时反馈的练习方式。它不是重复已经会的东西，而是针对薄弱环节设计任务，比如弹琴时放慢速度专练某段指法。心理学家艾利克森研究专家成长时提出这一概念，强调质量比时长更关键。

                它要求目标具体且略有难度，能让人走出舒适区；注意力集中；有及时反馈，知道哪里做对、哪里做错；并能反复调整。最好有教练指导，帮助发现自己看不到的问题。

                流行的“一万小时法则”是对艾利克森研究的简化转述，他本人并不认为凑够时长就能成为专家。对普通人来说，把大目标拆成小技能、专注练习并定期复盘，就能扎实进步。
            """.trimIndent(),
            category = DiscoverCategory.LEARNING,
            level = DiscoverLevel.BASIC,
            tags = listOf("刻意练习", "反馈", "舒适区", "一万小时法则"),
            art = DiscoverArt.FOCUS,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "learning-cognitive-load",
            title = "认知负荷",
            summary = "工作记忆容量有限，学习材料的设计要减少无关负担、聚焦核心。",
            body = """
                认知负荷理论研究学习时工作记忆的负担。工作记忆容量有限，通常只能记住几项内容；长期记忆却几乎无限，能把知识组织成组块。学习就是把新信息加工后存入长期记忆；负担过重，理解就会卡住。

                认知负荷分三类：内容难度决定的内在负荷、呈现方式不当带来的外在负荷，以及构建知识的相关负荷。图文分开、注释混乱、无关装饰都会白白占用工作记忆；把图和说明放在一起对照，能减少查找。

                它提醒我们，信息并非越多越好：专家轻松处理的内容，对新手可能是重负，这就是专长反转效应。设计课程和界面时，减少干扰、分步骤呈现，能让工作记忆用在刀刃上。
            """.trimIndent(),
            category = DiscoverCategory.LEARNING,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("认知负荷", "工作记忆", "组块", "专长反转"),
            art = DiscoverArt.FOCUS,
            readMinutes = 2,
        ),
        DiscoverCard(
            id = "tech-binary",
            title = "二进制",
            summary = "只用零和一计数，每一位代表二的幂，这就是计算机的语言。",
            body = """
                二进制是只用零和一计数的进位制，逢二进一，每一位代表二的幂。例如 1011 各位分别代表 8、4、2、1，加起来是十进制的 11。每一位叫一个比特，即 bit。

                计算机偏爱二进制，是因为电路容易区分两种稳定状态，比如通电与断电。用两种状态表示零和一，抗干扰强，电路也更简单可靠。若用十进制，得区分十种电压，成本和出错率都高得多。

                二进制不只用来表示数字。按约定编码，文字、图片和声音都能变成比特：字符集把文字映射为数字，图片把颜色编码为数值，声音则采样量化。理解二进制，就理解了数字设备如何把信息还原为是非状态。
            """.trimIndent(),
            category = DiscoverCategory.TECH,
            level = DiscoverLevel.BASIC,
            tags = listOf("二进制", "比特", "编码", "进位制"),
            art = DiscoverArt.BINARY,
            readMinutes = 1,
        ),
        DiscoverCard(
            id = "tech-algorithm-complexity",
            title = "算法复杂度",
            summary = "输入越大，算法耗时如何增长？大 O 记号比较的是增长趋势。",
            body = """
                算法复杂度衡量：输入变大时，算法需要的时间和内存怎样增长。常用大 O 记号描述趋势，比如 O(n) 表示耗时与规模成正比，O(n²) 表示按平方增长。它忽略常数和低次项，只看长期趋势。

                复杂度从快到慢：常数、对数、线性、线性对数、平方和指数。有序数组用二分查找，每次缩小一半，是对数时间；逐个检查是线性时间；高效的比较排序能达到 O(n log n)。

                选算法要看数据规模和实际限制。n 很小时，差别可能被常数开销掩盖；n 很大时，差的算法会慢得难以接受。空间复杂度描述额外内存的增长，很多问题要权衡时间和空间。
            """.trimIndent(),
            category = DiscoverCategory.TECH,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("时间复杂度", "增长趋势", "二分查找", "空间复杂度"),
            art = DiscoverArt.BINARY,
            readMinutes = 2,
        ),
        DiscoverCard(
            id = "tech-syllogism",
            title = "三段论",
            summary = "从两个前提出发得出结论，形式有效且前提为真，结论才可靠。",
            body = """
                三段论是一种经典的演绎推理形式，由两个前提推出一个结论。比如：所有人都会死，苏格拉底是人，所以苏格拉底会死。第一个前提给出一般规则，第二个前提把对象归入规则，结论再把它应用到对象上。

                但三段论并非怎么拼都行。推理是否成立看形式，前提是否可靠看内容。例如“所有猫都是动物，所有狗都是动物，所以所有狗是猫”，前提为真，结论却明显错误，问题在于中项“动物”没有把猫和狗恰当联系起来。

                三段论有效，只保证前提为真时结论必真，并不保证前提本身为真。既有效又前提为真的论证才叫可靠。争论中既要检查形式，也要审查前提和隐藏假定。
            """.trimIndent(),
            category = DiscoverCategory.TECH,
            level = DiscoverLevel.ADVANCED,
            tags = listOf("三段论", "演绎推理", "有效性", "可靠性"),
            art = DiscoverArt.LOGIC,
            readMinutes = 2,
        ),
        DiscoverCard(
            id = "tech-logical-fallacies",
            title = "常见逻辑谬误",
            summary = "识别诉诸人身、以偏概全等常见谬误，帮我们看清论证里的漏洞。",
            body = """
                逻辑谬误是论证中看似有理、实则不成立的说法。比如诉诸人身：不讨论观点而攻击提出者；稻草人：歪曲对方立场，使其更易反驳；虚假两难：把复杂问题简化成非此即彼。它们情绪饱满，却绕开真正的问题。

                另一类与因果和证据有关。以偏概全是用很少的个例推出普遍结论；滑坡论证是断言一连串后果必然发生却不给证据；事后归因是把先后出现当成因果。还有诉诸权威、从众、循环论证等，共同点是听着有理，理由却不足。

                识别谬误时，先弄清对方的主张和理由，再检查有无隐藏假定、证据是否相关。指出谬误不等于结论一定错误，只是论证还不足以支持结论。
            """.trimIndent(),
            category = DiscoverCategory.TECH,
            level = DiscoverLevel.BASIC,
            tags = listOf("逻辑谬误", "以偏概全", "诉诸人身", "批判性思维"),
            art = DiscoverArt.LOGIC,
            readMinutes = 1,
        ),
    )

    private val cardsById: Map<String, DiscoverCard> = cards.associateBy { it.id }

    /** 按稳定 id 查找知识卡；id 不存在时返回 null。 */
    fun byId(id: String): DiscoverCard? = cardsById[id]
}
