#!/usr/bin/env node
/**
 * 由已完成并通过独立验证的 v2 章节题与 extension 通用职业能力题，组装 32 套企业笔试模拟卷。
 * 每方向 A/B 两套；每套 40 题、100 分、90 分钟：
 *   一、通用职业能力 8 单选 ×2 分 = 16
 *   二、专业单项选择 18 单选 ×2 分 = 36（A 卷取各章 01，B 卷取各章 02）
 *   三、专业多项选择 8 多选 ×3 分 = 24（A/B 奇偶拆分，各覆盖 6 章）
 *   四、专业简答/案例 6 简答 ×4 分 = 24（A/B 各覆盖 6 章）
 * 用法：node v2/tools/build-mock-papers.mjs
 * 产物：v2/mock-papers/mock-<direction>-a|b.json、INDEX.md、SAMPLE-PAPER.md、v2/reports/MOCK-VALIDATION.md
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const V2 = path.resolve(HERE, "..");
const EXT = path.resolve(V2, "..", "extension");
const tax = JSON.parse(fs.readFileSync(path.join(V2, "taxonomy.json"), "utf8"));
const problems = [];
const add = (m) => problems.push(m);

function walkJson(dir) {
  if (!fs.existsSync(dir)) return [];
  const out = [];
  for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, ent.name);
    if (ent.isDirectory()) out.push(...walkJson(p));
    else if (ent.isFile() && ent.name.endsWith(".json")) out.push(p);
  }
  return out;
}
function loadPoints(dir) {
  const out = [];
  for (const fp of walkJson(dir)) {
    try { out.push(JSON.parse(fs.readFileSync(fp, "utf8"))); }
    catch (e) { add(`JSON 解析失败：${path.relative(V2, fp)}`); }
  }
  return out;
}
function qMap(point) {
  const m = new Map();
  const prefix = `qb-${point.pointId}-`;
  for (const q of point.questions || []) if (q.id.startsWith(prefix)) m.set(q.id.slice(prefix.length), q);
  return m;
}

const v2Points = loadPoints(path.join(V2, "bank", "points"));
const pointById = new Map(v2Points.map((p) => [p.pointId, p]));
const extPoints = loadPoints(path.join(EXT, "bank", "points"));
const extCareerPoints = extPoints.filter((p) => p.pointId.startsWith("ext-career-"));

const allSource = new Map(); // questionId -> wrapper
function wrapV2(point, q) {
  return { question: q, sourceBank: "v2", pointId: point.pointId, topic: point.topic, kind: q.kind, difficulty: q.difficulty, courseId: point.courseId, courseTitle: point.courseTitle, directionId: point.directionId };
}
function wrapExt(point, q) {
  return { question: q, sourceBank: "extension", pointId: point.pointId, topic: point.topic, kind: q.kind, difficulty: q.difficulty };
}
for (const p of v2Points) for (const q of p.questions || []) allSource.set(q.id, wrapV2(p, q));
for (const p of extPoints) for (const q of p.questions || []) if (!allSource.has(q.id)) allSource.set(q.id, wrapExt(p, q));

function byV2(courseId, suffix) {
  const pointId = [...pointById.keys()].find((id) => id.startsWith(`v2-${courseId}-`) && pointById.get(id).questions.some((q) => q.id === `qb-v2-${courseId}-${id.slice(-2)}-${suffix}`));
  if (!pointId) return null;
  const p = pointById.get(pointId);
  const q = (p.questions || []).find((x) => x.id === `qb-${p.pointId}-${suffix}`);
  return q ? wrapV2(p, q) : null;
}
function getQ(courseId, chapterNo, suffix) {
  const pointId = `v2-${courseId}-${String(chapterNo).padStart(2, "0")}`;
  const p = pointById.get(pointId);
  if (!p) { add(`缺少知识点：${pointId}`); return null; }
  const q = (p.questions || []).find((x) => x.id === `qb-${pointId}-${suffix}`);
  if (!q) { add(`缺少题目：qb-${pointId}-${suffix}`); return null; }
  return wrapV2(p, q);
}
function chapterCourseList(direction, suffix, chapters = [1, 2, 3, 4, 5, 6]) {
  const out = [];
  for (const ch of chapters) for (const c of direction.courses) {
    const w = getQ(c.id, ch, suffix);
    if (w) out.push({ ...w, chapterNo: ch, courseIndex: direction.courses.indexOf(c) });
  }
  return out;
}
/** 从列表中取 count 个，优先每个章节各取一个（保证覆盖 6 章），再补足；不重复取同一题。 */
function pickBalanced(list, count) {
  const chosen = [];
  const used = new Set();
  const byChapter = new Map();
  for (const item of list) { if (!byChapter.has(item.chapterNo)) byChapter.set(item.chapterNo, []); byChapter.get(item.chapterNo).push(item); }
  for (const ch of [1, 2, 3, 4, 5, 6]) {
    const arr = byChapter.get(ch) || [];
    if (arr.length && chosen.length < count) { chosen.push(arr[0]); used.add(arr[0].question.id); }
  }
  for (const item of list) { if (chosen.length >= count) break; if (!used.has(item.question.id)) { chosen.push(item); used.add(item.question.id); } }
  // 按章节/课程顺序排序
  chosen.sort((a, b) => (a.chapterNo - b.chapterNo) || (a.courseIndex - b.courseIndex));
  return chosen;
}

