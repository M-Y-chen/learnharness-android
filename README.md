# LearnHarness 非官方二创版（Android）

> 一步一步，把知识真正学会。

「LearnHarness 非官方二创版」是一个**本地优先、无遥测**的安卓学习应用：你配置自己的 OpenAI 兼容模型服务（DeepSeek、通义千问、Kimi、智谱 GLM、硅基流动、OpenAI 或任意自定义端点），输入学习目标，AI 教练会先摸底、制定学习计划、分步讲解、用**原生题卡**检查理解、给出反馈，并在课程节点自动整理**知识要点**。也可以基于已学要点或自定义主题进行**练习**；还可选开启**应用内 DeepSeek 云端语音输入**、**自建 Supabase 账号云同步**、**跨端只读云端会话**与**端到端加密 API Key 保险库**。

- **显示名**：LearnHarness 非官方二创版（应用 label、首页、设置/关于与发布标题统一使用）
- **官网**：<https://m-y-chen.github.io/>（产品介绍、界面预览、下载与账号注册/登录；与 App 账号互通）
- **版本**：1.1.0（versionCode 2）
- **应用标识**：`com.mychen.qingxue`（applicationId；保留既有 v1.1.0 安装/数据并与 v1.0.0 独立共存）；namespace / 代码包保留 `com.mychen.learnharness`（内部标识）
- **系统要求**：Android 8.0+（minSdk 26）；compileSdk / targetSdk 36
- **许可**：GNU AGPL-3.0（见 [LICENSE](LICENSE)）
- **可选云服务**：账号/云同步需你或发布者自建 Supabase 项目（`SUPABASE_URL` + anon/publishable key）；未配置时账号功能显示「未配置」，本地功能全部照常。应用内语音需 DeepSeek Key。详见 [账号、云同步与保险库说明](docs/ACCOUNT_SYNC_ANDROID.md)。
- **性质**：**非官方社区中文二创版**。本二创版基于 Amos Blomqvist 的 [LearnHarness](https://github.com/amosblomqvist/learnharness)（AGPL-3.0）独立实现，与上游项目没有隶属关系，也未获得其背书；上游 LearnHarness 的名称、图标与官方发布归其作者所有。本二创版不是上游官方发布。
- **图标**：恢复上游原版 LearnHarness 图标 + 「非官方」角标，以明确区分于上游官方应用；启动页底色同步为与图标一致的深色 `#141414`。官方发布请以 Amos Blomqvist 的上游仓库/渠道为准。

> 这是社区第三方安卓客户端，不是上游官方 App。本仓库不包含遥测、广告、自动更新或导入导出；账号与云同步为可选功能，只在你主动登录后连接你/发布者自建的 Supabase 项目（本项目本身不运营任何服务器）。
>
> **名称与技术标识（保留不变）**：本二创版撤销了此前「轻学 Qingxue」显示名，恢复上游名称与图标；但为保留现有 v1.1.0 安装数据并与 1.0.0 独立共存，技术身份保持不变：applicationId `com.mychen.qingxue`、namespace/代码包 `com.mychen.learnharness`、SharedPreferences `qingxue_settings` / `qingxue_account` / `qingxue_vault` / `qingxue_sync_meta`、数据目录 `filesDir/learnharness-data/`、旧测试账号前缀 `qx-*` 均保留。以上是技术标识/测试数据，不是产品显示名，也不表示本二创版重新使用「轻学/Qingxue」作为品牌；历史 E2E 账号 A/C 与 `qx-e2e-...@example.com` 等测试账号同样只是测试数据，无需随显示名更改。
>
> **与 1.0.0 的关系**：旧版 1.0.0（`com.mychen.learnharness`，显示名「轻学 LearnHarness」）与本二创版（`com.mychen.qingxue`）的 applicationId 不同，**本机数据不会自动迁移**；两者可共存，卸载旧版会删除其数据；如需保留旧数据请在卸载前自行备份。本期不提供导入/导出。

---

## 功能一览

### 1. 学习 / 练习（首页 · 学习 tab）

- 顶部品牌区：两行布局——`LearnHarness`（单行粗体）+ 琥珀底「非官方二创版」徽标（完整显示名同时作为品牌区无障碍描述），其下为 tagline「一步一步，把知识真正学会」；右上角账号入口固定显示「账号」，不展示可能被截断的长昵称；未配置模型时显示提示条与「去设置」入口。
- **学习**：填写学习目标（必填）+「我的基础/补充说明」（可选）；「参考已学知识要点」开关（有点要时默认开启）；开始学习。
- **练习**：填写练习主题（可选），或从已有知识要点勾选（可多选，至少一项或填主题）；开始练习。
- **最近会话**：模式徽标、更新时间、标题、教学进度（如 `进度 2/5`）或练习题目数（如 `已出 3 题`）、后台生成中提示；点击继续；右上菜单或长按可删除（二次确认，提示将同时删除该会话生成的知识要点）；空状态引导。
- 表单本地校验；错误即时提示；切换 tab 保留未提交的表单内容；旋转/进程恢复草稿。

### 2. 学习会话

- 顶部：返回、标题与模式/进度、教学进度条（`第 2/5 步 · 当前：…` + 百分比）；更多菜单（查看学习计划 / 查看本课要点 / 删除会话）。
- 消息区：学习者消息气泡、AI Markdown（流式）、可折叠「思考过程」（模型返回 `reasoning_content` 或 `reasoning` 时）、原生题卡、计划/要点提示卡片、错误重试、停止标记。
- 教学流程由系统提示词引导：**摸底 1–3 题 → `lh-plan` 学习计划 → 分步讲解 → 每步用 `lh-question` 检查理解 → 点评反馈纠错 → 总结并用 `lh-notes` 生成要点**。App 不强制步骤，只解析协议并展示。
- 可随时在底部输入框自由追问（多行）；生成中发送按钮变为停止按钮；停止后保留已生成内容。
- 自动滚动到底部；用户上滑阅读时，流式增长不会强行拉回。
- 会话、计划、作答状态、草稿与流式已完成内容持久化；重新打开可恢复。后台生成在离开会话页后继续，回到会话页可继续查看。

### 3. 练习会话

- 复用同一聊天界面；顶部不显示计划进度条，更多菜单不提供学习计划入口。
- 系统提示词约定：**一次只出一题（`lh-question`）→ 收到作答先点评再出下一题 → 默认共 5 题，达到题量或用户说「结束/停止」后简短总结**；用户要求可增减题量；App 不强制限制、可无限继续。
- 基于所选知识要点和/或练习主题出题；所选要点注入系统提示词参考上下文。

### 4. 原生题卡

- 解析 AI 消息中的 ```` ```lh-question ```` JSON 块并以原生 Compose 卡片渲染；支持 **单选 / 多选 / 简答**；题干、选项、解析、参考答案均支持 Markdown（含 LaTeX）。
- 作答前可填写「我的思路」（可选、多行）；答案、解析、参考要点在提交前**不展示**。
- **单选 / 多选**：本地即时判分（多选需所选集合完全一致）；展示回答正确/错误、你的答案、正确答案、解析；正确选项高亮；同时把作答转发给 AI 获取个性化反馈；作答后卡片锁定、保留用户答案与结果。
- **简答**：提交后显示「已提交，等待 AI 点评…」；AI 回复到达后展示参考答案并标记「AI 已点评」；等待状态由消息记录动态推导，重启/重试后自愈。
- **同一题只作答一次**（按题号）；生成中不可作答；选项整行可点（包括点文字），带无障碍描述与选中/对错状态。
- 流式期间隐藏未闭合的 `lh-*` 块并显示「正在整理…」，不会裸露 JSON；无效/未闭合协议块在消息完成后降级为可读代码块并给出提示，不崩溃。

### 5. 知识要点库（要点 tab）

- 按来源会话分组（来源标题 + 日期 + 条数），展示要点标题与 Markdown 内容。
- 搜索（标题或内容）、删除单条要点（二次确认，不影响来源会话）、空状态、无结果状态。
- 勾选多条要点后点「用所选要点练习」→ 直接开始练习会话（若未配置模型服务则提示并跳转设置）。
- 要点来自 `lh-notes` 块，自动保存并按「`sessionId` + 协议 `id` / 标题 / 序号」去重更新（同一要点更新内容保留创建时间）。

### 6. 设置与关于（设置 tab）

- 模型服务预设：**DeepSeek、通义千问、Kimi / 月之暗面、智谱 GLM、硅基流动、OpenAI、自定义**；选择后自动填 Base URL 与常用模型建议（建议模型可点击填入，模型名可手动编辑）。
- Base URL、模型名、API Key（默认密码掩码，可切换显示/隐藏）。
- **DeepSeek 语音识别（可选）**：独立「DeepSeek 语音识别 Key」输入框（同样默认掩码、可切换显示/隐藏）；说明「云端识别、录音会上传 DeepSeek、按量计费、不配置可用系统输入法语音；当前模型为 DeepSeek 时复用上方 API Key」。页面明确不提供本地识别、不自动替代系统输入法。
- 「测试连接」：`GET {base}/models`，有 Key 带 `Authorization: Bearer`，无 Key 不带；成功显示模型数量与名称；失败显示中文错误与 HTTP 状态；**不保存、不记录 Key 内容**。
- 「保存设置」校验：Base URL 合法、模型名非空、非自定义服务必须有 API Key（自定义/本地免鉴权可留空）；保存时规范化 Base URL、模型名与 Key（去掉误粘贴的 `Bearer ` 前缀）。
- 关于：应用名/版本、非官方社区二创声明（基于上游 LearnHarness、无隶属关系、未获背书、上游名称/图标/官方发布归属）、上游致谢/链接、技术标识说明、AGPL-3.0 全文、第三方许可声明、隐私说明。
- 「账号与同步」入口（显示未配置 / 未登录 · 本地模式 / 已登录昵称 / 登录已过期等摘要）→ 账号页。
- 「清空本地数据」：二次确认后清空本机会话、知识要点、设置与 API Key，取消进行中的生成/测试连接，并解除本机账号绑定、清除登录状态、保险库本地信封/缓存与同步元数据；**不会删除云端数据**（重新登录可恢复云端会话/要点/设置，API Key 需解锁保险库或重新填写）。

### 7. 模型请求

- OpenAI 兼容 `POST {base}/chat/completions`，`stream=true`；请求体只含 `model`、`stream`、`messages`。
- SSE 解析：`data:` 行、多行 `data`、注释/keep-alive、`event:`/`id:`/`retry:`、`[DONE]`、`choices[0].delta.content`、`reasoning_content`（兼容 `reasoning` 别名）、`finish_reason`、usage-only 帧、缺失 usage、流内错误事件；兼容偶发**非流式完整 JSON** 响应与 `message` 字段。
- 取消：点停止/删除会话/清空数据时立即 `call.cancel()`，不泄漏连接；超时（连接/读/写/测试连接）有中文提示。
- 错误中文映射并保留服务端摘要（≤300 字符）：401 密钥无效/未授权、403 无权限、404 地址或模型错误、429 频率/额度、5xx 服务异常、400/408/413、超时、DNS、连接失败、TLS 等。**任何错误信息都不包含 API Key。**
- 应用不写网络日志，不使用日志拦截器。

### 8. 云端语音输入（DeepSeek ASR，可选）

- **入口**：会话页底部输入栏左侧的麦克风按钮。仅在用户主动点击时请求 `RECORD_AUDIO` 权限并开始录音；拒绝授权会给出明确提示（不会静默失败）。
- **录音**：`AudioRecord` 采集 16 kHz / 单声道 / PCM16，**仅保存在内存**，约每 200 ms 刷新录音时长（`录音中 m:ss / 最长 2:00`）；可随时「停止」转写或「取消」放弃。到达 **120 秒**上限自动停止并进入识别；≥ 8 MiB 同样本地拦截；低于 200 ms 视为误触，不上传。
- **转写**：`POST {DEEPSEEK_ASR_BASE_URL}/v1/tools/asr`（默认 `https://api.deepseek.com`），`multipart/form-data` 仅含 `file` 字段（文件名 `voice.wav`、`audio/wav`），`Authorization: Bearer <DeepSeek Key>`；总超时 30 秒，**不自动重试**（避免重复扣费）；请求发出前先做 WAV/大小/时长本地校验。识别中可「取消」立即中止请求（不写入草稿）。
- **写入草稿、不自动发送**：识别成功只把文字**追加到当前会话输入框草稿**（中文直接拼接；中英之间、英文单词之间补空格；中文标点后不补），由用户检查后自行发送；不会触发生成、不会自动重试，也不会打断正在进行的生成（生成中麦克风禁用，语音忙时发送/作答/重试会被拒绝并提示）。
- **密钥**：当前模型服务为 DeepSeek 时**复用模型 API Key**；其他服务商时使用设置页新增的「DeepSeek 语音识别 Key」（可选、独立持久化；列于设置中，并在端到端加密 vault 中映射为 `DEEPSEEK_API_KEY`，解锁时可恢复）。未配置 Key 时点麦克风会提示去设置，不会录音。
- **错误中文提示**：400（请求无效）、401（Key 无效/未授权）、402（余额不足）、403（无权限）、404（接口不存在）、408（超时）、413（文件过大）、429（频率/额度）、503（服务繁忙）、其他 5xx、请求超时、网络/DNS/TLS、200 内 `error` 对象、空文本、无法解析等；错误信息保留服务端摘要（≤300 字符），**绝不包含 Key 或音频**。
- **隐私**：录音只在内存暂存并上传 DeepSeek 云端转写，**不写磁盘、不写日志、不保留音频**；识别文本只写入本地草稿（若开启云同步，草稿属于会话内容）。按量计费，受 DeepSeek 服务条款与隐私政策约束。
- **不做本地识别、不替代系统输入法**：安卓版不内置 SenseVoice 等本地语音模型；不配置 DeepSeek 语音 Key 时仍可使用系统键盘自带的语音输入。两种方式互不自动替代。

### 9. 账号与云同步（可选，自建 Supabase）

- **入口**：设置页「账号与同步」卡片与首页品牌区账号按钮（账号页为全屏子页）。未配置 Supabase 时只显示说明与隐私卡片，不显示表单、不发请求。
- **登录/注册**：邮箱 + 密码（掩码可切换）；注册昵称 1–30 字；本地校验邮箱格式与密码 ≥6 位；错误中文提示（已注册、密码错误、未验证、密码太弱、频率限制、未初始化等）；忘记密码给管理员重置指引（本期无短信/自助找回）；若项目仍开 Confirm email，注册成功但无 session 时**不视为已登录**。
- **首次合并 / 切换账号确认**：本机有数据且未绑定时弹「合并本机数据并登录？」（列出会话/要点/设置数量）；绑定另一个账号时弹「切换账号？」，确认后清除本机旧账号的全部会话、要点、设置、API Key 与保险库缓存（云端旧账号数据不受影响）；待确认期间**不持久化 token、不绑定、不上传任何数据**；取消保持未登录与原数据/绑定不变。
- **登录后**：昵称首字头像、昵称与邮箱、内联编辑昵称（PATCH profiles）；同步状态（尚未同步/同步中/已同步/失败）、上次成功同步时间、本次上传/采用远端/删除/云端会话摘要与警告；「立即同步」；「云端会话（N）」；退出登录（二次确认，保留本机数据与绑定）；切换账号需先退出再登录其他邮箱（会再次要求确认清理）。
- **同步内容**：`android.session`（含草稿）、`android.note`、`android.settings`（仅 `{provider, base_url, model, asr:{engine}}`，仅显式保存过才上传、绝不含 Key）、`shared.conversation`（只读 canonical，手机与电脑会话）、`account.secrets`（加密 API Key 保险库）。**忽略** `desktop.chat`/`desktop.settings`/`desktop.graph` 及未知集合。
- **同步时机与算法**：登录后、本地变更约 1.5 秒去抖、手动「立即同步」、可重试失败的 3 次退避（3s/6s/12s）；每轮 **拉取全量（分页 500）→ 合并（LWW）→ 推送本地脏记录（≤200/批）→ 采用被拒/较新的返回行 → 记录 lastSyncedAt**；同时间戳来者覆盖，本地删除先保留旧快照作为待推信号、tombstone 推送成功后才写 deleted 快照并保留（新设备空数据不复活）；远端 payload 不可解析/版本过高不覆盖本地、不标同步、下轮重试；账号绑定不一致时引擎拒绝运行。
- **401/过期**：access token 过期前主动刷新；收到 401 刷新一次后重试原请求；刷新失败标记「登录已过期」，清 token 与保险库缓存，**保留本机数据、同步元数据与绑定**，重新登录后继续上传待同步修改。
- **云端会话（只读）**：列表显示标题、来源（电脑/手机）、模式、更新时间、消息/要点数；详情按角色标注并用 Markdown 渲染 canonical 正文与要点；**无输入框，不能继续作答/提问**；不修改对方平台原生会话；未知字段忽略、`schemaVersion > 1` 不崩溃不覆盖。
- **清空本地数据**：解除账号绑定、清 token、保险库本地信封与缓存、同步元数据与云端会话列表；**不删除云端数据**，重新登录可拉取恢复。

### 10. API Key 端到端加密保险库（同步口令）

- **同步口令**：在账号页单独设置（≥8 位，与登录密码不同）；首次设置生成随机 16B salt 与 12B IV，`PBKDF2-HMAC-SHA256 600000` 次派生 256-bit key，`AES-256-GCM`（128-bit tag，AAD 固定 `learnharness-api-keys-v1`）加密本机当前 API Key 后上传；云端只保存 7 字段密文信封 `{v,alg,kdf,iterations,salt,iv,ciphertext}`，**口令、派生密钥、明文 Key 永不上传、不写日志、不写明文磁盘**。
- **三态与操作**：未设置（设置口令）/ 已锁定（输入口令解锁；忘记口令可重设，旧密文不可恢复）/ 已解锁（显示保管的 Key 数量、锁定、修改口令）；云端已有保险库时「首次设置」不覆盖；未知 `v/alg/kdf` 或异常 iterations 不覆盖并提示升级。
- **salt/IV 生命周期**：同一口令生命周期内写回（保存设置后合并、解锁恢复、冲突重试）**保留 salt/iterations，只换新随机 12B IV**；修改/重设口令才生成新 salt、重新派生、新 IV 整包替换；远端 salt/iterations 与本机缓存不一致 → 清缓存、锁定、提示输入新口令，**不覆盖远端**。
- **合并与恢复**：每次写前先拉最新云端信封、用当前 key 解密并**保留未知键**、合并本机非空 Key（本机优先）再整包写回；LWW 被拒且同 salt → 解密返回行合并后换新 IV 有限次（≤3 次）重试；salt 不同或未知版本 → 停止写入。解锁时恢复本机缺失的当前服务商模型 Key 与非 DeepSeek 的独立 DeepSeek 语音 Key，不改变 `savedAt`。
- **本机缓存**：token 与 Vault 派生密钥缓存分别用 Android Keystore AES-GCM（alias `qingxue_token_wrap_v1` / `qingxue_vault_wrap_v1`）包装后存私有 SharedPreferences；退出登录/切换账号/清空数据/修改或重设口令后清除缓存；口令错误或缓存损坏即失效清除，绝不回退明文。
- **未解锁/未设置**：`account.secrets` 不读明文、不写、不 tombstone；其他集合照常同步。
- 详细契约映射、数据结构、错误处理与手工验收步骤见 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md)。

