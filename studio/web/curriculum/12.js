// 第 12 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "12",
  compare: {
    id: "heap",
    title: "12. 最小堆的插入与取出",
    takeaway:
      "Java、Go、Python 的默认方向都是最小堆，C++ 的 priority_queue 默认却是大根堆，JS 没有内置堆。下标公式六种语言都一样：parent = (i - 1) / 2，孩子是 2i + 1、2i + 2。",
    snippets: {
      java: `// Java：PriorityQueue 默认就是最小堆，offer 入堆、poll 取出最小值，都是 O(log n)
static List<Integer> ascendingByHeap(int[] values) {
    PriorityQueue<Integer> heap = new PriorityQueue<>();   // 自然顺序 → 最小堆
    for (int v : values) {
        heap.offer(v);                                     // 上浮
    }
    List<Integer> out = new ArrayList<>();
    while (!heap.isEmpty()) {
        out.add(heap.poll());                              // 取出最小值，末尾元素顶上来后下沉
    }
    return out;                                            // 升序
}`,
      go: `// Go：container/heap 不是泛型容器，而是“对你的切片类型”做堆操作的一组函数。
// 你的类型要实现 heap.Interface；Less 定义的是最小堆。
type intHeap []int

func (h intHeap) Len() int           { return len(h) }
func (h intHeap) Less(i, j int) bool { return h[i] < h[j] } // 小的在前 → 最小堆
func (h intHeap) Swap(i, j int)      { h[i], h[j] = h[j], h[i] }
func (h *intHeap) Push(x any)        { *h = append(*h, x.(int)) } // 由 heap 包回调，对应 Java 的 offer
func (h *intHeap) Pop() any {        // 去掉并返回末尾元素，同样由 heap 包回调
	old := *h
	x := old[len(old)-1]
	*h = old[:len(old)-1]
	return x
}

// 入堆 / 出堆是包级函数 heap.Push / heap.Pop，而不是对象的方法
func heapPush(h *intHeap, v int) { heap.Push(h, v) }
func heapPop(h *intHeap) int     { return heap.Pop(h).(int) } // 返回 any，要自己断言类型`,
      kotlin: `// Kotlin：标准库没有堆，JVM 上用 java.util.PriorityQueue。
// 它不在 Kotlin 的默认导入里：要么 import java.util.PriorityQueue，要么像这里写全限定名。
fun ascendingByHeap(vararg values: Int): List<Int> {
    val heap = java.util.PriorityQueue<Int>()        // 默认最小堆，与 Java 相同
    for (v in values) heap.offer(v)                  // 上浮
    val out = mutableListOf<Int>()
    while (heap.isNotEmpty()) out.add(heap.poll())   // 取出最小值后下沉
    return out                                       // 升序
}

// 要最大堆：java.util.PriorityQueue<Int>(compareByDescending { it })
// 按字段比较：java.util.PriorityQueue<Task>(compareBy { it.priority })，相当于 Java 的 Comparator.comparingInt
// 注意：元素类型是非空的 Int 时，Kotlin 认为 poll() 也不返回 null，空队列上调用会抛 NullPointerException`,
      python: `import heapq

# Python：heapq 没有独立的“堆对象”，而是在 list 上直接做最小堆（heap[0] 永远最小）
def ascending_by_heap(values):
    heap = []
    for v in values:
        heapq.heappush(heap, v)        # 上浮，O(log n)
    out = []
    while heap:
        out.append(heapq.heappop(heap))  # 取出最小值后下沉，O(log n)
    return out                            # 升序

# 已有列表：heapq.heapify(x) 原地建堆是 O(n)，对应本课的自底向上建堆
# 要“最大堆”：存相反数 heappush(heap, -v)，或存 (-优先级, 元素) 这样的元组`,
      cpp: `// C++：std::priority_queue 默认是“大根堆”（比较器是 std::less），与 Java 正好相反。
// 要最小堆：第三个模板参数传 std::greater（第二个参数是底层容器，必须一起写出来）。
vector<int> ascendingByHeap(const vector<int>& values) {
    priority_queue<int, vector<int>, greater<int>> heap;  // 小根堆
    for (int v : values) {
        heap.push(v);                                     // 上浮，O(log n)
    }
    vector<int> out;
    while (!heap.empty()) {
        out.push_back(heap.top());                        // top() 只看不取，对应 Java 的 peek()
        heap.pop();                                       // pop() 没有返回值，对应 Java 的 poll()
    }
    return out;                                           // 升序
}`,
      js: `// JS 没有内置堆：在数组上手写，下标公式与 Java 完全相同
function heapPush(a, v) {                     // 对应 offer：放到末尾后上浮
  a.push(v);
  for (let i = a.length - 1; i > 0 && a[(i - 1) >> 1] > a[i]; i = (i - 1) >> 1) {
    [a[i], a[(i - 1) >> 1]] = [a[(i - 1) >> 1], a[i]];
  }
}
function heapPop(a) {                         // 对应 poll：末尾元素顶到根，再下沉
  const top = a[0], last = a.pop();
  if (a.length > 0) {
    a[0] = last;
    for (let i = 0, m = -1; m !== i; i = m) { // m 与 i 相等说明已经不用再换
      const l = 2 * i + 1, r = l + 1;
      m = l < a.length && a[l] < a[i] ? l : i;
      if (r < a.length && a[r] < a[m]) m = r;
      [a[i], a[m]] = [a[m], a[i]];
    }
  }
  return top;
}`
    }
  },
  quizzes: [
    {
      q: "下面代码的输出依次是？",
      code: `PriorityQueue<Integer> pq = new PriorityQueue<>();
pq.offer(5);
pq.offer(1);
pq.offer(3);
pq.offer(2);
System.out.println(pq);
System.out.println(pq.poll());
System.out.println(pq);`,
      options: [
        "[1, 2, 3, 5]、1、[2, 5, 3]",
        "[1, 2, 3, 5]、1、[2, 3, 5]",
        "[1, 2, 3, 5]、2、[1, 3, 5]",
        "[5, 1, 3, 2]、5、[1, 3, 2]"
      ],
      answer: 0,
      explain:
        "默认是最小堆：offer 5 1 3 后底层堆数组是 [1, 5, 3]，再 offer 2 时 2 和父节点 5 交换得到 [1, 2, 3, 5]，这是堆数组的顺序而不是排序结果。poll 取出堆顶 1，末尾的 5 顶到根后和较小的孩子 2 交换，得到 [2, 5, 3]。堆只保证堆顶最小，其余顺序没有意义，所以 B 错；C、D 把 poll 当成了取最大值或按普通队列出队。"
    },
    {
      q: "关于建堆和 Top-K，下面哪种说法是正确的？",
      code: "",
      options: [
        "把 n 个数逐个 offer 进空堆来建堆，最坏也是 O(n)",
        "求前 k 大应该把所有元素放进一个最大堆，再 poll k 次，这才是 O(n log k)",
        "维护一个大小为 k 的最小堆，堆顶当门槛：新元素比堆顶大才替换进去，总复杂度 O(n log k)",
        "PriorityQueue 是线程安全的，多个线程可以同时对它 offer 和 poll"
      ],
      answer: 2,
      explain:
        "C 对：堆里始终只有 k 个元素，绝大多数元素只和堆顶比较一次，只有进堆的才付 O(log k)。A 错在逐个插入遇到降序输入时每个新元素都要一路换到根，最坏 O(n log n)；自底向上建堆才是 O(n)。B 错在把 n 个元素全放进堆，每次 offer 是 O(log n)，总共 O(n log n)。D 错：PriorityQueue 不是线程安全的，并发要用 PriorityBlockingQueue。"
    }
  ]
};
