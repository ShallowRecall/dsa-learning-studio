import static dsa.Test.assertEquals;
import static dsa.Test.assertFalse;
import static dsa.Test.assertThrows;
import static dsa.Test.assertTrue;
import static dsa.Test.done;
import static dsa.Test.test;

import java.util.NoSuchElementException;

/** 第 04 课判题测试：运行方式 ./jw test 04（模板没写完时会 FAIL，这是预期结果）。 */
// 继承练习类只是为了在测试里直接写 isBalanced(...)，不用每次加 StackExercise. 前缀
// （Java 不允许从无名包做 static import）。
public class StackExerciseTest extends StackExercise {

    public static void main(String[] args) {
        test("isBalanced：合法的配对与嵌套", () -> {
            assertTrue(isBalanced("()[]{}"));
            assertTrue(isBalanced("{[]}"));
            assertTrue(isBalanced("({[]})"));
            assertTrue(isBalanced(""));
        });

        test("isBalanced：忽略括号以外的字符", () -> {
            assertTrue(isBalanced("a(b[c]{d}e)f"));
            assertTrue(isBalanced("no brackets here"));
            assertTrue(isBalanced("if (x[0] == y) { go(); }"));
        });

        test("isBalanced：不配对、顺序错、括号多余", () -> {
            assertFalse(isBalanced("(]")); // 类型不对
            assertFalse(isBalanced("([)]")); // 交叉：读到 ] 时栈顶是 (
            assertFalse(isBalanced("(((")); // 左括号多了，读完栈不为空
            assertFalse(isBalanced(")))")); // 右括号多了，栈已经空了
            assertFalse(isBalanced(")"));
            assertFalse(isBalanced("{("));
        });

        test("evalRpn：经典用例", () -> {
            assertEquals(14, evalRpn(new String[]{"2", "3", "4", "*", "+"})); // 2 + 3 * 4
            assertEquals(6, evalRpn(new String[]{"4", "13", "5", "/", "+"})); // 4 + 13 / 5
            assertEquals(22, evalRpn(new String[]{"10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"}));
        });

        test("evalRpn：单个数字、负数与空数组", () -> {
            assertEquals(42, evalRpn(new String[]{"42"}));
            assertEquals(-3, evalRpn(new String[]{"-3"}));
            assertEquals(0, evalRpn(new String[]{})); // 空表达式规定为 0
        });

        test("evalRpn：减法和除法的操作数顺序、整数除法向零截断", () -> {
            assertEquals(6, evalRpn(new String[]{"10", "4", "-"})); // 先弹出的是右操作数 4
            assertEquals(-6, evalRpn(new String[]{"4", "10", "-"}));
            assertEquals(-2, evalRpn(new String[]{"6", "-3", "/"}));
            assertEquals(-3, evalRpn(new String[]{"-7", "2", "/"})); // 向零截断，不是向下取整的 -4
            assertEquals(3, evalRpn(new String[]{"7", "2", "/"}));
            assertEquals(-10, evalRpn(new String[]{"2", "3", "4", "*", "-"})); // 2 - 3 * 4
        });

        test("dailyTemperatures：经典用例", () -> {
            assertEquals(new int[]{1, 1, 4, 2, 1, 1, 0, 0}, dailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73}));
        });

        test("dailyTemperatures：单调、相等、空数组与单个元素", () -> {
            assertEquals(new int[]{0, 0, 0, 0}, dailyTemperatures(new int[]{90, 80, 70, 60})); // 一直变冷
            assertEquals(new int[]{1, 1, 1, 0}, dailyTemperatures(new int[]{60, 70, 80, 90})); // 一直变暖
            assertEquals(new int[]{3, 2, 1, 0}, dailyTemperatures(new int[]{70, 70, 70, 80})); // 相等不算更暖
            assertEquals(new int[]{}, dailyTemperatures(new int[]{}));
            assertEquals(new int[]{0}, dailyTemperatures(new int[]{50}));
        });

        test("IntStack：后进先出，peek 不移除，size 与 isEmpty", () -> {
            IntStack stack = new IntStack();
            assertTrue(stack.isEmpty());
            stack.push(1);
            stack.push(2);
            stack.push(3);
            assertEquals(3, stack.size());
            assertEquals(3, stack.peek()); // 栈顶是最后入栈的 3
            assertEquals(3, stack.peek()); // 连续 peek 结果不变：没有移除
            assertEquals(3, stack.size());
            assertEquals(3, stack.pop());
            assertEquals(2, stack.pop());
            assertFalse(stack.isEmpty());
            stack.push(9);
            assertEquals(9, stack.pop());
            assertEquals(1, stack.pop()); // 最早入栈的最后出栈
            assertTrue(stack.isEmpty());
            assertEquals(0, stack.size());
        });

        test("IntStack：空栈 pop / peek 抛 NoSuchElementException，多次扩容后顺序依然正确", () -> {
            IntStack stack = new IntStack();
            assertThrows(NoSuchElementException.class, () -> stack.pop());
            assertThrows(NoSuchElementException.class, () -> stack.peek());
            int[] expected = new int[1000], actual = new int[1000];
            for (int i = 1; i <= 1000; i++) {
                stack.push(i);
                expected[1000 - i] = i; // 期望的出栈顺序：1000, 999, …, 1
            }
            assertEquals(1000, stack.size());
            for (int i = 0; i < 1000; i++) {
                actual[i] = stack.pop();
            }
            assertEquals(expected, actual);
            assertTrue(stack.isEmpty());
        });

        done();
    }
}
