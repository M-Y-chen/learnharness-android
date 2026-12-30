# 理阶 1.9.3-preview（Android 预览版）— 桌面版风格视觉改版、单列发现、自绘图标与控件、云图缩放

> 2026-12-30 · 基于 1.9.2-preview（versionCode 12）· **未正式发布**（最近正式发布仍为 1.3.0）。
> 本版：**参考 Windows 桌面版重做视觉**（深色 Default / 浅色 Ivory 中性色板、衬线标题、字号上调）；**发现改单列列表**；**40 枚自绘图标 + 自绘底栏/按钮/勾选/单选/开关/分段/菜单/弹窗**，移除全部 Material 图标；**说明文字收进顶栏「⋯」/「ⓘ」隐藏弹层**，主界面不出现解释性小字；**界面不强调 AI**（「推荐」「生成说明」「移除这张卡」，AI 免责声明保留在隐藏说明与分享图文末）；**云图每个聚类卡片内可双指缩放/拖动，点按节点查看内容**；分享图改 Ivory 暖白卡片。

## 1. 背景与用户确认

用户 2026-12-30 反馈：
1. 紫色调不美观、UI 不够简洁、小字太多；希望参考 Windows 桌面版（`F:\Study\learnharness`，Default 深色 + Ivory 浅色）的设计风格。
2. 图标不要用安卓/Material 自带图标，改为自行设计的 UI 图标。
3. 能不出现的文字就不出现，说明通过隐藏菜单（「⋯」/「ⓘ」）介绍。
4. 不要写「AI 推荐」，直接叫「推荐」；不要强调 AI 元素（进一步确认：更彻底——连详情也尽量不写 AI；免责声明保留在说明内容里，「移除这张 AI 卡」改「移除这张卡」）。
5. 云图做成可以手动缩放；点击时才显示具体知识点内容（确认方案：保留按聚类卡片列表，每个聚类卡片内可缩放；节点标题常显，点按弹出内容）。

逐项确认记录：
- 配色基准：跟随系统，深色=桌面 Default 石墨黑，浅色=桌面 Ivory 暖白（不加外观设置）。
- 范围：全 App 统一（含分享图）。
- 发现页：改为单列列表。
- 发布：先截图确认，确认后才发布（已确认发布）。
- 云图：每个聚类卡片内缩放 + 拖动平移；点按节点弹出详情。

## 2. 视觉与交互规范（对齐桌面版）

### 2.1 色彩（`ui/theme/Color.kt`）
- 深色（桌面 Default）：底 `#141414`、卡片 `#1c1c1c`、悬停/选中 `#2a2a2a`、边框 `#434343` / 细线 `#3a3a3a`、主文字 `#e6e6e6`、次要 `#8d8d8d`；主按钮白底黑字（`primary=e6e6e6` / `onPrimary=141414`）。
- 浅色（桌面 Ivory）：底 `#faf9f5`、卡片 `#f0eee6`、悬停 `#e9e6dc`、边框 `#e0ddd2`、主文字 `#3d3d3a`、次要 `#6b6962`；主按钮深灰底暖白字；陶土 `#d97757` 仅用于输入聚焦/光标（`LocalLearnColors.focus`）。
- 去掉靛蓝/紫/青/金：筛选、底栏、按钮、链接、聊天气泡、输入框、Markdown 引用/表格/代码、云图光晕/大圆、账号头像渐变、分享图彩色标签全部中性化。只保留语义色：对/错（绿/红）、掌握度（绿 `#22c55e` / 琥珀 `#f59e0b` / 灰）、错误（红）；`brandGradient` 字段保留但为中性色且不再使用（审计 `Brush.*` 0 处调用）。
- 跟随系统深浅色（`LearnHarnessTheme` 既有行为），未新增外观设置。

### 2.2 字体与字号（`ui/theme/Type.kt`）
- 标题使用系统衬线（`FontFamily.Serif` → 本机 Noto Serif CJK；拉丁为系统 serif），**不打包字体、APK 不因字体增大**；正文与界面用系统无衬线。
- 字号阶梯：headlineMedium 28 / headlineSmall 25 / titleLarge 21 / titleMedium 18（衬线）、titleSmall 15、bodyLarge 16/27、bodyMedium 15/24、bodySmall 14/22、labelLarge/Medium 14、labelSmall 13。**主代码无 <13sp 字号、无 <18sp 行高**（审计 0 处）。

