#!/usr/bin/env node
/**
 * gks-1.0 知识库最终完整性审计（只读）。
 * 复核：官方来源哈希、9 门高考科目 + 拓展方向、模块/知识点、生成物一致性、验证报告、基准题映射与文档。
 * 用法：node syllabus/tools/audit-syllabus.mjs
 */
import fs from "node:fs";
import path from "node:path";
import crypto from "node:crypto";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const SYL = path.resolve(HERE, "..");
const SENIOR = path.resolve(SYL, "..");
const EXT = path.join(SENIOR, "extension");
const readJson = (f) => JSON.parse(fs.readFileSync(f, "utf8").replace(/^\uFEFF/, ""));
const sha = (f) => crypto.createHash("sha256").update(fs.readFileSync(f)).digest("hex");
const nonEmpty = (v) => typeof v === "string" && v.trim().length > 0;
const problems = [];
const warnings = [];
const fail = (m) => problems.push(m);
const warn = (m) => warnings.push(m);

const plan = readJson(path.join(SYL, "plan.json"));
const manifest = readJson(path.join(SYL, "sources", "manifest.json"));
const gextPlan = readJson(path.join(EXT, "taxonomy-plan.json"));
const gextById = new Map();
for (const c of gextPlan.categories) for (const p of c.points) gextById.set(p.id, { ...p, categoryId: c.id });

// ---------- 1. 来源文件 ----------
const resources = manifest.resources || [];
const requiredResourceIds = ["course-plan", "chinese", "math", "english", "politics", "history", "geography", "physics", "chemistry", "biology"];
for (const id of requiredResourceIds) if (!resources.some((r) => r.id === id)) fail(`manifest: 缺少原始来源 ${id}`);
if (resources.length < requiredResourceIds.length) fail(`manifest: 至少应保留原始 ${requiredResourceIds.length} 份 PDF，实际 ${resources.length}`);
for (const r of resources) {
  const pdfPath = path.join(SYL, "sources", r.officialFile);
  const txtPath = path.join(SYL, "sources", r.extractedText);
  if (!fs.existsSync(pdfPath)) fail(`来源 PDF 缺失：${r.officialFile}`);
  else {
    const actual = sha(pdfPath);
    if (actual !== r.sha256) fail(`来源 PDF 哈希不符：${r.officialFile}`);
    if (fs.statSync(pdfPath).size !== r.bytes) fail(`来源 PDF 大小不符：${r.officialFile}`);
  }
  if (!fs.existsSync(txtPath)) fail(`抽取文本缺失：${r.extractedText}`);
}
const officialNotice = manifest.officialNotice || {};
for (const k of ["title", "url", "archiveUrl", "archiveSha256"]) if (!nonEmpty(officialNotice[k])) fail(`manifest.officialNotice.${k} 缺失`);
if (!Array.isArray(manifest.referenceFramework) || manifest.referenceFramework.length < 2) fail("manifest.referenceFramework 应记录高考评价体系与考试大纲栏目");

