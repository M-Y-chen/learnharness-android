# 理阶 1.9.2-preview（Android 预览版）— 卡片直达学习与系统基础、发现策略、图片分享与顶栏精简

> 2026-12-30 · 基于 1.9.1-preview（versionCode 12）· **未正式发布**（最近正式发布仍为 1.3.0）。
> 本版调整：**发现卡可直接「学习这张卡」并显示系统记录的基础**；**免费体验默认基础卡、AI 推荐按需生成**；**移除「发布」，分享改为卡片图片**；**发现/云图/对话主 Tab 去掉重复标题与 slogan**。

## 1. 背景

- 用户反馈：发现卡只能收藏/发布，不能直接根据卡片学习或提问，必须到「对话」里重新输入卡片内容；卡片上也看不到系统已记录的基础（已掌握/学习中/未开始）。
- 用户指出：如果每次进入发现都用免费 GLM 自动生成，免费模型质量/速度不稳定，对第一印象不好；主 Tab 顶部的大标题/slogan 与底部导航重复。
- 用户进一步指出：**「发布」只能标记已有卡片并分享，不能新建/编辑，也没有公共社区，名不副实**；学过的内容应在云图/知识要点查看，不需要用户发布；保留分享，并希望以**截图/图片**形式分享到其它 App、社交媒体。
- 本版按确认方案实现全部四点。

## 2. 产品调整

### 2.1 卡片直达学习 + 系统记录的基础

- 卡片详情新增主按钮 **「学习这张卡」**：
  - 一键创建新的学习会话并直接打开对话（返回时回到「发现」），不需要再输入卡片内容。
  - 自动带入：卡片标题/分类/难度/导语/正文/标签 + 系统记录的基础；首条用户消息由 App 生成（用户无需输入）。
  - 会话 `goalSetup = true`：AI 先用 1–2 个问题确认起点，再按现有学习流程摸底、制定计划、分步讲解、题卡与知识要点；之后可随时追问。
  - 使用当前老师的默认学习设置（默认难度/摸底与检查题量，不弹设置窗、不带入参考要点）；消耗当前老师 1 次模型请求。
  - 未配置老师时提示并跳到设置；会话标题使用卡片标题；会话在历史对话中保留。
- 卡片详情 **「你的基础」** 区块（正文下方、按钮上方）：
  - **AI 卡**：显示生成该卡时冻结的云图基础（已掌握/学习中/未开始的具体要点标题、学习中稳定度、当时出题难度、当时探索方向），标注「系统记录 · 生成时」。
  - **内置基础卡 / 旧版 AI 卡（无生成时记录）**：显示打开时的当前知识云图与复习记录（标题、掌握状态、稳定度、当前难度），标注「系统记录 · 当前」/「系统记录 · 当前（生成时未记录）」。
  - 无学习记录时显示「系统暂无学习记录，将从基础入门开始」。
  - 从卡片开始学习时，同一份基础会写入会话背景；AI 卡优先使用生成时记录（旧卡回退当前记录），首条消息说明来源。
- 数据与兼容：
  - 新增 `DiscoverBasis` / `DiscoverBasisPoint`，`DiscoverCard.basis: DiscoverBasis?`（默认 null，旧快照可读取）。
  - 新生成的 AI 卡附上本次生成使用的 context 快照；同一批共享。
  - 内置卡/旧 AI 卡在打开或开始学习时由 `DiscoverAi.currentBasis` 按当前 notes + review 计算；不写旧卡。
  - 学习入口不修改卡片、云图、收藏；学习过程仍按既有规则生成本地知识要点/题卡/复习项。

### 2.2 免费体验发现策略（按老师分层）

- **免费体验（初级教师）**：
  - 进入发现默认「基础卡」（32 张内置卡），**不再自动生成 AI 卡**；不会因进入发现消耗免费额度。
  - 「AI 推荐」保留为可选 Tab：用户主动切到 AI 推荐时才按既有条件（没有 AI 卡 / 学习上下文变化 / 距上次成功 ≥ 24 小时）尝试生成；也可在 AI 推荐里手动「换一批」或填写方向。
  - 从设置切换老师（Pro→免费）再回发现，强制落到「基础卡」，不恢复上次保存的「AI 推荐」。
- **Pro（高级教师）/ 自定义老师**：保持「AI 推荐」默认，进入发现即按既有条件后台生成；仍可切到基础卡。
- 由 `usingFreeTier` 传入 `DiscoverScreen(preferBasic = ...)` 控制；AI 生成仍使用当前老师（免费 = GLM-4.5-Flash；Pro = deepseek-v4-pro）。

