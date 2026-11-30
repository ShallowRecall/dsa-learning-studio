// 实验室 13：图的 BFS / DFS 与拓扑排序
// 在同一张无向图上单步推演 BFS（队列，一圈一圈向外扩散）和 DFS（显式栈，一条路走到底再回头）；
// 再换到一张“先修课”有向图，看 Kahn 拓扑排序怎样一轮轮摘掉入度为 0 的顶点。
DsaLabs.register("graph", {
  lesson: "13",
  title: "图：BFS、DFS 与拓扑排序",
  shortTitle: "图的 BFS / DFS 与拓扑排序",
  sketch: { src: "assets/dsa-learning-illustrations/13-graph-bfs-dfs.png", caption: "小黑手绘：队列一圈圈向外扩散，栈一头扎到底再回头" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const mode = MODES[s.mode];
    const g = mode.graph;
    const isTopo = s.mode === "topo";
    // 节点状态优先级：正在扩展（蓝）> 已访问 / 已排出（绿）> 在队列 / 栈 / 候选堆里（黄）
    const nodeCls = (v) => {
      if (s.active === v) return "is-active";
      if (s.order.includes(v)) return "is-done";
      return s.holding.includes(v) ? "is-frontier" : "";
    };
    // 边：这一步走过的边（蓝）> 生成树的边（绿）> 拓扑排序里已摘掉顶点的出边（变淡）
    const edgeCls = (a, b) => {
      if (s.edge === `${a}-${b}` || s.edge === `${b}-${a}`) return "is-active";
      if (s.tree.includes(`${a}-${b}`) || s.tree.includes(`${b}-${a}`)) return "is-done";
      return g.directed && s.order.includes(a) ? "is-dim" : "";
    };
    let inner = ""; // 每条边包一层 <g data-edge="u-v">：测试可以从 HTML 里认出是哪条边
    for (const [a, b] of g.edges) {
      const opts = { cls: edgeCls(a, b), r1: R, r2: R };
      const [p, q] = [g.pos[a], g.pos[b]]; // 坐标写成 [x, y]
      inner += `<g data-edge="${a}-${b}">${g.directed ? ui.arrow(p[0], p[1], q[0], q[1], opts) : ui.edge(p[0], p[1], q[0], q[1], opts)}</g>`;
    }
    for (let v = 0; v < g.n; v++) {
      const [x, y] = g.pos[v];
      inner += ui.node(x, y, String(v), nodeCls(v), R);
      if (isTopo && s.indeg[v] >= 0) inner += `<text class="dsa-edge-label" x="${x}" y="${y + 36}" style="fill:var(--lesson-faint);font-size:13px">入度 ${s.indeg[v]}</text>`;
    }
    const holderCells = s.holding.length ? ui.cells(s.holding, { compact: true, idx: false, marks: { [mode.mark]: 0 } }) : '<div class="muted" style="margin:8px 0">（空）</div>';
    // 拓扑排序与起点无关：下拉框保留但禁用，免得改了没反应
    const startSelect = ui.select("ga-start", STARTS, String(s.start), "起点").replace("<select ", isTopo ? "<select disabled " : "<select ");
    container.innerHTML =
      `<style>.ga-svg .dsa-arrow.is-dim { opacity: 0.35; }</style>` +
      ui.card(
        `${mode.name}：${mode.question}`,
        mode.desc,
        ui.fields(ui.select("ga-mode", MODE_OPTIONS, s.mode, "算法") + startSelect) +
          ui.stepperBar(s.done) +
          ui.stats([{ label: isTopo ? "已排出" : "已访问", value: `${s.order.length} / ${g.n}` }, { label: mode.holder, value: s.holding.length }, { label: "步数", value: s.steps }]) +
          // 图整宽放在最上面（阅读区只有 800px，图和伪代码并排会把图挤到看不清顶点编号）；伪代码与队列 / 栈并排，日志整宽
          ui.panel(mode.legend, ui.svg(g.w, g.h, inner, "ga-svg")) +
          ui.split(
            ui.panel("伪代码", ui.code(mode.code, s.line)),
            ui.panel(mode.holderTitle, holderCells),
            "1.7fr"
          ) +
          ui.panel("每一步在做什么", ui.log(s.log, 6)) +
          ui.panel(isTopo ? "拓扑序" : "访问序列", outputHtml(s)) +
          ui.explain(explainText(s), s.done ? "success" : "") +
          `<div class="ga-result" data-order="${s.order.join(",")}" data-layers="${s.layers.map((lv) => lv.join(",")).join(";")}" data-holding="${s.holding.join(",")}" data-dist="${s.dist.join(",")}" data-indeg="${s.indeg.join(",")}" data-mode="${s.mode}" data-start="${s.start}" data-done="${s.done}"></div>`
      );

    // 换算法、换起点都从头开始：重置状态并重绘
    ui.on(container, "ga-mode", "change", (el) => { s.mode = el.value; restart(); });
    ui.on(container, "ga-start", "change", (el) => { s.start = Number(el.value); restart(); });
    ui.bindStepper(container, MACHINE);
  }
});

