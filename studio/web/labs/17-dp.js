// 实验室 17：0-1 背包填表
// 逐格填出 0-1 背包的 DP 表：每个格子只依赖上一行的两个格子（“不放”与“放”），最后回溯出选了哪些物品。
DsaLabs.register("dp", {
  lesson: "17",
  title: "0-1 背包：一张表是怎么填出来的",
  shortTitle: "0-1 背包填表",
  sketch: { src: "assets/dsa-learning-illustrations/17-dp-knapsack.png", caption: "小黑手绘：当前格 = 上一行两个格子推出来的" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const cap = s.cap;

    // 表格：null 显示为空；当前格蓝色，依赖的格子黄色，最终答案绿色
    const grid = s.dp.map((row) => row.map((v) => (v === null ? "" : String(v))));
    const cls = (r, c) => {
      if (!s.done && r === s.row && c === s.col) return "is-active";
      if (s.deps.some(([dr, dc]) => dr === r && dc === c)) return "is-dep";
      if (s.done && r === ITEMS.length && c === cap) return "is-pick";
      if (s.done && s.chosen.includes(r)) return "is-done";
      return "";
    };
    const itemCells = ui.cells(
      ITEMS.map((it) => `重${it.w} 值${it.v}`),
      {
        compact: true,
        idx: (k) => `物品 ${k + 1}`,
        text: (v) => v,
        cls: (v, k) => (!s.done && s.row === k + 1 ? "is-active" : s.done && s.chosen.includes(k + 1) ? "is-done" : "")
      }
    );

    container.innerHTML = ui.card(
      "0-1 背包：每个格子 = 上一行两个格子推出来",
      `dp[i][c] 表示“只考虑前 i 件物品、背包容量为 c 时的最大价值”。<b>不放</b>第 i 件：沿用 dp[i−1][c]；<b>放</b>第 i 件（要 c ≥ 重量）：dp[i−1][c − w] + v。两者取大。`,
      ui.fields(
        ui.select(
          "dp-cap",
          [6, 8, 10].map((c) => ({ value: String(c), label: `容量 ${c}` })),
          String(cap),
          "背包容量"
        ) +
          ui.code(CODE, s.line)
      ) +
        ui.stepperBar(s.done) +
        ui.stats([
          { label: "正在填", value: s.done ? "—" : `第 ${s.row} 行、容量 ${s.col}` },
          { label: "已填格子", value: `${s.filled} / ${s.total}` },
          { label: "最大价值", value: s.done ? s.answer : "—" }
        ]) +
        ui.panel("物品（每件最多选一次）", itemCells) +
        ui.panel("DP 表（行 = 考虑到第几件物品，列 = 背包容量）", ui.table(grid, { corner: "物品 ＼ 容量", colHead: (c) => String(c), rowHead: rowHead, cls })) +
        ui.panel("每一步在做什么", ui.log(s.log, 6)) +
        ui.explain(explainText(s), s.done ? "success" : "") +
        `<div class="dp-result" data-answer="${s.done ? s.answer : ""}" data-row="${s.row}" data-col="${s.col}" data-done="${s.done}" data-chosen="${s.chosen.join(",")}"></div>`
    );

    ui.on(container, "dp-cap", "change", (el) => {
      s.cap = Number(el.value);
      restart();
    });
    ui.bindStepper(container, MACHINE);
  }
});

const esc = (text) => DsaLabs.ui.esc(text);

const ITEMS = [
  { w: 2, v: 3 },
  { w: 3, v: 4 },
  { w: 4, v: 5 },
  { w: 5, v: 8 }
];
const CODE = ["for i in 1..n:", "    for c in 0..capacity:", "        dp[i][c] = dp[i-1][c]              # 不放", "        if c >= w[i]:", "            dp[i][c] = max(dp[i][c],", "                dp[i-1][c - w[i]] + v[i])  # 放"];
const CODE_LINES = DsaLabs.ui.codeMap(
  CODE,
  { outer: "for i in", inner: "for c in", skip: "dp[i][c] = dp[i-1][c]", check: "if c >= w[i]", take: "dp[i-1][c - w[i]]" }
);

// ---------------------------------------------------------------- 填表（生成器）

