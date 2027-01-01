# 验证记录 · 历史知识库（gks-history）

- 验证者：gks-v-history
- 日期：2027-01-01
- 复核轮次：第 2 轮（修复后复核；作者修订任务 task-104 已完成）
- 结论：通过
- 结构校验：`node syllabus/tools/validate-syllabus.mjs --subject=history` → PASS（0 error / 0 warning；44/40 点，7/7 模块；42/44 点关联 19 个 gext 题组）
- 说明：初轮验证发现的 B1–B6 六项阻塞性事实/时间错误，已由作者在 `syllabus/data/history/` 修订（task-104）；本轮逐条重读相关点及相邻点、抽核 N1–N15 的修订结果并重新运行校验，B1–B6 全部关闭，未发现新的阻塞问题，结论更新为“通过”。

## 覆盖核对

### 一、模块、点数与逐模块结论

| gks-history 模块标题 | moduleId | 点数 | 覆盖课标条目 | 模块结论 |
|---|---|---:|---|---|
| 必修·中国古代史 | `history-compulsory-ancient` | 8 | 必修 1.1–1.6 | 通过：B1 已关闭；N3、N4 已处理 |
| 必修·中国近现代史 | `history-compulsory-modern` | 10 | 必修 1.7–1.14 | 通过：N5、N8、N12 已处理 |
| 必修·世界史 | `history-compulsory-world` | 9 | 必修 1.15–1.24 | 通过：N6、N7、N12 已处理 |
| 选择性必修1·国家制度与社会治理 | `history-selective-1` | 5 | 选必1 1.1–1.6 | 通过：B2–B4 已关闭；N1–N3、N14 已处理 |
| 选择性必修2·经济与社会生活 | `history-selective-2` | 4 | 选必2 2.1–2.6 | 通过：B5、B6 已关闭；N12 已处理 |
| 选择性必修3·文化交流与传播 | `history-selective-3` | 4 | 选必3 3.1–3.7 | 通过：N9、N10、N12 已处理 |
| 史料实证、历史解释与开放性论述 | `history-methods` | 4 | 核心素养、学业质量、命题建议（跨模块） | 通过：N11、N13、N15 已处理 |

- **总量与均衡**：44/40 点，7/7 模块，每模块 4–10 点（8/10/9/5/4/4/4），均达到“每模块 ≥4”；未超过 target+8。必修中国史 18 点、世界史 9 点，中国近现代史 10 点，选必三个模块共 13 点，世界史与中国近现代史没有被边缘化。修订未增删知识点、未改变 ID 和模块结构。
- **课标条目覆盖**：43/43 个必修与选择性必修条目均至少被一个知识点实质覆盖；未发现漏掉 1.1–1.24 或选必模块 1–3 的整条要求。选必2、选必3 各 4 点覆盖 6、7 个条目，属于一知识点合并两个课标条目，内容密度较高但无缺项；修订后的 `contentRequirements` 仍覆盖各条要求，见 N12 复核。
- **必修 1.1–1.24 对应关系**：1.1→`gks-history-ancient-origins`；1.2→`gks-history-ancient-spring-autumn`、`gks-history-ancient-hundred-schools`；1.3→`gks-history-ancient-qin-han`；1.4→`gks-history-ancient-wei-jin`、`gks-history-ancient-sui-tang`；1.5→`gks-history-ancient-song-yuan`；1.6→`gks-history-ancient-ming-qing`；1.7→`gks-history-modern-late-qing-invasion`、`gks-history-modern-late-qing-reform`；1.8→`gks-history-modern-xinhai`、`gks-history-modern-beiyang-newculture`；1.9→`gks-history-modern-may-fourth-party`、`gks-history-modern-national-revolution`；1.10→`gks-history-modern-resistance`；1.11→`gks-history-modern-liberation`；1.12、1.13→`gks-history-modern-prc-socialism`；1.14→`gks-history-modern-reform-era`；1.15→`gks-history-world-ancient-civilizations`；1.16→`gks-history-world-medieval`；1.17→`gks-history-world-global-connections`；1.18→`gks-history-world-bourgeois`；1.19→`gks-history-world-industrial`；1.20→`gks-history-world-marxism`；1.21→`gks-history-world-colonial`；1.22→`gks-history-world-wars`；1.23、1.24→`gks-history-world-cold-war-contemporary`。
- **选必 1–3 对应关系**：选必1 1.1→`gks-history-sel1-political-system`，1.2→`gks-history-sel1-officials`，1.3→`gks-history-sel1-law`，1.4→`gks-history-sel1-ethnic-diplomacy`，1.5、1.6→`gks-history-sel1-fiscal-grassroots`；选必2 2.1、2.2→`gks-history-sel2-food-tools`，2.3→`gks-history-sel2-trade`，2.4、2.5→`gks-history-sel2-settlement-transport`，2.6→`gks-history-sel2-health`；选必3 3.1→`gks-history-sel3-chinese-culture`，3.2、3.3→`gks-history-sel3-world-culture-migration`，3.4、3.5→`gks-history-sel3-trade-war`，3.6、3.7→`gks-history-sel3-heritage-info`。
- **方法模块定位**：课标没有独立的“方法”模块，`history-methods` 属 plan 明定的“跨模块”，其依据是学科核心素养（PDF 第 12–15 页）、学业质量水平（第 49–52 页）、实施建议与命题建议（第 66–67 页）及附录 1（第 78–79 页），不是把选修课程模块 1“史学入门”、模块 2“史料研读”的专题条目直接列为必考。修订后 4 个方法点的 boundary 已明确方法框架/拓展与选修课程专题的区别（N15）。
- **未纳入范围**：未引用选修课程（任选）模块 1–2 作为知识点依据；未发现把选必专题写成“必考”或把大学先修内容列为核心考点。课标中的“选修（任选）”内容未进入本库 44 点。

