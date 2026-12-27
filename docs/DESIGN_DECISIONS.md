# 设计决策与实现记录

本文记录「轻学 LearnHarness」安卓版在已批准计划范围内做出的实现决策、取舍与已知限制。需求说明未明确的细节按“简单、可解释、对学习者友好、可离线自洽”的原则选定，并在此留档。

## 1. 应用标识与工程

- **包名 / namespace**：`com.mychen.learnharness`。原拟的 `com.m-y-chen` 含连字符，不是合法的 Android 包名，故规范化为 `com.mychen.learnharness`。
- **应用名**：轻学 LearnHarness；版本 `1.0.0`（versionCode `1`）。
- **独立工程**：位于 `F:\Study\learnharness-android`，与上游 `F:\Study\learnharness` 完全分离；未修改上游仓库。上游仅用于借鉴教学理念与复制 AGPL-3.0 `LICENSE`。
- **构建组合**：AGP 8.13.2、Gradle 8.14.3、Kotlin 2.2.21、Compose BOM 2025.11.01（Compose 1.9.5 / Material 3 1.4.0）、OkHttp 4.12.0、kotlinx-serialization 1.9.0、Robolectric 4.16.1。
- **工具链备注**：`F:\Study\toolchains\env.ps1` 原第 5 行把路径写成 `$(jdk-17.0.2.FullName)`，PowerShell 无法解析；已修正为字面量路径，使 `java` / `gradle` 进入 PATH。
- **构建脚本**：仅一个 `:app` 模块；版本目录 `gradle/libs.versions.toml`；Gradle wrapper 的 `distributionUrl` 指向官方 `services.gradle.org`。

## 2. 架构

```
com.mychen.learnharness
├── AppContainer / LearnHarnessApplication / MainActivity
├── data
│   ├── model/Models.kt            会话、消息、作答、计划、要点、设置等数据模型（@Serializable）
│   └── store/
│       ├── JsonFileStore.kt       临时文件 + fsync + 原子 rename + .bak 备份
│       ├── LearnRepository.kt     会话/要点 StateFlow 仓库；级联删除；要点去重；加载恢复
│       └── SettingsStorage.kt     SettingsStorage 接口 + SharedPreferences 实现
├── domain
│   ├── protocol/                  lh-plan / lh-question / lh-notes 解析与严格校验（纯 Kotlin）
│   ├── prompt/                    系统提示词、参考要点预算、历史裁剪、上下文组装
│   ├── BaseUrl、ProviderPreset、SettingsValidator、Titles、TimeFormat、
│       QuestionGrader、AnswerMessageFormatter、SessionProgress、SessionAnalysis、SessionRecovery
├── network
│   ├── OpenAiClient.kt            ChatService 的 OkHttp 实现（SSE、取消、错误映射、测试连接）
│   ├── SseParser.kt               SSE 行解析（多行 data、注释、[DONE]、非流式回退）
│   ├── CompletionChunkParser.kt   delta/message/reasoning/错误/内容数组解析
│   ├── StreamChunkDecoder.kt      行 → StreamEvent（纯逻辑、可测）
│   ├── ApiErrors.kt               中文错误映射（HTTP 状态 + 服务端摘要）
│   └── ModelsListParser.kt        /models 响应容错解析
└── ui
    ├── MainViewModel.kt           唯一 ViewModel：设置、会话/要点流、流式生成、作答、删除、测试连接
    ├── LearnHarnessApp.kt         根组件：加载态、底部导航、会话页切换、Snackbar
    ├── screens/                   HomeScreen、ChatScreen、NotesScreen、SettingsScreen
    ├── components/                QuestionCard、MarkdownText、Common（对话框/空状态/徽标）
    └── theme/                     Material 3 深浅色、中文排版、Markdown 调色板
```

