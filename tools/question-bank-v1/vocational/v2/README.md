# 职业教育专业章节题库 v2（企业笔试向）

> 版本：v2-professional-1.0 · 日期：2027-01-01  
> 定位：在 v1 种子题库（职教 6 星系 25 点 75 题）与 `extension/`（牛客参考 8 大类 48 点 192 题）之上，按“专业方向 → 专业课程 → 章节知识点”继续下钻，形成可用于企业笔试模拟的章节题库与模拟卷。

## 1. 规模

- **16 个专业方向**（15 个职教专业 + 通用职业能力）
- **48 门专业课程**（每方向 3 门）
- **288 个章节知识点**（每门课程 6 章）
- **1152 道章节题**：每章 4 题——`01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard
- **32 套企业笔试模拟卷**：16 个方向各 A/B 两套，每套 40 题、100 分、90 分钟（由已核验题目组装，见 `mock-papers/`）

与既有内容合计：v1 75 题 + extension 192 题 + v2 1152 题 = **1419 题**。

## 2. 分类总览

| 职业类别 | 专业方向（方向 ID） | 课程数 | 章节数 | 题目 |
|---|---|---:|---:|---:|
| 信息技术 | 软件技术 `soft`、计算机网络技术 `net`、大数据技术 `data` | 9 | 54 | 216 |
| 电子电气与自动化 | 电气自动化技术 `elec` | 3 | 18 | 72 |
| 机械制造与智能制造 | 机电一体化技术 `mech`、汽车检测与维修技术 `auto` | 6 | 36 | 144 |
| 财经商贸与数字商务 | 大数据与会计 `acct`、电子商务 `ecom`、现代物流管理 `log`、市场营销 `mkt` | 12 | 72 | 288 |
| 健康护理与照护 | 护理 `nurse`、智慧健康养老服务与管理 `elder` | 6 | 36 | 144 |
| 旅游服务 | 旅游管理 `tour`、酒店管理与数字化运营 `hotel` | 6 | 36 | 144 |
| 数字媒体与设计 | 数字媒体技术 `digi` | 3 | 18 | 72 |
| 公共基础与职业素养 | 通用职业能力 `career` | 3 | 18 | 72 |
| **合计** | **16 个方向** | **48** | **288** | **1152** |

完整课程与章节列表见 `TAXONOMY-V2.md`、`taxonomy.json`；每门课程的章节/答案目标见 `courses/<courseId>.md`；每章范围卡片见 `points/<pointId>.md`。

## 3. 文件结构

```text
v2/
  README.md                         # 本文件
  taxonomy.json                     # 16 方向 / 48 课程 / 288 章节定义
  TAXONOMY-V2.md                    # 分类总览（自动生成）
  courses/<courseId>.md             # 48 份课程大纲/答案目标（自动生成）
  points/<pointId>.md               # 288 份章节范围卡片（自动生成）
  tools/build-v2-docs.mjs           # 生成 courses/points/TAXONOMY-V2.md
  tools/validate-v2.mjs             # v2 结构校验/汇总生成（支持 --direction=<id>）
  bank/points/<courseId>/<pointId>.json  # 写手产出：每章 4 题（按课程分目录）
  bank/courses/<courseId>.json      # 校验器生成的课程汇总（48）
  bank/directions/<directionId>.json# 校验器生成的方向汇总（16）
  bank/vocational-v2.json           # 校验器生成的全量汇总
  mock-papers/<paperId>.json        # 32 套企业笔试模拟卷（A/B）
  mock-papers/INDEX.md              # 模拟卷索引（自动生成）
  reports/VALIDATION.md             # 结构校验报告
  reports/MOCK-VALIDATION.md        # 模拟卷组装校验报告
  reports/verification/<courseId>/<pointId>.md # 独立验证记录（288 份，按课程分目录）
  reports/SUMMARY.md                # v2 交接总结
