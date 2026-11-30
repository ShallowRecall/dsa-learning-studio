// [练习 18] 综合实战：LRU 缓存、Top-K 热词与前缀联想
// 要求：
//   1. public static class LRUCache：容量固定的“最近最少使用”（LRU）缓存。
//      - LRUCache(int capacity)：capacity >= 1。
//      - int get(int key)：不存在返回 -1；存在则返回 value，并把 key 标记为最近使用。
//      - void put(int key, int value)：key 已存在则更新 value 并标记为最近使用；不存在则插入；
//        插入后超出容量时，淘汰最久未使用（最久没有被 get 或 put 过）的 key。
//      - get 与 put 都必须是 O(1)。不允许使用 java.util.LinkedHashMap（它的内部正是这题要你手写的东西）。
//   2. public static java.util.List<String> topK(String[] words, int k)：LeetCode 692「前 K 个高频单词」。
//      返回出现次数前 k 高的单词：按次数降序；次数相同按字典序（String.compareTo）升序。
//      保证 1 <= k <= 不同单词的个数。建议：哈希表计数 + 大小为 k 的最小堆。
//   3. public static java.util.List<String> autocomplete(String[] history, String prefix, int limit)：
//      在 history（历史搜索记录，含重复）里找出以 prefix 开头的单词，按“出现次数降序、次数相同字典序升序”
//      返回前 limit 个（不足 limit 个就全部返回）。prefix 为空串时所有单词都算；保证 limit >= 1。
// 提示：
//   - LRUCache 用 HashMap<Integer, Node> 定位节点，再用带哨兵的双向链表维护使用顺序；节点里要存 key。
//   - 判题测试在 HotSystemExerciseTest.java（只读，不要修改）：./jw test 18
public class HotSystemExercise {

    /** 要求 1：O(1) 的 LRU 缓存 */
    public static class LRUCache {
        public LRUCache(int capacity) {
            // TODO: 请补全实现
        }

        public int get(int key) {
            // TODO: 请补全实现
            return -1;
        }

        public void put(int key, int value) {
            // TODO: 请补全实现
        }
    }

    /** 要求 2：前 k 个高频单词 */
    public static java.util.List<String> topK(String[] words, int k) {
        // TODO: 请补全实现
        return java.util.List.of();
    }

    /** 要求 3：按前缀联想，按热度排序 */
    public static java.util.List<String> autocomplete(String[] history, String prefix, int limit) {
        // TODO: 请补全实现
        return java.util.List.of();
    }
}
