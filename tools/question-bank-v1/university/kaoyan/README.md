# 理阶考研方向专业工作区扩展包（university/kaoyan）

> 大学部分 2027-01-01 扩展 · 分类依据见 [TAXONOMY.md](TAXONOMY.md) · 机器可读定义见 [taxonomy.json](taxonomy.json)  
> 边界：独立于 `_shared/` 与 6 个大学 v1 工作区（`uni-math`、`uni-physics`、`uni-biology`、`uni-economics`、`uni-cs`、`uni-psychology`）；不改共享校验器、种子目录、v1 的 `points/` 或 `bank/points/`。

## 1. 这是什么

现有大学 v1 只有 6 个宽口径学科工作区（32 个知识点、96 题），对考研人群来说学科与专业方向仍然太少，且 v1 题目定位在“大学基础”。本轮参照全国硕士研究生招生考试的**公共课 + 主流专业课**结构，先梳理“专业工作区 → 知识点 → 范围卡”，再按考研难度出题。

- 首批：**16 个专业工作区**（3 个公共课 + 13 个专业课）、**68 个知识点**、**272 道考研级原创题**。
- 专项强化：另设 **1 个“考研数学·极限专项强化”工作区（`ky-math-limits`）**：**9 个知识点**、**36 道考研级原创题**，覆盖极限的概念与性质、极限计算、未定式、积分型极限、数列极限、连续性、存在性证明与闭区间连续函数性质，形成完整的极限与连续专项。
- 当前合计：**17 个工作区 / 77 个知识点 / 308 道题**。
- 每点 4 题：`01 single/standard`、`02 single/challenge`、`03 short/challenge`、`04 multi/challenge`。
- 扩展点与工作区全部使用 `ky-` 前缀，不在种子内容 v3 的 128 个知识点内；不进入 `_shared/tools/validate-bank.mjs` 的 v1 校验，也不改动 6 个 v1 工作区。
- 后续路线（第二批）见 [TAXONOMY.md](TAXONOMY.md) 第 9 节与 `taxonomy.json` 的 `roadmap`，包括 199 管理类联考、432 应用统计、新闻传播、翻译、国际中文教育、历史学、艺术学、农学、物理学、哲学等。

## 2. 专业工作区一览

| 类型 | 工作区 | 名称 | 知识点 | 题数 |
|---|---|---|---:|---:|
| 公共课 | `ky-math` | 考研数学（数学一/二/三） | 5 | 20 |
| 公共课 | `ky-english` | 考研英语（英语一/英语二） | 4 | 16 |
| 公共课 | `ky-politics` | 考研政治（101 思想政治理论） | 4 | 16 |
| 专业课 | `ky-cs` | 计算机学科专业基础（408） | 5 | 20 |
| 专业课 | `ky-economics` | 经济学（微观经济学与宏观经济学） | 5 | 20 |
| 专业课 | `ky-finance` | 金融学综合（431） | 4 | 16 |
| 专业课 | `ky-accounting` | 会计与财务管理 | 4 | 16 |
| 专业课 | `ky-management` | 管理学（管理学原理与组织管理） | 4 | 16 |
| 专业课 | `ky-psychology` | 心理学专业基础（312） | 4 | 16 |
| 专业课 | `ky-education` | 教育学专业基础（311） | 4 | 16 |
| 专业课 | `ky-law` | 法律硕士（398/498） | 4 | 16 |
| 专业课 | `ky-medicine` | 临床医学综合能力（306 西医） | 5 | 20 |
| 专业课 | `ky-ee` | 电子信息（信号、电路与通信） | 4 | 16 |
| 专业课 | `ky-mechanical` | 机械工程（力学与机械设计） | 4 | 16 |
| 专业课 | `ky-materials` | 材料与化学 | 4 | 16 |
| 专业课 | `ky-biology` | 生物学 | 4 | 16 |
| 专项强化 | `ky-math-limits` | 考研数学·极限专项强化 | 9 | 36 |
| **合计** | **17 个工作区** | — | **77** | **308** |

## 3. 文件结构

