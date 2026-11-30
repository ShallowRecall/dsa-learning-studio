// ============================================================================
// 第 02 课：数组与动态数组 —— 搬移与扩容
// ============================================================================
// 学习目标：
//   1. 说清数组为什么随机访问是 O(1)，插入 / 删除为什么要搬移元素
//   2. 手写一个会自动扩容的动态数组，分清 size 与 capacity，解释追加为什么是均摊 O(1)
//   3. 知道 int[] 与 ArrayList<Integer> 在内存与速度上的差别，会用 Arrays 工具方法
//   4. 理解二维数组按行优先存储，写出缓存友好的遍历
//   5. 避开 Arrays.asList、List.of、数组用 == 或 equals 比较这些坑
//
// 运行方式：
//   ./jw run 02          （等价于 java -ea lessons/02_array_dynamic_array/DynamicArrayDemo.java）
//   ./jw bench 02        基准计时：按行 vs 按列遍历二维数组，装箱 List vs 原生数组
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

public class DynamicArrayDemo {

    public static void main(String[] args) {
        // bench 是独立入口：计时结果与机器有关，不参与输出比对（见文件末尾的 bench()）
        if (args.length > 0 && args[0].equals("bench")) {
            bench();
            return;
        }

        System.out.println("\n=== 1. 数组：一整块连续的内存 ===");
        // -> 输出: === 1. 数组：一整块连续的内存 ===
        demoLayout();

        System.out.println("\n=== 2. 插入 / 删除的代价是搬移 ===");
        // -> 输出: === 2. 插入 / 删除的代价是搬移 ===
        demoShifting();

        System.out.println("\n=== 3. 手写动态数组：size 与 capacity ===");
        // -> 输出: === 3. 手写动态数组：size 与 capacity ===
        demoDynamicArray();

        System.out.println("\n=== 4. int[] 与 ArrayList<Integer>：装箱的代价 ===");
        // -> 输出: === 4. int[] 与 ArrayList<Integer>：装箱的代价 ===
        demoBoxing();

        System.out.println("\n=== 5. Arrays 工具方法 ===");
        // -> 输出: === 5. Arrays 工具方法 ===
        demoArraysUtils();

        System.out.println("\n=== 6. 二维数组按行优先：缓存友好的遍历 ===");
        // -> 输出: === 6. 二维数组按行优先：缓存友好的遍历 ===
        demoRowMajor();

        System.out.println("\n=== 7. 常见坑 ===");
        // -> 输出: === 7. 常见坑 ===
        demoPitfalls();
    }

