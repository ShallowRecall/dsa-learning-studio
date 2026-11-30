// ============================================================================
// 第 12 课：堆与优先队列 —— Top-K
// ============================================================================
// 学习目标：
//   1. 用一个数组存完全二叉树：parent = (i - 1) / 2、left = 2i + 1、right = 2i + 2
//   2. 手写最小堆：插入靠上浮、弹出靠下沉，都是 O(log n)
//   3. 说清自底向上建堆为什么是 O(n)，逐个插入为什么是 O(n log n)
//   4. 会用 java.util.PriorityQueue 求前 k 大、第 k 大、合并 k 个有序数组
//   5. 写出原地堆排序，知道它为什么快、为什么不稳定
//
// 运行方式：
//   ./jw run 12          （等价于 java -ea lessons/12_heap_priority_queue/HeapDemo.java）
//   ./jw bench 12        基准计时：从 200 万 / 500 万 / 1000 万个随机整数里取前 100 大
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

public class HeapDemo {

    public static void main(String[] args) {
        // bench 是独立入口：计时结果与机器有关，不参与输出比对（见文件末尾的 bench()）
        if (args.length > 0 && args[0].equals("bench")) {
            bench();
            return;
        }

        System.out.println("\n=== 1. 完全二叉树与数组表示 ===");
        // -> 输出: === 1. 完全二叉树与数组表示 ===
        demoTreeAndArray();

        System.out.println("\n=== 2. 上浮与下沉：手写 MinHeap ===");
        // -> 输出: === 2. 上浮与下沉：手写 MinHeap ===
        demoSift();

        System.out.println("\n=== 3. 建堆：O(n) 还是 O(n log n)？ ===");
        // -> 输出: === 3. 建堆：O(n) 还是 O(n log n)？ ===
        demoBuildHeap();

        System.out.println("\n=== 4. java.util.PriorityQueue ===");
        // -> 输出: === 4. java.util.PriorityQueue ===
        demoPriorityQueue();

        System.out.println("\n=== 5. 堆排序：原地、O(n log n)、不稳定 ===");
        // -> 输出: === 5. 堆排序：原地、O(n log n)、不稳定 ===
        demoHeapSort();

        System.out.println("\n=== 6. Top-K：前 k 大、第 k 大、合并 k 个有序数组 ===");
        // -> 输出: === 6. Top-K：前 k 大、第 k 大、合并 k 个有序数组 ===
        demoTopK();

        System.out.println("\n=== 7. 选讲：数据流中位数（双堆） ===");
        // -> 输出: === 7. 选讲：数据流中位数（双堆） ===
        demoMedian();
    }

    // ---------------------------------------------------------------- 1. 数组表示

    static void demoTreeAndArray() {
        int[] heap = {1, 3, 2, 7, 4, 9, 6};
        System.out.println("同一个最小堆的两种样子。树形（按层从上到下）：");
        // -> 输出: 同一个最小堆的两种样子。树形（按层从上到下）：
        System.out.printf("%14d%n%12s   \\%n%10d       %d%n%9s \\     / \\%n%8d   %d   %d   %d%n",
                heap[0], "/", heap[1], heap[2], "/", heap[3], heap[4], heap[5], heap[6]);
        // -> 输出:              1
        // -> 输出:            /   \
        // -> 输出:          3       2
        // -> 输出:         / \     / \
        // -> 输出:        7   4   9   6
        System.out.println("数组（按层序放进下标 0 到 6）：" + java.util.Arrays.toString(heap));
        // -> 输出: 数组（按层序放进下标 0 到 6）：[1, 3, 2, 7, 4, 9, 6]
        // [原理] 完全二叉树除了最后一层都是满的，且最后一层靠左，所以按层序放进数组不会有空洞，不需要任何指针。
        //        下标 i 的父节点是 (i - 1) / 2，左右孩子是 2i + 1、2i + 2；PriorityQueue 内部就是这么存的。
        for (int i = 1; i <= 2; i++) {
            System.out.printf("下标 %d（值 %d）：parent = (%d - 1) / 2 = %d（值 %d），left = 2×%d + 1 = %d（值 %d），"
                    + "right = 2×%d + 2 = %d（值 %d）%n",
                    i, heap[i], i, (i - 1) / 2, heap[(i - 1) / 2], i, 2 * i + 1, heap[2 * i + 1], i, 2 * i + 2, heap[2 * i + 2]);
            // -> 输出: 下标 1（值 3）：parent = (1 - 1) / 2 = 0（值 1），left = 2×1 + 1 = 3（值 7），right = 2×1 + 2 = 4（值 4）
            // -> 输出: 下标 2（值 2）：parent = (2 - 1) / 2 = 0（值 1），left = 2×2 + 1 = 5（值 9），right = 2×2 + 2 = 6（值 6）
        }
        // [对比] 二叉搜索树（第 11 课）的中序遍历是有序的；堆只保证堆顶是最值，所以堆里除堆顶外的顺序没有意义。
        System.out.println("最小堆只要求“父节点不大于孩子”：堆顶一定是最小值，但同一组数能排出很多种合法的堆");
        // -> 输出: 最小堆只要求“父节点不大于孩子”：堆顶一定是最小值，但同一组数能排出很多种合法的堆
    }

