# 第 05 课：队列与双端队列 —— 环形数组

对应代码：[QueueDemo.java](./QueueDemo.java)

---

## 一、多语言横向对比

队列是 FIFO（先入先出）：只能从队尾进、队首出。各语言的差别主要在**用什么结构实现**，以及**队列空了怎么表现**（返回空值还是抛异常）。

| 维度 | **Java** | **Go** | **Python** | **C++** | **JS** |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 常用实现 | `ArrayDeque`，可扩容的环形数组 | 标准库没有队列类型，常用切片或 `container/list` | `collections.deque`，由内存块串成的双向链表 | `std::queue`，默认基于 `std::deque` | `Array`，用 `push` 与 `shift` 模拟 |
| 入队 / 出队 | `offer` / `poll`，均摊 O(1) | `append` / `q = q[1:]`，均摊 O(1) | `append` / `popleft`，O(1) | `push` / `pop`，均摊 O(1)，`pop` 没有返回值 | `push` 均摊 O(1)，`shift` 是 O(n) |
| 查看队首 | `peek()` | `q[0]`，先判断 `len(q)` | `q[0]`，空队列抛 `IndexError` | `front()`，空队列上是未定义行为 | `q[0]`，空队列得到 `undefined` |
| 队空时出队 | `poll` 返回 `null`，`remove` 抛 `NoSuchElementException` | 不判空就取 `q[0]` 会 panic | `popleft` 抛 `IndexError` | 未定义行为，必须先用 `empty()` 判空 | `shift` 返回 `undefined` |
| 双端操作 | `addFirst` / `addLast` / `pollFirst` / `pollLast` | `container/list` 的 `PushFront` / `PushBack` | `appendleft` / `append` / `popleft` / `pop` | 直接用 `std::deque` 的 `push_front` / `push_back` | `unshift` / `shift`，同样是 O(n) |
| 能否放空值 | `ArrayDeque` 不允许 `null` | 切片的零值与真实存入的值无法区分 | `None` 是合法元素 | 没有空值的概念，按值存取 | `null` 与 `undefined` 都是合法元素 |

> **关键认知**：队列的本职是“两端各 O(1)”：一端只进、一端只出。任何“从数组头部删除”的实现都要搬移元素，退化成 O(n)；环形数组用两个会回绕的下标绕开了这个问题。

---

## 二、核心知识精讲（数形结合）

### 1. FIFO 与朴素数组队列的问题

入队只是追加到数组尾部，没问题；出队要删掉最前面的元素，后面的每个元素都得左移一位补位。

```text
入队 1 到 5：[1][2][3][4][5]

出队 1：[ ][2][3][4][5] → [2][3][4][5][ ]    搬 4 个
出队 2：[ ][ ][3][4][5] → [3][4][5][ ][ ]    搬 3 个
出队 3：搬 2 个    出队 4：搬 1 个    出队 5：搬 0 个

出完 5 个元素共搬 4 + 3 + 2 + 1 + 0 = 10 次；n 次出队共搬 n(n-1)/2 次，n = 1000 时是 499500 次。
```

`ArrayList` 的 `remove(0)` 内部做的也是同一次搬移，所以拿 `ArrayList` 当队列，出队同样是 O(n)：出队 n 次合计 O(n²)。

### 2. 环形队列：head、tail 与回绕

![环形队列](../../assets/dsa-learning-illustrations/05-circular-queue.png)

解决思路：出队后不搬移，只让队首下标 `head` 后移；入队下标 `tail` 走到数组末尾时绕回下标 0，接着使用前面腾出来的空位。数组在逻辑上首尾相接，成了“环”，所以叫环形队列（也叫循环队列）。

```text
RingQueue(4)：数组长度 4，最多放 3 个元素。下面是 ./jw run 05 第 2 节的逐行轨迹

操作        head  tail   物理数组（下标 0 在左）   逻辑队列      说明
offer(1)      0     1    [1, _, _, _]             [1]
offer(2)      0     2    [1, 2, _, _]             [1, 2]
offer(3)      0     3    [1, 2, 3, _]             [1, 2, 3]     满：(3 + 1) % 4 == 0 == head
offer(4)      0     3    [1, 2, 3, _]             [1, 2, 3]     队满：返回 false，状态不变
poll()        1     3    [_, 2, 3, _]             [2, 3]        返回 1
offer(4)      1     0    [_, 2, 3, 4]             [2, 3, 4]     tail 回绕：3 + 1 对 4 取模得 0
poll()        2     0    [_, _, 3, 4]             [3, 4]        返回 2
offer(5)      2     1    [5, _, 3, 4]             [3, 4, 5]     写进下标 0：最早出队腾出的位置
poll()        3     1    [5, _, _, 4]             [4, 5]        返回 3
offer(6)      3     2    [5, 6, _, 4]             [4, 5, 6]
poll()        0     2    [5, 6, _, _]             [5, 6]        head 回绕到 0，返回 4
poll()        1     2    [_, 6, _, _]             [6]           返回 5
poll()        2     2    [_, _, _, _]             []            返回 6；head == tail，队空
poll()        2     2    [_, _, _, _]             []            队空：返回 null
```

