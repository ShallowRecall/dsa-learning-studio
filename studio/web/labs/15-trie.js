// 实验室 15：字典树
// 插入、查单词、查前缀：每读一个字符往下走一层。公共前缀共用节点，查询的代价只与串长有关。
DsaLabs.register("trie", {
  lesson: "15",
  title: "字典树：按字符一层层往下走",
  shortTitle: "字典树（Trie）",
  sketch: { src: "assets/dsa-learning-illustrations/15-trie.png", caption: "小黑手绘：公共前缀共用一条路，走到头的节点有没有“●”决定它是不是单词" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const busy = s.op !== null && !s.opDone; // 查询进行中：改数据的按钮暂时不可用
    const querying = s.op !== null;
    const info = layout(s);
    const st = survey(s);
    // 先画边，再画节点（节点压在边上面）
    let inner = "";
    for (const it of info.list) {
      if (it.parent) inner += ui.edge(it.parent.x, it.parent.y, it.x, it.y, { cls: edgeCls(s, it.parent.node, it.node), r1: it.parent.node === s.root ? 24 : 20 });
    }
    if (info.miss) inner += ui.edge(info.miss.parent.x, info.miss.parent.y, info.miss.x, info.miss.y, { cls: "is-active", dashed: true, r2: 18 });
    for (const it of info.list) {
      if (it.node === s.root) inner += `<g class="ti-root">${ui.node(it.x, it.y, "root", nodeCls(s, it.node), 24)}</g>`;
      else if (it.node.isEnd) inner += `<g class="ti-end">${ui.node(it.x, it.y, it.node.ch, nodeCls(s, it.node), 20)}<circle class="ti-ring" cx="${it.x}" cy="${it.y}" r="13"></circle></g>`; // 双圈 = 单词结尾
      else inner += ui.node(it.x, it.y, it.node.ch, nodeCls(s, it.node), 20);
    }
    if (info.miss) inner += `<g class="ti-miss">${ui.node(info.miss.x, info.miss.y, info.miss.char, "", 18)}</g>`;

    container.innerHTML =
      `<style>
        .ti-root > .dsa-node > circle { stroke-dasharray: 4 3; }
        .ti-end > .dsa-node > circle { stroke-width: 3.5; }
        .ti-ring { fill: none; stroke: var(--lesson-fg); stroke-width: 1.3; }
        .ti-end > .dsa-node.is-active + .ti-ring, .ti-end > .dsa-node.is-found + .ti-ring { stroke: var(--background); }
        .ti-miss > .dsa-node > circle { stroke: var(--red); stroke-dasharray: 4 3; fill: var(--red-soft); }
        .ti-miss > .dsa-node > text { fill: var(--red); }
        .ti-words { font-family: var(--font-mono); font-size: 13.5px; color: var(--lesson-body); word-break: break-word; }
        .ti-svg { max-height: 540px; } /* 很高的树等比缩小，说明框不至于被推得太远 */
      </style>` +
      ui.card(
        "字典树：每读一个字符，往下走一层",
        "节点不存单词，只存两样东西：<b>往下怎么走</b>（26 个孩子槽，下标是 <code>c - 'a'</code>）和<b>到这里是不是一个完整单词</b>（结尾标记 isEnd）。插入、查单词、查前缀都是沿字符一层层往下走，代价只与串长 L 有关。",
        ui.fields(ui.textInput("ti-word", s.input, 12, "单词（小写）")) +
          ui.controls([
            { id: "ti-insert", label: "插入", cls: "btn-primary", disabled: busy },
            { id: "ti-search", label: "查询单词", cls: "btn-info", disabled: busy },
            { id: "ti-prefix", label: "查前缀", cls: "btn-info", disabled: busy },
            { id: "ti-preset", label: "插入 java, javascript, go, good", disabled: busy },
            { id: "ti-reset", label: "↺ 重置", cls: "btn-ghost", disabled: busy }
          ]) +
          (querying ? ui.stepperBar(s.opDone) : '<div class="muted" style="margin:10px 0">插入立即生效；点「查询单词」或「查前缀」后用「单步」看它怎样一个字符一个字符往下走。</div>') +
          ui.stats([
            { label: "节点数（不含根）", value: st.count },
            { label: "单词数", value: st.words.length },
            { label: querying && !s.opDone ? "本次已比较字符" : "上次查询比较字符", value: s.compares },
            { label: "字母总数", value: st.letters }
          ]) +
          ui.panel("字典树（横坐标按子树的叶子数分配，纵坐标是深度；双圈 = 单词结尾；蓝 = 当前节点，绿 = 走过的路径；红色虚线圈 = 缺失的孩子）", ui.svg(info.W, info.H, inner, "ti-svg")) +
          ui.panel(`单词表（${st.words.length} 个，字典序）`, st.words.length ? `<div class="ti-words">${st.words.join(" · ")}</div>` : '<span class="muted">（空）</span>') +
          ui.split(ui.panel("伪代码：先走再判断", ui.code(CODE, s.line)), ui.panel("每一步在做什么", ui.log(s.log, 8)), "380px") +
          ui.explain(explainText(s), s.error ? "danger" : querying && !s.opDone ? "" : s.tone) +
          `<div class="ti-result" data-words="${st.words.join(",")}" data-nodes="${st.count}" data-hit="${s.hit}" data-kind="${s.kind}" data-query="${s.text}" data-mode="${s.op || ""}" data-compare="${s.compares}" data-done="${s.opDone}"></div>`
      );

    ui.on(container, "ti-word", "change", (el) => {
      s.input = el.value.trim();
    });
    const withWord = (action) => () => {
      const word = s.input;
      if (!/^[a-z]{1,12}$/.test(word)) {
        s.error =
          word === ""
            ? "空串：本课源码约定 search(\"\") 看根节点有没有结尾标记（这里是 false），startsWith(\"\") 是 true。这里请输入 1 ~ 12 个小写字母。"
            : `只支持 1 ~ 12 个小写字母 a～z，“${esc(word)}” 不合法：数组版 TrieNode[26] 用 c - 'a' 当下标，大写、数字、符号要用 HashMap 版。`;
      } else {
        s.error = "";
        action(word);
      }
      ui.rerender();
    };
    ui.bind(container, {
      "ti-insert": withWord(doInsert),
      "ti-search": withWord((word) => beginQuery("word", word)),
      "ti-prefix": withWord((word) => beginQuery("prefix", word)),
      "ti-preset": () => {
        loadPreset();
        ui.rerender();
      },
      "ti-reset": () => {
        reset();
        ui.rerender();
      }
    });
    if (querying) ui.bindStepper(container, MACHINE);
  }
});

