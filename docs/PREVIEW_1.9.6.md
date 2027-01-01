# 理阶 Android 1.9.6-preview — 云图固定 2.5D（取消旋转）、通用「常见易错点」只留知识要点库、题库归档刷新

> **状态：已发布预发布（2027-01-01）。** 用户确认发布 1.9.6-preview（versionCode 16）：保留 1.9.5 历史，重建签名 APK、测试、模拟器验收、截图与文档、题库归档刷新，并发布 GitHub 预发布与官网上架。发布记录见 §11 与 README「发布清单」；`releases/latest` 仍为稳定版 `v1.3.0`。
>
> 基线：1.9.5-preview（versionCode 15）→ 本版 **1.9.6-preview / versionCode 16**。
> 最终发布 APK：`F:\Study\learnharness-release\Lijie-1.9.6-preview.apk`（**89,707,221 字节**，约 89.7 MB；**SHA-256 `0545598c7b9b95e1cadb6af370613e54a88b309e018a1268d18123dbd507958c`**）；release 资产：APK + 题库 ZIP `Lijie-question-bank-v1-2027-01-01.zip`（56,134,294 字节，SHA-256 `9bb61e5c1aeda0c1bb18292ff9c1bec16eed5fdd1ee4de88ff7e2ff7d61b4a59`）+ `SHA256SUMS.txt`。
> GitHub 预发布：<https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.9.6-preview>；官网：<https://m-y-chen.github.io/#download>。
> 全量测试 **105 suites / 1095 tests / 0 failures / 0 errors / 2 skipped**（§5）；模拟器验收 **25/25**（§7）；精选截图 **52–71 共 20 张**（其中 52–56、67–71 于 1.9.6 重拍，57–66 沿用 1.9.5 候选构建，§8）。

## 1. 这一版做了什么

| 改动 | 说明 |
|---|---|
| **云图固定 2.5D、取消旋转** | 云图仍是统一星图（所有学科同一张画布、浅/深星云仅画布、三层缩放标签、仅已掌握/学习中计数、自学记录归入学科并与相近种子点连线），但**视角改为固定 2.5D 斜视角**：保留 z 深度与透视，不再支持单指拖动旋转。默认视角与 1.9.5 默认值一致（yaw `0.42`、pitch `-0.26`），默认画面与 1.9.5 **逐像素一致**（除状态栏时钟）。 |
| **手势收敛** | **双指捏合缩放**（朝捏合中心，0.70×–6.0×）、**双指拖动平移**、**单指点按**星点查看详情；**单指拖动不产生任何变化**（不旋转、不平移、不缩放）；右上角「重置视角」只在缩放/平移后出现，恢复默认缩放与位置（zoom=1、offset=0）。 |
| **通用「常见易错点」等标题只留知识要点库** | 纯通用栏目标题（「常见易错点」「易错点」「常见错误」「错题整理」「易错点总结」「常见易错点与注意事项」「高频易错点」「易错题集」等）**不再生成云图星点**，只保留在知识要点库；其关联复习条目也不再单独生成星点与掌握度计数。具体记录（「错题整理的三步法」「我的自学方法总结」「常见易错点（数学）」「二分法求根」「矩阵的列就是基向量」等）继续保留在云图。 |
| **说明文案** | 云图说明更新为「同一张固定视角的 2.5D 星图」「固定 2.5D 视角，不支持拖动旋转」「右上角重置恢复默认缩放与位置」「单指点按星点」，并新增「纯通用栏目标题（如「常见易错点」「易错点」「常见错误」）不生成独立云图星点，只保留在知识要点库中」。旧「单指拖动旋转视角」「3D 星图」文案已移除。 |
| **题库归档刷新** | `tools/question-bank-v1/` 刷新为当前源：**4,119 个文件**（源 4,118 + `ARCHIVE-NOTE.md`）、原始 **137,430,971 字节（131.06 MiB）**；新增 ZIP `Lijie-question-bank-v1-2027-01-01.zip`（**56,134,294 字节**，SHA-256 `9bb61e5c…b4a59`）。纳入大学重构关系图当前源（949 点 / 1,530 边）与新增 `GRAPH-QA.md` 等；App 仍不读取题库。盘点结论与补全分工见 §9。 |
| **版本** | `1.9.6-preview` / versionCode **16**；applicationId、签名、数据格式、ABI、权限均不变。 |