- **无 Navigation / Room / Hilt**：导航用单一 Activity 内的状态（`rememberSaveable` + `BackHandler`）实现；数据用 JSON 文件 + StateFlow；依赖由 `AppContainer` 手工装配。这样依赖最少、可测试、也最符合“本地 JSON 持久化”的要求。
- **状态与并发**：唯一 `MainViewModel` 使用 `viewModelScope`；生成协程运行在注入的 IO 调度器上；仓库所有读写方法 `@Synchronized`，写盘为原子操作。全应用同一时刻只允许一个生成任务；离开会话页不取消生成，重新进入可继续看到流式内容（后台完成仍会保存计划/要点/题号）。删除会话、清空数据、开始新会话会取消当前生成。
- **旋转 / 进程重启**：ViewModel 在旋转时保留；当前标签、打开的会话 id、表单与设置草稿、思考过程折叠状态等用 `rememberSaveable` + `SaveableStateHolder` 保存。草稿 500ms 防抖落盘；流式内容每个增量更新内存、约每 800ms 落盘。进程被杀后，残留的 `STREAMING` 消息在下次加载时恢复为带部分内容的 `ERROR`（可重试），题号从已完成消息重新派生。
- **返回键**：会话页返回只关闭会话（不取消后台生成，草稿立即落盘）；要点/设置 tab 返回回到学习 tab。

## 3. Markdown 与 LaTeX 渲染

- **方案**：`AndroidView(TextView)` + **Markwon 4.6.2**（`core`、`inline-parser`、`ext-tables`、`linkify`、`ext-latex`）+ **JLaTeXMath**（`ru.noties:jlatexmath-android:0.2.0`，Maven Central）。
- **关键坑（已修）**：`JLatexMathPlugin` 在构建时**强制要求**先注册 `MarkwonInlineParserPlugin`，否则运行时抛 `IllegalStateException: Requested plugin is not added`。此问题由 Robolectric UI 测试在开发阶段捕获并修复。
- **删除线**：最初引入 `ext-strikethrough`，但启用 Markwon 内联解析器后 GFM 删除线扩展不再生效；删除线并非需求项，故移除了该依赖与插件，避免“文档声称支持但实际不生效”。标题、列表、表格、引用、行内/围栏代码、粗体/斜体、链接、换行、LaTeX 公式均保留。
- **代码块**：Markwon 代码块以等宽文本 span 渲染，长行在可用宽度内换行，不撑破父布局（满足“横向滚动或换行”中的换行方案）。
- **选项点击的坑（已修）**：选项文本使用 `AndroidView` 渲染 Markdown 时，触摸会被 TextView 拦截，导致 `Modifier.toggleable` 收不到点击。修复方式：
  1. 选项里的 `MarkdownText` 关闭 `linksClickable`（不设置 `LinkMovementMethod`）；
  2. 在选项行上再覆盖一层透明的 `clickable` 触摸层（用 `clearAndSetSemantics {}` 避免重复无障碍节点），无障碍语义仍由下方整行的 `toggleable`（含 `contentDescription`、Role、选中状态）提供。
- **流式渲染节流**：ViewModel 每个 token 都更新内存状态（保证崩溃恢复尽量新）；`MarkdownText` 内部用 `rememberThrottledText` 将文本更新限制为约 60ms 一次（尾随保证最后一次变化一定渲染）。`MarkdownText` 在 `update` 中同步 `setMarkdown`；解析失败自动降级为纯文本。
- **自定义主题**：链接、引用条、代码背景/文字、表格边框/表头、分割线与 LaTeX 文字颜色随深浅色切换；`Markwon` 实例按主题/字号/密度缓存共享，LaTeX 使用共享的 2 线程守护线程池。
- **未验证项**：JLaTeXMath 实际字形绘制、链接跳转、Markwon 表格在真机上的观感需要模拟器/真机验证（Robolectric 只验证了语义与交互）。

## 4. 结构化协议解析

