#!/usr/bin/env node
/**
 * 岗位题包与岗位模拟卷组装器（只读 v2 / extension / jobs 专项题库，写 jobs/ 生成物）。
 *
 * 产物：
 *  - jobs/bank/jobs/<jobId>.json        80 个岗位题包：岗位画像 + 24 道岗位专项题 + 72 道关联课程题（3 课 × 6 章 × 4 题）+ 2 套模拟卷引用
 *  - jobs/job-index.json / .csv         80 岗位索引（可刷题包、关联课程、模拟卷、题量、文件）
 *  - jobs/mock-papers/mock-<suffix>-a|b.json   160 套岗位模拟卷（每套 40 题 / 100 分 / 90 分钟）
 *  - jobs/mock-papers/INDEX.md、SAMPLE-PAPER.md
 *  - jobs/reports/MOCK-VALIDATION.md     组装校验报告
 *
 * 每套卷结构：
 *  - 通用职业能力：8 单选 × 2 分 = 16（v2 career 单选 + ext-career 单选，排除本岗题包内题目，按岗位轮转）
 *  - 岗位专业单选：18 × 2 分 = 36（A：岗位专项 01–06 + 关联课程 12 道 basic；B：岗位专项 07–12 + 关联课程 12 道 standard）
 *  - 岗位专业多选：8 × 3 分 = 24（A：岗位专项 13–15 + 关联课程 5；B：岗位专项 16–18 + 关联课程 5；关联 5+5 不重复）
 *  - 岗位专业简答：6 × 4 分 = 24（A：岗位专项 19–21 + 关联课程 3；B：岗位专项 22–24 + 关联课程 3；关联 3+3 不重复）
 *  A/B 专业题不重复，两卷合计覆盖该岗全部 24 道岗位专项题；所有题目与答案均来自已校验题库，组装不新增题目。
 *
 * 用法：node jobs/tools/build-job-packs.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const JOBS = path.resolve(HERE, "..");
const ROOT = path.resolve(JOBS, "..");
const EXT = path.join(ROOT, "extension");
const V2 = path.join(ROOT, "v2");
const tax = JSON.parse(fs.readFileSync(path.join(JOBS, "taxonomy.json"), "utf8"));
const v2tax = JSON.parse(fs.readFileSync(path.join(V2, "taxonomy.json"), "utf8"));
const problems = [];
const add = (m) => problems.push(m);

function walkJson(dir) {
  if (!fs.existsSync(dir)) return [];
  const out = [];
  for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, ent.name);
    if (ent.isDirectory()) out.push(...walkJson(p));
    else if (ent.isFile() && ent.name.toLowerCase().endsWith(".json")) out.push(p);
  }
  return out;
}
function loadPoints(dir) {
  const out = [];
  for (const fp of walkJson(dir)) {
    try { out.push(JSON.parse(fs.readFileSync(fp, "utf8").replace(/^\uFEFF/, ""))); }
    catch (e) { add(`JSON 解析失败：${path.relative(ROOT, fp)}`); }
  }
  return out;
}

const v2Points = loadPoints(path.join(V2, "bank", "points"));
const v2PointById = new Map(v2Points.map((p) => [p.pointId, p]));
const extPoints = loadPoints(path.join(EXT, "bank", "points"));
const familyById = new Map(tax.families.map((f) => [f.id, f]));
const v2CourseById = new Map();
for (const d of v2tax.directions) for (const c of d.courses) v2CourseById.set(c.id, { ...c, directionId: d.id, directionTitle: d.title });

// ---- 来源索引 ----
const allSource = new Map(); // questionId -> wrapper
function wrapJob(job, q) {
  return { question: q, sourceBank: "jobs", origin: "job-specific", pointId: job.id, topic: "岗位专项", jobId: job.id };
}
function wrapV2(point, q) {
  return {
    question: q, sourceBank: "v2", origin: "mapped-course",
    pointId: point.pointId, topic: point.topic, courseId: point.courseId, courseTitle: point.courseTitle,
    directionId: point.directionId, chapterNo: point.chapterNo,
  };
}
function wrapExt(point, q) {
  return { question: q, sourceBank: "extension", origin: "general", pointId: point.pointId, topic: point.topic };
}
function registerWrapper(w) {
  const id = w.question.id;
  if (allSource.has(id)) add(`来源题目 ID 重复：${id}`);
  allSource.set(id, w);
}
for (const p of v2Points) for (const q of p.questions || []) registerWrapper(wrapV2(p, q));
for (const p of extPoints) for (const q of p.questions || []) if (!allSource.has(q.id)) registerWrapper(wrapExt(p, q));

// ---- 通用题池：v2 career 单选（36） + extension ext-career 单选（12） ----
const generalPoolBase = [];
const careerDir = v2tax.directions.find((d) => d.id === "career");
if (!careerDir) add("v2 taxonomy 缺少 career 方向");
for (const c of careerDir ? careerDir.courses : []) {
  for (let ch = 1; ch <= 6; ch++) {
    const pid = `v2-${c.id}-${String(ch).padStart(2, "0")}`;
    const p = v2PointById.get(pid);
    if (!p) { add(`缺少 v2 通用知识点：${pid}`); continue; }
    for (const suffix of ["01", "02"]) {
      const q = (p.questions || []).find((x) => x.id === `qb-${p.pointId}-${suffix}`);
      if (!q) { add(`缺少 v2 通用题：qb-${pid}-${suffix}`); continue; }
      if (q.kind !== "single") add(`${q.id}: 通用题池应为单选`);
      generalPoolBase.push({ ...wrapV2(p, q), origin: "general" });
    }
  }
}
for (const p of extPoints.filter((x) => String(x.pointId || "").startsWith("ext-career-"))) {
  for (const q of p.questions || []) if (q.kind === "single") generalPoolBase.push(wrapExt(p, q));
}
if (generalPoolBase.length !== 48) add(`通用题池应为 48 题，实际 ${generalPoolBase.length}`);

// ---- 读取 80 份岗位专项题库 ----
const jobBanks = new Map();
for (const job of tax.jobs) {
  const fp = path.join(JOBS, "bank", "points", `${job.id}.json`);
  if (!fs.existsSync(fp)) { add(`缺少岗位专项题库：jobs/bank/points/${job.id}.json`); continue; }
  try { jobBanks.set(job.id, JSON.parse(fs.readFileSync(fp, "utf8").replace(/^\uFEFF/, ""))); }
  catch (e) { add(`岗位专项题库 JSON 解析失败：${job.id}：${e.message}`); }
}

// ---- 组装 ----
const SECTION_DEFS = [
  { id: "general", title: "一、通用职业能力（单项选择）", kind: "single", count: 8, score: 2 },
  { id: "pro-single", title: "二、岗位专业单项选择", kind: "single", count: 18, score: 2 },
  { id: "pro-multi", title: "三、岗位专业多项选择", kind: "multi", count: 8, score: 3 },
  { id: "pro-short", title: "四、岗位专业简答/案例", kind: "short", count: 6, score: 4 },
];

// 关联课程 18 章的交错顺序：idx = (章-1)*3 + 课程序号
function interleavedOrder(courseIds) {
  const out = [];
  for (let ch = 1; ch <= 6; ch++) for (let ci = 0; ci < courseIds.length; ci++) out.push({ ch, ci, courseId: courseIds[ci], idx: (ch - 1) * 3 + ci });
  return out;
}
const MULTI_A = [0, 2, 4, 6, 8];
const MULTI_B = [1, 3, 5, 7, 9];
const SHORT_A = [0, 8, 16];
const SHORT_B = [1, 9, 17];

function paperQuestion(w, sectionId, score) {
  const q = w.question;
  const item = {
    no: 0,
    sectionId,
    score,
    kind: q.kind,
    difficulty: q.difficulty,
    questionId: q.id,
    sourceBank: w.sourceBank,
    origin: w.origin,
    pointId: w.pointId,
    topic: w.topic,
    prompt: q.prompt,
    options: q.options,
    answer: q.answer,
    reference: q.reference,
    explanation: q.explanation,
    tags: q.tags,
    source: q.source,
  };
  if (w.jobId) item.jobId = w.jobId;
  if (w.courseId) {
    item.courseId = w.courseId;
    item.courseTitle = w.courseTitle;
    item.chapterNo = w.chapterNo;
  }
  return item;
}

function makePaper(job, jobIndex, variant, jobQs, mapped, ordered, generalPool) {
  const isA = variant === "A";
  const gpool = generalPool;
  if (gpool.length < 8) { add(`${job.id}${variant}: 通用题池不足（${gpool.length}）`); return null; }
  const offA = (jobIndex * 8) % gpool.length;
  const offset = isA ? offA : (offA + 8) % gpool.length;
  const general = [];
  for (let i = 0; i < 8; i++) general.push(gpool[(offset + i) % gpool.length]);

  const jobSingle = isA ? jobQs.slice(0, 6) : jobQs.slice(6, 12);
  const jobMulti = isA ? jobQs.slice(12, 15) : jobQs.slice(15, 18);
  const jobShort = isA ? jobQs.slice(18, 21) : jobQs.slice(21, 24);

  const mapQ = (idx, suffix) => {
    const o = ordered[idx];
    const p = v2PointById.get(`v2-${o.courseId}-${String(o.ch).padStart(2, "0")}`);
    const q = p && (p.questions || []).find((x) => x.id === `qb-${p.pointId}-${suffix}`);
    if (!q) { add(`${job.id}${variant}: 缺少关联课程题 ${o.courseId} 第 ${o.ch} 章 ${suffix}`); return null; }
    return wrapV2(p, q);
  };
  const mappedSingles = isA
    ? ordered.slice(0, 12).map((_, i) => mapQ(i, "01"))
    : ordered.slice(6, 18).map((o) => mapQ(o.idx, "02"));
  const mappedMulti = (isA ? MULTI_A : MULTI_B).map((idx) => mapQ(idx, "04"));
  const mappedShort = (isA ? SHORT_A : SHORT_B).map((idx) => mapQ(idx, "03"));
  const wrapped = [...mappedSingles, ...mappedMulti, ...mappedShort];
  if (wrapped.some((w) => !w)) return null;

  const groups = [
    { def: SECTION_DEFS[0], items: general.map((w) => ({ w, score: 2 })) },
    { def: SECTION_DEFS[1], items: [...jobSingle.map((q) => ({ w: wrapJob(job, q), score: 2 })), ...mappedSingles.map((w) => ({ w, score: 2 }))] },
    { def: SECTION_DEFS[2], items: [...jobMulti.map((q) => ({ w: wrapJob(job, q), score: 3 })), ...mappedMulti.map((w) => ({ w, score: 3 }))] },
    { def: SECTION_DEFS[3], items: [...jobShort.map((q) => ({ w: wrapJob(job, q), score: 4 })), ...mappedShort.map((w) => ({ w, score: 4 }))] },
  ];
  const questions = [];
  let no = 0;
  for (const g of groups) {
    if (g.items.length !== g.def.count) add(`${job.id}${variant}: ${g.def.id} 题数 ${g.items.length} ≠ ${g.def.count}`);
    for (const { w, score } of g.items) {
      no++;
      const item = paperQuestion(w, g.def.id, score);
      item.no = no;
      questions.push(item);
    }
  }
  const sections = SECTION_DEFS.map((s) => ({ ...s, totalScore: s.count * s.score }));
  const paperId = `mock-${job.id.replace(/^job-/, "")}-${variant.toLowerCase()}`;
  return {
    schemaVersion: 1,
    paperVersion: "jobs-mock-1.0",
    paperId,
    title: `${job.title}岗位笔试模拟卷（${variant}卷）`,
    jobId: job.id,
    jobTitle: job.title,
    familyId: job.familyId,
    familyTitle: familyById.get(job.familyId)?.title || "",
    directionId: job.directionId,
    variant,
    generatedAt: "2027-01-01",
    durationMinutes: 90,
    totalScore: 100,
    questionCount: 40,
    instructions: "本卷共 40 题，满分 100 分，建议限时 90 分钟。第一部分为通用职业能力单选；第二至四部分为岗位专业能力题，专业单选由岗位专项题与关联课程题组成，多选与简答覆盖岗位专项和关联课程。请先浏览全卷、合理分配时间；多项选择题错选、漏选均不得分；简答题按要点分点作答。",
    sections,
    questions,
    answerKey: questions.map((q) => ({
      no: q.no, questionId: q.questionId, kind: q.kind, answer: q.answer,
      reference: q.kind === "short" ? q.reference : undefined,
    })),
  };
}

const jobPacks = [];
const papers = [];
const jobIndexRows = [];
const reportRows = [];

for (let ji = 0; ji < tax.jobs.length; ji++) {
  const raw = tax.jobs[ji];
  const job = { ...raw, index: ji, familyTitle: familyById.get(raw.familyId)?.title || "" };
  const bank = jobBanks.get(job.id);
  if (!bank) continue;
  if (bank.jobId !== job.id) add(`${job.id}: 岗位题库 jobId 不匹配`);
  if (!Array.isArray(bank.questions) || bank.questions.length !== 24) { add(`${job.id}: 岗位专项题应为 24 道，实际 ${bank.questions?.length}`); continue; }
  const jobQs = [];
  for (let n = 1; n <= 24; n++) {
    const want = `qb-${job.id}-${String(n).padStart(2, "0")}`;
    const q = bank.questions.find((x) => x && x.id === want);
    if (!q) { add(`${job.id}: 缺少岗位专项题 ${want}`); continue; }
    jobQs.push(q);
  }
  if (jobQs.length !== 24) continue;
  const jobIds = new Set(jobQs.map((q) => q.id));
  for (const q of jobQs) registerWrapper(wrapJob(job, q));

  // 关联课程：3 门 × 6 章 × 4 题 = 72
  const mapped = [];
  const courseSummaries = [];
  for (const cid of job.mappedCourses) {
    const c = v2CourseById.get(cid);
    if (!c) { add(`${job.id}: 未知关联课程 ${cid}`); continue; }
    const pointIds = [];
    let count = 0;
    for (let ch = 1; ch <= 6; ch++) {
      const pid = `v2-${cid}-${String(ch).padStart(2, "0")}`;
      const p = v2PointById.get(pid);
      if (!p) { add(`${job.id}: 缺少关联课程知识点 ${pid}`); continue; }
      pointIds.push(pid);
      for (const suffix of ["01", "02", "03", "04"]) {
        const q = (p.questions || []).find((x) => x.id === `qb-${pid}-${suffix}`);
        if (!q) { add(`${job.id}: 缺少关联课程题 qb-${pid}-${suffix}`); continue; }
        mapped.push({ ...wrapV2(p, q), courseId: cid, courseTitle: c.title, directionId: c.directionId });
        count++;
      }
    }
    courseSummaries.push({
      courseId: cid, courseTitle: c.title, directionId: c.directionId, directionTitle: c.directionTitle,
      pointCount: pointIds.length, questionCount: count, pointIds, questionIds: mapped.filter((w) => w.courseId === cid).map((w) => w.question.id),
    });
  }
  if (mapped.length !== 72) add(`${job.id}: 关联课程题应为 72 道，实际 ${mapped.length}`);
  const coreIds = new Set([...jobIds, ...mapped.map((w) => w.question.id)]);
  if (coreIds.size !== 96) add(`${job.id}: 核心题包题目 ID 应为 96 个且无重复，实际 ${coreIds.size}`);
  const ordered = interleavedOrder(job.mappedCourses);
  const generalPool = generalPoolBase.filter((w) => !coreIds.has(w.question.id) && !jobIds.has(w.question.id));
  if (generalPool.length < 8) add(`${job.id}: 通用题池不足（${generalPool.length}）`);

  const packA = makePaper(job, ji, "A", jobQs, mapped, ordered, generalPool);
  const packB = makePaper(job, ji, "B", jobQs, mapped, ordered, generalPool);
  if (!packA || !packB) continue;
  papers.push(packA, packB);

  const mockRefs = [packA, packB].map((p) => ({
    paperId: p.paperId, title: p.title, variant: p.variant, questionCount: p.questionCount,
    totalScore: p.totalScore, durationMinutes: p.durationMinutes, file: `jobs/mock-papers/${p.paperId}.json`,
  }));

  // 岗位题包
  const flat = [
    ...jobQs.map((q) => ({ ...q, origin: "job-specific", jobId: job.id, jobTitle: job.title, pointId: job.id, topic: "岗位专项" })),
    ...mapped.map((w) => ({
      ...w.question, origin: "mapped-course", jobId: job.id, jobTitle: job.title,
      courseId: w.courseId, courseTitle: w.courseTitle, pointId: w.pointId, chapterNo: w.chapterNo, topic: w.topic,
    })),
  ];
  if (flat.length !== 96) add(`${job.id}: 题包题目数应为 96，实际 ${flat.length}`);
  const typeCount = { single: 0, multi: 0, short: 0 };
  const diffCount = { basic: 0, standard: 0 };
  for (const q of flat) { typeCount[q.kind] = (typeCount[q.kind] || 0) + 1; diffCount[q.difficulty] = (diffCount[q.difficulty] || 0) + 1; }
  const pack = {
    schemaVersion: 1,
    bankVersion: "jobs-v1",
    stageId: "vocational",
    packVersion: "jobs-pack-1.0",
    packId: job.id,
    generatedAt: "2027-01-01",
    job: {
      id: job.id, title: job.title, familyId: job.familyId, familyTitle: job.familyTitle,
      directionId: job.directionId, directionTitle: v2CourseById.get(job.mappedCourses[0])?.directionTitle ? v2tax.directions.find((d) => d.id === job.directionId)?.title || "" : "",
      description: job.description, aliases: job.aliases || [], skills: job.skills || [],
      certificates: job.certificates || [], careerPath: job.careerPath || "",
    },
    summary: {
      jobSpecificCount: 24, mappedCourseCount: mapped.length, corePackCount: flat.length,
      mockPaperCount: 2, mappedCourses: job.mappedCourses,
      questionTypes: typeCount, difficulty: diffCount, mockPaperIds: mockRefs.map((m) => m.paperId),
    },
    jobSpecific: { questionCount: 24, questionIds: jobQs.map((q) => q.id), sourceFile: `jobs/bank/points/${job.id}.json` },
    mappedCourses: courseSummaries,
    mockPapers: mockRefs,
    questions: flat,
  };
  jobPacks.push(pack);

  jobIndexRows.push({
    jobId: job.id, jobTitle: job.title, familyId: job.familyId, familyTitle: job.familyTitle,
    directionId: job.directionId, directionTitle: pack.job.directionTitle,
    mappedCourses: job.mappedCourses,
    mappedCourseTitles: courseSummaries.map((c) => c.courseTitle),
    jobSpecificCount: 24, mappedCourseCount: mapped.length, corePackCount: flat.length,
    mockPapers: mockRefs,
    packFile: `jobs/bank/jobs/${job.id}.json`,
  });

  // 本岗位两卷校验
  const aIds = new Set(packA.questions.map((q) => q.questionId));
  const bIds = new Set(packB.questions.map((q) => q.questionId));
  const proA = packA.questions.filter((q) => q.sectionId !== "general").map((q) => q.questionId);
  const proB = packB.questions.filter((q) => q.sectionId !== "general").map((q) => q.questionId);
  for (const id of proB) if (proA.includes(id)) add(`${job.id}: A/B 专业题重复 ${id}`);
  const combinedJobIds = new Set([...packA.questions, ...packB.questions].filter((q) => q.origin === "job-specific").map((q) => q.questionId));
  if (combinedJobIds.size !== 24) add(`${job.id}: A/B 两卷合计未覆盖全部 24 道岗位专项题（${combinedJobIds.size}）`);
  const generalOverlap = packA.questions.filter((q) => q.sectionId === "general" && bIds.has(q.questionId)).length;
  for (const p of [packA, packB]) {
    const errs = validatePaper(p, job);
    if (errs.length) add(...errs);
  }

  reportRows.push({
    jobId: job.id, jobTitle: job.title, familyTitle: job.familyTitle, variant: "A", paperId: packA.paperId,
    general: 8, jobSingle: 6, courseSingle: 12, jobMulti: 3, courseMulti: 5, jobShort: 3, courseShort: 3,
    generalOverlap, totalScore: 100, durationMinutes: 90,
  });
  reportRows.push({
    jobId: job.id, jobTitle: job.title, familyTitle: job.familyTitle, variant: "B", paperId: packB.paperId,
    general: 8, jobSingle: 6, courseSingle: 12, jobMulti: 3, courseMulti: 5, jobShort: 3, courseShort: 3,
    generalOverlap, totalScore: 100, durationMinutes: 90,
  });
}

function validatePaper(p, job) {
  const errs = [];
  if (p.questions.length !== 40) errs.push(`${p.paperId}: 题数 ${p.questions.length} ≠ 40`);
  const ids = p.questions.map((q) => q.questionId);
  if (new Set(ids).size !== ids.length) errs.push(`${p.paperId}: 卷内存在重复题目`);
  const sc = p.sections.reduce((s, x) => s + x.totalScore, 0);
  if (sc !== 100) errs.push(`${p.paperId}: 分值合计 ${sc} ≠ 100`);
  const wantCounts = { general: 8, "pro-single": 18, "pro-multi": 8, "pro-short": 6 };
  for (const [sid, n] of Object.entries(wantCounts)) {
    const got = p.questions.filter((q) => q.sectionId === sid).length;
    if (got !== n) errs.push(`${p.paperId}: ${sid} 题数 ${got} ≠ ${n}`);
  }
  if (p.questionCount !== 40) errs.push(`${p.paperId}: questionCount ≠ 40`);
  if (p.totalScore !== 100) errs.push(`${p.paperId}: totalScore ≠ 100`);
  if (p.durationMinutes !== 90) errs.push(`${p.paperId}: durationMinutes ≠ 90`);
  let seq = 0;
  for (const q of p.questions) {
    seq++;
    if (q.no !== seq) errs.push(`${p.paperId}: 题号不连续`);
    const src = allSource.get(q.questionId);
    if (!src) { errs.push(`${p.paperId}: 来源题目不存在 ${q.questionId}`); continue; }
    if (JSON.stringify(src.question.answer) !== JSON.stringify(q.answer)) errs.push(`${p.paperId}: 答案与来源不一致 ${q.questionId}`);
    if (JSON.stringify(src.question.options) !== JSON.stringify(q.options)) errs.push(`${p.paperId}: 选项与来源不一致 ${q.questionId}`);
    if (src.question.kind !== q.kind) errs.push(`${p.paperId}: 题型与来源不一致 ${q.questionId}`);
    if (src.question.prompt !== q.prompt) errs.push(`${p.paperId}: 题干与来源不一致 ${q.questionId}`);
    if (q.kind === "single" && q.answer.length !== 1) errs.push(`${p.paperId}: 单选答案异常 ${q.questionId}`);
    if (q.kind === "multi" && (q.answer.length < 2 || q.answer.length > 3)) errs.push(`${p.paperId}: 多选答案异常 ${q.questionId}`);
    if (q.kind === "short" && (!q.reference || !q.reference.includes("评分要点"))) errs.push(`${p.paperId}: 简答参考答案异常 ${q.questionId}`);
    if (q.origin === "general" && q.sourceBank === "jobs") errs.push(`${p.paperId}: 通用题不应来自岗位专项 ${q.questionId}`);
    if (q.sectionId !== "general" && q.origin === "general") errs.push(`${p.paperId}: 专业题不应为通用题 ${q.questionId}`);
  }
  const pro = p.questions.filter((q) => q.sectionId !== "general");
  const proCourses = new Set(pro.filter((q) => q.origin === "mapped-course").map((q) => q.courseId));
  if (proCourses.size !== 3) errs.push(`${p.paperId}: 专业题未覆盖 3 门关联课程（${[...proCourses].join(",")}）`);
  for (const sid of ["pro-single", "pro-multi", "pro-short"]) {
    const sec = p.questions.filter((q) => q.sectionId === sid);
    const cs = new Set(sec.filter((q) => q.origin === "mapped-course").map((q) => q.courseId));
    if (cs.size !== 3) errs.push(`${p.paperId}: ${sid} 关联课程未覆盖 3 门（${[...cs].join(",")}）`);
  }
  const jobSingle = p.questions.filter((q) => q.sectionId === "pro-single" && q.origin === "job-specific").length;
  const courseSingle = p.questions.filter((q) => q.sectionId === "pro-single" && q.origin === "mapped-course").length;
  const jobMulti = p.questions.filter((q) => q.sectionId === "pro-multi" && q.origin === "job-specific").length;
  const courseMulti = p.questions.filter((q) => q.sectionId === "pro-multi" && q.origin === "mapped-course").length;
  const jobShort = p.questions.filter((q) => q.sectionId === "pro-short" && q.origin === "job-specific").length;
  const courseShort = p.questions.filter((q) => q.sectionId === "pro-short" && q.origin === "mapped-course").length;
  if (jobSingle !== 6 || courseSingle !== 12) errs.push(`${p.paperId}: 专业单选构成应为岗位 6 + 课程 12（实际 ${jobSingle}+${courseSingle}）`);
  if (jobMulti !== 3 || courseMulti !== 5) errs.push(`${p.paperId}: 专业多选构成应为岗位 3 + 课程 5（实际 ${jobMulti}+${courseMulti}）`);
  if (jobShort !== 3 || courseShort !== 3) errs.push(`${p.paperId}: 专业简答构成应为岗位 3 + 课程 3（实际 ${jobShort}+${courseShort}）`);
  return errs;
}

// ---- 汇总校验补充 ----
if (papers.length !== 160) add(`模拟卷应为 160 套，实际 ${papers.length}`);
if (jobPacks.length !== 80) add(`岗位题包应为 80 个，实际 ${jobPacks.length}`);
for (const p of papers) {
  const ids = new Set(p.questions.map((q) => q.questionId));
  if (ids.size < 40) add(`${p.paperId}: 卷内题目不足 40 个唯一 ID`);
}

// ---- 报告文本 ----
const now = new Date().toISOString();
const report = [
  "# 岗位模拟卷组装校验报告（160 套）",
  "",
  `- 生成时间：${now}`,
  `- 组装器：\`jobs/tools/build-job-packs.mjs\`（只读 jobs/v2/extension 题库，写 jobs/ 生成物）`,
  `- 试卷数：${papers.length}（${tax.jobs.length} 个岗位 × A/B 两套）；每套 40 题 / 100 分 / 90 分钟`,
  `- 岗位题包：${jobPacks.length} 个（每包 24 道岗位专项题 + 72 道关联课程题 = 96 题）`,
  `- 组装校验结果：**${problems.length ? "FAIL" : "PASS"}**（问题 ${problems.length} 项）`,
  "",
  "## 每套结构",
  "",
  "| 部分 | 题数 | 每题分值 | 小计 | 内容 |",
  "|---|---:|---:|---:|---|",
  "| 一、通用职业能力（单项选择） | 8 | 2 | 16 | v2 career 单选 + extension ext-career 单选，排除本岗题包内题目后按岗位轮转 |",
  "| 二、岗位专业单项选择 | 18 | 2 | 36 | A：岗位专项 01–06（basic）+ 关联课程 12 道 basic；B：岗位专项 07–12（standard）+ 关联课程 12 道 standard |",
  "| 三、岗位专业多项选择 | 8 | 3 | 24 | A：岗位专项 13–15 + 关联课程 5；B：岗位专项 16–18 + 关联课程 5（关联题不重复） |",
  "| 四、岗位专业简答/案例 | 6 | 4 | 24 | A：岗位专项 19–21 + 关联课程 3；B：岗位专项 22–24 + 关联课程 3（关联题不重复） |",
  "",
  "## 组装与覆盖规则",
  "",
  "- 专业单选：关联课程按“章优先、课程交错”排序（idx = (章-1)×3 + 课程序号）；A 卷取 idx 0–11 的 01/basic，B 卷取 idx 6–17 的 02/standard；两卷均覆盖 3 门关联课程，A/B 课程题不重复，A 卷为 basic 层、B 卷为 standard 层。",
  "- 专业多选：关联课程 18 道多选中，A 取 idx [0,2,4,6,8]，B 取 idx [1,3,5,7,9]，均覆盖 3 门课程且互不重复；岗位专项 A 取 13–15、B 取 16–18，合计覆盖 13–18 全部 6 题。",
  "- 专业简答：关联课程 18 道简答中，A 取 idx [0,8,16]，B 取 idx [1,9,17]，均覆盖 3 门课程且互不重复；岗位专项 A 取 19–21、B 取 22–24，合计覆盖 19–24 全部 6 题。",
  "- 两卷合计覆盖该岗位全部 24 道岗位专项题（01–24）；A/B 专业题完全不重复；每卷内题目不重复。",
  "- 通用题池共 48 题（v2 career 36 单选 + ext-career 12 单选），已排除本岗题包（岗位专项 + 关联课程）中的同 ID 题目；对映射 career 课程的岗位，过滤后仍至少保留 12 道 ext-career 单选，足取 8 题。通用题池 ≥16 的岗位，A/B 通用题不重合；3 个映射全部 3 门 career 课程的岗位（career-admin、career-hr、career-clerk）通用池仅 12 题，A/B 通用题重合 4 题（专业题与岗位专项仍完全不重复）。",
  "- 每题与来源题目逐项核对题干、选项、答案、题型；简答题参考答案均含“评分要点：”；组装不新增题目，不改编答案。",
  "",
  "## 每套试卷覆盖",
  "",
  "| paperId | 岗位 | 岗位大类 | 卷别 | 通用 | 岗位单选 | 课程单选 | 岗位多选 | 课程多选 | 岗位简答 | 课程简答 | 通用A/B重合 | 总分 | 时长 |",
  "|---|---|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|",
];
for (const r of reportRows) {
  report.push(`| \`${r.paperId}\` | ${r.jobTitle} | ${r.familyTitle} | ${r.variant} | ${r.general} | ${r.jobSingle} | ${r.courseSingle} | ${r.jobMulti} | ${r.courseMulti} | ${r.jobShort} | ${r.courseShort} | ${r.generalOverlap} | ${r.totalScore} | ${r.durationMinutes} 分钟 |`);
}
report.push("", "## 岗位题包核对", "", `- 岗位题包数：${jobPacks.length}；每包 24 道岗位专项题 + 3 门关联课程 × 6 章 × 4 题（72）= 96 题。`, "- 题包内 `questions` 为 96 道题的扁平列表，每题带 `origin`（`job-specific` / `mapped-course`）；关联课程题带 `courseId`、`pointId`、`chapterNo`、`topic`。", "- 关联课程题直接取自已通过独立验证的 v2 章节题；岗位专项题取自已通过 `validate-jobs` 校验的 jobs 专项题库。", "");
if (problems.length) {
  report.push("", `## 问题（${problems.length}）`, "", ...problems.map((p) => `- ${p}`));
}
fs.mkdirSync(path.join(JOBS, "reports"), { recursive: true });
fs.writeFileSync(path.join(JOBS, "reports", "MOCK-VALIDATION.md"), report.join("\n") + "\n", "utf8");

if (problems.length) {
  console.error(`模拟卷组装存在问题（${problems.length}）：`);
  for (const p of problems.slice(0, 30)) console.error("- " + p);
  process.exitCode = 1;
} else {
  // ---- 写岗位题包 ----
  fs.mkdirSync(path.join(JOBS, "bank", "jobs"), { recursive: true });
  for (const pack of jobPacks) fs.writeFileSync(path.join(JOBS, "bank", "jobs", `${pack.packId}.json`), JSON.stringify(pack, null, 2) + "\n", "utf8");

  // ---- 写模拟卷 ----
  fs.mkdirSync(path.join(JOBS, "mock-papers"), { recursive: true });
  for (const p of papers) fs.writeFileSync(path.join(JOBS, "mock-papers", `${p.paperId}.json`), JSON.stringify(p, null, 2) + "\n", "utf8");

  // ---- 岗位索引 JSON ----
  const index = {
    schemaVersion: 1,
    bankVersion: "jobs-v1",
    stageId: "vocational",
    generatedAt: "2027-01-01",
    title: "职业教育岗位题库索引（12 大类 / 80 岗位 / 1920 道岗位专项题 / 160 套岗位模拟卷）",
    counts: {
      families: tax.families.length, jobs: tax.jobs.length,
      jobSpecificQuestions: 80 * 24, mappedCourseQuestions: 80 * 72, corePackQuestions: 80 * 96,
      mockPapers: 160, mockPaperQuestionsPerPaper: 40, mockPaperTotalScore: 100, mockPaperDurationMinutes: 90,
      totalBankQuestions: 75 + 192 + 1152 + 1920,
    },
    families: tax.families.map((f) => ({ id: f.id, title: f.title, jobCount: tax.jobs.filter((j) => j.familyId === f.id).length })),
    jobs: jobIndexRows,
  };
  fs.writeFileSync(path.join(JOBS, "job-index.json"), JSON.stringify(index, null, 2) + "\n", "utf8");

  // ---- 岗位索引 CSV（带 BOM，便于表格软件打开） ----
  const csvEscape = (v) => {
    const s = String(v ?? "");
    return /[",\r\n]/.test(s) ? `"${s.replaceAll('"', '""')}"` : s;
  };
  const header = ["jobId", "jobTitle", "familyTitle", "directionTitle", "mappedCourses", "mappedCourseTitles", "jobSpecificCount", "mappedCourseCount", "corePackCount", "mockA", "mockB", "packFile"];
  const csvRows = [header.join(",")];
  for (const r of jobIndexRows) {
    csvRows.push([
      r.jobId, r.jobTitle, r.familyTitle, r.directionTitle, r.mappedCourses.join("|"), r.mappedCourseTitles.join("|"),
      r.jobSpecificCount, r.mappedCourseCount, r.corePackCount,
      r.mockPapers.find((m) => m.variant === "A")?.paperId || "", r.mockPapers.find((m) => m.variant === "B")?.paperId || "", r.packFile,
    ].map(csvEscape).join(","));
  }
  fs.writeFileSync(path.join(JOBS, "job-index.csv"), "\uFEFF" + csvRows.join("\r\n") + "\r\n", "utf8");

  // ---- 模拟卷索引 ----
  const idx = [
    "# 岗位笔试模拟卷索引（160 套）",
    "",
    "- 版本：jobs-mock-1.0；生成时间：2027-01-01",
    "- 覆盖：12 个岗位大类 / 80 个具体岗位 × A/B 两套；每套 **40 题 / 100 分 / 90 分钟**。",
    "- 每套构成：通用职业能力 8 单选（16 分）+ 岗位专业单选 18（36 分，含岗位专项 6 + 关联课程 12）+ 岗位专业多选 8（24 分，含岗位专项 3 + 关联课程 5）+ 岗位专业简答 6（24 分，含岗位专项 3 + 关联课程 3）。",
    "- A/B 专业题互不重复；两卷合计覆盖该岗全部 24 道岗位专项题；每题附答案、解析或参考答案。",
    "- 由已校验的岗位专项题 + 已独立验证的 v2 章节题 + 通用职业能力题组装，不新增未核验题目；组装校验见 `../reports/MOCK-VALIDATION.md`。",
    "",
    "| 试卷 | 岗位 | 岗位大类 | 卷别 | 题数 | 满分 | 时长 | 文件 |",
    "|---|---|---|---|---:|---:|---:|---|",
  ];
  for (const p of papers) idx.push(`| ${p.title} | ${p.jobTitle} | ${p.familyTitle} | ${p.variant} | 40 | 100 | 90 分钟 | \`${p.paperId}.json\` |`);
  idx.push(
    "",
    "> 单套试卷 JSON 结构：`paperId / title / jobId / jobTitle / familyId / familyTitle / variant / durationMinutes / totalScore / sections / questions / answerKey`。",
    "> `questions` 中每题含 `no`、`sectionId`、`score`、`questionId`、`sourceBank`、`origin`（`general` / `job-specific` / `mapped-course`）、`pointId`、`topic`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`；关联课程题另含 `courseId`、`courseTitle`、`chapterNo`。",
    "> 按岗位选择：在 `JOB-GUIDE.md` 或 `job-index.json` 中按岗位找到本岗 A/B 卷；按岗位大类浏览可从 `../TAXONOMY-JOBS.md` 进入。",
    "",
  );
  fs.writeFileSync(path.join(JOBS, "mock-papers", "INDEX.md"), idx.join("\n") + "\n", "utf8");

  // ---- 示例试卷 ----
  const sample = papers.find((p) => p.paperId === "mock-soft-backend-a") || papers[0];
  const md = [
    `# ${sample.title}`,
    "",
    `- paperId：\`${sample.paperId}\`；岗位：${sample.jobTitle}（${sample.familyTitle}）；${sample.questionCount} 题 / ${sample.totalScore} 分 / ${sample.durationMinutes} 分钟`,
    "",
    `> ${sample.instructions}`,
    "",
  ];
  for (const s of sample.sections) {
    md.push(`## ${s.title}（${s.count} 题，每题 ${s.score} 分，共 ${s.totalScore} 分）`, "");
    for (const q of sample.questions.filter((x) => x.sectionId === s.id)) {
      md.push(`**${q.no}.** ${q.prompt}`, "");
      if (q.options && q.options.length) for (const o of q.options) md.push(`- ${o.id}. ${o.text}`);
      md.push("");
    }
  }
  md.push("---", "", "## 参考答案与解析（内部阅卷用）", "");
  for (const q of sample.questions) {
    const ans = q.kind === "short" ? "见参考答案" : q.answer.join("、");
    md.push(`**${q.no}.**（${q.questionId}）答案：${ans}`, "");
    if (q.kind === "short") md.push(q.reference, "");
    md.push(q.explanation, "");
  }
  fs.writeFileSync(path.join(JOBS, "mock-papers", "SAMPLE-PAPER.md"), md.join("\n") + "\n", "utf8");

  console.log(`OK：生成 ${jobPacks.length} 个岗位题包、${papers.length} 套岗位模拟卷、job-index.json/.csv、mock-papers/INDEX.md、SAMPLE-PAPER.md、reports/MOCK-VALIDATION.md；组装校验通过。`);
  console.log(`覆盖：80 岗 × 24 专项题 + 80 × 72 关联课程题 = 7680 道题包题；160 套卷 × 40 题 = 6400 个卷面题位（均来自已校验题库）。`);
}
