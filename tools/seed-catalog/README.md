# 种子内容库工具与快照（2.0.0 内容 v4；1.9.5–1.9.6 内容 v3 见下文历史）

## 2.0.0 当前快照（内容 v4，2027-01-01）

`seed_catalog.json` 当前为 **v4**：从题库 `junior` / `senior` / `university` / `vocational` 全量知识层生成，
供 **2.0.0-preview（versionCode 17）** 内置使用；生成时点 2027-01-01 23:25（Asia/Shanghai），
文件 7,390,272 字节，SHA-256 `4d966bfa27b91730485c21c62bef4be8025985411451da8e3ca2a3fcc9e648a7`。
生成脚本、规格、校验报告与源哈希在仓库外 `F:\Study\qingxue-work\2.0.0\`
（`CONTENT-V4-SPEC.md`、`build-content-v4.mjs`、`content-v4-report.md`、`content-v4-validation.json`）。

### v4 数据规模

| 项目 | 数量 | 说明 |
|---|---:|---|
| 学段 / 分类 | 4 / **63** | 初中 17 / 高中 13 / 大学 16 / 职教 17（含「岗位」） |
| 分组（第 2 层） | **416** | 初中 142（v1 8 + 锚点 134）/ 高中 120 / 大学 67（课程）/ 职教 87（课程 75 + 岗位族 12） |
| 云图可见点 | **3,173** | 初中 1,173 / 高中 602 / 大学 957 / 职教 441 |
| 仅发现卡旧点 | 32 | 旧大学经典点 `mapVisible=false`、`layer="legacy"`，仍可按旧卡学习与点亮 |
| `points` 合计 | **3,205** | 可见 3,173 + 隐藏 32 |
| 发现卡 | **128** | 旧卡 128 张全部保留（推荐 56 / 基础 72）；新知识点暂不生成发现卡 |
| 树形归属连线 | **1,425** | jfine→锚点 1,004（`anchor`）+ gks→gext 421（`relatedGext`）；断链/自环/重复/跨分类均 0 |

可见点来源层：`v1` 96（旧 v1 点保留 ID/旧卡/推荐/旧关联）、`ext` 182（jext 134 + 职教 ext 48）、
`jfine` 1,004、`gext` 162、`gks` 404（10 学科 / 67 模块，含新增「计算机与逻辑」8 点）、
`restructure` 957（大学 16 方向 / 67 课 / 466 章）、`v2` 288、`job` 80。

### v4 结构与语义

- **三层**：分类（`cluster`，学科/方向）→ 分组（`point.groupId/groupTitle`：锚点 / 模块 / 课程 / 岗位族）→
  知识点（`point.title`）。
  - 初中：v1 点归「基础锚点」组；jext 锚点自成一组（`groupId=锚点 id`，`groupTitle=锚点标题`），其 jfine 细点同组；
  - 高中：v1 点归「基础锚点」组；gext 与 gks 按模块标题合并为同一组（`groupId=<clusterId>::<moduleTitle>`），
    先 gext 点后 gks 点；同名模块 5 组（语文 4 + 英语「写作」1），未合并的 gks 模块单独成组；
  - 大学：分组 = 课程（67 组）；职教：分组 = 课程（v2 / v1 种子 / ext 通识课程）；岗位：分组 = 岗位族（12 组）。
- **详情** `point.detail`（只写非空字段）：`scope` / `keyPoints` / `examFocus` / `commonMistakes` / `formulas` /
  `methods` / `boundary` / `avoid` / `grades` / `domain` / `difficulty` / `curriculumRef` / `contentRequirements` /
  `knowledge`（`heading` + `bullets`）/ `mappingNote` / `sourceNote` / `mappedCourses` / `jobProfile` /
  `examPapers`；全部逐字取题库源，不改写学科结论。旧 v1 点详情为空，由旧发现卡正文承担。
- **发现卡**：128 张旧卡的 `id/title/summary/body/category/level/tags/art/readMinutes/isAi/basis` 不变；
  仅按内容映射更新 `seedClusterId` 与 `subjectLabel`（新分类标题）。旧 32 个大学经典点隐藏后仍计入推荐/基础卡。
- **旧学习档案方向迁移**（`SeedCatalog.resolveDirections`）：职教旧 6 大类拆到新方向；旧 `uni-physics` 展开为
  `uni-ee / uni-mechanical / uni-materials`；旧 `uni-economics` 保留经济学并展开金融/会计/管理；其它有效 id 原样保留。
- **云图连线**：2.0.0 只展示树形归属（jfine→锚点、gks→gext）。**语义关系边（先修/相关/对比/应用）不进入内置目录、
  不在 2.0.0 云图展示**；关系图 v1 仍在返修，关系图 v2 另行评审后再接入。
- 旧大学 32 个经典点映射到新方向：`uni-physics` → `uni-mechanical`(2)/`uni-ee`(1)/`uni-materials`(1)；
  `uni-economics` 中会计/公司金融 → `uni-accounting`/`uni-finance`，其余 6 点留 `uni-economics`；
  `uni-math`/`uni-biology`/`uni-cs`/`uni-psychology` 保留原分类 id。

### 与 Supabase / `seed-content.sql` 的关系

- **远端仍是 v3 结构**（表没有 `group_id/group_title/detail/links` 列），当前线上 `content_meta.version=3`。
  2.0.0 内置 v4 后，`SeedCatalogStore.refreshRemote` 在 `currentVersion >= 4` 时直接跳过，避免旧 schema 覆盖 v4；
  因此已安装 2.0.0 不会从远端拉到降级内容（离线也可用）。
- `seed-content.sql` 仍为 **1.9.5 v3 历史建库脚本**（41 条语句）；2.0.0 **未**更新远端表，也**不要**用旧 SQL 覆盖 v4。
  未来如需远端更新内容，须先扩展 Supabase 表与 SQL（group/detail/link 等列），再提升 `content_meta.version` 并放开 guard。
- 1.9.4–1.9.6 的 128 点 / 28 星系发现卡与旧 `relatedPointIds`/`constellationName` 仍在旧点字段中保留；
  v4 云图对显式分组数据走新三层逻辑，只有旧 v3 数据（无 `groupId`）才回落到旧关联簇 + 星座名逻辑。

### 内容 v4 校验摘要（生成脚本 11/11 PASS）

- 顶层：version=4 / publishedAt=2027-01-01 / 4 stages / 63 clusters（17/13/16/17，颜色学段内唯一、category 合法）。
- 点：3,205；可见 3,173（1,173 / 602 / 957 / 441）；隐藏 32 仅 `legacy`；ID 唯一；标题/摘要非空；sortOrder 连续。
- 组：416（142/120/67/87）；组内点连续、标题一致；隐藏 32 点不参与分组且排在目标 cluster 最前。
- 旧点/旧卡：旧 v1 96 的 ID/卡/推荐/旧关联与旧快照一致；旧大学 32 全部按标题精确映射；128 卡全部解析到新分类
  （seedClusterId 变更 31 张、subjectLabel 变更 51 张）；推荐 56 / 基础 72。
- links：1,425 = 1,004 anchor + 421 relatedGext；两端同分类、类型端点正确、无重复/自环/断链；gks 381 点有 1+ 条，gks-tech 8 点无 link。
- 详情：全量按源回读通过；非空率：jext/gext/jfine 关键字段 100%，gks 课标/知识讲解/聚焦/边界/索引 100%，
  大学 scope/keyPoints 100%（mappingNote 640/957），职教 v2 scope/sourceNote 100%，岗位画像/课程/模拟卷/来源 100%。

> **内容冻结**：生成时点后题库源（尤其初中扩展/高中课标/职教扩充）仍可能继续增长；本快照记录各源 SHA-256，
> 后续内容刷新另开批次（重新运行 `build-content-v4.mjs` 可重复生成并校验）。`vocational/expansion/`（独立持续增长层）
> 本轮不纳入；其内容待晋升核心后另行接入。

---

## 1.9.5–1.9.6 历史：内容 v3（1.9.5 发布时快照；2.0.0 已由 v4 取代）

本目录保存「预置种子内容库」首期（**v3**，含星图关联与星座主题名）的版本化快照与建库 SQL，供复现、审阅与后续更新使用（内容 v3 已随 **1.9.5-preview** 预发布，2027-01-01；tag `v1.9.5-preview`，release id `506277166`，Android 仓库 `f223beb…`）。
内容审阅请直接看 [docs/SEED_CONTENT_1.9.4.md](../../docs/SEED_CONTENT_1.9.4.md)（完整列出 96 张新增卡原文、32 张经典卡归属、各星系星图关联簇、39 个星座主题名与 1.9.5 自学记录归类口径）。

## 文件

| 文件 | 说明 |
|---|---|
| `seed_catalog.json` | 完整快照（**v3** / 2027-01-01）：**4 学段 / 28 星系 / 128 个知识点与 128 张卡**（96 新增 + 32 经典；推荐 56 / 基础 72）；每点含 `relatedPointIds` 星图关联（**62 条边**：21 个两点簇、18 个三点簇、32 个孤立点）与 `constellationName`（**39 个星座主题名、96 个点带名**，孤立点为空字符串）。与 App 内置 `app/src/main/assets/seed/seed_catalog.json`、Supabase 内容表同版。 |
| `seed-content.sql` | 建表、索引、只读 RLS / grant、`alter table ... add column if not exists related_point_ids` / `constellation_name`、全量替换内容、`content_meta`（**version=3**）与 `notify pgrst, 'reload schema'`（**41 条语句**）。可在 Supabase SQL Editor 或管理 API 分句执行。 |
| `base-cards.json` | 1.9.3 的 32 张经典卡原始导出（已按学段并入快照的对应星系基础卡；保留作归档对照）。 |

内容源文件（4 个学段的 `stage-*.json`、合并校验脚本、Supabase 发布/校验脚本）保存在仓库外的制作目录；本目录只放可随版本归档的快照与 SQL。

## Supabase 表结构（`public`；RLS 只读公开）

| 表 | 主要列 | 说明 |
|---|---|---|
| `seed_stages` | `id` PK, `title`, `description`, `sort_order` | 4 个学段：junior / senior / university / vocational |
| `seed_clusters` | `id` PK, `stage_id` FK, `title`, `category`, `color`, `sort_order` | 28 个星系（学科大类）；`category` 兼容 8 类发现卡枚举，`color` 为领域色 `#RRGGBB` |
| `seed_points` | `id` PK, `cluster_id` FK, `card_id`, `title`, `summary`, `aliases` jsonb, **`related_point_ids` jsonb**, **`constellation_name` text**, `level`, `recommended`, `sort_order` | 128 个种子点；`recommended=true` 为种子推荐卡（每星系 2 个）；`aliases` 供笔记标题自动匹配；`related_point_ids` 为 v2 星图关联（同星系、双向对称、每点 ≤2、簇 ≤3）；`constellation_name` 为 v3 星座主题名（同簇同名、2–6 汉字、同星系唯一、孤立点空字符串） |
| `seed_cards` | `id` PK, `title`, `summary`, `body`, `category`, `level`, `tags` jsonb, `art`, `read_minutes`, `subject_label`, `seed_cluster_id` FK | 128 张卡；`subject_label` 为学科名，`art` 为 20 个插图键之一；与种子点 1:1 |
| `content_meta` | `id` PK（固定 1）, `version`, `published_at`, `note` | 内容版本；App 只在远程 `version` 更高时拉取（当前 **version=3**） |

