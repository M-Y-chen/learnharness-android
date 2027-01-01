#!/usr/bin/env node
/**
 * 职业教育专业章节题库 v2 结构校验器。
 * 用法：
 *   node v2/tools/validate-v2.mjs                         # 全量校验（48 课 / 288 点）
 *   node v2/tools/validate-v2.mjs --direction=soft        # 只校验某个方向（写手/验证者自检）
 *   node v2/tools/validate-v2.mjs --write-report --write-cluster   # 全量校验并生成报告/汇总
 * 只读 bank/points；只有 --write-* 时写 reports/VALIDATION.md、bank/courses、bank/directions、bank/vocational-v2.json。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url));
const V2 = path.resolve(SCRIPT_DIR, "..");
const tax = JSON.parse(fs.readFileSync(path.join(V2, "taxonomy.json"), "utf8"));
const POINTS_DIR = path.join(V2, "bank", "points");
const KINDS = new Set(["single", "multi", "short"]);
const DIFFS = new Set(["basic", "standard", "challenge"]);
const OPTION_IDS = ["A", "B", "C", "D"];
const PATTERN = [
  { a01: "A", a02: "B", multi: "AB" },
  { a01: "C", a02: "D", multi: "ACD" },
  { a01: "B", a02: "A", multi: "BC" },
  { a01: "D", a02: "C", multi: "BCD" },
  { a01: "A", a02: "D", multi: "AD" },
  { a01: "C", a02: "B", multi: "CD" },
];

const argv = process.argv.slice(2);
const args = { writeReport: false, writeCluster: false, direction: null, minPerPoint: 4 };
for (const a of argv) {
  if (a === "--write-report") args.writeReport = true;
  else if (a === "--write-cluster") args.writeCluster = true;
  else if (a.startsWith("--direction=")) args.direction = a.slice("--direction=".length);
  else if (a.startsWith("--min-per-point=")) {
    const n = Number(a.slice("--min-per-point=".length));
    if (Number.isInteger(n) && n > 0) args.minPerPoint = n;
  }
}
const fullMode = !args.direction;
if (args.direction && !tax.directions.some((d) => d.id === args.direction)) {
  console.error(`未知方向：${args.direction}`);
  process.exit(2);
}
const directions = fullMode ? tax.directions : tax.directions.filter((d) => d.id === args.direction);
const expected = [];
for (const d of directions) for (const c of d.courses) for (const ch of c.chapters) {
  expected.push({ pointId: `v2-${c.id}-${String(ch.no).padStart(2, "0")}`, chapterNo: ch.no, topic: ch.title, direction: d, course: c });
}
const expectedById = new Map(expected.map((e) => [e.pointId, e]));

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);
const rel = (p) => path.relative(V2, p).replaceAll("\\", "/");
const norm = (s) => String(s).trim().replace(/\s+/g, " ").toLowerCase();

function checkContent(value, where, { multiline = false } = {}) {
  if (typeof value !== "string" || value.trim().length === 0) return;
  if (/````?\s*lh-|lh-question/i.test(value)) err(`${where}: 不应包含 lh-question/协议围栏`);
  if (/```/.test(value)) err(`${where}: 不得使用代码围栏（代码片段请用行内代码）`);
  if (value.includes("§")) err(`${where}: 不要使用 § 定界符`);
  if (/\bTODO\b|\bTBD\b|待补充|待完善|PLACEHOLDER/i.test(value)) err(`${where}: 含有占位内容`);
  if (/https?:\/\/|www\./i.test(value)) err(`${where}: 不得包含外部链接或网址`);
  if (/!\[[^\]]*\]\(|<img\b|<svg\b/i.test(value)) err(`${where}: 不得包含图片`);
  if (/这题有误|题目有误|可能有误/.test(value)) err(`${where}: 不应出现内部错误表述`);
  let dollars = 0;
  for (let i = 0; i < value.length; i++) {
    if (value[i] === "\\") { i++; continue; }
    if (value[i] === "$") dollars++;
  }
  if (dollars % 2 !== 0) warn(`${where}: $ 定界符数量为奇数（${dollars}），请核对公式/代码写法`);
  if (!multiline && /\n/.test(value)) { /* prompts may be multi-line; no-op */ }
}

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

