# 设计决策与实现记录

本文记录「LearnHarness 非官方二创版」（Android）在已批准计划范围内做出的实现决策、取舍与已知限制。需求说明未明确的细节按“简单、可解释、对学习者友好、可离线自洽”的原则选定，并在此留档。

## 1. 应用标识与工程

- **包名 / namespace**：`com.mychen.learnharness`。原拟的 `com.m-y-chen` 含连字符，不是合法的 Android 包名，故规范化为 `com.mychen.learnharness`。
- **应用名**：`LearnHarness 非官方二创版`（应用 label、首页、设置/关于、README 与发布标题统一）；applicationId `com.mychen.qingxue`（保留既有 v1.1.0 安装/数据，namespace 保留 `com.mychen.learnharness`）；版本 `1.2.0`（versionCode `3`；v1.1.0 为 `2` 的历史版本）。旧版 1.0.0（`com.mychen.learnharness`）数据不自动迁移（不同 applicationId 使用独立数据目录，旧版可共存）。品牌回退只改显示名与图标，技术标识（applicationId、`qingxue_*` prefs、数据目录 `learnharness-data`、vault 参数、同步集合/ID/协议）保持不变；1.2.0 在同 applicationId 上覆盖升级，新增复习数据目录 `learnharness-data/review/` 与提醒标记 `review_reminder_local`。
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
├── review/                       FSRS-6、复习模型/存储/排期、出题配置解析、自评、提醒计划/调度/通知、.ics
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
    ├── screens/                   HomeScreen、ChatScreen、NotesScreen、ReviewScreen、SettingsScreen
    ├── components/                QuestionCard、MarkdownText、Common（对话框/空状态/徽标）
    └── theme/                     Material 3 深浅色、中文排版、Markdown 调色板
