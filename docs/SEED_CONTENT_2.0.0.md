# 种子内容 v4 说明（2.0.0-preview，2027-01-01 内容冻结）

> 2.0.0 起，App 内置知识库从内容 v3（128 个种子点 / 28 星系）升级为 **内容 v4**：题库全量知识层 + 三层结构 + 题库详情 + 树形归属连线。
> 旧发现卡 128 张完整保留；旧 v3 文档 [SEED_CONTENT_1.9.4.md](SEED_CONTENT_1.9.4.md) 为 1.9.4–1.9.6 历史口径。
> 生成物：`app/src/main/assets/seed/seed_catalog.json` = `tools/seed-catalog/seed_catalog.json`，7,390,272 字节，SHA-256 `4d966bfa27b91730485c21c62bef4be8025985411451da8e3ca2a3fcc9e648a7`。
> 生成规格/脚本/报告（仓库外）：`F:\Study\qingxue-work\2.0.0\CONTENT-V4-SPEC.md`、`build-content-v4.mjs`、`content-v4-report.md`、`content-v4-validation.json`。

## 1. 规模

| 学段 | 可见点 | 隐藏 | 点合计 | 分类 | 分组 | 层构成 |
|---|---:|---:|---:|---:|---:|---|
| 初中 junior | 1,173 | 0 | 1,173 | 17 | 142 | v1 35 + ext 134 + jfine 1,004 |
| 高中 senior | 602 | 0 | 602 | 13 | 120 | v1 36 + gext 162 + gks 404 |
| 大学 university | 957 | 32 | 989 | 16 | 67 | restructure 957 + legacy 32 |
| 职教 vocational | 441 | 0 | 441 | 17 | 87 | v1 25 + ext 48 + v2 288 + job 80 |
| **合计** | **3,173** | **32** | **3,205** | **63** | **416** | — |

- 发现卡 **128**（推荐 56 / 基础 72）；有 `cardId` 的旧点 128（v1 96 + 隐藏 32）；新点 `cardId=""`、`recommended=false`、`relatedPointIds=[]`、`constellationName=""`。
- 树形归属连线 **1,425**：`anchor` 1,004（jfine→锚点；每个 jfine 恰 1 条）+ `relatedGext` 421（gks→gext；381 个 gks 点有 1+ 条，gks-tech 8 点无 link）；断链/自环/重复/跨分类均 0。
- 内容 v4 **不包含**语义关系边（关系图 v1 语义边；关系图 v2 后置）、旧大学经典点（仅发现卡数据）、职教 `expansion/` 持续扩充层。

## 2. 分类表（63）

- **初中 17**：语文 `junior-chinese`、数学 `junior-math`（旧）、英语 `junior-english`、道德与法治 `junior-morality`、历史 `junior-history`、地理 `junior-earth`（旧 id；原天文与地球并入）、物理 `junior-physics`（旧）、化学 `junior-chemistry`（旧）、生物 `junior-biology`（旧）、信息科技 `junior-tech`（旧 id；原计算机与逻辑并入）、科学 `junior-science`、体育与健康 `junior-pe`、艺术 `junior-art`、劳动 `junior-labor`、综合实践 `junior-practice`、经济与决策 `junior-economics`（旧）、学习与心理 `junior-learning`（旧）。
- **高中 13**：语文 `senior-chinese`、数学 `senior-math`（旧）、英语 `senior-english`、物理 `senior-physics`（旧）、化学 `senior-chemistry`（旧）、生物 `senior-biology`（旧）、思想政治 `senior-politics`、历史 `senior-history`、地理 `senior-geography`、天文与地球 `senior-earth`（旧）、经济与决策 `senior-economics`（旧）、学习与心理 `senior-learning`（旧）、计算机与逻辑 `senior-tech`（旧；含 gks-tech 8 点）。
- **大学 16**：数学与统计 `uni-math`（旧）、英语 `uni-english`、思想政治理论 `uni-politics`、计算机科学 `uni-cs`（旧）、经济学 `uni-economics`（旧）、金融学 `uni-finance`、会计与财务管理 `uni-accounting`、管理学 `uni-management`、心理学 `uni-psychology`（旧）、教育学 `uni-education`、法学 `uni-law`、临床医学 `uni-medicine`、电子信息 `uni-ee`、机械工程 `uni-mechanical`、材料与化学 `uni-materials`、生物学 `uni-biology`（旧）。
- **职教 17**：软件技术 `voc-soft`、计算机网络技术 `voc-net`、大数据技术 `voc-data`、电气自动化技术 `voc-elec`、机电一体化技术 `voc-mech`、汽车检测与维修技术 `voc-auto`、大数据与会计 `voc-acct`、电子商务 `voc-ecom`、现代物流管理 `voc-log`、市场营销 `voc-mkt`、护理 `voc-nurse`、智慧健康养老服务与管理 `voc-elder`、旅游管理 `voc-tour`、酒店管理与数字化运营 `voc-hotel`、数字媒体技术 `voc-digi`、通用职业能力 `voc-career`、岗位 `voc-jobs`。
- 颜色学段内唯一；`category` 仍取 8 个旧 DiscoverCategory 兼容枚举（math/physics/biology/chemistry/earth/economics/learning/tech）。

