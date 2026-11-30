import static dsa.Test.assertEquals;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.test;

/** 第 17 课判题测试：运行方式 ./jw test 17（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 climbStairs(...)，不用每次加 DynamicProgrammingExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class DynamicProgrammingExerciseTest extends DynamicProgrammingExercise {

    public static void main(String[] args) {
        test("climbStairs：小规模可以手算", () -> {
            assertEquals(1, climbStairs(0)); // 题目约定 f(0) = 1
            assertEquals(1, climbStairs(1));
            assertEquals(2, climbStairs(2)); // 1+1、2
            assertEquals(3, climbStairs(3)); // 1+1+1、1+2、2+1
            assertEquals(5, climbStairs(4));
            assertEquals(8, climbStairs(5));
            assertEquals(89, climbStairs(10));
        });

        test("climbStairs：较大规模，结果没有超过 int", () -> {
            assertEquals(10946, climbStairs(20));
            assertEquals(1346269, climbStairs(30));
            assertEquals(1836311903, climbStairs(45)); // f(44) + f(43) = 1134903170 + 701408733
            assertEquals(climbStairs(44) + climbStairs(43), climbStairs(45));
        });

        test("rob：常规输入", () -> {
            assertEquals(12, rob(new int[]{2, 7, 9, 3, 1})); // 偷下标 0、2、4
            assertEquals(4, rob(new int[]{1, 2, 3, 1})); // 偷下标 0、2
            assertEquals(21, rob(new int[]{2, 7, 9, 3, 1, 10})); // 2 + 9 + 10
            assertEquals(4, rob(new int[]{2, 1, 1, 2})); // 首尾两家不相邻：2 + 2
        });

        test("rob：空数组、单元素、重复值与全为 0", () -> {
            assertEquals(0, rob(new int[]{}));
            assertEquals(5, rob(new int[]{5}));
            assertEquals(6, rob(new int[]{3, 3, 3})); // 偷下标 0、2
            assertEquals(0, rob(new int[]{0, 0, 0}));
            assertEquals(10, rob(new int[]{5, 1, 1, 5}));
        });

        test("knapsack：经典小例子，每件只能选一次", () -> {
            assertEquals(35, knapsack(new int[]{1, 3, 4}, new int[]{15, 20, 30}, 4)); // 1 + 3，重量恰好 4
            assertEquals(5, knapsack(new int[]{3}, new int[]{5}, 9)); // 不是 15：不能把同一件选三次
            assertEquals(10, knapsack(new int[]{2, 3, 4, 5}, new int[]{3, 4, 5, 6}, 8)); // 选重量 3、5 的两件
            assertEquals(7, knapsack(new int[]{10, 2}, new int[]{100, 7}, 5)); // 太重的直接跳过
        });

        test("knapsack：空物品、容量为 0、装不下与恰好装满", () -> {
            assertEquals(0, knapsack(new int[]{}, new int[]{}, 10));
            assertEquals(0, knapsack(new int[]{1, 2}, new int[]{3, 4}, 0));
            assertEquals(0, knapsack(new int[]{5, 6}, new int[]{10, 20}, 4)); // 什么都装不下
            assertEquals(9, knapsack(new int[]{2, 3, 1}, new int[]{3, 4, 2}, 6)); // 三件全部装下
            assertEquals(7, knapsack(new int[]{2, 3, 1}, new int[]{3, 4, 2}, 5)); // 选 2、3 两件
        });

        test("knapsack：12 件物品，与暴力枚举的答案对照", () -> {
            int[] weights = {3, 5, 7, 2, 4, 9, 6, 8, 1, 10, 2, 3};
            int[] values = {4, 6, 8, 3, 5, 10, 7, 9, 2, 12, 1, 4};
            int expected = bruteForce(weights, values, 0, 30); // 枚举全部 2^12 个子集
            assertTrue(expected > 0);
            assertEquals(expected, knapsack(weights, values, 30));
            assertEquals(bruteForce(weights, values, 0, 13), knapsack(weights, values, 13));
        });

        test("lengthOfLIS：常规输入与“严格”递增", () -> {
            assertEquals(4, lengthOfLIS(new int[]{10, 9, 2, 5, 3, 7, 101, 18})); // 2、3、7、18
            assertEquals(4, lengthOfLIS(new int[]{0, 1, 0, 3, 2, 3})); // 0、1、2、3
            assertEquals(1, lengthOfLIS(new int[]{7, 7, 7, 7, 7, 7, 7})); // 相等不算递增
            assertEquals(3, lengthOfLIS(new int[]{1, 2, 2, 3}));
            assertEquals(6, lengthOfLIS(new int[]{1, 3, 6, 7, 9, 4, 10, 5, 6})); // 1、3、6、7、9、10
        });

        test("lengthOfLIS：空数组、单元素、升降序与较大的输入", () -> {
            assertEquals(0, lengthOfLIS(new int[]{}));
            assertEquals(1, lengthOfLIS(new int[]{5}));
            assertEquals(5, lengthOfLIS(new int[]{1, 2, 3, 4, 5}));
            assertEquals(1, lengthOfLIS(new int[]{5, 4, 3, 2, 1}));
            int[] blocks = new int[2000]; // 50 段 1 到 40：每段内部递增，跨段断开，最长长度是 40
            for (int i = 0; i < blocks.length; i++) {
                blocks[i] = i % 40 + 1;
            }
            assertEquals(40, lengthOfLIS(blocks));
        });

        test("minDistance：经典例子与相同的字符串", () -> {
            assertEquals(3, minDistance("horse", "ros"));
            assertEquals(5, minDistance("intention", "execution"));
            assertEquals(0, minDistance("abc", "abc"));
            assertEquals(3, minDistance("kitten", "sitting"));
            assertEquals(2, minDistance("flaw", "lawn"));
        });

        test("minDistance：空串与单字符", () -> {
            assertEquals(3, minDistance("", "abc")); // 插入 3 次
            assertEquals(3, minDistance("abc", "")); // 删除 3 次
            assertEquals(0, minDistance("", ""));
            assertEquals(0, minDistance("a", "a"));
            assertEquals(1, minDistance("a", "b")); // 替换 1 次
            assertEquals(1, minDistance("abc", "abd"));
            assertEquals(1, minDistance("abc", "ab"));
        });

        done();
    }

    /** 暴力枚举（对照用）：从第 i 件物品开始，容量还剩 capacity 时的最大价值。每件物品选或不选。 */
    private static int bruteForce(int[] weights, int[] values, int i, int capacity) {
        if (i == weights.length || capacity == 0) {
            return 0;
        }
        int skip = bruteForce(weights, values, i + 1, capacity);
        if (weights[i] > capacity) {
            return skip;
        }
        int take = values[i] + bruteForce(weights, values, i + 1, capacity - weights[i]);
        return Math.max(skip, take);
    }
}
