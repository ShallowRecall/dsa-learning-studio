// [练习 16] 贪心与回溯：区间调度、跳跃游戏、子集、N 皇后、括号生成
// 要求：
//   1. int eraseOverlapIntervals(int[][] intervals)：LeetCode 435。intervals[i] = {start, end} 表示半开区间
//      [start, end)（端点相接不算重叠，保证 start < end）。返回最少移除多少个区间后，剩余区间互不重叠。
//      例如 {{1,2},{2,3},{3,4},{1,3}} → 1（移除 [1,3) 即可）。
//   2. boolean canJump(int[] nums)：LeetCode 55。在下标 i 最多可以跳 nums[i] 步（0 到 nums[i] 步都可以），
//      nums.length >= 1，nums[i] >= 0。从下标 0 出发能否到达最后一个下标。
//      例如 {2,3,1,1,4} → true，{3,2,1,0,4} → false。
//   3. List<List<Integer>> subsets(int[] nums)：nums 互不相同且已升序，n = nums.length <= 15。
//      按“二进制计数顺序”返回全部 2^n 个子集：第 0 个是空集；第 mask 个（mask = 1 … 2^n - 1）子集
//      由所有满足“mask 的第 i 位为 1”的 nums[i] 组成（i 从 0 起，指低位）；每个子集内部元素升序。
//      例如 nums = {1,2,3} → [[], [1], [2], [1,2], [3], [1,3], [2,3], [1,2,3]]（不是字典序，也不是回溯序）。
//   4. List<List<String>> solveNQueens(int n)：LeetCode 51，1 <= n <= 9。每个解是一个字符串列表（一行一个字符串，
//      只含 'Q' 和 '.'），无解时返回空列表。各解按“每行皇后所在列下标组成的序列”的字典序升序排列。
//      例如 n = 4 → [".Q..","...Q","Q...","..Q."] 排在 ["..Q.","Q...","...Q",".Q.."] 前面，
//      因为列序列 [1,3,0,2] 小于 [2,0,3,1]。
//   5. List<String> generateParenthesis(int n)：LeetCode 22，0 <= n <= 8。返回 n 对括号能组成的全部合法字符串，
//      按字符串字典序升序排列；n = 0 时返回只含一个空串的列表 [""]。
//      例如 n = 3 → ["((()))", "(()())", "(())()", "()(())", "()()()"]。
// 提示：
//   - 第 1 题：按右端点排序后扫一遍，数最多能保留多少个；答案 = 总数 - 保留数。
//   - 第 2 题：维护能到达的最远下标 far。走到 i 时若 i > far 就返回 false，否则 far = max(far, i + nums[i])。
//   - 第 3 题：外层枚举 mask，内层枚举 i，(mask >> i) & 1 为 1 就把 nums[i] 加进当前子集。
//   - 第 4 题：逐行递归，cols[row] 记录该行皇后的列。每行从左到右试列，解就会自然按列序列的字典序出现。
//   - 第 5 题：回溯时记录已用的左右括号个数。先试加左括号、再试加右括号，结果自然有序（最后统一排序也可以）。
//   - 判题测试在 GreedyBacktrackExerciseTest.java（只读，不要修改）：./jw test 16
import java.util.ArrayList;
import java.util.List;

public class GreedyBacktrackExercise {

    /** 要求 1：最少移除多少个区间，剩余区间互不重叠 */
    public static int eraseOverlapIntervals(int[][] intervals) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 2：从下标 0 出发能否到达最后一个下标 */
    public static boolean canJump(int[] nums) {
        // TODO: 请补全实现
        return false;
    }

    /** 要求 3：按二进制计数顺序返回全部子集 */
    public static List<List<Integer>> subsets(int[] nums) {
        // TODO: 请补全实现
        return new ArrayList<>();
    }

    /** 要求 4：N 皇后的全部解，按列序列的字典序排列 */
    public static List<List<String>> solveNQueens(int n) {
        // TODO: 请补全实现
        return new ArrayList<>();
    }

    /** 要求 5：n 对括号的全部合法组合，按字典序排列 */
    public static List<String> generateParenthesis(int n) {
        // TODO: 请补全实现
        return new ArrayList<>();
    }
}
