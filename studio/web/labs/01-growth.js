// 实验室 01：增长曲线
// 拖动 n，实时比较六种增长阶的步数：n 每加 1，指数阶翻倍，平方阶只多一点，对数阶几乎不动。
DsaLabs.register("growth", {
  lesson: "01",
  title: "增长曲线：同样是 n 个元素，各要走多少步",
  shortTitle: "增长曲线",
  sketch: { src: "assets/dsa-learning-illustrations/01-growth-orders.png", caption: "小黑手绘：六种增长阶的爬山比赛" },

  render(container, ui) {
    const n = state.n;
    const rows = ORDERS.map((o) => ({ ...o, now: o.steps(n), before: o.steps(Math.max(1, n - 1)) }));
    const maxLog = Math.max(...rows.map((r) => Math.log10(r.now + 1)));

    const bars = rows
      .map(
        (r) => `
        <div class="gr-row">
          <span class="gr-name" style="color:${r.color}">${r.name}</span>
          <div class="gr-track"><div class="gr-bar" style="width:${(Math.log10(r.now + 1) / maxLog) * 100}%;background:${r.color}"></div></div>
          <span class="gr-steps">${fmtSteps(r.now)}</span>
        </div>`
      )
      .join("");

    const tableRows = rows
      .map(
        (r) => `<tr>
          <td style="color:${r.color};font-weight:700">${r.name}</td>
          <td>${fmtSteps(r.before)}</td>
          <td><b>${fmtSteps(r.now)}</b></td>
          <td>${r.now === r.before ? "不变" : "× " + fmtRatio(r.now / Math.max(1, r.before))}</td>
          <td>${fmtTime(r.now)}</td>
        </tr>`
      )
      .join("");

    container.innerHTML = `<style>${STYLE}</style>` + ui.card(
      "增长曲线：步数随 n 怎么变",
      "拖动滑块改变输入规模 n。柱子按<b>对数刻度</b>画出（每高一格 = 步数 ×10），右边是精确步数。",
      ui.controls([
        { id: "gr-minus10", label: "− 10" },
        { id: "gr-minus1", label: "− 1" },
        { id: "gr-plus1", label: "+ 1", cls: "btn-primary" },
        { id: "gr-plus10", label: "+ 10" },
        { id: "gr-reset", label: "↺ 重置为 n = 10", cls: "btn-ghost" }
      ]) +
        `<div class="gr-slider">
           <label for="gr-n">n = <b>${n}</b></label>
           <input type="range" id="gr-n" min="1" max="64" value="${n}" />
         </div>
         <div class="gr-bars">${bars}</div>
         <div class="dsa-table-wrap"><table class="dsa-table gr-table">
           <thead><tr><th>增长阶</th><th>n = ${Math.max(1, n - 1)} 时</th><th>n = ${n} 时</th><th>n 加 1 后变成</th><th>按每秒 1 亿步</th></tr></thead>
           <tbody>${tableRows}</tbody>
         </table></div>
         ${ui.explain(state.explain(n), state.tone(n))}`
    );

    const bump = (delta) => () => {
      state.n = Math.min(64, Math.max(1, state.n + delta));
      ui.rerender();
    };
    ui.bind(container, {
      "gr-minus10": bump(-10),
      "gr-minus1": bump(-1),
      "gr-plus1": bump(1),
      "gr-plus10": bump(10),
      "gr-reset": () => {
        state.n = 10;
        ui.rerender();
      }
    });
    ui.on(container, "gr-n", "input", (el) => {
      state.n = Number(el.value);
      ui.rerender();
    });
  }
});

const ORDERS = [
  { name: "O(1)", color: "var(--green)", steps: () => 1, fact: "与 n 无关" },
  { name: "O(log n)", color: "var(--dsa-c5)", steps: (n) => Math.ceil(Math.log2(n)), fact: "n 翻倍才多 1 步" },
  { name: "O(n)", color: "var(--dsa-c1)", steps: (n) => n, fact: "n 翻倍步数翻倍" },
  { name: "O(n log n)", color: "var(--dsa-c3)", steps: (n) => n * Math.ceil(Math.log2(n)), fact: "只比 O(n) 慢一点点" },
  { name: "O(n²)", color: "var(--dsa-c4)", steps: (n) => n * n, fact: "n 翻倍步数变 4 倍" },
  { name: "O(2ⁿ)", color: "var(--dsa-c2)", steps: (n) => Math.pow(2, n), fact: "n 加 1 步数就翻倍" }
];

