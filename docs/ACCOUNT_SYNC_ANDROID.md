# 账号、云同步与端到端保险库（LearnHarness 非官方二创版 · Android 实现说明）

本文说明「LearnHarness 非官方二创版」（Android）的可选账号/云同步与 API Key 端到端加密保险库（vault）的实现、配置、数据语义与验证边界。本二创版恢复上游显示名与图标，但技术身份不变：applicationId `com.mychen.qingxue`、`qingxue_*` 本机存储名、数据目录 `learnharness-data` 等均为技术标识，不是产品显示名；账号/同步契约不变。跨端契约以项目后端的 `docs/account-sync-architecture.md`、`supabase/schema.sql`、`tests/fixtures/account-vault-vectors.json` 为准；安卓实现遵循该契约（不含桌面 `desktop.*` 集合，不引入 Supabase SDK）。

## 1. 配置（可选功能）

账号功能是完全可选的：**不配置、不登录时，本地学习、练习、题点库、语音与设置全部照常使用**，不会创建账号绑定，也不会触碰同步元数据。

构建时通过环境变量或 `local.properties`（两者都不入库）提供：

| 值 | 说明 |
| --- | --- |
| `SUPABASE_URL` | 自建 Supabase 项目的 Project URL（如 `https://<ref>.supabase.co`） |
| `SUPABASE_ANON_KEY` | legacy anon JWT 或新的 `sb_publishable_...`；**绝不要** service_role / `sb_secret_...` / 数据库密码 |
| `DEEPSEEK_ASR_BASE_URL` | 可选；覆盖 DeepSeek 云端语音识别地址（默认 `https://api.deepseek.com`，用于 mock/代理） |

- 构建脚本把它们写入 `BuildConfig`；缺失时构建仍成功，账号页显示「账号服务未配置（构建时未提供 SUPABASE_URL / SUPABASE_ANON_KEY）」，本地功能不受影响。
- 后端准备：在 Supabase 项目中执行 `supabase/schema.sql`，并在 Authentication → Sign In / Providers → Email 关闭 **Confirm email**（保持允许注册）；详细步骤见后端 `docs/account-sync-setup.md`。未执行 schema 时客户端会提示「账号服务未初始化」，不清空本地数据。
- 应用只使用公开的 URL + anon/publishable key。`publishable key` 本身可公开；数据安全依赖 RLS 与账号绑定。

## 2. 用户可见行为

### 2.1 入口与未登录

- **入口**：设置页「账号与同步」卡片；首页品牌区的账号按钮。账号页为全屏子页（返回键返回）。
- 未登录：登录 / 注册切换；邮箱、密码（掩码，可切换显示）；注册时昵称 1–30 字；邮箱格式与密码 ≥6 位本地校验；错误中文提示（`invalid_credentials`→邮箱或密码不正确、`user_already_exists`→已注册、`weak_password`、`email_not_confirmed`、`signup_disabled`、`over_request_rate_limit` 等）。
- 忘记密码：本期不提供短信/自助找回；弹窗提示联系项目管理员在 Supabase 控制台重置（或按部署文档操作），本机学习数据不受影响。
- 若项目仍开启 Confirm email：注册返回无 session → 提示「注册成功，但项目仍开启邮箱验证…」，**不视为已登录**、不保存 token、不绑定。
- 未配置：只显示说明与隐私卡片，不显示表单，不发起任何请求。

### 2.2 首次登录 / 切换账号确认

认证成功、拉取 profile 后，根据本机同步元数据决定：

| 情况 | 行为 |
| --- | --- |
| 元数据已绑定当前 uid | 直接登录并同步（同一账号重新登录、应用重启恢复） |
| 元数据未绑定、本机**有**本地数据（会话/要点/已保存设置） | 进入 **MERGE_LOCAL 待确认**：弹出「合并本机数据并登录？」，列出将上传的数据类别；默认推荐「合并并同步」 |
| 元数据未绑定、本机**无**本地数据 | 自动绑定当前 uid 并拉取（新设备空数据只拉取，不上传默认设置） |
| 元数据绑定了**另一个** uid | 进入 **SWITCH_ACCOUNT 待确认**：明确警告将清除本机旧账号的会话、要点、设置、API Key 与本地保险库缓存；云端旧账号数据不受影响 |

