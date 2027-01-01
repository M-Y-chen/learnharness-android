# 验证记录 · 多表连接与子查询（v2-data-sql-04）

- 验证者：VE-data（独立验证，未参与本方向写作）
- 日期：2027-01-01
- 课程：SQL与数据仓库（data-sql）· 第 4 章
- 结论：通过（0 硬伤；0 条可选建议）
- 核验基线：`v2/bank/points/data-sql/v2-data-sql-04.json`（SHA256 前 12 位 `99D22D176B1A`）；本次未修改 bank。
- 验证方式：先仅依据题干/选项独立作答并写入验证草稿，再对照 `answer`/`reference`/`explanation`；SQL 语义用 Python 3.13.4 内置 sqlite3 建表实测（SQLite 不支持 `DATE '...'` 字面量，涉及日期处用等价 ISO 日期字符串验证核心语义；`DATE '...'`、`FETCH FIRST` 等按标准 SQL 写法核验），计算独立核算。

## 独立求解摘要

（仅阅读题干与选项；独立答案与关键步骤先落盘，再查看答案字段对照）

- `qb-v2-data-sql-04-01`：D。LEFT JOIN 左表行在右表无匹配时，右表列补 NULL；0、空串、列默认值均不是外连接补位值。
- `qb-v2-data-sql-04-02`：C。以 customers 为左表：C01 匹配 2 单→2 行；C02、C03 各 1 行；C04 无单→1 行（右表 NULL）；合计 5 行。C05 的订单属于右表孤立记录，不出现。A=3（按有单客户数）、B=4（客户数）、D=6（含孤立订单的全外连接）均错。
- `qb-v2-data-sql-04-03`：(1) `LEFT JOIN`，计数用 `COUNT(o.order_id)`（或右表非空列），未匹配客户计 0；`COUNT(*)` 会误计为 1；(2) `NOT IN`：`WHERE customer_id NOT IN (SELECT customer_id FROM orders WHERE 3 月日期范围 AND customer_id IS NOT NULL)`；`NOT EXISTS`：`WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.customer_id AND 3 月日期范围)`；(3) 相关子查询：`WHERE o.amount > (SELECT AVG(o2.amount) FROM orders o2 WHERE o2.customer_id = o.customer_id)`；(4) 不会显示；以 customers 为左表只保留客户并匹配订单，孤立订单无对应左表行；需以 orders 为左表或 FULL JOIN/RIGHT JOIN 才能保留；(5) 子查询结果含 NULL 时，`NOT IN` 比较产生 UNKNOWN，可能查不到任何行；可在子查询中过滤 `IS NOT NULL`，或改用 `NOT EXISTS`。
- `qb-v2-data-sql-04-04`：BCD。A 错（缺少连接条件的 INNER JOIN 会产生笛卡尔积，行数不等于左表）；B 对（LEFT JOIN 保留左表全部行，右表无匹配补 NULL）；C 对（相关子查询引用外层列，通常逐外层行求值）；D 对（EXISTS 只判断是否返回行，不关心 SELECT 列表）。

## 对照结果

- `qb-v2-data-sql-04-01`：通过。`answer=["D"]`；解析对 0、空串、默认值不能表示“无匹配”的说明准确。
- `qb-v2-data-sql-04-02`：通过。`answer=["C"]`；SQLite 实测 LEFT JOIN 返回 5 行；解析逐客户说明 C01 两单、C04 无单占一行、C05 不出现，A/B/D 的错因均成立。
- `qb-v2-data-sql-04-03`：通过。`reference` 覆盖 (1)—(5)；SQLite 实测按客户订单数为 C01 2、C02 1、C03 1、C04 0；`NOT IN` 与 `NOT EXISTS` 均能返回 3 月无订单客户（测试数据为 C03、C04），相关子查询能筛出高于该客户均值的订单，NOT IN 子查询含 NULL 时返回空集；评分 2+3+1+1+1=8 分，可操作。
- `qb-v2-data-sql-04-04`：通过。`answer=["B","C","D"]`；题干含“（多选）”，恰 4 项、3 个正确项；A 的笛卡尔积说法已由解析明确否定；解析与答案一致。
- 答案键与目标：01 D、02 C、04 BCD，符合第 4 章目标；单选唯一、多选无漏选。
- 解析与答案一致性：各解析结论与 `answer`、标准 SQL 语义及 SQLite 实测一致。

### 范围、难度与合规

- 章节范围：LEFT JOIN、COUNT 非空列、NOT IN/NOT EXISTS、相关子查询、NULL 陷阱均属本章核心；客户/订单情境合理。
- 难度/题型：01 basic 外连接语义；02 standard 左连接行数核算；03 standard 五问连接与子查询；04 standard 多选辨析，符合基线。
- 格式/合规：ID、字段、4 选项、简答空 options/answer、解析前缀、`source="原创"` 均合规；无外链、图片、品牌、隐私、占位、代码围栏与禁用选项。
- 方向校验：`node v2/tools/validate-v2.mjs --direction=data` → **PASS，0 error / 0 warning**（2027-01-01 运行；修复后重跑仍 PASS；18/18 章、72 题；single 36 / multi 18 / short 18；basic 18 / standard 54；单选 A9/B9/C9/D9）。

## 硬伤与修订建议

无硬伤。

## 可选建议（非硬伤）

无。

## 修复与复核

- 无需修复；本次验证未改动 `v2/bank` 及 `v2` 其他目录。
- 复核结论：通过（核验基线 `99D22D176B1A`；连接/反连接语义已用 SQLite 实测复核）。

