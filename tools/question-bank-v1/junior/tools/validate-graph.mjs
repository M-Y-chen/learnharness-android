#!/usr/bin/env node
/**
 * 初中知识网络关系图校验器（第一阶段：169 个有题锚点）。
 *
 * 用法：
 *   node tools/validate-graph.mjs
 *   node tools/validate-graph.mjs --write-report
 *   node tools/validate-graph.mjs --graph=graph/relations.json --write-report
 *   node tools/validate-graph.mjs --report=reports/GRAPH-VALIDATION.md --write-report
 *
 * 校验：节点清单与节点数；边的字段白名单/类型/端点/枚举/note/对称规范化/重复；
 * prerequisite 无环；全量覆盖；无向连通分量；跨课程/跨方向；同对多关系提示；
 * stats 与实际重算一致。只读图文件；仅在 --write-report 时写报告。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const defaultGraph = path.join(planDir, "graph", "relations.json");

let graphArg = null;
let writeReport = false;
let reportArg = null;
for (const arg of process.argv.slice(2)) {
  if (arg === "--write-report") writeReport = true;
  else if (arg.startsWith("--graph=")) graphArg = arg.slice("--graph=".length);
  else if (arg.startsWith("--report=")) reportArg = arg.slice("--report=".length);
  else if (!arg.startsWith("--")) graphArg = arg;
}
const graphPath = graphArg ? path.resolve(process.cwd(), graphArg) : defaultGraph;
const graphDir = path.dirname(graphPath);

const EXPECTED_NODE_COUNT = 169;
const FORBIDDEN_PREFIXES = ["jfine-", "gks-", "gext-", "v2-", "job-", "voc-", "ext-"];
const ALLOWED_STRENGTHS = new Set(["strong", "medium", "weak"]);
const ALLOWED_SOURCES = new Set(["editorial", "legacy-related", "derived"]);
const ALLOWED_EDGE_FIELDS = ["from", "to", "type", "strength", "source", "note"];
const ALLOWED_TOP_FIELDS = ["schemaVersion", "generatedAt", "status", "description", "nodeSource", "relationTypes", "stats", "edges"];
const REQUIRED_STATS_KEYS = ["nodes", "edges", "byType", "strength", "source", "crossCourse", "crossDirection", "multiTypePairs", "components", "largestComponent", "warnings"];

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

// ---------- 关系图文件 ----------
const graph = readJson(graphPath, "关系图");
if (!graph.schemaVersion) err("关系图缺少 schemaVersion");
if (!Array.isArray(graph.edges)) {
  err("关系图缺少 edges 数组");
  console.error("校验失败：关系图缺少 edges 数组");
  process.exit(1);
}
for (const k of Object.keys(graph)) if (!ALLOWED_TOP_FIELDS.includes(k)) err(`关系图顶层有未知字段：${k}`);
for (const k of ALLOWED_TOP_FIELDS) if (!(k in graph)) err(`关系图缺少顶层字段：${k}`);
if (graph.schemaVersion !== "1.0") err(`schemaVersion 应为 "1.0"，实际为 ${String(graph.schemaVersion)}`);
if (graph.status !== "full") err(`status 应为 "full"，实际为 ${String(graph.status)}`);
if (typeof graph.generatedAt !== "string" || !/^\d{4}-\d{2}-\d{2}/.test(graph.generatedAt)) err("generatedAt 应为 ISO 日期字符串");
if (typeof graph.description !== "string" || graph.description.trim().length < 10) err("description 应为非空说明（≥10 字符）");
if (graph.nodeSource !== "nodes.json") err(`nodeSource 应为 "nodes.json"，实际为 ${String(graph.nodeSource)}`);
if (graph.relationTypes !== "relation-types.json") err(`relationTypes 应为 "relation-types.json"，实际为 ${String(graph.relationTypes)}`);

const registryPath = path.resolve(graphDir, graph.relationTypes || "relation-types.json");
const registry = readJson(registryPath, "关系类型注册表");
const typeById = new Map();
for (const t of registry.types || []) {
  if (!t.id) err("关系类型缺少 id");
  if (typeById.has(t.id)) err(`关系类型重复：${t.id}`);
  typeById.set(t.id, t);
  if (!["directed", "undirected"].includes(t.direction)) err(`关系类型 ${t.id} 的 direction 必须为 directed/undirected`);
  if (typeof t.symmetric !== "boolean") err(`关系类型 ${t.id} 缺少布尔型 symmetric`);
  if (typeof t.acyclic !== "boolean") err(`关系类型 ${t.id} 缺少布尔型 acyclic`);
}
if (typeById.size === 0) err("关系类型注册表为空");
const expectedTypes = ["prerequisite", "related", "contrast", "appliesTo"];
for (const t of expectedTypes) if (!typeById.has(t)) err(`关系类型注册表缺少必需类型：${t}`);
for (const t of typeById.keys()) if (!expectedTypes.includes(t)) err(`关系类型注册表含未批准类型：${t}`);

// ---------- 节点清单 ----------
const nodeSourcePath = path.resolve(graphDir, graph.nodeSource || "nodes.json");
const nodeSource = readJson(nodeSourcePath, "节点清单");
if (nodeSource.schemaVersion !== "1.0") err(`nodes.json schemaVersion 应为 "1.0"`);
if (nodeSource.stageId !== "junior") err(`nodes.json stageId 应为 "junior"`);
if (!Array.isArray(nodeSource.directions)) err("节点清单缺少 directions");
for (const k of ["schemaVersion", "generatedAt", "stageId", "description", "grouping", "sources", "directions"]) {
  if (!(k in nodeSource)) err(`nodes.json 缺少字段：${k}`);
}

const nodes = new Map();
const layerCount = new Map();
const directionIds = new Set();
const courseIds = new Set();
const sourceCache = new Map();
const extTitleMap = new Map();
const extTaxPath = path.join(planDir, "extension", "taxonomy.json");
if (fs.existsSync(extTaxPath)) {
  const extTax = readJson(extTaxPath, "扩展分类");
  for (const c of extTax.categories || []) for (const p of c.points || []) extTitleMap.set(p.id, p.title);
}
const qbRoot = path.resolve(planDir, "..");

for (const d of nodeSource.directions || []) {
  if (!d.id || !d.title) err("节点清单方向缺少 id/title");
  if (directionIds.has(d.id)) err(`方向 ID 重复：${d.id}`);
  directionIds.add(d.id);
  for (const c of d.courses || []) {
    if (!c.id || !c.title) err(`方向 ${d.id} 的课程缺少 id/title`);
    if (courseIds.has(c.id)) err(`课程 ID 重复：${c.id}`);
    courseIds.add(c.id);
    for (const ch of c.chapters || []) {
      for (const p of ch.points || []) {
        if (!p || typeof p !== "object") {
          err(`方向 ${d.id}/${c.id} 含非对象节点`);
          continue;
        }
        if (typeof p.id !== "string" || !p.id) err(`方向 ${d.id}/${c.id} 有节点缺少 id`);
        if (typeof p.title !== "string" || !p.title.trim()) err(`节点 ${p.id} 缺少 title`);
        if (nodes.has(p.id)) err(`节点 ID 重复：${p.id}`);
        if (!["v1", "extension"].includes(p.layer)) err(`节点 ${p.id} layer 非法：${String(p.layer)}`);
        if (typeof p.sourceFile !== "string" || !p.sourceFile) err(`节点 ${p.id} 缺少 sourceFile`);
        for (const pref of FORBIDDEN_PREFIXES) if (p.id.startsWith(pref)) err(`节点 ${p.id} 使用本阶段禁止的前缀 ${pref}`);
        if (p.layer === "extension" && !p.id.startsWith("jext-")) err(`extension 层节点 ${p.id} 应以 jext- 开头`);
        if (p.layer === "v1" && p.id.startsWith("jext-")) err(`v1 层节点 ${p.id} 不应以 jext- 开头`);
        nodes.set(p.id, {
          id: p.id,
          title: p.title,
          layer: p.layer,
          sourceFile: p.sourceFile,
          directionId: d.id,
          directionTitle: d.title,
          courseId: c.id,
          courseTitle: c.title,
          chapterNo: ch.no,
          chapterTitle: ch.title,
        });
        layerCount.set(p.layer, (layerCount.get(p.layer) || 0) + 1);
      }
    }
  }
}

if (nodes.size !== EXPECTED_NODE_COUNT) err(`节点数必须为 ${EXPECTED_NODE_COUNT}，实际为 ${nodes.size}`);
if (nodes.size === 0) err("没有读取到任何节点");

// 节点 ID/标题与 sourceFile 比对（只读源，不改源）
for (const n of nodes.values()) {
  if (!n.sourceFile) continue;
  const abs = path.resolve(qbRoot, n.sourceFile);
  if (!fs.existsSync(abs)) {
    err(`节点 ${n.id} 的 sourceFile 不存在：${n.sourceFile}`);
    continue;
  }
  if (n.layer === "extension") {
    if (!extTitleMap.has(n.id)) err(`扩展节点 ${n.id} 不在 extension/taxonomy.json 中`);
    else if (extTitleMap.get(n.id) !== n.title) err(`扩展节点 ${n.id} 标题与 extension/taxonomy.json 不一致`);
  } else if (n.layer === "v1") {
    if (!sourceCache.has(abs)) {
      try {
        sourceCache.set(abs, JSON.parse(fs.readFileSync(abs, "utf8")));
      } catch (e) {
        err(`节点 ${n.id} 的 v1 源文件不是合法 JSON：${n.sourceFile}`);
        sourceCache.set(abs, null);
      }
    }
    const obj = sourceCache.get(abs);
    if (!obj) continue;
    if (obj.pointId !== n.id) err(`v1 节点 ${n.id} 与源文件 pointId=${String(obj.pointId)} 不一致（${n.sourceFile}）`);
    if (obj.topic !== n.title) err(`v1 节点 ${n.id} 标题与源文件 topic 不一致（${n.sourceFile}）`);
  }
}

// sources 统计与节点层计数一致
let sourceSum = 0;
const declaredByLayer = new Map();
for (const s of nodeSource.sources || []) {
  if (typeof s.nodes !== "number" || s.nodes < 0) err("nodes.json sources[].nodes 应为非负数");
  sourceSum += s.nodes || 0;
  declaredByLayer.set(s.layer, (declaredByLayer.get(s.layer) || 0) + (s.nodes || 0));
}
if (sourceSum !== nodes.size) err(`nodes.json sources 节点合计 ${sourceSum} 与节点数 ${nodes.size} 不一致`);
for (const [layer, cnt] of layerCount) {
  if (declaredByLayer.get(layer) !== cnt) err(`nodes.json sources 的 ${layer} 计数 ${declaredByLayer.get(layer) || 0} 与实际 ${cnt} 不一致`);
}
if (declaredByLayer.get("v1") !== 35) err(`v1 种子节点数应为 35，实际 ${declaredByLayer.get("v1") || 0}`);
if (declaredByLayer.get("extension") !== 134) err(`extension 节点数应为 134，实际 ${declaredByLayer.get("extension") || 0}`);

// ---------- 边校验 ----------
const edgeKeys = new Map();
const pairTypes = new Map();
const byType = new Map();
const byStrength = { strong: 0, medium: 0, weak: 0 };
const bySource = { editorial: 0, "legacy-related": 0, derived: 0 };
const touched = new Set();
const undirectedAdj = new Map();
let crossCourse = 0;
let crossDirection = 0;
let selfLoop = 0;

const GENERIC_NOTE = /^(相关|先修|先修关系|对比|易混|应用|方法应用|主题相关|易混对比|有关|同上|见上)[。.]?$/;
// “待定系数法”是数学规范术语，不属于占位词；只拦截裸“待定”及其他占位/外链。
const FORBIDDEN_NOTE = /TODO|TBD|待补充|待定(?!系数法)|同上|见教材|见课本|https?:\/\//i;

graph.edges.forEach((e, i) => {
  const where = `edges[${i}]`;
  if (!e || typeof e !== "object" || Array.isArray(e)) {
    err(`${where}: 边必须是对象`);
    return;
  }
  const keys = Object.keys(e);
  for (const k of keys) if (!ALLOWED_EDGE_FIELDS.includes(k)) err(`${where}: 不支持的字段 ${k}`);
  for (const k of ALLOWED_EDGE_FIELDS) if (!(k in e)) err(`${where}: 缺少必填字段 ${k}`);
  if (typeof e.type !== "string" || !e.type) {
    err(`${where}: 缺少 type`);
    return;
  }
  const rt = typeById.get(e.type);
  if (!rt) {
    err(`${where}: 未知关系类型 ${e.type}`);
    return;
  }
  if (typeof e.from !== "string" || !e.from) err(`${where}: 缺少 from`);
  if (typeof e.to !== "string" || !e.to) err(`${where}: 缺少 to`);
  if (typeof e.from !== "string" || typeof e.to !== "string") return;
  if (e.from === e.to) {
    selfLoop++;
    err(`${where}: 不允许自环（${e.from}）`);
  }
  if (!nodes.has(e.from)) err(`${where}: from 端点不存在：${e.from}`);
  if (!nodes.has(e.to)) err(`${where}: to 端点不存在：${e.to}`);
  if (!ALLOWED_STRENGTHS.has(e.strength)) err(`${where}: strength 必须是 strong/medium/weak（当前 ${String(e.strength)}）`);
  if (!ALLOWED_SOURCES.has(e.source)) err(`${where}: source 必须是 editorial/legacy-related/derived（当前 ${String(e.source)}）`);
  if (typeof e.note !== "string") {
    err(`${where}: note 必须是字符串`);
  } else {
    const note = e.note.trim();
    if (note.length < 6) err(`${where}: note 过短（至少 6 字符），必须说明关系依据`);
    if (note.length > 200) err(`${where}: note 过长（>200 字符）`);
    if (GENERIC_NOTE.test(note)) err(`${where}: note 不能只写“${note}”，需说明具体依据`);
    if (FORBIDDEN_NOTE.test(note)) err(`${where}: note 出现占位/外链表述`);
    if (e.from && e.to) {
      const a = nodes.get(e.from)?.title || "";
      const b = nodes.get(e.to)?.title || "";
      if (note === a || note === b || note === `${a}与${b}` || note === `${a}和${b}`) err(`${where}: note 不能只复述端点标题`);
    }
  }

  if (rt.symmetric) {
    if (!(e.from < e.to)) err(`${where}: 对称关系 ${e.type} 必须按字典序存为 from < to（当前 ${e.from} / ${e.to}）`);
  }
  const canonicalFrom = rt.symmetric && e.from > e.to ? e.to : e.from;
  const canonicalTo = rt.symmetric && e.from > e.to ? e.from : e.to;
  const key = `${e.type}|${canonicalFrom}|${canonicalTo}`;
  if (edgeKeys.has(key)) err(`${where}: 重复边 ${key}（首次出现于 edges[${edgeKeys.get(key).index}]）`);
  else edgeKeys.set(key, { index: i, edge: e });

  const pairKey = canonicalFrom < canonicalTo ? `${canonicalFrom}|${canonicalTo}` : `${canonicalTo}|${canonicalFrom}`;
  if (!pairTypes.has(pairKey)) pairTypes.set(pairKey, new Set());
  pairTypes.get(pairKey).add(e.type);

  const s = byType.get(e.type) || { count: 0, directed: 0, symmetric: 0 };
  s.count++;
  if (rt.symmetric) s.symmetric++;
  else s.directed++;
  byType.set(e.type, s);
  if (e.strength in byStrength) byStrength[e.strength]++;
  if (e.source in bySource) bySource[e.source]++;
  touched.add(e.from);
  touched.add(e.to);

  if (!undirectedAdj.has(e.from)) undirectedAdj.set(e.from, new Set());
  if (!undirectedAdj.has(e.to)) undirectedAdj.set(e.to, new Set());
  undirectedAdj.get(e.from).add(e.to);
  undirectedAdj.get(e.to).add(e.from);

  if (nodes.has(e.from) && nodes.has(e.to)) {
    if (nodes.get(e.from).courseId !== nodes.get(e.to).courseId) crossCourse++;
    if (nodes.get(e.from).directionId !== nodes.get(e.to).directionId) crossDirection++;
  }
});

// 同对多关系提示（允许；报告须逐对说明）
const multiTypePairs = [...pairTypes.entries()].filter(([, s]) => s.size > 1);
if (multiTypePairs.length) {
  warnings.push(`同一对知识点存在多种关系（允许，需逐对确认语义；共 ${multiTypePairs.length} 对）：${multiTypePairs.map(([k, s]) => `${k} → ${[...s].join("+")}`).join("；")}`);
}

// prerequisite 等 acyclic 类型：有向 DFS 环检测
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
  for (const v of adj.keys()) {
    if (!state.get(v)) {
      const found = dfs(v);
      if (found) return found;
    }
  }
  return null;
}
for (const rt of typeById.values()) {
  if (!rt.acyclic) continue;
  const cycle = findCycle(graph.edges.filter((e) => e.type === rt.id));
  if (cycle) err(`关系类型 ${rt.id} 要求无环，但发现环：${cycle.join(" → ")}`);
}

// 全量覆盖
const isolatedNodes = [...nodes.keys()].filter((id) => !touched.has(id));
for (const id of isolatedNodes) err(`全量图存在未覆盖节点：${id} ${nodes.get(id)?.title || ""}`);

// 无向连通分量
function computeComponents() {
  const seen = new Set();
  const sizes = [];
  for (const start of nodes.keys()) {
    if (seen.has(start)) continue;
    const q = [start];
    seen.add(start);
    let size = 0;
    for (let qi = 0; qi < q.length; qi++) {
      const v = q[qi];
      size++;
      for (const w of undirectedAdj.get(v) || []) {
        if (!seen.has(w)) {
          seen.add(w);
          q.push(w);
        }
      }
    }
    sizes.push(size);
  }
  sizes.sort((a, b) => b - a);
  return { components: sizes.length, largest: sizes[0] || 0, sizes };
}
const comp = computeComponents();
if (comp.components !== 1) err(`整图必须为 1 个无向连通分量，实际为 ${comp.components} 个（最大分量 ${comp.largest}/${nodes.size}）`);
if (comp.largest !== nodes.size) err(`最大连通分量应为 ${nodes.size}，实际为 ${comp.largest}`);

// stats 重算与比对
const computedStats = {
  nodes: nodes.size,
  edges: graph.edges.length,
  byType: {
    prerequisite: byType.get("prerequisite")?.count || 0,
    related: byType.get("related")?.count || 0,
    contrast: byType.get("contrast")?.count || 0,
    appliesTo: byType.get("appliesTo")?.count || 0,
  },
  strength: { ...byStrength },
  source: { ...bySource },
  crossCourse,
  crossDirection,
  multiTypePairs: multiTypePairs.length,
  components: comp.components,
  largestComponent: comp.largest,
  warnings: warnings.length,
};

if (!graph.stats || typeof graph.stats !== "object" || Array.isArray(graph.stats)) {
  err("关系图缺少合法的 stats 对象");
} else {
  for (const k of REQUIRED_STATS_KEYS) if (!(k in graph.stats)) err(`stats 缺少必填键：${k}`);
  for (const k of Object.keys(graph.stats)) if (!REQUIRED_STATS_KEYS.includes(k)) err(`stats 含未知键：${k}`);
  for (const k of REQUIRED_STATS_KEYS) {
    if (!(k in graph.stats)) continue;
    const a = JSON.stringify(graph.stats[k]);
    const b = JSON.stringify(computedStats[k]);
    if (a !== b) err(`stats.${k} 与实测不一致：文件 ${a}，实测 ${b}`);
  }
}

// ---------- 报告 ----------
const relPath = (p) => path.relative(planDir, p).replaceAll("\\", "/");
const report = [];
report.push("# 初中知识网络校验报告");
report.push("");
report.push(`- 图文件：\`${relPath(graphPath)}\``);
report.push(`- 节点来源：\`${relPath(nodeSourcePath)}\``);
report.push(`- 关系类型：\`${relPath(registryPath)}\``);
report.push(`- 结论：**${errors.length ? "FAIL" : "PASS"}**（error ${errors.length} / warning ${warnings.length}）`);
report.push(`- 节点：${nodes.size} 个（v1 ${layerCount.get("v1") || 0} + extension ${layerCount.get("extension") || 0}）；本图涉及节点 ${touched.size} 个（${nodes.size ? ((touched.size / nodes.size) * 100).toFixed(1) : "0.0"}%）；边 ${graph.edges.length} 条`);
report.push(`- 未覆盖节点：${isolatedNodes.length} 个${isolatedNodes.length ? `（${isolatedNodes.slice(0, 10).join("、")}${isolatedNodes.length > 10 ? " …" : ""}）` : ""}`);
report.push(`- 图状态：\`${graph.status || ""}\`${graph.description ? `；${graph.description}` : ""}`);
report.push("");
report.push("## 关系类型统计");
report.push("");
report.push("| 类型 | 中文 | 方向 | 边数 |");
report.push("|---|---|---|---:|");
for (const [id, rt] of typeById) {
  const s = byType.get(id) || { count: 0 };
  report.push(`| \`${id}\` | ${rt.label || ""} | ${rt.direction} | ${s.count} |`);
}
report.push("");
report.push("## 强度、来源与结构");
report.push("");
report.push("| 指标 | 数值 |");
report.push("|---|---:|");
report.push(`| strong | ${byStrength.strong} |`);
report.push(`| medium | ${byStrength.medium} |`);
report.push(`| weak | ${byStrength.weak} |`);
report.push(`| editorial | ${bySource.editorial} |`);
report.push(`| legacy-related | ${bySource["legacy-related"]} |`);
report.push(`| derived | ${bySource.derived} |`);
report.push(`| 跨课程边 | ${crossCourse} |`);
report.push(`| 跨方向（跨学科）边 | ${crossDirection} |`);
report.push(`| 无向连通分量 | ${comp.components}（最大分量 ${comp.largest}/${nodes.size}） |`);
report.push(`| 同对多关系 | ${multiTypePairs.length} 对 |`);
report.push("");
if (multiTypePairs.length) {
  report.push("### 同对多关系清单（需在 QA 逐对确认）");
  report.push("");
  for (const [k, s] of multiTypePairs) report.push(`- ${k} → ${[...s].join("+")}`);
  report.push("");
}
report.push("## 已执行的校验");
report.push("");
report.push("- 顶层字段白名单、schema/status/nodeSource/relationTypes 固定值；");
report.push("- 节点清单：169 个节点、ID 唯一、layer 合法、sourceFile 存在、ID/标题与现有源逐字一致、无 `jfine-*` 等本阶段禁止前缀；v1 35 + extension 134；");
report.push("- 边字段白名单六字段齐全；type 来自注册表；from/to 存在；不允许自环；对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；");
report.push("- strength/source 受控枚举；note 必填、非空（≥6 字符）、非敷衍词、非复制标题；");
report.push("- prerequisite 按有向图做无环检测；全量图 169 个节点全部至少出现一次；");
report.push("- 整图按无向图计算连通分量，要求 1 个分量且最大分量 169；");
report.push("- 重算并比对 stats：nodes/edges/byType/strength/source/crossCourse/crossDirection/multiTypePairs/components/largestComponent/warnings。");
report.push("");
report.push("## 错误");
report.push("");
if (errors.length) report.push(...errors.map((x) => `- ${x}`), "");
else report.push("无。", "");
report.push("## 提示");
report.push("");
if (warnings.length) report.push(...warnings.map((x) => `- ${x}`), "");
else report.push("无。", "");
report.push("## 说明");
report.push("");
report.push("- 本校验只验证结构、端点、方向、无环、覆盖、连通与统计，不判断每条关系在学科上是否成立；关系语义由内容负责人/独立 QA 审核。");
report.push("- 独立 QA 报告见 `reports/GRAPH-QA.md`；结构 PASS 不替代语义审核，也不表示 QA 已通过。");
report.push("");

const reportPath = reportArg ? path.resolve(process.cwd(), reportArg) : path.join(planDir, "reports", "GRAPH-VALIDATION.md");
if (writeReport) {
  fs.mkdirSync(path.dirname(reportPath), { recursive: true });
  fs.writeFileSync(reportPath, report.join("\n") + "\n", "utf8");
}

console.log(`初中知识网络：${errors.length ? "FAIL" : "PASS"}；${nodes.size} 个节点（v1 ${layerCount.get("v1") || 0} / extension ${layerCount.get("extension") || 0}）；涉及 ${touched.size} 个；边 ${graph.edges.length} 条；跨课程 ${crossCourse} 条；跨方向 ${crossDirection} 条；连通分量 ${comp.components}（最大 ${comp.largest}）；error ${errors.length} / warning ${warnings.length}`);
for (const [id, rt] of typeById) console.log(`  ${id}: ${byType.get(id)?.count || 0} 条`);
for (const w of warnings) console.log("提示：" + w);
if (errors.length) {
  for (const e of errors.slice(0, 50)) console.log("错误：" + e);
  if (errors.length > 50) console.log(`…其余 ${errors.length - 50} 条`);
  process.exit(1);
}
if (writeReport) console.log(`报告已写入：${relPath(reportPath)}`);