- **标签**：`lh-plan`、`lh-question`、`lh-notes`；围栏 info 第一个词精确匹配（大小写不敏感；`lh-question json` 可识别；`lh-questions` 不算）。
- **消息解析模式**：`COMPLETE`（完成）、`STREAMING`（流式隐藏所有 `lh-*` 块及未成形的围栏行，显示“正在整理…”）、`INTERRUPTED`（停止/失败/恢复的消息隐藏协议块，显示“未完成的结构化内容已隐藏”，不渲染题卡）。
- **严格校验**（任一不过则整块无效，降级为带提示的代码块原文展示，绝不崩溃）：
  - `lh-plan`：`steps` 非空（≤50）、id/title 必填、id 唯一、status ∈ pending/active/done（缺省 pending）、最多一个 active。
  - `lh-question`：id、prompt、kind 必填；single 的 options ≥2、answer 恰一个且在 options；multi 的 options ≥2、answer 至少一个且都在 options（重复值去重）；short 的 reference 必填（options/answer 可空）；option id 唯一且 text 非空。
  - `lh-notes`：points 非空（≤60）；每条 title、content 必填；id 可选。
- **容错**：JSON 前后夹带说明文字时尝试截取首 `{` 至末 `}` 重解析；JSON 容忍未知字段与宽松语法；`lh-question` 的 explanation/reference/topic 对选择题可选。
- **多条规则**：同一消息多个题卡全部按顺序渲染；多个 `lh-plan`/`lh-notes` 取最后一个有效块；流式期间连续协议块合并为一个占位。
- **未闭合协议块**：完成态一律视为无效并降级展示（`hasUnclosedProtocolBlock` 标记）；避免把截断 JSON 当题卡。
- **应用规则**：`lh-plan` 仅在**学习**模式写入 `session.plan`（练习模式忽略，不显示进度条与菜单入口）；`lh-notes` 在两种模式下均保存到要点库；题号 `questionIds` 来自已完成消息中的有效题卡并去重。
- **历史清理**：`sanitizeForHistory` 去掉被停止消息尾部未闭合的 `lh-*` 块与未成形围栏行。

## 5. 提示词与上下文

- 教学/练习两套系统提示词，明确教学节奏、练习节奏、作答格式、协议 JSON 示例、LaTeX 写法、禁止提前泄露答案等。教学：先摸底 1–3 题 → `lh-plan` → 分步讲解 + 每步 `lh-question` → 反馈 → 总结 + `lh-notes`。练习：一次一题、先点评再下一题、默认共 5 题、结束后简短总结、不输出 `lh-plan`。
- 每次请求的 system prompt 附加“本次会话上下文”：模式、目标/主题、基础说明、当前计划快照、参考要点、题目状态（已出/已作答/等待作答、待点评简答题）、练习进度。
- **参考要点**：学习模式创建会话时，若开关打开则快照当时要点库中最近更新的至多 30 条 id（按更新时间倒序）；练习模式记录用户勾选的要点（按勾选顺序）。之后每轮按当前内容注入，已删除的要点自动跳过。最多 30 条、正文最多 4000 字符（超出截断最后一条并加省略号）。
- **历史裁剪**：按字符预算 `24,000`（24k，位于要求的 24k–32k 区间）。从最新向前累计；**最新一条消息始终保留**；包含**尚未作答题卡**的 AI 消息即使超预算也保留；`ERROR`/`STREAMING` 消息不发给模型；`STOPPED` 消息保留清理后的部分内容；`reasoning` 永不回传；不调用任何摘要。
- **新会话首条用户消息**：学习含学习目标、基础/补充说明与“先摸底再计划”；练习含练习主题（如有）与“一次只出一道题”。

## 6. 题卡与作答

