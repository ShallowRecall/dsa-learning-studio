#!/usr/bin/env python3
"""第 18 张：LRU 缓存——哈希表负责找到，双向链表负责排序（对应第 18 课与“LRU 缓存”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, INK, PAPER, Scene, arrow, bin, bubble, ground, line, rect, rich, tag, text,
    text_width, xiaohei,
)

NAME = "18-lru"


class _LRU:
    """最简单的 LRU：按“最近使用”排在最后；用它把图里的状态跑一遍，保证画的是对的。"""

    def __init__(self, cap):
        self.cap, self.order, self.map = cap, [], {}

    def put(self, k, v):
        self.map[k] = v
        if k in self.order:
            self.order.remove(k)
        self.order.append(k)
        if len(self.order) > self.cap:
            old = self.order.pop(0)
            del self.map[old]
            return old
        return None

    def get(self, k):
        if k in self.map:
            self.order.remove(k)
            self.order.append(k)
            return self.map[k]
        return None


_c = _LRU(3)
_c.put(1, "a"), _c.put(2, "b"), _c.put(3, "c")
BEFORE = list(_c.order)  # 放入 1、2、3 之后的顺序
assert _c.get(1) == "a"
NOW = list(_c.order)  # get(1) 命中之后的顺序：图里画的就是这一刻
EVICTED = _c.put(4, "d")
assert BEFORE == [1, 2, 3] and NOW == [2, 3, 1] and EVICTED == 2 and _c.order == [3, 1, 4], (BEFORE, NOW, EVICTED)
VALUE = {1: "a", 2: "b", 3: "c"}

NW, NH = 132.0, 70.0  # 链表节点的宽、高
NODE_X = {2: 534.0, 3: 710.0, 1: 886.0}  # 三个节点各自的左边缘
LIST_Y = 365.0  # 链表的上边缘
HEAD_X, HEAD_W, TAIL_X = 402.0, 88.0, 1062.0
TABLE_X, KEY_W, VAL_W = 500.0, 56.0, 184.0  # 哈希表：左边缘 / key 列宽 / 指向列宽
ROW_Y = (140.0, 188.0, 236.0)  # 第 1~3 行的上边缘（行高 40）
ROW_H = 40.0
STAMP = (1000.0, 352.0, -8.0)  # “最近使用”印章的中心与倾角
HEI_STAMP = (918.0, LIST_Y - 0.615 * 96)  # 盖章的小黑：站在节点 1 上
HEI_BIN = (490.0, 608.0 - 0.615 * 100)  # 扔节点的小黑：站在垃圾桶旁


def _node(x, key, value, stroke=INK, color=INK, fill=PAPER, dash=""):
    """链表节点：左半格 key，右半格 value。"""
    return (
        rect(x, LIST_Y, NW, NH, fill=fill, stroke=stroke, width=3.6, dash=dash)
        + line([(x + NW * 0.42, LIST_Y), (x + NW * 0.42, LIST_Y + NH)], stroke, 2.4)
        + text(x + NW * 0.21, LIST_Y + NH / 2 + 9, key, color, 28, code=True)
        + text(x + NW * 0.71, LIST_Y + NH / 2 + 9, value, color, 28, code=True)
    )


def _sentinel(x, label, w):
    """哨兵 head / tail：浅灰的方格，不存数据。"""
    return rect(x, LIST_Y, w, NH, fill="#f5f5f5", stroke=INK, width=3.2, rx=6) + text(
        x + w / 2, LIST_Y + NH / 2 + 9, label, GRAY, 26, code=True
    )


def _both_ways(x1, x2, y, color=BLUE, width=3):
    """双向链：上一根向右，下一根向左。"""
    return arrow(x1, y - 8, x2, y - 8, color, width, head=12) + arrow(x2, y + 8, x1, y + 8, color, width, head=12)


def _rot_rect(cx, cy, w, h, deg):
    """绕中心旋转 deg 度的矩形的四个角。"""
    a = math.radians(deg)
    return [(cx + dx * math.cos(a) - dy * math.sin(a), cy + dx * math.sin(a) + dy * math.cos(a)) for dx, dy in ((-w / 2, -h / 2), (w / 2, -h / 2), (w / 2, h / 2), (-w / 2, h / 2))]


def _poly(pts, fill, stroke, width):
    return '<path d="M' + " L".join(f"{x:.1f},{y:.1f}" for x, y in pts) + f' Z" fill="{fill}" stroke="{stroke}" stroke-width="{width}" stroke-linejoin="round"/>'


def _stamp_mark(cx, cy, deg):
    """盖在节点上的章：双线框 + “最近使用”，略微盖歪。"""
    w = text_width("最近使用", 22) + 24
    return (
        _poly(_rot_rect(cx, cy, w, 36, deg), "#ffffff", BLUE, 2.8)
        + _poly(_rot_rect(cx, cy, w - 7, 29, deg), "none", BLUE, 1.4)
        + text(cx, cy + 8, "最近使用", BLUE, 22, rotate=deg)
    )


def _stamp_prop(x, y):
    """印章道具：握在手里、印面朝上；(x, y) 是手的位置。"""
    from illu import circle

    return (
        rect(x - 5, y - 30, 10, 30, fill=INK, stroke=INK, width=2, rx=4)
        + circle(x, y - 31, 8, fill=INK)
        + rect(x - 27, y - 46, 54, 15, fill=BLUE, stroke=INK, width=2.4, rx=3)
    )


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    blue_bg = "#f7faff"

    # ---------- 上方：哈希表（正好在节点 2 上面：三行到三个节点的连线互不交叉） ----------
    tw = KEY_W + VAL_W
    art.add(rect(TABLE_X, ROW_Y[0], tw, ROW_Y[2] + ROW_H - ROW_Y[0], fill=PAPER, stroke=AMBER, width=3.2, rx=8))
    art.add(line([(TABLE_X + KEY_W, ROW_Y[0]), (TABLE_X + KEY_W, ROW_Y[2] + ROW_H)], AMBER, 2.2))
    for y in ROW_Y[1:]:
        art.add(line([(TABLE_X, y - 4), (TABLE_X + tw, y - 4)], AMBER, 2.2))
    for i, y in enumerate(ROW_Y):
        evicted = i == 1  # 第 2 行：节点 2 要被淘汰，这一行也要删
        color = GRAY if evicted else AMBER
        if evicted:
            art.add(rect(TABLE_X + 3, y + 1, tw - 6, ROW_H - 2, fill="none", stroke=GRAY, width=2, rx=6, dash="8 7"))
        art.add(text(TABLE_X + KEY_W / 2, y + ROW_H / 2 + 9, i + 1, color, 26, code=True))
        art.add(arrow(TABLE_X + KEY_W + 12, y + ROW_H / 2, TABLE_X + KEY_W + 44, y + ROW_H / 2, color, 3, head=11))
    # 哈希表 → 节点：第 1、3 行的指针（琥珀色实线）；第 2 行反过来（淘汰时靠 key 删行，灰色虚线向上）
    art.add(arrow(TABLE_X + tw + 6, ROW_Y[0] + ROW_H / 2, NODE_X[1] + 4, LIST_Y - 6, AMBER, 3.6, head=14))
    art.add(arrow(TABLE_X + tw + 6, ROW_Y[2] + ROW_H / 2, NODE_X[3] + NW / 2 - 14, LIST_Y - 31, AMBER, 3.6, head=14))  # 止于 key / value 标签上方，别压字
    art.add(arrow(NODE_X[2] + NW / 2, LIST_Y - 4, NODE_X[2] + NW / 2, ROW_Y[2] + ROW_H + 4, GRAY, 3.2, dashed=True, head=13))

    # ---------- 中间：双向链表 ----------
    art.add(_sentinel(HEAD_X, "head", HEAD_W))
    art.add(_sentinel(TAIL_X, "tail", HEAD_W))
    xs = [HEAD_X + HEAD_W, NODE_X[2], NODE_X[3], NODE_X[1], TAIL_X]  # 依次是 head 的右缘、三个节点、tail 的左缘
    for a, b in zip(xs, xs[1:]):
        art.add(_both_ways(a + 6, b - 6, LIST_Y + NH / 2))
    for k in NOW:
        if k == EVICTED:
            art.add(_node(NODE_X[k], k, VALUE[k], stroke=GRAY, color=GRAY, dash="10 8"))  # 正被淘汰：虚线
        else:
            art.add(_node(NODE_X[k], k, VALUE[k], fill=blue_bg if k == 1 else PAPER, stroke=BLUE if k == 1 else INK))

    # 盖在节点 1 上的章 + 站在节点 1 上欢呼的小黑
    art.add(_stamp_mark(*STAMP))
    hx, hy = HEI_STAMP[0] - 0.40 * 96, HEI_STAMP[1] - 0.52 * 96  # 举起的左手
    art.add(_stamp_prop(hx, hy))  # 手里还举着刚才用的印章
    art.add(xiaohei(HEI_STAMP[0], HEI_STAMP[1], 96, pose="cheer", gaze=(0.6, 0.7), mouth="smile", flip=True))

    # ---------- 下方左：把节点 2 扔进垃圾桶 ----------
    art.add(ground(446, 720, 608, GRAY))
    art.add(bin(612, 608, w=72, h=76))
    art.add(arrow(NODE_X[2] + NW * 0.5, LIST_Y + NH + 4, 628, 516, GRAY, 3.2, bend=-18, dashed=True, head=13))
    art.add(_poly(_rot_rect(704, 506, 80, 44, 30), PAPER, INK, 3))
    art.add(text(704, 515, "2|b", INK, 24, code=True, rotate=30))
    art.add(xiaohei(HEI_BIN[0], HEI_BIN[1], 100, pose="up", gaze=(0.9, 0.5), mouth="o", flip=True))

    # 气泡与说明卡的底
    art.add(bubble(60, 438, 330, 62, "", INK, tail="br"))  # 右边留出 head 方格的位置
    art.add(rect(60, 522, 330, 132, fill=PAPER, stroke=INK, width=2.6, rx=12))
    art.add(rect(60, 136, 380, 140, fill=blue_bg, stroke=BLUE, width=2.8, rx=14))
    art.add(bubble(970, 150, 322, 96, "", BLUE, tail="bl", fill=blue_bg))
    art.add(rect(790, 478, 540, 170, fill=PAPER, stroke=BLUE, width=2.8, rx=14))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(rich(60, 72, [("LRU", "code", BLUE), (" 缓存：哈希表负责找到，双向链表负责排序", "", BLUE)], 38, anchor="start"))

    # 哈希表
    lab.add(rich(TABLE_X, 128, [("哈希表", "", AMBER), ("：", "", AMBER), ("key", "code", AMBER), (" → 链表里的节点", "", AMBER)], 24, anchor="start"))
    for i, y in enumerate(ROW_Y):
        lab.add(text(TABLE_X + KEY_W + 54, y + ROW_H / 2 + 8, f"节点{i + 1}", GRAY if i == 1 else AMBER, 24, anchor="start"))
    lab.add(text(NODE_X[2] + NW / 2 + 14, 326, "删掉这一行", GRAY, 22, anchor="start"))

    # 链表
    lab.add(tag(HEAD_X + HEAD_W / 2, 314, "最久未使用", INK, 24, fill="#f5f5f5", code=False))
    lab.add(tag(TAIL_X + HEAD_W / 2 + 36, 310, "最近使用", BLUE, 24, fill="#eef4fc", code=False))
    lab.add(text(NODE_X[3] + NW * 0.21 - 8, 358, "key", GRAY, 22, code=True))
    lab.add(text(NODE_X[3] + NW * 0.71 + 6, 358, "value", GRAY, 22, code=True))

    # 左上：get / put 都是 O(1)
    lab.add(rich(84, 180, [("get", "code", BLUE), (" / ", "code", BLUE), ("put", "code", BLUE), (" 都是 ", "", BLUE), ("O(1)", "code", BLUE)], 28, anchor="start"))
    lab.add(text(84, 222, "哈希表：一步找到节点", INK, 24, anchor="start"))
    lab.add(text(84, 256, "链表：只改几个指针", INK, 24, anchor="start"))

    # 左下：淘汰
    lab.add(rich(60 + 165, 478, [("满了！最久没用的 ", "", INK), ("2", "code", INK), (" 先出去", "", INK)], 24))
    lab.add(rich(84, 558, [("节点里存着 ", "", INK), ("key", "code", INK), ("：", "", INK)], 24, anchor="start"))
    lab.add(text(84, 594, "淘汰时才能反查哈希表，", INK, 24, anchor="start"))
    lab.add(rich(84, 630, [("删掉 ", "", INK), ("key = 2", "code", INK), (" 的那一行", "", INK)], 24, anchor="start"))

    # 右上：盖章小黑的气泡
    lab.add(rich(970 + 161, 188, [("get(1)", "code", BLUE), ("：一步找到节点 1", "", BLUE)], 24))
    lab.add(rich(970 + 161, 226, [("挪到 ", "", BLUE), ("tail", "code", BLUE), (" 前，盖个章", "", BLUE)], 24))

    # 右下：链表顺序的变化
    lab.add(text(816, 512, "链表的顺序 = 使用的先后（越靠右越新）", INK, 24, anchor="start"))
    lab.add(text(816, 562, "先放入 1、2、3：", GRAY, 24, anchor="start"))
    lab.add(rich(816, 614, [("get(1)", "code", GRAY), (" 命中后：", "", GRAY)], 24, anchor="start"))
    for row_y, order in ((562, BEFORE), (614, NOW)):
        for i, k in enumerate(order):
            x = 1040 + i * 104
            hot = row_y == 614 and k == 1
            art.add(rect(x, row_y - 22, 64, 44, fill=blue_bg if hot else PAPER, stroke=BLUE if hot else INK, width=2.6 if hot else 2.2, rx=6))
            lab.add(text(x + 32, row_y + 9, k, BLUE if hot else INK, 26, code=True))
            if i < 2:
                art.add(_both_ways(x + 68, x + 100, row_y, INK, 2.2))

    # 底部结论
    lab.add(rich(688, 702, [
        ("LRU", "code", INK), (" = ", "", INK), ("哈希表", "", AMBER), ("（O(1) 找到节点）+ ", "", INK), ("双向链表", "", BLUE),
        ("（O(1) 调整顺序）；满了就淘汰链表头", "", INK),
    ], 32))
    lab.add(rich(688, 742, [
        ("例：容量 3。", "", GRAY), ("get(1)", "code", GRAY), (" 命中后节点 1 挪到 ", "", GRAY), ("tail", "code", GRAY),
        (" 前；", "", GRAY), ("put(4, d)", "code", GRAY), (" 时已满，淘汰 ", "", GRAY), ("head", "code", GRAY), (" 旁边的节点 2", "", GRAY),
    ], 24))
    return s