### 2.3 移除「发布」，分享改为卡片图片

- **移除用户发布**：
  - 发现页去掉「发布 N / 我的发布」筛选；卡片详情去掉「发布并分享」、本机发布状态与持久化；`published` 不再进入 AI 生成上下文与批次保护（只保护收藏的 AI 卡）。
  - 旧版遗留的 `qingxue_discover.published` 本机集合在存储层初始化时清理并忽略；不影响收藏、AI 快照、学习记录、云图。
  - 「学过的内容」继续通过云图/知识要点查看（云图来自学习要点与复习记录，卡片本身不进云图）。
- **保留分享并为图片**：
  - 卡片详情操作改为：**学习这张卡 / 收藏 / 分享卡片 / 移除（AI 卡）**；分享不保存任何“已发布”状态。
  - 点击「分享卡片」：在设备上生成一张 1080px 宽的 PNG 卡片图（顶部插画，分类/难度/时长，标题，导语，正文，页脚「来自理阶 App「发现」」+「LearnHarness 非官方二创版」；AI 卡附「AI 生成内容仅供参考」声明），写入 `cacheDir/discover-shares/`，经 FileProvider（`${applicationId}.fileprovider`）只读 URI + `ACTION_SEND`（`image/png`、`EXTRA_STREAM`、`EXTRA_TEXT` 标题/正文说明、ClipData、读权限）打开系统分享面板，可发送到微信/社交 App/文件等支持图片的目标。
  - 不写公共存储、不申请存储权限；仅保留最近一次分享图，避免缓存累积。
  - AI 卡同样适用；不泄漏本机路径/安装 ID。

### 2.4 主 Tab 顶栏精简

- 新增 `PrimaryTabHeader`（48dp 紧凑顶栏）：只保留左上角菜单入口和必要上下文信息。
- **发现**：去掉「发现」+「每天一点，把基础打牢」；直接显示筛选标签与卡片。
- **云图**：去掉「知识云图」大标题；保留一行小字计数（已掌握/学习中/未开始），页面内仍有图例与云图/框图切换。
- **对话**：去掉顶部「理阶」品牌字样；保留「你想学什么？」主内容与菜单入口。
- **二级页**（历史对话、知识要点、复习、设置、账号、练习设置、学习/复习会话等）：继续保留 TopAppBar 标题与返回按钮。

## 3. 实现位置

- 领域：`domain/discover/DiscoverModels.kt`（`DiscoverBasis`/`DiscoverBasisPoint`/`DiscoverCard.basis`）、`DiscoverAi.kt`（`basisFrom`/`currentBasis`/`basisText`；移除发布上下文/保护）、`DiscoverShare.kt`（分享标题/文案）。
- ViewModel：`ui/MainViewModel.kt`（生成时附 basis；`startLearningFromCard`；`startLearning` 新增可选 `initialMessage`；移除 `publishDiscoverCard` 与 published 状态）。
- 存储：`data/store/DiscoverStore.kt`（移除 published 读写；清理旧 `published` 键）。
- 界面：`ui/screens/DiscoverScreen.kt`（`preferBasic`、按需生成、basis 面板、学习按钮、分享回调、移除发布筛选/状态）、`KnowledgeMapScreen.kt`、`LandingScreen.kt`、`ui/components/PrimaryTabHeader.kt`、`ui/LearnHarnessApp.kt`。
- 图片分享：`ui/DiscoverShareImage.kt`（Canvas 渲染 PNG + FileProvider + ACTION_SEND）、`ui/DiscoverShareLauncher.kt`、`res/xml/review_file_paths.xml`（新增 `discover-shares/` 缓存路径）。
- 版本：`versionName = "1.9.2-preview"`、`versionCode = 12`。
- 未改：模型/免费代理/Supabase/限额、Pro 后端、账号同步、FSRS 规则、出题设置。

## 4. 验证

### 4.1 自动化

