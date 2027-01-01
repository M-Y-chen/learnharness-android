# 验证记录 · 数据可视化与图表表达（v2-data-python-05）

- 验证者：VE-data（独立验证，未参与本方向写作）
- 日期：2027-01-01
- 课程：Python数据分析（data-python）· 第 5 章
- 结论：通过（0 硬伤；0 条可选建议）
- 核验基线：`v2/bank/points/data-python/v2-data-python-05.json`（SHA256 前 12 位 `36B1A7A53819`）；本次未修改 bank。
- 验证方式：先仅依据题干/选项独立作答并写入验证草稿，再对照 `answer`/`reference`/`explanation`；Python 3.13.4、numpy 2.3.0、pandas 3.0.2、matplotlib 3.10.3 实测，计算独立核算。

## 独立求解摘要

（仅阅读题干与选项；独立答案与关键步骤先落盘，再查看答案字段对照）

- `qb-v2-data-python-05-01`：A。`xlabel()`/`ylabel()` 设置横/纵轴名称；`title()` 标题、`legend()` 图例；`plot()`/`scatter()` 是绘图；`xlim()`/`ylim()` 是坐标范围。
- `qb-v2-data-python-05-02`：D。整圆 360°，45%×360°=162°；A 45°、B 90°（25%）、C 135°（37.5%）均不符。
- `qb-v2-data-python-05-03`：(1) `plt.xlabel('月份')`、`plt.ylabel('销售额（万元）')`、`plt.title('某门店 2026 年上半年销售额')`；(2) 两条线分别加 `label`，配合不同颜色/线型/标记，再 `plt.legend()`（如第二条 `linestyle='--'`）；(3) `plt.xticks(rotation=45)`，保存用 `plt.savefig()`（一般在 `show()` 前）；(4) 120 会拉高纵轴、压缩其他月份差异并扭曲趋势，应先核实原始记录、更正为 12 后重绘，无法核实时应标注待核实；(5) 原始合计 82+78+95+90+108+120=573 万元，更正后 465 万元；比较各月高低用柱形图更合适。
- `qb-v2-data-python-05-04`：AD。A 对（折线图适合时间趋势）；B 错（双纵轴刻度随意设置会制造/放大差异，应慎用并标清）；C 错（饼图类别多时切片难读，宜用条形图）；D 对（标明指标、单位、口径、来源与时间）。

## 对照结果

- `qb-v2-data-python-05-01`：通过。`answer=["A"]`；解析对 B/C/D 的函数用途区分准确。
- `qb-v2-data-python-05-02`：通过。`answer=["D"]`；计算 360×45%=162 正确；解析对 A（把 45 当角度）、B（25%）、C（37.5%）的对应关系说明准确。
- `qb-v2-data-python-05-03`：通过。`reference` 覆盖 (1)—(5)；matplotlib 3.10.3 实测 `xlabel/ylabel/title`、双线 `label`+`legend`、`xticks(rotation=45)`、`savefig` 均可用；`573`、`465` 两个合计经独立核算一致；评分 2+2+1+2+1=8 分，可操作。
- `qb-v2-data-python-05-04`：通过。`answer=["A","D"]`；B（双轴任意刻度应优先采用）与 C（饼图切片越多越好）均明显错误；题干含“（多选）”，恰 4 项、2 个正确项；解析与答案一致。
- 答案键与目标：01 A、02 D、04 AD，符合第 5 章目标；单选唯一、多选无漏选。
- 解析与答案一致性：各解析结论与 `answer`、实测及 `reference` 数值一致；无计算或事实错误。

### 范围、难度与合规

- 章节范围：matplotlib 标注/图例/保存与图表表达规范均属本章；数据均为文字给出，不依赖图片。
- 难度/题型：01 basic 直接回忆；02 standard 饼图角度计算；03 standard 五问绘图与数据核实；04 standard 多选图表规范，符合基线。
- 格式/合规：ID、字段、4 选项、简答空 options/answer、解析前缀、`source="原创"` 均合规；无外链、图片、品牌、隐私、占位、代码围栏与禁用选项。
- 方向校验：`node v2/tools/validate-v2.mjs --direction=data` → **PASS，0 error / 0 warning**（2027-01-01 运行；修复后重跑仍 PASS；18/18 章、72 题；single 36 / multi 18 / short 18；basic 18 / standard 54；单选 A9/B9/C9/D9）。

## 硬伤与修订建议

无硬伤。

## 可选建议（非硬伤）

无。

## 修复与复核

- 无需修复；本次验证未改动 `v2/bank` 及 `v2` 其他目录。
- 复核结论：通过（核验基线 `36B1A7A53819`；绘图 API 与合计已由 matplotlib 3.10.3 及独立计算复核）。

