# 验证记录 · 导数综合（恒成立、零点、不等式证明）（gext-math-derivative-comprehensive）

- 验证者：gext-v-ma1
- 日期：2027-01-01
- 知识点：`gext-math-derivative-comprehensive`（模块：函数与导数；分类：gext-math）
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先用只读脚本仅导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键推理后再对照官方内容。

- **01（single/basic）**：令 $g(x)=e^x-x-1$，$g'=e^x-1$，$x<0$ 时 $g'<0$、$x>0$ 时 $g'>0$，最小 $g(0)=0$，故 $e^x\ge x+1$ 对一切实数成立，B 正确。A 取 $x=1$ 有 $e>2$ 不成立；C 取 $x=0$ 有 $1>0$ 不成立；D 取 $x=-2$ 有 $e^{-2}<1<4$ 不成立。独立答案：**B**。
- **02（single/standard）**：$g(x)=x-\ln x$（$x>0$），$g'=\frac{x-1}{x}$，$0<x<1$ 减、$x>1$ 增，最小值 $g(1)=1$。$a\le g(x)$ 恒成立 $\iff a\le1$，故 $a$ 的最大值为 $1$。独立答案：**A**。
- **03（short/standard）**：
  - （1）$f'(x)=\frac1x-a=\frac{1-ax}{x}$（$x>0$）。$a\le0$ 时 $1-ax>0$，$f' >0$，在 $(0,+\infty)$ 上递增；$a>0$ 时 $f'>0$ 于 $(0,\frac1a)$、$f'<0$ 于 $(\frac1a,+\infty)$，即在 $(0,\frac1a)$ 增、在 $(\frac1a,+\infty)$ 减。
  - （2）$a\le0$ 时 $f(e)=1-ae\ge1>0$，不满足恒有 $f(x)\le0$，舍去；$a>0$ 时最大值 $f(\frac1a)=-\ln a-1$，需 $-\ln a-1\le0\iff a\ge\frac1e$。故 $a\in[\frac1e,+\infty)$。独立答案：**（1）如上；（2）$a\ge\frac1e$**。
- **04（multi/standard）**：A 正确（$e^x-x-1\ge0$，等号仅 $x=0$）；B 正确（令 $h=\ln x-(x-1)$，$h'=\frac{1-x}{x}$，最大值 $h(1)=0$，等号仅 $x=1$）；C 正确（$f=xe^x$，$f'=(x+1)e^x$，$x<-1$ 负、$x>-1$ 正，极小值 $f(-1)=-\frac1e$）；D 错误（$x-\ln x$ 的最小值为 $1$ 而非 $0$）。独立答案：**ABC**。
- **05（single/challenge）**：$f(x)=e^x-ax$，$f(0)=1>0$，$f'=e^x-a$。
  - $a\le0$：$f$ 在 $\mathbf R$ 上递增；$a=0$ 时 $f=e^x>0$ 无零点；$a<0$ 时 $\frac1a<0$，$f(\frac1a)=e^{1/a}-1<0<f(0)$，由单调性恰有一个零点，不合。
  - $a>0$：$f$ 在 $(-\infty,\ln a)$ 减、$(\ln a,+\infty)$ 增，最小值 $f(\ln a)=a(1-\ln a)$，且 $x<0$ 时 $f(x)=e^x-ax>0$，零点只能在 $(0,+\infty)$。$0<a<e$ 时 $\ln a<1$，最小值 $>0$，无零点；$a=e$ 时最小值 $0$，仅一个零点 $x=1$；$a>e$ 时 $\ln a>1$，最小值 $<0$，又 $f(0)=1>0$，取 $x=2\ln a$，$f(2\ln a)=a(a-2\ln a)>0$（$a>e$ 时 $a-2\ln a$ 递增且 $e-2>0$），在 $(0,\ln a)$ 与 $(\ln a,2\ln a)$ 内各一个零点，共两个。故 $a>e$。独立答案：**D**。

## 对照结果

