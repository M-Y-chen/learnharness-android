#!/usr/bin/env node
/**
 * 职业教育岗位专项题库（jobs）结构校验器。
 * 用法：
 *   node jobs/tools/validate-jobs.mjs                          # 全量校验（80 岗 × 24 题）
 *   node jobs/tools/validate-jobs.mjs --jobs=job-soft-backend,job-net-ops   # 只校验指定岗位（写手/验证者自检）
 *   node jobs/tools/validate-jobs.mjs --write-report --write-cluster        # 全量校验并生成报告/汇总（仅全量模式）
 * 只读 bank/points 与既有 v1/extension/v2 题库；只有 --write-* 时写 jobs/reports/VALIDATION.md 与 jobs/bank/job-specific-all.json。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url));
const JOBS = path.resolve(SCRIPT_DIR, "..");
const ROOT = path.resolve(JOBS, "..");
const tax = JSON.parse(fs.readFileSync(path.join(JOBS, "taxonomy.json"), "utf8"));
const v2tax = JSON.parse(fs.readFileSync(path.join(ROOT, "v2", "taxonomy.json"), "utf8"));
const POINTS_DIR = path.join(JOBS, "bank", "points");
const KINDS = new Set(["single", "multi", "short"]);
const DIFFS = new Set(["basic", "standard", "challenge"]);
const OPTION_IDS = ["A", "B", "C", "D"];
const SINGLE_PATTERNS = [
  ["A", "B", "C", "D", "A", "B", "C", "D", "A", "B", "C", "D"],
  ["B", "C", "D", "A", "B", "C", "D", "A", "B", "C", "D", "A"],
  ["C", "D", "A", "B", "C", "D", "A", "B", "C", "D", "A", "B"],
  ["D", "A", "B", "C", "D", "A", "B", "C", "D", "A", "B", "C"],
];
const MULTI_BASE = ["AB", "ACD", "BC", "BCD", "AD", "CD"];

const argv = process.argv.slice(2);
const args = { writeReport: false, writeCluster: false, jobs: null };
for (const a of argv) {
  if (a === "--write-report") args.writeReport = true;
  else if (a === "--write-cluster") args.writeCluster = true;
  else if (a.startsWith("--jobs=")) args.jobs = a.slice("--jobs=".length).split(",").map((s) => s.trim()).filter(Boolean);
}
const jobById = new Map(tax.jobs.map((j, i) => [j.id, { ...j, index: i }]));
const fullMode = !args.jobs;
if (args.jobs) {
  for (const id of args.jobs) if (!jobById.has(id)) { console.error(`未知岗位：${id}`); process.exit(2); }
  if (args.writeReport || args.writeCluster) { console.error("--write-* 只能在全量模式下使用"); process.exit(2); }
}
const targetJobs = args.jobs ? args.jobs.map((id) => jobById.get(id)) : tax.jobs.map((j, i) => ({ ...j, index: i }));
const courseIds = new Set(v2tax.directions.flatMap((d) => d.courses.map((c) => c.id)));
const courseTitleById = new Map();
for (const d of v2tax.directions) for (const c of d.courses) courseTitleById.set(c.id, c.title);

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);
const rel = (p) => path.relative(JOBS, p).replaceAll("\\", "/");
const norm = (s) => String(s).trim().replace(/\s+/g, " ").toLowerCase();
const relRoot = (p) => path.relative(ROOT, p).replaceAll("\\", "/").replace(/^vocational\//, "");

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

/** 既有题库（v1 / extension / v2）题干与 ID 索引，用于跨层去重；不读 jobs/ 自身。 */
function buildExistingIndex() {
  const ids = new Set();
  const prompts = new Map();
  const skipDirs = new Set(["jobs", "mock-papers", "reports", "tools", "node_modules"]);
  function scan(dir) {
    if (!fs.existsSync(dir)) return;
    for (const ent of fs.readdirSync(dir, { withFileTypes: true })) {
      const p = path.join(dir, ent.name);
      if (ent.isDirectory()) {
        if (skipDirs.has(ent.name)) continue;
        scan(p);
      } else if (ent.isFile() && ent.name.toLowerCase().endsWith(".json")) {
        let data;
        try { data = JSON.parse(fs.readFileSync(p, "utf8").replace(/^\uFEFF/, "")); } catch { continue; }
        if (!data || !Array.isArray(data.questions)) continue;
        for (const q of data.questions) {
          if (!q || typeof q !== "object" || typeof q.id !== "string") continue;
          if (q.id.startsWith("qb-job-")) continue;
          ids.add(q.id);
          if (typeof q.prompt === "string") {
            const n = norm(q.prompt);
            if (n && !prompts.has(n)) prompts.set(n, relRoot(p));
          }
        }
      }
    }
  }
  scan(ROOT);
  return { ids, prompts };
}

