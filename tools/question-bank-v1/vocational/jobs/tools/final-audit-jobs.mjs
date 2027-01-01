#!/usr/bin/env node
/**
 * 岗位优先题库（jobs）交接前总审计（只读）：
 *  - 盘点 12 岗位大类 / 80 岗位 / 1920 道岗位专项题，以及复核 v1+extension+v2+jobs 全局 ID/题干唯一；
 *  - 检查 80 份独立验证记录最终结论、校验报告、汇总与交接文档；
 *  - 检查 80 个岗位题包（96 题/包）与 160 套岗位模拟卷（40 题/100 分/90 分钟、A/B 专业题不重复、覆盖 24 专项题与 3 门关联课程、答案与来源一致）；
 *  - 不替代 validate-jobs 与独立知识复核。
 * 用法：node jobs/tools/final-audit-jobs.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const JOBS = path.resolve(HERE, "..");
const ROOT = path.resolve(JOBS, "..");
const V2 = path.join(ROOT, "v2");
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
const rel = (p) => path.relative(ROOT, p).replaceAll("\\", "/");
const tax = read(path.join(JOBS, "taxonomy.json"));
const v2tax = read(path.join(V2, "taxonomy.json"));

// ---- 1. 分类 ----
const families = new Map(tax.families.map((f) => [f.id, f]));
const v2Courses = new Map();
for (const d of v2tax.directions) for (const c of d.courses) v2Courses.set(c.id, { ...c, directionId: d.id, directionTitle: d.title });
const jobIds = new Set();
if (tax.jobs.length !== 80) add(`岗位数应为 80，实际 ${tax.jobs.length}`);
if (tax.families.length !== 12) add(`岗位大类应为 12，实际 ${tax.families.length}`);
const dirCounts = {};
for (const j of tax.jobs) {
  if (jobIds.has(j.id)) add(`岗位 ID 重复：${j.id}`);
  jobIds.add(j.id);
  if (!families.has(j.familyId)) add(`${j.id}: 未知岗位大类 ${j.familyId}`);
  if (!Array.isArray(j.mappedCourses) || j.mappedCourses.length !== 3) add(`${j.id}: 关联课程应为 3 门`);
  for (const c of j.mappedCourses || []) if (!v2Courses.has(c)) add(`${j.id}: 未知关联课程 ${c}`);
  dirCounts[j.directionId] = (dirCounts[j.directionId] || 0) + 1;
}
if (Object.keys(dirCounts).length !== 16 || Object.values(dirCounts).some((n) => n !== 5)) add(`岗位方向分布应为 16×5，实际 ${JSON.stringify(dirCounts)}`);

// ---- 2. 岗位专项题库 ----
const KINDS = { single: 0, multi: 0, short: 0 };
const DIFFS = { basic: 0, standard: 0, challenge: 0 };
const letters = { A: 0, B: 0, C: 0, D: 0 };
const combos = {};
const jobQuestionById = new Map();
const jobBankById = new Map();
const jobBanksDir = path.join(JOBS, "bank", "points");
const jobBankFiles = walk(jobBanksDir, ".json");
if (jobBankFiles.length !== 80) add(`岗位专项题库文件应为 80，实际 ${jobBankFiles.length}`);
for (const j of tax.jobs) {
  const fp = path.join(jobBanksDir, `${j.id}.json`);
  if (!fs.existsSync(fp)) { add(`缺少岗位专项题库：jobs/bank/points/${j.id}.json`); continue; }
  let doc;
  try { doc = read(fp); } catch (e) { add(`JSON 解析失败：${j.id}：${e.message}`); continue; }
  jobBankById.set(j.id, doc);
  const qs = doc.questions || [];
  if (qs.length !== 24) add(`${j.id}: 岗位专项题应为 24 道，实际 ${qs.length}`);
  const local = { single: 0, multi: 0, short: 0 };
  const localCombo = {};
  for (let n = 1; n <= 24; n++) {
    const want = `qb-${j.id}-${String(n).padStart(2, "0")}`;
    const q = qs.find((x) => x && x.id === want);
    if (!q) { add(`${j.id}: 缺少题目 ${want}`); continue; }
    if (jobQuestionById.has(want)) add(`岗位专项题 ID 重复：${want}`);
    jobQuestionById.set(want, { jobId: j.id, q });
    KINDS[q.kind] = (KINDS[q.kind] || 0) + 1;
    DIFFS[q.difficulty] = (DIFFS[q.difficulty] || 0) + 1;
    local[q.kind] = (local[q.kind] || 0) + 1;
    if (q.kind === "single") {
      if (!Array.isArray(q.answer) || q.answer.length !== 1) add(`${want}: 单选答案异常`);
      else letters[q.answer[0]] = (letters[q.answer[0]] || 0) + 1;
    } else if (q.kind === "multi") {
      const key = Array.isArray(q.answer) ? [...q.answer].sort().join("") : "";
      combos[key] = (combos[key] || 0) + 1;
      localCombo[key] = (localCombo[key] || 0) + 1;
    }
  }
  if (local.single !== 12 || local.multi !== 6 || local.short !== 6) add(`${j.id}: 题型分布应为 12/6/6，实际 ${JSON.stringify(local)}`);
  if (Object.keys(localCombo).length !== 6 || Object.values(localCombo).some((n) => n !== 1)) add(`${j.id}: 多选应六种组合各一次，实际 ${JSON.stringify(localCombo)}`);
  if (letters.A !== 0 && false) { /* no-op */ }
}
if (Object.entries(KINDS).some(([k, v]) => v !== { single: 960, multi: 480, short: 480 }[k])) add(`岗位专项题型分布应为 single 960 / multi 480 / short 480，实际 ${JSON.stringify(KINDS)}`);
if (DIFFS.basic !== 480 || DIFFS.standard !== 1440 || DIFFS.challenge !== 0) add(`岗位专项难度分布应为 basic 480 / standard 1440 / challenge 0，实际 ${JSON.stringify(DIFFS)}`);
if (["A", "B", "C", "D"].some((l) => letters[l] !== 240)) add(`岗位专项单选答案分布应为各 240，实际 ${JSON.stringify(letters)}`);
const comboList = ["AB", "ACD", "BC", "BCD", "AD", "CD"];
for (const c of comboList) if (combos[c] !== 80) add(`岗位专项多选组合 ${c} 应为 80，实际 ${combos[c] ?? 0}`);
for (const c of Object.keys(combos)) if (!comboList.includes(c)) add(`岗位专项多选出现非目标组合：${c}（${combos[c]}）`);

