# 理阶 Pro（Android）— 发布者托管的 DeepSeek 高级模型

> 状态：2026-12-30 · `1.9.0-preview`（versionCode 10）· **未正式发布**。
> 1.5.0-preview 落地 Pro 客户端与真实联调；1.6.0-preview 做 UI/交互重构（对话优先入口、隐藏菜单、题卡居中）；1.7.0-preview 把设置里的 Pro 改名为「高级教师」，Pro 状态/额度/兑换码/切回与自定义模型统一收进「设置 → 高级设置」；1.8.0-preview 新增发现首页、知识云图/框图与三主入口，未改 Pro 客户端/后端/额度/协议；1.9.0-preview 新增「AI 根据知识云图生成发现卡」，**未改 Pro 客户端/后端/额度/协议**，用同一 Pro 聊天补全调用生成 3 批 AI 卡（另 2 次失败重试、5 次直接诊断探针；用量更新见 §6.2 第 10 项）。Pro 后端、额度与协议未改；1.7.0 的实测补充见 §6.2 第 8 项。
> 支付尚未接入；当前以**兑换码内测**开通，按账号绑定、按 30 天滚动周期限额。
> 服务端实现、部署、额度与实测见桌面仓库 [`docs/pro-tier.md`](https://github.com/M-Y-chen/learnharness/blob/main/docs/pro-tier.md) 与 [`supabase/`](https://github.com/M-Y-chen/learnharness/tree/main/supabase)。

## 1. 与免费体验 / 自带 Key 的关系

| 档位 | 模型 | 谁付 API 成本 | 客户端配置 | 说明 |
| --- | --- | --- | --- | --- |
| 免费体验 | 智谱 GLM-4.5-Flash（经发布者 `free-llm` 代理，每日限额） | 发布者 | 新安装自动配置（CUSTOM + 代理 Base URL + 空 API Key） | 1.3.0 起保留，未改动 |
| 理阶 Pro | DeepSeek `deepseek-v4-pro`（经发布者 `pro-llm` 代理，按账号额度） | 发布者（内测由发布者承担） | 账号兑换/开通后切换到 Pro 设置；Pro 凭证保存在独立 ProStore | 1.5.0-preview 新增；需登录账号 |
| 自带 Key（BYOK） | 用户自选的 OpenAI 兼容服务 | 用户 | 服务商预设 + Base URL + API Key | 始终免费保留；与 Pro 互不覆盖：启用 Pro 前会保存 BYOK 设置作为回退 |

Pro 的启用只改变当前模型服务设置，不会删除或改写用户的 BYOK Key、免费体验配置或账号数据；切回原设置时恢复 ProStore 中保存的回退快照。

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

> Pro 只影响模型服务设置，不影响本地会话、知识要点、复习队列与免费体验配置。

## 3. 客户端实现位置

| 文件 | 职责 |
| --- | --- |
| `domain/ProTier.kt` | Pro 模型常量（`deepseek-v4-pro`）、Base URL/账号接口路径、`isProBaseUrl`/`isPro(settings)`、受管设置构造 |
| `data/store/ProStore.kt` | 接口 + `SharedPreferencesProStore`（私有 `qingxue_pro`）+ `InMemoryProStore`；保存 Pro 凭证与启用 Pro 前的模型设置回退快照 |
| `account/ProModels.kt` | `ProLimits`/`ProUsage`/`ProStatus`（与 `pro-account` JSON 对齐）与 `ProUiState` |
| `account/ProApi.kt` | `ProService` 接口 + `ProApi`（`pro-account` GET/POST；Bearer 用户 access token + apikey anon key；401 标记 `authExpired` 交给账号刷新重试） |
| `account/ProAuth.kt` | ProManager 依赖的登录态/认证调用接口；`AccountManager` 实现（`withAccessToken` 复用 401 刷新一次逻辑） |
| `account/ProManager.kt` | 状态机：登录后刷新状态、兑换、获取凭证/启用、切回、退出清理；保存回退快照；生成 Pro 设置 |
| `network/OpenAiClient.kt` | 请求时若 Base URL 是受管 Pro 地址，则使用注入的 Pro 凭证（而非 `settings.apiKey`）；普通 Base URL 绝不使用 Pro 凭证 |
| `AppContainer.kt` | 创建共享 `proStore`；构造 `OpenAiClient` 时仅对当前构建配置的 Supabase Pro 地址注入凭证（精确匹配，防误发到其它主机） |
| `ui/MainViewModel.kt` | 创建 `ProManager`、暴露 `proState` 与 `refreshPro/redeemPro/useProModel/stopProModel/useFreeModel`；清空数据/换号时 `reset()` |
| `ui/components/ProSection.kt` | 高级设置里的「高级教师」卡片（状态、额度条、兑换、启用/切回、获取凭证、错误/提示；保留 Pro 套餐名） |
| `ui/screens/SettingsScreen.kt` | 主设置显示老师选择 + 高级设置入口；高级设置挂载 ProSection 与自定义老师表单；Pro 设置下隐藏 API Key 输入并显示「高级教师凭证由账号管理」 |
| `ui/screens/LandingScreen.kt` | 入口只显示老师名称与发布者代理披露（高级教师 · 经发布者代理（内测）），不显示模型名 |
| `ui/LearnHarnessApp.kt` | 收集 Pro 状态；进入设置页且已登录时刷新一次；传递 `usingProTier`、Pro/免费切换回调；抽屉底部显示当前老师 |
| `account/ProManager.kt` | 新增 `useFree()`：明确切到免费体验，保留权益/凭证/回退快照；切换提示改为高级教师/初级教师 |
| `network/ApiErrors.kt` | 对高级教师（Pro）的 401/403/429/503 给出专用中文引导；设置路径改为「设置 → 高级设置」；免费体验 429 保留并指向高级设置 |

## 4. 网络与安全边界

- **Pro 凭证**：`pro-account` 兑换/签发得到的 `ljpro_<64 hex>` 只保存在本机私有 `SharedPreferences: qingxue_pro`；不进入 `qingxue_settings`、`ModelSettings.apiKey`、账号云同步的 `android.settings` 或 API Key 保险库。
- **精确注入**：`OpenAiClient` 仅当 Base URL 以 `/functions/v1/pro-llm/v1` 结尾时才向 `proTokenProvider` 询问凭证；`AppContainer` 的 provider 再要求 Base URL 与当前构建配置的 `Supabase URL + Pro PATH` 完全一致。用户把 Base URL 改成其它主机时，Pro 凭证不会随之发送。
- **Pro 代理鉴权**：`pro-llm` 使用 Pro 凭证的 SHA-256 查表，不依赖可伪造的安装 ID；Pro 代理不持有/不记录用户密码、Supabase access token 或明文 Pro 凭证。
- **上游 Key**：DeepSeek Key 只在 Supabase Secrets（`PRO_LLM_API_KEY`）；客户端与 APK 不包含。
- **数据流**：Pro 请求经发布者托管的 `pro-llm` 转发给 DeepSeek，上游会收到完整对话上下文/系统提示/题卡/要点参考；代理记录每次请求的 token 用量（输入、缓存命中、输出、推理 token）用于额度统计与计费核对，**不保存对话正文**。不要发送敏感信息。
- **撤销**：退出登录/会话失效/清空本地数据/换号时清除本机凭证；服务端撤销/额度由管理员控制。Pro 凭证与 BYOK API Key 一样保存在本机私有存储（未额外加密），请保护设备。
- **BYOK 不受影响**：Pro 设置使用空 `apiKey`，`onLocalSettingsSaved` 不会把 Pro 凭证写入 `CUSTOM_OPENAI_API_KEY` 保险库；用户原有自定义 Key 在回退快照中保留。

## 5. 初始额度与上限（内测，可服务端调整）

以下为 `pro_plans` 初始行与函数默认值；**客户端不硬编码**，全部从 `pro-account`/`pro-llm` 读取或由服务端执行。实测量见桌面仓库 `docs/pro-tier.md`，可能在本预览后调整：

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

证据（仓库外）：`F:\Study\qingxue-work\free-llm\`：`android-1.5.0-preview-settings-pro-signedout.png`、`...-loggedin-inactive.png`、`android-1.5.0-preview-pro-redeemed.png`、`android-1.5.0-preview-settings-pro-usage.png`、`android-1.5.0-preview-pro-stopped.png`、`android-1.5.0-preview-pro-reenabled.png`、`pro-session2-progress.png`、`pro-session2-feedback.png`、`android-1.5.0-preview-chat-avatar.png`、`pro-backend-smoke.json`。

**未验证/限制**：未做完整一节学习（只完成 2 个回合）；未做实体真机、弱网、长会话（>100K 输入）、大额度打满、真实上游 429/5xx/超时、支付回调/退款/自动续费；未做并发压测。正式发布前需补。

### 6.3 成本实测摘要

按 DeepSeek 官方价（2026-12-29）与请求时段（北京时间周二 23:54–23:57，空闲）：

- 账号 B 3 次请求模型成本 ≈ **¥0.054**（若全按高峰 ≈ ¥0.108）；单次 ≈ ¥0.015–0.019（空闲）/ ¥0.031–0.038（高峰）。
- 输出/推理 token 是主要成本：A 账号样本 `reasoning_tokens=840 / completion_tokens=927`（90.6%）。
- 多轮缓存命中：第 3 次 1,280 / 1,951 输入 token（65.6%）。
- 按当前样本外推，一次完整学习（10–20 次调用）约 ¥0.2–0.7（空闲）/ ¥0.4–1.4（高峰）；当前 ¥29/30 天、2M+300K 额度在内测样本下偏安全、有毛利，但样本少且未完成完整会话，需 2–4 周真实数据校准（可能下调价格或增加额度/权益，或降低默认思考强度）。完整情景与公式见仓库外 `F:\Study\qingxue-work\free-llm\PRO-COST-MODEL.md`。

## 7. 已知限制与后续

- **支付未接入**：只能兑换码内测；没有订阅、自动续费、退款、发票与商店结算。正式商业化前需接 Google Play Billing / 国内商店 IAP，处理价格公示、自动续费告知、退款与消费者权益，并核算分成/税费。
- **内测兑换码**：单次、有有效期；由发布者/管理员生成与发放；不是最终购买凭证。后续可加管理端/兑换记录、限制同一账号重复兑换等。
- **额度口径**：输入 token 为上游 `prompt_tokens`（含缓存命中）；输出含思考模式推理 token；实际计费以 DeepSeek 账单为准。缓存命中会影响实际成本但当前额度按全部输入 token 计，后续可按成本加权或单独计价。
- **中断/缺失 usage**：流式在客户端中断或上游未返回 usage 时使用估算记账；可能与上游账单有少量差异，需在正式收费前对账。
- **账号依赖**：Pro 需要登录；验证码/邮箱确认、忘记密码由现有 Supabase Auth 与账号页支持。若账号服务未配置，设置页显示「账号服务未配置」，Pro 不可用，本地/免费/BYOK 不受影响。
- **品牌临时性**：「理阶」为临时品牌（未做正式商标检索/注册）；正式商业化前需完成 9/41/42/38 类检索与注册。图标/名称变更不影响 Pro 实现（模型 ID、技术标识不变）。
- **服务端上游 Key**：当前内测使用发布者已有的 DeepSeek Key（由发布者环境配置）；正式上线前建议改用专用 Key、设置 DeepSeek 账户预算/告警并定期轮换。
- **未做**：实体真机；国内商店/Google Play 审核；生成式 AI 备案/内容审核/未成年人保护等合规；Pro 的 P0 合规整改（AGPL 源码链接现已补本项目链接，但桌面/第三方 notices/JLaTeXMath 等仍在清单）；跨端 Pro（本轮仅 Android）。
- **未验证**：DeepSeek 长时间高并发/限流、上游 `deepseek-v4-pro` 版本变化、真实支付回调、退款/对账；Pro 的隐私文案需律师/合规确认。

## 8. 相关文档

- [免费体验（Android）](FREE_TIER.md)
- [账号、云同步与保险库](ACCOUNT_SYNC_ANDROID.md)
- [桌面仓库 Pro 后端文档](https://github.com/M-Y-chen/learnharness/blob/main/docs/pro-tier.md)
- [1.5.0-preview 预览说明](PREVIEW_1.5.0.md)
