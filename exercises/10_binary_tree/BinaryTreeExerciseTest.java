import static dsa.Test.assertEquals;
import static dsa.Test.assertNull;
import static dsa.Test.done;
import static dsa.Test.test;

/** 第 10 课判题测试：运行方式 ./jw test 10（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 preorder(...)，不用每次加 BinaryTreeExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class BinaryTreeExerciseTest extends BinaryTreeExercise {

    public static void main(String[] args) {
        test("preorder：满二叉树与带空位的树", () -> {
            assertEquals(java.util.List.of(1, 2, 4, 5, 3, 6, 7), preorder(build(1, 2, 3, 4, 5, 6, 7)));
            assertEquals(java.util.List.of(1, 2, 3), preorder(build(1, null, 2, 3))); // 1(-,2(3,-))：没有左孩子，先根再右
            assertEquals(java.util.List.of(1, 2, 5, 3, 6), preorder(build(1, 2, 3, null, 5, 6))); // 1(2(-,5),3(6,-))
        });

        test("preorder：空树、单节点与只有一侧的树", () -> {
            assertEquals(java.util.List.of(), preorder(build()));
            assertEquals(java.util.List.of(5), preorder(build(5)));
            assertEquals(java.util.List.of(1, 2), preorder(build(1, 2))); // 1(2,-)
            assertEquals(java.util.List.of(1, 2), preorder(build(1, null, 2))); // 1(-,2)：前序相同，但树不同
        });

        test("inorder：满二叉树与带空位的树", () -> {
            assertEquals(java.util.List.of(4, 2, 5, 1, 6, 3, 7), inorder(build(1, 2, 3, 4, 5, 6, 7)));
            assertEquals(java.util.List.of(1, 3, 2), inorder(build(1, null, 2, 3))); // 1(-,2(3,-))：根最先被访问
            assertEquals(java.util.List.of(2, 5, 1, 6, 3), inorder(build(1, 2, 3, null, 5, 6)));
        });

        test("inorder：空树、单节点；二叉搜索树的中序是升序", () -> {
            assertEquals(java.util.List.of(), inorder(build()));
            assertEquals(java.util.List.of(5), inorder(build(5)));
            assertEquals(java.util.List.of(1, 3, 4, 5, 8), inorder(build(5, 3, 8, 1, 4))); // 左小右大的树：中序正好升序
        });

        test("levelOrder：按层分组、层内从左到右", () -> {
            assertEquals(java.util.List.of(java.util.List.of(1), java.util.List.of(2, 3), java.util.List.of(4, 5, 6, 7)),
                    levelOrder(build(1, 2, 3, 4, 5, 6, 7)));
            assertEquals(java.util.List.of(java.util.List.of(1), java.util.List.of(2, 3), java.util.List.of(5, 6)),
                    levelOrder(build(1, 2, 3, null, 5, 6))); // 第 3 层只有 5 和 6
            assertEquals(java.util.List.of(java.util.List.of(3), java.util.List.of(9, 20), java.util.List.of(15, 7)),
                    levelOrder(build(3, 9, 20, null, null, 15, 7)));
        });

        test("levelOrder：空树、单节点与单侧的链", () -> {
            assertEquals(java.util.List.of(), levelOrder(build())); // 空树：空列表，不是 null
            assertEquals(java.util.List.of(java.util.List.of(5)), levelOrder(build(5))); // 单节点：只有一层
            assertEquals(java.util.List.of(java.util.List.of(1), java.util.List.of(2), java.util.List.of(3)),
                    levelOrder(build(1, null, 2, null, 3))); // 右斜链：每层一个节点
            assertEquals(java.util.List.of(java.util.List.of(1), java.util.List.of(2), java.util.List.of(3)),
                    levelOrder(build(1, 2, null, 3))); // 左斜链
        });

        test("maxDepth：满二叉树、单侧链与空树", () -> {
            assertEquals(3, maxDepth(build(3, 9, 20, null, null, 15, 7)));
            assertEquals(3, maxDepth(build(1, 2, 3, 4, 5)));
            assertEquals(0, maxDepth(build())); // 空树为 0
            assertEquals(1, maxDepth(build(5)));
            assertEquals(4, maxDepth(build(1, null, 2, null, 3, null, 4))); // 1(-,2(-,3(-,4)))
            assertEquals(4, maxDepth(build(1, 2, null, 3, null, 4))); // 1(2(3(4,-),-))
        });

        test("maxDepth：只看最长的那一条路", () -> {
            assertEquals(3, maxDepth(build(1, 2, 3, null, null, null, 7))); // 1(2,3(-,7))：左边只有 2 层
            assertEquals(4, maxDepth(build(1, 2, 3, 4, 5, 6, 7, 8))); // 8 挂在最左下：多出一层
            assertEquals(3, maxDepth(build(1, 2, 3, 4, null, null, null))); // 1(2(4,-),3)
        });

        test("isSymmetric：对称与不对称", () -> {
            assertEquals(true, isSymmetric(build(1, 2, 2, 3, 4, 4, 3))); // 1(2(3,4),2(4,3))
            assertEquals(false, isSymmetric(build(1, 2, 2, null, 3, null, 3))); // 1(2(-,3),2(-,3))：结构相同但不是镜像
            assertEquals(false, isSymmetric(build(1, 2, 3))); // 左右子树的值就不同
            assertEquals(false, isSymmetric(build(1, 2, 2, 2, null, 2, null))); // 1(2(2,-),2(2,-))：不是镜像
            assertEquals(false, isSymmetric(build(1, 2, 2, 3, 4, 4, 5))); // 值不相等：3 对 5
        });

        test("isSymmetric：空树、单节点、值相同但结构不同", () -> {
            assertEquals(true, isSymmetric(build()));
            assertEquals(true, isSymmetric(build(5)));
            assertEquals(true, isSymmetric(build(1, 2, 2)));
            assertEquals(true, isSymmetric(build(1, 2, 2, 2, 2, 2, 2))); // 值全部相同且结构对称
            assertEquals(true, isSymmetric(build(1, 2, 2, 3, null, null, 3))); // 1(2(3,-),2(-,3))
            assertEquals(false, isSymmetric(build(1, 2, 2, 3, null, null, null))); // 1(2(3,-),2)：右边少一个节点
            assertEquals(false, isSymmetric(build(1, null, 2))); // 只有一侧有子树
        });

        test("buildFromPreIn：满二叉树、带空位的树与不对称的树", () -> {
            assertEquals("1(2(4,5),3(6,7))",
                    toText(buildFromPreIn(new int[]{1, 2, 4, 5, 3, 6, 7}, new int[]{4, 2, 5, 1, 6, 3, 7})));
            assertEquals("3(9,20(15,7))",
                    toText(buildFromPreIn(new int[]{3, 9, 20, 15, 7}, new int[]{9, 3, 15, 20, 7})));
            assertEquals("-1", toText(buildFromPreIn(new int[]{-1}, new int[]{-1}))); // 负数也是合法的节点值
            assertEquals("1(-,2(3,-))", toText(buildFromPreIn(new int[]{1, 2, 3}, new int[]{1, 3, 2}))); // 根没有左子树
            // 9 个节点、左右严重不对称：8(3(1,6(4,7)),10(-,14(13,-)))
            assertEquals("8(3(1,6(4,7)),10(-,14(13,-)))",
                    toText(buildFromPreIn(new int[]{8, 3, 1, 6, 4, 7, 10, 14, 13}, new int[]{1, 3, 4, 6, 7, 8, 10, 13, 14})));
        });

        test("buildFromPreIn：空数组、单节点、左右斜链与空左子树", () -> {
            assertNull(buildFromPreIn(new int[]{}, new int[]{}));
            assertEquals("5", toText(buildFromPreIn(new int[]{5}, new int[]{5})));
            assertEquals("3(2(1,-),-)", toText(buildFromPreIn(new int[]{3, 2, 1}, new int[]{1, 2, 3}))); // 左斜链
            assertEquals("1(-,2(-,3))", toText(buildFromPreIn(new int[]{1, 2, 3}, new int[]{1, 2, 3}))); // 右斜链
            assertEquals("1(2,3(-,4))", toText(buildFromPreIn(new int[]{1, 2, 3, 4}, new int[]{2, 1, 3, 4}))); // 3 没有左孩子
            assertEquals("1(2(4,5),3(6,7))", // 重建结果的 toText 与直接按层序建出的同一棵树一致
                    toText(buildFromPreIn(new int[]{1, 2, 4, 5, 3, 6, 7}, new int[]{4, 2, 5, 1, 6, 3, 7})));
            // 10 没有左孩子、14 没有右孩子：层序数组是 8 3 10 1 6 null 14 null null 4 7 13 null（13 是 14 的左孩子）
            assertEquals(toText(build(8, 3, 10, 1, 6, null, 14, null, null, 4, 7, 13, null)),
                    toText(buildFromPreIn(new int[]{8, 3, 1, 6, 4, 7, 10, 14, 13}, new int[]{1, 3, 4, 6, 7, 8, 10, 13, 14})));
        });

        done();
    }
}
