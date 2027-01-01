# 截图（v1.9.0-preview 起：理阶；含 1.8/1.6/1.7/历史 v1.1.0 / v1.2.0 截图）

本目录放置 Android 16（API 36）模拟器上的界面截图，用于 README 展示：

- **36–41（1.9.0-preview，2026-12-30）**：AI 推荐 12 张 AI 卡（1/3 页、AI 角标、方向/换一批）、首批 4 张 +「AI 已生成 4 张发现卡」、AI 卡详情（AI 生成徽标/正文）、详情底部（免责声明 + 移除这张 AI 卡）、方向弹窗、基础卡 32 张（1/8）。最终 1.9.0-preview APK；测试账号 B，真实 `deepseek-v4-pro`；本轮三次成功生成（手动换一批/方向/收藏变化后自动，共 12 张 AI 卡；收藏 2、发布 1）。
- **27–35（1.8.0-preview，2026-12-30）**：发现首页（2×2 四卡 + 三主入口）、卡片详情、发布分享面板、收藏/发布筛选、知识云图（已掌握 1 · 学习中 1 · 未开始 2）、知识点结构框图、已掌握节点详情、新抽屉。最终 1.8.0-preview APK；测试账号 B，真实 `deepseek-v4-pro`；本轮真实生成 4 条贝叶斯知识要点并完成两次复习（1 已掌握 / 1 学习中），收藏与发布测试卡为「细胞呼吸」。（1.9 起发现默认页已改为 AI 推荐；27/28 的为你推荐与 32–35 云图/抽屉仍作为 1.8 历史记录。）
- **17–23（1.6.0-preview，2026-12-30）**：对话优先入口、旧隐藏菜单、首轮目标确认、居中题卡、历史对话、本次学习选项、练习设置。测试账号 B，真实 `deepseek-v4-pro`，理阶 Pro；真实请求数据。其中 17/18 已在 1.7.0-preview 重拍；18 的旧抽屉（新的学习、7 项入口）已被 1.8 的 35 取代，保留作历史对照。
- **24–26（1.7.0-preview，2026-12-30）**：设置首页的选择老师（初级教师/高级教师 + 高级设置入口）、高级设置（高级教师用量 + 自定义老师）、切到初级教师后的状态（高级教师权益保留，显示已开通）。
- **01–16（历史）**：8 张 v1.1.0 既有界面（2026-12-28 重拍）+ 4 张 v1.2.0 复习/自评/通知界面（2026-12-29，测试账号 D + 本地 mock 模型）。这些是旧品牌/旧首页/旧底栏布局，仅作历史对照。

1.5.0-preview 起临时启用显示名「理阶」与原创「阶光」图标；技术身份不变：applicationId `com.mychen.qingxue`、namespace/代码包 `com.mychen.learnharness`、`qingxue_*` 本机存储名、数据目录 `learnharness-data` 等。1.9.0-preview 的 AI 推荐/基础卡/AI 卡详情以 36–41 为准；1.8.0-preview 的发现/云图/导航以 27–35 为准；1.7.0-preview 的设置分层以 24–26 为准；1.6.0-preview 的对话入口/题卡布局以 17–23 为准（18 为旧抽屉）。

