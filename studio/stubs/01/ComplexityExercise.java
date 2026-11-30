// [练习 01] 数步数：对数、均摊与增长阶判断
// 要求：
//   1. halvings(n)：把 n 连续除以 2（整数除法，向下取整），直到 n <= 1 为止，返回一共除了多少次。
//      n <= 1 时返回 0。例如 halvings(1024) = 10，halvings(9) = 3（9 → 4 → 2 → 1）。
//   2. copiesWhenGrowing(n, growthFactor)：模拟动态数组连续追加 n 个元素。
//      容量从 1 开始；每次“已装满还要追加”时，必须把现有元素全部搬到新数组
//     （搬移次数 = 当前元素个数），然后容量变为原来的 growthFactor 倍。
//      返回整个过程中元素被搬移的总次数。n <= 0 时返回 0；growthFactor 保证 >= 2。
//   3. growthOrder(stepsAtN, stepsAt1024N)：某算法在输入规模为 n 时走了 stepsAtN 步，
//      在输入规模为 1024n 时走了 stepsAt1024N 步。按下面的对照判断增长阶并返回字符串：
//        步数约为原来的 1 倍          → "O(1)"
//        步数约为原来的 2 倍          → "O(log n)"    （因为 log₂(1024n) = log₂n + 10，翻了一倍）
//        步数约为原来的 1024 倍       → "O(n)"
//        步数约为原来的 1024 × 1024 倍 → "O(n^2)"
//        都不像                        → "unknown"
//      “约为”的判定：比值 ratio = stepsAt1024N / stepsAtN，|ratio - 目标倍数| <= 目标倍数 * 0.05。
//      只要 stepsAtN <= 0 或 stepsAt1024N < 0（没法求比值），一律返回 "unknown"。
// 提示：
//   - 第 2 题用 size、capacity、copies 三个变量从头模拟一遍即可，不要去推公式。
//   - 第 3 题用 double 求比值，按 1、2、1024、1048576 的顺序逐个比对。
//   - 判题测试在 ComplexityExerciseTest.java（只读，不要修改）：./jw test 01
public class ComplexityExercise {

    /** 要求 1：n 连续减半到 <= 1，需要除多少次 */
    public static int halvings(int n) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 2：容量每次变为 growthFactor 倍的动态数组，追加 n 次一共搬移了多少个元素 */
    public static long copiesWhenGrowing(int n, int growthFactor) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 3：根据两次测量（输入规模差 1024 倍）判断增长阶 */
    public static String growthOrder(long stepsAtN, long stepsAt1024N) {
        // TODO: 请补全实现
        return "";
    }
}
