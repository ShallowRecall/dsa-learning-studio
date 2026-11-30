// 第 10 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "10",
  compare: {
    id: "tree",
    title: "10. 二叉树节点与递归中序遍历",
    takeaway:
      "六种语言的标准库都没有现成的二叉树节点和遍历，递归写法几乎逐行对应：空孩子什么都不做，否则先递归左子树、再访问根、最后递归右子树。差别在空值的写法（null / nil / None / nullptr）和递归深度上限：Python 默认只允许 1000 层，Go 的栈会自动增长。",
    snippets: {
      java: `// Java：标准库没有现成的树节点，自己写一个类；孩子为 null 表示没有这个孩子
static class TreeNode {
    int val;
    TreeNode left, right;

    TreeNode(int val) {
        this.val = val;
    }
}

// 中序遍历（左 → 根 → 右）：结果放进调用方给的列表里。时间 O(n)，额外空间 O(h)，h 是树高
static void inorder(TreeNode node, List<Integer> out) {
    if (node == null) {
        return; // 递归出口：空树什么都不做
    }
    inorder(node.left, out);
    out.add(node.val); // 左子树走完才轮到根
    inorder(node.right, out);
}`,
      go: `// Go：节点是指针结构体；孩子为 nil 表示没有这个孩子
type TreeNode struct {
	Val         int
	Left, Right *TreeNode
}

// 中序遍历（左 → 根 → 右）。Go 的切片追加可能换底层数组，所以结果用 *[]int 传进来，
// 相当于 Java 里“把 List 引用当参数传进去”
func inorder(node *TreeNode, out *[]int) {
	if node == nil {
		return // 递归出口
	}
	inorder(node.Left, out)
	*out = append(*out, node.Val) // 左子树走完才轮到根
	inorder(node.Right, out)
}`,
      kotlin: `// Kotlin：同样自己声明节点类。可空类型 TreeNode? 直接表达了“可能没有孩子”。
// 注意 val 在 Kotlin 里是关键字，所以字段不能像 Java 那样叫 val，这里改叫 value
class TreeNode(var value: Int, var left: TreeNode? = null, var right: TreeNode? = null)

// 中序遍历（左 → 根 → 右）：参数声明为 TreeNode?，为 null 时直接返回，
// 之后 node 被智能转换成非空类型，才能访问 node.value
fun inorder(node: TreeNode?, out: MutableList<Int>) {
    if (node == null) {
        return // 递归出口
    }
    inorder(node.left, out)
    out.add(node.value) // 左子树走完才轮到根
    inorder(node.right, out)
}`,
      python: `# Python：节点就是一个普通的类，孩子默认为 None，与 Java 的 TreeNode 一一对应
class TreeNode:
    def __init__(self, val=0, left=None, right=None):
        self.val = val
        self.left = left
        self.right = right


def inorder(node, out):
    """中序遍历（左 → 根 → 右）。
    注意：Python 默认只允许递归 1000 层（sys.getrecursionlimit），深的树要改成显式栈。"""
    if node is None:
        return  # 递归出口：用 is None 判断
    inorder(node.left, out)
    out.append(node.val)  # 左子树走完才轮到根
    inorder(node.right, out)`,
      cpp: `// C++：节点用结构体加裸指针，对应 Java 里的两个引用，但内存要自己管理；nullptr 表示没有孩子
struct TreeNode {
    int val;
    TreeNode *left, *right;
    TreeNode(int x) : val(x), left(nullptr), right(nullptr) {}
};

// 中序遍历（左 → 根 → 右）。引用参数 vector<int>& out 相当于 Java 里的 List<Integer> out
void inorder(TreeNode *node, vector<int> &out) {
    if (node == nullptr) {
        return; // 递归出口；溢出时是段错误而不是异常，深的树要改成显式栈
    }
    inorder(node->left, out); // 指针访问成员用 ->，不是 Java 的 .
    out.push_back(node->val); // 左子树走完才轮到根
    inorder(node->right, out);
}`,
      js: `// JS：节点就是一个类（或普通对象），孩子为 null 表示没有这个孩子
class TreeNode {
  constructor(val, left = null, right = null) {
    this.val = val;
    this.left = left;
    this.right = right;
  }
}

// 中序遍历（左 → 根 → 右）。数组自带 push，直接往结果里追加；
// 太深会抛 RangeError: Maximum call stack size exceeded
function inorder(node, out) {
  if (node === null) {
    return; // 递归出口
  }
  inorder(node.left, out);
  out.push(node.val); // 左子树走完才轮到根
  inorder(node.right, out);
}`
    }
  },
  quizzes: [
    {
      q: "一棵树的根是 1，左孩子是 2，右孩子是 3；2 只有右孩子 5，3 只有左孩子 6。下面两行输出依次是？",
      code: `System.out.println(inorder(root));   // 中序：左 → 根 → 右
System.out.println(postorder(root)); // 后序：左 → 右 → 根`,
      options: [
        "[1, 2, 5, 3, 6] 和 [5, 2, 6, 3, 1]",
        "[2, 5, 1, 6, 3] 和 [5, 2, 6, 3, 1]",
        "[2, 5, 1, 3, 6] 和 [5, 6, 2, 3, 1]",
        "[2, 5, 1, 6, 3] 和 [6, 3, 5, 2, 1]"
      ],
      answer: 1,
      explain:
        "这棵树写成一行是 1(2(-,5),3(6,-))。中序先走左子树：2 没有左孩子，访问 2，再访问它的右孩子 5；回到根访问 1；右子树先访问 3 的左孩子 6，再访问 3，得到 [2, 5, 1, 6, 3]。后序要等左右都走完才访问根：5、2、6、3、1。A 的第一行是前序；C 把 6 当成了 3 的右孩子；D 的后序先走了右子树，变成了右 → 左 → 根。"
    },
    {
      q: "关于二叉树的遍历与重建，下面哪种说法是正确的？",
      code: "",
      options: [
        "由前序和后序遍历一定能唯一重建一棵二叉树",
        "层序遍历的额外空间是 O(h)，h 是树高",
        "对 n 个节点、高度为 h 的树做递归中序遍历：时间 O(n)，额外空间 O(h)",
        "任何二叉树的中序遍历结果都是升序的"
      ],
      answer: 2,
      explain:
        "C 对：每个节点恰好访问一次；递归栈最深时是从根到最远叶子的一条路径，长度就是树的高度 h。A 错：一个节点只有一个孩子时，前序和后序都说明不了它是左孩子还是右孩子，例如 1(-,2(3,-)) 与 1(-,2(-,3)) 的前序、后序完全相同，只有中序不同。B 错：层序遍历的队列最多要装下最宽一层的全部节点，是 O(w)，满二叉树的最后一层约有 n/2 个节点。D 错：只有二叉搜索树（左小右大）的中序才是升序，普通二叉树没有这个保证。"
    }
  ]
};
