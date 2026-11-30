// ============================================================================
// 第 10 课：二叉树与遍历 —— DFS 与 BFS
// ============================================================================
// 学习目标：
//   1. 会用 TreeNode 描述一棵二叉树，并用“层序数组”把它建出来
//   2. 理解前序 / 中序 / 后序只是“访问根”的时机不同，并会用显式栈把递归改写成迭代
//   3. 会用队列做层序遍历（BFS），按层输出结果
//   4. 掌握树形递归的套路：“对左右子树问同一个问题，再合并答案”
//   5. 会由前序 + 中序重建二叉树，并说清楚为什么离不开中序
//
// 运行方式：
//   ./jw run 10          （等价于 java -ea lessons/10_binary_tree/BinaryTreeDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

public class BinaryTreeDemo {

    /** 二叉树节点：一个值加上左右两个孩子的引用；孩子为 null 表示没有这个孩子。 */
    static class TreeNode {
        int val;
        TreeNode left, right;

        TreeNode(int val) {
            this.val = val;
        }

        @Override
        public String toString() {                  // [语法] 打印栈、队列这类容器时，会调用每个元素的 toString；不重写就打出一串地址
            return String.valueOf(val);
        }
    }

    public static void main(String[] args) {
        System.out.println("\n=== 1. 术语与建树：根、叶子、高度、满二叉树、完全二叉树 ===");
        // -> 输出: === 1. 术语与建树：根、叶子、高度、满二叉树、完全二叉树 ===
        demoTerms();

        System.out.println("\n=== 2. 递归遍历：前序、中序、后序只差“什么时候访问根” ===");
        // -> 输出: === 2. 递归遍历：前序、中序、后序只差“什么时候访问根” ===
        demoRecursiveTraversal();

        System.out.println("\n=== 3. 迭代遍历：用显式的栈代替递归 ===");
        // -> 输出: === 3. 迭代遍历：用显式的栈代替递归 ===
        demoIterativeTraversal();

        System.out.println("\n=== 4. 层序遍历（BFS）：队列 + 每层计数 ===");
        // -> 输出: === 4. 层序遍历（BFS）：队列 + 每层计数 ===
        demoLevelOrder();

        System.out.println("\n=== 5. 树形递归的套路：五道经典题 ===");
        // -> 输出: === 5. 树形递归的套路：五道经典题 ===
        demoClassicProblems();

        System.out.println("\n=== 6. 由前序 + 中序重建二叉树 ===");
        // -> 输出: === 6. 由前序 + 中序重建二叉树 ===
        demoRebuild();
    }

    // ---------------------------------------------------------------- 1. 术语与建树

    /** 按层序数组建树：数组就是“从上到下、从左到右”依次写出的节点值，null 表示这个位置没有节点。 */
    static TreeNode build(Integer... levelOrder) {
        if (levelOrder.length == 0 || levelOrder[0] == null) return null;
        TreeNode root = new TreeNode(levelOrder[0]);
        java.util.ArrayDeque<TreeNode> queue = new java.util.ArrayDeque<>();
        queue.add(root);
        int i = 1;
        while (!queue.isEmpty() && i < levelOrder.length) {
            TreeNode node = queue.poll();            // 取出一个已经有值的节点，依次给它挂左孩子、右孩子
            if (i < levelOrder.length && levelOrder[i] != null) {
                node.left = new TreeNode(levelOrder[i]);
                queue.add(node.left);                // 新挂上的节点将来也会有孩子：入队等着
            }
            i++;
            if (i < levelOrder.length && levelOrder[i] != null) {
                node.right = new TreeNode(levelOrder[i]);
                queue.add(node.right);
            }
            i++;
        }
        return root;
    }

    /** 把树写成一行：空树 "-"，叶子 "4"，一般写成 "根(左,右)"，缺失的孩子记作 "-"，例如 1(2(4,5),3(6,-))。 */
    static String toText(TreeNode node) {
        if (node == null) return "-";
        if (node.left == null && node.right == null) return String.valueOf(node.val);
        return node.val + "(" + toText(node.left) + "," + toText(node.right) + ")";
    }

    static int countNodes(TreeNode node) {           // [复杂度] 时间 O(n)，额外空间 O(h)
        return node == null ? 0 : 1 + countNodes(node.left) + countNodes(node.right);
    }