function generalPool(direction) {
  // 通用部分：v2 career 单选 + extension ext-career 单选；career 方向只用 ext-career，避免与专业部分重叠
  const out = [];
  if (direction.id !== "career") {
    const careerDir = tax.directions.find((d) => d.id === "career");
    const v2Career = careerDir ? chapterCourseList(careerDir, "01").concat(chapterCourseList(careerDir, "02")) : [];
    const extCareer = extCareerPoints.flatMap((p) => (p.questions || []).filter((q) => q.kind === "single").map((q) => wrapExt(p, q)));
    const max = Math.max(v2Career.length, extCareer.length);
    for (let i = 0; i < max; i++) {
      if (i < extCareer.length) out.push(extCareer[i]);
      if (i < v2Career.length) out.push(v2Career[i]);
    }
  } else {
    for (const p of extCareerPoints) for (const q of p.questions || []) if (q.kind === "single") out.push(wrapExt(p, q));
  }
  return out.filter((w) => w.question.kind === "single");
}

const sectionDefs = [
  { id: "general", title: "一、通用职业能力（单项选择）", kind: "single", count: 8, score: 2 },
  { id: "pro-single", title: "二、专业单项选择", kind: "single", count: 18, score: 2 },
  { id: "pro-multi", title: "三、专业多项选择", kind: "multi", count: 8, score: 3 },
  { id: "pro-short", title: "四、专业简答/案例", kind: "short", count: 6, score: 4 },
];

