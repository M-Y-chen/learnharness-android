# 验证记录 · 多元函数微积分与空间解析几何（ky-math-multivariable）

- 验证者：kw-psychology
- 日期：2027-01-01
- pointId：ky-math-multivariable
- 结论：通过（4/4 题 verified；无 issue）

## 独立求解摘要

先仅阅读题干与选项完成盲解，再对照答案、参考答案与解析。

- `qb-v1-ky-math-multivariable-01`：独立答案 **A**。区域为第一象限圆环：$0\le\theta\le\frac{\pi}{2}$，$1\le r\le2$；被积函数 $x^2+y^2=r^2$，面积元 $r\,dr\,d\theta$，故积分 $=\int_0^{\pi/2}d\theta\int_1^2r^3\,dr=\frac{\pi}{2}\cdot\frac{15}{4}=\frac{15\pi}{8}$。Node 数值复算为 $5.890486225481=15\pi/8$；其余选项分别对应 $15\pi/4$、$7\pi/6$、$15\pi/16$。
- `qb-v1-ky-math-multivariable-02`：独立答案 **C**。$y=\sqrt{2x-x^2}$ 为圆 $(x-1)^2+y^2=1$ 的上半圆，方向 $(2,0)\to(0,0)$。补有向线段 $L_1:(0,0)\to(2,0)$，得正向边界；$P=x^2-y$，$Q=x+y^2$，$\frac{\partial Q}{\partial x}-\frac{\partial P}{\partial y}=2$，$\oint=2\cdot\frac{\pi}{2}=\pi$，而 $\int_{L_1}=\int_0^2x^2\,dx=\frac83$，故 $\int_L=\pi-\frac83$。Node 直接参数化积分得 $0.474925986923$，与 $\pi-\frac83$ 一致。
- `qb-v1-ky-math-multivariable-03`：独立结论：内部驻点 $(1,0)$，$f=-1$；边界 $y^2=4-x^2$ 上 $f=9-(x+1)^2$，$x\in[-2,2]$，在 $x=-1$ 取最大值 $9$（此时 $y=\pm\sqrt3$），在 $x=2$ 取边界最小值 $0$；比较得最大值 $9$ 在 $(-1,\pm\sqrt3)$，最小值 $-1$ 在 $(1,0)$。Node 密集网格核验最小值 $-1$、最大值趋近 $9$（边界解析值为 $9$）。
- `qb-v1-ky-math-multivariable-04`：独立答案 **A、C**。A 可微必存在两个一阶偏导数；B 偏导数存在不足以保证可微；C 可微函数在极值点处偏导数为零；D 驻点不一定是极值点（如 $f=x^2-y^2$ 的鞍点）。

## 对照结果

- `qb-v1-ky-math-multivariable-01`：**verified**。官方 `answer` 为 A，与独立答案一致。解析的极坐标范围、雅可比因子 $r$ 与积分值正确；B（误取 $[0,\pi]$）、C（漏 $r$）、D（角度系数错误）的错因说明与选项数值吻合。
- `qb-v1-ky-math-multivariable-02`：**verified**。官方 `answer` 为 C，与独立答案一致。增补线段 $L_1$ 后 $L\cup L_1$ 的逆时针方向正确；格林公式被积函数 $2$、半圆盘面积 $\frac{\pi}{2}$、$L_1$ 上积分 $\frac83$ 复核无误；A、B、D 错因说明正确。题干标注“（数学一）”准确：曲线积分不属于数学二范围。
- `qb-v1-ky-math-multivariable-03`：**verified**。官方参考答案与独立解一致；内部驻点、边界消元、候选点 $(-1,\pm\sqrt3)$、$(2,0)$、$(-2,0)$ 与比较结论均正确；评分要点按 3+4+3 分设置，说明可等价使用参数方程或拉格朗日乘数法，并指出漏掉内部点或边界的扣分方式。
- `qb-v1-ky-math-multivariable-04`：**verified**。官方 `answer` 为 A、C，与独立答案一致。解析 B 的反例 $f=\sqrt{|xy|}$ 在原点偏导存在但不可微，C 的费马条件、D 的鞍点 $x^2-y^2$ 均正确；A 的可微定义推导无误。

## 格式与范围检查

- 格式：顶层字段与 `pointId/topic` 正确；4 题依次为 single/standard、single/challenge、short/challenge、multi/challenge；ID、选项 A–D、单选答案 1 项、多选答案 2 项、选择题 `reference` 为空、解析以“正确答案：X。”开头且字母与 `answer` 一致、简答 `options/answer` 为 `[]`、`reference` 以“参考答案：”开头并含“评分要点：”、`tags` 3–5 个、`source` 为“原创”、`$` 成对、无禁用内容/外链/图片，均通过（Node 检查 0 error）。
- 范围：01（二重积分极坐标）、03（闭区域最值）、04（可微性、偏导数与极值）为数一/二/三共同核心；02 已标注“（数学一）”，符合范围卡“曲线积分等涉及内容须注明数学一”；未出现数二不考的三重积分、曲线曲面积分或空间解析几何的无标注题；区域与曲线条件给足，可手算。
- 答案分布：本点单选 A、C；多选 A、C；纳入全工作区后单选 A2/B3/C3/D2，符合均衡要求。

## 修复与复核

无 issue，无需修复。验证者未修改 `bank/points/`、`points/`、`taxonomy`、其他工作区或 `_shared/`；本文件为本点唯一写入的验证记录。