---

## 界面截图

> 以下为 v1.1.0（LearnHarness 非官方二创版）的 8 张界面截图（文件名固定；发布负责人按新品牌重拍并覆盖同名文件，状态见文末「发布清单」），使用一次性测试账号与测试数据。旧「轻学 Qingxue」品牌 Release 已撤下，旧品牌截图可在 git 历史中查看；截图清单见 [`docs/screenshots/README.md`](docs/screenshots/README.md)。

| 首页 · 学习（LearnHarness 非官方二创版） | 题卡作答、计划与要点 |
| --- | --- |
| <img src="docs/screenshots/01-home.png" width="300" alt="首页"> | <img src="docs/screenshots/03-question-result.png" width="300" alt="题卡作答"> |
| **知识要点库** | **设置：DeepSeek 语音识别、账号入口与关于** |
| <img src="docs/screenshots/05-notes-library.png" width="300" alt="知识要点"> | <img src="docs/screenshots/07-settings.png" width="300" alt="设置"> |
| **账号与同步（同步摘要 / 云端会话入口）** | **同步口令与 API Key 保险库（已解锁）** |
| <img src="docs/screenshots/09-account-sync.png" width="300" alt="账号与同步"> | <img src="docs/screenshots/12-vault-unlocked.png" width="300" alt="保险库"> |
| **云端会话（只读：手机 + 电脑）** | **云端会话只读详情** |
| <img src="docs/screenshots/10-cloud-conversations.png" width="300" alt="云端会话"> | <img src="docs/screenshots/11-cloud-read-only.png" width="300" alt="云端只读详情"> |