const esc = (text) => DsaLabs.ui.esc(text);
const PRESET = ["java", "javascript", "go", "good"];
const CODE = [
  "walk(s):",
  "    cur = root",
  "    for c in s:              # 逐个字符往下走",
  "        cur = cur.children[c - 'a']",
  "        if cur == null:      # 没有这个孩子",
  "            return null      # 路径不存在",
  "    return cur               # 结尾节点",
  "search(s):",
  "    node = walk(s)",
  "    return node != null && node.isEnd",
  "startsWith(s): return walk(s) != null"
];
const L = DsaLabs.ui.codeMap(CODE, { loop: "for c in s", step: "cur = cur.children", miss: "if cur == null", none: "return null", word: "search(s)", prefix: "startsWith(s)" });
const makeNode = (ch) => ({ ch, isEnd: false, kids: new Array(26).fill(null) }); // 孩子槽 children[c - 'a']，空槽是 null
const childrenOf = (node) => node.kids.filter(Boolean); // 按 a → z 的顺序，跳过空槽
const name = (node) => (node.ch ? `节点 '${node.ch}'` : "根节点");
const kidsName = (node) => (node.ch ? `${name(node)} 的孩子` : `${name(node)}的孩子`);

// ---------------------------------------------------------------- 状态

const state = {
  root: null,
  input: "java",
  op: null, opDone: false, gen: null, text: "", // op 为 "word" | "prefix" 表示有一次查询；text 是查询的串
  path: [], cur: null, miss: null, hit: "", kind: "", compares: 0, // 查询经过的节点、当前节点、断掉的位置 { parent, char, depth }、结果 hit（"" | true | false）与 kind（"" | word | prefix | none）
  created: [], // 上一次插入新建的节点
  line: -1, log: [], message: "", tone: "", error: ""
};
let activeUi = null;

