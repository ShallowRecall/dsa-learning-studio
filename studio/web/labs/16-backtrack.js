// 实验室 16：N 皇后回溯
// 逐行放皇后、每行从左到右试列：放得下就深入下一行，冲突就当场剪掉这一枝；整行都放不下时退回上一行换一列——这就是回溯。
DsaLabs.register("backtrack", {
  lesson: "16",
  title: "N 皇后：回溯是如何试错与退回的",
  shortTitle: "N 皇后回溯",
  sketch: { src: "assets/dsa-learning-illustrations/16-backtracking-nqueens.png", caption: "小黑手绘：放一个皇后，冲突就拿掉，整行都不行就退回上一行" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const n = s.n;
    // 格子状态优先级：正在试放（蓝）> 冲突的两个格子（黄）> 刚被拿掉的位置（蓝）> 皇后（绿）
    const cls = (r, c) => {
      if (s.trial && s.trial[0] === r && s.trial[1] === c) return "is-active";
      if (s.conflict && ((s.conflict[0] === r && s.conflict[1] === c) || (s.conflict[2] === r && s.cols[r] === c))) return "is-dep";
      if (s.removed && s.removed[0] === r && s.removed[1] === c) return "is-active";
      return s.cols[r] === c ? "is-pick" : "";
    };
    const grid = Array.from({ length: n }, (_, r) => Array.from({ length: n }, (_, c) => (s.cols[r] === c ? "Q" : "")));
    const board = ui.table(grid, {
      corner: "行 ＼ 列",
      colHead: (c) => `第 ${c} 列`,
      rowHead: (r) => (r === s.row ? "▶ " : "") + `第 ${r} 行`,
      cls
    });
    const found = s.solutions
      .map((sol, k) => `<div class="bt-sol" data-solution="${sol.join(",")}"><div class="muted">解 ${k + 1}：[${sol.join(", ")}]</div><pre class="bt-mini">${solutionHtml(sol)}</pre></div>`)
      .join("");

    container.innerHTML =
      `<style>.bt-sols { display: flex; flex-wrap: wrap; gap: 6px 26px; margin: 8px 0; }
.bt-mini { margin: 2px 0 0; font-family: var(--font-mono); font-size: 14px; line-height: 1.35; letter-spacing: 3px; color: var(--lesson-fg); }
.bt-board .dsa-table th, .bt-board .dsa-table td { min-width: 46px; height: 44px; padding: 4px 6px; font-size: 16px; white-space: nowrap; }
.bt-row { display: flex; flex-wrap: wrap; gap: 0 14px; align-items: flex-start; }
.bt-row > .dsa-panel:first-child { flex: 0 0 auto; }
.bt-row > .dsa-panel:last-child { flex: 1 1 200px; min-width: 200px; }</style>` +
      ui.card(
        "N 皇后：一条路走不通，就退回来换一列",
        "按行放置（每行只有一个皇后，天然不同行），每行<b>从左到右</b>逐列试：与前面各行的皇后<b>同列或同对角线</b>就当场拿掉（剪枝）；整行都放不下就退回上一行换一列。",
        ui.fields(ui.select("bt-n", SIZES, String(n), "棋盘")) +
          ui.stepperBar(s.done) +
          ui.stats([
            { label: "尝试次数", value: s.tries },
            { label: "回溯次数", value: s.backtracks },
            { label: "已找到的解", value: s.solutions.length },
            { label: "步数", value: s.steps }
          ]) +
          // 棋盘与“已找到的解”放一行、放不下时后者自动换到棋盘下方（n = 6 时棋盘更宽）；日志、伪代码各占整宽——
          // 阅读区只有 800px，棋盘、伪代码并排会把右栏挤出卡片、被裁掉
          `<div class="bt-row">` +
            ui.panel("棋盘（绿 = 皇后，蓝 = 正在试放 / 刚拿掉，黄 = 冲突；▶ 是当前处理的行）", board, "bt-board") +
            ui.panel("已找到的解（每行皇后所在的列，按找到的先后）", `<div class="bt-sols">${found || '<div class="muted">（还没有找到解）</div>'}</div>`) +
          `</div>` +
          ui.panel("每一步在做什么", ui.log(s.log, 6)) +
          ui.panel("伪代码", ui.code(CODE, s.line)) +
          ui.explain(explainText(s), s.done ? "success" : s.tone) +
          `<div class="bt-result" data-solutions="${s.solutions.length}" data-tries="${s.tries}" data-backtracks="${s.backtracks}" data-board="${s.cols.join(",")}" data-list="${s.solutions.map((sol) => sol.join(",")).join(";")}" data-n="${n}" data-done="${s.done}"></div>`
      );

    // 换 n 就从头开始：重置状态并重绘
    ui.on(container, "bt-n", "change", (el) => {
      s.n = Number(el.value);
      restart();
    });
    ui.bindStepper(container, MACHINE);
  }
});