- `gradle :app:testDebugUnitTest :app:assembleRelease` → **BUILD SUCCESSFUL**；**71 suites / 770 tests / 0 failures / 0 errors / 2 skipped**（1.9.1 为 70/757；新增 13 项、新增 1 个套件）。
- 新增/更新测试：
  - `DiscoverAiTest` +2：`basisFrom` 冻结云图/难度/方向；`currentBasis` 从 notes+review 计算与空状态；移除发布上下文/签名/保护相关断言。
  - `DiscoverStoreTest` +1：旧 `published` 标记被清理且不影响收藏；AI 快照含生成时基础往返。
  - `DiscoverShareImageTest`（新套件 +3）：渲染 1080 宽 PNG（含插画/标题/正文，高度 > 800）并校验 PNG 魔数；ACTION_SEND 的 `image/png` + `EXTRA_STREAM` + ClipData + 读权限 + 标题/来源文案；新图清理旧图。
  - `DiscoverScreenTest`：内置卡当前基础 + 学习回调；AI 卡生成时基础 + 学习回调；旧 AI 卡回退当前记录；免费层默认基础卡、点 AI 推荐才触发一次生成；发布筛选/发布按钮不存在、分享按钮存在；收藏/分享回调。
  - `MainViewModelTest` +3：生成 AI 卡附带并共享 basis；`startLearningFromCard` 自动带入卡片与生成时基础；内置卡使用当前基础。
  - `LandingScreenTest` / `AccountEntryTest`：紧凑顶栏（保留菜单、移除品牌）；`SettingsScreenTest`：版本 1.9.2-preview（12）。

### 4.2 模拟器 E2E（Android 16，`lh_android`）

- **顶栏**：发现只有菜单 + 筛选标签/卡片；云图只有菜单 + 计数；对话只有菜单 + 主内容；底部导航保持 发现/云图/对话。截图 `192-home.png`、`192-map.png`、`192-chat.png`。
- **免费层默认**：切到初级教师后，发现默认「基础卡」——状态行「内置基础卡 32 张 · 按当前难度与最近学习排序」，无自动 AI 生成；冷启动与 Pro→免费切换均如此；切回 Pro 后默认 AI 推荐并自动生成。截图 `192-free-basic.png`。
- **内置卡基础**：打开「贝叶斯定理」→「你的基础」显示「系统记录 · 当前」：已掌握（1）贝叶斯公式、学习中（1）条件概率的定义（2.3 天）、未开始（2）基础率（先验概率）的重要性、常见误区、出题难度：自适应；下方「学习这张卡 / 收藏 / 分享卡片」。截图 `192-builtin-detail2.png`。
- **Pro 生成时基础**：切回高级教师，默认 AI 推荐；「换一批」生成新一批（20 → 24 张，本次实测约 132 秒，受 Pro 模型/网络波动影响）；新卡详情显示「系统记录 · 生成时」+ 相同基础（截图 `192-ai-detail.png`）。
- **卡片直达学习**：在 AI 卡「阳性预测值为何不固定」点「学习这张卡」→ 直接打开新学习会话（标题=卡片标题、状态「学习 · 准备中」），首条用户消息自动包含卡片内容与「生成时记录」基础；Pro 首轮回复确认了主题并引用系统基础（「你已掌握贝叶斯公式，正在巩固条件概率定义；基础率的重要性与常见误区还没系统学过」），提出 2 个确认起点的问题后等待回复，没有要求重输卡片内容。截图 `192-learn-reply.png`。
- **移除发布 + 图片分享**：发现页筛选不含「发布」；详情显示「分享卡片」而非「发布并分享」。点击后在系统分享面板显示「Sharing image」+ 可分享目标（Quick Share / Messages / Print / Drive / Maps 等）；生成的 `discover-math-bayes.png` 为 **1080×1775、571,379 字节**，含插画/标题/导语/正文/来源，已从缓存拉出检查（`192-share-image.png`、`192-share-chooser.png`）。未选目标实际发送；已验证系统分享面板与生成图片。
- **未上实体真机**；未测平板/折叠屏/深色主题；未在微信/小红书等第三方 App 内实测接收（用系统分享面板验证图片 URI/类型）。

### 4.3 发布与官网

