// 实验室 12：最小堆的上浮与下沉
// 上排是数组，下面是同一份数据画成的完全二叉树。插入 → 上浮；弹出堆顶 → 下沉；还可以看“自底向上建堆”。
DsaLabs.register("heap", {
  lesson: "12",
  title: "最小堆：上浮与下沉",
  shortTitle: "堆：上浮与下沉",
  sketch: { src: "assets/dsa-learning-illustrations/12-heap-sift.png", caption: "小黑手绘：小的往上冒（上浮），大的往下沉（下沉）" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const n = s.a.length;
    const busy = s.op !== null && !s.opDone; // 一个操作进行中：其他按钮暂时不可用

    const cls = (v, i) => {
      if (s.swap.includes(i)) return "is-swap";
      if (s.compare.includes(i)) return "is-compare";
      return "";
    };

    // 完全二叉树：下标 i 的深度是 floor(log2(i + 1))，在本层的位置是 i − (2^depth − 1)
    const W = 640;
    const pos = (i) => {
      const depth = Math.floor(Math.log2(i + 1));
      const slot = i - (2 ** depth - 1);
      return { x: Math.round(((slot + 0.5) * W) / 2 ** depth), y: 46 + depth * 84, depth };
    };
    let inner = "";
    for (let i = 1; i < n; i++) {
      const p = pos((i - 1) >> 1);
      const c = pos(i);
      inner += ui.edge(p.x, p.y, c.x, c.y, { cls: s.swap.includes(i) ? "is-path" : "" });
    }
    for (let i = 0; i < n; i++) {
      const { x, y } = pos(i);
      let stateCls = cls(s.a[i], i);
      if (i === 0 && !stateCls && n > 0) stateCls = "is-done"; // 堆顶永远是当前最小值
      inner += ui.node(x, y, String(s.a[i]), stateCls, 21) + `<text class="dsa-edge-label" x="${x}" y="${y + 36}" style="fill:var(--lesson-faint);font-size:11px">${i}</text>`;
    }

    container.innerHTML = ui.card(
      "最小堆：用数组存的完全二叉树",
      "下标 <code>i</code> 的父节点是 <code>(i − 1) / 2</code>，孩子是 <code>2i + 1</code>、<code>2i + 2</code>。堆只保证<b>父节点 ≤ 孩子节点</b>，兄弟之间没有大小关系。",
      ui.fields(
        ui.textInput("hp-value", s.input, 4, "插入的值") +
          ui.controls([
            { id: "hp-insert", label: "插入 → 上浮", cls: "btn-primary", disabled: busy || n >= 15 },
            { id: "hp-pop", label: "弹出堆顶 → 下沉", cls: "btn-warn", disabled: busy || n === 0 },
            { id: "hp-build", label: "自底向上建堆（9, 4, 8, 3, 1, 7）", cls: "btn-info", disabled: busy },
            { id: "hp-reset", label: "↺ 重置", cls: "btn-ghost", disabled: busy }
          ])
      ) +
      (s.op ? ui.stepperBar(s.opDone) : '<div class="muted" style="margin:10px 0">选一个操作，然后点「单步」看它怎样恢复堆的秩序。</div>') +
        ui.stats([
          { label: "堆的大小", value: n },
          { label: "本次操作交换", value: s.swaps },
          { label: "上次弹出", value: s.popped === null ? "—" : s.popped }
        ]) +
        // 树整宽放在数组下面（阅读区只有 800px，树和日志并排会把树缩到一半，节点编号看不清）
        ui.panel(`数组（下标就是堆的下标）`, ui.cells(s.a, { compact: true, cls })) +
        ui.panel("同一份数据画成完全二叉树（绿色是堆顶）", ui.svg(W, 330, inner, "hp-svg")) +
        ui.panel("每一步在做什么", ui.log(s.log, 8)) +
        ui.explain(s.message, s.tone) +
        `<div class="hp-result" data-array="${s.a.join(",")}" data-popped="${s.popped === null ? "" : s.popped}" data-swaps="${s.swaps}" data-op="${s.op || ""}" data-op-done="${s.opDone}"></div>`
    );

    ui.on(container, "hp-value", "change", (el) => {
      s.input = el.value.trim();
    });
    const begin = (gen, op, intro) => {
      s.op = op;
      s.opDone = false;
      s.gen = gen;
      s.swaps = 0;
      s.compare = [];
      s.swap = [];
      s.log = [intro];
      s.tone = "";
      s.message = "点「单步」看下一步，或「跳到结束」一次做完。";
    };
    ui.bind(container, {
      "hp-insert": () => {
        const value = Number(s.input);
        if (s.input === "" || !Number.isInteger(value)) {
          s.message = `请输入一个整数，“${s.input}” 不合法。`;
          s.tone = "danger";
          ui.rerender();
          return;
        }
        begin(insert(value), "insert", `插入 ${value}`);
        ui.rerender();
      },
      "hp-pop": () => {
        begin(pop(), "pop", "弹出堆顶");
        ui.rerender();
      },
      "hp-build": () => {
        begin(build(), "build", "用 9, 4, 8, 3, 1, 7 自底向上建堆");
        ui.rerender();
      },
      "hp-reset": () => {
        reset();
        ui.rerender();
      }
    });
    if (s.op) ui.bindStepper(container, MACHINE);
  }
});