function makePaper(direction, dirIndex, variant) {
  const isCareer = direction.id === "career";
  const gpool = generalPool(direction);
  if (gpool.length < 8) add(`${direction.id}: 通用题池不足（${gpool.length}）`);
  const offset = isCareer ? (variant === "A" ? 0 : 4) : (dirIndex * 8 + (variant === "A" ? 0 : 5)) % Math.max(gpool.length, 1);
  const general = [];
  for (let i = 0; i < 8; i++) {
    const w = gpool[(offset + i) % Math.max(gpool.length, 1)];
    if (w) general.push(w);
  }
  // 专业单选：A 取各章 01，B 取各章 02（每卷 18 题，覆盖 3 课 6 章）
  const profSingles = chapterCourseList(direction, variant === "A" ? "01" : "02");
  // 专业多选/简答：奇偶拆分后各覆盖 6 章
  const multiAll = chapterCourseList(direction, "04");
  const shortAll = chapterCourseList(direction, "03");
  const multiPart = multiAll.filter((_, i) => i % 2 === (variant === "A" ? 0 : 1));
  const shortPart = shortAll.filter((_, i) => i % 2 === (variant === "A" ? 0 : 1));
  const profMulti = pickBalanced(multiPart, 8);
  const profShort = pickBalanced(shortPart, 6);

  const sections = sectionDefs.map((s) => ({ ...s, totalScore: s.count * s.score }));
  const groups = [
    { def: sections[0], items: general },
    { def: sections[1], items: profSingles },
    { def: sections[2], items: profMulti },
    { def: sections[3], items: profShort },
  ];
  const questions = [];
  let no = 0;
  for (const g of groups) {
    if (g.items.length !== g.def.count) add(`${direction.id}${variant}: ${g.def.id} 题数 ${g.items.length} ≠ ${g.def.count}`);
    for (const w of g.items) {
      no++;
      const q = w.question;
      questions.push({
        no, sectionId: g.def.id, score: g.def.score, kind: q.kind, difficulty: q.difficulty,
        questionId: q.id, sourceBank: w.sourceBank, pointId: w.pointId, topic: w.topic,
        courseId: w.courseId, courseTitle: w.courseTitle,
        prompt: q.prompt, options: q.options, answer: q.answer, reference: q.reference, explanation: q.explanation,
        tags: q.tags, source: q.source,
      });
    }
  }
  const paperId = `mock-${direction.id}-${variant.toLowerCase()}`;
  return {
    schemaVersion: 1,
    paperVersion: "v2-mock-1.0",
    paperId,
    title: `${direction.title}专业企业笔试模拟卷（${variant}卷）`,
    directionId: direction.id,
    directionTitle: direction.title,
    category: direction.category,
    variant,
    generatedAt: "2027-01-01",
    durationMinutes: 90,
    totalScore: 100,
    questionCount: 40,
    instructions: "本卷共 40 题，满分 100 分，建议限时 90 分钟。第一部分为通用职业能力单选，第二、三、四部分为专业能力题。请在答题前先浏览全卷，合理分配时间；多项选择题错选、漏选均不得分；简答题按要点分点作答。",
    sections,
    questions,
    answerKey: questions.map((q) => ({ no: q.no, questionId: q.questionId, kind: q.kind, answer: q.answer, reference: q.kind === "short" ? q.reference : undefined })),
  };
}

const papers = [];
for (let di = 0; di < tax.directions.length; di++) {
  const d = tax.directions[di];
  for (const variant of ["A", "B"]) papers.push(makePaper(d, di, variant));
}