## 3. 三层结构：分类 → 分组 → 知识点

`points[]` 自 `sortOrder=1` 起按分类连续排列；同一分组内点连续；`groupTitle` 组内一致。

- **初中**（142 组）：
  - v1 点：`groupId="v1:<clusterId>"`、`groupTitle="基础锚点"`（8 组）。
  - jext 锚点：`groupId=锚点 id`、`groupTitle=锚点标题`（134 组）；其 jfine 细点同组（`groupId=anchorId`、`groupTitle=anchorTitle`），锚点排组内最前。
- **高中**（120 组）：
  - v1 点：基础锚点组（8 组）。
  - gext 模块 + 同名 gks 模块合并：`groupId="<clusterId>::<moduleTitle>"`，先 gext 点后 gks 点；合并 5 组（语文：现代文阅读、古诗文阅读、语言文字运用、写作；英语：写作）。
  - gks 独有模块：62 组；gks-tech 在 `senior-tech` 下 2 组（数据、算法与程序；网络与信息系统）。
- **大学**（67 组）：`groupId=course.id`、`groupTitle=course.title`；隐藏旧点 `groupId=""`，排在目标分类最前（按旧 sortOrder）。
- **职教**（87 组）：v1 课程 12 + ext 课程 15 + v2 课程 48（`groupId=graph course id`、`groupTitle=courseTitle`）+ 岗位族 12（岗位全部在 `voc-jobs`，`groupId=familyId`、`groupTitle=familyTitle`）。
- 旧 v3 数据无 `groupId` 时，App 仍按旧关联簇 + 星座名回落（`map_constellation_*`）；v4 分组标签为 `map_group_*`。

## 4. 详情字段（`point.detail`，只写非空）

- 通用：`scope`（范围）、`keyPoints`（要点）、`examFocus`、`commonMistakes`、`formulas`、`methods`、`boundary`、`avoid`、`grades`、`domain`、`difficulty`、`curriculumRef`、`contentRequirements`、`knowledge`（`{heading,bullets}[]`）、`mappingNote`、`sourceNote`、`mappedCourses`、`jobProfile`（`{label,value}[]`）、`examPapers`。
- 来源映射（逐字取源）：
  - jext：scope / keyPoints / avoid；summary/aliases/level 用源。
  - jfine：keyPoints / examFocus / commonMistakes / grades / domain / difficulty；summary/aliases 用源；源无 level（difficulty 为 basic/standard/challenge），level 统一 basic。
  - gext：scope / keyPoints / examFocus / avoid；`module` 作为分组。
  - gks：contentRequirements / knowledge / formulas / methods / commonMistakes / examFocus / boundary / curriculumRef（section + pages）；summary 取 contentRequirements[0]（截断 120 字 + …）。
  - 大学重构：scope / keyPoints / mappingNote（源 640/957 非空）；summary 取 scope（截断 120 字）。
  - 职教 v2：scope（md 考查范围）；sourceNote=「配套 N 道章节题」（全部 4 道）；summary=`《课程名》第N章 · 方向名`。
  - 职教 ext：scope / keyPoints / avoid；源无 summary/aliases/level，summary=scope 截断、aliases=[]、level=basic。
  - 岗位：mappedCourses（mappedCourseTitles）、jobProfile（岗位画像 6 行）、examPapers（模拟卷标题）、sourceNote=`岗位族 · 方向方向`；summary=岗位职责截断；aliases=岗位别名去重。
- 空字段省略（gks formulas 344/404；大学 mappingNote 640/957）；旧 v1 点 detail 为空，由旧发现卡正文承担。

## 5. 旧点、旧卡与方向迁移

