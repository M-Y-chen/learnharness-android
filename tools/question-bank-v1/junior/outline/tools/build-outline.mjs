#!/usr/bin/env node
/**
 * 合并 parts/*.json 生成：
 * - categories/<categoryId>.json
 * - outline.json
 * - fine-points.json
 * - docs/<categoryId>.md
 * - ../OUTLINE.md
 * 用法：node outline/tools/build-outline.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const outlineDir = path.resolve(here, "..");
const juniorDir = path.resolve(outlineDir, "..");
const plan = JSON.parse(fs.readFileSync(path.join(outlineDir, "outline-plan.json"), "utf8"));
const generatedAt = new Date().toISOString();
const difficultyLabel = { basic: "基础", standard: "标准", challenge: "挑战" };

function loadPart(anchor) {
  const p = path.join(outlineDir, "parts", `${anchor.id}.json`);
  if (!fs.existsSync(p)) throw new Error(`缺少 parts/${anchor.id}.json，请先完成并运行 validate-outline.mjs`);
  const part = JSON.parse(fs.readFileSync(p, "utf8"));
  if (part.anchorId !== anchor.id || part.anchorTitle !== anchor.title) {
    throw new Error(`parts/${anchor.id}.json 的 anchorId/anchorTitle 与计划不一致`);
  }
  return part;
}

const categoryOutputs = [];
const flatPoints = [];
let totalPoints = 0;
let totalAnchors = 0;
let minAnchorPointCount = Infinity;
let maxAnchorPointCount = 0;

for (const cat of plan.categories) {
  const anchors = [];
  let catPoints = 0;
  for (const anchor of cat.anchors) {
    const part = loadPart(anchor);
    const points = part.points;
    catPoints += points.length;
    minAnchorPointCount = Math.min(minAnchorPointCount, points.length);
    maxAnchorPointCount = Math.max(maxAnchorPointCount, points.length);
    totalAnchors++;
    anchors.push({
      anchorId: anchor.id,
      anchorTitle: anchor.title,
      level: anchor.level,
      targetPoints: anchor.targetPoints,
      pointCount: points.length,
      points,
    });
    for (const pt of points) {
      flatPoints.push({
        id: pt.id,
        title: pt.title,
        categoryId: cat.id,
        categoryTitle: cat.title,
        anchorId: anchor.id,
        anchorTitle: anchor.title,
        anchorLevel: anchor.level,
        grades: pt.grades,
        domain: pt.domain,
        difficulty: pt.difficulty,
        summary: pt.summary,
        keyPoints: pt.keyPoints,
        examFocus: pt.examFocus,
        commonMistakes: pt.commonMistakes,
        aliases: pt.aliases,
      });
    }
  }
  const categoryObj = {
    schemaVersion: 1,
    outlineVersion: plan.outlineVersion,
    categoryId: cat.id,
    categoryTitle: cat.title,
    officialSubject: cat.officialSubject,
    anchorCount: anchors.length,
    pointCount: catPoints,
    targetPoints: cat.targetPoints,
    allowedRange: [cat.minPoints, cat.maxPoints],
    anchors,
  };
  categoryOutputs.push(categoryObj);
  totalPoints += catPoints;
  fs.writeFileSync(path.join(outlineDir, "categories", `${cat.id}.json`), JSON.stringify(categoryObj, null, 2) + "\n", "utf8");
}

const outline = {
  schemaVersion: 1,
  outlineVersion: plan.outlineVersion,
  stageId: plan.stageId,
  generatedAt,
  title: plan.title,
  description: plan.description,
  source: {
    anchors: "../extension/taxonomy.json",
    anchorBank: "../extension/bank/points/<anchorId>.json",
    anchorCount: totalAnchors,
    note: "细考点由 134 个扩展锚点拆分而来；题目与讲解不在本层，运行时由大模型按重点卡生成；锚点 5 道精题仍在 extension/bank/points/ 中。",
  },
  targetPointCount: plan.targetPointCount,
  categoryCount: categoryOutputs.length,
  anchorCount: totalAnchors,
  pointCount: totalPoints,
  usage: {
    flatIndex: "fine-points.json",
    hierarchy: "outline.json",
    perCategory: "categories/<categoryId>.json",
    humanDocs: "docs/<categoryId>.md",
    overview: "../OUTLINE.md",
    guide: "README.md",
  },
  categories: categoryOutputs,
};
fs.writeFileSync(path.join(outlineDir, "outline.json"), JSON.stringify(outline, null, 2) + "\n", "utf8");

const flat = {
  schemaVersion: 1,
  outlineVersion: plan.outlineVersion,
  stageId: plan.stageId,
  generatedAt,
  title: plan.title,
  count: flatPoints.length,
  note: "每个细考点是一张重点卡，不含静态题；按 anchorId 可回到 extension/bank/points/<anchorId>.json 取锚点精题。",
  points: flatPoints,
};
fs.writeFileSync(path.join(outlineDir, "fine-points.json"), JSON.stringify(flat, null, 2) + "\n", "utf8");

// 分学科可读文档
for (const cat of categoryOutputs) {
  const lines = [];
  lines.push(`# ${cat.categoryTitle} · 细化考点（${cat.pointCount} 个）`);
  lines.push("");
  lines.push(`> 分类：\`${cat.categoryId}\` · 锚点：${cat.anchorCount} 个 · 细考点：${cat.pointCount} 个 · 目标：${cat.targetPoints} · 版本：${plan.outlineVersion}`);
  lines.push("> 本文件为人类阅读版，由 `tools/build-outline.mjs` 从 `parts/` 生成；机器读取请用 `categories/" + cat.categoryId + ".json` 或 `fine-points.json`。");
  lines.push("");
  lines.push("## 锚点与细点分布");
  lines.push("");
  lines.push("| 锚点 | 细考点数 | 目标 |");
  lines.push("|---|---:|---:|");
  for (const a of cat.anchors) lines.push(`| ${a.anchorTitle}（\`${a.anchorId}\`） | ${a.pointCount} | ${a.targetPoints} |`);
  lines.push("");
  lines.push("---");
  lines.push("");
  let ai = 0;
  for (const a of cat.anchors) {
    ai++;
    lines.push(`## ${ai}. ${a.anchorTitle}（${a.pointCount} 个细考点）`);
    lines.push("");
    lines.push(`- 锚点 ID：\`${a.anchorId}\``);
    lines.push(`- 锚点层级：${a.level === "advanced" ? "进阶" : "基础"}；锚点精题：\`extension/bank/points/${a.anchorId}.json\``);
    lines.push("");
    a.points.forEach((p, pi) => {
      lines.push(`### ${ai}.${pi + 1} ${p.title}`);
      lines.push("");
      lines.push(`- 细点 ID：\`${p.id}\``);
      lines.push(`- 年级：${p.grades.join("、")} · 领域：${p.domain} · 难度：${difficultyLabel[p.difficulty] || p.difficulty}`);
      lines.push(`- **一句话重点**：${p.summary}`);
      lines.push("- **关键要点**：");
      for (const kp of p.keyPoints) lines.push(`  - ${kp}`);
      lines.push(`- **常见考法**：${p.examFocus}`);
      lines.push("- **常见易错**：");
      for (const cm of p.commonMistakes) lines.push(`  - ${cm}`);
      lines.push(`- **检索词**：${p.aliases.join("、")}`);
      lines.push("");
    });
    lines.push("---");
    lines.push("");
  }
  fs.writeFileSync(path.join(outlineDir, "docs", `${cat.categoryId}.md`), lines.join("\n"), "utf8");
}

// 验证记录概况（供总览展示，不替代独立复核）
const verDir = path.join(outlineDir, "reports", "verification");
let verified = 0;
for (const cat of plan.categories) {
  const f = path.join(verDir, `${cat.id}.md`);
  if (fs.existsSync(f)) {
    const text = fs.readFileSync(f, "utf8");
    if (/结论[^\n]*通过/.test(text)) verified++;
  }
}

// 总览
const lines = [];
lines.push("# 理阶初中全科细化考点/重点卡（jext-fine-1.0）");
lines.push("");
lines.push(`> 学段：初中（\`junior\`）· 日期：2027-01-01 · 目录：\`junior/outline/\`  `);
lines.push("> 在现有 15 类 / 134 个扩展锚点、670 道精题之上，再细化出「重点卡」层：只给重点，题目与讲解由大模型在运行时按点生成。");
lines.push("");
lines.push("## 1. 这一层是什么");
lines.push("");
lines.push("- **上一层的锚点**：`extension/taxonomy.json` 的 134 个知识点，每点 5 题，见 `extension/bank/junior-extension.json`。");
lines.push(`- **这一层的细考点**：把每个锚点拆成 ${minAnchorPointCount}–${maxAnchorPointCount} 个可单独学习/练习的「重点卡」，共 **${totalPoints} 个**。`);
lines.push("- **每张重点卡包含**：所属学科与锚点、年级、领域、难度、标题、一句话重点、2–4 条关键要点、常见考法、常见易错、检索词。");
lines.push("- **不含**：静态题目、选项、答案、长篇讲解。选中细点后，把卡片上下文交给大模型实时生成；需要现成题目时，按 `anchorId` 取锚点的 5 道精题。");
lines.push("");
lines.push("## 2. 规模总览");
lines.push("");
lines.push("| 分类 | 锚点 | 细考点 | 目标 | basic | standard | challenge |");
lines.push("|---|---:|---:|---:|---:|---:|---:|");
let totalBasic = 0, totalStandard = 0, totalChallenge = 0;
for (const cat of categoryOutputs) {
  let b = 0, s = 0, c = 0;
  for (const a of cat.anchors) for (const p of a.points) {
    if (p.difficulty === "basic") b++;
    else if (p.difficulty === "standard") s++;
    else if (p.difficulty === "challenge") c++;
  }
  totalBasic += b; totalStandard += s; totalChallenge += c;
  lines.push(`| ${cat.categoryTitle}（\`${cat.categoryId}\`） | ${cat.anchorCount} | ${cat.pointCount} | ${cat.targetPoints} | ${b} | ${s} | ${c} |`);
}
lines.push(`| **合计** | **${totalAnchors}** | **${totalPoints}** | **${plan.targetPointCount}** | **${totalBasic}** | **${totalStandard}** | **${totalChallenge}** |`);
lines.push("");
lines.push("与上一层合起来：**15 类 / 134 个锚点 / " + totalPoints + " 个细考点**；锚点精题仍为 **670 道**（未改）；v1 的 35 点 / 105 题未改。");
lines.push("");
lines.push("## 3. 怎么用");
lines.push("");
lines.push("1. **App 展示重点**：读取 `outline/fine-points.json`（扁平数组，每项带 `categoryId`、`anchorId`、`grades`、`domain`、`difficulty`、`title`、`summary`）；按分类展示可读 `outline/categories/<categoryId>.json`。");
lines.push("2. **调用大模型实时出题**：选一个细考点，把 `title + summary + keyPoints + examFocus + commonMistakes + grades` 放入提示词；示例模板见 [outline/README.md](outline/README.md)。");
lines.push("3. **取现成精题**：按细点的 `anchorId` 找到 `extension/bank/points/<anchorId>.json`（锚点 5 题）或 `extension/bank/junior-extension.json`（全量）。");
lines.push("4. **变化/新增**：写入 `outline/parts/<anchorId>.json`，运行校验、合并与审计工具；不要手改生成物。");
lines.push("");
lines.push("示例（数学）：");
lines.push("");
lines.push("```text");
lines.push("数学 → 有理数与实数 → 正负数与有理数的分类 → jfine-math-real-numbers-01");
lines.push("  summary：理解正数、负数的意义，能按整数与分数或按正负性对有理数正确分类。");
lines.push("  keyPoints：0 既不是正数也不是负数，但它是整数。 / 有理数包括整数和分数……");
lines.push("  anchorId：jext-math-real-numbers → extension/bank/points/jext-math-real-numbers.json（5 道精题）");
lines.push("```");
lines.push("");
lines.push("## 4. 文件索引");
lines.push("");
lines.push("- [outline/README.md](outline/README.md)：使用说明、字段说明、运行时生成提示词模板、与锚点题库的映射。");
lines.push("- [outline/AUTHORING-GUIDE.md](outline/AUTHORING-GUIDE.md)：拆分标准、字段约束、分学科注意事项、验证流程。");
lines.push("- `outline/outline.json`：15 类 / 134 锚点 / 细考点的完整层级。");
lines.push("- `outline/fine-points.json`：全部细考点扁平数组（推荐程序读取）。");
lines.push("- `outline/categories/<categoryId>.json`：15 个分学科 JSON；`outline/docs/<categoryId>.md`：15 份分学科可读文档。");
lines.push("- `outline/reports/VALIDATION.md`：结构校验报告；`outline/reports/verification/<categoryId>.md`：独立验证记录；`outline/reports/SUMMARY.md`：交接总结。");
lines.push("");
lines.push("## 5. 质量状态");
lines.push("");
lines.push("- 结构校验：见 [outline/reports/VALIDATION.md](outline/reports/VALIDATION.md)；以最新一次全量校验为准。");
lines.push(`- 独立验证：${verified}/${plan.categories.length} 个分类已有验证记录并结论通过（最终状态见 [outline/reports/SUMMARY.md](outline/reports/SUMMARY.md)）。`);
lines.push("- 锚点 670 道精题与 v1 35 点 / 105 题保持原状，未因本层改动。");
lines.push("");
lines.push("## 6. 设计边界");
lines.push("");
lines.push("- 本层是「重点卡/细目」，不是题库；不替代锚点精题，也不替代运行时的讲解与练习生成。");
lines.push("- 持续补充按 `EXPANSION-GUIDE.md` §3 的受限例外，只为新增细点所必需的锚点追加 `scope` 说明（不改编题目、锚点 ID/标题/keyPoints/avoid）；逐轮记录见 `outline/reports/EXPANSION-LOG.md` 与 `outline/reports/EXPANSION-SCOPE-SYNC.md`；670 题总数不变。");
lines.push("- 年级与领域为学习定位参考，各地教材版本、教学进度与中考安排可能不同；以当地教材与考试说明为准。");
lines.push("- 细点范围不超出 2022 年版义务教育课程标准和初中主流教材的公共内容；不使用高中/竞赛内容充数。");
lines.push("");
fs.writeFileSync(path.join(juniorDir, "OUTLINE.md"), lines.join("\n"), "utf8");

console.log(`已生成：categories（${categoryOutputs.length}）、outline.json、fine-points.json（${totalPoints} 点）、docs（${categoryOutputs.length}）、OUTLINE.md`);
