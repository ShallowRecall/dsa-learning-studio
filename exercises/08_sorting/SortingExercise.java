// [练习 08] 手写排序：归并、快排、计数与自定义比较器
// 要求：
//   1. mergeSort(int[] a)：原地归并排序（修改 a 本身），升序；时间 O(n log n)，必须稳定（相等元素保持原顺序）。
//   2. quickSort(int[] a)：原地快速排序（修改 a 本身），升序；额外空间 O(log n)。
//      对 50 000 个“已经有序”的数，也必须在 1 秒内排完，并且不能抛 StackOverflowError
//     （提示：固定取末尾当基准会在有序输入上退化，每次只能切下 1 个元素、递归 5 万层；改用随机基准或三数取中）。
//   3. countingSort(int[] a, int max)：计数排序，元素都是 0 ~ max 之间的整数（max >= 0）；
//      返回一个新数组（不修改 a），升序；要求 O(n + max)，一次元素比较都不做。
//   4. largestNumber(int[] nums)：把数组里的非负整数重新排列，拼成可能的最大的数，以字符串返回。
//      例如 [3, 30, 34, 5, 9] → "9534330"；数组全是 0 时返回 "0"（而不是 "00"）；nums 非空。
//      （提示：这不是按数值大小排，而是按“谁放在前面拼出来更大”排：比较 (x + y) 与 (y + x) 两个字符串。）
// 提示：
//   - 归并需要一个与原数组等长的临时数组；合并时相等要取左边的（<=）才稳定。
//   - 判题测试在 SortingExerciseTest.java（只读，不要修改）：./jw test 08
public class SortingExercise {

    /** 要求 1：原地归并排序（稳定） */
    public static void mergeSort(int[] a) {
        // TODO: 请补全实现
    }

    /** 要求 2：原地快速排序；对 50 000 个有序数也不能栈溢出 */
    public static void quickSort(int[] a) {
        // TODO: 请补全实现
    }

    /** 要求 3：计数排序，返回新数组 */
    public static int[] countingSort(int[] a, int max) {
        // TODO: 请补全实现
        return a.clone();
    }

    /** 要求 4：拼出最大的数 */
    public static String largestNumber(int[] nums) {
        // TODO: 请补全实现
        return "";
    }
}
