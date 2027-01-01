#!/usr/bin/env node
/**
 * 扩展题库答案位置/组合与元数据覆盖审计（只读）。
 * 用法：node extension/tools/audit-targets.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const EXT = path.resolve(HERE, "..");
const planPath = path.join(EXT, "taxonomy-plan.json");
const plan = JSON.parse(fs.readFileSync(planPath, "utf8"));
const a01 = ["A", "C", "B", "D"];
const a02 = ["B", "D", "A", "C"];
const a05 = ["C", "A", "D", "B"];
const combos = ["AB", "ACD", "BC", "BCD", "AD", "CD", "ABC", "BD", "ABD", "AC"];

const problems = [];
let totalPoints = 0;
let totalQuestions = 0;
let totalMeta = 0;
let missingMeta = 0;
let missingBank = 0;
const levelCount = { basic: 0, advanced: 0 };
let recommendedCount = 0;

for (const cat of plan.categories) {
  let bankPoints = 0;
  let metaPoints = 0;
  const letters = { A: 0, B: 0, C: 0, D: 0 };
  let singleTotal = 0;
  const combosSeen = {};
  const singleSeq = [];
  for (let i = 0; i < cat.points.length; i++) {
    const p = cat.points[i];
    const n = i + 1;
    const metaFile = path.join(EXT, "taxonomy", "points", `${p.id}.json`);
    const bankFile = path.join(EXT, "bank", "points", `${p.id}.json`);
    if (fs.existsSync(metaFile)) {
      metaPoints++;
      try {
        const m = JSON.parse(fs.readFileSync(metaFile, "utf8"));
        if (["basic", "advanced"].includes(m.level)) levelCount[m.level]++;
        if (m.recommended === true) recommendedCount++;
      } catch { problems.push(`${p.id}: 元数据 JSON 解析失败`); }
    } else {
      missingMeta++;
    }
    if (!fs.existsSync(bankFile)) { missingBank++; continue; }
    let obj;
    try {
      obj = JSON.parse(fs.readFileSync(bankFile, "utf8"));
    } catch (e) {
      problems.push(`${p.id}: 题库 JSON 解析失败 ${e.message}`);
      continue;
    }
    bankPoints++;
    const qs = Array.isArray(obj.questions) ? obj.questions : [];
    totalQuestions += qs.length;
    const bySuffix = new Map();
    for (const q of qs) {
      const suffix = String(q.id || "").slice(`qb-v1-${p.id}-`.length);
      bySuffix.set(suffix, q);
      if (q.kind === "single" && Array.isArray(q.answer) && Array.isArray(q.options) && q.options.length === 4) {
        singleTotal++;
        const letter = q.answer[0];
        if (letters[letter] !== undefined) letters[letter]++;
        singleSeq.push(letter);
      }
      if (q.kind === "multi" && Array.isArray(q.answer)) {
        const key = [...q.answer].sort().join("");
        combosSeen[key] = (combosSeen[key] || 0) + 1;
      }
    }
    const q01 = bySuffix.get("01");
    const q02 = bySuffix.get("02");
    const q04 = bySuffix.get("04");
    const q05 = bySuffix.get("05");
    if (q01 && q01.answer?.[0] !== a01[(n - 1) % 4]) problems.push(`${p.id}: 01 目标 ${a01[(n - 1) % 4]}，实际 ${q01.answer?.[0]}`);
    if (q02 && q02.answer?.[0] !== a02[(n - 1) % 4]) problems.push(`${p.id}: 02 目标 ${a02[(n - 1) % 4]}，实际 ${q02.answer?.[0]}`);
    if (q04) {
      const actual = [...(q04.answer || [])].sort().join("");
      const target = combos[(n - 1) % 10];
      if (actual !== target) problems.push(`${p.id}: 04 目标 ${target}，实际 ${actual}`);
    }
    if (q05 && q05.kind === "single") {
      const target = a05[(n - 1) % 4];
      if (q05.answer?.[0] !== target) problems.push(`${p.id}: 05(单选) 目标 ${target}，实际 ${q05.answer?.[0]}`);
    }
    // Same-point distinct single letters (if 05 is single)
    const l01 = q01?.answer?.[0];
    const l02 = q02?.answer?.[0];
    const l05 = q05?.kind === "single" ? q05?.answer?.[0] : null;
    const same = [l01, l02, l05].filter(Boolean);
    if (new Set(same).size !== same.length) problems.push(`${p.id}: 同点单选答案字母重复（${same.join(",")}）`);
  }
  totalPoints += cat.points.length;
  totalMeta += metaPoints;
  if (bankPoints === cat.points.length && cat.points.length >= 8) {
    for (const L of ["A", "B", "C", "D"]) {
      if (letters[L] === 0) problems.push(`${cat.id}: 单选答案未出现 ${L}`);
      if (letters[L] / singleTotal > 0.5) problems.push(`${cat.id}: 单选答案偏向 ${L}（${letters[L]}/${singleTotal}）`);
    }
  }
  console.log(`${cat.id}: 元数据 ${metaPoints}/${cat.points.length}，题库 ${bankPoints}/${cat.points.length}，题数 ${cat.points.length * 5}，单选分布 A${letters.A} B${letters.B} C${letters.C} D${letters.D}，多选组合 ${Object.entries(combosSeen).map(([k, v]) => `${k}×${v}`).join("、") || "—"}`);
}
console.log(`\n合计：计划 ${totalPoints} 点 / ${totalPoints * 5} 题；已写元数据 ${totalMeta}，题库 ${totalPoints - missingBank} 点，缺元数据 ${missingMeta}，缺题库 ${missingBank}，题目 ${totalQuestions}，level=${JSON.stringify(levelCount)}，recommended=${recommendedCount}`);
if (problems.length) {
  console.log(`\n目标/分布问题（${problems.length}）：`);
  for (const p of problems) console.log("- " + p);
  process.exitCode = 1;
} else {
  console.log("\n目标答案位置、组合与单选分布：全部通过。");
}
