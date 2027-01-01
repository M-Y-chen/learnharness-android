# SQL数据操作与事务基础

> 扩展题库只读参考 · 信息技术（软件开发与数据应用）（`ext-it`）· `ext-it-sql-dml`。写题/验证时只围绕本知识点；不要修改本文件。

- **学段 / 方向**：职业教育 / 信息技术（软件开发与数据应用）
- **知识点 ID**：`ext-it-sql-dml`（扩展点，不在种子内容 v3 的 128 点内）
- **关联 v1 种子点**：`voc-it-database-query`
- **默认题量**：4 题（`01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard）

## 考查范围

在会使用 SELECT 查询基础上，聚焦数据修改与数据完整性：INSERT INTO 插入、UPDATE ... SET ... WHERE 更新、DELETE FROM ... WHERE 删除；漏写 WHERE 的后果；主键、外键、唯一、非空约束的作用；事务概念与 ACID 特性；COMMIT 与 ROLLBACK；修改前先查询确认的安全习惯。

## 核心要点（出题与评分依据）

- UPDATE 与 DELETE 必须用 WHERE 限定范围
- 主键唯一且非空，外键维护表间引用完整性
- 事务具有原子性、一致性、隔离性、持久性
- ROLLBACK 可撤销未提交的事务修改
- DELETE 删除行，DROP 删除表结构

## 不考查 / 注意

不考索引优化、复杂多表 JOIN、存储过程、不同数据库产品的语法差异。

## 出题提示

- 写手结果写入 `extension/bank/points/ext-it-sql-dml.json`；验证记录写入 `extension/reports/verification/ext-it-sql-dml.md`。
- 题目原创或充分改写；先独立求解、自检，再交给独立验证者复核；不要改参考文件、共享规范或其他知识点文件。
- 知识点范围与数值口径以本卡片为准；若发现卡片内容有误，不要自行修改，向负责人在回报中说明。
