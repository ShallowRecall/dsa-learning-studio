// [练习 15] Trie 与字符串匹配：字典树、KMP、最长公共前缀、最长回文子串
// 要求：
//   1. 嵌套类 Trie：数组版字典树，单词只含小写字母 a–z。
//      - void insert(String word)：插入一个单词；重复插入同一个单词不改变树。
//      - boolean search(String word)：当且仅当 word 是插入过的完整单词时返回 true（是别的单词的前缀不算）。
//      - boolean startsWith(String prefix)：当且仅当存在插入过的单词以 prefix 开头时返回 true。
//      - 约定：search("") 与 startsWith("") 都返回 true（空串视为已存在的单词和前缀）。
//      - 必须用长度 26 的子节点数组（已给出的 Node.children），不要改成 HashMap。
//   2. int[] buildNext(String pattern)：KMP 的 next 数组，长度等于 pattern.length()；next[0] = 0；
//      next[i] 定义为“pattern[0..i] 的最长相等前后缀长度”（前后缀都不能是整个子串）。空串返回长度为 0 的数组。
//      例如 buildNext("ababcabab") = [0, 0, 1, 2, 0, 1, 2, 3, 4]，buildNext("aaaa") = [0, 1, 2, 3]。
//   3. int strStr(String haystack, String needle)：用 KMP 返回 needle 在 haystack 中第一次出现的下标，
//      不存在返回 -1；needle 为空串返回 0。例如 strStr("hello", "ll") = 2，strStr("aaaaa", "bba") = -1。
//   4. String longestCommonPrefix(String[] strs)：所有字符串的最长公共前缀；
//      strs 为空数组、或含有空串、或没有公共前缀时返回 ""。
//      例如 longestCommonPrefix(["flower", "flow", "flight"]) = "fl"。
//   5. String longestPalindrome(String s)：用中心扩展求最长回文子串；s 为空串返回 ""；
//      有多个等长的最长回文子串时，返回最左边那个。例如 longestPalindrome("babad") = "bab"（不是 "aba"）。
// 提示：
//   - 第 1 题：search 要走到头且结尾节点带 isEnd；startsWith 只要走得通。
//   - 第 2 题：用模式串匹配它自己。i 从 1 开始，j 是当前最长相等前后缀长度；
//     pattern[i] 与 pattern[j] 失配时 j = next[j - 1]，相等时 j 加 1，最后 next[i] = j。
//   - 第 3 题：先 buildNext(needle)，文本指针 i 只增不减，失配时 j = next[j - 1]；j 等于模式串长度时匹配成功。
//   - 第 4 题：拿第 0 个串当基准逐个比较，也可以按下标逐列比较。
//   - 第 5 题：共有 2n - 1 个中心（n 个字符、n - 1 条缝隙），只在“更长”时才更新答案。
//   - 判题测试在 TrieExerciseTest.java（只读，不要修改）：./jw test 15
public class TrieExercise {

    /** 要求 1：数组版字典树 */
    public static class Trie {
        /** 节点定义已给出，不要改：children[c - 'a'] 是字符 c 对应的孩子，isEnd 表示有单词在这里结束。 */
        public static class Node {
            Node[] children = new Node[26];
            boolean isEnd;
        }

        /** 根节点已给出，不要改。 */
        private final Node root = new Node();

        public void insert(String word) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 15-1: insert");
        }

        public boolean search(String word) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 15-1: search");
        }

        public boolean startsWith(String prefix) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 15-1: startsWith");
        }
    }

    /** 要求 2：KMP 的 next 数组，next[i] = pattern[0..i] 的最长相等前后缀长度 */
    public static int[] buildNext(String pattern) {
        // TODO: 请补全实现
        return new int[pattern.length()];
    }

    /** 要求 3：用 KMP 找 needle 第一次出现的下标，不存在返回 -1 */
    public static int strStr(String haystack, String needle) {
        // TODO: 请补全实现
        return -1;
    }

    /** 要求 4：最长公共前缀，没有则返回空串 */
    public static String longestCommonPrefix(String[] strs) {
        // TODO: 请补全实现
        return "";
    }

    /** 要求 5：中心扩展求最长回文子串，等长时取最左边 */
    public static String longestPalindrome(String s) {
        // TODO: 请补全实现
        return "";
    }
}
