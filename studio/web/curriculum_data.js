// 多语言对照台数据 + 18 课共 36 道交互式小测
// 由 scripts/build_curriculum.mjs 根据 studio/web/curriculum/NN.js 组装而成，请修改片段后重新生成。

window.COMPARE_TOPICS = [
  {
    id: `complexity`,
    title: `01. 计时与数步数`,
    takeaway: `秒数只能用来验证趋势，判断复杂度要数步数。六种语言的计时 API 各不相同，但“增长阶”与语言无关：同一个双重循环在哪里都是 O(n²)。`,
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
  {
    id: `array`,
    title: `02. 动态数组`,
    takeaway: `动态数组在六种语言里都是“连续数组 + 长度 + 容量”：下标访问 O(1)、中间插删 O(n)、尾部追加均摊 O(1)。Java 的特殊之处是泛型放不了基本类型，ArrayList<Integer> 会装箱，追求性能时用 int[]。`,
    snippets: {
      java: `// Java：ArrayList 就是动态数组。泛型只接受引用类型，int 要写成 Integer（自动装箱）
static void dynamicArrayDemo() {
    List<Integer> list = new ArrayList<>();   // 创建：默认容量 10，装满后约按 1.5 倍扩容
    list.add(3);                              // 追加：均摊 O(1)
    list.add(1);
    list.add(2);                              // 现在 [3, 1, 2]
    int x = list.get(0);                      // 按下标访问：O(1)，越界抛异常
    list.add(1, 9);                           // 在下标 1 处插入 9：右边元素右移，O(n)
    list.remove(2);                           // 删除下标 2 的元素：左边不动、右边左移，O(n)
    for (int v : list) {                      // 遍历（增强 for，底层是迭代器）
        System.out.println(v);
    }
    Collections.sort(list);                   // 升序排序
    System.out.println(x);
}`,
      go: `// Go：切片 slice 就是动态数组，由 底层数组指针 + 长度 len + 容量 cap 组成
func dynamicArrayDemo() {
	s := []int{3, 1, 2}         // 创建（字面量）；var s []int 得到的是 nil 切片
	s = append(s, 5)            // 追加：容量不够时分配新数组并搬移，均摊 O(1)；所以必须接住返回值
	x := s[0]                   // 按下标访问：O(1)，越界直接 panic
	s = slices.Insert(s, 1, 9)  // 在下标 1 处插入 9：搬移 O(n)
	s = slices.Delete(s, 2, 3)  // 删除 [2, 3) 这一段（也就是下标 2 的元素）：搬移 O(n)
	for i, v := range s {       // 遍历：同时拿到下标和值
		fmt.Println(i, v)
	}
	sort.Ints(s)                // 升序排序
	_ = x
}`,
      kotlin: `// Kotlin：MutableList 就是动态数组（默认实现是 ArrayList）；和 Java 一样，泛型里的 Int 在 JVM 上同样要装箱
fun dynamicArrayDemo() {
    val list = mutableListOf(3, 1, 2)   // 创建并放入初始元素
    list.add(5)                        // 追加：均摊 O(1)
    val x = list[0]                    // 按下标访问：运算符 get，O(1)，越界抛异常
    list.add(1, 9)                     // 在下标 1 处插入 9：搬移 O(n)
    list.removeAt(2)                   // 删除下标 2 的元素：搬移 O(n)
    for (v in list) {                  // 遍历
        println(v)
    }
    list.sort()                        // 升序排序
    println(x)
}`,
      python: `# Python：list 就是动态数组，里面存的是指向对象的引用（整数也是对象）
def dynamic_array_demo() -> None:
    lst = [3, 1, 2]       # 创建（字面量）
    lst.append(5)         # 追加：均摊 O(1)
    x = lst[0]            # 按下标访问：O(1)，还支持负下标 lst[-1]，越界抛 IndexError
    lst.insert(1, 9)      # 在下标 1 处插入 9：搬移 O(n)
    del lst[2]            # 删除下标 2 的元素：搬移 O(n)
    for v in lst:         # 遍历
        print(v)
    lst.sort()            # 升序排序（原地修改）
    print(x)`,
      cpp: `// C++：std::vector 就是动态数组，直接存 int，没有装箱
void dynamicArrayDemo() {
    std::vector<int> v = {3, 1, 2};     // 创建
    v.push_back(5);                     // 追加：均摊 O(1)，容量不足时整体搬移
    int x = v[0];                       // 按下标访问：O(1)，不检查越界（v.at(0) 才抛异常）
    v.insert(v.begin() + 1, 9);         // 在下标 1 处插入 9：搬移 O(n)
    v.erase(v.begin() + 2);             // 删除下标 2 的元素：搬移 O(n)
    for (int value : v) {               // 遍历（范围 for）
        std::cout << value << " ";
    }
    std::sort(v.begin(), v.end());      // 升序排序
    std::cout << x << std::endl;
}`,
      js: `// JS：Array 就是动态数组（引擎内部会用连续存储优化），可以混装任意类型
function dynamicArrayDemo() {
  const arr = [3, 1, 2];         // 创建（字面量）
  arr.push(5);                   // 追加：均摊 O(1)
  const x = arr[0];              // 按下标访问：O(1)，越界得到 undefined 而不报错
  arr.splice(1, 0, 9);           // 在下标 1 处插入 9（删除 0 个）：搬移 O(n)
  arr.splice(2, 1);              // 删除下标 2 的 1 个元素：搬移 O(n)
  for (const v of arr) {         // 遍历
    console.log(v);
  }
  arr.sort((a, b) => a - b);     // 升序排序（默认按字符串比较，数字要传比较函数）
  console.log(x);
}`
    }
  },
  {
    id: `linked_list`,
    title: `03. 单链表与反转`,
    takeaway: `六种语言里链表节点都是“值 + 指向后继的引用（指针）”。迁移时只改语法：Java、Kotlin、Python、JS 用点号访问 next，Go 用点号（自动解引用），C++ 用箭头；反转的三指针循环则一字不差。`,
    snippets: {
      java: `// Java：节点是普通的类，next 是指向下一个节点的引用（Java 没有指针运算）
static class ListNode {
    int val;
    ListNode next;

    ListNode(int val) {
        this.val = val;
    }
}
// 迭代反转：prev 指向已经反转好的部分，curr 指向当前节点。时间 O(n)，额外空间 O(1)
static ListNode reverseList(ListNode head) {
    ListNode prev = null, curr = head;
    while (curr != null) {
        ListNode next = curr.next;   // 先存后继，否则改完指针就找不回后面的节点
        curr.next = prev;            // 掉头：当前节点指向前驱
        prev = curr;                 // 两个指针整体前移一格
        curr = next;
    }
    return prev;                     // curr 到 null 时，prev 就是新头
}`,
      go: `// Go：Next 是指针；访问字段用点号，Go 会自动解引用
type ListNode struct {
	Val  int
	Next *ListNode
}

// 迭代反转：时间 O(n)，额外空间 O(1)
func reverseList(head *ListNode) *ListNode {
	var prev *ListNode // 指针的零值是 nil
	curr := head
	for curr != nil {
		next := curr.Next // 先存后继
		curr.Next = prev  // 掉头
		prev = curr       // 两个指针整体前移一格
		curr = next
	}
	return prev // curr 为 nil 时，prev 就是新头
}`,
      kotlin: `// Kotlin：next 的类型是 ListNode?（可空），表示它可能指向“没有节点”（val 是关键字，字段只能改叫 value）
class ListNode(var value: Int, var next: ListNode? = null)

// 迭代反转：时间 O(n)，额外空间 O(1)
fun reverseList(head: ListNode?): ListNode? {
    var prev: ListNode? = null
    var curr = head
    while (curr != null) {
        val next = curr.next   // 先存后继
        curr.next = prev       // 掉头（curr 在这里已被智能转换成非空）
        prev = curr            // 两个引用整体前移一格
        curr = next
    }
    return prev                // curr 为 null 时，prev 就是新头
}`,
      python: `# Python：变量名只是贴在对象上的标签；next 默认指向 None
class ListNode:
    def __init__(self, val=0, next=None):
        self.val = val
        self.next = next


# 迭代反转：时间 O(n)，额外空间 O(1)
def reverse_list(head: "ListNode | None") -> "ListNode | None":
    prev = None
    curr = head
    while curr:
        next_node = curr.next   # 先存后继
        curr.next = prev        # 掉头
        prev = curr             # 两个引用整体前移一格
        curr = next_node
    return prev                 # curr 为 None 时，prev 就是新头`,
      cpp: `// C++：节点里存的是真正的指针；访问成员要用箭头 ->，节点需要手动 new 和 delete
struct ListNode {
    int val;
    ListNode* next;
    ListNode(int x) : val(x), next(nullptr) {}
};

// 迭代反转：时间 O(n)，额外空间 O(1)
ListNode* reverseList(ListNode* head) {
    ListNode* prev = nullptr;
    ListNode* curr = head;
    while (curr != nullptr) {
        ListNode* next = curr->next;   // 先存后继
        curr->next = prev;             // 掉头
        prev = curr;                   // 两个指针整体前移一格
        curr = next;
    }
    return prev;                       // curr 为空时，prev 就是新头
}`,
      js: `// JS：节点是普通对象，next 为 null 表示到头了
class ListNode {
  constructor(val, next = null) {
    this.val = val;
    this.next = next;
  }
}

// 迭代反转：时间 O(n)，额外空间 O(1)
function reverseList(head) {
  let prev = null;
  let curr = head;
  while (curr !== null) {
    const next = curr.next;   // 先存后继
    curr.next = prev;         // 掉头
    prev = curr;              // 两个引用整体前移一格
    curr = next;
  }
  return prev;                // curr 为 null 时，prev 就是新头
}`
    }
  },
  {
    id: `stack`,
    title: `04. 栈与括号匹配`,
    takeaway: `栈只是“只在一端进出的数组或链表”：Java 用 ArrayDeque（不要用遗留的 Stack），C++ 用 std::stack（pop 不返回值，要先 top），Go、Python、JS 直接用切片、list、数组的尾部。识别出“最近的未完成项要先处理”比记 API 更重要。`,
    snippets: {
      java: `// Java：用 ArrayDeque 当栈（官方推荐），push / pop / peek 都在栈顶；不要用遗留类 java.util.Stack
static boolean isBalanced(String s) {
    Deque<Character> stack = new ArrayDeque<>();
    for (char c : s.toCharArray()) {                 // 遍历每个字符
        if (c == '(' || c == '[' || c == '{') {
            stack.push(c);                           // 入栈：左括号先记下（内部就是 addFirst）
        } else if (c == ')' || c == ']' || c == '}') {
            if (stack.isEmpty() || stack.pop() != pair(c)) {
                return false;                        // 右括号多了（栈空），或栈顶配不上
            }
        }
    }
    return stack.isEmpty();                          // 读完后栈必须为空
}

static char pair(char c) {
    return c == ')' ? '(' : c == ']' ? '[' : '{';    // 右括号对应的左括号
}`,
      go: `// Go：没有现成的栈，切片的末尾就是栈顶：append 入栈，截掉最后一个出栈
var pairs = map[rune]rune{')': '(', ']': '[', '}': '{'}

func isBalanced(s string) bool {
	stack := []rune{} // 只存还没配对的左括号
	for _, c := range s {
		switch c {
		case '(', '[', '{':
			stack = append(stack, c) // 入栈
		case ')', ']', '}':
			if len(stack) == 0 || stack[len(stack)-1] != pairs[c] {
				return false // 栈空，或栈顶配不上
			}
			stack = stack[:len(stack)-1] // 出栈：切掉末尾
		}
	}
	return len(stack) == 0 // 读完后栈必须为空
}`,
      kotlin: `// Kotlin：用 ArrayDeque 当栈（也可以直接用 mutableListOf），这里把末尾当栈顶
fun isBalanced(s: String): Boolean {
    val stack = ArrayDeque<Char>()   // 只存还没配对的左括号
    val pairs = mapOf(')' to '(', ']' to '[', '}' to '{')
    for (c in s) {                   // 遍历每个字符
        when (c) {
            '(', '[', '{' -> stack.addLast(c)   // 入栈
            ')', ']', '}' -> {
                if (stack.isEmpty() || stack.removeLast() != pairs[c]) {
                    return false    // 栈空，或栈顶配不上
                }
            }
        }
    }
    return stack.isEmpty()           // 读完后栈必须为空
}`,
      python: `# Python：没有现成的栈，list 的末尾就是栈顶：append 入栈，pop() 出栈
PAIRS = {')': '(', ']': '[', '}': '{'}


def is_balanced(s: str) -> bool:
    stack = []  # 只存还没配对的左括号
    for c in s:
        if c in '([{':
            stack.append(c)  # 入栈
        elif c in PAIRS:
            if not stack or stack.pop() != PAIRS[c]:
                return False  # 栈空，或栈顶配不上
    return not stack  # 读完后栈必须为空`,
      cpp: `// C++：std::stack 是容器适配器；pop() 不返回值，取栈顶要先用 top()
char pairOf(char c) {
    return c == ')' ? '(' : (c == ']' ? '[' : '{');
}

bool isBalanced(const std::string& s) {
    std::stack<char> st;  // 只存还没配对的左括号
    for (char c : s) {    // 遍历每个字符
        if (c == '(' || c == '[' || c == '{') {
            st.push(c);   // 入栈
        } else if (c == ')' || c == ']' || c == '}') {
            if (st.empty() || st.top() != pairOf(c)) {
                return false;  // 栈空，或栈顶配不上
            }
            st.pop();      // 出栈：先 top() 看过，再 pop() 丢掉
        }
    }
    return st.empty();     // 读完后栈必须为空
}`,
      js: `// JS：没有现成的栈，数组的末尾就是栈顶：push 入栈，pop 出栈
function isBalanced(s) {
  const stack = [];  // 只存还没配对的左括号
  const pairs = { ')': '(', ']': '[', '}': '{' };
  for (const c of s) {  // 遍历每个字符
    if ('([{'.includes(c)) {
      stack.push(c);  // 入栈
    } else if (c in pairs) {
      if (stack.length === 0 || stack.pop() !== pairs[c]) {
        return false;  // 栈空，或栈顶配不上
      }
    }
  }
  return stack.length === 0;  // 读完后栈必须为空
}`
    }
  },
  {
    id: `queue`,
    title: `05. 队列：入队、出队、查看队首`,
    takeaway: `队列只要求“队尾进、队首出各 O(1)”。Java 用 ArrayDeque（环形数组），Python 用 collections.deque；JS 的 Array.shift() 要整体搬移，是 O(n)。`,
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
    println("$head $first \${queue.size}") // 1 1 2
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
  {
    id: `hash`,
    title: `06. 哈希表：增删查改与遍历`,
    takeaway: `各语言的哈希表都是“键经哈希函数换算成下标”，平均 O(1)。键必须可哈希且不可变：Java 靠 hashCode 与 equals，Go 要求可比较，Python 要求可哈希。需要有序遍历时别指望默认的哈希表。`,
    snippets: {
      java: `// Java：HashMap 的键必须正确实现 hashCode 与 equals；遍历顺序不保证
static void mapDemo() {
    Map<String, Integer> map = new HashMap<>();
    map.put("apple", 3); // 插入；键已存在则是更新
    map.put("banana", 5);
    Integer count = map.get("apple"); // 查找；键不存在返回 null
    boolean hasPear = map.containsKey("pear"); // 值可以为 null，判断键是否存在别用 get
    map.remove("banana"); // 删除
    for (Map.Entry<String, Integer> e : map.entrySet()) { // 遍历
        System.out.println(e.getKey() + "=" + e.getValue());
    }
    System.out.println(count + " " + hasPear); // 3 false
}`,
      go: `// Go：map 的键必须可比较；遍历顺序是故意打乱的，每次都可能不同
func mapDemo() {
	m := make(map[string]int) // 创建；零值的 map 只能读，写入前必须先 make
	m["apple"] = 3            // 插入；键已存在则是更新
	m["banana"] = 5
	count, ok := m["apple"] // 查找用“逗号 ok”：第二个返回值表示键是否存在
	hasPear := false
	if _, found := m["pear"]; found { // 不需要值时用空标识符
		hasPear = true
	}
	delete(m, "banana")         // 删除
	for key, value := range m { // 遍历
		fmt.Println(key, value)
	}
	fmt.Println(count, ok, hasPear) // 3 true false
}`,
      kotlin: `// Kotlin：mutableMapOf 底层是 LinkedHashMap，遍历保持插入顺序；用 [] 运算符代替 get 与 put
fun mapDemo() {
    val map = mutableMapOf("apple" to 3) // 创建并插入
    map["banana"] = 5 // 插入；键已存在则是更新
    val count = map["apple"] // 查找：返回可空类型 Int?，键不存在时为 null
    val hasPear = map.containsKey("pear")
    map.remove("banana") // 删除
    for ((key, value) in map) { // 遍历
        println("$key=$value")
    }
    println("$count $hasPear") // 3 false
}`,
      python: `# Python：dict 保持插入顺序；用 in 判断键是否存在，直接用 [] 取不存在的键会抛 KeyError
def map_demo():
    m = {"apple": 3}          # 创建
    m["banana"] = 5           # 插入；键已存在则是更新
    count = m.get("apple")    # 查找；键不存在时返回 None（不会抛异常）
    has_pear = "pear" in m    # 判断键是否存在
    m.pop("banana")           # 删除
    for key, value in m.items():   # 遍历
        print(key, value)
    print(count, has_pear)    # 3 False`,
      cpp: `// C++：unordered_map 是哈希表（遍历无序），map 是红黑树（按键有序）；operator[] 会插入不存在的键
void mapDemo() {
    std::unordered_map<std::string, int> m; // 创建
    m["apple"] = 3;                          // 插入；键已存在则是更新
    m["banana"] = 5;
    auto it = m.find("apple");               // 查找：返回迭代器，找不到时等于 end()
    int count = it != m.end() ? it->second : 0;
    bool hasPear = m.count("pear") > 0;      // 判断键是否存在
    m.erase("banana");                       // 删除
    for (const auto& [key, value] : m) {     // 遍历（C++17 结构化绑定）
        std::cout << key << ' ' << value << "\\n";
    }
    std::cout << count << ' ' << hasPear << "\\n"; // 3 0
}`,
      js: `// JS：Map 可以用任意值作键，并保持插入顺序；普通对象 {} 的键只能是字符串或 Symbol
function mapDemo() {
  const map = new Map();          // 创建
  map.set("apple", 3);            // 插入；键已存在则是更新
  map.set("banana", 5);
  const count = map.get("apple"); // 查找；键不存在时返回 undefined
  const hasPear = map.has("pear");
  map.delete("banana");           // 删除
  for (const [key, value] of map) {   // 遍历
    console.log(key, value);
  }
  console.log(count, hasPear);    // 3 false
}`
    }
  },
  {
    id: `recursion`,
    title: `07. 递归函数的写法：快速幂`,
    takeaway: `递归的写法在六种语言里一模一样：基准情形 + 规模更小的子问题，快速幂都是“指数减半”。差别在栈：Java、Python、C++、JS 递归太深都会溢出（Java 是 StackOverflowError，Python 默认只允许 1000 层），Go 的栈会自动增长；Java 没有整数幂的库函数，要自己写。`,
    snippets: {
      java: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
static long pow(long base, int exp) {
    if (exp == 0) {
        return 1;                       // 基准情形
    }
    long half = pow(base, exp / 2);     // 子问题只算一次，结果存进变量
    long square = half * half;          // 写成 pow(base, exp / 2) * pow(base, exp / 2) 就会算两遍
    return exp % 2 == 0 ? square : square * base;
}`,
      go: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
func pow(base int64, exp int) int64 {
	if exp == 0 {
		return 1 // 基准情形
	}
	half := pow(base, exp/2) // 子问题只算一次，结果存进变量
	square := half * half
	if exp%2 == 0 { // Go 没有三目运算符，只能用 if 分别 return
		return square
	}
	return square * base
}`,
      kotlin: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
fun pow(base: Long, exp: Int): Long {
    if (exp == 0) return 1 // 基准情形
    val half = pow(base, exp / 2) // 子问题只算一次，结果存进变量
    val square = half * half
    return if (exp % 2 == 0) square else square * base // Kotlin 的 if 是表达式，可以当三目运算符用
}`,
      python: `# 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
def pow(base: int, exp: int) -> int:
    if exp == 0:
        return 1  # 基准情形
    half = pow(base, exp // 2)  # 子问题只算一次；// 是整除，/ 会得到小数
    square = half * half
    return square if exp % 2 == 0 else square * base  # 条件表达式

# 实际写代码直接用内置的 pow(base, exp) 即可：Python 的 int 没有上限，
# 还可以写 pow(base, exp, mod)，边乘边取模，结果不会变大`,
      cpp: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
long long fastPow(long long base, int exp) {
    if (exp == 0) {
        return 1;  // 基准情形
    }
    long long half = fastPow(base, exp / 2);  // 子问题只算一次，结果存进变量
    long long square = half * half;  // 有符号整数溢出是未定义行为，题目要保证结果在 long long 范围内
    return exp % 2 == 0 ? square : square * base;
}

// 故意不叫 pow：在 using namespace std 之下再定义 ::pow(long long, int)，
// pow(2, 13) 这样的整数字面量调用会匹配到 std::pow，悄悄返回 double`,
      js: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
function pow(base, exp) {
  if (exp === 0) return 1; // 基准情形
  const half = pow(base, Math.floor(exp / 2)); // 子问题只算一次；JS 的 / 不是整除，要向下取整
  const square = half * half;
  return exp % 2 === 0 ? square : square * base; // Number 只能精确到 2^53 - 1，再大会失准
}

// 要精确的大数幂用 BigInt：2n ** 100n；Math.pow 与 ** 对 Number 都是浮点运算`
    }
  },
  {
    id: `sorting`,
    title: `08. 自定义比较器排序`,
    takeaway: `六种语言都自带 O(n log n) 的排序，差别在“怎么告诉它按什么排”：Java 用 Comparator 对象，Go / C++ / JS 用返回负数、0、正数的三路比较函数，Kotlin / Python 用 key。`,
    snippets: {
      java: `record Student(String name, int score) {}

// Comparator 可以链式拼接：先按分数降序，同分再按名字升序；对象数组的排序是稳定的 TimSort
static void sortByScore(Student[] students) {
    java.util.Arrays.sort(students,
            java.util.Comparator.comparingInt(Student::score).reversed()
                    .thenComparing(Student::name));
}`,
      go: `type Student struct {
    Name  string
    Score int
}

// SortFunc 的比较函数返回负数 / 0 / 正数；slices.Sort 用的是 pdqsort
func sortByScore(students []Student) {
    slices.SortFunc(students, func(a, b Student) int {
        if a.Score != b.Score {
            return b.Score - a.Score // 分数降序
        }
        return strings.Compare(a.Name, b.Name) // 同分按名字升序
    })
}`,
      kotlin: `data class Student(val name: String, val score: Int)

// 比较器同样可以链式拼接，语义与 Java 的 Comparator 一致
fun sortByScore(students: MutableList<Student>) {
    students.sortWith(
        compareByDescending<Student> { it.score }.thenBy { it.name }
    )
}`,
      python: `from dataclasses import dataclass

@dataclass
class Student:
    name: str
    score: int

def sort_by_score(students: list[Student]) -> None:
    # 只给 key（从小到大排），所以分数取负号实现降序；元组会依次比较每一项
    students.sort(key=lambda s: (-s.score, s.name))`,
      cpp: `struct Student {
    string name;
    int score;
};

// std::sort 不稳定；需要稳定就换成 std::stable_sort
void sortByScore(vector<Student>& students) {
    sort(students.begin(), students.end(), [](const Student& a, const Student& b) {
        if (a.score != b.score) return a.score > b.score;  // 分数降序
        return a.name < b.name;                            // 同分按名字升序
    });
}`,
      js: `function sortByScore(students) {
  students.sort((a, b) => {
    if (a.score !== b.score) return b.score - a.score; // 分数降序
    // 同分按名字的码点升序（不用 localeCompare：它按当地语言规则排，与其他语言不一致）
    return a.name < b.name ? -1 : a.name > b.name ? 1 : 0;
  });
  // ES2019 起 sort 保证稳定；不传比较函数时会先转成字符串再比较
}`
    }
  },
  {
    id: `binary_search`,
    title: `09. 二分查找：第一个大于等于 target 的下标`,
    takeaway: `二分查找与语言无关，容易走样的是边界：区间是闭还是半开、循环条件、更新时 mid 扔不扔。Java 的 Arrays.binarySearch 只保证找到“某一个”，要“第一个大于等于”请手写 lowerBound；中点写 lo + (hi - lo) / 2 防溢出。`,
    snippets: {
      java: `// 返回第一个 >= target 的下标；全都 < target 时返回 a.length
static int lowerBound(int[] a, int target) {
    int lo = 0;
    int hi = a.length;                  // 半开区间 [lo, hi)
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;   // 不写 (lo + hi) / 2：两个大下标相加会溢出
        if (a[mid] < target) {
            lo = mid + 1;               // mid 太小：答案只可能在右边
        } else {
            hi = mid;                   // mid 可能就是答案：保留它，继续往左找
        }
    }
    return lo;
}`,
      go: `// 返回第一个 >= target 的下标；全都 < target 时返回 len(a)
func lowerBound(a []int, target int) int {
	lo, hi := 0, len(a) // 半开区间 [lo, hi)
	for lo < hi {
		mid := lo + (hi-lo)/2 // int 在 64 位平台上是 64 位，下标相加不会溢出
		if a[mid] < target {
			lo = mid + 1
		} else {
			hi = mid
		}
	}
	return lo
}

// 标准库一行等价：sort.Search(len(a), func(i int) bool { return a[i] >= target })`,
      kotlin: `// 返回第一个 >= target 的下标；全都 < target 时返回 a.size
fun lowerBound(a: IntArray, target: Int): Int {
    var lo = 0
    var hi = a.size // 半开区间 [lo, hi)
    while (lo < hi) {
        val mid = lo + (hi - lo) / 2
        if (a[mid] < target) {
            lo = mid + 1
        } else {
            hi = mid
        }
    }
    return lo
}

// JDK 自带的 a.binarySearch(target) 遇到重复元素时不保证返回哪一个，要“第一个”得像这样手写`,
      python: `import bisect


# 返回第一个 >= target 的下标；全都 < target 时返回 len(a)
def lower_bound(a: list[int], target: int) -> int:
    lo, hi = 0, len(a)  # 半开区间 [lo, hi)
    while lo < hi:
        mid = (lo + hi) // 2  # Python 的 int 没有上限，不需要防溢出
        if a[mid] < target:
            lo = mid + 1
        else:
            hi = mid
    return lo


# 标准库一行等价：bisect.bisect_left(a, target)；bisect_right 是“第一个 > target”`,
      cpp: `// 返回第一个 >= target 的下标；全都 < target 时返回 a.size()
int lowerBound(const std::vector<int>& a, int target) {
    int lo = 0;
    int hi = static_cast<int>(a.size());  // 半开区间 [lo, hi)
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;     // 不写 (lo + hi) / 2：可能溢出
        if (a[mid] < target) {
            lo = mid + 1;
        } else {
            hi = mid;
        }
    }
    return lo;
}

// 标准库等价：auto it = std::lower_bound(a.begin(), a.end(), target); 下标是 it - a.begin()`,
      js: `// 返回第一个 >= target 的下标；全都 < target 时返回 a.length
function lowerBound(a, target) {
  let lo = 0;
  let hi = a.length; // 半开区间 [lo, hi)
  while (lo < hi) {
    const mid = lo + ((hi - lo) >> 1); // >> 会把操作数截断成 32 位；数组远小于 2^31 时安全
    if (a[mid] < target) {
      lo = mid + 1;
    } else {
      hi = mid;
    }
  }
  return lo;
}

// JS 没有内置的二分查找：indexOf 和 includes 都是线性扫描`
    }
  },
  {
    id: `tree`,
    title: `10. 二叉树节点与递归中序遍历`,
    takeaway: `六种语言的标准库都没有现成的二叉树节点和遍历，递归写法几乎逐行对应：空孩子什么都不做，否则先递归左子树、再访问根、最后递归右子树。差别在空值的写法（null / nil / None / nullptr）和递归深度上限：Python 默认只允许 1000 层，Go 的栈会自动增长。`,
    snippets: {
      java: `// Java：标准库没有现成的树节点，自己写一个类；孩子为 null 表示没有这个孩子
static class TreeNode {
    int val;
    TreeNode left, right;

    TreeNode(int val) {
        this.val = val;
    }
}

// 中序遍历（左 → 根 → 右）：结果放进调用方给的列表里。时间 O(n)，额外空间 O(h)，h 是树高
static void inorder(TreeNode node, List<Integer> out) {
    if (node == null) {
        return; // 递归出口：空树什么都不做
    }
    inorder(node.left, out);
    out.add(node.val); // 左子树走完才轮到根
    inorder(node.right, out);
}`,
      go: `// Go：节点是指针结构体；孩子为 nil 表示没有这个孩子
type TreeNode struct {
	Val         int
	Left, Right *TreeNode
}

// 中序遍历（左 → 根 → 右）。Go 的切片追加可能换底层数组，所以结果用 *[]int 传进来，
// 相当于 Java 里“把 List 引用当参数传进去”
func inorder(node *TreeNode, out *[]int) {
	if node == nil {
		return // 递归出口
	}
	inorder(node.Left, out)
	*out = append(*out, node.Val) // 左子树走完才轮到根
	inorder(node.Right, out)
}`,
      kotlin: `// Kotlin：同样自己声明节点类。可空类型 TreeNode? 直接表达了“可能没有孩子”。
// 注意 val 在 Kotlin 里是关键字，所以字段不能像 Java 那样叫 val，这里改叫 value
class TreeNode(var value: Int, var left: TreeNode? = null, var right: TreeNode? = null)

// 中序遍历（左 → 根 → 右）：参数声明为 TreeNode?，为 null 时直接返回，
// 之后 node 被智能转换成非空类型，才能访问 node.value
fun inorder(node: TreeNode?, out: MutableList<Int>) {
    if (node == null) {
        return // 递归出口
    }
    inorder(node.left, out)
    out.add(node.value) // 左子树走完才轮到根
    inorder(node.right, out)
}`,
      python: `# Python：节点就是一个普通的类，孩子默认为 None，与 Java 的 TreeNode 一一对应
class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right


def inorder(node, out):
    """中序遍历（左 → 根 → 右）。
    注意：Python 默认只允许递归 1000 层（sys.getrecursionlimit），深的树要改成显式栈。"""
    if node is None:
        return  # 递归出口：用 is None 判断
    inorder(node.left, out)
    out.append(node.val)  # 左子树走完才轮到根
    inorder(node.right, out)`,
      cpp: `// C++：节点用结构体加裸指针，对应 Java 里的两个引用，但内存要自己管理；nullptr 表示没有孩子
struct TreeNode {
    int val;
    TreeNode *left, *right;
    TreeNode(int x) : val(x), left(nullptr), right(nullptr) {}
};

// 中序遍历（左 → 根 → 右）。引用参数 vector<int>& out 相当于 Java 里的 List<Integer> out
void inorder(TreeNode *node, vector<int> &out) {
    if (node == nullptr) {
        return; // 递归出口；溢出时是段错误而不是异常，深的树要改成显式栈
    }
    inorder(node->left, out); // 指针访问成员用 ->，不是 Java 的 .
    out.push_back(node->val); // 左子树走完才轮到根
    inorder(node->right, out);
}`,
      js: `// JS：节点就是一个类（或普通对象），孩子为 null 表示没有这个孩子
class TreeNode {
  constructor(val, left = null, right = null) {
    this.val = val;
    this.left = left;
    this.right = right;
  }
}

// 中序遍历（左 → 根 → 右）。数组自带 push，直接往结果里追加；
// 太深会抛 RangeError: Maximum call stack size exceeded
function inorder(node, out) {
  if (node === null) {
    return; // 递归出口
  }
  inorder(node.left, out);
  out.push(node.val); // 左子树走完才轮到根
  inorder(node.right, out);
}`
    }
  },
  {
    id: `bst`,
    title: `11. BST 的查找与插入`,
    takeaway: `BST 的查找与插入是同一条路：小于往左、大于往右，插入只是在走到空位时挂上新节点。六种语言的写法几乎逐行对应，差别只在语法：Go 没有三目运算符，C++ 用指针和 ->，Kotlin、Python、JS 用各自的条件表达式。真实项目里优先用平衡树容器：Java 的 TreeMap、C++ 的 std::map。`,
    snippets: {
      java: `// Java：标准库没有现成的 BST 节点（TreeMap 是红黑树），自己写一个
static class Node {
    int key;
    Node left, right;
    Node(int key) { this.key = key; }
}
// 查找：小往左、大往右，走到空位就是没有。时间 O(h)，额外空间 O(1)
static boolean contains(Node root, int key) {
    for (Node cur = root; cur != null; cur = key < cur.key ? cur.left : cur.right) {
        if (key == cur.key) return true;
    }
    return false;
}
// 插入：递归函数返回“这棵子树新的根”，返回值要接回 node.left / node.right；已存在则什么都不做
static Node insert(Node node, int key) {
    if (node == null) return new Node(key);
    if (key < node.key) node.left = insert(node.left, key);
    else if (key > node.key) node.right = insert(node.right, key);
    return node;
}`,
      go: `// Go：标准库没有有序 map，BST 要自己写；Node 是指针结构体，空孩子是 nil
type Node struct {
	Key         int
	Left, Right *Node
}

func contains(root *Node, key int) bool { // 查找：小往左、大往右；Go 没有三目运算符，选方向只能写 if
	cur := root                                 // cur 声明在循环外：循环结束时还要用它判断是命中还是走到 nil
	for cur != nil && cur.Key != key {
		if key < cur.Key {
			cur = cur.Left
		} else {
			cur = cur.Right
		}
	}
	return cur != nil
}

func insert(node *Node, key int) *Node { // 插入：与 Java 一样返回“这棵子树新的根”，nil 就是 Java 的 null
	if node == nil {
		return &Node{Key: key}
	}
	if key < node.Key {
		node.Left = insert(node.Left, key)
	} else if key > node.Key {
		node.Right = insert(node.Right, key)
	}
	return node
}`,
      kotlin: `// Kotlin：节点类与 Java 的对应；left / right 是可空类型 BstNode?，直接表达了“可能没有孩子”
class BstNode(var key: Int, var left: BstNode? = null, var right: BstNode? = null)

// 查找：小往左、大往右，走到 null 就是没找到。时间 O(h)
fun contains(root: BstNode?, key: Int): Boolean {
    var cur = root
    while (cur != null) {
        if (key == cur.key) return true
        cur = if (key < cur.key) cur.left else cur.right // Kotlin 的 if 是表达式，相当于 Java 的三目运算符
    }
    return false
}

// 插入：返回这棵子树新的根；已存在则什么都不做
fun insert(node: BstNode?, key: Int): BstNode {
    if (node == null) return BstNode(key)
    if (key < node.key) node.left = insert(node.left, key)
    else if (key > node.key) node.right = insert(node.right, key)
    return node
}`,
      python: `# Python：标准库没有有序 dict（dict 只保证插入顺序）；节点就是普通类，孩子默认 None
class BstNode:
    def __init__(self, key):
        self.key, self.left, self.right = key, None, None

def contains(root, key):
    """查找：小往左、大往右，走到 None 就是没找到。时间 O(h)"""
    cur = root
    while cur is not None:
        if key == cur.key:
            return True
        cur = cur.left if key < cur.key else cur.right  # 条件表达式：A if 条件 else B
    return False

def insert(node, key):
    """插入：返回这棵子树新的根；已存在则什么都不做"""
    if node is None:
        return BstNode(key)
    if key < node.key:
        node.left = insert(node.left, key)
    elif key > node.key:
        node.right = insert(node.right, key)
    return node`,
      cpp: `// C++：节点用结构体加裸指针（对应 Java 里的两个引用，但内存要自己管理）；标准库的 std::map 通常也是红黑树
struct Node {
    int key;
    Node *left, *right;
    Node(int k) : key(k), left(nullptr), right(nullptr) {}
};

// 查找：小往左、大往右，走到 nullptr 就是没找到
bool contains(Node *root, int key) {
    for (Node *cur = root; cur != nullptr; cur = key < cur->key ? cur->left : cur->right) {
        if (key == cur->key) return true; // 指针访问成员用 ->，不是 Java 的 .
    }
    return false;
}

// 插入：返回这棵子树新的根；已存在则什么都不做
Node *insert(Node *node, int key) {
    if (node == nullptr) return new Node(key);
    if (key < node->key) node->left = insert(node->left, key);
    else if (key > node->key) node->right = insert(node->right, key);
    return node;
}`,
      js: `// JS：没有内置的有序 Map（Map 只保证插入顺序）；节点就是一个类，孩子默认 null
class Node {
  constructor(key) {
    this.key = key;
    this.left = null;
    this.right = null;
  }
}

// 查找：小往左、大往右，走到 null 就是没找到
function contains(root, key) {
  for (let cur = root; cur !== null; cur = key < cur.key ? cur.left : cur.right) {
    if (key === cur.key) return true; // 用 === 做严格相等比较
  }
  return false;
}

// 插入：返回这棵子树新的根；已存在则什么都不做
function insert(node, key) {
  if (node === null) return new Node(key);
  if (key < node.key) node.left = insert(node.left, key);
  else if (key > node.key) node.right = insert(node.right, key);
  return node;
}`
    }
  },
  {
    id: `heap`,
    title: `12. 最小堆的插入与取出`,
    takeaway: `Java、Go、Python 的默认方向都是最小堆，C++ 的 priority_queue 默认却是大根堆，JS 没有内置堆。下标公式六种语言都一样：parent = (i - 1) / 2，孩子是 2i + 1、2i + 2。`,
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
  {
    id: `graph`,
    title: `13. 邻接表的构建与 BFS`,
    takeaway: `六种语言都没有现成的图类型，邻接表都是用最基础的容器拼出来的。BFS 的逻辑到处一样，差别只在队列：Java 用 ArrayDeque，Python 用 collections.deque，Go 和 JS 要拿切片或数组自己当队列，JS 的 shift() 是 O(n)。`,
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
  {
    id: `shortest_path`,
    title: `14. 带优先队列的 Dijkstra`,
    takeaway: `Dijkstra 的逻辑在六种语言里一模一样：小顶堆按“当前距离”取最小，弹出即确定，再用它松弛邻居。会走样的是两处：堆的方向（C++ 的 priority_queue 默认是大根堆，Go 和 JS 得自己动手）和堆里没有“修改优先级”的操作，只能重复入堆、出堆时跳过过期记录。`,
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
  {
    id: `trie`,
    title: `15. 字典树的插入与前缀查询`,
    takeaway: `字典树的本质是“用路径存前缀”：插入与查询都只走串长那么多个节点，与单词个数无关。六种语言的标准库都没有现成的字典树，差别只在孩子怎么存：定长数组下标直达、适合小字符集；映射（HashMap、dict、map）适合任意字符。`,
    snippets: {
      java: `static class Trie {
    static class Node {
        Node[] children = new Node[26]; // 下标 = 字符 - 'a'，只支持小写字母
        boolean isEnd;                   // 到这里是一个完整单词
    }
    private final Node root = new Node();

    public void insert(String word) {    // 时间 O(单词长度)
        Node cur = root;
        for (char c : word.toCharArray()) {
            if (cur.children[c - 'a'] == null) cur.children[c - 'a'] = new Node();
            cur = cur.children[c - 'a'];
        }
        cur.isEnd = true;
    }
    public boolean startsWith(String prefix) { // 只要求走得通，不要求是完整单词
        Node cur = root;
        for (char c : prefix.toCharArray()) {
            cur = cur.children[c - 'a'];
            if (cur == null) return false;
        }
        return true;
    }
}`,
      go: `type trieNode struct {
	children [26]*trieNode // 没有 class：节点就是 struct，孩子是长度 26 的指针数组
	isEnd    bool
}
type Trie struct{ root trieNode }

func (t *Trie) Insert(word string) {
	cur := &t.root
	for i := 0; i < len(word); i++ {
		if cur.children[word[i]-'a'] == nil { // s[i] 取到的是字节
			cur.children[word[i]-'a'] = &trieNode{}
		}
		cur = cur.children[word[i]-'a']
	}
	cur.isEnd = true
}
func (t *Trie) StartsWith(prefix string) bool { // 只要走得通
	cur := &t.root
	for i := 0; i < len(prefix); i++ {
		if cur = cur.children[prefix[i]-'a']; cur == nil {
			return false
		}
	}
	return true
}`,
      kotlin: `class TrieNode {
    val children = arrayOfNulls<TrieNode>(26) // 下标 = 字符 - 'a'；null 表示没有这个孩子
    var isEnd = false
}

class Trie {
    private val root = TrieNode()

    fun insert(word: String) { // 时间 O(单词长度)
        var cur = root
        for (c in word) {
            val i = c - 'a'
            cur = cur.children[i] ?: TrieNode().also { cur.children[i] = it } // 没有就新建
        }
        cur.isEnd = true
    }

    fun startsWith(prefix: String): Boolean {
        var cur: TrieNode? = root
        for (c in prefix) cur = cur?.children?.get(c - 'a') // 中途为 null 就一直是 null
        return cur != null
    }
}`,
      python: `# Python：dict 层层嵌套最省事，也不限字符集；用特殊键 "#" 标记“到这里是一个完整单词”
def trie_insert(node: dict, word: str) -> None:  # 时间 O(单词长度)
    for c in word:
        node = node.setdefault(c, {})  # 没有这个孩子就建一个空 dict
    node["#"] = True


def trie_starts_with(node: dict, prefix: str) -> bool:
    for c in prefix:
        if c not in node:  # 中途没有路
            return False
        node = node[c]
    return True`,
      cpp: `struct TrieNode {
    std::array<TrieNode*, 26> children{}; // {} 把 26 个指针都初始化为 nullptr
    bool isEnd = false;
};

struct Trie {
    TrieNode root;

    void insert(const string& word) { // 时间 O(单词长度)
        TrieNode* cur = &root;
        for (char c : word) {
            int i = c - 'a';
            if (cur->children[i] == nullptr) cur->children[i] = new TrieNode();
            cur = cur->children[i];
        }
        cur->isEnd = true;
    }
    bool startsWith(const string& prefix) const {
        const TrieNode* cur = &root;
        for (char c : prefix) {
            cur = cur->children[c - 'a'];
            if (cur == nullptr) return false; // 中途没有路
        }
        return true;
    }
};`,
      js: `// JS：用普通对象存孩子，键是字符；Object.create(null) 得到不带原型属性的对象
function trieInsert(root, word) { // 时间 O(单词长度)
  let cur = root;
  for (const ch of word) { // for...of 按码点迭代，中文也安全
    if (!cur.children[ch]) {
      cur.children[ch] = { children: Object.create(null), isEnd: false };
    }
    cur = cur.children[ch];
  }
  cur.isEnd = true;
}

function trieStartsWith(root, prefix) {
  let cur = root;
  for (const ch of prefix) {
    cur = cur.children[ch];
    if (!cur) return false; // 中途没有路
  }
  return true;
}`
    }
  },
  {
    id: `backtracking`,
    title: `16. 全排列（回溯模板）`,
    takeaway: `回溯在六种语言里都是同一个三步循环：做选择、递归、撤销选择。差别只在“路径”用什么装、怎么撤销：Java 用 List 的 add 与 remove，Python 与 JS 用 append 或 push 加 pop，Go 与 C++ 用 append 或 push_back 加重新切片或 pop_back；收集结果时都必须拷贝一份。`,
    snippets: {
      java: `// Java：回溯三步 = 做选择、递归、撤销选择；path 是同一个对象，收集结果时要拷贝
static void backtrack(int[] nums, boolean[] used, List<Integer> path, List<List<Integer>> out) {
    if (path.size() == nums.length) {
        out.add(new ArrayList<>(path)); // 到叶子：收集一份拷贝
        return;
    }
    for (int i = 0; i < nums.length; i++) {
        if (used[i]) continue;            // 跳过已经选过的数
        used[i] = true;
        path.add(nums[i]);                // 做选择
        backtrack(nums, used, path, out); // 进入下一层
        path.remove(path.size() - 1);     // 撤销选择
        used[i] = false;
    }
}`,
      go: `// Go：切片重新切片 path[:len(path)-1] 就是撤销；结果必须拷贝，否则都指向同一块底层数组
func backtrack(nums []int, used []bool, path []int, out *[][]int) {
	if len(path) == len(nums) {
		cp := make([]int, len(path))
		copy(cp, path)
		*out = append(*out, cp)
		return
	}
	for i := range nums {
		if used[i] {
			continue
		}
		used[i] = true
		path = append(path, nums[i]) // 做选择
		backtrack(nums, used, path, out)
		path = path[:len(path)-1] // 撤销选择
		used[i] = false
	}
}`,
      kotlin: `// Kotlin：path 用 MutableList；收集结果时 toList() 拷贝成只读列表
fun backtrack(nums: IntArray, used: BooleanArray, path: MutableList<Int>, out: MutableList<List<Int>>) {
    if (path.size == nums.size) {
        out.add(path.toList())
        return
    }
    for (i in nums.indices) {
        if (used[i]) continue
        used[i] = true
        path.add(nums[i]) // 做选择
        backtrack(nums, used, path, out)
        path.removeAt(path.lastIndex) // 撤销选择
        used[i] = false
    }
}`,
      python: `# Python：path 是列表，撤销就是 pop；收集结果时用 path[:] 拷贝
def backtrack(nums: list, used: list, path: list, out: list) -> None:
    if len(path) == len(nums):
        out.append(path[:])  # 到叶子：拷贝一份
        return
    for i, x in enumerate(nums):
        if used[i]:
            continue
        used[i] = True
        path.append(x)  # 做选择
        backtrack(nums, used, path, out)
        path.pop()  # 撤销选择
        used[i] = False`,
      cpp: `// C++：push_back / pop_back 就是做选择与撤销选择
void backtrack(const vector<int>& nums, vector<bool>& used, vector<int>& path, vector<vector<int>>& out) {
    if (path.size() == nums.size()) {
        out.push_back(path); // 到叶子：拷贝一份
        return;
    }
    for (int i = 0; i < (int) nums.size(); i++) {
        if (used[i]) continue;
        used[i] = true;
        path.push_back(nums[i]); // 做选择
        backtrack(nums, used, path, out);
        path.pop_back(); // 撤销选择
        used[i] = false;
    }
}`,
      js: `// JS：数组的 push / pop 就是做选择与撤销选择；收集结果时用 [...path] 浅拷贝
function backtrack(nums, used, path, out) {
  if (path.length === nums.length) {
    out.push([...path]); // 到叶子：拷贝一份
    return;
  }
  for (let i = 0; i < nums.length; i++) {
    if (used[i]) continue;
    used[i] = true;
    path.push(nums[i]); // 做选择
    backtrack(nums, used, path, out);
    path.pop(); // 撤销选择
    used[i] = false;
  }
}`
    }
  },
  {
    id: `dp`,
    title: `17. 0-1 背包（一维滚动数组）`,
    takeaway: `动态规划的“表”在六种语言里都是一个数组，转移方程也一字不差：dp[c] = max(dp[c], dp[c - w] + v)，容量从大到小遍历。差别只在建数组的写法（Java 要 new，Go 用 make，JS 用 new Array().fill(0)）以及倒序循环的语法（Kotlin 的 downTo、Python 的 range 负步长）。`,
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
  {
    id: `capstone`,
    title: `18. LRU 缓存`,
    takeaway: `LRU 在哪里都是“哈希表 + 双向链表”：Java / Kotlin 可以直接继承 LinkedHashMap 的访问顺序，Python 有 OrderedDict，C++ 用 list + unordered_map，Go 用 map + container/list，JS 靠 Map 的插入顺序。`,
    snippets: {
      java: `// 继承 LinkedHashMap 并开启“访问顺序”：get / put 都会把键移到尾部（最近使用），头部就是最久未用的
static class LruCache<K, V> extends java.util.LinkedHashMap<K, V> {
    private final int capacity;

    LruCache(int capacity) {
        super(16, 0.75f, true); // 第三个参数 true = 按访问顺序迭代
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(java.util.Map.Entry<K, V> eldest) {
        return size() > capacity; // 返回 true 时自动淘汰最久未使用的那个
    }
}`,
      go: `type entry struct {
    key   int
    value string
}

// list 是双向链表（队首 = 最久未使用），keys 把 key 映射到链表中的元素
type LruCache struct {
    capacity int
    keys     map[int]*list.Element
    order    *list.List
}

func NewLruCache(capacity int) *LruCache {
    return &LruCache{capacity: capacity, keys: make(map[int]*list.Element), order: list.New()}
}

func (c *LruCache) Get(key int) (string, bool) {
    elem, ok := c.keys[key]
    if !ok {
        return "", false
    }
    c.order.MoveToBack(elem) // 标记为最近使用
    return elem.Value.(*entry).value, true
}

func (c *LruCache) Put(key int, value string) {
    if elem, ok := c.keys[key]; ok {
        elem.Value.(*entry).value = value
        c.order.MoveToBack(elem)
        return
    }
    c.keys[key] = c.order.PushBack(&entry{key, value})
    if len(c.keys) > c.capacity {
        oldest := c.order.Front()
        c.order.Remove(oldest)
        delete(c.keys, oldest.Value.(*entry).key)
    }
}`,
      kotlin: `// 与 Java 同理：LinkedHashMap(accessOrder = true) + removeEldestEntry
class LruCache<K, V>(private val capacity: Int) : LinkedHashMap<K, V>(16, 0.75f, true) {
    // 第三个参数 accessOrder = true：按访问顺序迭代，最近使用的在尾部
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean = size > capacity
}`,
      python: `from collections import OrderedDict

class LruCache:
    def __init__(self, capacity: int):
        self.capacity = capacity
        self.data = OrderedDict()  # 内部就是双向链表 + 哈希表

    def get(self, key, default=None):
        if key not in self.data:
            return default
        self.data.move_to_end(key)  # 标记为最近使用
        return self.data[key]

    def put(self, key, value):
        self.data[key] = value
        self.data.move_to_end(key)
        if len(self.data) > self.capacity:
            self.data.popitem(last=False)  # 淘汰链表头：最久未使用的`,
      cpp: `// list 是双向链表（队首 = 最久未使用）；unordered_map 把键映射到链表中的位置
class LruCache {
    int capacity;
    list<pair<int, string>> order;                       // {key, value}
    unordered_map<int, list<pair<int, string>>::iterator> pos;

    void touch(list<pair<int, string>>::iterator it) {
        order.splice(order.end(), order, it);  // 把元素搬到链表尾（最近使用），迭代器仍然有效
    }

public:
    explicit LruCache(int capacity) : capacity(capacity) {}

    string* get(int key) {
        auto it = pos.find(key);
        if (it == pos.end()) return nullptr;  // 用空指针表示“不存在”
        touch(it->second);
        return &it->second->second;
    }

    void put(int key, const string& value) {
        auto it = pos.find(key);
        if (it != pos.end()) {
            it->second->second = value;
            touch(it->second);
            return;
        }
        order.emplace_back(key, value);
        pos[key] = prev(order.end());
        if (static_cast<int>(pos.size()) > capacity) {
            pos.erase(order.front().first);  // 淘汰最久未使用的
            order.pop_front();
        }
    }
};`,
      js: `class LruCache {
  constructor(capacity) {
    this.capacity = capacity;
    this.map = new Map(); // Map 的迭代顺序就是插入顺序：队首是最久未使用
  }

  get(key) {
    if (!this.map.has(key)) return undefined;
    const value = this.map.get(key);
    this.map.delete(key); // 先删再插 = 移到队尾（最近使用）
    this.map.set(key, value);
    return value;
  }

  put(key, value) {
    if (this.map.has(key)) this.map.delete(key);
    this.map.set(key, value);
    if (this.map.size > this.capacity) {
      this.map.delete(this.map.keys().next().value); // 淘汰队首
    }
  }
}`
    }
  }
];

window.LESSON_QUIZZES = {
  "01": [
    {
      q: `下面这段代码的时间复杂度是？`,
      code: `for (int i = 0; i < n; i++) {
    for (int j = i; j < n; j++) {
        count++;
    }
}`,
      options: [`O(n)`, `O(n log n)`, `O(n²)`, `O(2ⁿ)`],
      answer: 2,
      explain: `内层循环执行 n − i 次，总数是 n + (n − 1) + … + 1 = n(n + 1) / 2。虽然不到 n²，但只差一个系数，化简后仍是 O(n²)。`
    },
    {
      q: `关于复杂度，下面哪种说法是正确的？`,
      code: ``,
      options: [`O(1) 的算法在任何输入规模下都比 O(n) 的算法快`, `ArrayList 的 add 是均摊 O(1)：扩容搬移的代价被大量便宜的追加摊平了`, `两个 O(n) 的循环前后相连，总复杂度是 O(n²)`, `递归函数一共调用 n 次，复杂度就一定是 O(n)`],
      answer: 1,
      explain: `A 错在只看阶不看常数：n 很小时 O(n²) 的插入排序可能更快。C 错在并列循环是相加：O(n + n) = O(n)，嵌套才相乘。D 错在没算每次调用内部的工作量。`
    }
  ],
  "02": [
    {
      q: `下面这段代码的运行结果是？`,
      code: `List<Integer> a = Arrays.asList(1, 2, 3);
a.set(0, 9);
a.add(4);
System.out.println(a);`,
      options: [`输出 [9, 2, 3, 4]`, `输出 [1, 2, 3, 4]`, `运行时抛出 UnsupportedOperationException`, `编译不通过：asList 返回的不能赋给 List`],
      answer: 2,
      explain: `Arrays.asList 返回的是套在数组上的定长视图：set 可以（而且会写回原数组），但 add 和 remove 会抛 UnsupportedOperationException。它能正常赋给 List，编译没有问题。想要能增删的列表，写 new ArrayList<>(Arrays.asList(1, 2, 3))。`
    },
    {
      q: `关于数组与 ArrayList，下面哪种说法是正确的？`,
      code: ``,
      options: [`向 ArrayList 的开头插入一个元素是 O(1)，因为不需要查找位置`, `ArrayList 的 add 每一次都是 O(1)，扩容不影响单次操作的复杂度`, `int[] a = {1, 2, 3} 且 int[] b = {1, 2, 3} 时，a.equals(b) 为 true`, `在中间插入平均要搬移一半的元素，是 O(n)；尾部追加则是均摊 O(1)`],
      answer: 3,
      explain: `A 错在头插要让全部 n 个元素右移。B 错在装满的那一次 add 要复制整个数组，是 O(n)，只是连续追加时均摊为 O(1)。C 错在数组没有重写 equals，比的是地址，内容相同也是 false，要用 Arrays.equals。D 正确：插入位置等概率时平均搬 n/2 个，仍是 O(n)。`
    }
  ],
  "03": [
    {
      q: `下面代码的输出是？（of 和 toText 是练习模板里给出的工具方法）`,
      code: `ListNode head = of(1, 2, 3, 4);
ListNode prev = null, curr = head;
while (curr != null) {
    ListNode next = curr.next;
    curr.next = prev;
    prev = curr;
    curr = next;
}
System.out.println(toText(prev));`,
      options: [`1 -> 2 -> 3 -> 4 -> null`, `4 -> 3 -> 2 -> 1 -> null`, `1 -> null`, `4 -> null`],
      answer: 1,
      explain: `这是迭代反转：每一轮让 curr 掉头指向 prev，再把 prev、curr 各前移一格。四轮之后全部节点都指向前驱，curr 变成 null，prev 停在原来的尾节点 4 上，它就是新头。如果去掉存 next 的那一步，执行完 curr.next = prev 之后就找不到后面的节点了，结果只剩 1 -> null。`
    },
    {
      q: `单链表里已知一个节点 cur（既不是头也不是尾），想在 O(1) 时间内删除它，可行的做法是？`,
      code: ``,
      options: [`把 cur.next 置为 null`, `从 head 开始找到 cur 的前驱，让前驱跳过 cur`, `把 cur.next 的值复制给 cur，再让 cur 跳过 cur.next`, `做不到：单链表删除节点至少需要 O(n)`],
      answer: 2,
      explain: `A 只是把 cur 之后的链表整段丢掉。B 结果正确，但找前驱必须从头遍历，是 O(n)。C 是经典技巧：用“值搬家”代替“节点搬家”，真正被摘掉的是后继节点，所以 cur 不能是尾节点。D 错在 C 就是 O(1) 的反例。`
    }
  ],
  "04": [
    {
      q: `下面代码的输出是？`,
      code: `Deque<Integer> stack = new ArrayDeque<>();
for (int x : new int[]{1, 2, 3, 4}) {
    stack.push(x);
}
System.out.println(stack.pop() + "," + stack.peek() + "," + stack.size());`,
      options: [`1,2,3`, `4,3,3`, `4,3,2`, `4,4,3`],
      answer: 1,
      explain: `push 依次压入 1、2、3、4，栈顶是最后进来的 4。pop() 弹出并返回 4；peek() 只看不取，返回新的栈顶 3；此时栈里还剩 3、2、1 三个元素，所以 size 是 3。选 4,3,2 的人多半把 peek 也当成了会移除元素的操作；选 1,2,3 的人把栈当成了先进先出的队列。`
    },
    {
      q: `用单调栈解“每日温度”（求每一天之后第一个更暖的日子）时，栈里保存的是什么、保持什么单调性？`,
      code: ``,
      options: [`保存温度值，对应的温度从栈底到栈顶递增`, `保存下标，对应的温度从栈底到栈顶递增`, `保存下标，对应的温度从栈底到栈顶递减`, `保存已经算出答案的天数，数量只增不减`],
      answer: 2,
      explain: `找“下一个更大元素”要维护一个递减的栈：今天更暖时，栈顶那些比今天冷的日子都等到了答案，被逐个弹出；最后今天入栈。存下标而不是温度值，是为了能用下标之差算出相隔的天数。如果栈是递增的，更暖的一天来时就无法判断谁该出栈。`
    }
  ],
  "05": [
    {
      q: `下面这段代码的输出是？`,
      code: `Queue<Integer> q = new ArrayDeque<>();
q.offer(1);
q.offer(2);
q.offer(3);
int a = q.peek();
int b = q.poll();
int c = q.peek();
System.out.println(a + " " + b + " " + c + " " + q.size());`,
      options: [`1 1 2 2`, `1 1 1 2`, `1 2 2 1`, `1 1 2 1`],
      answer: 0,
      explain: `peek 只看不取：第一次看到队首 1。poll 取走 1 并返回，队首变成 2，所以第二次 peek 是 2；此时队列里剩 2 和 3，size 为 2。B 错在第二次 peek：1 已经被 poll 取走；C 错在 poll 返回的是队首 1，不是 2；D 错在队列里还剩两个元素。`
    },
    {
      q: `用长度为 8 的数组实现环形队列，只用 head、tail 两个指针并牺牲一个槽位来判满。下面哪种说法是正确的？`,
      code: ``,
      options: [`最多能放 8 个元素，队满的条件是 tail == head`, `最多能放 7 个元素，队满的条件是 (tail + 1) % 8 == head`, `最多能放 7 个元素，但判满必须额外维护一个 size 变量`, `tail 走到下标 7 之后必须整体搬移元素，才能继续入队`],
      answer: 1,
      explain: `如果 8 个槽位全部占满，head 与 tail 重合，和队空无法区分。所以留一个空位：tail 的下一个位置是 head 即为满，此时恰好放了 7 个。A 错在 tail == head 是队空的条件；C 错在牺牲槽位正是为了不用 size；D 错在指针走到末尾后对 8 取模就回到 0，不需要搬移。`
    }
  ],
  "06": [
    {
      q: `下面这段代码的输出是？`,
      code: `Map<String, Integer> map = new HashMap<>();
map.put("a", 1);
map.put("b", 2);
map.put("a", 3);
map.remove("b");
map.put("c", map.getOrDefault("a", 0) + 1);
System.out.println(map.size() + " " + map.get("a") + " " + map.get("b") + " " + map.get("c"));`,
      options: [`2 3 null 4`, `3 3 null 4`, `2 1 null 3`, `2 3 0 4`],
      answer: 0,
      explain: `键已存在时 put 是更新而不是新增，所以第二次 put("a", 3) 之后仍然只有两个键；remove 掉 b 之后只剩 a；getOrDefault("a", 0) 取到 3，加 1 后存入 c，size 又变回 2。get("b") 对不存在的键返回 null。B 错在把更新当成了新增；C 错在以为 put 不会覆盖旧值；D 错在 get 对不存在的键返回的是 null 而不是 0。`
    },
    {
      q: `Point 类只重写了 equals、没有重写 hashCode。执行 map.put(new Point(1, 2), "A") 之后，map.get(new Point(1, 2)) 返回 null。原因是什么？`,
      code: ``,
      options: [`应该返回 A：两个 Point 的 equals 为 true，HashMap 就认得出它们是同一个键`, `因为它们是两个不同的对象，HashMap 一律按引用比较键`, `因为没有重写 hashCode，两个对象的哈希值不同，HashMap 按哈希值定位后直接判定不存在，根本不会调用 equals`, `因为 HashMap 不允许自定义类的对象作键`],
      answer: 2,
      explain: `HashMap 先用 hashCode 定位桶、再比较哈希值，最后才用 equals 兜底。没有重写 hashCode 时用的是与对象身份相关的默认值，两个新对象哈希值不同，查找在这一步就失败了。B 错在重写了 equals 的类完全可以作键，前提是同时重写 hashCode；A、D 把因果关系弄反了。正确做法是让 equals 相等的对象具有相同的 hashCode，或者直接用 record。`
    }
  ],
  "07": [
    {
      q: `下面代码的输出是？`,
      code: `static int calls = 0;

static long pow(long base, int exp) {
    calls++;
    if (exp == 0) return 1;
    long half = pow(base, exp / 2);
    return exp % 2 == 0 ? half * half : half * half * base;
}

// main 里：
calls = 0;
System.out.println(pow(2, 13) + " " + calls);`,
      options: [`8192 5`, `8192 4`, `8192 7`, `8192 13`],
      answer: 0,
      explain: `指数每次减半：13 → 6 → 3 → 1 → 0，连 exp = 0 的基准情形在内一共调用了 5 次，所以输出 8192 5。B 漏算了 exp = 0 的那一次。C 的 7 是乘法的次数（4 次自乘 + 3 次乘底数），不是调用次数。D 的 13 是朴素连乘时底数相乘的次数。调用次数等于 exp 的二进制位数加 1，所以快速幂是 O(log exp)。`
    },
    {
      q: `关于递归与分治，下面哪种说法是正确的？`,
      code: ``,
      options: [`只要每次递归调用的规模都严格变小，就不会抛 StackOverflowError`, `Java 会把尾递归自动优化成循环，所以尾递归写法不会栈溢出`, `满足 T(n) = 2T(n / 2) + O(n) 的分治算法，时间复杂度是 O(n log n)`, `朴素递归求 fib(30) 很慢，主要是因为递归调用本身比循环慢很多`],
      answer: 2,
      explain: `C 对：a = 2、b = 2、d = 1，log_b(a) = 1 = d，属于主定理的情形 2：每一层的总工作量都是 n，一共 log n 层，所以是 O(n log n)；归并排序和本课最大子数组的分治解法都是这个形式。A 错在栈深度仍然有限：本课的 tailSum(1000000) 每次都减 1，照样抛 StackOverflowError。B 错在 JVM 不做尾调用优化。D 错在真正的原因是重复求解：朴素 fib(30) 一共被调用 2692537 次，记忆化之后只要 59 次。`
    }
  ],
  "08": [
    {
      q: `用“固定取区间末尾为基准”的快速排序（Lomuto 分区）排一个已经升序的 8 元素数组，比较次数是多少？`,
      code: `int[] a = {1, 2, 3, 4, 5, 6, 7, 8};
quickSortLastPivot(a); // 每次分区：a[j] < a[hi] 就算一次比较`,
      options: [`约 n log₂ n = 24 次`, `n(n−1)/2 = 28 次`, `n − 1 = 7 次`, `n² = 64 次`],
      answer: 1,
      explain: `已有序时末尾元素总是区间最大值，分区后基准的左边是剩下的 n−1 个元素、右边为空：每次只切下 1 个。第 1 轮比较 7 次、第 2 轮 6 次……总共 7 + 6 + … + 1 = 28 次，退化成 O(n²)。`
    },
    {
      q: `关于排序算法的稳定性，下面哪种说法是正确的？`,
      code: ``,
      options: [`快速排序平均很快，所以它是稳定的`, `Java 的 Arrays.sort(int[]) 是稳定的`, `排序后相等元素的相对顺序不变就叫稳定；多关键字排序会依赖它`, `归并排序需要 O(n) 额外空间，所以它不稳定`],
      answer: 2,
      explain: `稳定性与快慢、空间都无关，只看相等元素会不会换位。快速排序、堆排序、选择排序不稳定；归并排序、插入排序稳定。Arrays.sort 对基本类型用双轴快排（不稳定），对对象数组才用稳定的 TimSort。`
    }
  ],
  "09": [
    {
      q: `下面代码的输出是？`,
      code: `int[] a = {1, 3, 3, 5, 7};
int lo = 0, hi = a.length;
while (lo < hi) {
    int mid = lo + (hi - lo) / 2;
    if (a[mid] <= 3) lo = mid + 1;
    else hi = mid;
}
System.out.println(lo);`,
      options: [`1`, `2`, `3`, `5`],
      answer: 2,
      explain: `这段代码是 upperBound：条件写的是 a[mid] <= 3，等于 3 的元素也要越过，所以找的是第一个大于 3 的下标。数组 [1, 3, 3, 5, 7] 里两个 3 占下标 1、2，第一个大于 3 的是下标 3 的 5。如果把 <= 改成 <，得到的就是 lowerBound，也就是第一个 3 的下标 1。`
    },
    {
      q: `用闭区间写法求 lowerBound（lo = 0，hi = n - 1，循环条件 lo <= hi），当 a[mid] >= target 时应该怎么更新？`,
      code: ``,
      options: [`hi = mid：mid 可能就是答案，要把它保留在区间里`, `hi = mid - 1，循环结束后返回 lo`, `lo = mid + 1，循环结束后返回 lo`, `直接 return mid，因为已经找到了一个大于等于 target 的元素`],
      answer: 1,
      explain: `在闭区间里写 hi = mid 会死循环：当 lo = hi = mid 且 a[mid] >= target 时，lo <= hi 一直成立而区间不再缩小。“保留 mid”是半开区间写法（hi = n、循环条件 lo < hi）里的做法；闭区间必须写 hi = mid - 1 把 mid 扔掉，循环结束时 lo = hi + 1，正好是第一个 >= target 的位置。a[mid] >= target 就直接返回也不行：左边可能还有更靠前的相等元素。`
    }
  ],
  "10": [
    {
      q: `一棵树的根是 1，左孩子是 2，右孩子是 3；2 只有右孩子 5，3 只有左孩子 6。下面两行输出依次是？`,
      code: `System.out.println(inorder(root));   // 中序：左 → 根 → 右
System.out.println(postorder(root)); // 后序：左 → 右 → 根`,
      options: [`[1, 2, 5, 3, 6] 和 [5, 2, 6, 3, 1]`, `[2, 5, 1, 6, 3] 和 [5, 2, 6, 3, 1]`, `[2, 5, 1, 3, 6] 和 [5, 6, 2, 3, 1]`, `[2, 5, 1, 6, 3] 和 [6, 3, 5, 2, 1]`],
      answer: 1,
      explain: `这棵树写成一行是 1(2(-,5),3(6,-))。中序先走左子树：2 没有左孩子，访问 2，再访问它的右孩子 5；回到根访问 1；右子树先访问 3 的左孩子 6，再访问 3，得到 [2, 5, 1, 6, 3]。后序要等左右都走完才访问根：5、2、6、3、1。A 的第一行是前序；C 把 6 当成了 3 的右孩子；D 的后序先走了右子树，变成了右 → 左 → 根。`
    },
    {
      q: `关于二叉树的遍历与重建，下面哪种说法是正确的？`,
      code: ``,
      options: [`由前序和后序遍历一定能唯一重建一棵二叉树`, `层序遍历的额外空间是 O(h)，h 是树高`, `对 n 个节点、高度为 h 的树做递归中序遍历：时间 O(n)，额外空间 O(h)`, `任何二叉树的中序遍历结果都是升序的`],
      answer: 2,
      explain: `C 对：每个节点恰好访问一次；递归栈最深时是从根到最远叶子的一条路径，长度就是树的高度 h。A 错：一个节点只有一个孩子时，前序和后序都说明不了它是左孩子还是右孩子，例如 1(-,2(3,-)) 与 1(-,2(-,3)) 的前序、后序完全相同，只有中序不同。B 错：层序遍历的队列最多要装下最宽一层的全部节点，是 O(w)，满二叉树的最后一层约有 n/2 个节点。D 错：只有二叉搜索树（左小右大）的中序才是升序，普通二叉树没有这个保证。`
    }
  ],
  "11": [
    {
      q: `一棵 BST 依次插入 50 30 70 20 40 60 80，然后删除 50（它有两个孩子）。约定用右子树中的最小节点（后继）顶替，输出是？`,
      code: `BstNode root = build(50, 30, 70, 20, 40, 60, 80);
root = delete(root, 50);
System.out.println(root.key + " " + inorder(root));`,
      options: [`70 [20, 30, 40, 60, 70, 80]`, `60 [20, 30, 40, 50, 60, 70, 80]`, `60 [20, 30, 40, 60, 70, 80]`, `60 [20, 30, 40, 60, 60, 70, 80]`],
      answer: 2,
      explain: `C 对：50 有两个孩子，用右子树里最小的键 60（后继）顶替：根的键变成 60，原来的 60 再从右子树里删掉，中序仍然是升序 [20, 30, 40, 60, 70, 80]。A 错在让右孩子 70 直接顶上来：要用的是右子树里最小的 60，不是右孩子本身。B 错在 50 已经被删掉，不该再出现。D 错在只把 60 复制到根上，却忘了删掉右子树里原来的 60。`
    },
    {
      q: `关于 BST 的平衡，下面哪种说法是正确的？`,
      code: ``,
      options: [`只要插入的键足够随机，BST 的高度就一定是 O(log n)，不需要再做平衡`, `按升序插入 n 个键，BST 的高度是 n，查找退化成 O(n)`, `验证一棵树是 BST，只要检查每个节点与它左右孩子的大小关系就够了`, `AVL 树插入之后最多旋转一次，删除之后也最多旋转一次`],
      answer: 1,
      explain: `B 对：升序插入时每个新键都是当前最大的，只能一路向右，n 个键连成一条链，高度是 n。A 错：随机顺序只是让高度在概率上接近 log n（本课实测 10000 个键约 30 层），最坏情况仍然是 O(n)，而真实数据常常本来就有序。C 错：左子树里的所有键都要小于根，不只是直接孩子，例如 10(5,15(6,20)) 每对父子都合规却不是 BST，必须带上下界。D 错：AVL 插入最多旋转一次，但删除之后的旋转可能让子树变矮，上层的祖先还要继续检查，最坏要旋转 O(log n) 次。`
    }
  ],
  "12": [
    {
      q: `下面代码的输出依次是？`,
      code: `PriorityQueue<Integer> pq = new PriorityQueue<>();
pq.offer(5);
pq.offer(1);
pq.offer(3);
pq.offer(2);
System.out.println(pq);
System.out.println(pq.poll());
System.out.println(pq);`,
      options: [`[1, 2, 3, 5]、1、[2, 5, 3]`, `[1, 2, 3, 5]、1、[2, 3, 5]`, `[1, 2, 3, 5]、2、[1, 3, 5]`, `[5, 1, 3, 2]、5、[1, 3, 2]`],
      answer: 0,
      explain: `默认是最小堆：offer 5 1 3 后底层堆数组是 [1, 5, 3]，再 offer 2 时 2 和父节点 5 交换得到 [1, 2, 3, 5]，这是堆数组的顺序而不是排序结果。poll 取出堆顶 1，末尾的 5 顶到根后和较小的孩子 2 交换，得到 [2, 5, 3]。堆只保证堆顶最小，其余顺序没有意义，所以 B 错；C、D 把 poll 当成了取最大值或按普通队列出队。`
    },
    {
      q: `关于建堆和 Top-K，下面哪种说法是正确的？`,
      code: ``,
      options: [`把 n 个数逐个 offer 进空堆来建堆，最坏也是 O(n)`, `求前 k 大应该把所有元素放进一个最大堆，再 poll k 次，这才是 O(n log k)`, `维护一个大小为 k 的最小堆，堆顶当门槛：新元素比堆顶大才替换进去，总复杂度 O(n log k)`, `PriorityQueue 是线程安全的，多个线程可以同时对它 offer 和 poll`],
      answer: 2,
      explain: `C 对：堆里始终只有 k 个元素，绝大多数元素只和堆顶比较一次，只有进堆的才付 O(log k)。A 错在逐个插入遇到降序输入时每个新元素都要一路换到根，最坏 O(n log n)；自底向上建堆才是 O(n)。B 错在把 n 个元素全放进堆，每次 offer 是 O(log n)，总共 O(n log n)。D 错：PriorityQueue 不是线程安全的，并发要用 PriorityBlockingQueue。`
    }
  ],
  "13": [
    {
      q: `graph = [[2, 1], [0], [0, 3], [2]]，调用 dfs(graph, 0, new boolean[4], order) 之后，order 是？`,
      code: `static void dfs(List<List<Integer>> graph, int v, boolean[] visited, List<Integer> order) {
    visited[v] = true;
    order.add(v);
    for (int next : graph.get(v)) {
        if (!visited[next]) dfs(graph, next, visited, order);
    }
}`,
      options: [`[0, 1, 3, 2]`, `[0, 1, 2, 3]`, `[0, 2, 3, 1]`, `[3, 2, 1, 0]`],
      answer: 2,
      explain: `DFS 按邻接表的顺序深入：先访问 0，它的邻居是 [2, 1]，先走 2；2 的邻居 [0, 3] 里 0 已访问，走 3；3 的邻居只有 2，已访问，退回 2，再退回 0，最后走 1，得到 [0, 2, 3, 1]。A 不可能：顶点 1 只有邻居 0，走到 1 之后只能退回 0，下一个轮到的只能是 2。B 是邻居按升序处理时的顺序（恰好也是这张图的 BFS 顺序），说明 DFS 的结果取决于邻接表。D 是顶点离开的顺序（后序），题目问的是到达的顺序。`
    },
    {
      q: `关于图的遍历，下面哪种说法是正确的？`,
      code: ``,
      options: [`BFS 用栈、DFS 用队列`, `在无权图里从起点做 BFS，第一次到达某个顶点时经过的边数就是最短路径的边数`, `拓扑排序对任何有向图都成立`, `DFS 的访问顺序与邻接表里邻居的顺序无关`],
      answer: 1,
      explain: `B 对：队列保证离起点近的顶点先被处理，所以第一次到达时走的边数一定最少，这也是 BFS 能求无权图最短路径的原因。A 把两种结构说反了：BFS 用队列，DFS 用栈或递归。C 错在只有有向无环图才有拓扑序，有环时 Kahn 排出的顶点会少于 n 个。D 错在 DFS 总是按邻接表的顺序挑下一个邻居，顺序不同结果就不同。`
    }
  ],
  "14": [
    {
      q: `边权非负的有向图如下，用本课的 dijkstra（小顶堆，距离相同时顶点编号小的先出堆）从顶点 0 出发，输出是？`,
      code: `int[][] edges = {{0, 1, 1}, {0, 2, 4}, {1, 2, 2}, {1, 3, 7}, {2, 3, 1}};
List<List<Edge>> graph = buildGraph(4, edges);
System.out.println(Arrays.toString(dijkstra(graph, 0)));`,
      options: [`[0, 1, 3, 4]`, `[0, 1, 4, 5]`, `[0, 1, 4, 8]`, `[0, 1, 3, 8]`],
      answer: 0,
      explain: `先确定 0（0），再确定 1（1）；2 有直达的 4，但绕道 1 只要 1 + 2 = 3；3 从 1 直达要 1 + 7 = 8，绕道 2 只要 3 + 1 = 4。所以是 [0, 1, 3, 4]。B 相当于漏了 1 → 2 这条边：2 取直达的 4，3 再由 2 更新成 4 + 1 = 5。C 是 2 和 3 都只看了直达边。D 是 2 被 1 更新了，但 3 只看了直达边 1 → 3。`
    },
    {
      q: `关于 Dijkstra、Bellman-Ford、Floyd-Warshall 与 Kruskal，下面哪种说法是正确的？`,
      code: ``,
      options: [`Dijkstra 只要边权都是整数，就允许出现负权边`, `Floyd-Warshall 的三重循环里，中转点 k 必须放在最外层`, `堆优化的 Dijkstra 里，每个顶点只会入堆一次`, `Kruskal 按权重从大到小处理边，两端已经连通的边也要选`],
      answer: 1,
      explain: `B 对：k 的含义是“允许经过顶点 k 中转”，必须等以 k 为中转的一整轮更新全部做完，才轮到下一个中转点。把 k 放到最内层，在只有 3 条边 1 → 0、2 → 3、3 → 1 的图上，2 到 0 会被算成不可达，而正确答案是 9。A 错在 Dijkstra 依赖“先确定的顶点距离不会再变小”，负权边会破坏这个前提：本课的反例里 0 到 2 被算成 4，正确是 1。C 错在一个顶点的距离每变小一次就要再入堆一次，出堆时发现是过期记录才跳过。D 错在方向反了：Kruskal 从小到大处理边，两端已经连通的边选了会成环，必须跳过。`
    }
  ],
  "15": [
    {
      q: `下面代码的输出是？（Trie 是本课的数组版字典树，只有 insert 时会打上结尾标记）`,
      code: `Trie trie = new Trie();
trie.insert("apple");
trie.insert("app");
System.out.println(trie.search("app") + " " + trie.search("appl") + " " + trie.startsWith("appl"));`,
      options: [`true true true`, `false false true`, `true false true`, `true false false`],
      answer: 2,
      explain: `app 被插入过，search 返回 true。appl 只是 apple 的前缀：节点走得通，但上面没有结尾标记，所以 search 返回 false；startsWith 只要求走得通，返回 true。把“走得通”当成“是单词”会误选第一项；把 startsWith 也当成要有结尾标记会误选最后一项。`
    },
    {
      q: `模式串 abab 的 next 数组是？（约定：next[i] 是 pattern[0..i] 的最长相等前后缀长度，next[0] = 0）`,
      code: ``,
      options: [`[0, 1, 2, 3]`, `[0, 0, 1, 2]`, `[-1, 0, 0, 1]`, `[0, 0, 0, 2]`],
      answer: 1,
      explain: `逐位看：a 没有真前后缀，记 0；ab 的前缀 a 不等于后缀 b，记 0；aba 的前后缀都是 a，记 1；abab 最长的相等前后缀是 ab，记 2。第三项是另一种教材口径：把 next 整体右移一位、next[0] 记成 -1，表示失配后 j 退到哪里；两种口径都行，但和本课的 j = next[j - 1] 不通用，混用会算错。`
    }
  ],
  "16": [
    {
      q: `下面是“求子集”的回溯，但收集结果时忘了拷贝。调用 backtrack(1, new ArrayList<>(), out) 之后，out 里的内容是？`,
      code: `static void backtrack(int start, List<Integer> path, List<List<Integer>> out) {
    out.add(path); // 注意：没有拷贝
    for (int i = start; i <= 3; i++) {
        path.add(i);
        backtrack(i + 1, path, out);
        path.remove(path.size() - 1);
    }
}`,
      options: [`[], [1], [1, 2], [1, 2, 3], [1, 3], [2], [2, 3], [3]`, `8 个空列表`, `[1, 2, 3] 重复 8 次`, `只有 4 个列表：[], [1], [2], [3]`],
      answer: 1,
      explain: `out 里存的 8 个元素其实是同一个 path 对象的 8 个引用。递归全部结束后撤销操作把 path 清空了，8 个引用看到的都是这个空列表。第一项是写了 new ArrayList<>(path) 拷贝之后才会得到的结果；收集结果时必须拷贝，就是因为回溯会继续修改 path。`
    },
    {
      q: `用回溯解 N 皇后（逐行放置）时，下面哪种做法既正确、剪枝又最有效？`,
      code: ``,
      options: [`某一行放某一列后，立刻检查是否与前面的皇后同列或同斜线，冲突就不往下递归`, `只排除同一列，斜线冲突留到放满最后一行再整盘检查`, `一旦发现某一行哪一列都放不下，就终止整个搜索`, `为了不重复，规定第 i 行的皇后只能放在第 i 列或更右边`],
      answer: 0,
      explain: `冲突一旦出现，后面无论怎么放都不可能合法，所以当场剪掉整棵子树既正确又最省。第二项结果也对，但斜线冲突要等放满才被检查：n = 4 时访问的节点从 17 个涨到 65 个。第三项错在把“这一行走不通”当成“整个问题无解”，正确做法是退回上一行换一列。第四项会漏解：4 皇后的解 [1, 3, 0, 2] 第 2 行就放在第 0 列。`
    }
  ],
  "17": [
    {
      q: `下面这段代码把 0-1 背包的一维数组写成了容量从小到大遍历。只有一件物品（重量 2、价值 12），输出是？`,
      code: `int[] dp = new int[6];
int w = 2, v = 12;
for (int c = w; c <= 5; c++) { // 容量从小到大
    dp[c] = Math.max(dp[c], dp[c - w] + v);
}
System.out.println(java.util.Arrays.toString(dp));`,
      options: [`[0, 0, 12, 12, 12, 12]`, `[0, 0, 12, 12, 24, 24]`, `[0, 0, 12, 12, 24, 36]`, `[0, 12, 12, 12, 12, 12]`],
      answer: 1,
      explain: `从小到大时，算 dp[4] 读到的 dp[2] 已经是这一轮更新过的 12，于是同一件物品被放了两次，得到 24；dp[5] 读到 dp[3] = 12，也是 24。第一项是从大到小（正确的 0-1 背包）的结果：读到的 dp[c - w] 还是上一轮的值。从小到大对应的是完全背包，每件物品可以放任意次。`
    },
    {
      q: `关于动态规划，下面哪种说法是正确的？`,
      code: ``,
      options: [`0-1 背包压成一维后容量必须从大到小遍历，因为每个状态依赖的是上一行中更小的下标`, `记忆化搜索与递推的复杂度不同，递推一定更快`, `能用贪心解决的问题也都能用动态规划，所以两者没有区别`, `朴素递归算爬楼梯很慢，是因为它的子问题互不重叠`],
      answer: 0,
      explain: `一维数组里 dp[c] 依赖 dp[c - w]：从大到小时它还没被这一轮改写，等价于二维表的上一行。第二项错在两者复杂度相同，记忆化只算用得到的状态，递推省去递归开销，谁更快要看具体问题。第三项错在贪心每步只留一个选择，动态规划要把所有选择都算一遍。第四项正好说反：慢的原因是子问题大量重叠却被重复计算。`
    }
  ],
  "18": [
    {
      q: `容量为 2 的 LRU 缓存依次执行下面的操作，最后一行输出什么？`,
      code: `LRUCache cache = new LRUCache(2);
cache.put(1, "a");
cache.put(2, "b");
cache.get(1);
cache.put(3, "c");
System.out.println(cache.get(2));`,
      options: [`输出 b`, `输出 null`, `输出 c`, `抛出异常`],
      answer: 1,
      explain: `get(1) 让 1 变成“最近使用”，于是最久未使用的是 2。put(3) 时容量已满，淘汰的就是 2，所以最后 get(2) 得到 null。如果 LRU 淘汰的是 1，说明忘了在 get 时把节点移到“最近使用”一端。`
    },
    {
      q: `统计了 100 万个不同单词的搜索次数，要实时给出前 10 名，下面哪种做法最合适？`,
      code: ``,
      options: [`每次都把 100 万个单词完整排序，取前 10：O(n log n)`, `把所有单词放进一个 TreeSet，每次取前 10 个`, `维护一个大小为 10 的最小堆，遍历一遍哈希表：O(n log 10)`, `用长度为 100 万的数组做计数排序`],
      answer: 2,
      explain: `只关心前 k 名时不需要全排序。大小为 k 的最小堆的堆顶是“榜上最不该留的”，新单词只有比它强才进堆，每个元素最多调整 log k 次，总代价 O(n log k)，而且堆只占 O(k) 空间。`
    }
  ]
};
