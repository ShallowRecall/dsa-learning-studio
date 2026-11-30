// ============================================================================
// 第 01 课：复杂度分析 —— 大 O、增长阶与均摊
// ============================================================================
// 学习目标：
//   1. 不靠秒表、靠“数步数”来描述一个算法快不快
//   2. 认识常见增长阶：O(1) / O(log n) / O(n) / O(n log n) / O(n²) / O(2ⁿ)
//   3. 会化简：丢常数、丢低阶项；分清时间复杂度与空间复杂度
//   4. 分清最坏 / 平均 / 均摊三种口径，并解释动态数组的追加为什么是“均摊 O(1)”
//
// 运行方式：
//   ./jw run 01          （等价于 java -ea lessons/01_complexity_analysis/ComplexityDemo.java）
//   ./jw bench 01        基准计时：实测不同 n 下 O(n) 与 O(n²) 的耗时
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

public class ComplexityDemo {

    /** 一次计算的结果：值 + 做了多少步。算法分析关心的是 steps 随 n 怎么变，而不是 value。 */
    record Steps(long value, long steps) {
    }

    public static void main(String[] args) {
        // bench 是独立入口：计时结果与机器有关，不参与输出比对（见文件末尾的 bench()）
        if (args.length > 0 && args[0].equals("bench")) {
            bench();
            return;
        }

        System.out.println("\n=== 1. 秒表靠不住，改数“步数” ===");
        // -> 输出: === 1. 秒表靠不住，改数“步数” ===
        demoCountSteps();

        System.out.println("\n=== 2. 常见增长阶：同样是 n 个元素，各要走多少步 ===");
        // -> 输出: === 2. 常见增长阶：同样是 n 个元素，各要走多少步 ===
        demoGrowthTable();
        demoExponential();

        System.out.println("\n=== 3. 化简：丢掉常数与低阶项 ===");
        // -> 输出: === 3. 化简：丢掉常数与低阶项 ===
        demoSimplify();

        System.out.println("\n=== 4. 时间复杂度 vs 空间复杂度 ===");
        // -> 输出: === 4. 时间复杂度 vs 空间复杂度 ===
        demoTimeVsSpace();

        System.out.println("\n=== 5. 均摊分析：动态数组为什么追加是 O(1) ===");
        // -> 输出: === 5. 均摊分析：动态数组为什么追加是 O(1) ===
        demoAmortized();

        System.out.println("\n=== 6. 最好 / 平均 / 最坏 ===");
        // -> 输出: === 6. 最好 / 平均 / 最坏 ===
        demoBestWorst();
    }

    // ---------------------------------------------------------------- 1. 数步数

    /** 对数组求和：循环体每执行一次算 1 步（一次加法 + 一次比较，都是常数）。 */
    static Steps sumAll(int[] a) {
        long sum = 0;
        long steps = 0;
        for (int x : a) {
            sum += x;
            steps++;
        }
        return new Steps(sum, steps);
    }

    static void demoCountSteps() {
        int[] a = {3, 1, 4, 1, 5, 9, 2, 6};
        Steps r = sumAll(a);
        System.out.println("n = " + a.length + " 时求和走了 " + r.steps() + " 步");
        // -> 输出: n = 8 时求和走了 8 步

        // [原理] 把 n 加倍，步数也加倍：步数是 n 的“一次函数”，所以求和是 O(n)。
        //        换一台快 10 倍的电脑，秒数会变，但“步数 ≈ n”这个关系不变——这才是可以跨机器比较的量。
        System.out.println("n 加倍到 " + 2 * a.length + "，步数变成 " + sumAll(new int[2 * a.length]).steps() + "：步数跟着 n 线性增长 → O(n)");
        // -> 输出: n 加倍到 16，步数变成 16：步数跟着 n 线性增长 → O(n)
    }

    // ---------------------------------------------------------------- 2. 增长阶

