# 验证记录 · 直线与圆（gext-math-line-circle）

- 验证者：gext-v-ma3
- 日期：2027-01-01
- 知识点：`gext-math-line-circle`（模块：解析几何；分类：gext-math）
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先以只读脚本仅导出 `id/kind/difficulty/prompt/options`，遮住 `answer`、`reference`、`explanation`，逐题独立写出答案与关键步骤后再打开完整题库对照；盲解前未接触官方答案。

- **01（single/basic）**：圆心 $O(0,0)$，半径 $r=2$。圆心到直线 $3x+4y-5=0$ 的距离 $d=\frac{|-5|}{\sqrt{3^2+4^2}}=1$，故弦长为 $2\sqrt{r^2-d^2}=2\sqrt{4-1}=2\sqrt3$。独立答案：**B**。
- **02（single/standard）**：$OA=OB=2$。若 $\triangle AOB$ 为直角三角形，直角只能在 $O$ 处（若在 $A$ 或 $B$，由等边对等角会迫使两个底角都为 $90^\circ$），故 $OA\perp OB$，$|AB|=2\sqrt2$，弦心距为 $\sqrt{2^2-(\sqrt2)^2}=\sqrt2$。直线 $x-y+b=0$ 到圆心的距离 $d=\frac{|b|}{\sqrt2}$，于是 $|b|=2$，即 $b=\pm2$；此时 $d=\sqrt2<2$，确有两个交点。独立答案：**A**。
- **03（short/standard）**：圆心 $C(1,1)$，半径 $r=1$，$|PC|=\sqrt{(2-1)^2+(3-1)^2}=\sqrt5>1$，点 $P$ 在圆外，应有两条切线。①斜率不存在时，直线 $x=2$ 到圆心的距离为 $1=r$，确为切线。②斜率存在时，设切线为 $y-3=k(x-2)$，即 $kx-y+3-2k=0$，由 $\frac{|k-1+3-2k|}{\sqrt{k^2+1}}=1$ 得 $(2-k)^2=k^2+1$，解得 $k=\frac34$，直线为 $y-3=\frac34(x-2)$，即 $3x-4y+6=0$。独立作答：**$x=2$ 或 $3x-4y+6=0$**。
- **04（multi/standard）**：圆心 $C(2,1)$，半径 $r=2$，$d=\frac{|2-1-1|}{\sqrt2}=0$，故直线过圆心。A：截得直径为 $4$，正确；B：不是相切，错误；C：圆上点到直线距离为 $1$ 的点在与 $l$ 平行的两条直线 $x-y-1=\pm\sqrt2$ 上，这两条直线到圆心的距离均为 $1<2$，各与圆交于两点，共 $4$ 个，故“恰有 $3$ 个”错误；D：$|OC|=\sqrt{2^2+1^2}=\sqrt5>2$，点 $O$ 到圆上点的最小距离为 $\sqrt5-2$，正确。独立答案：**AD**。
- **05（single/challenge）**：圆心 $C(2,3)$，半径 $r=1$；$C$ 到 $l:x+y-3=0$ 的距离为 $\frac{|2+3-3|}{\sqrt2}=\sqrt2$，故对 $l$ 上任意 $P$ 有 $d=|PC|\ge\sqrt2>1$。切线长 $|PA|=|PB|=\sqrt{d^2-1}$；设 $\theta=\angle APC$，则 $\sin\theta=\frac1d$，$\angle APB=2\theta$，从而 $S_{\triangle PAB}=\frac12(d^2-1)\cdot 2\sin\theta\cos\theta=\frac{(d^2-1)^{3/2}}{d^2}$。令 $t=d^2\ge2$，则 $S^2=\frac{(t-1)^3}{t^2}=(t-1)\left(1-\frac1t\right)^2$，两因子均为正且随 $t$ 增大而增大，故 $t=2$ 时 $S$ 最小，最小值 $\frac{(2-1)^{3/2}}2=\frac12$（此时 $d=\sqrt2$，$P$ 为 $C$ 在 $l$ 上的射影）。独立答案：**D**。

## 对照结果

