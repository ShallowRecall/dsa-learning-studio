// ============================================================================
// 第 09 课：二分查找 —— 边界、旋转与二分答案
// ============================================================================
// 学习目标：
//   1. 用“不变量”的思路写出不会错的二分查找：目标若存在，必在 [lo, hi] 内
//   2. 会求左边界 / 右边界（lowerBound / upperBound），正确处理含重复元素的有序数组
//   3. 认识三个高频坑：区间开闭与循环条件不配套、hi = mid 死循环、中点溢出；会用 Arrays.binarySearch
//   4. 会在旋转过的有序数组里查找：先判断哪一半是有序的
//   5. 理解“二分答案”：答案空间单调时，把“求最小值”变成“判定 + 二分”
//
// 运行方式：
//   ./jw run 09          （等价于 java -ea lessons/09_binary_search/BinarySearchDemo.java）
//   ./jw bench 09        基准计时：n = 400 万 / 800 万 / 1600 万时，线性扫描 vs 二分查找
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

public class BinarySearchDemo {

    public static void main(String[] args) {
        // bench 是独立入口：计时结果与机器有关，不参与输出比对（见文件末尾的 bench()）
        if (args.length > 0 && args[0].equals("bench")) {
            bench();
            return;
        }

        System.out.println("\n=== 1. 基本二分：守住不变量“目标若存在，必在 [lo, hi] 内” ===");
        // -> 输出: === 1. 基本二分：守住不变量“目标若存在，必在 [lo, hi] 内” ===
        demoBasic();

        System.out.println("\n=== 2. 左边界与右边界：含重复元素的数组 ===");
        // -> 输出: === 2. 左边界与右边界：含重复元素的数组 ===
        demoBounds();

        System.out.println("\n=== 3. 三个高频坑：区间开闭、死循环、中点溢出 ===");
        // -> 输出: === 3. 三个高频坑：区间开闭、死循环、中点溢出 ===
        demoPitfalls();

        System.out.println("\n=== 4. Arrays.binarySearch：找不到时返回什么 ===");
        // -> 输出: === 4. Arrays.binarySearch：找不到时返回什么 ===
        demoLibrary();

        System.out.println("\n=== 5. 在旋转过的有序数组里查找 ===");
        // -> 输出: === 5. 在旋转过的有序数组里查找 ===
        demoRotated();

        System.out.println("\n=== 6. 二分答案：把“求最小”变成“判定 + 二分” ===");
        // -> 输出: === 6. 二分答案：把“求最小”变成“判定 + 二分” ===
        demoBinaryAnswer();
    }

    // ---------------------------------------------------------------- 1. 基本二分

    /** 闭区间写法；trace 为 true 时每轮报告 lo / hi / mid，方便对照不变量。[复杂度] 时间 O(log n)，额外空间 O(1) */
    static int binarySearch(int[] a, int target, boolean trace) {
        int lo = 0, hi = a.length - 1;              // [lo, hi] 是闭区间：hi 取最后一个元素的下标
        while (lo <= hi) {                          // 闭区间非空的条件是 lo <= hi
            rounds++;                               // bench 用：累计比较了多少轮（每轮一次比较）
            int mid = lo + (hi - lo) / 2;           // [避坑] 不写 (lo + hi) / 2，原因见第 3 节
            int cmp = Integer.compare(a[mid], target);  // [语法] compare：小于返回 -1，等于返回 0，大于返回 1
            if (trace) {
                String verdict = cmp == 0 ? "命中" : cmp < 0 ? "去右半 [" + (mid + 1) + ", " + hi + "]" : "去左半 [" + lo + ", " + (mid - 1) + "]";
                System.out.println("  lo=" + lo + " hi=" + hi + " mid=" + mid + "：a[mid]=" + a[mid] + (cmp == 0 ? " = " : cmp < 0 ? " < " : " > ") + target + "，" + verdict);
                // -> 输出:   lo=0 hi=9 mid=4：a[mid]=16 < 23，去右半 [5, 9]
                // -> 输出:   lo=5 hi=9 mid=7：a[mid]=56 > 23，去左半 [5, 6]
                // -> 输出:   lo=5 hi=6 mid=5：a[mid]=23 = 23，命中
                // -> 输出:   lo=0 hi=9 mid=4：a[mid]=16 < 20，去右半 [5, 9]
                // -> 输出:   lo=5 hi=9 mid=7：a[mid]=56 > 20，去左半 [5, 6]
                // -> 输出:   lo=5 hi=6 mid=5：a[mid]=23 > 20，去左半 [5, 4]
            }
            // [原理] 每一轮都在维持不变量：更新后的 [lo, hi] 仍然“若 target 存在就一定在里面”，而且严格变小。
            //        区间每轮最多剩一半，所以最多 log₂n + 1 轮，这就是 O(log n) 的由来。
            if (cmp == 0) return mid;
            if (cmp < 0) lo = mid + 1;              // a[mid] 太小：它和左边都不可能是答案，整块扔掉
            else hi = mid - 1;                      // a[mid] 太大：它和右边都扔掉
        }
        if (trace) {
            System.out.println("  循环结束：lo=" + lo + " > hi=" + hi + "，区间为空，target 不在数组里，返回 -1");
            // -> 输出:   循环结束：lo=5 > hi=4，区间为空，target 不在数组里，返回 -1
        }
        return -1;
    }

