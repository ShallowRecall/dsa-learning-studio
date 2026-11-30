// 实验室 10：二叉树遍历
// 前序 / 中序 / 后序用显式栈、层序用队列，一步一步看：谁在栈（队列）里、谁刚被访问、输出序列怎样生长。
DsaLabs.register("tree", {
  lesson: "10",
  title: "二叉树遍历：前序、中序、后序、层序",
  shortTitle: "二叉树遍历",
  sketch: { src: "assets/dsa-learning-illustrations/10-tree-traversal.png", caption: "小黑手绘：绕着树走一圈，访问根的时机决定遍历顺序" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const algo = ALGOS[s.mode];
    const isLevel = s.mode === "level";

    // 节点状态：已输出（绿）> 刚访问（蓝）> 在栈 / 队列里（黄）
    const nodeCls = (id) => (s.outputIds.includes(id) ? "is-done" : id === s.active ? "is-active" : s.holding.includes(id) ? "is-frontier" : "");
    const edgeCls = (from, to) => (s.edge === `${from}-${to}` ? "is-active" : s.outputIds.includes(to) ? "is-done" : "");

    let inner = "";
    for (const n of NODES) {
      if (!n) continue; // 数组里的 null 位置是空洞
      if (n.left >= 0) inner += ui.edge(n.x, n.y, NODES[n.left].x, NODES[n.left].y, { cls: edgeCls(n.id, n.left) });
      if (n.right >= 0) inner += ui.edge(n.x, n.y, NODES[n.right].x, NODES[n.right].y, { cls: edgeCls(n.id, n.right) });
    }
    for (const n of NODES) {
      if (n) inner += ui.node(n.x, n.y, String(n.val), nodeCls(n.id), 22);
    }

    const holderCells = s.holding.length
      ? ui.cells(s.holding.map((id) => NODES[id].val), {
          compact: true,
          idx: false,
          marks: isLevel ? { front: 0 } : { top: 0 },
          cls: (v) => ""
        })
      : '<div class="muted" style="margin:8px 0">（空）</div>';
    const levelText = s.levels.map((lv) => lv.join(",")).join(";");

    container.innerHTML = ui.card(
      `${algo.name}：${isLevel ? "队列" : "显式栈"}里现在有什么？`,
      algo.desc,
      ui.fields(
        ui.select(
          "tr-mode",
          [
            { value: "preorder", label: "前序（根 → 左 → 右）" },
            { value: "inorder", label: "中序（左 → 根 → 右）" },
            { value: "postorder", label: "后序（左 → 右 → 根）" },
            { value: "level", label: "层序（BFS）" }
          ],
          s.mode,
          "遍历方式"
        )
      ) +
        ui.stepperBar(s.done) +
        ui.stats([
          { label: "已访问", value: s.output.length + " / " + NODES.length },
          { label: isLevel ? "队列长度" : "栈的长度", value: s.holding.length },
          { label: "步数", value: s.steps }
        ]) +
        // 树整宽放在最上面（阅读区只有 800px，树和伪代码并排会把树缩到一半，节点编号看不清）；伪代码与栈 / 队列、日志并排
        ui.panel("二叉树（绿 = 已输出，蓝 = 刚访问，黄 = 在栈 / 队列里）", ui.svg(W, H, inner, "tr-svg")) +
        ui.split(
          ui.panel("伪代码", ui.code(algo.code, s.line)),
          ui.panel(isLevel ? "队列（左端是队首，先出队）" : "栈（左端是栈顶，先出栈）", holderCells) + ui.panel("每一步在做什么", ui.log(s.log, 6)),
          "1.25fr"
        ) +
        ui.panel("输出序列", s.output.length ? `<div class="tr-output">${s.output.join(" → ")}</div>` : '<div class="muted">（还没有节点被访问）</div>') +
        ui.explain(explainText(s), s.done ? "success" : "") +
        `<div class="tr-result" data-order="${s.output.join(",")}" data-levels="${levelText}" data-done="${s.done}"></div>`
    );

    ui.on(container, "tr-mode", "change", (el) => {
      s.mode = el.value;
      restart();
    });
    ui.bindStepper(container, MACHINE);
  }
});

