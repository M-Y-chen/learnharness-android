#!/usr/bin/env node
/**
 * 职教知识扩充层校验器（vocational/expansion）。
 *
 * 用法（在 vocational/ 下运行）：
 *   node expansion/tools/validate-expansion.mjs --write-report --write-index
 *   node expansion/tools/validate-expansion.mjs
 *
 * 校验：
 *  - 扩充层 taxonomy.json 的结构、方向/课程/知识点 ID 唯一性与命名；
 *  - 方向 kind=new 时不得与核心方向冲突，kind=existing 时必须是核心方向且标题一致；
 *  - 每门扩充课程至少 4 个知识点；每个知识点六项核心字段（id/title/level/scope/keyPoints/sources/addedAt）齐全；
 *  - 引用（prerequisites/related/contrast）必须指向核心知识节点或扩充知识点，不得引用 job-* 或自身；
 *  - 每个知识点有对应 Markdown 卡片 points/<id>.md，含固定小节；不得有孤儿卡片；
 *  - 统计核心基线（16 方向 / 48 门 v2 课程 / 288 章 / v1 25 / ext 48 / 80 岗位 / 361 图节点）与扩充增量。
 * 仅只读核心目录；只写 expansion/reports/VALIDATION.md 与（可选）expansion/INDEX.md。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const EXP = path.resolve(here, "..");
const VOC = path.resolve(EXP, "..");
const TAX_PATH = path.join(EXP, "taxonomy.json");
const POINTS_DIR = path.join(EXP, "points");
const DRAFTS_DIR = path.join(EXP, "question-drafts");
const REPORT_PATH = path.join(EXP, "reports", "VALIDATION.md");
const INDEX_PATH = path.join(EXP, "INDEX.md");

const ALLOWED_TOP = ["schemaVersion", "stageId", "updatedAt", "description", "directions"];
const ALLOWED_DIR = ["id", "title", "kind", "rationale", "sources", "courses"];
const ALLOWED_COURSE = ["id", "title", "level", "rationale", "sources", "points"];
const ALLOWED_POINT = ["id", "title", "level", "scope", "keyPoints", "prerequisites", "related", "contrast", "sources", "jobTasks", "questionIdeas", "addedAt", "status"];
const LEVELS = ["basic", "standard", "advanced"];
const STATUSES = ["active", "review", "deprecated"];

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);
const readJson = (p) => JSON.parse(fs.readFileSync(p, "utf8").replace(/^\uFEFF/, ""));
const arr = (x) => Array.isArray(x);
const nonEmpty = (x) => typeof x === "string" && x.trim().length > 0;
const dateOk = (x) => typeof x === "string" && /^\d{4}-\d{2}-\d{2}$/.test(x);

let writeReport = false;
let writeIndex = false;
for (const a of process.argv.slice(2)) {
  if (a === "--write-report") writeReport = true;
  else if (a === "--write-index") writeIndex = true;
}

// ---------- 核心基线（只读） ----------
const core = { directions: [], courses: [], knowledgeNodes: [], graphEdges: 0, v1: 0, ext: 0, v2: 0, jobs: 0 };
let v2tax = null;
try {
  v2tax = readJson(path.join(VOC, "v2", "taxonomy.json"));
  for (const d of v2tax.directions || []) {
    core.directions.push({ id: d.id, title: d.title });
    for (const c of d.courses || []) {
      core.courses.push({ id: c.id, title: c.title, directionId: d.id });
      for (const ch of c.chapters || []) core.knowledgeNodes.push(`v2-${c.id}-${String(ch.no).padStart(2, "0")}`);
    }
  }
  core.v2 = core.knowledgeNodes.length;
} catch (e) {
  err(`无法读取核心 v2/taxonomy.json：${e.message}`);
}
const dirIdsCore = new Set(core.directions.map((d) => d.id));
const dirTitleCore = new Set(core.directions.map((d) => d.title));
const coreCourseIds = new Set(core.courses.map((c) => c.id));
const coreNodeIds = new Set(core.knowledgeNodes);
const coreNodeTitles = new Map();

try {
  const nodesDoc = readJson(path.join(VOC, "graph", "nodes.json"));
  const ids = [];
  for (const d of nodesDoc.directions || []) for (const c of d.courses || []) for (const ch of c.chapters || []) for (const p of ch.points || []) {
    ids.push(p.id);
    coreNodeIds.add(p.id);
    coreNodeTitles.set(p.id, p.title);
    if (p.layer === "v1") core.v1++;
    else if (p.layer === "extension") core.ext++;
    else if (p.layer === "v2") { /* 由 taxonomy 计数 */ }
    if (!/^v2-/.test(p.id) && p.layer !== "v1" && p.layer !== "extension") { /* 忽略 */ }
  }
  core.graphNodes = ids.length;
  // v1 / ext 精确口径：按节点清单的 layer 统计（v2 用 taxonomy 的 288）
  core.v1 = (nodesDoc.directions || []).flatMap((d) => d.courses).flatMap((c) => c.chapters).flatMap((ch) => ch.points).filter((p) => p.layer === "v1").length;
  core.ext = (nodesDoc.directions || []).flatMap((d) => d.courses).flatMap((c) => c.chapters).flatMap((ch) => ch.points).filter((p) => p.layer === "extension").length;
} catch (e) {
  err(`无法读取核心 graph/nodes.json：${e.message}`);
}
try {
  const rel = readJson(path.join(VOC, "graph", "relations.json"));
  core.graphEdges = arr(rel.edges) ? rel.edges.length : 0;
} catch (e) {
  warn(`无法读取 graph/relations.json（不影响扩充层校验）：${e.message}`);
}
try {
  const jobs = readJson(path.join(VOC, "jobs", "taxonomy.json"));
  core.jobs = arr(jobs.jobs) ? jobs.jobs.length : 0;
} catch (e) {
  warn(`无法读取 jobs/taxonomy.json（不影响扩充层校验）：${e.message}`);
}

