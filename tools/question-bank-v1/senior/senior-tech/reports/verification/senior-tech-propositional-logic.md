# 验证记录 · 命题逻辑与真值表（senior-tech-propositional-logic）

- 验证者：verify-tech
- 日期：2027-01-01
- 结论：通过（3/3 题 verified；未发现答案错误、多解、条件不足、超纲、解析不一致或格式问题）

## 独立求解摘要

验证方法：先用只读脚本仅提取 `prompt` 与 `options`（简答题仅提取 `prompt`），遮住 `answer`、`reference`、`explanation` 完成独立求解并列出真值表，再用脚本复核；之后才读取完整 JSON 对照。

- `qb-v1-senior-tech-propositional-logic-01`：已知 $p$ 真、$q$ 假，逐项求真值：

  | 选项 | 复合命题 | 代入 $p=T,q=F$ | 真值 |
  |---|---|---|---|
  | A | $p\to q$ | $T\to F$ | 假 |
  | B | $p\land q$ | $T\land F$ | 假 |
  | C | $\neg q\to p$ | $T\to T$ | **真** |
  | D | $\neg p\lor q$ | $F\lor F$ | 假 |

  唯一为真的是 **C**。脚本复核结果一致。

- `qb-v1-senior-tech-propositional-logic-02`：逐一检验四种推理形式，真值表如下（“前提全真”指该形式列出的两个前提都为真；只要存在前提全真而结论为假的行，即无效）：

  | $p$ | $q$ | $p\to q$ | $\neg p$ | $\neg q$ | A：$p\to q,\neg q\Rightarrow\neg p$ | B：$p\to q,q\Rightarrow p$ | C：$p\to q,\neg p\Rightarrow\neg q$ | D：$p\to q,p\Rightarrow\neg q$ |
  |---|---|---|---|---|---|---|---|---|
  | T | T | T | F | F | 前提不全真 | 前提全真，结论真 | 前提不全真 | 前提全真，结论假（反例） |
  | T | F | F | F | T | 前提不全真 | 前提不全真 | 前提不全真 | 前提不全真 |
  | F | T | T | T | F | 前提不全真 | 前提全真，结论假（反例） | 前提全真，结论假（反例） | 前提不全真 |
  | F | F | T | T | T | 前提全真，结论真 | 前提不全真 | 前提全真，结论真 | 前提不全真 |

  只有 A（否定后件式 / 逆否推理：$p\to q,\neg q\models\neg p$）不存在反例；B 在 $(p,q)=(F,T)$ 有反例（肯定后件），C 在 $(F,T)$ 有反例（否定前件），D 在 $(T,T)$ 有反例。独立答案为 **A**。

- `qb-v1-senior-tech-propositional-logic-03`：
  - （1）独立列出真值表：

    | $p$ | $q$ | $p\land q$ | $\neg(p\land q)$ | $\neg p$ | $\neg q$ | $\neg p\lor\neg q$ |
    |---|---|---|---|---|---|---|
    | T | T | T | F | F | F | F |
    | T | F | F | T | F | T | T |
    | F | T | F | T | T | F | T |
    | F | F | F | T | T | T | T |

    $\neg(p\land q)$ 与 $\neg p\lor\neg q$ 两列在四行中真值完全相同，故二者**逻辑等价**（德摩根律之一）。
  - （2）对推理“$p$ 或 $q$；非 $p$；所以 $q$”列真值表（按知识卡，“或”为只要一真即为真，即相容或 $p\lor q$）：

    | $p$ | $q$ | $p\lor q$ | $\neg p$ | $q$（结论） |
    |---|---|---|---|---|
    | T | T | T | F | T |
    | T | F | T | F | F |
    | F | T | T | T | T |
    | F | F | F | T | F |

    两个前提同时为真的只有 $(p,q)=(F,T)$ 这一行，此时结论 $q=T$；不存在“前提全真而结论为假”的情况，因此推理**有效**（否定肯定式 / 析取三段论）。

