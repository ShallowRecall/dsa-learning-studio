# 数据结构与算法系统学习路线（Java 主实现 + 多语言对照 + 数形结合版）

> 本工作区面向数据结构与算法的系统学习而设计，以 **Java 为主实现语言**（适配 **Java 21+**），每个知识点都拆分为**可独立运行**的目录，文件内采用统一、结构化的中文注释标签；每课配套的 `README.md` 均提供 **Java / Go / Python / C++ / JS 横向对比** 与 **数形结合图示**（内存布局、指针变化、递归树、填表过程），互动工作台里还能把同一题在 **Kotlin** 等 6 种语言之间并排对照，方便你建立“结构与算法和语言无关”的心智模型，并在需要时迁移到任何一门语言。

---

## 零、开始之前：环境准备与学习方式

### 1. 环境检查

课程只需要一个 JDK（21 或更高），**不需要 Maven / Gradle，也不需要任何第三方库**：每一课都是一个源码文件，由 `java` 启动器直接运行。

```bash
./jw jdk             # 打印工作台找到的 JDK 路径（找不到会提示怎么安装）
./jw run 01          # 运行第 01 课
./jw build           # 全量编译检查（课程 + 练习 + 工作台），相当于 go build ./...
./jw check           # 完整性自检
```

- **为什么用 `./jw`**：macOS 的 `/usr/bin/java` 只是个“桩”，只认系统注册过的 JDK；用 Homebrew 装的 openjdk 默认不注册，直接敲 `java` 会提示 “Unable to locate a Java Runtime”。
  `./jw` 会按 JAVA_HOME → Homebrew openjdk → 系统注册的 JDK → IDEA 下载的 JDK → JetBrains 自带 JBR 的顺序自动找一个 21+ 的 JDK，再把参数转交给工作台。
  如果你自己的 `java` 已经在 PATH 里，等价命令是 `java -ea lessons/01_complexity_analysis/ComplexityDemo.java`。
- `./jw test all` 只检查练习模板能否编译；真实判题请只运行当前练习，例如 `./jw test 01`（模板没写完时会 FAIL，这是预期结果）。
- 只有 `./jw bench NN` 会输出与机器有关的耗时，其余所有课程的输出都是确定的，源码里每一行输出旁边都有预期结果。

> 工作台里的“沙盒”只是临时目录运行，不是安全隔离环境。不要运行来源不明的代码，也不要把服务直接暴露到公网。

### 2. 推荐学习闭环

1. 阅读本课 `README.md`，先理解概念、复杂度与常见误区。
2. 运行课程源码，对照每一行输出旁边的箭头注释。
3. 在工作台的实验室里单步推演一遍，亲眼看指针、节点、表格怎么变。
4. 完成网页小测，确认能识别错误说法。
5. 完成 `exercises/` 练习，用 `./jw test NN` 验证。
6. 打开“多语言对照”，看看同一个结构在其他语言里长什么样。
7. 用自己的话写下本课结论，并说明一个容易混淆的点。

---

## 一、数据结构与算法全景（先建立心智模型）

```mermaid
flowchart LR
    subgraph L["线性结构"]
        A1["数组 / 动态数组"]
        A2["链表"]
        A3["栈 / 队列"]
    end
    subgraph H["散列与树"]
        B1["哈希表"]
        B2["二叉树 / BST"]
        B3["堆"]
        B4["字典树"]
    end
    subgraph G["图"]
        C1["BFS / DFS"]
        C2["最短路径"]
        C3["并查集"]
    end
    subgraph T["算法思想"]
        D1["递归 / 分治"]
        D2["排序 / 二分"]
        D3["贪心 / 回溯"]
        D4["动态规划"]
    end
    A1 --> A2 --> A3 --> B1 --> B2 --> B3 --> G --> T
```

| 结构 | Java 里的对应物 | 关键操作的复杂度 | 课程 |
| :--- | :--- | :--- | :---: |
| 动态数组 | `ArrayList`、`int[]` | 随机访问 O(1)；尾部追加均摊 O(1)；中间插入删除 O(n) | 02 |
| 链表 | `LinkedList`（双向） | 头尾插入 O(1)；按下标查找 O(n) | 03 |
| 栈 | `ArrayDeque` | 入栈、出栈 O(1) | 04 |
| 队列 / 双端队列 | `ArrayDeque` | 两端插入、删除 O(1) | 05 |
| 哈希表 | `HashMap`、`HashSet` | 插入、查找、删除平均 O(1) | 06 |
| 二叉搜索树（平衡） | `TreeMap`、`TreeSet`（红黑树） | 查找、插入、删除 O(log n)，可按顺序遍历 | 10、11 |
| 堆 / 优先队列 | `PriorityQueue` | 插入、删除 O(log n)；取最值 O(1) | 12 |
| 图 | 邻接表 `List<List<Integer>>` | BFS、DFS 为 O(V + E)；Dijkstra 为 O((V + E) log V) | 13、14 |
| 并查集 | 没有内置，需要手写 | 路径压缩 + 按秩合并后近似 O(1) | 14 |
| 字典树 | 没有内置，需要手写 | 插入、查询 O(单词长度) | 15 |

