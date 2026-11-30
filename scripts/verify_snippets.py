#!/usr/bin/env python3
"""把多语言对照台里的代码片段逐个真实编译一遍（Java / Kotlin / Python / JS / C++ / Go 六种语言）。

用法：
    python3 scripts/verify_snippets.py              # 检查全部片段
    python3 scripts/verify_snippets.py 01 08        # 只检查指定课号（优先读 studio/web/curriculum/NN.js 片段）
    python3 scripts/verify_snippets.py --lang go    # 只检查某一种语言

片段约定：只写“定义”——一个函数或一个类，不写 import / package / main（Python 的 import 除外）。
检查方式是把它包进各语言的最小可编译单元后编译（只编译、不运行）：
    Java    包进 class SnipNN { … }，自动带上 java.util.* / java.util.function.* / java.math.* / java.io.*
    Kotlin  片段 + fun main() {}，用 Gradle 缓存里的 Kotlin 编译器（找不到就跳过并提示）
    Python  exec() 定义一遍
    JS      在 Node 的 vm 里求值一遍
    C++     常用标准头 + using namespace std + 片段 + int main() {}，clang++ -fsyntax-only
    Go      package main + 片段 + func main() {}；报 undefined 时自动补上对应的 import 再试

依赖：本机 JDK（./jw）、node、python3、clang++、go。缺少的工具会显示为“跳过”，不算失败。
"""
from __future__ import annotations

import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LANGS = ["java", "kotlin", "python", "js", "cpp", "go"]
GRADLE_CACHE = Path.home() / ".gradle/caches/modules-2/files-2.1"

# 片段用到的标准设施都要在这里显式列出，不能指望其他头的传递包含：
# macOS 的 libc++ 里 <algorithm>、<string> 等许多头都会间接带上 <chrono>，所以本地能编译通过；
# Linux 的 libstdc++ 不会（GitHub Actions 上报 no member named 'chrono' in namespace 'std'）
CPP_HEADERS = [
    "algorithm", "array", "bitset", "chrono", "climits", "cmath", "cstring", "deque", "functional", "iostream", "list",
    "map", "numeric", "queue", "set", "stack", "string", "tuple", "unordered_map", "unordered_set", "utility", "vector",
]
GO_IMPORTS = {
    "sort": "sort", "slices": "slices", "fmt": "fmt", "strings": "strings", "strconv": "strconv", "math": "math",
    "time": "time", "unicode": "unicode", "utf8": "unicode/utf8", "heap": "container/heap", "list": "container/list",
    "errors": "errors", "bytes": "bytes", "bufio": "bufio", "os": "os", "rand": "math/rand", "cmp": "cmp",
    "maps": "maps", "iter": "iter", "utf16": "unicode/utf16", "reflect": "reflect",
}


def jdk_tool(name: str) -> str:
    home = subprocess.run(["./jw", "jdk"], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()
    if not home:
        raise SystemExit("找不到 JDK（./jw jdk 没有输出）")
    return str(Path(home) / "bin" / name)


def load_topics(nums: list[str]) -> dict[str, dict]:
    proc = subprocess.run(["node", str(ROOT / "scripts/snippets_json.mjs"), *nums], capture_output=True, text=True, encoding="utf-8")
    if proc.returncode != 0:
        raise SystemExit(proc.stderr)
    return json.loads(proc.stdout)


def indent(text: str, prefix: str = "    ") -> str:
    return "\n".join(prefix + line if line else line for line in text.rstrip("\n").split("\n"))


def run(cmd: list[str], cwd: Path, env: dict | None = None, timeout: int = 180) -> tuple[int, str]:
    try:
        proc = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=timeout, env=env)
    except FileNotFoundError:
        return 127, f"找不到命令: {cmd[0]}"
    return proc.returncode, (proc.stdout + proc.stderr).strip()


def errors_by_file(text: str) -> dict[str, str]:
    """把编译器输出按“文件名”归堆：以 路径:行号 开头的行开启一个新条目，后续的缩进行跟随它。

    键统一成文件名（不带目录）：编译器打印的是传入的完整路径（javac 是绝对路径，Kotlin 甚至是 file:// URL），
    而调用方只拿文件名来查——曾经因为这两边不一致，有错误的文件也被判成 OK。
    """
    out: dict[str, list[str]] = {}
    current = None
    for line in text.split("\n"):
        m = re.match(r"^(\S+\.(?:java|kt|cpp|go)):\d+", line)
        if m:
            current = Path(m.group(1)).name
            out.setdefault(current, []).append(line)
        elif current and (line.startswith(" ") or line.startswith("\t") or line.startswith("^")):
            out[current].append(line)
        elif not line.strip() or "warning" in line.lower() or line.startswith("WARNING"):
            continue
        else:
            current = None
    return {name: "\n".join(lines) for name, lines in out.items()}