// ---- 3. job-specific-all ----
const allSpecificPath = path.join(JOBS, "bank", "job-specific-all.json");
let allSpecific = null;
if (!fs.existsSync(allSpecificPath)) add("缺少 jobs/bank/job-specific-all.json");
else {
  allSpecific = read(allSpecificPath);
  if (allSpecific.jobs?.length !== 80) add(`job-specific-all 岗位数应为 80，实际 ${allSpecific.jobs?.length}`);
  if (allSpecific.questionCount !== 1920) add(`job-specific-all 题数应为 1920，实际 ${allSpecific.questionCount}`);
  for (const j of allSpecific.jobs || []) {
    if (j.questionCount !== 24) add(`job-specific-all ${j.jobId}: 题数应为 24`);
    for (const q of j.questions || []) if (!jobQuestionById.has(q.id)) add(`job-specific-all 含未知题目 ${q.id}`);
  }
}

// ---- 4. 验证记录 ----
const verDir = path.join(JOBS, "reports", "verification");
const verFiles = walk(verDir, ".md");
if (verFiles.length !== 80) add(`岗位验证记录应为 80 份，实际 ${verFiles.length}`);
let passVer = 0;
const verByJob = new Map();
for (const j of tax.jobs) {
  const fp = path.join(verDir, `${j.id}.md`);
  if (!fs.existsSync(fp)) { add(`缺少岗位验证记录：reports/verification/${j.id}.md`); continue; }
  const text = fs.readFileSync(fp, "utf8");
  verByJob.set(j.id, text);
  if (!/验证者[：:]/.test(text)) add(`${j.id} 验证记录缺少“验证者”`);
  if (!/日期[：:]/.test(text)) add(`${j.id} 验证记录缺少“日期”`);
  if (!/独立/.test(text)) add(`${j.id} 验证记录缺少独立验证说明`);
  const matches = [...text.matchAll(/^(?:[-*]\s*)?结论[：:]\s*(.+)$/gm)];
  if (!matches.length) { add(`${j.id} 验证记录缺少结论行`); continue; }
  // 记录可能保留“初验—返修—复核”多个结论，以最后一条结论为最终结论
  const c = matches[matches.length - 1][1].trim();
  if (/未通过|不通过|待对照|待复核|有修改后通过|待修复/.test(c)) add(`${j.id} 验证记录结论未闭环：${c}`);
  else if (!/通过/.test(c)) add(`${j.id} 验证记录结论异常：${c}`);
  else passVer++;
}
for (const fp of verFiles) {
  const base = path.basename(fp, ".md");
  if (!jobIds.has(base)) add(`存在未登记岗位的验证记录：${rel(fp)}`);
}

