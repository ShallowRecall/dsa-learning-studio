// 实验室 03：链表反转与快慢指针
// 模式一：迭代反转——看每个节点的箭头怎样一根根掉头；模式二：快慢指针找中点。
DsaLabs.register("list", {
  lesson: "03",
  title: "链表：反转与快慢指针",
  shortTitle: "链表反转",
  sketch: { src: "assets/dsa-learning-illustrations/03-linked-list-reverse.png", caption: "小黑手绘：反转链表 = 让每个箭头掉个头" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const isReverse = s.mode === "reverse";

    container.innerHTML = ui.card(
      isReverse ? "迭代反转链表：三个指针走一遍" : "快慢指针找中点",
      isReverse
        ? "节点不动，动的是箭头。<code>prev</code>、<code>curr</code>、<code>next</code> 三个指针从左往右走：每走一步，就把 <code>curr</code> 的箭头掉转头指向 <code>prev</code>。"
        : "<code>slow</code> 每次走一步，<code>fast</code> 每次走两步。fast 到达尾部时，slow 正好在中间：一次遍历、O(1) 额外空间。",
      ui.fields(
        ui.select(
          "li-mode",
          [
            { value: "reverse", label: "迭代反转" },
            { value: "middle", label: "快慢指针找中点" }
          ],
          s.mode,
          "模式"
        )
      ) +
        ui.stepperBar(s.done) +
        ui.stats(
          isReverse
            ? [
                { label: "已掉头的箭头", value: s.turned },
                { label: "curr", value: nodeText(s.curr) },
                { label: "已反转部分（从 prev 出发）", value: walkText(s, s.prev) },
                { label: "未反转部分（从 curr 出发）", value: walkText(s, s.curr) }
              ]
            : [
                { label: "slow", value: nodeText(s.slow) },
                { label: "fast", value: nodeText(s.fast) },
                { label: "步数", value: s.steps },
                { label: "中点", value: s.done ? nodeText(s.slow) : "—" }
              ]
        ) +
        ui.panel(isReverse ? "链表（箭头 = next 指针；节点下方的数字是它的值）" : "链表（slow 一次一步，fast 一次两步）", drawList(ui, s, isReverse)) +
        ui.split(
          ui.panel("伪代码", ui.code(isReverse ? REVERSE_CODE : MIDDLE_CODE, s.line)),
          ui.panel("每一步在做什么", ui.log(s.log, 7)),
          "360px"
        ) +
        ui.explain(explainText(s), s.done ? "success" : "") +
        `<div class="li-result" data-order="${walk(s).join(",")}" data-mid="${s.mode === "middle" && s.done ? valueOf(s, s.slow) : ""}" data-done="${s.done}"></div>`
    );

    ui.on(container, "li-mode", "change", (el) => {
      s.mode = el.value;
      restart();
    });
    ui.bindStepper(container, MACHINE);
  }
});

const esc = (text) => DsaLabs.ui.esc(text);
const VALUES = [1, 2, 3, 4, 5, 6];
const X0 = 100;
const GAP = 200;
const Y = 120;
const R = 26;

const REVERSE_CODE = [
  "prev = null", // 0
  "curr = head", // 1
  "while curr != null:", // 2
  "    next = curr.next", // 3
  "    curr.next = prev", // 4  ← 掉头
  "    prev = curr", // 5
  "    curr = next", // 6
  "head = prev" // 7
];
const REVERSE_LINES = DsaLabs.ui.codeMap(REVERSE_CODE, { init: "prev = null", cond: "while curr", next: "next = curr.next", turn: "curr.next = prev", prev: "prev = curr", curr: "curr = next", end: "head = prev" });

const MIDDLE_CODE = ["slow = head", "fast = head", "while fast != null && fast.next != null:", "    slow = slow.next", "    fast = fast.next.next", "return slow   # 中点"];
const MIDDLE_LINES = DsaLabs.ui.codeMap(MIDDLE_CODE, { init: "slow = head", cond: "while fast", slow: "slow = slow.next", fast: "fast = fast.next.next", end: "return slow" });

// ---------------------------------------------------------------- 两个算法（生成器）