- 待确认期间：**不持久化 token、不绑定、不同步、不上传任何本机数据**（登录响应里的 token 只留在内存 pending 状态）。
- 确认 MERGE_LOCAL：清空可能残留的旧保险库/元数据缓存 → 绑定当前 uid → 拉取 → 合并（LWW）→ 推送本机候选；API Key 不会以明文上传（仅在设置同步口令后进入加密保险库）。
- 确认 SWITCH_ACCOUNT：先清理本机旧账号全部学习数据、设置/Key、选择状态与旧保险库 → 清空元数据 → 绑定新 uid → 拉取并同步。**旧账号本机数据不会上传到新账号**；云端旧账号数据不受影响。
- 取消（或关闭确认框）：丢弃 pending 会话（尽力调用登出、清除可能已保存的 token），保持未登录；本机数据与原绑定不变。
- 取消后想切换账号，可再次登录新账号（仍会要求确认）。

### 2.3 登录后

- 资料卡：昵称首字头像占位、昵称、邮箱；**编辑昵称**内联编辑（1–30 字，PATCH `profiles`；若 profile 缺失则 POST 补建自己的行），成功后更新 profiles 并提示。
- 同步卡：状态（尚未同步 / 同步中… / 已同步 / 同步失败）、上次成功同步时间、本次摘要（上传/采用远端/删除/云端会话数）、错误原因与重试提示；「立即同步」；「云端会话（N）」入口。
- 同步修复类错误诚实展示：失败时保留上次成功时间，不显示「已同步」；可重试错误（网络/超时/429/5xx）自动退避重试 3 次（3s → 6s → 12s），手动「立即同步」会重置退避。
- 退出登录（二次确认）：尽力调用服务端 logout；清除本机 token、保险库派生密钥缓存与云端会话列表；**保留本机数据与账号绑定（metadata.userId）**；重新登录同一账号无需确认、继续同步。
- 「清空本地数据」（在设置页，二次确认）：删除本机会话/要点/设置/API Key，同时解除本机账号绑定、清除 token、保险库本地信封与缓存、同步元数据与云端会话列表；**不删除云端数据**；重新登录可再次拉取恢复（API Key 需解锁保险库或重新填写）。确认框与说明均已写明。
- 如需切换账号：先退出登录，再登录其他邮箱；若本机仍绑定旧账号，会走 SWITCH_ACCOUNT 确认流程。
- 账号页底部「账号、数据与隐私」卡片列出云端保存/不保存的内容、口令与密码区别、退出/切换/清空语义、RLS 说明与「不要使用 service_role」。

### 2.4 云端会话（只读）

- 列表读取 `shared.conversation` 全部（电脑 `desktop:*` 与手机 `android:*`），显示标题、来源（电脑/手机）、模式（学习/练习/会话）、更新时间、消息数/要点数；空态与刷新按钮。
- 详情为**只读**：按角色标注（你 / AI 助手）与时间，用 `MarkdownText` 渲染 canonical 的 `messages[].markdown`；附 `notePoints` 要点；**无输入框、不能继续作答/提问、不会修改对方平台的原生会话**。
- 读取桌面 canonical：只读 `messages[].markdown` 与标题/来源/模式/时间/notePoints；未知字段忽略；未知角色与非法消息条目跳过；`schemaVersion > 1` 不崩溃、不覆盖（该记录本轮跳过并提示，下轮重试）；`mode` 非 learn/practice 显示为「会话」；空标题回退「未命名会话」；时间解析容错 `+00:00`。
- 本机 `android.session` 与 `shared.conversation` 是两份独立记录；云端 canonical tombstone 不改本机原生会话（详见 §4）。

## 3. 同步集合与载荷（安卓）

| collection | record_id | payload | client_updated_at | 删除语义 |
| --- | --- | --- | --- | --- |
| `android.session` | `session.id` | 完整 `Session` JSON（原生 kotlinx 形状；含 messages/plan/answers/draft/questionIds 等；本地时间仍为 epoch ms） | `session.updatedAt`（ms→ISO `Z`） | tombstone |
| `android.note` | `note.id` | 完整 `NotePoint` JSON（含 updatedAt） | `note.updatedAt` | tombstone |
| `android.settings` | `settings` | 固定 `{provider, base_url, model, asr:{engine:"deepseek_cloud"}}`，**绝不含 api_key/deepseek_asr_key/token** | 用户显式保存时间 `savedAt`（仅 `savedAt>0` 才上传） | 永不产生 tombstone |
| `shared.conversation` | `android:<sessionId>`（本机）/ `desktop:<chatId>`（桌面） | canonical v1（见 §4） | 会话 `updatedAt`（ms→ISO `Z`） | 随会话删除 → tombstone |
| `account.secrets` | `api_keys` | 加密信封（见 §6）；由 VaultManager 单独写入 | 上次写入时间 | 永不 tombstone；忽略远端 tombstone |

