// 实验室 11：二叉搜索树
// 插入、查找、删除：查找沿路径逐个比较节点；同一批键升序插入会退化成链表，按 4, 2, 6, 1, 3, 5, 7 插入高度只有 3。
DsaLabs.register("bst", {
  lesson: "11",
  title: "二叉搜索树：插入、删除与退化",
  shortTitle: "BST：插入、删除与退化",
  sketch: { src: "assets/dsa-learning-illustrations/11-bst-degenerate.png", caption: "小黑手绘：同样的 7 个数字，换个顺序插入，一棵是树、一棵成了链表" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const busy = s.op !== null && !s.opDone; // 查找进行中：改数据的按钮暂时不可用
    const searching = s.op !== null;
    const info = layout(s); // 每次重绘都按“中序排名定 x、深度定 y”重新计算
    const n = info.list.length;
    // 先画边，再画节点（节点压在边上面）
    let inner = "";
    for (const nd of info.list) {
      for (const child of [nd.left, nd.right]) {
        if (child) inner += ui.edge(nd.x, nd.y, child.x, child.y, { cls: edgeCls(s, nd, child) });
      }
    }
    const mark = info.mark; // 空指针：空树的根，或查找失败时停下的空位
    if (mark && mark.from) inner += ui.edge(mark.from.x, mark.from.y, mark.x, mark.y, { cls: "is-active", dashed: true, r2: 16 });
    for (const nd of info.list) inner += ui.node(nd.x, nd.y, String(nd.key), nodeCls(s, nd), 20);
    if (mark) inner += `${mark.empty ? `<text class="dsa-edge-label" x="${mark.x - 42}" y="${mark.y + 4}">root</text>` : ""}<g class="tb-null">${ui.node(mark.x, mark.y, "null", "", 16)}</g>`;

    container.innerHTML =
      `<style>
        .tb-null .dsa-node circle { stroke: var(--lesson-faint); stroke-width: 1.5; stroke-dasharray: 4 3; }
        .tb-null .dsa-node text { fill: var(--lesson-muted); font-size: 10px; }
        .tb-svg { max-height: 540px; } /* 很高的树等比缩小，说明框不至于被推得太远 */
      </style>` +
      ui.card(
        "BST：左子树的键 &lt; 根 &lt; 右子树的键，查找就是一路二选一",
        "每比较一次就排除一整棵子树，所以<b>查找的代价只取决于树高</b>：平衡时 O(log n)，退化成链表时 O(n)。节点的横坐标就是它的中序排名——中序遍历 BST 一定升序。",
        ui.fields(ui.textInput("tb-key", s.input, 6, "键")) +
          ui.controls([
            { id: "tb-insert", label: "插入", cls: "btn-primary", disabled: busy || n >= MAX_NODES, title: n >= MAX_NODES ? `最多 ${MAX_NODES} 个节点` : "" },
            { id: "tb-find", label: "查找", cls: "btn-info", disabled: busy },
            { id: "tb-delete", label: "删除", cls: "btn-warn", disabled: busy || n === 0 },
            { id: "tb-asc", label: "升序插入 1 ~ 7", disabled: busy },
            { id: "tb-bal", label: "插入 4, 2, 6, 1, 3, 5, 7", disabled: busy },
            { id: "tb-reset", label: "↺ 重置", cls: "btn-ghost", disabled: busy }
          ]) +
          (searching ? ui.stepperBar(s.opDone) : '<div class="muted" style="margin:10px 0">插入 / 删除立即生效；点「查找」后用「单步」看它怎样一路比较、走到目标或 null。</div>') +
          ui.stats([
            { label: "节点数", value: n }, { label: "树高", value: info.height },
            { label: "理想高度 ⌈log₂(n+1)⌉", value: n ? Math.ceil(Math.log2(n + 1)) : 0 },
            { label: searching && !s.opDone ? "本次已比较" : "上次查找比较", value: s.compares }
          ]) +
          ui.panel("二叉搜索树（蓝 = 正在比较，绿 = 已比较过 / 找到，虚线小圈 = 空指针 null）", ui.svg(W, info.H, inner, "tb-svg")) +
          ui.panel("中序遍历（一定是升序）", n ? info.keys.join(" → ") : '<span class="muted">（空树）</span>') +
          ui.split(ui.panel("伪代码：查找", ui.code(SEARCH_CODE, s.line)), ui.panel("每一步在做什么", ui.log(s.log, 8)), "350px") +
          ui.explain(explainText(s), s.error ? "danger" : searching && !s.opDone ? "" : s.tone) +
          `<div class="tb-result" data-inorder="${info.keys.join(",")}" data-height="${info.height}" data-size="${n}" data-found="${s.hit}" data-root="${s.root ? s.root.key : ""}" data-compare="${s.compares}" data-searching="${searching}" data-done="${s.opDone}"></div>`
      );

    ui.on(container, "tb-key", "change", (el) => {
      s.input = el.value.trim();
    });
    const withKey = (action) => () => {
      const key = parseKey(s.input);
      if (key === null) s.error = `键必须是 −999 ~ 9999 的整数，“${esc(s.input)}” 不合法。`;
      else {
        s.error = "";
        action(key);
      }
      ui.rerender();
    };
    ui.bind(container, {
      "tb-insert": withKey(insertKey),
      "tb-find": withKey(beginSearch),
      "tb-delete": withKey(deleteKey),
      "tb-asc": () => { rebuild([1, 2, 3, 4, 5, 6, 7], "每个新键都比前面所有键大，只能一路向右挂到链的最末端——查找 7 要比较 7 次，和遍历链表没有区别"); ui.rerender(); },
      "tb-bal": () => { rebuild([4, 2, 6, 1, 3, 5, 7], "同样的 7 个键，只是先放中间的 4：每次比较都能排除约一半节点"); ui.rerender(); },
      "tb-reset": () => { reset(); ui.rerender(); }
    });
    if (searching) ui.bindStepper(container, MACHINE);
  }
});