未改动（沿用 1.9.5）：应用内语音三来源与本地 SenseVoiceSmall、理阶 Pro（含 Pro 语音）、免费体验、聊天公式修复/流式淡入/思考折叠、内容 v3（39 星座 / 96 带名点 / 32 孤立点 / 62 条边）、复习测试模式、种子目录与题库内容、账号/云同步/保险库。

## 2. 云图固定 2.5D、取消旋转

### 2.1 代码改动

- `UnifiedStarLayout.kt`
  - 删除旋转状态与单指旋转逻辑：`rotateYawPitch`、`YAW_PER_PX`、`PITCH_PER_PX`、`PITCH_LIMIT_RAD`；
  - `CameraState` 只剩 `zoom`、`offsetX`、`offsetY`；
  - `zoomAround(...)` 去掉 `yaw` / `pitch` 参数，仍按「捏合中心下的场景点缩放后保持屏幕位置」计算，并保留 0.70–6.0× 缩放限幅与 ±2×max(宽,高) 偏移限幅；
  - 保留 `DEFAULT_YAW_RAD = 0.42f`、`DEFAULT_PITCH_RAD = -0.26f` 作为**固定投影视角**（投影仍由 `SeedStarLayout.project` 完成，保留深度/透视，2.5D 视觉不变）。
- `UnifiedStarMap.kt`
  - 删除 `yaw` / `pitch` 状态；`resetNeeded` 只看 `zoom` 与 `offsetX/offsetY`；
  - `detectUnifiedMapGestures` 删除 `onRotate` 回调：`pressed == 1` 的拖动不再产生任何相机变化；`pressed >= 2` 时仍按 `zoomChange` / `panChange` 走 `onZoom`（捏合缩放 + 双指平移）；未超过触摸阈值的单指轻触仍触发 `onTap`；
  - 固定按 `DEFAULT_YAW_RAD` / `DEFAULT_PITCH_RAD` 投影；星点点击、详情、标签层级、星云画布均未改。
- `KnowledgeMapScreen.kt`：云图说明文案改为 2.5D / 不旋转 / 双指缩放+平移 / 单指点按 / 重置缩放与位置，并加入通用标题只留知识要点库的说明。
- `KnowledgeMap.kt`、`SeedModels.kt`、`SeedStarLayout.kt` 等注释同步为固定 2.5D 口径；`app/build.gradle.kts`：versionCode 16、versionName `1.9.6-preview`。

### 2.2 交互定义（最终口径）

| 手势 | 行为 |
|---|---|
| 单指点按星点 | 打开该星点详情（标题、简介/正文、掌握度、复习信息等；与 1.9.5 相同） |
| 单指拖动 | **无变化**（不旋转、不平移、不缩放；不出现重置按钮；不误触发点按） |
| 双指捏合/张开 | 以两指中心为锚点缩放（0.70×–6.0×）；缩放后出现重置按钮 |
| 双指同向拖动 | 平移星图（offset 限幅 ±2×max(w,h)）；**不改变缩放**；出现重置按钮 |
| 右上角重置 | 恢复默认缩放 1.0× 与默认位置（offset=0）；恢复后按钮消失 |

> 「重置」只重置缩放与位置（视角本来就是固定的）。说明文案与测试均按此口径。

### 2.3 说明弹窗（新文案要点）

- 「云图把当前学段与学习方向下的所有学科画在同一张**固定视角的 2.5D 星图**里……」
- 「操作：**固定 2.5D 视角，不支持拖动旋转**；双指捏合缩放（朝捏合中心放大）；双指拖动平移；右上角重置恢复默认缩放与位置；单指点按星点查看标题、简介与内容。」
- 「点亮方式：……**纯通用栏目标题（如「常见易错点」「易错点」「常见错误」）不生成独立云图星点，只保留在知识要点库中。**」
- 「布局为固定随机：……**固定 2.5D 视角下缩放与平移只改变观察距离与位置**。……」
- 长文可滚动（「知道了」固定在底部）；「纯通用栏目标题」段在滚动后可见，已由模拟器验收覆盖（§7）。

## 3. 通用栏目标题只留知识要点库