```

- **无 Navigation / Room / Hilt**：导航用单一 Activity 内的状态（`rememberSaveable` + `BackHandler`）实现；v1.2.0 底部导航为 学习 / 要点 / 复习 / 设置，通知点击通过 `open_review` extra 与 `reviewOpenRequest` 序号回到复习根页面；数据用 JSON 文件 + StateFlow；依赖由 `AppContainer` 手工装配。这样依赖最少、可测试、也最符合“本地 JSON 持久化”的要求。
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

- 教学/练习两套系统提示词，明确教学节奏、练习节奏、作答格式、协议 JSON 示例、LaTeX 写法、禁止提前泄露答案等。教学：先摸底（默认 3 题，1–8 可配）→ `lh-plan` → 分步讲解 + 每步 `lh-question` 检查（默认 1 题，1–5 可配）→ 反馈 → 总结 + `lh-notes`。练习：一次一题、先点评再下一题、达到目标题量（默认 5，1–20 可配）或用户结束后简短总结、不输出 `lh-plan`。静态提示词中的「摸底 1–3 题 / 默认共 5 题」改为可被本次配置覆盖的默认表述，保留一次一题/等待作答/反馈纠错等方法学。
- 每次请求的 system prompt 附加“本次会话上下文”：模式、目标/主题、基础说明、当前计划快照、参考要点、题目状态（已出/已作答/等待作答、待点评简答题）、练习/复习进度。v1.2.0 在系统提示末尾追加「本次出题配置（App 生成；优先级高于其它默认题量/难度规则）」：难度及语义、摸底/每步检查题量、逐知识点题量与难度、达标后停止出题。会话创建时把全局默认 + 单知识点覆盖 + 本次会话覆盖解析为 `StudyConfig` 冻结进 `Session.study`；旧会话无 `study` 时沿用旧提示行为。
- **参考要点**：学习模式创建会话时，若开关打开则快照当时要点库中最近更新的至多 30 条 id（按更新时间倒序）；练习模式记录用户勾选的要点（按勾选顺序）。之后每轮按当前内容注入，已删除的要点自动跳过。最多 30 条、正文最多 4000 字符（超出截断最后一条并加省略号）。
- **历史裁剪**：按字符预算 `24,000`（24k，位于要求的 24k–32k 区间）。从最新向前累计；**最新一条消息始终保留**；包含**尚未作答题卡**的 AI 消息即使超预算也保留；`ERROR`/`STREAMING` 消息不发给模型；`STOPPED` 消息保留清理后的部分内容；`reasoning` 永不回传；不调用任何摘要。
- **新会话首条用户消息**：学习含学习目标、基础/补充说明与“先摸底再计划”（按 `probeCount` 生成摸底目标）；练习/复习带目标题量与难度（复习含知识点标题 + 内容快照 +「共 N 题，难度：…」与一次一题/答后点评要求）。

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
- **与复习的关系（v1.2.0）**：知识要点是 Android 来源复习项（`android:note:<noteId>`）的唯一来源；默认自动收录进复习队列（首次启用按存量分散，之后新要点次日首次到期并按每日新任务上限顺延）。更新要点会同步更新条目标题/内容并保留 FSRS/历史；删除要点会移除对应复习项并写 `suppressedIds` 防自动重建；可在复习 tab 手动加入/移除/暂停，手动重新加入会重置本次 FSRS。桌面来源条目（`desktop:graph:*`）同步后保留，不来自本地要点库，也不被本地点要删除影响。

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

### 8.1 云端语音输入（DeepSeek ASR，阶段 2）

- **范围**：应用内语音只做「录音 → 上传 DeepSeek 云端转写 → 写入草稿」；不做本地语音识别（不引入 SenseVoice 等本地模型），不自动替代系统输入法。系统键盘自带语音始终可用，两者互不干扰。
- **权限**：`AndroidManifest` 新增 `RECORD_AUDIO`；只在用户点麦克风时用 `rememberLauncherForActivityResult(RequestPermission)` 请求。未授权时显示 `InfoBanner` 并 Snackbar 提示，不静默失败；未配置 ASR Key 时点麦克风直接提示去设置，不请求录音权限。
- **录音**：`AndroidVoiceRecorder` 使用 `AudioRecord`（`MIC`、16 kHz、单声道、PCM16），每次读 3200 字节（100 ms），累积在 `ByteArrayOutputStream` 内存中；**不落盘**。约每 200 ms 通过 `onTick` 回报已录时长；`requestStop()`/`cancel()` 以 `@Volatile` 标志通知循环；`AudioRecord` 在 `finally` 中 `stop/release`，`cancel()` 也会主动 `stop()` 以尽快解除阻塞。到达 120 秒（`MAX_DURATION_MS`）或 8 MiB（`MAX_BYTES`）时自动停止并在 `RecordOutcome.Success.autoStopped=true`；`MIN_DURATION_MS=200ms` 以下视为误触，不上传。
- **WAV**：`WavEncoder` 纯 JVM 实现 44 字节 RIFF/WAVE 头 + PCM16 little-endian 数据（16 kHz、单声道、16 bit）。`inspect`/`validateForUpload` 校验 RIFF/WAVE、`fmt ` chunk、PCM、单声道、16000 Hz、16 bit、`data` 大小与截断、120 秒、8 MiB、空数据/过短；`MAX_PCM_BYTES=3,840,000`（120 秒先于 8 MiB 生效）。编码/校验不写磁盘、不打日志。
- **ASR 客户端**（`DeepSeekAsrClient`）：`POST {base}/v1/tools/asr`（`base` 已以 `/v1` 结尾则不重复），`multipart/form-data` 仅含 `file` 字段（filename=`voice.wav`，`audio/wav`），`Authorization: Bearer <DeepSeek Key>`，`Accept: application/json`。默认 base `https://api.deepseek.com`（可由 `BuildConfig.DEEPSEEK_ASR_BASE_URL` / `local.properties` 覆盖到 mock）；30 秒总超时（connect 10s、read/write 30s、callTimeout 30s），`retryOnConnectionFailure(false)`，**不自动重试**（避免重复扣费）。请求前本地校验：无 Key / WAV 无效 / 超限不发请求。响应解析 `text`（trim），200 内 `error` 对象也视为失败；空文本/非 JSON/无 text 有中文错误。
- **错误映射**：400 请求无效、401 Key 无效/未授权、402 余额不足、403 无权限、404 接口不存在、408 超时、413 文件过大、429 频率/额度、503 服务繁忙、其他 5xx 服务异常、请求超时、网络/DNS/TLS、无法解析、空文本、缺失 Key；保留服务端摘要（≤300 字符，压缩空白），**绝不包含 Key 或音频**；不写日志/不保存音频或 Key。
- **取消**：新增 `network/CallCancellation.kt` 的 `withCancellableCall`：`coroutineScope` 内启动挂起 watcher 子协程（`awaitCancellation` + `finally { call.cancel() }`），主协程取消时**立即** `call.cancel()` 解除阻塞读，修复旧 `invokeOnCompletion` 在阻塞读时无法及时取消的问题。`OpenAiClient`（流式与测试连接）与 `DeepSeekAsrClient` 均改用此机制；流式行为、事件与错误语义不变（OpenAiClientTest 回归通过）。
- **状态机（MainViewModel）**：`VoiceState = Idle | Recording(elapsedMs) | Transcribing`；`voiceToken` 单调递增 + `voiceSessionId` 记录归属，防止重复点击、旧协程回写、切页后继续上传。`startVoiceRecording(sessionId)` 要求已加载、Idle、会话存在、ASR Key 可用；`stopVoiceRecording()` 停止并转识别；`cancelVoiceRecording()` 放弃录音不上传；`cancelVoiceTranscription()` 取消上传；`cancelVoice()` 统一取消并释放；`onCleared()` 释放录音器；`onChatClosed()`、`deleteSession`（同一会话）、`clearAllData`、`startLearning`、`startPractice` 均取消语音。生成中麦克风禁用；语音忙时 `sendMessage`/`submitAnswer`/`retry` 被拒绝并提示「正在处理语音输入，请稍候」。
- **写入草稿、不发送**：识别成功只 `updateSessionInMemory { draft = VoiceText.append(...), updatedAt = clock() }` 并 `persistSessionsAsync()`；不触发生成、不自动重试、不自动发送。`VoiceText.append`：草稿为空直接取识别文本；中文直接拼接；中英/英文单词间、中文后接英文单词时补一个空格；中文标点后不补空格。
- **Key 解析**（`AsrKeys`）：当前 provider 为 DeepSeek 且模型 API Key 非空 → 复用 `apiKey`；否则使用 `deepseekAsrKey`；都为空 → null。`AsrKeys.localVaultKeys(settings)` 生成端到端保险库的 canonical 键映射（provider Key + `DEEPSEEK_API_KEY` ASR 别名；DeepSeek 时模型 Key 优先，其他 provider 的 `DEEPSEEK_API_KEY` 取独立 ASR Key），已用于端到端保险库的保存/恢复/解锁合并。
- **设置与存储**：`ModelSettings` 新增 `deepseekAsrKey`（`normalized()` trim）与 `savedAt`（用户显式保存时间，作为 `android.settings` 的上传门槛与时间戳）；`SettingsStorage` 新增 `deepseek_asr_key`、`saved_at`，prefs 名保留 `qingxue_settings`（与 applicationId `com.mychen.qingxue` 的数据目录配套）。设置页新增「DeepSeek 语音识别（可选）」区块：说明云端、上传、按量计费、复用的规则、不替代系统输入法；独立 Key 密码掩码可切换；保存与外部变更同步草稿均纳入该字段。
- **UI**：`ChatScreen` 输入栏新增麦克风按钮（`ic_mic`，内容描述“语音输入（DeepSeek 云端识别）”）；录音中显示 `录音中 m:ss / 最长 2:00` 与取消/停止按钮（testTag `chat_recording`、`chat_record_cancel`、`chat_record_stop`）；识别中显示「正在识别语音…」与取消（`chat_transcribing`、`chat_transcribe_cancel`）；录音/识别时隐藏输入框与发送；生成中禁用麦克风与题卡作答；权限拒绝提示条 `voice_permission_hint`。`LearnHarnessApp` 将 `voiceState`、`asrKeyAvailable = AsrKeys.resolve(settings) != null` 与回调接入。
- **测试**：`WavEncoderTest`、`DeepSeekAsrClientTest`（MockWebServer：路径/头/multipart 字段/流式与边界大小/超时/错误码/取消/本地预检）、`VoiceViewModelTest`（假录音器 + 假 ASR：草稿写入不发送、失败保留、并发拒绝、取消与清理）、`ChatScreenVoiceTest`（权限请求/拒绝、录音/识别 UI、无 Key 引导、生成中隐藏、题卡禁用、草稿显示不发送）、`SettingsScreenTest`（独立 Key 掩码/显示/保存与说明）。阶段 2 共 287 测试通过；真实 DeepSeek 调用与模拟器/真机麦克风待发布负责人验证。

## 9. 持久化与隐私

