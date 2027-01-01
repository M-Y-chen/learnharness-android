# 扩充层变更记录（CHANGELOG）

> 只记 `expansion/` 扩充层的变化；核心 v1/extension/v2/jobs 题库与 361 节点关系图的变化见各自报告。  
> 每轮定时运行在文件顶部追加一条（最新在上）。

## 2027-01-01 · 第 3 轮（新增食品药品与粮食、交通运输两个新方向）

- 外部对比：教育部《职业教育专业目录（2021年）》（食品检验检测技术 490104，食品药品与粮食大类 49 / 食品类 4901；城市轨道交通运营管理 500606，交通运输大类 50 / 城市轨道交通类 5006）；阳光高考专业知识库（数据来源标注为教育部《职业教育专业教学标准-2025年修（制）订》）所列两个专业的核心课程；jssvc.edu.cn 食品检验检测技术 2024 级培养方案（7 门专业核心课）；河南质量工程职业学院 2025 级食品检验检测技术培养方案（感官分析能力要求）；hngm.edu.cn 与 jsviat.edu.cn 城市轨道交通运营管理培养方案；《中华人民共和国食品安全法》（2021 修正）；《食品安全抽样检验管理办法》（总局令第 15 号，2022 年第 61 号令修正）；GB 2760-2024、GB 2762-2025/2026、GB 2763-2026、GB 29921-2021、GB 4789 系列、GB 5009 系列、GB 14881-2025、GB 7718-2025、GB 28050-2025（关注新旧标准过渡）；《城市轨道交通运营管理规定》（交通运输部令 2018 年第 8 号）。来源/URL/访问日期见 `GAP-ANALYSIS.md` §7（访问日期 2027-01-01）。
- 新增方向（2）：`food` 食品药品与粮食；`transport` 交通运输。
- 新增扩充课程（2）：`exp-food-safety-testing` 食品安全与检验基础（8 个知识点，basic 2 / standard 6）；`exp-rail-transit-ops` 城市轨道交通运营基础（8 个知识点，basic 3 / standard 5）。
- 新增知识点（16）：`exp-food-safety-testing-01`～`08`；`exp-rail-transit-ops-01`～`08`。均含考查范围、核心要点、关联、岗位任务、来源与依据及题目机会；卡片在 `points/`。前两轮 32 个扩充点保留不变。
- 题目草稿：0 份（本轮未强求；题目机会已记录在各知识点 `questionIdeas`）。
- 校验：`node expansion/tools/validate-expansion.mjs --write-report --write-index` → **PASS（error 0 / warning 0）**；当前总盘 20 方向 / 54 门课程（48 核心 + 6 扩充）/ 409 个知识节点（核心 361 + 扩充 48）/ 80 岗位；扩充层级 basic 17 / standard 31 / advanced 0。
- 台账：`GAP-ANALYSIS.md` 增 §7；`BACKLOG.md` 将 BG-004、BG-006 改为 done，新增 BG-026、BG-027；`reports/CYCLE-20270101-3.md` 记录本轮；`EXPANSION.md` 入口更新为三轮累计表述。

## 2027-01-01 · 第 2 轮（现有方向补宽）

