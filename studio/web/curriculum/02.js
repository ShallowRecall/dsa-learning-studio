// 第 02 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "02",
  compare: {
    id: "array",
    title: "02. 动态数组",
    takeaway:
      "动态数组在六种语言里都是“连续数组 + 长度 + 容量”：下标访问 O(1)、中间插删 O(n)、尾部追加均摊 O(1)。Java 的特殊之处是泛型放不了基本类型，ArrayList<Integer> 会装箱，追求性能时用 int[]。",
    snippets: {
      java: `// Java：ArrayList 就是动态数组。泛型只接受引用类型，int 要写成 Integer（自动装箱）
static void dynamicArrayDemo() {
    List<Integer> list = new ArrayList<>();   // 创建：默认容量 10，装满后约按 1.5 倍扩容
    list.add(3);                              // 追加：均摊 O(1)
    list.add(1);
    list.add(2);                              // 现在 [3, 1, 2]
    int x = list.get(0);                      // 按下标访问：O(1)，越界抛异常
    list.add(1, 9);                           // 在下标 1 处插入 9：右边元素右移，O(n)
    list.remove(2);                           // 删除下标 2 的元素：左边不动、右边左移，O(n)
    for (int v : list) {                      // 遍历（增强 for，底层是迭代器）
        System.out.println(v);
    }
    Collections.sort(list);                   // 升序排序
    System.out.println(x);
}`,
      go: `// Go：切片 slice 就是动态数组，由 底层数组指针 + 长度 len + 容量 cap 组成
func dynamicArrayDemo() {
	s := []int{3, 1, 2}         // 创建（字面量）；var s []int 得到的是 nil 切片
	s = append(s, 5)            // 追加：容量不够时分配新数组并搬移，均摊 O(1)；所以必须接住返回值
	x := s[0]                   // 按下标访问：O(1)，越界直接 panic
	s = slices.Insert(s, 1, 9)  // 在下标 1 处插入 9：搬移 O(n)
	s = slices.Delete(s, 2, 3)  // 删除 [2, 3) 这一段（也就是下标 2 的元素）：搬移 O(n)
	for i, v := range s {       // 遍历：同时拿到下标和值
		fmt.Println(i, v)
	}
	sort.Ints(s)                // 升序排序
	_ = x
}`,
      kotlin: `// Kotlin：MutableList 就是动态数组（默认实现是 ArrayList）；和 Java 一样，泛型里的 Int 在 JVM 上同样要装箱
fun dynamicArrayDemo() {
    val list = mutableListOf(3, 1, 2)   // 创建并放入初始元素
    list.add(5)                        // 追加：均摊 O(1)
    val x = list[0]                    // 按下标访问：运算符 get，O(1)，越界抛异常
    list.add(1, 9)                     // 在下标 1 处插入 9：搬移 O(n)
    list.removeAt(2)                   // 删除下标 2 的元素：搬移 O(n)
    for (v in list) {                  // 遍历
        println(v)
    }
    list.sort()                        // 升序排序
    println(x)
}`,
      python: `# Python：list 就是动态数组，里面存的是指向对象的引用（整数也是对象）
def dynamic_array_demo() -> None:
    lst = [3, 1, 2]       # 创建（字面量）
    lst.append(5)         # 追加：均摊 O(1)
    x = lst[0]            # 按下标访问：O(1)，还支持负下标 lst[-1]，越界抛 IndexError
    lst.insert(1, 9)      # 在下标 1 处插入 9：搬移 O(n)
    del lst[2]            # 删除下标 2 的元素：搬移 O(n)
    for v in lst:         # 遍历
        print(v)
    lst.sort()            # 升序排序（原地修改）
    print(x)`,
      cpp: `// C++：std::vector 就是动态数组，直接存 int，没有装箱
void dynamicArrayDemo() {
    std::vector<int> v = {3, 1, 2};     // 创建
    v.push_back(5);                     // 追加：均摊 O(1)，容量不足时整体搬移
    int x = v[0];                       // 按下标访问：O(1)，不检查越界（v.at(0) 才抛异常）
    v.insert(v.begin() + 1, 9);         // 在下标 1 处插入 9：搬移 O(n)
    v.erase(v.begin() + 2);             // 删除下标 2 的元素：搬移 O(n)
    for (int value : v) {               // 遍历（范围 for）
        std::cout << value << " ";
    }
    std::sort(v.begin(), v.end());      // 升序排序
    std::cout << x << std::endl;
}`,
      js: `// JS：Array 就是动态数组（引擎内部会用连续存储优化），可以混装任意类型
function dynamicArrayDemo() {
  const arr = [3, 1, 2];         // 创建（字面量）
  arr.push(5);                   // 追加：均摊 O(1)
  const x = arr[0];              // 按下标访问：O(1)，越界得到 undefined 而不报错
  arr.splice(1, 0, 9);           // 在下标 1 处插入 9（删除 0 个）：搬移 O(n)
  arr.splice(2, 1);              // 删除下标 2 的 1 个元素：搬移 O(n)
  for (const v of arr) {         // 遍历
    console.log(v);
  }
  arr.sort((a, b) => a - b);     // 升序排序（默认按字符串比较，数字要传比较函数）
  console.log(x);
}`
    }
  },
  quizzes: [
    {
      q: "下面这段代码的运行结果是？",
      code: `List<Integer> a = Arrays.asList(1, 2, 3);
a.set(0, 9);
a.add(4);
System.out.println(a);`,
      options: [
        "输出 [9, 2, 3, 4]",
        "输出 [1, 2, 3, 4]",
        "运行时抛出 UnsupportedOperationException",
        "编译不通过：asList 返回的不能赋给 List"
      ],
      answer: 2,
      explain:
        "Arrays.asList 返回的是套在数组上的定长视图：set 可以（而且会写回原数组），但 add 和 remove 会抛 UnsupportedOperationException。它能正常赋给 List，编译没有问题。想要能增删的列表，写 new ArrayList<>(Arrays.asList(1, 2, 3))。"
    },
    {
      q: "关于数组与 ArrayList，下面哪种说法是正确的？",
      code: "",
      options: [
        "向 ArrayList 的开头插入一个元素是 O(1)，因为不需要查找位置",
        "ArrayList 的 add 每一次都是 O(1)，扩容不影响单次操作的复杂度",
        "int[] a = {1, 2, 3} 且 int[] b = {1, 2, 3} 时，a.equals(b) 为 true",
        "在中间插入平均要搬移一半的元素，是 O(n)；尾部追加则是均摊 O(1)"
      ],
      answer: 3,
      explain:
        "A 错在头插要让全部 n 个元素右移。B 错在装满的那一次 add 要复制整个数组，是 O(n)，只是连续追加时均摊为 O(1)。C 错在数组没有重写 equals，比的是地址，内容相同也是 false，要用 Arrays.equals。D 正确：插入位置等概率时平均搬 n/2 个，仍是 O(n)。"
    }
  ]
};
