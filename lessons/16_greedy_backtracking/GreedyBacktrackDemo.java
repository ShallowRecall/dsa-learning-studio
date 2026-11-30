// ============================================================================
// 第 16 课：贪心与回溯 —— N 皇后
// ============================================================================
// 学习目标：
//   1. 理解贪心“每一步选局部最优”的思路，以及它能成立的两个前提：贪心选择性质与最优子结构
//   2. 会写区间调度、跳跃游戏、分发饼干这类经典贪心，并能用小反例判断贪心何时失效
//   3. 掌握回溯的通用模板：DFS + 做选择 + 撤销选择；会用它写子集、组合、全排列
//   4. 会用“逐行放置 + 冲突剪枝”解决 N 皇后，并理解剪枝把搜索树砍掉了多少
//   5. 说清贪心、回溯、动态规划三者的关系：同一棵决策树的三种走法
//
// 运行方式：
//   ./jw run 16          （等价于 java -ea lessons/16_greedy_backtracking/GreedyBacktrackDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class GreedyBacktrackDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. 贪心：区间调度，按右端点排序 ===");
        // -> 输出: === 1. 贪心：区间调度，按右端点排序 ===
        demoIntervalScheduling();

        System.out.println("\n=== 2. 贪心何时失效：找零 1、3、4 ===");
        // -> 输出: === 2. 贪心何时失效：找零 1、3、4 ===
        demoGreedyLimits();

        System.out.println("\n=== 3. 回溯 = DFS + 做选择 + 撤销选择 ===");
        // -> 输出: === 3. 回溯 = DFS + 做选择 + 撤销选择 ===
        demoBacktrackTemplate();

        System.out.println("\n=== 4. N 皇后：逐行放置与剪枝 ===");
        // -> 输出: === 4. N 皇后：逐行放置与剪枝 ===
        demoNQueens();

        System.out.println("\n=== 5. 复杂度：指数级的决策树 ===");
        // -> 输出: === 5. 复杂度：指数级的决策树 ===
        demoComplexity();

        System.out.println("\n=== 6. 贪心、回溯、动态规划的关系 ===");
        // -> 输出: === 6. 贪心、回溯、动态规划的关系 ===
        demoThreeStrategies();
    }

    // ---------------------------------------------------------------- 1. 区间调度

    /** 把区间列表格式化成 "[1,5) [5,9)"，只有 ASCII，方便用固定宽度对齐。 */
    static String fmt(int[][] intervals) {
        StringBuilder sb = new StringBuilder();
        for (int[] a : intervals) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append('[').append(a[0]).append(',').append(a[1]).append(')');
        }
        return sb.toString();
    }

    /**
     * 区间调度：按 key 排序后从前往后扫，只要与上一个选中的区间不重叠就选。
     * 半开区间 [start, end)：下一个的 start >= 上一个的 end 就不算重叠。
     * [复杂度] 排序 O(n log n) + 扫描 O(n)；额外空间 O(n)（排序与结果）
     */
    static List<int[]> schedule(int[][] intervals, Comparator<int[]> key) {
        int[][] sorted = intervals.clone(); // 浅拷贝一层：只重排引用，不改动调用方的数组
        Arrays.sort(sorted, key);
        List<int[]> chosen = new ArrayList<>();
        int lastEnd = Integer.MIN_VALUE;
        for (int[] a : sorted) {
            // [原理] 交换论证：任何最优方案的第一个区间都能换成“结束最早的”而不变差，所以这一步贪心是安全的
            if (a[0] >= lastEnd) {
                chosen.add(a);
                lastEnd = a[1];
            }
        }
        return chosen;
    }

    static void printStrategy(String name, List<int[]> chosen, String why) {
        System.out.printf("%s：选 %-18s → %d 个   %s%n", name, fmt(chosen.toArray(new int[0][])), chosen.size(), why);
        // -> 输出: 按结束时间：选 [1,5) [5,9)        → 2 个   结束最早的先选，给后面留的空间最大
        // -> 输出: 按开始时间：选 [0,10)             → 1 个   最早开始的 [0,10) 把后面全挡住了
        // -> 输出: 按持续时长：选 [4,6)              → 1 个   最短的 [4,6) 横跨左右两段
    }

    static void demoIntervalScheduling() {
        int[][] intervals = {{0, 10}, {1, 5}, {4, 6}, {5, 9}};
        System.out.println("四个活动（半开区间 [start, end)，端点相接不算重叠）：" + fmt(intervals));
        // -> 输出: 四个活动（半开区间 [start, end)，端点相接不算重叠）：[0,10) [1,5) [4,6) [5,9)
        // [语法] Arrays.sort + Comparator.comparingInt(键)：键可以是任意返回 int 的 lambda；
        //        右端点相同时再按左端点排，写成 .thenComparingInt(a -> a[0])
        printStrategy("按结束时间", schedule(intervals, Comparator.comparingInt(a -> a[1])), "结束最早的先选，给后面留的空间最大");
        printStrategy("按开始时间", schedule(intervals, Comparator.comparingInt(a -> a[0])), "最早开始的 [0,10) 把后面全挡住了");
        printStrategy("按持续时长", schedule(intervals, Comparator.comparingInt(a -> a[1] - a[0])), "最短的 [4,6) 横跨左右两段");
        int[][] meetings = {{1, 3}, {2, 5}, {3, 6}, {6, 8}, {5, 7}, {8, 9}};
        List<int[]> kept = schedule(meetings, Comparator.comparingInt(a -> a[1]));
        System.out.println("6 个会议 " + fmt(meetings) + "：最多参加 " + kept.size() + " 个（" + fmt(kept.toArray(new int[0][]))
                + "），最少移除 " + (meetings.length - kept.size()) + " 个");
        // -> 输出: 6 个会议 [1,3) [2,5) [3,6) [6,8) [5,7) [8,9)：最多参加 4 个（[1,3) [3,6) [6,8) [8,9)），最少移除 2 个
        System.out.println("贪心成立要两条：选完局部最优后，剩下的仍是同类的子问题（最优子结构）；且局部最优可以换进某个最优解（贪心选择性质）");
        // -> 输出: 贪心成立要两条：选完局部最优后，剩下的仍是同类的子问题（最优子结构）；且局部最优可以换进某个最优解（贪心选择性质）
    }

    // ---------------------------------------------------------------- 2. 贪心何时失效

    /** 贪心找零：每次拿不超过剩余金额的最大面值。返回用掉的面值（从大到小），凑不出返回空列表。coins 需升序。 */
    static List<Integer> greedyChange(int amount, int[] coins) {
        List<Integer> used = new ArrayList<>();
        for (int i = coins.length - 1; i >= 0 && amount > 0; i--) {
            while (amount >= coins[i]) {
                used.add(coins[i]);
                amount -= coins[i];
            }
        }
        return amount == 0 ? used : new ArrayList<>();
    }

    /**
     * 最少硬币的动态规划解（第 17 课详讲）：每个子问题都把所有面值试一遍，dp[a] = min(dp[a - c]) + 1。
     * from[a] 记下最优方案的最后一枚面值，用来还原方案。[复杂度] 时间 O(金额 × 面值种数)，额外空间 O(金额)
     */
    static List<Integer> optimalChange(int amount, int[] coins) {
        final int INF = Integer.MAX_VALUE;
        int[] dp = new int[amount + 1];
        int[] from = new int[amount + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++) {
            for (int c : coins) {
                // [避坑] dp[a - c] 可能是 INF（凑不出）：INF + 1 会溢出成负数，必须先判断再相加
                if (c <= a && dp[a - c] != INF && dp[a - c] + 1 < dp[a]) {
                    dp[a] = dp[a - c] + 1;
                    from[a] = c;
                }
            }
        }
        List<Integer> used = new ArrayList<>();
        if (dp[amount] == INF) {
            return used;
        }
        for (int a = amount; a > 0; a -= from[a]) {
            used.add(from[a]);
        }
        Collections.reverse(used);
        return used;
    }

    /** 把 [4, 1, 1] 写成 "4+1+1"。 */
    static String joinPlus(List<Integer> coins) {
        StringBuilder sb = new StringBuilder();
        for (int c : coins) {
            if (sb.length() > 0) {
                sb.append('+');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /** 跳跃游戏：维护“目前能到达的最远下标”，走到哪就把它往前推；某一步走不到就失败。[复杂度] 时间 O(n)，额外空间 O(1) */
    static boolean canJump(int[] nums) {
        int farthest = 0;
        for (int i = 0; i < nums.length; i++) {
            if (i > farthest) {
                return false; // 下标 i 到不了，后面更到不了
            }
            farthest = Math.max(farthest, i + nums[i]);
        }
        return true;
    }

    /** 记录每走一步之后“能到达的最远下标”，用来观察贪心是怎么推进的。 */
    static List<Integer> jumpTrace(int[] nums) {
        List<Integer> trace = new ArrayList<>();
        int farthest = 0;
        for (int i = 0; i < nums.length; i++) {
            if (i > farthest) {
                break;
            }
            farthest = Math.max(farthest, i + nums[i]);
            trace.add(farthest);
        }
        return trace;
    }

    /** 分发饼干：胃口与饼干都从小到大排，用尽量小的饼干去满足尽量小的胃口。[复杂度] 排序 O(n log n)，额外空间 O(n) */
    static int assignCookies(int[] appetite, int[] cookies) {
        int[] g = appetite.clone();
        int[] s = cookies.clone();
        Arrays.sort(g);
        Arrays.sort(s);
        int child = 0;
        for (int size : s) {
            if (child == g.length) {
                break;
            }
            if (size >= g[child]) { // 这块饼干满足得了胃口最小的没吃饱的孩子，就给它
                child++;
            }
        }
        return child;
    }

    static void demoGreedyLimits() {
        int[] odd = {1, 3, 4};
        int[] normal = {1, 5, 10, 20};
        List<Integer> greedy = greedyChange(6, odd);
        List<Integer> optimal = optimalChange(6, odd);
        System.out.println("面值 1、3、4 凑 6：贪心 " + joinPlus(greedy) + " = " + greedy.size() + " 枚；最优 "
                + joinPlus(optimal) + " = " + optimal.size() + " 枚 ← 贪心失效");
        // -> 输出: 面值 1、3、4 凑 6：贪心 4+1+1 = 3 枚；最优 3+3 = 2 枚 ← 贪心失效
        List<Integer> greedyNormal = greedyChange(36, normal);
        List<Integer> optimalNormal = optimalChange(36, normal);
        System.out.println("面值 1、5、10、20 凑 36：贪心 " + joinPlus(greedyNormal) + " = " + greedyNormal.size()
                + " 枚；最优 " + joinPlus(optimalNormal) + " = " + optimalNormal.size() + " 枚 ← 贪心有效");
        // -> 输出: 面值 1、5、10、20 凑 36：贪心 20+10+5+1 = 4 枚；最优 20+10+5+1 = 4 枚 ← 贪心有效
        System.out.println("失效原因：先拿 4 之后只剩 2，只能 1 + 1；局部最优的那一步把全局最优（3 + 3）排除掉了");
        // -> 输出: 失效原因：先拿 4 之后只剩 2，只能 1 + 1；局部最优的那一步把全局最优（3 + 3）排除掉了
        int[] ok = {2, 3, 1, 1, 4};
        int[] stuck = {3, 2, 1, 0, 4};
        System.out.println("跳跃游戏：canJump(" + Arrays.toString(ok) + ") = " + canJump(ok) + "，每走一步后能到达的最远下标 = " + jumpTrace(ok));
        // -> 输出: 跳跃游戏：canJump([2, 3, 1, 1, 4]) = true，每走一步后能到达的最远下标 = [2, 4, 4, 4, 8]
        System.out.println("canJump(" + Arrays.toString(stuck) + ") = " + canJump(stuck) + "，最远下标 = " + jumpTrace(stuck)
                + "：停在下标 3，到不了下标 4");
        // -> 输出: canJump([3, 2, 1, 0, 4]) = false，最远下标 = [3, 3, 3, 3]：停在下标 3，到不了下标 4
        System.out.println("分发饼干：胃口 [1, 2, 3]、饼干 [1, 1] → 满足 " + assignCookies(new int[]{1, 2, 3}, new int[]{1, 1})
                + " 个孩子；胃口 [1, 2]、饼干 [1, 2, 3] → 满足 " + assignCookies(new int[]{1, 2}, new int[]{1, 2, 3}) + " 个");
        // -> 输出: 分发饼干：胃口 [1, 2, 3]、饼干 [1, 1] → 满足 1 个孩子；胃口 [1, 2]、饼干 [1, 2, 3] → 满足 2 个
        System.out.println("贪心的通用套路：先排序，再扫一遍；能不能用没有万能公式，拿不准就先用小例子找一个反例");
        // -> 输出: 贪心的通用套路：先排序，再扫一遍；能不能用没有万能公式，拿不准就先用小例子找一个反例
    }

    // ---------------------------------------------------------------- 3. 回溯模板

    static long nodesVisited; // 回溯函数每进入一次就 +1，用来数决策树有多少个节点

    /**
     * 全排列：每一层从“还没用过”的数里选一个，进入下一层；回来时撤销这次选择。
     * trace 非 null 时把每次“选 / 撤销”按缩进记下来。[复杂度] 时间 O(n·n!)，额外空间 O(n)（不含结果）
     */
    static void permute(int[] nums, boolean[] used, List<Integer> path, List<List<Integer>> out, List<String> trace, int depth) {
        nodesVisited++;
        for (int i = 0; i < nums.length; i++) {
            if (used[i]) {
                continue; // 剪枝：这个数已经在 path 里了
            }
            used[i] = true;
            path.add(nums[i]); // 做选择
            boolean complete = path.size() == nums.length;
            if (trace != null) {
                trace.add("  ".repeat(depth) + "选 " + nums[i] + (complete ? " → 得到排列 " + path : ""));
            }
            if (complete) {
                out.add(new ArrayList<>(path)); // [避坑] 必须拷贝：path 是同一个对象，回溯时会被改回去
            } else {
                permute(nums, used, path, out, trace, depth + 1); // 进入下一层
            }
            path.remove(path.size() - 1); // 撤销选择
            used[i] = false;
            if (trace != null) {
                trace.add("  ".repeat(depth) + "撤销 " + nums[i]);
            }
        }
    }

    static List<List<Integer>> permutations(int[] nums, List<String> trace) {
        List<List<Integer>> out = new ArrayList<>();
        permute(nums, new boolean[nums.length], new ArrayList<>(), out, trace, 0);
        return out;
    }

    /** 子集：走到每个节点都收集一次；start 保证只往后选，不会选出顺序不同的重复组合。[复杂度] 时间 O(2^n·n) */
    static void subsets(int[] nums, int start, List<Integer> path, List<List<Integer>> out) {
        nodesVisited++;
        out.add(new ArrayList<>(path));
        for (int i = start; i < nums.length; i++) {
            path.add(nums[i]); // 做选择
            subsets(nums, i + 1, path, out); // 下一层只能选 i 之后的数
            path.remove(path.size() - 1); // 撤销选择
        }
    }

    static void demoBacktrackTemplate() {
        List<String> trace = new ArrayList<>();
        List<List<Integer>> perms = permutations(new int[]{1, 2, 3}, trace);
        System.out.println("全排列 [1, 2, 3] 的决策路径（缩进 = 递归深度）：");
        // -> 输出: 全排列 [1, 2, 3] 的决策路径（缩进 = 递归深度）：
        int until = trace.indexOf("撤销 1"); // 只看根的第一个分支：走到头、退回来、换下一个选择
        for (String line : trace.subList(0, until + 1)) {
            System.out.println(line);
            // -> 输出: 选 1
            // -> 输出:   选 2
            // -> 输出:     选 3 → 得到排列 [1, 2, 3]
            // -> 输出:     撤销 3
            // -> 输出:   撤销 2
            // -> 输出:   选 3
            // -> 输出:     选 2 → 得到排列 [1, 3, 2]
            // -> 输出:     撤销 2
            // -> 输出:   撤销 3
            // -> 输出: 撤销 1
        }
        System.out.println("全部 " + perms.size() + " 个排列：" + perms);
        // -> 输出: 全部 6 个排列：[[1, 2, 3], [1, 3, 2], [2, 1, 3], [2, 3, 1], [3, 1, 2], [3, 2, 1]]
        List<List<Integer>> subs = new ArrayList<>();
        subsets(new int[]{1, 2, 3}, 0, new ArrayList<>(), subs);
        System.out.println("子集 [1, 2, 3]：每个节点都收集一次，start 保证只往后选 → " + subs.size() + " 个：" + subs);
        // -> 输出: 子集 [1, 2, 3]：每个节点都收集一次，start 保证只往后选 → 8 个：[[], [1], [1, 2], [1, 2, 3], [1, 3], [2], [2, 3], [3]]
        System.out.println("子集、组合、排列是同一个模板的三种问法：子集每个节点都收集；组合在长度够了时收集；排列每层从“没用过的”里选");
        // -> 输出: 子集、组合、排列是同一个模板的三种问法：子集每个节点都收集；组合在长度够了时收集；排列每层从“没用过的”里选
        System.out.println("模板三步：做选择 → 递归 → 撤销选择。撤销后 path 回到上一层的状态，循环才能公平地试下一个候选");
        // -> 输出: 模板三步：做选择 → 递归 → 撤销选择。撤销后 path 回到上一层的状态，循环才能公平地试下一个候选
    }

    // ---------------------------------------------------------------- 4. N 皇后

    /**
     * N 皇后：逐行放置，cols[row] 是第 row 行皇后所在的列。
     * prune = true：放之前先查冲突，冲突的列根本不递归（剪枝）；false：每行 n 列全试，到叶子再整盘检查。
     * 返回访问的节点数（每次递归调用算一个节点，根节点那次也算），解放进 solutions。
     */
    static long solve(int row, int n, boolean prune, int[] cols, List<int[]> solutions) {
        long nodes = 1;
        if (row == n) {
            if (prune || validBoard(cols)) {
                solutions.add(cols.clone());
            }
            return nodes;
        }
        for (int col = 0; col < n; col++) {
            cols[row] = col;
            if (prune && !safe(cols, row, col)) {
                continue; // [原理] 剪枝：这一行放 col 已经和前面的皇后冲突，后面的 (n - row - 1) 行都不用试了
            }
            nodes += solve(row + 1, n, prune, cols, solutions);
        }
        return nodes;
    }

    /** 第 row 行放在 col 是否与前面已放的皇后冲突：同列，或同一斜线（列差等于行差）。同一行不会冲突：每行只放一个。 */
    static boolean safe(int[] cols, int row, int col) {
        for (int r = 0; r < row; r++) {
            if (cols[r] == col || Math.abs(cols[r] - col) == row - r) {
                return false;
            }
        }
        return true;
    }

    /** 不剪枝时的整盘检查：每一行都与它前面的所有行不冲突。 */
    static boolean validBoard(int[] cols) {
        for (int r = 0; r < cols.length; r++) {
            if (!safe(cols, r, cols[r])) {
                return false;
            }
        }
        return true;
    }

    /** 把棋盘的第 row 行画成 ".Q.." 这样的字符串。 */
    static String boardRow(int[] cols, int row) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < cols.length; c++) {
            sb.append(c == cols[row] ? 'Q' : '.');
        }
        return sb.toString();
    }

    static void demoNQueens() {
        List<int[]> solutions = new ArrayList<>();
        long prunedNodes = solve(0, 4, true, new int[4], solutions);
        System.out.println("N 皇后 n = 4：逐行放置，每行从左到右试每一列，4 行都放下就是一个解。共 " + solutions.size() + " 个解：");
        // -> 输出: N 皇后 n = 4：逐行放置，每行从左到右试每一列，4 行都放下就是一个解。共 2 个解：
        for (int row = 0; row < 4; row++) {
            System.out.println(boardRow(solutions.get(0), row) + "    " + boardRow(solutions.get(1), row));
            // -> 输出: .Q..    ..Q.
            // -> 输出: ...Q    Q...
            // -> 输出: Q...    ...Q
            // -> 输出: ..Q.    .Q..
        }
        System.out.println("剪枝前后访问的节点数（不剪枝 = 每行 n 列全试，叶子数是 n 的 n 次方）：");
        // -> 输出: 剪枝前后访问的节点数（不剪枝 = 每行 n 列全试，叶子数是 n 的 n 次方）：
        System.out.printf("%3s %12s %14s %12s%n", "n", "pruned", "no-prune", "solutions");
        // -> 输出:   n       pruned       no-prune    solutions
        for (int n = 4; n <= 6; n++) {
            List<int[]> found = new ArrayList<>();
            long pruned = solve(0, n, true, new int[n], found);
            long full = solve(0, n, false, new int[n], new ArrayList<>());
            System.out.printf("%3d %12d %14d %12d%n", n, pruned, full, found.size());
            // -> 输出:   4           17            341            2
            // -> 输出:   5           54           3906           10
            // -> 输出:   6          153          55987            4
        }
        System.out.println("n = 4 时剪枝后只访问了 " + prunedNodes + " 个节点：冲突的放法在发生的那一刻就被砍掉，它下面整棵子树都不会生成");
        // -> 输出: n = 4 时剪枝后只访问了 17 个节点：冲突的放法在发生的那一刻就被砍掉，它下面整棵子树都不会生成
    }

    // ---------------------------------------------------------------- 5. 复杂度

    /** 生成所有合法括号串：左括号没用完就可以加左括号；右括号数小于左括号数才能加右括号。 */
    static void generateParenthesis(int n, int open, int close, StringBuilder path, List<String> out) {
        if (path.length() == 2 * n) {
            out.add(path.toString());
            return;
        }
        if (open < n) {
            path.append('(');
            generateParenthesis(n, open + 1, close, path, out);
            path.deleteCharAt(path.length() - 1);
        }
        if (close < open) {
            path.append(')');
            generateParenthesis(n, open, close + 1, path, out);
            path.deleteCharAt(path.length() - 1);
        }
    }

    static long factorial(int n) {
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    /** 卡特兰数 C(n) = C(2n, n) / (n + 1)：n 对括号的合法串个数。 */
    static long catalan(int n) {
        long binomial = 1;
        for (int i = 0; i < n; i++) {
            binomial = binomial * (2 * n - i) / (i + 1);
        }
        return binomial / (n + 1);
    }

    static void demoComplexity() {
        System.out.println("决策树有多大：每个结果都要拷贝一次 path（O(n)），所以子集是 O(2^n·n)，全排列是 O(n·n!)");
        // -> 输出: 决策树有多大：每个结果都要拷贝一次 path（O(n)），所以子集是 O(2^n·n)，全排列是 O(n·n!)
        System.out.printf("%3s %12s %14s %16s%n", "n", "subsets", "permutations", "parentheses");
        // -> 输出:   n      subsets   permutations      parentheses
        for (int n : new int[]{3, 5, 8, 10}) {
            System.out.printf("%3d %12d %14d %16d%n", n, 1L << n, factorial(n), catalan(n));
            // -> 输出:   3            8              6                5
            // -> 输出:   5           32            120               42
            // -> 输出:   8          256          40320             1430
            // -> 输出:  10         1024        3628800            16796
        }
        nodesVisited = 0;
        subsets(new int[8], 0, new ArrayList<>(), new ArrayList<>());
        long subsetNodes = nodesVisited;
        nodesVisited = 0;
        List<List<Integer>> perms8 = permutations(new int[8], null);
        long innerNodes = nodesVisited; // 只数递归调用（内部节点）：叶子在循环里收集结果，不算一次调用
        System.out.println("n = 8 时回溯实际访问的节点：子集 " + subsetNodes + " 个（= 2^8）；全排列 " + innerNodes
                + " 个内部节点 + " + perms8.size() + " 个叶子 = " + (innerNodes + perms8.size())
                + " 个（≈ e × 8!），每个叶子还要拷贝 8 个元素");
        // -> 输出: n = 8 时回溯实际访问的节点：子集 256 个（= 2^8）；全排列 69281 个内部节点 + 40320 个叶子 = 109601 个（≈ e × 8!），每个叶子还要拷贝 8 个元素
        List<String> parens3 = new ArrayList<>();
        List<String> parens8 = new ArrayList<>();
        generateParenthesis(3, 0, 0, new StringBuilder(), parens3);
        generateParenthesis(8, 0, 0, new StringBuilder(), parens8);
        System.out.println("括号生成：n = 3 有 " + parens3.size() + " 种 " + parens3 + "；n = 8 有 " + parens8.size()
                + " 种。个数是卡特兰数，增长近似 4^n / n^1.5");
        // -> 输出: 括号生成：n = 3 有 5 种 [((())), (()()), (())(), ()(()), ()()()]；n = 8 有 1430 种。个数是卡特兰数，增长近似 4^n / n^1.5
    }

    // ---------------------------------------------------------------- 6. 三种策略的关系

    static void demoThreeStrategies() {
        System.out.println("贪心、回溯、动态规划都在解“多步选择”的问题，区别是每一步怎么选：");
        // -> 输出: 贪心、回溯、动态规划都在解“多步选择”的问题，区别是每一步怎么选：
        System.out.println("贪心：每步只留下当前最好的一个选择，不回头。最快；前提是贪心选择性质成立（区间调度成立，面值 1、3、4 找零不成立）");
        // -> 输出: 贪心：每步只留下当前最好的一个选择，不回头。最快；前提是贪心选择性质成立（区间调度成立，面值 1、3、4 找零不成立）
        System.out.println("回溯：每个选择都试到底，走不通再退回来换一个。相当于遍历整棵决策树，指数级；能列出所有解，也能证明无解");
        // -> 输出: 回溯：每个选择都试到底，走不通再退回来换一个。相当于遍历整棵决策树，指数级；能列出所有解，也能证明无解
        System.out.println("动态规划：把子问题的答案存进表里复用。每一步同样看遍所有选择，但每个子问题只算一次（第 17 课）");
        // -> 输出: 动态规划：把子问题的答案存进表里复用。每一步同样看遍所有选择，但每个子问题只算一次（第 17 课）
        System.out.println("三者是同一棵决策树的三种走法：贪心只走一条路，回溯走完整棵树，动态规划把重复的子树合并成一张表");
        // -> 输出: 三者是同一棵决策树的三种走法：贪心只走一条路，回溯走完整棵树，动态规划把重复的子树合并成一张表
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     *  1. 贪心 = 排序 + 扫一遍。能用的前提是贪心选择性质 + 最优子结构；拿不准就先用小例子找反例（找零 1、3、4 凑 6）。
     *  2. 区间调度按右端点排序，每次选结束最早且不重叠的；最少移除数 = 总数 - 最多保留数。
     *  3. 回溯模板：for 每个候选 { 做选择; 递归; 撤销选择 }。收集结果时拷贝 path；用 start 或 used[] 去重。
     *  4. N 皇后逐行放置，用 cols[row] 记录列；同列或列差等于行差就剪枝。剪枝把冲突的子树整棵砍掉。
     *  5. 子集 O(2^n·n)、全排列 O(n·n!)、括号生成是卡特兰数：指数级，n 稍大就只能换思路。
     *  6. 只在子问题大量重叠、且只要最优值时，把回溯的重复子树合并成表 —— 那就是动态规划，见 lessons/17_dynamic_programming。
     */
}
