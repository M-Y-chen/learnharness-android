#!/usr/bin/env node
/**
 * 读取 v2/taxonomy.json，校验结构并生成：
 *  - v2/courses/<courseId>.md  每门课程的范围与章节/答案目标卡片
 *  - v2/TAXONOMY-V2.md         专业方向 → 课程 → 章节总览
 * 用法：node v2/tools/build-v2-docs.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const V2 = path.resolve(HERE, "..");
const tax = JSON.parse(fs.readFileSync(path.join(V2, "taxonomy.json"), "utf8"));
const PATTERN = [
  { a01: "A", a02: "B", multi: "AB" },
  { a01: "C", a02: "D", multi: "ACD" },
  { a01: "B", a02: "A", multi: "BC" },
  { a01: "D", a02: "C", multi: "BCD" },
  { a01: "A", a02: "D", multi: "AD" },
  { a01: "C", a02: "B", multi: "CD" },
];
const problems = [];
const dirs = tax.directions || [];
const courseIds = new Set();
let courseCount = 0;
let chapterCount = 0;
const byCategory = new Map();

for (const d of dirs) {
  if (!d.id || !d.title || !Array.isArray(d.courses)) { problems.push(`方向结构不完整：${d.id || "?"}`); continue; }
  if (!byCategory.has(d.category)) byCategory.set(d.category, []);
  byCategory.get(d.category).push(d);
  if (d.courses.length !== 3) problems.push(`${d.id}: 课程数应为 3，实际 ${d.courses.length}`);
  for (const c of d.courses) {
    courseCount++;
    if (courseIds.has(c.id)) problems.push(`课程 ID 重复：${c.id}`);
    courseIds.add(c.id);
    if (!Array.isArray(c.chapters) || c.chapters.length !== 6) problems.push(`${c.id}: 章节数应为 6，实际 ${c.chapters?.length}`);
    const rows = [];
    for (let i = 0; i < (c.chapters || []).length; i++) {
      const ch = c.chapters[i];
      chapterCount++;
      if (ch.no !== i + 1) problems.push(`${c.id}: 章节序号不连续（第 ${i + 1} 项为 ${ch.no}）`);
      if (!ch.title || !ch.title.trim()) problems.push(`${c.id}: 第 ${ch.no} 章缺少标题`);
      const pointId = `v2-${c.id}-${String(ch.no).padStart(2, "0")}`;
      const t = PATTERN[i % PATTERN.length];
      rows.push(`| ${ch.no} | \`${pointId}\` | ${ch.title} | ${t.a01} | ${t.a02} | ${t.multi} |`);
      const md = [
        `# ${ch.title}`,
        "",
        `> 专业章节题库 v2 · ${d.title}（\`${d.id}\`）· ${c.title}（\`${c.id}\`）· 第 ${ch.no} 章`,
        "",
        `- **知识点 ID**：\`${pointId}\``,
        `- **课程**：${c.title}（\`${c.id}\`）`,
        `- **专业方向**：${d.title}（\`${d.id}\`），${d.category}`,
        `- **岗位方向**：${d.jobDirections || "—"}`,
        `- **答案目标**：01 ${t.a01}；02 ${t.a02}；04 多选 ${t.multi}`,
        "",
        "## 考查范围",
        "",
        `仅围绕本章“${ch.title}”出题；按职业教育常见教材与岗位基础范围，难度控制在 basic / standard，不考竞赛题、科研级理论、厂商专属细节或跨章节综合大题。`,
        "",
        "## 方向内容注意",
        "",
        d.contentNotes || "—",
        "",
        "## 题目结构",
        "",
        `- 01 single / basic；02 single / standard；03 short / standard；04 multi / standard。`,
        `- 写手结果写入 \`v2/bank/points/${c.id}/${pointId}.json\`；验证记录写入 \`v2/reports/verification/${c.id}/${pointId}.md\`。`,
        "",
      ].join("\n");
      const dpath = path.join(V2, "points");
      fs.mkdirSync(dpath, { recursive: true });
      fs.writeFileSync(path.join(dpath, `${pointId}.md`), md, "utf8");
    }
    const courseMd = [
      `# ${c.title}（${c.id}）`,
      "",
      `> 专业章节题库 v2 · ${d.title} · ${d.category}`,
      "",
      `- **岗位方向**：${d.jobDirections || "—"}`,
      `- **方向内容注意**：${d.contentNotes || "—"}`,
      "",
      "## 章节知识点与答案目标",
      "",
      "| 章 | pointId | 章节知识点 | 01 答案 | 02 答案 | 04 多选目标 |",
      "|---:|---|---|---|---|---|",
      ...rows,
      "",
      "## 出题要求",
      "",
      "- 每章 4 题：`01` single/basic、`02` single/standard、`03` short/standard、`04` multi/standard；题目 ID 为 `qb-<pointId>-NN`（例如 `qb-v2-soft-prog-01-01`）。",
      "- 以章节标题为知识范围，紧扣该章核心概念、方法与典型岗位应用；不跨章拼盘，不出偏题怪题。",
      "- `04` 题干必须明确“（多选）”，4 个选项 A–D、2–3 个正确项，干扰项确实错误；多选目标组合需严格按上表执行。",
      "- 01/02 正确答案按上表字母放置；解析以“正确答案：X。”开头并解释主要干扰项；简答 `reference` 以“参考答案：”开头并含“评分要点：”。",
      "- 全部原创，不抄牛客/教材/题库原题；题目中不出现外部链接、图片、真实品牌/平台、个人隐私、代码围栏、占位符、`§`。",
      "- 涉及计算/推理的题目必须独立核算，条件充分；安全/医疗/电气/汽车/财税/法规等按方向内容注意审慎表述。",
      "",
    ].join("\n");
    const cpath = path.join(V2, "courses");
    fs.mkdirSync(cpath, { recursive: true });
    fs.writeFileSync(path.join(cpath, `${c.id}.md`), courseMd, "utf8");
  }
}

const lines = [];
lines.push("# 职业教育专业章节题库分类（v2 · 专业方向/课程/章节）", "");
lines.push("> 版本：v2-professional-1.0 · 日期：2027-01-01");
lines.push("> 本分类在已有 v1 职教种子题库与 `extension/`（牛客参考 8 大类 48 点）之上，按“专业方向 → 专业课程 → 章节知识点”继续下钻，用于企业笔试模拟与专业课练习。", "");
lines.push(`- 规模：**${dirs.length} 个专业方向 / ${courseCount} 门课程 / ${chapterCount} 个章节知识点**；每章 4 题（01 single/basic、02 single/standard、03 short/standard、04 multi/standard）→ **${chapterCount * 4} 道新题**。`);
lines.push("- 分类口径：职业教育专业核心课程常见章节 + 企业校招/社招笔试常见知识模块；参考牛客岗位方向与题型结构（详见 `../TAXONOMY.md`），章节顺序按课程常规教学顺序排列。");
lines.push("- 题目须原创，不复制教材/题库原题；题目字段无外部链接/图片/品牌；计算与推理可验证；安全/医疗/财税/法规等内容按方向注意审慎。");
lines.push("- 每门课程的章节、答案目标与范围说明见 `courses/<courseId>.md`；每章范围卡片见 `points/<pointId>.md`。", "");
lines.push("## 分类总览", "");
lines.push("| 职业类别 | 专业方向 | 方向 ID | 课程 | 章节 | 题目 | 主要岗位方向 |");
lines.push("|---|---|---|---:|---:|---:|---|");
for (const [cat, list] of byCategory) {
  for (const d of list) {
    const cs = d.courses.length;
    const chs = d.courses.reduce((s, c) => s + c.chapters.length, 0);
    lines.push(`| ${cat} | ${d.title} | \`${d.id}\` | ${cs} | ${chs} | ${chs * 4} | ${d.jobDirections || "—"} |`);
  }
}
lines.push(`| **合计** | **${dirs.length} 个方向** | — | **${courseCount}** | **${chapterCount}** | **${chapterCount * 4}** | — |`, "");
lines.push("## 各方向课程与章节", "");
for (const [cat, list] of byCategory) {
  lines.push(`### ${cat}`, "");
  for (const d of list) {
    lines.push(`#### ${d.title}（\`${d.id}\`）`, "");
    lines.push(`- 岗位方向：${d.jobDirections || "—"}`);
    lines.push(`- 内容注意：${d.contentNotes || "—"}`, "");
    for (const c of d.courses) {
      lines.push(`**${c.title}**（\`${c.id}\`）`, "");
      lines.push("| 章 | pointId | 章节知识点 | 01 | 02 | 04多选 |");
      lines.push("|---:|---|---|---|---|---|");
      c.chapters.forEach((ch, i) => {
        const t = PATTERN[i % PATTERN.length];
        lines.push(`| ${ch.no} | \`v2-${c.id}-${String(ch.no).padStart(2, "0")}\` | ${ch.title} | ${t.a01} | ${t.a02} | ${t.multi} |`);
      });
      lines.push("");
    }
  }
}
lines.push("## 与既有题库的关系", "");
lines.push("- `voc-*/bank/points/`：v1 种子点（25 点 75 题），保持仓库默认口径不变。");
lines.push("- `extension/`：牛客参考扩展（8 类 48 点 192 题），作为通识/岗位基础层。");
lines.push("- `v2/`：本目录，专业章节层（16 方向 48 课 288 点 1152 题）；三层 ID 前缀分别为 v1 种子点、`ext-`、`v2-`，全局不冲突。");
lines.push("- 模拟卷（`v2/mock-papers/`）由已核验的 v2 + extension 题目组装，不新增未核验题目。", "");
fs.writeFileSync(path.join(V2, "TAXONOMY-V2.md"), lines.join("\n") + "\n", "utf8");

if (problems.length) {
  console.error("分类结构问题：");
  for (const p of problems) console.error("- " + p);
  process.exitCode = 1;
} else {
  console.log(`OK：${dirs.length} 个方向 / ${courseCount} 门课程 / ${chapterCount} 个章节；已生成 courses/*.md、points/*.md、TAXONOMY-V2.md`);
}