- 题卡为原生 Compose 卡片：类型徽标、题号、Markdown 题干/选项、可选“我的思路”（多行）、单选/多选/简答控件、“提交答案”。
- **单选/多选**：本地即时判分（多选需所选集合与正确集合完全一致，无部分得分）；展示“回答正确/错误”、你的答案、正确答案、解析（如有）；正确/错误选项高亮；提交前不展示答案、解析、参考答案；锁定后输入与按钮消失、选项不可点。
- **简答**：提交后显示“已提交，等待 AI 点评…”，参考答案仅在 AI 回复到达后展示并标记“AI 已点评”；“是否已反馈”不单独持久化，而是由“作答消息之后是否存在已完成的 AI 回复”动态推导，重启/重试后自动自愈；失败/停止/生成中的回复不算已反馈。
- **同一题只作答一次**：`answers` 以题号 `question.id` 为键；ViewModel 与界面双重拦截；生成中禁止作答。
- **作答消息**：`【作答】题号 q1\n我的思路：…\n我的答案：…`（多选用 `A、C`；单选一个字母；简答为原文；未填思路写“（未填写）”）。
- **无障碍**：选项整行 `toggleable`（Role RadioButton/Checkbox）、`contentDescription = "选项 A：…"`，作答后附加“，正确答案”/“，你的选择，错误”，图标亦有描述；题卡按钮、返回、菜单、删除、思考过程开关等均有中文描述或可见文字。
- 题卡草稿（未提交前选择/输入）不持久化；已提交作答会立即落盘。

## 7. 要点库

- **身份与去重**（`sessionId + 协议 id / 标题 / 序号`）：显式 id → `sessionId:id`；无 id 时优先匹配同一会话中标题相同的已有要点；否则 `sessionId:i{index}`。同一会话重复输出同一要点会更新标题/内容并保留 `createdAt`。
- **来源分组**：按 `sessionId` 分组，组标题取来源会话标题，日期取 `sessionCreatedAt`，按组内最新更新时间倒序；显示“来源会话 · 日期 · N 条要点”。
- **删除**：删除单条要点只删该条（来源会话保留）；**删除会话级联删除该会话的全部要点**（确认弹窗中明确告知）；清空本地数据删除全部。
- **搜索**：标题或内容包含关键词（忽略大小写），实时过滤；无结果显示“没有找到匹配的要点”。
- **用所选要点练习**：在要点库勾选（可多选）→ 底部按钮“用所选要点练习”→ 直接创建练习会话（不经过首页表单）；若未配置模型服务则提示并跳转设置。这是“直接开始练习”的清晰交互。
- 首页练习表单也可从全部要点中勾选并可选填主题；两处选择状态独立。

## 8. 模型请求

- OpenAI 兼容 `POST {base}/chat/completions`，`stream=true`；请求体仅 `model`、`stream`、`messages`（system + 裁剪后的历史），不发送 temperature/max_tokens/stream_options，最大化兼容性。
- 请求头：`Content-Type: application/json`、`Accept: text/event-stream`；仅当 API Key 非空时添加 `Authorization: Bearer <key>`（支持本地免鉴权服务）。
- SSE：逐行读取；支持分片、多行 `data:`、注释/keep-alive、`event:`/`id:`/`retry:`、`data: [DONE]`、`reasoning_content`（并兼容 `reasoning` 别名）、`finish_reason`、usage-only 帧、缺失 usage、流内 `error` 对象/字符串；`content` 支持字符串与内容分片数组。
- **非流式回退**：响应不是 SSE（首行以 `{`/`[` 开头）时按完整 JSON 解析（`choices[0].message`）；HTTP 200 但空响应/无法解析/仅 reasoning 均转为中文错误。
- **错误映射**：400/401/403/404/408/413/429/5xx 等有中文前缀并保留“服务端信息：…”摘要（压缩空白、截断 300 字符）；超时（含 OkHttp `callTimeout`/`InterruptedIOException("timeout")`）、未知主机、连接拒绝、TLS、其他 IOException 均有中文提示；错误信息绝不包含 API Key。
- **取消**：`invokeOnCompletion` 在协程取消时调用 `call.cancel()`；阻塞读被中断后 `ensureActive()` 重抛取消，不误报网络错误；流式收到 `Finished`/`Failed` 后立刻停止读取并关闭响应。
- **超时**：流式客户端连接 20s、写 30s、读 120s、无总超时（允许长回答）；测试连接独立派生的客户端 15s 总超时。测试可通过构造参数注入更短超时。
- **测试连接**：`GET {base}/models`，有 Key 时带 Bearer，无 Key 不带；成功显示模型数量与名称（最多列 8 个）；HTTP 200 但非标准列表时仍提示成功但无法解析；失败显示中文错误 + HTTP 状态；不保存/不记录 Key、不打印日志。
- **Base URL 规范化**：去首尾空白与末尾斜杠；误粘贴的 `/chat/completions`、`/models` 后缀自动去除；未写协议时本地/内网地址默认 `http://`、其余默认 `https://`；拒绝非 http(s)、含空格、带用户信息、查询串或 fragment 的地址。预设均为规范化 https 地址。
- **预设**：DeepSeek、通义千问、Kimi/月之暗面、智谱 GLM、硅基流动、OpenAI、自定义；选择后自动填 Base URL 与首个建议模型，并展示可点击的建议模型胶囊；模型名可自由编辑。自定义服务允许不填 API Key。
- **配置判定**：`baseUrl` 与 `model` 非空，且（API Key 非空 或 选择“自定义”）。首次启动默认 DeepSeek 预设但无 Key → 首页显示配置提示条；点击开始会提示并切换到设置页。