- 外部对比：教育部《职业教育专业目录（2021年）》（软件技术 510203、数字媒体技术 510204，电子与信息大类 → 计算机类）；《软件技术专业教学标准（高等职业教育专科）》（510203，公开 PDF 转载，含软件测试与计算机软件测试员 4-04-05-02 要求）；《软件技术专业人才培养方案》（510203，2025）；国家网信办等七部门《生成式人工智能服务管理暂行办法》（2023-07-10 公布，2023-08-15 施行）；国家网信办等四部门《人工智能生成合成内容标识办法》（国信办通字〔2025〕2号，2025-09-01 施行）。来源/URL/访问日期见 `GAP-ANALYSIS.md` §6（访问日期 2027-01-01）。
- 新增方向：0（方向总数保持 18）；新增现有方向扩充条目（`kind: "existing"`）2 个：`soft` 软件技术、`digi` 数字媒体技术。
- 新增扩充课程（2）：`exp-soft-testing` 软件测试与质量保证（8 个知识点，basic 2 / standard 6）；`exp-digi-aigc` AIGC与数字内容创作基础（8 个知识点，basic 3 / standard 5）。
- 新增知识点（16）：`exp-soft-testing-01`～`08`；`exp-digi-aigc-01`～`08`。均含考查范围、核心要点、关联核心节点、岗位任务、来源与依据及题目机会；卡片在 `points/`。第 1 轮 16 点保留不变。
- 题目草稿：0 份（本轮未强求；题目机会已记录在各知识点 `questionIdeas`）。
- 校验：`node expansion/tools/validate-expansion.mjs --write-report --write-index` → **PASS（error 0 / warning 0）**；当前总盘 18 方向 / 52 门课程（48 核心 + 4 扩充）/ 393 个知识节点（核心 361 + 扩充 32）/ 80 岗位；扩充层级 basic 12 / standard 20 / advanced 0。
- 台账：`GAP-ANALYSIS.md` 增 §6；`BACKLOG.md` 将 BG-013、BG-019 改为 doing（部分完成），新增 BG-024、BG-025；`reports/CYCLE-20270101-2.md` 记录本轮；`EXPANSION.md` 入口更新为两轮累计表述。

## 2027-01-01 · 第 1 轮（首次补充）

- 外部对比：教育部《职业教育专业目录（2021年）》官方通知（教职成〔2021〕2号，19 个专业大类 / 97 个专业类 / 1349 个专业）；建筑工程施工（640301）专业简介（教育部《职业教育专业简介（2022年修订）》转引）与培养方案；幼儿保育（770101）培养方案；教育部《幼儿园保育教育质量评估指南》（教基〔2022〕1号）；国家卫健委《托育机构保育指导大纲（试行）》。来源/URL/访问日期见 `GAP-ANALYSIS.md` §5（访问日期 2027-01-01）。
- 新增方向（2）：`civil` 土木建筑；`edu-sport` 教育与体育。
- 新增扩充课程（2）：`exp-civil-construction` 建筑构造与施工基础（8 个知识点）；`exp-early-childhood-care` 幼儿保育基础（8 个知识点）。
- 新增知识点（16）：`exp-civil-construction-01`～`08`（basic 3 / standard 5）；`exp-early-childhood-care-01`～`08`（basic 4 / standard 4）。均含考查范围、核心要点、关联、岗位任务、来源与依据及题目机会；卡片在 `points/`。
- 题目草稿：0 份（本轮未强求；题目机会已记录在各知识点 `questionIdeas`）。
- 校验：`node expansion/tools/validate-expansion.mjs --write-report --write-index` → **PASS（error 0 / warning 0）**；当前总盘 18 方向 / 50 门课程（48 核心 + 2 扩充）/ 377 个知识节点（核心 361 + 扩充 16）/ 80 岗位。
- 台账：`GAP-ANALYSIS.md` 增 §5；`BACKLOG.md` 关闭 BG-001、BG-005，新增 BG-022、BG-023；`reports/CYCLE-20270101.md` 记录本轮。

## 2027-01-01 · 初始化

- 建立职教知识扩充层：`README.md`、`taxonomy.json`（空扩充清单）、`GAP-ANALYSIS.md`、`BACKLOG.md`、`CHANGELOG.md`、`question-drafts/README.md`、`tools/validate-expansion.mjs`。
- 核心基线只读统计：16 方向 / 48 门 v2 课程 / 288 个 v2 章节节点 / v1 25 / ext 48 / 80 岗位 / 361 图节点 / 740 关系边。
- 本轮新增方向：0；扩充课程：0；扩充知识点：0。
- 校验：`node expansion/tools/validate-expansion.mjs --write-report --write-index` → PASS（error 0 / warning 0）。
- 备注：题目草稿 0；外部对比记录待首次定时运行补齐；本层不自动修改核心题库与关系图。
