#!/usr/bin/env python3
"""逐课运行课程代码，并把实际输出与源码里标注的预期输出逐行比对。

用法：
    python3 scripts/verify_lessons.py            # 校验全部课程
    python3 scripts/verify_lessons.py 01 10 18   # 只校验指定课号

规则：
    课程入口文件（lessons/NN_xxx/XxxDemo.java）里，每条打印语句后面紧跟一行或多行
    “// -> 输出: xxx”，表示这条语句打印出的内容。校验要求：**除空行以外的全部输出**
    都必须有一条标注，且内容逐字符一致（行尾空白忽略）。

    输出与标注的配对靠调用栈追踪（见 scripts/output_trace.py），所以 demo 函数写在 main 后面、
    循环一次打印多行，都不会配错。漏标注、多余标注、内容不符都算失败。

    与机器、时序有关的输出（基准计时）写在 bench() 里，用 “// -> 输出示意:” 标注，不参与比对：
    bench() 只在 ./jw bench NN 时才执行。
"""
from __future__ import annotations

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import output_trace  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent


def verify(num: str) -> bool:
    _, source = output_trace.lesson(num)
    lesson_name = source.parent.name
    code, stderr, outputs = output_trace.trace(num)
    if code != 0:
        print(f"[RUN FAIL] {lesson_name} (exit {code})")
        print("\n".join(stderr.strip().split("\n")[-12:]))
        return False

    lines = source.read_text(encoding="utf-8").split("\n")
    slots = output_trace.annotation_lines("\n".join(lines))
    if not slots:
        print(f"[MISMATCH] {lesson_name}: 入口文件里没有任何 “// -> 输出:” 标注")
        return False
    pairs = output_trace.pair(outputs, slots)

    problems = []
    for p in pairs:
        if p.annot_line is None:
            problems.append(f"第 {p.src_line} 行的打印语句后面缺少 “// -> 输出:” 标注，它输出了: {p.text}")
            continue
        want = output_trace.EXPECTED_RE.search(lines[p.annot_line - 1]).group(1)[1:].rstrip()
        if want != p.text:
            problems.append(
                f"第 {p.annot_line} 行的标注与实际输出不符\n    标注: {want}\n    实际: {p.text}   （来自第 {p.src_line} 行的打印语句）"
            )
    for slot in output_trace.unused_slots(pairs, slots):
        problems.append(f"第 {slot} 行的标注是多余的：没有任何输出与之配对 → {lines[slot - 1].strip()}")

    if problems:
        print(f"[MISMATCH] {lesson_name}：{len(problems)} 处问题")
        for item in problems[:20]:
            print("    " + item)
        if len(problems) > 20:
            print(f"    …另有 {len(problems) - 20} 处")
        return False
    print(f"[OK] {lesson_name}  ({len(pairs)} 行输出与标注逐行一致)")
    return True


def main(argv: list[str]) -> int:
    lessons = sorted(p for p in (ROOT / "lessons").iterdir() if p.is_dir())
    nums = [p.name[:2] for p in lessons if not argv or p.name[:2] in {a.zfill(2) for a in argv}]
    if not nums:
        print("没有找到要校验的课程", file=sys.stderr)
        return 2
    return 0 if all(verify(num) for num in nums) else 1


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