### 2.3 自绘图标（`ui/theme/LearnIcons.kt`，40 枚）
- 24dp 网格、1.7 线宽、圆角端点/连接、单色（由 Icon tint 着色）；全部自行设计，不复制第三方图标库路径。
- 图标：Menu、Close、Back、ChevronDown/Up/Left/Right、More、Search、Refresh、Filter、Sliders、Discover（指南针）、Map（知识网络）、Chat（对话气泡）、Send、Mic、Star / StarFilled、Share（三节点）、Play、Check、CheckCircle、Info、Warning、Lock、Trash、Edit、Calendar、Bell、List、History、Book、Practice（哑铃）、Cloud、User、Logout、Copy、External。
- **Material 图标依赖与全部 `Icons.*` 用法已从 `app/src/main` 移除**（`androidx.compose.material.icons` 引用 0 处）；`LearnControls.kt` 是唯一保留 Material 基础原语（Button/OutlinedButton/DropdownMenu/AlertDialog）的封装层。

### 2.4 自绘控件（`ui/components/LearnControls.kt`）
- `LearnButton` / `LearnOutlinedButton`：8dp 圆角、主/描边按钮；`LearnIconButton`：48dp 触控区、圆角方形涟漪、单色图标；`LearnCheckbox`、`LearnRadioButton`、`LearnSwitch`：自绘勾选/单选/开关，替换 Material 默认外观；`LearnSegmented`：分段选择（8dp 圆角、选中实底）；`LearnDropdownMenu`：10dp 圆角、surface 高一层、细边框；`LearnAlertDialog`：14dp 圆角、无默认大圆角。
- 底部导航改为**自绘底栏**（`PrimaryNavBar`）：细顶线 + 自绘指南针/知识网络/对话气泡 + 13sp 标签 + 选中 2dp 下划线；不再使用 Material NavigationBar 的胶囊/青色选中。
- 抽屉 `NavigationDrawerItem` 保留（仅中性色/自绘图标/8dp 圆角），`Common.kt` 的 ConfirmDialog/ModeBadge/EmptyState/InfoBanner 已中性化。

### 2.5 文案与隐藏菜单
- 主界面只保留操作与内容必需文字（标题、摘要、分类/分钟、收藏、按钮、状态、错误、空态一句引导）；说明、规则、免责、限额、代理、连线含义、保存位置、收藏/分享说明等收进顶栏「⋯」或「ⓘ」的说明弹层（`bodyMedium` 15sp / `bodySmall` 14sp，可滚动）。
- 不再出现「AI」强调（详见 §3.3）：分段 `推荐`、`基础卡`、`收藏`；菜单 `想探索的方向…`、`推荐说明`；卡片/详情无 AI 角标；`生成说明`、`移除这张卡`；生成状态/空态/错误与聊天反馈文案改称「推荐」「老师」。AI 免责句 `AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。` 保留在隐藏「推荐说明」「生成说明」与 Ivory 分享图文末。
- 删除的旧说明（部分保留于隐藏弹层）：发现页说明行、页码、轮播、8 个分类小标签；目录页头副标题；云图重复图例与说明段；对话首页「先聊两句，再开始学习」与老师/代理说明；详情「收藏只保存在本机…」脚注与底部免责小字；设置/账号/练习/复习等页的说明段落（迁移到对应「说明」/「ⓘ」弹层）；`home_quiz_practice_hint` 旧 testTag 随文字移除（无测试引用）。

## 3. 页面改动

