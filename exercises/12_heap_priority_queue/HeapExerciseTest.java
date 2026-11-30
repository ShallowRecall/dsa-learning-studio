import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertThrows;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.test;

import java.util.NoSuchElementException;
import java.util.PriorityQueue;
import java.util.Random;

/** 第 12 课判题测试：运行方式 ./jw test 12（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 函数名(...)，不用每次加 HeapExercise. 前缀（Java 不允许从无名包做 static import）。
public class HeapExerciseTest extends HeapExercise {

    public static void main(String[] args) {
        test("MinHeap：offer 之后 peek 是最小值，不断 poll 得到升序", () -> {
            MinHeap heap = new MinHeap();
            for (int v : new int[]{5, 1, 4, 2, 3}) heap.offer(v);
            assertEquals(5, heap.size());
            assertFalse(heap.isEmpty());
            assertEquals(1, heap.peek()); // peek 只看不取
            assertEquals(1, heap.peek());
            assertEquals(5, heap.size());
            for (int expected = 1; expected <= 5; expected++) assertEquals(expected, heap.poll());
            assertTrue(heap.isEmpty());
            assertEquals(0, heap.size());
        });

        test("MinHeap：空堆的 poll / peek 抛 NoSuchElementException", () -> {
            MinHeap heap = new MinHeap();
            assertThrows(NoSuchElementException.class, () -> heap.poll());
            assertThrows(NoSuchElementException.class, () -> heap.peek());
            heap.offer(9);
            heap.offer(7);
            assertEquals(7, heap.poll());
            assertEquals(9, heap.poll());
            assertThrows(NoSuchElementException.class, () -> heap.poll()); // 取空之后再取，同样要抛
        });

        test("MinHeap：降序插入 1000 个数会触发扩容，重复值都要保留", () -> {
            MinHeap heap = new MinHeap();
            for (int v = 1000; v >= 1; v--) heap.offer(v); // 每个新元素都要一路上浮到根
            assertEquals(1000, heap.size());
            for (int expected = 1; expected <= 1000; expected++) assertEquals(expected, heap.poll());
            for (int i = 0; i < 3; i++) heap.offer(5);
            assertEquals(3, heap.size());
            assertEquals(5, heap.poll());
            assertEquals(5, heap.poll());
            assertEquals(5, heap.poll());
            assertTrue(heap.isEmpty());
        });

        test("MinHeap：2000 个随机数与排序结果一致，且不能借助 PriorityQueue", () -> {
            int[] values = new Random(7).ints(2000, -50, 50).toArray(); // 范围很小，保证有大量重复值
            int[] sorted = values.clone();
            java.util.Arrays.sort(sorted);
            MinHeap heap = new MinHeap();
            for (int v : values) heap.offer(v);
            assertEquals(2000, heap.size());
            for (int v : sorted) assertEquals(v, heap.poll());
            for (java.lang.reflect.Field field : MinHeap.class.getDeclaredFields()) {
                assertFalse(PriorityQueue.class.isAssignableFrom(field.getType()));
            }
        });

        test("kthLargest：常规输入与重复值（重复的值各自计数）", () -> {
            assertEquals(5, kthLargest(new int[]{3, 2, 1, 5, 6, 4}, 2)); // 6 5 4 3 2 1 的第 2 个
            assertEquals(4, kthLargest(new int[]{3, 2, 3, 1, 2, 4, 5, 5, 6}, 4)); // 6 5 5 4 … 的第 4 个
            assertEquals(3, kthLargest(new int[]{3, 3, 3, 3}, 1));
            assertEquals(3, kthLargest(new int[]{3, 3, 3, 3}, 4));
            assertEquals(2, kthLargest(new int[]{1, 2, 2, 3}, 3)); // 3 2 2 1 的第 3 个
        });

        test("kthLargest：k = 1、k = n、单元素、负数与极值", () -> {
            assertEquals(7, kthLargest(new int[]{7}, 1));
            assertEquals(-1, kthLargest(new int[]{-1, -2, -3}, 1));
            assertEquals(-3, kthLargest(new int[]{-1, -2, -3}, 3));
            assertEquals(Integer.MIN_VALUE, kthLargest(new int[]{Integer.MIN_VALUE, 5, 0}, 3));
            assertEquals(Integer.MAX_VALUE, kthLargest(new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE, 0}, 1));
        });

        test("kthLargest：20 万个随机数（固定种子）与排序结果一致", () -> {
            int[] nums = new Random(42).ints(200_000, -1_000_000, 1_000_000).toArray();
            int[] sorted = nums.clone();
            java.util.Arrays.sort(sorted);
            for (int k : new int[]{1, 100, 50_000, 200_000}) {
                assertEquals(sorted[sorted.length - k], kthLargest(nums, k));
            }
        });

        test("topKFrequent：按频率从高到低", () -> {
            assertEquals(new int[]{1, 2}, topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2)); // 1 三次、2 两次、3 一次
            assertEquals(new int[]{1}, topKFrequent(new int[]{1}, 1));
            assertEquals(new int[]{9}, topKFrequent(new int[]{9, 9, 9, 9}, 1));
            assertEquals(new int[]{1, 2, 3}, topKFrequent(new int[]{3, 3, 3, 1, 1, 1, 2, 2, 2, 4}, 3)); // 前三名频率相同
        });

        test("topKFrequent：频率相同时按数值升序（含 0 与负数）", () -> {
            assertEquals(new int[]{-1, 4, 6}, topKFrequent(new int[]{6, 6, 4, 4, -1, -1, 3}, 3)); // -1、4、6 各两次
            assertEquals(new int[]{2, 7}, topKFrequent(new int[]{7, 7, 7, 2, 2, 2, 5, 5}, 2)); // 2、7 各三次，5 两次
            assertEquals(new int[]{-5, 0, 3}, topKFrequent(new int[]{3, 0, -5, 0, 3, -5, -5}, 3)); // -5 三次，0、3 各两次
        });

        test("connectSticks：每次连接最短的两根", () -> {
            assertEquals(30, connectSticks(new int[]{1, 8, 3, 5})); // 1+3=4，4+5=9，8+9=17
            assertEquals(14, connectSticks(new int[]{2, 4, 3})); // 2+3=5，5+4=9
            assertEquals(33, connectSticks(new int[]{1, 2, 3, 4, 5})); // 3，6，9，15
            assertEquals(44, connectSticks(new int[]{3, 9, 1, 7, 2})); // 1+2=3，3+3=6，6+7=13，9+13=22
        });

        test("connectSticks：不足两根返回 0；相同长度与大数据量", () -> {
            assertEquals(0, connectSticks(new int[]{}));
            assertEquals(0, connectSticks(new int[]{100}));
            assertEquals(40, connectSticks(new int[]{5, 5, 5, 5})); // 10，10，20
            int[] many = new int[10_000];
            java.util.Arrays.fill(many, 10_000);
            assertEquals(1_336_160_000, connectSticks(many)); // 结果在 int 范围内（约 13.4 亿）
        });

        test("connectSticks：随机输入与“每轮整体排序”的朴素实现结果一致", () -> {
            Random random = new Random(2024);
            for (int round = 0; round < 100; round++) {
                int[] sticks = random.ints(1 + random.nextInt(12), 1, 40).toArray();
                assertEquals(slowConnect(sticks), connectSticks(sticks));
            }
        });

        done();
    }

    /** 连接木棍的朴素参考实现：每一轮都整体排序，再取最小的两根（只用在小数据上）。 */
    static int slowConnect(int[] sticks) {
        java.util.List<Integer> list = new java.util.ArrayList<>();
        for (int s : sticks) list.add(s);
        long cost = 0;
        while (list.size() > 1) {
            java.util.Collections.sort(list);
            int merged = list.remove(0) + list.remove(0);
            cost += merged;
            list.add(merged);
        }
        return (int) cost;
    }
}
