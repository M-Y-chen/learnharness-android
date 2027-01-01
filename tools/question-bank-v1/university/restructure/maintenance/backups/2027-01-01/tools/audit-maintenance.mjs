#!/usr/bin/env node
/**
 * 大学知识网络持续维护审计（只读）。
 *
 * 对比当前 taxonomy-plan.json / graph/relations.json 与不可变基线快照，
 * 输出规模、增量、方向分布、图结构、违反维护不变量的项。
 * --json         输出 JSON（便于程序读取）
 * --write-status 额外生成 maintenance/STATUS.md（当前状态面板）
 *
 * 用法：node restructure/tools/audit-maintenance.mjs [--json] [--write-status]
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const maintDir = path.join(planDir, "maintenance");
const statePath = path.join(maintDir, "STATE.json");
const baselineDir = path.join(maintDir, "snapshots", "baseline-2027-01-01");
const readJson = (p) => JSON.parse(fs.readFileSync(p, "utf8"));
const rel = (p) => path.relative(planDir, p).replaceAll("\\", "/");
const now = new Date();
const date = new Intl.DateTimeFormat("en-CA", { timeZone: "Asia/Shanghai", year: "numeric", month: "2-digit", day: "2-digit" }).format(now);
const nowShanghai = new Intl.DateTimeFormat("sv-SE", { timeZone: "Asia/Shanghai", year: "numeric", month: "2-digit", day: "2-digit", hour: "2-digit", minute: "2-digit", second: "2-digit", hour12: false }).format(now);

const args = new Set(process.argv.slice(2));
const jsonMode = args.has("--json");
const writeStatus = args.has("--write-status");

const state = fs.existsSync(statePath) ? readJson(statePath) : {};
const taxonomy = readJson(path.join(planDir, "taxonomy-plan.json"));
const graph = readJson(path.join(planDir, "graph", "relations.json"));
const registry = readJson(path.join(planDir, "graph", "relation-types.json"));
const groups = readJson(path.join(planDir, "graph", "groups.json")).groups;
const baselineTax = readJson(path.join(baselineDir, "taxonomy-plan.json"));
const baselineGraph = readJson(path.join(baselineDir, "graph", "relations.json"));

function indexPlan(plan) {
  const directions = [];
  const courses = [];
  const chapters = [];
  const points = new Map();
  const courseById = new Map();
  for (const d of plan.directions || []) {
    const dir = { id: d.id, title: d.title, courses: [], chapters: 0, points: 0 };
    for (const c of d.courses || []) {
      const course = {
        id: c.id,
        title: c.title,
        directionId: d.id,
        directionTitle: d.title,
        chapters: 0,
        points: 0,
        oldQuestionPoints: 0,
      };
      for (const ch of c.chapters || []) {
        const chapter = { key: `${c.id}::${ch.title}`, courseId: c.id, courseTitle: c.title, directionId: d.id, no: ch.no, title: ch.title, points: [] };
        for (const p of ch.points || []) {
          const point = {
            id: p.id,
            title: p.title,
            courseId: c.id,
            courseTitle: c.title,
            directionId: d.id,
            directionTitle: d.title,
            chapterTitle: ch.title,
            chapterNo: ch.no,
            oldQuestionCount: Array.isArray(p.sourceQuestionIds) ? p.sourceQuestionIds.length : 0,
          };
          points.set(p.id, point);
          chapter.points.push(p.id);
          course.points++;
          course.oldQuestionPoints += point.oldQuestionCount > 0 ? 1 : 0;
          dir.points++;
        }
        course.chapters++;
        dir.chapters++;
        chapters.push(chapter);
      }
      courses.push(course);
      courseById.set(c.id, course);
      dir.courses.push(c.id);
    }
    directions.push(dir);
  }
  return { directions, courses, chapters, points, courseById };
}

const base = indexPlan(baselineTax);
const cur = indexPlan(taxonomy);

const groupOfPoint = new Map();
for (const g of groups) for (const cid of g.courseIds) {
  for (const [pid, p] of cur.points) if (p.courseId === cid) groupOfPoint.set(pid, g.id);
}

// ---------- 图统计（独立重算，不直接采信 relations.json.stats） ----------
const edges = Array.isArray(graph.edges) ? graph.edges : [];
const adj = new Map([...cur.points.keys()].map((id) => [id, new Set()]));
const incidentEdges = new Map([...cur.points.keys()].map((id) => [id, 0]));
const touched = new Set();
const byType = {};
const byStrength = {};
const bySource = {};
const pairTypes = new Map();
let crossCourse = 0;
let crossGroup = 0;
let unknownEndpoints = 0;
let selfLoops = 0;
const edgeKeys = new Set();

for (const e of edges) {
  byType[e.type] = (byType[e.type] || 0) + 1;
  byStrength[e.strength || "(missing)"] = (byStrength[e.strength || "(missing)"] || 0) + 1;
  bySource[e.source || "(missing)"] = (bySource[e.source || "(missing)"] || 0) + 1;
  const a = cur.points.get(e.from);
  const b = cur.points.get(e.to);
  if (!a || !b) {
    unknownEndpoints++;
    continue;
  }
  if (e.from === e.to) selfLoops++;
  if (a.courseId !== b.courseId) crossCourse++;
  if (groupOfPoint.get(e.from) !== groupOfPoint.get(e.to)) crossGroup++;
  adj.get(e.from).add(e.to);
  adj.get(e.to).add(e.from);
  incidentEdges.set(e.from, (incidentEdges.get(e.from) || 0) + 1);
  incidentEdges.set(e.to, (incidentEdges.get(e.to) || 0) + 1);
  touched.add(e.from);
  touched.add(e.to);
  edgeKeys.add(`${e.type}|${e.from}|${e.to}`);
  const [x, y] = e.from < e.to ? [e.from, e.to] : [e.to, e.from];
  const pk = `${x}|${y}`;
  if (!pairTypes.has(pk)) pairTypes.set(pk, new Set());
  pairTypes.get(pk).add(e.type);
}

// 无向连通分量
const visited = new Set();
const components = [];
for (const start of cur.points.keys()) {
  if (visited.has(start)) continue;
  const comp = [];
  const stack = [start];
  visited.add(start);
  while (stack.length) {
    const v = stack.pop();
    comp.push(v);
    for (const w of adj.get(v)) {
      if (!visited.has(w)) {
        visited.add(w);
        stack.push(w);
      }
    }
  }
  components.push(comp);
}
components.sort((a, b) => b.length - a.length);
const isolated = [...cur.points.keys()].filter((id) => !touched.has(id));
const degree1 = [...cur.points.keys()].filter((id) => incidentEdges.get(id) === 1);
const multiTypePairs = [...pairTypes.values()].filter((s) => s.size > 1).length;

// 先修（以及注册表中 acyclic=true 的类型）有向环检测
function findCycle(edgeList) {
  const g = new Map();
  for (const e of edgeList) {
    if (!g.has(e.from)) g.set(e.from, []);
    g.get(e.from).push(e.to);
  }
  const color = new Map();
  const stack = [];
  function dfs(v) {
    color.set(v, 1);
    stack.push(v);
    for (const w of g.get(v) || []) {
      if (color.get(w) === 1) return [...stack.slice(stack.indexOf(w)), w];
      if (!color.get(w)) {
        const found = dfs(w);
        if (found) return found;
      }
    }
    stack.pop();
    color.set(v, 2);
    return null;
  }
  for (const v of g.keys()) {
    if (!color.get(v)) {
      const found = dfs(v);
      if (found) return found;
    }
  }
  return null;
}
const cycleErrors = [];
for (const rt of registry.types || []) {
  if (!rt.acyclic) continue;
  const cycle = findCycle(edges.filter((e) => e.type === rt.id));
  if (cycle) cycleErrors.push(`${rt.id}: ${cycle.join(" → ")}`);
}

// ---------- 与基线的差异/不变量 ----------
const violations = [];
const baselinePointIds = new Set(base.points.keys());
const currentPointIds = new Set(cur.points.keys());
const missingPointIds = [...baselinePointIds].filter((id) => !currentPointIds.has(id));
if (missingPointIds.length) violations.push(`基线考点 ID 丢失或疑似重编号（${missingPointIds.length} 个）：${missingPointIds.slice(0, 12).join("、")}${missingPointIds.length > 12 ? " …" : ""}`);

const baselineCourseIds = new Set(base.courses.map((c) => c.id));
const currentCourseIds = new Set(cur.courses.map((c) => c.id));
const newCourses = [...currentCourseIds].filter((id) => !baselineCourseIds.has(id));
if (newCourses.length) violations.push(`出现基线外的新课程（需人工确认，维护任务不得自动增删课程）：${newCourses.join("、")}`);
const missingCourses = [...baselineCourseIds].filter((id) => !currentCourseIds.has(id));
if (missingCourses.length) violations.push(`基线课程丢失：${missingCourses.join("、")}`);

const baselineChapterKeys = new Set(base.chapters.map((c) => c.key));
const currentChapterKeys = new Set(cur.chapters.map((c) => c.key));
const missingChapterKeys = [...baselineChapterKeys].filter((k) => !currentChapterKeys.has(k));
if (missingChapterKeys.length) violations.push(`基线章节标题丢失或疑似改名（${missingChapterKeys.length} 个）：${missingChapterKeys.slice(0, 8).join("、")}${missingChapterKeys.length > 8 ? " …" : ""}`);
const newChapters = cur.chapters.filter((c) => !baselineChapterKeys.has(c.key));

// 基线各课程最大序号；新增考点必须是最大序号 + 1 的稳定追加（允许跨轮次继续递增）
const baselineMaxSeq = new Map();
for (const p of base.points.values()) {
  const suffix = p.id.slice(p.courseId.length + 1);
  const n = Number(suffix);
  baselineMaxSeq.set(p.courseId, Math.max(baselineMaxSeq.get(p.courseId) || 0, n));
}
const newPoints = [...cur.points.values()].filter((p) => !baselinePointIds.has(p.id));
const badNewIds = [];
for (const p of newPoints) {
  const pattern = new RegExp(`^${p.courseId.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}-\\d{2,}$`);
  const n = Number(p.id.slice(p.courseId.length + 1));
  if (!pattern.test(p.id) || !Number.isFinite(n)) badNewIds.push(`${p.id}（格式不符）`);
  else if (n <= (baselineMaxSeq.get(p.courseId) || 0)) badNewIds.push(`${p.id}（未大于基线最大序号 ${baselineMaxSeq.get(p.courseId) || 0}）`);
}
if (badNewIds.length) violations.push(`新增考点 ID 不符合稳定追加规则：${badNewIds.join("、")}`);

// 基线关系边不得被删除/改写（type/from/to 集合）；允许新增
const baselineEdgeKeys = new Set((baselineGraph.edges || []).map((e) => `${e.type}|${e.from}|${e.to}`));
const missingEdges = [...baselineEdgeKeys].filter((k) => !edgeKeys.has(k));
if (missingEdges.length) violations.push(`基线关系边丢失或被改写（${missingEdges.length} 条）：${missingEdges.slice(0, 8).join("；")}${missingEdges.length > 8 ? " …" : ""}`);
const addedEdgeKeys = [...edgeKeys].filter((k) => !baselineEdgeKeys.has(k));

// 追溯台账：所有较基线新增的考点/章节/边必须登记在 maintenance/ADDITIONS.json
const additionsPath = path.join(maintDir, "ADDITIONS.json");
const ledger = fs.existsSync(additionsPath) ? readJson(additionsPath) : null;
const ledgerEntries = Array.isArray(ledger?.entries) ? ledger.entries : [];
const recordedPointIds = new Set();
const recordedChapterKeys = new Set();
const recordedEdgeKeys = new Set();
for (const entry of ledgerEntries) {
  for (const p of entry.points || []) if (p.id) recordedPointIds.add(p.id);
  for (const c of entry.chapters || []) if (c.courseId && c.title) recordedChapterKeys.add(`${c.courseId}::${c.title}`);
  for (const e of entry.edges || []) if (e.type && e.from && e.to) recordedEdgeKeys.add(`${e.type}|${e.from}|${e.to}`);
}
const newPointIdSet = new Set(newPoints.map((p) => p.id));
const newChapterKeySet = new Set(newChapters.map((c) => c.key));
const unrecordedPoints = [...newPointIdSet].filter((id) => !recordedPointIds.has(id));
const unrecordedChapters = [...newChapterKeySet].filter((k) => !recordedChapterKeys.has(k));
const unrecordedEdges = addedEdgeKeys.filter((k) => !recordedEdgeKeys.has(k));
const stalePointRecords = [...recordedPointIds].filter((id) => !newPointIdSet.has(id));
const staleChapterRecords = [...recordedChapterKeys].filter((k) => !newChapterKeySet.has(k));
const staleEdgeRecords = [...recordedEdgeKeys].filter((k) => !addedEdgeKeys.includes(k));
if (unrecordedPoints.length) violations.push(`新增考点未登记到 maintenance/ADDITIONS.json：${unrecordedPoints.slice(0, 12).join("、")}${unrecordedPoints.length > 12 ? " …" : ""}`);
if (unrecordedChapters.length) violations.push(`新增章节未登记到 maintenance/ADDITIONS.json：${unrecordedChapters.slice(0, 8).join("、")}${unrecordedChapters.length > 8 ? " …" : ""}`);
if (unrecordedEdges.length) violations.push(`新增关系边未登记到 maintenance/ADDITIONS.json：${unrecordedEdges.slice(0, 8).join("；")}${unrecordedEdges.length > 8 ? " …" : ""}`);
if (stalePointRecords.length) violations.push(`maintenance/ADDITIONS.json 记录了当前并非新增的考点：${stalePointRecords.slice(0, 12).join("、")}${stalePointRecords.length > 12 ? " …" : ""}`);
if (staleChapterRecords.length) violations.push(`maintenance/ADDITIONS.json 记录了当前并非新增的章节：${staleChapterRecords.slice(0, 8).join("、")}${staleChapterRecords.length > 8 ? " …" : ""}`);
if (staleEdgeRecords.length) violations.push(`maintenance/ADDITIONS.json 记录了当前并非新增的关系边：${staleEdgeRecords.slice(0, 8).join("；")}${staleEdgeRecords.length > 8 ? " …" : ""}`);

if (unknownEndpoints) violations.push(`关系边含未知端点 ${unknownEndpoints} 条`);
if (selfLoops) violations.push(`关系边含自环 ${selfLoops} 条`);
if (isolated.length) violations.push(`存在未覆盖（零边）考点 ${isolated.length} 个：${isolated.slice(0, 12).join("、")}`);
if (components.length !== 1) violations.push(`全量图无向连通分量应为 1，实际 ${components.length} 个（最大 ${components[0]?.length || 0}）`);
if (cycleErrors.length) violations.push(`有向无环关系出现环：${cycleErrors.join("；")}`);

if (taxonomy.stats) {
  const checks = [
    ["directions", taxonomy.stats.directions, cur.directions.length],
    ["courses", taxonomy.stats.courses, cur.courses.length],
    ["chapters", taxonomy.stats.chapters, cur.chapters.length],
    ["points", taxonomy.stats.points, cur.points.size],
  ];
  for (const [k, expected, actual] of checks) {
    if (expected !== actual) violations.push(`taxonomy-plan.stats.${k}=${expected} 与实际 ${actual} 不一致`);
  }
}
if (graph.stats) {
  const checks = [
    ["nodes", graph.stats.nodes, cur.points.size],
    ["edges", graph.stats.edges, edges.length],
    ["crossCourse", graph.stats.crossCourse, crossCourse],
    ["crossGroup", graph.stats.crossGroup, crossGroup],
    ["components", graph.stats.components, components.length],
    ["largestComponent", graph.stats.largestComponent, components[0]?.length || 0],
  ];
  for (const [k, expected, actual] of checks) {
    if (expected !== actual) violations.push(`relations.json.stats.${k}=${expected} 与实际 ${actual} 不一致`);
  }
  for (const t of Object.keys(byType)) {
    if ((graph.stats.byType || {})[t] !== byType[t]) violations.push(`relations.json.stats.byType.${t}=${(graph.stats.byType || {})[t]} 与实际 ${byType[t]} 不一致`);
  }
}

// ---------- 方向/课程指标 ----------
const edgeTouchByDirection = new Map();
const internalEdgeByDirection = new Map();
for (const d of cur.directions) {
  edgeTouchByDirection.set(d.id, 0);
  internalEdgeByDirection.set(d.id, 0);
}
for (const e of edges) {
  const a = cur.points.get(e.from);
  const b = cur.points.get(e.to);
  if (!a || !b) continue;
  const dirs = new Set([a.directionId, b.directionId]);
  for (const id of dirs) edgeTouchByDirection.set(id, (edgeTouchByDirection.get(id) || 0) + 1);
  if (a.directionId === b.directionId) internalEdgeByDirection.set(a.directionId, (internalEdgeByDirection.get(a.directionId) || 0) + 1);
}
const directionRows = cur.directions.map((d) => {
  const baseDir = base.directions.find((x) => x.id === d.id);
  const addedPoints = [...cur.points.values()].filter((p) => p.directionId === d.id && !baselinePointIds.has(p.id)).length;
  return {
    id: d.id,
    title: d.title,
    courses: d.courses.length,
    chapters: d.chapters,
    points: d.points,
    addedPoints,
    addedChapters: newChapters.filter((c) => c.directionId === d.id).length,
    edgesTouching: edgeTouchByDirection.get(d.id) || 0,
    internalEdges: internalEdgeByDirection.get(d.id) || 0,
    baselinePoints: baseDir?.points || 0,
  };
});

const currentChapterCount = cur.chapters.length;
const baselineChapterCount = base.chapters.length;
const delta = {
  courses: cur.courses.length - base.courses.length,
  chapters: currentChapterCount - baselineChapterCount,
  points: cur.points.size - base.points.size,
  edges: edges.length - (baselineGraph.edges || []).length,
};

// ---------- 轮转 ----------
const rotation = state.rotation || { order: cur.directions.map((d) => d.id), cursor: 0 };
const order = rotation.order || [];
const cursor = ((rotation.cursor || 0) % Math.max(order.length, 1) + Math.max(order.length, 1)) % Math.max(order.length, 1);
const perRun = rotation.perRun || 2;
const nextFocusIds = [];
for (let i = 0; i < perRun && order.length; i++) nextFocusIds.push(order[(cursor + i) % order.length]);
const nextFocus = nextFocusIds.map((id) => ({ id, title: cur.directions.find((d) => d.id === id)?.title || id }));
const lastRun = state.lastRun || null;
const backlog = Array.isArray(state.backlog) ? state.backlog : [];

const result = {
  auditDate: date,
  generatedAt: nowShanghai + " +08:00",
  baselineDate: baselineTax.generatedAt || state.baseline?.date || "2027-01-01",
  current: {
    directions: cur.directions.length,
    courses: cur.courses.length,
    chapters: currentChapterCount,
    points: cur.points.size,
    oldQuestionPoints: [...cur.points.values()].filter((p) => p.oldQuestionCount > 0).length,
    newPoints: [...cur.points.values()].filter((p) => p.oldQuestionCount === 0).length,
    edges: edges.length,
    crossCourse,
    crossGroup,
    components: components.length,
    largestComponent: components[0]?.length || 0,
    isolatedPoints: isolated.length,
    degree1Points: degree1.length,
    multiTypePairs,
    byType,
    byStrength,
    bySource,
  },
  baseline: {
    directions: base.directions.length,
    courses: base.courses.length,
    chapters: baselineChapterCount,
    points: base.points.size,
    edges: (baselineGraph.edges || []).length,
    byType: (baselineGraph.edges || []).reduce((acc, e) => ((acc[e.type] = (acc[e.type] || 0) + 1), acc), {}),
    components: baselineGraph.stats?.components ?? null,
  },
  delta,
  directionRows,
  additions: {
    points: newPoints.map((p) => ({ id: p.id, title: p.title, courseId: p.courseId, courseTitle: p.courseTitle, chapterTitle: p.chapterTitle, directionId: p.directionId, directionTitle: p.directionTitle })),
    chapters: newChapters.map((c) => ({ courseId: c.courseId, courseTitle: c.courseTitle, title: c.title, no: c.no })),
    edges: edges.length - (baselineGraph.edges || []).length,
    ledgerEntries: ledgerEntries.length,
    unrecordedPoints: unrecordedPoints.length,
    unrecordedChapters: unrecordedChapters.length,
    unrecordedEdges: unrecordedEdges.length,
  },
  rotation: { order, cursor, perRun, nextFocus, lastRun, backlog },
  checks: { ok: violations.length === 0, violations },
  files: {
    baselineSnapshot: rel(baselineDir),
    state: rel(statePath),
    status: "maintenance/STATUS.md",
  },
};

if (jsonMode) {
  console.log(JSON.stringify(result, null, 2));
} else {
  console.log(`知识网络持续维护审计（${date}）`);
  console.log(`基线（${result.baselineDate}）：${base.directions.length} 方向 / ${base.courses.length} 课程 / ${base.chapters.length} 章 / ${base.points.size} 考点；${(baselineGraph.edges || []).length} 条边`);
  console.log(`当前：${cur.directions.length} 方向 / ${cur.courses.length} 课程 / ${currentChapterCount} 章 / ${cur.points.size} 考点；${edges.length} 条边`);
  console.log(`增量：+${delta.points} 考点 / +${delta.chapters} 章 / +${delta.edges} 边（新增课程 ${delta.courses}）`);
  console.log(`图结构：prerequisite ${byType.prerequisite || 0}、related ${byType.related || 0}、contrast ${byType.contrast || 0}、appliesTo ${byType.appliesTo || 0}；跨课程 ${crossCourse}、跨组 ${crossGroup}；连通分量 ${components.length}（最大 ${components[0]?.length || 0}）；未覆盖 ${isolated.length}；度-1 节点 ${degree1.length}；同对多关系 ${multiTypePairs} 对`);
  console.log(`强度/来源：${Object.entries(byStrength).map(([k, v]) => `${k} ${v}`).join("、")}；${Object.entries(bySource).map(([k, v]) => `${k} ${v}`).join("、")}`);
  console.log(`下一轮重点方向：${nextFocus.map((x) => `${x.title}（${x.id}）`).join("、") || "（未配置）"}`);
  if (lastRun) console.log(`上一轮：${lastRun.date || "?"}；重点 ${(lastRun.focus || []).map((id) => cur.directions.find((d) => d.id === id)?.title || id).join("、")}；增补 +${lastRun.addedPoints ?? 0} 点 / +${lastRun.addedChapters ?? 0} 章 / +${lastRun.addedEdges ?? 0} 边；报告 ${lastRun.report || "（未记录）"}`);
  else console.log("上一轮：尚未执行（当前为基线快照）");
  console.log(`方向分布：`);
  for (const d of directionRows) console.log(`  ${d.title}（${d.id}）：${d.courses} 课程 / ${d.chapters} 章 / ${d.points} 考点（较基线 +${d.addedPoints}）/ 涉及边 ${d.edgesTouching}`);
  if (newPoints.length) {
    console.log("较基线新增考点：");
    for (const p of newPoints) console.log(`  - ${p.id} ${p.title}（${p.courseTitle} · ${p.chapterTitle}）`);
  }
  if (newChapters.length) {
    console.log("较基线新增章节：");
    for (const c of newChapters) console.log(`  - ${c.courseTitle} 第 ${c.no} 章 ${c.title}`);
  }
  console.log(`检查：${violations.length ? "FAIL" : "PASS"}（${violations.length} 项违规）`);
  for (const v of violations) console.log("  - " + v);
}

// ---------- 生成 STATUS.md ----------
function fmtBacklogItem(item) {
  if (typeof item === "string") return item;
  const parts = [];
  if (item.date) parts.push(`[${item.date}]`);
  if (item.courseId || item.courseTitle) parts.push(item.courseTitle ? `${item.courseTitle}（${item.courseId || ""}）` : item.courseId);
  if (item.title) parts.push(item.title);
  else if (item.reason) parts.push(item.reason);
  const main = parts.join(" ").replace(/\s+/g, " ").trim();
  return item.reason && item.title ? `${main} —— ${item.reason}` : main;
}

if (writeStatus) {
  const md = [];
  md.push("# 大学知识网络持续维护 · 当前状态");
  md.push("");
  md.push(`> 自动生成：${nowShanghai}（Asia/Shanghai）；基线日期：${result.baselineDate}。  `);
  md.push("> 维护规范：[README.md](README.md)｜基线报告：[基线审计](reports/2027-01-01-baseline.md)｜最新每日报告：见下方“最近一轮”。  ");
  md.push("> 本页由 `tools/audit-maintenance.mjs --write-status` 从当前数据重算；基线（2027-01-01）的 README / KNOWLEDGE-GRAPH 叙述数字不代表当前总量。");
  md.push("");
  md.push("## 当前规模");
  md.push("");
  md.push("| 指标 | 基线（2027-01-01） | 当前 | 较基线增量 |");
  md.push("|---|---:|---:|---:|");
  md.push(`| 方向 | ${base.directions.length} | ${cur.directions.length} | ${cur.directions.length - base.directions.length >= 0 ? "+" : ""}${cur.directions.length - base.directions.length} |`);
  md.push(`| 课程 | ${base.courses.length} | ${cur.courses.length} | ${cur.courses.length - base.courses.length >= 0 ? "+" : ""}${cur.courses.length - base.courses.length} |`);
  md.push(`| 教材章 | ${base.chapters.length} | ${cur.chapters.length} | ${currentChapterCount - base.chapters.length >= 0 ? "+" : ""}${currentChapterCount - base.chapters.length} |`);
  md.push(`| 考点 | ${base.points.size} | ${cur.points.size} | ${delta.points >= 0 ? "+" : ""}${delta.points} |`);
  md.push(`| 关系边 | ${(baselineGraph.edges || []).length} | ${edges.length} | ${delta.edges >= 0 ? "+" : ""}${delta.edges} |`);
  md.push("");
  md.push(`- 现行关系边：prerequisite ${byType.prerequisite || 0}、related ${byType.related || 0}、contrast ${byType.contrast || 0}、appliesTo ${byType.appliesTo || 0}。`);
  md.push(`- 图结构：无向连通分量 ${components.length} 个（最大 ${components[0]?.length || 0} 节点）；零边节点 ${isolated.length} 个；度-1 节点 ${degree1.length} 个；同对多关系 ${multiTypePairs} 对。`);
  md.push(`- 有旧题可迁考点 ${result.current.oldQuestionPoints} 个；需新写考点 ${result.current.newPoints} 个（旧题映射未变）。`);
  md.push("");
  md.push("## 最近一轮");
  md.push("");
  if (lastRun) {
    md.push(`- 执行日期：${lastRun.date || "?"}${lastRun.finishedAt ? `（${lastRun.finishedAt}）` : ""}`);
    md.push(`- 重点方向：${(lastRun.focus || []).map((id) => cur.directions.find((d) => d.id === id)?.title || id).join("、") || "（未记录）"}`);
    md.push(`- 本轮增补：+${lastRun.addedPoints ?? 0} 考点 / +${lastRun.addedChapters ?? 0} 章 / +${lastRun.addedEdges ?? 0} 边`);
    if (lastRun.report) md.push(`- 报告：[${lastRun.report}](${lastRun.report.replace(/^maintenance\//, "")})`);
    if (lastRun.note) md.push(`- 说明：${lastRun.note}`);
  } else {
    md.push("- 尚未执行自动维护；当前即 2027-01-01 基线快照。");
  }
  md.push(`- 下一轮重点方向：${nextFocus.map((x) => `${x.title}（${x.id}）`).join("、") || "（未配置）"}`);
  md.push("");
  md.push("## 方向分布");
  md.push("");
  md.push("| 方向 | 课程 | 章 | 考点 | 较基线新增考点 | 较基线新增章 | 涉及边 |");
  md.push("|---|---:|---:|---:|---:|---:|---:|");
  for (const d of directionRows) md.push(`| ${d.title}（\`${d.id}\`） | ${d.courses} | ${d.chapters} | ${d.points} | +${d.addedPoints} | +${d.addedChapters} | ${d.edgesTouching} |`);
  md.push("");
  md.push("## 校验与不变量");
  md.push("");
  md.push(`- 本次审计：**${violations.length ? "FAIL" : "PASS"}**（${violations.length} 项违规）。`);
  md.push("- 审核项：基线 949 个考点 ID 全部保留；基线章节标题保留；基线边不删除；新增考点 ID 为稳定追加；图覆盖全部节点且为 1 个连通分量；先修无环；taxonomy/relations 统计与重算一致；新增点/章/边均登记在 ADDITIONS.json。");
  if (violations.length) for (const v of violations) md.push(`  - 违规：${v}`);
  md.push("- 详细结构校验见 [reports/PLAN-VALIDATION.md](../../reports/PLAN-VALIDATION.md) 与 [reports/GRAPH-VALIDATION.md](../../reports/GRAPH-VALIDATION.md)。");
  md.push("");
  md.push("## 待办 / backlog");
  md.push("");
  if (backlog.length) for (const item of backlog) md.push(`- ${fmtBacklogItem(item)}`);
  else md.push("- （空）");
  md.push("");
  md.push("## 说明");
  md.push("");
  md.push("- 本任务只维护大学 16 个专业方向的方案层与关系图；不改 `_shared/`、旧 v1、`kaoyan/`、旧题目与验证记录，不写新题、不迁移工作区。");
  md.push("- 高置信缺口自动增补；新课程、删除/合并既有考点、关系类型变更等需人工确认，只进入 backlog/报告。");
  fs.writeFileSync(path.join(maintDir, "STATUS.md"), md.join("\n") + "\n", "utf8");
  if (!jsonMode) console.log("状态面板已写入：maintenance/STATUS.md");
}

if (violations.length) process.exit(1);
