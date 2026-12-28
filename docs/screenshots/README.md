# 截图（v1.1.0 LearnHarness 非官方二创版）

本目录放置 v1.1.0（LearnHarness 非官方二创版）在 Android 16（API 36）模拟器上的 8 张界面截图，用于 README 展示。2026-12-28 已按新品牌重拍并覆盖同名文件（见 README「发布清单」）；旧「轻学 Qingxue」品牌 Release 已撤下，品牌回退前的截图历史可在 git 历史中查看。

本二创版恢复上游显示名「LearnHarness 非官方二创版」，并恢复上游原版 LearnHarness 图标 + 「非官方」角标；技术身份不变：applicationId `com.mychen.qingxue`、namespace/代码包 `com.mychen.learnharness`、`qingxue_*` 本机存储名、数据目录 `learnharness-data` 等。

截图使用一次性测试账号（`@example.com`）与测试数据：seed 的学习会话、桌面端 mock 会话、假 API Key；真实账号邮箱在裁切时已隐去，不含真实 API Key、Supabase key、密码或同步口令。账号 A/C 与 `qx-*` 测试账号/邮箱仅作历史测试数据，不作为产品名，也无需随显示名更改。

| 文件 | 内容 |
| --- | --- |
| `01-home.png` | 首页 · 学习表单（品牌「LearnHarness 非官方二创版」、参考要点开关、最近会话） |
| `03-question-result.png` | 学习会话：进度条、已作答题卡（判分/解析）、学习计划与要点保存提示 |
| `05-notes-library.png` | 知识要点库：来源分组、搜索、勾选练习 |
| `07-settings.png` | 设置：DeepSeek 语音识别（可选）Key、账号与同步入口、关于（LearnHarness 非官方二创版 1.1.0） |
| `09-account-sync.png` | 账号与同步：同步状态/摘要（删除 0 条、云端会话 2 条）、立即同步、云端会话入口、同步口令区 |
| `10-cloud-conversations.png` | 云端会话只读列表（来源：手机 / 电脑） |
| `11-cloud-read-only.png` | 云端会话只读详情（电脑来源会话，Markdown/公式渲染，无输入框） |
| `12-vault-unlocked.png` | 同步口令与 API Key 保险库：已解锁（云端 2 个 Key） |

当前截图来源（仓库外证据目录 `F:\Study\qingxue-work\`，2026-12-28 新品牌已签名构建 + 账号 C 真实数据）：`android-new-home-fixed.png`、`android-new-chat-fixed.png`、`android-new-notes-fixed.png`、`android-new-settings-voice2.png`、`android-new-vault.png`（裁切为 09/12）、`android-new-cloud-list.png`、`android-new-cloud-reader.png`。首轮旧显示名证据文件保留在 `F:\Study\qingxue-work\` 供追溯。新品牌重拍后以本目录同名文件为准。

尚未补拍的截图：登录/注册表单、录音/识别中状态、Vault 未设置/锁定/重设态、深色主题、实体真机截图。真实 DeepSeek 云端 ASR 未调用（无测试 Key）。
