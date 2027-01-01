# 理阶高中高考全科扩展题库（gext-1.0）

> 高中方向 v1 扩展包 · 2027-01-01  
> 分类与考纲映射：[../TAXONOMY.md](../TAXONOMY.md)  
> 知识层（更细的考纲知识库）：[../syllabus/README.md](../syllabus/README.md)（gks-1.0，官方课标 PDF 入库，396 个知识点）  
> 边界：本目录独立于 `_shared/` 与 8 个 v1 工作区；不改共享校验器、v1 种子目录、v1 `bank/points/` 或 `points/` 参考。
>
> **交付状态：已完成。** 结构校验 PASS（0 error / 0 warning）；独立验证 162/162 个知识点、810/810 道题通过；10 项修订全部闭环，0 项未关闭阻塞问题。交接结果与边界说明见 [reports/SUMMARY.md](reports/SUMMARY.md)。

## 1. 这是什么

- 仓库 v1 种子题库的高中部分固定为 8 个方向 / 36 个知识点 / 108 题，知识点偏少，且缺少语文、英语、思想政治、历史、地理等高考核心学科。本扩展包面向中国高考，按普通高中课程标准（2017年版2020年修订）和新高考共通要求，扩展为 **9 个文化科目分类 / 162 个知识点 / 每点 5 题 / 共 810 道扩展题**。
- 覆盖科目：语文、数学、英语、物理、化学、生物、思想政治、历史、地理；支持新高考 3+1+2 与 3+3 的选科组合（学生按自己的选科使用对应学科即可）。
- 高中学段合计：v1 8 个方向 / 36 点 / 108 题 + 扩展 9 科 / 162 点 / 810 题 = **198 个知识点条目 / 918 题**（扩展与 v1 在少数主题上存在衔接和适度重叠，合计条目数不等于互不重复的概念数）。
- 扩展点以 `gext-` 开头，不在种子内容 v3 的 128 点内；扩展包不进入 `_shared/tools/validate-bank.mjs` 的 v1 校验，也不影响 8 个 v1 工作区的汇总。是否并入 App 内容 v4/后续版本、如何映射新学科，由 1.9.5 汇总对话统一决定。

> **高分边界**：本包提供高考 9 科知识梳理与配套练习的内容底座；掌握全部知识点并完成训练，是冲击高分的必要条件之一，但不能替代完整模拟卷、当地考试说明校准、英语听说/写作专项训练、教师反馈与考场发挥。本包不承诺仅凭刷完题库即可得到某一具体分数。

## 2. 分类总览

| 分类 | ID | 扩展点 | 扩展题 | 对应 v1 | 对应高考内容 |
|---|---|---:|---:|---|---|
| 语文 | `gext-chinese` | 17 | 85 | 新增 | 现代文阅读、古诗文阅读、语言文字运用、写作、整本书阅读 |
| 数学 | `gext-math` | 21 | 105 | `senior-math` | 集合与逻辑、函数与导数、三角、向量与复数、数列、立体几何、解析几何、概率统计、计数原理、建模 |
| 英语 | `gext-english` | 16 | 80 | 新增 | 听力、语法词汇、阅读完形、七选五、语法填空、应用文写作、读后续写 |
| 物理 | `gext-physics` | 18 | 90 | `senior-physics` | 力学、热学、电磁学、光学、近代物理、实验与综合 |
| 化学 | `gext-chemistry` | 18 | 90 | `senior-chemistry` | 基本概念与计量、元素化合物、反应原理、有机化学、物质结构、实验 |
| 生物 | `gext-biology` | 20 | 100 | `senior-biology` | 分子与细胞、遗传与进化、稳态与调节、生物与环境、生物技术与实验 |
| 思想政治 | `gext-politics` | 17 | 85 | 新增（部分关联 `senior-economics`） | 中国特色社会主义、经济与社会、政治与法治、哲学与文化、国际政治与经济、法律与生活、逻辑与思维 |
| 历史 | `gext-history` | 19 | 95 | 新增 | 中国古代史、中国近现代史、世界史、国家制度与社会治理、经济与社会生活、文化交流与传播 |
| 地理 | `gext-geography` | 16 | 80 | `senior-earth` | 自然地理、人文地理、区域发展、资源环境与国家安全、地理信息技术与实践 |
| **合计** | **9 类** | **162** | **810** | — | — |

## 3. 文件结构

```text
extension/
  README.md                          # 本文件
  AUTHORING-GUIDE.md                 # 写作、答案分布、学科边界与验证契约
  taxonomy-plan.json                 # 分类、模块、知识点与考纲依据（源数据）
  taxonomy.json                      # 合并元数据后的机器可读分类（生成）
  workplan.json                      # 写作/验证分组与每点答案目标（内部计划）
  taxonomy/points/<pointId>.json     # 写手产出：范围元数据
  points/<pointId>.md                # 范围卡（由 build-taxonomy.mjs 生成）
  tools/                             # 合并、校验、审计与文档生成工具
  bank/points/<pointId>.json         # 写手产出：每点 5 题
  bank/<categoryId>.json             # 校验器生成的分类汇总（9 个）
  bank/senior-extension.json         # 校验器生成的全量扩展汇总
  reports/
    VALIDATION.md                    # 结构校验报告
    verification/<pointId>.md        # 独立验证记录（每点一份）
    SUMMARY.md                       # 交接总结
    WORKLOG.md                       # 内部工作日志
```