## 独立核验摘要

### 复核方法、范围与局限

- **初轮范围**：通读 7 个模块全部 44 点；对照 `sources/extracted/history.txt` 的 `=== PAGE N ===` 标记与 plan，核对课标“四、课程内容”必修 1.1–1.24（物理第 20–25 页）、选必模块 1（第 31–32 页）、模块 2（第 35 页）、模块 3（第 38–39 页）；另读选修课程模块 1–2（第 41–48 页）仅用于边界核对。方法依据核对第 12–15、49–52、66–67、78–79 页。
- **复核轮范围**：逐条重读 B1–B6 所在 4 点（`gks-history-ancient-wei-jin`、`gks-history-sel1-officials`、`gks-history-sel1-fiscal-grassroots`、`gks-history-sel2-health`），并复核相邻的 `gks-history-ancient-sui-tang`、`gks-history-ancient-song-yuan`、`gks-history-ancient-qin-han`、`gks-history-ancient-ming-qing`、`gks-history-sel1-ethnic-diplomacy`、`gks-history-modern-national-revolution`、`gks-history-modern-reform-era`、`gks-history-world-ancient-civilizations`、`gks-history-world-medieval`、`gks-history-sel3-chinese-culture`、`gks-history-sel3-world-culture-migration` 及方法 4 点；对 N1–N15 逐项核对；全量重跑字段/字数/重合/合规/页码/relatedGext 扫描。
- **页码/章节核查范围**：初轮 44/44 点（100%）逐点核对，复核轮全量比对 `curriculumRef` 未变（仅 `gks-history-methods-sources` 页码由 78–79 精确为 79），**页码或章节号错误 0 处**；每模块均超过 2 点。
- **结构与基准题**：只读运行 validator（0 error / 0 warning）；脚本核对 ID 唯一、字段条数、知识块/要点数、字数、外链/图片/占位/题目 ID；复核轮确认 44 点、7 模块、42/44 关联、19 个 gext 题组未变。初轮通读 19 个 `gext-history-*` 题的 95 道题干、抽读关键选项；本轮核对 relatedGext 未改动，关联判断沿用初轮结论。
- **局限与不确定项**：未取得统编纸质教材/教师教学用书的原始 PDF 逐字比对；初轮对年代、制度、典籍等高危点的外部核对（统编教材配套教学资料、词典、教学题库）仅作辅助，B1–B6 的修订依据与这些通行教材结论一致。未重新验证 gext 题库本身的质量；未对全文每一句做数据库级查重或外部事实核查；“未发现”不等于绝对无错。本轮复核聚焦修订点、相邻点、N1–N15 及全量结构与引用扫描；未运行 build。N6 中玛雅文明仍同时见于 1.15 与 1.16：1.15 作为早期美洲文明代表、1.16 作为中古美洲文明，属跨点呼应，经复核不构成年代矛盾，保留为非阻塞的可选优化；N14 中选必1 1.1 西方政治体制仍以概述为主，亦属后续可选优化，不影响通过。

