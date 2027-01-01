# 验证记录 · JavaScript基础语法与DOM（v2-soft-web-04）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：Web前端开发（soft-web）· 第 4 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；用 Node 24.14.0 实测逻辑）

- `qb-v2-soft-web-04-01`：D。`let` 声明块级作用域且可重新赋值；`var` 为函数作用域，`const` 不可重新赋值，`function` 用于声明函数。
- `qb-v2-soft-web-04-02`：C。`for...of` 遍历 `[1,2,3,4]`，仅偶数 `2`、`4` 累加，`sum = 6`，写入 `#out` 的 `textContent` 显示 `6`。Node 实测 `sum: 6`。A=4 只加 4 或只取偶数个数，B=10 全加，D=2 只加 2，均错。
- `qb-v2-soft-web-04-03`：（1）按 id 获取元素，返回该 id 的 DOM 元素对象（此处为 `HTMLUListElement`，泛称 `HTMLElement`/元素节点）；找不到时返回 `null`。（2）`const li = document.createElement('li'); li.textContent = '橙子'; list.appendChild(li);`（也可 `list.append(li)`）。（3）`list.children.length`；或 `list.querySelectorAll('li').length`；或 `list.getElementsByTagName('li').length`。（4）`innerHTML` 把字符串按 HTML 解析并渲染标签，`textContent` 按纯文本处理、不解析标签；本题纯文本用 `textContent` 更安全（避免 HTML 注入/XSS）也更直接。
- `qb-v2-soft-web-04-04`：BCD。A 错（`const` 声明后不可重新赋值，实测 `x = 2` 抛 `TypeError`）；B 对（`===` 严格相等不转换类型，`'1' === 1` 为 `false`；`==` 会转换，`'1' == 1` 为 `true`，Node 实测符合）；C 对（`querySelector` 返回首个匹配元素或 `null`；`querySelectorAll` 返回全部匹配元素的静态 `NodeList`）；D 对（`textContent` 读取元素及后代文本、不含标签本身；设置时用文本替换全部子内容）。

## 对照结果
- `qb-v2-soft-web-04-01`：通过。`answer=["D"]`；`let` 为块级作用域且可重新赋值；A `var` 为函数/全局作用域、B `const` 不可重赋值、C `function` 用于声明函数；解析准确。
- `qb-v2-soft-web-04-02`：通过。`answer=["C"]`；Node 实测偶数 2、4 累加得 `sum = 6`，写入 `#out` 的 `textContent` 显示 `6`；A=4、B=10、D=2 均错；解析准确。
- `qb-v2-soft-web-04-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，覆盖 4 问：`getElementById` 返回 DOM 元素对象（找不到为 `null`）、`createElement` + 设置文本 + `appendChild`/`append`、`children.length`/`querySelectorAll` 等计数方式、`textContent` 与 `innerHTML` 的区别及纯文本推荐 `textContent`；评分 1+2+1+2=6 分可操作。
- `qb-v2-soft-web-04-04`：通过。`answer=["B","C","D"]`；Node 实测 `'1' === 1` 为 `false`、`'1' == 1` 为 `true`，`const` 重新赋值抛 `TypeError`；B 对、C 对（`querySelector` 返回首个匹配元素/`null`，`querySelectorAll` 返回全部匹配的 NodeList）、D 对（`textContent` 读取后代文本、设置时替换全部子内容）；A 错；解析准确；题干含“（多选）”，正确项 3 个。
- 格式与合规：答案位置 D/C、多选 BCD 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