用户反馈：云图中出现「常见易错点」并被归到计算机类学科。核实：内置种子/题库没有该节点，它来自用户的自学记录；云图此前按文本相似度把它当普通自学要点归入学科并生成星点。按用户决定（C）：**这类纯通用栏目标题不应出现在云图，只保留在知识要点库**。

### 3.1 判定规则

`SeedNoteClassifier.isGenericMetaTitle(title)`：对标题小写化并只保留文字/数字（`normalizeForField`）后，匹配：

```text
^(?:常见|高频|重点|典型|易混)?(?:易错|易混|错误|错题)(?:点|知识点|题|集|题集|集锦)?(?:(?:与|及|和)?(?:易混点|常见错误|注意事项))?(?:(?:总结|归纳|整理|梳理|辨析|分析|汇总|清单)(?:与|及|和)?)*$
```

- **过滤（示例）**：常见易错点、易错点、常见错误、错题整理、易错点总结、常见易错点与注意事项、高频易错点、易错题集。
- **保留（示例）**：错题整理的三步法、我的自学方法总结、常见易错点（数学）、二分法求根、矩阵的列就是基向量。
- 规则只针对**纯通用栏目标题**：带具体主题/方法/学科限定的标题不会被误伤；它是标题规则，不做语义判断。

### 3.2 生效范围（`SeedMapBuilder.kt`）

- 过滤发生在**未被种子点直接吸收**的自学要点与复习条目路径：通用标题要点不生成星点，并记录其复习条目 id；对应复习条目也不再单独生成星点、不计入云图掌握度计数。
- **已被种子点直接吸收**的路径不变（显式 `sessionLinks`、标题/别名匹配优先）；已有的种子点、内容 v3、星座名与连线规则不变。
- 被过滤的记录**仍完整保留在知识要点库**（可查看、可复习、可去复习）；云图说明中已写明该规则。
- 具体记录（如「错题整理的三步法」「我的自学方法总结」）行为不变：仍归入「学习与心理」，仍与「元认知与自我检查」连线，仍显示学习中/已掌握。

### 3.3 测试

- `SeedNoteClassifierTest` 新增 `generic meta titles are excluded from the cloud map while specific notes remain`：8 个应过滤标题 + 5 个不应误伤标题；两组要点构建云图后，通用要点及其复习条目不出现在 `data.nodes`、不计掌握度，具体要点保留；节点数 = 种子点数 + 2。
- `KnowledgeMapSeedTest` 新增 `generic common mistakes note stays out of the cloud map while specific notes remain`：通用笔记不存在 `map_node_android:note:g1`，具体笔记存在，默认云图 chrome 正常。
- 模拟器实测（1.9.6 最终 APK）：具体记录「我的自学方法总结」「错题整理的三步法」仍在云图（`已掌握 2 · 学习中 2` 保持），说明弹窗含过滤规则；当前模拟器数据没有「常见易错点」笔记，通用标题过滤由上述 JVM/Compose 测试覆盖。

## 4. 未改动与兼容性

- 内容 v3 与种子目录未改（39 星座 / 96 带名点 / 32 孤立点 / 62 条边；4 学段 / 28 星系 / 128 点卡）；App 仍不读取 `tools/question-bank-v1/`。
- 语音三来源、本地 SenseVoiceSmall、理阶 Pro/Pro 语音、免费体验、聊天公式/流式/思考折叠、复习测试模式、账号云同步/保险库均未改动；相关 1.9.5 验收结论继续有效。
- 数据与升级：applicationId `com.mychen.qingxue`、发布签名密钥、SharedPreferences / 数据目录 / 同步协议均不变；**1.9.5-preview（15）可直接覆盖安装升级到 1.9.6-preview（16），本地数据保留**（模拟器实测：升级后仍为 `已掌握 2 · 学习中 2`，两条具体自学记录与详情/复习记录保留）。
- 系统要求不变：Android 8.0+（minSdk 26）；target/compile SDK 36；APK 仅 `arm64-v8a` + `x86_64`，不支持 32 位设备。

## 5. 自动化测试

```text
gradle :app:testDebugUnitTest --console=plain
→ BUILD SUCCESSFUL in 1m 38s
105 suites / 1095 tests / 0 failures / 0 errors / 2 skipped
```

