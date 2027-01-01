# 验证记录 · 波与频率（physics-wave-frequency）

- 验证者：verify-physics
- 日期：2027-01-01
- 结论：通过（3/3 题 verified；无答案错误、多解或另一选项成立、条件不足、超纲、解析不一致、计算或方向/单位错误）

验证方式：先从 `bank/points/physics-wave-frequency.json` 仅提取 `prompt` 与 `options`（简答仅提取 `prompt`），遮住 `answer`/`reference`/`explanation` 独立求解并记录如下；之后才读取完整题目文件逐项对照。

## 独立求解摘要

- `qb-v1-physics-wave-frequency-01`：音调由声波频率决定，频率越高音调越高，A 正确；振幅决定响度，振幅越大响度越大，B 把响度与音调混淆，错误；声波是机械波，依靠介质振动传播，不能在真空中传播，C 错误；光是电磁波，不需要介质，可在真空中传播，D 错误。我独立得到的答案为 **A**。
- `qb-v1-physics-wave-frequency-02`：在波的传播方向上，相邻波峰与波谷之间的距离等于半个波长，故 $\dfrac{\lambda}{2}=0.20\ \mathrm{m}$，$\lambda=0.40\ \mathrm{m}$。由 $v=\lambda f$ 得 $f=\dfrac{v}{\lambda}=\dfrac{2.0}{0.40}\ \mathrm{Hz}=5.0\ \mathrm{Hz}$。我独立得到的答案为 **B**（$5.0\ \mathrm{Hz}$）。复核常见错误：若把 $0.20\ \mathrm{m}$ 当波长，得 $f=10\ \mathrm{Hz}$；若误取 $\lambda=0.80\ \mathrm{m}$，得 $f=2.5\ \mathrm{Hz}$；若误用 $f=v\lambda=2.0\times0.40=0.80$，数值不是频率。
- `qb-v1-physics-wave-frequency-03`：$f=500\ \mathrm{Hz}$，空气中 $v_1=340\ \mathrm{m/s}$，水中 $v_2=1500\ \mathrm{m/s}$。
  - （1）由 $v=f\lambda$ 得空气中波长 $\lambda_1=\dfrac{v_1}{f}=\dfrac{340}{500}\ \mathrm{m}=0.68\ \mathrm{m}$。
  - （2）频率由发声体（波源）的振动决定，声波从空气进入水中时频率不变，仍为 $500\ \mathrm{Hz}$；水中波长 $\lambda_2=\dfrac{v_2}{f}=\dfrac{1500}{500}\ \mathrm{m}=3.0\ \mathrm{m}$。
  - （3）用更大的力敲击同一发声体，发声体振动的振幅变大，响度由振幅决定，故在距发声体相同距离处听到的响度变大；发声体振动的频率不变（仍为 $500\ \mathrm{Hz}$），音调由频率决定，故音调不变。
  - （4）月球表面为真空环境，声波依靠介质的振动传播，真空不能传声，因此宇航员不借助设备不能直接听到同伴的说话声，需借助无线电等设备。
  - 我独立得到的结果与参考答案（1）$0.68\ \mathrm{m}$；（2）频率不变、$3.0\ \mathrm{m}$；（3）响度变大、音调不变；（4）不能、真空不能传声，逐项一致。

## 对照结果

- `qb-v1-physics-wave-frequency-01`：**verified**。答案 `A` 与独立解一致，唯一正确。干扰项核对：B 把振幅与音调挂钩，错误（振幅决定响度）；C 声波不能在真空中传播，错误；D 光不需要介质，错误。解析以“正确答案：A”开头，说明音调由频率决定、响度由振幅决定，并逐一解释 B、C、D；其中“真空中光速约为 $3.0\times10^{8}\ \mathrm{m/s}$、是已知最快的速度”表述正确，与知识卡一致。题干为声波与光波的基本概念辨析，自包含；basic 单选，属本知识点。格式合规，无泄漏。
- `qb-v1-physics-wave-frequency-02`：**verified**。答案 `B` 与独立解一致，唯一正确。复核：相邻波峰—波谷间距为半波长，$\lambda=2\times0.20=0.40\ \mathrm{m}$，$f=v/\lambda=2.0/0.40=5.0\ \mathrm{Hz}$，单位 Hz 正确。干扰项核对：A $2.5\ \mathrm{Hz}$ 对应误取 $\lambda=0.80\ \mathrm{m}$，错误；C $10\ \mathrm{Hz}$ 对应把 $0.20\ \mathrm{m}$ 直接当波长，错误；D $0.80\ \mathrm{Hz}$ 对应误用 $f=v\lambda$，量纲与概念均错。解析与答案一致，并逐一说明 A、B、C、D 的错因（含 D 的 $v\lambda$ 错法），无事实或计算错误。“相邻波峰与波谷”在波的传播方向上指最近的一个波峰与一个波谷，间距为半个波长，题意唯一；波速、距离条件充分。standard 单选，考查波长与频率关系及 $v=\lambda f$，难度匹配，属本知识点。格式合规，无泄漏。
- `qb-v1-physics-wave-frequency-03`：**verified**。参考答案与独立求解逐项一致：$\lambda_1=0.68\ \mathrm{m}$；频率不变（$500\ \mathrm{Hz}$）、$\lambda_2=3.0\ \mathrm{m}$；响度变大、音调不变；真空中不能直接听到、声波需要介质。复核计算：$340/500=0.68$、$1500/500=3.0$，有效数字与单位正确；频率由声源决定、介质改变时频率不变，波速改变导致波长改变，物理关系正确；响度与振幅、音调与频率的对应关系正确；真空中声波不能传播、无线电可传声，结论正确。评分要点 ①–④ 合计 $2+2+2+2=8$ 分，与“本题满分 8 分”一致；空气中波长、频率不变与水中波长、响度音调判断及依据、真空传声判断及依据分别赋分，可操作；常见等价表述（如“响度增大”“音调保持不变”“真空不能传声、需要介质”）均可判分。参考答案明确“频率由发声体的振动决定”“在相同距离处比较响度”，避免距离对响度的影响产生歧义；解析与参考一致并列出主要易错点。题干给出频率、两种介质中的波速及相同距离、月球真空环境等条件，条件充分；standard 简答，内容（波速与频率波长关系、频率由波源决定、音调与响度、声波需介质、光/电磁波不需介质）均在知识卡范围内，未超纲。格式合规，无泄漏。
- 附加检查：ID 均为 `qb-v1-physics-wave-frequency-0N` 且唯一；01/02/03 的 kind/difficulty 为 single/basic、single/standard、short/standard；单选均为 A–D 四项且答案 1 个，简答 options/answer 均为空且 reference 非空；全部字段 `$` 成对（本文件 10 个含公式字段均为偶数个 `$`），仅使用 `\frac`、`\lambda`、`\mathrm`、`\times` 等标准命令，无 `§`、`\(`、`\[`、`lh-question`、TODO/占位符、外部链接或图片；prompt/options 未出现“正确答案/解析”等泄漏；`source` 均为“原创”，未发现照搬外部题目的文本痕迹。全科只读校验器结果：5/5 知识点、15 题（single 10 / short 5；basic 5 / standard 10），0 error、0 warning；全科单选答案分布 A 3 / B 3 / C 2 / D 2，本点单选答案 A、B，分布正常。

## 修复与复核

无需修复。本点 3 题全部 verified，无 issue、无待复核项。只读校验器（未加 `--write-report`/`--write-cluster`）对 senior-physics 返回 PASS（0 error、0 warning）。
