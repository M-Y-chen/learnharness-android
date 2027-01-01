#!/usr/bin/env node
/**
 * 理阶考研方向扩展题库（university/kaoyan）结构校验器与汇总生成器。
 *
 * 用法（任意目录）：
 *   node university/kaoyan/tools/validate-kaoyan.mjs --write-report --write-cluster
 *   node university/kaoyan/tools/validate-kaoyan.mjs --workspace=ky-math --write-report --write-cluster
 *   node university/kaoyan/tools/validate-kaoyan.mjs --require-verification
 *
 * 说明：
 *  - 只服务 university/kaoyan/ 扩展包，不修改 _shared/ 下的共享校验器与种子目录；
 *  - 读取 kaoyan/taxonomy.json 作为专业工作区与知识点清单；
 *  - 读取 workspaces/<workspaceId>/bank/points/*.json；
 *  - 默认校验全部 16 个工作区；--workspace=<id> 只校验一个工作区（可写该工作区的报告与汇总）；
 *  - --write-report 写入每个已校验工作区的 reports/VALIDATION.md；全量模式下另写 kaoyan/reports/VALIDATION.md；
 *  - --write-cluster 在无 error 时生成每个工作区的 bank/<workspaceId>.json；全量模式另生成 kaoyan/bank/university-kaoyan.json；
 *  - --require-verification 额外检查每个知识点的 reports/verification/<pointId>.md 是否存在且含 verified 结论；
 *  - 结构校验只查格式/规则；答案正确性、歧义与解析一致性由独立验证者负责。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const SCRIPT_DIR = path.dirname(fileURLToPath(import.meta.url));
const KAOYAN_DIR = path.resolve(SCRIPT_DIR, "..");
const TAXONOMY_PATH = path.join(KAOYAN_DIR, "taxonomy.json");
const WORKSPACES_DIR = path.join(KAOYAN_DIR, "workspaces");
const KINDS = new Set(["single", "multi", "short"]);
const DIFFICULTIES = new Set(["basic", "standard", "challenge"]);
const OPTION_IDS = ["A", "B", "C", "D"];
const BANK_VERSION = "v1-kaoyan";

const argv = process.argv.slice(2);
const args = {
  writeReport: false,
  writeCluster: false,
  requireVerification: false,
  workspaceId: null,
  minPerPoint: 4,
};
for (const a of argv) {
  if (a === "--write-report") args.writeReport = true;
  else if (a === "--write-cluster") args.writeCluster = true;
  else if (a === "--require-verification") args.requireVerification = true;
  else if (a.startsWith("--workspace=")) args.workspaceId = a.slice("--workspace=".length).trim();
  else if (a.startsWith("--min-per-point=")) {
    const n = Number(a.slice("--min-per-point=".length));
    if (Number.isInteger(n) && n > 0) args.minPerPoint = n;
  }
}

function readJson(file) {
  return JSON.parse(fs.readFileSync(file, "utf8").replace(/^\uFEFF/, ""));
}

const taxonomy = readJson(TAXONOMY_PATH);
const allWorkspaces = taxonomy.workspaces;
const selectedWorkspaces = args.workspaceId
  ? allWorkspaces.filter((w) => w.id === args.workspaceId)
  : allWorkspaces;
if (args.workspaceId && selectedWorkspaces.length === 0) {
  console.error(`未知工作区：${args.workspaceId}（可用：${allWorkspaces.map((w) => w.id).join("、")}）`);
  process.exit(2);
}
const isFullRun = !args.workspaceId;

const BASELINE = [
  { suffix: "01", kind: "single", difficulty: "standard" },
  { suffix: "02", kind: "single", difficulty: "challenge" },
  { suffix: "03", kind: "short", difficulty: "challenge" },
  { suffix: "04", kind: "multi", difficulty: "challenge" },
];

function makeRel(base) {
  return (p) => path.relative(base, p).replaceAll("\\", "/");
}
const nonEmpty = (v) => typeof v === "string" && v.trim().length > 0;
const norm = (s) => String(s).trim().replace(/\s+/g, " ").toLowerCase();

function checkContent(value, where, err, warn) {
  if (typeof value !== "string" || value.trim().length === 0) return;
  if (/````?\s*lh-|lh-question/i.test(value)) err(`${where}: 不应包含 lh-question/协议围栏`);
  if (value.includes("§")) err(`${where}: 不要使用 § 公式定界符，请用 $...$ / $$...$$`);
  if (/\bTODO\b|\bTBD\b|待补充|待完善|PLACEHOLDER/i.test(value)) err(`${where}: 含有 TODO/待补充/占位内容`);
  if (/https?:\/\/|www\./i.test(value)) err(`${where}: 题目字段不得包含外部链接或网址`);
  if (/!\[[^\]]*\]\(|<img\b/i.test(value)) err(`${where}: 题目字段不得包含图片`);
  if (/这题有误|题目有误|可能有误/.test(value)) err(`${where}: 题目字段不应出现“这题有误/可能有误”类内部表述`);
  let dollars = 0;
  for (let i = 0; i < value.length; i++) {
    if (value[i] === "\\") { i++; continue; }
    if (value[i] === "$") dollars++;
  }
  if (dollars % 2 !== 0) warn(`${where}: $ 定界符数量为奇数（${dollars}），请核对公式/金额写法`);
}

function checkOption(opt, index, where, seenIds, seenTexts, err) {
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
    checkContent(text, `${where}.options[${index}].text`, err, () => {});
    if (/以上都(对|不对|正确|错误|是|不是)|以上均(对|不对|正确|错误)|A\s*和\s*B\s*都/.test(text)) {
      err(`${where}.options[${index}]: 使用“以上都对/都不对/A 和 B 都对”等禁用选项`);
    }
  }
}

function validateQuestion(q, where, point, ws, ctx, err, warn) {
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
    if (ctx.globalIds.has(id)) err(`${where}: 题目 id 在扩展包内重复：${id}`);
    ctx.globalIds.add(id);
  }
  const kind = q.kind;
  if (!KINDS.has(kind)) err(`${where}: kind 必须是 single/multi/short（实际 ${String(kind)}）`);
  const difficulty = q.difficulty;
  if (!DIFFICULTIES.has(difficulty)) err(`${where}: difficulty 必须是 basic/standard/challenge（实际 ${String(difficulty)}）`);

  const prompt = q.prompt;
  if (typeof prompt !== "string" || !prompt.trim()) err(`${where}: prompt 不能为空`);
  else {
    checkContent(prompt, `${where}.prompt`, err, warn);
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
    options.forEach((o, i) => checkOption(o, i, where, seenIds, seenTexts, err));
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
      checkContent(reference, `${where}.reference`, err, warn);
      if (!/^参考答案[：:]/.test(reference.trim())) err(`${where}: 简答题 reference 应以“参考答案：”开头`);
      // 允许“评分要点：”“评分要点（满分10分）：”等写法；必须有评分要点栏目。
      if (!/评分要点[：:]|评分要点（[^）]*）[：:]/.test(reference)) err(`${where}: 简答题 reference 须包含“评分要点：”或“评分要点（…）：”`);
    }
  } else if (reference !== "") err(`${where}: 选择题 reference 必须为空字符串 ""`);

  const explanation = q.explanation;
  if (typeof explanation !== "string" || !explanation.trim()) err(`${where}: explanation 不能为空`);
  else {
    checkContent(explanation, `${where}.explanation`, err, warn);
    if (kind === "single") {
      const m = explanation.trim().match(/^正确答案[：:]\s*([A-D])/);
      if (!m) err(`${where}: 单选解析应以“正确答案：X。”开头`);
      else if (Array.isArray(answer) && answer.length === 1 && m[1] !== answer[0]) {
        err(`${where}: 解析开头“正确答案：${m[1]}”与 answer ${JSON.stringify(answer)} 不一致`);
      }
    } else if (kind === "multi") {
      if (!/^正确答案[：:]/.test(explanation.trim())) err(`${where}: 多选解析应以“正确答案：X。”开头`);
    }
  }

  if (q.tags !== undefined) {
    if (!Array.isArray(q.tags) || q.tags.some((t) => typeof t !== "string")) err(`${where}: tags 若提供必须是字符串数组`);
  }
  const source = q.source;
  if (typeof source !== "string" || !source.trim()) err(`${where}: source 为必填且不能为空`);
  else checkContent(source, `${where}.source`, err, warn);

  ctx.kindCount[kind] = (ctx.kindCount[kind] || 0) + 1;
  ctx.diffCount[difficulty] = (ctx.diffCount[difficulty] || 0) + 1;
  if (kind === "single" && Array.isArray(answer) && typeof answer[0] === "string") {
    ctx.singleAnswers[answer[0]] = (ctx.singleAnswers[answer[0]] || 0) + 1;
  }
}

function validateWorkspace(ws) {
  const wsDir = path.join(WORKSPACES_DIR, ws.id);
  const rel = makeRel(wsDir);
  const errors = [];
  const warnings = [];
  const err = (m) => errors.push(m);
  const warn = (m) => warnings.push(m);
  const ctx = {
    ids: new Set(),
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

  const pointsDir = path.join(wsDir, "bank", "points");
  if (!fs.existsSync(pointsDir)) err(`缺少目录：bank/points/（请创建并写入题目文件）`);
  const files = fs.existsSync(pointsDir)
    ? fs.readdirSync(pointsDir).filter((f) => f.toLowerCase().endsWith(".json")).sort()
    : [];
  const expectedById = new Map(ws.points.map((p) => [p.id, p]));
  const seen = new Map();

  for (const file of files) {
    const filePath = path.join(pointsDir, file);
    let pointId = file.replace(/\.json$/i, "");
    let expected = expectedById.get(pointId);
    if (!expected) {
      try {
        const raw = readJson(filePath);
        if (raw && typeof raw.pointId === "string") pointId = raw.pointId;
      } catch { /* handled below */ }
      expected = expectedById.get(pointId);
    }
    if (!expected) { err(`bank/points/${file}: 不是本工作区（${ws.id}）的知识点文件（pointId=${pointId}）`); continue; }
    if (seen.has(expected.id)) { err(`bank/points/${file}: 知识点 ${expected.id} 出现多个文件`); continue; }
    seen.set(expected.id, file);
    let obj;
    try {
      obj = readJson(filePath);
    } catch (e) {
      err(`bank/points/${file}: JSON 解析失败：${e.message}`);
      continue;
    }
    const where = `bank/points/${file}`;
    if (!obj || typeof obj !== "object" || Array.isArray(obj)) { err(`${where}: 顶层必须是 JSON 对象`); continue; }
    if (obj.schemaVersion !== 1) err(`${where}: schemaVersion 必须为 1`);
    if (obj.bankVersion !== BANK_VERSION) err(`${where}: bankVersion 必须为 "${BANK_VERSION}"`);
    if (obj.stageId !== "university") err(`${where}: stageId 必须为 university（实际 ${String(obj.stageId)}）`);
    if (obj.clusterId !== ws.id) err(`${where}: clusterId 必须为 ${ws.id}（实际 ${String(obj.clusterId)}）`);
    if (obj.clusterTitle !== ws.title) err(`${where}: clusterTitle 必须为 ${ws.title}（实际 ${JSON.stringify(obj.clusterTitle)}）`);
    if (obj.pointId !== expected.id) err(`${where}: pointId 必须为 ${expected.id}（实际 ${String(obj.pointId)}）`);
    if (path.basename(filePath) !== `${expected.id}.json`) err(`${where}: 文件名必须为 ${expected.id}.json`);
    if (obj.topic !== expected.title) err(`${where}: topic 必须与知识点标题一致（${expected.title}），实际 ${JSON.stringify(obj.topic)}`);
    if (!nonEmpty(obj.generatedAt)) err(`${where}: generatedAt 必须为非空字符串（建议 YYYY-MM-DD）`);
    const questions = obj.questions;
    if (!Array.isArray(questions)) { err(`${where}: questions 必须是数组`); continue; }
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
      validateQuestion(q, qWhere, expected, ws, localCtx, err, warn);
      if (q && typeof q.id === "string" && q.id.startsWith(`qb-v1-${expected.id}-`)) {
        const suffix = q.id.slice(`qb-v1-${expected.id}-`.length);
        if (seenSuffixes.has(suffix)) err(`${qWhere}: id 后缀重复：${suffix}`);
        else seenSuffixes.set(suffix, q);
      }
    });
    for (const b of BASELINE) {
      const q = seenSuffixes.get(b.suffix);
      if (!q) { err(`${where}: 缺少基线题 -${b.suffix}（应为 ${b.kind}/${b.difficulty}）`); continue; }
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
    ctx.perPoint.push({ pointId: expected.id, title: expected.title, count: questions.length, perKind, perDiff });
    ctx.objects.set(expected.id, obj);
  }

  for (const p of ws.points) if (!seen.has(p.id)) err(`缺少知识点文件：bank/points/${p.id}.json`);

  // 验证记录检查
  if (args.requireVerification) {
    for (const p of ws.points) {
      const vf = path.join(wsDir, "reports", "verification", `${p.id}.md`);
      if (!fs.existsSync(vf)) { err(`缺少独立验证记录：reports/verification/${p.id}.md`); continue; }
      const text = fs.readFileSync(vf, "utf8");
      if (!/verified/i.test(text)) err(`验证记录缺少 verified 结论：reports/verification/${p.id}.md`);
      if (!/结论[：:]/.test(text)) warn(`验证记录建议包含“结论：”字段：reports/verification/${p.id}.md`);
    }
  }

  // 单选 / 多选分布
  const singleTotal = Object.values(ctx.singleAnswers).reduce((a, b) => a + b, 0);
  if (singleTotal > 0) {
    for (const id of OPTION_IDS) {
      const n = ctx.singleAnswers[id] || 0;
      if (n === 0) warn(`${ws.id}: 单选答案未出现 ${id}（建议 A–D 均衡，当前 ${OPTION_IDS.map((x) => `${x} ${ctx.singleAnswers[x] || 0}`).join(" / ")}）`);
      if (n / singleTotal > 0.5) warn(`${ws.id}: 单选答案分布偏向 ${id}：${n}/${singleTotal}（建议打散 A–D）`);
    }
  }
  const multiTotal = Object.values(ctx.multiCombos).reduce((a, b) => a + b, 0);
  if (multiTotal >= 4) {
    for (const [combo, n] of Object.entries(ctx.multiCombos)) {
      if (n / multiTotal > 0.5) warn(`${ws.id}: 多选答案组合 ${combo} 使用过多（${n}/${multiTotal}），建议打散组合`);
    }
    for (const id of OPTION_IDS) {
      if ((ctx.multiOptionCounts[id] || 0) / multiTotal > 0.8) warn(`${ws.id}: 多选中选项 ${id} 为正确项的比例偏高（${ctx.multiOptionCounts[id]}/${multiTotal}）`);
    }
  }

  return {
    ws,
    wsDir,
    rel,
    errors,
    warnings,
    ctx,
    files,
    seen,
    reportText: null,
    summary: {
      covered: ws.points.filter((p) => seen.has(p.id)).length,
      totalPoints: ws.points.length,
      totalQuestions: ctx.perPoint.reduce((s, p) => s + p.count, 0),
    },
  };
}

