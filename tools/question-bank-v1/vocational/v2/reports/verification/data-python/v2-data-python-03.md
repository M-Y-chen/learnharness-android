# 验证记录 · Pandas数据读取与清洗（v2-data-python-03）

- 验证者：VE-data（独立验证，未参与本方向写作）
- 日期：2027-01-01
- 课程：Python数据分析（data-python）· 第 3 章
- 结论：通过（0 硬伤；0 条可选建议）
- 核验基线：`v2/bank/points/data-python/v2-data-python-03.json`（SHA256 前 12 位 `545442BFE09E`）；本次未修改 bank。
- 验证方式：先仅依据题干/选项独立作答并写入验证草稿，再对照 `answer`/`reference`/`explanation`；Python 3.13.4、numpy 2.3.0、pandas 3.0.2、matplotlib 3.10.3 实测，计算独立核算。

## 独立求解摘要

（仅阅读题干与选项；独立答案与关键步骤先落盘，再查看答案字段对照）

- `qb-v2-data-python-03-01`：B。读 CSV 入 DataFrame 用 `pd.read_csv()`；A `to_csv()` 是写出；C `read_json()` 读 JSON；D `describe()` 是做描述统计。
- `qb-v2-data-python-03-02`：A。按 `order_id` 保留最后一条：101 保留第二条（已支付，50）、102（80）、103（60）→ 3 行，金额合计 50+80+60=190。B 未去重（4 行、240）；C 两条 101 全删（2 行、140）；D 行数对但合计把被去掉的 50 也加上（240）。
- `qb-v2-data-python-03-03`：(1) `df.head()`、`df.info()`、`df.isna().sum()`（或 `isnull().sum()`）；(2) `df.drop_duplicates()`，必要时用 `subset`/`keep`；(3) 可统一填 `'未知'` 等明确标记；缺失比例很高时不宜简单填补或直接删除，应核查采集、与业务确认并说明局限（4）去掉千位逗号（如 `.str.replace(',', '')`）后 `astype(float)` 或 `pd.to_numeric(..., errors='coerce')`；(5) `pd.to_datetime` 后用 `.dt.month`（或 `.dt.to_period('M')`）再按组聚合。
- `qb-v2-data-python-03-04`：BC。A 错（`fillna(0)` 填常数 0，不是均值；按均值填需传入列均值）；B 对（`isna().sum()` 逐列统计缺失）；C 对（默认全列判重、`keep='first'`）；D 错（默认不会把 `'1,200'` 自动转为整数 1200，需 `thousands=','` 或先清洗）。

## 对照结果

- `qb-v2-data-python-03-01`：通过。`answer=["B"]`；解析对 A（写出方向相反）、C（JSON）、D（描述统计）的错因准确。
- `qb-v2-data-python-03-02`：通过。`answer=["A"]`；pandas 3.0.2 实测 `drop_duplicates(subset=['order_id'], keep='last')` 后为 101/102/103 共 3 行，金额合计 190；解析中 B/C/D 的 240、140、240 与选项一致，均错。
- `qb-v2-data-python-03-03`：通过。`reference` 覆盖 (1)—(5)；pandas 实测 `head`/`info`/`isna().sum`、`drop_duplicates`、`fillna('未知')`、`str.replace(',', '')`、`to_datetime` 与 `.dt.month` 均可运行且结果正确；`read_csv` 默认把 `'1,200'` 读成字符串，支持 D 项错误判定；评分 2+1+2+2+1=8 分。
- `qb-v2-data-python-03-04`：通过。`answer=["B","C"]`；pandas 实测 `fillna(0)` 填 0、`drop_duplicates()` 默认保留首次、`read_csv` 默认 dtype 为字符串；A/D 确实错误；解析与答案一致。
- 答案键与目标：01 B、02 A、04 BC，符合第 3 章目标；单选唯一、多选 2 项无漏选。
- 解析与答案一致性：各解析结论与 `answer` 及实测一致，干扰项均有针对性说明。

### 范围、难度与合规

- 章节范围：CSV 读取、去重、缺失值、文本转数值、日期提取均属“Pandas数据读取与清洗”范围；情境为电商订单明细，贴合岗位。
- 难度/题型：01 basic 直接回忆；02 standard 去重与聚合核算；03 standard 五问清洗流程；04 standard 多选辨析，符合基线。
- 格式/合规：ID、字段、4 选项、简答空 options/answer、解析前缀、`source="原创"` 均合规；无外链、图片、品牌、隐私、占位、代码围栏与禁用选项。
- 方向校验：`node v2/tools/validate-v2.mjs --direction=data` → **PASS，0 error / 0 warning**（2027-01-01 运行；修复后重跑仍 PASS；18/18 章、72 题；single 36 / multi 18 / short 18；basic 18 / standard 54；单选 A9/B9/C9/D9）。

## 硬伤与修订建议

无硬伤。

## 可选建议（非硬伤）

无。

## 修复与复核

- 无需修复；本次验证未改动 `v2/bank` 及 `v2` 其他目录。
- 复核结论：通过（核验基线 `545442BFE09E`；清洗管线已由 pandas 3.0.2 实测复核）。

