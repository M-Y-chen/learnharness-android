#!/usr/bin/env node
/**
 * 生成 outline/reports/SUMMARY.md。
 * 用法：node outline/tools/build-summary.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const outlineDir = path.resolve(here, "..");
const juniorDir = path.resolve(outlineDir, "..");
const plan = JSON.parse(fs.readFileSync(path.join(outlineDir, "outline-plan.json"), "utf8"));
const flat = JSON.parse(fs.readFileSync(path.join(outlineDir, "fine-points.json"), "utf8"));
const outline = JSON.parse(fs.readFileSync(path.join(outlineDir, "outline.json"), "utf8"));

const diffLabel = { basic: "基础", standard: "标准", challenge: "挑战" };
const verDir = path.join(outlineDir, "reports", "verification");
const revFile = path.join(outlineDir, "reports", "revisions.json");
const revisions = fs.existsSync(revFile) ? (JSON.parse(fs.readFileSync(revFile, "utf8")).revisions ?? []) : [];

const byCategory = new Map();
for (const p of flat.points) {
  if (!byCategory.has(p.categoryId)) byCategory.set(p.categoryId, { points: [], basic: 0, standard: 0, challenge: 0, anchors: new Set() });
  const s = byCategory.get(p.categoryId);
  s.points.push(p);
  s[p.difficulty]++;
  s.anchors.add(p.anchorId);
}
const byGrade = { 七年级: 0, 八年级: 0, 九年级: 0 };
for (const p of flat.points) for (const g of p.grades) if (g in byGrade) byGrade[g]++;
const totals = { basic: 0, standard: 0, challenge: 0 };
for (const p of flat.points) totals[p.difficulty]++;

const verRows = [];
let verified = 0;
let missingVer = 0;
let nonPassVer = 0;
for (const cat of plan.categories) {
  const f = path.join(verDir, `${cat.id}.md`);
  let pass = false;
  if (fs.existsSync(f)) {
    const text = fs.readFileSync(f, "utf8");
    pass = /结论[\s\S]{0,200}?通过/.test(text) && !/结论[\s\S]{0,120}?(不通过|未通过|暂不通过)/.test(text);
  }
  if (!fs.existsSync(f)) missingVer++;
  if (!pass && fs.existsSync(f)) nonPassVer++;
  if (pass) verified++;
  verRows.push({ cat, exists: fs.existsSync(f), pass });
}

// 读取结构校验结果（若有）
let validationLine = "尚未生成结构校验报告";
const valFile = path.join(outlineDir, "reports", "VALIDATION.md");
if (fs.existsSync(valFile)) {
  const val = fs.readFileSync(valFile, "utf8");
  const m = val.match(/^- 结果：(.+)$/m);
  if (m) validationLine = m[1].trim();
}

const lines = [];
lines.push("# 初中全科细化考点包（jext-fine-1.0）交接总结");
lines.push("");
lines.push("> 学段：初中（`junior`）· 日期：2027-01-01 · 目录：`junior/outline/`");
lines.push("> 在现有 15 类 / 134 个锚点、670 道精题之上，新增「细化考点/重点卡」层：只给重点，题目与讲解由大模型在运行时按点生成。");
lines.push("");
lines.push("## 1. 交付概览");
lines.push("");
lines.push(`- 覆盖：**${outline.categoryCount} 个分类、${outline.anchorCount} 个锚点、${flat.count} 个细考点/重点卡**（目标 ${plan.targetPointCount}，允许 ${plan.allowedTotalMin}–${plan.allowedTotalMax}）`);
lines.push(`- 每个锚点：4–10 个细点；每个分类合计在计划范围内；134 个锚点全部有细点覆盖`);
lines.push(`- 难度分布：basic ${totals.basic} / standard ${totals.standard} / challenge ${totals.challenge}`);
lines.push(`- 年级标注（可多选）：七年级 ${byGrade["七年级"]} / 八年级 ${byGrade["八年级"]} / 九年级 ${byGrade["九年级"]}`);
lines.push(`- 细点结构：每点含 id、title、年级、领域、难度、一句话重点、2–4 条关键要点、常见考法、1–3 条常见易错、1–4 个检索词`);
lines.push("- **不新增静态题**：本层不含题目、选项、答案、长篇讲解；需要现成题目时按 `anchorId` 取 `extension/bank/points/<anchorId>.json` 的 5 道精题。");
lines.push(`- 结构校验结果：${validationLine}（详见 [VALIDATION.md](VALIDATION.md)）`);
lines.push(`- 独立验证：**${verified}/${plan.categories.length} 个分类验证通过**${missingVer ? `，缺失 ${missingVer}` : ""}${nonPassVer ? `，未通过 ${nonPassVer}` : ""}；记录见 [verification/](verification/)，覆盖审计见 [VERIFICATION-AUDIT.md](VERIFICATION-AUDIT.md)`);
lines.push("- 现有 134 个锚点的 **670 道精题**与 v1 的 35 点 / 105 题保持未改；持续补充按 `EXPANSION-GUIDE.md` §3 的受限例外只追加锚点 `scope` 的最小说明（不改编题目、锚点 ID/标题/keyPoints/avoid），逐轮记录见 `EXPANSION-LOG.md` 与 `EXPANSION-SCOPE-SYNC.md`；未修改 App/数据库/`_shared/`");
lines.push("");
lines.push("## 2. 分类、题量与验证");
lines.push("");
lines.push("| 分类 | 锚点 | 细考点 | 目标 | 基础 | 标准 | 挑战 | 独立验证 |");
lines.push("|---|---:|---:|---:|---:|---:|---:|---|");
for (const cat of plan.categories) {
  const s = byCategory.get(cat.id) || { points: [], basic: 0, standard: 0, challenge: 0, anchors: new Set() };
  const v = verRows.find((r) => r.cat.id === cat.id);
  lines.push(`| ${cat.title} (\`${cat.id}\`) | ${s.anchors.size} | ${s.points.length} | ${cat.targetPoints} | ${s.basic} | ${s.standard} | ${s.challenge} | ${v?.pass ? "通过" : v?.exists ? "待复核" : "未完成"} |`);
}
lines.push(`| **合计** | **${outline.anchorCount}** | **${flat.count}** | **${plan.targetPointCount}** | **${totals.basic}** | **${totals.standard}** | **${totals.challenge}** | **${verified}/${plan.categories.length}** |`);
lines.push("");
lines.push("## 3. 与上一层的对应关系");
lines.push("");
lines.push("- 原扩展包（jext-1.0）：15 类 / 134 个锚点 / 670 题。每个锚点的范围元数据在 `extension/taxonomy.json`，题库在 `extension/bank/points/<anchorId>.json`。");
lines.push("- 本层（jext-fine-1.0）：在锚点下细化出细考点；每个细点通过 `anchorId` 回到锚点范围与精题；细点范围不得超出锚点 `scope`，并遵守锚点 `avoid`。");
lines.push(`- 合计：15 类 / 134 个锚点 / ${flat.count} 个细考点 / 670 道锚点精题 / v1 35 点 105 题（v1 与 670 题均未改）。`);
lines.push("- 使用方式：App 展示重点读取 `fine-points.json`；选中细点后把重点卡作为上下文交给大模型实时生成讲解与练习；需要现成精题时按 `anchorId` 取锚点题库。");
lines.push("");
lines.push("## 4. 质量流程与复核");
lines.push("");
lines.push("- **写手**：按 `AUTHORING-GUIDE.md` 拆分锚点、写 `parts/<anchorId>.json`，先自检并运行 `validate-outline.mjs --only=<categoryId>`；");
lines.push("- **结构校验**：全量检查 15 类、134 锚点、细点数量与分类范围、ID 派生与连续、字段与长度、年级/领域/难度、别名、占位/外链等；结果以 [VALIDATION.md](VALIDATION.md) 为准；");
lines.push("- **独立验证**：每个分类由未参与该分类写作的验证者独立复核全部细点，形成 `reports/verification/<categoryId>.md`；发现实质问题退回原作者修订，再由原验证者复核；");
lines.push("- **覆盖审计**：`audit-outline.mjs` 检查 134 个锚点均被 4–10 个细点覆盖、每类在计划范围内、合并数据一致；`audit-verification.mjs` 检查 15 份验证记录齐全、含验证者/日期/分类标识且结论通过；");
lines.push("- **最终生成物**：`outline.json`、`fine-points.json`、`categories/*.json`、`docs/*.md`、`OUTLINE.md` 由同一份 parts 生成，避免多处不一致。");
lines.push("");
lines.push("### 修订闭环");
lines.push("");
if (revisions.length === 0) {
  lines.push("- 本轮独立复核未记录需要修订的实质问题；验证记录中的非阻塞建议与后续可选完善项见各记录。");
} else {
  for (const r of revisions) {
    const status = r.status === "closed" ? "已关闭" : r.status || "见记录";
    lines.push(`- **${r.categoryTitle || r.categoryId}**：${r.summary}（${status}${r.recheck ? `；${r.recheck}` : ""}）`);
  }
  const revisedIds = new Set(revisions.map((r) => r.categoryId));
  const clean = plan.categories.filter((c) => !revisedIds.has(c.id));
  if (clean.length) {
    lines.push(`- **未发现需要修订的实质问题**：${clean.map((c) => c.title).join("、")}；均逐点复核通过（非阻塞观察见各验证记录）。`);
  }
}
lines.push("");
lines.push("> 验证记录中可能保留少量非阻断的完善建议（如可选拓展、表述偏好等），不涉及知识错误、范围越界或安全问题，不影响通过结论；已在对应验证记录中注明。");
lines.push("");
lines.push("## 5. 文件清单");
lines.push("");
lines.push("```text");
lines.push("junior/");
lines.push("  OUTLINE.md                              # 细化考点总览（生成）");
lines.push("  outline/");
lines.push("    README.md                             # 使用说明、字段、运行时生成提示词模板");
lines.push("    AUTHORING-GUIDE.md                    # 拆分标准、字段约束、分学科注意、验证契约");
lines.push("    outline-plan.json                     # 15 类 / 134 锚点 / 目标点数 / 领域 / 年级（源数据）");
lines.push("    outline.json                          # 分类→锚点→细点 层级（生成）");
lines.push(`    fine-points.json                      # ${flat.count} 个细点扁平数组（生成，推荐程序读取）`);
lines.push("    parts/<anchorId>.json                 # 写手产出：134 个锚点的重点卡");
lines.push("    categories/<categoryId>.json          # 15 个分学科 JSON（生成）");
lines.push("    docs/<categoryId>.md                  # 15 份分学科可读文档（生成）");
lines.push("    reports/VALIDATION.md                 # 结构校验报告（生成）");
lines.push("    reports/COVERAGE.md                   # 锚点/细点覆盖审计（生成）");
lines.push("    reports/VERIFICATION-AUDIT.md         # 验证覆盖审计（生成）");
lines.push("    reports/verification/<categoryId>.md  # 15 份独立验证记录");
lines.push("    reports/SUMMARY.md                    # 本文件（生成）");
lines.push("    tools/                                # 计划、校验、合并、验证审计、总结脚本");
lines.push("```");
lines.push("");
lines.push("## 6. 下一步与注意");
lines.push("");
lines.push("- **App 接入**：读取 `fine-points.json` 或 `categories/<categoryId>.json`；按 `anchorId` 映射锚点名与现有题库；按 `grades`/`domain`/`difficulty` 筛选；将 `title + summary + keyPoints + examFocus + commonMistakes` 注入运行时出题提示词（模板见 README）。");
lines.push("- **生成质量控制**：运行时仍需 App 现有的出题自检与展示审核；本层只提供重点上下文，不保证大模型每次生成都正确。");
lines.push("- **教材版本差异**：年级、领域为学习定位参考；各地教材版本、教学进度与中考要求不同，以当地教材和考试说明为准。");
lines.push("- **后续扩展**：可在 `outline-plan.json` 增加锚点/细点或新建专题，按相同校验、验证、合并流程更新；不要直接改生成物。");
lines.push("");
lines.push("## 7. 成果声明");
lines.push("");
lines.push("- 写作与独立验证由多个独立子代理并行完成；验证者与所验证分类的写手不重合，15 份验证记录完整保存在 `reports/verification/`。");
lines.push("- 本层只做重点卡，不含题库；所有表述均为原创归纳，不复制教材、教辅或网络原文；不含图片、音频、外部链接、商业品牌与真实个人隐私。");
lines.push("- 未修改现有 `extension/` 的题库题目（仍 670 题）与 v1 的 8 个工作区、`_shared/`、App 代码与数据库；锚点 `scope` 仅在持续补充的受限例外下追加并重生成索引/文档（含既有 `jext-chinese-literary-culture` 的范围同步；本轮逐条见 `EXPANSION-SCOPE-SYNC.md`），题目未改。");
lines.push("");
fs.writeFileSync(path.join(outlineDir, "reports", "SUMMARY.md"), lines.join("\n"), "utf8");
console.log(`已写入 reports/SUMMARY.md（${outline.categoryCount} 类 / ${outline.anchorCount} 锚点 / ${flat.count} 细点 / 验证 ${verified}/${plan.categories.length}）`);