```text
university/kaoyan/
  README.md                           # 本文件
  TAXONOMY.md                         # 分类依据、专业工作区与知识点梳理、后续路线
  taxonomy.json                       # 17 个工作区 / 77 个知识点的机器可读定义
  tools/
    build-point-cards.mjs             # 由 taxonomy.json 生成范围卡与工作区 README
    validate-kaoyan.mjs               # 扩展包结构校验器 / 汇总生成器
  workspaces/
    <workspaceId>/
      README.md                       # 工作区说明
      points/<pointId>.md             # 知识点范围卡（只读参考）
      bank/points/<pointId>.json      # 写手产出：每点 4 题
      bank/<workspaceId>.json         # 校验器生成的工作区汇总
      reports/VALIDATION.md           # 结构校验报告
      reports/verification/<pointId>.md  # 独立验证记录
      reports/SUMMARY.md              # 工作区交接总结
  bank/
    university-kaoyan.json            # 校验器生成的全量扩展汇总
  reports/
    VALIDATION.md                     # 全量结构校验报告
    SUMMARY.md                        # 考研扩展包交接总结
```

## 4. 题目文件格式

顶层对象：

```json
{
  "schemaVersion": 1,
  "bankVersion": "v1-kaoyan",
  "stageId": "university",
  "clusterId": "ky-math",
  "clusterTitle": "考研数学（数学一/二/三）",
  "pointId": "ky-math-limits-differential",
  "topic": "极限、连续与一元微分学",
  "generatedAt": "2027-01-01",
  "questions": [ ... ]
}
```

题目对象与 v1 相同：`id`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`、`tags`、`source`。  
`id` 规则：`qb-v1-<pointId>-NN`（NN 两位，从 01 起；`pointId` 自带 `ky-` 前缀，全局不冲突）。

每点 4 题：

| 后缀 | kind | difficulty | 说明 |
|---|---|---|---|
| `01` | `single` | `standard` | 考研基础单选：核心概念、基本判断或单步计算 |
| `02` | `single` | `challenge` | 考研标准/综合单选：1–2 步推理、易混概念或小型综合应用 |
| `03` | `short` | `challenge` | 考研简答/计算/材料分析：参考答案 + 分点评分要点 |
| `04` | `multi` | `challenge` | 考研多选：题干标注“（多选）”，4 选项、2–3 个正确项 |

> 扩展包不走 v1 的 `01 basic / 02 standard / 03 standard` 基线，整体上移到考研基础与综合难度；仍使用 A–D 四选项、单选答案唯一、多选 2–3 项、简答 `options`/`answer` 为 `[]`。  
> 除 `ky-english` 可使用英文题干/材料外，其余工作区题干使用简体中文，必要英文术语可括注。

## 5. 校验与验证

```powershell
# 单个工作区（写作/验证阶段）
node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-math --write-report --write-cluster

# 全量（收尾阶段）
node university/kaoyan/tools/validate-kaoyan.mjs --write-report --write-cluster --require-verification
```

- `--write-report`：写各工作区 `reports/VALIDATION.md`；全量模式另写 `kaoyan/reports/VALIDATION.md`。
- `--write-cluster`：无 error 时写各工作区 `bank/<workspaceId>.json`；全量模式另写 `kaoyan/bank/university-kaoyan.json`。
- `--require-verification`：检查每点 `reports/verification/<pointId>.md` 是否存在并含 `verified` 结论（收尾时使用）。
- 校验器只查结构/规则；答案正确性、干扰项、解析一致性、知识范围与考研难度必须由独立验证者复核。
- 流程与 v1 相同：写手自检 → 负责人结构校验 → 未参与写作的验证者盲解复核 → 问题交回原写手修复并复核 → 全量校验 0 error → 汇总交接。

## 6. 边界

- 只写 `university/kaoyan/`；不改 `_shared/`、6 个大学 v1 工作区、其他学段工作区、App/桌面仓库或 `seed-1.9.4`。
- 不运行 Gradle/构建、不部署/发布、不做数据库/App 接入、不 Git 提交/推送。
- 所有题目原创；不复制考研真题、教材、培训机构题目或网络题；题目字段不含外部链接、图片、品牌、机构名、真实个人信息。
- 题目定位是考研**基础与综合训练**，不是押题；不承诺覆盖某校某年真题；具体院校/年份的考试科目与大纲以招生单位当年公布为准。

## 7. 相关文档

- 分类与调研：[TAXONOMY.md](TAXONOMY.md)
- 共享规范（只读参考）：[02-QUESTION-SPEC.md](../../_shared/02-QUESTION-SPEC.md)、[03-QUALITY-AND-VALIDATION.md](../../_shared/03-QUALITY-AND-VALIDATION.md)
- 大学 v1 总览：[../SUMMARY.md](../SUMMARY.md)
- 职教扩展包先例：[../../vocational/extension/README.md](../../vocational/extension/README.md)
