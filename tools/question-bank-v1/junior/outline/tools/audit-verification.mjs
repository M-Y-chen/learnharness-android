#!/usr/bin/env node
/**
 * 审计 15 个分类的独立验证记录是否齐全且结论通过。
 * 用法：node outline/tools/audit-verification.mjs [--write-report]
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const outlineDir = path.resolve(here, "..");
const plan = JSON.parse(fs.readFileSync(path.join(outlineDir, "outline-plan.json"), "utf8"));
const writeReport = process.argv.includes("--write-report");
const verDir = path.join(outlineDir, "reports", "verification");

const rows = [];
let missing = 0;
let nonPass = 0;
let noMeta = 0;

for (const cat of plan.categories) {
  const file = path.join(verDir, `${cat.id}.md`);
  const row = { id: cat.id, title: cat.title, file: `reports/verification/${cat.id}.md`, exists: false, meta: false, pass: false, notes: [] };
  if (!fs.existsSync(file)) {
    missing++;
    row.notes.push("缺少验证记录");
    rows.push(row);
    continue;
  }
  row.exists = true;
  const text = fs.readFileSync(file, "utf8");
  row.length = text.length;
  const hasVerifier = /验证者/.test(text);
  const hasDate = /日期/.test(text);
  const hasCategory = text.includes(cat.id) || text.includes(cat.title);
  row.meta = hasVerifier && hasDate && hasCategory;
  if (!row.meta) {
    noMeta++;
    row.notes.push("缺少验证者/日期/分类标识");
  }
  // 取结论行/结论段：要求出现“结论……通过”，且不得出现“不通过/未通过/暂不通过”。
  const hasPass = /结论[\s\S]{0,200}?通过/.test(text);
  const hasFail = /结论[\s\S]{0,120}?(不通过|未通过|暂不通过)/.test(text);
  row.pass = hasPass && !hasFail;
  if (!row.pass) {
    nonPass++;
    row.notes.push(hasFail ? "结论含不通过/未通过" : "未找到结论通过表述");
  }
  rows.push(row);
}

const total = plan.categories.length;
const passed = rows.filter((r) => r.exists && r.meta && r.pass).length;
const ok = missing === 0 && nonPass === 0 && noMeta === 0;

function buildReport() {
  const lines = [];
  lines.push("# 初中全科细化考点包 · 独立验证覆盖审计");
  lines.push("");
  lines.push(`- 生成时间：${new Date().toISOString()}`);
  lines.push(`- 结果：**${ok ? "PASS" : "CHECK"}**`);
  lines.push(`- 分类：${passed}/${total} 验证记录齐全、含验证者/日期/分类标识且结论通过`);
  lines.push(`- 缺失记录：${missing}；元数据缺失：${noMeta}；结论未通过/未识别：${nonPass}`);
  lines.push("");
  lines.push("| 分类 | 验证记录 | 结论 | 说明 |");
  lines.push("|---|---|---|---|");
  for (const r of rows) {
    const status = !r.exists ? "缺失" : !r.meta ? "元数据不全" : r.pass ? "通过" : "非通过";
    lines.push(`| ${r.title} (\`${r.id}\`) | ${r.exists ? `\`${r.file}\`` : "—"} | ${status} | ${r.notes.join("；") || "—"} |`);
  }
  lines.push("");
  lines.push("> 说明：本审计只检查记录齐全、元数据与结论表述；具体问题是否关闭以验证记录正文和负责人复核为准。");
  lines.push("");
  return lines.join("\n");
}

if (writeReport) {
  fs.writeFileSync(path.join(outlineDir, "reports", "VERIFICATION-AUDIT.md"), buildReport(), "utf8");
  console.log("已写入：reports/VERIFICATION-AUDIT.md");
}

for (const r of rows) {
  const status = !r.exists ? "MISSING" : !r.meta ? "META" : r.pass ? "PASS" : "CHECK";
  console.log(`${r.id}: ${status}${r.notes.length ? " — " + r.notes.join("；") : ""}`);
}
console.log(`\nTOTAL: categories=${total}, passed=${passed}, missing=${missing}, metaMissing=${noMeta}, nonPass=${nonPass}`);
if (!ok) process.exitCode = 1;