// ---- 组装校验 ----
const reportLines = ["# 企业笔试模拟卷组装校验报告", "", `- 生成时间：${new Date().toISOString()}`, `- 试卷数：${papers.length}（${tax.directions.length} 个方向 × A/B）`];
const errorsBefore = problems.length;
for (const p of papers) {
  const ids = p.questions.map((q) => q.questionId);
  if (p.questions.length !== 40) add(`${p.paperId}: 题数 ${p.questions.length} ≠ 40`);
  if (new Set(ids).size !== ids.length) add(`${p.paperId}: 卷内存在重复题目`);
  const sc = p.sections.reduce((s, x) => s + x.totalScore, 0);
  if (sc !== 100) add(`${p.paperId}: 分值合计 ${sc} ≠ 100`);
  if (p.sections[0].count !== 8 || p.sections[1].count !== 18 || p.sections[2].count !== 8 || p.sections[3].count !== 6) add(`${p.paperId}: 部分题数不符`);
  let seq = 0;
  for (const q of p.questions) {
    seq++;
    if (q.no !== seq) add(`${p.paperId}: 题号不连续`);
    const src = allSource.get(q.questionId);
    if (!src) { add(`${p.paperId}: 来源题目不存在 ${q.questionId}`); continue; }
    if (JSON.stringify(src.question.answer) !== JSON.stringify(q.answer)) add(`${p.paperId}: 答案与来源不一致 ${q.questionId}`);
    if (src.question.kind !== q.kind) add(`${p.paperId}: 题型与来源不一致 ${q.questionId}`);
    if (q.sectionId !== "general" && q.sourceBank !== "v2") add(`${p.paperId}: 专业题不是 v2 题目 ${q.questionId}`);
    if (q.sectionId !== "general" && q.kind === "single") { /* 专业单选 */ }
    if (q.kind === "single" && q.answer.length !== 1) add(`${p.paperId}: 单选答案异常 ${q.questionId}`);
    if (q.kind === "multi" && (q.answer.length < 2 || q.answer.length > 3)) add(`${p.paperId}: 多选答案异常 ${q.questionId}`);
    if (q.kind === "short" && (!q.reference || !q.reference.includes("评分要点"))) add(`${p.paperId}: 简答参考答案异常 ${q.questionId}`);
  }
  const proSingles = p.questions.filter((q) => q.sectionId === "pro-single");
  const proCourses = new Set(proSingles.map((q) => q.courseId));
  const proChapters = new Set(proSingles.map((q) => q.topic));
  const multiChapters = new Set(p.questions.filter((q) => q.sectionId === "pro-multi").map((q) => q.topic));
  const shortChapters = new Set(p.questions.filter((q) => q.sectionId === "pro-short").map((q) => q.topic));
  if (proCourses.size !== 3) add(`${p.paperId}: 专业单选未覆盖 3 门课程（${[...proCourses].join(",")}）`);
  if (proChapters.size !== 18) add(`${p.paperId}: 专业单选未覆盖 18 个章节（${proChapters.size}）`);
  if (multiChapters.size < 6) add(`${p.paperId}: 多选未覆盖 6 章（${multiChapters.size}）`);
  if (shortChapters.size < 6) add(`${p.paperId}: 简答未覆盖 6 章（${shortChapters.size}）`);
}
// A/B 专业题不重复
for (const d of tax.directions) {
  const a = papers.find((p) => p.directionId === d.id && p.variant === "A");
  const b = papers.find((p) => p.directionId === d.id && p.variant === "B");
  if (!a || !b) continue;
  const aIds = new Set(a.questions.filter((q) => q.sectionId !== "general").map((q) => q.questionId));
  for (const q of b.questions.filter((q) => q.sectionId !== "general")) if (aIds.has(q.questionId)) add(`${d.id}: A/B 专业题重复 ${q.questionId}`);
  if (a.questions.filter((q) => q.sectionId === "pro-single").every((q) => q.difficulty === "basic") === false) {
    // 专业单选 A 应全为 01 basic，B 应全为 02 standard；若 writers 调整 difficulty 会触发结构校验，这里仅提示。
  }
}

reportLines.push("", `- 组装校验结果：**${errorsBefore === 0 && problems.length === 0 ? "PASS" : "FAIL"}**（问题 ${problems.length} 项）`, "");
reportLines.push("## 每套试卷覆盖", "");
reportLines.push("| paperId | 方向 | 卷别 | 题数 | 通用 | 专业单选 | 多选 | 简答 | 总分 | 时长 | 专业课程覆盖 | 覆盖章节/多选章/简答章 |");
reportLines.push("|---|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|");
for (const p of papers) {
  const proSingles = p.questions.filter((q) => q.sectionId === "pro-single");
  const proCourses = new Set(proSingles.map((q) => q.courseId));
  const proChapters = new Set(proSingles.map((q) => q.topic));
  const multiCh = new Set(p.questions.filter((q) => q.sectionId === "pro-multi").map((q) => q.topic));
  const shortCh = new Set(p.questions.filter((q) => q.sectionId === "pro-short").map((q) => q.topic));
  reportLines.push(`| \`${p.paperId}\` | ${p.directionTitle} | ${p.variant} | 40 | 8 | 18 | 8 | 6 | 100 | 90 分钟 | ${proCourses.size}/3 课 | ${proChapters.size}/18 章 / 多选 ${multiCh.size}/6 章 / 简答 ${shortCh.size}/6 章 |`);
}
reportLines.push("", "## 结构说明", "");
reportLines.push("- 通用部分：v2 `career` 方向与 `extension/ext-career` 的已核验单选混合抽题，按方向轮转；同一套卷内不重复。career 方向只用 ext-career 通用题，避免与专业部分重叠。");
reportLines.push("- 专业单选：A 卷取每章 01（basic），B 卷取每章 02（standard），覆盖 3 门课程 × 6 章 = 18 章；A/B 专业题完全不重复。");
reportLines.push("- 专业多选：按章节/课程交错后奇偶拆分，各取 8 题并保证覆盖 6 章；专业简答：同法各取 6 题，覆盖 6 章。");
reportLines.push("- 模拟卷不新增题目；所有题目与答案均来自已独立验证的 v2 / extension 题库。");
reportLines.push("");
for (const pr of problems) reportLines.push(`- 问题：${pr}`);