- 数据目录：`filesDir/learnharness-data/`，`sessions.json` 与 `notes.json`；写入为 `*.tmp` + `fsync` + 原子 rename，覆盖前把旧主文件备份为 `*.bak`；主文件损坏时尝试从 `.bak` 恢复并修复主文件（恢复过程不覆盖备份）；两份都坏时以空数据启动不崩溃。v1.2.0 新增补充状态 `review/state.json`（items/settings/settingsSavedAt/suppressedIds/sessions/reconcileInitialized，同样原子写 + `.bak`）；复习状态主/备均不可读时写 `review/state.recovery` 标记——有账号时同步层忘掉旧 review 快照并从云端回拉（不推 tombstone），纯本地模式则重新按新卡排期，避免把「读不到」误当「全部删除」。
- 设置存 `SharedPreferences`（`qingxue_settings`，MODE_PRIVATE）：provider、base_url、model、api_key、deepseek_asr_key、saved_at。API Key 以**明文**保存在应用私有沙箱内（未额外加密），不写日志、不上传；通过 `allowBackup=false` + `fullBackupContent`/`dataExtractionRules` 排除系统备份与设备迁移。
- 申请 `INTERNET`、`RECORD_AUDIO`、`POST_NOTIFICATIONS`、`RECEIVE_BOOT_COMPLETED`、`SCHEDULE_EXACT_ALARM` 权限；`usesCleartextTraffic=true` 以支持本地/局域网 http 服务（README 与设置页均提示明文风险）；`RECORD_AUDIO` 仅用于可选的 DeepSeek 云端语音转写，录音只在内存暂存，不落盘、不写日志；`POST_NOTIFICATIONS` 仅用于本地复习提醒（Android 13+ 运行时请求），`RECEIVE_BOOT_COMPLETED`/`SCHEDULE_EXACT_ALARM` 仅用于开机/时间变化后重排提醒与按时的 AlarmManager（未授精确闹钟时回退非精确）；通知与精确闹钟均可拒绝，拒绝只影响系统通知/精确度。`.ics` 通过 `FileProvider` 只读暴露 `cache/review-exports/`，不申请存储权限。无存储、相册、位置等其他权限。
- 无遥测、广告、自动更新或通用数据导入/导出（仅复习计划 `.ics` 快照导出）；账号与云同步为可选功能（自建 Supabase），未登录时全部数据仍只在本机、不创建绑定、不触碰同步元数据（复习提醒为本地 AlarmManager/通知，不联网）。v1.3.0 起新安装默认启用发布者代理的「免费体验」（经发布者 Supabase Edge Function 转发给智谱 GLM，代理不保存正文；首页/设置/隐私说明均告知；超额 429 可改用自带 Key），已有配置不覆盖；**免费体验的请求会离开本机经发布者代理发往上游**。跨端互通为只读云端会话与 v1.2.0 的复习条目/设置（`shared.review_*`），仍不读取桌面原生 `desktop.chat`/`desktop.settings`/`desktop.graph`。
- 账号相关本机存储（均 MODE_PRIVATE + 排除备份）：`qingxue_account`（Keystore 包装的登录会话密文）、`qingxue_sync_meta`（同步元数据：userId、每记录已同步快照、lastSyncedAt、vault 快照）、`qingxue_vault`（云端信封 + Keystore 包装的派生密钥缓存）。token、派生密钥不以明文落盘；密码/同步口令不落盘。
- 清空本地数据：取消生成/语音/测试连接，清空会话/要点文件、`qingxue_settings`（含 API Key）、内存选择状态，清空复习状态（`ReviewStore.clearAll`，含队列/设置/抑制列表/映射/恢复标记）并重排本地提醒，设置恢复默认；同时由 AccountManager 解除本机账号绑定、清除 token、保险库本地信封/缓存、同步元数据与云端会话列表。**不删除云端数据**（重新登录可拉取恢复）。需二次确认。

## 10. 界面与交互

- 底部导航：学习 / 要点 / 复习 / 设置（v1.2.0 新增「复习」）；会话页全屏（隐藏底部导航）。首页/设置/要点/复习使用独立 `TopAppBar`，会话页有进度条（仅学习模式且有计划时）。
- 首页：两行品牌区（第一行 `LearnHarness` 单行粗体不折行，第二行琥珀底 `非官方二创版` 徽标，其下 tagline；品牌区 semantics `contentDescription` 为完整显示名「LearnHarness 非官方二创版」；账号入口固定显示「账号」，不展示可能被截断的长昵称）；配置提示条；学习/练习分段切换；表单校验与错误提示；最近会话卡片（模式徽标、更新时间、标题、进度或练习题目数、生成中指示）；点击继续；菜单与长按均可触发删除确认（提示将同时删除要点）。
- 会话页：思考过程默认折叠（流式思考中自动展开，用户可手动切换）；用户气泡右对齐；AI 消息带“LH”头像；计划/要点提示卡片可点击打开对话框；错误卡片带“重试”；停止后显示“已停止生成”；流式未闭合协议块隐藏并显示“正在整理…”；底部多行输入框 + 发送/停止按钮；输入发送被 `imePadding`/insets 处理。
- 自动滚动：使用 `LazyColumn(reverseLayout = true)`（最新消息在索引 0，天然贴底）；新消息/打开会话/发送/提交答案/键盘弹出时回到底部；流式增长仅在用户处于底部时保持贴底，用户上滑阅读时不打扰。
- 深浅色跟随系统；中文排版正文 16sp/行高 26sp；Edge-to-edge；启动页用 `core-splashscreen`（Android 12+ 系统 SplashScreen，低版本兼容）；自适应图标恢复上游原版 LearnHarness 图标 + 「非官方」角标（图标资源由图标任务更新，最终资源以发布负责人核验为准；旧版“渐变背景 + 打开的书与星芒”为二创版此前自有图标设计，已弃用）。`splash_background` 与图标背景色资源同步改为 `#141414`（浅色/深色主题一致），白色螺旋与琥珀「非官方」角标在深色启动底上对比正常；`window_background` 等主题色未改。
- 设置页：预设下拉、Base URL、模型与建议胶囊、API Key（默认密码掩码，可切换显示/隐藏）、DeepSeek 语音识别（可选，独立 Key，默认掩码；说明云端/上传/计费/复用/不替代输入法）、测试连接与结果卡片、保存校验、「出题与复习」（出题默认/复习默认、权限状态/测试通知；与复习 tab 子页共用组件；导出 `.ics` 仅在复习 tab 的「提醒与出题设置」子页；单点覆盖在任务菜单/「全部知识点」中设置）、「账号与同步」入口（显示未配置/未登录/已登录昵称/过期摘要）、关于（显示名与版本、非官方社区二创声明、上游名称/图标/官方发布归属、上游链接、技术标识说明、AGPL-3.0 全文/第三方声明、隐私说明）、清空本地数据（说明不删除云端数据）。
- 会话输入栏：左侧麦克风按钮（仅用户主动触发）；录音中显示计时与取消/停止，识别中显示「正在识别语音…」与取消；识别成功只追加到输入框草稿，不自动发送。
- 首页「出题设置（本次）」折叠区（学习：摸底/每步检查/难度；练习：按是否选要点显示每知识点题量或总题量 + 难度；草稿用 Saver 跨 tab 保留）；复习 tab：实时时钟、下次提醒/开关、月历（周一开头 6×7）、今日/逾期任务、全部知识点、开始本次复习/自评对话框（四档 + 下次日期 + 预选）、任务菜单（稍后 10 分钟/1 小时、明天、暂停、题量难度、移除）、提醒与出题设置子页。复习会话条按 `openSession` + 复习状态重新计算，作答/自评后实时刷新；通知打开时通过 `reviewOpenRequest` 关闭设置子页/弹窗，确保落在复习根页面。
- 首页品牌区账号入口固定显示「账号」（不展示可能被截断的长昵称）；设置页「账号与同步」入口显示未配置/未登录/已登录昵称/过期摘要；账号页为全屏子页：未配置说明、登录/注册表单（校验、忘记密码弹窗、服务器错误/登录过期提示）、待确认弹窗（合并/切换）、已登录资料（内联编辑昵称）、同步卡（状态/时间/摘要/警告/立即同步/云端会话入口）、保险库卡（未设置/锁定/解锁/不支持 + 内联修改/重设口令确认区）、退出登录确认、隐私与账号隔离说明。云端会话列表/详情为同一子页内的只读子视图（标题、来源、模式、时间；Markdown 正文与要点；无输入框）。**编辑昵称与修改/重设口令采用内联展开而非含输入框的对话框**：避免对话框自动聚焦输入框导致键盘弹出/测试无法 idle，也便于用户在上下文中确认警告；只有忘记密码与退出登录使用纯文本 AlertDialog。
- 关于里的 AGPL 全文从 `res/raw/agpl_3_0.txt` 读取；开源许可弹窗列出运行时与测试组件。

