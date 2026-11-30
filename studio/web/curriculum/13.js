// 第 13 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "13",
  compare: {
    id: "graph",
    title: "13. 邻接表的构建与 BFS",
    takeaway:
      "六种语言都没有现成的图类型，邻接表都是用最基础的容器拼出来的。BFS 的逻辑到处一样，差别只在队列：Java 用 ArrayDeque，Python 用 collections.deque，Go 和 JS 要拿切片或数组自己当队列，JS 的 shift() 是 O(n)。",
    snippets: {
      java: `// Java：邻接表 = List<List<Integer>>，队列用 ArrayDeque（两端的入队出队都是 O(1)）
static List<Integer> bfsOrder(int n, int[][] edges, int start) {
    List<List<Integer>> graph = new ArrayList<>();
    for (int i = 0; i < n; i++) graph.add(new ArrayList<>());   // graph.get(u) 是 u 的邻居
    for (int[] e : edges) {                                     // 无向边存两次
        graph.get(e[0]).add(e[1]);
        graph.get(e[1]).add(e[0]);
    }
    boolean[] visited = new boolean[n];
    List<Integer> order = new ArrayList<>();
    ArrayDeque<Integer> queue = new ArrayDeque<>();
    queue.offer(start);
    visited[start] = true;                                      // 入队时就标记，避免重复入队
    while (!queue.isEmpty()) {
        int u = queue.poll();
        order.add(u);
        for (int v : graph.get(u)) {
            if (!visited[v]) { visited[v] = true; queue.offer(v); }
        }
    }
    return order;
}`,
      go: `// Go：邻接表就是切片的切片；标准库没有队列，用切片当队列（queue[0] 是队首，queue[1:] 出队是 O(1)）
func bfsOrder(n int, edges [][]int, start int) []int {
	graph, visited := make([][]int, n), make([]bool, n)
	for _, e := range edges {
		graph[e[0]] = append(graph[e[0]], e[1]) // 无向边存两次
		graph[e[1]] = append(graph[e[1]], e[0])
	}
	order, queue := []int{}, []int{start}
	visited[start] = true
	for len(queue) > 0 {
		u := queue[0]
		queue, order = queue[1:], append(order, u) // 出队
		for _, v := range graph[u] {
			if !visited[v] {
				visited[v], queue = true, append(queue, v) // 入队时就标记
			}
		}
	}
	return order
}`,
      kotlin: `// Kotlin：邻接表是 List<MutableList<Int>>，队列用 kotlin.collections.ArrayDeque（addLast / removeFirst）
fun bfsOrder(n: Int, edges: Array<IntArray>, start: Int): List<Int> {
    val graph = List(n) { mutableListOf<Int>() }          // graph[u] 是 u 的邻居
    for (e in edges) {
        graph[e[0]].add(e[1])                             // 无向边存两次
        graph[e[1]].add(e[0])
    }
    val visited = BooleanArray(n).also { it[start] = true }   // 入队时就标记，避免重复入队
    val order = mutableListOf<Int>()
    val queue = ArrayDeque(listOf(start))
    while (queue.isNotEmpty()) {
        val u = queue.removeFirst()
        order.add(u)
        for (v in graph[u]) if (!visited[v]) {
            visited[v] = true
            queue.addLast(v)
        }
    }
    return order
}`,
      python: `from collections import defaultdict, deque

# Python：邻接表用 defaultdict(list)（按键自动创建空列表）；队列用 collections.deque，popleft 是 O(1)
def bfs_order(n, edges, start):
    graph = defaultdict(list)
    for u, v in edges:
        graph[u].append(v)        # 无向边存两次
        graph[v].append(u)
    visited = [False] * n
    order = []
    queue = deque([start])
    visited[start] = True         # 入队时就标记，避免重复入队
    while queue:
        u = queue.popleft()       # 左端出队，O(1)；别用 list.pop(0)（O(n)）
        order.append(u)
        for v in graph[u]:
            if not visited[v]:
                visited[v] = True
                queue.append(v)
    return order`,
      cpp: `// C++：邻接表是 vector<vector<int>>；队列用 std::queue（push 入队，pop() 出队但没有返回值）
vector<int> bfsOrder(int n, const vector<vector<int>>& edges, int start) {
    vector<vector<int>> graph(n);                       // graph[u] 是 u 的邻居
    for (const auto& e : edges) {
        graph[e[0]].push_back(e[1]);                    // 无向边存两次
        graph[e[1]].push_back(e[0]);
    }
    vector<char> visited(n, 0);                         // 0 没访问，1 访问过
    vector<int> order;
    queue<int> q;
    visited[start] = 1;                                 // 入队时就标记，避免重复入队
    q.push(start);
    while (!q.empty()) {
        int u = q.front();                              // front() 只看不取
        q.pop();                                        // pop() 没有返回值，和 priority_queue 一样
        order.push_back(u);
        for (int v : graph[u]) {
            if (!visited[v]) { visited[v] = 1; q.push(v); }
        }
    }
    return order;
}`,
      js: `// JS：邻接表是数组的数组；没有内置队列，用数组 + 头指针 head 代替（shift() 是 O(n)，不要用）
function bfsOrder(n, edges, start) {
  const graph = Array.from({ length: n }, () => []);   // graph[u] 是 u 的邻居
  for (const [u, v] of edges) {
    graph[u].push(v);                                   // 无向边存两次
    graph[v].push(u);
  }
  const visited = new Array(n).fill(false);
  const order = [], queue = [start];
  let head = 0;
  visited[start] = true;                                // 入队时就标记，避免重复入队
  while (head < queue.length) {
    const u = queue[head++];                            // 出队：只移动 head，O(1)
    order.push(u);
    for (const v of graph[u]) {
      if (!visited[v]) { visited[v] = true; queue.push(v); }
    }
  }
  return order;
}`
    }
  },
  quizzes: [
    {
      q: "graph = [[2, 1], [0], [0, 3], [2]]，调用 dfs(graph, 0, new boolean[4], order) 之后，order 是？",
      code: `static void dfs(List<List<Integer>> graph, int v, boolean[] visited, List<Integer> order) {
    visited[v] = true;
    order.add(v);
    for (int next : graph.get(v)) {
        if (!visited[next]) dfs(graph, next, visited, order);
    }
}`,
      options: ["[0, 1, 3, 2]", "[0, 1, 2, 3]", "[0, 2, 3, 1]", "[3, 2, 1, 0]"],
      answer: 2,
      explain:
        "DFS 按邻接表的顺序深入：先访问 0，它的邻居是 [2, 1]，先走 2；2 的邻居 [0, 3] 里 0 已访问，走 3；3 的邻居只有 2，已访问，退回 2，再退回 0，最后走 1，得到 [0, 2, 3, 1]。A 不可能：顶点 1 只有邻居 0，走到 1 之后只能退回 0，下一个轮到的只能是 2。B 是邻居按升序处理时的顺序（恰好也是这张图的 BFS 顺序），说明 DFS 的结果取决于邻接表。D 是顶点离开的顺序（后序），题目问的是到达的顺序。"
    },
    {
      q: "关于图的遍历，下面哪种说法是正确的？",
      code: "",
      options: [
        "BFS 用栈、DFS 用队列",
        "在无权图里从起点做 BFS，第一次到达某个顶点时经过的边数就是最短路径的边数",
        "拓扑排序对任何有向图都成立",
        "DFS 的访问顺序与邻接表里邻居的顺序无关"
      ],
      answer: 1,
      explain:
        "B 对：队列保证离起点近的顶点先被处理，所以第一次到达时走的边数一定最少，这也是 BFS 能求无权图最短路径的原因。A 把两种结构说反了：BFS 用队列，DFS 用栈或递归。C 错在只有有向无环图才有拓扑序，有环时 Kahn 排出的顶点会少于 n 个。D 错在 DFS 总是按邻接表的顺序挑下一个邻居，顺序不同结果就不同。"
    }
  ]
};