- 最终全量日志：`F:\Study\qingxue-work\1.9.6\fulltest-9.log`（结果 XML：`app/build/test-results/testDebugUnitTest/TEST-*.xml`，105 个文件共 1095 tests / 2 skipped）。
- 较 1.9.5（105 suites / 1094 tests）**套件数不变、净 +1 条**：
  - −1：`UnifiedStarLayoutTest` 删除单指旋转公式测试（`rotateYawPitch` 已移除），并移除 `PITCH_LIMIT_RAD` 等旋转常量断言；
  - 原 `KnowledgeMapSeedTest` 旋转用例改为「单指拖动不旋转/不出现重置/星点不动，点按仍打开详情」；
  - +1：`SeedNoteClassifierTest` 通用标题过滤分类器测试；
  - +1：`KnowledgeMapSeedTest` 通用标题笔记不入云图 UI 测试；
  - 不保留 Robolectric 逐指注入的双指平移 UI 测试（Compose 测试环境逐指移动会产生瞬态缩放假象，实测 1.3×；真实双指平移由模拟器 sendevent 验收与 `UnifiedStarLayoutTest.zoomAround` 纯数学测试覆盖）。
- 其他调整：`UnifiedStarLayoutTest.zoomAround*` 去掉 yaw/pitch 参数与断言；`KnowledgeMapScreenTest` / `KnowledgeMapSeedTest` 的云图说明断言改为固定 2.5D 新文案并断言旧「单指拖动旋转视角/3D 星图」不再存在；`SettingsScreenTest` 版本断言改为 `版本 1.9.6-preview（16）`。
- 构建日志：`compile-196.log`（编译通过）、`test-targeted-196.log`（5 个定向套件共 69 项通过）、`test-mapscreen-196.log`（`KnowledgeMapScreenTest` 通过）、`fulltest-9.log`（全量通过）。

## 6. 构建、签名与 APK

- 构建：`gradle :app:assembleRelease` → BUILD SUCCESSFUL（`F:\Study\qingxue-work\1.9.6\assemble-release.log`）；`zipalign -f -p 4` + 既有发布密钥 `learnharness-release.jks` 重签（v2 + v3；v1 关闭；v4 关闭）；脚本 `F:\Study\qingxue-work\seed-1.9.6\build-sign-196.ps1`，日志 `build-sign-196.log`。
- 最终 APK：`F:\Study\learnharness-release\Lijie-1.9.6-preview.apk`
  - `bytes = 89,707,221`（约 89.7 MB；与 1.9.5 同为 89707221 字节，属对齐后大小巧合，**SHA-256 不同**）
  - `SHA-256 = 0545598c7b9b95e1cadb6af370613e54a88b309e018a1268d18123dbd507958c`
  - `package: com.mychen.qingxue`，`versionCode=16`，`versionName=1.9.6-preview`，minSdk 26，targetSdk 36
  - `native-code: arm64-v8a, x86_64`；APK 内含 `assets/seed/seed_catalog.json`（内容 v3 未变）
  - 签名验证：`apksigner verify --verbose` → v2 true、v3 true；`aapt2 dump badging` 版本信息一致。
- 备份副本：`F:\Study\qingxue-work\seed-1.9.6\Lijie-1.9.6-preview.apk`（SHA 一致）；1.9.5 原 APK 与历史资产未覆盖。

## 7. 模拟器验收（最终签名 APK，Android 16 模拟器）

环境：`emulator-5554`，AVD `lh_fresh`，Android 16，1080×2400；从 1.9.5-preview（15）覆盖安装 1.9.6-preview（16），数据保留；浅色/默认主题；`已掌握 2 · 学习中 2`；云图 35 个种子点 + 2 条具体自学要点（**37 星点**；物理星座 5 颗中有 2 颗重叠，无障碍树暴露 36 个节点，属既有布局现象，与 1.9.5 逐像素一致）。

脚本 `F:\Study\qingxue-work\1.9.6\emulator-verify-196.mjs`（`sendevent /dev/input/event2` 注入真实多点；日志 `emulator-verify-196.log`；结果 `emulator-verify-196.json`）→ **25/25 通过**：

