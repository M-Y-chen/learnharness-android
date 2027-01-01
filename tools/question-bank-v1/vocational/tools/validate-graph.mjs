#!/usr/bin/env node
/**
 * 职业教育知识网络关系图校验器（第一阶段：361 个知识节点）。
 *
 * 用法：
 *   node tools/validate-graph.mjs
 *   node tools/validate-graph.mjs --write-report
 *   node tools/validate-graph.mjs --graph=graph/relations.json --write-report --report=reports/GRAPH-VALIDATION.md
 *
 * 适配自 university/restructure/tools/validate-graph.mjs，并按
 * RELATION-GRAPH-HANDOFF.md §3.5 / §5.1 增强：
 *  - 节点来源为 graph/nodes.json（361 个：25 v1 + 48 extension + 288 v2，禁止 job-* 等）；
 *  - 边六字段必填（from/to/type/strength/source/note），note 非空且非敷衍词；
 *  - 检查枚举、字段白名单、端点存在、自环、对称边 from<to、重复边、prerequisite 无环；
 *  - 全量覆盖 361/361（无孤立点）、整图 1 个连通分量、largestComponent=361；
 *  - 重算 stats（byType/strength/source/crossCourse/crossDirection/multiTypePairs/components/largestComponent/warnings）并与文件比对。
 * 只读图/节点/类型文件；仅在 --write-report 时写 reports/GRAPH-VALIDATION.md。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const fullGraph = path.join(planDir, "graph", "relations.json");

const EXPECTED_NODES = 361;
const EXPECTED_LAYERS = { v1: 25, extension: 48, v2: 288 };
const FORBIDDEN_PREFIXES = ["job-", "jfine-", "gks-", "gext-", "jext-", "uni-", "kaoyan-"];
const ALLOWED_TYPES = ["prerequisite", "related", "contrast", "appliesTo"];
const ALLOWED_STRENGTHS = ["strong", "medium", "weak"];
const ALLOWED_SOURCES = ["editorial", "legacy-related", "derived"];
const ALLOWED_EDGE_FIELDS = ["from", "to", "type", "strength", "source", "note"];
const ALLOWED_TOP_FIELDS = ["schemaVersion", "generatedAt", "status", "description", "nodeSource", "relationTypes", "stats", "edges"];
const ALLOWED_STATS_FIELDS = ["nodes", "edges", "byType", "strength", "source", "crossCourse", "crossDirection", "multiTypePairs", "components", "largestComponent", "warnings"];
const LAZY_NOTES = new Set(["相关", "先修", "对比", "应用", "相关。", "先修。", "对比。", "应用。", "同上", "略", "见上", "待补", "待补充"]);

let graphArg = null;
let writeReport = false;
let reportArg = null;
for (const arg of process.argv.slice(2)) {
  if (arg === "--write-report") writeReport = true;
  else if (arg.startsWith("--graph=")) graphArg = arg.slice("--graph=".length);
  else if (arg.startsWith("--report=")) reportArg = arg.slice("--report=".length);
  else if (!arg.startsWith("--")) graphArg = arg;
}
const graphPath = graphArg ? path.resolve(process.cwd(), graphArg) : fullGraph;
const graphDir = path.dirname(graphPath);

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);

function readJson(p, label) {
  try {
    return JSON.parse(fs.readFileSync(p, "utf8"));
  } catch (e) {
    console.error(`无法读取${label}：${p}\n${e.message}`);
    process.exit(2);
  }
}

const graph = readJson(graphPath, "关系图");
if (!graph || typeof graph !== "object" || Array.isArray(graph)) {
  console.error("校验失败：关系图顶层必须是对象");
  process.exit(2);
}
for (const k of Object.keys(graph)) {
  if (!ALLOWED_TOP_FIELDS.includes(k)) err(`关系图顶层不支持的字段：${k}`);
}
if (graph.schemaVersion !== "1.0") err(`关系图 schemaVersion 必须为 "1.0"（实际 ${String(graph.schemaVersion)}）`);
if (typeof graph.generatedAt !== "string" || !/^\d{4}-\d{2}-\d{2}$/.test(graph.generatedAt)) err("关系图 generatedAt 必须为 YYYY-MM-DD");
if (graph.status !== "full") err(`关系图 status 必须为 "full"（本阶段全量，实际 ${String(graph.status)}）`);
if (typeof graph.description !== "string" || !graph.description.trim()) err("关系图缺少非空 description");
if (graph.nodeSource !== "nodes.json") err(`关系图 nodeSource 必须为 "nodes.json"（实际 ${String(graph.nodeSource)}）`);
if (graph.relationTypes !== "relation-types.json") err(`关系图 relationTypes 必须为 "relation-types.json"（实际 ${String(graph.relationTypes)}）`);
if (!Array.isArray(graph.edges)) {
  err("关系图缺少 edges 数组");
  console.error("校验失败：关系图缺少 edges 数组");
  process.exit(1);
}

// ---- 关系类型注册表 ----
const registryPath = path.resolve(graphDir, graph.relationTypes || "relation-types.json");
const registry = readJson(registryPath, "关系类型注册表");
const typeById = new Map();
for (const t of registry.types || []) {
  if (!t.id) { err("关系类型缺少 id"); continue; }
  if (typeById.has(t.id)) err(`关系类型重复：${t.id}`);
  typeById.set(t.id, t);
  if (!ALLOWED_TYPES.includes(t.id)) warn(`注册表包含本校验器未内置处理的新类型：${t.id}（请同步更新校验器/查询代码）`);
  if (!["directed", "undirected"].includes(t.direction)) err(`关系类型 ${t.id} 的 direction 必须为 directed/undirected`);
  if (typeof t.symmetric !== "boolean") err(`关系类型 ${t.id} 缺少布尔型 symmetric`);
  if (typeof t.acyclic !== "boolean") err(`关系类型 ${t.id} 缺少布尔型 acyclic`);
}
if (typeById.size === 0) err("关系类型注册表为空");

// ---- 只读节点清单 graph/nodes.json ----
const nodeSourcePath = path.resolve(graphDir, graph.nodeSource || "nodes.json");
const nodesDoc = readJson(nodeSourcePath, "职教节点清单");
const NODE_TOP_FIELDS = ["schemaVersion", "generatedAt", "stageId", "description", "grouping", "sources", "directions"];
for (const k of Object.keys(nodesDoc)) if (!NODE_TOP_FIELDS.includes(k)) err(`nodes.json 顶层不支持的字段：${k}`);
if (nodesDoc.schemaVersion !== "1.0") err('nodes.json schemaVersion 必须为 "1.0"');
if (nodesDoc.generatedAt !== "2027-01-01") err('nodes.json generatedAt 应为 "2027-01-01"');
if (nodesDoc.stageId !== "vocational") err('nodes.json stageId 必须为 "vocational"');
if (typeof nodesDoc.description !== "string" || !nodesDoc.description.trim()) err("nodes.json 缺少 description");
if (typeof nodesDoc.grouping !== "string" || !nodesDoc.grouping.trim()) err("nodes.json 缺少 grouping");
if (!Array.isArray(nodesDoc.sources)) err("nodes.json 缺少 sources 数组");
if (!Array.isArray(nodesDoc.directions)) err("nodes.json 缺少 directions 数组");

const nodes = new Map();
if (Array.isArray(nodesDoc.directions)) {
  for (const d of nodesDoc.directions) {
    if (!d || typeof d !== "object") { err("nodes.json directions 存在非对象项"); continue; }
    if (typeof d.id !== "string" || !d.id) err("nodes.json direction 缺少 id");
    if (typeof d.title !== "string" || !d.title) err(`nodes.json direction ${d.id || "?"} 缺少 title`);
    for (const c of d.courses || []) {
      if (!c || typeof c !== "object") { err(`nodes.json direction ${d.id} 存在非对象 course`); continue; }
      if (typeof c.id !== "string" || !c.id) err(`nodes.json direction ${d.id} 存在 course 缺少 id`);
      if (typeof c.title !== "string" || !c.title) err(`nodes.json course ${c.id || "?"} 缺少 title`);
      if (!Array.isArray(c.chapters)) err(`nodes.json course ${c.id || "?"} 缺少 chapters 数组`);
      for (const ch of c.chapters || []) {
        if (!ch || typeof ch !== "object") { err(`nodes.json course ${c.id} 存在非对象 chapter`); continue; }
        if (!Number.isInteger(ch.no)) err(`nodes.json course ${c.id} 的 chapter 缺少整数 no`);
        if (typeof ch.title !== "string" || !ch.title) err(`nodes.json course ${c.id} 第 ${ch.no} 章缺少 title`);
        if (!Array.isArray(ch.points)) err(`nodes.json course ${c.id} 第 ${ch.no} 章缺少 points 数组`);
        for (const p of ch.points || []) {
          if (!p || typeof p !== "object") { err(`nodes.json course ${c.id} 存在非对象 point`); continue; }
          if (typeof p.id !== "string" || !p.id.trim()) { err(`nodes.json course ${c.id} 存在 point 缺少 id`); continue; }
          if (typeof p.title !== "string" || !p.title.trim()) err(`nodes.json 节点 ${p.id} 缺少 title`);
          if (!["v1", "extension", "v2"].includes(p.layer)) err(`nodes.json 节点 ${p.id} 的 layer 必须为 v1/extension/v2（实际 ${String(p.layer)}）`);
          if (typeof p.sourceFile !== "string" || !p.sourceFile.trim()) err(`nodes.json 节点 ${p.id} 缺少 sourceFile`);
          else if (!fs.existsSync(path.join(planDir, p.sourceFile))) err(`nodes.json 节点 ${p.id} 的 sourceFile 不存在：${p.sourceFile}`);
          for (const prefix of FORBIDDEN_PREFIXES) if (p.id.startsWith(prefix)) err(`nodes.json 不允许出现 ${prefix} 前缀节点：${p.id}`);
          if (nodes.has(p.id)) err(`nodes.json 节点 ID 重复：${p.id}`);
          nodes.set(p.id, {
            id: p.id, title: p.title, layer: p.layer, sourceFile: p.sourceFile,
            directionId: d.id, directionTitle: d.title,
            courseId: c.id, courseTitle: c.title,
            chapterNo: ch.no, chapterTitle: ch.title,
          });
        }
      }
    }
  }
}
if (nodes.size === 0) err("没有读取到任何知识节点");
if (nodes.size !== EXPECTED_NODES) err(`节点数必须为 ${EXPECTED_NODES}，实际 ${nodes.size}`);
for (const [layer, expected] of Object.entries(EXPECTED_LAYERS)) {
  const actual = [...nodes.values()].filter((n) => n.layer === layer).length;
  if (actual !== expected) err(`节点层 ${layer} 数量应为 ${expected}，实际 ${actual}`);
}
if (Array.isArray(nodesDoc.sources)) {
  const sum = nodesDoc.sources.reduce((s, x) => s + (Number.isInteger(x.nodes) ? x.nodes : 0), 0);
  if (sum !== nodes.size) err(`nodes.json sources[].nodes 之和 ${sum} ≠ 节点数 ${nodes.size}`);
  for (const layer of Object.keys(EXPECTED_LAYERS)) {
    const src = nodesDoc.sources.find((x) => x.layer === layer);
    if (!src) err(`nodes.json sources 缺少 layer=${layer}`);
    else if (src.nodes !== EXPECTED_LAYERS[layer]) err(`nodes.json sources ${layer} 的 nodes 应为 ${EXPECTED_LAYERS[layer]}，实际 ${src.nodes}`);
  }
}

// ---- 校验边 ----
const nodeTitles = new Map([...nodes.values()].map((n) => [n.id, n.title]));
const edgeKeys = new Map();
const pairTypes = new Map();
const byType = new Map(ALLOWED_TYPES.map((t) => [t, 0]));
const strengthCount = new Map(ALLOWED_STRENGTHS.map((s) => [s, 0]));
const sourceCount = new Map(ALLOWED_SOURCES.map((s) => [s, 0]));
const touched = new Set();
const undirectedAdj = new Map();
let crossCourse = 0;
let crossDirection = 0;
let selfLoop = 0;
let missingNote = 0;
let nameNote = 0;

graph.edges.forEach((e, i) => {
  const where = `edges[${i}]`;
  if (!e || typeof e !== "object" || Array.isArray(e)) { err(`${where}: 边必须是对象`); return; }
  for (const k of Object.keys(e)) if (!ALLOWED_EDGE_FIELDS.includes(k)) err(`${where}: 不支持的字段 ${k}`);
  for (const k of ALLOWED_EDGE_FIELDS) if (e[k] === undefined || e[k] === null || e[k] === "") err(`${where}: 缺少必填字段 ${k}`);
  if (typeof e.type !== "string" || !e.type) { err(`${where}: 缺少 type`); return; }
  const rt = typeById.get(e.type);
  if (!rt) { err(`${where}: 未知关系类型 ${e.type}`); return; }
  if (typeof e.from !== "string" || !e.from) { err(`${where}: from 必须为非空字符串`); return; }
  if (typeof e.to !== "string" || !e.to) { err(`${where}: to 必须为非空字符串`); return; }
  if (e.from === e.to) { selfLoop++; err(`${where}: 不允许自环（${e.from}）`); }
  if (!nodes.has(e.from)) err(`${where}: from 端点不存在：${e.from}`);
  if (!nodes.has(e.to)) err(`${where}: to 端点不存在：${e.to}`);
  if (!ALLOWED_STRENGTHS.includes(e.strength)) err(`${where}: strength 必须为 strong/medium/weak（实际 ${String(e.strength)}）`);
  else strengthCount.set(e.strength, strengthCount.get(e.strength) + 1);
  if (!ALLOWED_SOURCES.includes(e.source)) err(`${where}: source 必须为 editorial/legacy-related/derived（实际 ${String(e.source)}）`);
  else sourceCount.set(e.source, sourceCount.get(e.source) + 1);
  if (typeof e.note !== "string" || !e.note.trim()) {
    missingNote++;
    err(`${where}: note 必须为非空字符串`);
  } else if (e.note.trim().length < 6) {
    err(`${where}: note 过短（${e.note.trim().length} 字符），应说明关系依据（≥6 字符）`);
  } else if (LAZY_NOTES.has(e.note.trim())) {
    err(`${where}: note 属于敷衍词（${e.note.trim()}），必须写关系依据`);
  } else if (e.from && e.to && (e.note.trim() === nodeTitles.get(e.from) || e.note.trim() === nodeTitles.get(e.to))) {
    nameNote++;
    err(`${where}: note 不能只复述端点标题`);
  }
  if (rt.symmetric && !(e.from < e.to)) {
    err(`${where}: 对称关系 ${e.type} 必须按字典序存为 from < to（当前 ${e.from} / ${e.to}）`);
  }
  const canonicalFrom = rt.symmetric && e.from > e.to ? e.to : e.from;
  const canonicalTo = rt.symmetric && e.from > e.to ? e.from : e.to;
  const key = `${e.type}|${canonicalFrom}|${canonicalTo}`;
  if (edgeKeys.has(key)) err(`${where}: 重复边 ${key}（首次出现于 edges[${edgeKeys.get(key).index}]）`);
  else edgeKeys.set(key, { index: i, edge: e });
  const pairKey = canonicalFrom < canonicalTo ? `${canonicalFrom}|${canonicalTo}` : `${canonicalTo}|${canonicalFrom}`;
  if (!pairTypes.has(pairKey)) pairTypes.set(pairKey, new Set());
  pairTypes.get(pairKey).add(e.type);
  byType.set(e.type, (byType.get(e.type) || 0) + 1);
  touched.add(e.from);
  touched.add(e.to);
  if (nodes.has(e.from) && nodes.has(e.to)) {
    const a = nodes.get(e.from), b = nodes.get(e.to);
    if (a.courseId !== b.courseId) crossCourse++;
    if (a.directionId !== b.directionId) crossDirection++;
  }
  // 无向邻接（全类型）用于连通分量
  if (e.from && e.to && e.from !== e.to) {
    if (!undirectedAdj.has(e.from)) undirectedAdj.set(e.from, new Set());
    if (!undirectedAdj.has(e.to)) undirectedAdj.set(e.to, new Set());
    undirectedAdj.get(e.from).add(e.to);
    undirectedAdj.get(e.to).add(e.from);
  }
});

// 同对多关系（允许但须逐对确认；本阶段目标为 0）
const multiTypePairs = [...pairTypes.entries()].filter(([, s]) => s.size > 1);
if (multiTypePairs.length) {
  warn(`同一对知识点存在多种关系（允许但需逐对确认；共 ${multiTypePairs.length} 对）：${multiTypePairs.map(([k, s]) => `${k} → ${[...s].join("+")}`).join("；")}`);
}

// 先修环检测
function findCycle(edgeList) {
  const adj = new Map();
  for (const e of edgeList) {
    if (!adj.has(e.from)) adj.set(e.from, []);
    adj.get(e.from).push(e.to);
  }
  const state = new Map();
  const stack = [];
  function dfs(v) {
    state.set(v, 1);
    stack.push(v);
    for (const w of adj.get(v) || []) {
      if (state.get(w) === 1) {
        const idx = stack.indexOf(w);
        return [...stack.slice(idx), w];
      }
      if (!state.get(w)) {
        const found = dfs(w);
        if (found) return found;
      }
    }
    stack.pop();
    state.set(v, 2);
    return null;
  }
  for (const v of adj.keys()) if (!state.get(v)) { const found = dfs(v); if (found) return found; }
  return null;
}
for (const rt of typeById.values()) {
  if (!rt.acyclic) continue;
  const cycle = findCycle(graph.edges.filter((e) => e && e.type === rt.id));
  if (cycle) err(`关系类型 ${rt.id} 要求无环，但发现环：${cycle.join(" → ")}`);
}

// 连通分量（无向，全部边）
const componentSizes = [];
const visited = new Set();
for (const id of nodes.keys()) {
  if (visited.has(id)) continue;
  const queue = [id];
  visited.add(id);
  let size = 0;
  while (queue.length) {
    const v = queue.shift();
    size++;
    for (const w of undirectedAdj.get(v) || []) {
      if (!visited.has(w)) { visited.add(w); queue.push(w); }
    }
  }
  componentSizes.push(size);
}
componentSizes.sort((a, b) => b - a);
const components = componentSizes.length;
const largestComponent = componentSizes[0] || 0;
if (components !== 1) err(`整图必须为 1 个连通分量，实际 ${components} 个（各分量节点数：${componentSizes.join("、")}）`);
if (largestComponent !== nodes.size) err(`最大连通分量应覆盖全部 ${nodes.size} 个节点，实际 ${largestComponent}`);
if (components === 1 && largestComponent === nodes.size) { /* ok */ }