- `qb-v1-gext-math-line-circle-01`：verified。官方答案 B，与独立答案一致。解析以“正确答案：B。”开头，圆心、半径、弦心距与弦长计算完整；A 项（误用 $r^2+d^2$ 所得弦长 $2\sqrt5$）、C 项（把 $r-d$ 当半弦长）、D 项（漏乘 $2$）均为确实错误的干扰项。basic 定位合适。
- `qb-v1-gext-math-line-circle-02`：verified。官方答案 A，与独立答案一致。解析以“正确答案：A。”开头，先说明直角只能在 $O$ 处，再由勾股关系求弦心距 $d=\sqrt2$ 并得 $b=\pm2$，最后检验 $d<2$；B 漏负值、C 把 $d=\sqrt2$ 当 $|b|$、D 对应相切情形，均错误。条件充分，端点与两交点条件均已检验，standard 定位合适。
- `qb-v1-gext-math-line-circle-03`：verified。官方参考答案与独立结果一致，两条切线为 $x=2$ 与 $3x-4y+6=0$；先判断点外、再分斜率不存在与存在讨论，$x=2$ 的验证和 $k=\frac34$ 的求解完整。评分要点为“判断点外并确定两条（1 分）＋斜率不存在并验证（3 分）＋距离方程（2 分）＋解出斜率并化为一般式（3 分）＋完整作答（1 分）”共 $10$ 分；漏 $x=2$ 扣 $3$ 分、写出 $x=2$ 但未验证扣 $1$ 分，规则可操作；参考解答同时给出点斜式与一般式，最终以 $x=2$ 或 $3x-4y+6=0$ 作答。解析“思路/易错点”与参考一致；standard 定位合适。
- `qb-v1-gext-math-line-circle-04`：verified。官方答案 AD，与独立答案一致；题干标明“（多选）”，答案按字母顺序且含两项。解析以“正确答案：AD。”开头，直径、过圆心、圆上到直线距离为 $1$ 的点数（两条平行线各交两点共 $4$ 个）及点圆距离最小值均判断正确；B 的“相切”和 C 的“恰有 $3$ 个”确为错误项，无第二正确组合。standard 定位合适。
- `qb-v1-gext-math-line-circle-05`：verified。官方答案 D，与独立答案一致。解析以“正确答案：D。”开头，给出 $S=\frac{(d^2-1)^{3/2}}{d^2}$ 并借 $t=d^2$ 的单调性求最小值 $\frac12$；对 C 项（$1$ 是四边形 $PACB$ 面积的最小值）、A 项（$\frac14$ 是 $S^2$ 的最小值）、B 项（误用 $\frac{\sqrt{d^2-1}}d$）的错因说明与选项数值吻合。$P$ 恒在圆外、最小点存在且面积正，challenge 的多步综合定位合适。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json`、`workplan.json` 完全一致；`level=basic`、`recommended=true` 与直线与圆作为高考核心基础点的定位相符；`aliases` 5 个、`keyPoints` 5 条，`summary/scope/examFocus/avoid` 齐全且表述准确。`scope` 所列直线方程、位置关系、弦长、切线、切线长、对称与简单最值均在点内；`avoid` 对应到不考线性规划、圆锥曲线综合、复杂轨迹、极坐标与参数方程，且题目不依赖图形；`v1Links=[]` 正确（v1 数学无对应点）。
- 覆盖说明（非阻塞）：5 题抽样覆盖弦长、切线（含斜率不存在）、直线与圆位置关系、圆上点到定点最值、切线三角形面积最值；`scope` 提及的两直线平行/垂直、两平行线距离、圆的一般方程与对称并未逐项单独设题，属 5 题容量下的抽样，不是范围冲突。
- 题库与格式：顶层字段齐全，`topic=直线与圆`、`generatedAt=2027-01-01`；5 题 ID 为 `qb-v1-gext-math-line-circle-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge。`source=原创`、`tags` 各 3–4 个；选择题恰 4 项且文本不重复、`reference=""`；03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；未发现图片、外链、占位符、禁用词、答案泄漏或额外归属字段。
- 答案目标与分布：本点 targets 为 01=B、02=A、04=AD、05=D；实际答案 B、A、AD、D，全部一致；01/02/05 字母互不相同。数学 21 道单选整体分布 A5/B6/C5/D5，均衡。
- 校验：只读运行 `validate-extension.mjs --only=...`（MA-3 七点）为 PASS（0 error、0 warning；7/7 点、35 题）；本点结构、答案前缀、评分要点与元数据均通过校验。
- 原创性与边界：题面均为自包含的常规数学表述，未见引用现成题源、图片、外部数据或链接的痕迹，`source=原创`；未做全网逐字查重。难度、范围与情境均在本点 `scope/avoid` 内。

## 修复与复核

无需修复。5 题均 verified，未发现需要修复的问题；本次初验即通过，无待复核项。