    // ---------------------------------------------------------------- 2. 上浮 / 下沉

    /** 手写最小堆：a[0..size-1] 就是一棵完全二叉树，堆顶 a[0] 永远是最小值。 */
    static class MinHeap {
        int[] a = new int[8];
        int size;
        long swaps;                    // 一共交换了多少次（第 3 节的建堆对比要用）
        boolean tracing;               // 打开后每次交换都记进 log；只在小例子上开，数据量大时很占内存
        final java.util.List<String> log = new java.util.ArrayList<>();

        /** [复杂度] O(log n) 时间（最坏一路换到根）；装满时数组翻倍，摊下来每次插入只多搬 1 个元素 */
        void offer(int v) {
            if (size == a.length) {
                a = java.util.Arrays.copyOf(a, a.length * 2);   // 与 ArrayList 的扩容同一个思路（见第 02 课）
            }
            a[size] = v;
            siftUp(size++);
        }

        /** [复杂度] O(1) 时间：最小值永远在下标 0 */
        int peek() {
            return a[0];
        }

        /** [复杂度] O(log n) 时间：末尾元素顶到根，再一路下沉到它该在的位置 */
        int poll() {
            int top = a[0];
            a[0] = a[--size];
            siftDown(0);
            return top;
        }

        /** 上浮：只要比父节点小就交换，直到满足“父不大于子”或者到了根。 */
        void siftUp(int i) {
            while (i > 0 && a[(i - 1) / 2] > a[i]) {
                swap(i, (i - 1) / 2);
                i = (i - 1) / 2;
            }
        }

        /** 下沉：和较小的那个孩子交换，直到两个孩子都不比自己小。 */
        void siftDown(int i) {
            while (true) {
                int small = i, left = 2 * i + 1, right = left + 1;
                if (left < size && a[left] < a[small]) small = left;
                if (right < size && a[right] < a[small]) small = right;
                if (small == i) return;
                swap(i, small);
                i = small;
            }
        }

        void swap(int i, int j) {
            if (tracing) log.add(a[i] + "↔" + a[j]);
            swaps++;
            int t = a[i];
            a[i] = a[j];
            a[j] = t;
        }

        /** 打印的是堆数组本身（层序），不是排序结果。 */
        @Override
        public String toString() {
            return java.util.Arrays.toString(java.util.Arrays.copyOf(a, size));
        }
    }