    /** 闭区间二分的最坏轮数：每轮都去右半（右半不比左半小），直到区间为空。 */
    static int worstRounds(int n) {
        int rounds = 0;
        for (int lo = 0, hi = n - 1; lo <= hi; rounds++) {
            lo = lo + (hi - lo) / 2 + 1;
        }
        return rounds;
    }

    static void demoBasic() {
        int[] a = {2, 5, 8, 12, 16, 23, 38, 56, 72, 91};
        System.out.println("在有序数组 " + java.util.Arrays.toString(a) + " 里查找 23：每轮只比较一次，就能确定地扔掉大约一半");
        // -> 输出: 在有序数组 [2, 5, 8, 12, 16, 23, 38, 56, 72, 91] 里查找 23：每轮只比较一次，就能确定地扔掉大约一半
        binarySearch(a, 23, true);
        System.out.println("查找 20：");
        // -> 输出: 查找 20：
        binarySearch(a, 20, true);
        System.out.println("最坏情况的比较轮数：n = 10 → " + worstRounds(10) + "，n = 1000000 → " + worstRounds(1_000_000) + "，n = 2^30 → " + worstRounds(1 << 30));
        // -> 输出: 最坏情况的比较轮数：n = 10 → 4，n = 1000000 → 20，n = 2^30 → 31
    }

    // ---------------------------------------------------------------- 2. 左右边界

    /** 第一个 >= target 的下标；全都不满足时返回 a.length（也就是 target 的插入点）。[复杂度] 时间 O(log n)，额外空间 O(1) */
    static int lowerBound(int[] a, int target) {
        int lo = 0, hi = a.length;                  // [lo, hi) 半开区间：hi 取 a.length，是“最后一个下标 + 1”
        while (lo < hi) {                           // 半开区间非空的条件是 lo < hi
            int mid = lo + (hi - lo) / 2;
            if (a[mid] < target) {
                lo = mid + 1;                       // mid 太小：它和左边都不可能是答案
            } else {
                hi = mid;                           // [原理] a[mid] >= target：mid 自己可能就是答案，不能扔，所以是 hi = mid 而不是 mid - 1
            }
        }
        return lo;                                  // lo == hi：第一个 >= target 的位置
    }

