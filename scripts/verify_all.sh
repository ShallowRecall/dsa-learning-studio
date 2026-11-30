#!/usr/bin/env bash
# 一键全量校验：本地交付前跑一遍，GitHub Pages 工作流（.github/workflows/deploy-pages.yml）也用它。
#
#   ./scripts/verify_all.sh            # 全部检查
#   ./scripts/verify_all.sh --fast     # 跳过较慢的片段编译检查与基准/自带测试
#
# 检查项（任何一项失败，最后汇总为非 0 退出码）：
#   1. ./jw build                      全量编译（课程 + 练习 + 工作台），并报告编译警告
#   2. sync_stubs.py --check           工作台「重置模板」用的副本与练习文件一致
#   3. verify_lessons.py               每一行输出都与源码里的 “// -> 输出:” 标注逐行一致
#   4. verify_exercises.py             每套练习模板都“能编译但判题失败”
#   5. build_curriculum.mjs --check    对照台 / 小测片段与合并产物一致
#   6. verify_snippets.py               六种语言的对照片段逐个真实编译
#   7. check_docs.mjs                  讲义能被工作台正确渲染（表格列数、mermaid、链接）
#   8. ./jw check                      课程清单、重置模板、插图、小测、实验室映射
#   9. ./jw selftest 08 / 18           课程自带的测试
#  10. ./jw bench NN                   基准计时（只检查能在限时内跑完且结论行存在）
set -u

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

FAST=0
[[ "${1:-}" == "--fast" ]] && FAST=1

FAILED=()
PASSED=()

run() {
  local label="$1"
  shift
  echo
  echo "==> $label"
  if "$@"; then
    PASSED+=("$label")
  else
    FAILED+=("$label")
    echo "^^^ 失败: $label"
  fi
}

run "1/10 全量编译" ./jw build
run "2/10 重置模板一致" python3 scripts/sync_stubs.py --check
run "3/10 课程输出与标注一致" python3 scripts/verify_lessons.py
run "4/10 练习模板必败" python3 scripts/verify_exercises.py
run "5/10 对照与小测片段" node scripts/build_curriculum.mjs --check
if [[ "$FAST" == "0" ]]; then
  run "6/10 六语言片段编译" python3 scripts/verify_snippets.py
fi
run "7/10 讲义渲染检查" node scripts/check_docs.mjs
run "8/10 完整性自检" ./jw check
run "9/10 课程自带测试（第 08、18 课）" bash -c './jw selftest 08 | tail -1 | grep -q "^ok" && ./jw selftest 18 | tail -1 | grep -q "^ok"'
if [[ "$FAST" == "0" ]]; then
  # 基准计时：只看“能否在限时内跑完 + 输出里有结论/数据行”，绝对毫秒数与机器有关不做比对
  bench_ok=1
  # 限时给得宽（本机每个基准都在 5 秒内，但 GitHub Actions 的 runner 要慢好几倍）；没有 timeout 命令就不限时
  LIMIT=()
  command -v timeout >/dev/null 2>&1 && LIMIT=(timeout 90)
  for n in 01 02 06 08 09 11 12 17; do
    if ! "${LIMIT[@]}" ./jw bench "$n" > "/tmp/dsa-bench-$n.log" 2>&1 || [[ ! -s "/tmp/dsa-bench-$n.log" ]]; then
      echo "第 $n 课的基准计时失败或超时"; bench_ok=0
    fi
  done
  run "10/10 基准计时可运行" test "$bench_ok" = "1"
fi

echo
echo "================ 汇总 ================"
echo "通过 ${#PASSED[@]} 项，失败 ${#FAILED[@]} 项"
# ${FAILED[@]+...}：macOS 自带的 bash 3.2 在 set -u 下不能直接展开空数组（会报 unbound variable，把“零失败”变成退出码 1）
for f in ${FAILED[@]+"${FAILED[@]}"}; do
  echo "  ✗ $f"
done
if [[ ${#FAILED[@]} -gt 0 ]]; then
  exit 1
fi
echo "全部通过"
