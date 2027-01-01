#!/usr/bin/env node
/**
 * 高中知识网络关系图校验器（第一阶段：198 个有题锚点）。
 *
 * 用法：
 *   node tools/validate-graph.mjs
 *   node tools/validate-graph.mjs --write-report
 *   node tools/validate-graph.mjs --graph=graph/relations.json --report=reports/GRAPH-VALIDATION.md --write-report
 *
 * 校验内容：nodes.json/relations.json 结构、来源白名单、13 个方向、注册表类型与标志、
 * 端点、对称边规范化、重复边、六字段白名单与必填、枚举、legacy-related/derived 语义、
 * 先修无环、节点覆盖、整图连通、stats 重算。
 * 只读图与节点文件；仅在 --write-report 时写报告。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, ".."); // senior/
const workspaceRoot = path.resolve(planDir, ".."); // question-bank-v1/
const defaultGraph = path.join(planDir, "graph", "relations.json");

let graphArg = null;
let reportArg = null;
let writeReport = false;
for (const arg of process.argv.slice(2)) {
  if (arg === "--write-report") writeReport = true;
  else if (arg.startsWith("--graph=")) graphArg = arg.slice("--graph=".length);
  else if (arg.startsWith("--report=")) reportArg = arg.slice("--report=".length);
  else if (!arg.startsWith("--")) graphArg = arg;
}
const graphPath = graphArg ? path.resolve(process.cwd(), graphArg) : defaultGraph;
const graphDir = path.dirname(graphPath);
const expectedNodes = 198;
const expectedLayers = { v1: 36, extension: 162 };
const expectedTypes = ["prerequisite", "related", "contrast", "appliesTo"];
const allowedStrengths = new Set(["strong", "medium", "weak"]);
const allowedSources = new Set(["editorial", "legacy-related", "derived"]);
const allowedEdgeFields = new Set(["from", "to", "type", "strength", "source", "note"]);
const allowedTopFields = new Set(["schemaVersion", "generatedAt", "status", "description", "nodeSource", "relationTypes", "stats", "edges"]);
const requiredTopFields = [...allowedTopFields];
const expectedStatsKeys = ["nodes", "edges", "byType", "strength", "source", "crossCourse", "crossDirection", "multiTypePairs", "components", "largestComponent", "warnings"];
const forbiddenNodePrefixes = ["gks-", "jfine-", "job-"];
const expectedDirectionIds = ["chinese", "math", "english", "physics", "chemistry", "biology", "politics", "history", "geography", "earth", "economics", "learning", "tech"];
const expectedRelationFlags = {
  prerequisite: { direction: "directed", symmetric: false, acyclic: true },
  related: { direction: "undirected", symmetric: true, acyclic: false },
  contrast: { direction: "undirected", symmetric: true, acyclic: false },
  appliesTo: { direction: "directed", symmetric: false, acyclic: false },
};
const allowedNodeTopFields = new Set(["schemaVersion", "generatedAt", "stageId", "description", "grouping", "sources", "directions"]);
const allowedSourceFields = new Set(["layer", "nodes", "path"]);
const expectedSourcePaths = { v1: "senior/senior-*/bank/points/*.json", extension: "senior/extension/taxonomy.json" };
const allowedPointFields = new Set(["id", "title", "layer", "sourceFile"]);
const genericNotes = new Set(["相关", "先修", "对比", "应用", "关系", "主题相关", "先修关系", "易混对比", "方法应用", "知识关联"]);

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);

function readJson(p, label) {
  try {
    const raw = fs.readFileSync(p, "utf8").replace(/^\uFEFF/, "");
    return JSON.parse(raw);
  } catch (e) {
    console.error(`无法读取${label}：${p}\n${e.message}`);
    process.exit(2);
  }
}

function isNonEmptyString(v) {
  return typeof v === "string" && v.trim().length > 0;
}

function keyOf(e) {
  const pair = [e.from, e.to].sort();
  return `${pair[0]}|${pair[1]}`;
}

// ---------- 关系图顶层 ----------
if (!fs.existsSync(graphPath)) {
  console.error(`关系图不存在：${graphPath}`);
  process.exit(2);
}
const graph = readJson(graphPath, "关系图");
for (const k of Object.keys(graph)) if (!allowedTopFields.has(k)) err(`关系图含未知顶层字段：${k}`);
for (const k of requiredTopFields) if (!(k in graph)) err(`关系图缺少顶层字段：${k}`);
if (graph.schemaVersion !== "1.0") err("schemaVersion 必须为 1.0");
if (typeof graph.generatedAt !== "string" || !/^\d{4}-\d{2}-\d{2}$/.test(graph.generatedAt)) err("generatedAt 必须为 YYYY-MM-DD");
if (graph.status !== "full") err("status 必须为 full（第一阶段为全量图）");
if (!isNonEmptyString(graph.description)) err("description 不能为空");
if (graph.nodeSource !== "nodes.json") err('nodeSource 必须为 "nodes.json"');
if (graph.relationTypes !== "relation-types.json") err('relationTypes 必须为 "relation-types.json"');
if (!Array.isArray(graph.edges)) {
  err("关系图缺少 edges 数组");
  console.error("校验失败：关系图缺少 edges 数组");
  process.exit(1);
}

const registryPath = graph.relationTypes ? path.resolve(graphDir, graph.relationTypes) : path.join(graphDir, "relation-types.json");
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
for (const id of expectedTypes) if (!typeById.has(id)) err(`关系类型注册表缺少 ${id}`);
if (typeById.size !== expectedTypes.length) err(`关系类型数量应为 ${expectedTypes.length}，实际 ${typeById.size}（不得新增未审批类型）`);
for (const [id, flags] of Object.entries(expectedRelationFlags)) {
  const t = typeById.get(id);
  if (!t) continue;
  for (const k of Object.keys(flags)) if (t[k] !== flags[k]) err(`关系类型 ${id} 的 ${k} 必须为 ${JSON.stringify(flags[k])}（实际 ${JSON.stringify(t[k])}）`);
}

// ---------- nodes.json ----------
const nodeSourcePath = graph.nodeSource ? path.resolve(graphDir, graph.nodeSource) : path.join(graphDir, "nodes.json");
const nodeSource = readJson(nodeSourcePath, "节点清单");
for (const k of Object.keys(nodeSource)) if (!allowedNodeTopFields.has(k)) err(`nodes.json: 含未知顶层字段：${k}`);
if (nodeSource.schemaVersion !== "1.0") err("nodes.json: schemaVersion 必须为 1.0");
if (nodeSource.stageId !== "senior") err("nodes.json: stageId 必须为 senior");
if (nodeSource.generatedAt !== "2027-01-01") err("nodes.json: generatedAt 应为 2027-01-01");
if (!isNonEmptyString(nodeSource.description)) err("nodes.json: description 不能为空");
if (!isNonEmptyString(nodeSource.grouping)) err("nodes.json: grouping 不能为空");
if (!Array.isArray(nodeSource.sources) || nodeSource.sources.length === 0) err("nodes.json: sources 必须为非空数组");
if (!Array.isArray(nodeSource.directions)) err("nodes.json: directions 必须为数组");
if (Array.isArray(nodeSource.sources)) {
  for (const [si, src] of nodeSource.sources.entries()) {
    if (!src || typeof src !== "object" || Array.isArray(src)) { err(`nodes.json: sources[${si}] 必须为对象`); continue; }
    for (const k of Object.keys(src)) if (!allowedSourceFields.has(k)) err(`nodes.json: sources[${si}] 含未知字段：${k}`);
    if (!["v1", "extension"].includes(src.layer)) err(`nodes.json: sources[${si}].layer 非法：${JSON.stringify(src.layer)}`);
    if (!Number.isInteger(src.nodes) || src.nodes < 0) err(`nodes.json: sources[${si}].nodes 必须为非负整数`);
    if (typeof src.path !== "string" || !src.path.startsWith("senior/")) err(`nodes.json: sources[${si}].path 必须为 senior/ 下的相对路径`);
    else if (expectedSourcePaths[src.layer] && src.path !== expectedSourcePaths[src.layer]) err(`nodes.json: sources[${si}].path 应为 ${expectedSourcePaths[src.layer]}`);
  }
}

const sourceFileCache = new Map();
function getSourceData(sourceFile) {
  const abs = path.resolve(workspaceRoot, sourceFile);
  if (!sourceFileCache.has(abs)) sourceFileCache.set(abs, fs.existsSync(abs) ? readJson(abs, `节点源 ${sourceFile}`) : null);
  return { abs, data: sourceFileCache.get(abs) };
}
const gextTitleById = new Map();
const gextSourceAbs = path.resolve(workspaceRoot, "senior/extension/taxonomy.json");
if (fs.existsSync(gextSourceAbs)) {
  const gx = readJson(gextSourceAbs, "extension/taxonomy.json");
  for (const c of gx.categories || []) for (const p of c.points || []) gextTitleById.set(p.id, p.title);
}

const nodes = new Map();
const layerActual = { v1: 0, extension: 0 };
const courseIds = new Set();
const directionIdsSeen = new Set();
for (const [di, d] of (nodeSource.directions || []).entries()) {
  for (const k of Object.keys(d)) if (!["id", "title", "courses"].includes(k)) err(`nodes.json: directions[${di}] 含未知字段：${k}`);
  if (!isNonEmptyString(d.id) || !isNonEmptyString(d.title)) err(`nodes.json: directions[${di}] 缺少 id/title`);
  if (isNonEmptyString(d.id)) {
    if (directionIdsSeen.has(d.id)) err(`nodes.json: direction id 重复：${d.id}`);
    directionIdsSeen.add(d.id);
  }
  for (const [ci, c] of (d.courses || []).entries()) {
    for (const k of Object.keys(c)) if (!["id", "title", "chapters"].includes(k)) err(`nodes.json: ${d.id}/courses[${ci}] 含未知字段：${k}`);
    if (!isNonEmptyString(c.id) || !isNonEmptyString(c.title)) err(`nodes.json: ${d.id}/courses[${ci}] 缺少 id/title`);
    if (isNonEmptyString(c.id)) {
      if (courseIds.has(c.id)) err(`nodes.json: course id 重复：${c.id}`);
      courseIds.add(c.id);
    }
    const chapterNos = (c.chapters || []).map((ch) => ch.no).sort((a, b) => a - b);
    for (let i = 0; i < chapterNos.length; i++) if (chapterNos[i] !== i + 1) { err(`nodes.json: ${c.id} 的章号应为 1..${chapterNos.length} 连续整数（实际 ${chapterNos.join(",")}）`); break; }
    for (const [chi, ch] of (c.chapters || []).entries()) {
      for (const k of Object.keys(ch)) if (!["no", "title", "points"].includes(k)) err(`nodes.json: ${c.id}/chapters[${chi}] 含未知字段：${k}`);
      if (!Number.isInteger(ch.no) || ch.no < 1) err(`nodes.json: ${c.id}/chapters[${chi}] no 非法`);
      if (!isNonEmptyString(ch.title)) err(`nodes.json: ${c.id}/chapters[${chi}] title 为空`);
      for (const [pi, p] of (ch.points || []).entries()) {
        const where = `nodes.json: ${d.id}/${c.id}/${ch.no}/${pi}`;
        for (const k of Object.keys(p)) if (!allowedPointFields.has(k)) err(`${where}: 未知字段 ${k}`);
        if (!isNonEmptyString(p.id)) { err(`${where}: 缺少 id`); continue; }
        if (!isNonEmptyString(p.title)) err(`${where}: title 为空`);
        if (!["v1", "extension"].includes(p.layer)) err(`${where}: layer 必须为 v1/extension`);
        if (!isNonEmptyString(p.sourceFile)) err(`${where}: sourceFile 为空`);
        for (const pre of forbiddenNodePrefixes) if (p.id.startsWith(pre)) err(`${where}: 非法节点前缀 ${pre}（第一阶段只允许 v1 + gext）`);
        if (nodes.has(p.id)) { err(`nodes.json: 节点 ID 重复：${p.id}`); continue; }
        if (p.layer === "v1") layerActual.v1++;
        if (p.layer === "extension") layerActual.extension++;
        // 节点源核验：v1 来自 bank/points/<id>.json；extension 来自 taxonomy.json
        if (isNonEmptyString(p.sourceFile)) {
          const { abs, data } = getSourceData(p.sourceFile);
          if (!abs.startsWith(planDir + path.sep)) err(`${where}: sourceFile 必须位于 senior/ 内：${p.sourceFile}`);
          if (!data) err(`${where}: sourceFile 不存在：${p.sourceFile}`);
          else if (p.layer === "v1") {
            if (!/^senior\/senior-[a-z]+\/bank\/points\//.test(p.sourceFile)) err(`${where}: v1 sourceFile 必须位于 senior-*/bank/points/：${p.sourceFile}`);
            if (path.basename(abs) !== `${p.id}.json`) err(`${where}: v1 sourceFile 文件名应与节点 id 一致：${p.sourceFile}`);
            if (data.pointId !== p.id) err(`${where}: sourceFile pointId 不一致（${data.pointId}）`);
            if (data.topic !== p.title) err(`${where}: title 与 v1 源不一致（源：${data.topic}）`);
          } else {
            if (p.sourceFile !== expectedSourcePaths.extension) err(`${where}: extension sourceFile 应为 ${expectedSourcePaths.extension}`);
            const srcTitle = gextTitleById.get(p.id);
            if (!srcTitle) err(`${where}: extension 源中不存在该 id（${p.id}）`);
            else if (srcTitle !== p.title) err(`${where}: title 与 extension 源不一致（源：${srcTitle}）`);
          }
        }
        nodes.set(p.id, {
          id: p.id, title: p.title, layer: p.layer,
          directionId: d.id, directionTitle: d.title,
          courseId: c.id, courseTitle: c.title,
          chapterNo: ch.no, chapterTitle: ch.title,
          sourceFile: p.sourceFile,
        });
      }
    }
  }
}
const directionIds = [...directionIdsSeen];
if (directionIds.length !== expectedDirectionIds.length) err(`nodes.json: direction 数 ${directionIds.length} ≠ ${expectedDirectionIds.length}`);
for (const id of expectedDirectionIds) if (!directionIdsSeen.has(id)) err(`nodes.json: 缺少预期方向 ${id}`);
for (const id of directionIds) if (!expectedDirectionIds.includes(id)) err(`nodes.json: 出现未预期方向 ${id}`);
const sourceNodeSum = (nodeSource.sources || []).reduce((s, x) => s + (Number.isInteger(x.nodes) ? x.nodes : 0), 0);
if (sourceNodeSum !== expectedNodes) err(`nodes.json: sources[].nodes 合计 ${sourceNodeSum} ≠ ${expectedNodes}`);
for (const layer of ["v1", "extension"]) {
  const sourceLayer = (nodeSource.sources || []).filter((x) => x.layer === layer);
  const sum = sourceLayer.reduce((s, x) => s + (x.nodes || 0), 0);
  if (sourceLayer.length === 0) err(`nodes.json: sources 缺少 layer=${layer}`);
  else if (sum !== expectedLayers[layer]) err(`nodes.json: sources 中 ${layer} 节点数 ${sum} ≠ ${expectedLayers[layer]}`);
  if (layerActual[layer] !== expectedLayers[layer]) err(`nodes.json: 实际 ${layer} 节点数 ${layerActual[layer]} ≠ ${expectedLayers[layer]}`);
}
if (nodes.size !== expectedNodes) err(`nodes.json: 节点数 ${nodes.size} ≠ ${expectedNodes}`);
if (nodes.size === 0) err("nodes.json: 没有读取到任何节点");

// ---------- 边校验 ----------
const edgeKeys = new Map();
const pairTypes = new Map();
const byType = new Map(expectedTypes.map((t) => [t, 0]));
const strengthCounts = { strong: 0, medium: 0, weak: 0 };
const sourceCounts = { editorial: 0, "legacy-related": 0, derived: 0 };
const touched = new Set();
const degree = new Map();
let crossCourse = 0;
let crossDirection = 0;
let selfLoop = 0;

graph.edges.forEach((e, i) => {
  const where = `edges[${i}]`;
  if (!e || typeof e !== "object" || Array.isArray(e)) { err(`${where}: 边必须是对象`); return; }
  for (const k of Object.keys(e)) if (!allowedEdgeFields.has(k)) err(`${where}: 不支持的字段 ${k}`);
  for (const k of allowedEdgeFields) if (!(k in e)) err(`${where}: 缺少必填字段 ${k}`);
  if (!isNonEmptyString(e.type)) { err(`${where}: 缺少/为空 type`); return; }
  const rt = typeById.get(e.type);
  if (!rt) { err(`${where}: 未知关系类型 ${e.type}`); return; }
  if (!isNonEmptyString(e.from)) err(`${where}: 缺少/为空 from`);
  if (!isNonEmptyString(e.to)) err(`${where}: 缺少/为空 to`);
  if (!isNonEmptyString(e.from) || !isNonEmptyString(e.to)) return;
  if (e.from === e.to) { selfLoop++; err(`${where}: 不允许自环（${e.from}）`); }
  if (!nodes.has(e.from)) err(`${where}: from 端点不存在：${e.from}`);
  if (!nodes.has(e.to)) err(`${where}: to 端点不存在：${e.to}`);
  if (!allowedStrengths.has(e.strength)) err(`${where}: strength 必须是 strong/medium/weak（实际 ${JSON.stringify(e.strength)}）`);
  else strengthCounts[e.strength]++;
  if (!allowedSources.has(e.source)) err(`${where}: source 必须是 editorial/legacy-related/derived（实际 ${JSON.stringify(e.source)}）`);
  else sourceCounts[e.source]++;
  if (!isNonEmptyString(e.note)) err(`${where}: note 必须是非空字符串`);
  else {
    const note = e.note.trim();
    if (note.length < 6) err(`${where}: note 过短（至少 6 字符，需写明理由）`);
    if (genericNotes.has(note)) err(`${where}: note 过于空泛（${note}）`);
  }
  if (e.source === "legacy-related") {
    if (e.type !== "related") err(`${where}: legacy-related 只能用于 related 边（当前 ${e.type}）`);
    if (!isNonEmptyString(e.note) || !e.note.includes("原星图") || !e.note.includes("经复核")) err(`${where}: legacy-related 的 note 必须写明原星图配对依据与人工复核`);
  }
  if (e.source === "derived") {
    if (!isNonEmptyString(e.note) || !e.note.includes("规则")) err(`${where}: derived 的 note 必须写明派生规则`);
  }
  if (rt.symmetric && !(e.from < e.to)) err(`${where}: 对称关系 ${e.type} 必须按字典序存为 from < to（当前 ${e.from} / ${e.to}）`);
  const canonicalFrom = rt.symmetric && e.from > e.to ? e.to : e.from;
  const canonicalTo = rt.symmetric && e.from > e.to ? e.from : e.to;
  const key = `${e.type}|${canonicalFrom}|${canonicalTo}`;
  if (edgeKeys.has(key)) err(`${where}: 重复边 ${key}（首次出现于 edges[${edgeKeys.get(key)}]）`);
  else edgeKeys.set(key, i);
  const pk = canonicalFrom < canonicalTo ? `${canonicalFrom}|${canonicalTo}` : `${canonicalTo}|${canonicalFrom}`;
  if (!pairTypes.has(pk)) pairTypes.set(pk, new Set());
  pairTypes.get(pk).add(e.type);
  byType.set(e.type, (byType.get(e.type) || 0) + 1);
  touched.add(e.from); touched.add(e.to);
  degree.set(e.from, (degree.get(e.from) || 0) + 1);
  degree.set(e.to, (degree.get(e.to) || 0) + 1);
  if (nodes.has(e.from) && nodes.has(e.to)) {
    if (nodes.get(e.from).courseId !== nodes.get(e.to).courseId) crossCourse++;
    if (nodes.get(e.from).directionId !== nodes.get(e.to).directionId) crossDirection++;
  }
});

// ---------- 同对多关系（允许，但必须逐对确认；本图目标 0 对） ----------
const multiTypePairs = [...pairTypes.entries()].filter(([, s]) => s.size > 1).map(([k, s]) => `${k} → ${[...s].sort().join("+")}`);
if (multiTypePairs.length) warnings.push(`同一对节点存在多种关系（允许，需在 QA 中逐对确认；共 ${multiTypePairs.length} 对）：${multiTypePairs.join("；")}`);

// ---------- 先修无环 ----------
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
      if (!state.get(w)) { const found = dfs(w); if (found) return found; }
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
  const cycle = findCycle(graph.edges.filter((e) => e.type === rt.id));
  if (cycle) err(`关系类型 ${rt.id} 要求无环，但发现环：${cycle.join(" → ")}`);
}

// ---------- 覆盖与连通 ----------
const isolatedNodes = [...nodes.keys()].filter((id) => !touched.has(id));
if (isolatedNodes.length) err(`全量图存在未覆盖节点（${isolatedNodes.length}）：${isolatedNodes.join("、")}`);
const adj = new Map([...nodes.keys()].map((id) => [id, new Set()]));
for (const e of graph.edges) {
  if (adj.has(e.from) && adj.has(e.to)) { adj.get(e.from).add(e.to); adj.get(e.to).add(e.from); }
}
const comps = [];
const seen = new Set();
for (const id of nodes.keys()) {
  if (seen.has(id)) continue;
  const stack = [id]; seen.add(id); const comp = [];
  while (stack.length) {
    const v = stack.pop(); comp.push(v);
    for (const w of adj.get(v) || []) if (!seen.has(w)) { seen.add(w); stack.push(w); }
  }
  comps.push(comp);
}
const largestComponent = Math.max(0, ...comps.map((c) => c.length));
if (comps.length !== 1) err(`全量图应为 1 个无向连通分量，实际 ${comps.length} 个（最大 ${largestComponent}）`);
if (largestComponent !== nodes.size) err(`最大连通分量 ${largestComponent} ≠ 节点数 ${nodes.size}`);

// ---------- stats 重算与一致性 ----------
const expectedStats = {
  nodes: nodes.size,
  edges: graph.edges.length,
  byType: Object.fromEntries(expectedTypes.map((t) => [t, byType.get(t) || 0])),
  strength: { strong: strengthCounts.strong, medium: strengthCounts.medium, weak: strengthCounts.weak },
  source: { editorial: sourceCounts.editorial, "legacy-related": sourceCounts["legacy-related"], derived: sourceCounts.derived },
  crossCourse,
  crossDirection,
  multiTypePairs: multiTypePairs.length,
  components: comps.length,
  largestComponent,
  warnings: warnings.length,
};
if (!graph.stats || typeof graph.stats !== "object" || Array.isArray(graph.stats)) {
  err("relations.json: 缺少 stats 对象");
} else {
  const statKeys = Object.keys(graph.stats);
  for (const k of statKeys) if (!expectedStatsKeys.includes(k)) err(`stats 含未知字段：${k}`);
  for (const k of expectedStatsKeys) if (!(k in graph.stats)) err(`stats 缺少字段：${k}`);
  const stable = (v) => JSON.stringify(v, Object.keys(v || {}).sort());
  for (const k of expectedStatsKeys) {
    if (!(k in graph.stats)) continue;
    if (stable(graph.stats[k]) !== stable(expectedStats[k])) err(`stats.${k} 与实测不一致（声明 ${JSON.stringify(graph.stats[k])}，实测 ${JSON.stringify(expectedStats[k])}）`);
  }
}

const degrees = [...nodes.keys()].map((id) => degree.get(id) || 0);
const minDegree = degrees.length ? Math.min(...degrees) : 0;
const maxDegree = degrees.length ? Math.max(...degrees) : 0;
const prereqEdges = graph.edges.filter((e) => e.type === "prerequisite").length;

// ---------- 报告 ----------
const report = [];
report.push("# 高中知识网络校验报告", "");
report.push(`- 图文件：\`${path.relative(planDir, graphPath).replaceAll("\\", "/")}\``);
report.push(`- 节点来源：\`${path.relative(planDir, nodeSourcePath).replaceAll("\\", "/")}\``);
report.push(`- 关系类型：\`${path.relative(planDir, registryPath).replaceAll("\\", "/")}\``);
report.push(`- 结论：**${errors.length ? "FAIL" : "PASS"}**（error ${errors.length} / warning ${warnings.length}）`);
report.push(`- 节点：${nodes.size} 个（v1 ${layerActual.v1} + extension ${layerActual.extension}）；本图涉及节点 ${touched.size} 个（${((touched.size / nodes.size) * 100).toFixed(1)}%）；边 ${graph.edges.length} 条`);
report.push(`- 未覆盖节点：${isolatedNodes.length} 个${isolatedNodes.length ? `（${isolatedNodes.slice(0, 20).join("、")}${isolatedNodes.length > 20 ? " …" : ""}）` : ""}`);
report.push(`- 图状态：\`${graph.status}\`${graph.description ? `；${graph.description}` : ""}`);
report.push(`- 节点分组：${nodeSource.directions.length} 个 direction / ${nodeSource.directions.reduce((s, d) => s + (d.courses?.length || 0), 0)} 个 course / ${nodeSource.directions.reduce((s, d) => s + (d.courses || []).reduce((a, c) => a + (c.chapters?.length || 0), 0), 0)} 个 chapter；grouping：${nodeSource.grouping}`);
report.push("");
report.push("## 关系类型与分布", "", "| 类型 | 中文 | 方向 | 边数 |", "|---|---|---|---:|");
for (const id of expectedTypes) {
  const rt = typeById.get(id) || {};
  report.push(`| \`${id}\` | ${rt.label || ""} | ${rt.direction || ""} | ${expectedStats.byType[id]} |`);
}
report.push("", "| 强度 | 边数 |", "|---|---:|");
for (const k of ["strong", "medium", "weak"]) report.push(`| ${k} | ${expectedStats.strength[k]} |`);
report.push("", "| 来源 | 边数 |", "|---|---:|");
for (const k of ["editorial", "legacy-related", "derived"]) report.push(`| ${k} | ${expectedStats.source[k]} |`);
report.push("");
report.push(`- 跨课程边：${expectedStats.crossCourse} 条；跨方向（跨学科/跨方向）边：${expectedStats.crossDirection} 条`);
report.push(`- 同对多关系：${multiTypePairs.length} 对`);
report.push(`- 无向连通分量：${comps.length}（最大 ${largestComponent}）；孤立点：${isolatedNodes.length}；节点度：最小 ${minDegree} / 最大 ${maxDegree}`);
report.push(`- 先修边：${prereqEdges} 条；先修环：${findCycle(graph.edges.filter((e) => e.type === "prerequisite")) ? "有" : "无"}`);
report.push("");
report.push("## 已执行的校验", "");
report.push("- 关系图顶层字段/必填项白名单；schemaVersion、generatedAt、status=full、description、nodeSource=nodes.json、relationTypes=relation-types.json、stats、edges；");
report.push("- 关系类型注册表四类及 direction/symmetric/acyclic 标志断言；13 个 direction ID 精确断言；");
report.push("- nodes.json 顶层/方向/课程/章节/节点字段白名单；13 个方向、198 节点（36 v1 + 162 extension）、direction/course ID 唯一、章号连续、sources[].path 与来源计数、节点 ID 唯一、标题/ID 与节点源一致、禁止 gks-/jfine-/job- 前缀、sourceFile 必须位于 senior/ 且 v1/extension 路径映射正确；");
report.push("- 关系类型仅四类且必须来自注册表；from/to 必须存在于 nodes.json；不允许自环；");
report.push("- 对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；不同关系类型允许共存；");
report.push("- 边只允许 from/to/type/strength/source/note 六字段且六项必填；strength/source 受控枚举；note 非空、≥6 字符、非泛词；legacy-related 仅允许用于 related 且 note 须写明原星图依据与复核；derived 的 note 须写明派生规则；");
report.push("- 注册表中 acyclic=true 的关系做有向环检测（prerequisite 全局无环）；");
report.push("- 全量图 198 节点 100% 覆盖、无孤立点、整图 1 个无向连通分量；");
report.push("- stats 逐项重算并与 relations.json 比对（nodes/edges/byType/strength/source/crossCourse/crossDirection/multiTypePairs/components/largestComponent/warnings）。");
report.push("");
report.push("## 错误", "");
if (errors.length) report.push(...errors.map((x) => `- ${x}`), ""); else report.push("无。", "");
report.push("## 提示", "");
if (warnings.length) report.push(...warnings.map((x) => `- ${x}`), ""); else report.push("无。", "");
report.push("## 说明", "");
report.push("- 本校验只验证结构、端点、方向、字段、覆盖、连通、无环与统计一致性，不判断每条关系在学科上是否成立；note 的语义充分性由独立 QA 复核（校验器只做非空、长度与泛词检查）。");
report.push("- 第一阶段只含 198 个有题锚点（36 v1 种子 + 162 gext），不含 396 个 gks-* 知识层；relatedGext 仅作第二阶段候选，本轮未写入图。");
report.push(`- 边来源字段值统计如上：\`editorial\` ${expectedStats.source.editorial} 条、\`legacy-related\` ${expectedStats.source["legacy-related"]} 条、\`derived\` ${expectedStats.source.derived} 条；${expectedStats.source["legacy-related"]} 条 legacy-related 均用于 related 边并按校验规则在 note 写明“原星图相关配对、经复核”依据。`);
report.push("- 关于“逐条人工语义标注、未从 v1Links/relatedGext/anchorId 自动转换、未复制大学边、未为凑数造边”的过程性声明不属于本校验器可证明范围，由独立 QA 结合数据与哈希核验（见 `reports/GRAPH-QA.md`）。");
report.push("- 独立 QA 报告：`reports/GRAPH-QA.md`（由未参与标注的独立 QA 撰写）；本校验报告不替代独立 QA 结论。");
report.push("");

const reportPath = reportArg ? path.resolve(process.cwd(), reportArg) : path.join(planDir, "reports", "GRAPH-VALIDATION.md");
if (writeReport) {
  fs.mkdirSync(path.dirname(reportPath), { recursive: true });
  fs.writeFileSync(reportPath, report.join("\n") + "\n", "utf8");
}
console.log(`知识网络：${errors.length ? "FAIL" : "PASS"}；${nodes.size} 个节点（v1 ${layerActual.v1} + extension ${layerActual.extension}）；本图涉及 ${touched.size} 个；边 ${graph.edges.length} 条；跨课程边 ${crossCourse} 条；跨方向边 ${crossDirection} 条；error ${errors.length} / warning ${warnings.length}`);
for (const id of expectedTypes) console.log(`  ${id}: ${expectedStats.byType[id]} 条`);
if (warnings.length) for (const w of warnings) console.log("提示：" + w);
if (errors.length) {
  for (const e of errors.slice(0, 80)) console.log("错误：" + e);
  if (errors.length > 80) console.log(`…其余 ${errors.length - 80} 条`);
  process.exit(1);
}
if (writeReport) console.log(`报告已写入：${path.relative(planDir, reportPath).replaceAll("\\", "/")}`);