- `qb-v1-gext-math-derivative-comprehensive-01`：verified。官方答案 B，与独立答案一致；解析以“正确答案：B。”开头，构造 $g=e^x-x-1$ 并用导数判号得最小值 $0$、等号仅 $x=0$；A（$x=1$）、C（$x=0$）、D（$x=-2$）的反例逐一核对均成立。四项均为高中常见不等式，未用超纲方法。
- `qb-v1-gext-math-derivative-comprehensive-02`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，构造 $g=x-\ln x$ 求最小值 $g(1)=1$，由恒成立得 $a\le1$，故最大值为 $1$；B（$e$）、C（$2$）大于最小值、在 $x=1$ 处不成立，D（$\frac1e$）虽满足恒成立但不是最大值，干扰项说明准确。端点 $a=1$ 可取（$g\ge1$），答案唯一。
- `qb-v1-gext-math-derivative-comprehensive-03`：verified。参考答案（1）$a\le0$ 时在 $(0,+\infty)$ 递增，$a>0$ 时在 $(0,\frac1a)$ 增、$(\frac1a,+\infty)$ 减；（2）$a\in[\frac1e,+\infty)$，与独立作答一致。关键推导含定义域、求导、按 $a$ 的符号完整分类（$a\le0$ 与 $a>0$ 不重不漏）、$a\le0$ 用 $f(e)\ge1>0$ 排除、$a>0$ 用最大值 $-\ln a-1\le0$ 求解并保留端点 $a=\frac1e$。评分要点①2＋②4（其中 $a\le0$ 1 分、$a>0$ 3 分）＋③2＋④2＝10 分，写明“未说明 $a\le0$ 不合题意直接令最大值 $\le0$ 扣 2 分”“漏掉 $a=\frac1e$ 取等情形扣 1 分”，可操作。解析“思路/易错点/检验”与参考答案一致，检验 $a=\frac1e$ 时 $f(e)=0$ 且 $x=e$ 为最大值点，准确。
- `qb-v1-gext-math-derivative-comprehensive-04`：verified。官方答案 ABC，与独立答案一致；解析以“正确答案：ABC。”开头，A、B 分别构造 $e^x-x-1$ 与 $\ln x-(x-1)$ 用最值证明并说明等号条件，C 求导判号得极小值 $-\frac1e$，D 指出 $x-\ln x$ 最小值为 $1$（在 $x=1$ 处），四项判断准确。题干末尾有“（多选）”，三项答案按字母顺序，无第二正确项。
- `qb-v1-gext-math-derivative-comprehensive-05`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，先排除 $x=0$，再分 $a\le0$（$a=0$ 无零点、$a<0$ 恰一个零点）、$a>0$（$0<a<e$ 无、$a=e$ 一个、$a>e$ 两个）完整讨论，$a>e$ 时用 $f(0)>0$、$f(2\ln a)=a(a-2\ln a)>0$ 与极小值 $<0$ 结合单调性证明恰好两个不同零点，逻辑完整、无漏洞；A（含 $0<a\le e$）、B（含 $a=e$）、C（$0<a<e$ 无零点）的错因与选项吻合。方法仅为求导、单调性、最值与零点存在定理，未使用洛必达法则、泰勒展开、极限严格定义或竞赛不等式；challenge 难度与多步分类要求相符。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“函数与导数”）；`level=advanced`、`recommended=true` 与导数压轴综合定位相符；`aliases` 6 个、`keyPoints` 5 条；`scope` 所列含参单调性分类（03）、恒成立与最值（02、03）、零点个数与参数范围（05）、构造函数证明简单不等式与常用切线型不等式（01、04）均有落点；`examFocus` 强调分类标准统一、取等条件检验，与 03、04、05 一致；`avoid` 明确排除洛必达、泰勒、极限严格定义、竞赛不等式与复杂隐零点换元，05 的分类不超过四类（$a\le0$、$0<a<e$、$a=e$、$a>e$），均遵守；`v1Links=["senior-math-derivative-rate"]`，该 ID 已核对存在于 `_shared/reference/seed_catalog-v3.json`。未发现 TODO、占位符、外链、图片或禁用词。
- 覆盖度备注（非阻塞）：`scope/keyPoints` 中的“能成立问题”与“构造新函数证明不等式”在本点以 01、04 的常见不等式判断与证明性解析、02、03 的恒成立问题体现，未单设“存在 $x$ 使不等式成立”的能成立题或完整的不等式证明解答题；5 题容量下属正常抽样，不构成范围冲突。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-derivative-comprehensive-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 3–4 个；选择题 `reference=""`，03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=B、02=A、04=ABC、05=D；实际答案 B、A、ABC、D，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-1 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题）。

## 修复与复核

无需修复。5 题均 verified，无 issue。
