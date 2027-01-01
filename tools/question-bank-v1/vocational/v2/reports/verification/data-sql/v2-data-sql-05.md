# 验证记录 · 数据增删改与事务（v2-data-sql-05）

- 验证者：VE-data（独立验证，未参与本方向写作）
- 日期：2027-01-01
- 课程：SQL与数据仓库（data-sql）· 第 5 章
- 结论：通过（0 硬伤；0 条可选建议）
- 核验基线：`v2/bank/points/data-sql/v2-data-sql-05.json`（SHA256 前 12 位 `238A75791E60`）；本次未修改 bank。
- 验证方式：先仅依据题干/选项独立作答并写入验证草稿，再对照 `answer`/`reference`/`explanation`；SQL 语义用 Python 3.13.4 内置 sqlite3 建表实测（SQLite 不支持 `DATE '...'` 字面量，涉及日期处用等价 ISO 日期字符串验证核心语义；`DATE '...'`、`FETCH FIRST` 等按标准 SQL 写法核验），计算独立核算。

## 独立求解摘要

（仅阅读题干与选项；独立答案与关键步骤先落盘，再查看答案字段对照）

- `qb-v2-data-sql-05-01`：A。撤销未提交修改用 ROLLBACK；COMMIT 提交；GRANT 授权；CREATE 创建对象。
- `qb-v2-data-sql-05-02`：D。两条语句同属一个事务，事务具原子性，要么全部成功、要么全部撤销；②失败且未提交时，应回滚整个事务撤销①，排查后重做。A/C 拆事务会破坏一致性；B 误解“语句执行成功”与“事务提交”。
- `qb-v2-data-sql-05-03`：(1) `UPDATE orders SET status='已关闭', updated_at=DATE '2027-01-01' WHERE status='待支付' AND order_date < DATE '2026-01-01'`；(2) 执行前用相同 WHERE 做 SELECT 核对预估范围与行数，执行后比对返回的影响行数；事务中若明显偏多应立即 ROLLBACK，核对条件后重做；(3) 未提交→ROLLBACK；已提交→不能 ROLLBACK，需由管理员从备份恢复或利用日志/恢复机制做时间点恢复，并评估影响；(4) 原子性：事务操作要么全成要么全撤，不出现部分生效；持久性：一旦提交，修改持久保存，系统故障不应丢失；(5) COMMIT 使当前事务修改生效并持久化；ROLLBACK 撤销当前事务未提交修改、恢复到事务开始前状态。
- `qb-v2-data-sql-05-04`：AD。A 对（更新前同条件 SELECT 核对）；B 错（未提交修改可被 ROLLBACK）；C 错（已 COMMIT 不能再 ROLLBACK 恢复，需备份/日志恢复）；D 对（隔离级别与脏读、不可重复读、幻读等并发问题相关，应按业务选择）。

## 对照结果

- `qb-v2-data-sql-05-01`：通过。`answer=["A"]`；解析对 B/C/D 的用途说明准确。
- `qb-v2-data-sql-05-02`：通过。`answer=["D"]`；解析从原子性说明整体回滚撤销①，并逐项否定 A/B/C，与答案一致。
- `qb-v2-data-sql-05-03`：通过。`reference` 覆盖 (1)—(5)；SQLite 用构造数据实测同结构 UPDATE 可正确限定目标行（受影响 2 行），事务中 DELETE 后 ROLLBACK 可恢复、COMMIT 后不可再 ROLLBACK，验证了参考中的事务语义；评分 2+1+2+2+1=8 分，可操作。
- `qb-v2-data-sql-05-04`：通过。`answer=["A","D"]`；题干含“（多选）”，恰 4 项、2 个正确项；B（语句成功即永久生效）、C（COMMIT 后仍可 ROLLBACK 恢复）均确实错误；解析与答案一致。
- 答案键与目标：01 A、02 D、04 AD，符合第 5 章目标；单选唯一、多选无漏选。
- 解析与答案一致性：各解析结论与 `answer`、事务语义及实测一致。

### 范围、难度与合规

- 章节范围：UPDATE/DELETE 安全操作、事务 ACID 中的原子性/持久性/隔离性、COMMIT/ROLLBACK 均属本章核心；情境为订单维护，审慎且贴合岗位。
- 难度/题型：01 basic 事务语句回忆；02 standard 原子性情境判断；03 standard 五问增删改与事务；04 standard 多选辨析，符合基线。
- 格式/合规：ID、字段、4 选项、简答空 options/answer、解析前缀、`source="原创"` 均合规；无外链、图片、品牌、隐私、占位、代码围栏与禁用选项；未出现具体数据库厂商语法依赖。
- 方向校验：`node v2/tools/validate-v2.mjs --direction=data` → **PASS，0 error / 0 warning**（2027-01-01 运行；修复后重跑仍 PASS；18/18 章、72 题；single 36 / multi 18 / short 18；basic 18 / standard 54；单选 A9/B9/C9/D9）。

## 硬伤与修订建议

无硬伤。

## 可选建议（非硬伤）

无。

## 修复与复核

- 无需修复；本次验证未改动 `v2/bank` 及 `v2` 其他目录。
- 复核结论：通过（核验基线 `238A75791E60`；更新与事务回滚/提交语义已用 SQLite 实测复核）。

