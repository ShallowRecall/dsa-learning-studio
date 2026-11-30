import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertNull;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.range;
import static dsa.Test.test;

/** 第 11 课判题测试：运行方式 ./jw test 11（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 insert(...)，不用每次加 BstExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class BstExerciseTest extends BstExercise {

    public static void main(String[] args) {
        test("insert：常规输入得到正确的树结构，中序是升序", () -> {
            BstNode t = build(50, 30, 70, 20, 40, 60, 80);
            assertEquals("50(30(20,40),70(60,80))", shape(t));
            assertEquals(java.util.List.of(20, 30, 40, 50, 60, 70, 80), inorder(t));
            assertEquals(3, height(t));
            // 14 个键：每一层都填满，高度 4
            assertEquals("50(30(20(10,25),40(35,45)),70(60(-,65),80(75,85)))",
                    shape(build(50, 30, 70, 20, 40, 60, 80, 10, 25, 35, 45, 65, 75, 85)));
        });

        test("insert：空树、重复的键不插入、升序与降序插入会退化成链", () -> {
            assertEquals("5", shape(insert(null, 5))); // 空树：新节点就是根
            BstNode t = build(50, 30, 70);
            assertEquals("50(30,70)", shape(insert(t, 30))); // 30 已存在：什么都不做
            assertEquals(3, inorder(t).size());
            assertEquals("7", shape(build(7, 7, 7)));
            assertEquals("1(-,2(-,3(-,4(-,5))))", shape(build(1, 2, 3, 4, 5))); // 升序：每个新键都最大，一路向右
            assertEquals(5, height(build(1, 2, 3, 4, 5)));
            assertEquals("5(4(3(2(1,-),-),-),-)", shape(build(5, 4, 3, 2, 1))); // 降序：一路向左
            assertEquals("0(-5,5)", shape(build(0, -5, 5)));
        });

        test("contains：常规、不存在、空树与 int 极值", () -> {
            BstNode t = build(50, 30, 70, 20, 40, 60, 80);
            assertTrue(contains(t, 50));
            assertTrue(contains(t, 20));
            assertTrue(contains(t, 80));
            assertTrue(contains(t, 60));
            assertFalse(contains(t, 35));
            assertFalse(contains(t, 10));
            assertFalse(contains(t, 99));
            assertFalse(contains(t, -1));
            assertFalse(contains(null, 1)); // 空树
            assertTrue(contains(build(7), 7));
            assertFalse(contains(build(7), 8));
            BstNode extreme = build(Integer.MIN_VALUE, 0, Integer.MAX_VALUE);
            assertTrue(contains(extreme, Integer.MIN_VALUE));
            assertTrue(contains(extreme, 0));
            assertTrue(contains(extreme, Integer.MAX_VALUE));
            assertFalse(contains(extreme, 1));
            assertFalse(contains(extreme, -1));
        });

        test("contains：升序插入退化成 2000 个节点的链之后，每个键都找得到", () -> {
            BstNode chain = build(range(1, 2000));
            assertEquals(2000, height(chain)); // 最坏情况：高度等于节点数
            for (int k = 1; k <= 2000; k++) assertTrue(contains(chain, k));
            assertFalse(contains(chain, 0));
            assertFalse(contains(chain, 2001));
        });

        test("delete：叶子与只有一个孩子的节点", () -> {
            assertEquals("50(30(-,40),70(60,80))", shape(delete(build(50, 30, 70, 20, 40, 60, 80), 20))); // 叶子 20：直接摘掉
            assertEquals("50(30(20,-),70(60,80))", shape(delete(build(50, 30, 70, 20, 40, 60, 80), 40))); // 叶子 40
            assertEquals("50(30(20,40),70(60,-))", shape(delete(build(50, 30, 70, 20, 40, 60, 80), 80))); // 叶子 80
            assertEquals("50(20,70)", shape(delete(build(50, 30, 70, 20), 30))); // 30 只有左孩子 20：20 顶上来
            assertEquals("50(40,70)", shape(delete(build(50, 30, 70, 40), 30))); // 30 只有右孩子 40：40 顶上来
            BstNode t = delete(build(50, 30, 70, 20, 40, 60, 80), 20);
            assertEquals("50(40,70(60,80))", shape(delete(t, 30))); // 先摘掉 20，30 就只剩右孩子 40：40 顶上来
        });

        test("delete：有两个孩子的节点，用右子树的最小键（后继）顶替", () -> {
            int[] keys = {50, 30, 70, 20, 40, 60, 80};
            assertEquals("60(30(20,40),70(-,80))", shape(delete(build(keys), 50))); // 50 的后继：右孩子 70 的左孩子 60
            assertEquals("50(40(20,-),70(60,80))", shape(delete(build(keys), 30))); // 30 的后继是 40，20 改挂到 40 的左边
            assertEquals("50(30(20,40),80(60,-))", shape(delete(build(keys), 70))); // 70 的后继是它的右孩子 80
            // 后继在更深处，而且自己带着右孩子：删 50 → 后继 60 顶上来，60 的右孩子 65 接替 60
            assertEquals("60(30(20,40(35,-)),70(65,80))", shape(delete(build(50, 30, 70, 20, 40, 60, 80, 35, 65), 50)));
            // 后继就是右孩子本身（它没有左孩子）：删 50 → 70 顶上来，70 原来的右孩子 80 接替 70
            assertEquals("70(30,80)", shape(delete(build(50, 30, 70, 80), 50)));
            BstNode t = delete(build(keys), 50);
            t = delete(t, 30);
            assertEquals(java.util.List.of(20, 40, 60, 70, 80), inorder(t)); // 删完仍然是合法的 BST：中序升序
        });

        test("delete：不存在的键原样返回；删到空；删根之后返回新的根", () -> {
            BstNode t = build(50, 30, 70);
            assertEquals("50(30,70)", shape(delete(t, 99)));
            assertEquals("50(30,70)", shape(delete(t, 10)));
            assertEquals(java.util.List.of(30, 50, 70), inorder(t));
            assertNull(delete(build(5), 5)); // 删掉唯一的节点
            assertNull(delete(null, 5)); // 空树
            assertEquals("3", shape(delete(build(5, 3), 5)));
            assertEquals("8", shape(delete(build(5, 8), 5)));
            assertEquals("2(-,4)", shape(delete(delete(delete(build(1, 2, 3, 4, 5), 3), 1), 5))); // 链上连删三个
            BstNode all = build(range(1, 100));
            Integer[] order = new Integer[100];
            for (int i = 0; i < 100; i++) order[i] = i + 1;
            java.util.Collections.shuffle(java.util.Arrays.asList(order), new java.util.Random(7)); // 1 到 100 的一个随机顺序
            for (int key : order) all = delete(all, key);
            assertNull(all); // 全部删光
        });

        test("kthSmallest：k = 1、k = n 与中间的 k", () -> {
            BstNode t = build(50, 30, 70, 20, 40, 60, 80); // 升序是 [20, 30, 40, 50, 60, 70, 80]
            assertEquals(20, kthSmallest(t, 1));
            assertEquals(40, kthSmallest(t, 3));
            assertEquals(50, kthSmallest(t, 4));
            assertEquals(80, kthSmallest(t, 7));
            BstNode u = build(8, 3, 10, 1, 6, 14, 4, 7, 13); // 8(3(1,6(4,7)),10(-,14(13,-)))
            assertEquals("8(3(1,6(4,7)),10(-,14(13,-)))", shape(u));
            assertEquals(1, kthSmallest(u, 1));
            assertEquals(7, kthSmallest(u, 5));
            assertEquals(8, kthSmallest(u, 6)); // 根自己排第 6
            assertEquals(14, kthSmallest(u, 9));
        });

        test("kthSmallest：单节点、两条链，以及 10 万个随机键与排序结果一致", () -> {
            assertEquals(5, kthSmallest(build(5), 1));
            BstNode leftChain = build(5, 4, 3, 2, 1); // 5(4(3(2(1,-),-),-),-)
            BstNode rightChain = build(1, 2, 3, 4, 5); // 1(-,2(-,3(-,4(-,5))))
            for (int k = 1; k <= 5; k++) {
                assertEquals(k, kthSmallest(leftChain, k));
                assertEquals(k, kthSmallest(rightChain, k));
            }
            int[] keys = new java.util.Random(11).ints(100_000, -1_000_000, 1_000_000).distinct().toArray();
            int[] sorted = keys.clone();
            java.util.Arrays.sort(sorted);
            BstNode big = build(keys);
            assertEquals(sorted.length, inorder(big).size());
            for (int k : new int[]{1, 2, sorted.length / 2, sorted.length - 1, sorted.length}) {
                assertEquals(sorted[k - 1], kthSmallest(big, k));
            }
        });

        test("isValidBst：合法的 BST，包括手工拼出来的树与 int 极值", () -> {
            assertTrue(isValidBst(null)); // 空树
            assertTrue(isValidBst(build(5)));
            assertTrue(isValidBst(build(50, 30, 70, 20, 40, 60, 80)));
            assertTrue(isValidBst(build(range(1, 100)))); // 链也是合法的 BST
            assertTrue(isValidBst(build(4, 2, 6, 1, 3, 5, 7)));
            assertTrue(isValidBst(n(10, n(5, null, n(8, null, null)), n(15, n(12, null, null), null)))); // 8 在 5 的右边、12 在 15 的左边
            assertTrue(isValidBst(n(Integer.MIN_VALUE, null, n(Integer.MAX_VALUE, null, null))));
            assertTrue(isValidBst(n(Integer.MAX_VALUE, n(Integer.MIN_VALUE, null, null), null)));
        });

        test("isValidBst：只比较父子会漏掉的反例（孙子违反了祖先）", () -> {
            // 10(5,15(6,20))：每对父子都合规，但 6 落在 10 的右子树里，比 10 小
            assertFalse(isValidBst(n(10, n(5, null, null), n(15, n(6, null, null), n(20, null, null)))));
            assertTrue(isValidBst(n(10, n(5, null, null), n(15, n(12, null, null), n(20, null, null))))); // 把 6 换成 12 就合法
            assertFalse(isValidBst(n(10, n(5, n(1, null, null), n(12, null, null)), null))); // 12 在 10 的左子树里
            assertFalse(isValidBst(n(10, n(5, n(3, n(12, null, null), null), null), null))); // 违规的键藏得更深
            assertFalse(isValidBst(n(20, n(10, null, null), n(30, n(25, n(5, null, null), null), null)))); // 5 在 20 的右子树里
        });

        test("isValidBst：重复的键不允许", () -> {
            assertTrue(isValidBst(n(5, n(3, null, null), n(8, null, null))));
            assertFalse(isValidBst(n(5, n(5, null, null), null))); // 左孩子等于根
            assertFalse(isValidBst(n(5, null, n(5, null, null)))); // 右孩子等于根
            assertFalse(isValidBst(n(5, n(3, null, n(5, null, null)), null))); // 与根相等的键藏在深处
            assertFalse(isValidBst(n(10, n(5, n(1, null, null), n(7, null, null)), n(15, n(10, null, null), n(20, null, null))))); // 两处 10
            assertFalse(isValidBst(n(Integer.MIN_VALUE, n(Integer.MIN_VALUE, null, null), null)));
        });

        done();
    }

    /** 手工拼一个节点（左右孩子可以为 null）：用来造“不是用 insert 建出来”的树。 */
    static BstNode n(int key, BstNode left, BstNode right) {
        BstNode node = new BstNode(key);
        node.left = left;
        node.right = right;
        return node;
    }

    /** 把树写成一行：空树 "-"，叶子 "4"，一般写成 "根(左,右)"，缺失的孩子记作 "-"。 */
    static String shape(BstNode node) {
        if (node == null) return "-";
        if (node.left == null && node.right == null) return String.valueOf(node.key);
        return node.key + "(" + shape(node.left) + "," + shape(node.right) + ")";
    }
}
