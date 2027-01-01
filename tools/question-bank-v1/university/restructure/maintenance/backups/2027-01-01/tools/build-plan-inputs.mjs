#!/usr/bin/env node
/**
 * 生成大学重构方案的分派表与旧题清单。
 * 仅读旧工作区；只写 restructure/assignments.json、restructure/legacy-inventory.json。
 *
 * 用法：node university/restructure/tools/build-plan-inputs.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const universityDir = path.resolve(planDir, "..");
const kaoyanDir = path.join(universityDir, "kaoyan");
const date = "2027-01-01";

const V1_WORKSPACES = [
  "uni-math",
  "uni-physics",
  "uni-biology",
  "uni-economics",
  "uni-cs",
  "uni-psychology",
];

const DIRECTIONS = {
  math: {
    title: "数学",
    category: "公共课",
    examCodes: ["301", "302", "303"],
    examPapers: ["数学一", "数学二", "数学三"],
    positioning:
      "面向数学一、数学二、数学三，按高等数学、线性代数、概率论与数理统计三门课程组织；覆盖极限、微分、积分、微分方程、级数、线性代数与概率统计的核心考点。",
  },
  english: {
    title: "英语",
    category: "公共课",
    examCodes: ["201", "204"],
    examPapers: ["英语一", "英语二"],
    positioning:
      "面向英语一、英语二，按词汇与语法、阅读、翻译、写作等能力模块组织；材料原创，解析与评分要点使用中文。",
  },
  politics: {
    title: "思想政治理论",
    category: "公共课",
    examCodes: ["101"],
    examPapers: ["思想政治理论（101）"],
    positioning:
      "面向思想政治理论（101），按马克思主义基本原理、毛泽东思想和中国特色社会主义理论体系、习近平新时代中国特色社会主义思想、中国近现代史纲要、思想道德与法治、当代世界经济与政治组织；以稳定基本理论与历史判断为主，不押时政。",
  },
  cs: {
    title: "计算机科学",
    category: "专业课",
    examCodes: ["408", "部分院校自命题"],
    examPapers: ["计算机学科专业基础（408）", "部分院校自命题"],
    positioning:
      "面向计算机学科专业基础（408）与部分院校自命题，按数据结构、计算机组成原理、操作系统、计算机网络及机器学习基础组织。",
  },
  economics: {
    title: "经济学",
    category: "专业课",
    examCodes: ["各校自命题（常见 801/802/803 等）", "396 经济类综合能力（部分专硕）"],
    examPapers: ["经济学专业课（各校自命题）", "396 经济类综合能力（部分专硕）"],
    positioning:
      "面向经济学学硕与部分经济类专硕，按微观经济学与宏观经济学组织；不针对单一院校自命题风格。",
  },
  finance: {
    title: "金融学",
    category: "专业课",
    examCodes: ["431"],
    examPapers: ["金融学综合（431）"],
    positioning:
      "面向金融硕士 431 及金融学相关专业课，按金融学、公司金融、投资学组织；各校自命题范围有差异，取共同核心。",
  },
  accounting: {
    title: "会计与财务管理",
    category: "专业课",
    examCodes: ["会计学/财务管理专业课（各校自命题）"],
    examPapers: ["会计学/财务管理专业课（各校自命题）"],
    positioning:
      "面向会计学、财务管理与 MPAcc 相关专业课，按会计学、财务管理、管理会计组织；不含 199 管理类联考。",
  },
  management: {
    title: "管理学",
    category: "专业课",
    examCodes: ["管理学专业课（各校自命题）"],
    examPapers: ["管理学专业课（各校自命题）"],
    positioning:
      "面向管理学学硕及相关专业课，按管理学原理与组织行为学组织；199 管理类联考另列路线。",
  },
  psychology: {
    title: "心理学",
    category: "专业课",
    examCodes: ["312"],
    examPapers: ["心理学专业基础（312）"],
    positioning:
      "面向心理学专业基础（312），按普通心理学、发展心理学、教育心理学、实验心理学、心理统计与测量组织。",
  },
  education: {
    title: "教育学",
    category: "专业课",
    examCodes: ["311"],
    examPapers: ["教育学专业基础（311）"],
    positioning:
      "面向教育学专业基础（311），按教育学原理、中外教育史、教育心理学、教育研究方法组织。",
  },
  law: {
    title: "法学",
    category: "专业课",
    examCodes: ["398", "498"],
    examPapers: ["法律硕士专业基础（398）", "法律硕士综合（498）"],
    positioning:
      "面向法律硕士联考 398/498，按刑法学、民法学、法理学、宪法学、中国法制史组织；以现行基本法律制度与稳定法理为主。",
  },
  medicine: {
    title: "临床医学",
    category: "专业课",
    examCodes: ["306"],
    examPapers: ["临床医学综合能力（西医，306）"],
    positioning:
      "面向临床医学综合能力（西医，306），按生理学、生物化学、病理学、内科学、外科学、临床医学人文精神组织；不考具体药物剂量与器械操作细节。",
  },
  ee: {
    title: "电子信息",
    category: "专业课",
    examCodes: ["0854 电子信息专业课（各校自命题）"],
    examPapers: ["电子信息专业课（各校自命题）"],
    positioning:
      "面向电子信息相关专业课，按电路分析、信号与系统、模拟电子技术、数字电子技术、通信原理组织；具体科目因院校而异。",
  },
  mechanical: {
    title: "机械工程",
    category: "专业课",
    examCodes: ["机械工程专业课（各校自命题）"],
    examPapers: ["机械工程专业课（各校自命题）"],
    positioning:
      "面向机械工程相关专业课，按理论力学、材料力学、机械原理、机械设计组织；题目给足力学条件。",
  },
  materials: {
    title: "材料与化学",
    category: "专业课",
    examCodes: ["材料与化工/材料科学与工程专业课（各校自命题）", "化学专业课（各校自命题）"],
    examPapers: ["材料与化工/材料科学与工程专业课（各校自命题）", "化学专业课（各校自命题）"],
    positioning:
      "面向材料与化工、材料科学与工程及化学相关专业课，按材料科学基础、材料力学性能、物理化学、有机化学、无机化学、分析化学组织。",
  },
  biology: {
    title: "生物学",
    category: "专业课",
    examCodes: ["生物学/生物与医药专业课（各校自命题）"],
    examPapers: ["生物学/生物与医药专业课（各校自命题）"],
    positioning:
      "面向生物学、生物与医药相关专业课，按生物化学、细胞生物学、分子生物学、遗传学、生态学、进化生物学、免疫学组织。",
  },
};

/** 课程只在这里定义一次；课程工作区标题就是显示名称，不含“考研”。 */
const COURSES = [
  ["math-calculus", "math", "高等数学", ["301", "302", "303"]],
  ["math-linear-algebra", "math", "线性代数", ["301", "302", "303"]],
  ["math-probability-statistics", "math", "概率论与数理统计", ["301", "303"]],
  ["english", "english", "英语", ["201", "204"]],
  ["politics-marxism", "politics", "马克思主义基本原理", ["101"]],
  ["politics-mao-socialism", "politics", "毛泽东思想和中国特色社会主义理论体系概论", ["101"]],
  ["politics-xi-thought", "politics", "习近平新时代中国特色社会主义思想概论", ["101"]],
  ["politics-history", "politics", "中国近现代史纲要", ["101"]],
  ["politics-morality-law", "politics", "思想道德与法治", ["101"]],
  ["politics-contemporary-world", "politics", "当代世界经济与政治", ["101"]],
  ["cs-data-structures", "cs", "数据结构", ["408"]],
  ["cs-computer-organization", "cs", "计算机组成原理", ["408"]],
  ["cs-operating-systems", "cs", "操作系统", ["408"]],
  ["cs-computer-networks", "cs", "计算机网络", ["408"]],
  ["cs-machine-learning", "cs", "机器学习", ["各校自命题（计算机/人工智能相关）"]],
  ["econ-microeconomics", "economics", "微观经济学", ["各校自命题（经济学）", "396 经济类综合能力（部分专硕）"]],
  ["econ-macroeconomics", "economics", "宏观经济学", ["各校自命题（经济学）", "396 经济类综合能力（部分专硕）"]],
  ["finance-principles", "finance", "金融学", ["431"]],
  ["finance-corporate", "finance", "公司金融", ["431"]],
  ["finance-investments", "finance", "投资学", ["431"]],
  ["accounting-principles", "accounting", "会计学", ["会计学/财务管理专业课（各校自命题）"]],
  ["accounting-financial-management", "accounting", "财务管理", ["会计学/财务管理专业课（各校自命题）"]],
  ["accounting-management", "accounting", "管理会计", ["会计学/财务管理专业课（各校自命题）"]],
  ["management-principles", "management", "管理学原理", ["管理学专业课（各校自命题）"]],
  ["management-organizational-behavior", "management", "组织行为学", ["管理学专业课（各校自命题）"]],
  ["psychology-general", "psychology", "普通心理学", ["312"]],
  ["psychology-development", "psychology", "发展心理学", ["312"]],
  ["psychology-education", "psychology", "教育心理学", ["312"]],
  ["psychology-experimental", "psychology", "实验心理学", ["312"]],
  ["psychology-statistics-measurement", "psychology", "心理统计与测量", ["312"]],
  ["education-principles", "education", "教育学原理", ["311"]],
  ["education-history", "education", "中外教育史", ["311"]],
  ["education-psychology", "education", "教育心理学", ["311"]],
  ["education-research-methods", "education", "教育研究方法", ["311"]],
  ["law-criminal", "law", "刑法学", ["398"]],
  ["law-civil", "law", "民法学", ["398"]],
  ["law-jurisprudence", "law", "法理学", ["498"]],
  ["law-constitution", "law", "宪法学", ["498"]],
  ["law-legal-history", "law", "中国法制史", ["498"]],
  ["medicine-physiology", "medicine", "生理学", ["306"]],
  ["medicine-biochemistry", "medicine", "生物化学", ["306"]],
  ["medicine-pathology", "medicine", "病理学", ["306"]],
  ["medicine-internal", "medicine", "内科学", ["306"]],
  ["medicine-surgery", "medicine", "外科学", ["306"]],
  ["medicine-humanities", "medicine", "临床医学人文精神", ["306"]],
  ["ee-circuit-analysis", "ee", "电路分析", ["0854 电子信息专业课（各校自命题）"]],
  ["ee-signals-systems", "ee", "信号与系统", ["0854 电子信息专业课（各校自命题）"]],
  ["ee-analog-circuits", "ee", "模拟电子技术", ["0854 电子信息专业课（各校自命题）"]],
  ["ee-digital-circuits", "ee", "数字电子技术", ["0854 电子信息专业课（各校自命题）"]],
  ["ee-communication", "ee", "通信原理", ["0854 电子信息专业课（各校自命题）"]],
  ["mechanical-theoretical-mechanics", "mechanical", "理论力学", ["机械工程专业课（各校自命题）"]],
  ["mechanical-materials-mechanics", "mechanical", "材料力学", ["机械工程专业课（各校自命题）"]],
  ["mechanical-theory-of-machines", "mechanical", "机械原理", ["机械工程专业课（各校自命题）"]],
  ["mechanical-machine-design", "mechanical", "机械设计", ["机械工程专业课（各校自命题）"]],
  ["materials-science", "materials", "材料科学基础", ["材料与化工/材料科学与工程专业课（各校自命题）"]],
  ["materials-mechanical-properties", "materials", "材料力学性能", ["材料与化工/材料科学与工程专业课（各校自命题）"]],
  ["materials-physical-chemistry", "materials", "物理化学", ["化学专业课（各校自命题）"]],
  ["materials-organic-chemistry", "materials", "有机化学", ["化学专业课（各校自命题）"]],
  ["materials-inorganic-chemistry", "materials", "无机化学", ["化学专业课（各校自命题）"]],
  ["materials-analytical-chemistry", "materials", "分析化学", ["化学专业课（各校自命题）"]],
  ["biology-biochemistry", "biology", "生物化学", ["生物学/生物与医药专业课（各校自命题）"]],
  ["biology-cell", "biology", "细胞生物学", ["生物学/生物与医药专业课（各校自命题）"]],
  ["biology-molecular", "biology", "分子生物学", ["生物学/生物与医药专业课（各校自命题）"]],
  ["biology-genetics", "biology", "遗传学", ["生物学/生物与医药专业课（各校自命题）"]],
  ["biology-ecology", "biology", "生态学", ["生物学/生物与医药专业课（各校自命题）"]],
  ["biology-evolution", "biology", "进化生物学", ["生物学/生物与医药专业课（各校自命题）"]],
  ["biology-immunology", "biology", "免疫学", ["生物学/生物与医药专业课（各校自命题）"]],
];

