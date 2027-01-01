#!/usr/bin/env node
/**
 * 合并 taxonomy-plan.json 与 taxonomy/points/*.json，生成 taxonomy.json 和 points/*.md 范围卡片。
 * 用法：node extension/tools/build-taxonomy.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const extDir = path.resolve(here, "..");
const plan = JSON.parse(fs.readFileSync(path.join(extDir, "taxonomy-plan.json"), "utf8"));
const metaDir = path.join(extDir, "taxonomy", "points");
const outDir = path.join(extDir, "points");
fs.mkdirSync(outDir, { recursive: true });

const errors = [];
const seen = new Set();
const categories = [];
const required = ["id", "categoryId", "module", "title", "level", "recommended", "aliases", "summary", "v1Links", "scope", "keyPoints", "examFocus", "avoid"];

for (const cat of plan.categories) {
  const points = [];
  for (const entry of cat.points) {
    if (seen.has(entry.id)) errors.push(`重复 pointId：${entry.id}`);
    seen.add(entry.id);
    const mp = path.join(metaDir, `${entry.id}.json`);
    if (!fs.existsSync(mp)) {
      errors.push(`缺少知识点元数据：taxonomy/points/${entry.id}.json`);
      continue;
    }
    let meta;
    try {
      meta = JSON.parse(fs.readFileSync(mp, "utf8").replace(/^\uFEFF/, ""));
    } catch (e) {
      errors.push(`${entry.id}: 元数据 JSON 解析失败：${e.message}`);
      continue;
    }
    for (const k of required) if (!(k in meta)) errors.push(`${entry.id}: 元数据缺少字段 ${k}`);
    if (meta.id !== entry.id) errors.push(`${entry.id}: 元数据 id 不一致（${meta.id}）`);
    if (meta.categoryId !== cat.id) errors.push(`${entry.id}: 元数据 categoryId 应为 ${cat.id}`);
    if (meta.module !== entry.module) errors.push(`${entry.id}: 元数据 module 应为 ${entry.module}，实际 ${meta.module}`);
    if (meta.title !== entry.title) errors.push(`${entry.id}: 元数据 title 应为 ${entry.title}，实际 ${meta.title}`);
    if (!["basic", "advanced"].includes(meta.level)) errors.push(`${entry.id}: level 必须是 basic/advanced`);
    if (typeof meta.recommended !== "boolean") errors.push(`${entry.id}: recommended 必须是布尔值`);
    if (!Array.isArray(meta.aliases) || meta.aliases.length < 2 || meta.aliases.some((x) => typeof x !== "string" || !x.trim())) {
      errors.push(`${entry.id}: aliases 至少 2 个非空字符串`);
    }
    if (!Array.isArray(meta.v1Links) || meta.v1Links.some((x) => typeof x !== "string")) errors.push(`${entry.id}: v1Links 必须是字符串数组`);
    if (!Array.isArray(meta.keyPoints) || meta.keyPoints.length < 4 || meta.keyPoints.length > 6 || meta.keyPoints.some((x) => typeof x !== "string" || !x.trim())) {
      errors.push(`${entry.id}: keyPoints 须为 4–6 条非空字符串`);
    }
    for (const k of ["summary", "scope", "examFocus", "avoid"]) {
      if (typeof meta[k] !== "string" || !meta[k].trim()) errors.push(`${entry.id}: ${k} 不能为空`);
    }
    points.push({
      ...meta,
      categoryId: cat.id,
      categoryTitle: cat.title,
      sortOrder: points.length + 1,
    });
  }
  categories.push({
    id: cat.id,
    title: cat.title,
    officialSubject: cat.officialSubject,
    v1Cluster: cat.v1Cluster,
    positioning: cat.positioning,
    gaokaoRefs: cat.gaokaoRefs,
    modules: cat.modules,
    points,
  });
}

const known = new Set(seen);
if (fs.existsSync(metaDir)) {
  for (const f of fs.readdirSync(metaDir).filter((x) => x.endsWith(".json"))) {
    const id = f.replace(/\.json$/, "");
    if (!known.has(id)) errors.push(`存在未在 taxonomy-plan.json 中定义的元数据文件：${f}`);
  }
}

if (errors.length) {
  console.error(`元数据合并失败，共 ${errors.length} 项：`);
  for (const e of errors) console.error("- " + e);
  process.exit(1);
}

const taxonomy = {
  version: plan.version,
  stageId: plan.stageId,
  generatedAt: plan.generatedAt,
  title: plan.title,
  scopeNote: plan.scopeNote,
  references: plan.references,
  categories,
};
fs.writeFileSync(path.join(extDir, "taxonomy.json"), JSON.stringify(taxonomy, null, 2) + "\n", "utf8");

let count = 0;
for (const cat of categories) {
  for (const p of cat.points) {
    const links = p.v1Links.length ? p.v1Links.map((x) => `\`${x}\``).join("、") : "无";
    const md = [
      `# ${p.title}`,
      "",
      `> 高考扩展题库只读参考 · ${cat.title}（\`${cat.id}\`）· \`${p.id}\`。写题/验证时只围绕本知识点；不要修改本文件。`,
      "",
      "- **学段 / 学科**：高中 / " + cat.title,
      `- **知识点 ID**：\`${p.id}\`（扩展点，不在种子内容 v3 的 128 点内）`,
      `- **所属模块**：${p.module}`,
      `- **内容层级**：${p.level === "basic" ? "基础（basic）" : "进阶（advanced）"}`,
      `- **复习优先级**：${p.recommended ? "优先复习（recommended）" : "常规复习"}`,
      `- **关联 v1 知识点**：${links}`,
      "- **默认题量**：5 题（`01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard、`05` challenge，kind 可为 single 或 short）",
      "",
      "## 一句话简介",
      "",
      p.summary,
      "",
      "## 考查范围",
      "",
      p.scope,
      "",
      "## 高考考查方式",
      "",
      p.examFocus,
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
console.log(`已将 ${categories.length} 个分类、${count} 个知识点写入 taxonomy.json，并生成 points/*.md`);
