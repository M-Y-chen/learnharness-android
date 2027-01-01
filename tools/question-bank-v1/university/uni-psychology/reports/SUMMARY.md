# 大学-心理学（uni-psychology）题库 v1 交接总结

- 学段 / 星系：大学 / 心理学（`university` / `uni-psychology`）
- 覆盖知识点：**5/5**；题目数：**15**（single 10 / multi 0 / short 5；basic 5 / standard 10 / challenge 0）
- 校验：**0 error / 0 warning**（见 [VALIDATION.md](VALIDATION.md)；[bank/uni-psychology.json](../bank/uni-psychology.json) 由校验器生成）
- 独立验证：**5/5 点、15/15 题 verified**；issue 0 个；无需返修，修改闭环无待办
- 单选答案字母分布：A 3 / B 3 / C 2 / D 2
- 未解决问题：无
- 口径说明：按默认口径每点 3 道基线题（01 基础单选、02 标准单选、03 标准简答），本轮未追加 multi/challenge；全部原创；`generatedAt` 统一为 `2027-01-01`

## 知识点覆盖

| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |
|---|---|---|---:|---|---|---|
| 1 | 注意与知觉 | `uni-psychology-attention-perception` | 3 | w-psych | w-biology | 3/3 verified |
| 2 | 认知发展理论 | `uni-psychology-cognitive-development` | 3 | w-psych | w-biology | 3/3 verified |
| 3 | 社会影响与从众 | `uni-psychology-social-influence` | 3 | w-psych | w-biology | 3/3 verified |
| 4 | 心理学研究方法 | `uni-psychology-research-methods` | 3 | w-psych | w-biology | 3/3 verified |
| 5 | 认知负荷 | `learning-cognitive-load` | 3 | w-psych | w-biology | 3/3 verified |

## 独立验证与质量结论

- 写手与验证者完全分离：5 个点均由未参与写作的 w-biology 独立验证；验证者先盲解再对照答案，逐题核对答案唯一性、干扰项错因、简答评分要点、解析一致性、知识点归属、难度与格式；验证前后核对 5 个题目文件哈希一致。
- 验证覆盖全部 10 道单选与 5 道简答；逐点记录见 `reports/verification/`。
- 全部记录结论为“通过（3/3 题 verified，无 issue）”。非阻塞备注（不构成 issue、不影响入库）：心理学研究方法 03 参考答案的假设示例写“边听音乐边学习的大学生”，而样本为“某大学一年级学生”；参考答案第（5）问已明确不能直接推广到所有大学生，且等价表述接受更具体的可检验假设，验证记录列为非阻塞观察（不要求修改）；认知发展、社会影响、认知负荷、心理学研究方法 03 题为 4–5 小问的综合简答，均属 standard 应用，难度符合基线。

## 修改闭环

独立验证未发现答案错误、多解、歧义、超纲、解析矛盾或格式问题，无需转写手修改；无返修或二次复核项。验证记录均基于当前 `bank/points/` 最终内容。

## 文件清单

- 题目文件（权威数据）：`bank/points/` 下 5 个 JSON，对应上表 5 个 `pointId`
- 工作区汇总：`bank/uni-psychology.json`（校验器生成）
- 校验报告：[VALIDATION.md](VALIDATION.md)
- 独立验证记录（5 份）：[uni-psychology-attention-perception.md](verification/uni-psychology-attention-perception.md)、[uni-psychology-cognitive-development.md](verification/uni-psychology-cognitive-development.md)、[uni-psychology-social-influence.md](verification/uni-psychology-social-influence.md)、[uni-psychology-research-methods.md](verification/uni-psychology-research-methods.md)、[learning-cognitive-load.md](verification/learning-cognitive-load.md)
- 交接总结：`reports/SUMMARY.md`（本文件）