- `desktop.chat` / `desktop.settings` / `desktop.graph` 以及任何未知 collection：**全部忽略**（不拉取应用、不推送、不删除）。
- 推送每批 ≤200 条（服务端硬上限 500）；整批按 LWW 原子处理；`deleted=true` 时 `payload=null`；`client_updated_at` 用 `Instant.toString()`（`Z`）。
- 拉取 `GET /rest/v1/sync_records`：`limit=500`、`offset` 递增直到某页 <500 行；上限 200 页保护；`order=collection.asc,record_id.asc`。时间按时刻解析（`runCatching { Instant.parse } .getOrElse { OffsetDateTime.parse }`），比较用 epoch ms。
- 拉取/推送都带 `apikey` 与 `Authorization: Bearer <access_token>`；Auth 端点（注册/登录/刷新）只带 `apikey`；`profiles` / RPC / 拉取使用用户 access token。
- 推送 RPC：`POST /rest/v1/rpc/push_sync_records`，body `{"p_records":[...]}`；返回本次输入键的当前行。返回行与本地推送状态一致（同一时刻、同 deleted、同规范化 payload 哈希）→ 标记已同步；不一致（被拒/远端较新）→ **采用返回行**（写本机/元数据）；返回行无法解析 → 不覆盖、不标同步、下轮重试。

## 4. 同步引擎语义（`account/SyncEngine.kt`）

同步周期：**拉取全量 → 合并远端（推送前）→ 推送本地脏记录（≤200/批）→ 处理返回行 → 记录 lastSyncedAt**；同一时刻只跑一个周期（`AccountManager` 的 `opsMutex`）；登录后、手动、本地变更去抖（1.5s）触发。

- **流式生成期间暂停同步**：`MainViewModel` 通过 `syncAllowed = { !generation.isGenerating }` 告诉账号层；生成中（含登录/保存设置触发的周期）跳过同步，避免把未完成的 `STREAMING` 会话上传或被远端较新会话覆盖；生成完成/停止/失败/删除后会再次触发。生成中手动点「立即同步」会提示「正在生成回复，请稍后再同步」。其他（如保险库合并）不依赖该周期。

- **账号隔离硬门槛**：`metadata.userId` 必须等于当前登录 uid，否则引擎直接失败、不发起请求；换号必须经确认清理后重新绑定。
- **元数据 = 上次已同步快照**（`qingxue_sync_meta`，私有 SharedPreferences，不上传）：`{version,userId,email,boundAt,lastSyncedAt,records:{collection:{id:{clientUpdatedAt,hash,deleted}}},vault:{configured,clientUpdatedAt,hash}}`。`hash` 为 payload **规范化 JSON**（对象键递归排序）的 SHA-256；tombstone 用常量 `"deleted"`。这样 Postgres `jsonb` 重排对象键后，同一 payload 的哈希仍一致。
- **脏判定**：
  - 本地存在：元数据无此键 / hash 不同 / 元数据 `deleted=true` → 脏，推送（时间取记录时间）；
  - 本地缺失：元数据无此键 → 不推（新设备空数据只拉取）；元数据非删除 → 待推 tombstone（时间取本次 `now`；本地删除时**不立即改元数据**，保留旧快照作为待推信号）；元数据 deleted → 不推；
  - settings / secrets 永不产生 tombstone：settings 仅在 `savedAt>0` 且脏时推送；远端 settings tombstone 记录元数据并忽略（不删除本机、不自动回推；用户之后显式保存且 `savedAt` 晚于 tombstone 才以新写入复活）。
