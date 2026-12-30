# 理阶（Android）— 基于 LearnHarness 的非官方社区中文二创版

> 一步一步，把知识真正学会。

> **1.7.0-preview（未正式发布，versionCode 8）**：设置更简单——模型服务改成具象的 **「初级教师（免费体验）/ 高级教师（理阶 Pro）」**，入口与菜单只显示老师名称；**输入输出 tokens、请求次数、兑换码、Base URL、API Key、语音 Key、连接测试与细节说明全部收进「设置 → 高级设置」**，普通使用无需打开。1.6.0-preview 的**对话优先入口**（启动只有「你想学什么？」+ 对话框、首轮对话确认目标后再摸底）、隐藏菜单与题卡居中保留；临时品牌「理阶」、原创「阶光」图标、发布者托管的 **理阶 Pro（DeepSeek `deepseek-v4-pro`）** 内测保留（需登录账号；支付尚未接入，当前用兑换码开通）。最近正式发布仍为 **1.3.0**。完整说明见 [docs/PREVIEW_1.7.0.md](docs/PREVIEW_1.7.0.md)、[docs/PREVIEW_1.6.0.md](docs/PREVIEW_1.6.0.md)、[docs/PREVIEW_1.5.0.md](docs/PREVIEW_1.5.0.md) 与 [docs/PRO_ANDROID.md](docs/PRO_ANDROID.md)。
>
> 本 README 顶部、入口/会话/导航、设置分层与 Pro 相关说明已更新到 1.7.0-preview；其余章节的部分措辞仍是 1.3.0 发布时的历史描述（例如旧首页布局、旧品牌/图标），入口、导航、会话布局、老师选择与 Pro 以顶部说明和 `docs/PREVIEW_1.7.0.md`、`docs/PREVIEW_1.6.0.md`、`docs/PRO_ANDROID.md` 为准。

「理阶」是一个**本地优先、无遥测**的安卓学习应用：**新安装默认启用发布者提供的「免费体验」模型（智谱 GLM-4.5-Flash，无需填写 API Key；经发布者 Supabase 代理转发，按设备/IP/全局每日限额）**；登录账号后可用兑换码开通 **理阶 Pro（DeepSeek `deepseek-v4-pro`，经发布者 Pro 代理，按账号 30 天周期限额；内测中，支付未接入）**；也可配置自己的 OpenAI 兼容模型服务（DeepSeek、通义千问、Kimi、智谱 GLM、硅基流动、OpenAI 或任意自定义端点）。进入后先说出想学的内容，通过第一次对话确认目标与基础，AI 教练再摸底、制定学习计划、分步讲解、用**原生题卡**检查理解、给出反馈，并在课程节点自动整理**知识要点**。以往的学习对话与复习收在左上角隐藏菜单；也可以基于已学要点或自定义主题进行**练习**；支持按知识点配置**出题设置**（题量与难度），并按 **FSRS-6** 排期进行**复习**（日历/时钟、本地通知提醒、`.ics` 导出）；还可选开启**应用内 DeepSeek 云端语音输入**、**自建 Supabase 账号云同步**（复习队列与出题设置随账号跨端同步）、**跨端只读云端会话**与**端到端加密 API Key 保险库**。

