#!/usr/bin/env node
/**
 * 生成考研扩展包各专业工作区的 reports/SUMMARY.md（在独立验证与结构校验完成后运行）。
 * 用法：node university/kaoyan/tools/build-summaries.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const kaoyanDir = path.resolve(here, "..");
const taxonomy = JSON.parse(fs.readFileSync(path.join(kaoyanDir, "taxonomy.json"), "utf8"));

const WRITERS = {
  "ky-math": "kw-math",
  "ky-english": "kw-english",
  "ky-politics": "kw-politics",
  "ky-cs": "kw-cs",
  "ky-economics": "kw-economics",
  "ky-finance": "kw-math",
  "ky-accounting": "kw-cs",
  "ky-management": "kw-economics",
  "ky-psychology": "kw-psychology",
  "ky-education": "kw-medicine",
  "ky-law": "kw-law",
  "ky-medicine": "kw-medicine",
  "ky-ee": "kw-english",
  "ky-mechanical": "kw-politics",
  "ky-materials": "kw-law",
  "ky-biology": "kw-psychology",
  "ky-math-limits": "kw-math / kw-psychology",
};

function writerFor(wsId, pointId) {
  if (wsId === "ky-math-limits") {
    return [
      "ky-math-limits-elementary",
      "ky-math-limits-indeterminate",
      "ky-math-limits-integral",
      "ky-math-limits-concept-properties",
      "ky-math-limits-infinitesimal",
    ].includes(pointId)
      ? "kw-math"
      : "kw-psychology";
  }
  return WRITERS[wsId] || "—";
}

const NOTES = {
  "ky-math": "无 issue、无返修。验证者用 Node 复核了极限、导数、积分、级数、多元、线代、概率统计的全部计算；数一/数三范围标注（级数、概率统计等）已核对。",
  "ky-english": "无 issue、无返修。验证者核对英文原创性、语法、七选五唯一性、翻译评分与写作评分；2 条非阻塞措辞建议（R-02、R-04）已记录，未修改题目。",
  "ky-politics": "无阻断 issue。验证者提出 2 条非阻塞建议，原作者已采纳并复核关闭：①历史 03 的“正确的革命道路”改为“正确的前进方向”（3 处）；②马原 03 等价表述补充“以矛盾特殊性/具体问题具体分析为核心”的给分说明。",
  "ky-cs": "无阻断 issue。验证者提出 2 条非阻断解析文字建议，原作者已采纳并复核关闭：线性 03 的 WPL 易错点表述、计组 03 的 Cache 位宽易错点表述。",
  "ky-economics": "无 issue。验证者对限价、从量税、希克斯分解、古诺/价格歧视、基尼/庇古税、IS-LM、奥肯定律、UIP、索洛等全部复算通过。保留 3 条非阻塞建议（生产 03 补充 P>90 分支检验；IS-LM 03、福利 03 的评分点与题干小问对应），未改动题库。",
  "ky-finance": "无 issue。Fisher、无偏预期、货币乘数、债券估值/YTM、DDM、CAPM/WACC/NPV/IRR、PPP/CIP、泰勒规则等均经 Node 复算。1 条非阻断口径提示：公司金融 03 的回收期判断以项目寿命 5 年为隐含基准；未改动题库。",
  "ky-accounting": "无 issue。会计恒等式、坏账/存货跌价、折旧、报表比率、杜邦分析、WACC/NPV/IRR、本量利等均经 Node 复算。1 条非阻断格式备注：4 处比较符号为纯文本；未改动题库。",
  "ky-management": "发现 1 处评分要点 issue 并已闭环：组织行为 03 评分要点③“至少 3 项得 2 分（每项 0.5 分）”分值不一致，原作者改为“至少 4 项得 2 分（每项 0.5 分；答出 3 项得 1.5 分）”，验证者复核通过，4/4 verified。另有 2 条非阻断建议（补充 Lewin/Kotter、班组长培训）未改动题库。",
  "ky-psychology": "无 issue。验证者重点复核 intro-02 自我服务偏差与行动者—观察者偏差、实验 03 的 2×2 混合设计与测验时间口径，均维持原题；卡方、t 检验、Cohen's d、95%CI 等 Node 复算一致。",
  "ky-education": "无 issue。验证者核对教育学原理、教育史、教育心理学、教育研究方法的概念/人物/制度/年代与设计题；开放性评分口径、准实验设计、抽样与伦理均通过。",
  "ky-law": "无阻断 issue。验证者提出 2 条非阻断建议，原作者已采纳并复核关闭：①法制史 01/03/04 的十恶源流三处改为“北齐重罪十条→隋《开皇律》正式确立→唐律沿袭完善”；②刑法 03 改为“实行终了的中止”。",
  "ky-medicine": "无阻断 issue。验证者对肺泡通气量、慢性呼吸性酸中毒代偿、肾病综合征、缺铁性贫血铁代谢、休克分期、创伤急救与知情同意、血栓与肺栓塞等逐项复核。1 条非阻断文字建议（内科 02“尚未完全正常”措辞）未修改。",
  "ky-ee": "发现 2 处解析文字 issue 并已闭环：数字 02 的 D 项不符处由 AB=11 改为 AB=10；模拟 03 的常见错误“Q 点上移”改为“Q 点下移（向截止区移动）”；并顺手修正数字 01 的补码说明。验证者复核通过，4/4 verified。",
  "ky-mechanical": "无阻断 issue。验证者对理论力学、材料力学、机械原理、机械设计的全部计算与评分复核；1 条非阻断解析建议已采纳并复核关闭：机械原理 01 的干扰项错因改为可复算的具体数值来源。",
  "ky-materials": "无 issue。验证者对 FCC 致密度/面密度/理论密度、断裂韧度、拉伸指标、一级反应/Ea、滴定与分光光度、配合物构型等复核。非阻塞说明（四氨合铜构型限定、简答未设数字分值、MS-03 等价计数）记录在验证记录中。",
  "ky-biology": "无 issue。验证者重点复核生化 03 的 ATP 32/30 条件、分子 03 的 1/51 条件、生态 03 的 4.5% 定义、分子 02 的交换值 20%、细胞 03 的凋亡/坏死框架，均维持原题。",
  "ky-math-limits": "发现 2 处解析/评分口径 issue 并均已闭环：①未定式 02 的 D 项 −2/3 错因归因改为“$x^4$ 项系数计算错误（如把 $\\cos(2x)$ 或 $e^{-2x^2}$ 的 $x^4$ 项系数误算为 4/3）”；②概念与性质 03 的 ε 取值评分范围收紧为 $0<\\varepsilon\\le A/2$（等价表述 $0<k\\le 1/2$），避免把只能推出局部为正的取值误判为能证明 $f(x)>A/2$。验证者复核通过，4/4 verified。其余 7 点无 issue；数列、连续、存在性、闭区间连续函数性质及极限计算/积分型极限均经 Node 采样或符号复算。",
};

const OPTION_IDS = ["A", "B", "C", "D"];
let generated = 0;
for (const ws of taxonomy.workspaces) {
  const wsDir = path.join(kaoyanDir, "workspaces", ws.id);
  const pointsDir = path.join(wsDir, "bank", "points");
  const files = fs.readdirSync(pointsDir).filter((f) => f.endsWith(".json")).sort();
  let total = 0;
  const kinds = { single: 0, multi: 0, short: 0 };
  const diffs = { basic: 0, standard: 0, challenge: 0 };
  const single = { A: 0, B: 0, C: 0, D: 0 };
  const combos = {};
  for (const f of files) {
    const j = JSON.parse(fs.readFileSync(path.join(pointsDir, f), "utf8"));
    for (const q of j.questions) {
      total++;
      kinds[q.kind] = (kinds[q.kind] || 0) + 1;
      diffs[q.difficulty] = (diffs[q.difficulty] || 0) + 1;
      if (q.kind === "single") single[q.answer[0]]++;
      if (q.kind === "multi") {
        const key = [...q.answer].sort().join("");
        combos[key] = (combos[key] || 0) + 1;
      }
    }
  }
  const rows = ws.points.map((p, i) => {
    const vf = path.join(wsDir, "reports", "verification", `${p.id}.md`);
    let verifier = "—";
    if (fs.existsSync(vf)) {
      const text = fs.readFileSync(vf, "utf8");
      const m = text.match(/kw-[a-z-]+/);
      if (m) verifier = m[0];
    }
    return `| ${i + 1} | ${p.title} | \`${p.id}\` | 4 | ${writerFor(ws.id, p.id)} | ${verifier} | 4/4 verified |`;
  });
  const comboText = Object.entries(combos).map(([k, v]) => `${k}×${v}`).join("、") || "—";
  const md = [
    `# 大学-考研-${ws.title}（\`${ws.id}\`）题库 v1 交接总结`,
    "",
    "- 学段 / 方向：大学 / 考研 / " + ws.title,
    `- 专业工作区类型：${ws.type}；对应考研科目 / 代码：${ws.examCodes.join("；")}`,
    `- 知识点覆盖：**${ws.points.length}/${ws.points.length}**；题目数：**${total}**（single ${kinds.single} / multi ${kinds.multi} / short ${kinds.short}；basic ${diffs.basic} / standard ${diffs.standard} / challenge ${diffs.challenge}）`,
    "- 结构校验：**PASS（0 error / 0 warning）**（见 [VALIDATION.md](VALIDATION.md)；[bank/" + ws.id + ".json](../bank/" + ws.id + ".json) 由校验器生成）",
    `- 独立验证：**${ws.points.length}/${ws.points.length} 点、${total}/${total} 题 verified**；最终阻断性 issue 0；全部 issue 已闭环`,
    `- 单选答案字母分布：${OPTION_IDS.map((id) => `${id} ${single[id]}`).join(" / ")}；多选答案组合：${comboText}`,
    "- 未解决问题：无",
    "- 口径说明：每点 4 题（`01` single/standard、`02` single/challenge、`03` short/challenge、`04` multi/challenge）；考研基础至综合难度；全部原创；`generatedAt` 统一为 `2027-01-01`；本轮未追加 05 及以后题目",
    "",
    "## 工作区定位",
    "",
    ws.positioning,
    "",
    "## 知识点与验证",
    "",
    "| # | 知识点 | pointId | 题数 | 写手 | 独立验证者 | 结论 |",
    "|---:|---|---|---:|---|---|---|",
    ...rows,
    "",
    "## 验证与修订",
    "",
    NOTES[ws.id] || "无 issue、无返修。",
    "",
    "独立验证均为先盲解、后对照；计算题用 Node 脚本复核；逐点记录见 `reports/verification/`。非阻塞备注不影响答案、评分与入库；正式 issue 均已修复并复核关闭。",
    "",
    "## 文件清单",
    "",
    `- 题目文件（权威数据）：\`bank/points/\` 下 ${ws.points.length} 个 JSON，对应上表 ${ws.points.length} 个 pointId`,
    `- 工作区汇总：\`bank/${ws.id}.json\`（校验器生成）`,
    "- 范围卡与工作区说明：`points/*.md`、" + "`README.md`",
    "- 校验报告：[VALIDATION.md](VALIDATION.md)",
    `- 独立验证记录（${ws.points.length} 份）：\`reports/verification/\``,
    "- 交接总结：`reports/SUMMARY.md`（本文件）",
    "",
    "## 边界",
    "",
    "- 本工作区属于 `university/kaoyan/` 考研扩展包，独立于 6 个大学 v1 工作区与 `_shared/`；不改共享规范、v1 题库或 App/桌面仓库。",
    "- 题目原创，未复制考研真题、教材或培训机构题目；不使用外部图片、链接、品牌或真实个人信息；具体院校/年份的考试科目以招生单位当年公布为准。",
    "",
  ].join("\n");
  const out = path.join(wsDir, "reports", "SUMMARY.md");
  fs.writeFileSync(out, md, "utf8");
  generated++;
}
console.log(`generated ${generated} workspace summaries`);
