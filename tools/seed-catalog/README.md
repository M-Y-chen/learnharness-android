# 种子内容库工具与快照（1.9.4）

本目录保存「预置种子内容库」首期（**v2**，含星图关联）的版本化快照与建库 SQL，供复现、审阅与后续更新使用。
内容审阅请直接看 [docs/SEED_CONTENT_1.9.4.md](../../docs/SEED_CONTENT_1.9.4.md)（完整列出 96 张新增卡原文、32 张经典卡归属与各星系星图关联簇）。

## 文件

| 文件 | 说明 |
|---|---|
| `seed_catalog.json` | 完整快照（**v2** / 2026-12-31）：**4 学段 / 28 星系 / 128 个知识点与 128 张卡**（96 新增 + 32 经典；推荐 56 / 基础 72）；每点含 `relatedPointIds` 星图关联（**62 条边**：21 个两点簇、18 个三点簇、32 个孤立点）。与 App 内置 `app/src/main/assets/seed/seed_catalog.json`、Supabase 内容表同版。 |
| `seed-content.sql` | 建表、索引、只读 RLS / grant、`alter table ... add column if not exists related_point_ids`、全量替换内容、`content_meta`（**version=2**）与 `notify pgrst, 'reload schema'`（**40 条语句**）。可在 Supabase SQL Editor 或管理 API 分句执行。 |
| `base-cards.json` | 1.9.3 的 32 张经典卡原始导出（已按学段并入快照的对应星系基础卡；保留作归档对照）。 |

内容源文件（4 个学段的 `stage-*.json`、合并校验脚本、Supabase 发布/校验脚本）保存在仓库外的制作目录；本目录只放可随版本归档的快照与 SQL。

## Supabase 表结构（`public`；RLS 只读公开）

| 表 | 主要列 | 说明 |
|---|---|---|
| `seed_stages` | `id` PK, `title`, `description`, `sort_order` | 4 个学段：junior / senior / university / vocational |
| `seed_clusters` | `id` PK, `stage_id` FK, `title`, `category`, `color`, `sort_order` | 28 个星系（学科大类）；`category` 兼容 8 类发现卡枚举，`color` 为领域色 `#RRGGBB` |
| `seed_points` | `id` PK, `cluster_id` FK, `card_id`, `title`, `summary`, `aliases` jsonb, **`related_point_ids` jsonb**, `level`, `recommended`, `sort_order` | 128 个种子点；`recommended=true` 为种子推荐卡（每星系 2 个）；`aliases` 供笔记标题自动匹配；`related_point_ids` 为 v2 星图关联（同星系、双向对称、每点 ≤2、簇 ≤3） |
| `seed_cards` | `id` PK, `title`, `summary`, `body`, `category`, `level`, `tags` jsonb, `art`, `read_minutes`, `subject_label`, `seed_cluster_id` FK | 128 张卡；`subject_label` 为学科名，`art` 为 20 个插图键之一；与种子点 1:1 |
| `content_meta` | `id` PK（固定 1）, `version`, `published_at`, `note` | 内容版本；App 只在远程 `version` 更高时拉取（当前 **version=2**） |

权限：5 张表均启用 RLS；每表仅一条 `for select to anon, authenticated using (true)` 策略；先 `revoke all` 再 `grant select`，不授予写权限。写入只通过发布者管理通道（PAT 不入库、不进 App）。本地验证：anon `POST` / `DELETE` / `PATCH` 均返回 401，`GET` 正常。

## App 读取与更新流程（`SeedCatalogStore`）