### gks-history · 必修·中国古代史（`history-compulsory-ancient`）

**模块结论：通过。** 8 点覆盖必修 1.1–1.6，无缺项。B1 已关闭：`gks-history-ancient-wei-jin` 改为“江南地区得到开发，为经济重心南移奠定基础”；相邻的 `gks-history-ancient-sui-tang` 增补“安史之乱后，经济重心开始南移”，`gks-history-ancient-song-yuan` 保持“经济重心南移在南宋完成”；三点构成“奠定基础—安史之乱后开始—南宋完成”的一致时间链，全科已无其他提前表述。N3 已处理：`gks-history-ancient-qin-han` 写“汉宣帝时（前 60 年）设西域都护府”，易错点同步为“公元前 60 年（汉宣帝时）”，与 `gks-history-sel1-ethnic-diplomacy` 一致；N4 已处理：明清点易错点改为“军机处是皇帝直接控制的机要机构，军机大臣由亲信充任、轮流值班、跪受笔录”。重点核对未发现新矛盾：分封/宗法/礼乐、商鞅变法（前 356 年、非中央集权）、秦统一与郡县（前 221/前 209/前 207）、汉武帝制度（推恩令、中朝、刺史、五铢、尊崇儒术、前 60 年西域都护府）、魏晋政权时间线（220/221/229/266/280/316/317/439/494）与孝文帝改革、隋唐（581/589/618、三省六部、科举、780 年两税法、755–763 年安史之乱、907 年唐亡）、宋元（916/960/1038/1115/1125/1127/1206/1271/1276/1279、王安石变法 1069–1085、交子、宣政院、澎湖巡检司）、明清（内阁、军机处、1662/1684/1689/1727/1757/1762、一条鞭法 1581、摊丁入亩、进步思想、南海诸岛及钓鱼岛表述）均准确；无新增问题。

### gks-history · 必修·中国近现代史（`history-compulsory-modern`）

**模块结论：通过。** 10 点覆盖 1.7–1.14，晚清、辛亥革命、北洋与新文化、五四与中共、国民革命与革命新道路、抗战、解放战争、新中国与改革开放齐全。N5 已处理：`gks-history-modern-national-revolution` 改为“博古、李德等人在军事指挥上犯‘左’倾错误，导致第五次反‘围剿’失败”，与统编教材直接军事指挥口径一致；N8 已处理：`gks-history-modern-reform-era` 补充了邓小平理论、“三个代表”重要思想、科学发展观各自回答的核心问题/指导意义及写入党章时间；N12 已处理：本模块各点 `contentRequirements` 均改写为概括转述，未丢失课标要点。复核重点：十四年抗战从 1931 年起算；平型关大捷明确为八路军配合正面战场太原会战取得的胜利，百团大战归敌后战场；1937 年 9 月统一战线正式形成；正面/敌后战场、中流砥柱、东方主战场、开罗会议/波茨坦公告/台湾光复（1945-10-25）；1945/1946/1947/1948–1949/1949 政协；1950–1953 抗美援朝、1950–1952 土改、1953 总路线、1954 宪法、1956 三大改造与八大、1958/1959–1961/1966–1976、1964/1967/1970/1971/1972；1978/1980/1984/1988/1990/1992/1997/1999/2001/2008/2012/2017/2021——均准确。近现代史表述稳妥，无编造数据、档案或人物言论；修订未引入新矛盾。

### gks-history · 必修·世界史（`history-compulsory-world`）

