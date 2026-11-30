// 实验室 14：Dijkstra 最短路径
// 小顶堆里放着 (距离, 顶点)：每次取出当前距离最小的顶点，它的最短距离就在这一刻“确定”；再用它松弛每条边，距离变小才更新并入堆。
DsaLabs.register("dijkstra", {
  lesson: "14",
  title: "Dijkstra：谁先被确定为最短",
  shortTitle: "Dijkstra 最短路径",
  sketch: { src: "assets/dsa-learning-illustrations/14-dijkstra.png", caption: "小黑手绘：离起点最近的先确定，再一圈圈往外松弛" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const show = (d) => (d === INF ? "∞" : d);
    // 节点状态优先级：这一步取出的顶点（蓝）> 已确定（绿）> 在堆里（黄）
    const nodeCls = (v) => {
      if (s.active === v) return "is-active";
      if (s.settled.includes(v)) return "is-done";
      return s.heap.some(([, x]) => x === v) ? "is-frontier" : "";
    };
    // 边：这一步松弛的边（蓝）；让某个顶点的距离变成当前值的那条边，也就是最短路径树上的边（绿）
    const edgeCls = (a, b) => {
      if (s.edge === `${a}-${b}` || s.edge === `${b}-${a}`) return "is-active";
      return s.via[b] === a || s.via[a] === b ? "is-path" : "";
    };
    let inner = ""; // 每条边包一层 <g data-edge="u-v">：测试可以从 HTML 里认出是哪条边
    for (const [a, b, w] of EDGES) {
      const opts = { cls: edgeCls(a, b), label: w, r1: R, r2: R };
      inner += `<g data-edge="${NAME[a]}-${NAME[b]}">${ui.edge(POS[a].x, POS[a].y, POS[b].x, POS[b].y, opts)}</g>`;
    }
    for (let v = 0; v < N; v++) {
      const p = POS[v];
      inner += ui.node(p.x, p.y, NAME[v], nodeCls(v), R);
      inner += `<text class="dsa-edge-label" x="${p.x}" y="${p.y + p.dy}" style="fill:var(--lesson-faint);font-size:13px">${show(s.dist[v])}</text>`;
    }
    // 距离格子的状态优先级：已确定 > 这一步松弛的邻居 > 还是 ∞ 的（变淡）> 估计值（黄）
    const distCells = ui.cells(s.dist.map(show), {
      compact: true,
      idx: (i) => NAME[i],
      marks: s.active >= 0 ? { u: s.active } : {},
      cls: (v, i) => {
        if (s.settled.includes(i)) return "is-done";
        if (s.focus === i) return "is-active";
        return v === "∞" ? "is-dim" : "is-compare";
      }
    });
    const heapItems = s.heap.slice().sort(less).map(([d, v]) => `(${d},${NAME[v]})`);
    const heapCells = heapItems.length ? ui.cells(heapItems, { compact: true, idx: false, marks: { top: 0 } }) : '<div class="muted" style="margin:8px 0">（空）</div>';

    container.innerHTML = ui.card(
      "Dijkstra：离起点最近的顶点最先被确定",
      "带权无向图（边上的数字是权重）。堆里存 <code>(距离, 顶点)</code>：每次取出<b>当前距离最小</b>的顶点——它的最短距离在这一刻就定了；再用它松弛每条边，<b>距离变小才更新</b>并把新条目入堆。",
      ui.fields(ui.select("dk-src", SOURCES, NAME[s.src], "起点")) +
        ui.stepperBar(s.done) +
        ui.stats([
          { label: "已确定", value: `${s.settled.length} / ${N}` },
          { label: "出堆次数", value: s.pops },
          { label: "入堆次数", value: s.pushes },
          { label: "步数", value: s.steps }
        ]) +
        // 图整宽放在最上面（阅读区只有 800px，图和伪代码并排会把图挤到 130px 宽）；距离与堆并排，伪代码、日志各占整宽
        ui.panel("带权无向图（绿 = 已确定，黄 = 在堆里，蓝 = 这一步取出的顶点；绿边 = 最短路径树）", ui.svg(W, H, inner, "dk-svg")) +
        ui.split(
          ui.panel("各顶点的当前距离（绿 = 已确定，黄 = 估计值，蓝 = 这一步松弛的顶点）", distCells),
          ui.panel("堆里的候选 (距离,顶点)（按出堆先后排列，左端是堆顶）", heapCells),
          "1fr"
        ) +
        ui.panel("伪代码", ui.code(CODE, s.line)) +
        ui.panel("每一步在做什么", ui.log(s.log, 6)) +
        ui.panel("从起点沿绿边走到每个顶点（还没确定的只是估计值，可能继续变小）", pathsHtml(s)) +
        ui.explain(explainText(s), s.done ? "success" : "") +
        `<div class="dk-result" data-dist="${s.dist.map(show).join(",")}" data-order="${s.settled.map((v) => NAME[v]).join(",")}" data-heap="${heapItems.join(",")}" data-pops="${s.pops}" data-pushes="${s.pushes}" data-src="${NAME[s.src]}" data-done="${s.done}"></div>`
    );

    // 换起点就从头开始：重置状态并重绘
    ui.on(container, "dk-src", "change", (el) => {
      s.src = NAME.indexOf(el.value);
      restart();
    });
    ui.bindStepper(container, MACHINE);
  }
});

