# 验证记录 · 电路分析（uni-physics-circuit-analysis）

- 验证者：w-math-a（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`uni-physics-circuit-analysis`
- 验证对象：`bank/points/uni-physics-circuit-analysis.json`（6992 字节；SHA-256 前 16 位 `0148AD26B8179281`；文件修改时间 2027-01-01 13:23:27）
- 结论：**通过**（3/3 题 `verified`，无 issue，无需修改）

## 独立求解摘要

先只读题干与选项独立作答（未先看 `answer`/`reference`/`explanation`），全部电流、电压与功率用 Node 脚本复算后再对照作者答案。

- `qb-v1-uni-physics-circuit-analysis-01`：独立答案 **A**。两电阻并联：$\frac{1}{R}=\frac{1}{6}+\frac{1}{3}=\frac{1}{2}$，得 $R=2\ \Omega$；或 $R=\frac{6\times3}{6+3}=2\ \Omega$。B（$3\ \Omega$）是其中一支路电阻；C（$4.5\ \Omega$）是两阻值的算术平均；D（$9\ \Omega$）是串联等效值，均错误。
- `qb-v1-uni-physics-circuit-analysis-02`：独立答案 **C**。$R_2$ 与 $R_3$ 并联：$R_{23}=\frac{6\times3}{6+3}=2\ \Omega$；与 $R_1$ 串联后总电阻 $R_{\text{总}}=R_1+R_{23}=2+2=4\ \Omega$；内阻可忽略，干路电流 $I=\frac{12}{4}=3\ \mathrm{A}$，这也是通过 $R_1$ 的电流。干扰项核对：并联部分电压 $U_{23}=IR_{23}=3\times2=6\ \mathrm{V}$，故通过 $R_2$ 的电流为 $6/6=1\ \mathrm{A}$，通过 $R_3$ 的电流为 $6/3=2\ \mathrm{A}$，分别对应 A、B；D 的 $6\ \mathrm{A}=12/2$ 是忽略 $R_1$ 的结果，均错误。Node 复算：$R_{23}=2\ \Omega$、$R_{\text{总}}=4\ \Omega$、$I=3\ \mathrm{A}$。
- `qb-v1-uni-physics-circuit-analysis-03`：独立结果：
  （1）$R_1$、$R_2$ 并联：$R_{12}=\frac{6.0\times3.0}{6.0+3.0}=2.0\ \Omega$；外电路等效电阻 $R_{\text{ext}}=R_{12}+R_3=2.0+1.0=3.0\ \Omega$。
  （2）计入内阻后的总电阻 $R_{\text{总}}=R_{\text{ext}}+r=3.0+1.0=4.0\ \Omega$；干路电流 $I=\frac{E}{R_{\text{总}}}=\frac{12}{4.0}=3.0\ \mathrm{A}$；路端电压 $U=E-Ir=12-3.0\times1.0=9.0\ \mathrm{V}$（也等于 $IR_{\text{ext}}=3.0\times3.0=9.0\ \mathrm{V}$）。
  （3）并联部分电压 $U_{12}=IR_{12}=3.0\times2.0=6.0\ \mathrm{V}$（或 $U-IR_3=9.0-3.0=6.0\ \mathrm{V}$）；$I_1=\frac{U_{12}}{R_1}=\frac{6.0}{6.0}=1.0\ \mathrm{A}$，$I_2=\frac{U_{12}}{R_2}=\frac{6.0}{3.0}=2.0\ \mathrm{A}$；核对 $I_1+I_2=3.0\ \mathrm{A}=I$。
  （4）电源总功率 $P_{\text{总}}=EI=12\times3.0=36\ \mathrm{W}$；输出功率 $P_{\text{出}}=UI=9.0\times3.0=27\ \mathrm{W}$；内阻消耗功率 $P_r=I^2r=3.0^2\times1.0=9.0\ \mathrm{W}$；$P_{\text{出}}+P_r=27+9.0=36\ \mathrm{W}=P_{\text{总}}$，功率平衡。另核对电阻功率：$P_1=I_1^2R_1=6.0\ \mathrm{W}$、$P_2=I_2^2R_2=12\ \mathrm{W}$、$P_3=I^2R_3=9.0\ \mathrm{W}$，合计 $27\ \mathrm{W}=P_{\text{出}}$。
  Node 复算与以上数值全部一致：$R_{12}=2$、$R_{\text{ext}}=3$、$R_{\text{总}}=4\ \Omega$，$I=3\ \mathrm{A}$、$U=9\ \mathrm{V}$、$U_{12}=6\ \mathrm{V}$、$I_1=1\ \mathrm{A}$、$I_2=2\ \mathrm{A}$，$P_{\text{总}}=36\ \mathrm{W}$、$P_{\text{出}}=27\ \mathrm{W}$、$P_r=9\ \mathrm{W}$，电阻功率合计 $27\ \mathrm{W}$。

