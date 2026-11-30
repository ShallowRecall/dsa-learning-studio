// [练习 06] 哈希表：手写 IntHashSet、两数之和、字母异位词分组、最长连续序列
// 要求：
//   1. IntHashSet：用“链地址法”实现的整数集合。不允许使用 java.util 里现成的哈希结构
//      （HashMap、HashSet、LinkedHashMap 等），只能用桶数组和自定义的链表节点 Node。
//      - 桶数组初始容量 16；哈希下标固定用 (v ^ (v >>> 16)) & (capacity - 1)（bucketIndex 已给出）；
//        元素个数超过 capacity × 0.75 时容量翻倍并 rehash，所以 capacity 始终是 2 的幂。
//      - boolean add(int v)：v 不在集合里才加入并返回 true；已存在返回 false，集合不变。
//      - boolean remove(int v)：v 存在才删除并返回 true；不存在返回 false。删除不会缩小容量。
//      - boolean contains(int v)：判断 v 是否在集合里。
//      - int size()：元素个数。int capacity()：当前桶数组长度（初始 16）。
//   2. int[] twoSum(int[] nums, int target)：nums 中恰好有一对元素之和等于 target，
//      返回这两个元素的下标 [i, j]，要求 i < j（升序）。同一位置的元素不能用两次，
//      但值相等的两个元素可以配成一对（[3, 3] 的 target = 6，答案是 [0, 1]）。
//      要求用一遍哈希表，时间 O(n)。
//   3. java.util.List<java.util.List<String>> groupAnagrams(String[] strs)：把字母异位词分到同一组。
//      顺序约定：组与组之间，按每组第一个词在 strs 中出现的先后排列；组内按原顺序。
//      strs 为空数组时返回空列表（不是 null）。时间要求 O(n · k log k) 以内（n 是词数，k 是最长词长）。
//   4. int longestConsecutive(int[] nums)：最长的“数值连续”序列的长度。
//      例如 [100, 4, 200, 1, 3, 2] 的最长连续序列是 1、2、3、4，返回 4。数组为空返回 0；重复的数只算一个。
//      要求 O(n)：先把所有数放进哈希集合，只从“前驱不在集合里”的数开始向右数
//      （先排序再数是 O(n log n)，不符合要求）。
// 提示：
//   - 第 1 题：add / contains / remove 都先算桶号，再沿链表找 v；remove 要记住前驱节点。
//     扩容：新建两倍长的桶数组，把旧桶里的节点逐个头插进新桶（只改 next 指针，不新建节点）。
//   - 第 2 题：遍历到 i 时，先查 target - nums[i] 是否在“值 → 下标”的哈希表里，查不到再把 nums[i] 存进去。
//   - 第 3 题：把词转成 char[] 排序，排序结果作为键，值是这个词的分组；用 LinkedHashMap 保证组的顺序。
//   - 第 4 题：只有 num - 1 不在集合里时，num 才是一段连续序列的起点，这时才向右数 num + 1、num + 2 …
//     注意 Integer.MAX_VALUE + 1 会溢出成负数，边界处要先判断再 +1。
//   - 判题测试在 HashTableExerciseTest.java（只读，不要修改）：./jw test 06
public class HashTableExercise {

    /** 要求 1：链地址法实现的整数集合。字段、常量与 bucketIndex 已给出，不要改。 */
    public static class IntHashSet {
        private static final double LOAD_FACTOR = 0.75;
        private Node[] buckets = new Node[16];   // 容量始终是 2 的幂
        private int size;

        /** 链表节点：同一个桶里的元素串成一条链表。已给出，不要改。 */
        public static class Node {
            final int value;
            Node next;

            Node(int value, Node next) {
                this.value = value;
                this.next = next;
            }
        }

        /** 哈希下标：高位异或到低位，再与 capacity - 1 做位与。已给出，不要改。 */
        private int bucketIndex(int v) {
            return (v ^ (v >>> 16)) & (buckets.length - 1);
        }

        public boolean add(int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 06-1: add");
        }

        public boolean remove(int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 06-1: remove");
        }

        public boolean contains(int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 06-1: contains");
        }

        public int size() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 06-1: size");
        }

        public int capacity() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 06-1: capacity");
        }
    }

    /** 要求 2：两数之和，返回升序的两个下标 */
    public static int[] twoSum(int[] nums, int target) {
        // TODO: 请补全实现
        return new int[0];
    }

    /** 要求 3：字母异位词分组 */
    public static java.util.List<java.util.List<String>> groupAnagrams(String[] strs) {
        // TODO: 请补全实现
        return new java.util.ArrayList<>();
    }

    /** 要求 4：最长的数值连续序列的长度（O(n)） */
    public static int longestConsecutive(int[] nums) {
        // TODO: 请补全实现
        return 0;
    }
}
