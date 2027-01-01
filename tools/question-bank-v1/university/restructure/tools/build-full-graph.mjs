#!/usr/bin/env node
/**
 * 合并 pilot + 13 组关系边草稿，生成 graph/relations.json。
 * 只读方案/草稿；写 graph/relations.json。
 * 校验结构、全节点覆盖、分组覆盖、先修无环；输出质量统计。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const graphDir = path.join(planDir, "graph");
const readJson = (p) => JSON.parse(fs.readFileSync(p, "utf8"));
const date =
  process.env.PLAN_DATE ||
  new Intl.DateTimeFormat("en-CA", { timeZone: "Asia/Shanghai", year: "numeric", month: "2-digit", day: "2-digit" }).format(new Date());

const groups = readJson(path.join(graphDir, "groups.json")).groups;
const taxonomy = readJson(path.join(planDir, "taxonomy-plan.json"));
const registry = readJson(path.join(graphDir, "relation-types.json"));
const pilot = readJson(path.join(graphDir, "relations.pilot.json"));
const types = new Map((registry.types || []).map((t) => [t.id, t]));
const allowedFields = new Set(["from", "to", "type", "strength", "source", "note"]);
const allowedStrengths = new Set(["strong", "medium", "weak"]);
const allowedSources = new Set(["editorial", "legacy-related", "derived"]);
const typeOrder = ["prerequisite", "appliesTo", "related", "contrast"];

const nodes = new Map();
const pointGroup = new Map();
const groupPoints = new Map(groups.map((g) => [g.id, new Set()]));
const coursesByGroup = new Map(groups.map((g) => [g.id, new Set(g.courseIds)]));
for (const d of taxonomy.directions) {
  for (const c of d.courses) {
    for (const ch of c.chapters) {
      for (const p of ch.points) {
        nodes.set(p.id, { title: p.title, courseId: c.id, directionId: d.id });
        const g = groups.find((x) => x.courseIds.includes(c.id));
        if (!g) throw new Error(`课程未归组：${c.id}`);
        pointGroup.set(p.id, g.id);
        groupPoints.get(g.id).add(p.id);
      }
    }
  }
}

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);
const edges = [];
const edgeByKey = new Map();
const conflicts = [];
const groupDraftEdges = new Map();
let duplicateCount = 0;

function addEdge(e, where, ownerGroup) {
  if (!e || typeof e !== "object") return err(`${where}: 边必须是对象`);
  for (const k of Object.keys(e)) if (!allowedFields.has(k)) err(`${where}: 不支持字段 ${k}`);
  const rt = types.get(e.type);
  if (!e.type || !rt) return err(`${where}: 未知关系类型 ${JSON.stringify(e.type)}`);
  if (!e.from || !e.to) return err(`${where}: 缺少 from/to`);
  if (e.from === e.to) err(`${where}: 自环 ${e.from}`);
  if (!nodes.has(e.from)) err(`${where}: 未知 from ${e.from}`);
  if (!nodes.has(e.to)) err(`${where}: 未知 to ${e.to}`);
  if (e.strength !== undefined && !allowedStrengths.has(e.strength)) err(`${where}: strength 非法`);
  if (e.source !== undefined && !allowedSources.has(e.source)) err(`${where}: source 非法`);
  if (rt.symmetric && !(e.from < e.to)) err(`${where}: 对称关系 ${e.type} 必须 from < to（${e.from}/${e.to}）`);
  const cf = rt.symmetric && e.from > e.to ? e.to : e.from;
  const ct = rt.symmetric && e.from > e.to ? e.from : e.to;
  const key = `${e.type}|${cf}|${ct}`;
  if (edgeByKey.has(key)) {
    duplicateCount++;
    const prev = edgeByKey.get(key);
    const differs = ["strength", "source", "note"].filter((k) => (prev.edge[k] ?? "") !== (e[k] ?? ""));
    if (differs.length) conflicts.push({ key, prev: prev.where, next: where, differs });
    return;
  }
  const norm = { from: e.from, to: e.to, type: e.type };
  if (e.strength !== undefined) norm.strength = e.strength;
  if (e.source !== undefined) norm.source = e.source;
  if (e.note !== undefined) norm.note = e.note;
  edges.push(norm);
  edgeByKey.set(key, { edge: norm, where });
}

// pilot first, then groups in groups.json order
for (const e of pilot.edges) addEdge(e, "pilot", null);
for (const g of groups) {
  const f = path.resolve(planDir, g.draftFile);
  if (!fs.existsSync(f)) {
    err(`缺少草稿 ${g.draftFile}（组 ${g.id}，${g.label}）`);
    continue;
  }
  const d = readJson(f);
  if (d.groupId !== g.id) err(`${g.draftFile}: groupId 应为 ${g.id}`);
  if (!Array.isArray(d.edges)) {
    err(`${g.draftFile}: 缺少 edges 数组`);
    continue;
  }
  groupDraftEdges.set(g.id, d.edges.length);
  for (let i = 0; i < d.edges.length; i++) addEdge(d.edges[i], `${g.draftFile}#${i}`, g.id);
}

// 先修环检测（全局）
function findCycle(edgesList) {
  const adj = new Map();
  for (const e of edgesList) {
    if (!adj.has(e.from)) adj.set(e.from, []);
    adj.get(e.from).push(e.to);
  }
  const state = new Map();
  const stack = [];
  function dfs(v) {
    state.set(v, 1);
    stack.push(v);
    for (const w of adj.get(v) || []) {
      if (state.get(w) === 1) return [...stack.slice(stack.indexOf(w)), w];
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
for (const rt of types.values()) {
  if (!rt.acyclic) continue;
  const cyc = findCycle(edges.filter((e) => e.type === rt.id));
  if (cyc) err(`关系类型 ${rt.id} 出现先修环：${cyc.join(" → ")}`);
}

// 全节点覆盖
const touched = new Set();
for (const e of edges) {
  touched.add(e.from);
  touched.add(e.to);
}
const isolated = [...nodes.keys()].filter((id) => !touched.has(id));
for (const id of isolated) err(`全量图存在未覆盖考点：${id} ${nodes.get(id)?.title || ""}`);

// 各组自有考点覆盖与涉及边
const groupStats = [];
for (const g of groups) {
  const own = groupPoints.get(g.id);
  const missing = [...own].filter((id) => !touched.has(id));
  for (const id of missing) err(`组 ${g.id} 仍有未覆盖考点：${id}`);
  const involving = edges.filter((e) => own.has(e.from) || own.has(e.to));
  const cross = involving.filter((e) => {
    const of = own.has(e.from), ot = own.has(e.to);
    return (of && !ot) || (!of && ot);
  });
  groupStats.push({
    id: g.id,
    label: g.label,
    ownPoints: own.size,
    draftEdges: groupDraftEdges.get(g.id) || 0,
    involvingEdges: involving.length,
    crossGroupEdges: cross.length,
    missing: missing.length,
  });
  if (cross.length === 0) warn(`组 ${g.id} 没有跨组边`);
  if (involving.length < own.size) warn(`组 ${g.id} 涉及边数 ${involving.length} 少于本组考点数 ${own.size}`);
}

// 连通分量（把所有关系视为无向连接，用于检查网络是否整体连通）
const adjAll = new Map([...nodes.keys()].map((id) => [id, new Set()]));
for (const e of edges) {
  adjAll.get(e.from).add(e.to);
  adjAll.get(e.to).add(e.from);
}
const visited = new Set();
const components = [];
for (const id of nodes.keys()) {
  if (visited.has(id)) continue;
  const comp = [];
  const stack = [id];
  visited.add(id);
  while (stack.length) {
    const v = stack.pop();
    comp.push(v);
    for (const w of adjAll.get(v)) {
      if (!visited.has(w)) {
        visited.add(w);
        stack.push(w);
      }
    }
  }
  components.push(comp);
}
components.sort((a, b) => b.length - a.length);

// 统计
const byType = {};
for (const e of edges) byType[e.type] = (byType[e.type] || 0) + 1;
let crossCourse = 0;
let crossGroup = 0;
for (const e of edges) {
  const a = nodes.get(e.from), b = nodes.get(e.to);
  if (a.courseId !== b.courseId) crossCourse++;
  if (pointGroup.get(e.from) !== pointGroup.get(e.to)) crossGroup++;
}
const stats = {
  nodes: nodes.size,
  groups: groups.length,
  edges: edges.length,
  byType,
  crossCourse,
  crossGroup,
  components: components.length,
  largestComponent: components[0]?.length || 0,
  duplicateEdgesSkipped: duplicateCount,
  duplicateNoteVariants: conflicts.length,
  warnings: warnings.length,
};

if (errors.length) {
  console.error(`合并失败：${errors.length} error / ${warnings.length} warning`);
  for (const e of errors.slice(0, 120)) console.error("- " + e);
  if (errors.length > 120) console.error(`…其余 ${errors.length - 120} 条从略`);
  process.exit(1);
}

const typeRank = new Map(typeOrder.map((t, i) => [t, i]));
edges.sort((a, b) => (typeRank.get(a.type) - typeRank.get(b.type)) || a.from.localeCompare(b.from) || a.to.localeCompare(b.to));
const out = {
  schemaVersion: "1.0",
  generatedAt: date,
  status: "full",
  description: `大学知识网络全量关系图：以 ${nodes.size} 个考点为节点，按 prerequisite/related/contrast/appliesTo 四类关系标注；由高数 pilot 与 ${groups.length} 个分组草稿合并去重，并按维护规范持续增补。`,
  nodeSource: "../taxonomy-plan.json",
  relationTypes: "relation-types.json",
  stats,
  edges,
};
fs.writeFileSync(path.join(graphDir, "relations.json"), JSON.stringify(out, null, 2) + "\n", "utf8");

console.log(`合并完成：${stats.nodes} 节点 / ${stats.edges} 边；跨课程 ${crossCourse}，跨组 ${crossGroup}；分量 ${stats.components}（最大 ${stats.largestComponent}）；去重 ${duplicateCount}；重复边备注差异 ${stats.duplicateNoteVariants}；warning ${warnings.length}`);
console.log("类型：" + Object.entries(byType).map(([k, v]) => `${k} ${v}`).join("、"));
console.log("各组：");
for (const g of groupStats) console.log(`  ${g.id} ${g.label}: 本组点 ${g.ownPoints}，草稿边 ${g.draftEdges}，涉及边 ${g.involvingEdges}，跨组边 ${g.crossGroupEdges}，未覆盖 ${g.missing}`);
if (conflicts.length) {
  console.log("重复边内容差异（保留首次出现，供复核）：");
  for (const c of conflicts.slice(0, 30)) console.log(`- ${c.key}: ${c.prev} vs ${c.next}（${c.differs.join("/")}）`);
}
if (warnings.length) {
  console.log("提示：");
  for (const w of warnings.slice(0, 50)) console.log("- " + w);
}
if (components.length > 1) {
  console.log("连通分量（各分量前 5 个节点）：");
  for (const c of components.slice(0, 12)) console.log(`- ${c.length}: ${c.slice(0, 5).join(", ")}${c.length > 5 ? " …" : ""}`);
}