## 对照结果

- `qb-v1-uni-physics-circuit-analysis-01`（single/basic）：**verified**。作者答案 A 与独立结果一致；B、C、D 分别为单支路值、算术平均值、串联值，三个干扰项均确实错误；解析以“正确答案：A。”开头，写出并联公式、结果及干扰项来源，与答案一致；难度为基础（单步等效电阻计算）。
- `qb-v1-uni-physics-circuit-analysis-02`（single/standard）：**verified**。作者答案 C 与独立结果一致；A（$1\ \mathrm{A}$）与 B（$2\ \mathrm{A}$）分别是通过 $R_2$、$R_3$ 的支路电流，不是通过串联电阻 $R_1$ 的电流；D（$6\ \mathrm{A}$）是漏掉 $R_1$ 的错误结果，均确实错误。解析中“通过 $R_2$ 的电流为 $1\ \mathrm{A}$（A 项），通过 $R_3$ 的电流为 $2\ \mathrm{A}$（B 项）”只是说明两个干扰项数值的来源，与“通过 $R_1$ 的电流为 $3\ \mathrm{A}$（C 项）”不矛盾，解析内部一致。题干“内阻可忽略”“导线电阻不计”使条件充分，无歧义；难度为标准（并联等效、串联求总电阻、欧姆定律，1—2 步推理）。
- `qb-v1-uni-physics-circuit-analysis-03`（short/standard）：**verified**。参考答案（1）—（4）与独立解一致，单位正确（$\Omega$、$\mathrm{A}$、$\mathrm{V}$、$\mathrm{W}$）；评分要点按 2+2+2+2+1 分设置，分点可操作（含漏内阻的部分分、仅求出一支路电流的部分分、功率平衡检验分），等价表述涵盖 $U=IR_{\text{ext}}$ 与 $U=E-Ir$、分流法以及多种功率公式；解析强调内阻串入、路端电压不等于电动势、并联支路同压、功率平衡，与参考答案一致。题干明确给出 $E$、$r$ 及各电阻阻值及连接方式，自包含、无歧义；内容属于混联电路化简、欧姆定律、功率平衡与过载检查（知识卡明确要求检查功率是否平衡），未超纲。

## 格式与规范检查

- 文件为合法 UTF-8 JSON（无 BOM、2 空格缩进），可正常解析；顶层字段 `schemaVersion`、`bankVersion`、`stageId`、`clusterId`、`pointId`、`topic`、`generatedAt` 完整正确；`topic`“电路分析”与 `seed_catalog-v3.json` 一致。
- 3 题 ID 为 `qb-v1-uni-physics-circuit-analysis-01/02/03`，`kind/difficulty` 依次为 `single/basic`、`single/standard`、`short/standard`，符合基线。
- 选择题选项恰为 A—D 四项、文本不重复、无“以上都对/都不对”等组合项；答案均恰 1 个字母且属于选项；`reference` 为 `""`；`explanation` 均以“正确答案：X。”开头。简答题 `options:[]`、`answer:[]`，`reference` 含“参考答案”“评分要点”“等价表述”。
- 公式定界符成对（行内 `$...$`、独立 `$$...$$`）；LaTeX 命令（`\frac`、`\Omega`、`\mathrm`、`\times`）均为常用命令；无 `§`、外部链接、图片、代码围栏、`TODO/待补充`、`lh-question`；`tags` 2–4 个，`source` 为“原创”；未发现答案泄漏、否定式设问或题干/选项重复。
- 本点单选答案字母为 **A、C**（4 个物理点合计 A/B/C/D 各 2 题）；验证者自写的只读 Node 结构检查对 4 个物理点共 12 题结果为 0 error、0 warning（未运行共享校验器）。
- 知识点归属检查：01 并联等效电阻；02 混联电路等效与欧姆定律；03 含内阻混联电路、路端电压、支路电流与功率平衡，均在本知识点“电路分析”知识卡范围内（串并联、混联逐步等效、功率平衡检查）。

## 修复与复核

未发现 issue，无需作者修改；`qb-v1-uni-physics-circuit-analysis-01/02/03` 均为 `verified`。若后续 `bank/points/uni-physics-circuit-analysis.json` 内容发生变更，应重新核对并更新本记录。
