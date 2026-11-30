// [练习 12] 堆与优先队列：手写最小堆、第 k 大、前 k 个高频元素、连接木棍
// 要求：
//   1. 嵌套类 MinHeap：基于 int[] 的最小堆（不允许使用 java.util.PriorityQueue，判题会检查字段类型）。
//      - void offer(int v)：插入一个元素；底层数组装满时自动翻倍（扩容策略自己定，但要均摊 O(1)）。
//      - int poll()：取出并返回最小值；对空堆调用要抛 java.util.NoSuchElementException。
//      - int peek()：返回最小值但不取出；对空堆调用要抛 java.util.NoSuchElementException。
//      - int size()：元素个数；boolean isEmpty()：是否为空。
//      - 时间复杂度：offer / poll 为 O(log n)，peek / size / isEmpty 为 O(1)。
//      - 重复值必须都保留：插入三个 5 之后 size() 是 3，poll 三次都得到 5。
//   2. kthLargest(nums, k)：返回数组中第 k 大的元素。“第 k 大”指把 nums 降序排列后的第 k 个
//      （下标从 1 数起），重复的值各自单独计数。保证 1 <= k <= nums.length，nums 至少有 1 个元素。
//      要求用“大小为 k 的最小堆”做（O(n log k)），不要整体排序。
//   3. topKFrequent(nums, k)：返回出现频率最高的前 k 个元素，放进长度为 k 的 int[]。
//      顺序约定：按频率降序排列；频率相同的按数值升序。nums 里可能有负数和 0。
//      保证答案唯一：第 k 名与第 k + 1 名的频率不同（所以不需要处理“并列第 k”），且 1 <= k <= 不同值的个数。
//   4. connectSticks(sticks)：把若干根木棍连成一根。每次任选两根连接，费用是两根长度之和，
//      新木棍的长度也是它们的和。返回把全部木棍连成一根的最小总费用；不足两根（空数组或只有一根）时返回 0。
//      保证 sticks 不超过 10000 根、每根长度是 1 到 10000 的整数，最终结果在 int 范围内；
//      但请养成用 long 累加的习惯，最后再转成 int。
// 提示：
//   - 第 1 题：新元素放到数组末尾后向上交换（上浮）；取出堆顶后把末尾元素挪到下标 0 再向下交换（下沉）。
//     下标 i 的父节点是 (i - 1) / 2，孩子是 2i + 1、2i + 2。
//   - 第 2 题：堆里始终只放“到目前为止最大的 k 个”，堆顶就是第 k 大；新元素比堆顶大才替换进去。
//   - 第 3 题：先用 HashMap 计数，再把 {数值, 频率} 放进堆。先用本课的 MinHeap 求第 2 题，
//     第 3、4 题可以直接用 java.util.PriorityQueue 并配上合适的 Comparator。
//   - 第 4 题：每次都连接当前最短的两根（贪心，哈夫曼树的思想），用最小堆取最小的两个。
//   - 判题测试在 HeapExerciseTest.java（只读，不要修改）：./jw test 12
public class HeapExercise {

    /** 要求 1：基于 int[] 的最小堆。字段自己声明，只要下面五个方法的行为正确。 */
    public static class MinHeap {

        /** 插入一个元素；容量不足时翻倍。 */
        public void offer(int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 12-1: offer");
        }

        /** 取出并返回最小值；空堆抛 java.util.NoSuchElementException。 */
        public int poll() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 12-1: poll");
        }

        /** 返回最小值但不取出；空堆抛 java.util.NoSuchElementException。 */
        public int peek() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 12-1: peek");
        }

        /** 元素个数。 */
        public int size() {
            // TODO: 请补全实现
            return 0;
        }

        /** 是否为空。 */
        public boolean isEmpty() {
            // TODO: 请补全实现
            return true;
        }
    }

    /** 要求 2：用大小为 k 的最小堆求第 k 大的元素 */
    public static int kthLargest(int[] nums, int k) {
        // TODO: 请补全实现
        return -1;
    }

    /** 要求 3：出现频率前 k 高的元素（频率降序，频率相同按数值升序） */
    public static int[] topKFrequent(int[] nums, int k) {
        // TODO: 请补全实现
        return new int[0];
    }

    /** 要求 4：把全部木棍连成一根的最小总费用（每次连接的费用是两根长度之和；不足两根返回 0） */
    public static int connectSticks(int[] sticks) {
        // TODO: 请补全实现
        return 0;
    }
}