function checkContent(value, where) {
  if (typeof value !== "string" || value.trim().length === 0) return;
  if (/````?\s*lh-|lh-question/i.test(value)) err(`${where}: 不应包含 lh-question/协议围栏`);
  if (/```/.test(value)) err(`${where}: 不得使用代码围栏（代码片段请用行内代码）`);
  if (value.includes("§")) err(`${where}: 不要使用 § 定界符`);
  if (/\bTODO\b|\bTBD\b|待补充|待完善|PLACEHOLDER/i.test(value)) err(`${where}: 含有占位内容`);
  if (/https?:\/\/|www\./i.test(value)) err(`${where}: 不得包含外部链接或网址`);
  if (/!\[[^\]]*\]\(|<img\b|<svg\b/i.test(value)) err(`${where}: 不得包含图片`);
  if (/这题有误|题目有误|可能有误/.test(value)) err(`${where}: 不应出现内部错误表述`);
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
  const prefix = `qb-${exp.jobId}-`;
  if (typeof id !== "string" || !id.trim()) err(`${where}: 缺少 id`);
  else {
    if (!id.startsWith(prefix)) err(`${where}: id 必须以 ${prefix} 开头（实际 ${id}）`);
    else if (!/^\d{2}$/.test(id.slice(prefix.length))) err(`${where}: id 后缀须为两位数字（实际 ${id.slice(prefix.length)}）`);
    if (ctx.ids.has(id)) err(`${where}: 本文档 id 重复：${id}`);
    ctx.ids.add(id);
    if (ctx.globalIds.has(id)) err(`${where}: 全局题目 id 重复：${id}`);
    ctx.globalIds.add(id);
  }
  const n = Number(String(id || "").slice(prefix.length));
  if (Number.isInteger(n) && n >= 1 && n <= 24) {
    const expKind = n <= 12 ? "single" : n <= 18 ? "multi" : "short";
    const expDiff = n <= 6 ? "basic" : "standard";
    if (q.kind !== expKind) err(`${where}: 题号 ${String(n).padStart(2, "0")} 应为 ${expKind}（实际 ${String(q.kind)}）`);
    if (q.difficulty !== expDiff) err(`${where}: 题号 ${String(n).padStart(2, "0")} 难度应为 ${expDiff}（实际 ${String(q.difficulty)}）`);
  } else if (typeof id === "string" && id.startsWith(prefix)) {
    err(`${where}: 题号后缀 ${String(id).slice(prefix.length)} 超出 01–24`);
  }
  const kind = q.kind;
  if (!KINDS.has(kind)) err(`${where}: kind 必须是 single/multi/short（实际 ${String(kind)}）`);
  if (!DIFFS.has(difficultyCheck(q))) err(`${where}: difficulty 必须是 basic/standard/challenge（实际 ${String(q.difficulty)}）`);
  function difficultyCheck(x) { return x.difficulty; }
  if (typeof q.prompt !== "string" || !q.prompt.trim()) err(`${where}: prompt 不能为空`);
  else {
    checkContent(q.prompt, `${where}.prompt`);
    const pn = norm(q.prompt);
    if (ctx.prompts.has(pn)) err(`${where}: 题干与 ${ctx.prompts.get(pn)} 重复`);
    else ctx.prompts.set(pn, where);
    if (ctx.existingPrompts.has(pn)) err(`${where}: 题干与既有题库 ${ctx.existingPrompts.get(pn)} 重复`);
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
    if (Number.isInteger(n) && n >= 1 && n <= 12 && typeof answer[0] === "string") {
      const target = SINGLE_PATTERNS[exp.index % 4][n - 1];
      if (answer.length === 1 && answer[0] !== target) err(`${where}: 单选答案应为 ${target}（本岗第 ${n} 题答案目标），实际 ${answer[0]}`);
      if (target !== undefined) {
        // 同时校验解析首句与答案一致
        if (typeof q.explanation === "string" && !new RegExp(`^正确答案[：:]\\s*${target}[。．.]`).test(q.explanation.trim())) {
          err(`${where}: 解析须以“正确答案：${target}。”开头`);
        }
      }
    }
  } else if (kind === "multi") {
    if (answer.length < 2 || answer.length > 3) err(`${where}: 多选 answer 必须是 2–3 个（实际 ${answer.length}）`);
    if (new Set(answer).size !== answer.length) err(`${where}: 多选 answer 不能重复`);
    if (answer.some((x) => typeof x !== "string" || !seenIds.has(x))) err(`${where}: 多选 answer 含非选项 id`);
    if (Number.isInteger(n) && n >= 13 && n <= 18) {
      const target = MULTI_BASE[(exp.index + (n - 13)) % 6];
      const key = Array.isArray(answer) ? [...answer].sort().join("") : "";
      if (key !== target) err(`${where}: 多选答案应为 ${target}（本岗第 ${n} 题组合目标），实际 ${key}`);
      if (typeof q.explanation === "string" && !new RegExp(`^正确答案[：:]\\s*${target}[。．.]`).test(q.explanation.trim())) {
        err(`${where}: 解析须以“正确答案：${target}。”开头`);
      }
    }
  }
  const reference = q.reference;
  if (typeof reference !== "string") err(`${where}: reference 必须是字符串（选择题写 ""）`);
  else if (kind === "short") {
    if (!reference.trim()) err(`${where}: 简答题 reference 不能为空`);
    else {
      checkContent(reference, `${where}.reference`);
      if (!/^参考答案[：:]/.test(reference.trim())) err(`${where}: 简答题 reference 应以“参考答案：”开头`);
      if (!/评分要点[：:]/.test(reference)) err(`${where}: 简答题 reference 须包含“评分要点：”`);
      const scoreNums = [...reference.matchAll(/(\d+(?:\.\d+)?)\s*分/g)].map((m) => Number(m[1]));
      if (scoreNums.length === 0) warn(`${where}: 参考答案/评分要点未出现明确分值`);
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
  ctx.diffs[q.difficulty] = (ctx.diffs[q.difficulty] || 0) + 1;
  if (kind === "single" && Array.isArray(answer) && typeof answer[0] === "string") ctx.letters[answer[0]] = (ctx.letters[answer[0]] || 0) + 1;
  if (kind === "multi" && Array.isArray(answer)) {
    const key = [...answer].sort().join("");
    ctx.combos[key] = (ctx.combos[key] || 0) + 1;
  }
}

function validateJob(job, ctx) {
  const fp = path.join(POINTS_DIR, `${job.id}.json`);
  const where = `bank/points/${job.id}.json`;
  if (!fs.existsSync(fp)) { err(`缺少岗位专项题库：${where}`); return null; }
  let obj;
  try { obj = JSON.parse(fs.readFileSync(fp, "utf8").replace(/^\uFEFF/, "")); } catch (e) { err(`${where}: JSON 解析失败：${e.message}`); return null; }
  if (!obj || typeof obj !== "object" || Array.isArray(obj)) { err(`${where}: 顶层必须是对象`); return null; }
  if (obj.schemaVersion !== 1) err(`${where}: schemaVersion 必须为 1`);
  if (obj.bankVersion !== "jobs-v1") err(`${where}: bankVersion 必须为 "jobs-v1"`);
  if (obj.stageId !== "vocational") err(`${where}: stageId 必须为 "vocational"`);
  if (obj.jobId !== job.id) err(`${where}: jobId 应为 ${job.id}（实际 ${String(obj.jobId)}）`);
  if (obj.jobTitle !== job.title) err(`${where}: jobTitle 应为 ${job.title}（实际 ${String(obj.jobTitle)}）`);
  if (obj.familyId !== job.familyId) err(`${where}: familyId 应为 ${job.familyId}（实际 ${String(obj.familyId)}）`);
  if (obj.directionId !== job.directionId) err(`${where}: directionId 应为 ${job.directionId}（实际 ${String(obj.directionId)}）`);
  if (!obj.familyTitle) err(`${where}: familyTitle 不能为空`);
  if (!obj.directionTitle) err(`${where}: directionTitle 不能为空`);
  const mc = obj.mappedCourses;
  if (!Array.isArray(mc) || mc.length !== 3) err(`${where}: mappedCourses 必须恰为 3 门课程`);
  else {
    if (new Set(mc).size !== mc.length) err(`${where}: mappedCourses 有重复`);
    if (JSON.stringify(mc) !== JSON.stringify(job.mappedCourses)) err(`${where}: mappedCourses 应与 taxonomy 一致（${job.mappedCourses.join(",")}）`);
    for (const c of mc) {
      if (!courseIds.has(c)) err(`${where}: 未知课程 ${c}`);
      else if (!courseTitleById.has(c)) err(`${where}: 课程 ${c} 缺少标题`);
    }
  }
  if (typeof obj.generatedAt !== "string" || !/^\d{4}-\d{2}-\d{2}$/.test(obj.generatedAt)) err(`${where}: generatedAt 须为 YYYY-MM-DD`);
  const qs = obj.questions;
  if (!Array.isArray(qs)) { err(`${where}: questions 必须是数组`); return obj; }
  if (qs.length !== 24) err(`${where}: 题目数应为 24，实际 ${qs.length}`);
  const exp = { jobId: job.id, index: job.index };
  qs.forEach((q, i) => validateQuestion(q, `${where}#${q && q.id ? q.id : i + 1}`, exp, ctx));
  const ids = new Set(qs.map((q) => q && q.id));
  for (let n = 1; n <= 24; n++) {
    const want = `qb-${job.id}-${String(n).padStart(2, "0")}`;
    if (!ids.has(want)) err(`${where}: 缺少题目 ${want}`);
  }
  return obj;
}

const existing = buildExistingIndex();
const ctx = {
  ids: new Set(), globalIds: new Set(), prompts: new Map(), existingPrompts: existing.prompts,
  kinds: {}, diffs: {}, letters: {}, combos: {},
};
const files = fullMode
  ? tax.jobs.map((j, i) => ({ id: j.id, fileExists: fs.existsSync(path.join(POINTS_DIR, `${j.id}.json`)) }))
  : args.jobs.map((id) => ({ id, fileExists: fs.existsSync(path.join(POINTS_DIR, `${id}.json`)) }));
const documents = [];
for (const j of targetJobs) {
  const doc = validateJob(j, ctx);
  if (doc) documents.push({ job: j, doc });
}
if (fullMode) {
  const extra = walkJson(POINTS_DIR).filter((p) => !tax.jobs.some((j) => path.basename(p) === `${j.id}.json`));
  for (const p of extra) err(`存在未在 taxonomy 中登记的岗位题库文件：${rel(p)}`);
}

const now = new Date().toISOString();
const fmtMap = (m) => Object.entries(m).sort().map(([k, v]) => `${k} ${v}`).join(" / ") || "—";
const kindStr = `single ${ctx.kinds.single || 0} / multi ${ctx.kinds.multi || 0} / short ${ctx.kinds.short || 0}`;
console.log(`== 岗位专项题库校验（${fullMode ? "全量" : "局部：" + args.jobs.join(",")}） ==`);
console.log(`- 生成时间：${now}`);
console.log(`- 岗位覆盖：${documents.length}/${targetJobs.length}；题目总数：${(ctx.kinds.single || 0) + (ctx.kinds.multi || 0) + (ctx.kinds.short || 0)}（${kindStr}）`);
console.log(`- 难度：${fmtMap(ctx.diffs)}`);
console.log(`- 单选答案分布：${fmtMap(ctx.letters)}`);
console.log(`- 多选组合分布：${Object.entries(ctx.combos).sort().map(([k, v]) => `${k}×${v}`).join("、") || "—"}`);
console.log(`- 结果：**${errors.length ? "FAIL" : "PASS"}（${errors.length} error）**，warning ${warnings.length}`);
if (errors.length) {
  console.log(`\n## 错误（${errors.length}）`);
  for (const e of errors.slice(0, 80)) console.log(`- ${e}`);
  if (errors.length > 80) console.log(`- ……其余 ${errors.length - 80} 条见 --write-report 输出`);
}
if (warnings.length) {
  console.log(`\n## 警告（${warnings.length}）`);
  for (const w of warnings.slice(0, 30)) console.log(`- ${w}`);
}

if (args.writeReport) {
  const lines = [
    "# 岗位专项题库结构校验报告（jobs）",
    "",
    `- 生成时间：${now}`,
    `- 校验器：\`jobs/tools/validate-jobs.mjs\`（只读 bank/points；结构/规则校验，不替代独立内容验证）`,
    `- 分类：${tax.families.length} 个岗位大类 / ${tax.jobs.length} 个具体岗位；每岗 24 道岗位专项题（01–06 基础单选、07–12 标准单选、13–18 标准多选、19–24 标准简答）`,
    `- 结果：**${errors.length ? "FAIL" : "PASS"}（${errors.length} error）**，warning ${warnings.length}`,
    `- 覆盖：${documents.length}/${tax.jobs.length}；题目总数：${(ctx.kinds.single || 0) + (ctx.kinds.multi || 0) + (ctx.kinds.short || 0)}（${kindStr}）`,
    `- 难度：${fmtMap(ctx.diffs)}`,
    `- 单选答案分布：${fmtMap(ctx.letters)}（每岗 12 题各字母 3 次）`,
    `- 多选组合分布：${Object.entries(ctx.combos).sort().map(([k, v]) => `${k}×${v}`).join("、") || "—"}（每岗六种组合各一次）`,
    `- 跨层去重：与 v1 / extension / v2 既有题库题干及全局 ID 比对（既有题库 ${existing.prompts.size} 道题）`,
    "",
    "## 规则",
    "",
    "- 每岗 24 题：01–06 single/basic、07–12 single/standard、13–18 multi/standard、19–24 short/standard；题目 ID 为 `qb-<jobId>-NN`。",
    "- 单选答案目标由岗位序号决定（每岗 A/B/C/D 各 3 次）；多选六种组合（AB、ACD、BC、BCD、AD、CD）每岗各一次；选择解析以“正确答案：X。”开头。",
    "- 多选题干须含“多选/多项/不止一项”，恰 4 选项、2–3 个正确项；简答参考答案以“参考答案：”开头且含“评分要点：”。",
    "- 内容规范：原创；无外链、图片、真实品牌/隐私、代码围栏、占位符、§、禁用组合选项；题干不与既有题库或其他岗位重复。",
    "",
    "## 岗位大类统计",
    "",
    "| 岗位大类 | 岗位数 | 专项题 |",
    "|---|---:|---:|",
  ];
  for (const f of tax.families) {
    const n = tax.jobs.filter((j) => j.familyId === f.id).length;
    lines.push(`| ${f.title} | ${n} | ${n * 24} |`);
  }
  if (errors.length) {
    lines.push("", `## 错误（${errors.length}）`, "", ...errors.map((e) => `- ${e}`));
  }
  if (warnings.length) {
    lines.push("", `## 警告（${warnings.length}）`, "", ...warnings.map((w) => `- ${w}`));
  }
  lines.push(
    "",
    "## 说明",
    "",
    "- 本报告只覆盖结构/规则校验；答案正确性、干扰项是否成立、解析一致性、岗位贴合度与难度须由独立验证者复核（见 `jobs/reports/verification/*.md`）。",
    "- 既有题库（v1 / extension / v2）与共享校验器不受影响；jobs 为独立第四层，`bankVersion: \"jobs-v1\"`，ID 以 `qb-job-` 开头。",
    "",
  );
  fs.mkdirSync(path.join(JOBS, "reports"), { recursive: true });
  fs.writeFileSync(path.join(JOBS, "reports", "VALIDATION.md"), lines.join("\n"), "utf8");
  console.log("已写入：reports/VALIDATION.md");
}

if (args.writeCluster && !errors.length) {
  const out = {
    schemaVersion: 1,
    bankVersion: "jobs-v1",
    stageId: "vocational",
    generatedAt: tax.generatedAt || "2027-01-01",
    title: "职业教育岗位专项题库（12 大类 / 80 岗位 / 1920 题）",
    families: tax.families,
    jobCount: tax.jobs.length,
    questionCount: (ctx.kinds.single || 0) + (ctx.kinds.multi || 0) + (ctx.kinds.short || 0),
    jobs: tax.jobs.map((j, i) => {
      const doc = documents.find((d) => d.job.id === j.id)?.doc;
      return {
        jobId: j.id, jobTitle: j.title, familyId: j.familyId, directionId: j.directionId,
        mappedCourses: j.mappedCourses, questionCount: doc ? doc.questions.length : 0,
        questions: doc ? doc.questions : [],
      };
    }),
  };
  fs.writeFileSync(path.join(JOBS, "bank", "job-specific-all.json"), JSON.stringify(out, null, 2) + "\n", "utf8");
  console.log("已写入：bank/job-specific-all.json");
}

if (errors.length) process.exitCode = 1;
