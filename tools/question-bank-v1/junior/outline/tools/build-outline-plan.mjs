#!/usr/bin/env node
/**
 * 生成初中全科细化考点计划（outline-plan.json）。
 * 输入：../extension/taxonomy.json（134 个锚点）与本文件中的目标点数表。
 * 用法：node outline/tools/build-outline-plan.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const outlineDir = path.resolve(here, "..");
const juniorDir = path.resolve(outlineDir, "..");
const extTaxonomy = JSON.parse(fs.readFileSync(path.join(juniorDir, "extension", "taxonomy.json"), "utf8"));

// 目标点数表：每个锚点的细考点目标数。各分类合计与 target 一致。
const TARGETS = {
  "jext-chinese": {
    target: 86, min: 81, max: 88,
    domains: ["积累与运用", "名著阅读", "古诗文阅读", "现代文阅读", "写作"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [7, 7, 6, 7, 8, 6, 8, 7, 8, 7, 6, 9],
  },
  "jext-math": {
    target: 101, min: 96, max: 103,
    domains: ["数与代数", "图形与几何", "统计与概率", "综合与实践"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [8, 7, 7, 7, 6, 6, 5, 7, 7, 5, 7, 7, 7, 5, 6, 4],
  },
  "jext-english": {
    target: 86, min: 81, max: 88,
    domains: ["语音与词汇", "语法与句型", "完形填空", "阅读理解", "情景交际", "书面表达"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [8, 7, 7, 9, 6, 6, 8, 7, 8, 6, 6, 8],
  },
  "jext-morality": {
    target: 77, min: 72, max: 79,
    domains: ["成长中的我", "我与他人和集体", "我与国家和社会", "法律与秩序", "国情与世界"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [8, 7, 7, 7, 8, 8, 8, 8, 8, 8],
  },
  "jext-history": {
    target: 97, min: 92, max: 99,
    domains: ["中国古代史", "中国近代史", "中国现代史", "世界古代史", "世界近代史", "世界现代史"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [7, 8, 8, 8, 8, 9, 8, 8, 8, 8, 8, 9],
  },
  "jext-geography": {
    target: 78, min: 73, max: 80,
    domains: ["地球与地图", "世界地理", "中国地理", "区域发展", "人地协调与地理实践"],
    grades: ["七年级", "八年级"],
    anchorTargets: [9, 7, 8, 8, 7, 8, 8, 8, 8, 7],
  },
  "jext-physics": {
    target: 96, min: 91, max: 98,
    domains: ["声学", "光学", "热学", "力学", "电学", "电与磁", "信息与能源", "实验探究"],
    grades: ["八年级", "九年级"],
    anchorTargets: [7, 7, 8, 9, 7, 8, 9, 9, 8, 9, 8, 7],
  },
  "jext-chemistry": {
    target: 77, min: 72, max: 79,
    domains: ["物质构成的奥秘", "物质的化学变化", "身边的化学物质", "化学与社会发展", "化学计算与实验探究"],
    grades: ["九年级"],
    anchorTargets: [8, 8, 8, 8, 7, 8, 8, 8, 7, 7],
  },
  "jext-biology": {
    target: 77, min: 72, max: 79,
    domains: ["生物体的结构层次", "生物与环境", "植物的生活", "人体生理与健康", "遗传与进化", "生物技术", "生物多样性"],
    grades: ["七年级", "八年级"],
    anchorTargets: [8, 8, 8, 8, 8, 8, 7, 9, 7, 6],
  },
  "jext-it": {
    target: 51, min: 46, max: 53,
    domains: ["数据与编码", "算法与程序", "网络与安全", "物联网与人工智能", "信息社会责任"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [6, 7, 7, 7, 6, 6, 6, 6],
  },
  "jext-science": {
    target: 34, min: 30, max: 36,
    domains: ["科学探究", "实验设计与安全", "数据处理与证据推理", "跨学科工程实践"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [9, 9, 8, 8],
  },
  "jext-pe": {
    target: 32, min: 28, max: 34,
    domains: ["体能训练", "运动技能", "运动安全与急救", "健康生活方式"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [8, 9, 8, 7],
  },
  "jext-art": {
    target: 44, min: 40, max: 46,
    domains: ["音乐基础", "音乐欣赏", "美术造型", "美术鉴赏", "创意实践"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [7, 8, 7, 8, 7, 7],
  },
  "jext-labor": {
    target: 32, min: 28, max: 34,
    domains: ["日常生活劳动", "生产劳动", "服务性劳动", "劳动安全与职业体验"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [9, 8, 8, 7],
  },
  "jext-practice": {
    target: 32, min: 28, max: 34,
    domains: ["选题与方案", "调研方法", "实施与安全", "成果展示与反思"],
    grades: ["七年级", "八年级", "九年级"],
    anchorTargets: [8, 8, 8, 8],
  },
};

const categories = [];
let totalTarget = 0;
let totalAnchors = 0;
for (const cat of extTaxonomy.categories) {
  const cfg = TARGETS[cat.id];
  if (!cfg) throw new Error(`缺少目标配置：${cat.id}`);
  if (cfg.anchorTargets.length !== cat.points.length) {
    throw new Error(`${cat.id} 锚点数 ${cat.points.length} 与目标数 ${cfg.anchorTargets.length} 不一致`);
  }
  const sum = cfg.anchorTargets.reduce((a, b) => a + b, 0);
  if (sum !== cfg.target) throw new Error(`${cat.id} 分配合计 ${sum} 与 target ${cfg.target} 不一致`);
  const anchors = cat.points.map((p, i) => ({
    id: p.id,
    title: p.title,
    level: p.level,
    targetPoints: cfg.anchorTargets[i],
  }));
  categories.push({
    id: cat.id,
    title: cat.title,
    officialSubject: cat.officialSubject,
    targetPoints: cfg.target,
    minPoints: cfg.min,
    maxPoints: cfg.max,
    domains: cfg.domains,
    allowedGrades: cfg.grades,
    anchorCount: anchors.length,
    anchors,
  });
  totalTarget += cfg.target;
  totalAnchors += anchors.length;
}

const plan = {
  schemaVersion: 1,
  outlineVersion: "jext-fine-1.0",
  stageId: "junior",
  generatedAt: "2027-01-01",
  title: "初中全科细化考点包（jext-fine-1.0）",
  description: "在 15 个分类、134 个扩展锚点之下细化出的约 1000 个中考/课程重点卡；每点只给重点，不配静态题，供大模型按点实时生成讲解与练习。",
  source: {
    anchors: "../extension/taxonomy.json",
    anchorCount: totalAnchors,
    note: "锚点范围与标题以 extension/taxonomy.json 为准；细考点不得改变锚点范围。",
  },
  targetPointCount: totalTarget,
  allowedTotalMin: 930,
  allowedTotalMax: 1030,
  rules: {
    minPerAnchor: 4,
    maxPerAnchor: 10,
    minKeyPoints: 2,
    maxKeyPoints: 4,
    minCommonMistakes: 1,
    maxCommonMistakes: 3,
    minAliases: 1,
    maxAliases: 4,
    difficulties: ["basic", "standard", "challenge"],
    grades: ["七年级", "八年级", "九年级"],
  },
  categories,
};

fs.mkdirSync(path.join(outlineDir, "parts"), { recursive: true });
fs.mkdirSync(path.join(outlineDir, "categories"), { recursive: true });
fs.mkdirSync(path.join(outlineDir, "docs"), { recursive: true });
fs.mkdirSync(path.join(outlineDir, "reports", "verification"), { recursive: true });
fs.writeFileSync(path.join(outlineDir, "outline-plan.json"), JSON.stringify(plan, null, 2) + "\n", "utf8");
console.log(`已写入 outline-plan.json：${categories.length} 类 / ${totalAnchors} 锚点 / 目标 ${totalTarget} 个细考点`);