function clearQuery() {
  Object.assign(state, { op: null, opDone: false, gen: null, path: [], cur: null, miss: null, hit: "", kind: "", compares: 0, created: [], line: -1 });
}

function reset() {
  const s = state;
  clearQuery();
  s.root = makeNode("");
  s.input = "java";
  s.log = ["空树：只有根节点（不带字符）。每个节点 = 26 个孩子槽 + 一个结尾标记 isEnd。"];
  s.message = "点「插入 java, javascript, go, good」看 4 个单词怎样共用前缀；再查 jav：走得到，却不是单词。";
  s.tone = "";
  s.error = "";
}

// ---------------------------------------------------------------- 插入（立即生效）

/** 插入一个单词：逐字符找孩子，没有就新建。返回轨迹（+ 新建 / - 复用）与新建的节点。 */
function insertWord(word) {
  let cur = state.root;
  const trace = [];
  const created = [];
  for (const ch of word) {
    const i = ch.charCodeAt(0) - 97;
    const fresh = !cur.kids[i];
    if (fresh) {
      cur.kids[i] = makeNode(ch);
      created.push(cur.kids[i]);
    }
    trace.push(ch + (fresh ? "+" : "-")); // 与讲义一致：+ 新建节点，- 复用已有节点
    cur = cur.kids[i];
  }
  cur.isEnd = true;
  return { trace: trace.join(" "), created };
}

function doInsert(word) {
  const s = state;
  clearQuery();
  const r = insertWord(word);
  const reused = word.length - r.created.length;
  s.created = r.created;
  s.log.push(`插入 "${word}"：${r.trace}`);
  if (!r.created.length) {
    s.message = `<b>"${word}" 已经在树里了。</b>${r.trace}：一路都是已有节点，没有新建，结尾标记本来就在。${shape(s)}。`;
    s.tone = "";
    return;
  }
  s.log.push(`+ 新建 ${r.created.length} 个节点，- 复用 ${reused} 个已有节点`);
  s.message = `<b>插入 "${word}"：${r.trace}。</b>+ 新建 ${r.created.length} 个节点，- 复用 ${reused} 个已有节点${reused ? "（公共前缀只存一份）" : ""}。${shape(s)}。`;
  s.tone = reused ? "success" : "";
}

function loadPreset() {
  const s = state;
  clearQuery();
  s.log = [];
  PRESET.forEach((word) => {
    const r = insertWord(word);
    s.created.push(...r.created);
    s.log.push(`插入 "${word}"：${r.trace}`);
  });
  s.message = `<b>${shape(s)}。</b>java 与 javascript 共用 j → a → v → a 这 4 个节点，go 与 good 共用 g → o 这 2 个：公共前缀只存一份。`;
  s.tone = "success";
}

// ---------------------------------------------------------------- 查询（生成器：每 yield 走一个字符）

function beginQuery(kind, text) {
  const s = state;
  clearQuery();
  s.op = kind;
  s.text = text;
  s.gen = querySteps(s, kind, text);
  s.log = [`${kind === "word" ? "查单词" : "查前缀"} "${text}"：从根节点出发`];
}

