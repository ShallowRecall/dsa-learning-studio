// 实验室 18：LRU 缓存
// 每次 get / put：哈希表 O(1) 找到节点，双向链表 O(1) 把它挪到“最近使用”一端；容量满了淘汰“最久未使用”的那一端。
DsaLabs.register("lru", {
  lesson: "18",
  title: "LRU 缓存：哈希表 + 双向链表",
  shortTitle: "LRU 缓存",
  sketch: { src: "assets/dsa-learning-illustrations/18-lru.png", caption: "小黑手绘：哈希表找到节点，双向链表调整顺序" },

  render(container, ui) {
    const s = state;
    const keys = s.order; // 从最久未使用到最近使用

    // 哈希表：每个键一格，写 key → value
    const mapCells = Object.keys(s.map).map((key) => `${key}→${s.map[key]}`);
    const mapHtml = mapCells.length
      ? ui.cells(mapCells, {
          compact: true,
          idx: false,
          text: (v) => v,
          cls: (v) => (v.startsWith(String(s.focus) + "→") ? "is-active" : "")
        })
      : '<div class="muted" style="margin:8px 0">（空）</div>';

    // 双向链表：节点位置由它在 order 里的次序决定；两头是哨兵
    const W = 220 + 170 * s.capacity;
    const Y = 78;
    const xOf = (i) => 150 + i * 170; // order[i] 的横坐标
    let inner = "";
    for (let i = 0; i <= keys.length; i++) {
      const leftX = i === 0 ? 60 : xOf(i - 1) + 34;
      const rightX = i === keys.length ? W - 60 : xOf(i) - 34;
      // 双向：上下各画一根方向相反的箭头
      inner += ui.arrow(leftX, Y - 6, rightX, Y - 6, { r1: 0, r2: 0, cls: "is-dim" });
      inner += ui.arrow(rightX, Y + 8, leftX, Y + 8, { r1: 0, r2: 0, cls: "is-dim" });
    }
    inner += ui.node(60, Y, "head", "is-dim", 30);
    inner += ui.node(W - 60, Y, "tail", "is-dim", 30);
    keys.forEach((key, i) => {
      inner += ui.node(xOf(i), Y, `${key}|${s.map[key]}`, key === s.focus ? "is-active" : "", 34);
    });
    inner += `<text class="dsa-edge-label" x="60" y="${Y + 58}" style="fill:var(--red)">最久未使用（淘汰这一端）</text>`;
    inner += `<text class="dsa-edge-label" x="${W - 60}" y="${Y + 58}" style="fill:var(--green)">最近使用</text>`;

    const step = DEMO[s.demo];
    container.innerHTML = ui.card(
      "LRU 缓存：谁最近被用过，谁就留下",
      "容量 3。每次 <code>get</code> 或 <code>put</code> 都让那个键变成<b>最近使用</b>（挪到链表右端）；容量满了再放新键，就淘汰链表<b>左端</b>——最久没被用过的那个。",
      ui.fields(
        ui.textInput("lr-key", s.key, 4, "key") +
          ui.textInput("lr-value", s.value, 6, "value（仅 put 用）") +
          ui.controls([
            { id: "lr-put", label: "put(key, value)", cls: "btn-primary" },
            { id: "lr-get", label: "get(key)", cls: "btn-info" },
            {
              id: "lr-demo",
              label: step ? `演示第 ${s.demo + 1} 步：${step.label}` : "演示序列已执行完",
              disabled: !step
            },
            { id: "lr-reset", label: "↺ 重置", cls: "btn-ghost" }
          ])
      ) +
        ui.stats([
          { label: "大小", value: keys.length },
          { label: "容量", value: s.capacity },
          { label: "命中", value: s.hits },
          { label: "未命中", value: s.misses },
          { label: "淘汰", value: s.evictions }
        ]) +
        ui.panel("① 哈希表：key → value（O(1) 找到节点）", mapHtml) +
        ui.panel("② 双向链表：维护使用顺序（O(1) 摘下节点、接到另一端）", ui.svg(W, 160, inner, "lr-svg")) +
        ui.panel("每一步在做什么", ui.log(s.log, 6)) +
        ui.explain(s.message, s.tone) +
        `<div class="lr-result" data-keys="${keys.join(",")}" data-size="${keys.length}" data-evictions="${s.evictions}" data-hit="${s.hit}" data-hits="${s.hits}" data-misses="${s.misses}"></div>`
    );

    ui.on(container, "lr-key", "change", (el) => {
      s.key = el.value.trim();
    });
    ui.on(container, "lr-value", "change", (el) => {
      s.value = el.value.trim();
    });
    const validKey = () => {
      const key = Number(s.key);
      if (s.key !== "" && Number.isInteger(key)) return key;
      s.message = `key 必须是整数，“${s.key}” 不合法。`;
      s.tone = "danger";
      s.focus = null;
      s.hit = "";
      return null;
    };
    ui.bind(container, {
      "lr-put": () => {
        const key = validKey();
        if (key !== null) put(key, s.value === "" ? "?" : s.value);
        ui.rerender();
      },
      "lr-get": () => {
        const key = validKey();
        if (key !== null) get(key);
        ui.rerender();
      },
      "lr-demo": () => {
        const step = DEMO[s.demo];
        if (!step) return;
        s.key = String(step.key);
        s.value = step.value === undefined ? s.value : step.value;
        if (step.op === "put") put(step.key, step.value);
        else get(step.key);
        s.demo++;
        ui.rerender();
      },
      "lr-reset": () => {
        reset();
        ui.rerender();
      }
    });
  }
});