function validateOption(o, i, where, seenIds, seenTexts) {
  if (!o || typeof o !== "object" || Array.isArray(o)) { err(`${where}: options[${i}] 必须是对象`); return; }
  if (typeof o.id !== "string" || !o.id.trim()) err(`${where}.options[${i}]: 缺少 id`);
  else { if (seenIds.has(o.id)) err(`${where}: 选项 id 重复：${o.id}`); seenIds.add(o.id); }
  if (typeof o.text !== "string" || !o.text.trim()) err(`${where}.options[${i}]: text 不能为空`);
  else {
    const n = norm(o.text);
    if (seenTexts.has(n)) err(`${where}: 选项文本重复：${o.text.slice(0, 30)}`);
    seenTexts.add(n);
    checkContent(o.text, `${where}.options[${i}].text`);
    if (/以上都(对|不对|正确|错误|是|不是)|以上均(对|不对|正确|错误)|A\s*和\s*B\s*都/.test(o.text)) err(`${where}.options[${i}]: 使用禁用组合选项`);
  }
}

function validateQuestion(q, where, exp, ctx) {
  if (!q || typeof q !== "object" || Array.isArray(q)) { err(`${where}: 题目必须是对象`); return; }
  const id = q.id;
  const prefix = `qb-${exp.pointId}-`;
  if (typeof id !== "string" || !id.trim()) err(`${where}: 缺少 id`);
  else {
    if (!id.startsWith(prefix)) err(`${where}: id 必须以 ${prefix} 开头（实际 ${id}）`);
    else {
      const suffix = id.slice(prefix.length);
      if (!/^\d{2,}$/.test(suffix)) err(`${where}: id 后缀须为两位数字（实际 ${suffix}）`);
    }
    if (ctx.ids.has(id)) err(`${where}: 本文档 id 重复：${id}`);
    ctx.ids.add(id);
    if (ctx.globalIds.has(id)) err(`${where}: 全局题目 id 重复：${id}`);
    ctx.globalIds.add(id);
  }
  const kind = q.kind;
  if (!KINDS.has(kind)) err(`${where}: kind 必须是 single/multi/short（实际 ${String(kind)}）`);
  const difficulty = q.difficulty;
  if (!DIFFS.has(difficulty)) err(`${where}: difficulty 必须是 basic/standard/challenge（实际 ${String(difficulty)}）`);
  if (typeof q.prompt !== "string" || !q.prompt.trim()) err(`${where}: prompt 不能为空`);
  else {
    checkContent(q.prompt, `${where}.prompt`);
    const n = norm(q.prompt);
    if (ctx.prompts.has(n)) err(`${where}: 题干与 ${ctx.prompts.get(n)} 重复`);
    else ctx.prompts.set(n, where);
    if (kind === "multi" && !/多选|多项|不止一项/.test(q.prompt)) err(`${where}: 多选题题干必须明确标注“多选/多项”`);
  }
  const options = q.options;
  const seenIds = new Set();
  const seenTexts = new Set();
  if (!Array.isArray(options)) err(`${where}: options 必须是数组`);
  else if (kind === "short") { if (options.length !== 0) err(`${where}: 简答题 options 必须为 []`); }
  else {
    if (options.length !== 4) err(`${where}: 选择题 options 必须恰好 4 个（A–D），实际 ${options.length}`);
    options.forEach((o, i) => validateOption(o, i, where, seenIds, seenTexts));
    if (options.length === 4) {
      const actual = options.map((o) => (o && typeof o === "object" ? o.id : undefined));
      if (JSON.stringify(actual) !== JSON.stringify(OPTION_IDS)) err(`${where}: 选项 id 必须依次为 A、B、C、D`);
    }
  }
  const answer = q.answer;
  if (!Array.isArray(answer)) err(`${where}: answer 必须是数组`);
  else if (kind === "short") { if (answer.length !== 0) err(`${where}: 简答题 answer 必须为 []`); }
  else if (kind === "single") {
    if (answer.length !== 1) err(`${where}: 单选 answer 必须恰好 1 个（实际 ${answer.length}）`);
    if (answer.some((x) => typeof x !== "string" || !seenIds.has(x))) err(`${where}: 单选 answer 含非选项 id`);
  } else if (kind === "multi") {
    if (answer.length < 2 || answer.length > 3) err(`${where}: 多选 answer 必须是 2–3 个（实际 ${answer.length}）`);
    if (new Set(answer).size !== answer.length) err(`${where}: 多选 answer 不能重复`);
    if (answer.some((x) => typeof x !== "string" || !seenIds.has(x))) err(`${where}: 多选 answer 含非选项 id`);
  }
  const reference = q.reference;
  if (typeof reference !== "string") err(`${where}: reference 必须是字符串（选择题写 ""）`);
  else if (kind === "short") {
    if (!reference.trim()) err(`${where}: 简答题 reference 不能为空`);
    else {
      checkContent(reference, `${where}.reference`);
      if (!/^参考答案[：:]/.test(reference.trim())) err(`${where}: 简答题 reference 应以“参考答案：”开头`);
      if (!/评分要点[：:]/.test(reference)) err(`${where}: 简答题 reference 须包含“评分要点：”`);
    }
  } else if (reference !== "") err(`${where}: 选择题 reference 必须为空字符串 ""`);
  const explanation = q.explanation;
  if (typeof explanation !== "string" || !explanation.trim()) err(`${where}: explanation 不能为空`);
  else {
    checkContent(explanation, `${where}.explanation`);
    if ((kind === "single" || kind === "multi") && !/^正确答案[：:]/.test(explanation.trim())) err(`${where}: 选择题 explanation 应以“正确答案：X。”开头`);
  }
  if (q.tags !== undefined && (!Array.isArray(q.tags) || q.tags.some((t) => typeof t !== "string"))) err(`${where}: tags 若提供必须是字符串数组`);
  if (typeof q.source !== "string" || !q.source.trim()) err(`${where}: source 为必填且不能为空`);
  else checkContent(q.source, `${where}.source`);
  ctx.kinds[kind] = (ctx.kinds[kind] || 0) + 1;
  ctx.diffs[difficulty] = (ctx.diffs[difficulty] || 0) + 1;
  if (kind === "single" && Array.isArray(answer) && typeof answer[0] === "string") ctx.letters[answer[0]] = (ctx.letters[answer[0]] || 0) + 1;
  if (kind === "multi" && Array.isArray(answer)) {
    const key = [...answer].sort().join("");
    ctx.combos[key] = (ctx.combos[key] || 0) + 1;
  }
}