const isolatedNodes = [...nodes.keys()].filter((id) => !touched.has(id));
for (const id of isolatedNodes) err(`全量图存在未覆盖节点：${id} ${nodes.get(id)?.title || ""}`);

// ---- stats 重算与比对 ----
const stats = {
  nodes: nodes.size,
  edges: graph.edges.length,
  byType: Object.fromEntries(ALLOWED_TYPES.map((t) => [t, byType.get(t) || 0])),
  strength: Object.fromEntries(ALLOWED_STRENGTHS.map((s) => [s, strengthCount.get(s) || 0])),
  source: Object.fromEntries(ALLOWED_SOURCES.map((s) => [s, sourceCount.get(s) || 0])),
  crossCourse,
  crossDirection,
  multiTypePairs: multiTypePairs.length,
  components,
  largestComponent,
  warnings: warnings.length,
};
const claimed = graph.stats;
if (!claimed || typeof claimed !== "object" || Array.isArray(claimed)) {
  err("关系图缺少 stats 对象");
} else {
  for (const k of Object.keys(claimed)) if (!ALLOWED_STATS_FIELDS.includes(k)) err(`stats 含未知字段：${k}`);
  for (const k of ALLOWED_STATS_FIELDS) if (claimed[k] === undefined) err(`stats 缺少字段：${k}`);
  const flatEqual = (a, b) => JSON.stringify(a) === JSON.stringify(b);
  for (const k of ["nodes", "edges", "crossCourse", "crossDirection", "multiTypePairs", "components", "largestComponent", "warnings"]) {
    if (claimed[k] !== stats[k]) err(`stats.${k} 与实测不一致：文件 ${JSON.stringify(claimed[k])} / 实测 ${JSON.stringify(stats[k])}`);
  }
  for (const k of ["byType", "strength", "source"]) {
    if (!flatEqual(claimed[k], stats[k])) err(`stats.${k} 与实测不一致：文件 ${JSON.stringify(claimed[k])} / 实测 ${JSON.stringify(stats[k])}`);
  }
}

