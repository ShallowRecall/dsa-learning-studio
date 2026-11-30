package dsa;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * dsa.Test —— 本工作区自带的“迷你判题框架”，零第三方依赖，相当于 Go 标准库的 testing 包。
 *
 * <p>写在练习目录的 XxxExerciseTest.java 里：
 *
 * <pre>
 *   import static dsa.Test.*;
 *
 *   public class BinarySearchExerciseTest {
 *       public static void main(String[] args) {
 *           test("空数组返回 -1", () -&gt; assertEquals(-1, binarySearch(new int[]{}, 5)));
 *           test("找到目标返回下标", () -&gt; assertEquals(1, binarySearch(new int[]{1, 3, 5}, 3)));
 *           done();
 *       }
 *   }
 * </pre>
 *
 * <p>输出格式仿 go test -v（=== RUN / --- PASS / --- FAIL），全部用例跑完后打印汇总；
 * 只要有失败，进程退出码就是 1，所以工作台和 ./jw test 靠退出码就能判题。
 *
 * <p>[注意] 每个测试类都要以 done() 收尾：它负责打印汇总并设置退出码。
 */
public final class Test {
    private static final List<String> FAILURES = new ArrayList<>();
    private static final long STARTED = System.nanoTime();
    private static Class<?> caller;

    private Test() {
    }