- **显示名**：理阶（**临时品牌**；正式商用前需做 9/41/42/38 类商标检索/注册，若冲突再调整；应用 label、加载页、入口页、关于页与 `.ics` 分享文案统一使用）。`LearnHarness` 只在「关于」与文档中作为上游事实性署名。
- **官网**：<https://m-y-chen.github.io/>（产品介绍、界面预览、下载与账号注册/登录；与 App 账号互通）。**官网尚未同步「理阶」品牌与 Pro，仍为旧品牌页面。**
- **版本**：`1.7.0-preview`（versionCode 8；**未正式发布**；最近正式发布为 `1.3.0` / versionCode 4；v1.2.0 为 versionCode 3，v1.1.0 为 versionCode 2）
- **应用标识**：`com.mychen.qingxue`（applicationId；保留既有 v1.1.0/v1.2.0 安装/数据，1.3.0 在同一 applicationId 上覆盖升级，并与 v1.0.0 独立共存）；namespace / 代码包保留 `com.mychen.learnharness`（内部标识）
- **系统要求**：Android 8.0+（minSdk 26）；compileSdk / targetSdk 36
- **许可**：GNU AGPL-3.0（见 [LICENSE](LICENSE)）
- **可选云服务与默认免费体验**：账号/云同步需你或发布者自建 Supabase 项目（`SUPABASE_URL` + anon/publishable key）；未配置时账号功能显示「未配置」，本地功能全部照常。应用内语音需 DeepSeek Key。详见 [账号、云同步与保险库说明](docs/ACCOUNT_SYNC_ANDROID.md)。**免费体验**是发布者自费提供的默认限免额度（非上游官方服务、不承诺 SLA）：正式发布包在构建时包含发布者 Supabase 项目 URL，新安装/从未保存过设置时自动启用；上游 Key 不在客户端；代理不保存对话正文，但智谱会收到完整上下文。详见 [docs/FREE_TIER.md](docs/FREE_TIER.md)。
- **理阶 Pro（1.5.0-preview 内测）**：需登录账号；当前用兑换码开通（支付/订阅尚未接入）；模型 `deepseek-v4-pro`（发布者 `pro-llm` 代理转发至 DeepSeek），按 30 天滚动周期限额（输入/输出 tokens + 请求次数，初始 2,000,000 / 300,000 / 1,500，可由服务端调整）；Pro 凭证保存于本机独立 `qingxue_pro`，不进入设置云同步/API Key 保险库；不覆盖 BYOK 与免费体验。详见 [docs/PRO_ANDROID.md](docs/PRO_ANDROID.md)。
- **性质**：**非官方社区中文二创版**。本二创版基于 Amos Blomqvist 的 [LearnHarness](https://github.com/amosblomqvist/learnharness)（AGPL-3.0）独立实现，与上游项目没有隶属关系，也未获得其背书；上游 LearnHarness 的名称、图标与官方发布归其作者所有。本二创版不是上游官方发布。
- **图标**：原创「阶光」（深靛渐变底 + 白色三级台阶 + 琥珀光点）；启动页底色为深靛 `#1B174B`。上游 LearnHarness 的螺旋图标不再用于本应用图标/商店素材；上游名称、图标与官方发布归其作者所有。官方发布请以 Amos Blomqvist 的上游仓库/渠道为准。

> 这是社区第三方安卓客户端，不是上游官方 App。本仓库不包含遥测、广告、自动更新或通用的数据导入/导出（复习计划的 `.ics` 快照导出除外）；账号与云同步为可选功能，只在你主动登录后连接你/发布者自建的 Supabase 项目。**免费体验（默认启用，可随时在设置中改用你自己的 Key）会经发布者托管的 Supabase Edge Function `free-llm` 代理转发给智谱 GLM-4.5-Flash**；代理不保存对话内容，且不要求登录。
>
> **名称与技术标识（保留不变）**：本二创版在 1.5.0-preview 中临时启用「理阶」显示名与原创「阶光」图标（`LearnHarness` 仅作关于页中的上游事实性署名；曾用显示名「轻学 Qingxue」与上游名称/图标均不再作为当前产品品牌）；为保留现有安装数据并与旧版共存，技术身份保持不变：applicationId `com.mychen.qingxue`、namespace/代码包 `com.mychen.learnharness`、SharedPreferences `qingxue_settings` / `qingxue_account` / `qingxue_vault` / `qingxue_sync_meta` / `qingxue_pro`（Pro 凭证，独立）、数据目录 `filesDir/learnharness-data/`、旧测试账号前缀 `qx-*` 均保留。以上是技术标识/测试数据，不是产品显示名，也不表示本二创版重新使用「轻学/Qingxue」作为品牌；历史 E2E 账号 A/C 与 `qx-e2e-...@example.com` 等测试账号同样只是测试数据，无需随显示名更改。1.2.0 新增的复习状态在 `filesDir/learnharness-data/review/state.json`，提醒调度标记使用 SharedPreferences `review_reminder_local`（仅存「今天是否已提醒」与已调度的稍后条目，不参与同步与备份）。1.3.0 的免费体验不改变这些标识：仅在 `savedAt == 0`（从未保存过设置）且构建包含发布者 Supabase URL 时，才会把 `provider=CUSTOM`、带随机安装 ID 的代理 Base URL、模型 `glm-4.5-flash`、空 API Key 写入既有 `qingxue_settings` 并设置 `savedAt`；已有设置不覆盖。
>
> **与 1.0.0 的关系**：旧版 1.0.0（`com.mychen.learnharness`，显示名「轻学 LearnHarness」）与本二创版（`com.mychen.qingxue`）的 applicationId 不同，**本机数据不会自动迁移**；两者可共存，卸载旧版会删除其数据；如需保留旧数据请在卸载前自行备份。本期不提供数据导入/导出（仅复习计划 `.ics` 快照导出）。
>
> **1.3.0 新增**：默认「免费体验」模型（无需登录、无需填写 API Key；智谱 GLM-4.5-Flash，经发布者 Supabase Edge Function 代理转发）；每设备 50 次 / 每 IP 150 次 / 全局 1000 次模型请求/天（北京时间；可在服务端调整），超额返回 429 并提示改用自带 Key；代理不保存对话正文；首页提示与设置页隐私说明已更新；已有自己的服务商/Key 不受影响。详见 [docs/FREE_TIER.md](docs/FREE_TIER.md)。
>
> **1.7.0-preview 新增（未正式发布）**：设置首页改为「选择老师」——初级教师（免费体验）/ 高级教师（Pro），带「高级设置」子页；高级教师开通/用量/兑换码与自定义老师（Base URL、模型、API Key、语音 Key、连接测试）全部移入高级设置；入口/菜单只显示老师名称，不显示底层模型名；新增明确的「切到初级教师」动作（保留高级教师权益），点高级教师时未开通则进入高级设置。详见 [docs/PREVIEW_1.7.0.md](docs/PREVIEW_1.7.0.md)。
>
> **1.6.0-preview 新增（未正式发布）**：对话优先入口（启动只见「你想学什么？」+ 对话框；发送后首条用户消息即用户原话，首轮只确认/澄清目标与基础，回复后才开始摸底）；移除底部导航，改为左上角隐藏抽屉（新的学习 / 历史对话 / 知识要点 / 复习 / 开始练习 / 本次学习选项 / 设置）；题卡、助手正文与输入栏放入对称居中内容列（最大 720dp）；原「参考已学要点」「本次出题设置」收进「本次学习选项」，练习收进「开始练习」。Pro 后端/额度、免费体验、自带 Key、账号同步协议不变。详见 [docs/PREVIEW_1.6.0.md](docs/PREVIEW_1.6.0.md)。
>
> **1.5.0-preview 新增（未正式发布）**：临时品牌「理阶」+ 原创「阶光」图标；首页简洁版（去大 Logo/slogan/账号入口/空状态，出题设置与最近会话后置，模式切换缩小）；理阶 Pro 内测（账号 + 兑换码，DeepSeek `deepseek-v4-pro`，发布者托管代理，独立 Pro 凭证与回退快照，限额与隐私说明）。详见 [docs/PREVIEW_1.5.0.md](docs/PREVIEW_1.5.0.md)、[docs/PRO_ANDROID.md](docs/PRO_ANDROID.md)。
>
> **1.2.0 新增**：出题设置（全局默认 + 单知识点覆盖 + 本次会话覆盖）、FSRS-6 复习队列与会话、每日提醒/稍后/明天再提醒、`.ics` 导出，以及 `shared.review_item` / `shared.review_settings` 跨端同步；既有 applicationId、`namespace`、本机存储、同步集合与协议保持兼容（新增集合复用现有 `sync_records`/RLS/RPC，无需 Supabase SQL 迁移）。详见 [docs/REVIEW_AND_QUIZ.md](docs/REVIEW_AND_QUIZ.md)；真实限制与验证范围见本文件「已知限制」与「本机验证结果」。

---

## 功能一览

### 0. 免费体验（默认启用）与理阶 Pro（内测）

> 1.7.0-preview 更新：普通用户只需在「设置 → 选择老师」里选「初级教师（免费体验）」或「高级教师（理阶 Pro）」；入口对话框下方一行小字与隐藏菜单底部只显示老师名称（「初级教师 · 免费体验（经发布者代理，每日限额）」「高级教师 · 经发布者代理（内测）」「自定义老师 · 模型名」），不再展示底层模型名。tokens、请求次数、Base URL、Key 与详细说明统一在「设置 → 高级设置」。Pro 的开通、额度、切回与隐私边界见 [docs/PRO_ANDROID.md](docs/PRO_ANDROID.md)。以下为免费体验的详细说明（1.3.0 起沿用，限额未变）。

- **何时启用**：新安装 / 从未保存过设置（`savedAt == 0`）且安装包构建时包含发布者 Supabase 项目 URL → 首次启动自动写入「免费体验」配置：服务商 `CUSTOM`、Base URL 为带随机安装 ID 的发布者代理地址、模型 `glm-4.5-flash`、API Key 为空。无需登录、无需填写 Key；首页提示「免费体验已启用（智谱 GLM，经发布者代理）· 每日有限额；可在设置中改用你自己的 Key。」
- **已有配置不覆盖**：用户已保存的服务商、Key、自定义端点均保持原样；想改用免费体验可先「清空本地数据」再重新启动，或继续使用自己的 Key。
- **用户可见**：设置首页显示为「初级教师」（免费）；高级设置里服务商显示「初级教师（免费体验）」，API Key 占位提示「免费体验无需填写 API Key（由发布者代理）」；仍可正常切换到 DeepSeek/通义/Kimi/智谱/OpenAI/自定义等服务商并填写自己的 Key。
- **限额**：每设备 50 次 / 每 IP 150 次 / 全局 1000 次模型请求/天（北京时间；服务端可调）；一次工具循环内的每次模型请求都计数；超额时返回 429，界面会展示服务端提示「今日免费体验额度已用完…请在设置中配置自己的 API Key」。
- **数据边界**：免费体验的请求经发布者 Supabase Edge Function `free-llm` 转发给智谱 GLM；代理不保存对话正文，但上游会收到完整上下文；不要发送敏感信息。入口/菜单与设置页隐私说明已明确告知。
- **不承诺 SLA**：上游模型、限额与可用性由发布者与智谱政策决定；免费模型的质量/工具遵循度弱于顶级付费模型；额度用尽或不可用时可改用自己的 Key。实现与限制详见 [docs/FREE_TIER.md](docs/FREE_TIER.md)。

### 1. 入口（对话优先）与隐藏菜单

- **进入页面（1.6.0-preview）**：只有左上角「菜单 + 理阶」、居中的「你想学什么？」+ 一行说明 + 单个对话框与发送按钮；不再显示学习目标/基础双表单、模式切换、最近会话、出题设置或底部导航。
- **免费体验 / Pro 披露**：对话框下方一行小字（`landing_plan_hint`）；未配置模型服务时显示「尚未配置模型服务」与「去设置」。
- **发送后**：首条用户消息就是用户原话；进入会话后由首轮 AI 确认/澄清目标与基础，学习者回复后再开始摸底。见「学习会话」。
- **隐藏菜单（1.6.0-preview）**：点左上角菜单或从屏幕左缘滑出，包含：新的学习、历史对话、知识要点、复习、开始练习、本次学习选项、设置；底部显示当前模型/套餐。无底部导航。
- **历史对话**：展示以往学习/练习/复习会话（模式、时间、进度、生成中）；点击继续，右上菜单或长按删除（二次确认）；无会话时显示空状态与「开始新的学习」。
- **本次学习选项**：参考已学知识要点开关（无要点时禁用并说明，有要点时默认开启）+ 可折叠的「出题设置（本次）」（摸底题量、每步检查题量、难度）；保存后仅影响下一次从新入口开始的学习，校验失败阻止保存并就地提示。
- **开始练习**：独立练习设置页（菜单 → 开始练习）：填写练习主题（可选）并/或勾选已有知识要点（可多选）；同样提供本次出题设置。未配置模型服务时提示并跳转设置。
- 返回：抽屉打开时返回先关抽屉；会话返回退出到进入前的来源页；历史/要点/复习/设置返回入口；练习设置返回入口。通知点击仍会回到复习根页。

### 2. 学习会话

- 顶部（1.6.0-preview）：左上角为隐藏菜单按钮（独立调用时仍可回退为返回箭头）、标题与模式/进度、教学进度条（`第 2/5 步 · 当前：…` + 百分比）；右侧更多菜单（查看学习计划 / 查看本课要点 / 删除会话）。
- **首轮目标确认（1.6.0-preview，新入口会话）**：首条消息是用户原话；首个助手回复完成前，系统提示词注入最高优先级阶段规则：先复述目标、最多问 1–2 个影响教学的关键问题；禁止出题/计划/要点、禁止摸底或长讲解，等待回复。首个助手回复完成后自动进入正常教学（摸底 + 本次出题配置）。首轮失败/中断仍停留在确认阶段。旧会话（`goalSetup=false`）保持旧流程与首条模板消息。详见 [docs/PREVIEW_1.6.0.md](docs/PREVIEW_1.6.0.md)。
- 消息区（1.6.0-preview）：助手小头像与「理阶 AI 助手」标签位于内容上方，**不再占左侧列宽**；助手正文、题卡、提示卡与底部输入栏处于同一居中列（最大 720dp，手机左右各 20dp 对称）；宽屏整体居中。学习者消息气泡靠右。
- 消息内容：AI Markdown（流式）、可折叠「思考过程」（模型返回 `reasoning_content` 或 `reasoning` 时）、原生题卡、计划/要点提示卡片、错误重试、停止标记。
- 教学流程由系统提示词引导：**摸底（默认 3 题，可配 1–8 题）→ `lh-plan` 学习计划 → 分步讲解 → 每步用 `lh-question` 检查理解（默认 1 题，可配 1–5 题）→ 点评反馈纠错 → 总结并用 `lh-notes` 生成要点**。App 不强制步骤，只解析协议并展示；题量/难度由提示词末尾的「本次出题配置」约束（见「出题设置」），默认值可在设置中修改。
- 会话创建时把当次出题配置冻结在 `Session.study`；旧会话没有该字段时保持旧行为。提示词同时注入摸底/检查进度，达标后要求点评总结、不再出题。
- 可随时在底部输入框自由追问（多行）；生成中发送按钮变为停止按钮；停止后保留已生成内容。
- 自动滚动到底部；用户上滑阅读时，流式增长不会强行拉回。
- 会话、计划、作答状态、草稿与流式已完成内容持久化；重新打开可恢复。后台生成在离开会话页后继续，回到会话页可继续查看。

### 3. 练习会话

- 复用同一聊天界面；顶部不显示计划进度条，更多菜单不提供学习计划入口。
- 系统提示词约定：**一次只出一题（`lh-question`）→ 收到作答先点评再出下一题 → 达到目标题量或用户说「结束/停止」后简短总结**；默认总题量 5 题（可在设置中改为 1–20 题，或按知识点/本次会话覆盖）；提示词要求达标后不再出题，App 不做硬性截断，实际题量取决于模型遵循度（见「已知限制」）。
- 基于所选知识要点和/或练习主题出题；所选要点注入系统提示词参考上下文。
- 首条消息与提示注入带上目标题量/难度（实测复习会话首条 prompt 含「共 2 题，难度：自适应」），并随进度提示已出/已答题数（见「出题设置」）。

### 4. 出题设置

- **全局默认**（菜单 → 设置 → 出题与复习，或菜单 → 复习 → 提醒与出题设置 → 出题与复习）：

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

- **单知识点覆盖**：每个知识要点可单独设置练习题量（1–10）与难度；难度可留空跟随全局。用于「用所选要点练习」与复习；不影响学习模式的摸底/每步检查。
- **本次会话覆盖**：菜单 →「本次学习选项」的「出题设置（本次）」（学习可调摸底题量、每步检查题量、难度），或「开始练习」页的同一折叠区（练习选了要点时调「每知识点题量 + 难度」，未选要点时调「练习总题量 + 难度」）；复习页的「开始本次复习」对话框可调本次题量（1–10）与难度。默认跟随单点覆盖/全局，仅对本次新会话生效，不写入设置。
- **优先级**：本次会话 > 单知识点覆盖 > 全局默认；学习模式只有「本次 > 全局」两级。
- **冻结与提示注入**：会话创建时解析为 `StudyConfig` 冻结进 `Session.study`（含知识点目标/题量/难度）；系统提示词末尾追加「本次出题配置（App 生成；优先级高于其它默认题量/难度规则）」，覆盖静态默认的摸底/检查/练习题量与难度，并注入已出/已答进度、逐知识点题量与难度、达标后停止出题；旧会话没有 `study` 时保持旧行为。静态提示词中的「摸底 1–3 题 / 默认共 5 题」改为可被本次配置覆盖的默认表述。
- **难度语义**：自适应沿用原策略（摸底定位、检查按表现调节）；基础=直接回忆/单步理解；标准=理解与应用 1–2 步；挑战=多步应用/迁移、更近的干扰项但仍公平可解。固定难度不因答对自动升档、答错自动降档（提示词规则）。
- **题量是提示词约束而非硬截断**：达标由提示词 + 进度引导，App 不截断模型输出；据实说明：本轮 E2E 使用本地 mock 模型，**未用真实模型验证题量/难度遵循度**（见「已知限制」与 [docs/REVIEW_AND_QUIZ.md](docs/REVIEW_AND_QUIZ.md)）。

### 5. 原生题卡

- 解析 AI 消息中的 ```` ```lh-question ```` JSON 块并以原生 Compose 卡片渲染；支持 **单选 / 多选 / 简答**；题干、选项、解析、参考答案均支持 Markdown（含 LaTeX）。
- 作答前可填写「我的思路」（可选、多行）；答案、解析、参考要点在提交前**不展示**。
- **单选 / 多选**：本地即时判分（多选需所选集合完全一致）；展示回答正确/错误、你的答案、正确答案、解析；正确选项高亮；同时把作答转发给 AI 获取个性化反馈；作答后卡片锁定、保留用户答案与结果。
- **简答**：提交后显示「已提交，等待 AI 点评…」；AI 回复到达后展示参考答案并标记「AI 已点评」；等待状态由消息记录动态推导，重启/重试后自愈。
- **同一题只作答一次**（按题号）；生成中不可作答；选项整行可点（包括点文字），带无障碍描述与选中/对错状态。
- 流式期间隐藏未闭合的 `lh-*` 块并显示「正在整理…」，不会裸露 JSON；无效/未闭合协议块在消息完成后降级为可读代码块并给出提示，不崩溃。

### 6. 知识要点库（菜单 → 知识要点）

- 按来源会话分组（来源标题 + 日期 + 条数），展示要点标题与 Markdown 内容。
- 搜索（标题或内容）、删除单条要点（二次确认，不影响来源会话）、空状态、无结果状态。
- 勾选多条要点后点「用所选要点练习」→ 直接开始练习会话（若未配置模型服务则提示并跳转设置）。
- 要点来自 `lh-notes` 块，自动保存并按「`sessionId` + 协议 `id` / 标题 / 序号」去重更新（同一要点更新内容保留创建时间）。
- 新知识要点默认自动进入复习队列（首次启用时已有要点按存量分散排期；之后新要点次日首次到期并按每日新任务上限顺延）；可在设置/复习设置中关闭自动收录，或在菜单 → 复习手动加入/移除/暂停。删除要点或来源会话会移除对应复习条目并抑制自动重建（见「复习与提醒」）。

### 7. 复习与提醒（FSRS-6，菜单 → 复习）

- **入口（1.6.0-preview）**：左上角隐藏菜单 → 复习（不再有底部导航）。顶部为实时时钟、下次提醒、今日待复习/已逾期/今日已复习统计、提醒开关与提醒设置入口；月历（周一开头 6×7，上月/下月/今天、每日到期数与完成标记、今天含全部逾期）；选中日期任务列表；「全部知识点」列表（含未入队来源可手动加入、暂停/恢复、题量难度、移除）；「提醒与出题设置」子页（出题与复习默认、权限状态、测试通知、导出 `.ics`；单点覆盖在任务菜单/「全部知识点」的「题量/难度」中设置）。
- **来源与收录**：Android 本机知识要点（`android:note:<noteId>`）默认自动收录进队列；首次启用（或自动收录关→开）时已有要点按存量在 `max(7, N/每日上限)` 天的窗口内分散排期（每日不超上限），之后新学要点次日首次到期并按上限顺延；可在「全部知识点」手动加入/移除、暂停/恢复。移除写 `suppressedIds`，自动收录不会重建；手动重新加入会清除 suppress 并新建条目（新 FSRS、重新排期）。删除知识要点或来源会话会移除对应复习条目并抑制自动重建。
- **桌面来源**：桌面复习条目（`desktop:graph:<nodeId>`）随 `shared.review_item` 同步到 Android 后保留：Android 只对 `android:note:*` 做来源对账，不修改桌面来源的标题/内容；桌面条目可在 Android 参与复习、自评、暂停/稍后/移除，移除会推 tombstone；Android 不提供重新加入桌面来源的入口（由桌面端管理其来源）。现有 Flashcards 插件保持独立，不并入此队列。
- **FSRS-6 排期**：与桌面共用 FSRS-6 公式、权重、8 位小数取整与 41 组共享测试向量（17 组整理场景 + 24 组确定性扫描；`review/Fsrs.kt` 对应桌面 `src/review/fsrs.ts`），固定 `retention=0.9`、`learningSteps=[]`、`relearningSteps=[]`、`dayStart=0`；按本地日历日排期（`dueDay`；`due` 为该日本地 00:00）。新卡 Again/Hard/Good/Easy = 1/1/2/8 天（自评界面为 忘记/模糊/记得/轻松）；之后按 FSRS-6 计算间隔。旧复习状态不迁移。
- **复习会话**：从任务/日历开始，复用 practice 模式与 `lh-question` 题卡（单选/多选/简答；一次一个知识点）；首条用户消息包含知识点标题 + 内容快照，系统提示写入 `Session.study`（kind=review）并注入目标题量/难度与进度；会话条显示知识点标题、已答/目标题量、难度与「完成并自评」，作答/自评后实时刷新。桌面复习为开放题（problem），两端题型不同，但题量/难度/自评/FSRS 规则一致。
- **自评（1–4）**：忘记=1、模糊=2、记得=3、轻松=4；对话框用 `Fsrs.preview` 显示四档各自的下次日期，并按本次答题情况预选（无错→记得；有可判定错误且答对 + 不可判定多于错误→模糊，否则→忘记）；至少作答一题才可提交，可改选；同一会话不可重复评分。确认后更新条目 FSRS/`dueDay`、追加历史（最多 50 条）、清空 snooze、更新 `updatedAt`，触发同步与提醒重排，聊天页显示「已完成 · 下次 YYYY-MM-DD」、按钮消失。历史记录 `questionCount`=已作答题数、`correctCount`=可判定答对数（简答未获明确判定时仅计入已答，不计入正确）。
- **每日提醒**：本地固定时刻（默认 20:00，HH:mm）一个本地通知摘要；仅在存在到期、未暂停、且不在 snooze 窗口的条目时发送，**无任务不通知**；摘要标题「该复习了 · N 个知识点」，正文最多列 3 个标题并注明逾期数量（实测如「· 导数的定义 / 其中 1 个已逾期」）；逾期条目次日仍在摘要与今日列表中。通知渠道 `review_reminders`；Android 13+ 需运行时通知权限；拒绝授权只影响系统通知，应用内复习照常。可在复习/设置页查看权限并跳转系统设置，也可发送测试通知。
- **稍后/明天**：任务菜单支持「稍后 10 分钟」「稍后 1 小时」（写 `snoozeUntil`，AlarmManager 一次性闹钟，到点发送该条摘要后清空；snooze 期间不进入每日摘要）与「明天再提醒」（仅对已到期未暂停条目，把 `dueDay`/`due` 改到本地明天并清 snooze，不改 FSRS 参数/历史，不另发一次性通知）。
- **调度与权限**：每日闹钟 + 每个未来 snooze 单独闹钟；`canScheduleExactAlarms()` 为真用 `setExactAndAllowWhileIdle`，否则回退 `setAndAllowWhileIdle`（可能被系统延迟）；`BOOT_COMPLETED`、时间/时区变化、应用更新后重排（重排 Receiver 只读本地复习状态，不依赖界面存活）；`POST_NOTIFICATIONS`、`RECEIVE_BOOT_COMPLETED`、`SCHEDULE_EXACT_ALARM` 已声明。通知点击（`open_review=true`，`singleTop` + `onCreate`/`onNewIntent`）打开 App 并进入复习根页面（若曾停在设置子页/弹窗会关闭）。**系统「强制停止」会清除 AlarmManager 闹钟**，重新打开应用会重排；部分厂商省电策略可能延迟通知。
- **`.ics` 导出**：导出全部未暂停条目（按到期日；含已到期/逾期/未来）的 RFC 5545 快照（全天 VEVENT、`VALARM` 按提醒时刻、提醒关闭时不写；UID 稳定、CRLF、文本转义）；写入 `cache/review-exports/review.ics`，经 `FileProvider`（authority `com.mychen.qingxue.fileprovider`）以 `ACTION_SEND` 交给系统分享面板。仅快照，不写系统日历、不做系统日历双向同步；计划变化需重新导出。
- **本地数据与同步**：复习状态在 `filesDir/learnharness-data/review/state.json`（原子写 + `.bak`；损坏时保守恢复；主/备均坏时不会当作本地全部删除，而是忘掉旧复习快照并从云端回拉）；提醒调度标记在 `review_reminder_local`（本地不同步）。登录后 `shared.review_item`（条目含 FSRS/历史/暂停/snooze）与 `shared.review_settings`（出题/复习默认与单点覆盖）按记录级 LWW 同步；无需 Supabase SQL 迁移（复用现有 `sync_records`/RLS/RPC）。删除条目→tombstone；远端 tombstone→删除本机条目并记 suppressed 防重建；`review_settings` 仅显式保存过才上传、不产生 tombstone。首次登录合并提示包含复习条目与已保存的复习设置；切换账号/清空本地数据会清理本机复习状态并重排提醒；详见 [docs/REVIEW_AND_QUIZ.md](docs/REVIEW_AND_QUIZ.md) 与 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md)。

### 8. 设置与关于（菜单 → 设置）

- **设置首页（1.7.0-preview）**：只显示「选择老师」——初级教师（免费）/ 高级教师（Pro）及当前选择；下方是「高级设置」入口。高级教师用量/兑换码、自定义老师与连接参数都在高级设置里，普通使用无需打开。主设置页仍保留账号与同步、出题与复习、提醒权限、关于/隐私与清空本地数据。
- **高级设置内的「高级教师」**：状态/有效期、输入/输出 tokens、请求次数、缓存命中、套餐、兑换码开通、刷新、重新获取凭证、启用/切回原设置；具体见 [docs/PRO_ANDROID.md](docs/PRO_ANDROID.md)。
- **免费体验（默认）= 初级教师**：新安装自动启用（设置首页显示为初级教师）；高级设置里服务商显示「初级教师（免费体验）」，API Key 可留空；说明写明请求经发布者代理转发给智谱、每日限额且代理不保存对话正文；可在服务商下拉中选择其他预设/自定义并填写自己的 Key 覆盖。切到自己的服务商/自定义老师后，入口/菜单的免费体验提示消失。
- **高级设置 → 自定义老师（自带模型）**：模型服务预设：**DeepSeek、通义千问、Kimi / 月之暗面、智谱 GLM、硅基流动、OpenAI、自定义**；选择后自动填 Base URL 与常用模型建议（建议模型可点击填入，模型名可手动编辑）。
- 高级设置 → 自定义老师：Base URL、模型名、API Key（默认密码掩码，可切换显示/隐藏）。
- **DeepSeek 语音识别（可选，高级设置内）**：独立「DeepSeek 语音识别 Key」输入框（同样默认掩码、可切换显示/隐藏）；说明「云端识别、录音会上传 DeepSeek、按量计费、不配置可用系统输入法语音；当前模型为 DeepSeek 时复用上方 API Key」。页面明确不提供本地识别、不自动替代系统输入法。
- 高级设置 → 自定义老师 →「测试连接」：`GET {base}/models`，有 Key 带 `Authorization: Bearer`，无 Key 不带；成功显示模型数量与名称；失败显示中文错误与 HTTP 状态；**不保存、不记录 Key 内容**。
- 高级设置 → 自定义老师 →「保存设置」校验：Base URL 合法、模型名非空、非自定义服务必须有 API Key（自定义/本地免鉴权可留空）；保存时规范化 Base URL、模型名与 Key（去掉误粘贴的 `Bearer ` 前缀）。
- **切换老师**：点初级教师会明确切到免费体验（保留高级教师权益/凭证与独立语音 Key，但会用免费设置覆盖当前自定义 Base URL/模型/API Key）；点高级教师时，已开通则直接启用，未开通/未登录则进入高级设置去登录或兑换。「切回原设置」仍恢复启用 Pro 前的设置。
- 关于：应用名/版本、非官方社区二创声明（基于上游 LearnHarness、无隶属关系、未获背书、上游名称/图标/官方发布归属）、上游致谢/链接、技术标识说明、AGPL-3.0 全文、第三方许可声明、隐私说明。
- 「账号与同步」入口（显示未配置 / 未登录 · 本地模式 / 已登录昵称 / 登录已过期等摘要）→ 账号页。
- 「出题与复习」：默认难度、摸底/每步检查/每知识点/自由练习题量、自动收录、每日新任务上限、每日提醒开关/时间；通知权限/精确闹钟状态与引导、测试通知（与菜单 → 复习的「提醒与出题设置」子页共用组件；导出 `.ics` 位于该子页）。
- 「清空本地数据」：二次确认后清空本机会话、知识要点、设置与 API Key、**复习队列/复习设置/抑制列表/会话映射**，取消进行中的生成/测试连接并重排提醒，并解除本机账号绑定、清除登录状态、保险库本地信封/缓存与同步元数据；**不会删除云端数据**（重新登录可恢复云端会话/要点/设置/复习队列/出题与复习设置，API Key 需解锁保险库或重新填写）。

### 9. 模型请求

- OpenAI 兼容 `POST {base}/chat/completions`，`stream=true`；请求体只含 `model`、`stream`、`messages`。
- **免费体验时**：`base` 为发布者代理地址 `https://<发布者 Supabase 项目>/functions/v1/free-llm/v1/dev/<32 位随机安装 ID>`（`/chat/completions` 与 `/models`），不带 `Authorization`；`model` 固定 `glm-4.5-flash`，服务端强制映射到其配置的上游模型（当前智谱 GLM-4.5-Flash）；响应为 OpenAI 兼容 SSE（含 `reasoning_content`），响应头带 `x-lh-free-{device,ip,global}-remaining` 配额余量（当前客户端不展示）。代理由 Supabase Edge Function 实现，超时/限额/上游故障会以 429/5xx/流内错误展示中文提示；429 时提示改用自带 Key。
- SSE 解析：`data:` 行、多行 `data`、注释/keep-alive、`event:`/`id:`/`retry:`、`[DONE]`、`choices[0].delta.content`、`reasoning_content`（兼容 `reasoning` 别名）、`finish_reason`、usage-only 帧、缺失 usage、流内错误事件；兼容偶发**非流式完整 JSON** 响应与 `message` 字段。
- 取消：点停止/删除会话/清空数据时立即 `call.cancel()`，不泄漏连接；超时（连接/读/写/测试连接）有中文提示。
- 错误中文映射并保留服务端摘要（≤300 字符）：401 密钥无效/未授权、403 无权限、404 地址或模型错误、429 频率/额度、5xx 服务异常、400/408/413、超时、DNS、连接失败、TLS 等。**任何错误信息都不包含 API Key。**
- 应用不写网络日志，不使用日志拦截器。

### 10. 云端语音输入（DeepSeek ASR，可选）

- **入口**：会话页底部输入栏左侧的麦克风按钮。仅在用户主动点击时请求 `RECORD_AUDIO` 权限并开始录音；拒绝授权会给出明确提示（不会静默失败）。
- **录音**：`AudioRecord` 采集 16 kHz / 单声道 / PCM16，**仅保存在内存**，约每 200 ms 刷新录音时长（`录音中 m:ss / 最长 2:00`）；可随时「停止」转写或「取消」放弃。到达 **120 秒**上限自动停止并进入识别；≥ 8 MiB 同样本地拦截；低于 200 ms 视为误触，不上传。
- **转写**：`POST {DEEPSEEK_ASR_BASE_URL}/v1/tools/asr`（默认 `https://api.deepseek.com`），`multipart/form-data` 仅含 `file` 字段（文件名 `voice.wav`、`audio/wav`），`Authorization: Bearer <DeepSeek Key>`；总超时 30 秒，**不自动重试**（避免重复扣费）；请求发出前先做 WAV/大小/时长本地校验。识别中可「取消」立即中止请求（不写入草稿）。
- **写入草稿、不自动发送**：识别成功只把文字**追加到当前会话输入框草稿**（中文直接拼接；中英之间、英文单词之间补空格；中文标点后不补），由用户检查后自行发送；不会触发生成、不会自动重试，也不会打断正在进行的生成（生成中麦克风禁用，语音忙时发送/作答/重试会被拒绝并提示）。
- **密钥**：当前模型服务为 DeepSeek 时**复用模型 API Key**；其他服务商时使用设置页新增的「DeepSeek 语音识别 Key」（可选、独立持久化；列于设置中，并在端到端加密 vault 中映射为 `DEEPSEEK_API_KEY`，解锁时可恢复）。未配置 Key 时点麦克风会提示去设置，不会录音。
- **错误中文提示**：400（请求无效）、401（Key 无效/未授权）、402（余额不足）、403（无权限）、404（接口不存在）、408（超时）、413（文件过大）、429（频率/额度）、503（服务繁忙）、其他 5xx、请求超时、网络/DNS/TLS、200 内 `error` 对象、空文本、无法解析等；错误信息保留服务端摘要（≤300 字符），**绝不包含 Key 或音频**。
- **隐私**：录音只在内存暂存并上传 DeepSeek 云端转写，**不写磁盘、不写日志、不保留音频**；识别文本只写入本地草稿（若开启云同步，草稿属于会话内容）。按量计费，受 DeepSeek 服务条款与隐私政策约束。
- **不做本地识别、不替代系统输入法**：安卓版不内置 SenseVoice 等本地语音模型；不配置 DeepSeek 语音 Key 时仍可使用系统键盘自带的语音输入。两种方式互不自动替代。

### 11. 账号与云同步（可选，自建 Supabase）

- **入口**：设置页「账号与同步」卡片（账号页为全屏子页；新入口不再放账号按钮）。未配置 Supabase 时只显示说明与隐私卡片，不显示表单、不发请求。
- **登录/注册**：邮箱 + 密码（掩码可切换）；注册昵称 1–30 字；本地校验邮箱格式与密码 ≥6 位；错误中文提示（已注册、密码错误、未验证、密码太弱、频率限制、未初始化等）；忘记密码给管理员重置指引（本期无短信/自助找回）；若项目仍开 Confirm email，注册成功但无 session 时**不视为已登录**。
- **首次合并 / 切换账号确认**：本机有数据且未绑定时弹「合并本机数据并登录？」（列出会话/知识要点/已保存设置/**复习知识点数/已保存的复习设置**）；绑定另一个账号时弹「切换账号？」，确认后清除本机旧账号的全部会话、要点、设置、API Key、复习数据与保险库缓存（云端旧账号数据不受影响）；待确认期间**不持久化 token、不绑定、不上传任何数据**；取消保持未登录与原数据/绑定不变。
- **登录后**：昵称首字头像、昵称与邮箱、内联编辑昵称（PATCH profiles）；同步状态（尚未同步/同步中/已同步/失败）、上次成功同步时间、本次上传/采用远端/删除/云端会话摘要与警告；「立即同步」；「云端会话（N）」；退出登录（二次确认，保留本机数据与绑定）；切换账号需先退出再登录其他邮箱（会再次要求确认清理）。
- **同步内容**：`android.session`（含草稿）、`android.note`、`android.settings`（仅 `{provider, base_url, model, asr:{engine}}`，仅显式保存过才上传、绝不含 Key）、`shared.conversation`（只读 canonical，手机与电脑会话）、`shared.review_item`（复习条目：含 FSRS/到期/历史/暂停/snooze；桌面来源 `desktop:graph:*` 与 Android 来源 `android:note:*` 两端均可写可删）、`shared.review_settings`（出题/复习默认与单点覆盖；仅显式保存过才上传）、`account.secrets`（加密 API Key 保险库）。**仍忽略** `desktop.chat`/`desktop.settings`/`desktop.graph` 及未知集合；桌面复习条目通过 `shared.review_*` 共享，不经由 `desktop.graph`。**无需 Supabase SQL 迁移**（复用既有 `sync_records`/RLS/`push_sync_records`）。
- **同步时机与算法**：登录后、本地变更约 1.5 秒去抖、手动「立即同步」、可重试失败的 3 次退避（3s/6s/12s）；每轮 **拉取全量（分页 500）→ 合并（LWW）→ 推送本地脏记录（≤200/批）→ 采用被拒/较新的返回行 → 记录 lastSyncedAt**；同时间戳来者覆盖，本地删除先保留旧快照作为待推信号、tombstone 推送成功后才写 deleted 快照并保留（新设备空数据不复活）；远端 payload 不可解析/版本过高不覆盖本地、不标同步、下轮重试；账号绑定不一致时引擎拒绝运行。**复习数据补充**：复习队列/设置的本机变更同样触发约 1.5 秒去抖；采用/删除远端复习数据后刷新复习状态、对账并重排提醒；`shared.review_item` 为两端均可删集合（本地删除推 tombstone；远端 tombstone 采用→删除并记 `suppressedIds` 防来源重建）；`shared.review_settings` 为 settings 类（不产生 tombstone、仅显式保存过才上传、远端 tombstone 忽略）；review 记录级 LWW，`updatedAt`/`settingsSavedAt` 本机写入单调递增。
- **401/过期**：access token 过期前主动刷新；收到 401 刷新一次后重试原请求；刷新失败标记「登录已过期」，清 token 与保险库缓存，**保留本机数据、同步元数据与绑定**，重新登录后继续上传待同步修改。
- **云端会话（只读）**：列表显示标题、来源（电脑/手机）、模式、更新时间、消息/要点数；详情按角色标注并用 Markdown 渲染 canonical 正文与要点；**无输入框，不能继续作答/提问**；不修改对方平台原生会话；未知字段忽略、`schemaVersion > 1` 不崩溃不覆盖。
- **清空本地数据**：解除账号绑定、清 token、保险库本地信封与缓存、同步元数据与云端会话列表，并清空本机复习状态、重排提醒；**不删除云端数据**，重新登录可拉取恢复会话/要点/设置/复习队列。

### 12. API Key 端到端加密保险库（同步口令）

- **同步口令**：在账号页单独设置（≥8 位，与登录密码不同）；首次设置生成随机 16B salt 与 12B IV，`PBKDF2-HMAC-SHA256 600000` 次派生 256-bit key，`AES-256-GCM`（128-bit tag，AAD 固定 `learnharness-api-keys-v1`）加密本机当前 API Key 后上传；云端只保存 7 字段密文信封 `{v,alg,kdf,iterations,salt,iv,ciphertext}`，**口令、派生密钥、明文 Key 永不上传、不写日志、不写明文磁盘**。
- **三态与操作**：未设置（设置口令）/ 已锁定（输入口令解锁；忘记口令可重设，旧密文不可恢复）/ 已解锁（显示保管的 Key 数量、锁定、修改口令）；云端已有保险库时「首次设置」不覆盖；未知 `v/alg/kdf` 或异常 iterations 不覆盖并提示升级。
- **salt/IV 生命周期**：同一口令生命周期内写回（保存设置后合并、解锁恢复、冲突重试）**保留 salt/iterations，只换新随机 12B IV**；修改/重设口令才生成新 salt、重新派生、新 IV 整包替换；远端 salt/iterations 与本机缓存不一致 → 清缓存、锁定、提示输入新口令，**不覆盖远端**。
- **合并与恢复**：每次写前先拉最新云端信封、用当前 key 解密并**保留未知键**、合并本机非空 Key（本机优先）再整包写回；LWW 被拒且同 salt → 解密返回行合并后换新 IV 有限次（≤3 次）重试；salt 不同或未知版本 → 停止写入。解锁时恢复本机缺失的当前服务商模型 Key 与非 DeepSeek 的独立 DeepSeek 语音 Key，不改变 `savedAt`。
- **本机缓存**：token 与 Vault 派生密钥缓存分别用 Android Keystore AES-GCM（alias `qingxue_token_wrap_v1` / `qingxue_vault_wrap_v1`）包装后存私有 SharedPreferences；退出登录/切换账号/清空数据/修改或重设口令后清除缓存；口令错误或缓存损坏即失效清除，绝不回退明文。
- **未解锁/未设置**：`account.secrets` 不读明文、不写、不 tombstone；其他集合照常同步。
- 详细契约映射、数据结构、错误处理与手工验收步骤见 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md)。

---

## 界面截图

> 以下为 Android 16（API 36）模拟器实拍。**17–26 为 1.6.0 / 1.7.0-preview 新界面**（2026-12-30；测试账号 B、真实 `deepseek-v4-pro`）：对话优先入口、隐藏菜单、首轮目标确认、居中题卡、历史对话、本次学习选项、练习设置，以及 1.7.0 的设置选老师/高级设置/切换。其后 8 张 v1.1.0 既有界面 + 4 张 v1.2.0 复习/自评/通知界面为历史截图（旧布局/旧品牌），用于对照。v1.2.0 截图使用测试账号 D 与本地 mock 模型（非真实模型），通知截图已裁切为应用通知卡片。旧「轻学 Qingxue」品牌 Release 已撤下，旧品牌截图可在 git 历史中查看；截图清单与来源见 [`docs/screenshots/README.md`](docs/screenshots/README.md)。

### 1.6.0-preview：对话优先入口与隐藏菜单（真实 Pro）

| 入口只有对话框（17） | 隐藏菜单（18） |
| --- | --- |
| <img src="docs/screenshots/17-landing.png" width="300" alt="对话优先入口"> | <img src="docs/screenshots/18-drawer.png" width="300" alt="隐藏菜单"> |
| **首轮只确认目标，不出题（19）** | **回复后开始摸底；题卡居中（20）** |
| <img src="docs/screenshots/19-goal-confirm.png" width="300" alt="首轮目标确认"> | <img src="docs/screenshots/20-question-centered.png" width="300" alt="居中题卡"> |
| **历史对话收进菜单（21）** | **本次学习选项（22） / 练习设置（23）** |
| <img src="docs/screenshots/21-history.png" width="300" alt="历史对话"> | <img src="docs/screenshots/22-learning-options.png" width="300" alt="本次学习选项"> <img src="docs/screenshots/23-practice-setup.png" width="300" alt="练习设置"> |

### 1.7.0-preview：选择老师 + 高级设置

| **设置首页：初级教师 / 高级教师（24）** | **高级设置：用量与自定义老师（25）** |
| --- | --- |
| <img src="docs/screenshots/24-settings-teachers.png" width="300" alt="选择老师"> | <img src="docs/screenshots/25-settings-advanced.png" width="300" alt="高级设置"> |
| **切到初级教师（26）：高级教师权益保留，显示已开通** | |
| <img src="docs/screenshots/26-settings-switch-basic.png" width="300" alt="切到初级教师"> | |

### 历史界面（v1.1.0 / v1.2.0）

| 首页 · 学习（LearnHarness 非官方二创版） | 题卡作答、计划与要点 |
| --- | --- |
| <img src="docs/screenshots/01-home.png" width="300" alt="首页"> | <img src="docs/screenshots/03-question-result.png" width="300" alt="题卡作答"> |
| **知识要点库** | **设置：DeepSeek 语音识别、账号入口与关于** |
| <img src="docs/screenshots/05-notes-library.png" width="300" alt="知识要点"> | <img src="docs/screenshots/07-settings.png" width="300" alt="设置"> |
| **账号与同步（同步摘要 / 云端会话入口）** | **同步口令与 API Key 保险库（已解锁）** |
| <img src="docs/screenshots/09-account-sync.png" width="300" alt="账号与同步"> | <img src="docs/screenshots/12-vault-unlocked.png" width="300" alt="保险库"> |
| **云端会话（只读：手机 + 电脑）** | **云端会话只读详情** |
| <img src="docs/screenshots/10-cloud-conversations.png" width="300" alt="云端会话"> | <img src="docs/screenshots/11-cloud-read-only.png" width="300" alt="云端只读详情"> |
| **复习中心：到期/逾期、月历与今日任务（v1.2.0）** | **复习会话：自评完成后复习条实时更新（v1.2.0）** |
| <img src="docs/screenshots/13-review.png" width="300" alt="复习中心与月历"> | <img src="docs/screenshots/14-review-chat.png" width="300" alt="复习会话完成并自评"> |
| **完成并自评：四档与下次日期（v1.2.0）** | **每日复习通知（v1.2.0）** |
| <img src="docs/screenshots/15-review-rating.png" width="300" alt="复习自评对话框"> | <img src="docs/screenshots/16-reminder.png" width="300" alt="每日复习通知"> |

> 截图数据：seed 的安卓学习会话、桌面端 mock 会话、两个假 API Key 与复习 E2E 测试数据；真实账号邮箱已在截图裁切中隐去。账号 A/C/D、`qx-*` 测试账号与测试邮箱仅为历史/自动化测试数据，不作为产品名，也无需随显示名更改。真实 DeepSeek 云端语音与真机录音尚未验证（见「已知限制」）。

---

## 安装

**[从 GitHub Releases 下载 APK](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.3.0)**：[`LearnHarness-unofficial-1.3.0-release.apk`](https://github.com/M-Y-chen/learnharness-android/releases/download/v1.3.0/LearnHarness-unofficial-1.3.0-release.apk)（9,583,512 字节，约 9.14 MB；SHA-256 `460C1B6E6EBE324C23CD52F046CBB4D4E1B0D8C2A6F79743B2C9F32886AC3F99`）。本仓库不提交构建产物；APK 已用独立发布密钥重签（APK Signature Scheme v2 + v3，证书指纹 `18d2dc8989a7ba50d9d189aa47257fdcae3de4ff07a36de9f7647348850e0191`，与 v1.0.0/v1.1.0/v1.2.0 相同）。v1.3.0（versionName 1.3.0 / versionCode 4）新增默认「免费体验」模型（智谱 GLM-4.5-Flash，无需登录/无需 Key，经发布者代理转发，每设备 50 / 每 IP 150 / 全局 1000 次模型请求/天）以及首页提示、设置页与服务隐私说明更新；既有出题设置、FSRS-6 复习提醒与跨端复习同步保留。详见 [docs/FREE_TIER.md](docs/FREE_TIER.md)、[docs/REVIEW_AND_QUIZ.md](docs/REVIEW_AND_QUIZ.md) 与 [Release v1.3.0](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.3.0)。

> 升级说明：v1.3.0、v1.2.0 与 v1.1.0 使用同一 applicationId 与发布签名密钥，可覆盖安装；已有自己的服务商/Key/自定义端点不会被免费体验覆盖，只有新安装/从未保存过设置才默认启用免费体验。覆盖前建议确认已有登录与数据可用。v1.2.0 历史 Release 与资产仍保留供回退（`LearnHarness-unofficial-1.2.0-release.apk`，9,604,191 字节；SHA-256 `509AD7CB0B44A15172088340C88AA91E3888992AFF3190F5C88EC0C72489F79F`）；v1.1.0 历史 Release 与资产仍保留供回退（`LearnHarness-unofficial-1.1.0-release.apk`，9,337,761 字节；SHA-256 `9CA0D6B5953FE0374A79C877634DA1285719B3E3149B9DCCFE877704B1254369`）。旧「轻学 Qingxue」品牌 v1.1.0 构建及其 Release 已撤下，不再提供 `Qingxue-1.1.0-release.apk`。

> 历史 Release 中的 v1.0.0 安装包使用旧显示名「轻学 LearnHarness」与应用标识 `com.mychen.learnharness`；本二创版使用 `com.mychen.qingxue`，**两者可共存但数据不互通、不自动迁移**。请勿把旧版数据当作本二创版数据继续使用。

本地构建产物位于：

- Debug：`app/build/outputs/apk/debug/app-debug.apk`
- Release：`app/build/outputs/apk/release/app-release.apk`

```bash
# 安装到已连接的设备（需 adb）
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

安装后在系统设置中允许「安装未知来源应用」（如从浏览器直接下载 APK）。

> **签名说明**：仓库里的 `assembleRelease` 默认使用本机 **debug keystore** 签名（`signingConfig = signingConfigs.getByName("debug")`），仅用于本地验证，**不可用于正式分发**。GitHub Release 中的 APK 已使用独立的发布安装密钥重新签名；升级到后续版本时须使用同一发布密钥签名的 APK（否则 Android 会因签名不同拒绝覆盖安装，需要先卸载）。发布密钥与口令不提交进仓库，由维护者单独备份；仓库不包含任何 keystore、API Key 或 `local.properties`。

首次启动说明：

1. **新安装无需任何配置**：正式发布包首次启动会自动启用「免费体验」（智谱 GLM-4.5-Flash，经发布者代理），入口页显示免费体验披露；直接说出想学的内容即可开始。若构建未包含发布者 Supabase 项目（如自建构建），需按下面步骤配置自己的模型服务。
2. 想使用自己的模型：打开「设置」，选择服务商预设（或「自定义」），确认 Base URL 与模型名，粘贴 API Key。
3. 点「测试连接」确认可访问（可选，但推荐）。
4. 点「保存设置」；回到「学习」输入目标开始。

---

## 模型服务配置与预设

> **默认（新安装）**：正式发布包内置「免费体验」代理配置，无需填写 Key：Base URL 为发布者 Supabase 的 `.../functions/v1/free-llm/v1/dev/<随机安装ID>`，模型 `glm-4.5-flash`，API Key 留空，服务预设为「自定义」。设置页显示「免费体验（发布者代理）」；代理不保存正文、按每日限额，详见 [docs/FREE_TIER.md](docs/FREE_TIER.md)。下表的预设用于自带 Key 或切换服务商。

| 预设 | 默认 Base URL | 建议模型（可在下拉/胶囊中选择，也可手动输入） |
| --- | --- | --- |
| DeepSeek | `https://api.deepseek.com` | `deepseek-chat`、`deepseek-reasoner` |
| 通义千问 | `https://dashscope.aliyuncs.com/compatible-mode/v1` | `qwen-plus`、`qwen-turbo`、`qwen-max`、`qwen-long` |
| Kimi / 月之暗面 | `https://api.moonshot.cn/v1` | `kimi-k2-0905-preview`、`moonshot-v1-8k`、`moonshot-v1-32k`、`moonshot-v1-128k` |
| 智谱 GLM | `https://open.bigmodel.cn/api/paas/v4` | `glm-4.5`、`glm-4.5-air`、`glm-4.5-flash` |
| 硅基流动 | `https://api.siliconflow.cn/v1` | `deepseek-ai/DeepSeek-V3`、`deepseek-ai/DeepSeek-R1`、`Qwen/Qwen3-8B`、`Qwen/Qwen2.5-72B-Instruct` |
| OpenAI | `https://api.openai.com/v1` | `gpt-4o-mini`、`gpt-4o`、`gpt-4.1-mini`、`gpt-4.1` |
| 自定义 | 手动填写（无默认） | 手动填写；API Key 可留空（本地免鉴权服务） |

> 预设中的模型名是常用建议，服务商可能随时调整模型清单；请以你账号可用的模型名为准（可直接编辑，或用「测试连接」查看 `/models` 返回）。
> 预设只是本地便利配置，不会包含或上传任何密钥；「测试连接」不会保存设置。

**Base URL 填写规则**（自动规范化）：

- 只需填到版本前缀，如 `https://api.openai.com/v1`；App 自动拼接 `/chat/completions` 与 `/models`。
- 末尾斜杠、误粘贴的 `/chat/completions` 或 `/models` 会被去掉。
- 未写协议时：`localhost`、`127.*`、`10.*`、`192.168.*`、`172.16–31.*`、`::1` 等本地/内网地址默认 `http://`；其他地址默认 `https://`。
- 非 http/https、含空格、带用户名密码、带 `?` 查询串或 `#` fragment 的地址会被拒绝并提示。

**本地/局域网模型服务**：

- 例如 Ollama 的 OpenAI 兼容端点：选择「自定义」，Base URL 填 `http://192.168.x.x:11434/v1` 或 `http://10.0.2.2:11434/v1`（Android 模拟器访问宿主机），模型填实际模型名（如 `qwen2.5:7b`），API Key 留空即可。
- 为支持此类服务，应用允许明文 HTTP（`usesCleartextTraffic=true`）。**使用 `http://` 时 API Key 与对话内容会以明文经过网络**，请仅在可信局域网中使用，并优先选择 `https://`。

## 账号与云同步（可选配置）

账号功能需要你或发布者自建一个 Supabase 项目。在项目仓库或部署文档中执行 `supabase/schema.sql`、关闭 Confirm email，然后构建时提供：

```properties
# local.properties（已被 .gitignore 忽略，不要提交）或同名环境变量
SUPABASE_URL=https://your-project-ref.supabase.co
SUPABASE_ANON_KEY=sb_publishable_xxxxxxxxxxxxxxxxxxxxxxxxx
```

- 只填 Project URL 与 anon/publishable key；**绝不要**把 `service_role`、`sb_secret_...` 或数据库密码放进客户端/仓库/日志。
- 不提供时构建仍成功；账号页显示「未配置」，本地学习、复习与提醒、语音与设置不受影响。
- 云端保存：邮箱/昵称（Supabase Auth + profiles）、会话（含草稿）、要点、非敏感设置、只读云端会话 canonical、复习条目与复习设置、加密的 API Key 保险库；RLS 仅本人可读写，项目所有者可在 Supabase 控制台查看明文同步数据。云端**不保存**登录密码（仅由 Supabase Auth 校验）、同步口令、派生密钥、明文 API Key 或明文 token。
- 账号页内含「账号、数据与隐私」说明与退出/切换/清空语义；完整实现说明与验收清单见 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md)。

---

## 隐私与安全

- **本机 API Key**：默认保存在应用私有 `SharedPreferences`（`qingxue_settings`，MODE_PRIVATE），不会被本项目上传、不写日志、不随系统备份/设备迁移（`allowBackup=false` + 排除规则）。本机沙箱内仍为明文（未额外加密），设备被 root 或应用数据被备份工具读取时可能泄露；请妥善保管设备与 Key。
- **API Key 离开本机**：仅当你主动在「账号与同步」设置同步口令并解锁保险库后，本机非空 API Key 才会以 **AES-256-GCM 密文**（同步口令端到端加密，云端无法解密）上传到你/发布者的 Supabase 项目；同步口令、派生密钥与明文 Key 不会上传或写入日志。解锁缓存用 Android Keystore 包装；退出登录/切换账号/清空数据会清除。
- **仅与你配置的服务及你主动使用的云端服务通信**：没有遥测、广告、自动更新、统计 SDK。使用自带 Key 时，对话/题卡/要点会发送给你配置的模型服务商；**使用默认免费体验时，请求会经发布者托管的 Supabase Edge Function `free-llm` 转发给智谱（GLM-4.5-Flash）**，上游会收到完整对话上下文/系统提示/题卡与要点参考（受智谱条款与隐私政策约束；代理不保存对话正文，但限额表会保存加盐哈希后的安装 ID/IP/计数 7 天，Supabase 平台可能保留短期请求元数据/运行日志）；仅当你主动使用应用内语音时录音才上传 DeepSeek 云端转写；仅当你主动登录并同步时才会连接你/发布者配置的 Supabase 账号服务（Auth、profiles、sync_records、push_sync_records）。**复习提醒由本机 AlarmManager 与系统通知实现，不经过本项目或 Supabase 服务器**；`.ics` 导出只写入应用缓存，仅在你通过系统分享面板选择目标应用时交由其处理。这些外部服务的数据处理受各自隐私政策/服务条款约束。
- **登录与同步数据**：登录密码仅发送给 Supabase Auth 校验，本机不保存；access/refresh token 以 Keystore 包装密文存本机。登录并同步后，会话（含草稿）、知识要点、非敏感设置、只读 canonical、**复习条目与复习设置**会以**明文**保存到你/发布者的 Supabase `sync_records`（RLS 仅本人可读写；项目所有者可在控制台查看）；`api_keys` 仅以加密信封保存。同步元数据仅在本机（`qingxue_sync_meta`，不上传）。
- **本地数据**：会话与要点仅存于应用私有目录（`filesDir/learnharness-data/`），复习状态在 `filesDir/learnharness-data/review/state.json`（原子写 + `.bak`），提醒调度标记在私有 SharedPreferences `review_reminder_local`（仅存今天是否已提醒与已调度的稍后条目）；卸载应用或在「设置 → 清空本地数据」会删除全部本机数据（会话、要点、设置与 API Key、复习队列/复习设置/抑制列表/映射与提醒标记），并解除本机账号绑定、清除 token、保险库本地信封/缓存与同步元数据。**清空本地数据不会删除云端数据**；重新登录同一账号可再次拉取会话/要点/设置/复习队列（API Key 需解锁保险库或重新填写）。切换账号需确认并清理本机旧账号数据，云端旧账号数据不受影响；退出登录保留本机数据与绑定，仅清登录状态与保险库解锁缓存。复习数据不包含 API Key；通知权限、精确闹钟状态与「今天是否已提醒」仅有本机状态、不参与同步。
- **权限**：申请 `INTERNET`、`RECORD_AUDIO`、`POST_NOTIFICATIONS`（Android 13+ 运行时通知权限，仅用于复习提醒）、`RECEIVE_BOOT_COMPLETED` 与 `SCHEDULE_EXACT_ALARM`（Android 12+ 特殊权限，用于按时提醒；未授权时回退为非精确闹钟；开机/时间/时区变化后重排本地提醒）。不申请存储、相册、位置、通讯录等权限；应用内不做文件或图片上传。`RECORD_AUDIO` 只在用户主动点击麦克风时请求，用于应用内 DeepSeek 云端语音转写；拒绝或未配置 Key 时不会录音。通知与精确闹钟权限均可拒绝，拒绝只影响系统通知/精确度，应用内复习、日历、自评与 `.ics` 导出照常。`.ics` 经 `FileProvider` 只暴露 `cache/review-exports/` 的只读 URI，不申请存储权限。
- **语音输入**：应用内语音为**可选的 DeepSeek 云端识别**：录音只在内存暂存并上传 DeepSeek 云端转写，按量计费；不写入磁盘或日志、不保留音频、识别结果只写入草稿不自动发送。也可继续使用**系统键盘自带的语音输入**（由输入法处理，与 App 无关）。安卓版不提供本地语音识别（无 SenseVoice 等本地模型），两种方式互不自动替代。
- **明文 HTTP 风险**：见上；README、设置页与关于页均已提示。
- **备份**：`AndroidManifest` 声明 `allowBackup=false`，并通过 `res/xml/backup_rules.xml`、`res/xml/data_extraction_rules.xml` 排除 sharedpref/file/database/external 的云备份与设备迁移。

---

## 已知限制

- **老师选择与高级设置（1.7.0-preview）**：主设置页只保留初级/高级教师与高级入口；高级教师用量、tokens/请求次数、兑换码、Base URL、API Key、语音 Key、连接测试与细节说明在「设置 → 高级设置」。直接点初级教师会明确切到免费体验并覆盖当前自定义老师的 Base URL/模型/API Key（保留独立语音 Key、高级教师权益/凭证/回退快照）；要保留原自定义配置请先记录或使用「切回原设置」。服务端套餐名/部分错误摘要仍可能显示「理阶 Pro」；「未开通高级教师 → 登录/兑换」真机全程与深色主题未验证；出题与复习、提醒、关于/隐私仍在主设置页。
- **新入口首轮目标确认（1.6.0-preview）**：由系统提示词约束首轮只确认目标/基础；实测一次通过，但 App 不硬拦截模型异常输出（若模型仍输出题卡/计划，协议会照常解析展示）。首轮回复失败/中断会停留在确认阶段。对话中澄清后的最终目标不会写回 `Session.goal`/标题（历史完整保留，AI 每轮可见）。居中列最大 720dp，在 411dp 手机与 Robolectric 验证，未在平板/折叠屏实测；未上实体真机。
- **仅支持 OpenAI 兼容的 Chat Completions 接口**（`/chat/completions` 与 `/models`）；不支持 Anthropic Messages、Gemini 原生协议或需要特殊鉴权签名的服务（可通过兼容网关/自定义端点接入）。
- **免费体验**：由发布者自费提供、非上游官方服务，不承诺 SLA/长期可用；当前上游为智谱 GLM-4.5-Flash，受智谱条款与政策约束，模型/限额/可用性可能随时调整或不可用。限额按匿名设备（随机安装 ID）+ IP + 全局每日统计，可被清数据/换 IP 绕过；额度用尽返回 429，次日（北京时间）重置；共享 IP 下多设备共享 IP 额度；免费模型的质量/工具遵循度弱于付费模型，复杂教学可能需要切换到自己的 Key。免费体验请求经发布者 Supabase 代理转发，**上游会收到完整对话上下文**，不要发送敏感信息；代理不保存正文，但 Supabase 平台可能保留短期请求元数据/日志。应用本身不内置上游 Key；自建构建未配置发布者 Supabase URL 时不自动启用免费体验。
- **无文件/图片/知识图谱可视化/插件/自动更新；不提供通用的数据导入/导出**（仅复习计划 `.ics` 快照导出）；账号与云同步为可选功能，需自建 Supabase；应用内语音仅支持 DeepSeek 云端 ASR，无本地语音模型。
- **账号/云同步**：同步集合为 `android.session`/`android.note`/`android.settings`/`shared.conversation`/`shared.review_item`/`shared.review_settings` 与加密保险库；**仍忽略** `desktop.chat`/`desktop.settings`/`desktop.graph` 原生集合（桌面复习条目通过 `shared.review_*` 共享）。除复习条目与自评外，不提供跨端继续作答/编辑会话，互操作仅限只读云端会话；云端会话只读、无输入框。无定时轮询同步（登录后、本地变更去抖、手动、可重试失败退避）；同一时刻只跑一个同步周期；切换账号需先退出再登录其他账号并确认清理；忘记密码需管理员在 Supabase 控制台处理，无自助改密；若项目开启 Confirm email，注册后需管理员关闭或查收邮件，不视为已登录。Vault 整包 LWW：两台设备离线各自新增不同 Key 时后写者可能覆盖先写者的新增键（写前先拉取合并可降低风险，极端并发仍可能丢失一次新增）。
- **出题设置与复习**：题量/难度通过提示词与进度约束，App 不硬截断模型输出，模型可能不严格遵循题量/难度；**未用真实模型验证遵循度**——本轮 Android E2E 使用本地 OpenAI 兼容 mock 模型（非真实模型），只证明请求注入与 UI/流程。Android 复习会话为 `lh-question` 题卡，桌面复习为开放题（problem）。`shared.review_item`/`shared.review_settings` 为记录级 LWW；真实跨端仅验证了单端先后操作，**未验证真实并发 LWW**。`dueDay` 以排期设备本地日历日为准，跨时区时另一端可能显示不同日期。旧复习状态不迁移；现有 Flashcards 插件保持独立。
- **复习提醒（真实验证范围）**：仅在 Android 16 模拟器（1080×2400）验证，未上实体真机，未验证厂商省电/延迟。应用「关闭」用 HOME 后 `am kill` 模拟（进程被杀、AlarmManager 保留），**未用系统「强制停止」后等待通知**——平台会清除闹钟，重新打开应用会重排。开机/时间/时区/应用更新后的重排仅由单元测试/Robolectric 覆盖，未真实重启或改时区。**稍后 10 分钟已实测真实到点送达并清空 snooze**；稍后 1 小时档由同一调度路径与单元/注入测试覆盖，未单独等待到点；「明天再提醒」已通过 UI 实测（`dueDay` 2026-12-28 → 2026-12-30、snooze 清空），不另发一次性通知由实现/单测覆盖。无任务不通知、拒绝通知权限、测试通知的应用内行为主要单测覆盖；有任务时的每日通知、10 分钟稍后通知与权限状态显示已在模拟器实测。`.ics` 已验证生成、系统分享与缓存文件内容，未验证第三方日历 App 实际导入，也不做系统日历双向同步。
- **复习跨端同步验证范围**：真实同步在真实 Supabase 账号 D + Android 16 模拟器 + 桌面端完成登录合并与单端先后操作；**测试中发现并修复**冷启动通知路径在首次本地加载完成前用空 notes 对账、误删 Android 复习条目并推 tombstone 的竞态（日志实证；修复后连续 3 次 force-stop 冷启动保留 7 条；最终冷启动 `--ez open_review true` 从设置子页回到复习根页面且 7 条保留、0 suppressed、云端 7 live / 0 tombstone）。账号切换/清空对复习状态的清理、桌面来源条目移除等仅自动化覆盖，未在真实环境走查。测试账号 D 与历史 A/B/C 等测试数据仍待人工清理；凭据不入库。
- **真实云服务与 Keystore 验证（v1.1.0 记录）**：本仓库的自动化测试使用 MockWebServer/内存 Supabase 与内存 cipher 替身；真实双端 E2E（lead：真实 Supabase + Android 16 模拟器 + 桌面端）已验证真实登录、首次合并、`android.session/note/settings` 上传、桌面只读 canonical 拉取、真实 Android Keystore 登录态与 Vault 解锁恢复 Key；首轮发现并已修复「首次合并误 tombstone 桌面 canonical」阻塞 bug（`1c0d47d`），修复后以新账号 C 复验：桌面 canonical 保留、删除 0 条、双端云端会话互见、再次同步与重启均不 tombstone。**仍待补**：A/B 切号/隔离、Vault 重设/跨设备 salt 变化、离线/401 真机场景、实体真机与深色主题；真实 DeepSeek ASR 待 Key。若设备 Keystore 不可用：token 无法持久化（重启需重新登录）、vault 缓存不落盘（每次需重新输入同步口令），不会回退明文。完整验收步骤见 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md) §9。
- **应用内语音**：仅 DeepSeek 云端识别（需 DeepSeek 模型 Key 或独立 DeepSeek 语音 Key；无 Key 时请用系统输入法语音）；单次最长 120 秒、文件 ≤ 8 MiB、请求 30 秒超时且不自动重试；识别成功只追加到草稿，不自动发送；不保留音频与历史；不支持多段拼接以外的编辑；模拟器通常没有可用麦克风输入，真机/带宿主音频路由的模拟器才可实际录音（自动化测试使用假录音器与 MockWebServer）。
- **LaTeX**：使用 JLaTeXMath 支持的 TeX 子集（行内 `$...$`、独立 `$$...$$`；`$...$` 会在渲染前规范化为 Markwon 行内处理器认识的 `$$...$$`，代码块/行内代码/转义美元符与普通货币金额不受影响）；复杂宏包、TikZ、部分环境可能无法渲染（会显示错误占位或原文），不影响消息其他部分。完整 LaTeX 视觉保真度有限，不保证与 KaTeX/MathJax 完全一致。
- **Markdown**：支持标题、列表、表格、引用、行内/围栏代码、粗体/斜体、链接、自动链接、换行；不支持 HTML 内嵌渲染、删除线（已移除未生效的扩展）、任务清单、脚注等 GFM 扩展；代码块采用自动换行而不是横向滚动；图片仅显示占位/不可加载（不请求图片）。
- **不调用摘要**：历史仅按字符预算裁剪（默认 24,000 字符）；最长保留最新消息与此前未作答题卡所在消息；极端超长单条消息可能触发服务端上下文超限错误（会显示服务端错误摘要，可新建会话）。
- **会话标题自动生成**，暂不支持手动重命名；仅失败消息可重试（不支持任意消息重新生成）。
- **简答反馈判定**：作答后出现任意一条已完成 AI 回复即视为已反馈；若模型在回复中未真正点评，属于模型行为，App 不做语义判断。
- **返回/离开会话页**：不取消后台生成；思考过程折叠状态、对话框、未提交题卡选择不跨页面保留；已提交作答与消息保留。滚动位置不保证恢复。
- **草稿保存**：输入框草稿约 500ms 防抖落盘、离开会话页立即落盘；应用被强杀可能丢失最后不到 1 秒的输入。
- **测试连接** 只验证 `GET {base}/models`，不代表 Chat 模型一定可用；部分网关不实现 `/models` 时会提示成功但未返回模型列表。
- **性能**：Markdown 在 AndroidView 中渲染并按约 60ms 节流；超长消息（数万字）连续流式时可能出现轻微掉帧；LaTeX 公式由共享后台线程异步排版，首次出现可能有短暂占位。
- **Release 未开启 R8/资源压缩**；仓库构建使用 debug 签名、Release 发布包使用独立发布密钥重签（见上）；未做 ABI 拆分；APK 内含 LaTeX 字体资源。
- **模拟器验证范围**：v1.1.0 已在 Android 16 模拟器完成真实安装与端到端验证（配置→测试连接→学习摸底→题卡判分→计划→讲解/公式→简答反馈与要点→要点库→练习→重启恢复）；v1.2.0 的复习/提醒/同步验证见上；未在实体真机上验证长会话性能、软键盘/IME 兼容性与深色主题观感；自动化测试使用 Robolectric SDK 35（当前 JDK 17 下 Robolectric 的 SDK 36 需要 Java 21；compileSdk/targetSdk 为 36）。

---

## 构建与测试

### 环境要求

- JDK 17（`JAVA_HOME`）
- Android SDK：platform-tools、`platforms;android-36`、`build-tools;36.0.0`（`ANDROID_HOME` / `ANDROID_SDK_ROOT`）
- Gradle 8.14.3（本仓库附带 wrapper，`distributionUrl` 指向官方 `services.gradle.org`；也可使用本机已安装的同版本 Gradle）
- 首次构建需联网从 Google Maven / Maven Central 下载依赖。

本机工具链（开发环境）：`F:\Study\toolchains` 下 JDK 17、Android SDK、Gradle 8.14.3。项目使用的环境脚本示例：

```powershell
. F:\Study\toolchains\env.ps1
```

> 备注：`env.ps1` 原第 5 行的 `$(jdk-17.0.2.FullName)` 已被修正为字面量路径，否则 `java` 不在 PATH。

### 常用命令

```bash
# Debug APK
./gradlew :app:assembleDebug

# Release APK（当前用本机 debug keystore 签名，发布前须重签）
./gradlew :app:assembleRelease

# 全部 JVM 单元测试 + Robolectric Compose UI 测试
./gradlew :app:testDebugUnitTest

# 仅协议/领域/仓库/网络/ViewModel 逻辑测试（不跑 Robolectric）
./gradlew :app:testDebugUnitTest \
  --tests "com.mychen.learnharness.domain.*" \
  --tests "com.mychen.learnharness.data.*" \
  --tests "com.mychen.learnharness.network.*" \
  --tests "com.mychen.learnharness.account.*" \
  --tests "com.mychen.learnharness.vault.*" \
  --tests "com.mychen.learnharness.voice.*" \
  --tests "com.mychen.learnharness.review.*" \
  --tests "com.mychen.learnharness.ui.MainViewModelTest"

# 仅 UI 测试（Robolectric）
./gradlew :app:testDebugUnitTest \
  --tests "com.mychen.learnharness.ui.components.*" \
  --tests "com.mychen.learnharness.ui.screens.*"

# 清理
./gradlew clean
```

Windows 下用 `gradlew.bat`。本机使用已安装的 Gradle 也可：`gradle :app:assembleDebug`（工作目录为仓库根目录）。

> Gradle wrapper 首次运行会从 `services.gradle.org` 下载 Gradle 8.14.3；若网络受限，可改用本机同版本 Gradle 或配置镜像。首次构建还会下载 AGP/Kotlin/Compose/Robolectric 等依赖，可能耗时数分钟；Robolectric 首次运行会下载 Android SDK 35 的 android-all jar。

### 本机验证结果（按版本，最新在前）

- **v1.7.0-preview（选择老师 + 高级设置，2026-12-30，lead/根代理执行）**：
  - **自动化**：`gradle :app:testDebugUnitTest :app:assembleRelease` → **BUILD SUCCESSFUL**；**62 suites / 674 tests / 0 failures / 0 errors / 2 skipped**。新增 `ProManagerTest` 的 `useFree` 2 项、`MainViewModelTest` 的无账号免费切换 1 项、`ProSettingsUiTest` 的主设置/切换/高级页返回/过期状态 5 项、`SettingsScreenTest` 的免费层主卡片与主/高级分离断言，并更新设置、ProSection、Landing、ApiErrors 与版本断言。
  - **模拟器实测（Android 16，1080×2400；账号 B、高级教师/Pro 使用中、真实 DeepSeek 上一轮数据）**：主设置显示选择老师（初级免费 / 高级使用中）与当前选择，不显示 tokens/请求/Base URL/Key/兑换码；高级设置显示 8,930 输入 / 4,610 输出 / 3,840 缓存 / 5 请求、有效期与自定义老师配置；返回可回主设置。点初级教师 → 初级使用中、高级已开通、当前初级教师；点高级教师 → 恢复使用中、当前高级教师；Pro 用量保持 8,930/4,610/3,840/5（切换不发起模型请求）。入口小字为「高级教师 · 经发布者代理（内测）」，抽屉底部为「当前：高级教师」。
  - **限制**：未上实体真机；未验证「未开通高级教师 → 登录/兑换」真机全程与深色主题；未再发真实模型请求；直接点初级教师会用免费设置覆盖自定义老师的 Base URL/模型/API Key（保留独立语音 Key 与高级教师权益）；出题与复习、提醒、关于/隐私仍在主设置页。APK：`Lijie-1.7.0-preview.apk`（9,645,008 字节；SHA-256 `3c30c0ff1ca26bc8ea559d9021c3c0b000fd5b127e415f8be8d6dfe67e1cb2ce`；发布密钥 v2+v3；覆盖安装自 1.6.0-preview，数据/Pro 保留）。详见 [docs/PREVIEW_1.7.0.md](docs/PREVIEW_1.7.0.md)。

- **v1.6.0-preview（对话优先入口 + 隐藏菜单 + 题卡居中，2026-12-30，lead/根代理执行）**：
  - **自动化**：`gradle :app:testDebugUnitTest :app:assembleRelease` → **BUILD SUCCESSFUL**；**62 suites / 665 tests / 0 failures / 0 errors / 2 skipped**（2 skipped 为 Windows 宿主 Robolectric FileProvider 限制）。新增 `PromptGoalSetupTest`、`LandingScreenTest`、`HistoryScreenTest`、`PracticeSetupScreenTest`、`LearningOptionsDialogTest`、`ChatScreenLayoutTest`，以及 `MainViewModelTest` 首轮原话/阶段切换 2 项；更新导航、账号入口、设置版本断言。
  - **模拟器实测（Android 16，1080×2400；账号 B、理阶 Pro、真实 `deepseek-v4-pro`）**：启动只见「你想学什么？」+ 对话框；发送原话后首轮 AI 仅复述目标并问 2 个问题（无题卡/计划/要点）；回复基础与用途后生成第 1 道摸底单选题；题卡与输入栏左右对称居中（20dp 边距）。抽屉 7 个入口、历史 3 个会话、从会话返回历史/入口、从练习/历史返回入口、知识要点/复习/设置、本次学习选项（无要点时开关禁用）、开始练习均正常。切回原设置后入口显示免费体验披露；重新启用 Pro 后恢复 Pro 披露。
  - **Pro 用量**：两次新请求后 B 累计 **8,930 输入 / 4,610 输出 / 3,840 缓存 / 5 请求**（DB 与设置页一致）。APK：`Lijie-1.6.0-preview.apk`（9,628,624 字节；SHA-256 `6c9114626bed3e59eaef2920e6a87ee894d9a9c6e49cbc6db11ade0eb651e6ca`；发布密钥 v2+v3；覆盖安装自 1.5.0-preview，原数据/Pro 保留）。
  - **限制**：未上实体真机、未在平板实测 720dp 限宽；免费层只验证 UI 披露与切回/启用，未再发真实 GLM 请求；首轮确认依赖模型遵循提示词（实测一次通过，App 不硬拦截异常出题）；目标/标题不随澄清自动改写。详见 [docs/PREVIEW_1.6.0.md](docs/PREVIEW_1.6.0.md)。

- **v1.3.0（默认免费体验，2026-12-29，lead/根代理执行）**：
  - **自动化**：`gradle :app:testDebugUnitTest :app:assembleRelease` → **BUILD SUCCESSFUL**；**620 tests / 0 failures / 0 errors / 2 skipped（53 suites）**（2 skipped 为 Windows 宿主 Robolectric + androidx FileProvider 路径限制）。新增 `FreeTierTest` 4 项、`MainViewModelReviewTest` 新安装默认种子/已有设置不覆盖 2 项、`ApiHelpersTest` 免费体验 429 提示 1 项；`SettingsScreenTest` 更新隐私文案与版本断言。
  - **全新安装（已签名 release 包，先卸载旧包）**：自动写入 `provider=CUSTOM`、免费代理 Base URL（随机 32 位十六进制安装 ID）、`model=glm-4.5-flash`、空 API Key；首页显示「免费体验已启用（智谱 GLM，经发布者代理）…」提示；设置页显示「免费体验（发布者代理）」、免费体验说明、代理 URL、`glm-4.5-flash`、隐私说明（含发布者代理与上游智谱、不保存正文），关于显示「版本 1.3.0（4）」。
  - **真实 GLM-4.5-Flash**：新安装直接开始学习 → 真实会话生成可解析的 `lh-question` 单选题卡（显示思考过程、单选题、题号 q1、知识点、我的思路、提交答案）；GLM-4-Flash 之前因 LaTeX 反斜杠未转义导致 JSON 解析失败，因此默认改用 GLM-4.5-Flash。
  - **切换自带 Key**：设置中改选 DeepSeek、填测试用假 Key 保存 → 提示「设置已保存」、首页免费提示消失；`am force-stop` 后冷启动仍为 DeepSeek + 掩码 Key（未被免费体验覆盖）；未调用真实 DeepSeek。
  - **真实覆盖升级**：安装 v1.2.0 发布包并保存 DeepSeek 假 Key → `adb install -r` v1.3.0 发布包成功；启动后首页无免费提示、设置仍为 DeepSeek + 原 Key、未启用免费体验。
  - **后端/限额**：真实 GLM-4.5-Flash 探针（`/models`、正文、工具调用、SSE 81 chunk）、设备 50 / IP 150 / 全局 1000 边界与 429、并发原子计数、7 天前计数清理与 anon 权限拒绝共 **28/28 项通过**（见桌面仓库 `docs/free-tier.md` §6）；测试后 `free_llm_usage` 清零。Android 端 429 文案由单元测试覆盖，未在 App 内真实耗尽限额复现 429。
  - **限制**：未用真实模型验证高难度题量/难度遵循度；切 Key/升级使用假 Key；免费模型受智谱条款、额度与 Supabase 墙钟限制，不承诺 SLA。
- **v1.2.0（出题设置 + FSRS-6 复习提醒）最终验证（2026-12-29，lead/根代理执行）**：
  - **自动化**：`gradle :app:testDebugUnitTest :app:assembleDebug` → **BUILD SUCCESSFUL**；**613 tests / 0 failures / 0 errors / 2 skipped（52 suites）**；debug APK 构建成功。2 个 skipped 均为 Windows 宿主上 Robolectric + androidx FileProvider 的路径/URI 限制（`ReviewFileProviderTest`、`ReviewIcsShareTest`），不是生产缺陷。新增/扩展覆盖：FSRS-6 共享向量（41 组；另在 UTC / America/New_York / Asia/Shanghai 三时区重跑）、ReviewStore/排期/自评/`.ics`、出题配置与提示注入、复习同步（LWW/tombstone/suppressed/settings/损坏恢复）、账号合并提示/清空/切号清理、提醒时间计算/Alarm 调度/权限/FileProvider、复习 UI（日历/时钟/任务/自评/Home 本次设置/设置页/Chat 复习条/通知导航）与启动通知竞态回归等。v1.1.0 记录的 393 个测试为历史基线。
  - **模拟器实测**（Android 16 模拟器 1080×2400；真实 Supabase 账号 D + **本地 OpenAI 兼容 mock 模型，非真实模型**）：本地知识要点自动收录并分散到期；全局/会话出题设置对话框可用（2 题·自适应）；复习会话首条 prompt 带「共 2 题，难度：自适应」；答一题/两题后复习条已答数实时刷新；自评预选「记得」；`n_derivative` 1 题 → due 2026-12-31 / reps 1 / history questionCount 1 / correctCount 1；`n1` 2 题 → questionCount 2 / correctCount 1（简答题不可自动判分）/ due 2026-12-31；自评后聊天页实时显示「已完成 · 下次 2026-12-31」、按钮消失。
  - **跨端真实同步**：登录合并提示列出 2 条知识要点/2 个复习点；云端同时存在 `desktop.graph` 6、`android.note` 2、`shared.review_item` 7（桌面 5 + Android 2）、`shared.review_settings` 1；Android 采用桌面提醒时间并改为 11:09；桌面拉取到 Android 自评（due 12/31、reps 1）与 Android 两条复习条目；测试后两端最终 7 条 live、0 tombstone。真实并发 LWW 与账号切换/清空后的复习清理未做真机走查（自动化覆盖）。
  - **真实通知**：在 UI 将提醒时间设为 11:09，权限显示通知已开启/精确闹钟已允许；按 HOME 后 `am kill` 杀进程（pid 为空、AlarmManager 保留），到点收到每日通知：标题「该复习了 · 1 个知识点」、正文「· 导数的定义 / 其中 1 个已逾期」；`review_reminder_local.xml` 记录 `daily_sent_day=2026-12-29`；下次闹钟顺延到明天 11:09；点击通知打开 App 并落在复习页（含从提醒设置子页冷/热启动回到复习根页面，修复后验证）。
  - **稍后/明天再提醒（真实 UI 实测）**：给 `n2`「导数的定义」点「更多操作 → 稍后 10 分钟」后，`state.json` 写入 `snoozeUntil=2026-12-29T04:07:51.583Z`（本地 12:07:51），UI 显示「已稍后至 12:07」，AlarmManager 出现对应一次性闹钟；到 **12:07:51 实际收到稍后通知**（notification id 7326，标题「该复习了 · 1 个知识点」、正文「· 导数的定义 / 其中 1 个已逾期」），随后 `snoozeUntil` 被清空、`daily_sent_day` 仍为 2026-12-29。给 `n1`「极限的 ε-δ 定义」点「明天再提醒」后，`dueDay` 从 2026-12-28 变为 2026-12-30、`snoozeUntil` 清空。**稍后 1 小时**与 10 分钟走同一调度路径，由单元/注入测试覆盖，本轮未单独等待到点。
  - **`.ics`**：点击导出后系统分享面板显示 Sharing 1 file / `review.ics`；读取 `cache/review-exports/review.ics` 为 RFC 5545（含 VEVENT/VALARM、转义、全天事件）。导出时因测试数据一度只剩 5 条桌面条目，随后恢复为 7 条；未写系统日历双向同步，未验证第三方日历 App 实际导入。
  - **测试中发现并修复的真实缺陷**：
    1. **聊天页复习条不刷新**：自评/作答后「已答数/完成态」不更新（`reviewSessionInfo` 以不可观察 key 计算并被缓存）→ 改为以 `openSession` + 复习状态 `review` 为 key 重新计算；模拟器复测：答一题/两题后已答数实时刷新，自评后显示「已完成 · 下次 2026-12-31」、按钮消失。
    2. **通知点击未回到复习根页面**：App 曾停在提醒设置子页时，点击通知只切 tab、子页不关闭 → 增加 `reviewOpenRequest` 序号，通知打开时关闭设置子页/弹窗；冷/热启动均在模拟器复测回到复习根页面。
    3. **冷启动通知路径误删 Android 来源条目并推 tombstone（严重，测试中发现）**：`requestOpenReview() → refreshReview()` 在首次本地数据加载完成前用空 notes 对账，误把两个 Android 来源条目当「来源已删除」移除并推 tombstone（日志实证：`refreshReview notes=2 removed=2` 先于启动 reconcile；云端出现 tombstone）。修复：`refreshReview` 等待本地加载完成（`_loaded`）、`onReviewAppliedFromSync` 等待加载、启动对账受 `repositoryLoaded` 保护；修复后最终冷启动 `--ez open_review true`（从设置子页保存态）实测回到复习根页面且 7 条条目保留、0 suppressed、云端 7 live / 0 tombstone；连续 3 次 force-stop 后冷启动均保留 7 条。该竞态**确曾发生**，回归由 `MainViewModelReviewTest` 的 `requestOpenReview during startup keeps android items and does not suppress them` 等覆盖。

> **以下为 v1.1.0 历史验证记录（保留原貌，不代表 v1.2.0 当前结果）：**

- `gradle :app:testDebugUnitTest :app:assembleDebug`（v1.1.0 最终交付时）：**BUILD SUCCESSFUL**，**393 个测试全部通过**（0 failures / 0 errors；阶段 1 为 238、阶段 2 为 287；阶段 3/4 新增 101 个账号/同步/保险库/UI/存储测试；双端 canonical 删除边界回归修复新增 5 个），debug APK 已重建（含 Supabase 构建配置；本地配置不入库）。上述为阶段 3/4 的验证记录；品牌回退后仅复跑单元测试（见下条），最终 APK 由发布负责人统一构建。
  - 逻辑与网络（JVM）：`ProtocolParserTest` 33、`PromptAssemblerTest` 22、`SseStreamDecoderTest` 26、`OpenAiClientTest` 22（MockWebServer）、`LearnRepositoryTest` 20、`SessionLogicTest` 17、`SyncEngineTest` 18、`DeepSeekAsrClientTest` 16（MockWebServer）、`SupabaseHttpTest` 15（MockWebServer）、`WavEncoderTest` 13、`ApiHelpersTest` 12、`SettingsAndUrlTest` 11、`QuestionGraderTest` 10、`VaultManagerTest` 10、`VaultCryptoTest` 7、`SyncTimeAndHashTest` 6、`MarkdownInlineLatexTest` 4；`MainViewModelTest` 21、`VoiceViewModelTest` 12、`AccountManagerTest` 15（真实 OkHttp + 内存 Supabase）、`CanonicalConversationTest` 11。
  - UI / Robolectric：`AccountScreenTest` 16、`ChatScreenTest` 12、`SettingsScreenTest` 10、`QuestionCardTest` 8、`ChatScreenVoiceTest` 7、`HomeScreenTest` 6、`NotesScreenTest` 5、`AccountEntryTest` 4、`AndroidStoresTest` 4（token/vault 包装与元数据存储）。
- **品牌回退（LearnHarness 非官方二创版，v1.1.0 历史）验证**：仅改用户可见文案、首页品牌区布局、README/docs 与测试期望；`gradle :app:testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL**，**393 tests / 0 failures / 0 errors / 0 skipped**（`HomeScreenTest` 6、`SettingsScreenTest` 10、`AccountEntryTest` 4、`PromptAssemblerTest` 22 等全部通过；提示词测试新增身份断言）。技术身份（applicationId、namespace、versionName/versionCode、`qingxue_*` prefs、`learnharness-data`、vault/同步协议）未变。**最终 APK 构建、签名、模拟器覆盖安装冒烟、截图重拍与 SHA-256 回填已由发布负责人完成**（见下方发布清单与「安装」节）。
- `gradle :app:assembleRelease`：**BUILD SUCCESSFUL** → `app/build/outputs/apk/release/app-release.apk`（debug 签名，待重签）。
- Android Lint：未作为验收门槛运行（`lint { abortOnError = false }`）。
- **正式发布包**：已用独立发布密钥重签为 `LearnHarness-1.0.0-release.apk` 并通过 `apksigner verify --print-certs`（v2/v3）；在 Android 16 模拟器上卸载 debug 版后全新安装并启动到首页（无配置状态）。该 APK 通过 GitHub Release 分发，见 [Release v1.0.0](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.0.0)（SHA-256 `993B10ADFF8630B0C7B35F6DF2A94B222C85195E00F440E4010727D46DFA0BD0`）。
- **模拟器端到端（v1.0.0 历史记录）**（Android 16 / API 36、1080×2400、WHPX、debug 构建；本地假 OpenAI 兼容端点 `http://10.0.2.2:8787/v1`，无 API Key）：
  - 首页输入目标 → 摸底单选题卡 → 选择/提交 → 本地判分（正确、正确答案、解析）+ AI 反馈 + `lh-plan` 计划进度（第 1/3 步、33%）。
  - 发送「continue」→ 分步讲解（标题、列表、粗体、代码块、行内 LaTeX 公式）+ 简答题卡 → 提交简答 → AI 反馈、参考答案、要点保存（2 条）。
  - 要点库按来源会话分组展示、可勾选；用所选要点开始练习 → 练习模式题卡 → 作答后点评并出下一题（已出 2 题）。
  - 设置页显示已保存的自定义端点/模型；「测试连接」成功（发现 2 个模型）；`/api` 请求日志确认应用只访问所配置的模型端点。
  - 卸载重装/强杀重开：会话、计划进度、题卡作答状态、要点库与设置均恢复。
  - 过程中发现并修复：Markwon ext-latex 只识别 `$$...$$` 行内公式而教学提示词使用 `$...$`，已在渲染前规范化（见上）并补单测；修复后模拟器截图确认行内公式正常渲染。
  - 系统输入法的语音听写按钮在输入时可见；App 自身不申请麦克风权限（v1.0.0；阶段 2 起为可选云端语音申请 `RECORD_AUDIO`）。
- **v1.1.0 阶段 2（云端语音）验证**：`gradle :app:testDebugUnitTest :app:assembleDebug` → **BUILD SUCCESSFUL**，287 测试通过；测试用假录音器 + MockWebServer 验证 multipart 字段、超时、取消与错误码（未调用真实 DeepSeek，真实 Key 待提供）；模拟器/真机麦克风录音与真实 DeepSeek ASR 调用待发布负责人验证（模拟器通常无麦克风输入；可用 `local.properties` 的 `DEEPSEEK_ASR_BASE_URL` 指向本地 mock 做界面验证）。
- **v1.1.0 阶段 3/4（账号、云同步、只读云端会话、端到端保险库）验证**：`gradle :app:testDebugUnitTest :app:assembleDebug` → **BUILD SUCCESSFUL**，**393 测试全部通过（0 failures / 0 errors）**。自动化覆盖：MockWebServer 上的内存 Supabase（`FakeSupabaseServer`：Auth 注册/登录/刷新/登出、profiles、sync_records 分页与 `+00:00` 时间、push RPC LWW/返回行、401 刷新一次、刷新失败保留数据、首次合并/切换确认、清空本地不删云端、重启恢复、Vault 与设置 Key 整合）；`FakeSyncApi` 上的同步引擎（LWW/相等时间戳/删除与重启/tombstone 快照/canonical 抑制复活/settings 门槛/未知集合/坏 payload/账号隔离/批量 200）；共享 vault 向量与 §9.4 固定向量；Robolectric 账号页、云端会话只读、入口与包装存储。
  - **模拟器冒烟（未配置构建）**：在 Android 16 模拟器（AVD `lh_android`，API 36，1080×2400）实际安装 debug APK 并验证：首页显示当时的构建显示名「轻学 Qingxue」（该轮为品牌回退前的构建；当前显示名为「LearnHarness 非官方二创版」）、账号入口、未配置模型提示；点击账号入口进入「账号与同步」子页，显示「账号服务未配置（构建时未提供 SUPABASE_URL / SUPABASE_ANON_KEY）」、本地功能不受影响说明与「账号、数据与隐私」全部条目；设置页显示 DeepSeek 语音识别（可选）说明/Key 字段、账号与同步入口与更新后的隐私说明。冒烟截图与 UI dump 保存在仓库外的 `F:\Study\qingxue-work\android-v11-smoke\` 供发布负责人参考。
  - **真实双端 E2E（lead 执行，首轮）**：真实 Supabase 项目 + Android 16 模拟器（真实 Chrome/桌面端共享账号 A）已验证：Android 登录成功、首次合并「合并并同步」成功、`android.session`（seed 1 个）/`android.note`（2 条）/`android.settings` 上传、桌面只读 canonical 拉取、真实 Android Keystore 登录态与 Vault 解锁（约 10–20 秒 PBKDF2 600k 属正常；云端保险库 2 个 API Key；解锁后本机 `qingxue_settings` 的 `api_key` 恢复为测试 Key）。**首轮发现并已修复阻塞 bug**：安卓首次合并把只读拉取到的 `desktop:*` canonical 误推为 tombstone（根因：推送阶段把「元数据有非删除快照 + 本地缺失」一律当成本地删除，未区分记录是否本机拥有；合并阶段也对非本机拥有的 canonical 误用 `L.ts=now`）。修复：仅本机拥有的 `android:<sessionId>`（且元数据存在对应 `android.session` 快照）才允许 canonical tombstone；`desktop:*` 与仅远端拉取的他机 `android:*` canonical 本地缺失视为「无本地状态」，首次合并/新设备/重启重同步均保留且后续桌面更新可被采用；新增 `SyncEngineTest` 4 项 + `AccountManagerTest` 1 项回归（含「首次合并后 desktop 仍在、再次同步不 tombstone」「删除本机会话仅 tombstone android:*」「远端 desktop canonical 更新被采用」）。**修复后真机复验（新账号 C，避开账号 A 云端旧 tombstone）**：重装修复版 debug APK 并清空/seed 后登录 C、选「合并并同步」→「上传 5 条 · 采用远端 1 条 · 删除 0 条 · 云端会话 2 条」；云端 14 条记录 **0 tombstone**，桌面 canonical 内容/时间戳不变；再次手动同步与强杀重启自动同步均为「上传 0 条 · 删除 0 条 · 云端会话 2 条」；安卓「云端会话（2）」与桌面端「云端会话 2 个会话」互见对方会话，桌面端打开安卓来源只读详情时题卡作答/解析渲染正确。真实账号 A 云端已被旧版标 tombstone 的 `desktop:*` 不会自动复活，需桌面端重新发布更新的 canonical 或重置测试账号/云端数据。
  - **品牌回退说明（本次）**：上述真实双端 E2E 与模拟器冒烟使用 v1.1.0 的技术身份（applicationId `com.mychen.qingxue`、`qingxue_settings` 等 `qingxue_*` prefs、`learnharness-data` 数据目录、vault 参数与同步集合/ID/协议均未变）；其后仅撤销「轻学 Qingxue」显示名、恢复「LearnHarness 非官方二创版」与上游原版图标 + 「非官方」角标，技术结论保留有效。账号 A/C 与 `qx-*` 测试账号仅作历史测试数据，不作为产品名。新品牌包的最终构建、全新安装冒烟、截图与 SHA-256 由发布负责人回填（见「发布清单」）。
- **未在真实环境验证/待补（v1.1.0 历史记录）**：A/B 账号切换与本机旧账号隔离的真机走查、离线/401 真机场景、Vault 重设口令新 salt 与跨设备 salt 变化提示、取消合并等 UI 流程、真实 DeepSeek ASR（需 Key + 可用麦克风）、实体真机与深色主题；云端只读会话详情真机渲染已由新账号 C 复验覆盖（安卓只读列表与详情、桌面端打开安卓来源详情）。真实 Android Keystore 已在模拟器上经登录会话持久化与 Vault 解锁间接验证，但尚未在实体真机上验证。完整验收步骤见 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md) §9。

### 测试覆盖概览

- **设置简化与老师选择（v1.7.0-preview）**：`SettingsScreenTest`（主设置只显示选择老师与高级入口、不显示 Base URL/API Key/tokens；模型表单/测试连接/保存/语音 Key 在高级设置中；免费层显示为初级教师且默认选中；无/有要点/版本断言更新）；`ProSettingsUiTest`（主设置显示初级/高级教师、当前老师与高级入口，隐藏 Pro 用量与连接细节；点初级教师调用 `onUseFree`；未开通高级教师点入高级设置；高级设置返回主设置；过期但仍指向 Pro 时显示「已失效」并点入高级设置）；`ProManagerTest`（`useFree` 明确切到免费体验、保留权益/凭证/回退快照/独立语音 Key、不做网络请求；已免费时 no-op）；`MainViewModelTest`（无账号管理器时 `useFreeModel` 直接应用免费设置并落盘）；`ProSectionTest`（高级教师兑换按钮文案）；`LandingScreenTest`（入口只显示老师名称，不露模型名/厂商标识）；`SettingsReviewSectionTest`（模型设置移入高级设置后仍可达）；`ApiHelpersTest`（Pro/Base URL 指引改为「设置 → 高级设置」，用户可见 Pro 文案改为高级教师）。`ProManager.stopPro`（切回原设置）语义未变。
- **对话入口、隐藏菜单与布局（v1.6.0-preview）**：`PromptGoalSetupTest`（首轮最高优先级规则、不注入摸底/本次配置、首轮完成/失败/流式阶段切换、旧会话不受影响）；`MainViewModelTest` 2 项（`goalSetup=true` 原话首条消息与首轮提示、落盘恢复；首轮回复后第二轮恢复摸底+本次配置并保留问答历史）；`LandingScreenTest`（只显示对话框、无底栏/旧表单/最近会话、空白禁用、发送原文、失败保留输入、免费/Pro/自带模型披露、菜单）；`HistoryScreenTest`（空态/新学习、模式/时间/进度/生成中、继续、菜单+长按删除）；`PracticeSetupScreenTest`（主题/要点校验、非法/合法覆盖、选点默认、窄屏 360dp）；`LearningOptionsDialogTest`（要点开关、保存/取消、校验、无要点禁用、难度）；`ChatScreenLayoutTest`（助手消息/题卡/输入栏对称居中、菜单按钮与返回 fallback）；`ReviewNavigationTest`（无底栏、抽屉全部入口、通知冷/热启动与子页关闭、历史/复习往返）；`AccountEntryTest`（新入口无账号入口）。旧 `HomeScreenTest`/`HomeReviewOverridesTest` 由这些测试替代。`Session.goalSetup` 为可选序列化字段（默认 false），不改变 Android↔桌面 canonical 只读格式。
- **免费体验（v1.3.0）**：`FreeTierTest`（代理 URL 拼接/安装 ID 校验/免费端点判定、新安装种子、已有设置不覆盖、32 位十六进制安装 ID）；`MainViewModelReviewTest`（首次启动注入 Supabase URL → 自动写入免费体验设置并保存；已有保存设置不被覆盖）；`SettingsScreenTest`（免费体验的隐私文案与版本 1.3.0（4））。后端限额/代理边界见桌面仓库 `tests/free-tier.test.ts` 与桌面 `docs/free-tier.md`。
- **复习/出题（v1.2.0）**：FSRS-6 共享向量 41 组（三时区重跑）、新卡 1/1/2/8 天、跨月/跨年/闰年、本地日历日与本地午夜；ReviewStore 存量/新卡排期、自动收录/来源更新与移除、suppressed、手动加入/移除、暂停、snooze、明天再提醒、四档自评预览/至少一题/重复评分/历史 50 条、题量/难度覆盖与优先级、远端应用、损坏恢复、清空；`PromptAssembler`「本次出题配置」/进度/难度语义与旧会话兼容、`ConversationStart`；`SyncEngine` 的 review 集合 LWW/tombstone/suppressed/settings 门槛/坏 payload/隔离、`AccountManager` 合并提示/切号/清空与 review；`ReviewIcs` 转义/CRLF/全天/VALARM/UID；提醒计划（每日/稍后/逾期/无任务）、AlarmManager 精确/非精确回退/权限/开机与时区 Receiver、通知导航（冷/热、设置子页关闭）、FileProvider；Compose UI（复习 tab/日历/时钟/任务/自评对话框/Home 本次设置/设置页/Chat 复习条/窄屏 360dp）与启动通知竞态回归。
- **协议**：多块顺序、多个题卡、嵌套代码围栏、普通代码/行内代码保留、~ 围栏与 info 后缀、CRLF、JSON 夹带说明文字、无效 JSON、缺字段、非法 kind/answer/options、multi 校验、short 需 reference、plan 多个 active/重复 id/非法 status、notes 缺字段、未闭合块、未知 `lh-*` 标签、流式隐藏（含未成形围栏如 `` ```lh-q ``、`` `` ``）、普通代码围栏不误伤、中断模式隐藏、连续协议块合并、历史清理、代码块围栏转义。
- **领域**：单选/多选判分、选项规范化、作答消息格式、计划进度、标题、中文时间、题号派生、简答反馈推导（等待/失败/停止/完成/旧回复）、加载恢复（STREAMING→ERROR、题号重算、幂等）、Base URL 规范化/校验/端点拼接、预设完整性、设置校验/规范化/Bearer 前缀。
- **提示词**：学习/练习模式差异、目标/基础/计划快照/参考要点/题目状态/待点评提示、参考要点顺序/去重/跳过已删除、≤30 条且 ≤4000 字符、历史裁剪（旧消息丢弃、最新必留、未作答题卡保护、已作答可裁、ERROR/STREAMING 排除、STOPPED 清理保留、reasoning 不回传）、首条用户消息。
- **仓库**：空目录加载、保存/重载、原子写（无 `.tmp`、`.bak` 保留上一版）、主文件损坏从备份恢复且不污染备份、主/备份均坏不崩溃、要点文件独立恢复、按 id/标题/序号去重更新、跨会话不冲突、级联删除、删除单条、清空、Stale STREAMING 恢复、题号派生、会话顺序。
- **网络**：SSE 标准流/ reasoning / 多行 data / 注释与元数据 / 无空格 data / 无 DONE / 无 finish / DONE 幂等 / usage-only / content 数组 / reasoning 别名 / 流内 error 对象与字符串 / 错误后忽略 / 非流式单行与多行 JSON / 缺失 usage / 非流式错误体 / 空流 / 仅损坏块 / 损坏块跳过 / 纯文本体；HTTP 400/401/403/404/429/500/502/503 映射与摘要、长摘要截断、空体、未知状态、网络异常映射、`/models` 各种形状、`ApiErrors` 多形状提取；MockWebServer 流式成功（请求路径/方法/头/体/模型/stream/消息顺序/Key 不进入 body）、无 Key 不带 Authorization、非流式回退、流内错误、空 200、401/429/5xx/404、读超时、取消及时、连接失败、非法 URL、测试连接成功/无 Key/失败/非法 URL/非标准 body/超时/尾斜杠/粘贴端点后缀。
- **云端语音（阶段 2）**：WAV 44 字节头/字段/字节序/16k 单声道 PCM16、空数据/过短/超 120 秒/超 8 MiB/非 WAV/非 PCM/多声道/错误采样率/错误位深/截断 data/尾随垃圾/奇数长度；`AsrKeys` 复用/独立 Key/缺失、`AsrKeys.localVaultKeys` 映射、`VoiceText.append` 中英/中中/英文/标点/不发送、`formatElapsed`；MockWebServer 验证 `POST /v1/tools/asr`（含 `/v1` 去重）、`Authorization: Bearer`、multipart 仅 `file` 字段与 `audio/wav`、200 文本/带空白、200 内 error、空文本、非 JSON、401/402/403/404/408/413/429/503/500、超时（默认 30 秒）、网络/DNS/TLS 映射、无 Key/无效 WAV/超限时不发请求、取消立即中止；ViewModel 录音状态、无 Key 拒绝、录音失败、自动停止、停止转写追加草稿不发送、失败保留草稿与状态、取消不上传、语音忙时拒绝发送/作答/重试、离开会话/删除会话/清空数据取消、onCleared 释放；UI 麦克风权限请求/拒绝提示/录音计时/停止/取消/识别中取消/无 Key 引导/生成中隐藏麦克风/识别中禁用题卡；设置页独立 ASR Key 掩码/显示/保存与说明。
- **账号与同步（阶段 3）**：`SupabaseHttpTest`（注册/登录/刷新/登出、apikey 与 Bearer 头约定、invalid_credentials/已注册/weak_password/email_not_confirmed/rate limit/network 映射、expires_at/expires_in、profiles GET/空/401、PATCH 与缺失时 POST 补建、sync_records 分页 500/offset、`+00:00` 时间解析、坏行/未知集合、push 请求体字段与 tombstone null、ISO Z、返回行、400/403/404/401/429/5xx/非数组映射、未配置/非法 URL）；`SyncEngineTest`（首次上传四类集合与 settings 不含 Key、空设备只拉取、远端较新采用/本机较新推送、相等时间戳 dirty 本地胜出、删除后重启仍推 tombstone 且快照保留、空设备不复活、被拒采用返回行、远端 session tombstone 级联删除要点并推 canonical tombstone、note tombstone 独立、canonical tombstone 不改本机会话且仅在本机会话更新后复活、首次合并保留远端 desktop:* 与他机 android:* canonical 且不推任何 tombstone（含再次同步/重启）、删除本机会话仅 tombstone android:*、远端 desktop canonical 更新被采用、settings 未保存不上传/远端应用保留本机 Key/远端 tombstone 忽略不自动回推/显式保存后复活、未知集合忽略/坏 payload 不覆盖不标同步、账号隔离、批量 ≤200、拉取/推送失败保留数据与 lastSyncedAt）；`CanonicalConversationTest`（未作答题不泄露 answer/reference/explanation、已作答单选/多选展示、简答等待/停止回复不算点评/点评后显示、ERROR/STREAMING/reasoning/草稿排除、STOPPED 用 INTERRUPTED、计划/要点/notePoints、ISO UTC、桌面 canonical 未知字段/未知角色/非法条目/schemaVersion>1/缺失字段、空 messages）；`SyncTimeAndHashTest`（Z/`+00:00`/微秒/非 UTC 偏移解析、非法输入、ISO 输出、规范化哈希与键顺序无关、数组顺序/类型/内容变化）；`AccountManagerTest`（注册自动绑定与后续上传、云端正有 desktop:* 时首次合并保留它且删除本机会话只 tombstone android:*、首次合并确认+取消不上传、切换账号确认/取消/清理与新旧账号隔离、退出保留与重登、401 刷新一次、刷新失败标记过期保留数据并重登上传、清空本地解除绑定/token/保险库/云列表但不删云端并可重拉恢复、重启恢复、昵称更新/校验、未配置不发请求、本地校验与服务器错误、Confirm email 不视为登录、Vault 设置/新设备锁定解锁恢复/保存设置自动合并同 salt 新 IV）；`AndroidStoresTest`（元数据往返/损坏、token 包装无明文/篡改清除、vault 信封与缓存包装无明文、损坏清理）。
- **端到端保险库（阶段 4）**：`VaultCryptoTest`（桌面共享夹具 3 组向量解密+再加密字节一致（第 1 组即架构 §9.4 向量）、错误口令/篡改 tag 失败、salt/iv 长度与随机 IV 排除、明文键排序/未知键/空 vault、非法 v/键类型、envelope 未知 v/alg/kdf/异常 iterations → Unsupported、salt/iv/ciphertext 长度非法 → Invalid、未知额外字段忽略与字段顺序）；`VaultManagerTest`（首次设置加密本机 Key 且密文无明文/无口令、元数据 vault 快照、缓存为包装密文、新设备 applyRemote 锁定→解锁恢复 OpenAI/DeepSeek 语音 Key 且不改 savedAt、本机空缓存在不重写、解锁合并本机 Key 与未知键保留且同 salt 新 IV、错误口令不改数据不推送、salt 变化清缓存锁定不覆盖远端并提示新口令、已解锁重设新 salt/新 IV 且合并旧键、锁定重设仅用本机 Key、已有保险库拒绝覆盖、未知版本不覆盖且阻止写入、锁定/未解锁 merge no-op、onSignOut 清缓存保留信封、同 salt LWW 冲突采用返回行合并后换 IV 重试）；`AccountScreenTest`/`AccountEntryTest`（未配置、登录/注册校验与回调、忘记密码、错误/过期、合并/切换确认、已登录资料/同步摘要/失败与警告、云端会话列表/只读详情无输入框、未设置/锁定/已解锁/不支持保险库、内联编辑昵称与修改/重设口令、退出确认、入口显隐与回调）。
- **ViewModel**：加载、学习会话完整流程（参考要点注入、计划/题号/要点保存、系统提示、落盘）、表单校验与未配置引导、练习（忽略计划、所选要点、仅要点、主题）、输入校验、流式增量、生成中拒绝发送、停止保留部分内容、失败与重试（不重复用户消息、历史不含失败回复）、空/仅思考内容报错、单选判分与转发（重复提交忽略）、错误选项、简答等待/反馈/持久化、空白简答拒绝、删除生成中的会话（取消+级联）、清空数据、删除要点、保存设置校验与规范化、测试连接不改设置/失败/短路/清除、草稿防抖与发送清空。
- **UI（Robolectric Compose）**：见上；包含无障碍描述断言、选项文字触摸、长按删除、菜单、对话框、停止/重试状态、练习模式隐藏计划、已完成/进行中计划弹窗、输入发送、草稿清空、设置为空校验、测试连接加载/成功/失败、密码掩码切换、清空确认、许可弹窗、要点搜索/选择/删除/空态。

> 说明：Robolectric 验证的是 Compose 语义树、点击/输入/滚动交互与关键状态流，不验证真实像素绘制、LaTeX 字形、链接跳转、系统 IME 与真机性能。

---

## 目录结构

```
learnharness-android/
├── README.md
├── LICENSE                         # AGPL-3.0（复制自上游）
├── docs/
│   ├── DESIGN_DECISIONS.md         # 设计决策、实现坑与已知限制
│   ├── FREE_TIER.md                # 默认免费体验（发布者代理、限额、隐私、验证与限制，v1.3.0 新增）
│   ├── PRO_ANDROID.md              # 理阶 Pro（Android 客户端实现、账号/额度、隐私与测试，1.5.0-preview）
│   ├── PREVIEW_1.7.0.md            # 1.7.0-preview 老师选择、高级设置与验证
│   ├── PREVIEW_1.6.0.md            # 1.6.0-preview 对话优先入口、隐藏菜单、题卡居中与验证
│   ├── PREVIEW_1.5.0.md            # 1.5.0-preview 改动、临时品牌、验证与未完成项
│   ├── REVIEW_AND_QUIZ.md          # 出题设置、FSRS-6 复习、提醒、.ics 与跨端同步
│   ├── THIRD_PARTY_LICENSES.md     # 第三方组件许可说明
│   ├── ACCOUNT_SYNC_ANDROID.md     # 账号/云同步/保险库实现、语义与验收清单
│   └── screenshots/                # v1.6.0/v1.7.0-preview 新界面 10 张 + 历史 v1.1.0 8 张 / v1.2.0 4 张
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/libs.versions.toml
├── gradlew / gradlew.bat / gradle/wrapper/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/mychen/learnharness/
│       │   │   ├── LearnHarnessApplication.kt / MainActivity.kt / AppContainer.kt
│       │   │   ├── data/model/Models.kt
│       │   │   ├── data/store/{JsonFileStore,LearnRepository,SettingsStorage}.kt
│       │   │   ├── account/…（AccountManager、SupabaseHttp、SyncEngine、CanonicalConversation、TokenStore、SyncMetaStore、Config/Models）
│       │   │   ├── domain/…（protocol、prompt、判分、进度、恢复、BaseUrl、预设、校验、时间、标题、FreeTier（默认免费体验））
│       │   │   ├── network/…（OpenAiClient、SSE/Chunk 解析、错误映射、模型列表）
│       │   │   ├── voice/…（VoiceModels、WavEncoder、VoiceRecorder、DeepSeekAsrClient）
│       │   │   ├── vault/…（VaultCrypto、VaultModels、VaultStore、SecretCipher、VaultManager、ApiKeyNames）
│       │   │   ├── review/…（Fsrs、ReviewModels/Store/QueuePlanner/SelfAssessment/Study/Ics/Reminder*/Notifications、ReviewTime/Ui）
│       │   │   └── ui/…（MainViewModel、LearnHarnessApp（抽屉导航）、screens 含 Landing/History/PracticeSetup/LearningOptionsDialog/Chat/Account/CloudConversations/Review、components 含 Review*/QuizOverridesSection、theme）
│       │   └── res/（主题、颜色、字符串、图标、启动页、AGPL 原文、备份规则、`xml/review_file_paths.xml`）
│       └── test/
│           ├── java/…（JVM 单测 + Robolectric UI/存储测试，见上；TestSupport/FakeSupabaseServer 为测试替身）
│           └── resources/{robolectric.properties(sdk=35), account-vault-vectors.json（与桌面共享的公开测试夹具，假 Key）, review-fsrs-vectors.json（与桌面共享的 FSRS-6 向量）}
└── .gitignore                      # 排除 build/、.gradle/、local.properties、keystore、*.apk、*.log 等
```

---

## 许可与上游归属

- 本应用以 **GNU AGPL-3.0** 发布。你可自由使用、修改、分发，但分发修改版本时须遵守 AGPL-3.0（包括向网络用户提供对应源代码等义务）。完整许可见 [LICENSE](LICENSE)。
- **上游致谢**：**LearnHarness 非官方二创版**（Android）是基于 **Amos Blomqvist** 的开源项目 [LearnHarness](https://github.com/amosblomqvist/learnharness)（AGPL-3.0）的**独立衍生作品**：沿用其教学理念与 AGPL-3.0 许可，Android 端为独立实现，**未包含**上游桌面版代码；与上游项目没有隶属关系，也未获得其背书。上游 LearnHarness 的名称、图标、Logo/banner 与官方发布归其作者所有；本二创版恢复使用上游原版 LearnHarness 图标并叠加「非官方」角标，以明确区分于上游官方应用，不冒充官方发布。官方发布请以 Amos Blomqvist 的上游仓库/渠道为准。
- **第三方组件**：见 [docs/THIRD_PARTY_LICENSES.md](docs/THIRD_PARTY_LICENSES.md)。重点：Markwon（Apache-2.0）、CommonMark（BSD-2-Clause）、OkHttp/Okio（Apache-2.0）、Kotlin/kotlinx（Apache-2.0）、AndroidX/Compose（Apache-2.0）；**JLaTeXMath / jlatexmath-android 0.2.0 为 GPL-2.0**（上游 JLaTeXMath 为 GPLv2 with Classpath Exception），作为独立库随 APK 原样分发，未修改。应用内「设置 → 关于 → 开源许可与第三方声明」亦列出。
- **外部服务（非内置 SDK）**：DeepSeek 云端语音/模型服务、用户自配模型服务、可选的自建 Supabase 账号服务均由应用通过 HTTPS 直接调用；**免费体验**则会经发布者托管的 Supabase Edge Function `free-llm` 代理转发给智谱 GLM（上游会收到完整对话上下文，代理不保存正文）；APK 不内置其 SDK、模型或服务端代码，也不含任何真实上游 Key。使用时须遵守对应服务的条款与隐私政策；相关名称/商标归其所有者所有，本项目与之无官方关联或背书。详见 [docs/THIRD_PARTY_LICENSES.md](docs/THIRD_PARTY_LICENSES.md) 的「外部服务」一节。
- 发布者若对 AGPL-3.0 与 GPL-2.0(+Classpath Exception) 组件的组合分发有额外合规要求，请在发布前自行复核。

---

## 发布清单（给发布负责人）

### v1.3.0（默认免费体验）发布清单

> 当前状态（2026-12-29）：功能实现、自动化测试（**620 tests / 0 failures / 0 errors / 2 skipped，53 suites**）、release 构建、签名校验（v2+v3）、Android 16 模拟器 E2E（全新安装默认免费、真实 GLM-4.5-Flash 学习会话、切换 DeepSeek 假 Key、从 v1.2.0 覆盖升级保留 BYOK）与文档更新已完成。正式 APK 为 **9,583,512 字节（约 9.14 MB；SHA-256 `460C1B6E6EBE324C23CD52F046CBB4D4E1B0D8C2A6F79743B2C9F32886AC3F99`）**。

- [x] 默认免费体验：新安装/从未保存设置（`savedAt==0`）且构建含发布者 Supabase URL 时自动启用；无需登录/Key；已有 BYOK/订阅/自定义端点不覆盖。
- [x] 免费体验 UI：首页提示（`home_free_tier_notice`）、设置页「免费体验（发布者代理）」/API Key 占位/顶部说明、隐私说明更新为经发布者代理→智谱、不保存正文；免费体验 429 使用专用中文提示（附原服务端信息）。
- [x] 既有 1.2.0 功能保留：出题设置、FSRS-6 复习提醒、`.ics`、账号/云同步与保险库；1.3.0 的 `provider=CUSTOM` 按既有 `android.settings` 规则同步；上游 Key 不在客户端。
- [x] 自动化：`gradle :app:testDebugUnitTest :app:assembleRelease` → BUILD SUCCESSFUL；620 tests / 0 failures / 0 errors / 2 skipped（53 suites）；`FreeTierTest` 4、`MainViewModelReviewTest` 2 新项、`ApiHelpersTest` 1 新项，`SettingsScreenTest` 更新。
- [x] 模拟器实测（Android 16，1080×2400；已签名 release 包）：全新安装自动免费 + 首页新提示；设置页标签/URL/模型/隐私/版本；真实 GLM-4.5-Flash 学习会话生成合法单选题卡；切换 DeepSeek 假 Key 保存、提示消失、冷启动保持；v1.2.0 发布包（已保存假 Key）覆盖安装 v1.3.0 成功且保留 BYOK。
- [x] 文档：README、`docs/FREE_TIER.md`、`docs/DESIGN_DECISIONS.md` 更新；如实记录未验证项。
- [x] 发布负责人：版本 `versionName = "1.3.0"`、`versionCode = 4`；`gradle :app:testDebugUnitTest :app:assembleRelease` 成功；用既有发布密钥重签 `app-release.apk`，`apksigner verify --verbose --print-certs` 通过 v2+v3，证书指纹 `18d2dc8989a7ba50d9d189aa47257fdcae3de4ff07a36de9f7647348850e0191`（与 v1.0.0/v1.1.0/v1.2.0 一致）；输出 `LearnHarness-unofficial-1.3.0-release.apk`（9,583,512 字节；SHA-256 `460C1B6E6EBE324C23CD52F046CBB4D4E1B0D8C2A6F79743B2C9F32886AC3F99`）；模拟器全新安装/升级验证通过。
- [x] 发布负责人：已上传 `LearnHarness-unofficial-1.3.0-release.apk`（9,583,512 字节）与 `SHA256SUMS.txt`（108 字节）至 GitHub Release [v1.3.0](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.3.0)；Release API 核对 `state=uploaded`、`digest=sha256:460c1b6e…3f99` 与页面/README/发布说明一致；README 下载链接/大小/SHA-256 已回填。发布标签指向提交 `c9a0ed2807c1401ab2940136bf6a97abb79dc525`。
- [ ] 人工清理：测试账号 D 与历史 A/B/C 等测试账号/测试数据；模拟器测试数据/假 Key；不涉及生产账号，凭据不入库。
- [ ] 可选：实体真机、真实 DeepSeek 连接（切 Key 测试用假 Key）、真实模型题量/难度遵循度、深色主题。

### v1.2.0（出题设置 + FSRS-6 复习提醒）发布清单

> 当前状态（2026-12-29）：功能实现、自动化测试（**613 tests / 0 failures / 0 errors / 2 skipped，52 suites**）、debug/release 构建、README/docs 更新、Android 16 模拟器 E2E（真实账号 D + 本地 mock 模型）、v1.2.0 截图、正式 APK 构建/重签与签名校验、GitHub Release 上传和 README 回填均已完成。正式 APK 为 **9,604,191 字节（约 9.16 MB；SHA-256 `509AD7CB0B44A15172088340C88AA91E3888992AFF3190F5C88EC0C72489F79F`）**，已上传 [Release v1.2.0](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.2.0)。测试账号 D 与历史 A/B/C 等数据仍待维护者人工清理。

- [x] 出题设置：全局默认 + 单知识点覆盖 + 本次会话覆盖（摸底/每步检查/每知识点题量、自由练习总题量、难度）；提示词末尾注入「本次出题配置」；旧会话无 `study` 保持旧行为。
- [x] FSRS-6 核心与 41 组共享向量；自评 1/2/3/4=忘记/模糊/记得/轻松，按作答表现预选、可改、同一会话不可重复评分；新卡 Again/Hard/Good/Easy=1/1/2/8 天。
- [x] 复习来源：Android 本地知识要点（`android:note:<noteId>`）自动收录/手动加入/移除/暂停；桌面来源条目（`desktop:graph:*`）同步后保留、可手动移除；现有 Flashcards 保持独立。
- [x] 提醒：每日固定时刻摘要（默认 20:00）、无任务不通知、逾期重复进入次日摘要；稍后 10 分钟/1 小时、明天再提醒；精确/非精确闹钟回退；通知点击打开复习页；通知权限与精确闹钟引导；开机/时间/时区/更新后重排；`.ics` 经 FileProvider/`ACTION_SEND` 分享。
- [x] 账号同步：`shared.review_item` 与 `shared.review_settings` 记录级 LWW；无需 Supabase SQL 迁移；首次登录合并提示包含复习条目；删除为 tombstone、来源缺失抑制防重建；账号切换/清空清理本地复习状态；真实账号 D 复验后云端 7 live / 0 tombstone。
- [x] 自动化：`gradle :app:testDebugUnitTest :app:assembleDebug` → **BUILD SUCCESSFUL**，613 tests / 0 failures / 0 errors / 2 skipped（52 suites；2 skipped 为 Windows 宿主 Robolectric FileProvider 限制），debug APK 构建成功。
- [x] 模拟器实测（Android 16，1080×2400）：出题设置对话框、复习会话、自评与下次日期、复习条实时刷新、每日通知与 10 分钟稍后通知（HOME + `am kill` 后到点送达）、明天再提醒、通知点击回复习根页面、`.ics` 分享；真实 Supabase 跨端同步（账号 D）；最终冷启动 7 条保留、0 suppressed、云端 7 live / 0 tombstone；测试发现并修复的 3 个缺陷已记录（见「本机验证结果」）。
- [x] 文档：README、`docs/REVIEW_AND_QUIZ.md`、`docs/ACCOUNT_SYNC_ANDROID.md`、`docs/DESIGN_DECISIONS.md` 更新；如实记录未用真实模型、未上真机、稍后 1 小时档未单独等待到点、开机/时区重排仅自动化覆盖等限制。
- [x] 发布负责人：`versionName = "1.2.0"`、`versionCode = 3`；`gradle :app:testDebugUnitTest :app:assembleRelease` 成功；用既有发布密钥重签 `app-release.apk`，`apksigner verify --verbose --print-certs` 通过 v2+v3，证书指纹 `18d2dc8989a7ba50d9d189aa47257fdcae3de4ff07a36de9f7647348850e0191`（与 v1.1.0 一致）。在 Android 16 模拟器先安装 v1.1.0 发布包、再 `adb install -r` v1.2.0 发布包成功并启动（`versionName=1.2.0`、`versionCode=3`）；未单独构造 v1.1.0 用户数据验证升级后的数据保留（applicationId、签名密钥、数据目录与存储键未变）。发布后再次用最终签名包在干净数据上启动验证（出题设置入口可见）。
- [x] 发布负责人：上传 GitHub Release 资产 `LearnHarness-unofficial-1.2.0-release.apk` 与 `SHA256SUMS.txt` 至 [v1.2.0](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.2.0)，下载 URL 与 SHA-256 已回填本 README；发布说明含非官方二创、AGPL-3.0、真实限制与未验证范围（见 Release）。
- [x] 发布负责人：补拍 4 张 v1.2.0 界面并加入 `docs/screenshots/13-review.png`、`14-review-chat.png`、`15-review-rating.png`、`16-reminder.png`；README 截图区与 `docs/screenshots/README.md` 已更新。提醒设置/权限/ICS 分享界面未单独入图，实拍证据在仓库外 `review-feature/evidence/`。
- [ ] 人工清理：测试账号 D 与历史 A/B/C 等测试账号/测试数据；不涉及生产账号，凭据不入库。
- [ ] 可选：实体真机通知与厂商省电、稍后 1 小时档真实到点、真实模型题量/难度遵循度抽样、真实跨端并发 LWW、实体真机与深色主题。

### v1.1.0（LearnHarness 非官方二创版，历史）发布清单

> 当前状态：品牌回退的文案、README/docs、图标、测试、APK 构建/签名、模拟器验证、8 张截图重拍、Release 重建与 SHA-256 回填均已完成（2026-12-28，lead 执行）。旧「轻学 Qingxue」品牌 Release 已撤下；新 Release 使用 tag `v1.1.0`。

- [x] 自建 Supabase 项目：已执行 `supabase/schema.sql`、关闭 Confirm email、Project URL + publishable key 配置到本地 `local.properties`（不入库）；真实项目 E2E 已完成登录、首次合并、`android.session/note/settings` 上传、双端只读会话、Vault 解锁/换设备恢复，修复 `desktop:*` 误 tombstone 后以新账号 C 复验通过。A/B 切换隔离、Vault 重设/换 salt、离线/401 仍仅自动化测试覆盖。
- [x] 品牌回退文案（UI/系统提示/文档）：应用 label、首页品牌区、加载页、会话头像、设置「关于」、开源许可弹窗、隐私/权限说明、系统提示统一为「LearnHarness 非官方二创版」；不再以「轻学 Qingxue」作为显示名；技术标识与 `qx-*` 测试数据保留并解释。
- [x] 图标：恢复上游原版 LearnHarness 螺旋图标 + 琥珀「非官方」角标（桌面/安卓共用概念）；Android 为自适应前景（安全区实测最大半径 ≤32.6dp < 33dp）+ 深色背景 `#141414`，无旧书+星/monochrome 残留；启动页底色同步为 `#141414`。模拟器安装后桌面图标、首页与启动画面已实拍核验。
- [x] 启动页/图标底色：`values` 与 `values-night` 的 `splash_background` 及图标背景色资源统一为 `#141414`（白螺旋 + 琥珀「非官方」角标在深色启动底上对比正常）；`window_background` 等主题色未改。最终启动画面观感由发布负责人实机/模拟器核验。
- [x] 技术身份未变：applicationId `com.mychen.qingxue`、namespace/代码包 `com.mychen.learnharness`、versionName `1.1.0` / versionCode `2`、`qingxue_settings`/`qingxue_account`/`qingxue_vault`/`qingxue_sync_meta`、数据目录 `learnharness-data`、vault 加密参数、同步集合/ID、测试账号与发布签名 keystore 均不改；未改版本号。
- [x] 文档与测试：README、`docs/ACCOUNT_SYNC_ANDROID.md`、`docs/DESIGN_DECISIONS.md`、`docs/THIRD_PARTY_LICENSES.md`、`docs/screenshots/README.md` 更新为新品牌并保留真实 E2E 历史；`gradle :app:testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL，393 tests / 0 failures / 0 errors / 0 skipped**（品牌回退后复跑）。
- [x] 旧「轻学 Qingxue」品牌 v1.1.0 Release 已由发布负责人撤下；`Qingxue-1.1.0-release.apk` 不再提供。
- [x] 真实项目 E2E（v1.1.0 技术身份；品牌回退前构建）：已完成登录、首次合并、`android.session/note/settings` 上传、桌面只读 canonical 拉取、真实 Android Keystore 登录态与 Vault 解锁/换设备恢复；首轮发现并修复 `desktop:*` 误 tombstone（`1c0d47d`），修复后以新账号 C 复验通过（上传 5 条、删除 0 条、云端会话 2 条、0 tombstone；再次同步与重启不 tombstone）。A/B 切换隔离、Vault 重设/换 salt、离线/401 仍仅自动化测试覆盖；新品牌包的最终冒烟待后文发布构建项回填。
- [x] 真实项目 E2E 后更新 `docs/ACCOUNT_SYNC_ANDROID.md` §9 的验证状态（首轮 + 修复后新账号 C 复验）。
- [x] 已用独立发布密钥重新构建并签名 `LearnHarness-unofficial-1.1.0-release.apk`（9,337,761 字节；SHA-256 `9CA0D6B5953FE0374A79C877634DA1285719B3E3149B9DCCFE877704B1254369`；`apksigner verify` v2+v3 通过；证书指纹 `18d2dc…0191` 与既有发布密钥一致）。在 Android 16 模拟器覆盖安装（保留旧安装数据）后启动：应用 label/首页/关于为「LearnHarness 非官方二创版」；登录账号 C 后自动同步「上传 0 条 · 采用远端 6 条 · 删除 0 条 · 云端会话 2 条」，云端 0 tombstone；输入同步口令解锁保险库后本机 `api_key` 恢复为测试 Key；桌面端与手机会话只读互见。旧 `com.mychen.learnharness` 与本二创版 `com.mychen.qingxue` 为不同应用，旧数据不迁移、可共存；v1.1.0 后续覆盖安装需同发布密钥。
- [x] 重建 [Release v1.1.0](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.1.0)：新资产 `LearnHarness-unofficial-1.1.0-release.apk` 已上传并核验 SHA-256；发布说明已注明基于 Amos Blomqvist 的 LearnHarness（AGPL-3.0）、非官方社区中文二创、与上游无隶属/未获背书、上游名称/图标/官方发布归其作者所有、恢复上游原版图标 + 「非官方」角标、旧数据不自动迁移、真实 E2E 与未验证范围；旧 Qingxue 资产/Release/tag 已删除。
- [x] 已按新品牌在 Android 16 模拟器重拍 8 张截图并覆盖 `docs/screenshots/` 同名文件（首页含 LearnHarness + 「非官方二创版」徽标、题卡作答、要点、设置、账号与同步、云端会话只读、Vault 已解锁）；测试账号邮箱在账号截图中已裁切。未补：语音录音/识别中、登录/注册表单、Vault 未设置/锁定/重设态、深色主题；真机截图待补。
- [ ] 在实体真机验证真实 Android Keystore 包装（模拟器已通过登录态持久化与 Vault 解锁间接验证）、真实 DeepSeek ASR（需测试 Key）与麦克风权限流程；确认设备无 Keystore 时的退化（token 不持久化/每次需口令）可接受。
- [ ] 可选：按需加入定时同步（如 5–10 分钟）。

### v1.0.0（历史，已完成）

- [x] 用独立发布 keystore 对 `app/build/outputs/apk/release/app-release.apk` 重新签名并校验（`apksigner verify` 通过，v2/v3）；keystore/密码未入库。
- [x] 在 Android 16 模拟器完成端到端验证：配置→测试连接→保存→学习（摸底→计划→题卡→反馈→要点）→练习→要点库→强杀/重装恢复；并验证已签名 release 包可安装启动。真机、链接跳转、系统输入法兼容、长会话滚动、深色主题观感仍未验证（见「已知限制」）。
- [x] 截图放入 `docs/screenshots/` 并更新 README 截图区。
- [x] 创建 GitHub Release、上传已签名 APK；发布说明中注明「非官方社区版」与 AGPL-3.0 / 第三方许可。
- [x] 推送仓库到 GitHub（通过 GitHub REST API 上传）。
- [ ] （可选）运行 `./gradlew :app:lintDebug` 并处理告警；可考虑为 release 开启 R8 并补规则。

## 设计记录

实现细节、协议校验规则、关键坑（Markwon 内联解析器依赖、AndroidView 选项点击、启动加载竞态等）与限制详见 [docs/DESIGN_DECISIONS.md](docs/DESIGN_DECISIONS.md)。
