# 验证记录 · 多表连接与子查询（v2-soft-db-04）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：数据库应用（soft-db）· 第 4 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；用 SQLite 实测）

- `qb-v2-soft-db-04-01`：D。只返回两表连接条件匹配上的记录用 `INNER JOIN`；`LEFT JOIN`/`RIGHT JOIN` 会保留一侧未匹配行，`FULL JOIN` 保留两侧未匹配行。
- `qb-v2-soft-db-04-02`：C。dept 3 行左连接 emp：技术部 2 名、市场部 1 名、行政部无匹配行（`e.emp_id` 为 NULL）；`COUNT(e.emp_id)` 忽略 NULL 得 0，故 3 行：技术部 2、市场部 1、行政部 0。SQLite 实测 `[('市场部',1),('技术部',2),('行政部',0)]`。B 错（`COUNT(列)` 不返回 NULL）；D 错（无匹配行不可能计为 1）；A 错（漏掉行政部，未体现 LEFT JOIN 保留左表全部行）。
- `qb-v2-soft-db-04-03`：（1）用 `LEFT JOIN`，以 students 为左表、`ON s.student_id = sc.student_id`，`WHERE s.class_name = '软件1班'`；SQLite 实测未选课的乙也返回，课程/成绩为 NULL。（2）`SELECT student_name FROM students WHERE student_id NOT IN (SELECT student_id FROM scores);`（成绩表 student_id 非空，`NOT IN` 安全；也可用 `NOT EXISTS`）。（3）`SELECT student_id, course, score FROM scores WHERE score > (SELECT AVG(score) FROM scores);`（先求全表平均分，再逐行比较；实测返回 90、100 两条）。（4）改为 `INNER JOIN` 后，未选课学生因无匹配记录被过滤掉，只返回有选课记录的学生（选多门课的学生占多行）。
- `qb-v2-soft-db-04-04`：BCD。A 错（`LEFT JOIN` 保留左表所有行，右表无匹配时以 NULL 填充）；B 对（`INNER JOIN` 仅匹配行，多对多连接可放大行数，实测 2 表 3+3 行得 3 行，一般可多于任一表）；C 对（标量子查询先算出单一平均值再与每行比较）；D 对（`EXISTS` 只判存在性，找到第一条匹配即可停止扫描，适合存在性判断）。

## 对照结果
- `qb-v2-soft-db-04-01`：通过。`answer=["D"]`；只返回匹配记录用 `INNER JOIN`，`LEFT/RIGHT/FULL JOIN` 分别保留左/右/双侧未匹配行；解析准确。
- `qb-v2-soft-db-04-02`：通过。`answer=["C"]`；SQLite 实测结果为技术部 2、市场部 1、行政部 0（3 行）；`COUNT(e.emp_id)` 忽略无匹配行产生的 NULL，B（NULL）与 D（1）错，A（漏行政部）对应内连接；解析准确。
- `qb-v2-soft-db-04-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，覆盖 4 问：`LEFT JOIN`（学生表为左表）+ `WHERE s.class_name = '软件1班'`、`NOT IN`（或 `NOT EXISTS`）子查询、`score > (SELECT AVG(score) FROM scores)`、改 `INNER JOIN` 后未选课学生被过滤；SQLite 实测未选课学生保留为 NULL、未选课学生姓名可查出、高于平均分筛选正确；评分 2+1+2+1=6 分可操作。
- `qb-v2-soft-db-04-04`：通过。`answer=["B","C","D"]`；B 对（内连接多对多可放大行数）、C 对（标量子查询先算平均值再逐行比较）、D 对（`EXISTS` 找到首条匹配即可停止，适合存在性判断）；A 错（`LEFT JOIN` 保留左表全部行）；解析准确；题干含“（多选）”，正确项 3 个。
- 格式与合规：答案位置 D/C、多选 BCD 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
