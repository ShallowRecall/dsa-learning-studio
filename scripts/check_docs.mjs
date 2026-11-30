// 用工作台自己的渲染器检查课程 README 与根 README（工作台只支持一个 Markdown 子集，写错了网页里会乱）。
//
//   node scripts/check_docs.mjs              # 检查根 README + 全部课程 README
//   node scripts/check_docs.mjs 03 08        # 只检查指定课号
//
// 检查项：
//   1. 表格：每一行的列数必须与表头一致（渲染器按竖线切列，单元格里出现 ASCII 竖线就会错位）
//   2. 渲染后的 HTML 里不能残留 Markdown 记号（**、`、](、行首 |、# ）
//   3. mermaid 代码块必须能被 studio/web/mermaid_lite.js 渲染成 SVG（失败会退化成普通代码块）
//   4. 相对链接必须指向存在的文件；图片必须存在
//   5. ```text 块宽度不超过 100 列（中文算 2 列）；代码围栏必须带语言
//   6. 列表项不能有缩进（渲染器不支持嵌套列表）
import { existsSync, readdirSync, readFileSync, statSync } from 'node:fs';
import path from 'node:path';
import vm from 'node:vm';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const webDir = path.join(root, 'studio/web');
const wanted = process.argv.slice(2).filter((a) => /^\d{1,2}$/.test(a)).map((a) => a.padStart(2, '0'));

// 从 app.js 里把渲染相关的函数原样取出来，放进沙盒执行——保证检查的就是网页里真正用的那段逻辑
const appSource = readFileSync(path.join(webDir, 'app.js'), 'utf8');
const start = appSource.indexOf('  function renderCodeViewer(code, targetEl) {');
const end = appSource.indexOf('  init();');
if (start < 0 || end < 0) {
  console.error('[docs] 无法在 app.js 里定位渲染函数，请检查 scripts/check_docs.mjs');
  process.exit(2);
}
const sandbox = { window: {}, console };
vm.createContext(sandbox);
// labs.js 定义了全局 escapeHtml（app.js 的渲染代码直接用它），mermaid_lite.js 提供离线画图
for (const file of ['labs.js', 'mermaid_lite.js']) {
  vm.runInContext(readFileSync(path.join(webDir, file), 'utf8'), sandbox, { filename: file });
}
const lessons = readdirSync(path.join(root, 'lessons')).filter((n) => /^\d{2}_/.test(n)).map((dir) => ({
  id: dir.slice(0, 2),
  dir,
  mainFile: (readdirSync(path.join(root, 'lessons', dir)).find((f) => f.endsWith('.java') && !f.endsWith('Test.java')) || '')
}));
sandbox.__lessons = lessons.map((l) => ({ id: l.id, mainFile: l.mainFile, title: l.dir }));
vm.runInContext(
  `
  const state = { currentLessonId: "00" };
  const getLesson = (id) => __lessons.find((l) => l.id === id);
  ${appSource.slice(start, end)}
  this.renderMarkdownForCheck = (md, lessonId) => { state.currentLessonId = lessonId; return renderMarkdown(md); };
  `,
  sandbox,
  { filename: 'app.js (render part)' }
);
const render = sandbox.renderMarkdownForCheck;

function displayWidth(line) {
  let w = 0;
  for (const ch of line) w += ch.charCodeAt(0) > 0x2e7f ? 2 : 1;
  return w;
}

