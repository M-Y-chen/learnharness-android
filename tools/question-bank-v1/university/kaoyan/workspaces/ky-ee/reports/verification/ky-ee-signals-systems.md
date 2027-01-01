# 验证记录 · 信号与系统（ky-ee-signals-systems）

- 验证者：kw-medicine
- 日期：2027-01-01
- pointId：ky-ee-signals-systems
- 结论：通过（4/4 题 verified；无 issue）

说明：验证者未参与 ky-ee 写作。先仅阅读题干与选项（第 03 题仅读题干）独立作答并记录，再用 node 复算，最后对照 answer、reference、explanation。本次只写本记录，未修改题目或其他文件。

## 独立求解摘要

- 01：B。$y(2)=\int_0^1 2e^{-2(2-\tau)}d\tau=e^{-2}-e^{-4}$；node 数值积分 0.117019644348 与解析值一致；D 为正确值的一半（0.058509822174），C 为把输入当成持续 $u(t)$ 的 0.981684361111，A 为负值。
- 02：D。部分分式 $X(s)=2/(s+1)+1/(s+2)$；ROC $-2<\operatorname{Re}(s)<-1$ 中，$s=-1$ 在 ROC 左侧对应左边信号 $-2e^{-t}u(-t)$，$s=-2$ 在 ROC 右侧对应右边信号 $e^{-2t}u(t)$。在 $s=-1.5$ 处数值核对：$X(-1.5)=-2$，选项 D 的变换值亦为 $-2$。
- 03：$H(z)=\dfrac{1+0.25z^{-1}}{1-0.5z^{-1}}$，ROC $|z|>0.5$，极点 $z=0.5$ 在单位圆内，稳定；$h[n]=0.5^n u[n]+0.25\times0.5^{n-1}u[n-1]$（即 $h[0]=1$，$n\ge1$ 时 $1.5\times0.5^n$）；$y[n]=(1+1.5n)0.5^n u[n]$。node 递推与公式在 $n=0\ldots11$ 完全一致（$h:1,0.75,0.375,\ldots$；$y:1,1.25,1,0.6875,\ldots$），部分分式 $-0.5/(1-0.5z^{-1})+1.5/(1-0.5z^{-1})^2$ 正确。
- 04：A、B、C。A 因果连续有理系统 ROC 在全部极点右侧；B 因果稳定离散系统全部极点在单位圆内；C 实偶信号傅里叶变换为实偶；D 错，Nyquist 要求 $f_s\ge2f_m$，仅 $f_s>f_m$ 在 $f_m<f_s<2f_m$ 时仍混叠。

## 对照结果

- `qb-v1-ky-ee-signals-systems-01`：verified。answer=B 与独立答案一致；解析以“正确答案：B。”开头，卷积积分上下限、系数、结果及 A/C/D 干扰项错因均与独立计算一致。
- `qb-v1-ky-ee-signals-systems-02`：verified。answer=D 与独立答案一致；部分分式系数（2、1）、左右边判断、ROC 交集与选项 A/B/C 的符号/ROC 错因均正确。
- `qb-v1-ky-ee-signals-systems-03`：verified。reference 中 H(z)、ROC、稳定性、h[n] 的三种等价写法、Y(z) 部分分式与 y[n] 均与独立推导及 node 递推一致；评分要点 10 分（3+3+4），分点明确，含部分分与等价表述；explanation 总结思路与易错点，无矛盾。
- `qb-v1-ky-ee-signals-systems-04`：verified。answer=A、B、C 与独立判断一致；A、B、C 的 ROC/极点/实偶傅里叶性质陈述正确；D“$f_s>f_m$”不充分，解析用 $f_m<f_s<2f_m$ 时频谱混叠说明，正确且完整（3 个正确项，无漏选/多选）。

## 格式与范围检查

- 结构：4 题；01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge；单选答案 B、D（01/02 不同），多选 A、B、C；tags 均 4–5 个、source 均“原创”；解析/参考答案使用中文。
- 选项与答案：01、02、04 均 A–D 四项、无重复、无组合项；04 题干含“（多选）”、答案 3 个合法字母；单选各 1 个字母；选择题 reference 均为空；解析均以“正确答案：X。”开头并与 answer 一致，逐项说明干扰项。
- 简答：03 的 options/answer 均为 []；reference 以“参考答案：”开头并含“评分要点：”，满分 10 分（3+3+4）；explanation 说明思路与易错点。
- 公式与内容：`$` 成对、LaTeX/转义正常；未出现 §、lh-question、代码围栏、TODO/待补充、外部链接、图片、品牌或真实个人信息；题目不依赖图片，全部为原创文字题。
- 范围与难度：卷积、双边拉普拉斯 ROC、Z 变换/系统函数/稳定性、傅里叶性质、采样定理均属范围卡核心要点；难度为考研基础至综合；题干给足参数与约定（“因果且初始松弛”、ROC 区间等），无多解。
- 只读自检：JSON 可解析；字段、题数、ID、选项、答案、解析前缀、reference、评分分值、tags、source 与禁用内容检查全部通过。

## 修复与复核

无 issue，无需修复；4/4 题 verified。未修改任何题目或其他文件，无需复核修改。