    /** 注册并立刻运行一个用例；用例内的断言失败或抛出任何异常都只算这一个用例失败。 */
    public static void test(String name, Runnable body) {
        if (caller == null) {
            caller = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).getCallerClass();
        }
        System.out.println("=== RUN   " + name);
        try {
            body.run();
            System.out.println("--- PASS: " + name);
        } catch (Throwable t) {
            FAILURES.add(name);
            System.out.println("--- FAIL: " + name);
            for (String line : messageOf(t).split("\n", -1)) {
                System.out.println("    " + line);
            }
            StackTraceElement where = locate(t.getStackTrace());
            if (where != null) {
                // 只报“文件:行号”，比完整的 lambda$main$0 之类的方法名干净
                System.out.println("        at " + where.getFileName() + ":" + where.getLineNumber());
            }
        }
    }

    /** 打印汇总并设置退出码。每个测试类的 main 末尾都必须调用。 */
    public static void done() {
        String label = System.getProperty("dsa.label", caller == null ? "exercise" : caller.getSimpleName());
        String secs = String.format(java.util.Locale.ROOT, "%.2f", (System.nanoTime() - STARTED) / 1e9);
        if (FAILURES.isEmpty()) {
            System.out.println("PASS");
            System.out.println("ok    " + label + "   " + secs + "s");
            System.exit(0);
        }
        System.out.println("FAIL");
        for (String name : FAILURES) {
            System.out.println("--- FAIL: " + name);
        }
        System.out.println("FAIL  " + label + "   " + secs + "s   （" + FAILURES.size() + " 个用例失败）");
        System.exit(1);
    }

    // ---------------------------------------------------------------- 断言

    /** 深度相等：数组逐元素比较（含多维与基本类型数组），集合与映射按 equals 比较。 */
    public static void assertEquals(Object expected, Object actual) {
        if (deepEquals(expected, actual)) {
            return;
        }
        String extra = "";
        if (expected != null && actual != null && expected.getClass().isArray() && actual.getClass().isArray()
                && length(expected) != length(actual)) {
            extra = "（长度 " + length(expected) + " ≠ " + length(actual) + "）";
        }
        throw new AssertionError("期望 " + fmt(expected) + "，实际 " + fmt(actual) + extra);
    }

    /** 浮点数比较：允许误差 epsilon（例如 1e-6），避免 0.1 + 0.2 != 0.3 这类二进制误差。 */
    public static void assertEquals(double expected, double actual, double epsilon) {
        if (Double.isNaN(expected) || Math.abs(expected - actual) > epsilon) {
            throw new AssertionError("期望 " + fmt(expected) + "，实际 " + fmt(actual) + "（允许误差 " + epsilon + "）");
        }
    }

    public static void assertTrue(boolean condition) {
        if (!condition) {
            throw new AssertionError("期望 true，实际 false");
        }
    }

    public static void assertFalse(boolean condition) {
        if (condition) {
            throw new AssertionError("期望 false，实际 true");
        }
    }

    public static void assertNull(Object value) {
        if (value != null) {
            throw new AssertionError("期望 null，实际 " + fmt(value));
        }
    }

    public static void assertNotNull(Object value) {
        if (value == null) {
            throw new AssertionError("期望非 null，实际 null");
        }
    }

    /** 断言 body 会抛出 type 或其子类的异常，并把抛出的异常返回给调用者继续检查。 */
    public static <T extends Throwable> T assertThrows(Class<T> type, Runnable body) {
        try {
            body.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                @SuppressWarnings("unchecked")
                T typed = (T) t;
                return typed;
            }
            throw new AssertionError("期望抛出 " + type.getSimpleName() + "，实际抛出 " + t);
        }
        throw new AssertionError("期望抛出 " + type.getSimpleName() + "，实际没有抛出任何异常");
    }

    public static void fail(String message) {
        throw new AssertionError(message);
    }

    // ---------------------------------------------------------------- 内部工具

    private static String messageOf(Throwable t) {
        if (t instanceof StackOverflowError) {
            return "StackOverflowError：递归没有终止条件（或递归层数太深）";
        }
        if (t instanceof AssertionError) {
            return t.getMessage() == null ? "assert 失败（断言没有提供信息）" : t.getMessage();
        }
        return t.toString();
    }

    /** 在异常栈里找到第一个落在测试类内部的调用点（跳过 dsa.Test 自身与 JDK 内部帧）。 */
    private static StackTraceElement locate(StackTraceElement[] frames) {
        String owner = caller == null ? null : caller.getName();
        for (StackTraceElement frame : frames) {
            String cls = frame.getClassName();
            if (owner != null && (cls.equals(owner) || cls.startsWith(owner + "$"))) {
                return frame;
            }
        }
        return frames.length > 0 ? frames[0] : null;
    }

    private static boolean deepEquals(Object a, Object b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        if (a.getClass().isArray() && b.getClass().isArray()) {
            int n = length(a);
            if (n != length(b)) {
                return false;
            }
            for (int i = 0; i < n; i++) {
                if (a instanceof Object[] objA) {
                    if (!deepEquals(objA[i], ((Object[]) b)[i])) {
                        return false;
                    }
                } else if (!Objects.equals(Array.get(a, i), Array.get(b, i))) {
                    // 基本类型数组：装箱后用 equals 比较（不能用 ==，Integer 缓存只覆盖 -128 ~ 127）
                    return false;
                }
            }
            return true;
        }
        return a.equals(b);
    }

    private static int length(Object array) {
        return Array.getLength(array);
    }

    /** 把期望值 / 实际值打印成适合判题信息的形式：数组 [1, 2, 3]，字符串带引号，字符带单引号。 */
    public static String fmt(Object value) {
        StringBuilder sb = new StringBuilder();
        appendFmt(sb, value);
        return sb.toString();
    }

    private static void appendFmt(StringBuilder sb, Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String s) {
            sb.append('"').append(s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")).append('"');
        } else if (value instanceof Character || value instanceof CharSequence) {
            sb.append('\'').append(value).append('\'');
        } else if (value instanceof Float f) {
            sb.append(f + "f");
        } else if (value.getClass().isArray()) {
            sb.append('[');
            for (int i = 0, n = length(value); i < n; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                appendFmt(sb, Array.get(value, i));
            }
            sb.append(']');
        } else if (value instanceof Map<?, ?> map) {
            sb.append('{');
            Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<?, ?> e = it.next();
                appendFmt(sb, e.getKey());
                sb.append('=');
                appendFmt(sb, e.getValue());
                if (it.hasNext()) {
                    sb.append(", ");
                }
            }
            sb.append('}');
        } else if (value instanceof Iterable<?> iterable) {
            sb.append('[');
            Iterator<?> it = iterable.iterator();
            while (it.hasNext()) {
                appendFmt(sb, it.next());
                if (it.hasNext()) {
                    sb.append(", ");
                }
            }
            sb.append(']');
        } else {
            sb.append(value);
        }
    }

    // ---------------------------------------------------------------- 造测试数据的小工具

    /** 生成连续整数数组 [start, start + 1, ..., end]（含两端），例如 range(1, 5) 得到 [1, 2, 3, 4, 5]。 */
    public static int[] range(int start, int end) {
        int[] out = new int[Math.max(0, end - start + 1)];
        for (int i = 0; i < out.length; i++) {
            out[i] = start + i;
        }
        return out;
    }

    /** 把任意整数序列转成数组，少写一对花括号：toArray(2, 4, 6) 等价于 new int[]{2, 4, 6}。 */
    public static int[] toArray(int... values) {
        return values;
    }

    /** 复制一份二维数组（深拷贝每一行），防止用例之间互相污染。 */
    public static int[][] copy(int[][] grid) {
        int[][] out = new int[grid.length][];
        for (int i = 0; i < grid.length; i++) {
            out[i] = Arrays.copyOf(grid[i], grid[i].length);
        }
        return out;
    }
}