    /** 运行一段代码，把它抛出的异常写成 "异常类名: 信息" 返回（输出是确定的，不会打出随机的堆栈）。 */
    static String caught(Supplier<?> code) {
        try {
            code.get();
            return "没有抛出异常";
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- 1. 内存布局

    static void demoLayout() {
        int[] a = {10, 20, 30, 40, 50};
        // [原理] new int[5] 会向 JVM 要一整块连续的内存：对象头 + 长度 + 5 个 int，每个 int 占 Integer.BYTES = 4 字节。
        //        “连续”是数组一切性质的来源：有了首地址，任何一个元素的位置都能直接算出来。
        System.out.println("int[] a = " + Arrays.toString(a) + "：5 个 int 连续存放，每个 " + Integer.BYTES + " 字节，首地址记作 base");
        // -> 输出: int[] a = [10, 20, 30, 40, 50]：5 个 int 连续存放，每个 4 字节，首地址记作 base
        for (int i = 0; i < a.length; i++) {
            System.out.println("a[" + i + "] = " + a[i] + "    地址 = base + " + i + " × " + Integer.BYTES
                    + " = base + " + i * Integer.BYTES);
            // -> 输出: a[0] = 10    地址 = base + 0 × 4 = base + 0
            // -> 输出: a[1] = 20    地址 = base + 1 × 4 = base + 4
            // -> 输出: a[2] = 30    地址 = base + 2 × 4 = base + 8
            // -> 输出: a[3] = 40    地址 = base + 3 × 4 = base + 12
            // -> 输出: a[4] = 50    地址 = base + 4 × 4 = base + 16
        }
        // [原理] 地址只取决于下标：一次乘法、一次加法就能直接跳到那个位置，与数组有多长无关 → O(1)。
        //        JVM 在每次 a[i] 之前还会检查 0 <= i < a.length，同样是常数开销。
        System.out.println("读 a[3] = " + a[3] + "：算出地址直接读取，一步到位，与数组长度无关 → O(1)");
        // -> 输出: 读 a[3] = 40：算出地址直接读取，一步到位，与数组长度无关 → O(1)
        // [避坑] 越界不会“悄悄读到别的数据”，而是立刻抛异常——下标来自变量或计算结果时最容易踩。
        // [对比] C++ 的 a[i] 不检查越界（越界是未定义行为，a.at(i) 才抛异常）；Python 抛 IndexError；
        //        JS 的 a[5] 返回 undefined；Go 直接 panic。
        System.out.println("读 a[5]  → " + caught(() -> a[5]));
        // -> 输出: 读 a[5]  → ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5
        System.out.println("读 a[-1] → " + caught(() -> a[-1]));
        // -> 输出: 读 a[-1] → ArrayIndexOutOfBoundsException: Index -1 out of bounds for length 5
        // 数组长度在创建时就定死了：“变长”只能换一个更大的新数组，再把元素搬过去（第 3 节）。
        System.out.println("数组创建后长度就不能变（a.length 是 final）：想变长，只能换一个更大的新数组再把元素搬过去");
        // -> 输出: 数组创建后长度就不能变（a.length 是 final）：想变长，只能换一个更大的新数组再把元素搬过去
    }

    // ---------------------------------------------------------------- 2. 搬移

    /**
     * 在 [0, size) 这段数据的下标 index 处插入 value（要求 index <= size < a.length），返回被搬移的元素个数。
     * [复杂度] index 及其右边的元素都要右移一格，共搬 size - index 个：头部 O(n)，尾部（index == size）O(1)。
     */
    static int insertAt(int[] a, int size, int index, int value) {
        int moved = 0;
        for (int i = size; i > index; i--) {   // 必须从右往左挪，否则右边的值会先被覆盖
            a[i] = a[i - 1];
            moved++;
        }
        a[index] = value;
        return moved;
    }

    /**
     * 删除下标 index 的元素（要求 index < size），右边的元素左移一格补位，返回被搬移的元素个数。
     * [复杂度] 搬 size - 1 - index 个：头部 O(n)，尾部 O(1)。
     */
    static int removeAt(int[] a, int size, int index) {
        int moved = 0;
        for (int i = index; i < size - 1; i++) {
            a[i] = a[i + 1];
            moved++;
        }
        return moved;
    }

    /** 只看前 size 个元素：数组尾部是留给插入用的空位，不属于“数据”。 */
    static String head(int[] a, int size) {
        return Arrays.toString(Arrays.copyOf(a, size));
    }

    static void demoShifting() {
        int[] a = {10, 20, 30, 40, 50, 0, 0, 0};   // 前 5 格是数据（size = 5），后 3 格是空位（capacity = 8）
        int size = 5;
        System.out.println("size = 5，capacity = 8：" + head(a, size) + "。插入 = index 及其右边的元素先右移一格");
        // -> 输出: size = 5，capacity = 8：[10, 20, 30, 40, 50]。插入 = index 及其右边的元素先右移一格
        for (int index : new int[]{0, 2, 7}) {
            int moved = insertAt(a, size++, index, 99);
            System.out.println("在下标 " + index + " 插入 99：搬移 " + moved + " 个 → " + head(a, size));
            // -> 输出: 在下标 0 插入 99：搬移 5 个 → [99, 10, 20, 30, 40, 50]
            // -> 输出: 在下标 2 插入 99：搬移 4 个 → [99, 10, 99, 20, 30, 40, 50]
            // -> 输出: 在下标 7 插入 99：搬移 0 个 → [99, 10, 99, 20, 30, 40, 50, 99]
        }
        System.out.println("删除 = index 右边的元素左移一格补位（现在 size = " + size + "）");
        // -> 输出: 删除 = index 右边的元素左移一格补位（现在 size = 8）
        for (int index : new int[]{0, 3, 5}) {
            int moved = removeAt(a, size--, index);
            System.out.println("删除下标 " + index + "：搬移 " + moved + " 个 → " + head(a, size));
            // -> 输出: 删除下标 0：搬移 7 个 → [10, 99, 20, 30, 40, 50, 99]
            // -> 输出: 删除下标 3：搬移 3 个 → [10, 99, 20, 40, 50, 99]
            // -> 输出: 删除下标 5：搬移 0 个 → [10, 99, 20, 40, 50]
        }
        // n 个元素时把每个位置要搬的个数加起来再平均：插入是 n + (n-1) + … + 0，删除是 (n-1) + … + 0
        int n = 5, insertMoves = 0, removeMoves = 0;
        for (int index = 0; index <= n; index++) {
            insertMoves += n - index;
            if (index < n) {
                removeMoves += n - 1 - index;
            }
        }
        System.out.println("n = " + n + "、各位置等概率：插入平均搬 " + insertMoves + "/6 = "
                + String.format(Locale.ROOT, "%.1f", insertMoves / 6.0) + " 个（n/2），删除平均搬 " + removeMoves + "/5 = "
                + String.format(Locale.ROOT, "%.1f", removeMoves / 5.0) + " 个（(n-1)/2）→ 都是 O(n)");
        // -> 输出: n = 5、各位置等概率：插入平均搬 15/6 = 2.5 个（n/2），删除平均搬 10/5 = 2.0 个（(n-1)/2）→ 都是 O(n)
    }

    // ---------------------------------------------------------------- 3. 动态数组

    /**
     * 手写的泛型动态数组：与 java.util.ArrayList 的核心逻辑相同（省略了迭代器、fail-fast 等工程细节）。
     * [原理] 它就是“一个普通数组 + 记录存了几个元素的 size”：数组装满了，就换一个更大的新数组，把元素整体搬过去。
     */
    static class DynamicArray<E> {
        private Object[] data;   // [语法] Java 不能 new E[]（泛型在运行时被擦除），只能建 Object[]，取出时再强转
        private int size;

        DynamicArray(int initialCapacity) {
            data = new Object[Math.max(1, initialCapacity)];
        }

        /** 元素个数 */
        int size() {
            return size;
        }

        /** 底层数组长度：不扩容时最多能装多少个 */
        int capacity() {
            return data.length;
        }

        /** 尾部追加。 [复杂度] 不用扩容 O(1)；装满时要搬 n 个元素 O(n)；连续 n 次追加总共不到 2n 步 → 均摊 O(1)。 */
        void add(E e) {
            if (size == data.length) {
                grow();
            }
            data[size++] = e;
        }

        /** 按下标读取。 [复杂度] O(1)：一次地址计算。 */
        @SuppressWarnings("unchecked")   // data 里的元素只经由 add / set / insert 放入，一定是 E，强转是安全的
        E get(int index) {
            Objects.checkIndex(index, size);   // 越界抛 IndexOutOfBoundsException，文案与 ArrayList 相同
            return (E) data[index];
        }

        /** 按下标覆盖。 [复杂度] O(1)。 */
        void set(int index, E e) {
            Objects.checkIndex(index, size);
            data[index] = e;
        }

        /** 在下标 index 处插入（index == size 就是尾部追加）。 [复杂度] 平均搬移 n/2 个元素 → O(n)。 */
        void insert(int index, E e) {
            if (index < 0 || index > size) {
                throw new IndexOutOfBoundsException("index " + index + ", size " + size);
            }
            if (size == data.length) {
                grow();
            }
            System.arraycopy(data, index, data, index + 1, size - index);   // [index, size) 整体右移一格
            data[index] = e;
            size++;
        }

        /** 删除下标 index 处的元素并返回它。 [复杂度] 平均搬移 (n-1)/2 个元素 → O(n)。 */
        E remove(int index) {
            E old = get(index);
            System.arraycopy(data, index + 1, data, index, size - 1 - index);   // [index+1, size) 整体左移一格
            data[--size] = null;   // [原理] 清掉引用，否则被删的对象仍被数组“牵着”，垃圾回收器收不走
            return old;
        }

        /** 扩容。[对比] ArrayList 是 oldCapacity + (oldCapacity >> 1)，约 1.5 倍（10 → 15 → 22 → 33）；这里取 2 倍。 */
        private void grow() {
            data = Arrays.copyOf(data, data.length * 2);   // 新数组 + 整体复制：O(n)
        }

        @Override
        public String toString() {
            return Arrays.toString(Arrays.copyOf(data, size));
        }
    }

    static void demoDynamicArray() {
        DynamicArray<String> list = new DynamicArray<>(1);
        System.out.println("new DynamicArray<>(1)：size = " + list.size() + "，capacity = " + list.capacity());
        // -> 输出: new DynamicArray<>(1)：size = 0，capacity = 1
        for (int i = 1; i <= 6; i++) {
            int before = list.capacity();
            list.add("e" + i);
            String grew = list.capacity() == before ? "" : "   ← 装满，扩容 " + before + " → " + list.capacity()
                    + "，搬了 " + (list.size() - 1) + " 个元素";
            System.out.println("add(e" + i + ")：size = " + list.size() + "，capacity = " + list.capacity() + grew);
            // -> 输出: add(e1)：size = 1，capacity = 1
            // -> 输出: add(e2)：size = 2，capacity = 2   ← 装满，扩容 1 → 2，搬了 1 个元素
            // -> 输出: add(e3)：size = 3，capacity = 4   ← 装满，扩容 2 → 4，搬了 2 个元素
            // -> 输出: add(e4)：size = 4，capacity = 4
            // -> 输出: add(e5)：size = 5，capacity = 8   ← 装满，扩容 4 → 8，搬了 4 个元素
            // -> 输出: add(e6)：size = 6，capacity = 8
        }
        list.insert(0, "head");
        System.out.println("insert(0, \"head\")：" + list + "   ← 原有 6 个元素各右移一格");
        // -> 输出: insert(0, "head")：[head, e1, e2, e3, e4, e5, e6]   ← 原有 6 个元素各右移一格
        System.out.println("remove(0) 返回 " + list.remove(0) + "：" + list + "   ← 6 个元素各左移一格");
        // -> 输出: remove(0) 返回 head：[e1, e2, e3, e4, e5, e6]   ← 6 个元素各左移一格
        // [避坑] 合法下标由 size 决定，不是 capacity：size 是 6、capacity 是 8，下标 6 也不许读。
        System.out.println("get(6) → " + caught(() -> list.get(6)) + "（合法下标看 size，不看 capacity）");
        // -> 输出: get(6) → IndexOutOfBoundsException: Index 6 out of bounds for length 6（合法下标看 size，不看 capacity）
    }

    // ---------------------------------------------------------------- 4. 装箱

    static void demoBoxing() {
        // [语法] 泛型只接受引用类型：不能写 List<int>，只能写 List<Integer>。
        //        list.add(5) 实际是 list.add(Integer.valueOf(5))，叫自动装箱；int x = list.get(0) 是自动拆箱。
        List<Integer> list = new ArrayList<>();
        list.add(5);         // 装箱：在堆上创建一个 Integer 对象（-128 ~ 127 从缓存里取），数组里存的是它的引用
        int x = list.get(0); // 拆箱：顺着引用找到对象，再读出里面的 int
        // [原理] 存 n 个整数：int[] 约 4n 字节；ArrayList<Integer> 是 n 个引用（各 4 字节）+ n 个 Integer 对象
        //        （各 16 字节 = 对象头 + 一个 int），约 20n 字节（64 位 HotSpot 默认开启压缩指针时的数字）。
        System.out.println("装箱再拆箱：" + list + " 取出 " + x + "。存 1000 个整数：int[] 约 " + 1000 * Integer.BYTES
                + " 字节，ArrayList<Integer> 约 " + 1000 * 20 + " 字节（" + 20 / Integer.BYTES + " 倍）");
        // -> 输出: 装箱再拆箱：[5] 取出 5。存 1000 个整数：int[] 约 4000 字节，ArrayList<Integer> 约 20000 字节（5 倍）
        System.out.println("list.get(i) 还要多跳一次引用：先读数组里的引用，再读它指向的对象，对缓存也不友好");
        // -> 输出: list.get(i) 还要多跳一次引用：先读数组里的引用，再读它指向的对象，对缓存也不友好
        Integer a = 127, b = 127;   // 两个 127 都是装箱时从缓存取的同一个对象
        Integer c = 128, d = 128;   // 超出缓存范围，各自创建新对象
        // [避坑] == 比较的是“是不是同一个对象”，不是值。装箱的整数只在 -128 ~ 127 之间才保证是同一个对象。
        System.out.println("Integer 用 == 比较：127 == 127 为 " + (a == b) + "，128 == 128 为 " + (c == d) + "（== 比的是引用）");
        // -> 输出: Integer 用 == 比较：127 == 127 为 true，128 == 128 为 false（== 比的是引用）
        System.out.println("要比值请用 equals（c.equals(d) 为 " + c.equals(d) + "）；数据量大时直接用 int[]，没有装箱就没有这个坑");
        // -> 输出: 要比值请用 equals（c.equals(d) 为 true）；数据量大时直接用 int[]，没有装箱就没有这个坑
    }

    // ---------------------------------------------------------------- 5. Arrays 工具

    static void demoArraysUtils() {
        int[] a = {5, 1, 4, 1, 5, 9, 2, 6};
        Arrays.sort(a);   // [复杂度] O(n log n)。 [原理] 基本类型用双轴快速排序（不稳定），对象数组用稳定的 TimSort
        System.out.println("sort           " + Arrays.toString(a) + "（原地排序，原数组被修改）");
        // -> 输出: sort           [1, 1, 2, 4, 5, 5, 6, 9]（原地排序，原数组被修改）
        // [避坑] binarySearch 的前提是有序！找不到时返回 -(插入点) - 1：结果是负数说明没找到，-结果 - 1 就是该插入的位置。
        //        找到时如果有重复值，不保证返回的是哪一个。
        int found = Arrays.binarySearch(a, 5), missing = Arrays.binarySearch(a, 3);
        System.out.println("binarySearch   找 5 得 " + found + "；找 3 得 " + missing + "（没找到：3 应插在下标 " + (-missing - 1) + "）");
        // -> 输出: binarySearch   找 5 得 5；找 3 得 -4（没找到：3 应插在下标 3）
        System.out.println("copyOf         copyOf(a, 4) = " + Arrays.toString(Arrays.copyOf(a, 4)) + "   copyOf(a, 10) = "
                + Arrays.toString(Arrays.copyOf(a, 10)));
        // -> 输出: copyOf         copyOf(a, 4) = [1, 1, 2, 4]   copyOf(a, 10) = [1, 1, 2, 4, 5, 5, 6, 9, 0, 0]
        int[] filled = new int[4];
        Arrays.fill(filled, 7);
        System.out.println("fill           " + Arrays.toString(filled));
        // -> 输出: fill           [7, 7, 7, 7]
        // [避坑] asList 返回的是“数组的定长视图”（Arrays 的内部类），不是 java.util.ArrayList：能 set，不能 add / remove（见第 7 节）。
        List<String> view = Arrays.asList("x", "y", "z");
        System.out.println("asList         " + view + "   getClass().getName() = " + view.getClass().getName());
        // -> 输出: asList         [x, y, z]   getClass().getName() = java.util.Arrays$ArrayList
        int[] b = a.clone();   // clone 复制出一个新数组（浅拷贝：二维数组时只复制“各个行数组的引用”）
        System.out.println("equals         Arrays.equals(a, b) = " + Arrays.equals(a, b) + "（逐元素比较）");
        // -> 输出: equals         Arrays.equals(a, b) = true（逐元素比较）
    }

    // ---------------------------------------------------------------- 6. 行优先

    static void demoRowMajor() {
        int[][] m = {
                {1, 2, 3, 4},
                {5, 6, 7, 8},
                {9, 10, 11, 12}
        };
        // [原理] Java 的二维数组是“数组的数组”：m 本身是 3 个引用，每个引用指向一个内部连续的 int[4]。
        //        它的逻辑顺序是行优先：先排完第 0 行，再排第 1 行…… 所以按行遍历时，相邻两次访问落在同一个行数组里。
        StringBuilder rowMajor = new StringBuilder();
        StringBuilder colMajor = new StringBuilder();
        for (int i = 0; i < m.length; i++) {          // 外层走行、内层走列：i 变得慢，j 变得快
            for (int j = 0; j < m[i].length; j++) {
                rowMajor.append(m[i][j]).append(' ');
            }
        }
        for (int j = 0; j < m[0].length; j++) {      // 外层走列：每读一个数，行下标 i 都跳一次
            for (int i = 0; i < m.length; i++) {
                colMajor.append(m[i][j]).append(' ');
            }
        }
        System.out.println("按行访问（i 在外层）：" + rowMajor.toString().trim() + "   ← 顺着内存顺序走");
        // -> 输出: 按行访问（i 在外层）：1 2 3 4 5 6 7 8 9 10 11 12   ← 顺着内存顺序走
        System.out.println("按列访问（j 在外层）：" + colMajor.toString().trim() + "   ← 每读一个数就跳到另一个行数组");
        // -> 输出: 按列访问（j 在外层）：1 5 9 2 6 10 3 7 11 4 8 12   ← 每读一个数就跳到另一个行数组
        // [原理] CPU 从内存取数的最小单位是缓存行（x86 多为 64 字节，Apple Silicon 为 128 字节，能装 16 或 32 个 int）：
        //        读一个元素时，它附近的元素会被一起搬进缓存。矩阵不大时整个都在缓存里，两种顺序差不多；
        //        一旦矩阵超过缓存容量，按列遍历每读一个 int 就得重新搬一个缓存行，同一行里其余的元素全浪费。
        System.out.println("所以双重循环的顺序要和内存顺序一致：外层走行、内层走列（实测对比见 ./jw bench 02）");
        // -> 输出: 所以双重循环的顺序要和内存顺序一致：外层走行、内层走列（实测对比见 ./jw bench 02）
    }

    // ---------------------------------------------------------------- 7. 常见坑

    static void demoPitfalls() {
        String[] arr = {"a", "b", "c"};
        List<String> view = Arrays.asList(arr);
        view.set(0, "A");   // set 允许，而且会写回原数组：它只是“套在数组上的视图”
        System.out.println("Arrays.asList：set 会写回原数组 " + Arrays.toString(arr) + "；add → " + caught(() -> view.add("d")));
        // -> 输出: Arrays.asList：set 会写回原数组 [A, b, c]；add → UnsupportedOperationException
        System.out.println("List.of：set → " + caught(() -> List.of(1, 2, 3).set(0, 9)) + "（不可变列表：不能增删改，也不能放 null）");
        // -> 输出: List.of：set → UnsupportedOperationException（不可变列表：不能增删改，也不能放 null）
        int[] ints = {1, 2, 3};
        // [避坑] 写 List<Integer> wrong = Arrays.asList(ints); 编译不过：泛型不接受基本类型，
        //        int[] 不是 Integer[]，于是整个数组被当成了列表里的“一个元素”。
        System.out.println("int[] 转 List：Arrays.asList(ints).size() = " + Arrays.asList(ints).size() + "（整个数组被当成了一个元素）");
        // -> 输出: int[] 转 List：Arrays.asList(ints).size() = 1（整个数组被当成了一个元素）
        System.out.println("正确写法 Arrays.stream(ints).boxed().toList() = " + Arrays.stream(ints).boxed().toList());
        // -> 输出: 正确写法 Arrays.stream(ints).boxed().toList() = [1, 2, 3]
        int[] p = {1, 2, 3}, q = {1, 2, 3};
        // [原理] 数组没有重写 equals，用的就是 Object.equals（比地址）；== 同样比地址。想比内容要用 Arrays.equals。
        System.out.println("比较数组：p == q 为 " + (p == q) + "，p.equals(q) 为 " + p.equals(q) + "，Arrays.equals(p, q) 为 " + Arrays.equals(p, q));
        // -> 输出: 比较数组：p == q 为 false，p.equals(q) 为 false，Arrays.equals(p, q) 为 true
        // [避坑] 直接打印数组得到的是“[I@” 加一串十六进制的地址，不含元素：要用 Arrays.toString（二维用 deepToString）。
        System.out.println("打印数组：p.toString() 以 \"[I@\" 开头 = " + p.toString().startsWith("[I@") + "，Arrays.toString(p) = " + Arrays.toString(p));
        // -> 输出: 打印数组：p.toString() 以 "[I@" 开头 = true，Arrays.toString(p) = [1, 2, 3]
    }

    // ---------------------------------------------------------------- 基准计时

    /**
     * 基准计时（./jw bench 02）：(a) 按行 vs 按列遍历二维数组；(b) 逐个追加的 ArrayList&lt;Integer&gt; vs 预分配的 int[]。
     *
     * <p>[注意] 绝对毫秒数与机器、JVM 预热有关，每次都不一样，所以下面的标注是“输出示意”。
     *           要看的是规律：按列遍历明显慢于按行；装箱的 List 明显慢于原生数组。
     */
    static void bench() {
        System.out.println("基准计时：每个规模跑 5 次取中位数（毫秒）。数值与机器有关，看倍数不看绝对值");
        // -> 输出示意: 基准计时：每个规模跑 5 次取中位数（毫秒）。数值与机器有关，看倍数不看绝对值
        System.out.println("(a) 给 n × n 的 int 二维数组求和");
        // -> 输出示意: (a) 给 n × n 的 int 二维数组求和
        System.out.println("n          按行      按列    按列 / 按行");
        // -> 输出示意: n          按行      按列    按列 / 按行
        double colRatio = 0;
        for (int n : new int[]{2000, 4000}) {
            int[][] m = new int[n][n];
            double row = medianMillis(() -> sink += sumRowMajor(m));
            double col = medianMillis(() -> sink += sumColMajor(m));
            colRatio = col / row;
            System.out.printf("%-10d %8.2f %8.2f %12.1f%n", n, row, col, colRatio);
            // -> 输出示意: 2000           0.73     3.18          4.3
        }
        System.out.println("(b) 存 n 个整数：ArrayList<Integer> 逐个 add（装箱 + 偶尔扩容）vs 预分配的 int[n] 直接写");
        // -> 输出示意: (b) 存 n 个整数：ArrayList<Integer> 逐个 add（装箱 + 偶尔扩容）vs 预分配的 int[n] 直接写
        System.out.println("n          List     int[]    List / int[]");
        // -> 输出示意: n          List     int[]    List / int[]
        double boxedRatio = 0;
        for (int n : new int[]{1_000_000, 4_000_000}) {
            double boxed = medianMillis(() -> sink += fillBoxed(n));
            double primitive = medianMillis(() -> sink += fillPrimitive(n));
            boxedRatio = boxed / primitive;
            System.out.printf("%-10d %8.2f %8.2f %12.1f%n", n, boxed, primitive, boxedRatio);
            // -> 输出示意: 1000000        2.98     0.47          6.4
        }
        System.out.printf("结论：n = 4000 时按列遍历是按行的 %.0f 倍（缓存不友好）；n = 400 万时装箱 List 的追加是 int[] 的 %.0f 倍%n",
                colRatio, boxedRatio);
        // -> 输出示意: 结论：n = 4000 时按列遍历是按行的 7 倍（缓存不友好）；n = 400 万时装箱 List 的追加是 int[] 的 27 倍
    }

    /** 按行求和。 [复杂度] O(n²)，访问顺序与内存顺序一致。 */
    static long sumRowMajor(int[][] m) {
        long sum = 0;
        for (int[] row : m) for (int v : row) sum += v;
        return sum;
    }

    /** 按列求和。 [复杂度] 同样是 O(n²) 步，但每一步都跳到另一个行数组（跨度是一整行），缓存不友好。 */
    static long sumColMajor(int[][] m) {
        long sum = 0;
        for (int j = 0; j < m[0].length; j++) for (int[] row : m) sum += row[j];
        return sum;
    }

    /** 逐个追加 n 个装箱的整数。 */
    static int fillBoxed(int n) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < n; i++) list.add(i);
        return list.get(n - 1);
    }

