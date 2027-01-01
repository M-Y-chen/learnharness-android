# 验证记录 · 应力与应变（uni-physics-stress-strain）

- 验证者：w-math-a（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`uni-physics-stress-strain`
- 验证对象：`bank/points/uni-physics-stress-strain.json`（8016 字节；SHA-256 前 16 位 `5564705EE9A04842`；文件修改时间 2027-01-01 13:23:36）
- 结论：**通过**（3/3 题 `verified`，无 issue，无需修改）

## 独立求解摘要

先只读题干与选项独立作答（未先看 `answer`/`reference`/`explanation`），数值题用 Node 脚本复算（含单位换算与另一组质量/长度复核）后再对照作者答案。

- `qb-v1-uni-physics-stress-strain-01`：独立答案 **D**。典型韧性金属拉伸曲线依次为线弹性、屈服、强化与颈缩阶段；屈服强度是材料开始明显塑性变形时对应的应力。A 抗拉强度是强化阶段的最大应力（曲线最高点附近）；B 弹性模量是线弹性阶段正应力与正应变之比，反映抵抗弹性变形的能力；C 切变模量是切应力与切应变之比，反映抵抗切变变形的能力；三者均不是“开始明显塑性变形”的强度指标。
- `qb-v1-uni-physics-stress-strain-02`：独立答案 **A**。纯弯曲时横截面上正应力沿高度线性分布，中性轴处为零，距中性轴越远正应力（绝对值）越大，最大值在上下边缘；在截面面积和材料相同条件下，把材料布置在远离中性轴处可增大截面惯性矩与抗弯截面系数，提高抗弯能力。B 说中性轴处最大且主张材料靠近中性轴，均错；C 说均匀分布且抗弯能力与布置无关，错；D 说离中性轴越远正应力越小，与线性分布相反（其后半句“远离中性轴有利”虽对，但整句错误）。
- `qb-v1-uni-physics-stress-strain-03`：独立结果：
  横截面积 $A=\frac{\pi d^2}{4}\approx\frac{3.14\times(0.020\ \mathrm{m})^2}{4}=3.14\times10^{-4}\ \mathrm{m^2}$。
  （1）$\sigma=\frac{F}{A}=\frac{6.28\times10^4\ \mathrm{N}}{3.14\times10^{-4}\ \mathrm{m^2}}=2.0\times10^8\ \mathrm{Pa}=200\ \mathrm{MPa}$；$200\ \mathrm{MPa}<250\ \mathrm{MPa}$，未超过屈服强度。
  （2）$\varepsilon=\frac{\sigma}{E}=\frac{2.0\times10^8\ \mathrm{Pa}}{2.0\times10^{11}\ \mathrm{Pa}}=1.0\times10^{-3}$；$\Delta L=\varepsilon L=1.0\times10^{-3}\times2.0\ \mathrm{m}=2.0\times10^{-3}\ \mathrm{m}=2.0\ \mathrm{mm}$。
  （3）强度满足：$\sigma=200\ \mathrm{MPa}<250\ \mathrm{MPa}$；刚度不满足：$\Delta L=2.0\ \mathrm{mm}>[\Delta L]=1.5\ \mathrm{mm}$。故满足强度要求但不满足刚度要求。
  （4）杆长缩短为 $L'=1.0\ \mathrm{m}$，其他条件不变：横截面积、拉力、弹性模量均不变，故 $\sigma$ 仍为 $200\ \mathrm{MPa}$，$\varepsilon$ 仍为 $1.0\times10^{-3}$；$\Delta L'=\varepsilon L'=1.0\times10^{-3}\times1.0\ \mathrm{m}=1.0\ \mathrm{mm}<1.5\ \mathrm{mm}$，满足刚度要求（强度仍满足）。
  Node 复算：$A=3.14\times10^{-4}\ \mathrm{m^2}$，$\sigma=200\ \mathrm{MPa}$，$\varepsilon=1.0\times10^{-3}$，$\Delta L=2.0\ \mathrm{mm}$，$L'=1.0\ \mathrm{m}$ 时 $\Delta L'=1.0\ \mathrm{mm}$；与独立结果一致。作为量级交叉检查，用未截断的 $\pi$ 计算得 $\sigma\approx199.9\ \mathrm{MPa}$、$\Delta L\approx2.0\ \mathrm{mm}$，与题干约定“取 $\pi\approx3.14$”下的 $200\ \mathrm{MPa}$、$2.0\ \mathrm{mm}$ 一致。

