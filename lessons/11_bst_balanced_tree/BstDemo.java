// ============================================================================
// 第 11 课：二叉搜索树与平衡之道
// ============================================================================
// 学习目标：
//   1. 说清 BST 的性质（左子树 < 根 < 右子树，中序是升序），手写查找、插入、删除
//   2. 解释 BST 的性能为什么取决于树的高度：升序插入会退化成链表，O(log n) 变成 O(n)
//   3. 用 BST 解“第 K 小”“区间搜索”“验证 BST”，知道验证必须带上下界
//   4. 理解 AVL 的平衡因子与四种旋转，写出 AVL 的插入
//   5. 知道工程上为什么选红黑树（TreeMap / TreeSet），以及 B 树 / B+ 树解决什么问题
//
// 运行方式：
//   ./jw run 11          （等价于 java -ea lessons/11_bst_balanced_tree/BstDemo.java）
//   ./jw bench 11        基准计时：按升序插入后逐个查找，朴素 BST 对比 TreeMap
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

public class BstDemo {

    /** 二叉搜索树（BST）的节点：与第 10 课的 TreeNode 一样，只是多了一条“左小右大”的规矩。 */
    static class Node {
        int key;
        Node left, right;

        Node(int key) {
            this.key = key;
        }

        @Override
        public String toString() {                  // [语法] 拼进字符串时会调用；不重写就打印出一串地址
            return String.valueOf(key);
        }
    }

    public static void main(String[] args) {
        // bench 是独立入口：计时结果与机器有关，不参与输出比对（见文件末尾的 bench()）
        if (args.length > 0 && args[0].equals("bench")) {
            bench();
            return;
        }

        System.out.println("\n=== 1. BST 的性质与查找：小往左、大往右 ===");
        // -> 输出: === 1. BST 的性质与查找：小往左、大往右 ===
        demoSearch();

        System.out.println("\n=== 2. 插入：递归与迭代，找到空位就挂上去 ===");
        // -> 输出: === 2. 插入：递归与迭代，找到空位就挂上去 ===
        demoInsert();

        System.out.println("\n=== 3. 删除：叶子、只有一个孩子、两个孩子 ===");
        // -> 输出: === 3. 删除：叶子、只有一个孩子、两个孩子 ===
        demoDelete();

        System.out.println("\n=== 4. 最坏情况：按升序插入，BST 退化成链表 ===");
        // -> 输出: === 4. 最坏情况：按升序插入，BST 退化成链表 ===
        demoDegenerate();

        System.out.println("\n=== 5. BST 的应用：第 K 小、区间搜索、验证 BST ===");
        // -> 输出: === 5. BST 的应用：第 K 小、区间搜索、验证 BST ===
        demoApplications();

        System.out.println("\n=== 6. AVL：平衡因子与四种旋转 ===");
        // -> 输出: === 6. AVL：平衡因子与四种旋转 ===
        demoAvl();

        System.out.println("\n=== 7. 红黑树与 TreeMap：工程上的选择 ===");
        // -> 输出: === 7. 红黑树与 TreeMap：工程上的选择 ===
        demoTreeMap();
    }

    // ---------------------------------------------------------------- 1. 性质与查找

    /** 比较次数：searchPath / contains / insertIter 每访问一个节点就加 1，给基准计时用（与机器无关）。 */
    static long compares;

    /**
     * 查找：返回一路比较过的键，最后一个等于 key 就是找到了，否则停在一个空位上。
     * [复杂度] 时间 O(h)，额外空间 O(1)（不算返回的列表）
     * [对比] 与第 09 课的二分查找是同一个思路：二分每比较一次排除一半区间，BST 每比较一次排除一整棵子树；
     *        区别是 BST 的插入、删除只改几个引用，不用像有序数组那样搬移元素。
     */
    static java.util.List<Integer> searchPath(Node root, int key) {
        java.util.List<Integer> path = new java.util.ArrayList<>();
        for (Node cur = root; cur != null; cur = key < cur.key ? cur.left : cur.right) {
            path.add(cur.key);
            compares++;
            if (key == cur.key) break;               // 小于去左边、大于去右边：另一棵子树整个不用看
        }
        return path;
    }

    /** [复杂度] 时间 O(h)，额外空间 O(1) */
    static boolean contains(Node root, int key) {
        for (Node cur = root; cur != null; cur = key < cur.key ? cur.left : cur.right) {
            compares++;
            if (key == cur.key) return true;
        }
        return false;                                 // 走到空位：没有这个键
    }

