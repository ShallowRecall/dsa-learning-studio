#!/usr/bin/env python3
"""第 12 张：堆的上浮与下沉——用数组存的完全二叉树，插入往上换、弹出往下换（对应第 12 课与“堆的上浮下沉”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, INK, PAPER, RED, Scene, arrow, cell, circle, line, rect, rich, text, xiaohei,
)

NAME = "12-heap-sift"
RED_BG, BLUE_BG = "#fbeeec", "#eef4fc"

R = 22.0                                   # 节点半径
Y0 = 236.0                                 # 根的 y
XOFF = [0.0, -34.0, 34.0, -102.0, -34.0, 34.0, 102.0]   # 下标 0~6 的 x 偏移（完全二叉树的层序位置）
YOFF = [0.0, 66.0, 66.0, 132.0, 132.0, 132.0, 132.0]
ARRAY_Y, CELL_W, CELL_H = 406.0, 30.0, 32.0

# 左：最小堆 [3, 6, 5, 9, 7, 8] 插入 2（放到下标 6）→ 2 与父节点 5 换、再与父节点 3 换 → [2, 6, 3, 9, 7, 8, 5]
LEFT_BEFORE = [3, 6, 5, 9, 7, 8, 2]
LEFT_AFTER = [2, 6, 3, 9, 7, 8, 5]
LEFT_PATH = [(2, 6), (0, 2)]               # (父, 子)：箭头从子指向父（往上浮）
# 右：最小堆 [1, 3, 4, 8, 5, 7, 9] 弹出 1，末尾的 9 挪到根 → 9 与较小的孩子 3 换、再与较小的孩子 5 换 → [3, 5, 4, 8, 9, 7]
RIGHT_BEFORE = [9, 3, 4, 8, 5, 7]
RIGHT_AFTER = [3, 5, 4, 8, 9, 7]
RIGHT_PATH = [(0, 1), (1, 4)]              # (父, 子)：箭头从父指向子（往下沉）


def _pos(cx: float, i: int):
    return (cx + XOFF[i], Y0 + YOFF[i])


def _edge_arrow(art, a, b, color):
    """沿树边 a → b 画一个只露出圆外部分的箭头。"""
    dx, dy = b[0] - a[0], b[1] - a[1]
    length = math.hypot(dx, dy)
    ux, uy = dx / length, dy / length
    art.add(arrow(a[0] + ux * (R + 3), a[1] + uy * (R + 3), b[0] - ux * (R + 7), b[1] - uy * (R + 7), color, 4, head=13))


def _heap(art, lab, cx: float, values: list, hot: dict, path=(), down: bool = False, slots: int = 7):
    """一棵完全二叉树 + 它对应的数组方格。hot = {下标: 颜色}，要突出的节点。
    path 是 (父下标, 子下标)：down=False 时箭头从子指向父（上浮），否则从父指向子（下沉）。"""
    for c in range(1, len(values)):
        art.add(line([_pos(cx, (c - 1) // 2), _pos(cx, c)], INK, 3.4))
    for p, c in path:
        a, b = (_pos(cx, p), _pos(cx, c)) if down else (_pos(cx, c), _pos(cx, p))
        _edge_arrow(art, a, b, AMBER)
    for i, v in enumerate(values):
        x, y = _pos(cx, i)
        color = hot.get(i, INK)
        art.add(circle(x, y, R, fill=_fill(color), stroke=color, width=3.4))
        lab.add(text(x, y + 24 * 0.36, v, color, 24, code=True))
    x0 = cx - slots * CELL_W / 2
    for i in range(slots):
        x = x0 + i * CELL_W
        if i >= len(values):                 # 弹出后空出来的末尾格子
            art.add(rect(x, ARRAY_Y, CELL_W, CELL_H, fill=PAPER, stroke=GRAY, width=2.2, dash="6 5"))
            continue
        color = hot.get(i, INK)
        art.add(cell(x, ARRAY_Y, CELL_W, CELL_H, "", fill=_fill(color), stroke=color, width=3.0))
        lab.add(text(x + CELL_W / 2, ARRAY_Y + CELL_H / 2 + 22 * 0.36, values[i], color, 22, code=True))
        lab.add(text(x + CELL_W / 2, ARRAY_Y + CELL_H + 22, i, GRAY, 22, code=True))


def _fill(color: str) -> str:
    return {RED: RED_BG, BLUE: BLUE_BG}.get(color, PAPER)


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    lab = s.layer(rough=False)

    # ---------- 左：插入 2 → 上浮 ----------
    xb, xa, xg = 184.0, 536.0, 360.0
    _heap(art, lab, xb, LEFT_BEFORE, {6: RED}, LEFT_PATH)
    _heap(art, lab, xa, LEFT_AFTER, {0: BLUE})
    art.add(arrow(xb + 30, Y0, xa - 30, Y0, GRAY, 3.6))
    lab.add(text(xg, Y0 + 24, "上浮：交换 2 次", GRAY, 22))
    # 小黑踩在数组上，双手往上抓：沿着路径往根爬
    art.add(line([(xg - 48, ARRAY_Y), (xg + 48, ARRAY_Y)], GRAY, 2.4))
    art.add(xiaohei(xg, ARRAY_Y - 0.615 * 90, 90, pose="pull", gaze=(-0.8, -0.8), mouth="o"))
    art.add(arrow(xg + 41, ARRAY_Y - 14, xg + 41, ARRAY_Y - 74, GRAY, 3.2, head=12))

    # ---------- 右：弹出堆顶 → 下沉 ----------
    yb, ya, yg = 844.0, 1212.0, 1028.0
    _heap(art, lab, yb, RIGHT_BEFORE, {0: RED}, RIGHT_PATH, down=True, slots=7)
    _heap(art, lab, ya, RIGHT_AFTER, {4: BLUE}, slots=7)
    # 被弹出的堆顶 1（从根的位置飞了出去）
    art.add(arrow(yb - R - 4, Y0 + 6, yb - 70, Y0 + 14, GRAY, 3.2, head=12))
    art.add(circle(yb - 90, Y0 + 16, 17, fill=PAPER, stroke=GRAY, width=2.6))
    lab.add(text(yb - 90, Y0 + 16 + 22 * 0.36, 1, GRAY, 22, code=True))
    art.add(arrow(yb + 30, Y0, ya - 30, Y0, GRAY, 3.6))
    lab.add(text(yg, Y0 + 24, "下沉：交换 2 次", GRAY, 22))
    # 小黑举着双手往下滑
    art.add(line([(yg - 48, ARRAY_Y), (yg + 48, ARRAY_Y)], GRAY, 2.4))
    art.add(xiaohei(yg, ARRAY_Y - 0.615 * 90, 90, pose="up", gaze=(-0.7, 0.7), mouth="o"))
    art.add(arrow(yg + 41, ARRAY_Y - 74, yg + 41, ARRAY_Y - 14, GRAY, 3.2, head=12))

    # 中间的分隔虚线
    art.add(line([(690, 132), (690, 620)], GRAY, 2.4, dashed=True))

    # ---------- 文字 ----------
    lab.add(text(60, 72, "堆的上浮与下沉：插入往上换，弹出往下换", BLUE, 38, anchor="start"))
    lab.add(text(60, 150, "插入 2 → 上浮", BLUE, 28, anchor="start"))
    lab.add(text(60, 182, "新元素先放到末尾（下标 6），比父节点小就往上换", GRAY, 24, anchor="start"))
    lab.add(text(720, 150, "弹出堆顶 → 下沉", BLUE, 28, anchor="start"))
    lab.add(text(720, 182, "取走堆顶 1，末尾的 9 挪到根，再和较小的孩子比", GRAY, 24, anchor="start"))

    lab.add(rich(70, 500, [("① ", "", INK), ("2", "code", RED), (" 比父节点 ", "", INK), ("5", "code", INK), (" 小 → 交换", "", INK)], 24, anchor="start"))
    lab.add(rich(70, 534, [("② ", "", INK), ("2", "code", RED), (" 比父节点 ", "", INK), ("3", "code", INK), (" 小 → 交换 → 到了根，停", "", INK)], 24, anchor="start"))
    lab.add(rich(70, 578, [("parent(i) = (i − 1) / 2", "code", BLUE), ("    只和父节点比", "", GRAY)], 24, anchor="start"))

    lab.add(rich(730, 500, [("① ", "", INK), ("9", "code", RED), (" 比较小的孩子 ", "", INK), ("3", "code", INK), (" 大 → 交换", "", INK)], 24, anchor="start"))
    lab.add(rich(730, 534, [("② ", "", INK), ("9", "code", RED), (" 比较小的孩子 ", "", INK), ("5", "code", INK), (" 大 → 交换 → 没有孩子了，停", "", INK)], 24, anchor="start"))
    lab.add(rich(730, 578, [("children = 2i + 1, 2i + 2", "code", BLUE), ("    只和较小的孩子比", "", GRAY)], 24, anchor="start"))

    lab.add(rich(688, 702, [
        ("堆：用数组存的完全二叉树；插入上浮、弹出下沉，每一步都是 ", "", INK), ("O(log n)", "code", BLUE),
    ], 32))
    lab.add(text(688, 742, "每换一层走一步，最多走树高 log₂ n 层；Java 的 PriorityQueue（默认最小堆）就是这么做的", GRAY, 24))
    return s
