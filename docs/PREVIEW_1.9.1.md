# 理阶 1.9.1-preview（Android 预览版）— 免费 GLM 发现卡生成修复

> 2026-12-30 · 基于 1.9.0-preview（versionCode 11）· **未正式发布**（最近正式发布仍为 1.3.0）。
> 本版只修复**免费体验（智谱 GLM-4.5-Flash）的 AI 发现卡生成慢/耗时很久后失败**；不改变发现功能、Pro 路径、免费限额或官网内容范围。

## 1. 问题与根因（2026-12-30 实测）

用户反馈：免费体验下生成 AI 发现卡「特别慢、生成很久」，担心免费的 GLM 模型无法正常生成。排查结果：**GLM 免费通道本身可用，但三个因素叠加导致几乎必然长时间后失败**：

1. **GLM-4.5-Flash 默认开启思考模式（thinking）**。智谱文档说明 `thinking.type` 支持 `enabled`（默认）/ `disabled`；1.9.0-preview 的 OpenAI 兼容请求体只发送 `model` / `stream` / `messages`，免费代理 `free-llm` 的字段白名单也没有 `thinking`，因此 App 无法关闭思考。思考内容不会显示在卡片上，用户只看到一直「生成中…」。
2. **Supabase Edge Function 免费计划 150 秒墙钟上限**。修复前用线上免费代理、真实提示词实测：HTTP 200，3.5 秒开始返回，**145.8 秒时流被切断**；期间只收到 2,503 字 `reasoning_content`、**0 字正文**、没有 `finish_reason` / `[DONE]`（截断的流仍可能以正常结束呈现）。App 的解析结果为「AI 没有返回内容，请重试或换一位老师」。Supabase 官方限制：Free 150s / Pro 及以上 400s。
3. **GLM 关闭思考后仍可能在 JSON 字符串里写未转义的英文双引号**。真实输出示例：`贝叶斯公式的核心是"逆向思考"`、`被称为细胞的"能量工厂"`，严格 JSON 解析失败。样本中还有代码块包裹、尾部截断等情况。

补充：直连智谱（同一提示词）在思考开启时约 71.8 秒可生成 4 张合法卡；但走免费代理时延迟更高（实测约 146 秒仍未出正文），必然撞上 150 秒上限。因此不能只靠「等久一点」。

## 2. 修复内容

### 2.1 App（1.9.1-preview / versionCode 11）

- **发现请求显式关闭 GLM 思考**：`PromptRequest` 新增 `disableThinking: Boolean = false`；`OpenAiClient` 仅在该值为 `true` 时向请求体追加 `"thinking":{"type":"disabled"}`。`MainViewModel.startDiscoverAiGeneration` 只在「当前老师是免费体验（`FreeTier.isFree(settings)`）」且生成发现卡时设置该开关；Pro 与自定义老师、普通免费对话均不设置。
- **提示词加固 JSON 转义**：`DiscoverAi.systemPrompt` 新增硬性要求：`title`/`summary`/`body`/`tags` 内不要出现英文双引号或反斜杠，需要引用改用中文引号「」或『』；正文分段用 `\n`；不要用代码块包裹输出。
- **解析容错（严格 JSON 失败后的挽救）**：`DiscoverAi.parseResponse` 先按原逻辑严格/宽松解析；若失败，则按字段（title/summary/body/category/level/tags/art/readMinutes）挽救内容完整的卡片，仍经过 `draftToCard` 的全部校验与去重；**尾部截断的残卡丢弃**，不足 4 张由基础卡补位。新增真实 GLM 失败样本 fixture 单测（`app/src/test/resources/discover-ai-glm-malformed.txt`）。
- 版本：`versionName = "1.9.1-preview"`、`versionCode = 11`；applicationId、签名密钥、数据格式不变，可覆盖安装 1.9.0-preview 并保留本机数据/登录/Pro。

### 2.2 免费代理（仅在客户端显式提供时透传）

- `supabase/functions/free-llm/index.ts` 的 `upstreamBody` 白名单加入 `thinking`（原白名单：tools/tool_choice/temperature/top_p/stop/presence_penalty/frequency_penalty/response_format/parallel_tool_calls/seed）。
- **不提供 `thinking` 的旧客户端行为不变**（仍使用上游默认 = 开启思考）；代理不改写提示词、不强制旧版关闭思考、不改模型、不改限额（50/150/1000）与隐私边界。
- 已部署为 `free-llm` **version 5**（`verify_jwt=false`，仍为 `--no-verify-jwt`）；部署后线上响应确认 `thinking` 被转发（新请求 `reasoningChars=0`）。

## 3. 验证

### 3.1 直连智谱 GLM-4.5-Flash（同一真实提示词，对照根因）

