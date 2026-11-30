// 第 15 课的对照台与小测数据片段。由 scripts/build_curriculum.mjs 合并进 curriculum_data.js，不要手改合并产物。
// 片段里的代码用模板字符串书写：内部的反引号写成 \`，${ 写成 \${，反斜杠写成 \\。
window.__CURRICULUM_FRAGMENT__ = {
  lesson: "15",
  compare: {
    id: "trie",
    title: "15. 字典树的插入与前缀查询",
    takeaway:
      "字典树的本质是“用路径存前缀”：插入与查询都只走串长那么多个节点，与单词个数无关。六种语言的标准库都没有现成的字典树，差别只在孩子怎么存：定长数组下标直达、适合小字符集；映射（HashMap、dict、map）适合任意字符。",
    snippets: {
      java: `static class Trie {
    static class Node {
        Node[] children = new Node[26]; // 下标 = 字符 - 'a'，只支持小写字母
        boolean isEnd;                   // 到这里是一个完整单词
    }
    private final Node root = new Node();

    public void insert(String word) {    // 时间 O(单词长度)
        Node cur = root;
        for (char c : word.toCharArray()) {
            if (cur.children[c - 'a'] == null) cur.children[c - 'a'] = new Node();
            cur = cur.children[c - 'a'];
        }
        cur.isEnd = true;
    }
    public boolean startsWith(String prefix) { // 只要求走得通，不要求是完整单词
        Node cur = root;
        for (char c : prefix.toCharArray()) {
            cur = cur.children[c - 'a'];
            if (cur == null) return false;
        }
        return true;
    }
}`,
      go: `type trieNode struct {
	children [26]*trieNode // 没有 class：节点就是 struct，孩子是长度 26 的指针数组
	isEnd    bool
}
type Trie struct{ root trieNode }

func (t *Trie) Insert(word string) {
	cur := &t.root
	for i := 0; i < len(word); i++ {
		if cur.children[word[i]-'a'] == nil { // s[i] 取到的是字节
			cur.children[word[i]-'a'] = &trieNode{}
		}
		cur = cur.children[word[i]-'a']
	}
	cur.isEnd = true
}
func (t *Trie) StartsWith(prefix string) bool { // 只要走得通
	cur := &t.root
	for i := 0; i < len(prefix); i++ {
		if cur = cur.children[prefix[i]-'a']; cur == nil {
			return false
		}
	}
	return true
}`,
      kotlin: `class TrieNode {
    val children = arrayOfNulls<TrieNode>(26) // 下标 = 字符 - 'a'；null 表示没有这个孩子
    var isEnd = false
}

class Trie {
    private val root = TrieNode()

    fun insert(word: String) { // 时间 O(单词长度)
        var cur = root
        for (c in word) {
            val i = c - 'a'
            cur = cur.children[i] ?: TrieNode().also { cur.children[i] = it } // 没有就新建
        }
        cur.isEnd = true
    }

    fun startsWith(prefix: String): Boolean {
        var cur: TrieNode? = root
        for (c in prefix) cur = cur?.children?.get(c - 'a') // 中途为 null 就一直是 null
        return cur != null
    }
}`,
      python: `# Python：dict 层层嵌套最省事，也不限字符集；用特殊键 "#" 标记“到这里是一个完整单词”
def trie_insert(node: dict, word: str) -> None:  # 时间 O(单词长度)
    for c in word:
        node = node.setdefault(c, {})  # 没有这个孩子就建一个空 dict
    node["#"] = True


def trie_starts_with(node: dict, prefix: str) -> bool:
    for c in prefix:
        if c not in node:  # 中途没有路
            return False
        node = node[c]
    return True`,
      cpp: `struct TrieNode {
    std::array<TrieNode*, 26> children{}; // {} 把 26 个指针都初始化为 nullptr
    bool isEnd = false;
};

struct Trie {
    TrieNode root;

    void insert(const string& word) { // 时间 O(单词长度)
        TrieNode* cur = &root;
        for (char c : word) {
            int i = c - 'a';
            if (cur->children[i] == nullptr) cur->children[i] = new TrieNode();
            cur = cur->children[i];
        }
        cur->isEnd = true;
    }
    bool startsWith(const string& prefix) const {
        const TrieNode* cur = &root;
        for (char c : prefix) {
            cur = cur->children[c - 'a'];
            if (cur == nullptr) return false; // 中途没有路
        }
        return true;
    }
};`,
      js: `// JS：用普通对象存孩子，键是字符；Object.create(null) 得到不带原型属性的对象
function trieInsert(root, word) { // 时间 O(单词长度)
  let cur = root;
  for (const ch of word) { // for...of 按码点迭代，中文也安全
    if (!cur.children[ch]) {
      cur.children[ch] = { children: Object.create(null), isEnd: false };
    }
    cur = cur.children[ch];
  }
  cur.isEnd = true;
}

function trieStartsWith(root, prefix) {
  let cur = root;
  for (const ch of prefix) {
    cur = cur.children[ch];
    if (!cur) return false; // 中途没有路
  }
  return true;
}`
    }
  },
  quizzes: [
    {
      q: "下面代码的输出是？（Trie 是本课的数组版字典树，只有 insert 时会打上结尾标记）",
      code: `Trie trie = new Trie();
trie.insert("apple");
trie.insert("app");
System.out.println(trie.search("app") + " " + trie.search("appl") + " " + trie.startsWith("appl"));`,
      options: ["true true true", "false false true", "true false true", "true false false"],
      answer: 2,
      explain:
        "app 被插入过，search 返回 true。appl 只是 apple 的前缀：节点走得通，但上面没有结尾标记，所以 search 返回 false；startsWith 只要求走得通，返回 true。把“走得通”当成“是单词”会误选第一项；把 startsWith 也当成要有结尾标记会误选最后一项。"
    },
    {
      q: "模式串 abab 的 next 数组是？（约定：next[i] 是 pattern[0..i] 的最长相等前后缀长度，next[0] = 0）",
      code: "",
      options: ["[0, 1, 2, 3]", "[0, 0, 1, 2]", "[-1, 0, 0, 1]", "[0, 0, 0, 2]"],
      answer: 1,
      explain:
        "逐位看：a 没有真前后缀，记 0；ab 的前缀 a 不等于后缀 b，记 0；aba 的前后缀都是 a，记 1；abab 最长的相等前后缀是 ab，记 2。第三项是另一种教材口径：把 next 整体右移一位、next[0] 记成 -1，表示失配后 j 退到哪里；两种口径都行，但和本课的 j = next[j - 1] 不通用，混用会算错。"
    }
  ]
};
