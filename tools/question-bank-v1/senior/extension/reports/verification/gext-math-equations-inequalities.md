# 验证记录 · 等式与不等式（gext-math-equations-inequalities）

- 验证者：gext-v-ma1
- 日期：2027-01-01
- 知识点：`gext-math-equations-inequalities`（模块：集合、逻辑与不等式；分类：gext-math）
- 结论：通过（5/5 题 verified）

## 独立求解摘要

盲解方法：先用只读脚本仅导出 `id/kind/difficulty/prompt/options`，遮住 `answer/reference/explanation`，逐题独立写出答案与关键计算后再对照官方内容。

- **01（single/basic）**：$x^2-x-6<0\iff(x-3)(x+2)<0$，两根为 $-2,3$，二次项系数为正，解集为 $(-2,3)$。独立答案：**C**。
- **02（single/standard）**：$x^2-2x+a=(x-1)^2+a-1$，最小值为 $a-1$。$x^2-2x+a<0$ 的解集为空集 $\iff$ 对一切实数 $x$ 有 $x^2-2x+a\ge0\iff a-1\ge0\iff a\ge1$。独立答案：**D**。
- **03（short/standard）**：$x>0,y>0,x+2y=1$。
  - （1）$\frac1x+\frac1y=\left(\frac1x+\frac1y\right)(x+2y)=3+\frac{2y}{x}+\frac{x}{y}\ge3+2\sqrt2$，等号当 $\frac{2y}{x}=\frac{x}{y}$ 即 $x=\sqrt2y$ 时成立，结合 $x+2y=1$ 得 $x=\sqrt2-1$，$y=\frac{2-\sqrt2}{2}$，均为正，等号可取。最小值为 $3+2\sqrt2$。
  - （2）$1=x+2y\ge2\sqrt{2xy}\Rightarrow xy\le\frac18$，等号当 $x=2y=\frac12$，即 $x=\frac12,y=\frac14$ 时成立。最大值为 $\frac18$。独立答案：**（1）$3+2\sqrt2$；（2）$\frac18$**。
- **04（multi/standard）**：A 正确（$a>b>0$，两边同除以 $ab>0$ 得 $\frac1b>\frac1a$）；B 错误（$c=0$ 时 $ac^2=bc^2=0$，严格大于不成立）；C 正确（$a^2+b^2-2ab=(a-b)^2\ge0$ 对任意实数成立）；D 正确（$x<0\Rightarrow-x>0$，$(-x)+\frac1{-x}\ge2\Rightarrow x+\frac1x\le-2$，等号 $x=-1$）。独立答案：**ACD**。
- **05（single/challenge）**：$x^2-(a+1)x+a<0\iff(x-1)(x-a)<0$。
  - $a>1$：解集 $(1,a)$，恰含整数 $2,3$ 而不含 $4$，需 $3<a\le4$；
  - $a=1$：$(x-1)^2<0$，解集为空，不合；
  - $a<1$：解集 $(a,1)$，恰含整数 $-1,0$ 而不含 $-2$，需 $-2\le a<-1$。
  合并得 $a\in[-2,-1)\cup(3,4]$。独立答案：**A**。

## 对照结果

