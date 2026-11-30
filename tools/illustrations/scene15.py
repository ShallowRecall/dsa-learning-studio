#!/usr/bin/env python3
"""第 15 张：字典树（Trie）——一个字符一步，查前缀只与前缀长度有关（对应第 15 课与“字典树（Trie）”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, PAPER, Scene, arrow, badge, bubble, check, circle, ground, line, rect, rich,
    tag, text, text_width, xiaohei,
)

NAME = "15-trie"

WORDS = ("java", "javascript", "go", "good")  # 词库
PREFIX = "jav"  # 输入框里的前缀


def _trie(words):
    """用嵌套 dict 建一棵字典树；"end" 标记到这里是一个完整单词。"""
    root = {}
    for w in words:
        node = root
        for ch in w:
            node = node.setdefault(ch, {})
        node["end"] = True
    return root


def _completions(prefix):
    """先走到前缀节点，再收集子树里带结尾标记的单词（与图里画的贴纸对照，保证画对）。"""
    node = _trie(WORDS)
    for ch in prefix:
        node = node[ch]
    out = []

    def walk(n, s):
        if n.get("end"):
            out.append(s)
        for ch in sorted(k for k in n if k != "end"):
            walk(n[ch], s + ch)

    walk(node, prefix)
    return out


COMPLETIONS = _completions(PREFIX)
assert COMPLETIONS == ["java", "javascript"], COMPLETIONS
assert len(PREFIX) == 3

R = 18  # 普通节点半径
ROOT = (530, 210)
PATH = {"j": (630, 210), "a": (730, 210), "v": (830, 210)}  # 前缀 j → a → v：横着走 3 步
SUB = [  # v 下面的子树：a ✓ → s → c → r → i → p → t ✓
    ("a", (830, 280), True), ("s", (830, 332), False), ("c", (830, 384), False), ("r", (830, 436), False),
    ("i", (830, 488), False), ("p", (830, 540), False), ("t", (830, 592), True),
]
GO = [  # 根的另一棵子树：g → o ✓ → o → d ✓（go、good）
    ("g", (530, 290), False), ("o", (530, 340), True), ("o", (530, 390), False), ("d", (530, 440), True),
]
HEI_V = (830, 146)  # 站在 v 上的小黑（身体中心）
HEI_TYPE = (130, 346)  # 在输入框边打字的小黑
HEI_H = 72


def _link(a, ra, b, rb, color=INK, width=3.4, head=0, dashed=False):
    """从 a 的圆边画到 b 的圆边的线 / 箭头。"""
    (x1, y1), (x2, y2) = a, b
    length = math.hypot(x2 - x1, y2 - y1)
    ux, uy = (x2 - x1) / length, (y2 - y1) / length
    return arrow(x1 + ux * (ra + 3), y1 + uy * (ra + 3), x2 - ux * (rb + 4), y2 - uy * (rb + 4), color, width, head=head, dashed=dashed)


def _node(x, y, label, r=R, stroke=INK, color=INK, size=26, code=True):
    return circle(x, y, r, fill=PAPER, stroke=stroke, width=3.6) + text(x, y + size * 0.34, label, color, size, code=code)


def _end_mark(x, y):
    """单词结尾标记：贴在节点右上角的绿色小圆牌 + 白色的勾。"""
    bx, by = x + R * 0.78, y - R * 0.78
    return circle(bx, by, 9.5, fill=GREEN) + check(bx, by, size=4.6, color=PAPER, width=2.6)


def _keyboard(x, y, w, h):
    """一块小键盘：外框 + 3 行按键。"""
    parts = [rect(x, y, w, h, fill="#fafafa", stroke=INK, width=3, rx=8)]
    key_w, gap, rows = 24, 3.5, 3
    key_h = (h - 14 - (rows - 1) * 4) / rows
    for r in range(rows):
        for k in range(8):
            kx = x + 8 + k * (key_w + gap)
            ky = y + 7 + r * (key_h + 4)
            parts.append(rect(kx, ky, key_w, key_h, fill=PAPER, stroke=INK, width=1.6, rx=3))
    return "".join(parts)


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    blue_bg = "#f7faff"

    # ---------- 输入框 ----------
    art.add(rect(80, 178, 300, 64, fill=PAPER, stroke=INK, width=3.6, rx=14))
    art.add(circle(112, 204, 10, fill="none", stroke=INK, width=3) + line([(119, 211), (130, 222)], INK, 3.4))
    art.add(arrow(384, 210, 504, 210, INK, 3.6, head=15))

    # ---------- 字典树 ----------
    # v 下面的子树垫一块淡蓝底，表示“这一截都是补全”
    art.add(rect(830 - 28, 250, 56, 360, fill="#eef4fc", stroke="", width=0, rx=26))
    # 别的分支（灰色，不走过）
    art.add(_link(ROOT, 20, GO[0][1], R, GRAY, 3.2))
    for (_, pa, _), (_, pb, _) in zip(GO, GO[1:]):
        art.add(_link(pa, R, pb, R, GRAY, 3.2))
    # v 下面的子树（黑色细线）
    art.add(_link(PATH["v"], 20, SUB[0][1], R, INK, 3.4))
    for (_, pa, _), (_, pb, _) in zip(SUB, SUB[1:]):
        art.add(_link(pa, R, pb, R, INK, 3.4))
    # 前缀路径：根 → j → a → v（蓝色加粗箭头）
    for a, b, ra, rb in ((ROOT, PATH["j"], 20, 20), (PATH["j"], PATH["a"], 20, 20), (PATH["a"], PATH["v"], 20, 20)):
        art.add(_link(a, ra, b, rb, BLUE, 6.4, head=22))
    # 节点
    art.add(_node(ROOT[0], ROOT[1], "根", r=20, size=22, code=False))
    for ch, (x, y), _end in GO:
        art.add(_node(x, y, ch, size=24))
    for ch, (x, y), _end in SUB:
        art.add(_node(x, y, ch, size=24))
    for ch, (x, y) in PATH.items():
        art.add(circle(x, y, 20, fill=blue_bg, stroke=BLUE, width=4))
    # 单词结尾标记
    for ch, (x, y), end in GO + SUB:
        if end:
            art.add(_end_mark(x, y))

    # 小黑 B：站在 v 上，指着右边的联想结果
    art.add(xiaohei(HEI_V[0], HEI_V[1], HEI_H, pose="point_l", gaze=(0.8, 0.6), mouth="smile", flip=True))
    finger = (HEI_V[0] + 0.745 * HEI_H + 4, HEI_V[1] + 0.12 * HEI_H)  # 指尖
    # 联想结果：从结尾节点引到贴纸
    art.add(arrow(SUB[0][1][0] + R + 4, SUB[0][1][1] + 2, 908, 291, BLUE, 3.2, head=13))
    art.add(arrow(SUB[-1][1][0] + R + 2, SUB[-1][1][1] + 10, 908, 348, BLUE, 3.2, bend=34, dashed=True, head=14))
    # 手指 → “联想结果”的小弯箭头
    art.add(arrow(finger[0] + 2, finger[1] - 2, 938, 222, BLUE, 3.2, bend=-16, head=12))

    # 小黑 A：在输入框下面打字（键盘先画，手压在按键上）
    art.add(_keyboard(150, 350, 230, 56))
    art.add(ground(66, 396, 410, GRAY))
    art.add(xiaohei(HEI_TYPE[0], HEI_TYPE[1], 96, pose="front", gaze=(0.9, -0.9), mouth="smile", flip=True))
    for a, b in (((168, 342), (161, 331)), ((181, 339), (181, 327)), ((194, 342), (201, 332))):
        art.add(line([a, b], INK, 2.4))  # 敲键的小动作线

    # 气泡底
    art.add(bubble(106, 436, 280, 72, "", INK, tail="tl"))
    art.add(bubble(546, 100, 224, 68, "", BLUE, tail="br", fill=blue_bg))
    # 右侧的说明卡
    art.add(rect(930, 396, 400, 142, fill=blue_bg, stroke=BLUE, width=2.8, rx=14))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(rich(60, 72, [("字典树：输入 ", "", BLUE), ("jav", "code", BLUE), ("，只走 3 步就到前缀节点", "", BLUE)], 38, anchor="start"))

    # 输入框
    lab.add(text(80, 166, "输入框", GRAY, 22, anchor="start"))
    lab.add(text(150, 222, "jav", INK, 32, anchor="start", code=True))
    caret_x = 150 + text_width("jav", 32, True) + 6
    art.add(line([(caret_x, 198), (caret_x, 228)], BLUE, 3))
    lab.add(text(446, 246, "从根找起", GRAY, 22))

    # 前缀路径上的三个步数
    for i, mx in enumerate((580, 680, 780), 1):
        lab.add(badge(mx, 210, i, AMBER, r=15, size=22))
    for ch, (x, y) in PATH.items():
        lab.add(text(x, y + 9, ch, BLUE, 26, code=True))

    # 别的分支
    for label, (_, (x, y), _end) in zip(("go", "good"), (GO[1], GO[3])):
        lab.add(tag(x - R - 14 - (text_width(label, 22, True) + 24) / 2, y, label, GRAY, 22, fill="#f5f5f5"))
    lab.add(rich(572, 492, [("别的分支：开头不是 ", "", GRAY), ("j", "code", GRAY), ("，不用走", "", GRAY)], 22))

    # 子树
    for ch, (x, y), _end in GO + SUB:
        lab.add(text(x, y + 8, ch, INK, 24, code=True))
    lab.add(text(830, 644, "下面是 v 的子树", BLUE, 22))  # 不以单个字母 v 开头：缩小时像 ✓，会和右边的图例混淆

    # 联想结果
    lab.add(text(905, 256, "联想结果", BLUE, 26, anchor="start"))
    lab.add(tag(914 + (text_width("java", 26, True) + 24) / 2, 292, "java", BLUE, 26))
    lab.add(tag(914 + (text_width("javascript", 26, True) + 24) / 2, 346, "javascript", BLUE, 26))
    # 说明卡
    lab.add(rich(950, 434, [("查前缀：", "", BLUE), ("O(前缀长度)", "code", BLUE)], 26, anchor="start"))
    lab.add(text(950, 476, "与词库大小无关", BLUE, 26, anchor="start"))
    lab.add(text(950, 514, "词库再大，也只走这 3 步", GRAY, 22, anchor="start"))
    # 结尾标记的图例（说明卡下面）
    art.add(check(938, 593, size=9, color=GREEN, width=4))
    lab.add(text(956, 600, "= 到这里是一个完整单词", GRAY, 22, anchor="start"))
    # 公共前缀只存一份
    lab.add(text(80, 566, "公共前缀只存一份", INK, 24, anchor="start"))
    lab.add(rich(80, 600, [("java", "code", GRAY), (" 和 ", "", GRAY), ("javascript", "code", GRAY), (" 共用 ", "", GRAY), ("j → a → v → a", "code", GRAY)], 22, anchor="start"))
    lab.add(rich(80, 632, [("go", "code", GRAY), (" 和 ", "", GRAY), ("good", "code", GRAY), (" 共用 ", "", GRAY), ("g → o", "code", GRAY)], 22, anchor="start"))

    # 气泡里的字
    lab.add(rich(246, 479, [("输入 ", "", INK), ("jav", "code", INK), ("，看它联想什么", "", INK)], 22))
    lab.add(rich(658, 144, [("走 ", "", BLUE), ("3", "code", BLUE), (" 步就到前缀 ", "", BLUE), ("jav", "code", BLUE)], 22))

    # 底部结论
    lab.add(rich(688, 702, [
        ("字典树", "code", BLUE), ("：一个字符一步；查前缀只与前缀长度有关，所以", "", INK), ("输入框联想特别快", "", BLUE),
    ], 32))
    lab.add(rich(688, 742, [
        ("词库里有 ", "", GRAY), ("java", "code", GRAY), ("、", "", GRAY), ("javascript", "code", GRAY), ("、", "", GRAY),
        ("go", "code", GRAY), ("、", "", GRAY), ("good", "code", GRAY),
        ("：词库再大，找前缀也只走 3 步；收集补全再遍历下面的子树", "", GRAY),
    ], 24))
    return s