const GROUPS = [
  {
    id: "A",
    label: "数学",
    ownerAgent: "kw-math",
    draftFile: "drafts/group-a-math.json",
    courseIds: ["math-calculus", "math-linear-algebra", "math-probability-statistics"],
    teachingNote: "重点：保留原有 9 个极限知识点为高等数学独立考点，不合并降级；高数按完整课程章节补全。",
  },
  {
    id: "B1",
    label: "计算机科学",
    ownerAgent: "kw-cs",
    draftFile: "drafts/group-b1-cs.json",
    courseIds: ["cs-data-structures", "cs-computer-organization", "cs-operating-systems", "cs-computer-networks", "cs-machine-learning"],
    teachingNote: "408 四门课分别设工作区；机器学习为 v1 原有内容，保留为独立课程。",
  },
  {
    id: "B2",
    label: "电子信息",
    ownerAgent: "kw-english",
    draftFile: "drafts/group-b2-ee.json",
    courseIds: ["ee-circuit-analysis", "ee-signals-systems", "ee-analog-circuits", "ee-digital-circuits", "ee-communication"],
    teachingNote: "原 v1 电路分析题并入电路分析课程；其余按原电子信息四门核心课扩展。",
  },
  {
    id: "C1",
    label: "经济学、金融学",
    ownerAgent: "kw-economics",
    draftFile: "drafts/group-c1-economics-finance.json",
    courseIds: ["econ-microeconomics", "econ-macroeconomics", "finance-principles", "finance-corporate", "finance-investments"],
    teachingNote: "原 v1 复利与指数增长归入公司金融/金融学（货币时间价值）；公司金融基础归入公司金融。",
  },
  {
    id: "C2",
    label: "会计与财务管理、管理学",
    ownerAgent: "plan-business",
    draftFile: "drafts/group-c2-accounting-management.json",
    courseIds: ["accounting-principles", "accounting-financial-management", "accounting-management", "management-principles", "management-organizational-behavior"],
    teachingNote: "原 v1 会计基础归入会计学；原财务管理与管理会计基础内容拆分到两门课。",
  },
  {
    id: "D1",
    label: "心理学",
    ownerAgent: "kw-psychology",
    draftFile: "drafts/group-d1-psychology.json",
    courseIds: ["psychology-general", "psychology-development", "psychology-education", "psychology-experimental", "psychology-statistics-measurement"],
    teachingNote: "心理学 312 拆为五门课；v1 认知负荷归教育心理学（在 D2 组映射），其余心理学 v1 点在本组映射。",
  },
  {
    id: "D2",
    label: "教育学",
    ownerAgent: "plan-education",
    draftFile: "drafts/group-d2-education.json",
    courseIds: ["education-principles", "education-history", "education-psychology", "education-research-methods"],
    teachingNote: "教育学 311 拆为四门课；v1 learning-cognitive-load 归教育心理学。",
  },
  {
    id: "E1",
    label: "法学",
    ownerAgent: "kw-law",
    draftFile: "drafts/group-e1-law.json",
    courseIds: ["law-criminal", "law-civil", "law-jurisprudence", "law-constitution", "law-legal-history"],
    teachingNote: "原‘法理学与宪法学’合并点需按题拆分到法理学、宪法学两门课。",
  },
  {
    id: "E2",
    label: "生物学",
    ownerAgent: "plan-biology",
    draftFile: "drafts/group-e2-biology.json",
    courseIds: ["biology-biochemistry", "biology-cell", "biology-molecular", "biology-genetics", "biology-ecology", "biology-evolution", "biology-immunology"],
    teachingNote: "原‘分子生物学与遗传学’‘生态学与生物进化’需按题拆分；v1 免疫应答归入免疫学。",
  },
  {
    id: "F",
    label: "临床医学",
    ownerAgent: "kw-medicine",
    draftFile: "drafts/group-f-medicine.json",
    courseIds: ["medicine-physiology", "medicine-biochemistry", "medicine-pathology", "medicine-internal", "medicine-surgery", "medicine-humanities"],
    teachingNote: "306 拆为六门课；原‘外科学（含骨科学）与临床医学人文精神’按题拆分到外科学、临床医学人文精神。",
  },
  {
    id: "G",
    label: "英语、机械工程",
    ownerAgent: "plan-english-mech",
    draftFile: "drafts/group-g-english-mechanical.json",
    courseIds: ["english", "mechanical-theoretical-mechanics", "mechanical-materials-mechanics", "mechanical-theory-of-machines", "mechanical-machine-design"],
    teachingNote: "英语作为一门课程按能力模块分解；v1 运动学与动力学归理论力学，应力与应变归材料力学。",
  },
  {
    id: "H1",
    label: "思想政治理论",
    ownerAgent: "kw-politics",
    draftFile: "drafts/group-h1-politics.json",
    courseIds: ["politics-marxism", "politics-mao-socialism", "politics-xi-thought", "politics-history", "politics-morality-law", "politics-contemporary-world"],
    teachingNote: "101 拆为六门课；原毛中特点拆出习思想，原思修与当代点拆为思想道德与法治、当代世界经济与政治。",
  },
  {
    id: "H2",
    label: "材料与化学",
    ownerAgent: "plan-materials",
    draftFile: "drafts/group-h2-materials.json",
    courseIds: ["materials-science", "materials-mechanical-properties", "materials-physical-chemistry", "materials-organic-chemistry", "materials-inorganic-chemistry", "materials-analytical-chemistry"],
    teachingNote: "原‘有机化学与无机/分析化学’拆为有机化学、无机化学、分析化学；v1 热力学与熵归物理化学。",
  },
];

