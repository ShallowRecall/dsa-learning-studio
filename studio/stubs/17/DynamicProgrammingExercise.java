// [练习 17] 动态规划：爬楼梯、打家劫舍、0-1 背包、最长递增子序列、编辑距离
// 要求：
//   1. int climbStairs(int n)：0 <= n <= 45。每次爬 1 阶或 2 阶，爬到第 n 阶有多少种走法。
//      约定 f(0) = 1、f(1) = 1、f(n) = f(n-1) + f(n-2)。例如 climbStairs(3) = 3，climbStairs(45) = 1836311903（没有超过 int）。
//   2. int rob(int[] nums)：LeetCode 198。nums[i] 是第 i 家屋子的现金（非负）；不能偷相邻的两家，返回能偷到的最大金额；
//      nums 为空数组时返回 0。例如 {2, 7, 9, 3, 1} → 12（偷下标 0、2、4）。
//   3. int knapsack(int[] weights, int[] values, int capacity)：0-1 背包。weights.length == values.length（可以为 0），
//      capacity >= 0；每件物品至多选一次，求总重量不超过 capacity 时的最大总价值。
//      例如 weights = {1, 3, 4}、values = {15, 20, 30}、capacity = 4 → 35（选第 0、1 件；不能把第 0 件选四次）。
//   4. int lengthOfLIS(int[] nums)：最长“严格递增”子序列的长度（子序列不要求连续，但下标必须递增，相邻元素不能相等）。
//      nums 为空数组时返回 0。例如 {10, 9, 2, 5, 3, 7, 101, 18} → 4（如 2、3、7、18），{7, 7, 7} → 1。
//   5. int minDistance(String word1, String word2)：LeetCode 72 编辑距离。把 word1 变成 word2 至少需要几步，
//      每一步可以插入、删除或替换一个字符。例如 ("horse", "ros") → 3，("intention", "execution") → 5，("", "abc") → 3。
// 提示：
//   - 第 1、2 题：一维递推，只依赖前两项，可以用滚动变量把空间降到 O(1)。
//   - 第 3 题：一维滚动数组 dp[c]；每件物品处理时容量 c 必须从大到小遍历（从小到大就变成完全背包了）。
//   - 第 4 题：O(n²) 的 dp[i] 就能通过（dp[i] = 以 nums[i] 结尾的最长长度，答案是最大值）；
//     想练习 O(n log n) 就维护 tails 数组，对每个数二分找第一个不小于它的位置替换。
//   - 第 5 题：dp[i][j] 表示 word1 的前 i 个字符变成 word2 的前 j 个字符的最少步数；
//     第 0 行是 0 到 n，第 0 列是 0 到 m；字符相等取左上角，否则取上、左、左上三者的最小值再加 1。
//   - 判题测试在 DynamicProgrammingExerciseTest.java（只读，不要修改）：./jw test 17
public class DynamicProgrammingExercise {

    /** 要求 1：爬到第 n 阶的走法数，f(0) = f(1) = 1 */
    public static int climbStairs(int n) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 2：不能偷相邻两家，求最大金额 */
    public static int rob(int[] nums) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 3：0-1 背包，每件物品至多选一次 */
    public static int knapsack(int[] weights, int[] values, int capacity) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 4：最长严格递增子序列的长度 */
    public static int lengthOfLIS(int[] nums) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 5：编辑距离（插入、删除、替换各算一步） */
    public static int minDistance(String word1, String word2) {
        // TODO: 请补全实现
        return 0;
    }
}