01–16 使用测试账号（`@example.com`）与测试数据：seed 的学习会话、桌面端 mock 会话、假 API Key 与复习 E2E 数据；17–26 使用测试账号 B 与真实 `deepseek-v4-pro` 请求/已有 Pro 数据；27–35 使用最终 1.8.0-preview APK、测试账号 B、本轮真实 Pro 请求与本地收藏/发布操作（测试卡「细胞呼吸」；本机 `qingxue_discover`）；36–41 使用最终 1.9.0-preview APK、测试账号 B、真实 Pro 生成（手动换一批/方向/自动共 12 张 AI 卡；收藏 2 = 细胞呼吸 + 灵敏度与特异度、发布 1 = 细胞呼吸）。真实账号邮箱在裁切时已隐去，不含真实 API Key、Supabase key、密码或同步口令。账号 A/B/C/D 与 `qx-*` 测试账号/邮箱仅作历史/测试数据，不作为产品名，也无需随显示名更改。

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
| `27-discover-home.png` | 1.8.0-preview 发现首页：2×2 四卡（贝叶斯定理/波与频率/细胞呼吸/大数定律）、三主入口、收藏 1 / 发布 1、页码 1/8；贝叶斯定理因学习记录升到首位 |
| `28-discover-detail.png` | 1.8.0-preview 细胞呼吸详情：原创插图、分类/难度/阅读分钟、标题、导语、3 段正文、已收藏 / 已发布 · 再分享 |
| `29-discover-share.png` | 1.8.0-preview 系统分享面板：`Sharing text`，含 `【发现】细胞呼吸`、摘要、正文与「——来自理阶 App『发现』」 |
| `30-discover-favorites.png` | 1.8.0-preview 收藏筛选：只显示细胞呼吸，说明「我收藏的知识卡 · 仅保存在本机」 |
| `31-discover-published.png` | 1.8.0-preview 发布筛选：只显示细胞呼吸，说明「我发布的知识卡 · 本机记录 + 系统分享」 |
| `32-map-cloud.png` | 1.8.0-preview 知识云图：已掌握 1（贝叶斯公式）/ 学习中 1（条件概率的定义）/ 未开始 2；同源星云连线 |
| `33-map-block.png` | 1.8.0-preview 知识点结构框图：树形方框；已掌握 · 稳定度 8.3 天 · 下次 2027-01-07；学习中 · 已复习 1 次 · 下次 2027-01-01；未开始 · 已加入复习计划 |
| `34-map-detail-mastered.png` | 1.8.0-preview 贝叶斯公式节点详情：已掌握、来源安卓端知识、稳定度 8.3 天、已复习 1 次、最近自评轻松、下次 2027-01-07、掌握规则与正文、去复习/查看知识要点 |
| `35-drawer.png` | 1.8.0-preview 抽屉：发现、云图、对话、历史对话、知识要点、复习、开始练习、本次学习选项、设置；底部「当前：高级教师」 |
| `36-discover-ai-home.png` | 1.9.0-preview AI 推荐：12 张 AI 卡（1/3 页）、AI 角标、AI 根据云图生成 · 12 张、方向/换一批、收藏 2 / 发布 1 |
| `37-discover-ai-first-batch.png` | 1.9.0-preview 首批 4 张 AI 卡（似然比/无氧呼吸/沉没成本/生成效应，4 个分类）+「AI 已生成 4 张发现卡」提示 |
| `38-discover-ai-detail.png` | 1.9.0-preview AI 卡详情：AI 生成徽标、分类/难度/分钟、标题、导语、3 段正文、收藏与发布 |
| `39-discover-ai-detail-note.png` | 1.9.0-preview AI 卡详情底部：红色免责声明、收藏/发布并分享、「移除这张 AI 卡」 |
| `40-discover-ai-direction.png` | 1.9.0-preview 方向弹窗：上下文/额度说明、方向输入、已有 AI 卡提示、取消/生成 |
| `41-discover-basic-cards.png` | 1.9.0-preview 基础卡：32 张内置卡（1/8），无 AI 角标；贝叶斯定理/波与频率/细胞呼吸/大数定律 |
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

1.8.0-preview 截图来源（同一目录，2026-12-30，Android 16 模拟器 + 最终 1.8.0-preview APK + 测试账号 B + 真实 `deepseek-v4-pro`）：`ui-1.8-final-discover.png`（27）、`ui-1.8-final-detail.png`（28）、`ui-1.8-final-share.png`（29）、`ui-1.8-final-favorites.png`（30）、`ui-1.8-final-published.png`（31）、`ui-1.8-final-map-cloud.png`（32）、`ui-1.8-final-map-block.png`（33）、`ui-1.8-final-map-detail.png`（34）、`ui-1.8-final-drawer.png`（35）；另有空态/笔记保存/自评对话框等过程证据 `ui-1.8-*.png`。发现/云图截图不含账号昵称；收藏与发布为本机测试操作（细胞呼吸），云图数据为本轮真实生成的 4 条贝叶斯知识要点与两次自评（轻松→已掌握、记得→学习中）。本轮 Pro 用量 5 → 10 请求（输入约 1.9 万 / 输出约 1.6 万 / 缓存 6,528，UI 四舍五入），详见 `docs/PREVIEW_1.8.0.md` §3.2。

1.9.0-preview 截图来源（同一目录，2026-12-30，Android 16 模拟器 + 最终 1.9.0-preview APK + 测试账号 B + 真实 `deepseek-v4-pro`）：`ui-1.9-ai-home-12.png`（36）、`ui-1.9-ai-result.png`（37）、`ui-1.9-ai-detail.png`（38）、`ui-1.9-ai-detail-bottom.png`（39）、`ui-1.9-ai-direction-dialog.png`（40）、`ui-1.9-basic-cards.png`（41）；另有过程证据 `ui-1.9-ai-direction-typed.png`（方向输入后）、`ui-1.9-ai-auto.png`（收藏后自动生成）、`ui-1.9-ai-reentry.png`、`ui-1.9-usage-final.png`、本机数据副本 `discover-ai-debug/`。截图不含账号昵称/邮箱/密钥；发现/基础卡/AI 卡截图均取自本轮真实 Pro 生成；AI 推荐 12 张 = 手动换一批 4 + 方向 4 + 收藏变化后自动 4。本轮 Pro 用量 10 → 20 请求（输入约 1.9 → 3.0 万 / 输出约 1.6 → 5.2 万 / 缓存 6,528 → 约 1.1 万；含 2 次失败重试与 5 次直接诊断探针，UI 四舍五入），详见 `docs/PREVIEW_1.9.0.md` §3.2。

