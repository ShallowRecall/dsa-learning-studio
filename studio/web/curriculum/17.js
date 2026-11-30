// 第 17 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "17",
  compare: {
    id: "dp",
    title: "17. 0-1 背包（一维滚动数组）",
    takeaway:
      "动态规划的“表”在六种语言里都是一个数组，转移方程也一字不差：dp[c] = max(dp[c], dp[c - w] + v)，容量从大到小遍历。差别只在建数组的写法（Java 要 new，Go 用 make，JS 用 new Array().fill(0)）以及倒序循环的语法（Kotlin 的 downTo、Python 的 range 负步长）。",
    snippets: {
      java: `// Java：一维滚动数组；容量从大到小，保证每件物品只放一次。时间 O(n·C)，额外空间 O(C)
static int knapsack(int[] weights, int[] values, int capacity) {
    int[] dp = new int[capacity + 1]; // dp[c] = 容量为 c 时的最大价值，new 出来全是 0
    for (int i = 0; i < weights.length; i++) {
        for (int c = capacity; c >= weights[i]; c--) { // 从大到小：dp[c - w] 还是上一轮的值
            dp[c] = Math.max(dp[c], dp[c - weights[i]] + values[i]);
        }
    }
    return dp[capacity];
}`,
      go: `// Go：make 出来的切片元素初始就是 0，不用再清零
func knapsack(weights, values []int, capacity int) int {
	dp := make([]int, capacity+1) // dp[c] = 容量为 c 时的最大价值
	for i, w := range weights {
		v := values[i]
		for c := capacity; c >= w; c-- { // 从大到小：每件物品只放一次
			dp[c] = max(dp[c], dp[c-w]+v) // max 是 Go 1.21 起的内置函数
		}
	}
	return dp[capacity]
}`,
      kotlin: `// Kotlin：IntArray(n) 的元素初始就是 0；downTo 是倒序区间
fun knapsack(weights: IntArray, values: IntArray, capacity: Int): Int {
    val dp = IntArray(capacity + 1) // dp[c] = 容量为 c 时的最大价值
    for (i in weights.indices) {
        val w = weights[i]
        val v = values[i]
        for (c in capacity downTo w) { // 从大到小：dp[c - w] 还是上一轮的值
            dp[c] = maxOf(dp[c], dp[c - w] + v)
        }
    }
    return dp[capacity]
}`,
      python: `# Python：range 用负步长倒序；先算右边再赋值，读到的 dp[c - w] 仍是上一轮的值
def knapsack(weights: list, values: list, capacity: int) -> int:
    dp = [0] * (capacity + 1)  # dp[c] = 容量为 c 时的最大价值
    for w, v in zip(weights, values):
        for c in range(capacity, w - 1, -1):  # 从 capacity 递减到 w
            dp[c] = max(dp[c], dp[c - w] + v)
    return dp[capacity]`,
      cpp: `// C++：vector<int>(n, 0) 建表；倒序循环变量用 int，不要用 size_t（减到 -1 会下溢）
int knapsack(const vector<int>& weights, const vector<int>& values, int capacity) {
    vector<int> dp(capacity + 1, 0); // dp[c] = 容量为 c 时的最大价值
    for (size_t i = 0; i < weights.size(); i++) {
        int w = weights[i], v = values[i];
        for (int c = capacity; c >= w; c--) { // 从大到小：每件物品只放一次
            dp[c] = max(dp[c], dp[c - w] + v);
        }
    }
    return dp[capacity];
}`,
      js: `// JS：new Array(n).fill(0) 建表（new Array(n) 里面是空槽，必须 fill）
function knapsack(weights, values, capacity) {
  const dp = new Array(capacity + 1).fill(0); // dp[c] = 容量为 c 时的最大价值
  for (let i = 0; i < weights.length; i++) {
    const w = weights[i];
    const v = values[i];
    for (let c = capacity; c >= w; c--) { // 从大到小：每件物品只放一次
      dp[c] = Math.max(dp[c], dp[c - w] + v);
    }
  }
  return dp[capacity];
}`
    }
  },
  quizzes: [
    {
      q: "下面这段代码把 0-1 背包的一维数组写成了容量从小到大遍历。只有一件物品（重量 2、价值 12），输出是？",
      code: `int[] dp = new int[6];
int w = 2, v = 12;
for (int c = w; c <= 5; c++) { // 容量从小到大
    dp[c] = Math.max(dp[c], dp[c - w] + v);
}
System.out.println(java.util.Arrays.toString(dp));`,
      options: ["[0, 0, 12, 12, 12, 12]", "[0, 0, 12, 12, 24, 24]", "[0, 0, 12, 12, 24, 36]", "[0, 12, 12, 12, 12, 12]"],
      answer: 1,
      explain:
        "从小到大时，算 dp[4] 读到的 dp[2] 已经是这一轮更新过的 12，于是同一件物品被放了两次，得到 24；dp[5] 读到 dp[3] = 12，也是 24。第一项是从大到小（正确的 0-1 背包）的结果：读到的 dp[c - w] 还是上一轮的值。从小到大对应的是完全背包，每件物品可以放任意次。"
    },
    {
      q: "关于动态规划，下面哪种说法是正确的？",
      code: "",
      options: [
        "0-1 背包压成一维后容量必须从大到小遍历，因为每个状态依赖的是上一行中更小的下标",
        "记忆化搜索与递推的复杂度不同，递推一定更快",
        "能用贪心解决的问题也都能用动态规划，所以两者没有区别",
        "朴素递归算爬楼梯很慢，是因为它的子问题互不重叠"
      ],
      answer: 0,
      explain:
        "一维数组里 dp[c] 依赖 dp[c - w]：从大到小时它还没被这一轮改写，等价于二维表的上一行。第二项错在两者复杂度相同，记忆化只算用得到的状态，递推省去递归开销，谁更快要看具体问题。第三项错在贪心每步只留一个选择，动态规划要把所有选择都算一遍。第四项正好说反：慢的原因是子问题大量重叠却被重复计算。"
    }
  ]
};
