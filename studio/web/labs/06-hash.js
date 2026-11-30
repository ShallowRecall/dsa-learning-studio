// 实验室 06：哈希冲突与扩容
// 往哈希表里插入 / 查找 / 删除整数键：看键落在哪个桶、冲突时怎样挂成链表、装得太满时怎样扩容并重新散列。
DsaLabs.register("hash", {
  lesson: "06",
  title: "哈希表：冲突处理与扩容",
  shortTitle: "哈希表：冲突与扩容",
  sketch: { src: "assets/dsa-learning-illustrations/06-hash-collision.png", caption: "小黑手绘：不同的键挤进同一个桶，只能排队（链地址法）" },

  render(container, ui) {
    const s = state;
    const load = (s.size / s.capacity).toFixed(2);
    const chainText = s.buckets.map((chain) => chain.join(" → "));
    const bucketList = s.buckets
      .map((chain, i) => (chain.length ? `${i}:${chain.join("→")}` : ""))
      .filter(Boolean)
      .join(",");

    container.innerHTML = ui.card(
      "哈希表（链地址法）：键落在哪个桶？",
      `下标 = <code>(key ^ (key >>> 16)) &amp; (capacity − 1)</code>：对非负整数就相当于 <code>key % capacity</code>。落在同一个桶的键挂成一条链表；元素数超过 <code>容量 × 0.75</code> 就扩容一倍并<b>重新散列</b>。`,
      ui.fields(ui.textInput("hs-key", s.input, 8, "键（非负整数）")) +
        ui.controls([
          { id: "hs-insert", label: "插入", cls: "btn-primary" },
          { id: "hs-find", label: "查找", cls: "btn-info" },
          { id: "hs-delete", label: "删除", cls: "btn-warn" },
          { id: "hs-preset", label: `依次插入 3, 19, 35, 51（还剩 ${PRESET.length - s.preset} 个）`, disabled: s.preset >= PRESET.length },
          { id: "hs-reset", label: "↺ 重置", cls: "btn-ghost" }
        ]) +
        ui.stats([
          { label: "元素数", value: s.size },
          { label: "容量", value: s.capacity },
          { label: "负载因子", value: load },
          { label: "上次比较次数", value: s.compares },
          { label: "扩容次数", value: s.resizes }
        ]) +
        ui.panel(
          `桶数组（${s.capacity} 个桶；格子里是该桶的链表）`,
          ui.cells(chainText, {
            compact: true,
            text: (v) => v,
            cls: (v, i) => (i === s.focus ? "is-active" : v === "" ? "is-empty" : "")
          })
        ) +
        ui.panel("每一步在做什么", ui.log(s.log, 6)) +
        ui.explain(s.error || s.message, s.error ? "danger" : s.tone) +
        `<div class="hs-result" data-size="${s.size}" data-capacity="${s.capacity}" data-buckets="${bucketList}" data-found="${s.found}" data-compares="${s.compares}" data-resizes="${s.resizes}"></div>`
    );

    ui.on(container, "hs-key", "change", (el) => {
      s.input = el.value.trim();
    });
    const withKey = (action) => () => {
      const key = Number(s.input);
      if (s.input === "" || !Number.isInteger(key) || key < 0) {
        s.error = `键必须是非负整数，“${s.input}” 不合法。`;
        s.found = "";
        s.focus = -1;
        ui.rerender();
        return;
      }
      s.error = "";
      action(key);
      ui.rerender();
    };
    ui.bind(container, {
      "hs-insert": withKey(insert),
      "hs-find": withKey(find),
      "hs-delete": withKey(remove),
      "hs-preset": () => {
        const key = PRESET[s.preset];
        s.preset++;
        s.error = "";
        s.input = String(key);
        insert(key);
        ui.rerender();
      },
      "hs-reset": () => {
        reset();
        ui.rerender();
      }
    });
  }
});

const PRESET = [3, 19, 35, 51];

const state = {
  capacity: 16,
  buckets: [],
  size: 0,
  input: "3",
  preset: 0,
  focus: -1,
  found: "",
  compares: 0,
  resizes: 0,
  message: "",
  tone: "",
  error: "",
  log: []
};

/** 哈希下标：高 16 位异或到低 16 位（扰动），再与“容量 − 1”做按位与（容量是 2 的幂，等价于取模）。 */
function bucketOf(key, capacity) {
  return (key ^ (key >>> 16)) & (capacity - 1);
}

function describe(chain) {
  return chain.join(" → ");
}

