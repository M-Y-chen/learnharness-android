# 验证记录 · 聚合、分组与排序（v2-soft-db-03）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：数据库应用（soft-db）· 第 3 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；用 SQLite 实测）

- `qb-v2-soft-db-03-01`：B。统计记录条数用 `COUNT()`；`SUM()` 求和、`AVG()` 求平均、`MAX()` 求最大值，均不能直接返回行数。
- `qb-v2-soft-db-03-02`：A。按部门分组：技术部 `100 + 200 = 300`，市场部 `150 + 50 + 300 = 500`，共 2 行。SQLite 实测输出市场部 500、技术部 300（顺序未指定，题目只问两行数值，不涉及顺序）。B、C、D 数值/行数均错。
- `qb-v2-soft-db-03-03`：（1）`SELECT course, AVG(score) AS avg_score FROM scores GROUP BY course ORDER BY avg_score DESC;`（或 `ORDER BY AVG(score) DESC`；`AVG` 自动忽略 NULL）。（2）`SELECT course, COUNT(*) AS cnt FROM scores GROUP BY course HAVING COUNT(*) >= 3;`（每生每课至多一条，`COUNT(*)` 即选课人数，缺考记录也计入选课人数；SQLite 实测返回 Python 3 人）。（3）`COUNT(score)` 忽略 `score` 为 NULL 的行，`COUNT(*)` 统计所有行；实测含 1 条 NULL 的 5 行数据得 `COUNT(score)=4`、`COUNT(*)=5`。（4）用 `HAVING`；`WHERE` 在分组前过滤原始行，不能直接使用聚合函数（SQLite 实测 `WHERE COUNT(*) > 1` 报错），`HAVING` 在分组后对组结果筛选。
- `qb-v2-soft-db-03-04`：BC。A 错（`WHERE` 不能筛聚合结果，须用 `HAVING`）；B 对（标准 SQL/`ONLY_FULL_GROUP_BY` 下 SELECT 的非聚合列须出现在 GROUP BY 中）；C 对（`ORDER BY` 默认升序、`DESC` 降序，通常位于 `GROUP BY`、`HAVING` 之后）；D 错（说反了：`COUNT(*)` 统计所有行，`COUNT(列名)` 忽略 NULL；实测 3 行含 1 个 NULL 得 `COUNT(*)=3`、`COUNT(score)=2`）。

## 对照结果
- `qb-v2-soft-db-03-01`：通过。`answer=["B"]`；统计记录条数用 `COUNT()`，SUM/AVG/MAX 均不返回条数；解析准确。
- `qb-v2-soft-db-03-02`：通过。`answer=["A"]`；SQLite 实测按部门汇总为技术部 300、市场部 500，共 2 行；解析对 B（5 行）、C（漏加）、D（合并为 1 行）错因说明成立。
- `qb-v2-soft-db-03-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，覆盖 4 问：`GROUP BY course` + `AVG(score)` + `ORDER BY ... DESC`；`GROUP BY course HAVING COUNT(*) >= 3`；`COUNT(*)` 与 `COUNT(score)` 对 NULL 的差异；用 `HAVING` 及分组前后筛选区别。SQLite 实测平均值排序、`HAVING COUNT(*)`、`COUNT(score)=4` 与 `COUNT(*)=5`、`WHERE COUNT(*)` 报错均与参考一致；评分 2+2+1+1=6 分可操作。
- `qb-v2-soft-db-03-04`：通过。`answer=["B","C"]`；B 对（非聚合列通常须在 `GROUP BY` 中）、C 对（默认升序、`DESC` 降序、通常位于 `GROUP BY`/`HAVING` 后）；A 错（`WHERE` 不能筛聚合，实测报错）、D 错（`COUNT(*)` 不忽略 NULL，`COUNT(列)` 才忽略）；解析准确；题干含“（多选）”，正确项 2 个。
- 格式与合规：答案位置 B/A、多选 BC 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