| 检查 | 实测结果 |
|---|---|
| 覆盖升级与版本 | `versionCode=16`、`versionName=1.9.6-preview`；原数据保留（`已掌握 2 · 学习中 2`） |
| 具体自学记录保留 | 「我的自学方法总结」@[639,810]、「错题整理的三步法」@[701,796] 均在云图 |
| 单指拖动不旋转/不平移 | `adb input swipe (540,1850)→(760,1760) 450ms`：星点最大位移 **0 px**；重置按钮未出现；未误开详情 |
| 双指同向拖动（平移） | 两指 (450,1220)/(630,1220) 同步移动 (+144,+48)px：星点平均位移 **(+132.0,+44.0) px**（全部 36 个可读星点一致）；重置按钮出现 |
| 双指平移不缩放 | 平移前后 **627 对**星点距离比 `median=1.0000 / min=1.0000 / max=1.0000`（完全未缩放） |
| 重置（平移后） | 点击「重置视角」：星点回到初始位置，最大位移 **0 px**；按钮消失 |
| 双指捏合缩放 | 以 (540,1220) 为中心从半径 80px 张开到 144px（目标 1.8×）：星点距离比 `median=1.797`；重置按钮出现 |
| 重置（缩放后） | 星点恢复默认位置（最大位移 **0 px**），按钮消失 |
| 说明新文案 | 含「同一张固定视角的 2.5D 星图」「固定 2.5D 视角，不支持拖动旋转」「双指捏合缩放（朝捏合中心放大）」「双指拖动平移」「右上角重置恢复默认缩放与位置」「单指点按星点」；滚动后含「纯通用栏目标题（如「常见易错点」「易错点」「常见错误」）不生成独立云图星点，只保留在知识要点库中」「固定 2.5D 视角下缩放与平移只改变观察距离与位置」「云图只按知识要点与复习记录归类与连线，当前不包含自动推理链，也不会伪造推理链」 |
| 旧文案 | 「单指拖动旋转视角」「同一张 3D 星图」「单指拖动旋转视角；双指捏合缩放」均不存在 |

另：默认云图截图与 1.9.5 仓库截图 `52-map-unified-light.png` 在状态栏以下**逐像素一致**（差异像素 0），确认固定 2.5D 未改变既有画面（仅交互与文案变化）。

**未在模拟器上完成**：真实实体真机多点触控手感/低端机帧率未测；通用标题过滤在模拟器上无真实「常见易错点」数据（设备数据中没有该笔记），由 JVM/Compose 测试覆盖；双指手势由 sendevent 注入验证而非真人手指。

## 8. 截图（`docs/screenshots/`）

- **52–56、67–71 共 10 张于 1.9.6 最终签名 APK 重拍**（AVD `lh_fresh`，Android 16，1080×2400；`docs/screenshots/README.md` 已更新 provenance）：
  - `52-map-unified-light.png`（默认浅色；35 种子 + 2 条具体自学要点 = 37 星点，无文字）
  - `53-map-subject-labels.png`（1.6× 学科名）
  - `54-map-constellation-labels.png`（2.6× 星座名「几何证明」「质量与惯性」「能量转化」等）
  - `55-map-node-titles.png`（4.0× 数学知识点标题）
  - `56-map-dark.png`（深色默认）
  - `67-map-info.png`（新说明：固定 2.5D / 不旋转 / 通用标题只留知识要点库）
  - `68-map-dark-labels.png`（深色 1.6×）
  - `69-map-detail.png`（反比例函数 · 学习中）
  - `70-map-study-constellation.png`（2.6×「学会学习」含两条具体自学要点）
  - `71-map-study-detail.png`（我的自学方法总结 · 已掌握）
- **57–66 沿用 1.9.5 候选周期/公式复验截图**：练习页公式、复习测试模式、语音三来源/本地模型、Pro 对话流式/思考折叠、许可、真实公式修复。对应功能代码在 1.9.6 未改动，未重拍；`docs/screenshots/README.md` 已注明来源。
- 新拍原图：`F:\Study\qingxue-work\1.9.6\shots\196-*.png`（10 张选题 + 过程验收图 196-emu-*）；采集脚本 `final-map-shots-196.mjs`、`emulator-pinch-196.mjs`。

## 9. 题库归档刷新与知识网络盘点

### 9.1 归档刷新（1.9.6）

`tools/question-bank-v1/` 重新由源工作区 `F:\Study\qingxue-work\question-bank-v1` 归档：