    static void demoSearch() {
        Node root = null;
        for (int key : new int[]{50, 30, 70, 20, 40, 60, 80}) root = insertIter(root, key);
        System.out.println("依次插入 50 30 70 20 40 60 80（逆时针转 90 度打印：右子树在上、左子树在下）：");
        // -> 输出: 依次插入 50 30 70 20 40 60 80（逆时针转 90 度打印：右子树在上、左子树在下）：
        printSideways(root, 0);
        System.out.println("中序遍历：" + inorder(root) + "  ← 每个节点都满足“左子树 < 根 < 右子树”，所以 BST 的中序一定是升序");
        // -> 输出: 中序遍历：[20, 30, 40, 50, 60, 70, 80]  ← 每个节点都满足“左子树 < 根 < 右子树”，所以 BST 的中序一定是升序
        var hit = searchPath(root, 60);
        System.out.println("查 60：比较 " + hit + " → 找到（" + hit.size() + " 次比较）");
        // -> 输出: 查 60：比较 [50, 70, 60] → 找到（3 次比较）
        var miss = searchPath(root, 65);
        System.out.println("查 65：比较 " + miss + " → 走到空位，没找到（" + miss.size() + " 次比较）");
        // -> 输出: 查 65：比较 [50, 70, 60] → 走到空位，没找到（3 次比较）
        // [原理] 一次比较就决定了“目标只可能在左子树或右子树之一”，所以比较次数不会超过树的高度 h。
        //        这就是查找是 O(h) 而不是 O(log n) 的原因：只有树是平衡的，h 才约等于 log n（第 4 节）。
        System.out.println("查找的代价取决于树的高度 h：比较次数不超过 h，所以是 O(h)；树越矮越快");
        // -> 输出: 查找的代价取决于树的高度 h：比较次数不超过 h，所以是 O(h)；树越矮越快
    }

