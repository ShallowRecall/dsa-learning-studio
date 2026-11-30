// 第 18 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "18",
  compare: {
    id: "capstone",
    title: "18. LRU 缓存",
    takeaway:
      "LRU 在哪里都是“哈希表 + 双向链表”：Java / Kotlin 可以直接继承 LinkedHashMap 的访问顺序，Python 有 OrderedDict，C++ 用 list + unordered_map，Go 用 map + container/list，JS 靠 Map 的插入顺序。",
    snippets: {
      java: `// 继承 LinkedHashMap 并开启“访问顺序”：get / put 都会把键移到尾部（最近使用），头部就是最久未用的
static class LruCache<K, V> extends java.util.LinkedHashMap<K, V> {
    private final int capacity;

    LruCache(int capacity) {
        super(16, 0.75f, true); // 第三个参数 true = 按访问顺序迭代
        this.capacity = capacity;
    }

    @Override
    protected boolean removeEldestEntry(java.util.Map.Entry<K, V> eldest) {
        return size() > capacity; // 返回 true 时自动淘汰最久未使用的那个
    }
}`,
      go: `type entry struct {
    key   int
    value string
}

// list 是双向链表（队首 = 最久未使用），keys 把 key 映射到链表中的元素
type LruCache struct {
    capacity int
    keys     map[int]*list.Element
    order    *list.List
}

func NewLruCache(capacity int) *LruCache {
    return &LruCache{capacity: capacity, keys: make(map[int]*list.Element), order: list.New()}
}

func (c *LruCache) Get(key int) (string, bool) {
    elem, ok := c.keys[key]
    if !ok {
        return "", false
    }
    c.order.MoveToBack(elem) // 标记为最近使用
    return elem.Value.(*entry).value, true
}

func (c *LruCache) Put(key int, value string) {
    if elem, ok := c.keys[key]; ok {
        elem.Value.(*entry).value = value
        c.order.MoveToBack(elem)
        return
    }
    c.keys[key] = c.order.PushBack(&entry{key, value})
    if len(c.keys) > c.capacity {
        oldest := c.order.Front()
        c.order.Remove(oldest)
        delete(c.keys, oldest.Value.(*entry).key)
    }
}`,
      kotlin: `// 与 Java 同理：LinkedHashMap(accessOrder = true) + removeEldestEntry
class LruCache<K, V>(private val capacity: Int) : LinkedHashMap<K, V>(16, 0.75f, true) {
    // 第三个参数 accessOrder = true：按访问顺序迭代，最近使用的在尾部
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean = size > capacity
}`,
      python: `from collections import OrderedDict

class LruCache:
    def __init__(self, capacity: int):
        self.capacity = capacity
        self.data = OrderedDict()  # 内部就是双向链表 + 哈希表

    def get(self, key, default=None):
        if key not in self.data:
            return default
        self.data.move_to_end(key)  # 标记为最近使用
        return self.data[key]

    def put(self, key, value):
        self.data[key] = value
        self.data.move_to_end(key)
        if len(self.data) > self.capacity:
            self.data.popitem(last=False)  # 淘汰链表头：最久未使用的`,
      cpp: `// list 是双向链表（队首 = 最久未使用）；unordered_map 把键映射到链表中的位置
class LruCache {
    int capacity;
    list<pair<int, string>> order;                       // {key, value}
    unordered_map<int, list<pair<int, string>>::iterator> pos;

    void touch(list<pair<int, string>>::iterator it) {
        order.splice(order.end(), order, it);  // 把元素搬到链表尾（最近使用），迭代器仍然有效
    }

public:
    explicit LruCache(int capacity) : capacity(capacity) {}

    string* get(int key) {
        auto it = pos.find(key);
        if (it == pos.end()) return nullptr;  // 用空指针表示“不存在”
        touch(it->second);
        return &it->second->second;
    }

    void put(int key, const string& value) {
        auto it = pos.find(key);
        if (it != pos.end()) {
            it->second->second = value;
            touch(it->second);
            return;
        }
        order.emplace_back(key, value);
        pos[key] = prev(order.end());
        if (static_cast<int>(pos.size()) > capacity) {
            pos.erase(order.front().first);  // 淘汰最久未使用的
            order.pop_front();
        }
    }
};`,
      js: `class LruCache {
  constructor(capacity) {
    this.capacity = capacity;
    this.map = new Map(); // Map 的迭代顺序就是插入顺序：队首是最久未使用
  }

  get(key) {
    if (!this.map.has(key)) return undefined;
    const value = this.map.get(key);
    this.map.delete(key); // 先删再插 = 移到队尾（最近使用）
    this.map.set(key, value);
    return value;
  }

  put(key, value) {
    if (this.map.has(key)) this.map.delete(key);
    this.map.set(key, value);
    if (this.map.size > this.capacity) {
      this.map.delete(this.map.keys().next().value); // 淘汰队首
    }
  }
}`
    }
  },
  quizzes: [
    {
      q: "容量为 2 的 LRU 缓存依次执行下面的操作，最后一行输出什么？",
      code: `LRUCache cache = new LRUCache(2);
cache.put(1, "a");
cache.put(2, "b");
cache.get(1);
cache.put(3, "c");
System.out.println(cache.get(2));`,
      options: ["输出 b", "输出 null", "输出 c", "抛出异常"],
      answer: 1,
      explain:
        "get(1) 让 1 变成“最近使用”，于是最久未使用的是 2。put(3) 时容量已满，淘汰的就是 2，所以最后 get(2) 得到 null。如果 LRU 淘汰的是 1，说明忘了在 get 时把节点移到“最近使用”一端。"
    },
    {
      q: "统计了 100 万个不同单词的搜索次数，要实时给出前 10 名，下面哪种做法最合适？",
      code: "",
      options: [
        "每次都把 100 万个单词完整排序，取前 10：O(n log n)",
        "把所有单词放进一个 TreeSet，每次取前 10 个",
        "维护一个大小为 10 的最小堆，遍历一遍哈希表：O(n log 10)",
        "用长度为 100 万的数组做计数排序"
      ],
      answer: 2,
      explain:
        "只关心前 k 名时不需要全排序。大小为 k 的最小堆的堆顶是“榜上最不该留的”，新单词只有比它强才进堆，每个元素最多调整 log k 次，总代价 O(n log k)，而且堆只占 O(k) 空间。"
    }
  ]
};