function courseById(id) {
  const row = COURSES.find((c) => c[0] === id);
  if (!row) throw new Error(`未定义课程：${id}`);
  return row;
}

// ---------- 旧内容读取 ----------
const oldPoints = [];
const kyTaxonomy = JSON.parse(fs.readFileSync(path.join(kaoyanDir, "taxonomy.json"), "utf8"));
for (const ws of kyTaxonomy.workspaces) {
  for (const p of ws.points) {
    const file = path.join(kaoyanDir, "workspaces", ws.id, "bank", "points", `${p.id}.json`);
    const bank = JSON.parse(fs.readFileSync(file, "utf8"));
    oldPoints.push({
      workspace: ws.id,
      legacyLayer: "kaoyan",
      pointId: p.id,
      title: p.title,
      questionIds: bank.questions.map((q) => q.id),
    });
  }
}
for (const ws of V1_WORKSPACES) {
  const dir = path.join(universityDir, ws, "bank", "points");
  for (const f of fs.readdirSync(dir).filter((x) => x.endsWith(".json")).sort()) {
    const bank = JSON.parse(fs.readFileSync(path.join(dir, f), "utf8"));
    oldPoints.push({
      workspace: ws,
      legacyLayer: "v1",
      pointId: bank.pointId,
      title: bank.topic,
      questionIds: bank.questions.map((q) => q.id),
    });
  }
}