当前截图来源（仓库外证据目录 `F:\Study\qingxue-work\`，2026-12-28 新品牌已签名构建 + 账号 C 真实数据）：`android-new-home-fixed.png`、`android-new-chat-fixed.png`、`android-new-notes-fixed.png`、`android-new-settings-voice2.png`、`android-new-vault.png`（裁切为 09/12）、`android-new-cloud-list.png`、`android-new-cloud-reader.png`。首轮旧显示名证据文件保留在 `F:\Study\qingxue-work\` 供追溯。新品牌重拍后以本目录同名文件为准。

v1.2.0 截图来源（2026-12-29 Android 16 模拟器 + 账号 D + 本地 mock 模型，debug 测试构建）：`F:\Study\qingxue-work\review-feature\evidence\` 的 `android-review-overdue.png`、`android-review-completed-fixed.png`、`android-self-rating-dialog.png`、`android-notification-shade.png`（裁切为 16）；复习中心与自评截图含测试阶段产生的数据。系统通知截图仅保留应用通知卡片。

尚未补拍的截图：登录/注册表单、录音/识别中状态、Vault 未设置/锁定/重设态、深色主题、实体真机截图；云图大节点（>8，网格布局）/桌面来源聚类/复习自评对话框未入仓库截图（自评对话框与云图空态过程图在仓库外 `ui-1.8-*.png`）；AI 自动生成加载中/失败冷却/24 小时刷新/中文方向输入后状态未入仓库截图（部分过程图在仓库外 `ui-1.9-*.png`）；提醒设置/权限/ICS 分享界面未单独入图（实拍证据在仓库外 `review-feature/evidence/`）。真实 DeepSeek 云端 ASR 未调用（无测试 Key）。

---

## 1.9.4-preview（已发布预览版，2027-01-01）：种子内容库、首次选择与知识星系 v2（2026-12-31 实现验收）

42–51 为 **1.9.4-preview 已发布预览版（星图 v2 + 内容 v2）**在**干净 AVD `lh_fresh`**（Android 16，1080×2400，420dpi）+ **最终签名 APK（`019f23dd…`）**上的截图，10 张均于 2026-12-31 23:12–23:22 重拍。42–45、50–51 为**首次无学习记录**状态下的真实界面；46–47 的点亮状态使用测试注入的 4 条笔记 + 4 条复习（显式关联使用真实学习入口创建的会话 id；笔记「我的声音笔记」标题与种子点不匹配，只靠显式关联点亮；免费层模型本次返回 HTTP 429），48–49 为深色模式（48 无记录灰骨架、49 注入记录后点亮）。**星图 v2**：不显示任何知识点标题；星系内按真实关联聚成 2–3 点小簇、只连相关边；固定随机布局（灰/亮两态星点坐标逐一相同）；我的星团随机散布不连线；框图仍保留文字标题。仓库外 `194-*.png` 共 50 张（fresh 27 / dark 11 / 较早构建 Pro 7 / 新增 `194-v2-*` 5），另有 **最终构建** Pro 真机复验 12 张：浅色 `195-pro-01..06-*-final.png` 6 张 + 深色 `196-pro-dark-00..05-*.png` 6 张（各自动生成 4 张 → 换一批 4 张并即时置顶 → 数学分类 → AI 详情/生成说明；深色流程含「云端 Pro 设置已同步但本机无凭证 → 获取凭证并启用」路径），实现与验收详见 [docs/PREVIEW_1.9.4.md](../PREVIEW_1.9.4.md)，内容全文（含关联簇）见 [docs/SEED_CONTENT_1.9.4.md](../SEED_CONTENT_1.9.4.md)。

| 文件 | 内容 |
| --- | --- |
| `42-seed-onboarding.png` | 首次选择：学段单选必选；选「初中」后 8 个学习方向默认全选（至少 1 个） |
| `43-seed-discover-recommended.png` | 首次无记录「推荐」= 初中 16 张种子推荐卡（无 AI 状态/等待；首张已收藏） |
| `44-seed-map-grey.png` | 无学习记录的知识星系（星图 v2）：8 星系 / 35 个灰点，`0/0/35`；**无标题**、按关联小簇分布（物理 3 点簇+2 点对、生物三角、化学三角+点对）、固定随机错落布局；仅关联点之间有细线 |
| `45-seed-grey-detail.png` | 真实点按星点中心打开的灰点详情：未开始签、标题（详情中显示）、简介、关联知识卡正文，固定底部「学习这个知识点」「查看知识要点」 |
| `46-seed-map-lit.png` | 注入学习记录后：`已掌握 2 · 学习中 2 · 未开始 33`；数学「反比例函数」领域色金微亮（星点增长+光晕）、物理「声音的产生与传播」领域色蓝高亮+白芯+光晕+星云；仍无标题、只连关联边；星点位置与 44 完全一致 |
| `47-seed-block-lit.png` | 框图点亮态：**保留文字标题**，已掌握/学习中/未开始同规则（与星图无标题形成对照） |
| `48-seed-dark-map-grey.png` | 深色：首次灰色星图骨架（0/0/35），聚类小簇、无标题、固定随机 |
| `49-seed-dark-map-lit.png` | 深色：`2/2/33`，领域色星云点亮 + 我的星团中性白星；无标题、只连关联边 |
| `50-seed-discover-base.png` | 基础卡：19 张（8 张新基础 + 11 张经典卡） |
| `51-seed-profile-dialog.png` | 设置 → 学习阶段与方向：弹窗回显当前学段与方向，可修改 |
