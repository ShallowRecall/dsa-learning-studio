import static dsa.Test.assertEquals;
import static dsa.Test.assertThrows;
import static dsa.Test.done;
import static dsa.Test.range;
import static dsa.Test.test;

import java.util.stream.IntStream;

/** 第 02 课判题测试：运行方式 ./jw test 02（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 mergeSorted(...)，不用每次加 DynamicArrayExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class DynamicArrayExerciseTest extends DynamicArrayExercise {

    /** 把 IntList 的内容读成 int[]，方便整体比较（只用模板公开的 get / size）。 */
    static int[] values(IntList list) {
        return IntStream.range(0, list.size()).map(list::get).toArray();
    }

    public static void main(String[] args) {
        test("IntList：新表为空、容量 8，add 追加且未装满时不扩容", () -> {
            IntList list = new IntList();
            assertEquals(0, list.size());
            assertEquals(8, list.capacity());
            assertThrows(IndexOutOfBoundsException.class, () -> list.get(0)); // 空表没有任何合法下标
            list.add(10);
            list.add(20);
            list.add(30);
            assertEquals(3, list.size());
            assertEquals(8, list.capacity());
            assertEquals(20, list.get(1));
            assertEquals(new int[]{10, 20, 30}, values(list));
        });

        test("IntList：装满后容量翻倍，原有元素不变", () -> {
            IntList list = new IntList();
            for (int i = 1; i <= 8; i++) {
                list.add(i);
            }
            assertEquals(8, list.capacity()); // 刚好装满，还没扩容
            list.add(9);
            assertEquals(16, list.capacity()); // 第 9 个元素触发扩容：8 → 16
            for (int i = 10; i <= 16; i++) {
                list.add(i);
            }
            assertEquals(16, list.capacity());
            list.add(17);
            assertEquals(32, list.capacity()); // 第 17 个元素再次扩容：16 → 32
            assertEquals(17, list.size());
            assertEquals(range(1, 17), values(list));
        });

        test("IntList：insert 头插、中间插、尾插，装满时也会扩容", () -> {
            IntList list = new IntList();
            list.add(1);
            list.add(2);
            list.add(3); // [1, 2, 3]
            list.insert(0, 9); // 头插
            assertEquals(new int[]{9, 1, 2, 3}, values(list));
            list.insert(2, 7); // 中间插
            assertEquals(new int[]{9, 1, 7, 2, 3}, values(list));
            list.insert(list.size(), 4); // index == size：相当于尾插
            assertEquals(new int[]{9, 1, 7, 2, 3, 4}, values(list));
            assertEquals(6, list.size());
            assertEquals(8, list.capacity());
            list.add(5);
            list.add(6); // 装满 8 个
            list.insert(0, 99);
            assertEquals(16, list.capacity()); // 装满时插入同样要翻倍
            assertEquals(new int[]{99, 9, 1, 7, 2, 3, 4, 5, 6}, values(list));
        });

        test("IntList：removeAt 删头、删中间、删尾，删到空还能继续用", () -> {
            IntList list = new IntList();
            for (int v : new int[]{9, 1, 7, 2, 3, 4}) {
                list.add(v);
            }
            list.removeAt(0); // 删头
            assertEquals(new int[]{1, 7, 2, 3, 4}, values(list));
            list.removeAt(2); // 删中间
            assertEquals(new int[]{1, 7, 3, 4}, values(list));
            list.removeAt(list.size() - 1); // 删尾
            assertEquals(new int[]{1, 7, 3}, values(list));
            assertEquals(3, list.size());
            assertEquals(8, list.capacity()); // 删除不缩容
            list.removeAt(0);
            list.removeAt(0);
            list.removeAt(0);
            assertEquals(0, list.size());
            list.add(42);
            assertEquals(new int[]{42}, values(list));
        });

        test("IntList：越界下标抛 IndexOutOfBoundsException，且不留下副作用", () -> {
            IntList list = new IntList();
            list.add(1); // size = 1
            assertThrows(IndexOutOfBoundsException.class, () -> list.get(1)); // get 只允许 0 ~ size-1
            assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> list.insert(2, 0)); // insert 只允许 0 ~ size
            assertThrows(IndexOutOfBoundsException.class, () -> list.insert(-1, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> list.removeAt(1)); // removeAt 只允许 0 ~ size-1
            assertThrows(IndexOutOfBoundsException.class, () -> list.removeAt(-1));
            assertEquals(new int[]{1}, values(list));
            assertEquals(1, list.size());
        });

        test("mergeSorted：常规合并且不修改输入", () -> {
            int[] a = {1, 3, 5};
            int[] b = {2, 4, 6};
            assertEquals(new int[]{1, 2, 3, 4, 5, 6}, mergeSorted(a, b)); // 每次取两个队头里较小的
            assertEquals(new int[]{1, 3, 5}, a);
            assertEquals(new int[]{2, 4, 6}, b);
            assertEquals(new int[]{1, 1, 1, 2, 2, 3}, mergeSorted(new int[]{1, 1, 2}, new int[]{1, 2, 3})); // 重复值全部保留
            assertEquals(new int[]{1, 2, 3, 4, 5, 6}, mergeSorted(new int[]{1, 2, 3}, new int[]{4, 5, 6})); // a 整体更小
            assertEquals(new int[]{1, 2, 3, 4, 5, 6}, mergeSorted(new int[]{4, 5, 6}, new int[]{1, 2, 3})); // a 整体更大
        });

        test("mergeSorted：空数组、单元素、负数", () -> {
            assertEquals(new int[]{}, mergeSorted(new int[]{}, new int[]{})); // 都为空
            assertEquals(new int[]{1, 2}, mergeSorted(new int[]{}, new int[]{1, 2})); // a 为空
            assertEquals(new int[]{3}, mergeSorted(new int[]{3}, new int[]{})); // b 为空
            assertEquals(new int[]{-6, -5, -1, 0, 9}, mergeSorted(new int[]{-5, 0, 9}, new int[]{-6, -1})); // 负数与 0
            assertEquals(new int[]{2, 2}, mergeSorted(new int[]{2}, new int[]{2})); // 各一个元素
        });

        test("rotate：向右移动 k 位（k 小于长度）", () -> {
            int[] a = {1, 2, 3, 4, 5};
            rotate(a, 2);
            assertEquals(new int[]{4, 5, 1, 2, 3}, a); // 末尾 2 个挪到开头
            rotate(a, 1);
            assertEquals(new int[]{3, 4, 5, 1, 2}, a); // 在上一步的基础上继续右移 1 位
            int[] b = {1, 2, 3, 4, 5, 6};
            rotate(b, 4);
            assertEquals(new int[]{3, 4, 5, 6, 1, 2}, b);
        });

        test("rotate：k 对长度取模，k <= 0 不动，空数组与单元素", () -> {
            int[] a = {1, 2, 3, 4, 5};
            rotate(a, 5);
            assertEquals(new int[]{1, 2, 3, 4, 5}, a); // k == 长度：等于没动
            rotate(a, 7);
            assertEquals(new int[]{4, 5, 1, 2, 3}, a); // 7 % 5 = 2
            rotate(a, 0);
            rotate(a, -3);
            assertEquals(new int[]{4, 5, 1, 2, 3}, a); // k <= 0 不做任何事
            int[] empty = {};
            rotate(empty, 3); // 空数组不能抛异常（取模前要先判空）
            assertEquals(new int[]{}, empty);
            int[] one = {7};
            rotate(one, 4);
            assertEquals(new int[]{7}, one);
        });

        done();
    }
}
