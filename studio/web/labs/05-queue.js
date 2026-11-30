// 实验室 05：环形队列与单调队列
// 模式一：容量 5 的环形队列，看 head / tail 两个指针怎么绕圈、为什么要牺牲一个槽位；模式二：单调队列求滑动窗口最大值。
DsaLabs.register("queue", {
  lesson: "05",
  title: "队列：环形数组与单调队列",
  shortTitle: "环形队列与单调队列",
  sketch: { src: "assets/dsa-learning-illustrations/05-circular-queue.png", caption: "小黑手绘：头尾指针绕着圈追着跑" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const isRing = s.mode === "ring";
    // 环形队列：size 由两个指针推算；牺牲一个槽位来区分“空”和“满”
    const size = isRing ? (s.tail - s.head + s.cap) % s.cap : 0;
    const full = isRing && (s.tail + 1) % s.cap === s.head;
    const items = [];

    let stage;
    if (isRing) {
      for (let k = 0; k < size; k++) items.push(s.data[(s.head + k) % s.cap]);
      stage =
        ui.panel("底层数组（长度 = 容量 = 5；指针上的数字是它所在的数组下标）", ui.cells(s.data, {
          compact: true,
          marks: { head: s.head, tail: s.tail },
          text: (v) => v,
          cls: (v, i) => (v === "" ? "is-empty" : "")
        })) +
        ui.panel(
          "逻辑上队列里的元素（队头 → 队尾）",
          items.length ? ui.cells(items, { compact: true, idx: false }) : '<div class="muted" style="margin:8px 0">（空队列）</div>'
        ) +
        ui.panel("每一步在做什么", ui.log(s.log, 6));
    } else {
      const lo = Math.max(0, s.i - s.k + 1);
      stage =
        ui.panel("数组（高亮的是当前窗口；窗口还没满时从下标 0 开始）", ui.cells(s.nums, {
          compact: true,
          marks: s.done ? {} : { lo, hi: s.i },
          cls: (v, i) => (!s.done && i >= lo && i <= s.i ? "is-active" : "")
        })) +
        ui.split(
          ui.panel(
            "单调队列（存下标；对应的值从队首到队尾单调递减）",
            s.dq.length
              ? ui.cells(s.dq, { compact: true, text: (j) => `下标${j}`, idx: (t) => `值 ${s.nums[s.dq[t]]}` }) +
                  `<div class="muted" style="margin-top:6px">值：${s.dq.map((j) => s.nums[j]).join(" → ")}</div>`
              : '<div class="muted" style="margin:8px 0">（空）</div>'
          ),
          ui.panel("每一步在做什么", ui.log(s.log, 7)),
          "1fr"
        ) +
        ui.panel("每个窗口的最大值（队首就是答案）", s.result.length ? ui.cells(s.result, { compact: true, idx: false }) : '<div class="muted" style="margin:8px 0">窗口还没满</div>');
    }

    container.innerHTML = ui.card(
      isRing ? "环形队列：两个指针绕着圈走" : "滑动窗口最大值：单调队列",
      isRing
        ? "入队写进 <code>data[tail]</code> 再让 tail 前进，出队取走 <code>data[head]</code> 再让 head 前进；到末尾就<b>回绕</b>到 0。容量 5 的数组最多只存 <b>4</b> 个元素。"
        : "窗口向右滑动时：滑出窗口的下标从<b>队首</b>移除；比新元素小（或相等）的下标不可能是以后的最大值，从<b>队尾</b>移除。于是队首永远是当前窗口的最大值。",
      ui.fields(
        ui.select(
          "qu-mode",
          [
            { value: "ring", label: "环形队列" },
            { value: "window", label: "滑动窗口最大值（单调队列）" }
          ],
          s.mode,
          "模式"
        )
      ) +
      (isRing
        ? ui.controls([
            { id: "qu-enqueue", label: "入队", cls: "btn-primary", disabled: full },
            { id: "qu-dequeue", label: "出队", cls: "btn-warn", disabled: size === 0 },
            { id: "qu-reset", label: "↺ 重置", cls: "btn-ghost" }
          ])
        : ui.stepperBar(s.done)) +
        ui.stats(
          isRing
            ? [
                { label: "size", value: size },
                { label: "head", value: s.head },
                { label: "tail", value: s.tail },
                { label: "状态", value: full ? "满" : size === 0 ? "空" : "可入队可出队" }
              ]
            : [
                { label: "处理到下标", value: s.done ? "—" : s.i },
                { label: "队列长度", value: s.dq.length },
                { label: "已输出", value: s.result.length + " / " + (s.nums.length - s.k + 1) }
              ]
        ) +
        stage +
        ui.explain(explainText(s), s.tone) +
        (isRing
          ? `<div class="qu-result" data-size="${size}" data-head="${s.head}" data-tail="${s.tail}" data-items="${items.join(",")}"></div>`
          : `<div class="qu-result" data-result="${s.result.join(",")}" data-done="${s.done}"></div>`)
    );

    ui.on(container, "qu-mode", "change", (el) => {
      s.mode = el.value;
      restart();
    });
    if (isRing) {
      ui.bind(container, {
        "qu-enqueue": () => {
          enqueue();
          ui.rerender();
        },
        "qu-dequeue": () => {
          dequeue();
          ui.rerender();
        },
        "qu-reset": () => {
          resetRing();
          ui.rerender();
        }
      });
    } else {
      ui.bindStepper(container, MACHINE);
    }
  }
});

