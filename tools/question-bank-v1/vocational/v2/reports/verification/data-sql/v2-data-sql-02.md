# 验证记录 · SQL查询与条件过滤（v2-data-sql-02）

- 验证者：VE-data（独立验证，未参与本方向写作）
- 日期：2027-01-01
- 课程：SQL与数据仓库（data-sql）· 第 2 章
- 结论：通过（0 硬伤；0 条可选建议）
- 核验基线：`v2/bank/points/data-sql/v2-data-sql-02.json`（SHA256 前 12 位 `E8A3A9DBEC79`）；本次未修改 bank。
- 验证方式：先仅依据题干/选项独立作答并写入验证草稿，再对照 `answer`/`reference`/`explanation`；SQL 语义用 Python 3.13.4 内置 sqlite3 建表实测（SQLite 不支持 `DATE '...'` 字面量，涉及日期处用等价 ISO 日期字符串验证核心语义；`DATE '...'`、`FETCH FIRST` 等按标准 SQL 写法核验），计算独立核算。

## 独立求解摘要

（仅阅读题干与选项；独立答案与关键步骤先落盘，再查看答案字段对照）

- `qb-v2-data-sql-02-01`：C。`amount >= 100 AND amount < 200`；A 的 `> 100` 漏掉 100；B 用 OR 放宽范围并含 200 以上；D 的 `BETWEEN` 两端都含，会多出 200。
- `qb-v2-data-sql-02-02`：D。101（已支付、120）满足；102 金额 40 不满足；103 已取消；104（200）满足；105 的 status 为 NULL，`NULL <> '已取消'` 为 UNKNOWN，被 WHERE 排除；106（60）满足。按金额降序为 104、101、106，共 3 行。
- `qb-v2-data-sql-02-03`：(1) `WHERE order_date >= DATE '2026-03-01' AND order_date < DATE '2026-04-01' AND channel = '线上' AND amount >= 100`（半开区间完整覆盖 3 月）；(2) `coupon_code IS NOT NULL`（若业务以空串表示未用券，再结合 `<> ''`）；(3) `= NULL` 的结果是 UNKNOWN 不为真，应写 `coupon_code IS NULL`；(4) `LIKE '东%'`；`_` 是单字符通配符，匹配字面下划线需转义，如 `LIKE '%!_%' ESCAPE '!'`；(5) `ORDER BY amount DESC FETCH FIRST 3 ROWS ONLY`（标准 SQL；并列时可考虑 `WITH TIES` 或按业务处理）。
- `qb-v2-data-sql-02-04`：ACD。A 对（WHERE 先于 ORDER BY 筛行）；B 错（AND 优先级高于 OR，`a=1 OR b=2 AND c=3` 等价于 `a=1 OR (b=2 AND c=3)`）；C 对（DISTINCT 去重）；D 对（先按 amount 降序，金额相同再按 order_date 升序）。

## 对照结果

- `qb-v2-data-sql-02-01`：通过。`answer=["C"]`；解析对 A（漏 100）、B（OR 放宽范围）、D（BETWEEN 含两端）的错因准确，与标准 SQL 语义一致。
- `qb-v2-data-sql-02-02`：通过。`answer=["D"]`；SQLite 实测同一数据得到 `[104, 101, 106]`；解析逐行说明 102 金额不足、103 已取消、105 因 NULL 比较为 UNKNOWN 被排除，A/B/C 的错因也成立（C 为升序）。
- `qb-v2-data-sql-02-03`：通过。`reference` 覆盖 (1)—(5)；SQLite 实测半开日期范围、`IS NOT NULL`、`= NULL` 返回 0 行而 `IS NULL` 可匹配、以及 AND/OR 优先级均符合参考；LIKE 通配符与 ESCAPE、`FETCH FIRST 3 ROWS ONLY` 为标准 SQL 写法；评分 2+1+2+2+1=8 分，可操作。
- `qb-v2-data-sql-02-04`：通过。`answer=["A","C","D"]`；SQLite 对 `order_id=101 OR order_id=102 AND amount=40` 的计数验证了 AND 优先于 OR；题干含“（多选）”，恰 4 项、3 个正确项；B 为错误项；解析与答案一致。
- 答案键与目标：01 C、02 D、04 ACD，符合第 2 章目标；单选唯一、多选无漏选。
- 解析与答案一致性：各解析结论与 `answer`、标准 SQL 语义及实测一致。

### 范围、难度与合规

- 章节范围：比较/逻辑运算、NULL 三值逻辑、日期范围、LIKE、DISTINCT、ORDER BY、标准取行均为“SQL查询与条件过滤”核心内容；订单/门店情境合理。
- 难度/题型：01 basic 条件表达式辨识；02 standard NULL 与多条件筛选；03 standard 五问查询条件；04 standard 多选语义辨析，符合基线。
- 格式/合规：ID、字段、4 选项、简答空 options/answer、解析前缀、`source="原创"` 均合规；无外链、图片、品牌、隐私、占位、代码围栏与禁用选项。
- 方向校验：`node v2/tools/validate-v2.mjs --direction=data` → **PASS，0 error / 0 warning**（2027-01-01 运行；修复后重跑仍 PASS；18/18 章、72 题；single 36 / multi 18 / short 18；basic 18 / standard 54；单选 A9/B9/C9/D9）。

## 硬伤与修订建议

无硬伤。

## 可选建议（非硬伤）

无。

## 修复与复核

- 无需修复；本次验证未改动 `v2/bank` 及 `v2` 其他目录。
- 复核结论：通过（核验基线 `E8A3A9DBEC79`；核心 SQL 语义已用 SQLite 实测复核）。

