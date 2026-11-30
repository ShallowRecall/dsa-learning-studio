// ============================================================================
// 第 04 课：栈 —— 括号匹配、求值与单调栈
// ============================================================================
// 学习目标：
//   1. 理解后进先出（LIFO），手写一个基于数组、会自动扩容的栈
//   2. 知道工程里为什么推荐 ArrayDeque，而不是遗留类 java.util.Stack
//   3. 会用栈解决三类经典问题：括号匹配、表达式求值、单调栈（下一个更大元素）
//   4. 会用两个栈实现队列，并解释它为什么是均摊 O(1)
//   5. 说清函数调用栈与递归的关系
//
// 运行方式：
//   ./jw run 04          （等价于 java -ea lessons/04_stack/StackDemo.java）
//
// [注意] 每一行输出后面的箭头注释是程序的预期输出，由 scripts/verify_lessons.py 逐行比对。
// ============================================================================

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Supplier;

public class StackDemo {

    public static void main(String[] args) {
        System.out.println("\n=== 1. 后进先出：手写数组栈，以及该用哪个类 ===");
        // -> 输出: === 1. 后进先出：手写数组栈，以及该用哪个类 ===
        demoLifo();

        System.out.println("\n=== 2. 括号匹配：栈里只放还没配对的左括号 ===");
        // -> 输出: === 2. 括号匹配：栈里只放还没配对的左括号 ===
        demoBrackets();

        System.out.println("\n=== 3. 逆波兰表达式（后缀）求值 ===");
        // -> 输出: === 3. 逆波兰表达式（后缀）求值 ===
        demoRpn();

        System.out.println("\n=== 4. 单调栈：下一个更暖的日子 ===");
        // -> 输出: === 4. 单调栈：下一个更暖的日子 ===
        demoMonotonic();

        System.out.println("\n=== 5. 两个栈实现队列；函数调用栈与递归 ===");
        // -> 输出: === 5. 两个栈实现队列；函数调用栈与递归 ===
        demoQueueAndCallStack();
    }

    /** 运行一段代码，把它抛出的异常写成 "异常类名: 信息" 返回（输出是确定的，不会打出随机的堆栈）。 */
    static String caught(Supplier<?> code) {
        try {
            code.get();
            return "没有抛出异常";
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName() + (e.getMessage() == null ? "" : ": " + e.getMessage());
        }
    }

    /** 按终端显示宽度右补空格（中文等全角字符算 2 列），让含中文的表格对齐。 */
    static String pad(String text, int width) {
        int used = 0;
        for (int i = 0; i < text.length(); i++) {
            used += text.charAt(i) > 0x2E7F ? 2 : 1;
        }
        return text + " ".repeat(Math.max(0, width - used));
    }

    /** 把 ArrayDeque 表示的栈按“栈底在左、栈顶在右”打印，例如 [{ [ ( ]。 */
    static String bottomToTop(Deque<?> stack) {
        StringBuilder sb = new StringBuilder("[");
        for (Iterator<?> it = stack.descendingIterator(); it.hasNext(); ) {
            sb.append(it.next()).append(' ');
        }
        return sb.append(']').toString();
    }

    /**
     * 手写的数组栈：只在数组的同一端（末尾）进出，所以 push / pop / peek 都是 O(1)。
     * [原理] 栈是“操作受限的数组 / 链表”：只允许在一端进出。限制换来的是更简单的不变量和更高的效率。
     */
    static class IntStack {
        private int[] data = new int[8];
        private int size;   // 栈顶是 data[size - 1]；size 同时是元素个数

        /** 入栈。 [复杂度] 不扩容 O(1)；装满时搬 n 个元素 O(n)；连续 push 均摊 O(1)。 */
        void push(int v) {
            if (size == data.length) {
                data = Arrays.copyOf(data, data.length * 2);   // 容量翻倍（做法与第 02 课的动态数组相同）
            }
            data[size++] = v;
        }

        /** 出栈并返回栈顶。 [复杂度] O(1)。 */
        int pop() {
            if (size == 0) {
                throw new NoSuchElementException("栈是空的");
            }
            return data[--size];
        }

        /** 返回栈顶但不移除。 [复杂度] O(1)。 */
        int peek() {
            if (size == 0) {
                throw new NoSuchElementException("栈是空的");
            }
            return data[size - 1];
        }

        boolean isEmpty() {
            return size == 0;
        }

        int size() {
            return size;
        }

