// 第 11 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "11",
  compare: {
    id: "bst",
    title: "11. BST 的查找与插入",
    takeaway:
      "BST 的查找与插入是同一条路：小于往左、大于往右，插入只是在走到空位时挂上新节点。六种语言的写法几乎逐行对应，差别只在语法：Go 没有三目运算符，C++ 用指针和 ->，Kotlin、Python、JS 用各自的条件表达式。真实项目里优先用平衡树容器：Java 的 TreeMap、C++ 的 std::map。",
    snippets: {
      java: `// Java：标准库没有现成的 BST 节点（TreeMap 是红黑树），自己写一个
static class Node {
    int key;
    Node left, right;
    Node(int key) { this.key = key; }
}
// 查找：小往左、大往右，走到空位就是没有。时间 O(h)，额外空间 O(1)
static boolean contains(Node root, int key) {
    for (Node cur = root; cur != null; cur = key < cur.key ? cur.left : cur.right) {
        if (key == cur.key) return true;
    }
    return false;
}
// 插入：递归函数返回“这棵子树新的根”，返回值要接回 node.left / node.right；已存在则什么都不做
static Node insert(Node node, int key) {
    if (node == null) return new Node(key);
    if (key < node.key) node.left = insert(node.left, key);
    else if (key > node.key) node.right = insert(node.right, key);
    return node;
}`,
      go: `// Go：标准库没有有序 map，BST 要自己写；Node 是指针结构体，空孩子是 nil
type Node struct {
	Key         int
	Left, Right *Node
}

func contains(root *Node, key int) bool { // 查找：小往左、大往右；Go 没有三目运算符，选方向只能写 if
	cur := root                                 // cur 声明在循环外：循环结束时还要用它判断是命中还是走到 nil
	for cur != nil && cur.Key != key {
		if key < cur.Key {
			cur = cur.Left
		} else {
			cur = cur.Right
		}
	}
	return cur != nil
}

func insert(node *Node, key int) *Node { // 插入：与 Java 一样返回“这棵子树新的根”，nil 就是 Java 的 null
	if node == nil {
		return &Node{Key: key}
	}
	if key < node.Key {
		node.Left = insert(node.Left, key)
	} else if key > node.Key {
		node.Right = insert(node.Right, key)
	}
	return node
}`,
      kotlin: `// Kotlin：节点类与 Java 的对应；left / right 是可空类型 BstNode?，直接表达了“可能没有孩子”
class BstNode(var key: Int, var left: BstNode? = null, var right: BstNode? = null)

// 查找：小往左、大往右，走到 null 就是没找到。时间 O(h)
fun contains(root: BstNode?, key: Int): Boolean {
    var cur = root
    while (cur != null) {
        if (key == cur.key) return true
        cur = if (key < cur.key) cur.left else cur.right // Kotlin 的 if 是表达式，相当于 Java 的三目运算符
    }
    return false
}

// 插入：返回这棵子树新的根；已存在则什么都不做
fun insert(node: BstNode?, key: Int): BstNode {
    if (node == null) return BstNode(key)
    if (key < node.key) node.left = insert(node.left, key)
    else if (key > node.key) node.right = insert(node.right, key)
    return node
}`,
      python: `# Python：标准库没有有序 dict（dict 只保证插入顺序）；节点就是普通类，孩子默认 None
class BstNode:
    def __init__(self, key):
        self.key, self.left, self.right = key, None, None

def contains(root, key):
    """查找：小往左、大往右，走到 None 就是没找到。时间 O(h)"""
    cur = root
    while cur is not None:
        if key == cur.key:
            return True
        cur = cur.left if key < cur.key else cur.right  # 条件表达式：A if 条件 else B
    return False

def insert(node, key):
    """插入：返回这棵子树新的根；已存在则什么都不做"""
    if node is None:
        return BstNode(key)
    if key < node.key:
        node.left = insert(node.left, key)
    elif key > node.key:
        node.right = insert(node.right, key)
    return node`,
      cpp: `// C++：节点用结构体加裸指针（对应 Java 里的两个引用，但内存要自己管理）；标准库的 std::map 通常也是红黑树
struct Node {
    int key;
    Node *left, *right;
    Node(int k) : key(k), left(nullptr), right(nullptr) {}
};

// 查找：小往左、大往右，走到 nullptr 就是没找到
bool contains(Node *root, int key) {
    for (Node *cur = root; cur != nullptr; cur = key < cur->key ? cur->left : cur->right) {
        if (key == cur->key) return true; // 指针访问成员用 ->，不是 Java 的 .
    }
    return false;
}

// 插入：返回这棵子树新的根；已存在则什么都不做
Node *insert(Node *node, int key) {
    if (node == nullptr) return new Node(key);
    if (key < node->key) node->left = insert(node->left, key);
    else if (key > node->key) node->right = insert(node->right, key);
    return node;
}`,
      js: `// JS：没有内置的有序 Map（Map 只保证插入顺序）；节点就是一个类，孩子默认 null
class Node {
  constructor(key) {
    this.key = key;
    this.left = null;
    this.right = null;
  }
}

// 查找：小往左、大往右，走到 null 就是没找到
function contains(root, key) {
  for (let cur = root; cur !== null; cur = key < cur.key ? cur.left : cur.right) {
    if (key === cur.key) return true; // 用 === 做严格相等比较
  }
  return false;
}

// 插入：返回这棵子树新的根；已存在则什么都不做
function insert(node, key) {
  if (node === null) return new Node(key);
  if (key < node.key) node.left = insert(node.left, key);
  else if (key > node.key) node.right = insert(node.right, key);
  return node;
}`
    }
  },
  quizzes: [
    {
      q: "一棵 BST 依次插入 50 30 70 20 40 60 80，然后删除 50（它有两个孩子）。约定用右子树中的最小节点（后继）顶替，输出是？",
      code: `BstNode root = build(50, 30, 70, 20, 40, 60, 80);
root = delete(root, 50);
System.out.println(root.key + " " + inorder(root));`,
      options: [
        "70 [20, 30, 40, 60, 70, 80]",
        "60 [20, 30, 40, 50, 60, 70, 80]",
        "60 [20, 30, 40, 60, 70, 80]",
        "60 [20, 30, 40, 60, 60, 70, 80]"
      ],
      answer: 2,
      explain:
        "C 对：50 有两个孩子，用右子树里最小的键 60（后继）顶替：根的键变成 60，原来的 60 再从右子树里删掉，中序仍然是升序 [20, 30, 40, 60, 70, 80]。A 错在让右孩子 70 直接顶上来：要用的是右子树里最小的 60，不是右孩子本身。B 错在 50 已经被删掉，不该再出现。D 错在只把 60 复制到根上，却忘了删掉右子树里原来的 60。"
    },
    {
      q: "关于 BST 的平衡，下面哪种说法是正确的？",
      code: "",
      options: [
        "只要插入的键足够随机，BST 的高度就一定是 O(log n)，不需要再做平衡",
        "按升序插入 n 个键，BST 的高度是 n，查找退化成 O(n)",
        "验证一棵树是 BST，只要检查每个节点与它左右孩子的大小关系就够了",
        "AVL 树插入之后最多旋转一次，删除之后也最多旋转一次"
      ],
      answer: 1,
      explain:
        "B 对：升序插入时每个新键都是当前最大的，只能一路向右，n 个键连成一条链，高度是 n。A 错：随机顺序只是让高度在概率上接近 log n（本课实测 10000 个键约 30 层），最坏情况仍然是 O(n)，而真实数据常常本来就有序。C 错：左子树里的所有键都要小于根，不只是直接孩子，例如 10(5,15(6,20)) 每对父子都合规却不是 BST，必须带上下界。D 错：AVL 插入最多旋转一次，但删除之后的旋转可能让子树变矮，上层的祖先还要继续检查，最坏要旋转 O(log n) 次。"
    }
  ]
};