**模块结论：通过。** 9 点覆盖 1.15–1.24，古代文明、中古世界、新航路、人文主义与资本主义制度、工业革命、马克思主义、殖民体系与亚非拉独立运动、两次世界大战与十月革命、冷战与当代世界齐全。N6 已处理：`gks-history-world-ancient-civilizations` 的 1.15 段不再列阿兹特克、印加，仅保留玛雅文明；`gks-history-world-medieval` 明确“美洲有玛雅文明以及中古后期兴起的阿兹特克、印加文明”，年代与教材一致。N7 已处理：`gks-history-world-global-connections` 增补“地图绘制技术进步”及“远洋航行拓展了人类的世界视野和认识世界的能力”，正面对应 1.17。N12 已处理：本模块 `contentRequirements` 已转述。复核重点：476/1453、1492/1497–1498/1519–1522、1640/1688/1689、1775–1783/1776/1787/1861–1865、1789/1792/1875/1871、1917 二月革命/四月提纲/11 月 7 日十月革命、1920 国联、1929–1933 大危机、1938 慕尼黑/1939/1941/1942/1944/1945、1947 杜鲁门主义/1949 北约/1955 华约、1961 不结盟/1964 七十七国集团、1991 苏联解体、1960 非洲独立年/1990 纳米比亚/1995 WTO 等均准确；非欧洲中心论处理未变。无新增问题。

### gks-history · 选择性必修1·国家制度与社会治理（`history-selective-1`）

**模块结论：通过。** 5 点覆盖选必1 1.1–1.6。B2 已关闭：`gks-history-sel1-officials` 现写“明代京察（京官）六年一次、外察（外官，亦称大计）三年一次，清代京察、大计均三年一次”；N1 同步拆为“1855 年建立不受党派干涉的文官委员会；1870 年枢密院令规定多数文官须经公开竞争考试，文官制度最终形成”，1883 年《彭德尔顿法》保留。B3、B4 已关闭：`gks-history-sel1-fiscal-grassroots` 现写“战国各国编排民户、制定户籍，秦国献公时‘为户籍相伍’；汉代百姓编户入籍，成为‘编户齐民’，政府每年‘案比’”；“隋朝实行‘大索貌阅’，核验户口；唐朝承隋制、管理更严，户籍三年一造，并有‘团貌’核验”；N2 同步限定“清前期保甲与户籍并行，乾隆年间户籍永停编审后以保甲为主”，并把个税改为“2018 年修法、2019 年起实行综合与分类相结合”。N3 已处理：本模块民族点两处均写“汉宣帝时设西域都护府”，与秦汉点一致；N14 的 plan sourceNote 已由 lead 修正，1.1 西方政治体制仍以概述为主属后续可选优化。复核未发现新矛盾：秦前后政治体制、宰相与地方层级、西方政治体制与共和制、世官—军功爵—察举—九品中正—科举、监察、法律与教化、民族/边疆/朝贡/国际法/民族区域自治/外交、货币/赋税/户籍/基层/救济/社保等链条完整；1853/1855/1870/1883、1993/2005/2006、1949/1954/1982/1997/1999/2014/2020、1625/1648/1815/1945、1947/1949/1954/1984、1953–1954/1955/1971/1979/2001/2013、1944/1971/1999、1799/1936/1980/2018、1601/1880s/1935/1942 等年代准确。

### gks-history · 选择性必修2·经济与社会生活（`history-selective-2`）

**模块结论：通过。** 4 点覆盖选必2 2.1–2.6。B5 已关闭：`gks-history-sel2-health` 改为“成书于战国至西汉间的《黄帝内经》总结先秦、秦汉医家经验，奠定中医理论基础”。B6 已关闭：同一知识点改为“18 世纪晚期英国医生琴纳发明牛痘接种法，1805 年牛痘接种法传入中国（澳门）”；“19 世纪中叶后，传教士医生在广州、上海等地办医院、译医书，西医进一步传播”；易错点同步为“18 世纪晚期琴纳发明……1805 年已传入中国（澳门），早于鸦片战争”。N12 已处理：本模块 `contentRequirements` 已转述。复核重点：食物起源与物种交流、现代农业、工具—工厂—人工智能、商业/货币/信贷/契约、世界市场、GATT 1947/WTO 1995、布雷顿森林 1944/1971/2008、村落城市/民居/城市化/交通、疫病/中医药/西医/现代医疗卫生（WHO 1948、1980 消灭天花、2003/2020）均准确；选必2 2.1–2.6 每条均有落点；无新增问题。

### gks-history · 选择性必修3·文化交流与传播（`history-selective-3`）

