// 第 16 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "16",
  compare: {
    id: "backtracking",
    title: "16. 全排列（回溯模板）",
    takeaway:
      "回溯在六种语言里都是同一个三步循环：做选择、递归、撤销选择。差别只在“路径”用什么装、怎么撤销：Java 用 List 的 add 与 remove，Python 与 JS 用 append 或 push 加 pop，Go 与 C++ 用 append 或 push_back 加重新切片或 pop_back；收集结果时都必须拷贝一份。",
    snippets: {
      java: `// Java：回溯三步 = 做选择、递归、撤销选择；path 是同一个对象，收集结果时要拷贝
static void backtrack(int[] nums, boolean[] used, List<Integer> path, List<List<Integer>> out) {
    if (path.size() == nums.length) {
        out.add(new ArrayList<>(path)); // 到叶子：收集一份拷贝
        return;
    }
    for (int i = 0; i < nums.length; i++) {
        if (used[i]) continue;            // 跳过已经选过的数
        used[i] = true;
        path.add(nums[i]);                // 做选择
        backtrack(nums, used, path, out); // 进入下一层
        path.remove(path.size() - 1);     // 撤销选择
        used[i] = false;
    }
}`,
      go: `// Go：切片重新切片 path[:len(path)-1] 就是撤销；结果必须拷贝，否则都指向同一块底层数组
func backtrack(nums []int, used []bool, path []int, out *[][]int) {
	if len(path) == len(nums) {
		cp := make([]int, len(path))
		copy(cp, path)
		*out = append(*out, cp)
		return
	}
	for i := range nums {
		if used[i] {
			continue
		}
		used[i] = true
		path = append(path, nums[i]) // 做选择
		backtrack(nums, used, path, out)
		path = path[:len(path)-1] // 撤销选择
		used[i] = false
	}
}`,
      kotlin: `// Kotlin：path 用 MutableList；收集结果时 toList() 拷贝成只读列表
fun backtrack(nums: IntArray, used: BooleanArray, path: MutableList<Int>, out: MutableList<List<Int>>) {
    if (path.size == nums.size) {
        out.add(path.toList())
        return
    }
    for (i in nums.indices) {
        if (used[i]) continue
        used[i] = true
        path.add(nums[i]) // 做选择
        backtrack(nums, used, path, out)
        path.removeAt(path.lastIndex) // 撤销选择
        used[i] = false
    }
}`,
      python: `# Python：path 是列表，撤销就是 pop；收集结果时用 path[:] 拷贝
def backtrack(nums: list, used: list, path: list, out: list) -> None:
    if len(path) == len(nums):
        out.append(path[:])  # 到叶子：拷贝一份
        return
    for i, x in enumerate(nums):
        if used[i]:
            continue
        used[i] = True
        path.append(x)  # 做选择
        backtrack(nums, used, path, out)
        path.pop()  # 撤销选择
        used[i] = False`,
      cpp: `// C++：push_back / pop_back 就是做选择与撤销选择
void backtrack(const vector<int>& nums, vector<bool>& used, vector<int>& path, vector<vector<int>>& out) {
    if (path.size() == nums.size()) {
        out.push_back(path); // 到叶子：拷贝一份
        return;
    }
    for (int i = 0; i < (int) nums.size(); i++) {
        if (used[i]) continue;
        used[i] = true;
        path.push_back(nums[i]); // 做选择
        backtrack(nums, used, path, out);
        path.pop_back(); // 撤销选择
        used[i] = false;
    }
}`,
      js: `// JS：数组的 push / pop 就是做选择与撤销选择；收集结果时用 [...path] 浅拷贝
function backtrack(nums, used, path, out) {
  if (path.length === nums.length) {
    out.push([...path]); // 到叶子：拷贝一份
    return;
  }
  for (let i = 0; i < nums.length; i++) {
    if (used[i]) continue;
    used[i] = true;
    path.push(nums[i]); // 做选择
    backtrack(nums, used, path, out);
    path.pop(); // 撤销选择
    used[i] = false;
  }
}`
    }
  },
  quizzes: [
    {
      q: "下面是“求子集”的回溯，但收集结果时忘了拷贝。调用 backtrack(1, new ArrayList<>(), out) 之后，out 里的内容是？",
      code: `static void backtrack(int start, List<Integer> path, List<List<Integer>> out) {
    out.add(path); // 注意：没有拷贝
    for (int i = start; i <= 3; i++) {
        path.add(i);
        backtrack(i + 1, path, out);
        path.remove(path.size() - 1);
    }
}`,
      options: [
        "[], [1], [1, 2], [1, 2, 3], [1, 3], [2], [2, 3], [3]",
        "8 个空列表",
        "[1, 2, 3] 重复 8 次",
        "只有 4 个列表：[], [1], [2], [3]"
      ],
      answer: 1,
      explain:
        "out 里存的 8 个元素其实是同一个 path 对象的 8 个引用。递归全部结束后撤销操作把 path 清空了，8 个引用看到的都是这个空列表。第一项是写了 new ArrayList<>(path) 拷贝之后才会得到的结果；收集结果时必须拷贝，就是因为回溯会继续修改 path。"
    },
    {
      q: "用回溯解 N 皇后（逐行放置）时，下面哪种做法既正确、剪枝又最有效？",
      code: "",
      options: [
        "某一行放某一列后，立刻检查是否与前面的皇后同列或同斜线，冲突就不往下递归",
        "只排除同一列，斜线冲突留到放满最后一行再整盘检查",
        "一旦发现某一行哪一列都放不下，就终止整个搜索",
        "为了不重复，规定第 i 行的皇后只能放在第 i 列或更右边"
      ],
      answer: 0,
      explain:
        "冲突一旦出现，后面无论怎么放都不可能合法，所以当场剪掉整棵子树既正确又最省。第二项结果也对，但斜线冲突要等放满才被检查：n = 4 时访问的节点从 17 个涨到 65 个。第三项错在把“这一行走不通”当成“整个问题无解”，正确做法是退回上一行换一列。第四项会漏解：4 皇后的解 [1, 3, 0, 2] 第 2 行就放在第 0 列。"
    }
  ]
};
