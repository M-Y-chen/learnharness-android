#!/usr/bin/env node
/**
 * 持续维护前的快照备份。
 * 把可能被维护任务修改的方案文件、草稿、关系图、工具与维护状态复制到
 * maintenance/backups/<YYYY-MM-DD>[-HHmmss]/，并写 manifest.json（SHA-256）。
 * 默认保留最近 30 份（--keep=N 可调）；不会触碰 maintenance/snapshots/ 基线。
 *
 * 用法：node restructure/tools/maintenance-backup.mjs [--keep=30]
 */
import fs from "node:fs";
import path from "node:path";
import crypto from "node:crypto";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const planDir = path.resolve(here, "..");
const maintDir = path.join(planDir, "maintenance");
const backupsDir = path.join(maintDir, "backups");
const argKeep = process.argv.slice(2).find((a) => a.startsWith("--keep="));
const keep = Math.max(1, Number(argKeep?.split("=")[1] || 30));

const stamp = new Intl.DateTimeFormat("sv-SE", {
  timeZone: "Asia/Shanghai",
  year: "numeric",
  month: "2-digit",
  day: "2-digit",
  hour: "2-digit",
  minute: "2-digit",
  second: "2-digit",
  hour12: false,
}).format(new Date());
const [date, time] = stamp.split(" ");
let name = date;
if (fs.existsSync(path.join(backupsDir, name))) name = `${date}-${time.replaceAll(":", "")}`;
if (fs.existsSync(path.join(backupsDir, name))) name = `${date}-${time.replaceAll(":", "")}-${Date.now()}`;
const target = path.join(backupsDir, name);

const files = [
  "taxonomy-plan.json",
  "README.md",
  "KNOWLEDGE-GRAPH.md",
  "COURSE-CHAPTERS.md",
  "COURSE-OUTLINE.md",
  "MIGRATION-MAP.md",
  "question-migration-map.csv",
  "assignments.json",
  "legacy-inventory.json",
  "graph/relations.json",
  "graph/relations.pilot.json",
  "graph/relation-types.json",
  "graph/groups.json",
  "graph/DRAFTING-GUIDE.md",
  "reports/PLAN-VALIDATION.md",
  "reports/GRAPH-VALIDATION.md",
  "maintenance/STATE.json",
  "maintenance/LOG.md",
  "maintenance/STATUS.md",
  "maintenance/ADDITIONS.json",
  "maintenance/QUESTION-SOURCES.md",
];

function addDir(relDir, filter = () => true) {
  const abs = path.join(planDir, relDir);
  if (!fs.existsSync(abs)) return;
  for (const f of fs.readdirSync(abs)) {
    const r = `${relDir}/${f}`;
    if (filter(r)) files.push(r);
  }
}
addDir("drafts", (r) => r.endsWith(".json"));
addDir("graph/drafts", (r) => r.endsWith(".json"));
addDir("tools", (r) => r.endsWith(".mjs"));

const seen = new Set();
const manifest = [];
let missing = 0;
for (const relPath of files) {
  if (seen.has(relPath)) continue;
  seen.add(relPath);
  const src = path.join(planDir, relPath);
  if (!fs.existsSync(src)) {
    missing++;
    continue;
  }
  const dst = path.join(target, relPath);
  fs.mkdirSync(path.dirname(dst), { recursive: true });
  fs.copyFileSync(src, dst);
  const buf = fs.readFileSync(src);
  manifest.push({ file: relPath.replaceAll("\\", "/"), bytes: buf.length, sha256: crypto.createHash("sha256").update(buf).digest("hex") });
}
fs.mkdirSync(target, { recursive: true });
fs.writeFileSync(
  path.join(target, "manifest.json"),
  JSON.stringify({ createdAt: stamp + " +08:00", fileCount: manifest.length, files: manifest }, null, 2) + "\n",
  "utf8"
);

// 只清理 backups/ 下形如日期（可带时间）的旧目录；基线目录不在 backups/ 内，不受影响。
let pruned = [];
if (fs.existsSync(backupsDir)) {
  const old = fs
    .readdirSync(backupsDir, { withFileTypes: true })
    .filter((d) => d.isDirectory() && /^\d{4}-\d{2}-\d{2}(-\d{6})?(-\d+)?$/.test(d.name))
    .map((d) => d.name)
    .sort()
    .reverse();
  const excess = old.slice(keep);
  for (const n of excess) {
    const victim = path.resolve(backupsDir, n);
    if (path.dirname(victim) !== path.resolve(backupsDir)) continue;
    fs.rmSync(victim, { recursive: true, force: true });
    pruned.push(n);
  }
  fs.writeFileSync(
    path.join(backupsDir, "LAST-BACKUP.txt"),
    `latest=${name}\ncreatedAt=${stamp} +08:00\nfiles=${manifest.length}\nkeep=${keep}\n`,
    "utf8"
  );
}

console.log(`已备份 ${manifest.length} 个文件${missing ? `（跳过缺失 ${missing} 个）` : ""} → ${path.relative(planDir, target).replaceAll("\\", "/")}`);
if (pruned.length) console.log(`已清理旧备份 ${pruned.length} 份，保留最近 ${keep} 份。`);