**模块结论：通过。** 4 点覆盖选必3 3.1–3.7。N9 已处理：`gks-history-sel3-chinese-culture` 改为“中华文明绵延不断，是世界古老文明中唯一延续不断的一支”。N10 已处理：`gks-history-sel3-world-culture-migration` 补充美洲（玛雅、阿兹特克、印加的天文历法、建筑与农业成就）、非洲（阿克苏姆、马里、桑海及斯瓦希里文化、贝宁青铜艺术等）、大洋洲（毛利人的雕刻、歌舞与航海传统）；“阿拉伯数字”注明“源于印度而经阿拉伯人改造传播”；犹太人内容移至现代，写“1948 年建立以色列国”。N12 已处理：本模块 `contentRequirements` 已转述。复核重点：中华文化内涵/五性/东亚文化圈/四大发明/儒家影响/当代转化、世界文化多样性、人口迁徙与文化认同、丝绸之路与战争文化碰撞、教育/出版/翻译/图书馆博物馆、1985 加入公约/1987 首批六处/2010 京剧入非遗、信息时代文化共享与新课题等均准确；无新增问题。

### gks-history · 史料实证、历史解释与开放性论述（`history-methods`）

**模块结论：通过。** 4 点覆盖史料类型/辨析与实证（含素养水平 1–4）、时空定位/分期/因果比较、唯物史观与历史评价、开放性论述与规范表达。N11 已处理：`gks-history-methods-evaluation` 的社会形态写为“社会主义社会（即共产主义社会的第一阶段）”，与课标“共产主义社会”和教材表述兼容。N13 已处理：`gks-history-methods-sources` 的附录页码改为“PDF 第 13、49–52、79 页”，与“3. 史料实证”在附录第 79 页一致（不再列附录起始页 78）。N15 已处理：4 个方法点的 boundary 均注明相关方法框架/拓展不等同于选修课程“史学入门/史料研读”的专题必考，其中史料点明确第一手/第二手、有意/无意、水平 1–4 属方法拓展与常见分析框架。复核重点：一手/二手、有意/无意、“孤证不立”“论从史出”、二重证据法、古今地名、史实与解释、因果层次、历史解释多样性、唯物史观基本原理、人民群众与杰出人物、家国情怀、开放性论述审题—立意—论证—规范表达；水平 1–4 与附录 1 及学业质量 4-3 基本一致；评分描述为通用方法，未编造官方分值或范文，无新题/答案。无新增问题。

### 页码/章节核对

- **范围与结果**：44/44 点、7/7 模块全量核对；复核轮确认 43 个必修/选必条目的 44 点 `curriculumRef` 未变（仅 `gks-history-methods-sources` 由 78–79 精确为 79）；**页码/章节错误 0 处**。逐点对照结果：必修 1.1–1.5 在 PDF 第 21 页，1.6 第 21–22 页，1.7–1.12 第 22 页，1.13–1.15 第 23 页，1.16 第 23–24 页，1.17–1.22 第 24 页，1.23–1.24 第 25 页；选必1 1.1–1.4 第 31 页，1.5 第 31 页、1.6 第 32 页；选必2 2.1–2.6 第 35 页；选必3 3.1 第 38 页，3.2 第 38–39 页，3.3–3.7 第 39 页；方法点引第 12–15、49–52、66–67、79 页及 78–79 页附录依据。抽取文本共 91 个 PAGE 标记，与 `sources/manifest.json` 的 `pdfPages: 91` 一致。
- **文档说明**：`plan.json` 的 history sourceNote 已由 lead 修正为“核心素养（第 12–15 页）、学业质量（第 49–52 页）、命题建议（第 66–67 页）与附录（第 78–79 页）”，与实际页码一致（N14 已处理）。复核未发现其他章节/页码错配。

### 基准题关联（relatedGext）

