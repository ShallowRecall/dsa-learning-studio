// [练习 05] 队列与双端队列：环形队列、单调队列、队列模拟、两个栈实现队列
// 要求：
//   1. RingQueue(int capacity)：环形队列，底层是长度为 capacity 的数组（capacity >= 1）。
//      采用“牺牲一个槽位”的约定，最多容纳 capacity - 1 个元素（所以 capacity = 1 时一个元素都放不下）。
//      - 只允许用 head 与 tail 两个指针来判空、判满、算长度：不允许新增 size 之类的计数字段
//        （判题会用反射检查 RingQueue 声明的字段，只认 data、head、tail 这三个）。
//      - boolean offer(int v)：入队。队满返回 false，且队列状态不变；否则放入 v 并返回 true。
//      - Integer poll()：出队并返回队首；队空返回 null。
//      - Integer peek()：返回队首但不出队；队空返回 null。
//      - int size()：元素个数，由 head / tail 推算，取值范围 0 到 capacity - 1。
//      - boolean isEmpty()、boolean isFull()。
//   2. int[] maxSlidingWindow(int[] nums, int k)：滑动窗口最大值（LeetCode 239）。
//      nums 非空，1 <= k <= nums.length。返回 n - k + 1 个数，第 i 个是窗口 nums[i .. i + k - 1] 的最大值
//      （按窗口从左到右的顺序）。要求用单调队列（双端队列里存下标），时间 O(n)；
//      对每个窗口重新扫一遍是 O(n·k)，不符合要求。
//   3. int countStudents(int[] students, int[] sandwiches)：LeetCode 1700。
//      students 是队列（下标 0 是队首），0 表示喜欢圆形三明治、1 表示喜欢方形；
//      sandwiches 是栈（下标 0 是栈顶），0 是圆形、1 是方形。两个数组非空、长度相同。
//      每一步：队首学生若喜欢栈顶的三明治，就取走并离队（栈顶弹出）；否则排到队尾。
//      队首连续一整轮都没人能吃时结束（剩下的全都吃不上），返回吃不上饭的学生数。
//   4. StackQueue：只用两个 java.util.ArrayDeque<Integer> 当栈（只用 push / pop / peek / isEmpty），
//      实现先进先出的队列。
//      - void push(int v)：入队。
//      - Integer pop()：出队并返回队首；队空返回 null。
//      - Integer peek()：返回队首但不出队；队空返回 null。
//      要求均摊 O(1)：只有出队栈为空时，才把入队栈的元素倒过去。
// 提示：
//   - 第 1 题：约定 head 指向队首、tail 指向下一个空位。空：head == tail；
//     满：(tail + 1) % capacity == head；长度：(tail - head + capacity) % capacity。
//   - 第 2 题：队列里存下标，对应的值从队首到队尾递减。先弹掉队首已经滑出窗口的下标，
//     再从队尾弹掉所有不大于新元素的值，最后把新下标放进队尾；队首就是窗口最大值。
//   - 第 3 题：用 ArrayDeque 模拟学生队列，用一个下标表示三明治栈的栈顶；
//     记录“连续排到队尾的人数”，它一旦等于队列长度，说明没人能吃栈顶那个，循环结束。
//   - 第 4 题：push 只压入 in；pop / peek 时如果 out 为空，先把 in 的全部元素倒进 out。
//   - 判题测试在 QueueExerciseTest.java（只读，不要修改）：./jw test 05
public class QueueExercise {

    /** 要求 1：环形队列。字段 data / head / tail 与构造器已给出，不要改，也不要再新增其他字段。 */
    public static class RingQueue {
        private final int[] data;
        private int head;   // 指向队首元素
        private int tail;   // 指向下一个可写入的空位

        public RingQueue(int capacity) {
            if (capacity < 1) {
                throw new IllegalArgumentException("capacity 必须 >= 1，实际: " + capacity);
            }
            data = new int[capacity];
        }

        public boolean offer(int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-1: offer");
        }

        public Integer poll() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-1: poll");
        }

        public Integer peek() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-1: peek");
        }

        public int size() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-1: size");
        }

        public boolean isEmpty() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-1: isEmpty");
        }

        public boolean isFull() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-1: isFull");
        }
    }

    /** 要求 2：滑动窗口最大值（单调队列，O(n)） */
    public static int[] maxSlidingWindow(int[] nums, int k) {
        // TODO: 请补全实现
        return new int[0];
    }

    /** 要求 3：吃不上饭的学生数（LeetCode 1700） */
    public static int countStudents(int[] students, int[] sandwiches) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 4：两个栈实现的队列。两个栈已给出，不要改；不要再引入其他容器。 */
    public static class StackQueue {
        private final java.util.ArrayDeque<Integer> in = new java.util.ArrayDeque<>();    // 入队栈
        private final java.util.ArrayDeque<Integer> out = new java.util.ArrayDeque<>();   // 出队栈

        public void push(int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-4: push");
        }

        public Integer pop() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-4: pop");
        }

        public Integer peek() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 05-4: peek");
        }
    }
}
