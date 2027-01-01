# 第三方组件与许可说明

本文件汇总「LearnHarness 非官方二创版」（Android）使用的第三方组件及其许可信息，便于用户与发布者核对。它**不是法律意见**；各组件的版权归其各自作者所有，完整许可文本以各组件仓库/发行包为准。

本应用整体以 **GNU AGPL-3.0** 许可发布（见仓库根目录 `LICENSE`，应用内「设置 → 关于 → AGPL-3.0 全文」也可查看）。

## 随 APK 分发的运行时组件

| 组件 | 版本 | 许可 | 用途 / 说明 |
| --- | --- | --- | --- |
| AndroidX Core KTX | 1.17.0 | Apache-2.0 | Android 基础扩展 |
| AndroidX Activity Compose | 1.11.0 | Apache-2.0 | 单 Activity + Compose 入口、返回处理 |
| AndroidX Lifecycle（runtime-compose / viewmodel） | 2.9.4 | Apache-2.0 | ViewModel 与生命周期感知的状态收集 |
| AndroidX Core SplashScreen | 1.0.1 | Apache-2.0 | 启动页（兼容 Android 8–11） |
| Jetpack Compose（BOM 2025.11.01：UI、Foundation、Material 3 1.4.0、UI Tooling 等） | 见 BOM | Apache-2.0 | 全部界面、主题与组件 |
| Compose Material Icons Core | 1.7.8 | Apache-2.0 | 界面图标 |
| Kotlin 标准库 | 2.2.21 | Apache-2.0 | 语言运行时 |
| kotlinx.coroutines | 1.10.2 | Apache-2.0 | 协程、Flow、流式取消 |
| kotlinx.serialization（JSON） | 1.9.0 | Apache-2.0 | 本地 JSON 持久化与协议解析 |
| OkHttp / Okio | 4.12.0 | Apache-2.0 | HTTP、SSE 流式请求、测试连接 |
| Markwon（core、inline-parser、ext-latex、ext-tables、linkify） | 4.6.2 | Apache-2.0 | Markdown 渲染、表格、自动链接、LaTeX 扩展桥接 |
| CommonMark 及 GFM 表格扩展 | 0.13.0 | BSD-2-Clause | Markwon 的 Markdown 解析依赖（Atlassian CommonMark） |
| **JLaTeXMath / jlatexmath-android** | 0.2.0（`ru.noties:jlatexmath-android`） | **GPL-2.0**（见下方说明） | LaTeX 公式排版与渲染 |
| **sherpa-onnx** | 2.0.4（`app/libs/sherpa-onnx-2.0.4.aar`；保留 arm64-v8a 与 x86_64） | Apache-2.0 | 本地离线语音识别运行时；仅分发原生库，不内置模型 |
| **ONNX Runtime** | 随 sherpa-onnx 2.0.4 AAR 分发（`libonnxruntime.so`） | MIT | 本地语音模型推理运行时；随 AAR 原样分发 |

### 关于 JLaTeXMath（GPLv2 + Classpath Exception）

- `ru.noties:jlatexmath-android:0.2.0` 是 JLaTeXMath 的 Android 移植版；其 Maven POM 声明的许可为 **GNU General Public License, version 2**。
- 上游 JLaTeXMath（Scilab / Calixte Denizet 等）采用 **GPLv2 with Classpath Exception**；`jlatexmath-android` 是独立的 Android 适配库，并由 Markwon 的 `ext-latex` 通过 `JLatexMathPlugin` 调用。
- 本应用**未修改**该库源码；它以独立库的形式随 APK 原样分发（包含其内置的 LaTeX 字体资源）。
- 源码与许可：
  - https://github.com/noties/jlatexmath-android
  - https://github.com/opencollab/jlatexmath
  - GPL-2.0：https://www.gnu.org/licenses/old-licenses/gpl-2.0.html
  - Classpath Exception：https://openjdk.org/legal/gplv2+ce.html