- **4,119 个文件**（源 4,118 + `ARCHIVE-NOTE.md`）；原始 **137,430,971 字节（131.06 MiB）**；
- 1,901 个 JSON 全部可解析；0 空文件、0 临时/可疑文件、0 高风险凭据内容；
- ZIP：`Lijie-question-bank-v1-2027-01-01.zip`，**56,134,294 字节**（约 53.53 MB），**SHA-256 `9bb61e5c1aeda0c1bb18292ff9c1bec16eed5fdd1ee4de88ff7e2ff7d61b4a59`**，4,578 个条目；
- 相比 1.9.5 归档：`university/restructure/graph/relations.json` 更新为当前源（**1,530 边**，原快照 1,531）、新增 `reports/GRAPH-QA.md`、更新 `KNOWLEDGE-GRAPH.md` / `README.md` / `reports/GRAPH-VALIDATION.md` / `graph/drafts/group-e1-law.json` / `group-h1-politics.json` / `tools/build-full-graph.mjs` / `tools/validate-graph.mjs` 等，归档与当前源逐文件比对无差异（`sourceVsArchive` 为空）。
- App 不读取题库；应用内内容仍为种子 v3。1.9.5 历史 ZIP（56,114,279 字节，`484181ba…`）保留在 1.9.5 预发布资产，不覆盖。

### 9.2 盘点结论（2027-01-01；明细 `F:\Study\qingxue-work\1.9.6\qbank-network-audit.json`、`QBANK-NETWORK-AUDIT.md`）

| 学段/子包 | 节点现状 | 关系数据现状 | 结论 |
|---|---|---|---|
| 大学 `university/restructure` | 949 考点（16 方向 / 67 课程 / 466 章） | **`graph/relations.json`：949 节点 / 1,530 边**；`prerequisite` 1,074、`related` 225、`contrast` 68、`appliesTo` 163；strong 805 / medium 725；全部 `source=editorial`、`note` 非空；949/949 覆盖、1 个连通分量、先修无环、无自环/重复/反向对称；21 对同对多关系 | **唯一有完整类型化知识网络的子包**（校验 PASS，error 0 / warning 1 为同对多提示；独立 QA 抽查 530 条边） |
| 大学 `university/kaoyan` | 77 点 | 无关系字段 | 无网络 |
| 大学旧 v1 种子 | 32 点 | 无关系字段 | 无网络（与重构 949 点无 ID 交集） |
| 初中 `junior` | 169 个有题锚点（35 v1 + 134 `jext-*`）+ 1,004 个 `jfine-*` 细点 | 只有 `graph/relation-types.json` 与 `KNOWLEDGE-GRAPH.md` 方案，**无 `relations.json`**；`relatedPointIds` 仅旧星图 18 对；`v1Links` 47 锚点/67 条；`jfine-*` 1004/1004 经 `anchorId` 挂 134 锚点（0 非层级关系字段） | 方案 + 旧无类型关联 + 跨层映射；无完整语义网络 |
| 高中 `senior` | 198 个有题锚点（36 v1 + 162 `gext-*`）+ 396 个 `gks-*` 知识层 | **无 `relations.json`**；`relatedPointIds` 21 对；`v1Links` 31/35；`relatedGext` 381/396 点、421 条链接（映射，非语义边）；15 个 `gks` 待补 | 同上 |
| 职教 `vocational` | 361 个知识节点（25 v1 + 48 `ext-*` + 288 `v2-*`，16 方向 / 48 课 / 每课 6 章）+ 80 个 `job-*` 岗位 | **无 `relations.json`**；`relatedPointIds` 11 对；`v1Links` 48/48、80 条（**1 条断链** `ext-tourism-study-tour → voc-tourism-safety`，目标不存在）；`mappedCourses` 240 条（岗位→课程，不是知识边）；v2/jobs 无 peer 边 | 同上；岗位层独立 |