// ---------- 扩充层 taxonomy ----------
let tax = null;
if (!fs.existsSync(TAX_PATH)) {
  err(`缺少扩充层 taxonomy.json：${path.relative(VOC, TAX_PATH)}`);
} else {
  try { tax = readJson(TAX_PATH); } catch (e) { err(`taxonomy.json 解析失败：${e.message}`); }
}
const directions = tax && arr(tax.directions) ? tax.directions : [];
const expDirIds = new Set();
const expCourseIds = new Set();
const expPointIds = new Set();
const expPointById = new Map();
const expCourseCountByDir = new Map();
const expPointCountByDir = new Map();
const levelCount = { basic: 0, standard: 0, advanced: 0 };
const allPoints = [];

if (tax) {
  for (const k of Object.keys(tax)) if (!ALLOWED_TOP.includes(k)) err(`taxonomy.json 顶层不支持字段：${k}`);
  if (tax.schemaVersion !== "1.0") err('taxonomy.json schemaVersion 必须为 "1.0"');
  if (tax.stageId !== "vocational") err('taxonomy.json stageId 必须为 "vocational"');
  if (!dateOk(tax.updatedAt)) err("taxonomy.json updatedAt 必须为 YYYY-MM-DD");
  if (!nonEmpty(tax.description)) err("taxonomy.json 缺少 description");
  if (!arr(tax.directions)) err("taxonomy.json directions 必须是数组");
}