## 11. 构建与发布

- Debug：`app/build/outputs/apk/debug/app-debug.apk`。
- Release：`app/build/outputs/apk/release/app-release.apk`；**MVP 阶段使用本机 debug keystore 签名**（`signingConfig = signingConfigs.getByName("debug")`），以便直接安装验证。**正式发布前必须由发布负责人用独立发布 keystore 重新签名**；仓库不包含任何 keystore、`keystore.properties`、`local.properties` 或 API Key。
- `isMinifyEnabled=false`、`isShrinkResources=false`（未启用 R8；避免序列化/Markwon 反射相关的裁剪问题，后续可开启并补规则）。
- Release 未做 ABI 拆分；APK 内包含 JLaTeXMath 字体资源。
- **v1.2.0（1.2.0 / versionCode 3）**：仓库 `assembleRelease` 仍默认 debug 签名，仅用于本地验证；正式 APK 由发布负责人用既有发布密钥重签并校验（v2+v3），在 Android 16 模拟器上以 v1.1.0 数据覆盖安装验证升级。APK 大小/SHA-256/Release URL 由发布负责人回填 README，本文档不记录构建产物数值。
- 未运行/未作为门槛：Android Lint（配置 `abortOnError=false`，未纳入最终验收）；真机/模拟器端到端、截图、JLaTeXMath 实际渲染、链接跳转由发布负责人在模拟器验证。

## 12. 测试策略与已知限制

- **JVM 单元测试**：协议解析、判分/格式、计划进度、简答反馈推导/恢复、Base URL/预设/校验、提示词/参考要点预算/历史裁剪、原子文件存储与备份恢复、仓库级联删除与要点去重、SSE/非流式/错误/空响应解码、错误映射、/models 解析、MockWebServer 客户端（流式成功、401/429/5xx/404、超时、取消、连接失败、非流式回退、测试连接、无 Key、非法 URL）、ViewModel 全流程（新建/练习/流式/停止/失败重试/作答判分/简答等待反馈/删除/清空/保存设置/测试连接/草稿防抖）。
- **Robolectric Compose UI 测试**（`@Config(sdk = [35])`，因当前 JDK 17 上 Robolectric 对 SDK 36 要求 Java 21；compileSdk/targetSdk 仍为 36）：首页（品牌/空态/配置引导/表单校验/模式切换/要点勾选/会话进度/菜单与长按删除确认）、题卡（单选/多选/简答/判分/锁定/等待点评→已反馈/生成中禁用/无障碍描述/点击选项文字）、设置（预设自动填充、建议模型、可编辑、校验与规范化、显示/隐藏 Key、独立语音 Key、测试连接成功/失败/加载/非法 URL/清空结果、清空数据确认、许可弹窗、关于/隐私文案）、要点库（分组/搜索标题与内容/空态/选择练习/清空选择/删除确认）、会话页（完整消息/计划进度/思考过程折叠/计划与要点弹窗/删除确认/输入发送清空草稿/流式占位与停止/错误重试/停止标记/练习模式不显示计划/另一会话生成中提示/已作答题卡/语音权限与录音识别 UI/无 Key 引导）、`ChatScreenVoiceTest`（`ChatScreenVoiceTest` 7 项）。
- **v1.2.0 新增测试**：FSRS-6 共享向量（41 组、三时区）、ReviewStore/排期/自评/Study/Ui、提醒计划/投递/Alarm 调度/权限、`.ics`/FileProvider、Prompt 配置注入、复习同步（LWW/tombstone/suppressed/settings/损坏恢复）、主 ViewModel 复习/启动竞态、复习 tab/日历/时钟/任务/自评/设置/Home 本次设置/Chat 复习条/通知导航/360dp 等；最终回归 **613 tests / 0 failures / 0 errors / 2 skipped（52 suites）**（2 skipped 为 Windows 宿主 Robolectric FileProvider 路径限制）。真实 1.2.0 的 E2E 结果、3 个测试发现并修复的缺陷（含冷启动误删/tombstone 竞态）见 §14。
- Robolectric 不验证实际绘制（字体、LaTeX 字形、二维码等不存在）、真实软键盘、真实网络与真机性能；这些留给模拟器/真机 E2E。
- **无 Room/Hilt/Navigation**：这是有意的轻量选择，减少依赖与构建风险。
- **阶段 2/3/4 与 v1.2.0 已实现**：可选的 DeepSeek 云端语音输入；可选的账号/云同步（Supabase Auth + profiles + sync_records + push RPC）、跨端只读云端会话、API Key 端到端加密保险库；v1.2.0 出题设置、FSRS-6 复习、提醒、`.ics` 与 `shared.review_item`/`shared.review_settings` 同步。**仍未实现**：文件/图片上传、本地语音识别、知识图谱可视化、插件、通用数据导入/导出（仅 `.ics` 快照导出）、桌面原生集合同步（`desktop.chat`/`desktop.settings`/`desktop.graph` 仍被忽略；桌面复习条目经 `shared.review_*` 同步）、自动更新、提示词自定义、会话标题手动重命名、消息重新生成（仅对失败消息提供重试）。详见 §13、§14 与 `docs/ACCOUNT_SYNC_ANDROID.md`。
- **应用内语音限制**：仅 DeepSeek 云端识别；需 DeepSeek 模型 Key 或独立语音 Key；单次 ≤120 秒、≤8 MiB、30 秒超时、不重试；识别成功只追加草稿不自动发送；不保留音频与历史；模拟器通常无可用麦克风，自动化测试用假录音器 + MockWebServer；真实 DeepSeek 调用待测试 Key；`DEEPSEEK_ASR_BASE_URL` 可在构建期覆盖到本地 mock（`local.properties`，勿提交）。
- **LaTeX 范围**：取决于 JLaTeXMath 支持的 TeX 子集；复杂宏包/环境（如 TikZ、部分 `\begin{...}` 环境）可能无法渲染或显示错误；行内 `$...$` 与独立 `$$...$$` 已启用。若不支持，公式区域会显示为错误占位或原始文本，不影响其他内容。
- **长会话**：历史仅按字符预算裁剪，不做摘要；极端超长单条消息仍会整体保留（最新/保护消息），可能超出上下文限制并触发服务端 400（会显示服务端错误摘要）。
- **页面状态**：离开会话页后思考过程展开状态、对话框状态、题卡未提交草稿不保留（已提交答案保留）；滚动位置不保证恢复。
- **截图**：v1.1.0 的 8 张截图已内置于 `docs/screenshots/` 并在 README 展示（首轮为品牌回退前的显示名构建）；品牌回退后已按「LearnHarness 非官方二创版」重拍并覆盖同名文件。v1.2.0 新增的复习中心、复习会话、自评与通知 4 张实拍已加入 `13-review.png`–`16-reminder.png` 并在 README 展示（提醒设置/权限/ICS 分享界面未单独入图，证据保留在仓库外 `review-feature/evidence/`）。