    static void demoSift() {
        MinHeap h = new MinHeap();
        h.tracing = true;
        for (int v : new int[]{5, 3, 8, 1, 2}) {
            h.offer(v);
            System.out.println("插入 " + v + "：" + (h.log.isEmpty() ? "没有交换" : "交换 " + h.log) + "，堆 = " + h);
            // -> 输出: 插入 5：没有交换，堆 = [5]
            // -> 输出: 插入 3：交换 [3↔5]，堆 = [3, 5]
            // -> 输出: 插入 8：没有交换，堆 = [3, 5, 8]
            // -> 输出: 插入 1：交换 [1↔5, 1↔3]，堆 = [1, 3, 8, 5]
            // -> 输出: 插入 2：交换 [2↔3]，堆 = [1, 2, 8, 5, 3]
            h.log.clear();
        }
        for (int i = 0; i < 2; i++) {
            int last = h.a[h.size - 1];
            int top = h.poll();
            System.out.println("弹出 " + top + "：末尾的 " + last + " 顶到根再下沉，"
                    + (h.log.isEmpty() ? "没有交换" : "交换 " + h.log) + "，堆 = " + h);
            // -> 输出: 弹出 1：末尾的 3 顶到根再下沉，交换 [3↔2]，堆 = [2, 3, 8, 5]
            // -> 输出: 弹出 2：末尾的 5 顶到根再下沉，交换 [5↔3]，堆 = [3, 5, 8]
            h.log.clear();
        }
        int before = h.a.length;
        for (int v = 9; v <= 14; v++) h.offer(v);
        System.out.println("再插入 6 个数之后：size = " + h.size + "，底层数组长度 " + before + " → " + h.a.length + "（装满后翻倍）");
        // -> 输出: 再插入 6 个数之后：size = 9，底层数组长度 8 → 16（装满后翻倍）
    }

    // ---------------------------------------------------------------- 3. 建堆

    /** 自底向上建堆：整个数组直接当作一棵完全二叉树，从最后一个非叶节点（size / 2 - 1）开始逐个往前下沉。
     *  [复杂度] O(n) 时间：所有节点的“高度”加起来不到 n，每个节点最多下沉它自己的高度，任何输入下交换次数都不超过 n - 1。 */
    static MinHeap buildHeap(int[] values) {
        MinHeap h = new MinHeap();
        h.a = java.util.Arrays.copyOf(values, Math.max(values.length, 8));
        h.size = values.length;
        for (int i = h.size / 2 - 1; i >= 0; i--) h.siftDown(i);
        return h;
    }

    /** 逐个 offer 建堆。 [复杂度] 最坏 O(n log n)：降序输入时每个新元素都是当前最小，要一路换到根。 */
    static MinHeap insertAll(int[] values) {
        MinHeap h = new MinHeap();
        for (int v : values) h.offer(v);
        return h;
    }

    static void demoBuildHeap() {
        System.out.println("建堆要交换多少次？输入是降序数组 n, n-1, …, 1（对逐个插入最不友好）：");
        // -> 输出: 建堆要交换多少次？输入是降序数组 n, n-1, …, 1（对逐个插入最不友好）：
        System.out.printf("%9s %8s %8s%n", "n", "自底向上", "逐个插入");
        // -> 输出:         n     自底向上     逐个插入
        long[] bottomUp = new long[3], oneByOne = new long[3];
        int row = 0;
        for (int n : new int[]{10_000, 100_000, 1_000_000}) {
            int[] values = new int[n];
            for (int i = 0; i < n; i++) values[i] = n - i;
            bottomUp[row] = buildHeap(values).swaps;
            oneByOne[row++] = insertAll(values).swaps;
            System.out.printf("%9d %12d %12d%n", n, bottomUp[row - 1], oneByOne[row - 1]);
            // -> 输出:     10000         9992       113631
            // -> 输出:    100000        99990      1468946
            // -> 输出:   1000000       999988     17951445
        }
        System.out.printf("n 每增大 10 倍：自底向上 ×%.1f / ×%.1f（线性，O(n)）；"
                + "逐个插入 ×%.1f / ×%.1f（每次都多出一截，那是 log n → 最坏 O(n log n)）%n",
                bottomUp[1] / (double) bottomUp[0], bottomUp[2] / (double) bottomUp[1],
                oneByOne[1] / (double) oneByOne[0], oneByOne[2] / (double) oneByOne[1]);
        // -> 输出: n 每增大 10 倍：自底向上 ×10.0 / ×10.0（线性，O(n)）；逐个插入 ×12.9 / ×12.2（每次都多出一截，那是 log n → 最坏 O(n log n)）
        int[] random = new java.util.Random(42).ints(1_000_000, 0, 1_000_000_000).toArray();
        long randomInserts = insertAll(random).swaps;
        // [原理] 随机数据下新元素往往比父节点大，或者上浮一两层就停（见下面“平均每个元素”的次数），远到不了最坏情况；
        //        但复杂度按最坏情况算，所以逐个插入建堆仍然记作 O(n log n)。
        System.out.println("换成随机输入（n = 1000000）：自底向上 " + buildHeap(random).swaps + " 次，逐个插入 " + randomInserts
                + " 次（平均每个元素 " + String.format(java.util.Locale.ROOT, "%.2f", randomInserts / 1_000_000.0) + " 次）");
        // -> 输出: 换成随机输入（n = 1000000）：自底向上 744323 次，逐个插入 1280972 次（平均每个元素 1.28 次）
    }

