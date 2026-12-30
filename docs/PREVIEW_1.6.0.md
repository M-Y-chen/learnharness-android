# 1.6.0-preview：对话优先入口、隐藏菜单与题卡居中

> 2026-12-30 · 未正式发布（仅预览 APK 与本机验证）· 基于 1.5.0-preview 的 UI/交互重构，Pro/免费体验/账号同步的协议与额度未改。

## 1. 这版改了什么

用户反馈 App 功能没问题，但界面需要大改。本轮只改交互与布局：

1. **进入页面只有对话框**：启动后只看到「你想学什么？」和输入框（左上角一个菜单按钮）；不再有底部导航、学习目标/基础双表单、最近会话或出题设置。
2. **学习目标由第一次对话确定**：发送后直接进入学习会话，首条用户消息就是用户原话；首轮 AI 只复述/确认目标与基础（最多问 2 个关键问题，**不出题、不摸底、不出计划/要点**）；学习者回复后才开始正常摸底与授课。
3. **底部导航收进隐藏菜单**：左上角菜单（也可从屏幕左缘滑出）包含：
   - 新的学习
   - 历史对话（以往的学习/练习/复习会话）
   - 知识要点
   - 复习
   - 开始练习
   - 本次学习选项（参考已学要点 + 本次出题设置）
   - 设置
   - 底部显示当前模型/套餐提示。
4. **答题框居中**：移除头像占据左侧列宽的结构；助手内容改为上方小头像标识 + 全宽正文/题卡。消息列最大宽度 720dp 并水平居中，左右内边距对称（各 20dp）；底部输入栏也在同一居中列内。宽屏居中，手机全宽。

保留原功能：学习/练习/复习会话、原生题卡、知识要点、FSRS 复习提醒、本次出题设置、参考已学要点、Pro 开通/额度/切回、免费体验、自带 Key、账号与同步。Pro 后端与免费代理未改。

## 2. 行为与实现

### 2.1 首轮目标确认

- 新增可选字段 `Session.goalSetup: Boolean = false`（序列化默认 false；旧会话/旧记录不受影响）。
- 新增 `MainViewModel.startLearning(..., goalSetup = true)` 调用方式：首条用户消息 **不再使用** `ConversationStart.learningMessage` 的「【学习目标】…」模板，而是用户原话；`Session.goalSetup = true`。
- `PromptAssembler`：当 `mode == LEARN && goalSetup && 尚无任何 COMPLETE 的助手消息` 时进入**首轮目标确认阶段**：
  - 在系统提示词末尾注入最高优先级的「首次目标确认」规则（覆盖静态教学节奏）；
  - 不注入摸底进度、当前计划/先摸底指令、`本次出题配置`；
  - 允许注入参考已学要点，便于 AI 结合既有基础提问；
  - 规则：复述目标 → 最多问 1–2 个影响教学的关键问题 → 禁止 `lh-question`/`lh-plan`/`lh-notes`、禁止摸底/长讲解 → 等待回复；回复后再开始摸底。
- 首个助手回复 **COMPLETE** 后自动退出该阶段；下一轮恢复「摸底 + 本次出题配置 + 计划」正常提示，并在上下文中说明「学习者已通过首轮对话确认目标与基础，结合历史开始或继续」。
- 阶段判定使用显式字段与消息状态，不依赖首条消息文案（避免影响 PromptAssembler 旧测试与旧入口）。
- 若首轮回复失败/只有 STOPPED/STREAMING，阶段保持，重试后仍只做目标确认。
- 目标/标题仍保存为首次输入的文字；后续澄清信息保留在对话历史中，AI 每轮都能看到。暂不自动改写 `Session.goal`/标题。

### 2.2 导航（根级抽屉）