function* reverseSteps(s) {
  let prev = -1;
  let curr = 0;
  s.prev = prev;
  s.curr = curr;
  s.next = -1;
  s.line = REVERSE_LINES.init;
  yield { msg: "准备：prev = null，curr = head（节点 1）" };
  while (curr !== -1) {
    const next = s.link[curr];
    s.next = next;
    s.line = REVERSE_LINES.next;
    yield { msg: `记住 next = curr.next${next === -1 ? "（已经是 null）" : `（节点 ${VALUES[next]}）`}——等会儿 curr 要用它继续往前走` };
    s.link[curr] = prev;
    s.turned++;
    s.line = REVERSE_LINES.turn;
    yield { msg: `掉头：curr.next = prev${prev === -1 ? "（null）" : `（节点 ${VALUES[prev]}）`}：节点 ${VALUES[curr]} 的箭头改为指向左边` };
    prev = curr;
    curr = next;
    s.prev = prev;
    s.curr = curr;
    s.line = REVERSE_LINES.curr;
    yield { msg: `前进：prev = curr，curr = next${curr === -1 ? "（null，循环将结束）" : `（节点 ${VALUES[curr]}）`}` };
  }
  s.head = prev;
  s.line = REVERSE_LINES.end;
  yield { msg: `循环结束：curr 为 null，prev 停在原来的尾节点 ${VALUES[prev]} 上。head = prev，反转完成`, final: true };
}

function* middleSteps(s) {
  s.slow = 0;
  s.fast = 0;
  s.steps = 0;
  s.line = MIDDLE_LINES.init;
  yield { msg: "准备：slow、fast 都从 head（节点 1）出发" };
  while (s.fast !== -1 && s.link[s.fast] !== -1) {
    s.line = MIDDLE_LINES.cond;
    yield { msg: `fast 在节点 ${VALUES[s.fast]}：它不是 null，且它的 next 也不是 null → 还能再走两步` };
    s.slow = s.link[s.slow];
    s.fast = s.link[s.link[s.fast]];
    s.steps++;
    s.line = MIDDLE_LINES.fast;
    yield { msg: `slow 走一步到节点 ${VALUES[s.slow]}；fast 走两步到${s.fast === -1 ? " null（走出了链表）" : `节点 ${VALUES[s.fast]}`}` };
  }
  s.line = MIDDLE_LINES.end;
  yield { msg: `fast ${s.fast === -1 ? "已经走出链表" : `停在尾节点 ${VALUES[s.fast]}`}：循环结束，slow 在节点 ${VALUES[s.slow]}——偶数个节点时它正好是后一半的第一个`, final: true };
}

// ---------------------------------------------------------------- 状态与步进

const state = {
  mode: "reverse",
  link: [1, 2, 3, 4, 5, -1], // link[i] = 节点 i 的 next（-1 表示 null）
  head: 0,
  prev: -1,
  curr: 0,
  next: -1,
  turned: 0,
  slow: 0,
  fast: 0,
  steps: 0,
  gen: null,
  done: false,
  line: -1,
  log: []
};

let activeUi = null;

