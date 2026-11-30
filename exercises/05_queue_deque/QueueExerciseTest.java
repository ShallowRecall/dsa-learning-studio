import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertNull;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.fail;
import static dsa.Test.test;

/** 第 05 课判题测试：运行方式 ./jw test 05（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 函数名(...)，不用每次加 QueueExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class QueueExerciseTest extends QueueExercise {

    public static void main(String[] args) {
        test("RingQueue：先进先出，peek 不出队，队满时 offer 返回 false 且状态不变", () -> {
            RingQueue q = new RingQueue(5);   // 最多放 capacity - 1 = 4 个
            assertTrue(q.isEmpty());
            assertNull(q.poll());
            assertNull(q.peek());
            assertTrue(q.offer(1));
            assertTrue(q.offer(2));
            assertEquals(1, q.peek());         // 只看不取
            assertEquals(2, q.size());
            assertTrue(q.offer(3));
            assertTrue(q.offer(4));
            assertTrue(q.isFull());            // 4 个已满
            assertEquals(4, q.size());
            assertFalse(q.offer(5));           // 队满
            assertEquals(4, q.size());         // 状态不变
            assertEquals(1, q.peek());
            assertEquals(1, q.poll());
            assertFalse(q.isFull());
            assertTrue(q.offer(5));
            assertEquals(2, q.poll());
            assertEquals(3, q.poll());
            assertEquals(4, q.poll());
            assertEquals(5, q.poll());
            assertTrue(q.isEmpty());
            assertEquals(0, q.size());
            assertNull(q.poll());
        });

        test("RingQueue：head 与 tail 多次回绕", () -> {
            RingQueue q = new RingQueue(3);    // 最多放 2 个
            assertTrue(q.offer(10));
            assertTrue(q.offer(20));
            assertTrue(q.isFull());
            assertEquals(10, q.poll());
            assertTrue(q.offer(30));           // 写到下标 2 后 tail 回绕到 0
            assertEquals(20, q.peek());
            assertEquals(2, q.size());
            assertFalse(q.offer(40));          // 又满了
            assertEquals(20, q.poll());
            assertTrue(q.offer(40));
            assertEquals(30, q.poll());        // head 回绕到 0
            assertEquals(40, q.poll());
            assertTrue(q.isEmpty());
            assertTrue(q.offer(50));
            assertEquals(50, q.peek());
        });

        test("RingQueue：容量为 1 和 2 的边界", () -> {
            RingQueue one = new RingQueue(1);  // 唯一的槽位被牺牲：既空又满
            assertTrue(one.isEmpty());
            assertTrue(one.isFull());
            assertFalse(one.offer(7));
            assertNull(one.poll());
            assertEquals(0, one.size());
            RingQueue two = new RingQueue(2);  // 最多放 1 个
            assertTrue(two.offer(7));
            assertTrue(two.isFull());
            assertFalse(two.offer(8));
            assertEquals(1, two.size());
            assertEquals(7, two.poll());
            assertTrue(two.isEmpty());
        });

        test("RingQueue：交替入队出队一万次，下标反复回绕", () -> {
            RingQueue q = new RingQueue(4);
            for (int i = 0; i < 10_000; i++) {
                assertTrue(q.offer(i));
                assertEquals(1, q.size());
                assertEquals(i, q.poll());
                assertTrue(q.isEmpty());
                assertEquals(0, q.size());
            }
        });

        test("RingQueue：只声明 data、head、tail 三个字段（不许偷偷新增 size 计数）", () -> {
            java.util.List<String> names = new java.util.ArrayList<>();
            for (java.lang.reflect.Field f : RingQueue.class.getDeclaredFields()) {
                names.add(f.getName());
            }
            java.util.Collections.sort(names);
            assertEquals(java.util.List.of("data", "head", "tail"), names);
        });

        test("maxSlidingWindow：常规与边界（k = 1、k = n、单调、负数）", () -> {
            assertEquals(new int[]{3, 3, 5, 5, 6, 7}, maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3));
            assertEquals(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 1)); // k = 1：就是原数组
            assertEquals(new int[]{7}, maxSlidingWindow(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 8));                         // k = n：只有 1 个窗口
            assertEquals(new int[]{2, 3, 4, 5}, maxSlidingWindow(new int[]{1, 2, 3, 4, 5}, 2));                           // 全递增
            assertEquals(new int[]{9, 8, 7}, maxSlidingWindow(new int[]{9, 8, 7, 6}, 2));                                 // 全递减
            assertEquals(new int[]{-1, -1}, maxSlidingWindow(new int[]{-1, -1, -2}, 2));                                   // 负数与重复值
            assertEquals(new int[]{4}, maxSlidingWindow(new int[]{4}, 1));                                                 // 单元素
        });

        test("maxSlidingWindow：较大规模，与“每个窗口扫一遍”的暴力解逐个核对", () -> {
            int[] nums = new int[20_000];
            for (int i = 0; i < nums.length; i++) {
                nums[i] = (i * 7919) % 10_003;   // 0 到 10002 之间的确定性伪随机序列
            }
            int k = 500;
            int[] actual = maxSlidingWindow(nums, k);
            assertEquals(nums.length - k + 1, actual.length);
            for (int start = 0; start + k <= nums.length; start++) {
                int expected = nums[start];
                for (int j = start; j < start + k; j++) {
                    expected = Math.max(expected, nums[j]);
                }
                if (actual[start] != expected) {
                    fail("窗口起点 " + start + "：期望 " + expected + "，实际 " + actual[start]);
                }
            }
        });

        test("countStudents：人人吃得上 / 有人吃不上（LeetCode 1700 示例）", () -> {
            assertEquals(0, countStudents(new int[]{1, 1, 0, 0}, new int[]{0, 1, 1, 0}));
            assertEquals(3, countStudents(new int[]{1, 1, 1, 0, 0, 1}, new int[]{1, 0, 0, 0, 1, 1})); // 最后剩 3 个都喜欢方形的学生
        });

        test("countStudents：口味完全对不上 / 单个学生", () -> {
            assertEquals(2, countStudents(new int[]{0, 0}, new int[]{1, 1}));                        // 都喜欢圆形，却只有方形
            assertEquals(0, countStudents(new int[]{1}, new int[]{1}));
            assertEquals(1, countStudents(new int[]{0}, new int[]{1}));
            assertEquals(0, countStudents(new int[]{0, 1, 1, 0, 1, 0}, new int[]{0, 0, 1, 1, 1, 0})); // 全都吃上
        });

        test("StackQueue：先进先出，peek 不出队，队空返回 null", () -> {
            StackQueue q = new StackQueue();
            assertNull(q.pop());
            assertNull(q.peek());
            q.push(1);
            q.push(2);
            q.push(3);
            assertEquals(1, q.peek());
            assertEquals(1, q.pop());
            q.push(4);
            assertEquals(2, q.pop());
            assertEquals(3, q.pop());
            assertEquals(4, q.pop());
            assertNull(q.pop());
        });

        test("StackQueue：交替入队出队，队列时而清空时而留有残留", () -> {
            StackQueue q = new StackQueue();
            int next = 0;   // 按先进先出，下一次 pop 必须返回的值
            for (int i = 0; i < 5_000; i++) {
                q.push(2 * i);
                q.push(2 * i + 1);
                assertEquals(next++, q.pop());
                if (i % 2 == 0) {
                    assertEquals(next++, q.pop());   // 偶数轮多弹一个
                }
            }
            while (next < 10_000) {
                assertEquals(next++, q.pop());       // 把剩下的按顺序弹完
            }
            assertNull(q.pop());
        });

        done();
    }
}
