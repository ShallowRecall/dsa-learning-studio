// ============================================================================
// 第 17 课：动态规划 —— 背包与 LCS
// ============================================================================
// 学习目标：
//   1. 看清朴素递归为什么会指数爆炸（重叠子问题），并会用记忆化、递推、滚动变量三步把它优化掉
//   2. 会用“五步法”（状态定义、转移方程、初始化、遍历顺序、答案在哪）分析一道动态规划题
//   3. 手推 0-1 背包的二维表与一维滚动数组，说清容量为什么必须从大到小遍历
//   4. 会写 LCS、编辑距离这两道二维 DP，理解 LIS 的 O(n²) 与 O(n log n) 两种解法
//   5. 知道状态压缩是什么，分清贪心与动态规划、记忆化与递推各自适合什么场景
//
// 运行方式：
//   ./jw run 17          （等价于 java -ea lessons/17_dynamic_programming/DynamicProgrammingDemo.java）
//   ./jw bench 17        基准计时：fib 的三种写法与 0-1 背包随规模增长的耗时
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class DynamicProgrammingDemo {

    public static void main(String[] args) {
        // bench 是独立入口：计时结果与机器有关，不参与输出比对（见文件末尾的 bench()）
        if (args.length > 0 && args[0].equals("bench")) {
            bench();
            return;
        }

        System.out.println("\n=== 1. 从递归到动态规划：重叠子问题 ===");
        // -> 输出: === 1. 从递归到动态规划：重叠子问题 ===
        demoClimb();

        System.out.println("\n=== 2. 五步法：打家劫舍、最大子数组和、不同路径 ===");
        // -> 输出: === 2. 五步法：打家劫舍、最大子数组和、不同路径 ===
        demoFiveSteps();

        System.out.println("\n=== 3. 0-1 背包：二维表 → 一维滚动数组 ===");
        // -> 输出: === 3. 0-1 背包：二维表 → 一维滚动数组 ===
        demoKnapsack();

        System.out.println("\n=== 4. LCS、编辑距离与 LIS ===");
        // -> 输出: === 4. LCS、编辑距离与 LIS ===
        demoLcsAndLis();

        System.out.println("\n=== 5. 状态压缩、贪心与 DP、记忆化与递推 ===");
        // -> 输出: === 5. 状态压缩、贪心与 DP、记忆化与递推 ===
        demoTradeoffs();
    }

    // ---------------------------------------------------------------- 1. 爬楼梯

    static long calls; // 给递归函数计数用

    /** 朴素递归：climb(n) 会再调用 climb(n-1) 与 climb(n-2)，同一个 n 被反复计算。[复杂度] 时间 O(2^n)，额外空间 O(n)（调用栈） */
    static long climbNaive(int n) {
        calls++;
        if (n <= 1) {
            return 1;
        }
        return climbNaive(n - 1) + climbNaive(n - 2);
    }

    /** 记忆化搜索：算过的 n 存进 memo，下次直接取；calls 只在“真正计算”时 +1。[复杂度] 时间 O(n)，额外空间 O(n) */
    static long climbMemo(int n, long[] memo) {
        if (n <= 1) {
            return 1;
        }
        if (memo[n] != 0) {
            return memo[n]; // 命中：不重复计算
        }
        calls++;
        memo[n] = climbMemo(n - 1, memo) + climbMemo(n - 2, memo);
        return memo[n];
    }

    /** 递推：从小到大填表，表就是答案本身。[复杂度] 时间 O(n)，额外空间 O(n) */
    static long[] climbTable(int n) {
        long[] f = new long[n + 1];
        f[0] = 1;
        f[1] = 1;
        for (int i = 2; i <= n; i++) {
            f[i] = f[i - 1] + f[i - 2];
        }
        return f;
    }

    /** 滚动变量：f(n) 只依赖前两项，留两个变量就够。[复杂度] 时间 O(n)，额外空间 O(1) */
    static long climbRolling(int n) {
        long prev = 1; // f(0)
        long cur = 1; // f(1)
        for (int i = 2; i <= n; i++) {
            long next = prev + cur;
            prev = cur;
            cur = next;
        }
        return cur;
    }

    static void demoClimb() {
        System.out.println("爬楼梯：每次爬 1 阶或 2 阶，f(n) = f(n-1) + f(n-2)，f(0) = f(1) = 1");
        // -> 输出: 爬楼梯：每次爬 1 阶或 2 阶，f(n) = f(n-1) + f(n-2)，f(0) = f(1) = 1
        System.out.printf("%5s %13s %15s %10s%n", "n", "naive-calls", "memo-computed", "loop-adds");
        // -> 输出:     n   naive-calls   memo-computed  loop-adds
        for (int n : new int[]{10, 20, 30}) {
            calls = 0;
            long naive = climbNaive(n);
            long naiveCalls = calls;
            calls = 0;
            long memo = climbMemo(n, new long[n + 1]);
            long memoComputed = calls;
            long loop = climbTable(n)[n];
            if (naive != memo || memo != loop || loop != climbRolling(n)) {
                throw new IllegalStateException("四种写法的结果不一致");
            }
            System.out.printf("%5d %13d %15d %10d   四种写法都得到 %d%n", n, naiveCalls, memoComputed, n - 1, naive);
            // -> 输出:    10           177               9          9   四种写法都得到 89
            // -> 输出:    20         21891              19         19   四种写法都得到 10946
            // -> 输出:    30       2692537              29         29   四种写法都得到 1346269
        }
        System.out.println("朴素递归把同一个 n 算了又算（重叠子问题）：n 每加 10，调用次数涨 100 多倍");
        // -> 输出: 朴素递归把同一个 n 算了又算（重叠子问题）：n 每加 10，调用次数涨 100 多倍
        System.out.println("递推表 f[0..10] = " + Arrays.toString(climbTable(10)));
        // -> 输出: 递推表 f[0..10] = [1, 1, 2, 3, 5, 8, 13, 21, 34, 55, 89]
        System.out.println("f(n) 只依赖更小的 f（最优子结构），所以能从小到大递推；只依赖前两项，所以还能用滚动变量把空间降到 O(1)");
        // -> 输出: f(n) 只依赖更小的 f（最优子结构），所以能从小到大递推；只依赖前两项，所以还能用滚动变量把空间降到 O(1)
    }

    // ---------------------------------------------------------------- 2. 五步法

    /** 打家劫舍：dp[i] = 偷到第 i 家为止的最大金额 = max(不偷这家 dp[i-1], 偷这家 dp[i-2] + nums[i])。[复杂度] 时间 O(n)，额外空间 O(n) */
    static long[] robTable(int[] nums) {
        long[] dp = new long[nums.length];
        for (int i = 0; i < nums.length; i++) {
            long take = nums[i] + (i >= 2 ? dp[i - 2] : 0);
            long skip = i >= 1 ? dp[i - 1] : 0;
            dp[i] = Math.max(take, skip);
        }
        return dp;
    }

    /** Kadane：dp[i] = 以 nums[i] 结尾的最大子数组和 = max(nums[i], dp[i-1] + nums[i])。[复杂度] 时间 O(n)，额外空间 O(n) */
    static long[] maxSubarrayTable(int[] nums) {
        long[] dp = new long[nums.length];
        dp[0] = nums[0];
        for (int i = 1; i < nums.length; i++) {
            dp[i] = Math.max(nums[i], dp[i - 1] + nums[i]); // 要么接上前面的那段，要么从自己重新开始
        }
        return dp;
    }

    /** 不同路径：dp[i][j] = 从左上角走到 (i, j) 的走法数 = dp[i-1][j] + dp[i][j-1]，第一行与第一列全是 1。[复杂度] 时间 O(m·n)，额外空间 O(m·n) */
    static long[][] uniquePathsTable(int rows, int cols) {
        long[][] dp = new long[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                dp[i][j] = (i == 0 || j == 0) ? 1 : dp[i - 1][j] + dp[i][j - 1];
            }
        }
        return dp;
    }

    static long max(long[] a) {
        long result = a[0];
        for (long x : a) {
            result = Math.max(result, x);
        }
        return result;
    }

    static int max(int[] a) {
        int result = a[0];
        for (int x : a) {
            result = Math.max(result, x);
        }
        return result;
    }

    static void demoFiveSteps() {
        System.out.println("五步法：① 状态定义 ② 转移方程 ③ 初始化 ④ 遍历顺序 ⑤ 答案在哪");
        // -> 输出: 五步法：① 状态定义 ② 转移方程 ③ 初始化 ④ 遍历顺序 ⑤ 答案在哪
        int[] houses = {2, 7, 9, 3, 1};
        long[] rob = robTable(houses);
        System.out.println("打家劫舍 " + Arrays.toString(houses) + "：dp[i] = 偷到第 i 家为止的最大金额 = max(dp[i-1], dp[i-2] + nums[i])，初值 dp[0] = nums[0]");
        // -> 输出: 打家劫舍 [2, 7, 9, 3, 1]：dp[i] = 偷到第 i 家为止的最大金额 = max(dp[i-1], dp[i-2] + nums[i])，初值 dp[0] = nums[0]
        System.out.println("  dp = " + Arrays.toString(rob) + " → 答案在最后一格 " + rob[rob.length - 1] + "（偷下标 0、2、4：2 + 9 + 1）");
        // -> 输出:   dp = [2, 7, 11, 11, 12] → 答案在最后一格 12（偷下标 0、2、4：2 + 9 + 1）
        int[] sub = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        long[] kadane = maxSubarrayTable(sub);
        System.out.println("最大子数组和 " + Arrays.toString(sub) + "：dp[i] = 以 i 结尾的最大子数组和 = max(nums[i], dp[i-1] + nums[i])，初值 dp[0] = nums[0]");
        // -> 输出: 最大子数组和 [-2, 1, -3, 4, -1, 2, 1, -5, 4]：dp[i] = 以 i 结尾的最大子数组和 = max(nums[i], dp[i-1] + nums[i])，初值 dp[0] = nums[0]
        System.out.println("  dp = " + Arrays.toString(kadane) + " → 答案是 dp 里的最大值 " + max(kadane) + "（不是最后一格），对应子数组 [4, -1, 2, 1]");
        // -> 输出:   dp = [-2, 1, -2, 4, 3, 5, 6, 1, 5] → 答案是 dp 里的最大值 6（不是最后一格），对应子数组 [4, -1, 2, 1]
        long[][] paths = uniquePathsTable(3, 7);
        System.out.println("不同路径（3 行 7 列）：dp[i][j] = dp[i-1][j] + dp[i][j-1]，第一行与第一列初始化为 1");
        // -> 输出: 不同路径（3 行 7 列）：dp[i][j] = dp[i-1][j] + dp[i][j-1]，第一行与第一列初始化为 1
        for (long[] row : paths) {
            System.out.println("  " + Arrays.toString(row));
            // -> 输出:   [1, 1, 1, 1, 1, 1, 1]
            // -> 输出:   [1, 2, 3, 4, 5, 6, 7]
            // -> 输出:   [1, 3, 6, 10, 15, 21, 28]
        }
        System.out.println("  答案在右下角 " + paths[2][6] + "；每个格子依赖上方与左方，所以要从上到下、从左到右填：遍历顺序由依赖方向决定");
        // -> 输出:   答案在右下角 28；每个格子依赖上方与左方，所以要从上到下、从左到右填：遍历顺序由依赖方向决定
    }

    // ---------------------------------------------------------------- 3. 0-1 背包

    /** 把一行数字排成等宽的格子（纯 ASCII，保证列对齐）。 */
    static String cells(long[] a) {
        StringBuilder sb = new StringBuilder();
        for (long x : a) {
            sb.append(String.format("%5d", x));
        }
        return sb.toString();
    }

    /** 0-1 背包二维表：dp[i][c] = 只考虑前 i 件物品、容量为 c 时的最大价值。[复杂度] 时间 O(n·C)，额外空间 O(n·C) */
    static long[][] knapsackTable(int[] weights, int[] values, int capacity) {
        long[][] dp = new long[weights.length + 1][capacity + 1];
        for (int i = 1; i <= weights.length; i++) {
            for (int c = 0; c <= capacity; c++) {
                dp[i][c] = dp[i - 1][c]; // 不放第 i 件
                if (c >= weights[i - 1]) {
                    dp[i][c] = Math.max(dp[i][c], dp[i - 1][c - weights[i - 1]] + values[i - 1]); // 放第 i 件
                }
            }
        }
        return dp;
    }

    /**
     * 一维滚动数组：每处理完一件物品就记一次快照。zeroOne = true 是 0-1 背包（容量从大到小），false 是完全背包（从小到大）。
     * [复杂度] 时间 O(n·C)，额外空间 O(C)
     */
    static List<long[]> rollingSteps(int[] weights, int[] values, int capacity, boolean zeroOne) {
        long[] dp = new long[capacity + 1];
        List<long[]> steps = new ArrayList<>();
        for (int i = 0; i < weights.length; i++) {
            if (zeroOne) {
                // [原理] 从大到小：读到的 dp[c - w] 还是“上一行”的值，所以第 i 件物品不会被放第二次
                for (int c = capacity; c >= weights[i]; c--) {
                    dp[c] = Math.max(dp[c], dp[c - weights[i]] + values[i]);
                }
            } else {
                // 从小到大：读到的 dp[c - w] 已经是“这一行”的值，相当于第 i 件物品可以重复放
                for (int c = weights[i]; c <= capacity; c++) {
                    dp[c] = Math.max(dp[c], dp[c - weights[i]] + values[i]);
                }
            }
            steps.add(dp.clone());
        }
        return steps;
    }

    static void demoKnapsack() {
        int[] weights = {2, 1, 3, 2};
        int[] values = {12, 10, 20, 15};
        int capacity = 5;
        long[][] table = knapsackTable(weights, values, capacity);
        System.out.println("0-1 背包：物品（重量, 价值）= (2,12) (1,10) (3,20) (2,15)，容量 5，每件至多选一次");
        // -> 输出: 0-1 背包：物品（重量, 价值）= (2,12) (1,10) (3,20) (2,15)，容量 5，每件至多选一次
        long[] header = new long[capacity + 1];
        for (int c = 0; c <= capacity; c++) {
            header[c] = c;
        }
        System.out.println("cap:  " + cells(header));
        // -> 输出: cap:      0    1    2    3    4    5
        for (int i = 0; i < table.length; i++) {
            System.out.println("i=" + i + ":  " + cells(table[i]));
            // -> 输出: i=0:      0    0    0    0    0    0
            // -> 输出: i=1:      0    0   12   12   12   12
            // -> 输出: i=2:      0   10   12   22   22   22
            // -> 输出: i=3:      0   10   12   22   30   32
            // -> 输出: i=4:      0   10   15   25   30   37
        }
        System.out.println("dp[i][c] = 只考虑前 i 件、容量为 c 的最大价值 = max(dp[i-1][c]（不放）, dp[i-1][c-w] + v（放）)，第 0 行全是 0");
        // -> 输出: dp[i][c] = 只考虑前 i 件、容量为 c 的最大价值 = max(dp[i-1][c]（不放）, dp[i-1][c-w] + v（放）)，第 0 行全是 0
        System.out.println("压成一维滚动数组：dp[c] = max(dp[c], dp[c - w] + v)，容量从大到小遍历。每处理完一件物品后的 dp：");
        // -> 输出: 压成一维滚动数组：dp[c] = max(dp[c], dp[c - w] + v)，容量从大到小遍历。每处理完一件物品后的 dp：
        List<long[]> steps = rollingSteps(weights, values, capacity, true);
        for (int i = 0; i < steps.size(); i++) {
            System.out.println("  放完 (" + weights[i] + "," + values[i] + ")：" + cells(steps.get(i)));
            // -> 输出:   放完 (2,12)：    0    0   12   12   12   12
            // -> 输出:   放完 (1,10)：    0   10   12   22   22   22
            // -> 输出:   放完 (3,20)：    0   10   12   22   30   32
            // -> 输出:   放完 (2,15)：    0   10   15   25   30   37
        }
        System.out.println("为什么从大到小：dp[c] 只依赖上一行里更小的下标；从大到小时读到的 dp[c - w] 还是上一行的值，物品不会被放第二次");
        // -> 输出: 为什么从大到小：dp[c] 只依赖上一行里更小的下标；从大到小时读到的 dp[c - w] 还是上一行的值，物品不会被放第二次
        List<long[]> wrong = rollingSteps(new int[]{2}, new int[]{12}, capacity, false);
        System.out.println("反例：改成从小到大，只处理 (2,12) 这一件就得到" + cells(wrong.get(0)) + "，它被放了两次");
        // -> 输出: 反例：改成从小到大，只处理 (2,12) 这一件就得到    0    0   12   12   24   24，它被放了两次
        List<long[]> complete = rollingSteps(weights, values, capacity, false);
        System.out.println("从小到大正好是完全背包（每件可以放任意次）：同样 4 件物品、容量 5，答案是 " + complete.get(3)[capacity] + "（放 5 个 (1,10)）");
        // -> 输出: 从小到大正好是完全背包（每件可以放任意次）：同样 4 件物品、容量 5，答案是 50（放 5 个 (1,10)）
    }

    // ---------------------------------------------------------------- 4. LCS / 编辑距离 / LIS

    /** LCS：dp[i][j] = a 的前 i 个字符与 b 的前 j 个字符的最长公共子序列长度。[复杂度] 时间 O(m·n)，额外空间 O(m·n) */
    static int[][] lcsTable(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1)
                        ? dp[i - 1][j - 1] + 1 // 两个末尾字符相等：各退一格再加 1
                        : Math.max(dp[i - 1][j], dp[i][j - 1]); // 不等：丢掉 a 的末尾或 b 的末尾，取更好的
            }
        }
        return dp;
    }

    /** 编辑距离：只用两行滚动，prev 是上一行、cur 是当前行。[复杂度] 时间 O(m·n)，额外空间 O(n) */
    static int editDistance(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            prev[j] = j; // 空串变成 b 的前 j 个字符：插入 j 次
        }
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i; // a 的前 i 个字符变成空串：删除 i 次
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    cur[j] = prev[j - 1];
                } else {
                    cur[j] = 1 + Math.min(prev[j - 1], Math.min(prev[j], cur[j - 1])); // 替换、删除、插入
                }
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return prev[b.length()];
    }

    /** LIS 的 O(n²) 解法：dp[i] = 以 nums[i] 结尾的最长严格递增子序列长度。[复杂度] 时间 O(n²)，额外空间 O(n) */
    static int[] lisTable(int[] nums) {
        int[] dp = new int[nums.length];
        for (int i = 0; i < nums.length; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) {
                if (nums[j] < nums[i]) {
                    dp[i] = Math.max(dp[i], dp[j] + 1);
                }
            }
        }
        return dp;
    }

    /**
     * LIS 的 O(n log n) 解法（贪心 + 二分）：tails[k] 是“长度为 k + 1 的递增子序列”目前能取到的最小结尾。
     * 同样的长度，结尾越小越容易接下去；每来一个数 x，二分找到第一个不小于 x 的位置替换掉。
     * [复杂度] 时间 O(n log n)，额外空间 O(n)
     */
    static int[] lisTails(int[] nums) {
        int[] tails = new int[nums.length];
        int len = 0;
        for (int x : nums) {
            int lo = 0;
            int hi = len; // 在 tails[0, len) 里找第一个 >= x 的位置
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (tails[mid] < x) {
                    lo = mid + 1;
                } else {
                    hi = mid;
                }
            }
            tails[lo] = x;
            if (lo == len) {
                len++; // x 比现有的结尾都大：接在最后，长度加 1
            }
        }
        return Arrays.copyOf(tails, len);
    }

    static void demoLcsAndLis() {
        String a = "abcde";
        String b = "ace";
        int[][] lcs = lcsTable(a, b);
        System.out.println("LCS：" + a + " 与 " + b + "：dp[i][j] = 两串前 i 个、前 j 个字符的最长公共子序列长度（第 0 行、第 0 列全是 0）");
        // -> 输出: LCS：abcde 与 ace：dp[i][j] = 两串前 i 个、前 j 个字符的最长公共子序列长度（第 0 行、第 0 列全是 0）
        StringBuilder head = new StringBuilder("   ");
        for (String label : new String[]{"\"\"", "a", "c", "e"}) {
            head.append(String.format("%4s", label));
        }
        System.out.println(head);
        // -> 输出:      ""   a   c   e
        for (int i = 0; i <= a.length(); i++) {
            StringBuilder row = new StringBuilder(String.format("%-3s", i == 0 ? "" : a.charAt(i - 1)));
            for (int v : lcs[i]) {
                row.append(String.format("%4d", v));
            }
            System.out.println(row);
            // -> 输出:       0   0   0   0
            // -> 输出: a     0   1   1   1
            // -> 输出: b     0   1   1   1
            // -> 输出: c     0   1   2   2
            // -> 输出: d     0   1   2   2
            // -> 输出: e     0   1   2   3
        }
        System.out.println("末尾字符相等：dp[i][j] = dp[i-1][j-1] + 1；不等：max(dp[i-1][j], dp[i][j-1])。右下角 " + lcs[a.length()][b.length()] + " 就是答案（公共子序列 ace）");
        // -> 输出: 末尾字符相等：dp[i][j] = dp[i-1][j-1] + 1；不等：max(dp[i-1][j], dp[i][j-1])。右下角 3 就是答案（公共子序列 ace）
        System.out.println("编辑距离：dp[i][j] = min(删除 dp[i-1][j] + 1, 插入 dp[i][j-1] + 1, 替换 dp[i-1][j-1] + 不相等时的 1)");
        // -> 输出: 编辑距离：dp[i][j] = min(删除 dp[i-1][j] + 1, 插入 dp[i][j-1] + 1, 替换 dp[i-1][j-1] + 不相等时的 1)
        System.out.println("minDistance(\"horse\", \"ros\") = " + editDistance("horse", "ros") + "，minDistance(\"intention\", \"execution\") = "
                + editDistance("intention", "execution") + "，minDistance(\"\", \"abc\") = " + editDistance("", "abc"));
        // -> 输出: minDistance("horse", "ros") = 3，minDistance("intention", "execution") = 5，minDistance("", "abc") = 3
        int[] nums = {10, 9, 2, 5, 3, 7, 101, 18};
        int[] dp = lisTable(nums);
        System.out.println("LIS 的 O(n²)：dp[i] = 以 nums[i] 结尾的最长严格递增子序列长度；" + Arrays.toString(nums) + " 的 dp = "
                + Arrays.toString(dp) + "，答案是 dp 里的最大值 " + max(dp));
        // -> 输出: LIS 的 O(n²)：dp[i] = 以 nums[i] 结尾的最长严格递增子序列长度；[10, 9, 2, 5, 3, 7, 101, 18] 的 dp = [1, 1, 1, 2, 2, 3, 4, 4]，答案是 dp 里的最大值 4
        System.out.println("LIS 的 O(n log n)：tails[k] = 长度为 k+1 的递增子序列的最小结尾；每来一个数 x，二分找第一个 >= x 的位置替换掉");
        // -> 输出: LIS 的 O(n log n)：tails[k] = 长度为 k+1 的递增子序列的最小结尾；每来一个数 x，二分找第一个 >= x 的位置替换掉
        System.out.println("  " + Arrays.toString(nums) + " 的 tails = " + Arrays.toString(lisTails(nums)) + "；[3, 5, 1] 的 tails = "
                + Arrays.toString(lisTails(new int[]{3, 5, 1})) + "：长度 2 是对的，但 [1, 5] 并不是原数组的子序列");
        // -> 输出:   [10, 9, 2, 5, 3, 7, 101, 18] 的 tails = [2, 3, 7, 18]；[3, 5, 1] 的 tails = [1, 5]：长度 2 是对的，但 [1, 5] 并不是原数组的子序列
    }

    // ---------------------------------------------------------------- 5. 取舍

    static void demoTradeoffs() {
        System.out.println("状态压缩（位运算 DP）：用二进制数的每一位表示一个元素选没选，n 不超过 20 时 2^n 个状态可以放进一张表（第 16 课子集的 mask 就是状态编号）");
        // -> 输出: 状态压缩（位运算 DP）：用二进制数的每一位表示一个元素选没选，n 不超过 20 时 2^n 个状态可以放进一张表（第 16 课子集的 mask 就是状态编号）
        System.out.println("依赖关系也可以压缩：爬楼梯只依赖前两项，滚动变量把空间从 O(n) 降到 O(1)；背包把二维压成一维是同一个道理");
        // -> 输出: 依赖关系也可以压缩：爬楼梯只依赖前两项，滚动变量把空间从 O(n) 降到 O(1)；背包把二维压成一维是同一个道理
        System.out.println("贪心 vs 动态规划：都要求最优子结构；贪心每步只留一个选择，动态规划每步把所有选择算一遍再取最优");
        // -> 输出: 贪心 vs 动态规划：都要求最优子结构；贪心每步只留一个选择，动态规划每步把所有选择算一遍再取最优
        System.out.println("记忆化 vs 递推：记忆化只算用得到的状态、写法贴近递归、不用管遍历顺序；递推没有递归开销、方便滚动优化，但要自己排好遍历顺序");
        // -> 输出: 记忆化 vs 递推：记忆化只算用得到的状态、写法贴近递归、不用管遍历顺序；递推没有递归开销、方便滚动优化，但要自己排好遍历顺序
        System.out.printf("%-10s %-10s %-12s %s%n", "problem", "state", "time", "space");
        // -> 输出: problem    state      time         space
        String[][] rows = {
                {"stairs", "f(n)", "O(n)", "O(1) with rolling vars"},
                {"rob", "dp[i]", "O(n)", "O(1) with rolling vars"},
                {"knapsack", "dp[c]", "O(n*C)", "O(C)"},
                {"lcs", "dp[i][j]", "O(m*n)", "O(m*n)"},
                {"lis", "tails[k]", "O(n log n)", "O(n)"},
        };
        for (String[] row : rows) {
            System.out.printf("%-10s %-10s %-12s %s%n", row[0], row[1], row[2], row[3]);
            // -> 输出: stairs     f(n)       O(n)         O(1) with rolling vars
            // -> 输出: rob        dp[i]      O(n)         O(1) with rolling vars
            // -> 输出: knapsack   dp[c]      O(n*C)       O(C)
            // -> 输出: lcs        dp[i][j]   O(m*n)       O(m*n)
            // -> 输出: lis        tails[k]   O(n log n)   O(n)
        }
    }

    // ---------------------------------------------------------------- 基准计时

    /** 接收计时任务的计算结果，防止 JIT 把“没人用的计算”整段删除（见 bench()）。 */
    static volatile long sink;

    static long fibNaive(int n) {
        if (n <= 1) {
            return n;
        }
        return fibNaive(n - 1) + fibNaive(n - 2);
    }

    static long fibMemo(int n, long[] memo) {
        if (n <= 1) {
            return n;
        }
        if (memo[n] != 0) {
            return memo[n];
        }
        memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
        return memo[n];
    }

    static long fibLoop(int n) {
        long prev = 0;
        long cur = 1;
        for (int i = 2; i <= n; i++) {
            long next = prev + cur;
            prev = cur;
            cur = next;
        }
        return n == 0 ? 0 : cur;
    }

    /** 0-1 背包的一维滚动数组解，返回最大总价值。 */
    static long knapsackValue(int[] weights, int[] values, int capacity) {
        long[] dp = new long[capacity + 1];
        for (int i = 0; i < weights.length; i++) {
            for (int c = capacity; c >= weights[i]; c--) {
                dp[c] = Math.max(dp[c], dp[c - weights[i]] + values[i]);
            }
        }
        return dp[capacity];
    }

    /** 把 once 重复 repeats 次作为一次计时任务，换算成单次调用的微秒数（太快的算法单次计时分辨不出来）。 */
    static double microsPerCall(Runnable once, int repeats, boolean warmUp) {
        Runnable batch = () -> {
            for (int i = 0; i < repeats; i++) {
                once.run();
            }
        };
        return (warmUp ? medianMillis(batch) : medianMillisTimedOnly(batch)) * 1000.0 / repeats;
    }

    /**
     * 基准计时（./jw bench 17）：fib 的朴素递归 / 记忆化 / 递推，以及 0-1 背包随规模增长的耗时。
     *
     * <p>[注意] 绝对数值与机器、JVM 预热有关，每次都不一样，所以下面的标注是“输出示意”。
     *           要看的是规律：fib 的 n 每加 3，朴素递归约变成 4.2 倍（指数增长），记忆化与递推几乎不随 n 变化；
     *           背包的物品数与容量每变为 2 倍，耗时约变成 4 倍（O(n·C)）。
     *
     * <p>[原理] 每种算法只在第一个（最小的）规模上预热 300 毫秒：JIT 编译的是方法而不是某个具体的 n，
     *           同一个方法在后面的规模上直接复用已经编译好的机器码，不必重复预热。
     */
    static void bench() {
        System.out.println("基准计时：每种算法先用最小的规模预热 300 毫秒，再取 5 次取中位数；太快的算法重复多次计时后换算成单次的微秒数");
        // -> 输出示意: 基准计时：每种算法先用最小的规模预热 300 毫秒，再取 5 次取中位数；太快的算法重复多次计时后换算成单次的微秒数
        System.out.println("fib（单次调用的微秒数）");
        // -> 输出示意: fib（单次调用的微秒数）
        System.out.printf("%5s %18s %16s %14s%n", "n", "naive-recursion", "memoized", "bottom-up");
        // -> 输出示意:     n   naive-recursion        memoized      bottom-up
        double firstNaive = 0;
        double firstMemo = 0;
        double firstLoop = 0;
        double lastNaive = 0;
        double lastMemo = 0;
        double lastLoop = 0;
        boolean warmUp = true;
        for (int n : new int[]{30, 33, 36}) {
            double naive = microsPerCall(() -> sink += fibNaive(n), 1, warmUp);
            double memo = microsPerCall(() -> sink += fibMemo(n, new long[n + 1]), 10_000, warmUp);
            double loop = microsPerCall(() -> sink += fibLoop(n), 100_000, warmUp);
            warmUp = false;
            System.out.printf("%5d %18.3f %16.3f %14.3f%n", n, naive, memo, loop);
            // -> 输出示意:    36          22023.542            0.049          0.003
            if (firstNaive == 0) {
                firstNaive = naive;
                firstMemo = memo;
                firstLoop = loop;
            }
            lastNaive = naive;
            lastMemo = memo;
            lastLoop = loop;
        }
        System.out.println("0-1 背包（一维滚动数组）：物品数与容量同比例增长");
        // -> 输出示意: 0-1 背包（一维滚动数组）：物品数与容量同比例增长
        System.out.printf("%6s %10s %12s%n", "items", "capacity", "millis");
        // -> 输出示意: items   capacity       millis
        double firstKnapsack = 0;
        double lastKnapsack = 0;
        warmUp = true;
        for (int n : new int[]{200, 400, 800}) {
            int capacity = n * 100;
            int[] weights = new int[n];
            int[] values = new int[n];
            Random random = new Random(42); // 固定种子：每次运行用同一组物品
            for (int i = 0; i < n; i++) {
                weights[i] = 1 + random.nextInt(50);
                values[i] = 1 + random.nextInt(100);
            }
            Runnable task = () -> sink += knapsackValue(weights, values, capacity);
            double millis = warmUp ? medianMillis(task) : medianMillisTimedOnly(task);
            warmUp = false;
            System.out.printf("%6d %10d %12.3f%n", n, capacity, millis);
            // -> 输出示意:    800      80000        7.677
            if (firstKnapsack == 0) {
                firstKnapsack = millis;
            }
            lastKnapsack = millis;
        }
        System.out.printf("结论：fib 的 n 从 30 涨到 36，朴素递归的耗时约为原来的 %.0f 倍（指数增长），记忆化与递推单次仍不到 %.2f 微秒"
                        + "（线性增长，几乎不随 n 变化）；背包的物品数与容量每变为 2 倍，耗时约变为 %.1f 倍（O(n × C) 的多项式增长）%n",
                lastNaive / firstNaive, Math.max(lastMemo, lastLoop), Math.sqrt(lastKnapsack / firstKnapsack));
        // -> 输出示意: 结论：fib 的 n 从 30 涨到 36，朴素递归的耗时约为原来的 17 倍（指数增长），记忆化与递推单次仍不到 0.05 微秒（线性增长，几乎不随 n 变化）；背包的物品数与容量每变为 2 倍，耗时约变为 4.0 倍（O(n × C) 的多项式增长）
    }

    /** 不再预热，直接跑 5 次取中位数：同一个算法已经用更小的规模预热过了（见 bench()）。 */
    static double medianMillisTimedOnly(Runnable task) {
        double[] samples = new double[5];
        for (int k = 0; k < samples.length; k++) {
            long start = System.nanoTime();
            task.run();
            samples[k] = (System.nanoTime() - start) / 1_000_000.0;
        }
        Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    /**
     * 先空跑 300 毫秒等 JIT 预热，再跑 5 次取中位数。
     *
     * <p>[原理] Java 代码一开始是解释执行的，被执行成千上万次之后 JIT 才会把它编译成机器码（可能快几十倍）。
     *           不预热就计时，测到的是“解释执行”的速度，数据根本没法比。
     *           取中位数而不是平均数，是为了不被操作系统的偶尔抖动带偏。
     */
    static double medianMillis(Runnable task) {
        long warmupEnd = System.nanoTime() + 300_000_000L;
        while (System.nanoTime() < warmupEnd) {
            task.run();
        }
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
     *  1. 动态规划的两个前提：最优子结构（大问题的最优解由子问题的最优解拼成）+ 重叠子问题（子问题被反复用到）。
     *  2. 五步法：状态定义、转移方程、初始化、遍历顺序、答案在哪。遍历顺序由依赖方向决定：被依赖的先算。
     *  3. 0-1 背包：dp[c] = max(dp[c], dp[c - w] + v)，容量从大到小（每件只放一次）；完全背包容量从小到大（可重复放）。
     *  4. LCS / 编辑距离都是二维表：dp[i][j] 只看 (i-1, j)、(i, j-1)、(i-1, j-1) 三个邻居；LIS 可以贪心 + 二分做到 O(n log n)。
     *  5. 空间优化看依赖：只依赖前两项就滚动变量，只依赖上一行就滚动数组（注意遍历方向）。
     *  6. 贪心只留一个选择，动态规划把所有选择都算一遍；分不清时先用小例子找反例。综合运用见 lessons/18_capstone_hot_system。
     */
}