- **LWW**：整条记录；采用远端条件 `R.ts > L.ts`，或 `R.ts == L.ts` 且 L 非 dirty；无 L 时总采用 R；本地待推 tombstone 的 L.ts 取本次 now；同时间戳 dirty 本地推送以服务端 `>=` 胜出。本地存在、元数据 `deleted=true` 视为本地新建（如重建要点）。
- 额外优化（不改变语义）：同时间戳且内容完全相同（例如新设备拉回会话后重新生成的 canonical 与云端一致）→ 采用远端等同于 no-op，直接标记已同步，避免无意义回推。
- **采用远端**：`R.deleted=true` → 删除本机对应记录（session 删除会级联删除该会话要点；这些要点随后按各自旧快照推送 tombstone）并写 tombstone 快照；`R.deleted=false` → 校验并应用（session 经 `SessionRecovery.normalize` 复用启动恢复逻辑；note upsert；settings 仅非敏感字段，保留本机 Key；canonical 只读校验，不改本机会话），元数据记录采用后的状态。payload 无法解析/版本过高/缺字段 → 不修改本机、不更新元数据、记录错误下轮重试（错误文案不含记录内容）。
- **推送被拒**（并发远端更新）：采用返回行——tombstone 删除本机；alive 应用到本机并更新元数据（canonical 返回行只更新元数据与云列表）。
- **canonical 生命周期**：首次登录为全部历史会话生成并上传；会话新增/修改后按 hash 判定更新（`client_updated_at` = 会话 `updatedAt`；若 notes 变化导致 payload 变化但会话时间未变，则同时间戳脏推送覆盖）；会话删除推 tombstone。远端 canonical tombstone 被采用后，本机会话保留但不重新生成/回推；仅当本机会话之后更新（`updatedAt` 晚于 tombstone 时间）才重新生成并复活（按 LWW）。若采用的新远端 canonical 晚于本机会话（例如另一端编辑），本轮不回推本地旧版本。
- **跨平台删除边界（真实双端 E2E 阻塞 bug 修复）**：canonical 的「本地缺失 → tombstone」只允许本机拥有的记录——仅 `android:<sessionId>` 且元数据里存在对应 `android.session` 的同步快照（证明确实曾在本机存在该会话）。`desktop:*` 以及仅从云端只读拉取到、没有本地会话快照的他机 `android:*` canonical **永不被安卓 tombstone**；本地无记录且非本机拥有时，同步引擎视作「无本地状态」（不是「本地已删除」），因此首次登录/新设备/首次合并不会删除远端 canonical，也不会因 `L.ts=now` 拒绝采用更新的桌面 canonical（桌面端后续更新仍会被正常采用）。只有安卓实际删除本机会话（或采用远端 `android.session` tombstone 级联）才推送 `android:*` canonical tombstone。
  - 其他 collection 审计：`android.settings` 无 tombstone（远端 tombstone 忽略且不自动回推）；`account.secrets` 由 VaultManager 处理、无 tombstone；`android.session`/`android.note` 均为安卓平台自有记录，其 LWW/tombstone 语义不变；`desktop.*` 与未知集合全部忽略；`shared.conversation` 的远端 tombstone 只影响云端只读列表，不改本机会话。
  - 旧版影响：若云端 `desktop:*` 已被旧版安卓误标 tombstone，修复版**不会自动复活**它（`desktop:*` 的权威在桌面端）；需桌面端重新发布更新的 canonical（`updatedAt` 晚于该 tombstone 时间）或重置测试账号/云端数据后再做双端验证。
- **本地时间缺失兜底**：session/note 的 `updatedAt` 缺失或为 0 时用 `createdAt`，再缺用本次迁移时间（不统一用 1970）；messages 的 `createdAt` 缺失用会话创建时间；canonical 内时间一律 ISO-8601 UTC 字符串。
- **失败与重试**：拉取/推送失败保留本地数据与未完成元数据、不更新 `lastSyncedAt`；可重试（网络/超时/429/5xx）由 AccountManager 退避重试；账号绑定不一致、401 刷新失败等不可自动恢复的错误交给登录流程。
- **云列表构建**：同步成功后基于元数据快照、远端 canonical 与本地生成的 canonical/返回行构建 `cloudConversations`，按 updatedAt 倒序。失败时保留上次成功列表（首次失败为空）。

## 5. 安卓 → canonical v1（`account/CanonicalConversation.kt`）

canonical 字段：`schemaVersion:1`、`id: android:<sessionId>`、`sourcePlatform:"android"`、`sourceSessionId`、`title`（空→「未命名会话」）、`mode:"learn"|"practice"`、`createdAt`/`updatedAt`（ISO UTC `Z`）、`messages:[{id,role:"user"|"assistant",createdAt(ISO),markdown}]`、可选 `notePoints:[{title,content}]`（取当前要点库中该会话的要点，过滤空标题/内容；空则省略字段）。

学习者可见投影规则：

- 用户消息正文保留（含作答消息）；`draft` 不进入 canonical。
- AI 消息：仅 `COMPLETE`（COMPLETE 解析）与 `STOPPED`（INTERRUPTED 解析，保留已完成部分）进入；`ERROR` 与 `STREAMING` **不进入**；`reasoning` 永不输出。
- `lh-plan` → 「**学习计划**」步骤清单（[已完成]/[进行中]/[待学习]）。
- `lh-question` → 「**题目**」题干 + 选项（`- A. 文本`）。**未作答题只输出题干与选项，绝不输出 answer/reference/explanation**。已作答选择题：你的答案、结果（正确/错误）、正确答案、解析；已作答简答题：仅当 `SessionAnalysis.isShortFeedbackReceived` 为真（提交后存在已完成的 AI 回复）后输出参考答案与解析，否则仅显示等待点评提示。
- `lh-notes` → 「**本课要点**」列表。
- 无效/未完成的结构化块仅以「已省略」占位，**不输出原始 JSON 或错误文本**。
- 不写任何未知扩展字段。