def gradle_jar(group: str, artifact: str, pattern: str) -> Path | None:
    base = GRADLE_CACHE / group / artifact
    if not base.is_dir():
        return None
    # 缓存目录结构：<group>/<artifact>/<版本>/<sha1>/<文件>.jar
    hits = sorted(base.glob(f"*/*/{pattern}"))
    return hits[-1] if hits else None


def kotlin_compiler() -> tuple[list[str], list[str]] | None:
    """返回 (启动命令前缀, [编译参数模板里要用的 jar 路径])；本机没有 Kotlin 编译器时返回 None。"""
    def jar(group: str, artifact: str, pattern: str) -> str | None:
        found = gradle_jar(group, artifact, pattern)
        return str(found) if found else None

    parts = [
        jar("org.jetbrains.kotlin", "kotlin-compiler-embeddable", "kotlin-compiler-embeddable-*.jar"),
        jar("org.jetbrains.kotlin", "kotlin-stdlib", "kotlin-stdlib-*.jar"),
        jar("org.jetbrains.kotlin", "kotlin-script-runtime", "kotlin-script-runtime-*.jar"),
        jar("org.jetbrains.kotlin", "kotlin-reflect", "kotlin-reflect-*.jar"),
        jar("org.jetbrains.kotlin", "kotlin-daemon-embeddable", "kotlin-daemon-embeddable-*.jar"),
        jar("org.jetbrains.kotlinx", "kotlinx-coroutines-core-jvm", "kotlinx-coroutines-core-jvm-*.jar"),
        jar("org.jetbrains", "annotations", "annotations-*.jar"),
    ]
    if any(p is None for p in parts):
        return None
    return parts, []