- **旧 v1 96**（初 35 / 高 36 / 职 25）：保留 ID、cardId、title、summary、aliases、level、recommended、relatedPointIds；清空 constellationName；初/高归基础锚点组，职教按旧课程归「v1 种子·课程」组（graph course）；每个分类内排最前。
- **旧大学 32**：`mapVisible=false`、`layer=legacy`，保留旧字段与旧卡；映射：uni-math 6 / uni-biology 4 / uni-cs 5 / uni-psychology 5 / uni-economics 6 保留原分类 id；uni-physics：运动学与动力学→uni-mechanical、应力与应变→uni-mechanical、电路分析→uni-ee、热力学与熵→uni-materials；uni-economics 中会计基础与复式记账→uni-accounting、公司金融基础→uni-finance。
- **旧卡 128**：顺序/ID/title/summary/body/category/level/tags/art/readMinutes/isAi/basis 原样；仅更新 `seedClusterId`（变更 31 张）与 `subjectLabel`（变更 51 张）；推荐 56 / 基础 72 不变；隐藏旧大学点仍计入推荐/基础卡。
- **方向迁移**（`SeedCatalog.resolveDirections`）：
  - 职教：`voc-it`→`voc-soft,voc-net,voc-data`；`voc-electrical`→`voc-elec`；`voc-mechanical`→`voc-mech`；`voc-business`→`voc-acct,voc-ecom,voc-log,voc-mkt`；`voc-health`→`voc-nurse,voc-elder`；`voc-tourism`→`voc-tour,voc-hotel`。
  - 大学：`uni-physics`→`uni-ee,uni-mechanical,uni-materials`；`uni-economics`→`uni-economics,uni-finance,uni-accounting,uni-management`。
  - 初/高旧方向全部有效；无效/空集合回落到该学段全部分类；迁移在启动时写回本机档案。

## 6. 生成与校验

- 生成脚本 `F:\Study\qingxue-work\2.0.0\build-content-v4.mjs`（可重复运行；旧基础只读 v3 备份，不读已覆盖 assets）：读取 junior graph/extension/outline、senior graph/extension/syllabus、university restructure taxonomy-plan、vocational graph/extension/v2/jobs 等；逐字段搬运详情；11 项校验全过；源文件哈希清单与独立审计/幂等复核记录在 `content-v4-report.md` / `content-v4-validation.json`。
- 生成期间源并发：senior 新增 `gks-tech`（8 点）已纳入；senior syllabus 多次重建但计数/内容一致；junior extension 45 点内容更新已纳入；`junior/outline/fine-points.json` 未变（b8a36410…）。App 以 2027-01-01 23:25 快照冻结；归档快照 23:59 包含之后的工作区文档/报告更新。
- **Supabase 仍为 v3**：`seed_stages/seed_clusters/seed_points/seed_cards/content_meta` 列未扩展；`seed-content.sql` 仍为 1.9.5 v3 历史脚本（41 条语句，`content_meta.version=3`），**不要执行覆盖**；`SeedCatalogStore.refreshRemote` 在 `currentVersion >= 4` 时直接跳过，旧 v3 缓存/远端反序列化时新字段取默认（云图回落旧逻辑）。未来远端更新需先扩展 schema，再提升版本并放开 guard。

## 7. 排除项与内容冻结

- **语义关系边**（junior 310 / senior 242 / vocational 740 / university 1,545）：不进入 App 内容 v4；2.0.0 不展示；关系图 v2 后置。详见 [PREVIEW_2.0.0.md](PREVIEW_2.0.0.md) §8。
- **职教 `expansion/`**：独立持续扩充层（快照时 4 新方向 / 6 课 / 48 点；新方向：土木建筑、教育与体育、食品药品与粮食、交通运输；既有方向增设软件测试、AIGC 课程）；未晋升核心，不纳入 2.0.0。
- **职教 80 岗位→课程**（`mappedCourses` 240 条）：课程不是节点，不在云图连边；在详情展示关联课程。
- **旧大学 32**：不进入云图；发现卡可用。
- **考研 77**：已由大学 957 重构点覆盖，不重复建点。
- 题库源仍在并行增长；2.0.0 内容冻结于 `4d966bfa…`，后续内容刷新另开批次；归档快照与内置内容非逐字节对应。

## 8. 验证入口

- 内置内容校验：`SeedBundledCatalogTest`（63 分类 / 3,205 点 / 3,173 可见 / 416 组 / 128 卡 / 1,425 links / 各层详情 / 旧点旧卡 / 方向迁移）。
- 存储与迁移：`SeedCatalogStoreTest`、`MainViewModelSeedTest`、`SeedModelsV4Test`。
- 云图：`SeedMapBuilderTest`、`UnifiedStarLayoutTest`、`KnowledgeMapSeedTest`、`KnowledgeMapScreenTest`。
- 生成报告：`F:\Study\qingxue-work\2.0.0\content-v4-report.md`（数字、分组表、旧卡全量映射、非空率、体积、源哈希）；归档：`tools/question-bank-v1/ARCHIVE-NOTE.md`。
