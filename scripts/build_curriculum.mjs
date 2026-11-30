// 把 studio/web/curriculum/NN.js（每课一个片段）组装成 studio/web/curriculum_data.js。
//
//   node scripts/build_curriculum.mjs                    # 要求 18 课片段齐全
//   node scripts/build_curriculum.mjs --allow-partial    # 课程还在陆续编写时使用
//   node scripts/build_curriculum.mjs --check [...]      # 只校验片段、不写出文件（可跟课号只查某几课）
//
// 片段格式：window.__CURRICULUM_FRAGMENT__ = { lesson, compare: { id, title, takeaway, snippets }, quizzes: [...] }
// 每种语言的代码片段是否真的能编译，由 python3 scripts/verify_snippets.py 单独检查。
import { existsSync, readdirSync, readFileSync, writeFileSync } from 'node:fs';
import path from 'node:path';
import vm from 'node:vm';
import { fileURLToPath } from 'node:url';

const LANGS = ['java', 'go', 'kotlin', 'python', 'cpp', 'js'];
const TOTAL_LESSONS = 18;

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const fragmentDir = path.join(root, 'studio/web/curriculum');
const outFile = path.join(root, 'studio/web/curriculum_data.js');
const allowPartial = process.argv.includes('--allow-partial');
const checkOnly = process.argv.includes('--check');
const wanted = new Set(process.argv.slice(2).filter((arg) => /^\d{1,2}$/.test(arg)).map((arg) => arg.padStart(2, '0')));

function fail(message) {
  console.error(`[curriculum] ${message}`);
  process.exit(1);
}

function loadFragment(file, num) {
  const context = { window: {} };
  try {
    vm.runInNewContext(readFileSync(file, 'utf8'), context, { filename: file });
  } catch (error) {
    fail(`第 ${num} 课片段不是合法 JS（多半是模板字符串里的反引号 / \${ 没转义）：${error.message}`);
  }
  const fragment = context.window.__CURRICULUM_FRAGMENT__;
  if (!fragment || typeof fragment !== 'object') fail(`第 ${num} 课片段缺少 window.__CURRICULUM_FRAGMENT__`);
  return fragment;
}

function validateFragment(num, fragment, usedTopicIds, topicOfLesson) {
  const where = `第 ${num} 课`;
  if (String(fragment.lesson) !== num) fail(`${where} 片段的 lesson 字段应为 "${num}"，实际 ${JSON.stringify(fragment.lesson)}`);
  const compare = fragment.compare;
  if (!compare || typeof compare.id !== 'string' || !compare.id) fail(`${where} 缺少 compare.id`);
  const expectedId = topicOfLesson.get(num);
  if (expectedId && compare.id !== expectedId) {
    fail(`${where} 的 compare.id 应为 "${expectedId}"（与 app.js 里 LESSON_TO_TOPIC 的映射一致），实际 "${compare.id}"`);
  }
  if (usedTopicIds.has(compare.id)) fail(`compare.id 重复：${compare.id}`);
  usedTopicIds.add(compare.id);
  for (const field of ['title', 'takeaway']) {
    if (typeof compare[field] !== 'string' || !compare[field].trim()) fail(`${where} compare.${field} 为空`);
  }
  if (!compare.title.startsWith(`${num}. `)) fail(`${where} compare.title 应以 "${num}. " 开头，实际 "${compare.title}"`);
  for (const lang of LANGS) {
    const snippet = compare.snippets?.[lang];
    if (typeof snippet !== 'string' || !snippet.trim()) fail(`${where} snippets.${lang} 缺失`);
  }
  const extra = Object.keys(compare.snippets || {}).filter((lang) => !LANGS.includes(lang));
  if (extra.length) fail(`${where} snippets 里有未知的语言：${extra.join(', ')}（只允许 ${LANGS.join(' / ')}）`);
  if (!Array.isArray(fragment.quizzes) || fragment.quizzes.length !== 2) fail(`${where} 需要恰好 2 道小测`);
  fragment.quizzes.forEach((quiz, index) => {
    const at = `${where}第 ${index + 1} 题`;
    if (typeof quiz.q !== 'string' || !quiz.q.trim()) fail(`${at} 缺少题干`);
    if (typeof quiz.code !== 'string') fail(`${at} 的 code 必须是字符串（没有代码就写空串）`);
    if (!Array.isArray(quiz.options) || quiz.options.length !== 4) fail(`${at} 需要 4 个选项`);
    if (quiz.options.some((opt) => typeof opt !== 'string' || !opt.trim())) fail(`${at} 有空的选项`);
    if (quiz.options.some((opt) => opt.includes('|'))) fail(`${at} 的选项里不能出现竖线字符`);
    if (!Number.isInteger(quiz.answer) || quiz.answer < 0 || quiz.answer > 3) fail(`${at} 的 answer 必须是 0~3`);
    if (typeof quiz.explain !== 'string' || !quiz.explain.trim()) fail(`${at} 缺少解析`);
  });
  if (fragment.quizzes[0].answer === fragment.quizzes[1].answer) fail(`${where} 两道题的正确答案不要是同一个下标`);
}

