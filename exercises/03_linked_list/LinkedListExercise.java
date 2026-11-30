// [练习 03] 链表：反转、找中点、判圈、删倒数第 N 个、合并有序链表
// 要求：
//   ListNode 节点定义、of(int... values) 构建链表、toText(ListNode head) 转成文本这三个成员已给出，不要改。
//   约定：空链表用 null 表示；判题统一用 toText 比较结果链表，文本形如 "1 -> 2 -> 3 -> null"，空链表是 "null"。
//   1. ListNode reverse(ListNode head)：迭代反转链表，返回新的头节点；空链表返回 null。
//      必须用循环（prev / curr / next 三指针），额外空间 O(1)；可以复用原来的节点。
//   2. ListNode middleNode(ListNode head)：返回链表的中间节点。节点数为奇数时是正中间那个；
//      节点数为偶数时返回后一半的第一个（例如 1 -> 2 -> 3 -> 4 返回节点 3）。空链表返回 null。
//      要求用快慢指针，只走一遍，额外空间 O(1)。
//   3. boolean hasCycle(ListNode head)：判断链表是否有环（某个节点的 next 指向它前面的节点）。
//      用 Floyd 判圈（快慢指针），额外空间 O(1)，不要用 HashSet 记录访问过的节点。
//   4. ListNode removeNthFromEnd(ListNode head, int n)：删除倒数第 n 个节点，返回链表的头（1 <= n <= 链表长度）。
//      倒数第 1 个是最后一个节点。被删掉的可能是头节点，此时要返回新的头；链表只有这一个节点时返回 null。
//   5. ListNode mergeTwoLists(ListNode a, ListNode b)：合并两个升序链表，返回升序链表的头。
//      值相等的节点保持 a 链的在前（即 a.val <= b.val 时取 a）。可以复用 a、b 里的节点；两边都空返回 null。
// 提示：
//   - 第 1 题：进入循环体先写 ListNode next = curr.next;，再改指针，否则后继就找不回来了。
//   - 第 3 题：循环条件要同时检查 fast != null 和 fast.next != null；判断相遇用 slow == fast。
//   - 第 4 题：在 head 前面接一个哑节点，让快慢指针都从哑节点出发，快指针先走 n 步，再一起走。
//   - 第 5 题：哑节点当临时的头，tail 指向结果的最后一个节点；循环结束后把没走完的那条整段接上。
//   - 判题测试在 LinkedListExerciseTest.java（只读，不要修改）：./jw test 03
public class LinkedListExercise {

    /** 单链表的节点（已给出，不要改） */
    public static class ListNode {
        public int val;
        public ListNode next;

        public ListNode(int val) {
            this.val = val;
            this.next = null;
        }
    }

    /** 已给出，不要改：用给定的值按顺序构建链表并返回头节点；of() 得到空链表（null）。 */
    public static ListNode of(int... values) {
        ListNode dummy = new ListNode(0), tail = dummy;
        for (int v : values) {
            tail.next = new ListNode(v);
            tail = tail.next;
        }
        return dummy.next;
    }

    /** 已给出，不要改：把链表转成 "1 -> 2 -> 3 -> null" 这样的文本（空链表返回 "null"），判题用它比较结果。 */
    public static String toText(ListNode head) {
        StringBuilder sb = new StringBuilder();
        for (ListNode cur = head; cur != null; cur = cur.next) {
            sb.append(cur.val).append(" -> ");
        }
        return sb.append("null").toString();
    }

    /** 要求 1：迭代反转链表，返回新的头 */
    public static ListNode reverse(ListNode head) {
        // TODO: 请补全实现
        return null;
    }

    /** 要求 2：返回中间节点（偶数个时是后一半的第一个） */
    public static ListNode middleNode(ListNode head) {
        // TODO: 请补全实现
        return null;
    }

    /** 要求 3：判断链表是否有环 */
    public static boolean hasCycle(ListNode head) {
        // TODO: 请补全实现
        return false;
    }

    /** 要求 4：删除倒数第 n 个节点，返回头 */
    public static ListNode removeNthFromEnd(ListNode head, int n) {
        // TODO: 请补全实现
        return null;
    }

    /** 要求 5：合并两个升序链表，返回升序链表的头 */
    public static ListNode mergeTwoLists(ListNode a, ListNode b) {
        // TODO: 请补全实现
        return null;
    }
}