### 3.1 发现（`ui/screens/DiscoverScreen.kt`）
- **单列列表**（`LazyColumn`，`discover_list`）：每行左侧 76dp 圆角缩略图（20 幅原创插画裁切），右侧衬线标题（18sp、≤2 行）+ 一句话摘要（14sp、≤2 行）+ 一行「分类 · 分钟」（13sp），最右 44dp 收藏星标；一屏约 5 张。难度、完整导语与正文在详情；AI 卡显示同一行式，不显示 AI 角标。
- 顶栏：菜单｜刷新（`discover_ai_refresh`，换一批，生成中禁用）｜「⋯」（`discover_more` → `想探索的方向…` `discover_ai_direction`、`推荐说明` `discover_ai_info` → `discover_ai_info_dialog`）。
- 筛选行：`LearnSegmented`（`推荐`/`基础卡`/`收藏`，tag 仍在 `discover_filter_ai/basic/favorites`；`testTagPrefix = "discover_filter_"`）+「分类」按钮（`discover_filter_category` → `discover_category_dialog`，8 类，每项 `discover_filter_<categoryId>`）。当前分类显示在按钮上；选分类后分段无选中。
- 状态行（仅「推荐」筛选）：`尚未配置老师，配置后可生成推荐。` / `正在生成…`（带进度圈）/ `生成失败：<错误>`；正常时不显示任何说明行。
- 空态：`还没有推荐卡片` / `暂无内置基础卡` / `还没有收藏` / `这一类暂时没有知识卡`；非推荐筛选提供「去看推荐」（`discover_empty_ai`）。
- 详情（`discover_detail`，18dp 顶圆角全屏面板）：顶栏关闭/收藏/分享/「⋯」（`生成说明` `discover_detail_ai_info`、`移除这张卡` `discover_detail_delete_ai`；内置卡为「说明」）；208dp 圆角插画、一行元信息（分类 · 难度 · 分钟）、衬线标题、导语、16sp 正文、「你的基础」卡片、底部固定主按钮「学习这张卡」。`你的基础`：AI 卡 `系统记录 · 生成时`、内置卡 `系统记录 · 当前`、旧卡 `系统记录 · 当前（生成时未记录）`；三色点 + 13sp 标签 + 14sp 要点 + 难度/方向。`生成说明` 弹层含 15sp 说明 + 红色免责句（`discover_detail_ai_note`，保留原 tag）。
- 行为保持：Pro/自定义默认 `推荐` 并自动生成；免费默认 `基础卡`、不自动生成，切到 `推荐` 或刷新/方向才生成（免费额度不变）；失败保留旧卡/基础卡并 10 分钟冷却；方向弹窗（`discover_ai_dialog`）仍是一次性、不写入设置、消耗 1 次请求；换一批保留收藏、最多 30 张；`学习这张卡` 自动带入卡片与系统基础；旧「发布」状态/入口不恢复；旧 `published` 标记仍自动清理。

### 3.2 云图（`ui/screens/KnowledgeMapScreen.kt`）
- 视觉：中性画布（浅=暖白卡片 / 深=石墨卡片）、细线、绿/琥珀/灰状态节点；去掉淡紫光晕与同心大圆，保留极淡中性星点；卡片 12dp 圆角；去掉重复图例与说明段；节点标题 14sp、宽 108dp（「条件概率的定义」不再单字换行）、高 76dp。
- 顶栏：菜单 + ⓘ（`map_info` → `map_info_dialog`「云图说明」：含手势提示、连线含义、掌握规则、不含自动推理链/不会伪造推理链）；计数行（`map_summary`）：已掌握/学习中/未开始三色点 + 数量（13sp）+ 「云图/框图」切换（`map_mode_cloud`/`map_mode_block`）。
- **每个聚类卡片内可手动缩放/拖动**（1.9.3 新增）：`BoxWithConstraints` 画布 `map_cloud_canvas` 使用 `detectTransformGestures`，双指缩放 0.7×–3.5×、单指拖动平移（以双指中心为锚点、限制平移范围）；通过 `graphicsLayer` 变换星点、连线与节点；缩放/平移时右上角出现「重置视图」图标（`map_cloud_reset`，自绘 Refresh），点击恢复 1.0×；节点 `clickable` 保留，**点按节点仍打开 `map_node_detail`**（来源、掌握度、稳定度、复习次数、最近自评、下次复习日、正文、「去复习」/「查看知识要点」）。画布 `stateDescription` 读出「缩放 X 倍」便于无障碍与自动化。
- 节点详情移除掌握规则/连线说明（移入 ⓘ）；空态：`知识云图还在等第一颗星` + 去对话学习/查看知识要点；框图视图仍为列表（中性色/自绘图标）。
- 行为保持：数据来自知识要点 + 复习记录，掌握度规则未改，不进入 AI/推荐卡，不伪造推理链。