    // ---------------------------------------------------------------- 4. PriorityQueue

    record Task(String name, int priority) {
    }

    /** 不断 poll 直到空：得到按 Comparator 排好序的列表。 */
    static <T> java.util.List<T> drain(java.util.PriorityQueue<T> pq) {
        java.util.List<T> out = new java.util.ArrayList<>();
        while (!pq.isEmpty()) out.add(pq.poll());
        return out;
    }

    static void demoPriorityQueue() {
        var min = new java.util.PriorityQueue<Integer>();
        for (int v : new int[]{5, 1, 4, 2, 3}) min.offer(v);
        // [避坑] for-each 遍历、toString 得到的都是底层堆数组的顺序（和上面手写堆的 toString 一样），不是排序结果。
        System.out.println("默认是最小堆。offer 5 1 4 2 3 之后直接打印：" + min);
        // -> 输出: 默认是最小堆。offer 5 1 4 2 3 之后直接打印：[1, 2, 4, 5, 3]
        System.out.println("不断 poll 直到空：" + drain(min) + "  ← 这样才是从小到大");
        // -> 输出: 不断 poll 直到空：[1, 2, 3, 4, 5]  ← 这样才是从小到大
        var max = new java.util.PriorityQueue<Integer>(java.util.Comparator.reverseOrder());
        for (int v : new int[]{5, 1, 4, 2, 3}) max.offer(v);
        System.out.println("构造时传 Comparator.reverseOrder() 就是最大堆：" + drain(max));
        // -> 输出: 构造时传 Comparator.reverseOrder() 就是最大堆：[5, 4, 3, 2, 1]
        // [语法] 自定义类型没有“天然的大小”：不传 Comparator 就 offer 会抛 ClassCastException（Task 不是 Comparable）。
        var tasks = new java.util.PriorityQueue<Task>(java.util.Comparator.comparingInt(Task::priority));
        for (Task t : new Task[]{new Task("下载", 3), new Task("渲染", 1), new Task("上报", 2)}) tasks.offer(t);
        System.out.println("存自定义类型必须给 Comparator（这里按 priority 升序）："
                + drain(tasks).stream().map(t -> t.name() + "(" + t.priority() + ")").toList());
        // -> 输出: 存自定义类型必须给 Comparator（这里按 priority 升序）：[渲染(1), 上报(2), 下载(3)]
        System.out.println("offer / poll 是 O(log n)，peek / size 是 O(1)；空队列 poll() 返回 " + min.poll()
                + "（remove() 才抛 NoSuchElementException）");
        // -> 输出: offer / poll 是 O(log n)，peek / size 是 O(1)；空队列 poll() 返回 null（remove() 才抛 NoSuchElementException）
        System.out.println("PriorityQueue 不是线程安全的：多个线程同时修改要改用 java.util.concurrent.PriorityBlockingQueue");
        // -> 输出: PriorityQueue 不是线程安全的：多个线程同时修改要改用 java.util.concurrent.PriorityBlockingQueue
    }

    // ---------------------------------------------------------------- 5. 堆排序

