# 种子内容库工具与快照（1.9.5 内容 v3）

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
