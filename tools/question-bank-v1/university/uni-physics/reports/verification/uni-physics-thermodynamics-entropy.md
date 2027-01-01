# 验证记录 · 热力学与熵（uni-physics-thermodynamics-entropy）

- 验证者：w-math-a（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`uni-physics-thermodynamics-entropy`
- 验证对象：`bank/points/uni-physics-thermodynamics-entropy.json`（7745 字节；SHA-256 前 16 位 `4BB73FE6C841F8B8`；文件修改时间 2027-01-01 13:23:44）
- 结论：**通过**（3/3 题 `verified`，无 issue，无需修改）

## 独立求解摘要

先只读题干与选项独立作答（未先看 `answer`/`reference`/`explanation`），数值用 Node 脚本复算后再对照作者答案。符号约定采用知识卡口径：$\Delta U=Q-W$，其中 $Q$ 为系统吸收的热量、$W$ 为系统对外做的功。

- `qb-v1-uni-physics-thermodynamics-entropy-01`：独立答案 **C**。气体放出热量 $300\ \mathrm{J}$，故 $Q=-300\ \mathrm{J}$；对外做功 $200\ \mathrm{J}$，故 $W=+200\ \mathrm{J}$。$\Delta U=Q-W=-300-200=-500\ \mathrm{J}$，即内能减少 $500\ \mathrm{J}$。A（减少 $200\ \mathrm{J}$）只计了功；B（减少 $300\ \mathrm{J}$）只计了放热；D（增加 $500\ \mathrm{J}$）符号错误。
- `qb-v1-uni-physics-thermodynamics-entropy-02`：独立答案 **B**。卡诺热机效率 $\eta_C=1-\frac{T_2}{T_1}=1-\frac{300}{500}=0.40$，每次循环对外做功 $W=\eta_C Q_1=0.40\times1000=400\ \mathrm{J}$。也可由 $\frac{Q_1}{T_1}=\frac{Q_2}{T_2}$ 得 $Q_2=600\ \mathrm{J}$，$W=Q_1-Q_2=400\ \mathrm{J}$。A 的 $250\ \mathrm{J}$ 来自误用 $(T_1-T_2)/(T_1+T_2)=0.25$；C 的 $600\ \mathrm{J}$ 是排放给低温热源的热量 $Q_2$；D 的 $1000\ \mathrm{J}$ 相当于效率 $100\%$，违反热力学第二定律。
- `qb-v1-uni-physics-thermodynamics-entropy-03`：独立结果：
  （1）工作物质经循环回到初态，$\Delta U=0$，净功 $W=Q_1-Q_2=2000-1200=800\ \mathrm{J}$；效率 $\eta=\frac{W}{Q_1}=\frac{800}{2000}=0.40=40\%$。
  （2）相同高、低温热源间的卡诺效率 $\eta_C=1-\frac{T_2}{T_1}=1-\frac{300}{600}=0.50=50\%$；实际效率 $\eta=0.40<\eta_C$，故不是可逆热机，而是不可逆热机。
  （3）热源温度恒定：高温热源放出 $Q_1$，$\Delta S_1=-\frac{Q_1}{T_1}=-\frac{2000}{600}=-\frac{10}{3}\ \mathrm{J/K}\approx-3.33\ \mathrm{J/K}$；低温热源吸收 $Q_2$，$\Delta S_2=+\frac{Q_2}{T_2}=+\frac{1200}{300}=+4.0\ \mathrm{J/K}$；工作物质经历循环回到初态，熵为状态函数，$\Delta S_3=0$。系统总熵变 $\Delta S_{\text{tot}}=-\frac{10}{3}+4.0+0=\frac{2}{3}\ \mathrm{J/K}\approx+0.67\ \mathrm{J/K}>0$，满足熵增原理，并表明该循环不可逆。
  （4）高、低温热源温度不变时，最高理论效率为卡诺效率 $50\%$。实际效率低于该值时，可采取减小不可逆损失的措施：减小摩擦、漏热与涡流等损耗；使吸热、放热过程在尽可能小的温差下进行；使循环尽量接近可逆卡诺循环。固定两热源温度时，效率不能超过 $50\%$。
  Node 复算：$W=800\ \mathrm{J}$、$\eta=0.40$、$\eta_C=0.50$、$\Delta S_1=-3.3333\ \mathrm{J/K}$、$\Delta S_2=+4.0\ \mathrm{J/K}$、$\Delta S_{\text{tot}}=+0.6667\ \mathrm{J/K}$、$\Delta S_{\text{tot}}>0$，与独立结果一致。

## 对照结果