## 6. API Key 端到端加密保险库（`vault/`）

### 6.1 信封与密码学

- 位置：`sync_records` 的 `account.secrets` / `api_keys`，payload 即信封对象（不额外包裹）：
  `{v:1, alg:"AES-256-GCM", kdf:"PBKDF2-HMAC-SHA256", iterations:600000, salt:<Base64 16B>, iv:<Base64 12B>, ciphertext:<Base64 密文||16B tag>}`。
- KDF：PBKDF2-HMAC-SHA256 600000 次 → 256-bit key；AES-256-GCM 128-bit tag；AAD 固定 `learnharness-api-keys-v1`；标准 Base64（带 `=` padding）。
- 性能：PBKDF2 600000 次在 Android 16 模拟器上约需 10–20 秒（属正常；界面显示「处理中…/解锁中…」并串行化操作防止重复提交）；真机通常更快。
- 明文：`{"v":1,"keys":{"DEEPSEEK_API_KEY":"...",...}}`（紧凑 JSON，键排序输出；未知键合并时原样保留）。
- 只有信封 7 字段上云；**同步口令、派生密钥、明文 API Key 不上传、不写日志、不写明文磁盘**。
- 互通性：`VaultCryptoTest` 使用与桌面同步的夹具 `app/src/test/resources/account-vault-vectors.json`（当前 3 组；第 1 组即架构文档 §9.4 固定向量；公开测试口令 `qingxue-test-passphrase-*` 与假 Key `sk-test-*`，**非真实凭据**）以及 §9.4 固定向量，验证「解密得到同一明文」与「同参数加密得到同一 ciphertext」。

### 6.2 口令生命周期（salt / IV）

- **首次设置口令**：云端已有有效 vault → 不覆盖，转锁定并提示先解锁（或重设）；云端无 vault → 新随机 16B salt、派生 key、新随机 12B IV、加密本机当前非空 Key、`client_updated_at=now`、推送。
- **同一口令生命周期写回**（解锁合并本机 Key、保存设置后合并、冲突重试）：**保留 salt/iterations/kdf/alg 不变，只生成新的随机 12B IV**，重新加密新明文，更新 `client_updated_at` 并推送。
- **修改/重设口令**：生成**新 salt**、重新派生、**新 IV**、重新加密并替换云端 vault（旧密文不可恢复）。已解锁时先合并云端旧键+本机 Key；锁定/忘记时仅用本机当前 Key。
- **绝不复用 key + IV**：每次写回随机新 IV（并防御性排除与上一次 IV 相同）；salt 只在改/重设口令时更换。
- 每次写入前先**拉取最新远端**（`api.pullAll` 过滤 `account.secrets`）、用当前 key 解密并合并未知键，再整包写回（整包 LWW）。
- LWW 被拒且返回行 **salt/iterations 相同** → 解密返回行、合并本机期望键、换新 IV 重试（最多 3 次尝试）；返回行 **salt/iterations 不同** → 停止写入、清缓存、锁定并提示输入新口令，**不覆盖远端**；未知 `v/alg/kdf`/异常 iterations → 状态 UNSUPPORTED、不覆盖、提示升级。
- 口令错误（GCM tag 校验失败）→ 明确提示「同步口令不正确」，不修改本地数据/其他集合/远端 vault。
- 每次重写都更新 `metadata.vault`（clientUpdatedAt/hash/configured）。

### 6.3 本机缓存与 Key 映射