### 3.3 去强调 AI（全 UI 文案）
- 发现：`AI 推荐` → `推荐`；`AI 推荐说明` → `推荐说明`；去掉列表/详情的 `AI` 角标；`AI 生成说明` → `生成说明`；`移除这张 AI 卡` → `移除这张卡`；状态/空态/错误：`尚未配置老师，配置后可生成推荐。`、`生成失败：…`、`还没有推荐卡片`、`点右上角刷新，生成一批推荐。`、`去看推荐`；方向弹窗「留空则根据云图选题」；「推荐说明」文案用「推荐/生成的卡片」替代「AI 卡」。
- 分享图：封面元信息不再写 `AI ·`；文末免责句保留。
- 通知/提示（`MainViewModel`、`DiscoverAi` 错误）：`才能生成推荐`、`移除卡片失败`、`保存推荐卡片失败`、`没有返回内容…`、`已生成 N 张推荐卡片…`；模型错误改「模型返回的内容无法解析…」「模型没有返回…」。
- 学习/反馈：`老师已点评`、`老师正在针对你的作答给出反馈…`、`已提交，等待老师点评…`、`老师正在回复中，请稍候再作答。`、输入占位「…老师会据此反馈」；同步会话文本「等待老师点评」；云端会话角色标签「老师」；历史/要点/学习选项空态与说明中的「AI」改「老师」或省略；云图说明「当前不包含自动推理链」。
- 保留：隐藏说明与分享图文末的 AI 免责声明（`AI 生成内容仅供学习参考，可能有误；请以教材或可靠来源为准。`）；内部提示词/领域注释与 `isAi` 等代码标识不变；开发者文档保留 AI 说明。

### 3.4 其他页面（3 个并行子代理执行，lead 复核）
- 对话：首页只留衬线大标题「你想学什么？」+ 一句说明 + 大输入区 + 自绘发送；删除输入框内小字与老师/代理行；会话页移除 AI 头像/名称行，直接进入阅读排版；用户消息中性底；输入栏 12dp 圆角、自绘麦克风/发送/停止；思考过程 14sp；Markdown 引用/表格/列表标记中性。
- 设置/高级设置：自绘单选/开关/Dropdown/按钮/图标；顶栏「⋯ → 说明」`settings_more` / `settings_help_item` / `settings_help_dialog`；各分区 ⓘ（`review_settings_help`、`pro_help`、`home_quiz_help`、`learning_options_help`）承载规则说明；保留限额、隐私 bullets、About/AGPL/许可与全部选项。
- 账号/云同步：头像改中性表面；长说明/隐私/保险库/登录/退出说明移入 `account_more → account_help`（`account_help_dialog`）；保留隐私卡 9 条、错误/状态/限额/保险库关键警示；未配置态只留首条提示 + 隐私卡。
- 复习：自绘日历（9–13sp 改 13sp、格子内边距调整）、开关、图标；说明收进 `review_more → review_info`（`review_info_dialog`）；`review_footer_note` testTag 随文字迁入弹层；评分/自评/题卡/权限等组件统一自绘控件；对错与掌握度语义色保留。
- 知识要点：说明进 `notes_more → notes_info`；勾选/搜索/删除用自绘控件/图标；保留分组与状态行。
- 历史：中性列表/卡片、自绘图标；保留副标题与总数。
- 练习/本次学习选项/云端会话/题卡：自绘控件与按钮、14dp 弹窗、细边框；说明进 `practice_help`/`learning_options_help`；题卡状态与反馈文字「老师」化；云端只读说明保留。
- 分享图（`ui/DiscoverShareImage.kt`）：Ivory 暖白底 + 四周 1px 细边框（24px 内缩、32px 圆角）、内缩 28px 圆角插画（928×380）、衬线标题 66px、黑灰正文 36–38px、中性来源与 AI 免责 28px；仍 1080px 宽 PNG。

## 4. 验证

### 4.1 自动化（2026-12-30）
- `gradle :app:testDebugUnitTest` → **BUILD SUCCESSFUL**；**71 suites / 771 tests / 0 failures / 0 errors / 2 skipped**。
- `gradle :app:assembleRelease` → BUILD SUCCESSFUL。
- 更新/新增：`DiscoverScreenTest`（单列/无分页、滚动到末张、分段筛选、分类弹层、推荐说明、生成说明/移除入口、无 AI 角标、AI 文案更新、免费默认/自动生成门控）、`LandingScreenTest`（老师/代理说明移除、未配置引导）、`KnowledgeMapScreenTest`（三色计数、ⓘ 说明、**缩放/重置/点按测试**：双指张开后 `stateDescription` > 1.15 倍、重置回 1.0、缩放后点按仍打开详情；7 项）、`ReviewNavigationTest`（空云图等待）、`SettingsScreenTest`（版本 1.9.3-preview（13））、`QuestionCardTest`/`ChatScreenTest`/`LearningOptionsDialogTest`/`CanonicalConversationTest`（老师化文案）。
- 审计：`app/src/main` 下 Material icons/`Icons.*` 0 处；硬编码紫/靛/青/金 0 处；`fontSize < 13.sp`/`lineHeight < 18.sp` 0 处；`Brush.*` 调用 0 处。

