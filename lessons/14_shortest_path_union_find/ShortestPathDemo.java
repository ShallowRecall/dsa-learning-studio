// ============================================================================
// 第 14 课：最短路径与并查集
// ============================================================================
// 学习目标：
//   1. 理解 Dijkstra 的贪心：每次“确定”当前距离最小的顶点，并用小顶堆做到 O((V + E) log V)
//   2. 知道 Dijkstra 为什么不能有负权边，以及 Bellman-Ford、Floyd-Warshall 各自适合什么场景
//   3. 写出带路径压缩与按秩合并的并查集
//   4. 用“边排序 + 并查集”写出 Kruskal 最小生成树
//
// 运行方式：
//   ./jw run 14          （等价于 java -ea lessons/14_shortest_path_union_find/ShortestPathDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class ShortestPathDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. 带权图与 Dijkstra：每次确定一个距离最小的顶点 ===");
        // -> 输出: === 1. 带权图与 Dijkstra：每次确定一个距离最小的顶点 ===
        demoDijkstra();

        System.out.println("\n=== 2. 负权反例与 Bellman-Ford ===");
        // -> 输出: === 2. 负权反例与 Bellman-Ford ===
        demoBellmanFord();

        System.out.println("\n=== 3. Floyd-Warshall 与三种算法对比 ===");
        // -> 输出: === 3. Floyd-Warshall 与三种算法对比 ===
        demoFloyd();

        System.out.println("\n=== 4. 并查集：合并与路径压缩 ===");
        // -> 输出: === 4. 并查集：合并与路径压缩 ===
        demoUnionFind();

        System.out.println("\n=== 5. Kruskal 最小生成树 ===");
        // -> 输出: === 5. Kruskal 最小生成树 ===
        demoKruskal();
    }

    // ---------------------------------------------------------------- 公共部分

    /** 带权有向边：从邻接表的下标顶点指向 to，权重 weight。 */
    record Edge(int to, int weight) {
    }

    static final int INF = Integer.MAX_VALUE / 2;   // “无穷大”：两个 INF 相加也不会溢出

    /** 本课的例子：6 个顶点、9 条带权有向边的图，{from, to, weight}。 */
    static final int[][] EXAMPLE = {{0, 1, 7}, {0, 2, 9}, {0, 5, 14}, {1, 2, 10}, {1, 3, 15},
            {2, 3, 11}, {2, 5, 2}, {3, 4, 6}, {5, 4, 9}};

    /** 边数组 → 带权邻接表：graph.get(u) 是从 u 出发的所有边。 */
    static List<List<Edge>> toAdj(int n, int[][] edges) {
        List<List<Edge>> graph = new ArrayList<>();
        for (int i = 0; i < n; i++) graph.add(new ArrayList<>());
        for (int[] e : edges) graph.get(e[0]).add(new Edge(e[1], e[2]));
        return graph;
    }

    /** 距离数组写成一行，INF 显示成 ∞。 */
    static String show(int[] dist) {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < dist.length; i++) {
            if (i > 0) out.append(", ");
            if (dist[i] == INF) out.append('∞');
            else out.append(dist[i]);
        }
        return out.append(']').toString();
    }

    /** 按显示宽度左对齐（中文算 2 列），表头和数据行用同一个方法拼，列才对得齐。 */
    static String pad(String text, int width) {
        int used = 0;
        for (int i = 0; i < text.length(); i++) used += text.charAt(i) > 0x2e7f ? 2 : 1;
        return text + " ".repeat(Math.max(0, width - used));
    }

    // ---------------------------------------------------------------- 1. Dijkstra

    /** Dijkstra：每次从“还没确定”的顶点里取出距离最小的那个——它的距离在这一刻就定下来了（贪心）——再用它更新邻居。
     *  堆里放 {顶点, 当前距离}；距离相同时编号小的先出堆，输出才可复现。trace 不为 null 时，每确定一个顶点记一行。
     *  [复杂度] O((V + E) log V) 时间：每个顶点出堆确定一次，每条边最多引起一次入堆；O(V + E) 额外空间（堆里最多每条边一个候选）。 */
    static int[] dijkstra(List<List<Edge>> graph, int src, StringBuilder trace) {
        int n = graph.size();
        int[] dist = new int[n];
        boolean[] done = new boolean[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        PriorityQueue<int[]> heap = new PriorityQueue<>(Comparator.<int[]>comparingInt(e -> e[1]).thenComparingInt(e -> e[0]));
        heap.offer(new int[]{src, 0});
        int settled = 0;
        while (!heap.isEmpty()) {
            int v = heap.poll()[0];
            if (done[v]) continue;   // 更短的那条路已经让它出堆过一次，这是过期的一条，跳过
            done[v] = true;
            settled++;
            if (trace != null) {
                StringBuilder confirmed = new StringBuilder();
                for (int i = 0; i < n; i++) if (done[i]) confirmed.append(confirmed.length() == 0 ? "[" : ", ").append(i);
                trace.append("第 ").append(settled).append(" 轮：确定顶点 ").append(v).append("（距离 ").append(dist[v])
                        .append("）  已确定 ").append(confirmed).append("]  当前距离 ").append(show(dist)).append('\n');
            }
            // [原理] 贪心的依据：剩下的候选路径都要先经过某个“还没确定”的顶点，而它们现在都不比 dist[v] 更近，
            //        边权又不为负，所以以后不可能再找出更短的路到 v。
            for (Edge e : graph.get(v)) {
                int candidate = dist[v] + e.weight;
                if (!done[e.to] && candidate < dist[e.to]) {
                    dist[e.to] = candidate;
                    heap.offer(new int[]{e.to, candidate});
                }
            }
        }
        for (int v = 0; v < n; v++) {
            if (dist[v] == INF) dist[v] = -1;   // 到不了的顶点记成 -1（与练习的约定一致）
        }
        return dist;
    }

    static void demoDijkstra() {
        System.out.println("带权有向图（每条边是 {from, to, weight}）：" + Arrays.deepToString(EXAMPLE) + "，求 0 到各顶点的最短距离");
        // -> 输出: 带权有向图（每条边是 {from, to, weight}）：[[0, 1, 7], [0, 2, 9], [0, 5, 14], [1, 2, 10], [1, 3, 15], [2, 3, 11], [2, 5, 2], [3, 4, 6], [5, 4, 9]]，求 0 到各顶点的最短距离
        var trace = new StringBuilder();
        int[] dist = dijkstra(toAdj(6, EXAMPLE), 0, trace);
        System.out.print(trace);
        // -> 输出: 第 1 轮：确定顶点 0（距离 0）  已确定 [0]  当前距离 [0, ∞, ∞, ∞, ∞, ∞]
        // -> 输出: 第 2 轮：确定顶点 1（距离 7）  已确定 [0, 1]  当前距离 [0, 7, 9, ∞, ∞, 14]
        // -> 输出: 第 3 轮：确定顶点 2（距离 9）  已确定 [0, 1, 2]  当前距离 [0, 7, 9, 22, ∞, 14]
        // -> 输出: 第 4 轮：确定顶点 5（距离 11）  已确定 [0, 1, 2, 5]  当前距离 [0, 7, 9, 20, ∞, 11]
        // -> 输出: 第 5 轮：确定顶点 3（距离 20）  已确定 [0, 1, 2, 3, 5]  当前距离 [0, 7, 9, 20, 20, 11]
        // -> 输出: 第 6 轮：确定顶点 4（距离 20）  已确定 [0, 1, 2, 3, 4, 5]  当前距离 [0, 7, 9, 20, 20, 11]
        System.out.println("0 到各顶点的最短距离：" + Arrays.toString(dist)
                + "（到 5 直达要 14，绕道 2 只要 9 + 2 = 11；到 3 经过 1 要 22，经过 2 只要 20）");
        // -> 输出: 0 到各顶点的最短距离：[0, 7, 9, 20, 20, 11]（到 5 直达要 14，绕道 2 只要 9 + 2 = 11；到 3 经过 1 要 22，经过 2 只要 20）
    }

    // ---------------------------------------------------------------- 2. Bellman-Ford

    /** Bellman-Ford 的结果：距离数组，以及“做完第 n 轮之后还能不能继续变短”（能 → 有负环）。 */
    record Sssp(int[] dist, boolean negativeCycle) {
    }

    /** Bellman-Ford：每一轮用全部边做一次松弛，最多做 n 轮。最短路最多经过 n - 1 条边，所以 n - 1 轮之后一定收敛；
     *  第 n 轮还能变短就说明图里有负环。本实现边扫边改：同一轮里刚更新的距离马上参与后面的松弛，只会提前收敛，不会算错。
     *  [复杂度] O(V·E) 时间，O(V) 额外空间。允许负权。 */
    static Sssp bellmanFord(int n, int[][] edges, int src, StringBuilder trace) {
        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        boolean changed = true;
        for (int round = 1; round <= n && changed; round++) {
            changed = false;
            for (int[] e : edges) {
                if (dist[e[0]] == INF) continue;   // 起点还到不了 e[0]，这条边暂时用不上
                if (dist[e[0]] + e[2] < dist[e[1]]) {
                    dist[e[1]] = dist[e[0]] + e[2];
                    changed = true;
                }
            }
            if (trace != null) {
                trace.append("第 ").append(round).append(" 轮").append(changed ? "之后：" : "：没有距离再变小，提前结束 ").append(show(dist)).append('\n');
            }
        }
        // 循环结束只有两种可能：某一轮没变化（changed 为 false，没有负环），或者做完了第 n 轮仍在变（有负环）
        return new Sssp(dist, changed);
    }

    static void demoBellmanFord() {
        int[][] edges = {{0, 1, 2}, {1, 2, 2}, {0, 3, 5}, {3, 2, -4}};   // 0 → 1（2），1 → 2（2），0 → 3（5），3 → 2（-4）
        System.out.println("带负权的图：" + Arrays.deepToString(edges) + "。Dijkstra 给出 " + Arrays.toString(dijkstra(toAdj(4, edges), 0, null))
                + "，但 0 → 3 → 2 到 2 只要 1");
        // -> 输出: 带负权的图：[[0, 1, 2], [1, 2, 2], [0, 3, 5], [3, 2, -4]]。Dijkstra 给出 [0, 2, 4, 5]，但 0 → 3 → 2 到 2 只要 1
        var trace = new StringBuilder();
        Sssp result = bellmanFord(4, edges, 0, trace);
        System.out.print(trace);
        // -> 输出: 第 1 轮之后：[0, 2, 1, 5]
        // -> 输出: 第 2 轮：没有距离再变小，提前结束 [0, 2, 1, 5]
        // [避坑] Dijkstra 在处理顶点 1 时就把 2“确定”成了 4，之后从 3 过来的更短路（1）就被忽略了：
        //        负权边会破坏“先出堆的距离一定最小”这个前提。
        System.out.println("Bellman-Ford 得到 " + Arrays.toString(result.dist()) + "：每一轮都用全部边再松弛一次，不依赖“先确定的更小”");
        // -> 输出: Bellman-Ford 得到 [0, 2, 1, 5]：每一轮都用全部边再松弛一次，不依赖“先确定的更小”
        int[][] cyclic = {{0, 1, 1}, {1, 2, -3}, {2, 1, 2}};   // 环 1 → 2 → 1 的权是 -1
        System.out.println("有负环的图：" + Arrays.deepToString(cyclic) + "（环 1 → 2 → 1 的权是 -1），每绕一圈距离都更小：");
        // -> 输出: 有负环的图：[[0, 1, 1], [1, 2, -3], [2, 1, 2]]（环 1 → 2 → 1 的权是 -1），每绕一圈距离都更小：
        trace = new StringBuilder();
        Sssp stuck = bellmanFord(3, cyclic, 0, trace);
        System.out.print(trace);
        // -> 输出: 第 1 轮之后：[0, 0, -2]
        // -> 输出: 第 2 轮之后：[0, -1, -3]
        // -> 输出: 第 3 轮之后：[0, -2, -4]
        System.out.println("做完了第 3 轮（= 顶点数）距离仍然在变小，negativeCycle = " + stuck.negativeCycle() + "：存在负环，最短路不存在");
        // -> 输出: 做完了第 3 轮（= 顶点数）距离仍然在变小，negativeCycle = true：存在负环，最短路不存在
    }

    // ---------------------------------------------------------------- 3. Floyd-Warshall

    /** Floyd-Warshall：依次允许“经过顶点 k”作中转，看 i → k → j 是否比已知的 i → j 更短。k 必须是最外层循环。
     *  [复杂度] O(V³) 时间，O(V²) 空间。允许负权（不能有负环）；跑完后 dist[i][i] < 0 就说明 i 在负环上。 */
    static int[][] floydWarshall(int[][] weight) {   // weight[i][j]：i → j 的边权，没有边就是 INF
        int n = weight.length;
        int[][] dist = new int[n][];
        for (int i = 0; i < n; i++) dist[i] = weight[i].clone();
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    // [避坑] 先确认 i → k 和 k → j 都真的存在：否则 INF 加上一个负权会“变小”，凭空造出一条不存在的路。
                    if (dist[i][k] < INF && dist[k][j] < INF && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }
        return dist;
    }

    static void demoFloyd() {
        int[][] edges = {{0, 1, 2}, {1, 2, 2}, {0, 3, 5}, {3, 2, -4}};
        int[][] weight = new int[4][4];
        for (int[] row : weight) Arrays.fill(row, INF);
        for (int[] e : edges) weight[e[0]][e[1]] = e[2];
        for (int i = 0; i < 4; i++) weight[i][i] = 0;
        System.out.println("Floyd-Warshall：上面那个带负权的图，所有起点到所有终点的最短距离（每一行是一个起点）：");
        // -> 输出: Floyd-Warshall：上面那个带负权的图，所有起点到所有终点的最短距离（每一行是一个起点）：
        for (int[] row : floydWarshall(weight)) {
            System.out.println("  " + show(row));
            // -> 输出:   [0, 2, 1, 5]
            // -> 输出:   [∞, 0, 2, ∞]
            // -> 输出:   [∞, ∞, 0, ∞]
            // -> 输出:   [∞, ∞, -4, 0]
        }
        String[][] rows = {{"算法", "时间", "负权边", "负环", "适合的场景"},
                {"Dijkstra", "O((V + E) log V)", "不允许", "检测不了", "非负权图的单源最短路，最常用"},
                {"Bellman-Ford", "O(V·E)", "允许", "能检测", "有负权边，或要判断有没有负环"},
                {"Floyd-Warshall", "O(V^3)", "允许", "能检测", "顶点很少（几百个以内）时的多源最短路"}};
        for (String[] row : rows) {
            System.out.println(pad(row[0], 15) + pad(row[1], 18) + pad(row[2], 9) + pad(row[3], 10) + row[4]);
            // -> 输出: 算法           时间              负权边   负环      适合的场景
            // -> 输出: Dijkstra       O((V + E) log V)  不允许   检测不了  非负权图的单源最短路，最常用
            // -> 输出: Bellman-Ford   O(V·E)            允许     能检测    有负权边，或要判断有没有负环
            // -> 输出: Floyd-Warshall O(V^3)            允许     能检测    顶点很少（几百个以内）时的多源最短路
        }
    }

    // ---------------------------------------------------------------- 4. 并查集

    /** 并查集：parent[i] 是 i 的父节点，根节点的父节点是它自己。每个集合用它的根代表。 */
    static class UnionFind {
        final int[] parent, rank;   // rank：以根为参考的“树高上界”
        int count;                  // 还剩多少个集合

        UnionFind(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
            count = n;
        }

        /** 找 x 所在集合的根；沿途经过的节点顺手直接挂到根上（路径压缩）。 [复杂度] 均摊接近 O(1) */
        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }

        /** 合并两个集合：把矮的树接到高的树下面（按秩合并），树才不会越长越深。已在一个集合返回 false。
         *  [复杂度] 两次 find，均摊接近 O(1) */
        boolean union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return false;
            if (rank[ra] < rank[rb]) {   // 保证 ra 是较高的那棵树的根
                int t = ra;
                ra = rb;
                rb = t;
            }
            parent[rb] = ra;
            if (rank[ra] == rank[rb]) rank[ra]++;
            count--;
            return true;
        }

        int count() {
            return count;
        }
    }

    /** 把并查集里以 v 为根的树按缩进打印出来：孩子比父亲多缩进两个空格。 */
    static void printTree(UnionFind uf, int v, String indent, StringBuilder out) {
        out.append(indent).append(v).append('\n');
        for (int c = 0; c < uf.parent.length; c++) {
            if (c != v && uf.parent[c] == v) printTree(uf, c, indent + "  ", out);
        }
    }

    static void demoUnionFind() {
        UnionFind uf = new UnionFind(6);
        for (int[] p : new int[][]{{0, 1}, {2, 3}, {1, 3}, {4, 5}, {5, 0}}) {
            boolean merged = uf.union(p[0], p[1]);
            System.out.println("union(" + p[0] + ", " + p[1] + ") 返回 " + merged + "：parent = " + Arrays.toString(uf.parent)
                    + "，rank = " + Arrays.toString(uf.rank) + "，还剩 " + uf.count() + " 个集合");
            // -> 输出: union(0, 1) 返回 true：parent = [0, 0, 2, 3, 4, 5]，rank = [1, 0, 0, 0, 0, 0]，还剩 5 个集合
            // -> 输出: union(2, 3) 返回 true：parent = [0, 0, 2, 2, 4, 5]，rank = [1, 0, 1, 0, 0, 0]，还剩 4 个集合
            // -> 输出: union(1, 3) 返回 true：parent = [0, 0, 0, 2, 4, 5]，rank = [2, 0, 1, 0, 0, 0]，还剩 3 个集合
            // -> 输出: union(4, 5) 返回 true：parent = [0, 0, 0, 2, 4, 4]，rank = [2, 0, 1, 0, 1, 0]，还剩 2 个集合
            // -> 输出: union(5, 0) 返回 true：parent = [0, 0, 0, 2, 0, 4]，rank = [2, 0, 1, 0, 1, 0]，还剩 1 个集合
        }
        // [原理] union(5, 0)：5 所在的树（根 4，秩 1）比 0 所在的树（根 0，秩 2）矮，所以把 4 挂到 0 下面，而不是反过来。
        System.out.println("合并完之后的树（孩子比父亲多缩进两个空格）：");
        // -> 输出: 合并完之后的树（孩子比父亲多缩进两个空格）：
        var tree = new StringBuilder();
        printTree(uf, 0, "", tree);
        System.out.print(tree);
        // -> 输出: 0
        // -> 输出:   1
        // -> 输出:   2
        // -> 输出:     3
        // -> 输出:   4
        // -> 输出:     5
        System.out.println("find(5) = " + uf.find(5) + "，之后 parent = " + Arrays.toString(uf.parent) + "：5 原来挂在 4 下面，现在直接挂到了根 0 上");
        // -> 输出: find(5) = 0，之后 parent = [0, 0, 0, 2, 0, 0]：5 原来挂在 4 下面，现在直接挂到了根 0 上
        System.out.println("再 union(3, 0) 返回 " + uf.union(3, 0) + "：3 和 0 早已在同一个集合里");
        // -> 输出: 再 union(3, 0) 返回 false：3 和 0 早已在同一个集合里
    }

    // ---------------------------------------------------------------- 5. Kruskal

    /** Kruskal 最小生成树：边按权重从小到大排序，依次尝试：两端还不连通就选这条边并合并，已经连通就跳过（选了会成环）。
     *  [复杂度] O(E log E) 时间（排序占大头，并查集的操作均摊接近 O(1)），O(V + E) 空间。 */
    static int kruskal(int n, int[][] edges, StringBuilder trace) {
        int[][] sorted = edges.clone();
        Arrays.sort(sorted, Comparator.comparingInt(e -> e[2]));
        UnionFind uf = new UnionFind(n);
        int total = 0;
        for (int[] e : sorted) {
            if (uf.union(e[0], e[1])) {
                total += e[2];
                if (trace != null) trace.append("选边 ").append(e[0]).append("-").append(e[1]).append("（权 ").append(e[2]).append("），累计 ").append(total).append('\n');
            } else if (trace != null) {
                trace.append("跳过 ").append(e[0]).append("-").append(e[1]).append("（两端已连通，选了会成环）\n");
            }
        }
        return total;
    }

    static void demoKruskal() {
        int[][] edges = {{0, 1, 4}, {0, 2, 3}, {1, 2, 5}, {1, 3, 2}, {2, 3, 7}, {3, 4, 2}, {2, 4, 1}, {1, 4, 3}};
        System.out.println("5 个顶点的带权无向图（每条边是 {u, v, weight}）：" + Arrays.deepToString(edges) + "，按权重从小到大尝试：");
        // -> 输出: 5 个顶点的带权无向图（每条边是 {u, v, weight}）：[[0, 1, 4], [0, 2, 3], [1, 2, 5], [1, 3, 2], [2, 3, 7], [3, 4, 2], [2, 4, 1], [1, 4, 3]]，按权重从小到大尝试：
        var trace = new StringBuilder();
        int total = kruskal(5, edges, trace);
        System.out.print(trace);
        // -> 输出: 选边 2-4（权 1），累计 1
        // -> 输出: 选边 1-3（权 2），累计 3
        // -> 输出: 选边 3-4（权 2），累计 5
        // -> 输出: 选边 0-2（权 3），累计 8
        // -> 输出: 跳过 1-4（两端已连通，选了会成环）
        // -> 输出: 跳过 0-1（两端已连通，选了会成环）
        // -> 输出: 跳过 1-2（两端已连通，选了会成环）
        // -> 输出: 跳过 2-3（两端已连通，选了会成环）
        System.out.println("选出 4 条边（= 顶点数 - 1），最小总费用 " + total);
        // -> 输出: 选出 4 条边（= 顶点数 - 1），最小总费用 8
        // [对比] Prim 是另一种最小生成树算法：从一个顶点出发，每次用最小堆选出“一端已选、一端未选”的最小边。
        //        总费用一定与 Kruskal 相同（最小生成树的总权值是唯一的），只是选出的边可能不同。
        System.out.println("Prim：从一个顶点出发不断“长出”最小的一条跨边，适合稠密图；总费用同样是 " + total);
        // -> 输出: Prim：从一个顶点出发不断“长出”最小的一条跨边，适合稠密图；总费用同样是 8
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     * 1. Dijkstra：每次确定当前距离最小的顶点，用小顶堆（PriorityQueue<int[]>），O((V + E) log V)；边权必须非负。
     * 2. 有负权用 Bellman-Ford（O(V·E)，做 n 轮还能变短就有负环）；要多源就上 Floyd-Warshall（O(V³)）。
     * 3. 堆优化 Dijkstra 里同一个顶点可能入堆多次：出堆时发现已经确定过就跳过。
     * 4. 并查集：find 带路径压缩、union 按秩合并，单次均摊接近 O(1)。
     * 5. Kruskal = 边排序 + 并查集；Prim 适合稠密图，两者总费用相同。
     * 6. 下一课：15_trie_string_matching（Trie 与字符串匹配）。
     */
}
