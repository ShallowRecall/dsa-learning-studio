// [练习 11] 二叉搜索树与平衡之道：插入、查找、删除、第 K 小、验证 BST
// 要求：
//   已给出、不要改：BstNode 节点类、build(...) 建树、inorder(...) 中序遍历、height(...) 求高度。
//   1. insert(root, key)：把 key 插入以 root 为根的二叉搜索树，返回插入后这棵树的根。
//      - key 已经存在时不插入（BST 的键互不相同），树保持原样。
//      - root 为 null（空树）时，新节点就是根。新节点一定挂在“某个节点的空孩子位”上，
//        不要移动任何已有节点；左子树的所有键 < 根 < 右子树的所有键，这一条在插入后必须仍然成立。
//   2. contains(root, key)：判断树里是否有 key；空树返回 false。
//   3. delete(root, key)：从树里删除 key，返回删除后这棵树的根。
//      - key 不存在时原样返回（结构不变）。
//      - 被删节点是叶子：直接摘掉；只有一个孩子：让这个孩子顶上来接替它；
//        有两个孩子：用“右子树中的最小节点（后继）”的键替换自己的键，再去右子树里删掉那个后继节点。
//      - 删掉树里唯一的节点后返回 null；对空树调用返回 null。
//   4. kthSmallest(root, k)：返回第 k 小的键（保证 1 <= k <= 节点数），也就是中序遍历（升序）的第 k 个。
//   5. isValidBst(root)：判断一棵二叉树是不是 BST。空树返回 true。
//      - 每个节点的左子树里“所有”键都必须严格小于它，右子树里“所有”键都必须严格大于它；不允许重复的键。
//      - 传入的树可以是任意形状（不一定是用 insert 建出来的），键可能是 Integer.MIN_VALUE 或 Integer.MAX_VALUE。
// 提示：
//   - 第 1～3 题：每比较一次就往左或往右走一步，时间 O(h)，h 是树高。
//   - 第 3 题按“key < node.key 往左、key > node.key 往右、相等时就地处理”递归，返回值是“这棵子树新的根”；
//     递归调用返回的结果要接回 node.left / node.right。
//   - 第 4 题就是第 10 课的中序遍历，走到第 k 个就停（用显式栈，或者用一个计数器）。
//   - 第 5 题写一个辅助函数 valid(node, min, max)：node 里的所有键必须落在开区间 (min, max) 内；
//     往左走时把上界收紧成 node.key，往右走时把下界收紧成 node.key。上下界请用 long，否则装不下 int 的极值。
//   - 判题测试在 BstExerciseTest.java（只读，不要修改）：./jw test 11
public class BstExercise {

    /** BST 节点（已给出，不要改） */
    public static class BstNode {
        public int key;
        public BstNode left, right;

        public BstNode(int key) {
            this.key = key;
        }
    }

    /** 按顺序把 keys 插入一棵空树（已给出，不要改）：build(50, 30, 70) 等价于 insert(insert(insert(null, 50), 30), 70)。 */
    public static BstNode build(int... keys) {
        BstNode root = null;
        for (int key : keys) {
            root = insert(root, key);
        }
        return root;
    }

    /** 中序遍历（已给出，不要改）：对合法的 BST，结果就是升序。 */
    public static java.util.List<Integer> inorder(BstNode root) {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        collect(root, out);
        return out;
    }

    private static void collect(BstNode node, java.util.List<Integer> out) {
        if (node == null) {
            return;
        }
        collect(node.left, out);
        out.add(node.key);
        collect(node.right, out);
    }

    /** 高度（已给出，不要改）：根到最远叶子的路径上的节点数，空树为 0。 */
    public static int height(BstNode root) {
        return root == null ? 0 : 1 + Math.max(height(root.left), height(root.right));
    }

    /** 要求 1：插入 key（已存在则不插入），返回根 */
    public static BstNode insert(BstNode root, int key) {
        // TODO: 请补全实现
        return null;
    }

    /** 要求 2：树里是否包含 key */
    public static boolean contains(BstNode root, int key) {
        // TODO: 请补全实现
        return false;
    }

    /** 要求 3：删除 key（不存在则原样返回），返回根 */
    public static BstNode delete(BstNode root, int key) {
        // TODO: 请补全实现
        return null;
    }

    /** 要求 4：第 k 小的键（1 <= k <= 节点数） */
    public static int kthSmallest(BstNode root, int k) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 5：是不是合法的 BST（键严格小于 / 严格大于，不允许重复） */
    public static boolean isValidBst(BstNode root) {
        // TODO: 请补全实现
        return false;
    }
}