const esc = (text) => DsaLabs.ui.esc(text);

// ---------------------------------------------------------------- 树与布局（层序数组；null 表示空位）

// 层序数组：null 是空位（父节点没有这个孩子）。按 BFS 顺序每两个一组依次分配给队首节点的左、右孩子
const TREE = [8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13, null];
const W = 640;
const H = 330;
const NODES = [];

(function build() {
  let cursor = 1; // 下一个等待分配的孩子在 TREE 里的位置
  const waiting = []; // 还没分到孩子的节点，按 BFS 顺序
  const make = (index, depth) => ({ id: index, val: TREE[index], depth, left: -1, right: -1, x: 0, y: 0 });
  NODES[0] = make(0, 0);
  waiting.push(NODES[0]);
  while (waiting.length > 0 && cursor < TREE.length) {
    const parent = waiting.shift();
    for (const side of ["left", "right"]) {
      if (cursor >= TREE.length) break;
      const index = cursor++;
      if (TREE[index] === null) continue; // 空位：这个孩子不存在
      const child = make(index, parent.depth + 1);
      parent[side] = index;
      NODES[index] = child;
      waiting.push(child);
    }
  }
  // x 由“中序排名”决定（保证左 < 根 < 右），y 由深度决定
  const inorder = [];
  (function walk(id) {
    if (id < 0) return;
    walk(NODES[id].left);
    inorder.push(id);
    walk(NODES[id].right);
  })(0);
  inorder.forEach((id, rank) => {
    NODES[id].x = Math.round(((rank + 0.5) * W) / inorder.length);
    NODES[id].y = 46 + NODES[id].depth * 84;
  });
})();

const val = (id) => String(NODES[id].val);

// ---------------------------------------------------------------- 四种遍历（生成器；每 yield 一步）

function* preorder(s) {
  const stack = [0];
  s.holding = stack.slice();
  s.line = LINES.pre.init;
  yield { msg: "把根节点 8 入栈" };
  while (stack.length > 0) {
    const id = stack.pop();
    s.holding = stack.slice();
    s.active = id;
    s.output.push(NODES[id].val);
    s.outputIds.push(id);
    s.line = LINES.pre.visit;
    yield { msg: `栈顶节点 ${val(id)} 出栈并访问：先访问根` };
    // 先压右孩子、再压左孩子：左孩子后进先出，先被访问
    for (const child of [NODES[id].right, NODES[id].left]) {
      if (child < 0) continue;
      stack.push(child);
      s.holding = stack.slice();
      s.edge = `${id}-${child}`;
      s.line = LINES.pre.push;
      yield { msg: `把${child === NODES[id].left ? "左" : "右"}孩子 ${val(child)} 入栈（右孩子先压、左孩子后压，保证左边先出栈）` };
    }
  }
  s.line = -1;
  yield { msg: "栈空：遍历结束", final: true };
}

function* inorder(s) {
  let cur = 0;
  const stack = [];
  s.line = LINES.in.init;
  while (cur >= 0 || stack.length > 0) {
    // 一路向左，沿途全部入栈
    while (cur >= 0) {
      stack.push(cur);
      s.holding = stack.slice();
      s.edge = stack.length > 1 ? `${stack[stack.length - 2]}-${cur}` : "";
      s.active = cur;
      s.line = LINES.in.left;
      yield { msg: `沿左链走：节点 ${val(cur)} 入栈，继续看它的左孩子` };
      cur = NODES[cur].left;
    }
    cur = stack.pop();
    s.holding = stack.slice();
    s.active = cur;
    s.output.push(NODES[cur].val);
    s.outputIds.push(cur);
    s.line = LINES.in.visit;
    yield { msg: `左边走到头：栈顶 ${val(cur)} 出栈并访问（左边都访问过了，轮到根）` };
    cur = NODES[cur].right;
    if (cur >= 0) {
      s.edge = `${s.active}-${cur}`;
      s.line = LINES.in.right;
      yield { msg: `转向 ${val(s.active)} 的右孩子 ${val(cur)}，对它重复同样的过程` };
    }
  }
  s.line = -1;
  yield { msg: "栈空且没有右孩子可转：遍历结束", final: true };
}