// ---------------------------------------------------------------- 三个操作（生成器）

/**
 * 下沉：让下标 i 的元素在长度为 n 的堆里落到正确位置。
 * isFinal：这次下沉是不是整个操作的最后一步（弹出堆顶时是；建堆时要逐个下沉很多次，每一次都不是）。
 */
function* siftDown(i, n, why, isFinal) {
  for (;;) {
    const left = 2 * i + 1;
    const right = left + 1;
    let smallest = i;
    if (left < n) {
      state.compare = [i, left];
      yield { msg: `${why}比较下标 ${i}（${state.a[i]}）与左孩子下标 ${left}（${state.a[left]}）` };
      if (state.a[left] < state.a[smallest]) smallest = left;
    }
    if (right < n) {
      state.compare = [smallest, right];
      yield { msg: `比较当前最小（下标 ${smallest}，${state.a[smallest]}）与右孩子下标 ${right}（${state.a[right]}）` };
      if (state.a[right] < state.a[smallest]) smallest = right;
    }
    state.compare = [];
    if (smallest === i) {
      yield { msg: `下标 ${i} 的 ${state.a[i]} 已经不大于两个孩子，下沉结束`, final: isFinal };
      return;
    }
    const childValue = state.a[smallest]; // 交换前先记下来
    swapAt(i, smallest);
    yield { msg: `孩子 ${childValue} 更小：交换下标 ${i} 与 ${smallest}，${childValue} 上来、继续下沉` };
    i = smallest;
  }
}

function* insert(value) {
  const s = state;
  s.a.push(value);
  let i = s.a.length - 1;
  yield { msg: `先把 ${value} 放到数组末尾（下标 ${i}）——这样仍是完全二叉树` };
  while (i > 0) {
    const parent = (i - 1) >> 1;
    s.compare = [i, parent];
    yield { msg: `与父节点比较：下标 ${i}（${s.a[i]}）的父节点是 (${i} − 1) / 2 = ${parent}（${s.a[parent]}）` };
    s.compare = [];
    if (s.a[parent] <= s.a[i]) {
      yield { msg: `父节点 ${s.a[parent]} ≤ ${s.a[i]}：堆的秩序没被破坏，上浮结束`, final: true };
      return;
    }
    const parentValue = s.a[parent]; // 交换前先记下来
    swapAt(i, parent);
    yield { msg: `${value} < 父节点 ${parentValue}：交换下标 ${i} 与 ${parent}，${value} 上浮一层` };
    i = parent;
  }
  yield { msg: `${value} 已经到达堆顶（下标 0），上浮结束`, final: true };
}

