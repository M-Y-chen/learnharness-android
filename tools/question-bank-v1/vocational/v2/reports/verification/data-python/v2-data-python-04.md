# 验证记录 · Pandas分组聚合与透视（v2-data-python-04）

- 验证者：VE-data（独立验证，未参与本方向写作）
- 日期：2027-01-01
- 课程：Python数据分析（data-python）· 第 4 章
- 结论：通过（0 硬伤；0 条可选建议）
- 核验基线：`v2/bank/points/data-python/v2-data-python-04.json`（SHA256 前 12 位 `C95CEC39D351`）；本次未修改 bank。
- 验证方式：先仅依据题干/选项独立作答并写入验证草稿，再对照 `answer`/`reference`/`explanation`；Python 3.13.4、numpy 2.3.0、pandas 3.0.2、matplotlib 3.10.3 实测，计算独立核算。

## 独立求解摘要

（仅阅读题干与选项；独立答案与关键步骤先落盘，再查看答案字段对照）

- `qb-v2-data-python-04-01`：D。`df.groupby('city')['amount'].mean()`；A 分组键与聚合列写反；B 求合计而非均值；C 计数而非均值。
- `qb-v2-data-python-04-02`：C。南京合计 200、均值 100；苏州合计 300、均值 100；无锡合计 70、均值 70；按 total 降序索引 `['苏州','南京','无锡']`，`result.loc['南京','avg']=100.0`。A 的 70 是无锡均值；B 未按合计排序且 120 是南京首条记录；D 相当于按合计升序。
- `qb-v2-data-python-04-03`：(1) `df.groupby('city')['amount'].sum()` → 南京 20、苏州 30、无锡 7；(2) `agg()` 同时传 `sum`、`count`，如 `df.groupby('city')['amount'].agg(total='sum', orders='count')` → 南京 2 笔、苏州 3 笔、无锡 1 笔（金额均非空，`count` 等于行数）；(3) `pd.pivot_table(df, index='city', columns='category', values='amount', aggfunc='sum')` → 南京水果 12/蔬菜 8，苏州水果 15/蔬菜 15，无锡水果 7/蔬菜无记录（`fill_value=0` 时为 0，否则缺失）；(4) groupby 输出“长表”、索引为分组键，适合一维/多键汇总；pivot_table 输出“行×列”交叉表（宽表），适合两个分类维度交叉对比，默认对数值列求均值，可用 `aggfunc`、`fill_value`、`margins` 控制。
- `qb-v2-data-python-04-04`：BCD。A 错（按城市聚合后每组一行，长度等于分组数，不是原表行数）；B 对（`agg()` 可一次传多个函数）；C 对（`pivot_table` 默认均值、可用 `aggfunc` 指定）；D 对（按多列组合分组汇总）。

## 对照结果

- `qb-v2-data-python-04-01`：通过。`answer=["D"]`；解析对 A（分组键与列写反）、B（sum）、C（count）的错因准确。
- `qb-v2-data-python-04-02`：通过。`answer=["C"]`；pandas 实测分组结果 苏州 300/100、南京 200/100、无锡 70/70，排序后索引与 `loc['南京','avg']=100.0` 均与参考一致；A/B/D 均为确实错误项。
- `qb-v2-data-python-04-03`：通过。`reference` 覆盖 (1)—(4)；pandas 实测城市合计、订单笔数、交叉表与 `fill_value=0` 全部一致（无锡蔬菜无记录）；评分 2+2+2+2=8 分，可操作。
- `qb-v2-data-python-04-04`：通过。`answer=["B","C","D"]`；pandas 实测 `pivot_table` 默认 `mean`、多列 groupby 按组合汇总，C/D 正确；A 与 groupby 实际输出长度不符；解析与答案一致。
- 答案键与目标：01 D、02 C、04 BCD，符合第 4 章目标；单选唯一、多选 3 项无漏选。
- 解析与答案一致性：各解析与 `answer`、pandas 实测及 `reference` 数值一致。

### 范围、难度与合规

- 章节范围：groupby、agg、pivot_table、多列分组均为本章核心；三组数据用途明确，无超纲 API 或跨章拼盘。
- 难度/题型：01 basic 直接回忆；02 standard 聚合+排序+取值；03 standard 四问聚合与透视；04 standard 多选概念辨析，符合基线。
- 格式/合规：ID、字段、4 选项、简答空 options/answer、解析前缀、`source="原创"` 均合规；无外链、图片、品牌、隐私、占位、代码围栏与禁用选项。
- 方向校验：`node v2/tools/validate-v2.mjs --direction=data` → **PASS，0 error / 0 warning**（2027-01-01 运行；修复后重跑仍 PASS；18/18 章、72 题；single 36 / multi 18 / short 18；basic 18 / standard 54；单选 A9/B9/C9/D9）。

## 硬伤与修订建议

无硬伤。

## 可选建议（非硬伤）

无。

## 修复与复核

- 无需修复；本次验证未改动 `v2/bank` 及 `v2` 其他目录。
- 复核结论：通过（核验基线 `C95CEC39D351`；分组/透视输出已由 pandas 3.0.2 实测复核）。