// ---- 5. 岗位题包 ----
const packDir = path.join(JOBS, "bank", "jobs");
const packFiles = walk(packDir, ".json");
if (packFiles.length !== 80) add(`岗位题包应为 80 个，实际 ${packFiles.length}`);
const packById = new Map();
for (const j of tax.jobs) {
  const fp = path.join(packDir, `${j.id}.json`);
  if (!fs.existsSync(fp)) { add(`缺少岗位题包：jobs/bank/jobs/${j.id}.json`); continue; }
  let pack;
  try { pack = read(fp); } catch (e) { add(`岗位题包解析失败：${j.id}：${e.message}`); continue; }
  packById.set(j.id, pack);
  if (pack.packId !== j.id) add(`${j.id}: 题包 packId 不匹配`);
  if (pack.job?.title !== j.title) add(`${j.id}: 题包岗位标题不匹配`);
  if (pack.job?.familyId !== j.familyId) add(`${j.id}: 题包岗位大类不匹配`);
  const qs = pack.questions || [];
  if (qs.length !== 96) add(`${j.id}: 题包题目数应为 96，实际 ${qs.length}`);
  const ids = new Set(qs.map((q) => q.id));
  if (ids.size !== 96) add(`${j.id}: 题包内题目 ID 重复`);
  const jobQs = qs.filter((q) => q.origin === "job-specific");
  const mappedQs = qs.filter((q) => q.origin === "mapped-course");
  if (jobQs.length !== 24) add(`${j.id}: 题包岗位专项题应为 24，实际 ${jobQs.length}`);
  if (mappedQs.length !== 72) add(`${j.id}: 题包关联课程题应为 72，实际 ${mappedQs.length}`);
  for (let n = 1; n <= 24; n++) {
    const want = `qb-${j.id}-${String(n).padStart(2, "0")}`;
    if (!ids.has(want)) add(`${j.id}: 题包缺少岗位专项题 ${want}`);
  }
  const mappedCourses = new Set(mappedQs.map((q) => q.courseId));
  if (mappedCourses.size !== 3) add(`${j.id}: 题包关联课程未覆盖 3 门（${[...mappedCourses].join(",")}）`);
  for (const c of j.mappedCourses) if (!mappedCourses.has(c)) add(`${j.id}: 题包缺少关联课程 ${c}`);
  const packCourseSet = new Set(pack.mappedCourses?.map((c) => c.courseId));
  for (const c of j.mappedCourses) if (!packCourseSet.has(c)) add(`${j.id}: 题包 mappedCourses 摘要缺少 ${c}`);
  if (pack.summary?.jobSpecificCount !== 24 || pack.summary?.mappedCourseCount !== 72 || pack.summary?.corePackCount !== 96) add(`${j.id}: 题包 summary 计数不符`);
  if (pack.mockPapers?.length !== 2) add(`${j.id}: 题包模拟卷引用应为 2 套`);
  for (const m of pack.mockPapers || []) {
    if (!fs.existsSync(path.join(JOBS, "mock-papers", `${m.paperId}.json`))) add(`${j.id}: 题包引用的模拟卷不存在 ${m.paperId}`);
  }
}

