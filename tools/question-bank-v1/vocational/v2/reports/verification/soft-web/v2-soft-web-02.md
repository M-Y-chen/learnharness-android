# 验证记录 · CSS选择器与盒模型（v2-soft-web-02）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：Web前端开发（soft-web）· 第 2 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；按 CSS 盒模型计算）

- `qb-v2-soft-web-02-01`：C。类选择器用 `.note`；`#note` 选 id，`note` 选同名标签，`*note` 不是合法选择器。
- `qb-v2-soft-web-02-02`：D。`content-box` 下总宽度 = 内容宽 200 + 左右 padding 10×2 + 左右 border 2×2 + 左右 margin 5×2 = 200+20+4+10 = 234px。A 只算内容；B=224 漏 margin；C=220 漏 border 与 margin。
- `qb-v2-soft-web-02-03`：（1）`.title`；`.card p`（或 `.card > p` 仅子元素，此处均可选中三个 p 中的目标；`card` 内所有 `<p>` 用 `.card p`）。（2）`.card p { margin-bottom: 10px; }`（若只设下方外边距）。（3）`border-box` 下 `width: 300px` 已含内容、padding 和 border：内容宽 = 300 − 20×2 − 1×2 = 258px。区别：`content-box` 的 `width` 只含内容，总尺寸 = width + padding + border（再加 margin）；`border-box` 的 `width` 含内容 + padding + border，不含 margin。（4）最终为 `#d00`（红色）。`.tip`（类选择器，特指度 0,1,0）高于 `p`（标签选择器，0,0,1），同属性冲突时高特指度胜出。
- `qb-v2-soft-web-02-04`：ACD。A 对（有固定宽度的块级元素设 `margin: 0 auto` 且父容器内容宽度足够时可水平居中）；B 错（`padding` 增大内容区与边框间距，默认 `content-box` 下会使元素占据的总尺寸变大，说"不会影响"错误）；C 对（`border-box` 的 width 含内容、padding、border，不含 margin）；D 对（`#header .nav a` 选 id=header 元素内部 class=nav 元素中的所有 `<a>`）。

## 对照结果
- `qb-v2-soft-web-02-01`：通过。`answer=["C"]`；类选择器为 `.note`，A 为 id、B 为标签、D 非法；解析准确。
- `qb-v2-soft-web-02-02`：通过。`answer=["D"]`；`content-box` 下总宽度 = 200 + 10×2 + 2×2 + 5×2 = 234px；A=200（仅内容）、B=224（漏 margin）、C=220（漏 border/margin）；解析与计算一致。
- `qb-v2-soft-web-02-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，覆盖 4 问：`.title` 与 `.card p`、`margin-bottom: 10px`、258px（300−20×2−1×2）及 `border-box`/`content-box` 区别、`#d00` 因类选择器优先级高于元素选择器；评分 2+1+2+1=6 分可操作；计算与优先级判断准确。
- `qb-v2-soft-web-02-04`：通过。`answer=["A","C","D"]`；A 对（固定宽度块级元素 `margin: 0 auto` 在父容器足够宽时水平居中）、C 对（`border-box` 的 width 含内容/padding/border，不含 margin）、D 对（`#header .nav a` 后代关系）；B 错（padding 通常会增大元素占据尺寸，`border-box` 下也会压缩内容区）；解析准确；题干含“（多选）”，正确项 3 个。
- 格式与合规：答案位置 C/D、多选 ACD 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
