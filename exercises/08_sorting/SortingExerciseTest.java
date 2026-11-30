import static dsa.Test.assertEquals;
import static dsa.Test.done;
import static dsa.Test.test;

import java.util.Arrays;
import java.util.Random;

/** 第 08 课判题测试：运行方式 ./jw test 08（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 函数名(...)，不用每次加 SortingExercise. 前缀（Java 不允许从无名包做 static import）。
public class SortingExerciseTest extends SortingExercise {

    public static void main(String[] args) {
        test("mergeSort：常规、重复元素", () -> {
            assertSorted(new int[]{5, 2, 9, 1, 5, 6}, new int[]{1, 2, 5, 5, 6, 9}, "mergeSort");
            assertSorted(new int[]{3, 3, 3}, new int[]{3, 3, 3}, "mergeSort");
        });

        test("mergeSort：空数组与单个元素", () -> {
            assertSorted(new int[]{}, new int[]{}, "mergeSort");
            assertSorted(new int[]{42}, new int[]{42}, "mergeSort");
        });

        test("mergeSort：逆序、已有序，并与 Arrays.sort 对拍 20 轮随机数组", () -> {
            assertSorted(new int[]{9, 7, 5, 3, 1}, new int[]{1, 3, 5, 7, 9}, "mergeSort");
            assertSorted(new int[]{1, 2, 3}, new int[]{1, 2, 3}, "mergeSort");
            Random rnd = new Random(8);
            for (int round = 0; round < 20; round++) {
                int[] a = new int[rnd.nextInt(100)];
                for (int i = 0; i < a.length; i++) {
                    a[i] = rnd.nextInt(50) - 25;
                }
                int[] expected = a.clone();
                Arrays.sort(expected);
                assertSorted(a, expected, "mergeSort");
            }
        });

        test("quickSort：常规、重复、全相同", () -> {
            assertSorted(new int[]{8, 3, 5, 1, 9, 2, 7, 4}, new int[]{1, 2, 3, 4, 5, 7, 8, 9}, "quickSort");
            assertSorted(new int[]{2, 1, 2, 0, 2, 1}, new int[]{0, 1, 1, 2, 2, 2}, "quickSort");
            assertSorted(new int[]{7, 7, 7, 7}, new int[]{7, 7, 7, 7}, "quickSort");
        });

        test("quickSort：空数组与单个元素", () -> {
            assertSorted(new int[]{}, new int[]{}, "quickSort");
            assertSorted(new int[]{42}, new int[]{42}, "quickSort");
        });

        test("quickSort：50 000 个已经有序的数——不能栈溢出，1 秒内排完", () -> {
            int[] a = new int[50_000];
            for (int i = 0; i < a.length; i++) {
                a[i] = i;
            }
            quickSort(a);
            assertEquals(0, a[0]);
            assertEquals(49_999, a[49_999]);
        });

        test("quickSort：逆序，并与 Arrays.sort 对拍 20 轮随机数组", () -> {
            assertSorted(new int[]{5, 4, 3, 2, 1}, new int[]{1, 2, 3, 4, 5}, "quickSort");
            Random rnd = new Random(9);
            for (int round = 0; round < 20; round++) {
                int[] a = new int[rnd.nextInt(100)];
                for (int i = 0; i < a.length; i++) {
                    a[i] = rnd.nextInt(50) - 25;
                }
                int[] expected = a.clone();
                Arrays.sort(expected);
                assertSorted(a, expected, "quickSort");
            }
        });

        test("countingSort：常规，不修改原数组", () -> {
            int[] origin = {3, 1, 3, 0, 2, 3, 1};
            int[] out = countingSort(origin, 3);
            assertEquals(new int[]{0, 1, 1, 2, 3, 3, 3}, out);
            assertEquals(new int[]{3, 1, 3, 0, 2, 3, 1}, origin); // 原数组不能被改动
        });

        test("countingSort：空数组、全 0、只用最大值", () -> {
            assertEquals(new int[]{}, countingSort(new int[]{}, 5));
            assertEquals(new int[]{0, 0, 0}, countingSort(new int[]{0, 0, 0}, 0));
            assertEquals(new int[]{5, 5}, countingSort(new int[]{5, 5}, 5));
        });

        test("largestNumber：按“拼出来更大”排序，而不是按数值大小", () -> {
            assertEquals("9534330", largestNumber(new int[]{3, 30, 34, 5, 9})); // 3 排在 30 前面
            assertEquals("0", largestNumber(new int[]{0, 0})); // 全 0
            assertEquals("10", largestNumber(new int[]{10})); // 单个
            int[] ones = new int[30]; // 30 个 1：结果就是 30 个字符 "1"
            java.util.Arrays.fill(ones, 1);
            assertEquals("1".repeat(30), largestNumber(ones));
        });

        done();
    }

    /** 用指定算法排序 a 的副本，并与 expected 逐项比较。 */
    static void assertSorted(int[] input, int[] expected, String algo) {
        int[] a = input.clone();
        if (algo.equals("mergeSort")) {
            mergeSort(a);
        } else if (algo.equals("quickSort")) {
            quickSort(a);
        } else {
            throw new IllegalArgumentException("未知的算法: " + algo);
        }
        assertEquals(expected, a);
    }
}
