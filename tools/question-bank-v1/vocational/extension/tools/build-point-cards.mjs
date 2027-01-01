#!/usr/bin/env node
/**
 * 由 extension/taxonomy.json 生成 extension/points/<pointId>.md 只读知识点卡片。
 * 用法：node extension/tools/build-point-cards.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const extDir = path.resolve(here, "..");
const taxonomyPath = path.join(extDir, "taxonomy.json");
const taxonomy = JSON.parse(fs.readFileSync(taxonomyPath, "utf8"));
const outDir = path.join(extDir, "points");
fs.mkdirSync(outDir, { recursive: true });

let count = 0;
const seen = new Set();
for (const cat of taxonomy.categories) {
  for (const p of cat.points) {
    if (seen.has(p.id)) throw new Error(`重复的 pointId：${p.id}`);
    seen.add(p.id);
    const links = Array.isArray(p.v1Links) && p.v1Links.length
      ? p.v1Links.map((x) => `\`${x}\``).join("、")
      : "无";
    const md = [
      `# ${p.title}`,
      "",
      `> 扩展题库只读参考 · ${cat.title}（\`${cat.id}\`）· \`${p.id}\`。写题/验证时只围绕本知识点；不要修改本文件。`,
      "",
      "- **学段 / 方向**：职业教育 / " + cat.title,
      `- **知识点 ID**：\`${p.id}\`（扩展点，不在种子内容 v3 的 128 点内）`,
      `- **关联 v1 种子点**：${links}`,
      "- **默认题量**：4 题（`01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard）",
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
      "## 出题提示",
      "",
      `- 写手结果写入 \`extension/bank/points/${p.id}.json\`；验证记录写入 \`extension/reports/verification/${p.id}.md\`。`,
      "- 题目原创或充分改写；先独立求解、自检，再交给独立验证者复核；不要改参考文件、共享规范或其他知识点文件。",
      "- 知识点范围与数值口径以本卡片为准；若发现卡片内容有误，不要自行修改，向负责人在回报中说明。",
      "",
    ].join("\n");
    fs.writeFileSync(path.join(outDir, `${p.id}.md`), md, "utf8");
    count++;
  }
}
console.log(`generated ${count} point cards in ${outDir}`);
