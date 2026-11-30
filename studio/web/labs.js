// ============================================================================
// 算法可视化实验室 · 内核
// ----------------------------------------------------------------------------
// 职责：
//   1. 注册表：每个实验室一个文件（studio/web/labs/NN-名称.js），在里面调用 DsaLabs.register(...)
//   2. 渲染入口：app.js 调用 DsaLabs.render(名称, 容器)
//   3. 共用小组件：格子、指针、柱状图、SVG 节点与边、二维表格、伪代码、步进日志……
//
// 一个实验室的最小写法（完整样板见 labs/01-growth.js、labs/08-sort.js）：
//
//   DsaLabs.register("sort", {
//     lesson: "08",                          // 两位课号，决定顶部按钮的顺序
//     title: "排序算法步进可视化",              // 卡片大标题
//     shortTitle: "排序步进",                  // 顶部切换按钮上的短标题（默认同 title）
//     sketch: { src: "assets/dsa-learning-illustrations/08-xxx.png", caption: "小黑手绘：…" }, // 可省略
//     render(container, ui) {
//       container.innerHTML = ui.card("…", "…", ui.cells(state.a, { marks: { i: state.i } }));
//       ui.bind(container, { "sort-reset": () => { reset(); ui.rerender(); } });
//     }
//   });
//
// [注意] 实验室里“刷新界面”一律调用 ui.rerender()，不要直接调用自己的 render：
//        rerender 会在重绘后补回小黑插图卡片（直接调 render 会把插图卡片弄丢）。
// ============================================================================
window.DsaLabs = (function () {
  "use strict";

  const labs = new Map();
  // 正在运行的“自动播放”计时器：容器 -> { id, machine }
  const timers = new Map();

  // ---------------------------------------------------------------- 注册与渲染

  function register(name, lab) {
    if (typeof name !== "string" || !/^[a-z0-9_]+$/.test(name)) {
      throw new Error("实验室名称只能由小写字母、数字、下划线组成: " + name);
    }
    if (labs.has(name)) {
      throw new Error("实验室重复注册: " + name);
    }
    if (!lab || typeof lab.render !== "function" || !/^\d{2}$/.test(String(lab.lesson))) {
      throw new Error("实验室 " + name + " 需要提供 lesson（两位课号）与 render(container, ui)");
    }
    labs.set(name, Object.assign({ name, shortTitle: lab.title }, lab));
  }

  function list() {
    return Array.from(labs.values()).sort((a, b) => a.lesson.localeCompare(b.lesson));
  }

  function get(name) {
    return labs.get(name);
  }

  function render(name, container) {
    const lab = get(name) || list()[0];
    if (!lab || !container) return;
    stopAutoplay();
    container.innerHTML = "";
    lab.render(container, uiFor(lab, container));
    appendSketchCard(lab, container);
  }

  // 每次渲染都给实验室一套绑定到“当前实验室 + 当前容器”的 ui
  function uiFor(lab, container) {
    const ui = Object.assign({}, shared, {
      rerender() {
        container.innerHTML = "";
        lab.render(container, ui);
        appendSketchCard(lab, container);
      }
    });
    return ui;
  }

  function appendSketchCard(lab, container) {
    if (!lab.sketch) return;
    const card = container.querySelector(".lab-card");
    if (!card) return;
    const details = document.createElement("details");
    details.className = "sketch-details";
    details.open = true;
    details.innerHTML = `
      <summary>🎨 ${escapeHtml(lab.sketch.caption)}</summary>
      <div class="sketch-frame">
        <img src="${escapeHtml(lab.sketch.src)}" alt="${escapeHtml(lab.sketch.caption)}" loading="lazy" />
      </div>
    `;
    card.appendChild(details);
  }

  // ---------------------------------------------------------------- 步进条的自动播放

  function stepperButtons(isDone) {
    const playing = timers.size > 0;
    return [
      { id: "ds-reset", label: "↺ 重置", cls: "btn-ghost" },
      { id: "ds-step", label: "▶ 单步", cls: "btn-primary", disabled: isDone },
      { id: "ds-play", label: playing ? "⏸ 暂停" : "⏵ 自动播放", cls: "btn-info", disabled: isDone && !playing },
      { id: "ds-end", label: "⏭ 跳到结束", disabled: isDone }
    ];
  }

  // 自动播放开始 / 结束时，只需把步进条上的按钮文字换掉，不必重绘整张卡片
  function refreshStepperBar(container, machine) {
    const bar = container.querySelector(".dsa-stepper");
    if (!bar) return;
    bar.innerHTML = controlsHtml(stepperButtons(machine.isDone()));
    bindStepper(container, machine);
  }

  function bindStepper(container, machine) {
    bind(container, {
      "ds-reset": () => {
        stopAutoplay();
        machine.reset();
      },
      "ds-step": () => {
        stopAutoplay();
        if (!machine.isDone()) machine.step();
      },
      "ds-play": () => {
        const running = timers.get(container);
        if (running) {
          stopAutoplay();
          refreshStepperBar(container, machine);
          return;
        }
        if (machine.isDone()) return;
        const id = setInterval(() => {
          if (machine.isDone()) {
            stopAutoplay();
            refreshStepperBar(container, machine);
            return;
          }
          machine.step(); // step 内部的 ui.rerender() 不会打断自动播放
        }, 650);
        timers.set(container, { id, machine });
        refreshStepperBar(container, machine);
      },
      "ds-end": () => {
        stopAutoplay();
        let guard = 0;
        while (!machine.isDone() && guard++ < 100000) machine.step();
      }
    });
  }

  function stopAutoplay() {
    for (const entry of timers.values()) {
      clearInterval(entry.id);
    }
    timers.clear();
  }

  // ---------------------------------------------------------------- 共用小组件

  // 指针名的固定配色；不在表里的名字按哈希从 MARK_FALLBACK 里取色
  const MARK_NAMES = ["lo", "hi", "mid", "prev", "curr", "next", "head", "tail", "fast", "slow", "i", "j", "k"];
  const MARK_FALLBACK = ["blue", "purple", "teal", "rose", "brown"];

  function markClass(name) {
    if (MARK_NAMES.includes(name)) return name;
    let hash = 0;
    for (let i = 0; i < name.length; i++) hash = (hash * 31 + name.charCodeAt(i)) >>> 0;
    return MARK_FALLBACK[hash % MARK_FALLBACK.length];
  }

  function controlsHtml(buttons) {
    return buttons
      .map((b) => {
        const cls = b.cls || "btn-outline";
        const disabled = b.disabled ? " disabled" : "";
        const title = b.title ? ` title="${escapeHtml(b.title)}"` : "";
        return `<button class="btn ${cls}" id="${escapeHtml(b.id)}"${disabled}${title}>${b.label}</button>`;
      })
      .join("");
  }

  function element(container, id) {
    const el = container.querySelector(`#${id}`);
    if (!el) throw new Error(`实验室找不到要绑定事件的元素 #${id}`);
    return el;
  }

  function bind(container, handlers) {
    Object.keys(handlers).forEach((id) => {
      element(container, id).onclick = () => handlers[id](element(container, id));
    });
  }

  const shared = {
    esc: escapeHtml,

    /** 整张卡片：标题 + 一句话说明（可含 <code>）+ 正文 */
    card(title, desc, bodyHtml) {
      return `<div class="lab-card">
        <h2>${title}</h2>
        <p class="muted">${desc}</p>
        ${bodyHtml}
      </div>`;
    },

    /** 一排按钮：[{ id, label, cls, disabled, title }]；cls 可选 btn-primary / btn-info / btn-warn / btn-ghost，默认 btn-outline */
    controls(buttons) {
      return `<div class="lab-controls">${controlsHtml(buttons)}</div>`;
    },

    /** 标准步进条（配合 bindStepper）：重置 / 单步 / 自动播放 / 跳到结束 */
    stepperBar(isDone) {
      return `<div class="lab-controls dsa-stepper">${controlsHtml(stepperButtons(isDone))}</div>`;
    },

    /**
     * 绑定标准步进条。machine = { reset, step, isDone }：step() 推进一步并在内部调用 ui.rerender()。
     */
    bindStepper(container, machine) {
      bindStepper(container, machine);
    },

    /** 一组输入控件（下拉框、滑块……）横排，与 controls 按钮行视觉一致 */
    fields(innerHtml) {
      return `<div class="lab-controls">${innerHtml}</div>`;
    },

    /** 下拉框：options = [{ value, label }]，current 是当前选中的 value。配合 ui.on(container, id, "change", …) */
    select(id, options, current, label) {
      const opts = options
        .map((o) => `<option value="${escapeHtml(o.value)}"${o.value === current ? " selected" : ""}>${escapeHtml(o.label)}</option>`)
        .join("");
      return `<label class="dsa-field">${label ? `${escapeHtml(label)} ` : ""}<select id="${escapeHtml(id)}">${opts}</select></label>`;
    },

    /** 单行文本框（长度 width，默认 12 个字符） */
    textInput(id, value, width, label) {
      return `<label class="dsa-field">${label ? `${escapeHtml(label)} ` : ""}<input type="text" id="${escapeHtml(id)}" value="${escapeHtml(value)}" size="${width || 12}" spellcheck="false" /></label>`;
    },

    /** 滑块：min ~ max，步长 step（默认 1） */
    range(id, value, min, max, step, label) {
      return `<label class="dsa-field">${label ? `${escapeHtml(label)} ` : ""}<input type="range" id="${escapeHtml(id)}" min="${min}" max="${max}" step="${step || 1}" value="${value}" /></label>`;
    },

    /**
     * 按子串定位伪代码的行号，省得手数：ui.codeMap(CODE, { 循环: "for j in", 比较: "if a[j]" })
     * → { 循环: 2, 比较: 3 }。之后用 ui.code(CODE, L.比较) 高亮；找不到子串会在控制台告警并返回 -1。
     */
    codeMap(lines, markers) {
      const map = {};
      Object.keys(markers).forEach((name) => {
        const idx = lines.findIndex((line) => line.includes(markers[name]));
        if (idx < 0) console.warn(`codeMap: 在伪代码里找不到“${markers[name]}”`);
        map[name] = idx;
      });
      return map;
    },

    /** 给元素绑定 onclick：handlers = { 元素id: 处理函数 }，处理函数收到元素本身 */
    bind(container, handlers) {
      bind(container, handlers);
    },

    /** 给输入框 / 下拉框绑定 oninput / onchange：处理函数收到元素本身，用 el.value 取值 */
    on(container, id, eventName, handler) {
      element(container, id)["on" + eventName] = () => handler(element(container, id));
    },

    // ---------------- 格子与指针 ----------------

    /**
     * 一排格子（数组、栈、哈希桶、DP 表的一行……）。
     * opts = {
     *   marks: { 指针名: 下标, ... }        画在格子上方的指针标签；下标越界的不画
     *   cls:   (值, 下标) => "状态类"       is-active / is-compare / is-swap / is-sorted / is-pivot / is-found / is-empty / is-dim
     *   text:  (值, 下标) => 显示内容       默认显示值本身；null / undefined 显示为空
     *   idx:   true | false | (下标) => 标签  下标标签，默认 [i]
     * }
     */
    cells(values, opts) {
      const o = opts || {};
      const marks = o.marks || {};
      const byIndex = {};
      Object.keys(marks).forEach((name) => {
        const pos = marks[name];
        if (pos === undefined || pos === null || pos < 0 || pos >= values.length) return;
        (byIndex[pos] = byIndex[pos] || []).push(name);
      });
      const body = values
        .map((v, i) => {
          const markHtml = (byIndex[i] || [])
            .map((n) => `<span class="dsa-mark mk-${markClass(n)}">${escapeHtml(n)}</span>`)
            .join("");
          const cls = o.cls ? o.cls(v, i) || "" : "";
          const text = o.text ? o.text(v, i) : v === null || v === undefined ? "" : v;
          const idxLabel =
            o.idx === false
              ? ""
              : `<div class="dsa-idx">${escapeHtml(o.idx === undefined || o.idx === true ? `[${i}]` : o.idx(i))}</div>`;
          return `<div class="dsa-cellwrap">
            <div class="dsa-marks">${markHtml}</div>
            <div class="dsa-cell ${cls}" data-i="${i}" data-v="${escapeHtml(v === undefined ? "" : v)}">${text === "" ? "&nbsp;" : escapeHtml(text)}</div>
            ${idxLabel}
          </div>`;
        })
        .join("");
      // compact: 数组较长（15 个以上）时用更紧凑的格子，尽量排成一行
      return `<div class="dsa-cells${o.compact ? " is-compact" : ""}">${body}</div>`;
    },

    /** 排序用的柱状图：值越大柱子越高。opts = { cls: (值, 下标) => 状态类, max: 最大值（默认取最大） } */
    bars(values, opts) {
      const o = opts || {};
      const max = o.max || Math.max(1, ...values.map(Number));
      const body = values
        .map((v, i) => {
          const height = Math.max(6, (Number(v) / max) * 100);
          const cls = o.cls ? o.cls(v, i) || "" : "";
          return `<div class="dsa-bar ${cls}" data-i="${i}" data-v="${escapeHtml(v)}" style="height:${height}%"><span>${escapeHtml(v)}</span></div>`;
        })
        .join("");
      return `<div class="dsa-bars">${body}</div>`;
    },

    // ---------------- SVG 节点与边（树、图、链表） ----------------

    svg(width, height, inner, extraClass) {
      return `<svg class="dsa-svg ${extraClass || ""}" viewBox="0 0 ${width} ${height}" width="${width}" height="${height}" role="img">${inner}</svg>`;
    },

    /** 一个圆形节点。state 可选：is-active / is-frontier / is-done / is-found / is-dim / is-path；r 是半径（默认 20） */
    node(x, y, label, state, r) {
      const radius = r || 20;
      return `<g class="dsa-node ${state || ""}" transform="translate(${x},${y})" data-label="${escapeHtml(label)}">
        <circle r="${radius}"></circle>
        <text dy="5">${escapeHtml(label)}</text>
      </g>`;
    },

    /** 两个节点之间的边：自动从圆心缩进到圆周。opts = { cls, r1, r2, dashed, label } */
    edge(x1, y1, x2, y2, opts) {
      const o = opts || {};
      const dx = x2 - x1;
      const dy = y2 - y1;
      const len = Math.hypot(dx, dy) || 1;
      const r1 = o.r1 ?? 20; // 用 ?? 而不是 ||：允许传 0（比如从哨兵节点画箭头）
      const r2 = o.r2 ?? 20;
      const ax = x1 + (dx / len) * r1;
      const ay = y1 + (dy / len) * r1;
      const bx = x2 - (dx / len) * r2;
      const by = y2 - (dy / len) * r2;
      const dash = o.dashed ? ' stroke-dasharray="5 4"' : "";
      const label = o.label
        ? `<text class="dsa-edge-label" x="${(ax + bx) / 2}" y="${(ay + by) / 2 - 6}">${escapeHtml(o.label)}</text>`
        : "";
      return `<line class="dsa-edge ${o.cls || ""}" x1="${ax}" y1="${ay}" x2="${bx}" y2="${by}"${dash}></line>${label}`;
    },

    /** 有向边（带箭头）：opts 同 edge */
    arrow(x1, y1, x2, y2, opts) {
      const o = opts || {};
      const dx = x2 - x1;
      const dy = y2 - y1;
      const len = Math.hypot(dx, dy) || 1;
      const ux = dx / len;
      const uy = dy / len;
      const r2 = o.r2 ?? 20;
      const tipX = x2 - ux * (r2 + 3);
      const tipY = y2 - uy * (r2 + 3);
      const size = 10;
      const leftX = tipX - ux * size - uy * (size / 2);
      const leftY = tipY - uy * size + ux * (size / 2);
      const rightX = tipX - ux * size + uy * (size / 2);
      const rightY = tipY - uy * size - ux * (size / 2);
      const line = shared.edge(x1, y1, x2, y2, Object.assign({}, o, { r2: r2 + size - 2 }));
      return `${line}<polygon class="dsa-arrow ${o.cls || ""}" points="${tipX},${tipY} ${leftX},${leftY} ${rightX},${rightY}"></polygon>`;
    },

    // ---------------- 表格、伪代码、日志 ----------------

    /**
     * 二维表格（DP 表、背包表、邻接矩阵……）。grid 是“数组的数组”。
     * opts = {
     *   corner:  左上角的文字
     *   colHead: (列号) => 表头     rowHead: (行号) => 行头
     *   cls:     (行号, 列号, 值) => 状态类（is-active / is-dep / is-done / is-pick）
     * }
     */
    table(grid, opts) {
      const o = opts || {};
      const cols = Math.max(0, ...grid.map((row) => row.length));
      const head = o.colHead
        ? `<thead><tr><th class="dsa-th-corner">${escapeHtml(o.corner || "")}</th>${Array.from(
            { length: cols },
            (_, c) => `<th>${escapeHtml(o.colHead(c))}</th>`
          ).join("")}</tr></thead>`
        : "";
      const body = grid
        .map((row, r) => {
          const rowHead = o.rowHead ? `<th>${escapeHtml(o.rowHead(r))}</th>` : "";
          const tds = row
            .map((v, c) => {
              const cls = o.cls ? o.cls(r, c, v) || "" : "";
              return `<td class="${cls}" data-r="${r}" data-c="${c}" data-v="${escapeHtml(v)}">${escapeHtml(v)}</td>`;
            })
            .join("");
          return `<tr>${rowHead}${tds}</tr>`;
        })
        .join("");
      return `<div class="dsa-table-wrap"><table class="dsa-table">${head}<tbody>${body}</tbody></table></div>`;
    },

    /** 伪代码 / 关键代码：lines 是字符串数组；active 是高亮行号（数字或数组，从 0 开始） */
    code(lines, active) {
      const activeSet = new Set(Array.isArray(active) ? active : active === undefined ? [] : [active]);
      const body = lines
        .map(
          (line, i) =>
            `<div class="dsa-line ${activeSet.has(i) ? "is-hl" : ""}"><span class="dsa-ln">${i + 1}</span>${line ? escapeHtml(line) : "&nbsp;"}</div>`
        )
        .join("");
      return `<pre class="dsa-code">${body}</pre>`;
    },

    /** 步进日志：只显示最后 max 条（默认 6 条），最新的一条在最下面 */
    log(items, max) {
      const limit = max || 6;
      const shown = items.slice(-limit);
      const body = shown
        .map((item, idx) => `<div class="dsa-log-line ${idx === shown.length - 1 ? "is-latest" : ""}">${escapeHtml(item)}</div>`)
        .join("");
      return `<div class="dsa-log">${body || '<div class="dsa-log-line is-muted">（还没有操作）</div>'}</div>`;
    },

    /** 说明框：tone 取 ""（中性）/ "success"（正确做法）/ "danger"（踩坑） */
    explain(message, tone) {
      return `<div class="lab-explain ${tone || ""}">${message}</div>`;
    },

    /** 一排统计数字：[{ label: "比较", value: 12 }, ...] */
    stats(items) {
      return `<div class="dsa-stats">${items
        .map(
          (it) =>
            `<span class="dsa-stat"><span class="dsa-stat-label">${escapeHtml(it.label)}</span><b>${escapeHtml(String(it.value))}</b></span>`
        )
        .join("")}</div>`;
    },

    /** 竖着叠放的“帧”：调用栈、盘子栈。数组第 0 项画在最上面（= 栈顶）。items = [{ title, body, cls }] */
    frames(items) {
      const body = items
        .map(
          (it) =>
            `<div class="dsa-frame ${it.cls || ""}"><div class="dsa-frame-title">${it.title}</div>${
              it.body ? `<div class="dsa-frame-body">${it.body}</div>` : ""
            }</div>`
        )
        .join("");
      return `<div class="dsa-frames">${body || '<div class="dsa-frame is-empty">（空）</div>'}</div>`;
    },

    /** 两栏布局：左代码 / 右状态，窄屏自动折成单栏。leftWidth 形如 "1fr" 或 "220px" */
    split(leftHtml, rightHtml, leftWidth) {
      return `<div class="dsa-split" style="--dsa-left:${leftWidth || "1fr"}"><div>${leftHtml}</div><div>${rightHtml}</div></div>`;
    },

    /** 一个带小标题的面板 */
    panel(title, bodyHtml, extraClass) {
      return `<div class="dsa-panel ${extraClass || ""}">${title ? `<div class="pane-label">${title}</div>` : ""}${bodyHtml}</div>`;
    }
  };

  return {
    register,
    list,
    get,
    render,
    ui: shared,
    isPlaying: () => timers.size > 0,
    stopAutoplay
  };
})();

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}
