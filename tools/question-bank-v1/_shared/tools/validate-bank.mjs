#!/usr/bin/env node
/**
 * 理阶基础题库 v1 · 工作区结构校验器（零依赖 Node ESM）。
 *
 * 用法（在某个工作区目录下，如 question-bank-v1/junior/junior-math）：
 *   node ../../_shared/tools/validate-bank.mjs . --write-report --write-cluster
 *
 * 选项：
 *   --write-report        写入 reports/VALIDATION.md
 *   --write-cluster       无 error 时生成 bank/<clusterId>.json
 *   --min-per-point=N     每个知识点最少题数（默认 3）
 *
 * 说明：
 *  - 只校验结构/格式/覆盖/规则，不判断知识正确性；知识正确性必须由独立验证者完成。
 *  - 不写 bank/points/ 下任何文件（只读）；只按选项写 reports/VALIDATION.md 和 bank/<clusterId>.json。
 *  - 读取共享只读参考 _shared/reference/seed_catalog-v3.json；不要修改它。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url));
const SHARED_DIR = path.resolve(SCRIPT_DIR, "..");
const CATALOG_PATH = path.join(SHARED_DIR, "reference", "seed_catalog-v3.json");
const STAGE_IDS = new Set(["junior", "senior", "university", "vocational"]);
const KINDS = new Set(["single", "multi", "short"]);
const DIFFICULTIES = new Set(["basic", "standard", "challenge"]);
const OPTION_IDS = ["A", "B", "C", "D"];

function parseArgs(argv) {
  const out = { workspace: ".", writeReport: false, writeCluster: false, minPerPoint: 3 };
  for (const arg of argv) {
    if (arg === "--write-report") out.writeReport = true;
    else if (arg === "--write-cluster") out.writeCluster = true;
    else if (arg.startsWith("--min-per-point=")) {
      const n = Number(arg.slice("--min-per-point=".length));
      if (Number.isInteger(n) && n > 0) out.minPerPoint = n;
    } else if (!arg.startsWith("--")) out.workspace = arg;
  }
  return out;
}

const args = parseArgs(process.argv.slice(2));
const workspace = path.resolve(process.cwd(), args.workspace);
const workspaceName = path.basename(workspace);
const stageId = path.basename(path.dirname(workspace));
const clusterId = workspaceName;

const errors = [];
const warnings = [];
function err(message) { errors.push(message); }
function warn(message) { warnings.push(message); }
function rel(p) { return path.relative(workspace, p).replaceAll("\\", "/"); }

function readCatalog() {
  try {
    return JSON.parse(fs.readFileSync(CATALOG_PATH, "utf8"));
  } catch (e) {
    console.error(`无法读取共享参考 seed_catalog-v3.json：${e.message}`);
    process.exit(2);
  }
}

function nonEmptyString(value) {
  return typeof value === "string" && value.trim().length > 0;
}

function stringField(obj, field, where, { required = true } = {}) {
  const v = obj[field];
  if (v === undefined || v === null) {
    if (required) err(`${where}: 缺少字段 ${field}`);
    return "";
  }
  if (typeof v !== "string") {
    err(`${where}: ${field} 必须是字符串`);
    return "";
  }
  if (required && v.trim().length === 0) err(`${where}: ${field} 不能为空`);
  return v;
}

function checkContentText(value, where) {
  if (typeof value !== "string" || value.trim().length === 0) return;
  if (/````?\s*lh-|lh-question/i.test(value)) err(`${where}: 不应包含 lh-question/协议围栏`);
  if (value.includes("§")) err(`${where}: 不要使用 § 公式定界符，请用 $...$ / $$...$$`);
  if (/\bTODO\b|\bTBD\b|待补充|待完善|PLACEHOLDER/i.test(value)) {
    err(`${where}: 含有 TODO/待补充/占位内容`);
  }
  // 未转义的 $ 数量为奇数时，通常意味着公式定界符未闭合（也提醒金额符号改用“美元/元”）。
  let dollars = 0;
  for (let i = 0; i < value.length; i++) {
    if (value[i] === "\\") { i++; continue; }
    if (value[i] === "$") dollars++;
  }
  if (dollars % 2 !== 0) warn(`${where}: $ 定界符数量为奇数（${dollars}），请核对公式/金额写法`);
}

function normalizeText(s) {
  return String(s).trim().replace(/\s+/g, " ").toLowerCase();
}

function validateOption(opt, index, where, seenIds, seenTexts) {
  if (!opt || typeof opt !== "object" || Array.isArray(opt)) {
    err(`${where}: options[${index}] 必须是对象`);
    return;
  }
  const id = stringField(opt, "id", `${where}.options[${index}]`);
  const text = stringField(opt, "text", `${where}.options[${index}]`);
  if (id) {
    if (seenIds.has(id)) err(`${where}: 选项 id 重复：${id}`);
    seenIds.add(id);
  }
  if (text) {
    const n = normalizeText(text);
    if (seenTexts.has(n)) err(`${where}: 选项文本重复：${text.slice(0, 30)}`);
    seenTexts.add(n);
    checkContentText(text, `${where}.options[${index}].text`);
  }
}

function validateQuestion(q, where, point, ctx) {
  if (!q || typeof q !== "object" || Array.isArray(q)) {
    err(`${where}: 题目必须是对象`);
    return;
  }
  // id
  const id = stringField(q, "id", where);
  if (id) {
    const prefix = `qb-v1-${point.id}-`;
    if (!id.startsWith(prefix)) {
      err(`${where}: id 必须以 ${prefix} 开头（实际 ${id}）`);
    } else {
      const suffix = id.slice(prefix.length);
      if (!/^\d{2,}$/.test(suffix)) err(`${where}: id 后缀须为两位数字（实际 ${suffix}）`);
    }
    if (ctx.ids.has(id)) err(`${where}: 题目 id 在本文档中重复：${id}`);
    ctx.ids.add(id);
    if (ctx.globalIds.has(id)) err(`${where}: 题目 id 在工作区内重复：${id}`);
    ctx.globalIds.add(id);
  }
  // kind / difficulty
  const kind = q.kind;
  if (!KINDS.has(kind)) err(`${where}: kind 必须是 single/multi/short（实际 ${String(kind)}）`);
  const difficulty = q.difficulty;
  if (!DIFFICULTIES.has(difficulty)) err(`${where}: difficulty 必须是 basic/standard/challenge（实际 ${String(difficulty)}）`);
  // prompt
  const prompt = stringField(q, "prompt", where);
  if (prompt) {
    checkContentText(prompt, `${where}.prompt`);
    const n = normalizeText(prompt);
    if (ctx.prompts.has(n)) err(`${where}: 题干与 ${ctx.prompts.get(n)} 重复`);
    else ctx.prompts.set(n, where);
  }
  // options
  const options = q.options;
  const seenIds = new Set();
  const seenTexts = new Set();
  if (!Array.isArray(options)) {
    err(`${where}: options 必须是数组`);
  } else if (kind === "short") {
    if (options.length !== 0) err(`${where}: 简答题 options 必须为 []`);
  } else if (kind === "single" || kind === "multi") {
    if (options.length !== 4) err(`${where}: 选择题 options 必须恰好 4 个（A–D），实际 ${options.length}`);
    options.forEach((opt, i) => validateOption(opt, i, where, seenIds, seenTexts));
    if (options.length === 4) {
      const actual = options.map((o) => (o && typeof o === "object" ? o.id : undefined));
      if (JSON.stringify(actual) !== JSON.stringify(OPTION_IDS)) {
        err(`${where}: 选项 id 必须依次为 A、B、C、D（实际 ${JSON.stringify(actual)}）`);
      }
    }
  }
  // answer
  const answer = q.answer;
  if (!Array.isArray(answer)) {
    err(`${where}: answer 必须是数组`);
  } else if (kind === "short") {
    if (answer.length !== 0) err(`${where}: 简答题 answer 必须为 []`);
  } else if (kind === "single") {
    if (answer.length !== 1) err(`${where}: 单选 answer 必须恰好 1 个（实际 ${answer.length}）`);
    if (answer.some((x) => typeof x !== "string" || !seenIds.has(x))) {
      err(`${where}: 单选 answer 含非选项 id：${JSON.stringify(answer)}`);
    }
  } else if (kind === "multi") {
    if (answer.length < 2 || answer.length > 3) err(`${where}: 多选 answer 必须是 2–3 个（实际 ${answer.length}）`);
    if (new Set(answer).size !== answer.length) err(`${where}: 多选 answer 不能重复`);
    if (answer.some((x) => typeof x !== "string" || !seenIds.has(x))) {
      err(`${where}: 多选 answer 含非选项 id：${JSON.stringify(answer)}`);
    }
  }
  // reference
  const reference = q.reference;
  if (typeof reference !== "string") {
    err(`${where}: reference 必须是字符串（选择题写 ""）`);
  } else if (kind === "short") {
    if (reference.trim().length === 0) err(`${where}: 简答题 reference 不能为空`);
    checkContentText(reference, `${where}.reference`);
  } else if (reference !== "") {
    err(`${where}: 选择题 reference 必须为空字符串 ""`);
  }
  // explanation
  const explanation = stringField(q, "explanation", where);
  if (explanation) checkContentText(explanation, `${where}.explanation`);
  // tags / source
  if (q.tags !== undefined) {
    if (!Array.isArray(q.tags) || q.tags.some((t) => typeof t !== "string")) {
      err(`${where}: tags 若提供必须是字符串数组`);
    }
  }
  const source = stringField(q, "source", where);
  if (source) checkContentText(source, `${where}.source`);
  // stats
  ctx.kindCount[kind] = (ctx.kindCount[kind] || 0) + 1;
  ctx.diffCount[difficulty] = (ctx.diffCount[difficulty] || 0) + 1;
  if (kind === "single" && Array.isArray(answer) && typeof answer[0] === "string") {
    ctx.singleAnswers[answer[0]] = (ctx.singleAnswers[answer[0]] || 0) + 1;
  }
}

function validatePointFile(filePath, point, ctx) {
  const where = rel(filePath);
  let obj;
  try {
    obj = JSON.parse(fs.readFileSync(filePath, "utf8").replace(/^\uFEFF/, ""));
  } catch (e) {
    err(`${where}: JSON 解析失败：${e.message}`);
    return null;
  }
  if (!obj || typeof obj !== "object" || Array.isArray(obj)) {
    err(`${where}: 顶层必须是 JSON 对象`);
    return null;
  }
  if (obj.schemaVersion !== 1) err(`${where}: schemaVersion 必须为 1`);
  if (obj.bankVersion !== "v1") err(`${where}: bankVersion 必须为 "v1"`);
  if (obj.stageId !== stageId) err(`${where}: stageId 必须为 ${stageId}（实际 ${String(obj.stageId)}）`);
  if (obj.clusterId !== clusterId) err(`${where}: clusterId 必须为 ${clusterId}（实际 ${String(obj.clusterId)}）`);
  if (obj.pointId !== point.id) err(`${where}: pointId 必须为 ${point.id}（实际 ${String(obj.pointId)}）`);
  if (path.basename(filePath) !== `${point.id}.json`) {
    err(`${where}: 文件名必须为 ${point.id}.json`);
  }
  if (obj.topic !== point.title) err(`${where}: topic 必须与内容 v3 标题一致（${point.title}），实际 ${JSON.stringify(obj.topic)}`);
  if (!nonEmptyString(obj.generatedAt)) err(`${where}: generatedAt 必须为非空字符串（建议 YYYY-MM-DD）`);
  const questions = obj.questions;
  if (!Array.isArray(questions)) {
    err(`${where}: questions 必须是数组`);
    return obj;
  }
  if (questions.length < args.minPerPoint) {
    err(`${where}: 至少 ${args.minPerPoint} 题，实际 ${questions.length}`);
  }
  const localCtx = { ids: new Set(), globalIds: ctx.globalIds, prompts: ctx.prompts, kindCount: ctx.kindCount, diffCount: ctx.diffCount, singleAnswers: ctx.singleAnswers };
  const seenSuffixes = new Map();
  questions.forEach((q, i) => {
    const qWhere = `${where} → questions[${i}]${q && q.id ? `（${q.id}）` : ""}`;
    validateQuestion(q, qWhere, point, localCtx);
    if (q && typeof q.id === "string" && q.id.startsWith(`qb-v1-${point.id}-`)) {
      const suffix = q.id.slice(`qb-v1-${point.id}-`.length);
      if (seenSuffixes.has(suffix)) err(`${qWhere}: id 后缀重复：${suffix}`);
      else seenSuffixes.set(suffix, q);
    }
  });
  // 基线：01 single/basic、02 single/standard、03 short/standard
  const baseline = [
    { suffix: "01", kind: "single", difficulty: "basic" },
    { suffix: "02", kind: "single", difficulty: "standard" },
    { suffix: "03", kind: "short", difficulty: "standard" },
  ];
  for (const b of baseline) {
    const q = seenSuffixes.get(b.suffix);
    if (!q) {
      err(`${where}: 缺少基线题 -${b.suffix}（应为 ${b.kind}/${b.difficulty}）`);
      continue;
    }
    if (q.kind !== b.kind) err(`${where}: 基线题 -${b.suffix} 的 kind 应为 ${b.kind}，实际 ${String(q.kind)}`);
    if (q.difficulty !== b.difficulty) err(`${where}: 基线题 -${b.suffix} 的 difficulty 应为 ${b.difficulty}，实际 ${String(q.difficulty)}`);
  }
  const perKind = { single: 0, multi: 0, short: 0 };
  const perDiff = { basic: 0, standard: 0, challenge: 0 };
  for (const q of questions) {
    if (q && typeof q === "object") {
      if (perKind[q.kind] !== undefined) perKind[q.kind]++;
      if (perDiff[q.difficulty] !== undefined) perDiff[q.difficulty]++;
    }
  }
  ctx.perPoint.push({ pointId: point.id, title: point.title, count: questions.length, perKind, perDiff });
  return obj;
}

function main() {
  const catalog = readCatalog();
  const stage = catalog.stages.find((s) => s.id === stageId);
  const cluster = catalog.clusters.find((c) => c.id === clusterId && c.stageId === stageId);
  if (!STAGE_IDS.has(stageId) || !stage || !cluster) {
    console.error(`工作目录不符合预期：${workspace}`);
    console.error("请在工作区目录（question-bank-v1/<stageId>/<clusterId>/）内运行，例如 question-bank-v1/junior/junior-math。");
    process.exit(2);
  }
  const expectedPoints = catalog.points
    .filter((p) => p.clusterId === clusterId)
    .sort((a, b) => a.sortOrder - b.sortOrder || String(a.id).localeCompare(String(b.id)));
  const pointById = new Map(expectedPoints.map((p) => [p.id, p]));

  const pointsDir = path.join(workspace, "bank", "points");
  if (!fs.existsSync(pointsDir) || !fs.statSync(pointsDir).isDirectory()) {
    err(`缺少目录：bank/points/（请创建并写入题目文件）`);
  }
  const files = fs.existsSync(pointsDir)
    ? fs.readdirSync(pointsDir).filter((f) => f.toLowerCase().endsWith(".json")).sort()
    : [];
  const ctx = {
    globalIds: new Set(),
    prompts: new Map(),
    kindCount: {},
    diffCount: {},
    singleAnswers: {},
    perPoint: [],
  };
  const seenPoints = new Map();
  for (const file of files) {
    const filePath = path.join(pointsDir, file);
    let obj = null;
    // 先用文件名定位；若内容 pointId 存在，再以内容为准。
    let pointId = file.replace(/\.json$/i, "");
    let point = pointById.get(pointId);
    if (!point) {
      // 读取内容尝试给出更准确的 pointId 报错。
      try {
        const raw = JSON.parse(fs.readFileSync(filePath, "utf8").replace(/^\uFEFF/, ""));
        if (raw && typeof raw.pointId === "string") pointId = raw.pointId;
      } catch { /* 由 validatePointFile 报 JSON 错误 */ }
      point = pointById.get(pointId);
    }
    if (!point) {
      err(`bank/points/${file}: 不是本工作区（${clusterId}）的知识点文件（pointId=${pointId}）`);
      continue;
    }
    if (seenPoints.has(point.id)) {
      err(`bank/points/${file}: 知识点 ${point.id} 出现多个文件`);
      continue;
    }
    seenPoints.set(point.id, file);
    obj = validatePointFile(filePath, point, ctx);
    if (obj && typeof obj.pointId === "string" && obj.pointId !== point.id) {
      // 已在 validatePointFile 报错
    }
  }
  for (const p of expectedPoints) {
    if (!seenPoints.has(p.id)) err(`缺少知识点文件：bank/points/${p.id}.json`);
  }
  // 答案分布警告（单题量很少时仅提示）
  const singleTotal = Object.values(ctx.singleAnswers).reduce((a, b) => a + b, 0);
  if (singleTotal >= 6) {
    for (const id of OPTION_IDS) {
      const n = ctx.singleAnswers[id] || 0;
      if (n / singleTotal > 0.5) {
        warn(`单选正确答案分布偏向 ${id}：${n}/${singleTotal}（建议打散 A–D）`);
      }
    }
  }
  const totalQuestions = ctx.perPoint.reduce((s, p) => s + p.count, 0);
  const covered = expectedPoints.filter((p) => seenPoints.has(p.id)).length;

  const kc = { single: 0, multi: 0, short: 0, ...ctx.kindCount };
  const dc = { basic: 0, standard: 0, challenge: 0, ...ctx.diffCount };
  const result = errors.length === 0 ? "PASS（0 error）" : `FAIL（${errors.length} error）`;
  const lines = [];
  lines.push(`# 校验报告 · ${stage.title} / ${cluster.title}（${clusterId}）`);
  lines.push("");
  lines.push(`- 生成时间：${new Date().toISOString()}`);
  lines.push(`- 工作区：\`${workspace}\``);
  lines.push(`- 结果：**${result}**，warning ${warnings.length}`);
  lines.push(`- 知识点覆盖：${covered}/${expectedPoints.length}`);
  lines.push(`- 题目总数：${totalQuestions}（single ${kc.single} / multi ${kc.multi} / short ${kc.short}；basic ${dc.basic} / standard ${dc.standard} / challenge ${dc.challenge}）`);
  lines.push(`- 单选答案字母分布：${OPTION_IDS.map((id) => `${id} ${ctx.singleAnswers[id] || 0}`).join(" / ")}`);
  lines.push("");
  if (errors.length) {
    lines.push(`## 错误（${errors.length}）`);
    lines.push("");
    for (const e of errors) lines.push(`- ${e}`);
    lines.push("");
  }
  if (warnings.length) {
    lines.push(`## 警告（${warnings.length}）`);
    lines.push("");
    for (const w of warnings) lines.push(`- ${w}`);
    lines.push("");
  } else {
    lines.push("## 警告");
    lines.push("");
    lines.push("无。");
    lines.push("");
  }
  lines.push("## 按知识点");
  lines.push("");
  lines.push("| pointId | 知识点 | 题数 | single | multi | short | basic | standard | challenge |");
  lines.push("|---|---|---:|---:|---:|---:|---:|---:|---:|");
  for (const p of expectedPoints) {
    const row = ctx.perPoint.find((x) => x.pointId === p.id);
    if (row) {
      lines.push(`| \`${p.id}\` | ${p.title.replaceAll("|", "\\|")} | ${row.count} | ${row.perKind.single} | ${row.perKind.multi} | ${row.perKind.short} | ${row.perDiff.basic} | ${row.perDiff.standard} | ${row.perDiff.challenge} |`);
    } else {
      lines.push(`| \`${p.id}\` | ${p.title.replaceAll("|", "\\|")} | 0 | 0 | 0 | 0 | 0 | 0 | 0 |`);
    }
  }
  lines.push("");
  lines.push("## 说明");
  lines.push("");
  lines.push("- 本报告只覆盖结构/格式/规则校验；答案是否正确、是否有歧义、解析是否一致，须由独立验证者另行完成（见 `_shared/03-QUALITY-AND-VALIDATION.md`）。");
  lines.push("- 若 error > 0，请修正 `bank/points/*.json`，不要修改校验器或 `_shared`。");
  lines.push("");
  const reportText = lines.join("\n");

  console.log(reportText);
  if (args.writeReport) {
    const reportPath = path.join(workspace, "reports", "VALIDATION.md");
    fs.mkdirSync(path.dirname(reportPath), { recursive: true });
    fs.writeFileSync(reportPath, reportText, "utf8");
    console.log(`\n已写入：${rel(reportPath)}`);
  }
  if (args.writeCluster) {
    if (errors.length) {
      console.error("\n存在 error，未生成 bank/<clusterId>.json；修复后重试。");
    } else {
      const clusterObj = {
        schemaVersion: 1,
        bankVersion: "v1",
        stageId,
        clusterId,
        clusterTitle: cluster.title,
        generatedAt: new Date().toISOString().slice(0, 10),
        points: expectedPoints
          .map((p) => {
            const f = seenPoints.get(p.id);
            if (!f) return null;
            try {
              return JSON.parse(fs.readFileSync(path.join(pointsDir, f), "utf8").replace(/^\uFEFF/, ""));
            } catch { return null; }
          })
          .filter(Boolean),
      };
      const clusterPath = path.join(workspace, "bank", `${clusterId}.json`);
      fs.writeFileSync(clusterPath, JSON.stringify(clusterObj, null, 2) + "\n", "utf8");
      console.log(`已写入：${rel(clusterPath)}`);
    }
  }
  if (errors.length) process.exitCode = 1;
}

main();