## 4. 题目文件格式

顶层对象：

```json
{
  "schemaVersion": 1,
  "bankVersion": "v1-ext",
  "stageId": "senior",
  "categoryId": "gext-math",
  "categoryTitle": "数学",
  "pointId": "gext-math-functions",
  "topic": "函数的概念与性质",
  "generatedAt": "2027-01-01",
  "questions": [ ... ]
}
```

题目对象与 v1 相同：`id`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`、`tags`、`source`。  
`id` 规则：`qb-v1-<pointId>-NN`（NN 两位，从 01 起；扩展 pointId 自带 `gext-` 前缀，与 v1 不冲突）。

每个知识点 5 题：

| 后缀 | kind | difficulty | 说明 |
|---|---|---|---|
| `01` | `single` | `basic` | 基础单选 |
| `02` | `single` | `standard` | 标准单选 |
| `03` | `short` | `standard` | 标准简答（`reference` 含“参考答案：”和“评分要点：”） |
| `04` | `multi` | `standard` | 标准多选（题干明确“（多选）”，2–3 个正确项） |
| `05` | `single` 或 `short` | `challenge` | 挑战题：高考情境、材料分析、实验探究或综合推理 |

> 多选与挑战题为题库训练题型，用于强化辨析与综合应用；不表示每个省份每科试卷都使用这些题型。英语听力以文字化材料训练，不替代音频听力；其他小语种和口语听说不在本包范围。

## 5. 校验与汇总

```powershell
# 写作过程中只校验自己负责的知识点
node extension/tools/validate-extension.mjs --only=gext-math-functions,gext-math-exp-log

# 全部写手完成后由负责人运行
node extension/tools/validate-extension.mjs --write-report --write-cluster

# 答案位置/组合与元数据审计
node extension/tools/audit-targets.mjs
node extension/tools/audit-verification.mjs
node extension/tools/audit-completeness.mjs
```

- 校验内容：分类/知识点覆盖、模块与范围元数据、顶层字段、ID、01–05 基线、选项/答案、解析前缀与一致性、简答参考答案与评分要点、禁用表述、外部链接/图片、单选与多选分布等。
- 无 error 时生成 `bank/<categoryId>.json`（9 个）与 `bank/senior-extension.json`。
- 校验器只查结构与规则；答案正确性、歧义、解析一致性、知识范围与难度须由独立验证者复核。
- 范围卡由 `tools/build-taxonomy.mjs` 从元数据生成，不手写。
- 本次交付已生成全部范围卡、分类/全量汇总与 `reports/VALIDATION.md`；`audit-completeness.mjs` 对 162 点 / 810 题、与 v1 的题干/QID 去重、汇总一致性和验证覆盖做最终完整性审计，结果为 0 error。最终结果、10 项修订闭环与非阻塞说明见 [reports/SUMMARY.md](reports/SUMMARY.md)。

## 6. 质量流程

与 v1 相同：写手按范围元数据和 `AUTHORING-GUIDE.md` 出题并自检 → 未参与写作者独立盲解后对照答案/解析 → 问题交回原写手修复并复核 → 结构校验 0 error → 生成报告与汇总。  
全部扩展题原创，不复制教材、考试真题或网络题库；题目中不出现外部链接、图片、品牌及个人隐私。学科特定的准确性、安全性与边界要求见 `AUTHORING-GUIDE.md`。

## 7. 设计依据与使用建议

- 范围依据：[教育部普通高中课程方案和语文等学科课程标准（2017年版2020年修订）](http://www.moe.gov.cn/srcsite/A26/s8001/202006/t20200603_462199.html)。
- 能力与情境参照：[《中国高考评价体系》答记者问](http://www.moe.gov.cn/jyb_xwfb/s271/202001/t20200107_414613.html)；该文件明确高考评价体系不是考试大纲或范围规范文件，具体范围以课程标准和当地考试说明为准。
- 使用建议：先定选科组合，再按“学科 → 模块 → 知识点”顺序学习；先读范围卡，再完成每点 5 题，最后用完整模拟卷与教师反馈校准。详见 [../TAXONOMY.md](../TAXONOMY.md) 第 6 节。

## 8. 相关文档

- 分类与考纲映射：[../TAXONOMY.md](../TAXONOMY.md)
- 写作与验证指南：[AUTHORING-GUIDE.md](AUTHORING-GUIDE.md)
- 共享规范（只读参考）：[../../_shared/02-QUESTION-SPEC.md](../../_shared/02-QUESTION-SPEC.md)、[../../_shared/03-QUALITY-AND-VALIDATION.md](../../_shared/03-QUALITY-AND-VALIDATION.md)
- v1 工作区：`../senior-math/`、`../senior-physics/`、`../senior-biology/`、`../senior-chemistry/`、`../senior-earth/`、`../senior-economics/`、`../senior-learning/`、`../senior-tech/`
