// ============================================================================
// 第 18 课：综合实战收官 —— 热点榜系统
// ============================================================================
// 学习目标：
//   1. 手写 LRU 缓存：哈希表 + 双向链表，get / put 都是 O(1)
//   2. 用哈希表计数 + 大小为 k 的最小堆求 Top-K 热词：O(n log k)
//   3. 用字典树按前缀联想，并按热度排序
//   4. 把三个结构拼成一个完整的“热搜系统”，并能对每个操作说清复杂度
//
// 运行方式：
//   ./jw run 18            （等价于 java -ea lessons/18_capstone_hot_system/HotSystemDemo.java）
//   ./jw selftest 18       运行课程自带的测试
// ============================================================================

public class HotSystemDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. 需求拆解：每个功能背后是哪个数据结构 ===");
        // -> 输出: === 1. 需求拆解：每个功能背后是哪个数据结构 ===
        demoRequirements();

        System.out.println("\n=== 2. LRU 缓存：哈希表 + 双向链表 ===");
        // -> 输出: === 2. LRU 缓存：哈希表 + 双向链表 ===
        demoLru();

        System.out.println("\n=== 3. 热词计数与 Top-K ===");
        // -> 输出: === 3. 热词计数与 Top-K ===
        demoTopK();

        System.out.println("\n=== 4. 前缀联想：字典树 + 热度 ===");
        // -> 输出: === 4. 前缀联想：字典树 + 热度 ===
        demoSuggest();

        System.out.println("\n=== 5. 拼在一起：热搜系统的一次会话 ===");
        // -> 输出: === 5. 拼在一起：热搜系统的一次会话 ===
        demoSystem();

        System.out.println("\n=== 6. 每个操作的复杂度 ===");
        // -> 输出: === 6. 每个操作的复杂度 ===
        demoComplexity();
    }

    // ---------------------------------------------------------------- 1. 需求

    static void demoRequirements() {
        String[][] rows = {
                {"热搜榜 Top 10", "每来一个搜索词计数，随时取前 10", "哈希表计数 + 大小为 10 的最小堆"},
                {"输入框联想", "输入前缀，给出最热的几个补全", "字典树（按前缀找到子树）+ 热度排序"},
                {"查询结果缓存", "同样的查询短时间内直接返回", "哈希表 + 双向链表（LRU）"}
        };
        for (String[] row : rows) {
            System.out.println(pad(row[0], 16) + pad(row[1], 36) + row[2]);
            // -> 输出: 热搜榜 Top 10   每来一个搜索词计数，随时取前 10     哈希表计数 + 大小为 10 的最小堆
            // -> 输出: 输入框联想      输入前缀，给出最热的几个补全        字典树（按前缀找到子树）+ 热度排序
            // -> 输出: 查询结果缓存    同样的查询短时间内直接返回          哈希表 + 双向链表（LRU）
        }
        // [最佳实践] 设计题的思路：先把“要支持哪些操作、每种操作多频繁”列出来，
        //            再为每个操作挑最合适的数据结构，最后检查它们之间的数据是否一致。
    }

    // ---------------------------------------------------------------- 2. LRU

    static void demoLru() {
        LruCache<Integer, String> cache = new LruCache<>(3);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(3, "c");
        System.out.println("放入 1、2、3 之后，从最久未使用到最近使用：" + cache.keys());
        // -> 输出: 放入 1、2、3 之后，从最久未使用到最近使用：[1, 2, 3]

        System.out.println("get(1) → " + cache.get(1) + "，1 变成最近使用：          " + cache.keys());
        // -> 输出: get(1) → a，1 变成最近使用：          [2, 3, 1]
        // [原理] 容量已满再放入新键，要淘汰“最久未使用”的那个——也就是链表 head 的下一个节点。
        //        节点里存着 key，才能反查哈希表把那一项也删掉。
        cache.put(4, "d");
        System.out.println("put(4, \"d\")：容量已满，淘汰最久的 2 →      " + cache.keys() + "  淘汰次数 " + cache.evictions());
        // -> 输出: put(4, "d")：容量已满，淘汰最久的 2 →      [3, 1, 4]  淘汰次数 1
        System.out.println("get(2) → " + cache.get(2) + "（已被淘汰）");
        // -> 输出: get(2) → null（已被淘汰）
        cache.put(3, "C");
        System.out.println("put(3, \"C\")：键已存在，更新并移到最近：" + cache.keys() + "  get(3) = " + cache.get(3));
        // -> 输出: put(3, "C")：键已存在，更新并移到最近：[1, 4, 3]  get(3) = C
        // [对比] Java 自带的做法：LinkedHashMap 开启“访问顺序”，再覆盖 removeEldestEntry。
        //        它的内部同样是哈希表 + 双向链表，但面试通常要求你能手写。
        java.util.LinkedHashMap<Integer, String> builtin = new java.util.LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(java.util.Map.Entry<Integer, String> eldest) {
                return size() > 3;
            }
        };
        builtin.put(1, "a");
        builtin.put(2, "b");
        builtin.put(3, "c");
        builtin.get(1);
        builtin.put(4, "d");
        builtin.put(3, "C");
        System.out.println("LinkedHashMap 做同样的操作：" + builtin.keySet() + "  ← 顺序与手写版一致");
        // -> 输出: LinkedHashMap 做同样的操作：[1, 4, 3]  ← 顺序与手写版一致
    }

    /**
     * LRU（Least Recently Used，最近最少使用）缓存。
     *
     * <p>[原理] 哈希表负责 O(1) 定位节点；双向链表负责维护“使用顺序”：
     *            靠近 head 的是最久未使用，靠近 tail 的是最近使用。双向是为了摘除一个节点时
     *            不需要从前遍历找它的前驱。两头各放一个哨兵节点，就不用判断空指针。
     * [复杂度] get / put 都是 O(1)；空间 O(capacity)。
     */
    static final class LruCache<K, V> {
        /** 双向链表节点。存 key 是为了淘汰时能反查哈希表。 */
        private static final class Node<K, V> {
            final K key;
            V value;
            Node<K, V> prev;
            Node<K, V> next;

            Node(K key, V value) {
                this.key = key;
                this.value = value;
            }
        }

        private final int capacity;
        private final java.util.Map<K, Node<K, V>> index = new java.util.HashMap<>();
        private final Node<K, V> head = new Node<>(null, null); // 哨兵：head.next 是最久未使用
        private final Node<K, V> tail = new Node<>(null, null); // 哨兵：tail.prev 是最近使用
        private long evictions;

        LruCache(int capacity) {
            if (capacity <= 0) {
                throw new IllegalArgumentException("capacity 必须大于 0，实际: " + capacity);
            }
            this.capacity = capacity;
            head.next = tail;
            tail.prev = head;
        }

        V get(K key) {
            Node<K, V> node = index.get(key);
            if (node == null) {
                return null;
            }
            moveToMostRecent(node); // 访问过就算“最近使用”
            return node.value;
        }

        void put(K key, V value) {
            Node<K, V> node = index.get(key);
            if (node != null) {
                node.value = value;
                moveToMostRecent(node);
                return;
            }
            node = new Node<>(key, value);
            index.put(key, node);
            linkBeforeTail(node);
            if (index.size() > capacity) {
                Node<K, V> oldest = head.next;
                unlink(oldest);
                index.remove(oldest.key);
                evictions++;
            }
        }

        boolean containsKey(K key) {
            return index.containsKey(key); // 只判断存在、不改变使用顺序
        }

        /** 从最久未使用到最近使用的键。 */
        java.util.List<K> keys() {
            java.util.List<K> out = new java.util.ArrayList<>();
            for (Node<K, V> n = head.next; n != tail; n = n.next) {
                out.add(n.key);
            }
            return out;
        }

        long evictions() {
            return evictions;
        }

        private void unlink(Node<K, V> n) {
            n.prev.next = n.next;
            n.next.prev = n.prev;
        }

        private void linkBeforeTail(Node<K, V> n) {
            n.prev = tail.prev;
            n.next = tail;
            tail.prev.next = n;
            tail.prev = n;
        }

        private void moveToMostRecent(Node<K, V> n) {
            unlink(n);
            linkBeforeTail(n);
        }
    }

    // ---------------------------------------------------------------- 3. Top-K

    record HotWord(String word, long count) {
        @Override
        public String toString() {
            return word + "(" + count + ")";
        }
    }

    static void demoTopK() {
        HotBoard board = new HotBoard();
        for (String word : new String[]{"java", "go", "java", "python", "java", "go", "javascript", "rust"}) {
            board.record(word);
        }
        System.out.println("记录 8 次搜索后的热度：" + board.countsByWord());
        // -> 输出: 记录 8 次搜索后的热度：{go=2, java=3, javascript=1, python=1, rust=1}
        // [原理] 求前 k 名不需要把 n 个词全部排序（O(n log n)）：只维护一个大小为 k 的最小堆。
        //        堆顶是“榜上最不该留的那个”，新来的词只有比它强才有资格进堆。每个词最多 log k 次调整。
        System.out.println("top(3) = " + board.top(3));
        // -> 输出: top(3) = [java(3), go(2), javascript(1)]
        System.out.println("top(5) = " + board.top(5) + "  ← 同为 1 次的按字典序：javascript、python、rust");
        // -> 输出: top(5) = [java(3), go(2), javascript(1), python(1), rust(1)]  ← 同为 1 次的按字典序：javascript、python、rust
        board.record("rust");
        board.record("rust");
        System.out.println("rust 又被搜了 2 次后 top(3) = " + board.top(3));
        // -> 输出: rust 又被搜了 2 次后 top(3) = [java(3), rust(3), go(2)]
    }

    /** 热词榜：哈希表计数，Top-K 用大小为 k 的最小堆。 */
    static final class HotBoard {
        private final java.util.Map<String, Long> counts = new java.util.HashMap<>();

        /** [复杂度] O(1)。 */
        void record(String word) {
            counts.merge(word, 1L, Long::sum); // 没有就放 1，有就在旧值上加 1
        }

        long countOf(String word) {
            return counts.getOrDefault(word, 0L);
        }

        /** 榜单规则：次数降序；次数相同按字典序升序。 */
        static java.util.Comparator<HotWord> RANKING = (a, b) -> {
            if (a.count() != b.count()) {
                return Long.compare(b.count(), a.count());
            }
            return a.word().compareTo(b.word());
        };

        /** [复杂度] O(n log k)，n 是不同单词的个数；堆里始终只有 k 个元素。 */
        java.util.List<HotWord> top(int k) {
            // “堆顶是最不该上榜的” = 榜单规则的逆序：次数最少的、同次数时字典序最大的
            java.util.PriorityQueue<HotWord> heap = new java.util.PriorityQueue<>(java.util.Comparator.comparing(HotWord::count)
                    .thenComparing(HotWord::word, java.util.Comparator.reverseOrder()));
            for (var entry : counts.entrySet()) {
                heap.offer(new HotWord(entry.getKey(), entry.getValue()));
                if (heap.size() > k) {
                    heap.poll(); // 挤掉最不该上榜的
                }
            }
            java.util.List<HotWord> out = new java.util.ArrayList<>(heap);
            out.sort(RANKING);
            return out;
        }

        /** 按字典序列出全部计数，便于打印。 */
        java.util.Map<String, Long> countsByWord() {
            return new java.util.TreeMap<>(counts);
        }
    }

    // ---------------------------------------------------------------- 4. 联想

    static void demoSuggest() {
        HotBoard board = new HotBoard();
        Trie trie = new Trie();
        for (String word : new String[]{"java", "go", "java", "python", "java", "go", "javascript", "rust"}) {
            board.record(word); // 计数
            trie.insert(word); // 新词进字典树
        }
        System.out.println("在字典树里查找前缀 ja：" + trie.suggest("ja", board.countsByWord(), 3));
        // -> 输出: 在字典树里查找前缀 ja：[java(3), javascript(1)]
        System.out.println("前缀 j：" + trie.suggest("j", board.countsByWord(), 3) + "   前缀 p：" + trie.suggest("p", board.countsByWord(), 3));
        // -> 输出: 前缀 j：[java(3), javascript(1)]   前缀 p：[python(1)]
        System.out.println("前缀 z（没有任何单词以它开头）：" + trie.suggest("z", board.countsByWord(), 3) + "   是否有单词 java：" + trie.contains("java") + "，jav：" + trie.contains("jav"));
        // -> 输出: 前缀 z（没有任何单词以它开头）：[]   是否有单词 java：true，jav：false
        // [注意] 联想只沿前缀走 L 步就到达“子树的根”，代价与词库大小无关；
        //        但要把子树里的词全部列出来再按热度排序，所以子树很大时需要在节点里额外维护“热门词”。
    }

    /** 字典树：每个节点是一个字符，从根到节点的路径就是前缀。 */
    static final class Trie {
        private static final class Node {
            final java.util.Map<Character, Node> children = new java.util.HashMap<>();
            boolean isWord;
        }

        private final Node root = new Node();

        /** [复杂度] O(L)，L 是单词长度。 */
        void insert(String word) {
            Node cur = root;
            for (char c : word.toCharArray()) {
                cur = cur.children.computeIfAbsent(c, ch -> new Node());
            }
            cur.isWord = true;
        }

        boolean contains(String word) {
            Node node = walk(word);
            return node != null && node.isWord;
        }

        /**
         * 找出以 prefix 开头的单词，按（次数降序、同次数字典序升序）取前 limit 个。
         * [复杂度] 找到前缀 O(L)；收集子树 O(子树大小 × 单词长度)；排序 O(m log m)。
         */
        java.util.List<HotWord> suggest(String prefix, java.util.Map<String, Long> counts, int limit) {
            Node start = walk(prefix);
            java.util.List<HotWord> found = new java.util.ArrayList<>();
            if (start != null) {
                collect(start, new StringBuilder(prefix), counts, found);
            }
            found.sort(HotBoard.RANKING);
            return found.size() > limit ? new java.util.ArrayList<>(found.subList(0, limit)) : found;
        }

        private Node walk(String s) {
            Node cur = root;
            for (char c : s.toCharArray()) {
                cur = cur.children.get(c);
                if (cur == null) {
                    return null;
                }
            }
            return cur;
        }

        /** 深度优先遍历以 node 为根的子树，把完整单词收集出来。 */
        private void collect(Node node, StringBuilder path, java.util.Map<String, Long> counts, java.util.List<HotWord> out) {
            if (node.isWord) {
                String word = path.toString();
                out.add(new HotWord(word, counts.getOrDefault(word, 0L)));
            }
            for (var entry : node.children.entrySet()) {
                path.append(entry.getKey());
                collect(entry.getValue(), path, counts, out);
                path.deleteCharAt(path.length() - 1); // 回溯：撤销刚才追加的字符
            }
        }
    }

    // ---------------------------------------------------------------- 5. 拼装

    /** 热搜系统：记录搜索 → 更新热度 → 建字典树 → 联想结果走 LRU 缓存。 */
    static final class HotSystem {
        private final HotBoard board = new HotBoard();
        private final Trie trie = new Trie();
        private final LruCache<String, java.util.List<HotWord>> suggestCache = new LruCache<>(2);
        private long cacheHits;
        private long cacheMisses;

        /** [复杂度] 计数 O(1)；首次出现的词要进字典树 O(L)。 */
        void search(String word) {
            if (board.countOf(word) == 0) {
                trie.insert(word);
            }
            board.record(word);
        }

        /** [复杂度] 命中缓存 O(1)；未命中要先走一遍字典树。 */
        java.util.List<HotWord> suggest(String prefix, int limit) {
            java.util.List<HotWord> cached = suggestCache.get(prefix);
            if (cached != null) {
                cacheHits++;
                return cached;
            }
            cacheMisses++;
            java.util.List<HotWord> result = trie.suggest(prefix, board.countsByWord(), limit);
            suggestCache.put(prefix, result);
            return result;
        }

        java.util.List<HotWord> top(int k) {
            return board.top(k);
        }

        long cacheHits() {
            return cacheHits;
        }

        long cacheMisses() {
            return cacheMisses;
        }
    }

    static void demoSystem() {
        HotSystem system = new HotSystem();
        for (String word : new String[]{"java", "go", "java", "python", "java", "go", "javascript", "rust"}) {
            system.search(word);
        }
        System.out.println("热搜 Top 3：" + system.top(3));
        // -> 输出: 热搜 Top 3：[java(3), go(2), javascript(1)]
        System.out.println("输入 ja，联想：" + system.suggest("ja", 3) + "  （缓存未命中 " + system.cacheMisses() + " 次）");
        // -> 输出: 输入 ja，联想：[java(3), javascript(1)]  （缓存未命中 1 次）
        System.out.println("再输入 ja，联想：" + system.suggest("ja", 3) + "  （缓存命中 " + system.cacheHits() + " 次）");
        // -> 输出: 再输入 ja，联想：[java(3), javascript(1)]  （缓存命中 1 次）
        system.suggest("p", 3);
        system.suggest("g", 3);
        // [注意] 缓存容量是 2：查了 p、g 之后，最早缓存的 ja 已被淘汰。
        //        [避坑] 热度变化后缓存里的旧结果不会自动更新——真实系统要给缓存加过期时间，或在热度更新时让相关缓存失效。
        system.suggest("ja", 3);
        System.out.println("依次查 ja、p、g、ja：命中 " + system.cacheHits() + " 次，未命中 " + system.cacheMisses() + " 次  ← 最后一次 ja 被淘汰过，只能重新计算");
        // -> 输出: 依次查 ja、p、g、ja：命中 1 次，未命中 4 次  ← 最后一次 ja 被淘汰过，只能重新计算
    }

    // ---------------------------------------------------------------- 6. 复杂度

    static void demoComplexity() {
        System.out.println(pad("操作", 20) + pad("数据结构", 30) + "复杂度");
        // -> 输出: 操作                数据结构                      复杂度
        String[][] rows = {
                {"LRU get / put", "哈希表 + 双向链表", "O(1)"},
                {"计数 record", "哈希表", "O(1)"},
                {"Top-K", "哈希表 + 大小为 k 的最小堆", "O(n log k)"},
                {"前缀定位", "字典树", "O(前缀长度)"},
                {"前缀联想（排序）", "字典树子树 + 排序", "O(m log m)"},
                {"联想结果查询", "LRU 缓存", "O(1)"}
        };
        for (String[] row : rows) {
            System.out.println(pad(row[0], 20) + pad(row[1], 30) + row[2]);
            // -> 输出: LRU get / put       哈希表 + 双向链表             O(1)
            // -> 输出: 计数 record         哈希表                        O(1)
            // -> 输出: Top-K               哈希表 + 大小为 k 的最小堆    O(n log k)
            // -> 输出: 前缀定位            字典树                        O(前缀长度)
            // -> 输出: 前缀联想（排序）    字典树子树 + 排序             O(m log m)
            // -> 输出: 联想结果查询        LRU 缓存                      O(1)
        }
        System.out.println("设计题的方法：先列出操作与频率，再逐个选结构，最后检查“数据变了，缓存怎么办”");
        // -> 输出: 设计题的方法：先列出操作与频率，再逐个选结构，最后检查“数据变了，缓存怎么办”
    }

    /** 按终端显示宽度补空格到 width 列（码点 >= U+2E80 的中日韩全角字符占 2 列）。 */
    static String pad(String text, int width) {
        int used = 0;
        for (int i = 0; i < text.length(); i++) {
            used += text.charAt(i) >= 0x2E80 ? 2 : 1;
        }
        return text + " ".repeat(Math.max(0, width - used));
    }
}

/*
================================================================================
本课速记卡片（Cheat Sheet）：
  1. LRU = 哈希表（O(1) 定位）+ 双向链表（维护使用顺序）；节点里要存 key，淘汰时才能删掉哈希表那一项。
  2. 双向 + 哨兵节点：摘除节点不用找前驱，也不用判断空指针。
  3. Top-K 用大小为 k 的最小堆：O(n log k)，比全排序的 O(n log n) 省；堆顶是“最不该上榜的”。
  4. 前缀联想用字典树：定位前缀只与前缀长度有关；排序按“次数降序、同次数字典序升序”。
  5. 组合结构时别忘了一致性：缓存会过期、热度会变化、新词要进字典树。
  6. 课程到这里结束：回到 README 的“阶段复习与验收”，对照清单把每个结构手写一遍。
================================================================================
*/
