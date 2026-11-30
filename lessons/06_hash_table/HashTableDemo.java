// ============================================================================
// 第 06 课：哈希表 —— 冲突处理与扩容
// ============================================================================
// 学习目标：
//   1. 说清哈希表为什么能“按键 O(1) 查找”，以及 hashCode、扰动函数、位与取模各自起什么作用
//   2. 手写链地址法哈希表，讲清负载因子 0.75、扩容翻倍与 rehash 的时机
//   3. 知道开放寻址（线性探测）的思路，并能比较它与链地址法
//   4. 讲清 hashCode 与 equals 的契约，避开“只重写 equals”“可变对象作键”两个坑
//   5. 按需求选对 HashMap / LinkedHashMap / TreeMap / HashSet，会做两数之和与字母异位词分组
//
// 运行方式：
//   ./jw run 06          （等价于 java -ea lessons/06_hash_table/HashTableDemo.java）
//   ./jw bench 06        基准计时：HashSet、TreeSet 与线性扫描数组的查找耗时
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class HashTableDemo {

    public static void main(String[] args) {
        // bench 是独立入口：计时结果与机器有关，不参与输出比对（见文件末尾的 bench()）
        if (args.length > 0 && args[0].equals("bench")) {
            bench();
            return;
        }

        System.out.println("\n=== 1. 为什么需要哈希表：从直接寻址到按键查找 ===");
        // -> 输出: === 1. 为什么需要哈希表：从直接寻址到按键查找 ===
        demoWhyHash();

        System.out.println("\n=== 2. 冲突处理：链地址法（手写 IntHashMap）与开放寻址 ===");
        // -> 输出: === 2. 冲突处理：链地址法（手写 IntHashMap）与开放寻址 ===
        demoChaining();
        demoOpenAddressing();

        System.out.println("\n=== 3. hashCode 与 equals 的契约：键的坑 ===");
        // -> 输出: === 3. hashCode 与 equals 的契约：键的坑 ===
        demoContract();

        System.out.println("\n=== 4. HashMap、LinkedHashMap、TreeMap、HashSet 怎么选 ===");
        // -> 输出: === 4. HashMap、LinkedHashMap、TreeMap、HashSet 怎么选 ===
        demoVariants();

        System.out.println("\n=== 5. 经典题：两数之和、字母异位词分组；位图 BitSet ===");
        // -> 输出: === 5. 经典题：两数之和、字母异位词分组；位图 BitSet ===
        demoProblems();
    }

    // ---------------------------------------------------------------- 1. 为什么需要哈希表

    /** HashMap.hash 的核心：把高 16 位异或到低 16 位，让高位也参与决定桶号。 */
    static int spread(int h) {
        return h ^ (h >>> 16);
    }

    static void demoWhyHash() {
        int[] scoreById = new int[100];
        scoreById[7] = 95;
        System.out.println("直接寻址：学号就是数组下标，scoreById[7] 一次数组访问就取到 " + scoreById[7] + "，O(1)；键不是下标时只能线性查找，平均比较 n/2 次，O(n)");
        // -> 输出: 直接寻址：学号就是数组下标，scoreById[7] 一次数组访问就取到 95，O(1)；键不是下标时只能线性查找，平均比较 n/2 次，O(n)
        // 哈希表：用 hash(key) 把任意键换算成下标，查找重新变成“一次数组访问”。Java 的哈希函数就是 key.hashCode()。
        // String.hashCode 的公式：s[0]*31^(n-1) + s[1]*31^(n-2) + … + s[n-1]，等价于每读一个字符就“×31 再加”
        System.out.printf("%-6s %-11s %s%n", "s", "hashCode()", "按公式累加");
        // -> 输出: s      hashCode()  按公式累加
        for (String s : new String[]{"a", "ab", "abc"}) {
            long manual = 0;
            for (char c : s.toCharArray()) {
                manual = manual * 31 + c;
            }
            System.out.printf("%-6s %-11d %d%n", "\"" + s + "\"", s.hashCode(), manual);
            // -> 输出: "a"    97          97
            // -> 输出: "ab"   3105        3105
            // -> 输出: "abc"  96354       96354
        }
        System.out.println("不同的键可能有相同的哈希值：\"Aa\".hashCode() = " + "Aa".hashCode() + "，\"BB\".hashCode() = " + "BB".hashCode() + "。这就是冲突，哈希表必须处理它");
        // -> 输出: 不同的键可能有相同的哈希值："Aa".hashCode() = 2112，"BB".hashCode() = 2112。这就是冲突，哈希表必须处理它
        // 哈希值是整个 32 位，而表很小时只用得上低位：HashMap 先做一次扰动，把高位混进低位
        System.out.println("HashMap 的桶号 = (h ^ (h >>> 16)) & (capacity - 1)，其中 h = key.hashCode()；Integer 的 hashCode 就是它的数值");
        // -> 输出: HashMap 的桶号 = (h ^ (h >>> 16)) & (capacity - 1)，其中 h = key.hashCode()；Integer 的 hashCode 就是它的数值
        System.out.printf("%-8s %-9s %-11s %s%n", "key", "h >>> 16", "h ^ h>>>16", "再 & 15 得到桶号");
        // -> 输出: key      h >>> 16  h ^ h>>>16  再 & 15 得到桶号
        for (int key : new int[]{0, 16, 65536, 131072}) {
            System.out.printf("%-8d %-9d %-11d %d%n", key, key >>> 16, spread(key), spread(key) & 15);
            // -> 输出: 0        0         0           0
            // -> 输出: 16       0         16          0
            // -> 输出: 65536    1         65537       1
            // -> 输出: 131072   2         131074      2
        }
        System.out.println("65536、131072 的低位全是 0：不扰动会和 0、16 挤在 0 号桶，扰动后分开到 1、2 号桶");
        // -> 输出: 65536、131072 的低位全是 0：不扰动会和 0、16 挤在 0 号桶，扰动后分开到 1、2 号桶
        System.out.println("capacity 是 2 的幂，所以 h % capacity 与 h & (capacity - 1) 等价：100 % 16 = " + (100 % 16) + "，100 & 15 = " + (100 & 15)
                + "；而且 -1 % 16 = " + (-1 % 16) + " 是负数，-1 & 15 = " + (-1 & 15) + " 才是合法下标");
        // -> 输出: capacity 是 2 的幂，所以 h % capacity 与 h & (capacity - 1) 等价：100 % 16 = 4，100 & 15 = 4；而且 -1 % 16 = -1 是负数，-1 & 15 = 15 才是合法下标
    }

    // ---------------------------------------------------------------- 2. 冲突处理

    /** 链表节点：落在同一个桶里的键值对串成一条链表。 */
    static class Node {
        final int key;
        int value;
        Node next;

        Node(int key, int value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    /**
     * 手写哈希表（链地址法）：桶数组 + 链表，这就是 java.util.HashMap 的骨架。
     * [原理] 桶号 = 扰动后的哈希值 & (capacity - 1)。元素个数超过 capacity × 0.75（负载因子）时桶数组翻倍，
     *        所有键按新容量重新算桶号（rehash）。表越满冲突越多，所以用负载因子控制“满”的程度。
     * [复杂度] put / get / remove 平均 O(1)；扩容那一次 O(n)；所有键撞进一个桶时退化成链表，O(n)
     */
    static class IntHashMap {
        private static final double LOAD_FACTOR = 0.75;
        private Node[] buckets = new Node[16];   // 容量始终是 2 的幂
        private int size;
        private long probes;                     // 累计“沿链表比较 key”的次数

        int capacity() {
            return buckets.length;
        }

        int size() {
            return size;
        }

        int bucketIndex(int key) {
            return (key ^ (key >>> 16)) & (buckets.length - 1);   // 扰动 + 位与取模
        }

        /** 存入键值对，返回旧值（原先没有这个键则返回 null）。 */
        Integer put(int key, int value) {
            int index = bucketIndex(key);
            for (Node n = buckets[index]; n != null; n = n.next) {
                if (n.key == key) {
                    int old = n.value;
                    n.value = value;
                    return old;
                }
            }
            buckets[index] = new Node(key, value, buckets[index]);   // 头插：新节点接到链表头部，O(1)
            size++;
            if (size > capacity() * LOAD_FACTOR) {
                resize();
            }
            return null;
        }

        /** [复杂度] 平均 O(1)；键全挤在一个桶里时 O(n) */
        Integer get(int key) {
            for (Node n = buckets[bucketIndex(key)]; n != null; n = n.next) {
                probes++;
                if (n.key == key) {
                    return n.value;
                }
            }
            return null;
        }

        /** 删除键，返回被删掉的值（键不存在返回 null）。 */
        Integer remove(int key) {
            int index = bucketIndex(key);
            Node prev = null;
            for (Node n = buckets[index]; n != null; prev = n, n = n.next) {
                if (n.key == key) {
                    if (prev == null) {
                        buckets[index] = n.next;   // 删的是头节点
                    } else {
                        prev.next = n.next;        // 让前驱跳过它
                    }
                    size--;
                    return n.value;
                }
            }
            return null;
        }

        boolean containsKey(int key) {
            return get(key) != null;
        }

        /** 扩容：桶数组翻倍，每个节点按新容量重新计算桶号（rehash）。只改指针，不新建节点。[复杂度] O(n + capacity) */
        private void resize() {
            Node[] old = buckets;
            buckets = new Node[old.length * 2];
            for (Node head : old) {
                Node n = head;
                while (n != null) {
                    Node next = n.next;
                    int index = bucketIndex(n.key);
                    n.next = buckets[index];   // 头插进新桶
                    buckets[index] = n;
                    n = next;
                }
            }
        }

        /** 各桶的链表长度（按下标顺序），用来观察键的分布。 */
        int[] bucketLengths() {
            int[] lengths = new int[buckets.length];
            for (int i = 0; i < buckets.length; i++) {
                for (Node n = buckets[i]; n != null; n = n.next) {
                    lengths[i]++;
                }
            }
            return lengths;
        }
    }

    static void demoChaining() {
        IntHashMap map = new IntHashMap();
        System.out.println("IntHashMap：初始容量 16，负载因子 0.75，阈值 = 16 × 0.75 = 12（元素个数超过 12 就扩容）");
        // -> 输出: IntHashMap：初始容量 16，负载因子 0.75，阈值 = 16 × 0.75 = 12（元素个数超过 12 就扩容）
        for (int key : new int[]{0, 16, 32, 48}) {
            map.put(key, key * 10);
        }
        System.out.println("插入 0、16、32、48（与 15 做位与都是 0，全落在 0 号桶）：各桶链长 " + Arrays.toString(map.bucketLengths()));
        // -> 输出: 插入 0、16、32、48（与 15 做位与都是 0，全落在 0 号桶）：各桶链长 [4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
        map.get(0);   // 0 最早插入，被后来的节点压在链表尾部
        System.out.println("get(0) 沿链表比较了 " + map.probes + " 次才找到：全挤在一个桶里，查找就退化成了链表 O(n)");
        // -> 输出: get(0) 沿链表比较了 4 次才找到：全挤在一个桶里，查找就退化成了链表 O(n)

        map = new IntHashMap();
        for (int key = 0; key < 12; key++) {
            map.put(key, key);
        }
        System.out.println("换一组键：插入 0 到 11，size = 12 刚好等于阈值，还没扩容：容量 " + map.capacity() + "，各桶链长 " + Arrays.toString(map.bucketLengths()));
        // -> 输出: 换一组键：插入 0 到 11，size = 12 刚好等于阈值，还没扩容：容量 16，各桶链长 [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0]
        map.put(100, 100);
        System.out.println("再插入 100：size = 13 > 12，扩容并 rehash：容量 " + map.capacity() + "，各桶链长 " + Arrays.toString(map.bucketLengths()));
        // -> 输出: 再插入 100：size = 13 > 12，扩容并 rehash：容量 32，各桶链长 [1, 1, 1, 1, 2, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
        System.out.println("100 与 4 落在同一个桶（都是 4 号）。remove(100) 返回 " + map.remove(100) + "，之后 get(100) = " + map.get(100)
                + "，containsKey(100) = " + map.containsKey(100) + "，size = " + map.size());
        // -> 输出: 100 与 4 落在同一个桶（都是 4 号）。remove(100) 返回 100，之后 get(100) = null，containsKey(100) = false，size = 12
    }

    /** 开放寻址（线性探测）的一次插入：位置被占就往后找下一个空位，走到末尾绕回 0。[复杂度] 平均 O(1)，表越满探测越长 */
    static void linearProbePut(Integer[] slots, int key) {
        int index = key % slots.length;
        while (slots[index] != null) {
            index = (index + 1) % slots.length;
        }
        slots[index] = key;
    }

    static void demoOpenAddressing() {
        Integer[] slots = new Integer[8];   // 开放寻址：元素直接放进桶数组，不挂链表；null 表示空位
        for (int key : new int[]{1, 9, 17}) {
            linearProbePut(slots, key);
        }
        System.out.println("线性探测：容量 8，依次放入 1、9、17（对 8 取模都是 1），数组变成 " + Arrays.toString(slots).replace("null", "_"));
        // -> 输出: 线性探测：容量 8，依次放入 1、9、17（对 8 取模都是 1），数组变成 [_, 1, 9, 17, _, _, _, _]
        System.out.println("1 占 1 号位；9、17 冲突，往后找到空位 2、3。查找 17 也要从 1 号位连续探测 3 个位置；表越满，探测越长");
        // -> 输出: 1 占 1 号位；9、17 冲突，往后找到空位 2、3。查找 17 也要从 1 号位连续探测 3 个位置；表越满，探测越长
        System.out.println("对比：链地址法删除时直接摘掉节点；开放寻址不能简单清空（会截断探测链），要留墓碑或搬移后面的元素。两者的性能都取决于装填率，超过阈值就扩容");
        // -> 输出: 对比：链地址法删除时直接摘掉节点；开放寻址不能简单清空（会截断探测链），要留墓碑或搬移后面的元素。两者的性能都取决于装填率，超过阈值就扩容
    }

    // ---------------------------------------------------------------- 3. hashCode 与 equals 的契约

    /** 反面教材：只重写了 equals，没有重写 hashCode。 */
    @SuppressWarnings("overrides")   // javac 会警告“覆盖了 equals 却没有覆盖 hashCode”，这正是下面要演示的错误，故意保留
    static class BadPoint {
        final int x;
        final int y;

        BadPoint(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof BadPoint p && p.x == x && p.y == y;
        }
    }

    /** record 自动生成一致的 equals 与 hashCode，字段不可变：最省心的键。 */
    record Point(int x, int y) {
    }

    static void demoContract() {
        BadPoint a = new BadPoint(1, 2);
        BadPoint b = new BadPoint(1, 2);
        // [注意] 没有重写 hashCode 时用的是与对象身份有关的默认值，每次运行都不同，所以这里只打印比较结果。
        System.out.println("只重写 equals 的 BadPoint：a.equals(b) = " + a.equals(b) + "，a.hashCode() == b.hashCode() = " + (a.hashCode() == b.hashCode()));
        // -> 输出: 只重写 equals 的 BadPoint：a.equals(b) = true，a.hashCode() == b.hashCode() = false
        Map<BadPoint, String> bad = new HashMap<>();
        bad.put(a, "A");
        System.out.println("以 a 为键存入 1 个元素，再用 b 去取：bad.get(b) = " + bad.get(b) + "。值明明在表里，却找不到");
        // -> 输出: 以 a 为键存入 1 个元素，再用 b 去取：bad.get(b) = null。值明明在表里，却找不到
        System.out.println("原因：哈希表先按 hashCode 定位桶、再比较哈希值，哈希值不同就直接判定不存在，equals 根本没有机会执行");
        // -> 输出: 原因：哈希表先按 hashCode 定位桶、再比较哈希值，哈希值不同就直接判定不存在，equals 根本没有机会执行

        Point p = new Point(1, 2);
        Point q = new Point(1, 2);
        Map<Point, String> good = new HashMap<>();
        good.put(p, "A");
        System.out.println("换成 record：p.hashCode() == q.hashCode() = " + (p.hashCode() == q.hashCode()) + "，good.get(q) = " + good.get(q));
        // -> 输出: 换成 record：p.hashCode() == q.hashCode() = true，good.get(q) = A

        List<Integer> key = new ArrayList<>(List.of(1, 2));
        Map<List<Integer>, String> lists = new HashMap<>();
        lists.put(key, "A");
        int hashBefore = key.hashCode();
        key.add(3);   // 改了参与 hashCode 的内容，键却还留在原来的桶里
        System.out.println("可变对象作键：key.add(3) 让键的 hashCode 从 " + hashBefore + " 变成 " + key.hashCode() + "，lists.get(key) = " + lists.get(key) + "，size 仍是 " + lists.size());
        // -> 输出: 可变对象作键：key.add(3) 让键的 hashCode 从 994 变成 30817，lists.get(key) = null，size 仍是 1
        System.out.println("契约：equals 相等的对象必须有相同的 hashCode；键放进哈希表后不能再变。用 List.of、record 这类不可变对象作键");
        // -> 输出: 契约：equals 相等的对象必须有相同的 hashCode；键放进哈希表后不能再变。用 List.of、record 这类不可变对象作键
    }

    // ---------------------------------------------------------------- 4. 四种容器怎么选

    static void demoVariants() {
        String[] words = {"banana", "apple", "cherry"};
        Map<String, Integer> hashMap = new HashMap<>();
        Map<String, Integer> linked = new LinkedHashMap<>();
        TreeMap<String, Integer> tree = new TreeMap<>();   // firstKey 这类“有序”方法只在 TreeMap 上才有
        for (int i = 0; i < words.length; i++) {
            hashMap.put(words[i], i);
            linked.put(words[i], i);
            tree.put(words[i], i);
        }
        System.out.println("依次放入键 banana、apple、cherry，然后比较遍历顺序与查找代价：");
        // -> 输出: 依次放入键 banana、apple、cherry，然后比较遍历顺序与查找代价：
        List<String> sorted = new ArrayList<>(hashMap.keySet());
        Collections.sort(sorted);   // HashMap 的遍历顺序不做保证，先排序再打印，输出才稳定
        System.out.println("HashMap：遍历顺序不保证（这里先排序）" + sorted + "；查找、插入、删除平均 O(1)");
        // -> 输出: HashMap：遍历顺序不保证（这里先排序）[apple, banana, cherry]；查找、插入、删除平均 O(1)
        System.out.println("LinkedHashMap：保持插入顺序 " + linked.keySet() + "；用双向链表把所有 Entry 串起来，只比 HashMap 多一点空间");
        // -> 输出: LinkedHashMap：保持插入顺序 [banana, apple, cherry]；用双向链表把所有 Entry 串起来，只比 HashMap 多一点空间
        LinkedHashMap<String, Integer> lru = new LinkedHashMap<>(16, 0.75f, true);   // 第三个参数 accessOrder = true
        lru.putAll(linked);
        lru.get("banana");
        System.out.println("LinkedHashMap(accessOrder = true)：保持访问顺序，get(banana) 之后是 " + lru.keySet() + "；LRU 缓存靠它（见第 18 课）");
        // -> 输出: LinkedHashMap(accessOrder = true)：保持访问顺序，get(banana) 之后是 [apple, cherry, banana]；LRU 缓存靠它（见第 18 课）
        System.out.println("TreeMap：按键的自然顺序排序 " + tree.keySet() + "，firstKey = " + tree.firstKey() + "；查找、插入、删除都是 O(log n)");
        // -> 输出: TreeMap：按键的自然顺序排序 [apple, banana, cherry]，firstKey = apple；查找、插入、删除都是 O(log n)
        Set<String> set = new HashSet<>();
        boolean first = set.add("apple");
        boolean again = set.add("apple");
        System.out.println("HashSet：只有键、没有值，内部就是一个 HashMap：add(apple) 返回 " + first + "，再 add 一次返回 " + again + "，size = " + set.size());
        // -> 输出: HashSet：只有键、没有值，内部就是一个 HashMap：add(apple) 返回 true，再 add 一次返回 false，size = 1
        System.out.println("树化：Java 8 起，HashMap 的桶内链表长度到达 8、且表容量不小于 64 时，该桶会转成红黑树，最坏查找从 O(n) 降到 O(log n)；容量不足 64 时优先扩容");
        // -> 输出: 树化：Java 8 起，HashMap 的桶内链表长度到达 8、且表容量不小于 64 时，该桶会转成红黑树，最坏查找从 O(n) 降到 O(log n)；容量不足 64 时优先扩容
    }

    // ---------------------------------------------------------------- 5. 经典题

    /**
     * 两数之和（LeetCode 1）：对每个 nums[i]，用哈希表查 target - nums[i] 是否已经出现过。
     * [避坑] 先查后存：否则 target 恰好是 2 × nums[i] 时，元素会和自己配成一对。
     * [复杂度] 时间 O(n)，额外空间 O(n)；暴力做法两两配对是 O(n²)
     */
    static int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> seen = new HashMap<>();   // 值 → 下标
        for (int i = 0; i < nums.length; i++) {
            Integer j = seen.get(target - nums[i]);
            if (j != null) {
                return new int[]{j, i};
            }
            seen.put(nums[i], i);
        }
        return new int[0];
    }

    /**
     * 字母异位词分组（LeetCode 49）：把每个词的字母排序，得到的“规范形式”相同的就归为一组。
     * [语法] computeIfAbsent：键不存在就算一个新值放进去，存在就直接返回旧值，是“分组 / 计数”的惯用写法。
     * [复杂度] n 个词、最长 k 个字母：时间 O(n·k log k)，额外空间 O(n·k)
     */
    static List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> groups = new LinkedHashMap<>();   // LinkedHashMap：组的顺序 = 首次出现的顺序
        for (String s : strs) {
            char[] chars = s.toCharArray();
            Arrays.sort(chars);
            groups.computeIfAbsent(new String(chars), key -> new ArrayList<>()).add(s);
        }
        return new ArrayList<>(groups.values());
    }

    static void demoProblems() {
        System.out.println("两数之和：nums = [2, 7, 11, 15]、target = 9 → " + Arrays.toString(twoSum(new int[]{2, 7, 11, 15}, 9)) + "；遇到 7 时查 9 - 7 = 2，发现 2 已经出现过（下标 0）");
        // -> 输出: 两数之和：nums = [2, 7, 11, 15]、target = 9 → [0, 1]；遇到 7 时查 9 - 7 = 2，发现 2 已经出现过（下标 0）
        System.out.println("nums = [3, 2, 4]、target = 6 → " + Arrays.toString(twoSum(new int[]{3, 2, 4}, 6)) + "：先查后存，3 不会和自己配成一对");
        // -> 输出: nums = [3, 2, 4]、target = 6 → [1, 2]：先查后存，3 不会和自己配成一对
        String[] strs = {"eat", "tea", "tan", "ate", "nat", "bat"};
        System.out.println("字母异位词分组：" + Arrays.toString(strs) + " → " + groupAnagrams(strs));
        // -> 输出: 字母异位词分组：[eat, tea, tan, ate, nat, bat] → [[eat, tea, ate], [tan, nat], [bat]]
        BitSet seen = new BitSet();
        seen.set(3);
        seen.set(70);
        seen.set(1_000_000);
        System.out.println("BitSet（位图）：set(3)、set(70)、set(1000000) 之后 cardinality = " + seen.cardinality() + "，get(70) = " + seen.get(70)
                + "，get(71) = " + seen.get(71) + "，转成字节数组只有 " + seen.toByteArray().length + " 字节");
        // -> 输出: BitSet（位图）：set(3)、set(70)、set(1000000) 之后 cardinality = 3，get(70) = true，get(71) = false，转成字节数组只有 125001 字节
        BitSet dense = new BitSet();
        for (int i = 0; i < 1_000_000; i++) {
            dense.set(i);
        }
        System.out.println("标记 0 到 999999 共 100 万个数也只要 " + dense.toByteArray().length + " 字节：每个数 1 位；换成 HashSet<Integer>，每个元素要几十字节");
        // -> 输出: 标记 0 到 999999 共 100 万个数也只要 125000 字节：每个数 1 位；换成 HashSet<Integer>，每个元素要几十字节
    }

    // ---------------------------------------------------------------- 基准计时

    /**
     * 基准计时（./jw bench 06）：在 n 个随机整数中查找，比较 HashSet、TreeSet 与“线性扫描数组”。
     *
     * <p>[注意] 绝对毫秒数与机器、JVM 预热有关，每次都不一样，所以下面的标注是“输出示意”。
     *           要看的是规律：n 翻倍时线性扫描的耗时大约翻倍（O(n)），TreeSet 与 HashSet 只略有起伏（O(log n) 与 O(1)）。
     * [原理] 预热与取样沿用第 01 课的做法（先空跑 300 毫秒等 JIT 预热，再跑 5 次取中位数）。为了把总耗时控制在 5 秒内，
     *        三种查找共用同一轮预热；线性扫描太慢，每个样本只查 1000 次再折算成 1 万次；TreeSet 每个样本查 20 万次再折算成 100 万次。
     */
    static void bench() {
        String row = "%-10s %12s %14s %14s%s%n";   // 表头和数据行用同一个格式串，列才能对齐
        System.out.println("基准计时：在 n 个随机整数（0 到 4n 之间）中查找，每项跑 5 次取中位数，单位毫秒");
        // -> 输出示意: 基准计时：在 n 个随机整数（0 到 4n 之间）中查找，每项跑 5 次取中位数，单位毫秒
        System.out.println("1M = 100 万次，10K = 1 万次；TreeSet 每个样本查 20 万次再乘 5，线性扫描每个样本查 1000 次再乘 10");
        // -> 输出示意: 1M = 100 万次，10K = 1 万次；TreeSet 每个样本查 20 万次再乘 5，线性扫描每个样本查 1000 次再乘 10
        System.out.printf(row, "n", "HashSet 1M", "TreeSet 1M", "Linear 10K", "   (ratio to previous n)");
        // -> 输出示意: n            HashSet 1M     TreeSet 1M     Linear 10K   (ratio to previous n)
        double prevHash = 0;
        double prevTree = 0;
        double prevLinear = 0;
        double firstHash = 0;
        double firstTree = 0;
        double firstLinear = 0;
        double lastHash = 0;
        double lastTree = 0;
        double lastLinear = 0;
        for (int n : new int[]{100_000, 200_000, 400_000}) {
            int bound = 4 * n;   // 取值范围是元素个数的 4 倍：大约四分之一的查找会命中
            Random rnd = new Random(42);
            int[] data = new int[n];
            Set<Integer> hash = new HashSet<>();
            Set<Integer> tree = new TreeSet<>();
            while (hash.size() < n) {   // 生成 n 个互不相同的随机整数，同时建好 HashSet 与 TreeSet
                int v = rnd.nextInt(bound);
                if (hash.add(v)) {
                    tree.add(v);
                    data[hash.size() - 1] = v;
                }
            }
            int[] keys = new int[1_000_000];
            for (int i = 0; i < keys.length; i++) {
                keys[i] = rnd.nextInt(bound);
            }
            Runnable hashTask = () -> sink += countHits(hash, keys, keys.length);
            Runnable treeTask = () -> sink += countHits(tree, keys, 200_000);
            Runnable linearTask = () -> sink += linearHits(data, keys, 1_000);
            warmUp(hashTask, treeTask, linearTask);
            if (n == 100_000) {
                warmUp(hashTask, treeTask, linearTask);   // 第一行多预热一轮：JIT 编译是异步的，刚编译完的那几次计时会偏高
            }
            double hashMs = medianMillis(hashTask);
            double treeMs = 5 * medianMillis(treeTask);        // 20 万次 × 5 = 100 万次
            double linearMs = 10 * medianMillis(linearTask);   // 1000 次 × 10 = 1 万次
            String trend = prevHash == 0 ? ""
                    : String.format(Locale.ROOT, "   ×%.1f / ×%.1f / ×%.1f", hashMs / prevHash, treeMs / prevTree, linearMs / prevLinear);
            System.out.printf(row, n, fixed(hashMs), fixed(treeMs), fixed(linearMs), trend);
            // -> 输出示意: 400000              6.9          116.0          425.0   ×1.0 / ×1.1 / ×1.9
            prevHash = hashMs;   // 下面几行同时记住“上一行”和“第一行”的耗时，供最后算倍数
            prevTree = treeMs;
            prevLinear = linearMs;
            if (firstHash == 0) {
                firstHash = hashMs;
                firstTree = treeMs;
                firstLinear = linearMs;
            }
            lastHash = hashMs;
            lastTree = treeMs;
            lastLinear = linearMs;
        }
        // 换算成“一次查找多少纳秒”：lastHash 是 100 万次的毫秒数（除以 100 万恰好还是同一个数），lastLinear 是 1 万次的毫秒数
        System.out.printf(Locale.ROOT,
                "结论：n 变为 4 倍时线性扫描的耗时 ×%.1f，与 n 成正比（O(n)）；TreeSet ×%.1f（O(log n)）；HashSet ×%.1f，每次查找只做常数次比较（O(1)）%n",
                lastLinear / firstLinear, lastTree / firstTree, lastHash / firstHash);
        // -> 输出示意: 结论：n 变为 4 倍时线性扫描的耗时 ×4.0，与 n 成正比（O(n)）；TreeSet ×1.2（O(log n)）；HashSet ×1.1，每次查找只做常数次比较（O(1)）
        System.out.printf(Locale.ROOT, "n = 400000 时一次查找：线性扫描约 %.0f 纳秒，HashSet 约 %.0f 纳秒，相差约 %.0f 倍%n",
                lastLinear * 100, lastHash, lastLinear * 100 / lastHash);
        // -> 输出示意: n = 400000 时一次查找：线性扫描约 42500 纳秒，HashSet 约 7 纳秒，相差约 6159 倍
    }

    /** 保留一位小数；用 Locale.ROOT 保证小数点不受系统地区设置影响。 */
    static String fixed(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    /** 在 set 里查找 keys 的前 count 个，返回命中次数。 */
    static long countHits(Set<Integer> set, int[] keys, int count) {
        long hits = 0;
        for (int i = 0; i < count; i++) {
            if (set.contains(keys[i])) {
                hits++;
            }
        }
        return hits;
    }

    /** 线性扫描：对每个 key 从头扫一遍 data，命中就停。[复杂度] 一次查找 O(n) */
    static long linearHits(int[] data, int[] keys, int count) {
        long hits = 0;
        for (int i = 0; i < count; i++) {
            int key = keys[i];
            for (int v : data) {
                if (v == key) {
                    hits++;
                    break;
                }
            }
        }
        return hits;
    }

    /** 接收计时任务的计算结果，防止 JIT 把“没人用的计算”整段删除。 */
    static volatile long sink;

    /** 让几个任务轮流空跑 300 毫秒，等 JIT 把它们都编译成机器码。 */
    static void warmUp(Runnable... tasks) {
        long warmupEnd = System.nanoTime() + 300_000_000L;
        while (System.nanoTime() < warmupEnd) {
            for (Runnable task : tasks) {
                task.run();
            }
        }
    }

    /** 跑 5 次取中位数（毫秒）。取中位数而不是平均数，是为了不被操作系统的偶尔抖动带偏。 */
    static double medianMillis(Runnable task) {
        double[] samples = new double[5];
        for (int k = 0; k < samples.length; k++) {
            long start = System.nanoTime();
            task.run();
            samples[k] = (System.nanoTime() - start) / 1_000_000.0;
        }
        Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     * 1. 哈希表 = 数组 + 哈希函数：桶号 = (h ^ (h >>> 16)) & (capacity - 1)，h = key.hashCode()，平均 O(1)。
     * 2. 冲突靠链地址法（挂链表）或开放寻址（往后找空位）解决；装填率超过 0.75 就把桶数组翻倍并 rehash。
     * 3. 键的契约：equals 相等则 hashCode 必须相等；两边要一起重写，而且键必须不可变（优先用 record）。
     * 4. 选型：不要求顺序用 HashMap；要插入顺序或做 LRU 用 LinkedHashMap；要有序、范围查询用 TreeMap；只需要键用 HashSet。
     * 5. Java 8 起 HashMap 的桶内链表长度到达 8 且表容量不小于 64 时树化成红黑树，最坏 O(log n)。
     * 6. 下一课（07_recursion_divide_conquer）：递归、递归树与分治。
     */
}