    /** 把 a[i] 在“长度为 n 的最大堆”里往下沉。 */
    static <T> void pushDown(T[] a, int i, int n, java.util.Comparator<T> cmp) {
        while (true) {
            int big = i, left = 2 * i + 1, right = left + 1;
            if (left < n && cmp.compare(a[left], a[big]) > 0) big = left;
            if (right < n && cmp.compare(a[right], a[big]) > 0) big = right;
            if (big == i) return;
            T t = a[i];
            a[i] = a[big];
            a[big] = t;
            i = big;
        }
    }

    /** 原地堆排序（按 cmp 升序）：最大堆的堆顶是最大值，把它换到末尾，堆的大小减 1，新堆顶再下沉。
     *  [复杂度] O(n log n) 时间；O(1) 额外空间；不稳定：建堆和下沉时的交换会改变相等元素的先后顺序。 */
    static <T> void heapSort(T[] a, java.util.Comparator<T> cmp) {
        for (int i = a.length / 2 - 1; i >= 0; i--) pushDown(a, i, a.length, cmp);   // 建堆 O(n)
        for (int end = a.length - 1; end > 0; end--) {
            T t = a[0];
            a[0] = a[end];
            a[end] = t;
            pushDown(a, 0, end, cmp);
        }
    }

    static void demoHeapSort() {
        // [语法] 写成泛型是为了顺便演示“稳定性”（相等元素得能被区分）。只排 int[] 时把 cmp.compare 换成 > 即可。
        Integer[] a = {5, 1, 8, 3, 2, 7};
        for (int i = a.length / 2 - 1; i >= 0; i--) pushDown(a, i, a.length, Integer::compareTo);
        System.out.println("先把 [5, 1, 8, 3, 2, 7] 原地建成最大堆：" + java.util.Arrays.toString(a));
        // -> 输出: 先把 [5, 1, 8, 3, 2, 7] 原地建成最大堆：[8, 3, 7, 1, 2, 5]
        heapSort(a, Integer::compareTo);
        System.out.println("再把堆顶反复换到末尾：" + java.util.Arrays.toString(a) + "（没有另开数组）");
        // -> 输出: 再把堆顶反复换到末尾：[1, 2, 3, 5, 7, 8]（没有另开数组）
        String[] words = {"bb", "a", "cc", "ddd", "e", "ff"};
        heapSort(words, java.util.Comparator.comparingInt(String::length));
        System.out.println("按长度排序：" + java.util.Arrays.toString(words) + "  ← 稳定的算法会得到 [a, e, bb, cc, ff, ddd]，堆排序不稳定");
        // -> 输出: 按长度排序：[e, a, cc, bb, ff, ddd]  ← 稳定的算法会得到 [a, e, bb, cc, ff, ddd]，堆排序不稳定
    }

    // ---------------------------------------------------------------- 6. Top-K

    /** 在线 Top-K：堆的大小固定为 k，堆里始终是“到目前为止最大的 k 个”，新数只有比堆顶大才挤得进来。返回前 k 大（升序）。
     *  [复杂度] O(n log k) 时间：每个元素最多比较一次，只有进堆的才付 O(log k)；O(k) 额外空间。 */
    static int[] topK(int[] nums, int k) {
        MinHeap h = new MinHeap();
        for (int x : nums) {
            if (h.size < k) {
                h.offer(x);
            } else if (x > h.peek()) {
                h.poll();
                h.offer(x);
            }
        }
        int[] out = new int[h.size];
        for (int i = 0; i < out.length; i++) out[i] = h.poll();   // poll 出来就是升序
        return out;
    }

    /** 合并 k 个有序数组：堆里放 {值, 第几个数组, 下标}，每次弹出最小的，再把它在原数组里的下一个放进去。
     *  [复杂度] O(N log k) 时间（N 是元素总数）；O(k) 额外空间。 */
    static int[] mergeK(int[][] lists) {
        var pq = new java.util.PriorityQueue<int[]>(java.util.Comparator.comparingInt(e -> e[0]));
        int total = 0;
        for (int i = 0; i < lists.length; i++) {
            total += lists[i].length;
            if (lists[i].length > 0) pq.offer(new int[]{lists[i][0], i, 0});
        }
        int[] out = new int[total];
        for (int i = 0; i < total; i++) {
            int[] small = pq.poll();
            out[i] = small[0];
            int next = small[2] + 1;
            if (next < lists[small[1]].length) pq.offer(new int[]{lists[small[1]][next], small[1], next});
        }
        return out;
    }