// ---------- 旧点 → 新课程工作区组 ----------
const DEFAULT_GROUP = {
  "ky-math": "A",
  "ky-math-limits": "A",
  "ky-cs": "B1",
  "ky-ee": "B2",
  "ky-economics": "C1",
  "ky-finance": "C1",
  "ky-accounting": "C2",
  "ky-management": "C2",
  "ky-psychology": "D1",
  "ky-education": "D2",
  "ky-law": "E1",
  "ky-biology": "E2",
  "ky-medicine": "F",
  "ky-english": "G",
  "ky-mechanical": "G",
  "ky-politics": "H1",
  "ky-materials": "H2",
  "uni-math": "A",
  "uni-physics": "G",
  "uni-biology": "E2",
  "uni-economics": "C1",
  "uni-cs": "B1",
  "uni-psychology": "D1",
};
const POINT_GROUP_EXCEPTIONS = {
  "math-compound-interest": "C1",
  "uni-physics-circuit-analysis": "B2",
  "uni-physics-thermodynamics-entropy": "H2",
  "uni-economics-accounting-bookkeeping": "C2",
  "learning-cognitive-load": "D2",
};

function groupForPoint(p) {
  if (POINT_GROUP_EXCEPTIONS[p.pointId]) return POINT_GROUP_EXCEPTIONS[p.pointId];
  const g = DEFAULT_GROUP[p.workspace];
  if (!g) throw new Error(`旧点未归组：${p.workspace}/${p.pointId}`);
  return g;
}