> 截图数据：seed 的安卓学习会话、桌面端 mock 会话与两个假 API Key；真实账号邮箱已在截图裁切中隐去。账号 A/C、`qx-*` 测试账号与测试邮箱仅为历史/自动化测试数据，不作为产品名，也无需随显示名更改。真实 DeepSeek 云端语音与真机录音尚未验证（见「已知限制」）。

---

## 安装

**[从 GitHub Releases 下载 APK](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.1.0)**：[`LearnHarness-unofficial-1.1.0-release.apk`](https://github.com/M-Y-chen/learnharness-android/releases/download/v1.1.0/LearnHarness-unofficial-1.1.0-release.apk)（9,337,761 字节，约 8.90 MB；SHA-256 `9CA0D6B5953FE0374A79C877634DA1285719B3E3149B9DCCFE877704B1254369`）。本仓库不提交构建产物；APK 已用独立发布密钥重签（v2+v3，证书指纹与 v1.0.0 相同）。旧「轻学 Qingxue」品牌 v1.1.0 构建及其 Release 已撤下，不再提供 `Qingxue-1.1.0-release.apk`。

> 发布状态：`v1.1.0` 已重新发布——旧「轻学 Qingxue」资产与 Release 已撤下，新资产 `LearnHarness-unofficial-1.1.0-release.apk` 已上传（见上列大小与 SHA-256）。状态见文末「发布清单」。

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

1. 打开「设置」，选择服务商预设（或「自定义」），确认 Base URL 与模型名，粘贴 API Key。
2. 点「测试连接」确认可访问（可选，但推荐）。
3. 点「保存设置」；回到「学习」输入目标开始。

---

## 模型服务配置与预设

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
- 不提供时构建仍成功；账号页显示「未配置」，本地学习、语音与设置不受影响。
- 云端保存：邮箱/昵称（Supabase Auth + profiles）、会话（含草稿）、要点、非敏感设置、只读云端会话 canonical、加密的 API Key 保险库；RLS 仅本人可读写，项目所有者可在 Supabase 控制台查看明文同步数据。云端**不保存**登录密码（仅由 Supabase Auth 校验）、同步口令、派生密钥、明文 API Key 或明文 token。
- 账号页内含「账号、数据与隐私」说明与退出/切换/清空语义；完整实现说明与验收清单见 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md)。