    /** 二分查找每比较一次就排除一半：这个“连续减半”循环执行 ⌊log₂ n⌋ 次，所以是 O(log n)。 */
    static long logSteps(int n) {
        long steps = 0;
        while (n > 1) {
            n = n / 2;
            steps++;
        }
        return steps;
    }

    static void demoGrowthTable() {
        // 表头用与数据行相同的格式串打印，列才能对齐（宽度和下面 printf 里的一样）
        System.out.printf("%-10s %5s %11s %11s %14s %14s%n", "n", "O(1)", "O(log n)", "O(n)", "O(n log n)", "O(n^2)");
        // -> 输出: n           O(1)    O(log n)        O(n)     O(n log n)         O(n^2)
        for (int n : new int[]{8, 64, 1024, 65536}) {
            long log = logSteps(n);
            System.out.printf("%-10d %5d %11d %11d %14d %14d%n", n, 1L, log, (long) n, n * log, (long) n * n);
            // -> 输出: 8              1           3           8             24             64
            // -> 输出: 64             1           6          64            384           4096
            // -> 输出: 1024           1          10        1024          10240        1048576
            // -> 输出: 65536          1          16       65536        1048576     4294967296
        }

        // [对比] n 从 8 涨到 65536（8192 倍）：O(log n) 只从 3 步涨到 16 步，O(n²) 却涨了约 6700 万倍。
        System.out.println("n 涨了 8192 倍：对数阶只多了 " + (logSteps(65536) - logSteps(8)) + " 步，平方阶涨了 " + (65536L * 65536 / 64) + " 倍");
        // -> 输出: n 涨了 8192 倍：对数阶只多了 13 步，平方阶涨了 67108864 倍
    }

    /** 朴素递归求斐波那契：每次调用都会再分裂成两个子问题，调用次数随 n 指数增长。 */
    static long fibCalls;

    static long fib(int n) {
        fibCalls++;
        if (n <= 1) {
            return n;
        }
        return fib(n - 1) + fib(n - 2);
    }

    static void demoExponential() {
        System.out.println("朴素递归求斐波那契：n 每增加 10，调用次数就涨 100 多倍（指数阶 O(2ⁿ)）");
        // -> 输出: 朴素递归求斐波那契：n 每增加 10，调用次数就涨 100 多倍（指数阶 O(2ⁿ)）
        for (int n : new int[]{5, 10, 20, 30}) {
            fibCalls = 0;
            long value = fib(n);
            System.out.println("fib(" + n + ") = " + value + "，函数被调用了 " + fibCalls + " 次");
            // -> 输出: fib(5) = 5，函数被调用了 15 次
            // -> 输出: fib(10) = 55，函数被调用了 177 次
            // -> 输出: fib(20) = 6765，函数被调用了 21891 次
            // -> 输出: fib(30) = 832040，函数被调用了 2692537 次
        }
        // [避坑] 同样的 fib(30)，用循环从下往上算只要 30 次加法（见第 07 课）。
        //        “能不能算出来”和“要算多少步”是两回事：指数阶算法在 n 稍大后就等于算不出来。
    }

    // ---------------------------------------------------------------- 3. 化简

    static void demoSimplify() {
        System.out.println("f(n) = 3n² + 5n + 2 的三部分，谁说了算？");
        // -> 输出: f(n) = 3n² + 5n + 2 的三部分，谁说了算？
        for (int n : new int[]{10, 100, 1000}) {
            long square = 3L * n * n;
            long linear = 5L * n;
            long total = square + linear + 2;
            // [原理] n 越大，低阶项占的比例越小：n = 1000 时线性项与常数项加起来不到 0.2%。
            //        所以只保留“增长最快的那一项”，再丢掉它的系数：3n² + 5n + 2 → O(n²)。
            System.out.printf("n = %-4d  3n² = %-8d 5n = %-6d 2 = %-2d → 平方项占 %d%%%n",
                    n, square, linear, 2, 100 * square / total);
            // -> 输出: n = 10    3n² = 300      5n = 50     2 = 2  → 平方项占 85%
            // -> 输出: n = 100   3n² = 30000    5n = 500    2 = 2  → 平方项占 98%
            // -> 输出: n = 1000  3n² = 3000000  5n = 5000   2 = 2  → 平方项占 99%
        }
    }

