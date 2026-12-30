# 1.7.0-preview：把模型服务改成“选老师”，技术配置收进高级设置

> 2026-12-30 · 未正式发布 · 基于 1.6.0-preview 的设置信息架构整理；Pro 后端、免费代理、账号同步协议未改。

## 1. 为什么改

1.6.0 解决了入口、导航与题卡居中，但设置页仍然信息过杂：一进来就看到「理阶 Pro」额度/兑换、输入输出 tokens、请求次数、Base URL、API Key、调用说明等。用户希望：

- 把 Pro / 普通两种模型服务改成更好懂的名字，例如「高级教师 / 初级教师」；
- 输入输出 tokens、请求次数、Base URL、Key、连接测试及细节说明等，统一收进一个「高级」菜单；
- 除非主动点进高级设置，普通用户不需要看到这些技术信息。

## 2. 现在的结构

### 2.1 主设置页（默认）

- 顶部：「设置 / 老师 · 账号 · 学习」。
- **选择老师**：
  - **初级教师** ——「免费 · 日常学习够用」，使用发布者免费体验模型；状态「免费 / 使用中」。
  - **高级教师** ——「更强模型 · 适合难题与深度讲解」，使用理阶 Pro；状态「内测中 / 未开通 / 已开通 / 使用中 / 读取中 / 已失效 / 暂不可用」。只有状态已读取且确实未开通/到期时才显示「已失效」，避免启动读取中误报。
  - 当前选择一行：「当前：初级教师 / 高级教师 / 自定义老师」。
- **高级设置** 入口（菜单项/子页）——副标题「开通高级教师 · 查看用量 · 接入自己的模型」；普通使用无需打开。
- 账号与同步、出题与复习、提醒权限、关于/隐私/清空本地数据保留在主设置页（未收进高级设置）。
- 主设置页不再显示：Pro 额度/用量卡片、输入输出 tokens、请求次数、兑换码、Base URL、模型名、API Key、语音识别 Key、连接测试与对应说明。

### 2.2 高级设置（点进后）

- 顶部：「高级设置 / 高级教师开通与用量 · 自定义老师与连接参数」，左上角返回按钮；系统返回先回主设置；离开设置再回来默认回到主设置。
- **高级教师（理阶 Pro）**：账号状态、有效期、输入/输出 tokens、请求次数、缓存命中、套餐、兑换码开通、刷新、重新获取凭证、启用/切回原设置及全部说明。
- **自定义老师（自带模型）**：服务预设、Base URL、模型名、API Key、DeepSeek 语音识别 Key、测试连接、保存设置、测试结果与详细说明。
- 主设置页仍保留关于、隐私与清空本地数据；高级设置只处理模型服务相关技术配置，不显示这些内容。

### 2.3 名字与切换逻辑

- 用户可见的选择名称：**初级教师**（免费体验）/ **高级教师**（理阶 Pro）；高级设置内的自定义接入称为 **自定义老师**。
- 新入口（Landing）与隐藏菜单底部只显示「初级教师 · 免费体验（经发布者代理，每日限额）」「高级教师 · 经发布者代理（内测）」「自定义老师 · 模型名」，不再直接展示 `deepseek-v4-pro`、智谱 GLM 等模型细节。入口仍需向用户披露免费/高级教师经发布者代理。
- 点击「初级教师」：新增 `MainViewModel.useFreeModel()` → `ProManager.useFree()`：
  - 明确切换到免费体验（使用发布者代理 + 随机安装 ID）；**不会**像「切回原设置」那样恢复启用 Pro 前的自定义设置；
  - 保留高级教师权益、本机 Pro 凭证与回退快照；保留独立的 DeepSeek 语音识别 Key；
  - 不发起网络请求；更新 `savedAt`，避免云端旧设置按 LWW 覆盖；
  - 若当前已是初级教师则 no-op；若构建未配置免费服务则报错。