// 演示序列（LeetCode 146 的示例把容量设为 2；这里容量是 3，所以多放一个键来触发淘汰）
const DEMO = [
  { op: "put", key: 1, value: "a", label: "put(1, a)" },
  { op: "put", key: 2, value: "b", label: "put(2, b)" },
  { op: "get", key: 1, label: "get(1)" },
  { op: "put", key: 3, value: "c", label: "put(3, c)" },
  { op: "put", key: 4, value: "d", label: "put(4, d)" },
  { op: "get", key: 2, label: "get(2)" }
];

const state = {
  capacity: 3,
  map: {}, // key(string) → value
  order: [], // 从最久未使用到最近使用的 key（字符串）
  key: "1",
  value: "a",
  demo: 0,
  focus: null,
  hit: "",
  hits: 0,
  misses: 0,
  evictions: 0,
  message: "",
  tone: "",
  log: []
};

/** 把 key 挪到“最近使用”一端（链表右端）。 */
function touch(key) {
  const s = state;
  const i = s.order.indexOf(key);
  if (i >= 0) s.order.splice(i, 1); // 双向链表：摘下节点，O(1)
  s.order.push(key); // 接到 tail 前面，O(1)
}

function put(key, value) {
  const s = state;
  const k = String(key);
  s.focus = k;
  s.hit = "";
  const existed = Object.prototype.hasOwnProperty.call(s.map, k);
  s.map[k] = value;
  if (existed) {
    const position = s.order.indexOf(k);
    touch(k);
    s.log.push(`put(${key}, ${value})：键已存在 → 更新 value，并挪到最近使用`);
    s.message = `put(${key}, ${value})：哈希表里已经有 ${key}，直接更新 value；再把它从链表第 ${position + 1} 个位置摘下来，接到<b>最近使用</b>一端。两步都是 O(1)。`;
    s.tone = "success";
    return;
  }
  s.order.push(k);
  if (s.order.length > s.capacity) {
    const victim = s.order.shift(); // 淘汰链表左端
    delete s.map[victim];
    s.evictions++;
    s.log.push(`put(${key}, ${value})：容量已满 → 淘汰最久未使用的 ${victim}，再插入 ${key}`);
    s.message = `<b>淘汰！</b>put(${key}, ${value}) 时容量已满：链表<b>左端</b>的 ${victim} 最久没被用过，从哈希表和链表里一起删掉（节点里存着 key，就是为了这一步能反查哈希表），然后插入 ${key}。`;
    s.tone = "danger";
    return;
  }
  s.log.push(`put(${key}, ${value})：新键，放到最近使用一端`);
  s.message = `put(${key}, ${value})：新键。哈希表里加一项，链表右端（最近使用）挂上新节点。O(1)。`;
  s.tone = "";
}

function get(key) {
  const s = state;
  const k = String(key);
  s.focus = k;
  const existed = Object.prototype.hasOwnProperty.call(s.map, k);
  s.hit = existed;
  if (existed) {
    s.hits++;
    const position = s.order.indexOf(k);
    touch(k);
    s.log.push(`get(${key}) → ${s.map[k]}：命中，挪到最近使用`);
    s.message = `<b>命中。</b>get(${key}) 返回 ${s.map[k]}。别忘了一定要把它挪到<b>最近使用</b>一端——访问过也算“用过”，否则它会被当成最久未使用而提前淘汰。`;
    s.tone = "success";
  } else {
    s.misses++;
    s.log.push(`get(${key})：未命中`);
    s.message = `<b>未命中。</b>哈希表里没有 ${key}，返回 -1。它可能从来没被放入，也可能刚被淘汰了。`;
    s.tone = "danger";
  }
}

function reset() {
  const s = state;
  s.map = {};
  s.order = [];
  s.key = "1";
  s.value = "a";
  s.demo = 0;
  s.focus = null;
  s.hit = "";
  s.hits = 0;
  s.misses = 0;
  s.evictions = 0;
  s.message = "空缓存。点「演示第 1 步」按一个典型序列走一遍（put、put、get、put、put、get），或自己输入 key / value。";
  s.tone = "";
  s.log = ["容量 3：最多同时保留 3 个键值对。"];
}

reset();
