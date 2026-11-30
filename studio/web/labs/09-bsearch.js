// 实验室 09：二分查找步进
// 逐步推演 lo、hi、mid 三个指针怎么走、哪一半被排除。三种模式：查找任意一个、左边界（第一个 ≥ target）、右边界（第一个 > target）。
DsaLabs.register("bsearch", {
  lesson: "09",
  title: "二分查找：lo、hi、mid 是怎么走的",
  shortTitle: "二分查找步进",
  sketch: { src: "assets/dsa-learning-illustrations/09-binary-search.png", caption: "小黑手绘：每次砍掉一半的二分查找" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const algo = ALGOS[s.mode];
    const halfOpen = s.mode !== "any";

    // 格子的状态优先级：已找到 / 插入点 > 正在比较 > 被排除的区间
    const cls = (value, idx) => {
      if (s.found === idx) return "is-found";
      if (s.done && s.insert === idx) return "is-key"; // 插入点 / 边界位置
      if (!s.done && idx === s.mid) return "is-compare";
      return algo.outside(idx, s) ? "is-out" : "";
    };
    const marks = s.done ? {} : { lo: s.lo, mid: s.mid, hi: s.hi };

    container.innerHTML = ui.card(
      "二分查找：不变量是“答案一定在当前区间里”",
      `每一步都比较 <code>a[mid]</code> 与 target，然后<b>扔掉不可能的一半</b>（带删除线的灰格子）。${halfOpen ? "找边界用左闭右开区间 [lo, hi)：hi 指向“第一个还没确定的位置”。" : "查找任意一个用闭区间 [lo, hi]。"}`,
      ui.fields(
        ui.textInput("bs-target", String(s.target), 6, "target") +
          ui.select(
            "bs-mode",
            [
              { value: "any", label: "查找任意一个" },
              { value: "lower", label: "左边界（第一个 ≥ target）" },
              { value: "upper", label: "右边界（第一个 > target）" }
            ],
            s.mode,
            "模式"
          )
      ) +
        ui.stepperBar(s.done) +
        ui.stats([
          { label: "比较次数", value: s.compares },
          { label: "当前区间长度", value: s.done ? 0 : algo.size(s) },
          { label: "结果", value: s.done ? resultText(s) : "搜索中" }
        ]) +
        // 数组单独占一整行：17 个格子不换行，lo / mid / hi 三个指针一眼能看全
        ui.panel("有序数组（含重复的 43）", ui.cells(s.a, { marks, cls, compact: true })) +
        ui.split(
          ui.panel("伪代码", ui.code(algo.code, s.line)),
          ui.panel("每一步在做什么", ui.log(s.log, 7)),
          "350px"
        ) +
        ui.explain(s.error || explainText(s), s.done && s.found >= 0 ? "success" : "") +
        `<div class="bs-result" data-found="${s.found}" data-compare="${s.compares}" data-insert="${s.insert}" data-done="${s.done}"></div>`
    );

    ui.on(container, "bs-target", "change", (el) => {
      const value = Number(el.value.trim());
      if (!Number.isInteger(value)) {
        s.error = `target 必须是整数，“${el.value}” 没有被采用。`;
        ui.rerender();
        return;
      }
      s.error = "";
      s.target = value;
      restart();
    });
    ui.on(container, "bs-mode", "change", (el) => {
      s.mode = el.value;
      restart();
    });
    ui.bindStepper(container, MACHINE);
  }
});

const esc = (text) => DsaLabs.ui.esc(text);

// ---------------------------------------------------------------- 三种模式（都是生成器：每 yield 一步，先把 state 更新成“这一步做完之后”的样子）

const ANY_CODE = [
  "lo = 0, hi = n - 1", // 0
  "while lo <= hi:", // 1
  "    mid = lo + (hi - lo) / 2", // 2
  "    if a[mid] == target:", // 3
  "        return mid", // 4
  "    if a[mid] < target:", // 5
  "        lo = mid + 1", // 6
  "    else:", // 7
  "        hi = mid - 1", // 8
  "return -1   # lo 就是插入点" // 9
];

const BOUND_CODE = (condition, what) => [
  "lo = 0, hi = n        # 左闭右开 [lo, hi)", // 0
  "while lo < hi:", // 1
  "    mid = lo + (hi - lo) / 2", // 2
  `    if ${condition}:`, // 3
  "        lo = mid + 1", // 4
  "    else:", // 5
  `        hi = mid        # ${what}`, // 6
  "return lo" // 7
];