const esc = (text) => DsaLabs.ui.esc(text);
const W = 640;
const MAX_NODES = 15;
const INITIAL = [8, 3, 10, 1, 6, 14, 4, 7, 13]; // 依次插入后就是第 10 课的那棵二叉树（它本身就是一棵 BST）
const SEARCH_CODE = ["cur = root", "while cur != null:", "    if key == cur.key:", "        return true       # 找到", "    if key < cur.key:", "        cur = cur.left    # 往左走", "    else:", "        cur = cur.right   # 往右走", "return false              # 走到 null"];
const L = DsaLabs.ui.codeMap(SEARCH_CODE, { equal: "key == cur.key", found: "return true", less: "key < cur.key", goLeft: "cur = cur.left", goRight: "cur = cur.right", end: "return false" });
const parseKey = (text) => (/^-?\d{1,4}$/.test(text) && Number(text) >= -999 && Number(text) <= 9999 ? Number(text) : null);
const side = (left) => (left ? "左" : "右");

// ---------------------------------------------------------------- 状态

const state = {
  root: null,
  input: "5",
  op: null, opDone: false, gen: null, key: 0, // op 为 "search" 表示有一次查找；key 是正在查找的键
  path: [], cur: null, nullAt: null, hit: "", compares: 0, // 查找经过的节点、当前节点、失败时停下的空位 { node, left }、结果 "" | true | false
  newNode: null, promoted: null, // 刚插入的节点；删除后顶上来的节点（或被替换的那个）
  line: -1, log: [], message: "", tone: "", error: ""
};
let activeUi = null;

function clearQuery() {
  Object.assign(state, { op: null, opDone: false, gen: null, path: [], cur: null, nullAt: null, hit: "", compares: 0, line: -1, newNode: null, promoted: null });
}

function reset() {
  const s = state;
  clearQuery();
  s.root = null;
  INITIAL.forEach(attach);
  s.input = "5";
  s.log = [`依次插入 ${INITIAL.join(", ")} 得到这棵树：左子树的键都小于根，右子树的键都大于根`];
  s.message = "这棵树就是第 10 课的那棵二叉树——它其实是一棵 BST。点「查找」看 5 怎样一路比较、最后走到 null；再点「插入」，新节点就挂在那个空位上。";
  s.tone = "";
  s.error = "";
}