for (const [di, d] of directions.entries()) {
  const where = `directions[${di}]${d && d.id ? "(" + d.id + ")" : ""}`;
  if (!d || typeof d !== "object" || Array.isArray(d)) { err(`${where}: 必须是对象`); continue; }
  for (const k of Object.keys(d)) if (!ALLOWED_DIR.includes(k)) err(`${where}: 不支持字段 ${k}`);
  if (!nonEmpty(d.id)) { err(`${where}: 缺少 id`); continue; }
  if (!/^[a-z][a-z0-9-]{1,30}$/.test(d.id)) err(`${where}: 方向 id 须为小写字母/数字/连字符（2–31 字符）`);
  if (expDirIds.has(d.id)) err(`扩充方向 id 重复：${d.id}`);
  expDirIds.add(d.id);
  if (!nonEmpty(d.title)) err(`${where}: 缺少 title`);
  if (!["new", "existing"].includes(d.kind)) err(`${where}: kind 必须为 new/existing（实际 ${String(d.kind)}）`);
  if (!nonEmpty(d.rationale) || d.rationale.trim().length < 10) err(`${where}: rationale 至少 10 字符，说明为什么新增/扩充该方向`);
  if (!arr(d.sources) || d.sources.length < 1 || d.sources.some((s) => !nonEmpty(s) || s.trim().length < 6)) err(`${where}: sources 至少 1 条、每条 ≥6 字符（来源名称/URL/访问日期）`);
  if (d.kind === "existing") {
    if (!dirIdsCore.has(d.id)) err(`${where}: kind=existing 但 id 不是核心 16 方向之一：${d.id}`);
    else {
      const coreTitle = core.directions.find((x) => x.id === d.id)?.title;
      if (coreTitle && d.title !== coreTitle) err(`${where}: kind=existing 的 title 必须与核心方向标题一致（应为 ${coreTitle}）`);
    }
  } else if (d.kind === "new") {
    if (dirIdsCore.has(d.id)) err(`${where}: kind=new 但 id 与核心方向冲突：${d.id}`);
    if (dirTitleCore.has(d.title)) err(`${where}: kind=new 但 title 与核心方向重复：${d.title}`);
  }
  if (!arr(d.courses) || d.courses.length < 1) { err(`${where}: 至少包含 1 门扩充课程`); continue; }
  let dirPoints = 0;
  for (const [ci, c] of d.courses.entries()) {
    const cw = `${where}.courses[${ci}]${c && c.id ? "(" + c.id + ")" : ""}`;
    if (!c || typeof c !== "object" || Array.isArray(c)) { err(`${cw}: 必须是对象`); continue; }
    for (const k of Object.keys(c)) if (!ALLOWED_COURSE.includes(k)) err(`${cw}: 不支持字段 ${k}`);
    if (!nonEmpty(c.id)) { err(`${cw}: 缺少 id`); continue; }
    if (!/^exp-[a-z0-9-]{3,60}$/.test(c.id)) err(`${cw}: 扩充课程 id 必须以 exp- 开头，仅小写字母/数字/连字符`);
    if (expCourseIds.has(c.id)) err(`扩充课程 id 重复：${c.id}`);
    expCourseIds.add(c.id);
    if (coreCourseIds.has(c.id)) err(`${cw}: 扩充课程 id 与核心课程冲突：${c.id}`);
    if (!nonEmpty(c.title)) err(`${cw}: 缺少 title`);
    if (!LEVELS.includes(c.level)) err(`${cw}: level 必须为 basic/standard/advanced`);
    if (!nonEmpty(c.rationale) || c.rationale.trim().length < 10) err(`${cw}: rationale 至少 10 字符`);
    if (!arr(c.sources) || c.sources.length < 1 || c.sources.some((s) => !nonEmpty(s) || s.trim().length < 6)) err(`${cw}: sources 至少 1 条、每条 ≥6 字符`);
    if (!arr(c.points) || c.points.length < 4) { err(`${cw}: 每门扩充课程至少 4 个知识点（目标 6–12 个）`); continue; }
    expCourseCountByDir.set(d.id, (expCourseCountByDir.get(d.id) || 0) + 1);
    for (const [pi, p] of c.points.entries()) {
      const pw = `${cw}.points[${pi}]${p && p.id ? "(" + p.id + ")" : ""}`;
      if (!p || typeof p !== "object" || Array.isArray(p)) { err(`${pw}: 必须是对象`); continue; }
      for (const k of Object.keys(p)) if (!ALLOWED_POINT.includes(k)) err(`${pw}: 不支持字段 ${k}`);
      if (!nonEmpty(p.id)) { err(`${pw}: 缺少 id`); continue; }
      if (!p.id.startsWith(`${c.id}-`)) err(`${pw}: id 必须以课程 id + "-" 开头（${c.id}-NN）`);
      if (!/^exp-[a-z0-9-]+-\d{2}$/.test(p.id)) err(`${pw}: id 须以两位数字结尾（如 ${c.id}-01）`);
      if (expPointIds.has(p.id)) err(`知识点 id 重复：${p.id}`);
      if (coreNodeIds.has(p.id)) err(`${pw}: 知识点 id 与核心节点冲突：${p.id}`);
      expPointIds.add(p.id);
      dirPoints++;
      if (!nonEmpty(p.title)) err(`${pw}: 缺少 title`);
      if (!LEVELS.includes(p.level)) err(`${pw}: level 必须为 basic/standard/advanced`);
      else levelCount[p.level]++;
      if (!nonEmpty(p.scope) || p.scope.trim().length < 15) err(`${pw}: scope 至少 15 字符，说明考查范围`);
      if (!arr(p.keyPoints) || p.keyPoints.length < 2 || p.keyPoints.some((k) => !nonEmpty(k))) err(`${pw}: keyPoints 至少 2 条非空要点`);
      if (!arr(p.sources) || p.sources.length < 1 || p.sources.some((s) => !nonEmpty(s) || s.trim().length < 8)) err(`${pw}: sources 至少 1 条、每条 ≥8 字符（来源+依据）`);
      if (!dateOk(p.addedAt)) err(`${pw}: addedAt 必须为 YYYY-MM-DD`);
      if (p.status !== undefined && !STATUSES.includes(p.status)) err(`${pw}: status 必须为 active/review/deprecated`);
      for (const lk of ["prerequisites", "related", "contrast"]) {
        if (p[lk] === undefined) continue;
        if (!arr(p[lk]) || p[lk].some((x) => !nonEmpty(x))) err(`${pw}: ${lk} 若提供必须是非空字符串数组`);
      }
      for (const lk of ["jobTasks", "questionIdeas"]) {
        if (p[lk] === undefined) continue;
        if (!arr(p[lk]) || p[lk].some((x) => !nonEmpty(x))) err(`${pw}: ${lk} 若提供必须是非空字符串数组`);
      }
      expPointById.set(p.id, p);
      allPoints.push({ ...p, directionId: d.id, directionTitle: d.title, courseId: c.id, courseTitle: c.title });
    }
  }
  expPointCountByDir.set(d.id, dirPoints);
}