function start() {
  const s = state;
  s.link = [1, 2, 3, 4, 5, -1];
  s.head = 0;
  s.prev = -1;
  s.curr = 0;
  s.next = -1;
  s.turned = 0;
  s.slow = 0;
  s.fast = 0;
  s.steps = 0;
  s.done = false;
  s.line = -1;
  s.log = [s.mode === "reverse" ? "链表：1 → 2 → 3 → 4 → 5 → 6 → null" : "链表：1 → 2 → 3 → 4 → 5 → 6 → null（6 个节点）"];
  s.gen = s.mode === "reverse" ? reverseSteps(s) : middleSteps(s);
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

// ---------------------------------------------------------------- 画图与文字

function nodeText(index) {
  return index === -1 ? "null" : `节点 ${VALUES[index]}`;
}

function valueOf(s, index) {
  return index === -1 ? "" : String(VALUES[index]);
}

/** 从 head 出发沿 next 走一遍，得到链表当前的值序列。 */
function walk(s) {
  return walkFrom(s, s.head);
}

function walkFrom(s, start) {
  const out = [];
  let cur = start;
  let guard = 0;
  while (cur !== -1 && guard++ < 20) {
    out.push(VALUES[cur]);
    cur = s.link[cur];
  }
  return out;
}

function orderText(s) {
  return walkText(s, s.head);
}

function walkText(s, start) {
  const seq = walkFrom(s, start);
  return seq.length ? seq.join(" → ") + " → null" : "null";
}

/** 画链表：节点位置固定，箭头方向由 link 决定；prev / curr / next（或 slow / fast）标在节点上方。 */
function drawList(ui, s, isReverse) {
  const W = X0 * 2 + GAP * (VALUES.length - 1);
  const H = 215;
  let inner = "";
  // 1) 箭头：相邻节点之间的直线箭头，方向看 link
  for (let i = 0; i < VALUES.length; i++) {
    const j = s.link[i];
    if (j === -1) continue;
    const x1 = X0 + i * GAP;
    const x2 = X0 + j * GAP;
    const active = isReverse && i === s.curr;
    inner += ui.arrow(x1, Y, x2, Y, { r1: R, r2: R + 4, cls: active ? "is-active" : j < i ? "is-path" : "" });
  }
  // 2) null 标记：节点 0 的 null 在左边，其他节点的 null 在右边
  for (let i = 0; i < VALUES.length; i++) {
    if (s.link[i] !== -1) continue;
    const x = X0 + i * GAP;
    const left = i === 0;
    // 指向 null 的小线段：不是 next 指针，单独一类，不与箭头混淆
    inner += `<line class="li-null" style="stroke:var(--muted-foreground);stroke-width:1.8;stroke-dasharray:4 3" x1="${x + (left ? -R : R)}" y1="${Y}" x2="${x + (left ? -R - 34 : R + 34)}" y2="${Y}"></line>`;
    inner += `<text class="dsa-edge-label" x="${x + (left ? -R - 58 : R + 58)}" y="${Y + 5}">null</text>`;
  }
  // 3) 节点
  for (let i = 0; i < VALUES.length; i++) {
    let stateCls = "";
    if (isReverse) {
      // 反转：prev 已处理完（绿）、curr 正在处理（蓝）、next 待处理（黄）
      if (i === s.prev) stateCls = "is-done";
      if (i === s.curr) stateCls = "is-active";
      if (i === s.next && i !== s.curr) stateCls = "is-frontier";
    } else if (s.done) {
      if (i === s.slow) stateCls = "is-found";
    } else {
      if (i === s.slow) stateCls = "is-done";
      if (i === s.fast) stateCls = "is-active";
    }
    if (isReverse && s.done) stateCls = "is-path";
    inner += ui.node(X0 + i * GAP, Y, String(VALUES[i]), stateCls, R);
  }
  // 4) 指针名字：写在对应节点上方
  const label = (index, name, dy) => {
    if (index === -1 || index === undefined) return "";
    return `<text class="dsa-edge-label" x="${X0 + index * GAP}" y="${Y - R - 16 - dy}" style="font-size:14px">${name}</text>`;
  };
  if (!s.done) {
    if (isReverse) {
      inner += label(s.prev, "prev", 0) + label(s.curr, "curr", 0) + label(s.next, "next", 0);
    } else {
      inner += label(s.slow, "slow", 0) + label(s.fast, "fast", s.slow === s.fast ? 20 : 0);
    }
  }
  // 5) head：写在节点下方，用一条短箭头指上去
  if (s.head !== -1) {
    const x = X0 + s.head * GAP;
    inner += `<text class="dsa-edge-label" x="${x}" y="${Y + R + 52}" style="font-size:15px;fill:var(--dsa-accent)">head</text>`;
    inner += `<line class="dsa-edge is-active" x1="${x}" y1="${Y + R + 34}" x2="${x}" y2="${Y + R + 8}"></line>`;
    inner += `<polygon class="dsa-arrow is-active" points="${x},${Y + R + 4} ${x - 5},${Y + R + 14} ${x + 5},${Y + R + 14}"></polygon>`;
  }
  return ui.svg(W, H, inner, "li-svg");
}

function explainText(s) {
  if (s.done) {
    return s.mode === "reverse"
      ? `<b>反转完成。</b>只用了 prev、curr、next 三个变量（O(1) 额外空间），每个节点只访问一次（O(n) 时间）。新链表：${orderText(s)}。关键在于“先记住 next 再掉头”，否则一掉头就找不到后面的节点了。`
      : `<b>完成。</b>fast 走到尾时 slow 在节点 ${VALUES[s.slow]}。链表有 6 个节点，中点有两个（3 和 4），这里返回后一半的第一个：节点 ${VALUES[s.slow]}。只遍历了一遍，O(n) 时间、O(1) 空间。`;
  }
  return `${esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">${s.mode === "reverse" ? "注意箭头的方向：已经掉头的部分指向左边，还没处理的部分仍然指向右边。" : "fast 的速度是 slow 的两倍，所以 fast 走完全程时 slow 正好走了一半。"}</span>`;
}

start();
