# 验证记录 · 页面布局与响应式基础（v2-soft-web-03）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：Web前端开发（soft-web）· 第 3 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；按 Flex 规范与媒体查询核对）

- `qb-v2-soft-web-03-01`：B。`display: flex` 默认 `flex-direction: row`，主轴水平、从左到右排列。
- `qb-v2-soft-web-03-02`：A。`justify-content: space-between`：首项靠主轴起始端、末项靠结束端，剩余空间平均分配到相邻项之间。B 描述 `space-around`，C 为 `flex-start`，D 为 `center`，均不符。
- `qb-v2-soft-web-03-03`：（1）`.nav { display: flex; flex-direction: row; }`（`row` 为默认值，可省略）。（2）`@media` 根据视口宽度等条件在满足时应用对应 CSS，实现同一页面在不同设备上切换样式；`@media (max-width: 768px) { .nav { flex-direction: column; } }`。（3）电脑默认 `.content { padding-left: 24px; padding-right: 24px; }`，媒体查询内 `@media (max-width: 768px) { .content { padding-left: 12px; padding-right: 12px; } }`（或移动优先：默认 12px，`min-width: 769px` 时 24px）。（4）`<meta name="viewport" content="width=device-width, initial-scale=1.0">` 让移动浏览器以设备实际宽度为视口并按 1:1 缩放，使媒体查询断点与 CSS 像素布局按预期生效，避免按约 980px 虚拟视口缩放导致页面整体缩小。
- `qb-v2-soft-web-03-04`：BC。A 错（`flex: 1` 即 `flex-grow:1; flex-shrink:1; flex-basis:0%`，子项按比例分配剩余空间，随容器宽度变化，不是固定 100px）；B 对（`flex-wrap: wrap` 空间不足时换行，默认 `nowrap` 不换行）；C 对（相对单位/媒体查询可根据视口调整样式，媒体查询依据视口宽度等条件应用样式）；D 错（固定像素宽度不能实现响应式，响应式必须考虑视口）。

## 对照结果
- `qb-v2-soft-web-03-01`：通过。`answer=["B"]`；`display: flex` 默认 `flex-direction: row`，主轴水平、从左到右；A 对应 `column`，C/D 非 Flex 默认行为；解析准确。
- `qb-v2-soft-web-03-02`：通过。`answer=["A"]`；`space-between` 首项靠起始端、末项靠结束端、剩余空间平均分配到相邻项之间；B 描述 `space-around`、C 为 `flex-start`、D 为 `center`；解析准确。
- `qb-v2-soft-web-03-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，覆盖 4 问：`.nav` 的 `display:flex`/横向排列、`@media` 作用与 `max-width: 768px` 下 `flex-direction: column`、`.content` 左右 24px 与手机 12px 的媒体查询切换、`viewport` 元信息的作用；评分 1+2+1+2=6 分可操作；参考答案与题意一致。
- `qb-v2-soft-web-03-04`：通过。`answer=["B","C"]`；B 对（`flex-wrap: wrap` 空间不足换行，默认 `nowrap`）、C 对（相对单位与媒体查询可适配不同视口）；A 错（`flex: 1` 为 `1 1 0%`，按比例伸缩而非固定 100px）、D 错（仅固定像素宽度不能实现响应式）；解析准确；题干含“（多选）”，正确项 2 个。
- 格式与合规：答案位置 B/A、多选 BC 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