## 对照结果

- `qb-v1-uni-physics-stress-strain-01`（single/basic）：**verified**。作者答案 D 与独立结果一致；A、B、C 分别对应抗拉强度、弹性模量、切变模量，均不标志明显塑性变形的开始，确实错误；解析以“正确答案：D。”开头，正确区分强度指标与刚度指标及各阶段含义，与答案一致；难度为基础概念回忆。
- `qb-v1-uni-physics-stress-strain-02`（single/standard）：**verified**。作者答案 A 与独立结果一致；B、C、D 在应力分布或措施上存在明确错误，A 为唯一正确项。题干“承受纯弯曲的均质矩形截面梁”给出弯曲正应力规律，并以“截面面积和材料相同”为条件讨论提高抗弯能力的措施，与知识卡“应力沿高度线性分布、离中性轴越远应力越大、宜把材料布置在远离中性轴处”的表述一致；A 的分布描述与措施均正确，无歧义；难度为标准（理解与应用，需把分布规律与截面布置联系起来）。
- `qb-v1-uni-physics-stress-strain-03`（short/standard）：**verified**。参考答案（1）—（4）与独立解完全一致，单位与有效数字正确（$3.14\times10^{-4}\ \mathrm{m^2}$、$200\ \mathrm{MPa}$、$1.0\times10^{-3}$、$2.0\ \mathrm{mm}$、$1.0\ \mathrm{mm}$）；评分要点分点可操作（含直径/拉力单位换算、强度与刚度分别判断、第（4）问“应力应变与杆长无关、伸长量与杆长成正比”的说明），等价表述涵盖直接用 $\Delta L=\frac{FL}{EA}$、用 $\mathrm{Pa}$ 或 $\mathrm{MPa}$、以及“强度满足但刚度不满足，不满足全部设计要求”的答法；解析指出单位换算、强度≠刚度、误认为杆长影响应力应变等易错点，与答案一致。题干给出 $d$、$L$、$F$、$E$、$\sigma_s$、$\pi$ 近似值、许用伸长量及两条判据，条件充分、无歧义；内容属于正应力、正应变、胡克定律、强度与刚度校核，符合知识卡范围。

## 格式与规范检查

- 文件为合法 UTF-8 JSON（无 BOM、2 空格缩进），可正常解析；顶层字段 `schemaVersion`、`bankVersion`、`stageId`、`clusterId`、`pointId`、`topic`、`generatedAt` 完整正确；`topic`“应力与应变”与 `seed_catalog-v3.json` 一致。
- 3 题 ID 为 `qb-v1-uni-physics-stress-strain-01/02/03`，`kind/difficulty` 依次为 `single/basic`、`single/standard`、`short/standard`，符合基线。
- 选择题选项恰为 A—D 四项、文本不重复、无“以上都对/都不对”等组合项；答案均恰 1 个字母且属于选项；`reference` 为 `""`；`explanation` 均以“正确答案：X。”开头。简答题 `options:[]`、`answer:[]`，`reference` 含“参考答案”“评分要点”“等价表述”。
- 公式定界符成对（行内 `$...$`、独立 `$$...$$`）；LaTeX 命令（`\frac`、`\pi`、`\sigma`、`\varepsilon`、`\mathrm`、`\times`、`\approx`、`\Delta`）均为常用命令；无 `§`、外部链接、图片、代码围栏、`TODO/待补充`、`lh-question`；`tags` 2–4 个，`source` 为“原创”；未发现答案泄漏、否定式设问或题干/选项重复。
- 本点单选答案字母为 **D、A**（4 个物理点合计 A/B/C/D 各 2 题）；验证者自写的只读 Node 结构检查对 4 个物理点共 12 题结果为 0 error、0 warning（未运行共享校验器）。
- 知识点归属检查：01 屈服强度与拉伸曲线阶段；02 纯弯曲正应力分布与抗弯布置；03 轴向拉压的正应力、正应变、胡克定律、强度与刚度校核，均在本知识点“应力与应变”知识卡范围内，未超纲。

## 修复与复核

未发现 issue，无需作者修改；`qb-v1-uni-physics-stress-strain-01/02/03` 均为 `verified`。若后续 `bank/points/uni-physics-stress-strain.json` 内容发生变更，应重新核对并更新本记录。