function* postorder(s) {
  // 每个节点入栈两次：第一次“安排孩子”，第二次“访问”
  const stack = [[0, false]];
  s.holding = stack.map((x) => x[0]);
  s.line = LINES.post.init;
  yield { msg: "把根节点 8 入栈（标记为“还没处理过孩子”）" };
  while (stack.length > 0) {
    const [id, done] = stack.pop();
    s.holding = stack.map((x) => x[0]);
    s.active = id;
    if (done) {
      s.output.push(NODES[id].val);
      s.outputIds.push(id);
      s.line = LINES.post.visit;
      yield { msg: `节点 ${val(id)} 第二次出栈：它的孩子都已经访问完，现在访问它` };
      continue;
    }
    stack.push([id, true]);
    s.holding = stack.map((x) => x[0]);
    s.line = LINES.post.self;
    yield { msg: `节点 ${val(id)} 第一次出栈：把它自己（标记为“可访问”）压回栈` };
    for (const child of [NODES[id].right, NODES[id].left]) {
      if (child < 0) continue;
      stack.push([child, false]);
      s.holding = stack.map((x) => x[0]);
      s.edge = `${id}-${child}`;
      s.line = LINES.post.push;
      yield { msg: `把${child === NODES[id].left ? "左" : "右"}孩子 ${val(child)} 入栈（右先左后）` };
    }
  }
  s.line = -1;
  yield { msg: "栈空：遍历结束", final: true };
}

function* level(s) {
  const queue = [0];
  s.levels = [];
  s.line = LINES.level.init;
  s.holding = queue.slice();
  yield { msg: "把根节点 8 入队" };
  let levelSize = 1;
  let current = [];
  while (queue.length > 0) {
    const id = queue.shift();
    s.holding = queue.slice();
    s.active = id;
    s.output.push(NODES[id].val);
    s.outputIds.push(id);
    current.push(NODES[id].val);
    s.line = LINES.level.visit;
    yield { msg: `队首节点 ${val(id)} 出队并访问` };
    for (const child of [NODES[id].left, NODES[id].right]) {
      if (child < 0) continue;
      queue.push(child);
      s.holding = queue.slice();
      s.edge = `${id}-${child}`;
      s.line = LINES.level.offer;
      yield { msg: `把${child === NODES[id].left ? "左" : "右"}孩子 ${val(child)} 入队（排在后面）` };
    }
    if (current.length === levelSize) {
      s.levels.push(current);
      current = [];
      levelSize = queue.length;
      if (queue.length) {
        s.line = LINES.level.next;
        yield { msg: `这一层访问完：第 ${s.levels.length} 层是 ${s.levels[s.levels.length - 1].join("、")}；下一层有 ${queue.length} 个节点` };
      }
    }
  }
  s.line = -1;
  yield { msg: "队列空：遍历结束", final: true };
}

// ---------------------------------------------------------------- 伪代码