```

## 4. 章节文件格式

顶层：

```json
{
  "schemaVersion": 1,
  "bankVersion": "v2",
  "stageId": "vocational",
  "directionId": "soft",
  "directionTitle": "软件技术",
  "courseId": "soft-prog",
  "courseTitle": "程序设计基础（Python）",
  "pointId": "v2-soft-prog-01",
  "topic": "变量、数据类型与输入输出",
  "chapterNo": 1,
  "generatedAt": "2027-01-01",
  "questions": [ ... ]
}
```

- `pointId` 规则：`v2-<courseId>-<两位章节号>`；`topic` 必须等于该章标题。
- 题目对象与 v1 相同：`id`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`、`tags`、`source`。
- 题目 `id` = `qb-<pointId>-NN`，即 `qb-v2-<courseId>-<章节>-NN`，如 `qb-v2-soft-prog-01-01`。
- 每章固定基线：`01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard；允许追加 `05+`。
- 每门课程 6 章的答案目标固定为（保证整库分布均衡）：

| 章 | 01 答案 | 02 答案 | 04 多选 |
|---:|---|---|---|
| 1 | A | B | AB |
| 2 | C | D | ACD |
| 3 | B | A | BC |
| 4 | D | C | BCD |
| 5 | A | D | AD |
| 6 | C | B | CD |

- `04` 题干必须明确“（多选）”；`03` 的 `reference` 以“参考答案：”开头并含“评分要点：”；单选/多选解析以“正确答案：X。”开头并解释主要干扰项。

## 5. 内容口径

- 题目原创或充分改写；不复制教材/网络/牛客原题；不出现外部链接、图片、真实品牌/平台、个人隐私、代码围栏、占位符、`§`。
- 难度定位企业笔试基础/标准：概念、原理、方法、典型岗位情境与简单应用；不出竞赛题、科研级理论、厂商专属细节和跨章综合大题。
- 编程/前端/SQL 题用行内代码表达，输入输出确定；计算题独立核算；制图类题目不依赖图片，用文字条件说明。
- 医疗护理、养老、电气、汽车、财税、法规、广告、AI 合规等按方向内容注意审慎表述；危险做法只能出现在被否定的干扰项中；不写具体药物剂量/处方/侵入性细节；税率、政策数字如涉及须在题干给出；不引具体法条编号、不考时政热点。
- `career` 通用职业能力方向覆盖言语理解、数量关系与资料分析、判断推理与职业素养；不使用图形图片、不考时政。

## 6. 校验与验证

```powershell
# 单方向自检（写手/验证者）：只检查该方向 3 课 18 章
node v2/tools/validate-v2.mjs --direction=soft

# 全量校验 + 生成报告/汇总
node v2/tools/validate-v2.mjs --write-report --write-cluster
```

- 写手先独立求解/验算、自检，再运行单方向校验到 0 error；
- 另派未参与该方向写作的独立验证者，先只读题干/选项独立作答并记录，再对照 `answer`/`reference`/`explanation`；验证记录写入 `reports/verification/<pointId>.md`；
- 负责人汇总硬伤，交回原写手修复，再由验证者复核；全量校验 0 error 后生成 `bank/courses`、`bank/directions`、`bank/vocational-v2.json` 与报告；
- 模拟卷在章节题全部核验后由脚本从已核验题目组装，不新增未核验题目；组装规则与结果见 `reports/MOCK-VALIDATION.md`。

## 7. 模拟卷结构（每套 40 题 / 100 分 / 90 分钟）

| 部分 | 题型 | 题数 | 每题分值 | 小计 |
|---|---|---:|---:|---:|
| 一、通用职业能力 | 单项选择（通用行测/职业素养） | 8 | 2 | 16 |
| 二、专业单项选择 | 单项选择 | 18 | 2 | 36 |
| 三、专业多项选择 | 多项选择 | 8 | 3 | 24 |
| 四、专业简答/案例 | 简答 | 6 | 4 | 24 |
| **合计** | — | **40** | — | **100** |

- 每个方向 A、B 两套，共 32 套；专业部分来自该方向 v2 题库，通用部分来自 v2 `career` 与 `extension` 的通用职业能力题；
- A 卷专业单选取各章 01（basic），B 卷专业单选取各章 02（standard）；每卷专业单选均覆盖 3 门课程 × 6 章 = 18 章；多选、简答 A/B 分题且各覆盖 6 章；
- 每套题在卷内不重复、A/B 专业题互不重复，答案与解析直接取自已核验题目；
- 模拟卷为组装产物，答案键与题目 ID 由 `tools/build-mock-papers.mjs` 自动校验。

## 8. 与既有内容的关系

- v1 6 个工作区（`voc-*`）保持仓库原契约与默认口径，不被 v2 修改；
- `extension/`（8 类 48 点 192 题）保持不变，作为通识/岗位基础层；
- `v2/` 为专业章节层，独立校验、独立汇总；总交接见 [../SUMMARY-V2.md](../SUMMARY-V2.md) 与 [../SUMMARY.md](../SUMMARY.md)。
