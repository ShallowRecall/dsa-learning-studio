// [练习 13] 图的遍历：BFS、DFS、连通分量、拓扑排序、岛屿数量
// 约定：邻接表的类型是 java.util.List<java.util.List<Integer>> graph，graph.get(u) 是顶点 u 的邻居列表，
//      顶点编号是 0 到 graph.size() - 1。邻居列表里的顺序不保证有序（判题会故意打乱），
//      所以做 BFS / DFS 之前必须先把每个顶点的邻居排序，结果才可复现。
// 要求：
//   1. bfs(graph, start)：从 start 出发做广度优先搜索，返回访问顶点的编号序列（java.util.List<Integer>）。
//      同一层里按顶点编号升序访问；从 start 出发到不了的顶点不出现。start 保证是合法的顶点编号。
//   2. dfs(graph, start)：返回与“递归 DFS”相同的访问序列——先访问自己，再按编号升序依次深入每个还没访问过的邻居，
//      一条路走到底再回头；到不了的顶点不出现。必须用显式栈（例如 ArrayDeque）迭代实现，不能递归
//      （判题有一张 20 万个顶点连成一条链的图，递归会 StackOverflowError）。
//   3. countComponents(n, edges)：n 个顶点（编号 0 到 n - 1）的无向图，edges[i] = {u, v} 表示一条无向边。
//      返回连通分量的个数。可能有重复边和自环（{v, v}）；n 为 0 时返回 0。
//   4. topoSort(n, edges)：n 个顶点的有向图，edges[i] = {from, to} 表示一条从 from 指向 to 的边。
//      用 Kahn 算法返回一个拓扑序（int[]，长度为 n）。为了让结果可复现，入度为 0 的候选里总是先取编号最小的
//      （提示：java.util.PriorityQueue 就是最小堆）。图中有环（包括自环）时返回空数组 new int[0]。
//      n 为 0 时也返回空数组。
//   5. numIslands(grid)：grid 是字符二维数组，'1' 是陆地、'0' 是水，上下左右相连的陆地属于同一座岛（斜向不算）。
//      返回岛的数量。允许直接修改 grid（把访问过的陆地改成 '0'）。网格可能是空的或某一行长度为 0，此时返回 0。
//      网格最大 60 行 60 列，用递归 DFS 也不会栈溢出。
// 提示：
//   - bfs：先把邻居排好序，再用 ArrayDeque 当队列；在“入队时”就标记 visited，同一个顶点才不会重复入队。
//   - dfs：邻居按降序压栈，编号最小的就最先出栈；出栈时如果已经访问过，直接跳过。
//   - countComponents：先建邻接表，再对每个还没访问的顶点做一次 BFS 或 DFS，每做一次就是一个分量。
//   - topoSort：统计每个顶点的入度，入度为 0 的顶点放进 PriorityQueue<Integer>；
//     每取出一个顶点，就把它指向的顶点入度减 1，减到 0 的入队。结果长度小于 n 说明有环。
//   - numIslands：遍历每个格子，遇到 '1' 就计数加一，并用 DFS 或 BFS 把整座岛“淹掉”。
//   - 判题测试在 GraphExerciseTest.java（只读，不要修改）：./jw test 13
public class GraphExercise {

    /** 要求 1：BFS 访问序列（同一层按顶点编号升序；不可达顶点不出现） */
    public static java.util.List<Integer> bfs(java.util.List<java.util.List<Integer>> graph, int start) {
        // TODO: 请补全实现
        return new java.util.ArrayList<>();
    }

    /** 要求 2：显式栈的迭代 DFS，访问顺序与递归 DFS 相同 */
    public static java.util.List<Integer> dfs(java.util.List<java.util.List<Integer>> graph, int start) {
        // TODO: 请补全实现
        return new java.util.ArrayList<>();
    }

    /** 要求 3：无向图的连通分量个数 */
    public static int countComponents(int n, int[][] edges) {
        // TODO: 请补全实现
        return -1;
    }

    /** 要求 4：Kahn 拓扑排序（候选中先取编号最小）；有环返回空数组 */
    public static int[] topoSort(int n, int[][] edges) {
        // TODO: 请补全实现
        return new int[0];
    }

    /** 要求 5：岛屿数量 */
    public static int numIslands(char[][] grid) {
        // TODO: 请补全实现
        return -1;
    }
}
