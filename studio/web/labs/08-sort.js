// 实验室 08：排序步进
// 六种排序算法逐“比较 / 交换”单步推演：柱子是数组，右侧同步显示伪代码高亮行、比较与移动次数。
// 换不同的数据（几乎有序、逆序、大量重复）可以亲眼看到：同一个算法在不同输入上差别有多大。
DsaLabs.register("sort", {
  lesson: "08",
  title: "排序算法步进可视化",
  shortTitle: "排序步进",
  sketch: { src: "assets/dsa-learning-illustrations/08-quick-sort-partition.png", caption: "小黑手绘：快速排序的分区——基准站中间，小的站左边、大的站右边" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const algo = ALGOS[state.algo];
    const done = state.done;
    const lastOp = state.lastOp;

    // 柱子的状态优先级：已就位 > 基准 > 正在交换 / 写入 > 正在比较
    const cls = (value, idx) => {
      if (state.sorted.has(idx)) return "is-sorted";
      if (state.pivot === idx) return "is-pivot";
      if (state.focus.includes(idx)) return lastOp === "compare" ? "is-compare" : "is-swap";
      return "";
    };

    const lastLine = state.log.length ? state.log[state.log.length - 1] : "";
    const explain = done
      ? `<b>排序完成。</b>${algo.theory(state.a)}`
      : `${ui.esc(lastLine)}<br/><span class="muted">${algo.theory(state.a)}</span>`;

    container.innerHTML = ui.card(
      `${algo.name}：一步一步看它怎么排`,
      "点「单步」走一次比较或交换；柱子高度 = 元素值，左侧伪代码高亮当前行。换一种数据再排一遍，比较次数会完全不同。",
      ui.fields(
        ui.select(
          "so-algo",
          Object.keys(ALGOS).map((key) => ({ value: key, label: ALGOS[key].name })),
          state.algo,
          "算法"
        ) +
          ui.select(
            "so-size",
            [8, 12, 16].map((n) => ({ value: String(n), label: `n = ${n}` })),
            String(state.size),
            "元素个数"
          ) +
          '<button class="btn btn-outline" id="so-shuffle" title="重新生成一组同类型的数据">🎲 换一组</button>'
      ) +
        ui.controls([
          { id: "so-data-random", label: "随机数据", cls: state.preset === "random" ? "btn-info" : undefined },
          { id: "so-data-nearly", label: "几乎有序", cls: state.preset === "nearly" ? "btn-info" : undefined },
          { id: "so-data-reverse", label: "逆序", cls: state.preset === "reversed" ? "btn-info" : undefined },
          { id: "so-data-dups", label: "大量重复", cls: state.preset === "dups" ? "btn-info" : undefined }
        ]) +
        ui.stepperBar(done) +
        ui.stats([
          { label: "比较", value: state.compares },
          { label: "交换 / 移动", value: state.moves },
          { label: "n", value: state.a.length }
        ]) +
        ui.split(
          ui.code(algo.code, state.line),
          ui.bars(state.a, { cls }) + ui.panel("每一步在做什么", ui.log(state.log, 6)),
          "300px"
        ) +
        ui.explain(explain, done ? "success" : "")
    );

    // 任何“换个算法 / 数据 / 规模”的操作都从头开始：重置状态并重绘
    ui.on(container, "so-algo", "change", (el) => {
      state.algo = el.value;
      restart();
    });
    ui.on(container, "so-size", "change", (el) => {
      state.size = Number(el.value);
      state.seed = 1;
      restart();
    });
    const preset = (name) => () => {
      state.preset = name;
      state.seed = 1;
      restart();
    };
    ui.bind(container, {
      "so-data-random": preset("random"),
      "so-data-nearly": preset("nearly"),
      "so-data-reverse": preset("reversed"),
      "so-data-dups": preset("dups"),
      "so-shuffle": () => {
        state.seed += 1;
        restart();
      }
    });
    ui.bindStepper(container, MACHINE);
  }
});