/** 访问序列 / 拓扑序一行；BFS 下面再列出每一层 */
function outputHtml(s) {
  const head = s.order.length ? `<div style="font-family:var(--font-mono);font-weight:700">${s.order.join(" → ")}</div>` : '<div class="muted">（还没有顶点被访问）</div>';
  return head + (s.layers.length ? `<div class="muted">${s.layers.map((lv, i) => `第 ${i} 层：${lv.join("、")}`).join("　｜　")}</div>` : "");
}

// ---------------------------------------------------------------- 两张图（坐标写死）与邻接表
// 无向图：0 在最上，1、2 第二层，3、4、5、6 第三层，7 在最下
const UNDIRECTED = { n: 8, directed: false, w: 640, h: 460, edges: [[0, 1], [0, 2], [1, 3], [1, 4], [2, 5], [2, 6], [3, 7], [4, 7], [5, 7]], pos: [[320, 46], [170, 150], [470, 150], [90, 280], [250, 280], [390, 280], [550, 280], [320, 420]] };
// 有向图（课程先修）：a → b 表示先修 a 才能修 b；0 在最上，7、8 在最下
const DAG = { n: 9, directed: true, w: 640, h: 540, edges: [[0, 1], [0, 2], [1, 3], [2, 3], [3, 4], [3, 5], [4, 6], [5, 6], [6, 7], [6, 8]], pos: [[320, 46], [180, 136], [460, 136], [320, 226], [180, 316], [460, 316], [320, 406], [180, 496], [460, 496]] };

/** 邻接表：每个顶点的邻居按编号升序（遍历顺序取决于它，所以必须先约定） */
function buildAdj(g) {
  const adj = Array.from({ length: g.n }, () => []);
  for (const [a, b] of g.edges) {
    adj[a].push(b);
    if (!g.directed) adj[b].push(a);
  }
  return adj.map((list) => list.sort((x, y) => x - y));
}
const R = 23, ADJ = { undirected: buildAdj(UNDIRECTED), dag: buildAdj(DAG) }; // R：顶点圆的半径，边用同样的 r1 / r2 从圆周开始画

// ---------------------------------------------------------------- 伪代码
const BFS_CODE = ["visited[start] = true; dist[start] = 0", "queue.offer(start)", "while queue 非空:", "    for 这一层的 queue.size() 个顶点:", "        u = queue.poll()          # 出队即访问", "        for v in adj[u]:          # 邻居按编号升序", "            if not visited[v]:    # 入队时就标记", "                visited[v] = true", "                dist[v] = dist[u] + 1", "                queue.offer(v)"];
const DFS_CODE = ["stack.push(start)", "while stack 非空:", "    u = stack.pop()", "    if visited[u]: continue   # 第二次出栈，直接跳过", "    visited[u] = true; 访问 u", "    for v in adj[u] 倒序:     # 编号小的最后压、最先出栈", "        if not visited[v]: stack.push(v)"];
const TOPO_CODE = ["indegree[v] = 指向 v 的边数", "for v in 0 .. n-1:", "    if indegree[v] == 0: ready.offer(v)   # ready 是小顶堆", "while ready 非空:", "    u = ready.poll()       # 候选里编号最小的先出", "    order.add(u)           # 摘掉 u：它没有前置依赖", "    for v in adj[u]:", "        if --indegree[v] == 0:   # 最后一个前置做完了", "            ready.offer(v)", "# 排出的顶点少于 n 个，说明图里有环"];
const codeMap = DsaLabs.ui.codeMap; // 按子串定位伪代码的行号，不用手数
const L = {
  bfs: codeMap(BFS_CODE, { init: "queue.offer(start)", poll: "u = queue.poll()", offer: "queue.offer(v)", layer: "for 这一层" }),
  dfs: codeMap(DFS_CODE, { init: "stack.push(start)", pop: "u = stack.pop()", skip: "if visited[u]", visit: "visited[u] = true", push: "stack.push(v)" }),
  topo: codeMap(TOPO_CODE, { count: "indegree[v] =", init: "if indegree[v] == 0", poll: "u = ready.poll()", add: "order.add(u)", dec: "for v in adj[u]", offer: "--indegree[v] == 0" })
};