const state = {
  n: 10,
  explain(n) {
    const exp = Math.pow(2, n);
    if (n >= 64) {
      return "n = 64：O(2ⁿ) 约 1.8 × 10¹⁹ 步，每秒 1 亿步也要算约 5 800 年；而 O(n²) 只要 4 096 步，O(n log n) 只要 384 步。<b>指数阶算法在 n 稍大后就等于算不出来</b>，这就是为什么学算法要先看增长阶。";
    }
    if (n >= 27) {
      return `O(2ⁿ) 已经需要 ${fmtSteps(exp)} 步，<b>超过了每秒 1 亿步</b>——一秒内根本算不完。对比一下：同样这 ${n} 个元素，O(n²) 只要 ${fmtSteps(n * n)} 步，O(n log n) 只要 ${fmtSteps(n * Math.ceil(Math.log2(n)))} 步。`;
    }
    if (n > 10) {
      return `看最后一列：n 每加 1，O(2ⁿ) 就<b>翻一倍</b>，而 O(n²) 只是多 ${2 * n - 1} 步、O(log n) 几乎不动。增长阶的差距就是这样一点点被拉开的。`;
    }
    return "n 很小的时候各种增长阶差别不大，O(n²) 甚至可能比 O(n log n) 的常数更小。<b>复杂度描述的是趋势</b>：把 n 拖到 30 以上，差距会变得非常直观。";
  },
  tone(n) {
    return n >= 64 ? "success" : n >= 27 ? "danger" : "";
  }
};

// 步数：小于 1 万亿用千分位整数，再大用科学计数法
function fmtSteps(x) {
  if (x < 1e12) {
    return String(x).replace(/\B(?=(\d{3})+(?!\d))/g, " ");
  }
  const exp = Math.floor(Math.log10(x));
  const mantissa = (x / Math.pow(10, exp)).toFixed(2);
  return `${mantissa} × 10${superscript(exp)}`;
}

function superscript(number) {
  return String(number)
    .split("")
    .map((ch) => "⁰¹²³⁴⁵⁶⁷⁸⁹"[Number(ch)])
    .join("");
}

function fmtRatio(ratio) {
  if (ratio >= 1000) {
    return fmtSteps(Math.round(ratio));
  }
  return ratio >= 100 ? ratio.toFixed(0) : ratio >= 10 ? ratio.toFixed(1) : ratio.toFixed(2);
}

// 按每秒 1 亿步换算耗时
function fmtTime(steps) {
  const seconds = steps / 1e8;
  if (seconds < 1e-6) return "可忽略";
  if (seconds < 1) return `${(seconds * 1000).toFixed(2)} 毫秒`;
  if (seconds < 60) return `${seconds.toFixed(1)} 秒`;
  if (seconds < 3600) return `${(seconds / 60).toFixed(1)} 分钟`;
  if (seconds < 86400) return `${(seconds / 3600).toFixed(1)} 小时`;
  if (seconds < 31557600) return `${(seconds / 86400).toFixed(1)} 天`;
  const years = seconds / 31557600;
  if (years < 1e4) return `${years.toFixed(0)} 年`;
  if (years < 1e8) return `${(years / 1e4).toPrecision(3)} 万年`;
  return `${(years / 1e8).toPrecision(3)} 亿年`;
}

const STYLE = `
.gr-slider { display: flex; align-items: center; gap: 14px; margin: 10px 0 14px; font-size: 15px; }
.gr-slider label { white-space: nowrap; min-width: 64px; }
.gr-slider input[type="range"] { flex: 1; accent-color: var(--dsa-accent); }
.gr-bars { display: grid; gap: 9px; margin: 10px 0 16px; }
.gr-row { display: grid; grid-template-columns: 96px 1fr 120px; align-items: center; gap: 10px; }
.gr-name { font-family: var(--font-mono); font-size: 13px; font-weight: 700; text-align: right; }
.gr-track { height: 16px; border-radius: 8px; background: var(--muted); overflow: hidden; }
.gr-bar { height: 100%; border-radius: 8px; transition: width 0.18s ease; min-width: 3px; }
.gr-steps { font-family: var(--font-mono); font-size: 12.5px; text-align: right; color: var(--lesson-body); }
.gr-table td { text-align: right; }
.gr-table td:first-child { text-align: center; }
@media (max-width: 760px) { .gr-row { grid-template-columns: 76px 1fr 92px; } .gr-steps { font-size: 11.5px; } }
`;
