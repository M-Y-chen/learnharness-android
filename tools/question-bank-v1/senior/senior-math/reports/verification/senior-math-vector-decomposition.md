# 验证记录 · 平面向量的分解（senior-math-vector-decomposition）

- 验证者：verify-math
- 日期：2027-01-01
- 结论：通过（3/3 题 verified，无 issue）

## 独立求解摘要

验证者未参与本点写作。以下答案与关键步骤均在查看 `answer`、`reference`、`explanation` 之前独立得到，随后用 Node 脚本做坐标与系数复核。

- **01**：平面向量基本定理要求两个向量不共线（零向量与任意向量共线，也不能作基底）。A“都是单位向量”不充分：两个同向单位向量共线，不能作基底；B“方向相同”必共线；D“至少有一个是零向量”也必共线；C“不共线”恰为充要条件。我独立选 **C**。
- **02**：取 $A$ 为原点，则 $B=\vec a$，$C=\vec b$。$D$ 为 $BC$ 中点，故 $\vec{AD}=\frac{\vec a+\vec b}{2}$；$E$ 为 $AD$ 中点，故 $\vec{AE}=\frac{\vec{AD}}{2}=\frac{\vec a+\vec b}{4}$。于是 $\vec{BE}=\vec{AE}-\vec{AB}=\frac{\vec a+\vec b}{4}-\vec a=-\frac{3}{4}\vec a+\frac{1}{4}\vec b$。其余选项：A 为 $\vec{AE}$；B 为 $\vec{EB}=-\vec{BE}$；C 为 $\vec{BD}=\frac{1}{2}\vec{BC}$。我独立选 **D**。另取一般非退化三角形 $A=(0.3,-0.2)$、$B=(2.1,1.4)$、$C=(-0.7,2.2)$ 数值复核：$D=(0.7,1.8)$、$E=(0.5,0.8)$、$\vec{BE}=(-1.6,-0.6)$，在基底 $\vec a=(1.8,1.6)$、$\vec b=(-1.0,2.4)$ 下系数为 $(-0.75,0.25)$，只与 D 匹配（选项 A、B、C 的系数分别为 $(\frac14,\frac14)$、$(\frac34,-\frac14)$、$(-\frac12,\frac12)$）。
- **03**：
  - （1）在基底 $\vec e_1,\vec e_2$ 下，$\vec a=(2,1)$、$\vec b=(1,-3)$，系数行列式 $2\times(-3)-1\times1=-7\neq0$，故 $\vec a,\vec b$ 不共线，能作为基底。也可设 $\vec a=\lambda\vec b$，得 $2=\lambda$ 且 $1=-3\lambda$，矛盾。
  - （2）设 $\vec c=x\vec a+y\vec b$，则 $(2x+y)\vec e_1+(x-3y)\vec e_2=7\vec e_1-7\vec e_2$，由分解唯一性得 $2x+y=7$、$x-3y=-7$，解得 $x=2$、$y=3$，即 $\vec c=2\vec a+3\vec b$。回代：$2(2\vec e_1+\vec e_2)+3(\vec e_1-3\vec e_2)=7\vec e_1-7\vec e_2$，核验成立。
  - （3）$\vec d=k\vec a+\vec b=(2k+1)\vec e_1+(k-3)\vec e_2$，$\vec a-\vec b=\vec e_1+4\vec e_2$。共线条件为 $(2k+1)\cdot4-(k-3)\cdot1=0$，即 $7k+7=0$，得 $k=-1$。此时 $\vec d=-\vec e_1-4\vec e_2=-(\vec a-\vec b)$，确实共线。也可在基底 $\{\vec a,\vec b\}$ 下比较：$\vec d$ 的系数为 $(k,1)$，$\vec a-\vec b$ 的系数为 $(1,-1)$，共线需 $k\cdot(-1)-1\cdot1=0$，同样得 $k=-1$。我得到 $k=-1$。

## 对照结果