读法：`head` 指向队首元素，`tail` 指向下一个可写的空位；从 `head` 出发沿下标递增方向走到 `tail`（走到末尾就回到 0），经过的就是队列里的元素。上表中 `offer(4)` 那一行，`tail` 从 3 走到 0，之后 `offer(5)` 写进的正是下标 0。

| 状态 | 判定条件 | 含义 |
| :--- | :--- | :--- |
| 空 | `head == tail` | 两个指针重合，中间没有元素 |
| 满 | `(tail + 1) % capacity == head` | `tail` 再走一步就追上 `head`：只剩一个空位 |
| 元素个数 | `(tail - head + capacity) % capacity` | `tail` 回绕到 `head` 前面时差值是负数，加一个 `capacity` 修正 |

为什么要“牺牲一个槽位”：如果数组被完全填满，`head` 与 `tail` 也会重合，与“队空”无法区分。只用两个指针，就必须留一个空位；不愿意浪费这个槽位，就得另外维护一个 `size` 计数。

```mermaid
flowchart LR
    A["offer(v)"] --> B{"(tail + 1) % capacity == head"}
    B -->|"是：队满"| C["返回 false"]
    B -->|"否"| D["data[tail] = v"]
    D --> E["tail = (tail + 1) % capacity"]
    E --> F["返回 true"]
```

### 3. ArrayDeque：队列、双端队列、栈一把抓

手写的 `RingQueue` 容量固定、只能放 `int`。日常写代码用 `java.util.ArrayDeque`：它底层同样是环形数组，装不下时自动换成更大的数组，入队出队都是均摊 O(1)，也没有容量上限。

```java
Queue<Integer> q = new ArrayDeque<>();   // 惯用写法：用接口类型声明，实现类只出现在 new 后面
q.offer(1);                                // 入队（队尾）；队列无界，永远返回 true
Integer head = q.peek();                   // 查看队首，不出队；队空返回 null
Integer first = q.poll();                  // 出队（队首）；队空返回 null，不抛异常
```

`Deque`（Double Ended Queue，双端队列）接口的 12 个方法 = 两端 × 三种口径：

| 操作 | 抛异常的版本 | 返回特殊值的版本 |
| :--- | :--- | :--- |
| 插入 | `addFirst(e)` / `addLast(e)` | `offerFirst(e)` / `offerLast(e)` |
| 删除 | `removeFirst()` / `removeLast()` | `pollFirst()` / `pollLast()` |
| 查看 | `getFirst()` / `getLast()` | `peekFirst()` / `peekLast()` |

`Queue` 接口的 6 个方法在 `Deque` 里各有一个等价实现：`add` 对应 `addLast`、`offer` 对应 `offerLast`、`remove` 对应 `removeFirst`、`poll` 对应 `pollFirst`、`element` 对应 `getFirst`、`peek` 对应 `peekFirst`；当作栈用时，`push` 等价于 `addFirst`、`pop` 等价于 `removeFirst`。所以同一个 `ArrayDeque`，用 `Queue` 声明就是队列，用 `Deque` 声明就是双端队列，用 `push` / `pop` 就是第 04 课的栈。

四个高频踩坑点：

- 队空时 `remove` / `element` / `pop` 会抛 `NoSuchElementException`；拿不准就统一用 `poll` / `peek`，队空返回 `null`。
- `ArrayDeque` 不允许 `null` 元素，`offer(null)` 抛 `NullPointerException`：它正是靠 `poll` 返回 `null` 来表示队空的。
- 不要再用 `java.util.Stack`：它继承自 `Vector`，方法都带同步，Javadoc 自己也推荐改用 `Deque`。
- 不要用 `ArrayList` 当队列：`remove(0)` 每次都要整体左移，是 O(n)。

### 4. 单调队列：滑动窗口最大值 O(n)

问题：对数组里每个长度为 k 的窗口求最大值，共 n − k + 1 个答案。对每个窗口重新扫一遍是 O(n·k)；单调队列只要 O(n)。

做法：用双端队列存**下标**，并维护“对应的值从队首到队尾单调递减”。每进来一个新元素 `nums[i]`：先看队首下标是否已经滑出窗口，再把队尾所有不比它大的弹掉，最后把它放到队尾。因为队列单调递减，队首永远是当前窗口的最大值。

| i | 新入元素 | 队首过期 | 队尾弹出 | 队列里的值（队首在左） | 窗口 | 最大值 |
| :-: | :-: | :-: | :-: | :--- | :--- | :-: |
| 0 | 1 | 0 | 0 | [1] | 不满 3 个 | 不输出 |
| 1 | 3 | 0 | 1 | [3] | 不满 3 个 | 不输出 |
| 2 | 1 | 0 | 0 | [3, 1] | [1, 3, 1] | 3 |
| 3 | 2 | 0 | 1 | [3, 2] | [3, 1, 2] | 3 |
| 4 | 0 | 1 | 0 | [2, 0] | [1, 2, 0] | 2 |
| 5 | 5 | 0 | 2 | [5] | [2, 0, 5] | 5 |

