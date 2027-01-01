# 理阶 Android 2.0.0-preview 预览说明（2027-01-02）

> 版本：**2.0.0-preview**（versionCode **17**，versionName `2.0.0-preview`）
> 性质：GitHub 预发布（**已发布**，release id `506647535`；`prerelease=true`、`make_latest=false`；2027-01-02 00:11 北京时间）；稳定版 latest 仍为 **v1.3.0**；1.9.6/1.9.5 历史保留。
> 适用范围：Android 8.0+（minSdk 26 / targetSdk 36），APK 仅 64 位 ABI（arm64-v8a + x86_64）。
> 前置版本：1.9.6-preview（versionCode 16）。2.0.0 可覆盖 1.9.x 安装并保留本机数据。

## 1. 用户确认的范围

| 项目 | 决定 |
|---|---|
| 云图手势 | 单指拖动平移；保留双指捏合缩放、双指同向拖动平移、单指点按星点、右上角重置 |
| 学科大标题 | **不做**（现有 1.22–1.98× 小号学科名继续放大淡出，保持现设计） |
| 知识点 | **一次全上**：四学段题库全量知识层（最终 3,173 云图可见点 + 32 旧大学隐藏点） |
| 云图结构 | **题库树三层 + 归属连线**：分类 → 分组（锚点 / 模块 / 课程 / 岗位族）→ 知识点；云图只画树形归属连线 |
| 发现卡 | 暂保留旧 128 张；新知识点先不上发现 |
| 大学 | 957 个重构点替换旧 32 点；旧 32 点仅保留发现卡（`mapVisible=false`）；考研 77 不重复 |
| 职教 | 16 方向 + 新增「岗位」分类（80 岗位 / 12 岗位族） |
| 关系图 | **v2 后置**：2.0.0 不展示未复核的语义关系边；云图只画树形归属（jfine→锚点、gks→gext） |
| 原创学科书封视觉 | **后置**到后续版本；2.0.0 不使用真实教材封面，也不做书封 |

## 2. 版本与资产

| 资产 | 大小 | SHA-256 |
|---|---:|---|
| `Lijie-2.0.0-preview.apk` | 91,362,063 字节（约 87.13 MB） | `d8890338d75d52b3abf9657ab396345ca1939f16ec78cb180625d4c2bfab4f00` |
| `Lijie-question-bank-v1-2027-01-01-2.0.0.zip` | 61,024,026 字节（约 58.20 MB） | `dbed2a6c308578dcfc91be357462003448e0795586a4189a2e6b741cab8cd842` |
| `SHA256SUMS.txt` | 200 字节 | APK + ZIP 两行（见 Release 资产） |

- APK：v2 + v3 签名（v1 关闭），包名 `com.mychen.qingxue`，versionCode **17** / versionName `2.0.0-preview`。
- 本题库 ZIP 名称带 `-2.0.0`，**不覆盖** 1.9.6 的 `Lijie-question-bank-v1-2027-01-01.zip`；1.9.6/1.9.5 APK、ZIP 与 release 记录均保留。
- 完整发布记录（Android 提交、GitHub release id/target、官网提交、线上验收、公网校验）已回填至文末 §10。

## 3. 内容 v4：3,173 个可见知识点

- 4 学段 / **63 分类**：初中 17 / 高中 13 / 大学 16 / 职教 17（含「岗位」）。
- **416 个分组**：初中 142（v1 基础锚点 8 + jext 锚点 134）/ 高中 120（v1 8 + gext 模块 50 + gks 独有模块 62；同名模块合并 5 组）/ 大学 67（课程）/ 职教 87（v1 课程 12 + ext 课程 15 + v2 课程 48 + 岗位族 12）。
- **3,173 可见点**：初中 1,173（v1 35 + jext 134 + jfine 1,004）/ 高中 602（v1 36 + gext 162 + gks 404）/ 大学 957（16 方向 / 67 课 / 466 章）/ 职教 441（v1 25 + ext 48 + v2 288 + job 80）。
- 另有 **32 个旧大学经典点**保留为仅发现卡数据（`mapVisible=false`、`layer=legacy`），故 `points` 共 3,205。
- **128 张旧发现卡**保留（推荐 56 / 基础 72）；旧卡仅更新 `seedClusterId`（31 张变化）与 `subjectLabel`（51 张变化）以对应新分类。
- **1,425 条树形归属连线**：jfine→锚点 1,004（`anchor`）+ gks→gext 421（`relatedGext`）；同分类、无断链/自环/重复。
- 详情字段：范围 / 要点 / 考试聚焦 / 误区 / 公式 / 方法 / 边界 / 不考范围 / 年级 / 领域 / 难度 / 课标索引与要求 / 知识讲解 / 重构说明 / 来源补充 / 关联课程 / 岗位画像 / 模拟卷；逐字取题库源，只写非空字段。
- 高中新增「计算机与逻辑」知识层（gks-tech，8 点 / 2 模块）纳入 `senior-tech`；职教 `expansion/` 持续扩充层（4 新方向 / 6 课 / 48 点）暂不纳入。
- 生成时点：2027-01-01 23:25（Asia/Shanghai）；内置 `seed_catalog.json` 7,390,272 字节，SHA-256 `4d966bfa27b91730485c21c62bef4be8025985411451da8e3ca2a3fcc9e648a7`；生成校验 11/11 PASS，独立审计 0 错误。详见 [SEED_CONTENT_2.0.0.md](SEED_CONTENT_2.0.0.md) 与仓库外 `F:\Study\qingxue-work\2.0.0\content-v4-report.md`。

