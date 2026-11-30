// 第 08 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "08",
  compare: {
    id: "sorting",
    title: "08. 自定义比较器排序",
    takeaway:
      "六种语言都自带 O(n log n) 的排序，差别在“怎么告诉它按什么排”：Java 用 Comparator 对象，Go / C++ / JS 用返回负数、0、正数的三路比较函数，Kotlin / Python 用 key。",
    snippets: {
      java: `record Student(String name, int score) {}

// Comparator 可以链式拼接：先按分数降序，同分再按名字升序；对象数组的排序是稳定的 TimSort
static void sortByScore(Student[] students) {
    java.util.Arrays.sort(students,
            java.util.Comparator.comparingInt(Student::score).reversed()
                    .thenComparing(Student::name));
}`,
      go: `type Student struct {
    Name  string
    Score int
}

// SortFunc 的比较函数返回负数 / 0 / 正数；slices.Sort 用的是 pdqsort
func sortByScore(students []Student) {
    slices.SortFunc(students, func(a, b Student) int {
        if a.Score != b.Score {
            return b.Score - a.Score // 分数降序
        }
        return strings.Compare(a.Name, b.Name) // 同分按名字升序
    })
}`,
      kotlin: `data class Student(val name: String, val score: Int)

// 比较器同样可以链式拼接，语义与 Java 的 Comparator 一致
fun sortByScore(students: MutableList<Student>) {
    students.sortWith(
        compareByDescending<Student> { it.score }.thenBy { it.name }
    )
}`,
      python: `from dataclasses import dataclass

@dataclass
class Student:
    name: str
    score: int

def sort_by_score(students: list[Student]) -> None:
    # 只给 key（从小到大排），所以分数取负号实现降序；元组会依次比较每一项
    students.sort(key=lambda s: (-s.score, s.name))`,
      cpp: `struct Student {
    string name;
    int score;
};

// std::sort 不稳定；需要稳定就换成 std::stable_sort
void sortByScore(vector<Student>& students) {
    sort(students.begin(), students.end(), [](const Student& a, const Student& b) {
        if (a.score != b.score) return a.score > b.score;  // 分数降序
        return a.name < b.name;                            // 同分按名字升序
    });
}`,
      js: `function sortByScore(students) {
  students.sort((a, b) => {
    if (a.score !== b.score) return b.score - a.score; // 分数降序
    // 同分按名字的码点升序（不用 localeCompare：它按当地语言规则排，与其他语言不一致）
    return a.name < b.name ? -1 : a.name > b.name ? 1 : 0;
  });
  // ES2019 起 sort 保证稳定；不传比较函数时会先转成字符串再比较
}`
    }
  },
  quizzes: [
    {
      q: "用“固定取区间末尾为基准”的快速排序（Lomuto 分区）排一个已经升序的 8 元素数组，比较次数是多少？",
      code: `int[] a = {1, 2, 3, 4, 5, 6, 7, 8};
quickSortLastPivot(a); // 每次分区：a[j] < a[hi] 就算一次比较`,
      options: ["约 n log₂ n = 24 次", "n(n−1)/2 = 28 次", "n − 1 = 7 次", "n² = 64 次"],
      answer: 1,
      explain:
        "已有序时末尾元素总是区间最大值，分区后基准的左边是剩下的 n−1 个元素、右边为空：每次只切下 1 个。第 1 轮比较 7 次、第 2 轮 6 次……总共 7 + 6 + … + 1 = 28 次，退化成 O(n²)。"
    },
    {
      q: "关于排序算法的稳定性，下面哪种说法是正确的？",
      code: "",
      options: [
        "快速排序平均很快，所以它是稳定的",
        "Java 的 Arrays.sort(int[]) 是稳定的",
        "排序后相等元素的相对顺序不变就叫稳定；多关键字排序会依赖它",
        "归并排序需要 O(n) 额外空间，所以它不稳定"
      ],
      answer: 2,
      explain:
        "稳定性与快慢、空间都无关，只看相等元素会不会换位。快速排序、堆排序、选择排序不稳定；归并排序、插入排序稳定。Arrays.sort 对基本类型用双轴快排（不稳定），对对象数组才用稳定的 TimSort。"
    }
  ]
};
