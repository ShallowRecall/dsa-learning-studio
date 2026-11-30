import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertNotNull;
import static dsa.Test.assertNull;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.test;

/** 第 03 课判题测试：运行方式 ./jw test 03（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 reverse(of(1, 2, 3))，不用每次加 LinkedListExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class LinkedListExerciseTest extends LinkedListExercise {

    /** 读取节点的值；节点为 null 时断言失败，信息比 NullPointerException 清楚。 */
    static int valOf(ListNode node) {
        assertNotNull(node);
        return node.val;
    }

    /** 让链表的最后一个节点指回第 index 个节点（index 从 0 开始），形成环。 */
    static ListNode makeCycle(ListNode head, int index) {
        ListNode tail = head;
        while (tail.next != null) {
            tail = tail.next;
        }
        ListNode target = head;
        for (int i = 0; i < index; i++) {
            target = target.next;
        }
        tail.next = target;
        return head;
    }

    public static void main(String[] args) {
        test("reverse：常规链表", () -> {
            assertEquals("5 -> 4 -> 3 -> 2 -> 1 -> null", toText(reverse(of(1, 2, 3, 4, 5))));
            assertEquals("3 -> 2 -> 1 -> null", toText(reverse(of(1, 2, 3))));
            assertEquals("2 -> 1 -> null", toText(reverse(of(1, 2))));
        });

        test("reverse：空链表与单个节点", () -> {
            assertNull(reverse(of())); // 空链表反转后还是空
            assertEquals("7 -> null", toText(reverse(of(7))));
        });

        test("middleNode：奇数个节点返回正中间那个", () -> {
            assertEquals(3, valOf(middleNode(of(1, 2, 3, 4, 5))));
            assertEquals(4, valOf(middleNode(of(1, 2, 3, 4, 5, 6, 7))));
            assertEquals(9, valOf(middleNode(of(9))));
        });

        test("middleNode：偶数个节点返回后一半的第一个，空链表返回 null", () -> {
            assertEquals(3, valOf(middleNode(of(1, 2, 3, 4)))); // 2 和 3 都是中点，取后面的 3
            assertEquals(2, valOf(middleNode(of(1, 2))));
            assertEquals(4, valOf(middleNode(of(1, 2, 3, 4, 5, 6))));
            assertNull(middleNode(of()));
        });

        test("hasCycle：没有环的链表", () -> {
            assertFalse(hasCycle(of()));
            assertFalse(hasCycle(of(1)));
            assertFalse(hasCycle(of(1, 2, 3, 4, 5)));
        });

        test("hasCycle：尾节点指回头、指回中间、单节点自环", () -> {
            assertTrue(hasCycle(makeCycle(of(1, 2, 3, 4, 5), 0))); // 5 指回 1：整条链是一个环
            assertTrue(hasCycle(makeCycle(of(1, 2, 3, 4, 5), 2))); // 5 指回 3
            ListNode self = of(1);
            self.next = self; // 单个节点指向自己
            assertTrue(hasCycle(self));
        });

        test("removeNthFromEnd：删除中间的与最后一个", () -> {
            assertEquals("1 -> 2 -> 3 -> 5 -> null", toText(removeNthFromEnd(of(1, 2, 3, 4, 5), 2)));
            assertEquals("1 -> 2 -> 3 -> 4 -> null", toText(removeNthFromEnd(of(1, 2, 3, 4, 5), 1))); // 最后一个
            assertEquals("1 -> 2 -> 4 -> 5 -> null", toText(removeNthFromEnd(of(1, 2, 3, 4, 5), 3)));
            assertEquals("1 -> null", toText(removeNthFromEnd(of(1, 2), 1)));
        });

        test("removeNthFromEnd：删除头节点，或删到只剩空链表", () -> {
            assertEquals("2 -> 3 -> 4 -> 5 -> null", toText(removeNthFromEnd(of(1, 2, 3, 4, 5), 5))); // n 等于长度：删头
            assertEquals("2 -> null", toText(removeNthFromEnd(of(1, 2), 2)));
            assertNull(removeNthFromEnd(of(1), 1)); // 唯一的节点被删掉
        });

        test("mergeTwoLists：交错与长短不一", () -> {
            assertEquals("1 -> 2 -> 3 -> 4 -> 5 -> 6 -> null", toText(mergeTwoLists(of(1, 3, 5), of(2, 4, 6))));
            assertEquals("1 -> 2 -> 3 -> 5 -> 9 -> null", toText(mergeTwoLists(of(1, 5, 9), of(2, 3))));
            assertEquals("1 -> 2 -> 3 -> 4 -> null", toText(mergeTwoLists(of(4), of(1, 2, 3)))); // a 整体更大
            assertEquals("1 -> 2 -> 3 -> 4 -> 5 -> 6 -> null", toText(mergeTwoLists(of(1, 2, 3), of(4, 5, 6)))); // a 整体更小
        });

        test("mergeTwoLists：一边为空、两边都空、重复值", () -> {
            assertEquals("1 -> 2 -> null", toText(mergeTwoLists(of(), of(1, 2)))); // a 为空
            assertEquals("1 -> 2 -> null", toText(mergeTwoLists(of(1, 2), of()))); // b 为空
            assertNull(mergeTwoLists(of(), of())); // 都为空
            assertEquals("1 -> 1 -> 2 -> 2 -> 3 -> null", toText(mergeTwoLists(of(1, 2, 2), of(1, 3)))); // 重复值全部保留
        });

        done();
    }
}