> **关键认知**：复杂度只取决于“结构 + 操作”，与语言无关。Java 的 `HashMap`、Go 的 `map`、Python 的 `dict`、C++ 的 `unordered_map` 背后都是同一套“哈希函数 + 桶 + 冲突处理”。

---

## 二、代码注释规范（阅读指南）

所有 `.java` 文件统一使用以下注释规范，帮助快速抓住重点：

| 标记 | 含义 |
| :--- | :--- |
| `[语法]` | 核心 Java 语法、关键字与标准写法（泛型、record、比较器……） |
| `[原理]` | 底层机制：内存布局、指针怎么改、为什么是 O(…)、标准库内部怎么实现 |
| `[对比]` | 易混概念的横向对比，或与 Go / Python / C++ 等语言的对照 |
| `[注意]` / `[避坑]` | 新手高频踩坑点与异常 / 错误输出的原因 |
| `[最佳实践]` | 社区惯用写法 |
| `[复杂度]` | 时间复杂度与额外空间复杂度（最好 / 最坏 / 均摊） |
| `// -> 输出: ...` | 紧邻打印语句的预期输出，由脚本逐行比对 |

---

## 三、推荐学习顺序（6 个阶段，共 18 课）

```mermaid
flowchart LR
    S1["阶段 1: 复杂度与线性表 (01-03)"] --> S2["阶段 2: 栈、队列与哈希 (04-06)"]
    S2 --> S3["阶段 3: 递归、排序与查找 (07-09)"]
    S3 --> S4["阶段 4: 树与堆 (10-12)"]
    S4 --> S5["阶段 5: 图与字符串 (13-15)"]
    S5 --> S6["阶段 6: 算法设计与实战 (16-18)"]
```

### 阶段 1：复杂度分析与线性表（第 1 ~ 3 课）

| 顺序 | 课程目录与文档 | 核心知识点 | 运行命令 |
| :---: | :--- | :--- | :--- |
| 01 | [文档](./lessons/01_complexity_analysis/README.md) · [代码](./lessons/01_complexity_analysis/ComplexityDemo.java) | 数步数而非看秒表、常见增长阶、化简、均摊分析、最好 / 平均 / 最坏 | `./jw run 01`，基准计时 `./jw bench 01` |
| 02 | [文档](./lessons/02_array_dynamic_array/README.md) · [代码](./lessons/02_array_dynamic_array/DynamicArrayDemo.java) | 数组的连续内存与随机访问、插入删除的搬移、手写泛型动态数组、扩容与缓存友好性 | `./jw run 02`，基准计时 `./jw bench 02` |
| 03 | [文档](./lessons/03_linked_list/README.md) · [代码](./lessons/03_linked_list/LinkedListDemo.java) | 单链表 / 双向链表、哑节点、反转、快慢指针、判环、合并有序链表 | `./jw run 03` |

### 阶段 2：栈、队列与哈希（第 4 ~ 6 课）

| 顺序 | 课程目录与文档 | 核心知识点 | 运行命令 |
| :---: | :--- | :--- | :--- |
| 04 | [文档](./lessons/04_stack/README.md) · [代码](./lessons/04_stack/StackDemo.java) | 手写数组栈、`ArrayDeque`、括号匹配、逆波兰表达式、单调栈 | `./jw run 04` |
| 05 | [文档](./lessons/05_queue_deque/README.md) · [代码](./lessons/05_queue_deque/QueueDemo.java) | 环形队列、双端队列、单调队列、用两个栈实现队列 | `./jw run 05` |
| 06 | [文档](./lessons/06_hash_table/README.md) · [代码](./lessons/06_hash_table/HashTableDemo.java) | 哈希函数、链地址法与扩容、`hashCode` / `equals` 契约、`HashMap` 家族 | `./jw run 06`，基准计时 `./jw bench 06` |

### 阶段 3：递归、排序与查找（第 7 ~ 9 课）

