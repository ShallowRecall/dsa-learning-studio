import static dsa.Test.assertEquals;
import static dsa.Test.done;
import static dsa.Test.test;

/** 第 09 课判题测试：运行方式 ./jw test 09（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 lowerBound(...)，不用每次加 BinarySearchExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class BinarySearchExerciseTest extends BinarySearchExercise {

    public static void main(String[] args) {
        test("lowerBound：无重复元素时就是“插入位置”", () -> {
            int[] a = {1, 3, 5, 7, 9};
            assertEquals(2, lowerBound(a, 5)); // 恰好存在：返回它自己的下标
            assertEquals(2, lowerBound(a, 4)); // 4 不存在：它该插在 3 和 5 之间，即第一个 >= 4 的位置
            assertEquals(3, lowerBound(a, 6)); // 该插在 5 和 7 之间
            assertEquals(0, lowerBound(a, 0)); // 比所有元素都小
            assertEquals(0, lowerBound(a, 1));
            assertEquals(5, lowerBound(a, 10)); // 比所有元素都大：a.length
        });

        test("lowerBound：含重复元素时返回第一个", () -> {
            int[] a = {1, 3, 3, 3, 5, 5, 8}; // 下标 1、2、3 都是 3
            assertEquals(1, lowerBound(a, 3)); // 三个 3 里的第一个，不是 2 或 3
            assertEquals(4, lowerBound(a, 5)); // 两个 5 里的第一个
            assertEquals(4, lowerBound(a, 4)); // 4 不存在：第一个 >= 4 的是下标 4 的 5
            assertEquals(6, lowerBound(a, 6)); // 第一个 >= 6 的是下标 6 的 8
            assertEquals(1, lowerBound(a, 2));
            assertEquals(7, lowerBound(a, 9));
        });

        test("lowerBound 与 upperBound：空数组、单元素与 int 极值", () -> {
            assertEquals(0, lowerBound(new int[]{}, 5)); // 空数组：a.length = 0
            assertEquals(0, upperBound(new int[]{}, 5));
            int[] one = {7};
            assertEquals(0, lowerBound(one, 7));
            assertEquals(1, lowerBound(one, 8));
            assertEquals(0, lowerBound(one, 6));
            assertEquals(1, upperBound(one, 7));
            assertEquals(0, upperBound(one, 6));
            assertEquals(1, upperBound(one, 8));
            int[] edges = {Integer.MIN_VALUE, 0, Integer.MAX_VALUE};
            assertEquals(0, lowerBound(edges, Integer.MIN_VALUE)); // 等于 int 最小值
            assertEquals(1, upperBound(edges, Integer.MIN_VALUE));
            assertEquals(2, lowerBound(edges, Integer.MAX_VALUE)); // 等于 int 最大值
            assertEquals(3, upperBound(edges, Integer.MAX_VALUE));
        });

        test("upperBound：无重复元素", () -> {
            int[] a = {1, 3, 5, 7, 9};
            assertEquals(3, upperBound(a, 5)); // 第一个 > 5 的是下标 3 的 7
            assertEquals(2, upperBound(a, 4)); // 4 不存在：第一个 > 4 的是 5
            assertEquals(4, upperBound(a, 7));
            assertEquals(0, upperBound(a, 0)); // 比所有元素都小
            assertEquals(5, upperBound(a, 9)); // 没有比 9 大的：a.length
        });

        test("upperBound：含重复元素时返回最后一个的下一个", () -> {
            int[] a = {1, 3, 3, 3, 5, 5, 8}; // 下标 1、2、3 都是 3；下标 4、5 都是 5
            assertEquals(4, upperBound(a, 3)); // 最后一个 3 在下标 3，再往后一个
            assertEquals(6, upperBound(a, 5));
            assertEquals(4, upperBound(a, 4)); // 4 不存在：与 lowerBound(a, 4) 相同，说明 4 不在数组里
            assertEquals(1, upperBound(a, 1));
            assertEquals(7, upperBound(a, 8));
        });

        test("lowerBound 与 upperBound：大数组上与暴力法对拍", () -> {
            int[] a = new int[100_000];
            for (int i = 0; i < a.length; i++) {
                a[i] = i / 3; // 每个值连续出现 3 次：下标 0..2 是 0，3..5 是 1，……，99999 是 33333
            }
            for (int target : new int[]{-1, 0, 1, 2, 500, 16666, 16667, 33332, 33333, 33334, 99999}) {
                int lower = lowerBound(a, target);
                int upper = upperBound(a, target);
                assertEquals(bruteLower(a, target), lower); // 期望值来自逐个扫描
                assertEquals(bruteUpper(a, target), upper);
                // 约定：等于 target 的下标恰好是 [lower, upper) —— 逐个下标验证
                for (int i = 0; i < a.length; i++) {
                    assertEquals(i >= lower && i < upper, a[i] == target);
                }
            }
            assertEquals(99996, lowerBound(a, 33332)); // 33332 占 99996、99997、99998 三个下标：第一个是 99996
            assertEquals(99999, upperBound(a, 33332)); // 最后一个 33332 的下一个是 99999
            assertEquals(99999, lowerBound(a, 33333)); // 33333 只有 99999 一个
            assertEquals(100000, upperBound(a, 33333)); // 它是最大值：再往后就是 a.length
        });

        test("searchRotated：没有旋转、旋转点在中间、目标不存在", () -> {
            int[] sorted = {0, 1, 2, 4, 5, 6, 7}; // 没有旋转：就是普通的升序数组
            assertEquals(4, searchRotated(sorted, 5));
            assertEquals(6, searchRotated(sorted, 7));
            assertEquals(-1, searchRotated(sorted, 3));
            int[] rotated = {4, 5, 6, 7, 0, 1, 2}; // 把它旋转 4 位
            assertEquals(4, searchRotated(rotated, 0)); // 在右边那一半
            assertEquals(1, searchRotated(rotated, 5)); // 在左边那一半
            assertEquals(6, searchRotated(rotated, 2));
            assertEquals(-1, searchRotated(rotated, 3));
            assertEquals(-1, searchRotated(rotated, 8));
            int[] negatives = {0, 2, 4, -5, -3, -1}; // 升序 [-5, -3, -1, 0, 2, 4] 旋转 3 位
            assertEquals(4, searchRotated(negatives, -3));
            assertEquals(3, searchRotated(negatives, -5));
            assertEquals(2, searchRotated(negatives, 4));
            assertEquals(-1, searchRotated(negatives, 1));
        });

        test("searchRotated：目标在断点两侧、空数组、单元素、两个元素", () -> {
            int[] a = {6, 7, 1, 2, 3, 4, 5}; // 断点在下标 2（7 和 1 之间）
            assertEquals(0, searchRotated(a, 6)); // 断点左边最大的
            assertEquals(1, searchRotated(a, 7));
            assertEquals(2, searchRotated(a, 1)); // 断点右边最小的
            assertEquals(6, searchRotated(a, 5));
            assertEquals(-1, searchRotated(a, 8));
            assertEquals(-1, searchRotated(a, 0));
            assertEquals(-1, searchRotated(new int[]{}, 1)); // 空数组
            assertEquals(0, searchRotated(new int[]{5}, 5)); // 单元素
            assertEquals(-1, searchRotated(new int[]{5}, 4));
            assertEquals(-1, searchRotated(new int[]{5}, 6));
            assertEquals(0, searchRotated(new int[]{2, 1}, 2)); // 两个元素：[1, 2] 旋转 1 位
            assertEquals(1, searchRotated(new int[]{2, 1}, 1));
            assertEquals(-1, searchRotated(new int[]{2, 1}, 3));
        });

        test("minEatingSpeed：LeetCode 875 的三个示例", () -> {
            assertEquals(4, minEatingSpeed(new int[]{3, 6, 7, 11}, 8)); // 速度 4：1 + 2 + 2 + 3 = 8 小时；速度 3 要 10 小时
            assertEquals(30, minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 5));
            assertEquals(23, minEatingSpeed(new int[]{30, 11, 23, 4, 20}, 6));
        });

        test("minEatingSpeed：h 等于堆数、h 很大、单堆", () -> {
            assertEquals(11, minEatingSpeed(new int[]{3, 6, 7, 11}, 4)); // 每小时只能吃一堆：只能按最大的那堆来
            assertEquals(1, minEatingSpeed(new int[]{3, 6, 7, 11}, 27)); // 速度 1 恰好要 3 + 6 + 7 + 11 = 27 小时
            assertEquals(2, minEatingSpeed(new int[]{3, 6, 7, 11}, 26)); // 速度 1 要 27 小时，来不及
            assertEquals(5, minEatingSpeed(new int[]{5}, 1));
            assertEquals(3, minEatingSpeed(new int[]{5}, 2)); // ceil(5 / 3) = 2 小时；速度 2 也要 3 小时
            assertEquals(1, minEatingSpeed(new int[]{5}, 5));
        });

        test("minEatingSpeed：与“k 从 1 试到最大堆”的暴力解对拍", () -> {
            int[] piles = {7, 3, 9, 2, 5};
            for (int h = 5; h <= 26; h++) { // h 从堆数（5）到总根数（26），覆盖每一种可能的答案 1 ~ 9
                assertEquals(bruteSpeed(piles, h), minEatingSpeed(piles, h));
            }
            assertEquals(9, minEatingSpeed(piles, 5));
            assertEquals(1, minEatingSpeed(piles, 26));
        });

        test("minEatingSpeed：piles[i] 达到 10^9、h 达到 2 × 10^9，总小时数必须用 long", () -> {
            // 3 堆各 10 亿根、15 亿小时：速度 1 时共 30 亿小时，来不及；速度 2 时每堆 5 亿小时、共 15 亿，恰好来得及。所以答案是 2。
            // 速度 1 处的 30 亿小时超过 int 上限 2147483647：用 int 累加会回绕成负数，误判成“来得及”而返回 1。
            assertEquals(2, minEatingSpeed(new int[]{1_000_000_000, 1_000_000_000, 1_000_000_000}, 1_500_000_000));
            // 4 堆各 10 亿根、20 亿小时：速度 2 时共 20 亿小时，恰好来得及，答案是 2；int 版同样会返回 1。
            assertEquals(2, minEatingSpeed(new int[]{1_000_000_000, 1_000_000_000, 1_000_000_000, 1_000_000_000}, 2_000_000_000));
            // 同样的 4 堆、只给 10 亿小时：速度 4 时每堆 2.5 亿小时、共 10 亿，恰好来得及；速度 3 要 13.3 亿小时。
            assertEquals(4, minEatingSpeed(new int[]{1_000_000_000, 1_000_000_000, 1_000_000_000, 1_000_000_000}, 1_000_000_000));
            assertEquals(1_000_000_000, minEatingSpeed(new int[]{1_000_000_000}, 1)); // 单堆 1 小时：只能一口吃光
            assertEquals(500_000_000, minEatingSpeed(new int[]{1_000_000_000}, 2));
        });

        done();
    }

    /** 暴力解：从左往右找到第一个 >= target 的下标（只在测试里用）。 */
    private static int bruteLower(int[] a, int target) {
        for (int i = 0; i < a.length; i++) {
            if (a[i] >= target) {
                return i;
            }
        }
        return a.length;
    }

    /** 暴力解：从左往右找到第一个 > target 的下标（只在测试里用）。 */
    private static int bruteUpper(int[] a, int target) {
        for (int i = 0; i < a.length; i++) {
            if (a[i] > target) {
                return i;
            }
        }
        return a.length;
    }

    /** 暴力解：k 从 1 试到最大的一堆，第一个来得及的就是答案（只在测试里用）。 */
    private static int bruteSpeed(int[] piles, int h) {
        int max = 0;
        for (int pile : piles) {
            max = Math.max(max, pile);
        }
        for (int k = 1; k <= max; k++) {
            long hours = 0;
            for (int pile : piles) {
                hours += (pile - 1) / k + 1;
            }
            if (hours <= h) {
                return k;
            }
        }
        throw new IllegalStateException("h 比总根数还小，吃不完");
    }
}