function buildReport(r) {
  const { ws, ctx } = r;
  const totalQuestions = r.summary.totalQuestions;
  const kc = { single: 0, multi: 0, short: 0, ...ctx.kindCount };
  const dc = { basic: 0, standard: 0, challenge: 0, ...ctx.diffCount };
  const result = r.errors.length === 0 ? "PASS（0 error）" : `FAIL（${r.errors.length} error）`;
  const dist = OPTION_IDS.map((id) => `${id} ${ctx.singleAnswers[id] || 0}`).join(" / ");
  const combos = Object.entries(ctx.multiCombos).map(([k, v]) => `${k}×${v}`).join("、") || "—";
  const lines = [];
  lines.push(`# 校验报告 · 大学考研方向 / ${ws.title}（${ws.id}）`);
  lines.push("");
  lines.push(`- 生成时间：${new Date().toISOString()}`);
  lines.push(`- 扩展包：\`university/kaoyan/\`（考研方向专业工作区；不在种子内容 v3 的 128 点内；不改 \`_shared/\` 与 6 个 v1 大学工作区）`);
  lines.push(`- 工作区：\`${ws.id}\`（${ws.type}；对应考研科目/代码：${ws.examCodes.join("；")}）`);
  lines.push(`- 结果：**${result}**，warning ${r.warnings.length}`);
  lines.push(`- 知识点覆盖：${r.summary.covered}/${r.summary.totalPoints}`);
  lines.push(`- 题目总数：${totalQuestions}（single ${kc.single} / multi ${kc.multi} / short ${kc.short}；basic ${dc.basic} / standard ${dc.standard} / challenge ${dc.challenge}）`);
  lines.push(`- 单选答案字母分布：${dist}`);
  lines.push(`- 多选答案组合：${combos}`);
  lines.push("");
  if (r.errors.length) {
    lines.push(`## 错误（${r.errors.length}）`, "");
    for (const e of r.errors) lines.push(`- ${e}`);
    lines.push("");
  }
  if (r.warnings.length) {
    lines.push(`## 警告（${r.warnings.length}）`, "");
    for (const w of r.warnings) lines.push(`- ${w}`);
    lines.push("");
  } else {
    lines.push("## 警告", "", "无。", "");
  }
  lines.push("## 按知识点", "");
  lines.push("| pointId | 知识点 | 题数 | single | multi | short | basic | standard | challenge |");
  lines.push("|---|---|---:|---:|---:|---:|---:|---:|---:|");
  for (const p of ws.points) {
    const row = ctx.perPoint.find((x) => x.pointId === p.id);
    if (row) {
      lines.push(`| \`${p.id}\` | ${p.title.replaceAll("|", "\\|")} | ${row.count} | ${row.perKind.single} | ${row.perKind.multi} | ${row.perKind.short} | ${row.perDiff.basic} | ${row.perDiff.standard} | ${row.perDiff.challenge} |`);
    } else {
      lines.push(`| \`${p.id}\` | ${p.title.replaceAll("|", "\\|")} | 0 | 0 | 0 | 0 | 0 | 0 | 0 |`);
    }
  }
  lines.push("");
  lines.push("## 说明", "");
  lines.push("- 本扩展包以考研公共课与主流专业课科目结构为参考，由 `kaoyan/taxonomy.json` 与 `workspaces/<id>/points/*.md` 固定范围；题目均为原创，不复制考研真题或任何外部题库原题。");
  lines.push("- 本报告只覆盖结构/规则校验；答案正确性、干扰项是否成立、解析一致性、知识范围与考研难度须由独立验证者复核（见 `reports/verification/*.md`）。");
  lines.push("- v1 种子题库仍以 `_shared/tools/validate-bank.mjs` 为准；本脚本不修改 6 个 v1 大学工作区。");
  lines.push("");
  return lines.join("\n");
}