function* fillSteps(s) {
  const cap = s.cap;
  s.row = 0;
  s.col = -1;
  s.line = CODE_LINES.outer;
  for (let c = 0; c <= cap; c++) s.dp[0][c] = 0;
  s.filled = cap + 1;
  yield { msg: `第 0 行：一件物品都不选，任何容量下价值都是 0` };
  for (let i = 1; i <= ITEMS.length; i++) {
    const { w, v } = ITEMS[i - 1];
    for (let c = 0; c <= cap; c++) {
      s.row = i;
      s.col = c;
      s.line = CODE_LINES.skip;
      const skipValue = s.dp[i - 1][c];
      s.deps = [[i - 1, c]];
      if (c < w) {
        s.dp[i][c] = skipValue;
        s.filled++;
        yield { msg: `物品 ${i}（重 ${w}，值 ${v}），容量 ${c}：容量 ${c} 小于重量 ${w}，放不下 → 只能不放，取上一行的 ${skipValue}` };
        continue;
      }
      s.deps.push([i - 1, c - w]);
      s.line = CODE_LINES.take;
      const takeValue = s.dp[i - 1][c - w] + v;
      const best = Math.max(skipValue, takeValue);
      s.dp[i][c] = best;
      s.filled++;
      const verdict = takeValue > skipValue ? "（放进去更划算）" : takeValue === skipValue ? "（放不放都一样，按不放处理）" : "（不如不放）";
      yield {
        msg: `物品 ${i}（重 ${w}，值 ${v}），容量 ${c}：不放 = ${skipValue}；放 = dp[${i - 1}][${c - w}] + ${v} = ${s.dp[i - 1][c - w]} + ${v} = ${takeValue} → 取 ${best}${verdict}`
      };
    }
    s.line = CODE_LINES.outer;
    yield { msg: `第 ${i} 行填完：只考虑前 ${i} 件物品时，各容量下的最大价值都已确定` };
  }
  // 回溯：从右下角往回走，看每一件物品有没有被选中
  s.answer = s.dp[ITEMS.length][cap];
  s.chosen = [];
  let c = cap;
  for (let i = ITEMS.length; i >= 1; i--) {
    if (s.dp[i][c] !== s.dp[i - 1][c]) {
      s.chosen.unshift(i);
      c -= ITEMS[i - 1].w;
    }
  }
  s.row = -1;
  s.col = -1;
  s.deps = [];
  s.line = -1;
  yield {
    msg: `回溯：从右下角 dp[${ITEMS.length}][${cap}] = ${s.answer} 往回看，某一行与上一行不同就说明那件物品被选中了 → 选中物品 ${s.chosen.join("、")}`,
    final: true
  };
}

// ---------------------------------------------------------------- 状态与步进

const state = {
  cap: 10,
  dp: [],
  row: 0,
  col: -1,
  deps: [],
  filled: 0,
  total: 0,
  answer: 0,
  chosen: [],
  gen: null,
  done: false,
  line: -1,
  log: []
};

let activeUi = null;

function start() {
  const s = state;
  s.dp = Array.from({ length: ITEMS.length + 1 }, () => new Array(s.cap + 1).fill(null));
  s.row = 0;
  s.col = -1;
  s.deps = [];
  s.filled = 0;
  s.total = (ITEMS.length + 1) * (s.cap + 1);
  s.answer = 0;
  s.chosen = [];
  s.done = false;
  s.line = -1;
  s.log = [`物品：${ITEMS.map((it, k) => `${k + 1}（重 ${it.w}，值 ${it.v}）`).join("，")}；背包容量 ${s.cap}`];
  s.gen = fillSteps(s);
}

function restart() {
  start();
  if (activeUi) activeUi.rerender();
}

function step() {
  const s = state;
  if (s.done) return;
  s.deps = []; // 清掉上一步的依赖高亮；生成器会设置这一步的
  const next = s.gen.next();
  if (next.done) {
    s.done = true;
    return;
  }
  s.log.push(next.value.msg);
  if (next.value.final) {
    s.done = true;
    s.deps = [];
  }
}

const MACHINE = {
  reset: restart,
  step: () => {
    step();
    activeUi.rerender();
  },
  isDone: () => state.done
};

function rowHead(r) {
  if (r === 0) return "0 件（都不选）";
  const { w, v } = ITEMS[r - 1];
  return `物品 ${r}（重 ${w}, 值 ${v}）`;
}

function explainText(s) {
  if (s.done) {
    return `<b>最大价值 = ${s.answer}</b>。选中的是物品 ${s.chosen.join("、")}。整张表 ${(ITEMS.length + 1) * (s.cap + 1)} 个格子，每个只做 O(1) 次比较，所以总时间是 O(物品数 × 容量)，空间也是——这就是动态规划用空间换时间。`;
  }
  return `${esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">黄色格子是当前格的依赖：都在上一行、且不在它右边，所以按“逐行、从左到右”的顺序填表，依赖一定已经算好。</span>`;
}

start();