| 顺序 | 课程目录与文档 | 核心知识点 | 运行命令 |
| :---: | :--- | :--- | :--- |
| 07 | [文档](./lessons/07_recursion_divide_conquer/README.md) · [代码](./lessons/07_recursion_divide_conquer/RecursionDemo.java) | 递归三要素、调用栈、递归树、主定理、分治、快速幂、记忆化 | `./jw run 07` |
| 08 | [文档](./lessons/08_sorting/README.md) · [代码](./lessons/08_sorting/SortingDemo.java) | O(n²) 三种排序、归并、快排、堆排、计数排序、稳定性、`Comparator` 与内置排序 | `./jw run 08`，另可 `./jw bench 08`、`./jw selftest 08` |
| 09 | [文档](./lessons/09_binary_search/README.md) · [代码](./lessons/09_binary_search/BinarySearchDemo.java) | 二分的不变量、左 / 右边界、旋转数组、二分答案、溢出坑 | `./jw run 09`，基准计时 `./jw bench 09` |

### 阶段 4：树与堆（第 10 ~ 12 课）

| 顺序 | 课程目录与文档 | 核心知识点 | 运行命令 |
| :---: | :--- | :--- | :--- |
| 10 | [文档](./lessons/10_binary_tree/README.md) · [代码](./lessons/10_binary_tree/BinaryTreeDemo.java) | 二叉树的递归 / 迭代遍历、层序 BFS、经典递归题、前序 + 中序重建 | `./jw run 10` |
| 11 | [文档](./lessons/11_bst_balanced_tree/README.md) · [代码](./lessons/11_bst_balanced_tree/BstDemo.java) | BST 查找 / 插入 / 删除、退化、AVL 四种旋转、红黑树与 `TreeMap` | `./jw run 11`，基准计时 `./jw bench 11` |
| 12 | [文档](./lessons/12_heap_priority_queue/README.md) · [代码](./lessons/12_heap_priority_queue/HeapDemo.java) | 完全二叉树的数组表示、上浮下沉、建堆、`PriorityQueue`、Top-K、堆排序 | `./jw run 12`，基准计时 `./jw bench 12` |

### 阶段 5：图与字符串（第 13 ~ 15 课）

| 顺序 | 课程目录与文档 | 核心知识点 | 运行命令 |
| :---: | :--- | :--- | :--- |
| 13 | [文档](./lessons/13_graph_traversal/README.md) · [代码](./lessons/13_graph_traversal/GraphDemo.java) | 邻接矩阵 / 邻接表、BFS、DFS、连通分量、岛屿数量、拓扑排序 | `./jw run 13` |
| 14 | [文档](./lessons/14_shortest_path_union_find/README.md) · [代码](./lessons/14_shortest_path_union_find/ShortestPathDemo.java) | Dijkstra、Bellman-Ford、Floyd、Kruskal 最小生成树、并查集 | `./jw run 14` |
| 15 | [文档](./lessons/15_trie_string_matching/README.md) · [代码](./lessons/15_trie_string_matching/TrieDemo.java) | 字典树、前缀联想、KMP 与 next 数组、字符串哈希、最长回文 | `./jw run 15` |

### 阶段 6：算法思想与综合实战（第 16 ~ 18 课）

| 顺序 | 课程目录与文档 | 核心知识点 | 运行命令 |
| :---: | :--- | :--- | :--- |
| 16 | [文档](./lessons/16_greedy_backtracking/README.md) · [代码](./lessons/16_greedy_backtracking/GreedyBacktrackDemo.java) | 贪心与交换论证、区间问题、回溯模板、子集 / 排列 / N 皇后 | `./jw run 16` |
| 17 | [文档](./lessons/17_dynamic_programming/README.md) · [代码](./lessons/17_dynamic_programming/DynamicProgrammingDemo.java) | 五步法、0-1 背包与完全背包、LIS、LCS、编辑距离、状态压缩 | `./jw run 17`，基准计时 `./jw bench 17` |
| 18 | [文档](./lessons/18_capstone_hot_system/README.md) · [代码](./lessons/18_capstone_hot_system/HotSystemDemo.java) | **收官实战**：手写 LRU 缓存 + Top-K 最小堆 + 字典树联想，拼成热点榜系统 | `./jw run 18`，另可 `./jw selftest 18` |

---

## 四、互动学习工作台与课后练习（推荐先启动！）

本项目内置了一个基于 **JDK 自带 `com.sun.net.httpserver` + 原生 HTML/JS** 构建的互动学习工作台（零第三方依赖）：

```bash
./studio.sh
# 启动后在浏览器打开: http://127.0.0.1:8090
# 指定端口: ./studio.sh --port 9000
```

工作台包含 5 大核心体验：