function buildClusterObject(r) {
  const { ws, ctx } = r;
  return {
    schemaVersion: 1,
    bankVersion: BANK_VERSION,
    stageId: "university",
    clusterId: ws.id,
    clusterTitle: ws.title,
    type: ws.type,
    examCodes: ws.examCodes,
    generatedAt: new Date().toISOString().slice(0, 10),
    points: ws.points.map((p) => ctx.objects.get(p.id)).filter(Boolean),
  };
}

const results = selectedWorkspaces.map((ws) => validateWorkspace(ws));
const allErrors = results.flatMap((r) => r.errors.map((e) => `${r.ws.id}: ${e}`));
const allWarnings = results.flatMap((r) => r.warnings.map((w) => `${r.ws.id}: ${w}`));

for (const r of results) {
  r.reportText = buildReport(r);
  console.log(`\n===== ${r.ws.id}：${r.errors.length === 0 ? "PASS（0 error）" : `FAIL（${r.errors.length} error）`}，warning ${r.warnings.length}；知识点 ${r.summary.covered}/${r.summary.totalPoints}；题目 ${r.summary.totalQuestions} =====`);
  if (r.errors.length) for (const e of r.errors.slice(0, 30)) console.log(`  - ${e}`);
  if (r.warnings.length) for (const w of r.warnings.slice(0, 10)) console.log(`  ! ${w}`);
}