权限：5 张表均启用 RLS；每表仅一条 `for select to anon, authenticated using (true)` 策略；先 `revoke all` 再 `grant select`，不授予写权限。写入只通过发布者管理通道（PAT 不入库、不进 App）。本地验证：anon `POST` / `DELETE` / `PATCH` 均返回 401，`GET` 正常。

## App 读取与更新流程（`SeedCatalogStore`）

1. 启动时取「内置快照 `assets/seed/seed_catalog.json`」与「本机缓存 `filesDir/seed/catalog-cache.json`」中版本较高者（离线/首启立即可用，不等待网络、不调用模型、不需要登录）。
2. 后台按版本检查 `GET /rest/v1/content_meta?id=eq.1&select=version,published_at`；仅当远程版本更高时拉取 4 张内容表（点表含 `related_point_ids,constellation_name`），装配成 `SeedCatalog`（含 `constellationName`）并写缓存；装配前先按「学段顺序 → 星系 sort_order → id」重排星系、再给点/卡排序（PostgREST 的全局 `sort_order` 会令各学段星系交错）；失败/离线静默保留当前内容。
3. 读取只用既有构建配置中的 Supabase URL + anon key（`SupabaseConfig.fromBuildConfig()`）；不经过账号、不写云端、不涉及用户数据。