- Markwon 的 `ext-latex` 会注册 `MarkwonInlineParserPlugin`；Google 的 Markwon 发行包本身为 Apache-2.0。应用内「设置 → 关于 → 开源许可与第三方声明」同样列出了此项。

> 发布者若对 AGPL-3.0 与 GPL-2.0(+Classpath Exception) 组件的组合分发有额外合规要求，请在发布前自行复核；本仓库已如实保留该库的原始许可信息与来源链接。

### 本地语音运行时与 SenseVoiceSmall 模型（可选下载，不随 APK 分发）

- **sherpa-onnx 2.0.4**（Apache-2.0）：本地离线语音识别运行时。AAR 来自 <https://github.com/k2-fsa/sherpa-onnx/releases/tag/v2.0.4>，文件为 `app/libs/sherpa-onnx-2.0.4.aar`；APK 仅打包 **arm64-v8a** 与 **x86_64** 两个 ABI 的原生库，不含 32 位 ABI。
- **ONNX Runtime**（MIT）：随 sherpa-onnx AAR 分发的推理运行时（`libonnxruntime.so`）；源码与许可见 <https://github.com/microsoft/onnxruntime>。
- **SenseVoiceSmall 模型**（**不随 APK 打包**）：来自 FunAudioLLM / SenseVoice（<https://github.com/FunAudioLLM/SenseVoice>）的语音识别模型权重，采用 sherpa-onnx 转换版本 `csukuangfj/sherpa-onnx-sense-voice-zh-en-ja-ko-yue-2024-07-17`（Hugging Face），按 **FunASR Model Open Source License Agreement v1.1** 使用与分发（<https://github.com/modelscope/FunASR/blob/main/MODEL_LICENSE>）。
  - 我们保留模型名称 `SenseVoiceSmall` 与来源信息；模型仅由用户在设置中主动确认后下载到本机应用私有目录（约 229 MB，`model.int8.onnx` + `tokens.txt`），应用不上传该模型；用户可随时删除。
  - 模型文件 SHA-256：`model.int8.onnx` = `c71f0ce00bec95b07744e116345e33d8cbbe08cef896382cf907bf4b51a2cd51`；`tokens.txt` = `f449eb28dc567533d7fa59be34e2abca8784f771850c78a47fb731a31429a1dc`（应用下载后校验）。

### FSRS-6 间隔重复调度核心（ts-fsrs，MIT）

- `app/src/main/java/com/mychen/learnharness/review/Fsrs.kt` 的 FSRS-6 权重、公式、`round8` 取整与钳制逻辑改编自 **ts-fsrs@5.2.3**（含 5.3.1 / PR #315 学习步骤修正），经由桌面版内置 Flashcards 插件的 `plugins/flashcards/src/scheduler.cjs` 移植；桌面版对应实现为 `src/review/fsrs.ts`。
- ts-fsrs 以 **MIT License** 发布，Copyright (c) 2025 Open Spaced Repetition，来源：https://github.com/open-spaced-repetition/ts-fsrs
- 完整 MIT 许可文本随应用资源保存于 `app/src/main/assets/licenses/FSRS-LICENSE.txt`（同时保留在桌面仓库 `src/review/FSRS-LICENSE.txt`）；本应用按 SPEC 固定 `retention=0.9、learningSteps=[]、relearningSteps=[]、dayStart=0`，未修改权重或公式。

## 仅用于构建 / 测试、不随 APK 分发的组件

| 组件 | 版本 | 许可 | 用途 |
| --- | --- | --- | --- |
| JUnit 4 | 4.13.2 | EPL-1.0 | JVM 单元测试 |
| Robolectric | 4.16.1 | MIT | JVM 上的 Android/Compose UI 测试 |
| OkHttp MockWebServer | 4.12.0 | Apache-2.0 | 网络层测试桩 |
| AndroidX Test Core KTX / Ext JUnit | 1.7.0 / 1.3.0 | Apache-2.0 | Robolectric 集成 |
| kotlinx-coroutines-test | 1.10.2 | Apache-2.0 | ViewModel 协程测试 |
| Compose UI Test（ui-test-junit4 / ui-test-manifest） | 见 BOM | Apache-2.0 | Compose 语义/交互测试 |

