#!/usr/bin/env node
/**
 * 初中知识体系“广度 / 宽度 / 点数”盘点（供持续补充任务使用）。
 * 只读 outline-plan.json、fine-points.json、outline.json 及 graph/（若存在），
 * 写 outline/reports/BREADTH-AUDIT.md。
 * 用法：node outline/tools/audit-breadth.mjs [--write-report]
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const outlineDir = path.resolve(here, "..");
const juniorDir = path.resolve(outlineDir, "..");
const writeReport = process.argv.includes("--write-report");
const plan = JSON.parse(fs.readFileSync(path.join(outlineDir, "outline-plan.json"), "utf8"));
const flat = JSON.parse(fs.readFileSync(path.join(outlineDir, "fine-points.json"), "utf8"));
const outline = JSON.parse(fs.readFileSync(path.join(outlineDir, "outline.json"), "utf8"));

const byCat = new Map();
for (const cat of plan.categories) byCat.set(cat.id, []);
for (const p of flat.points) {
  if (!byCat.has(p.categoryId)) byCat.set(p.categoryId, []);
  byCat.get(p.categoryId).push(p);
}

const total = flat.count;
const allGrades = ["七年级", "八年级", "九年级"];
const gradeTotals = { 七年级: 0, 八年级: 0, 九年级: 0 };
const diffTotals = { basic: 0, standard: 0, challenge: 0 };
for (const p of flat.points) {
  for (const g of p.grades) if (g in gradeTotals) gradeTotals[g]++;
  if (p.difficulty in diffTotals) diffTotals[p.difficulty]++;
}

const categoryRows = [];
let headroomSum = 0;
let anchorsAtCap = 0;
const anchorCounts = new Map();
for (const cat of plan.categories) {
  const ps = byCat.get(cat.id) || [];
  const cnt = new Map();
  for (const p of ps) cnt.set(p.anchorId, (cnt.get(p.anchorId) || 0) + 1);
  for (const a of cat.anchors) anchorCounts.set(a.id, { anchorId: a.id, title: a.title, categoryId: cat.id, categoryTitle: cat.title, count: cnt.get(a.id) || 0, target: a.targetPoints });
  const atCap = cat.anchors.filter((a) => (cnt.get(a.id) || 0) >= plan.rules.maxPerAnchor).length;
  anchorsAtCap += atCap;
  const headroom = cat.maxPoints - ps.length;
  headroomSum += headroom;
  const doms = new Set(ps.map((p) => p.domain));
  const grades = new Set(ps.flatMap((p) => p.grades));
  const diff = { basic: 0, standard: 0, challenge: 0 };
  for (const p of ps) if (p.difficulty in diff) diff[p.difficulty]++;
  categoryRows.push({ id: cat.id, title: cat.title, points: ps.length, target: cat.targetPoints, min: cat.minPoints, max: cat.maxPoints, headroom, anchors: cat.anchors.length, avg: ps.length / cat.anchors.length, atCap, domains: doms.size, domainTotal: cat.domains.length, grades: allGrades.filter((g) => grades.has(g)), diff });
}

// 关系图第一阶段现状（只读；冻结层）
let graph = null;
const nodesPath = path.join(juniorDir, "graph", "nodes.json");
const relPath = path.join(juniorDir, "graph", "relations.json");
if (fs.existsSync(nodesPath) && fs.existsSync(relPath)) {
  const n = JSON.parse(fs.readFileSync(nodesPath, "utf8"));
  const r = JSON.parse(fs.readFileSync(relPath, "utf8"));
  graph = { directions: n.directions.length, nodes: 0, edges: r.edges.length, byType: r.stats.byType, crossDirection: r.stats.crossDirection, crossCourse: r.stats.crossCourse, components: r.stats.components };
  for (const d of n.directions) for (const c of d.courses) for (const ch of c.chapters) for (const p of ch.points) graph.nodes++;
}

const lines = [];
const anchorCountValues = [...anchorCounts.values()].map((a) => a.count);
const minAnchorCount = Math.min(...anchorCountValues);
const maxAnchorCount = Math.max(...anchorCountValues);
const singleAnchorSlots = outline.anchorCount * plan.rules.maxPerAnchor - total;
lines.push("# 初中知识体系 广度 / 宽度 / 点数盘点");
lines.push("");
lines.push(`- 生成时间：${new Date().toISOString()}`);
lines.push(`- 口径：广度=学科/方向/锚点/领域覆盖面；宽度=各方向及锚点内的细点数、年级/领域/难度分布；点数=细考点数量（jfine-*）。`);
lines.push(`- 当前总量：**${plan.categories.length} 个分类、${outline.anchorCount} 个锚点、${total} 个细考点**（计划目标 ${plan.targetPointCount}，允许 ${plan.allowedTotalMin}–${plan.allowedTotalMax}）。`);
lines.push(`- 难度：basic ${diffTotals.basic} / standard ${diffTotals.standard} / challenge ${diffTotals.challenge}；年级标注（可多选）：七年级 ${gradeTotals["七年级"]} / 八年级 ${gradeTotals["八年级"]} / 九年级 ${gradeTotals["九年级"]}。`);
lines.push(`- 当前配额余量合计：**${headroomSum}**；达到单锚点上限（${plan.rules.maxPerAnchor} 点）的锚点：**${anchorsAtCap}** 个。`);
if (graph) lines.push(`- 冻结的第一阶段关系图：${graph.directions} 个方向 / ${graph.nodes} 个节点 / ${graph.edges} 条边（跨方向 ${graph.crossDirection}）；本盘点不修改关系图。`);
lines.push("");
lines.push("## 分类盘点");
lines.push("");
lines.push("| 分类 | 锚点 | 细考点 | 目标 | 允许 | 余量 | 点/锚点 | 领域覆盖 | 年级覆盖 | basic | standard | challenge | 达上限锚点 |");
lines.push("|---|---:|---:|---:|---|---:|---:|---|---|---:|---:|---:|---:|");
for (const r of categoryRows) {
  lines.push(`| ${r.title} (\`${r.id}\`) | ${r.anchors} | ${r.points} | ${r.target} | ${r.min}–${r.max} | ${r.headroom} | ${r.avg.toFixed(1)} | ${r.domains}/${r.domainTotal} | ${r.grades.map((g) => g.replace("年级", "")).join("/")} | ${r.diff.basic} | ${r.diff.standard} | ${r.diff.challenge} | ${r.atCap} |`);
}
lines.push("");
lines.push("## 宽度观察");
lines.push("");
lines.push(`- **分类配额**：分类配额余量合计 ${headroomSum} 点；要继续补充细点，需要先在 \`outline\` 层按流程调整分类 target/min/max（含 \`allowedTotalMin/Max\`）并同步生成物。`);
lines.push(`- **单锚点宽度**：当前每个锚点 ${minAnchorCount}–${maxAnchorCount} 个细点，上限为 ${plan.rules.maxPerAnchor}；${anchorsAtCap} 个锚点已达上限；按上限计还有 ${singleAnchorSlots} 个槽位（仅为容量，不代表真实缺口，需先核课标/考试要求）。`);
lines.push("- **年级覆盖**：各分类的年级标签分布见上表；跨年级积累性内容允许标多个年级，化学仅九年级、物理八/九年级、生物七/八年级等属学段设置，不应为统一数字强行改动。");
lines.push("- **学科均衡**：细点最少的分类为 " + [...categoryRows].sort((a, b) => a.points - b.points).slice(0, 5).map((r) => `${r.title} ${r.points}`).join("、") + "；补充时应优先按课程标准和考试要求判断真实缺口，而不是单纯拉平数量。");
lines.push("");
lines.push("## 锚点细点数 Top / Bottom");
lines.push("");
const anchorList = [...anchorCounts.values()].sort((a, b) => b.count - a.count || a.anchorId.localeCompare(b.anchorId));
lines.push(`### 点数较多的锚点（优先评估是否已充分覆盖；达到 ${plan.rules.maxPerAnchor} 点后需先扩上限）`);
lines.push("");
lines.push("| 锚点 | 分类 | 细点 |");
lines.push("|---|---|---:|");
for (const a of anchorList.slice(0, 20)) lines.push(`| ${a.title}（\`${a.anchorId}\`） | ${a.categoryTitle} | ${a.count} |`);
lines.push("");
lines.push("### 点数较少的锚点（优先核查是否确有缺口；不得为凑数硬加）");
lines.push("");
lines.push("| 锚点 | 分类 | 细点 |");
lines.push("|---|---|---:|");
for (const a of [...anchorList].sort((a, b) => a.count - b.count || a.anchorId.localeCompare(b.anchorId)).slice(0, 20)) lines.push(`| ${a.title}（\`${a.anchorId}\`） | ${a.categoryTitle} | ${a.count} |`);
lines.push("");
lines.push("## 使用方式");
lines.push("");
lines.push("- 本报告只读盘点，不修改任何知识点；持续补充任务按 `outline/EXPANSION-GUIDE.md` 执行。");
lines.push("- 每次补充前重跑本工具，优先处理“课程标准/教材/考试说明确有要求但未覆盖”的缺口，而不是单纯追求数量。");
lines.push("- 题目收集为可选项，不计入本盘点；以知识点覆盖为主。");
lines.push("");
const out = lines.join("\n");
if (writeReport) {
  fs.writeFileSync(path.join(outlineDir, "reports", "BREADTH-AUDIT.md"), out, "utf8");
  console.log("已写入：reports/BREADTH-AUDIT.md");
}
console.log(JSON.stringify({ categories: plan.categories.length, anchors: outline.anchorCount, points: total, headroom: headroomSum, anchorsAtCap, graph: graph ? { nodes: graph.nodes, edges: graph.edges, directions: graph.directions } : null }, null, 2));