function validatePoint(filePath, exp, ctx) {
  const where = rel(filePath);
  let obj;
  try { obj = JSON.parse(fs.readFileSync(filePath, "utf8").replace(/^\uFEFF/, "")); }
  catch (e) { err(`${where}: JSON 解析失败：${e.message}`); return null; }
  if (!obj || typeof obj !== "object" || Array.isArray(obj)) { err(`${where}: 顶层必须是 JSON 对象`); return null; }
  if (obj.schemaVersion !== 1) err(`${where}: schemaVersion 必须为 1`);
  if (obj.bankVersion !== "v2") err(`${where}: bankVersion 必须为 "v2"`);
  if (obj.stageId !== "vocational") err(`${where}: stageId 必须为 vocational`);
  if (obj.directionId !== exp.direction.id) err(`${where}: directionId 应为 ${exp.direction.id}`);
  if (obj.directionTitle !== exp.direction.title) err(`${where}: directionTitle 应为 ${exp.direction.title}`);
  if (obj.courseId !== exp.course.id) err(`${where}: courseId 应为 ${exp.course.id}`);
  if (obj.courseTitle !== exp.course.title) err(`${where}: courseTitle 应为 ${exp.course.title}`);
  if (obj.pointId !== exp.pointId) err(`${where}: pointId 应为 ${exp.pointId}`);
  if (path.basename(filePath) !== `${exp.pointId}.json`) err(`${where}: 文件名应为 ${exp.pointId}.json`);
  if (obj.topic !== exp.topic) err(`${where}: topic 应与章节标题一致（${exp.topic}），实际 ${JSON.stringify(obj.topic)}`);
  if (obj.chapterNo !== exp.chapterNo) err(`${where}: chapterNo 应为 ${exp.chapterNo}`);
  if (typeof obj.generatedAt !== "string" || !obj.generatedAt.trim()) err(`${where}: generatedAt 不能为空`);
  const questions = obj.questions;
  if (!Array.isArray(questions)) { err(`${where}: questions 必须是数组`); return obj; }
  if (questions.length < args.minPerPoint) err(`${where}: 至少 ${args.minPerPoint} 题，实际 ${questions.length}`);
  const local = { ids: new Set(), globalIds: ctx.globalIds, prompts: ctx.prompts, kinds: ctx.kinds, diffs: ctx.diffs, letters: ctx.letters, combos: ctx.combos };
  const byId = new Map();
  questions.forEach((q, i) => {
    const qWhere = `${where} → questions[${i}]${q && q.id ? `（${q.id}）` : ""}`;
    validateQuestion(q, qWhere, exp, local);
    if (q && typeof q.id === "string") {
      if (byId.has(q.id)) err(`${qWhere}: id 重复`);
      byId.set(q.id, q);
    }
  });
  const baseline = [
    { suffix: "01", kind: "single", difficulty: "basic" },
    { suffix: "02", kind: "single", difficulty: "standard" },
    { suffix: "03", kind: "short", difficulty: "standard" },
    { suffix: "04", kind: "multi", difficulty: "standard" },
  ];
  const t = PATTERN[(exp.chapterNo - 1) % PATTERN.length];
  for (const b of baseline) {
    const q = byId.get(`${`qb-${exp.pointId}-${b.suffix}`}`);
    if (!q) { err(`${where}: 缺少基线题 -${b.suffix}（应为 ${b.kind}/${b.difficulty}）`); continue; }
    if (q.kind !== b.kind) err(`${where}: 基线题 -${b.suffix} kind 应为 ${b.kind}`);
    if (q.difficulty !== b.difficulty) err(`${where}: 基线题 -${b.suffix} difficulty 应为 ${b.difficulty}`);
  }
  const q01 = byId.get(`qb-${exp.pointId}-01`);
  const q02 = byId.get(`qb-${exp.pointId}-02`);
  const q04 = byId.get(`qb-${exp.pointId}-04`);
  if (q01 && Array.isArray(q01.answer) && q01.answer[0] !== t.a01) err(`${where}: 01 答案应为 ${t.a01}，实际 ${q01.answer[0]}`);
  if (q02 && Array.isArray(q02.answer) && q02.answer[0] !== t.a02) err(`${where}: 02 答案应为 ${t.a02}，实际 ${q02.answer[0]}`);
  if (q04 && Array.isArray(q04.answer) && [...q04.answer].sort().join("") !== t.multi) err(`${where}: 04 多选答案应为 ${t.multi}，实际 ${[...q04.answer].sort().join("")}`);
  const perKind = { single: 0, multi: 0, short: 0 };
  const perDiff = { basic: 0, standard: 0, challenge: 0 };
  for (const q of questions) {
    if (q && perKind[q.kind] !== undefined) perKind[q.kind]++;
    if (q && perDiff[q.difficulty] !== undefined) perDiff[q.difficulty]++;
  }
  ctx.perPoint.push({ pointId: exp.pointId, topic: exp.topic, directionId: exp.direction.id, courseId: exp.course.id, count: questions.length, perKind, perDiff });
  return obj;
}