const codeMap = (code, markers) => DsaLabs.ui.codeMap(code, markers);

const ALGOS = {
  any: {
    label: "查找",
    code: ANY_CODE,
    lines: codeMap(ANY_CODE, {
      init: "lo = 0, hi = n - 1",
      loop: "while lo <= hi",
      mid: "mid = lo",
      equal: "a[mid] == target",
      found: "return mid",
      moveLo: "lo = mid + 1",
      moveHi: "hi = mid - 1",
      end: "return -1"
    }),
    // 闭区间 [lo, hi]：hi 是最后一个还没确定的下标
    size: (s) => s.hi - s.lo + 1,
    outside: (idx, s) => idx < s.lo || idx > s.hi,
    *run(s) {
      const a = s.a;
      const L = this.lines;
      let lo = 0;
      let hi = a.length - 1;
      s.lo = lo;
      s.hi = hi;
      s.mid = -1;
      s.line = L.init;
      yield { msg: `初始区间 [${lo}, ${hi}]：target 若存在，一定在这 ${hi - lo + 1} 个元素里` };
      while (lo <= hi) {
        const loBefore = lo;
        const hiBefore = hi;
        const mid = lo + ((hi - lo) >> 1);
        s.mid = mid;
        s.compares++;
        s.line = L.mid;
        yield { msg: `取中点 mid = lo + (hi − lo) / 2 = ${mid}，比较 a[${mid}] = ${a[mid]} 与 target = ${s.target}` };
        if (a[mid] === s.target) {
          s.found = mid;
          s.mid = -1;
          s.line = L.found;
          yield { msg: `a[${mid}] = ${a[mid]} == target，找到了，下标 ${mid}` };
          return;
        }
        if (a[mid] < s.target) {
          lo = mid + 1;
          s.lo = lo;
          s.mid = -1;
          s.line = L.moveLo;
          yield { msg: `a[${mid}] = ${a[mid]} < ${s.target}：它和它左边的元素都小于 target → 排除 [${loBefore}, ${mid}] 这一半，lo = mid + 1 = ${lo}，区间缩成 [${lo}, ${hi}]` };
        } else {
          hi = mid - 1;
          s.hi = hi;
          s.mid = -1;
          s.line = L.moveHi;
          yield { msg: `a[${mid}] = ${a[mid]} > ${s.target}：它和它右边的元素都大于 target → 排除 [${mid}, ${hiBefore}] 这一半，hi = mid − 1 = ${hi}，区间缩成 [${lo}, ${hi}]` };
        }
      }
      s.found = -1;
      s.insert = lo;
      s.mid = -1;
      s.line = L.end;
      yield { msg: `lo = ${lo} > hi = ${hi}：区间为空，target 不在数组里；它应该插在下标 ${lo}` };
    }
  },
  lower: boundAlgo(false),
  upper: boundAlgo(true)
};