    /** 预分配 n 个格子的 int[]，直接按下标写。 */
    static int fillPrimitive(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i;
        return a[n - 1];
    }

    /** 接收计时任务的计算结果，防止 JIT 把“没人用的计算”整段删除。 */
    static volatile long sink;

    /**
     * 先空跑 300 毫秒等 JIT 预热，再跑 5 次取中位数（与第 01 课的 bench 相同）。
     *
     * <p>[原理] Java 代码一开始是解释执行的，被执行成千上万次之后 JIT 才会把它编译成机器码。不预热就计时，
     *           测到的是“解释执行”的速度。取中位数而不是平均数，是为了不被操作系统的偶尔抖动带偏。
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
}

// ============================================================================
// 本课速记卡片（Cheat Sheet）
// ----------------------------------------------------------------------------
// 1. 数组连续存储：a[i] 的地址 = 基址 + i × 元素大小，所以按下标访问 O(1)；越界抛 ArrayIndexOutOfBoundsException
// 2. 插入 / 删除 = 搬移：头部 O(n)，尾部 O(1)，随机位置平均搬一半；二维数组要按行遍历才缓存友好
// 3. 动态数组 = 数组 + size + 扩容：追加均摊 O(1)；size 是元素个数，capacity 是底层数组长度
// 4. int[] 没有装箱、省内存；ArrayList<Integer> 每个元素多一个 Integer 对象和一次引用跳转
// 5. Arrays.asList 是定长视图，List.of 不可变，数组比较用 Arrays.equals，打印用 Arrays.toString
// 6. 下一课：lessons/03_linked_list —— 链表插入删除不用搬移，代价是失去 O(1) 的随机访问
// ============================================================================