---

## 隐私与安全

- **本机 API Key**：默认保存在应用私有 `SharedPreferences`（`qingxue_settings`，MODE_PRIVATE），不会被本项目上传（本项目没有服务器）、不写日志、不随系统备份/设备迁移（`allowBackup=false` + 排除规则）。本机沙箱内仍为明文（未额外加密），设备被 root 或应用数据被备份工具读取时可能泄露；请妥善保管设备与 Key。
- **API Key 离开本机**：仅当你主动在「账号与同步」设置同步口令并解锁保险库后，本机非空 API Key 才会以 **AES-256-GCM 密文**（同步口令端到端加密，云端无法解密）上传到你/发布者的 Supabase 项目；同步口令、派生密钥与明文 Key 不会上传或写入日志。解锁缓存用 Android Keystore 包装；退出登录/切换账号/清空数据会清除。
- **仅与你配置的服务及你主动使用的云端服务通信**：没有遥测、广告、自动更新、统计 SDK 或自建中转。对话/题卡/要点会发送给你配置的模型服务商；仅当你主动使用应用内语音时录音才上传 DeepSeek 云端转写；仅当你主动登录并同步时才会连接你/发布者配置的 Supabase 账号服务（Auth、profiles、sync_records、push_sync_records）。这些外部服务的数据处理受各自隐私政策/服务条款约束。
- **登录与同步数据**：登录密码仅发送给 Supabase Auth 校验，本机不保存；access/refresh token 以 Keystore 包装密文存本机。登录并同步后，会话（含草稿）、知识要点、非敏感设置与只读 canonical 会以**明文**保存到你/发布者的 Supabase `sync_records`（RLS 仅本人可读写；项目所有者可在控制台查看）；`api_keys` 仅以加密信封保存。同步元数据仅在本机（`qingxue_sync_meta`，不上传）。
- **本地数据**：会话与要点仅存于应用私有目录（`filesDir/learnharness-data/`）；卸载应用或在「设置 → 清空本地数据」会删除全部本机数据（会话、要点、设置与 API Key），并解除本机账号绑定、清除 token、保险库本地信封/缓存与同步元数据。**清空本地数据不会删除云端数据**；重新登录同一账号可再次拉取会话/要点/设置（API Key 需解锁保险库或重新填写）。切换账号需确认并清理本机旧账号数据，云端旧账号数据不受影响；退出登录保留本机数据与绑定，仅清登录状态与保险库解锁缓存。
- **权限**：仅申请 `INTERNET` 与 `RECORD_AUDIO`。不申请存储、相册、位置、通讯录等权限；应用内不做文件或图片上传。`RECORD_AUDIO` 只在用户主动点击麦克风时请求，用于应用内 DeepSeek 云端语音转写；拒绝或未配置 Key 时不会录音。
- **语音输入**：应用内语音为**可选的 DeepSeek 云端识别**：录音只在内存暂存并上传 DeepSeek 云端转写，按量计费；不写入磁盘或日志、不保留音频、识别结果只写入草稿不自动发送。也可继续使用**系统键盘自带的语音输入**（由输入法处理，与 App 无关）。安卓版不提供本地语音识别（无 SenseVoice 等本地模型），两种方式互不自动替代。
- **明文 HTTP 风险**：见上；README、设置页与关于页均已提示。
- **备份**：`AndroidManifest` 声明 `allowBackup=false`，并通过 `res/xml/backup_rules.xml`、`res/xml/data_extraction_rules.xml` 排除 sharedpref/file/database/external 的云备份与设备迁移。