/** 沿 text 逐字符往下走，返回结尾节点；中途没有路就记下断掉的位置并返回 null（这一步不是整个查询的最后一步，所以不带 final）。 */
function* walkSteps(s, text) {
  let cur = s.root;
  s.path = [cur];
  s.cur = cur;
  for (let i = 0; i < text.length; i++) {
    const ch = text[i];
    const from = cur;
    const next = cur.kids[ch.charCodeAt(0) - 97];
    s.compares++;
    if (!next) {
      s.miss = { parent: from, char: ch, depth: i + 1 };
      s.cur = from;
      s.line = [L.loop, L.miss];
      yield { msg: `第 ${i + 1} 个字符 '${ch}'：${kidsName(from)}里没有 '${ch}' → 路径断在这里` };
      return null;
    }
    cur = next;
    s.path.push(cur);
    s.cur = cur;
    s.line = [L.loop, L.step];
    yield { msg: `第 ${i + 1} 个字符 '${ch}'：${kidsName(from)}里有 '${ch}' → 往下走一层` };
  }
  return cur;
}

function* querySteps(s, kind, text) {
  const node = yield* walkSteps(s, text); // 结尾节点（step 会先清掉 s.cur，所以不能从 s.cur 取）
  const n = text.length;
  if (!node) {
    s.hit = false;
    s.kind = "none";
    s.cur = s.miss.parent;
    s.line = [L.miss, L.none];
    yield { msg: `${kind === "word" ? `"${text}" 不在树里` : `没有单词以 "${text}" 开头`}：第 ${s.miss.depth} 个字符就断了，只比较了 ${s.compares} 个字符`, final: true };
    return;
  }
  const below = wordsBelow(node, text);
  s.cur = node;
  s.line = kind === "word" ? L.word : L.prefix;
  if (kind === "prefix") {
    s.hit = true;
    s.kind = "prefix";
    yield { msg: `走完 "${text}" 的 ${n} 个字符，路径走得通 → 有 ${below.length} 个单词以 "${text}" 开头：${below.join("、")}`, final: true };
    return;
  }
  s.kind = node.isEnd ? "word" : "prefix"; // 走得到但不是单词：结果类型记为 prefix
  s.hit = node.isEnd;
  yield {
    msg: node.isEnd
      ? `走完 "${text}" 的 ${n} 个字符，停在${name(node)}：它带结尾标记 → "${text}" 是完整单词`
      : `走完 "${text}" 的 ${n} 个字符，停在${name(node)}：它没有结尾标记 → 路径存在但不是完整单词（它只是 ${below.join("、")} 的前缀）`,
    final: true
  };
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
    s.tone = s.hit ? "success" : "danger";
    s.message = conclusion(s);
  }
}

/** 查询结束时的总结：无论结果如何，代价都只和串长有关。 */
function conclusion(s) {
  const st = survey(s);
  const n = s.text.length;
  const cost = `比较了 ${s.compares} 个字符${s.compares === n ? "，正好是串长 L" : `就结束（不到串长 L = ${n}）`}：代价只与单词长度有关，O(L)，与树里存了多少单词（${st.words.length} 个）、多少节点（${st.count} 个）无关。`;
  if (s.kind === "word") return `<b>"${s.text}" 是完整单词。</b>走到结尾节点，它带着结尾标记。${cost}`;
  if (s.kind === "prefix") {
    return s.op === "word"
      ? `<b>"${s.text}" 路径存在但不是完整单词。</b>走得到还不够——结尾节点上没有结尾标记（isEnd = false），这就是 search 与 startsWith 的区别。${cost}`
      : `<b>有单词以 "${s.text}" 开头。</b>startsWith 只要求走得通：走到前缀的结尾节点就停，不看结尾标记。${cost}换成 HashSet 就只能把 ${st.words.length} 个单词逐个拿出来比前缀。`;
  }
  return `<b>路径不存在。</b>${s.op === "word" ? `"${s.text}" 不是树里的单词` : `没有单词以 "${s.text}" 开头`}：第 ${s.miss.depth} 个字符找不到对应的孩子。${cost}`;
}

const MACHINE = {
  reset: () => { if (state.op) beginQuery(state.op, state.text); if (activeUi) activeUi.rerender(); }, // 步进条上的重置：从根重新查询（树不变）
  step: () => { step(); activeUi.rerender(); },
  isDone: () => state.opDone
};