## 对照结果

- `qb-v1-senior-tech-propositional-logic-01`：verified。独立答案 C 与 `answer=["C"]` 一致；A 为 $T\to F$ 假、B 为 $T\land F$ 假、D 为 $F\lor F$ 假，三项均确实错误，无第二项成立。`explanation` 以“正确答案：C。”开头，逐项给出 A/B/D 的真值判断，与答案一致；题干条件充分、自包含，难度 `basic` 与 01 基础单选相符；内容属本知识点。
- `qb-v1-senior-tech-propositional-logic-02`：verified。独立真值表检验结果与 `answer=["A"]` 一致；A 是否定后件式的有效形式，B、C、D 分别在 $(F,T)$、$(F,T)$、$(T,T)$ 存在前提全真而结论为假的反例，均无效且无歧义。`explanation` 正确解释 A 的有效性，并用“今天没下雨但地面因洒水而湿”等反例说明 B、C，用 $p$ 真 $q$ 真说明 D；与答案一致。题干明确问“形式有效”，不涉及前提事实真假，条件充分；难度 `standard` 与 02 标准单选相符。
- `qb-v1-senior-tech-propositional-logic-03`：verified。独立真值表与 `reference` 中的两张表逐格一致：第一张表四行、七列全部正确，等价判断正确；第二张表四行正确，只有 $(F,T)$ 行使两前提全真且结论为真，有效性结论“有效”正确。`reference` 覆盖两问，满分 10 分的评分要点为 ①4 分（真值表 3 + 等价判断 1）+ ②5 分（真值 3 + 说明 2）+ ③1 分（结论），可操作；明确接受 1/0 或其他一致记号，并接受等价推导但要求有真值表或等值推导支持。`explanation` 与参考答案一致，指出“把 $\neg(p\land q)$ 误写成 $\neg p\land\neg q$”“把 $\neg p\lor\neg q$ 误认为与 $\neg(p\lor q)$ 等价”等典型错误。难度 `standard`、题型 `short` 符合 03 标准简答基线。

### 格式与合规检查（本知识点）

- 只读结构校验（未加 `--write`）：**PASS（0 error，0 warning）**；知识点覆盖 5/5，题目 15 题（single 10 / multi 0 / short 5；basic 5 / standard 10 / challenge 0）；全科单选答案分布 A 3 / B 3 / C 2 / D 2，与要求一致。
- 本文件 3 题依次为 `single/basic`、`single/standard`、`short/standard`；选项恰为 A–D 四项且文本不重复（简答 `options=[]`）；单选 `answer` 恰 1 项且属于选项，简答 `answer=[]`、`reference` 非空并含参考答案与评分要点。
- ID 均为 `qb-v1-senior-tech-propositional-logic-NN`，与文件名、`pointId`、`topic` 一致；`stageId=senior`、`clusterId=senior-tech`、`generatedAt=2027-01-01`；JSON 可解析。
- LaTeX/JSON 转义正确：`\to`、`\land`、`\lor`、`\neg` 等命令在 JSON 源文件中正确转义，解析后公式合法；全部字段 `$` 均成对（01、02 题干各 2 对，03 题干 10 对，选项、解析与参考答案中的公式均通过逐字段奇偶检查）；无 `§`、`\(...\)`、`\[...\]`、代码围栏；真值表使用规范 Markdown 表格，未出现外部图片或链接。
- 无 `lh-question`、TODO/待补充/占位符；题干与选项无“正确答案”等答案泄漏；未使用“以上都对/都不对”类选项。
- `source` 均为“原创”；题目与情境为自编，未发现照搬外部题目或引用痕迹。
- 未修改 `bank/`、`points/`、`_shared/` 或其他任何文件。

## 修复与复核

无需修复。3 题均为 verified，无待修复问题，无待复核项。