// ---------------------------------------------------------------- 状态与步进

const state = {
  algo: "selection",
  preset: "random",
  size: 12,
  seed: 1,
  a: [], // 正在排序的数组（生成器直接在它上面工作）
  gen: null,
  done: false,
  sorted: new Set(),
  pivot: -1,
  focus: [],
  lastOp: "",
  line: -1,
  compares: 0,
  moves: 0,
  log: []
};

let activeUi = null;

/** 按当前设置生成数据并回到起点（重置、换算法、换数据都走这里） */
function start() {
  state.a = makeData(state.preset, state.size, state.seed);
  state.gen = ALGOS[state.algo].run(state.a);
  state.done = false;
  state.sorted = new Set();
  state.pivot = -1;
  state.focus = [];
  state.lastOp = "";
  state.line = -1;
  state.compares = 0;
  state.moves = 0;
  state.log = [`数据：[${state.a.join(", ")}]`];
}

/** 回到起点并重绘（页面刚加载、还没有 ui 可用时只重置不重绘） */
function restart() {
  start();
  if (activeUi) activeUi.rerender();
}

function step() {
  if (state.done) return;
  const next = state.gen.next();
  if (next.done) {
    state.done = true;
    state.sorted = new Set(state.a.map((_, i) => i));
    state.pivot = -1;
    state.focus = [];
    state.line = -1;
    state.log.push("排序完成");
    return;
  }
  apply(next.value);
}

const MACHINE = {
  reset: restart,
  step: () => {
    step();
    activeUi.rerender();
  },
  isDone: () => state.done
};

/** 把一步事件作用到状态上：数组怎么变、高亮谁、计数加几 */
function apply(ev) {
  if (ev.line !== undefined && ev.line >= 0) state.line = ev.line;
  state.focus = [];
  state.lastOp = ev.op;
  switch (ev.op) {
    case "compare":
      state.compares++;
      state.focus = [ev.i, ev.j];
      break;
    case "swap":
      if (ev.i !== ev.j) {
        [state.a[ev.i], state.a[ev.j]] = [state.a[ev.j], state.a[ev.i]];
        state.moves++;
      }
      state.focus = [ev.i, ev.j];
      break;
    case "set":
      state.a[ev.i] = ev.value;
      state.moves++;
      state.focus = [ev.i];
      break;
    case "sorted":
      state.sorted.add(ev.i);
      if (state.pivot === ev.i) state.pivot = -1;
      break;
    case "range":
      for (let k = ev.lo; k <= ev.hi; k++) state.sorted.add(k);
      break;
    case "pivot":
      state.pivot = ev.i;
      state.focus = [ev.i];
      break;
    default: // note：只更新说明文字
      if (ev.i !== undefined) state.focus = [ev.i];
  }
  if (ev.msg) state.log.push(ev.msg);
}

// ---------------------------------------------------------------- 数据

/** 千分位分隔（不用 toLocaleString：测试夹具里没有 Intl） */
function group(n) {
  return String(n).replace(/\B(?=(\d{3})+(?!\d))/g, ",");
}

/** 线性同余随机数：同样的种子得到同样的数据，便于复现和测试 */
function lcg(seed) {
  let s = seed >>> 0;
  return () => {
    s = (s * 1664525 + 1013904223) >>> 0;
    return s / 4294967296;
  };
}

function makeData(preset, n, seed) {
  const rand = lcg(seed);
  const base = Array.from({ length: n }, (_, i) => i + 1);
  if (preset === "reversed") return base.slice().reverse();
  if (preset === "nearly") {
    // 有序数组里随机交换两对相邻元素
    const a = base.slice();
    for (let k = 0; k < 2; k++) {
      const i = Math.floor(rand() * (n - 1));
      [a[i], a[i + 1]] = [a[i + 1], a[i]];
    }
    return a;
  }
  if (preset === "dups") return base.map((_, i) => 1 + (i + Math.floor(rand() * 2)) % 3);
  // 随机：Fisher–Yates 洗牌
  const a = base.slice();
  for (let i = n - 1; i > 0; i--) {
    const j = Math.floor(rand() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]];
  }
  return a;
}

