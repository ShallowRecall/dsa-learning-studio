#!/usr/bin/env python3
"""第 9 张：二分查找——每次比较砍掉一半（对应第 09 课与“二分查找”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, PAPER, SHADE, Scene, arrow, check, line, rich, scissors, tag, cell, text, xiaohei,
)

NAME = "09-binary-search"
AMBER_BG, GREEN_BG = "#fdf3e3", "#eaf6ee"

ARR = [3, 7, 11, 15, 19, 23, 27, 31, 35, 39, 43, 47, 51, 55, 59]   # 升序，下标 0~14；找 43
# 每一轮：(这一行显示的值, 这一轮里仍是候选的下标, 本轮比较的 mid 下标, 切口在哪两格之间)
ROUNDS = [
    (ARR, set(range(8, 15)), 7, 7),        # a[7] = 31 < 43 → 下标 0~7 全部排除
    (ARR[8:], {0, 1, 2}, 3, 2),            # a[11] = 47 > 43 → 下标 11~14 全部排除
    (ARR[8:11], {2}, 1, 1),                # a[9] = 39 < 43 → 下标 8~9 排除，只剩 a[10] = 43
]


def _search_row(art, lab, values, x0, y, size, pitch, kept, mid, font):
    """一行查找区间：候选 = 蓝框，本轮比较的 mid = 橙框，已排除 = 灰色。"""
    for i, v in enumerate(values):
        x = x0 + i * pitch
        if i not in kept:
            stroke, fill, ink = GRAY, SHADE, GRAY
        else:
            stroke, fill, ink = BLUE, PAPER, INK
        if i == mid:
            stroke, fill = AMBER, AMBER_BG
        art.add(cell(x, y, size, size, "", fill=fill, stroke=stroke))
        lab.add(text(x + size / 2, y + size / 2 + font * 0.36, v, ink, font, code=True))


def _pointer(art, lab, x_tag, x_cell, y_tag, y_cell, label, color=BLUE, fill="#eef4fc", size=24):
    """指针贴纸 + 指向方格的短箭头。"""
    art.add(tag(x_tag, y_tag, label, color, size, fill=fill))
    art.add(arrow(x_tag + (10 if x_cell > x_tag else -10), y_tag + size * 0.8 + 3, x_cell, y_cell, color, 3.4, head=13))


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    lab = s.layer(rough=False)

    # ---------- 第 1 步：15 个升序的方格 ----------
    s1, p1 = 66.0, 74.0
    x1 = 688 - (len(ARR) * p1 - 8) / 2
    y1 = 262.0
    values, kept, mid, cut = ROUNDS[0]
    _search_row(art, lab, values, x1, y1, s1, p1, kept, mid, 28)
    for i in range(len(ARR)):
        lab.add(text(x1 + i * p1 + s1 / 2, y1 + s1 + 24, i, GRAY, 22, code=True))
    cut_x = x1 + (cut + 1) * p1 - 4
    art.add(line([(cut_x, y1 + 58), (cut_x, y1 + s1 + 32)], INK, 3, dashed=True))

    mid_c = x1 + mid * p1 + s1 / 2
    _pointer(art, lab, x1 + s1 / 2, x1 + s1 / 2, 215, y1 - 6, "lo")
    _pointer(art, lab, mid_c - 34, mid_c - 6, 215, y1 - 6, "mid")
    _pointer(art, lab, x1 + 14 * p1 + s1 / 2, x1 + 14 * p1 + s1 / 2, 215, y1 - 6, "hi")
    ti = ARR.index(43)
    _pointer(art, lab, x1 + ti * p1 + s1 / 2, x1 + ti * p1 + s1 / 2, 215, y1 - 6, "找 43", GREEN, GREEN_BG)

    # 小黑站在切口右侧，手持剪刀从 mid 后面剪开
    h = 104
    art.add(scissors(cut_x, y1 - 15, math.pi / 2, size=66))
    art.add(xiaohei(cut_x + 72, y1 - 0.615 * h, h, pose="cut", gaze=(-0.9, 0.7), mouth="flat"))

    # ---------- 第 2~4 步：继续砍 ----------
    left_mid = x1 + (8 * p1 - 8) / 2            # 已排除的左半（下标 0~7）中心
    right_mid = x1 + 8 * p1 + (7 * p1 - 8) / 2  # 剩下的右半（下标 8~14）中心
    lab.add(rich(left_mid, 392, [("a[mid] = 31 < 43", "code", AMBER), (" → 左半边全部排除", "", INK)], 26))
    lab.add(text(right_mid, 392, "答案只可能在剩下的右半 7 个里", BLUE, 26))

    s2, y2 = 54.0, 440.0
    x2 = right_mid - 7 * s2 / 2
    values, kept, mid, cut = ROUNDS[1]
    _search_row(art, lab, values, x2, y2, s2, s2, kept, mid, 26)
    cut2 = x2 + (cut + 1) * s2
    art.add(line([(cut2, y2 + 44), (cut2, y2 + s2 + 10)], INK, 2.6, dashed=True))
    art.add(scissors(cut2, y2 + 2, math.pi / 2, size=44))
    art.add(arrow(x2 + 305, 403, x2 + 305, y2 - 10, GRAY, 3.4, head=13))

    s3, y3 = 48.0, 526.0
    x3 = x2 + 81 - s3 * 1.5
    values, kept, mid, cut = ROUNDS[2]
    _search_row(art, lab, values, x3, y3, s3, s3, kept, mid, 24)
    cut3 = x3 + (cut + 1) * s3
    art.add(line([(cut3, y3 + 38), (cut3, y3 + s3 + 10)], INK, 2.6, dashed=True))
    art.add(arrow(x3 + 72, y2 + s2 + 12, x3 + 72, y3 - 8, GRAY, 3.4, head=13))

    s4, y4 = 44.0, 604.0
    x4 = x3 + 72 - s4 / 2
    art.add(cell(x4, y4, s4, s4, "", fill=GREEN_BG, stroke=GREEN))
    lab.add(text(x4 + s4 / 2, y4 + s4 / 2 + 24 * 0.36, 43, GREEN, 24, code=True))
    art.add(arrow(x4 + s4 / 2, y3 + s3 + 12, x4 + s4 / 2, y4 - 8, GRAY, 3.4, head=13))
    art.add(check(x4 + s4 + 34, y4 + s4 / 2, 14, GREEN))

    xl = x2 - 22
    lab.add(rich(xl, y2 + s2 / 2 + 9, [("第 2 步：", "", INK), ("a[mid] = 47 > 43", "code", AMBER), (" → 右半边排除", "", INK)], 24, anchor="end"))
    lab.add(rich(xl, y3 + s3 / 2 + 9, [("第 3 步：", "", INK), ("a[mid] = 39 < 43", "code", AMBER), (" → 左半边排除", "", INK)], 24, anchor="end"))
    lab.add(rich(xl, y4 + s4 / 2 + 9, [("第 4 步：", "", INK), ("a[mid] = 43 = 43", "code", GREEN), (" → 命中！", "", GREEN)], 24, anchor="end"))

    lab.add(text(1176, 590, "15 → 7 → 3 → 1", BLUE, 30, code=True))
    lab.add(rich(1176, 628, [("每次砍掉一半：", "", INK), ("log₂ n", "code", BLUE), (" 步", "", INK)], 24))

    # ---------- 文字 ----------
    lab.add(text(60, 72, "二分查找：每比较一次，砍掉一半", BLUE, 38, anchor="start"))
    lab.add(text(60, 128, "前提：数组已经升序。lo、mid、hi 守住区间，目标若在，必在 [lo, hi] 里", GRAY, 24, anchor="start"))
    lab.add(rich(688, 702, [
        ("二分查找：", "", INK), ("100 万", "code", BLUE), ("元素只要约 ", "", INK), ("20", "code", BLUE),
        (" 次比较——前提是有序，并且想清楚“答案在哪个区间”", "", INK),
    ], 30))
    lab.add(text(688, 742, "本例找 43：从头线性扫描要比 11 次，二分只比了 4 次；100 万元素最坏也只有 20 次", GRAY, 24))
    return s
