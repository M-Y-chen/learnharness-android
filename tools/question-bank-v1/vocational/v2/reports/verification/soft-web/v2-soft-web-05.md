# 验证记录 · 事件、表单与交互（v2-soft-web-05）

- 验证者：VE-soft（独立验证，未参与写作）
- 日期：2027-01-01
- 课程：Web前端开发（soft-web）· 第 5 章
- 结论：通过

## 独立求解摘要
（仅阅读题干与选项；用 Node 核算条件分支）

- `qb-v2-soft-web-05-01`：A。单击按钮触发 `click`；`mouseover` 是鼠标移入，`change` 是值变更，`submit` 是表单提交。
- `qb-v2-soft-web-05-02`：D。输入 `test` 后 `email.indexOf('@')` 为 `-1`（Node 实测），条件成立，调用 `e.preventDefault()` 阻止表单默认提交，再 `alert('邮箱格式不正确')`：弹出提示且表单不提交。A、B 错（忽略了 `preventDefault` 与 `alert`）；C 错（提示会弹出）。
- `qb-v2-soft-web-05-03`：（1）监听表单 `submit` 事件。原因：表单可通过点击提交按钮、在输入框按 Enter、脚本请求等多种方式提交，`submit` 事件都能统一拦截；只监听按钮 `click` 无法覆盖回车等方式，且点击按钮若未正确触发提交也不等价。（2）`document.getElementById('username').value`。（3）在事件处理函数中调用 `e.preventDefault()`（传统 `onsubmit` 返回 `false` 亦可）。（4）示例：`document.getElementById('loginForm').addEventListener('submit', function (e) { const username = document.getElementById('username').value; const password = document.getElementById('password').value; if (username === '' || password === '') { e.preventDefault(); alert('请填写完整'); } });`（用 `trim()` 判空亦可，密码是否 trim 可按业务约定）。
- `qb-v2-soft-web-05-04`：AD。A 对（`<button type="submit">` 点击触发表单 `submit`；`type="password"` 内容以掩码显示）；B 错（`preventDefault()` 取消的是默认行为，如链接跳转、表单提交；阻止冒泡用 `stopPropagation()`，二者说反）；C 错（冒泡是从目标元素向外层祖先传播，题述从外向内是捕获阶段）；D 对（同一元素同一事件可绑多个监听器，按绑定顺序执行）。

## 对照结果
- `qb-v2-soft-web-05-01`：通过。`answer=["A"]`；单击按钮触发 `click`，`mouseover` 为移入、`change` 为值变更、`submit` 为表单提交；解析准确。
- `qb-v2-soft-web-05-02`：通过。`answer=["D"]`；Node 实测 `'test'.indexOf('@') === -1`，`submit` 处理函数执行 `e.preventDefault()` 阻止表单提交并 `alert`，故弹出“邮箱格式不正确”且表单不提交；A/B/C 均错；解析准确。
- `qb-v2-soft-web-05-03`：通过。`reference` 以“参考答案：”开头且含“评分要点：”，覆盖 4 问：监听表单 `submit`（可覆盖按钮点击与回车提交）、读取 `username.value`、`e.preventDefault()`、完整校验代码（空则阻止并提示，否则放行）；评分 2+1+1+2=6 分可操作；参考代码用 `trim()` 把纯空白视为空，评分同时接受 `=== ''`、`!username` 等写法，不造成歧义。
- `qb-v2-soft-web-05-04`：通过。`answer=["A","D"]`；A 对（`type="submit"` 按钮点击触发表单 `submit`；密码框掩码显示）、D 对（同一元素同一事件可绑多个监听器并按注册顺序执行）；B 错（`preventDefault` 取消默认行为而非冒泡，阻止冒泡用 `stopPropagation`）、C 错（题述为捕获阶段，冒泡从目标向外）；解析准确；题干含“（多选）”，正确项 2 个。
- 格式与合规：答案位置 A/D、多选 AD 符合目标；ID/字段、题型难度、4 选项、解析前缀、`source="原创"` 均合规；无外链/图片/品牌/隐私/占位/代码围栏/禁用选项；方向校验 0 error / 0 warning。

## 修复与复核
- 无硬伤，无需修改 bank；无可选建议。
- 复核结论：通过。
