# 理阶初中全科扩展题库（jext-1.0）

> 初中方向 v1 扩展包 · 2027-01-01  
> 分类依据与来源：[../TAXONOMY.md](../TAXONOMY.md)  
> 边界：本目录独立于 `_shared/` 与 8 个 v1 工作区；不改共享校验器、v1 种子目录、v1 `bank/points/` 或 `points/` 参考。

## 1. 这是什么

- 仓库 v1 种子题库的初中部分固定为 8 个学科方向 / 35 个知识点 / 105 题。本扩展包按[义务教育课程方案与课程标准（2022年版）](https://www.gov.cn/zhengce/zhengceku/2022-04/21/content_5686535.htm)所列初中阶段学科，扩展为 **15 个分类 / 134 个扩展知识点**，每个知识点 **5 道题**，共 **670 道扩展题**。
- 初中方向合计：**15 个学科分类 + 8 个 v1 方向 / 169 个知识点 / 775 道题**（v1 35 点 105 题 + 扩展 134 点 670 题）。
- 扩展点以 `jext-` 开头，不在种子内容 v3 的 128 点内；扩展包不进入 `_shared/tools/validate-bank.mjs` 的 v1 校验，也不影响 8 个 v1 工作区的汇总。是否并入 App 内容 v4/后续版本、如何映射新学科，由 1.9.5 汇总对话统一决定。

> **质量状态（2027-01-01）**：全量结构校验 **PASS（0 error / 0 warning）**；答案位置/组合与分布审计全部通过；**134/134 个知识点、670/670 道题均由未参与写作者独立验证通过（5/5 verified）**，无未关闭 issue。详见 [reports/SUMMARY.md](reports/SUMMARY.md) 与 [reports/VALIDATION.md](reports/VALIDATION.md)。

## 2. 分类总览

| 分类 | ID | 扩展点 | 扩展题 | 对应 v1 |
|---|---|---:|---:|---|
| 语文 | `jext-chinese` | 12 | 60 | 新增 |
| 数学 | `jext-math` | 16 | 80 | `junior-math` |
| 英语 | `jext-english` | 12 | 60 | 新增 |
| 道德与法治 | `jext-morality` | 10 | 50 | 新增 |
| 历史 | `jext-history` | 12 | 60 | 新增 |
| 地理 | `jext-geography` | 10 | 50 | `junior-earth` |
| 物理 | `jext-physics` | 12 | 60 | `junior-physics` |
| 化学 | `jext-chemistry` | 10 | 50 | `junior-chemistry` |
| 生物 | `jext-biology` | 10 | 50 | `junior-biology` |
| 信息科技 | `jext-it` | 8 | 40 | `junior-tech` |
| 科学 | `jext-science` | 4 | 20 | 新增（跨学科） |
| 体育与健康 | `jext-pe` | 4 | 20 | 新增 |
| 艺术 | `jext-art` | 6 | 30 | 新增 |
| 劳动 | `jext-labor` | 4 | 20 | 新增 |
| 综合实践 | `jext-practice` | 4 | 20 | 新增 |
| **合计** | **15 类** | **134** | **670** | — |

## 3. 文件结构

```text
extension/
  README.md                          # 本文件
  AUTHORING-GUIDE.md                 # 写作、答案分布与验证契约
  taxonomy-plan.json                 # 分类、知识点 ID/标题与来源（源数据）
  taxonomy.json                      # 合并元数据后的机器可读分类（生成）
  taxonomy/points/<pointId>.json     # 写手产出：范围元数据
  points/<pointId>.md                # 范围卡（由 build-taxonomy.mjs 生成）
  tools/
    build-taxonomy.mjs               # 合并元数据 → taxonomy.json + 范围卡
    build-taxonomy-doc.mjs           # 生成 ../TAXONOMY.md
    validate-extension.mjs           # 扩展包结构校验与汇总生成
    audit-targets.mjs                # 答案位置/组合、元数据与分布审计
  bank/points/<pointId>.json         # 写手产出：每点 5 题
  bank/<categoryId>.json             # 校验器生成的分类汇总（15 个）
  bank/junior-extension.json         # 校验器生成的全量扩展汇总
  reports/
    VALIDATION.md                    # 结构校验报告
    verification/<pointId>.md        # 独立验证记录（每点一份）
    SUMMARY.md                       # 交接总结
```

## 4. 题目文件格式

顶层对象：

```json
{
  "schemaVersion": 1,
  "bankVersion": "v1-ext",
  "stageId": "junior",
  "categoryId": "jext-chinese",
  "categoryTitle": "语文",
  "pointId": "jext-chinese-pronunciation",
  "topic": "字音字形与书写规范",
  "generatedAt": "2027-01-01",
  "questions": [ ... ]
}
```

题目对象与 v1 相同：`id`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`、`tags`、`source`。  
`id` 规则：`qb-v1-<pointId>-NN`（NN 两位，从 01 起；扩展 pointId 自带 `jext-` 前缀，与 v1 不冲突）。

每个知识点 5 题：

| 后缀 | kind | difficulty | 说明 |
|---|---|---|---|
| `01` | `single` | `basic` | 基础单选 |
| `02` | `single` | `standard` | 标准单选 |
| `03` | `short` | `standard` | 标准简答（`reference` 含“参考答案：”和“评分要点：”） |
| `04` | `multi` | `standard` | 标准多选（题干明确“（多选）”，2–3 个正确项） |
| `05` | `single` 或 `short` | `challenge` | 挑战题：中考情境、材料分析、实验探究或综合推理 |

## 5. 校验与汇总

```powershell
# 全量校验并生成报告与汇总（负责人执行）
node extension/tools/validate-extension.mjs --write-report --write-cluster

# 写作过程中只校验自己负责的知识点
node extension/tools/validate-extension.mjs --only=jext-chinese-pronunciation,jext-chinese-vocabulary

# 答案位置/组合与元数据审计
node extension/tools/audit-targets.mjs
```

- 校验内容：分类/知识点覆盖、范围元数据完整性、顶层字段、ID、01–05 基线、选项/答案、解析前缀与一致性、简答参考答案与评分要点、禁用表述、外部链接/图片、单选与多选分布等。
- 无 error 时生成 `bank/<categoryId>.json`（15 个）与 `bank/junior-extension.json`。
- 校验器只查结构与规则；答案正确性、歧义、解析一致性与知识范围必须由独立验证者复核。
- 范围卡由 `tools/build-taxonomy.mjs` 从元数据生成，不手写。

## 6. 质量流程

与 v1 相同：写手按范围卡和元数据出题并自检 → 未参与写作者独立盲解后对照答案/解析 → 问题交回原写手修复并复核 → 结构校验 0 error → 生成报告与汇总。  
全部扩展题原创，不复制教材、考试真题或网络题库；题目中不出现外部链接、图片、品牌及个人隐私。学科特定的准确性、安全性与边界要求见 `AUTHORING-GUIDE.md`。

## 7. 相关文档

- 分类与扩展方案：[../TAXONOMY.md](../TAXONOMY.md)
- 写作与验证指南：[AUTHORING-GUIDE.md](AUTHORING-GUIDE.md)
- 交接总结：[reports/SUMMARY.md](reports/SUMMARY.md)；全量校验：[reports/VALIDATION.md](reports/VALIDATION.md)
- 共享规范（只读参考）：[../../_shared/02-QUESTION-SPEC.md](../../_shared/02-QUESTION-SPEC.md)、[../../_shared/03-QUALITY-AND-VALIDATION.md](../../_shared/03-QUALITY-AND-VALIDATION.md)
- v1 工作区：`../junior-math/`、`../junior-physics/`、`../junior-biology/`、`../junior-chemistry/`、`../junior-earth/`、`../junior-economics/`、`../junior-learning/`、`../junior-tech/`