// ---------------------------------------------------------------- 六种算法
// 都写成生成器：每 yield 一个事件就是界面上的一步。事件字段：
//   op: compare（只比较）/ swap（交换）/ set（写入）/ sorted、range（标记已就位）/ pivot（基准）/ note（只更新说明）
//   i、j：涉及的下标；value：set 写入的值；line：高亮的伪代码行号（由 L 给出）；msg：这一步的文字说明

function* selectionSort(a, L) {
  const n = a.length;
  for (let i = 0; i < n - 1; i++) {
    let min = i;
    yield { op: "range", lo: 0, hi: i - 1, line: L.round, msg: `第 ${i + 1} 轮：在 a[${i}..${n - 1}] 里找最小值` };
    for (let j = i + 1; j < n; j++) {
      yield { op: "compare", i: min, j, line: L.cmp, msg: `比较 a[${j}]=${a[j]} 与当前最小 a[${min}]=${a[min]}` };
      if (a[j] < a[min]) {
        min = j;
        yield { op: "note", i: min, line: L.found, msg: `发现更小的：min = ${min}` };
      }
    }
    if (min !== i) {
      yield { op: "swap", i, j: min, line: L.swap, msg: `交换 a[${i}]=${a[i]} 与 a[${min}]=${a[min]}` };
    } else {
      yield { op: "note", i, line: L.swap, msg: `a[${i}] 已经是最小值，不用交换` };
    }
    yield { op: "sorted", i, line: L.swap, msg: `a[${i}] 就位` };
  }
  yield { op: "sorted", i: n - 1, msg: `a[${n - 1}] 就位` };
}

function* insertionSort(a, L) {
  const n = a.length;
  for (let i = 1; i < n; i++) {
    const key = a[i];
    let j = i - 1;
    yield { op: "range", lo: 0, hi: i - 1, line: L.key, msg: `取出 key = a[${i}] = ${key}，从右往左找它的插入位置` };
    while (j >= 0) {
      yield { op: "compare", i: j, j: j + 1, line: L.cmp, msg: `比较 a[${j}]=${a[j]} 与 key=${key}` };
      if (a[j] <= key) {
        yield { op: "note", i: j, line: L.cmp, msg: `a[${j}] 不大于 key，插入位置就是 a[${j + 1}]` };
        break;
      }
      yield { op: "set", i: j + 1, value: a[j], line: L.shift, msg: `a[${j}]=${a[j]} 比 key 大，右移一格到 a[${j + 1}]` };
      j--;
    }
    yield { op: "set", i: j + 1, value: key, line: L.place, msg: `把 key=${key} 放进 a[${j + 1}]` };
  }
}

function* bubbleSort(a, L) {
  const n = a.length;
  for (let end = n - 1; end > 0; end--) {
    yield { op: "range", lo: end + 1, hi: n - 1, line: L.round, msg: `第 ${n - end} 轮：把 a[0..${end}] 里最大的数冒泡到 a[${end}]` };
    for (let j = 0; j < end; j++) {
      yield { op: "compare", i: j, j: j + 1, line: L.cmp, msg: `比较 a[${j}]=${a[j]} 与 a[${j + 1}]=${a[j + 1]}` };
      if (a[j] > a[j + 1]) {
        yield { op: "swap", i: j, j: j + 1, line: L.swap, msg: `a[${j}] > a[${j + 1}]，交换` };
      }
    }
    yield { op: "sorted", i: end, line: L.round, msg: `a[${end}] 就位（本轮最大值）` };
  }
  yield { op: "sorted", i: 0, msg: "a[0] 就位" };
}

