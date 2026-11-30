// ============================================================================
// 第 07 课：递归与分治 —— 递归树与主定理
// ============================================================================
// 学习目标：
//   1. 用“基准情形、递归调用、向基准收敛”三要素写对递归，并看懂递归调用树
//   2. 说清调用栈与栈帧，知道 StackOverflowError 从哪来、Java 为什么不做尾调用优化
//   3. 会用“节点数 × 每个节点的工作量”和主定理分析递归的复杂度
//   4. 会用分治解决最大子数组与汉诺塔，会用快速幂把 O(exp) 降到 O(log exp)
//   5. 会用记忆化把指数级的递归降到 O(n)，并理解它与递推的关系
//
// 运行方式：
//   ./jw run 07          （等价于 java -ea lessons/07_recursion_divide_conquer/RecursionDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class RecursionDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. 递归三要素：阶乘、斐波那契与调用树 ===");
        // -> 输出: === 1. 递归三要素：阶乘、斐波那契与调用树 ===
        demoBasics();

        System.out.println("\n=== 2. 调用栈：栈帧、StackOverflowError 与尾递归 ===");
        // -> 输出: === 2. 调用栈：栈帧、StackOverflowError 与尾递归 ===
        demoCallStack();

        System.out.println("\n=== 3. 递归树与复杂度：节点数 × 每个节点的工作量、主定理 ===");
        // -> 输出: === 3. 递归树与复杂度：节点数 × 每个节点的工作量、主定理 ===
        demoRecursionTree();

        System.out.println("\n=== 4. 分治：最大子数组与汉诺塔 ===");
        // -> 输出: === 4. 分治：最大子数组与汉诺塔 ===
        demoDivideAndConquer();

        System.out.println("\n=== 5. 快速幂：把 O(exp) 降到 O(log exp) ===");
        // -> 输出: === 5. 快速幂：把 O(exp) 降到 O(log exp) ===
        demoFastPow();

        System.out.println("\n=== 6. 记忆化与递推：别算两遍 ===");
        // -> 输出: === 6. 记忆化与递推：别算两遍 ===
        demoMemoization();
    }

    // ---------------------------------------------------------------- 1. 递归三要素

    /** n! = n × (n-1)!，基准情形 0! = 1。[复杂度] 时间 O(n)，调用栈深度 O(n) */
    static long factorial(int n) {
        return n == 0 ? 1 : n * factorial(n - 1);
    }

    static long fibCalls;   // 统计 fib 一共被调用了多少次

    /** 朴素递归求斐波那契：每次调用再分裂成两个子问题。[复杂度] 时间 O(2^n)（上界），栈深度 O(n) */
    static long fib(int n) {
        fibCalls++;
        return n <= 1 ? n : fib(n - 1) + fib(n - 2);
    }

    /** 与 fib 相同的递归，只是边调用边打印：缩进 = 调用深度，从上到下就是执行顺序（深度优先）。 */
    static long fibTree(int n, int depth) {
        System.out.println("  ".repeat(depth) + "fib(" + n + ")");
        // -> 输出: fib(4)
        // -> 输出:   fib(3)
        // -> 输出:     fib(2)
        // -> 输出:       fib(1)
        // -> 输出:       fib(0)
        // -> 输出:     fib(1)
        // -> 输出:   fib(2)
        // -> 输出:     fib(1)
        // -> 输出:     fib(0)
        return n <= 1 ? n : fibTree(n - 1, depth + 1) + fibTree(n - 2, depth + 1);
    }

    static void demoBasics() {
        System.out.println("factorial(5) = " + factorial(5) + "：递推式 factorial(n) = n × factorial(n - 1)，基准情形 factorial(0) = 1");
        // -> 输出: factorial(5) = 120：递推式 factorial(n) = n × factorial(n - 1)，基准情形 factorial(0) = 1
        System.out.println("fib(4) 的调用树（缩进表示调用深度）：");
        // -> 输出: fib(4) 的调用树（缩进表示调用深度）：
        long value = fibTree(4, 0);
        fibCalls = 0;
        fib(4);
        System.out.println("fib(4) = " + value + "，函数被调用了 " + fibCalls + " 次：fib(2) 算了 2 次、fib(1) 算了 3 次，子问题被重复求解");
        // -> 输出: fib(4) = 3，函数被调用了 9 次：fib(2) 算了 2 次、fib(1) 算了 3 次，子问题被重复求解
        System.out.println("三要素：基准情形（n <= 1 直接返回）、递归调用（fib(n - 1) 与 fib(n - 2)）、向基准收敛（每次调用 n 都变小）");
        // -> 输出: 三要素：基准情形（n <= 1 直接返回）、递归调用（fib(n - 1) 与 fib(n - 2)）、向基准收敛（每次调用 n 都变小）
    }

    // ---------------------------------------------------------------- 2. 调用栈

    /** 带缩进的阶乘：进入时打印一行，返回时打印一行，缩进 = 调用深度。 */
    static long tracedFact(int n, int depth) {
        System.out.println("  ".repeat(depth) + "进入 fact(" + n + ")");
        // -> 输出: 进入 fact(3)
        // -> 输出:   进入 fact(2)
        // -> 输出:     进入 fact(1)
        if (n == 1) {
            System.out.println("  ".repeat(depth) + "  在 fact(1) 里看到的真实调用栈（栈顶在左）：" + stackFrames());
            // -> 输出:       在 fact(1) 里看到的真实调用栈（栈顶在左）：tracedFact -> tracedFact -> tracedFact -> demoCallStack -> main
            return 1;
        }
        long sub = tracedFact(n - 1, depth + 1);
        System.out.println("  ".repeat(depth) + "返回 fact(" + n + ") = " + n + " × " + sub + " = " + n * sub);
        // -> 输出:   返回 fact(2) = 2 × 1 = 2
        // -> 输出: 返回 fact(3) = 3 × 2 = 6
        return n * sub;
    }

    /** 当前调用栈里属于本类的栈帧，从栈顶到栈底（跳过本方法自己和 lambda）。 */
    static String stackFrames() {
        return StackWalker.getInstance().walk(frames -> frames
                .filter(f -> f.getClassName().equals(RecursionDemo.class.getName()))
                .filter(f -> !f.getMethodName().startsWith("stackFrames") && !f.getMethodName().startsWith("lambda"))
                .map(f -> f.getMethodName())
                .collect(java.util.stream.Collectors.joining(" -> ")));
    }

    /** 没有基准情形的递归：永远停不下来，直到把调用栈撑爆。 */
    static long noBaseCase(int n) {
        return n + noBaseCase(n - 1);
    }

    /** 尾递归求和：递归调用是方法体的最后一步。JVM 不会把它优化成循环，照样一层一层压栈。[复杂度] 时间 O(n)，栈深度 O(n) */
    static long tailSum(int n, long acc) {
        return n == 0 ? acc : tailSum(n - 1, acc + n);
    }

    static void demoCallStack() {
        System.out.println("每进入一次调用就压入一个栈帧，返回时弹出。缩进越深，栈越深：");
        // -> 输出: 每进入一次调用就压入一个栈帧，返回时弹出。缩进越深，栈越深：
        tracedFact(3, 0);
        try {
            noBaseCase(1);
        } catch (StackOverflowError e) {
            System.out.println("缺少基准情形的 noBaseCase：抛出 " + e.getClass().getSimpleName() + "（栈帧一直压入，直到把栈撑爆；接住之后程序还能继续运行）");
            // -> 输出: 缺少基准情形的 noBaseCase：抛出 StackOverflowError（栈帧一直压入，直到把栈撑爆；接住之后程序还能继续运行）
        }
        // [避坑] 能递归多少层没有固定答案：取决于线程栈的大小和每个栈帧的大小。别把“这层递归在本机能跑”当成“它是对的”。
        try {
            tailSum(1_000_000, 0);
        } catch (StackOverflowError e) {
            System.out.println("尾递归 tailSum(1000000)：Java 不做尾调用优化，每一层都要占一个栈帧，照样抛出 StackOverflowError（递归太深只能改成循环）");
            // -> 输出: 尾递归 tailSum(1000000)：Java 不做尾调用优化，每一层都要占一个栈帧，照样抛出 StackOverflowError（递归太深只能改成循环）
        }
        System.out.println("调用栈的空间也算进空间复杂度：递归深度是 d，栈空间就是 O(d)");
        // -> 输出: 调用栈的空间也算进空间复杂度：递归深度是 d，栈空间就是 O(d)
    }

    // ---------------------------------------------------------------- 3. 递归树与复杂度

    /** 递归树第 layer 层的总工作量：这一层有 a^layer 个子问题，每个规模是 n / b^layer，每个花 (规模)^d。[复杂度] O(log n) */
    static long[] levelWork(int n, int a, int b, int d) {
        int levels = 0;
        while (Math.pow(b, levels) <= n) {
            levels++;
        }
        long[] work = new long[levels];
        for (int layer = 0; layer < levels; layer++) {
            double size = n / Math.pow(b, layer);
            work[layer] = Math.round(Math.pow(a, layer) * Math.pow(size, d));
        }
        return work;
    }

    /** 把主定理的结论写成习惯的形式：n^0 省略、n^1 写成 n、非整数指数保留两位小数。k 是第几种情形。 */
    static String complexityOf(int k, int d, double logba) {
        String nd = d == 0 ? "1" : d == 1 ? "n" : "n^" + d;                                      // n^d
        String leaf = logba == 1 ? "n" : "n^" + String.format(Locale.ROOT, "%.2f", logba);       // n^log_b(a)
        if (k == 1) {
            return "O(" + nd + ")";
        }
        return k == 2 ? (d == 0 ? "O(log n)" : "O(" + nd + " log n)") : "O(" + leaf + ")";
    }

    static void demoRecursionTree() {
        int n = 16;
        System.out.println("递归树按层算账：T(n) = a·T(n / b) + O(n^d)，第 layer 层的总工作量 = a^layer × (n / b^layer)^d。n = 16：");
        // -> 输出: 递归树按层算账：T(n) = a·T(n / b) + O(n^d)，第 layer 层的总工作量 = a^layer × (n / b^layer)^d。n = 16：
        String fmt = "%-28s 每层工作量 %-24s 合计 %d%n";
        String[][] rows = {{"binary_search", "1", "2", "0"}, {"merge_sort", "2", "2", "1"}, {"T(n)=T(n/2)+n^2", "1", "2", "2"}};
        for (String[] row : rows) {
            long[] work = levelWork(n, Integer.parseInt(row[1]), Integer.parseInt(row[2]), Integer.parseInt(row[3]));
            System.out.printf(fmt, row[0] + " a=" + row[1] + " b=" + row[2] + " d=" + row[3], Arrays.toString(work), Arrays.stream(work).sum());
            // -> 输出: binary_search a=1 b=2 d=0    每层工作量 [1, 1, 1, 1, 1]          合计 5
            // -> 输出: merge_sort a=2 b=2 d=1       每层工作量 [16, 16, 16, 16, 16]     合计 80
            // -> 输出: T(n)=T(n/2)+n^2 a=1 b=2 d=2  每层工作量 [256, 64, 16, 4, 1]      合计 341
        }
        // 看每一层：binary_search 每层 1，共 log n + 1 层 → O(log n)；merge_sort 每层都是 n → O(n log n)；
        // T(n)=T(n/2)+n^2 越往下越小，根部占主导 → O(n^2)。叶子占主导的例子（a 比较大）见下面的 karatsuba。

        System.out.println("主定理（简化版）：a 是每个节点分出几个子问题，b 是规模缩小几倍，O(n^d) 是每个节点额外的工作量；比较 d 与 log_b(a)");
        // -> 输出: 主定理（简化版）：a 是每个节点分出几个子问题，b 是规模缩小几倍，O(n^d) 是每个节点额外的工作量；比较 d 与 log_b(a)
        String fmtCase = "%-5s %-13s %-15s %s%n";
        System.out.printf(fmtCase, "case", "condition", "complexity", "直觉");
        // -> 输出: case  condition     complexity      直觉
        System.out.printf(fmtCase, "1", "d > log_b(a)", "O(n^d)", "根部的工作量占主导：越往下的子问题越小");
        // -> 输出: 1     d > log_b(a)  O(n^d)          根部的工作量占主导：越往下的子问题越小
        System.out.printf(fmtCase, "2", "d == log_b(a)", "O(n^d log n)", "每一层的总工作量相同，一共 log n 层");
        // -> 输出: 2     d == log_b(a) O(n^d log n)    每一层的总工作量相同，一共 log n 层
        System.out.printf(fmtCase, "3", "d < log_b(a)", "O(n^log_b(a))", "叶子太多，叶子上的工作量占主导");
        // -> 输出: 3     d < log_b(a)  O(n^log_b(a))   叶子太多，叶子上的工作量占主导

        String fmtAlg = "%-16s %-3s %-3s %-3s %-10s %-5s %s%n";
        System.out.printf(fmtAlg, "algorithm", "a", "b", "d", "log_b(a)", "case", "complexity");
        // -> 输出: algorithm        a   b   d   log_b(a)   case  complexity
        String[] names = {"binary_search", "merge_sort", "quickselect_avg", "karatsuba"};
        int[][] recurrences = {{1, 2, 0}, {2, 2, 1}, {1, 2, 1}, {3, 2, 1}};   // 每行是 a、b、d
        for (int i = 0; i < recurrences.length; i++) {
            int a = recurrences[i][0];
            int b = recurrences[i][1];
            int d = recurrences[i][2];
            double logba = Math.log(a) / Math.log(b);
            int k = d > logba ? 1 : (d == logba ? 2 : 3);
            System.out.printf(fmtAlg, names[i], a, b, d, String.format(Locale.ROOT, "%.2f", logba), k, complexityOf(k, d, logba));
            // -> 输出: binary_search    1   2   0   0.00       2     O(log n)
            // -> 输出: merge_sort       2   2   1   1.00       2     O(n log n)
            // -> 输出: quickselect_avg  1   2   1   0.00       1     O(n)
            // -> 输出: karatsuba        3   2   1   1.58       3     O(n^1.58)
        }
        // quickselect_avg：快速选择的平均情况 T(n) = T(n/2) + O(n)，属于 case 1；karatsuba：大数乘法 T(n) = 3T(n/2) + O(n)，属于 case 3。
        System.out.println("朴素 fib 不符合 T(n / b) 的形式（子问题规模是 n - 1 和 n - 2），只能直接数节点：节点数随 n 指数增长，见第 6 节");
        // -> 输出: 朴素 fib 不符合 T(n / b) 的形式（子问题规模是 n - 1 和 n - 2），只能直接数节点：节点数随 n 指数增长，见第 6 节
    }

    // ---------------------------------------------------------------- 4. 分治

    /** [lo, hi) 中“以 hi - 1 结尾”的子数组的最大和（从右往左累加）。[复杂度] O(n) */
    static int maxSuffix(int[] nums, int lo, int hi) {
        int best = Integer.MIN_VALUE;
        int sum = 0;
        for (int i = hi - 1; i >= lo; i--) {
            sum += nums[i];
            best = Math.max(best, sum);
        }
        return best;
    }

    /** [lo, hi) 中“以 lo 开头”的子数组的最大和（从左往右累加）。[复杂度] O(n) */
    static int maxPrefix(int[] nums, int lo, int hi) {
        int best = Integer.MIN_VALUE;
        int sum = 0;
        for (int i = lo; i < hi; i++) {
            sum += nums[i];
            best = Math.max(best, sum);
        }
        return best;
    }

    /**
     * 最大子数组和（LeetCode 53），分治：[lo, hi) 的答案只可能是三种情况之一，取最大。
     * ① 完全在左半；② 完全在右半；③ 跨过中点 = 左半的最大后缀 + 右半的最大前缀。
     * [复杂度] T(n) = 2·T(n/2) + O(n) → O(n log n)，栈深度 O(log n)
     */
    static int maxSubArray(int[] nums, int lo, int hi) {
        if (hi - lo == 1) {
            return nums[lo];
        }
        int mid = (lo + hi) / 2;
        int left = maxSubArray(nums, lo, mid);
        int right = maxSubArray(nums, mid, hi);
        int cross = maxSuffix(nums, lo, mid) + maxPrefix(nums, mid, hi);
        return Math.max(left, Math.max(right, cross));
    }

    /** 汉诺塔：把 n 个盘从 from 柱移到 to 柱，可以借助 via 柱。每一步记成 "A->C" 追加到 moves。[复杂度] 移动次数 2^n - 1 */
    static void hanoi(int n, char from, char to, char via, List<String> moves) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, via, to, moves);   // ① 把上面 n - 1 个盘挪到 via，腾出最大的盘
        moves.add(from + "->" + to);          // ② 最大的盘直接移到目标柱
        hanoi(n - 1, via, to, from, moves);   // ③ 再把那 n - 1 个盘压到它上面
    }

    static void demoDivideAndConquer() {
        int[] nums = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        int mid = nums.length / 2;
        int left = maxSubArray(nums, 0, mid);
        int right = maxSubArray(nums, mid, nums.length);
        int suffix = maxSuffix(nums, 0, mid);
        int prefix = maxPrefix(nums, mid, nums.length);
        System.out.println("nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4]，从中点分成 [-2, 1, -3, 4] 与 [-1, 2, 1, -5, 4]");
        // -> 输出: nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4]，从中点分成 [-2, 1, -3, 4] 与 [-1, 2, 1, -5, 4]
        System.out.println("左半的最大子数组和 = " + left + "，右半 = " + right + "，跨中点 = 左半最大后缀 " + suffix + " + 右半最大前缀 " + prefix
                + " = " + (suffix + prefix) + "，三者取最大 = " + maxSubArray(nums, 0, nums.length));
        // -> 输出: 左半的最大子数组和 = 4，右半 = 4，跨中点 = 左半最大后缀 4 + 右半最大前缀 2 = 6，三者取最大 = 6

        List<String> moves = new ArrayList<>();
        hanoi(3, 'A', 'C', 'B', moves);
        System.out.println("汉诺塔 n = 3：把 3 个盘从 A 移到 C（借助 B），共 " + moves.size() + " 步：");
        // -> 输出: 汉诺塔 n = 3：把 3 个盘从 A 移到 C（借助 B），共 7 步：
        for (int i = 0; i < moves.size(); i++) {
            System.out.println("第 " + (i + 1) + " 步：" + moves.get(i));
            // -> 输出: 第 1 步：A->C
            // -> 输出: 第 2 步：A->B
            // -> 输出: 第 3 步：C->B
            // -> 输出: 第 4 步：A->C
            // -> 输出: 第 5 步：B->A
            // -> 输出: 第 6 步：B->C
            // -> 输出: 第 7 步：A->C
        }
        List<String> deep = new ArrayList<>();
        hanoi(20, 'A', 'C', 'B', deep);
        System.out.println("移动次数 = 2^n - 1：n = 20 时要移动 " + deep.size() + " 步 = 2^20 - 1。每多一个盘，步数翻倍再加 1");
        // -> 输出: 移动次数 = 2^n - 1：n = 20 时要移动 1048575 步 = 2^20 - 1。每多一个盘，步数翻倍再加 1
    }

    // ---------------------------------------------------------------- 5. 快速幂

    /**
     * 快速幂：base^exp = (base^(exp/2))²，exp 为奇数时再乘一个 base。
     * [复杂度] 每次递归 exp 减半：时间 O(log exp)，栈深度 O(log exp)
     */
    static long fastPow(long base, int exp, int depth) {
        System.out.println("  ".repeat(depth) + "fastPow(" + base + ", " + exp + ")" + (exp == 0 ? "：基准情形，返回 1" : "：先算 exp = " + exp / 2 + " 的结果"));
        // -> 输出: fastPow(2, 13)：先算 exp = 6 的结果
        // -> 输出:   fastPow(2, 6)：先算 exp = 3 的结果
        // -> 输出:     fastPow(2, 3)：先算 exp = 1 的结果
        // -> 输出:       fastPow(2, 1)：先算 exp = 0 的结果
        // -> 输出:         fastPow(2, 0)：基准情形，返回 1
        if (exp == 0) {
            return 1;
        }
        long half = fastPow(base, exp / 2, depth + 1);
        long square = half * half;
        long result = exp % 2 == 0 ? square : square * base;
        System.out.println("  ".repeat(depth) + "fastPow(" + base + ", " + exp + ") = " + half + "²" + (exp % 2 == 0 ? " = " + square : " × " + base + " = " + result));
        // -> 输出:       fastPow(2, 1) = 1² × 2 = 2
        // -> 输出:     fastPow(2, 3) = 2² × 2 = 8
        // -> 输出:   fastPow(2, 6) = 8² = 64
        // -> 输出: fastPow(2, 13) = 64² × 2 = 8192
        return result;
    }

    static void demoFastPow() {
        long result = fastPow(2, 13, 0);
        int bits = Integer.toBinaryString(13).length();   // 自乘的次数 = 二进制位数
        int ones = Integer.bitCount(13);                  // 乘底数的次数 = 二进制里 1 的个数
        System.out.println("pow(2, 13) = " + result + "。朴素连乘要做 12 次乘法；快速幂只做 " + (bits + ones) + " 次（" + bits + " 次自乘 + " + ones + " 次乘底数）");
        // -> 输出: pow(2, 13) = 8192。朴素连乘要做 12 次乘法；快速幂只做 7 次（4 次自乘 + 3 次乘底数）
        // [对比] 换成迭代写法：base 反复自乘依次得到 2、4、16、256（即 2^1、2^2、2^4、2^8），
        //        exp = 13 的二进制是 1101，只有是 1 的那几位才乘进结果：2 × 16 × 256 = 8192。
        System.out.println("exp = 1000 时：朴素连乘 999 次，快速幂只要 " + (Integer.toBinaryString(1000).length() + Integer.bitCount(1000)) + " 次");
        // -> 输出: exp = 1000 时：朴素连乘 999 次，快速幂只要 16 次
    }

    // ---------------------------------------------------------------- 6. 记忆化与递推

    /** 记忆化：算过的子问题存进 memo，下次直接取。[复杂度] 时间 O(n)，额外空间 O(n)，栈深度 O(n) */
    static long fibMemo(int n, long[] memo) {
        fibCalls++;
        if (n <= 1) {
            return n;
        }
        if (memo[n] != 0) {
            return memo[n];
        }
        return memo[n] = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
    }

    static void demoMemoization() {
        fibCalls = 0;
        fib(20);
        long naive20 = fibCalls;
        fibCalls = 0;
        fib(30);
        long naive30 = fibCalls;
        System.out.println("朴素递归：fib(20) 调用 " + naive20 + " 次，fib(30) 调用 " + naive30 + " 次，n 加 10，调用次数涨到 "
                + String.format(Locale.ROOT, "%.0f", (double) naive30 / naive20) + " 倍（指数级）");
        // -> 输出: 朴素递归：fib(20) 调用 21891 次，fib(30) 调用 2692537 次，n 加 10，调用次数涨到 123 倍（指数级）
        fibCalls = 0;
        fibMemo(20, new long[21]);
        long memo20 = fibCalls;
        fibCalls = 0;
        fibMemo(30, new long[31]);
        long memo30 = fibCalls;
        System.out.println("记忆化：fib(20) 调用 " + memo20 + " 次，fib(30) 调用 " + memo30 + " 次，恰好都是 2n - 1：每个子问题只真正算一次，O(n)");
        // -> 输出: 记忆化：fib(20) 调用 39 次，fib(30) 调用 59 次，恰好都是 2n - 1：每个子问题只真正算一次，O(n)
        long prev2 = 0;   // fib(0)
        long prev1 = 1;   // fib(1)
        for (int i = 2; i <= 90; i++) {   // 递推（自下而上）：一路加到 fib(90)
            long next = prev2 + prev1;
            prev2 = prev1;
            prev1 = next;
        }
        System.out.println("递推（自下而上）：fib(90) = " + prev1 + "，只要 89 次加法、没有递归；long 最多装到 fib(92)，fib(93) 就溢出了");
        // -> 输出: 递推（自下而上）：fib(90) = 2880067194370816120，只要 89 次加法、没有递归；long 最多装到 fib(92)，fib(93) 就溢出了
        System.out.println("递归都能改写成迭代：需要时用一个显式栈保存“还没处理完的状态”，第 10 课二叉树的迭代遍历会用到");
        // -> 输出: 递归都能改写成迭代：需要时用一个显式栈保存“还没处理完的状态”，第 10 课二叉树的迭代遍历会用到
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     * 1. 递归三要素：基准情形、递归调用、向基准收敛；缺了基准情形就会 StackOverflowError。
     * 2. 每次调用占一个栈帧，递归深度 d 需要 O(d) 的栈空间；Java 不做尾调用优化，太深的递归只能改成循环。
     * 3. 复杂度 = 递归树的节点数 × 每个节点的工作量；T(n) = a·T(n/b) + O(n^d) 比较的是 d 与 log_b(a)。
     * 4. 分治：拆成子问题、递归求解、合并结果；最大子数组 O(n log n)，汉诺塔 2^n - 1 步。
     * 5. 快速幂 O(log exp)；有重复子问题就用记忆化（朴素 fib 指数级 → O(n)），再进一步写成递推。
     * 6. 下一课（08_sorting）：归并排序与快速排序，正是分治的两个代表作。
     */
}
