import static dsa.Test.assertEquals;
import static dsa.Test.done;
import static dsa.Test.test;

/** 第 01 课判题测试：运行方式 ./jw test 01（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 halvings(...)，不用每次加 ComplexityExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class ComplexityExerciseTest extends ComplexityExercise {

    public static void main(String[] args) {
        test("halvings：n <= 1 时一次都不用除", () -> {
            assertEquals(0, halvings(1));
            assertEquals(0, halvings(0));
            assertEquals(0, halvings(-8));
        });

        test("halvings：2 的整数幂", () -> {
            assertEquals(1, halvings(2));
            assertEquals(3, halvings(8));
            assertEquals(10, halvings(1024));
            assertEquals(20, halvings(1 << 20));
        });

        test("halvings：不是 2 的幂时向下取整", () -> {
            assertEquals(2, halvings(7)); // 7 → 3 → 1
            assertEquals(3, halvings(9)); // 9 → 4 → 2 → 1
            assertEquals(9, halvings(1000));
        });

        test("copiesWhenGrowing：容量翻倍时搬移次数远小于 n²", () -> {
            assertEquals(15L, copiesWhenGrowing(16, 2)); // 1 + 2 + 4 + 8
            assertEquals(127L, copiesWhenGrowing(100, 2)); // 1 + 2 + 4 + 8 + 16 + 32 + 64
            assertEquals(1023L, copiesWhenGrowing(1024, 2));
        });

        test("copiesWhenGrowing：还没装满过就不需要搬移", () -> {
            assertEquals(0L, copiesWhenGrowing(0, 2));
            assertEquals(0L, copiesWhenGrowing(1, 2));
        });

        test("copiesWhenGrowing：更大的增长因子搬移更少", () -> {
            assertEquals(5L, copiesWhenGrowing(16, 4)); // 第 2 次追加搬 1 个，第 5 次追加搬 4 个
            assertEquals(85L, copiesWhenGrowing(100, 4)); // 1 + 4 + 16 + 64
            assertEquals(13L, copiesWhenGrowing(10, 3)); // 1 + 3 + 9
        });

        test("growthOrder：四种典型倍数", () -> {
            assertEquals("O(1)", growthOrder(7, 7));
            assertEquals("O(log n)", growthOrder(10, 20));
            assertEquals("O(n)", growthOrder(1000, 1024000));
            assertEquals("O(n^2)", growthOrder(10, 10485760));
        });

        test("growthOrder：允许 5% 的测量误差", () -> {
            assertEquals("O(1)", growthOrder(1000, 1010));
            assertEquals("O(n)", growthOrder(1000, 1029000)); // 1029 倍，误差 0.5%
            assertEquals("O(log n)", growthOrder(200, 409)); // 2.045 倍
        });

        test("growthOrder：对不上任何一种，或输入不合法", () -> {
            assertEquals("unknown", growthOrder(10, 55));
            assertEquals("unknown", growthOrder(1000, 10000)); // 10 倍：不是 1 / 2 / 1024
            assertEquals("unknown", growthOrder(0, 100));
            assertEquals("unknown", growthOrder(-5, 50));
            assertEquals("unknown", growthOrder(10, -1));
        });

        done();
    }
}