1. 启动时取「内置快照 `assets/seed/seed_catalog.json`」与「本机缓存 `filesDir/seed/catalog-cache.json`」中版本较高者（离线/首启立即可用，不等待网络、不调用模型、不需要登录）。
2. 后台按版本检查 `GET /rest/v1/content_meta?id=eq.1&select=version,published_at`；仅当远程版本更高时拉取 4 张内容表（点表含 `related_point_ids`），装配成 `SeedCatalog` 并写缓存；装配前先按「学段顺序 → 星系 sort_order → id」重排星系、再给点/卡排序（PostgREST 的全局 `sort_order` 会令各学段星系交错）；失败/离线静默保留当前内容。
3. 读取只用既有构建配置中的 Supabase URL + anon key（`SupabaseConfig.fromBuildConfig()`）；不经过账号、不写云端、不涉及用户数据。

**发布一次内容更新**：修改内容源 → `version + 1` / 更新 `published_at` → 重新生成快照与 `seed-content.sql` → 通过管理通道执行 SQL → 用 anon key 校验四表计数、逐字段（含 `related_point_ids`）、关联规则与写拒绝 → 把新快照同步进 `app/src/main/assets/seed/seed_catalog.json`（新安装包随包携带；已安装的联网客户端也可凭更高版本号拉到更新）。`content_meta.version` 是唯一版本闸门；**必须递增版本号**，否则已安装客户端不会刷新缓存。

## 星图关联（v2）

- 内容标注是星图小簇的主来源：新点在 `stage-*.json` 的 `relatedPointIds` 里引用同星系强关联点（主题/先修，可为经典点）；经典点—经典点由 `build-seed-catalog.mjs` 的 `CLASSIC_RELATION_EDGES` 维护 6 条真实强关联（光合↔呼吸、电磁感应↔波与频率、DNA↔自然选择、化学键↔元素周期律、遗忘曲线↔间隔重复、三段论↔逻辑谬误），构建时自动补反向边。
- 构建脚本硬校验：同星系、无自己、双向对称、每点 ≤2、连通分量 ≤3 点、每星系至少 1 条边、点数 ≥5 的星系至少 2 个簇；不合法即失败，不产出快照/SQL。
- App `SeedMapBuilder` 在运行时再并入**同一学习会话**命中的多个种子点（`sessionId` / `sourceSessionId`），合并后仍限制簇 ≤3 点；最终写入 `KnowledgeNode.seedRelatedPointIds`，由 `SeedStarLayout` 决定位置（`cluster.id` 固定种子）、由星图只绘制这些边。「我的星团」不参与。
- 关联是**人工编辑内容**，不做语义自动推断；调整关联时改 `stage-*.json` 或 `CLASSIC_RELATION_EDGES`，然后递增内容版本重新发布。当前统计：**62 条边、96 个点有关联、32 个孤立点（21 个两点簇 + 18 个三点簇）**。

## 首期 v2 分布（数量与 v1 相同）

| 学段 | 星系 | 点/卡 | 推荐 | 基础 | 新增 | 经典 |
|---|---:|---:|---:|---:|---:|---:|
| 初中 | 8 | 35 | 16 | 19 | 24 | 11 |
| 高中 | 8 | 36 | 16 | 20 | 24 | 12 |
| 大学 | 6 | 32 | 12 | 20 | 24 | 8 |
| 职业教育 | 6 | 25 | 12 | 13 | 24 | 1 |
| 合计 | 28 | 128 | 56 | 72 | 96 | 32 |

验证记录见 [docs/PREVIEW_1.9.4.md](../../docs/PREVIEW_1.9.4.md)：Supabase v2 共 40 条语句执行成功，anon 校验 27 项 ALL PASS（含关联对称/同星系/每点 ≤2/62 条边/簇 ≤3/每星系至少 1 条边）。**真实客户端拉取**：先用临时 v0 构建验证 v1 拉取并修复 PostgREST 全局 `sort_order` 交错行序/`publishedAt`；本轮再用临时 v1 资产构建在真机真实拉取 v2，缓存 `version=2`、128 点（含 `relatedPointIds`）逐项一致、96 点有关联/62 条边（15 项 PASS），恢复最终 APK 后仍加载该远程缓存。临时构建不交付。