// 引用检查（在收集完所有扩充知识点后）
for (const p of allPoints) {
  for (const lk of ["prerequisites", "related", "contrast"]) {
    for (const target of p[lk] || []) {
      if (target === p.id) err(`知识点 ${p.id}: ${lk} 不能引用自身`);
      if (target.startsWith("job-")) err(`知识点 ${p.id}: ${lk} 不得引用岗位节点 ${target}`);
      if (!coreNodeIds.has(target) && !expPointIds.has(target)) err(`知识点 ${p.id}: ${lk} 引用不存在：${target}`);
    }
    if (new Set(p[lk] || []).size !== (p[lk] || []).length) err(`知识点 ${p.id}: ${lk} 存在重复引用`);
  }
}

// 卡片与题目草稿
const cardFiles = fs.existsSync(POINTS_DIR) ? fs.readdirSync(POINTS_DIR).filter((f) => f.endsWith(".md")) : [];
const cardIds = new Set(cardFiles.map((f) => f.replace(/\.md$/, "")));
for (const p of allPoints) {
  const fp = path.join(POINTS_DIR, `${p.id}.md`);
  if (!fs.existsSync(fp)) { err(`缺少知识点卡片：points/${p.id}.md`); continue; }
  const text = fs.readFileSync(fp, "utf8");
  const firstLine = text.split(/\r?\n/)[0].trim();
  if (firstLine !== `# ${p.title}`) err(`卡片 points/${p.id}.md 首行标题应为 "# ${p.title}"（实际：${firstLine}）`);
  for (const marker of ["## 考查范围", "## 核心要点", "## 来源与依据"]) {
    if (!text.includes(marker)) err(`卡片 points/${p.id}.md 缺少小节：${marker}`);
  }
  if (text.length < 150) err(`卡片 points/${p.id}.md 内容过短（${text.length} 字符）`);
}
for (const id of cardIds) if (!expPointIds.has(id)) err(`存在孤儿知识点卡片：points/${id}.md（未在 taxonomy.json 登记）`);

if (fs.existsSync(DRAFTS_DIR)) {
  for (const f of fs.readdirSync(DRAFTS_DIR).filter((x) => x.endsWith(".md") && x.toLowerCase() !== "readme.md")) {
    const text = fs.readFileSync(path.join(DRAFTS_DIR, f), "utf8");
    if (!/未验证|草稿/.test(text)) warn(`题目草稿 question-drafts/${f} 未标注“未验证/草稿”，请补充说明`);
  }
}