function insert(key) {
  const s = state;
  const index = bucketOf(key, s.capacity);
  const chain = s.buckets[index];
  s.focus = index;
  s.found = "";
  s.compares = chain.length; // 插入前先确认它不在链表里：把链表走一遍
  if (chain.includes(key)) {
    s.message = `键 ${key} 已经在 ${index} 号桶里了，不重复插入。`;
    s.tone = "";
    return;
  }
  chain.push(key);
  s.size++;
  const load = s.size / s.capacity;
  if (load > 0.75) {
    const oldCapacity = s.capacity;
    const moved = s.buckets.flat();
    s.capacity *= 2;
    s.buckets = Array.from({ length: s.capacity }, () => []);
    for (const k of moved) {
      s.buckets[bucketOf(k, s.capacity)].push(k); // 重新散列：所有键按新容量重新落位
    }
    s.resizes++;
    s.focus = bucketOf(key, s.capacity);
    s.log.push(`插入 ${key} 后负载因子 ${load.toFixed(2)} > 0.75：容量 ${oldCapacity} → ${s.capacity}，${moved.length} 个键全部重新散列`);
    s.message = `<b>扩容。</b>插入 ${key} 后负载因子 ${load.toFixed(2)} 超过 0.75：申请 ${s.capacity} 个桶，把 ${moved.length} 个键<b>全部重新散列</b>。键 ${key} 现在落在 ${s.focus} 号桶。扩容是 O(n)，但同样是被摊平的——平均插入仍是 O(1)。`;
    s.tone = "success";
    return;
  }
  if (chain.length > 1) {
    s.log.push(`插入 ${key}：落在 ${index} 号桶，与 ${describe(chain.slice(0, -1))} 冲突，挂到链表尾部`);
    s.message = `<b>冲突！</b>键 ${key} 的下标也是 ${index}，这个桶里已经有 ${describe(chain.slice(0, -1))}。链地址法的做法：把它<b>挂到链表尾部</b>。链表越长，以后查找越慢——所以要靠扩容把链表压短。`;
    s.tone = "danger";
  } else {
    s.log.push(`插入 ${key}：落在 ${index} 号桶（空桶），直接放入`);
    s.message = `插入 ${key}：下标 ${index} 是空桶，直接放进去，O(1)。`;
    s.tone = "";
  }
}

function find(key) {
  const s = state;
  const index = bucketOf(key, s.capacity);
  const chain = s.buckets[index];
  s.focus = index;
  const position = chain.indexOf(key);
  s.found = position >= 0;
  s.compares = position >= 0 ? position + 1 : chain.length;
  if (position >= 0) {
    s.log.push(`查找 ${key}：${index} 号桶 → 沿链表比较 ${s.compares} 次找到`);
    s.message = `查找 ${key}：先算下标 ${index}（O(1)），再沿链表比较 <b>${s.compares} 次</b>找到。链表越短越快——平均是 O(1)。`;
    s.tone = "success";
  } else {
    s.log.push(`查找 ${key}：${index} 号桶里没有（比较了 ${s.compares} 次）`);
    s.message = `查找 ${key}：${index} 号桶的链表里一共 ${chain.length} 个键，全部比较完也没有 → 不存在。${chain.length ? "" : "这个桶是空的，一次都不用比。"}`;
    s.tone = "danger";
  }
}

function remove(key) {
  const s = state;
  const index = bucketOf(key, s.capacity);
  const chain = s.buckets[index];
  s.focus = index;
  s.found = "";
  const position = chain.indexOf(key);
  s.compares = position >= 0 ? position + 1 : chain.length;
  if (position < 0) {
    s.log.push(`删除 ${key}：${index} 号桶里没有`);
    s.message = `删除 ${key}：先算下标 ${index}，沿链表比较 ${s.compares} 次后发现它不存在，什么都不用做。`;
    s.tone = "danger";
    return;
  }
  chain.splice(position, 1);
  s.size--;
  s.log.push(`删除 ${key}：从 ${index} 号桶的链表中摘掉，还剩 ${describe(chain) || "空"}`);
  s.message = `删除 ${key}：在 ${index} 号桶里找到它，从链表上摘掉（比较 ${s.compares} 次）。现在这个桶里是：${describe(chain) || "（空）"}。`;
  s.tone = "";
}

function reset() {
  const s = state;
  s.capacity = 16;
  s.buckets = Array.from({ length: 16 }, () => []);
  s.size = 0;
  s.input = "3";
  s.preset = 0;
  s.focus = -1;
  s.found = "";
  s.compares = 0;
  s.resizes = 0;
  s.message = "空表：16 个桶。先点「依次插入 3, 19, 35, 51」看四个键怎样挤进同一个桶。";
  s.tone = "";
  s.error = "";
  s.log = ["提示：3 % 16 = 3，19 % 16 = 3，35 % 16 = 3，51 % 16 = 3 —— 它们全部落在 3 号桶。"];
}

reset();
