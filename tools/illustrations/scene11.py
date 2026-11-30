#!/usr/bin/env python3
"""第 11 张：二叉搜索树的退化与平衡——同一批键，插入顺序不同，树高可能从 log n 变成 n
（对应第 11 课与“BST 退化”实验室）。"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, INK, PAPER, RED, Scene, burst, check, circle, cross, ground, line, rich, sparkles, sweat, tag,
    text, xiaohei, zigzag,
)

NAME = "11-bst-degenerate"
RED_BG = "#fbeeec"
R = 24.0                                   # 节点半径

# 左：按 1, 2, …, 7 顺序插入得到的长链（每个节点都是前一个的右孩子），从左上斜向右下
CHAIN = [(120.0 + 62.0 * i, 225.0 + 58.0 * i) for i in range(7)]
# 右：同样 7 个键的满二叉树
BALANCED = {
    4: (1070.0, 250.0),
    2: (942.0, 370.0), 6: (1198.0, 370.0),
    1: (878.0, 490.0), 3: (1006.0, 490.0), 5: (1134.0, 490.0), 7: (1262.0, 490.0),
}
BAL_EDGES = [(4, 2), (4, 6), (2, 1), (2, 3), (6, 5), (6, 7)]


def _node(art, lab, cx, cy, v, color):
    art.add(circle(cx, cy, R, fill=PAPER, stroke=color, width=3.6))
    lab.add(text(cx, cy + 26 * 0.36, v, color, 26, code=True))


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    lab = s.layer(rough=False)

    # ---------- 左：长链（坑） ----------
    for (ax, ay), (bx, by) in zip(CHAIN, CHAIN[1:]):
        art.add(line([(ax, ay), (bx, by)], RED, 3.6))
    for i, (cx, cy) in enumerate(CHAIN):
        _node(art, lab, cx, cy, i + 1, RED)
    # 小黑顺着长链滑下来，摔在最底下
    end_x, end_y = CHAIN[-1]
    art.add(ground(end_x - 20, 672, 598))
    for ox, oy in ((0, 0), (30, -20), (60, -40)):
        art.add(line([(end_x + 38 + ox, end_y - 103 + oy), (end_x + 58 + ox, end_y - 84 + oy)], GRAY, 3))
    art.add(xiaohei(end_x + 98, 530, 104, pose="trip", gaze=(0.9, 0.5), mouth="o", flip=True))
    art.add(burst(end_x + 98, 600, RED, size=11, count=7, width=3, start=200, span=140))
    art.add(zigzag(end_x + 150, 470, RED, size=10, count=3))
    art.add(sweat(end_x + 130, 486, size=8))

    # ---------- 右：平衡的树（正确做法） ----------
    for a, b in BAL_EDGES:
        art.add(line([BALANCED[a], BALANCED[b]], BLUE, 3.6))
    for v, (cx, cy) in BALANCED.items():
        _node(art, lab, cx, cy, v, BLUE)
    rx, ry = BALANCED[4]
    hb = 92
    art.add(xiaohei(rx, ry - R - 1 - 0.615 * hb, hb, pose="cheer", gaze=(0.1, -0.8), mouth="smile"))
    art.add(sparkles([(rx - 112, ry - 150), (rx + 72, ry - 156), (rx + 100, ry - 116)], AMBER, 8, 3))

    # 中间的分隔虚线
    art.add(line([(690, 132), (690, 648)], GRAY, 2.4, dashed=True))

    # ---------- 文字 ----------
    lab.add(text(60, 72, "BST 的退化：同样的键，插入顺序不同，树高天差地别", BLUE, 38, anchor="start"))
    art.add(cross(76, 141, 11, RED, 5))
    lab.add(rich(98, 150, [("按 ", "", RED), ("1, 2, 3, 4, 5, 6, 7", "code", RED), (" 顺序插入", "", RED)], 28, anchor="start"))
    art.add(check(750, 141, 13, BLUE, 5))
    lab.add(text(772, 150, "同样的键，保持平衡", BLUE, 28, anchor="start"))

    art.add(tag(462, 246, "高度 = n = 7", RED, 26, fill=RED_BG))
    art.add(tag(462, 304, "查找 O(n)", RED, 26, fill=RED_BG))
    for k, t in enumerate(("新键总比前面的都大", "只能挂在最右下角", "当右孩子 → 成了链")):
        lab.add(text(70, 462 + 34 * k, t, GRAY, 24, anchor="start"))

    art.add(tag(916, 572, "高度 = 3 = log₂ 8", BLUE, 26))
    art.add(tag(1214, 572, "查找 O(log n)", BLUE, 26))
    lab.add(text(762, 620, "① 按 4, 2, 6, 1, 3, 5, 7 的顺序插入，就得到这棵树", GRAY, 24, anchor="start"))
    lab.add(text(762, 652, "② 或者交给 AVL / 红黑树：插入后自动旋转", GRAY, 24, anchor="start"))

    lab.add(rich(688, 702, [
        ("同一批键，插入顺序不同，树高可能从 ", "", INK), ("log n", "code", INK), (" 变成 ", "", INK),
        ("n", "code", RED), (" —— 所以要自平衡（AVL / 红黑树）", "", INK),
    ], 32))
    lab.add(text(688, 742, "AVL：任意节点左右子树高度差 ≤ 1；红黑树：最长路径 ≤ 最短路径 × 2；Java 的 TreeMap / TreeSet 就是红黑树", GRAY, 24))
    return s
