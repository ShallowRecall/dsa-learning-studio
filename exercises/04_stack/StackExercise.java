// [练习 04] 栈：括号匹配、逆波兰表达式、每日温度、手写 IntStack
// 要求：
//   1. boolean isBalanced(String s)：判断字符串里的圆括号、方括号、花括号是否正确配对嵌套。
//      只考虑 ( ) [ ] { } 六种字符，其他字符一律忽略。空串（或不含括号）返回 true。
//      合法："()[]{}"、"{[]}"、"a(b[c]{d}e)f"；不合法："(]"、"([)]"、"((("、")"。
//   2. int evalRpn(String[] tokens)：求逆波兰表达式（后缀表达式）的值，tokens 保证是合法的表达式。
//      运算符只有 "+" "-" "*" "/"；除法是整数除法，向零截断（例如 6 / -3 = -2，-7 / 2 = -3）。
//      操作数可能是负数或多位数（例如 "-11"、"100"）。tokens 为空数组时返回 0。
//   3. int[] dailyTemperatures(int[] temps)：answer[i] 是第 i 天之后第一个“更暖”（严格更大）的日子
//      与第 i 天相隔的天数，之后没有更暖的日子则为 0。返回数组长度等于 temps.length（temps 为空时返回空数组）。
//      要求用单调栈：每个下标最多入栈、出栈一次，时间 O(n)。
//   4. IntStack：基于 int[] 的栈，容量不足时自动扩容（初始容量与扩容倍数不限，但 push 必须是均摊 O(1)）。
//      字段与构造器已给出，不要改。IntStack() 构造空栈。
//      void push(int v)：入栈。
//      int pop()：弹出并返回栈顶；空栈抛 java.util.NoSuchElementException。
//      int peek()：返回栈顶但不移除；空栈同样抛 java.util.NoSuchElementException。
//      boolean isEmpty()：是否为空。int size()：元素个数。
// 提示：
//   - 第 1 题：左括号入栈；右括号来了，栈为空或栈顶不配对就返回 false；读完后栈必须为空。
//   - 第 2 题：遇到运算符时，先弹出的是右操作数 b，再弹出左操作数 a，计算的是 a op b。
//   - 第 3 题：栈里存下标。只要栈顶那天的温度比今天低，就弹出它并填写它的答案（今天下标减去它的下标）；
//     最后把今天的下标入栈。
//   - 第 4 题：用 size 记录元素个数，data[size - 1] 就是栈顶。
//   - 判题测试在 StackExerciseTest.java（只读，不要修改）：./jw test 04
public class StackExercise {

    /** 要求 4：基于数组的栈 */
    public static class IntStack {
        private int[] data = new int[8];   // 底层数组：容量不够时换一个更大的
        private int size;                  // 元素个数；栈顶是 data[size - 1]

        public IntStack() {
        }

        /** 入栈；容量不足时自动扩容 */
        public void push(int v) {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 04-4: push");
        }

        /** 弹出并返回栈顶；空栈抛 java.util.NoSuchElementException */
        public int pop() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 04-4: pop");
        }

        /** 返回栈顶但不移除；空栈抛 java.util.NoSuchElementException */
        public int peek() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 04-4: peek");
        }

        /** 是否为空 */
        public boolean isEmpty() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 04-4: isEmpty");
        }

        /** 元素个数 */
        public int size() {
            // TODO: 请补全实现
            throw new UnsupportedOperationException("练习 04-4: size");
        }
    }

    /** 要求 1：括号是否正确配对嵌套 */
    public static boolean isBalanced(String s) {
        // TODO: 请补全实现
        return false;
    }

    /** 要求 2：逆波兰表达式求值 */
    public static int evalRpn(String[] tokens) {
        // TODO: 请补全实现
        return 0;
    }

    /** 要求 3：每一天到下一个更暖日子的天数（单调栈） */
    public static int[] dailyTemperatures(int[] temps) {
        // TODO: 请补全实现
        return new int[0];
    }
}
