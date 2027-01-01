# 验证记录 · 分组聚合与窗口函数（v2-data-sql-03）

- 验证者：VE-data（独立验证，未参与本方向写作）
- 日期：2027-01-01
- 课程：SQL与数据仓库（data-sql）· 第 3 章
- 结论：通过（0 硬伤；1 条可选建议）
- 核验基线：`v2/bank/points/data-sql/v2-data-sql-03.json`（SHA256 前 12 位 `14973916218D`）；本次未修改 bank。
- 验证方式：先仅依据题干/选项独立作答并写入验证草稿，再对照 `answer`/`reference`/`explanation`；SQL 语义用 Python 3.13.4 内置 sqlite3 建表实测（SQLite 不支持 `DATE '...'` 字面量，涉及日期处用等价 ISO 日期字符串验证核心语义；`DATE '...'`、`FETCH FIRST` 等按标准 SQL 写法核验），计算独立核算。

## 独立求解摘要

（仅阅读题干与选项；独立答案与关键步骤先落盘，再查看答案字段对照）

- `qb-v2-data-sql-03-01`：B。对分组后的聚合结果筛选用 HAVING；WHERE 在分组前筛行；ORDER BY 排序；GROUP BY 只分组。
- `qb-v2-data-sql-03-02`：A。A 部门 3 行（100、200、NULL），`COUNT(*)` 计 3 行；`AVG(amount)` 忽略 NULL，仅对 100、200 求平均得 150。B 把 NULL 当 0 得 (100+200+0)/3=100；C/D 的 cnt=2 是 `COUNT(amount)` 的口径。
- `qb-v2-data-sql-03-03`：(1) `GROUP BY category`，`COUNT(*)`（统计明细行数；若同一订单同品类可多行，订单数宜 `COUNT(DISTINCT order_id)`）与 `SUM(amount)`；(2) 用 `HAVING`，因 WHERE 在分组前且不能直接筛 `SUM(amount)`；可写 `HAVING SUM(amount) > 10000`；(3) `ROW_NUMBER() OVER (PARTITION BY category ORDER BY amount DESC)`（需并列都保留可用 RANK/DENSE_RANK），在子查询/CTE 中计算后外层 `WHERE rn <= 2`；窗口函数不能直接写在同一层 WHERE（WHERE 逻辑执行在窗口计算之前）；(4) 300、200、200、100：`ROW_NUMBER` 为 1、2、3、4；`RANK` 为 1、2、2、4；累计 `SUM(amount) OVER (PARTITION BY category ORDER BY amount DESC ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW)`；(5) 窗口函数保留明细行、不减少行数；GROUP BY 每组折叠为一行，结果行数等于分组数。
- `qb-v2-data-sql-03-04`：BC。A 错（HAVING 在分组后，不能替代 WHERE 过滤明细）；B 对（`COUNT(*)` 含 NULL 行、`COUNT(列)` 不计 NULL）；C 对（按部门分区、薪资降序生成连续序号）；D 错（窗口函数不合并行）。

## 对照结果

- `qb-v2-data-sql-03-01`：通过。`answer=["B"]`；解析对各子句职责区分准确。
- `qb-v2-data-sql-03-02`：通过。`answer=["A"]`；SQLite 实测 A 部门 `COUNT(*)=3`、`AVG(amount)=150.0`，B 部门 2 行/150、C 部门 1 行/90；解析中 B 的 100 与 C/D 的 cnt=2 的错因均准确。
- `qb-v2-data-sql-03-03`：通过。`reference` 覆盖 (1)—(5)；SQLite 窗口函数实测 `ROW_NUMBER` 为 1、2、3、4，`RANK` 为 1、2、2、4，累计和为 300、500、700、800；HAVING 与窗口过滤语义与参考一致；评分 1+2+2+2+1=8 分，可操作。第(1)问“订单数”口径见可选建议，不阻塞。
- `qb-v2-data-sql-03-04`：通过。`answer=["B","C"]`；SQLite 实测 `COUNT(*)`/`COUNT(amount)` 分别为 3/2（A 部门）；`ROW_NUMBER()` 保留全部行；A、D 确实错误；解析与答案一致。
- 答案键与目标：01 B、02 A、04 BC，符合第 3 章目标；单选唯一、多选无漏选。
- 解析与答案一致性：各解析结论与 `answer`、SQLite 实测及 `reference` 一致。

### 范围、难度与合规

- 章节范围：HAVING、COUNT/AVG 的 NULL 语义、窗口函数分区/排序/帧、ROW_NUMBER 与 RANK 差异均属本章核心；数据表简洁。
- 难度/题型：01 basic 子句回忆；02 standard 聚合与 NULL 语义；03 standard 五问分组+窗口；04 standard 多选辨析，符合基线。
- 格式/合规：ID、字段、4 选项、简答空 options/answer、解析前缀、`source="原创"` 均合规；无外链、图片、品牌、隐私、占位、代码围栏与禁用选项。
- 方向校验：`node v2/tools/validate-v2.mjs --direction=data` → **PASS，0 error / 0 warning**（2027-01-01 运行；修复后重跑仍 PASS；18/18 章、72 题；single 36 / multi 18 / short 18；basic 18 / standard 54；单选 A9/B9/C9/D9）。

## 硬伤与修订建议

无硬伤。

## 可选建议（非硬伤）

- 03-03 第(1)问“订单数”：题干表名为订单明细表 `order_items`，参考答案用 `COUNT(*)` 统计“订单数（行数）”。若同一订单在同一品类可能有多条明细，`COUNT(*)` 统计的是明细行数，订单数应使用 `COUNT(DISTINCT order_id)`；建议在题干明确“每行即一笔订单/同一订单同品类仅一行”，或在参考答案与评分要点中同时注明 `COUNT(*)` 与 `COUNT(DISTINCT order_id)` 两种口径（按业务定义）。当前评分要点“答出 GROUP BY category 与 COUNT、SUM”已能包容两种写法，故不作硬伤。

## 修复与复核

- 无需修复；本次验证未改动 `v2/bank` 及 `v2` 其他目录。
- 可选建议 1 条（03-03 第(1)问订单数口径）不阻塞通过，留待后续统一口径或题干澄清时处理。
- 复核结论：通过（核验基线 `14973916218D`；窗口与聚合语义已用 SQLite 实测复核）。

