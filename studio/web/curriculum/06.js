// 第 06 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "06",
  compare: {
    id: "hash",
    title: "06. 哈希表：增删查改与遍历",
    takeaway:
      "各语言的哈希表都是“键经哈希函数换算成下标”，平均 O(1)。键必须可哈希且不可变：Java 靠 hashCode 与 equals，Go 要求可比较，Python 要求可哈希。需要有序遍历时别指望默认的哈希表。",
    snippets: {
      java: `// Java：HashMap 的键必须正确实现 hashCode 与 equals；遍历顺序不保证
static void mapDemo() {
    Map<String, Integer> map = new HashMap<>();
    map.put("apple", 3); // 插入；键已存在则是更新
    map.put("banana", 5);
    Integer count = map.get("apple"); // 查找；键不存在返回 null
    boolean hasPear = map.containsKey("pear"); // 值可以为 null，判断键是否存在别用 get
    map.remove("banana"); // 删除
    for (Map.Entry<String, Integer> e : map.entrySet()) { // 遍历
        System.out.println(e.getKey() + "=" + e.getValue());
    }
    System.out.println(count + " " + hasPear); // 3 false
}`,
      go: `// Go：map 的键必须可比较；遍历顺序是故意打乱的，每次都可能不同
func mapDemo() {
	m := make(map[string]int) // 创建；零值的 map 只能读，写入前必须先 make
	m["apple"] = 3            // 插入；键已存在则是更新
	m["banana"] = 5
	count, ok := m["apple"] // 查找用“逗号 ok”：第二个返回值表示键是否存在
	hasPear := false
	if _, found := m["pear"]; found { // 不需要值时用空标识符
		hasPear = true
	}
	delete(m, "banana")         // 删除
	for key, value := range m { // 遍历
		fmt.Println(key, value)
	}
	fmt.Println(count, ok, hasPear) // 3 true false
}`,
      kotlin: `// Kotlin：mutableMapOf 底层是 LinkedHashMap，遍历保持插入顺序；用 [] 运算符代替 get 与 put
fun mapDemo() {
    val map = mutableMapOf("apple" to 3) // 创建并插入
    map["banana"] = 5 // 插入；键已存在则是更新
    val count = map["apple"] // 查找：返回可空类型 Int?，键不存在时为 null
    val hasPear = map.containsKey("pear")
    map.remove("banana") // 删除
    for ((key, value) in map) { // 遍历
        println("\$key=\$value")
    }
    println("\$count \$hasPear") // 3 false
}`,
      python: `# Python：dict 保持插入顺序；用 in 判断键是否存在，直接用 [] 取不存在的键会抛 KeyError
def map_demo():
    m = {"apple": 3}          # 创建
    m["banana"] = 5           # 插入；键已存在则是更新
    count = m.get("apple")    # 查找；键不存在时返回 None（不会抛异常）
    has_pear = "pear" in m    # 判断键是否存在
    m.pop("banana")           # 删除
    for key, value in m.items():   # 遍历
        print(key, value)
    print(count, has_pear)    # 3 False`,
      cpp: `// C++：unordered_map 是哈希表（遍历无序），map 是红黑树（按键有序）；operator[] 会插入不存在的键
void mapDemo() {
    std::unordered_map<std::string, int> m; // 创建
    m["apple"] = 3;                          // 插入；键已存在则是更新
    m["banana"] = 5;
    auto it = m.find("apple");               // 查找：返回迭代器，找不到时等于 end()
    int count = it != m.end() ? it->second : 0;
    bool hasPear = m.count("pear") > 0;      // 判断键是否存在
    m.erase("banana");                       // 删除
    for (const auto& [key, value] : m) {     // 遍历（C++17 结构化绑定）
        std::cout << key << ' ' << value << "\\n";
    }
    std::cout << count << ' ' << hasPear << "\\n"; // 3 0
}`,
      js: `// JS：Map 可以用任意值作键，并保持插入顺序；普通对象 {} 的键只能是字符串或 Symbol
function mapDemo() {
  const map = new Map();          // 创建
  map.set("apple", 3);            // 插入；键已存在则是更新
  map.set("banana", 5);
  const count = map.get("apple"); // 查找；键不存在时返回 undefined
  const hasPear = map.has("pear");
  map.delete("banana");           // 删除
  for (const [key, value] of map) {   // 遍历
    console.log(key, value);
  }
  console.log(count, hasPear);    // 3 false
}`
    }
  },
  quizzes: [
    {
      q: "下面这段代码的输出是？",
      code: `Map<String, Integer> map = new HashMap<>();
map.put("a", 1);
map.put("b", 2);
map.put("a", 3);
map.remove("b");
map.put("c", map.getOrDefault("a", 0) + 1);
System.out.println(map.size() + " " + map.get("a") + " " + map.get("b") + " " + map.get("c"));`,
      options: ["2 3 null 4", "3 3 null 4", "2 1 null 3", "2 3 0 4"],
      answer: 0,
      explain:
        "键已存在时 put 是更新而不是新增，所以第二次 put(\"a\", 3) 之后仍然只有两个键；remove 掉 b 之后只剩 a；getOrDefault(\"a\", 0) 取到 3，加 1 后存入 c，size 又变回 2。get(\"b\") 对不存在的键返回 null。B 错在把更新当成了新增；C 错在以为 put 不会覆盖旧值；D 错在 get 对不存在的键返回的是 null 而不是 0。"
    },
    {
      q: "Point 类只重写了 equals、没有重写 hashCode。执行 map.put(new Point(1, 2), \"A\") 之后，map.get(new Point(1, 2)) 返回 null。原因是什么？",
      code: "",
      options: [
        "应该返回 A：两个 Point 的 equals 为 true，HashMap 就认得出它们是同一个键",
        "因为它们是两个不同的对象，HashMap 一律按引用比较键",
        "因为没有重写 hashCode，两个对象的哈希值不同，HashMap 按哈希值定位后直接判定不存在，根本不会调用 equals",
        "因为 HashMap 不允许自定义类的对象作键"
      ],
      answer: 2,
      explain:
        "HashMap 先用 hashCode 定位桶、再比较哈希值，最后才用 equals 兜底。没有重写 hashCode 时用的是与对象身份相关的默认值，两个新对象哈希值不同，查找在这一步就失败了。B 错在重写了 equals 的类完全可以作键，前提是同时重写 hashCode；A、D 把因果关系弄反了。正确做法是让 equals 相等的对象具有相同的 hashCode，或者直接用 record。"
    }
  ]
};