// 标题重复提示（不阻塞）
const coreTitleLower = new Set([...coreNodeTitles.values()].map((t) => t.trim().toLowerCase()));
for (const p of allPoints) {
  if (coreTitleLower.has(p.title.trim().toLowerCase())) warn(`扩充知识点标题与核心节点标题相同：${p.id}「${p.title}」（请确认是否为不同粒度的新点，避免重复）`);
}

// ---------- 统计 ----------
const expDirectionsNew = directions.filter((d) => d.kind === "new").length;
const expDirectionsExisting = directions.filter((d) => d.kind === "existing").length;
const expCourses = expCourseIds.size;
const expPoints = expPointIds.size;
const totals = {
  directions: core.directions.length + expDirectionsNew,
  courses: core.courses.length + expCourses,
  knowledgePoints: core.graphNodes + expPoints,
  coreKnowledgePoints: core.graphNodes,
  jobs: core.jobs,
};
const byDirRows = [];
const allDirIds = [...new Set([...core.directions.map((d) => d.id), ...directions.map((d) => d.id)])];
for (const id of allDirIds) {
  const coreDir = core.directions.find((x) => x.id === id);
  const expDir = directions.find((x) => x.id === id);
  const title = coreDir?.title || expDir?.title || id;
  const coreCourseCount = core.courses.filter((c) => c.directionId === id).length;
  const coreV2Points = core.courses.filter((c) => c.directionId === id).length * 6;
  byDirRows.push({
    id, title,
    kind: coreDir ? (expDir ? "core+扩充" : "core") : "new",
    coreV2Courses: coreCourseCount,
    expCourses: expCourseCountByDir.get(id) || 0,
    expPoints: expPointCountByDir.get(id) || 0,
    expLevels: {
      basic: allPoints.filter((p) => p.directionId === id && p.level === "basic").length,
      standard: allPoints.filter((p) => p.directionId === id && p.level === "standard").length,
      advanced: allPoints.filter((p) => p.directionId === id && p.level === "advanced").length,
    },
  });
}