    static void collectLeaves(TreeNode node, java.util.List<Integer> out) {
        if (node == null) return;
        if (node.left == null && node.right == null) out.add(node.val);
        collectLeaves(node.left, out);
        collectLeaves(node.right, out);
    }

    /** 满二叉树：每个节点要么是叶子，要么恰有两个孩子。 */
    static boolean isFull(TreeNode node) {
        if (node == null) return true;
        return (node.left == null) == (node.right == null) && isFull(node.left) && isFull(node.right);
    }

    /**
     * 完全二叉树：按层序把节点排开，中间不能有空位。做法：BFS 时把“空位”也排进队列，
     * 一旦见过空位，后面再出现节点就不是完全二叉树。[复杂度] 时间 O(n)，额外空间 O(n)
     */
    static boolean isComplete(TreeNode root) {
        TreeNode gap = new TreeNode(0);              // 占位符，代表一个空位（ArrayDeque 不允许放 null）
        java.util.ArrayDeque<TreeNode> queue = new java.util.ArrayDeque<>();
        queue.add(root == null ? gap : root);
        boolean seenGap = false;
        while (!queue.isEmpty()) {
            TreeNode node = queue.poll();
            if (node == gap) {
                seenGap = true;
                continue;
            }
            if (seenGap) return false;               // 空位后面还有节点
            queue.add(node.left == null ? gap : node.left);
            queue.add(node.right == null ? gap : node.right);
        }
        return true;
    }

    /** 最大深度：根到最远叶子的路径上的节点数；空树为 0。对左右子树问同一个问题，取较大者再加 1。[复杂度] 时间 O(n)，额外空间 O(h)（递归栈） */
    static int maxDepth(TreeNode node) {
        if (node == null) return 0;
        return 1 + Math.max(maxDepth(node.left), maxDepth(node.right));
    }

    static void demoTerms() {
        Integer[][] shapes = {{1, 2, 3, 4, 5, 6, 7}, {1, 2, 3, null, 5, 6}};
        for (Integer[] shape : shapes) {
            TreeNode root = build(shape);
            java.util.List<Integer> leaves = new java.util.ArrayList<>();
            collectLeaves(root, leaves);
            System.out.println("按层序数组 " + java.util.Arrays.toString(shape) + " 建树：" + toText(root));
            // -> 输出: 按层序数组 [1, 2, 3, 4, 5, 6, 7] 建树：1(2(4,5),3(6,7))
            // -> 输出: 按层序数组 [1, 2, 3, null, 5, 6] 建树：1(2(-,5),3(6,-))
            System.out.println("  节点数 " + countNodes(root) + "，高度 " + maxDepth(root) + "，叶子 " + leaves
                    + "；满二叉树：" + isFull(root) + "，完全二叉树：" + isComplete(root));
            // -> 输出:   节点数 7，高度 3，叶子 [4, 5, 6, 7]；满二叉树：true，完全二叉树：true
            // -> 输出:   节点数 5，高度 3，叶子 [5, 6]；满二叉树：false，完全二叉树：false
        }
        System.out.println("根是整棵树唯一的入口；叶子是没有孩子的节点；高度 = 从根走到最远叶子经过的节点数");
        // -> 输出: 根是整棵树唯一的入口；叶子是没有孩子的节点；高度 = 从根走到最远叶子经过的节点数
        System.out.println("满二叉树：每个节点要么是叶子、要么有两个孩子。完全二叉树：除最后一层外都填满，且最后一层靠左——所以能直接放进数组（第 12 课的堆）");
        // -> 输出: 满二叉树：每个节点要么是叶子、要么有两个孩子。完全二叉树：除最后一层外都填满，且最后一层靠左——所以能直接放进数组（第 12 课的堆）
    }

    // ---------------------------------------------------------------- 2. 递归遍历

    /** [复杂度] 下面三种递归遍历：时间 O(n)（每个节点恰好访问一次），额外空间 O(h)（递归栈，链状树时为 O(n)） */
    static void preorder(TreeNode node, java.util.List<Integer> out) {   // 根 → 左 → 右
        if (node == null) return;                   // 递归出口：空树什么都不做
        out.add(node.val);                          // 访问根
        preorder(node.left, out);
        preorder(node.right, out);
    }