def main(argv: list[str]) -> int:
    langs = LANGS
    if "--lang" in argv:
        langs = [argv[argv.index("--lang") + 1]]
        argv = [a for a in argv if a not in ("--lang", langs[0])]
    nums = [a.zfill(2) for a in argv]
    topics = load_topics(nums)
    if not topics:
        print("没有找到任何对照片段", file=sys.stderr)
        return 2

    failures = 0
    checked = 0
    skipped = 0
    with tempfile.TemporaryDirectory(prefix="dsa-snippets-") as tmp:
        work = Path(tmp)
        jdk = None
        try:
            jdk_tool("java")
            jdk = str(Path(jdk_tool("java")).parent)
        except SystemExit:
            jdk = None

        # ---- Java：全部放进一次 javac（每课一个包，互不冲突）
        if "java" in langs:
            files: dict[str, Path] = {}
            if jdk is None:
                print("[snippets 跳过] java：找不到 JDK")
                skipped += 1
            else:
                for num, topic in topics.items():
                    snippet = topic["snippets"].get("java", "")
                    body = f"package snip{num};\nimport java.util.*;\nimport java.util.function.*;\nimport java.math.*;\nimport java.io.*;\n\nclass Snip {{\n{indent(snippet)}\n}}\n"
                    target = work / f"Snip{num}.java"
                    target.write_text(body, encoding="utf-8")
                    files[target.name] = target
                code, text = run([jdk_tool("javac"), "-J-Duser.language=en", "-encoding", "UTF-8", "-d", str(work / "java-out"), *map(str, files.values())], work)
                bad = errors_by_file(text) if code != 0 else {}
                for name, target in files.items():
                    checked += 1
                    num = name[4:6]
                    # 编译失败却一个文件都没对上：说明输出没解析出来，不能当成 OK，把原始输出挂在第一个文件上
                    if name in bad or (code != 0 and not bad and name == sorted(files)[0]):
                        failures += 1
                        print(f"[snippets FAIL] {num} java:\n{indent(bad.get(name, text), '    ')}")
                    else:
                        print(f"[snippets OK] {num} java")

        # ---- Kotlin：一次编译全部文件
        if "kotlin" in langs:
            compiler = kotlin_compiler()
            if jdk is None or compiler is None:
                print("[snippets 跳过] kotlin：本机没有 Kotlin 编译器（需要 Gradle 缓存里的 kotlin-compiler-embeddable）")
                skipped += 1
            else:
                classpath, _ = compiler
                files = {}
                for num, topic in topics.items():
                    target = work / f"Snip{num}.kt"
                    target.write_text(f"package snip{num}\n\n{topic['snippets'].get('kotlin', '').rstrip()}\n\nfun main() {{}}\n", encoding="utf-8")
                    files[target.name] = target
                cmd = [jdk_tool("java"), "--enable-native-access=ALL-UNNAMED", "-cp", os.pathsep.join(classpath),
                       "org.jetbrains.kotlin.cli.jvm.K2JVMCompiler", "-no-stdlib", "-no-reflect", "-cp", classpath[1],
                       "-d", str(work / "kt-out"), *map(str, files.values())]
                code, text = run(cmd, work)
                text = "\n".join(line for line in text.split("\n") if not line.startswith("WARNING"))
                bad = errors_by_file(text) if code != 0 else {}
                for name, target in files.items():
                    checked += 1
                    num = name[4:6]
                    if name in bad or (code != 0 and not bad):
                        failures += 1
                        print(f"[snippets FAIL] {num} kotlin:\n{indent(bad.get(name, text), '    ')}")
                    else:
                        print(f"[snippets OK] {num} kotlin")

        # ---- Python / JS：在一个进程里逐个求值
        if "python" in langs:
            for num, topic in topics.items():
                snippet = topic["snippets"].get("python", "")
                checked += 1
                try:
                    exec(compile(snippet, f"<snippet {num}>", "exec"), {})
                    print(f"[snippets OK] {num} python")
                except Exception as error:  # noqa: BLE001
                    failures += 1
                    print(f"[snippets FAIL] {num} python: {type(error).__name__}: {error}")
        if "js" in langs:
            if shutil.which("node") is None:
                print("[snippets 跳过] js：找不到 node")
                skipped += 1
            else:
                script = work / "check.js"
                script.write_text(
                    "const vm = require('vm');\n"
                    "const topics = JSON.parse(require('fs').readFileSync(0, 'utf8'));\n"
                    "for (const [num, topic] of Object.entries(topics)) {\n"
                    "  try { vm.runInNewContext(topic.snippets.js, {}, { filename: 'snippet' + num + '.js' }); console.log('OK ' + num); }\n"
                    "  catch (e) { console.log('FAIL ' + num + ': ' + e.message); }\n"
                    "}\n",
                    encoding="utf-8",
                )
                proc = subprocess.run(["node", str(script)], input=json.dumps(topics), capture_output=True, text=True, encoding="utf-8", cwd=work)
                for line in proc.stdout.split("\n"):
                    if line.startswith("OK "):
                        checked += 1
                        print(f"[snippets OK] {line[3:]} js")
                    elif line.startswith("FAIL "):
                        checked += 1
                        failures += 1
                        print(f"[snippets FAIL] {line[5:]}")

        # ---- C++：一次 clang++ 检查全部文件
        if "cpp" in langs:
            clang = shutil.which("clang++")
            if clang is None:
                print("[snippets 跳过] cpp：找不到 clang++")
                skipped += 1
            else:
                files = {}
                for num, topic in topics.items():
                    target = work / f"snip{num}.cpp"
                    head = "".join(f"#include <{h}>\n" for h in CPP_HEADERS)
                    target.write_text(head + "using namespace std;\n\n" + topic["snippets"].get("cpp", "").rstrip() + "\n\nint main() {}\n", encoding="utf-8")
                    files[target.name] = target
                code, text = run([clang, "-std=c++17", "-fsyntax-only", "-Wall", "-Wno-unused-variable", "-Wno-unused-function", *map(str, files.values())], work)
                bad = errors_by_file(text) if code != 0 else {}
                for name in files:
                    checked += 1
                    num = name[4:6]
                    if name in bad or (code != 0 and not bad and name == sorted(files)[0]):
                        failures += 1
                        print(f"[snippets FAIL] {num} cpp:\n{indent(bad.get(name, text), '    ')}")
                    else:
                        print(f"[snippets OK] {num} cpp")

        # ---- Go：每课一个模块，缺 import 时自动补
        if "go" in langs:
            go = shutil.which("go")
            if go is None:
                print("[snippets 跳过] go：找不到 go")
                skipped += 1
            else:
                for num, topic in topics.items():
                    snippet = topic["snippets"].get("go", "")
                    module = work / f"gosnip{num}"
                    module.mkdir()
                    run([go, "mod", "init", f"snip{num}"], module)
                    imports: list[str] = []
                    for _ in range(6):
                        block = "import (\n" + "".join(f'\t"{p}"\n' for p in imports) + ")\n" if imports else ""
                        (module / "main.go").write_text(f"package main\n{block}\n{snippet.rstrip()}\n\nfunc main() {{}}\n", encoding="utf-8")
                        code, text = run([go, "build", "-o", os.devnull, "."], module)
                        if code == 0:
                            break
                        missing = re.search(r"undefined: ([A-Za-z0-9_]+)", text)
                        if not missing or missing.group(1) not in GO_IMPORTS or GO_IMPORTS[missing.group(1)] in imports:
                            break
                        imports.append(GO_IMPORTS[missing.group(1)])
                    checked += 1
                    if code != 0:
                        failures += 1
                        print(f"[snippets FAIL] {num} go:\n{indent(text, '    ')}")
                    else:
                        print(f"[snippets OK] {num} go")

    summary = f"片段检查：{checked} 个，失败 {failures} 个"
    if skipped:
        summary += f"，跳过 {skipped} 项（缺少工具）"
    print(summary)
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
