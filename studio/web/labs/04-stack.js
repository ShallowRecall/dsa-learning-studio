// 实验室 04：括号匹配与单调栈
// 模式一：逐字符看括号怎么入栈、出栈、配对；模式二：用单调栈一次扫描算出“下一个更暖的天”。
DsaLabs.register("stack", {
  lesson: "04",
  title: "栈：括号匹配与单调栈",
  shortTitle: "括号匹配与单调栈",
  sketch: { src: "assets/dsa-learning-illustrations/04-stack-brackets.png", caption: "小黑手绘：一摞盘子——最近的左括号最先被匹配" },

  render(container, ui) {
    activeUi = ui; // 单步 / 重置时要靠它重绘
    const s = state;
    const isBrackets = s.mode === "brackets";
    const done = s.done;

    let stage;
    if (isBrackets) {
      const chars = s.text.split("");
      const stackCells =
        s.stack.length > 0
          ? ui.cells(s.stack, { marks: { top: s.stack.length - 1 }, compact: true })
          : '<div class="muted" style="margin:8px 0">（空栈）</div>';
      stage =
        ui.panel("字符串（高亮的是正在读的字符；非括号字符直接跳过）", ui.cells(chars, {
          compact: true,
          idx: true,
          cls: (c, i) => (i === s.pos && !done ? "is-compare" : i < s.pos || done ? "is-dim" : "")
        })) +
        ui.split(ui.panel("栈（右端是栈顶）", stackCells), ui.panel("每一步在做什么", ui.log(s.log, 7)), "1fr");
    } else {
      const stackCells =
        s.indices.length > 0
          ? ui.cells(
              s.indices,
              {
                compact: true,
                text: (j) => `第${j}天`,
                idx: (k) => `${s.temps[s.indices[k]]}°`
              }
            )
          : '<div class="muted" style="margin:8px 0">（空栈）</div>';
      stage =
        ui.panel("每日温度（柱子高度 = 温度；绿色是已经等到更暖的天）", ui.bars(s.temps, {
          cls: (t, i) => (s.result[i] > 0 ? "is-sorted" : i === s.i && !done ? "is-active" : "")
        })) +
        ui.panel("结果：还要等几天才更暖（0 表示再也没有）", ui.cells(s.result, { compact: true })) +
        ui.panel(
          "栈里存的是“天的下标”，对应的温度从栈底到栈顶单调递减",
          stackCells + (s.indices.length ? `<div class="muted" style="margin-top:6px">温度：${s.indices.map((j) => s.temps[j] + "°").join(" → ")}</div>` : "")
        ) +
        ui.panel("每一步在做什么", ui.log(s.log, 7));
    }

    container.innerHTML = ui.card(
      isBrackets ? "括号匹配：左括号入栈，右括号找栈顶配对" : "每日温度：单调栈一次扫描",
      isBrackets
        ? "只有 6 种括号参与匹配：<code>(</code> <code>[</code> <code>{</code> 入栈；<code>)</code> <code>]</code> <code>}</code> 必须与<b>栈顶</b>配对后出栈。改一下上面的字符串试试。"
        : "对每一天，只要<b>栈顶那天</b>比今天冷，它就等到了更暖的天（出栈）；然后把今天入栈。栈里的温度始终单调递减，所以每个元素最多入栈、出栈各一次：O(n)。",
      ui.fields(
        ui.select(
          "st-mode",
          [
            { value: "brackets", label: "括号匹配" },
            { value: "temperatures", label: "每日温度（单调栈）" }
          ],
          s.mode,
          "模式"
        ) + (isBrackets ? ui.textInput("st-input", s.text, 18, "括号串") : "")
      ) +
        ui.stepperBar(done) +
        ui.stats(
          isBrackets
            ? [
                { label: "已读字符", value: s.pos },
                { label: "栈的大小", value: s.stack.length },
                { label: "已配对", value: s.pairs },
                { label: "结论", value: done ? verdictText(s.verdict) : "读入中" }
              ]
            : [
                { label: "当前是第几天", value: done ? "—" : s.i },
                { label: "栈的大小", value: s.indices.length },
                { label: "出栈次数", value: s.pops },
                { label: "已确定结果", value: s.result.filter((r) => r > 0).length + " / " + s.result.length }
              ]
        ) +
        stage +
        ui.explain(explainText(s), done ? (s.verdict === "balanced" ? "success" : "danger") : "") +
        (isBrackets
          ? `<div class="st-result" data-balanced="${s.verdict === "balanced"}" data-verdict="${s.verdict}" data-stack="${s.stack.join("")}"></div>`
          : `<div class="st-result" data-result="${s.result.join(",")}" data-done="${done}"></div>`)
    );

    ui.on(container, "st-mode", "change", (el) => {
      s.mode = el.value;
      restart();
    });
    if (isBrackets) {
      ui.on(container, "st-input", "change", (el) => {
        s.text = el.value;
        restart();
      });
    }
    ui.bindStepper(container, MACHINE);
  }
});

const esc = (text) => DsaLabs.ui.esc(text);

// ---------------------------------------------------------------- 两个算法（生成器）

const OPEN = "([{";
const CLOSE = ")]}";
const CLOSING = { "(": ")", "[": "]", "{": "}" };