const esc = (text) => DsaLabs.ui.esc(text);

// ---------------------------------------------------------------- 环形队列（交互型）

const CAP = 5;
const VALUES = ["a", "b", "c", "d", "e", "f", "g", "h"];
function resetRing() {
  const s = state;
  Object.assign(s, { head: 0, tail: 0, data: ["", "", "", "", ""], next: 0 });
  s.log = ["空队列：head == tail == 0。点「入队」放第一个元素。"];
  s.tone = "";
  s.message = "队空的判定是 <code>head == tail</code>。那怎么判断队满？接着往下看。";
}

function enqueue() {
  const s = state;
  if ((s.tail + 1) % CAP === s.head) {
    // 按钮已经禁用，这里是双保险
    s.message = "队满，不能入队。";
    s.tone = "danger";
    return;
  }
  const value = VALUES[s.next % VALUES.length];
  s.next++;
  s.data[s.tail] = value;
  const newTail = (s.tail + 1) % CAP;
  const wrapped = s.tail === CAP - 1; // 从最后一个下标走到 0，就是“回绕”
  s.log.push(`入队 ${value}：写到 data[${s.tail}]，tail = (${s.tail} + 1) % 5 = ${newTail}${wrapped ? "（回绕！）" : ""}`);
  s.tail = newTail;
  const full = (s.tail + 1) % CAP === s.head;
  s.tone = full ? "danger" : "";
  s.message = full
    ? `入队 ${value} 后 <b>队满</b>：<code>(tail + 1) % capacity == head</code>（(${s.tail} + 1) % 5 = ${s.head}）。数组其实还剩 1 个空位，故意不用——否则 head == tail 就分不清是“空”还是“满”。`
    : `入队 ${value}：写在 tail 的位置，tail 向前走一格${wrapped ? "，走到末尾<b>回绕</b>回 0" : ""}。O(1)，不用搬任何元素。`;
}

function dequeue() {
  const s = state;
  if (s.head === s.tail) {
    s.message = "队空，不能出队。";
    s.tone = "danger";
    return;
  }
  const value = s.data[s.head];
  s.data[s.head] = "";
  const newHead = (s.head + 1) % CAP;
  s.log.push(`出队 ${value}：取走 data[${s.head}]，head = (${s.head} + 1) % 5 = ${newHead}`);
  s.head = newHead;
  s.tone = "";
  s.message = `出队 ${value}：取走 head 位置的元素，head 向前走一格。它原来的格子空出来了，入队追上来时会再用它。O(1)。`;
}

// ---------------------------------------------------------------- 滑动窗口最大值（步进型）

function* windowSteps(s) {
  for (let i = 0; i < s.nums.length; i++) {
    s.i = i;
    // 1) 队首的下标已经滑出窗口
    if (s.dq.length > 0 && s.dq[0] <= i - s.k) {
      const j = s.dq.shift();
      yield { msg: `i = ${i}：下标 ${j} 已经在窗口 [${i - s.k + 1}, ${i}] 左边 → 从队首移除` };
    }
    // 2) 队尾那些不大于新元素的下标，以后都不可能成为最大值
    while (s.dq.length > 0 && s.nums[s.dq[s.dq.length - 1]] <= s.nums[i]) {
      const j = s.dq.pop();
      yield { msg: `i = ${i}：nums[${j}] = ${s.nums[j]} ≤ nums[${i}] = ${s.nums[i]}，下标 ${j} 不可能再是最大值 → 从队尾移除` };
    }
    // 3) 新下标入队尾
    s.dq.push(i);
    yield { msg: `i = ${i}：把下标 ${i} 放到队尾。现在队列里的值：${s.dq.map((k) => s.nums[k]).join(" → ")}` };
    // 4) 窗口形成后，队首就是最大值
    if (i >= s.k - 1) {
      const best = s.dq[0];
      s.result.push(s.nums[best]);
      yield { msg: `窗口 [${i - s.k + 1}, ${i}] 已形成：最大值是 nums[${best}] = ${s.nums[best]}（队首）`, final: i === s.nums.length - 1 };
    }
  }
}

// ---------------------------------------------------------------- 状态与步进

const state = {
  mode: "ring",
  // 环形队列
  cap: CAP,
  head: 0,
  tail: 0,
  data: ["", "", "", "", ""],
  next: 0,
  message: "",
  tone: "",
  // 单调队列
  nums: [1, 3, -1, -3, 5, 3, 6, 7],
  k: 3,
  dq: [],
  result: [],
  i: 0,
  // 公共
  gen: null,
  done: false,
  log: []
};

let activeUi = null;

function start() {
  const s = state;
  s.done = false;
  s.log = [];
  if (s.mode === "ring") {
    resetRing();
  } else {
    s.dq = [];
    s.result = [];
    s.i = 0;
    s.tone = "";
    s.message = "";
    s.log = [`nums = [${s.nums.join(", ")}]，窗口大小 k = ${s.k}`];
    s.gen = windowSteps(s);
  }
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
  s.log.push(next.value.msg);
  if (next.value.final) {
    s.done = true;
    s.tone = "success";
    s.message = `<b>完成。</b>每个下标最多入队一次、出队一次，所以总代价是 O(n)，而不是 O(n·k)。结果是 [${s.result.join(", ")}]。`;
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

function explainText(s) {
  if (s.mode === "window") {
    if (s.done) return s.message;
    return `${esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">队列里存下标而不是值，才能判断“有没有滑出窗口”。</span>`;
  }
  return s.message;
}

start();
