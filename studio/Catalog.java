// Catalog 定义全部 18 课的清单；每一课的元数据类型见 LessonMeta.java。

import java.util.List;
import java.util.Optional;

/** 全部 18 课与 18 套练习的映射清单（严格白名单，防止路径穿越）。 */
public final class Catalog {
    static final String STAGE_1 = "阶段 1：复杂度与线性表";
    static final String STAGE_2 = "阶段 2：栈、队列与哈希";
    static final String STAGE_3 = "阶段 3：递归、排序与查找";
    static final String STAGE_4 = "阶段 4：树与堆";
    static final String STAGE_5 = "阶段 5：图与字符串";
    static final String STAGE_6 = "阶段 6：算法设计与实战";

    public static final List<LessonMeta> LESSONS = List.of(
            new LessonMeta("01", 1, STAGE_1, "01. 复杂度分析：大 O、增长阶与均摊",
                    "lessons/01_complexity_analysis", "ComplexityDemo.java", List.of(), false, true,
                    "exercises/01_complexity_analysis", "ComplexityExercise.java", "ComplexityExerciseTest.java"),
            new LessonMeta("02", 2, STAGE_1, "02. 数组与动态数组：搬移与扩容",
                    "lessons/02_array_dynamic_array", "DynamicArrayDemo.java", List.of(), false, true,
                    "exercises/02_array_dynamic_array", "DynamicArrayExercise.java", "DynamicArrayExerciseTest.java"),
            new LessonMeta("03", 3, STAGE_1, "03. 链表：指针、哨兵与快慢指针",
                    "lessons/03_linked_list", "LinkedListDemo.java", List.of(), false, false,
                    "exercises/03_linked_list", "LinkedListExercise.java", "LinkedListExerciseTest.java"),
            new LessonMeta("04", 4, STAGE_2, "04. 栈：括号匹配、求值与单调栈",
                    "lessons/04_stack", "StackDemo.java", List.of(), false, false,
                    "exercises/04_stack", "StackExercise.java", "StackExerciseTest.java"),
            new LessonMeta("05", 5, STAGE_2, "05. 队列与双端队列：环形数组",
                    "lessons/05_queue_deque", "QueueDemo.java", List.of(), false, false,
                    "exercises/05_queue_deque", "QueueExercise.java", "QueueExerciseTest.java"),
            new LessonMeta("06", 6, STAGE_2, "06. 哈希表：冲突处理与扩容",
                    "lessons/06_hash_table", "HashTableDemo.java", List.of(), false, true,
                    "exercises/06_hash_table", "HashTableExercise.java", "HashTableExerciseTest.java"),
            new LessonMeta("07", 7, STAGE_3, "07. 递归与分治：递归树与主定理",
                    "lessons/07_recursion_divide_conquer", "RecursionDemo.java", List.of(), false, false,
                    "exercises/07_recursion_divide_conquer", "RecursionExercise.java", "RecursionExerciseTest.java"),
            new LessonMeta("08", 8, STAGE_3, "08. 排序全景：从 O(n²) 到线性",
                    "lessons/08_sorting", "SortingDemo.java", List.of("SortingDemoTest.java"), true, true,
                    "exercises/08_sorting", "SortingExercise.java", "SortingExerciseTest.java"),
            new LessonMeta("09", 9, STAGE_3, "09. 二分查找：边界、旋转与二分答案",
                    "lessons/09_binary_search", "BinarySearchDemo.java", List.of(), false, true,
                    "exercises/09_binary_search", "BinarySearchExercise.java", "BinarySearchExerciseTest.java"),
            new LessonMeta("10", 10, STAGE_4, "10. 二叉树与遍历：DFS 与 BFS",
                    "lessons/10_binary_tree", "BinaryTreeDemo.java", List.of(), false, false,
                    "exercises/10_binary_tree", "BinaryTreeExercise.java", "BinaryTreeExerciseTest.java"),
            new LessonMeta("11", 11, STAGE_4, "11. 二叉搜索树与平衡之道",
                    "lessons/11_bst_balanced_tree", "BstDemo.java", List.of(), false, true,
                    "exercises/11_bst_balanced_tree", "BstExercise.java", "BstExerciseTest.java"),
            new LessonMeta("12", 12, STAGE_4, "12. 堆与优先队列：Top-K",
                    "lessons/12_heap_priority_queue", "HeapDemo.java", List.of(), false, true,
                    "exercises/12_heap_priority_queue", "HeapExercise.java", "HeapExerciseTest.java"),
            new LessonMeta("13", 13, STAGE_5, "13. 图的表示与遍历：拓扑排序",
                    "lessons/13_graph_traversal", "GraphDemo.java", List.of(), false, false,
                    "exercises/13_graph_traversal", "GraphExercise.java", "GraphExerciseTest.java"),
            new LessonMeta("14", 14, STAGE_5, "14. 最短路径与并查集",
                    "lessons/14_shortest_path_union_find", "ShortestPathDemo.java", List.of(), false, false,
                    "exercises/14_shortest_path_union_find", "ShortestPathExercise.java", "ShortestPathExerciseTest.java"),
            new LessonMeta("15", 15, STAGE_5, "15. Trie 与字符串匹配",
                    "lessons/15_trie_string_matching", "TrieDemo.java", List.of(), false, false,
                    "exercises/15_trie_string_matching", "TrieExercise.java", "TrieExerciseTest.java"),
            new LessonMeta("16", 16, STAGE_6, "16. 贪心与回溯：N 皇后",
                    "lessons/16_greedy_backtracking", "GreedyBacktrackDemo.java", List.of(), false, false,
                    "exercises/16_greedy_backtracking", "GreedyBacktrackExercise.java", "GreedyBacktrackExerciseTest.java"),
            new LessonMeta("17", 17, STAGE_6, "17. 动态规划：背包与 LCS",
                    "lessons/17_dynamic_programming", "DynamicProgrammingDemo.java", List.of(), false, true,
                    "exercises/17_dynamic_programming", "DynamicProgrammingExercise.java", "DynamicProgrammingExerciseTest.java"),
            new LessonMeta("18", 18, STAGE_6, "18. 综合实战收官：热点榜系统",
                    "lessons/18_capstone_hot_system", "HotSystemDemo.java", List.of("HotSystemDemoTest.java"), true, false,
                    "exercises/18_capstone_hot_system", "HotSystemExercise.java", "HotSystemExerciseTest.java")
    );

    private Catalog() {
    }

    public static Optional<LessonMeta> find(String id) {
        for (LessonMeta meta : LESSONS) {
            if (meta.id().equals(id)) {
                return Optional.of(meta);
            }
        }
        return Optional.empty();
    }
}
