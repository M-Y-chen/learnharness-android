#!/usr/bin/env node
/**
 * 读取 jobs/taxonomy.json，校验岗位结构并生成：
 *  - jobs/points/<jobId>.md       岗位画像与题目答案目标卡（写手/验证者/产品使用）
 *  - jobs/TAXONOMY-JOBS.md        12 岗位大类 / 80 岗位的分类与画像总览
 *  - ../JOB-GUIDE.md              岗位优先选岗与刷题指南（顶层入口）
 *  - jobs/batches.json            20 个写作/验证批次（每批 4 个岗位）
 * 用法：node jobs/tools/build-job-docs.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const HERE = path.dirname(fileURLToPath(import.meta.url));
const JOBS = path.resolve(HERE, "..");
const ROOT = path.resolve(JOBS, "..");
const tax = JSON.parse(fs.readFileSync(path.join(JOBS, "taxonomy.json"), "utf8"));
const v2 = JSON.parse(fs.readFileSync(path.join(ROOT, "v2", "taxonomy.json"), "utf8"));
const courseById = new Map();
for (const d of v2.directions) for (const c of d.courses) courseById.set(c.id, { ...c, directionId: d.id, directionTitle: d.title });
const familyById = new Map(tax.families.map((f) => [f.id, f]));
const directionById = new Map(v2.directions.map((d) => [d.id, d]));
const SINGLE_PATTERNS = [
  ["A", "B", "C", "D", "A", "B", "C", "D", "A", "B", "C", "D"],
  ["B", "C", "D", "A", "B", "C", "D", "A", "B", "C", "D", "A"],
  ["C", "D", "A", "B", "C", "D", "A", "B", "C", "D", "A", "B"],
  ["D", "A", "B", "C", "D", "A", "B", "C", "D", "A", "B", "C"],
];
const MULTI_BASE = ["AB", "ACD", "BC", "BCD", "AD", "CD"];
const problems = [];
const jobs = tax.jobs.map((j, index) => {
  const fam = familyById.get(j.familyId);
  const courses = j.mappedCourses.map((id) => courseById.get(id));
  if (!fam) problems.push(`${j.id}: 未知岗位大类 ${j.familyId}`);
  if (courses.some((c) => !c)) problems.push(`${j.id}: 未知映射课程`);
  const dir = directionById.get(j.directionId);
  if (!dir) problems.push(`${j.id}: 未知主方向 ${j.directionId}`);
  return { ...j, index, familyTitle: fam?.title || "", directionTitle: dir?.title || "", courses };
});
if (jobs.length !== 80) problems.push(`岗位数应为 80，实际 ${jobs.length}`);
const byDir = new Map();
for (const j of jobs) byDir.set(j.directionId, (byDir.get(j.directionId) || 0) + 1);
if (byDir.size !== 16 || [...byDir.values()].some((n) => n !== 5)) problems.push(`方向分布应为 16×5，实际 ${JSON.stringify(Object.fromEntries(byDir))}`);

function targetsFor(job) {
  const singles = SINGLE_PATTERNS[job.index % 4];
  const multi = Array.from({ length: 6 }, (_, i) => MULTI_BASE[(job.index + i) % 6]);
  return { singles, multi };
}

// ---- 岗位卡 ----
fs.mkdirSync(path.join(JOBS, "points"), { recursive: true });
for (const j of jobs) {
  const { singles, multi } = targetsFor(j);
  const singleRows = singles.map((a, i) => {
    const n = i + 1;
    return `| ${String(n).padStart(2, "0")} | single/${n <= 6 ? "basic" : "standard"} | ${a} | ${n <= 6 ? "岗位基础概念、工具、流程或规范" : "岗位情境判断、简单计算/分析、异常或服务处理"} |`;
  });
  const multiRows = multi.map((m, i) => `| ${String(13 + i).padStart(2, "0")} | multi/standard | ${m}（${m.length} 项） | 岗位综合知识、流程/规范/安全/服务要点（多选） |`);
  const shortRows = Array.from({ length: 6 }, (_, i) => `| ${String(19 + i).padStart(2, "0")} | short/standard | 参考答案+评分要点 | 岗位流程/案例/计算/沟通/改进（建议覆盖流程、异常、合规、沟通、计算、改进等角度） |`);
  const md = [
    `# ${j.title}`,
    "",
    `> 岗位画像与题目目标卡 · 岗位 ID：\`${j.id}\` · 岗位大类：${j.familyTitle} · 主方向：${j.directionTitle}（\`${j.directionId}\`）`,
    "",
    "## 岗位画像",
    "",
    `- **岗位职责**：${j.description}`,
    `- **别名/常见叫法**：${(j.aliases || []).join("、") || "—"}`,
    `- **核心技能**：${j.skills.join("、")}`,
    `- **证书/准入参考**：${j.certificates.join("、")}`,
    `- **成长路径**：${j.careerPath}`,
    `- **企业笔试常见科目**：岗位专项（业务流程、工具与情景判断）、${j.courses.map((c) => c.title).join("、")}、通用职业能力（言语/数量资料/判断推理）`,
    "",
    "## 关联的 3 门专业课程（每门 6 章，共 72 道章节题）",
    "",
    "| 课程 ID | 课程 | 所属方向 | 章节范围 |",
    "|---|---|---|---|",
    ...j.courses.map((c) => `| \`${c.id}\` | ${c.title} | ${c.directionTitle} | ${c.chapters.map((ch) => ch.title).join("、")} |`),
    "",
    "> 关联课程题来自已核验的 v2 章节题库：`v2/bank/points/<courseId>/<pointId>.json`；写岗位专项题前请先读对应 `v2/courses/<courseId>.md`，避免与章节题重复。",
    "",
    "## 岗位专项题（24 题）结构与答案目标",
    "",
    "文件：`jobs/bank/points/" + j.id + ".json`；题目 ID：`qb-" + j.id + "-NN`；总题量 24（01–06 基础单选、07–12 标准单选、13–18 标准多选、19–24 标准简答）。",
    "",
    "| 题号 | 题型/难度 | 正确项/组合 | 内容建议 |",
    "|---|---|---|---|",
    ...singleRows,
    ...multiRows,
    ...shortRows,
    "",
    "## 出题要求",
    "",
    "- 题目必须**面向本岗位**：优先使用岗位职责、典型工作场景、常用工具/流程、服务对象、安全与合规要求；不要写成通用课程题或别的岗位题。",
    "- 与关联课程题、其他岗位专项题**题干不得重复**；同一岗位内 24 题也需覆盖不同知识点/情境。",
    "- 选择题解析以“正确答案：X。”开头并解释主要干扰项；多选须在题干标注“（多选/多项）”，4 选项 A–D、2–3 个正确项；简答 `reference` 以“参考答案：”开头并含“评分要点：”。",
    "- 全部原创；不出现外部链接、图片、真实品牌/平台、个人隐私、代码围栏、占位符、`§`、禁用组合选项；编程/公式用行内代码或 `$...$` 并正确转义。",
    "- 安全/医疗/电气/汽车/财税/法规/广告/AI 等按岗位实际审慎表述，危险做法只出现在被否定的干扰项中；不写药物剂量/处方/侵入性细节；税率、政策数字如涉及须在题干给出。",
    "- 岗位专项题覆盖面建议：01–06 岗位基础；07–12 岗位情境与简单应用；13–18 多选综合；19–24 简答覆盖流程、异常、合规/安全、沟通服务、计算/数据、改进等维度。",
    "",
    "## 校验与后续",
    "",
    `- 写完后运行 \`node jobs/tools/validate-jobs.mjs --jobs=${j.id}\`，要求 0 error；可加同批岗位一起校验，如 \`--jobs=${j.id},...\`。`,
    "- 负责人生成岗位题包与模拟卷时，会读取本题库 + 3 门关联课程题（72 题）+ 通用能力题（8 题/卷），形成 96 道岗位核心题与 A/B 两套 40 题模拟卷。",
    "- 验证记录：`jobs/reports/verification/" + j.id + ".md`。",
    "",
  ].join("\n");
  fs.writeFileSync(path.join(JOBS, "points", `${j.id}.md`), md, "utf8");
}

// ---- 批次 ----
const firstFour = new Map();
const fifth = new Map();
for (const d of v2.directions) {
  const list = jobs.filter((j) => j.directionId === d.id);
  firstFour.set(d.id, list.slice(0, 4).map((j) => j.id));
  fifth.set(d.id, list[4]?.id);
}
const batches = [];
let bi = 0;
for (const d of v2.directions) {
  bi++;
  batches.push({ batchId: `batch-${String(bi).padStart(2, "0")}`, directionId: d.id, directionTitle: d.title, jobIds: firstFour.get(d.id), kind: "direction" });
}
const leftoverGroups = [
  ["soft", "net", "data", "elec"],
  ["mech", "auto", "acct", "ecom"],
  ["log", "mkt", "nurse", "elder"],
  ["tour", "hotel", "digi", "career"],
];
for (const g of leftoverGroups) {
  bi++;
  batches.push({ batchId: `batch-${String(bi).padStart(2, "0")}`, directionId: "mixed", directionTitle: "跨方向", jobIds: g.map((d) => fifth.get(d)), kind: "leftover" });
}
const seenJobIds = new Set();
for (const b of batches) for (const id of b.jobIds) { if (!id) problems.push(`批次 ${b.batchId} 有空岗位`); if (seenJobIds.has(id)) problems.push(`岗位重复入批：${id}`); seenJobIds.add(id); }
if (seenJobIds.size !== jobs.length) problems.push(`批次覆盖 ${seenJobIds.size}/${jobs.length}`);
fs.writeFileSync(path.join(JOBS, "batches.json"), JSON.stringify({ version: tax.version, generatedAt: tax.generatedAt, batches }, null, 2) + "\n", "utf8");

// ---- TAXONOMY-JOBS.md ----
const lines = [];
lines.push("# 职业教育岗位分类与岗位画像（jobs-1.0）", "");
lines.push("> 日期：2027-01-01 · 岗位优先：12 个岗位大类 / 80 个具体岗位；每个岗位 24 道岗位专项题 + 3 门关联课程（72 题）+ A/B 两套岗位模拟卷（每套 40 题 / 100 分 / 90 分钟）。", "");
lines.push("> 选岗入口见 [../JOB-GUIDE.md](../JOB-GUIDE.md)；岗位专项题库 `bank/points/`、岗位题包 `bank/jobs/`、模拟卷 `mock-papers/`；验证记录 `reports/verification/`。", "");
lines.push("## 岗位大类总览", "");
lines.push("| 岗位大类 | familyId | 岗位数 | 岗位 |", "|---|---|---:|---|");
for (const f of tax.families) {
  const js = jobs.filter((j) => j.familyId === f.id);
  lines.push(`| ${f.title} | \`${f.id}\` | ${js.length} | ${js.map((j) => j.title).join("、")} |`);
}
lines.push("", "## 明细（按岗位大类）", "");
for (const f of tax.families) {
  lines.push(`### ${f.title}（\`${f.id}\`）`, "");
  for (const j of jobs.filter((x) => x.familyId === f.id)) {
    lines.push(`#### ${j.title}（\`${j.id}\`）`, "");
    lines.push(`- **主方向**：${j.directionTitle}（\`${j.directionId}\`）；**别名**：${(j.aliases || []).join("、") || "—"}`);
    lines.push(`- **岗位职责**：${j.description}`);
    lines.push(`- **核心技能**：${j.skills.join("、")}`);
    lines.push(`- **证书/准入参考**：${j.certificates.join("、")}`);
    lines.push(`- **成长路径**：${j.careerPath}`);
    lines.push(`- **关联课程（3 门，72 题）**：${j.courses.map((c) => `${c.title}（\`${c.id}\`）`).join("、")}`);
    lines.push(`- **岗位专项题**：24 题（\`jobs/bank/points/${j.id}.json\`）；**题包**：\`jobs/bank/jobs/${j.id}.json\`；**模拟卷**：\`mock-${j.id.replace(/^job-/, "")}-a.json\` / \`-b.json\``);
    lines.push("");
  }
}
fs.writeFileSync(path.join(JOBS, "TAXONOMY-JOBS.md"), lines.join("\n") + "\n", "utf8");

// ---- JOB-GUIDE.md ----
const guide = [];
guide.push("# 职业教育岗位题库 · 选岗与刷题指南（岗位优先）", "");
guide.push("> 日期：2027-01-01 · 入口原则：**先选岗位，再确定方向/课程/题包/模拟卷**。");
guide.push("> 本指南为职业教育方向岗位题库的顶层导航；技术细节见 [jobs/README.md](jobs/README.md)、[jobs/TAXONOMY-JOBS.md](jobs/TAXONOMY-JOBS.md)；课程章节层见 [SUMMARY-V2.md](SUMMARY-V2.md)；v1/牛客参考层见 [SUMMARY.md](SUMMARY.md)。", "");
guide.push("## 这套岗位题库有什么", "");
guide.push("- **12 个岗位大类 / 80 个具体岗位**（覆盖互联网软件、网络与安全、数据、电子电气、机械汽车、财经税务、商贸电商、物流供应链、健康照护养老、旅游酒店、数字媒体、通用职能）。");
guide.push("- 每个岗位：**岗位画像**（职责/技能/证书/成长路径/笔试科目）+ **24 道岗位专项题** + **3 门关联课程 72 道章节题** + **A/B 两套岗位模拟卷**（每套 40 题 / 100 分 / 90 分钟）。");
guide.push("- 岗位专项题共 **1920 题**；岗位模拟卷共 **160 套**；加上原有 v1/extension/v2 内容，全方向题库共 **3339 道题**。");
 guide.push("- 按岗位实际可练题量：每岗核心题包 **96 道**（岗位专项 24 + 关联课程 72），另加 A/B 两卷通用题 12–16 道（多数岗位两卷通用题不重合，为 16 道；3 个通用题池较小的岗位为 12 道），即每岗可练 **108–112 道不重复题**；模拟卷专业题为岗位专项与关联课程题的重新组合，不额外新增题目。", "");
guide.push("## 怎么选岗位", "");
 guide.push("1. 在下方选岗位大类；2. 找到具体岗位（如“出纳员”“短视频剪辑师”“新能源汽车维修技师”）；3. 打开 `jobs/points/<jobId>.md` 看岗位画像和关联课程；4. 做 `jobs/bank/points/<jobId>.json` 的 24 道岗位专项题；5. 做 `jobs/bank/jobs/<jobId>.json` 中的关联课程题；6. 用 `jobs/mock-papers/mock-<jobSuffix>-a.json` / `-b.json` 进行 40 题 / 100 分 / 90 分钟模拟测试（`jobSuffix` 为 jobId 去掉 `job-` 前缀，如 `job-soft-backend` → `mock-soft-backend-a.json`）。", "");
guide.push("> 程序接入可直接读取 `jobs/job-index.json`（岗位列表、方向、关联课程、题包/模拟卷路径、题量）与 `jobs/job-index.csv`。", "");
for (const f of tax.families) {
  guide.push(`## ${f.title}（${jobs.filter((j) => j.familyId === f.id).length} 个岗位）`, "");
  guide.push("| 岗位 | jobId | 主方向 | 关联课程（3 门） | 岗位专项题 | 模拟卷 |");
  guide.push("|---|---|---|---|---:|---|");
  for (const j of jobs.filter((x) => x.familyId === f.id)) {
    guide.push(`| ${j.title} | \`${j.id}\` | ${j.directionTitle} | ${j.courses.map((c) => c.title).join("、")} | 24 | A/B 两套 |`);
  }
  guide.push("");
}
guide.push("## 文件与命令", "");
guide.push("```text");
guide.push("jobs/");
guide.push("  README.md                       # 岗位题库使用与结构说明");
guide.push("  taxonomy.json                   # 12 大类 / 80 岗位 / 关联课程 / 画像");
guide.push("  TAXONOMY-JOBS.md、batches.json");
guide.push("  points/<jobId>.md               # 80 份岗位画像与答案目标卡");
guide.push("  bank/points/<jobId>.json        # 80 个岗位专项题库（24 题/岗，1920 题）");
guide.push("  bank/jobs/<jobId>.json          # 80 个岗位题包（岗位专项 24 + 关联课程 72）");
 guide.push("  mock-papers/mock-<jobSuffix>-a|b.json # 160 套岗位模拟卷；INDEX.md、SAMPLE-PAPER.md");
guide.push("  job-index.json / job-index.csv  # 岗位索引（供 App/选岗）");
guide.push("  reports/VALIDATION.md、MOCK-VALIDATION.md、verification/<jobId>.md（80 份）、SUMMARY.md");
guide.push("  tools/build-job-docs.mjs、validate-jobs.mjs、build-job-packs.mjs、final-audit-jobs.mjs");
guide.push("```");
guide.push("");
guide.push("```powershell");
guide.push("# 单岗位/单批校验");
guide.push("node jobs/tools/validate-jobs.mjs --jobs=job-soft-backend,job-soft-frontend");
guide.push("# 全量校验 + 汇总");
guide.push("node jobs/tools/validate-jobs.mjs --write-report --write-cluster");
guide.push("# 生成岗位题包、索引、160 套模拟卷");
guide.push("node jobs/tools/build-job-packs.mjs");
guide.push("# 总审计");
guide.push("node jobs/tools/final-audit-jobs.mjs");
guide.push("```");
guide.push("");
guide.push("## 与其他层的关系", "");
guide.push("- **岗位层（本目录 `jobs/`）**：第一入口；按岗位选方向/课程/题包/模拟卷。");
guide.push("- **专业章节层（`v2/`）**：16 方向 / 48 课程 / 288 章节 / 1152 题，是岗位题包中“关联课程 72 题”的来源。");
guide.push("- **通识扩展层（`extension/`）**：8 大类 / 48 点 / 192 题；其通用职业能力题进入模拟卷“通用部分”。");
guide.push("- **v1 种子层（`voc-*/`）**：6 星系 / 25 点 / 75 题，保持仓库原契约。");
guide.push("");
fs.writeFileSync(path.join(ROOT, "JOB-GUIDE.md"), guide.join("\n") + "\n", "utf8");

if (problems.length) {
  console.error("岗位分类问题：");
  for (const p of problems) console.error("- " + p);
  process.exitCode = 1;
} else {
  console.log(`OK：${jobs.length} 岗位 / ${tax.families.length} 大类 / ${batches.length} 批次；已生成 80 份岗位卡、TAXONOMY-JOBS.md、JOB-GUIDE.md、batches.json`);
}