const PRE = ["stack = [root]", "while stack 非空:", "    node = stack.pop()   # 出栈即访问", "    访问 node", "    if node.right: stack.push(node.right)", "    if node.left:  stack.push(node.left)"];
const IN = ["node = root, stack = []", "while node 非空 或 stack 非空:", "    while node 非空:", "        stack.push(node)   # 一路向左", "        node = node.left", "    node = stack.pop()", "    访问 node", "    node = node.right"];
const POST = ["stack = [(root, false)]", "while stack 非空:", "    (node, ready) = stack.pop()", "    if ready: 访问 node", "    else:", "        stack.push((node, true))", "        if node.right: stack.push((node.right, false))", "        if node.left:  stack.push((node.left, false))"];
const LEVEL = ["queue = [root]", "while queue 非空:", "    node = queue.poll()   # 出队即访问", "    访问 node", "    if node.left:  queue.offer(node.left)", "    if node.right: queue.offer(node.right)"];
const map = (code, m) => DsaLabs.ui.codeMap(code, m);
const LINES = {
  pre: map(PRE, { init: "stack = [root]", visit: "node = stack.pop()", push: "stack.push(node.right)" }),
  in: map(IN, { init: "node = root", left: "stack.push(node)", visit: "node = stack.pop()", right: "node = node.right" }),
  post: map(POST, { init: "stack = [(root", self: "stack.push((node, true))", visit: "if ready", push: "stack.push((node.right" }),
  level: map(LEVEL, { init: "queue = [root]", visit: "node = queue.poll()", offer: "queue.offer(node.left)", next: "while queue" })
};

const ALGOS = {
  preorder: { name: "前序遍历", code: PRE, desc: "用显式栈模拟递归：<b>出栈就访问</b>；因为栈是后进先出，要先压右孩子、再压左孩子，左边才会先被处理。输出顺序：根 → 左子树 → 右子树。" },
  inorder: { name: "中序遍历", code: IN, desc: "一路向左把节点入栈，走到头就弹出一个访问，再转向它的右孩子。输出顺序：左子树 → 根 → 右子树——对二叉搜索树来说就是<b>升序</b>。" },
  postorder: { name: "后序遍历", code: POST, desc: "每个节点入栈两次：第一次出栈时先安排孩子（自己稍后访问），第二次出栈时孩子都已访问完，才访问它。输出顺序：左子树 → 右子树 → 根。" },
  level: { name: "层序遍历", code: LEVEL, desc: "用<b>队列</b>：出队就访问，再把它的左右孩子入队。先来的先处理，所以是一层一层向外扩散的（这就是 BFS）。" }
};

// ---------------------------------------------------------------- 状态与步进

const state = {
  mode: "inorder",
  gen: null,
  done: false,
  active: -1,
  holding: [], // 栈 / 队列里的节点 id（左端是栈顶 / 队首）
  output: [],
  outputIds: [],
  levels: [],
  edge: "",
  steps: 0,
  line: -1,
  log: []
};

let activeUi = null;

function start() {
  const s = state;
  s.gen = ALGOS[s.mode].run(s);
  s.done = false;
  s.active = -1;
  s.holding = [];
  s.output = [];
  s.outputIds = [];
  s.levels = [];
  s.edge = "";
  s.steps = 0;
  s.line = -1;
  s.log = [`${ALGOS[s.mode].name}：从根节点 8 开始`];
}

function restart() {
  start();
  if (activeUi) activeUi.rerender();
}

function step() {
  const s = state;
  if (s.done) return;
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

// 给每个算法挂上生成器
ALGOS.preorder.run = preorder;
ALGOS.inorder.run = inorder;
ALGOS.postorder.run = postorder;
ALGOS.level.run = level;

function explainText(s) {
  if (s.done) {
    const extra = s.mode === "inorder" ? "注意结果是升序的——中序遍历二叉搜索树会得到有序序列。" : s.mode === "level" ? "每一层就是队列里连续的一段。" : "三种深度优先遍历只是“访问根”的时机不同。";
    return `<b>完成。</b>输出：${s.output.join(" → ")}。${extra} 每个节点进出栈（队列）各一次，O(n) 时间；栈的深度最多等于树高。`;
  }
  return `${esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">${s.mode === "level" ? "队列保证“先入先出”，所以同一层的节点总是连续处理。" : "栈保证“后进先出”：最后压入的最先处理。"}</span>`;
}

start();