## 13. 账号、云同步与端到端保险库（阶段 3/4）

> 本节为 v1.1.0 阶段 3/4 的实现与验证记录，保留原貌；v1.2.0 的复习集合扩展、真实账号 D 复验与启动竞态修复见 §14（`shared.review_*` 复用本节描述的同一同步引擎与既有表/RLS/RPC，无需 SQL 迁移）。

实现文件：`account/`（`AccountManager` 状态机与编排、`SupabaseHttp` 原生 REST、`SyncEngine`、`SyncWireModels`/`SyncTime`/`SyncHashing`、`CanonicalConversation`、`TokenStore`/`PrefsSyncMetaStore`、`SupabaseConfig`、`AccountModels`、`AccountDeps`）、`vault/`（`VaultCrypto`、`VaultModels`、`VaultStore`、`SecretCipher`、`VaultManager`、`ApiKeyNames`）、`ui/screens/AccountScreen.kt`、`CloudConversationsScreen.kt`。完整映射见 `docs/ACCOUNT_SYNC_ANDROID.md`。

- **不做的事/边界**：不引入 Supabase SDK（原生 REST + OkHttp）；不读/写桌面原生 `desktop.chat`/`desktop.settings`/`desktop.graph`（v1.2.0 的桌面复习条目经 `shared.review_item` 共享，见 §14）；不提供桌面原生互通或跨端继续作答（复习自评/条目除外）；不使用 service_role；不把任何 Key/token/口令/明文 payload 写日志；新增依赖为零（v1.2.0 同样零新增依赖）。
- **配置**：`SupabaseConfig.fromBuildConfig()` 读取 `BuildConfig.SUPABASE_URL/SUPABASE_ANON_KEY`（env 或 `local.properties`）；缺失时账号状态 `configured=false`，不创建任何网络请求。`AppContainer.accountDeps` 懒加载 Keystore/存储，避免 UI 测试触碰真实 Keystore。
- **账号状态机**：`restoreLocked()`（启动恢复持久化会话；过期先刷新；刷新网络失败不销毁 token、本次不登录并提示；metadata 不一致则保守清除会话）→ `signIn/signUp`（认证 + profile）→ `completeAuthDecisionLocked()`（已绑定同 uid 直接登录 / 绑定其他 uid → SWITCH 待确认 / 未绑定+本地数据 → MERGE 待确认 / 未绑定+空数据 → 自动绑定）→ `enterPendingLocked()`（清持久化 token、`currentSession=null`、不绑定不同步）→ `confirmPendingLocked()`（MERGE：清旧 vault/元数据后绑定；SWITCH：先 `clearLocalState()` 清本机数据+设置，再清元数据/vault/云列表后绑定）→ `enterSignedInLocked()`（持久化 token、prepare vault、置状态、异步触发同步）。`cancelPending` 清 token 并尽力登出；`logout` 清 token/缓存/云列表但保留数据与 metadata.userId；`onLocalDataCleared` 清绑定/token/元数据/vault/云列表但不动云端。所有操作经 `opsMutex` 串行；`allowTokenPersist` 保证待确认/未绑定时刷新后的 token 不落盘。
- **401 与刷新**：`authed {}` 在请求前检查过期（提前 60 秒）主动刷新；收到 401 刷新一次后重试原请求，第二次仍 401 → `expireSessionLocked()`：清 token/vault 缓存/云列表，`sessionExpired=true`，保留本机数据、metadata 与绑定，`_sync` 置 FAILED；重新登录同一账号即可继续上传。刷新遇到网络错误返回可重试失败、不判过期、不销毁 token。
- **同步引擎**已按架构 §8 实现（见 `docs/ACCOUNT_SYNC_ANDROID.md` §4）。两处为提升收敛性/避免无意义回推的**实现细节（不改变 LWW 语义）**：
  1. 同时间戳且内容完全相同（规范化 payload 哈希相等）时采用远端等同于 no-op，直接记已同步（解决「新设备拉回会话后重新生成的 canonical 与云端一致却被判 dirty 而回推」）；
  2. 对 `shared.conversation`，若已采用更新的远端状态（时间戳晚于本地会话）则不回推本地旧 canonical；远端 canonical tombstone 采用后，仅当会话 `updatedAt` 晚于 tombstone 时间才重新生成复活；本地会话较旧时不反复推送已知会被拒的 canonical。
  - settings 远端 tombstone：记录 deleted 快照并忽略；本地 `savedAt` 不晚于 tombstone 时不回推，之后用户显式保存才以保存时间重新写入。
  - 采用远端 session/note/settings 时，快照哈希记录**应用后本机实际 payload** 的哈希（而非远端原始字节），避免远端额外/未知字段导致本轮或下轮反复回推；conversation 不写本机，记录远端 payload 哈希。
  - 远端 session 删除级联删除本机要点（复用 `LearnRepository.deleteSession`），这些要点按各自旧快照推送 tombstone；`android.note` 独立 tombstone 只删除该要点。远端 payload 解析失败/版本过高不标记已同步，下轮重试；错误展示不含记录内容/ID。
  - 本机流式生成期间暂停同步（`syncAllowed = { !generation.isGenerating }`，由 VM 注入）：避免未完成的 STREAMING 会话上传或被远端较新会话覆盖；生成完成/停止/失败后 VM 再次触发同步；生成中手动同步提示稍后再试。删除会话取消生成、清空数据/切换账号不受影响。
  - **跨平台删除边界（真实双端 E2E 回归修复）**：canonical 的本地缺失→tombstone 仅限「本机拥有」= `android:<sessionId>` 且元数据里存在对应 `android.session` 快照；`desktop:*` 与仅远端只读拉取的他机 `android:*` canonical 永远不 tombstone。合并阶段对非本机拥有的 canonical 在本地缺失时不使用 `L.ts=now`（视作无本地状态），保证首次合并/新设备保留远端 canonical 且后续桌面更新可被采用。修复前的新设备首次合并会把所有已采用的 `desktop:*` 快照误当本地删除而推 tombstone（真实 E2E 发现的阻塞 bug）。旧版已误删的 `desktop:*` 需桌面端重新发布或重置，安卓不自动复活（他端权威）。`android.session`/`android.note`/`android.settings`/`account.secrets` 与未知集合经审计不受该逻辑影响（settings/secrets 无 tombstone；session/note 为安卓自有；desktop.* 忽略）。