- 派生密钥缓存（`qingxue_vault` 的 `derived_key_cache`）= Base64( Android Keystore AES-256-GCM 包装( `v1\n<salt>\n<iterations>\n<Base64 key>` ) )；alias `qingxue_vault_wrap_v1`。磁盘上无明文派生 key/salt。加载失败/损坏即清除缓存。
- 登录会话（`qingxue_account` 的 `session_wrapped`）= Keystore 包装的会话 JSON（access/refresh token、过期时间、用户信息）；alias `qingxue_token_wrap_v1`；磁盘上无明文 token/邮箱/昵称；篡改或解密失败按未登录处理并清除。两个 Keystore alias 由 `AppContainer.accountDeps` 懒加载；未使用账号功能时不触碰 Keystore。测试使用内存 cipher 替身；**真实设备 Keystore 行为待真机/模拟器验证**。
- 信封（`qingxue_vault` 的 `envelope`）只保存最近一次成功同步/采用的云端信封。
- **Key 映射**（`vault/ApiKeyNames.kt`）：当前 provider → `DEEPSEEK_API_KEY` / `OPENAI_API_KEY` / `MOONSHOT_API_KEY` / `DASHSCOPE_API_KEY` / `ZHIPU_API_KEY` / `SILICONFLOW_API_KEY` / `CUSTOM_OPENAI_API_KEY`；DeepSeek ASR Key（provider 非 DeepSeek 时的独立语音 Key）→ `DEEPSEEK_API_KEY`（与模型 Key 共用 canonical 名；provider 为 DeepSeek 时模型 Key 优先，模型 Key 为空才用独立 ASR Key）。
- **解锁时恢复**：当前 provider 的模型 Key 为空 → 从 vault 对应键恢复 `apiKey`；非 DeepSeek 且 `deepseekAsrKey` 为空 → 取 vault `DEEPSEEK_API_KEY`；**不改 `savedAt`**（恢复 Key 不应把默认设置变成「已保存」而上推覆盖云端）。本机非空 Key 优先，并合并进 vault（同 salt、新 IV 写回）。
- **保存设置后**（`AccountManager.onLocalSettingsSaved`）：若已登录且保险库已解锁 → 先合并本机非空 Key 并写回（新 IV），再触发 `android.settings` 同步；未解锁/未设置时不做任何 vault 写入（其他集合照常同步）。\n- **删除 Key 的边界**：安卓版没有从云端保险库删除键的入口，写回只做「合并保留」（桌面端通过 `lastVaultNames` 删除键后，若安卓本机仍保留同名非空 Key，安卓解锁/保存时会按「本机优先」把它重新合并回 vault；若安卓本机也没有该 Key，则不会复活）。这是两端合并策略的预期差异，已在桌面端得到确认。
- 锁定：清除派生密钥缓存，保留信封（状态 LOCKED）；再次写需输入同步口令。
- 退出登录：清除派生密钥缓存与内存状态（保留信封与元数据供同账号下次登录）；切换账号/清空本地数据：清除缓存与本地信封；`vaultStore.clearAll()`。
- 未解锁/未设置：`account.secrets` 不读明文、不写、不 tombstone；其他集合照常同步。

## 7. 本机存储位置

| 存储 | 内容 | 备份 |
| --- | --- | --- |
| `filesDir/learnharness-data/{sessions.json,notes.json}` | 会话/要点（与之前一致） | allowBackup=false 排除 |
| `SharedPreferences: qingxue_settings` | 模型设置（含明文 API Key/ASR Key、savedAt） | 排除 |
| `SharedPreferences: qingxue_account` | Keystore 包装的登录会话密文 | 排除 |
| `SharedPreferences: qingxue_sync_meta` | 同步元数据（上次已同步快照、lastSyncedAt、vault 快照） | 排除 |
| `SharedPreferences: qingxue_vault` | 云端信封 + Keystore 包装的派生密钥缓存 | 排除 |

- 说明：原有哪些明文数据（本机设置中的 API Key）行为不变；保险库只保护**离开本机**的 Key（端到端加密上传）。本地数据目录、会话内容在设备上仍为本机应用私有存储（未额外加密），设备被 root 或备份工具读取时可能泄露；请妥善保管设备与账号。
- 云端 `sync_records`（会话、要点、设置、canonical）为**明文**保存，RLS 只允许本人读写；项目所有者可在 Supabase 控制台查看。只有 `account.secrets` 是端到端加密的。

## 8. 错误处理与保守失败

- `401`：先刷新一次 access token 再重试原请求；刷新失败（`invalid_grant`/refresh token 失效）→ 标记登录过期、清除 token 与保险库缓存、保留本机数据、metadata 与绑定，要求重新登录；重新登录同一账号后继续上传待同步修改。
- `403`：提示无权限或项目未初始化（是否执行 schema.sql）；`404/405`：提示未初始化、执行 schema.sql；`400/422`：提示同步请求被服务端拒绝并带服务端摘要（不盲目重试）；`429`/`5xx`/网络/超时：可重试，自动退避 3 次 + 手动重试；`400/422` 持续失败提示升级/反馈。错误文本绝不包含 API Key、token 或同步口令。
- 远端 payload 无法解析/版本过高：跳过、不覆盖本地、不标记已同步、下轮重试；未知 collection/未知字段忽略；未知 envelope 版本不覆盖。
- 元数据损坏/缺失：`load()` 返回 null，按「首次登录」保守处理——本机有数据时要求用户确认合并；**不会把旧账号数据静默上传新账号**。
- 同步元数据不参与云同步、不随账号数据迁移；`lastSyncedAt` 只在成功周期更新。

## 9. 验证状态与待办（给发布负责人/QA）

已由自动化测试覆盖（**393 个测试** = 阶段2后 287 + 阶段3/4 101 + 双端删除边界回归修复 5）：