function* pop() {
  const s = state;
  const top = s.a[0];
  const last = s.a.pop();
  s.popped = top;
  yield { msg: `堆顶 ${top} 就是最小值，取走它；把数组末尾的 ${last} 挪到堆顶` };
  if (s.a.length === 0) {
    yield { msg: "堆空了", final: true };
    return;
  }
  s.a[0] = last;
  yield* siftDown(0, s.a.length, `让 ${last} 下沉：`, true);
}

function* build() {
  const s = state;
  s.a = [9, 4, 8, 3, 1, 7];
  s.popped = null;
  yield { msg: `先把 9, 4, 8, 3, 1, 7 原样放进数组（${s.a.length} 个元素），它还不是堆` };
  // 从最后一个非叶节点（下标 n / 2 − 1）开始，自底向上逐个下沉；叶子本来就是合法的堆
  for (let i = (s.a.length >> 1) - 1; i >= 0; i--) {
    yield* siftDown(i, s.a.length, `自底向上建堆，让下标 ${i} 的 ${s.a[i]} 下沉：`, false);
  }
  yield { msg: "建堆完成：每个父节点都不大于它的孩子", final: true };
}

function swapAt(i, j) {
  const s = state;
  [s.a[i], s.a[j]] = [s.a[j], s.a[i]];
  s.swaps++;
  s.swap = [i, j];
}

// ---------------------------------------------------------------- 状态与步进

const INITIAL = [1, 3, 2, 7, 4, 9, 6];

const state = {
  a: INITIAL.slice(),
  input: "5",
  op: null, // "insert" | "pop" | "build"
  opDone: false,
  gen: null,
  swaps: 0,
  popped: null,
  compare: [], // 正在比较的两个下标
  swap: [], // 刚交换过的两个下标
  message: "这是一个最小堆：堆顶 1 是最小值。试着插入 0，看它怎样一路上浮到堆顶。",
  tone: "",
  log: ["数组 [1, 3, 2, 7, 4, 9, 6] 画成完全二叉树后，每个父节点都不大于它的孩子。"]
};

let activeUi = null;

function reset() {
  const s = state;
  s.a = INITIAL.slice();
  s.input = "5";
  s.op = null;
  s.opDone = false;
  s.gen = null;
  s.swaps = 0;
  s.popped = null;
  s.compare = [];
  s.swap = [];
  s.message = "已重置为 [1, 3, 2, 7, 4, 9, 6]。";
  s.tone = "";
  s.log = ["这是一个最小堆：堆顶 1 是最小值。"];
}

function step() {
  const s = state;
  if (!s.op || s.opDone) return;
  s.compare = []; // 清掉上一步的高亮；生成器会在 yield 之前设置这一步的
  s.swap = [];
  const next = s.gen.next();
  if (next.done) {
    s.opDone = true;
    return;
  }
  s.log.push(next.value.msg);
  if (next.value.final) {
    s.opDone = true;
    s.tone = "success";
    s.message =
      s.op === "pop"
        ? `<b>弹出 ${s.popped}，完成。</b>取最小值 O(1)，但要把末尾元素“下沉”回去恢复堆：最多交换树高那么多次，O(log n)。`
        : s.op === "build"
          ? "<b>建堆完成。</b>自底向上下沉的总代价是 O(n)——比逐个插入的 O(n log n) 更省，而且结果是同一个堆。"
          : `<b>插入完成。</b>上浮最多走到根，O(log n)。数组：[${s.a.join(", ")}]。`;
  }
}

const MACHINE = {
  reset: () => {
    reset();
    if (activeUi) activeUi.rerender();
  },
  step: () => {
    step();
    activeUi.rerender();
  },
  isDone: () => state.opDone
};
