import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** 第 07 课判题测试：运行方式 ./jw test 07（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 pow(...)，不用每次加 RecursionExercise. 前缀（Java 不允许从无名包做 static import）。
public class RecursionExerciseTest extends RecursionExercise {

    public static void main(String[] args) {
        test("pow：exp 为 0、1、2，底数为 0 或负数", () -> {
            assertEquals(1L, pow(5, 0));   // 任何数的 0 次幂是 1
            assertEquals(1L, pow(0, 0));   // 约定 0 的 0 次幂也是 1
            assertEquals(0L, pow(0, 5));
            assertEquals(7L, pow(7, 1));
            assertEquals(49L, pow(7, 2));
            assertEquals(-3L, pow(-3, 1));
            assertEquals(9L, pow(-3, 2));
            assertEquals(-8L, pow(-2, 3));
        });

        test("pow：奇偶指数混合、接近 long 上限的结果", () -> {
            assertEquals(1024L, pow(2, 10));
            assertEquals(8192L, pow(2, 13));                 // 本课演示的例子：13 = 8 + 4 + 1
            assertEquals(4611686018427387904L, pow(2, 62));  // long 装得下的最大的 2 的幂
            assertEquals(4052555153018976267L, pow(3, 39));  // long 装得下的最大的 3 的幂
            assertEquals(-2147483648L, pow(-2, 31));         // 负底数的奇数次幂是负数
            assertEquals(1073741824L, pow(-2, 30));         // 偶数次幂是正数
        });

        test("pow：exp 达到 int 上限（O(log exp) 才能立刻返回）", () -> {
            assertEquals(1L, pow(1, Integer.MAX_VALUE));    // 朴素连乘要乘 20 多亿次
            assertEquals(-1L, pow(-1, Integer.MAX_VALUE));  // 奇数次：-1
            assertEquals(1L, pow(-1, Integer.MAX_VALUE - 1)); // 偶数次：1
            assertEquals(1L, pow(123456789L, 0));
        });

        test("hanoi：n = 0、-1 时不追加任何移动", () -> {
            List<String> moves = new ArrayList<>(List.of("X->Y"));   // 先放一个占位元素，确认它后面没有被追加东西
            hanoi(0, 'A', 'C', 'B', moves);
            hanoi(-1, 'A', 'C', 'B', moves);
            assertEquals(List.of("X->Y"), moves);
            List<String> empty = new ArrayList<>();
            hanoi(0, 'A', 'C', 'B', empty);
            assertEquals(List.of(), empty);
        });

        test("hanoi：n = 1、2、3 的移动顺序", () -> {
            List<String> one = new ArrayList<>();
            hanoi(1, 'A', 'C', 'B', one);
            assertEquals(List.of("A->C"), one);   // 只有一个盘：直接搬过去
            List<String> two = new ArrayList<>();
            hanoi(2, 'A', 'C', 'B', two);
            assertEquals(List.of("A->B", "A->C", "B->C"), two);   // 小盘先让路，大盘到位，小盘再压上去
            List<String> three = new ArrayList<>();
            hanoi(3, 'A', 'C', 'B', three);
            assertEquals(List.of("A->C", "A->B", "C->B", "A->C", "B->A", "B->C", "A->C"), three);   // 与本课演示一致
            List<String> swapped = new ArrayList<>();
            hanoi(3, 'A', 'B', 'C', swapped);   // 目标柱换成 B：每一步都跟着变
            assertEquals(List.of("A->B", "A->C", "B->C", "A->B", "C->A", "C->B", "A->B"), swapped);
        });

        test("hanoi：n = 10 和 15 时恰好 2^n - 1 步，而且每一步都合法", () -> {
            List<String> ten = new ArrayList<>();
            hanoi(10, 'A', 'C', 'B', ten);
            assertEquals(1023, ten.size());        // 2^10 - 1
            assertHanoiLegal(10, 'A', 'C', 'B', ten);
            List<String> fifteen = new ArrayList<>();
            hanoi(15, 'L', 'R', 'M', fifteen);     // 柱子名换掉也一样：15 个盘从 L 移到 R
            assertEquals(32767, fifteen.size());   // 2^15 - 1
            assertHanoiLegal(15, 'L', 'R', 'M', fifteen);
        });

        test("maxSubArray：LeetCode 53 的示例与全负数组", () -> {
            assertEquals(6, maxSubArray(new int[]{-2, 1, -3, 4, -1, 2, 1, -5, 4})); // [4, -1, 2, 1]
            assertEquals(23, maxSubArray(new int[]{5, 4, -1, 7, 8}));             // 整个数组
            assertEquals(-1, maxSubArray(new int[]{-1}));                           // 全负时答案是最大的那个元素，不能返回 0
            assertEquals(-1, maxSubArray(new int[]{-2, -1}));
            assertEquals(-2, maxSubArray(new int[]{-3, -5, -2, -8}));
            assertEquals(-9, maxSubArray(new int[]{-20, -15, -9, -30, -12}));
        });

        test("maxSubArray：单元素、全正、含 0 与 int 极值", () -> {
            assertEquals(1, maxSubArray(new int[]{1}));
            assertEquals(0, maxSubArray(new int[]{0}));                             // 答案可以是 0：子数组必须非空，不能返回“空子数组的和”
            assertEquals(15, maxSubArray(new int[]{1, 2, 3, 4, 5}));
            assertEquals(0, maxSubArray(new int[]{Integer.MIN_VALUE, 0}));         // 最小值本身（-2147483648）不能被跳过后再返回 0：最大的是 [0]
            assertEquals(Integer.MAX_VALUE, maxSubArray(new int[]{Integer.MAX_VALUE}));
            assertEquals(Integer.MAX_VALUE, maxSubArray(new int[]{-2, Integer.MAX_VALUE, -2}));
            assertEquals(3, maxSubArray(new int[]{2, -1, 2}));                       // 跨过中间那个 -1 反而更大：2 + (-1) + 2
            assertEquals(1, maxSubArray(new int[]{1, -3, 1}));                       // 跨中点反而是 -1：答案是左半或右半里单独的 1
        });

        test("maxSubArray：与暴力解对拍（固定种子的随机数组）", () -> {
            Random random = new Random(7);
            for (int round = 0; round < 300; round++) {
                int len = 1 + random.nextInt(14);
                int[] nums = new int[len];
                for (int i = 0; i < len; i++) nums[i] = -9 + random.nextInt(19);   // -9 到 9
                int expected = bruteMaxSubArray(nums);
                assertEquals(expected, maxSubArray(nums)); // 期望值来自枚举全部子数组
            }
            int[] big = new int[100_000];
            Random random2 = new Random(42);
            for (int i = 0; i < big.length; i++) big[i] = -1000 + random2.nextInt(2001);
            assertEquals((int) prefixMinMaxSubArray(big), maxSubArray(big)); // 10 万元素：用“前缀和减去之前最小的前缀和”独立算一遍
        });

        test("fib：n = 0 到 10、n = 20，以及用 int 会溢出的 n = 47", () -> {
            long[] expected = {0, 1, 1, 2, 3, 5, 8, 13, 21, 34, 55};
            for (int n = 0; n <= 10; n++) assertEquals(expected[n], fib(n));
            assertEquals(6765L, fib(20));
            assertEquals(1836311903L, fib(46));   // 用 int 还装得下的最后一个
            assertEquals(2971215073L, fib(47));   // 超过 int 上限 2147483647：返回值必须是 long
            assertEquals(12586269025L, fib(50));
        });

        test("fib：n = 85、90、92（朴素递归跑不完）", () -> {
            assertEquals(259695496911122585L, fib(85));
            assertEquals(2880067194370816120L, fib(90));  // 与本课源码的输出一致
            assertEquals(7540113804746346429L, fib(92));  // long 装得下的最后一个斐波那契数
        });

        done();
    }

