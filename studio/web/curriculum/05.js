// 第 05 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "05",
  compare: {
    id: "queue",
    title: "05. 队列：入队、出队、查看队首",
    takeaway:
      "队列只要求“队尾进、队首出各 O(1)”。Java 用 ArrayDeque（环形数组），Python 用 collections.deque；JS 的 Array.shift() 要整体搬移，是 O(n)。",
    snippets: {
      java: `// Java：ArrayDeque 是可扩容的环形数组；用 Queue 接口声明，只暴露队列该有的操作
static void queueDemo() {
    Queue<Integer> queue = new ArrayDeque<>();
    queue.offer(1); // 入队（队尾）
    queue.offer(2);
    queue.offer(3);
    Integer head = queue.peek(); // 查看队首，不出队；队空时返回 null
    Integer first = queue.poll(); // 出队（队首）；队空时返回 null，remove() 才会抛异常
    System.out.println(head + " " + first + " " + queue.size()); // 1 1 2
}`,
      go: `// Go：标准库没有队列类型，最常见的是切片；q = q[1:] 只是移动切片起点，不搬移元素
func queueDemo() {
	queue := make([]int, 0, 8)
	queue = append(queue, 1, 2, 3) // 入队（队尾）
	head := queue[0]               // 查看队首；取下标前要先判断 len(queue) > 0
	first := queue[0]              // 出队前先取出队首
	queue = queue[1:]              // 出队：丢弃头部，均摊 O(1)
	fmt.Println(head, first, len(queue)) // 1 1 2
}`,
      kotlin: `// Kotlin：kotlin.collections.ArrayDeque 与 Java 的 java.util.ArrayDeque 同名，import 时要看清是哪一个
fun queueDemo() {
    val queue = ArrayDeque<Int>()
    queue.addLast(1) // 入队（队尾）
    queue.addLast(2)
    queue.addLast(3)
    val head = queue.first() // 查看队首；队空时抛 NoSuchElementException
    val first = queue.removeFirst() // 出队（队首）
    println("\$head \$first \${queue.size}") // 1 1 2
}`,
      python: `# Python：collections.deque 是双端队列，两端进出都是 O(1)；list.pop(0) 是 O(n)
from collections import deque

def queue_demo():
    queue = deque()
    queue.append(1)  # 入队（右端）
    queue.append(2)
    queue.append(3)
    head = queue[0]  # 查看队首；队空时抛 IndexError
    first = queue.popleft()  # 出队（左端）；队空时抛 IndexError
    print(head, first, len(queue))  # 1 1 2`,
      cpp: `// C++：std::queue 是容器适配器，默认基于 std::deque；pop() 没有返回值，要先用 front() 取值
void queueDemo() {
    std::queue<int> queue;
    queue.push(1);  // 入队（队尾）
    queue.push(2);
    queue.push(3);
    int head = queue.front();  // 查看队首；空队列上是未定义行为
    int first = queue.front(); // 出队前先取值
    queue.pop();               // 出队（队首），不返回任何东西
    std::cout << head << " " << first << " " << queue.size() << "\\n";  // 1 1 2
}`,
      js: `// JS：没有内置队列，通常用 Array 模拟：push 均摊 O(1)，shift 要把后面的元素整体前移，是 O(n)
function queueDemo() {
  const queue = [];
  queue.push(1); // 入队（队尾）
  queue.push(2);
  queue.push(3);
  const head = queue[0]; // 查看队首；队空时是 undefined
  const first = queue.shift(); // 出队（队首），O(n)；队空时返回 undefined
  console.log(head, first, queue.length); // 1 1 2
}`
    }
  },
  quizzes: [
    {
      q: "下面这段代码的输出是？",
      code: `Queue<Integer> q = new ArrayDeque<>();
q.offer(1);
q.offer(2);
q.offer(3);
int a = q.peek();
int b = q.poll();
int c = q.peek();
System.out.println(a + " " + b + " " + c + " " + q.size());`,
      options: ["1 1 2 2", "1 1 1 2", "1 2 2 1", "1 1 2 1"],
      answer: 0,
      explain:
        "peek 只看不取：第一次看到队首 1。poll 取走 1 并返回，队首变成 2，所以第二次 peek 是 2；此时队列里剩 2 和 3，size 为 2。B 错在第二次 peek：1 已经被 poll 取走；C 错在 poll 返回的是队首 1，不是 2；D 错在队列里还剩两个元素。"
    },
    {
      q: "用长度为 8 的数组实现环形队列，只用 head、tail 两个指针并牺牲一个槽位来判满。下面哪种说法是正确的？",
      code: "",
      options: [
        "最多能放 8 个元素，队满的条件是 tail == head",
        "最多能放 7 个元素，队满的条件是 (tail + 1) % 8 == head",
        "最多能放 7 个元素，但判满必须额外维护一个 size 变量",
        "tail 走到下标 7 之后必须整体搬移元素，才能继续入队"
      ],
      answer: 1,
      explain:
        "如果 8 个槽位全部占满，head 与 tail 重合，和队空无法区分。所以留一个空位：tail 的下一个位置是 head 即为满，此时恰好放了 7 个。A 错在 tail == head 是队空的条件；C 错在牺牲槽位正是为了不用 size；D 错在指针走到末尾后对 8 取模就回到 0，不需要搬移。"
    }
  ]
};