// ---------------------------------------------------------------- 图（坐标写死）、小顶堆、伪代码
const NAME = "ABCDEF";
const N = NAME.length;
const INF = Infinity;
// A 在左，B 在上，C 在下，D 在中右，E 在右下，F 在右上；dy 是“当前距离”小字相对圆心的纵向偏移（B、F 的下方有边，小字放到上方）
const POS = [
  { x: 70, y: 177, dy: 36 },
  { x: 235, y: 62, dy: -32 },
  { x: 235, y: 292, dy: 36 },
  { x: 420, y: 122, dy: 36 },
  { x: 500, y: 292, dy: 36 },
  { x: 575, y: 62, dy: -32 }
];
const W = 640;
const H = 340;
const R = 22; // 顶点圆的半径（边用同样的 r1 / r2 从圆周开始画）
const EDGES = [
  [0, 1, 4],
  [0, 2, 2],
  [1, 2, 1],
  [1, 3, 5],
  [2, 3, 8],
  [2, 4, 10],
  [3, 4, 2],
  [3, 5, 6],
  [4, 5, 3]
];
// 邻接表：邻居按边表的顺序（恰好也是字母顺序）
const ADJ = Array.from({ length: N }, () => []);
for (const [a, b, w] of EDGES) {
  ADJ[a].push([b, w]);
  ADJ[b].push([a, w]);
}
const SOURCES = Array.from({ length: N }, (_, v) => ({ value: NAME[v], label: `顶点 ${NAME[v]}` }));

/** 小顶堆的比较：距离小的在前；距离相同则顶点编号小的在前（与 Java 版的 thenComparing 一致），结果才可复现 */
function less(a, b) {
  return a[0] - b[0] || a[1] - b[1];
}
function heapPush(h, item) {
  h.push(item);
  for (let i = h.length - 1; i > 0; ) {
    const p = (i - 1) >> 1; // 下标 i 的父节点
    if (less(h[p], h[i]) <= 0) break;
    [h[p], h[i]] = [h[i], h[p]];
    i = p;
  }
}
function heapPop(h) {
  const top = h[0];
  const last = h.pop(); // 只剩一个元素时它就是堆顶
  if (h.length === 0) return top;
  h[0] = last;
  for (let i = 0; ; ) {
    let m = i; // 在自己与两个孩子里选最小的
    for (let c = 2 * i + 1; c <= 2 * i + 2 && c < h.length; c++) if (less(h[c], h[m]) < 0) m = c;
    if (m === i) break;
    [h[i], h[m]] = [h[m], h[i]];
    i = m;
  }
  return top;
}