- **canonical**：`CanonicalConversation.build/read` 纯函数；安卓投影规则见 `docs/ACCOUNT_SYNC_ANDROID.md` §5；单测覆盖未作答题不泄露 answer/reference/explanation（含 multi 与 short 等待/点评前后）、计划/要点、ERROR/STREAMING/reasoning 排除、STOPPED 用 INTERRUPTED、草稿不进入、ISO UTC 时间、桌面未知字段/未知角色/非法条目、`schemaVersion>1` Unsupported。读取桌面 canonical 仅用于只读展示，不写回本机会话。
- **保险库**：`VaultCrypto` 纯 JVM（PBKDF2-HMAC-SHA256 600000、AES-256-GCM、固定 AAD `learnharness-api-keys-v1`、标准 Base64）；`VaultEnvelopeCodec` 区分 Ok/Unsupported（v≠1、alg、kdf、异常 iterations）/Invalid（缺字段、Base64/长度），未知额外字段忽略；`VaultPlaintext` 键排序紧凑 JSON、只接受 string→string、保留未知键。与桌面共享夹具 `app/src/test/resources/account-vault-vectors.json` 及架构 §9.4 向量验证解密与再加密字节一致。
- **保险库生命周期**：`VaultManager` 实现「首次设置不覆盖已有 / 同 salt 新 IV 重写 / 改重设换新 salt + 新 IV / 写前拉最新解密合并未知键 / 同 salt LWW 冲突解密返回行合并后换 IV 最多 3 次尝试 / salt 不同停止写入并清缓存锁定 / 未知版本 UNSUPPORTED 不覆盖 / 错误口令不改数据 / 未解锁不写」。`account.secrets` 由 `VaultManager` 通过同一 `SyncApi`（自动 401 刷新）单独读写，不进入 SyncEngine 的通用拉取合并推送（同步周期内把拉取到的信封交给 `applyRemote` 更新锁定/解锁/不支持状态，不写云端）。
  - `applyRemote`：远端不存在 → 保持当前解锁态或清空为 NONE；远端合法 + 本机缓存 salt/iterations 匹配且可解密 → 解锁并更新信封/元数据；缓存 salt 不同 → 清缓存、锁 LOCKED、`remotePassphraseChanged=true`、不覆盖远端；缓存解密失败 → 清缓存、锁定、提示重新输入；无缓存 → 记录远端信封并锁定（新设备/退出后需口令）。`prepareForAccount` 在登录后、首次同步前按本机信封+缓存恢复；`onSignOut` 只清缓存；`resetForAccount` 清空缓存与信封。
  - 解锁恢复 Key 不改 `savedAt`；本机非空 Key 优先并合并写回；`mergeLocalKeys` 仅在 UNLOCKED 时由「保存设置」触发（未解锁不写，其他集合同步照常）；`onLocalSettingsSaved` 先合并再触发同步。
  - 密钥缓存与 token 都经 Android Keystore AES-GCM 包装（不同 alias）；`PrefsVaultStore`/`KeystoreTokenStore` 损坏/篡改即清除并按未登录/锁定处理，不回退明文；测试用 AES-GCM 内存 cipher 替身（`TestSecretCipher`）、`InMemoryVaultStore`、`InMemorySyncMetaStore`、`InMemoryTokenStore`。
