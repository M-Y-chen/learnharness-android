# 验证记录 · 通信原理与综合应用（ky-ee-communication）

- 验证者：kw-medicine
- 日期：2027-01-01
- pointId：ky-ee-communication
- 结论：通过（4/4 题 verified；无 issue）

说明：验证者未参与 ky-ee 写作。先仅阅读题干与选项（第 03 题仅读题干）独立作答并记录，再用 node 复算（AM 功率、Shannon、PCM 速率/带宽、Hamming 编码与纠错、误码率比较），最后对照 answer、reference、explanation。本次只写本记录，未修改题目或其他文件。

## 独立求解摘要

- 01：D。单频 AM 总边带功率 $P_{SB}=\frac12m_a^2P_c=\frac12\times0.5^2\times100=12.5$ W；node 复算 12.5 W，总功率 $P_{AM}=112.5$ W，调制效率 11.11%。A=25 W（$m_a^2P_c$）、B=50 W（$m_aP_c$）、C=100 W（载波功率）均错误。
- 02：B。$C=B\log_2(1+S/N)\ge24$ kbit/s，$B=4$ kHz，故 $\log_2(1+S/N)\ge6$，$1+S/N\ge64$，$S/N\ge63$。node 复算 63；S/N=15、127、255 分别对应 16、28、32 kbit/s，均非最小满足值。
- 03：$R_b=8\text{ kHz}\times8=64$ kbit/s；理想低通成形、无码间串扰的最小基带带宽 $B_{\min}=R_b/2=32$ kHz。Hamming(7,4) 偶校验，信息 1010 对应 $d_1=1,d_2=0,d_3=1,d_4=0$；$p_1=d_1\oplus d_2\oplus d_4=1$，$p_2=d_1\oplus d_3\oplus d_4=0$，$p_4=d_2\oplus d_3\oplus d_4=1$，码字（第 1–7 位）为 1011010（三组校验均为 0）。收到 1010010：$s_1=0,s_2=0,s_4=1$，位置 $1\cdot s_1+2\cdot s_2+4\cdot s_4=4$，第 4 位出错；翻转得 1011010，信息位第 3、5、6、7 位为 1010。node 穷举该码字 7 种单比特错误，校正子分别为 100、010、110、001、101、011、111，均指向正确错误位置。
- 04：B、C、D。A 错：相干解调下 2PSK 的 $P_e=Q(\sqrt{2E_b/N_0})$，2FSK 的 $P_e=Q(\sqrt{E_b/N_0})$，相同 $E_b/N_0$ 下 2PSK 误码率更低（node 以修正的 erfc 计算，如 $E_b/N_0=4$ 时约 $2.34\times10^{-3}$ 对 $2.28\times10^{-2}$），A 把高低说反；B 对：DSB 带宽 $2f_m$、抑制载波、无离散载波分量；C 对：Nyquist 抽样 $f_s=2f_m$，PCM 增加量化位数可减小量化误差但提高码元速率；D 对：TDMA/FDMA/CDMA 分别以时间/频率/正交码区分用户，CDMA 具有软容量、抗多径衰落等潜在优点。

## 对照结果

- `qb-v1-ky-ee-communication-01`：verified。answer=D 与独立答案一致；解析以“正确答案：D。”开头，边带功率公式、总功率与效率及 A/B/C 错因均正确。
- `qb-v1-ky-ee-communication-02`：verified。answer=B 与独立答案一致；Shannon 公式、$S/N=63$ 及 A/C/D 对应容量（16/28/32 kbit/s）分析正确。
- `qb-v1-ky-ee-communication-03`：verified。reference 的 PCM 速率/带宽、校验位（p1=1，p2=0，p4=1）、码字 1011010、校验子（s1=0，s2=0，s4=1）、错误位置第 4 位、纠正后信息位 1010 均与独立计算及 node 穷举一致；评分要点 10 分（3+3+4），分点明确，含部分分、校验子位序等价约定与纠错评分；explanation 说明思路与易错点。
- `qb-v1-ky-ee-communication-04`：verified。answer=B、C、D 与独立判断一致；A 的 2PSK/2FSK 误码率排序被正确纠正；B、C、D 的 DSB、抽样/PCM、多址表述准确；多选正确项完整（3 项），无漏选/多选。

## 格式与范围检查

- 结构：4 题；01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge；单选答案 D、B（01/02 不同），多选 B、C、D；tags 均 4 个、source 均“原创”；解析/参考答案使用中文。
- 选项与答案：01、02、04 均 A–D 四项、无重复、无组合项；04 题干含“（多选）”、答案 3 个合法字母；单选各 1 个字母；选择题 reference 均为空；解析均以“正确答案：X。”开头并与 answer 一致，并说明干扰项。
- 简答：03 的 options/answer 均为 []；reference 以“参考答案：”开头并含“评分要点：”，满分 10 分（3+3+4）；explanation 说明思路与易错点。
- 公式与内容：`$` 成对、LaTeX/转义正常；未出现 §、lh-question、代码围栏、TODO/待补充、外部链接、图片、品牌或真实个人信息；题目不依赖图片；计算题给足带宽、速率、信噪比、抽样率、量化位数、校验位位置与覆盖关系等参数，单位明确。
- 范围与难度：AM、Shannon、PCM/Nyquist 带宽、Hamming(7,4)、DSB、数字调制误码率定性比较、抽样与多址均属范围卡核心要点；未考信息论严格证明、复杂均衡、具体通信标准或 5G 参数；难度为考研基础至综合。
- 只读自检：JSON 可解析；字段、题数、ID、选项、答案、解析前缀、reference、评分分值、tags、source 与禁用内容检查全部通过；数值与纠错逻辑经 node 独立复算。

## 修复与复核

无 issue，无需修复；4/4 题 verified。未修改任何题目或其他文件，无需复核修改。