const CODE = [
  "dist[src] = 0; heap.offer((0, src))",
  "while heap 非空:",
  "    (d, u) = heap.poll()              # 取出当前距离最小的",
  "    if done[u]: continue              # 过期条目：跳过",
  "    done[u] = true                    # 这一刻 u 的最短距离就定了",
  "    for (v, w) in adj[u]:             # 依次松弛 u 的每条边",
  "        if not done[v] and d + w < dist[v]:",
  "            dist[v] = d + w           # 变小才更新",
  "            heap.offer((dist[v], v))"
];
const L = DsaLabs.ui.codeMap(CODE, {
  init: "heap.offer((0, src)",
  poll: "heap.poll()",
  stale: "if done[u]",
  settle: "done[u] = true",
  check: "if not done[v]",
  update: "dist[v] = d + w",
  push: "heap.offer((dist[v]"
});
const HINTS = {
  init: "堆里存的是 (距离, 顶点)：距离小的先出；距离相同时字母靠前的先出，结果才可复现。",
  settle: "为什么敢确定？其他候选路径都要先经过某个还没确定的顶点，而它们现在都不比它近，边权又不为负，以后不可能再找到更短的路。",
  stale: "同一个顶点可能入堆多次（距离每缩短一次就入堆一次）。出堆时发现它已经确定过，这条就是过期条目，直接跳过。",
  update: "松弛 = 用 u 的距离加上边权，试着让邻居的距离变小。变小了才更新，并把新条目入堆。",
  keep: "候选值不比原来小 → 不更新、不入堆。只有严格变小才更新，堆里才不会多出无意义的条目。"
};

// ---------------------------------------------------------------- 算法（生成器：每 yield 一步，先把 state 更新成“这一步做完之后”的样子）

/** 松弛一条边 u—v。它会被 yield* 很多次，自己的结束不是整个算法的结束，所以永远不带 final */
function* relax(s, u, d, v, w) {
  const cand = d + w;
  const old = s.dist[v]; // 更新前的值先存下来，日志里要写
  const show = (x) => (x === INF ? "∞" : x);
  s.active = u;
  s.focus = v;
  s.edge = `${u}-${v}`;
  if (cand >= old) {
    s.line = L.check;
    yield { hint: HINTS.keep, msg: `${NAME[u]} 到 ${NAME[v]}：min(${show(old)}, ${d} + ${w}) = ${show(old)} → 不更新（没有变得更小）` };
    return;
  }
  s.dist[v] = cand;
  s.via[v] = u;
  heapPush(s.heap, [cand, v]);
  s.pushes++;
  s.line = [L.check, L.update, L.push];
  yield { hint: HINTS.update, msg: `${NAME[u]} 到 ${NAME[v]}：min(${show(old)}, ${d} + ${w}) = ${cand} → 更新，把 (${cand}, ${NAME[v]}) 入堆` };
}