- **JVM 逻辑**：`SyncEngineTest`（首次上传、空设备拉取、LWW 冲突、相等时间戳 dirty、删除/重启重推、tombstone 快照保留与空设备不复活、被拒采用返回行、远端 tombstone 级联、canonical 抑制/复活、**首次同步保留远端 desktop:* 与他机 android:* canonical 且不推任何 tombstone、删除本机会话仅 tombstone android:*、远端 desktop canonical 更新被采用**、settings 门槛与 tombstone 忽略、未知集合/坏 payload、账号隔离、批量上限 200、拉取/推送失败保留）；`CanonicalConversationTest`（未作答题不泄露、已作答/简答点评前后、计划/要点、ERROR/STREAMING/reasoning 排除、STOPPED 解析、ISO 时间、桌面 canonical 未知字段/版本过高/非法条目）；`VaultCryptoTest`（共享夹具 + §9.4 向量、错误口令、envelope 版本/算法/KDF 识别、明文编码）；`VaultManagerTest`（设置口令、新设备恢复、未知键合并、同 salt 新 IV、错误口令、salt 变化清缓存不覆盖、重设新 salt、拒绝覆盖已有、未知版本、锁定/合并、同 salt LWW 冲突重试）；`SupabaseHttpTest`（MockWebServer：Auth/错误码、profiles PATCH/POST 回退、拉取分页 500/offset 与 `+00:00` 时间、push RPC 请求体/返回行/错误映射）；`AccountManagerTest`（真实 OkHttp + 内存 Supabase：注册自动绑定、首次合并确认与取消、切换账号确认/清理/隔离、退出保留与重登、401 刷新一次、刷新失败保留数据、清空本地不删云端并可恢复、重启恢复、昵称、未配置/校验、邮箱验证未开、Vault 与设置 Key 整合、**云端正有 desktop:* 时首次合并保留它且删除本机会话只 tombstone android:***）；`SyncTimeAndHashTest`、`AndroidStoresTest`（Robolectric：元数据损坏、token/缓存包装、篡改清除）。
- **UI（Robolectric）**：`AccountScreenTest`（未配置、登录/注册校验与回调、忘记密码、错误/过期、合并/切换确认、已登录资料与同步摘要、云端会话列表/只读详情、口令未设置/锁定/解锁/不支持、内联修改昵称与重设口令、退出确认、同步失败与警告展示）；`AccountEntryTest`（首页与设置入口）；既有 `SettingsScreenTest`/`HomeScreenTest`/`ChatScreenTest` 等回归。
- **未验证/待办**：
  - **真实 Supabase 项目 E2E（lead 执行，首轮 + 修复后复验，均已完成）**：真实项目 + Android 16 模拟器 + 桌面端共享账号 A：登录、首次合并「合并并同步」、`android.session`（seed 1 个）/`android.note`（2 条）/`android.settings` 上传、桌面只读 canonical 拉取、Vault 解锁（约 10–20 秒 PBKDF2 600k 属正常；云端保险库 2 个 API Key；解锁后本机 `qingxue_settings` 的 `api_key` 恢复为测试 Key）均成功；首轮发现并已修复 `desktop:*` canonical 误 tombstone（见上）。**修复后复验（新账号 C，避开账号 A 云端旧 tombstone）**：重装修复版 debug APK（`1c0d47d`）并清空/seed 后登录 C、选「合并并同步」→「上传 5 条 · 采用远端 1 条 · **删除 0 条** · 云端会话 2 条」；云端 14 条记录 **0 tombstone**，桌面 canonical 内容/时间戳不变；再次手动同步与强杀重启自动同步均为「上传 0 条 · 删除 0 条 · 云端会话 2 条」；「云端会话（2）」同时列出电脑与手机会话，桌面端也能打开安卓来源只读详情并正确渲染题卡作答/解析。**仍未覆盖（仅自动化/未做真实走查）**：A/B 账号切换与本机旧账号隔离真机走查、离线/401、Vault 重设口令/跨设备 salt 变化提示、取消合并等 UI 流程、真实 DeepSeek 云端 ASR（无测试 Key）、实体真机/真机 Keystore。
  - **品牌回退说明（本次）**：上述真实双端 E2E 在 v1.1.0 品牌回退前的旧显示名构建上执行（应用标识 `com.mychen.qingxue`）；其后仅改显示名/图标，不改 applicationId、`qingxue_*` 存储名、数据目录、vault 参数、同步集合/ID 或协议，故技术结论保留有效。账号 A/C 与 `qx-*` 测试账号仅作历史测试数据，不作为产品名也无需改名。新品牌包的最终构建、全新安装冒烟与截图由发布负责人回填（见 README「发布清单」）。
  - **真实 Android Keystore**：模拟器上已通过真实登录会话持久化与 Vault 解锁（本机 `api_key` 恢复）间接验证；尚未在实体真机验证。Robolectric 测试使用内存 cipher 替身。若某设备 Keystore 不可用：token 无法持久化（重启需重新登录）、vault 缓存不落盘（每次需重新输入同步口令），不会回退明文。
  - **模拟器 UI 冒烟**：未配置构建下首页品牌/账号入口、账号页「未配置」降级与隐私说明、设置页语音识别与账号与同步入口已检查；真实账号下的登录/合并/同步/Vault 解锁/云端会话由 lead 在真实双端 E2E 验证（见上）。
  - 自动同步仅覆盖：登录后、本地变更去抖、手动、可重试失败退避；**没有定时轮询**（如 5–10 分钟周期）。如需可后续加入。
  - 切换账号采用「退出后登录其他账号 → 确认清理」流程，不提供登录状态下一键切换；忘记密码需管理员在 Supabase 控制台处理；无自助改密码。
  - 只同步安卓集合与只读 canonical；不读取 `desktop.chat`/`desktop.settings`/`desktop.graph`；不提供跨端继续作答/编辑；不支持导入导出。
  - 已知限制（与桌面架构文档一致）：vault 整包 LWW，两台设备离线各自新增不同 Key 时后写者可能覆盖先写者的新增键（已通过「写前先拉取合并」降低风险，极端并发下仍可能丢失一次新增；软件层面无法完全避免）。
  - 本阶段未新增依赖、未修改后端 schema；后端契约未发现偏差。
  - **真实双端 E2E 首轮发现并已修复的阻塞 bug**：安卓首次合并时把只读拉取到的 `desktop:*` canonical 误推 tombstone（根因：推送阶段把「元数据有非删除快照 + 本地缺失」一律当本地删除，未区分记录是否本机拥有；同时合并阶段对非本机拥有的 canonical 误用 `L.ts=now`）。修复：仅本机拥有的 canonical（`android:<sessionId>` 且元数据有对应 `android.session` 快照）允许 tombstone；非本机拥有的 canonical 本地缺失视为无本地状态；新增 4 个 `SyncEngineTest` + 1 个 `AccountManagerTest` 回归。修复提交 `1c0d47d`，全量 393 测试通过；**修复后已在真实环境复验通过**（新账号 C；真实账号 A 云端已被旧版标 tombstone 的 `desktop:*` 不会自动复活，需桌面端重新发布更新的 canonical 或重置测试账号/云端数据）。