- **GitHub 预发布**：`v1.9.2-preview`（release id `503782095`；`draft=false`、`prerelease=true`、`make_latest=false`；target `e59e70b6565f5d3ea0ac78376c05ec74f697172a`）；资产 `Lijie-1.9.2-preview.apk`（10,248,459 字节；GitHub digest `sha256:7d6f238b08836948975b6a4382b46c34138aa1e8fe2a9cb11a276c930a147f3f`）与 `SHA256SUMS.txt`（91 字节）。公开下载完整实测：字节 10,248,459、SHA-256 与本地一致；`releases/latest` 仍为稳定版 `v1.3.0`。
- **源码推送**：Android 代码/测试/文档提交本地 `b75f33ec927cde436726b9a16f03813b4025f5f3`（树 `5309c69dbcb24240bd1316ee4b1c3e58fdb28986`）→ 远程 main `e59e70b6565f5d3ea0ac78376c05ec74f697172a`（树相同，与本地 0 差异；API 推送，29 个文件）；后续仅文档更新不改变 APK/预发布资产。
- **官网**：页面提交本地 `d424528c107cb08efcf1d006955702152a2fb429` → 远程 `6a31344c700ecd40d9d2a314a691d080fe224377`（树 `510698eb1398c262858577d97a7d8c237c53fff0`）；线上 `https://m-y-chen.github.io/` 浏览器复验 **29/29 通过**（`F:\Study\qingxue-work\site-review-v0192\live\verify.json`；本地 27/28，唯一失败为 Node 对 GitHub 资产的偶发连接问题，线上 Range 206 已通过）。中英双语、预览版徽标、文件名/版本/大小/SHA、6 条安装说明、移动端无溢出、404、控制台 0 错误、APK 与 `SHA256SUMS.txt` Range 206 全部通过；官网功能卡（8）、截图（桌面 6 + Android 12）与品牌仍为 1.3.0 / LearnHarness 旧品牌时期内容，本次未重拍/重写。

## 5. 范围与已知限制

- 只有 1.9.2-preview 及以后包含本版改动；旧 AI 卡没有生成时基础，显示当前记录并在标签中注明。
- 免费层 AI 按需生成，仍受免费模型排队/限流（约 30–60 秒、偶发 429/格式异常）；失败时保留旧卡/基础卡，可重试。150 秒 Supabase 墙钟上限仍在；Pro 生成本次观测约 132 秒。
- 生成时基础是**生成当时的快照**；之后掌握度可能变化，学习会话首轮由 AI 确认起点。内置卡/旧卡的基础是打开时的整体云图摘要，不按卡片主题做语义筛选。
- 从卡片开始学习使用当前老师默认学习设置（不弹准备窗、不自动带参考要点）；如需要可后续增加「学习准备」选项。
- 「分享」为本地生成图片 + 系统分享面板，不是公共社区/发布；不保存历史分享记录；图片只保留最近一张缓存。AI 卡分享图附免责声明；不同 App 对 `EXTRA_TEXT` + 图片的处理可能不同（图片为主）。
- 主 Tab 顶栏精简只影响发现/云图/对话；二级页标题不变。
- 官网功能卡、截图与品牌仍为 1.3.0 / LearnHarness 旧品牌时期内容，本次未重拍；AI 卡仍只在本机保存、不改云图、不做 AI 生图。

## 6. 相关文件

- 代码：`app/src/main/java/com/mychen/learnharness/domain/discover/DiscoverModels.kt`、`DiscoverAi.kt`、`DiscoverShare.kt`、`ui/MainViewModel.kt`、`ui/screens/DiscoverScreen.kt`、`KnowledgeMapScreen.kt`、`LandingScreen.kt`、`ui/components/PrimaryTabHeader.kt`、`ui/LearnHarnessApp.kt`、`ui/DiscoverShareImage.kt`、`ui/DiscoverShareLauncher.kt`、`data/store/DiscoverStore.kt`、`res/xml/review_file_paths.xml`
- 测试：`domain/discover/DiscoverAiTest.kt`、`DiscoverShareTest.kt`、`ui/DiscoverShareImageTest.kt`、`data/store/DiscoverStoreTest.kt`、`ui/screens/DiscoverScreenTest.kt`、`LandingScreenTest.kt`、`AccountEntryTest.kt`、`ui/MainViewModelTest.kt`、`ui/screens/SettingsScreenTest.kt`
- 截图/证据：`F:\Study\qingxue-work\free-llm\free-discover-debug\e2e\192-*.png`、`192-pro-gen.log`
- 发布/验收：GitHub 预发布 `v1.9.2-preview`（release id `503782095`；APK 10,248,459 字节，SHA-256 `7D6F238B08836948975B6A4382B46C34138AA1E8FE2A9CB11A276C930A147F3F`；另附 `SHA256SUMS.txt`）；官网下载区已切换并线上浏览器复验 29/29；Android 发布提交 `e59e70b6565f5d3ea0ac78376c05ec74f697172a`，官网页面提交 `6a31344c700ecd40d9d2a314a691d080fe224377`；证据与截图见 `F:\Study\qingxue-work\site-review-v0192\live\` 与 `F:\Study\qingxue-work\free-llm\free-discover-debug\e2e\`。