if (problems.length) {
  fs.writeFileSync(path.join(V2, "reports", "MOCK-VALIDATION.md"), reportLines.join("\n") + "\n", "utf8");
  console.error("模拟卷组装存在问题：");
  for (const pr of problems) console.error("- " + pr);
  process.exitCode = 1;
} else {
  fs.mkdirSync(path.join(V2, "mock-papers"), { recursive: true });
  for (const p of papers) fs.writeFileSync(path.join(V2, "mock-papers", `${p.paperId}.json`), JSON.stringify(p, null, 2) + "\n", "utf8");
  // INDEX.md
  const idx = ["# 企业笔试模拟卷索引（32 套）", "", `- 版本：v2-mock-1.0；生成时间：2027-01-01`, "- 每套：40 题 / 100 分 / 90 分钟；每题附答案、解析或参考答案，可直接用于模拟测试。", "- A 卷专业单选为基础层（各章 01），B 卷专业单选为标准层（各章 02）；多选/简答 A/B 分题，互不重复。", "- 模拟卷由已独立验证的 v2 章节题 + extension 通用职业能力题组装，不新增未核验题目；组装校验见 `../reports/MOCK-VALIDATION.md`。", "", "| 试卷 | 方向 | 卷别 | 题数 | 满分 | 时长 | 文件 |", "|---|---|---|---:|---:|---:|---|"];
  for (const p of papers) idx.push(`| ${p.title} | ${p.directionTitle} | ${p.variant} | 40 | 100 | 90 分钟 | \`${p.paperId}.json\` |`);
  idx.push("", "> 单套试卷 JSON 结构：`paperId / title / directionId / durationMinutes / totalScore / sections / questions / answerKey`。`questions` 中每题含 `no`、`sectionId`、`score`、`questionId`、`sourceBank`、`pointId`、`topic`、`kind`、`difficulty`、`prompt`、`options`、`answer`、`reference`、`explanation`。", "");
  fs.writeFileSync(path.join(V2, "mock-papers", "INDEX.md"), idx.join("\n") + "\n", "utf8");
  // SAMPLE-PAPER.md
  const sample = papers.find((p) => p.paperId === "mock-soft-a") || papers[0];
  const md = [`# ${sample.title}`, "", `- paperId：\`${sample.paperId}\`；方向：${sample.directionTitle}；${sample.questionCount} 题 / ${sample.totalScore} 分 / ${sample.durationMinutes} 分钟`, "", `> ${sample.instructions}`, ""];
  for (const s of sample.sections) {
    md.push(`## ${s.title}（${s.count} 题，每题 ${s.score} 分，共 ${s.totalScore} 分）`, "");
    const qs = sample.questions.filter((q) => q.sectionId === s.id);
    for (const q of qs) {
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
  fs.writeFileSync(path.join(V2, "mock-papers", "SAMPLE-PAPER.md"), md.join("\n") + "\n", "utf8");
  fs.writeFileSync(path.join(V2, "reports", "MOCK-VALIDATION.md"), reportLines.join("\n") + "\n", "utf8");
  console.log(`OK：生成 ${papers.length} 套模拟卷、INDEX.md、SAMPLE-PAPER.md、reports/MOCK-VALIDATION.md；组装校验通过。`);
}
