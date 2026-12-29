# 1.5.0-preview 预览说明（理阶品牌 / 简洁首页 / 理阶 Pro）

> 日期：2026-12-29 · versionCode 6 · `versionName = "1.5.0-preview"` · **未正式发布**。
> 上一预览：1.4.0-preview（versionCode 5：理阶品牌 + 简洁首页）；最近正式发布：1.3.0（versionCode 4）。
> 本文件随源码提交更新；仓库外的证据/截图与临时兑换码在 `F:\Study\qingxue-work\free-llm\`（不进入仓库）。

## 1. 本版改动

### 1.1 品牌与图标（1.4.0-preview 引入，本版继续沿用）

- 显示名临时改为「理阶」（英文副名可 `Lijie`）；应用 label、加载页、首页、系统提示词、关于页、`.ics` 分享文案/PRODID 同步；`LearnHarness` 仅在关于页作事实性署名。
- 原创「阶光 / Step & Spark」图标：深靛渐变底 + 白色三级台阶 + 琥珀光点；自适应前景按 66dp 安全区居中缩放；启动页底色 `#1B174B`；应用图标不再使用上游螺旋素材。
- 关于页保留上游 LearnHarness（AGPL-3.0）署名、非官方声明，并新增「本项目源码」链接。
- 「理阶」为**临时品牌**，正式商标检索/注册（9/41/42/38 类）尚未完成；如有冲突再调整，图标无文字不受影响。

### 1.2 简洁首页（1.4.0-preview 引入）

- 移除：大 Logo 方块、`LearnHarness` 大标题、「非官方二创版」徽标、slogan、首页「账号」入口、大块免费体验横幅、「还没有学习记录」空状态、无要点时的参考要点行、练习无要点提示、常驻 helper 文案。
- 保留/调整：小号「理阶」+ 紧凑「学习/练习」切换；标题「你想学什么？」/「你想练什么？」；学习目标 + 可选基础；开始按钮；免费体验一行小字；出题设置折叠区移到开始按钮下方；最近会话仅有会话时显示；账号入口在设置页。
- 首页标题/间距/按钮与 1.4.0-preview 一致；1.5.0 仅在 Pro 生效时把免费提示换成「理阶 Pro · deepseek-v4-pro（经发布者代理）」。

### 1.3 理阶 Pro（本版新增）

- 账号绑定、发布者托管：Pro 请求走 `pro-llm` Edge Function（发布者 Supabase 项目）转发到 DeepSeek `deepseek-v4-pro`；客户端不持有 DeepSeek Key。
- 内测开通：登录账号 → 设置 →「理阶 Pro」→ 输入兑换码 → 兑换并启用；当前**支付/订阅尚未接入**，仅兑换码。
- 独立凭证：Pro 凭证保存在 `qingxue_pro`（独立 SharedPreferences），不进入 `ModelSettings.apiKey`、不进入设置云同步与 API Key 保险库；只有 Base URL 与当前构建配置的 Pro 代理地址完全一致时才注入。
- 回退：启用 Pro 时保存原模型设置快照；「切回原设置」恢复 BYOK/免费体验；退出登录/清空本地数据/换号会清除 Pro 凭证并回退。
- 额度：按 30 天滚动周期（初始输入 2,000,000 / 输出 300,000 tokens / 1,500 请求，服务端可调）；单次请求输入约 128K tokens、输出 16K tokens 上限；全局月度上限保护。界面读取服务端额度，不硬编码。
- 隐私：Pro 代理记录 token 用量（含缓存命中/推理）用于额度统计，不保存对话正文；上游 DeepSeek 会收到完整上下文；设置页隐私说明已更新。
- 文档：[docs/PRO_ANDROID.md](PRO_ANDROID.md)（客户端/隐私/验证）；服务端见桌面仓库 `docs/pro-tier.md`。

### 1.4 其它

- 版本 `1.5.0-preview`（6）；技术标识（`com.mychen.qingxue`、namespace、`qingxue_*`、日历 UID `@learnharness`）保留以兼容升级/数据/日历事件。
- 桌面端、官网、README（除本仓库顶部与 Pro/首页章节外）以及商店素材尚未同步新品牌/Pro；桌面端、官网仍为旧品牌。

## 2. 构建与安装

- 签名：发布密钥（`learnharness-release.jks`，alias `learnharness`）；v2+v3；证书 SHA-256 `18d2dc8989a7ba50d9d189aa47257fdcae3de4ff07a36de9f7647348850e0191`（与 1.3.0/1.4.0-preview 一致）。
- 同签名可覆盖升级：1.3.0 / 1.4.0-preview → 1.5.0-preview。
- APK 产物在仓库外 `F:\Study\learnharness-release\Lijie-1.5.0-preview.apk`：9,612,240 字节；SHA-256 `cd8a357315185a21c67ae530b3258600d20e11fe5cc22c4b8a7aec179baa94a4`（同目录 `.sha256.txt`）。
- 构建命令：`gradle :app:testDebugUnitTest :app:assembleRelease`。

## 3. 自动化验证

- `gradle :app:testDebugUnitTest :app:assembleRelease` → **BUILD SUCCESSFUL**。
- **58 suites / 649 tests / 0 failures / 0 errors / 2 skipped**（2 skipped 为 Windows 宿主 Robolectric FileProvider 已知限制）。
- 新增测试详见 [docs/PRO_ANDROID.md](PRO_ANDROID.md) §6.1；既有 1.4.0-preview 的 621 tests 全部保留通过。

## 4. 模拟器真实联调

已在 `lh_android`（Android 16）完成：测试账号登录（合并本机数据）→ Pro 未开通默认额度 → 用发放码 #12 兑换 → 状态「使用中」且模型切到 `deepseek-v4-pro` → 首页 Pro 提示 → 真实学习请求 3 次（澄清 1 次 + 第 1 道摸底题 + 作答反馈与第 2 道题；原生题卡/思考流式均正常）→ 用量 5,391 输入 / 2,605 输出 / 1,280 缓存 / 3 请求且与 DB 一致 → 切回原设置恢复免费体验 → 再次启用 Pro → 头像「理」。详细记录、截图清单与已知未验证项见 [docs/PRO_ANDROID.md](PRO_ANDROID.md) §6.2–6.3。

## 5. 已知未完成 / 注意

- 支付（Google Play Billing / 国内商店 IAP）、自动续费、退款/发票、价格公示与消费者权益规则未接入；当前仅内测兑换码。
- 正式商标检索/注册未做；品牌/图标方案仍可调整；桌面端/官网/商店素材仍是旧品牌。
- 合规 P0 清单（桌面 AGPL 全文、完整第三方 notices、JLaTeXMath GPL-2.0、各商店隐私/AI/备案等）未全部完成；Android 关于页已补本项目源码链接。
- Pro 服务端密钥/额度/价格待实测校准；当前内测使用发布者已有的 DeepSeek Key，正式上线前建议改为专用 Key 并设预算告警/轮换。
- 未做实体真机、弱网、高并发、长会话与支付回调测试；生成式 AI/未成年人保护/内容审核等监管项需独立评估。
