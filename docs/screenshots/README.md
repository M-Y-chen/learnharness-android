# 截图（v1.7.0-preview 起：理阶；含 1.6/历史 v1.1.0 / v1.2.0 截图）

本目录放置 Android 16（API 36）模拟器上的界面截图，用于 README 展示：

- **17–23（1.6.0-preview，2026-12-30）**：对话优先入口、隐藏菜单、首轮目标确认、居中题卡、历史对话、本次学习选项、练习设置。测试账号 B，真实 `deepseek-v4-pro`，理阶 Pro；真实请求数据。其中 17/18 已在 1.7.0-preview 重拍（入口/菜单只显示老师名称）。
- **24–26（1.7.0-preview，2026-12-30）**：设置首页的选择老师（初级教师/高级教师 + 高级设置入口）、高级设置（高级教师用量 + 自定义老师）、切到初级教师后的状态（高级教师权益保留，显示已开通）。
- **01–16（历史）**：8 张 v1.1.0 既有界面（2026-12-28 重拍）+ 4 张 v1.2.0 复习/自评/通知界面（2026-12-29，测试账号 D + 本地 mock 模型）。这些是旧品牌/旧首页/旧底栏布局，仅作历史对照。

1.5.0-preview 起临时启用显示名「理阶」与原创「阶光」图标；技术身份不变：applicationId `com.mychen.qingxue`、namespace/代码包 `com.mychen.learnharness`、`qingxue_*` 本机存储名、数据目录 `learnharness-data` 等。1.6.0-preview 的入口/导航/题卡布局以 17–23 为准；1.7.0-preview 的设置分层以 24–26 为准。

01–16 使用测试账号（`@example.com`）与测试数据：seed 的学习会话、桌面端 mock 会话、假 API Key 与复习 E2E 数据；17–26 使用测试账号 B 与真实 `deepseek-v4-pro` 请求/已有 Pro 数据。真实账号邮箱在裁切时已隐去，不含真实 API Key、Supabase key、密码或同步口令。账号 A/B/C/D 与 `qx-*` 测试账号/邮箱仅作历史/测试数据，不作为产品名，也无需随显示名更改。

| 文件 | 内容 |
| --- | --- |
| `17-landing.png` | 新入口：只有「你想学什么？」+ 对话框 + 一行老师披露（高级教师 · 经发布者代理（内测）），左上角菜单按钮 |
| `18-drawer.png` | 隐藏菜单：新的学习、历史对话、知识要点、复习、开始练习、本次学习选项、设置；底部当前老师（当前：高级教师） |
| `19-goal-confirm.png` | 1.6.0-preview 首轮目标确认（真实 Pro）：用户原话气泡 + AI 复述目标并问 2 个问题；无题卡/计划/要点 |
| `20-question-centered.png` | 1.6.0-preview 回复后开始摸底：真实生成的医学检测题卡，左右对称居中（20dp） |
| `21-history.png` | 1.6.0-preview 历史对话：3 个会话（新会话 + 1.5.0 的两个旧会话），模式/时间/进度/更多菜单 |
| `22-learning-options.png` | 1.6.0-preview 本次学习选项：参考已学要点开关（无要点时禁用）+ 本次出题设置 |
| `23-practice-setup.png` | 1.6.0-preview 开始练习：主题/要点 + 本次出题设置 |
| `24-settings-teachers.png` | 1.7.0-preview 设置首页：选择老师（初级教师 免费 / 高级教师 使用中）、当前：高级教师、高级设置入口；下方账号与同步、出题与复习 |
| `25-settings-advanced.png` | 1.7.0-preview 高级设置：高级教师状态/有效期/输入输出 tokens/请求次数/缓存命中/切回，及自定义老师（服务预设、Base URL 等） |
| `26-settings-switch-basic.png` | 1.7.0-preview 切到初级教师：初级教师使用中、高级教师显示已开通、当前：初级教师；Pro 用量不因切换改变 |
| `01-home.png` | 首页 · 学习表单（品牌「LearnHarness 非官方二创版」、参考要点开关、最近会话） |
| `03-question-result.png` | 学习会话：进度条、已作答题卡（判分/解析）、学习计划与要点保存提示 |
| `05-notes-library.png` | 知识要点库：来源分组、搜索、勾选练习 |
| `07-settings.png` | 设置：DeepSeek 语音识别（可选）Key、账号与同步入口、关于（LearnHarness 非官方二创版 1.1.0） |
| `09-account-sync.png` | 账号与同步：同步状态/摘要（删除 0 条、云端会话 2 条）、立即同步、云端会话入口、同步口令区 |
| `10-cloud-conversations.png` | 云端会话只读列表（来源：手机 / 电脑） |
| `11-cloud-read-only.png` | 云端会话只读详情（电脑来源会话，Markdown/公式渲染，无输入框） |
| `12-vault-unlocked.png` | 同步口令与 API Key 保险库：已解锁（云端 2 个 Key） |
| `13-review.png` | v1.2.0 复习中心：今日待复习/逾期/今日已复习、下次提醒、月历与今日任务（测试数据，含逾期任务） |
| `14-review-chat.png` | v1.2.0 复习会话：完成并自评后复习条实时显示「已完成 · 下次 2026-12-31」、自评按钮消失 |
| `15-review-rating.png` | v1.2.0 完成并自评对话框：四档（忘记/模糊/记得/轻松）、预选「记得」与各档下次日期预览 |
| `16-reminder.png` | v1.2.0 每日复习通知（系统通知栏实拍，已裁切为应用通知卡片）：到期/逾期摘要 |

