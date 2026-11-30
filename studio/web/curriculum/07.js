// 第 07 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "07",
  compare: {
    id: "recursion",
    title: "07. 递归函数的写法：快速幂",
    takeaway:
      "递归的写法在六种语言里一模一样：基准情形 + 规模更小的子问题，快速幂都是“指数减半”。差别在栈：Java、Python、C++、JS 递归太深都会溢出（Java 是 StackOverflowError，Python 默认只允许 1000 层），Go 的栈会自动增长；Java 没有整数幂的库函数，要自己写。",
    snippets: {
      java: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
static long pow(long base, int exp) {
    if (exp == 0) {
        return 1;                       // 基准情形
    }
    long half = pow(base, exp / 2);     // 子问题只算一次，结果存进变量
    long square = half * half;          // 写成 pow(base, exp / 2) * pow(base, exp / 2) 就会算两遍
    return exp % 2 == 0 ? square : square * base;
}`,
      go: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
func pow(base int64, exp int) int64 {
	if exp == 0 {
		return 1 // 基准情形
	}
	half := pow(base, exp/2) // 子问题只算一次，结果存进变量
	square := half * half
	if exp%2 == 0 { // Go 没有三目运算符，只能用 if 分别 return
		return square
	}
	return square * base
}`,
      kotlin: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
fun pow(base: Long, exp: Int): Long {
    if (exp == 0) return 1 // 基准情形
    val half = pow(base, exp / 2) // 子问题只算一次，结果存进变量
    val square = half * half
    return if (exp % 2 == 0) square else square * base // Kotlin 的 if 是表达式，可以当三目运算符用
}`,
      python: `# 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
def pow(base: int, exp: int) -> int:
    if exp == 0:
        return 1  # 基准情形
    half = pow(base, exp // 2)  # 子问题只算一次；// 是整除，/ 会得到小数
    square = half * half
    return square if exp % 2 == 0 else square * base  # 条件表达式

# 实际写代码直接用内置的 pow(base, exp) 即可：Python 的 int 没有上限，
# 还可以写 pow(base, exp, mod)，边乘边取模，结果不会变大`,
      cpp: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
long long fastPow(long long base, int exp) {
    if (exp == 0) {
        return 1;  // 基准情形
    }
    long long half = fastPow(base, exp / 2);  // 子问题只算一次，结果存进变量
    long long square = half * half;  // 有符号整数溢出是未定义行为，题目要保证结果在 long long 范围内
    return exp % 2 == 0 ? square : square * base;
}

// 故意不叫 pow：在 using namespace std 之下再定义 ::pow(long long, int)，
// pow(2, 13) 这样的整数字面量调用会匹配到 std::pow，悄悄返回 double`,
      js: `// 快速幂：base 的 exp 次幂，exp >= 0。指数每次减半，O(log exp) 次乘法
function pow(base, exp) {
  if (exp === 0) return 1; // 基准情形
  const half = pow(base, Math.floor(exp / 2)); // 子问题只算一次；JS 的 / 不是整除，要向下取整
  const square = half * half;
  return exp % 2 === 0 ? square : square * base; // Number 只能精确到 2^53 - 1，再大会失准
}

// 要精确的大数幂用 BigInt：2n ** 100n；Math.pow 与 ** 对 Number 都是浮点运算`
    }
  },
  quizzes: [
    {
      q: "下面代码的输出是？",
      code: `static int calls = 0;

static long pow(long base, int exp) {
    calls++;
    if (exp == 0) return 1;
    long half = pow(base, exp / 2);
    return exp % 2 == 0 ? half * half : half * half * base;
}

// main 里：
calls = 0;
System.out.println(pow(2, 13) + " " + calls);`,
      options: ["8192 5", "8192 4", "8192 7", "8192 13"],
      answer: 0,
      explain:
        "指数每次减半：13 → 6 → 3 → 1 → 0，连 exp = 0 的基准情形在内一共调用了 5 次，所以输出 8192 5。B 漏算了 exp = 0 的那一次。C 的 7 是乘法的次数（4 次自乘 + 3 次乘底数），不是调用次数。D 的 13 是朴素连乘时底数相乘的次数。调用次数等于 exp 的二进制位数加 1，所以快速幂是 O(log exp)。"
    },
    {
      q: "关于递归与分治，下面哪种说法是正确的？",
      code: "",
      options: [
        "只要每次递归调用的规模都严格变小，就不会抛 StackOverflowError",
        "Java 会把尾递归自动优化成循环，所以尾递归写法不会栈溢出",
        "满足 T(n) = 2T(n / 2) + O(n) 的分治算法，时间复杂度是 O(n log n)",
        "朴素递归求 fib(30) 很慢，主要是因为递归调用本身比循环慢很多"
      ],
      answer: 2,
      explain:
        "C 对：a = 2、b = 2、d = 1，log_b(a) = 1 = d，属于主定理的情形 2：每一层的总工作量都是 n，一共 log n 层，所以是 O(n log n)；归并排序和本课最大子数组的分治解法都是这个形式。A 错在栈深度仍然有限：本课的 tailSum(1000000) 每次都减 1，照样抛 StackOverflowError。B 错在 JVM 不做尾调用优化。D 错在真正的原因是重复求解：朴素 fib(30) 一共被调用 2692537 次，记忆化之后只要 59 次。"
    }
  ]
};