// 片段里用模板字符串写代码，输出时统一转义，保证生成的 JS 可被直接解析
function literal(text) {
  return '`' + String(text).replace(/\\/g, '\\\\').replace(/`/g, '\\`').replace(/\$\{/g, '\\${') + '`';
}

// app.js 里的 课程 → 对照主题 映射（与工作台保持一致）
const topicOfLesson = new Map();
const appJs = path.join(root, 'studio/web/app.js');
if (existsSync(appJs)) {
  const block = /const LESSON_TO_TOPIC = \{([\s\S]*?)\};/.exec(readFileSync(appJs, 'utf8'));
  if (block) {
    for (const m of block[1].matchAll(/"(\d{2})"\s*:\s*"([a-z0-9_]+)"/g)) topicOfLesson.set(m[1], m[2]);
  }
}

if (!existsSync(fragmentDir)) fail(`找不到片段目录 ${fragmentDir}`);
const files = readdirSync(fragmentDir)
  .filter((name) => /^\d{2}\.js$/.test(name))
  .filter((name) => !wanted.size || wanted.has(name.slice(0, 2)))
  .sort();
if (!files.length) fail('片段目录里没有 NN.js 文件');
if (!allowPartial && !checkOnly && !wanted.size && files.length !== TOTAL_LESSONS) {
  fail(`片段数量 ${files.length} ≠ ${TOTAL_LESSONS}（课程尚未写齐时可加 --allow-partial）`);
}

const usedTopicIds = new Set();
const topics = [];
const quizzes = {};
for (const file of files) {
  const num = file.slice(0, 2);
  const fragment = loadFragment(path.join(fragmentDir, file), num);
  validateFragment(num, fragment, usedTopicIds, topicOfLesson);
  topics.push(fragment.compare);
  quizzes[num] = fragment.quizzes;
}

const quizCount = Object.values(quizzes).reduce((sum, list) => sum + list.length, 0);
const lines = [];
lines.push('// 多语言对照台数据 + 18 课共 36 道交互式小测');
lines.push('// 由 scripts/build_curriculum.mjs 根据 studio/web/curriculum/NN.js 组装而成，请修改片段后重新生成。');
lines.push('');
lines.push('window.COMPARE_TOPICS = [');
topics.forEach((topic, index) => {
  lines.push('  {');
  lines.push(`    id: ${literal(topic.id)},`);
  lines.push(`    title: ${literal(topic.title)},`);
  lines.push(`    takeaway: ${literal(topic.takeaway)},`);
  lines.push('    snippets: {');
  LANGS.forEach((lang, langIndex) => {
    lines.push(`      ${lang}: ${literal(topic.snippets[lang])}${langIndex < LANGS.length - 1 ? ',' : ''}`);
  });
  lines.push('    }');
  lines.push(index < topics.length - 1 ? '  },' : '  }');
});
lines.push('];');
lines.push('');
lines.push('window.LESSON_QUIZZES = {');
files.forEach((file, lessonIndex) => {
  const num = file.slice(0, 2);
  lines.push(`  "${num}": [`);
  quizzes[num].forEach((quiz, index) => {
    lines.push('    {');
    lines.push(`      q: ${literal(quiz.q)},`);
    lines.push(`      code: ${literal(quiz.code)},`);
    lines.push(`      options: [${quiz.options.map(literal).join(', ')}],`);
    lines.push(`      answer: ${quiz.answer},`);
    lines.push(`      explain: ${literal(quiz.explain)}`);
    lines.push(index < quizzes[num].length - 1 ? '    },' : '    }');
  });
  lines.push(lessonIndex < files.length - 1 ? '  ],' : '  ]');
});
lines.push('};');
lines.push('');

const output = lines.join('\n');
if (checkOnly) {
  if (wanted.size) {
    console.log(`[curriculum] 校验通过：${files.map((f) => f.slice(0, 2)).join(' ')} 共 ${files.length} 课片段`);
  } else {
    console.log(`[curriculum] 校验通过：${files.length} 课片段，${topics.length} 个对照主题，${quizCount} 道小测`);
  }
} else {
  writeFileSync(outFile, output);
  console.log(`[curriculum] 已生成 studio/web/curriculum_data.js：${topics.length} 个对照主题，${quizCount} 道小测`);
}
