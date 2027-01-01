#!/usr/bin/env node
/**
 * gks-1.0 高考考纲与课标知识库 · 结构校验器（只读数据）。
 *
 * 数据布局：每个学科/方向一个目录，每个模块一个 JSON 文件：
 *   syllabus/data/<slug>/<moduleId>.json
 * 每个模块文件包含 schemaVersion/syllabusVersion/subjectId/moduleId/moduleTitle/points。
 *
 * 用法：
 *   node syllabus/tools/validate-syllabus.mjs
 *   node syllabus/tools/validate-syllabus.mjs --subject=math
 *   node syllabus/tools/validate-syllabus.mjs --subject=math --module=math-comp-preparatory
 *   node syllabus/tools/validate-syllabus.mjs --write-report
 *
 * 不修改 data/；--write-report 只写 syllabus/reports/VALIDATION.md。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const SYL = path.resolve(HERE, "..");
const SENIOR = path.resolve(SYL, "..");
const EXT = path.join(SENIOR, "extension");
const DATE = "2027-01-01";
const readJson = (f) => JSON.parse(fs.readFileSync(f, "utf8").replace(/^\uFEFF/, ""));
const nonEmpty = (v) => typeof v === "string" && v.trim().length > 0;
const strLen = (s) => [...String(s || "").trim()].length;

const argv = process.argv.slice(2);
let only = null;
let onlyModule = null;
let writeReport = false;
for (const a of argv) {
  if (a.startsWith("--subject=")) only = a.slice("--subject=".length).trim();
  else if (a.startsWith("--module=")) onlyModule = a.slice("--module=".length).trim();
  else if (a === "--write-report") writeReport = true;
  else if (a === "--help" || a === "-h") {
    console.log("用法：node syllabus/tools/validate-syllabus.mjs [--subject=<slug>] [--module=<moduleId>] [--write-report]");
    process.exit(0);
  }
}

const plan = readJson(path.join(SYL, "plan.json"));
const manifest = readJson(path.join(SYL, "sources", "manifest.json"));
const gextPlan = readJson(path.join(EXT, "taxonomy-plan.json"));
const pageByResource = new Map((manifest.resources || []).map((r) => [r.id, r.pdfPages]));
const gextCategory = new Map();
for (const c of gextPlan.categories) for (const p of c.points) gextCategory.set(p.id, c.id);

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);

// ---------- 计划自检 ----------
if (plan.syllabusVersion !== "gks-1.0") err("plan.json: syllabusVersion 应为 gks-1.0");
const allSubjects = Array.isArray(plan.subjects) ? plan.subjects : [];
const gaokaoSubjects = allSubjects.filter((s) => s.layer !== "extension");
const extensionSubjects = allSubjects.filter((s) => s.layer === "extension");
const isExtension = (s) => s.layer === "extension";
if (!Array.isArray(plan.subjects) || allSubjects.length < 9) err("plan.json: 至少应有 9 门高考科目");
if (gaokaoSubjects.length !== 9) err(`plan.json: 高考科目应保持 9 门（layer 非 extension），实际 ${gaokaoSubjects.length}`);
const badLayer = allSubjects.filter((s) => s.layer !== undefined && s.layer !== "gaokao" && s.layer !== "extension");
if (badLayer.length) err(`plan.json: layer 仅允许省略、gaokao 或 extension（非法：${badLayer.map((s) => s.slug).join("、")}）`);
const targetSum = allSubjects.reduce((s, x) => s + x.targetPoints, 0);
if (targetSum !== plan.totalTargetPoints) err(`plan.json: 各学科目标点数之和 ${targetSum} ≠ totalTargetPoints ${plan.totalTargetPoints}`);
const expectedSlugs = new Set();
const seenSubjectIds = new Set();
for (const s of allSubjects) {
  if (!nonEmpty(s.slug)) { err("plan.json: 存在缺少 slug 的学科/方向"); continue; }
  if (expectedSlugs.has(s.slug)) err(`plan.json: 学科/方向 slug 重复：${s.slug}`);
  expectedSlugs.add(s.slug);
  if (!s.id || !s.id.startsWith("gks-")) err(`plan.json: 学科 id 非法（${s.id}）`);
  else if (seenSubjectIds.has(s.id)) err(`plan.json: 学科 id 重复：${s.id}`);
  seenSubjectIds.add(s.id);
  if (!nonEmpty(s.title)) err(`plan.json: ${s.slug} title 不能为空`);
  if (isExtension(s)) {
    if (s.gextCategoryId !== null && s.gextCategoryId !== undefined) err(`plan.json: ${s.slug} 为拓展方向，gextCategoryId 应为 null`);
  } else if (!nonEmpty(s.gextCategoryId) || !gextPlan.categories.some((c) => c.id === s.gextCategoryId)) err(`plan.json: ${s.slug} 的 gextCategoryId 不存在`);
  if (!nonEmpty(s.sourceResourceId) || !pageByResource.has(s.sourceResourceId)) err(`plan.json: ${s.slug} 的 sourceResourceId 未在 manifest 中`);
  if (!nonEmpty(s.scopeNote) || strLen(s.scopeNote) < 20) err(`plan.json: ${s.slug} scopeNote 不少于 20 字`);
  if (!Array.isArray(s.modules) || s.modules.length < 1) err(`plan.json: ${s.slug} 缺少 modules`);
  if (s.modules.some((m) => !nonEmpty(m.id) || !nonEmpty(m.title))) err(`plan.json: ${s.slug} 模块 id/title 不能为空`);
  if (new Set(s.modules.map((m) => m.id)).size !== s.modules.length) err(`plan.json: ${s.slug} 模块 id 重复`);
  if (!(s.targetPoints >= 1)) err(`plan.json: ${s.slug} targetPoints 非法`);
  if (!(s.minPointsPerModule >= 1)) err(`plan.json: ${s.slug} minPointsPerModule 非法`);
  const minPossible = s.modules.reduce((a, m) => a + s.minPointsPerModule, 0);
  if (minPossible > s.targetPoints) err(`plan.json: ${s.slug} 最低点数总和 ${minPossible} 超过 targetPoints ${s.targetPoints}`);
}
if (onlyModule && !only) err("--module 需要与 --subject 一起使用");
if (only && !expectedSlugs.has(only)) { console.error(`未知学科 slug：${only}`); process.exit(2); }
if (onlyModule) {
  const s = plan.subjects.find((x) => x.slug === only);
  if (s && !s.modules.some((m) => m.id === onlyModule)) { console.error(`未知模块 id：${onlyModule}（学科 ${only}）`); process.exit(2); }
}

// ---------- 知识点校验 ----------
function checkText(value, where) {
  if (typeof value !== "string") { err(`${where}: 必须是字符串`); return; }
  if (!value.trim()) { err(`${where}: 不能为空`); return; }
  if (/https?:\/\/|www\./i.test(value)) err(`${where}: 知识点正文不得包含外部链接`);
  if (/!\[[^\]]*\]\(|<img\b/i.test(value)) err(`${where}: 不得包含图片`);
  if (/\bTODO\b|\bTBD\b|待补充|待完善|PLACEHOLDER/i.test(value)) err(`${where}: 含有占位/待补充内容`);
  if (value.includes("§")) err(`${where}: 不要使用 § 作为公式定界符`);
  if (/这题有误|题目有误|可能有误/.test(value)) err(`${where}: 不应含内部校审口吻`);
}

function checkPoint(p, s, where, seenPointIds, seenTitles) {
  const pid = p.id;
  const pwhere = nonEmpty(pid) ? pid : where;
  if (!nonEmpty(pid)) err(`${where}: 缺少 id`);
  else {
    const re = new RegExp(`^gks-${s.slug}-[a-z0-9]+(?:-[a-z0-9]+)*$`);
    if (!re.test(pid)) err(`${pwhere}: id 不符合 gks-${s.slug}-<kebab> 规则`);
    if (seenPointIds.has(pid)) err(`${pwhere}: 知识点 id 重复`);
    seenPointIds.add(pid);
  }
  if (!nonEmpty(p.title) || strLen(p.title) < 2 || strLen(p.title) > 40) err(`${pwhere}: title 应为 2–40 字`);
  if (nonEmpty(p.title)) {
    const t = p.title.trim();
    if (seenTitles.has(t)) err(`${pwhere}: 知识点标题在本学科重复：${t}`);
    seenTitles.add(t);
  }
  if (!p.curriculumRef || typeof p.curriculumRef !== "object") err(`${pwhere}: 缺少 curriculumRef 对象`);
  else {
    if (!nonEmpty(p.curriculumRef.section)) err(`${pwhere}: curriculumRef.section 为空`);
    const pages = String(p.curriculumRef.pages || "");
    if (!/^PDF/.test(pages)) err(`${pwhere}: curriculumRef.pages 应以 PDF 开头`);
    if (!/页/.test(pages)) err(`${pwhere}: curriculumRef.pages 应包含“页”`);
    const nums = [...pages.matchAll(/\d+/g)].map((x) => Number(x[0]));
    if (!nums.length) err(`${pwhere}: curriculumRef.pages 缺页码`);
    const maxPage = pageByResource.get(s.sourceResourceId);
    if (maxPage && nums.some((n) => n < 1 || n > maxPage)) err(`${pwhere}: curriculumRef.pages 页码超出 PDF 页数（${maxPage}）`);
    if (nums.length >= 2 && nums[0] > nums[nums.length - 1]) err(`${pwhere}: curriculumRef.pages 页码范围顺序异常`);
  }
  if (!Array.isArray(p.contentRequirements) || p.contentRequirements.length < 2 || p.contentRequirements.length > 4) err(`${pwhere}: contentRequirements 须为 2–4 条`);
  else p.contentRequirements.forEach((x, i) => checkText(x, `${pwhere}.contentRequirements[${i}]`));

  if (!Array.isArray(p.knowledge) || p.knowledge.length < 2 || p.knowledge.length > 5) err(`${pwhere}: knowledge 须为 2–5 个块`);
  else {
    let bulletsCount = 0;
    let knowledgeChars = 0;
    for (const [ki, k] of p.knowledge.entries()) {
      if (!k || typeof k !== "object") { err(`${pwhere}.knowledge[${ki}]: 非对象`); continue; }
      if (!nonEmpty(k.heading)) err(`${pwhere}.knowledge[${ki}]: heading 为空`);
      else { checkText(k.heading, `${pwhere}.knowledge[${ki}].heading`); knowledgeChars += strLen(k.heading); }
      if (!Array.isArray(k.bullets) || k.bullets.length < 2 || k.bullets.length > 6) err(`${pwhere}.knowledge[${ki}]: bullets 须为 2–6 条`);
      else for (const [bi, b] of k.bullets.entries()) {
        checkText(b, `${pwhere}.knowledge[${ki}].bullets[${bi}]`);
        bulletsCount++;
        knowledgeChars += strLen(b);
      }
    }
    if (bulletsCount < 6) err(`${pwhere}: knowledge 要点总数 ${bulletsCount} < 6`);
    if (knowledgeChars < 220) err(`${pwhere}: knowledge 内容过短（${knowledgeChars} 字符，至少 220）`);
    else if (knowledgeChars < 320) warn(`${pwhere}: knowledge 内容偏短（${knowledgeChars} 字符，建议 ≥320）`);
  }
  if (!Array.isArray(p.formulas) || p.formulas.some((x) => !nonEmpty(x))) err(`${pwhere}: formulas 必须是非空字符串数组（可为空数组）`);
  if (!Array.isArray(p.methods) || p.methods.length < 2 || p.methods.length > 4) err(`${pwhere}: methods 须为 2–4 条`);
  else p.methods.forEach((x, i) => checkText(x, `${pwhere}.methods[${i}]`));
  if (!Array.isArray(p.commonMistakes) || p.commonMistakes.length < 1 || p.commonMistakes.length > 3) err(`${pwhere}: commonMistakes 须为 1–3 条`);
  else p.commonMistakes.forEach((x, i) => checkText(x, `${pwhere}.commonMistakes[${i}]`));
  if (!nonEmpty(p.examFocus) || strLen(p.examFocus) < 30) err(`${pwhere}: examFocus 需不少于 30 字`);
  else checkText(p.examFocus, `${pwhere}.examFocus`);
  if (p.boundary !== undefined && (!nonEmpty(p.boundary) || strLen(p.boundary) < 10)) err(`${pwhere}: boundary 若填写需不少于 10 字`);
  if (p.boundary) checkText(p.boundary, `${pwhere}.boundary`);

  if (!Array.isArray(p.relatedGext) || p.relatedGext.some((x) => !nonEmpty(x))) err(`${pwhere}: relatedGext 必须是字符串数组（可为空数组）`);
  else {
    if (p.relatedGext.length > 3) err(`${pwhere}: relatedGext 最多 3 个题组`);
    if (new Set(p.relatedGext).size !== p.relatedGext.length) err(`${pwhere}: relatedGext 不能重复`);
    for (const g of p.relatedGext) {
      if (!gextCategory.has(g)) err(`${pwhere}: relatedGext 含不存在的 gext 点 ${g}`);
      else if (!isExtension(s) && gextCategory.get(g) !== s.gextCategoryId) err(`${pwhere}: relatedGext ${g} 不属于本学科（${s.gextCategoryId}）`);
    }
  }
}

// ---------- 学科/模块读取 ----------
const results = [];
const subjectsToCheck = plan.subjects.filter((s) => !only || s.slug === only);
let totalPointsAll = 0, totalModulesAll = 0;

for (const s of subjectsToCheck) {
  const dir = path.join(SYL, "data", s.slug);
  const res = { slug: s.slug, title: s.title, layer: isExtension(s) ? "extension" : "gaokao", dir, target: s.targetPoints, points: 0, modulesDone: 0, modulesExpected: s.modules.length, relatedPoints: 0, gextGroups: new Set(), errors: 0, warnings: 0 };
  results.push(res);
  const e0 = errors.length, w0 = warnings.length;
  if (!fs.existsSync(dir) || !fs.statSync(dir).isDirectory()) { err(`${s.slug}: 缺少数据目录 data/${s.slug}/`); res.errors = errors.length - e0; res.warnings = warnings.length - w0; continue; }
  const files = fs.readdirSync(dir).filter((f) => f.endsWith(".json"));
  const allowed = new Set(s.modules.map((m) => `${m.id}.json`));
  for (const f of files) if (!allowed.has(f)) err(`${s.slug}: data/${s.slug}/ 存在未知文件 ${f}`);
  const seenPointIds = new Set();
  const seenTitles = new Set();
  const moduleList = onlyModule ? s.modules.filter((m) => m.id === onlyModule) : s.modules;
  for (const planModule of moduleList) {
    const file = path.join(dir, `${planModule.id}.json`);
    if (!fs.existsSync(file)) { err(`${s.slug}: 缺少模块文件 data/${s.slug}/${planModule.id}.json（${planModule.title}）`); continue; }
    let obj;
    try { obj = readJson(file); } catch (e) { err(`${s.slug}/${planModule.id}: JSON 解析失败：${e.message}`); continue; }
    if (obj.schemaVersion !== 1) err(`${s.slug}/${planModule.id}: schemaVersion 必须为 1`);
    if (obj.syllabusVersion !== "gks-1.0") err(`${s.slug}/${planModule.id}: syllabusVersion 必须为 gks-1.0`);
    if (obj.subjectId !== s.id) err(`${s.slug}/${planModule.id}: subjectId 应为 ${s.id}`);
    if (obj.moduleId !== planModule.id) err(`${s.slug}/${planModule.id}: moduleId 应为 ${planModule.id}`);
    if (obj.moduleTitle !== planModule.title) err(`${s.slug}/${planModule.id}: moduleTitle 应为“${planModule.title}”`);
    if (!Array.isArray(obj.points)) { err(`${s.slug}/${planModule.id}: points 必须是数组`); continue; }
    res.modulesDone++;
    if (obj.points.length < s.minPointsPerModule) err(`${s.slug}/${planModule.id}: 点数 ${obj.points.length} < 下限 ${s.minPointsPerModule}`);
    for (const [pi, p] of obj.points.entries()) {
      const where = `${s.slug}/${planModule.id}[${pi + 1}]`;
      if (!p || typeof p !== "object") { err(`${where}: 知识点非对象`); continue; }
      checkPoint(p, s, where, seenPointIds, seenTitles);
      res.points++;
      if (p.relatedGext?.length) res.relatedPoints++;
      for (const g of p.relatedGext || []) res.gextGroups.add(g);
    }
    totalModulesAll++;
  }
  totalPointsAll += res.points;
  if (!onlyModule) {
    if (res.points < s.targetPoints) err(`${s.slug}: 知识点总数 ${res.points} < 目标 ${s.targetPoints}`);
    if (res.points > s.targetPoints + 8) warn(`${s.slug}: 知识点总数 ${res.points} 超过目标 ${s.targetPoints} 较多（建议 ≤ ${s.targetPoints + 8}）`);
    if (!isExtension(s) && res.points > 0 && res.relatedPoints / res.points < 0.8) warn(`${s.slug}: 有基准题组关联的知识点比例 ${(res.relatedPoints / res.points * 100).toFixed(1)}% < 80%（当前 ${res.relatedPoints}/${res.points}）`);
  }
  res.errors = errors.length - e0;
  res.warnings = warnings.length - w0;
}

if (!only && !onlyModule && totalPointsAll < plan.totalTargetPoints) err(`全库知识点总数 ${totalPointsAll} < 目标 ${plan.totalTargetPoints}`);

// ---------- 输出 ----------
const resultText = errors.length ? `FAIL（${errors.length} error）` : "PASS（0 error）";
console.log(`# gks-1.0 知识库结构校验`);
console.log(`\n- 范围：${only ? `subject=${only}${onlyModule ? `, module=${onlyModule}` : ""}` : `全部 ${plan.subjects.length} 个学科/方向（高考科目 ${gaokaoSubjects.length} + 拓展方向 ${extensionSubjects.length}）`}`);
console.log(`- 结果：${resultText}，warning ${warnings.length}`);
for (const r of results) {
  if (onlyModule) console.log(`- ${r.title}（${r.slug}）: module=${onlyModule}；${r.points} 点；error ${r.errors} / warning ${r.warnings}`);
  else console.log(`- ${r.title}（${r.slug}${r.layer === "extension" ? "，拓展方向" : ""}）：${r.points}/${r.target} 点，${r.modulesDone}/${r.modulesExpected} 模块；关联基准题组 ${r.relatedPoints}/${r.points || 0} 点，涉及 ${r.gextGroups.size} 个 gext 题组；error ${r.errors} / warning ${r.warnings}`);
}
if (warnings.length) { console.log(`\n## 警告（${warnings.length}）`); for (const w of warnings.slice(0, 40)) console.log("- " + w); if (warnings.length > 40) console.log(`- ...另有 ${warnings.length - 40} 条警告`); }
if (errors.length) { console.log(`\n## 错误（${errors.length}）`); for (const e of errors.slice(0, 80)) console.log("- " + e); if (errors.length > 80) console.log(`- ...另有 ${errors.length - 80} 条错误`); }
else console.log("\n结构校验通过：0 error。");

if (writeReport) {
  if (only || onlyModule) { console.error("--write-report 只能在全量校验时使用"); process.exitCode = 1; }
  else {
    const lines = [];
    lines.push("# gks-1.0 知识库结构校验报告", "");
    lines.push(`- 生成时间：${new Date().toISOString()}`);
    lines.push("- 范围：`syllabus/data/<slug>/<moduleId>.json`、`plan.json`、`sources/manifest.json` 与 gext 映射");
    lines.push(`- 结果：**${resultText}**，warning ${warnings.length}`);
    lines.push(`- 学科/方向：${results.length}/${plan.subjects.length}（高考科目 ${gaokaoSubjects.length} + 拓展方向 ${extensionSubjects.length}）；已写模块文件：${results.reduce((s, r) => s + r.modulesDone, 0)}/${results.reduce((s, r) => s + r.modulesExpected, 0)}`);
    lines.push(`- 知识点：${totalPointsAll}（计划目标 ${plan.totalTargetPoints}）`);
    lines.push("");
    lines.push("## 学科/方向统计", "", "| 学科/方向 | 层次 | 知识点/目标 | 模块 | 关联题组点数 | 涉及 gext 题组 |", "|---|---|---:|---:|---:|---:|");
    for (const r of results) lines.push(`| ${r.title} | ${r.layer === "extension" ? "拓展方向" : "高考科目"} | ${r.points}/${r.target} | ${r.modulesDone}/${r.modulesExpected} | ${r.relatedPoints}/${r.points} | ${r.gextGroups.size} |`);
    lines.push("");
    if (warnings.length) { lines.push(`## 警告（${warnings.length}）`, ""); for (const w of warnings) lines.push(`- ${w}`); lines.push(""); }
    if (errors.length) { lines.push(`## 错误（${errors.length}）`, ""); for (const e of errors) lines.push(`- ${e}`); lines.push(""); }
    lines.push("## 说明", "");
    lines.push("- 本报告只覆盖结构、模块/点数下限、字段、页码合法性、关联题组与源文件；知识正确性、覆盖充分性与公式/史实/术语由独立验证者复核。");
    lines.push("- 基准题沿用 `extension/bank/points/gext-*.json`；`relatedGext` 关联的是 gext 知识点题组，不是新出题。");
    lines.push("- 拓展方向（`layer: \"extension\"`）不属于统一高考 9 科必考范围；其 `gextCategoryId` 为 `null`，`relatedGext` 可为空且不适用 80% 关联率要求；原 9 门高考科目的校验标准不变。");
    lines.push("- 生成物：`knowledge.json`、`subjects/*.md`、`INDEX.md`、`reports/COVERAGE.md` 由 `build-syllabus.mjs` 从 `data/` 重建。");
    fs.mkdirSync(path.join(SYL, "reports"), { recursive: true });
    fs.writeFileSync(path.join(SYL, "reports", "VALIDATION.md"), lines.join("\n") + "\n", "utf8");
    console.log("已写入 syllabus/reports/VALIDATION.md");
  }
}

if (errors.length) process.exitCode = 1;