for (const p of oldPoints) p.group = groupForPoint(p);

// ---------- 校验分派完整性 ----------
const expectedGroupPointCounts = { A: 19, B1: 10, B2: 5, C1: 17, C2: 9, D1: 8, D2: 5, E1: 4, E2: 8, F: 5, G: 10, H1: 4, H2: 5 };
const expectedGroupCourseCounts = { A: 3, B1: 5, B2: 5, C1: 5, C2: 5, D1: 5, D2: 4, E1: 5, E2: 7, F: 6, G: 5, H1: 6, H2: 6 };
const groups = GROUPS.map((g) => {
  const courseIds = g.courseIds;
  const points = oldPoints.filter((p) => p.group === g.id);
  if (!courseIds.length) throw new Error(`组 ${g.id} 没有课程`);
  for (const cid of courseIds) {
    const c = courseById(cid);
    if (!DIRECTIONS[c[1]]) throw new Error(`课程 ${cid} 的方向不存在`);
  }
  if (points.length !== expectedGroupPointCounts[g.id]) {
    throw new Error(`组 ${g.id} 旧知识点 ${points.length}，预期 ${expectedGroupPointCounts[g.id]}`);
  }
  if (courseIds.length !== expectedGroupCourseCounts[g.id]) {
    throw new Error(`组 ${g.id} 课程 ${courseIds.length}，预期 ${expectedGroupCourseCounts[g.id]}`);
  }
  return {
    ...g,
    directions: [...new Set(courseIds.map((cid) => courseById(cid)[1]))],
    legacyPointCount: points.length,
    legacyQuestionCount: points.reduce((n, p) => n + p.questionIds.length, 0),
    legacyPointIds: points.map((p) => p.pointId),
    legacyQuestionIds: points.flatMap((p) => p.questionIds),
    legacySubjectIds: [...new Set(points.map((p) => p.workspace))],
  };
});