- **真实性与覆盖率**：42/44 点至少关联 1 个题组，关联率 **95.5%**（高于指南建议的 80%）；共涉及 **19 个 gext-history 叶子点、19 个题组**，即 19/19 个 `gext-history-*` 点均被引用；无无效 ID、无跨学科 ID、无重复 ID；每点关联 1–2 个题组，符合上限。修订未改动 relatedGext，复核确认未变。
- **相关性**：初轮通读 19 组 95 道题题干、抽读关键选项；本轮复核关联未变。整体匹配：`gext-history-ancient-early` 覆盖新石器/分封/商鞅/华夏认同，支撑古代史 3 点；`gext-history-modern-cpc` 的五四、井冈山、遵义/长征、抗战中流砥柱、解放战争分别支撑对应点（5 点引用均有直接对应题）；`gext-history-institutions` 的军机处、文官制度、赋税、民族边疆、基层治理分别支撑选必1 四点；`gext-history-economy-society` 的玉米甘薯、垄断组织、交通、世界市场、公共卫生分别支撑选必2 四点；`gext-history-culture-exchange` 的丝绸之路、亚历山大、中华文化传播、数字化遗产支撑选必3 三点；`gext-history-methods` 的史料类型、解释多样性、牧野之战多源史料、开放性论述支撑方法 4 点。
- **留空 2 点的合理性**：`gks-history-sel1-law` 留空合理——`gext-history-institutions` 五题分别考军机处、文官制度、赋税、民族边疆、基层治理/社保，没有法律与教化题，且无专门法律史 gext 点；`gks-history-sel3-world-culture-migration` 留空基本合理——`gext-history-culture-exchange` 五题集中于丝绸之路、亚历山大、中华文化传播、数字化遗产，无世界文化多样性/人口迁徙与文化认同的直接题。两者符合“没有合适题组时可为 []”“不强求 100% 精确对应”；后者与 culture-exchange 第 4 题“留学生、移民和商贸往来”仅弱相关，不补更准确。
- **关联缺口（非阻塞、不影响通过）**：`gks-history-world-colonial` 只能挂到 `gext-history-world-industrial`（其 Q4 涉及资本主义世界体系/殖民扩张、Q5 世界市场），属间接相关；`gks-history-world-wars` 的 gext 组以两次大战/冷战为主，没有十月革命/苏联建设题；均非乱关联，属现有题库缺口，建议后续补题。无阻塞问题。

### 内容深度、合规与字数

- **结构计数（复核后）**：44 点中 43 点为 4 个知识块、1 点（`gks-history-modern-national-revolution`）为 5 块；每点 9–16 条要点；knowledge 文字（含标题）约 519–1144 字（较初轮上限增加的是 `gks-history-sel1-fiscal-grassroots`，因补充货币/户籍/个税细节），均高于 320 字告警线；`contentRequirements` 2–3 条、`methods` 3 条、`commonMistakes` 3 条、`examFocus` 65–94 字；`boundary` 44/44 填写。整体达到“背景—过程—内容—影响/评价”的可学标准；方法可操作，易错点真实，修订未造成知识点自洽性问题。
- **无新题/无答案/无图片/外链/占位**：未发现题目 ID（无 `qb-`、`qb-v1-`）、答案、解析、选项、“正确答案/故选”等；`答案` 仅出现在方法建议“组织答案”和 boundary“以当年官方试题答案为准”，不是题目答案。未发现 http/www 外链、图片或图表链接、TODO/待补/占位。
- **原创性与 N12**：初轮 `knowledge`、`methods`、`commonMistakes`、`examFocus` 未发现整段摘抄，与课标最长连续重合约 44/21/20/12 字；初轮 `contentRequirements` 多处近乎逐句沿用课标（最长连续重合 91 字）。复核轮已重写 44 点 `contentRequirements`，**最长连续重合降至 19 字**，未发现整段照抄，N12 已关闭；重写后各点仍覆盖对应课标要求（已逐点核对）。 
- **非阻塞可选优化（不影响通过）**：N14 中选必1 1.1 “西方政治体制”仍以概述为主，后续可拆分或补述；N6 中玛雅文明同时见于 1.15 和 1.16（分别为早期美洲文明/中古美洲文明），属跨点呼应；现有 gext 题库对世界殖民体系、十月革命/苏联建设等缺乏专门题组，relatedGext 已按现有题组作间接关联，后续可补题。这些均不构成阻塞问题。

## 问题清单

### 阻塞性问题

**无阻塞性问题（B1–B6 已关闭）。**

复核关闭依据（当前文本与核对结论）：

