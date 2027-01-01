#!/usr/bin/env node
/**
 * 职业教育 v1 题库补充审计（共享校验器之外的内容规范自检）。
 * 用法：node vocational/tools/audit-v1.mjs
 * 只读，不修改任何题库文件。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(HERE, "..");
const WORKSPACES = ["voc-it", "voc-electrical", "voc-mechanical", "voc-business", "voc-health", "voc-tourism"];

// 计划中的单选答案位置（01、02），用于核对写手是否按分配放置正确项。
const EXPECTED = {
  "voc-it": {
    "voc-it-pivot-table": ["A", "C"],
    "voc-it-wireless-network": ["B", "D"],
    "voc-it-database-query": ["C", "A"],
    "voc-it-program-flow": ["D", "B"],
    "tech-binary": ["A", "B"],
  },
  "voc-electrical": {
    "voc-electrical-safety": ["A", "C"],
    "voc-electrical-multimeter": ["B", "D"],
    "voc-electrical-motor-control": ["C", "A"],
    "voc-electrical-sensors": ["D", "B"],
  },
  "voc-mechanical": {
    "voc-mechanical-three-view": ["A", "C"],
    "voc-mechanical-metals": ["B", "D"],
    "voc-mechanical-tolerance": ["C", "A"],
    "voc-mechanical-turning": ["D", "B"],
  },
  "voc-business": {
    "voc-business-bookkeeping": ["A", "C"],
    "voc-business-marketing-mix": ["B", "D"],
    "voc-business-complaint": ["C", "A"],
    "voc-business-costing": ["D", "B"],
  },
  "voc-health": {
    "voc-health-vitals": ["A", "C"],
    "voc-health-hand-hygiene": ["B", "D"],
    "voc-health-cpr": ["C", "A"],
    "voc-health-fall-prevention": ["D", "B"],
  },
  "voc-tourism": {
    "voc-tourism-check-in": ["A", "C"],
    "voc-tourism-guiding": ["B", "D"],
    "voc-tourism-housekeeping": ["C", "A"],
    "voc-tourism-lost-guest": ["D", "B"],
  },
};

const problems = [];
const notes = [];
const add = (msg) => problems.push(msg);
const note = (msg) => notes.push(msg);

function contentProblems(value, where) {
  if (typeof value !== "string") return;
  if (/https?:\/\/|www\./i.test(value)) add(`${where}: 含外部链接/网址`);
  if (/!\[[^\]]*\]\(|<img\b/i.test(value)) add(`${where}: 含图片`);
  if (/以上都(对|不对|正确|错误|是|不是)|以上均(对|不对|正确|错误)|A\s*和\s*B\s*都/.test(value)) add(`${where}: 含禁用组合选项表述`);
  if (/这题有误|题目有误|可能有误/.test(value)) add(`${where}: 含内部错误提示表述`);
  if (/````?\s*lh-|lh-question/i.test(value)) add(`${where}: 含 lh-question 协议文本`);
  if (value.includes("§")) add(`${where}: 含 § 定界符`);
  if (/\bTODO\b|\bTBD\b|待补充|待完善|PLACEHOLDER/i.test(value)) add(`${where}: 含占位内容`);
  if (/不确定|待确认|请老师|参考答案见/.test(value)) note(`${where}: 出现疑似草稿/不确定措辞，请人工确认`);
}

let totalPoints = 0;
let totalQuestions = 0;
const summary = [];

for (const ws of WORKSPACES) {
  const dir = path.join(ROOT, ws, "bank", "points");
  if (!fs.existsSync(dir)) { add(`${ws}: 缺少 bank/points/`); continue; }
  const files = fs.readdirSync(dir).filter((f) => f.endsWith(".json")).sort();
  let wsQ = 0;
  let wsSingle = 0;
  const letters = { A: 0, B: 0, C: 0, D: 0 };
  for (const file of files) {
    const pointId = file.replace(/\.json$/, "");
    let obj;
    try { obj = JSON.parse(fs.readFileSync(path.join(dir, file), "utf8")); }
    catch (e) { add(`${ws}/${file}: JSON 解析失败 ${e.message}`); continue; }
    totalPoints++;
    const questions = Array.isArray(obj.questions) ? obj.questions : [];
    for (const q of questions) {
      totalQuestions++;
      wsQ++;
      const qid = q.id || `${ws}/${file}/?`;
      const where = `${ws}/${qid}`;
      if (q.kind === "single") {
        wsSingle++;
        if (Array.isArray(q.answer) && q.answer.length === 1) letters[q.answer[0]] = (letters[q.answer[0]] || 0) + 1;
        const exp = typeof q.explanation === "string" ? q.explanation.trim() : "";
        if (!exp.startsWith("正确答案：")) add(`${where}: 单选解析未以“正确答案：”开头`);
        else if (Array.isArray(q.answer) && q.answer.length === 1 && !exp.startsWith(`正确答案：${q.answer[0]}`)) {
          add(`${where}: 解析开头答案与 answer 不一致`);
        }
        if (/不正确|错误的有|不属于/.test(q.prompt || "")) note(`${where}: 题干含否定式问法，请验证者重点核对`);
      }
      if (q.kind === "short") {
        const ref = typeof q.reference === "string" ? q.reference.trim() : "";
        if (!ref.startsWith("参考答案：")) add(`${where}: 简答 reference 未以“参考答案：”开头`);
        if (!/评分要点：/.test(ref)) add(`${where}: 简答 reference 缺少“评分要点：”`);
      }
      for (const [field, val] of [["prompt", q.prompt], ["explanation", q.explanation], ["reference", q.reference], ["source", q.source]]) {
        contentProblems(val, `${where}.${field}`);
      }
      if (Array.isArray(q.options)) q.options.forEach((o, i) => contentProblems(o && o.text, `${where}.options[${i}].text`));
      if (q.source !== "原创" && q.source !== "原创改编") add(`${where}: source 应为 原创/原创改编（实际 ${JSON.stringify(q.source)}）`);
    }
    // 答案位置核对
    const exp = EXPECTED[ws]?.[pointId];
    if (!exp) add(`${ws}: 缺少 ${pointId} 的答案位置计划`);
    else {
      const q01 = questions.find((q) => q.id === `qb-v1-${pointId}-01`);
      const q02 = questions.find((q) => q.id === `qb-v1-${pointId}-02`);
      const a01 = q01 && Array.isArray(q01.answer) ? q01.answer[0] : "?";
      const a02 = q02 && Array.isArray(q02.answer) ? q02.answer[0] : "?";
      if (a01 !== exp[0] || a02 !== exp[1]) add(`${ws}/${pointId}: 答案位置应为 ${exp[0]}/${exp[1]}，实际 ${a01}/${a02}`);
    }
  }
  summary.push({ ws, points: files.length, questions: wsQ, single: wsSingle, letters: `A${letters.A} B${letters.B} C${letters.C} D${letters.D}` });
}

console.log("== 职业教育 v1 补充审计 ==");
for (const s of summary) console.log(`${s.ws}: ${s.points} 点 / ${s.questions} 题 / 单选 ${s.single} / 答案分布 ${s.letters}`);
console.log(`合计：${totalPoints} 点 / ${totalQuestions} 题`);
if (notes.length) {
  console.log(`\n提示（${notes.length}）：`);
  for (const n of notes) console.log(`- ${n}`);
}
if (problems.length) {
  console.log(`\n问题（${problems.length}）：`);
  for (const p of problems) console.log(`- ${p}`);
  process.exitCode = 1;
} else {
  console.log("\n自动审计问题：0。");
}