// ---------- 报告 ----------
const now = new Date().toISOString();
const rel = (p) => path.relative(VOC, p).replaceAll("\\", "/");
const report = [];
report.push("# 职教知识扩充层校验报告");
report.push("");
report.push(`- 生成时间：${now}`);
report.push(`- 校验器：\`expansion/tools/validate-expansion.mjs\``);
report.push(`- 扩充清单：\`expansion/taxonomy.json\`（updatedAt ${tax?.updatedAt || "—"}）`);
report.push(`- 结论：**${errors.length ? "FAIL" : "PASS"}**（error ${errors.length} / warning ${warnings.length}）`);
report.push(`- 核心基线（只读）：${core.directions.length} 方向 / ${core.courses.length} 门 v2 课程 / ${core.v2} 个 v2 章节 / v1 ${core.v1} / ext ${core.ext} / ${core.graphNodes} 个知识节点 / ${core.jobs} 个岗位 / ${core.graphEdges} 条关系边`);
report.push(`- 扩充增量：新增方向 ${expDirectionsNew} 个（另在现有方向增设 ${expDirectionsExisting} 个方向条目）/ 扩充课程 ${expCourses} 门 / 扩充知识点 ${expPoints} 个`);
report.push(`- 当前总盘：**${totals.directions} 个方向 / ${core.courses.length} 门核心课程 + ${expCourses} 门扩充课程 = ${totals.courses} 门课程 / ${totals.knowledgePoints} 个知识节点（核心 ${core.graphNodes} + 扩充 ${expPoints}）/ ${totals.jobs} 个岗位**`);
report.push(`- 扩充知识点层级：basic ${levelCount.basic} / standard ${levelCount.standard} / advanced ${levelCount.advanced}`);
report.push(`- 卡片：${cardFiles.length} 份（points/）；题目草稿：${fs.existsSync(DRAFTS_DIR) ? fs.readdirSync(DRAFTS_DIR).filter((x) => x.endsWith(".md") && x.toLowerCase() !== "readme.md").length : 0} 份（question-drafts/，均可选、未验证）`);
report.push("");
report.push("## 方向覆盖与扩充分布");
report.push("");
report.push("| 方向 id | 方向 | 来源 | 核心 v2 课程数 | 核心 v2 章节节点 | 扩充课程数 | 扩充知识点数 | 扩充层级（basic/standard/advanced） |");
report.push("|---|---|---|---:|---:|---:|---:|---|");
for (const r of byDirRows) report.push(`| ${r.id} | ${r.title} | ${r.kind} | ${r.coreV2Courses} | ${r.coreV2Courses * 6} | ${r.expCourses} | ${r.expPoints} | ${r.expLevels.basic}/${r.expLevels.standard}/${r.expLevels.advanced} |`);
report.push("");
report.push("## 已执行的校验");
report.push("");
report.push("- 扩充层顶层字段白名单（schemaVersion/stageId/updatedAt/description/directions）、schemaVersion=1.0、stageId=vocational、updatedAt、description；");
report.push("- 方向：kind=new 不得与核心 16 方向 id/标题冲突；kind=existing 必须是核心方向且标题一致；id 命名、title、rationale、sources 完整；");
report.push("- 课程：id 以 exp- 开头且不与核心课程冲突、level 枚举、rationale、sources 完整、每门课至少 4 个知识点；");
report.push("- 知识点：id 以课程 id + 两位序号结尾且唯一、不与核心节点冲突；title/level/scope/keyPoints/sources/addedAt 必填；prerequisites/related/contrast 只能引用核心知识节点或扩充知识点，不得引用自身或 job-*；");
report.push("- 卡片：每个扩充知识点必须有 points/<id>.md，首行标题匹配，含“考查范围 / 核心要点 / 来源与依据”小节；无孤儿卡片；");
report.push("- 题目草稿仅提示检查“未验证/草稿”标注，不纳入 PASS 条件；");
report.push("- 统计：核心基线实时读取 v2/taxonomy.json、graph/nodes.json、graph/relations.json、jobs/taxonomy.json；扩充计数由 taxonomy.json 重算；");
report.push("- 标题与核心节点重复仅作 warning 提示，不阻塞（不同粒度点需 QA/人工确认）；");
report.push("- 本校验不评价知识点内容的学科正确性与来源真实性；新增内容仍须由后续 QA/人工复核，题目草稿不是正式题库。");
report.push("");
report.push("## 错误");
report.push("");
if (errors.length) report.push(...errors.map((x) => `- ${x}`), ""); else report.push("无。", "");
report.push("## 提示");
report.push("");
if (warnings.length) report.push(...warnings.map((x) => `- ${x}`), ""); else report.push("无。", "");
report.push("## 说明");
report.push("");
report.push("- 扩充层与核心题库分离：本层只新增方向/课程/知识点，不修改 v1/extension/v2/jobs 题库、taxonomy、第一阶段 361 节点关系图或既有验证报告。");
report.push("- 扩充知识点进入正式题库/关系图前，需要另行完成题目编制、独立验证、课程卡/点卡与图节点接入；本层新增不代表已入正式题库。");
report.push("- 每轮扩充的对比依据、缺口清单、变更与下一步见 `GAP-ANALYSIS.md`、`BACKLOG.md`、`CHANGELOG.md` 与 `reports/CYCLE-*.md`。");
report.push("");

if (writeReport) {
  fs.mkdirSync(path.dirname(REPORT_PATH), { recursive: true });
  fs.writeFileSync(REPORT_PATH, report.join("\n") + "\n", "utf8");
}