// ------------------------------------------------ 三种算法（生成器：每 yield 一步，先把 state 更新成“这一步做完之后”的样子）
// step() 每次都会先清掉上一步的高亮，所以不高亮的步骤什么都不用设。
/** 遍历的最后一步：清掉伪代码高亮，带 final: true（只有整个遍历的最后一步才能带它） */
function ending(s, msg) {
  s.line = -1;
  return { msg, final: true };
}

/** BFS：入队时就标记；队列里始终只有“下一层”的顶点 */
function* bfs(s) {
  const seen = new Array(UNDIRECTED.n).fill(false);
  const queue = [s.start];
  seen[s.start] = true;
  s.dist[s.start] = 0;
  s.holding = queue.slice();
  s.line = L.bfs.init;
  yield { msg: `起点 ${s.start} 入队，并在入队时就标记为已访问：它是第 0 层` };
  while (queue.length > 0) {
    const layerNo = s.dist[queue[0]];
    let size = queue.length; // 此刻队列里正好是第 layerNo 层的全部顶点
    const layer = [];
    while (size-- > 0) {
      const u = queue.shift();
      layer.push(u);
      s.holding = queue.slice();
      s.active = u;
      s.order.push(u);
      s.line = L.bfs.poll;
      yield { msg: `队首 ${u} 出队并访问：它在第 ${layerNo} 层${layerNo === 0 ? "（起点自己）" : `，离起点 ${layerNo} 条边`}` };
      for (const v of ADJ.undirected[u]) {
        if (seen[v]) continue; // 已访问过（在队列里或已出队）：之后再到达只会更远
        seen[v] = true;
        s.dist[v] = layerNo + 1;
        queue.push(v);
        s.holding = queue.slice();
        s.active = u; // 扩展 u 的每一步都让 u 保持高亮
        s.tree.push(`${u}-${v}`);
        s.edge = `${u}-${v}`;
        s.line = L.bfs.offer;
        yield { msg: `${u} 的邻居 ${v} 还没访问过 → 标记并入队（第 ${layerNo + 1} 层）` };
      }
    }
    s.layers.push(layer);
    s.line = L.bfs.layer;
    yield { msg: `这一层出队完毕：第 ${layerNo} 层是 ${layer.join("、")}；${queue.length ? `队列里是第 ${layerNo + 1} 层的 ${queue.length} 个顶点` : "队列已空，没有更远的顶点了"}` };
  }
  yield ending(s, "队列空：遍历结束");
}

/** DFS：显式栈；出栈时才访问，邻居倒序压栈，访问顺序与递归版完全一致 */
function* dfs(s) {
  const seen = new Array(UNDIRECTED.n).fill(false);
  const pushedBy = new Array(UNDIRECTED.n).fill(-1); // 上一次把 v 压栈的是谁：出栈访问时就是沿着这条边走到它的
  const stack = [s.start];
  s.holding = stack.slice().reverse(); // 栈顶画在最左
  s.line = L.dfs.init;
  yield { msg: `起点 ${s.start} 入栈` };
  while (stack.length > 0) {
    const u = stack.pop();
    s.holding = stack.slice().reverse();
    if (seen[u]) {
      s.line = L.dfs.skip;
      yield { msg: `栈顶 ${u} 已经访问过了（之前被压了两次栈）→ 直接跳过` };
      continue;
    }
    seen[u] = true;
    s.active = u;
    s.order.push(u);
    const from = pushedBy[u];
    s.edge = from >= 0 ? `${from}-${u}` : "";
    if (from >= 0) s.tree.push(s.edge);
    s.line = L.dfs.visit;
    yield { msg: `栈顶 ${u} 出栈并访问${from >= 0 ? `：沿着边 ${from}—${u} 走到它` : "（起点）"}` };
    for (let i = ADJ.undirected[u].length - 1; i >= 0; i--) {
      const v = ADJ.undirected[u][i];
      if (seen[v]) continue;
      stack.push(v);
      pushedBy[v] = u;
      s.holding = stack.slice().reverse();
      s.active = u;
      s.edge = `${u}-${v}`;
      s.line = L.dfs.push;
      yield { msg: `${u} 的邻居 ${v} 还没访问过 → 入栈（倒序压栈：编号大的先压，编号小的最后压、最先出栈）` };
    }
  }
  yield ending(s, "栈空：遍历结束");
}

