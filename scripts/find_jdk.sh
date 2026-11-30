# 被 jw / studio.sh 共用：找到 JDK 后把路径打印到标准输出（找不到则返回非 0）。
#
# 查找顺序（取第一个版本 >= 最低版本的 JDK）：
#   1. JAVA_HOME（版本过低则跳过，继续往下找）
#   2. DSA_JAVA_HOME（只给本工作区用的覆盖项）
#   3. Homebrew 的 openjdk（/opt/homebrew/opt/openjdk，未注册到系统 java 桩也能找到）
#   4. 系统注册的 JVM（/usr/libexec/java_home）
#   5. IDEA 下载到 ~/.jdks 的 JDK、/Library/Java/JavaVirtualMachines 下的 JDK
#   6. JetBrains 系列 IDE 自带的 JBR（IntelliJ IDEA / Android Studio / GoLand ...）
#
# 为什么需要它：macOS 的 /usr/bin/java 只是个“桩”，只认 /Library/Java/JavaVirtualMachines 里
# 注册过的 JDK。用 Homebrew 装的 openjdk 默认不注册，直接敲 java 会提示
# “Unable to locate a Java Runtime”，所以这里按常见安装位置逐个探测。

# 打印某个 JDK 的主版本号（如 27、21、17）；识别失败打印 0
dsa_java_major() {
  local v
  v="$("$1/bin/java" -version 2>&1 | awk -F'"' '/version/ {print $2; exit}')"
  case "$v" in
    1.*) echo "${v#1.}" | cut -d. -f1 ;; # 旧式 1.8.0_x 写法
    ''|*[!0-9.-]*) echo 0 ;;
    *) echo "${v%%[.+_-]*}" ;;
  esac
}

# dsa_find_jdk [最低主版本，默认 21]
dsa_find_jdk() {
  local need="${1:-21}"
  local c major
  for c in "${JAVA_HOME:-}" \
           "${DSA_JAVA_HOME:-}" \
           /opt/homebrew/opt/openjdk /usr/local/opt/openjdk \
           "$( /usr/libexec/java_home 2>/dev/null || true )" \
           "$HOME"/.jdks/* \
           /Library/Java/JavaVirtualMachines/*/Contents/Home \
           "$HOME"/Library/Java/JavaVirtualMachines/*/Contents/Home \
           /Applications/*.app/Contents/jbr/Contents/Home \
           /Applications/devTools/*.app/Contents/jbr/Contents/Home \
           "$HOME"/Applications/*.app/Contents/jbr/Contents/Home; do
    # 没匹配上的通配符会原样保留，-x 测试自然失败并跳过
    [[ -n "$c" && -x "$c/bin/java" && -x "$c/bin/javac" ]] || continue
    major="$(dsa_java_major "$c")"
    if (( major >= need )); then
      echo "$c"
      return 0
    fi
  done
  return 1
}
