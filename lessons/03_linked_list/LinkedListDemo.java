// ============================================================================
// 第 03 课：链表 —— 指针、哨兵与快慢指针
// ============================================================================
// 学习目标：
//   1. 说清链表节点的结构，以及链表与数组在下标访问、插入删除、缓存、内存上的取舍
//   2. 会手写头插、尾插、按值删除、按下标查找，知道各自的复杂度
//   3. 用哑节点（哨兵）消掉“删除头节点”的特殊情况
//   4. 熟练写出迭代反转（prev / curr / next 三指针）、快慢指针找中点与判圈
//   5. 会用“哑节点 + 尾插”合并有序链表，用“快慢指针”删除倒数第 N 个节点
//
// 运行方式：
//   ./jw run 03          （等价于 java -ea lessons/03_linked_list/LinkedListDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

public class LinkedListDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. 节点 = 值 + 指针 ===");
        // -> 输出: === 1. 节点 = 值 + 指针 ===
        demoNode();

        System.out.println("\n=== 2. 基本操作与复杂度 ===");
        // -> 输出: === 2. 基本操作与复杂度 ===
        demoBasics();

        System.out.println("\n=== 3. 哑节点：不再特判头节点 ===");
        // -> 输出: === 3. 哑节点：不再特判头节点 ===
        demoDummy();

        System.out.println("\n=== 4. 反转链表：prev / curr / next 三指针 ===");
        // -> 输出: === 4. 反转链表：prev / curr / next 三指针 ===
        demoReverse();

        System.out.println("\n=== 5. 快慢指针：找中点、判圈 ===");
        // -> 输出: === 5. 快慢指针：找中点、判圈 ===
        demoFastSlow();

        System.out.println("\n=== 6. 合并有序链表、删除倒数第 N 个 ===");
        // -> 输出: === 6. 合并有序链表、删除倒数第 N 个 ===
        demoMergeAndRemove();

        System.out.println("\n=== 7. java.util.LinkedList 为什么常输给 ArrayList ===");
        // -> 输出: === 7. java.util.LinkedList 为什么常输给 ArrayList ===
        demoJdkLinkedList();
    }

    // ---------------------------------------------------------------- 节点与工具

    /** 单链表的节点：一个值 + 一个指向下一个节点的引用。 */
    static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }
    }

    /** 双向链表的节点：多一个 prev，可以往回走。 */
    static class DoublyNode {
        int val;
        DoublyNode prev, next;

        DoublyNode(int val) {
            this.val = val;
        }
    }

    /** 按尾插构建单链表：同时维护 head 和 tail，每次尾插都是 O(1)；不传值得到空链表（null）。 */
    static ListNode build(int... values) {
        ListNode head = null, tail = null;
        for (int v : values) {
            ListNode node = new ListNode(v);
            if (tail == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
        }
        return head;
    }

    /** 把链表打印成 1 -> 2 -> 3 -> null（空链表就是 null）。 */
    static String toText(ListNode head) {
        StringBuilder sb = new StringBuilder();
        for (ListNode cur = head; cur != null; cur = cur.next) {
            sb.append(cur.val).append(" -> ");
        }
        return sb.append("null").toString();
    }

    /** 节点的值；空引用打印成 null。 */
    static Object val(ListNode node) {
        return node == null ? "null" : node.val;
    }

    /** 把链表打印成 [1, 3, 5] 这种短形式（不含结尾的 null），输出行太长时用它。 */
    static String brackets(ListNode head) {
        return "[" + toText(head).replace(" -> null", "").replace(" -> ", ", ") + "]";
    }

    /** 构建一条双向链表并打印成 null <- 1 <-> 2 <-> 3 -> null。 */
    static String doublyText(int... values) {
        DoublyNode head = null, tail = null;
        for (int v : values) {
            DoublyNode node = new DoublyNode(v);
            node.prev = tail;
            if (tail == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
        }
        StringBuilder sb = new StringBuilder("null");
        for (DoublyNode cur = head; cur != null; cur = cur.next) {
            sb.append(cur.prev == null ? " <- " : " <-> ").append(cur.val);
        }
        return sb.append(" -> null").toString();
    }

    /** 按终端显示宽度右补空格（中文等全角字符算 2 列），让含中文的表格对齐。 */
    static String pad(String text, int width) {
        int used = 0;
        for (int i = 0; i < text.length(); i++) {
            used += text.charAt(i) > 0x2E7F ? 2 : 1;
        }
        return text + " ".repeat(Math.max(0, width - used));
    }

    // ---------------------------------------------------------------- 1. 节点

    static void demoNode() {
        ListNode head = build(1, 2, 3);
        // [原理] 数组靠“地址相邻”表示顺序；链表靠“每个节点记住下一个节点在哪”表示顺序。
        //        所以节点在内存里不需要相邻，插入删除不用搬移别的元素；代价是找第 i 个只能从头数过去。
        System.out.println("单链表：" + toText(head) + "   （节点 = 值 val + 指向下一个节点的引用 next）");
        // -> 输出: 单链表：1 -> 2 -> 3 -> null   （节点 = 值 val + 指向下一个节点的引用 next）
        System.out.println("head.val = " + head.val + "，head.next.val = " + head.next.val + "，head.next.next.val = " + head.next.next.val);
        // -> 输出: head.val = 1，head.next.val = 2，head.next.next.val = 3
        System.out.println("双向链表：" + doublyText(1, 2, 3) + "   （多一个 prev 指针；java.util.LinkedList 就是这种）");
        // -> 输出: 双向链表：null <- 1 <-> 2 <-> 3 -> null   （多一个 prev 指针；java.util.LinkedList 就是这种）
        // 表头和数据行用同样的 pad 宽度拼接，含中文的列才能对齐
        System.out.println("与数组对比（n 为元素个数）：");
        // -> 输出: 与数组对比（n 为元素个数）：
        System.out.println(pad("操作", 22) + pad("数组 / 动态数组", 27) + "单链表");
        // -> 输出: 操作                  数组 / 动态数组            单链表
        for (String[] row : new String[][]{
                {"按下标访问第 i 个", "O(1)", "O(i)，必须从头数"},
                {"已知位置的插入 / 删除", "O(n)，要搬移元素", "O(1)，只改 1 个指针"},
                {"头部插入、尾部追加", "头部 O(n)，尾部均摊 O(1)", "都是 O(1)，尾部需维护 tail"},
                {"缓存友好性", "好：内存连续", "差：节点分散在堆上"},
                {"额外内存", "无", "每个节点多一个对象头和一个引用"}}) {
            System.out.println(pad(row[0], 22) + pad(row[1], 27) + row[2]);
            // -> 输出: 按下标访问第 i 个     O(1)                       O(i)，必须从头数
            // -> 输出: 已知位置的插入 / 删除 O(n)，要搬移元素           O(1)，只改 1 个指针
            // -> 输出: 头部插入、尾部追加    头部 O(n)，尾部均摊 O(1)   都是 O(1)，尾部需维护 tail
            // -> 输出: 缓存友好性            好：内存连续               差：节点分散在堆上
            // -> 输出: 额外内存              无                         每个节点多一个对象头和一个引用
        }
        // [对比] Go 标准库的 container/list 是双向链表（元素类型是 any）；C++ 的 std::list 也是双向链表；
        //        Python、JS 没有内置链表，用到时自己定义节点类。
    }

    // ---------------------------------------------------------------- 2. 基本操作

    /** 头插：让新节点指向原来的头，它自己成为新的头。 [复杂度] O(1)。 */
    static ListNode prepend(ListNode head, int v) {
        ListNode node = new ListNode(v);
        node.next = head;
        return node;   // 头插会换头，所以要把新头返回给调用者
    }

    /** 没存 tail 时的尾插：先走到最后一个节点再接上。 [复杂度] O(n)（维护了 tail 就是 O(1)，见 build）。 */
    static ListNode append(ListNode head, int v) {
        ListNode node = new ListNode(v);
        if (head == null) {
            return node;
        }
        ListNode tail = head;
        while (tail.next != null) {
            tail = tail.next;
        }
        tail.next = node;
        return head;
    }

    /** 不用哑节点的按值删除：删掉第一个值为 v 的节点。 [复杂度] 查找 O(n)，改指针 O(1)。 */
    static ListNode deleteValue(ListNode head, int v) {
        if (head == null) {
            return null;
        }
        if (head.val == v) {
            return head.next;   // 特殊情况：要删的正好是头节点，只能单独处理（第 3 节用哑节点消掉它）
        }
        ListNode prev = head;   // prev 停在“待删节点的前一个”
        while (prev.next != null && prev.next.val != v) {
            prev = prev.next;
        }
        if (prev.next != null) {
            prev.next = prev.next.next;   // 让前驱跳过它，它就脱离链表了
        }
        return head;
    }

    /** 按下标找到节点（要求 0 <= index < 长度）。 [复杂度] O(index)：只能一个一个往下数。 */
    static ListNode nodeAt(ListNode head, int index) {
        ListNode cur = head;
        for (int i = 0; i < index; i++) {
            cur = cur.next;
        }
        return cur;
    }

    static void demoBasics() {
        ListNode head = null;
        for (int v : new int[]{1, 2, 3}) {
            head = prepend(head, v);
        }
        System.out.println("头插 1、2、3：" + toText(head) + "   ← 每次都插在最前，顺序反过来；每次 O(1)");
        // -> 输出: 头插 1、2、3：3 -> 2 -> 1 -> null   ← 每次都插在最前，顺序反过来；每次 O(1)
        head = append(head, 4);
        System.out.println("尾插 4（没存 tail）：" + toText(head) + "   ← 先走到尾再接上，O(n)");
        // -> 输出: 尾插 4（没存 tail）：3 -> 2 -> 1 -> 4 -> null   ← 先走到尾再接上，O(n)
        head = deleteValue(head, 2);
        System.out.println("删除值 2：" + toText(head) + "   ← 找到它 O(n)，改一次指针 O(1)");
        // -> 输出: 删除值 2：3 -> 1 -> 4 -> null   ← 找到它 O(n)，改一次指针 O(1)
        System.out.println("下标 2 的值是 " + nodeAt(head, 2).val + "，从头走了 2 步   ← 按下标访问 O(n)，这是链表最大的短板");
        // -> 输出: 下标 2 的值是 4，从头走了 2 步   ← 按下标访问 O(n)，这是链表最大的短板
    }

    // ---------------------------------------------------------------- 3. 哑节点

    /**
     * 在值为 v 的节点前面停下，返回它的前驱（找不到返回 null）。调用前要把哑节点接在 head 前面。
     * [原理] 删除节点的本质是“让它的前一个节点跳过它”。头节点没有前一个，所以通常要特判；
     *        哑节点是一个不存数据的节点，它的 next 指向真正的头，于是每个真实节点都有前驱了。
     * [复杂度] O(n)。
     */
    static ListNode prevOf(ListNode dummy, int v) {
        ListNode prev = dummy;
        while (prev.next != null && prev.next.val != v) {
            prev = prev.next;
        }
        return prev.next == null ? null : prev;
    }

    static void demoDummy() {
        ListNode dummy = new ListNode(0);   // 值 0 没有意义，不会被当成数据
        dummy.next = build(1, 2, 3);
        System.out.println("原链表 " + toText(dummy.next) + "；在头前面接一个哑节点：" + toText(dummy));
        // -> 输出: 原链表 1 -> 2 -> 3 -> null；在头前面接一个哑节点：0 -> 1 -> 2 -> 3 -> null
        ListNode prev = prevOf(dummy, 1);   // 要删头节点：prev 正好停在哑节点上
        prev.next = prev.next.next;
        System.out.println("删除 1：前驱是哑节点 " + prev.val + "，让 " + prev.val + ".next 跳过 1 → " + toText(dummy.next));
        // -> 输出: 删除 1：前驱是哑节点 0，让 0.next 跳过 1 → 2 -> 3 -> null
        prev = prevOf(dummy, 3);
        prev.next = prev.next.next;
        System.out.println("删除 3：前驱是 " + prev.val + "，让 " + prev.val + ".next 跳过 3 → " + toText(dummy.next));
        // -> 输出: 删除 3：前驱是 2，让 2.next 跳过 3 → 2 -> null
        System.out.println("删除不存在的 9：prevOf 返回 " + prevOf(dummy, 9) + "，什么都不改 → " + toText(dummy.next));
        // -> 输出: 删除不存在的 9：prevOf 返回 null，什么都不改 → 2 -> null
        // [最佳实践] 操作完后“真正的头”是 dummy.next：不管原来删没删头，这一句都成立，函数末尾直接返回它。
    }

    // ---------------------------------------------------------------- 4. 反转

    /** 迭代反转：把每个节点的 next 掉头，指向前驱。 [复杂度] 时间 O(n)，额外空间 O(1)。 */
    static ListNode reverse(ListNode head) {
        ListNode prev = null, curr = head;
        while (curr != null) {
            ListNode next = curr.next;   // 先存下后继，否则改完指针就找不回后面的节点了
            curr.next = prev;            // 掉头
            prev = curr;                 // prev、curr 整体前移一格
            curr = next;
        }
        return prev;                     // curr 到达 null 时，prev 正好是原来的尾节点，也就是新头
    }

    static void demoReverse() {
        ListNode prev = null, curr = build(1, 2, 3, 4);
        System.out.println("初始：prev = " + val(prev) + "，curr = " + val(curr) + "   已反转 （无）   剩余 " + toText(curr));
        // -> 输出: 初始：prev = null，curr = 1   已反转 （无）   剩余 1 -> 2 -> 3 -> 4 -> null
        for (int round = 1; curr != null; round++) {
            ListNode next = curr.next;   // ① 记住后继
            curr.next = prev;            // ② 当前节点掉头，指向前驱
            prev = curr;                 // ③ prev 前移
            curr = next;                 // ④ curr 前移
            System.out.println("第 " + round + " 轮：next = " + val(next) + "，prev = " + prev.val + "，curr = " + val(curr)
                    + "   已反转 " + toText(prev) + "   剩余 " + toText(curr));
            // -> 输出: 第 1 轮：next = 2，prev = 1，curr = 2   已反转 1 -> null   剩余 2 -> 3 -> 4 -> null
            // -> 输出: 第 2 轮：next = 3，prev = 2，curr = 3   已反转 2 -> 1 -> null   剩余 3 -> 4 -> null
            // -> 输出: 第 3 轮：next = 4，prev = 3，curr = 4   已反转 3 -> 2 -> 1 -> null   剩余 4 -> null
            // -> 输出: 第 4 轮：next = null，prev = 4，curr = null   已反转 4 -> 3 -> 2 -> 1 -> null   剩余 null
        }
        System.out.println("curr == null，循环结束，返回 prev：" + toText(prev));
        // -> 输出: curr == null，循环结束，返回 prev：4 -> 3 -> 2 -> 1 -> null
        // [避坑] 第 ① 步不能省：先把 curr.next 改成 prev，原来的后继就再也找不回来了。
    }

    // ---------------------------------------------------------------- 5. 快慢指针

    /** 找中点：偶数个节点时返回后一半的第一个。 [复杂度] 时间 O(n)，额外空间 O(1)。 */
    static ListNode middleNode(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;        // 慢指针每次 1 步
            fast = fast.next.next;   // 快指针每次 2 步
        }
        return slow;                 // 快指针到尾时，慢指针刚好在中间
    }

    /** Floyd 判圈。 [复杂度] 时间 O(n)，额外空间 O(1)（不用 HashSet 记录访问过的节点）。 */
    static boolean hasCycle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                return true;   // 有环时快指针会“套圈”追上慢指针；比的是同一个节点，不是值相等
            }
        }
        return false;          // 快指针走到了 null：链表有尽头，没环
    }

    /** 记录 slow / fast 每一轮所在的节点值，形如 (1,1) → (2,3) → (3,5)。 */
    static String traceFastSlow(ListNode head) {
        ListNode slow = head, fast = head;
        StringBuilder sb = new StringBuilder("(" + slow.val + "," + fast.val + ")");
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            sb.append(" → (").append(slow.val).append(',').append(fast.val).append(')');
            if (slow == fast) {
                break;
            }
        }
        return sb.toString();
    }

    static void demoFastSlow() {
        ListNode five = build(1, 2, 3, 4, 5), four = build(1, 2, 3, 4);
        System.out.println("中点：" + toText(five) + "  (slow, fast) " + traceFastSlow(five) + " → 中点是 " + middleNode(five).val);
        // -> 输出: 中点：1 -> 2 -> 3 -> 4 -> 5 -> null  (slow, fast) (1,1) → (2,3) → (3,5) → 中点是 3
        System.out.println("中点：" + toText(four) + "  (slow, fast) " + traceFastSlow(four)
                + " → 中点是 " + middleNode(four).val + "（偶数个，取后一半的第一个）");
        // -> 输出: 中点：1 -> 2 -> 3 -> 4 -> null  (slow, fast) (1,1) → (2,3) → 中点是 3（偶数个，取后一半的第一个）
        ListNode cyclic = build(1, 2, 3, 4, 5);
        nodeAt(cyclic, 4).next = nodeAt(cyclic, 2);   // 让 5 指回 3，形成环
        System.out.println("判圈：1 → 2 → 3 → 4 → 5 → 回到 3  (slow, fast) " + traceFastSlow(cyclic)
                + " → hasCycle = " + hasCycle(cyclic));
        // -> 输出: 判圈：1 → 2 → 3 → 4 → 5 → 回到 3  (slow, fast) (1,1) → (2,3) → (3,5) → (4,4) → hasCycle = true
        System.out.println("判圈：" + toText(four) + "  (slow, fast) " + traceFastSlow(four) + " → hasCycle = " + hasCycle(four));
        // -> 输出: 判圈：1 -> 2 -> 3 -> 4 -> null  (slow, fast) (1,1) → (2,3) → hasCycle = false
    }

    // ---------------------------------------------------------------- 6. 合并与删倒数第 N 个

    /**
     * 合并两个升序链表（复用原节点）。
     * [原理] 哑节点当“临时的头”，tail 总是指向结果链表的最后一个节点：每取下一个较小的节点，就尾插到 tail 后面。
     * [复杂度] 时间 O(n + m)，额外空间 O(1)。
     */
    static ListNode mergeTwoLists(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) {
                tail.next = a;
                a = a.next;
            } else {
                tail.next = b;
                b = b.next;
            }
            tail = tail.next;
        }
        tail.next = a != null ? a : b;   // 把还没走完的那条直接接上
        return dummy.next;
    }

    /**
     * 删除倒数第 n 个节点（1 <= n <= 长度）。
     * [原理] 快指针先走 n 步，再和慢指针一起走：快指针到达最后一个节点时，慢指针正好停在待删节点的前一个。
     *        哑节点保证删头节点（n 等于长度）时慢指针也有地方停。
     * [复杂度] 时间 O(n)，额外空间 O(1)。
     */
    static ListNode removeNthFromEnd(ListNode head, int n) {
        ListNode dummy = new ListNode(0), fast = dummy, slow = dummy;
        dummy.next = head;
        for (int i = 0; i < n; i++) {
            fast = fast.next;
        }
        while (fast.next != null) {
            fast = fast.next;
            slow = slow.next;
        }
        slow.next = slow.next.next;   // slow 的下一个就是倒数第 n 个
        return dummy.next;
    }

    static void demoMergeAndRemove() {
        ListNode a = build(1, 3, 5), b = build(2, 4, 6);
        System.out.println("合并 " + brackets(a) + " 和 " + brackets(b) + " → " + toText(mergeTwoLists(a, b))
                + "   ← 取较小的头尾插，只接线不建节点");
        // -> 输出: 合并 [1, 3, 5] 和 [2, 4, 6] → 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> null   ← 取较小的头尾插，只接线不建节点
        System.out.println("一边为空：合并 7 和 null → " + toText(mergeTwoLists(build(7), null))
                + "；两边都空 → " + toText(mergeTwoLists(null, null)));
        // -> 输出: 一边为空：合并 7 和 null → 7 -> null；两边都空 → null
        ListNode list = build(1, 2, 3, 4, 5), fast = new ListNode(0), slow = fast;
        fast.next = list;
        for (int i = 0; i < 2; i++) {
            fast = fast.next;   // 快指针先走 2 步
        }
        while (fast.next != null) {
            fast = fast.next;
            slow = slow.next;
        }
        System.out.println("删倒数第 2 个：快指针先走 2 步，一起走到尾（快 " + fast.val + "、慢 " + slow.val
                + "），删掉慢的下一个 → " + toText(removeNthFromEnd(list, 2)));
        // -> 输出: 删倒数第 2 个：快指针先走 2 步，一起走到尾（快 5、慢 3），删掉慢的下一个 → 1 -> 2 -> 3 -> 5 -> null
        System.out.println("删除倒数第 5 个（正好是头）→ " + toText(removeNthFromEnd(build(1, 2, 3, 4, 5), 5))
                + "   ← 慢指针停在哑节点上，照样删，不需要特判");
        // -> 输出: 删除倒数第 5 个（正好是头）→ 2 -> 3 -> 4 -> 5 -> null   ← 慢指针停在哑节点上，照样删，不需要特判
    }

    // ---------------------------------------------------------------- 7. java.util.LinkedList

    static void demoJdkLinkedList() {
        // [原理] java.util.LinkedList 是双向链表：first / last 两个引用，每个节点含 item、next、prev 三个字段。
        java.util.LinkedList<Integer> linked = new java.util.LinkedList<>();
        for (int v : new int[]{1, 2, 3}) {
            linked.add(v);
        }
        linked.addFirst(0);
        linked.addLast(4);
        System.out.println("java.util.LinkedList：" + linked + "（双向链表：first / last 引用 + 每个节点的 item / prev / next）");
        // -> 输出: java.util.LinkedList：[0, 1, 2, 3, 4]（双向链表：first / last 引用 + 每个节点的 item / prev / next）
        // get(index) 的实现：index 在前半段就从 first 往后走，否则从 last 往前走，最多走约 n/2 步，仍是 O(n)。
        System.out.println("两端操作 addFirst / addLast / removeFirst / removeLast 是 O(1)；get(i) 是 O(n)，要从头或尾走过去");
        // -> 输出: 两端操作 addFirst / addLast / removeFirst / removeLast 是 O(1)；get(i) 是 O(n)，要从头或尾走过去
        System.out.println("ArrayList：get(i) 是 O(1)，内存连续所以缓存友好，也没有节点对象的开销，还更省内存");
        // -> 输出: ArrayList：get(i) 是 O(1)，内存连续所以缓存友好，也没有节点对象的开销，还更省内存
        System.out.println("结论：默认用 ArrayList；需要频繁在两端增删时，ArrayDeque 通常比 LinkedList 更快（见第 04 课）");
        // -> 输出: 结论：默认用 ArrayList；需要频繁在两端增删时，ArrayDeque 通常比 LinkedList 更快（见第 04 课）
    }
}

// ============================================================================
// 本课速记卡片（Cheat Sheet）
// ----------------------------------------------------------------------------
// 1. 链表靠指针表示顺序：找第 i 个是 O(n)，但已知位置的插入 / 删除只改指针，是 O(1)
// 2. 头插 O(1)；尾插 O(1) 的前提是维护 tail；按值删除 = 先 O(n) 找到前驱，再 O(1) 跳过
// 3. 哑节点让每个真实节点都有前驱：删除头节点的特判消失，最后返回 dummy.next
// 4. 反转三指针：先存 next，再 curr.next = prev，然后 prev = curr、curr = next；结束时 prev 是新头
// 5. 快慢指针：找中点（fast 到尾时 slow 在中间）、Floyd 判圈（相遇则有环）、删倒数第 N 个（快先走 n 步）
// 6. 下一课：lessons/04_stack —— 只在同一端进出的线性表，后进先出（LIFO）
// ============================================================================