// ---- 6. 模拟卷 ----
const mockDir = path.join(JOBS, "mock-papers");
const paperFiles = walk(mockDir, ".json");
if (paperFiles.length !== 160) add(`岗位模拟卷应为 160 套，实际 ${paperFiles.length}`);
// 来源索引
const v2PointById = new Map();
for (const fp of walk(path.join(V2, "bank", "points"), ".json")) {
  try { const p = read(fp); v2PointById.set(p.pointId, p); } catch { add(`v2 知识点解析失败：${rel(fp)}`); }
}
const sourceMap = new Map();
for (const p of v2PointById.values()) for (const q of p.questions || []) sourceMap.set(q.id, q);
for (const fp of walk(path.join(EXT, "bank", "points"), ".json")) {
  try { const p = read(fp); for (const q of p.questions || []) if (!sourceMap.has(q.id)) sourceMap.set(q.id, q); } catch { add(`extension 知识点解析失败：${rel(fp)}`); }
}
for (const [id, { q }] of jobQuestionById) sourceMap.set(id, q);

const papers = [];
const expectedPaperIds = new Set();
for (const j of tax.jobs) for (const v of ["a", "b"]) expectedPaperIds.add(`mock-${j.id.replace(/^job-/, "")}-${v}`);
for (const j of tax.jobs) {
  const suffix = j.id.replace(/^job-/, "");
  for (const v of ["a", "b"]) {
    const pid = `mock-${suffix}-${v}`;
    const fp = path.join(mockDir, `${pid}.json`);
    if (!fs.existsSync(fp)) { add(`缺少岗位模拟卷：jobs/mock-papers/${pid}.json`); continue; }
    let p;
    try { p = read(fp); } catch (e) { add(`模拟卷解析失败：${pid}：${e.message}`); continue; }
    papers.push(p);
    if (p.paperId !== pid) add(`${pid}: paperId 不匹配（${p.paperId}）`);
    if (p.jobId !== j.id) add(`${pid}: jobId 不匹配（${p.jobId}）`);
    if (p.variant !== v.toUpperCase()) add(`${pid}: variant 不匹配（${p.variant}）`);
    if (p.questionCount !== 40) add(`${pid}: questionCount 应为 40`);
    if (p.totalScore !== 100) add(`${pid}: totalScore 应为 100`);
    if (p.durationMinutes !== 90) add(`${pid}: durationMinutes 应为 90`);
    const qs = p.questions || [];
    if (qs.length !== 40) add(`${pid}: 题数应为 40，实际 ${qs.length}`);
    const ids = qs.map((q) => q.questionId);
    if (new Set(ids).size !== ids.length) add(`${pid}: 卷内题目重复`);
    const secCount = { general: 0, "pro-single": 0, "pro-multi": 0, "pro-short": 0 };
    for (const q of qs) { secCount[q.sectionId] = (secCount[q.sectionId] || 0) + 1; }
    if (secCount.general !== 8 || secCount["pro-single"] !== 18 || secCount["pro-multi"] !== 8 || secCount["pro-short"] !== 6) add(`${pid}: 部分题数不符 ${JSON.stringify(secCount)}`);
    const scoreSum = qs.reduce((s, q) => s + (q.score || 0), 0);
    if (scoreSum !== 100) add(`${pid}: 题目分值合计 ${scoreSum} ≠ 100`);
    const originCount = { general: 0, "job-specific": 0, "mapped-course": 0 };
    for (const q of qs) originCount[q.origin] = (originCount[q.origin] || 0) + 1;
    if (originCount.general !== 8 || originCount["job-specific"] !== 12 || originCount["mapped-course"] !== 20) add(`${pid}: 来源构成不符 ${JSON.stringify(originCount)}`);
    for (const q of qs) {
      const src = sourceMap.get(q.questionId);
      if (!src) { add(`${pid}: 来源题目不存在 ${q.questionId}`); continue; }
      if (src.prompt !== q.prompt) add(`${pid}: 题干与来源不一致 ${q.questionId}`);
      if (JSON.stringify(src.options) !== JSON.stringify(q.options)) add(`${pid}: 选项与来源不一致 ${q.questionId}`);
      if (JSON.stringify(src.answer) !== JSON.stringify(q.answer)) add(`${pid}: 答案与来源不一致 ${q.questionId}`);
      if (src.kind !== q.kind) add(`${pid}: 题型与来源不一致 ${q.questionId}`);
    }
    const pro = qs.filter((q) => q.sectionId !== "general");
    const proCourses = new Set(pro.filter((q) => q.origin === "mapped-course").map((q) => q.courseId));
    if (proCourses.size !== 3) add(`${pid}: 专业题未覆盖 3 门关联课程（${proCourses.size}）`);
    for (const sid of ["pro-single", "pro-multi", "pro-short"]) {
      const cs = new Set(qs.filter((q) => q.sectionId === sid && q.origin === "mapped-course").map((q) => q.courseId));
      if (cs.size !== 3) add(`${pid}: ${sid} 关联课程未覆盖 3 门（${cs.size}）`);
    }
    const gs = new Set(qs.filter((q) => q.sectionId === "pro-single" && q.origin === "job-specific").map((q) => q.questionId));
    if (gs.size !== 6) add(`${pid}: 专业单选岗位专项题应为 6，实际 ${gs.size}`);
    if (qs.some((q) => q.sectionId === "pro-single" && q.origin === "job-specific" && q.difficulty !== (v === "a" ? "basic" : "standard"))) add(`${pid}: 岗位专项单选难度与卷别不符`);
    if (qs.some((q) => q.sectionId === "general" && (q.origin !== "general" || q.kind !== "single"))) add(`${pid}: 通用部分题目异常`);
    if (qs.some((q) => q.origin === "job-specific" && q.jobId !== j.id)) add(`${pid}: 岗位专项题不属于本岗`);
    if (qs.some((q) => q.origin === "job-specific" && q.sectionId !== "general" && !j.mappedCourses.length)) add(`${pid}: 岗位专项题配置异常`);
  }
}
// A/B 关系
for (const j of tax.jobs) {
  const suffix = j.id.replace(/^job-/, "");
  const a = papers.find((p) => p.paperId === `mock-${suffix}-a`);
  const b = papers.find((p) => p.paperId === `mock-${suffix}-b`);
  if (!a || !b) continue;
  const proA = new Set(a.questions.filter((q) => q.sectionId !== "general").map((q) => q.questionId));
  const dup = b.questions.filter((q) => q.sectionId !== "general" && proA.has(q.questionId)).map((q) => q.questionId);
  if (dup.length) add(`${j.id}: A/B 专业题重复 ${dup.slice(0, 5).join(",")}`);
  const combined = new Set([...a.questions, ...b.questions].filter((q) => q.origin === "job-specific").map((q) => q.questionId));
  if (combined.size !== 24) add(`${j.id}: A/B 两卷合计未覆盖 24 道岗位专项题（${combined.size}）`);
  for (let n = 1; n <= 24; n++) if (!combined.has(`qb-${j.id}-${String(n).padStart(2, "0")}`)) add(`${j.id}: A/B 两卷缺少岗位专项题 ${String(n).padStart(2, "0")}`);
}
for (const pid of expectedPaperIds) if (!papers.some((p) => p.paperId === pid)) add(`缺少预期模拟卷 ${pid}`);

