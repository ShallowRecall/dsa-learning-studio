// 实验室 02：动态数组扩容
// 追加、插入、删除元素，看每一次要搬移多少个元素；切换扩容策略，看“均摊步数”是常数还是随 n 增长。
DsaLabs.register("array", {
  lesson: "02",
  title: "动态数组：搬移与扩容",
  shortTitle: "动态数组扩容",
  sketch: { src: "assets/dsa-learning-illustrations/02-dynamic-array-resize.png", caption: "小黑手绘：装满了就搬家——扩容的代价被后面的追加摊平" },

  render(container, ui) {
    const s = state;
    const size = s.items.length;

    // 底层数组：capacity 个格子，前 size 个有值，其余是空位
    const slots = Array.from({ length: s.capacity }, (_, i) => (i < size ? s.items[i] : ""));
    const cellsHtml = ui.cells(slots, {
      text: (v) => v,
      cls: (v, i) => (i >= size ? "is-empty" : s.moved.includes(i) ? "is-swap" : ""),
      idx: true
    });
    const insertOptions = Array.from({ length: size + 1 }, (_, i) => ({ value: String(i), label: `下标 ${i}${i === size ? "（尾部）" : ""}` }));
    const deleteOptions = Array.from({ length: size }, (_, i) => ({ value: String(i), label: `下标 ${i}` }));

    container.innerHTML = ui.card(
      "动态数组：每一次操作要搬移多少个元素？",
      "格子是底层数组（共 capacity 个），<b>空格子</b>是预留的容量。留意“上一步搬移”和“均摊”：切换扩容策略后再连续追加，结论完全不同。",
      ui.fields(
        ui.select(
          "ar-growth",
          [
            { value: "x2", label: "容量 ×2" },
            { value: "x1.5", label: "容量 ×1.5（ArrayList 的做法）" },
            { value: "plus1", label: "每次只加 1 格" }
          ],
          s.growth,
          "扩容策略"
        ) +
          ui.select("ar-insert-at", insertOptions, String(s.insertAt), "插入到") +
          ui.select("ar-delete-at", deleteOptions, String(s.deleteAt), "删除")
      ) +
        ui.controls([
          { id: "ar-append", label: "尾部追加", cls: "btn-primary" },
          { id: "ar-insert", label: "↑ 插入", cls: "btn-info" },
          { id: "ar-delete", label: "✕ 删除", cls: "btn-warn", disabled: size === 0 },
          { id: "ar-grow", label: "手动扩容", disabled: size === s.capacity },
          { id: "ar-reset", label: "↺ 重置", cls: "btn-ghost" }
        ]) +
        ui.stats([
          { label: "size", value: size },
          { label: "capacity", value: s.capacity },
          { label: "上一步搬移", value: s.lastMoves },
          { label: "累计搬移", value: s.totalMoves },
          { label: "追加次数", value: s.appendOps },
          { label: "追加均摊", value: s.appendOps ? (s.appendMoves / s.appendOps).toFixed(2) : "—" }
        ]) +
        ui.panel("底层数组（capacity 个格子）", cellsHtml) +
        ui.explain(s.message, s.tone) +
        `<div class="ar-result" data-size="${size}" data-capacity="${s.capacity}" data-moves="${s.lastMoves}" data-total="${s.totalMoves}" data-ops="${s.ops}" data-append-ops="${s.appendOps}" data-amortized="${s.appendOps ? (s.appendMoves / s.appendOps).toFixed(2) : ""}" data-items="${s.items.join(",")}"></div>`
    );

    ui.on(container, "ar-growth", "change", (el) => {
      s.growth = el.value;
      s.message = `扩容策略已切换为「${GROWTH_LABEL[s.growth]}」。它只影响<b>下一次</b>扩容：已有的 ${s.capacity} 个格子不变。`;
      s.tone = "";
      s.moved = [];
      ui.rerender();
    });
    ui.on(container, "ar-insert-at", "change", (el) => {
      s.insertAt = Number(el.value);
      ui.rerender();
    });
    ui.on(container, "ar-delete-at", "change", (el) => {
      s.deleteAt = Number(el.value);
      ui.rerender();
    });
    // 四个会改变数据的操作：做完都要重绘
    const act = (action) => () => {
      action();
      ui.rerender();
    };
    ui.bind(container, {
      "ar-append": act(() => {
        const value = nextValue();
        const copied = ensureCapacity();
        s.appendOps++;
        s.appendMoves += copied; // 均摊分析只针对“追加”：记下每次追加因扩容搬了多少
        s.items.push(value);
        s.moved = copied > 0 ? s.moved.concat([s.items.length - 1]) : [s.items.length - 1];
        finish(copied, copied > 0
          ? `装满了：先申请容量为 ${s.capacity} 的新数组，把 ${copied} 个元素搬过去，再把 ${value} 写在下标 ${s.items.length - 1}。这一次很贵（O(n)），但很久才来一次。`
          : `追加 ${value}：直接写进下标 ${s.items.length - 1}，一个元素都不用搬 → O(1)。`);
      }),
      "ar-insert": act(() => {
        const index = s.insertAt;
        const value = nextValue();
        const shift = s.items.length - index; // 从插入点开始的元素都要右移一格
        const copied = ensureCapacity();
        s.items.splice(index, 0, value);
        s.moved = s.moved.concat(range(index, s.items.length - 1));
        finish(copied + shift, `在下标 ${index} 插入 ${value}：从右往左把 ${shift} 个元素各右移一格${copied ? `，而且装满了要先搬 ${copied} 个元素去扩容` : ""} → O(n)。`);
      }),
      "ar-delete": act(() => {
        const index = s.deleteAt;
        const value = s.items[index];
        const shift = s.items.length - index - 1; // 被删位置右边的元素都要左移一格
        s.items.splice(index, 1);
        s.moved = range(index, s.items.length - 1);
        finish(shift, `删除下标 ${index} 的 ${value}：它右边的 ${shift} 个元素各左移一格补位 → O(n)。删尾部（下标 ${s.items.length}）才是 O(1)。`);
      }),
      "ar-grow": act(() => {
        const old = s.capacity; // 手动扩容只扩一次
        s.capacity = grownCapacity(old);
        s.moved = range(0, s.items.length - 1);
        finish(s.items.length, `手动扩容：容量 ${old} → ${s.capacity}，${s.items.length} 个元素全部搬到新数组（每个格子都是搬来的）。`);
      }),
      "ar-reset": () => {
        reset();
        ui.rerender();
      }
    });
  }
});

