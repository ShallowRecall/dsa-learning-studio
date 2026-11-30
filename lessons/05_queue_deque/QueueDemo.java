// ============================================================================
// 第 05 课：队列与双端队列 —— 环形数组
// ============================================================================
// 学习目标：
//   1. 说清 FIFO（先入先出），并指出“用普通数组做队列”慢在出队要整体搬移
//   2. 用 head / tail 两个指针实现环形数组队列，讲清回绕与“牺牲一个槽位”判满
//   3. 熟练使用 ArrayDeque：既当队列（offer / poll / peek），又当双端队列
//   4. 用单调队列在 O(n) 时间内求滑动窗口最大值
//   5. 用两个栈实现队列，并解释为什么出队是均摊 O(1)
//
// 运行方式：
//   ./jw run 05          （等价于 java -ea lessons/05_queue_deque/QueueDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

public class QueueDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. FIFO：朴素数组队列，出队为什么要搬移 ===");
        // -> 输出: === 1. FIFO：朴素数组队列，出队为什么要搬移 ===
        demoNaiveQueue();

        System.out.println("\n=== 2. 环形队列：head / tail 与回绕 ===");
        // -> 输出: === 2. 环形队列：head / tail 与回绕 ===
        demoRingQueue();

        System.out.println("\n=== 3. ArrayDeque：队列与双端队列的惯用写法 ===");
        // -> 输出: === 3. ArrayDeque：队列与双端队列的惯用写法 ===
        demoArrayDeque();

        System.out.println("\n=== 4. 单调队列：滑动窗口最大值 ===");
        // -> 输出: === 4. 单调队列：滑动窗口最大值 ===
        demoSlidingWindow();

        System.out.println("\n=== 5. 用两个栈实现队列（均摊 O(1)） ===");
        // -> 输出: === 5. 用两个栈实现队列（均摊 O(1)） ===
        demoStackQueue();
    }

    // ---------------------------------------------------------------- 1. 朴素数组队列

    /**
     * 朴素队列的出队：取走 data[0]，后面的元素整体左移补位。返回这次搬移了多少个元素。
     * [原理] 入队只是追加到数组尾部，O(1)，没有问题；出队却要删“头部”，而数组只有“在尾部增 / 删”才是 O(1)。
     *        ArrayList.remove(0) 内部做的也是同一次搬移，所以拿 ArrayList 当队列，出队同样是 O(n)。
     * [复杂度] 时间 O(n)，额外空间 O(1)
     */
    static int naivePoll(int[] data, int size) {
        System.arraycopy(data, 1, data, 0, size - 1);   // 把下标 1 到 size-1 的元素整体左移一位
        return size - 1;
    }

    static void demoNaiveQueue() {
        int[] data = {1, 2, 3, 4, 5};   // 入队 1 到 5 之后的状态（队首在下标 0）
        int size = data.length;
        long moves = 0;
        System.out.println("朴素队列：出队取走 data[0]，再把后面的元素整体左移补位");
        // -> 输出: 朴素队列：出队取走 data[0]，再把后面的元素整体左移补位
        for (int i = 0; i < 5; i++) {
            int v = data[0];   // 队首元素
            moves += naivePoll(data, size--);
            System.out.println("poll() = " + v + "，为了补位搬移了 " + size + " 个元素，剩下 " + Arrays.toString(Arrays.copyOf(data, size)));
            // -> 输出: poll() = 1，为了补位搬移了 4 个元素，剩下 [2, 3, 4, 5]
            // -> 输出: poll() = 2，为了补位搬移了 3 个元素，剩下 [3, 4, 5]
            // -> 输出: poll() = 3，为了补位搬移了 2 个元素，剩下 [4, 5]
            // -> 输出: poll() = 4，为了补位搬移了 1 个元素，剩下 [5]
            // -> 输出: poll() = 5，为了补位搬移了 0 个元素，剩下 []
        }
        System.out.println("5 次出队共搬移 " + moves + " 次 = 4 + 3 + 2 + 1 + 0；n 次出队共搬移 n(n-1)/2 次，n = 1000 时要搬 " + 1000L * 999 / 2 + " 次");
        // -> 输出: 5 次出队共搬移 10 次 = 4 + 3 + 2 + 1 + 0；n 次出队共搬移 n(n-1)/2 次，n = 1000 时要搬 499500 次
        System.out.println("单次出队 O(n)、n 次出队 O(n^2)。出队后不搬移行不行？那就要让队首下标后移，可数组前部的空间会被白白浪费");
        // -> 输出: 单次出队 O(n)、n 次出队 O(n^2)。出队后不搬移行不行？那就要让队首下标后移，可数组前部的空间会被白白浪费
    }

    // ---------------------------------------------------------------- 2. 环形队列

    /**
     * 环形队列：固定容量的数组 + 两个指针。head 指向队首元素，tail 指向下一个可写的空位。
     * [原理] 指针走到数组末尾后再 +1 就回到 0（对容量取模），数组逻辑上首尾相接成“环”。
     *        约定“tail 的下一个位置是 head”为队满：牺牲一个槽位，才能只用两个指针区分“空”与“满”，
     *        所以长度为 capacity 的数组最多放 capacity - 1 个元素。
     * [语法] 外围类 QueueDemo 可以直接读写嵌套类的 private 成员（q.head），演示代码因此不用写 getter。
     */
    static class RingQueue {
        private final int[] data;
        private int head;
        private int tail;

        RingQueue(int capacity) {
            data = new int[capacity];
        }

        /** 入队：队满返回 false，且不改变任何状态。[复杂度] O(1) */
        boolean offer(int v) {
            if (isFull()) {
                return false;
            }
            data[tail] = v;
            tail = (tail + 1) % data.length;   // 回绕：tail 走到末尾就回到 0
            return true;
        }

        /** 出队：队空返回 null，不抛异常。[复杂度] O(1)，不搬移任何元素 */
        Integer poll() {
            if (isEmpty()) {
                return null;
            }
            int v = data[head];
            head = (head + 1) % data.length;
            return v;
        }

        /** 元素个数。[原理] tail 回绕到 head 前面时 tail - head 是负数，加一个 capacity 再取模就修正回来了。[复杂度] O(1) */
        int size() {
            return (tail - head + data.length) % data.length;
        }

        boolean isEmpty() {
            return head == tail;
        }

        boolean isFull() {
            return (tail + 1) % data.length == head;
        }

        /** 逻辑顺序（队首在前）。 */
        @Override
        public String toString() {
            List<Integer> order = new ArrayList<>();
            for (int i = head; i != tail; i = (i + 1) % data.length) {
                order.add(data[i]);
            }
            return order.toString();
        }

        /** 物理数组的样子（下标 0 在最左），用来观察元素怎样在数组里“绕圈”。空位画成 _。 */
        private String raw() {
            int n = data.length;
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < n; i++) {
                boolean used = (i - head + n) % n < size();   // 从 head 往后数，前 size() 个位置是已占用的
                sb.append(i > 0 ? ", " : "").append(used ? String.valueOf(data[i]) : "_");
            }
            return sb.append("]").toString();
        }
    }

    static void demoRingQueue() {
        RingQueue q = new RingQueue(4);
        System.out.println("RingQueue(4)：数组长度 4，最多放 3 个元素。head 指向队首，tail 指向下一个空位");
        // -> 输出: RingQueue(4)：数组长度 4，最多放 3 个元素。head 指向队首，tail 指向下一个空位
        offerTrace(q, 1);
        offerTrace(q, 2);
        offerTrace(q, 3);   // 放进第 3 个后 (tail + 1) % 4 == head，队满
        offerTrace(q, 4);   // 队满：返回 false，head / tail 都不变
        pollTrace(q);
        offerTrace(q, 4);   // 写到下标 3 之后 tail 回绕到 0
        pollTrace(q);
        offerTrace(q, 5);   // 写进下标 0：这是最早被出队、已经腾出来的位置
        pollTrace(q);
        offerTrace(q, 6);
        pollTrace(q);       // head 回绕到 0
        pollTrace(q);
        pollTrace(q);       // 队空：head == tail
        pollTrace(q);       // 队空：返回 null
        System.out.println("全程没有搬移任何元素：入队出队都只是移动一个下标，O(1)。代价是容量固定，满了只能拒绝新元素");
        // -> 输出: 全程没有搬移任何元素：入队出队都只是移动一个下标，O(1)。代价是容量固定，满了只能拒绝新元素
    }

    /** 入队并打印之后的状态：返回值、两个指针、物理数组、逻辑队列。 */
    static void offerTrace(RingQueue q, int v) {
        boolean ok = q.offer(v);
        System.out.println("offer(" + v + ") 返回 " + ok + "   head=" + q.head + " tail=" + q.tail + "   数组 " + q.raw() + "   队列 " + q);
        // -> 输出: offer(1) 返回 true   head=0 tail=1   数组 [1, _, _, _]   队列 [1]
        // -> 输出: offer(2) 返回 true   head=0 tail=2   数组 [1, 2, _, _]   队列 [1, 2]
        // -> 输出: offer(3) 返回 true   head=0 tail=3   数组 [1, 2, 3, _]   队列 [1, 2, 3]
        // -> 输出: offer(4) 返回 false   head=0 tail=3   数组 [1, 2, 3, _]   队列 [1, 2, 3]
        // -> 输出: offer(4) 返回 true   head=1 tail=0   数组 [_, 2, 3, 4]   队列 [2, 3, 4]
        // -> 输出: offer(5) 返回 true   head=2 tail=1   数组 [5, _, 3, 4]   队列 [3, 4, 5]
        // -> 输出: offer(6) 返回 true   head=3 tail=2   数组 [5, 6, _, 4]   队列 [4, 5, 6]
    }

    /** 出队并打印之后的状态（从左到右求值：先执行 poll，再读取 head / tail）。 */
    static void pollTrace(RingQueue q) {
        System.out.println("poll() 返回 " + q.poll() + "   head=" + q.head + " tail=" + q.tail + "   数组 " + q.raw() + "   队列 " + q);
        // -> 输出: poll() 返回 1   head=1 tail=3   数组 [_, 2, 3, _]   队列 [2, 3]
        // -> 输出: poll() 返回 2   head=2 tail=0   数组 [_, _, 3, 4]   队列 [3, 4]
        // -> 输出: poll() 返回 3   head=3 tail=1   数组 [5, _, _, 4]   队列 [4, 5]
        // -> 输出: poll() 返回 4   head=0 tail=2   数组 [5, 6, _, _]   队列 [5, 6]
        // -> 输出: poll() 返回 5   head=1 tail=2   数组 [_, 6, _, _]   队列 [6]
        // -> 输出: poll() 返回 6   head=2 tail=2   数组 [_, _, _, _]   队列 []
        // -> 输出: poll() 返回 null   head=2 tail=2   数组 [_, _, _, _]   队列 []
    }

    // ---------------------------------------------------------------- 3. ArrayDeque

    static void demoArrayDeque() {
        // [最佳实践] 用接口 Queue 作声明类型、ArrayDeque 作实现：只暴露队列该有的操作。底层是可扩容的环形数组，
        //            装不下时才整体搬家，所以入队出队都是均摊 O(1)，而且不像手写 RingQueue 那样有容量上限。
        Queue<Integer> q = new ArrayDeque<>();
        q.offer(1);
        q.offer(2);
        q.offer(3);
        System.out.println("offer 1、2、3 之后：" + q + "，peek() = " + q.peek() + "（peek 只看不取）");
        // -> 输出: offer 1、2、3 之后：[1, 2, 3]，peek() = 1（peek 只看不取）
        System.out.println("poll() = " + q.poll() + "，poll() = " + q.poll() + "，poll() = " + q.poll() + "：先入先出");
        // -> 输出: poll() = 1，poll() = 2，poll() = 3：先入先出
        System.out.println("队空时 peek() = " + q.peek() + "，poll() = " + q.poll() + "（返回 null，不抛异常）");
        // -> 输出: 队空时 peek() = null，poll() = null（返回 null，不抛异常）
        try {
            q.remove();
        } catch (java.util.NoSuchElementException e) {
            System.out.println("队空时 remove() 抛出 " + e.getClass().getName() + "：拿不准队列是否为空就用 poll");
            // -> 输出: 队空时 remove() 抛出 java.util.NoSuchElementException：拿不准队列是否为空就用 poll
        }
        // [避坑] ArrayDeque 不允许 null 元素，offer(null) 会抛 NullPointerException：它要靠 poll 返回 null 表示队空。

        // Deque = Double Ended QUEue：两端都能进出
        Deque<Integer> dq = new ArrayDeque<>();
        dq.addLast(1);
        dq.addLast(2);
        dq.addFirst(0);
        System.out.println("Deque：addLast(1)、addLast(2)、addFirst(0) 之后是 " + dq + "，peekFirst() = " + dq.peekFirst() + "，peekLast() = " + dq.peekLast());
        // -> 输出: Deque：addLast(1)、addLast(2)、addFirst(0) 之后是 [0, 1, 2]，peekFirst() = 0，peekLast() = 2
        System.out.println("pollFirst() = " + dq.pollFirst() + "，pollLast() = " + dq.pollLast() + "，剩下 " + dq);
        // -> 输出: pollFirst() = 0，pollLast() = 2，剩下 [1]
        // [对比] 第 04 课的栈：push(e) 等价于 addFirst(e)，pop() 等价于 removeFirst()，同一个 ArrayDeque 就能当栈用。
        //        按优先级出队的 PriorityQueue 不是 FIFO，放到第 12 课。
    }

    // ---------------------------------------------------------------- 4. 单调队列

    /**
     * 滑动窗口最大值（LeetCode 239）。双端队列里存下标，对应的值从队首到队尾单调递减，所以队首永远是当前窗口的最大值。
     * [原理] 新元素 nums[i] 进来时，队尾所有不比它大的都弹出：它们比 nums[i] 先进窗口，也会先离开窗口，
     *        从此不可能再当最大值。队首下标 <= i - k 说明已经滑出窗口，从队首弹掉。
     * [复杂度] 每个下标恰好入队一次、出队至多一次：时间 O(n)，额外空间 O(k)
     */
    static int[] maxSlidingWindow(int[] nums, int k, boolean trace) {
        int n = nums.length;
        int[] res = new int[n - k + 1];
        ArrayDeque<Integer> dq = new ArrayDeque<>();   // 存下标
        for (int i = 0; i < n; i++) {
            int expired = 0;
            while (!dq.isEmpty() && dq.peekFirst() <= i - k) {   // 队首已经滑出窗口
                dq.pollFirst();
                expired++;
            }
            int dropped = 0;
            while (!dq.isEmpty() && nums[dq.peekLast()] <= nums[i]) {   // 队尾不比新元素大：以后轮不到它，弹出
                dq.pollLast();
                dropped++;
            }
            dq.offerLast(i);
            String window = "";
            if (i >= k - 1) {
                res[i - k + 1] = nums[dq.peekFirst()];
                window = "，窗口最大值 = " + res[i - k + 1];
            }
            if (trace) {
                System.out.println("i=" + i + " 入 " + nums[i] + "：队首过期 " + expired + " 个、队尾弹出 " + dropped + " 个，队列 "
                        + dq.stream().map(idx -> nums[idx]).toList() + window);   // 队列里存的是下标，这里换成对应的值
                // -> 输出: i=0 入 1：队首过期 0 个、队尾弹出 0 个，队列 [1]
                // -> 输出: i=1 入 3：队首过期 0 个、队尾弹出 1 个，队列 [3]
                // -> 输出: i=2 入 1：队首过期 0 个、队尾弹出 0 个，队列 [3, 1]，窗口最大值 = 3
                // -> 输出: i=3 入 2：队首过期 0 个、队尾弹出 1 个，队列 [3, 2]，窗口最大值 = 3
                // -> 输出: i=4 入 0：队首过期 1 个、队尾弹出 0 个，队列 [2, 0]，窗口最大值 = 2
                // -> 输出: i=5 入 5：队首过期 0 个、队尾弹出 2 个，队列 [5]，窗口最大值 = 5
            }
        }
        return res;
    }

    static void demoSlidingWindow() {
        int[] nums = {1, 3, 1, 2, 0, 5};
        System.out.println("nums = " + Arrays.toString(nums) + "，k = 3。队列里存下标，这里显示它们对应的值（从队首到队尾递减）");
        // -> 输出: nums = [1, 3, 1, 2, 0, 5]，k = 3。队列里存下标，这里显示它们对应的值（从队首到队尾递减）
        int[] res = maxSlidingWindow(nums, 3, true);
        System.out.println("结果 = " + Arrays.toString(res) + "（n - k + 1 = " + res.length + " 个窗口）");
        // -> 输出: 结果 = [3, 3, 2, 5]（n - k + 1 = 4 个窗口）
        System.out.println("LeetCode 239 的示例 [1, 3, -1, -3, 5, 3, 6, 7]、k = 3 的结果是 " + Arrays.toString(maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3, false)));
        // -> 输出: LeetCode 239 的示例 [1, 3, -1, -3, 5, 3, 6, 7]、k = 3 的结果是 [3, 3, 5, 5, 6, 7]
        // [对比] 对每个窗口都重新扫一遍求最大值是 O(n·k)；单调队列让每个下标进出各至多一次，整体 O(n)。
        // [对比] 第 04 课的单调栈只在一端进出；单调队列是队尾进、队首出，所以必须用双端队列。
    }

    // ---------------------------------------------------------------- 5. 两个栈实现队列

    /**
     * 两个栈实现队列：in 只管入队，out 只管出队。元素从 in 倒进 out 之后顺序正好翻转，out 的栈顶就是最早进入的元素。
     * [原理] 只有 out 空了才倒：out 里还有元素就倒，新倒进来的会压在旧的上面，顺序就乱了。
     * [复杂度] push O(1)；pop 最坏 O(n)（倒栈），但每个元素最多被倒一次，n 次操作总代价 O(n)，均摊 O(1)
     */
    static class StackQueue {
        final ArrayDeque<Integer> in = new ArrayDeque<>();
        final ArrayDeque<Integer> out = new ArrayDeque<>();
        int moves;   // 累计“倒栈”搬移的元素个数

        void push(int v) {
            in.push(v);
        }

        Integer pop() {
            if (out.isEmpty()) {
                while (!in.isEmpty()) {
                    out.push(in.pop());   // in 先弹出的是最后进入的，压进 out 后沉到底：最早进入的反而在栈顶
                    moves++;
                }
            }
            return out.isEmpty() ? null : out.pop();
        }
    }

    /** 执行一次 pop 并打印：返回值、这次倒了几个、两个栈现在的样子（ArrayDeque 的 toString 是栈顶在左）。 */
    static void popTrace(StackQueue q) {
        int before = q.moves;
        Integer v = q.pop();
        System.out.println("pop() = " + v + "   倒了 " + (q.moves - before) + " 个   in = " + q.in + "  out = " + q.out);
        // -> 输出: pop() = 1   倒了 3 个   in = []  out = [2, 3]
        // -> 输出: pop() = 2   倒了 0 个   in = []  out = [3]
        // -> 输出: pop() = 3   倒了 0 个   in = [5, 4]  out = []
        // -> 输出: pop() = 4   倒了 2 个   in = []  out = [5]
        // -> 输出: pop() = 5   倒了 0 个   in = []  out = []
    }

    static void demoStackQueue() {
        StackQueue q = new StackQueue();
        q.push(1);
        q.push(2);
        q.push(3);
        System.out.println("push 1、2、3：in = " + q.in + "  out = " + q.out + "（栈顶在左）");
        // -> 输出: push 1、2、3：in = [3, 2, 1]  out = []（栈顶在左）
        popTrace(q);   // out 是空的：把 in 的 3、2、1 逐个弹出压进 out，1 到了 out 的栈顶
        popTrace(q);   // out 里还有元素：不倒，直接弹
        q.push(4);
        q.push(5);
        System.out.println("push 4、5：in = " + q.in + "  out = " + q.out);
        // -> 输出: push 4、5：in = [5, 4]  out = [3]
        popTrace(q);   // out 里还剩一个 3：直接弹掉，4、5 仍然留在 in 里
        popTrace(q);   // out 空了，才把 in 里的 5、4 倒过去，于是 4 先出
        popTrace(q);
        System.out.println("10 次操作共倒栈 " + q.moves + " 次：每个元素最多被倒一次，n 次操作总搬移不超过 n，均摊 O(1)");
        // -> 输出: 10 次操作共倒栈 5 次：每个元素最多被倒一次，n 次操作总搬移不超过 n，均摊 O(1)
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     * 1. 队列 FIFO：队尾进、队首出。普通数组做出队要整体搬移，单次 O(n)；环形数组把出队变成 O(1)。
     * 2. 环形队列：head / tail 走到数组末尾就回到 0；head == tail 为空，(tail + 1) % capacity == head 为满，
     *    长度为 capacity 的数组最多放 capacity - 1 个元素；size = (tail - head + capacity) % capacity。
     * 3. 队列首选 ArrayDeque：offer / poll / peek 队空返回 null，add / remove / element 队空抛异常；
     *    不允许 null 元素；同一个类用 Deque 声明就能在两端进出，用 push / pop 就是栈。
     * 4. 单调队列：存下标、对应的值单调递减，队首就是滑动窗口的最大值；每个下标进出各至多一次，O(n)。
     * 5. 两个栈实现队列：out 空了才把 in 整个倒过去，每个元素最多被倒一次，均摊 O(1)。
     * 6. 下一课（06_hash_table）：从“按下标 O(1) 访问”走到“按键 O(1) 查找”。
     */
}
