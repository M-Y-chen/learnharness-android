# 验证记录 · 数据增删改与事务（v2-soft-db-05）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：数据库应用（soft-db）· 第 5 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；用 SQLite 实测事务回滚）

- `qb-v2-soft-db-05-01`：A。修改已有数据用 `UPDATE`；`INSERT` 插入、`DELETE` 删除、`CREATE` 创建对象，均不符合。
- `qb-v2-soft-db-05-02`：D。事务具有原子性，故障回滚撤销事务内已执行的全部修改：A 回到 500，B 保持 300。SQLite 实测第一条 UPDATE 后 `ROLLBACK`，两账户仍为 500 与 300。A（只撤 B 侧）、B（只生效 B 侧）、C（两侧都扣/加）均违背原子性。
- `qb-v2-soft-db-05-03`：（1）`UPDATE inventory SET stock = stock + 10 WHERE product_id = 'P01';`（2）`DELETE FROM inventory WHERE stock = 0 AND status = '已下架';` 执行前先用相同条件的 `SELECT` 预览将删除的行（并可备份/开启事务）以降低误删风险。（3）`BEGIN;`（或 `START TRANSACTION;`）→ `UPDATE inventory SET stock = stock - 5 WHERE product_id = 'A';` → `UPDATE inventory SET stock = stock + 5 WHERE product_id = 'B';` → 成功则 `COMMIT;`，失败/异常则 `ROLLBACK;`。（4）漏写 `WHERE` 会更新表中所有行的库存，造成全表数据被错误修改；应先用 `SELECT` 核对条件、确认 `WHERE` 完整，必要时在事务中执行并备份。
- `qb-v2-soft-db-05-04`：AD。A 对（原子性：同事务修改要么全生效、要么回滚时全撤销）；B 错（事务未提交前修改可被 `ROLLBACK` 撤销）；C 错（`INSERT INTO 表名(列1, 列2) VALUES (值1, 值2)` 可只插入部分列，题述"不能指定列名只插入部分列"错误）；D 对（先 `SELECT` 预览受影响行再 `DELETE`/`UPDATE` 可降低误操作风险）。

## 对照结果
- `qb-v2-soft-db-05-01`：通过。`answer=["A"]`；修改已有数据用 `UPDATE`，INSERT/DELETE/CREATE 分别用于插入/删除/创建对象；解析准确。
- `qb-v2-soft-db-05-02`：通过。`answer=["D"]`；SQLite 实测第一条 `UPDATE` 后 `ROLLBACK`，两账户恢复为 500 与 300；解析准确说明原子性与 A/B/C 错因。
- `qb-v2-soft-db-05-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，覆盖 4 问：`UPDATE inventory SET stock = stock + 10 WHERE product_id = 'P01';`、`DELETE ... WHERE stock = 0 AND status = '已下架';` 及先 `SELECT` 核对、`START TRANSACTION`/`BEGIN` + 两步 `UPDATE` + `COMMIT`/`ROLLBACK`、漏写 `WHERE` 会改全表与防范措施；评分 1+2+2+1=6 分可操作。
- `qb-v2-soft-db-05-04`：通过。`answer=["A","D"]`；A 对（原子性）、D 对（先查后改降低误操作）；B 错（未提交修改可回滚）、C 错（`INSERT` 可指定列名只插部分列）；解析准确；题干含“（多选）”，正确项 2 个。
- 格式与合规：答案位置 A/D、多选 AD 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