if (oldPoints.length !== 109) throw new Error(`旧知识点总数 ${oldPoints.length}，预期 109`);
if (oldPoints.reduce((n, p) => n + p.questionIds.length, 0) !== 404) throw new Error("旧题总数不是 404");
const allOldQ = oldPoints.flatMap((p) => p.questionIds);
if (new Set(allOldQ).size !== allOldQ.length) throw new Error("旧题 ID 存在重复");
const assignedPoints = groups.flatMap((g) => g.legacyPointIds);
if (new Set(assignedPoints).size !== oldPoints.length) throw new Error("旧知识点被重复或遗漏");
const allCourses = COURSES.map((c) => c[0]);
const groupCourses = groups.flatMap((g) => g.courseIds);
if (new Set(groupCourses).size !== groupCourses.length || allCourses.some((c) => !groupCourses.includes(c))) {
  throw new Error("课程分派重复或遗漏");
}
if (COURSES.length !== 67) throw new Error(`课程总数 ${COURSES.length}，预期 67`);
if (Object.keys(DIRECTIONS).length !== 16) throw new Error("方向总数不是 16");

const courseMeta = Object.fromEntries(
  COURSES.map(([id, directionId, title, examCodes]) => [
    id,
    {
      id,
      title,
      directionId,
      directionTitle: DIRECTIONS[directionId].title,
      examCodes,
    },
  ])
);