const GROWTH_LABEL = { x2: "容量 ×2", "x1.5": "容量 ×1.5", plus1: "每次只加 1 格" };

const range = (from, to) => Array.from({ length: Math.max(0, to - from + 1) }, (_, i) => from + i);

const INITIAL_ITEMS = [3, 1, 4, 1, 5, 9];
const NEXT_VALUES = [2, 6, 5, 3, 5, 8, 9, 7, 9, 3, 2, 3, 8, 4, 6, 2, 6, 4, 3, 3, 8, 3, 2, 7, 9];

const state = {
  items: INITIAL_ITEMS.slice(),
  capacity: 8,
  growth: "x2",
  next: 0,
  insertAt: 0,
  deleteAt: 0,
  lastMoves: 0,
  totalMoves: 0,
  ops: 0,
  appendMoves: 0,
  appendOps: 0,
  moved: [],
  message: "初始：6 个元素，容量 8。点「尾部追加」看它什么时候搬家。",
  tone: ""
};

function nextValue() {
  const value = NEXT_VALUES[state.next % NEXT_VALUES.length];
  state.next++;
  return value;
}

function grownCapacity(capacity) {
  const g = state.growth;
  return g === "x2" ? capacity * 2 : g === "x1.5" ? capacity + Math.ceil(capacity / 2) : capacity + 1;
}

/** 容量不够就扩容（可能扩多次），返回这次搬运的元素个数。ensureCapacity(n) 表示“强制腾出 n 个空位”。 */
function ensureCapacity(extra = 1) {
  const s = state;
  const before = s.capacity;
  let copied = 0;
  while (s.items.length + extra > s.capacity) {
    s.capacity = grownCapacity(s.capacity);
    copied += s.items.length; // 每扩容一次，现有元素全部搬一遍
  }
  s.moved = copied > 0 ? range(0, s.items.length - 1) : [];
  return copied;
}

/**
 * 一次操作做完：更新计数，并根据“追加”的累计数据切换说明的色调。
 * [原理] 均摊分析只针对一个操作（这里是追加）：插入、删除、手动扩容本来就是 O(n)，不能混进来算。
 */
function finish(moves, what) {
  const s = state;
  s.lastMoves = moves;
  s.totalMoves += moves;
  s.ops++;
  s.insertAt = 0;
  s.deleteAt = 0;
  s.tone = "";
  let tail = "";
  if (s.appendOps >= 6) {
    const amortized = s.appendMoves / s.appendOps;
    if (s.growth === "plus1" || amortized > 4) {
      s.tone = "danger";
      tail = `<br/><b>到现在追加了 ${s.appendOps} 次，其中因扩容累计搬移 ${s.appendMoves} 个元素，追加的均摊步数 = ${amortized.toFixed(2)}</b>——每次只多留 1 格，每次追加都得整体搬家，n 越大这个数字越大：追加是均摊 O(n)。`;
    } else {
      s.tone = "success";
      tail = `<br/><b>到现在追加了 ${s.appendOps} 次，其中因扩容累计搬移 ${s.appendMoves} 个元素，追加的均摊步数 = ${amortized.toFixed(2)}</b>——偶尔搬一次大的，被大量“不用搬”的追加摊平了：追加是均摊 O(1)。`;
    }
  }
  s.message = what + tail;
}

function reset() {
  const s = state;
  s.items = INITIAL_ITEMS.slice();
  s.capacity = 8;
  s.next = 0;
  s.insertAt = 0;
  s.deleteAt = 0;
  s.lastMoves = 0;
  s.totalMoves = 0;
  s.ops = 0;
  s.appendMoves = 0;
  s.appendOps = 0;
  s.moved = [];
  s.message = "已重置：6 个元素，容量 8。";
  s.tone = "";
}
