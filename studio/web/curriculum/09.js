// 第 09 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "09",
  compare: {
    id: "binary_search",
    title: "09. 二分查找：第一个大于等于 target 的下标",
    takeaway:
      "二分查找与语言无关，容易走样的是边界：区间是闭还是半开、循环条件、更新时 mid 扔不扔。Java 的 Arrays.binarySearch 只保证找到“某一个”，要“第一个大于等于”请手写 lowerBound；中点写 lo + (hi - lo) / 2 防溢出。",
    snippets: {
      java: `// 返回第一个 >= target 的下标；全都 < target 时返回 a.length
static int lowerBound(int[] a, int target) {
    int lo = 0;
    int hi = a.length;                  // 半开区间 [lo, hi)
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;   // 不写 (lo + hi) / 2：两个大下标相加会溢出
        if (a[mid] < target) {
            lo = mid + 1;               // mid 太小：答案只可能在右边
        } else {
            hi = mid;                   // mid 可能就是答案：保留它，继续往左找
        }
    }
    return lo;
}`,
      go: `// 返回第一个 >= target 的下标；全都 < target 时返回 len(a)
func lowerBound(a []int, target int) int {
	lo, hi := 0, len(a) // 半开区间 [lo, hi)
	for lo < hi {
		mid := lo + (hi-lo)/2 // int 在 64 位平台上是 64 位，下标相加不会溢出
		if a[mid] < target {
			lo = mid + 1
		} else {
			hi = mid
		}
	}
	return lo
}

// 标准库一行等价：sort.Search(len(a), func(i int) bool { return a[i] >= target })`,
      kotlin: `// 返回第一个 >= target 的下标；全都 < target 时返回 a.size
fun lowerBound(a: IntArray, target: Int): Int {
    var lo = 0
    var hi = a.size // 半开区间 [lo, hi)
    while (lo < hi) {
        val mid = lo + (hi - lo) / 2
        if (a[mid] < target) {
            lo = mid + 1
        } else {
            hi = mid
        }
    }
    return lo
}

// JDK 自带的 a.binarySearch(target) 遇到重复元素时不保证返回哪一个，要“第一个”得像这样手写`,
      python: `import bisect


# 返回第一个 >= target 的下标；全都 < target 时返回 len(a)
def lower_bound(a: list[int], target: int) -> int:
    lo, hi = 0, len(a)  # 半开区间 [lo, hi)
    while lo < hi:
        mid = (lo + hi) // 2  # Python 的 int 没有上限，不需要防溢出
        if a[mid] < target:
            lo = mid + 1
        else:
            hi = mid
    return lo


# 标准库一行等价：bisect.bisect_left(a, target)；bisect_right 是“第一个 > target”`,
      cpp: `// 返回第一个 >= target 的下标；全都 < target 时返回 a.size()
int lowerBound(const std::vector<int>& a, int target) {
    int lo = 0;
    int hi = static_cast<int>(a.size());  // 半开区间 [lo, hi)
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;     // 不写 (lo + hi) / 2：可能溢出
        if (a[mid] < target) {
            lo = mid + 1;
        } else {
            hi = mid;
        }
    }
    return lo;
}

// 标准库等价：auto it = std::lower_bound(a.begin(), a.end(), target); 下标是 it - a.begin()`,
      js: `// 返回第一个 >= target 的下标；全都 < target 时返回 a.length
function lowerBound(a, target) {
  let lo = 0;
  let hi = a.length; // 半开区间 [lo, hi)
  while (lo < hi) {
    const mid = lo + ((hi - lo) >> 1); // >> 会把操作数截断成 32 位；数组远小于 2^31 时安全
    if (a[mid] < target) {
      lo = mid + 1;
    } else {
      hi = mid;
    }
  }
  return lo;
}

// JS 没有内置的二分查找：indexOf 和 includes 都是线性扫描`
    }
  },
  quizzes: [
    {
      q: "下面代码的输出是？",
      code: `int[] a = {1, 3, 3, 5, 7};
int lo = 0, hi = a.length;
while (lo < hi) {
    int mid = lo + (hi - lo) / 2;
    if (a[mid] <= 3) lo = mid + 1;
    else hi = mid;
}
System.out.println(lo);`,
      options: ["1", "2", "3", "5"],
      answer: 2,
      explain:
        "这段代码是 upperBound：条件写的是 a[mid] <= 3，等于 3 的元素也要越过，所以找的是第一个大于 3 的下标。数组 [1, 3, 3, 5, 7] 里两个 3 占下标 1、2，第一个大于 3 的是下标 3 的 5。如果把 <= 改成 <，得到的就是 lowerBound，也就是第一个 3 的下标 1。"
    },
    {
      q: "用闭区间写法求 lowerBound（lo = 0，hi = n - 1，循环条件 lo <= hi），当 a[mid] >= target 时应该怎么更新？",
      code: "",
      options: [
        "hi = mid：mid 可能就是答案，要把它保留在区间里",
        "hi = mid - 1，循环结束后返回 lo",
        "lo = mid + 1，循环结束后返回 lo",
        "直接 return mid，因为已经找到了一个大于等于 target 的元素"
      ],
      answer: 1,
      explain:
        "在闭区间里写 hi = mid 会死循环：当 lo = hi = mid 且 a[mid] >= target 时，lo <= hi 一直成立而区间不再缩小。“保留 mid”是半开区间写法（hi = n、循环条件 lo < hi）里的做法；闭区间必须写 hi = mid - 1 把 mid 扔掉，循环结束时 lo = hi + 1，正好是第一个 >= target 的位置。a[mid] >= target 就直接返回也不行：左边可能还有更靠前的相等元素。"
    }
  ]
};