### 4.2 模拟器（Android 16，1080×2400，411dp）
- 1.9.2-preview（12）覆盖安装 1.9.3-preview（13），数据/登录/Pro 保留；测试期间系统深浅色切换 `cmd uimode night no/yes`。
- 浅色 Ivory：发现单列（5 行）、分类弹层、顶栏「⋯」、推荐说明（15sp）、详情（顶栏四图标、圆角插画、衬线标题、16sp 正文、你的基础、底部固定主按钮）、云图（三色计数、中性画布、ⓘ 说明、节点详情）、对话首页、会话（无头像、衬线标题、自绘输入栏图标）、历史、设置、高级设置、复习（含 ⋯ 说明）、分享面板（`Sharing image`）与拉出的分享 PNG。
- 深色 Default：发现、推荐说明、详情+基础、云图（含 ⓘ/节点详情）、对话首页、设置、高级设置、复习；白底黑字主按钮、石墨卡片、细边框、自绘底栏/图标均正常；云图节点 108dp 后标签不再单字换行。
- 证据：`F:\Study\qingxue-work\free-llm\free-discover-debug\e2e\193-*.png`（浅色 18 + 深色 14；发现/推荐说明/详情/云图/云图说明已按最终构建重拍）。云图缩放由 Robolectric 双指手势测试覆盖（`stateDescription` 从 1.0 变为 >1.15 倍、重置回 1.0、点按节点仍打开详情），模拟器上未用真实双指手势复测（adb 无法注入多点触控）。
- 分享 PNG：`193-light-share.png`（1080×1776、590,838 字节；Ivory 卡片，封面无 `AI ·`，文末保留免责句）。

### 4.3 发布与官网
- **GitHub 预发布**：`v1.9.3-preview`（release id `503885646`；`draft=false`、`prerelease=true`、`make_latest=false`；target `23f372cb0896709c74ce8d9406026a7ddc52816c`）；资产 `Lijie-1.9.3-preview.apk`（10,297,611 字节；GitHub digest `sha256:0cb2ade46ea55545a722ac076b6d6677f63166b8bffed2eda07cb232f70ecf90`）与 `SHA256SUMS.txt`（91 字节；digest `sha256:7494beb0a2820d51b528d1950315302a975c8d72c57668ff09bcf4b00fd4d455`）。公网完整下载实测 10,297,611 字节、SHA-256 与本地一致；`releases/latest` 仍为稳定版 `v1.3.0`。
- **源码与文档**：Android 提交本地 `ea0e6d5460d8004ed3e73dcdaa1df5ad42fd6da4`（树 `2f1eb1b9d84cbe38f8ddb4223cb2043e3c8fca31`，父 `285f09bd7b9aa1343e003a991cbe5e8c83f1399f`）→ 远程 main `23f372cb0896709c74ce8d9406026a7ddc52816c`（树相同，API 推送，43 个文件）；预发布 target 即此提交；后续仅文档回填不改变 APK/资产。
- **官网**：页面提交本地 `82cf967dee15f2886deee708b9f3881fbce63631`（树 `fd0a8d68bb4c5bf83da76b880b44b8f232f62227`，父 `27b22f6c…`）→ 远程 `890b1ef109407325390283d79489a018d6fa7afc`（树相同，2 个文件）；线上 `https://m-y-chen.github.io/` 浏览器复验 **29/29 通过**（`F:\Study\qingxue-work\site-review-v0193\live\verify.json`、`verify.log`、`desktop-zh-hero.png`、`desktop-zh-download.png`、`desktop-en-hero.png`、`desktop-en-download.png`、`mobile-zh-hero.png`、`mobile-zh-download.png`）：中英双语、预览版徽标、`Lijie-1.9.3-preview.apk`、10,297,611 字节（约 9.82 MB）、SHA-256 与复制按钮、6 条安装说明、三张下载卡、8 功能卡/11 FAQ 未回退、桌面/移动无溢出、404、无控制台/请求错误；APK `Range 206` `bytes 0-0/10297611`、`SHA256SUMS.txt` `206` `bytes 0-0/91`。本地 26/28（两项失败为 Node 对 GitHub 资产的偶发连接，线上通过）。官网功能卡/截图/品牌仍为 1.3.0 / LearnHarness 旧品牌时期内容，本次未重拍/重写。