// ---------------------------------------------------------------- 插入与删除（立即生效）

/** 从根出发找 key：走到相等的节点或空指针为止；trail 记下一路的比较。node 为 null 表示走到了空指针。 */
function locate(key) {
  const trail = [];
  let node = state.root;
  let parent = null;
  let wentLeft = false;
  while (node && node.key !== key) {
    wentLeft = key < node.key; // 小 → 往左，大 → 往右
    trail.push(`${key} ${wentLeft ? "<" : ">"} ${node.key} → ${side(wentLeft)}`);
    parent = node;
    node = wentLeft ? node.left : node.right;
  }
  return { node, parent, wentLeft, trail };
}

/** 把 key 挂到空指针处；fresh 表示是否真的新建了节点（键已存在则为 false）。 */
function attach(key) {
  const r = locate(key);
  if (r.node) return { ...r, fresh: false };
  const node = { key, left: null, right: null };
  if (!r.parent) state.root = node;
  else if (r.wentLeft) r.parent.left = node;
  else r.parent.right = node;
  return { ...r, node, fresh: true };
}

function insertKey(key) {
  const s = state;
  clearQuery();
  const r = attach(key);
  if (!r.fresh) {
    s.log.push(`插入 ${key}：比较到相同的键 → 已经在树里，不重复插入`);
    s.message = `<b>${key} 已经在树里了。</b>BST 不放重复键：查找时一比较到相等的键就停下来。`;
    s.tone = "";
    return;
  }
  s.log.push(`插入 ${key}：${r.trail.join("；") || "不用比较"}`, r.parent ? `${r.parent.key} 的${side(r.wentLeft)}孩子是空 → 把 ${key} 挂在这里（第 ${r.trail.length + 1} 层）` : `树是空的 → ${key} 成为根`);
  s.newNode = r.node;
  finish(`<b>插入 ${key}。</b>${r.parent ? `先像查找一样一路比较（${esc(r.trail.join("，"))}），走到空指针处挂上新节点。` : "树是空的，它直接成为根。"}`);
}

function deleteKey(key) {
  const s = state;
  clearQuery();
  if (!s.root) { s.log.push("删除：树是空的"); s.message = "树是空的，没有可删除的键。"; s.tone = ""; return; }
  const r = locate(key);
  const cur = r.node;
  if (!cur) {
    s.log.push(`删除 ${key}：${r.trail.join("；")}；${r.parent.key} 的${side(r.wentLeft)}孩子是空 → 不在树里`);
    s.message = `<b>${key} 不在树里。</b>删除前先查找：走到空指针，什么都不用改。`;
    s.tone = "danger";
    return;
  }
  const old = cur.key; // 先记下被删的键
  let detail; // 删完之后谁来顶替它
  if (cur.left && cur.right) {
    // 两个孩子：用右子树里最小的节点（中序后继）替换，再把那个节点摘掉
    let p = cur;
    let succ = cur.right;
    const chain = [succ.key];
    while (succ.left) { p = succ; succ = succ.left; chain.push(succ.key); } // 沿左指针走到底
    detail = `${succ.right ? `让它的右孩子 ${succ.right.key} 顶上来` : "直接摘掉"}`;
    cur.key = succ.key;
    if (p === cur) p.right = succ.right;
    else p.left = succ.right;
    s.promoted = cur;
    s.log.push(`删除 ${old}：左右孩子都在 → 右子树里最小的节点是 ${succ.key}（${chain.join(" → ")}），用 ${succ.key} 替换 ${old}`, `再摘掉原来存放 ${succ.key} 的节点：它没有左孩子，${detail}`);
    finish(`<b>删除 ${old}：两个孩子都在。</b>用<b>右子树里最小的节点 ${succ.key}</b>替换它（${old} 的中序后继：${chain.join(" → ")}），再摘掉原来存放 ${succ.key} 的那个节点——它没有左孩子，${detail}。替换后“左 &lt; 根 &lt; 右”依然成立。`);
    return;
  }
  const child = cur.left || cur.right; // 叶子：null；只有一个孩子：那个孩子
  if (!r.parent) s.root = child;
  else if (r.wentLeft) r.parent.left = child;
  else r.parent.right = child;
  s.promoted = child || r.parent;
  detail = !r.parent ? (child ? "，成为新的根" : "，树变空了") : child ? `（父节点 ${r.parent.key} 改为指向 ${child.key}）` : `，把父节点 ${r.parent.key} 的${side(r.wentLeft)}孩子指针置为 null`;
  s.log.push(`删除 ${old}：${child ? `只有${side(!!cur.left)}孩子 ${child.key} → 让 ${child.key} 顶替 ${old} 的位置${detail}` : `叶子 → 直接摘掉${detail}`}`);
  finish(`<b>删除 ${old}：${child ? "只有一个孩子" : "叶子"}。</b>${child ? `让它的${side(!!cur.left)}孩子 <b>${child.key}</b> 顶替它的位置${detail}。` : `没有孩子要安置，直接摘掉${detail}。`}`);
}

