#!/usr/bin/env python3
"""第 3 张：反转链表——prev / curr / next 三个指针走一遍，每个箭头掉个头（对应第 03 课与“链表反转”实验室）。"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, PAPER, Scene, arrow, cross, ground, line, rect, rich, tag, text, text_width, xiaohei,
)

NAME = "03-linked-list-reverse"

NODE_W, NODE_H = 80.0, 52.0
NODE_X = (290.0, 440.0, 590.0, 740.0)  # 四个节点的左边缘（两排对齐：节点没动，动的只是指针）
TOP_Y, BOT_Y = 172.0, 442.0  # 上排 / 下排节点的顶边
GAP = 10.0  # 箭头与节点之间的留白
PTR_FILL = "#fdf3e3"


def _node(x: float, y: float, value: object) -> str:
    """链表节点：圆角方格 + 值。"""
    return rect(x, y, NODE_W, NODE_H, fill=PAPER, stroke=INK, width=3.4, rx=8) + text(x + NODE_W / 2, y + NODE_H / 2 + 11, value, INK, 30, code=True)


def _link(i: int, cy: float, rightward: bool, color: str = INK, width: float = 4) -> str:
    """第 i 个节点与第 i + 1 个节点之间的箭头。"""
    left, right = NODE_X[i] + NODE_W + GAP, NODE_X[i + 1] - GAP
    return arrow(left, cy, right, cy, color, width) if rightward else arrow(right, cy, left, cy, color, width)


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    top_cy, bot_cy = TOP_Y + NODE_H / 2, BOT_Y + NODE_H / 2

    # ---------- 上排：反转前 ----------
    for i in range(4):
        art.add(_node(NODE_X[i], TOP_Y, i + 1))
        if i < 3:
            art.add(_link(i, top_cy, rightward=True))
    head_w = text_width("head", 26, True) + 24
    art.add(tag(200, top_cy, "head", BLUE, 26))
    art.add(arrow(200 + head_w / 2 + 6, top_cy, NODE_X[0] - GAP, top_cy, INK, 4))
    art.add(arrow(NODE_X[3] + NODE_W + GAP, top_cy, 864, top_cy, INK, 4))

    # ---------- 下排：反转后 ----------
    for i in range(4):
        art.add(_node(NODE_X[i], BOT_Y, i + 1))
        if i < 3:
            if i == 1:  # [3] → [2]：curr.next = prev 刚刚掉过头的那根箭头
                art.add(_link(i, bot_cy, rightward=False, color=BLUE, width=5.4))
            else:
                art.add(_link(i, bot_cy, rightward=False))
    art.add(arrow(NODE_X[0] - GAP, bot_cy, 248, bot_cy, INK, 4))
    art.add(arrow(860, bot_cy, NODE_X[3] + NODE_W + GAP, bot_cy, INK, 4))
    art.add(tag(912, bot_cy, "head", BLUE, 26))
    # [3] 原来的 next 指向 [4]，改掉之后就没了
    old_from, old_to = NODE_X[2] + NODE_W / 2, NODE_X[3] + NODE_W / 2
    art.add(arrow(old_from, BOT_Y + NODE_H + 6, old_to, BOT_Y + NODE_H + 6, GRAY, 3, bend=40, dashed=True, head=13))
    art.add(cross((old_from + old_to) / 2, BOT_Y + NODE_H + 26, size=12))

    # ---------- 中间：三个指针贴纸，指向下排相邻的三个节点 ----------
    for i in (1, 2, 3):
        px = NODE_X[i] + NODE_W / 2
        art.add(arrow(px, 374, px, BOT_Y - 6, AMBER, 4))

    # ---------- 小黑：掉头，沿着反转后的箭头往回走 ----------
    art.add(ground(1000, 1230, 645))
    art.add(xiaohei(1100, 574, 112, pose="point_l", gaze=(-0.9, 0.1), mouth="flat"))
    art.add(arrow(1170, 512, 1092, 512, BLUE, 4, bend=24))
    for my in (542, 564, 586):
        art.add(line([(1152, my), (1180, my)], GRAY, 3))

    # ---------- 代码卡片 ----------
    art.add(rect(960, 150, 370, 240, fill="#f7faff", stroke=BLUE, width=2.6, rx=12))
    art.add(rect(976, 249, 338, 46, fill="#dce8f8", stroke="", width=0, rx=8))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "反转链表：让每个箭头掉个头", BLUE, 38, anchor="start"))

    lab.add(text(60, top_cy + 9, "反转前", GRAY, 26, anchor="start"))
    lab.add(text(904, top_cy + 9, "null", INK, 26, code=True))

    lab.add(text(60, bot_cy + 9, "反转后", GRAY, 26, anchor="start"))
    lab.add(text(206, bot_cy + 9, "null", INK, 26, code=True))

    lab.add(rich(290, 306, [("每一轮：", "", INK), ("prev", "code", AMBER), ("、", "", INK), ("curr", "code", AMBER), ("、", "", INK),
                            ("next", "code", AMBER), (" 总在相邻的三个节点上", "", INK)], 24, anchor="start"))
    for i, name in ((1, "prev"), (2, "curr"), (3, "next")):
        lab.add(tag(NODE_X[i] + NODE_W / 2, 352, name, AMBER, 26, fill=PTR_FILL))

    lab.add(text(481, 534, "现在 3 → 2", BLUE, 22))
    lab.add(text(705, 568, "原来 3 → 4", GRAY, 22))

    lab.add(text(990, 189, "每一轮做 4 步", INK, 24, anchor="start"))
    lab.add(rich(990, 233, [("① ", "", INK), ("next = curr.next", "code", INK)], 24, anchor="start"))
    lab.add(rich(990, 281, [("② ", "", BLUE), ("curr.next = prev", "code", BLUE)], 26, anchor="start"))
    lab.add(rich(990, 325, [("③ ", "", INK), ("prev = curr", "code", INK)], 24, anchor="start"))
    lab.add(rich(990, 365, [("④ ", "", INK), ("curr = next", "code", INK)], 24, anchor="start"))
    lab.add(rich(988, 430, [("② 让 ", "", BLUE), ("curr", "code", BLUE), (" 的箭头掉头：", "", BLUE)], 24, anchor="start"))
    lab.add(rich(988, 462, [("原来指向 ", "", BLUE), ("next", "code", BLUE), ("，改指 ", "", BLUE), ("prev", "code", BLUE)], 24, anchor="start"))

    lab.add(rich(688, 700, [("反转链表：", "", INK), ("prev", "code", AMBER), ("、", "", INK), ("curr", "code", AMBER), ("、", "", INK),
                            ("next", "code", AMBER), (" 三个指针从头走到尾，", "", INK), ("O(n)", "code", BLUE), (" 时间、", "", INK),
                            ("O(1)", "code", GREEN), (" 额外空间", "", INK)], 30))
    lab.add(rich(688, 742, [("坑：先改 ", "", GRAY), ("curr.next", "code", GRAY), (" 再去存 ", "", GRAY), ("next", "code", GRAY),
                            ("，后面的节点就再也找不回来了 → 必须先存 ", "", GRAY), ("next", "code", GRAY)], 24))
    return s