**发布一次内容更新**：修改内容源 → `version + 1` / 更新 `published_at` → 重新生成快照与 `seed-content.sql` → 通过管理通道执行 SQL → 用 anon key 校验四表计数、逐字段（含 `related_point_ids`、`constellation_name`）、关联/星座规则与写拒绝 → 把新快照同步进 `app/src/main/assets/seed/seed_catalog.json`（新安装包随包携带；已安装的联网客户端也可凭更高版本号拉到更新）。`content_meta.version` 是唯一版本闸门；**必须递增版本号**，否则已安装客户端不会刷新缓存。

## 星图关联（v2）

- 内容标注是星图小簇的主来源：新点在 `stage-*.json` 的 `relatedPointIds` 里引用同星系强关联点（主题/先修，可为经典点）；经典点—经典点由 `build-seed-catalog.mjs` 的 `CLASSIC_RELATION_EDGES` 维护 6 条真实强关联（光合↔呼吸、电磁感应↔波与频率、DNA↔自然选择、化学键↔元素周期律、遗忘曲线↔间隔重复、三段论↔逻辑谬误），构建时自动补反向边。
- 构建脚本硬校验：同星系、无自己、双向对称、每点 ≤2、连通分量 ≤3 点、每星系至少 1 条边、点数 ≥5 的星系至少 2 个簇；不合法即失败，不产出快照/SQL。
- App `SeedMapBuilder` 在运行时再并入**同一学习会话**命中的多个种子点（`sessionId` / `sourceSessionId`），合并后仍限制簇 ≤3 点；最终写入 `KnowledgeNode.seedRelatedPointIds`，由统一星图布局 `UnifiedStarLayout`（区域内复用 `SeedStarLayout.layout3D`；`cluster.id` 固定种子）决定位置、由星图绘制这些种子点关联边。未被种子点直接吸收的自学要点/复习条目会按本地文本相似度归入最相近的可见学科并与相近种子点连线；这些连线由运行时归类生成，**不写入内容 `relatedPointIds`**，不计入 62 条内容边 / 96 个带名点 / 39 个星座名统计。
- 内容关联是**人工编辑内容**，不做语义自动推断；调整关联时改 `stage-*.json` 或 `CLASSIC_RELATION_EDGES`，然后递增内容版本重新发布。当前统计：**62 条边、96 个点有关联、32 个孤立点（21 个两点簇 + 18 个三点簇）**；1.9.5 自学要点的运行时连线不改变该统计。

