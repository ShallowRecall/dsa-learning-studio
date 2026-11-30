#!/usr/bin/env python3
"""把课程入口文件里的 “// -> 输出:” 标注回填成程序的真实输出（写课时的辅助工具）。

用法：
    python3 tools/fill_outputs.py 01        # 回填第 01 课（已有标注的内容会被真实输出覆盖）

做法：用 tools/FillRunner.java 追踪“每一行输出是哪个源码行打印的”，把输出配对到该语句
后面紧跟的标注上（见 scripts/output_trace.py）。所以 demo 函数写在 main 后面也不会错位；
循环一次打印 N 行，就在该语句后面写 N 条标注。

[注意] 回填只是省去手抄。回填后必须逐行核对：数值是否符合这一行代码想讲的结论？
      不符合说明算法写错了——改代码后重新回填，而不是把错误输出留在课里。
"""
from __future__ import annotations

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "scripts"))
import output_trace  # noqa: E402


def main(argv: list[str]) -> int:
    if not argv:
        print("用法: python3 tools/fill_outputs.py <课号>", file=sys.stderr)
        return 2
    num = argv[0].zfill(2)
    _, source = output_trace.lesson(num)
    code, stderr, outputs = output_trace.trace(num)
    if code != 0:
        print("程序运行失败，先修好再回填：", file=sys.stderr)
        print(stderr.strip()[-2000:], file=sys.stderr)
        return 1

    lines = source.read_text(encoding="utf-8").split("\n")
    slots = output_trace.annotation_lines("\n".join(lines))
    pairs = output_trace.pair(outputs, slots)
    extra = output_trace.unused_slots(pairs, slots)

    missing = [p for p in pairs if p.annot_line is None]
    if missing or extra:
        print(f"标注与输出对不上（标注 {len(slots)} 条，输出 {len(outputs)} 行），未做修改：", file=sys.stderr)
        for p in missing:
            print(f"    第 {p.src_line} 行的打印语句后面缺少标注（要在 12 行以内），它输出了: {p.text}", file=sys.stderr)
        for slot in extra:
            print(f"    第 {slot} 行的标注是多余的: {lines[slot - 1].strip()}", file=sys.stderr)
        return 1

    for p in pairs:
        m = output_trace.EXPECTED_RE.search(lines[p.annot_line - 1])
        lines[p.annot_line - 1] = lines[p.annot_line - 1][: m.start(1)] + " " + p.text
    source.write_text("\n".join(lines), encoding="utf-8")
    print(f"已回填 {len(pairs)} 条标注 → {source.relative_to(ROOT)}")
    print("请逐行核对回填内容是否符合讲解意图，然后运行: python3 scripts/verify_lessons.py " + num)
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