// ---- 7. 索引/文档 ----
const idxPath = path.join(JOBS, "job-index.json");
let idx = null;
if (!fs.existsSync(idxPath)) add("缺少 jobs/job-index.json");
else {
  idx = read(idxPath);
  if (idx.jobs?.length !== 80) add(`job-index 岗位数应为 80，实际 ${idx.jobs?.length}`);
  if (idx.counts?.jobSpecificQuestions !== 1920 || idx.counts?.mappedCourseQuestions !== 5760 || idx.counts?.corePackQuestions !== 7680) add(`job-index 题量计数不符：${JSON.stringify(idx.counts)}`);
  if (idx.counts?.mockPapers !== 160 || idx.counts?.totalBankQuestions !== 3339) add(`job-index 模拟卷/总题量计数不符：${JSON.stringify(idx.counts)}`);
  const rowIds = new Set((idx.jobs || []).map((r) => r.jobId));
  for (const j of tax.jobs) {
    const r = (idx.jobs || []).find((x) => x.jobId === j.id);
    if (!r) { add(`job-index 缺少岗位 ${j.id}`); continue; }
    if (r.packFile !== `jobs/bank/jobs/${j.id}.json`) add(`job-index ${j.id}: 题包路径不符`);
    if (!r.mockPapers || r.mockPapers.length !== 2) add(`job-index ${j.id}: 模拟卷引用应为 2 套`);
    for (const m of r.mockPapers || []) if (!fs.existsSync(path.join(JOBS, "mock-papers", `${m.paperId}.json`))) add(`job-index ${j.id}: 引用的模拟卷不存在 ${m.paperId}`);
    if (JSON.stringify(r.mappedCourses) !== JSON.stringify(j.mappedCourses)) add(`job-index ${j.id}: 关联课程与 taxonomy 不一致`);
  }
  if (rowIds.size !== 80) add(`job-index 岗位 ID 有重复（${rowIds.size}）`);
}
const csvPath = path.join(JOBS, "job-index.csv");
if (!fs.existsSync(csvPath)) add("缺少 jobs/job-index.csv");
else {
  const lines = fs.readFileSync(csvPath, "utf8").replace(/^\uFEFF/, "").split(/\r?\n/).filter((l) => l.trim());
  if (lines.length !== 81) add(`job-index.csv 应为表头 + 80 行，实际 ${lines.length} 行`);
  if (!lines[0].startsWith("jobId,jobTitle")) add("job-index.csv 表头异常");
}
const jobCards = walk(path.join(JOBS, "points"), ".md");
if (jobCards.length !== 80) add(`岗位卡应为 80 份，实际 ${jobCards.length}`);