// ---------------------------------------------------------------- 棋盘、伪代码
const SIZES = [4, 5, 6].map((n) => ({ value: String(n), label: `n = ${n}（${n} × ${n}）` }));
/** 把一个解画成本课源码（GreedyBacktrackDemo）输出那样的棋盘：每行一个皇后，皇后写作 Q */
function solutionHtml(sol) {
  return sol.map((col) => Array.from({ length: sol.length }, (_, c) => (c === col ? "Q" : ".")).join("")).join("\n");
}

const CODE = [
  "solve(row):                   # 要给第 row 行放皇后",
  "    if row == n:              # n 行都放下了",
  "        记录解 cols; return",
  "    for col in 0 .. n-1:      # 从左到右逐列试",
  "        cols[row] = col       # 试放",
  "        if safe(row, col):    # 与前面的皇后不同列、不同斜线",
  "            solve(row + 1)    # 放下，进入下一行",
  "        # 冲突：拿掉这个皇后，试下一列",
  "    # 所有列都试过了：撤销本行的选择，退回上一行（回溯）"
];
const L = DsaLabs.ui.codeMap(CODE, { base: "if row == n", record: "记录解", loop: "for col in", try: "cols[row] = col", check: "if safe(row, col)", next: "solve(row + 1)", back: "所有列都试过了" });
const HINTS = {
  try: "逐个与前面各行的皇后比较：列号相同就是同列，列差等于行差就是同对角线。",
  conflict: "这就是剪枝：这一步已经冲突，后面所有行的摆法都不用试了，整棵子树被砍掉。",
  place: "这一行确定了，带着这个选择进入下一行。",
  backtrack: "回溯 = 撤销选择：把棋盘恢复成进入这一行之前的样子，循环才能接着试下一列。",
  solution: "n 行各有一个皇后且互不攻击。记录之后还要拿掉最后一个皇后，继续找剩下的解。"
};

// ---------------------------------------------------------------- 算法（生成器：每 yield 一步，先把 state 更新成“这一步做完之后”的样子）

/** 第 row 行放在 col，会与前面哪一行的皇后冲突？返回 [行号, "col" | "diag"]；不冲突返回 null */
function firstConflict(cols, row, col) {
  for (let r = 0; r < row; r++) {
    if (cols[r] === col) return [r, "col"];
    if (Math.abs(cols[r] - col) === row - r) return [r, "diag"];
  }
  return null;
}

/** solve 会被 yield* 很多次，它的返回不是整个搜索的结束，所以自己永远不带 final */
function* solve(s, row) {
  const n = s.n;
  if (row === n) {
    s.solutions.push(s.cols.slice()); // 必须拷贝：cols 之后还会被撤销、改写
    s.row = n - 1;
    s.line = [L.base, L.record];
    yield { tone: "success", hint: HINTS.solution, msg: `找到一个解：[${s.cols.join(", ")}]（每行皇后所在的列），这是第 ${s.solutions.length} 个` };
    return;
  }
  for (let col = 0; col < n; col++) {
    s.cols[row] = col;
    s.trial = [row, col];
    s.row = row;
    s.tries++;
    s.line = [L.loop, L.try];
    yield { tone: "", hint: HINTS.try, msg: `第 ${row} 行：试着把皇后放在第 ${col} 列` };
    const hit = firstConflict(s.cols, row, col);
    s.trial = null;
    if (hit) {
      s.cols[row] = -1; // 冲突：拿掉
      s.conflict = [row, col, hit[0]];
      s.line = L.check;
      const kind = hit[1] === "col" ? "同列" : `同对角线（列差 ${Math.abs(s.cols[hit[0]] - col)} = 行差 ${row - hit[0]}）`;
      yield { tone: "danger", hint: HINTS.conflict, msg: `冲突：与第 ${hit[0]} 行（第 ${s.cols[hit[0]]} 列）的皇后${kind} → 拿掉这个皇后，${col + 1 < n ? "试下一列" : "这一行已经没有别的列了"}` };
      continue;
    }
    s.line = [L.check, L.next];
    yield { tone: "", hint: HINTS.place, msg: `第 ${row} 行第 ${col} 列与前面的皇后都不冲突 → 放下，${row + 1 < n ? `进入第 ${row + 1} 行` : `${n} 行都有皇后了`}` };
    yield* solve(s, row + 1);
    // 递归返回：下一行（或这个解）处理完了，撤销本行的选择
    const old = s.cols[row];
    s.cols[row] = -1;
    s.removed = [row, old];
    s.backtracks++;
    s.row = row;
    s.line = L.back;
    const goOn = old + 1 < n ? `接着试第 ${old + 1} 列` : "这一行后面也没有列了";
    const why = row + 1 < n ? `第 ${row + 1} 行把 ${n} 列都试完了 → 退回第 ${row} 行：拿掉第 ${old} 列的皇后，${goOn}` : `解已经记录 → 拿掉第 ${row} 行第 ${old} 列的皇后，${goOn}`;
    yield { tone: "danger", hint: HINTS.backtrack, msg: why };
  }
}