// ---------- 2. 计划与数据 ----------
if (plan.syllabusVersion !== "gks-1.0") fail("plan.syllabusVersion 应为 gks-1.0");
const allSubjects = plan.subjects || [];
const isExt = (s) => s.layer === "extension";
const gaokaoSubjects = allSubjects.filter((s) => !isExt(s));
const extensionSubjects = allSubjects.filter((s) => isExt(s));
if (gaokaoSubjects.length !== 9) fail(`plan 应有 9 门高考科目（layer 非 extension），实际 ${gaokaoSubjects.length}`);
const badLayer = allSubjects.filter((s) => s.layer !== undefined && s.layer !== "gaokao" && s.layer !== "extension");
if (badLayer.length) fail(`plan layer 仅允许省略、gaokao 或 extension（非法：${badLayer.map((s) => s.slug).join("、")}）`);
let totalPoints = 0, totalModules = 0, totalRelated = 0;
const allPointIds = new Map();
const subjectData = [];
const expectedModuleTotal = plan.subjects.reduce((s, x) => s + x.modules.length, 0);
const gextGroupsAll = new Set();
for (const s of allSubjects) {
  const dir = path.join(SYL, "data", s.slug);
  if (!fs.existsSync(dir)) { fail(`缺少学科数据目录：data/${s.slug}/`); continue; }
  const mods = [];
  for (const pm of s.modules) {
    const f = path.join(dir, `${pm.id}.json`);
    if (!fs.existsSync(f)) { fail(`缺少模块文件：data/${s.slug}/${pm.id}.json`); continue; }
    let obj;
    try { obj = readJson(f); } catch (e) { fail(`${s.slug}/${pm.id}: JSON 解析失败 ${e.message}`); continue; }
    mods.push({ plan: pm, obj, points: obj.points || [] });
    totalModules++;
    totalPoints += (obj.points || []).length;
  }
  const extra = fs.readdirSync(dir).filter((f) => f.endsWith(".json") && !s.modules.some((m) => `${m.id}.json` === f));
  for (const f of extra) fail(`data/${s.slug}/ 存在额外文件 ${f}`);
  let subjRelated = 0;
  for (const m of mods) for (const p of m.points) {
    if (allPointIds.has(p.id)) fail(`知识点 ID 重复：${p.id}（${allPointIds.get(p.id)} 与 ${s.slug}）`);
    allPointIds.set(p.id, s.slug);
    if (String(p.id).includes("-mock-")) fail(`知识点 ID 仍含模拟标记：${p.id}`);
    if (p.relatedGext?.length) subjRelated++;
    for (const g of p.relatedGext || []) {
      if (!gextById.has(g)) fail(`${p.id}: relatedGext 不存在 ${g}`);
      else if (!isExt(s) && gextById.get(g).categoryId !== s.gextCategoryId) fail(`${p.id}: relatedGext 跨学科 ${g}`);
      gextGroupsAll.add(g);
    }
  }
  const count = mods.reduce((a, m) => a + m.points.length, 0);
  if (count < s.targetPoints) fail(`${s.slug}: 知识点 ${count} < 目标 ${s.targetPoints}`);
  totalRelated += subjRelated;
  subjectData.push({ plan: s, mods, count, related: subjRelated });
}
if (totalModules !== expectedModuleTotal) fail(`模块文件数 ${totalModules} ≠ 计划 ${expectedModuleTotal}`);
if (totalPoints < plan.totalTargetPoints) fail(`知识点总数 ${totalPoints} < 目标 ${plan.totalTargetPoints}`);
const gaokaoPoints = subjectData.filter((x) => !isExt(x.plan)).reduce((a, x) => a + x.count, 0);
const gaokaoRelated = subjectData.filter((x) => !isExt(x.plan)).reduce((a, x) => a + x.related, 0);
if (gaokaoPoints && gaokaoRelated / gaokaoPoints < 0.8) warn(`高考科目基准题关联比例 ${(gaokaoRelated / gaokaoPoints * 100).toFixed(1)}% < 80%`);
for (const s of subjectData) {
  if (!isExt(s.plan) && s.related / s.count < 0.8) warn(`${s.plan.slug}: 基准题关联比例 ${(s.related / s.count * 100).toFixed(1)}% < 80%`);
}

// ---------- 3. 生成物一致性 ----------
const genFiles = ["knowledge.json", "INDEX.md", "reports/COVERAGE.md", "reports/VALIDATION.md"];
for (const f of genFiles) if (!fs.existsSync(path.join(SYL, f))) fail(`缺少生成物：${f}`);
let knowledge = null;
if (fs.existsSync(path.join(SYL, "knowledge.json"))) {
  try { knowledge = readJson(path.join(SYL, "knowledge.json")); } catch (e) { fail(`knowledge.json 解析失败：${e.message}`); }
  if (knowledge) {
    if (knowledge.syllabusVersion !== "gks-1.0") fail("knowledge.json syllabusVersion 不符");
    if (knowledge.totals?.points !== totalPoints) fail(`knowledge.json points ${knowledge.totals?.points} ≠ 数据 ${totalPoints}`);
    if (knowledge.totals?.modules !== totalModules) fail(`knowledge.json modules ${knowledge.totals?.modules} ≠ 数据 ${totalModules}`);
    if (!Array.isArray(knowledge.subjects) || knowledge.subjects.length !== plan.subjects.length) fail(`knowledge.json 应有 ${plan.subjects.length} 个学科/方向`);
    const ids = new Set();
    for (const subj of knowledge.subjects || []) for (const m of subj.modules || []) for (const p of m.points || []) {
      if (ids.has(p.id)) fail(`knowledge.json 点 ID 重复 ${p.id}`);
      ids.add(p.id);
    }
    if (ids.size !== totalPoints) fail(`knowledge.json 点位数 ${ids.size} ≠ 数据 ${totalPoints}`);
  }
}
if (fs.existsSync(path.join(SYL, "reports", "VALIDATION.md"))) {
  const v = fs.readFileSync(path.join(SYL, "reports", "VALIDATION.md"), "utf8");
  if (!/PASS（0 error）/.test(v)) fail("VALIDATION.md 非 PASS（0 error）");
  if (!/warning 0/.test(v)) fail("VALIDATION.md 仍有 warning");
  if (!v.includes(`知识点：${totalPoints}`)) warn(`VALIDATION.md 记录的总点数与审计 ${totalPoints} 可能不一致`);
}
if (fs.existsSync(path.join(SYL, "INDEX.md"))) {
  const idx = fs.readFileSync(path.join(SYL, "INDEX.md"), "utf8");
  for (const id of allPointIds.keys()) if (!idx.includes(id)) fail(`INDEX.md 缺少知识点 ${id}`);
  if (!idx.includes("sources/README.md")) fail("INDEX.md 未链接来源说明");
}
const sourceFiles = new Map(resources.map((r) => [r.id, r]));
for (const s of subjectData) {
  const md = path.join(SYL, "subjects", `${s.plan.slug}.md`);
  if (!fs.existsSync(md)) { fail(`缺少学科手册：subjects/${s.plan.slug}.md`); continue; }
  const txt = fs.readFileSync(md, "utf8");
  if (!txt.includes(`知识点：${s.count} 个`) && !txt.includes(`知识点总数：**${s.count}**`)) fail(`subjects/${s.plan.slug}.md 点数与数据不一致`);
  for (const m of s.mods) {
    if (!txt.includes(m.plan.title)) fail(`subjects/${s.plan.slug}.md 未出现模块“${m.plan.title}”`);
    for (const p of m.points) if (!txt.includes(p.id)) fail(`subjects/${s.plan.slug}.md 缺少知识点 ${p.id}`);
  }
  const res = sourceFiles.get(s.plan.sourceResourceId);
  if (res && !fs.existsSync(path.join(SYL, "sources", res.officialFile))) fail(`${s.plan.slug}: 来源 PDF 不存在`);
  for (const m of s.mods) for (const p of m.points) for (const g of p.relatedGext || []) {
    if (!fs.existsSync(path.join(EXT, "points", `${g}.md`))) fail(`${p.id}: gext 范围卡不存在 ${g}`);
    if (!fs.existsSync(path.join(EXT, "bank", "points", `${g}.json`))) fail(`${p.id}: gext 题组不存在 ${g}`);
  }
}

