#!/usr/bin/env python3
"""把每套练习的初始模板同步到 studio/stubs/。

互动工作台的「↺ 重置模板」会把练习文件恢复成 studio/stubs/NN/<练习文件名>.java。
这些模板必须与仓库里 exercises/NN_xxx/<练习文件名>.java 的**初始内容**保持一致，
所以修改了练习模板之后要运行一次本脚本（学员在网页里保存自己的解答不会影响 stubs）：

    python3 scripts/sync_stubs.py            # 同步
    python3 scripts/sync_stubs.py --check    # 只检查是否一致（不一致时返回 1）
"""
from __future__ import annotations

import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
STUBS = ROOT / "studio" / "stubs"


def main(argv: list[str]) -> int:
    check_only = "--check" in argv
    outdated: list[str] = []
    count = 0
    for module in sorted(p for p in (ROOT / "exercises").iterdir() if p.is_dir()):
        num = module.name[:2]
        sources = [p for p in sorted(module.glob("*.java")) if not p.name.endswith("Test.java")]
        if not sources:
            continue  # 这一课的练习还没写：跳过（./jw check 会报告缺失）
        if len(sources) != 1:
            print(f"[stubs FAIL] {module.name} 里应当恰好有一个练习文件，实际: {[p.name for p in sources]}", file=sys.stderr)
            return 1
        source = sources[0]
        count += 1
        target = STUBS / num / source.name
        if target.is_file() and target.read_bytes() == source.read_bytes():
            continue
        outdated.append(num)
        if not check_only:
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(source, target)
    if check_only:
        if outdated:
            print("[stubs FAIL] 以下练习的重置模板与仓库不一致，请运行 python3 scripts/sync_stubs.py：" + ", ".join(outdated))
            return 1
        print(f"[stubs OK] {count} 套练习的重置模板与仓库一致")
        return 0
    print(f"[stubs] 已同步 {len(outdated)} 套（共 {count} 套练习）→ studio/stubs/")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