    // ---------------------------------------------------------------- 4. 时间 vs 空间

    /** 另开一个数组存结果：时间 O(n)，额外空间 O(n)。 */
    static int[] reverseCopy(int[] a) {
        int[] b = new int[a.length];
        for (int i = 0; i < a.length; i++) {
            b[a.length - 1 - i] = a[i];
        }
        return b;
    }

    /** 首尾双指针就地交换：时间 O(n)，额外空间 O(1)（只用两个下标变量）。 */
    static void reverseInPlace(int[] a) {
        for (int lo = 0, hi = a.length - 1; lo < hi; lo++, hi--) {
            int tmp = a[lo];
            a[lo] = a[hi];
            a[hi] = tmp;
        }
    }

    static void demoTimeVsSpace() {
        int[] a = {1, 2, 3, 4, 5};
        int[] b = reverseCopy(a);
        System.out.println("reverseCopy：" + java.util.Arrays.toString(a) + " → " + java.util.Arrays.toString(b) + "（原数组不变）");
        // -> 输出: reverseCopy：[1, 2, 3, 4, 5] → [5, 4, 3, 2, 1]（原数组不变）

        reverseInPlace(a);
        System.out.println("reverseInPlace：原数组变成 " + java.util.Arrays.toString(a));
        // -> 输出: reverseInPlace：原数组变成 [5, 4, 3, 2, 1]
        System.out.println("两者时间都是 O(n)；额外空间：reverseCopy 为 O(n)，reverseInPlace 为 O(1)");
        // -> 输出: 两者时间都是 O(n)；额外空间：reverseCopy 为 O(n)，reverseInPlace 为 O(1)
        // [最佳实践] “空间换时间”是常见取舍（哈希表、缓存、前缀和都是）。
        //            先保证时间可接受，再看空间；面试里说复杂度时要讲明“额外空间”指的是什么。
    }

    // ---------------------------------------------------------------- 5. 均摊

    /**
     * 模拟“容量翻倍”的动态数组连续追加 n 次，返回元素被搬移的总次数。
     * 只在装满时扩容：容量 1 → 2 → 4 → 8 …，每次扩容要把已有的元素全部搬到新数组。
     */
    static long copiesWhenDoubling(int n) {
        int size = 0;
        int capacity = 1;
        long copies = 0;
        for (int i = 0; i < n; i++) {
            if (size == capacity) {
                copies += size; // 搬迁：把 size 个元素逐个复制到新数组
                capacity *= 2;
            }
            size++;
        }
        return copies;
    }

    /** 反例：每次只把容量加 1。同样追加 n 次，搬移次数是平方级。 */
    static long copiesWhenPlusOne(int n) {
        int capacity = 1;
        long copies = 0;
        for (int size = 0; size < n; size++) {
            if (size == capacity) {
                copies += size;
                capacity += 1;
            }
        }
        return copies;
    }

