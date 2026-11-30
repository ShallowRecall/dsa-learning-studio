// [练习 07] 递归与分治：快速幂、汉诺塔、最大子数组和、斐波那契
// 要求：
//   1. pow(base, exp)：返回 base 的 exp 次幂。exp >= 0；exp 为 0 时返回 1（包括 pow(0, 0) = 1）；
//      base 可以是 0 或负数。结果保证在 long 范围内。要求 O(log exp) 次乘法：
//      每次递归把指数减半（或者从 exp 的二进制最低位往上迭代），不能写成“循环乘 exp 次”。
//   2. hanoi(n, from, to, via, moves)：把 n 个盘从柱子 from 移到柱子 to，可以借助柱子 via。
//      一次移动 = 从某根柱子取走最上面的一个盘，放到另一根柱子的最上面；任何时候大盘不能压在小盘上面。
//      每移动一次，就往 moves 的末尾追加一个字符串："起点->终点"，例如 "A->C"（柱子名用传入的字符，中间是 ->）。
//      结果必须是步数最少的合法搬法（n 个盘恰好 2^n - 1 步），而且顺序固定：
//      hanoi(3, 'A', 'C', 'B', moves) 之后 moves 必须恰好是 [A->C, A->B, C->B, A->C, B->A, B->C, A->C]。
//      n <= 0 时不做任何移动（不要往 moves 里追加任何东西）。只在 moves 末尾追加，不要清空它。
//   3. maxSubArray(nums)：返回 nums 里“和最大的非空连续子数组”的和（LeetCode 53）。nums 非空，元素可以是负数、0。
//      保证 nums 的任意连续子数组的和都在 int 范围内。
//      必须用分治：把数组从中间切开，答案是“完全在左半”“完全在右半”“跨过中点”三者里的最大值，时间 O(n log n)。
//      不要用 Kadane（O(n) 的扫描法，第 17 课再讲），也不要枚举所有子数组（O(n^2)）。
//   4. fib(n)：返回斐波那契数列的第 n 项，fib(0) = 0，fib(1) = 1，fib(n) = fib(n - 1) + fib(n - 2)。0 <= n <= 90。
//      返回值是 long：fib(90) = 2880067194370816120，用 int 会溢出。
//      必须用记忆化或自下而上的递推（每个子问题只算一次）；朴素递归算 fib(90) 要调用约 9.3 × 10^18 次，根本跑不完，
//      判题会调用 fib(85) 和 fib(90)。
// 提示：
//   - 第 1 题：pow(base, exp) 等于 pow(base, exp / 2) 的平方；exp 是奇数时再乘一个 base。
//     递归结果先存进变量再用：写成 pow(base, exp / 2) * pow(base, exp / 2) 会把子问题算两遍，退化成 O(exp)。
//   - 第 2 题：先把上面 n - 1 个盘从 from 挪到 via（借助 to），把最大的盘从 from 移到 to，
//     再把那 n - 1 个盘从 via 挪到 to（借助 from）。
//   - 第 3 题：跨中点的情况 = 左半部分“以中点左边那个元素结尾”的最大连续和 + 右半部分“以中点开头的”最大连续和，
//     两段都要从中间往两边扫；注意和可以为负，累加时的最大值要初始化成 Integer.MIN_VALUE（或者取第一个元素）。
//   - 第 4 题：用 long[] memo 记忆化（memo[n] 不为 0 就直接返回），或者只用两个变量从 fib(0)、fib(1) 往上推。
//   - 判题测试在 RecursionExerciseTest.java（只读，不要修改）：./jw test 07
public class RecursionExercise {

    /** 要求 1：快速幂，O(log exp) 次乘法 */
    public static long pow(long base, int exp) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 2：把 n 个盘从 from 移到 to（借助 via），每次移动往 moves 末尾追加 "A->C" 这样的一行 */
    public static void hanoi(int n, char from, char to, char via, java.util.List<String> moves) {
        // TODO: 请补全实现
    }

    /** 要求 3：和最大的非空连续子数组的和（必须分治，O(n log n)） */
    public static int maxSubArray(int[] nums) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 4：斐波那契数列第 n 项（记忆化或递推，返回 long） */
    public static long fib(int n) {
        // TODO: 请补全实现
        return 0;
    }
}
