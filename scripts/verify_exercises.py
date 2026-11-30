#!/usr/bin/env python3
"""批量校验课后练习：模板状态必须“编译通过但判题失败”，参考解（可选）必须全部通过。

用法：
    python3 scripts/verify_exercises.py                         # 只检查模板状态
    python3 scripts/verify_exercises.py --solutions <目录>       # 额外用参考解验证判题测试本身
    python3 scripts/verify_exercises.py --solutions <目录> 03 10 # 只检查指定课号

参考解目录约定：<目录>/NN/<练习文件名>.java（NN 为两位课号，文件名与 exercises/NN_xxx/ 里的练习文件同名）。
参考解不随仓库分发，这个选项用来确认每套判题测试都是可解的；跑完后练习文件会自动恢复成模板。

判题走 ./jw test NN：先 javac 编译整个练习目录，再运行 XxxExerciseTest。
"""
from __future__ import annotations

import argparse
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RUN_LINE = re.compile(r"^=== RUN   (.+)$", re.M)
FAIL_LINE = re.compile(r"^--- FAIL: (.+)$", re.M)


def exercise_dirs(wanted: set[str]) -> list[Path]:
    dirs = sorted(p for p in (ROOT / "exercises").iterdir() if p.is_dir())
    return [p for p in dirs if not wanted or p.name[:2] in wanted]


def exercise_file(module: Path) -> Path:
    files = [p for p in sorted(module.glob("*.java")) if not p.name.endswith("Test.java")]
    if len(files) != 1:
        raise SystemExit(f"{module.name} 里应当恰好有一个练习文件，实际: {[p.name for p in files]}")
    return files[0]


def run_judge(num: str) -> tuple[int, str]:
    proc = subprocess.run(
        ["./jw", "test", num],
        cwd=ROOT,
        capture_output=True,
        text=True,
        encoding="utf-8",
        timeout=180,
    )
    return proc.returncode, (proc.stdout + proc.stderr).replace("\r\n", "\n")


def check(label: str, modules: list[Path], expect_pass: bool) -> int:
    """expect_pass=True：必须 0 失败；False：必须编译通过且存在失败。返回失败的套数。"""
    bad = 0
    for module in modules:
        num = module.name[:2]
        code, text = run_judge(num)
        ran = len(RUN_LINE.findall(text))
        failed = len(set(FAIL_LINE.findall(text)))  # 每个失败用例出现两次（运行时 + 汇总），按名字去重
        # 只要出现过 “=== RUN” 就说明编译已经通过；一次都没出现且退出码非 0 = 编译失败（或 JVM 没起来）
        if ran == 0 and code != 0:
            bad += 1
            print(f"[{label} COMPILE FAIL] {module.name}")
            print("\n".join("    " + line for line in text.strip().split("\n")[:14]))
        elif expect_pass and (failed or ran == 0):
            bad += 1
            print(f"[{label} FAIL] {module.name}: {failed}/{ran} 个测试未通过")
            print("\n".join("    " + line for line in text.strip().split("\n") if line.startswith(("--- FAIL", "    ", "        at")))[:1600])
        elif not expect_pass and failed == 0:
            bad += 1
            print(f"[{label} UNEXPECTED PASS] {module.name}: 模板状态不应该通过判题")
        elif ran < 4:
            bad += 1
            print(f"[{label} TOO FEW] {module.name}: 只有 {ran} 个测试用例，至少 4 个")
        else:
            verdict = f"{ran} 个测试全部通过" if expect_pass else f"{failed}/{ran} 个判题测试失败（符合预期）"
            print(f"[{label} OK] {module.name}: {verdict}")
    return bad


def main() -> int:
    parser = argparse.ArgumentParser(description="校验课后练习的模板状态与参考解")
    parser.add_argument("nums", nargs="*", help="两位课号，省略表示全部")
    parser.add_argument("--solutions", metavar="DIR", help="参考解目录（<DIR>/NN/<练习文件名>.java）")
    args = parser.parse_args()
    wanted = {n.zfill(2) for n in args.nums}

    modules = exercise_dirs(wanted)
    if not modules:
        print("没有找到要校验的练习", file=sys.stderr)
        return 2

    bad = check("模板", modules, expect_pass=False)

    if args.solutions:
        solutions = Path(args.solutions).expanduser()
        with_solution: list[Path] = []
        backups: dict[Path, bytes] = {}
        try:
            for module in modules:
                num = module.name[:2]
                target = exercise_file(module)
                solution = solutions / num / target.name
                if not solution.is_file():
                    print(f"[跳过] 没有找到参考解 {solution}")
                    continue
                backups[target] = target.read_bytes()
                shutil.copyfile(solution, target)
                with_solution.append(module)
            if with_solution:
                bad += check("参考解", with_solution, expect_pass=True)
        finally:
            for target, data in backups.items():
                target.write_bytes(data)
    return 1 if bad else 0


if __name__ == "__main__":
    raise SystemExit(main())