function* quickSort(a, lo, hi, L) {
  if (lo > hi) return;
  if (lo === hi) {
    yield { op: "sorted", i: lo, line: L.base, msg: `[${lo}, ${hi}] 只有一个元素，天然有序` };
    return;
  }
  const p = yield* partition(a, lo, hi, L);
  yield* quickSort(a, lo, p - 1, L);
  yield* quickSort(a, p + 1, hi, L);
}

/** Lomuto 分区：以区间末尾为基准，把小于基准的换到左边，最后让基准归位 */
function* partition(a, lo, hi, L) {
  const pivot = a[hi];
  let i = lo;
  yield { op: "pivot", i: hi, line: L.pivot, msg: `partition(${lo}, ${hi})：基准 pivot = a[${hi}] = ${pivot}，i = ${i}` };
  for (let j = lo; j < hi; j++) {
    yield { op: "compare", i: j, j: hi, line: L.cmp, msg: `比较 a[${j}]=${a[j]} 与 pivot=${pivot}` };
    if (a[j] < pivot) {
      if (i !== j) {
        yield { op: "swap", i, j, line: L.toLeft, msg: `a[${j}] < pivot：换进左区 a[${i}]，i 加 1` };
      } else {
        yield { op: "note", i, line: L.toLeft, msg: `a[${i}] < pivot 且已在左区，i 加 1` };
      }
      i++;
    }
  }
  if (i !== hi) {
    yield { op: "swap", i, j: hi, line: L.place, msg: `把 pivot=${pivot} 换到 a[${i}]：左边都不大于它，右边都不小于它` };
  } else {
    yield { op: "note", i, line: L.place, msg: `pivot 已经在 a[${i}]，不用换` };
  }
  yield { op: "sorted", i, line: L["return"], msg: `a[${i}] 就是 pivot 最终的位置，返回 ${i}` };
  return i;
}

function* mergeSort(a, lo, hi, L) {
  if (lo >= hi) return;
  const mid = (lo + hi) >> 1;
  yield { op: "note", i: lo, j: hi, line: L.split, msg: `拆分 [${lo}, ${hi}]：左半 [${lo}, ${mid}]，右半 [${mid + 1}, ${hi}]` };
  yield* mergeSort(a, lo, mid, L);
  yield* mergeSort(a, mid + 1, hi, L);
  yield* merge(a, lo, mid, hi, L);
}

function* merge(a, lo, mid, hi, L) {
  const left = a.slice(lo, mid + 1);
  const right = a.slice(mid + 1, hi + 1);
  let i = 0;
  let j = 0;
  let k = lo;
  yield { op: "note", i: lo, j: hi, line: L.start, msg: `合并有序的 [${lo}, ${mid}] 与 [${mid + 1}, ${hi}]` };
  while (i < left.length && j < right.length) {
    yield { op: "compare", i: lo + i, j: mid + 1 + j, line: L.cmp, msg: `比较 left[${i}]=${left[i]} 与 right[${j}]=${right[j]}` };
    if (left[i] <= right[j]) {
      yield { op: "set", i: k, value: left[i], line: L.take, msg: `取左边的 ${left[i]}，放进 a[${k}]` };
      i++;
    } else {
      yield { op: "set", i: k, value: right[j], line: L.take, msg: `取右边的 ${right[j]}，放进 a[${k}]` };
      j++;
    }
    k++;
  }
  while (i < left.length) {
    yield { op: "set", i: k, value: left[i], line: L.rest, msg: `右半取完了，把左半剩下的 ${left[i]} 放进 a[${k}]` };
    i++;
    k++;
  }
  while (j < right.length) {
    yield { op: "set", i: k, value: right[j], line: L.rest, msg: `左半取完了，把右半剩下的 ${right[j]} 放进 a[${k}]` };
    j++;
    k++;
  }
}

