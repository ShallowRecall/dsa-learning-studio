import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.fail;
import static dsa.Test.test;

/** 第 15 课判题测试：运行方式 ./jw test 15（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 strStr(...)、new Trie()，不用每次加 TrieExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class TrieExerciseTest extends TrieExercise {

    public static void main(String[] args) {
        test("Trie：插入后能查到完整单词，前缀不算单词", () -> {
            Trie trie = new Trie();
            trie.insert("apple");
            trie.insert("app");
            assertTrue(trie.search("apple")); // 插入过的完整单词
            assertTrue(trie.search("app"));
            assertFalse(trie.search("ap")); // 走得到，但节点上没有结尾标记
            assertFalse(trie.search("appl")); // 同上
            assertFalse(trie.search("applepie")); // 走到一半没有路
            assertTrue(trie.startsWith("ap")); // 是某个单词的前缀即可
            assertTrue(trie.startsWith("apple"));
            assertFalse(trie.startsWith("b")); // 没有任何单词以 b 开头
        });

        test("Trie：空串的约定，以及一个单词是另一个的前缀", () -> {
            Trie trie = new Trie();
            assertTrue(trie.search("")); // 题目约定：空串视为已存在的单词
            assertTrue(trie.startsWith("")); // 题目约定：空前缀
            assertFalse(trie.search("a"));
            trie.insert("ab");
            assertTrue(trie.search("ab"));
            assertFalse(trie.search("a")); // a 只是 ab 的前缀，还没有插入过
            assertTrue(trie.startsWith("a"));
            trie.insert("a"); // 在“内部节点”上插入更短的单词，不能破坏原来的结果
            assertTrue(trie.search("a"));
            assertTrue(trie.search("ab"));
        });

        test("Trie：重复插入不改变结果，多个单词共用前缀", () -> {
            Trie trie = new Trie();
            for (int round = 0; round < 2; round++) {
                for (String word : new String[]{"car", "cat", "cart", "dog"}) {
                    trie.insert(word);
                }
            }
            assertTrue(trie.search("car"));
            assertTrue(trie.search("cat"));
            assertTrue(trie.search("cart"));
            assertTrue(trie.search("dog"));
            assertFalse(trie.search("ca"));
            assertFalse(trie.search("carpet"));
            assertFalse(trie.search("do"));
            assertTrue(trie.startsWith("ca"));
            assertTrue(trie.startsWith("cart"));
            assertTrue(trie.startsWith("d"));
            assertFalse(trie.startsWith("cot")); // c 下只有 a，没有 o
            assertFalse(trie.startsWith("e"));
        });

        test("Trie：孩子用长度 26 的数组存，不能用 HashMap", () -> {
            assertEquals(26, new Trie.Node().children.length);
            for (Class<?> type : new Class<?>[]{Trie.class, Trie.Node.class}) {
                for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                    if (java.util.Map.class.isAssignableFrom(field.getType())) {
                        fail("本课要求用长度 26 的数组存孩子，不希望出现 Map 类型的字段：" + field);
                    }
                }
            }
        });

        test("buildNext：常规模式串", () -> {
            assertEquals(new int[]{0, 0, 1, 2, 0, 1, 2, 3, 4}, buildNext("ababcabab"));
            assertEquals(new int[]{0, 1, 0, 1, 2, 2, 3}, buildNext("aabaaab")); // i = 5 时回退一次才得到 2
            assertEquals(new int[]{0, 0, 0, 0}, buildNext("abcd")); // 没有重复字符，全是 0
            assertEquals(new int[]{0}, buildNext("a"));
            assertEquals(new int[]{}, buildNext("")); // 长度为 0 的数组
        });

        test("buildNext：重复字符很多的情况", () -> {
            assertEquals(new int[]{0, 1, 2, 3}, buildNext("aaaa")); // 每多一个 a，最长相等前后缀就长 1
            assertEquals(new int[]{0, 0, 1, 2}, buildNext("abab")); // abab 的最长相等前后缀是 ab
            assertEquals(new int[]{0, 0, 0, 1, 2, 1, 2, 3}, buildNext("abcababc"));
            assertEquals(new int[]{0, 0}, buildNext("ab"));
        });

        test("strStr：能找到与找不到", () -> {
            assertEquals(2, strStr("hello", "ll"));
            assertEquals(-1, strStr("aaaaa", "bba"));
            assertEquals(4, strStr("mississippi", "issip")); // 下标 1 的 issis 不是答案，要继续往后找
            assertEquals(4, strStr("aabaaabaaac", "aabaaac"));
            assertEquals(2, strStr("abc", "c"));
            assertEquals(0, strStr("abc", "abc"));
            assertEquals(-1, strStr("abc", "abcd")); // 模式串比文本长
        });

        test("strStr：空模式串与单字符", () -> {
            assertEquals(0, strStr("abc", "")); // 空模式串约定出现在下标 0
            assertEquals(0, strStr("", ""));
            assertEquals(-1, strStr("", "a"));
            assertEquals(0, strStr("a", "a"));
            assertEquals(0, strStr("aaa", "a")); // 返回第一次出现
            assertEquals(-1, strStr("a", "aa"));
        });

        test("longestCommonPrefix：常规与没有公共前缀", () -> {
            assertEquals("fl", longestCommonPrefix(new String[]{"flower", "flow", "flight"}));
            assertEquals("", longestCommonPrefix(new String[]{"dog", "racecar", "car"}));
            assertEquals("abc", longestCommonPrefix(new String[]{"abc"})); // 只有一个串：答案就是它本身
            assertEquals("a", longestCommonPrefix(new String[]{"a", "a"}));
        });

        test("longestCommonPrefix：空数组与空串", () -> {
            assertEquals("", longestCommonPrefix(new String[]{}));
            assertEquals("", longestCommonPrefix(new String[]{""}));
            assertEquals("", longestCommonPrefix(new String[]{"", "abc"})); // 空串没有公共部分
            assertEquals("ab", longestCommonPrefix(new String[]{"ab", "abc", "abcd"}));
            assertEquals("", longestCommonPrefix(new String[]{"abc", "xyz"}));
            assertEquals("aa", longestCommonPrefix(new String[]{"aa", "aaa"}));
        });

        test("longestPalindrome：奇偶长度，等长时取最左边", () -> {
            assertEquals("bab", longestPalindrome("babad")); // bab 与 aba 等长，取靠左的 bab
            assertEquals("bb", longestPalindrome("cbbd")); // 偶数长度：中心是两个 b 之间的缝隙
            assertEquals("aca", longestPalindrome("aacabdkacaa")); // 不是 "aa"：长度 3 的回文更长
            assertEquals("a", longestPalindrome("abcda")); // 全是长度 1，取最左边的字符
            assertEquals("a", longestPalindrome("a"));
            assertEquals("a", longestPalindrome("ac"));
            assertEquals("", longestPalindrome(""));
        });

        test("longestPalindrome：较长的回文与较大的输入", () -> {
            assertEquals("geeksskeeg", longestPalindrome("forgeeksskeegfor"));
            // 奇数长度的交替串本身就是回文：去掉末尾的 b，剩下 1999 个字符整体是回文
            assertEquals("ab".repeat(999) + "a", longestPalindrome("ab".repeat(1000)));
            String even = "ab".repeat(500) + "c" + "ba".repeat(500); // 整串就是回文，长度 2001
            assertEquals(even, longestPalindrome(even));
        });

        done();
    }
}