### 3.1 学习方向迁移

- 职教旧 6 大类 → 新方向：`voc-it`→软件/网络/数据；`voc-electrical`→电气自动化；`voc-mechanical`→机电一体化；`voc-business`→会计/电商/物流/营销；`voc-health`→护理/养老；`voc-tourism`→旅游/酒店。
- 旧大学 `uni-physics`→电子信息/机械工程/材料与化学；`uni-economics`→经济学/金融学/会计与财务管理/管理学。
- 初/高旧方向全部保留（原名对应新名：天文与地球→地理、计算机与逻辑→信息科技；旧 8 个初中方向在升级模拟器中全部保留）。
- 迁移在 `MainViewModel` 加载 v4 后执行并写回本机档案；引导页/设置弹窗/发现/云图统一使用迁移规则。

## 4. 三层云图与标签

- 第 1 层：分类（学科/方向）。第 2 层：分组（`groupId/groupTitle`）——初中为「基础锚点」+ jext 锚点（含 jfine 细点）；高中为「基础锚点」+ gext/gks 模块（同名合并）；大学为课程；职教为课程；岗位为岗位族。第 3 层：知识点。
- 标签阈值保持 1.22–1.98× / 1.82–3.12× / 2.95×+；同一时刻只显示当前层级。
- 新增**同层标签避让**：按「已点亮优先、靠近视野中心优先」贪心放置；候选位置含上方、向外、下方、左右；空间不足时暂时隐藏，平移/继续放大后再出现。
- 旧 v3 数据（无 `groupId`）仍回落旧关联簇 + 星座名逻辑（`map_constellation_*`）；新分组标签为 `map_group_*`。
- 实拍（初中 17 方向全选）：1.45× 学科名可见 16/17（物理在视野外）；约 2.2× 数学区域显示锚点/模块分组名；约 3.5× 显示节点标题并避让；深色同规则。

## 5. 单指拖动平移

- 手势：单指超过触摸阈值 → `onPan` 平移；轻触未过阈值 → 点按；拖动后不触发点按；双指捏合/双指平移沿用；重置恢复 zoom=1、offset=0。
- `UnifiedStarLayout.panBy`：保持 zoom；offset 累加并按 ±max(宽,高)×2 限幅；非法值安全归零。
- 拖动从空白或星点开始都可平移；点按星点（或拖动后轻点）仍打开详情。
- 性能实现：所有星点统一一个 Canvas；平移由 `graphicsLayer` translation 承担，不重组 1,000+ 星点语义节点；标签独立覆盖层按 offset 重排；重置按钮独立读取状态。`getUnclippedBoundsInRoot` 验证语义 bounds 随图层平移；Compose UI 单指平移/重置测试通过。

## 6. 新知识点详情与学习入口

- 无旧发现卡的新知识点（jext/gext/jfine/gks/大学重构/v2/岗位）详情直接展示题库内容：范围、课标要求/索引、知识讲解、要点、聚焦、公式、方法、误区、边界、不考范围、年级/领域/难度、重构说明、岗位画像、关联课程、模拟卷、来源补充；已点亮的新点显示「知识要点参考」；旧卡点仍显示旧卡正文。
- 来源行显示「预置知识星系 · 分类 · 分组 · 来源层」，并显示「关联锚点」（如 gks → gext）。
- 灰点「学习这个知识点」：`SeedPointLearnCard` 即时把详情拼成内存卡片（不写入发现卡库、不生成发现卡）；`LearnHarnessApp.startLearningFromSeedPoint` 调用 `startLearningFromCard(card, cardKind="知识点")`，并 `linkSeedSession(sessionId, pointId)`；首条用户消息「我想学习这个知识点…」+ 纯文本小节（【知识要点】等），AI 可据此确认起点。
- 旧发现卡仍走 `onLearnCard`，默认文案「这张发现卡」不变。