/** 预设：清空后按给定顺序插入，并把“树形”的结论写成说明。 */
function rebuild(keys, reason) {
  const s = state;
  clearQuery();
  s.root = null;
  keys.forEach(attach);
  const note = shapeNote(s);
  s.log = [`清空树，依次插入 ${keys.join(", ")}`, reason];
  s.message = `<b>依次插入 ${keys.join(", ")}：${note.text}</b>${reason}。`;
  s.tone = note.tone;
}

/** 按当前的节点数与树高给结论：退化成链表（danger）/ 理想平衡（success）/ 介于两者之间。 */
function shapeNote(s) {
  const info = layout(s);
  const n = info.list.length;
  const h = info.height;
  if (n === 0) return { tone: "", text: "空树：高度 0。" };
  if (n >= 3 && h === n) return { tone: "danger", text: `高度 = 节点数（${h} = ${n}）→ 退化成链表，查找 O(n)。` };
  if (n >= 3 && n === 2 ** h - 1) return { tone: "success", text: `高度 = ${h} ≈ log₂ ${n}（${Math.log2(n).toFixed(1)}）→ 查找 O(log n)。` };
  return { tone: "", text: `现在 ${n} 个节点、高度 ${h}：理想高度 ⌈log₂(${n} + 1)⌉ = ${Math.ceil(Math.log2(n + 1))}，查找最多比较 ${h} 次。` };
}

function finish(head) {
  const note = shapeNote(state);
  state.message = `${head}<br/><span class="muted">${note.text}</span>`;
  state.tone = note.tone;
}

// ---------------------------------------------------------------- 查找（生成器：每 yield 比较一个节点）

function beginSearch(key) {
  const s = state;
  clearQuery();
  s.op = "search";
  s.key = key;
  s.gen = searchSteps(s, key);
  s.log = [`查找 ${key}：${s.root ? `从根节点 ${s.root.key} 出发` : "树是空的"}`];
}

function* searchSteps(s, key) {
  let cur = s.root; // 树是空的：根指针就是 null，循环一次也不执行
  while (cur !== null) {
    const node = cur;
    s.path.push(node);
    s.cur = node;
    s.compares++;
    if (key === node.key) {
      s.hit = true;
      s.line = [L.equal, L.found];
      yield { msg: `${key} == ${node.key} → 找到了！一共比较了 ${s.compares} 次`, final: true };
      return;
    }
    const goLeft = key < node.key;
    const name = side(goLeft);
    if (goLeft ? !node.left : !node.right) {
      // 这个方向没有孩子：查找失败，停在这个空位上
      s.hit = false;
      s.nullAt = { node, left: goLeft };
      s.line = L.end;
      yield { msg: `${key} ${goLeft ? "<" : ">"} ${node.key} → 往${name}走，但 ${node.key} 的${name}孩子是 null → ${key} 不在树里（比较了 ${s.compares} 次）`, final: true };
      return;
    }
    s.line = goLeft ? [L.less, L.goLeft] : [L.goRight];
    yield { msg: `${key} ${goLeft ? "<" : ">"} ${node.key} → 往${name}走：${name}子树里的键都${goLeft ? "小于" : "大于"} ${node.key}，${key} 只可能在${name}边` };
    cur = goLeft ? node.left : node.right;
  }
  s.hit = false;
  s.line = L.end;
  yield { msg: `root == null：树是空的，${key} 不存在（比较 0 次）`, final: true };
}