---

## 已知限制

- **仅支持 OpenAI 兼容的 Chat Completions 接口**（`/chat/completions` 与 `/models`）；不支持 Anthropic Messages、Gemini 原生协议或需要特殊鉴权签名的服务（可通过兼容网关/自定义端点接入）。
- **无文件/图片/知识图谱可视化/插件/导入导出/自动更新**；账号与云同步为可选功能，需自建 Supabase；应用内语音仅支持 DeepSeek 云端 ASR，无本地语音模型。
- **账号/云同步**：只同步安卓集合（`android.session`/`android.note`/`android.settings`/`shared.conversation`）与加密保险库；**忽略** `desktop.chat`/`desktop.settings`/`desktop.graph`，互操作仅限只读云端会话；不提供跨端继续作答/编辑。云端会话只读、无输入框。无定时轮询同步（登录后、本地变更去抖、手动、可重试失败退避）；同一时刻只跑一个同步周期；切换账号需先退出再登录其他账号并确认清理；忘记密码需管理员在 Supabase 控制台处理，无自助改密；若项目开启 Confirm email，注册后需管理员关闭或查收邮件，不视为已登录。Vault 整包 LWW：两台设备离线各自新增不同 Key 时后写者可能覆盖先写者的新增键（写前先拉取合并可降低风险，极端并发仍可能丢失一次新增）。
- **真实云服务与 Keystore 验证**：本仓库的自动化测试使用 MockWebServer/内存 Supabase 与内存 cipher 替身；真实双端 E2E（lead：真实 Supabase + Android 16 模拟器 + 桌面端）已验证真实登录、首次合并、`android.session/note/settings` 上传、桌面只读 canonical 拉取、真实 Android Keystore 登录态与 Vault 解锁恢复 Key；首轮发现并已修复「首次合并误 tombstone 桌面 canonical」阻塞 bug（`1c0d47d`），修复后以新账号 C 复验：桌面 canonical 保留、删除 0 条、双端云端会话互见、再次同步与重启均不 tombstone。**仍待补**：A/B 切号/隔离、Vault 重设/跨设备 salt 变化、离线/401 真机场景、实体真机与深色主题；真实 DeepSeek ASR 待 Key。若设备 Keystore 不可用：token 无法持久化（重启需重新登录）、vault 缓存不落盘（每次需重新输入同步口令），不会回退明文。完整验收步骤见 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md) §9。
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
- **模拟器验证范围**：已在 Android 16 模拟器完成真实安装与端到端验证（配置→测试连接→学习摸底→题卡判分→计划→讲解/公式→简答反馈与要点→要点库→练习→重启恢复）；未在实体真机上验证长会话性能、软键盘/IME 兼容性与深色主题观感；自动化测试使用 Robolectric SDK 35（当前 JDK 17 下 Robolectric 的 SDK 36 需要 Java 21；compileSdk/targetSdk 为 36）。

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