- `qb-v1-gext-math-equations-inequalities-01`：verified。官方答案 C，与独立答案一致；解析以“正确答案：C。”开头，正确因式分解并指出“两根之间”；A 项为 $x^2-x-6>0$ 的解集，B 项把两根误算为 $-3,2$，D 项既错两根又取两根之外，干扰项说明与选项完全对应。无第二正确项。
- `qb-v1-gext-math-equations-inequalities-02`：verified。官方答案 D，与独立答案一致；解析以“正确答案：D。”开头，用配方最小值为 $a-1$ 推出 $a\ge1$，并专门检验端点 $a=1$ 时 $(x-1)^2<0$ 无解，端点处理正确；A、B 项含 $a<1$ 的反例（如 $a=0$ 时 $x^2-2x<0$ 有解）、C 项漏掉 $a=1$ 的说明均准确。
- `qb-v1-gext-math-equations-inequalities-03`：verified。参考答案（1）$3+2\sqrt2$、（2）$\frac18$ 与独立计算一致；关键步骤完整：第（1）问用“乘 $1$”的代换并展开为 $3+\frac{2y}{x}+\frac{x}{y}$、用基本不等式并解出 $x=\sqrt2-1,y=\frac{2-\sqrt2}{2}$ 验证取等；第（2）问对 $x+2y$ 用基本不等式并验证 $x=\frac12,y=\frac14$。评分要点第（1）问 6 分（①2＋②2＋③2）、第（2）问 4 分（①2＋②2），合计 10 分；明确“不验证等号扣 1 分”“其他等价变形同样给分”，可操作。解析“思路/易错点/检验”与参考答案一致，检验中 $(√2+1)+(2+√2)=3+2√2$ 无误。
- `qb-v1-gext-math-equations-inequalities-04`：verified。官方答案 ACD，与独立答案一致；解析以“正确答案：ACD。”开头，A 用同除以 $ab>0$ 证明，B 用 $c=0$ 反例，C 用 $(a-b)^2\ge0$，D 用 $-x>0$ 的基本不等式并说明等号 $x=-1$，四项判断均准确。题干末尾有“（多选）”，三项答案按字母顺序，无第二正确项或歧义。
- `qb-v1-gext-math-equations-inequalities-05`：verified。官方答案 A，与独立答案一致；解析以“正确答案：A。”开头，分 $a>1$、$a=1$、$a<1$ 三类完整讨论，逐一核对端点：$a=4$ 时 $(1,4)$ 含整数 $2,3$（应取），$a=3$ 时 $(1,3)$ 只含 $2$（不取），$a=-2$ 时 $(-2,1)$ 含 $-1,0$（应取），$a=-1$ 时 $(-1,1)$ 只含 $0$（不取），区间写为 $[-2,-1)\cup(3,4]$ 正确；B（漏 $a<1$）、C（漏 $a=4$）、D（误含 $a=-1,3$）的错因与选项逐项吻合。参数讨论层次清晰，符合本点 scope 与 challenge 定位。

### 元数据、格式与校验

- 元数据：`id/categoryId/module/title` 与 `taxonomy-plan.json` 完全一致（模块“集合、逻辑与不等式”）；`level=basic`、`recommended=true` 与基础核心定位相符；`aliases` 5 个、`keyPoints` 5 条；`scope` 所列作差比较与不等式性质、基本不等式及“一正二定三相等”、一元二次不等式与二次方程/函数联系、含参一元二次不等式与整数解均在 01–05 中有对应；`examFocus` 所述等号成立条件、二次项系数符号与端点取舍与 02、03、05 一致；`avoid` 明确排除线性规划、柯西/排序不等式与高次不等式，题库未越界；`v1Links=[]`。未发现 TODO、占位符、外链、图片或禁用词。
- 覆盖度备注（非阻塞）：`keyPoints` 第 5 条提到“利用基本不等式或二次函数解决简单的实际最值问题”，本点 03 考基本不等式最值、05 考二次不等式整数解，未单设带实际情境的应用题；实际情境最值在本组相邻点 `gext-math-zeros-models` 第 05 题出现。这属于 5 题容量下的抽样取舍，不构成范围冲突或元数据错误。
- 题库与格式：顶层字段齐全；5 题 ID 为 `qb-v1-gext-math-equations-inequalities-01` 至 `-05`；01 single/basic、02 single/standard、03 short/standard、04 multi/standard、05 single/challenge；`source=原创`，`tags` 3–4 个；选择题 `reference=""`，03 题 `options=[]`、`answer=[]`、`reference` 以“参考答案：”开头并含“评分要点：”；选择型解析前缀与 `answer` 一致；无图片、外链或答案泄漏。
- 答案目标与分布：本点 targets 为 01=C、02=D、04=ACD、05=A；实际答案 C、D、ACD、A，全部一致；01/02/05 字母互不相同。
- 校验：只读运行 `validate-extension.mjs --only=...（MA-1 七点）` 为 PASS（0 error、0 warning；7/7 点、35 题）。

## 修复与复核

无需修复。5 题均 verified，无 issue。
