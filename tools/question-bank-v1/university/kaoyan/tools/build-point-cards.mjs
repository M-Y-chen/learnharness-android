#!/usr/bin/env node
/**
 * 由 kaoyan/taxonomy.json 生成：
 *  - workspaces/<workspaceId>/points/<pointId>.md 知识点范围卡
 *  - workspaces/<workspaceId>/README.md 工作区说明
 * 以及 bank/points、reports/verification 目录。
 *
 * 用法（任意目录）：
 *   node university/kaoyan/tools/build-point-cards.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const kaoyanDir = path.resolve(here, "..");
const taxonomy = JSON.parse(fs.readFileSync(path.join(kaoyanDir, "taxonomy.json"), "utf8"));
const workspacesDir = path.join(kaoyanDir, "workspaces");

function languageNote(ws) {
  if (ws.id === "ky-english") {
    return "英语题干、选项与英文材料可以使用英文；解析、参考答案与评分要点使用中文。英文材料必须原创，不得复制考研真题、教材或培训机构题目。";
  }
  return "题干、选项、参考答案与解析使用简体中文；必要的英文术语可括注，不整题使用英文。";
}

function formatLine(point) {
  return "`01` single/standard（考研基础单选）、`02` single/challenge（考研标准/综合单选）、`03` short/challenge（考研简答/计算/分析）、`04` multi/challenge（考研多选，题干标注“多选”）";
}

let pointCount = 0;
const seen = new Set();
for (const ws of taxonomy.workspaces) {
  const wsDir = path.join(workspacesDir, ws.id);
  const pointsDir = path.join(wsDir, "points");
  const bankPointsDir = path.join(wsDir, "bank", "points");
  const reportsDir = path.join(wsDir, "reports");
  const verificationDir = path.join(reportsDir, "verification");
  for (const d of [pointsDir, bankPointsDir, reportsDir, verificationDir]) fs.mkdirSync(d, { recursive: true });

  for (const p of ws.points) {
    if (seen.has(p.id)) throw new Error(`重复的 pointId：${p.id}`);
    seen.add(p.id);
    const md = [
      `# ${p.title}`,
      "",
      `> 考研扩展包只读参考 · ${ws.title}（\`${ws.id}\`）· \`${p.id}\`。写题/验证时只围绕本知识点；不要修改本文件。`,
      "",
      "- **学段 / 方向**：大学 / 考研 / " + ws.title,
      `- **工作区 ID**：\`${ws.id}\`（${ws.type}）`,
      `- **知识点 ID**：\`${p.id}\`（考研扩展点，不在种子内容 v3 的 128 点内）`,
      `- **对应考研科目 / 代码**：${ws.examCodes.join("；")}`,
      `- **默认题量**：4 题（${formatLine(p)}）`,
      `- **关联 v1 工作区**：${ws.v1Cluster ? `\`${ws.v1Cluster}\`` : "无（公共课或新增方向）"}`,
      "",
      "## 考查范围",
      "",
      p.scope,
      "",
      "## 核心要点（出题与评分依据）",
      "",
      ...p.keyPoints.map((x) => `- ${x}`),
      "",
      "## 不考查 / 注意",
      "",
      p.avoid,
      "",
      "## 出题与格式要求",
      "",
      `- 写手结果写入 \`bank/points/${p.id}.json\`；验证记录写入 \`reports/verification/${p.id}.md\`。`,
      `- 题目难度须达到考研基础/综合水平：01 标准单选、02 挑战单选、03 挑战简答、04 挑战多选；避免把题目降为识记填空或趣味常识。`,
      `- ${languageNote(ws)}`,
      "- 题目原创或充分改写；不得复制考研真题、教材、培训机构题目或网络题；不使用外部图片、二维码、链接；不得出现品牌、机构名、真实个人信息。",
      "- 选择题 `explanation` 以“正确答案：X。”开头，并解释主要干扰项错因；多选须在题干标注“（多选）”，答案 2–3 个；简答题 `options`/`answer` 为 `[]`，`reference` 以“参考答案：”开头并含“评分要点：”。",
      "- 公式用 `$...$` / `$$...$$`，JSON 中反斜杠双写；金额写“元/万元”等文字，不使用 `$` 作为金额符号；不使用 `§`、`lh-question`、代码围栏、TODO/待补充。",
      "- 先独立求解、自检，再交给独立验证者复核；不要改参考文件、共享规范或其他知识点文件。知识点范围与数值口径以本卡片为准；若发现卡片内容有误，不要自行修改，向负责人在回报中说明。",
      "",
    ].join("\n");
    fs.writeFileSync(path.join(pointsDir, `${p.id}.md`), md, "utf8");
    pointCount++;
  }

  const rows = ws.points.map((p, i) => `| ${i + 1} | [${p.title}](points/${p.id}.md) | \`${p.id}\` | 4 |`);
  const readme = [
    `# 理阶考研方向 · ${ws.title}（\`${ws.id}\`）`,
    "",
    "> 考研扩展包专业工作区；独立于 6 个大学 v1 工作区与 `_shared/`，不修改它们。",
    "",
    "- **类型**：" + ws.type,
    "- **对应考研科目 / 代码**：" + ws.examCodes.join("；"),
    "- **知识点**：" + ws.points.length + " 个；目标题量：" + ws.points.length * 4 + " 题（每点 4 题）",
    "- **关联 v1 工作区**：" + (ws.v1Cluster ? `\`${ws.v1Cluster}\`` : "无（公共课或新增方向）"),
    "- **题目难度**：01 single/standard、02 single/challenge、03 short/challenge、04 multi/challenge（考研基础至考研综合）",
    "- **语言**：" + languageNote(ws),
    "",
    "## 工作区定位",
    "",
    ws.positioning,
    "",
    "## 知识点清单",
    "",
    "| # | 知识点 | pointId | 题数 |",
    "|---:|---|---|---:|",
    ...rows,
    "",
    "点开知识点可查看范围、核心要点、不考查边界与出题要求（`points/<pointId>.md`）。",
    "",
    "## 写作与验证",
    "",
    "- 写手只写本工作区的 `bank/points/<pointId>.json`（每点恰好 4 题）；不得改 `points/`、`taxonomy.json`、其他工作区或 `_shared/`。",
    "- 独立验证者只写本工作区的 `reports/verification/<pointId>.md`；须先盲解再对照答案，计算题用脚本复算；验证者不得参与所验证知识点的写作。",
    "- 负责人运行 `university/kaoyan/tools/validate-kaoyan.mjs` 做结构校验并生成汇总；不要手写 `bank/<clusterId>.json`。",
    "",
    "## 文件结构",
    "",
    "```text",
    `${ws.id}/`,
    "  README.md                     # 本文件",
    "  points/<pointId>.md           # 知识点范围卡（只读参考，由 taxonomy 生成）",
    "  bank/points/<pointId>.json    # 写手产出：每点 4 题",
    `  bank/${ws.id}.json            # 校验器生成的工作区汇总`,
    "  reports/VALIDATION.md         # 校验器生成的结构校验报告",
    "  reports/verification/<pointId>.md  # 独立验证记录",
    "  reports/SUMMARY.md            # 负责人交接总结",
    "```",
    "",
    "## 校验命令",
    "",
    "```powershell",
    `node university/kaoyan/tools/validate-kaoyan.mjs --workspace=${ws.id} --write-report --write-cluster`,
    "```",
    "",
    "要求：0 error；warning 逐条解释/修复。结构校验只查格式与规则；答案正确性与解析一致性由独立验证负责。",
    "",
  ].join("\n");
  fs.writeFileSync(path.join(wsDir, "README.md"), readme, "utf8");
}
console.log(`generated ${pointCount} point cards and ${taxonomy.workspaces.length} workspace READMEs under ${workspacesDir}`);
