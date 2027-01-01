# 验证记录 · 运动学与动力学（uni-physics-kinematics-dynamics）

- 验证者：w-math-a（未参与本知识点写作）
- 日期：2027-01-01
- pointId：`uni-physics-kinematics-dynamics`
- 验证对象：`bank/points/uni-physics-kinematics-dynamics.json`（7672 字节；SHA-256 前 16 位 `F93F21AD14CC939E`；文件修改时间 2027-01-01 13:23:15）
- 结论：**通过**（3/3 题 `verified`，无 issue，无需修改）

## 独立求解摘要

先只读题干与选项独立作答（未先看 `answer`/`reference`/`explanation`），数值题用 Node 脚本复算后再对照作者答案。

- `qb-v1-uni-physics-kinematics-dynamics-01`：独立答案 **B**。牛顿第二定律 $F=ma$ 为矢量关系，质量 $m>0$，合力方向与加速度方向相同。A 错：合力为零时加速度为零，物体可保持静止或做匀速直线运动，速度不一定为零；C 错：合力决定加速度（速度变化的快慢），不直接决定速度大小，例如刹车时合力与运动方向相反、速度减小；D 错：速度为零只表示该时刻瞬时静止，合力可不为零，例如竖直上抛到最高点仍受重力、合力为 $mg$。
- `qb-v1-uni-physics-kinematics-dynamics-02`：独立答案 **D**。取初速度方向为正方向，$v_1=+10\ \mathrm{m/s}$，反弹后 $v_2=-8\ \mathrm{m/s}$；$p_1=mv_1=0.5\times10=5\ \mathrm{kg\cdot m/s}$，$p_2=mv_2=0.5\times(-8)=-4\ \mathrm{kg\cdot m/s}$，$\Delta p=p_2-p_1=-9\ \mathrm{kg\cdot m/s}$，由动量定理 $F_{\mathrm{avg}}\Delta t=\Delta p$ 得 $F_{\mathrm{avg}}=-90\ \mathrm{N}$，故平均作用力大小为 $90\ \mathrm{N}$。Node 复算：$|\Delta p|=9\ \mathrm{kg\cdot m/s}$、$|F_{\mathrm{avg}}|=90\ \mathrm{N}$；干扰项对应值 $10\ \mathrm{N}$（漏掉速度反向）、$40\ \mathrm{N}$（只取反弹后动量）、$50\ \mathrm{N}$（只取碰撞前动量）。
- `qb-v1-uni-physics-kinematics-dynamics-03`：独立结果：
  （1）垂直斜面方向平衡，$N=mg\cos37^\circ=2.0\times10\times0.8=16\ \mathrm{N}$；$f=\mu N=0.25\times16=4.0\ \mathrm{N}$，方向沿斜面向上。
  （2）沿斜面方向 $mg\sin37^\circ-f=ma$，即 $12-4.0=2.0a$，解得 $a=4.0\ \mathrm{m/s^2}$，方向沿斜面向下。
  （3）由静止匀加速，$v=\sqrt{2aL}=\sqrt{2\times4.0\times4.0}=\sqrt{32}=4\sqrt2\approx5.7\ \mathrm{m/s}$（结果保留两位有效数字）。用动能定理核对：$h=L\sin37^\circ=2.4\ \mathrm{m}$，$mgh-fL=2.0\times10\times2.4-4.0\times4.0=48-16=32\ \mathrm{J}=\frac12 m v^2$，得 $v^2=32$，一致。
  （4）质量不同但材料相同，则 $\mu$ 相同，$a=g(\sin37^\circ-\mu\cos37^\circ)=10\times(0.6-0.25\times0.8)=4.0\ \mathrm{m/s^2}$，与质量无关；斜面长 $L$ 不变，$v=\sqrt{2aL}$ 也不变。因此加速度大小和到达底端时的速度大小都不改变。
  Node 复算：$m=1.0$、$2.0$、$5.5\ \mathrm{kg}$ 时均得 $a=4.0\ \mathrm{m/s^2}$、$v\approx5.6569\ \mathrm{m/s}\approx5.7\ \mathrm{m/s}$；各数值与独立结果一致。

