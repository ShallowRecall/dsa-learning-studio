// ============================================================================
// 第 15 课：Trie 与字符串匹配 —— 字典树、KMP、哈希与回文
// ============================================================================
// 学习目标：
//   1. 会手写字典树（Trie）的 insert / search / startsWith，并说清它的查询为什么只与单词长度有关
//   2. 会用 HashMap 存孩子以支持任意字符，并说清它与 HashSet 的分工：前缀问题只有字典树能 O(L) 回答
//   3. 理解 KMP 为什么能“跳”：最长相等前后缀、next 数组的构建，以及 O(n + m) 的匹配过程
//   4. 知道 Rabin-Karp 滚动哈希的思想；会用中心扩展求最长回文子串，并避开 String 的拼接陷阱
//
// 运行方式：
//   ./jw run 15          （等价于 java -ea lessons/15_trie_string_matching/TrieDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TrieDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. 字典树：逐字符插入与查询 ===");
        // -> 输出: === 1. 字典树：逐字符插入与查询 ===
        demoTrieBasics();

        System.out.println("\n=== 2. HashMap 版字典树 vs HashSet ===");
        // -> 输出: === 2. HashMap 版字典树 vs HashSet ===
        demoMapTrie();

        System.out.println("\n=== 3. 应用：前缀计数与自动补全 ===");
        // -> 输出: === 3. 应用：前缀计数与自动补全 ===
        demoAutocomplete();

        System.out.println("\n=== 4. 字符串匹配：朴素 O(n·m) vs KMP O(n + m) ===");
        // -> 输出: === 4. 字符串匹配：朴素 O(n·m) vs KMP O(n + m) ===
        demoSearchCompare();

        System.out.println("\n=== 5. KMP 为什么能跳：next 数组 ===");
        // -> 输出: === 5. KMP 为什么能跳：next 数组 ===
        demoKmpNext();

        System.out.println("\n=== 6. 字符串哈希：Rabin-Karp 的滚动哈希 ===");
        // -> 输出: === 6. 字符串哈希：Rabin-Karp 的滚动哈希 ===
        demoRollingHash();

        System.out.println("\n=== 7. 回文、String 常用方法与 StringBuilder ===");
        // -> 输出: === 7. 回文、String 常用方法与 StringBuilder ===
        demoPalindrome();
        demoStringMethods();
    }

    // ---------------------------------------------------------------- 1. 字典树

    /** 数组版节点：children[c - 'a'] 指向字符 c 对应的孩子；isEnd 表示有单词在这里结束。 */
    static class TrieNode {
        TrieNode[] children = new TrieNode[26];
        boolean isEnd;
        int passCount; // 有多少个单词经过这个节点（插入时沿途 +1），用来 O(前缀长度) 地数前缀
    }

    /** 数组版字典树：只支持小写字母 a–z，每个节点固定 26 个孩子槽位。 */
    static class Trie {
        final TrieNode root = new TrieNode();
        int nodes; // 节点总数（不含根）

        /** 插入一个单词，返回轨迹：字符后面的 + 表示这一步新建了节点，- 表示节点已存在、直接复用。 */
        String insert(String word) {
            StringBuilder trace = new StringBuilder();
            TrieNode cur = root;
            // [复杂度] 时间 O(L)、新开空间 O(L)，L 是单词长度；与树里已经存了多少个单词无关
            for (int i = 0; i < word.length(); i++) {
                char c = word.charAt(i);
                TrieNode next = cur.children[c - 'a'];
                boolean created = next == null;
                if (created) {
                    next = new TrieNode();
                    cur.children[c - 'a'] = next;
                    nodes++;
                }
                trace.append(c).append(created ? "+ " : "- ");
                next.passCount++;
                cur = next;
            }
            cur.isEnd = true;
            return trace.toString().trim();
        }

        /** 沿着 s 的字符往下走，走到结尾节点；中途没有路返回 null。[复杂度] 时间 O(L)，额外空间 O(1) */
        TrieNode walk(String s) {
            TrieNode cur = root;
            for (int i = 0; i < s.length(); i++) {
                cur = cur.children[s.charAt(i) - 'a'];
                if (cur == null) {
                    return null;
                }
            }
            return cur;
        }

        /** search 要求“是完整单词”：走到头还不够，结尾节点上必须挂着结尾标记。 */
        boolean search(String word) {
            TrieNode node = walk(word);
            return node != null && node.isEnd;
        }

        /** startsWith 只要求“走得通”：前缀可以不是单词。 */
        boolean startsWith(String prefix) {
            return walk(prefix) != null;
        }
    }

    static void demoTrieBasics() {
        Trie trie = new Trie();
        String[] words = {"app", "apple", "ap", "ape"};
        System.out.println("依次插入（+ 表示这一步新建了节点，- 表示节点已存在、直接复用）：");
        // -> 输出: 依次插入（+ 表示这一步新建了节点，- 表示节点已存在、直接复用）：
        for (String word : words) {
            String trace = trie.insert(word);
            System.out.printf("%-9s: %s%n", "\"" + word + "\"", trace);
            // -> 输出: "app"    : a+ p+ p+
            // -> 输出: "apple"  : a- p- p- l+ e+
            // -> 输出: "ap"     : a- p-
            // -> 输出: "ape"    : a- p- e+
        }
        int letters = 0;
        for (String word : words) {
            letters += word.length();
        }
        System.out.println(words.length + " 个单词共 " + letters + " 个字母，树里只有 " + trie.nodes + " 个节点（不含根）：公共前缀只存一份");
        // -> 输出: 4 个单词共 13 个字母，树里只有 6 个节点（不含根）：公共前缀只存一份
        System.out.println("search(\"app\") = " + trie.search("app") + "，search(\"appl\") = " + trie.search("appl")
                + "，startsWith(\"appl\") = " + trie.startsWith("appl") + "，startsWith(\"ba\") = " + trie.startsWith("ba"));
        // -> 输出: search("app") = true，search("appl") = false，startsWith("appl") = true，startsWith("ba") = false
        System.out.println("appl 走得到却没有结尾标记：search 为 false、startsWith 为 true");
        // -> 输出: appl 走得到却没有结尾标记：search 为 false、startsWith 为 true
        System.out.println("每次查询只走“查询串长度”那么多个节点：O(L)，与树里存了多少个单词无关");
        // -> 输出: 每次查询只走“查询串长度”那么多个节点：O(L)，与树里存了多少个单词无关
    }

    // ---------------------------------------------------------------- 2. HashMap 版字典树

    /** 哈希版节点：孩子放在 HashMap 里，键可以是任意字符（大写、数字、符号都行）。 */
    static class MapTrieNode {
        final Map<Character, MapTrieNode> children = new HashMap<>();
        boolean isEnd;
    }

    static class MapTrie {
        final MapTrieNode root = new MapTrieNode();

        void insert(String word) {
            MapTrieNode cur = root;
            for (int i = 0; i < word.length(); i++) {
                // [语法] computeIfAbsent：键不存在就用 lambda 造一个值放进去并返回；已存在就直接返回旧值
                cur = cur.children.computeIfAbsent(word.charAt(i), c -> new MapTrieNode());
            }
            cur.isEnd = true;
        }

        boolean startsWith(String prefix) {
            MapTrieNode cur = root;
            for (int i = 0; i < prefix.length(); i++) {
                cur = cur.children.get(prefix.charAt(i));
                if (cur == null) {
                    return false;
                }
            }
            return true;
        }
    }

    static void demoMapTrie() {
        String[] words = {"Java", "JavaScript", "C++", "Go", "Golang"};
        MapTrie trie = new MapTrie();
        Set<String> set = new HashSet<>();
        for (String word : words) {
            trie.insert(word);
            set.add(word);
        }
        System.out.println("单词：" + Arrays.toString(words));
        // -> 输出: 单词：[Java, JavaScript, C++, Go, Golang]
        System.out.println("MapTrie：startsWith(\"C+\") = " + trie.startsWith("C+") + "，startsWith(\"Gol\") = " + trie.startsWith("Gol")
                + "，startsWith(\"Javx\") = " + trie.startsWith("Javx"));
        // -> 输出: MapTrie：startsWith("C+") = true，startsWith("Gol") = true，startsWith("Javx") = false
        System.out.println("HashSet：contains(\"Go\") = " + set.contains("Go") + "，contains(\"Gol\") = " + set.contains("Gol") + "（只认完整单词）");
        // -> 输出: HashSet：contains("Go") = true，contains("Gol") = false（只认完整单词）
        // HashSet 想回答“有没有以 X 开头的单词”没有任何捷径：只能把每个单词拿出来比前缀
        int scanned = 0;
        boolean hit = false;
        for (String word : words) {
            scanned++;
            if (word.startsWith("X")) {
                hit = true;
                break;
            }
        }
        System.out.println("问“有没有 X 开头的单词”：HashSet 逐个看了 " + scanned + " 个单词得到 " + hit
                + "；MapTrie 走 1 个节点得到 " + trie.startsWith("X"));
        // -> 输出: 问“有没有 X 开头的单词”：HashSet 逐个看了 5 个单词得到 false；MapTrie 走 1 个节点得到 false
        System.out.println("精确查找两者都是 O(L)；前缀类问题（自动补全、拼写提示）只有字典树能做到 O(L)");
        // -> 输出: 精确查找两者都是 O(L)；前缀类问题（自动补全、拼写提示）只有字典树能做到 O(L)
        // [对比] 数组版每个节点固定 26 个引用：孩子少时浪费，但查孩子只是一次下标访问，缓存友好。
        //        HashMap 版按需分配、字符集不限，代价是每个节点多一个哈希表对象，查孩子要先算哈希。
    }

    // ---------------------------------------------------------------- 3. 前缀计数与自动补全

    /** 从 node 出发收集所有完整单词（path 是从根到 node 的串）。按 a → z 的顺序访问孩子，结果天然是字典序。 */
    static void collect(TrieNode node, StringBuilder path, List<String> out) {
        if (node.isEnd) {
            out.add(path.toString());
        }
        for (char c = 'a'; c <= 'z'; c++) {
            TrieNode child = node.children[c - 'a'];
            if (child != null) {
                path.append(c);
                collect(child, path, out);
                path.deleteCharAt(path.length() - 1); // 撤销选择，回到上一层（第 16 课的回溯就是这个套路）
            }
        }
    }

    /** 数一数以 node 为根的子树里有多少个结尾标记。[复杂度] 时间 O(子树大小)，额外空间 O(树高) */
    static int countEndings(TrieNode node) {
        if (node == null) {
            return 0;
        }
        int total = node.isEnd ? 1 : 0;
        for (TrieNode child : node.children) {
            total += countEndings(child);
        }
        return total;
    }

    /** 自动补全：先走到前缀节点（O(前缀长度)），再收集它下面的全部单词。[复杂度] 时间 O(前缀长度 + 结果总长度) */
    static List<String> autocomplete(Trie trie, String prefix) {
        List<String> out = new ArrayList<>();
        TrieNode node = trie.walk(prefix);
        if (node != null) {
            collect(node, new StringBuilder(prefix), out);
        }
        return out;
    }

    static void demoAutocomplete() {
        String[] dict = {"apple", "banana", "app", "apply", "ape", "band", "application", "ban"};
        Trie trie = new Trie();
        for (String word : dict) {
            trie.insert(word);
        }
        System.out.println("词典（插入顺序）：" + Arrays.toString(dict));
        // -> 输出: 词典（插入顺序）：[apple, banana, app, apply, ape, band, application, ban]
        System.out.println("自动补全 \"app\" → " + autocomplete(trie, "app"));
        // -> 输出: 自动补全 "app" → [app, apple, application, apply]
        System.out.println("自动补全 \"ban\" → " + autocomplete(trie, "ban") + "（DFS 时按 a → z 的顺序进孩子，结果天然是字典序）");
        // -> 输出: 自动补全 "ban" → [ban, banana, band]（DFS 时按 a → z 的顺序进孩子，结果天然是字典序）
        for (String prefix : new String[]{"app", "ap", "b", "c"}) {
            TrieNode node = trie.walk(prefix);
            int bySubtree = countEndings(node);
            int byCounter = node == null ? 0 : node.passCount;
            System.out.printf("以 \"%s\" 开头的单词：%d 个（数子树里的结尾标记）= %d 个（插入时沿途计数）%n", prefix, bySubtree, byCounter);
            // -> 输出: 以 "app" 开头的单词：4 个（数子树里的结尾标记）= 4 个（插入时沿途计数）
            // -> 输出: 以 "ap" 开头的单词：5 个（数子树里的结尾标记）= 5 个（插入时沿途计数）
            // -> 输出: 以 "b" 开头的单词：3 个（数子树里的结尾标记）= 3 个（插入时沿途计数）
            // -> 输出: 以 "c" 开头的单词：0 个（数子树里的结尾标记）= 0 个（插入时沿途计数）
        }
        System.out.println("数法一要遍历整棵子树；数法二在插入时让路径上每个节点的计数 +1，查询只走前缀长度 O(L)");
        // -> 输出: 数法一要遍历整棵子树；数法二在插入时让路径上每个节点的计数 +1，查询只走前缀长度 O(L)
    }

    // ---------------------------------------------------------------- 4. 朴素匹配 vs KMP

    /** 一次匹配的结果：首次出现的下标（找不到为 -1）与字符比较次数。 */
    record Match(int index, long compares) {
    }

    /** 朴素匹配：每一轮对齐都比到失配为止，然后文本指针退回 i + 1、模式指针归零。[复杂度] 最坏 O(n·m)，额外空间 O(1) */
    static Match naiveSearch(String text, String pattern) {
        int n = text.length();
        int m = pattern.length();
        if (m == 0) {
            return new Match(0, 0);
        }
        long compares = 0;
        for (int i = 0; i + m <= n; i++) {
            int j = 0;
            while (j < m) {
                compares++;
                if (text.charAt(i + j) != pattern.charAt(j)) {
                    break;
                }
                j++;
            }
            if (j == m) {
                return new Match(i, compares);
            }
        }
        return new Match(-1, compares);
    }

    /**
     * KMP 匹配：文本指针 i 从不回退；失配时只把模式指针 j 退到 next[j - 1]，相当于把模式串整体右移。
     * jumps 用来记录每次“跳”（传 null 表示不记录）。[复杂度] 时间 O(n + m)，额外空间 O(m)
     */
    static Match kmpSearch(String text, String pattern, List<String> jumps) {
        int n = text.length();
        int m = pattern.length();
        if (m == 0) {
            return new Match(0, 0);
        }
        int[] next = buildNext(pattern, null);
        int j = 0; // j = 目前已匹配的模式串长度，也是下一个要比较的模式串下标
        long compares = 0;
        for (int i = 0; i < n; i++) {
            boolean jumped = false;
            int from = j;
            while (j > 0 && text.charAt(i) != pattern.charAt(j)) {
                compares++;
                j = next[j - 1];
                jumped = true;
            }
            int landed = j; // 回退停在这里；接下来比较 text[i] 与 pattern[landed]
            compares++;
            if (text.charAt(i) == pattern.charAt(j)) {
                j++;
            }
            if (jumped && jumps != null) {
                String again = j == landed ? "，仍不相等" : "，随后与 pattern[" + landed + "] 相等，j 再 +1";
                jumps.add("i=" + i + ": 文本 '" + text.charAt(i) + "' 对 pattern[" + from + "]='" + pattern.charAt(from)
                        + "' 失配，j " + from + " → " + landed + again);
            }
            if (j == m) {
                return new Match(i - m + 1, compares);
            }
        }
        return new Match(-1, compares);
    }

    static void demoSearchCompare() {
        String text = "abababcabab";
        String pattern = "ababcabab";
        Match naive = naiveSearch(text, pattern);
        Match kmp = kmpSearch(text, pattern, null);
        System.out.println("文本 \"" + text + "\"，模式 \"" + pattern + "\"");
        // -> 输出: 文本 "abababcabab"，模式 "ababcabab"
        System.out.println("朴素法：比较 " + naive.compares() + " 次，下标 " + naive.index()
                + "；KMP：比较 " + kmp.compares() + " 次，下标 " + kmp.index());
        // -> 输出: 朴素法：比较 15 次，下标 2；KMP：比较 12 次，下标 2
        // 最坏情况：文本是一长串 a 加一个 b，模式是一小串 a 加一个 b。朴素法每一轮都比到模式末尾才失配
        String worstText = "a".repeat(1000) + "b";
        String worstPattern = "a".repeat(10) + "b";
        Match worstNaive = naiveSearch(worstText, worstPattern);
        Match worstKmp = kmpSearch(worstText, worstPattern, null);
        System.out.println("最坏情况：文本 = 1000 个 a 加 1 个 b，模式 = 10 个 a 加 1 个 b");
        // -> 输出: 最坏情况：文本 = 1000 个 a 加 1 个 b，模式 = 10 个 a 加 1 个 b
        System.out.println("朴素法比较 " + worstNaive.compares() + " 次，正好是 (n - m + 1) × m = " + (1001 - 11 + 1) * 11
                + "：每轮对齐都比到模式的最后一个字符才失配，然后文本指针退回去重新比");
        // -> 输出: 朴素法比较 10901 次，正好是 (n - m + 1) × m = 10901：每轮对齐都比到模式的最后一个字符才失配，然后文本指针退回去重新比
        System.out.println("KMP 比较 " + worstKmp.compares() + " 次，不到 2n = 2002：j 每轮至多 +1（全程最多涨 n 次），"
                + "每次失配都让 j 下降，所以失配次数不会超过 n");
        // -> 输出: KMP 比较 1991 次，不到 2n = 2002：j 每轮至多 +1（全程最多涨 n 次），每次失配都让 j 下降，所以失配次数不会超过 n
    }

    // ---------------------------------------------------------------- 5. next 数组

    /**
     * 构建 next：next[i] = pattern[0..i] 的“最长相等前后缀”长度（前后缀都不能是整个子串）。
     * 做法是用模式串匹配它自己：i 是“文本”下标，j 是当前最长相等前后缀长度，失配就退到 next[j - 1]。
     * [复杂度] 时间 O(m)，额外空间 O(m)
     */
    static int[] buildNext(String pattern, List<String> jumps) {
        int[] next = new int[pattern.length()];
        int j = 0;
        for (int i = 1; i < pattern.length(); i++) {
            boolean jumped = false;
            int from = j;
            while (j > 0 && pattern.charAt(i) != pattern.charAt(j)) {
                j = next[j - 1];
                jumped = true;
            }
            int landed = j;
            if (pattern.charAt(i) == pattern.charAt(j)) {
                j++;
            }
            next[i] = j;
            if (jumped && jumps != null) {
                String again = j == landed ? "，仍不相等" : "，随后与 pattern[" + landed + "] 相等，j 再 +1";
                jumps.add("i=" + i + ": '" + pattern.charAt(i) + "' 对 pattern[" + from + "]='" + pattern.charAt(from)
                        + "' 失配，j " + from + " → " + landed + again);
            }
        }
        return next;
    }

    static void demoKmpNext() {
        String pattern = "ababcabab";
        List<String> buildJumps = new ArrayList<>();
        int[] next = buildNext(pattern, buildJumps);
        System.out.println("next[i] = pattern[0..i] 的最长相等前后缀长度（前后缀都不能是整个子串）");
        // -> 输出: next[i] = pattern[0..i] 的最长相等前后缀长度（前后缀都不能是整个子串）
        System.out.println("\"" + pattern + "\" 的 next = " + Arrays.toString(next));
        // -> 输出: "ababcabab" 的 next = [0, 0, 1, 2, 0, 1, 2, 3, 4]
        System.out.println("next[3] = " + next[3] + "：abab 开头是 ab、结尾也是 ab，所以失配后能直接退到 j = " + next[3]
                + "，跳过的对齐位置不可能匹配");
        // -> 输出: next[3] = 2：abab 开头是 ab、结尾也是 ab，所以失配后能直接退到 j = 2，跳过的对齐位置不可能匹配
        System.out.println("构建 next 时 j 的回退：" + buildJumps);
        // -> 输出: 构建 next 时 j 的回退：[i=4: 'c' 对 pattern[2]='a' 失配，j 2 → 0，仍不相等]
        String text = "abababcabab";
        List<String> searchJumps = new ArrayList<>();
        Match kmp = kmpSearch(text, pattern, searchJumps);
        System.out.println("在 \"" + text + "\" 里匹配时 j 的回退：" + searchJumps);
        // -> 输出: 在 "abababcabab" 里匹配时 j 的回退：[i=4: 文本 'a' 对 pattern[4]='c' 失配，j 4 → 2，随后与 pattern[2] 相等，j 再 +1]
        System.out.println("跳完之后文本里已匹配的 abab 的后缀 ab 与模式的前缀 ab 对齐，i 不回退，接着比 text[i] 与 pattern[j]；结果下标 "
                + kmp.index());
        // -> 输出: 跳完之后文本里已匹配的 abab 的后缀 ab 与模式的前缀 ab 对齐，i 不回退，接着比 text[i] 与 pattern[j]；结果下标 2
    }

    // ---------------------------------------------------------------- 6. 滚动哈希

    static final long HASH_BASE = 131;
    static final long HASH_MOD = 1_000_000_007L;

    /** 直接算 s[from, from + len) 的哈希：把字符串当成 BASE 进制数，再对 MOD 取模。[复杂度] 时间 O(len) */
    static long polyHash(String s, int from, int len) {
        long h = 0;
        for (int i = from; i < from + len; i++) {
            h = (h * HASH_BASE + s.charAt(i)) % HASH_MOD;
        }
        return h;
    }

    /** Rabin-Karp：窗口每右移一格，用 O(1) 把旧哈希“滚”成新哈希；哈希相同再逐字符确认，返回首次出现的下标。 */
    static int rabinKarp(String text, String pattern) {
        int n = text.length();
        int m = pattern.length();
        if (m == 0) {
            return 0;
        }
        if (m > n) {
            return -1;
        }
        long power = 1; // BASE^(m-1) % MOD：窗口首字符的权重
        for (int i = 1; i < m; i++) {
            power = power * HASH_BASE % HASH_MOD;
        }
        long target = polyHash(pattern, 0, m);
        long h = polyHash(text, 0, m);
        for (int i = 0; i + m <= n; i++) {
            // [语法] regionMatches(本串起点, 另一个串, 另一个串起点, 长度)：逐字符比较一段是否相等
            if (h == target && text.regionMatches(i, pattern, 0, m)) {
                return i;
            }
            if (i + m < n) {
                // 去掉离开窗口的首字符，整体左移一位（乘 BASE），再放进进入窗口的新字符
                h = ((h - text.charAt(i) * power) % HASH_MOD + HASH_MOD) % HASH_MOD;
                h = (h * HASH_BASE + text.charAt(i + m)) % HASH_MOD;
            }
        }
        return -1;
    }

    static void demoRollingHash() {
        String text = "abracadabra";
        int m = 3;
        long first = polyHash(text, 0, m);
        long power = HASH_BASE * HASH_BASE; // m - 1 = 2
        long rolled = ((first - text.charAt(0) * power) % HASH_MOD + HASH_MOD) % HASH_MOD;
        rolled = (rolled * HASH_BASE + text.charAt(m)) % HASH_MOD;
        System.out.println("把字符串当成 131 进制数、再对 1000000007 取模：h = (h × 131 + 字符) 逐位累加");
        // -> 输出: 把字符串当成 131 进制数、再对 1000000007 取模：h = (h × 131 + 字符) 逐位累加
        System.out.println("h(\"abr\") = " + first + "；向右滚动一格：h(\"bra\") = (h − 'a' × 131²) × 131 + 'a' = " + rolled
                + "，直接重算也是 " + polyHash(text, 1, m));
        // -> 输出: h("abr") = 1677569；向右滚动一格：h("bra") = (h − 'a' × 131²) × 131 + 'a' = 1696809，直接重算也是 1696809
        String pattern = "cad";
        System.out.println("Rabin-Karp 在 \"" + text + "\" 里找 \"" + pattern + "\"：" + (text.length() - m + 1)
                + " 个窗口逐个滚动，命中下标 " + rabinKarp(text, pattern));
        // -> 输出: Rabin-Karp 在 "abracadabra" 里找 "cad"：9 个窗口逐个滚动，命中下标 4
        System.out.println("每个窗口只做常数次运算，总时间 O(n + m)；但哈希相同只说明“可能相等”，必须再逐字符确认，否则碰撞会误报");
        // -> 输出: 每个窗口只做常数次运算，总时间 O(n + m)；但哈希相同只说明“可能相等”，必须再逐字符确认，否则碰撞会误报
    }

    // ---------------------------------------------------------------- 7. 回文与 String

    /** 中心扩展求最长回文子串：只在“更长”时更新，所以等长时留下的是最左边那个。[复杂度] 时间 O(n²)，额外空间 O(1) */
    static String longestPalindrome(String s) {
        int start = 0;
        int best = 0;
        for (int center = 0; center < s.length(); center++) {
            int len = Math.max(expand(s, center, center), expand(s, center, center + 1)); // 奇数长度、偶数长度各试一次
            if (len > best) {
                best = len;
                start = center - (len - 1) / 2;
            }
        }
        return s.substring(start, start + best);
    }

    /** 从中心 [lo, hi] 向两边扩展，返回这个中心能撑出的最长回文长度。 */
    static int expand(String s, int lo, int hi) {
        while (lo >= 0 && hi < s.length() && s.charAt(lo) == s.charAt(hi)) {
            lo--;
            hi++;
        }
        return hi - lo - 1;
    }

    static void demoPalindrome() {
        System.out.println("longestPalindrome(\"babad\") = \"" + longestPalindrome("babad") + "\"，longestPalindrome(\"cbbd\") = \""
                + longestPalindrome("cbbd") + "\"，longestPalindrome(\"\") = \"" + longestPalindrome("") + "\"");
        // -> 输出: longestPalindrome("babad") = "bab"，longestPalindrome("cbbd") = "bb"，longestPalindrome("") = ""
        System.out.println("babad 里有 bab 和 aba 两个长度 3 的回文：从左往右试中心、且只在“更长”时更新，留下的就是最左边那个");
        // -> 输出: babad 里有 bab 和 aba 两个长度 3 的回文：从左往右试中心、且只在“更长”时更新，留下的就是最左边那个
        System.out.println("n 个字符有 2n − 1 个回文中心（n 个字符 + n − 1 条缝隙），每个中心最多向外扩 n / 2 步：时间 O(n²)，额外空间 O(1)");
        // -> 输出: n 个字符有 2n − 1 个回文中心（n 个字符 + n − 1 条缝隙），每个中心最多向外扩 n / 2 步：时间 O(n²)，额外空间 O(1)
    }

    static void demoStringMethods() {
        String s = "banana";
        char[] chars = s.toCharArray();
        chars[0] = 'B';
        System.out.println("s = \"banana\"：s.charAt(2) = '" + s.charAt(2) + "'，s.substring(1, 4) = \"" + s.substring(1, 4)
                + "\"（左闭右开），s.indexOf(\"na\") = " + s.indexOf("na") + "，s.indexOf(\"x\") = " + s.indexOf("x"));
        // -> 输出: s = "banana"：s.charAt(2) = 'n'，s.substring(1, 4) = "ana"（左闭右开），s.indexOf("na") = 2，s.indexOf("x") = -1
        System.out.println("toCharArray() 得到的是副本：改成 " + Arrays.toString(chars) + " 后，原串仍是 " + s);
        // -> 输出: toCharArray() 得到的是副本：改成 [B, a, n, a, n, a] 后，原串仍是 banana
        System.out.println("\"apple\".compareTo(\"banana\") = " + "apple".compareTo("banana")
                + "（小于 0：字典序靠前）；比较内容用 equals，不要用 ==");
        // -> 输出: "apple".compareTo("banana") = -1（小于 0：字典序靠前）；比较内容用 equals，不要用 ==
        String a = "ab";
        String b = a;
        a += "c";
        System.out.println("b = a; a += \"c\" 之后：a = \"" + a + "\"，b = \"" + b + "\"（String 不可变，拼接是造了一个新串）");
        // -> 输出: b = a; a += "c" 之后：a = "abc"，b = "ab"（String 不可变，拼接是造了一个新串）
        // 第 k 次拼接要写出 k 个字符（k - 1 个旧字符加 1 个新字符）：n 次下来是 1 + 2 + … + n，平方级
        int n = 10000;
        long copied = (long) n * (n + 1) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append('x');
        }
        System.out.println("循环 " + n + " 次用 += 拼接，累计要写出 " + copied + " 个字符（O(n²)）；StringBuilder 是可扩容数组，"
                + n + " 次 append 总共 O(n)，结果长度 " + sb.length());
        // -> 输出: 循环 10000 次用 += 拼接，累计要写出 50005000 个字符（O(n²)）；StringBuilder 是可扩容数组，10000 次 append 总共 O(n)，结果长度 10000
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     *  1. 字典树：节点 = 孩子数组（或 HashMap）+ 结尾标记；插入、查询都是 O(L)，L 是串长，与单词总数无关。
     *  2. search 要走到头且节点带结尾标记，startsWith 只要走得通；公共前缀只存一份，所以前缀类问题它是首选。
     *  3. KMP：next[i] 是 pattern[0..i] 的最长相等前后缀长度；失配时 j = next[j - 1]，文本指针不回退，总共 O(n + m)。
     *  4. 朴素匹配最坏 O(n·m)：每次失配文本指针都退回去，已经看过的字符要再看一遍。
     *  5. Rabin-Karp：窗口右移一格时用 O(1) 滚动更新哈希；哈希相同只是“可能相等”，必须再逐字符确认。
     *  6. String 不可变：循环里拼接用 StringBuilder；比较内容用 equals，比字典序用 compareTo，取子串是左闭右开。
     *     当问题要在大量候选里“选出一组”时，穷举要靠回溯系统地做 —— 见 lessons/16_greedy_backtracking。
     */
}
