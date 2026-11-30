import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.test;

import java.util.Arrays;
import java.util.Random;

/** 第 14 课判题测试：运行方式 ./jw test 14（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 dijkstra(...)、new UnionFind(...)，不用每次加 ShortestPathExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class ShortestPathExerciseTest extends ShortestPathExercise {

    /** 本课源码里的例图：6 个顶点、9 条带权有向边，每条边是 {from, to, weight}。 */
    static final int[][] LESSON = {{0, 1, 7}, {0, 2, 9}, {0, 5, 14}, {1, 2, 10}, {1, 3, 15},
            {2, 3, 11}, {2, 5, 2}, {3, 4, 6}, {5, 4, 9}};

    public static void main(String[] args) {
        test("UnionFind：初始状态与单次合并", () -> {
            UnionFind uf = new UnionFind(5);
            assertEquals(5, uf.count());
            for (int i = 0; i < 5; i++) assertEquals(i, uf.find(i));   // 初始时每个元素自成一个集合，根就是自己
            assertTrue(uf.union(0, 1));
            assertEquals(4, uf.count());
            assertEquals(uf.find(0), uf.find(1));                       // 合并后根相同
            assertFalse(uf.union(1, 0));                                // 参数顺序反过来也已经在同一个集合
            assertFalse(uf.union(0, 1));
            assertEquals(4, uf.count());                                // 没有真正合并，个数不变
            assertTrue(uf.find(0) != uf.find(2));                       // 2 还在另一个集合里
            assertTrue(uf.union(2, 1));
            assertEquals(3, uf.count());
            assertEquals(uf.find(0), uf.find(2));
        });

        test("UnionFind：本课演示的 5 次合并，以及 n = 0、n = 1 的边界", () -> {
            UnionFind uf = new UnionFind(6);
            int[][] pairs = {{0, 1}, {2, 3}, {1, 3}, {4, 5}, {5, 0}};
            int expectedCount = 6;
            for (int[] pair : pairs) {
                assertTrue(uf.union(pair[0], pair[1]));
                expectedCount--;
                assertEquals(expectedCount, uf.count());               // 6 → 5 → 4 → 3 → 2 → 1
            }
            for (int v = 1; v < 6; v++) assertEquals(uf.find(0), uf.find(v));   // 6 个元素全在同一个集合
            assertEquals(1, uf.count());
            assertFalse(uf.union(3, 0));                                // 本课演示里返回 false 的那一次
            assertEquals(1, uf.count());
            UnionFind zero = new UnionFind(0);
            assertEquals(0, zero.count());
            UnionFind one = new UnionFind(1);
            assertEquals(1, one.count());
            assertEquals(0, one.find(0));
            assertFalse(one.union(0, 0));                               // 自己和自己：已经在同一个集合
            assertEquals(1, one.count());
        });

        test("UnionFind：20 万个元素连成一条链，正序、倒序各合并一遍（O(n) 的 find 会超时）", () -> {
            int n = 200_000;
            for (int step : new int[]{1, -1}) {                         // step = 1：从 0 往后合并；step = -1：从 n - 1 往前合并
                UnionFind uf = new UnionFind(n);
                for (int i = step == 1 ? 0 : n - 2; step == 1 ? i < n - 1 : i >= 0; i += step) {
                    assertTrue(uf.union(i, i + 1));
                }
                assertEquals(1, uf.count());
                int root = uf.find(0);
                for (int i = 0; i + 1 < n; i++) {                       // 查询与 union 交替进行
                    assertEquals(root, uf.find(i + 1));
                    assertFalse(uf.union(i, i + 1));
                }
            }
        });

        test("dijkstra：本课的例图，从 0 出发与换一个起点", () -> {
            assertEquals(new int[]{0, 7, 9, 20, 20, 11}, dijkstra(buildGraph(6, LESSON), 0));   // 与本课源码的输出一致
            assertEquals(new int[]{-1, 0, 10, 15, 21, 12}, dijkstra(buildGraph(6, LESSON), 1));  // 1 到不了 0
            assertEquals(new int[]{-1, -1, -1, -1, 0, -1}, dijkstra(buildGraph(6, LESSON), 4));  // 4 没有出边
            assertEquals(new int[]{-1, -1, -1, -1, 9, 0}, dijkstra(buildGraph(6, LESSON), 5));  // 5 只能到 4
        });

        test("dijkstra：不可达为 -1、单顶点、零权边、自环与重边", () -> {
            assertEquals(new int[]{0}, dijkstra(buildGraph(1, new int[][]{}), 0));                 // 只有一个顶点
            assertEquals(new int[]{0, 0, 0}, dijkstra(buildGraph(3, new int[][]{{0, 1, 0}, {1, 2, 0}}), 0));   // 边权可以是 0
            assertEquals(new int[]{0, 0}, dijkstra(buildGraph(2, new int[][]{{0, 1, 0}, {1, 0, 0}}), 0));       // 零权的环不能导致死循环
            assertEquals(new int[]{0, 3, -1}, dijkstra(buildGraph(3, new int[][]{{0, 1, 7}, {0, 1, 3}, {0, 0, 5}}), 0));   // 重边取小的；自环不影响
            assertEquals(new int[]{0, 2, -1, -1}, dijkstra(buildGraph(4, new int[][]{{0, 1, 2}}), 0));          // 2、3 到不了
            assertEquals(new int[]{-1, -1, 0}, dijkstra(buildGraph(3, new int[][]{{0, 1, 1}, {1, 0, 1}}), 2)); // 起点没有入边
            assertEquals(new int[]{10, 0, 1}, dijkstra(buildGraph(3, new int[][]{{1, 2, 1}, {2, 0, 9}, {1, 0, 10}}), 1));   // 绕路不一定更短：这里直达与绕路同为 10
        });

        test("dijkstra：插图里的例子（A 到 F 六个顶点）", () -> {
            // 插图 14-dijkstra.png：A = 0、B = 1、C = 2、D = 3、E = 4、F = 5
            int[][] sketch = {{0, 1, 4}, {0, 2, 2}, {2, 1, 1}, {1, 3, 5}, {2, 3, 8}, {3, 4, 2}, {3, 5, 6}, {4, 5, 3}, {2, 4, 10}};
            assertEquals(new int[]{0, 3, 2, 8, 10, 13}, dijkstra(buildGraph(6, sketch), 0));   // 依次确定 A、C、B、D、E、F
            assertEquals(new int[]{-1, -1, -1, 0, 2, 5}, dijkstra(buildGraph(6, sketch), 3));  // 从 D 出发：F 走 D → E → F，只要 2 + 3 = 5
            assertEquals(new int[]{-1, 1, 0, 6, 8, 11}, dijkstra(buildGraph(6, sketch), 2));   // 从 C 出发：D 绕道 B 只要 1 + 5 = 6，F 再绕道 E 是 6 + 2 + 3 = 11
        });

        test("dijkstra：与 Bellman-Ford 对拍，以及 10 万个顶点的长链", () -> {
            Random random = new Random(14);
            for (int round = 0; round < 60; round++) {
                int n = 2 + random.nextInt(30);
                int[][] edges = new int[random.nextInt(3 * n)][];
                for (int i = 0; i < edges.length; i++) edges[i] = new int[]{random.nextInt(n), random.nextInt(n), random.nextInt(50)};
                int src = random.nextInt(n);
                assertEquals(bellmanFord(n, edges, src), dijkstra(buildGraph(n, edges), src));   // 期望值来自逐轮松弛全部边
            }
            int n = 100_000;
            int[][] chain = new int[n - 1][];
            int[] expected = new int[n];
            for (int i = 0; i + 1 < n; i++) {
                chain[i] = new int[]{i, i + 1, 1 + random.nextInt(9)};   // 第 i 条边的权是 1 到 9
                expected[i + 1] = expected[i] + chain[i][2];             // 只有一条路：距离就是前面所有边权之和
            }
            assertTrue(Arrays.equals(expected, dijkstra(buildGraph(n, chain), 0)));   // 数组很长，用 Arrays.equals 避免失败信息刷屏
        });

        test("networkDelayTime：LeetCode 743 的三个示例", () -> {
            assertEquals(2, networkDelayTime(new int[][]{{2, 1, 1}, {2, 3, 1}, {3, 4, 1}}, 4, 2));
            assertEquals(1, networkDelayTime(new int[][]{{1, 2, 1}}, 2, 1));
            assertEquals(-1, networkDelayTime(new int[][]{{1, 2, 1}}, 2, 2));
        });

        test("networkDelayTime：单顶点、收不到信号、重边取小的、环形网络", () -> {
            assertEquals(0, networkDelayTime(new int[][]{}, 1, 1));                      // 只有自己：立刻收到
            assertEquals(-1, networkDelayTime(new int[][]{{1, 2, 3}}, 3, 1));            // 3 号顶点收不到
            assertEquals(-1, networkDelayTime(new int[][]{{3, 1, 1}}, 3, 3));            // 顶点编号从 1 开始，别把 3 号当成数组下标 3
            assertEquals(3, networkDelayTime(new int[][]{{1, 2, 5}, {1, 3, 2}, {3, 2, 1}}, 3, 1));   // 到 2 的最短时间是 2 + 1 = 3，不是 5
            assertEquals(4, networkDelayTime(new int[][]{{1, 2, 9}, {1, 2, 4}}, 2, 1));  // 重边取小的
            assertEquals(2, networkDelayTime(new int[][]{{1, 2, 1}, {2, 3, 1}, {3, 1, 1}}, 3, 3));   // k = 3：到 1 要 1，到 2 要 2
            assertEquals(-1, networkDelayTime(new int[][]{{1, 2, 1}, {2, 1, 1}}, 3, 2));  // 3 号顶点是孤立的
            assertEquals(4, networkDelayTime(new int[][]{{1, 2, 1}, {2, 3, 1}, {3, 4, 1}, {4, 5, 1}, {5, 1, 1}}, 5, 3));   // 环形：从 3 出发，最远的是 2
        });

        test("networkDelayTime：边的给出顺序无所谓，5000 个顶点的长链", () -> {
            int n = 5000;
            int[][] times = new int[n - 1][];
            for (int i = 0; i + 1 < n; i++) times[i] = new int[]{n - 1 - i, n - i, 2};   // 倒着给：先给 {4999, 5000, 2}
            assertEquals(2 * (n - 1), networkDelayTime(times, n, 1));                     // 从 1 出发要传 4999 跳，每跳 2
            assertEquals(-1, networkDelayTime(times, n, 2));                               // 1 号顶点收不到
            int[][] backward = new int[n - 1][];
            for (int i = 0; i + 1 < n; i++) backward[i] = new int[]{i + 2, i + 1, 2};     // 反过来：5000 → 4999 → … → 1
            assertEquals(2 * (n - 1), networkDelayTime(backward, n, n));                   // 从 5000 出发
            assertEquals(-1, networkDelayTime(backward, n, 1));
        });

        test("minCostConnectPoints：LeetCode 1584 的两个示例、单点、共线与重合点", () -> {
            assertEquals(20, minCostConnectPoints(new int[][]{{0, 0}, {2, 2}, {3, 10}, {5, 2}, {7, 0}}));
            assertEquals(18, minCostConnectPoints(new int[][]{{3, 12}, {-2, 5}, {-4, 1}}));
            assertEquals(0, minCostConnectPoints(new int[][]{{5, 5}}));                      // 只有一个点
            assertEquals(10, minCostConnectPoints(new int[][]{{0, 0}, {1, 0}, {3, 0}, {10, 0}}));   // 共线：相邻的依次相连，总费用等于首尾距离
            assertEquals(5, minCostConnectPoints(new int[][]{{0, 0}, {0, 0}, {5, 0}}));      // 重合的点之间费用为 0
        });

        test("minCostConnectPoints：负坐标、与 O(n^2) 的 Prim 对拍、1000 个点", () -> {
            Random random = new Random(1400);
            for (int round = 0; round < 40; round++) {
                int count = 2 + random.nextInt(50);
                int[][] points = new int[count][];
                for (int i = 0; i < count; i++) points[i] = new int[]{-50 + random.nextInt(101), -50 + random.nextInt(101)};
                assertEquals(primMst(points), minCostConnectPoints(points));   // 期望值来自另一种最小生成树算法
            }
            int count = 1000;
            int[][] big = new int[count][];
            for (int i = 0; i < count; i++) big[i] = new int[]{random.nextInt(1000), random.nextInt(1000)};
            assertEquals(primMst(big), minCostConnectPoints(big));
        });

        done();
    }

    /** 暴力解：Bellman-Ford，把全部边松弛到不再变化为止（最多 n - 1 轮）。到不了的顶点记为 -1（只在测试里用）。 */
    static int[] bellmanFord(int n, int[][] edges, int src) {
        final int inf = Integer.MAX_VALUE / 2;
        int[] dist = new int[n];
        Arrays.fill(dist, inf);
        dist[src] = 0;
        for (int round = 1; round < n; round++) {
            boolean changed = false;
            for (int[] e : edges) {
                if (dist[e[0]] < inf && dist[e[0]] + e[2] < dist[e[1]]) {
                    dist[e[1]] = dist[e[0]] + e[2];
                    changed = true;
                }
            }
            if (!changed) {
                break;
            }
        }
        for (int v = 0; v < n; v++) if (dist[v] == inf) dist[v] = -1;
        return dist;
    }

    /** 暴力解：邻接矩阵上的 Prim，O(n^2)。每一步把“离已选集合最近”的点并进来（只在测试里用）。 */
    static int primMst(int[][] points) {
        int n = points.length;
        if (n <= 1) {
            return 0;
        }
        final int inf = Integer.MAX_VALUE / 2;
        int[] nearest = new int[n];       // 每个点到“已选集合”的最近距离
        boolean[] used = new boolean[n];
        Arrays.fill(nearest, inf);
        nearest[0] = 0;
        int total = 0;
        for (int step = 0; step < n; step++) {
            int pick = -1;
            for (int v = 0; v < n; v++) {
                if (!used[v] && (pick < 0 || nearest[v] < nearest[pick])) pick = v;
            }
            used[pick] = true;
            total += nearest[pick];
            for (int v = 0; v < n; v++) {
                if (!used[v]) nearest[v] = Math.min(nearest[v], manhattan(points[pick], points[v]));
            }
        }
        return total;
    }

    static int manhattan(int[] a, int[] b) {
        return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]);
    }
}