/** 左 / 右边界共用一套骨架（左闭右开区间），只有“什么时候往右走”不同。 */
function boundAlgo(isUpper) {
  const condition = isUpper ? "a[mid] <= target" : "a[mid] < target";
  const what = isUpper ? "第一个 > target 的位置" : "第一个 ≥ target 的位置";
  const code = BOUND_CODE(condition, isUpper ? "mid 还不满足条件，但答案可能在它或更左" : "mid 满足条件，但更左边可能还有");
  const L = codeMap(code, { init: "lo = 0, hi = n", loop: "while lo < hi", mid: "mid = lo", cond: `if ${condition}`, moveLo: "lo = mid + 1", moveHi: "hi = mid", end: "return lo" });
  return {
    label: `找${what}`,
    code,
    lines: L,
    // 左闭右开 [lo, hi)：hi 是“第一个还没确定的位置”，所以区间长度是 hi − lo
    size: (s) => s.hi - s.lo,
    outside: (idx, s) => idx < s.lo || idx >= s.hi,
    *run(s) {
      const a = s.a;
      let lo = 0;
      let hi = a.length;
      s.lo = lo;
      s.hi = hi;
      s.mid = -1;
      s.line = L.init;
      yield { msg: `初始区间 [${lo}, ${hi})：${what}若存在，下标一定在这 ${hi - lo} 个位置里` };
      while (lo < hi) {
        const mid = lo + ((hi - lo) >> 1);
        s.mid = mid;
        s.compares++;
        s.line = L.mid;
        yield { msg: `取中点 mid = lo + (hi − lo) / 2 = ${mid}，比较 a[${mid}] = ${a[mid]} 与 target = ${s.target}` };
        // lower：a[mid] < target 才往右；upper：a[mid] <= target 就往右
        const goRight = isUpper ? a[mid] <= s.target : a[mid] < s.target;
        if (goRight) {
          lo = mid + 1;
          s.lo = lo;
          s.mid = -1;
          s.line = L.moveLo;
          yield { msg: `a[${mid}] = ${a[mid]} ${isUpper ? "≤" : "<"} ${s.target}：${what}不可能是 mid 或更左 → lo = mid + 1 = ${lo}，区间缩成 [${lo}, ${hi})` };
        } else {
          hi = mid;
          s.hi = hi;
          s.mid = -1;
          s.line = L.moveHi;
          yield { msg: `a[${mid}] = ${a[mid]} ${isUpper ? ">" : "≥"} ${s.target}：mid 已经满足条件，但更左边可能还有 → hi = mid = ${mid}（mid 留在区间里），区间缩成 [${lo}, ${hi})` };
        }
      }
      s.found = -1;
      s.insert = lo;
      s.mid = -1;
      s.line = L.end;
      yield {
        msg:
          lo < a.length
            ? `lo == hi == ${lo}：${what}就是下标 ${lo}（a[${lo}] = ${a[lo]}）`
            : `lo == hi == ${lo} == n：数组里没有 ${what}`
      };
    }
  };
}

// ---------------------------------------------------------------- 状态与步进

const state = {
  a: [3, 7, 11, 15, 19, 23, 27, 31, 35, 39, 43, 43, 43, 47, 51, 55, 59],
  target: 43,
  mode: "any",
  gen: null,
  done: false,
  error: "",
  lo: 0,
  hi: 16,
  mid: -1,
  found: -1,
  insert: -1,
  compares: 0,
  line: -1,
  log: []
};

let activeUi = null;

function start() {
  const s = state;
  s.gen = ALGOS[s.mode].run(s);
  s.done = false;
  s.lo = 0;
  s.hi = s.mode === "any" ? s.a.length - 1 : s.a.length;
  s.mid = -1;
  s.found = -1;
  s.insert = -1;
  s.compares = 0;
  s.line = -1;
  s.log = [`在 ${s.a.length} 个升序元素里${ALGOS[s.mode].label}：target = ${s.target}`];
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
    s.line = -1;
    return;
  }
  if (next.value.msg) s.log.push(next.value.msg);
}

const MACHINE = {
  reset: restart,
  step: () => {
    step();
    activeUi.rerender();
  },
  isDone: () => state.done
};

function resultText(s) {
  if (s.mode === "any") return s.found >= 0 ? `找到，下标 ${s.found}` : "没找到";
  return `下标 ${s.insert}`;
}

function explainText(s) {
  if (s.done) {
    if (s.mode === "any") {
      return s.found >= 0
        ? `<b>找到了</b>：a[${s.found}] = ${s.a[s.found]}，一共比较了 ${s.compares} 次。数组有 17 个元素，log₂ 17 ≈ 4.1，所以最多只要 5 次比较；线性查找平均要 9 次左右。`
        : `<b>没找到</b>：区间被缩到空，一共比较了 ${s.compares} 次。<b>lo 就是插入点</b>——把 target 插到下标 ${s.insert}，数组仍然有序。Arrays.binarySearch 找不到时返回的负数是 −(插入点) − 1，从中就能还原出插入点。`;
    }
    return `<b>结束</b>：lo 与 hi 相遇在下标 ${s.insert}，一共比较了 ${s.compares} 次。找边界时把 mid 留在区间里（hi = mid 而不是 mid − 1），所以循环结束时 lo 正好是答案，不会漏掉。`;
  }
  const bracket = s.mode === "any" ? "]" : ")";
  return `${esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">不变量：答案一定在当前的 [lo, hi${bracket} 里；每比较一次，区间长度至少减半。</span>`;
}

start();