function* search(s) {
  yield* solve(s, 0);
  s.row = -1;
  s.line = -1;
  yield { tone: "success", hint: "", msg: `第 0 行的 ${s.n} 列全部试完：搜索结束，一共找到 ${s.solutions.length} 个解`, final: true }; // 整个搜索的最后一步才带 final
}

// ---------------------------------------------------------------- 状态与步进
const state = {
  n: 4,
  gen: null, done: false,
  cols: [], // cols[row]：第 row 行皇后所在的列（-1 = 这一行还没有皇后）
  solutions: [], // 找到的解，每个是 cols 的一份拷贝
  tries: 0, backtracks: 0, steps: 0,
  row: 0, // 当前在给第几行放皇后（-1 = 搜索结束）
  trial: null, // 正在试放的 [行, 列]
  conflict: null, // 这一步的冲突：[行, 列, 与第几行的皇后冲突]
  removed: null, // 刚被拿掉的皇后所在的 [行, 列]
  tone: "", line: -1, hint: "", log: []
};
let activeUi = null;

function start() {
  const s = state;
  s.gen = search(s);
  s.done = false;
  s.cols = new Array(s.n).fill(-1);
  s.solutions = [];
  s.tries = 0;
  s.backtracks = 0;
  s.steps = 0;
  s.row = 0;
  s.trial = null;
  s.conflict = null;
  s.removed = null;
  s.tone = "";
  s.line = -1;
  s.hint = "";
  s.log = [`n = ${s.n}：按行放置，每行从最左边的列开始试；同列或同对角线（列差 = 行差）就是冲突`];
}

function restart() {
  start();
  if (activeUi) activeUi.rerender();
}

function step() {
  const s = state;
  if (s.done) return;
  s.trial = null; // 清掉上一步的高亮；生成器会在 yield 之前设置这一步的
  s.conflict = null;
  s.removed = null;
  const next = s.gen.next();
  if (next.done) {
    s.done = true;
    return;
  }
  s.steps++;
  s.log.push(next.value.msg);
  s.tone = next.value.tone;
  s.hint = next.value.hint;
  if (next.value.final) s.done = true;
}

const MACHINE = {
  reset: restart,
  step: () => {
    step();
    activeUi.rerender();
  },
  isDone: () => state.done
};

function explainText(s) {
  if (s.done) {
    // 搜索树的节点数 = 递归调用次数 = 回溯次数 + 根那一次；不剪枝时每行 n 列全试，节点数是 n^0 + n^1 + … + n^n
    const noPrune = Array.from({ length: s.n + 1 }, (_, k) => s.n ** k).reduce((a, b) => a + b, 0);
    return `<b>n = ${s.n} 一共有 ${s.solutions.length} 个解；过程中尝试了 ${s.tries} 次、回溯了 ${s.backtracks} 次。</b>搜索树一共 ${s.backtracks + 1} 个节点（每次递归调用算一个）——如果不剪枝、每行把 ${s.n} 列全试完，要 ${noPrune} 个节点。越早发现冲突，砍掉的子树越大。`;
  }
  return `${DsaLabs.ui.esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">${s.hint}</span>`;
}

start();
