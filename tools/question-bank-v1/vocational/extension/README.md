# 理阶职业教育扩展题库（牛客参考分类）

> 职业教育方向 v1 扩展包 · 2027-01-01  
> 分类依据与来源：[../TAXONOMY.md](../TAXONOMY.md)  
> 边界：本目录独立于 `_shared/` 与 6 个 v1 工作区；不改共享校验器、种子目录、v1 `bank/points/` 或 `points/` 参考。

## 1. 这是什么

- 仓库 v1 种子题库的职业教育部分固定为 6 星系 / 25 点 / 75 题。本轮按[牛客网](https://www.nowcoder.com/)公开题库分类与题型结构，补充 8 个职业大类、48 个扩展知识点、每点 4 题，共 **192 道扩展题**。
- 职业教育方向合计：**8 类 / 73 点 / 267 题**（v1 25 点 75 题 + 扩展 48 点 192 题）。
- 扩展点以 `ext-` 开头，不在种子内容 v3 的 128 点内；扩展包不进入 `_shared/tools/validate-bank.mjs` 的 v1 校验，也不影响 28 个工作区的汇总。是否并入 App 内容 v4/后续版本由 1.9.5 汇总对话决定。

## 2. 分类概览

| 分类 | ID | 扩展点 | 题数 | 对应 v1 星系 |
|---|---|---:|---:|---|
| 信息技术（软件开发与数据应用） | `ext-it` | 6 | 24 | `voc-it` |
| 电子电气与自动化 | `ext-elec` | 6 | 24 | `voc-electrical` |
| 机械制造与智能制造 | `ext-mech` | 6 | 24 | `voc-mechanical` |
| 财经商贸与数字商务 | `ext-biz` | 6 | 24 | `voc-business` |
| 健康护理与照护 | `ext-health` | 6 | 24 | `voc-health` |
| 旅游服务 | `ext-tourism` | 6 | 24 | `voc-tourism` |
| 数字媒体与设计 | `ext-digital` | 6 | 24 | 新增 |
| 公共基础与职业素养 | `ext-career` | 6 | 24 | 新增 |

## 3. 文件结构

```text
extension/
  README.md                          # 本文件
  taxonomy.json                      # 分类与 48 个扩展点定义（机器可读）
  points/<pointId>.md                # 48 个扩展点范围卡片（只读参考，由 build-point-cards.mjs 生成）
  tools/build-point-cards.mjs        # 由 taxonomy.json 生成范围卡片
  tools/validate-extension.mjs       # 扩展包结构校验与汇总生成
  bank/points/<pointId>.json         # 写手产出：每点 4 题
  bank/<categoryId>.json             # 校验器生成的分类汇总（8 个）
  bank/vocational-extension.json     # 校验器生成的全量扩展汇总
  reports/VALIDATION.md              # 结构校验报告
  reports/verification/<pointId>.md  # 独立验证记录（每点一份）
  reports/SUMMARY.md                 # 交接总结
```

## 4. 题目文件格式

顶层对象：

```json
{
  "schemaVersion": 1,
  "bankVersion": "v1-ext",
  "stageId": "vocational",
  "categoryId": "ext-it",
  "categoryTitle": "信息技术（软件开发与数据应用）",
  "pointId": "ext-it-computer-hardware",
  "topic": "计算机硬件与存储基础",
  "generatedAt": "2027-01-01",
  "questions": [ ... ]
}
```

题目对象与 v1 相同：`id`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`、`tags`、`source`。  
`id` 规则：`qb-v1-<pointId>-NN`（NN 两位，从 01 起；扩展 pointId 自带 `ext-` 前缀，全局不冲突）。

每点 4 题：

| 后缀 | kind | difficulty | 说明 |
|---|---|---|---|
| `01` | `single` | `basic` | 基础单选 |
| `02` | `single` | `standard` | 标准单选 |
| `03` | `short` | `standard` | 标准简答（`reference` 含“参考答案：”和“评分要点：”） |
| `04` | `multi` | `standard` | 标准多选（题干明确“（多选）”，4 选项，2–3 个正确项） |

允许追加 `05` 及以后题目（同样接受独立验证与结构校验）。扩展包不要求 `challenge` 题。

## 5. 校验与汇总

```powershell
# 在 vocational 目录或任意目录运行
node extension/tools/validate-extension.mjs --write-report --write-cluster
```

- 校验内容：分类/知识点覆盖、顶层字段、ID、基线 01–04、选项/答案、简答 reference、解析前缀、禁用表述、外部链接/图片、单选答案分布、多选组合分布等；
- 无 error 时生成 `bank/<categoryId>.json` 与 `bank/vocational-extension.json`；
- 校验器只查结构与规则；答案正确性、歧义、解析一致性与知识范围必须由独立验证者复核。

## 6. 质量流程

与 v1 相同：写手按范围卡片出题并自检 → 独立验证者先自行解题再对照答案/解析 → 问题交回原写手修复并复核 → 结构校验 0 error → 生成报告与汇总。  
所有扩展题原创，参考范围卡片编写；不复制牛客或外部题库原题，题目中不出现外部链接、平台名、品牌或个人隐私。

## 7. 相关文档

- 分类与来源：[../TAXONOMY.md](../TAXONOMY.md)
- 共享规范（只读参考）：[../../_shared/02-QUESTION-SPEC.md](../../_shared/02-QUESTION-SPEC.md)、[../../_shared/03-QUALITY-AND-VALIDATION.md](../../_shared/03-QUALITY-AND-VALIDATION.md)
- v1 工作区：`../voc-it/`、`../voc-electrical/`、`../voc-mechanical/`、`../voc-business/`、`../voc-health/`、`../voc-tourism/`
