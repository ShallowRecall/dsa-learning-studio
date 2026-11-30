// 实验室 07：递归调用栈
// 单步展开朴素递归 fib(n)：每一次调用压入一个栈帧，每一次返回弹出栈帧；直观看到“调用次数是指数级”。
DsaLabs.register("recurse", {
  lesson: "07",
  title: "递归调用栈：fib(n) 是怎样一步步展开的",
  shortTitle: "递归调用栈",
  sketch: { src: "assets/dsa-learning-illustrations/07-recursion-tree.png", caption: "小黑手绘：递归树与越叠越高的调用栈" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const done = state.done;

    container.innerHTML = ui.card(
      "递归调用栈：fib(n) 的一步步展开",
      "点「单步」：每次<b>调用</b>压入一个栈帧，每次<b>返回</b>弹出栈帧。留意“调用次数”——n 才到 5，就已经调用 15 次了。",
      ui.fields(
        ui.select(
          "rc-n",
          [3, 4, 5, 6].map((n) => ({ value: String(n), label: `fib(${n})` })),
          String(state.n),
          "计算"
        )
      ) +
        ui.stepperBar(done) +
        ui.stats([
          { label: "调用次数", value: state.calls },
          { label: "返回次数", value: state.returns },
          { label: "当前深度", value: state.frames.length },
          { label: "最大深度", value: state.maxDepth }
        ]) +
        ui.split(
          ui.panel("伪代码", ui.code(CODE, state.line)),
          ui.panel("调用栈（最上面是栈顶）", ui.frames(framesForView())),
          "330px"
        ) +
        ui.panel("每一步在做什么", ui.log(state.log, 6)) +
        ui.explain(explainText(), state.done ? "success" : "") +
        `<div class="rc-result" data-calls="${state.calls}" data-max-depth="${state.maxDepth}" data-value="${state.done ? state.value : ""}" data-depth="${state.frames.length}"></div>`
    );

    ui.on(container, "rc-n", "change", (el) => {
      state.n = Number(el.value);
      restart();
    });
    ui.bindStepper(container, MACHINE);
  }
});

// ---------------------------------------------------------------- 伪代码

const CODE = [
  "fib(n):", // 0
  "    if n <= 1: return n", // 1
  "    left = fib(n - 1)", // 2
  "    right = fib(n - 2)", // 3
  "    return left + right" // 4
];
const LINES = DsaLabs.ui.codeMap(CODE, {
  base: "if n <= 1",
  left: "left = fib(n - 1)",
  right: "right = fib(n - 2)",
  ret: "return left + right"
});
const esc = (text) => DsaLabs.ui.esc(text);

// ---------------------------------------------------------------- 状态

const state = {
  n: 5,
  gen: null,
  done: false,
  value: 0,
  frames: [], // 栈：最后一个元素是栈顶
  calls: 0,
  returns: 0,
  maxDepth: 0,
  line: -1,
  log: [],
  lastEvent: "" // "call" | "return"
};

let activeUi = null;

/** 朴素递归 fib，写成生成器：调用前 yield 一次 call，返回前 yield 一次 return。via 说明这次调用来自哪一行。 */
function* fib(n, via) {
  yield { op: "call", n, via };
  if (n <= 1) {
    yield { op: "return", n, value: n, base: true };
    return n;
  }
  const left = yield* fib(n - 1, "left");
  const right = yield* fib(n - 2, "right");
  const value = left + right;
  yield { op: "return", n, value, base: false, left, right };
  return value;
}

function start() {
  state.gen = fib(state.n, "start");
  state.done = false;
  state.value = 0;
  state.frames = [];
  state.calls = 0;
  state.returns = 0;
  state.maxDepth = 0;
  state.line = -1;
  state.log = [`开始计算 fib(${state.n})`];
  state.lastEvent = "";
}

function restart() {
  start();
  if (activeUi) activeUi.rerender();
}

function step() {
  if (state.done) return;
  const next = state.gen.next();
  if (next.done) {
    state.done = true;
    state.value = next.value;
    state.line = -1;
    state.lastEvent = "";
    state.log.push(`fib(${state.n}) = ${next.value}，栈已清空`);
    return;
  }
  apply(next.value);
}

/** 把一步事件作用到状态上。 */
function apply(ev) {
  state.lastEvent = ev.op;
  if (ev.op === "call") {
    state.frames.push({ n: ev.n });
    state.calls++;
    state.maxDepth = Math.max(state.maxDepth, state.frames.length);
    state.line = ev.via === "left" ? LINES.left : ev.via === "right" ? LINES.right : -1;
    state.log.push(
      ev.n <= 1
        ? `调用 fib(${ev.n})：基准情形，直接返回 ${ev.n}`
        : `调用 fib(${ev.n})：要先算 fib(${ev.n - 1}) 和 fib(${ev.n - 2})`
    );
    return;
  }
  // return
  state.frames.pop();
  state.returns++;
  state.line = ev.base ? LINES.base : LINES.ret;
  state.log.push(ev.base ? `fib(${ev.n}) 返回 ${ev.value}（基准情形）` : `fib(${ev.n}) 返回 ${ev.value}（= ${ev.left} + ${ev.right}）`);
}

function explainText() {
  if (state.done) {
    return `fib(${state.n}) = ${state.value}：一共调用了 <b>${state.calls}</b> 次，最多同时压着 ${state.maxDepth} 个栈帧。n 每加 1，调用次数大约涨 1.6 倍——这是指数级。<b>把算过的结果记下来（记忆化），每个子问题只算一次，就只需要 n + 1 次调用。</b>`;
  }
  const last = esc(state.log[state.log.length - 1]);
  if (state.lastEvent === "call") {
    return `${last}<br/>栈加深到 ${state.frames.length} 层：每进入一次函数调用，JVM 就压入一个栈帧，保存参数和局部变量。`;
  }
  return `${last}<br/>栈帧弹出，深度回到 ${state.frames.length}：返回值交给下一层继续计算。`;
}

// ui.frames 把数组第 0 项画在最上面，所以把栈倒过来传：栈顶在前
function framesForView() {
  const top = state.frames.length - 1;
  return state.frames
    .map((frame, idx) => ({
      title: `fib(${frame.n})`,
      body: frame.n <= 1 ? "n ≤ 1：基准情形" : `等待 fib(${frame.n - 1}) + fib(${frame.n - 2})`,
      cls: idx === top ? (state.lastEvent === "call" ? "is-active is-new" : "is-active") : ""
    }))
    .reverse();
}

const MACHINE = {
  reset: restart,
  step: () => {
    step();
    activeUi.rerender();
  },
  isDone: () => state.done
};

start();
