// 第 01 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "01",
  compare: {
    id: "complexity",
    title: "01. 计时与数步数",
    takeaway:
      "秒数只能用来验证趋势，判断复杂度要数步数。六种语言的计时 API 各不相同，但“增长阶”与语言无关：同一个双重循环在哪里都是 O(n²)。",
    snippets: {
      java: `static long timedSum(int n) {
    long start = System.nanoTime();
    long sum = 0;
    for (int i = 0; i < n; i++) {
        sum += i;                       // O(n)
    }
    return (System.nanoTime() - start) / 1_000_000; // 毫秒
}`,
      go: `func timedSum(n int) int64 {
    start := time.Now()
    var sum int64
    for i := 0; i < n; i++ {
        sum += int64(i) // O(n)
    }
    return time.Since(start).Milliseconds()
}`,
      kotlin: `fun timedSum(n: Int): Long {
    val start = System.nanoTime()
    var sum = 0L
    for (i in 0 until n) {
        sum += i.toLong() // O(n)
    }
    return (System.nanoTime() - start) / 1_000_000 // 毫秒
}`,
      python: `import time

def timed_sum(n: int) -> float:
    start = time.perf_counter()
    total = sum(range(n))  # O(n)
    return (time.perf_counter() - start) * 1000  # 毫秒`,
      cpp: `long long timedSum(int n) {
    auto start = std::chrono::steady_clock::now();
    long long sum = 0;
    for (int i = 0; i < n; i++) {
        sum += i;  // O(n)
    }
    auto elapsed = std::chrono::steady_clock::now() - start;
    return std::chrono::duration_cast<std::chrono::milliseconds>(elapsed).count();
}`,
      js: `function timedSum(n) {
  const start = performance.now();
  let sum = 0;
  for (let i = 0; i < n; i++) {
    sum += i; // O(n)
  }
  return performance.now() - start; // 毫秒（带小数）
}`
    }
  },
  quizzes: [
    {
      q: "下面这段代码的时间复杂度是？",
      code: `for (int i = 0; i < n; i++) {
    for (int j = i; j < n; j++) {
        count++;
    }
}`,
      options: ["O(n)", "O(n log n)", "O(n²)", "O(2ⁿ)"],
      answer: 2,
      explain:
        "内层循环执行 n − i 次，总数是 n + (n − 1) + … + 1 = n(n + 1) / 2。虽然不到 n²，但只差一个系数，化简后仍是 O(n²)。"
    },
    {
      q: "关于复杂度，下面哪种说法是正确的？",
      code: "",
      options: [
        "O(1) 的算法在任何输入规模下都比 O(n) 的算法快",
        "ArrayList 的 add 是均摊 O(1)：扩容搬移的代价被大量便宜的追加摊平了",
        "两个 O(n) 的循环前后相连，总复杂度是 O(n²)",
        "递归函数一共调用 n 次，复杂度就一定是 O(n)"
      ],
      answer: 1,
      explain:
        "A 错在只看阶不看常数：n 很小时 O(n²) 的插入排序可能更快。C 错在并列循环是相加：O(n + n) = O(n)，嵌套才相乘。D 错在没算每次调用内部的工作量。"
    }
  ]
};
