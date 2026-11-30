// ============================================================================
// 数据结构与算法（Java）互动学习工作台 —— 后端服务 + 命令行工具
// ============================================================================
// 本文件只用 JDK 自带能力（com.sun.net.httpserver + ProcessBuilder），零第三方依赖。
// 它同时也是整个工作区的统一入口（./jw 背后调用的就是它）：
//
//   ./jw serve [--port 9000]      启动工作台（等价 ./studio.sh），默认 http://127.0.0.1:8090
//   ./jw 01  /  ./jw run 01       运行某一课
//   ./jw bench 01                 运行某一课的基准计时
//   ./jw test 04 / ./jw test all  判题某一课练习 / 只编译全部练习模板
//   ./jw selftest 08              运行课程自带的测试
//   ./jw build                    全量编译检查
//   ./jw list                     列出课程
//   ./jw check                    完整性自检
//   ./jw export ./dist            导出 GitHub Pages 静态站
//
// 为什么每课都能“零构建”直接运行：JDK 11+ 的 java 启动器可以直接运行 .java 源文件
//（JEP 330，编译在内存里完成），所以课程不需要 Maven / Gradle。
// ============================================================================

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class Studio {
    private static final String DEFAULT_ADDR = "127.0.0.1:8090";
    private static final int WEB_TIMEOUT_SECONDS = 12;
    private static final int CLI_TIMEOUT_SECONDS = 60;
    private static final int COMPILE_TIMEOUT_SECONDS = 30;
    private static final int MAX_OUTPUT_CHARS = 200_000;
    private static final String STATIC_FLAG = "window.__DSA_STUDIO_STATIC__ = true;\n";

    /** 子进程统一使用的 JVM 参数：固定 UTF-8 输出，并开启断言（-ea）。 */
    private static final List<String> JAVA_UTF8 = List.of("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8");

    /** 一次外部命令的执行结果（字段名与前端约定一致：success / command / output / durationMs）。 */
    record RunResult(boolean success, String command, String output, long durationMs) {
        Map<String, Object> toMap() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("success", success);
            m.put("command", command);
            m.put("output", output);
            m.put("durationMs", durationMs);
            return m;
        }
    }

    /** 运行课程 / 判题所需的上下文：工作区根目录 + 已编译好的判题框架（lib/dsa/Test.java）所在目录。 */
    record Ctx(Path root, Path harnessClasses) {
    }

    public static void main(String[] args) throws Exception {
        String cmd = "serve";
        String addr = DEFAULT_ADDR;
        String exportDir = null;
        List<String> rest = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            int eq = arg.indexOf('=');
            String name = eq < 0 ? arg : arg.substring(0, eq);
            String inline = eq < 0 ? null : arg.substring(eq + 1);
            switch (name) {
                case "-addr", "--addr" -> addr = inline != null ? inline : args[++i];
                case "-port", "--port" -> addr = "127.0.0.1:" + (inline != null ? inline : args[++i]);
                case "-export", "--export" -> {
                    exportDir = inline != null ? inline : args[++i];
                    cmd = "export";
                }
                case "-check", "--check" -> cmd = "check";
                case "-h", "-help", "--help" -> cmd = "help";
                case "serve", "run", "bench", "test", "selftest", "build", "list", "check", "export", "jdk", "help" -> cmd = arg;
                default -> rest.add(arg);
            }
        }
        // ./jw 01 是 ./jw run 01 的简写
        if (cmd.equals("serve") && !rest.isEmpty() && rest.get(0).matches("\\d{1,2}")) {
            cmd = "run";
        }

        Path root = detectWorkspaceRoot();
        switch (cmd) {
            case "help" -> printUsage();
            case "list" -> listLessons();
            case "jdk" -> System.out.println(System.getProperty("java.home")); // 供校验脚本取用同一个 JDK
            case "check" -> System.exit(check(root));
            case "export" -> {
                if (exportDir == null) {
                    System.err.println("用法: ./jw export <目录>    例如: ./jw export ./dist");
                    System.exit(2);
                }
                exportStaticSite(root, Path.of(exportDir));
            }
            case "build" -> System.exit(buildAll(root, true));
            case "run", "bench" -> System.exit(runInTerminal(root, rest, cmd));
            case "selftest" -> System.exit(selfTestInTerminal(root, rest));
            case "test" -> System.exit(testInTerminal(root, rest));
            default -> serve(root, addr);
        }
    }

    private static void printUsage() {
        System.out.println("""
                jw —— 数据结构与算法（Java）工作区的统一入口

                  ./jw serve [--port 9000]       启动互动学习工作台（默认 http://127.0.0.1:8090）
                  ./jw 01  |  ./jw run 01        运行第 01 课
                  ./jw bench 01                  运行第 01 课的基准计时
                  ./jw test 04                   编译并判题第 04 课练习
                  ./jw selftest 08               运行课程自带的测试（只有部分课有）
                  ./jw test all                  只检查全部练习模板能否编译
                  ./jw build                     全量编译检查（课程 + 练习 + 工作台）
                  ./jw list                      列出全部课程
                  ./jw check                     完整性自检
                  ./jw export ./dist             导出 GitHub Pages 静态站
                """);
    }

    // ======================================================================
    // 命令行子命令
    // ======================================================================

    private static void listLessons() {
        for (LessonMeta m : Catalog.LESSONS) {
            StringBuilder tags = new StringBuilder();
            if (m.hasBench()) {
                tags.append("  [基准计时]");
            }
            if (m.hasTest()) {
                tags.append("  [课程测试]");
            }
            System.out.printf("%s  %s%s%n", m.id(), m.title(), tags);
            System.out.printf("      课程 %s/%s    练习 %s/%s%n",
                    m.lessonDir(), m.mainFile(), m.exerciseDir(), m.exerciseFile());
        }
    }

    private static String lessonIdOf(String arg) {
        String s = arg == null ? "" : arg.trim();
        if (s.matches("\\d{1,2}")) {
            return String.format("%02d", Integer.parseInt(s));
        }
        // 也接受目录名：lessons/03_linked_list 或 03_linked_list 或 3_linked_list
        String name = s.substring(s.lastIndexOf('/') + 1);
        if (name.matches("\\d{1,2}.*")) {
            return String.format("%02d", Integer.parseInt(name.split("[^0-9]", 2)[0]));
        }
        return s;
    }

    private static LessonMeta requireLesson(String arg) {
        LessonMeta meta = Catalog.find(lessonIdOf(arg)).orElse(null);
        if (meta == null) {
            System.err.println("未知的课号: " + arg + "（可用 ./jw list 查看全部课程）");
            System.exit(2);
        }
        return meta;
    }

    /** 终端里运行某一课：输出直接透传，返回子进程退出码。 */
    private static int runInTerminal(Path root, List<String> rest, String mode) throws IOException {
        if (rest.isEmpty()) {
            System.err.println("用法: ./jw " + mode + " <课号>    例如: ./jw " + mode + " 01");
            return 2;
        }
        LessonMeta meta = requireLesson(rest.get(0));
        RunResult res = runLesson(new Ctx(root, harnessClasses(root)), meta, mode, true, CLI_TIMEOUT_SECONDS);
        if (!res.success() && res.output() != null && !res.output().isEmpty()) {
            System.out.println(res.output());
        }
        return res.success() ? 0 : 1;
    }

    /** 终端里运行课程自带的测试（只有 hasTest 的课才有）。 */
    private static int selfTestInTerminal(Path root, List<String> rest) throws IOException {
        if (rest.isEmpty()) {
            System.err.println("用法: ./jw selftest <课号>    例如: ./jw selftest 08");
            return 2;
        }
        LessonMeta meta = requireLesson(rest.get(0));
        RunResult res = runLessonTest(new Ctx(root, harnessClasses(root)), meta, true);
        if (!res.success() && res.output() != null && !res.output().isEmpty()) {
            System.out.println(res.output());
        }
        return res.success() ? 0 : 1;
    }

    /** 终端里判题：./jw test 04 运行一个练习；./jw test all 只编译全部练习模板。 */
    private static int testInTerminal(Path root, List<String> rest) throws IOException {
        if (rest.isEmpty()) {
            System.err.println("用法: ./jw test <课号|all>    例如: ./jw test 04");
            return 2;
        }
        if (rest.get(0).equalsIgnoreCase("all")) {
            return buildAll(root, false);
        }
        LessonMeta meta = requireLesson(rest.get(0));
        RunResult res = runExerciseTest(new Ctx(root, harnessClasses(root)), meta, true, CLI_TIMEOUT_SECONDS);
        if (!res.success() && res.output() != null && !res.output().isEmpty()) {
            System.out.println(res.output());
        }
        return res.success() ? 0 : 1;
    }

    /** 全量编译：每课、每套练习各自独立编译（与单独运行时的编译范围一致）。返回失败的目录数。 */
    private static int buildAll(Path root, boolean includeLessons) throws IOException {
        Ctx ctx = new Ctx(root, harnessClasses(root));
        int failed = 0;
        int checked = 0;
        List<Path> scratch = new ArrayList<>();
        try {
            for (LessonMeta meta : Catalog.LESSONS) {
                List<Path> targets = new ArrayList<>();
                if (includeLessons) {
                    targets.add(root.resolve(meta.lessonDir()));
                }
                targets.add(root.resolve(meta.exerciseDir()));
                for (Path dir : targets) {
                    checked++;
                    Path out = Files.createTempDirectory("dsa-studio-build-");
                    scratch.add(out);
                    RunResult res = compile(ctx, listJava(dir), out, root.relativize(dir).toString(), false, true);
                    if (!res.success()) {
                        failed++;
                        System.out.println("[编译失败] " + root.relativize(dir));
                        System.out.println(res.output());
                    } else if (!res.output().isBlank()) {
                        // -Xlint:all 的警告不影响运行，但打印出来方便清理
                        System.out.println("[有警告] " + root.relativize(dir));
                        System.out.println(res.output());
                    } else {
                        System.out.println("[OK] " + root.relativize(dir));
                    }
                }
            }
        } finally {
            scratch.forEach(Studio::deleteQuietly);
        }
        System.out.println(failed == 0
                ? "全部编译通过（共 " + checked + " 个目录）"
                : "有 " + failed + " / " + checked + " 个目录编译失败");
        return failed == 0 ? 0 : 1;
    }

    // ======================================================================
    // HTTP 服务
    // ======================================================================

    private static void serve(Path root, String addr) throws IOException {
        int colon = addr.lastIndexOf(':');
        String host = colon < 0 ? "127.0.0.1" : addr.substring(0, colon);
        int port = Integer.parseInt(colon < 0 ? addr : addr.substring(colon + 1));
        Ctx ctx = new Ctx(root, harnessClasses(root));

        HttpServer server = HttpServer.create(new InetSocketAddress(host, port), 0);
        server.createContext("/", ex -> serveStatic(ex, root));
        server.createContext("/api/lessons", route(ex -> {
            requireMethod(ex, "GET");
            sendJson(ex, 200, lessonsPayload(root, true));
        }));
        server.createContext("/api/run", route(ex -> {
            requireMethod(ex, "POST");
            Map<String, Object> req = asObject(readBody(ex));
            String mode = str(req.get("mode"));
            RunResult res;
            if ("sandbox".equals(mode)) {
                res = runSandbox(ctx, str(req.get("code")), str(req.get("lessonId")));
            } else {
                LessonMeta meta = Catalog.find(str(req.get("lessonId"))).orElse(null);
                if (meta == null) {
                    sendJson(ex, 400, Map.of("error", "未知课程 ID"));
                    return;
                }
                res = switch (mode) {
                    case "run", "bench" -> runLesson(ctx, meta, mode, false, WEB_TIMEOUT_SECONDS);
                    case "test" -> runLessonTest(ctx, meta, false);
                    case "exercise_test" -> runExerciseTest(ctx, meta, false, WEB_TIMEOUT_SECONDS);
                    default -> new RunResult(false, mode, "不支持的运行模式: " + mode, 0);
                };
            }
            sendJson(ex, 200, res.toMap());
        }));
        server.createContext("/api/exercise/save", route(ex -> {
            requireMethod(ex, "POST");
            Map<String, Object> req = asObject(readBody(ex));
            LessonMeta meta = Catalog.find(str(req.get("lessonId"))).orElse(null);
            if (meta == null) {
                sendJson(ex, 400, Map.of("error", "未知课程 ID"));
                return;
            }
            Path target = root.resolve(meta.exerciseDir()).resolve(meta.exerciseFile());
            Files.writeString(target, str(req.get("code")), StandardCharsets.UTF_8);
            sendJson(ex, 200, runExerciseTest(ctx, meta, false, WEB_TIMEOUT_SECONDS).toMap());
        }));
        server.createContext("/api/exercise/reset", route(ex -> {
            requireMethod(ex, "POST");
            Map<String, Object> req = asObject(readBody(ex));
            LessonMeta meta = Catalog.find(str(req.get("lessonId"))).orElse(null);
            if (meta == null) {
                sendJson(ex, 400, Map.of("error", "未知课程 ID"));
                return;
            }
            String stub = readText(root.resolve(meta.stubFile()));
            Files.writeString(root.resolve(meta.exerciseDir()).resolve(meta.exerciseFile()), stub, StandardCharsets.UTF_8);
            sendJson(ex, 200, Map.of("code", stub));
        }));

        // 默认执行器是单线程的：一次“运行本课”会把静态资源请求全部堵住，所以用线程池
        ExecutorService pool = Executors.newCachedThreadPool(r -> new Thread(r, "studio-worker"));
        server.setExecutor(pool);
        server.start();
        System.out.println("数据结构与算法（Java）互动学习工作台已启动: http://" + addr);
        System.out.println("工作区根目录: " + root.toAbsolutePath());
    }

    /** 一个接口的处理逻辑 */
    @FunctionalInterface
    interface Route {
        void handle(HttpExchange ex) throws Exception;
    }

    /** 给接口包一层：请求体不合法返回 400，其他异常返回 500，都带上 error 字段，方便在浏览器里看清原因。 */
    private static HttpHandler route(Route body) {
        return ex -> {
            try {
                body.handle(ex);
            } catch (IllegalArgumentException e) {
                sendSafely(ex, 400, Map.of("error", "请求格式错误: " + e.getMessage()));
            } catch (Exception e) {
                sendSafely(ex, 500, Map.of("error", "工作台内部错误: " + e));
            }
        };
    }

    private static void sendSafely(HttpExchange ex, int status, Object data) {
        try {
            sendJson(ex, status, data);
        } catch (IOException ignored) {
            // 响应头已经发出去了，没办法再改状态码
        }
    }

    private static void requireMethod(HttpExchange ex, String method) throws IOException {
        if (!method.equals(ex.getRequestMethod())) {
            sendJson(ex, 405, Map.of("error", "只支持 " + method));
        }
    }

    /** 提供前端静态资源（studio/web/）与插图（assets/），并拦截路径穿越。 */
    private static void serveStatic(HttpExchange ex, Path root) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            if (path.equals("/api") || path.startsWith("/api/")) {
                sendJson(ex, 404, Map.of("error", "未知接口: " + path));
                return;
            }
            if (path.equals("/labs/_all.js")) {
                // 全部实验室按文件名顺序拼成一个脚本：新增实验室只需往 labs/ 里放文件，不用改 index.html
                byte[] bundle = labsBundle(root.resolve("studio/web/labs")).getBytes(StandardCharsets.UTF_8);
                ex.getResponseHeaders().set("Content-Type", "text/javascript; charset=utf-8");
                ex.getResponseHeaders().set("Cache-Control", "no-store");
                ex.sendResponseHeaders(200, bundle.length);
                try (OutputStream os = ex.getResponseBody()) {
                    os.write(bundle);
                }
                return;
            }
            boolean asset = path.startsWith("/assets/");
            Path base = root.resolve(asset ? "assets" : "studio/web").toAbsolutePath().normalize();
            String rel = path.equals("/") ? "index.html" : URLDecoder.decode(path.substring(1), StandardCharsets.UTF_8);
            if (asset) {
                rel = rel.substring("assets/".length());
            }
            Path target = base.resolve(rel).normalize();
            if (!target.startsWith(base) || !Files.isRegularFile(target)) {
                sendText(ex, 404, "404 Not Found: " + path);
                return;
            }
            byte[] bytes = Files.readAllBytes(target);
            ex.getResponseHeaders().set("Content-Type", contentType(target.getFileName().toString()));
            ex.getResponseHeaders().set("Cache-Control", "no-store"); // 改前端文件后刷新即生效
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        } catch (Exception e) {
            sendText(ex, 500, "工作台内部错误: " + e);
        }
    }

    /** 把 labs/ 目录下的全部 .js 按文件名顺序拼接（文件名以课号开头，所以顺序就是课程顺序）。 */
    private static String labsBundle(Path labsDir) {
        StringBuilder sb = new StringBuilder("// 本文件由工作台自动生成：studio/web/labs/ 下全部实验室的合并，请勿手改。\n");
        if (!Files.isDirectory(labsDir)) {
            return sb.toString();
        }
        try (Stream<Path> files = Files.list(labsDir)) {
            for (Path file : files.filter(f -> f.getFileName().toString().endsWith(".js")).sorted().toList()) {
                sb.append("\n// ======== ").append(file.getFileName()).append(" ========\n");
                // 每个文件包进独立作用域：各实验室可以放心使用顶层 const state 之类的声明，互不冲突
                sb.append("(function () {\n").append(readText(file));
                if (sb.charAt(sb.length() - 1) != '\n') {
                    sb.append('\n');
                }
                sb.append("})();\n");
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return sb.toString();
    }

    private static String contentType(String name) {
        int dot = name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return switch (ext) {
            case "html" -> "text/html; charset=utf-8";
            case "js", "mjs" -> "text/javascript; charset=utf-8";
            case "css" -> "text/css; charset=utf-8";
            case "json" -> "application/json; charset=utf-8";
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            case "svg" -> "image/svg+xml";
            case "ico" -> "image/x-icon";
            default -> "application/octet-stream";
        };
    }

    private static String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asObject(String json) {
        Object parsed = Json.parse(json);
        if (!(parsed instanceof Map)) {
            throw new IllegalArgumentException("请求体必须是 JSON 对象");
        }
        return (Map<String, Object>) parsed;
    }

    private static String str(Object value) {
        return value == null ? "" : value.toString();
    }

    private static void sendJson(HttpExchange ex, int status, Object data) throws IOException {
        sendText(ex, status, Json.write(data));
    }

    /** 统一的文本响应（接口的报错信息也是纯文本，统一按 JSON 类型返回不影响前端）。 */
    private static void sendText(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    /** GET /api/lessons 的数据包：课程清单 + 每课的讲义、源码、练习与判题测试全文。 */
    private static Map<String, Object> lessonsPayload(Path root, boolean includeWorkspace) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (LessonMeta meta : Catalog.LESSONS) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", meta.id());
            m.put("num", meta.num());
            m.put("stage", meta.stage());
            m.put("title", meta.title());
            m.put("lessonDir", meta.lessonDir());
            m.put("mainFile", meta.mainFile());
            m.put("extraFiles", meta.extraFiles());
            m.put("hasTest", meta.hasTest());
            m.put("hasBench", meta.hasBench());
            m.put("exerciseDir", meta.exerciseDir());
            m.put("exerciseFile", meta.exerciseFile());
            m.put("exerciseTestFile", meta.exerciseTestFile());
            m.put("readme", readText(root.resolve(meta.lessonDir()).resolve("README.md")));
            m.put("mainCode", readText(root.resolve(meta.lessonDir()).resolve(meta.mainFile())));
            Map<String, String> extraCodes = new LinkedHashMap<>();
            for (String extra : meta.extraFiles()) {
                extraCodes.put(extra, readText(root.resolve(meta.lessonDir()).resolve(extra)));
            }
            m.put("extraCodes", extraCodes);
            m.put("exerciseCode", readText(root.resolve(meta.exerciseDir()).resolve(meta.exerciseFile())));
            m.put("exerciseTest", readText(root.resolve(meta.exerciseDir()).resolve(meta.exerciseTestFile())));
            Map<String, String> commands = new LinkedHashMap<>();
            commands.put("run", "./jw run " + meta.id());
            commands.put("bench", meta.hasBench() ? "./jw bench " + meta.id() : "");
            commands.put("test", "./jw test " + meta.id());
            commands.put("selftest", meta.hasTest() ? "./jw selftest " + meta.id() : "");
            m.put("commands", commands);
            items.add(m);
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("intro", readText(root.resolve("README.md")));
        payload.put("lessons", items);
        if (includeWorkspace) {
            payload.put("workspace", root.toAbsolutePath().toString());
        }
        return payload;
    }

    // ======================================================================
    // 运行 / 编译
    // ======================================================================

    /** 定位已编译的判题框架：优先用 Studio.class 所在目录；源码启动模式下现场编译 lib/dsa/Test.java。 */
    private static Path harnessClasses(Path root) throws IOException {
        try {
            var location = Studio.class.getProtectionDomain().getCodeSource().getLocation();
            if ("file".equals(location.getProtocol())) {
                Path dir = Path.of(location.toURI());
                if (Files.isRegularFile(dir.resolve("dsa/Test.class"))) {
                    return dir;
                }
            }
        } catch (Exception ignored) {
            // 走下面的现场编译
        }
        Path out = Files.createTempDirectory("dsa-studio-harness-");
        out.toFile().deleteOnExit();
        List<String> command = new ArrayList<>();
        command.add(jdkTool("javac").toString());
        command.add("-encoding");
        command.add("UTF-8");
        command.add("-d");
        command.add(out.toString());
        command.add(root.resolve("lib/dsa/Test.java").toString());
        Process p = new ProcessBuilder(command).redirectErrorStream(true).inheritIO().start();
        try {
            if (!p.waitFor(COMPILE_TIMEOUT_SECONDS, TimeUnit.SECONDS) || p.exitValue() != 0) {
                throw new IOException("编译判题框架 lib/dsa/Test.java 失败");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("编译判题框架被中断", e);
        }
        return out;
    }

    /** 运行某一课的入口文件：java -ea lessons/NN_xxx/XxxDemo.java [bench] */
    private static RunResult runLesson(Ctx ctx, LessonMeta meta, String mode, boolean inherit, int timeoutSec) {
        Path source = ctx.root().resolve(meta.lessonDir()).resolve(meta.mainFile());
        List<String> command = new ArrayList<>();
        command.add(jdkTool("java").toString());
        command.addAll(JAVA_UTF8);
        command.add("-ea");
        command.add(source.toString());
        String display = "java -ea " + meta.lessonDir() + "/" + meta.mainFile();
        if (mode.equals("bench")) {
            command.add("bench");
            display += " bench";
        }
        return exec(command, ctx.root(), inherit, timeoutSec, display);
    }

    /** 运行课程自带的测试（catalog 里 hasTest=true 的课）：先编译整课目录，再跑 XxxTest。 */
    private static RunResult runLessonTest(Ctx ctx, LessonMeta meta, boolean inherit) {
        Path dir = ctx.root().resolve(meta.lessonDir());
        String testFile = meta.extraFiles().stream().filter(f -> f.endsWith("Test.java")).findFirst().orElse("");
        if (testFile.isEmpty()) {
            return new RunResult(false, "test", "这一课没有课程测试文件（Catalog 的 extraFiles 需要包含一个 *Test.java）", 0);
        }
        try {
            Path out = Files.createTempDirectory("dsa-studio-lesson-test-");
            try {
                RunResult compiled = compile(ctx, listJava(dir), out, meta.lessonDir(), inherit, false);
                if (!compiled.success()) {
                    return compiled;
                }
                String testClass = testFile.replace(".java", "");
                RunResult ran = exec(javaCommand("-cp", out + File.pathSeparator + ctx.harnessClasses(), testClass),
                        ctx.root(), inherit, inherit ? CLI_TIMEOUT_SECONDS : WEB_TIMEOUT_SECONDS,
                        "javac -encoding UTF-8 " + meta.lessonDir() + "/*.java && java -ea " + testClass);
                return new RunResult(ran.success(), ran.command(), ran.output(), compiled.durationMs() + ran.durationMs());
            } finally {
                deleteQuietly(out);
            }
        } catch (IOException e) {
            return new RunResult(false, "test", "创建临时目录失败: " + e, 0);
        }
    }

    /** 判题：编译 exercises/NN_xxx/*.java（带上判题框架），然后运行 XxxExerciseTest。 */
    private static RunResult runExerciseTest(Ctx ctx, LessonMeta meta, boolean inherit, int timeoutSec) {
        Path dir = ctx.root().resolve(meta.exerciseDir());
        try {
            Path out = Files.createTempDirectory("dsa-studio-exercise-");
            try {
                RunResult compiled = compile(ctx, listJava(dir), out, meta.exerciseDir(), inherit, false);
                if (!compiled.success()) {
                    return compiled;
                }
                String testClass = meta.exerciseTestFile().replace(".java", "");
                // 报告给前端的耗时 = 编译 + 运行
                RunResult ran = exec(javaCommand("-Ddsa.label=" + meta.exerciseDir(),
                                "-cp", out + File.pathSeparator + ctx.harnessClasses(), testClass),
                        ctx.root(), inherit, timeoutSec,
                        "javac -encoding UTF-8 " + meta.exerciseDir() + "/*.java && java -ea " + testClass);
                return new RunResult(ran.success(), ran.command(), ran.output(), compiled.durationMs() + ran.durationMs());
            } finally {
                deleteQuietly(out);
            }
        } catch (IOException e) {
            return new RunResult(false, "test", "创建临时目录失败: " + e, 0);
        }
    }

    /** 沙盒：把改写后的代码写进临时目录再运行。文件名沿用本课入口文件名，保证 public 类名与文件名一致。 */
    private static RunResult runSandbox(Ctx ctx, String code, String lessonId) {
        String fileName = Catalog.find(lessonId).map(LessonMeta::mainFile).orElse("Main.java");
        try {
            Path out = Files.createTempDirectory("dsa-studio-sandbox-");
            try {
                // 不带 TRUNCATE_EXISTING 之类的选项 = 新建或覆盖，正是沙盒需要的
                Files.writeString(out.resolve(fileName), code == null ? "" : code, StandardCharsets.UTF_8);
                Path classes = ctx.harnessClasses();
                return exec(javaCommand("-cp", classes.toString(), out.resolve(fileName).toString()),
                        out, false, WEB_TIMEOUT_SECONDS, "java -ea " + fileName + " (sandbox)");
            } finally {
                deleteQuietly(out);
            }
        } catch (IOException e) {
            return new RunResult(false, "sandbox", "创建沙盒目录失败: " + e, 0);
        }
    }

    /** 组装一条 java 命令：JDK 路径 + UTF-8 输出 + 断言开启 + 额外参数，last 是入口（.java 文件或类名）。 */
    private static List<String> javaCommand(String... argsAndEntry) {
        List<String> command = new ArrayList<>();
        command.add(jdkTool("java").toString());
        command.addAll(JAVA_UTF8);
        command.add("-ea");
        command.addAll(List.of(argsAndEntry));
        return command;
    }

    /** 编译一组源文件到 out（classpath 带上判题框架）。lint=true 时开启 -Xlint:all 便于发现隐患。 */
    private static RunResult compile(Ctx ctx, List<Path> sources, Path out, String label, boolean inherit, boolean lint) {
        if (sources.isEmpty()) {
            return new RunResult(false, "javac", "目录里没有 .java 文件: " + label, 0);
        }
        List<String> command = new ArrayList<>();
        command.add(jdkTool("javac").toString());
        for (String flag : JAVA_UTF8) {
            command.add("-J" + flag);
        }
        command.add("-encoding");
        command.add("UTF-8");
        if (lint) {
            command.add("-Xlint:all");
        }
        command.add("-cp");
        command.add(ctx.harnessClasses().toString());
        command.add("-d");
        command.add(out.toString());
        for (Path source : sources) {
            command.add(source.toString());
        }
        return exec(command, ctx.root(), inherit, COMPILE_TIMEOUT_SECONDS,
                "javac -encoding UTF-8 " + label + "/*.java");
    }

    /**
     * 运行一条外部命令：stdout 与 stderr 合并（顺序不乱），超过 timeoutSec 自动终止。
     * inherit=true 时输出直接透传到当前终端（命令行模式）；否则全部捕获并返回（网页模式）。
     */
    private static RunResult exec(List<String> command, Path workDir, boolean inherit, int timeoutSec, String display) {
        long start = System.nanoTime();
        Path log = null;
        try {
            ProcessBuilder pb = new ProcessBuilder(command).directory(workDir.toFile()).redirectErrorStream(true);
            if (inherit) {
                pb.inheritIO();
            } else {
                log = Files.createTempFile("dsa-studio-out-", ".log");
                pb.redirectOutput(ProcessBuilder.Redirect.to(log.toFile()));
            }
            Process process = pb.start();
            String out;
            boolean success;
            if (!process.waitFor(timeoutSec, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                process.waitFor(5, TimeUnit.SECONDS);
                out = inherit ? "" : Files.readString(log, StandardCharsets.UTF_8);
                out += (out.isEmpty() ? "" : "\n") + "[系统提示] 执行超时（超过 " + timeoutSec + " 秒已自动终止）";
                success = false;
            } else {
                success = process.exitValue() == 0;
                out = inherit ? "" : Files.readString(log, StandardCharsets.UTF_8);
                if (!inherit && !success && out.isEmpty()) {
                    out = "进程以退出码 " + process.exitValue() + " 结束（没有任何输出）";
                }
            }
            if (out.length() > MAX_OUTPUT_CHARS) {
                out = out.substring(0, MAX_OUTPUT_CHARS) + "\n…（输出过长，已截断）";
            }
            return new RunResult(success, display, out, (System.nanoTime() - start) / 1_000_000);
        } catch (IOException e) {
            return new RunResult(false, display, "启动命令失败: " + e, (System.nanoTime() - start) / 1_000_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new RunResult(false, display, "执行被中断", (System.nanoTime() - start) / 1_000_000);
        } finally {
            if (log != null) {
                deleteQuietly(log);
            }
        }
    }

    // ======================================================================
    // 导出静态站（GitHub Pages）
    // ======================================================================

    private static void exportStaticSite(Path root, Path out) throws IOException {
        Path absOut = out.toAbsolutePath().normalize();
        Path absRoot = root.toAbsolutePath().normalize();
        if (absOut.equals(absRoot) || absOut.getParent() == null || absRoot.startsWith(absOut)) {
            throw new IllegalArgumentException("拒绝导出到受保护目录: " + out);
        }
        // 目标目录会被整体清空：不是以前导出的站点就拒绝，避免误删别的东西
        try (Stream<Path> entries = Files.list(absOut)) {
            boolean notPreviousExport = entries.findAny().isPresent()
                    && !Files.exists(absOut.resolve("index.html"))
                    && !Files.exists(absOut.resolve(".nojekyll"));
            if (notPreviousExport) {
                throw new IllegalArgumentException("目标目录非空且不是以前导出的站点（没有 index.html），为防误删已拒绝: " + out);
            }
        } catch (java.nio.file.NoSuchFileException ignored) {
            // 目录不存在，正常
        }
        deleteQuietly(absOut);
        Files.createDirectories(absOut);
        // 写入 .nojekyll，避免 GitHub Pages 的 Jekyll 处理器忽略或改写静态资源
        Files.writeString(absOut.resolve(".nojekyll"), "");
        copyDir(root.resolve("studio/web"), absOut);
        Files.writeString(absOut.resolve("config.js"), STATIC_FLAG, StandardCharsets.UTF_8);
        Files.writeString(absOut.resolve("labs/_all.js"), labsBundle(root.resolve("studio/web/labs")), StandardCharsets.UTF_8);
        Path apiDir = absOut.resolve("api");
        Files.createDirectories(apiDir);
        String json = Json.write(lessonsPayload(root, false));
        Files.writeString(apiDir.resolve("lessons.json"), json, StandardCharsets.UTF_8);
        if (Files.isDirectory(root.resolve("assets"))) {
            copyDir(root.resolve("assets"), absOut.resolve("assets"));
        }
        System.out.printf("静态站点导出完成: %s（共导出 %d 课，数据包 %.1f KB）%n",
                absOut, Catalog.LESSONS.size(), json.getBytes(StandardCharsets.UTF_8).length / 1024.0);
    }

    // ======================================================================
    // 完整性自检（./jw check）
    // ======================================================================

    private static final Pattern LAB_MAPPING = Pattern.compile("\"(\\d{2})\"\\s*:\\s*\"([a-z0-9_]+)\"");
    private static final Pattern LAB_REGISTER = Pattern.compile("register\\(\\s*\"([a-z0-9_]+)\"");
    private static final Pattern QUIZ_BLOCK = Pattern.compile("(?m)^\\s{2}\"(\\d{2})\"\\s*:\\s*\\[");
    private static final Pattern TOPIC_ID = Pattern.compile("(?m)^\\s{4}id\\s*:\\s*[\"`]([a-z0-9_]+)[\"`]");
    private static final Pattern IMAGE_REF = Pattern.compile("!\\[[^\\]]*\\]\\(([^)\\s]+)[^)]*\\)");
    private static final Pattern LAB_IMAGE_REF = Pattern.compile("src:\\s*\"([^\"]+)\"");

    private static int check(Path root) throws IOException {
        List<String> problems = new ArrayList<>();
        List<String> oks = new ArrayList<>();

        // 1. Catalog 与目录一一对应，文件齐全，重置模板与练习文件一致
        int before1 = problems.size();
        Set<String> lessonDirs = dirNames(root.resolve("lessons"));
        Set<String> exerciseDirs = dirNames(root.resolve("exercises"));
        Set<String> stubDirs = dirNames(root.resolve("studio/stubs"));
        int expected = 1;
        for (LessonMeta meta : Catalog.LESSONS) {
            String id = meta.id();
            if (meta.num() != expected || !id.equals(String.format("%02d", expected))) {
                problems.add("Catalog 课号不连续: 期望 " + String.format("%02d", expected) + "，实际 " + id);
            }
            expected++;
            Path lessonDir = root.resolve(meta.lessonDir());
            Path exerciseDir = root.resolve(meta.exerciseDir());
            require(problems, Files.isDirectory(lessonDir), id + " 课程目录不存在: " + meta.lessonDir());
            require(problems, Files.isRegularFile(lessonDir.resolve("README.md")), id + " 缺少 " + meta.lessonDir() + "/README.md");
            require(problems, Files.isRegularFile(lessonDir.resolve(meta.mainFile())), id + " 缺少入口文件 " + meta.lessonDir() + "/" + meta.mainFile());
            for (String extra : meta.extraFiles()) {
                require(problems, Files.isRegularFile(lessonDir.resolve(extra)), id + " 缺少附加源码 " + meta.lessonDir() + "/" + extra);
            }
            if (meta.hasTest()) {
                boolean hasTestFile = meta.extraFiles().stream().anyMatch(f -> f.endsWith("Test.java"))
                        && listJava(lessonDir).stream().anyMatch(p -> p.getFileName().toString().endsWith("Test.java"));
                require(problems, hasTestFile, id + " hasTest=true 但课程目录里没有 *Test.java");
            } else {
                boolean extraMismatch = Files.isRegularFile(lessonDir.resolve(meta.mainFile()))
                        && listJava(lessonDir).size() != 1 + meta.extraFiles().size();
                require(problems, !extraMismatch,
                        id + " 课程目录里有未登记到 Catalog.extraFiles 的源码文件: " + listJava(lessonDir));
            }
            if (meta.hasBench()) {
                String mainCode = readText(lessonDir.resolve(meta.mainFile()));
                require(problems, mainCode.contains("\"bench\""), id + " hasBench=true 但入口文件没有处理 bench 参数");
            }
            require(problems, Files.isDirectory(exerciseDir), id + " 练习目录不存在: " + meta.exerciseDir());
            Path exerciseFile = exerciseDir.resolve(meta.exerciseFile());
            Path testFile = exerciseDir.resolve(meta.exerciseTestFile());
            require(problems, Files.isRegularFile(exerciseFile), id + " 缺少练习文件 " + meta.exerciseDir() + "/" + meta.exerciseFile());
            require(problems, Files.isRegularFile(testFile), id + " 缺少判题测试 " + meta.exerciseDir() + "/" + meta.exerciseTestFile());
            // 两个文件都在时才要求“恰好两个”：目录缺失的情况上面已经单独报过，这里不再重复
            require(problems, Files.isRegularFile(exerciseFile) && Files.isRegularFile(testFile) && listJava(exerciseDir).size() == 2,
                    id + " 练习目录应恰好有练习 + 判题测试两个文件（多余的 .java 会被一起编译）: " + listJava(exerciseDir));
            Path stub = root.resolve(meta.stubFile());
            if (Files.isRegularFile(stub) && Files.isRegularFile(exerciseFile)) {
                require(problems, Files.readString(stub).equals(Files.readString(exerciseFile)),
                        id + " 重置模板与练习文件不一致，请运行 python3 scripts/sync_stubs.py");
            } else {
                require(problems, Files.isRegularFile(stub), id + " 缺少重置模板 " + meta.stubFile());
            }
            lessonDirs.remove(lastSegment(meta.lessonDir()));
            exerciseDirs.remove(lastSegment(meta.exerciseDir()));
            stubDirs.remove(id);
        }
        require(problems, lessonDirs.isEmpty(), "lessons/ 下有未登记到 Catalog 的目录: " + lessonDirs);
        require(problems, exerciseDirs.isEmpty(), "exercises/ 下有未登记到 Catalog 的目录: " + exerciseDirs);
        require(problems, stubDirs.isEmpty(), "studio/stubs/ 下有多余的目录: " + stubDirs);
        if (problems.size() == before1) {
            oks.add("Catalog 的 " + Catalog.LESSONS.size() + " 课与 lessons/、exercises/、studio/stubs/ 目录一一对应");
        }

        // 2. 小测与对照台覆盖每一课
        int before2 = problems.size();
        String curriculum = readText(root.resolve("studio/web/curriculum_data.js"));
        Set<String> quizLessons = new TreeSet<>();
        Set<String> topicIds = new TreeSet<>();
        Matcher qm = QUIZ_BLOCK.matcher(curriculum);
        while (qm.find()) {
            quizLessons.add(qm.group(1));
        }
        Matcher tm = TOPIC_ID.matcher(curriculum);
        while (tm.find()) {
            topicIds.add(tm.group(1));
        }
        for (LessonMeta meta : Catalog.LESSONS) {
            require(problems, quizLessons.contains(meta.id()), meta.id() + " 在 curriculum_data.js 里没有小测题目");
        }
        if (problems.size() == before2) {
            oks.add("小测覆盖全部 " + Catalog.LESSONS.size() + " 课");
        }

        // 3. app.js 里的 课程→实验室 / 课程→对照主题 映射都有对应的实现
        int before3 = problems.size();
        String appJs = readText(root.resolve("studio/web/app.js"));
        String labBlock = blockBetween(appJs, "const LESSON_TO_LAB = {", "};");
        String topicBlock = blockBetween(appJs, "const LESSON_TO_TOPIC = {", "};");
        Set<String> registeredLabs = new TreeSet<>();
        StringBuilder labSources = new StringBuilder();
        try (Stream<Path> files = Files.list(root.resolve("studio/web/labs"))) {
            files.filter(f -> f.toString().endsWith(".js")).sorted().forEach(f -> {
                labSources.append(readText(f)).append('\n');
            });
        }
        Matcher rm = LAB_REGISTER.matcher(labSources);
        while (rm.find()) {
            registeredLabs.add(rm.group(1));
        }
        Set<String> mappedLabs = new TreeSet<>();
        for (Matcher lm = LAB_MAPPING.matcher(labBlock); lm.find(); ) {
            String lessonId = lm.group(1);
            String lab = lm.group(2);
            mappedLabs.add(lab);
            require(problems, Catalog.find(lessonId).isPresent(), "app.js LESSON_TO_LAB 引用了未知课号 " + lessonId);
            require(problems, registeredLabs.contains(lab), "app.js 把第 " + lessonId + " 课映射到未注册的实验室 " + lab);
        }
        require(problems, mappedLabs.size() == registeredLabs.size(),
                "实验室注册数与映射数不一致（已注册 " + registeredLabs.size() + " 个，被课程引用 " + mappedLabs.size() + " 个）");
        int mappedTopics = 0;
        for (Matcher pm = LAB_MAPPING.matcher(topicBlock); pm.find(); ) {
            mappedTopics++;
            require(problems, Catalog.find(pm.group(1)).isPresent(), "app.js LESSON_TO_TOPIC 引用了未知课号 " + pm.group(1));
            require(problems, topicIds.contains(pm.group(2)),
                    "app.js 把第 " + pm.group(1) + " 课映射到 curriculum_data.js 里不存在的对照主题 " + pm.group(2));
        }
        require(problems, mappedTopics == Catalog.LESSONS.size(), "app.js LESSON_TO_TOPIC 应覆盖全部 " + Catalog.LESSONS.size() + " 课，实际 " + mappedTopics);
        if (problems.size() == before3) {
            oks.add("实验室 " + registeredLabs.size() + " 个、对照主题 " + topicIds.size() + " 个，与课程映射一致");
        }

        // 4. 插图引用：课程 README 与实验室里引用的图片必须存在
        int before4 = problems.size();
        int imageRefs = 0;
        try (Stream<Path> readmes = Files.walk(root.resolve("lessons"))) {
            for (Path readme : readmes.filter(p -> p.getFileName().toString().equals("README.md")).toList()) {
                imageRefs += checkImageRefs(problems, IMAGE_REF.matcher(readText(readme)), "第 " + lessonIdOf(readme.getParent().getFileName().toString()) + " 课", readme.getParent(), root);
            }
        }
        // 实验室里图片写成 assets/...（浏览器里由工作区根目录的 assets/ 提供，见 serveStatic 与 export），所以解析起点是 root
        imageRefs += checkImageRefs(problems, LAB_IMAGE_REF.matcher(labSources), "实验室", root, root);
        if (problems.size() == before4) {
            oks.add("插图引用 " + imageRefs + " 处，文件全部存在");
        }

        for (String ok : oks) {
            System.out.println("[check OK] " + ok);
        }
        for (String problem : problems) {
            System.out.println("[check FAIL] " + problem);
        }
        System.out.println(problems.isEmpty() ? "自检通过" : "自检发现 " + problems.size() + " 个问题");
        return problems.isEmpty() ? 0 : 1;
    }

    /**
     * 逐个校验图片引用。base 是相对路径（如 ../../assets/x.png，相对于讲义所在目录）的解析起点；
     * assets 是写成 assets/x.png 的引用的解析起点——这种写法按工作区根目录解析，与服务端、导出静态站时的 /assets/ 路由一致。
     */
    private static int checkImageRefs(List<String> problems, Matcher matcher, String where, Path base, Path assets) {
        int count = 0;
        while (matcher.find()) {
            String ref = matcher.group(1);
            if (!ref.contains("assets/")) {
                continue;
            }
            count++;
            Path target = ref.startsWith("assets/")
                    ? assets.resolve(ref).normalize()
                    : base.resolve(ref).normalize();
            require(problems, Files.isRegularFile(target), where + " 引用的插图不存在: " + ref);
        }
        return count;
    }

    private static String blockBetween(String text, String start, String end) {
        int from = text.indexOf(start);
        if (from < 0) {
            return "";
        }
        int to = text.indexOf(end, from);
        return to < 0 ? "" : text.substring(from, to);
    }

    private static void require(List<String> problems, boolean ok, String message) {
        if (!ok) {
            problems.add(message);
        }
    }

    // ======================================================================
    // 文件小工具
    // ======================================================================

    private static Path detectWorkspaceRoot() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            if (isWorkspaceRoot(dir)) {
                return dir;
            }
        }
        // 从任意目录用绝对路径调用 ./jw 时，按 Studio.class 的位置反推
        try {
            Path location = Path.of(Studio.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (Path dir = location; dir != null; dir = dir.getParent()) {
                if (isWorkspaceRoot(dir)) {
                    return dir;
                }
            }
        } catch (Exception ignored) {
            // 落到下面的报错
        }
        throw new IllegalStateException("未找到工作区根目录（应同时包含 studio/web/index.html 与 lib/dsa/Test.java）");
    }

    private static boolean isWorkspaceRoot(Path dir) {
        return Files.isRegularFile(dir.resolve("studio/web/index.html"))
                && Files.isRegularFile(dir.resolve("lib/dsa/Test.java"));
    }

    private static Path jdkTool(String name) {
        // 用运行本程序的同一个 JDK，避免 PATH 里是另一个版本
        return Path.of(System.getProperty("java.home"), "bin", name);
    }

    private static List<Path> listJava(Path dir) {
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(p -> p.getFileName().toString().endsWith(".java")).sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    private static Set<String> dirNames(Path dir) {
        Set<String> names = new TreeSet<>();
        if (!Files.isDirectory(dir)) {
            return names;
        }
        try (Stream<Path> entries = Files.list(dir)) {
            entries.filter(Files::isDirectory).map(p -> p.getFileName().toString()).forEach(names::add);
        } catch (IOException ignored) {
            // 目录读不了就当作空
        }
        return names;
    }

    private static String lastSegment(String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }

    private static String readText(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    private static void copyDir(Path from, Path to) throws IOException {
        try (Stream<Path> walk = Files.walk(from)) {
            for (Path source : walk.filter(p -> !p.getFileName().toString().equals(".DS_Store")).toList()) {
                Path target = to.resolve(from.relativize(source).toString());
                if (Files.isDirectory(source)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void deleteQuietly(Path path) {
        try (Stream<Path> walk = Files.walk(path)) {
            for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(p);
            }
        } catch (IOException ignored) {
            // 临时目录删不掉就算了
        }
    }
}
