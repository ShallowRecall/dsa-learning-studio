import static dsa.Test.assertEquals;
import static dsa.Test.done;
import static dsa.Test.test;

import java.util.List;

/** 第 18 课判题测试：运行方式 ./jw test 18（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 函数名(...)，不用每次加 HotSystemExercise. 前缀（Java 不允许从无名包做 static import）。
public class HotSystemExerciseTest extends HotSystemExercise {

    public static void main(String[] args) {
        test("LRUCache：基本的 put 与 get，不存在的键返回 -1", () -> {
            LRUCache cache = new LRUCache(2);
            cache.put(1, 10);
            cache.put(2, 20);
            assertEquals(10, cache.get(1));
            assertEquals(20, cache.get(2));
            assertEquals(-1, cache.get(99));
        });

        test("LRUCache：超出容量时淘汰最久未使用的键", () -> {
            LRUCache cache = new LRUCache(2);
            cache.put(1, 10);
            cache.put(2, 20);
            cache.put(3, 30); // 淘汰 1
            assertEquals(-1, cache.get(1));
            assertEquals(20, cache.get(2));
            assertEquals(30, cache.get(3));
        });

        test("LRUCache：get 会让键变成最近使用，从而改变被淘汰的对象", () -> {
            LRUCache cache = new LRUCache(2);
            cache.put(1, 10);
            cache.put(2, 20);
            assertEquals(10, cache.get(1)); // 1 变成最近使用
            cache.put(3, 30); // 淘汰的是 2
            assertEquals(10, cache.get(1));
            assertEquals(-1, cache.get(2));
        });

        test("LRUCache：put 已存在的键只更新，不增加大小", () -> {
            LRUCache cache = new LRUCache(2);
            cache.put(1, 10);
            cache.put(1, 100);
            cache.put(2, 20);
            cache.put(3, 30); // 淘汰 1（它比 2 久）
            assertEquals(-1, cache.get(1));
            assertEquals(20, cache.get(2));
            assertEquals(30, cache.get(3));
        });

        test("LRUCache：put 已存在的键也算一次访问", () -> {
            LRUCache cache = new LRUCache(2);
            cache.put(1, 10);
            cache.put(2, 20);
            cache.put(1, 100); // 1 变成最近使用
            cache.put(3, 30); // 淘汰 2
            assertEquals(100, cache.get(1));
            assertEquals(-1, cache.get(2));
        });

        test("LRUCache：容量为 1；连续淘汰多个", () -> {
            LRUCache one = new LRUCache(1);
            one.put(1, 10);
            one.put(2, 20);
            assertEquals(-1, one.get(1));
            assertEquals(20, one.get(2));

            LRUCache cache = new LRUCache(3);
            for (int key = 1; key <= 10; key++) {
                cache.put(key, key * 10);
            }
            assertEquals(-1, cache.get(7)); // 1 ~ 7 都被淘汰了
            assertEquals(80, cache.get(8));
            assertEquals(100, cache.get(10));
        });

        test("LRUCache：按 LeetCode 146 的示例走一遍", () -> {
            LRUCache cache = new LRUCache(2);
            cache.put(1, 1); // 缓存 {1=1}
            cache.put(2, 2); // 缓存 {1=1, 2=2}
            assertEquals(1, cache.get(1)); // 返回 1
            cache.put(3, 3); // 淘汰 2，缓存 {1=1, 3=3}
            assertEquals(-1, cache.get(2)); // 返回 -1
            cache.put(4, 4); // 淘汰 1，缓存 {4=4, 3=3}
            assertEquals(-1, cache.get(1)); // 返回 -1
            assertEquals(3, cache.get(3)); // 返回 3
            assertEquals(4, cache.get(4)); // 返回 4
        });

        test("topK：LeetCode 692 的两个示例（同频按字典序）", () -> {
            assertEquals(List.of("i", "love"), topK(new String[]{"i", "love", "leetcode", "i", "love", "coding"}, 2));
            assertEquals(
                    List.of("the", "is", "sunny", "day"),
                    topK(new String[]{"the", "day", "is", "sunny", "the", "the", "the", "sunny", "is", "is"}, 4));
        });

        test("topK：全部同频时就是字典序；k = 1 只要第一名", () -> {
            assertEquals(List.of("apple", "banana", "cherry"), topK(new String[]{"cherry", "banana", "apple"}, 3));
            assertEquals(List.of("zzz"), topK(new String[]{"zzz", "aaa", "zzz", "aaa", "zzz"}, 1));
        });

        test("autocomplete：按前缀过滤，按热度降序、同频字典序升序，并受 limit 限制", () -> {
            String[] history = {"java", "go", "java", "python", "java", "go", "javascript"};
            assertEquals(List.of("java", "javascript"), autocomplete(history, "j", 2));
            assertEquals(List.of("java"), autocomplete(history, "ja", 1));
            assertEquals(List.of("java", "javascript"), autocomplete(history, "ja", 10)); // 不足 limit 个就全部返回
        });

        test("autocomplete：空前缀匹配所有单词；没有匹配返回空列表", () -> {
            String[] history = {"java", "go", "java", "python", "java", "go", "javascript"};
            assertEquals(List.of("java", "go"), autocomplete(history, "", 2));
            assertEquals(List.of(), autocomplete(history, "z", 3));
            assertEquals(List.of(), autocomplete(new String[]{}, "", 3));
        });

        test("autocomplete：同频时字典序小的在前", () -> {
            assertEquals(List.of("a", "b"), autocomplete(new String[]{"b", "a", "b", "a", "c"}, "", 2));
        });

        done();
    }
}
