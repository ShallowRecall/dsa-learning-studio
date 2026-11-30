import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.range;
import static dsa.Test.test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 第 16 课判题测试：运行方式 ./jw test 16（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 canJump(...)，不用每次加 GreedyBacktrackExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class GreedyBacktrackExerciseTest extends GreedyBacktrackExercise {

    public static void main(String[] args) {
        test("eraseOverlapIntervals：常规输入与互不重叠", () -> {
            assertEquals(1, eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}})); // 移除 [1,3)
            assertEquals(0, eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}})); // 端点相接不算重叠
            assertEquals(0, eraseOverlapIntervals(new int[][]{{0, 10}, {10, 20}, {20, 30}}));
            assertEquals(0, eraseOverlapIntervals(new int[][]{{5, 6}}));
            assertEquals(1, eraseOverlapIntervals(new int[][]{{1, 10}, {2, 3}, {4, 5}, {6, 7}})); // 移除最长的 [1,10)
        });

        test("eraseOverlapIntervals：全部重叠、嵌套与空数组", () -> {
            assertEquals(2, eraseOverlapIntervals(new int[][]{{1, 2}, {1, 2}, {1, 2}})); // 只能留一个
            assertEquals(0, eraseOverlapIntervals(new int[][]{}));
            assertEquals(2, eraseOverlapIntervals(new int[][]{{1, 100}, {11, 22}, {1, 11}, {2, 12}})); // 留 [1,11) 和 [11,22)
            assertEquals(1, eraseOverlapIntervals(new int[][]{{1, 3}, {2, 3}, {3, 4}})); // 两个区间右端点相同
            assertEquals(3, eraseOverlapIntervals(new int[][]{{1, 5}, {2, 6}, {3, 7}, {4, 8}}));
        });

        test("canJump：能到与不能到", () -> {
            assertTrue(canJump(new int[]{2, 3, 1, 1, 4}));
            assertFalse(canJump(new int[]{3, 2, 1, 0, 4})); // 下标 3 是 0，越不过去
            assertTrue(canJump(new int[]{2, 0})); // 一步跳过那个 0
            assertTrue(canJump(new int[]{2, 0, 0}));
            assertFalse(canJump(new int[]{1, 0, 0}));
            assertFalse(canJump(new int[]{1, 1, 0, 1}));
        });

        test("canJump：单元素与较长的数组", () -> {
            assertTrue(canJump(new int[]{0})); // 只有一个元素：已经在终点
            assertTrue(canJump(new int[]{5, 0, 0, 0, 0, 0}));
            assertFalse(canJump(new int[]{1, 2, 3, 0, 0, 0, 0})); // 最远到下标 5
            int[] gap = new int[20001];
            java.util.Arrays.fill(gap, 1);
            gap[9999] = 2;
            gap[10000] = 0; // 靠下标 9999 的那一步跨过去
            assertTrue(canJump(gap));
            gap[9999] = 1; // 跨不过去了
            assertFalse(canJump(gap));
        });

        test("subsets：二进制计数顺序", () -> {
            assertEquals(List.of(List.of(), List.of(1), List.of(2), List.of(1, 2), List.of(3), List.of(1, 3),
                    List.of(2, 3), List.of(1, 2, 3)), subsets(new int[]{1, 2, 3}));
            assertEquals(List.of(List.of()), subsets(new int[]{})); // 只有空集
            assertEquals(List.of(List.of(), List.of(7)), subsets(new int[]{7}));
            assertEquals(List.of(List.of(), List.of(5), List.of(9), List.of(5, 9)), subsets(new int[]{5, 9}));
        });

        test("subsets：n = 15 时共 32768 个，顺序与内容都对", () -> {
            int[] nums = range(1, 15); // 15 个元素：[1, 2, …, 15]
            List<List<Integer>> all = subsets(nums);
            assertEquals(1 << 15, all.size());
            assertEquals(List.of(), all.get(0));
            assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15), all.get((1 << 15) - 1));
            assertEquals(List.of(1, 3), all.get(0b101)); // 第 0、2 位为 1
            assertEquals(List.of(5), all.get(0b10000));
            assertEquals(List.of(1, 3, 5, 7, 9, 11, 13, 15), all.get(0b0101010101010101));
            for (int mask = 0; mask < all.size(); mask++) {
                List<Integer> subset = all.get(mask);
                assertEquals(Integer.bitCount(mask), subset.size()); // 每个子集的元素个数 = mask 里 1 的个数
                for (int k = 0; k < subset.size(); k++) {
                    assertTrue(subset.get(k) > (k == 0 ? 0 : subset.get(k - 1))); // 子集内部升序
                    assertEquals(1, (mask >> (subset.get(k) - 1)) & 1); // 元素 nums[i] 出现，当且仅当第 i 位为 1
                }
            }
        });

        test("solveNQueens：n = 1 到 4", () -> {
            assertEquals(List.of(List.of("Q")), solveNQueens(1));
            assertEquals(List.of(), solveNQueens(2)); // 2 皇后、3 皇后无解
            assertEquals(List.of(), solveNQueens(3));
            assertEquals(List.of(
                    List.of(".Q..", "...Q", "Q...", "..Q."), // 列序列 1,3,0,2
                    List.of("..Q.", "Q...", "...Q", ".Q..")), solveNQueens(4)); // 列序列 2,0,3,1
        });

        test("solveNQueens：n = 5 到 9 的解的个数、合法性与顺序", () -> {
            int[] expectedCounts = {0, 0, 0, 0, 0, 10, 4, 40, 92, 352};
            for (int n = 5; n <= 9; n++) {
                List<List<String>> boards = solveNQueens(n);
                assertEquals(expectedCounts[n], boards.size());
                Set<List<String>> distinct = new HashSet<>(boards);
                assertEquals(boards.size(), distinct.size()); // 没有重复的解
                List<List<Integer>> sequences = new ArrayList<>();
                for (List<String> board : boards) {
                    assertTrue(isBoardValid(board));
                    sequences.add(columnSequence(board));
                }
                assertTrue(isAscending(sequences)); // 按列序列的字典序严格升序
            }
            assertEquals(List.of("Q....", "..Q..", "....Q", ".Q...", "...Q."), solveNQueens(5).get(0)); // 列序列 0,2,4,1,3
            assertEquals(List.of("....Q", "..Q..", "Q....", "...Q.", ".Q..."), solveNQueens(5).get(9)); // 列序列 4,2,0,3,1
        });

        test("generateParenthesis：n = 0 到 3 的完整结果", () -> {
            assertEquals(List.of(""), generateParenthesis(0)); // 一个空串，不是空列表
            assertEquals(List.of("()"), generateParenthesis(1));
            assertEquals(List.of("(())", "()()"), generateParenthesis(2));
            assertEquals(List.of("((()))", "(()())", "(())()", "()(())", "()()()"), generateParenthesis(3));
        });

        test("generateParenthesis：n = 4 到 8 的个数、合法性与顺序", () -> {
            int[] expectedCounts = {0, 1, 2, 5, 14, 42, 132, 429, 1430}; // 卡特兰数
            for (int n = 4; n <= 8; n++) {
                List<String> all = generateParenthesis(n);
                assertEquals(expectedCounts[n], all.size());
                assertEquals(new HashSet<>(all).size(), all.size()); // 没有重复
                List<String> sorted = new ArrayList<>(all);
                Collections.sort(sorted);
                assertEquals(sorted, all); // 字典序升序
                for (String s : all) {
                    assertTrue(isBalanced(s, n));
                }
            }
            assertEquals("(((())))", generateParenthesis(4).get(0));
            assertEquals("()()()()", generateParenthesis(4).get(13));
        });

        done();
    }

    /** 棋盘是 n 行、每行 n 个字符且恰有一个 Q，并且任意两个皇后不同列、不同斜线。 */
    private static boolean isBoardValid(List<String> board) {
        int n = board.size();
        for (int r = 0; r < n; r++) {
            if (board.get(r).length() != n || countQueens(board.get(r)) != 1) {
                return false;
            }
            for (int other = 0; other < r; other++) {
                int diff = Math.abs(board.get(r).indexOf('Q') - board.get(other).indexOf('Q'));
                if (diff == 0 || diff == r - other) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int countQueens(String row) {
        int count = 0;
        for (int i = 0; i < row.length(); i++) {
            if (row.charAt(i) == 'Q') {
                count++;
            }
        }
        return count;
    }

    /** 每行皇后所在的列下标组成的序列，例如 [1, 3, 0, 2]。 */
    private static List<Integer> columnSequence(List<String> board) {
        List<Integer> columns = new ArrayList<>();
        for (String row : board) {
            columns.add(row.indexOf('Q'));
        }
        return columns;
    }

    /** 按字典序逐个比较相邻两个等长序列，确认严格递增（List 本身不是 Comparable，所以自己比）。 */
    private static boolean isAscending(List<List<Integer>> sequences) {
        for (int k = 1; k < sequences.size(); k++) {
            List<Integer> a = sequences.get(k - 1);
            List<Integer> b = sequences.get(k);
            int cmp = 0;
            for (int i = 0; i < a.size() && cmp == 0; i++) {
                cmp = Integer.compare(a.get(i), b.get(i));
            }
            if (cmp >= 0) {
                return false;
            }
        }
        return true;
    }

    /** 长度为 2n、只含括号，且任意前缀里右括号都不多于左括号。 */
    private static boolean isBalanced(String s, int n) {
        if (s.length() != 2 * n) {
            return false;
        }
        int open = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') {
                open++;
            } else if (c == ')') {
                open--;
                if (open < 0) {
                    return false;
                }
            } else {
                return false;
            }
        }
        return open == 0;
    }
}
