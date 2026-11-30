// [练习 09] 二分查找：左右边界、旋转数组与二分答案
// 要求：
//   1. lowerBound(a, target)：升序数组 a（可含重复元素）中第一个 >= target 的下标。
//      所有元素都 < target 时返回 a.length；空数组返回 0。要求 O(log n)（不能线性扫描）。
//   2. upperBound(a, target)：第一个 > target 的下标；所有元素都 <= target 时返回 a.length；空数组返回 0。
//      要求 O(log n)。约定：数组里等于 target 的元素，恰好占据下标区间 [lowerBound(a, target), upperBound(a, target))。
//   3. searchRotated(a, target)：a 是把一个“无重复值的升序数组”从某个位置切开、前后两段交换后得到的数组
//      （例如 [0, 1, 2, 4, 5, 6, 7] 旋转后得到 [4, 5, 6, 7, 0, 1, 2]）。返回 target 的下标，不存在返回 -1；
//      空数组返回 -1。要求 O(log n)。
//   4. minEatingSpeed(piles, h)：题目来自 LeetCode 875。piles[i] 是第 i 堆的香蕉数；先选定速度 k，
//      之后每小时最多吃 k 根，且每小时只从某一堆里吃（吃不完的留到下一小时）。要在 h 小时内吃完，返回最小的 k。
//      数据范围：1 <= piles.length <= 10^4，1 <= piles[i] <= 10^9，piles.length <= h <= 2 × 10^9（保证一定吃得完）。
//      h 的上限比原题的 10^9 更宽（仍然能用 int 存放），目的是让“总小时数超出 int”真的会发生：
//      判定函数里的总小时数最多可达 10^13，必须用 long 累加。
// 提示：
//   - 第 1、2 题用半开区间 [lo, hi)：hi 初始为 a.length，循环条件是 lo < hi；两题只差一个比较符。
//   - 第 3 题：用 a[lo] <= a[mid] 判断左半是否有序（否则右半一定有序），再看 target 落不落在“有序的那一半”的数值范围里。
//   - 第 4 题：先写判定函数“以速度 k 能否在 h 小时内吃完”（每堆需要 ceil(pile / k) 小时），
//     再在 [1, max(piles)] 上二分，找第一个来得及的 k——判定结果随 k 单调。累加小时数时用 long（h 本身用 int 就够）。
//   - 判题测试在 BinarySearchExerciseTest.java（只读，不要修改）：./jw test 09
public class BinarySearchExercise {

    /** 要求 1：第一个 >= target 的下标；全都不满足返回 a.length */
    public static int lowerBound(int[] a, int target) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 2：第一个 > target 的下标；全都不满足返回 a.length */
    public static int upperBound(int[] a, int target) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 3：在旋转过、无重复值的升序数组中查找，返回下标；不存在返回 -1 */
    public static int searchRotated(int[] a, int target) {
        // TODO: 请补全实现
        return -1;
    }

    /** 要求 4：在 h 小时内吃完所有香蕉的最小速度 */
    public static int minEatingSpeed(int[] piles, int h) {
        // TODO: 请补全实现
        return 0;
    }
}