/** Kahn 拓扑排序：不断摘掉入度为 0 的顶点；候选用有序列表（作用等同小顶堆），编号小的先出 */
function* topo(s) {
  const n = DAG.n;
  const indeg = new Array(n).fill(0);
  for (const [, to] of DAG.edges) indeg[to]++;
  s.indeg = indeg.slice();
  s.line = L.topo.count;
  yield { msg: `统计每个顶点的入度：[${indeg.join(", ")}]（入度 = 指向它的边数，也就是它还有几个前置）` };
  const ready = [];
  for (let v = 0; v < n; v++) if (indeg[v] === 0) ready.push(v);
  s.holding = ready.slice();
  s.line = L.topo.init;
  yield { msg: `入度为 0 的顶点 ${ready.join("、")} 进入候选堆：它没有前置依赖，可以先做` };
  while (ready.length > 0) {
    const u = ready.shift();
    s.holding = ready.slice();
    s.active = u;
    s.order.push(u);
    s.line = [L.topo.poll, L.topo.add];
    yield { msg: `取出入度为 0 的顶点 ${u}${ready.length ? `（候选 ${ready.join("、")} 里编号最小）` : ""}，加入拓扑序（第 ${s.order.length} 个）` };
    for (const v of ADJ.dag[u]) {
      const before = indeg[v]; // 更新前的值先存下来，日志里要写
      indeg[v]--;
      s.indeg = indeg.slice();
      s.active = u;
      s.edge = `${u}-${v}`;
      if (indeg[v] > 0) {
        s.line = L.topo.dec;
        yield { msg: `${u} → ${v}：入度 ${before} − 1 = ${indeg[v]}，${v} 还要等另外 ${indeg[v]} 个前置` };
        continue;
      }
      let at = ready.length; // 插到合适的位置，候选始终保持编号升序
      while (at > 0 && ready[at - 1] > v) at--;
      ready.splice(at, 0, v);
      s.holding = ready.slice();
      s.line = [L.topo.dec, L.topo.offer];
      yield { msg: `${u} → ${v}：入度 ${before} − 1 = 0，${v} 的前置全部做完 → 进入候选堆` };
    }
  }
  yield ending(s, `候选堆空：${s.order.length} 个顶点全部排出，得到拓扑序`);
}

