// ============================================================================
// 第 08 课：排序全景 —— 从 O(n²) 到线性
// ============================================================================
// 学习目标：
//   1. 手写三种 O(n²) 排序（选择 / 插入 / 冒泡），理解“比较次数”与“移动次数”为什么不同
//   2. 掌握归并排序与快速排序：分治的两种角度（先分后合、先分区再递归）
//   3. 会用堆排序与计数排序，理解“比较排序的下界”以及非比较排序为什么能线性
//   4. 理解稳定性，会用 Arrays.sort 与 Comparator，并知道 Java 内置排序各自用的算法
//
// 运行方式：
//   ./jw run 08            （等价于 java -ea lessons/08_sorting/SortingDemo.java）
//   ./jw bench 08          基准计时：各算法在不同规模、不同输入下的耗时
//   ./jw selftest 08       运行课程自带的测试：每种排序都与 Arrays.sort 对拍
// ============================================================================

public class SortingDemo {

    /** 统计一次排序做了多少次比较、多少次元素移动（写入数组的次数）。 */
    static final class Counter {
        long compares;
        long moves;

        @Override
        public String toString() {
            return "比较 " + compares + " 次，移动 " + moves + " 次";
        }
    }

    /** 稳定性演示用的记录类型：只按 score 排序，观察同分的人是否保持原来的先后。 */
    record Student(String name, int score) {
        @Override
        public String toString() {
            return name + "(" + score + ")";
        }
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("bench")) {
            bench();
            return;
        }

        System.out.println("\n=== 1. 三种 O(n²) 排序：比较次数与移动次数 ===");
        // -> 输出: === 1. 三种 O(n²) 排序：比较次数与移动次数 ===
        demoQuadratic();

        System.out.println("\n=== 2. 归并排序：先分后合，怎样都是 O(n log n) ===");
        // -> 输出: === 2. 归并排序：先分后合，怎样都是 O(n log n) ===
        demoMergeSort();

        System.out.println("\n=== 3. 快速排序：分得好是 O(n log n)，分得差是 O(n²) ===");
        // -> 输出: === 3. 快速排序：分得好是 O(n log n)，分得差是 O(n²) ===
        demoQuickSort();

        System.out.println("\n=== 4. 堆排序与计数排序 ===");
        // -> 输出: === 4. 堆排序与计数排序 ===
        demoHeapAndCounting();

        System.out.println("\n=== 5. 稳定性：同分的人会不会换位 ===");
        // -> 输出: === 5. 稳定性：同分的人会不会换位 ===
        demoStability();

        System.out.println("\n=== 6. Java 内置排序：Arrays.sort 与 Comparator ===");
        // -> 输出: === 6. Java 内置排序：Arrays.sort 与 Comparator ===
        demoJavaSort();