- **错误映射**：Auth 错误中文映射（invalid_credentials / user_already_exists / email_exists / email_not_confirmed / weak_password / email_address_invalid / signup_disabled / over_request_rate_limit / invalid_grant 等）；REST 401→authExpired；403→权限或未初始化 schema；404/405→未初始化；429/5xx/网络→retryable；400/422→同步请求被拒（带服务端摘要）；响应非 JSON→retryable。错误不含 Key/token/口令。自动退避 3 次（3s/6s/12s），手动立即同步重置。
- **已知实现限制/取舍**：无定时轮询（仅登录后、变更去抖、手动、失败退避）；无登录态一键切号（退出→登录→确认）；同步周期内 vault 写回仅由用户操作/保存设置/冲突重试触发，普通周期不自动重写 vault；`api.pullAll` 在 vault 操作时也会拉取全部集合并丢弃非 secrets 行（个人规模可接受，换取复用带刷新逻辑的 SyncApi）；`SyncEngine` 采用快照合并的 O(n) 重建（个人规模可接受）；PBKDF2 600000 在主线程外（AccountManager 的 IO 协程）执行。
- **验证**：`account.*`、`vault.*`、`AccountScreenTest`、`AccountEntryTest`、`AndroidStoresTest` 等新增测试；MockWebServer 内存 Supabase（`FakeSupabaseServer`）验证 Auth/profiles/分页 +00:00/push LWW 与真实 OkHttp 路径；`FakeSyncApi` 验证引擎与保险库。**模拟器冒烟**：Android 16 模拟器（AVD `lh_android`）安装 debug APK 验证首页品牌/账号入口、账号页未配置降级与隐私说明、设置页语音与账号入口（截图存 `F:\Study\qingxue-work\android-v11-smoke\`）。**真实双端 E2E**：lead 在真实 Supabase + Android 16 模拟器 + 桌面端首轮验证发现「安卓首次合并误 tombstone 桌面 canonical」阻塞 bug；已修复并新增 5 个回归测试（`SyncEngineTest` 4 + `AccountManagerTest` 1），共 393 测试；修复后已以新账号 C 复验通过（上传 5 条、采用远端 1 条、删除 0 条、云端会话 2 条、0 tombstone；再次同步与强杀重启均不 tombstone；详见 README 与 `docs/ACCOUNT_SYNC_ANDROID.md` §9）。**品牌回退**：随后撤销此前「轻学 Qingxue」显示名，恢复「LearnHarness 非官方二创版」与上游原版 LearnHarness 图标 + 「非官方」角标；技术身份（applicationId `com.mychen.qingxue`、`qingxue_*` prefs、数据目录、vault 参数、同步集合/ID/协议）均未变，上述验证的技术结论保留有效；品牌回退后 `gradle :app:testDebugUnitTest` 393 测试全部通过；新品牌包已完成构建/签名并在 Android 16 模拟器覆盖安装验证（账号 C 同步、Vault 解锁恢复测试 Key）与 8 张截图重拍，详见 README「发布清单」。**仍未验证**：A/B 切号与隔离、Vault 重设/跨设备 salt 变化、离线/401、真机与深色主题、真实 DeepSeek 语音；详见 `docs/ACCOUNT_SYNC_ANDROID.md` §9 与 README 已知限制。

## 14. 出题设置与 FSRS-6 复习提醒（v1.2.0）

> 功能与契约细节见 [docs/REVIEW_AND_QUIZ.md](REVIEW_AND_QUIZ.md)；实现期 SPEC/QA/证据见工作区 `F:\Study\qingxue-work\review-feature\`。本节记录工程设计取舍、测试发现并修复的真实缺陷与验证边界。

### 14.1 出题配置

- **三层配置**：全局默认 `ReviewSettings.quiz` + 单知识点 `overrides[itemId]` + 本次会话 `StudyOverrides`；解析优先级 本次 > 单点 > 全局（学习只有 本次 > 全局）。会话创建时解析为 `StudyConfig` 冻结进 `Session.study`，旧会话无 `study` 时沿用旧行为；本次覆盖不持久化。
- **提示注入而非硬截断**：静态提示词中的题量默认值改为「可被覆盖」的表述；`PromptAssembler` 在系统提示末尾追加「本次出题配置」（难度语义、摸底/检查题量、逐知识点题量/难度、达标后不再出题），并注入摸底/练习/复习进度。App 不限制模型实际输出题数——与既有「App 不强制教学步骤、只解析协议」的原则一致，也意味着遵循度取决于模型（未用真实模型验证）。
- **题量与题型**：学习按摸底/每步检查；练习按所选要点逐点题量或自由练习总题量；复习一次一个知识点，Android 用 `lh-question` 题卡（practice 会话 + `Session.reviewItemId`），桌面复习为开放题（problem）。首条用户消息与提示词均带目标题量/难度。
- **单点覆盖只作用于练习/复习**，不改变学习摸底/检查；覆盖键只接受 `android:note:*` / `desktop:graph:*`，非法值丢弃（难度丢弃为 null，不覆盖全局；题量越界回退/丢弃）。

### 14.2 FSRS-6 与自评

- **共享核心**：`review/Fsrs.kt` 与桌面 `src/review/fsrs.ts` 同公式、同权重、同 8 位小数取整、同 41 组共享向量（17 组整理 + 24 组确定性扫描，`app/src/test/resources/review-fsrs-vectors.json` 与桌面 `tests/fixtures/review-fsrs-vectors.json` 同一份；测试在 UTC / America/New_York / Asia/Shanghai 重跑）。固定 `retention=0.9, learningSteps=[], relearningSteps=[], dayStart=0`，新卡 Again/Hard/Good/Easy=1/1/2/8 天。
- **整日与本地日历**：`dueDay` 为本地日历日，`due` 为该日本地 00:00；`elapsed_days` 按本地日差。Kotlin 对整数值 Double 用 `JsNumberSerializer` 保持与 JS `JSON.stringify` 相同的整数线格式，避免跨端 payload/hash 漂移。`updatedAt` 每次本地修改单调递增（`max(now, old+1)`），避免同毫秒 LWW 冲突；`review_settings` 的 `settingsSavedAt` 同样单调。
- **自评**：四档 1/2/3/4=忘记/模糊/记得/轻松；按本次 `answers` 预选（无已知错误→记得；有错误且 正确+不可判定 > 错误→模糊，否则→忘记）；`Fsrs.preview` 给出四档下次日期；至少答一题、可改选、同一会话不可重复（history.sessionId 与 mapping.completedAt 双保险）；确认后追加历史（≤50）、清 snooze、更新 dueDay、触发同步/重排并显示下次日期。`questionCount`=已答，`correctCount`=本地可判定正确（简答不自动判分，计入已答不计入正确）。
- **复习来源**：仅 Android 对 `android:note:*` 做来源对账（自动收录/存量分散/新卡次日/每日上限/更新/删除+suppress）；桌面来源 `desktop:graph:*` 同步后保留，Android 不改其来源标题/内容，可复习/自评/暂停/移除；移除写 suppress 并推 tombstone，Android 无桌面来源重新加入入口。手动重新加入（Android 来源）清除 suppress 并新建条目（重置本次 FSRS）。现有 Flashcards 独立、旧数据不迁移。

### 14.3 提醒与 `.ics`

- **每日摘要 + 独立稍后闹钟**：`ReviewReminderPlan` 纯函数计算下次每日触发、摘要候选（到期、未暂停、snooze 已到）、摘要内容（最多 3 个标题、逾期数）与未来 snooze 列表；`ReviewReminderScheduler` 每日一个 alarm + 每个未来 snooze 一个 alarm，`canScheduleExactAlarms()` 决定 `setExactAndAllowWhileIdle` / `setAndAllowWhileIdle`；`ReviewNotificationReceiver` 在触发时重新读盘判断（无任务/未授权不发、不记已发）；`ReviewRescheduleReceiver` 处理 BOOT/TIME_SET/TIMEZONE_CHANGED/MY_PACKAGE_REPLACED；`daily_sent_day` 防当天重复并顺延次日。
- **不补发、不承诺精确**：错过每日触发/关机不补发当天摘要；过期 snooze 在应用打开/刷新时清空而不补发；系统「强制停止」清闹钟、部分厂商省电延迟——均如实写入已知限制。`.ics` 是本地快照（未暂停条目、全天事件、VALARM 按设置、转义/CRLF、UID 稳定），经 `FileProvider`+`ACTION_SEND` 分享，不写系统日历、不做双向同步。
- **通知导航**：`MainActivity` 为 `singleTop`，`onCreate`/`onNewIntent` 消费 `open_review=true` → `requestOpenReview()`；`LearnHarnessApp` 切到复习 tab 并退出会话/账号页，同时自增 `reviewOpenRequest`；`ReviewScreen` 收到后关闭提醒设置子页与弹窗，确保始终落在复习根页面。

### 14.4 复习数据同步

- `shared.review_item` 作为**两端均可写可删**的集合纳入 `ANDROID_COLLECTIONS`/`DELETABLE_ORDER`（`isLocallyOwned` 为 true，`origin` 不限制本端删除）；`shared.review_settings` 为 settings 类（不产生 tombstone、仅 `settingsSavedAt>0` 上传、远端 tombstone 忽略）。复用现有 `sync_records`/RLS/RPC，**无需 SQL 迁移**。
- 采用远端复习条目时原样保存 payload；应用前校验 id/schemaVersion/title/updatedAt；不合法跳过并下轮重试。`review_settings` 采用时规范化并令 `settingsSavedAt=远端时间`；`autoEnroll` 关→开（保存或采用远端）重置 `reconcileInitialized` 由后续 reconcile 按存量入队。
- 采用/删除远端 review 数据后回调刷新 UI、对账与重排提醒；本机 review 变更触发重排与 1.5 秒去抖同步。首次合并/摘要计入复习条目与已保存复习设置；换号/清空清空 ReviewStore 并重排提醒、不删云端。
- **损坏恢复**：`state.json` 与 `.bak` 均不可读 → 只忘掉旧 review 快照并从云端回拉（不推 tombstone）；元数据落盘后才消费 `state.recovery`；恢复前不自动 reconcile 新条目，避免以更新的 `updatedAt` 覆盖远端 FSRS/历史。

### 14.5 测试中发现并修复的真实缺陷（不淡化）

1. **聊天页复习条不刷新**：`LearnHarnessApp` 原按不可观察的 key 缓存 `reviewSessionInfo`/四档预览，作答（`session.answers`）与自评（`ReviewStore` 状态）变化后不重算。修复为 `remember(openSession, review)`；模拟器复测答一题/两题后已答数实时刷新、自评后显示「已完成 · 下次 2026-12-31」。
2. **通知点击未回到复习根页面**：App 停在复习 tab 的提醒设置子页（或进程重建恢复该子页）时，只切 tab 子页仍在。修复：`reviewOpenRequest` 序号 + `ReviewScreen` 响应式关闭设置子页/弹窗；冷/热启动复测通过。
3. **冷启动通知路径误删 Android 来源条目并推 tombstone（严重，真实发生）**：冷启动 `requestOpenReview() → refreshReview()` 在首次本地数据加载完成前用空 notes 对账，将两个 Android 来源条目当作来源已删除移除并推 tombstone（日志实证：`refreshReview notes=2 removed=2` 先于启动 reconcile；云端出现 tombstone）。修复：`refreshReview` 等待 `_loaded` 且受 `repositoryLoaded` 保护；`onReviewAppliedFromSync` 等待 `_loaded`；启动对账仅在 `repositoryLoaded` 时执行。修复后最终冷启动 `--ez open_review true`（从设置子页保存态）回到复习根页面、7 条保留、0 suppressed、云端 7 live / 0 tombstone；连续 3 次 force-stop 冷启动均保留 7 条；`MainViewModelReviewTest` 增加启动竞态回归。该事件**真实发生**，文档按「测试发现并修复」记录（与 v1.1.0 的 canonical 误 tombstone 修复并列，但根因不同：本次是本地加载与通知刷新/对账的时序）。

### 14.6 验证结果与边界

- **自动化**：`gradle :app:testDebugUnitTest :app:assembleDebug` → **BUILD SUCCESSFUL**；**613 tests / 0 failures / 0 errors / 2 skipped（52 suites）**，debug APK 构建成功。2 个 skipped 为 Windows 宿主 Robolectric + androidx FileProvider 的路径/URI 限制（`ReviewFileProviderTest`、`ReviewIcsShareTest`），非生产问题。
- **模拟器 E2E**（Android 16 / 1080×2400；真实 Supabase 账号 D + **本地 OpenAI 兼容 mock 模型，非真实模型**）：出题设置对话框（2 题·自适应）；首条 prompt 含「共 2 题，难度：自适应」；复习条已答数实时刷新；自评预选「记得」；`n_derivative` 1 题 → due 2026-12-31 / reps 1 / questionCount 1 / correctCount 1；`n1` 2 题 → questionCount 2 / correctCount 1（简答不可自动判分）/ due 2026-12-31；自评后「已完成 · 下次 2026-12-31」、按钮消失。
- **真实同步**：登录合并提示列出 2 条知识要点/2 个复习点；云端同时有 `desktop.graph` 6、`android.note` 2、`shared.review_item` 7（桌面 5 + Android 2）、`shared.review_settings` 1；Android 采用桌面提醒时间并改为 11:09；桌面拉取 Android 自评（due 12/31、reps 1）与两条 Android 条目；最终两端 7 live / 0 tombstone。
- **真实通知**：提醒时间 11:09；HOME + `am kill` 进程后到点收到每日通知「该复习了 · 1 个知识点」「· 导数的定义 / 其中 1 个已逾期」；`review_reminder_local.xml` 的 `daily_sent_day=2026-12-29`；下次顺延明天 11:09；点击通知打开 App 并进入复习页。`n2`「导数的定义」点「稍后 10 分钟」→ `snoozeUntil=2026-12-29T04:07:51.583Z`、UI「已稍后至 12:07」、一次性 alarm；**12:07:51 真实收到稍后通知**（id 7326），随后 snooze 清空、`daily_sent_day` 不变。`n1`「极限的 ε-δ 定义」点「明天再提醒」→ `dueDay` 2026-12-28 → 2026-12-30、snooze 清空。稍后 1 小时档未单独等待到点（同一调度路径，单元/注入测试覆盖）。
- **`.ics`**：导出后系统分享面板显示 Sharing 1 file / `review.ics`；缓存文件为 RFC 5545（VEVENT/VALARM、转义、全天事件）；导出时测试数据曾一度只剩 5 条桌面条目，随后恢复为 7 条；不做系统日历双向同步，未验证第三方日历导入。
- **未验证/限制**：未用真实模型验证题量/难度遵循度；只测 Android 16 模拟器、未上实体真机，未验证厂商省电/延迟；未用系统「强制停止」后等待通知（平台清闹钟，重开重排）；开机/时间/时区/应用更新重排仅单元/Robolectric 覆盖，未真实重启或改时区；稍后 1 小时档未单独等到点；无任务不通知/权限拒绝/测试通知应用内行为主要单测覆盖（有任务时的每日通知、10 分钟稍后与权限状态已实测）；真实跨端仅单端先后操作，未验证真实并发 LWW；账号切换/清空对复习状态的清理、桌面来源条目移除仅自动化覆盖；测试账号 D 与历史 A/B/C 等测试数据仍待人工清理（凭据不入库）。
- **版本与发布**：版本 1.2.0 / versionCode 3；正式 APK 已用既有发布密钥重签并通过 v2+v3 校验（9,604,191 字节；SHA-256 `509AD7CB0B44A15172088340C88AA91E3888992AFF3190F5C88EC0C72489F79F`），上传至 [Release v1.2.0](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.2.0)，README 安装节与发布清单已回填；v1.2.0 复习/自评/通知截图已补拍。已用 v1.1.0 发布包→v1.2.0 发布包覆盖安装验证升级安装与启动；未单独构造 v1.1.0 用户数据验证保留。