### 本机验证结果（最终交付时）

- `gradle :app:testDebugUnitTest :app:assembleDebug`：**BUILD SUCCESSFUL**，**393 个测试全部通过**（0 failures / 0 errors；阶段 1 为 238、阶段 2 为 287；阶段 3/4 新增 101 个账号/同步/保险库/UI/存储测试；双端 canonical 删除边界回归修复新增 5 个），debug APK 已重建（含 Supabase 构建配置；本地配置不入库）。上述为阶段 3/4 的验证记录；品牌回退后仅复跑单元测试（见下条），最终 APK 由发布负责人统一构建。
  - 逻辑与网络（JVM）：`ProtocolParserTest` 33、`PromptAssemblerTest` 22、`SseStreamDecoderTest` 26、`OpenAiClientTest` 22（MockWebServer）、`LearnRepositoryTest` 20、`SessionLogicTest` 17、`SyncEngineTest` 18、`DeepSeekAsrClientTest` 16（MockWebServer）、`SupabaseHttpTest` 15（MockWebServer）、`WavEncoderTest` 13、`ApiHelpersTest` 12、`SettingsAndUrlTest` 11、`QuestionGraderTest` 10、`VaultManagerTest` 10、`VaultCryptoTest` 7、`SyncTimeAndHashTest` 6、`MarkdownInlineLatexTest` 4；`MainViewModelTest` 21、`VoiceViewModelTest` 12、`AccountManagerTest` 15（真实 OkHttp + 内存 Supabase）、`CanonicalConversationTest` 11。
  - UI / Robolectric：`AccountScreenTest` 16、`ChatScreenTest` 12、`SettingsScreenTest` 10、`QuestionCardTest` 8、`ChatScreenVoiceTest` 7、`HomeScreenTest` 6、`NotesScreenTest` 5、`AccountEntryTest` 4、`AndroidStoresTest` 4（token/vault 包装与元数据存储）。
