// ============================================================================
// 第 13 课：图的表示与遍历 —— 拓扑排序
// ============================================================================
// 学习目标：
//   1. 分清顶点、边、度、有向 / 无向、稀疏 / 稠密，会写出邻接表与邻接矩阵
//   2. 用队列做 BFS 逐层访问并求无权图的最短路径；用递归和显式栈两种方式写 DFS
//   3. 会求连通分量，在网格上用原地标记代替 visited 数组
//   4. 写出 Kahn 拓扑排序与 DFS 后序逆序，并用“排出的顶点不足 n 个”检测有向环
//
// 运行方式：
//   ./jw run 13          （等价于 java -ea lessons/13_graph_traversal/GraphDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class GraphDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. 术语：顶点、边、度、有向与无向 ===");
        // -> 输出: === 1. 术语：顶点、边、度、有向与无向 ===
        demoTerms();

        System.out.println("\n=== 2. 存储：邻接表与邻接矩阵 ===");
        // -> 输出: === 2. 存储：邻接表与邻接矩阵 ===
        demoStorage();

        System.out.println("\n=== 3. BFS：队列、逐层访问、无权图最短路径 ===");
        // -> 输出: === 3. BFS：队列、逐层访问、无权图最短路径 ===
        demoBfs();

        System.out.println("\n=== 4. DFS：递归与显式栈 ===");
        // -> 输出: === 4. DFS：递归与显式栈 ===
        demoDfs();

        System.out.println("\n=== 5. 连通分量与网格上的岛屿 ===");
        // -> 输出: === 5. 连通分量与网格上的岛屿 ===
        demoComponents();

        System.out.println("\n=== 6. 拓扑排序：Kahn 与 DFS 后序 ===");
        // -> 输出: === 6. 拓扑排序：Kahn 与 DFS 后序 ===
        demoTopoSort();
    }

    // ---------------------------------------------------------------- 0. 建图

    /** 贯穿全课的例子：7 个顶点、6 条边的无向图，顶点 6 是孤立点。 */
    static final int N = 7;
    static final int[][] EDGES = {{0, 1}, {0, 2}, {1, 3}, {3, 4}, {2, 5}, {4, 5}};

    /** 邻接表：graph.get(u) 是 u 的邻居列表。directed 为 false（无向图）时每条边 {u, v} 存两次。
     *  每个顶点的邻居都排好序，之后的遍历顺序才可复现。 [复杂度] O(V + E) 时间与空间（不含排序） */
    static List<List<Integer>> buildGraph(int n, int[][] edges, boolean directed) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < n; i++) graph.add(new ArrayList<>());
        for (int[] e : edges) {
            graph.get(e[0]).add(e[1]);
            if (!directed) graph.get(e[1]).add(e[0]);
        }
        for (List<Integer> neighbors : graph) Collections.sort(neighbors);
        return graph;
    }

    /** 按显示宽度左对齐（中文算 2 列），表头和数据行用同一个方法拼，列才对得齐。 */
    static String pad(String text, int width) {
        int used = 0;
        for (int i = 0; i < text.length(); i++) used += text.charAt(i) > 0x2e7f ? 2 : 1;
        return text + " ".repeat(Math.max(0, width - used));
    }

    // ---------------------------------------------------------------- 1. 术语

    static void demoTerms() {
        List<List<Integer>> graph = buildGraph(N, EDGES, false);
        int degreeSum = 0;
        for (List<Integer> neighbors : graph) degreeSum += neighbors.size();
        System.out.println("无向图：" + N + " 个顶点（编号 0 到 " + (N - 1) + "）、" + EDGES.length + " 条边；顶点 5 的度是 " + graph.get(5).size()
                + "，所有顶点的度之和 " + degreeSum + " = 2 × " + EDGES.length + "（每条边给两端各贡献 1 个度）");
        // -> 输出: 无向图：7 个顶点（编号 0 到 6）、6 条边；顶点 5 的度是 2，所有顶点的度之和 12 = 2 × 6（每条边给两端各贡献 1 个度）
        // [原理] 边数远小于上限的叫稀疏图，接近上限的叫稠密图；有向图的度分成入度（指向它的边）和出度（它指向别人的边）。
        System.out.println("7 个顶点的无向图最多有 " + N + " × " + (N - 1) + " / 2 = " + N * (N - 1) / 2 + " 条边，这里只有 " + EDGES.length
                + " 条，是稀疏图；边带权重的图叫带权图（第 14 课）");
        // -> 输出: 7 个顶点的无向图最多有 7 × 6 / 2 = 21 条边，这里只有 6 条，是稀疏图；边带权重的图叫带权图（第 14 课）
    }

    // ---------------------------------------------------------------- 2. 存储

    static void demoStorage() {
        List<List<Integer>> graph = buildGraph(N, EDGES, false);
        System.out.println("邻接表 List<List<Integer>>：下标是顶点，内容是它的邻居（已排序）");
        // -> 输出: 邻接表 List<List<Integer>>：下标是顶点，内容是它的邻居（已排序）
        for (int v = 0; v < graph.size(); v++) {
            System.out.println("  " + v + ": " + graph.get(v));
            // -> 输出:   0: [1, 2]
            // -> 输出:   1: [0, 3]
            // -> 输出:   2: [0, 5]
            // -> 输出:   3: [1, 4]
            // -> 输出:   4: [3, 5]
            // -> 输出:   5: [2, 4]
            // -> 输出:   6: []
        }
        int[][] matrix = new int[N][N];
        for (int[] e : EDGES) matrix[e[0]][e[1]] = matrix[e[1]][e[0]] = 1;
        System.out.println("邻接矩阵 matrix[u][v]：" + N + " × " + N + " = " + N * N + " 个格子，只有 " + 2 * EDGES.length + " 个是 1");
        // -> 输出: 邻接矩阵 matrix[u][v]：7 × 7 = 49 个格子，只有 12 个是 1
        System.out.println("    | 0 1 2 3 4 5 6");
        // -> 输出:     | 0 1 2 3 4 5 6
        for (int u = 0; u < N; u++) {
            StringBuilder row = new StringBuilder("  " + u + " |");
            for (int v = 0; v < N; v++) row.append(' ').append(matrix[u][v]).append(' ');
            System.out.println(row);
            // -> 输出:   0 | 0  1  1  0  0  0  0
            // -> 输出:   1 | 1  0  0  1  0  0  0
            // -> 输出:   2 | 1  0  0  0  0  1  0
            // -> 输出:   3 | 0  1  0  0  1  0  0
            // -> 输出:   4 | 0  0  0  1  0  1  0
            // -> 输出:   5 | 0  0  1  0  1  0  0
            // -> 输出:   6 | 0  0  0  0  0  0  0
        }
        // [对比] 邻接矩阵查边 O(1)、但要花 O(V²) 空间，遍历一个顶点的邻居得扫完一整行；
        //        邻接表只存真实存在的边，遍历邻居只看真正的邻居，所以绝大多数图算法默认用邻接表。
        String[][] rows = {{"", "空间", "查一条边", "遍历邻居", "适合的场景"},
                {"邻接表", "O(V + E)", "O(度)", "O(度)", "稀疏图；图算法的默认选择"},
                {"邻接矩阵", "O(V^2)", "O(1)", "O(V)", "稠密图，或要频繁判断两点是否相邻"}};
        for (String[] row : rows) {
            System.out.println(pad(row[0], 10) + pad(row[1], 10) + pad(row[2], 12) + pad(row[3], 12) + row[4]);
            // -> 输出:           空间      查一条边    遍历邻居    适合的场景
            // -> 输出: 邻接表    O(V + E)  O(度)       O(度)       稀疏图；图算法的默认选择
            // -> 输出: 邻接矩阵  O(V^2)    O(1)        O(V)        稠密图，或要频繁判断两点是否相邻
        }
    }

    // ---------------------------------------------------------------- 3. BFS

    /** 按层 BFS：queue.size() 就是当前这一层的顶点个数，弹完这一层再处理下一层。
     *  dist 初始化为 -1，既是“到 start 的最短边数”也兼作 visited。 [复杂度] O(V + E) 时间，O(V) 额外空间 */
    static void bfsByLayer(List<List<Integer>> graph, int start, int[] dist) {
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        dist[start] = 0;
        queue.offer(start);
        while (!queue.isEmpty()) {
            List<Integer> layer = new ArrayList<>();
            for (int i = 0, size = queue.size(); i < size; i++) {
                int v = queue.poll();
                layer.add(v);
                for (int next : graph.get(v)) {
                    // [避坑] 第一次到达就记下距离并在“入队时”标记：之后再遇到只会更远；
                    //        如果等到出队时才标记，同一个顶点会被重复入队。
                    if (dist[next] == -1) {
                        dist[next] = dist[v] + 1;
                        queue.offer(next);
                    }
                }
            }
            System.out.println("第 " + dist[layer.get(0)] + " 层：" + layer);
            // -> 输出: 第 0 层：[0]
            // -> 输出: 第 1 层：[1, 2]
            // -> 输出: 第 2 层：[3, 5]
            // -> 输出: 第 3 层：[4]
        }
    }

    static void demoBfs() {
        int[] dist = new int[N];
        Arrays.fill(dist, -1);
        System.out.println("从顶点 0 出发做 BFS（邻居按升序入队），按层出队：");
        // -> 输出: 从顶点 0 出发做 BFS（邻居按升序入队），按层出队：
        bfsByLayer(buildGraph(N, EDGES, false), 0, dist);
        System.out.println("0 到各顶点的最短边数：" + Arrays.toString(dist) + "（-1 表示不可达）");
        // -> 输出: 0 到各顶点的最短边数：[0, 1, 1, 2, 3, 2, -1]（-1 表示不可达）
        // [原理] 队列保证先处理距离近的顶点，所以第一次到达某个顶点时走的一定是最短路径（边数最少）。
        //        只适用于无权图或每条边权重相同的图；权重不同要用第 14 课的 Dijkstra。
    }

    // ---------------------------------------------------------------- 4. DFS

    /** 递归 DFS：先访问自己，再按邻接表的顺序依次深入每个还没访问的邻居。
     *  [复杂度] O(V + E) 时间；O(V) 额外空间（visited + 递归调用栈，最深为顶点数） */
    static void dfsRecursive(List<List<Integer>> graph, int v, boolean[] visited, List<Integer> order) {
        visited[v] = true;
        order.add(v);
        for (int next : graph.get(v)) {
            if (!visited[next]) dfsRecursive(graph, next, visited, order);
        }
    }

    /** 显式栈的迭代 DFS：出栈时才访问。邻居按“倒序”压栈，编号最小的就最先出栈，访问顺序与递归版完全一致。
     *  [复杂度] O(V + E) 时间；O(V) 额外空间 */
    static List<Integer> dfsIterative(List<List<Integer>> graph, int start) {
        List<Integer> order = new ArrayList<>();
        boolean[] visited = new boolean[graph.size()];
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            int v = stack.pop();
            if (visited[v]) continue;   // 同一个顶点可能被压栈多次，第二次出栈直接跳过
            visited[v] = true;
            order.add(v);
            List<Integer> neighbors = graph.get(v);
            for (int i = neighbors.size() - 1; i >= 0; i--) {
                if (!visited[neighbors.get(i)]) stack.push(neighbors.get(i));
            }
        }
        return order;
    }

    static void demoDfs() {
        List<List<Integer>> graph = buildGraph(N, EDGES, false);
        List<Integer> recursive = new ArrayList<>();
        dfsRecursive(graph, 0, new boolean[N], recursive);
        System.out.println("递归 DFS：" + recursive);
        // -> 输出: 递归 DFS：[0, 1, 3, 4, 5, 2]
        System.out.println("显式栈 DFS：" + dfsIterative(graph, 0) + "  ← 邻居倒序压栈，顺序与递归版一致");
        // -> 输出: 显式栈 DFS：[0, 1, 3, 4, 5, 2]  ← 邻居倒序压栈，顺序与递归版一致
        // [注意] DFS 的访问顺序取决于邻接表里邻居的顺序：同一个图换一种存法就是另一个序列（BFS 也一样）。
        //        算法的正确性不依赖这个顺序，但要在输出里比较结果，就必须先约定顺序（本课统一升序）。
        for (List<Integer> neighbors : graph) neighbors.sort(Comparator.reverseOrder());
        List<Integer> descending = new ArrayList<>();
        dfsRecursive(graph, 0, new boolean[N], descending);
        System.out.println("同一个图，邻居改成降序处理：" + descending);
        // -> 输出: 同一个图，邻居改成降序处理：[0, 2, 5, 4, 3, 1]
    }

    // ---------------------------------------------------------------- 5. 连通分量与岛屿

    /** 连通分量：依次检查每个顶点，还没访问过就从它出发做一次遍历，走到的所有顶点就是一个分量。
     *  [复杂度] O(V + E) 时间，O(V) 额外空间 */
    static List<List<Integer>> components(List<List<Integer>> graph) {
        List<List<Integer>> result = new ArrayList<>();
        boolean[] visited = new boolean[graph.size()];
        for (int v = 0; v < graph.size(); v++) {
            if (visited[v]) continue;
            List<Integer> component = new ArrayList<>();
            dfsRecursive(graph, v, visited, component);
            result.add(component);
        }
        return result;
    }

    /** 把 (r, c) 所在的整座岛“淹没”：访问过的陆地原地改成 '0'，代替 visited 数组。
     *  [复杂度] O(行 × 列) 时间；额外空间是递归栈，最坏 O(行 × 列) */
    static void sink(char[][] grid, int r, int c) {
        if (r < 0 || r >= grid.length || c < 0 || c >= grid[0].length || grid[r][c] == '0') return;
        grid[r][c] = '0';   // 先标记再递归，否则会在相邻的两块陆地之间来回跳
        sink(grid, r - 1, c);
        sink(grid, r + 1, c);
        sink(grid, r, c - 1);
        sink(grid, r, c + 1);
    }

    /** 岛屿数量：每遇到一块还没访问过的陆地，数量加一，并把整座岛淹掉。 [复杂度] O(行 × 列) 时间 */
    static int numIslands(char[][] grid) {
        int count = 0;
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[0].length; c++) {
                if (grid[r][c] == '1') {
                    count++;
                    sink(grid, r, c);
                }
            }
        }
        return count;
    }

    static void demoComponents() {
        List<List<Integer>> parts = components(buildGraph(N, EDGES, false));
        System.out.println("连通分量：" + parts + "，共 " + parts.size() + " 个（顶点 6 是孤立的）");
        // -> 输出: 连通分量：[[0, 1, 3, 4, 5, 2], [6]]，共 2 个（顶点 6 是孤立的）
        char[][] grid = {"11000".toCharArray(), "11000".toCharArray(), "00100".toCharArray(), "00011".toCharArray()};
        System.out.println("网格（1 是陆地，0 是水），上下左右相连算同一座岛：");
        // -> 输出: 网格（1 是陆地，0 是水），上下左右相连算同一座岛：
        for (char[] row : grid) {
            System.out.println("  " + new String(row));
            // -> 输出:   11000
            // -> 输出:   11000
            // -> 输出:   00100
            // -> 输出:   00011
        }
        int islands = numIslands(grid);
        System.out.println("岛屿数量：" + islands);
        // -> 输出: 岛屿数量：3
        System.out.println("数完之后网格变成 " + Arrays.stream(grid).map(String::new).toList() + "：没有另开 visited 数组");
        // -> 输出: 数完之后网格变成 [00000, 00000, 00000, 00000]：没有另开 visited 数组
        // [注意] 网格很大时递归可能很深（一条蛇形的岛能绕满整个网格），可能抛 StackOverflowError；
        //        那就把 sink 改成显式栈，或者用队列做 BFS（第 07 课讲过递归深度）。
    }

    // ---------------------------------------------------------------- 6. 拓扑排序

    /** Kahn 拓扑排序：不断“摘掉”入度为 0 的顶点（没有前置依赖，可以直接做），并把它指出的边一起删掉。
     *  这里用最小堆当候选队列：同时有多个可摘的顶点时先摘编号最小的，结果可复现。
     *  [复杂度] O((V + E) log V) 时间（换成普通队列是 O(V + E)），O(V) 额外空间 */
    static List<Integer> topoKahn(List<List<Integer>> graph) {
        int n = graph.size();
        int[] indegree = new int[n];
        for (List<Integer> neighbors : graph) {
            for (int to : neighbors) indegree[to]++;
        }
        PriorityQueue<Integer> ready = new PriorityQueue<>();
        for (int v = 0; v < n; v++) {
            if (indegree[v] == 0) ready.offer(v);
        }
        List<Integer> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            int v = ready.poll();
            order.add(v);
            for (int to : graph.get(v)) {
                if (--indegree[to] == 0) ready.offer(to);   // 最后一个前置做完了，它也可以开始了
            }
        }
        return order;   // 图里有环时，环上的顶点入度永远降不到 0，order.size() 会小于 n
    }

    /** DFS 求拓扑序：把每个顶点“离开时”记下来（后序），再整体倒过来。
     *  [原理] 顶点 v 离开时，它能到达的顶点都已经离开，所以 v 在后序里一定排在它们后面，倒过来就在前面。
     *  state：0 没访问，1 访问中（还在当前的递归路径上），2 已完成。遇到“访问中”的顶点就说明有环。
     *  [复杂度] O(V + E) 时间，O(V) 额外空间 */
    static List<Integer> topoByDfs(List<List<Integer>> graph) {
        List<Integer> order = new ArrayList<>();
        boolean[] hasCycle = {false};
        int[] state = new int[graph.size()];
        for (int v = 0; v < graph.size(); v++) {
            if (state[v] == 0) dfsPost(graph, v, state, order, hasCycle);
        }
        if (hasCycle[0]) return List.of();
        Collections.reverse(order);
        return order;
    }

    static void dfsPost(List<List<Integer>> graph, int v, int[] state, List<Integer> order, boolean[] hasCycle) {
        state[v] = 1;
        for (int next : graph.get(v)) {
            if (state[next] == 1) hasCycle[0] = true;
            else if (state[next] == 0) dfsPost(graph, next, state, order, hasCycle);
        }
        state[v] = 2;
        order.add(v);   // 后序：所有邻居处理完离开时才记录
    }

    static void demoTopoSort() {
        // 边 {a, b} 表示“先修 a 才能修 b”：有向图里只存 a → b
        List<List<Integer>> dag = buildGraph(5, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}}, true);
        System.out.println("Kahn（入度数组 + 最小堆）：" + topoKahn(dag));
        // -> 输出: Kahn（入度数组 + 最小堆）：[0, 1, 2, 3, 4]
        System.out.println("DFS 后序的逆序：" + topoByDfs(dag) + "  ← 拓扑序不唯一，两种都合法");
        // -> 输出: DFS 后序的逆序：[0, 2, 1, 3, 4]  ← 拓扑序不唯一，两种都合法
        List<List<Integer>> cyclic = buildGraph(5, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}, {4, 2}}, true);
        List<Integer> order = topoKahn(cyclic);
        System.out.println("加上边 4 → 2（形成环 2 → 3 → 4 → 2）：Kahn 只排出 " + order + "，长度 " + order.size()
                + " < 5，说明有向图里有环");
        // -> 输出: 加上边 4 → 2（形成环 2 → 3 → 4 → 2）：Kahn 只排出 [0, 1]，长度 2 < 5，说明有向图里有环
        System.out.println("DFS 版：" + topoByDfs(cyclic) + "  ← 靠“访问中”状态发现环，返回空列表");
        // -> 输出: DFS 版：[]  ← 靠“访问中”状态发现环，返回空列表
        // [最佳实践] 判环用“排序结果长度 < n”最省事；拓扑排序本身也是很多题的第一步（任务调度、编译依赖）。
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     * 1. 图 = 顶点 + 边；邻接表 O(V + E) 空间、遍历邻居 O(度)，邻接矩阵 O(V²) 空间、查边 O(1)。
     * 2. BFS 用队列，按层扩展，无权图第一次到达就是最短路径；O(V + E)。
     * 3. DFS 用递归或显式栈，一条路走到底再回头；O(V + E)，顺序取决于邻接表里邻居的顺序。
     * 4. 遍历前先把邻居排序，输出才可复现；连通分量 = 对每个没访问的顶点各做一次遍历。
     * 5. 拓扑排序只对有向无环图成立：Kahn（入度数组 + 队列）或 DFS 后序逆序；排出的顶点不足 n 个就有环。
     * 6. 下一课：14_shortest_path_union_find（带权图的最短路径：Dijkstra、Bellman-Ford、Floyd，以及并查集与 Kruskal）。
     */
}