// ---------------------------------------------------------------- 画图与文字

/** 从 node 出发按 a → z 的顺序深度优先：收集单词（prefix 是从根到 node 的串），顺带数出子树里的节点数（不含 node 自己）。
 *  先记自己再进孩子、孩子按 a → z 排列，所以单词表天然是字典序（短的前缀排在更长的单词前面）。 */
function collect(node, prefix) {
  const words = [];
  let count = 0;
  (function walk(n, p) {
    if (n.isEnd) words.push(p);
    for (const k of childrenOf(n)) {
      count++;
      walk(k, p + k.ch);
    }
  })(node, prefix);
  return { words, count };
}

const survey = (s) => {
  const r = collect(s.root, "");
  return { words: r.words, count: r.count, letters: r.words.reduce((sum, w) => sum + w.length, 0) }; // 节点数不含根
};
const wordsBelow = (node, prefix) => collect(node, prefix).words;

const shape = (s) => {
  const st = survey(s);
  return `${st.words.length} 个单词共 ${st.letters} 个字母，树里只有 ${st.count} 个节点（不含根）`;
};

/**
 * 布局：没有孩子的节点（叶子）从左到右各占一格，x = (叶子序号 + 0.5) × W / 叶子总数；
 * 有孩子的节点取它的子树里最左、最右两个叶子的中点；y = 46 + 深度 × 72。
 * 查询断掉时，缺失的那个孩子按字符顺序插进兄弟里，当作一个叶子一起布局（所以永远不会和别的节点重叠）。
 */
function layout(s) {
  const list = [];
  const miss = { virtual: true, char: s.miss ? s.miss.char : "" };
  let leaves = 0;
  (function dfs(node, depth, parent) {
    const it = { node, depth, parent, lo: leaves };
    list.push(it);
    const kids = childrenOf(node);
    if (s.miss && s.miss.parent === node) {
      const at = kids.findIndex((k) => k.ch > miss.char);
      kids.splice(at < 0 ? kids.length : at, 0, miss);
    }
    if (kids.length === 0) leaves++; // 自己就是叶子：占下一格
    for (const k of kids) {
      if (k === miss) {
        Object.assign(miss, { depth: depth + 1, parent: it, lo: leaves, hi: leaves });
        leaves++;
      } else dfs(k, depth + 1, it);
    }
    it.hi = leaves - 1;
  })(s.root, 0, null);
  const W = Math.max(640, leaves * 50); // 叶子再多，相邻两列也至少隔 50（节点直径 40）
  const place = (it) => {
    it.x = Math.round((((it.lo + it.hi) / 2 + 0.5) * W) / leaves);
    it.y = 46 + it.depth * 72;
  };
  list.forEach(place);
  let depth = Math.max(...list.map((it) => it.depth));
  if (s.miss) {
    place(miss);
    depth = Math.max(depth, miss.depth);
  }
  return { list, miss: s.miss ? miss : null, W, H: 46 + depth * 72 + 46 };
}

function nodeCls(s, node) {
  if (s.op) {
    if (node === s.cur) return s.opDone && s.hit === true ? "is-found" : "is-active"; // 命中的节点 / 当前节点
    return s.path.includes(node) ? "is-done" : ""; // 已经走过的节点
  }
  return s.created.includes(node) ? "is-new" : ""; // 刚插入时新建的节点
}

function edgeCls(s, from, to) {
  const i = s.op ? s.path.indexOf(to) : -1;
  if (i < 1 || s.path[i - 1] !== from) return "";
  return !s.opDone && to === s.cur ? "is-active" : "is-path";
}

function explainText(s) {
  if (s.error) return s.error;
  if (s.op && !s.opDone) return `${esc(s.log[s.log.length - 1] || "")}<br/><span class="muted">每读一个字符只走一个节点：代价只与串的长短有关，与树里存了多少单词无关。</span>`;
  return s.message;
}

reset();
