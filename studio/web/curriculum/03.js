// 第 03 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "03",
  compare: {
    id: "linked_list",
    title: "03. 单链表与反转",
    takeaway:
      "六种语言里链表节点都是“值 + 指向后继的引用（指针）”。迁移时只改语法：Java、Kotlin、Python、JS 用点号访问 next，Go 用点号（自动解引用），C++ 用箭头；反转的三指针循环则一字不差。",
    snippets: {
      java: `// Java：节点是普通的类，next 是指向下一个节点的引用（Java 没有指针运算）
static class ListNode {
    int val;
    ListNode next;

    ListNode(int val) {
        this.val = val;
    }
}
// 迭代反转：prev 指向已经反转好的部分，curr 指向当前节点。时间 O(n)，额外空间 O(1)
static ListNode reverseList(ListNode head) {
    ListNode prev = null, curr = head;
    while (curr != null) {
        ListNode next = curr.next;   // 先存后继，否则改完指针就找不回后面的节点
        curr.next = prev;            // 掉头：当前节点指向前驱
        prev = curr;                 // 两个指针整体前移一格
        curr = next;
    }
    return prev;                     // curr 到 null 时，prev 就是新头
}`,
      go: `// Go：Next 是指针；访问字段用点号，Go 会自动解引用
type ListNode struct {
	Val  int
	Next *ListNode
}

// 迭代反转：时间 O(n)，额外空间 O(1)
func reverseList(head *ListNode) *ListNode {
	var prev *ListNode // 指针的零值是 nil
	curr := head
	for curr != nil {
		next := curr.Next // 先存后继
		curr.Next = prev  // 掉头
		prev = curr       // 两个指针整体前移一格
		curr = next
	}
	return prev // curr 为 nil 时，prev 就是新头
}`,
      kotlin: `// Kotlin：next 的类型是 ListNode?（可空），表示它可能指向“没有节点”（val 是关键字，字段只能改叫 value）
class ListNode(var value: Int, var next: ListNode? = null)

// 迭代反转：时间 O(n)，额外空间 O(1)
fun reverseList(head: ListNode?): ListNode? {
    var prev: ListNode? = null
    var curr = head
    while (curr != null) {
        val next = curr.next   // 先存后继
        curr.next = prev       // 掉头（curr 在这里已被智能转换成非空）
        prev = curr            // 两个引用整体前移一格
        curr = next
    }
    return prev                // curr 为 null 时，prev 就是新头
}`,
      python: `# Python：变量名只是贴在对象上的标签；next 默认指向 None
class ListNode:
    def __init__(self, val=0, next=None):
        self.val = val
        self.next = next


# 迭代反转：时间 O(n)，额外空间 O(1)
def reverse_list(head: "ListNode | None") -> "ListNode | None":
    prev = None
    curr = head
    while curr:
        next_node = curr.next   # 先存后继
        curr.next = prev        # 掉头
        prev = curr             # 两个引用整体前移一格
        curr = next_node
    return prev                 # curr 为 None 时，prev 就是新头`,
      cpp: `// C++：节点里存的是真正的指针；访问成员要用箭头 ->，节点需要手动 new 和 delete
struct ListNode {
    int val;
    ListNode* next;
    ListNode(int x) : val(x), next(nullptr) {}
};

// 迭代反转：时间 O(n)，额外空间 O(1)
ListNode* reverseList(ListNode* head) {
    ListNode* prev = nullptr;
    ListNode* curr = head;
    while (curr != nullptr) {
        ListNode* next = curr->next;   // 先存后继
        curr->next = prev;             // 掉头
        prev = curr;                   // 两个指针整体前移一格
        curr = next;
    }
    return prev;                       // curr 为空时，prev 就是新头
}`,
      js: `// JS：节点是普通对象，next 为 null 表示到头了
class ListNode {
  constructor(val, next = null) {
    this.val = val;
    this.next = next;
  }
}

// 迭代反转：时间 O(n)，额外空间 O(1)
function reverseList(head) {
  let prev = null;
  let curr = head;
  while (curr !== null) {
    const next = curr.next;   // 先存后继
    curr.next = prev;         // 掉头
    prev = curr;              // 两个引用整体前移一格
    curr = next;
  }
  return prev;                // curr 为 null 时，prev 就是新头
}`
    }
  },
  quizzes: [
    {
      q: "下面代码的输出是？（of 和 toText 是练习模板里给出的工具方法）",
      code: `ListNode head = of(1, 2, 3, 4);
ListNode prev = null, curr = head;
while (curr != null) {
    ListNode next = curr.next;
    curr.next = prev;
    prev = curr;
    curr = next;
}
System.out.println(toText(prev));`,
      options: [
        "1 -> 2 -> 3 -> 4 -> null",
        "4 -> 3 -> 2 -> 1 -> null",
        "1 -> null",
        "4 -> null"
      ],
      answer: 1,
      explain:
        "这是迭代反转：每一轮让 curr 掉头指向 prev，再把 prev、curr 各前移一格。四轮之后全部节点都指向前驱，curr 变成 null，prev 停在原来的尾节点 4 上，它就是新头。如果去掉存 next 的那一步，执行完 curr.next = prev 之后就找不到后面的节点了，结果只剩 1 -> null。"
    },
    {
      q: "单链表里已知一个节点 cur（既不是头也不是尾），想在 O(1) 时间内删除它，可行的做法是？",
      code: "",
      options: [
        "把 cur.next 置为 null",
        "从 head 开始找到 cur 的前驱，让前驱跳过 cur",
        "把 cur.next 的值复制给 cur，再让 cur 跳过 cur.next",
        "做不到：单链表删除节点至少需要 O(n)"
      ],
      answer: 2,
      explain:
        "A 只是把 cur 之后的链表整段丢掉。B 结果正确，但找前驱必须从头遍历，是 O(n)。C 是经典技巧：用“值搬家”代替“节点搬家”，真正被摘掉的是后继节点，所以 cur 不能是尾节点。D 错在 C 就是 O(1) 的反例。"
    }
  ]
};