// ---- 报告 ----
const rel = (p) => path.relative(planDir, p).replaceAll("\\", "/");
const layerCounts = Object.fromEntries(Object.keys(EXPECTED_LAYERS).map((l) => [l, [...nodes.values()].filter((n) => n.layer === l).length]));
const directionRows = [];
for (const d of nodesDoc.directions || []) {
  const ids = d.courses.flatMap((c) => c.chapters.flatMap((ch) => ch.points.map((p) => p.id)));
  const layer = (l) => ids.filter((id) => nodes.get(id)?.layer === l).length;
  directionRows.push(`| ${d.id} | ${d.title} | ${d.courses.length} | v1 ${layer("v1")} / ext ${layer("extension")} / v2 ${layer("v2")} |`);
}

const report = [];
report.push("# 职业教育知识网络校验报告");
report.push("");
report.push(`- 图文件：\`${rel(graphPath)}\``);
report.push(`- 节点来源：\`${rel(nodeSourcePath)}\`（只读节点清单；节点权威来源仍为现有题库/分类文件）`);
report.push(`- 关系类型：\`${rel(registryPath)}\``);
report.push(`- 结论：**${errors.length ? "FAIL" : "PASS"}**（error ${errors.length} / warning ${warnings.length}）`);
report.push(`- 节点：${nodes.size} 个（v1 ${layerCounts.v1} / extension ${layerCounts.extension} / v2 ${layerCounts.v2}）；本图涉及节点 ${touched.size} 个（${((touched.size / nodes.size) * 100).toFixed(1)}%）；边 ${graph.edges.length} 条`);
report.push(`- 未覆盖节点：${isolatedNodes.length} 个${isolatedNodes.length ? `（${isolatedNodes.slice(0, 10).join("、")}${isolatedNodes.length > 10 ? " …" : ""}）` : ""}`);
report.push(`- 图状态：\`${graph.status}\`；${graph.description || ""}`);
report.push(`- 节点数校验：${nodes.size}/${EXPECTED_NODES}；stats 与实测：${errors.some((e) => e.startsWith("stats")) ? "不一致" : "一致"}`);
report.push("");
report.push("## 关系类型统计");
report.push("");
report.push("| 类型 | 中文 | 方向 | 边数 |");
report.push("|---|---|---|---:|");
for (const [id, rt] of typeById) report.push(`| \`${id}\` | ${rt.label || ""} | ${rt.direction} | ${byType.get(id) || 0} |`);
report.push("");
report.push("## 强度与来源分布");
report.push("");
report.push(`- 强度：strong ${strengthCount.get("strong")} / medium ${strengthCount.get("medium")} / weak ${strengthCount.get("weak")}`);
report.push(`- 来源：editorial ${sourceCount.get("editorial")} / legacy-related ${sourceCount.get("legacy-related")} / derived ${sourceCount.get("derived")}`);
report.push(`- 跨课程边：${crossCourse} 条；跨方向边：${crossDirection} 条；`);
report.push(`- 无向连通分量：${components} 个；最大分量：${largestComponent} 个节点；`);
report.push(`- 同一对节点存在多种关系的对数：${multiTypePairs.length} 对${multiTypePairs.length ? `（${multiTypePairs.map(([k, s]) => `${k} → ${[...s].join("+")}`).join("；")}）` : ""}。`);
report.push("");
report.push("## 节点分组");
report.push("");
report.push("| 方向 id | 方向 | 课程数 | 节点层构成 |");
report.push("|---|---|---:|---|");
report.push(...directionRows);
report.push("");
report.push("## 已执行的校验");
report.push("");
report.push(`- 关系图顶层字段白名单（${ALLOWED_TOP_FIELDS.join(" / ")}）、必填项、schemaVersion=1.0、status=full、generatedAt、nodeSource=nodes.json、relationTypes=relation-types.json；`);
report.push(`- 节点清单：阶段 vocational、361 个节点（v1 25 + extension 48 + v2 288）、ID 唯一、标题非空、layer/sourceFile 齐全、sourceFile 存在、无 job-*/jfine-*/gks-* 等越界前缀、sources 计数与节点数一致；`);
report.push("- 关系类型必须来自注册表；from/to 必须是 nodes.json 中的已知节点；不允许自环；");
report.push("- 对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；不同关系类型允许共存（本图目标为 0 对同对多关系）；");
report.push("- 边字段白名单（from/to/type/strength/source/note）且六项必填；strength/source 受控枚举；note 非空、≥6 字符、非敷衍词、不复述端点标题；");
report.push("- 注册表中 acyclic=true 的关系做有向环检测；");
report.push("- 全量图要求 361 个节点全部至少出现一次（无孤立点）；整图按无向计算必须为 1 个连通分量且 largestComponent=361；");
report.push("- 重算并比对 stats：nodes、edges、byType、strength、source、crossCourse、crossDirection、multiTypePairs、components、largestComponent、warnings；");
report.push("- 节点数校验：361/361；");
report.push("");
report.push("## 错误");
report.push("");
if (errors.length) report.push(...errors.map((x) => `- ${x}`), ""); else report.push("无。", "");
report.push("## 提示");
report.push("");
if (warnings.length) report.push(...warnings.map((x) => `- ${x}`), ""); else report.push("无。", "");
report.push("## 说明");
report.push("");
report.push("- 本校验只验证结构、端点、方向、无环、覆盖、连通与 stats 一致性，不判断每条关系在学科上是否成立；语义正确性由独立 QA 依据 `GRAPH-QA.md` 复核。");
report.push("- 本图为第一阶段 361 个知识节点（v1 25 + extension 48 + v2 288）；80 个 `job-*` 岗位节点不纳入节点清单、不作边端点（岗位层独立；如需岗位边须另行审批新类型）。");
report.push("- `nodes.json` 为只读镜像，节点权威来源仍是 `voc-*/bank/points/*.json`、`extension/taxonomy.json`、`v2/taxonomy.json`；本次未修改节点源、题目、范围卡或 taxonomy。");
report.push("- 既有数据问题：`extension` 的 `v1Links` 存在断链 `ext-tourism-study-tour → voc-tourism-safety`（目标不存在）；按规范只记录不修复，未创建 `voc-tourism-safety` 节点或边，`ext-tourism-study-tour` 仍按内容与真实存在节点建边。");
report.push("");