    static void demoTopK() {
        int[] nums = {7, 2, 9, 4, 8, 1, 6, 3, 5};
        var trace = new StringBuilder();
        for (int i = 1; i <= nums.length; i++) {
            trace.append(nums[i - 1]).append("→").append(java.util.Arrays.toString(topK(java.util.Arrays.copyOf(nums, i), 3))).append(' ');
        }
        System.out.println("在线读入 7 2 9 4 8 1 6 3 5，每读一个数，堆里（升序显示）都是到目前为止最大的 3 个：");
        // -> 输出: 在线读入 7 2 9 4 8 1 6 3 5，每读一个数，堆里（升序显示）都是到目前为止最大的 3 个：
        System.out.println(trace.toString().trim());
        // -> 输出: 7→[7] 2→[2, 7] 9→[2, 7, 9] 4→[4, 7, 9] 8→[7, 8, 9] 1→[7, 8, 9] 6→[7, 8, 9] 3→[7, 8, 9] 5→[7, 8, 9]
        // [最佳实践] 求前 k 大 / 第 k 大用最小堆（堆顶是这 k 个里最小的，正好当“门槛”）；求前 k 小才用最大堆。
        System.out.println("前 3 大 = " + java.util.Arrays.toString(topK(nums, 3)) + "；第 3 大 = 其中最小的 " + topK(nums, 3)[0]);
        // -> 输出: 前 3 大 = [7, 8, 9]；第 3 大 = 其中最小的 7
        System.out.println("合并 3 个有序数组 [1, 4, 7] [2, 5, 8] [3, 6]："
                + java.util.Arrays.toString(mergeK(new int[][]{{1, 4, 7}, {2, 5, 8}, {3, 6}})));
        // -> 输出: 合并 3 个有序数组 [1, 4, 7] [2, 5, 8] [3, 6]：[1, 2, 3, 4, 5, 6, 7, 8]
    }

    // ---------------------------------------------------------------- 7. 双堆求中位数

    /** 选讲：low 存较小的一半（最大堆），high 存较大的一半（最小堆），并保持 low 比 high 多 0 或 1 个元素。
     *  加入一个数 O(log n)，查询中位数 O(1)：奇数个时是 low 的堆顶，偶数个时是两个堆顶的平均。 */
    static void demoMedian() {
        var low = new java.util.PriorityQueue<Integer>(java.util.Comparator.reverseOrder());
        var high = new java.util.PriorityQueue<Integer>();
        var trace = new StringBuilder();
        for (int x : new int[]{5, 1, 3, 4, 2, 6}) {
            low.offer(x);                        // 先放进较小的一半
            high.offer(low.poll());              // 再把 low 里最大的挪到 high
            if (high.size() > low.size()) low.offer(high.poll());   // 维持“low 不比 high 少”
            double median = (low.size() + high.size()) % 2 == 1 ? low.peek() : (low.peek() + high.peek()) / 2.0;
            trace.append(x).append("→").append(median).append(' ');
        }
        System.out.println("依次加入 5 1 3 4 2 6，每一步的中位数：" + trace.toString().trim());
        // -> 输出: 依次加入 5 1 3 4 2 6，每一步的中位数：5→5.0 1→3.0 3→3.0 4→3.5 2→3.0 6→3.5
    }

    // ---------------------------------------------------------------- 基准计时

    static final int TOP_K = 100;

    /** 完整排序：复制一份再排序，取倒数第 k 个（不破坏原数组）。 [复杂度] O(n log n) 时间，O(n) 空间 */
    static int kthBySort(int[] data, int k) {
        int[] b = data.clone();
        java.util.Arrays.sort(b);
        return b[b.length - k];
    }

