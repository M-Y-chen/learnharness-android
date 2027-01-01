#!/usr/bin/env node
/**
 * 专业章节题库 v2 交接前总审计（只读）：
 *  - 盘点 16 方向 / 48 课 / 288 点 / 1152 题，以及复核 v1+extension+v2 全局 ID/题干唯一；
 *  - 检查 288 份独立验证记录最终结论、校验报告、汇总与交接文档；
 *  - 检查 32 套模拟卷（40 题/100 分/90 分钟、A/B 专业题不重复、覆盖课程与章节、答案与来源一致）；
 *  - 不替代 v2 校验器与知识复核。
 * 用法：node v2/tools/final-audit-v2.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const V2 = path.resolve(HERE, "..");
const ROOT = path.resolve(V2, "..");
const EXT = path.join(ROOT, "extension");
const V1 = ["voc-it", "voc-electrical", "voc-mechanical", "voc-business", "voc-health", "voc-tourism"];
const issues = [];
const add = (m) => issues.push(m);
const read = (p) => JSON.parse(fs.readFileSync(p, "utf8").replace(/^\uFEFF/, ""));
function walk(dir, suffix) {
  if (!fs.existsSync(dir)) return [];
  const out = [];
  for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, ent.name);
    if (ent.isDirectory()) out.push(...walk(p, suffix));
    else if (ent.isFile() && ent.name.toLowerCase().endsWith(suffix)) out.push(p);
  }
  return out;
}
const norm = (s) => String(s || "").trim().replace(/\s+/g, " ").toLowerCase();
const tax = read(path.join(V2, "taxonomy.json"));
const expected = [];
for (const d of tax.directions) for (const c of d.courses) for (const ch of c.chapters) expected.push({ pointId: `v2-${c.id}-${String(ch.no).padStart(2, "0")}`, direction: d, course: c, chapterNo: ch.no, topic: ch.title });
const expectedById = new Map(expected.map((e) => [e.pointId, e]));

// ---- v2 题目 ----
const v2Files = walk(path.join(V2, "bank", "points"), ".json");
const v2ById = new Map();
for (const fp of v2Files) {
  const obj = read(fp);
  v2ById.set(obj.pointId, { fp, obj });
}
for (const e of expected) {
  const rec = v2ById.get(e.pointId);
  if (!rec) { add(`v2 缺少知识点：${e.pointId}`); continue; }
  const want = path.join(V2, "bank", "points", e.course.id, `${e.pointId}.json`);
  if (path.resolve(rec.fp) !== path.resolve(want)) add(`v2 文件位置不符：${path.relative(V2, rec.fp)}`);
}

// ---- 全局唯一性与统计（v1 + extension + v2）----
const globalIds = new Map();
const globalPrompts = new Map();
let gQ = 0;
let v1Q = 0;
let extQ = 0;
let v2Q = 0;
const v2Stats = { single: 0, multi: 0, short: 0, basic: 0, standard: 0, challenge: 0, letters: { A: 0, B: 0, C: 0, D: 0 }, combos: {} };
function ingest(srcLabel, obj, isV2) {
  for (const q of obj.questions || []) {
    gQ++;
    if (isV2) v2Q++; else if (srcLabel.startsWith("v1/")) v1Q++; else extQ++;
    if (globalIds.has(q.id)) add(`全局题目 ID 重复：${q.id}（${srcLabel} 与 ${globalIds.get(q.id)}）`);
    else globalIds.set(q.id, srcLabel);
    const p = norm(q.prompt);
    if (globalPrompts.has(p)) add(`全局题干重复：${q.id}（${srcLabel} 与 ${globalPrompts.get(p)}）`);
    else globalPrompts.set(p, `${srcLabel}/${q.id}`);
    if (isV2) {
      if (v2Stats[q.kind] !== undefined) v2Stats[q.kind]++;
      if (v2Stats[q.difficulty] !== undefined) v2Stats[q.difficulty]++;
      if (q.kind === "single" && Array.isArray(q.answer) && v2Stats.letters[q.answer[0]] !== undefined) v2Stats.letters[q.answer[0]]++;
      if (q.kind === "multi" && Array.isArray(q.answer)) { const k = [...q.answer].sort().join(""); v2Stats.combos[k] = (v2Stats.combos[k] || 0) + 1; }
    }
  }
}
for (const ws of V1) {
  for (const fp of walk(path.join(ROOT, ws, "bank", "points"), ".json")) ingest(`v1/${ws}`, read(fp), false);
}
for (const fp of walk(path.join(EXT, "bank", "points"), ".json")) ingest("extension", read(fp), false);
for (const [pid, rec] of v2ById) ingest(`v2/${pid}`, rec.obj, true);
if (v1Q !== 75) add(`v1 题数应为 75，实际 ${v1Q}`);
if (extQ !== 192) add(`extension 题数应为 192，实际 ${extQ}`);
if (v2Q !== 1152 || v2ById.size !== 288) add(`v2 应为 288 点 / 1152 题，实际 ${v2ById.size} 点 / ${v2Q} 题`);
if (gQ !== 1419) add(`全局应为 1419 题，实际 ${gQ}`);
if (v2Stats.letters.A !== 144 || v2Stats.letters.B !== 144 || v2Stats.letters.C !== 144 || v2Stats.letters.D !== 144) add(`v2 单选答案分布应为 A/B/C/D 各 144，实际 ${JSON.stringify(v2Stats.letters)}`);
for (const c of ["AB", "ACD", "BC", "BCD", "AD", "CD"]) if ((v2Stats.combos[c] || 0) !== 48) add(`v2 多选组合 ${c} 应出现 48 次，实际 ${v2Stats.combos[c] || 0}`);

// ---- v2 验证记录 ----
let verCount = 0;
for (const e of expected) {
  const vp = path.join(V2, "reports", "verification", e.course.id, `${e.pointId}.md`);
  if (!fs.existsSync(vp)) { add(`v2 缺少验证记录：${e.course.id}/${e.pointId}.md`); continue; }
  verCount++;
  const text = fs.readFileSync(vp, "utf8");
  const m = text.match(/^(?:[-*]\s*)?结论[：:]\s*(.+)$/m);
  if (!m) { add(`v2 验证记录缺少结论行：${e.course.id}/${e.pointId}.md`); continue; }
  const line = m[1];
  if (/待对照|待与|未通过|有修改后通过|待复核/.test(line)) add(`v2 验证未闭环：${e.pointId}（${line.slice(0, 50)}）`);
  if (!/通过/.test(line)) add(`v2 验证结论不是通过：${e.pointId}（${line.slice(0, 50)}）`);
}

// ---- 模拟卷 ----
const sourceQ = new Map();
for (const [, rec] of v2ById) for (const q of rec.obj.questions || []) sourceQ.set(q.id, { q, bank: "v2", directionId: rec.obj.directionId, pointId: rec.obj.pointId, topic: rec.obj.topic });
for (const fp of walk(path.join(EXT, "bank", "points"), ".json")) {
  const o = read(fp);
  for (const q of o.questions || []) if (!sourceQ.has(q.id)) sourceQ.set(q.id, { q, bank: "extension", pointId: o.pointId, topic: o.topic });
}
const mockFiles = walk(path.join(V2, "mock-papers"), ".json");
if (mockFiles.length !== 32) add(`模拟卷应为 32 套，实际 ${mockFiles.length}`);
const papers = [];
for (const fp of mockFiles) {
  let p;
  try { p = read(fp); } catch { add(`模拟卷 JSON 解析失败：${path.basename(fp)}`); continue; }
  papers.push(p);
  const ids = (p.questions || []).map((q) => q.questionId);
  if (p.title !== `${p.directionTitle}专业企业笔试模拟卷（${p.variant}卷）`) add(`${p.paperId}: 标题不符`);
  if (p.questionCount !== 40 || (p.questions || []).length !== 40) add(`${p.paperId}: 题数不为 40`);
  if (p.totalScore !== 100 || p.durationMinutes !== 90) add(`${p.paperId}: 总分或时长不符`);
  if (new Set(ids).size !== ids.length) add(`${p.paperId}: 卷内题目重复`);
  if ((p.answerKey || []).length !== 40) add(`${p.paperId}: answerKey 数不为 40`);
  const expSec = { general: [8, 2], "pro-single": [18, 2], "pro-multi": [8, 3], "pro-short": [6, 4] };
  let total = 0;
  for (const s of p.sections || []) {
    total += s.totalScore;
    if (!expSec[s.id] || s.count !== expSec[s.id][0] || s.score !== expSec[s.id][1] || s.totalScore !== s.count * s.score) add(`${p.paperId}: 部分 ${s.id} 配置不符`);
  }
  if (total !== 100) add(`${p.paperId}: 部分分值合计 ${total} ≠ 100`);
  let seq = 0;
  for (const q of p.questions || []) {
    seq++;
    if (q.no !== seq) add(`${p.paperId}: 题号不连续`);
    const src = sourceQ.get(q.questionId);
    if (!src) { add(`${p.paperId}: 来源题目不存在 ${q.questionId}`); continue; }
    if (JSON.stringify(src.q.answer) !== JSON.stringify(q.answer)) add(`${p.paperId}: 答案与来源不一致 ${q.questionId}`);
    if (src.q.kind !== q.kind || src.q.difficulty !== q.difficulty) add(`${p.paperId}: 题型/难度与来源不一致 ${q.questionId}`);
    if (q.sectionId !== "general" && (src.bank !== "v2" || src.directionId !== p.directionId)) add(`${p.paperId}: 专业题不属于本方向 v2：${q.questionId}`);
  }
  const ps = (p.questions || []).filter((q) => q.sectionId === "pro-single");
  const pm = (p.questions || []).filter((q) => q.sectionId === "pro-multi");
  const ph = (p.questions || []).filter((q) => q.sectionId === "pro-short");
  if (new Set(ps.map((q) => q.courseId)).size !== 3) add(`${p.paperId}: 专业单选未覆盖 3 门课程`);
  if (new Set(ps.map((q) => q.topic)).size !== 18) add(`${p.paperId}: 专业单选未覆盖 18 章`);
  if (new Set(pm.map((q) => q.topic)).size < 6) add(`${p.paperId}: 多选未覆盖 6 章`);
  if (new Set(ph.map((q) => q.topic)).size < 6) add(`${p.paperId}: 简答未覆盖 6 章`);
  if (!p.questions.filter((q) => q.sectionId === "pro-single").every((q) => q.difficulty === (p.variant === "A" ? "basic" : "standard"))) add(`${p.paperId}: 专业单选难度与卷别不符`);
}
for (const d of tax.directions) {
  const a = papers.find((p) => p.directionId === d.id && p.variant === "A");
  const b = papers.find((p) => p.directionId === d.id && p.variant === "B");
  if (!a || !b) { add(`${d.id}: 缺少 A/B 模拟卷`); continue; }
  const aIds = new Set(a.questions.filter((q) => q.sectionId !== "general").map((q) => q.questionId));
  for (const q of b.questions.filter((q) => q.sectionId !== "general")) if (aIds.has(q.questionId)) add(`${d.id}: A/B 专业题重复 ${q.questionId}`);
}

// ---- 文档与汇总 ----
const needFiles = [
  "README.md", "TAXONOMY-V2.md", "taxonomy.json", "reports/VALIDATION.md", "reports/MOCK-VALIDATION.md", "reports/SUMMARY.md",
  "bank/vocational-v2.json", "mock-papers/INDEX.md", "mock-papers/SAMPLE-PAPER.md",
  "../SUMMARY-V2.md", "../SUMMARY.md", "../TAXONOMY.md",
];
for (const f of needFiles) if (!fs.existsSync(path.join(V2, f))) add(`缺少文档/汇总：${f}`);
const courseBundles = walk(path.join(V2, "bank", "courses"), ".json").length;
const dirBundles = walk(path.join(V2, "bank", "directions"), ".json").length;
if (courseBundles !== 48) add(`课程汇总应为 48，实际 ${courseBundles}`);
if (dirBundles !== 16) add(`方向汇总应为 16，实际 ${dirBundles}`);

// ---- 输出 ----
console.log("== 专业章节题库 v2 总审计 ==");
console.log(`v2：${v2ById.size} 点 / ${v2Q} 题；题型 single ${v2Stats.single} / multi ${v2Stats.multi} / short ${v2Stats.short}；难度 basic ${v2Stats.basic} / standard ${v2Stats.standard}`);
console.log(`回答分布：单选 A${v2Stats.letters.A} B${v2Stats.letters.B} C${v2Stats.letters.C} D${v2Stats.letters.D}；多选组合 ${Object.entries(v2Stats.combos).map(([k, v]) => `${k}×${v}`).join("、")}`);
console.log(`全局合计：v1 ${v1Q} 题 + extension ${extQ} 题 + v2 ${v2Q} 题 = ${gQ} 题；验证记录：v2 ${verCount}/288；模拟卷：${papers.length} 套 × 40 题`);
if (issues.length) {
  console.log(`\n问题（${issues.length}）：`);
  for (const i of issues) console.log(`- ${i}`);
  process.exitCode = 1;
} else {
  console.log("\n最终总审计：通过（16 方向 / 48 课 / 288 点 / 1152 题；288 份验证记录；32 套模拟卷；全局 1419 题 ID/题干无重复；文档齐全）。");
}
