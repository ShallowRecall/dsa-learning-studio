import static dsa.Test.assertEquals;
import static dsa.Test.assertNull;
import static dsa.Test.assertThrows;
import static dsa.Test.done;
import static dsa.Test.test;

import java.util.List;
import java.util.Map;

/**
 * 第 18 课的课程测试：LRU 缓存、热词榜、字典树与它们拼起来的系统。运行方式：./jw selftest 18
 * 继承 HotSystemDemo 只是为了在测试里直接写 函数名(...)，不用每次加 HotSystemDemo. 前缀
 * （Java 不允许从无名包做 static import）。
 */
public class HotSystemDemoTest extends HotSystemDemo {

    public static void main(String[] args) {
        test("LRU：容量满后淘汰最久未使用的键", () -> {
            LruCache<Integer, String> cache = new LruCache<>(2);
            cache.put(1, "a");
            cache.put(2, "b");
            cache.put(3, "c"); // 淘汰 1
            assertNull(cache.get(1));
            assertEquals("b", cache.get(2));
            assertEquals("c", cache.get(3));
            assertEquals(1L, cache.evictions());
        });

        test("LRU：get 会让键变成“最近使用”，从而改变淘汰顺序", () -> {
            LruCache<Integer, String> cache = new LruCache<>(2);
            cache.put(1, "a");
            cache.put(2, "b");
            cache.get(1); // 1 变成最近使用 → 应该淘汰的是 2
            cache.put(3, "c");
            assertEquals("a", cache.get(1));
            assertNull(cache.get(2));
            assertEquals(List.of(3, 1), cache.keys()); // 上一行 get(1) 把 1 移到了最近使用，所以是 [3, 1]
        });

        test("LRU：更新已存在的键不增加大小，并且算一次访问", () -> {
            LruCache<Integer, String> cache = new LruCache<>(2);
            cache.put(1, "a");
            cache.put(2, "b");
            cache.put(1, "A"); // 更新 1
            cache.put(3, "c"); // 淘汰 2
            assertEquals("A", cache.get(1));
            assertNull(cache.get(2));
            assertEquals(1L, cache.evictions()); // 只淘汰了 2
        });

        test("LRU：containsKey 只判断存在，不改变使用顺序；容量必须大于 0", () -> {
            LruCache<Integer, String> cache = new LruCache<>(2);
            cache.put(1, "a");
            cache.put(2, "b");
            assertEquals(Boolean.TRUE, cache.containsKey(1)); // 不算访问
            cache.put(3, "c"); // 淘汰的仍是最久未使用的 1
            assertNull(cache.get(1));
            assertThrows(IllegalArgumentException.class, () -> new LruCache<Integer, String>(0));
        });

        test("HotBoard：按次数降序，同次数按字典序升序", () -> {
            HotBoard board = new HotBoard();
            for (String w : new String[]{"i", "love", "leetcode", "i", "love", "coding"}) {
                board.record(w);
            }
            assertEquals(List.of(new HotWord("i", 2), new HotWord("love", 2)), board.top(2));
            assertEquals(List.of(new HotWord("i", 2), new HotWord("love", 2), new HotWord("coding", 1)), board.top(3));
            assertEquals(2L, board.countOf("i"));
            assertEquals(0L, board.countOf("不存在"));
        });

        test("HotBoard：k 大于不同单词数时返回全部；k = 1 只要第一名", () -> {
            HotBoard board = new HotBoard();
            board.record("b");
            board.record("a");
            board.record("b");
            assertEquals(List.of(new HotWord("b", 2), new HotWord("a", 1)), board.top(10));
            assertEquals(List.of(new HotWord("b", 2)), board.top(1));
        });

        test("Trie：insert / contains / 前缀联想（含空前缀与不存在的前缀）", () -> {
            Trie trie = new Trie();
            Map<String, Long> counts = Map.of("java", 3L, "javascript", 1L, "go", 2L, "python", 1L);
            for (String w : counts.keySet()) {
                trie.insert(w);
            }
            assertEquals(Boolean.TRUE, trie.contains("java"));
            assertEquals(Boolean.FALSE, trie.contains("jav")); // 只是前缀，不是完整单词
            assertEquals(List.of(new HotWord("java", 3), new HotWord("javascript", 1)), trie.suggest("j", counts, 5));
            assertEquals(List.of(new HotWord("java", 3)), trie.suggest("ja", counts, 1)); // limit 生效
            assertEquals(List.of(new HotWord("java", 3), new HotWord("go", 2), new HotWord("javascript", 1)), trie.suggest("", counts, 3));
            assertEquals(List.of(), trie.suggest("z", counts, 3));
        });

        test("HotSystem：联想结果走缓存——第二次同样的前缀命中，容量 2 的缓存会淘汰最早的", () -> {
            HotSystem system = new HotSystem();
            for (String w : new String[]{"java", "go", "java", "python", "java", "go", "javascript", "rust"}) {
                system.search(w);
            }
            assertEquals(List.of(new HotWord("java", 3), new HotWord("go", 2), new HotWord("javascript", 1)), system.top(3));
            system.suggest("ja", 3);
            system.suggest("ja", 3); // 命中
            system.suggest("p", 3);
            system.suggest("g", 3); // 缓存：p、g（ja 被淘汰）
            system.suggest("ja", 3); // 未命中
            assertEquals(1L, system.cacheHits());
            assertEquals(4L, system.cacheMisses());
        });

        done();
    }
}
