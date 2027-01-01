#!/usr/bin/env node
/**
 * 合并 13 个组草稿，校验课程/章节/考点结构及旧题覆盖，生成完整方案与迁移表。
 * 支持持续维护：已有考点 ID 保持不变，新增考点使用同课程当前最大序号 + 1（stable-append-only）。
 * 只读旧题库；只写 restructure/ 下的方案文件。
 *
 * 用法：node university/restructure/tools/build-plan.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const date =
  process.env.PLAN_DATE ||
  new Intl.DateTimeFormat("en-CA", { timeZone: "Asia/Shanghai", year: "numeric", month: "2-digit", day: "2-digit" }).format(new Date());

function readJson(p) {
  return JSON.parse(fs.readFileSync(p, "utf8"));
}
function isNonEmptyString(v) {
  return typeof v === "string" && v.trim().length > 0;
}
function unique(arr) {
  return [...new Set(arr)];
}
function sortedByNo(a, b) {
  return (a.no ?? 0) - (b.no ?? 0);
}

const assignments = readJson(path.join(planDir, "assignments.json"));
const inventory = readJson(path.join(planDir, "legacy-inventory.json"));
const errors = [];
const warnings = [];
const err = (m) => errors.push(m);
const warn = (m) => warnings.push(m);

// ---------- 索引 ----------
const directionById = new Map(assignments.directions.map((d) => [d.id, d]));
const courseTitleById = new Map();
for (const d of assignments.directions) for (const c of d.courses) courseTitleById.set(c.id, c.title);
const groupById = new Map(assignments.groups.map((g) => [g.id, g]));
const oldQ = new Map();
const oldPointById = new Map();
const groupExpectedQ = new Map();
for (const g of inventory.groups) {
  const set = new Set();
  for (const p of g.points) {
    oldPointById.set(p.pointId, { ...p, groupId: g.id });
    for (const qid of p.questionIds) {
      if (oldQ.has(qid)) err(`旧题 ID 重复：${qid}`);
      oldQ.set(qid, { oldPointId: p.pointId, oldTitle: p.title, workspace: p.workspace, groupId: g.id });
      set.add(qid);
    }
  }
  groupExpectedQ.set(g.id, set);
}

// ---------- 读取并校验各组草稿 ----------
const allCourses = [];
const groupedCourses = new Map();
const groupStats = [];
const groupNotes = [];
const assignedQ = new Map();

for (const g of assignments.groups) {
  const file = path.join(planDir, g.draftFile);
  if (!fs.existsSync(file)) {
    err(`缺少草稿：${g.draftFile}（组 ${g.id}）`);
    continue;
  }
  let draft;
  try {
    draft = readJson(file);
  } catch (e) {
    err(`${g.draftFile}: JSON 解析失败：${e.message}`);
    continue;
  }
  if (draft.groupId !== g.id) err(`${g.draftFile}: groupId 应为 ${g.id}，实际 ${JSON.stringify(draft.groupId)}`);
  if (!Array.isArray(draft.courses)) {
    err(`${g.draftFile}: courses 必须是数组`);
    continue;
  }
  const draftCourseIds = draft.courses.map((c) => c.id);
  const expectedSet = new Set(g.courseIds);
  for (const cid of draftCourseIds) {
    if (!expectedSet.has(cid)) err(`${g.draftFile}: 出现本组之外的课程 ${cid}`);
  }
  for (const cid of g.courseIds) {
    if (!draftCourseIds.includes(cid)) err(`${g.draftFile}: 缺少课程 ${cid}`);
  }
  if (new Set(draftCourseIds).size !== draftCourseIds.length) err(`${g.draftFile}: 课程 ID 重复`);
  if (Array.isArray(draft.notes) && draft.notes.length) groupNotes.push({ groupId: g.id, label: g.label, notes: draft.notes });

  for (const cid of g.courseIds) {
    const c = draft.courses.find((x) => x.id === cid);
    if (!c) continue;
    const expectedTitle = courseTitleById.get(cid);
    if (!expectedTitle) {
      err(`${g.draftFile}: 未在分派表中定义的课程 ${cid}`);
      continue;
    }
    if (c.title !== expectedTitle) err(`${c.id}: 课程标题应为“${expectedTitle}”，实际“${c.title}”`);
    if (!isNonEmptyString(c.positioning)) err(`${c.id}: 缺少课程 positioning`);
    if (!Array.isArray(c.chapters) || c.chapters.length === 0) {
      err(`${c.id}: chapters 不能为空`);
      continue;
    }
    const chapterTitles = new Set();
    const pointTitles = new Set();
    const chapters = [...c.chapters].sort(sortedByNo);
    const usedPointIds = new Set();
    const pointIdPattern = new RegExp(`^${c.id.replace(/[.*+?^${}()|[\]\\]/g, "\\$&")}-\\d{2,}$`);
    const mergedChapters = [];
    for (let ci = 0; ci < chapters.length; ci++) {
      const ch = chapters[ci];
      if (ch.no !== ci + 1) err(`${c.id}: 章节号应从 1 连续编号，第 ${ci + 1} 个实际为 ${JSON.stringify(ch.no)}`);
      if (!isNonEmptyString(ch.title)) err(`${c.id}: 第 ${ci + 1} 章缺少标题`);
      if (chapterTitles.has(ch.title)) err(`${c.id}: 章标题重复“${ch.title}”`);
      chapterTitles.add(ch.title);
      if (!Array.isArray(ch.points) || ch.points.length === 0) {
        err(`${c.id} 第 ${ci + 1} 章: points 不能为空`);
        continue;
      }
      const mergedPoints = [];
      for (const p of ch.points) {
        const pidOk = typeof p.id === "string" && pointIdPattern.test(p.id);
        if (!pidOk) err(`${c.id}: 考点 ID 不符合 <courseId>-NN 形式：${JSON.stringify(p.id)}`);
        else if (usedPointIds.has(p.id)) err(`${c.id}: 考点 ID 重复：${p.id}`);
        else usedPointIds.add(p.id);
        const expectedPid = typeof p.id === "string" && p.id ? p.id : `${c.id}-??`;
        if (!isNonEmptyString(p.title)) err(`${expectedPid}: 缺少 title`);
        if (pointTitles.has(p.title)) err(`${c.id}: 考点标题重复“${p.title}”`);
        pointTitles.add(p.title);
        if (!isNonEmptyString(p.scope) || p.scope.trim().length < 6) err(`${expectedPid}: scope 缺失或过短`);
        if (!Array.isArray(p.keyPoints) || p.keyPoints.length < 3 || p.keyPoints.length > 5) {
          err(`${expectedPid}: keyPoints 应为 3–5 条，实际 ${Array.isArray(p.keyPoints) ? p.keyPoints.length : "非数组"}`);
        } else if (p.keyPoints.some((x) => !isNonEmptyString(x))) {
          err(`${expectedPid}: keyPoints 含空项`);
        }
        if (p.mappingNote !== undefined && typeof p.mappingNote !== "string") err(`${expectedPid}: mappingNote 必须是字符串`);
        if (!Array.isArray(p.sourceQuestionIds)) {
          err(`${expectedPid}: sourceQuestionIds 必须是数组`);
        }
        const sourceQuestionIds = Array.isArray(p.sourceQuestionIds) ? p.sourceQuestionIds : [];
        const sourcePointIds = [];
        for (const qid of sourceQuestionIds) {
          if (typeof qid !== "string") {
            err(`${expectedPid}: sourceQuestionIds 含非字符串`);
            continue;
          }
          const oq = oldQ.get(qid);
          if (!oq) {
            err(`${expectedPid}: 未知旧题 ${qid}`);
            continue;
          }
          if (oq.groupId !== g.id) err(`${expectedPid}: 旧题 ${qid} 属于组 ${oq.groupId}，不属于本组 ${g.id}`);
          if (assignedQ.has(qid)) {
            err(`旧题 ${qid} 被重复映射：${assignedQ.get(qid).pointId} 与 ${expectedPid}`);
          } else {
            assignedQ.set(qid, { pointId: expectedPid, courseId: c.id, groupId: g.id, oldPointId: oq.oldPointId });
          }
          if (!sourcePointIds.includes(oq.oldPointId)) sourcePointIds.push(oq.oldPointId);
        }
        mergedPoints.push({
          id: p.id,
          title: p.title,
          scope: p.scope,
          keyPoints: p.keyPoints,
          sourcePointIds,
          sourceQuestionIds,
          ...(p.mappingNote ? { mappingNote: p.mappingNote } : {}),
        });
      }
      mergedChapters.push({ no: ch.no, title: ch.title, points: mergedPoints });
    }
    const courseOldWorkspaces = [];
    for (const ch of mergedChapters) {
      for (const p of ch.points) {
        for (const qid of p.sourceQuestionIds) {
          const ws = oldQ.get(qid)?.workspace;
          if (ws && !courseOldWorkspaces.includes(ws)) courseOldWorkspaces.push(ws);
        }
      }
    }
    const pointCount = mergedChapters.reduce((n, ch) => n + ch.points.length, 0);
    const oldQuestionCount = mergedChapters.reduce((n, ch) => n + ch.points.reduce((m, p) => m + p.sourceQuestionIds.length, 0), 0);
    if (pointCount < 6) warn(`${c.id}: 考点数 ${pointCount} 少于 6`);
    if (pointCount > 25) warn(`${c.id}: 考点数 ${pointCount} 超过 25`);
    const merged = {
      id: c.id,
      title: c.title,
      directionId: g.directionIds.length === 1 ? g.directionIds[0] : undefined,
      positioning: c.positioning.trim(),
      examCodes: assignments.directions.flatMap((d) => d.courses).find((x) => x.id === c.id)?.examCodes || [],
      legacySubjectIds: courseOldWorkspaces,
      chapterCount: mergedChapters.length,
      pointCount,
      oldQuestionCount,
      newPointCount: mergedChapters.reduce((n, ch) => n + ch.points.filter((p) => p.sourceQuestionIds.length === 0).length, 0),
      chapters: mergedChapters,
    };
    // 方向归属由分派表保证：一个课程只属一个方向
    for (const d of assignments.directions) {
      if (d.courses.some((x) => x.id === c.id)) merged.directionId = d.id;
    }
    allCourses.push(merged);
    groupedCourses.set(g.id, [...(groupedCourses.get(g.id) || []), merged]);
  }
}

// ---------- 全局校验 ----------
const mappedQ = new Set(assignedQ.keys());
for (const [qid] of oldQ) {
  if (!mappedQ.has(qid)) err(`旧题未映射：${qid}`);
}
for (const g of inventory.groups) {
  const expected = groupExpectedQ.get(g.id);
  const actual = new Set();
  for (const c of allCourses) {
    for (const ch of c.chapters) for (const p of ch.points) {
      for (const qid of p.sourceQuestionIds) {
        if (oldQ.get(qid)?.groupId === g.id) actual.add(qid);
      }
    }
  }
  for (const qid of expected) if (!actual.has(qid)) err(`组 ${g.id} 缺少旧题映射：${qid}`);
  for (const qid of actual) if (!expected.has(qid)) err(`组 ${g.id} 出现不该有的旧题：${qid}`);
}

// 旧点 → 新点 / 新课程 映射
const oldPointTargets = new Map();
for (const [qid, target] of assignedQ) {
  const oq = oldQ.get(qid);
  if (!oq) continue;
  if (!oldPointTargets.has(oq.oldPointId)) oldPointTargets.set(oq.oldPointId, { questionTargets: new Map(), questions: [] });
  const rec = oldPointTargets.get(oq.oldPointId);
  if (!rec.questionTargets.has(target.pointId)) rec.questionTargets.set(target.pointId, []);
  rec.questionTargets.get(target.pointId).push(qid);
  rec.questions.push(qid);
}
for (const [pid, p] of oldPointById) {
  if (!oldPointTargets.has(pid)) err(`旧知识点没有任何旧题映射：${pid}`);
}
// 旧点关联新课程
const coursePointMap = new Map();
for (const c of allCourses) for (const ch of c.chapters) for (const p of ch.points) coursePointMap.set(p.id, { course: c, point: p, chapter: ch });

// 检查新点旧题集中度
for (const c of allCourses) {
  for (const ch of c.chapters) for (const p of ch.points) {
    if (p.sourceQuestionIds.length > 4) {
      warn(`考点 ${p.id}（${p.title}）承接 ${p.sourceQuestionIds.length} 道旧题，超过 4 题，迁移时需确认是否拆分或评估容量`);
    }
  }
}
for (const [pid, rec] of oldPointTargets) {
  if (rec.questionTargets.size > 1) {
    const p = oldPointById.get(pid);
    // 这是预期的拆分，只做记录，不算错误；要求在迁移表中可见。
  }
}
for (const [qid] of oldQ) {
  const target = assignedQ.get(qid);
  if (!target) continue;
  const oldp = oldQ.get(qid);
  if (oldp.groupId !== target.groupId) err(`旧题 ${qid} 映射到其他组`);
}

const oldPointRows = [...oldPointTargets.entries()]
  .map(([pid, rec]) => {
    const op = oldPointById.get(pid);
    const targets = [...rec.questionTargets.entries()].map(([targetPid, qids]) => {
      const tp = coursePointMap.get(targetPid);
      return {
        pointId: targetPid,
        pointTitle: tp?.point.title || "",
        courseId: tp?.course.id || "",
        courseTitle: tp?.course.title || "",
        questionIds: qids,
        count: qids.length,
      };
    });
    return {
      oldPointId: pid,
      oldTitle: op.title,
      oldWorkspace: op.workspace,
      legacyLayer: op.legacyLayer,
      groupId: op.groupId,
      oldQuestionCount: rec.questions.length,
      targets,
    };
  })
  .sort((a, b) => a.groupId.localeCompare(b.groupId) || a.oldWorkspace.localeCompare(b.oldWorkspace) || a.oldPointId.localeCompare(b.oldPointId));

// ---------- 统计 ----------
const stats = {
  directions: assignments.directions.length,
  courses: allCourses.length,
  chapters: allCourses.reduce((n, c) => n + c.chapterCount, 0),
  points: allCourses.reduce((n, c) => n + c.pointCount, 0),
  legacyPoints: oldPointById.size,
  legacyQuestions: oldQ.size,
  mappedQuestions: mappedQ.size,
  pointsWithOldQuestions: allCourses.reduce((n, c) => n + c.chapters.reduce((m, ch) => m + ch.points.filter((p) => p.sourceQuestionIds.length > 0).length, 0), 0),
  newPoints: allCourses.reduce((n, c) => n + c.newPointCount, 0),
  estimatedNewQuestionsAt3: null,
  estimatedNewQuestionsAt4: null,
  estimatedNewQuestionsAt3LowerBound: null,
  estimatedNewQuestionsAt4LowerBound: null,
};
function capacityNewQuestions(course, perPoint) {
  return course.chapters.reduce(
    (n, ch) => n + ch.points.reduce((m, p) => m + Math.max(0, perPoint - p.sourceQuestionIds.length), 0),
    0
  );
}
// 主口径：逐考点补齐到 k 题（已有旧题超过 k 的不倒扣）；另保留总量公式作为下界。
stats.estimatedNewQuestionsAt3 = allCourses.reduce((n, c) => n + capacityNewQuestions(c, 3), 0);
stats.estimatedNewQuestionsAt4 = allCourses.reduce((n, c) => n + capacityNewQuestions(c, 4), 0);
stats.estimatedNewQuestionsAt3LowerBound = stats.points * 3 - stats.legacyQuestions;
stats.estimatedNewQuestionsAt4LowerBound = stats.points * 4 - stats.legacyQuestions;

const groupStatsRows = assignments.groups.map((g) => {
  const cs = groupedCourses.get(g.id) || [];
  return {
    id: g.id,
    label: g.label,
    ownerAgent: g.ownerAgent,
    courses: cs.length,
    chapters: cs.reduce((n, c) => n + c.chapterCount, 0),
    points: cs.reduce((n, c) => n + c.pointCount, 0),
    oldPoints: g.legacyPointCount,
    oldQuestions: g.legacyQuestionCount,
    newPoints: cs.reduce((n, c) => n + c.newPointCount, 0),
  };
});

const directionStatsRows = assignments.directions.map((d) => {
  const cs = allCourses.filter((c) => c.directionId === d.id);
  return {
    id: d.id,
    title: d.title,
    courses: cs.length,
    chapters: cs.reduce((n, c) => n + c.chapterCount, 0),
    points: cs.reduce((n, c) => n + c.pointCount, 0),
    oldQuestions: cs.reduce((n, c) => n + c.oldQuestionCount, 0),
    newPoints: cs.reduce((n, c) => n + c.newPointCount, 0),
  };
});

if (errors.length) {
  console.error(`方案校验失败：${errors.length} 个 error，${warnings.length} 个 warning`);
  for (const e of errors.slice(0, 120)) console.error("- " + e);
  if (errors.length > 120) console.error(`…其余 ${errors.length - 120} 条从略`);
  process.exit(1);
}

// ---------- 组装 taxonomy-plan.json ----------
const dirs = assignments.directions.map((d) => ({
  id: d.id,
  title: d.title,
  category: d.category,
  examCodes: d.examCodes,
  examPapers: d.examPapers,
  positioning: d.positioning,
  courses: d.courses.map((c) => allCourses.find((x) => x.id === c.id)),
}));
const taxonomyPlan = {
  version: "university-restructure-plan-1.1",
  status: "proposal",
  generatedAt: date,
  stageId: "university",
  title: "大学课程工作区重构方案",
  description: `按“考研科目/课程拆分工作区、名称不带考研、以教材章节与考研考点细化知识点”的方向，将原 6 个 v1 工作区和 17 个 kaoyan 工作区重组为 ${stats.directions} 个方向、${stats.courses} 个课程工作区；每个工作区再按教材章分组，章下设置独立考研考点。本文件是方案，不是已迁移题库；支持按维护规范持续增补。`,
  structure: {
    workUnit: "course",
    futureWorkspacePath: "university/workspaces/<courseId>/",
    levels: ["direction", "course", "chapter", "point"],
    note: "direction 只用于分组；未来工作区是 course；chapter 只用于组织；point 是写题与验证的最小单位。持续维护采用 stable-append-only：基线 949 个考点 ID 保持不变，新增考点使用同课程当前最大序号 + 1，不重编号已有考点。",
    idPolicy: "stable-append-only",
    maintenancePolicy: "maintenance/README.md",
    baselineSnapshot: "maintenance/snapshots/baseline-2027-01-01",
  },
  stats,
  directions: dirs,
  notes: groupNotes,
};
fs.writeFileSync(path.join(planDir, "taxonomy-plan.json"), JSON.stringify(taxonomyPlan, null, 2) + "\n", "utf8");

// ---------- 人读清单 ----------
const md = [];
md.push("# 大学课程/章节/考点清单（方案）");
md.push("");
md.push("> 状态：方案持续维护中（基线 2027-01-01，按 maintenance/README.md 每日增补）；尚未迁移旧题库或写新题。");
md.push("> 结构：方向 → 课程工作区 → 教材章 → 独立考研考点。一个课程未来对应一个独立工作区。");
md.push("");
md.push("## 规模");
md.push("");
md.push(`- **${stats.directions} 个方向 / ${stats.courses} 门课程工作区 / ${stats.chapters} 个教材章 / ${stats.points} 个考点**`);
md.push(`- 旧内容：${stats.legacyPoints} 个知识点、${stats.legacyQuestions} 道题，已全部给出映射；${stats.pointsWithOldQuestions} 个考点有旧题可迁，${stats.newPoints} 个考点需新写。`);
md.push(`- 若按每考点容量补齐：每点 3 题需新增 ${stats.estimatedNewQuestionsAt3} 题，每点 4 题需新增 ${stats.estimatedNewQuestionsAt4} 题（总量下界公式为 ${stats.estimatedNewQuestionsAt3LowerBound} / ${stats.estimatedNewQuestionsAt4LowerBound} 题；题量模板待确认）。`);
md.push("");
md.push("## 方向总览");
md.push("");
md.push("| 方向 | 代码/卷种 | 课程工作区 | 章 | 考点 | 旧题 | 需新写考点 |");
md.push("|---|---|---:|---:|---:|---:|---:|");
for (const d of directionStatsRows) {
  const dir = directionById.get(d.id);
  md.push(`| ${d.title} | ${dir.examCodes.join("；")} | ${d.courses} | ${d.chapters} | ${d.points} | ${d.oldQuestions} | ${d.newPoints} |`);
}
md.push(`| **合计** | — | **${stats.courses}** | **${stats.chapters}** | **${stats.points}** | **${stats.legacyQuestions}** | **${stats.newPoints}** |`);
md.push("");
md.push("## 详细清单");
md.push("");
let dirIdx = 0;
for (const d of dirs) {
  dirIdx++;
  md.push(`### ${dirIdx}. ${d.title}（${d.category}）`);
  md.push("");
  md.push(`- 考试代码/卷种：${d.examCodes.join("；")}`);
  md.push(`- 定位：${d.positioning}`);
  md.push("");
  let courseIdx = 0;
  for (const c of d.courses) {
    courseIdx++;
    md.push(`#### ${dirIdx}.${courseIdx} ${c.title}（\`${c.id}\`）`);
    md.push("");
    md.push(`- 定位：${c.positioning}`);
    md.push(`- 规模：${c.chapterCount} 章 / ${c.pointCount} 个考点；旧题 ${c.oldQuestionCount} 道；需新写考点 ${c.newPointCount} 个`);
    md.push(`- 旧题来源：${c.legacySubjectIds.length ? c.legacySubjectIds.map((x) => `\`${x}\``).join("、") : "无（全部新写）"}`);
    md.push("");
    for (const ch of c.chapters) {
      md.push(`**第 ${ch.no} 章 ${ch.title}**`);
      md.push("");
      for (const p of ch.points) {
        const oldCount = p.sourceQuestionIds.length;
        md.push(`- \`${p.id}\` **${p.title}**（${oldCount ? `旧题 ${oldCount} 道` : "新考点"}）：${p.scope}`);
        md.push(`  - 要点：${p.keyPoints.join("；")}`);
        if (p.mappingNote) md.push(`  - 迁移说明：${p.mappingNote}`);
      }
      md.push("");
    }
  }
}
fs.writeFileSync(path.join(planDir, "COURSE-CHAPTERS.md"), md.join("\n") + "\n", "utf8");

// ---------- 课程/章节/考点速览（只列标题，便于快速审阅） ----------
const outline = [];
outline.push("# 大学课程/章节/考点速览（方案）");
outline.push("");
outline.push("> 状态：方案持续维护中（基线 2027-01-01，按 maintenance/README.md 每日增补）；尚未迁移旧题库或写新题。");
outline.push(`> 本文件用于快速审阅 **${stats.courses} 门课程工作区、${stats.chapters} 个教材章、${stats.points} 个考点**的标题与分布；每个考点的范围、要点与旧题明细见 [COURSE-CHAPTERS.md](COURSE-CHAPTERS.md) 和 [taxonomy-plan.json](taxonomy-plan.json)。`);
outline.push("");
outline.push("## 方向总览");
outline.push("");
outline.push("| 方向 | 课程工作区 | 章 | 考点 | 旧题可迁考点 | 需新写考点 |");
outline.push("|---|---:|---:|---:|---:|---:|");
for (const d of directionStatsRows) {
  const dir = directionById.get(d.id);
  const withOld = allCourses
    .filter((c) => c.directionId === d.id)
    .reduce((n, c) => n + c.chapters.reduce((m, ch) => m + ch.points.filter((p) => p.sourceQuestionIds.length > 0).length, 0), 0);
  outline.push(`| ${d.title} | ${d.courses} | ${d.chapters} | ${d.points} | ${withOld} | ${d.newPoints} |`);
}
const totalWithOld = allCourses.reduce((n, c) => n + c.chapters.reduce((m, ch) => m + ch.points.filter((p) => p.sourceQuestionIds.length > 0).length, 0), 0);
outline.push(`| **合计** | **${stats.courses}** | **${stats.chapters}** | **${stats.points}** | **${totalWithOld}** | **${stats.newPoints}** |`);
outline.push("");
outline.push("## 课程与章节目录");
outline.push("");
let odi = 0;
for (const d of dirs) {
  odi++;
  outline.push(`### ${odi}. ${d.title}（${d.category}）`);
  outline.push("");
  outline.push(`- 考试代码/卷种：${d.examCodes.join("；")}`);
  outline.push(`- 方向定位：${d.positioning}`);
  outline.push("");
  let oci = 0;
  for (const c of d.courses) {
    oci++;
    outline.push(`#### ${odi}.${oci} ${c.title}（\`${c.id}\`）`);
    outline.push("");
    outline.push(`- 定位：${c.positioning}`);
    outline.push(`- 规模：${c.chapterCount} 章 / ${c.pointCount} 个考点；旧题 ${c.oldQuestionCount} 道；需新写考点 ${c.newPointCount} 个`);
    outline.push("- 章节目录：");
    for (const ch of c.chapters) {
      const oldPts = ch.points.filter((p) => p.sourceQuestionIds.length > 0).length;
      outline.push(`  - 第 ${ch.no} 章 ${ch.title}（${ch.points.length} 个考点${oldPts ? `，旧题可迁 ${oldPts} 个` : "，暂无旧题"}）：${ch.points.map((p) => p.title).join("；")}`);
    }
    outline.push("");
  }
}
outline.push("## 使用说明");
outline.push("");
outline.push("- 本表只列标题与数量；`COURSE-CHAPTERS.md` 提供每个考点的范围、要点与旧题迁移说明；`taxonomy-plan.json` 提供结构化数据。");
outline.push("- 新写考点数按“没有旧题可迁”统计；有旧题的考点也可能需要按新口径改写或补题。");
outline.push("- 本方案不含新题；是否按 3 题/点或 4 题/点补齐，以及先做哪些课程，留待确认。");
outline.push("");
fs.writeFileSync(path.join(planDir, "COURSE-OUTLINE.md"), outline.join("\n") + "\n", "utf8");

// ---------- 迁移映射 CSV ----------
const csvEscape = (v) => `"${String(v ?? "").replaceAll('"', '""')}"`;
const csvRows = [["oldWorkspace", "oldPointId", "oldPointTitle", "oldQuestionId", "targetCourseId", "targetCourseTitle", "targetPointId", "targetPointTitle"]];
for (const row of oldPointRows) {
  for (const t of row.targets) {
    for (const qid of t.questionIds) {
      csvRows.push([row.oldWorkspace, row.oldPointId, row.oldTitle, qid, t.courseId, t.courseTitle, t.pointId, t.pointTitle]);
    }
  }
}
fs.writeFileSync(
  path.join(planDir, "question-migration-map.csv"),
  "\uFEFF" + csvRows.map((r) => r.map(csvEscape).join(",")).join("\n") + "\n",
  "utf8"
);

// ---------- 迁移映射 MD ----------
const mm = [];
mm.push("# 旧知识点与旧题迁移映射（方案）");
mm.push("");
mm.push("> 状态：归属方案，不是迁移结果；旧目录尚未改动。迁移时要重新核对题干、答案、解析与目标考点的匹配。");
mm.push("");
mm.push("## 1. 总览");
mm.push("");
mm.push(`- 旧知识点 **${stats.legacyPoints}** 个，旧题 **${stats.legacyQuestions}** 道；全部给出且仅给出一次目标考点映射。`);
mm.push(`- 新方案共 **${stats.points}** 个考点，其中 **${stats.pointsWithOldQuestions}** 个有旧题可迁，**${stats.newPoints}** 个需新写。`);
mm.push("- 同一个旧点可以按题拆到多个新考点；一个旧点下的旧题全部保留，题号不改内容、只在新结构中重新定位。");
mm.push("");
mm.push("## 2. 按组统计");
mm.push("");
mm.push("| 组 | 方向/课程 | 课程 | 章 | 考点 | 旧点 | 旧题 | 需新写考点 |");
mm.push("|---|---|---:|---:|---:|---:|---:|---:|");
for (const g of groupStatsRows) {
  mm.push(`| ${g.id} | ${g.label} | ${g.courses} | ${g.chapters} | ${g.points} | ${g.oldPoints} | ${g.oldQuestions} | ${g.newPoints} |`);
}
mm.push("");
mm.push("## 3. 按旧工作区的逐点映射");
mm.push("");
const workspaces = [...new Set(oldPointRows.map((r) => r.oldWorkspace))];
for (const ws of workspaces) {
  const rows = oldPointRows.filter((r) => r.oldWorkspace === ws);
  mm.push(`### ${ws}`);
  mm.push("");
  mm.push("| 旧 pointId | 旧知识点 | 旧题数 | 目标课程/考点（接收旧题数） |");
  mm.push("|---|---|---:|---|");
  for (const r of rows) {
    const targets = r.targets.map((t) => `\`${t.pointId}\` ${t.courseTitle}·${t.pointTitle}（${t.count} 题）`).join("<br>");
    mm.push(`| \`${r.oldPointId}\` | ${r.oldTitle} | ${r.oldQuestionCount} | ${targets} |`);
  }
  mm.push("");
}
mm.push("## 4. 旧点拆分情况");
mm.push("");
const splitPoints = oldPointRows.filter((r) => r.targets.length > 1);
mm.push(`共 **${splitPoints.length}** 个旧知识点被拆到多个新考点。以下列出这些点，迁移实施时需逐题核对：`);
mm.push("");
for (const r of splitPoints) {
  mm.push(`- \`${r.oldPointId}\` ${r.oldTitle}：${r.targets.map((t) => `\`${t.pointId}\`（${t.count} 题）`).join("、")}`);
}
mm.push("");
mm.push("## 5. 各课程新写缺口");
mm.push("");
mm.push("| 课程 | 章节 | 考点 | 旧题 | 有旧题考点 | 需新写考点 | 按 3 题补齐新增 | 按 4 题补齐新增 |");
mm.push("|---|---:|---:|---:|---:|---:|---:|---:|");
for (const c of allCourses) {
  const newQ = c.chapters.reduce((n, ch) => n + ch.points.filter((p) => p.sourceQuestionIds.length === 0).length, 0);
  const oldQuestionPoints = c.chapters.reduce((n, ch) => n + ch.points.filter((p) => p.sourceQuestionIds.length > 0).length, 0);
  const need3 = capacityNewQuestions(c, 3);
  const need4 = capacityNewQuestions(c, 4);
  mm.push(`| ${c.title}（\`${c.id}\`） | ${c.chapterCount} | ${c.pointCount} | ${c.oldQuestionCount} | ${oldQuestionPoints} | ${newQ} | ${need3} | ${need4} |`);
}
mm.push("");
mm.push(`> 新增题数按“每个考点补齐到 3 / 4 题”逐点计算；已有旧题超过该题量的考点不倒扣。若改用总量公式 \`${stats.points}×k−${stats.legacyQuestions}\`，按 3 / 4 题的下界分别为 ${stats.points * 3 - stats.legacyQuestions} / ${stats.points * 4 - stats.legacyQuestions} 题。以上均不含旧题改写与验证返修，实际题量以下一阶段确认的题量模板为准。`);
mm.push("");
fs.writeFileSync(path.join(planDir, "MIGRATION-MAP.md"), mm.join("\n") + "\n", "utf8");

// ---------- 校验报告 ----------
const report = [];
report.push("# 大学重构方案校验报告");
report.push("");
report.push(`- 生成日期：${date}`);
report.push("- 结果：**PASS**");
report.push(`- 规模：${stats.directions} 个方向 / ${stats.courses} 门课程 / ${stats.chapters} 个章 / ${stats.points} 个考点`);
report.push(`- 旧题覆盖：${stats.legacyQuestions}/${stats.legacyQuestions} 道旧题映射且仅映射一次；${stats.legacyPoints}/${stats.legacyPoints} 个旧点已映射`);
report.push(`- 旧题可迁考点：${stats.pointsWithOldQuestions} 个；需新写考点：${stats.newPoints} 个`);
report.push(`- 结构与映射错误：0；警告：${warnings.length}`);
report.push("");
report.push("## 已执行检查");
report.push("");
report.push(`- ${assignments.groups.length} 个组草稿齐全，课程 ID/标题与分派表一致，${stats.directions} 个方向、${stats.courses} 门课程全覆盖且无重复；`);
report.push("- 课程章号连续；考点 ID 符合 `<courseId>-NN` 且同课程内唯一（基线 949 点按序；持续维护新增点使用同课程最大序号 + 1，不重编号已有考点）；每章至少 1 个考点；");
report.push(`- 每考点含 scope 与 3–5 条 keyPoints；每组旧题恰好映射一次，${stats.legacyQuestions} 道旧题全部覆盖，无未知/重复/遗漏题号；`);
report.push("- 未对旧工作区、旧题、旧验证记录做任何写入。");
report.push("");
report.push("## 警告");
report.push("");
if (warnings.length) report.push(...warnings.map((w) => `- ${w}`), ""); else report.push("无。", "");
report.push("## 统计");
report.push("");
report.push("| 组 | 课程 | 章 | 考点 | 旧点 | 旧题 | 需新写考点 |");
report.push("|---|---:|---:|---:|---:|---:|---:|");
for (const g of groupStatsRows) report.push(`| ${g.id} ${g.label} | ${g.courses} | ${g.chapters} | ${g.points} | ${g.oldPoints} | ${g.oldQuestions} | ${g.newPoints} |`);
report.push("");
report.push("## 备注");
report.push("");
report.push("- 方案校验不等于内容校验；映射归属在正式迁移时仍需逐题核对是否匹配新考点。");
report.push("- 旧题映射只是题目转移，不代表新考点的题目数量与难度已达标；缺口见 `MIGRATION-MAP.md` 第 5 节。");
report.push("");
fs.mkdirSync(path.join(planDir, "reports"), { recursive: true });
fs.writeFileSync(path.join(planDir, "reports", "PLAN-VALIDATION.md"), report.join("\n") + "\n", "utf8");

console.log(`PASS：${stats.directions} 方向 / ${stats.courses} 课程 / ${stats.chapters} 章 / ${stats.points} 考点；旧题 ${stats.mappedQuestions}/${stats.legacyQuestions}；需新写考点 ${stats.newPoints}；warning ${warnings.length}`);
for (const g of groupStatsRows) console.log(`${g.id} ${g.label}: 课程 ${g.courses}, 章 ${g.chapters}, 考点 ${g.points}, 旧题 ${g.oldQuestions}, 新写考点 ${g.newPoints}`);
if (warnings.length) {
  console.log("WARNINGS:");
  for (const w of warnings.slice(0, 80)) console.log("- " + w);
  if (warnings.length > 80) console.log(`…其余 ${warnings.length - 80} 条见报告`);
}
