#!/usr/bin/env node
/**
 * 理阶高中高考全科扩展题库（gext-1.0）结构校验器。
 *
 * 用法：
 *   node extension/tools/validate-extension.mjs --write-report --write-cluster
 *   node extension/tools/validate-extension.mjs --only=gext-chinese-pronunciation,gext-chinese-vocabulary
 *
 * 说明：
 *  - 本脚本只服务 senior/extension 扩展包，不修改 _shared/ 和 v1 工作区；
 *  - 读取 extension/taxonomy-plan.json 作为分类与知识点清单；
 *  - 同时检查 taxonomy/points/<pointId>.json 元数据与 bank/points/<pointId>.json；
 *  - --only=... 仅校验指定知识点（写作过程中自检用，跳过覆盖率检查）；
 *  - --write-report 写入 reports/VALIDATION.md；
 *  - --write-cluster 无 error 时生成 bank/<categoryId>.json 与 bank/senior-extension.json；
 *  - 结构校验不代表知识正确；答案正确性、歧义与解析一致性由独立验证者负责。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url));
const EXT_DIR = path.resolve(SCRIPT_DIR, "..");
const PLAN_PATH = path.join(EXT_DIR, "taxonomy-plan.json");
const META_DIR = path.join(EXT_DIR, "taxonomy", "points");
const POINTS_DIR = path.join(EXT_DIR, "bank", "points");
const KINDS = new Set(["single", "multi", "short"]);
const DIFFICULTIES = new Set(["basic", "standard", "challenge"]);
const OPTION_IDS = ["A", "B", "C", "D"];
const V1_IDS = new Set([
  "senior-math-trig-periodic", "senior-math-vector-decomposition", "senior-math-derivative-rate", "math-law-of-large-numbers",
  "senior-physics-newton-second", "senior-physics-electric-field-potential", "senior-physics-momentum-conservation", "physics-electromagnetic-induction", "physics-wave-frequency",
  "senior-biology-membrane-transport", "senior-biology-segregation-law", "senior-biology-energy-flow", "biology-dna-gene", "biology-natural-selection",
  "senior-chemistry-reaction-rate", "senior-chemistry-redox", "senior-chemistry-equilibrium", "chemistry-chemical-bond", "chemistry-periodic-law",
  "senior-earth-kepler-laws", "senior-earth-rock-cycle", "senior-earth-atmospheric-circulation",
  "senior-economics-price-elasticity", "senior-economics-externalities-public-goods", "senior-economics-game-theory",
  "senior-learning-memory-strategies", "senior-learning-focus-attention", "senior-learning-stress-performance", "learning-forgetting-curve", "learning-spaced-repetition", "learning-deliberate-practice",
  "senior-tech-network-layers", "senior-tech-recursion-enumeration", "senior-tech-propositional-logic", "tech-syllogism", "tech-logical-fallacies",
]);

const argv = process.argv.slice(2);
const args = { writeReport: false, writeCluster: false, minPerPoint: 5, only: null };
for (const a of argv) {
  if (a === "--write-report") args.writeReport = true;
  else if (a === "--write-cluster") args.writeCluster = true;
  else if (a.startsWith("--min-per-point=")) {
    const n = Number(a.slice("--min-per-point=".length));
    if (Number.isInteger(n) && n > 0) args.minPerPoint = n;
  } else if (a.startsWith("--only=")) {
    args.only = new Set(a.slice("--only=".length).split(",").map((x) => x.trim()).filter(Boolean));
  }
}

const plan = JSON.parse(fs.readFileSync(PLAN_PATH, "utf8"));
const categories = plan.categories;
const allExpected = [];
const pointMeta = new Map();
const categoryMeta = new Map();
for (const cat of categories) {
  categoryMeta.set(cat.id, cat);
  for (const p of cat.points) {
    const entry = { ...p, categoryId: cat.id, categoryTitle: cat.title, sortOrder: allExpected.length + 1 };
    allExpected.push(entry);
    pointMeta.set(p.id, entry);
  }
}
let expectedPoints = allExpected;
if (args.only) {
  const unknown = [...args.only].filter((id) => !pointMeta.has(id));
  if (unknown.length) {
    console.error(`--only 含未知 pointId：${unknown.join("、")}`);
    process.exit(2);
  }
  expectedPoints = allExpected.filter((p) => args.only.has(p.id));
}

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);
const rel = (p) => path.relative(EXT_DIR, p).replaceAll("\\", "/");
const nonEmpty = (v) => typeof v === "string" && v.trim().length > 0;
const norm = (s) => String(s).trim().replace(/\s+/g, " ").toLowerCase();
const isStringArray = (v) => Array.isArray(v) && v.every((x) => typeof x === "string" && x.trim());

function checkContent(value, where) {
  if (typeof value !== "string" || value.trim().length === 0) return;
  if (/````?\s*lh-|lh-question/i.test(value)) err(`${where}: 不应包含 lh-question/协议围栏`);
  if (value.includes("§")) err(`${where}: 不要使用 § 公式定界符，请用 $...$ / $$...$$`);
  if (/\bTODO\b|\bTBD\b|待补充|待完善|PLACEHOLDER/i.test(value)) err(`${where}: 含有 TODO/待补充/占位内容`);
  if (/https?:\/\/|www\./i.test(value)) err(`${where}: 题目字段不得包含外部链接或网址`);
  if (/!\[[^\]]*\]\(|<img\b/i.test(value)) err(`${where}: 题目字段不得包含图片`);
  if (/这题有误|题目有误|可能有误/.test(value)) err(`${where}: 题目字段不应出现“这题有误/可能有误”类内部表述`);
  if (/以上都(对|不对|正确|错误|是|不是)|以上均(对|不对|正确|错误)|A\s*和\s*B\s*都/.test(value)) {
    err(`${where}: 不得使用“以上都对/都不对/A 和 B 都对”等组合选项`);
  }
  let dollars = 0;
  for (let i = 0; i < value.length; i++) {
    if (value[i] === "\\") { i++; continue; }
    if (value[i] === "$") dollars++;
  }
  if (dollars % 2 !== 0) warn(`${where}: $ 定界符数量为奇数（${dollars}），请核对公式/金额写法`);
}

function validateMeta(p) {
  const file = path.join(META_DIR, `${p.id}.json`);
  if (!fs.existsSync(file)) {
    err(`${p.id}: 缺少知识点元数据 taxonomy/points/${p.id}.json`);
    return;
  }
  let m;
  try {
    m = JSON.parse(fs.readFileSync(file, "utf8").replace(/^\uFEFF/, ""));
  } catch (e) {
    err(`${p.id}: 元数据 JSON 解析失败：${e.message}`);
    return;
  }
  if (m.id !== p.id) err(`${p.id}: 元数据 id 不一致（${String(m.id)}）`);
  if (m.categoryId !== p.categoryId) err(`${p.id}: 元数据 categoryId 应为 ${p.categoryId}（实际 ${String(m.categoryId)}）`);
  if (m.module !== p.module) err(`${p.id}: 元数据 module 应为 ${p.module}（实际 ${String(m.module)}）`);
  if (m.title !== p.title) err(`${p.id}: 元数据 title 应为 ${p.title}（实际 ${String(m.title)}）`);
  if (!["basic", "advanced"].includes(m.level)) err(`${p.id}: 元数据 level 必须是 basic/advanced`);
  if (typeof m.recommended !== "boolean") err(`${p.id}: 元数据 recommended 必须是布尔值`);
  if (!isStringArray(m.aliases) || m.aliases.length < 2 || m.aliases.length > 6) err(`${p.id}: 元数据 aliases 须为 2–6 个非空字符串`);
  if (!isStringArray(m.v1Links)) err(`${p.id}: 元数据 v1Links 必须是字符串数组（可为空数组）`);
  else for (const link of m.v1Links) if (!V1_IDS.has(link)) err(`${p.id}: v1Links 含未知 v1 知识点 ID：${link}`);
  if (!isStringArray(m.keyPoints) || m.keyPoints.length < 4 || m.keyPoints.length > 6) err(`${p.id}: 元数据 keyPoints 须为 4–6 条非空字符串`);
  for (const k of ["summary", "scope", "examFocus", "avoid"]) {
    if (!nonEmpty(m[k])) err(`${p.id}: 元数据 ${k} 不能为空`);
  }
  for (const k of ["summary", "scope", "examFocus", "avoid", ...(m.keyPoints || []), ...(m.aliases || [])]) {
    if (typeof k === "string") checkContent(k, `${p.id}.meta`);
  }
}

function checkOption(opt, index, where, seenIds, seenTexts) {
  if (!opt || typeof opt !== "object" || Array.isArray(opt)) {
    err(`${where}: options[${index}] 必须是对象`);
    return;
  }
  const id = opt.id;
  const text = opt.text;
  if (typeof id !== "string" || !id.trim()) err(`${where}.options[${index}]: 缺少 id`);
  else {
    if (seenIds.has(id)) err(`${where}: 选项 id 重复：${id}`);
    seenIds.add(id);
  }
  if (typeof text !== "string" || !text.trim()) err(`${where}.options[${index}]: text 不能为空`);
  else {
    const n = norm(text);
    if (seenTexts.has(n)) err(`${where}: 选项文本重复：${text.slice(0, 30)}`);
    seenTexts.add(n);
    checkContent(text, `${where}.options[${index}].text`);
  }
}

function validateQuestion(q, where, point, ctx) {
  if (!q || typeof q !== "object" || Array.isArray(q)) { err(`${where}: 题目必须是对象`); return; }
  const id = q.id;
  if (typeof id !== "string" || !id.trim()) err(`${where}: 缺少字段 id`);
  else {
    const prefix = `qb-v1-${point.id}-`;
    if (!id.startsWith(prefix)) err(`${where}: id 必须以 ${prefix} 开头（实际 ${id}）`);
    else {
      const suffix = id.slice(prefix.length);
      if (!/^\d{2,}$/.test(suffix)) err(`${where}: id 后缀须为两位数字（实际 ${suffix}）`);
    }
    if (ctx.ids.has(id)) err(`${where}: 题目 id 在本文档中重复：${id}`);
    ctx.ids.add(id);
    if (ctx.globalIds.has(id)) err(`${where}: 题目 id 在工作区内重复：${id}`);
    ctx.globalIds.add(id);
  }
  const kind = q.kind;
  if (!KINDS.has(kind)) err(`${where}: kind 必须是 single/multi/short（实际 ${String(kind)}）`);
  const difficulty = q.difficulty;
  if (!DIFFICULTIES.has(difficulty)) err(`${where}: difficulty 必须是 basic/standard/challenge（实际 ${String(difficulty)}）`);
  const prompt = q.prompt;
  if (typeof prompt !== "string" || !prompt.trim()) err(`${where}: prompt 不能为空`);
  else {
    checkContent(prompt, `${where}.prompt`);
    const n = norm(prompt);
    if (ctx.prompts.has(n)) err(`${where}: 题干与 ${ctx.prompts.get(n)} 重复`);
    else ctx.prompts.set(n, where);
    if (kind === "multi" && !/多选|多项|不止一项/.test(prompt)) {
      err(`${where}: 多选题题干必须明确标注“多选/多项”（建议在题干末尾写“（多选）”）`);
    }
  }
  const options = q.options;
  const seenIds = new Set();
  const seenTexts = new Set();
  if (!Array.isArray(options)) err(`${where}: options 必须是数组`);
  else if (kind === "short") {
    if (options.length !== 0) err(`${where}: 简答题 options 必须为 []`);
  } else {
    if (options.length !== 4) err(`${where}: 选择题 options 必须恰好 4 个（A–D），实际 ${options.length}`);
    options.forEach((o, i) => checkOption(o, i, where, seenIds, seenTexts));
    if (options.length === 4) {
      const actual = options.map((o) => (o && typeof o === "object" ? o.id : undefined));
      if (JSON.stringify(actual) !== JSON.stringify(OPTION_IDS)) {
        err(`${where}: 选项 id 必须依次为 A、B、C、D（实际 ${JSON.stringify(actual)}）`);
      }
    }
  }
  const answer = q.answer;
  if (!Array.isArray(answer)) err(`${where}: answer 必须是数组`);
  else if (kind === "short") {
    if (answer.length !== 0) err(`${where}: 简答题 answer 必须为 []`);
  } else if (kind === "single") {
    if (answer.length !== 1) err(`${where}: 单选 answer 必须恰好 1 个（实际 ${answer.length}）`);
    if (answer.some((x) => typeof x !== "string" || !seenIds.has(x))) err(`${where}: 单选 answer 含非选项 id：${JSON.stringify(answer)}`);
  } else if (kind === "multi") {
    if (answer.length < 2 || answer.length > 3) err(`${where}: 多选 answer 必须是 2–3 个（实际 ${answer.length}）`);
    if (new Set(answer).size !== answer.length) err(`${where}: 多选 answer 不能重复`);
    if (answer.some((x) => typeof x !== "string" || !seenIds.has(x))) err(`${where}: 多选 answer 含非选项 id：${JSON.stringify(answer)}`);
    if (answer.length >= 2 && answer.length <= 3) {
      const key = [...answer].sort().join("");
      ctx.multiCombos[key] = (ctx.multiCombos[key] || 0) + 1;
      for (const a of answer) ctx.multiOptionCounts[a] = (ctx.multiOptionCounts[a] || 0) + 1;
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
    }
  } else if (reference !== "") err(`${where}: 选择题 reference 必须为空字符串 ""`);
  const explanation = q.explanation;
  if (typeof explanation !== "string" || !explanation.trim()) err(`${where}: explanation 不能为空`);
  else {
    checkContent(explanation, `${where}.explanation`);
    if (kind === "single" && Array.isArray(answer) && answer.length === 1) {
      const m = explanation.trim().match(/^正确答案[：:]([A-D])/);
      if (!m) err(`${where}: 单选解析应以“正确答案：X。”开头`);
      else if (m[1] !== answer[0]) err(`${where}: 解析开头答案 ${m[1]} 与 answer ${answer[0]} 不一致`);
    }
    if (kind === "multi" && Array.isArray(answer)) {
      const m = explanation.trim().match(/^正确答案[：:]([A-D]{2,3})/);
      if (!m) err(`${where}: 多选解析应以“正确答案：AB。”形式开头`);
      else if ([...m[1]].sort().join("") !== [...answer].sort().join("")) {
        err(`${where}: 多选解析开头答案 ${m[1]} 与 answer ${JSON.stringify(answer)} 不一致`);
      }
    }
  }
  if (!Array.isArray(q.tags) || q.tags.length === 0 || q.tags.some((t) => typeof t !== "string" || !t.trim())) {
    err(`${where}: tags 须为非空字符串数组`);
  }
  const source = q.source;
  if (typeof source !== "string" || !source.trim()) err(`${where}: source 为必填且不能为空`);
  else if (source !== "原创") err(`${where}: source 应为 "原创"（实际 ${JSON.stringify(source)}）`);
  ctx.kindCount[kind] = (ctx.kindCount[kind] || 0) + 1;
  ctx.diffCount[difficulty] = (ctx.diffCount[difficulty] || 0) + 1;
  if (kind === "single" && Array.isArray(answer) && typeof answer[0] === "string") {
    ctx.singleAnswers[answer[0]] = (ctx.singleAnswers[answer[0]] || 0) + 1;
  }
}

function validatePointFile(filePath, expected, ctx) {
  const where = rel(filePath);
  let obj;
  try {
    obj = JSON.parse(fs.readFileSync(filePath, "utf8").replace(/^\uFEFF/, ""));
  } catch (e) {
    err(`${where}: JSON 解析失败：${e.message}`);
    return null;
  }
  if (!obj || typeof obj !== "object" || Array.isArray(obj)) { err(`${where}: 顶层必须是 JSON 对象`); return null; }
  if (obj.schemaVersion !== 1) err(`${where}: schemaVersion 必须为 1`);
  if (obj.bankVersion !== "v1-ext") err(`${where}: bankVersion 必须为 "v1-ext"`);
  if (obj.stageId !== "senior") err(`${where}: stageId 必须为 senior（实际 ${String(obj.stageId)}）`);
  if (obj.categoryId !== expected.categoryId) err(`${where}: categoryId 必须为 ${expected.categoryId}（实际 ${String(obj.categoryId)}）`);
  if (obj.categoryTitle !== expected.categoryTitle) err(`${where}: categoryTitle 必须为 ${expected.categoryTitle}（实际 ${JSON.stringify(obj.categoryTitle)}）`);
  if (obj.pointId !== expected.id) err(`${where}: pointId 必须为 ${expected.id}（实际 ${String(obj.pointId)}）`);
  if (path.basename(filePath) !== `${expected.id}.json`) err(`${where}: 文件名必须为 ${expected.id}.json`);
  if (obj.topic !== expected.title) err(`${where}: topic 必须与分类标题一致（${expected.title}），实际 ${JSON.stringify(obj.topic)}`);
  if (!nonEmpty(obj.generatedAt)) err(`${where}: generatedAt 必须为非空字符串（建议 YYYY-MM-DD）`);
  const questions = obj.questions;
  if (!Array.isArray(questions)) { err(`${where}: questions 必须是数组`); return obj; }
  if (questions.length < args.minPerPoint) err(`${where}: 至少 ${args.minPerPoint} 题，实际 ${questions.length}`);
  const localCtx = {
    ids: new Set(),
    globalIds: ctx.globalIds,
    prompts: ctx.prompts,
    kindCount: ctx.kindCount,
    diffCount: ctx.diffCount,
    singleAnswers: ctx.singleAnswers,
    multiCombos: ctx.multiCombos,
    multiOptionCounts: ctx.multiOptionCounts,
  };
  const seenSuffixes = new Map();
  questions.forEach((q, i) => {
    const qWhere = `${where} → questions[${i}]${q && q.id ? `（${q.id}）` : ""}`;
    validateQuestion(q, qWhere, expected, localCtx);
    if (q && typeof q.id === "string" && q.id.startsWith(`qb-v1-${expected.id}-`)) {
      const suffix = q.id.slice(`qb-v1-${expected.id}-`.length);
      if (seenSuffixes.has(suffix)) err(`${qWhere}: id 后缀重复：${suffix}`);
      else seenSuffixes.set(suffix, q);
    }
  });
  const baseline = [
    { suffix: "01", kind: "single", difficulty: "basic" },
    { suffix: "02", kind: "single", difficulty: "standard" },
    { suffix: "03", kind: "short", difficulty: "standard" },
    { suffix: "04", kind: "multi", difficulty: "standard" },
  ];
  for (const b of baseline) {
    const q = seenSuffixes.get(b.suffix);
    if (!q) { err(`${where}: 缺少基线题 -${b.suffix}（应为 ${b.kind}/${b.difficulty}）`); continue; }
    if (q.kind !== b.kind) err(`${where}: 基线题 -${b.suffix} 的 kind 应为 ${b.kind}，实际 ${String(q.kind)}`);
    if (q.difficulty !== b.difficulty) err(`${where}: 基线题 -${b.suffix} 的 difficulty 应为 ${b.difficulty}，实际 ${String(q.difficulty)}`);
  }
  const q05 = seenSuffixes.get("05");
  if (!q05) err(`${where}: 缺少挑战题 -05（challenge，kind 为 single 或 short）`);
  else {
    if (q05.difficulty !== "challenge") err(`${where}: -05 的 difficulty 应为 challenge，实际 ${String(q05.difficulty)}`);
    if (!["single", "short"].includes(q05.kind)) err(`${where}: -05 的 kind 应为 single 或 short，实际 ${String(q05.kind)}`);
  }
  const perKind = { single: 0, multi: 0, short: 0 };
  const perDiff = { basic: 0, standard: 0, challenge: 0 };
  for (const q of questions) {
    if (q && typeof q === "object") {
      if (perKind[q.kind] !== undefined) perKind[q.kind]++;
      if (perDiff[q.difficulty] !== undefined) perDiff[q.difficulty]++;
    }
  }
  ctx.perPoint.push({ pointId: expected.id, title: expected.title, categoryId: expected.categoryId, count: questions.length, perKind, perDiff });
  return obj;
}

function main() {
  if (!fs.existsSync(POINTS_DIR)) err("缺少目录：bank/points/（请创建并写入题目文件）");
  const files = fs.existsSync(POINTS_DIR)
    ? fs.readdirSync(POINTS_DIR).filter((f) => f.toLowerCase().endsWith(".json")).sort()
    : [];
  const ctx = {
    globalIds: new Set(),
    prompts: new Map(),
    kindCount: {},
    diffCount: {},
    singleAnswers: {},
    multiCombos: {},
    multiOptionCounts: {},
    perPoint: [],
    objects: new Map(),
  };
  const expectedById = new Map(expectedPoints.map((p) => [p.id, p]));
  const seen = new Map();
  for (const p of expectedPoints) validateMeta(p);
  for (const file of files) {
    const filePath = path.join(POINTS_DIR, file);
    let pointId = file.replace(/\.json$/i, "");
    let expected = expectedById.get(pointId);
    if (!expected) {
      try {
        const raw = JSON.parse(fs.readFileSync(filePath, "utf8").replace(/^\uFEFF/, ""));
        if (raw && typeof raw.pointId === "string") pointId = raw.pointId;
      } catch { /* handled below */ }
      expected = expectedById.get(pointId);
    }
    if (!expected) {
      if (!args.only) err(`bank/points/${file}: 不是本扩展包的知识点文件（pointId=${pointId}）`);
      continue;
    }
    if (seen.has(expected.id)) { err(`bank/points/${file}: 知识点 ${expected.id} 出现多个文件`); continue; }
    seen.set(expected.id, file);
    const obj = validatePointFile(filePath, expected, ctx);
    if (obj) ctx.objects.set(expected.id, obj);
  }
  for (const p of expectedPoints) if (!seen.has(p.id)) err(`缺少知识点文件：bank/points/${p.id}.json`);

  const catStats = new Map();
  const activeCategories = categories.filter((cat) => cat.points.some((p) => expectedById.has(p.id)));
  for (const cat of activeCategories) {
    const st = {
      single: { A: 0, B: 0, C: 0, D: 0 },
      singleTotal: 0,
      multiTotal: 0,
      combos: {},
      optionCounts: { A: 0, B: 0, C: 0, D: 0 },
    };
    for (const p of cat.points) {
      const obj = ctx.objects.get(p.id);
      if (!obj || !Array.isArray(obj.questions)) continue;
      for (const q of obj.questions) {
        if (q.kind === "single" && Array.isArray(q.answer) && typeof q.answer[0] === "string") {
          st.singleTotal++;
          if (st.single[q.answer[0]] !== undefined) st.single[q.answer[0]]++;
        }
        if (q.kind === "multi" && Array.isArray(q.answer) && q.answer.length >= 2 && q.answer.length <= 3) {
          st.multiTotal++;
          const key = [...q.answer].sort().join("");
          st.combos[key] = (st.combos[key] || 0) + 1;
          for (const a of q.answer) if (st.optionCounts[a] !== undefined) st.optionCounts[a]++;
        }
      }
    }
    catStats.set(cat.id, st);
    if (!args.only) {
      if (st.singleTotal >= 8) {
        for (const id of OPTION_IDS) {
          const n = st.single[id];
          if (n === 0) warn(`${cat.id}: 单选答案未出现 ${id}（建议 A–D 均衡，当前 ${OPTION_IDS.map((x) => `${x} ${st.single[x]}`).join(" / ")}）`);
          if (n / st.singleTotal > 0.5) warn(`${cat.id}: 单选答案分布偏向 ${id}：${n}/${st.singleTotal}（建议打散 A–D）`);
        }
      }
      if (st.multiTotal >= 4) {
        for (const [combo, n] of Object.entries(st.combos)) {
          if (n / st.multiTotal > 0.5) warn(`${cat.id}: 多选答案组合 ${combo} 使用过多（${n}/${st.multiTotal}），建议打散组合`);
        }
        for (const id of OPTION_IDS) {
          if (st.optionCounts[id] / st.multiTotal > 0.8) warn(`${cat.id}: 多选中选项 ${id} 为正确项的比例偏高（${st.optionCounts[id]}/${st.multiTotal}）`);
        }
      }
    }
  }

  const totalQuestions = ctx.perPoint.reduce((s, p) => s + p.count, 0);
  const covered = expectedPoints.filter((p) => seen.has(p.id)).length;
  const kc = { single: 0, multi: 0, short: 0, ...ctx.kindCount };
  const dc = { basic: 0, standard: 0, challenge: 0, ...ctx.diffCount };
  const result = errors.length === 0 ? "PASS（0 error）" : `FAIL（${errors.length} error）`;
  const lines = [];
  lines.push("# 扩展题库校验报告 · 高中（senior）· 高考全科扩展包（gext-1.0）");
  lines.push("");
  lines.push(`- 生成时间：${new Date().toISOString()}`);
  lines.push("- 扩展包：`extension/`（独立于种子内容 v3；不改变 `_shared/` 与 v1 工作区的校验）");
  lines.push(`- 结果：**${result}**，warning ${warnings.length}`);
  lines.push(`- 分类覆盖：${activeCategories.filter((c) => c.points.some((p) => expectedById.has(p.id)) && c.points.filter((p) => expectedById.has(p.id)).every((p) => seen.has(p.id))).length}/${activeCategories.length}；知识点覆盖：${covered}/${expectedPoints.length}`);
  lines.push(`- 题目总数：${totalQuestions}（single ${kc.single} / multi ${kc.multi} / short ${kc.short}；basic ${dc.basic} / standard ${dc.standard} / challenge ${dc.challenge}）`);
  lines.push("");
  if (errors.length) {
    lines.push(`## 错误（${errors.length}）`, "");
    for (const e of errors) lines.push(`- ${e}`);
    lines.push("");
  }
  if (warnings.length) {
    lines.push(`## 警告（${warnings.length}）`, "");
    for (const w of warnings) lines.push(`- ${w}`);
    lines.push("");
  } else {
    lines.push("## 警告", "", "无。", "");
  }
  lines.push("## 分类统计", "");
  lines.push("| categoryId | 分类 | 知识点 | 题目 | single | multi | short | 单选答案分布 | 多选组合 |");
  lines.push("|---|---|---:|---:|---:|---:|---:|---|---|");
  for (const cat of activeCategories) {
    const rows = ctx.perPoint.filter((p) => p.categoryId === cat.id);
    const count = rows.reduce((s, r) => s + r.count, 0);
    const st = catStats.get(cat.id);
    const dist = OPTION_IDS.map((id) => `${id} ${st.single[id]}`).join(" / ");
    const combos = Object.entries(st.combos).map(([k, v]) => `${k}×${v}`).join("、") || "—";
    lines.push(`| \`${cat.id}\` | ${cat.title} | ${rows.length}/${cat.points.filter((p) => expectedById.has(p.id)).length} | ${count} | ${rows.reduce((s, r) => s + r.perKind.single, 0)} | ${rows.reduce((s, r) => s + r.perKind.multi, 0)} | ${rows.reduce((s, r) => s + r.perKind.short, 0)} | ${dist} | ${combos} |`);
  }
  lines.push("");
  lines.push("## 按知识点", "");
  lines.push("| pointId | 知识点 | 分类 | 题数 | single | multi | short | basic | standard | challenge |");
  lines.push("|---|---|---|---:|---:|---:|---:|---:|---:|---:|");
  for (const p of expectedPoints) {
    const row = ctx.perPoint.find((x) => x.pointId === p.id);
    if (row) {
      lines.push(`| \`${p.id}\` | ${p.title.replaceAll("|", "\\|")} | \`${p.categoryId}\` | ${row.count} | ${row.perKind.single} | ${row.perKind.multi} | ${row.perKind.short} | ${row.perDiff.basic} | ${row.perDiff.standard} | ${row.perDiff.challenge} |`);
    } else {
      lines.push(`| \`${p.id}\` | ${p.title.replaceAll("|", "\\|")} | \`${p.categoryId}\` | 0 | 0 | 0 | 0 | 0 | 0 | 0 |`);
    }
  }
  lines.push("");
  lines.push("## 说明", "");
  lines.push("- 本扩展包按普通高中课程标准（2017年版2020年修订）所列高考文化科目组织，并参照中国高考评价体系与新高考共通模块设置知识点；具体考试范围、题型与分值以考生所在省份当年考试说明为准。");
  lines.push("- 本报告只覆盖结构/规则校验；答案正确性、干扰项是否成立、解析一致性、知识范围与难度须由独立验证者复核（见 `extension/reports/verification/*.md`）。");
  lines.push("- v1 种子题库仍以 `_shared/tools/validate-bank.mjs` 为准；本脚本不写入 8 个 v1 工作区的 `bank/points/` 或汇总结构。");
  lines.push("");
  const reportText = lines.join("\n");
  console.log(reportText);
  if (args.writeReport) {
    const reportPath = path.join(EXT_DIR, "reports", "VALIDATION.md");
    fs.mkdirSync(path.dirname(reportPath), { recursive: true });
    fs.writeFileSync(reportPath, reportText, "utf8");
    console.log(`\n已写入：${rel(reportPath)}`);
  }
  if (args.writeCluster) {
    if (errors.length) {
      console.error("\n存在 error，未生成扩展汇总 JSON；修复后重试。");
    } else {
      const generatedAt = new Date().toISOString().slice(0, 10);
      for (const cat of categories) {
        const objs = cat.points.map((p) => ctx.objects.get(p.id)).filter(Boolean);
        if (!objs.length) continue;
        const obj = {
          schemaVersion: 1,
          bankVersion: "v1-ext",
          stageId: "senior",
          categoryId: cat.id,
          categoryTitle: cat.title,
          generatedAt,
          source: "理阶高中高考全科扩展题库（gext-1.0）",
          points: objs,
        };
        const outPath = path.join(EXT_DIR, "bank", `${cat.id}.json`);
        fs.writeFileSync(outPath, JSON.stringify(obj, null, 2) + "\n", "utf8");
        console.log(`已写入：${rel(outPath)}`);
      }
      const allObj = {
        schemaVersion: 1,
        bankVersion: "v1-ext",
        stageId: "senior",
        generatedAt,
        title: "理阶高中高考全科扩展题库（gext-1.0）",
        taxonomyVersion: plan.version,
        categories: categories.map((cat) => ({
          categoryId: cat.id,
          categoryTitle: cat.title,
          points: cat.points.map((p) => ctx.objects.get(p.id)).filter(Boolean),
        })),
      };
      const allPath = path.join(EXT_DIR, "bank", "senior-extension.json");
      fs.writeFileSync(allPath, JSON.stringify(allObj, null, 2) + "\n", "utf8");
      console.log(`已写入：${rel(allPath)}`);
    }
  }
  if (errors.length) process.exitCode = 1;
}

main();
