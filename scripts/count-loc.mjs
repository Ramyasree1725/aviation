import fs from 'node:fs';
import path from 'node:path';

const ROOT = process.cwd();
const EXCLUDE_DIRS = new Set(['node_modules', 'target', 'dist', '.git', '.idea', 'coverage']);
const INCLUDE_EXT = new Set(['.java', '.js', '.jsx', '.css', '.html', '.sql', '.yml', '.yaml', '.xml', '.md', '.json', '.mjs']);

let totalFiles = 0;
let totalLines = 0;
let nonEmptyLines = 0;
const byArea = {};

function walk(dir) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (EXCLUDE_DIRS.has(entry.name) || entry.name === 'package-lock.json') continue;
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walk(full);
    else if (INCLUDE_EXT.has(path.extname(entry.name).toLowerCase())) {
      const lines = fs.readFileSync(full, 'utf8').split(/\r?\n/);
      const nonEmpty = lines.filter((l) => l.trim().length > 0).length;
      const area = path.relative(ROOT, full).includes(path.sep) ? path.relative(ROOT, full).split(path.sep)[0] : 'root';
      totalFiles += 1;
      totalLines += lines.length;
      nonEmptyLines += nonEmpty;
      byArea[area] = (byArea[area] || 0) + nonEmpty;
    }
  }
}

walk(ROOT);
console.log(JSON.stringify({ totalFiles, totalLines, nonEmptyLines, byArea }, null, 2));
