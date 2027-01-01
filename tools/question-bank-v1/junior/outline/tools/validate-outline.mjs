#!/usr/bin/env node
/**
 * 校验初中全科细化考点包（parts/<anchorId>.json）。
 * 用法：
 *   node outline/tools/validate-outline.mjs
 *   node outline/tools/validate-outline.mjs --only=jext-chinese,jext-math
 *   node outline/tools/validate-outline.mjs --write-report
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const outlineDir = path.resolve(here, "..");
const args = process.argv.slice(2);
const onlyArg = args.find((a) => a.startsWith("--only="));
const writeReport = args.includes("--write-report");

const plan = JSON.parse(fs.readFileSync(path.join(outlineDir, "outline-plan.json"), "utf8"));
const rules = plan.rules;
const categoryById = new Map(plan.categories.map((c) => [c.id, c]));
const only = onlyArg ? onlyArg.slice("--only=".length).split(",").map((s) => s.trim()).filter(Boolean) : null;
const selected = only ? only.map((id) => categoryById.get(id)).filter(Boolean) : plan.categories;

const errors = [];
const warnings = [];
const stats = {
  categories: [],
  points: 0,
  anchors: 0,
  byDifficulty: { basic: 0, standard: 0, challenge: 0 },
  byGrade: { 七年级: 0, 八年级: 0, 九年级: 0 },
};
const allIds = new Set();
const allTitles = new Map();

for (const catId of only ?? []) {
  if (!categoryById.has(catId)) errors.push(`未知分类：${catId}`);
}

const PART_KEYS = ["schemaVersion", "outlineVersion", "anchorId", "anchorTitle", "points"];
const POINT_KEYS = ["id", "title", "grades", "domain", "difficulty", "summary", "keyPoints", "examFocus", "commonMistakes", "aliases"];
// 注意：“待定系数法”是数学正规术语，不应当作占位词拦截；只拦截裸“待定”或其他占位说法。
const FORBIDDEN = /TODO|TBD|待补充|待定(?!系数法)|待完善|同上|见教材|见课本|略去|自行补充|https?:\/\//i;

function lintText(label, value, min, max, opts = {}) {
  if (typeof value !== "string") {
    errors.push(`${label}：应为字符串`);
    return;
  }
  const s = value;
  if (s !== s.trim()) errors.push(`${label}：首尾不得有空白`);
  if (s.includes("\n") || s.includes("\r")) errors.push(`${label}：不得包含换行`);
  if (s.length < min || s.length > max) errors.push(`${label}：长度 ${s.length}，应在 ${min}–${max} 个字符之间`);
  if (FORBIDDEN.test(s)) errors.push(`${label}：出现禁用占位/外链表述（${s.match(FORBIDDEN)?.[0]}）`);
  if (opts.endPeriod && !s.endsWith("。")) errors.push(`${label}：应以“。”结尾`);
  if (opts.noPeriod && /[。！？；]$/.test(s)) errors.push(`${label}：不应以句末标点结尾`);
}

function checkPoint(cat, anchor, p, index, seenTitles) {
  const base = `${cat.id} / ${anchor.id} / 第 ${index + 1} 点`;
  if (!p || typeof p !== "object" || Array.isArray(p)) {
    errors.push(`${base}：不是对象`);
    return;
  }
  const keys = Object.keys(p).sort();
  const expected = [...POINT_KEYS].sort();
  if (JSON.stringify(keys) !== JSON.stringify(expected)) {
    const extra = keys.filter((k) => !expected.includes(k));
    const missing = expected.filter((k) => !keys.includes(k));
    if (missing.length) errors.push(`${base}：缺少字段 ${missing.join("、")}`);
    if (extra.length) errors.push(`${base}：未知字段 ${extra.join("、")}`);
  }

  const expectedId = `jfine-${anchor.id.replace(/^jext-/, "")}-${String(index + 1).padStart(2, "0")}`;
  if (p.id !== expectedId) errors.push(`${base}：id 应为 ${expectedId}，实际为 ${String(p.id)}`);
  if (typeof p.id === "string") {
    if (allIds.has(p.id)) errors.push(`${base}：id 重复 ${p.id}`);
    allIds.add(p.id);
  }

  lintText(`${base} title`, p.title, 3, 26, { noPeriod: true });
  if (typeof p.title === "string") {
    const key = p.title.trim();
    if (seenTitles.has(key)) errors.push(`${base}：title 与 ${seenTitles.get(key)} 重复（${key}）`);
    else seenTitles.set(key, `${anchor.id}#${String(index + 1).padStart(2, "0")}`);
  }

  if (!Array.isArray(p.grades) || p.grades.length < 1 || p.grades.length > 3) {
    errors.push(`${base}：grades 应为 1–3 个年级的数组`);
  } else {
    for (const g of p.grades) {
      if (!cat.allowedGrades.includes(g)) errors.push(`${base}：grades 含不允许的年级 ${g}（允许：${cat.allowedGrades.join("、")}）`);
    }
    const idx = p.grades.map((g) => plan.rules.grades.indexOf(g));
    if (new Set(p.grades).size !== p.grades.length) errors.push(`${base}：grades 有重复`);
    for (let i = 1; i < idx.length; i++) {
      if (idx[i] < idx[i - 1]) errors.push(`${base}：grades 应按七年级→八年级→九年级排序`);
    }
  }

  if (!cat.domains.includes(p.domain)) errors.push(`${base}：domain "${String(p.domain)}" 不在本分类领域列表（${cat.domains.join("、")}）`);
  if (!rules.difficulties.includes(p.difficulty)) errors.push(`${base}：difficulty "${String(p.difficulty)}" 不合法`);

  lintText(`${base} summary`, p.summary, 18, 95, { endPeriod: true });
  if (typeof p.title === "string" && p.summary === `${p.title}。`) errors.push(`${base}：summary 不应只复述标题`);

  if (!Array.isArray(p.keyPoints) || p.keyPoints.length < rules.minKeyPoints || p.keyPoints.length > rules.maxKeyPoints) {
    errors.push(`${base}：keyPoints 应为 ${rules.minKeyPoints}–${rules.maxKeyPoints} 条`);
  } else {
    const seen = new Set();
    p.keyPoints.forEach((kp, i) => {
      lintText(`${base} keyPoints[${i + 1}]`, kp, 8, 80, { endPeriod: true });
      if (seen.has(kp)) errors.push(`${base}：keyPoints[${i + 1}] 重复`);
      seen.add(kp);
    });
  }

  lintText(`${base} examFocus`, p.examFocus, 15, 100, { endPeriod: true });

  if (!Array.isArray(p.commonMistakes) || p.commonMistakes.length < rules.minCommonMistakes || p.commonMistakes.length > rules.maxCommonMistakes) {
    errors.push(`${base}：commonMistakes 应为 ${rules.minCommonMistakes}–${rules.maxCommonMistakes} 条`);
  } else {
    const seen = new Set();
    p.commonMistakes.forEach((cm, i) => {
      lintText(`${base} commonMistakes[${i + 1}]`, cm, 8, 65, { endPeriod: true });
      if (seen.has(cm)) errors.push(`${base}：commonMistakes[${i + 1}] 重复`);
      seen.add(cm);
    });
  }

  if (!Array.isArray(p.aliases) || p.aliases.length < rules.minAliases || p.aliases.length > rules.maxAliases) {
    errors.push(`${base}：aliases 应为 ${rules.minAliases}–${rules.maxAliases} 个`);
  } else {
    const seen = new Set();
    p.aliases.forEach((a, i) => {
      lintText(`${base} aliases[${i + 1}]`, a, 2, 20, { noPeriod: true });
      if (seen.has(a)) errors.push(`${base}：aliases[${i + 1}] 重复`);
      seen.add(a);
    });
  }

  // 记录统计（仅对结构基本正确的点计数）
  if (rules.difficulties.includes(p.difficulty)) stats.byDifficulty[p.difficulty]++;
  if (Array.isArray(p.grades)) for (const g of p.grades) if (g in stats.byGrade) stats.byGrade[g]++;
}

for (const cat of selected) {
  const catStat = { id: cat.id, title: cat.title, anchors: 0, points: 0, target: cat.targetPoints, min: cat.minPoints, max: cat.maxPoints, basic: 0, standard: 0, challenge: 0, missingAnchors: [] };
  const seenTitles = new Map();
  let catPoints = 0;
  let catAnchors = 0;

  for (const anchor of cat.anchors) {
    const partPath = path.join(outlineDir, "parts", `${anchor.id}.json`);
    if (!fs.existsSync(partPath)) {
      errors.push(`${cat.id}：缺少 part 文件 parts/${anchor.id}.json（锚点“${anchor.title}”）`);
      catStat.missingAnchors.push(anchor.id);
      continue;
    }
    let part;
    try {
      part = JSON.parse(fs.readFileSync(partPath, "utf8"));
    } catch (e) {
      errors.push(`${cat.id}：${anchor.id}.json 不是合法 JSON（${e.message}）`);
      continue;
    }
    const partKeys = Object.keys(part).sort();
    if (JSON.stringify(partKeys) !== JSON.stringify([...PART_KEYS].sort())) {
      const extra = partKeys.filter((k) => !PART_KEYS.includes(k));
      const missing = PART_KEYS.filter((k) => !partKeys.includes(k));
      if (missing.length) errors.push(`${anchor.id}：part 缺少字段 ${missing.join("、")}`);
      if (extra.length) errors.push(`${anchor.id}：part 出现未知字段 ${extra.join("、")}`);
    }
    if (part.schemaVersion !== 1) errors.push(`${anchor.id}：schemaVersion 应为 1`);
    if (part.outlineVersion !== plan.outlineVersion) errors.push(`${anchor.id}：outlineVersion 应为 ${plan.outlineVersion}`);
    if (part.anchorId !== anchor.id) errors.push(`${anchor.id}：anchorId 应为 ${anchor.id}`);
    if (part.anchorTitle !== anchor.title) errors.push(`${anchor.id}：anchorTitle 应为“${anchor.title}”`);
    if (!Array.isArray(part.points)) {
      errors.push(`${anchor.id}：points 应为数组`);
      continue;
    }
    catAnchors++;
    stats.anchors++;
    const n = part.points.length;
    if (n < rules.minPerAnchor || n > rules.maxPerAnchor) {
      errors.push(`${anchor.id}：细考点数 ${n}，应在 ${rules.minPerAnchor}–${rules.maxPerAnchor} 之间`);
    }
    part.points.forEach((p, i) => {
      checkPoint(cat, anchor, p, i, seenTitles);
      if (p && p.difficulty in catStat) catStat[p.difficulty]++;
    });
    catPoints += n;
  }

  if (catPoints < cat.minPoints || catPoints > cat.maxPoints) {
    errors.push(`${cat.id}：细考点合计 ${catPoints}，应在 ${cat.minPoints}–${cat.maxPoints} 之间（目标 ${cat.targetPoints}）`);
  }
  for (const d of ["basic", "standard", "challenge"]) {
    if (catStat[d] === 0) errors.push(`${cat.id}：至少应有 1 个 difficulty=${d} 的细考点`);
  }

  catStat.anchors = catAnchors;
  catStat.points = catPoints;
  stats.categories.push(catStat);
  stats.points += catPoints;
}

// 全量运行时，检查 parts 目录里是否有计划外的 part 文件。
if (!only) {
  const partsDir = path.join(outlineDir, "parts");
  const allowedFiles = new Set(plan.categories.flatMap((c) => c.anchors.map((a) => `${a.id}.json`)));
  if (fs.existsSync(partsDir)) {
    for (const f of fs.readdirSync(partsDir).filter((x) => x.endsWith(".json"))) {
      if (!allowedFiles.has(f)) errors.push(`parts/${f}：不在 outline-plan.json 的锚点列表中`);
    }
  }
  if (stats.points < plan.allowedTotalMin || stats.points > plan.allowedTotalMax) {
    errors.push(`全量细考点合计 ${stats.points}，应在 ${plan.allowedTotalMin}–${plan.allowedTotalMax} 之间（目标 ${plan.targetPointCount}）`);
  }
}

if (writeReport && only) {
  errors.push("--write-report 只能在全量校验时使用，不能与 --only 同时使用");
}

const pass = errors.length === 0;
const header = `# 初中全科细化考点包（${plan.outlineVersion}）结构校验报告`;

function buildReport() {
  const lines = [];
  lines.push(header);
  lines.push("");
  lines.push(`- 生成时间：${new Date().toISOString()}`);
  lines.push(`- 范围：\`junior/outline/\`；锚点来源 \`junior/extension/taxonomy.json\``);
  lines.push(`- 结果：**${pass ? "PASS" : "FAIL"}（${errors.length} error / ${warnings.length} warning）**`);
  lines.push(`- 分类覆盖：${stats.categories.length}/${plan.categories.length}；锚点覆盖：${stats.anchors}/${plan.source.anchorCount}；细考点总数：${stats.points}（目标 ${plan.targetPointCount}，允许 ${plan.allowedTotalMin}–${plan.allowedTotalMax}）`);
  if (stats.points > 0) {
    lines.push(`- 难度分布：basic ${stats.byDifficulty.basic} / standard ${stats.byDifficulty.standard} / challenge ${stats.byDifficulty.challenge}`);
    lines.push(`- 年级标注：七年级 ${stats.byGrade["七年级"]} / 八年级 ${stats.byGrade["八年级"]} / 九年级 ${stats.byGrade["九年级"]}（一个细点可标注多个年级）`);
  }
  lines.push("");
  lines.push("## 错误");
  lines.push("");
  if (errors.length === 0) lines.push("无。");
  else errors.forEach((e) => lines.push(`- ${e}`));
  lines.push("");
  lines.push("## 警告");
  lines.push("");
  if (warnings.length === 0) lines.push("无。");
  else warnings.forEach((w) => lines.push(`- ${w}`));
  lines.push("");
  lines.push("## 分类统计");
  lines.push("");
  lines.push("| 分类 | 锚点 | 细考点 | 目标 | 允许范围 | basic | standard | challenge | 状态 |");
  lines.push("|---|---:|---:|---:|---|---:|---:|---:|---|");
  for (const c of stats.categories) {
    const ok = c.points >= c.min && c.points <= c.max && c.missingAnchors.length === 0;
    lines.push(`| ${c.title} (\`${c.id}\`) | ${c.anchors}/${categoryById.get(c.id).anchors.length} | ${c.points} | ${c.target} | ${c.min}–${c.max} | ${c.basic} | ${c.standard} | ${c.challenge} | ${ok ? "OK" : "CHECK"} |`);
  }
  lines.push("");
  lines.push("## 校验项说明");
  lines.push("");
  lines.push("- 覆盖：15 个分类、134 个锚点，计划外文件检查；每个锚点 4–10 个细考点，分类合计在允许范围内。");
  lines.push("- 结构：part 顶层字段、细点必填字段、ID 连续且由锚点派生、全局唯一、分类内标题唯一。");
  lines.push("- 内容形式：`summary`/`keyPoints`/`examFocus`/`commonMistakes` 为完整句且长度合规；`grades`、`domain`、`difficulty` 合法；`aliases` 1–4 个。");
  lines.push("- 禁用项：占位词、待定/待补充、外部链接、缺少关键字段等。");
  lines.push("- 本层的知识准确性与范围边界另由独立验证者逐分类复核，见 `reports/verification/`。");
  lines.push("");
  return lines.join("\n");
}

if (writeReport) {
  fs.mkdirSync(path.join(outlineDir, "reports"), { recursive: true });
  fs.writeFileSync(path.join(outlineDir, "reports", "VALIDATION.md"), buildReport(), "utf8");
  console.log("已写入：reports/VALIDATION.md");
}

if (only) {
  for (const c of stats.categories) {
    console.log(`${c.id}: 锚点 ${c.anchors}/${categoryById.get(c.id).anchors.length}，细考点 ${c.points}（目标 ${c.target}，允许 ${c.min}–${c.max}），difficulty basic ${c.basic}/standard ${c.standard}/challenge ${c.challenge}`);
  }
} else {
  console.log(`分类 ${stats.categories.length}/${plan.categories.length}，锚点 ${stats.anchors}/${plan.source.anchorCount}，细考点 ${stats.points}（目标 ${plan.targetPointCount}）`);
  console.log(`difficulty: basic ${stats.byDifficulty.basic} / standard ${stats.byDifficulty.standard} / challenge ${stats.byDifficulty.challenge}`);
}

if (errors.length) {
  console.log(`\nFAIL：${errors.length} error / ${warnings.length} warning`);
  errors.slice(0, 60).forEach((e) => console.log(`  - ${e}`));
  if (errors.length > 60) console.log(`  ... 其余 ${errors.length - 60} 条见 reports/VALIDATION.md 或重新运行查看`);
  process.exitCode = 1;
} else {
  console.log(`\nPASS（0 error / ${warnings.length} warning）`);
}