- **品牌回退（LearnHarness 非官方二创版）验证**：仅改用户可见文案、首页品牌区布局、README/docs 与测试期望；`gradle :app:testDebugUnitTest --console=plain` → **BUILD SUCCESSFUL**，**393 tests / 0 failures / 0 errors / 0 skipped**（`HomeScreenTest` 6、`SettingsScreenTest` 10、`AccountEntryTest` 4、`PromptAssemblerTest` 22 等全部通过；提示词测试新增身份断言）。技术身份（applicationId、namespace、versionName/versionCode、`qingxue_*` prefs、`learnharness-data`、vault/同步协议）未变。**最终 APK 构建、签名、模拟器覆盖安装冒烟、截图重拍与 SHA-256 回填已由发布负责人完成**（见下方发布清单与「安装」节）。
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
- **未在真实环境验证/待补**：A/B 账号切换与本机旧账号隔离的真机走查、离线/401 真机场景、Vault 重设口令新 salt 与跨设备 salt 变化提示、取消合并等 UI 流程、真实 DeepSeek ASR（需 Key + 可用麦克风）、实体真机与深色主题；云端只读会话详情真机渲染已由新账号 C 复验覆盖（安卓只读列表与详情、桌面端打开安卓来源详情）。真实 Android Keystore 已在模拟器上经登录会话持久化与 Vault 解锁间接验证，但尚未在实体真机上验证。完整验收步骤见 [docs/ACCOUNT_SYNC_ANDROID.md](docs/ACCOUNT_SYNC_ANDROID.md) §9。