function* heapSort(a, L) {
  const n = a.length;
  for (let i = (n >> 1) - 1; i >= 0; i--) {
    yield { op: "note", i, line: L.build, msg: `自底向上建堆：让 a[${i}] 下沉` };
    yield* siftDown(a, i, n, L);
  }
  yield { op: "note", line: L.build, msg: "大顶堆建好：每个父节点都不小于它的两个孩子" };
  for (let end = n - 1; end > 0; end--) {
    yield { op: "swap", i: 0, j: end, line: L.swap, msg: `堆顶 a[0]=${a[0]} 是最大值，换到末尾 a[${end}]` };
    yield { op: "sorted", i: end, line: L.swap, msg: `a[${end}] 就位；堆的范围缩小为 [0, ${end - 1}]` };
    yield* siftDown(a, 0, end, L);
  }
  yield { op: "sorted", i: 0, msg: "a[0] 就位" };
}

function* siftDown(a, i, size, L) {
  for (;;) {
    const left = 2 * i + 1;
    const right = left + 1;
    let largest = i;
    if (left < size) {
      yield { op: "compare", i, j: left, line: L.left, msg: `比较 a[${i}]=${a[i]} 与左孩子 a[${left}]=${a[left]}` };
      if (a[left] > a[largest]) largest = left;
    }
    if (right < size) {
      yield { op: "compare", i: largest, j: right, line: L.right, msg: `比较 a[${largest}]=${a[largest]} 与右孩子 a[${right}]=${a[right]}` };
      if (a[right] > a[largest]) largest = right;
    }
    if (largest === i) {
      yield { op: "note", i, line: L.check, msg: `a[${i}] 已经不小于两个孩子，下沉结束` };
      return;
    }
    yield { op: "swap", i, j: largest, line: L.swap, msg: `孩子 a[${largest}] 更大：与 a[${i}] 交换，继续下沉` };
    i = largest;
  }
}

/** 每个算法：伪代码 + 行号映射（ui.codeMap 按子串定位，不用手数）+ 生成器 + 讲解 */
function defineAlgo(spec) {
  const L = DsaLabs.ui.codeMap(spec.code, spec.markers);
  return { name: spec.name, code: spec.code, theory: spec.theory, run: (a) => spec.gen(a, L) };
}