## 对照结果

- `qb-v1-uni-physics-kinematics-dynamics-01`（single/basic）：**verified**。作者答案 B 与独立结果一致；A、C、D 均有明确反例，确实错误，不存在第二个正确项；解析以“正确答案：B。”开头，逐项说明错因，与答案一致，无事实性错误；难度为基础概念辨析（直接回忆与单步理解），符合基线。
- `qb-v1-uni-physics-kinematics-dynamics-02`（single/standard）：**verified**。作者答案 D 与独立结果一致；A（$10\ \mathrm{N}$）、B（$40\ \mathrm{N}$）、C（$50\ \mathrm{N}$）分别来自未处理反向、只取末动量、只取初动量，均确实错误；解析中的 $p_1=5$、$p_2=-4$、$\Delta p=-9$、$F=-90\ \mathrm{N}$ 及“大小为 $90\ \mathrm{N}$”与独立计算一致，干扰项来源解释正确。题干已给出正方向、接触时间并忽略重力与空气阻力，条件充分、无歧义；动量定理在本知识点范围内，难度为标准。
- `qb-v1-uni-physics-kinematics-dynamics-03`（short/standard）：**verified**。参考答案（1）—（4）与独立解完全一致，单位、符号与有效数字正确（$16\ \mathrm{N}$、$4.0\ \mathrm{N}$、$4.0\ \mathrm{m/s^2}$、$4\sqrt2\ \mathrm{m/s}\approx5.7\ \mathrm{m/s}$）；评分要点①②③④分点明确、可操作（含动能定理等价解法、只写 $v^2=32$ 的部分分、第（4）问判断与理由的分值），等价表述涵盖常见正确写法；解析给出 $N=mg$、漏摩擦力、方向写反、误认为质量影响加速度等易错点，与参考答案一致。题干给出 $m$、$\theta$、$L$、$\mu$、$g$、$\sin37^\circ$、$\cos37^\circ$、保留位数及“材料相同”，自包含且无歧义；内容属于斜面受力、牛顿第二定律、匀变速直线运动与能量关系，未超出本知识点及必要前置。

## 格式与规范检查

- 文件为合法 UTF-8 JSON（无 BOM、2 空格缩进），可正常解析；顶层字段 `schemaVersion`、`bankVersion`、`stageId`、`clusterId`、`pointId`、`topic`、`generatedAt` 完整正确；`topic`“运动学与动力学”与 `seed_catalog-v3.json` 一致。
- 3 题 ID 为 `qb-v1-uni-physics-kinematics-dynamics-01/02/03`，`kind/difficulty` 依次为 `single/basic`、`single/standard`、`short/standard`，符合基线。
- 选择题选项恰为 A—D 四项、文本不重复、无“以上都对/都不对”等组合项；答案均恰 1 个字母且属于选项；`reference` 为 `""`；`explanation` 均以“正确答案：X。”开头。简答题 `options:[]`、`answer:[]`，`reference` 含“参考答案”“评分要点”“等价表述”。
- 公式定界符成对（行内 `$...$`、独立 `$$...$$`）；LaTeX 命令（`\frac`、`\sqrt`、`\sin`、`\cos`、`\mathrm`、`\times`、`\cdot`、`\approx`、`\theta`、`\mu`、`\Delta`、`\circ`）均为常用命令；无 `§`、外部链接、图片、代码围栏、`TODO/待补充`、`lh-question`；`tags` 2–4 个，`source` 为“原创”；未发现答案泄漏、否定式设问或题干/选项重复。
- 本点单选答案字母为 **B、D**（4 个物理点合计 A/B/C/D 各 2 题）；验证者自写的只读 Node 结构检查对 4 个物理点共 12 题结果为 0 error、0 warning（未运行共享校验器）。

## 修复与复核

未发现 issue，无需作者修改；`qb-v1-uni-physics-kinematics-dynamics-01/02/03` 均为 `verified`。若后续 `bank/points/uni-physics-kinematics-dynamics.json` 内容发生变更，应重新核对并更新本记录。