- 点击「高级教师」：
  - 当前已是高级教师：no-op（管理用量/凭证请进高级设置）；
  - 已开通但未使用：调用 `onUsePro` 切换；成功后主卡片显示「使用中」；
  - 未开通/未登录/账号服务不可用：直接进入高级设置，在「高级教师」卡片里登录、兑换或查看错误。
  - 已到期但仍指向高级教师（状态已读取、未开通）：显示「已失效」，点卡片进入高级设置续期或切回。
- 点击「高级设置」：进入高级设置子页。
- `ProManager.stopPro()`（「切回原设置」）语义不变：恢复启用 Pro 前的设置（可能是自定义老师或初级教师），保留权益与凭证。
- 自定义老师（BYOK）配置被覆盖的行为与以前切换服务商一致：点击初级/高级教师会写入新的模型设置；API Key 会从当前设置中移除。独立的 DeepSeek 语音 Key 在 `useFree` 时保留。BYOK 用户若需保留原 Key，请先记录或使用「切回原设置」而非直接点初级教师。
- 错误文案里的设置路径更新为「设置 → 高级设置」；用户可见的 Pro 提示尽量改为「高级教师」（服务端返回的原始提示仍会附带显示）。

### 2.4 未改动

- Pro 后端、额度、兑换码、凭证签发、免费代理与限额、账号同步/保险库契约、`Session.goalSetup` 等全部不变。
- 设置项里的出题与复习、提醒、关于、隐私、清空本地数据未移动。
- 本轮未改 iOS/桌面端；未发布正式版本。

## 3. 验证

### 3.1 自动化