### 测试覆盖概览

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
│   ├── THIRD_PARTY_LICENSES.md     # 第三方组件许可说明
│   ├── ACCOUNT_SYNC_ANDROID.md     # 账号/云同步/保险库实现、语义与验收清单
│   └── screenshots/                # v1.1.0 截图（已按新品牌重拍）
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
│       │   │   ├── domain/…（protocol、prompt、判分、进度、恢复、BaseUrl、预设、校验、时间、标题）
│       │   │   ├── network/…（OpenAiClient、SSE/Chunk 解析、错误映射、模型列表）
│       │   │   ├── voice/…（VoiceModels、WavEncoder、VoiceRecorder、DeepSeekAsrClient）
│       │   │   ├── vault/…（VaultCrypto、VaultModels、VaultStore、SecretCipher、VaultManager、ApiKeyNames）
│       │   │   └── ui/…（MainViewModel、LearnHarnessApp、screens 含 AccountScreen/CloudConversationsScreen、components、theme）
│       │   └── res/（主题、颜色、字符串、图标、启动页、AGPL 原文、备份规则）
│       └── test/
│           ├── java/…（JVM 单测 + Robolectric UI/存储测试，见上；TestSupport/FakeSupabaseServer 为测试替身）
│           └── resources/{robolectric.properties(sdk=35), account-vault-vectors.json（与桌面共享的公开测试夹具，假 Key）}
└── .gitignore                      # 排除 build/、.gradle/、local.properties、keystore、*.apk、*.log 等
```

---

## 许可与上游归属

- 本应用以 **GNU AGPL-3.0** 发布。你可自由使用、修改、分发，但分发修改版本时须遵守 AGPL-3.0（包括向网络用户提供对应源代码等义务）。完整许可见 [LICENSE](LICENSE)。
- **上游致谢**：**LearnHarness 非官方二创版**（Android）是基于 **Amos Blomqvist** 的开源项目 [LearnHarness](https://github.com/amosblomqvist/learnharness)（AGPL-3.0）的**独立衍生作品**：沿用其教学理念与 AGPL-3.0 许可，Android 端为独立实现，**未包含**上游桌面版代码；与上游项目没有隶属关系，也未获得其背书。上游 LearnHarness 的名称、图标、Logo/banner 与官方发布归其作者所有；本二创版恢复使用上游原版 LearnHarness 图标并叠加「非官方」角标，以明确区分于上游官方应用，不冒充官方发布。官方发布请以 Amos Blomqvist 的上游仓库/渠道为准。
- **第三方组件**：见 [docs/THIRD_PARTY_LICENSES.md](docs/THIRD_PARTY_LICENSES.md)。重点：Markwon（Apache-2.0）、CommonMark（BSD-2-Clause）、OkHttp/Okio（Apache-2.0）、Kotlin/kotlinx（Apache-2.0）、AndroidX/Compose（Apache-2.0）；**JLaTeXMath / jlatexmath-android 0.2.0 为 GPL-2.0**（上游 JLaTeXMath 为 GPLv2 with Classpath Exception），作为独立库随 APK 原样分发，未修改。应用内「设置 → 关于 → 开源许可与第三方声明」亦列出。
- **外部服务（非内置 SDK）**：DeepSeek 云端语音/模型服务、用户自配模型服务、可选的自建 Supabase 账号服务均由应用通过 HTTPS 直接调用；APK 不内置其 SDK、模型或服务端代码，也不含任何真实 Key。使用时须遵守对应服务的条款与隐私政策；相关名称/商标归其所有者所有，本项目与之无官方关联或背书。详见 [docs/THIRD_PARTY_LICENSES.md](docs/THIRD_PARTY_LICENSES.md) 的「外部服务」一节。
- 发布者若对 AGPL-3.0 与 GPL-2.0(+Classpath Exception) 组件的组合分发有额外合规要求，请在发布前自行复核。

---

## 发布清单（给发布负责人）

### v1.1.0（LearnHarness 非官方二创版）发布清单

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