## 9. 持久化与隐私

- 数据目录：`filesDir/learnharness-data/`，`sessions.json` 与 `notes.json`；写入为 `*.tmp` + `fsync` + 原子 rename，覆盖前把旧主文件备份为 `*.bak`；主文件损坏时尝试从 `.bak` 恢复并修复主文件（恢复过程不覆盖备份）；两份都坏时以空数据启动不崩溃。
- 设置存 `SharedPreferences`（`learnharness_settings`，MODE_PRIVATE）：provider、base_url、model、api_key。API Key 以**明文**保存在应用私有沙箱内（未额外加密），不写日志、不上传；通过 `allowBackup=false` + `fullBackupContent`/`dataExtractionRules` 排除系统备份与设备迁移。
- 仅申请 `INTERNET` 权限；`usesCleartextTraffic=true` 以支持本地/局域网 http 服务（README 与设置页均提示明文风险）；无麦克风、存储、相册、位置等权限。
- 无账号、云同步、遥测、广告、自动更新、自建中转服务器、导入导出或桌面端互通。
- 清空本地数据：取消生成与测试连接，清空会话/要点文件、SharedPreferences（含 API Key）、内存选择状态，设置恢复默认；需二次确认。

## 10. 界面与交互

- 底部导航：学习 / 要点 / 设置；会话页全屏（隐藏底部导航）。首页/设置/要点使用独立 `TopAppBar`，会话页有进度条（仅学习模式且有计划时）。
- 首页：品牌头部 + 渐变“轻”标识；配置提示条；学习/练习分段切换；表单校验与错误提示；最近会话卡片（模式徽标、更新时间、标题、进度或练习题目数、生成中指示）；点击继续；菜单与长按均可触发删除确认（提示将同时删除要点）。
- 会话页：思考过程默认折叠（流式思考中自动展开，用户可手动切换）；用户气泡右对齐；AI 消息带“轻”头像；计划/要点提示卡片可点击打开对话框；错误卡片带“重试”；停止后显示“已停止生成”；流式未闭合协议块隐藏并显示“正在整理…”；底部多行输入框 + 发送/停止按钮；输入发送被 `imePadding`/insets 处理。
- 自动滚动：使用 `LazyColumn(reverseLayout = true)`（最新消息在索引 0，天然贴底）；新消息/打开会话/发送/提交答案/键盘弹出时回到底部；流式增长仅在用户处于底部时保持贴底，用户上滑阅读时不打扰。
- 深浅色跟随系统；中文排版正文 16sp/行高 26sp；Edge-to-edge；启动页用 `core-splashscreen`（Android 12+ 系统 SplashScreen，低版本兼容）；自适应图标（渐变背景 + 打开的书与星芒 + Android 13 单色图标）。
- 设置页：预设下拉、Base URL、模型与建议胶囊、API Key（默认密码掩码，可切换显示/隐藏）、测试连接与结果卡片、保存校验、关于（版本、非官方声明、上游链接、AGPL-3.0 全文/第三方声明、隐私说明）、清空本地数据。
- 关于里的 AGPL 全文从 `res/raw/agpl_3_0.txt` 读取；开源许可弹窗列出运行时与测试组件。