- `LearnHarnessApp` 从「底部 NavigationBar + 四 tab」改为根级 `ModalNavigationDrawer`；页面：`HOME`（新入口）、`HISTORY`、`NOTES`、`REVIEW`、`SETTINGS`，以及从菜单进入的 `PracticeSetupScreen`。
- 入口、会话页、历史、要点、复习、设置、练习设置均有菜单按钮（`landing_open_menu` / `chat_open_menu` / `history_open_menu` / `notes_open_menu` / `review_open_menu` / `settings_open_menu` / `practice_open_menu`）；`ChatScreen` 仍保留 `onOpenMenu = null` 时的返回箭头 fallback，兼容既有直接调用与测试。
- 退出会话时回到进入前的来源页（入口/历史/复习等）；系统返回：抽屉打开→关抽屉；会话→退出到来源页；历史等非入口页→回入口；练习设置→回入口。
- 通知点击打开复习逻辑保留，并会关闭会话/对话框/练习页后回到复习根页。

### 2.3 练习与本次学习选项

- 新增 `PracticeSetupScreen`（菜单 → 开始练习）：保留原练习表单（主题可选 + 勾选知识要点 + 本次出题设置 + 校验），视觉上与其它页面一致并居中限宽。
- 新增 `LearningOptionsDialog`（菜单 → 本次学习选项）：参考已学知识要点开关（无要点时禁用/关闭，并说明）+ 可折叠的本次出题设置（难度、摸底题量、每步检查题量）；保存后仅影响下一次新学习；校验失败阻止保存并就地提示。
- 从知识要点页「用所选要点练习」仍直接开始练习；从复习页「开始复习」仍带本次覆盖；行为不变。

### 2.4 题卡居中

- `ChatScreen` 的 `AssistantMessage`：头像 + 「理阶 AI 助手」标签作为内容上方一行，不再占据左侧 34dp；正文、题卡、提示卡全宽。
- `LazyColumn`：`widthIn(max = 720.dp).fillMaxWidth()`，外层 `Box` 居中；`contentPadding` 左右各 20dp。
- `ChatInputBar`：外层仍全宽背景；内部内容 `widthIn(max = 720.dp)` 居中；底部导航栏/IME insets 处理保留。
- 因此题卡左右边距相等（手机 411dp 实测左右各约 20dp）；用户气泡仍靠右。

## 3. 验证

### 3.1 自动化

`gradle :app:testDebugUnitTest :app:assembleRelease --console=plain` → **BUILD SUCCESSFUL**：

- **62 个测试套件 / 665 tests / 0 failures / 0 errors / 2 skipped**（2 skipped 为 Windows 宿主 Robolectric FileProvider 已知限制）。
- 新增：`PromptGoalSetupTest`（首轮规则/退出阶段/失败保持/旧会话不受影响）、`MainViewModelTest` 2 项（原话首条消息、首轮提示、写入磁盘、回复后恢复教学）、`LandingScreenTest`、`HistoryScreenTest`、`PracticeSetupScreenTest`、`LearningOptionsDialogTest`、`ChatScreenLayoutTest`（题卡/输入栏对称与菜单位置）。
- 更新：`AccountEntryTest`、`ReviewNavigationTest`（抽屉、无底栏、通知、历史）、`SettingsScreenTest`（版本 1.6.0-preview（7））。
- 旧 `HomeScreenTest` / `HomeReviewOverridesTest` 已由上述新页面测试替代；旧 `HomeScreen.kt` 删除。

### 3.2 模拟器真实验证（Android 16，1080×2400，测试账号 B，理阶 Pro）

APK：`F:\Study\learnharness-release\Lijie-1.6.0-preview.apk`（9,628,624 字节；SHA-256 `6c9114626bed3e59eaef2920e6a87ee894d9a9c6e49cbc6db11ade0eb651e6ca`；发布密钥 v2+v3；证书 SHA-256 与 1.3.0/1.5.0 相同 `18d2dc89…0e0191`）；从 1.5.0-preview 覆盖安装成功，原会话/登录/Pro 状态保留。

