import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * 输出追踪器（写课与校验用，不属于课程内容）：代替 System.out，记录每一行输出是由哪个源码行打印的。
 *
 * <p>用法：先编译课程目录与本文件到同一输出目录，再运行
 * <pre>  java -cp &lt;输出目录&gt; FillRunner &lt;主类名&gt; </pre>
 * 课程每输出一行，本程序就往真正的 stdout 打印一行 “&lt;源码行号&gt;\t&lt;输出内容&gt;”（空行跳过）。
 * scripts/output_trace.py 负责编译、调用并把结果配对到源码里的 “// -> 输出:” 标注。
 */
public class FillRunner {
    public static void main(String[] args) throws Exception {
        String mainClass = args[0];
        PrintStream realOut = System.out;
        StringBuilder text = new StringBuilder();
        int[] lineAt = {-1};
        boolean[] started = {false};

        OutputStream sink = new OutputStream() {
            @Override
            public void write(int b) {
                write(new byte[]{(byte) b}, 0, 1);
            }

            @Override
            public void write(byte[] b, int off, int len) {
                String chunk = new String(b, off, len, StandardCharsets.UTF_8);
                for (int i = 0; i < chunk.length(); i++) {
                    char c = chunk.charAt(i);
                    if (c == '\r') {
                        continue;
                    }
                    if (c == '\n') {
                        if (text.length() > 0) {
                            realOut.print(lineAt[0]);
                            realOut.print('\t');
                            realOut.println(text);
                            text.setLength(0);
                        }
                        started[0] = false;
                    } else {
                        if (!started[0]) {
                            // 一行的第一个字符到来时抓一次调用栈：此时栈里就有课程里的那条打印语句
                            lineAt[0] = callerLine(mainClass);
                            started[0] = true;
                        }
                        text.append(c);
                    }
                }
            }
        };
        System.setOut(new PrintStream(sink, true, "UTF-8"));
        Class.forName(mainClass).getMethod("main", String[].class).invoke(null, (Object) new String[0]);
        System.out.flush();
        System.setOut(realOut);
    }

    /** 调用栈里第一个属于课程主类（含其内部类 / lambda）的帧所在的源码行号；找不到返回 -1。 */
    static int callerLine(String mainClass) {
        for (StackTraceElement e : Thread.currentThread().getStackTrace()) {
            String cls = e.getClassName();
            if (e.getLineNumber() > 0 && (cls.equals(mainClass) || cls.startsWith(mainClass + "$"))) {
                return e.getLineNumber();
            }
        }
        return -1;
    }
}
