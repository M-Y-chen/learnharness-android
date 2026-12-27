# 轻学 LearnHarness（Android）

> 一步一步，把知识真正学会。

「轻学 LearnHarness」是一个**本地优先、无账号、无遥测**的安卓学习应用：你配置自己的 OpenAI 兼容模型服务（DeepSeek、通义千问、Kimi、智谱 GLM、硅基流动、OpenAI 或任意自定义端点），输入学习目标，AI 教练会先摸底、制定学习计划、分步讲解、用**原生题卡**检查理解、给出反馈，并在课程节点自动整理**知识要点**。也可以基于已学要点或自定义主题进行**练习**。

- **版本**：1.0.0（versionCode 1）
- **包名**：`com.mychen.learnharness`
- **系统要求**：Android 8.0+（minSdk 26）；compileSdk / targetSdk 36
- **许可**：GNU AGPL-3.0（见 [LICENSE](LICENSE)）
- **性质**：**非官方社区安卓版**，基于 Amos Blomqvist 的 [LearnHarness](https://github.com/amosblomqvist/learnharness) 教学理念独立实现；与上游项目没有官方关联，也未获得其背书。

> 这是社区第三方安卓客户端，不是上游官方 App。本仓库不包含账号、云同步、遥测、广告、自动更新、导入导出或与桌面版互通的任何代码。

---

## 功能一览

### 1. 学习 / 练习（首页 · 学习 tab）

- 顶部品牌「轻学 LearnHarness」；未配置模型时显示提示条与「去设置」入口。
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
- 「测试连接」：`GET {base}/models`，有 Key 带 `Authorization: Bearer`，无 Key 不带；成功显示模型数量与名称；失败显示中文错误与 HTTP 状态；**不保存、不记录 Key 内容**。
- 「保存设置」校验：Base URL 合法、模型名非空、非自定义服务必须有 API Key（自定义/本地免鉴权可留空）；保存时规范化 Base URL、模型名与 Key（去掉误粘贴的 `Bearer ` 前缀）。
- 关于：应用名/版本、非官方社区版声明与上游致谢/链接、AGPL-3.0 全文、第三方许可声明、隐私说明。
- 「清空本地数据」：二次确认后清空会话、知识要点、设置与 API Key，并取消进行中的生成/测试连接。

### 7. 模型请求

- OpenAI 兼容 `POST {base}/chat/completions`，`stream=true`；请求体只含 `model`、`stream`、`messages`。
- SSE 解析：`data:` 行、多行 `data`、注释/keep-alive、`event:`/`id:`/`retry:`、`[DONE]`、`choices[0].delta.content`、`reasoning_content`（兼容 `reasoning` 别名）、`finish_reason`、usage-only 帧、缺失 usage、流内错误事件；兼容偶发**非流式完整 JSON** 响应与 `message` 字段。
- 取消：点停止/删除会话/清空数据时立即 `call.cancel()`，不泄漏连接；超时（连接/读/写/测试连接）有中文提示。
- 错误中文映射并保留服务端摘要（≤300 字符）：401 密钥无效/未授权、403 无权限、404 地址或模型错误、429 频率/额度、5xx 服务异常、400/408/413、超时、DNS、连接失败、TLS 等。**任何错误信息都不包含 API Key。**
- 应用不写网络日志，不使用日志拦截器。

---

## 界面截图

以下截图来自 Android 16（API 36）模拟器上的真实运行；模型回复来自本地假 OpenAI 兼容端点（用于演示/验证的测试内容，不是预置课程）。

| 首页 · 学习与最近会话 | 摸底题卡（单选） | 作答反馈与学习计划 |
| --- | --- | --- |
| ![首页](docs/screenshots/01-home.png) | ![摸底题](docs/screenshots/02-question.png) | ![反馈与计划](docs/screenshots/03-feedback-plan.png) |

| 分步讲解（Markdown / 代码 / 行内公式） | 知识要点库 | 练习会话 |
| --- | --- | --- |
| ![讲解](docs/screenshots/04-teaching-math.png) | ![要点库](docs/screenshots/05-notes-library.png) | ![练习](docs/screenshots/06-practice.png) |

| 设置与测试连接 |  |  |
| --- | --- | --- |
| ![设置](docs/screenshots/07-settings.png) | 应用无应用内语音；截图中的键盘由系统输入法提供（含语音听写按钮），语音转文字由输入法完成。 |  |

---

## 安装

**[从 GitHub Releases 下载最新 APK](https://github.com/M-Y-chen/learnharness-android/releases/latest)**（本仓库不提交构建产物）。下载 `LearnHarness-1.0.0-release.apk` 即可；校验 SHA-256 见 Release 说明。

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

---

## 隐私与安全

- **API Key 仅保存在本机**：应用私有 `SharedPreferences`（`learnharness_settings`，MODE_PRIVATE），不会上传到任何由本项目运营的服务器（本项目没有服务器）；不会写入日志，不会随系统备份/设备迁移（`allowBackup=false` + 排除规则）。
  - 说明：Key 在应用沙箱内以明文保存，**未额外加密**；设备被 root 或应用数据被备份工具读取时可能泄露。请妥善保管设备与 Key。
- **仅与你配置的模型服务通信**：没有账号、云同步、遥测、广告、自动更新、统计 SDK 或自建中转。对话/题卡/要点内容会发送给你配置的模型服务商，其数据处理受该服务商隐私政策约束。
- **本地数据**：会话与要点仅存于应用私有目录（`filesDir/learnharness-data/`）；卸载应用或在「设置 → 清空本地数据」会删除全部本地数据（会话、要点、设置与 API Key）。
- **权限**：仅申请 `INTERNET`。不申请麦克风、存储、相册、位置、通讯录等权限；应用内不做语音、文件或图片上传。
- **语音输入**：如需语音输入，可使用**系统键盘自带的语音输入**（如 Gboard/输入法的语音听写）——它由输入法处理，应用本身不申请麦克风权限，也不包含应用内语音。
- **明文 HTTP 风险**：见上；README、设置页与关于页均已提示。
- **备份**：`AndroidManifest` 声明 `allowBackup=false`，并通过 `res/xml/backup_rules.xml`、`res/xml/data_extraction_rules.xml` 排除 sharedpref/file/database/external 的云备份与设备迁移。

---

## 已知限制

- **仅支持 OpenAI 兼容的 Chat Completions 接口**（`/chat/completions` 与 `/models`）；不支持 Anthropic Messages、Gemini 原生协议或需要特殊鉴权签名的服务（可通过兼容网关/自定义端点接入）。
- **无文件/图片/语音/知识图谱可视化/插件/账号/云同步/导入导出/桌面互通/自动更新**；无应用内语音（用系统键盘语音输入替代）。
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

- `gradle :app:testDebugUnitTest`：**BUILD SUCCESSFUL**，测试全部通过（0 failures / 0 errors；含新增的 `MarkdownInlineLatexTest` 行内公式规范化测试）：
  - 逻辑与网络（JVM）：`ProtocolParserTest` 33、`PromptAssemblerTest` 22、`SseStreamDecoderTest` 26、`OpenAiClientTest` 22（MockWebServer）、`LearnRepositoryTest` 20、`SessionLogicTest` 17、`ApiHelpersTest` 12、`SettingsAndUrlTest` 11、`QuestionGraderTest` 10；`MainViewModelTest` 21。
  - UI（Robolectric + Compose）：`ChatScreenTest` 12、`SettingsScreenTest` 9、`QuestionCardTest` 8、`HomeScreenTest` 6、`NotesScreenTest` 5。
- `gradle :app:assembleDebug`：**BUILD SUCCESSFUL** → `app/build/outputs/apk/debug/app-debug.apk`。
- `gradle :app:assembleRelease`：**BUILD SUCCESSFUL** → `app/build/outputs/apk/release/app-release.apk`（debug 签名，待重签）。
- Android Lint：未作为验收门槛运行（`lint { abortOnError = false }`）。
- **正式发布包**：已用独立发布密钥重签为 `LearnHarness-1.0.0-release.apk` 并通过 `apksigner verify --print-certs`（v2/v3）；在 Android 16 模拟器上卸载 debug 版后全新安装并启动到首页（无配置状态）。该 APK 通过 GitHub Release 分发，见 [Release v1.0.0](https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.0.0)（SHA-256 `993B10ADFF8630B0C7B35F6DF2A94B222C85195E00F440E4010727D46DFA0BD0`）。
- **模拟器端到端**（Android 16 / API 36、1080×2400、WHPX、debug 构建；本地假 OpenAI 兼容端点 `http://10.0.2.2:8787/v1`，无 API Key）：
  - 首页输入目标 → 摸底单选题卡 → 选择/提交 → 本地判分（正确、正确答案、解析）+ AI 反馈 + `lh-plan` 计划进度（第 1/3 步、33%）。
  - 发送「continue」→ 分步讲解（标题、列表、粗体、代码块、行内 LaTeX 公式）+ 简答题卡 → 提交简答 → AI 反馈、参考答案、要点保存（2 条）。
  - 要点库按来源会话分组展示、可勾选；用所选要点开始练习 → 练习模式题卡 → 作答后点评并出下一题（已出 2 题）。
  - 设置页显示已保存的自定义端点/模型；「测试连接」成功（发现 2 个模型）；`/api` 请求日志确认应用只访问所配置的模型端点。
  - 卸载重装/强杀重开：会话、计划进度、题卡作答状态、要点库与设置均恢复。
  - 过程中发现并修复：Markwon ext-latex 只识别 `$$...$$` 行内公式而教学提示词使用 `$...$`，已在渲染前规范化（见上）并补单测；修复后模拟器截图确认行内公式正常渲染。
  - 系统输入法的语音听写按钮在输入时可见；App 自身不申请麦克风权限。

### 测试覆盖概览

- **协议**：多块顺序、多个题卡、嵌套代码围栏、普通代码/行内代码保留、~ 围栏与 info 后缀、CRLF、JSON 夹带说明文字、无效 JSON、缺字段、非法 kind/answer/options、multi 校验、short 需 reference、plan 多个 active/重复 id/非法 status、notes 缺字段、未闭合块、未知 `lh-*` 标签、流式隐藏（含未成形围栏如 `` ```lh-q ``、`` `` ``）、普通代码围栏不误伤、中断模式隐藏、连续协议块合并、历史清理、代码块围栏转义。
- **领域**：单选/多选判分、选项规范化、作答消息格式、计划进度、标题、中文时间、题号派生、简答反馈推导（等待/失败/停止/完成/旧回复）、加载恢复（STREAMING→ERROR、题号重算、幂等）、Base URL 规范化/校验/端点拼接、预设完整性、设置校验/规范化/Bearer 前缀。
- **提示词**：学习/练习模式差异、目标/基础/计划快照/参考要点/题目状态/待点评提示、参考要点顺序/去重/跳过已删除、≤30 条且 ≤4000 字符、历史裁剪（旧消息丢弃、最新必留、未作答题卡保护、已作答可裁、ERROR/STREAMING 排除、STOPPED 清理保留、reasoning 不回传）、首条用户消息。
- **仓库**：空目录加载、保存/重载、原子写（无 `.tmp`、`.bak` 保留上一版）、主文件损坏从备份恢复且不污染备份、主/备份均坏不崩溃、要点文件独立恢复、按 id/标题/序号去重更新、跨会话不冲突、级联删除、删除单条、清空、Stale STREAMING 恢复、题号派生、会话顺序。
- **网络**：SSE 标准流/ reasoning / 多行 data / 注释与元数据 / 无空格 data / 无 DONE / 无 finish / DONE 幂等 / usage-only / content 数组 / reasoning 别名 / 流内 error 对象与字符串 / 错误后忽略 / 非流式单行与多行 JSON / 缺失 usage / 非流式错误体 / 空流 / 仅损坏块 / 损坏块跳过 / 纯文本体；HTTP 400/401/403/404/429/500/502/503 映射与摘要、长摘要截断、空体、未知状态、网络异常映射、`/models` 各种形状、`ApiErrors` 多形状提取；MockWebServer 流式成功（请求路径/方法/头/体/模型/stream/消息顺序/Key 不进入 body）、无 Key 不带 Authorization、非流式回退、流内错误、空 200、401/429/5xx/404、读超时、取消及时、连接失败、非法 URL、测试连接成功/无 Key/失败/非法 URL/非标准 body/超时/尾斜杠/粘贴端点后缀。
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
│   └── screenshots/                # 截图占位（由发布流程补充）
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
│       │   │   ├── domain/…（protocol、prompt、判分、进度、恢复、BaseUrl、预设、校验、时间、标题）
│       │   │   ├── network/…（OpenAiClient、SSE/Chunk 解析、错误映射、模型列表）
│       │   │   └── ui/…（MainViewModel、LearnHarnessApp、screens、components、theme）
│       │   └── res/（主题、颜色、字符串、图标、启动页、AGPL 原文、备份规则）
│       └── test/
│           ├── java/…（JVM 单测 + Robolectric UI 测试，见上）
│           └── resources/robolectric.properties（sdk=35）
└── .gitignore                      # 排除 build/、.gradle/、local.properties、keystore、*.apk、*.log 等
```

---

## 许可与上游归属

- 本应用以 **GNU AGPL-3.0** 发布。你可自由使用、修改、分发，但分发修改版本时须遵守 AGPL-3.0（包括向网络用户提供对应源代码等义务）。完整许可见 [LICENSE](LICENSE)。
- **上游致谢**：教学理念、产品结构与「LearnHarness」名称来自 **Amos Blomqvist** 的开源项目 [LearnHarness](https://github.com/amosblomqvist/learnharness)。本安卓版为独立实现，复制了上游的 AGPL-3.0 许可，但**未包含**上游桌面版代码；与上游项目没有官方关联，也未获得其背书。上游名称与相关权利归其作者所有。
- **第三方组件**：见 [docs/THIRD_PARTY_LICENSES.md](docs/THIRD_PARTY_LICENSES.md)。重点：Markwon（Apache-2.0）、CommonMark（BSD-2-Clause）、OkHttp/Okio（Apache-2.0）、Kotlin/kotlinx（Apache-2.0）、AndroidX/Compose（Apache-2.0）；**JLaTeXMath / jlatexmath-android 0.2.0 为 GPL-2.0**（上游 JLaTeXMath 为 GPLv2 with Classpath Exception），作为独立库随 APK 原样分发，未修改。应用内「设置 → 关于 → 开源许可与第三方声明」亦列出。
- 发布者若对 AGPL-3.0 与 GPL-2.0(+Classpath Exception) 组件的组合分发有额外合规要求，请在发布前自行复核。

---

## 发布清单（给发布负责人）

- [x] 用独立发布 keystore 对 `app/build/outputs/apk/release/app-release.apk` 重新签名并校验（`apksigner verify` 通过，v2/v3）；keystore/密码未入库。
- [x] 在 Android 16 模拟器完成端到端验证：配置→测试连接→保存→学习（摸底→计划→题卡→反馈→要点）→练习→要点库→强杀/重装恢复；并验证已签名 release 包可安装启动。真机、链接跳转、系统输入法兼容、长会话滚动、深色主题观感仍未验证（见「已知限制」）。
- [x] 截图放入 `docs/screenshots/` 并更新 README 截图区。
- [x] 创建 GitHub Release、上传已签名 APK；发布说明中注明「非官方社区版」与 AGPL-3.0 / 第三方许可。
- [x] 推送仓库到 GitHub（通过 GitHub REST API 上传）。
- [ ] （可选）运行 `./gradlew :app:lintDebug` 并处理告警；可考虑为 release 开启 R8 并补规则。

## 设计记录

实现细节、协议校验规则、关键坑（Markwon 内联解析器依赖、AndroidView 选项点击、启动加载竞态等）与限制详见 [docs/DESIGN_DECISIONS.md](docs/DESIGN_DECISIONS.md)。