- `qb-v1-uni-physics-thermodynamics-entropy-01`（single/basic）：**verified**。作者答案 C 与独立结果一致；A、B 分别漏掉放热或做功一项，D 为符号错误，三个干扰项均确实错误；解析以“正确答案：C。”开头，明确 $Q=-300\ \mathrm{J}$、$W=+200\ \mathrm{J}$ 及 $\Delta U=-500\ \mathrm{J}$，与答案一致；难度为基础（热力学第一定律单步应用）。
- `qb-v1-uni-physics-thermodynamics-entropy-02`（single/standard）：**verified**。作者答案 B 与独立结果一致；A（$250\ \mathrm{J}$）、C（$600\ \mathrm{J}$，实为 $Q_2$）、D（$1000\ \mathrm{J}$，效率 $100\%$）均确实错误；解析中 $\eta_C=0.40$、$W=400\ \mathrm{J}$、$Q_2=600\ \mathrm{J}$ 及干扰项来源解释与独立计算一致。题干给出高、低温热源温度及吸热量，条件充分、无歧义；卡诺效率与热机效率在本知识点范围内，难度为标准（效率公式加功的计算，1—2 步推理）。
- `qb-v1-uni-physics-thermodynamics-entropy-03`（short/standard）：**verified**。参考答案（1）—（4）与独立解一致，单位（$\mathrm{J}$、$\mathrm{J/K}$）和数值正确（$800\ \mathrm{J}$、$40\%$、$50\%$、$-\frac{10}{3}\ \mathrm{J/K}\approx-3.33\ \mathrm{J/K}$、$+4.0\ \mathrm{J/K}$、$0$、$+\frac{2}{3}\ \mathrm{J/K}\approx+0.67\ \mathrm{J/K}$）；评分要点分点可操作（①净功与效率；②卡诺效率及可逆性判断；③三个对象熵变、总熵变及熵增原理判断；④最高效率与提效措施），等价表述涵盖分数/小数熵变、用总熵变为正判断不可逆、以及“减小不可逆损耗、接近可逆卡诺循环、减小传热温差”等合理措施；解析说明循环 $\Delta U=0$、热源熵变符号、工作物质熵变为零、效率低于卡诺效率与总熵增一致，与参考答案一致。题干明确“经历一个循环后回到初态”“热源温度保持不变”“不计其他热损失”，条件充分、无歧义；内容属于热力学第一定律、卡诺效率、不可逆性与熵增原理，符合本知识点（进阶）范围。

## 格式与规范检查

- 文件为合法 UTF-8 JSON（无 BOM、2 空格缩进），可正常解析；顶层字段 `schemaVersion`、`bankVersion`、`stageId`、`clusterId`、`pointId`、`topic`、`generatedAt` 完整正确；`topic`“热力学与熵”与 `seed_catalog-v3.json` 一致。
- 3 题 ID 为 `qb-v1-uni-physics-thermodynamics-entropy-01/02/03`，`kind/difficulty` 依次为 `single/basic`、`single/standard`、`short/standard`，符合基线。
- 选择题选项恰为 A—D 四项、文本不重复、无“以上都对/都不对”等组合项；答案均恰 1 个字母且属于选项；`reference` 为 `""`；`explanation` 均以“正确答案：X。”开头。简答题 `options:[]`、`answer:[]`，`reference` 含“参考答案”“评分要点”“等价表述”。
- 公式定界符成对（行内 `$...$`、独立 `$$...$$`）；LaTeX 命令（`\frac`、`\Delta`、`\eta`、`\mathrm`、`\times`、`\approx`）均为常用命令；无 `§`、外部链接、图片、代码围栏、`TODO/待补充`、`lh-question`；`tags` 2–4 个，`source` 为“原创”；未发现答案泄漏、否定式设问或题干/选项重复。
- 本点单选答案字母为 **C、B**（4 个物理点合计 A/B/C/D 各 2 题）；验证者自写的只读 Node 结构检查对 4 个物理点共 12 题结果为 0 error、0 warning（未运行共享校验器）。
- 知识点归属检查：01 热力学第一定律；02 卡诺热机效率与做功；03 循环净功与效率、卡诺效率比较、热源与工作物质熵变、熵增原理及提效措施，均在本知识点“热力学与熵”知识卡范围内，未超纲。

## 备注（非阻塞）

第（4）问以“保持高、低温热源温度不变”为前提，参考答案给出减小不可逆损失、使循环接近可逆卡诺循环等措施，并明确固定热源温度下效率不能超过 $50\%$；这与题干前提一致。若允许改变热源温度（提高 $T_1$ 或降低 $T_2$）则属于另一情形，不影响本题在给定前提下的答案与评分。

## 修复与复核

未发现 issue，无需作者修改；`qb-v1-uni-physics-thermodynamics-entropy-01/02/03` 均为 `verified`。若后续 `bank/points/uni-physics-thermodynamics-entropy.json` 内容发生变更，应重新核对并更新本记录。