// ---------------------------------------------------------------- 每种算法的界面文案
const MODES = {
  bfs: {
    name: "广度优先搜索（BFS）", question: "队列里现在有什么？", graph: UNDIRECTED, code: BFS_CODE, run: bfs, holder: "队列长度",
    holderTitle: "队列（左端是队首，先出队）", mark: "front", legend: "无向图（蓝 = 正在扩展，黄 = 在队列里，绿 = 已访问；绿边 = 生成树）",
    intro: (s) => `从顶点 ${s.start} 出发做 BFS：邻居按编号升序入队`,
    desc: "每次取出队首，把它所有<b>没访问过的邻居</b>放到队尾。先进先出保证离起点近的顶点先处理，所以队列里始终只有“下一层”的顶点——第一次到达某个顶点时走的边数就是最短的。",
    hint: "入队时就标记 visited：等到出队才标记的话，同一个顶点会被几个前驱重复入队。",
    summary: (s) => `<b>完成。</b>BFS 序列：${s.order.join(" → ")}，共 ${s.layers.length} 层（${s.layers.map((lv, i) => `第 ${i} 层 ${lv.join("、")}`).join("；")}）。每个顶点入队、出队各一次，O(V + E)；第一次到达时的层数就是最短边数。`
  },
  dfs: {
    name: "深度优先搜索（DFS）", question: "栈会一路压到多深？", graph: UNDIRECTED, code: DFS_CODE, run: dfs, holder: "栈的长度",
    holderTitle: "栈（左端是栈顶，先出栈）", mark: "top", legend: "无向图（蓝 = 正在扩展，黄 = 在栈里，绿 = 已访问；绿边 = 生成树）",
    intro: (s) => `从顶点 ${s.start} 出发做 DFS：显式栈，邻居倒序压栈`,
    desc: "每次弹出栈顶来访问，再把它的邻居压栈。后进先出意味着<b>最后压入的邻居最先处理</b>，于是沿着一条路一直走到底，走不通才回头换一条。",
    hint: "邻居倒序压栈，编号最小的才最先出栈——访问顺序因此与递归 DFS 完全一致。同一个顶点可能被压栈两次，第二次出栈直接跳过。",
    summary: (s) => `<b>完成。</b>DFS 序列：${s.order.join(" → ")}。一条路走到底再回头；访问顺序取决于邻居的顺序（这里按编号升序），换成降序就是另一个序列。时间 O(V + E)，空间 O(V)。`
  },
  topo: {
    name: "拓扑排序（Kahn 算法）", question: "现在轮到谁出列？", graph: DAG, code: TOPO_CODE, run: topo, holder: "候选个数",
    holderTitle: "候选堆（入度为 0 的顶点；左端是堆顶，编号最小）", mark: "min", legend: "有向图（课程先修；蓝 = 正在摘除，黄 = 入度为 0 在候选堆里，绿 = 已排出）",
    intro: () => "Kahn 拓扑排序：不断摘掉入度为 0 的顶点，候选里编号小的先出",
    desc: "只对<b>有向无环图</b>成立。入度为 0 的顶点没有前置依赖，先“摘掉”它；它指出的边一起删掉，邻居的入度减 1，减到 0 的又变成可摘的。候选里总是先取编号最小的，结果才可复现。",
    hint: "入度为 0 = 没有前置依赖。环上的顶点入度永远降不到 0，所以排出的顶点不足 n 个就说明图里有环。",
    summary: (s) => `<b>完成。</b>拓扑序：${s.order.join(" → ")}。${s.order.length} 个顶点全部排出，说明图里没有环。每个顶点出堆一次、每条边让入度减 1 一次：O((V + E) log V)。`
  }
};
const MODE_OPTIONS = [{ value: "bfs", label: "BFS（队列）" }, { value: "dfs", label: "DFS（栈）" }, { value: "topo", label: "拓扑排序（Kahn）" }];
const STARTS = Array.from({ length: UNDIRECTED.n }, (_, v) => ({ value: String(v), label: `顶点 ${v}` }));

// ---------------------------------------------------------------- 状态与步进
const state = {
  mode: "bfs", start: 0, gen: null, done: false,
  active: -1, // 正在扩展的顶点 u
  holding: [], // 队列 / 栈 / 候选堆里的顶点（左端是队首 / 栈顶 / 堆顶）
  order: [], // 访问序列 / 拓扑序
  layers: [], // BFS 的每一层
  tree: [], // 发现新顶点时走过的边 "u-v"（生成树）
  edge: "", // 这一步高亮的边 "u-v"
  dist: [], // BFS：每个顶点所在层（-1 = 还没到达）
  indeg: [], // 拓扑排序：每个顶点的剩余入度（-1 = 还没统计）
  steps: 0, line: -1, log: []
};
let activeUi = null;

function start() {
  const s = state;
  const mode = MODES[s.mode];
  s.gen = mode.run(s);
  Object.assign(s, { done: false, active: -1, holding: [], order: [], layers: [], tree: [], edge: "", steps: 0, line: -1 });
  s.dist = new Array(mode.graph.n).fill(-1);
  s.indeg = new Array(mode.graph.n).fill(-1);
  s.log = [mode.intro(s)];
}

function restart() {
  start();
  if (activeUi) activeUi.rerender();
}

function step() {
  const s = state;
  if (s.done) return;
  s.active = -1; // 清掉上一步的高亮；生成器会在 yield 之前设置这一步的
  s.edge = "";
  const next = s.gen.next();
  if (next.done) {
    s.done = true;
    return;
  }
  s.steps++;
  s.log.push(next.value.msg);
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
  if (s.done) return MODES[s.mode].summary(s);
  return `${DsaLabs.ui.esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">${MODES[s.mode].hint}</span>`;
}

start();
