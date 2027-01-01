#!/usr/bin/env node
/**
 * 由 taxonomy-plan.json 生成写作/验证分组与每点答案目标。
 * 用法：node extension/tools/build-workplan.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const extDir = path.resolve(here, "..");
const plan = JSON.parse(fs.readFileSync(path.join(extDir, "taxonomy-plan.json"), "utf8"));

const splitRanges = {
  "gext-chinese": [6, 6, 5],
  "gext-math": [7, 7, 7],
  "gext-english": [5, 5, 6],
  "gext-physics": [6, 6, 6],
  "gext-chemistry": [6, 6, 6],
  "gext-biology": [7, 7, 6],
  "gext-politics": [6, 6, 5],
  "gext-history": [7, 6, 6],
  "gext-geography": [6, 5, 5],
};
const shortCode = {
  "gext-chinese": "CN",
  "gext-math": "MA",
  "gext-english": "EN",
  "gext-physics": "PH",
  "gext-chemistry": "CH",
  "gext-biology": "BI",
  "gext-politics": "PO",
  "gext-history": "HI",
  "gext-geography": "GE",
};
const a01 = ["A", "C", "B", "D"];
const a02 = ["B", "D", "A", "C"];
const a05 = ["C", "A", "D", "B"];
const combos = ["AB", "ACD", "BC", "BCD", "AD", "CD", "ABC", "BD", "ABD", "AC"];

const groups = [];
for (const cat of plan.categories) {
  const ranges = splitRanges[cat.id];
  if (!ranges || ranges.reduce((a, b) => a + b, 0) !== cat.points.length) {
    throw new Error(`分组配置与知识点数量不一致：${cat.id}`);
  }
  let start = 0;
  for (let g = 0; g < ranges.length; g++) {
    const size = ranges[g];
    const points = [];
    for (let i = start; i < start + size; i++) {
      const p = cat.points[i];
      const n = i + 1;
      points.push({
        pointId: p.id,
        title: p.title,
        module: p.module,
        n,
        targets: {
          "01": a01[(n - 1) % 4],
          "02": a02[(n - 1) % 4],
          "04": combos[(n - 1) % 10],
          "05": a05[(n - 1) % 4],
        },
      });
    }
    start += size;
    const suffix = `${shortCode[cat.id]}-${g + 1}`;
    groups.push({
      id: suffix,
      writerTask: `W-${suffix}`,
      verifierTask: `V-${suffix}`,
      categoryId: cat.id,
      categoryTitle: cat.title,
      title: `${cat.title}第${start - size + 1}–${start}点`,
      points,
    });
  }
}

const workplan = {
  version: plan.version,
  generatedAt: plan.generatedAt,
  note: "01/02/04/05 为答案目标；05 若写为 short 则忽略字母目标。元数据 id/categoryId/module/title 与 taxonomy-plan.json 一致。",
  groups,
};
fs.writeFileSync(path.join(extDir, "workplan.json"), JSON.stringify(workplan, null, 2) + "\n", "utf8");
console.log(`已写入 workplan.json：${groups.length} 组，${groups.reduce((s, g) => s + g.points.length, 0)} 个知识点`);
for (const g of groups) console.log(`${g.id} [${g.categoryTitle}] ${g.title} ：${g.points.map((p) => p.pointId).join(", ")}`);