- 不能直接当边：`v1Links`（跨层映射）、`relatedGext`（知识层→训练层映射）、`anchorId`（层级/细化）、`mappedCourses`（岗位→课程）、旧 `relatedPointIds`（旧星图无类型双向关联）、同章/同题组分组。
- **补全分工**：初/高/职教关系边不在本版代写；已交付统一交接规范 `F:\Study\qingxue-work\1.9.6\RELATION-GRAPH-HANDOFF.md` 与三学段启动语（`HANDOFF-PROMPT-junior/senior/vocational.md`）+ 独立 QA 启动语（`HANDOFF-PROMPT-QA.md`），交由其它对话分学段补全；各学段产出 `graph/nodes.json`、`graph/relations.json`、适配校验器、`reports/GRAPH-VALIDATION.md` 与独立 `reports/GRAPH-QA.md`；负责人验收后再纳入题库归档/按需拉取。第一阶段节点：初中 169、高中 198、职教 361；`jfine-*`、`gks-*`、`job-*` 本轮不入图。
- 职教断链为既有数据问题，本版只记录、不修复（未创建 `voc-tourism-safety` 节点/边）。

## 10. 已知限制与未覆盖

- 云图固定视角后**不支持旋转**（按用户决定）；若需要从其它角度观察，只能缩放/平移。
- 视角仍是 2.5D 透视投影（固定 yaw/pitch），不是可自由环绕的真 3D；深度/遮挡关系与 1.9.5 默认视角一致。
- 单指拖动被有意忽略；点按与拖动的区分沿用触摸阈值（与 1.9.5 相同）。
- 通用标题过滤是**标题规则**：仅命中纯通用栏目名；带具体主题/学科限定的标题（如「常见易错点（数学）」）仍会作为具体记录进入云图；不是语义理解；被过滤记录仍完整保留在知识要点库、复习与数据中。
- 模拟器无真实「常见易错点」笔记，且未在实体真机测试；真实用户数据上的效果由单元/UI 测试 + 具体记录保留实测共同保障。
- 57–66 截图为 1.9.5 候选周期拍摄（功能未改），非 1.9.6 最终 APK 重拍；1.9.6 最终 APK 重拍的是受云图/文案影响的 52–56、67–71。
- 云图物理星座 5 颗中有 2 颗重叠，无障碍树只暴露 36/37 个节点；与 1.9.5 相同，不影响视觉与点按（重叠处可点按上层星点）。
- 其余继承自 1.9.5 的限制（语音未在实体真机、本地模型 ~229 MB、仅 64 位 ABI、Pro 内测、云服务可选等）见 README「已知限制」。

## 11. 发布记录（2027-01-01）

- **GitHub 预发布**：`v1.9.6-preview`（release id `506413698`；`draft=false`、`prerelease=true`、`make_latest=false`；target `9fc8eec4702028e1ef2efd62b1b17b01e8546ee6`；`published_at=2027-01-01T11:40:48Z`；<https://github.com/M-Y-chen/learnharness-android/releases/tag/v1.9.6-preview>）；资产：
  - `Lijie-1.9.6-preview.apk`（89,707,221 字节；GitHub digest `sha256:0545598c7b9b95e1cadb6af370613e54a88b309e018a1268d18123dbd507958c`）
  - `Lijie-question-bank-v1-2027-01-01.zip`（56,134,294 字节；GitHub digest `sha256:9bb61e5c1aeda0c1bb18292ff9c1bec16eed5fdd1ee4de88ff7e2ff7d61b4a59`）
  - `SHA256SUMS.txt`（194 字节；sha256 `560d714174dbc2c9a1a6733a334af356608787a132fcea6595dac87623799ba5`）