## 7. 测试与模拟器验收

### 7.1 自动化测试

- 最终全量：**106 suites / 1,105 tests / 0 failures / 0 errors / 2 skipped**（1.9.6：105 / 1,095）。
- 新一轮/改写测试：`SeedBundledCatalogTest`（v4 全量结构、旧点/旧卡、分组连续性、详情、links）、`SeedCatalogStoreTest`（v4 缓存/旧 v3 兼容/guard）、`MainViewModelSeedTest`（v4 初始化、迁移写回、缓存、guard）、`SeedModelsV4Test`（迁移、隐藏点、links、即时学习卡与纯文本正文）、`SeedMapBuilderTest`（显式分组/详情/归属）、`UnifiedStarLayoutTest`（panBy）、`KnowledgeMapSeedTest`/`KnowledgeMapScreenTest`（单指平移/重置/三层标签/说明文案）、`SeedNoteClassifierTest`（全科扩容后学习类记录仍归学习与心理；物理浮力例连到新点）。

### 7.2 模拟器

- 环境：AVD `lh_fresh`，Android 16，1080×2400，420dpi；**保留 1.9.6 用户数据覆盖安装最终签名 APK**；GPU 为 SwiftShader（软件渲染）。
- 云图专项 **17/17 PASS**（`F:\Study\qingxue-work\2.0.0\emulator-map-verify-200-final.log`）：
  - 单指拖动：出现重置、不误开详情；12 星平均位移 (0, +273)px；44 对星点两两距离最大变化 **0.00px**（无缩放）。
  - 从星点起拖：不误开详情；最大屏幕位移约 347px。
  - 重置：按钮消失；12 星最大偏移 **0.00px**。
  - 点按新点详情：出现题库详情与「学习这个知识点」；说明含单指拖动平移/三层分组/树形归属/未复核提示。
- 升级迁移：升级后设置摘要显示「初中 · 数学、物理、生物、化学、地理、经济与决策、学习与心理、信息科技」（旧 8 方向保留并显示新名）；已掌握 2 / 学习中 2 计数保留；全选后 17 方向、1,173 点。
- 新知识点学习：真实点击新点灰点 → 详情 → 学习，会话标题=知识点标题，首条用户消息「我想学习这个知识点…」+ 纯文本小节，免费体验模型返回确认起点的提问（一次上游 429 后重试成功；生成期间勿退出）。未做真实笔记点亮端到端验证。
- 性能：SwiftShader 下 1,173 点、zoom 1 单指拖动 `gfxinfo` 中位约 97ms（优化前约 150ms；Discover 同环境约 36ms）；仅软件渲染模拟器观察，未在实体机测帧率。大图在低端设备可能偏慢，放大查看更佳。
- 截图：72–80 共 9 张，见 [docs/screenshots/README.md](screenshots/README.md) 2.0.0 小节。

## 8. 关系图现状（重要）

- 用户决定：**关系图 v2 后置**；2.0.0 不展示未复核的语义关系边；只画树形归属（jfine→锚点、gks→gext），低倍总览不画，放大到分组层级后淡显。
- 关系图 v1 现状：初中独立 QA PASS；高中首轮 1 项阻塞修复后二轮 PASS；**职教独立 QA 于 2027-01-01 22:49:50 被并行复核替换为 FAIL（5 项阻塞：B1 `sourceFile` 题库根相对口径 + S1–S4 语义边 #144/#236/#550/#566；95 条 P2 建议）**；职教 KG 状态行归档时仍为旧 PASS，以 `vocational/reports/GRAPH-QA.md` 为准；大学重构图实际 **957 节点 / 1,545 边**（旧 949/1,530 作废）；四学段候选图合计 1,685 节点 / 2,837 边。
- 题库归档保留关系图候选稿与 QA 报告，仅作源快照；**不构成 2.0.0 关系图验收声明**。2.0.0 的 1,425 条归属连线来自内容树字段（jfine.anchorId 1,004；gks.relatedGext 421），与关系图 v1 的语义边无关。
- 关系图 v2 方向：严格先修口径、审核工作台、教师复核、证据/置信度/provenance；另行版本上线。

## 9. 已知限制与取舍

