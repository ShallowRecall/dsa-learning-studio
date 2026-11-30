import java.util.List;

/**
 * LessonMeta 描述一节课对应的代码目录、文档和配套练习路径。
 *
 * <p>与 Go 版的 lessonsCatalog 字段刻意保持同名：lessonDir / extraFiles / hasTest / exerciseDir。
 * 新增 mainFile（每课的入口源码文件，因为 Java 不像 Go 那样固定叫 main.go）、
 * hasBench（本课是否提供“基准计时”模式，即 main 接收参数 bench）。
 *
 * <p>练习的初始模板不在这里，而是放在 studio/stubs/NN/ 目录（工作台“重置模板”时写回 exercises/），
 * 用 python3 scripts/sync_stubs.py 从 exercises/ 同步，./jw check 会校验两边是否一致。
 *
 * @param id                两位课号，如 "01"
 * @param num               课号数字
 * @param stage             所属阶段（左侧目录的分组标题）
 * @param title             课程标题（左侧目录显示）
 * @param lessonDir         课程目录（相对工作区根目录）
 * @param mainFile          入口源码文件名（位于 lessonDir 下）
 * @param extraFiles        课程目录下其他的源码文件（如课程自带的 XxxTest.java）
 * @param hasTest           课程自身是否带有测试（源码页出现“运行课程测试”按钮）
 * @param hasBench          是否支持基准计时（源码页出现“基准计时”按钮）
 * @param exerciseDir       练习目录
 * @param exerciseFile      练习文件名（学习者填写 TODO 的文件）
 * @param exerciseTestFile  判题测试文件名
 */
public record LessonMeta(
        String id,
        int num,
        String stage,
        String title,
        String lessonDir,
        String mainFile,
        List<String> extraFiles,
        boolean hasTest,
        boolean hasBench,
        String exerciseDir,
        String exerciseFile,
        String exerciseTestFile) {

    /** 练习初始模板的位置：studio/stubs/NN/<exerciseFile> */
    String stubFile() {
        return "studio/stubs/" + id + "/" + exerciseFile;
    }
}