### 建议的手工验收步骤

1. **未配置**：不设置 `SUPABASE_URL`/`SUPABASE_ANON_KEY` 构建 → 设置/首页账号入口可见 → 账号页显示「未配置」，本地学习/语音/设置正常；无任何网络请求。
2. **新项目**：按后端 `docs/account-sync-setup.md` 建项目、执行 `supabase/schema.sql`、关闭 Confirm email；把 URL + publishable/anon key 配到 `local.properties` 后重新构建（不要提交该文件）。
3. **A 账号首次合并**：本机已有会话/要点/保存过的设置 → 注册 A → 出现「合并本机数据并登录？」→ 取消（本机不变、云端空、未登录）→ 再登录并「合并并同步」→ 检查 `sync_records` 出现 android.session/android.note/android.settings/shared.conversation；settings 不含 Key。
4. **设置同步口令**：账号页设置口令（≥8 位）→ `account.secrets/api_keys` 出现信封；明文检查不含 Key；退出登录 → 重新登录同一账号（无需确认）→ 保险库锁定 → 输入口令解锁 → Key 恢复。
5. **B 账号/切换**：退出 → 登录 B → 出现「切换账号？」→ 取消（A 绑定/本机数据不变）→ 再登录 B 并确认 → 本机 A 数据被清理、B 云端为空、A 云端数据仍在；B 同步后 A 再看不到 B 数据。
6. **新设备（卸载重装/清空本地数据后）**：登录 A → 本机空数据自动拉取恢复；保险库锁定 → 输口令解锁恢复 Key；新设备默认设置不覆盖云端设置。
7. **冲突/离线**：断网修改 → 同步显示失败并保留本地/上次成功时间 → 恢复网络后重试成功；再次同步不重复上传；两设备分别修改同一会话按 updatedAt LWW；删除会话后在另一端同步消失且不复活。
8. **vault 边界**：错误口令不破坏数据；另一设备重写后本机缓存仍可解锁（同 salt 新 IV）；重设/修改口令后旧设备提示输入新口令且不覆盖远端；未知版本信封（可用 mock/手工改库）不覆盖并提示升级。