const directions = Object.entries(DIRECTIONS).map(([id, d]) => ({
  id,
  ...d,
  courses: COURSES.filter((c) => c[1] === id).map(([cid, , title, examCodes]) => ({
    id: cid,
    title,
    examCodes,
  })),
}));

const assignments = {
  version: "university-restructure-plan-1.0",
  status: "proposal",
  generatedAt: date,
  stageId: "university",
  title: "大学课程工作区重构方案分派表",
  note: "本文件只用于方案起草；不是正式 taxonomy。工作区未来以课程为单位，名称不带“考研”。",
  directions,
  groups: groups.map((g) => ({
    id: g.id,
    label: g.label,
    ownerAgent: g.ownerAgent,
    draftFile: g.draftFile,
    directionIds: g.directions,
    courseIds: g.courseIds,
    legacyPointCount: g.legacyPointCount,
    legacyQuestionCount: g.legacyQuestionCount,
    legacySubjectIds: g.legacySubjectIds,
    legacyPointIds: g.legacyPointIds,
    teachingNote: g.teachingNote,
  })),
  totals: {
    directions: directions.length,
    courses: COURSES.length,
    groups: groups.length,
    legacyPoints: oldPoints.length,
    legacyQuestions: allOldQ.length,
  },
};

const inventory = {
  version: "university-restructure-legacy-inventory-1.0",
  generatedAt: date,
  note: "旧 6 个 v1 工作区 + kaoyan 17 个工作区的知识点与题目清单；group 为方案起草组。",
  totals: {
    legacyPoints: oldPoints.length,
    legacyQuestions: allOldQ.length,
  },
  groups: groups.map((g) => ({
    id: g.id,
    label: g.label,
    ownerAgent: g.ownerAgent,
    draftFile: g.draftFile,
    pointCount: g.legacyPointCount,
    questionCount: g.legacyQuestionCount,
    points: oldPoints
      .filter((p) => p.group === g.id)
      .map((p) => ({
        pointId: p.pointId,
        title: p.title,
        legacyLayer: p.legacyLayer,
        workspace: p.workspace,
        questionIds: p.questionIds,
      })),
  })),
  courses: courseMeta,
};

fs.writeFileSync(path.join(planDir, "assignments.json"), JSON.stringify(assignments, null, 2) + "\n", "utf8");
fs.writeFileSync(path.join(planDir, "legacy-inventory.json"), JSON.stringify(inventory, null, 2) + "\n", "utf8");

console.log("方向", directions.length, "课程", COURSES.length, "组", groups.length, "旧点", oldPoints.length, "旧题", allOldQ.length);
for (const g of groups) {
  console.log(`${g.id} ${g.label}: ${g.courseIds.length} 门课, ${g.legacyPointCount} 旧点, ${g.legacyQuestionCount} 题 -> ${g.draftFile} (${g.ownerAgent})`);
}
