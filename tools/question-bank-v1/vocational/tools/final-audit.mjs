#!/usr/bin/env node
/**
 * 职业教育方向交接前总审计（只读）：
 *  - 盘点 v1（6 工作区）与扩展包（8 类）的点数、题数、题型/难度、答案分布；
 *  - 检查 73 个知识点均有独立验证记录且最终结论为“通过”；
 *  - 检查全局题目 ID/题干唯一、校验报告与 SUMMARY 齐全；
 *  - 不替代共享/扩展校验器，也不判断知识正确性。
 * 用法：node tools/final-audit.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(HERE, "..");
const V1 = ["voc-it", "voc-electrical", "voc-mechanical", "voc-business", "voc-health", "voc-tourism"];
const EXT = path.join(ROOT, "extension");
const issues = [];
const add = (m) => issues.push(m);

const globalIds = new Map();
const globalPrompts = new Map();
const allQuestions = [];
const perSource = [];
let totalPoints = 0;

function readJson(p) { return JSON.parse(fs.readFileSync(p, "utf8").replace(/^\uFEFF/, "")); }
function checkValidation(p, label) {
  if (!fs.existsSync(p)) { add(`${label}: 缺少校验报告 ${path.relative(ROOT, p)}`); return; }
  const text = fs.readFileSync(p, "utf8");
  if (!/PASS（0 error）/.test(text) || !/warning 0/.test(text)) add(`${label}: 校验报告不是 PASS 0 error / 0 warning`);
}
function checkVerification(verificationPath, pointId, sourceLabel) {
  if (!fs.existsSync(verificationPath)) { add(`${sourceLabel}/${pointId}: 缺少验证记录`); return false; }
  const text = fs.readFileSync(verificationPath, "utf8");
  const m = text.match(/^- 结论：(.+)$/m);
  if (!m) { add(`${sourceLabel}/${pointId}: 验证记录缺少“- 结论：”行`); return false; }
  const line = m[1];
  if (/待对照|待与|未通过|有修改后通过|待复核/.test(line)) {
    add(`${sourceLabel}/${pointId}: 验证结论未闭环（${line.slice(0, 60)}）`);
    return false;
  }
  if (!/通过/.test(line)) { add(`${sourceLabel}/${pointId}: 验证结论不是通过（${line.slice(0, 60)}）`); return false; }
  return true;
}

// ---- v1 ----
for (const ws of V1) {
  const wsDir = path.join(ROOT, ws);
  const pointsDir = path.join(wsDir, "bank", "points");
  const files = fs.existsSync(pointsDir) ? fs.readdirSync(pointsDir).filter((f) => f.endsWith(".json")).sort() : [];
  if (!files.length) add(`v1/${ws}: bank/points 为空`);
  checkValidation(path.join(wsDir, "reports", "VALIDATION.md"), `v1/${ws}`);
  if (!fs.existsSync(path.join(wsDir, "reports", "SUMMARY.md"))) add(`v1/${ws}: 缺少 reports/SUMMARY.md`);
  if (!fs.existsSync(path.join(wsDir, "bank", `${ws}.json`))) add(`v1/${ws}: 缺少星系汇总 bank/${ws}.json`);
  const kinds = { single: 0, multi: 0, short: 0 };
  const diffs = { basic: 0, standard: 0, challenge: 0 };
  const letters = { A: 0, B: 0, C: 0, D: 0 };
  let qCount = 0;
  for (const f of files) {
    const pointId = f.replace(/\.json$/, "");
    let obj;
    try { obj = readJson(path.join(pointsDir, f)); } catch (e) { add(`v1/${ws}/${f}: JSON 解析失败`); continue; }
    totalPoints++;
    checkVerification(path.join(wsDir, "reports", "verification", `${pointId}.md`), pointId, `v1/${ws}`);
    for (const q of obj.questions || []) {
      qCount++;
      allQuestions.push(q);
      if (globalIds.has(q.id)) add(`全局题目 ID 重复：${q.id}（${ws} 与 ${globalIds.get(q.id)}）`);
      else globalIds.set(q.id, ws);
      const p = String(q.prompt || "").trim().replace(/\s+/g, " ").toLowerCase();
      if (globalPrompts.has(p)) add(`全局题干重复：${q.id}（${ws} 与 ${globalPrompts.get(p)}）`);
      else globalPrompts.set(p, `${ws}/${q.id}`);
      if (kinds[q.kind] !== undefined) kinds[q.kind]++;
      if (diffs[q.difficulty] !== undefined) diffs[q.difficulty]++;
      if (q.kind === "single" && Array.isArray(q.answer) && letters[q.answer[0]] !== undefined) letters[q.answer[0]]++;
    }
  }
  perSource.push({ label: `v1/${ws}`, points: files.length, questions: qCount, kinds, diffs, letters });
}

// ---- extension ----
const taxonomy = readJson(path.join(EXT, "taxonomy.json"));
const expectedExtPoints = taxonomy.categories.flatMap((c) => c.points.map((p) => ({ ...p, categoryId: c.id })));
const extPointsDir = path.join(EXT, "bank", "points");
const extFiles = fs.existsSync(extPointsDir) ? fs.readdirSync(extPointsDir).filter((f) => f.endsWith(".json")).sort() : [];
if (extFiles.length !== expectedExtPoints.length) add(`扩展包文件数 ${extFiles.length} ≠ taxonomy 点数 ${expectedExtPoints.length}`);
checkValidation(path.join(EXT, "reports", "VALIDATION.md"), "extension");
if (!fs.existsSync(path.join(EXT, "reports", "SUMMARY.md"))) add("extension: 缺少 reports/SUMMARY.md");
if (!fs.existsSync(path.join(EXT, "bank", "vocational-extension.json"))) add("extension: 缺少全量汇总 bank/vocational-extension.json");
for (const cat of taxonomy.categories) {
  if (!fs.existsSync(path.join(EXT, "bank", `${cat.id}.json`))) add(`extension: 缺少分类汇总 bank/${cat.id}.json`);
}
const extExpectedIds = new Set(expectedExtPoints.map((p) => p.id));
for (const f of extFiles) {
  const pointId = f.replace(/\.json$/, "");
  if (!extExpectedIds.has(pointId)) add(`extension: 多余知识点文件 ${f}`);
  if (!fs.existsSync(path.join(EXT, "points", `${pointId}.md`))) add(`extension: 缺少范围卡片 points/${pointId}.md`);
}
const extKinds = { single: 0, multi: 0, short: 0 };
const extDiffs = { basic: 0, standard: 0, challenge: 0 };
const extLetters = { A: 0, B: 0, C: 0, D: 0 };
let extQ = 0;
for (const p of expectedExtPoints) {
  const fp = path.join(extPointsDir, `${p.id}.json`);
  if (!fs.existsSync(fp)) { add(`extension: 缺少 ${p.id}.json`); continue; }
  let obj;
  try { obj = readJson(fp); } catch (e) { add(`extension/${p.id}: JSON 解析失败`); continue; }
  totalPoints++;
  checkVerification(path.join(EXT, "reports", "verification", `${p.id}.md`), p.id, "extension");
  for (const q of obj.questions || []) {
    extQ++;
    allQuestions.push(q);
    if (globalIds.has(q.id)) add(`全局题目 ID 重复：${q.id}（extension 与 ${globalIds.get(q.id)}）`);
    else globalIds.set(q.id, "extension");
    const pr = String(q.prompt || "").trim().replace(/\s+/g, " ").toLowerCase();
    if (globalPrompts.has(pr)) add(`全局题干重复：${q.id}（extension 与 ${globalPrompts.get(pr)}）`);
    else globalPrompts.set(pr, `extension/${q.id}`);
    if (extKinds[q.kind] !== undefined) extKinds[q.kind]++;
    if (extDiffs[q.difficulty] !== undefined) extDiffs[q.difficulty]++;
    if (q.kind === "single" && Array.isArray(q.answer) && extLetters[q.answer[0]] !== undefined) extLetters[q.answer[0]]++;
  }
}
perSource.push({ label: "extension", points: expectedExtPoints.length, questions: extQ, kinds: extKinds, diffs: extDiffs, letters: extLetters });

for (const s of perSource) {
  const k = s.kinds, d = s.diffs, l = s.letters;
  console.log(`${s.label}: ${s.points} 点 / ${s.questions} 题 / single ${k.single} multi ${k.multi} short ${k.short} / basic ${d.basic} standard ${d.standard} challenge ${d.challenge} / 单选 A${l.A} B${l.B} C${l.C} D${l.D}`);
}
const v1Q = perSource.filter((s) => s.label.startsWith("v1/")).reduce((n, s) => n + s.questions, 0);
const v1P = perSource.filter((s) => s.label.startsWith("v1/")).reduce((n, s) => n + s.points, 0);
console.log(`\nv1 合计：${v1P} 点 / ${v1Q} 题；扩展：${expectedExtPoints.length} 点 / ${extQ} 题；总计：${totalPoints} 点 / ${allQuestions.length} 题`);
if (allQuestions.length !== 267 || totalPoints !== 73) add(`总量期望 73 点 / 267 题，实际 ${totalPoints} 点 / ${allQuestions.length} 题`);
if (v1P !== 25 || v1Q !== 75) add(`v1 期望 25 点 / 75 题，实际 ${v1P} 点 / ${v1Q} 题`);
if (extQ !== 192) add(`扩展期望 192 题，实际 ${extQ} 题`);
// 根目录与必需文档
for (const f of ["TAXONOMY.md", "SUMMARY.md", "extension/README.md", "tools/audit-v1.mjs", "extension/tools/validate-extension.mjs", "extension/tools/audit-extension-targets.mjs"]) {
  if (!fs.existsSync(path.join(ROOT, f))) add(`缺少 ${f}`);
}
if (issues.length) {
  console.log(`\n问题（${issues.length}）：`);
  for (const i of issues) console.log(`- ${i}`);
  process.exitCode = 1;
} else {
  console.log("\n最终总审计：通过（73 点 / 267 题；验证记录 73 份；全局 ID/题干无重复；校验报告与交接文档齐全）。");
}