if (args.writeReport) {
  for (const r of results) {
    const reportPath = path.join(r.wsDir, "reports", "VALIDATION.md");
    fs.mkdirSync(path.dirname(reportPath), { recursive: true });
    fs.writeFileSync(reportPath, r.reportText, "utf8");
    console.log(`已写入：${r.rel(reportPath)}`);
  }
}

if (args.writeCluster) {
  for (const r of results) {
    if (r.errors.length) continue;
    const clusterPath = path.join(r.wsDir, "bank", `${r.ws.id}.json`);
    fs.mkdirSync(path.dirname(clusterPath), { recursive: true });
    fs.writeFileSync(clusterPath, JSON.stringify(buildClusterObject(r), null, 2) + "\n", "utf8");
    console.log(`已写入：${r.rel(clusterPath)}`);
  }
}

if (isFullRun) {
  const totalQuestions = results.reduce((s, r) => s + r.summary.totalQuestions, 0);
  const totalPoints = results.reduce((s, r) => s + r.summary.totalPoints, 0);
  const coveredPoints = results.reduce((s, r) => s + r.summary.covered, 0);
  const kindCount = { single: 0, multi: 0, short: 0 };
  const diffCount = { basic: 0, standard: 0, challenge: 0 };
  const singleAnswers = { A: 0, B: 0, C: 0, D: 0 };
  for (const r of results) {
    for (const [k, v] of Object.entries(r.ctx.kindCount)) kindCount[k] = (kindCount[k] || 0) + v;
    for (const [k, v] of Object.entries(r.ctx.diffCount)) diffCount[k] = (diffCount[k] || 0) + v;
    for (const [k, v] of Object.entries(r.ctx.singleAnswers)) singleAnswers[k] = (singleAnswers[k] || 0) + v;
  }
  const gLines = [];
  gLines.push("# 校验报告 · 大学考研方向扩展题库（university/kaoyan）");
  gLines.push("");
  gLines.push(`- 生成时间：${new Date().toISOString()}`);
  gLines.push("- 扩展包：`university/kaoyan/`（考研方向专业工作区；不改 `_shared/` 与 6 个 v1 大学工作区）");
  gLines.push(`- 结果：**${allErrors.length === 0 ? "PASS（0 error）" : `FAIL（${allErrors.length} error）`}**，warning ${allWarnings.length}`);
  gLines.push(`- 专业工作区覆盖：${results.filter((r) => r.errors.length === 0).length}/${results.length}；知识点覆盖：${coveredPoints}/${totalPoints}`);
  gLines.push(`- 题目总数：${totalQuestions}（single ${kindCount.single} / multi ${kindCount.multi} / short ${kindCount.short}；basic ${diffCount.basic} / standard ${diffCount.standard} / challenge ${diffCount.challenge}）`);
  gLines.push(`- 全量单选答案分布：${OPTION_IDS.map((id) => `${id} ${singleAnswers[id] || 0}`).join(" / ")}`);
  gLines.push("");
  if (allErrors.length) {
    gLines.push(`## 错误（${allErrors.length}）`, "");
    for (const e of allErrors) gLines.push(`- ${e}`);
    gLines.push("");
  }
  if (allWarnings.length) {
    gLines.push(`## 警告（${allWarnings.length}）`, "");
    for (const w of allWarnings) gLines.push(`- ${w}`);
    gLines.push("");
  } else {
    gLines.push("## 警告", "", "无。", "");
  }
  gLines.push("## 按专业工作区", "");
  gLines.push("| clusterId | 专业工作区 | 类型 | 知识点 | 题数 | single | multi | short | 单选答案分布 | 多选组合 |");
  gLines.push("|---|---|---|---:|---:|---:|---:|---:|---|---|");
  for (const r of results) {
    const c = r.ctx;
    const dist = OPTION_IDS.map((id) => `${id} ${c.singleAnswers[id] || 0}`).join(" / ");
    const combos = Object.entries(c.multiCombos).map(([k, v]) => `${k}×${v}`).join("、") || "—";
    const kinds = { single: 0, multi: 0, short: 0, ...c.kindCount };
    gLines.push(`| \`${r.ws.id}\` | ${r.ws.title} | ${r.ws.type} | ${r.summary.covered}/${r.summary.totalPoints} | ${r.summary.totalQuestions} | ${kinds.single} | ${kinds.multi} | ${kinds.short} | ${dist} | ${combos} |`);
  }
  gLines.push("");
  gLines.push("## 说明", "");
  gLines.push("- 本报告只覆盖结构/规则校验；答案正确性、干扰项、解析一致性、知识范围与难度须由独立验证者复核。");
  gLines.push("- 详细逐点结果见各工作区 `reports/VALIDATION.md`；独立验证记录见各工作区 `reports/verification/*.md`。");
  gLines.push("");
  const gReport = gLines.join("\n");
  if (args.writeReport) {
    const gp = path.join(KAOYAN_DIR, "reports", "VALIDATION.md");
    fs.mkdirSync(path.dirname(gp), { recursive: true });
    fs.writeFileSync(gp, gReport, "utf8");
    console.log(`已写入：reports/VALIDATION.md`);
  }
  if (args.writeCluster && allErrors.length === 0) {
    const gp = path.join(KAOYAN_DIR, "bank", "university-kaoyan.json");
    const allObj = {
      schemaVersion: 1,
      bankVersion: BANK_VERSION,
      stageId: "university",
      title: "理阶考研方向扩展题库",
      taxonomyVersion: taxonomy.version,
      generatedAt: new Date().toISOString().slice(0, 10),
      workspaces: results.map((r) => ({
        clusterId: r.ws.id,
        clusterTitle: r.ws.title,
        type: r.ws.type,
        examCodes: r.ws.examCodes,
        points: r.ws.points.map((p) => r.ctx.objects.get(p.id)).filter(Boolean),
      })),
    };
    fs.mkdirSync(path.dirname(gp), { recursive: true });
    fs.writeFileSync(gp, JSON.stringify(allObj, null, 2) + "\n", "utf8");
    console.log(`已写入：bank/university-kaoyan.json`);
  }
  if (allErrors.length) process.exitCode = 1;
} else {
  if (results.some((r) => r.errors.length)) process.exitCode = 1;
}

console.log(`\n总计：${results.length} 个工作区，知识点 ${results.reduce((s, r) => s + r.summary.covered, 0)}/${results.reduce((s, r) => s + r.summary.totalPoints, 0)}，题目 ${results.reduce((s, r) => s + r.summary.totalQuestions, 0)}，error ${allErrors.length}，warning ${allWarnings.length}`);
