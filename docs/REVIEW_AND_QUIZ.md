# 出题设置与 FSRS-6 复习提醒（Android）

> 状态：2027-01-01 · 本文档对应 **`1.9.6-preview`（已发布预发布，2027-01-01；versionCode 16）**。当前 GitHub 预发布 [`v1.9.6-preview`](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.9.6-preview) 与官网均已上架；`releases/latest` 仍为稳定版 `v1.3.0`。**1.9.6 未改出题设置/FSRS-6/复习测试模式**（仅版本号、云图固定 2.5D 与通用标题过滤、题库归档；详见 `docs/PREVIEW_1.9.6.md`）；1.9.5 起新增 **「复习测试模式」**（本机测试加速工具，见 §9；验证见 §8.5）；出题设置、FSRS-6 复习、复习 tab/日历/通知、`.ics` 与跨端同步沿用既有实现，历史验证记录（§8.1–§8.4，v1.2.0 时期）保留。
> 对应仓库：`F:\Study\learnharness-android`。桌面端说明见桌面仓库 `docs/review-and-quiz.md`；两端共享契约与实现期验收记录见工作区 `F:\Study\qingxue-work\review-feature\`（`SPEC.md`、`QA-PLAN.md`、`evidence/`，不在本仓库）。共享测试向量随仓库提供：`app/src/test/resources/review-fsrs-vectors.json`（与桌面 `tests/fixtures/review-fsrs-vectors.json` 同一份）。
> 1.9.6 发布记录（2027-01-01）：见 README「发布清单」v1.9.6-preview 发布清单与 `docs/PREVIEW_1.9.6.md`；1.9.6 未改出题设置/FSRS-6/复习测试模式。
>
> 1.9.5 发布记录（历史，2027-01-01）：用户确认发布；Android 仓库 `main` 已推送至 `f223beb64509a5430512b2f8a5439680e8087611`；GitHub 预发布 [`v1.9.5-preview`](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.9.5-preview)（release id `506277166`，target `f223beb…`，`draft=false` / `prerelease=true` / `make_latest=false`，`published_at=2027-01-01T08:34:44Z`），最终 APK 89,707,221 字节 / SHA-256 `b3db629d…b12b8`；官网已上架（页面远端提交 `b0b1253adce4ea43c11f02e01016d72abb34e40e`，线上浏览器复验 31/31 通过）；`releases/latest` 仍为稳定版 `v1.3.0`（id `502240711`）。

## 1. 功能概览

- **出题可调**：摸底题量、每步检查题量、每知识点题量、自由练习总题量、难度；全局默认 + 单知识点覆盖 + 本次会话临时调整（优先级：本次 > 单点 > 全局）。
- **按知识点多练**：每个知识要点可单独设置练习题量与难度，用于练习与复习。
- **FSRS-6 复习**：Android 本地知识要点（`android:note:<noteId>`）自动进入复习队列（可手动加入/移除/暂停）；FSRS-6 排期；每次复习后四档自评（忘记/模糊/记得/轻松），按作答情况预选、可改、同一会话不可重复评分。
- **日历 + 时钟 + 提醒**：底部「复习」tab，含实时时钟、月历、今日/逾期任务、稍后/暂停、提醒设置；每日一个本地提醒时刻（默认 20:00）发到期摘要；支持 Android 本地通知、后台/进程被杀后提醒；`.ics` 导出分享。
- **跨端同步**：出题默认、复习默认、单点覆盖、复习条目/状态/历史随账号同步（`shared.review_item`、`shared.review_settings`，记录级 LWW）；与桌面版互通；无需 Supabase SQL 迁移。现有 Flashcards 插件保持独立，不并入该队列。
- **题型差异**：Android 复习会话使用 `lh-question` 题卡（单选/多选/简答）；桌面复习为开放题（problem）。两端的题量/难度配置、自评与 FSRS 规则一致。
- **复习测试模式（1.9.5-preview 新增）**：设置主页「出题与复习」下的本机开关（默认关）。打开后复习页顶部出现「测试：全部立即到期」，任务卡与「全部知识点」菜单在确实会改变到期日时出现「立即到期（测试）」。只把到期日改为今天并清除 snooze，不改变稳定度/难度/复习历史；之后评分仍按真实 FSRS 排期。开关仅本机 `qingxue_review_test`、不参与账号同步/备份，清空本机数据/切换账号复位。**仅用于测试加速，不属于正式学习功能**；详见 §9。

## 2. 出题设置

### 2.1 全局默认（设置 → 出题与复习，或复习 tab → 提醒与出题设置 → 出题与复习）

| 设置 | 默认 | 范围 |
| --- | --- | --- |
| 默认难度 | 自适应 | 自适应 / 基础 / 标准 / 挑战 |
| 摸底题量 | 3 | 1–8 |
| 每步检查题量 | 1 | 1–5 |
| 每知识点题量 | 2 | 1–10 |
| 自由练习总题量 | 5 | 1–20 |
| 自动收录新知识点 | 开 | — |
| 每日新任务上限 | 20 | 1–100 |
| 每日提醒 | 开 | 本地时间，默认 20:00 |

- 离线/未登录也可完整使用本地出题设置与复习；登录后与账号同步（`shared.review_settings`，仅本机显式保存过才上传）。
- 设置保存在 `review/state.json` 的 `settings`，`settingsSavedAt` 仅本地；保存后影响之后新创建的会话；已创建会话使用创建时冻结的 `Session.study`。
- 非法/越界值读取时回退默认（不是 clamp）；未知难度字符串在单点覆盖中丢弃为 null（不回退成 adaptive 去覆盖全局难度）。
- 难度语义：自适应=沿用原逻辑（摸底定位、检查按表现调节）；基础=直接回忆/单步理解；标准=理解与应用 1–2 步；挑战=多步应用/迁移、更近的干扰项但仍公平可解。固定难度不因答对自动升档/答错自动降档（提示词规则）。
- 摸底/检查使用全局或本次会话设置；知识点单独覆盖用于练习（所选要点）与复习，不用于学习模式的摸底/每步检查。
- 题量/难度是提示词约束 + 进度提示，App 不硬性截断模型输出；真实模型遵循度未验证（见 §7）。

### 2.2 本次会话与单点覆盖

- **Home → 学习/练习**有「出题设置（本次）」折叠区（切换 tab 与旋转后保留草稿；本次修改不写入全局设置）：
  - 学习：摸底题量、每步检查题量、难度（默认跟随全局，可重置）。
  - 练习：选了知识要点时显示「每知识点题量 + 难度」；未选要点时显示「练习总题量 + 难度」。默认跟随知识点覆盖/全局。
- **复习 tab**：「开始本次复习」对话框可调本次题量（1–10）/难度，默认取该知识点覆盖，其次全局；任务菜单/「全部知识点」可设置该知识点的题量（1–10）/难度（难度可留空跟随全局），即单点覆盖 `ReviewSettings.overrides[itemId]`，随 `shared.review_settings` 同步。
- 覆盖键仅接受 `android:note:<noteId>` / `desktop:graph:<nodeId>`（后缀非空）；字段省略表示未设置；空覆盖整项删除。
- 本次覆盖（`StudyOverrides`）只解析进 `StudyConfig`，不持久化、不参与同步；非法/越界值视为未提供，回退到单点/全局。
- 会话创建时解析出 `StudyConfig` 冻结在 `Session.study`；旧会话无 `study` 时沿用旧行为。
- 复习/练习按选定知识点及覆盖数出题；Home 的本次统一设置优先于单点/全局；学习模式只有「本次 > 全局」两级。

### 2.3 提示词注入

- `PromptAssembler.build` 在系统提示末尾追加「本次出题配置（App 生成；优先级高于其它默认题量/难度规则）」：难度及语义、摸底/每步检查题量、练习/复习目标、逐知识点题量与难度、覆盖优先级、达标后点评总结不再出题；练习/复习还注入已出/目标进度、当前等待作答状态。
- 静态提示词 `Prompts.kt` 中的「摸底 1–3 题 / 默认共 5 题 / 一次一题」改为默认可被本次配置覆盖的表述；保留一次一题、等待作答、反馈纠错等原有方法学。
- `ConversationStart.kt` 首条学习消息按 `probeCount` 生成（不再固定 1–3）；练习/复习首条消息带目标题量/难度（复习消息含知识点标题 + 内容快照 +「本次复习要求」如「共 2 题，难度：自适应」）；旧调用保留默认参数。
- 旧会话没有 `study` 时提示词行为与旧版相同（仅静态文案改为「默认可覆盖」）。学习会话在摸底阶段注入摸底进度，达标后要求总结并不再出题；练习/复习注入已出/目标进度。
- 固定难度与自适应规则同上；用户可以在会话中要求调整（提示词允许），但自评的题量/正确数按实际作答状态统计，不按目标题量伪造。

## 3. 复习队列与 FSRS-6

### 3.1 来源与收录

- **Android 来源**：知识要点库全部 `NotePoint`；标题=`title`，内容=`content`，来源 id=`note.id`；复习项 id=`android:note:<noteId>`，`origin="android"`。`reconcile` 只处理 Android 自己的来源（`android:note:*`）。
- 默认自动收录；首次启用/重新开启（autoEnroll 关→开）时把现有要点按存量在 `max(7, ceil(N/每日新任务上限))` 天的窗口内分散排期（每日不超过上限与窗口内日均摊量；例如默认上限 20、N=2 时两条例排到不同天）；之后新学知识要点次日首次到期，按每日新任务上限顺延。自动收录开启时，新安装/空库首次 reconcile 即使没有来源也会完成初始化，之后新要点走「新卡」排期而不是存量分摊。
- 可在复习 tab 暂停/恢复（保留 FSRS/历史/snooze，暂停项不进入到期、提醒、统计与 `.ics`）、移除、在「全部知识点」手动加入未入队来源。移除写 `suppressedIds`，自动收录不会重建；手动加入会清除 suppress 并新建条目（新 FSRS、重新排期；暂停/已存在项恢复原状态）。自动收录关闭时手动加入仍可用。
- 笔记更新时同步更新条目标题/内容/来源标题，保留 FSRS/历史/暂停/snooze；笔记删除（含来源会话删除）时移除复习项并抑制自动重建。notes 变化、复习页刷新/通知冷启动与同步采用后会触发对账（并等待本地首次加载完成，见 §8.3）。
- **桌面来源**：`desktop:graph:<nodeId>`（`origin="desktop"`）随 `shared.review_item` 同步到 Android 后保留。Android 不修改桌面来源的标题/内容，也不对 `desktop:graph:*` 做来源对账；桌面来源条目可在 Android 开始复习、自评、暂停/稍后/移除，其 FSRS/历史等变更按记录级 LWW 回写。Android 没有重新加入桌面来源的入口（桌面来源由其本端管理）；移除桌面条目会写 `suppressedIds` 并推 tombstone。
- 现有 Flashcards 插件保持独立，不纳入此队列；旧会话/旧数据不迁移（旧会话仍按原提示词行为，无 `study`、无复习条）。

### 3.2 FSRS-6 排期

- 与桌面共用同一套 FSRS-6 公式、权重、8 位小数取整与向量（`review/Fsrs.kt` 对应桌面 `src/review/fsrs.ts`；fixtures 同一份，共 41 组：17 组整理场景 + 24 组确定性扫描；测试在 UTC / America/New_York / Asia/Shanghai 三时区重跑）；固定 `retention=0.9, learningSteps=[], relearningSteps=[], dayStart=0`，按整日排期：新卡 Again/Hard/Good/Easy = 1/1/2/8 天（共享向量覆盖）。
- `FsrsCard {due, stability, difficulty, elapsed_days, scheduled_days, reps, lapses, learning_steps, state, last_review, dueDay}`；`dueDay` 本地日历日；`due` 为该日本地 00:00 epoch ms。Kotlin 对整数值 Double 使用与 JS 相同的整数线格式（`JsNumberSerializer`），保证两端 payload/hash 兼容。
- 自评：四档（忘记=1/模糊=2/记得=3/轻松=4）；对话框内用 `Fsrs.preview` 显示各档下次日期，并按本次作答预选：无已知错误（有可判定正确或不可判定）→ 记得；有可判定错误且「可判定正确 + 不可判定」多于错误 → 模糊，否则 → 忘记。至少答一题；可改选；同一会话不可重复评分。
- 确认后更新条目 `fsrs`、追加历史（最多 50 条，旧→新）、清空 `snoozeUntil`、更新 `dueDay`、以 `max(now, old+1)` 单调递增 `updatedAt`，触发同步与提醒重排，并显示下次日期。
- 历史在 `ReviewItem.history`，`questionCount` = 本次已作答题数，`correctCount` = 可判定答对数（仅单选/多选本地判分正确的题；简答题本地不自动判分，`correct` 为 null，计入已答但不计入正确——`ReviewSelfAssessment` 仅在收到 AI 最终点评且记录带明确对错信号时才计可判定，当前 Android 不写入该信号）。至少答一题后才可评；`correctCount` 不超过已答数与可判定正确数。
- 复习会话映射（`sessions`：sessionId → itemId/targetCount/difficulty/completedAt）仅本地，不参与同步；评分写入 `completedAt`。

### 3.3 复习会话

- 复用 practice 模式与 `lh-question` 题卡（单选/多选/简答），一次一个知识点；从复习 tab 开始后进入现有 Chat 会话页。标题为「复习：<知识点标题>」；`Session.study.kind="review"`、`Session.reviewItemId=<itemId>`，并记录本地会话映射；要求已加载、未在生成、已配置模型；每次开始新建会话。
- 初始用户消息含知识点标题 + 内容快照 + 目标题量/难度与出题要求；Android 来源且对应要点仍存在时 `referenceNoteIds` 注入该要点；桌面来源只用条目内容快照。会话为 practice（无法进入计划/要点协议），不写 `lh-plan`/`lh-notes`。
- 会话内复习条显示知识点标题、已答/目标题量、难度、「完成并自评」；作答或自评后实时刷新（实现上以 `openSession` + 复习状态 `review` 为 key 计算，见 §8.3）。自评对话框确认后更新并显示「已完成 · 下次 YYYY-MM-DD」，按钮消失；未作答至少一题时提示先作答；不改变原有题卡作答、生成、返回/停止逻辑。
- 会话的目标题量/难度由 `StudyConfig` 控制，提示词/进度注入引导达标后停止；用户可提前完成并自评（至少答一题）。同一会话不可重复评分（按 history 中 sessionId 与 mapping.completedAt 双重判断）。
- 桌面复习为开放题（problem），不是 `lh-question` 题卡；两端仅题型不同，题量/难度/自评/FSRS 规则一致。

## 4. 复习 tab、日历、时钟与通知

### 4.1 复习 tab

- 底部导航新增「复习」（学习 / 要点 / 复习 / 设置）；通知点击会切到复习 tab 并关闭会话页/账号页/提醒设置子页/弹窗。
- 顶部：当前时钟（每秒更新）、下次提醒、提醒开关与提醒设置入口、今日待复习/已逾期/今日已复习数量。
- 月历：周一开头、固定 6×7；上月/下月/今天；每天显示计划到期数与完成标记；今天也显示逾期；选中日期查看任务。今天列表含全部逾期。
- 任务：开始复习；更多菜单（稍后 10 分钟/1 小时、明天再提醒、暂停/恢复、题量难度、移除）；会话内另有「完成并自评」。被 snooze 的到期任务仍显示为到期并加「已稍后」提示。
- 「全部知识点」：队列中的条目（含同步来的桌面来源）与未入队 Android 来源（可加入）；显示暂停/覆盖状态、未入队/曾手动移除状态。
- 「提醒与出题设置」子页（与设置 tab 的「出题与复习」共用组件）：出题默认、复习默认、自动收录、每日上限、提醒开关/时间、通知权限/精确闹钟状态、测试通知、导出 `.ics`。单点覆盖在任务菜单/「全部知识点」的「题量/难度」对话框中设置。

### 4.2 本地通知与后台

- 每日一个本地时间（默认 20:00，HH:mm）摘要；只有存在到期且未暂停、且不在 snooze 窗口的条目才发送；**无任务不通知**（也不记「今天已发」）。摘要标题「该复习了 · N 个知识点」，正文最多列 3 个标题（超过则「等 N 个」），逾期时附「其中 M 个已逾期」。逾期条目次日继续进入摘要与今日列表。
- 「稍后 10 分钟 / 1 小时」写 `snoozeUntil`（ISO UTC），用一次性 AlarmManager 闹钟在到点发送该条摘要并清空 snooze；snooze 期间不进入每日摘要。同一 item 多次稍后取最新值。已过期的 snooze 在应用打开/刷新时清空，不做补发（应用内仍可见到期任务）。「明天再提醒」仅对已到期未暂停条目生效：把 `dueDay` 改成明天、`due` 改为明天本地 00:00，清 snooze，不另发一次性通知，不改 FSRS 记忆参数/历史。
- 调度：每日闹钟 + 每个未来 snooze 的单独闹钟；`canScheduleExactAlarms()` 为真时 `setExactAndAllowWhileIdle`，否则 `setAndAllowWhileIdle`（可能被系统延迟）。`BOOT_COMPLETED`、时间/时区变化、应用更新（`MY_PACKAGE_REPLACED`）后重排；重排 Receiver 只读本地 review 状态，不依赖 UI 存活。`POST_NOTIFICATIONS`、`RECEIVE_BOOT_COMPLETED`、`SCHEDULE_EXACT_ALARM` 权限已声明；通知渠道 `review_reminders`（中文名「复习提醒」）；单色小图标 `ic_stat_review`。
- 通知点击：PendingIntent 打开 `MainActivity`（`singleTop`，`FLAG_ACTIVITY_SINGLE_TOP|CLEAR_TOP`）并带 `open_review=true`；`onCreate`/`onNewIntent` 消费 extra → `requestOpenReview()` → 切到复习 tab；新增 `reviewOpenRequest` 序号，复习页收到后关闭提醒设置子页与弹窗，确保冷/热启动都落在复习根页面。
- Android 13+ 首次需要运行时通知权限；拒绝则系统通知不发送，但复习/日历/自评/导出仍正常。可在复习/设置页查看权限状态并跳转系统设置；精确闹钟权限同样有引导；可发送测试通知（无权限时先请求/引导）。**系统「强制停止」会清除 AlarmManager 闹钟**，重新打开应用后会重排；部分厂商省电策略可能延迟通知——这些是系统限制，应用不承诺分钟级精确。
- 设备本地标记（`review_reminder_local` 的 `daily_sent_day`、`scheduled_snooze_ids`、通知/精确闹钟权限状态）不同步；每日触发后按 `daily_sent_day` 顺延到次日，避免同一天重复提醒。完全关机/错过每日闹钟的当天摘要不会补发（应用内仍可见到期任务；下次触发为次日），这是 Android 平台限制。
- 应用被 HOME 后 `am kill`（进程被杀、非系统强制停止）时已实测到点仍收到通知（见 §8.2）；更严格的厂商/系统杀进程与省电策略未验证。

### 4.3 `.ics` 导出

- 复习/设置页「导出 `.ics`」生成 RFC 5545 快照：导出全部未暂停条目（含已到期/逾期/未来，按到期日）；全天事件 `DTSTART;VALUE=DATE`/`DTEND;VALUE=DATE`（dueDay+1）、`UID:<itemId>@learnharness`、`SUMMARY:复习：<title>`、`DESCRIPTION` 转义文本、`VALARM` 按提醒时刻（`reminderEnabled=false` 时不写）；CRLF 行结束。
- 写入 app cache `review-exports/review.ics`，经 `FileProvider`（authority `com.mychen.qingxue.fileprovider`，`res/xml/review_file_paths.xml` 仅暴露 `cache/review-exports/`）以 `ACTION_SEND` + `text/calendar` + 读权限分享；由系统分享面板决定去向。不直接写系统日历，不做系统日历双向同步；计划变化后需重新导出。
- 导出是本地文件操作，不上传内容到本应用服务器；若通过其他 App 分享则由所选 App 处理。`.ics` 内容与当前复习数据一致（快照）。已验证分享面板与文件内容，未验证第三方日历 App 实际导入（见 §7）。

### 4.4 数据与本地存储

- `filesDir/learnharness-data/review/state.json`：`items`、`settings`、`settingsSavedAt`、`suppressedIds`、`sessions`、`reconcileInitialized`、`version`；原子写（临时文件 + fsync + rename），旧版保留 `.bak`；主文件损坏回退 `.bak` 并恢复主文件；主/备均不可读时进入「损坏恢复」：空状态 + `state.recovery` 边车标记，不把空状态当成本地全部删除；有账号时同步层先忘掉旧 review 快照（只忘 `shared.review_item`/`shared.review_settings`，不推 tombstone）并从云端拉取回填，元数据落盘后才消费标记；恢复前 reconcile 不自动新建条目（避免以更新的 `updatedAt` 覆盖远端 FSRS/历史）。纯本地模式（无账号）直接消费标记并重新按新卡排期补建。文件不含 API Key。
- 提醒本地标记 `SharedPreferences: review_reminder_local`：`daily_sent_day`（YYYY-MM-DD）、`scheduled_snooze_ids`；仅本机、不参与同步/备份。`ReviewStore` 通过 `ReviewStore.shared` 在 ViewModel、同步引擎与通知 Receiver 间共享同一实例；通知 Receiver 直接读盘，不依赖 UI 存活。
- 复习测试模式开关 `SharedPreferences: qingxue_review_test`（`MODE_PRIVATE`，键 `enabled`，默认 `false`；1.9.5 新增）：仅本机，不进入 `review/state.json`、`qingxue_settings`、`review_reminder_local`、账号同步或 API Key 保险库，重启保留。清空本机数据 / 切换账号时复位为关（`MainViewModel.clearAllData` / `clearLocalStateForAccountSwitch`）；退出登录不重置该本机开关。打开/关闭开关本身只影响测试入口的显示与可用性，不改变任何复习数据；执行「立即到期」后的条目变更才写入 `state.json`（见 §9.3）。
- 删除会话会级联删除其知识要点；复习条目的来源缺失对账会同步移除/抑制（仅 Android 来源）；桌面来源条目不受 Android 来源对账影响，但会被远端 tombstone 或手动移除删除。
- 清空本地数据/切换账号会清除复习状态、抑制列表、会话映射、`state.recovery` 并重排本地提醒（不删云端）；首次登录合并提示包含复习条目/已保存的复习设置；新设备登录会拉取云端复习队列。退出登录保留本机复习数据与绑定。

## 5. 账号同步

- 集合：`shared.review_item`（record_id = `android:note:<noteId>` / `desktop:graph:<nodeId>`）与 `shared.review_settings`（record_id=`settings`）；复用既有 `sync_records`/RLS/`push_sync_records`，**无需 Supabase SQL 迁移**。同步内容：复习条目（含 FSRS/到期/历史/暂停/snooze）、出题/复习默认与单点覆盖。
- 共享契约（SPEC §2）：ReviewItem 完整字段、null 显式写（`explicitNulls=true`）；ReviewSettings 的 `overrides` 省略未设置字段（`explicitNulls=false`）；`updatedAt` / `settingsSavedAt` 为 `client_updated_at` 且本机写入单调（`max(now, old+1)`）；settings 只有本机显式保存过（`settingsSavedAt>0`）才推送；升级到未知/更高 `schemaVersion` 的远端条目不覆盖本地、下轮重试；payload 无法解析/缺字段/标题为空/updatedAt 无效/条目 id 与记录不一致 → 跳过、不改本机、不标同步、下轮重试。
- **`shared.review_item`**：两端均可写可删（`isLocallyOwned=true`）。本地删除（含来源缺失对账、桌面来源手动移除）→ 删除条目 + 写 `suppressedIds` + 推 tombstone；推送成功保留 deleted 快照（新设备空数据不复活）；采用远端 tombstone → 删除本机条目 + 记 `suppressedIds` + 删除映射并更新快照；本地缺失、元数据有非删除快照 → 推 tombstone；本地缺失、从未同步过 → 不推；远端条目的 `origin` 不做本端限制（桌面来源可被 Android 删除，反之亦然）。
- **`shared.review_settings`**：settings 类；仅 `settingsSavedAt>0` 上传；不产生 tombstone；远端 tombstone 记录 deleted 快照并忽略（不删本机、不自动回推；之后显式保存且 savedAt 晚于 tombstone 才以新写入复活）；本地缺失不推 tombstone。采用远端设置时规范化、`settingsSavedAt` 取远端时间；`autoEnroll` 关→开（无论本机保存还是采用远端）重置 `reconcileInitialized`，由后续 reconcile 按存量重新入队。
- 采用远端 review 数据后 `reviewChanged` 回调触发：刷新 `review` StateFlow、reconcile（Android 来源）并重排提醒；本地 review 变更（保存设置/覆盖、增删、暂停、稍后、评分、来源对账、提醒清空 snooze）触发提醒重排与账号同步去抖（约 1.5 秒）；登录后、手动、生成完成等既有触发不变。同步摘要中的上传/采用/删除计数包含 review 记录；首次登录合并提示/本地摘要包含复习条目（如「N 个复习知识点」）与已保存的复习设置；换号/清空清理复习数据，避免串号。
- 错误展示沿用现有：网络/401/5xx 重试或过期处理；review 记录无法应用时在同步摘要 warnings 中给出（不含记录内容/ID）。
- 不实时推送；多设备并发编辑同一知识点为**记录级 LWW**（后同步者胜出）；历史随条目同步；两端同时离线修改同一记录未做真实并发验收（见 §7）。跨端删除记录（tombstone）与 canonical 的「只读保留」边界不同：canonical 桌面来源永不因本地缺失被 Android tombstone；review 条目两端均可删，Android 手动移除桌面来源条目会推 tombstone。
- **复习测试模式开关不参与同步**（仅本机 `qingxue_review_test`；1.9.5 新增）。但执行「立即到期」会修改本机条目的 `fsrs.due`/`dueDay`/`snoozeUntil`/`updatedAt`，这些属于既有 `shared.review_item` 记录，会经既有同步去抖上传并可能改变另一端的到期日——这是既有条目同步语义，不新增同步集合；未登录/离线时只影响本机。详见 §9.3。

## 6. 关键代码位置

| 区域 | 文件 |
| --- | --- |
| FSRS-6 | `review/Fsrs.kt`, `review/FsrsTest.kt`, `app/src/test/resources/review-fsrs-vectors.json` |
| 数据模型/存储/排期/对账 | `review/{ReviewModels,ReviewStore,ReviewQueuePlanner,ReviewTime,ReviewStudy,ReviewSelfAssessment,ReviewUi}.kt`；`ReviewStoreTest`, `ReviewQueuePlannerTest`, `ReviewStudyTest`, `ReviewSelfAssessmentTest`, `ReviewUiTest` |
| 提示注入 | `domain/prompt/{PromptAssembler,Prompts}.kt`, `domain/ConversationStart.kt`, `domain/Titles.kt`, `data/model/Models.kt`, `ui/MainViewModel.kt`；`PromptStudyConfigTest`, `PromptAssemblerTest`（既有，扩展） |
| 通知/调度 | `review/{ReviewReminderPlan,ReviewReminderScheduler,ReviewReminderReceivers,ReviewNotifications}.kt`, `AndroidManifest.xml`, `res/drawable/ic_stat_review.xml`；`ReviewReminderPlanTest`, `ReviewReminderDeliveryTest`, `ReviewReminderAndroidTest` |
| ICS | `review/ReviewIcs.kt`, `ui/components/ReviewIcsShare.kt`, `res/xml/review_file_paths.xml`, Manifest FileProvider；`ReviewIcsTest`, `ReviewIcsShareTest`, `ReviewFileProviderTest` |
| 同步 | `account/{SyncEngine,SyncWireModels,AccountManager,AccountModels}.kt`, `AppContainer.kt`；`SyncEngineReviewTest`, `AccountManagerReviewTest`, `SupabaseHttpTest`（扩展） |
| ViewModel/导航 | `ui/MainViewModel.kt`, `ui/LearnHarnessApp.kt`, `MainActivity.kt`；`MainViewModelReviewTest`, `ReviewNavigationTest` |
| UI | `ui/screens/{ReviewScreen,HomeScreen,ChatScreen,SettingsScreen}.kt`, `ui/components/{Review*,QuizOverridesSection}.kt`；`ReviewScreenTest`, `ChatReviewBarTest`, `HomeReviewOverridesTest`, `SettingsReviewSectionTest`, `ReviewSupportTest` |
| 复习测试模式（1.9.5 新增） | `data/store/ReviewTestModeStore.kt`、`review/ReviewStore.kt`（`forceDue`/`forceAllDue`/`forceDueItem`）、`ui/MainViewModel.kt`（`reviewTestMode`、`setReviewTestMode`、`forceAllReviewsDue`、`forceReviewDue`）、`ui/screens/{SettingsScreen,ReviewScreen}.kt`、`ui/LearnHarnessApp.kt`、`AppContainer.kt`；`ReviewTestModeStoreTest`, `ReviewStoreForceDueTest`, `ReviewTestModeViewModelTest`, `ReviewTestModeScreenTest`, `SettingsReviewTestModeTest` |
| 许可 | `app/src/main/assets/licenses/FSRS-LICENSE.txt`, `docs/THIRD_PARTY_LICENSES.md` |

> 注：测试文件名以 `app/src/test/java/com/mychen/learnharness/` 下实际文件为准；本节列的是本次新增/扩展的主要文件。

## 7. 已知边界

- **真实模型未验证**：题量/难度是提示词约束 + 进度提示 + 用户可提前完成；并非每次自动截断模型输出，模型可能不严格遵循。本轮 Android E2E 使用**本地 OpenAI 兼容 mock 模型（非真实模型）**，只证明请求注入、协议与 UI/流程；真实模型的题量/难度遵循度需在真实模型服务上抽样验证。
- **仅模拟器**：只测了 Android 16 模拟器（1080×2400），未上实体真机；未验证厂商省电/后台限制与真实延迟。
- **提醒验证边界**：应用「关闭」用 HOME + `am kill` 模拟（进程被杀、AlarmManager 保留）；**未用系统「强制停止」后等待通知**（平台会清闹钟，重开应用会重排）。开机/时间变化/时区变化/应用更新后的重排只有单元测试/Robolectric 覆盖，未真实重启或改时区。**「稍后 10 分钟」已通过 UI 实测真实到点送达并清空 snooze**；「稍后 1 小时」与 10 分钟走同一调度路径，由单元/注入测试覆盖，本轮未单独等待到点；「明天再提醒」已通过 UI 实测（`dueDay` 2026-12-28 → 2026-12-30、snooze 清空），不另发一次性通知由实现/单测覆盖。无任务不发通知、通知权限拒绝、测试通知的应用内行为主要为单元测试覆盖；有任务时的每日通知、10 分钟稍后通知与权限状态显示已实测。完全关机/错过每日闹钟的当天摘要不补发；过期 snooze 应用打开时清空、不补发。通知是否准时受系统/厂商策略影响，不承诺分钟级精确。
- **跨端同步验证边界**：真实跨端（真实 Supabase + Android 16 模拟器 + 桌面端）在账号 D 上完成登录合并与单端先后操作；**未验证真实跨端并发 LWW**（记录级 LWW 的并发以自动化覆盖）。账号切换/清空对复习状态的清理、桌面来源条目移除、真实并发编辑、离线/401 在复习场景下的表现未做真实环境走查。测试中发现并修复了冷启动通知路径误删/tombstone 竞态（见 §8.3），该竞态确实发生过；修复后最终冷启动 `--ez open_review true`（从设置子页保存态）实测回到复习根页面、7 条保留、0 suppressed、云端 7 live / 0 tombstone。测试账号 D 与历史 A/B/C 等测试数据仍待人工清理；凭据不写入仓库。
- **来源边界**：首次存量分散/每日上限受当前设置影响；已同步条目不在本机重复入队。来源删除与手动移除都会抑制自动重建；手动重新加入会重置本次 FSRS 并按新任务排期。Android 无桌面来源的「重新加入」入口。跨时区时 `dueDay` 以排期设备生成的本机日历日为准，另一端可能显示不同日期。
- **`.ics` 边界**：仅快照（未暂停条目），不做系统日历双向同步；数据变化后需重新导出；已验证生成/分享与缓存文件内容，未验证第三方日历 App 实际导入效果；`VALARM` 提醒时间按导出时的设置写入。
- **题型/旧数据**：Android 复习用 `lh-question` 题卡，桌面复习为开放题（problem）；新/旧 Flashcards 插件保持独立；旧会话没有 `study` 时按旧提示行为。
- **复习测试模式（1.9.5-preview）**：仅为本机测试加速工具，不属于正式学习功能；会改动到期日（`fsrs.due`/`dueDay`）并清除 snooze，使知识点提前进入「今日待复习/逾期」与提醒（这是设计目的）；不改变稳定度/难度/FSRS 记忆字段/复习历史/掌握度，之后评分仍按真实 FSRS 重新排期。开关仅本机、不参与同步/备份，清空数据/换号复位；但执行「立即到期」后的条目变更会随既有 `shared.review_item` 同步到另一端并触发提醒重排。验收仅在 Android 16 模拟器 `lh_fresh`（最终签名 APK，非实体真机）完成「测试：全部立即到期」与结果文案；逐条菜单「立即到期（测试）」由单测覆盖、未在模拟器逐项点击。`forceAllDue` 返回 0 时无法区分「没有需要修改的条目」与「唯一一次写入失败」（`forceDue` 写失败返回 `false`）；`forceDue` 对已到期且无 snooze 的条目返回 `true` 但不变更数据（幂等、不 bump `updatedAt`）。该测试开关为 1.9.5 Android 端新增；桌面端不在本次范围。
- **发布签名**：仓库 `assembleRelease` 默认 debug 签名（仅本地验证）；正式 1.2.0 APK 由发布负责人用既有发布密钥重签并校验；APK 大小/SHA-256/下载 URL 由发布负责人回填（1.2.0 历史口径；1.9.5-preview 的最终 APK 见 §8.5 与发布记录）。

## 8. 验证与修复记录

### 8.1 自动化（2026-12-29，lead/根代理最终回归）

- `gradle :app:testDebugUnitTest :app:assembleDebug` → **BUILD SUCCESSFUL**；**613 tests / 0 failures / 0 errors / 2 skipped（52 suites）**；debug APK 构建成功。
- 2 个 skipped 均为 Windows 宿主上 Robolectric + androidx FileProvider 的路径/URI 限制（`ReviewFileProviderTest` 的 URI 解析用例与 `ReviewIcsShareTest` 的分享成功用例；非生产缺陷；真机/Linux 正常，且本轮已在模拟器实测 `.ics` 分享）。
- 覆盖概览：FSRS-6 共享向量 41 组（三时区重跑）与新卡 1/1/2/8 天、跨月/跨年/闰年、本地日历日；ReviewStore 排期/自动收录/来源更新/移除/抑制/暂停/snooze/明天/四档自评/重复评分/历史/覆盖/损坏恢复/清空；PromptAssembler「本次出题配置」与旧会话兼容；SyncEngine/AccountManager 的 review 集合 LWW/tombstone/suppressed/settings/合并提示/换号/清空；提醒计划与 AlarmManager 精确/非精确回退/权限/Receiver/通知导航/FileProvider；Compose UI（复习 tab、日历、时钟、任务、自评、Home 本次设置、设置页、Chat 复习条、360dp）与启动通知竞态回归。

### 8.2 模拟器与真实同步（lead/根代理执行）

- 环境：Android 16 模拟器（1080×2400）、真实 Supabase 测试账号 D、本地 OpenAI 兼容 mock 模型（**非真实模型**）。
- 本地功能：本地要点自动收录（分散到期）；全局/会话出题设置对话框（2 题·自适应）；真实会话首条 prompt 带「共 2 题，难度：自适应」；答一题/两题后复习条已答数实时刷新；自评预选「记得」；`n_derivative` 1 题 → due 2026-12-31 / reps 1 / history questionCount 1 / correctCount 1；`n1` 2 题 → questionCount 2 / correctCount 1（简答题不可自动判分）/ due 2026-12-31；自评后聊天页实时显示「已完成 · 下次 2026-12-31」、按钮消失。
- 跨端真实同步：登录合并列出 2 条知识要点/2 个复习点；云端同时存在 `desktop.graph` 6、`android.note` 2、`shared.review_item` 7（桌面 5 + Android 2）、`shared.review_settings` 1；Android 采用桌面提醒时间并改为 11:09；桌面拉取到 Android 自评（due 12/31、reps 1）和 Android 两条条目；测试后两端最终 7 条 live、0 tombstone。
- 真实通知：在 UI 将提醒时间设为 11:09，权限显示通知已开启/精确闹钟已允许；HOME 后 `am kill` 杀进程（pid 为空、AlarmManager 保留），到点收到每日通知，标题「该复习了 · 1 个知识点」、正文「· 导数的定义 / 其中 1 个已逾期」；`review_reminder_local.xml` 的 `daily_sent_day=2026-12-29`；下次闹钟顺延到明天 11:09；点击通知打开 App。冷/热通知从提醒设置子页均回到复习根页面（修复后验证）。
- 稍后 10 分钟（真实 UI 实测）：给 `n2`「导数的定义」点「更多操作 → 稍后 10 分钟」，`state.json` 写入 `snoozeUntil=2026-12-29T04:07:51.583Z`（本地 12:07:51），UI 显示「已稍后至 12:07」，AlarmManager 出现对应一次性 alarm；到 12:07:51 实际收到稍后通知（notification id=7326，标题「该复习了 · 1 个知识点」，正文「· 导数的定义 / 其中 1 个已逾期」），随后 `snoozeUntil` 被清空，`daily_sent_day` 仍为 2026-12-29。证据见工作区 `evidence/android-snooze-notification.png`、`android-snooze-10min.mjs`、`android-snoozed-task.png`。
- 明天再提醒（真实 UI 实测）：给 `n1`「极限的 ε-δ 定义」点「明天再提醒」，`state.json` 的 `dueDay` 从 2026-12-28 变为 2026-12-30、`snoozeUntil` 清空；未另发一次性通知。稍后 1 小时档未单独等待真实到点（与 10 分钟同一调度路径，由单元/注入测试覆盖）。
- `.ics`：点击右上角导出，系统分享面板显示 Sharing 1 file / `review.ics`；读取 `cache/review-exports/review.ics` 为 RFC 5545，含 `VEVENT`/`VALARM`、转义、全天事件；导出时因测试数据一度只剩 5 条桌面条目，随后恢复为 7 条。未写系统日历双向同步。

### 8.3 测试中发现并修复的缺陷（真实记录）

1. **自评/作答后聊天页复习条不刷新**：`reviewSessionInfo` 原先以不可观察的 key 计算并被缓存，作答更新 `session.answers` 或自评写入 ReviewStore 后，已答数/完成态不更新。修复：`LearnHarnessApp` 以 `openSession` + 收集到的 `review` 状态为 key 重新计算复习条信息与四档预览。模拟器复测：答一题/两题后已答数实时刷新；自评后显示「已完成 · 下次 2026-12-31」、按钮消失。
2. **通知点击未回到复习根页面**：若 App 曾停在复习 tab 的提醒设置子页（或恢复该子页），通知点击只切换 tab，子页仍覆盖。修复：`LearnHarnessApp` 增加 `reviewOpenRequest` 序号，`ReviewScreen` 响应式关闭提醒设置子页与弹窗。冷/热启动均在模拟器复测回到复习根页面（`ReviewNavigationTest` 覆盖「设置子页打开时通知点击回到根页面」）。
3. **冷启动通知路径误删 Android 来源条目并推 tombstone（严重）**：`requestOpenReview() → refreshReview()` 在首次本地数据加载完成前用空 notes 对账，把两个 Android 来源条目当作「来源已删除」移除并写 `suppressedIds`、随后推送 tombstone（日志实证：`refreshReview notes=2 removed=2` 先于启动 reconcile；云端出现 tombstone）。修复：`refreshReview` 等待 `_loaded` 且受 `repositoryLoaded` 保护；`onReviewAppliedFromSync` 等待 `_loaded`；启动对账仅在 `repositoryLoaded` 时执行。修复后最终冷启动 `--ez open_review true`（从提醒设置子页保存态）实测回到复习根页面、7 条条目保留、0 suppressed、云端 7 live / 0 tombstone；连续 3 次 force-stop 后冷启动均保留 7 条。回归测试：`MainViewModelReviewTest` 的 `requestOpenReview during startup keeps android items and does not suppress them`（及相关启动/通知测试）。该竞态**确曾发生**，不是假设；文档按“测试发现并修复”记录。

### 8.4 测试数据与发布

- 本轮真实 E2E 使用测试账号 D 与历史测试账号 A/B/C、`qx-e2e-...` 等测试数据；**均仍待人工清理**，不涉及生产账号；仓库不包含密码/邮箱凭据。
- 正式 1.2.0 APK（versionName 1.2.0 / versionCode 3）需由发布负责人用既有发布密钥重签并校验（v2+v3），在 Android 16 模拟器上以 v1.1.0 数据覆盖安装验证升级；APK 大小、SHA-256、Release 资产与下载 URL 由发布负责人回填 README「安装」节与「发布清单」。
- 本轮 debug APK 已构建成功；未在实体真机验证；未使用真实模型验证题量/难度遵循度；稍后 10 分钟已真实到点，稍后 1 小时未单独等待到点；开机/时间/时区/应用更新重排仅自动化覆盖；真实跨端并发 LWW 未验证（详见 §7）。

### 8.5 1.9.5-preview 已发布：复习测试模式（2027-01-01）

- **自动化（最终代码）**：Android `:app:testDebugUnitTest` 全量 **105 suites / 1094 tests / 0 failures / 0 errors / 2 skipped**（2 skipped 仍为 `ReviewFileProviderTest`、`ReviewIcsShareTest`，Windows 宿主 Robolectric FileProvider 已知限制）。相对上轮：**+1 套件 / +8 条**；相对 1.9.4 基线 82 suites / 846 tests：**+23 suites / +248 tests**（拆分：新增 23 个测试套件 186 条 + 既有套件净增 62 条 = +248）。完整日志 `F:\Study\qingxue-work\1.9.5\fulltest-7.log`（仓库外）。本轮新增/更新为自学记录归类相关（`SeedNoteClassifierTest` 5、`SeedMapBuilderTest` 18（+2）、`KnowledgeMapSeedTest` 16（+1））；复习测试模式相关测试未变。本功能相关测试：
  - `ReviewStoreForceDueTest`：未来到期条目 → 今天到期、清 snooze、bump `updatedAt`，FSRS 记忆字段（稳定度/难度/state/reps/lapses/last_review）与历史不变；不存在/暂停项拒绝且不改状态/文件；已到期无 snooze 为幂等 no-op（不改到期日与 `updatedAt`）；已到期带 snooze 归一到今天并清 snooze；`forceAllDue` 只改需修改的未暂停项、单次提交、幂等；**强制到期后评分仍走真实 FSRS 并记录历史**。
  - `ReviewTestModeStoreTest`：默认关；`SharedPreferences` 跨实例持久化；独立 prefs 不写入设置存储。
  - `ReviewTestModeViewModelTest`：默认关/从存储读取；切换持久化并跨重启保留；清空数据复位；`forceAllReviewsDue`/`forceReviewDue` 只改目标、清 snooze、触发提醒重排；不存在/暂停项失败且不重排；已到期幂等不重排；复习存储不可用返回 0/false。
  - `ReviewTestModeScreenTest`：关闭时隐藏全局按钮与条目菜单入口；开启时显示「测试：全部立即到期」并在按钮旁显示结果；0 条时显示「没有需要修改的条目」；全部暂停时隐藏全局按钮；未来条目/带 snooze 条目显示「立即到期（测试）」并回调；已到期、逾期且无 snooze、已暂停条目不显示。
  - `SettingsReviewTestModeTest`：开关位于主设置页「出题与复习」并含说明；反映开关状态并可关闭；仅主设置显示、不在高级设置显示。
- **模拟器验收（Android 16 模拟器 `lh_fresh`，候选周期内签名构建；非实体真机；该功能代码在最终签名 APK `b3db629d…`（89,707,221 字节）未再改动，最终全量测试 105 suites / 1094 tests 在最终代码上通过）**：设置主页「复习测试模式」开启（截图 `docs/screenshots/58-review-test-mode.png`）→ 复习页顶部出现「测试：全部立即到期」；点击后显示「已将 3 条设为今天到期」；**今日待复习 1→4**，原定 1/2、1/10、1/12 到期的标记移到今天（截图 `docs/screenshots/59-review-force-all.png`；58/59 均为候选周期内构建、非最终 APK；原图在仓库外 `F:\Study\qingxue-work\1.9.5\shots\195-*.png`）。验收后已恢复干净备份，当前测试模式关闭。
- **未在模拟器完成**：逐条菜单「立即到期（测试）」（由 `ReviewTestModeScreenTest` 等单测覆盖）；未做实体真机验证。

## 9. 复习测试模式（1.9.5-preview 新增）

> 状态：**1.9.5-preview 已发布预发布（2027-01-01）**。GitHub 预发布 [`v1.9.5-preview`](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.9.5-preview)（release id `506277166`）与官网均已上架；`releases/latest` 仍为稳定版 `v1.3.0`。复习测试模式是**本机测试加速工具**，不属于正式学习功能；正式复习的 FSRS-6 规则、题量/难度、提醒、`.ics` 与跨端同步语义不变。

### 9.1 入口与行为

- **设置主页 →「出题与复习」**：`SettingsScreen` 主设置页（仅主设置、不在高级设置）在「出题与复习」编辑区下方新增「复习测试模式」卡片（testTag `settings_review_test_section` / `settings_review_test_mode`），开关默认**关**、重启保留。说明文案：
  - `打开后复习页出现「测试：全部立即到期」和条目菜单「立即到期」。仅用于测试。`
  - `仅把到期日改为今天并清除 snooze，不改变稳定度/记忆历史；评分后仍按真实 FSRS 排期。仅本机生效、不参与云同步；关闭后测试入口隐藏。`
- 切换由 `MainViewModel.setReviewTestMode(enabled)` 保存本机开关并更新 `reviewTestMode` StateFlow；关闭后所有测试入口隐藏，不改变任何复习数据。
- **复习页**（`ReviewScreen`）：仅当测试模式开启**且存在未暂停条目**时，顶部出现测试卡片与按钮「测试：全部立即到期」（testTag `review_test_force_all`）；点击**无需二次确认**直接执行 `forceAllReviewsDue()`，并在按钮下方显示结果（testTag `review_test_force_all_result`）：
  - 修改数 > 0：`已将 N 条设为今天到期`（模拟器验收时 N=3）；
  - 修改数 = 0：`没有需要修改的条目`（没有可修改项或唯一一次写入失败均为此文案；`forceAllDue` 返回 0 无法区分两者）。
- **条目菜单**：任务卡菜单与「全部知识点」菜单在测试模式开启、且该条目确实会因强制到期而变化时（未暂停，并且未到期或带 snooze），显示「立即到期（测试）」（testTag `review_force_due_${item.id}`）；已到期且无 snooze、逾期且无 snooze、已暂停的条目不显示。点击调用 `forceReviewDue(itemId)`，不弹确认、不切换页面。
- **成功后刷新**：强制到期有变更时刷新复习 UI（`publishReview`）并重排提醒、触发既有账号同步去抖（`onReviewDataLocallyChanged`）；单条已到期无 snooze 的幂等调用不额外重排/同步。

### 9.2 数据层语义（`ReviewStore.forceDue` / `forceAllDue`）

- `forceDue(itemId, nowMs = clock()): Boolean`：
  - 条目不存在或已暂停 → `false`，不改数据/文件；
  - 已到期（含逾期）且无 snooze → `true`，**不写盘、不更新 `updatedAt`**（已是「立即到期」，幂等）；
  - 其余（未到期，或已到期但带 snooze，无论 snooze 是否到点）→ `fsrs.due = 今天本地 00:00`、`fsrs.dueDay = 今天`；清空 `snoozeUntil`；`updatedAt = max(now, old+1)`（`ReviewTime.bump`）；其余字段原样保留；原子落盘并更新状态；写入失败返回 `false`（内存状态不变）。
- `forceAllDue(nowMs = clock()): Int`：
  - 对所有**未暂停**条目应用与 `forceDue` 相同的单条规则；已到期且无 snooze 的跳过（不写盘、不 bump `updatedAt`）；暂停条目完全不动；
  - 有变更时只做一次原子提交；返回**实际修改的条目数**；返回 0 表示没有需要修改的条目，或唯一一次写入失败（失败时内存状态不变）；重复调用幂等。
- **只改到期相关**：`fsrs.due` / `fsrs.dueDay`、`snoozeUntil`、`updatedAt`；**不修改** `stability`、`difficulty`、`state`、`reps`、`lapses`、`last_review`、`history` 等 FSRS 记忆字段与复习历史；不修改 `settings` / `sessions` / `suppressedIds` / `reconcileInitialized` 等其余状态。掌握度按既有规则由复习记录（最近自评与稳定度）推导，不因到期日改动而直接改变；之后评分仍按真实 FSRS 重新排期并记录历史（`ReviewStoreForceDueTest` 覆盖）。
- `MainViewModel` 包装：`forceAllReviewsDue(): Int`（无 store、失败或无变更返回 0；有变更时 `publishReview` + 重排提醒 + 同步去抖）；`forceReviewDue(itemId): Boolean`（条目不存在/暂停返回 false；已到期且无 snooze 幂等返回 true，不触发刷新/重排/同步）。

### 9.3 存储、同步与清理

- 开关仅保存在本机独立 `SharedPreferences: qingxue_review_test`（`MODE_PRIVATE`，键 `enabled`，默认 `false`；`SharedPreferencesReviewTestModeStore`）；**不写入** `review/state.json`、`qingxue_settings`、`review_reminder_local`、账号同步集合或 API Key 保险库；重启保留。
- 清空本机数据（`MainViewModel.clearAllData`）与切换账号（`clearLocalStateForAccountSwitch`）会 `setEnabled(false)` 并把 `reviewTestMode` StateFlow 置 false；退出登录不重置本机开关，也不清除已开启状态。
- 开关本身不参与同步；但执行「立即到期」会修改条目 `fsrs.due` / `dueDay` / `snoozeUntil` / `updatedAt`，并通过既有 `shared.review_item` 记录级 LWW 同步（`onReviewDataLocallyChanged` → 同步去抖），同时重排提醒；因此对已登录账号使用后，另一端也可能看到提前到期的条目（属于既有条目同步语义，不新增同步集合）。未登录/离线时只影响本机。
- 与 `review_reminder_local`（每日/稍后调度标记）不同：测试模式开关不参与提醒调度计算，只在执行强制到期后触发重排。

### 9.4 代码位置

| 区域 | 文件（`app/src/main/java/com/mychen/learnharness/`） |
| --- | --- |
| 开关存储 | `data/store/ReviewTestModeStore.kt`（接口 + `SharedPreferencesReviewTestModeStore` + `InMemoryReviewTestModeStore`），`AppContainer.kt` |
| 数据层 | `review/ReviewStore.kt`（`forceDue`、`forceAllDue`、`forceDueItem`），`review/ReviewModels.kt`（`ReviewItem.isDue`），`review/ReviewTime.kt`（`bump`） |
| ViewModel/接线 | `ui/MainViewModel.kt`（`reviewTestMode`、`setReviewTestMode`、`forceAllReviewsDue`、`forceReviewDue`；清空/换号复位），`ui/LearnHarnessApp.kt`（向复习页传 `testMode`/`onForceAllDue`/`onForceDue`，向设置页传 `reviewTestMode`/`onReviewTestModeChange`） |
| UI | `ui/screens/SettingsScreen.kt`（主设置「出题与复习」下的开关卡片），`ui/screens/ReviewScreen.kt`（`ReviewTestForceAllCard`、`wouldChangeOnForceDue`、任务卡/「全部知识点」菜单入口与结果文案） |
| 测试（`app/src/test/java/com/mychen/learnharness/`） | `review/ReviewStoreForceDueTest.kt`, `data/store/ReviewTestModeStoreTest.kt`, `ui/ReviewTestModeViewModelTest.kt`, `ui/screens/ReviewTestModeScreenTest.kt`, `ui/screens/SettingsReviewTestModeTest.kt` |

### 9.5 验证摘要与边界

- 自动化与模拟器验收见 §8.5；边界见 §7。
- 未在实体真机完成：Android 16 模拟器 `lh_fresh`（非实体真机）验收了「测试：全部立即到期」、结果文案与今日待复习计数变化；逐条菜单「立即到期（测试）」由单测覆盖、未在模拟器逐项点击。