## 统一固定视角 2.5D 星图、自学记录归类与星座主题名（v3；1.9.6 起取消旋转）

- 1.9.5 起云图为**统一星图**（1.9.6 起**固定视角 2.5D、取消单指旋转**；双指捏合缩放 + 双指拖动平移 + 单指点按；重置只恢复缩放与位置；纯通用栏目标题如「常见易错点」只保留在知识要点库、不再生成云图星点；当前学段/方向下所有学科画在同一张画布，不同学科靠距离远近区分；**不再有「我的星团 / 我的自学记录」分区或中性色星点**；星云肌理仅在画布内，浅色 UI 用浅色星云、深色 UI 用深空星云）；**默认全图不显示文字**，放大时依次显示学科名 → 星座主题名 → 知识点标题（约 1.22–1.98× 学科/区域名、1.82–3.12× 星座主题名、2.95× 以上知识点标题；同一时刻只显示当前层级）。星座主题名在关联小簇（2–3 点）层显示 2–6 个汉字；未点亮时较暗，点亮后随领域色变亮；孤立星不显示星座名；归入学科的自学要点不单独显示星座名（加入已有星座连通簇时随该簇显示既有星座名）。计数只保留「已掌握 / 学习中」，两者都为 0 时隐藏整行。
- **1.9.5 自学记录归类（运行时，不改内容 v3）**：未被种子点直接吸收的要点/复习条目按标题 + 正文的本地文本相似度归入最相近的当前可见学科（候选特征含种子点标题、别名、简介、卡片标签与正文、星座名、学科名；标题权重 3、正文权重 1；中文二元组 + 英文/数字整词；过滤虚词/停用词；按可见种子点 IDF 加权；覆盖率归一 0..1；学科分数 = 学科内最高分点 + 0.25 × 次高分点 + 学科名奖励 0.12）。连线阈值 0.07，每条自学要点最多连 2 个相近种子点，且只在**同一既有星座连通簇**内选第二个；无显著匹配时仍归入首个/最佳学科但分数 0、不连线。归入后与种子点采用同一套领域色、区域/星座分组与掌握度样式（学习中领域色微光、已掌握领域色高亮 + 大光晕），仍是独立学习要点星点（保留来源/标题/内容/复习条目，不伪装成种子点，详情显示 `来源：安卓端知识 · <学科名>` 与 `关联相近知识点：<种子点标题>`，无匹配不显示关联行）；不再单独以中性星显示。仅限当前所选学段/方向的可见种子点，不调用 LLM、不联网；本地字面/二元组相似度不是深度语义理解；未选学段/方向或无种子内容时回退 `KnowledgeMapBuilder` 普通聚类云图。
- **1.9.6 通用栏目标题不入云图（运行时，不改内容）**：纯通用栏目标题（常见易错点、易错点、常见错误、错题整理、易错点总结、常见易错点与注意事项、高频易错点、易错题集等；`isGenericMetaTitle` 标题规则）不再生成云图星点、不计入云图掌握度，只保留在知识要点库；其关联复习条目不再单独成为星点；具体记录（错题整理的三步法、我的自学方法总结、常见易错点（数学）、二分法求根、矩阵的列就是基向量）保留；种子点直接吸收路径不变；内容 v3 / SQL 不变。
- **内容与 SQL 不变**：以上归类只在 App 运行时发生，不改变内容 v3 数据（**39 个星座主题名 / 96 个带名点 / 32 个孤立点 / 62 条边**、**4 学段 / 28 星系 / 128 个知识点与 128 张卡**）、`seed_catalog.json`、`seed-content.sql`（**41 条语句**、`content_meta.version=3`）或 Supabase 内容表。
- 内容规则：同一关联簇的所有新点使用同一个 `constellationName`；经典点不在 stage 文件中，由构建脚本按连通分量继承；孤立点必须为空字符串；同一星系内不同星座不能重名；只允许 2–6 个纯汉字。构建脚本逐项硬校验，不合法即失败。
- 当前统计：**39 个星座主题名、96 个点带名、32 个孤立点**；示例：初中数学「几何证明」（全等三角形、勾股定理）、初中物理「质量与惯性」（密度、牛顿第一定律）、高中物理「电磁与波」（电场与电势、电磁感应、波与频率）、大学生物「信号与调控」（基因表达、信号转导）。
- App 运行时会并入**同一学习会话**产生的关联；若运行时簇合并了多个内容星座，星图用「 · 」连接各主题名；归入的自学要点不新增星座名，仅在加入已有星座连通簇时随簇显示既有名；模型不再输出星座名，全部来自内容 v3。
- 调整星座名时改 `stage-*.json` 的 `constellationName`，保持同簇同名/同星系唯一/2–6 汉字/孤立点空，重新构建并递增内容版本发布。
- 历史口径：1.9.4-preview（星图 v2 / 内容 v2）没有星座主题名，未吸收的学习记录以独立「我的星团」中性白星呈现；1.9.5 已取消该分区，改为上述运行时归类。