1. **📚 精讲阅读与划词笔记**：支持浅色纸张 / 深色夜间切换、划词 4 色高亮与「写想法」数字角标、离线 Mermaid 矢量流程图、18 张小黑手绘隐喻图及放大灯箱。
2. **📄 源码与在线沙盒**：浏览 18 课源码，一键在本机 JDK 上真实运行、基准计时、运行课程测试，或在沙盒里改写试跑。
3. **🔬 算法可视化实验室**：18 个可单步推演的实验室（增长曲线、动态数组扩容、链表反转、括号匹配、环形队列、哈希冲突与扩容、递归调用栈、六种排序、二分查找、二叉树遍历、BST 退化、堆的上浮下沉、图的 BFS / DFS 与拓扑排序、Dijkstra、字典树、N 皇后回溯、0-1 背包填表、LRU 缓存）。
4. **⚖️ 多语言对照台**：覆盖全部 18 课主题，Java 为基准，可自由勾选 **Go / Kotlin / Python / C++ / JavaScript** 并排对照，每种语言的片段都经过真实编译检查。
5. **🎯 闯关小测 & 练习判题**：36 道概念小测 + 18 套 `exercises/` 编程练习，支持网页编辑后保存并自动判题（判题输出仿 `go test -v`，带失败行号与期望 / 实际值）。

---

## 五、常用命令速查

```bash
# 0. 启动本地互动学习工作台
./studio.sh

# 1. 运行任意一课（./jw 01 是简写）
./jw run 01

# 2. 运行课后练习自动判题（例如第 01 课；模板没写完会 FAIL）
./jw test 01

# 3. 只检查全部练习模板能否编译
./jw test all

# 4. 全量编译检查（课程 + 练习 + 工作台），并报告编译警告
./jw build

# 5. 完整性自检：课程清单 / 重置模板 / 插图 / 小测 / 实验室映射
./jw check

# 6. 基准计时（只有部分课程提供，见上面的表格）
./jw bench 08

# 7. 运行课程自带的测试（第 08、18 课）
./jw selftest 08

# 8. 导出 GitHub Pages 静态站
./studio.sh -export ./dist
```

维护课程时有一条一键全量校验：`./scripts/verify_all.sh`（GitHub Pages 工作流用的也是它；`--fast` 跳过较慢的片段编译与基准计时）。
它背后是这些脚本：`python3 scripts/verify_lessons.py`（输出与标注逐行比对）、
`python3 scripts/verify_exercises.py`（模板必须判题失败）、`python3 scripts/verify_snippets.py`（六种语言的对照片段逐个编译）、
`node scripts/check_docs.mjs`（讲义能否被工作台正确渲染）、`python3 scripts/sync_stubs.py`（同步练习的重置模板）。
写课时的输出标注回填工具是 `python3 tools/fill_outputs.py NN`（回填后务必逐行核对）。插图在 `tools/illustrations/`，改图方法见其中的 README。

---

## 六、阶段复习与验收

每完成一个阶段，先不看答案做一次回忆，再回到对应课程补缺口。

### 阶段 2 后（第 06 课）

- 能说出数组与链表在随机访问、插入删除、缓存友好性上的差别，并各举一个更合适的场景。
- 能解释“动态数组追加是均摊 O(1)”和“容量翻倍”的关系。
- 能手写括号匹配，并说明栈里存下标（而不是值）的单调栈为什么是 O(n)。
- 能画出环形队列的 head / tail 指针，并解释为什么要牺牲一个槽位。
- 能解释哈希冲突怎么处理、什么时候扩容，以及 `equals` 与 `hashCode` 的契约。

### 阶段 4 后（第 12 课）

- 能写出二分的循环不变量，并正确实现“第一个大于等于 target 的位置”。
- 能分别用递归和显式栈写出前序、中序、后序遍历。
- 能解释 BST 为什么会退化成链表，以及 AVL 的旋转在恢复什么。
- 能用数组实现一个最小堆，并说清 `parent(i)`、`left(i)`、`right(i)` 的下标关系。
- 能用大小为 k 的最小堆求 Top-K，并解释为什么是 O(n log k)。

### 全课程后（第 18 课）

- 能独立写出 BFS / DFS、拓扑排序，并说明各自使用了什么辅助结构。
- 能说清 Dijkstra 的适用前提，并与 Bellman-Ford、Floyd 对比。
- 能从“暴力递归”出发推导出记忆化与动态规划的递推，独立完成 0-1 背包。
- 能解释回溯的“做选择、递归、撤销选择”三步，并估计子集 / 排列问题的搜索规模。
- 能手写 O(1) 的 LRU 缓存，并把哈希表、堆、字典树组合成一个有缓存的小系统。
- 能对任意一个操作说清时间 / 空间复杂度，并指出当前实现距离生产环境还缺什么。
