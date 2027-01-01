#!/usr/bin/env node
/**
 * 由 taxonomy-plan.json 生成 senior/TAXONOMY.md 总览。
 * 用法：node extension/tools/build-taxonomy-doc.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const extDir = path.resolve(here, "..");
const seniorDir = path.resolve(extDir, "..");
const plan = JSON.parse(fs.readFileSync(path.join(extDir, "taxonomy-plan.json"), "utf8"));
const totalPoints = plan.categories.reduce((s, c) => s + c.points.length, 0);
const totalQuestions = totalPoints * 5;

const lines = [];
lines.push("# 理阶高中高考全科扩展题库分类与考纲映射（TAXONOMY）");
lines.push("");
lines.push(`> 版本：${plan.version} · 日期：${plan.generatedAt}  `);
lines.push("> 范围：高中（`senior`）学段；在既定 v1 种子题库（8 个方向 / 36 个知识点 / 108 题）之外，补充一套面向中国高考的 9 门文化科目独立扩展包。  ");
lines.push("> 边界：`_shared/`、v1 工作区的 `points/`、`bank/points/`、共享校验器均保持不变；扩展内容独立存放在 `senior/extension/`。");
lines.push("> 知识层（更细的 9 科知识点）：[高考考纲与课标知识库（gks-1.0）](syllabus/INDEX.md)（官方课标 PDF 入库，396 个知识点；基准题沿用本扩展包 810 题）。  ");
lines.push("");
lines.push("## 1. 为什么做高考全科扩展");
lines.push("");
lines.push("v1 种子题库覆盖了数学、物理、生物、化学、天文与地球、经济与决策、学习与心理、计算机与逻辑 8 个方向，但高中部分只有 36 个知识点、108 道题，且缺少语文、英语、思想政治、历史、地理等高考核心科目的系统覆盖；数学、物理、化学、生物的考点也远未覆盖高考要求。为支持高中阶段的高考复习与选科组合，本扩展包：");
lines.push("");
lines.push("1. 按新高考共通的文化科目组织为 9 个分类：语文、数学、英语、物理、化学、生物、思想政治、历史、地理；");
lines.push("2. 按“学科 → 知识模块 → 扩展知识点”三层结构，细化出 " + totalPoints + " 个高考知识点；");
lines.push("3. 每个知识点编写 5 道原创题（基础单选、标准单选、标准简答、标准多选、挑战题），共 " + totalQuestions + " 道扩展题；");
lines.push("4. 走与 v1 相同的“写手自检 + 未参与写作者独立复核 + 结构校验 + 修复闭环”流程。");
lines.push("");
lines.push("与 v1 合计：高中学段 **" + (36 + totalPoints) + " 个知识点条目 / " + (108 + totalQuestions) + " 道题**（v1 36 点 108 题 + 扩展 " + totalPoints + " 点 " + totalQuestions + " 题；扩展与 v1 在少数主题上存在衔接和适度重叠，合计条目数不等于互不重复的概念数）。");
lines.push("");
lines.push("## 2. 设计依据与范围口径");
lines.push("");
for (const ref of plan.references) {
  lines.push(`- [${ref.name}](${ref.url})：${ref.note}`);
}
lines.push("");
lines.push("- " + plan.scopeNote);
lines.push("- 本扩展包按新高考 3+1+2 / 3+3 的共通要求组织：语文、数学、英语为共同科目；物理、历史为首选科目；化学、生物、思想政治、地理为再选科目。学生可按自己的选科组合使用对应学科，不必九科全学。");
lines.push("- 英语按英语语种纳入；英语听力以文字化对话/独白材料训练信息获取与推理，不替代真实音频听力训练；其他小语种、口语听说考试不在本包范围。");
lines.push("- 4 类题型说明：`04` 多选与 `05` 挑战题为题库训练题型，用于强化概念辨析、综合应用与高阶思维，不表示每个省份每科试卷都使用这些题型；具体题型、题量与分值以当地当年考试说明和样卷为准。");
lines.push("- 本扩展包提供知识梳理与配套练习的内容底座，不承诺仅凭刷完题库即可获得某一具体分数；高考高分还取决于选科组合、当地卷种、完整模拟训练、写作与听力等专项训练及考场发挥。");
lines.push("- 每个知识点的具体范围、核心要点、高考考查方式与“不考查”边界，以 `extension/points/<pointId>.md` 范围卡与 `extension/taxonomy/points/<pointId>.json` 元数据为准。");
lines.push("");
lines.push("## 3. 分类总览");
lines.push("");
lines.push("| 分类 | ID | 扩展点 | 题目 | v1 关联 | 对应高考内容 |");
lines.push("|---|---|---:|---:|---|---|");
for (const c of plan.categories) {
  lines.push(`| ${c.title} | \`${c.id}\` | ${c.points.length} | ${c.points.length * 5} | ${c.v1Cluster ? "`" + c.v1Cluster + "`" : "新增"} | ${c.gaokaoRefs.join("、")} |`);
}
lines.push(`| **合计** | **9 类** | **${totalPoints}** | **${totalQuestions}** | — | — |`);
lines.push("");
lines.push("## 4. 知识模块与知识点清单");
lines.push("");
for (const c of plan.categories) {
  lines.push(`### 4.${plan.categories.indexOf(c) + 1} ${c.title}（\`${c.id}\`）`);
  lines.push("");
  lines.push(`定位：${c.positioning}`);
  lines.push("");
  lines.push(`高考对应：${c.gaokaoRefs.join("、")}`);
  lines.push("");
  lines.push("| 模块 | # | pointId | 知识点 | 范围卡 |");
  lines.push("|---|---:|---|---|---|");
  c.points.forEach((p, i) => {
    lines.push(`| ${p.module} | ${i + 1} | \`${p.id}\` | ${p.title} | [范围卡](extension/points/${p.id}.md) |`);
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
lines.push("| `05` | `single` 或 `short` | `challenge` | 挑战题，高考情境、材料分析、实验探究或综合推理 |");
lines.push("");
lines.push("扩展题目总数 " + totalQuestions + " 道；具体题型/难度分布与答案字母分布以 `extension/reports/VALIDATION.md` 为准。");
lines.push("");
lines.push("## 6. 高分使用路径（建议）");
lines.push("");
lines.push("1. **先定选科组合**：按所在省份的 3+1+2 / 3+3 规则，把语文、数学、英语 + 首选科目 + 两门再选科目作为主线；其余科目可按学业水平合格性考试或兴趣使用。");
lines.push("2. **按模块建立知识框架**：先读每个知识点的范围卡，掌握 `scope` 与 `keyPoints`；每科先过 `recommended=true` 的高频核心点，再补充常规与进阶点。");
lines.push("3. **每点完成 5 题闭环**：先做 `01`、`02`、`04` 检验概念与辨析，再做 `03` 检验规范表达与步骤，最后做 `05` 综合迁移；错题回到范围卡定位原因。");
lines.push("4. **阶段复盘**：按学科模块而非零散题号复习；对语文、英语写作，数学、物理、化学综合题，以及实验探究题，使用参考答案中的评分要点自查，并配合完整模拟卷与教师反馈。");
lines.push("5. **补足题库之外的训练**：英语听力需要音频输入与听说练习；语文、英语作文需要整篇限时写作与批改；高考真题、当地模拟卷和考试说明是最终校准依据。");
lines.push("");
lines.push("## 7. 文件结构与交付");
lines.push("");
lines.push("```text");
lines.push("senior/");
lines.push("  TAXONOMY.md                          # 本文件");
lines.push("  extension/");
lines.push("    README.md                          # 扩展包说明与交接");
lines.push("    AUTHORING-GUIDE.md                 # 写作、答案分布与验证契约");
lines.push("    taxonomy-plan.json                 # 分类、模块与知识点计划（源数据）");
lines.push("    taxonomy.json                      # 合并元数据后的机器可读分类（生成）");
lines.push("    workplan.json                      # 写作/验证分组与每点答案目标（内部计划）");
lines.push("    taxonomy/points/<pointId>.json     # 每个扩展点的范围元数据");
lines.push("    points/<pointId>.md                # 范围卡（由工具生成）");
lines.push("    tools/                             # 合并、校验、审计与文档生成工具");
lines.push("    bank/points/<pointId>.json         # 每个扩展点的 5 道题");
lines.push("    bank/<categoryId>.json             # 分类汇总（校验器生成，9 个）");
lines.push("    bank/senior-extension.json         # 全量扩展汇总（校验器生成）");
lines.push("    reports/VALIDATION.md              # 结构校验报告");
lines.push("    reports/verification/<pointId>.md  # 独立验证记录");
lines.push("    reports/SUMMARY.md                 # 交接总结");
lines.push("    reports/WORKLOG.md                 # 内部进度日志");
lines.push("```");
lines.push("");
lines.push("## 8. 质量与维护");
lines.push("");
lines.push("- **原创**：所有题目、材料与解析均为原创或充分改写，不复制教材、教辅、高考真题或网络题库；题目不含外部图片、链接、品牌、个人隐私和未公开的考试信息。");
lines.push("- **独立验证**：每个知识点由未参与写作的验证者先盲解再对照答案/解析，验证记录保存在 `extension/reports/verification/`。");
lines.push("- **结构校验**：`extension/tools/validate-extension.mjs` 校验分类/知识点覆盖、模块元数据、题目字段、答案规则、解析/评分要点、禁用表述与分布；要求 0 error。");
lines.push("- **与 v1 隔离**：扩展包使用 `gext-` 前缀与 `bankVersion: \"v1-ext\"`，不改变 v1 的 `bank/points/`、`points/`、`_shared/` 和共享校验器结果。是否并入 App 内容版本、如何映射新学科，由后续开发/内容汇总统一决定。");
lines.push("- **后续扩展**：可在 `taxonomy-plan.json` 中追加知识点与分类，沿用同一元数据与 5 题结构；新增内容须重新走独立验证与校验。");
lines.push("");
fs.writeFileSync(path.join(seniorDir, "TAXONOMY.md"), lines.join("\n"), "utf8");
console.log(`已写入 senior/TAXONOMY.md（${plan.categories.length} 类 / ${totalPoints} 点 / ${totalQuestions} 题）`);