## 首期 v3 分布（数量与 v1/v2 相同）

| 学段 | 星系 | 点/卡 | 推荐 | 基础 | 新增 | 经典 |
|---|---:|---:|---:|---:|---:|---:|
| 初中 | 8 | 35 | 16 | 19 | 24 | 11 |
| 高中 | 8 | 36 | 16 | 20 | 24 | 12 |
| 大学 | 6 | 32 | 12 | 20 | 24 | 8 |
| 职业教育 | 6 | 25 | 12 | 13 | 24 | 1 |
| 合计 | 28 | 128 | 56 | 72 | 96 | 32 |

验证记录：Supabase v3 共 **41 条语句**执行成功，返回 `{stages:4, clusters:28, points:128, cards:128, version:3}`；anon 校验 **31 项 ALL PASS**（在 v2 的 27 项基础上新增星座名 4 项：96 点带名/39 个唯一星座名、2–6 汉字、同簇同名非空、孤立点不带名；含关联对称/同星系/每点 ≤2/62 条边/簇 ≤3/每星系至少 1 条边与写拒绝）。v3 的真实客户端拉取与 1.9.5 验收记录见 [docs/PREVIEW_1.9.5.md](../../docs/PREVIEW_1.9.5.md)（1.9.5-preview 已发布预发布：2027-01-01，tag `v1.9.5-preview`，release id `506277166`，官网已上架，`releases/latest` 仍为稳定版 `v1.3.0`）。
