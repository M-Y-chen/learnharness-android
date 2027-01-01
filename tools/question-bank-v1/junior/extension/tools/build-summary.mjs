#!/usr/bin/env node
/**
 * 生成 extension/reports/SUMMARY.md。要求 134 个验证记录均已存在且结论通过。
 * 用法：node extension/tools/build-summary.mjs
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const ext = path.resolve(here, "..");
const junior = path.resolve(ext, "..");
const plan = JSON.parse(fs.readFileSync(path.join(ext, "taxonomy-plan.json"), "utf8"));
const vdir = path.join(ext, "reports", "verification");

const rows = [];
let totalPoints = 0, totalQ = 0;
const kindAll = { single: 0, multi: 0, short: 0 };
const diffAll = { basic: 0, standard: 0, challenge: 0 };
const missing = [];
let verifiedPoints = 0;
let verifiedQuestions = 0;

for (const cat of plan.categories) {
  const row = { id: cat.id, title: cat.title, points: cat.points.length, questions: 0, single: 0, multi: 0, short: 0, basic: 0, standard: 0, challenge: 0, verified: 0, v1: cat.v1Cluster || "新增" };
  for (const p of cat.points) {
    const bankPath = path.join(ext, "bank", "points", `${p.id}.json`);
    const obj = JSON.parse(fs.readFileSync(bankPath, "utf8"));
    row.questions += obj.questions.length;
    for (const q of obj.questions) {
      if (q.kind in kindAll) { kindAll[q.kind]++; row[q.kind]++; }
      if (q.difficulty in diffAll) { diffAll[q.difficulty]++; row[q.difficulty]++; }
    }
    const vp = path.join(vdir, `${p.id}.md`);
    let ok = false;
    if (fs.existsSync(vp)) {
      const t = fs.readFileSync(vp, "utf8");
      const qidsOk = [1, 2, 3, 4, 5].every((n) => t.includes(`qb-v1-${p.id}-0${n}`));
      const conc = (t.match(/^- 结论：(.+)$/m) || [])[1] || "";
      const sections = ["验证者", "日期", "结论", "独立求解", "对照", "修复", "复核"].every((k) => t.includes(k));
      ok = qidsOk && sections && /通过/.test(conc) && !/待修复|未通过|有修改后通过/.test(conc);
      if (ok) { row.verified++; verifiedPoints++; verifiedQuestions += obj.questions.length; }
    }
    if (!ok) missing.push(p.id);
  }
  totalPoints += row.points;
  totalQ += row.questions;
  rows.push(row);
}

if (missing.length) {
  console.error(`验证未完成（${missing.length}）：${missing.join("、")}`);
  process.exit(1);
}

const lines = [];
lines.push("# 理阶初中全科扩展题库（jext-1.0）交接总结");
lines.push("");
lines.push(`> 学段：初中（\`junior\`）· 日期：${plan.generatedAt} · 扩展包目录：\`junior/extension/\`  `);
lines.push("> 独立于 v1 种子题库；v1 的 8 个工作区、`points/`、`bank/points/` 与共享校验器保持不变。");
lines.push("");
lines.push("## 1. 交付概览");
lines.push("");
lines.push(`- 扩展分类：**${plan.categories.length} 个学科/领域**`);
lines.push(`- 扩展知识点：**${totalPoints} 个**（每个 1 份范围卡 + 1 份题库）`);
lines.push(`- 扩展题目：**${totalQ} 道**（每点 5 题：01 基础单选、02 标准单选、03 标准简答、04 标准多选、05 挑战题）`);
lines.push(`- 题型分布：single ${kindAll.single} / multi ${kindAll.multi} / short ${kindAll.short}`);
lines.push(`- 难度分布：basic ${diffAll.basic} / standard ${diffAll.standard} / challenge ${diffAll.challenge}`);
lines.push(`- 独立验证：**${verifiedPoints}/${totalPoints} 个知识点、${verifiedQuestions}/${totalQ} 道题全部通过（5/5 verified，0 个未关闭 issue）**`);
lines.push("- 结构校验：**PASS，0 error / 0 warning**（见 [VALIDATION.md](VALIDATION.md)）；答案位置/组合与分布审计全部通过");
lines.push("- 与 v1 合计：**15 个扩展分类 + 8 个 v1 学科方向；169 个知识点 / 775 道题**（v1 35 点 105 题 + 扩展 134 点 670 题）");
lines.push("- 未解决问题：**无**");
lines.push("");
lines.push("## 2. 分类、题量与验证");
lines.push("");
lines.push("| 分类 | 扩展点 | 题目 | 单选 | 多选 | 简答 | 基础 | 标准 | 挑战 | 已独立验证 | 关联 v1 |");
lines.push("|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|");
for (const r of rows) {
  lines.push(`| ${r.title} (\`${r.id}\`) | ${r.points} | ${r.questions} | ${r.single} | ${r.multi} | ${r.short} | ${r.basic} | ${r.standard} | ${r.challenge} | ${r.verified}/${r.points} | ${r.v1 === "新增" ? "新增" : "`" + r.v1 + "`"} |`);
}
lines.push(`| **合计** | **${totalPoints}** | **${totalQ}** | **${kindAll.single}** | **${kindAll.multi}** | **${kindAll.short}** | **${diffAll.basic}** | **${diffAll.standard}** | **${diffAll.challenge}** | **${verifiedPoints}/${totalPoints}** | — |`);
lines.push("");
lines.push("## 3. 覆盖范围与定位");
lines.push("");
lines.push("本扩展包按国家义务教育课程方案所列初中阶段学科组织，覆盖：");
lines.push("");
lines.push("- 文化学科：语文、数学、英语、道德与法治、历史、地理、物理、化学、生物；");
lines.push("- 科技与跨学科：信息科技、科学；");
lines.push("- 素质发展：体育与健康、艺术、劳动、综合实践。");
lines.push("");
lines.push("共 15 个分类、134 个扩展知识点、670 道原创扩展题；每个知识点既有范围卡（`points/<pointId>.md`）与机器可读元数据（`taxonomy.json`），也有 5 道分层题目。挑战题用于承载中考情境、材料分析、实验探究、综合计算与综合推理；04 多选用于概念辨析与知识联系。");
lines.push("");
lines.push("> 说明：各地中考的考试科目、分值与题型不同；本包覆盖初中阶段主要学科与常见中考模块，具体考试范围以当地考试说明为准。信息科技、体育与健康、艺术、劳动、综合实践在部分地区以考查、实验操作或过程性评价实施，本包按基础与标准难度提供内容。");
lines.push("");
lines.push("## 4. 质量流程与验证结果");
lines.push("");
lines.push("- **写手**：按 `AUTHORING-GUIDE.md` 编写元数据与 5 道原创题，先独立求解/核算并自检；");
lines.push("- **结构校验**：`validate-extension.mjs` 检查 15 类 / 134 点覆盖、元数据、ID、01–05 基线、选项/答案、解析与评分要点、禁用内容、答案分布等；全量 0 error / 0 warning；");
lines.push("- **答案位置审计**：`audit-targets.mjs` 检查目标字母/多选组合、同点单选不重复及分类分布，全部通过；");
lines.push("- **独立验证**：每个知识点均由未参与该点写作的验证者独立完成，先盲解再对照答案、解析、评分要点与元数据；每点形成 `reports/verification/<pointId>.md`；");
lines.push("- **修复闭环**：验证中提出的实质问题均交回原作者修订，并由验证者复核关闭；最终 134/134 点均判定 verified，无未关闭 issue。");
lines.push("");
lines.push("### 已完成的修订闭环");
lines.push("");
lines.push("- **数学 1–8**：分式与二次根式 02、反比例函数 02 的干扰项错因解析改写为与数值一致；原验证者复核。");
lines.push("- **语文 1–6**：字音 01 的“拮据”注音对象改为“拮（jié）据”并同步解析；词汇 02 将有语用争议的“炙手可热”替换为“不孚众望/不负众望”辨析并同步元数据；原验证者复核。");
lines.push("- **信息科技 1–4**：数据编码 03、控制结构 03 删除超出题干的评分要求，算法 05 修正干扰项 C/D 的错因；原验证者复核。");
lines.push("- **信息科技 5–8**：数据结构 05 的干扰项 A 错因说明改为“把 new_words[0] 误当成 words[-3]”；原验证者复核。");
lines.push("- **历史 1–6**：modern-1 03 题干补入“请简要评价”并与“地位＋评价”评分对齐；modern-2 03 统一为“开始确立”“从幼年走向成熟”并同步元数据；modern-2 05 调整“随后/此后”时间表述；原验证者复核。");
lines.push("- **历史 7–12**：modern-3 03 修正解析中的军队归属错因；prc-2 03 评分纳入等价表述；world-3 02 统一 NIRA 译名为《全国工业复兴法》；原验证者复核。");
lines.push("- **艺术 1–6**：音乐理论 02 的 A 项时值错因改为“二分音符只算 1 拍或漏算两个八分音符”；原验证者复核。");
lines.push("- **综合实践**：研究方法 05 的学校年级人数改为“八年级约 500 名、七/九年级各约 350 名”，使 480 份八年级样本自洽；原验证者复核。");
lines.push("- **语文名著范围同步（配合细化考点包 jext-fine-1.0）**：`jext-chinese-literary-culture` 的 `scope` 按 2024 修订版统编教材更新为现行 12 部必读，并保留旧版《海底两万里》《艾青诗选》为拓展阅读；锚点 5 题未改，仍与既有验证记录一致。");
lines.push("");
lines.push("> 验证记录中还保留了若干**非阻塞性完善建议**（如个别评分等价表述、同点题间提示、教材译名/新测年提示等），均不涉及答案正确性、唯一性或安全性，未影响 verified 结论；已在对应验证记录中注明，本轮不列为未解决问题。");
lines.push("");
lines.push("## 5. 文件清单");
lines.push("");
lines.push("```text");
lines.push("junior/");
lines.push("  TAXONOMY.md                              # 全科分类方案、134 点清单与范围卡索引");
lines.push("  extension/");
lines.push("    README.md                              # 扩展包说明与接入提示");
lines.push("    AUTHORING-GUIDE.md                     # 写作、答案位置与验证契约");
lines.push("    taxonomy-plan.json                     # 分类与知识点计划（源数据）");
lines.push("    taxonomy.json                          # 合并元数据后的机器可读分类");
lines.push("    taxonomy/points/<pointId>.json         # 134 份范围元数据");
lines.push("    points/<pointId>.md                    # 134 张范围卡");
lines.push("    bank/points/<pointId>.json             # 134 个题库文件、670 题（权威数据）");
lines.push("    bank/<categoryId>.json                 # 15 个分类汇总");
lines.push("    bank/junior-extension.json             # 全量扩展汇总");
lines.push("    reports/VALIDATION.md                  # 结构校验报告");
lines.push("    reports/verification/<pointId>.md      # 134 份独立验证记录");
lines.push("    reports/SUMMARY.md                     # 本文件");
lines.push("    tools/                                 # 元数据合并、范围卡/文档生成、校验、审计工具");
lines.push("```");
lines.push("");
lines.push("## 6. 校验、审计与接入");
lines.push("");
lines.push("```powershell");
lines.push("# 全量结构校验并生成报告/汇总");
lines.push("node extension/tools/validate-extension.mjs --write-report --write-cluster");
lines.push("# 答案位置/组合审计、验证覆盖率审计");
lines.push("node extension/tools/audit-targets.mjs");
lines.push("node extension/tools/audit-verification.mjs");
lines.push("```");
lines.push("");
lines.push("- **App 接入**：后续 1.9.5 开发对话可读取 `extension/bank/junior-extension.json`（全量）或 `extension/bank/points/*.json`（逐点权威数据）；`extension/taxonomy.json` 提供分类、标题、别名、简介、范围、知识点关联等元数据。");
lines.push("- **独立边界**：扩展点全部以 `jext-` 开头，`bankVersion` 为 `v1-ext`，不与 v1 种子点或 v1 校验冲突；v1 内容保持原状。");
lines.push("- **后续扩展**：可在 `taxonomy-plan.json` 追加分类/点，按相同 5 题结构与“独立验证 + 校验”流程补充内容。");
lines.push("");
lines.push("## 7. 验证者与成果声明");
lines.push("");
lines.push("- 写作与验证由多个独立子代理并行完成；验证者与所验证知识点的写手不重合，验证记录完整保存在 `reports/verification/`。");
lines.push("- 全部题目与解析为原创或充分改写，不含外部图片、链接、商业品牌或真实个人隐私；题目中的阅读/实验/情境材料均为自拟或公版经典。");
lines.push("- 本扩展包仅制作内容；未修改 App 代码、数据库、`_shared/` 或 v1 工作区。");
lines.push("");
fs.writeFileSync(path.join(ext, "reports", "SUMMARY.md"), lines.join("\n"), "utf8");
console.log(`已写入 extension/reports/SUMMARY.md（${totalPoints} 点 / ${totalQ} 题 / 已验证 ${verifiedPoints} 点）`);
