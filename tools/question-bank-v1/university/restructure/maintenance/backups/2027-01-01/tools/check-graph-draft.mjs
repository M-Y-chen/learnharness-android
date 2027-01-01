#!/usr/bin/env node
/**
 * 知识网络分组草稿自检。
 * 用法：node restructure/tools/check-graph-draft.mjs --group=A
 *       node restructure/tools/check-graph-draft.mjs --group=B2 --file=graph/drafts/group-b2-ee.json
 *
 * 只读草稿与方案；不写文件。A 组自动合并已保留的 pilot 15 条边进行覆盖率/边数检查。
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const graphDir = path.join(planDir, "graph");
let groupId = null;
let fileArg = null;
for (const arg of process.argv.slice(2)) {
  if (arg.startsWith("--group=")) groupId = arg.slice("--group=".length);
  else if (arg.startsWith("--file=")) fileArg = arg.slice("--file=".length);
  else if (!arg.startsWith("--")) fileArg = arg;
}
if (!groupId && !fileArg) {
  console.error("用法：node restructure/tools/check-graph-draft.mjs --group=A");
  process.exit(2);
}
const readJson = (p) => JSON.parse(fs.readFileSync(p, "utf8"));
const groups = readJson(path.join(graphDir, "groups.json")).groups;
const group = groupId ? groups.find((g) => g.id === groupId) : null;
if (groupId && !group) {
  console.error(`未知组：${groupId}（可用：${groups.map((g) => g.id).join("、")}）`);
  process.exit(2);
}
const draftPath = fileArg ? path.resolve(process.cwd(), fileArg) : path.resolve(planDir, group.draftFile);
const draft = readJson(draftPath);
const taxonomy = readJson(path.join(planDir, "taxonomy-plan.json"));
const registry = readJson(path.join(graphDir, "relation-types.json"));
const types = new Map((registry.types || []).map((t) => [t.id, t]));
const pilot = readJson(path.join(graphDir, "relations.pilot.json"));
const ownGroup = group || null;
const ownCourseIds = new Set(ownGroup?.courseIds || []);

const nodes = new Map();
const ownPointIds = new Set();
for (const d of taxonomy.directions) {
  for (const c of d.courses) {
    for (const ch of c.chapters) {
      for (const p of ch.points) {
        nodes.set(p.id, { title: p.title, courseId: c.id, chapterNo: ch.no, courseTitle: c.title });
        if (ownCourseIds.has(c.id)) ownPointIds.add(p.id);
      }
    }
  }
}

const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);
if (draft.groupId !== ownGroup?.id && groupId) err(`groupId 应为 ${groupId}，实际 ${JSON.stringify(draft.groupId)}`);
if (!Array.isArray(draft.edges)) {
  console.error("草稿缺少 edges 数组");
  process.exit(1);
}
if (!Array.isArray(draft.notes)) warn("建议提供 notes 数组（可为空）");

const allowedFields = new Set(["from", "to", "type", "strength", "source", "note"]);
const allowedStrengths = new Set(["strong", "medium", "weak"]);
const allowedSources = new Set(["editorial", "legacy-related", "derived"]);
const combined = [];
const sourceLabel = (i, isPilot) => `${isPilot ? "pilot" : "draft"}[${i}]`;

function collect(edges, isPilot) {
  edges.forEach((e, i) => {
    const where = sourceLabel(i, isPilot);
    if (!e || typeof e !== "object" || Array.isArray(e)) {
      err(`${where}: 边必须是对象`);
      return;
    }
    for (const k of Object.keys(e)) if (!allowedFields.has(k)) err(`${where}: 不支持字段 ${k}`);
    const rt = types.get(e.type);
    if (!e.type || !rt) {
      err(`${where}: 未知关系类型 ${JSON.stringify(e.type)}`);
      return;
    }
    if (!e.from || !e.to) {
      err(`${where}: 缺少 from/to`);
      return;
    }
    if (e.from === e.to) err(`${where}: 自环 ${e.from}`);
    if (!nodes.has(e.from)) err(`${where}: 未知 from ${e.from}`);
    if (!nodes.has(e.to)) err(`${where}: 未知 to ${e.to}`);
    if (e.strength !== undefined && !allowedStrengths.has(e.strength)) err(`${where}: strength 非法 ${e.strength}`);
    if (e.source !== undefined && !allowedSources.has(e.source)) err(`${where}: source 非法 ${e.source}`);
    if (e.note !== undefined && typeof e.note !== "string") err(`${where}: note 必须为字符串`);
    if (rt.symmetric) {
      if (!(e.from < e.to)) err(`${where}: 对称关系 ${e.type} 必须 from < to（${e.from}/${e.to}）`);
    }
    combined.push({ ...e, _where: where });
  });
}

// A 组的 pilot 是已通过校验并保留的关系；其他组只看草稿
if (groupId === "A") collect(pilot.edges, true);
collect(draft.edges, false);

const edgeKeys = new Map();
const byType = {};
const touched = new Set();
let crossGroup = 0;
let outsideOnly = 0;
for (const e of combined) {
  const rt = types.get(e.type);
  if (!rt) continue;
  const cf = rt.symmetric && e.from > e.to ? e.to : e.from;
  const ct = rt.symmetric && e.from > e.to ? e.from : e.to;
  const key = `${e.type}|${cf}|${ct}`;
  if (edgeKeys.has(key)) err(`重复边 ${key}（${edgeKeys.get(key)} 与 ${e._where}）`);
  else edgeKeys.set(key, e._where);
  byType[e.type] = (byType[e.type] || 0) + 1;
  touched.add(e.from);
  touched.add(e.to);
  const inOwnFrom = ownPointIds.has(e.from);
  const inOwnTo = ownPointIds.has(e.to);
  if (inOwnFrom || inOwnTo) {
    if (!(inOwnFrom && inOwnTo)) crossGroup++;
  } else {
    outsideOnly++;
  }
}

const uncovered = [...ownPointIds].filter((id) => !touched.has(id));
for (const id of uncovered) err(`本组考点未被覆盖：${id} ${nodes.get(id)?.title || ""}`);
if (outsideOnly) warn(`${outsideOnly} 条边的两端都不在本组课程内；请确认这些边确有必要`);
if (crossGroup === 0) warn("没有跨组边；请按指南补充至少 1 条高置信度的跨组/跨方向关系");
const targetEdgeCount = ownPointIds.size;
if (combined.length < targetEdgeCount) {
  warn(`合并 pilot 后边数 ${combined.length} 少于本组点数 ${targetEdgeCount}（A 组含 pilot；建议达到 1.0–1.6 倍）`);
} else if (combined.length > targetEdgeCount * 2) {
  warn(`边数 ${combined.length} 超过本组点数 ${targetEdgeCount} 的 2 倍；请确认无冗余关系`);
}

// 先修环检测（草稿 + A 的 pilot；只检查本组范围内可见的边，全局先修环由负责人最终校验）
function findCycle(edges) {
  const adj = new Map();
  for (const e of edges) {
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
  const cyc = findCycle(combined.filter((e) => e.type === rt.id));
  if (cyc) err(`关系类型 ${rt.id} 出现先修环：${cyc.join(" → ")}`);
}

console.log(`组 ${groupId || "(未指定)"}：草稿 ${draft.edges.length} 条${groupId === "A" ? " + pilot " + pilot.edges.length + " 条" : ""}，合并去重前 ${combined.length} 条；本组考点 ${ownPointIds.size} 个，已覆盖 ${ownPointIds.size - uncovered.length} 个；跨组边 ${crossGroup} 条；error ${errors.length} / warning ${warnings.length}`);
for (const [id, rt] of types) console.log(`  ${id}: ${byType[id] || 0} 条`);
if (errors.length) {
  console.log("错误：");
  for (const e of errors.slice(0, 80)) console.log("- " + e);
  if (errors.length > 80) console.log(`…其余 ${errors.length - 80} 条`);
}
if (warnings.length) {
  console.log("提示：");
  for (const w of warnings) console.log("- " + w);
}
process.exit(errors.length ? 1 : 0);