## 外部服务（非内置 SDK）

- **DeepSeek 云端语音识别（ASR，可选）**：应用通过 HTTPS 调用 `https://api.deepseek.com/v1/tools/asr`（可在构建期通过 `DEEPSEEK_ASR_BASE_URL` 覆盖）；仅当用户主动点击麦克风并已配置**自己的** DeepSeek Key 时才直连上传录音，按 DeepSeek 的计费与服务条款使用。**应用不内置 DeepSeek 的 SDK、模型或代码**，也不携带任何真实 API Key；`DeepSeekAsrClient` 是独立实现的 HTTP 客户端。
- **理阶 Pro 语音代理（可选，Pro 有效期用户）**：录音经 HTTPS 上传到发布者托管的 Supabase Edge Function `pro-llm` 的 `/v1/tools/asr`，由发布者使用其 DeepSeek Key 调 DeepSeek 语音转写；服务端不保存/不记录音频与转写文本，仅按 Pro 账号记录次数/请求等元数据。单次最长 60 秒，每 30 天最多 300 次，并计入 Pro 现有请求额度（详见 `docs/PRO_ANDROID.md` 与 `docs/PREVIEW_1.9.5.md`）。**客户端不接触发布者 Key**；使用前需在设置打开「语音输入」，Pro 用户选择高级教师时默认开启。
- **DeepSeek / OpenAI 兼容模型服务（用户自配）**：应用不含任何模型服务商代码或 SDK；对话内容发送到用户自行配置的端点，受该服务商条款约束。
- **Supabase 账号与云同步（可选，已实现）**：应用通过 HTTPS 直接调用用户/发布者自建 Supabase 项目的 Auth 与 PostgREST/RPC 接口；不内置 Supabase SDK、服务端代码或密钥（不使用 `service_role`/数据库密码）。项目 URL 与 anon/publishable key 由构建配置提供（缺省为空时账号功能显示未配置）。应用自身的 AGPL-3.0 许可不改变 Supabase 服务及其组件的许可/条款；Supabase 名称与商标归其所有者所有，本项目与之无官方关联或背书。账号数据处理说明见 README 与 `docs/ACCOUNT_SYNC_ANDROID.md`。
- 上述外部服务的名称与商标归其各自所有者所有；本项目与之无官方关联或背书。应用不内置其代码，因此其许可不随 APK 分发，但用户使用对应服务时须遵守其服务条款与隐私政策。

## 上游与致谢

- 教学理念与产品灵感来自 **Amos Blomqvist** 的 **LearnHarness**：https://github.com/amosblomqvist/learnharness
- 「LearnHarness 非官方二创版」（Android）是**独立实现的非官方社区中文二创版**，与上游项目没有隶属关系，也未获得其背书。它遵循上游的 AGPL-3.0 许可与教学思路，但不包含上游桌面版的代码、账号、云同步或插件体系。
- 上游 LearnHarness 的名称、图标与官方发布归其作者所有；本二创版恢复使用上游原版 LearnHarness 图标并叠加「非官方」角标，以明确区分于上游官方应用。官方发布请以 Amos Blomqvist 的上游仓库/渠道为准。

## 许可文本位置

- AGPL-3.0 全文：仓库根目录 `LICENSE`；应用内 `res/raw/agpl_3_0.txt`。
- Apache-2.0：https://www.apache.org/licenses/LICENSE-2.0
- BSD-2-Clause：https://opensource.org/licenses/BSD-2-Clause
- GPL-2.0：https://www.gnu.org/licenses/old-licenses/gpl-2.0.html
- EPL-1.0：https://www.eclipse.org/legal/epl-v10.html
- MIT：https://opensource.org/licenses/MIT