const ALGOS = {
  selection: defineAlgo({
    name: "选择排序",
    code: [
      "for i in 0 .. n-2:",
      "    min = i",
      "    for j in i+1 .. n-1:",
      "        if a[j] < a[min]:",
      "            min = j",
      "    swap a[i], a[min]   // a[i] 就位"
    ],
    markers: { round: "for i in 0", cmp: "if a[j] < a[min]", found: "min = j", swap: "swap a[i], a[min]" },
    gen: selectionSort,
    theory: (a) => {
      const n = a.length;
      return `选择排序的比较次数<b>恒为</b> n(n−1)/2 = ${group((n * (n - 1)) / 2)}，与输入是否有序无关；交换最多 n−1 次。时间 O(n²)、空间 O(1)、<b>不稳定</b>。`;
    }
  }),
  insertion: defineAlgo({
    name: "插入排序",
    code: [
      "for i in 1 .. n-1:",
      "    key = a[i]; j = i - 1",
      "    while j >= 0 && a[j] > key:",
      "        a[j+1] = a[j]; j--",
      "    a[j+1] = key"
    ],
    markers: { key: "key = a[i]", cmp: "while j >= 0", shift: "a[j+1] = a[j]", place: "    a[j+1] = key" },
    gen: insertionSort,
    theory: (a) => {
      const n = a.length;
      return `插入排序的比较次数介于 ${n - 1}（已有序）与 ${group((n * (n - 1)) / 2)}（逆序）之间：最好 O(n)、最坏 O(n²)、<b>稳定</b>。试试点「几乎有序」。`;
    }
  }),
  bubble: defineAlgo({
    name: "冒泡排序",
    code: [
      "for end in n-1 .. 1:",
      "    for j in 0 .. end-1:",
      "        if a[j] > a[j+1]:",
      "            swap a[j], a[j+1]",
      "    // a[end] 就位"
    ],
    markers: { round: "for end in", cmp: "if a[j] > a[j+1]", swap: "swap a[j], a[j+1]" },
    gen: bubbleSort,
    theory: (a) => {
      const n = a.length;
      return `这个版本的冒泡排序没有“本轮没交换就提前结束”的优化，比较次数恒为 ${group((n * (n - 1)) / 2)}；交换次数等于逆序对的个数。时间 O(n²)、<b>稳定</b>。`;
    }
  }),
  quick: defineAlgo({
    name: "快速排序",
    code: [
      "quickSort(lo, hi):",
      "    if lo >= hi: return",
      "    p = partition(lo, hi)",
      "    quickSort(lo, p-1)",
      "    quickSort(p+1, hi)",
      "",
      "partition(lo, hi):",
      "    pivot = a[hi]; i = lo",
      "    for j in lo .. hi-1:",
      "        if a[j] < pivot:",
      "            swap a[i], a[j]; i++",
      "    swap a[i], a[hi]   // 基准归位",
      "    return i"
    ],
    markers: {
      base: "if lo >= hi",
      pivot: "pivot = a[hi]",
      cmp: "if a[j] < pivot",
      toLeft: "swap a[i], a[j]; i++",
      place: "swap a[i], a[hi]",
      return: "    return i"
    },
    gen: (a, L) => quickSort(a, 0, a.length - 1, L),
    theory: (a) => {
      const n = a.length;
      return `快速排序平均 O(n log n)，但它固定拿区间末尾当基准：<b>输入已经有序或逆序时，每次分区只切下 1 个元素，退化到 ${group((n * (n - 1)) / 2)} 次比较</b>。试试点「逆序」。不稳定。`;
    }
  }),
  merge: defineAlgo({
    name: "归并排序",
    code: [
      "mergeSort(lo, hi):",
      "    if lo >= hi: return",
      "    mid = (lo + hi) / 2",
      "    mergeSort(lo, mid)",
      "    mergeSort(mid+1, hi)",
      "    merge(lo, mid, hi)",
      "",
      "merge(lo, mid, hi):",
      "    i = lo, j = mid+1, k = lo",
      "    while 两边都还有元素:",
      "        取两边较小者放入 a[k]",
      "    把剩下的一边依次放入 a[k]"
    ],
    markers: { split: "mid = (lo + hi) / 2", start: "i = lo, j = mid+1", cmp: "while 两边", take: "取两边较小者", rest: "把剩下的一边" },
    gen: (a, L) => mergeSort(a, 0, a.length - 1, L),
    theory: (a) => {
      const n = a.length;
      const levels = Math.ceil(Math.log2(n));
      return `归并排序无论输入是什么，都要分 ${levels} 层、每层合并 O(n)：所以<b>最好 = 最坏 = 平均 = O(n log n)</b>（比较次数不超过 n × ${levels} = ${n * levels}）。需要 O(n) 额外空间，<b>稳定</b>。`;
    }
  }),
  heap: defineAlgo({
    name: "堆排序",
    code: [
      "buildHeap(n)      // 自底向上，O(n)",
      "for end in n-1 .. 1:",
      "    swap a[0], a[end]   // 最大值就位",
      "    siftDown(0, end)",
      "",
      "siftDown(i, size):",
      "    largest = i",
      "    if 左孩子 > a[largest]: largest = 左",
      "    if 右孩子 > a[largest]: largest = 右",
      "    if largest != i:",
      "        swap a[i], a[largest]",
      "        siftDown(largest, size)"
    ],
    markers: {
      build: "buildHeap(n)",
      swap: "    swap a[0], a[end]",
      left: "左孩子 >",
      right: "右孩子 >",
      check: "if largest != i",
      down: "siftDown(largest"
    },
    gen: heapSort,
    theory: (a) =>
      `堆排序先花 O(n) 建大顶堆，再重复 ${a.length - 1} 次“取堆顶 + 下沉”，每次 O(log n)：最好 = 最坏 = O(n log n)，空间 O(1)，<b>不稳定</b>。`
  })
};

// 页面一打开就有一副初始牌
start();