    /** 中序遍历（第 10 课）：左 → 根 → 右。对 BST 来说结果就是升序。 */
    static java.util.List<Integer> inorder(Node node) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        collect(node, out);
        return out;
    }

    static void collect(Node node, java.util.List<Integer> out) {
        if (node == null) return;
        collect(node.left, out);
        out.add(node.key);
        collect(node.right, out);
    }

    /** 把树逆时针转 90 度打印：右子树在上、根在中间、左子树在下，缩进就是深度。 */
    static void printSideways(Node node, int depth) {
        if (node == null) return;
        printSideways(node.right, depth + 1);
        System.out.println("    ".repeat(depth) + node.key);
        // -> 输出:         80
        // -> 输出:     70
        // -> 输出:         60
        // -> 输出: 50
        // -> 输出:         40
        // -> 输出:     30
        // -> 输出:         20
        printSideways(node.left, depth + 1);
    }

    /** 把树写成一行：空树 "-"，叶子 "4"，一般写成 "根(左,右)"，缺失的孩子记作 "-"。 */
    static String toText(Node node) {
        if (node == null) return "-";
        if (node.left == null && node.right == null) return String.valueOf(node.key);
        return node.key + "(" + toText(node.left) + "," + toText(node.right) + ")";
    }

    // ---------------------------------------------------------------- 2. 插入

    /**
     * 递归插入：返回这棵子树（可能换了指向）的根，沿途把比较过的键记进 trace。
     * [复杂度] 时间 O(h)，额外空间 O(h)（递归栈）
     */
    static Node insertRec(Node node, int key, StringBuilder trace) {
        if (node == null) {
            trace.append("空位");
            return new Node(key);                     // 走到空位：新节点就安在这里
        }
        trace.append(node.key).append(" → ");
        if (key < node.key) node.left = insertRec(node.left, key, trace);          // 小于：去左子树找空位
        else if (key > node.key) node.right = insertRec(node.right, key, trace);   // 大于：去右子树找空位
        return node;                                  // 等于：什么都不做。BST 的键互不相同，不插入重复的键
    }

    /**
     * 迭代插入：从根一路往下找，孩子为 null 的那一侧就是新节点的位置。已存在则原样返回。
     * [复杂度] 时间 O(h)，额外空间 O(1)。基准计时（树有几万个节点、退化成链）用的是这一版
     */
    static Node insertIter(Node root, int key) {
        if (root == null) return new Node(key);       // 空树：新节点就是根
        Node cur = root;
        while (true) {
            compares++;
            if (key == cur.key) return root;          // 已存在
            boolean left = key < cur.key;
            Node child = left ? cur.left : cur.right;
            if (child == null) {                      // [避坑] 必须停在“空位的父亲”上才能挂新节点；cur 自己走到 null 就找不到回去的路了
                if (left) cur.left = new Node(key);
                else cur.right = new Node(key);
                return root;
            }
            cur = child;
        }
    }

    static int size(Node node) {                      // [复杂度] 时间 O(n)，额外空间 O(h)
        return node == null ? 0 : 1 + size(node.left) + size(node.right);
    }

    static void demoInsert() {
        Node root = null;
        for (int key : new int[]{50, 30, 70, 20, 40}) root = insertRec(root, key, new StringBuilder());
        var trace = new StringBuilder();
        root = insertRec(root, 45, trace);
        System.out.println("递归插入 45：从根出发比较 " + trace + "，小往左、大往右，每一步只走一边");
        // -> 输出: 递归插入 45：从根出发比较 50 → 30 → 40 → 空位，小往左、大往右，每一步只走一边
        System.out.println("  结果：" + toText(root));
        // -> 输出:   结果：50(30(20,40(-,45)),70)
        Node byLoop = null;
        for (int key : new int[]{50, 30, 70, 20, 40, 45}) byLoop = insertIter(byLoop, key);
        System.out.println("迭代版按同样的顺序插入，得到同一棵树：" + toText(byLoop).equals(toText(root)));
        // -> 输出: 迭代版按同样的顺序插入，得到同一棵树：true
        root = insertRec(root, 45, new StringBuilder());
        System.out.println("再插入 45：已经存在，什么都不做，节点数仍是 " + size(root));
        // -> 输出: 再插入 45：已经存在，什么都不做，节点数仍是 6
    }

    // ---------------------------------------------------------------- 3. 删除

    /**
     * 删除：返回删除后这棵子树的新根。先像查找一样找到节点，再分三种情况。
     * [复杂度] 时间 O(h)，额外空间 O(h)（递归栈）
     */
    static Node delete(Node node, int key) {
        if (node == null) return null;                // 没有这个键：原样返回
        if (key < node.key) node.left = delete(node.left, key);
        else if (key > node.key) node.right = delete(node.right, key);
        else if (node.left == null || node.right == null) {
            return node.left == null ? node.right : node.left;   // 情况 1、2：叶子（返回 null）或只有一个孩子（孩子顶上来）
        } else {
            // 情况 3：两个孩子都在。用右子树里最小的节点（后继）的键覆盖自己，再去右子树里删掉那个后继。
            // [原理] 后继在右子树里，所以比左子树的所有键都大；它又是右子树里最小的，所以比右子树的其他键都小，
            //        换上来不破坏 BST 性质。而且后继没有左孩子，删它一定落在情况 1、2，不会再递归到情况 3。
            node.key = min(node.right).key;
            node.right = delete(node.right, node.key);
        }
        return node;
    }

    /** 最小键：一路向左走到底。[复杂度] 时间 O(h)，额外空间 O(1) */
    static Node min(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    static void demoDelete() {
        Node root = null;
        for (int key : new int[]{50, 30, 70, 20, 40, 60, 80}) root = insertIter(root, key);
        System.out.println("删除前：" + toText(root));
        // -> 输出: 删除前：50(30(20,40),70(60,80))
        root = delete(root, 20);
        System.out.println("删 20（叶子）：直接摘掉 → " + toText(root));
        // -> 输出: 删 20（叶子）：直接摘掉 → 50(30(-,40),70(60,80))
        root = delete(root, 30);
        System.out.println("删 30（只有右孩子 40）：孩子顶上来接替它 → " + toText(root));
        // -> 输出: 删 30（只有右孩子 40）：孩子顶上来接替它 → 50(40,70(60,80))
        root = delete(root, 50);
        System.out.println("删 50（有两个孩子）：用右子树里最小的 60 顶替，再去右子树里删掉 60 → " + toText(root));
        // -> 输出: 删 50（有两个孩子）：用右子树里最小的 60 顶替，再去右子树里删掉 60 → 60(40,70(-,80))
        root = delete(root, 99);
        System.out.println("删 99（不存在）：原样返回 → " + toText(root));
        // -> 输出: 删 99（不存在）：原样返回 → 60(40,70(-,80))
    }

    // ---------------------------------------------------------------- 4. 退化

    /** 高度（节点数口径，空树为 0）：层序遍历数层数。不用递归，链状的树再长也不怕栈溢出。[复杂度] 时间 O(n)，额外空间 O(w)，w 为最宽一层的节点数 */
    static int height(Node root) {
        int h = 0;
        java.util.ArrayDeque<Node> queue = new java.util.ArrayDeque<>();
        if (root != null) queue.add(root);
        while (!queue.isEmpty()) {
            h++;
            for (int k = queue.size(); k > 0; k--) {
                Node node = queue.poll();
                if (node.left != null) queue.add(node.left);
                if (node.right != null) queue.add(node.right);
            }
        }
        return h;
    }

    static void demoDegenerate() {
        Node chain = ascendingBst(7);
        System.out.println("按升序插入 1 到 7：每个新键都是当前最大的，只能一路向右 → " + toText(chain) + "，高度 " + height(chain));
        // -> 输出: 按升序插入 1 到 7：每个新键都是当前最大的，只能一路向右 → 1(-,2(-,3(-,4(-,5(-,6(-,7))))))，高度 7
        Node wide = null;
        for (int k : new int[]{4, 2, 6, 1, 3, 5, 7}) wide = insertIter(wide, k);
        System.out.println("同样的 7 个键按 4 2 6 1 3 5 7 插入 → " + toText(wide) + "，高度 " + height(wide) + "：键相同，顺序不同，高度差了一倍多");
        // -> 输出: 同样的 7 个键按 4 2 6 1 3 5 7 插入 → 4(2(1,3),6(5,7))，高度 3：键相同，顺序不同，高度差了一倍多
        System.out.printf("%8s %12s %12s %12s %12s%n", "n", "升序 BST", "随机 BST", "升序 AVL", "log2(n)+1");
        // -> 输出:        n       升序 BST       随机 BST       升序 AVL    log2(n)+1
        for (int n : new int[]{7, 127, 1023, 10_000}) {
            Integer[] order = java.util.stream.IntStream.rangeClosed(1, n).boxed().toArray(Integer[]::new);
            java.util.Collections.shuffle(java.util.Arrays.asList(order), new java.util.Random(42));   // 固定种子：每次运行结果相同
            Node random = null;
            for (int k : order) random = insertIter(random, k);
            AvlNode avl = null;
            for (int k = 1; k <= n; k++) avl = avlInsert(avl, k, new java.util.ArrayList<>());
            System.out.printf("%8d %12d %12d %12d %12d%n", n, height(ascendingBst(n)), height(random), avl.height, 32 - Integer.numberOfLeadingZeros(n));
            // -> 输出:        7            7            4            3            3
            // -> 输出:      127          127           15            7            7
            // -> 输出:     1023         1023           19           10           10
            // -> 输出:    10000        10000           30           14           14
        }
        // [避坑] “BST 的操作是 O(log n)”只在树平衡时成立。很多真实数据本身就是有序的（时间戳、自增 id、按名字排序的输入），
        //        逐个插入就是最坏情况：查找退化成链表上的线性查找 O(n)。第 6 节的 AVL 就是为了堵住这个漏洞。
        System.out.println("最后一列是高度的理论下限（节点把每一层都铺满时才能取到）：BST 的操作是 O(h)，只有树平衡时才约等于 O(log n)");
        // -> 输出: 最后一列是高度的理论下限（节点把每一层都铺满时才能取到）：BST 的操作是 O(h)，只有树平衡时才约等于 O(log n)
    }

    /** 按升序插入 1..n 得到的朴素 BST：每个新键都是当前最大的，结果是一条向右的链。 */
    static Node ascendingBst(int n) {
        Node root = null;
        for (int k = 1; k <= n; k++) root = insertIter(root, k);
        return root;
    }

    // ---------------------------------------------------------------- 5. 应用

    /**
     * 第 k 小：中序是升序，所以答案就是中序的第 k 个。用显式栈（第 10 课的迭代中序），走到第 k 个就停。
     * [复杂度] 时间 O(h + k)，额外空间 O(h)
     */
    static int kthSmallest(Node root, int k) {
        java.util.Deque<Node> stack = new java.util.ArrayDeque<>();
        Node cur = root;
        while (cur != null || !stack.isEmpty()) {
            while (cur != null) {                     // 一路向左，沿途入栈
                stack.push(cur);
                cur = cur.left;
            }
            cur = stack.pop();                        // 弹出来的就是中序的下一个节点
            if (--k == 0) return cur.key;
            cur = cur.right;
        }
        throw new IllegalArgumentException("k 超出了节点数");
    }

    /**
     * 区间搜索：收集所有满足 low <= key <= high 的键，结果天然升序。
     * 不在区间内的那一侧子树整棵剪掉（例如 node.key <= low 时，左子树里的键只会更小）。
     * [复杂度] 时间 O(h + m)，m 为结果个数；额外空间 O(h + m)
     */
    static void rangeSearch(Node node, int low, int high, java.util.List<Integer> out) {
        if (node == null) return;
        if (low < node.key) rangeSearch(node.left, low, high, out);       // 左子树里可能还有 >= low 的键
        if (low <= node.key && node.key <= high) out.add(node.key);
        if (node.key < high) rangeSearch(node.right, low, high, out);     // 右子树里可能还有 <= high 的键
    }

    /** 错误示范：只比较每一对父子。[复杂度] 时间 O(n)，额外空间 O(h) */
    static boolean isValidWrong(Node node) {
        if (node == null) return true;
        if (node.left != null && node.left.key >= node.key) return false;
        if (node.right != null && node.right.key <= node.key) return false;
        return isValidWrong(node.left) && isValidWrong(node.right);
    }

    /**
     * 正确做法：每个键必须落在开区间 (min, max) 里。往左走时收紧上界（上界 = 当前键），往右走时收紧下界。
     * [复杂度] 时间 O(n)，额外空间 O(h)
     * [避坑] 上下界用 long：键可以就是 Integer.MIN_VALUE 或 Integer.MAX_VALUE，int 装不下“比它还小 / 还大”的边界。
     */
    static boolean isValid(Node node, long min, long max) {
        if (node == null) return true;
        if (node.key <= min || node.key >= max) return false;
        return isValid(node.left, min, node.key) && isValid(node.right, node.key, max);
    }

    /** 手工拼一棵任意形状的树（可以不是 BST），用来造反例。 */
    static Node node(int key, Node left, Node right) {
        Node n = new Node(key);
        n.left = left;
        n.right = right;
        return n;
    }

    static void demoApplications() {
        Node root = null;
        for (int key : new int[]{50, 30, 70, 20, 40, 60, 80}) root = insertIter(root, key);
        System.out.println("树：" + toText(root) + "，中序 " + inorder(root));
        // -> 输出: 树：50(30(20,40),70(60,80))，中序 [20, 30, 40, 50, 60, 70, 80]
        System.out.println("第 1 小 = " + kthSmallest(root, 1) + "，第 4 小 = " + kthSmallest(root, 4) + "，第 7 小 = " + kthSmallest(root, 7) + "：都是中序里的第 k 个");
        // -> 输出: 第 1 小 = 20，第 4 小 = 50，第 7 小 = 80：都是中序里的第 k 个
        var inRange = new java.util.ArrayList<Integer>();
        var none = new java.util.ArrayList<Integer>();
        rangeSearch(root, 25, 60, inRange);
        rangeSearch(root, 100, 200, none);
        System.out.println("区间 [25, 60] 内的键：" + inRange + "；区间 [100, 200]：" + none);
        // -> 输出: 区间 [25, 60] 内的键：[30, 40, 50, 60]；区间 [100, 200]：[]
        Node bad = node(10, node(5, null, null), node(15, node(6, null, null), node(20, null, null)));
        System.out.println("验证 " + toText(bad) + " 是不是 BST：只比较每对父子 → " + isValidWrong(bad) + "（错：6 在 10 的右子树里，却比 10 小）");
        // -> 输出: 验证 10(5,15(6,20)) 是不是 BST：只比较每对父子 → true（错：6 在 10 的右子树里，却比 10 小）
        System.out.println("  带上下界 → " + isValid(bad, Long.MIN_VALUE, Long.MAX_VALUE) + "；对合法的 " + toText(root) + " → " + isValid(root, Long.MIN_VALUE, Long.MAX_VALUE));
        // -> 输出:   带上下界 → false；对合法的 50(30(20,40),70(60,80)) → true
    }

    // ---------------------------------------------------------------- 6. AVL

    /** AVL 节点：比 BST 节点多存一个 height（以它为根的子树的高度，叶子为 1，空树为 0）。 */
    static class AvlNode {
        int key;
        AvlNode left, right;
        int height = 1;

        AvlNode(int key) {
            this.key = key;
        }
    }

    static int h(AvlNode n) {
        return n == null ? 0 : n.height;
    }

    /** 平衡因子 = 左子树高度 − 右子树。AVL 只允许 -1、0、1。 */
    static int factor(AvlNode n) {
        return h(n.left) - h(n.right);
    }

    static void update(AvlNode n) {
        n.height = 1 + Math.max(h(n.left), h(n.right));
    }

    /** 右旋（治“左边太重”）：左孩子 a 升上来当根，原根 z 降为 a 的右孩子；a 原来的右孩子转交给 z 当左孩子。[复杂度] O(1) 时间，O(1) 空间 */
    static AvlNode rotateRight(AvlNode z) {
        AvlNode a = z.left;
        z.left = a.right;
        a.right = z;
        update(z);                                    // 先更新矮的 z，再更新高的 a：a 的高度依赖 z 的新高度
        update(a);
        return a;
    }

    /** 左旋（治“右边太重”）：与右旋完全对称。 */
    static AvlNode rotateLeft(AvlNode a) {
        AvlNode z = a.right;
        a.right = z.left;
        z.left = a;
        update(a);
        update(z);
        return z;
    }

    /**
     * AVL 插入：先按 BST 的规矩插进去；在递归返回的路上（从新节点的父亲一路往根）更新高度、检查平衡因子，
     * 绝对值到 2 就旋转。旋转之后这棵子树的高度恢复成插入前的高度，所以再往上的祖先都不用再动——插入最多做一次旋转。
     * [复杂度] 时间 O(log n)，额外空间 O(log n)（递归栈）
     */
    static AvlNode avlInsert(AvlNode node, int key, java.util.List<String> log) {
        if (node == null) return new AvlNode(key);
        if (key < node.key) node.left = avlInsert(node.left, key, log);
        else if (key > node.key) node.right = avlInsert(node.right, key, log);
        else return node;                             // 已存在
        update(node);
        int f = factor(node);
        if (f > 1 && key < node.left.key) {           // LL：新键落在左孩子的左子树，左边是一条直线 → 对自己右旋
            log.add("LL：右旋 " + node.key);
            return rotateRight(node);
        }
        if (f < -1 && key > node.right.key) {         // RR：新键落在右孩子的右子树 → 对自己左旋
            log.add("RR：左旋 " + node.key);
            return rotateLeft(node);
        }
        if (f > 1) {                                  // LR：新键落在左孩子的右子树，是一条折线 → 先把左孩子左旋掰直，再对自己右旋
            log.add("LR：先左旋 " + node.left.key + "，再右旋 " + node.key);
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (f < -1) {                                 // RL：与 LR 对称
            log.add("RL：先右旋 " + node.right.key + "，再左旋 " + node.key);
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    static String toText(AvlNode node) {
        if (node == null) return "-";
        if (node.left == null && node.right == null) return String.valueOf(node.key);
        return node.key + "(" + toText(node.left) + "," + toText(node.right) + ")";
    }

    static void demoAvl() {
        System.out.println("平衡因子 = 左子树高度 − 右子树；AVL 要求每个节点的平衡因子只能是 -1、0、1，一旦变成 ±2 就旋转");
        // -> 输出: 平衡因子 = 左子树高度 − 右子树；AVL 要求每个节点的平衡因子只能是 -1、0、1，一旦变成 ±2 就旋转
        System.out.println("四种旋转（每个例子只插入 3 个键，结果都是 2(1,3)）：");
        // -> 输出: 四种旋转（每个例子只插入 3 个键，结果都是 2(1,3)）：
        for (int[] keys : new int[][]{{3, 2, 1}, {1, 2, 3}, {3, 1, 2}, {1, 3, 2}}) {
            AvlNode root = null;
            var log = new java.util.ArrayList<String>();
            for (int key : keys) root = avlInsert(root, key, log);
            System.out.println("  插入 " + java.util.Arrays.toString(keys) + "：" + String.join("，", log) + " → " + toText(root));
            // -> 输出:   插入 [3, 2, 1]：LL：右旋 3 → 2(1,3)
            // -> 输出:   插入 [1, 2, 3]：RR：左旋 1 → 2(1,3)
            // -> 输出:   插入 [3, 1, 2]：LR：先左旋 1，再右旋 3 → 2(1,3)
            // -> 输出:   插入 [1, 3, 2]：RL：先右旋 3，再左旋 1 → 2(1,3)
        }
        AvlNode root = null;
        var log = new java.util.ArrayList<String>();
        int rotations = 0;
        System.out.println("按升序插入 1 到 7（朴素 BST 会变成高度 7 的链），只在发生旋转时打印：");
        // -> 输出: 按升序插入 1 到 7（朴素 BST 会变成高度 7 的链），只在发生旋转时打印：
        for (int key = 1; key <= 7; key++) {
            log.clear();
            root = avlInsert(root, key, log);
            rotations += log.size();
            if (!log.isEmpty()) {
                System.out.println("  插入 " + key + " 后：" + String.join("，", log) + " → " + toText(root));
                // -> 输出:   插入 3 后：RR：左旋 1 → 2(1,3)
                // -> 输出:   插入 5 后：RR：左旋 3 → 2(1,4(3,5))
                // -> 输出:   插入 6 后：RR：左旋 2 → 4(2(1,3),5(-,6))
                // -> 输出:   插入 7 后：RR：左旋 5 → 4(2(1,3),6(5,7))
            }
        }
        System.out.println("最终高度 " + root.height + "（朴素 BST 是 7）：一共做了 " + rotations + " 次旋转，插入的时间是 O(log n)");
        // -> 输出: 最终高度 3（朴素 BST 是 7）：一共做了 4 次旋转，插入的时间是 O(log n)
    }

    // ---------------------------------------------------------------- 7. 红黑树、TreeMap、B 树

    static void demoTreeMap() {
        // [语法] TreeMap<K, V> 是按键排序的 Map：构造时不传 Comparator 就用键的自然顺序（Integer 从小到大）。
        // [原理] JDK 的 TreeMap 是红黑树：containsKey / get / put / remove 都保证 O(log n)，迭代按键升序。
        var map = new java.util.TreeMap<Integer, String>();
        for (int key : new int[]{50, 30, 70, 20, 40, 60, 80}) map.put(key, "v" + key);
        System.out.println("TreeMap 按键的升序迭代：" + map.keySet() + "（HashMap 不保证顺序）");
        // -> 输出: TreeMap 按键的升序迭代：[20, 30, 40, 50, 60, 70, 80]（HashMap 不保证顺序）
        System.out.println("firstKey / lastKey = " + map.firstKey() + " / " + map.lastKey() + "；floorKey(65) = " + map.floorKey(65)
                + "（<= 65 的最大键）；ceilingKey(65) = " + map.ceilingKey(65) + "（>= 65 的最小键）");
        // -> 输出: firstKey / lastKey = 20 / 80；floorKey(65) = 60（<= 65 的最大键）；ceilingKey(65) = 70（>= 65 的最小键）
        // [注意] headMap / tailMap / subMap 返回的是“视图”而不是拷贝：区间端点默认左闭右开，原 map 改了视图也跟着变。
        System.out.println("headMap(50) = " + map.headMap(50).keySet() + "；tailMap(60) = " + map.tailMap(60).keySet()
                + "；subMap(30, 70) = " + map.subMap(30, 70).keySet() + "  ← 端点默认左闭右开");
        // -> 输出: headMap(50) = [20, 30, 40]；tailMap(60) = [60, 70, 80]；subMap(30, 70) = [30, 40, 50, 60]  ← 端点默认左闭右开
        String old = map.put(40, "new");
        // [避坑] TreeMap 用 compareTo（或 Comparator）判断“是不是同一个键”：比较结果为 0 就是同一个键，与 equals 无关。
        //        所以 null 键会抛 NullPointerException（没法比较大小）；值可以是 null，所以“get 返回 null”不等于“键不存在”。
        System.out.println("put(40, new) 返回被覆盖的旧值 " + old + "，size 仍是 " + map.size() + "；get(35) = " + map.get(35));
        // -> 输出: put(40, new) 返回被覆盖的旧值 v40，size 仍是 7；get(35) = null
        try {
            map.put(null, "x");
        } catch (NullPointerException e) {
            System.out.println("put(null, x) 抛 " + e.getClass().getSimpleName() + "：null 键没法比较大小");
            // -> 输出: put(null, x) 抛 NullPointerException：null 键没法比较大小
        }
        var set = new java.util.TreeSet<>(map.keySet());
        System.out.println("TreeSet 就是只存键的同一棵红黑树：floor(65) = " + set.floor(65) + "，ceiling(65) = " + set.ceiling(65)
                + "，重复 add(30) 返回 " + set.add(30));
        // -> 输出: TreeSet 就是只存键的同一棵红黑树：floor(65) = 60，ceiling(65) = 70，重复 add(30) 返回 false
        // [对比] AVL 更矮，查找更快；但删除之后可能要从下往上一路旋转到根。红黑树插入最多 2 次旋转、删除最多 3 次，
        //        其余靠改颜色修复，增删多时更快，所以 JDK 的 TreeMap / TreeSet、C++ 的 std::map 都选它。
        System.out.println("AVL 更矮所以查找更快，但删除后可能一路旋转到根；红黑树插入最多 2 次旋转、删除最多 3 次，增删多时更快");
        // -> 输出: AVL 更矮所以查找更快，但删除后可能一路旋转到根；红黑树插入最多 2 次旋转、删除最多 3 次，增删多时更快
        System.out.println("B 树 / B+ 树：每个节点有很多孩子、整棵树很矮，一个节点对应一个磁盘页，磁盘和数据库索引（如 MySQL 的 InnoDB）用它来减少读盘次数");
        // -> 输出: B 树 / B+ 树：每个节点有很多孩子、整棵树很矮，一个节点对应一个磁盘页，磁盘和数据库索引（如 MySQL 的 InnoDB）用它来减少读盘次数
    }

    // ---------------------------------------------------------------- 基准计时

    /** 接收计时任务的计算结果，防止 JIT 把“没人用的计算”整段删除（见 bench()）。 */
    static volatile long sink;

    /** 朴素 BST 的完整流程（计时用）：升序插入 1..n，再把每个键各查一次。返回累计比较次数，并把次数和高度记进两个字段（两者都与机器无关）。 */
    static long lastBstCompares;
    static int lastBstHeight;

    static long bstBuildAndSearch(int n) {
        compares = 0;
        Node root = ascendingBst(n);                  // 插入的比较次数也计进来：insertIter 里每访问一个节点 compares 加 1
        lastBstHeight = height(root);
        for (int k = 1; k <= n; k++) contains(root, k);
        return lastBstCompares = compares;
    }

    /** TreeMap 的同一套流程（计时用，自然顺序，不计数）。 */
    static long treeMapBuildAndSearch(int n) {
        var map = new java.util.TreeMap<Integer, Integer>();
        for (int k = 1; k <= n; k++) map.put(k, k);
        long hits = 0;
        for (int k = 1; k <= n; k++) if (map.containsKey(k)) hits++;
        return hits;
    }

    /** TreeMap 的比较次数：换成一个会计数的 Comparator，TreeMap 每访问一个节点就调用它一次，所以调用次数 = 比较次数。 */
    static long treeCompares;

    static long treeMapComparisons(int n) {
        treeCompares = 0;
        var map = new java.util.TreeMap<Integer, Integer>((a, b) -> {
            treeCompares++;
            return Integer.compare(a, b);
        });
        for (int k = 1; k <= n; k++) map.put(k, k);
        for (int k = 1; k <= n; k++) map.containsKey(k);
        return treeCompares;
    }

    /**
     * 基准计时（./jw bench 11）：按升序插入 n 个键，再把每个键各查找一次，朴素 BST（迭代插入 + 迭代查找）对比 TreeMap。
     *
     * <p>[注意] 绝对毫秒数与机器、JVM 预热有关，每次都不一样，所以下面的标注是“输出示意”。
     *           要看的是规律：朴素 BST 被升序输入弄成了一条链（高度就是 n），n 翻倍时比较次数 ×4、耗时约 ×4；
     *           TreeMap（红黑树）的高度保持在 log n 量级，比较次数只 ×2 略多。比较次数与机器无关，是最硬的证据。
     */
    static void bench() {
        System.out.println("基准计时：按升序插入 n 个键，再把每个键各查找一次；每个规模跑 5 次取中位数（毫秒）");
        // -> 输出示意: 基准计时：按升序插入 n 个键，再把每个键各查找一次；每个规模跑 5 次取中位数（毫秒）
        System.out.printf("%7s %11s %13s %16s %10s %13s %14s%n", "n", "BST height", "BST compares", "TreeMap compares", "BST ms", "TreeMap ms", "BST ms / TreeMap ms");
        // -> 输出示意:       n  BST height  BST compares TreeMap compares     BST ms    TreeMap ms BST ms / TreeMap ms
        long prevBstCmp = 0, prevMapCmp = 0;
        double prevBstMs = 0, prevMapMs = 0;
        var cmpTrend = new java.util.ArrayList<String>();
        var timeTrend = new java.util.ArrayList<String>();
        for (int n : new int[]{2_000, 4_000, 8_000, 16_000}) {
            // 只在第一个规模上预热：之后两段代码都已被 JIT 编译，换数据规模不用重新预热（见第 12 课）
            int warmMillis = n == 2_000 ? 300 : 0;
            double bstMs = medianMillis(() -> sink += bstBuildAndSearch(n), warmMillis);
            double mapMs = medianMillis(() -> sink += treeMapBuildAndSearch(n), warmMillis);
            long bstCmp = lastBstCompares;            // 计时的那几遍里每一遍的比较次数都相同，直接读最后一次的
            int bstHeight = lastBstHeight;
            long mapCmp = treeMapComparisons(n);
            System.out.printf("%7d %11d %13d %16d %10.3f %13.3f %14.1f%n", n, bstHeight, bstCmp, mapCmp, bstMs, mapMs, bstMs / mapMs);
            // -> 输出示意:    2000        2000       4000000            53726      5.209         0.094           55.2
            // -> 输出示意:    4000        4000      16000000           119396     19.516         0.229           85.1
            // -> 输出示意:    8000        8000      64000000           262730     78.486         0.517          151.7
            // -> 输出示意:   16000       16000     256000000           573392    323.516         1.415          228.6
            if (prevBstCmp > 0) {
                cmpTrend.add(String.format(java.util.Locale.ROOT, "×%.2f / ×%.2f", bstCmp / (double) prevBstCmp, mapCmp / (double) prevMapCmp));
                timeTrend.add(String.format(java.util.Locale.ROOT, "×%.1f / ×%.1f", bstMs / prevBstMs, mapMs / prevMapMs));
            }
            prevBstCmp = bstCmp;
            prevMapCmp = mapCmp;
            prevBstMs = bstMs;
            prevMapMs = mapMs;
        }
        System.out.println("结论：n 每翻一倍，比较次数的倍数（朴素 BST / TreeMap）依次是 " + String.join("、", cmpTrend)
                + "；耗时的倍数依次是 " + String.join("、", timeTrend) + "。朴素 BST 退化成链表后是 O(n^2)，TreeMap（红黑树）始终是 O(n log n)");
        // -> 输出示意: 结论：n 每翻一倍，比较次数的倍数（朴素 BST / TreeMap）依次是 ×4.00 / ×2.22、×4.00 / ×2.20、×4.00 / ×2.18；耗时的倍数依次是 ×3.7 / ×2.4、×4.0 / ×2.3、×4.1 / ×2.7。朴素 BST 退化成链表后是 O(n^2)，TreeMap（红黑树）始终是 O(n log n)
    }

    /** 先空跑 warmMillis 毫秒等 JIT 预热，再跑 5 次取中位数。[原理] 不预热测到的是解释执行的速度，数据没法比；取中位数是为了不被操作系统的偶尔抖动带偏。 */
    static double medianMillis(Runnable task, int warmMillis) {
        long warmupEnd = System.nanoTime() + warmMillis * 1_000_000L;
        while (System.nanoTime() < warmupEnd) {
            task.run();
        }
        double[] samples = new double[5];
        for (int k = 0; k < samples.length; k++) {
            long start = System.nanoTime();
            task.run();
            samples[k] = (System.nanoTime() - start) / 1_000_000.0;
        }
        java.util.Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    /*
     * 本课速记卡片（Cheat Sheet）
     * 1. BST：左子树 < 根 < 右子树，中序是升序；查找、插入、删除都是 O(h)。
     * 2. h 取决于树的形状：升序插入会退化成链表，h = n；随机顺序好得多，但不改变最坏情况。
     * 3. 删除分三种情况：叶子、只有一个孩子（孩子顶上来）、两个孩子（用右子树的最小键顶替，再删后继）。
     * 4. 验证 BST 必须带上下界：只比较父子会漏掉“孙子违反祖先”的情况；上下界用 long。
     * 5. AVL：平衡因子只能是 -1、0、1，四种旋转 LL 右旋、RR 左旋、LR、RL；工程上用红黑树（TreeMap / TreeSet）。
     * 6. 下一课：12_heap_priority_queue（只需要最值时，用堆代替有序的树）。
     */
}