    /** 第一个 > target 的下标。与 lowerBound 只差一个比较符：< 换成 <=。[复杂度] 时间 O(log n)，额外空间 O(1) */
    static int upperBound(int[] a, int target) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] <= target) lo = mid + 1;     // 等于 target 的也要越过：继续往右找
            else hi = mid;
        }
        return lo;
    }

    static void demoBounds() {
        int[] a = {1, 3, 3, 3, 5, 5, 8, 8, 8, 10};
        System.out.println("含重复元素的升序数组：" + java.util.Arrays.toString(a));
        // -> 输出: 含重复元素的升序数组：[1, 3, 3, 3, 5, 5, 8, 8, 8, 10]
        for (int target : new int[]{3, 5, 8, 7, 0, 100}) {
            int lower = lowerBound(a, target);
            int upper = upperBound(a, target);
            System.out.println("target=" + target + "：lowerBound=" + lower + "，upperBound=" + upper + "，等于它的下标区间 [" + lower + ", " + upper + ")，共 " + (upper - lower) + " 个");
            // -> 输出: target=3：lowerBound=1，upperBound=4，等于它的下标区间 [1, 4)，共 3 个
            // -> 输出: target=5：lowerBound=4，upperBound=6，等于它的下标区间 [4, 6)，共 2 个
            // -> 输出: target=8：lowerBound=6，upperBound=9，等于它的下标区间 [6, 9)，共 3 个
            // -> 输出: target=7：lowerBound=6，upperBound=6，等于它的下标区间 [6, 6)，共 0 个
            // -> 输出: target=0：lowerBound=0，upperBound=0，等于它的下标区间 [0, 0)，共 0 个
            // -> 输出: target=100：lowerBound=10，upperBound=10，等于它的下标区间 [10, 10)，共 0 个
        }
    }

    // ---------------------------------------------------------------- 3. 三个坑

    static void demoPitfalls() {
        // 坑 1：边界按半开区间取（hi = a.length），循环条件却抄了闭区间的 lo <= hi
        int[] a = {1, 3, 5};
        int lo = 0, hi = a.length, target = 7;      // target 比所有元素都大：lo 会一路走到 3
        String symptom;
        try {
            while (lo <= hi) {                      // 错：半开区间应该用 lo < hi
                int mid = lo + (hi - lo) / 2;       // lo = hi = 3 时 mid = 3
                if (a[mid] < target) lo = mid + 1;
                else hi = mid;
            }
            symptom = "没有报错，返回 " + lo;
        } catch (ArrayIndexOutOfBoundsException e) {
            symptom = "lo = hi = " + hi + " 时仍进入循环，a[" + hi + "] 越界，抛出 " + e.getClass().getSimpleName();
        }
        System.out.println("坑 1 区间与循环条件不配套：" + symptom + "。正确做法：闭区间 [lo, hi] 配 lo <= hi 与 hi = mid - 1，半开区间 [lo, hi) 配 lo < hi 与 hi = mid，选定一套别混用");
        // -> 输出: 坑 1 区间与循环条件不配套：lo = hi = 3 时仍进入循环，a[3] 越界，抛出 ArrayIndexOutOfBoundsException。正确做法：闭区间 [lo, hi] 配 lo <= hi 与 hi = mid - 1，半开区间 [lo, hi) 配 lo < hi 与 hi = mid，选定一套别混用

        // 坑 2：在闭区间上求 lowerBound，却把右边界写成 hi = mid
        a = new int[]{1, 3, 5, 7};
        lo = 0;
        hi = a.length - 1;
        target = 3;
        int steps = 0;
        while (lo <= hi && steps < 1000) {          // 设步数上限，免得真的卡死
            int mid = lo + (hi - lo) / 2;
            steps++;
            if (a[mid] < target) lo = mid + 1;
            else hi = mid;                          // 错：lo == hi == mid 时区间不再缩小
        }
        System.out.println("坑 2 hi = mid 死循环：闭区间上求 lowerBound 时写成 hi = mid，lo = hi = mid 之后区间再也缩不小，跑满 " + steps + " 步上限才被迫停下。正确做法：每一轮都要把 mid 自己扔掉，闭区间写 hi = mid - 1；想保留 mid（它可能就是答案）就改用半开区间");
        // -> 输出: 坑 2 hi = mid 死循环：闭区间上求 lowerBound 时写成 hi = mid，lo = hi = mid 之后区间再也缩不小，跑满 1000 步上限才被迫停下。正确做法：每一轮都要把 mid 自己扔掉，闭区间写 hi = mid - 1；想保留 mid（它可能就是答案）就改用半开区间

        // 坑 3：数组很大时 (lo + hi) 会超出 int 范围
        lo = 800_000_000;
        hi = 1_500_000_000;
        System.out.println("坑 3 中点溢出：lo = " + lo + "、hi = " + hi + " 时 (lo + hi) / 2 = " + (lo + hi) / 2 + "，相加超过 int 上限 2147483647，回绕成了负数");
        // -> 输出: 坑 3 中点溢出：lo = 800000000、hi = 1500000000 时 (lo + hi) / 2 = -997483648，相加超过 int 上限 2147483647，回绕成了负数
        System.out.println("正确做法：lo + (hi - lo) / 2 = " + (lo + (hi - lo) / 2) + "；JDK 的 Arrays.binarySearch 用 (lo + hi) >>> 1 = " + ((lo + hi) >>> 1) + "（无符号右移，溢出了也算得对）");
        // -> 输出: 正确做法：lo + (hi - lo) / 2 = 1150000000；JDK 的 Arrays.binarySearch 用 (lo + hi) >>> 1 = 1150000000（无符号右移，溢出了也算得对）
    }

    // ---------------------------------------------------------------- 4. 标准库

    static void demoLibrary() {
        int[] a = {2, 5, 8, 12, 16, 23, 38, 56, 72, 91};
        int hit = java.util.Arrays.binarySearch(a, 23);
        int miss = java.util.Arrays.binarySearch(a, 20);
        int tooLarge = java.util.Arrays.binarySearch(a, 100);
        // [原理] 找不到时返回 -(插入点) - 1（JDK 源码里就是 return -(low + 1)）：负号表示“没找到”，取反再减 1 就还原出插入点。
        //        一个 int 同时说清了“在不在”和“该插在哪”，也保证了“返回值 >= 0 当且仅当找到了”。
        System.out.println("找到：查 23 → " + hit + "。找不到：查 20 → " + miss + "，插入点 = -(" + miss + ") - 1 = " + (-miss - 1) + "（20 在 16 和 23 之间）；查 100 → " + tooLarge + "，插入点 " + (-tooLarge - 1) + " = a.length");
        // -> 输出: 找到：查 23 → 5。找不到：查 20 → -6，插入点 = -(-6) - 1 = 5（20 在 16 和 23 之间）；查 100 → -11，插入点 10 = a.length
        // [避坑] 有重复元素时，它只保证“返回其中一个”，不保证是第一个；要左边界 / 右边界请手写 lowerBound / upperBound。
        System.out.println("有重复：在 [1, 3, 3, 3, 5] 里查 3，这次返回 " + java.util.Arrays.binarySearch(new int[]{1, 3, 3, 3, 5}, 3) + "，并不是第一个 —— 要“第一个”请用 lowerBound");
        // -> 输出: 有重复：在 [1, 3, 3, 3, 5] 里查 3，这次返回 2，并不是第一个 —— 要“第一个”请用 lowerBound
        // [避坑] 前提是有序。在无序数组上它不报错，只会安静地给一个没有意义的答案。
        System.out.println("无序：在 [5, 2, 8] 里查 5（明明存在），返回 " + java.util.Arrays.binarySearch(new int[]{5, 2, 8}, 5) + " —— 没排序就二分，结果不可信");
        // -> 输出: 无序：在 [5, 2, 8] 里查 5（明明存在），返回 -3 —— 没排序就二分，结果不可信
    }

    // ---------------------------------------------------------------- 5. 旋转数组

    /**
     * 在旋转过（无重复值）的升序数组里查找。[复杂度] 时间 O(log n)，额外空间 O(1)
     * [原理] 用 mid 把数组切成两半，断点（最小值）只落在其中一半里，所以两半中至少有一半是有序的。
     *         先判断是不是左半有序（a[lo] <= a[mid]），再看 target 落不落在“有序的那一半”的数值范围里。
     */
    static int searchRotated(int[] a, int target, boolean trace) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            boolean leftSorted = a[lo] <= a[mid];   // 左半 [lo, mid] 有序；否则右半 [mid, hi] 一定有序
            boolean inside = leftSorted ? a[lo] <= target && target < a[mid] : a[mid] < target && target <= a[hi];
            if (trace) {
                String verdict = a[mid] == target ? "a[mid] 就是 target，命中" : inside ? "target 落在其中 → 只查这一半" : "target 不在其中 → 只查另一半";
                System.out.println("  lo=" + lo + " hi=" + hi + " mid=" + mid + "：" + (leftSorted ? "左半 [" + a[lo] + ", " + a[mid] + "]" : "右半 [" + a[mid] + ", " + a[hi] + "]") + " 有序，" + verdict);
                // -> 输出:   lo=0 hi=7 mid=3：左半 [30, 45] 有序，target 不在其中 → 只查另一半
                // -> 输出:   lo=4 hi=7 mid=5：右半 [15, 25] 有序，target 落在其中 → 只查这一半
                // -> 输出:   lo=6 hi=7 mid=6：左半 [20, 20] 有序，a[mid] 就是 target，命中
            }
            if (a[mid] == target) return mid;
            if (inside == leftSorted) hi = mid - 1; // 四种情况归并：落在有序的左半、或不在有序的右半 → 去左半
            else lo = mid + 1;                      // 其余两种（落在有序的右半、或不在有序的左半）→ 去右半
        }
        return -1;
    }

    static void demoRotated() {
        int[] rotated = {30, 35, 40, 45, 50, 15, 20, 25};
        System.out.println("升序数组 [15, 20, 25, 30, 35, 40, 45, 50] 从中间切开、前后两段交换，得到旋转数组 " + java.util.Arrays.toString(rotated) + "。查找 20：");
        // -> 输出: 升序数组 [15, 20, 25, 30, 35, 40, 45, 50] 从中间切开、前后两段交换，得到旋转数组 [30, 35, 40, 45, 50, 15, 20, 25]。查找 20：
        searchRotated(rotated, 20, true);
        System.out.println("查找 35 → 下标 " + searchRotated(rotated, 35, false) + "；查找 42 → " + searchRotated(rotated, 42, false) + "（不存在）");
        // -> 输出: 查找 35 → 下标 1；查找 42 → -1（不存在）
    }

    // ---------------------------------------------------------------- 6. 二分答案

    /** 判定函数的基础：以速度 k 吃完所有香蕉要几小时（每堆需要 ceil(pile / k) 小时）。[复杂度] 时间 O(n)，额外空间 O(1) */
    static long hoursNeeded(int[] piles, int k) {
        long hours = 0;                             // [避坑] piles[i] 可达 10^9、堆数可达 10^4，总小时数会超出 int：必须用 long
        for (int pile : piles) {
            hours += (pile - 1) / k + 1;            // 向上取整：等价于 Math.ceil(pile / k)，而且不会因为相加而溢出
        }
        return hours;
    }

    /** 在速度范围 [1, 最大的一堆] 上二分，找第一个“来得及”的速度。[复杂度] 时间 O(n log maxPile)，额外空间 O(1) */
    static int minEatingSpeed(int[] piles, int h, boolean trace) {
        int lo = 1, hi = 1;                         // 最慢是 1；最快也就是一小时吃光最大的一堆，再快没有意义
        for (int pile : piles) {
            hi = Math.max(hi, pile);
        }
        while (lo < hi) {                           // 答案空间单调：找第一个 true，就是 lowerBound 的写法
            int mid = lo + (hi - lo) / 2;
            long hours = hoursNeeded(piles, mid);   // 判定一次：O(n)
            if (trace) {
                System.out.println("  lo=" + lo + " hi=" + hi + " mid=" + mid + "：以速度 " + mid + " 吃要 " + hours + " 小时，" + (hours <= h ? "来得及，更慢也许也行 → hi = mid" : "来不及，必须更快 → lo = mid + 1"));
                // -> 输出:   lo=1 hi=11 mid=6：以速度 6 吃要 6 小时，来得及，更慢也许也行 → hi = mid
                // -> 输出:   lo=1 hi=6 mid=3：以速度 3 吃要 10 小时，来不及，必须更快 → lo = mid + 1
                // -> 输出:   lo=4 hi=6 mid=5：以速度 5 吃要 8 小时，来得及，更慢也许也行 → hi = mid
                // -> 输出:   lo=4 hi=5 mid=4：以速度 4 吃要 8 小时，来得及，更慢也许也行 → hi = mid
            }
            if (hours <= h) hi = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    static void demoBinaryAnswer() {
        int[] piles = {3, 6, 7, 11};
        int h = 8;
        StringBuilder flags = new StringBuilder();
        for (int k = 1; k <= 11; k++) {             // 速度的可能取值：1 到最大的一堆 11
            flags.append(hoursNeeded(piles, k) <= h ? "T " : "F ");
        }
        System.out.println("piles = " + java.util.Arrays.toString(piles) + "，要在 " + h + " 小时内吃完。判定函数“速度 k 能否吃完”，k = 1 ~ 11 依次是：" + flags + "← 单调：一旦变成 T 就不再变回 F，所以最小的可行速度就是第一个 T");
        // -> 输出: piles = [3, 6, 7, 11]，要在 8 小时内吃完。判定函数“速度 k 能否吃完”，k = 1 ~ 11 依次是：F F F T T T T T T T T ← 单调：一旦变成 T 就不再变回 F，所以最小的可行速度就是第一个 T
        System.out.println("于是在速度 k 上做一次 lowerBound：");
        // -> 输出: 于是在速度 k 上做一次 lowerBound：
        int answer = minEatingSpeed(piles, h, true);
        System.out.println("循环结束时 lo = hi = " + answer + "：最小速度是 " + answer);
        // -> 输出: 循环结束时 lo = hi = 4：最小速度是 4
        System.out.println("套路：确定答案范围 [lo, hi] → 写判定函数 → 确认它单调 → 二分找第一个可行值。代价 = O(log 值域) × 判定一次的代价");
        // -> 输出: 套路：确定答案范围 [lo, hi] → 写判定函数 → 确认它单调 → 二分找第一个可行值。代价 = O(log 值域) × 判定一次的代价
    }

    // ---------------------------------------------------------------- 基准计时

    /** 线性扫描每轮实测的查找次数：它太慢，只测这么多次，再按次数换算成 1000 次（二分查找每轮实测 1000 次）。 */
    static final int LINEAR_QUERIES = 40;

    /**
     * queries 次查找里的第 q 次，目标所在的下标：等距铺满 [0, n)，平均值恰好是 n / 2。
     * [避坑] 间距必须跟着查询次数走。若固定按 1000 次来算、实际只查 40 次，目标就全挤在数组最前面 4%，
     *        线性扫描会被“测快”二十多倍，而且趋势照旧看着合理——这类错误光看输出发现不了。
     */
    static int targetIndex(int n, int q, int queries) {
        return q * (n / queries) + n / (2 * queries);
    }

    static int linearScan(int[] a, int target) {
        for (int i = 0; i < a.length; i++) {
            if (a[i] == target) return i;
        }
        return -1;
    }

    /** 做 queries 次查找（数组里存的就是 0 ~ n-1，所以目标值 = 目标下标），返回命中下标之和：结果得有人用，JIT 才不会删掉计算。 */
    static long searchMany(int[] a, int queries, boolean linear) {
        long acc = 0;
        for (int q = 0; q < queries; q++) {
            int target = targetIndex(a.length, q, queries);
            acc += linear ? linearScan(a, target) : binarySearch(a, target, false);
        }
        return acc;
    }

    /** 接收计时任务的计算结果，防止 JIT 把“没人用的计算”整段删除（见 bench()）。 */
    static volatile long sink;

    /** binarySearch 的比较轮数计数器，bench 先清零再跑一遍来数（见 bench()）。 */
    static long rounds;

    /**
     * 基准计时（./jw bench 09）：在 n 个有序整数里各做 1000 次查找，线性扫描 vs 二分查找。
     * [注意] 绝对毫秒数与机器、JVM 预热有关，每次都不一样，所以下面的标注是“输出示意”。要看的是规律：
     *        n 翻倍时，线性扫描的比较次数和耗时都大致翻倍；二分查找只多比较一次左右、耗时几乎不变。
     *        二分查找 1000 次只要几十微秒，计时噪声比信号还大，所以倍数用“比较次数”来算（与机器无关）。
     */
    static void bench() {
        System.out.println("基准计时：在 n 个有序整数里各做 1000 次查找，每个规模跑 5 次取中位数");
        // -> 输出示意: 基准计时：在 n 个有序整数里各做 1000 次查找，每个规模跑 5 次取中位数
        System.out.println("线性扫描太慢，每轮只实测 " + LINEAR_QUERIES + " 次再换算成 1000 次。cmp = 平均比较次数（与机器无关），ms = 1000 次查找的耗时");
        // -> 输出示意: 线性扫描太慢，每轮只实测 40 次再换算成 1000 次。cmp = 平均比较次数（与机器无关），ms = 1000 次查找的耗时
        String row = "%-10s %11s %11s %11s %11s%n";
        System.out.printf(row, "n", "linear:cmp", "linear:ms", "binary:cmp", "binary:ms");
        // -> 输出示意: n           linear:cmp   linear:ms  binary:cmp   binary:ms
        double prevLinear = 0;
        StringBuilder trend = new StringBuilder();
        long linearCmp = 0;
        double binaryCmp = 0;
        for (int n : new int[]{4_000_000, 8_000_000, 16_000_000}) {
            int[] data = new int[n];
            for (int i = 0; i < n; i++) {
                data[i] = i;                        // 有序整数 0 ~ n-1
            }
            linearCmp = n / 2 + 1;                  // 目标的平均下标是 n / 2，再加上命中那一次比较
            rounds = 0;
            searchMany(data, 1000, false);          // 不计时地跑一遍，只为数出二分查找的平均比较轮数
            binaryCmp = rounds / 1000.0;
            double linear = medianMillis(() -> sink += searchMany(data, LINEAR_QUERIES, true)) * (1000.0 / LINEAR_QUERIES);
            double binary = medianMillis(() -> sink += searchMany(data, 1000, false));
            System.out.printf(row, n, linearCmp, String.format(java.util.Locale.ROOT, "%.1f", linear),
                    String.format(java.util.Locale.ROOT, "%.2f", binaryCmp), String.format(java.util.Locale.ROOT, "%.4f", binary));
            // -> 输出示意: 16000000       8000001       875.6       22.99      0.0495
            if (prevLinear > 0) {
                trend.append(String.format(java.util.Locale.ROOT, " ×%.1f", linear / prevLinear));
            }
            prevLinear = linear;
        }
        System.out.println("结论：线性扫描的比较次数随 n 成倍增长，耗时也一样（" + trend + "）；二分查找平均只要 "
                + String.format(java.util.Locale.ROOT, "%.1f", binaryCmp) + " 次比较，少比较约 " + (long) (linearCmp / binaryCmp) + " 倍");
        // -> 输出示意: 结论：线性扫描的比较次数随 n 成倍增长，耗时也一样（ ×2.0 ×2.0）；二分查找平均只要 23.0 次比较，少比较约 348053 倍
    }

    /**
     * 先空跑 300 毫秒等 JIT 预热，再跑 5 次取中位数。
     * [原理] Java 代码一开始是解释执行的，被执行成千上万次之后 JIT 才会把它编译成机器码（可能快几十倍）。
     *        不预热就计时，测到的是“解释执行”的速度，数据根本没法比；取中位数而不是平均数，是为了不被系统的偶尔抖动带偏。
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

// ============================================================================
// 本课速记卡片（Cheat Sheet）
//   1. 二分查找的前提是“有序或单调”：每比较一次，能确定地扔掉一半，所以是 O(log n)。
//   2. 闭区间 [lo, hi] 配 lo <= hi、hi = mid - 1；半开区间 [lo, hi) 配 lo < hi、hi = mid。选定一套，别混用。
//   3. lowerBound = 第一个 >= target 的下标，upperBound = 第一个 > target 的下标；等于 target 的区间是 [lowerBound, upperBound)。
//   4. 中点写 lo + (hi - lo) / 2；Arrays.binarySearch 找不到时返回 -(插入点) - 1，而且要求有序、无重复才好用。
//   5. 二分答案：答案空间单调时，写一个判定函数，再在答案范围上二分找“第一个可行值”。
//   6. 二分查找靠“有序”每次砍半；下一课换一种结构——二叉树，用树高来换 log n：../10_binary_tree/
// ============================================================================
