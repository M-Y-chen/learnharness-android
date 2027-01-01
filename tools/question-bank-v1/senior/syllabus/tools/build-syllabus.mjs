#!/usr/bin/env node
/**
 * gks-1.0 知识库构建：从 syllabus/data/<slug>/<moduleId>.json 生成
 *   - syllabus/knowledge.json
 *   - syllabus/subjects/<slug>.md（每个学科/方向一份知识手册）
 *   - syllabus/INDEX.md
 *   - syllabus/reports/COVERAGE.md
 *
 * 只读 data/ 与 plan/sources，不修改 gext 题库。运行前请先通过 validate-syllabus.mjs。
 * 用法：node syllabus/tools/build-syllabus.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const SYL = path.resolve(HERE, "..");
const SENIOR = path.resolve(SYL, "..");
const EXT = path.join(SENIOR, "extension");
const DATE = "2027-01-01";
const readJson = (f) => JSON.parse(fs.readFileSync(f, "utf8").replace(/^\uFEFF/, ""));
const plan = readJson(path.join(SYL, "plan.json"));
const gextPlan = readJson(path.join(EXT, "taxonomy-plan.json"));
const manifest = readJson(path.join(SYL, "sources", "manifest.json"));

const gextByCat = new Map();
const gextById = new Map();
for (const c of gextPlan.categories) {
  gextByCat.set(c.id, c);
  for (const p of c.points) gextById.set(p.id, { ...p, categoryId: c.id, categoryTitle: c.title });
}
const resourceById = new Map((manifest.resources || []).map((r) => [r.id, r]));
const gaokaoCount = plan.subjects.filter((s) => s.layer !== "extension").length;
const extensionCount = plan.subjects.filter((s) => s.layer === "extension").length;
function esc(s) {
  return String(s ?? "").replace(/\|/g, "\\|").replace(/\r?\n/g, " ").trim();
}

// ---------- 统计与合并 ----------
const merged = {
  schemaVersion: 1,
  syllabusVersion: "gks-1.0",
  generatedAt: DATE,
  builtAt: new Date().toISOString(),
  title: plan.title,
  description: plan.description,
  scopeBasis: plan.scopeBasis,
  baselinePolicy: {
    note: "本轮以知识内容为主，不按每点 5 题扩题；基准题沿用已验收的 gext-1.0 题组。relatedGext 指向 gext 知识点题组（每组 5 题），不是新出题。",
    gextBank: "extension/bank/points/gext-*.json（162 组 / 810 题）",
  },
  totals: {},
  subjects: [],
};
const coverage = [];
let totalPoints = 0, totalModules = 0, totalRelatedPoints = 0, totalGextGroups = new Set(), totalBaselineQuestions = 0;

for (const s of plan.subjects) {
  const isExt = s.layer === "extension";
  const subjectDir = path.join(SYL, "data", s.slug);
  const modules = [];
  for (const pm of s.modules) {
    const f = path.join(subjectDir, `${pm.id}.json`);
    if (!fs.existsSync(f)) {
      console.error(`缺少模块文件：${f}`);
      process.exit(1);
    }
    const mo = readJson(f);
    modules.push({ id: pm.id, title: pm.title, points: mo.points || [], file: `data/${s.slug}/${pm.id}.json` });
  }
  const resMeta = resourceById.get(s.sourceResourceId);
  const data = {
    generatedAt: DATE,
    scopeNote: s.scopeNote,
    source: {
      resourceId: s.sourceResourceId,
      document: resMeta?.title || "",
      pdf: `sources/${resMeta?.officialFile || ""}`,
      extractedText: `sources/${resMeta?.extractedText || ""}`,
    },
  };
  let sort = 0;
  const flat = [];
  const gextGroups = new Set();
  let relatedPoints = 0;
  const modStats = [];
  for (const m of modules) {
    const modGext = new Set();
    for (const p of m.points) {
      sort++;
      const q = { ...p, sortOrder: sort, moduleId: m.id, moduleTitle: m.title };
      flat.push(q);
      if (p.relatedGext?.length) relatedPoints++;
      for (const g of p.relatedGext || []) { gextGroups.add(g); modGext.add(g); }
    }
    modStats.push({ id: m.id, title: m.title, points: m.points.length, gextGroups: modGext.size, plan: s.modules.find((x) => x.id === m.id) });
  }
  const baselineQuestions = gextGroups.size * 5;
  const subject = {
    id: s.id, slug: s.slug, title: s.title, layer: isExt ? "extension" : "gaokao", gextCategoryId: s.gextCategoryId,
    generatedAt: data.generatedAt,
    source: data.source,
    scopeNote: data.scopeNote,
    stats: {
      targetPoints: s.targetPoints,
      points: flat.length,
      modules: modules.length,
      relatedPoints,
      relatedRatio: flat.length ? Number((relatedPoints / flat.length).toFixed(3)) : 0,
      gextGroups: gextGroups.size,
      baselineQuestions,
      knowledgeChars: flat.reduce((sum, p) => sum + (p.knowledge || []).reduce((a, k) => a + k.bullets.reduce((x, b) => x + [...b].length, 0), 0), 0),
    },
    modules: modules.map((m) => ({
      id: m.id, title: m.title,
      summary: s.modules.find((x) => x.id === m.id)?.summary || "",
      points: m.points.map((p, i) => ({ ...p, moduleId: m.id, moduleTitle: m.title, sortOrder: flat.findIndex((x) => x.id === p.id) + 1 })),
    })),
    baseline: {
      gextGroups: [...gextGroups],
      gextGroupMeta: [...gextGroups].map((g) => {
        const gp = gextById.get(g);
        return { id: g, title: gp?.title || g, count: 5, file: `extension/bank/points/${g}.json` };
      }),
    },
  };
  merged.subjects.push(subject);
  totalPoints += flat.length;
  totalModules += modules.length;
  totalRelatedPoints += relatedPoints;
  for (const g of gextGroups) totalGextGroups.add(g);
  totalBaselineQuestions += baselineQuestions;
  coverage.push({ subject: s, data, modules: modStats, flat, gextGroups, relatedPoints, baselineQuestions });
}

merged.totals = {
  subjects: plan.subjects.length,
  gaokaoSubjects: gaokaoCount,
  extensionDirections: extensionCount,
  modules: totalModules,
  points: totalPoints,
  targetPoints: plan.totalTargetPoints,
  relatedPoints: totalRelatedPoints,
  relatedRatio: totalPoints ? Number((totalRelatedPoints / totalPoints).toFixed(3)) : 0,
  gextGroups: totalGextGroups.size,
  baselineQuestions: totalBaselineQuestions,
};
fs.writeFileSync(path.join(SYL, "knowledge.json"), JSON.stringify(merged, null, 2) + "\n", "utf8");

// ---------- 学科手册 ----------
fs.mkdirSync(path.join(SYL, "subjects"), { recursive: true });
for (const c of coverage) {
  const { subject: s, data, modules, flat, gextGroups, relatedPoints, baselineQuestions } = c;
  const isExt = s.layer === "extension";
  const L = [];
  const sourceRes = resourceById.get(s.sourceResourceId);
  L.push(isExt ? `# ${s.title} · 高中拓展方向知识手册（${s.id}）` : `# ${s.title} · 高考考纲知识手册（${s.id}）`, "");
  L.push(`> 版本：gks-1.0｜日期：${DATE}｜知识点：${flat.length} 个｜模块：${modules.length} 个｜关联基准题组：${gextGroups.size} 组（${baselineQuestions} 题）`);
  L.push(`> 范围依据：[${sourceRes?.title || data.source.document}](../${data.source.pdf})（PDF 共 ${sourceRes?.pdfPages || "?"} 页；可读检索文本：[${path.basename(data.source.extractedText)}](../${data.source.extractedText})）`);
  L.push(isExt
    ? `> 定位：高中拓展/素养方向，不属于统一高考 9 科必考范围；题目缺口与后续映射见 [reports/COVERAGE.md](../reports/COVERAGE.md) 与 [EXPANSION-BACKLOG.md](../reports/EXPANSION-BACKLOG.md)。`
    : `> 题库关系：基准练习复用已验收 [gext-1.0 题库](../../extension/README.md)，本轮不按每点 5 题新出题；详见 [README](../README.md)。`);
  L.push("");
  L.push(isExt ? `## 方向范围` : `## 学科范围`, "", data.scopeNote.trim(), "");
  L.push(`- 知识点总数：**${flat.length}**（计划目标 ≥ ${s.targetPoints}）。`);
  if (isExt) {
    L.push(`- gext 基准题组映射：本方向暂未映射（0/${flat.length}）；不适用 80% 关联率要求，题组缺口见 [reports/COVERAGE.md](../reports/COVERAGE.md)。`);
  } else {
    L.push(`- 关联 gext 基准题组：**${relatedPoints}/${flat.length}** 个知识点（${(relatedPoints / flat.length * 100).toFixed(1)}%），涉及 **${gextGroups.size}** 个题组、**${baselineQuestions}** 道已有题目。`);
    L.push(`- 未关联题组的点：${flat.filter((p) => !p.relatedGext?.length).length} 个；这些点先作为知识补充，后续按缺口补基准题。`);
  }
  L.push("- 课标来源与页码以 `" + data.source.extractedText + "` 的 `=== PAGE N ===` 标记定位；具体范围以原始 PDF 与当地当年考试说明为准。", "");

  L.push(`## 模块与知识点总表`, "", "| 序号 | 模块 | 知识点 | 基准题组（gext） |", "|---:|---|---|---|");
  for (const p of flat) {
    const gs = p.relatedGext?.length ? p.relatedGext.map((g) => `\`${g}\``).join("、") : "待补";
    L.push(`| ${p.sortOrder} | ${esc(p.moduleTitle)} | ${esc(p.title)} | ${gs} |`);
  }
  L.push("");

  L.push(`## 知识点详解`, "");
  let idx = 0;
  for (const m of modules) {
    const ps = flat.filter((p) => p.moduleId === m.id);
    L.push(`### ${m.title}`, "");
    const modSummary = s.modules.find((x) => x.id === m.id)?.summary;
    if (modSummary) L.push(`> ${modSummary}`, "");
    for (const p of ps) {
      idx++;
      L.push(`#### ${p.sortOrder}. ${p.title}（\`${p.id}\`）`, "");
      L.push(`- **课标定位**：${esc(p.curriculumRef.section)}（${esc(p.curriculumRef.pages)}）`);
      L.push(`- **课标要求**：`, "");
      for (const r of p.contentRequirements || []) L.push(`  - ${esc(r)}`);
      L.push("", `**核心知识**`, "");
      for (const k of p.knowledge || []) {
        L.push(`- **${esc(k.heading)}**`);
        for (const b of k.bullets || []) L.push(`  - ${esc(b)}`);
      }
      if (p.formulas?.length) {
        L.push("", `**关键公式与关系**`, "");
        for (const f of p.formulas) L.push(`- ${esc(f)}`);
      }
      L.push("", `**方法与步骤**`, "");
      for (const x of p.methods || []) L.push(`- ${esc(x)}`);
      L.push("", `**易错点与边界**`, "");
      for (const x of p.commonMistakes || []) L.push(`- ${esc(x)}`);
      if (p.boundary) L.push(`- 范围边界：${esc(p.boundary)}`);
      L.push("", isExt ? `**考查与应用方式**` : `**高考考查方式**`, "", esc(p.examFocus), "");
      if (p.relatedGext?.length) {
        const gs = p.relatedGext.map((g) => {
          const meta = gextById.get(g);
          return `[\`${g}\`](../../extension/points/${g}.md)（${meta?.title || g}，[题组 JSON](../../extension/bank/points/${g}.json)，5 题）`;
        }).join("；");
        L.push(`**基准题组（复用已有 gext 题组）**：${gs}`, "");
      } else {
        L.push(`**基准题组**：暂无直接对应 gext 题组（待后续补题）。`, "");
      }
      L.push("---", "");
    }
  }
  L.push(`## 使用提示`, "");
  if (isExt) {
    L.push(`1. 先读方向范围与模块总表，再按“内容要求 → 核心知识 → 方法 → 易错点 → 考查与应用方式”学习。`);
    L.push(`2. 本方向为高中拓展/素养方向，不属于统一高考 9 科必考范围；可结合信息技术课程、校本课程或信息素养训练使用。`);
    L.push(`3. 本方向首批暂未映射 gext 题组；题组缺口与后续补充见 [reports/COVERAGE.md](../reports/COVERAGE.md) 与 [EXPANSION-BACKLOG.md](../reports/EXPANSION-BACKLOG.md)。`);
    L.push(`4. 本手册是知识梳理，不替代教材、课堂与教师指导；具体课程要求以现行课程标准与学校教学安排为准。`, "");
  } else {
    L.push(`1. 先读模块总表建立框架，再按“课标要求 → 核心知识 → 方法 → 易错点 → 高考考查方式”学一个点。`);
    L.push(`2. 学完一个点后，用关联的 gext 题组做基准练习；若该点暂未关联题组，可先做同模块相邻点的题组，或等待后续补题。`);
    L.push(`3. 本手册是知识梳理，不替代教材、课堂、完整模拟卷与教师批改；具体考试范围以当地当年考试说明为准。`, "");
  }
  fs.writeFileSync(path.join(SYL, "subjects", `${s.slug}.md`), L.join("\n"), "utf8");
}

// ---------- INDEX.md ----------
const I = [];
I.push("# 高中知识库（gks-1.0）· 总索引", "");
I.push(`> 版本：gks-1.0｜日期：${DATE}｜${plan.subjects.length} 个学科/方向（9 门高考科目 + ${extensionCount} 个拓展方向）/ ${totalPoints} 个知识点｜原 PDF + 抽取文本 + 知识手册 + 基准题映射`);
I.push(`> 范围依据：[普通高中课程标准（2017年版2020年修订）](sources/README.md)；高考评价体系仅作参照，不是考纲；具体以当地当年考试说明为准。`);
I.push(`> 本轮重点：把知识点做全、做细、做成可学内容；基准题沿用已验收 [gext-1.0 题库](../extension/README.md)，不按每点 5 题扩题。`, "");
I.push("## 一、总览", "");
I.push(`- 共 **${plan.subjects.length} 个学科/方向（9 门高考科目 + ${extensionCount} 个拓展方向）/ ${totalModules} 模块 / ${totalPoints} 个知识点**（计划目标 ${plan.totalTargetPoints}）。`);
I.push(`- 已下载并入库 **${manifest.resources.length} 份官方 PDF**（课程方案、9 门高考科目课程标准与拓展方向来源，约 ${(manifest.resources.reduce((s, r) => s + r.bytes, 0) / 1024 / 1024).toFixed(1)} MB），附 SHA-256 与抽取文本；详见 [sources/README.md](sources/README.md) 与 [manifest.json](sources/manifest.json)。`);
I.push(`- 基准题：知识库关联 **${totalRelatedPoints}/${totalPoints}** 个点（${(totalRelatedPoints / totalPoints * 100).toFixed(1)}%），涉及 **${totalGextGroups.size}** 个 gext 题组、**${totalBaselineQuestions}** 道已有题；另有 ${totalPoints - totalRelatedPoints} 个点暂未关联题组，先保留为知识补充。`);
I.push(`- 使用顺序：先读 [README](README.md) 与 [AUTHORING-GUIDE](AUTHORING-GUIDE.md)，按选科进入下方学科手册；每点学完用关联题组做基准练习，再进入整套模拟卷。`, "");
I.push("## 二、学科与方向手册", "", "| 学科/方向 | 层次 | 知识点 | 计划目标 | 模块 | 关联题组 | 基准题 | 手册 |", "|---|---|---:|---:|---:|---:|---:|---|");
for (const c of coverage) {
  const s = c.subject;
  const isExt = s.layer === "extension";
  I.push(`| ${s.title} | ${isExt ? "拓展方向" : "高考科目"} | ${c.flat.length} | ${s.targetPoints} | ${c.modules.length} | ${c.gextGroups.size} 组 | ${c.baselineQuestions} 题 | [打开手册](subjects/${s.slug}.md) |`);
}
I.push(`| **合计** | ${gaokaoCount} 高考 + ${extensionCount} 拓展 | **${totalPoints}** | **${plan.totalTargetPoints}** | **${totalModules}** | **${totalGextGroups.size} 组** | **${totalBaselineQuestions} 题** | — |`, "");
I.push("## 三、全部知识点索引", "");
for (const c of coverage) {
  const s = c.subject;
  const isExt = s.layer === "extension";
  I.push(`### ${s.title}（\`${s.id}\`${isExt ? "，拓展方向" : ""}）`, "");
  I.push(`手册：[subjects/${s.slug}.md](subjects/${s.slug}.md)｜知识点 ${c.flat.length} 个`, "");
  for (const m of c.modules) {
    I.push(`#### ${m.title}`, "");
    for (const p of c.flat.filter((x) => x.moduleId === m.id)) {
      I.push(`- ${p.sortOrder}. ${p.title}（\`${p.id}\`）`);
    }
    I.push("");
  }
}
I.push("## 四、交付与校验", "");
I.push("- 结构校验：[reports/VALIDATION.md](reports/VALIDATION.md)");
I.push("- 覆盖与基准题报告：[reports/COVERAGE.md](reports/COVERAGE.md)");
I.push("- 独立验证：`reports/verification/<slug>.md`（每个学科/方向一份）");
I.push("- 拓展方向：`layer: \"extension\"`，不属于统一高考 9 科必考范围；当前为计算机与逻辑（`gks-tech`）");
I.push("- 持续扩充台账：[EXPANSION-LOG.md](reports/EXPANSION-LOG.md)｜[EXPANSION-BACKLOG.md](reports/EXPANSION-BACKLOG.md)");
I.push("- 交接总结：[reports/SUMMARY.md](reports/SUMMARY.md)");
I.push("- 机器可读全库：[knowledge.json](knowledge.json)");
I.push("- 学科数据源：[data/](data/)；生成器：[tools/build-syllabus.mjs](tools/build-syllabus.mjs)；校验器：[tools/validate-syllabus.mjs](tools/validate-syllabus.mjs)");
fs.writeFileSync(path.join(SYL, "INDEX.md"), I.join("\n") + "\n", "utf8");

// ---------- COVERAGE.md ----------
const C = [];
C.push("# gks-1.0 覆盖与基准题报告", "");
C.push(`- 生成时间：${new Date().toISOString()}`);
C.push(`- 知识点：${totalPoints} 个（计划目标 ${plan.totalTargetPoints}）；模块：${totalModules} 个`);
C.push(`- 基准题关联：${totalRelatedPoints}/${totalPoints} 个知识点（${(totalRelatedPoints / totalPoints * 100).toFixed(1)}%），${totalGextGroups.size} 个 gext 题组 / ${totalBaselineQuestions} 道已有题`);
C.push("- 说明：本报告统计“知识库点关联到哪些 gext 题组”，不是新出题；知识覆盖充分性由独立验证者对照课标逐科复核。", "");
C.push("## 分学科 / 分模块", "", "| 学科 | 模块 | 模块类型 | 知识点 | 关联 gext 题组 | 模块说明 |", "|---|---|---|---:|---:|---|");
for (const c of coverage) {
  for (const m of c.modules) {
    C.push(`| ${c.subject.title}${c.subject.layer === "extension" ? "（拓展方向）" : ""} | ${m.title} | ${m.plan?.type || ""} | ${m.points} | ${m.gextGroups} | ${esc(m.plan?.summary || "")} |`);
  }
}
C.push("", "## 基准题关联规则", "", "- `relatedGext` 指向 `extension/taxonomy-plan.json` 中的真实 `gext-*` 知识点；每个 gext 题组包含 5 道已验收题目。");
C.push("- 本轮不新增题目、不再为每个知识库点写 5 题；新知识库点比 gext 点更细，因此多个知识库点可复用同一题组，部分细分点暂无直接题组。");
C.push("- 基准题关联只表示“可用哪组已有题做基准练习”，不代表该题组覆盖了该知识点的全部内容；学完知识后仍需用完整模拟卷与教师反馈校准。");
C.push("- 未关联题组的点已保留为知识补充；后续可按 `reports/COVERAGE.md` 的缺口安排补题。", "");
C.push("- 拓展方向（`layer: \"extension\"`）暂未映射 gext 题组，不适用 80% 关联率要求；其知识点与题组缺口见 [EXPANSION-BACKLOG.md](EXPANSION-BACKLOG.md)。", "");
fs.mkdirSync(path.join(SYL, "reports"), { recursive: true });
fs.writeFileSync(path.join(SYL, "reports", "COVERAGE.md"), C.join("\n") + "\n", "utf8");

console.log(`已生成 knowledge.json、${plan.subjects.length} 份 subjects/*.md、INDEX.md、reports/COVERAGE.md`);
console.log(`合计：${totalPoints} 个知识点，${totalModules} 个模块（高考科目 ${gaokaoCount} + 拓展方向 ${extensionCount}）；关联 ${totalRelatedPoints}/${totalPoints} 点，${totalGextGroups.size} 个 gext 题组 / ${totalBaselineQuestions} 道已有题`);