1.6.0-preview 截图来源（仓库外证据目录 `F:\Study\qingxue-work\free-llm\`，2026-12-30，Android 16 模拟器 + 测试账号 B + 真实 `deepseek-v4-pro`）：`ui-1.6-landing.png`、`ui-1.6-drawer.png`、`ui-1.6-goal-reply.png`、`ui-1.6-question.png`、`ui-1.6-history.png`、`ui-1.6-learning-options.png`、`ui-1.6-practice.png`。会话标题截断为首次输入的前 28 字符；截图不含账号邮箱、密码、API Key 或同步口令。真实请求消耗见 `docs/PREVIEW_1.6.0.md` §3.2。

1.7.0-preview 截图来源（同一目录，2026-12-30，Android 16 模拟器 + 测试账号 B + 理阶 Pro）：`ui-1.7-landing.png`（覆盖 17）、`ui-1.7-drawer.png`（覆盖 18）、`ui-1.7-settings-main.png`（24）、`ui-1.7-settings-advanced.png`（25）、`ui-1.7-settings-basic-active.png`（26）。设置截图含测试账号昵称「Pro Test」与当前 Pro 用量（8,930 输入 / 4,610 输出 / 3,840 缓存 / 5 请求），不含邮箱、密码、API Key 或同步口令。切换截图是临时点初级教师后的状态，最终已恢复高级教师/Pro。详见 `docs/PREVIEW_1.7.0.md` §3.2。

当前截图来源（仓库外证据目录 `F:\Study\qingxue-work\`，2026-12-28 新品牌已签名构建 + 账号 C 真实数据）：`android-new-home-fixed.png`、`android-new-chat-fixed.png`、`android-new-notes-fixed.png`、`android-new-settings-voice2.png`、`android-new-vault.png`（裁切为 09/12）、`android-new-cloud-list.png`、`android-new-cloud-reader.png`。首轮旧显示名证据文件保留在 `F:\Study\qingxue-work\` 供追溯。新品牌重拍后以本目录同名文件为准。

v1.2.0 截图来源（2026-12-29 Android 16 模拟器 + 账号 D + 本地 mock 模型，debug 测试构建）：`F:\Study\qingxue-work\review-feature\evidence\` 的 `android-review-overdue.png`、`android-review-completed-fixed.png`、`android-self-rating-dialog.png`、`android-notification-shade.png`（裁切为 16）；复习中心与自评截图含测试阶段产生的数据。系统通知截图仅保留应用通知卡片。

尚未补拍的截图：登录/注册表单、录音/识别中状态、Vault 未设置/锁定/重设态、深色主题、实体真机截图；提醒设置/权限/ICS 分享界面未单独入图（实拍证据在仓库外 `review-feature/evidence/`）。真实 DeepSeek 云端 ASR 未调用（无测试 Key）。