function main() {
  const absFiles = walkJson(POINTS_DIR).sort();
  const byPid = new Map(absFiles.map((fp) => [path.basename(fp, ".json"), fp]));
  if (byPid.size !== absFiles.length) err("bank/points/ 下存在同名知识点文件，请检查目录");
  const filePointIds = new Set(byPid.keys());
  const ctx = { globalIds: new Set(), prompts: new Map(), kinds: {}, diffs: {}, letters: { A: 0, B: 0, C: 0, D: 0 }, combos: {}, perPoint: [], objects: new Map() };
  for (const [pid, fp] of byPid) {
    if (!expectedById.has(pid)) {
      if (fullMode) err(`${rel(fp)}: 不在 v2 分类中（多余文件）`);
      continue;
    }
    const exp = expectedById.get(pid);
    const wantPath = path.join(POINTS_DIR, exp.course.id, `${exp.pointId}.json`);
    if (path.resolve(fp) !== path.resolve(wantPath)) err(`${rel(fp)}: 文件应位于 bank/points/${exp.course.id}/${exp.pointId}.json`);
    let obj;
    try { obj = JSON.parse(fs.readFileSync(fp, "utf8").replace(/^\uFEFF/, "")); } catch { obj = null; }
    if (obj && obj.pointId && obj.pointId !== pid) { err(`${rel(fp)}: pointId 与文件名不一致`); }
    const res = validatePoint(fp, exp, ctx);
    if (res) ctx.objects.set(pid, res);
  }
  for (const exp of expected) if (!filePointIds.has(exp.pointId)) err(`缺少知识点文件：bank/points/${exp.course.id}/${exp.pointId}.json`);

  const totalQuestions = ctx.perPoint.reduce((s, p) => s + p.count, 0);
  const covered = expected.filter((e) => filePointIds.has(e.pointId)).length;
  const kc = { single: 0, multi: 0, short: 0, ...ctx.kinds };
  const dc = { basic: 0, standard: 0, challenge: 0, ...ctx.diffs };
  const result = errors.length === 0 ? "PASS（0 error）" : `FAIL（${errors.length} error）`;
  const lines = [];
  lines.push(`# 专业章节题库 v2 校验报告 · 职业教育（vocational）${fullMode ? "全量" : `方向 ${args.direction}`}`);
  lines.push("");
  lines.push(`- 生成时间：${new Date().toISOString()}`);
  lines.push(`- 版本：${tax.version}；分类：${directions.length} 个方向 / ${directions.reduce((s, d) => s + d.courses.length, 0)} 门课程 / ${expected.length} 个章节知识点`);
  lines.push(`- 结果：**${result}**，warning ${warnings.length}`);
  lines.push(`- 覆盖：${covered}/${expected.length}；题目总数：${totalQuestions}（single ${kc.single} / multi ${kc.multi} / short ${kc.short}；basic ${dc.basic} / standard ${dc.standard} / challenge ${dc.challenge}）`);
  lines.push(`- 单选答案分布：A ${ctx.letters.A} / B ${ctx.letters.B} / C ${ctx.letters.C} / D ${ctx.letters.D}`);
  lines.push("");
  if (errors.length) { lines.push(`## 错误（${errors.length}）`, ""); for (const e of errors) lines.push(`- ${e}`); lines.push(""); }
  if (warnings.length) { lines.push(`## 警告（${warnings.length}）`, ""); for (const w of warnings) lines.push(`- ${w}`); lines.push(""); }
  else lines.push("## 警告", "", "无。", "");
  lines.push("## 按方向统计", "");
  lines.push("| directionId | 专业方向 | 课程 | 章节点 | 题目 | single | multi | short | 多选组合 |");
  lines.push("|---|---|---:|---:|---:|---:|---:|---:|---|");
  for (const d of directions) {
    const ps = ctx.perPoint.filter((p) => p.directionId === d.id);
    const combos = ps.length ? "按课程目标分布（每课 AB/ACD/BC/BCD/AD/CD 各 1）" : "—";
    lines.push(`| \`${d.id}\` | ${d.title} | ${d.courses.length} | ${ps.length} | ${ps.reduce((s, p) => s + p.count, 0)} | ${ps.reduce((s, p) => s + p.perKind.single, 0)} | ${ps.reduce((s, p) => s + p.perKind.multi, 0)} | ${ps.reduce((s, p) => s + p.perKind.short, 0)} | ${combos} |`);
  }
  lines.push("");
  lines.push("## 按课程统计", "");
  lines.push("| courseId | 课程 | 方向 | 章节点 | 题目 |");
  lines.push("|---|---|---|---:|---:|");
  for (const d of directions) for (const c of d.courses) {
    const ps = ctx.perPoint.filter((p) => p.courseId === c.id);
    lines.push(`| \`${c.id}\` | ${c.title} | ${d.title} | ${ps.length} | ${ps.reduce((s, p) => s + p.count, 0)} |`);
  }
  lines.push("");
  lines.push("## 说明", "");
  lines.push("- 本报告只覆盖结构/规则校验；答案正确性、干扰项是否成立、解析一致性、知识范围与难度须由独立验证者复核（见 `reports/verification/*.md`）。");
  lines.push("- 校验规则：每章 4 题（01 single/basic、02 single/standard、03 short/standard、04 multi/standard）；01/02/04 答案位置与多选组合按课程章节顺序固定；全量校验要求 48 课 288 章全部覆盖。");
  lines.push("- 共享 v1 校验器与 `extension/` 校验器不受影响；v2 为独立层，ID 以 `qb-v2-` 开头。");
  lines.push("");
  const reportText = lines.join("\n");
  console.log(reportText);
  if (args.writeReport && fullMode) {
    const rp = path.join(V2, "reports", "VALIDATION.md");
    fs.mkdirSync(path.dirname(rp), { recursive: true });
    fs.writeFileSync(rp, reportText, "utf8");
    console.log(`\n已写入：${rel(rp)}`);
  }
  if (args.writeCluster && fullMode) {
    if (errors.length) console.error("\n存在 error，未生成 v2 汇总 JSON。");
    else {
      const generatedAt = new Date().toISOString().slice(0, 10);
      for (const d of tax.directions) {
        for (const c of d.courses) {
          const points = c.chapters.map((ch) => ctx.objects.get(`v2-${c.id}-${String(ch.no).padStart(2, "0")}`)).filter(Boolean);
          const obj = { schemaVersion: 1, bankVersion: "v2", stageId: "vocational", directionId: d.id, directionTitle: d.title, courseId: c.id, courseTitle: c.title, generatedAt, points };
          const op = path.join(V2, "bank", "courses", `${c.id}.json`);
          fs.mkdirSync(path.dirname(op), { recursive: true });
          fs.writeFileSync(op, JSON.stringify(obj, null, 2) + "\n", "utf8");
        }
        const dirObj = {
          schemaVersion: 1, bankVersion: "v2", stageId: "vocational", directionId: d.id, directionTitle: d.title, category: d.category, jobDirections: d.jobDirections, generatedAt,
          courses: d.courses.map((c) => ({
            courseId: c.id, courseTitle: c.title,
            points: c.chapters.map((ch) => ctx.objects.get(`v2-${c.id}-${String(ch.no).padStart(2, "0")}`)).filter(Boolean),
          })),
        };
        const op = path.join(V2, "bank", "directions", `${d.id}.json`);
        fs.mkdirSync(path.dirname(op), { recursive: true });
        fs.writeFileSync(op, JSON.stringify(dirObj, null, 2) + "\n", "utf8");
      }
      const allObj = {
        schemaVersion: 1, bankVersion: "v2", stageId: "vocational", generatedAt, title: tax.title, version: tax.version,
        directions: tax.directions.map((d) => ({
          directionId: d.id, directionTitle: d.title, category: d.category,
          courses: d.courses.map((c) => ({ courseId: c.id, courseTitle: c.title, points: c.chapters.map((ch) => ctx.objects.get(`v2-${c.id}-${String(ch.no).padStart(2, "0")}`)).filter(Boolean) })),
        })),
      };
      const ap = path.join(V2, "bank", "vocational-v2.json");
      fs.writeFileSync(ap, JSON.stringify(allObj, null, 2) + "\n", "utf8");
      console.log(`已写入：bank/courses/*.json（${tax.directions.reduce((s, d) => s + d.courses.length, 0)}）、bank/directions/*.json（${tax.directions.length}）、bank/vocational-v2.json`);
    }
  }
  if (errors.length) process.exitCode = 1;
}

main();