`gradle :app:testDebugUnitTest :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL**：

- **62 个测试套件 / 674 tests / 0 failures / 0 errors / 2 skipped**（2 skipped 为 Windows 宿主 Robolectric FileProvider 限制；1.6.0-preview 为 665 tests）。
- 新增/更新：
  - `SettingsScreenTest`：主设置显示选择老师/高级入口、不显示 Base URL/API Key/tokens；模型表单、测试连接、保存、语音 Key 改在高级设置中验证；免费层显示为初级教师；版本 1.7.0-preview（8）。
  - `ProSettingsUiTest`：主设置显示初级/高级教师、隐藏 Pro 用量与连接细节；点初级教师调用 `onUseFree`；未开通高级教师点入高级设置；高级设置返回主设置；过期但仍指向 Pro 时显示「已失效」并点入高级设置。
  - `ProManagerTest`：`useFree` 切换到免费体验、保留权益/凭证/回退快照、保留语音 Key、无网络请求；已是免费时不重复写入。
  - `MainViewModelTest`：无账号管理器时 `useFreeModel` 直接应用免费设置并持久化。
  - `ProSectionTest`：按钮「兑换并启用高级教师」。
  - `LandingScreenTest`：入口只显示老师名称，不露出模型名/厂商标识。
  - `SettingsReviewSectionTest`：模型设置表单移入高级设置后仍可达。
  - `ApiHelpersTest`：Pro 错误指引与 Base URL 错误路径更新为「设置 → 高级设置」；用户可见文案改为高级教师。
  - `SettingsScreenTest` 中 ASR 的「按量计费」计数随高级设置分层调整。

### 3.2 模拟器实测（Android 16，1080×2400，账号 B，高级教师/Pro 使用中）

APK：`F:\Study\learnharness-release\Lijie-1.7.0-preview.apk`（9,645,008 字节；SHA-256 `3c30c0ff1ca26bc8ea559d9021c3c0b000fd5b127e415f8be8d6dfe67e1cb2ce`；发布密钥 v2+v3；证书指纹同前 `18d2dc89…0e0191`）；从 1.6.0-preview 覆盖安装，数据/登录/Pro 保留。

1. **主设置**：显示「选择老师」、初级教师（免费）、高级教师（使用中）、当前：高级教师、高级设置入口；无 tokens/请求次数/Base URL/API Key/兑换码。
2. **高级设置**：显示高级教师状态、输入/输出 tokens（8,930/4,610）、请求次数 5/1,500、缓存命中 3,840、有效期；下方显示自定义老师、服务预设、Base URL 等；顶部返回可回主设置。
3. **切换**：点「初级教师」→ 初级教师变为使用中、高级教师显示已开通、当前：初级教师；点「高级教师」→ 恢复使用中、当前：高级教师。DB 用量保持 **8,930 输入 / 4,610 输出 / 3,840 缓存 / 5 请求**，说明切换未产生模型请求。
4. **入口/抽屉**：Landing 小字变为「高级教师 · 经发布者代理（内测）」；抽屉底部变为「当前：高级教师」。切换为初级教师期间会相应显示初级教师（入口/抽屉的免费/Pro 披露逻辑由单测与上一版 E2E 覆盖，本轮在设置页确认了选择态）。
5. **其他**：账号与同步、出题与复习等原主设置内容仍在；Pro 仍使用中，历史/会话保留。
6. 本轮模拟器曾在签名前退出，重新启动 AVD 后完成安装与验证（与 App 无关）；冷启动后 SystemUI 出现一次「无响应」系统弹窗，点 Wait 后恢复。

截图（仓库内）：`docs/screenshots/17-landing.png`（更新）、`18-drawer.png`（更新）、`24-settings-teachers.png`、`25-settings-advanced.png`、`26-settings-switch-basic.png`；原始文件在 `F:\Study\qingxue-work\free-llm\ui-1.7-*.png`。

## 4. 未验证 / 限制

- 未上实体真机；未做 Android 深色主题下的设置页截图（浅色已实拍）。
- 未在真实设备上从零体验「高级教师未开通 → 点卡片进高级设置 → 登录/兑换」全程；该路径由 ProSection 既有 E2E、单测与主设置点击测试覆盖；本轮真实设备仅验证已开通 Pro 的切换。
- 未再次发送真实 Pro/免费模型请求（只验证设置与切换，避免额外消耗）；Pro 用量与上一轮一致。
- 名字仅改客户端 UI：服务端返回的套餐名（理阶 Pro（月））与部分服务端错误摘要仍含「理阶 Pro」；错误指引前缀已改为高级教师/初级教师。旧文档与部分历史截图仍保留 Pro 措辞。
- 高级设置当前是设置页内子页，不可通过深链直达；离开设置再回来默认回主设置，未保存的模型表单草稿不会保留在高级页（设置页状态在切换 tab 时可能保留，返回主设置后高级页字段行为以实际为准）。
- 直接点初级教师会覆盖自定义老师当前设置（保留独立语音 Key；不保留自定义 Base URL/模型/API Key）。如需恢复，可在高级设置中重新填写；「切回原设置」仍保留启用 Pro 前的快照。
- 主设置页仍保留「出题与复习」「提醒权限」「关于/隐私/清空数据」等较长的安全与合规说明；本轮按用户点名范围只收起了模型服务技术信息，如需要可继续把这些收进各自子页。
- 未发布正式 Release/商店，未把 APK 作为 GitHub Release 资产；仅本机交付。

## 5. 相关文件

- 设置页：`ui/screens/SettingsScreen.kt`（主设置 `TeacherPicker`/`TeacherOption` + `showAdvanced` 子页）
- 高级教师卡片：`ui/components/ProSection.kt`（标题/按钮改为高级教师，保留 Pro 套餐名）
- 切换：`account/ProManager.kt`（`useFree`）、`ui/MainViewModel.kt`（`useFreeModel`）、`ui/LearnHarnessApp.kt`（`onUseFree`、抽屉提示）
- 入口提示：`ui/screens/LandingScreen.kt`
- 错误/语音识别指引：`network/ApiErrors.kt`、`voice/DeepSeekAsrClient.kt`、`ui/screens/ChatScreen.kt`、`ui/MainViewModel.kt`
- 测试：`SettingsScreenTest.kt`、`ProSettingsUiTest.kt`、`SettingsReviewSectionTest.kt`、`ProManagerTest.kt`、`MainViewModelTest.kt`、`ProSectionTest.kt`、`LandingScreenTest.kt`、`ApiHelpersTest.kt`
- 截图/文档：`docs/screenshots/README.md`、`docs/screenshots/17/18/24/25/26-*.png`、`README.md`、`docs/PRO_ANDROID.md`、`docs/FREE_TIER.md`
