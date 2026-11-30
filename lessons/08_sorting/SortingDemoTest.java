import static dsa.Test.assertEquals;
import static dsa.Test.done;
import static dsa.Test.test;
import static dsa.Test.assertTrue;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

/**
 * 第 08 课的课程测试：把每种手写排序都与 Arrays.sort 对拍。运行方式：./jw selftest 08
 * 继承 SortingDemo 只是为了在测试里直接写 函数名(...)，不用每次加 SortingDemo. 前缀
 * （Java 不允许从无名包做 static import）。
 */
public class SortingDemoTest extends SortingDemo {

    public static void main(String[] args) {
        test("七种原地排序：30 轮随机数组（长度 0~79，含负数与重复）都与 Arrays.sort 一致", () -> {
            Random rnd = new Random(20261128);
            for (int round = 0; round < 30; round++) {
                int[] origin = new int[rnd.nextInt(80)];
                for (int i = 0; i < origin.length; i++) {
                    origin[i] = rnd.nextInt(200) - 100;
                }
                int[] expected = origin.clone();
                Arrays.sort(expected);
                assertEquals(expected, selectionSorted(origin));
                assertEquals(expected, insertionSorted(origin));
                assertEquals(expected, bubbleSorted(origin));
                assertEquals(expected, mergeSorted(origin));
                assertEquals(expected, quickSorted(origin));
                assertEquals(expected, quickRandomSorted(origin));
                assertEquals(expected, heapSorted(origin));
            }
        });

        test("边界：空数组、单元素、全部相同、已有序、逆序", () -> {
            int[][] cases = {{}, {7}, {4, 4, 4, 4, 4}, {1, 2, 3, 4, 5, 6, 7, 8}, {8, 7, 6, 5, 4, 3, 2, 1}};
            int[][] expected = {{}, {7}, {4, 4, 4, 4, 4}, {1, 2, 3, 4, 5, 6, 7, 8}, {1, 2, 3, 4, 5, 6, 7, 8}};
            for (int k = 0; k < cases.length; k++) {
                assertEquals(expected[k], mergeSorted(cases[k])); // 归并
                assertEquals(expected[k], quickSorted(cases[k])); // 快排
                assertEquals(expected[k], heapSorted(cases[k])); // 堆排
            }
        });

        test("计数排序：按值倒出，结果与排序一致", () -> {
            assertEquals(new int[]{0, 1, 1, 2, 3, 3, 3}, countingSort(new int[]{3, 1, 3, 0, 2, 3, 1}, 3));
            assertEquals(new int[]{}, countingSort(new int[]{}, 5)); // 空
            assertEquals(new int[]{5, 5}, countingSort(new int[]{5, 5}, 5)); // 只含最大值
            assertEquals(new int[]{0, 0, 1}, countingSort(new int[]{1, 0, 0}, 1)); // 只用两个取值
        });

        test("通用插入排序按比较器排序，并且保持相等元素的先后顺序（稳定）", () -> {
            Student[] a = {new Student("甲", 90), new Student("乙", 90), new Student("丙", 90), new Student("丁", 85)};
            insertionSort(a, Comparator.comparingInt(Student::score));
            assertEquals("丁,甲,乙,丙", names(a)); // 同为 90 的甲、乙、丙保持原来的先后
        });

        test("通用选择排序按比较器排序（结果有序，不保证稳定）", () -> {
            Student[] a = {new Student("丙", 70), new Student("甲", 90), new Student("丁", 70), new Student("乙", 85)};
            selectionSort(a, Comparator.comparingInt(Student::score));
            assertEquals("丙,丁,乙,甲", names(a)); // 丙、丁同分：谁在前选择排序不保证，这里只验证分数升序
        });

        test("partition：基准左边的都不大于它，右边的都不小于它，返回值是基准的下标", () -> {
            int[] a = {8, 3, 5, 1, 9, 2, 7, 4};
            int p = partition(a, 0, a.length - 1, new Counter());
            assertTrue(0 <= p && p < a.length);
            assertTrue(a[p] == 4); // 以末尾的 4 为基准
            checkPartitioned(a, p);
            Random rnd = new Random(7);
            for (int round = 0; round < 20; round++) {
                int[] b = new int[1 + rnd.nextInt(40)];
                for (int i = 0; i < b.length; i++) {
                    b[i] = rnd.nextInt(10);
                }
                checkPartitioned(b, partition(b, 0, b.length - 1, new Counter()));
            }
        });

        test("固定取末尾为基准的快排在 2000 个有序数上：结果正确但比较次数退化到 n(n-1)/2", () -> {
            int[] a = new int[2000];
            for (int i = 0; i < a.length; i++) {
                a[i] = i;
            }
            Counter c = new Counter();
            quickSort(a, c);
            assertEquals(1_999_000L, c.compares);
            for (int i = 0; i < a.length; i++) {
                if (a[i] != i) throw new AssertionError("下标 " + i + " 的元素不对: " + a[i]);
            }
        });

        test("pad：中文按 2 列宽补空格", () -> {
            assertEquals("算法  ", pad("算法", 6)); // “算法”占 4 列，再补 2 个空格到 6 列
            assertEquals("O(n)", pad("O(n)", 2)); // 已超过宽度：不截断、不补空格
        });

        done();
    }

    // ---- 包装：排好序的副本，方便逐个与 Arrays.sort 对拍 ----

    static int[] selectionSorted(int[] a) {
        int[] b = a.clone();
        selectionSort(b, new Counter());
        return b;
    }

    static int[] insertionSorted(int[] a) {
        int[] b = a.clone();
        insertionSort(b, new Counter());
        return b;
    }

    static int[] bubbleSorted(int[] a) {
        int[] b = a.clone();
        bubbleSort(b, new Counter());
        return b;
    }

    static int[] mergeSorted(int[] a) {
        int[] b = a.clone();
        mergeSort(b, new Counter());
        return b;
    }

    static int[] quickSorted(int[] a) {
        int[] b = a.clone();
        quickSort(b, new Counter());
        return b;
    }

    static int[] quickRandomSorted(int[] a) {
        int[] b = a.clone();
        quickSortRandomPivot(b, new Counter());
        return b;
    }

    static int[] heapSorted(int[] a) {
        int[] b = a.clone();
        heapSort(b, new Counter());
        return b;
    }

    static String names(Student[] students) {
        String[] names = new String[students.length];
        for (int i = 0; i < students.length; i++) {
            names[i] = students[i].name();
        }
        return String.join(",", names);
    }

    static void checkPartitioned(int[] a, int p) {
        for (int j = 0; j < p; j++) {
            assertTrue(a[j] <= a[p]);
        }
        for (int j = p + 1; j < a.length; j++) {
            assertTrue(a[j] >= a[p]);
        }
    }
}