| 组合 | 首包 | 总耗时 | 思考字数 | 正文长度 | 结果 |
| --- | --- | --- | --- | --- | --- |
| 原提示词 + 思考开启（默认） | 0.5s | 71.8s | 2,101 | 1,396 | 4/4 卡合格 |
| 原提示词 + 思考关闭 | 30.1s | 54.2s | 0 | 1,592 | JSON 因未转义引号失败 |
| 原提示词 + 思考关闭 + `response_format=json_object` | 9.1s | 35.5s | 0 | 1,512 | 仍因未转义引号失败 |
| **加固提示词 + 思考关闭**（采用） | 20.2s / 13.2s | **46.5s / 33.9s** | 0 | 1,508 / 1,509 | **4/4 合格，2/2** |
| 加固提示词 + 思考开启 | 21.9s | 116.7s | 4,121 | 1,563 | 4/4 合格（太接近 150s，不采用） |

### 3.2 线上免费代理（修复前后）

- **修复前（1.9.0-preview 请求形状）**：HTTP 200；3.5s 开始；**145.8s 被切断**；`reasoning_content` 2,503 字；正文 0；无 finish；App 判定「AI 没有返回内容」。
- **修复后（1.9.1-preview 请求形状：加固提示词 + `thinking={"type":"disabled"}`）**：
  - 完整生成 1：HTTP 200；首包 30.3s；总 **63.1s**；`reasoningChars=0`；正文 1,985 字；finish=stop；严格 JSON 因未转义引号失败 → **App 容错解析挽救出 4/4 张卡**（真实样本已入 fixture 单测）。
  - 完整生成 2：HTTP 200；首包 28.6s；总 **60.0s**；`reasoningChars=0`；正文 1,643 字；严格 JSON 合法，**4/4 张卡合格**。
  - 另有 2 次（1 次默认思考短请求、1 次新请求）命中智谱上游 **HTTP 429「上游免费模型当前繁忙或达到提供方限额」**；代理原样返回 429，App 显示错误并保留旧卡，可稍后重试。该 429 来自免费模型侧限流/排队，不是本修复引入。
- 结论：不再出现「146 秒只有思考、没有正文、被 150s 切断」的必然失败；免费 GLM 生成 4 张卡约 **60 秒**（本次观测含 28–30 秒首包排队，以及约 30 秒生成），无正文的问题已解决；免费模型偶发 429 仍属上游限制。

### 3.3 自动化测试

- `gradle :app:testDebugUnitTest :app:assembleRelease` → **BUILD SUCCESSFUL**；**70 suites / 757 tests / 0 failures / 0 errors / 2 skipped**（2 skipped 为 Windows 宿主 Robolectric FileProvider 既有路径限制；1.9.0-preview 为 752 tests）。
- 新增测试：
  - `OpenAiClientTest`：`disableThinking sends glm thinking disabled without changing other fields`；既有请求格式测试断言默认不发送 `thinking`。
  - `DiscoverAiTest`：`parseResponse recovers cards when glm leaves unescaped quotes in body`、`... when trailing card is truncated`、`parseResponse recovers real glm sample with unescaped inner quotes`；提示词测试断言 JSON 转义硬性要求。
  - `MainViewModelTest`：`discover ai disables glm thinking for free tier requests`；既有自定义老师发现测试断言不设置 `disableThinking`。
  - `SettingsScreenTest`：关于页版本断言更新为 `版本 1.9.1-preview（11）`。
- 模拟器首轮安装发现并修复：解析兜底正则中的 `}` 未转义导致 Android ICU `PatternSyntaxException`（JVM 单测不会暴露，App 启动即崩溃）；修复为 `\}` 后重新构建、安装、复验。

### 3.4 模拟器 E2E（免费体验）

