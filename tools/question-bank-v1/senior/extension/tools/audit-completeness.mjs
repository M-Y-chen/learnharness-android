#!/usr/bin/env node
/**
 * 理阶高中高考全科扩展题库（gext-1.0）· 最终完整性审计（只读）。
 *
 * 在 validate-extension.mjs / audit-targets.mjs / audit-verification.mjs 之外，
 * 复核整包交付物与 v1 的交叉一致性：
 *   - 162 点 / 810 题的精确结构、ID/prompt 全局唯一、与 v1 题干/QID 不重复；
 *   - 元数据字段与 v1Links、逐点题库、分类汇总、全量汇总、taxonomy.json 相互一致；
 *   - 范围卡、验证记录、TAXONOMY 链接与验证结论；
 *   - 统计题型、难度、level、recommended、答案分布。
 *
 * 用法：node extension/tools/audit-completeness.mjs
 * 只读；任何检查失败时退出码为 1。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const EXT = path.resolve(HERE, "..");
const ROOT = path.resolve(EXT, "..");
const DATE = "2027-01-01";
const problems = [];
const warnings = [];
const fail = (m) => problems.push(m);
const warn = (m) => warnings.push(m);
const readJson = (f) => JSON.parse(fs.readFileSync(f, "utf8").replace(/^\uFEFF/, ""));
const nonEmpty = (v) => typeof v === "string" && v.trim().length > 0;
const norm = (s) => String(s).trim().replace(/\s+/g, " ").toLowerCase();
const listMd = (dir) => fs.existsSync(dir) ? fs.readdirSync(dir).filter((f) => f.endsWith(".md")) : [];

// ---------- 基准：计划与 v1 真实目录 ----------
const plan = readJson(path.join(EXT, "taxonomy-plan.json"));
const planPoints = plan.categories.flatMap((c) => c.points.map((p) => ({ ...p, categoryId: c.id, categoryTitle: c.title })));
const planIds = planPoints.map((p) => p.id);
if (plan.categories.length !== 9) fail(`计划分类数应为 9，实际 ${plan.categories.length}`);
if (planPoints.length !== 162) fail(`计划知识点数应为 162，实际 ${planPoints.length}`);
if (new Set(planIds).size !== planIds.length) fail("taxonomy-plan.json 中存在重复 pointId");

const v1Ids = new Set();
const v1Prompts = new Map();
const v1Qids = new Set();
for (const d of fs.readdirSync(ROOT).filter((x) => x.startsWith("senior-") && fs.statSync(path.join(ROOT, x)).isDirectory())) {
  const dir = path.join(ROOT, d, "bank", "points");
  if (!fs.existsSync(dir)) continue;
  for (const f of fs.readdirSync(dir).filter((x) => x.endsWith(".json"))) {
    const obj = readJson(path.join(dir, f));
    v1Ids.add(f.replace(/\.json$/, ""));
    for (const q of obj.questions || []) {
      if (q.id) v1Qids.add(q.id);
      if (nonEmpty(q.prompt)) v1Prompts.set(norm(q.prompt), q.id);
    }
  }
}
if (v1Ids.size !== 36) fail(`v1 真实知识点应能读取到 36 个，实际 ${v1Ids.size}`);

// ---------- 统计容器 ----------
const stats = {
  points: 0, questions: 0,
  kind: { single: 0, multi: 0, short: 0 },
  difficulty: { basic: 0, standard: 0, challenge: 0 },
  kind05: { single: 0, short: 0 },
  singleAnswer: { A: 0, B: 0, C: 0, D: 0 },
  multiCombos: {},
  level: { basic: 0, advanced: 0 },
  recommended: 0,
  v1LinkedPoints: 0, v1Links: 0,
  categories: [],
};
const extQids = new Map();
const extPrompts = new Map();
const expectedMetaFields = ["id", "categoryId", "module", "title", "level", "recommended", "aliases", "summary", "v1Links", "scope", "keyPoints", "examFocus", "avoid"];

// ---------- 逐点核对 ----------
for (const cat of plan.categories) {
  const cs = { id: cat.id, title: cat.title, points: 0, questions: 0, single: 0, multi: 0, short: 0, recommended: 0, basic: 0, advanced: 0 };
  stats.categories.push(cs);
  for (const p of cat.points) {
    stats.points++;
    cs.points++;
    const metaFile = path.join(EXT, "taxonomy", "points", `${p.id}.json`);
    const bankFile = path.join(EXT, "bank", "points", `${p.id}.json`);
    if (!fs.existsSync(metaFile)) { fail(`${p.id}: 缺少元数据`); continue; }
    if (!fs.existsSync(bankFile)) { fail(`${p.id}: 缺少逐点题库`); continue; }
    let m, b;
    try { m = readJson(metaFile); } catch (e) { fail(`${p.id}: 元数据 JSON 无法解析 ${e.message}`); continue; }
    try { b = readJson(bankFile); } catch (e) { fail(`${p.id}: 题库 JSON 无法解析 ${e.message}`); continue; }

    for (const k of expectedMetaFields) if (!(k in m)) fail(`${p.id}: 元数据缺少字段 ${k}`);
    if (m.id !== p.id) fail(`${p.id}: 元数据 id 不符`);
    if (m.categoryId !== cat.id) fail(`${p.id}: 元数据 categoryId 不符`);
    if (m.module !== p.module) fail(`${p.id}: 元数据 module 与计划不符`);
    if (m.title !== p.title) fail(`${p.id}: 元数据 title 与计划不符`);
    if (!["basic", "advanced"].includes(m.level)) fail(`${p.id}: level 非法`);
    if (typeof m.recommended !== "boolean") fail(`${p.id}: recommended 非布尔`);
    if (!Array.isArray(m.aliases) || m.aliases.length < 2 || m.aliases.length > 6) fail(`${p.id}: aliases 数量不在 2–6`);
    if (!Array.isArray(m.keyPoints) || m.keyPoints.length < 4 || m.keyPoints.length > 6) fail(`${p.id}: keyPoints 数量不在 4–6`);
    if (!Array.isArray(m.v1Links)) fail(`${p.id}: v1Links 非数组`);
    else {
      stats.v1Links += m.v1Links.length;
      if (m.v1Links.length) stats.v1LinkedPoints++;
      for (const link of m.v1Links) if (!v1Ids.has(link)) fail(`${p.id}: v1Links 指向不存在 v1 知识点 ${link}`);
    }
    for (const k of ["summary", "scope", "examFocus", "avoid"]) if (!nonEmpty(m[k])) fail(`${p.id}: 元数据 ${k} 为空`);
    stats.level[m.level] = (stats.level[m.level] || 0) + 1;
    cs[m.level] = (cs[m.level] || 0) + 1;
    if (m.recommended === true) { stats.recommended++; cs.recommended++; }

    if (b.bankVersion !== "v1-ext") fail(`${p.id}: bankVersion 应为 v1-ext`);
    if (b.stageId !== "senior") fail(`${p.id}: stageId 应为 senior`);
    if (b.categoryId !== cat.id) fail(`${p.id}: 题库 categoryId 不符`);
    if (b.categoryTitle !== cat.title) fail(`${p.id}: 题库 categoryTitle 不符`);
    if (b.pointId !== p.id) fail(`${p.id}: 题库 pointId 不符`);
    if (b.topic !== p.title) fail(`${p.id}: 题库 topic 不符`);
    if (b.generatedAt !== DATE) fail(`${p.id}: 题库 generatedAt 应为 ${DATE}`);
    const qs = Array.isArray(b.questions) ? b.questions : [];
    if (qs.length !== 5) { fail(`${p.id}: 题数应为 5，实际 ${qs.length}`); continue; }
    const suffixes = qs.map((q) => String(q.id || "").replace(`qb-v1-${p.id}-`, ""));
    if (new Set(suffixes).size !== 5 || [1, 2, 3, 4, 5].some((n) => !suffixes.includes(`0${n}`))) {
      fail(`${p.id}: 题目后缀应恰为 01–05，实际 ${suffixes.join(",")}`);
    }
    const base = {
      "01": ["single", "basic"], "02": ["single", "standard"], "03": ["short", "standard"], "04": ["multi", "standard"],
    };
    qs.forEach((q, i) => {
      const suffix = suffixes[i];
      const expectedId = `qb-v1-${p.id}-${suffix}`;
      if (q.id !== expectedId) fail(`${expectedId}: id 或顺序异常（实际 ${q.id}）`);
      if (base[suffix]) {
        if (q.kind !== base[suffix][0] || q.difficulty !== base[suffix][1]) fail(`${expectedId}: 题型/难度不符`);
      }
      if (suffix === "05") {
        if (q.difficulty !== "challenge") fail(`${expectedId}: 05 难度应为 challenge`);
        if (!["single", "short"].includes(q.kind)) fail(`${expectedId}: 05 题型应为 single/short`);
        else stats.kind05[q.kind]++;
      }
      if (!nonEmpty(q.prompt)) fail(`${expectedId}: 题干为空`);
      if (q.source !== "原创") fail(`${expectedId}: source 应为原创`);
      if (!Array.isArray(q.tags) || q.tags.length === 0 || q.tags.some((t) => !nonEmpty(t))) fail(`${expectedId}: tags 非法`);
      const options = Array.isArray(q.options) ? q.options : [];
      const answer = Array.isArray(q.answer) ? q.answer : [];
      if (q.kind === "short") {
        if (options.length !== 0 || answer.length !== 0) fail(`${expectedId}: 简答题 options/answer 应为空`);
        if (typeof q.reference !== "string" || !/^参考答案[：:]/.test(q.reference.trim()) || !/评分要点[：:]/.test(q.reference)) {
          fail(`${expectedId}: 简答题 reference 缺“参考答案：/评分要点：”`);
        }
      } else {
        if (options.length !== 4 || options.map((o) => o.id).join("") !== "ABCD") fail(`${expectedId}: 选项须为 A–D 四项`);
        if (q.reference !== "") fail(`${expectedId}: 选择题 reference 应为空字符串`);
        if (q.kind === "single" && (answer.length !== 1 || !["A", "B", "C", "D"].includes(answer[0]))) fail(`${expectedId}: 单选答案非法`);
        if (q.kind === "multi" && (answer.length < 2 || answer.length > 3 || new Set(answer).size !== answer.length || answer.some((a) => !["A", "B", "C", "D"].includes(a)))) {
          fail(`${expectedId}: 多选答案非法`);
        }
      }
      for (const text of [q.prompt, ...options.map((o) => o.text || "")]) {
        if (/正确答案[：:]|参考答案[：:]|评分要点[：:]/.test(text)) fail(`${expectedId}: 题干或选项疑似泄漏答案/解析`);
      }
      if (typeof q.explanation !== "string" || !q.explanation.trim()) fail(`${expectedId}: 缺少解析`);
      if (q.kind === "single" || q.kind === "multi") {
        const mAns = q.explanation.match(/^正确答案[：:]([A-D]+)[。.]/);
        const expected = q.kind === "single" ? answer[0] : [...answer].sort().join("");
        if (!mAns || mAns[1] !== expected) fail(`${expectedId}: 解析开头答案与 answer 不一致`);
      }
      if (extQids.has(q.id)) fail(`${expectedId}: 扩展包内 QID 重复（另见 ${extQids.get(q.id)}）`);
      extQids.set(q.id, p.id);
      if (v1Qids.has(q.id)) fail(`${expectedId}: 与 v1 QID 重复`);
      const nPrompt = norm(q.prompt);
      if (extPrompts.has(nPrompt)) fail(`${expectedId}: 题干与 ${extPrompts.get(nPrompt)} 重复`);
      extPrompts.set(nPrompt, q.id);
      if (v1Prompts.has(nPrompt)) fail(`${expectedId}: 题干与 v1 ${v1Prompts.get(nPrompt)} 重复`);
    });

    stats.questions += qs.length;
    cs.questions += qs.length;
    for (const q of qs) {
      stats.kind[q.kind]++;
      stats.difficulty[q.difficulty]++;
      cs[q.kind]++;
      if (q.kind === "single") stats.singleAnswer[q.answer[0]]++;
      if (q.kind === "multi") {
        const key = [...q.answer].sort().join("");
        stats.multiCombos[key] = (stats.multiCombos[key] || 0) + 1;
      }
    }
  }
}

// ---------- 交付文件与汇总一致性 ----------
const expectedIds = new Set(planIds);
for (const [dir, label] of [
  ["taxonomy/points", "taxonomy/points/*.json"], ["bank/points", "bank/points/*.json"],
]) {
  const files = fs.readdirSync(path.join(EXT, dir)).filter((f) => f.endsWith(".json")).map((f) => f.replace(/\.json$/, ""));
  if (files.length !== planIds.length) fail(`${label} 文件数 ${files.length} ≠ ${planIds.length}`);
  for (const f of files) if (!expectedIds.has(f)) fail(`${label} 存在未知文件 ${f}`);
}
for (const f of listMd(path.join(EXT, "points"))) {
  if (!expectedIds.has(f.replace(/\.md$/, ""))) fail(`points/*.md 存在未知文件 ${f}`);
}
if (listMd(path.join(EXT, "points")).length !== planIds.length) fail(`points/*.md 数量应为 ${planIds.length}`);
const vfiles = listMd(path.join(EXT, "reports", "verification"));
if (vfiles.length !== planIds.length) fail(`verification 报告数 ${vfiles.length} ≠ ${planIds.length}`);
for (const f of vfiles) if (!expectedIds.has(f.replace(/\.md$/, ""))) fail(`verification 存在未知报告 ${f}`);

for (const p of planPoints) {
  const rp = path.join(EXT, "reports", "verification", `${p.id}.md`);
  if (!fs.existsSync(rp)) { fail(`${p.id}: 缺少验证报告`); continue; }
  const text = fs.readFileSync(rp, "utf8");
  const m = text.match(/^- 结论：(.+)$/m);
  if (!m || !/通过/.test(m[1]) || /未通过|待修复|有修改后通过/.test(m[1])) fail(`${p.id}: 验证结论非通过`);
  if ((text.match(/verified/gi) || []).length < 5) fail(`${p.id}: 验证报告 verified 标记不足 5`);
  for (let n = 1; n <= 5; n++) if (!text.includes(`qb-v1-${p.id}-0${n}`)) fail(`${p.id}: 验证报告缺少 QID 0${n}`);
  for (const k of ["验证者", "日期", "结论", "独立求解", "对照", "修复", "复核"]) if (!text.includes(k)) fail(`${p.id}: 验证报告缺少“${k}”`);
}

// taxonomy.json
const taxFile = path.join(EXT, "taxonomy.json");
if (!fs.existsSync(taxFile)) fail("缺少 taxonomy.json");
else {
  const tax = readJson(taxFile);
  if (!Array.isArray(tax.categories) || tax.categories.length !== 9) fail("taxonomy.json 分类数不为 9");
  let n = 0;
  for (const c of tax.categories || []) {
    const pc = plan.categories.find((x) => x.id === c.id);
    if (!pc) { fail(`taxonomy.json 未知分类 ${c.id}`); continue; }
    if (!Array.isArray(c.points) || c.points.length !== pc.points.length) fail(`taxonomy.json ${c.id} 点位数不符`);
    for (const p of c.points || []) {
      n++;
      if (!expectedIds.has(p.id)) fail(`taxonomy.json 含未知点 ${p.id}`);
      const meta = readJson(path.join(EXT, "taxonomy", "points", `${p.id}.json`));
      if (p.title !== meta.title || p.module !== meta.module) fail(`taxonomy.json ${p.id} 标题/模块与元数据不符`);
    }
  }
  if (n !== 162) fail(`taxonomy.json 知识点数 ${n} ≠ 162`);
}

// 分类汇总与全量汇总
const clusterQids = new Map();
for (const cat of plan.categories) {
  const f = path.join(EXT, "bank", `${cat.id}.json`);
  if (!fs.existsSync(f)) { fail(`缺少分类汇总 bank/${cat.id}.json`); continue; }
  const c = readJson(f);
  if (c.bankVersion !== "v1-ext" || c.categoryId !== cat.id) fail(`bank/${cat.id}.json 元信息不符`);
  if (!Array.isArray(c.points) || c.points.length !== cat.points.length) fail(`bank/${cat.id}.json 点位数不符`);
  for (const cp of c.points || []) {
    const point = planPoints.find((x) => x.id === cp.pointId);
    if (!point) { fail(`bank/${cat.id}.json 含未知点 ${cp.pointId}`); continue; }
    if (cp.questions?.length !== 5) fail(`bank/${cat.id}.json ${cp.pointId} 题数不为 5`);
    for (const q of cp.questions || []) {
      if (clusterQids.has(q.id)) fail(`分类汇总中 QID 重复 ${q.id}`);
      clusterQids.set(q.id, cp.pointId);
    }
  }
}
const allFile = path.join(EXT, "bank", "senior-extension.json");
if (!fs.existsSync(allFile)) fail("缺少 bank/senior-extension.json");
else {
  const all = readJson(allFile);
  let cn = 0, qn = 0;
  for (const c of all.categories || []) {
    for (const cp of c.points || []) {
      cn++;
      if (cp.questions?.length !== 5) fail(`senior-extension.json ${cp.pointId} 题数不为 5`);
      qn += cp.questions?.length || 0;
    }
  }
  if (cn !== 162) fail(`senior-extension.json 点位数 ${cn} ≠ 162`);
  if (qn !== 810) fail(`senior-extension.json 题目数 ${qn} ≠ 810`);
}
if (clusterQids.size !== 810) fail(`分类汇总去重 QID 数 ${clusterQids.size} ≠ 810`);
for (const id of extQids.keys()) if (!clusterQids.has(id)) fail(`分类汇总缺少 QID ${id}`);

// VALIDATION.md 与 TAXONOMY.md 链接
const valFile = path.join(EXT, "reports", "VALIDATION.md");
if (!fs.existsSync(valFile)) fail("缺少 reports/VALIDATION.md");
else {
  const v = fs.readFileSync(valFile, "utf8");
  if (!/PASS（0 error）/.test(v)) fail("VALIDATION.md 非 PASS（0 error）");
  if (!/warning 0/.test(v)) fail("VALIDATION.md 存在警告");
  if (!/题目总数：810/.test(v) || !/知识点覆盖：162\/162/.test(v)) fail("VALIDATION.md 未记录 810 题 / 162 点");
}
const taxMd = path.join(ROOT, "TAXONOMY.md");
if (!fs.existsSync(taxMd)) fail("缺少 senior/TAXONOMY.md");
else {
  const txt = fs.readFileSync(taxMd, "utf8");
  const links = [...txt.matchAll(/\]\((extension\/points\/[^)]+\.md)\)/g)].map((m) => m[1]);
  if (links.length !== 162) fail(`TAXONOMY.md 范围卡链接 ${links.length} ≠ 162`);
  if (new Set(links).size !== 162) fail("TAXONOMY.md 范围卡链接有重复");
  for (const link of links) if (!fs.existsSync(path.join(ROOT, link))) fail(`TAXONOMY.md 链接目标不存在 ${link}`);
}

// 说明文档（非阻断；交付前应全部存在）
for (const f of ["README.md", "AUTHORING-GUIDE.md", "reports/SUMMARY.md", "reports/WORKLOG.md"]) {
  if (!fs.existsSync(path.join(EXT, f))) warn(`说明/交接文档尚未存在：extension/${f}`);
}

// ---------- 输出 ----------
console.log("=== gext-1.0 最终完整性审计 ===");
console.log(`计划：${plan.categories.length} 类 / ${planPoints.length} 点；实际：${stats.points} 点 / ${stats.questions} 题`);
console.log(`题型：single ${stats.kind.single} / multi ${stats.kind.multi} / short ${stats.kind.short}；05：single ${stats.kind05.single} / short ${stats.kind05.short}`);
console.log(`难度：basic ${stats.difficulty.basic} / standard ${stats.difficulty.standard} / challenge ${stats.difficulty.challenge}`);
console.log(`元数据：level basic ${stats.level.basic} / advanced ${stats.level.advanced}；recommended ${stats.recommended}/${stats.points}（${(stats.recommended / stats.points * 100).toFixed(1)}%）；v1Links ${stats.v1Links} 条，涉及 ${stats.v1LinkedPoints} 点`);
console.log(`单选答案分布：A ${stats.singleAnswer.A} / B ${stats.singleAnswer.B} / C ${stats.singleAnswer.C} / D ${stats.singleAnswer.D}`);
console.log(`多选组合（${Object.values(stats.multiCombos).reduce((a, b) => a + b, 0)} 题）：${Object.entries(stats.multiCombos).map(([k, v]) => `${k}×${v}`).join("、")}`);
for (const c of stats.categories) {
  console.log(`- ${c.id}（${c.title}）：${c.points} 点 / ${c.questions} 题；single ${c.single} / multi ${c.multi} / short ${c.short}；recommended ${c.recommended}/${c.points}；basic ${c.basic} / advanced ${c.advanced}`);
}
console.log(`全局唯一：QID ${extQids.size} 个、题干 ${extPrompts.size} 条；与 v1 比对：QID ${v1Qids.size} 个、题干 ${v1Prompts.size} 条，无重复`);
console.log(`交付物：taxonomy.json、points/*.md ${listMd(path.join(EXT, "points")).length} 份、分类汇总 9 份、全量汇总 1 份、验证报告 ${vfiles.length} 份、TAXONOMY.md`);
if (warnings.length) {
  console.log(`\n警告（${warnings.length}）：`);
  for (const w of warnings) console.log("- " + w);
}
if (problems.length) {
  console.log(`\n发现 ${problems.length} 个问题：`);
  for (const p of problems) console.log("- " + p);
  process.exitCode = 1;
} else {
  console.log("\n最终完整性审计：全部通过（0 error）。");
}
