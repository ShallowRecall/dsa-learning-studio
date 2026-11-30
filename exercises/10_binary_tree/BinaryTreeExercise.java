// [练习 10] 二叉树与遍历：DFS 与 BFS
// 要求：
//   已给出、不要改：TreeNode 节点类、build(...) 按层序建树、toText(...) 把一棵树写成一行文字。
//   1. preorder(root)：前序遍历（根 → 左 → 右），按访问顺序返回节点值列表；空树返回空列表。
//   2. inorder(root)：中序遍历（左 → 根 → 右），按访问顺序返回节点值列表；空树返回空列表。
//   3. levelOrder(root)：层序遍历，每一层一个列表、层内从左到右；返回 List<List<Integer>>。
//      空树返回空列表（不是 null）；只有一个节点时是 [[值]]。
//   4. maxDepth(root)：最大深度 = 根到最远叶子的路径上的节点数；空树为 0。
//   5. isSymmetric(root)：判断是否轴对称（左子树与右子树互为镜像）；空树返回 true，单节点返回 true。
//      注意比较的是 a.left 与 b.right、a.right 与 b.left，而且节点值也必须相等。
//   6. buildFromPreIn(preorder, inorder)：由同一棵二叉树（值互不相同）的前序、中序遍历重建这棵树，返回它的根。
//      两个数组长度相同；长度为 0 时返回 null。只保证遍历顺序对不够，树的结构（谁是谁的左孩子、右孩子）必须完全正确。
// 提示：
//   - 递归遍历的出口是“空树什么都不做”；三种遍历只在“把根加入列表”的位置上不同。
//   - 层序遍历用队列（ArrayDeque 实现了 Queue 接口）：每轮先记下 queue.size()，它就是这一层的节点数。
//   - maxDepth：对左右子树各问一次同样的问题，取较大者加 1。
//   - isSymmetric：写一个辅助函数 mirror(a, b) 判断两棵子树是否互为镜像：两个都空 → 是；只有一个空 → 不是。
//   - buildFromPreIn：前序的第一个元素是根；在中序里找到它，左边是左子树、右边是右子树；
//     左子树的节点数告诉你，前序里紧跟在根后面的那么多个元素属于左子树。
//     用哈希表记住“值 → 中序下标”，再用下标区间递归，可以做到 O(n)。
//   - 判题测试在 BinaryTreeExerciseTest.java（只读，不要修改）：./jw test 10
public class BinaryTreeExercise {

    /** 二叉树节点（已给出，不要改） */
    public static class TreeNode {
        public int val;
        public TreeNode left, right;

        public TreeNode(int val) {
            this.val = val;
        }
    }

    /** 按层序数组建树（已给出，不要改）：null 表示空位；与 LeetCode 的写法一致——空节点不在数组里占孩子槽位。 */
    public static TreeNode build(Integer... levelOrder) {
        if (levelOrder.length == 0 || levelOrder[0] == null) {
            return null;
        }
        TreeNode root = new TreeNode(levelOrder[0]);
        java.util.ArrayDeque<TreeNode> queue = new java.util.ArrayDeque<>();
        queue.add(root);
        int i = 1;
        while (!queue.isEmpty() && i < levelOrder.length) {
            TreeNode node = queue.poll();
            if (i < levelOrder.length && levelOrder[i] != null) {
                node.left = new TreeNode(levelOrder[i]);
                queue.add(node.left);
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

    /** 把树写成一行（已给出，不要改）：空树 "-"，叶子 "4"，一般 "根(左,右)"，缺失的孩子记作 "-"，例如 1(2(4,5),3(-,6))。 */
    public static String toText(TreeNode root) {
        if (root == null) {
            return "-";
        }
        if (root.left == null && root.right == null) {
            return String.valueOf(root.val);
        }
        return root.val + "(" + toText(root.left) + "," + toText(root.right) + ")";
    }

    /** 要求 1：前序遍历（根 → 左 → 右） */
    public static java.util.List<Integer> preorder(TreeNode root) {
        // TODO: 请补全实现
        return new java.util.ArrayList<>();
    }

    /** 要求 2：中序遍历（左 → 根 → 右） */
    public static java.util.List<Integer> inorder(TreeNode root) {
        // TODO: 请补全实现
        return new java.util.ArrayList<>();
    }

    /** 要求 3：层序遍历，每一层一个列表 */
    public static java.util.List<java.util.List<Integer>> levelOrder(TreeNode root) {
        // TODO: 请补全实现
        return new java.util.ArrayList<>();
    }

    /** 要求 4：最大深度（根到最远叶子的节点数），空树为 0 */
    public static int maxDepth(TreeNode root) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 5：是否轴对称 */
    public static boolean isSymmetric(TreeNode root) {
        // TODO: 请补全实现
        return false;
    }

    /** 要求 6：由前序 + 中序重建二叉树 */
    public static TreeNode buildFromPreIn(int[] preorder, int[] inorder) {
        // TODO: 请补全实现
        return null;
    }
}