function* dijkstra(s) {
  const src = s.src;
  s.dist[src] = 0;
  heapPush(s.heap, [0, src]);
  s.pushes = 1;
  s.line = L.init;
  yield { hint: HINTS.init, msg: `起点 ${NAME[src]} 的距离记为 0，其余顶点都是 ∞；把 (0, ${NAME[src]}) 入堆` };
  while (s.heap.length > 0) {
    const [d, u] = heapPop(s.heap);
    s.pops++;
    s.active = u;
    s.focus = u;
    if (s.settled.includes(u)) {
      s.line = L.stale;
      yield { hint: HINTS.stale, msg: `取出堆顶 (${d}, ${NAME[u]})：${NAME[u]} 早已确定为 ${s.dist[u]}，这是一条过期条目 → 跳过` };
      continue;
    }
    s.settled.push(u);
    s.line = [L.poll, L.settle];
    yield { hint: HINTS.settle, msg: `取出堆顶 (${d}, ${NAME[u]})：堆里没有比 ${d} 更近的候选了，${NAME[u]} 的最短距离确定为 ${d}（第 ${s.settled.length} 个确定）` };
    for (const [v, w] of ADJ[u]) {
      if (s.settled.includes(v)) continue; // 已确定的顶点不可能再变短，不用松弛
      yield* relax(s, u, d, v, w);
    }
  }
  s.active = -1;
  s.focus = -1;
  s.edge = "";
  s.line = -1;
  yield { hint: "", msg: `堆空：${s.settled.length} 个顶点的最短距离全部确定`, final: true }; // 整个算法的最后一步才带 final
}

/** 从起点沿 via 走到 v 的路径 */
function pathTo(s, v) {
  const path = [];
  for (let x = v; x >= 0; x = s.via[x]) path.unshift(NAME[x]);
  return path.join("→");
}
function pathsHtml(s) {
  const items = [];
  for (let v = 0; v < N; v++) {
    if (s.via[v] < 0) continue;
    items.push(`<div style="font-family:var(--font-mono)">${pathTo(s, v)} <b>${s.dist[v]}</b>${s.settled.includes(v) ? "" : ' <span class="muted">（估计值）</span>'}</div>`);
  }
  return items.length ? items.join("") : '<div class="muted">（还没有任何顶点被到达）</div>';
}

// ---------------------------------------------------------------- 状态与步进
const state = {
  src: 0, // 起点（0 ~ 5 对应 A ~ F）
  gen: null, done: false,
  dist: [], // 各顶点的当前距离（INF = ∞）
  via: [], // via[v]：让 dist[v] 变成当前值的那个前驱（-1 = 还没有）
  settled: [], // 已确定的顶点，按确定的先后
  heap: [], // 小顶堆里的 [距离, 顶点]
  active: -1, // 这一步取出 / 正在松弛出边的顶点 u
  focus: -1, // 这一步松弛的邻居 v
  edge: "", // 这一步松弛的边 "u-v"
  pops: 0, pushes: 0, steps: 0,
  line: -1, hint: HINTS.init, log: []
};
let activeUi = null;

function start() {
  const s = state;
  s.gen = dijkstra(s);
  s.done = false;
  s.dist = new Array(N).fill(INF);
  s.dist[s.src] = 0;
  s.via = new Array(N).fill(-1);
  s.settled = [];
  s.heap = [];
  s.active = -1;
  s.focus = -1;
  s.edge = "";
  s.pops = 0;
  s.pushes = 0;
  s.steps = 0;
  s.line = -1;
  s.hint = HINTS.init;
  s.log = [`从 ${NAME[s.src]} 出发：dist[${NAME[s.src]}] = 0，其余顶点的距离都是 ∞`];
}

function restart() {
  start();
  if (activeUi) activeUi.rerender();
}

function step() {
  const s = state;
  if (s.done) return;
  s.active = -1; // 清掉上一步的高亮；生成器会在 yield 之前设置这一步的
  s.focus = -1;
  s.edge = "";
  const next = s.gen.next();
  if (next.done) {
    s.done = true;
    return;
  }
  s.steps++;
  s.log.push(next.value.msg);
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
    return `<b>完成。</b>从 ${NAME[s.src]} 出发到各顶点的最短距离：${s.dist.map((d, v) => `${NAME[v]} ${d}`).join("、")}；确定次序 ${s.settled.map((v) => NAME[v]).join(" → ")}。一共出堆 ${s.pops} 次、入堆 ${s.pushes} 次：每个顶点确定一次、每条边最多引起一次入堆，O((V + E) log V)。`;
  }
  return `${DsaLabs.ui.esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">${s.hint}</span>`;
}

start();