// ---------- 4. 独立验证报告 ----------
const vdir = path.join(SYL, "reports", "verification");
const vfiles = fs.existsSync(vdir) ? fs.readdirSync(vdir).filter((f) => f.endsWith(".md")) : [];
if (vfiles.length !== plan.subjects.length) fail(`验证报告数 ${vfiles.length} ≠ 学科/方向数 ${plan.subjects.length}`);
for (const s of subjectData) {
  const rp = path.join(vdir, `${s.plan.slug}.md`);
  if (!fs.existsSync(rp)) { fail(`缺少验证报告：reports/verification/${s.plan.slug}.md`); continue; }
  const txt = fs.readFileSync(rp, "utf8");
  const m = txt.match(/^- 结论：(.+)$/m);
  if (!m) fail(`${s.plan.slug}: 验证报告缺少结论行`);
  else if (!/通过/.test(m[1]) || /未通过|待修复|待复核|有修改后通过/.test(m[1])) fail(`${s.plan.slug}: 验证结论非通过（${m[1]}）`);
  for (const k of ["验证者", "日期", "结论", "覆盖核对", "独立核验", "问题清单", "修复与复核"]) if (!txt.includes(k)) fail(`${s.plan.slug}: 验证报告缺少“${k}”`);
  if (!txt.includes(`gks-${s.plan.slug}`)) fail(`${s.plan.slug}: 验证报告未标明 gks-${s.plan.slug}`);
  for (const m of s.mods) if (!txt.includes(m.plan.id) && !txt.includes(m.plan.title)) fail(`${s.plan.slug}: 验证报告未覆盖模块 ${m.plan.id}`);
  if (/结论[：:]\s*(未通过|有修改后通过)/.test(txt)) fail(`${s.plan.slug}: 验证报告仍含未通过/有修改后通过结论`);
}
for (const f of vfiles) if (!plan.subjects.some((s) => `${s.slug}.md` === f)) fail(`验证目录存在额外报告 ${f}`);

// ---------- 5. 说明文档 ----------
for (const f of ["README.md", "AUTHORING-GUIDE.md", "sources/README.md", "reports/SUMMARY.md", "reports/WORKLOG.md"]) {
  if (!fs.existsSync(path.join(SYL, f))) warn(`说明/交接文档尚未存在：syllabus/${f}`);
}

// ---------- 输出 ----------
console.log("=== gks-1.0 知识库最终完整性审计 ===");
console.log(`来源：${resources.length} 份官方 PDF（哈希核验）；${resources.filter((r) => fs.existsSync(path.join(SYL, "sources", r.extractedText))).length} 份抽取文本`);
console.log(`数据：${plan.subjects.length} 个学科/方向（高考科目 ${gaokaoSubjects.length} + 拓展方向 ${extensionSubjects.length}）/ ${totalModules} 模块 / ${totalPoints} 个知识点（目标 ${plan.totalTargetPoints}）；关联 ${totalRelated}/${totalPoints} 点（${(totalRelated / totalPoints * 100).toFixed(1)}%），${gextGroupsAll.size} 个 gext 题组`);
for (const s of subjectData) console.log(`- ${s.plan.title}：${s.count} 点 / ${s.mods.length} 模块；关联基准题组 ${s.related}/${s.count}；模块 ${s.mods.map((m) => m.points.length).join("/")}`);
console.log(`生成物：knowledge.json、${plan.subjects.length} 份学科/方向手册、INDEX.md、COVERAGE.md、VALIDATION.md；验证报告 ${vfiles.length}/${plan.subjects.length}`);
if (warnings.length) { console.log(`\n警告（${warnings.length}）：`); for (const w of warnings) console.log("- " + w); }
if (problems.length) { console.log(`\n发现 ${problems.length} 个问题：`); for (const p of problems) console.log("- " + p); process.exitCode = 1; }
else console.log("\n最终完整性审计：全部通过（0 error）。");
