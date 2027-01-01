#!/usr/bin/env node
/**
 * 扩展题库独立验证覆盖率审计（只读）。
 * 用法：node extension/tools/audit-verification.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const EXT = path.resolve(HERE, "..");
const plan = JSON.parse(fs.readFileSync(path.join(EXT, "taxonomy-plan.json"), "utf8"));
const vdir = path.join(EXT, "reports", "verification");
let totalPoints = 0;
let missingReports = 0;
let missingQids = 0;
let missingSections = 0;
let failingConclusions = 0;
let issueFiles = 0;
const issueList = [];

for (const cat of plan.categories) {
  let ok = 0;
  for (const p of cat.points) {
    totalPoints += 5;
    const rp = path.join(vdir, `${p.id}.md`);
    if (!fs.existsSync(rp)) {
      missingReports++;
      console.log(`MISSING ${p.id}`);
      continue;
    }
    const text = fs.readFileSync(rp, "utf8");
    const qids = [1, 2, 3, 4, 5].map((n) => `qb-v1-${p.id}-0${n}`);
    const absent = qids.filter((q) => !text.includes(q));
    if (absent.length) {
      missingQids += absent.length;
      console.log(`MISSING QIDS ${p.id}: ${absent.join(", ")}`);
    }
    const sections = ["验证者", "日期", "结论", "独立求解", "对照", "修复", "复核"].filter((k) => !text.includes(k));
    if (sections.length) {
      missingSections++;
      console.log(`MISSING SECTIONS ${p.id}: ${sections.join(", ")}`);
    }
    const m = text.match(/^- 结论：(.+)$/m);
    const conclusion = m ? m[1] : "";
    const verifiedCount = (text.match(/verified/gi) || []).length;
    const pass = /通过/.test(conclusion) && !/待修复|未通过|有修改后通过/.test(conclusion) && verifiedCount >= 5;
    if (!pass) {
      failingConclusions++;
      console.log(`CHECK CONCLUSION ${p.id}: conclusion="${conclusion.trim()}" verifiedMentions=${verifiedCount}`);
    }
    const issueLines = text.split(/\r?\n/).filter((l) =>
      /(?:^|[^无未没])(issue|未通过|需要修改|需修改)/i.test(l) &&
      !/未发现|没有|无需|无 issue|无未关闭|不存在|未见|未出现|未发现任何|已关闭|原 issue|初验 issue|非阻塞|不构成 issue|不列为 issue/i.test(l)
    );
    if (issueLines.length) {
      issueFiles++;
      issueList.push({ id: p.id, lines: issueLines });
    }
    if (pass && absent.length === 0 && sections.length === 0) ok++;
  }
  console.log(`${cat.id}: ${ok}/${cat.points.length} 个点验证记录齐全且结论为通过`);
}
console.log(`\nTOTAL: points=${totalPoints / 5}, missing reports=${missingReports}, missing qids=${missingQids}, missing sections=${missingSections}, non-pass conclusions=${failingConclusions}, files with issue-like lines=${issueFiles}`);
for (const x of issueList) {
  console.log(`\n[${x.id}]`);
  for (const l of x.lines) console.log("  " + l.trim());
}
if (missingReports || missingQids || missingSections || failingConclusions) process.exitCode = 1;
