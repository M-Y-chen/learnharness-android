# 免费体验模型（Android，发布者代理）

> 版本：Android 1.3.0（2026-12-29）· 桌面端同源实现见 [桌面端 free-tier 文档](https://github.com/M-Y-chen/learnharness/blob/main/docs/free-tier.md)。
>
> **1.5.0-preview 更新（未正式发布）**：免费体验代理、模型与限额（50/150/1000）**未改动**；首页提示压缩为开始按钮下方一行小字「免费体验 · 智谱 GLM（经发布者代理，每日限额）」。新增需要登录账号的 **理阶 Pro**（DeepSeek `deepseek-v4-pro`，发布者 Pro 代理，内测兑换码）——Pro 生效时首页改为显示 Pro 提示，额度/切回/隐私见 [docs/PRO_ANDROID.md](PRO_ANDROID.md)。下文描述 1.3.0 的旧首页提示条与设置页文案，其余语义仍适用。
>
> **1.6.0-preview 更新（未正式发布）**：免费体验代理、模型与限额**未改动**。原「开始按钮下方提示」改为新入口对话框下方一行小字（并在隐藏菜单底部显示当前模型）；未配置、已有 BYOK、切回原设置与 Pro 优先级逻辑不变。入口见「隐藏菜单」，说明见 [docs/PREVIEW_1.6.0.md](PREVIEW_1.6.0.md)。
>
> **1.7.0-preview 更新（未正式发布）**：免费体验在 UI 中改称 **「初级教师」**。设置首页只显示初级教师/高级教师的选择；服务商预设、Base URL、API Key、语音 Key、连接测试与详细说明在「设置 → 高级设置」；入口与隐藏菜单的免费披露改为「初级教师 · 免费体验（经发布者代理，每日限额）」，不再显示底层模型名。代理、模型、限额（50/150/1000）未改动。主设置点初级教师会调用 `useFree()` 明确切到免费体验（保留高级教师权益与独立语音 Key）。详见 [docs/PREVIEW_1.7.0.md](PREVIEW_1.7.0.md)。
>
> **1.8.0-preview 更新（未正式发布）**：新增发现首页、知识云图/框图与三主入口（发现/云图/对话）；**免费体验代理、模型、限额（50/150/1000）、自动启用与 `useFree()` 逻辑均未改动**。本轮真机实测使用高级教师/Pro（真实 5 次请求），未向免费代理发请求；发现页推荐与云图全部在本机完成，不调用任何模型服务。入口披露仍为「初级教师 · 免费体验（经发布者代理，每日限额）」；发现页默认首页不显示老师披露，切到「对话」时仍在输入框下方显示。详见 [docs/PREVIEW_1.8.0.md](PREVIEW_1.8.0.md)。
>
> **1.9.0-preview 更新（未正式发布）**：发现默认「AI 推荐」改为由**当前老师**根据知识云图生成 AI 卡（每批 4 张）；**免费体验代理、模型、限额（50/150/1000）、自动启用与 `useFree()` 逻辑均未改动**。若当前老师是**初级教师（免费体验）**，进入发现时的自动生成/手动「换一批」/方向生成同样会调用当前老师，**每成功或失败的一批占用 1 次免费模型请求额度**；自动触发条件为没有 AI 卡、学习上下文变化或距上次成功 ≥ 24 小时，失败后同一上下文 10 分钟内不自动重试（手动不受限）。方向弹窗会说明「使用当前老师、消耗 1 次模型请求」以及会发送的云图/兴趣上下文；免费体验的每日限额与隐私边界不变，但用户可能在没有聊天的情况下因 AI 推荐消耗部分免费额度。**本轮真实 AI 生成仅用高级教师/Pro 联调（未向免费代理发 AI 生成请求）**；免费模型对 JSON 格式的遵循度/延迟未验证，失败时会回退基础卡/旧卡并提示。详见 [docs/PREVIEW_1.9.0.md](PREVIEW_1.9.0.md)。

## 用户行为

- **新安装**（`savedAt == 0`）且构建包含发布者 Supabase 项目地址时，自动启用「免费体验」：无需填 API Key、无需登录。1.7.0-preview 起主设置把它显示为 **初级教师（免费）**；高级设置里的服务预设为「自定义」，界面标注「初级教师（免费体验）」；入口对话框下方提示限额。
- **已有设置**（包括用户自己的服务商/Key/自定义端点）永不覆盖；未配置服务的老用户可在设置→服务商中选择自己的 Key，或清除/复位后按新安装处理。测试注入空 Supabase URL 时不触发默认启用。
- 免费体验当前上游为**智谱 GLM-4.5-Flash**（免费、支持工具调用；以智谱当时条款为准）；Android 请求经发布者 Supabase Edge Function `free-llm` 转发。客户端只持有公开代理地址与随机安装 ID，不持有上游 Key。
- 模型 ID 固定为 `glm-4.5-flash`；服务端可切换上游模型（客户端不感知上游 Key）。用户可随时切换为 DeepSeek/通义/Kimi/智谱/OpenAI/自定义服务并填写自己的 Key。
- 1.6.0 起入口显示「初级教师 · 免费体验（经发布者代理，每日限额）」；1.7.0 起不再在入口展示「智谱 GLM」模型名（详细模型信息在设置 → 高级设置）。

## 默认启用与数据

- 实现：`domain/FreeTier.kt` 生成 32 位随机安装 ID 与代理 Base URL（`<SUPABASE_URL>/functions/v1/free-llm/v1/dev/<installId>`）；`ui/MainViewModel.kt` 在初始化加载设置时，仅当 `savedAt == 0` 且 `SupabaseConfig.fromBuildConfig().url` 有效才写入 `CUSTOM` provider、空 API Key、模型 `glm-4.5-flash`、`savedAt=now`。`FreeTierTest` 与 `MainViewModelReviewTest` 覆盖新安装种子与已有设置不覆盖。
- 后端/限额/隐私边界与桌面完全一致：默认每设备 50 次、每 IP 150 次、全局 1000 次模型请求/天（北京时间；可调），超额返回 429 并提示改用自带 Key；代理不保存对话内容；限额表只存加盐哈希，保留最近 8 个自然日（每次请求清理 7 天前的计数）；上游智谱会收到完整上下文。计数覆盖每个 `POST .../chat/completions`（包括格式错误被拒的请求）；`/models` 与 404 路由不计数。Android 1.3.0 对免费体验 429 的错误前缀为「今日免费体验额度已用完（HTTP 429），请在「设置」配置自己的 API Key 继续使用。」并附服务端信息（`ApiErrors.fromHttp` 仅在服务端摘要含「免费体验」或 `Free usage limit` 时使用该前缀，仍保留原有 429 文案给其他服务商）。
- 隐私说明（设置页）与首页提示已按免费体验更新：免费体验时请求不再由本机直连模型服务商，而会经发布者代理转发给智谱；代理不保存正文。不要发送敏感信息。
- 现有 Android 账号/同步/复习功能不受影响：`provider=CUSTOM` 与基础 URL 会按既有 `android.settings` 规则同步；上游 Key 不在客户端/同步数据中。**注意**：若同账号另一台设备经同步采用了免费体验配置，两台设备会共享同一安装 ID 的设备限额（50 次/天）并一起显示免费体验；需要独立额度时可在该设备改用自带 Key 或清空本地数据/重置设置。免费体验的 API Key 为空，不涉及明文 Key 同步。

## 后端部署与验证

代理源码、限额 SQL、Secrets、测试与限制见桌面仓库 [docs/free-tier.md](https://github.com/M-Y-chen/learnharness/blob/main/docs/free-tier.md) 及 `supabase/functions/free-llm/index.ts`、`supabase/free-llm-quota.sql`。

Android 真实验证（2026-12-29，Android 16 模拟器，最终已签名 `LearnHarness-unofficial-1.3.0-release.apk`）：

- **自动化**：`gradle :app:testDebugUnitTest :app:assembleRelease` → BUILD SUCCESSFUL；**620 tests / 0 failures / 0 errors / 2 skipped**（53 suites；2 skipped 仍为 Windows 宿主 Robolectric + FileProvider 路径限制）。新增：`FreeTierTest` 4 项、`MainViewModelReviewTest` 新安装默认种子/已有设置不覆盖 2 项、`ApiHelpersTest` 免费体验 429 提示 1 项；`SettingsScreenTest` 更新隐私文案与版本断言。
- **全新安装（先卸载旧包）**：自动写入 `provider=CUSTOM`、免费代理 Base URL、`model=glm-4.5-flash`、`apiKey=""`、`savedAt>0`；首页显示「免费体验已启用（智谱 GLM，经发布者代理）· 每日有限额；可在设置中改用你自己的 Key。」，无「尚未配置模型服务」阻塞；设置页显示「免费体验（发布者代理）」、顶部免费体验/代理说明、带随机安装 ID 的代理 Base URL、模型 `glm-4.5-flash`，API Key 为空（占位提示仅免费体验使用）；隐私说明显示「应用只与你配置的模型服务地址（或默认「免费体验」的发布者代理转发服务）…免费体验代理只保存加盐哈希后的限额计数，不保存对话内容。」；关于显示「版本 1.3.0（4）」。
- **真实 GLM-4.5-Flash 学习会话**：新安装直接开始学习 → 生成可解析的 `lh-question` 单选题卡并显示「思考过程」「单选题 题号 q1」「知识点：极限基本概念」「我的思路（可选）」「提交答案」等原生题卡元素（本轮真实输出为极限计算单选题）。GLM-4-Flash 曾因 JSON 中 LaTeX 反斜杠未转义导致结构化题卡异常（「结构化内容格式异常」），故上游改用 GLM-4.5-Flash。
- **切换自带 Key**：在设置中选 DeepSeek 预设、填测试用假 Key 并保存 → 提示「设置已保存」，顶部说明恢复为「所有请求从本机直接发送…发布者代理仅在「免费体验」开启时参与转发」，首页免费提示消失；`am force-stop` 后冷启动 → 仍为 DeepSeek + 已保存的 Key（掩码显示），未被免费体验覆盖。**未调用真实 DeepSeek 验证该假 Key 的连接。**
- **跨版本升级**：卸载后安装 v1.2.0 发布包并在设置中保存 DeepSeek 假 Key → `adb install -r` 覆盖安装 v1.3.0 发布包成功；启动后首页无免费提示，设置仍为 DeepSeek + 原 Key，未启用免费体验。说明已有 BYOK 配置在真实覆盖升级中保留；新安装/从未保存设置才默认免费。
- **后端/限额实测**：Edge Function 真实 GLM-4.5-Flash 探针（`/models`、非流式正文、工具调用、SSE 81 chunk）、50/150/1000 三层边界与 429、并发原子计数、7 天前计数清理、anon 权限拒绝等 **28/28 项通过**；测试后 `free_llm_usage` 清零。详见桌面仓库 `docs/free-tier.md` §6 与 `free-llm/quota-test-results.json`（仓库外证据）。
- **未验证**：真实模型的高难度题量/难度遵循度、真实 DeepSeek 连接（切换测试用假 Key）、实体真机、代理滥用压测；免费模型受智谱条款、额度与 Supabase 墙钟限制，长期政策不保证。