- 新知识点暂不上发现卡；只选新学科方向时发现页可能为空；发现卡总数仍 128。
- 旧大学 32 隐藏点不进云图；旧 32 卡仍可学习；旧会话指向隐藏旧点不再点亮云图，相关笔记按本地相似度归入新方向/分组。
- 职教 `expansion/`（4 新方向 / 6 课 / 48 点）未纳入，待晋升核心后另批接入。
- 标签避让会隐藏部分同层标签（平移/继续放大再现）；节点仍可点按。
- 内容冻结于 2027-01-01 23:25；归档快照 23:59，期间工作区文档/报告有更新；题库源仍在并行增长，后续内容刷新另开批次。
- 模拟器软件 GPU 性能仅参考；未做实体机性能验收。
- 2.0.0 仍不做书封视觉；旧大学/新节点与旧卡不做逐点映射；Supabase 仍 v3 未更新。

## 10. 发布记录（2027-01-02 回填）

- **Android 仓库**：本地提交 `27406e17cd3832de72c740a212a2e4b61c9faafc`；远端 `main`（GitHub API 提交，父 `3861bae664d94a2d3f222cc75be75e5ad2ecd7a2`）= **`eb5428a5173085723f7642926fcbd8b83ae8164d`**（树 `d2a877ac638c051311751019b9786906059b3d4c`，与本地一致）；详见 README「发布清单」。
- **GitHub 预发布 `v2.0.0-preview`**：release id `506647535`；target `eb5428a5173085723f7642926fcbd8b83ae8164d`；`draft=false`、`prerelease=true`、`make_latest=false`；published_at `2027-01-01T16:11:57Z`（北京时间 2027-01-02 00:11:57）；URL <https://github.com/M-Y-chen/learnharness-android/releases/tag/v2.0.0-preview>。
  - `Lijie-2.0.0-preview.apk`：91,362,063 字节；`sha256:d8890338d75d52b3abf9657ab396345ca1939f16ec78cb180625d4c2bfab4f00`。
  - `Lijie-question-bank-v1-2027-01-01-2.0.0.zip`：61,024,026 字节；`sha256:dbed2a6c308578dcfc91be357462003448e0795586a4189a2e6b741cab8cd842`。
  - `SHA256SUMS.txt`：**200 字节**；`sha256:74af4679f91c38a5d86a9ed855b6ca22edefee07d6a74441ddbe8775763cc4d9`；Release 说明中误写的 194 字节已 PATCH 更正为 200 字节。
- **官网页面**：首版 `b9a5ab0555e4ff83130cf5d48c35c34695e06a6f`（父 `1b2ea677…`，树 `c8cc3b23832f0e4584f579e819c51a129b972c2c`，3 文件）；最终 `9ecfa205d574775df41dc6776ad47462e5f529b9`（父 `b9a5ab05…`，树 `e5e8b2bc5049f77844243208bbd331eb1458753f`，补 19/13 计数与英文「保持前台」提示）。线上浏览器复验 **36/36**（`site-review-v0200/live/verify.json`，桌面 1440 + 移动 390，中英双语；2.0.0 截图卡加载成功、三资产 Range 206：APK `0-0/91362063`、ZIP `0-0/61024026`、SUMS `0-0/200`；自定义 404 正常；无控制台错误/失败请求）。官网 README 验收记录 **`f673669aebec4fec308214bb302f53ccc5bb656a`**（父 `9ecfa205…`，树 `108da52ff1aa33b07402e6dbcd3f788bf2b4af57`）。
- **历史保留核对（GitHub API 2027-01-02）**：`releases/latest` 仍为 `v1.3.0`（id `502240711`）；`v1.9.6-preview`（release `506413698`）资产未变：APK 89,707,221 字节 / `0545598c…`、ZIP 56,134,294 字节 / `9bb61e5c…`、SUMS 194 字节；`v1.9.5-preview`（`506277166`）保留；标签顺序 v2.0.0 → v1.9.6 → v1.9.5 → …。
- **公网资产核对**：未重新完整下载 152 MB 二进制；以 GitHub API digest/大小、本地 SHA-256、SHA256SUMS 全文与 Range 206 大小交叉验证（详见 README 发布清单；日志 `F:\Study\qingxue-work\2.0.0\verify-releases-200.log`）。
- **题库归档与发布资产记录**：`F:\Study\qingxue-work\2.0.0\qbank-zip-info.json`、`SHA256SUMS.txt`、`verify-releases-200.log`；归档说明见 `tools/question-bank-v1/ARCHIVE-NOTE.md`。
- **说明**：本文件属于 Android 仓库 `eb5428a5…` 之后的发布文档回填提交；本文件无法包含自身提交哈希，远端最终 `main` 哈希与站点 README 提交记录见工作区 `F:\Study\qingxue-work\2.0.0\DOCS-FACTS.md` 及最终发布汇报。
