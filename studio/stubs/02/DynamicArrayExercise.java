// [练习 02] 数组与动态数组：IntList、合并有序数组、旋转数组
// 要求：
//   1. IntList：基于 int[] 的动态数组（直接存 int，不装箱）。字段与构造器已给出，不要改；方法请补全。
//      IntList()：构造一个空表，初始容量为 8（底层数组长度为 8）。
//      void add(int v)：追加到尾部；容量不足时把底层数组扩容为原来的 2 倍。
//      void insert(int index, int v)：在下标 index 处插入 v，原来的 index 及其右边的元素依次右移一格。
//        合法的 index 是 0 ~ size（等于 size 时相当于 add），越界抛 IndexOutOfBoundsException；容量不足时同样翻倍扩容。
//      void removeAt(int index)：删除下标 index 处的元素，右边的元素依次左移一格。合法的 index 是 0 ~ size-1，
//        越界抛 IndexOutOfBoundsException。删除后不需要缩小容量。
//      int get(int index)：返回下标 index 处的元素。合法的 index 是 0 ~ size-1，越界抛 IndexOutOfBoundsException。
//      int size()：返回元素个数（不是容量）。
//      int capacity()：返回当前底层数组的长度。
//   2. int[] mergeSorted(int[] a, int[] b)：把两个升序数组（允许为空、允许有重复值）合并成一个新的升序数组并返回。
//      结果按升序排列；相等的值谁在前无所谓（判题只比较值序列）。不要修改 a 和 b。
//      时间复杂度要求 O(a.length + b.length)：两个下标各走一遍，不要先拼接再排序。
//   3. void rotate(int[] a, int k)：把数组向右循环移动 k 位，原地修改 a（所以返回 void）。
//      例如 {1, 2, 3, 4, 5} 移动 2 位得到 {4, 5, 1, 2, 3}。k 可以大于数组长度，要先对长度取模；k <= 0 时不做任何事。
//      要求用“三次反转”实现：反转整个数组，再分别反转前 k 个和其余部分；额外空间 O(1)。
// 提示：
//   - 第 1 题：插入要“从右往左”搬，删除要“从左往右”搬，方向反了会覆盖数据；搬移可以手写循环，也可以用 System.arraycopy。
//   - 第 2 题：只要还有一个数组没走完就比较两个队头，取较小的；最后把没走完的那个数组整段接上。
//   - 第 3 题：数组为空时直接返回，否则取模会除零。
//   - 判题测试在 DynamicArrayExerciseTest.java（只读，不要修改）：./jw test 02
public class DynamicArrayExercise {

    /** 要求 1：基于 int[] 的动态数组 */
    public static class IntList {
        private int[] data = new int[8];   // 底层数组：它的长度就是 capacity
        private int size;                  // 实际的元素个数，合法下标是 0 ~ size-1

        public IntList() {
        }

        /** 尾部追加；容量不足时把底层数组扩容为原来的 2 倍 */
        public void add(int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 02-1: add");
        }

        /** 在下标 index 处插入 v（index 可等于 size）；越界抛 IndexOutOfBoundsException */
        public void insert(int index, int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 02-1: insert");
        }

        /** 删除下标 index 处的元素；越界抛 IndexOutOfBoundsException */
        public void removeAt(int index) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 02-1: removeAt");
        }

        /** 返回下标 index 处的元素；越界抛 IndexOutOfBoundsException */
        public int get(int index) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 02-1: get");
        }

        /** 元素个数 */
        public int size() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 02-1: size");
        }

        /** 当前底层数组的长度 */
        public int capacity() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 02-1: capacity");
        }
    }

    /** 要求 2：合并两个升序数组，返回新的升序数组，O(a.length + b.length) */
    public static int[] mergeSorted(int[] a, int[] b) {
        // TODO: 请补全实现
        return new int[0];
    }

    /** 要求 3：把数组向右循环移动 k 位（原地修改，三次反转） */
    public static void rotate(int[] a, int k) {
        // TODO: 请补全实现
    }
}