const requiredDocs = [
  "JOB-GUIDE.md", "SUMMARY-JOBS.md",
  "jobs/README.md", "jobs/TAXONOMY-JOBS.md", "jobs/WRITING-SPEC.md", "jobs/batches.json",
  "jobs/reports/VALIDATION.md", "jobs/reports/MOCK-VALIDATION.md", "jobs/reports/SUMMARY.md",
  "jobs/mock-papers/INDEX.md", "jobs/mock-papers/SAMPLE-PAPER.md",
];
for (const d of requiredDocs) {
  const fp = path.join(ROOT, d);
  if (!fs.existsSync(fp)) add(`缺少文档：${d}`);
  else if (fs.statSync(fp).size < 200) add(`文档内容过短：${d}`);
}
for (const d of ["JOB-GUIDE.md", "SUMMARY-JOBS.md", "jobs/README.md", "jobs/reports/SUMMARY.md"]) {
  const fp = path.join(ROOT, d);
  if (fs.existsSync(fp)) {
    const text = fs.readFileSync(fp, "utf8");
    if (/待生成|待补充|TODO|TBD|PLACEHOLDER/i.test(text)) add(`${d} 含占位/未完成标记`);
    for (const c of tax.jobs) {
      if (c.directionId === "career") continue;
    }
  }
}
// 根入口 banner
const rootSummary = fs.existsSync(path.join(ROOT, "SUMMARY.md")) ? fs.readFileSync(path.join(ROOT, "SUMMARY.md"), "utf8") : "";
if (!/JOB-GUIDE\.md/.test(rootSummary) || !/jobs\//.test(rootSummary)) add("SUMMARY.md 顶部未新增岗位优先入口说明");
const rootTax = fs.existsSync(path.join(ROOT, "TAXONOMY.md")) ? fs.readFileSync(path.join(ROOT, "TAXONOMY.md"), "utf8") : "";
if (!/JOB-GUIDE\.md/.test(rootTax) || !/岗位/.test(rootTax)) add("TAXONOMY.md 顶部未新增岗位优先说明");

// ---- 8. 全局唯一性（v1 + extension + v2 + jobs） ----
function collect(dir, recurse = true) {
  const out = [];
  for (const fp of walk(dir, ".json")) {
    let doc;
    try { doc = read(fp); } catch { add(`全库扫描 JSON 解析失败：${rel(fp)}`); continue; }
    if (!doc || !Array.isArray(doc.questions)) continue;
    for (const q of doc.questions) if (q && typeof q.id === "string") out.push({ id: q.id, prompt: q.prompt, file: rel(fp) });
  }
  return out;
}
const v1Qs = [];
for (const w of V1) {
  const dir = path.join(ROOT, w, "bank", "points");
  if (!fs.existsSync(dir)) { add(`缺少 v1 工作区题库目录：${w}/bank/points`); continue; }
  v1Qs.push(...collect(dir));
}
const extQs = collect(path.join(EXT, "bank", "points"));
const v2Qs = collect(path.join(V2, "bank", "points"));
const jobsQs = collect(jobBanksDir);
const buckets = [["v1", 75, v1Qs], ["extension", 192, extQs], ["v2", 1152, v2Qs], ["jobs", 1920, jobsQs]];
const globalIds = new Map();
const globalPrompts = new Map();
let totalQ = 0;
for (const [name, expected, list] of buckets) {
  if (list.length !== expected) add(`${name} 题目数应为 ${expected}，实际 ${list.length}`);
  totalQ += list.length;
  for (const q of list) {
    if (globalIds.has(q.id)) add(`全局题目 ID 重复：${q.id}（${globalIds.get(q.id)} 与 ${q.file}）`);
    else globalIds.set(q.id, q.file);
    const n = norm(q.prompt);
    if (n) {
      if (globalPrompts.has(n)) add(`全局题干重复：${globalPrompts.get(n)} 与 ${q.file}（${q.id}）`);
      else globalPrompts.set(n, `${q.file}（${q.id}）`);
    }
  }
}
if (totalQ !== 3339) add(`全局题目总数应为 3339，实际 ${totalQ}`);

// ---- 输出 ----
console.log("== 岗位优先题库总审计 ==");
console.log(`分类：${tax.families.length} 岗位大类 / ${tax.jobs.length} 岗位 / 16 主方向 × 5；岗位专项：1920 题（single 960 / multi 480 / short 480；basic 480 / standard 1440）`);
console.log(`回答分布：单选 A${letters.A} B${letters.B} C${letters.C} D${letters.D}；多选 ${comboList.map((c) => `${c}×${combos[c] ?? 0}`).join("、")}`);
console.log(`验证记录：${passVer}/80 通过；岗位题包：${packById.size}/80（每包 96 题 = 岗位专项 24 + 关联课程 72）；模拟卷：${papers.length}/160（40 题 / 100 分 / 90 分钟，A/B 专业题不重复，两卷合计覆盖 24 道岗位专项题）`);
console.log(`全局合计：v1 ${v1Qs.length} 题 + extension ${extQs.length} 题 + v2 ${v2Qs.length} 题 + jobs ${jobsQs.length} 题 = ${totalQ} 题；ID/题干全局无重复`);
if (issues.length) {
  console.log(`\n问题（${issues.length}）：`);
  for (const i of issues.slice(0, 80)) console.log(`- ${i}`);
  if (issues.length > 80) console.log(`- ……其余 ${issues.length - 80} 条`);
  process.exitCode = 1;
} else {
  console.log("\n最终总审计：通过（12 大类 / 80 岗位 / 1920 道岗位专项题；80 份验证记录；80 个岗位题包；160 套岗位模拟卷；全局 3339 题 ID/题干无重复；文档与索引齐全）。");
}