    static void demoAmortized() {
        System.out.println("连续追加 n 次之后，总共搬移了多少个元素（括号里是均摊到每次追加的步数）：");
        // -> 输出: 连续追加 n 次之后，总共搬移了多少个元素（括号里是均摊到每次追加的步数）：
        for (int n : new int[]{16, 1024, 65536}) {
            long copyDouble = copiesWhenDoubling(n);
            long copyPlusOne = copiesWhenPlusOne(n);
            // 每次追加本身 1 步写入，再加上摊下来的搬移：(n + 搬移次数) / n
            System.out.printf("n = %-5d 容量翻倍：%d 次（均摊 %.2f 步）；容量只加 1：%d 次（均摊 %.2f 步）%n",
                    n, copyDouble, (n + copyDouble) / (double) n, copyPlusOne, (n + copyPlusOne) / (double) n);
            // -> 输出: n = 16    容量翻倍：15 次（均摊 1.94 步）；容量只加 1：120 次（均摊 8.50 步）
            // -> 输出: n = 1024  容量翻倍：1023 次（均摊 2.00 步）；容量只加 1：523776 次（均摊 512.50 步）
            // -> 输出: n = 65536 容量翻倍：65535 次（均摊 2.00 步）；容量只加 1：2147450880 次（均摊 32768.50 步）
        }

        // [原理] 容量翻倍时，n 次追加的总搬移次数是 1 + 2 + 4 + … < 2n，平摊到每次追加不到 2 步。
        //        单次追加最坏要搬 O(n) 个元素，但“最坏的那次”之后必然跟着很长一段便宜的操作，
        //        把它们放在一起平均，才是有意义的口径——这就是“均摊 O(1)”。
        // [对比] 容量只加 1 时，总搬移是 0 + 1 + 2 + … + (n-1) = n(n-1)/2，均摊下来每次 O(n)。
        System.out.println("翻倍策略：n = 65536 时总共 " + (65536 + copiesWhenDoubling(65536)) + " 步，不到 2n = " + 2 * 65536);
        // -> 输出: 翻倍策略：n = 65536 时总共 131071 步，不到 2n = 131072
    }

    // ---------------------------------------------------------------- 6. 最好 / 平均 / 最坏

    /** 线性查找，返回为了找到 target 做了多少次比较（找不到就是 n 次）。 */
    static int linearSearchSteps(int[] a, int target) {
        int steps = 0;
        for (int x : a) {
            steps++;
            if (x == target) {
                return steps;
            }
        }
        return steps;
    }

    static void demoBestWorst() {
        int[] data = {4, 8, 15, 16, 23, 42};
        System.out.println("数组：" + java.util.Arrays.toString(data) + "，线性查找的比较次数：");
        // -> 输出: 数组：[4, 8, 15, 16, 23, 42]，线性查找的比较次数：
        System.out.println("找 4（在第 0 个）：" + linearSearchSteps(data, 4) + " 次 ← 最好情况 Ω(1)");
        // -> 输出: 找 4（在第 0 个）：1 次 ← 最好情况 Ω(1)
        System.out.println("找 16（在中间）：" + linearSearchSteps(data, 16) + " 次");
        // -> 输出: 找 16（在中间）：4 次
        System.out.println("找 99（不存在）：" + linearSearchSteps(data, 99) + " 次 ← 最坏情况 O(n)");
        // -> 输出: 找 99（不存在）：6 次 ← 最坏情况 O(n)
        System.out.println("不做说明时，“线性查找是 O(n)”指的是最坏情况；存在且等概率时平均约 n/2 次，仍是 O(n)");
        // -> 输出: 不做说明时，“线性查找是 O(n)”指的是最坏情况；存在且等概率时平均约 n/2 次，仍是 O(n)

        System.out.println("\n常见复杂度速查（记住每个阶对应的典型操作）：");
        // -> 输出: 常见复杂度速查（记住每个阶对应的典型操作）：
        String[][] rows = {
                {"O(1)",      "数组按下标访问、哈希表查找（平均）、栈的入栈出栈"},
                {"O(log n)",  "二分查找、平衡树的查找 / 插入 / 删除、堆的插入与弹出"},
                {"O(n)",      "遍历一遍、线性查找、单层循环"},
                {"O(n log n)", "归并排序、快速排序（平均）、堆排序；也是比较排序的下界"},
                {"O(n²)",     "双重循环、冒泡 / 插入 / 选择排序"},
                {"O(2ⁿ)",     "朴素递归求斐波那契、枚举全部子集"}
        };
        for (String[] row : rows) {
            System.out.printf("%-11s %s%n", row[0], row[1]);
            // -> 输出: O(1)        数组按下标访问、哈希表查找（平均）、栈的入栈出栈
            // -> 输出: O(log n)    二分查找、平衡树的查找 / 插入 / 删除、堆的插入与弹出
            // -> 输出: O(n)        遍历一遍、线性查找、单层循环
            // -> 输出: O(n log n)  归并排序、快速排序（平均）、堆排序；也是比较排序的下界
            // -> 输出: O(n²)       双重循环、冒泡 / 插入 / 选择排序
            // -> 输出: O(2ⁿ)       朴素递归求斐波那契、枚举全部子集
        }
    }

