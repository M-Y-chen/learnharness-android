# 理阶初中全科细化考点/重点卡（jext-fine-1.0）

> 学段：初中（`junior`）· 日期：2027-01-01 · 目录：`junior/outline/`  
> 在现有 15 类 / 134 个扩展锚点、670 道精题之上，再细化出「重点卡」层：只给重点，题目与讲解由大模型在运行时按点生成。

## 1. 这一层是什么

- **上一层的锚点**：`extension/taxonomy.json` 的 134 个知识点，每点 5 题，见 `extension/bank/junior-extension.json`。
- **这一层的细考点**：把每个锚点拆成 4–10 个可单独学习/练习的「重点卡」，共 **1077 个**。
- **每张重点卡包含**：所属学科与锚点、年级、领域、难度、标题、一句话重点、2–4 条关键要点、常见考法、常见易错、检索词。
- **不含**：静态题目、选项、答案、长篇讲解。选中细点后，把卡片上下文交给大模型实时生成；需要现成题目时，按 `anchorId` 取锚点的 5 道精题。

## 2. 规模总览

| 分类 | 锚点 | 细考点 | 目标 | basic | standard | challenge |
|---|---:|---:|---:|---:|---:|---:|
| 语文（`jext-chinese`） | 12 | 92 | 92 | 26 | 53 | 13 |
| 数学（`jext-math`） | 16 | 108 | 108 | 36 | 55 | 17 |
| 英语（`jext-english`） | 12 | 92 | 92 | 28 | 54 | 10 |
| 道德与法治（`jext-morality`） | 10 | 83 | 83 | 24 | 42 | 17 |
| 历史（`jext-history`） | 12 | 103 | 103 | 27 | 60 | 16 |
| 地理（`jext-geography`） | 10 | 84 | 84 | 22 | 46 | 16 |
| 物理（`jext-physics`） | 12 | 102 | 102 | 40 | 47 | 15 |
| 化学（`jext-chemistry`） | 10 | 82 | 82 | 33 | 34 | 15 |
| 生物（`jext-biology`） | 10 | 82 | 82 | 32 | 39 | 11 |
| 信息科技（`jext-it`） | 8 | 56 | 56 | 19 | 29 | 8 |
| 科学（`jext-science`） | 4 | 38 | 38 | 8 | 18 | 12 |
| 体育与健康（`jext-pe`） | 4 | 36 | 36 | 12 | 18 | 6 |
| 艺术（`jext-art`） | 6 | 49 | 49 | 16 | 24 | 9 |
| 劳动（`jext-labor`） | 4 | 36 | 36 | 14 | 17 | 5 |
| 综合实践（`jext-practice`） | 4 | 34 | 34 | 10 | 18 | 6 |
| **合计** | **134** | **1077** | **1077** | **347** | **554** | **176** |

与上一层合起来：**15 类 / 134 个锚点 / 1077 个细考点**；锚点精题仍为 **670 道**（未改）；v1 的 35 点 / 105 题未改。

## 3. 怎么用

1. **App 展示重点**：读取 `outline/fine-points.json`（扁平数组，每项带 `categoryId`、`anchorId`、`grades`、`domain`、`difficulty`、`title`、`summary`）；按分类展示可读 `outline/categories/<categoryId>.json`。
2. **调用大模型实时出题**：选一个细考点，把 `title + summary + keyPoints + examFocus + commonMistakes + grades` 放入提示词；示例模板见 [outline/README.md](outline/README.md)。
3. **取现成精题**：按细点的 `anchorId` 找到 `extension/bank/points/<anchorId>.json`（锚点 5 题）或 `extension/bank/junior-extension.json`（全量）。
4. **变化/新增**：写入 `outline/parts/<anchorId>.json`，运行校验、合并与审计工具；不要手改生成物。

示例（数学）：

```text
数学 → 有理数与实数 → 正负数与有理数的分类 → jfine-math-real-numbers-01
  summary：理解正数、负数的意义，能按整数与分数或按正负性对有理数正确分类。
  keyPoints：0 既不是正数也不是负数，但它是整数。 / 有理数包括整数和分数……
  anchorId：jext-math-real-numbers → extension/bank/points/jext-math-real-numbers.json（5 道精题）
```

## 4. 文件索引

- [outline/README.md](outline/README.md)：使用说明、字段说明、运行时生成提示词模板、与锚点题库的映射。
- [outline/AUTHORING-GUIDE.md](outline/AUTHORING-GUIDE.md)：拆分标准、字段约束、分学科注意事项、验证流程。
- `outline/outline.json`：15 类 / 134 锚点 / 细考点的完整层级。
- `outline/fine-points.json`：全部细考点扁平数组（推荐程序读取）。
- `outline/categories/<categoryId>.json`：15 个分学科 JSON；`outline/docs/<categoryId>.md`：15 份分学科可读文档。
- `outline/reports/VALIDATION.md`：结构校验报告；`outline/reports/verification/<categoryId>.md`：独立验证记录；`outline/reports/SUMMARY.md`：交接总结。

## 5. 质量状态

- 结构校验：见 [outline/reports/VALIDATION.md](outline/reports/VALIDATION.md)；以最新一次全量校验为准。
- 独立验证：15/15 个分类已有验证记录并结论通过（最终状态见 [outline/reports/SUMMARY.md](outline/reports/SUMMARY.md)）。
- 锚点 670 道精题与 v1 35 点 / 105 题保持原状，未因本层改动。

## 6. 设计边界

- 本层是「重点卡/细目」，不是题库；不替代锚点精题，也不替代运行时的讲解与练习生成。
- 持续补充按 `EXPANSION-GUIDE.md` §3 的受限例外，只为新增细点所必需的锚点追加 `scope` 说明（不改编题目、锚点 ID/标题/keyPoints/avoid）；逐轮记录见 `outline/reports/EXPANSION-LOG.md` 与 `outline/reports/EXPANSION-SCOPE-SYNC.md`；670 题总数不变。
- 年级与领域为学习定位参考，各地教材版本、教学进度与中考安排可能不同；以当地教材与考试说明为准。
- 细点范围不超出 2022 年版义务教育课程标准和初中主流教材的公共内容；不使用高中/竞赛内容充数。