| 编号 | 初轮问题 | 复核结果与当前依据 |
|---|---|---|
| B1 | `gks-history-ancient-wei-jin` 写“经济重心开始南移” | **已关闭**。现为“江南地区得到开发，为经济重心南移奠定基础”；`gks-history-ancient-sui-tang` 补“安史之乱后，经济重心开始南移”，`gks-history-ancient-song-yuan` 保持“南宋完成”；三点时间链一致，全科无其他提前表述。 |
| B2 | `gks-history-sel1-officials` 写“明清京察、大计三年一次” | **已关闭**。现区分“明代京察（京官）六年一次、外察（外官，亦称大计）三年一次，清代京察、大计均三年一次”；N1 的 1855/1870 表述同步校正。 |
| B3 | `gks-history-sel1-fiscal-grassroots` 写“战国秦国推行‘编户齐民’” | **已关闭**。现为“战国各国编排民户、制定户籍，秦国献公时‘为户籍相伍’；汉代百姓编户入籍，成为‘编户齐民’，政府每年‘案比’”。 |
| B4 | 同点写“隋唐‘大索貌阅’” | **已关闭**。现为“隋朝实行‘大索貌阅’，核验户口；唐朝承隋制、管理更严，户籍三年一造，并有‘团貌’核验”。 |
| B5 | `gks-history-sel2-health` 写“先秦《黄帝内经》” | **已关闭**。现为“成书于战国至西汉间的《黄帝内经》总结先秦、秦汉医家经验，奠定中医理论基础”。 |
| B6 | 同点把牛痘接种法传入置于“19 世纪中叶后” | **已关闭**。现为“18 世纪晚期英国医生琴纳发明牛痘接种法，1805 年牛痘接种法传入中国（澳门）”；“19 世纪中叶后，传教士医生……办医院、译医书，西医进一步传播”；易错点同步校正。 |

### 非阻塞建议复核（N1–N15）

初轮 N1–N15 均已处理或核对，未发现遗留阻塞问题；复核结果如下：

| 编号 | 复核结果 |
|---|---|
| N1 | **已处理**。`gks-history-sel1-officials` 拆为 1855 年建立文官委员会、1870 年枢密院令规定公开竞争考试并最终形成文官制度；1883 年《彭德尔顿法》保留。 |
| N2 | **已处理**。户籍条限定“清前期保甲与户籍并行，乾隆年间户籍永停编审后以保甲为主”；个税条改为“2018 年修法、2019 年起实行综合与分类相结合”。 |
| N3 | **已处理**。`gks-history-ancient-qin-han` 与 `gks-history-sel1-ethnic-diplomacy` 均明确“汉宣帝时（前 60 年）设西域都护府”，与易错点一致。 |
| N4 | **已处理**。`gks-history-ancient-ming-qing` 易错点改为“军机处是皇帝直接控制的机要机构，军机大臣由亲信充任、轮流值班、跪受笔录”。 |
| N5 | **已处理**。`gks-history-modern-national-revolution` 改为“博古、李德等人在军事指挥上犯‘左’倾错误，导致第五次反‘围剿’失败”。 |
| N6 | **已处理**。1.15 移除阿兹特克、印加，仅留玛雅文明；1.16 明确“美洲有玛雅文明以及中古后期兴起的阿兹特克、印加文明”，年代与教材一致；玛雅跨点出现属呼应，不构成矛盾。 |
| N7 | **已处理**。`gks-history-world-global-connections` 补“地图绘制技术进步”及“远洋航行拓展了人类的世界视野和认识世界的能力”，正面回应 1.17。 |
| N8 | **已处理**。`gks-history-modern-reform-era` 补充邓小平理论、“三个代表”重要思想、科学发展观各自回答的核心问题/指导意义及写入党章时间。 |
| N9 | **已处理**。`gks-history-sel3-chinese-culture` 改为“世界古老文明中唯一延续不断的一支”，消除“唯一……之一”矛盾。 |
| N10 | **已处理**。`gks-history-sel3-world-culture-migration` 补充美洲、非洲、大洋洲具体文化成就；“阿拉伯数字”注明印度起源/阿拉伯传播；犹太人复国移至现代并写 1948 年。 |
| N11 | **已处理**。`gks-history-methods-evaluation` 写“社会主义社会（即共产主义社会的第一阶段）”，兼顾课标“共产主义社会”与教材表述。 |
| N12 | **已关闭**。44 点 `contentRequirements` 已重写为转述；最长连续重合由 91 字降至 19 字，未发现整段照抄，且逐点核对未丢失课标要求。 |
| N13 | **已处理**。`gks-history-methods-sources` 页码改为“PDF 第 13、49–52、79 页”，与“3. 史料实证”在附录第 79 页一致。 |
| N14 | **已处理**。`plan.json` 的 history sourceNote 已修正为核心素养 12–15、学业质量 49–52、命题建议 66–67、附录 78–79 页；选必1 1.1 西方政治体制概述仍为后续可选优化，不阻塞。 |
| N15 | **已处理**。方法 4 点 boundary 均注明相关方法框架/拓展不等同于选修课程专题必考；史料点明确第一手/第二手、有意/无意、水平 1–4 属方法拓展与常见分析框架。 |

