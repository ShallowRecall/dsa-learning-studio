// 第 04 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "04",
  compare: {
    id: "stack",
    title: "04. 栈与括号匹配",
    takeaway:
      "栈只是“只在一端进出的数组或链表”：Java 用 ArrayDeque（不要用遗留的 Stack），C++ 用 std::stack（pop 不返回值，要先 top），Go、Python、JS 直接用切片、list、数组的尾部。识别出“最近的未完成项要先处理”比记 API 更重要。",
    snippets: {
      java: `// Java：用 ArrayDeque 当栈（官方推荐），push / pop / peek 都在栈顶；不要用遗留类 java.util.Stack
static boolean isBalanced(String s) {
    Deque<Character> stack = new ArrayDeque<>();
    for (char c : s.toCharArray()) {                 // 遍历每个字符
        if (c == '(' || c == '[' || c == '{') {
            stack.push(c);                           // 入栈：左括号先记下（内部就是 addFirst）
        } else if (c == ')' || c == ']' || c == '}') {
            if (stack.isEmpty() || stack.pop() != pair(c)) {
                return false;                        // 右括号多了（栈空），或栈顶配不上
            }
        }
    }
    return stack.isEmpty();                          // 读完后栈必须为空
}

static char pair(char c) {
    return c == ')' ? '(' : c == ']' ? '[' : '{';    // 右括号对应的左括号
}`,
      go: `// Go：没有现成的栈，切片的末尾就是栈顶：append 入栈，截掉最后一个出栈
var pairs = map[rune]rune{')': '(', ']': '[', '}': '{'}

func isBalanced(s string) bool {
	stack := []rune{} // 只存还没配对的左括号
	for _, c := range s {
		switch c {
		case '(', '[', '{':
			stack = append(stack, c) // 入栈
		case ')', ']', '}':
			if len(stack) == 0 || stack[len(stack)-1] != pairs[c] {
				return false // 栈空，或栈顶配不上
			}
			stack = stack[:len(stack)-1] // 出栈：切掉末尾
		}
	}
	return len(stack) == 0 // 读完后栈必须为空
}`,
      kotlin: `// Kotlin：用 ArrayDeque 当栈（也可以直接用 mutableListOf），这里把末尾当栈顶
fun isBalanced(s: String): Boolean {
    val stack = ArrayDeque<Char>()   // 只存还没配对的左括号
    val pairs = mapOf(')' to '(', ']' to '[', '}' to '{')
    for (c in s) {                   // 遍历每个字符
        when (c) {
            '(', '[', '{' -> stack.addLast(c)   // 入栈
            ')', ']', '}' -> {
                if (stack.isEmpty() || stack.removeLast() != pairs[c]) {
                    return false    // 栈空，或栈顶配不上
                }
            }
        }
    }
    return stack.isEmpty()           // 读完后栈必须为空
}`,
      python: `# Python：没有现成的栈，list 的末尾就是栈顶：append 入栈，pop() 出栈
PAIRS = {')': '(', ']': '[', '}': '{'}


def is_balanced(s: str) -> bool:
    stack = []  # 只存还没配对的左括号
    for c in s:
        if c in '([{':
            stack.append(c)  # 入栈
        elif c in PAIRS:
            if not stack or stack.pop() != PAIRS[c]:
                return False  # 栈空，或栈顶配不上
    return not stack  # 读完后栈必须为空`,
      cpp: `// C++：std::stack 是容器适配器；pop() 不返回值，取栈顶要先用 top()
char pairOf(char c) {
    return c == ')' ? '(' : (c == ']' ? '[' : '{');
}

bool isBalanced(const std::string& s) {
    std::stack<char> st;  // 只存还没配对的左括号
    for (char c : s) {    // 遍历每个字符
        if (c == '(' || c == '[' || c == '{') {
            st.push(c);   // 入栈
        } else if (c == ')' || c == ']' || c == '}') {
            if (st.empty() || st.top() != pairOf(c)) {
                return false;  // 栈空，或栈顶配不上
            }
            st.pop();      // 出栈：先 top() 看过，再 pop() 丢掉
        }
    }
    return st.empty();     // 读完后栈必须为空
}`,
      js: `// JS：没有现成的栈，数组的末尾就是栈顶：push 入栈，pop 出栈
function isBalanced(s) {
  const stack = [];  // 只存还没配对的左括号
  const pairs = { ')': '(', ']': '[', '}': '{' };
  for (const c of s) {  // 遍历每个字符
    if ('([{'.includes(c)) {
      stack.push(c);  // 入栈
    } else if (c in pairs) {
      if (stack.length === 0 || stack.pop() !== pairs[c]) {
        return false;  // 栈空，或栈顶配不上
      }
    }
  }
  return stack.length === 0;  // 读完后栈必须为空
}`
    }
  },
  quizzes: [
    {
      q: "下面代码的输出是？",
      code: `Deque<Integer> stack = new ArrayDeque<>();
for (int x : new int[]{1, 2, 3, 4}) {
    stack.push(x);
}
System.out.println(stack.pop() + "," + stack.peek() + "," + stack.size());`,
      options: ["1,2,3", "4,3,3", "4,3,2", "4,4,3"],
      answer: 1,
      explain:
        "push 依次压入 1、2、3、4，栈顶是最后进来的 4。pop() 弹出并返回 4；peek() 只看不取，返回新的栈顶 3；此时栈里还剩 3、2、1 三个元素，所以 size 是 3。选 4,3,2 的人多半把 peek 也当成了会移除元素的操作；选 1,2,3 的人把栈当成了先进先出的队列。"
    },
    {
      q: "用单调栈解“每日温度”（求每一天之后第一个更暖的日子）时，栈里保存的是什么、保持什么单调性？",
      code: "",
      options: [
        "保存温度值，对应的温度从栈底到栈顶递增",
        "保存下标，对应的温度从栈底到栈顶递增",
        "保存下标，对应的温度从栈底到栈顶递减",
        "保存已经算出答案的天数，数量只增不减"
      ],
      answer: 2,
      explain:
        "找“下一个更大元素”要维护一个递减的栈：今天更暖时，栈顶那些比今天冷的日子都等到了答案，被逐个弹出；最后今天入栈。存下标而不是温度值，是为了能用下标之差算出相隔的天数。如果栈是递增的，更暖的一天来时就无法判断谁该出栈。"
    }
  ]
};
