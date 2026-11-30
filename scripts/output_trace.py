"""把课程的实际输出配对到源码里的 “// -> 输出:” 标注（verify_lessons.py 与 tools/fill_outputs.py 共用）。

为什么要追踪：标注写在打印语句的下一行，而程序的执行顺序（main 先调用、demo 函数后定义）
与标注在文件里的先后顺序并不一致；循环还会让一条语句打出多行。所以不能按“文件顺序”去比，
必须知道**每一行输出是哪个源码行打印的**——这由 tools/FillRunner.java 抓调用栈得到。

配对规则：一行输出来自源码第 L 行，它的预期标注就是 L 之后（12 行以内）第一条还没被占用的标注。
循环打印多行时，依次占用同一条语句后面的多条标注。
"""
from __future__ import annotations

import re
import subprocess
import tempfile
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
EXPECTED_RE = re.compile(r"//\s*->\s*输出:(.*)$")
MAX_GAP = 12  # 标注必须紧跟在打印语句的 12 行之内


@dataclass
class Pair:
    """一行输出与它的标注的配对结果。annot_line 为 None 表示这条输出语句后面没有标注。"""
    src_line: int          # 打印这条输出的语句所在行（1 起）
    text: str              # 实际输出（已去掉行尾空白）
    annot_line: int | None  # 配对到的标注所在行（1 起）


def jdk_home() -> str:
    proc = subprocess.run(["./jw", "jdk"], cwd=ROOT, capture_output=True, text=True, encoding="utf-8")
    return proc.stdout.strip()


def lesson(num: str) -> tuple[Path, Path]:
    """返回 (课程目录, 入口文件)。入口文件 = 目录里唯一一个不以 Test.java 结尾的源码文件。"""
    dirs = [p for p in (ROOT / "lessons").iterdir() if p.is_dir() and p.name.startswith(num.zfill(2) + "_")]
    if len(dirs) != 1:
        raise SystemExit(f"找不到第 {num} 课的目录")
    mains = [p for p in sorted(dirs[0].glob("*.java")) if not p.name.endswith("Test.java")]
    if len(mains) != 1:
        raise SystemExit(f"{dirs[0].name} 里应当恰好有一个入口源码文件，实际: {[p.name for p in mains]}")
    return dirs[0], mains[0]


def trace(num: str) -> tuple[int, str, list[tuple[int, str]]]:
    """编译并追踪一课。返回 (退出码, 错误输出, [(源码行号, 输出内容), ...])（空行已忽略）。"""
    lesson_dir, main_file = lesson(num)
    main_class = main_file.stem
    jdk = Path(jdk_home()) / "bin"
    with tempfile.TemporaryDirectory(prefix="dsa-trace-") as out:
        compile_proc = subprocess.run(
            [str(jdk / "javac"), "-encoding", "UTF-8", "-J-Duser.language=en", "-d", out]
            # 课程自带的 *Test.java 依赖判题框架（dsa.Test），与“课程的输出”无关，不参与这次编译
            + [str(p) for p in sorted(lesson_dir.glob("*.java")) if not p.name.endswith("Test.java")]
            + [str(ROOT / "tools" / "FillRunner.java")],
            cwd=ROOT, capture_output=True, text=True, encoding="utf-8", timeout=120,
        )
        if compile_proc.returncode != 0:
            return compile_proc.returncode, compile_proc.stdout + compile_proc.stderr, []
        run = subprocess.run(
            [str(jdk / "java"), "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-ea", "-cp", out, "FillRunner", main_class],
            cwd=lesson_dir, capture_output=True, text=True, encoding="utf-8", timeout=120,
        )
    outputs: list[tuple[int, str]] = []
    for line in run.stdout.split("\n"):
        if not line.strip():
            continue
        src, _, text = line.partition("\t")
        outputs.append((int(src) if src.lstrip("-").isdigit() else -1, text.rstrip()))
    return run.returncode, run.stderr, outputs


def annotation_lines(source_text: str) -> list[int]:
    """入口文件里所有 “// -> 输出:” 标注的行号（块注释里提到的字样不算）。"""
    result = []
    for idx, raw in enumerate(source_text.split("\n"), start=1):
        if raw.lstrip().startswith("*"):
            continue
        if EXPECTED_RE.search(raw):
            result.append(idx)
    return result


def pair(outputs: list[tuple[int, str]], slots: list[int]) -> list[Pair]:
    """把输出按执行顺序配到标注行上；配不上的输出 annot_line 为 None。"""
    used = [False] * len(slots)
    pairs: list[Pair] = []
    for src, text in outputs:
        hit = None
        for i, slot in enumerate(slots):
            if used[i] or slot <= src or slot > src + MAX_GAP:
                continue
            hit = i
            break
        if hit is not None:
            used[hit] = True
        pairs.append(Pair(src, text, slots[hit] if hit is not None else None))
    return pairs


def unused_slots(pairs: list[Pair], slots: list[int]) -> list[int]:
    taken = {p.annot_line for p in pairs}
    return [slot for slot in slots if slot not in taken]