## 修复与复核

- **修复来源**：作者修订任务 task-104 已完成，修订范围限于 `syllabus/data/history/` 的模块 JSON；`plan.json` 的 N14 由 lead 处理。本轮由未参与写作的验证者 `gks-v-history` 独立复核。
- **复核对象与方法**：逐条重读 B1–B6 所在 4 点（`gks-history-ancient-wei-jin`、`gks-history-sel1-officials`、`gks-history-sel1-fiscal-grassroots`、`gks-history-sel2-health`）；复核相邻点（`gks-history-ancient-sui-tang`、`gks-history-ancient-song-yuan`、`gks-history-ancient-qin-han`、`gks-history-ancient-ming-qing`、`gks-history-sel1-ethnic-diplomacy`、`gks-history-modern-national-revolution`、`gks-history-modern-reform-era`、`gks-history-world-ancient-civilizations`、`gks-history-world-medieval`、`gks-history-sel3-chinese-culture`、`gks-history-sel3-world-culture-migration` 及方法 4 点）；对 N1–N15 逐项核对；全量重跑 44 点字段/字数/合规/重合/`curriculumRef`/`relatedGext` 扫描，并重新运行 `node syllabus/tools/validate-syllabus.mjs --subject=history`。
- **复核结果**：
  1. **B1–B6**：全部关闭，当前文本与依据见“问题清单”关闭表；相邻点与全科时间/制度链一致，未发现新增矛盾（重点复核：`ancient-wei-jin` 与 `ancient-sui-tang`/`song-yuan` 的经济重心时间链；`ancient-qin-han` 与 `sel1-ethnic-diplomacy` 的西域都护府归属；`sel1-officials` 的明清京察/大计与 1855/1870；`sel1-fiscal-grassroots` 的编户齐民/大索貌阅/清代户籍/个税；`sel2-health` 的《黄帝内经》与牛痘传入）。
  2. **N1–N15**：均已处理或核对；N12 的 `contentRequirements` 重合问题已实质整改，最长连续重合降至 19 字；无遗留阻塞问题。
  3. **结构校验**：`PASS（0 error / 0 warning）`；历史 44/40 点，7/7 模块；42/44 点关联 19 个 gext 题组；ID、模块、字段、relatedGext 均未变。
  4. **页码/章节**：44/44 点全量核对，0 处错误；`gks-history-methods-sources` 已精确到第 79 页；`plan.json` sourceNote 已与核心素养/学业质量/命题建议/附录页码一致。
  5. **内容与合规**：修订后无新题/无答案/无图片/外链/占位；无整段照抄；knowledge 519–1144 字、9–16 条要点、4–5 个知识块，`contentRequirements` 2–3 条，`methods`/`commonMistakes` 各 3 条，`examFocus` 65–94 字；未见新的事实错误或内部矛盾。
- **复核结论**：**通过**。问题清单已更新为“无阻塞性问题（B1–B6 已关闭）”；N1–N15 的非阻塞建议均已处理或核对关闭。`task-100` 已置为 **complete**。
- **本轮文件操作**：仅更新本报告 `syllabus/reports/verification/history.md`；未修改 `syllabus/data/history/`、`plan.json`、`sources/`、`tools/`、`extension/`、其他学科或报告；未运行 `build-syllabus.mjs`。
- **后续可选维护（不阻塞）**：可补世界殖民体系、十月革命/苏联建设等 gext 题组，以降低 `gks-history-world-colonial`、`gks-history-world-wars` 的间接关联；可考虑拆分/补述选必1 1.1 西方政治体制及 1.15/1.16 玛雅文明的跨点表述。以上不影响本次验证通过。