## 5. 兼容与数据
- 版本：`1.9.3-preview` / versionCode 13（可覆盖 1.9.2/1.9.1/1.9.0-preview）；`applicationId` `com.mychen.qingxue` 与发布密钥不变，v2+v3 签名。
- 无数据模型/存储协议/限额/代理/账号同步/FSRS 规则变更；仅新增 UI 状态（云图缩放/平移 `rememberSaveable`）与自绘组件；旧 `published` 清理仍在；分享图缓存机制不变（仍只保留最近一张）。
- 旧截图/官网功能卡未重拍；官网文案仅更新下载区与 Android 简介、预览说明（不强调 AI：改为「推荐」「按需生成」）。

## 6. 已知限制
- 标题衬线依赖系统 Noto Serif CJK；极老/精简 ROM 回退无衬线，不崩溃、不打包字体。
- 保留的必要 13–15sp 文字：状态、元信息、AI 免责（隐藏说明与分享图）、隐私/限额、错误提示；说明性段落已移入隐藏菜单。
- 插画保留为小缩略图与详情顶部图；应用图标「阶光」未改；未移植桌面布局（侧栏/全屏星空）。
- 云图缩放仅在聚类卡片内部；框图视图不缩放；未在折叠屏/平板上实测；双指手势用 Robolectric 注入验证（缩放状态/重置/点按），模拟器未用真实双指操作。
- 未测 360dp 极窄屏、实体真机、长期深色 OLED；未在微信/小红书内实测分享接收；官网功能卡/截图仍旧。
- 文案「老师」化后，若用户自定义模型/免费/Pro 均统称「老师」；内部 `isAi`、提示词与开发者文档仍保留 AI 术语。

## 7. 文件清单（本版新增/改动）
- 新增：`ui/theme/LearnIcons.kt`、`ui/components/LearnControls.kt`、`docs/PREVIEW_1.9.3.md`。
- 主题：`ui/theme/Color.kt`、`ui/theme/Type.kt`、`ui/theme/Theme.kt`（未改结构）。
- 主要页面：`ui/screens/DiscoverScreen.kt`、`LandingScreen.kt`、`ChatScreen.kt`、`KnowledgeMapScreen.kt`、`SettingsScreen.kt`、`AccountScreen.kt`、`ReviewScreen.kt`、`NotesScreen.kt`、`HistoryScreen.kt`、`PracticeSetupScreen.kt`、`LearningOptionsDialog.kt`、`CloudConversationsScreen.kt`。
- 组件：`PrimaryTabHeader.kt`、`Common.kt`、`QuestionCard.kt`、`ProSection.kt`、`QuizOverridesSection.kt`、`ReviewCalendar.kt`、`ReviewDialogs.kt`、`ReviewPermissions.kt`、`ReviewSettingsEditor.kt`。
- 其他：`ui/LearnHarnessApp.kt`（自绘底栏/抽屉/加载页、主 Tab 图标）、`ui/DiscoverShareImage.kt`、`ui/MainViewModel.kt`、`domain/discover/DiscoverAi.kt`（错误文案/提示词内部不变）、`account/CanonicalConversation.kt`。
- 测试：`DiscoverScreenTest.kt`、`LandingScreenTest.kt`、`KnowledgeMapScreenTest.kt`、`ReviewNavigationTest.kt`、`SettingsScreenTest.kt`、`QuestionCardTest.kt`、`ChatScreenTest.kt`、`LearningOptionsDialogTest.kt`、`CanonicalConversationTest.kt`（其余既有测试保持通过）。
- 文档：`README.md`、`docs/PREVIEW_1.9.3.md`、`docs/FREE_TIER.md`（1.9.3 视觉说明）；外部说明 `F:\Study\qingxue-work\free-llm\PREVIEW-1.9.3-NOTES.md`。