    /**
     * 基准计时（./jw bench 12）：从 n 个随机整数里取第 100 大，比较“完整排序”与“大小为 100 的最小堆”（第 6 节的 topK）。
     *
     * <p>[注意] 绝对毫秒数与机器、JVM 预热有关，每次都不一样，所以下面的标注是“输出示意”。
     *           要看的是规律：n 越大两种方法都变慢，但最小堆始终快一个数量级以上——它只维护 100 个数，排序却要把 n 个数全部排好。
     */
    static void bench() {
        System.out.println("基准计时：每个规模跑 3 次取中位数（毫秒）。k = 100，数据是固定种子的随机 int，排序含复制一份数组的时间");
        // -> 输出示意: 基准计时：每个规模跑 3 次取中位数（毫秒）。k = 100，数据是固定种子的随机 int，排序含复制一份数组的时间
        System.out.println("n" + " ".repeat(17) + "完整排序" + "    " + "最小堆(k=100)" + "  " + "排序耗时 / 堆耗时");
        // -> 输出示意: n                 完整排序    最小堆(k=100)  排序耗时 / 堆耗时
        var speedups = new StringBuilder();
        for (int n : new int[]{2_000_000, 5_000_000, 10_000_000}) {
            int[] data = new java.util.Random(42).ints(n).toArray();
            // 只在第一个规模上预热：之后两种方法的代码都已被 JIT 编译，换数据规模不用重新预热
            int warmMillis = n == 2_000_000 ? 300 : 0;
            double sortMs = medianMillis(() -> sink += kthBySort(data, TOP_K), warmMillis);
            double heapMs = medianMillis(() -> sink += topK(data, TOP_K)[0], warmMillis);
            System.out.printf("%-12d %13.3f %16.3f %20.1f%n", n, sortMs, heapMs, sortMs / heapMs);
            // -> 输出示意: 2000000             79.822            0.895                 89.2
            speedups.append(String.format(java.util.Locale.ROOT, "%.1f ", sortMs / heapMs));
        }
        System.out.println("结论：只取前 100 大时，大小为 100 的最小堆比完整排序分别快 " + speedups.toString().trim()
                + " 倍（三种规模）：排序要把 n 个数全部排好，堆只维护 100 个数");
        // -> 输出示意: 结论：只取前 100 大时，大小为 100 的最小堆比完整排序分别快 89.2 97.1 97.9 倍（三种规模）：排序要把 n 个数全部排好，堆只维护 100 个数
    }

    /** 接收计时任务的计算结果，防止 JIT 把“没人用的计算”整段删除（见 bench()）。 */
    static volatile long sink;

    /** 先空跑 warmMillis 毫秒等 JIT 预热，再跑 3 次取中位数。
     *  [原理] 不预热就计时，测到的是“解释执行”的速度，数据根本没法比；取中位数而不是平均数，是为了不被操作系统的偶尔抖动带偏。
     *  [注意] 这里只跑 3 次（第 01 课是 5 次）：1000 万个数完整排一次可能就要几百毫秒，跑 5 次会让整个基准超过 5 秒。 */
    static double medianMillis(Runnable task, int warmMillis) {
        long warmupEnd = System.nanoTime() + warmMillis * 1_000_000L;
        while (System.nanoTime() < warmupEnd) {
            task.run();
        }
        double[] samples = new double[3];
        for (int k = 0; k < samples.length; k++) {
            long start = System.nanoTime();
            task.run();
            samples[k] = (System.nanoTime() - start) / 1_000_000.0;
        }
        java.util.Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     * 1. 堆 = 数组里的完全二叉树：parent = (i - 1) / 2，left = 2i + 1，right = 2i + 2；堆顶 a[0] 是最值。
     * 2. offer 靠上浮、poll 靠下沉，都是 O(log n)；peek 是 O(1)。
     * 3. 建堆用自底向上（从 size / 2 - 1 倒着下沉）是 O(n)；逐个插入最坏 O(n log n)。
     * 4. PriorityQueue 默认最小堆；要最大堆就传 Comparator.reverseOrder()；直接遍历它得不到有序结果。
     * 5. 求前 k 大用“大小为 k 的最小堆”（O(n log k)）；堆排序原地 O(n log n)，但不稳定。
     * 6. 下一课：13_graph_traversal（图的存储、BFS / DFS 与拓扑排序）。
     */
}