## 11. 构建与发布

- Debug：`app/build/outputs/apk/debug/app-debug.apk`。
- Release：`app/build/outputs/apk/release/app-release.apk`；**MVP 阶段使用本机 debug keystore 签名**（`signingConfig = signingConfigs.getByName("debug")`），以便直接安装验证。**正式发布前必须由发布负责人用独立发布 keystore 重新签名**；仓库不包含任何 keystore、`keystore.properties`、`local.properties` 或 API Key。
- `isMinifyEnabled=false`、`isShrinkResources=false`（未启用 R8；避免序列化/Markwon 反射相关的裁剪问题，后续可开启并补规则）。
- Release 未做 ABI 拆分；APK 内包含 JLaTeXMath 字体资源。
- 未运行/未作为门槛：Android Lint（配置 `abortOnError=false`，未纳入最终验收）；真机/模拟器端到端、截图、JLaTeXMath 实际渲染、链接跳转由发布负责人在模拟器验证。

## 12. 测试策略与已知限制

- **JVM 单元测试**：协议解析、判分/格式、计划进度、简答反馈推导/恢复、Base URL/预设/校验、提示词/参考要点预算/历史裁剪、原子文件存储与备份恢复、仓库级联删除与要点去重、SSE/非流式/错误/空响应解码、错误映射、/models 解析、MockWebServer 客户端（流式成功、401/429/5xx/404、超时、取消、连接失败、非流式回退、测试连接、无 Key、非法 URL）、ViewModel 全流程（新建/练习/流式/停止/失败重试/作答判分/简答等待反馈/删除/清空/保存设置/测试连接/草稿防抖）。
- **Robolectric Compose UI 测试**（`@Config(sdk = [35])`，因当前 JDK 17 上 Robolectric 对 SDK 36 要求 Java 21；compileSdk/targetSdk 仍为 36）：首页（品牌/空态/配置引导/表单校验/模式切换/要点勾选/会话进度/菜单与长按删除确认）、题卡（单选/多选/简答/判分/锁定/等待点评→已反馈/生成中禁用/无障碍描述/点击选项文字）、设置（预设自动填充、建议模型、可编辑、校验与规范化、显示/隐藏 Key、测试连接成功/失败/加载/非法 URL/清空结果、清空数据确认、许可弹窗、关于/隐私文案）、要点库（分组/搜索标题与内容/空态/选择练习/清空选择/删除确认）、会话页（完整消息/计划进度/思考过程折叠/计划与要点弹窗/删除确认/输入发送清空草稿/流式占位与停止/错误重试/停止标记/练习模式不显示计划/另一会话生成中提示/已作答题卡）。
- Robolectric 不验证实际绘制（字体、LaTeX 字形、二维码等不存在）、真实软键盘、真实网络与真机性能；这些留给模拟器/真机 E2E。
- **无 Room/Hilt/Navigation**：这是有意的轻量选择，减少依赖与构建风险。
- **未实现**：文件/图片上传、应用内语音、知识图谱可视化、插件、账号、云同步、导入导出、桌面互通、自动更新、提示词自定义、会话标题手动重命名、消息重新生成（仅对失败消息提供重试）。
- **LaTeX 范围**：取决于 JLaTeXMath 支持的 TeX 子集；复杂宏包/环境（如 TikZ、部分 `\begin{...}` 环境）可能无法渲染或显示错误；行内 `$...$` 与独立 `$$...$$` 已启用。若不支持，公式区域会显示为错误占位或原始文本，不影响其他内容。
- **长会话**：历史仅按字符预算裁剪，不做摘要；极端超长单条消息仍会整体保留（最新/保护消息），可能超出上下文限制并触发服务端 400（会显示服务端错误摘要）。
- **页面状态**：离开会话页后思考过程展开状态、对话框状态、题卡未提交草稿不保留（已提交答案保留）；滚动位置不保证恢复。
- **截图**：仓库暂未内置截图；`docs/screenshots/` 为发布流程预留（由 lead 在模拟器/真机截图后放入并在 README 展示）。