    static void inorder(TreeNode node, java.util.List<Integer> out) {    // 左 → 根 → 右
        if (node == null) return;
        inorder(node.left, out);
        out.add(node.val);                          // 访问根：同一个动作，只是挪到了中间
        inorder(node.right, out);
    }

    static void postorder(TreeNode node, java.util.List<Integer> out) {  // 左 → 右 → 根
        if (node == null) return;
        postorder(node.left, out);
        postorder(node.right, out);
        out.add(node.val);                          // 访问根：挪到最后
    }

    /** 统一写法：when = 0 前序、1 中序、2 后序。可见三种遍历是“同一段代码，访问根的位置不同”。 */
    static void visit(TreeNode node, int when, java.util.List<Integer> out) {
        if (node == null) return;
        if (when == 0) out.add(node.val);
        visit(node.left, when, out);
        if (when == 1) out.add(node.val);
        visit(node.right, when, out);
        if (when == 2) out.add(node.val);
    }

    /** 记录中序遍历的“调用过程”：进入、访问、回到，用来看清递归是怎么一层层走下去又退回来的。 */
    static void inorderTraced(TreeNode node, String parent, StringBuilder log) {
        if (node == null) return;
        log.append("进入 ").append(node.val).append(" → ");
        inorderTraced(node.left, String.valueOf(node.val), log);
        log.append("访问 ").append(node.val).append(" → ");
        inorderTraced(node.right, String.valueOf(node.val), log);
        log.append("回到 ").append(parent).append(" → ");
    }

    static void demoRecursiveTraversal() {
        TreeNode root = build(1, 2, 3, 4, 5, 6, 7);
        java.util.List<Integer> pre = new java.util.ArrayList<>();
        java.util.List<Integer> in = new java.util.ArrayList<>();
        java.util.List<Integer> post = new java.util.ArrayList<>();
        preorder(root, pre);
        inorder(root, in);
        postorder(root, post);
        System.out.println("前序（根 → 左 → 右）：" + pre);
        // -> 输出: 前序（根 → 左 → 右）：[1, 2, 4, 5, 3, 6, 7]
        System.out.println("中序（左 → 根 → 右）：" + in);
        // -> 输出: 中序（左 → 根 → 右）：[4, 2, 5, 1, 6, 3, 7]
        System.out.println("后序（左 → 右 → 根）：" + post);
        // -> 输出: 后序（左 → 右 → 根）：[4, 5, 2, 6, 7, 3, 1]
        boolean same = true;
        for (int when = 0; when < 3; when++) {
            java.util.List<Integer> unified = new java.util.ArrayList<>();
            visit(root, when, unified);
            same &= unified.equals(when == 0 ? pre : when == 1 ? in : post);
        }
        System.out.println("三个函数的函数体一模一样，只有 out.add(node.val) 所在的位置不同；换成“一个函数 + 一个 when 参数”结果相同：" + same);
        // -> 输出: 三个函数的函数体一模一样，只有 out.add(node.val) 所在的位置不同；换成“一个函数 + 一个 when 参数”结果相同：true
        StringBuilder log = new StringBuilder();
        inorderTraced(build(1, 2, 3), "调用者", log);
        System.out.println("中序遍历 1(2,3) 时的调用过程：" + log.substring(0, log.length() - 3));
        // -> 输出: 中序遍历 1(2,3) 时的调用过程：进入 1 → 进入 2 → 访问 2 → 回到 1 → 访问 1 → 进入 3 → 访问 3 → 回到 1 → 回到 调用者
    }

    // ---------------------------------------------------------------- 3. 迭代遍历

