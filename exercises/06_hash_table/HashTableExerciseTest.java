import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertNotNull;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.fail;
import static dsa.Test.test;

/** 第 06 课判题测试：运行方式 ./jw test 06（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 函数名(...)，不用每次加 HashTableExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class HashTableExerciseTest extends HashTableExercise {

    public static void main(String[] args) {
        test("IntHashSet：add 的返回值与去重，contains / remove / size（同一条链上的多个元素）", () -> {
            IntHashSet set = new IntHashSet();
            assertEquals(0, set.size());
            assertFalse(set.contains(5));
            assertFalse(set.remove(5));
            assertTrue(set.add(5));
            assertFalse(set.add(5));           // 已存在：不加入
            assertTrue(set.contains(5));
            assertEquals(1, set.size());
            // 0、16、32、48 的哈希下标相同，会串在同一条链表上
            for (int v : new int[]{0, 16, 32, 48}) {
                assertTrue(set.add(v));
            }
            assertEquals(5, set.size());
            for (int v : new int[]{0, 16, 32, 48}) {
                assertTrue(set.contains(v));
            }
            assertTrue(set.remove(16));        // 删链表中间的节点
            assertTrue(set.remove(0));
            assertFalse(set.contains(0));
            assertFalse(set.remove(16));       // 已经删掉了
            assertTrue(set.remove(32));
            assertTrue(set.remove(48));
            assertTrue(set.contains(5));       // 别的桶不受影响
            assertEquals(1, set.size());
            assertTrue(set.remove(5));
            assertEquals(0, set.size());
        });

        test("IntHashSet：元素个数超过 capacity × 0.75 时容量翻倍，删除不缩容", () -> {
            IntHashSet set = new IntHashSet();
            assertEquals(16, set.capacity());
            for (int v = 0; v < 12; v++) {
                set.add(v);
            }
            assertEquals(16, set.capacity());   // 12 = 16 × 0.75，还没有超过
            set.add(12);
            assertEquals(32, set.capacity());   // 13 > 12：翻倍
            for (int v = 13; v < 24; v++) {
                set.add(v);
            }
            assertEquals(32, set.capacity());   // 24 = 32 × 0.75
            set.add(24);
            assertEquals(64, set.capacity());   // 25 > 24：翻倍
            for (int v = 25; v < 48; v++) {
                set.add(v);
            }
            assertEquals(64, set.capacity());   // 48 = 64 × 0.75
            set.add(48);
            assertEquals(128, set.capacity());  // 49 > 48：翻倍
            for (int v = 0; v <= 48; v++) {     // rehash 之后每一个都还要找得到
                assertTrue(set.contains(v));
            }
            assertEquals(49, set.size());
            assertTrue(set.remove(30));
            assertEquals(128, set.capacity());  // 删除不缩容
            assertEquals(48, set.size());
        });

        test("IntHashSet：负数与极值也能落进合法的桶；批量增删后其余元素不受影响", () -> {
            IntHashSet set = new IntHashSet();
            int[] extremes = {0, -1, 1, Integer.MIN_VALUE, Integer.MAX_VALUE, 65536, -65536};
            for (int v : extremes) {
                assertTrue(set.add(v));
            }
            for (int v : extremes) {
                assertTrue(set.contains(v));
            }
            assertFalse(set.contains(7));
            for (int i = 1; i <= 2_000; i++) {
                assertTrue(set.add(i * 31));
            }
            for (int i = 1; i <= 2_000; i += 2) {
                assertTrue(set.remove(i * 31));   // 删掉一半
            }
            for (int i = 1; i <= 2_000; i++) {
                assertEquals(i % 2 == 0, set.contains(i * 31));
            }
            for (int v : extremes) {
                assertTrue(set.contains(v));      // 删别的元素不影响它们
            }
            assertEquals(7 + 1_000, set.size());
        });

        test("IntHashSet：没有借用 java.util 的现成哈希结构", () -> {
            for (java.lang.reflect.Field f : IntHashSet.class.getDeclaredFields()) {
                String type = f.getType().getName();
                if (type.startsWith("java.util.") || type.startsWith("[Ljava.util.")) {
                    fail("IntHashSet 的字段 " + f.getName() + " 用到了 java.util 的现成结构：" + type);
                }
            }
        });

        test("twoSum：常规用例，返回升序的两个下标", () -> {
            assertEquals(new int[]{0, 1}, twoSum(new int[]{2, 7, 11, 15}, 9));
            assertEquals(new int[]{1, 2}, twoSum(new int[]{3, 2, 4}, 6));
            assertEquals(new int[]{0, 2}, twoSum(new int[]{-3, 4, 3, 90}, 0));         // -3 + 3
            assertEquals(new int[]{2, 3}, twoSum(new int[]{5, 75, 25, 100}, 125));    // 25 + 100
            assertEquals(new int[]{2, 4}, twoSum(new int[]{-1, -2, -3, -4, -5}, -8)); // 全是负数：-3 + (-5)
        });

        test("twoSum：值相等的元素可以配对，但同一位置不能用两次", () -> {
            assertEquals(new int[]{0, 1}, twoSum(new int[]{3, 3}, 6));       // 两个 3 互为一对
            assertEquals(new int[]{1, 2}, twoSum(new int[]{3, 2, 4}, 6));    // 3 不能和自己配对：先查后存
            assertEquals(new int[]{0, 1}, twoSum(new int[]{5, 5}, 10));
            assertEquals(new int[]{0, 1}, twoSum(new int[]{0, 0}, 0));
        });

        test("groupAnagrams：按字母异位词分组，组间与组内都保持出现顺序", () -> {
            assertEquals(
                    java.util.List.of(java.util.List.of("eat", "tea", "ate"), java.util.List.of("tan", "nat"), java.util.List.of("bat")),
                    groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"}));
            assertEquals(
                    java.util.List.of(java.util.List.of("bat"), java.util.List.of("nat", "tan"), java.util.List.of("ate", "eat", "tea")),
                    groupAnagrams(new String[]{"bat", "nat", "ate", "eat", "tan", "tea"}));   // 组间顺序跟着“每组的第一个词”走
            assertEquals(
                    java.util.List.of(java.util.List.of("abc"), java.util.List.of("abd")),
                    groupAnagrams(new String[]{"abc", "abd"}));                               // 长度相同但不是异位词
        });

        test("groupAnagrams：空数组、单个词、空字符串、大小写", () -> {
            assertNotNull(groupAnagrams(new String[0]));
            assertEquals(java.util.List.of(), groupAnagrams(new String[0]));                               // 空数组：空列表
            assertEquals(java.util.List.of(java.util.List.of("abc")), groupAnagrams(new String[]{"abc"}));
            assertEquals(java.util.List.of(java.util.List.of("", ""), java.util.List.of("b")),
                    groupAnagrams(new String[]{"", "b", ""}));                                             // 空字符串互为异位词
            assertEquals(java.util.List.of(java.util.List.of("Ab", "bA"), java.util.List.of("aB")),
                    groupAnagrams(new String[]{"Ab", "bA", "aB"}));                                        // 大写和小写算不同的字母
        });

        test("longestConsecutive：常规与边界", () -> {
            assertEquals(4, longestConsecutive(new int[]{100, 4, 200, 1, 3, 2}));
            assertEquals(0, longestConsecutive(new int[0]));
            assertEquals(1, longestConsecutive(new int[]{7}));
            assertEquals(3, longestConsecutive(new int[]{1, 2, 0, 1}));      // 重复的数只算一个
            assertEquals(3, longestConsecutive(new int[]{0, -1, 1}));       // 跨过 0
            assertEquals(1, longestConsecutive(new int[]{10, 5, 12, 3, 55}));
            assertEquals(3, longestConsecutive(new int[]{9, 1, 5, 2, 6, 3, 7}));   // 多段，最长的一段是 3 个
        });

        test("longestConsecutive：整数极值处不能让加减溢出；较大规模", () -> {
            assertEquals(2, longestConsecutive(new int[]{Integer.MAX_VALUE - 1, Integer.MAX_VALUE, Integer.MIN_VALUE}));
            assertEquals(3, longestConsecutive(new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE + 1, Integer.MIN_VALUE + 2, Integer.MAX_VALUE, 7}));
            int[] big = new int[100_000];   // 两段各 50000 个连续的数，打乱后拼在一起
            for (int i = 0; i < big.length; i++) {
                big[i] = i < 50_000 ? i : i + 1_000_000;
            }
            java.util.Random rnd = new java.util.Random(42);
            for (int i = big.length - 1; i > 0; i--) {
                int j = rnd.nextInt(i + 1);
                int tmp = big[i];
                big[i] = big[j];
                big[j] = tmp;
            }
            assertEquals(50_000, longestConsecutive(big));
        });

        done();
    }
}