function checkFile(markdown, file, lessonId) {
  const problems = [];
  const warnings = [];
  const html = render(markdown, lessonId);

  // 1. 表格列数
  for (const table of html.matchAll(/<table>([\s\S]*?)<\/table>/g)) {
    const head = (table[1].match(/<thead><tr>([\s\S]*?)<\/tr>/) || [, ''])[1];
    const cols = (head.match(/<th>/g) || []).length;
    for (const row of table[1].matchAll(/<tr>([\s\S]*?)<\/tr>/g)) {
      const n = (row[1].match(/<td>/g) || []).length;
      if (row[1].includes('<th>')) continue;
      if (n !== cols) problems.push(`表格有一行 ${n} 列，表头是 ${cols} 列：${row[1].replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim().slice(0, 70)}`);
    }
  }
  // 2. 残留的 Markdown 记号（代码块里除外）
  const prose = html.replace(/<pre>[\s\S]*?<\/pre>/g, '').replace(/<code>[\s\S]*?<\/code>/g, '');
  for (const m of prose.matchAll(/<(p|li|h1|h2|h3|blockquote)>([^<]*(?:<(?!\/?(?:p|li|h1|h2|h3|blockquote)>)[^<]*)*)<\/\1>/g)) {
    const text = m[2].replace(/<[^>]+>/g, '');
    const bad = [];
    if (/\*\*/.test(text)) bad.push('**');
    if (/`/.test(text)) bad.push('反引号');
    if (/\]\(/.test(text)) bad.push('](');
    if (!text.startsWith('上一课') && /(^|\s)\|(\s|$)/.test(text)) bad.push('孤立的竖线');
    if (/^#{1,6}\s/.test(text.trim())) bad.push('行首 #');
    if (/\[.*\]\(/.test(text)) bad.push('未识别的链接语法');
    if (bad.length) problems.push(`渲染后残留 Markdown 记号 ${bad.join('、')}：${text.trim().slice(0, 60)}`);
  }
  // 3. mermaid 是否渲染成功
  const mermaidBlocks = [...markdown.matchAll(/```mermaid\n([\s\S]*?)```/g)];
  const svgCount = (html.match(/<div class="mermaid-wrap">/g) || []).length;
  if (svgCount !== mermaidBlocks.length) {
    problems.push(`有 ${mermaidBlocks.length - svgCount} 个 mermaid 图无法渲染（会被显示成代码块）`);
  }
  // 4. 链接与图片
  for (const m of markdown.matchAll(/\]\(([^)\s]+)\)/g)) {
    const href = m[1];
    if (/^https?:/.test(href)) continue;
    const target = path.resolve(path.dirname(file), href);
    if (existsSync(target)) continue;
    // 插图与相邻课程的讲义由别人负责、可能还没写好：只提示；本课目录里的文件缺失才算问题
    // 目标在“别的课程目录”里（根 README 指向各课、某课指向相邻课）也算别人的文件
    const lessonOf = (p) => (/lessons\/(\d{2}_[^/]+)\//.exec(p) || [])[1] || null;
    const elsewhere =
      href.includes('assets/') || href === '../../README.md' || (lessonOf(target) && lessonOf(target) !== lessonOf(file));
    (elsewhere ? warnings : problems).push(`链接 / 图片指向的文件不存在：${href}`);
  }
  // 5. 代码块
  const lines = markdown.replace(/\r\n/g, '\n').split('\n');
  let fence = null;
  let buf = [];
  for (const line of lines) {
    if (line.startsWith('```')) {
      if (fence === null) {
        fence = line.slice(3).trim();
        if (!fence) problems.push(`代码围栏没有写语言：\`${line}\` 所在的块`);
        buf = [];
      } else {
        if (fence === 'text') {
          buf.forEach((l, i) => {
            if (displayWidth(l) > 100) problems.push(`text 代码块第 ${i + 1} 行宽 ${displayWidth(l)} 列（上限 100）：${l.slice(0, 40)}…`);
          });
        }
        fence = null;
      }
    } else if (fence !== null) {
      buf.push(line);
    } else {
      // 6. 缩进的列表项
      if (/^\s+[-*]\s+/.test(line) || /^\s+\d+\.\s+/.test(line)) problems.push(`列表项有缩进（渲染器不支持嵌套列表）：${line.trim().slice(0, 50)}`);
      // 不在表格里却以竖线开头/结尾的行
      if (/(^|\s)\|\s/.test(line) && !line.trim().startsWith('|') && !line.trim().startsWith('上一课')) problems.push(`行内出现疑似表格的竖线，但这一行不是表格行：${line.trim().slice(0, 50)}`);
    }
  }
  if (fence !== null) problems.push('代码围栏没有闭合');
  return { problems, warnings };
}

const targets = [];
if (!wanted.length && existsSync(path.join(root, 'README.md'))) targets.push({ file: path.join(root, 'README.md'), lessonId: '00' });
for (const lesson of lessons) {
  if (wanted.length && !wanted.includes(lesson.id)) continue;
  const file = path.join(root, 'lessons', lesson.dir, 'README.md');
  if (existsSync(file)) targets.push({ file, lessonId: lesson.id });
}
let bad = 0;
for (const { file, lessonId } of targets) {
  const { problems, warnings } = checkFile(readFileSync(file, 'utf8'), file, lessonId);
  const rel = path.relative(root, file);
  warnings.forEach((w) => console.log(`    （提示）${rel}: ${w}`));
  if (problems.length) {
    bad++;
    console.log(`[docs FAIL] ${rel}：${problems.length} 个问题`);
    problems.forEach((p) => console.log(`    ${p}`));
  } else {
    console.log(`[docs OK] ${rel}`);
  }
}
console.log(bad ? `文档检查：${targets.length} 篇，${bad} 篇有问题` : `文档检查：${targets.length} 篇全部通过`);
process.exit(bad ? 1 : 0);