// ---------- 自动 INDEX ----------
if (writeIndex) {
  const idx = [];
  idx.push("# 职教知识扩充层总览（自动统计）", "");
  idx.push(`> 更新时间：${tax?.updatedAt || "—"} · 自动生成：\`expansion/tools/validate-expansion.mjs --write-index\`（请勿手工改统计表；说明性文字在 README/GAP-ANALYSIS/BACKLOG）`, "");
  idx.push("## 当前总盘", "");
  idx.push("| 维度 | 核心基线 | 扩充增量 | 当前合计 |", "|---|---:|---:|---:|");
  idx.push(`| 专业方向 | ${core.directions.length} | 新方向 ${expDirectionsNew}（另在现有方向增设 ${expDirectionsExisting} 个扩充条目） | **${totals.directions}** |`);
  idx.push(`| 专业课程 | ${core.courses.length} 门 v2 课程（另有 v1/ext 归入课程） | ${expCourses} 门扩充课程 | **${core.courses.length + expCourses}** |`);
  idx.push(`| 知识节点 | ${core.graphNodes}（v1 ${core.v1} + ext ${core.ext} + v2 ${core.v2}） | ${expPoints} | **${totals.knowledgePoints}** |`);
  idx.push(`| 岗位节点 | ${core.jobs} | 0（岗位层独立，不写入本层） | **${core.jobs}** |`);
  idx.push(`| 第一阶段关系图边 | ${core.graphEdges} | 不新增（扩充层不自动入图） | ${core.graphEdges} |`);
  idx.push("");
  idx.push(`- 扩充知识点层级：basic ${levelCount.basic} / standard ${levelCount.standard} / advanced ${levelCount.advanced}`);
  idx.push(`- 扩充知识点卡片：${cardFiles.length} 份（\`points/\`）；题目草稿：${fs.existsSync(DRAFTS_DIR) ? fs.readdirSync(DRAFTS_DIR).filter((x) => x.endsWith(".md") && x.toLowerCase() !== "readme.md").length : 0} 份（\`question-drafts/\`，未验证可选）`);
  idx.push("");
  idx.push("## 方向覆盖与扩充分布", "");
  idx.push("| 方向 id | 方向 | 来源 | 核心 v2 课程数 | 核心 v2 章节节点 | 扩充课程数 | 扩充知识点数 | 扩充层级（basic/standard/advanced） |", "|---|---|---|---:|---:|---:|---:|---|");
  for (const r of byDirRows) idx.push(`| ${r.id} | ${r.title} | ${r.kind} | ${r.coreV2Courses} | ${r.coreV2Courses * 6} | ${r.expCourses} | ${r.expPoints} | ${r.expLevels.basic}/${r.expLevels.standard}/${r.expLevels.advanced} |`);
  idx.push("");
  idx.push("## 导航与流程", "");
  idx.push("- 规则、schema、每轮流程与边界：[README.md](README.md)");
  idx.push("- 外部/内部对比与缺口分析：[GAP-ANALYSIS.md](GAP-ANALYSIS.md)");
  idx.push("- 待补清单与优先级：[BACKLOG.md](BACKLOG.md)");
  idx.push("- 变更记录：[CHANGELOG.md](CHANGELOG.md)");
  idx.push("- 最近一次校验：[reports/VALIDATION.md](reports/VALIDATION.md)");
  idx.push("- 每轮报告：`reports/CYCLE-YYYYMMDD.md`；知识点卡：`points/<pointId>.md`；题目草稿（可选、未验证）：`question-drafts/`");
  idx.push("");
  idx.push("> 说明：扩充层为独立新增层；核心 v1/extension/v2/jobs 题库、第一阶段 361 节点关系图与既有验证报告不被本层的自动运行修改。扩充知识点进入正式题库/关系图前需另行完成题目编制、独立验证与接入。");
  idx.push("");
  fs.writeFileSync(INDEX_PATH, idx.join("\n") + "\n", "utf8");
}

const summary = `职教知识扩充层：${errors.length ? "FAIL" : "PASS"}（error ${errors.length} / warning ${warnings.length}）；核心 ${core.directions.length} 方向 / ${core.courses.length} 门 v2 课 / ${core.graphNodes} 个知识节点；扩充 ${expDirectionsNew} 个新方向 / ${expCourses} 门课程 / ${expPoints} 个知识点；合计 ${totals.directions} 方向 / ${totals.knowledgePoints} 个知识节点`;
console.log(summary);
if (errors.length) for (const e of errors.slice(0, 40)) console.log("错误：" + e);
if (warnings.length) for (const w of warnings.slice(0, 20)) console.log("提示：" + w);
if (writeReport) console.log(`报告已写入：${rel(REPORT_PATH)}`);
if (writeIndex) console.log(`总览已写入：${rel(INDEX_PATH)}`);
if (errors.length) process.exit(1);