/** 括号匹配：返回 "balanced" | "mismatch" | "unclosed"。 */
function* bracketSteps(s) {
  for (let i = 0; i < s.text.length; i++) {
    const ch = s.text[i];
    if (OPEN.includes(ch)) {
      s.pos = i;
      s.stack.push(ch);
      yield { msg: `第 ${i} 个字符是左括号 ${ch}：入栈，等着与它配对的 ${CLOSING[ch]}` };
    } else if (CLOSE.includes(ch)) {
      s.pos = i;
      const top = s.stack[s.stack.length - 1];
      if (top !== undefined && CLOSING[top] === ch) {
        s.stack.pop();
        s.pairs++;
        yield { msg: `第 ${i} 个字符是右括号 ${ch}，栈顶正好是 ${top}：配对成功，出栈` };
      } else {
        s.verdict = "mismatch";
        yield {
          msg:
            top === undefined
              ? `第 ${i} 个字符是右括号 ${ch}，但栈是空的：没有左括号与它配对 → 不匹配`
              : `第 ${i} 个字符是右括号 ${ch}，但栈顶是 ${top}（它等的是 ${CLOSING[top]}）→ 不匹配`,
          final: true
        };
        return;
      }
    }
    // 其他字符：不参与匹配，直接跳过
  }
  s.pos = s.text.length;
  if (s.stack.length > 0) {
    s.verdict = "unclosed";
    yield { msg: `字符串读完，栈里还剩 ${s.stack.length} 个没闭合的左括号：${s.stack.join(" ")} → 不匹配`, final: true };
    return;
  }
  s.verdict = "balanced";
  yield { msg: "字符串读完，栈是空的：每个左括号都找到了与它配对的右括号", final: true };
}

/** 每日温度（LeetCode 739）：栈里存下标，对应温度单调递减。 */
function* temperatureSteps(s) {
  for (let i = 0; i < s.temps.length; i++) {
    s.i = i;
    yield { msg: `到第 ${i} 天（${s.temps[i]}°）：看栈顶那天有没有等到更暖的天` };
    while (s.indices.length > 0 && s.temps[s.indices[s.indices.length - 1]] < s.temps[i]) {
      const j = s.indices.pop();
      s.pops++;
      s.result[j] = i - j;
      yield { msg: `栈顶是第 ${j} 天（${s.temps[j]}°），今天更暖 → 出栈：第 ${j} 天等了 ${i - j} 天` };
    }
    s.indices.push(i);
    yield { msg: `第 ${i} 天入栈：栈内温度 ${s.indices.map((k) => s.temps[k] + "°").join(" → ")}，仍然单调递减` };
  }
  yield { msg: `扫描结束。栈里剩下的 ${s.indices.length} 天后面再也没有更暖的日子，结果保持 0`, final: true };
}

// ---------------------------------------------------------------- 状态与步进

const state = {
  mode: "brackets",
  text: "{[()]}()",
  // 括号匹配
  pos: 0,
  stack: [],
  pairs: 0,
  verdict: "",
  // 每日温度
  temps: [73, 74, 75, 71, 69, 72, 76, 73],
  indices: [],
  result: [],
  pops: 0,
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
  s.verdict = "";
  s.log = [];
  s.stack = [];
  s.pairs = 0;
  if (s.mode === "brackets") {
    s.pos = 0;
    s.log = [`准备读入 “${s.text}”（${s.text.length} 个字符）`];
    s.gen = bracketSteps(s);
  } else {
    s.temps = [73, 74, 75, 71, 69, 72, 76, 73];
    s.indices = [];
    s.result = new Array(s.temps.length).fill(0);
    s.pops = 0;
    s.i = 0;
    s.log = ["温度（°F）：73 74 75 71 69 72 76 73，从第 0 天开始扫描"];
    s.gen = temperatureSteps(s);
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
  if (next.value.final) s.done = true; // 给出结论的这一步就是最后一步
}

const MACHINE = {
  reset: restart,
  step: () => {
    step();
    activeUi.rerender();
  },
  isDone: () => state.done
};

function verdictText(verdict) {
  return { balanced: "匹配", mismatch: "不匹配（括号配错）", unclosed: "不匹配（有左括号没闭合）" }[verdict] || "—";
}

function explainText(s) {
  if (s.done) {
    if (s.mode === "brackets") {
      return s.verdict === "balanced"
        ? `<b>匹配。</b>一共配对 ${s.pairs} 对。栈的关键作用是“记住最近的、还没配对的左括号”：右括号永远只和栈顶比，所以时间 O(n)、空间 O(n)。`
        : `<b>${verdictText(s.verdict)}。</b>只看括号的总数是不够的——顺序错了照样不匹配，必须用栈记住嵌套关系。`;
    }
    return `<b>完成。</b>每个下标最多入栈一次、出栈一次，所以虽然有个 while 循环，总代价仍是 O(n)。结果是 [${s.result.join(", ")}]。`;
  }
  const last = esc(s.log[s.log.length - 1] || "");
  if (s.mode === "brackets") {
    return `${last}<br/><span class="muted">栈顶永远是“最近一个还没配对”的左括号——后进先出正好对应括号的嵌套。</span>`;
  }
  return `${last}<br/><span class="muted">栈里存下标而不是温度，才能算出“等了几天”。栈内温度单调递减，是单调栈的典型特征。</span>`;
}

start();