        System.out.println("\n=== 7. 一张表总结 ===");
        // -> 输出: === 7. 一张表总结 ===
        demoSummary();
    }

    // ---------------------------------------------------------------- 1. O(n²) 三兄弟

    static void demoQuadratic() {
        int[] origin = {5, 2, 9, 1, 5, 6};
        // [对比] 三种都是双重循环，但“贵”的地方不一样：
        //   选择排序：比较次数固定为 n(n-1)/2，交换最多 n-1 次（移动最少）
        //   插入排序：比较与移动的次数都和“逆序对个数”成正比（输入越有序越快）
        //   冒泡排序：每交换一次只消掉一个逆序对，所以移动次数可能很多
        Counter c1 = new Counter();
        int[] a = origin.clone();
        selectionSort(a, c1);
        System.out.println("选择排序 " + java.util.Arrays.toString(origin) + " → " + java.util.Arrays.toString(a) + "  " + c1);
        // -> 输出: 选择排序 [5, 2, 9, 1, 5, 6] → [1, 2, 5, 5, 6, 9]  比较 15 次，移动 4 次

        Counter c2 = new Counter();
        a = origin.clone();
        insertionSort(a, c2);
        System.out.println("插入排序 " + java.util.Arrays.toString(origin) + " → " + java.util.Arrays.toString(a) + "  " + c2);
        // -> 输出: 插入排序 [5, 2, 9, 1, 5, 6] → [1, 2, 5, 5, 6, 9]  比较 9 次，移动 11 次

        Counter c3 = new Counter();
        a = origin.clone();
        bubbleSort(a, c3);
        System.out.println("冒泡排序 " + java.util.Arrays.toString(origin) + " → " + java.util.Arrays.toString(a) + "  " + c3);
        // -> 输出: 冒泡排序 [5, 2, 9, 1, 5, 6] → [1, 2, 5, 5, 6, 9]  比较 14 次，移动 6 次

        // [原理] 输入已经有序时，插入排序每趟只比较 1 次就停下，总共 n-1 次比较；剩下的移动只是把元素原位写回。
        int[] sorted = {1, 2, 3, 4, 5, 6};
        Counter cSorted = new Counter();
        insertionSort(sorted.clone(), cSorted);
        System.out.println("插入排序 × 已有序 [1, 2, 3, 4, 5, 6]  " + cSorted + "  ← 最好情况 O(n)");
        // -> 输出: 插入排序 × 已有序 [1, 2, 3, 4, 5, 6]  比较 5 次，移动 5 次  ← 最好情况 O(n)
        // 逆序输入是插入排序的最坏情况：比较次数达到 n(n-1)/2，每个元素都要一路挪到最前面
        int[] reversed = {6, 5, 4, 3, 2, 1};
        Counter cReversed = new Counter();
        insertionSort(reversed.clone(), cReversed);
        System.out.println("插入排序 × 逆序   [6, 5, 4, 3, 2, 1]  " + cReversed + "  ← 最坏情况 O(n²)");
        // -> 输出: 插入排序 × 逆序   [6, 5, 4, 3, 2, 1]  比较 15 次，移动 20 次  ← 最坏情况 O(n²)
    }

    /** 选择排序：每轮从未排序区找最小值，换到未排序区开头。不稳定。 */
    static void selectionSort(int[] a, Counter c) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                c.compares++;
                if (a[j] < a[min]) {
                    min = j;
                }
            }
            if (min != i) {
                swap(a, i, min);
                c.moves++;
            }
        }
    }

    /** 插入排序：把每个新元素插进前面已经有序的部分，像整理手里的扑克牌。稳定。 */
    static void insertionSort(int[] a, Counter c) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= 0) {
                c.compares++;
                if (a[j] <= key) {
                    break; // 遇到不大于 key 的元素，插入位置就在它后面
                }
                a[j + 1] = a[j]; // 比 key 大的元素整体右移一格
                c.moves++;
                j--;
            }
            a[j + 1] = key;
            c.moves++;
        }
    }

    /** 冒泡排序：相邻两两比较，把大的往后换；某一轮没有发生交换就提前结束。稳定。 */
    static void bubbleSort(int[] a, Counter c) {
        for (int end = a.length - 1; end > 0; end--) {
            boolean swapped = false;
            for (int j = 0; j < end; j++) {
                c.compares++;
                if (a[j] > a[j + 1]) {
                    swap(a, j, j + 1);
                    c.moves++;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    // ---------------------------------------------------------------- 2. 归并排序

    static void demoMergeSort() {
        int[] a = {8, 3, 5, 1, 9, 2, 7, 4};
        Counter c = new Counter();
        mergeSort(a.clone(), c);
        System.out.println("归并排序 [8, 3, 5, 1, 9, 2, 7, 4]  " + c + "  ← n log₂ n ≈ " + (int) (8 * Math.log(8) / Math.log(2)));
        // -> 输出: 归并排序 [8, 3, 5, 1, 9, 2, 7, 4]  比较 17 次，移动 24 次  ← n log₂ n ≈ 24
        // [原理] 8 个元素分 3 层（log₂ 8 = 3），每层合并总共搬运 8 个元素，所以移动次数 = 8 × 3 = 24。
        //        比较次数一定不超过移动次数：每次“取较小者”才比较一次。

        // [对比] 输入已经有序时归并排序照样要分 3 层、合并 3 层：最好 = 最坏 = 平均 = O(n log n)。
        int[] sorted = {1, 2, 3, 4, 5, 6, 7, 8};
        Counter cSorted = new Counter();
        mergeSort(sorted.clone(), cSorted);
        System.out.println("归并排序 × 已有序  " + cSorted + "  ← 与随机输入几乎一样，不会更快");
        // -> 输出: 归并排序 × 已有序  比较 12 次，移动 24 次  ← 与随机输入几乎一样，不会更快
    }

    /** [复杂度] 时间 O(n log n)；额外空间 O(n)（合并用的临时数组 + O(log n) 递归栈）。稳定。 */
    static void mergeSort(int[] a, Counter c) {
        mergeSort(a, 0, a.length - 1, c);
    }

    static void mergeSort(int[] a, int lo, int hi, Counter c) {
        if (lo >= hi) {
            return;
        }
        int mid = lo + (hi - lo) / 2;
        mergeSort(a, lo, mid, c);
        mergeSort(a, mid + 1, hi, c);
        merge(a, lo, mid, hi, c);
    }

    /** 把相邻的两段有序区间 a[lo..mid]、a[mid+1..hi] 合并成一段。 */
    static void merge(int[] a, int lo, int mid, int hi, Counter c) {
        int[] tmp = new int[hi - lo + 1];
        int i = lo;
        int j = mid + 1;
        int k = 0;
        while (i <= mid && j <= hi) {
            c.compares++;
            // [注意] 相等时取左边（<=）才能保证稳定：相等元素保持原来的先后顺序
            tmp[k++] = a[i] <= a[j] ? a[i++] : a[j++];
        }
        while (i <= mid) {
            tmp[k++] = a[i++];
        }
        while (j <= hi) {
            tmp[k++] = a[j++];
        }
        System.arraycopy(tmp, 0, a, lo, tmp.length);
        c.moves += tmp.length;
    }

    // ---------------------------------------------------------------- 3. 快速排序

    static void demoQuickSort() {
        Counter cRandom = new Counter();
        quickSort(new int[]{8, 3, 5, 1, 9, 2, 7, 4}, cRandom);
        System.out.println("快速排序（末尾为基准）× [8, 3, 5, 1, 9, 2, 7, 4]  " + cRandom);
        // -> 输出: 快速排序（末尾为基准）× [8, 3, 5, 1, 9, 2, 7, 4]  比较 13 次，移动 11 次
        // [避坑] 固定拿末尾当基准 + 输入已经有序：每次分区只能切下 1 个元素，递归 n 层，比较次数 n(n-1)/2。
        int n = 2000;
        Counter cSorted = new Counter();
        quickSort(sortedArray(n), cSorted);
        System.out.println("快速排序（末尾为基准）× 已有序的 " + n + " 个数  " + cSorted + "  ← 退化成 O(n²)");
        // -> 输出: 快速排序（末尾为基准）× 已有序的 2000 个数  比较 1999000 次，移动 2000999 次  ← 退化成 O(n²)
        Counter cRandomPivot = new Counter();
        quickSortRandomPivot(sortedArray(n), cRandomPivot);
        System.out.println("快速排序（随机基准）  × 已有序的 " + n + " 个数  " + cRandomPivot + "  ← 回到 O(n log n)");
        // -> 输出: 快速排序（随机基准）  × 已有序的 2000 个数  比较 23331 次，移动 12574 次  ← 回到 O(n log n)
        // [最佳实践] 随机选基准（或三数取中），让“坏输入”无法被刻意构造出来；有大量重复值时用三路分区。
    }

    static int[] sortedArray(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = i;
        }
        return a;
    }

    /** [复杂度] 平均 O(n log n)、最坏 O(n²)；额外空间 O(log n)（递归栈）。不稳定。 */
    static void quickSort(int[] a, Counter c) {
        quickSort(a, 0, a.length - 1, c);
    }

    static void quickSort(int[] a, int lo, int hi, Counter c) {
        if (lo >= hi) {
            return;
        }
        int p = partition(a, lo, hi, c); // a[p] 已在最终位置
        quickSort(a, lo, p - 1, c);
        quickSort(a, p + 1, hi, c);
    }

    /** 快速排序的随机基准版本：分区前先把随机位置的一个元素换到末尾。 */
    static void quickSortRandomPivot(int[] a, Counter c) {
        java.util.Random rnd = new java.util.Random(42); // 固定种子：结果可复现
        quickSortRandomPivot(a, 0, a.length - 1, c, rnd);
    }

    static void quickSortRandomPivot(int[] a, int lo, int hi, Counter c, java.util.Random rnd) {
        if (lo >= hi) {
            return;
        }
        int randomIndex = lo + rnd.nextInt(hi - lo + 1);
        swap(a, randomIndex, hi);
        int p = partition(a, lo, hi, c);
        quickSortRandomPivot(a, lo, p - 1, c, rnd);
        quickSortRandomPivot(a, p + 1, hi, c, rnd);
    }

    /**
     * Lomuto 分区：以 a[hi] 为基准，把小于基准的换到左边，最后让基准归位。
     * [原理] i 是“小于基准区”的右边界：遇到 a[j] < 基准就把它换进这个区，然后边界右移一格。
     */
    static int partition(int[] a, int lo, int hi, Counter c) {
        int pivot = a[hi];
        int i = lo;
        for (int j = lo; j < hi; j++) {
            c.compares++;
            if (a[j] < pivot) {
                swap(a, i, j);
                c.moves++;
                i++;
            }
        }
        swap(a, i, hi); // 基准归位：左边都不大于它，右边都不小于它
        c.moves++;
        return i;
    }

    // ---------------------------------------------------------------- 4. 堆排序与计数排序

    static void demoHeapAndCounting() {
        int[] origin = {4, 10, 3, 5, 1, 8, 7};
        Counter cHeap = new Counter();
        int[] a = origin.clone();
        heapSort(a, cHeap);
        System.out.println("堆排序   " + java.util.Arrays.toString(origin) + " → " + java.util.Arrays.toString(a) + "  " + cHeap);
        // -> 输出: 堆排序   [4, 10, 3, 5, 1, 8, 7] → [1, 3, 4, 5, 7, 8, 10]  比较 19 次，移动 14 次

        int[] scores = {3, 1, 3, 0, 2, 3, 1}; // 取值范围 0 ~ 3 的分数
        int[] out = countingSort(scores, 3);
        System.out.println("计数排序 " + java.util.Arrays.toString(scores) + " → " + java.util.Arrays.toString(out) + "（一次比较都没做）");
        // -> 输出: 计数排序 [3, 1, 3, 0, 2, 3, 1] → [0, 1, 1, 2, 3, 3, 3]（一次比较都没做）
        // [原理] 比较排序的下界：n 个元素有 n! 种排列，每次比较只能把可能性砍一半，
        //        所以至少需要 log₂(n!) 次比较 ≈ n log₂ n。计数排序不比较元素，而是“按值投放”，所以不受这个下界约束。
        for (int n : new int[]{10, 100, 1000}) {
            double log2Factorial = 0;
            for (int i = 2; i <= n; i++) {
                log2Factorial += Math.log(i) / Math.log(2);
            }
            System.out.printf("n = %-4d 任何比较排序至少需要 %.0f 次比较（n log₂ n = %.0f）%n", n, Math.ceil(log2Factorial), n * Math.log(n) / Math.log(2));
            // -> 输出: n = 10   任何比较排序至少需要 22 次比较（n log₂ n = 33）
            // -> 输出: n = 100  任何比较排序至少需要 525 次比较（n log₂ n = 664）
            // -> 输出: n = 1000 任何比较排序至少需要 8530 次比较（n log₂ n = 9966）
        }
    }

    /** [复杂度] 建堆 O(n) + n-1 次“取堆顶 + 下沉” O(log n)：最好 = 最坏 = O(n log n)；额外空间 O(1)。不稳定。 */
    static void heapSort(int[] a, Counter c) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) { // 从最后一个非叶节点开始，自底向上建大顶堆
            siftDown(a, i, n, c);
        }
        for (int end = n - 1; end > 0; end--) {
            swap(a, 0, end); // 堆顶（最大值）放到末尾，有序区从后往前增长
            c.moves++;
            siftDown(a, 0, end, c);
        }
    }

    /** 让 a[i] 在长度为 size 的堆里下沉到正确位置（堆的细节见第 12 课）。 */
    static void siftDown(int[] a, int i, int size, Counter c) {
        while (true) {
            int largest = i;
            int left = 2 * i + 1;
            int right = left + 1;
            if (left < size) {
                c.compares++;
                if (a[left] > a[largest]) {
                    largest = left;
                }
            }
            if (right < size) {
                c.compares++;
                if (a[right] > a[largest]) {
                    largest = right;
                }
            }
            if (largest == i) {
                return;
            }
            swap(a, i, largest);
            c.moves++;
            i = largest;
        }
    }

    /**
     * [复杂度] 计数排序：时间 O(n + k)、空间 O(k)，k 是取值范围。要求元素是非负整数且范围不大。
     * 这里为了简洁直接“按值倒出”排序结果；按前缀和定位、倒序放置元素的标准实现还能保持稳定。
     */
    static int[] countingSort(int[] a, int max) {
        int[] count = new int[max + 1];
        for (int x : a) {
            count[x]++; // 数一数每个值出现几次
        }
        int[] out = new int[a.length];
        int k = 0;
        for (int value = 0; value <= max; value++) {
            for (int t = 0; t < count[value]; t++) {
                out[k++] = value; // 按值从小到大依次“倒出来”
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- 5. 稳定性

    static void demoStability() {
        // 三个同分为 90 的人，按 score 排序后是否还保持“甲、乙、丙”的先后？
        // [注意] 要挑一个“选择排序一定会打乱顺序”的输入：第 0 轮选中的最小值（丁）在最后面，
        //        把它和 a[0] 交换时，a[0] 的甲被换到了末尾——它越过了乙和丙。
        Student[] origin = {new Student("甲", 90), new Student("乙", 90), new Student("丙", 90), new Student("丁", 85)};
        java.util.Comparator<Student> byScore = java.util.Comparator.comparingInt(Student::score);

        Student[] a = origin.clone();
        insertionSort(a, byScore);
        System.out.println("插入排序（稳定）  " + java.util.Arrays.toString(a));
        // -> 输出: 插入排序（稳定）  [丁(85), 甲(90), 乙(90), 丙(90)]

        Student[] b = origin.clone();
        selectionSort(b, byScore);
        System.out.println("选择排序（不稳定）" + java.util.Arrays.toString(b) + "  ← 同分的相对顺序被打乱了");
        // -> 输出: 选择排序（不稳定）[丁(85), 乙(90), 丙(90), 甲(90)]  ← 同分的相对顺序被打乱了
        // [注意] 稳定性只在“排序键相同”时才有意义。多关键字排序会依赖它：先按次要关键字排，再按主要关键字稳定排序。
    }

    /** 通用版插入排序：按给定的比较器排序任意类型，稳定。 */
    static <T> void insertionSort(T[] a, java.util.Comparator<T> cmp) {
        for (int i = 1; i < a.length; i++) {
            T key = a[i];
            int j = i - 1;
            while (j >= 0 && cmp.compare(a[j], key) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    /** 通用版选择排序：不稳定（最小值是“跨距离换过来的”，会越过相等元素）。 */
    static <T> void selectionSort(T[] a, java.util.Comparator<T> cmp) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                if (cmp.compare(a[j], a[min]) < 0) {
                    min = j;
                }
            }
            T tmp = a[i];
            a[i] = a[min];
            a[min] = tmp;
        }
    }

    // ---------------------------------------------------------------- 6. Java 内置排序

    static void demoJavaSort() {
        int[] primitives = {5, 2, 9, 1, 5, 6};
        java.util.Arrays.sort(primitives);
        System.out.println("Arrays.sort(int[])  " + java.util.Arrays.toString(primitives) + "  基本类型：双轴快排，不稳定");
        // -> 输出: Arrays.sort(int[])  [1, 2, 5, 5, 6, 9]  基本类型：双轴快排，不稳定

        Student[] students = {new Student("丙", 90), new Student("甲", 90), new Student("乙", 85), new Student("丁", 85)};
        // [最佳实践] 对象数组用 Comparator：先按分数降序，分数相同再按名字升序
        //            （String 的比较按码点，不是拼音：丙 < 甲 < 乙 < 丁）
        java.util.Arrays.sort(students, java.util.Comparator.comparingInt(Student::score).reversed().thenComparing(Student::name));
        System.out.println("Arrays.sort(T[], cmp)  " + java.util.Arrays.toString(students) + "  对象：TimSort，稳定");
        // -> 输出: Arrays.sort(T[], cmp)  [丙(90), 甲(90), 丁(85), 乙(85)]  对象：TimSort，稳定

        // [避坑] Comparator 的约定：compare(a, b) < 0 表示 a 排在前面。
        //        “降序”不要自己手写减法 (a, b) -> b.score - a.score：数值相差很大时减法会溢出，结果就错了。
        java.util.List<Student> list = new java.util.ArrayList<>(java.util.Arrays.asList(students));
        list.sort(java.util.Comparator.comparingInt(Student::score));
        System.out.println("List.sort(升序)  " + list);
        // -> 输出: List.sort(升序)  [丁(85), 乙(85), 丙(90), 甲(90)]
    }

    // ---------------------------------------------------------------- 7. 总结

    static void demoSummary() {
        // 表头与数据行都按“显示宽度”补空格（中文占 2 列），列才能对齐
        System.out.println(pad("算法", 14) + pad("最好", 16) + pad("平均", 16) + pad("最坏", 16) + pad("额外空间", 12) + "稳定性");
        // -> 输出: 算法          最好            平均            最坏            额外空间    稳定性
        String[][] rows = {
                {"选择排序",  "O(n^2)",      "O(n^2)",      "O(n^2)",      "O(1)",    "不稳定"},
                {"插入排序",  "O(n)",        "O(n^2)",      "O(n^2)",      "O(1)",    "稳定"},
                {"冒泡排序",  "O(n)",        "O(n^2)",      "O(n^2)",      "O(1)",    "稳定"},
                {"归并排序",  "O(n log n)",  "O(n log n)",  "O(n log n)",  "O(n)",    "稳定"},
                {"快速排序",  "O(n log n)",  "O(n log n)",  "O(n^2)",      "O(log n)", "不稳定"},
                {"堆排序",    "O(n log n)",  "O(n log n)",  "O(n log n)",  "O(1)",    "不稳定"},
                {"计数排序",  "O(n + k)",    "O(n + k)",    "O(n + k)",    "O(k)",    "稳定"}
        };
        for (String[] row : rows) {
            System.out.println(pad(row[0], 14) + pad(row[1], 16) + pad(row[2], 16) + pad(row[3], 16) + pad(row[4], 12) + row[5]);
            // -> 输出: 选择排序      O(n^2)          O(n^2)          O(n^2)          O(1)        不稳定
            // -> 输出: 插入排序      O(n)            O(n^2)          O(n^2)          O(1)        稳定
            // -> 输出: 冒泡排序      O(n)            O(n^2)          O(n^2)          O(1)        稳定
            // -> 输出: 归并排序      O(n log n)      O(n log n)      O(n log n)      O(n)        稳定
            // -> 输出: 快速排序      O(n log n)      O(n log n)      O(n^2)          O(log n)    不稳定
            // -> 输出: 堆排序        O(n log n)      O(n log n)      O(n log n)      O(1)        不稳定
            // -> 输出: 计数排序      O(n + k)        O(n + k)        O(n + k)        O(k)        稳定
        }
        System.out.println("没有“最好”的排序：小数组或几乎有序用插入，要稳定用归并 / TimSort，要平均最快用快排，要 O(1) 空间用堆排");
        // -> 输出: 没有“最好”的排序：小数组或几乎有序用插入，要稳定用归并 / TimSort，要平均最快用快排，要 O(1) 空间用堆排
    }

    static void swap(int[] a, int i, int j) {
        int tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    /** 按终端显示宽度补空格到 width 列（码点 >= U+2E80 的中日韩全角字符占 2 列）。 */
    static String pad(String text, int width) {
        int used = 0;
        for (int i = 0; i < text.length(); i++) {
            used += text.charAt(i) >= 0x2E80 ? 2 : 1;
        }
        return text + " ".repeat(Math.max(0, width - used));
    }

    // ---------------------------------------------------------------- 基准计时

    /** 接收计算结果，防止 JIT 把“没人用的计算”整段删掉（见第 01 课）。 */
    static volatile long sink;

    /**
     * 基准计时（./jw bench 08）：每个规模跑 5 次取中位数（毫秒）。
     *
     * <p>[注意] 绝对毫秒数与机器、JVM 预热有关，下面的标注是“输出示意”。要看的是规律：
     *           n 翻倍时 O(n log n) 的算法耗时约 ×2 出头，退化后的快排约 ×4；有序输入下插入排序反而最快。
     */
    static void bench() {
        System.out.println("随机数据（毫秒）：n 翻倍时，插入排序约 ×4，归并 / 快排 / 堆排约 ×2，Arrays.sort 最快");
        // -> 输出示意: 随机数据（毫秒）：n 翻倍时，插入排序约 ×4，归并 / 快排 / 堆排约 ×2，Arrays.sort 最快
        System.out.println("n        插入排序(n/5)  归并排序    快速排序    堆排序    Arrays.sort");
        // -> 输出示意: n        插入排序(n/5)  归并排序    快速排序    堆排序    Arrays.sort
        java.util.Random rnd = new java.util.Random(7);
        for (int n : new int[]{20_000, 40_000, 80_000}) {
            int[] data = new int[n];
            for (int i = 0; i < n; i++) {
                data[i] = rnd.nextInt();
            }
            // 插入排序是 O(n²)，太慢：只给它前 n/5 个元素，否则一行就要跑好几秒
            int[] small = java.util.Arrays.copyOf(data, n / 5);
            double insertion = medianMillis(() -> insertionSort(small.clone(), new Counter()));
            double merge = medianMillis(() -> mergeSort(data.clone(), new Counter()));
            double quick = medianMillis(() -> quickSortRandomPivot(data.clone(), new Counter()));
            double heap = medianMillis(() -> heapSort(data.clone(), new Counter()));
            double builtin = medianMillis(() -> java.util.Arrays.sort(data.clone()));
            sink += (long) (insertion + merge + quick + heap + builtin);
            System.out.printf("%-9d%15.2f %11.2f %11.2f %10.2f %13.2f%n", n, insertion, merge, quick, heap, builtin);
            // -> 输出示意: 80000             17.40        4.16        3.44       4.60          2.43
        }

        System.out.println("同样的 n = 80000，换成已经有序的数据（毫秒）：插入排序变成最快，固定取末尾为基准的快排最慢");
        // -> 输出示意: 同样的 n = 80000，换成已经有序的数据（毫秒）：插入排序变成最快，固定取末尾为基准的快排最慢
        int[] sorted = sortedArray(80_000);
        double insertionSorted = medianMillis(() -> insertionSort(sorted.clone(), new Counter()));
        double mergeSorted = medianMillis(() -> mergeSort(sorted.clone(), new Counter()));
        double quickSorted = medianMillis(() -> quickSortRandomPivot(sorted.clone(), new Counter()));
        sink += (long) (insertionSorted + mergeSorted + quickSorted);
        System.out.printf("插入排序 %.2f   归并排序 %.2f   快速排序（随机基准）%.2f%n", insertionSorted, mergeSorted, quickSorted);
        // -> 输出示意: 插入排序 0.18   归并排序 10.90   快速排序（随机基准）5.60
        // 固定取末尾为基准的快排在有序输入上要递归 n 层：n 太大会栈溢出，这里只用到 8000
        int[] smallSorted = sortedArray(8_000);
        double quickBad = medianMillis(() -> quickSort(smallSorted.clone(), new Counter()));
        sink += (long) quickBad;
        System.out.printf("快速排序（固定取末尾为基准）在有序的 8000 个数上：%.2f ms —— n 再翻倍就要 ×4%n", quickBad);
        // -> 输出示意: 快速排序（固定取末尾为基准）在有序的 8000 个数上：9.50 ms —— n 再翻倍就要 ×4
    }

    /** 先空跑 150 毫秒等 JIT 预热，再跑 5 次取中位数（原因见第 01 课）。 */
    static double medianMillis(Runnable task) {
        long warmupEnd = System.nanoTime() + 150_000_000L;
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

/*
================================================================================
本课速记卡片（Cheat Sheet）：
  1. O(n²) 三兄弟：选择排序移动最少但不稳定；插入排序在“几乎有序”时接近 O(n)；冒泡排序没有优势，只用来教学。
  2. 归并排序：怎样都是 O(n log n)、稳定，但要 O(n) 额外空间；相等时取左边才能稳定。
  3. 快速排序：平均最快的比较排序；固定基准 + 有序输入会退化成 O(n²)，用随机基准 / 三数取中来规避。
  4. 比较排序至少需要约 n log₂ n 次比较；计数排序靠“按值投放”绕开它，但只适用于范围不大的整数。
  5. 稳定性：相等元素的相对顺序不变。多关键字排序、对象的 TimSort 都依赖它。
  6. Java：基本类型 Arrays.sort 是双轴快排（不稳定），对象数组是 TimSort（稳定）；比较器用 Comparator.comparingInt。
  7. 下一课：lessons/09_binary_search（有序数组上的二分查找、左右边界与二分答案）
================================================================================
*/