function step() {
  const s = state;
  if (!s.op || s.opDone) return;
  s.cur = null; // 清掉上一步的高亮；生成器会在 yield 之前设置这一步的
  const next = s.gen.next();
  if (next.done) { s.opDone = true; return; }
  s.log.push(next.value.msg);
  if (next.value.final) {
    s.opDone = true;
    s.tone = s.hit ? "success" : "";
    const info = layout(s);
    s.message = s.hit
      ? `<b>找到 ${s.key}。</b>从根出发比较了 ${s.compares} 次就到了。查找最多比较“树高”次（这棵树高度 ${info.height}、${info.list.length} 个节点）：树平衡时是 O(log n)，退化成链表时就是 O(n)。`
      : `<b>${s.key} 不在树里。</b>一路走到 null，比较了 ${s.compares} 次。插入新键时走的也是这条路径、停的也是这个空位——“查找失败的地方”就是新节点的位置。`;
  }
}

const MACHINE = {
  reset: () => { if (state.op) beginSearch(state.key); if (activeUi) activeUi.rerender(); }, // 步进条上的重置：从根重新查找同一个键（树不变）
  step: () => { step(); activeUi.rerender(); },
  isDone: () => state.opDone
};

// ---------------------------------------------------------------- 画图与文字

/** 布局：一次中序遍历，把 x / y / depth 直接写在节点上。x = (中序排名 + 0.5) × W / 节点数，y = 46 + 深度 × 72；mark 是要画出来的空指针。 */
function layout(s) {
  const list = [];
  (function walk(node, depth) {
    if (!node) return;
    walk(node.left, depth + 1);
    node.depth = depth;
    list.push(node);
    walk(node.right, depth + 1);
  })(s.root, 0);
  const n = list.length;
  const height = 1 + Math.max(-1, ...list.map((nd) => nd.depth)); // 按节点数计，空树为 0
  list.forEach((nd, rank) => {
    nd.x = Math.round(((rank + 0.5) * W) / n);
    nd.y = 46 + nd.depth * 72;
  });
  let mark = null;
  let bottom = 46 + (height - 1) * 72; // 最下面一排节点的 y
  if (n === 0) {
    mark = { x: W / 2, y: 46, empty: true };
  } else if (s.nullAt) {
    const from = s.nullAt.node;
    const dx = Math.max(30, (0.4 * W) / n); // 空位在父节点下方、偏向左 / 右半个格；同一排的节点至少隔一整格，不会重叠
    const mx = Math.min(W - 16, Math.max(16, from.x + (s.nullAt.left ? -dx : dx))); // 夹在画布范围之内
    mark = { x: Math.round(mx), y: from.y + 72, from };
    bottom = mark.y;
  }
  return { list, keys: list.map((nd) => nd.key), height, mark, H: bottom + 46 };
}

function nodeCls(s, node) {
  if (s.op) {
    if (node === s.cur) return s.opDone && s.hit === true ? "is-found" : "is-active"; // 找到的节点 / 正在比较的节点
    return s.path.includes(node) ? "is-done" : ""; // 已经比较过的节点
  }
  if (node === s.promoted) return "is-active"; // 删除后顶上来的节点
  return node === s.newNode ? "is-new" : ""; // 刚插入的节点
}

function edgeCls(s, from, to) {
  const i = s.op ? s.path.indexOf(to) : -1;
  if (i < 1 || s.path[i - 1] !== from) return "";
  return !s.opDone && to === s.cur ? "is-active" : "is-path";
}

function explainText(s) {
  if (s.error) return s.error;
  if (s.op && !s.opDone) return `${esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">每比较一次就排除一整棵子树：查找的代价只和这条路径的长度（不超过树高）有关。</span>`;
  return s.message;
}

reset();
