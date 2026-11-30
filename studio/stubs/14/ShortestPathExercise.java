// [练习 14] 最短路径与并查集：并查集、堆优化 Dijkstra、网络延迟、连接所有点的最小费用
// 约定：带权图的邻接表类型是 java.util.List<java.util.List<Edge>>，graph.get(u) 是从 u 出发的所有边，
//      顶点编号是 0 到 graph.size() - 1。Edge 类与 buildGraph 已给出，不要改。
// 要求：
//   1. 嵌套类 UnionFind：管理 n 个元素（编号 0 到 n - 1）所属的集合。
//      - UnionFind(int n)：初始时每个元素自成一个集合，count() 为 n。
//      - int find(int x)：返回 x 所在集合的代表元（根）。同一个集合里的元素 find 的结果相同，不同集合一定不同。
//        必须做路径压缩。
//      - boolean union(int a, int b)：合并 a、b 所在的两个集合并返回 true；如果它们已经在同一个集合里，什么都不做并返回 false。
//        必须按秩合并（或按集合大小合并），不能固定把一边的根挂到另一边。
//      - int count()：返回当前集合的个数。
//      - 单次 find / union 的均摊时间要接近 O(1)：判题会把 20 万个元素连成一条链再反复查询，O(n) 的 find 会跑到超时。
//   2. int[] dijkstra(graph, src)：边权非负（可以是 0）的图。返回长度等于顶点数的数组，第 v 项是 src 到 v 的最短距离；
//      src 到不了的顶点记为 -1，dijkstra(graph, src)[src] = 0。
//      必须用优先队列（小顶堆），时间 O((V + E) log V)，不能每个顶点都线性扫描一遍找最小值（O(V^2)）。
//   3. int networkDelayTime(int[][] times, int n, int k)：LeetCode 743。顶点编号 1 到 n，times[i] = {u, v, w} 表示
//      信号从 u 传到 v 需要 w 时间（有向边）。信号从顶点 k 发出，返回所有 n 个顶点都收到信号的最短时间；
//      有顶点收不到时返回 -1。可能有重复的边（相当于取小的那条）和自环。n = 1 且没有边时返回 0。
//   4. int minCostConnectPoints(int[][] points)：LeetCode 1584。points[i] = {x, y} 是平面上一个点的整数坐标，
//      连接两点 i、j 的费用是曼哈顿距离 |xi - xj| + |yi - yj|。返回连接所有点的最小总费用（最小生成树）。
//      只有一个点时返回 0；允许出现重合的点（费用为 0）。点的个数不超过 1000，答案在 int 范围内。
// 提示：
//   - 第 1 题：parent[i] 是 i 的父节点，根的父节点是它自己；find 沿途把经过的节点直接挂到根上（路径压缩）；
//     union 先比较两棵树的秩，矮的挂到高的下面，只有秩相同才让根的秩加 1（按秩合并）。
//   - 第 2 题：dist 全部设成“无穷大”（用 Integer.MAX_VALUE / 2，两个相加也不会溢出），dist[src] = 0，把 {src, 0} 放进堆。
//     每次弹出距离最小的 {v, d}：v 已经确定过就跳过（堆里留着的是过期记录）；否则标记确定，
//     再用 v 的每条边更新邻居，邻居的距离变小就把它 {邻居, 新距离} 入堆。最后把到不了的顶点改成 -1。
//   - 第 3 题：顶点编号从 1 开始，建一个 n + 1 个顶点的邻接表（0 号顶点空着），直接调用第 2 题的 dijkstra；
//     答案是 1 到 n 号顶点距离的最大值，其中出现 -1 就返回 -1。
//   - 第 4 题：任意两点之间都有一条边，全部算出来按费用升序排序，然后跑 Kruskal：
//     两端不连通就选这条边并合并，选够“点数 - 1”条就可以停。
//   - 判题测试在 ShortestPathExerciseTest.java（只读，不要修改）：./jw test 14
public class ShortestPathExercise {

    /** 带权有向边（已给出，不要改）：从邻接表的下标顶点指向 to，权重是 weight。 */
    public static class Edge {
        public final int to;
        public final int weight;

        public Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    /** 已给出，不要改：edges[i] = {from, to, weight} 表示一条从 from 指向 to 的有向边，转成邻接表。 */
    public static java.util.List<java.util.List<Edge>> buildGraph(int n, int[][] edges) {
        java.util.List<java.util.List<Edge>> graph = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) graph.add(new java.util.ArrayList<>());
        for (int[] e : edges) graph.get(e[0]).add(new Edge(e[1], e[2]));
        return graph;
    }

    /** 要求 1：并查集。字段自己声明（例如 parent、rank 和记录集合个数的 count）。 */
    public static class UnionFind {

        public UnionFind(int n) {
            // TODO: 请补全实现
        }

        /** 返回 x 所在集合的根（要做路径压缩） */
        public int find(int x) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 14-1: find");
        }

        /** 合并两个集合（按秩合并）；已经在同一个集合返回 false */
        public boolean union(int a, int b) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 14-1: union");
        }

        /** 当前的集合个数 */
        public int count() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 14-1: count");
        }
    }

    /** 要求 2：堆优化的 Dijkstra，src 到各顶点的最短距离，不可达为 -1 */
    public static int[] dijkstra(java.util.List<java.util.List<Edge>> graph, int src) {
        // TODO: 请补全实现
        return new int[graph.size()];
    }

    /** 要求 3：LeetCode 743，信号从 k 发出，全部顶点收到所需的最短时间；收不全返回 -1 */
    public static int networkDelayTime(int[][] times, int n, int k) {
        // TODO: 请补全实现
        return -1;
    }

    /** 要求 4：LeetCode 1584，连接所有点的最小总费用（曼哈顿距离，最小生成树） */
    public static int minCostConnectPoints(int[][] points) {
        // TODO: 请补全实现
        return 0;
    }
}