- 设备：`lh_android`（Android 16，1080×2400）；从 1.9.0-preview 覆盖安装 1.9.1-preview（versionCode 11），数据/登录/Pro 保留。
- 切到**初级教师（免费体验）**，进入发现页后连续两次点「换一批」：
  - 第 1 次：**12 → 16 张**（约 **31–38 秒**）；新增 `贝叶斯应用`（数学）、`线粒体功能`（生物）、`酸碱平衡`（化学）、`逻辑谬误`（计算机与逻辑），均带 AI 角标。计时由本机快照 `generatedAtMs` 与轮询检测到成功的时间推算（设备时钟与宿主相差约 2.7 秒，已按偏移校正）。
  - 第 2 次：**16 → 20 张**（约 **60 秒**，轮询在 t+60.1s 检测到）；新增 `贝叶斯决策`、`似然比`、`细胞呼吸过程`、`无氧呼吸`；页面同时出现「AI 已生成 4 张发现卡」提示。证据截图 `free-before.png`（16 张）/`free-after.png`（20 张）与日志 `free-e2e-run2.log` 在 `F:\Study\qingxue-work\free-llm\free-discover-debug\e2e\`。
- 两次均无「AI 没有返回内容」/解析失败/429；快照 `lastAttemptFailed=false`、`cards=20`。验收后已切回**高级教师（Pro）**并恢复准尺（`pro-restored.png`）；本机 20 张 AI 卡、收藏 2、发布 1 保留；测试期间曾临时停用准尺避免抢前台，结束后已重新启用。
- 首轮安装复验还发现并修复了容错解析正则 `}` 未转义导致 Android ICU 启动崩溃的问题（见 §3.3）；修复后重新构建/签名/覆盖安装再跑上述两次免费生成。

### 3.5 发布与官网

- **GitHub 预发布**：`v1.9.1-preview`（release id `503549670`；`draft=false`、`prerelease=true`、`make_latest=false`；target `4f1819af6798b8d1c12ff05b09b1adc3caa71928`）；资产 `Lijie-1.9.1-preview.apk`（10,232,075 字节；GitHub digest `sha256:29de0e47f5ab6c9e35c632443e427314e0897a1da0f2d84c4c0e85c645a14525`）与 `SHA256SUMS.txt`（91 字节）。公开下载完整实测：字节 10,232,075、SHA-256 与本地一致；`releases/latest` 仍为稳定版 `v1.3.0`。
- **源码推送**：Android 代码/测试/文档提交本地 `f823f2501d61dfd225082c5b478a5d9e0326d293`（树 `dd85d3e0928dbb3c104b22d6ae78a72781cc82c8`）→ 远程 main `4f1819af6798b8d1c12ff05b09b1adc3caa71928`（树相同，与本地 0 差异；API 推送，13 个文件）；后续仅文档更新不改变 APK/预发布资产。
- **官网**：页面提交本地 `0e5406b3fb72ee8e4d355762195edd23c94582be` → 远程 `0fdef01c1cba683ffca7e8ac820ed1d85881d2e8`（树 `81e547545c0cfe123589982a2777cb53ed59b136`）；线上 `https://m-y-chen.github.io/` 浏览器复验 **29/29 通过**（`F:\Study\qingxue-work\site-review-v0191\live\verify.json`；本地 28/28）。中英双语、预览版徽标、文件名/版本/大小/SHA、6 条安装说明、移动端无溢出、404、控制台 0 错误、APK 与 `SHA256SUMS.txt` Range 206 全部通过；官网功能卡（8）、截图（桌面 6 + Android 12）与品牌仍为 1.3.0 / LearnHarness 旧品牌时期内容，本次未重拍/重写。

## 4. 范围与已知限制

- **仅 1.9.1-preview 及以后版本包含修复**；1.9.0-preview 与更早版本不会自动变快/变稳，仍建议升级到 1.9.1-preview。
- 未改 Pro（`deepseek-v4-pro`）路径、未改自定义老师；普通免费对话仍保持上游默认思考（本次只关闭「发现卡生成」的思考）。
- 未改免费模型（仍为智谱 GLM-4.5-Flash）、限额（50/150/1000）、代理隐私边界或 Supabase 套餐；150 秒墙钟上限仍在。免费模型排队、偶发 429、生成速度波动与内容质量受智谱免费服务与网络影响。
- 修复后免费发现卡生成约 30–60 秒（本次实测约 60 秒）；期间请保持 App 在前台。失败时保留旧卡/基础卡并显示错误，可点「换一批」重试；重新进入发现页在失败后 10 分钟内不会自动重试（既有规则）。
- 容错解析只挽救字段完整、通过长度/分类/插图/重复校验的卡片；不足 4 张仍由基础卡补位；0 张可用仍报错。
- 未上实体真机；未刷新官网功能卡、截图与品牌；未把 APK 放进 Pages 仓库。

## 5. 相关文件

- 代码：`app/src/main/java/com/mychen/learnharness/domain/discover/DiscoverAi.kt`、`domain/prompt/PromptAssembler.kt`、`network/OpenAiClient.kt`、`ui/MainViewModel.kt`
- 测试：`app/src/test/java/com/mychen/learnharness/domain/discover/DiscoverAiTest.kt`、`network/OpenAiClientTest.kt`、`ui/MainViewModelTest.kt`、`ui/screens/SettingsScreenTest.kt`；fixture `app/src/test/resources/discover-ai-glm-malformed.txt`
- 代理：桌面仓库 `F:\Study\learnharness\supabase\functions\free-llm\index.ts`（同时更新 `F:\Study\qingxue-work\free-llm\supabase\functions\free-llm\index.ts` 发布副本；Supabase 线上已部署 v5）
- 诊断证据（仓库外）：`F:\Study\qingxue-work\free-llm\free-discover-debug\`（`probe-*.json` / `proxy-*.json` / `direct-*.json`）；诊断脚本 `probe-free-discover.mjs`、`probe-glm-direct.mjs`、`probe-glm45-hardened.mjs`、`probe-proxy-thinking.mjs`
- 发布/验收：GitHub 预发布 `v1.9.1-preview`（release id `503549670`；APK 10,232,075 字节，SHA-256 `29DE0E47F5AB6C9E35C632443E427314E0897A1DA0F2D84C4C0E85C645A14525`；另附 `SHA256SUMS.txt`）；官网下载区已切换并线上浏览器复验 29/29；Android 发布提交 `4f1819af6798b8d1c12ff05b09b1adc3caa71928`，官网页面提交 `0fdef01c1cba683ffca7e8ac820ed1d85881d2e8`；证据与截图见 `F:\Study\qingxue-work\site-review-v0191\live\` 与 `F:\Study\qingxue-work\free-llm\free-discover-debug\`。
