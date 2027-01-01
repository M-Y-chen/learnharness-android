#!/usr/bin/env node
/**
 * 由 taxonomy-plan.json 生成 junior/TAXONOMY.md 总览。
 * 用法：node extension/tools/build-taxonomy-doc.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const extDir = path.resolve(here, "..");
const juniorDir = path.resolve(extDir, "..");
const plan = JSON.parse(fs.readFileSync(path.join(extDir, "taxonomy-plan.json"), "utf8"));
const totalPoints = plan.categories.reduce((s, c) => s + c.points.length, 0);
const totalQuestions = totalPoints * 5;

const lines = [];
lines.push("# 理阶初中全科扩展题库分类与扩展方案（TAXONOMY）");
lines.push("");
lines.push(`> 版本：${plan.version} · 日期：${plan.generatedAt}  `);
lines.push("> 范围：初中（`junior`）学段；在既定 v1 种子题库（8 个学科工作区 / 35 个知识点 / 105 题）之外，补充一套覆盖义务教育初中阶段全科的独立扩展包。  ");
lines.push("> 边界：`_shared/`、8 个 v1 工作区的 `points/` 与 `bank/points/`、共享校验器均保持不变；扩展内容独立存放在 `junior/extension/`。");
lines.push("");
lines.push("## 1. 为什么做全科扩展");
lines.push("");
lines.push("v1 种子题库覆盖了数学、物理、生物、化学、天文与地球、经济与决策、学习与心理、计算机与逻辑 8 个方向，但知识点数量较少，且缺少语文、英语、道德与法治、历史、地理等初中核心学科的系统覆盖。为满足初中阶段全科学习和中考复习需要，本扩展包：");
lines.push("");
lines.push("1. 按国家义务教育课程方案所列学科组织分类，覆盖 15 个分类：语文、数学、英语、道德与法治、历史、地理、物理、化学、生物、信息科技、科学、体育与健康、艺术、劳动、综合实践；");
lines.push("2. 在每个分类下按初中课程与中考常见模块细分知识点，共 " + totalPoints + " 个扩展点；");
lines.push("3. 每个扩展点编写 5 道原创题（基础单选、标准单选、标准简答、标准多选、挑战题），共 " + totalQuestions + " 道扩展题；");
lines.push("4. 走与 v1 相同的“写手自检 + 未参与写作者独立复核 + 结构校验 + 修复闭环”流程。");
lines.push("");
lines.push("与 v1 合计：初中阶段 **" + (35 + totalPoints) + " 个知识点 / " + (105 + totalQuestions) + " 道题**（v1 35 点 105 题 + 扩展 " + totalPoints + " 点 " + totalQuestions + " 题）。");
lines.push("");
lines.push("## 2. 设计依据与范围口径");
lines.push("");
for (const ref of plan.references) {
  lines.push(`- [${ref.name}](${ref.url})：${ref.note}`);
}
lines.push("");
lines.push("- 本扩展包按“学科 → 知识模块 → 扩展知识点”的三层结构组织，模块名称与顺序参考初中课程标准和中考复习中的常见分类，但均由本团队自行编写范围卡和题目，不复制任何教材、教辅、考试真题或网络题库。");
lines.push("- 各地中考的考试科目、分值、题型与范围不同：语文、数学、英语、道德与法治、历史、地理、物理、化学、生物是初中阶段的主要文化学科；信息科技、体育与健康、艺术、劳动、综合实践在部分地区以考查、实验操作、过程性评价或综合素质评价方式实施。本包均提供基础与标准内容，具体中考要求以当地考试说明为准。");
lines.push("- “科学”分类面向初中跨学科科学与探究实践，不替代物理、化学、生物、地理的分科知识；两者可互相参照。");
lines.push("- 每个知识点的具体范围、核心要点和“不考查”边界，以 `extension/points/<pointId>.md` 范围卡与 `extension/taxonomy/points/<pointId>.json` 元数据为准。");
lines.push("");
lines.push("## 3. 分类总览");
lines.push("");
lines.push("| 分类 | ID | 扩展点 | 题目 | v1 关联 | 定位 |");
lines.push("|---|---|---:|---:|---|---|");
for (const c of plan.categories) {
  lines.push(`| ${c.title} | \`${c.id}\` | ${c.points.length} | ${c.points.length * 5} | ${c.v1Cluster ? "`" + c.v1Cluster + "`" : "新增"} | ${c.positioning} |`);
}
lines.push(`| **合计** | **15 类** | **${totalPoints}** | **${totalQuestions}** | — | — |`);
lines.push("");
lines.push("## 4. 扩展知识点清单");
lines.push("");
for (const c of plan.categories) {
  lines.push(`### 4.${plan.categories.indexOf(c) + 1} ${c.title}（\`${c.id}\`）`);
  lines.push("");
  lines.push(`定位：${c.positioning}`);
  lines.push("");
  lines.push("| # | pointId | 知识点 | 范围卡 |");
  lines.push("|---:|---|---|---|");
  c.points.forEach((p, i) => {
    lines.push(`| ${i + 1} | \`${p.id}\` | ${p.title} | [范围卡](extension/points/${p.id}.md) |`);
  });
  lines.push("");
}
lines.push("## 5. 题型与难度结构");
lines.push("");
lines.push("每个扩展点 5 题：");
lines.push("");
lines.push("| 后缀 | 题型 | 难度 | 说明 |");
lines.push("|---|---|---|---|");
lines.push("| `01` | `single` | `basic` | 基础单选，直接回忆或单步理解 |");
lines.push("| `02` | `single` | `standard` | 标准单选，理解与应用，干扰项有区分度 |");
lines.push("| `03` | `short` | `standard` | 标准简答，参考答案 + 评分要点 |");
lines.push("| `04` | `multi` | `standard` | 标准多选，2–3 个正确项，题干标注多选 |");
lines.push("| `05` | `single` 或 `short` | `challenge` | 挑战题，中考情境、材料分析、实验探究或综合推理 |");
lines.push("");
lines.push("扩展题目总数 " + totalQuestions + " 道；具体题型/难度分布与答案字母分布以 `extension/reports/VALIDATION.md` 为准。");
lines.push("");
lines.push("## 6. 文件结构与交付");
lines.push("");
lines.push("```text");
lines.push("junior/");
lines.push("  TAXONOMY.md                          # 本文件");
lines.push("  extension/");
lines.push("    README.md                          # 扩展包说明与交接");
lines.push("    AUTHORING-GUIDE.md                 # 写作、答案分布与验证契约");
lines.push("    taxonomy-plan.json                 # 分类与知识点计划（源数据）");
lines.push("    taxonomy.json                      # 合并元数据后的机器可读分类（生成）");
lines.push("    taxonomy/points/<pointId>.json     # 每个扩展点的范围元数据");
lines.push("    points/<pointId>.md                # 范围卡（由工具生成）");
lines.push("    tools/                             # 合并、校验、审计与文档生成工具");
lines.push("    bank/points/<pointId>.json         # 每个扩展点的 5 道题");
lines.push("    bank/<categoryId>.json             # 分类汇总（校验器生成）");
lines.push("    bank/junior-extension.json         # 全量扩展汇总（校验器生成）");
lines.push("    reports/VALIDATION.md              # 结构校验报告");
lines.push("    reports/verification/<pointId>.md  # 独立验证记录");
lines.push("    reports/SUMMARY.md                 # 交接总结");
lines.push("```");
lines.push("");
lines.push("## 7. 质量与维护");
lines.push("");
lines.push("- **原创**：所有题目、材料与解析均为本扩展包原创或充分改写，不复制教材/真题/网络题；题目不含外部图片、链接、品牌和个人隐私。");
lines.push("- **独立验证**：每个知识点由未参与写作的验证者先盲解再对照答案/解析，验证记录保存在 `extension/reports/verification/`。");
lines.push("- **结构校验**：`extension/tools/validate-extension.mjs` 校验分类/知识点覆盖、元数据、题目字段、答案规则、解析/评分要点、禁用表述与分布；要求 0 error。");
lines.push("- **与 v1 隔离**：扩展包使用 `jext-` 前缀与 `bankVersion: \"v1-ext\"`，不改变 v1 的 `bank/points/`、`points/`、`_shared/` 和共享校验器结果。是否并入 App 内容版本、如何映射新学科，由后续开发/内容汇总统一决定。");
lines.push("- **后续扩展**：可在 `taxonomy-plan.json` 中追加知识点与分类，沿用同一元数据与 5 题结构；新增内容须重新走独立验证与校验。");
lines.push("");
fs.writeFileSync(path.join(juniorDir, "TAXONOMY.md"), lines.join("\n"), "utf8");
console.log(`已写入 junior/TAXONOMY.md（${plan.categories.length} 类 / ${totalPoints} 点 / ${totalQuestions} 题）`);
