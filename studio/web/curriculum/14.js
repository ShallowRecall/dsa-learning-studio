// 第 14 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "14",
  compare: {
    id: "shortest_path",
    title: "14. 带优先队列的 Dijkstra",
    takeaway:
      "Dijkstra 的逻辑在六种语言里一模一样：小顶堆按“当前距离”取最小，弹出即确定，再用它松弛邻居。会走样的是两处：堆的方向（C++ 的 priority_queue 默认是大根堆，Go 和 JS 得自己动手）和堆里没有“修改优先级”的操作，只能重复入堆、出堆时跳过过期记录。",
    snippets: {
      java: `// Dijkstra（小顶堆版）：graph.get(u) 是从 u 出发的边 {v, w}；返回 src 到各顶点的最短距离，到不了的是 -1
static int[] dijkstra(List<List<int[]>> graph, int src) {
    int n = graph.size();
    int[] dist = new int[n];
    Arrays.fill(dist, Integer.MAX_VALUE);         // 先当成无穷大；下面做加法时 dist[u] 一定已经是有限值
    dist[src] = 0;
    PriorityQueue<int[]> heap = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1])); // {顶点, 距离}
    heap.offer(new int[]{src, 0});                // offer 入堆
    while (!heap.isEmpty()) {
        int[] top = heap.poll();                  // poll 出堆：距离最小的那条记录
        int u = top[0];
        if (top[1] > dist[u]) continue;           // 过期记录：更短的路已经让 u 出堆过一次
        for (int[] e : graph.get(u)) {
            if (dist[u] + e[1] < dist[e[0]]) {    // 松弛：经过 u 走到邻居 e[0] 是否更近
                dist[e[0]] = dist[u] + e[1];
                heap.offer(new int[]{e[0], dist[e[0]]});   // 没有“修改优先级”，只能再入堆一次
            }
        }
    }
    for (int i = 0; i < n; i++) if (dist[i] == Integer.MAX_VALUE) dist[i] = -1;
    return dist;
}`,
      go: `// Go：container/heap 不是现成的堆，要给自己的切片类型实现 5 个方法
type pair struct{ dist, vertex int }
type minHeap []pair

func (h minHeap) Len() int           { return len(h) }
func (h minHeap) Less(i, j int) bool { return h[i].dist < h[j].dist } // 小的在前：小顶堆
func (h minHeap) Swap(i, j int)      { h[i], h[j] = h[j], h[i] }
func (h *minHeap) Push(x any)        { *h = append(*h, x.(pair)) } // 由 heap.Push 回调，对应 Java 的 offer
func (h *minHeap) Pop() any { // 去掉并返回末尾元素，由 heap.Pop 回调
	old := *h
	x := old[len(old)-1]
	*h = old[:len(old)-1]
	return x
}

// Dijkstra：graph[u] 是从 u 出发的边 {v, w}；返回 src 到各顶点的最短距离，到不了的是 -1
func dijkstra(graph [][][2]int, src int) []int {
	const inf = math.MaxInt / 2
	dist := make([]int, len(graph))
	for i := range dist {
		dist[i] = inf
	}
	dist[src] = 0
	h := &minHeap{{0, src}}
	for h.Len() > 0 {
		top := heap.Pop(h).(pair) // 返回 any，要自己断言类型
		u := top.vertex
		if top.dist > dist[u] {
			continue // 过期记录
		}
		for _, e := range graph[u] {
			if d := dist[u] + e[1]; d < dist[e[0]] {
				dist[e[0]] = d
				heap.Push(h, pair{d, e[0]})
			}
		}
	}
	for i, d := range dist {
		if d == inf {
			dist[i] = -1
		}
	}
	return dist
}`,
      kotlin: `// Kotlin 标准库没有优先队列：在 JVM 上直接用 java.util.PriorityQueue（它不在默认导入里，要写全限定名）
// graph[u] 是从 u 出发的边（to to weight 的 Pair）；返回 src 到各顶点的最短距离，到不了的是 -1
fun dijkstra(graph: List<List<Pair<Int, Int>>>, src: Int): IntArray {
    val inf = Int.MAX_VALUE
    val dist = IntArray(graph.size) { inf }
    dist[src] = 0
    val heap = java.util.PriorityQueue<Pair<Int, Int>>(compareBy { it.first }) // (距离, 顶点)
    heap.offer(0 to src)
    while (heap.isNotEmpty()) {
        val (d, u) = heap.poll()               // 解构 Pair：d 是距离，u 是顶点
        if (d > dist[u]) continue              // 过期记录
        for ((v, w) in graph[u]) {
            val nd = d + w
            if (nd < dist[v]) {
                dist[v] = nd
                heap.offer(nd to v)
            }
        }
    }
    for (i in dist.indices) if (dist[i] == inf) dist[i] = -1
    return dist
}`,
      python: `import heapq

# Python：heapq 没有独立的堆对象，直接在 list 上做最小堆；元组 (距离, 顶点) 天然先比距离
# graph[u] 是从 u 出发的边 (v, w)；返回 src 到各顶点的最短距离，到不了的是 -1
def dijkstra(graph, src):
    inf = float("inf")
    dist = [inf] * len(graph)
    dist[src] = 0
    heap = [(0, src)]
    while heap:
        d, u = heapq.heappop(heap)     # 取出距离最小的 (距离, 顶点)
        if d > dist[u]:
            continue                   # 过期记录
        for v, w in graph[u]:
            nd = d + w
            if nd < dist[v]:
                dist[v] = nd
                heapq.heappush(heap, (nd, v))   # 与 Java 的 offer 对应
    return [-1 if d == inf else d for d in dist]`,
      cpp: `// C++：priority_queue 默认是大根堆；要小顶堆，第三个模板参数传 greater（第二个是底层容器，必须一起写）
// graph[u] 是从 u 出发的边 {v, w}；返回 src 到各顶点的最短距离，到不了的是 -1
vector<int> dijkstra(const vector<vector<pair<int, int>>>& graph, int src) {
    const int inf = INT_MAX / 2;   // 不直接用 INT_MAX：两个“无穷大”相加会溢出（有符号溢出是未定义行为）
    int n = static_cast<int>(graph.size());
    vector<int> dist(n, inf);
    priority_queue<pair<int, int>, vector<pair<int, int>>, greater<pair<int, int>>> heap;   // {距离, 顶点}
    dist[src] = 0;
    heap.push({0, src});           // push 入堆
    while (!heap.empty()) {
        auto [d, u] = heap.top();  // top() 只看不取
        heap.pop();                // pop() 取出但没有返回值
        if (d > dist[u]) continue; // 过期记录
        for (auto [v, w] : graph[u]) {
            if (d + w < dist[v]) {
                dist[v] = d + w;
                heap.push({dist[v], v});
            }
        }
    }
    for (int& d : dist) if (d == inf) d = -1;
    return dist;
}`,
      js: `// JS 没有内置堆：在数组上手写，堆里存 [距离, 顶点]，按距离比较
function heapPush(a, item) {                 // 对应 offer：放到末尾后上浮
  a.push(item);
  for (let i = a.length - 1; i > 0 && a[(i - 1) >> 1][0] > a[i][0]; i = (i - 1) >> 1) {
    [a[i], a[(i - 1) >> 1]] = [a[(i - 1) >> 1], a[i]];
  }
}
function heapPop(a) {                         // 对应 poll：末尾元素顶到根，再下沉
  const top = a[0], last = a.pop();
  if (a.length > 0) {
    a[0] = last;
    for (let i = 0, m = -1; m !== i; i = m) {
      const l = 2 * i + 1, r = l + 1;
      m = l < a.length && a[l][0] < a[i][0] ? l : i;
      if (r < a.length && a[r][0] < a[m][0]) m = r;
      [a[i], a[m]] = [a[m], a[i]];
    }
  }
  return top;
}

// Dijkstra：graph[u] 是从 u 出发的边 [v, w]；返回 src 到各顶点的最短距离，到不了的是 -1
function dijkstra(graph, src) {
  const inf = Infinity;
  const dist = graph.map(() => inf);
  dist[src] = 0;
  const heap = [];
  heapPush(heap, [0, src]);                   // [距离, 顶点]
  while (heap.length > 0) {
    const [d, u] = heapPop(heap);
    if (d > dist[u]) continue;                // 过期记录
    for (const [v, w] of graph[u]) {
      if (d + w < dist[v]) {
        dist[v] = d + w;
        heapPush(heap, [dist[v], v]);
      }
    }
  }
  return dist.map((d) => (d === inf ? -1 : d));
}`
    }
  },
  quizzes: [
    {
      q: "边权非负的有向图如下，用本课的 dijkstra（小顶堆，距离相同时顶点编号小的先出堆）从顶点 0 出发，输出是？",
      code: `int[][] edges = {{0, 1, 1}, {0, 2, 4}, {1, 2, 2}, {1, 3, 7}, {2, 3, 1}};
List<List<Edge>> graph = buildGraph(4, edges);
System.out.println(Arrays.toString(dijkstra(graph, 0)));`,
      options: ["[0, 1, 3, 4]", "[0, 1, 4, 5]", "[0, 1, 4, 8]", "[0, 1, 3, 8]"],
      answer: 0,
      explain:
        "先确定 0（0），再确定 1（1）；2 有直达的 4，但绕道 1 只要 1 + 2 = 3；3 从 1 直达要 1 + 7 = 8，绕道 2 只要 3 + 1 = 4。所以是 [0, 1, 3, 4]。B 相当于漏了 1 → 2 这条边：2 取直达的 4，3 再由 2 更新成 4 + 1 = 5。C 是 2 和 3 都只看了直达边。D 是 2 被 1 更新了，但 3 只看了直达边 1 → 3。"
    },
    {
      q: "关于 Dijkstra、Bellman-Ford、Floyd-Warshall 与 Kruskal，下面哪种说法是正确的？",
      code: "",
      options: [
        "Dijkstra 只要边权都是整数，就允许出现负权边",
        "Floyd-Warshall 的三重循环里，中转点 k 必须放在最外层",
        "堆优化的 Dijkstra 里，每个顶点只会入堆一次",
        "Kruskal 按权重从大到小处理边，两端已经连通的边也要选"
      ],
      answer: 1,
      explain:
        "B 对：k 的含义是“允许经过顶点 k 中转”，必须等以 k 为中转的一整轮更新全部做完，才轮到下一个中转点。把 k 放到最内层，在只有 3 条边 1 → 0、2 → 3、3 → 1 的图上，2 到 0 会被算成不可达，而正确答案是 9。A 错在 Dijkstra 依赖“先确定的顶点距离不会再变小”，负权边会破坏这个前提：本课的反例里 0 到 2 被算成 4，正确是 1。C 错在一个顶点的距离每变小一次就要再入堆一次，出堆时发现是过期记录才跳过。D 错在方向反了：Kruskal 从小到大处理边，两端已经连通的边选了会成环，必须跳过。"
    }
  ]
};