- `qb-v1-senior-math-vector-decomposition-01`：**verified**。`answer=["C"]`，与独立结果一致。解析准确表述平面向量基本定理（不共线两向量可作基底、表示唯一），并逐一说明 A（单位向量可能同向共线）、B（同向即共线）、D（含零向量必共线）为何错误；无“也算对”的干扰项。基础单选，直接考查基底条件，符合 01 基线；与知识卡“基底必须不共线，零向量不能单独充当基底”一致，归属准确。
- `qb-v1-senior-math-vector-decomposition-02`：**verified**。`answer=["D"]`，与独立结果一致。解析先求 $\vec{AE}=\frac14\vec a+\frac14\vec b$，再减 $\vec{AB}$ 得 $-\frac34\vec a+\frac14\vec b$，推导与结论一致；A 为 $\vec{AE}$、B 为 $\vec{EB}$、C 为 $\vec{BD}=\frac12\vec{BC}$ 的错因判断均经坐标复核成立。标准单选，需两次中点关系与一次向量减法，符合 02 基线；考点为用基底线性表示向量，归属准确。
- `qb-v1-senior-math-vector-decomposition-03`：**verified**。参考答案（1）能，理由充分（反证得 $2=\lambda$ 与 $1=-3\lambda$ 矛盾，等价于行列式 $-7\neq0$）；（2）$\vec c=2\vec a+3\vec b$；（3）$k=-1$，均与独立结果一致。评分要点三问共 $10$ 分（$2+4+4$），每一步可操作；解析给出的“反证/行列式、待定系数、共线设 $t$ 后比较系数”与参考答案一致，易错点（把 $\vec e_1,\vec e_2$ 的系数直接当作 $\vec a,\vec b$ 的系数、忽略不共线前提、漏检验）均贴合本题。第（3）问先说明 $\vec a-\vec b\neq0$（$\vec a-\vec b=\vec e_1+4\vec e_2\neq0$），再设 $\vec d=t(\vec a-\vec b)$，无零向量退化情形；$k=-1$ 唯一且回代成立。标准简答，三问均属基底判断、向量分解、共线条件，归属准确。

补充核查：

- 元数据与基线：`schemaVersion=1`、`bankVersion=v1`、`stageId=senior`、`clusterId=senior-math`、`pointId`/`topic` 与知识卡一致，`generatedAt=2027-01-01`；共 3 题，01 为 `single/basic`、02 为 `single/standard`、03 为 `short/standard`。
- ID/选项/答案：三个 ID 均为 `qb-v1-senior-math-vector-decomposition-NN`，全库唯一；单选选项恰为 A–D、文本不重复、`answer` 恰含一个选项字母；简答 `options=[]`、`answer=[]`、`reference` 非空。
- 解析：两道单选解析均以“正确答案：字母。”开头且与 `answer` 一致，逐项解释了其余三个干扰项；简答 `explanation` 与 `reference` 无矛盾，未引入无关知识。
- 公式与转义：JSON 可解析；`prompt/options/reference/explanation` 中 `$` 均成对（本点共 188 个 `$`，无 `$$`、无 `\(...\)`/`\[...\]`、无 `§`）；花括号平衡；LaTeX 命令仅 `\vec`、`\triangle`、`\frac`、`\lambda`、`\neq` 等常见命令；原始 JSON 的反斜杠正确双写。
- 自包含与合规：题干/选项不依赖图片或外部资料，无外部链接、二维码、图片；无“以上都对/以上都不对”类选项；无 `TODO`、`待补充`、`PLACEHOLDER`、`lh-question` 等占位或协议文本；题干与选项未泄漏答案。
- 原创性：`source` 均为“原创”；抽样网络关键词检索未发现与本题数值/设问完全一致的公开题，且无外部引用或图片。检索为辅助手段，不能绝对排除偶然雷同；从命题结构看属于常规题型的独立参数化命制（基底判断、中点分解、待定系数与共线条件），未见整题复制证据。
- 只读结构校验：运行 `node F:\Study\qingxue-work\question-bank-v1\_shared\tools\validate-bank.mjs F:\Study\qingxue-work\question-bank-v1\senior\senior-math`（未加 `--write` 参数）→ PASS，0 error / 0 warning；全工作区 4/4 知识点、12 题，单选答案分布 A 2 / B 2 / C 2 / D 2（本点 C、D 各 1）。

## 修复与复核

无需修复。本点 3 题均未发现答案错误、多解或歧义、条件不足、超纲、解析与答案不一致、格式或原创性问题；结论为通过。
