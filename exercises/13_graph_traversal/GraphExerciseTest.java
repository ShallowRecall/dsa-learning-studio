import static dsa.Test.assertEquals;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.test;

import java.util.ArrayList;
import java.util.List;

/** 第 13 课判题测试：运行方式 ./jw test 13（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 函数名(...)，不用每次加 GraphExercise. 前缀（Java 不允许从无名包做 static import）。
public class GraphExerciseTest extends GraphExercise {

    public static void main(String[] args) {
        test("bfs：按层访问，同一层按编号升序（邻接表故意乱序）", () -> {
            List<List<Integer>> g = graphFrom(new int[]{2, 1}, new int[]{3, 0}, new int[]{5, 0}, new int[]{4, 1},
                    new int[]{5, 3}, new int[]{4, 2}, new int[]{});
            assertEquals(ints(0, 1, 2, 3, 5, 4), bfs(g, 0)); // 层：0 | 1 2 | 3 5 | 4；顶点 6 不可达
            assertEquals(ints(4, 3, 5, 1, 2, 0), bfs(g, 4));
            assertEquals(ints(6), bfs(g, 6));
            List<List<Integer>> tree = graphFrom(new int[]{3, 1, 2}, new int[]{0, 4, 5}, new int[]{0}, new int[]{0, 6},
                    new int[]{1}, new int[]{1}, new int[]{3}, new int[]{8}, new int[]{7}, new int[]{});
            assertEquals(ints(0, 1, 2, 3, 4, 5, 6), bfs(tree, 0)); // 层：0 | 1 2 3 | 4 5 6；顶点 7、8、9 不可达
            assertEquals(ints(8, 7), bfs(tree, 8));
        });

        test("bfs：重复的邻居、自环、单顶点", () -> {
            List<List<Integer>> g = graphFrom(new int[]{0, 2, 2, 1}, new int[]{0}, new int[]{0}, new int[]{});
            assertEquals(ints(0, 1, 2), bfs(g, 0)); // 自环和重复的邻居都只算一次；顶点 3 不可达
            assertEquals(ints(3), bfs(g, 3));
            assertEquals(ints(0), bfs(graphFrom(new int[]{}), 0)); // 只有一个顶点、没有边
        });

        test("dfs：与递归 DFS 的顺序一致（先访问自己，再按编号升序深入）", () -> {
            List<List<Integer>> g = graphFrom(new int[]{2, 1}, new int[]{3, 0}, new int[]{5, 0}, new int[]{4, 1},
                    new int[]{5, 3}, new int[]{4, 2}, new int[]{});
            assertEquals(ints(0, 1, 3, 4, 5, 2), dfs(g, 0)); // 0 → 1 → 3 → 4 → 5 → 2，一条路走到底
            assertEquals(ints(4, 3, 1, 0, 2, 5), dfs(g, 4));
            List<List<Integer>> tree = graphFrom(new int[]{3, 1, 2}, new int[]{0, 4, 5}, new int[]{0}, new int[]{0, 6},
                    new int[]{1}, new int[]{1}, new int[]{3}, new int[]{8}, new int[]{7}, new int[]{});
            assertEquals(ints(0, 1, 4, 5, 2, 3, 6), dfs(tree, 0)); // 1 的子树走完（4、5）才回到 0 去 2
            assertEquals(ints(9), dfs(tree, 9));
        });

        test("dfs：重复邻居、自环与环都不会无限循环", () -> {
            List<List<Integer>> g = graphFrom(new int[]{2, 2, 1, 0}, new int[]{0, 2, 3}, new int[]{0, 1, 3}, new int[]{1, 2});
            assertEquals(ints(0, 1, 2, 3), dfs(g, 0)); // 0 → 1 → 2 → 3，之后遇到的全是访问过的顶点
            assertEquals(ints(3, 1, 0, 2), dfs(g, 3));
        });

        test("bfs / dfs：20 万个顶点连成一条链（dfs 必须迭代实现）", () -> {
            int n = 200_000;
            List<List<Integer>> chain = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                List<Integer> neighbors = new ArrayList<>();
                if (i + 1 < n) neighbors.add(i + 1); // 故意把较大的邻居放在前面
                if (i > 0) neighbors.add(i - 1);
                chain.add(neighbors);
            }
            List<Integer> expected = new ArrayList<>();
            for (int v = 0; v < n; v++) expected.add(v);
            List<Integer> byBfs = bfs(chain, 0);
            List<Integer> byDfs = dfs(chain, 0);
            assertEquals(n, byBfs.size());
            assertEquals(n, byDfs.size());
            assertTrue(expected.equals(byBfs));
            assertTrue(expected.equals(byDfs));
        });

        test("countComponents：常规、全部连通与一条长链", () -> {
            assertEquals(2, countComponents(5, new int[][]{{0, 1}, {1, 2}, {3, 4}})); // {0, 1, 2} 和 {3, 4}
            assertEquals(1, countComponents(5, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}}));
            assertEquals(2, countComponents(7, new int[][]{{0, 1}, {0, 2}, {1, 3}, {3, 4}, {2, 5}, {4, 5}})); // 顶点 6 孤立
            assertEquals(2, countComponents(4, new int[][]{{1, 2}, {2, 3}})); // {0} 和 {1, 2, 3}
            int[][] longChain = new int[4999][2];
            for (int i = 0; i < longChain.length; i++) longChain[i] = new int[]{i, i + 1};
            assertEquals(1, countComponents(5000, longChain));
        });

        test("countComponents：没有边、重复边、自环与 n = 0", () -> {
            assertEquals(4, countComponents(4, new int[][]{})); // 没有边：每个顶点自成一个分量
            assertEquals(2, countComponents(3, new int[][]{{0, 1}, {0, 1}, {1, 1}})); // 重复边、自环都不影响
            assertEquals(1, countComponents(2, new int[][]{{1, 0}})); // {u, v} 写反也是同一条边
            assertEquals(0, countComponents(0, new int[][]{}));
        });

        test("topoSort：候选里先取编号最小（与边的给定顺序无关）", () -> {
            assertEquals(new int[]{0, 1, 2, 3, 4}, topoSort(5, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}}));
            assertEquals(new int[]{0, 1, 2, 3}, topoSort(4, new int[][]{{1, 2}, {0, 3}})); // 普通队列会得到 0 1 3 2
            assertEquals(new int[]{2, 3, 0, 1}, topoSort(4, new int[][]{{3, 0}, {3, 1}, {2, 0}}));
            assertEquals(new int[]{0, 3, 2, 1}, topoSort(4, new int[][]{{3, 2}, {3, 1}, {2, 1}}));
        });

        test("topoSort：有环返回空数组；没有边时返回 0 到 n-1", () -> {
            assertEquals(new int[]{}, topoSort(2, new int[][]{{0, 1}, {1, 0}}));
            assertEquals(new int[]{}, topoSort(3, new int[][]{{0, 1}, {1, 2}, {2, 0}}));
            assertEquals(new int[]{}, topoSort(3, new int[][]{{0, 1}, {1, 2}, {2, 2}})); // 自环也算有环
            assertEquals(new int[]{}, topoSort(0, new int[][]{}));
            assertEquals(new int[]{0, 1, 2}, topoSort(3, new int[][]{}));
            assertEquals(new int[]{1, 0, 2}, topoSort(3, new int[][]{{1, 0}}));
        });

        test("numIslands：常规网格", () -> {
            assertEquals(3, numIslands(gridFrom("11000", "11000", "00100", "00011"))); // 左上、中间、右下各一座
            assertEquals(1, numIslands(gridFrom("11110", "11010", "11000", "00000"))); // 被水“挖空”仍然是同一座岛
            assertEquals(3, numIslands(gridFrom("10101", "10101", "10101"))); // 三个竖条，每个是一列相连的陆地
        });

        test("numIslands：全是水、全是陆地、斜向不算、空网格与 60 × 60 的大网格", () -> {
            assertEquals(0, numIslands(gridFrom("000", "000")));
            assertEquals(1, numIslands(gridFrom("1111", "1111", "1111")));
            assertEquals(2, numIslands(gridFrom("10", "01"))); // 对角相连不算同一座岛
            assertEquals(3, numIslands(gridFrom("10101"))); // 单行：被水隔成三段
            assertEquals(2, numIslands(gridFrom("1", "1", "0", "1", "1"))); // 单列：中间一格水把上下隔成两座岛
            assertEquals(0, numIslands(new char[0][0]));
            assertEquals(0, numIslands(new char[2][0]));
            assertEquals(1, numIslands(landGrid(60))); // 全是陆地，递归深度约 3600
        });

        done();
    }

    /** 用每个顶点的邻居列表建一张邻接表（全部是可变的 ArrayList，顺序保持原样）。 */
    static List<List<Integer>> graphFrom(int[]... neighbors) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int[] list : neighbors) {
            List<Integer> row = new ArrayList<>();
            for (int v : list) row.add(v);
            graph.add(row);
        }
        return graph;
    }

    static List<Integer> ints(int... values) {
        List<Integer> out = new ArrayList<>();
        for (int v : values) out.add(v);
        return out;
    }

    static char[][] gridFrom(String... rows) {
        char[][] grid = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) grid[i] = rows[i].toCharArray();
        return grid;
    }

    static char[][] landGrid(int size) {
        char[][] grid = new char[size][size];
        for (char[] row : grid) java.util.Arrays.fill(row, '1');
        return grid;
    }
}
