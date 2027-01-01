#!/usr/bin/env node
/**
 * 扩展题库答案位置/组合与内容规范补充审计（只读）。
 * 目标模式（每类 6 点，按 taxonomy 顺序）：
 *   P1 01 A / 02 B / 04 AB
 *   P2 01 C / 02 D / 04 ACD
 *   P3 01 B / 02 A / 04 BC
 *   P4 01 D / 02 C / 04 BCD
 *   P5 01 A / 02 D / 04 AD
 *   P6 01 C / 02 B / 04 CD
 * 用法：node extension/tools/audit-extension-targets.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const EXT = path.resolve(HERE, "..");
const taxonomy = JSON.parse(fs.readFileSync(path.join(EXT, "taxonomy.json"), "utf8"));
const PATTERN = [
  { a01: "A", a02: "B", multi: "AB" },
  { a01: "C", a02: "D", multi: "ACD" },
  { a01: "B", a02: "A", multi: "BC" },
  { a01: "D", a02: "C", multi: "BCD" },
  { a01: "A", a02: "D", multi: "AD" },
  { a01: "C", a02: "B", multi: "CD" },
];

const problems = [];
const notes = [];
let totalPoints = 0;
let totalQuestions = 0;

for (const cat of taxonomy.categories) {
  let single = 0;
  const letters = { A: 0, B: 0, C: 0, D: 0 };
  const combos = {};
  for (let i = 0; i < cat.points.length; i++) {
    const p = cat.points[i];
    const file = path.join(EXT, "bank", "points", `${p.id}.json`);
    if (!fs.existsSync(file)) { problems.push(`缺少文件：${p.id}.json`); continue; }
    let obj;
    try { obj = JSON.parse(fs.readFileSync(file, "utf8")); }
    catch (e) { problems.push(`${p.id}: JSON 解析失败 ${e.message}`); continue; }
    totalPoints++;
    const qs = Array.isArray(obj.questions) ? obj.questions : [];
    totalQuestions += qs.length;
    const byId = new Map(qs.map((q) => [q.id, q]));
    const q01 = byId.get(`qb-v1-${p.id}-01`);
    const q02 = byId.get(`qb-v1-${p.id}-02`);
    const q03 = byId.get(`qb-v1-${p.id}-03`);
    const q04 = byId.get(`qb-v1-${p.id}-04`);
    for (const [label, q] of [["01", q01], ["02", q02], ["03", q03], ["04", q04]]) {
      if (!q) problems.push(`${p.id}: 缺少 ${label}`);
    }
    const exp = PATTERN[i % PATTERN.length];
    if (q01 && Array.isArray(q01.answer) && q01.answer[0] !== exp.a01) problems.push(`${p.id}: 01 应为 ${exp.a01}，实际 ${q01.answer[0]}`);
    if (q02 && Array.isArray(q02.answer) && q02.answer[0] !== exp.a02) problems.push(`${p.id}: 02 应为 ${exp.a02}，实际 ${q02.answer[0]}`);
    if (q04 && Array.isArray(q04.answer)) {
      const actual = [...q04.answer].sort().join("");
      if (actual !== exp.multi) notes.push(`${p.id}: 04 多选组合为 ${actual}（计划 ${exp.multi}）`);
      combos[actual] = (combos[actual] || 0) + 1;
    }
    for (const q of qs) {
      if (q.kind === "single") {
        single++;
        if (Array.isArray(q.answer)) letters[q.answer[0]] = (letters[q.answer[0]] || 0) + 1;
      }
      if (q.kind === "multi" && !/多选|多项|不止一项/.test(q.prompt || "")) problems.push(`${q.id}: 多选题干未标注“多选/多项”`);
      const expText = q.explanation || "";
      if ((q.kind === "single" || q.kind === "multi") && !/^正确答案：/.test(expText.trim())) problems.push(`${q.id}: 选择题解析未以“正确答案：”开头`);
      if (q.kind === "short") {
        const ref = (q.reference || "").trim();
        if (!ref.startsWith("参考答案：")) problems.push(`${q.id}: 简答 reference 未以“参考答案：”开头`);
        if (!/评分要点：/.test(ref)) problems.push(`${q.id}: 简答 reference 缺少“评分要点：”`);
      }
      for (const val of [q.prompt, q.explanation, q.reference, q.source, ...(q.options || []).map((o) => o && o.text)]) {
        if (typeof val !== "string") continue;
        if (/https?:\/\/|www\./i.test(val)) problems.push(`${q.id}: 含外部链接`);
        if (/!\[[^\]]*\]\(|<img\b/i.test(val)) problems.push(`${q.id}: 含图片`);
        if (/以上都(对|不对|正确|错误)|以上均(对|不对|正确|错误)|A\s*和\s*B\s*都/.test(val)) problems.push(`${q.id}: 含禁用组合选项表述`);
        if (/这题有误|题目有误|可能有误/.test(val)) problems.push(`${q.id}: 含内部错误表述`);
        if (/````?\s*lh-|lh-question/i.test(val)) problems.push(`${q.id}: 含 lh-question`);
        if (val.includes("§")) problems.push(`${q.id}: 含 §`);
        if (/\bTODO\b|\bTBD\b|待补充|待完善|PLACEHOLDER/i.test(val)) problems.push(`${q.id}: 含占位内容`);
      }
    }
  }
  console.log(`${cat.id}: ${cat.points.length} 点 / ${cat.points.length * 4} 计划题 / 单选 ${single} / 答案分布 A${letters.A} B${letters.B} C${letters.C} D${letters.D} / 多选组合 ${Object.entries(combos).map(([k, v]) => `${k}×${v}`).join("、") || "—"}`);
}
console.log(`合计：${totalPoints} 点 / ${totalQuestions} 题`);
if (notes.length) {
  console.log(`\n多选组合与计划不同（${notes.length}，若非硬伤可接受）：`);
  for (const n of notes) console.log(`- ${n}`);
}
if (problems.length) {
  console.log(`\n问题（${problems.length}）：`);
  for (const p of problems) console.log(`- ${p}`);
  process.exitCode = 1;
} else {
  console.log("\n目标位置/组合与内容规范审计问题：0。");
}
