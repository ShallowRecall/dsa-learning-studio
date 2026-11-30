#!/usr/bin/env bash
# 启动互动学习工作台：自动寻找 JDK → 按需编译工作台 → 启动本地服务。
#   ./studio.sh                默认地址 http://127.0.0.1:8090
#   ./studio.sh --port 9000    指定端口
#   ./studio.sh -export ./dist 导出 GitHub Pages 静态站
#   ./studio.sh -check         只做完整性自检
# 其余参数原样转交给 studio/Studio.java，等价于 ./jw serve ...
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec "$ROOT/jw" serve "$@"
