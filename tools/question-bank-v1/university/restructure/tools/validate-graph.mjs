#!/usr/bin/env node
/**
 * 校验知识网络试点/全量关系文件。
 *
 * 用法：
 *   node restructure/tools/validate-graph.mjs
 *   node restructure/tools/validate-graph.mjs --graph=graph/relations.pilot.json --write-report
 *   node restructure/tools/validate-graph.mjs --graph=graph/relations.json --write-report --report=reports/GRAPH-VALIDATION.md
 *
 * 校验内容：关系类型、端点、对称边规范化、重复边、强度/来源枚举、
 * 以及注册表中标记为 acyclic 的关系是否无环。只读图文件；仅在 --write-report 时写报告。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const fullGraph = path.join(planDir, "graph", "relations.json");
const pilotGraph = path.join(planDir, "graph", "relations.pilot.json");
const defaultGraph = fs.existsSync(fullGraph) ? fullGraph : pilotGraph;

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

const allowedTypes = new Set(["prerequisite", "related", "contrast", "appliesTo"]);
const allowedStrengths = new Set(["strong", "medium", "weak"]);
const allowedSources = new Set(["editorial", "legacy-related", "derived"]);
const allowedEdgeFields = new Set(["from", "to", "type", "strength", "source", "note"]);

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
if (!graph.schemaVersion) err("关系图缺少 schemaVersion");
if (!Array.isArray(graph.edges)) {
  err("关系图缺少 edges 数组");
  console.error("校验失败：关系图缺少 edges 数组");
  process.exit(1);
}

const registryPath = graph.relationTypes
  ? path.resolve(graphDir, graph.relationTypes)
  : path.join(graphDir, "relation-types.json");
const registry = readJson(registryPath, "关系类型注册表");
const typeById = new Map();
for (const t of registry.types || []) {
  if (!t.id) err("关系类型缺少 id");
  if (typeById.has(t.id)) err(`关系类型重复：${t.id}`);
  typeById.set(t.id, t);
  if (!allowedTypes.has(t.id)) warn(`注册表包含本校验器未内置处理的新类型：${t.id}（请同步更新校验器/查询代码）`);
  if (!["directed", "undirected"].includes(t.direction)) err(`关系类型 ${t.id} 的 direction 必须为 directed/undirected`);
  if (typeof t.symmetric !== "boolean") err(`关系类型 ${t.id} 缺少布尔型 symmetric`);
  if (typeof t.acyclic !== "boolean") err(`关系类型 ${t.id} 缺少布尔型 acyclic`);
}
if (typeById.size === 0) err("关系类型注册表为空");

const nodeSourcePath = graph.nodeSource
  ? path.resolve(graphDir, graph.nodeSource)
  : path.join(planDir, "taxonomy-plan.json");
const taxonomy = readJson(nodeSourcePath, "知识点数据");
if (!Array.isArray(taxonomy.directions)) {
  err("知识点数据缺少 directions（当前校验器按重构方案的 taxonomy-plan 结构读取节点）");
}
const nodes = new Map();
for (const d of taxonomy.directions || []) {
  for (const c of d.courses || []) {
    for (const ch of c.chapters || []) {
      for (const p of ch.points || []) {
        if (nodes.has(p.id)) err(`知识点 ID 重复：${p.id}`);
        nodes.set(p.id, {
          id: p.id,
          title: p.title,
          directionId: d.id,
          directionTitle: d.title,
          courseId: c.id,
          courseTitle: c.title,
          chapterNo: ch.no,
          chapterTitle: ch.title,
        });
      }
    }
  }
}
if (nodes.size === 0) err("没有读取到任何知识点节点");

const edgeKeys = new Map();
const pairTypes = new Map();
const byType = new Map();
const touched = new Set();
let crossCourse = 0;
let crossDirection = 0;
let selfLoop = 0;

graph.edges.forEach((e, i) => {
  const where = `edges[${i}]`;
  if (!e || typeof e !== "object" || Array.isArray(e)) {
    err(`${where}: 边必须是对象`);
    return;
  }
  const keys = Object.keys(e);
  for (const k of keys) {
    if (!allowedEdgeFields.has(k)) err(`${where}: 不支持的字段 ${k}`);
  }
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
  if (e.strength !== undefined && !allowedStrengths.has(e.strength)) {
    err(`${where}: strength 必须是 strong/medium/weak`);
  }
  if (e.source !== undefined && !allowedSources.has(e.source)) {
    err(`${where}: source 必须是 editorial/legacy-related/derived`);
  }
  if (e.note !== undefined && typeof e.note !== "string") err(`${where}: note 必须是字符串`);

  if (rt.symmetric) {
    if (!(e.from < e.to)) {
      err(`${where}: 对称关系 ${e.type} 必须按字典序存为 from < to（当前 ${e.from} / ${e.to}）`);
    }
  }
  const canonicalFrom = rt.symmetric && e.from > e.to ? e.to : e.from;
  const canonicalTo = rt.symmetric && e.from > e.to ? e.from : e.to;
  const key = `${e.type}|${canonicalFrom}|${canonicalTo}`;
  if (edgeKeys.has(key)) {
    err(`${where}: 重复边 ${key}（首次出现于 edges[${edgeKeys.get(key).index}]）`);
  } else {
    edgeKeys.set(key, { index: i, edge: e });
  }
  const pairKey = canonicalFrom < canonicalTo ? `${canonicalFrom}|${canonicalTo}` : `${canonicalTo}|${canonicalFrom}`;
  if (!pairTypes.has(pairKey)) pairTypes.set(pairKey, new Set());
  pairTypes.get(pairKey).add(e.type);

  if (!byType.has(e.type)) byType.set(e.type, { count: 0, directed: 0, symmetric: 0 });
  byType.get(e.type).count++;
  if (rt.symmetric) byType.get(e.type).symmetric++;
  else byType.get(e.type).directed++;
  touched.add(e.from);
  touched.add(e.to);
  if (nodes.has(e.from) && nodes.has(e.to)) {
    if (nodes.get(e.from).courseId !== nodes.get(e.to).courseId) crossCourse++;
    if (nodes.get(e.from).directionId !== nodes.get(e.to).directionId) crossDirection++;
  }
});

// 同对多关系提示（允许，但需要显式知道）
const multiTypePairs = [...pairTypes.entries()].filter(([, s]) => s.size > 1);
if (multiTypePairs.length) {
  warnings.push(`同一对知识点存在多种关系（允许，需确认语义；共 ${multiTypePairs.length} 对）：${multiTypePairs.map(([k, s]) => `${k} → ${[...s].join("+")}`).join("；")}`);
}

// 对注册表中声明 acyclic 的关系，按类型分别检查是否有向环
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
  if (cycle) {
    err(`关系类型 ${rt.id} 要求无环，但发现环：${cycle.join(" → ")}`);
  }
}

// 全量图要求所有节点至少出现在一条边中；试点图不要求全量覆盖。
const isolatedNodes = [...nodes.keys()].filter((id) => !touched.has(id));
if (graph.status !== "pilot") {
  for (const id of isolatedNodes) err(`全量图存在未覆盖考点：${id} ${nodes.get(id)?.title || ""}`);
}

// 全量图要求整体连通（忽略关系方向）；试点图不强制。
const undirectedAdj = new Map([...nodes.keys()].map((id) => [id, new Set()]));
for (const e of graph.edges) {
  if (!nodes.has(e.from) || !nodes.has(e.to)) continue;
  undirectedAdj.get(e.from).add(e.to);
  undirectedAdj.get(e.to).add(e.from);
}
const seen = new Set();
const components = [];
for (const start of nodes.keys()) {
  if (seen.has(start)) continue;
  const comp = [];
  const stack = [start];
  seen.add(start);
  while (stack.length) {
    const v = stack.pop();
    comp.push(v);
    for (const w of undirectedAdj.get(v)) {
      if (!seen.has(w)) {
        seen.add(w);
        stack.push(w);
      }
    }
  }
  components.push(comp);
}
components.sort((a, b) => b.length - a.length);
if (graph.status !== "pilot" && components.length > 1) {
  err(`全量图应为 1 个无向连通分量，实际 ${components.length} 个（最大分量 ${components[0]?.length || 0} 个节点）`);
}

const report = [];
report.push(`# 知识网络校验报告${graph.status === "pilot" ? "（试点）" : ""}`);
report.push("");
report.push(`- 图文件：\`${path.relative(planDir, graphPath).replaceAll("\\", "/")}\``);
report.push(`- 节点来源：\`${path.relative(planDir, nodeSourcePath).replaceAll("\\", "/")}\``);
report.push(`- 关系类型：\`${path.relative(planDir, registryPath).replaceAll("\\", "/")}\``);
report.push(`- 结论：**${errors.length ? "FAIL" : "PASS"}**（error ${errors.length} / warning ${warnings.length}）`);
report.push(`- 节点：${nodes.size} 个；本图涉及节点 ${touched.size} 个（${((touched.size / nodes.size) * 100).toFixed(1)}%）；边 ${graph.edges.length} 条`);
report.push(`- 未覆盖节点：${isolatedNodes.length} 个${isolatedNodes.length ? `（${isolatedNodes.slice(0, 10).join("、")}${isolatedNodes.length > 10 ? " …" : ""}）` : ""}`);
if (graph.status) report.push(`- 图状态：\`${graph.status}\`${graph.description ? `；${graph.description}` : ""}`);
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
report.push(`- 跨课程边：${crossCourse} 条；跨方向边：${crossDirection} 条；`);
report.push(`- 同一对节点存在多种关系的对数：${multiTypePairs.length} 对。`);
report.push(`- 无向连通分量：${components.length} 个${components.length ? `（最大分量 ${components[0].length} 个节点）` : ""}。`);
report.push("");
report.push("## 已执行的校验");
report.push("");
report.push("- 关系类型必须来自注册表；from/to 必须是 taxonomy 中的已知知识点；不允许自环；");
report.push("- 对称关系（related/contrast）按字典序 from < to 唯一存储；同类型重复边报错；不同关系类型允许共存；");
report.push("- strength/source 使用受控枚举；字段必须为白名单字段；");
report.push("- 注册表中 acyclic=true 的关系做有向环检测。");
report.push(`- ${graph.status === "pilot" ? "试点图不要求全节点覆盖" : `全量图要求 ${nodes.size} 个节点全部至少出现一次，且整体为 1 个无向连通分量`}。`);
report.push("");
report.push("## 错误");
report.push("");
if (errors.length) report.push(...errors.map((x) => `- ${x}`), ""); else report.push("无。", "");
report.push("## 提示");
report.push("");
if (warnings.length) report.push(...warnings.map((x) => `- ${x}`), ""); else report.push("无。", "");
report.push("## 说明");
report.push("");
report.push("- 本校验只验证结构、端点、方向和环，不判断每条关系在学科上是否成立；关系语义需由内容负责人/验证者审核。");
if (graph.status === "pilot") report.push(`- 试点图只覆盖部分高数考点与 1 条跨课程先修边，不要求覆盖全部 ${nodes.size} 个考点；覆盖率不是试点 PASS 的条件。`);
else report.push("- 全量图做结构、端点、方向、无环、全节点覆盖与整体连通校验；分组覆盖、跨组连接和关系语义由合并脚本、内容负责人和独立 QA 进一步检查。");
report.push("");

const reportPath = reportArg
  ? path.resolve(process.cwd(), reportArg)
  : path.join(planDir, "reports", graph.status === "pilot" ? "GRAPH-PILOT-VALIDATION.md" : "GRAPH-VALIDATION.md");
if (writeReport) {
  fs.mkdirSync(path.dirname(reportPath), { recursive: true });
  fs.writeFileSync(reportPath, report.join("\n") + "\n", "utf8");
}

console.log(`知识网络：${errors.length ? "FAIL" : "PASS"}；${nodes.size} 个节点；本图涉及 ${touched.size} 个；边 ${graph.edges.length} 条；跨课程边 ${crossCourse} 条；error ${errors.length} / warning ${warnings.length}`);
for (const [id, rt] of typeById) console.log(`  ${id}: ${(byType.get(id) || {}).count || 0} 条`);
if (warnings.length) for (const w of warnings) console.log("提示：" + w);
if (errors.length) {
  for (const e of errors.slice(0, 50)) console.log("错误：" + e);
  if (errors.length > 50) console.log(`…其余 ${errors.length - 50} 条`);
  process.exit(1);
}
if (writeReport) console.log(`报告已写入：${path.relative(planDir, reportPath).replaceAll("\\", "/")}`);