    /**
     * 独立检查一份汉诺塔的搬法是否合法：按 moves 一步步搬盘，每一步只能移动柱顶的盘，且不能压在更小的盘上；
     * 搬完之后 n 个盘必须全部叠在 to 上（从下到上是 n 到 1）。
     */
    static void assertHanoiLegal(int n, char from, char to, char via, List<String> moves) {
        Map<Character, Deque<Integer>> pegs = new HashMap<>();
        pegs.put(from, new ArrayDeque<>());
        pegs.put(to, new ArrayDeque<>());
        pegs.put(via, new ArrayDeque<>());
        for (int disk = n; disk >= 1; disk--) pegs.get(from).push(disk);   // push 压到顶部：最上面是最小的 1 号盘
        for (String move : moves) {
            assertTrue(move.length() == 4 && move.charAt(1) == '-' && move.charAt(2) == '>');   // 形如 A->C
            char src = move.charAt(0);
            char dst = move.charAt(3);
            assertTrue(pegs.containsKey(src) && pegs.containsKey(dst) && src != dst);           // 只能是这三根柱子
            Deque<Integer> source = pegs.get(src);
            Deque<Integer> target = pegs.get(dst);
            assertFalse(source.isEmpty());                       // 要搬的柱子上得有盘
            int disk = source.pop();
            assertTrue(target.isEmpty() || target.peek() > disk); // 目标柱顶部的盘必须比它大
            target.push(disk);
        }
        assertEquals(n, pegs.get(to).size());
        assertTrue(pegs.get(from).isEmpty() && pegs.get(via).isEmpty());
    }

    /** 暴力解：枚举全部子数组，O(n^2)（只在测试里用）。 */
    static int bruteMaxSubArray(int[] nums) {
        int best = Integer.MIN_VALUE;
        for (int i = 0; i < nums.length; i++) {
            int sum = 0;
            for (int j = i; j < nums.length; j++) {
                sum += nums[j];
                best = Math.max(best, sum);
            }
        }
        return best;
    }

    /** 另一种独立解：以 j 结尾的最大子数组和 = 前缀和 prefix[j] - 之前最小的前缀和，O(n)（只在测试里用）。 */
    static long prefixMinMaxSubArray(int[] nums) {
        long best = Long.MIN_VALUE;
        long prefix = 0;
        long minPrefix = 0;
        for (int x : nums) {
            prefix += x;
            best = Math.max(best, prefix - minPrefix);
            minPrefix = Math.min(minPrefix, prefix);
        }
        return best;
    }
}