const reportPath = reportArg ? path.resolve(process.cwd(), reportArg) : path.join(planDir, "reports", "GRAPH-VALIDATION.md");
if (writeReport) {
  fs.mkdirSync(path.dirname(reportPath), { recursive: true });
  fs.writeFileSync(reportPath, report.join("\n") + "\n", "utf8");
}

console.log(`职教知识网络：${errors.length ? "FAIL" : "PASS"}；${nodes.size} 个节点（v1 ${layerCounts.v1} / ext ${layerCounts.extension} / v2 ${layerCounts.v2}）；本图涉及 ${touched.size} 个；边 ${graph.edges.length} 条；跨课程边 ${crossCourse} 条；跨方向边 ${crossDirection} 条；连通分量 ${components}（最大 ${largestComponent}）；error ${errors.length} / warning ${warnings.length}`);
for (const [id, rt] of typeById) console.log(`  ${id}: ${byType.get(id) || 0} 条`);
console.log(`  strength: strong ${strengthCount.get("strong")} / medium ${strengthCount.get("medium")} / weak ${strengthCount.get("weak")}`);
console.log(`  source: editorial ${sourceCount.get("editorial")} / legacy-related ${sourceCount.get("legacy-related")} / derived ${sourceCount.get("derived")}`);
if (warnings.length) for (const w of warnings) console.log("提示：" + w);
if (errors.length) {
  for (const e of errors.slice(0, 80)) console.log("错误：" + e);
  if (errors.length > 80) console.log(`…其余 ${errors.length - 80} 条`);
  process.exit(1);
}
if (writeReport) console.log(`报告已写入：${rel(reportPath)}`);
