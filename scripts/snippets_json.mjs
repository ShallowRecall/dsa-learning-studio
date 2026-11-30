// 把多语言对照台的片段导出成 JSON，供 scripts/verify_snippets.py 逐个编译检查。
//   node scripts/snippets_json.mjs            # 全部课程
//   node scripts/snippets_json.mjs 01 08      # 只导出指定课号
// 优先读 studio/web/curriculum/NN.js 片段；片段文件不存在时退回到已合并的 curriculum_data.js。
import { existsSync, readdirSync, readFileSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import vm from 'node:vm';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const webDir = path.join(root, 'studio/web');
const LANGS = ['java', 'go', 'kotlin', 'python', 'cpp', 'js'];
const wanted = process.argv.slice(2).filter((arg) => /^\d{1,2}$/.test(arg)).map((arg) => arg.padStart(2, '0'));

const topicOfLesson = new Map();
const block = /const LESSON_TO_TOPIC = \{([\s\S]*?)\};/.exec(readFileSync(path.join(webDir, 'app.js'), 'utf8'));
for (const m of block[1].matchAll(/"(\d{2})"\s*:\s*"([a-z0-9_]+)"/g)) topicOfLesson.set(m[1], m[2]);

const result = {};
for (const [num, topicId] of topicOfLesson) {
  if (wanted.length && !wanted.includes(num)) continue;
  const fragmentFile = path.join(webDir, 'curriculum', `${num}.js`);
  if (existsSync(fragmentFile)) {
    const context = { window: {} };
    vm.runInNewContext(readFileSync(fragmentFile, 'utf8'), context, { filename: fragmentFile });
    const compare = context.window.__CURRICULUM_FRAGMENT__?.compare;
    if (compare) result[num] = compare;
    continue;
  }
  if (!existsSync(path.join(webDir, 'curriculum_data.js'))) continue;
  const context = { window: {} };
  vm.runInNewContext(readFileSync(path.join(webDir, 'curriculum_data.js'), 'utf8'), context, { filename: 'curriculum_data.js' });
  const topic = (context.window.COMPARE_TOPICS || []).find((t) => t.id === topicId);
  if (topic) result[num] = topic;
}
process.stdout.write(JSON.stringify(result));
