# 验证记录 · SQL查询与条件筛选（v2-soft-db-02）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：数据库应用（soft-db）· 第 2 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；用 SQLite 构造样本数据实测）

- `qb-v2-soft-db-02-01`：C。`SELECT DISTINCT` 去重；`UNIQUE` 是约束/索引关键字而非 SELECT 去重关键字，`ALL` 保留重复，`ORDER` 用于排序。
- `qb-v2-soft-db-02-02`：D。`city IN ('上海','杭州') AND phone IS NOT NULL`。SQLite 实测（上海/NULL、上海/有号、杭州/NULL、杭州/有号、北京/有号）仅返回上海有号、杭州有号两条。A 错（`phone != NULL` 结果 UNKNOWN，筛不出任何行）；B 错（`AND` 优先于 `OR`，等价于 `city='上海' OR (city='杭州' AND phone IS NOT NULL)`，会纳入上海手机号为空的记录）；C 错（`OR` 会纳入非上海/杭州但手机号非空的记录，且纳入空手机号记录）。
- `qb-v2-soft-db-02-03`：（1）`SELECT title, price FROM books WHERE category = '计算机' AND price BETWEEN 50 AND 100;`（或 `price >= 50 AND price <= 100`）。（2）`SELECT book_id, title FROM books WHERE title LIKE '数据%';`（3）`SELECT book_id, title FROM books WHERE stock IS NULL;`（4）`SELECT DISTINCT category FROM books;`
- `qb-v2-soft-db-02-04`：ACD。A 对（`BETWEEN` 含端点；实测 price=10、20 均返回）；B 错（`LIKE '张%'` 只匹配以“张”开头，不匹配以“张”结尾；实测“张三、张五、张六”命中，无结尾匹配）；C 对（SQLite 实测 `IN` 与两个 `=` 用 `OR` 连接结果相同）；D 对（判空须用 `IS NULL`，`= NULL` 结果为 UNKNOWN，筛不出空值）。

## 对照结果
- `qb-v2-soft-db-02-01`：通过。`answer=["C"]`；`SELECT DISTINCT` 去重，A 的 `UNIQUE` 为约束关键字、B 的 `ALL` 保留重复、D 的 `ORDER` 用于排序；解析准确。
- `qb-v2-soft-db-02-02`：通过。`answer=["D"]`；SQLite 实测：D 仅返回上海/有号、杭州/有号 2 行；A（`!= NULL`）返回 0 行；B 因 `AND` 优先于 `OR` 额外纳入上海空手机号行；C 纳入北京等非目标城市及空号行。解析对三种干扰项错因说明与实测一致。
- `qb-v2-soft-db-02-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，4 问 SQL 完整正确：`BETWEEN 50 AND 100`（等价 `>=`/`<=`）、`LIKE '数据%'`、`IS NULL`、`DISTINCT category`；字段与别名、大小写/分号宽容说明合理，评分 2+2+1+1=6 分可操作。
- `qb-v2-soft-db-02-04`：通过。`answer=["A","C","D"]`；SQLite 实测 `BETWEEN 10 AND 20` 含端点、`LIKE '张%'` 不匹配以“张”结尾、`IN` 与 `OR` 等价、`= NULL` 筛不出空值；B 错误描述“以张结尾”成立，解析准确；题干含“（多选）”，正确项 3 个。
- 格式与合规：答案位置 C/D、多选 ACD 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
