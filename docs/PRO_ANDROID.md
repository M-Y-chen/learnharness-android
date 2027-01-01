# 理阶 Pro（Android）— 发布者托管的 DeepSeek 高级模型

> 状态：2027-01-01 · **`1.9.6-preview`（已发布预发布，2027-01-01；versionCode 16）**。当前 GitHub 预发布为 `v1.9.6-preview`，官网已上架 Android `1.9.6-preview`；`releases/latest` 仍为稳定版 `v1.3.0`。**1.9.6 未改 Pro 客户端/后端/额度/协议**（仅版本号、云图固定 2.5D 与通用标题过滤、题库归档；详见 `docs/PREVIEW_1.9.6.md`）；Pro 语音识别（发布者代理）自 1.9.5 起保留（见 §8；验证见 §6.1–§6.2）。
> 历史：1.5.0-preview 落地 Pro 客户端与真实联调；1.6.0-preview 做 UI/交互重构（对话优先入口、隐藏菜单、题卡居中）；1.7.0-preview 把设置里的 Pro 改名为「高级教师」，Pro 状态/额度/兑换码/切回与自定义模型统一收进「设置 → 高级设置」；1.8.0-preview 新增发现首页、知识云图/框图与三主入口，未改 Pro 客户端/后端/额度/协议；1.9.0-preview 新增「AI 根据知识云图生成发现卡」，**未改 Pro 客户端/后端/额度/协议**，用同一 Pro 聊天补全调用生成 3 批 AI 卡（另 2 次失败重试、5 次直接诊断探针；用量更新见 §6.2 第 10 项）。Pro 后端、额度与协议未改；1.7.0 的实测补充见 §6.2 第 8 项。1.9.5-preview 新增 Pro 语音（§8）；Pro 聊天补全、额度口径与协议沿用现有实现，后端的 ASR 实测见 §6.1 与桌面仓库 `docs/pro-tier.md`。
> 支付尚未接入；当前以**兑换码内测**开通，按账号绑定、按 30 天滚动周期限额。
> 服务端实现、部署、额度与实测见桌面仓库 [`docs/pro-tier.md`](https://github.com/M-Y-chen/learnharness/blob/main/docs/pro-tier.md) 与 [`supabase/`](https://github.com/M-Y-chen/learnharness/tree/main/supabase)；1.9.5 的 Pro ASR SQL 见 [`supabase/pro-asr-quota.sql`](https://github.com/M-Y-chen/learnharness/blob/main/supabase/pro-asr-quota.sql)。
> 1.9.6 发布记录（2027-01-01）：见 README「发布清单」v1.9.6-preview 发布清单与 `docs/PREVIEW_1.9.6.md`；1.9.6 未改 Pro 客户端/后端/额度/协议。
>
> 1.9.5 发布记录（历史，2027-01-01）：用户确认发布；Android 仓库 `main` 已推送至 `f223beb64509a5430512b2f8a5439680e8087611`；GitHub 预发布 [`v1.9.5-preview`](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.9.5-preview)（release id `506277166`，target `f223beb…`，`draft=false` / `prerelease=true` / `make_latest=false`，`published_at=2027-01-01T08:34:44Z`），APK 资产 `Lijie-1.9.5-preview.apk`（89,707,221 字节，SHA-256 `b3db629dd28b05a84435a358def640122acd8a639ab5799964a229db922b12b8`）；官网已上架（页面远端提交 `b0b1253adce4ea43c11f02e01016d72abb34e40e`，线上浏览器复验 31/31 通过）；`releases/latest` 仍为稳定版 `v1.3.0`（id `502240711`）；桌面仓库 Pro ASR 后端远端 `main` 为 `d49548e7b1e7075b7b6c122285bab2d0c3061b89`（后端独立验证 79/79）。同批附加资产另含题库归档 ZIP 与 SHA256SUMS（App 不读取题库，内容仍为种子 v3；详见 README）。

## 1. 与免费体验 / 自带 Key 的关系

> 1.9.5-preview 新增 **理阶 Pro 语音（ASR，发布者代理）**：Pro 用户在「设置 → 语音输入」开启总开关且存在可用来源时，可按来源优先级使用发布者代理的语音识别（§8）。它不是新的模型档位，不改变当前模型服务设置、聊天配置或既有的免费体验 / BYOK / 本机知识数据。

| 档位 | 模型 | 谁付 API 成本 | 客户端配置 | 说明 |
| --- | --- | --- | --- | --- |
| 免费体验 | 智谱 GLM-4.5-Flash（经发布者 `free-llm` 代理，每日限额） | 发布者 | 新安装自动配置（CUSTOM + 代理 Base URL + 空 API Key） | 1.3.0 起保留，未改动 |
| 理阶 Pro | DeepSeek `deepseek-v4-pro`（经发布者 `pro-llm` 代理，按账号额度） | 发布者（内测由发布者承担） | 账号兑换/开通后切换到 Pro 设置；Pro 凭证保存在独立 ProStore | 1.5.0-preview 新增；需登录账号 |
| 理阶 Pro 语音（ASR） | DeepSeek 语音识别 `/v1/tools/asr`（经发布者 `pro-llm` 代理，按账号语音次数） | 发布者（内测由发布者承担） | 无需客户端 Key：Pro 有效且本机有 Pro 凭证即计入来源；需在「设置 → 语音输入」开启总开关 | 1.9.5-preview 新增；300 次/30 天并计入 Pro 请求额度；优先级见 §8 |
| 自带 Key（BYOK） | 用户自选的 OpenAI 兼容服务 | 用户 | 服务商预设 + Base URL + API Key | 始终免费保留；与 Pro 互不覆盖：启用 Pro 前会保存 BYOK 设置作为回退 |

Pro 的启用只改变当前模型服务设置，不会删除或改写用户的 BYOK Key、免费体验配置或账号数据；切回原设置时恢复 ProStore 中保存的回退快照。

Pro 语音的可用条件是「Pro 有效（`proState.active`）且本机 `ProStore` 存在 Pro 凭证」，只影响语音来源选择，不改变模型服务设置；启用 Pro、切回原设置或切到初级教师时都会保留用户已填的独立 `deepseekAsrKey`（自备 Key 仍优先）。

## 2. 用户流程（Android）

> 1.7.0-preview 起：设置首页把 Pro 显示为**高级教师**，入口在「设置 → 选择老师 → 高级教师」或「设置 → 高级设置」；原「理阶 Pro」卡片与额度/兑换码/自定义模型配置都在高级设置里。以下步骤中的入口按新版写，旧名称仅作历史说明。

1. 设置 → 高级设置 →「高级教师」卡片；未登录时显示「未登录」与「去登录账号」。
2. 登录 Supabase 账号（设置 → 账号与同步，或高级设置卡片的「去登录账号」）。登录后 ProManager 自动读取 `pro-account` 状态。
3. 内测兑换码：输入 `LJPRO-XXXX-XXXX-XXXX` →「兑换并启用高级教师」。
   - 成功：保存 Pro 凭证、保存原模型设置作为回退、切换当前模型为 `CUSTOM` + 发布者 Pro 代理 Base URL + `deepseek-v4-pro`（apiKey 留空），入口披露变为「高级教师 · 经发布者代理（内测）」。
   - 失败：界面显示服务端中文提示（如「兑换码无效或已被使用。」）；当前模型设置不变。
4. 设置 → 高级设置 → 高级教师显示：状态（未开通/已开通/使用中/已失效）、方案名、有效期、输入/输出 tokens 与请求次数用量、缓存命中 tokens 提示（主设置页不显示这些技术信息）。
5. 已开通但当前不是 Pro 模型 →「使用高级教师」（内部用 `issue_token` 获取凭证并切换）；已是 Pro →「切回原设置」。
6. 新设备/重装/设置同步后当前模型指向 Pro 但本机无凭证 → 卡片显示「当前模型设置指向高级教师，但本机还没有高级教师凭证…」，提供「获取高级教师凭证并启用」。
7. 退出登录/会话失效：清除本机 Pro 凭证、回退原设置（若当前指向 Pro）；Pro 权益仍绑定账号，重新登录后可再获取。
8. 「清空本地数据」/切换账号：清除 Pro 凭证、回退快照与 Pro 状态（不删除云端权益/用量）。
9. 1.7.0-preview 主设置点「初级教师」→ `useFree()`：明确切到免费体验（不恢复旧自定义设置），保留 Pro 权益/凭证/回退快照与独立语音 Key；点「高级教师」且已开通 → `usePro()`；未开通/未登录 → 打开高级设置。主设置不展示 tokens/Base URL/Key。
10. 语音输入（1.9.5-preview 新增）：设置主页「语音输入」总开关默认跟随是否「高级教师」——选高级教师（Pro）自动开启；切到初级教师或自定义老师自动关闭。手动切换后写入本机 `qingxue_voice`，之后以用户选择为准；清空本机数据 / 切换账号会复位。关闭时输入栏完全隐藏麦克风（仍可用系统输入法语音）；开启但无来源时仍隐藏麦克风，设置页提示需要配置来源。
11. Pro 语音（1.9.5-preview 新增）：语音输入总开关开启、Pro 生效、本机有 Pro 凭证且未配置优先的自备 Key 时，设置页显示「当前使用：理阶 Pro 语音（经发布者代理转写，单次最长 60 秒，计入 Pro 请求额度）。」，聊天输入栏出现「语音输入（理阶 Pro 语音）」麦克风。录音最长 60 秒（到上限自动停止并开始识别），停止后经发布者 `pro-llm` 代理转写；识别文本只追加到输入框草稿、不自动发送；客户端总超时 60 秒、不自动重试；失败显示中文提示。服务端校验、限额与计数见 §8 与 §5.1。
12. 来源优先级（1.9.5-preview 新增）：总开关开启时按 自备 DeepSeek 语音识别 Key（直连，30 秒超时、录音上限 120 秒）→ 理阶 Pro 语音（60 秒）→ 本地 SenseVoiceSmall（离线，录音上限 120 秒）→ 无 选择。不提供「云端/本地」偏好开关；有自备 Key 时始终优先自备 Key（Pro 用户也可在高级设置填写自己的 Key，启用 Pro / 切回 / 切初级教师均保留）。

> Pro 模型启用只影响模型服务设置，不影响本地会话、知识要点、复习队列与免费体验配置；Pro 语音是否可用另取决于 Pro 状态与本机 Pro 凭证（§8），其本身不改变模型服务设置。语音来源由「设置 → 语音输入」与来源优先级控制。

## 3. 客户端实现位置

| 文件 | 职责 |
| --- | --- |
| `domain/ProTier.kt` | Pro 模型常量（`deepseek-v4-pro`）、Base URL/账号接口路径、Pro 语音 `ASR_PATH = "/tools/asr"` 与 `asrUrl`、`ASR_MAX_SECONDS = 60`、`isProBaseUrl`/`isPro(settings)`、受管设置构造（保留 `deepseekAsrKey`） |
| `data/store/ProStore.kt` | 接口 + `SharedPreferencesProStore`（私有 `qingxue_pro`）+ `InMemoryProStore`；保存 Pro 凭证与启用 Pro 前的模型设置回退快照 |
| `account/ProModels.kt` | `ProLimits`/`ProUsage`/`ProStatus`（与 `pro-account` JSON 对齐）与 `ProUiState` |
| `account/ProApi.kt` | `ProService` 接口 + `ProApi`（`pro-account` GET/POST；Bearer 用户 access token + apikey anon key；401 标记 `authExpired` 交给账号刷新重试） |
| `account/ProAuth.kt` | ProManager 依赖的登录态/认证调用接口；`AccountManager` 实现（`withAccessToken` 复用 401 刷新一次逻辑） |
| `account/ProManager.kt` | 状态机：登录后刷新状态、兑换、获取凭证/启用、切回、退出清理；保存回退快照；生成 Pro 设置；`usePro`/`stopPro`/`useFree` 保留用户已填的独立 `deepseekAsrKey` |
| `network/OpenAiClient.kt` | 请求时若 Base URL 是受管 Pro 地址，则使用注入的 Pro 凭证（而非 `settings.apiKey`）；普通 Base URL 绝不使用 Pro 凭证 |
| `AppContainer.kt` | 创建共享 `proStore`；构造 `OpenAiClient` 时仅对当前构建配置的 Supabase Pro 地址注入凭证（精确匹配，防误发到其它主机）；1.9.5 注入 `proAsrService`（`ProAsrClient`，仅本构建 Supabase 配置地址）、`voiceSettingsStore`、`localAsrManager`、`localAsrEngine`、`voiceRecorder`、`asrService`（DeepSeek 直连，仅自备 Key） |
| `ui/MainViewModel.kt` | 创建 `ProManager`、暴露 `proState` 与 `refreshPro/redeemPro/useProModel/stopProModel/useFreeModel`；清空数据/换号时 `reset()`；1.9.5 语音：`voiceInputSource`、`setVoiceInputEnabled`、`startVoiceRecording`/`stopVoiceRecording`/`cancelVoiceRecording`/`cancelVoiceTranscription`、`proVoiceAvailable`（Pro 有效且有本机 Pro 凭证）、`deliverVoiceResult`（只写草稿、不自动发送）、`downloadLocalAsrModel`/`deleteLocalAsrModel` |
| `ui/components/ProSection.kt` | 高级设置里的「高级教师」卡片（状态、额度条、兑换、启用/切回、获取凭证、错误/提示；保留 Pro 套餐名） |
| `ui/screens/SettingsScreen.kt` | 主设置显示老师选择 + 高级设置入口；高级设置挂载 ProSection 与自定义老师表单；Pro 设置下隐藏 API Key 输入并显示「高级教师凭证由账号管理」；1.9.5 主设置挂载 `VoiceInputSection`，高级设置包含自备 DeepSeek 语音识别 Key 与本地模型区，隐私说明已更新 Pro 语音/本地模型 |
| `ui/screens/LandingScreen.kt` | 入口只显示老师名称与发布者代理披露（高级教师 · 经发布者代理（内测）），不显示模型名 |
| `ui/LearnHarnessApp.kt` | 收集 Pro 状态；进入设置页且已登录时刷新一次；传递 `usingProTier`、Pro/免费切换回调；抽屉底部显示当前老师 |
| `account/ProManager.kt` | 新增 `useFree()`：明确切到免费体验，保留权益/凭证/回退快照；切换提示改为高级教师/初级教师 |
| `network/ApiErrors.kt` | 对高级教师（Pro）的 401/403/429/503 给出专用中文引导；设置路径改为「设置 → 高级设置」；免费体验 429 保留并指向高级设置 |
| `voice/ProAsrClient.kt` | `ProAsrService`/`ProAsrClient`（1.9.5）：`POST {SUPABASE_URL}/functions/v1/pro-llm/v1/tools/asr`；multipart `file`；仅带 Pro 凭证；本地校验 16k 单声道 PCM16 WAV、≤60 秒/≤8 MiB；总超时 60 秒（连接上限 10 秒）、`retryOnConnectionFailure(false)`、不自动重试；`ProAsrErrors` 中文错误映射（优先展示服务端 `error.message`，401/403/413/429/5xx 等不沿用 DeepSeek 直连文案） |
| `voice/WavEncoder.kt` | 16 kHz / 单声道 / PCM16 WAV 编码与上传前校验：`MAX_DURATION_MS = 120_000`（自备 Key/本地）、`PRO_MAX_DURATION_MS = 60_000`（Pro）、`MAX_BYTES = 8 MiB` |
| `voice/LocalAsrModels.kt` | `VoiceInputSource`（`NONE`/`CLOUD`/`PRO`/`LOCAL`）与纯函数 `VoiceRouting`：来源优先级、`micVisible`、`recordingLimitMs`（Pro 60 秒，其余 120 秒） |
| `voice/VoiceSettingsStore.kt` | 本机语音总开关偏好（`SharedPreferences: qingxue_voice`）：`userSet=false` 时跟随是否 Pro；手动切换后持久化；清空/换号复位 |
| `ui/components/VoiceInputSection.kt` | 设置主页「语音输入」总开关与当前来源/无来源说明（testTag `settings_voice_enabled`、`settings_voice_source`、`settings_voice_no_source`） |
| `ui/components/LocalAsrSection.kt` | 高级设置中的本地 SenseVoiceSmall 模型下载/校验/删除区（本地模型细节与许可见 README、`THIRD_PARTY_LICENSES.md` 与 `PREVIEW_1.9.5.md`） |
| `ui/screens/ChatScreen.kt` | 按来源显示/隐藏麦克风与录音/转写状态文案（Pro 为「语音输入（理阶 Pro 语音）」、60 秒上限与 Pro 上传提示） |
| `app/src/debug/java/com/mychen/learnharness/debug/VoiceDebugActivity.kt` | 仅 debug 构建的语音端到端自测入口（不进入 release APK、不出现在 UI；用预置 WAV 验证本地 SenseVoice 或 Pro 代理） |

## 4. 网络与安全边界

- **Pro 凭证**：`pro-account` 兑换/签发得到的 `ljpro_<64 hex>` 只保存在本机私有 `SharedPreferences: qingxue_pro`；不进入 `qingxue_settings`、`ModelSettings.apiKey`、账号云同步的 `android.settings` 或 API Key 保险库。
- **精确注入**：`OpenAiClient` 仅当 Base URL 以 `/functions/v1/pro-llm/v1` 结尾时才向 `proTokenProvider` 询问凭证；`AppContainer` 的 provider 再要求 Base URL 与当前构建配置的 `Supabase URL + Pro PATH` 完全一致。用户把 Base URL 改成其它主机时，Pro 凭证不会随之发送。
- **Pro 代理鉴权**：`pro-llm` 使用 Pro 凭证的 SHA-256 查表，不依赖可伪造的安装 ID；Pro 代理不持有/不记录用户密码、Supabase access token 或明文 Pro 凭证。
- **上游 Key**：DeepSeek Key 只在 Supabase Secrets（`PRO_LLM_API_KEY`）；客户端与 APK 不包含。
- **数据流**：Pro 请求经发布者托管的 `pro-llm` 转发给 DeepSeek，上游会收到完整对话上下文/系统提示/题卡/要点参考；代理记录每次请求的 token 用量（输入、缓存命中、输出、推理 token）用于额度统计与计费核对，**不保存对话正文**。不要发送敏感信息。
- **Pro 语音边界（1.9.5-preview 新增）**：`ProAsrClient` 只使用当前构建 Supabase 配置的 `ProTier.asrUrl`（未配置时本地失败、不发请求），请求仅带 `Authorization: Bearer <Pro 凭证>` 与 multipart `file`；不携带自备 Key、`settings.apiKey` 或 Supabase 用户 access token，也不会把录音发到 DeepSeek 直连地址。**Pro 用户不接触发布者 Key**：上游 DeepSeek Key 只在服务端 Supabase Secrets（ASR 复用 `PRO_LLM_API_KEY`，未新增 Secret），客户端/APK 不包含它；Pro 凭证仍只保存在本机 `qingxue_pro`（未额外加密），不进入设置同步或 API Key 保险库。
- **Pro 语音隐私与重试**：服务端只做校验、转写与元数据记账，不保存/不记录音频字节、客户端文件名、转写文本与上游错误正文；音频会发送给 DeepSeek ASR（受 DeepSeek 条款与数据留存政策约束）。应用不把录音写入磁盘或日志；识别结果只追加到输入框草稿、不自动发送。客户端总超时 60 秒、`retryOnConnectionFailure(false)`，失败不自动重试；服务端对已接受请求单次调用上游（超时 45 秒），已消耗语音次数与请求计数不因上游失败或客户端中断而退还，重试会再次计数（§8.3）。
- **语音总开关与自备 Key**：`qingxue_voice` 仅存本机、不参与账号同步/系统备份；启用 Pro、切回原设置或切到初级教师时保留 `deepseekAsrKey`，有自备 Key 时仍优先直连 DeepSeek（30 秒超时、按量计费）。Pro 语音不需要客户端配置任何发布者 Key；自备 `deepseekAsrKey` 仍按既有模型设置保存在本机（`qingxue_settings`），不会发送给 Pro 语音代理。
- **撤销**：退出登录/会话失效/清空本地数据/换号时清除本机凭证；服务端撤销/额度由管理员控制。Pro 凭证与 BYOK API Key 一样保存在本机私有存储（未额外加密），请保护设备。
- **BYOK 不受影响**：Pro 设置使用空 `apiKey`，`onLocalSettingsSaved` 不会把 Pro 凭证写入 `CUSTOM_OPENAI_API_KEY` 保险库；用户原有自定义 Key 在回退快照中保留。

## 5. 初始额度与上限（内测，可服务端调整）

以下为 `pro_plans` 初始行与函数默认值；**模型额度客户端不硬编码**，全部从 `pro-account`/`pro-llm` 读取或由服务端执行。Pro 语音限额见 §5.1（客户端本地执行单次 60 秒、8 MiB 与 60 秒总超时，其余由服务端执行）。实测量见桌面仓库 `docs/pro-tier.md`，可能在本预览后调整：

| 项目 | 初始值 | 说明 |
| --- | --- | --- |
| 周期 | 30 天滚动（按账号） | 以 `pro-account` 返回的 `activeUntilMs`/周期为准；兑换时从生效日开始计算；期内再次兑换顺延 |
| 输入额度 | 2,000,000 tokens / 周期 | 上游 `prompt_tokens`（含缓存命中 + 未命中）；不是“字数” |
| 输出额度 | 300,000 tokens / 周期 | 上游 `completion_tokens`（含思考模式推理 token） |
| 请求次数 | 1,500 次 / 周期 | 防刷/公平使用；普通使用通常先受 token 额度约束 |
| 单次请求输入上限 | 约 131,072 tokens（估算） | 超限返回 413；客户端提示新建会话/缩短内容 |
| 单次请求输出上限 | 16,384 tokens | 服务端强制（即便客户端未传 `max_tokens`）；思考模式也受此限制，避免默认 64K 造成失控 |
| 全局上限 | 输入 20,000,000 / 输出 3,000,000 tokens、5,000 请求 / 自然月（北京时间） | 发布者总预算保护；超限 429 |
| 参考价 | ¥29 / 30 天（内测参考价，尚未收费） | 近成本定价假设；实测后校准（商店分成/税费/退款等尚未计入最终定价） |

免费体验（1.3.0）保持原限额：每设备 50 / 每 IP 150 / 全局 1,000 模型请求/天（北京时间，服务端可调）。

### 5.1 Pro 语音（ASR）限额（1.9.5-preview 新增）

以下为服务端默认值（`PRO_ASR_*` 环境变量；客户端不展示/不读取剩余语音次数）；后端细节与实测见桌面仓库 `docs/pro-tier.md` §3.3/§6.1。

| 项目 | 默认值 | 说明 |
| --- | --- | --- |
| 语音识别次数 | 300 次 / 30 天 | 独立计数 `pro_usage.asr_requests`，与当前 Pro entitlement 周期同一行；`PRO_ASR_PERIOD_LIMIT` 可调（不写入 `pro_plans`）；用尽返回 429 `pro_asr_quota_exhausted`，不调上游、不记请求 |
| 单次音频 | ≤60 秒、≤8 MiB | 仅接受 16 kHz 单声道 PCM16 WAV；服务端按 `data` 实际字节校验（60.0 秒允许，>60 秒 413 `pro_asr_too_long`；>8 MiB 或请求体 > 8 MiB + 64 KiB → 413 `pro_asr_too_large`）；客户端录音上限 60 秒并本地拦截 >60 秒 |
| 计入 Pro 请求额度 | 每次已接受 ASR 同时计 1 次请求（tokens 0） | `pro_usage.requests +1`，占用现有 1,500 次/30 天请求额度与全局 5,000 请求/月预算；上游失败/超时/响应无效也计数 |
| 超时与重试 | 服务端上游 45 秒；客户端总超时 60 秒；均不自动重试、无幂等键 | 客户端在开始录音时固定来源；客户端取消/超时不回滚服务端已消耗计数 |
| 拒绝路径 | 不扣语音次数、不记请求 | 401/403、Pro 服务未配置、现有用户/全局额度已满、语音次数用尽、400/413 无效请求均不调用上游；语音次数用尽时无效音频仍先返回 400/413（校验先于扣减） |
| 并发 | 语音次数由 `consume_pro_asr_quota` 行锁原子保证不超发 | 后端实测 299→300 的 8 并发：1×200 + 7×429 `pro_asr_quota_exhausted`，DB `asr_requests=300`、`requests=1`；现有用户/全局请求额度仍为发送前检查（非预扣），并发在途请求可能小幅超限（与 chat 相同） |

> Pro 语音按上游 DeepSeek ASR 的音频时长计费（不是按 token）；`asr_requests` 只统计次数、不计音频秒数，成本需结合真实用量另行评估（见桌面仓库 `docs/pro-tier.md`）。

> 价格为内测参考，不构成收费承诺；支付（Google Play Billing / 国内商店 IAP）尚未接入。正式收费前需重新核算成本、商店分成、税费、退款与消费者权益，并公示价格/自动续费/取消规则。

## 6. 测试与验证

### 6.1 自动化（2026-12-30，Android 主机）

`gradle :app:testDebugUnitTest :app:assembleRelease` → **BUILD SUCCESSFUL**。
**70 个测试套件，752 tests / 0 failures / 0 errors / 2 skipped**（2 skipped 仍为 Windows 宿主 Robolectric FileProvider 已知限制；1.8.0-preview 为 69 suites / 722 tests，1.7.0-preview 为 62 suites / 674 tests，1.6.0-preview 为 665 tests，1.5.0-preview 为 649 tests。1.9.0-preview 新增 `DiscoverAiTest` 等 AI 发现生成测试（+1 套件 / +30 tests），**Pro 相关测试与实现未改**，见 [PREVIEW_1.9.0.md](PREVIEW_1.9.0.md)；1.8.0-preview 的发现/云图测试见 [PREVIEW_1.8.0.md](PREVIEW_1.8.0.md)；1.7.0-preview 的老师选择/`useFree` 测试见 [PREVIEW_1.7.0.md](PREVIEW_1.7.0.md)）。

新增/更新测试：

- `ProTierTest`：Pro Base/账号路径、`isPro` 判定、受管设置（空 apiKey / deepseek-v4-pro / savedAt）与免费体验路径不混淆。
- `ProApiTest`（MockWebServer）：GET/POST 形状、JWT 与 apikey 头、状态/用量解析、兑换码接收、401 `authExpired`、403/429 语义、未配置不发请求。
- `ProManagerTest`：登录后自动读取、兑换保存凭证与回退快照并切换设置、兑换失败不改设置、issue_token 启用、切回恢复、未登录拒绝、退出清除凭证并恢复、reset 清理。
- `ProSectionTest`（Robolectric Compose）：未开通兑换、使用中展示额度与切回、未使用时可启用、未登录去登录、无本机凭证获取、忙/错误提示。
- `ProSettingsUiTest`：Settings 顶部 Pro 区域；Pro 设置下隐藏 API Key 并显示「Pro 凭证由账号管理」；非 Pro 设置显示「使用 Pro 模型」。
- `OpenAiClientTest`：Pro Base URL 注入 Pro 凭证到 chat/models；普通 Base URL 不查询/不泄漏 Pro 凭证；凭证不进入请求体；BYOK 头保持。
- `HomeScreenTest`：Pro 提示取代免费提示；`ApiHelpersTest`：Pro 401/403/429（用户/全局）/503 专用中文提示，免费 429 不回归。

**1.9.5-preview 已发布（2027-01-01，最终代码）**：Android 主机测试 **105 suites / 1094 tests / 0 failures / 0 errors / 2 skipped**（2 skipped 仍为 `ReviewFileProviderTest`、`ReviewIcsShareTest`，Windows 宿主 Robolectric FileProvider 已知限制）。相对上轮：**+1 套件 / +8 条**；相对 1.9.4 基线 82 suites / 846 tests：**+23 suites / +248 tests**（拆分：新增 23 个测试套件 186 条 + 既有套件净增 62 条 = +248）。本轮新增/更新为自学记录归类相关：`SeedNoteClassifierTest`（5 条，新套件；真实种子内容下的归类/连线/回退/分词/无独立分区）、`SeedMapBuilderTest`（18 条，+2）、`KnowledgeMapSeedTest`（16 条，+1）；Pro 语音相关测试未变。完整日志 `F:\Study\qingxue-work\1.9.5\fulltest-7.log`（仓库外）。Pro 语音相关新增/更新测试（节选）：

- `ProAsrClientTest`（MockWebServer）：正确端点 + Pro 凭证 + multipart `file`、文件名清理、不带自备 Key/用户 Key；未配置 Supabase 或空凭证本地失败且不发请求；>60 秒本地拦截、60 秒整接受、无效 WAV；空 `text`/无法解析/200 内 `error`；401/403/413/429/5xx 中文映射且不重试；超时映射且不重试；默认超时常量 60 秒（DeepSeek 直连仍 30 秒）。
- `ProTierTest`/`ProManagerTest`（更新）：`ProTier.asrUrl` 端点；启用 Pro、兑换、切回原设置、切到初级教师时保留用户已填的独立 `deepseekAsrKey`（旧 Pro 设置无 Key 时从回退快照恢复）。
- `VoiceSettingsStoreTest`、`LocalAsrRoutingTest`（来源优先级、Pro 60 秒与其他 120 秒、开关关闭/无来源隐藏麦克风、本地模型规格）、`VoiceSourceViewModelTest`（来源优先级、自备 Key 优先、Pro 无本机凭证回退本地、Pro 失败不自动回退、取消/自动停止、开关默认跟随/手动持久化/清空复位、下载模型不自动开开关）、`SettingsVoiceInputTest`、`ChatScreenVoiceTest`、`VoiceViewModelTest`、`LocalAsrViewModelTest`、`SettingsLocalAsrTest`、`LocalAsrModelManagerTest`、`SherpaLocalAsrEngineTest`、`WavPcmDecoderTest` 等。
- 后端独立验证（仓库外脚本 `F:\Study\qingxue-work\1.9.5\pro-asr\verify-pro-asr.mjs`，2027-01-01）：**79/79 项检查通过、0 失败**。覆盖真实账号 B 的 ASR 鉴权/成功响应/记账增量（tokens 0、requests +1、asr_requests +1）、401/403/405/OPTIONS、400/413 不扣额度、现有用户/全局额度 429、语音次数 299→300 的 8 并发原子性、临时数据清理与令牌/全局额度恢复；结果为 `pro-asr-e2e-results.json`（仓库外，不含凭据/音频/转写全文）。服务端实现与部署见桌面仓库 `docs/pro-tier.md` §6.1；**未真实触发**：上游 502/504 分支、60 秒整的真实识别延迟、8 MiB 整文件边界、空 `text` 响应。

### 6.2 模拟器真实联调

设备：AVD `lh_android`（Android 16，1080×2400）；APK：`Lijie-1.5.0-preview.apk`（9,612,240 字节；SHA-256 `cd8a357315185a21c67ae530b3258600d20e11fe5cc22c4b8a7aec179baa94a4`；发布密钥 v2+v3 签名；覆盖安装自 1.4.0-preview）。测试账号 B（内测账号；密码不写入仓库）。

1. **登录**：设置 → 理阶 Pro →「去登录账号」→ 使用测试账号登录 → 确认「合并本机数据并登录」→ 同步成功；返回设置页，Pro 区域自动刷新为「未开通」，并显示服务端默认额度（200 万 / 30 万 / 1,500）。
2. **兑换码开通**：输入发放码 #12（`LJPRO-****-****-****`，单次；已消耗）→「兑换并启用 Pro」→ 显示「已开通理阶 Pro。」；状态「使用中」；有效期至 2027-01-28；模型服务自动切到 `CUSTOM` + `.../functions/v1/pro-llm/v1` + `deepseek-v4-pro`（API Key 输入框隐藏，显示「Pro 凭证由账号管理」）；入口提示变为「理阶 Pro · deepseek-v4-pro（经发布者代理）」。
3. **真实学习请求**（`deepseek-v4-pro`，stream=true，thinking 默认 high，服务端未传 max_tokens 时上限 16,384）：
   - 第 1 次：目标 `Understand`（输入测试时被截断）→ 模型要求补充具体主题；入账 1,714 输入 / 848 输出 / 缓存 0 / 1 请求。
   - 第 2 次：新会话「Learn Bayes theorem with a simple example」→ 正常生成第 1 道摸底题（条件概率单选、4 个选项，原生题卡）；累计入账 3,440 输入 / 1,694 输出 / 缓存 0 / 2 请求。
   - 第 3 次：选择 80%（正确）并提交 → 点评 + 第 2 道摸底题（贝叶斯公式单选，4 个选项）；入账增量 1,951 输入 / 911 输出 / 缓存命中 1,280 / 1 请求。累计 **5,391 输入 / 2,605 输出 / 1,280 缓存命中 / 3 请求**。
   - 设置页刷新后显示：输入 5,391 / 200 万、输出 2,605 / 30 万、请求 3 / 1,500、缓存命中 1,280 tokens，与 DB `pro_usage` 一致。
4. **切回原设置**：修复 `savedAt` 同步竞争后，点击「切回原设置」→ 状态变为「已开通」、模型服务恢复「免费体验（发布者代理）」、首页 Pro 提示消失；「使用 Pro 模型」再次启用 → 状态回到「使用中」、模型服务回到 Pro、签发新凭证（旧凭证仍有效）。
5. **聊天头像**：AI 头像由旧 `LH` 改为「理」（无障碍描述「理阶 AI 助手」）；会话页、入口、设置页均无旧品牌大标题/slogan。
6. **未发现**：崩溃、401/403 误报、额度显示与 DB 不一致、Pro 请求被转给免费代理或漏带凭证。
7. **1.6.0-preview 回归（2026-12-30，同一账号 B）**：从新入口发送英文目标原话 → 首轮 `deepseek-v4-pro` 仅确认目标/提问（无题卡/计划/要点）；回复后生成第 1 道摸底题（医学检测/全概率公式，4 选项），题卡居中。新增 2 次请求，B 累计 **8,930 输入 / 4,610 输出 / 3,840 缓存命中 / 5 请求**（DB 与设置页一致；增量 +3,539/+2,005/+2,560/+2）。切回原设置 → 入口显示免费体验披露；重新启用 Pro → 恢复 Pro 披露。历史 3 个会话、Pro 凭证与旧数据保留。截图见 `docs/screenshots/17`–`23`。
8. **1.7.0-preview 设置回归（2026-12-30，同一账号 B，Pro 使用中）**：主设置页显示「选择老师」——初级教师（免费）/ 高级教师（使用中）、当前：高级教师、高级设置入口；不显示 tokens/请求/Base URL/Key/兑换码。高级设置显示高级教师用量（8,930 输入 / 4,610 输出 / 3,840 缓存 / 5 请求）、有效期、自定义老师与 Base URL 等；返回可回主设置。点初级教师 → 初级使用中、高级已开通、当前初级教师；点高级教师 → 恢复使用中、当前高级教师；DB 用量保持 8,930/4,610/3,840/5（切换无模型请求）。入口小字为「高级教师 · 经发布者代理（内测）」，抽屉底部为「当前：高级教师」。截图见 `docs/screenshots/17`、`18`、`24`–`26`。**过期但仍指向 Pro** 的「已失效 + 点入高级设置」由 `ProSettingsUiTest` 单测覆盖（本轮未真机耗尽权益）。
9. **1.8.0-preview 真实使用回归（2026-12-30，同一账号 B，Pro 使用中）**：在既有「Learn Bayes theorem with a…」会话发送英文收尾指令，`deepseek-v4-pro` 流式回复并用 `lh-notes` 保存 4 条知识要点（1 次请求）；从云图节点「贝叶斯公式」与「条件概率的定义」各发起一次复习，每次生成 q1 并在作答后收到点评与 q2（各 2 次请求；两次都只答 1 题即自评，q2 未作答）。自评「轻松」（下次 2027-01-07）的节点变为「已掌握」、稳定度 8.3 天；自评「记得」（下次 2027-01-01）的节点为「学习中」、稳定度 2.3 天。设置 → 高级设置显示：输入约 **1.9 万** / 200 万、输出约 **1.6 万** / 30 万、请求 **10** / 1,500、缓存命中 **6,528** tokens；有效期仍至 2027-01-28，Pro 凭证/状态/账号保留。相对本轮开始（8,930 输入 / 4,610 输出 / 3,840 缓存 / 5 请求）：**请求 +5**、输入约 +10,000、输出约 +11,400、缓存 +2,688（客户端 UI 以「万」四舍五入，未读 DB 精确值）。本轮未改 Pro 代码、未重新兑换/登录、未做免费层请求。
10. **1.9.0-preview 真实使用回归（2026-12-30，同一账号 B，Pro 使用中）**：通过同一 Pro 聊天补全调用（`POST …/pro-llm/v1/chat/completions`，stream=true，**应用仍只发 model/stream/messages，未改请求参数**）生成发现 AI 卡：
    - 应用内 3 次成功生成：手动换一批 4 张（似然比/无氧呼吸/沉没成本/生成效应）、方向 `Bayesian reasoning in medical testing` 新批 4 张（灵敏度与特异度/高危人群筛查/乳酸阈/预测误差）、收藏「灵敏度与特异度」后重新进入发现的自动生成 4 张（证据如何更新判断/电子传递链/酶降低活化能/提取练习）；本机累计 12 张，页面显示 3 页。
    - 应用内 2 次失败重试：第一次自动生成约 20 秒后在思考阶段被中断（`AI 没有返回内容`），第二次手动重试连接中断（`connection abort`）；原因是模拟器上另一无关 App「准尺」抢前台使理阶被冻结/切走。用任务锁定保持前台后成功；提示词/解析无问题——同一完整提示词直接调用 Pro 返回 4 张合法卡（`finish=stop`，content 1727 字符，reasoning 8574 字符）。
    - 另有 **5 次直接 Pro 诊断探针**（2 次最小提示、3 次完整系统/用户提示组合）用于定位上述失败，均在仓库外执行（`pro-discover-probe*.mjs`），不经过 Android 客户端。
    - 设置 → 高级设置最终显示：输入约 **3.0 万** / 200 万、输出约 **5.2 万** / 30 万、请求 **20** / 1,500、缓存命中约 **1.1 万** tokens；有效期仍至 2027-01-28，Pro 凭证/状态/账号保留。相对 1.8 结束（1.9 万输入 / 1.6 万输出 / 6,528 缓存 / 10 请求）：**请求 +10**（3 成功应用生成 + 2 失败重试 + 5 诊断探针）、输入约 +1.1 万、输出约 +3.6 万、缓存约 +4,500（UI 以「万」四舍五入，未读 DB 精确值）。
    - 观察：Pro 思考模式生成一批 4 张约 **45–60 秒**、单批输出约 5.9k tokens（含推理）；明显慢于普通对话，自动生成必须有前台稳定性与失败回退（已实现加载态/错误态/旧卡保留/10 分钟冷却）。**1.9 未改 Pro 客户端代码、未重新兑换/登录、未向免费层发请求**；Pro 后端、额度、白名单与协议未改。
11. **1.9.5-preview 已发布：Pro 语音与语音开关（2027-01-01，候选周期内签名构建，非最终 APK；Pro 语音/语音设置代码在最终签名 APK `b3db629d…` 未再改动，最终全量测试 105 suites / 1094 tests 在最终代码上重跑通过；Android 16 模拟器 `lh_fresh`，账号 B 登录并启用 Pro）**：
    - 默认规则：选高级教师（Pro）→ 语音开关自动开启，设置主页显示「当前使用：理阶 Pro 语音（经发布者代理转写，单次最长 60 秒，计入 Pro 请求额度）。」，聊天输入栏出现「语音输入（理阶 Pro 语音）」麦克风；切到初级教师 → 自动关闭；切回高级教师 → 自动开启。清空账号/Pro 后保留本地模型：开关开启显示本地来源（SenseVoiceSmall），聊天栏为「语音输入（本地离线识别）」。开关开启但无来源时：设置页提示无来源、聊天不显示麦克风。对应截图 `docs/screenshots/60`、`62`（63 为含 Pro 语音麦克风的对话流式截图）。
    - 真实语音调用（debug 自测 APK，**不发布**；`debug` source set 的 `VoiceDebugActivity` 不进入 release APK/UI）：用预置 16 kHz 单声道 WAV 走真实 Pro 语音代理，返回成功且 `duration_ms=5666`；本地 SenseVoice 推理成功（首字加载约 6 秒），输出与音频一致的中文文本。**按约束不记录/不贴出音频或完整转写文本**。真实麦克风录音未在模拟器上验证（headless 模拟器无法注入麦克风；录音代码有单测覆盖）。
    - 后端独立验证 **79/79** 通过；Android 最终测试 **105 suites / 1094 tests**（见 §6.1）。验收后模拟器最终状态（最终 APK 验收结束时）：干净 1.9.4 备份（无账号/无 Pro、测试模式关；保留本地模型与语音偏好）、浅色/中文/云图默认视角。

证据（仓库外）：`F:\Study\qingxue-work\free-llm\`：`android-1.5.0-preview-settings-pro-signedout.png`、`...-loggedin-inactive.png`、`android-1.5.0-preview-pro-redeemed.png`、`android-1.5.0-preview-settings-pro-usage.png`、`android-1.5.0-preview-pro-stopped.png`、`android-1.5.0-preview-pro-reenabled.png`、`pro-session2-progress.png`、`pro-session2-feedback.png`、`android-1.5.0-preview-chat-avatar.png`、`pro-backend-smoke.json`。

1.9.5-preview 发布验收截图（仓库外 `F:\Study\qingxue-work\1.9.5\shots\` 的 `195-*.png`；已选入 `docs/screenshots/` 的 52–71，Pro 语音相关为 60、62、63；70/71 为自学要点归入「学习与心理」与相近种子点连线的验收，不属 Pro 语音）与后端 `pro-asr-e2e-results.json` 均不含凭据/账号/音频/转写全文。截图 provenance：52–56、67–71 为最终签名 APK（`b3db629dd28b05a84435a358def640122acd8a639ab5799964a229db922b12b8`，89,707,221 字节）实拍；57–66 为候选周期内构建。

**未验证/限制**：未做完整一节学习（只完成 2 个回合）；未做实体真机、弱网、长会话（>100K 输入）、大额度打满、真实上游 429/5xx/超时、支付回调/退款/自动续费；未做并发压测。后续正式版发布前需补。**1.9.5 新增**：Pro 语音的模拟器验收使用 debug 自测 APK + 预录 WAV（不发布），未在 headless 模拟器做真实麦克风录音；真实噪声/静音/口音音频的转写质量未评估；后端 ASR 上游 502/504、60 秒整真实识别、8 MiB 整文件边界与空文本响应未真实触发（见桌面仓库 `docs/pro-tier.md` §7）。

### 6.3 成本实测摘要

按 DeepSeek 官方价（2026-12-29）与请求时段（北京时间周二 23:54–23:57，空闲）：

- 账号 B 3 次请求模型成本 ≈ **¥0.054**（若全按高峰 ≈ ¥0.108）；单次 ≈ ¥0.015–0.019（空闲）/ ¥0.031–0.038（高峰）。
- 输出/推理 token 是主要成本：A 账号样本 `reasoning_tokens=840 / completion_tokens=927`（90.6%）。
- 多轮缓存命中：第 3 次 1,280 / 1,951 输入 token（65.6%）。
- 按当前样本外推，一次完整学习（10–20 次调用）约 ¥0.2–0.7（空闲）/ ¥0.4–1.4（高峰）；当前 ¥29/30 天、2M+300K 额度在内测样本下偏安全、有毛利，但样本少且未完成完整会话，需 2–4 周真实数据校准（可能下调价格或增加额度/权益，或降低默认思考强度）。完整情景与公式见仓库外 `F:\Study\qingxue-work\free-llm\PRO-COST-MODEL.md`。

> 1.9.5 新增的 Pro 语音按上游 DeepSeek ASR（音频时长）计费，未纳入以上 1.5.0 聊天成本样本；`pro_usage.asr_requests` 只计次数、不计音频秒数，成本需后续按真实用量评估（见桌面仓库 `docs/pro-tier.md`）。

## 7. 已知限制与后续

- **支付未接入**：只能兑换码内测；没有订阅、自动续费、退款、发票与商店结算。正式商业化前需接 Google Play Billing / 国内商店 IAP，处理价格公示、自动续费告知、退款与消费者权益，并核算分成/税费。
- **内测兑换码**：单次、有有效期；由发布者/管理员生成与发放；不是最终购买凭证。后续可加管理端/兑换记录、限制同一账号重复兑换等。
- **额度口径**：输入 token 为上游 `prompt_tokens`（含缓存命中）；输出含思考模式推理 token；实际计费以 DeepSeek 账单为准。缓存命中会影响实际成本但当前额度按全部输入 token 计，后续可按成本加权或单独计价。
- **中断/缺失 usage**：流式在客户端中断或上游未返回 usage 时使用估算记账；可能与上游账单有少量差异，需在正式收费前对账。
- **账号依赖**：Pro 需要登录；验证码/邮箱确认、忘记密码由现有 Supabase Auth 与账号页支持。若账号服务未配置，设置页显示「账号服务未配置」，Pro 不可用，本地/免费/BYOK 不受影响。
- **品牌临时性**：「理阶」为临时品牌（未做正式商标检索/注册）；正式商业化前需完成 9/41/42/38 类检索与注册。图标/名称变更不影响 Pro 实现（模型 ID、技术标识不变）。
- **服务端上游 Key**：当前内测使用发布者已有的 DeepSeek Key（由发布者环境配置）；正式上线前建议改用专用 Key、设置 DeepSeek 账户预算/告警并定期轮换。
- **Pro 语音（1.9.5-preview）**：计入 Pro 请求额度（300 次/30 天、单次 ≤60 秒、≤8 MiB）；通过校验并消耗语音次数的请求，无论上游成功/失败/超时都计 1 次语音 + 1 次 Pro 请求，不退款、不自动重试；服务端上游单次调用 45 秒超时，客户端总超时 60 秒；客户端失败后只提示，需用户重新录音；客户端不展示剩余语音次数（`get_pro_status` 不返回 `asr_requests`）。真实麦克风录音未在实体真机/模拟器验证（用预录 WAV + debug 自测入口代替，录音代码有单测）；真实噪声/静音/口音音频的转写质量未评估；后端 ASR 上游 502/504、60 秒整真实识别、8 MiB 整文件边界、空 `text` 响应未真实触发（见桌面仓库 `docs/pro-tier.md` §7）。
- **1.9.5 语音相关安装边界**：APK 体积从 1.9.4 约 10.4 MB 增至约 89.7 MB（sherpa-onnx / ONNX Runtime 原生库）；仅支持 64 位 ABI（arm64-v8a、x86_64），不支持 32 位设备；本地 SenseVoiceSmall 模型约 229 MB，不随 APK 分发，需联网按需下载（建议 Wi-Fi），首次加载约有数秒初始化时间；下载模型不会自动打开语音开关。自备 DeepSeek 语音识别 Key 仍为可选付费直连（30 秒超时、120 秒录音上限）。
- **未做**：实体真机；国内商店/Google Play 审核；生成式 AI 备案/内容审核/未成年人保护等合规；Pro 的 P0 合规整改（AGPL 源码链接现已补本项目链接，但桌面/第三方 notices/JLaTeXMath 等仍在清单）；跨端 Pro（本轮仅 Android）。
- **未验证**：DeepSeek 长时间高并发/限流、上游 `deepseek-v4-pro` 版本变化、真实支付回调、退款/对账；Pro 的隐私文案需律师/合规确认。

## 8. Pro 语音（发布者代理，1.9.5-preview 新增）

> 状态：**1.9.5-preview 已发布预发布（2027-01-01）**。GitHub 预发布 [`v1.9.5-preview`](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.9.5-preview)（release id `506277166`）与官网均已上架；`releases/latest` 仍为稳定版 `v1.3.0`。本节为 Android 客户端与发布者代理的集成说明；服务端契约、部署与实测以桌面仓库 [`docs/pro-tier.md`](https://github.com/M-Y-chen/learnharness/blob/main/docs/pro-tier.md) §3.3/§6.1、[`supabase/functions/pro-llm/index.ts`](https://github.com/M-Y-chen/learnharness/blob/main/supabase/functions/pro-llm/index.ts) 与 [`supabase/pro-asr-quota.sql`](https://github.com/M-Y-chen/learnharness/blob/main/supabase/pro-asr-quota.sql) 为准。

### 8.1 定位、开关与来源优先级

- **是什么**：理阶 Pro 语音是经发布者托管的 `pro-llm` 代理调用 DeepSeek 语音识别的可选来源；仅 Pro 有效且本机有 Pro 凭证时可用。客户端只携带 Pro 凭证 `ljpro_...`，**不接触发布者 Key**；服务端使用发布者 `PRO_LLM_API_KEY`（与 Pro 聊天复用，未新增 Secret）调用上游。
- **来源优先级**（`VoiceRouting.source`）：**自备 DeepSeek 语音识别 Key（直连）→ 理阶 Pro 语音（发布者代理）→ 本地 SenseVoiceSmall 模型 → 无**。不提供「云端/本地」偏好开关；来源由优先级自动决定。自备 Key 是否存在沿用 `AsrKeys.resolve(settings)`（当前模型服务为 DeepSeek 且已填模型 Key 时复用，否则使用独立 `deepseekAsrKey`）；有自备 Key 时始终优先自备 Key（Pro 用户也可在高级设置填写自己的 Key；启用 Pro / 切回原设置 / 切到初级教师都会保留 `deepseekAsrKey`，不会丢失或覆盖）。
- **语音输入总开关**（设置主页 →「语音输入」，`ui/components/VoiceInputSection.kt`；testTag `settings_voice_enabled`）：
  - 从未手动设置（`userSet=false`）时**默认跟随是否「高级教师」**：选高级教师（Pro）自动开启；切到初级教师或自定义老师自动关闭。
  - 手动切换后写入本机 `SharedPreferences: qingxue_voice`（`userSet=true`），以用户选择为准，之后切换老师/Pro 不再自动改变；重启保留。
  - 清空本机数据 / 切换账号时清除手动偏好并恢复默认跟随（`MainViewModel.clearAllData` / `clearLocalStateForAccountSwitch`）。
  - 关闭 → 输入栏完全隐藏麦克风（仍可使用系统输入法语音）；开启但无可用来源 → 仍不显示麦克风，设置页提示如何配置来源（「高级设置」填写自备 Key、开通高级教师或下载本地模型）。
  - 本地模型下载不会自动打开语音开关；清空账号/Pro 后已下载的本地模型仍保留并按优先级成为来源；来源在开始录音时固定，中途来源状态变化不会换源。
- **Pro 语音可用条件**：`proVoiceAvailable = Pro 有效（proState.active）且本机 ProStore 存在 Pro 凭证`；实际选中 Pro 来源还要求语音输入总开关开启（关闭时为 `NONE`）。未登录/未开通/已过期/无本机凭证时不会选择 Pro 来源（有自备 Key 用自备 Key，否则回退本地模型或隐藏麦克风）。Pro 语音只影响语音来源选择，不改变模型服务设置。
- **界面文案**（设置页当前来源）：
  - Pro：`当前使用：理阶 Pro 语音（经发布者代理转写，单次最长 60 秒，计入 Pro 请求额度）。`
  - 自备 Key：`当前使用：自备 DeepSeek 语音识别 Key（直连 DeepSeek 云端，按量计费，单次最长 120 秒）。`
  - 本地：`当前使用：本地语音模型 SenseVoiceSmall（离线识别，录音不上传，单次最长 120 秒）。`
  - 聊天输入栏麦克风：Pro 为「语音输入（理阶 Pro 语音）」；自备 Key 为「语音输入（DeepSeek 云端识别）」；本地为「语音输入（本地离线识别）」；无来源时不显示。

### 8.2 客户端请求与响应

| 项目 | 约定 |
| --- | --- |
| 端点 | `POST {SUPABASE_URL}/functions/v1/pro-llm/v1/tools/asr`（`ProTier.ASR_PATH`）；`ProAsrClient` 使用当前构建的 `SupabaseConfig` 规范化 URL，未配置时本地失败、不发请求；不会发往 DeepSeek 直连地址 |
| 鉴权 | `Authorization: Bearer <Pro 凭证>`；`Accept: application/json`。不携带自备 Key、`settings.apiKey` 或 Supabase 用户 access token |
| 请求体 | `multipart/form-data`，客户端唯一字段 `file`（`audio/wav`，文件名清理为安全短名）；服务端仅读取恰好 1 个 `file` 文件项，其他字段忽略；缺/多 `file`、`file` 为文本、坏 multipart → 400 `pro_invalid_request` |
| 音频 | 16 kHz、单声道、PCM16 WAV（RIFF/WAVE，44 字节头）；单次 ≤60 秒、≤8 MiB；不做转码（mp3/opus/m4a、其他采样率/声道/位深均不接受）。客户端上传前用 `WavEncoder.inspect` 校验格式/大小，并本地拦截 >60 秒（60.0 秒允许） |
| 成功响应 | `200` + `{"text":"...","duration_ms":...}`；客户端 `trim()` 后只追加到当前会话输入框草稿（`VoiceText.append`），不自动发送；空 `text` 提示「没有识别到语音内容，请靠近麦克风再试一次。」；`duration_ms` 为服务端按 WAV `data` 实际字节向下取整（`floor(bytes*1000/32000)`），不采用上游字段 |
| 错误响应 | `{"error":{"message":"中文可读信息","type":"lijie_pro","code":"..."}}`；客户端优先展示服务端中文 `message`，无 `message` 或网络异常时按状态/异常类型给中文回退（400/401/403/404/408/413/429/5xx 等）；401/403/413/429/5xx 不沿用 DeepSeek 直连的 Key/余额文案 |
| 超时 | 客户端总超时 **60 秒**（`DEFAULT_TIMEOUT_MS`；连接上限 10 秒，写/读/callTimeout 均 60 秒）；服务端上游单次超时 45 秒（`PRO_ASR_TIMEOUT_MS`） |
| 重试 | 客户端 `retryOnConnectionFailure(false)`，任何失败**不自动重试**、无流式；取消时 `call.cancel()`；服务端对上游也**只调用一次、不重试、无幂等键** |
| 录音 | `AndroidVoiceRecorder`（`AudioRecord`）只暂存在内存、不落盘；Pro 来源录音上限 **60 秒**（到上限自动停止并开始识别；自备 Key/本地为 120 秒）；识别失败/取消不写草稿 |

### 8.3 服务端限额、记账与隐私（与客户端约定一致）

- **端点与部署**：`pro-llm` 的 `/v1/tools/asr`（2027-01-01 部署，`pro-llm` version 2）；复用 `PRO_LLM_API_KEY`，不新增 Secret。SQL：`supabase/pro-asr-quota.sql`（幂等；`pro_usage.asr_requests` 列与非负约束、`consume_pro_asr_quota` 原子消耗 RPC，仅 `service_role` 可执行；内容已并入 `pro-proxy.sql`）。`pro_plans` 与 `get_pro_status` 结构不变；`pro-account` 不返回语音次数。
- **处理顺序**：路由/方法（405 在鉴权前）→ `ljpro_` 鉴权（401）→ Pro 状态（403）→ 服务配置（503）→ 现有用户额度（429）→ 全局月额度（429）→ 解析/校验请求（400/413，**不扣额度**）→ `consume_pro_asr_quota` 原子消耗 1 次语音（用尽 429）→ `record_pro_usage` 记 1 次 Pro 请求（tokens 0）→ 单次调用上游 → 返回。400/413/401/403/429/503 等被拒请求不扣语音次数、不记请求。
- **额度与计数**：语音 **300 次 / 30 天**（`PRO_ASR_PERIOD_LIMIT`，独立计数 `pro_usage.asr_requests`，与当前 entitlement 周期同一行；不写入 `pro_plans`）；每次已接受 ASR 同时计入现有 Pro 请求额度 1 次（`pro_usage.requests +1`、tokens 0），占用 1,500 次/30 天请求额度与全局 5,000 请求/月预算。客户端不展示剩余语音次数（`pro-account`/`get_pro_status` 不返回）。
- **不退款、不重试**：通过校验并消耗语音次数的请求，无论上游成功、失败、超时还是响应无效，均计 1 次语音 + 1 次 Pro 请求，**不退还、不自动重试**；客户端中断/超时也不回滚服务端已消耗计数；重试会再次计数并再次调用上游。
- **错误映射**：上游任何非 2xx（含 429）统一映射 502 `pro_asr_upstream_failed`；连接失败/非 JSON/缺字符串 `text` 502；上游超时 504 `pro_asr_upstream_timeout`；上游错误正文不回传、不记录。`text` 做 `trim()`；上游返回空文本时仍为 200（`text=""`），由客户端提示未识别到语音。
- **服务端不存音频/文本**：不保存/不记录音频字节、客户端文件名、转写文本、上游响应正文与上游错误正文；只记录元数据（用户假名哈希、时长、次数、HTTP 状态、错误类别、耗时等）。音频会上传给 DeepSeek ASR，受 DeepSeek 条款与数据留存政策约束；应用侧录音不落盘、不写日志，识别文本仅进入输入框草稿。
- **并发与限流**：语音次数由 `consume_pro_asr_quota` 行锁原子保证不超发（后端实测 299→300 的 8 并发：1×200 + 7×429 `pro_asr_quota_exhausted`，DB `asr_requests=300`、`requests=1`）；现有用户/全局请求额度仍是发送前检查（非预扣），并发在途请求可能小幅超限（与 chat 相同）；无 IP/设备级限流。

### 8.4 验证与限制

- 自动化与后端验证见 §6.1；模拟器真实调用与开关验收见 §6.2 第 11 项；限制见 §7。
- 未在实体真机/模拟器完成真实麦克风录音（用预录 WAV + debug 自测 APK 验证，录音代码有单测）；后端 ASR 上游 502/504、60 秒整真实识别、8 MiB 整文件边界、空 `text` 响应未真实触发（详见桌面仓库 `docs/pro-tier.md` §7）。

## 9. 相关文档

- [免费体验（Android）](FREE_TIER.md)
- [账号、云同步与保险库](ACCOUNT_SYNC_ANDROID.md)
- [桌面仓库 Pro 后端文档](https://github.com/M-Y-chen/learnharness/blob/main/docs/pro-tier.md)（含 Pro 语音 `/tools/asr` 与 79/79 实测）
- [桌面仓库 Pro ASR SQL](https://github.com/M-Y-chen/learnharness/blob/main/supabase/pro-asr-quota.sql)
- [第三方组件与许可说明](THIRD_PARTY_LICENSES.md)（sherpa-onnx / ONNX Runtime / SenseVoiceSmall 模型、DeepSeek ASR 与 Pro 语音代理）
- [1.9.5-preview 预览说明](PREVIEW_1.9.5.md)（已发布预发布，2027-01-01）
- [README](../README.md)（1.9.5 语音输入、来源与本地模型）
- [1.5.0-preview 预览说明](PREVIEW_1.5.0.md)