为什么敢扔掉队尾：被弹出的值比新元素更早进入窗口，因此也更早离开窗口；在离开之前它一直被新元素压着，不可能再成为最大值。

为什么是 O(n)：每个下标最多入队一次、出队一次，n 个元素总共至多 2n 次队列操作，时间 O(n)，额外空间 O(k)。LeetCode 239 的示例 `[1, 3, -1, -3, 5, 3, 6, 7]`、k = 3，答案是 `[3, 3, 5, 5, 6, 7]`。

| 对比项 | 第 04 课的单调栈 | 单调队列 |
| :--- | :--- | :--- |
| 进出方式 | 只在栈顶进出 | 队尾进，队首出 |
| 典型用途 | 找每个元素两侧第一个比它大或小的元素 | 滑动窗口里的最大值或最小值 |
| Java 写法 | `ArrayDeque` 的 `push` / `pop` | `ArrayDeque` 的 `offerLast` / `pollLast` / `pollFirst` |
| 复杂度 | 每个元素进出至多一次，O(n) | 每个下标进出至多一次，O(n) |

### 5. 两个栈实现队列：均摊 O(1)

栈只能从同一端进出，队列要从一端进、另一端出。用两个栈：`in` 只管入队，`out` 只管出队。把 `in` 的元素逐个弹出再压进 `out`，顺序正好翻转一次，最早进入的元素来到 `out` 的栈顶。

```text
与程序输出一致（栈顶在左）
push 1、2、3：              in = [3, 2, 1]  out = []       out 为空：倒栈 3 个，pop() 得到 1
再 pop() 得到 2：           in = []         out = [3]       out 没空，不倒
push 4、5：                 in = [5, 4]     out = [3]
pop() 得到 3：              in = [5, 4]     out = []        out 没空，不倒
pop()：out 空了，倒栈得 4： in = []         out = [5]       4、5 被倒过去，4 在栈顶
pop() 得到 5：              in = []         out = []
```

```mermaid
flowchart TD
    A["pop()"] --> B{"out 是否为空"}
    B -->|"是"| C["把 in 的元素逐个弹出，压入 out"]
    B -->|"否"| D["不动 out"]
    C --> E["弹出 out 的栈顶：它是最早进入的元素"]
    D --> E
```

唯一的讲究是“**out 空了才倒**”：`out` 里还有元素就倒，新倒进来的会压在旧的上面，顺序就乱了。上表的搬移次数是 3、0、0、2、0：5 次入队加 5 次出队一共 10 次操作，总共只搬了 5 次。

为什么是均摊 O(1)：每个元素最多被倒一次，n 次操作的总搬移不超过 n；单次 `pop` 最坏 O(n)，但摊到每次操作上是 O(1)。这和第 01 课动态数组扩容是同一个道理。

### 6. 常见误区

| 错误做法 | 后果与正解 |
| :--- | :--- |
| 用 `head == tail` 判满 | 它同时也是队空的条件；应用 `(tail + 1) % capacity == head`，或另外维护 `size` |
| 指针加 1 后不取模 | 走到数组末尾就下标越界；`head`、`tail` 每次移动都要对容量取模 |
| 以为 `poll` 队空会抛异常 | `poll` 返回 `null`，抛异常的是 `remove`；把 `poll` 的返回值直接拆箱成 `int` 才会抛 `NullPointerException` |
| 往 `ArrayDeque` 里放 `null` | 直接抛 `NullPointerException`；需要表示“没有值”就另加标志位 |
| 单调队列里存值而不是下标 | 无法判断队首是否已经滑出窗口；存下标，值随时可以通过 `nums[i]` 取到 |
| 两个栈实现队列时每次 `pop` 都倒栈 | 每次都倒就没有均摊保证；只在 `out` 为空时倒 |

---

## 三、动手运行与小练习

```bash
./jw run 05      # 运行本课，对照源码里的箭头注释看每一行输出
```

> **提示**：互动工作台（`./studio.sh`）的 🔬 实验室里有“环形队列与单调队列”实验，建议学完本课动手试一试，对照着看 `head` 与 `tail` 的回绕过程。

**课后练习：**

1. 完成配套练习并判题：`./jw test 05`（实现“只用两个指针的环形队列”“单调队列求滑动窗口最大值”“用队列模拟吃不上饭的学生”“两个栈实现队列”）。
2. 把第 2 节轨迹表里的容量改成 6，在纸上画出 offer 1 到 5、offer 6 被拒绝、poll 两次、再 offer 6 和 7 时的 `head` 与 `tail`；再想清楚：如果不想牺牲槽位，还能怎样区分空和满？

---

上一课：[第 04 课：栈：括号匹配、求值与单调栈](../04_stack/README.md) | 下一课：[第 06 课：哈希表：冲突处理与扩容](../06_hash_table/README.md)