1. **入口**：启动只见「你想学什么？」+ 输入框 + 免费/Pro 一行披露；无底栏、无历史/要点/复习/设置入口；左上角菜单按钮正常。
2. **隐藏菜单**：点击后 7 个入口 + 当前模型提示齐全；从会话页点菜单同样打开；从各页面可进入历史/要点/复习/设置/练习/选项；返回入口正常。
3. **首轮目标确认（真实 `deepseek-v4-pro`）**：输入 `I want to understand Bayes theorem and use it in real examples` → 第一条用户气泡就是原话；AI 回复仅复述目标并问 2 个问题（基础、用途），**没有题卡/计划/要点**；消息列中无左侧头像缩进。
4. **回复后开始摸底**：回复 `I know basic probability. Use medical testing examples.` → AI 说明「先通过 3 道题摸底」并生成第 1 道单选题（条件概率/全概率公式，4 个选项）；题卡左右对称、输入栏与内容列对齐；未作答/未选中时可正常滚动与提交。
5. **会话内菜单/来源返回**：从会话打开抽屉→历史对话，列表显示 3 个会话（新会话 + 1.5.0 的两个旧会话）；打开旧会话再按系统返回回到历史；从历史系统返回回到入口；从入口打开练习再返回入口。
6. **其它入口**：知识要点、复习、设置 Pro 额度、开始练习、本次学习选项均可正常打开；历史为空时显示空状态并可直接开始新学习；选项弹窗中无要点时开关禁用并说明。
7. **免费/Pro 回归**：设置→切回原设置 → 入口披露变为「免费体验 · 智谱 GLM（经发布者代理，每日限额）」；重新启用 Pro 后恢复「理阶 Pro · deepseek-v4-pro（经发布者代理）」，Pro 凭证/额度显示正常。未发送免费层请求（避免额外上游调用），免费层代码路径由旧 E2E 与单测覆盖。
8. **Pro 用量**：本轮两次真实请求后 B 账号累计 **8,930 输入 / 4,610 输出 / 3,840 缓存命中 / 5 请求**（新增 +3,539 输入 / +2,005 输出 / +2,560 缓存 / +2 请求；DB 与设置页一致）。第一次为目标确认，第二次为回复后摸底题。

截图（仓库内）见 `docs/screenshots/17-landing.png` 至 `23-practice-setup.png`；原始文件在 `F:\Study\qingxue-work\free-llm\ui-1.6-*.png`。

## 4. 未验证 / 限制

- **未上实体真机**；居中列在 411dp 手机与 Robolectric 上验证；未在平板/折叠屏实测 720dp 限宽观感。
- 仅验证 Pro 真实模型；免费体验仅验证 UI 披露与切回/恢复，未再次发送 GLM 请求。
- 首轮目标确认依赖模型遵循提示词；实测一次通过，但未覆盖所有模型/异常输出。首轮若模型仍错误出题，App 不硬拦截（协议解析会照常展示），后续可考虑 App 侧拦截；当前以提示词为准。
- 目标/标题不自动更新为澄清后的最终目标；学习会话的 `goal` 仍为首次输入。
- 旧会话仍使用旧模板首条消息与旧教学流程；只对新入口创建的会话启用 `goalSetup`。
- 本次未改 Pro 后端、免费代理、账号同步协议；`Session.goalSetup` 为可选序列化字段（默认 false），随会话同步但不参与 canonical 桌面只读格式。
- 未发布正式 Release/商店，未推送预览 APK 为 GitHub Release 资产；`Lijie-1.6.0-preview.apk` 仅本机交付。

## 5. 相关文件

- 入口/菜单：`ui/LearnHarnessApp.kt`、`ui/screens/LandingScreen.kt`、`HistoryScreen.kt`、`PracticeSetupScreen.kt`、`LearningOptionsDialog.kt`
- 会话/布局：`ui/screens/ChatScreen.kt`
- 首轮确认：`data/model/Models.kt`、`domain/prompt/PromptAssembler.kt`、`ui/MainViewModel.kt`
- 顶部菜单：`NotesScreen.kt`、`ReviewScreen.kt`、`SettingsScreen.kt`
- 文档/截图：`README.md`、`docs/screenshots/README.md`、`docs/screenshots/17..23-*.png`、`docs/PRO_ANDROID.md`