    // ---------------------------------------------------------------- 基准计时

    /**
     * 基准计时（./jw bench 01）：实测 O(n) 的求和与 O(n²) 的双重循环在各 n 下的耗时。
     *
     * <p>[注意] 绝对毫秒数与机器、JVM 预热有关，每次都不一样，所以下面的标注是“输出示意”。
     *           要看的是规律：n 翻倍时，O(n) 的耗时大致翻倍，O(n²) 的耗时大致变成 4 倍。
     */
    static void bench() {
        System.out.println("基准计时：每个规模跑 5 次取中位数（毫秒）。两种算法规模不同：O(n²) 太慢，只给它 1/100 的规模");
        // -> 输出示意: 基准计时：每个规模跑 5 次取中位数（毫秒）。两种算法规模不同：O(n²) 太慢，只给它 1/100 的规模
        System.out.println("n           O(n) 求和        n/100       O(n²) 双重循环");
        // -> 输出示意: n           O(n) 求和        n/100       O(n²) 双重循环
        double prevLinear = 0;
        double prevSquare = 0;
        for (int n : new int[]{200_000, 400_000, 800_000, 1_600_000}) {
            int[] data = new int[n];
            // [避坑] 计算结果必须“被使用”：否则 JIT 发现结果没人要，会把整个循环当死代码删掉，测出来永远是 0。
            //        把结果累加进一个 volatile 字段（俗称“黑洞”），编译器就没法优化掉了。
            double linear = medianMillis(() -> sink += sumAll(data).value());
            double square = medianMillis(() -> sink += pairwise(new int[n / 100]));
            String trend = prevLinear == 0 ? "" : String.format("   ×%.1f / ×%.1f", linear / prevLinear, square / prevSquare);
            System.out.printf("%-10d %12.3f %10d %17.3f%s%n", n, linear, n / 100, square, trend);
            // -> 输出示意: 1600000        0.384      16000            54.264   ×2.3 / ×4.1
            prevLinear = linear;
            prevSquare = square;
        }
        System.out.println("最右列是相对上一行的倍数：n 翻倍时 O(n) 约 ×2、O(n²) 约 ×4 —— 这就是用实验验证增长阶");
        // -> 输出示意: 最右列是相对上一行的倍数：n 翻倍时 O(n) 约 ×2、O(n²) 约 ×4 —— 这就是用实验验证增长阶
    }

    /** O(n²)：对每一对 (i, j) 做一次工作。 */
    static long pairwise(int[] a) {
        long hits = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < a.length; j++) {
                hits += a[i] + a[j];
            }
        }
        return hits;
    }

    /** 接收计时任务的计算结果，防止 JIT 把“没人用的计算”整段删除（见 bench()）。 */
    static volatile long sink;

    /**
     * 先空跑 300 毫秒等 JIT 预热，再跑 5 次取中位数。
     *
     * <p>[原理] Java 代码一开始是解释执行的，被执行成千上万次之后 JIT 才会把它编译成机器码（可能快几十倍）。
     *           不预热就计时，测到的是“解释执行”的速度：第一次 1 毫秒、第二次 0.08 毫秒，数据根本没法比。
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
        java.util.Arrays.sort(samples);
        return samples[samples.length / 2];
    }
}