- **Android 仓库**：本地与远端 `main` = `9fc8eec4702028e1ef2efd62b1b17b01e8546ee6`（父 `e1965b2db6495c5ebf628f6563dc8f7bd1a17776`；树 `3d8888665de677ec8efc326eb8797710777c2918`；提交信息「1.9.6-preview：云图固定 2.5D（取消旋转）、通用易错点标题只留知识要点库、题库归档刷新」；40 文件变更，+904/−233）；`releases/latest` 仍为稳定版 `v1.3.0`（id `502240711`），1.9.5-preview 资产与历史保留。
- **官网**：页面提交本地 `4db802acd31aeff65f68e773cc532a1c37372d9c` → 远端 `23ffebd6caa4a40415ecedb3cfdb248cbb62494c`（树 `a89e609d5f62de7456d80f993f522e1303ee6acc`；API 推送，2 文件：`index.html`、`assets/js/i18n.js`；GitHub Pages 构建成功）；官网 README 验收记录本地 `6814eb8267b82e15005930350cda948e41c657c6` → 远端 `1b2ea67705094f5459679cf775aba5c2c24bd768`。线上浏览器复验 **31/31** 通过（Chrome 无头，桌面 1440×900 + 移动 390×844，中英双语；`site-review-v0196/live/verify.json`）：首屏版本与 CTA/下载按钮、Android 卡文件名/版本/大小/SHA 与复制按钮、6 条安装说明、功能卡 8 / FAQ 11、无旧 1.9.5 APK/Release 链接、无横向溢出、无 page/console error、无失败请求、自定义 404、三资产 Range `206`。
- **公网 Release 验证（快速校验 21/21）**：GitHub API 核对 release id / target / prerelease / 三资产大小与 digest 全部与本地一致；`releases/latest` 为 `v1.3.0`；`SHA256SUMS.txt` 全文下载与本地一致且两行匹配 APK/ZIP；Range 探测 APK `0-0/89707221`、ZIP `0-0/56134294`、SUMS `0-0/194`（均 206）。**未重新完整下载 146 MB 二进制资产**：本机到 GitHub Release CDN 限速（实测单流 2 MB 48.1 s ≈ 0.04 MB/s；4×2 MB 并行 116.1 s ≈ 0.07 MB/s），预计完整下载需 35–60 分钟；完整性由 GitHub digest + 本地 SHA-256 + SUMS 全文 + Range 大小交叉验证。结果 `F:\Study\qingxue-work\free-llm\release-verify-196.json`、日志 `verify-public-196-fast.log`；带完整下载的 `verify-public-196.mjs` 元数据检查在 `verify-public-196.log` 已 PASS，完整下载阶段因限速中止。

## 12. 相关文档

- [README](../README.md)（版本 / 功能 / 验证 / 发布清单）
- [screenshots/README](screenshots/README.md)（52–71 的 1.9.6 provenance）
- [PREVIEW_1.9.5.md](PREVIEW_1.9.5.md)（上一版：统一 3D 星图、语音三来源、公式、复习测试；历史）
- [SEED_CONTENT_1.9.4.md](SEED_CONTENT_1.9.4.md)（内容 v3；文件名沿用 1.9.4）
- [RELATION-GRAPH-HANDOFF.md](../../qingxue-work/1.9.6/RELATION-GRAPH-HANDOFF.md)（工作区外：关系图补全交接规范）

## 附录：本轮相关文件与证据

- 代码：`app/build.gradle.kts`、`app/src/main/java/com/mychen/learnharness/domain/seed/UnifiedStarLayout.kt`、`ui/screens/UnifiedStarMap.kt`、`ui/screens/KnowledgeMapScreen.kt`、`domain/seed/SeedNoteClassifier.kt`、`domain/seed/SeedMapBuilder.kt`、`domain/knowledge/KnowledgeMap.kt`、`domain/seed/SeedModels.kt`、`domain/seed/SeedStarLayout.kt`。
- 测试：`UnifiedStarLayoutTest.kt`、`KnowledgeMapSeedTest.kt`、`KnowledgeMapScreenTest.kt`、`SeedNoteClassifierTest.kt`、`SettingsScreenTest.kt`。
- 日志/证据（工作区 `F:\Study\qingxue-work\1.9.6\`）：`compile-196.log`、`test-targeted-196.log`、`test-mapscreen-196.log`、`fulltest-8.log`（首个全量：唯一失败为旧 3D 断言，已修）、`fulltest-9.log`（最终全量通过）、`assemble-release.log`、`build-sign-196.log`、`emulator-verify-196.log/.json`、`shots/196-*.png`、`qbank-network-audit.json`、`qbank-network-audit-output.txt`、`QBANK-NETWORK-AUDIT.md`、`RELATION-GRAPH-HANDOFF.md` 与 4 份 `HANDOFF-PROMPT-*.md`。
- 归档：`tools/question-bank-v1/`（4,119 文件）、`F:\Study\learnharness-release\Lijie-question-bank-v1-2027-01-01.zip`（56,134,294 字节，SHA-256 `9bb61e5c…`）、`qbank-zip-info.json`、`qbank-archive-report.json`。
- 截图：`docs/screenshots/`（52–56、67–71 为 1.9.6 重拍）。