        int capacity() {
            return data.length;
        }

        @Override
        public String toString() {   // 从栈底到栈顶，例如 [1 2 3]；空栈是 []
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < size; i++) {
                sb.append(i == 0 ? "" : " ").append(data[i]);
            }
            return sb.append(']').toString();
        }
    }

    // ---------------------------------------------------------------- 1. LIFO

    static void demoLifo() {
        IntStack stack = new IntStack();
        stack.push(1);
        stack.push(2);
        stack.push(3);
        System.out.println("push 1、2、3：" + stack + "   （右边是栈顶，只能从这一端进出）");
        // -> 输出: push 1、2、3：[1 2 3]   （右边是栈顶，只能从这一端进出）
        System.out.println("pop() = " + stack.pop() + "，再 pop() = " + stack.pop() + "，剩下 " + stack + "   ← 后进先出（LIFO）");
        // -> 输出: pop() = 3，再 pop() = 2，剩下 [1]   ← 后进先出（LIFO）
        System.out.println("peek() = " + stack.peek() + "（只看不取），size = " + stack.size() + "，isEmpty = " + stack.isEmpty());
        // -> 输出: peek() = 1（只看不取），size = 1，isEmpty = false
        stack.pop();
        System.out.println("全部弹出后再 pop → " + caught(() -> stack.pop()) + "，peek → " + caught(() -> stack.peek()));
        // -> 输出: 全部弹出后再 pop → NoSuchElementException: 栈是空的，peek → NoSuchElementException: 栈是空的
        for (int i = 1; i <= 9; i++) {
            stack.push(i);
        }
        System.out.println("连续 push 9 个：size = " + stack.size() + "，capacity = " + stack.capacity() + "   ← 装满 8 个后翻倍");
        // -> 输出: 连续 push 9 个：size = 9，capacity = 16   ← 装满 8 个后翻倍
        // [原理] java.util.Stack 是 1995 年的遗留类：继承自 Vector，方法带 synchronized（单线程也要付出加锁开销），
        //        还把 Vector 的 get(i)、insertElementAt 一并继承下来，调用者可以绕过“只能在栈顶操作”的约定。
        System.out.println(pad("类", 18) + pad("底层", 16) + pad("线程安全", 22) + "评价");
        // -> 输出: 类                底层            线程安全              评价
        System.out.println(pad("java.util.Stack", 18) + pad("Vector（数组）", 16) + pad("方法带 synchronized", 22) + "遗留类：有同步开销，还能按下标乱改");
        // -> 输出: java.util.Stack   Vector（数组）  方法带 synchronized   遗留类：有同步开销，还能按下标乱改
        System.out.println(pad("ArrayDeque", 18) + pad("环形数组", 16) + pad("不同步", 22) + "推荐：更快，只暴露两端操作");
        // -> 输出: ArrayDeque        环形数组        不同步                推荐：更快，只暴露两端操作
        // [最佳实践] 要栈就用 Deque<Character> stack = new ArrayDeque<>();（Java 6 起的官方建议），不允许 null 元素。
        Deque<Integer> deque = new ArrayDeque<>();
        deque.push(1);
        deque.push(2);
        System.out.println("ArrayDeque：push(1)、push(2) 之后 pop() = " + deque.pop() + "，peek() = " + deque.peek());
        // -> 输出: ArrayDeque：push(1)、push(2) 之后 pop() = 2，peek() = 1
        System.out.println("空栈时 ArrayDeque.pop() → " + caught(() -> new ArrayDeque<Integer>().pop())
                + "；peek() 返回 " + new ArrayDeque<Integer>().peek() + "（不抛异常）");
        // -> 输出: 空栈时 ArrayDeque.pop() → NoSuchElementException；peek() 返回 null（不抛异常）
    }

    // ---------------------------------------------------------------- 2. 括号匹配

    /**
     * 括号匹配：左括号入栈；右括号来了，看栈顶是不是与它配对的左括号。
     * [原理] 最近出现的左括号必须最先被闭合，这正是后进先出。
     * [复杂度] 时间 O(n)，额外空间 O(n)（最坏情况全是左括号）。
     */
    static boolean isBalanced(String s, boolean trace) {
        Deque<Character> stack = new ArrayDeque<>();   // 只存“还没配对”的左括号
        for (char c : s.toCharArray()) {
            if ("([{".indexOf(c) >= 0) {
                stack.push(c);
                if (trace) {
                    System.out.println("读入 " + c + "：" + pad("左括号，入栈", 30) + "栈：" + bottomToTop(stack));
                    // -> 输出: 读入 {：左括号，入栈                  栈：[{ ]
                    // -> 输出: 读入 [：左括号，入栈                  栈：[{ [ ]
                    // -> 输出: 读入 (：左括号，入栈                  栈：[{ [ ( ]
                }
            } else if (")]}".indexOf(c) >= 0) {
                char expected = "([{".charAt(")]}".indexOf(c));   // 和 c 配对的左括号
                if (stack.isEmpty() || stack.peek() != expected) {
                    return false;   // 右括号多了（栈空），或类型对不上
                }
                char top = stack.pop();
                if (trace) {
                    System.out.println("读入 " + c + "：" + pad("右括号，和栈顶 " + top + " 配对，弹出", 30) + "栈：" + bottomToTop(stack));
                    // -> 输出: 读入 )：右括号，和栈顶 ( 配对，弹出   栈：[{ [ ]
                    // -> 输出: 读入 ]：右括号，和栈顶 [ 配对，弹出   栈：[{ ]
                    // -> 输出: 读入 }：右括号，和栈顶 { 配对，弹出   栈：[]
                }
            }   // 其他字符直接忽略
        }
        return stack.isEmpty();   // 读完了还剩左括号，说明左括号多了
    }

    static void demoBrackets() {
        System.out.println("逐字符处理 \"{[()]}\"（右边是栈顶）：");
        // -> 输出: 逐字符处理 "{[()]}"（右边是栈顶）：
        System.out.println("读完且栈为空 → " + isBalanced("{[()]}", true));
        // -> 输出: 读完且栈为空 → true
        System.out.println("再测几个：{[]} → " + isBalanced("{[]}", false) + "，([)] → " + isBalanced("([)]", false)
                + "，((( → " + isBalanced("(((", false) + "，) → " + isBalanced(")", false));
        // -> 输出: 再测几个：{[]} → true，([)] → false，((( → false，) → false
        System.out.println("失败有两种：([)] 读到 ] 时栈顶是 (，对不上；((( 和 ) 则是读完之后栈不空、或右括号来时栈已空");
        // -> 输出: 失败有两种：([)] 读到 ] 时栈顶是 (，对不上；((( 和 ) 则是读完之后栈不空、或右括号来时栈已空
    }

    // ---------------------------------------------------------------- 3. 逆波兰表达式

    /** 判断是不是四则运算符。 */
    static boolean isOperator(String token) {
        return "+-*/".contains(token) && token.length() == 1;
    }

    /**
     * 逆波兰表达式（后缀）求值：操作数在前、运算符在后，不需要括号和优先级。
     * [原理] 从左往右扫：数字入栈；遇到运算符就弹出两个操作数算一下，结果再入栈。扫描结束时栈里只剩答案。
     * [复杂度] 时间 O(n)，额外空间 O(n)。
     */
    static int evalRpn(String[] tokens, boolean trace) {
        IntStack stack = new IntStack();
        for (String token : tokens) {
            String action;
            if (isOperator(token)) {
                int b = stack.pop(), a = stack.pop();   // 先弹出的是右操作数：减法和除法对顺序敏感
                int result = switch (token) {
                    case "+" -> a + b;
                    case "-" -> a - b;
                    case "*" -> a * b;
                    default -> a / b;   // 整数除法向零截断：-7 / 2 是 -3
                };
                stack.push(result);
                action = "弹出 " + b + " 和 " + a + "，算 " + a + " " + token + " " + b + " = " + result + "，入栈";
            } else {
                stack.push(Integer.parseInt(token));
                action = "数字，入栈";
            }
            if (trace) {
                System.out.println(pad(token, 6) + pad(action, 38) + "栈：" + stack);
                // -> 输出: 2     数字，入栈                            栈：[2]
                // -> 输出: 3     数字，入栈                            栈：[2 3]
                // -> 输出: 4     数字，入栈                            栈：[2 3 4]
                // -> 输出: *     弹出 4 和 3，算 3 * 4 = 12，入栈      栈：[2 12]
                // -> 输出: +     弹出 12 和 2，算 2 + 12 = 14，入栈    栈：[14]
            }
        }
        return stack.pop();
    }

    static void demoRpn() {
        System.out.println("求值 \"2 3 4 * +\"（等价于中缀的 2 + 3 * 4，不需要括号和优先级）：");
        // -> 输出: 求值 "2 3 4 * +"（等价于中缀的 2 + 3 * 4，不需要括号和优先级）：
        System.out.println("结果是 " + evalRpn(new String[]{"2", "3", "4", "*", "+"}, true));
        // -> 输出: 结果是 14
        System.out.println("\"4 13 5 / +\" = " + evalRpn(new String[]{"4", "13", "5", "/", "+"}, false)
                + "，\"6 -3 /\" = " + evalRpn(new String[]{"6", "-3", "/"}, false)
                + "，\"-7 2 /\" = " + evalRpn(new String[]{"-7", "2", "/"}, false) + "（整数除法向零截断）");
        // -> 输出: "4 13 5 / +" = 6，"6 -3 /" = -2，"-7 2 /" = -3（整数除法向零截断）
    }

    // ---------------------------------------------------------------- 4. 单调栈

    /**
     * 每日温度：answer[i] 是离第 i 天最近的“更暖”日子相隔的天数，没有则为 0。
     * [原理] 栈里存下标，对应的温度从栈底到栈顶递减。今天更暖，栈顶那些天的答案就确定了，把它们弹出；
     *        然后今天入栈，继续等以后更暖的一天。
     * [复杂度] 时间 O(n)：每个下标最多入栈一次、出栈一次，内层 while 的总步数不超过 n；额外空间 O(n)。
     */
    static int[] dailyTemperatures(int[] temps, boolean trace) {
        int[] answer = new int[temps.length];
        Deque<Integer> stack = new ArrayDeque<>();   // 存下标，栈顶是“最近的、还没等到更暖天气”的那天
        for (int i = 0; i < temps.length; i++) {
            StringBuilder popped = new StringBuilder();
            while (!stack.isEmpty() && temps[stack.peek()] < temps[i]) {
                int j = stack.pop();
                answer[j] = i - j;
                popped.append(popped.length() == 0 ? "" : "、").append(j).append("（等了 ").append(i - j).append(" 天）");
            }
            stack.push(i);
            if (trace) {
                System.out.println("第 " + i + " 天 " + temps[i] + " 度：" + pad("弹出 " + (popped.length() == 0 ? "无" : popped) + "，" + i + " 入栈", 46)
                        + "栈：" + bottomToTop(stack));
                // -> 输出: 第 0 天 73 度：弹出 无，0 入栈                               栈：[0 ]
                // -> 输出: 第 1 天 74 度：弹出 0（等了 1 天），1 入栈                   栈：[1 ]
                // -> 输出: 第 2 天 75 度：弹出 1（等了 1 天），2 入栈                   栈：[2 ]
                // -> 输出: 第 3 天 71 度：弹出 无，3 入栈                               栈：[2 3 ]
                // -> 输出: 第 4 天 76 度：弹出 3（等了 1 天）、2（等了 2 天），4 入栈   栈：[4 ]
                // -> 输出: 第 5 天 73 度：弹出 无，5 入栈                               栈：[4 5 ]
            }
        }
        if (trace) {
            System.out.println("循环结束，栈里还剩 " + bottomToTop(stack) + "：它们后面没有更暖的一天，答案保持 0");
            // -> 输出: 循环结束，栈里还剩 [4 5 ]：它们后面没有更暖的一天，答案保持 0
        }
        return answer;
    }

    static void demoMonotonic() {
        System.out.println("每日温度 {73, 74, 75, 71, 76, 73}：栈里存下标，对应的温度从栈底到栈顶递减");
        // -> 输出: 每日温度 {73, 74, 75, 71, 76, 73}：栈里存下标，对应的温度从栈底到栈顶递减
        int[] answer = dailyTemperatures(new int[]{73, 74, 75, 71, 76, 73}, true);
        System.out.println("答案 " + Arrays.toString(answer) + "（每天到“下一个更暖的日子”相隔的天数）");
        // -> 输出: 答案 [1, 1, 2, 1, 0, 0]（每天到“下一个更暖的日子”相隔的天数）
    }

    // ---------------------------------------------------------------- 5. 两个栈实现队列、调用栈

    /** 用两个栈实现的队列：in 只管入队，out 只管出队。 */
    static class TwoStackQueue {
        private final IntStack in = new IntStack();
        private final IntStack out = new IntStack();

        /** 入队。 [复杂度] O(1)。 */
        void enqueue(int v) {
            in.push(v);
        }

        /** 出队。 [复杂度] 均摊 O(1)：只有 out 空了才搬，每个元素一生最多从 in 搬到 out 一次。 */
        int dequeue() {
            if (out.isEmpty()) {
                while (!in.isEmpty()) {
                    out.push(in.pop());   // 把 in 整个倒进 out：先后顺序正好反过来
                }
            }
            return out.pop();
        }

        @Override
        public String toString() {
            return "in = " + in + "，out = " + out;
        }
    }

    static void demoQueueAndCallStack() {
        TwoStackQueue queue = new TwoStackQueue();
        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        System.out.println("入队 1、2、3：" + queue + "   ← 只压进 in");
        // -> 输出: 入队 1、2、3：in = [1 2 3]，out = []   ← 只压进 in
        System.out.println("出队得到 " + queue.dequeue() + "   ← out 是空的，先把 in 整个倒进 out 再弹出：" + queue);
        // -> 输出: 出队得到 1   ← out 是空的，先把 in 整个倒进 out 再弹出：in = []，out = [3 2]
        queue.enqueue(4);
        System.out.println("入队 4：" + queue);
        // -> 输出: 入队 4：in = [4]，out = [3 2]
        System.out.println("出队得到 " + queue.dequeue() + "   ← out 不空，直接弹出，不用搬：" + queue);
        // -> 输出: 出队得到 2   ← out 不空，直接弹出，不用搬：in = [4]，out = [3]
        System.out.println("出队得到 " + queue.dequeue() + "；再出队得到 " + queue.dequeue() + "（out 空了，把 4 倒过去）：" + queue);
        // -> 输出: 出队得到 3；再出队得到 4（out 空了，把 4 倒过去）：in = []，out = []
        System.out.println("每个元素最多被压入两次、弹出两次：n 次操作总共 O(n)，均摊到每次是 O(1)");
        // -> 输出: 每个元素最多被压入两次、弹出两次：n 次操作总共 O(n)，均摊到每次是 O(1)
        // [原理] 每调用一层函数，JVM 就在线程的调用栈上压一个栈帧（存参数和局部变量）；函数返回时弹出。
        //        所以“先进入的后返回”：递归天然就是栈。
        System.out.println("递归调用 factorial(2)：每进入一层就压一个栈帧，返回时弹出");
        // -> 输出: 递归调用 factorial(2)：每进入一层就压一个栈帧，返回时弹出
        factorial(2);
        System.out.println("递归太深会抛 StackOverflowError（见第 07 课）；任何递归都能改写成“自己维护一个栈”的循环");
        // -> 输出: 递归太深会抛 StackOverflowError（见第 07 课）；任何递归都能改写成“自己维护一个栈”的循环
    }

    static int depth;   // 当前的递归深度，相当于调用栈里 factorial 栈帧的个数

    /** 递归求阶乘，顺便打印调用栈的进与出。 */
    static int factorial(int n) {
        depth++;
        System.out.println("  进入 factorial(" + n + ")：调用栈里有 " + depth + " 层 factorial");
        // -> 输出:   进入 factorial(2)：调用栈里有 1 层 factorial
        // -> 输出:   进入 factorial(1)：调用栈里有 2 层 factorial
        int result = n <= 1 ? 1 : n * factorial(n - 1);
        depth--;
        System.out.println("  factorial(" + n + ") 返回 " + result + "，栈帧弹出，还剩 " + depth + " 层");
        // -> 输出:   factorial(1) 返回 1，栈帧弹出，还剩 1 层
        // -> 输出:   factorial(2) 返回 2，栈帧弹出，还剩 0 层
        return result;
    }
}

// ============================================================================
// 本课速记卡片（Cheat Sheet）
// ----------------------------------------------------------------------------
// 1. 栈 = 只在同一端进出的线性表：push / pop / peek 都是 O(1)；工程里用 Deque<Integer> s = new ArrayDeque<>();
// 2. 括号匹配：左括号入栈，右括号找栈顶配对；最后栈必须为空
// 3. 逆波兰表达式：数字入栈，运算符弹出两个操作数、结果入栈；先弹出的是右操作数
// 4. 单调栈：栈里存下标并保持对应值递减，求“下一个更大元素”只要 O(n)
// 5. 两个栈实现队列：out 空了才把 in 整个倒过去，均摊 O(1)；递归本质上就是函数调用栈
// 6. 下一课：lessons/05_queue_deque —— 队列与双端队列，环形数组
// ============================================================================