    /**
     * 迭代前序：栈顶弹出就访问，然后先把右孩子入栈、再把左孩子入栈——栈是后进先出的，所以左孩子会先被弹出。
     * [复杂度] 时间 O(n)，额外空间 O(h)
     */
    static java.util.List<Integer> preorderIterative(TreeNode root, boolean trace) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        java.util.Deque<TreeNode> stack = new java.util.ArrayDeque<>();   // [语法] Deque 当栈用：push / pop 都在队头
        if (root != null) stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode node = stack.pop();
            out.add(node.val);
            if (node.right != null) stack.push(node.right);   // 先压右孩子
            if (node.left != null) stack.push(node.left);     // 后压左孩子
            if (trace) {
                boolean leaf = node.left == null && node.right == null;
                System.out.println("  弹出 " + node.val + " 并访问" + (leaf ? "（叶子，没有孩子要入栈）" : "，再把右、左孩子依次入栈")
                        + " → 栈现在是 " + stack + "（左端是栈顶）");
                // -> 输出:   弹出 1 并访问，再把右、左孩子依次入栈 → 栈现在是 [2, 3]（左端是栈顶）
                // -> 输出:   弹出 2 并访问，再把右、左孩子依次入栈 → 栈现在是 [4, 5, 3]（左端是栈顶）
                // -> 输出:   弹出 4 并访问（叶子，没有孩子要入栈） → 栈现在是 [5, 3]（左端是栈顶）
                // -> 输出:   弹出 5 并访问（叶子，没有孩子要入栈） → 栈现在是 [3]（左端是栈顶）
                // -> 输出:   弹出 3 并访问，再把右、左孩子依次入栈 → 栈现在是 [6, 7]（左端是栈顶）
                // -> 输出:   弹出 6 并访问（叶子，没有孩子要入栈） → 栈现在是 [7]（左端是栈顶）
                // -> 输出:   弹出 7 并访问（叶子，没有孩子要入栈） → 栈现在是 []（左端是栈顶）
            }
        }
        return out;
    }

    /** 迭代中序：先沿最左一条链全部入栈；弹出栈顶就访问，然后转到它的右子树重复。[复杂度] 时间 O(n)，额外空间 O(h) */
    static java.util.List<Integer> inorderIterative(TreeNode root) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        java.util.Deque<TreeNode> stack = new java.util.ArrayDeque<>();
        TreeNode cur = root;
        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {                   // 一路向左，沿途的节点都入栈（它们要等左子树走完才能访问）
                stack.push(cur);
                cur = cur.left;
            }
            cur = stack.pop();                      // 左边走到头了：栈顶就是当前最靠左、还没访问的节点
            out.add(cur.val);
            cur = cur.right;                        // 再去右子树重复整个过程
        }
        return out;
    }

    static void demoIterativeTraversal() {
        TreeNode root = build(1, 2, 3, 4, 5, 6, 7);
        java.util.List<Integer> recursive = new java.util.ArrayList<>();
        inorder(root, recursive);
        System.out.println("迭代前序（显式栈）：先看栈是怎么变化的");
        // -> 输出: 迭代前序（显式栈）：先看栈是怎么变化的
        java.util.List<Integer> pre = preorderIterative(root, true);
        System.out.println("访问顺序：" + pre);
        // -> 输出: 访问顺序：[1, 2, 4, 5, 3, 6, 7]
        java.util.List<Integer> in = inorderIterative(root);
        System.out.println("迭代中序（一路向左入栈，弹出后转右）：" + in + "，与递归结果一致：" + in.equals(recursive));
        // -> 输出: 迭代中序（一路向左入栈，弹出后转右）：[4, 2, 5, 1, 6, 3, 7]，与递归结果一致：true
        System.out.println("迭代版与递归版做的是同一件事，只是把 JVM 隐式的调用栈换成了自己维护的栈：两者的额外空间都是 O(h)");
        // -> 输出: 迭代版与递归版做的是同一件事，只是把 JVM 隐式的调用栈换成了自己维护的栈：两者的额外空间都是 O(h)
    }

    // ---------------------------------------------------------------- 4. 层序遍历

    /**
     * 层序遍历：队列先进先出，先入队的节点先被访问，正好是“从上到下、从左到右”。
     * 每轮先记下当前队列的长度 size，它正好是“这一层”的节点数——接着入队的都是下一层。
     * [复杂度] 时间 O(n)，额外空间 O(w)，w 为最宽一层的节点数（最多 n）
     */
    static java.util.List<java.util.List<Integer>> levelOrder(TreeNode root, boolean trace) {
        java.util.List<java.util.List<Integer>> levels = new java.util.ArrayList<>();
        java.util.Queue<TreeNode> queue = new java.util.ArrayDeque<>();   // [语法] 同一个 ArrayDeque：add / poll 是队列（队尾进、队头出）
        if (root != null) queue.add(root);
        while (!queue.isEmpty()) {
            int size = queue.size();               // 关键：先记下这一层有几个节点，再开始出队
            java.util.List<Integer> level = new java.util.ArrayList<>();
            for (int i = 0; i < size; i++) {
                TreeNode node = queue.poll();
                level.add(node.val);
                if (node.left != null) queue.add(node.left);    // 孩子属于下一层：入队排在后面
                if (node.right != null) queue.add(node.right);
            }
            levels.add(level);
            if (trace) {
                System.out.println("  第 " + levels.size() + " 层：" + level + "；此刻队列里只剩下一层的节点 " + queue);
                // -> 输出:   第 1 层：[1]；此刻队列里只剩下一层的节点 [2, 3]
                // -> 输出:   第 2 层：[2, 3]；此刻队列里只剩下一层的节点 [4, 5, 6, 7]
                // -> 输出:   第 3 层：[4, 5, 6, 7]；此刻队列里只剩下一层的节点 []
            }
        }
        return levels;
    }

    static void demoLevelOrder() {
        java.util.List<java.util.List<Integer>> levels = levelOrder(build(1, 2, 3, 4, 5, 6, 7), true);
        System.out.println("每层计数法得到的分层结果：" + levels);
        // -> 输出: 每层计数法得到的分层结果：[[1], [2, 3], [4, 5, 6, 7]]
        System.out.println("带空位的树 1(2(-,5),3(6,-))：" + levelOrder(build(1, 2, 3, null, 5, 6), false)
                + "；空树：" + levelOrder(null, false));
        // -> 输出: 带空位的树 1(2(-,5),3(6,-))：[[1], [2, 3], [5, 6]]；空树：[]
        String row = "%-14s %5s %8s   %s%n";
        System.out.printf(row, "method", "time", "space", "note");
        // -> 输出: method          time    space   note
        System.out.printf(row, "recursive DFS", "O(n)", "O(h)", "代码最短；h 是树高，退化成链表时是 O(n)");
        // -> 输出: recursive DFS   O(n)     O(h)   代码最短；h 是树高，退化成链表时是 O(n)
        System.out.printf(row, "iterative DFS", "O(n)", "O(h)", "与递归等价，只是自己维护栈");
        // -> 输出: iterative DFS   O(n)     O(h)   与递归等价，只是自己维护栈
        System.out.printf(row, "BFS", "O(n)", "O(w)", "w 是最宽一层的节点数，最多为 n");
        // -> 输出: BFS             O(n)     O(w)   w 是最宽一层的节点数，最多为 n
    }

    // ---------------------------------------------------------------- 5. 经典递归题

    /** 直径：任意两个节点间最长路径上的边数（不一定经过根）。做法：在求高度的路上顺便记录，经过 node 的最长路径 = 左子树高度 + 右子树高度。 */
    static int diameter;

    static int height(TreeNode node) {              // 与 maxDepth 同一个写法，只是多记录一个最大值。[复杂度] 时间 O(n)，额外空间 O(h)
        if (node == null) return 0;
        int left = height(node.left);
        int right = height(node.right);
        diameter = Math.max(diameter, left + right);
        return 1 + Math.max(left, right);
    }

    static int diameterOfBinaryTree(TreeNode root) {
        diameter = 0;
        height(root);
        return diameter;
    }

    /** 对称：两棵子树互为镜像。两个都空 → 是；只有一个空 → 不是；否则根相等，且 a 的左与 b 的右、a 的右与 b 的左分别互为镜像。
     *  [复杂度] 时间 O(n)，额外空间 O(h) */
    static boolean isMirror(TreeNode a, TreeNode b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.val == b.val && isMirror(a.left, b.right) && isMirror(a.right, b.left);
    }

    static boolean isSymmetric(TreeNode root) {
        return root == null || isMirror(root.left, root.right);
    }

    /** 翻转：交换每个节点的左右孩子。[复杂度] 时间 O(n)，额外空间 O(h) */
    static TreeNode invertTree(TreeNode node) {
        if (node == null) return null;
        TreeNode left = invertTree(node.left);      // 先让左右子树各自翻转好
        TreeNode right = invertTree(node.right);
        node.left = right;                          // 再交换两个孩子
        node.right = left;
        return node;
    }

    /** 路径总和：是否存在一条“根到叶子”的路径，节点值之和等于 target。每往下一层就减掉当前节点的值，到叶子时必须恰好减完。
     *  [复杂度] 时间 O(n)，额外空间 O(h) */
    static boolean hasPathSum(TreeNode node, int target) {
        if (node == null) return false;
        if (node.left == null && node.right == null) return node.val == target;   // 叶子
        return hasPathSum(node.left, target - node.val) || hasPathSum(node.right, target - node.val);
    }

    static void collectPathSums(TreeNode node, int sum, java.util.List<Integer> out) {
        if (node == null) return;
        sum += node.val;
        if (node.left == null && node.right == null) out.add(sum);
        collectPathSums(node.left, sum, out);
        collectPathSums(node.right, sum, out);
    }

    static void demoClassicProblems() {
        TreeNode root = build(1, 2, 3, 4, 5, 6, 7);
        java.util.List<Integer> sums = new java.util.ArrayList<>();
        collectPathSums(root, 0, sums);
        TreeNode inverted = invertTree(build(1, 2, 3, 4, 5, 6, 7));
        System.out.println("最大深度：" + maxDepth(root) + "。直径：" + diameterOfBinaryTree(root) + "（例如 4 → 2 → 1 → 3 → 6：5 个节点、4 条边）");
        // -> 输出: 最大深度：3。直径：4（例如 4 → 2 → 1 → 3 → 6：5 个节点、4 条边）
        System.out.println("对称：" + toText(root) + " → " + isSymmetric(root) + "；1(2(3,4),2(4,3)) → " + isSymmetric(build(1, 2, 2, 3, 4, 4, 3)));
        // -> 输出: 对称：1(2(4,5),3(6,7)) → false；1(2(3,4),2(4,3)) → true
        System.out.println("翻转：" + toText(inverted) + "；再翻转一次回到原样：" + toText(invertTree(inverted)).equals(toText(root)));
        // -> 输出: 翻转：1(3(7,6),2(5,4))；再翻转一次回到原样：true
        System.out.println("四条根到叶子的路径之和：" + sums + "。存在和为 8 的路径：" + hasPathSum(root, 8) + "；和为 9：" + hasPathSum(root, 9));
        // -> 输出: 四条根到叶子的路径之和：[7, 8, 10, 11]。存在和为 8 的路径：true；和为 9：false
        System.out.println("套路：假设左右子树的答案已经算对了（递归），只考虑怎么用它们拼出当前节点的答案，再写好空树的出口");
        // -> 输出: 套路：假设左右子树的答案已经算对了（递归），只考虑怎么用它们拼出当前节点的答案，再写好空树的出口
    }

    // ---------------------------------------------------------------- 6. 重建

    /**
     * 由前序 + 中序重建二叉树（无重复值）。前序的第一个元素一定是根；在中序里找到根，它左边的都属于左子树，右边的都属于右子树。
     * 左子树的节点数告诉我们：前序里紧跟在根后面的那么多个元素，就是左子树的前序。
     * [复杂度] 时间 O(n²)（每一层都要找根、复制数组），额外空间 O(n)；用哈希表记住“值 → 中序下标”并只传下标区间，可以优化到 O(n)
     */
    static TreeNode buildFromPreIn(int[] pre, int[] in, boolean trace) {
        if (pre.length == 0) return null;           // 这一段已经没有节点了
        int rootVal = pre[0];
        int rootPos = 0;
        while (in[rootPos] != rootVal) rootPos++;   // 根在中序里的位置：左边 rootPos 个节点属于左子树
        if (trace) {
            System.out.println("  前序 " + java.util.Arrays.toString(pre) + "，中序 " + java.util.Arrays.toString(in)
                    + "：根是 " + rootVal + "，左子树 " + rootPos + " 个节点，右子树 " + (pre.length - 1 - rootPos) + " 个节点");
            // -> 输出:   前序 [1, 2, 4, 5, 3, 6, 7]，中序 [4, 2, 5, 1, 6, 3, 7]：根是 1，左子树 3 个节点，右子树 3 个节点
            // -> 输出:   前序 [2, 4, 5]，中序 [4, 2, 5]：根是 2，左子树 1 个节点，右子树 1 个节点
            // -> 输出:   前序 [4]，中序 [4]：根是 4，左子树 0 个节点，右子树 0 个节点
            // -> 输出:   前序 [5]，中序 [5]：根是 5，左子树 0 个节点，右子树 0 个节点
            // -> 输出:   前序 [3, 6, 7]，中序 [6, 3, 7]：根是 3，左子树 1 个节点，右子树 1 个节点
            // -> 输出:   前序 [6]，中序 [6]：根是 6，左子树 0 个节点，右子树 0 个节点
            // -> 输出:   前序 [7]，中序 [7]：根是 7，左子树 0 个节点，右子树 0 个节点
        }
        TreeNode root = new TreeNode(rootVal);
        root.left = buildFromPreIn(java.util.Arrays.copyOfRange(pre, 1, 1 + rootPos), java.util.Arrays.copyOfRange(in, 0, rootPos), trace);
        root.right = buildFromPreIn(java.util.Arrays.copyOfRange(pre, 1 + rootPos, pre.length), java.util.Arrays.copyOfRange(in, rootPos + 1, in.length), trace);
        return root;
    }

    static void demoRebuild() {
        TreeNode root = build(1, 2, 3, 4, 5, 6, 7);
        java.util.List<Integer> pre = new java.util.ArrayList<>();
        java.util.List<Integer> in = new java.util.ArrayList<>();
        preorder(root, pre);
        inorder(root, in);
        int[] preorder = pre.stream().mapToInt(Integer::intValue).toArray();   // [语法] List<Integer> 转 int[]
        int[] inorder = in.stream().mapToInt(Integer::intValue).toArray();
        TreeNode rebuilt = buildFromPreIn(preorder, inorder, true);
        System.out.println("由前序 " + pre + " 和中序 " + in + " 重建：" + toText(rebuilt) + "，与原树一致：" + toText(rebuilt).equals(toText(root)));
        // -> 输出: 由前序 [1, 2, 4, 5, 3, 6, 7] 和中序 [4, 2, 5, 1, 6, 3, 7] 重建：1(2(4,5),3(6,7))，与原树一致：true
        System.out.println("中序不可替代：只有前序不够，前序 + 后序也不够。下面两棵不同的树，前序和后序完全相同：");
        // -> 输出: 中序不可替代：只有前序不够，前序 + 后序也不够。下面两棵不同的树，前序和后序完全相同：
        for (TreeNode node : new TreeNode[]{build(1, null, 2, 3), build(1, null, 2, null, 3)}) {
            java.util.List<Integer> p = new java.util.ArrayList<>();
            java.util.List<Integer> i = new java.util.ArrayList<>();
            java.util.List<Integer> q = new java.util.ArrayList<>();
            preorder(node, p);
            inorder(node, i);
            postorder(node, q);
            System.out.println("  " + toText(node) + "：前序 " + p + "，后序 " + q + "，中序 " + i);
            // -> 输出:   1(-,2(3,-))：前序 [1, 2, 3]，后序 [3, 2, 1]，中序 [1, 3, 2]
            // -> 输出:   1(-,2(-,3))：前序 [1, 2, 3]，后序 [3, 2, 1]，中序 [1, 2, 3]
        }
        System.out.println("只有中序能区分它们：中序里“根”左边的全是左子树、右边的全是右子树，把一棵树切成了两半");
        // -> 输出: 只有中序能区分它们：中序里“根”左边的全是左子树、右边的全是右子树，把一棵树切成了两半
    }
}

// ============================================================================
// 本课速记卡片（Cheat Sheet）
//   1. TreeNode = 一个值 + 左右两个引用；层序数组里的 null 表示空位。
//   2. 前序 / 中序 / 后序是同一段递归，区别只在“访问根”放在递归左右子树的前面、中间还是后面。
//   3. 递归靠 JVM 的调用栈，迭代靠自己维护的栈；两者时间都是 O(n)，额外空间都是 O(h)。
//   4. 层序遍历用队列：先记下 queue.size() 再出队，就能按层切开；额外空间 O(w)，w 是最宽一层的节点数。
//   5. 树形递归的套路：对左右子树问同一个问题，再合并；先写好空树的出口。
//   6. 前序 + 中序可以重建二叉树：前序定根，中序切分左右子树。下一课给二叉树加上“左小右大”的规矩：../11_bst_balanced_tree/
// ============================================================================
