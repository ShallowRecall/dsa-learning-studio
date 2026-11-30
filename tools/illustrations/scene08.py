#!/usr/bin/env python3
"""第 8 张：快速排序的一次分区——基准归位，左右两半再分别递归（对应第 08 课与“排序步进”实验室）。"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, PAPER, Scene, arrow, check, line, rich, sweat, tag, cell, text, xiaohei,
)

NAME = "08-quick-sort-partition"
PURPLE = "#7c3aed"
BLUE_BG, AMBER_BG, PURPLE_BG, GREEN_BG = "#eef4fc", "#fdf3e3", "#f3ebff", "#eaf6ee"

# 主行：8 个 84px 的方格，间距 12
X0, TOP, SIZE, PITCH = 310.0, 300.0, 84.0, 96.0
VALUES = [3, 1, 2, 4, 9, 5, 7, 8]
PIVOT = 3


def _cx(i: float) -> float:
    """下标 i（可带小数）对应的方格中心 x。"""
    return X0 + i * PITCH + SIZE / 2


def _style(i: int):
    """方格配色（描边色, 填充色）：基准左侧蓝色、基准紫色、右侧橙色。"""
    if i < PIVOT:
        return BLUE, BLUE_BG
    if i == PIVOT:
        return PURPLE, PURPLE_BG
    return AMBER, AMBER_BG


def _row(art, lab, values, x0, y, size, font, style):
    """一排紧挨着的方格。"""
    for i, v in enumerate(values):
        stroke, fill = style(i)
        x = x0 + i * size
        art.add(cell(x, y, size, size, "", fill=fill, stroke=stroke))
        lab.add(text(x + size / 2, y + size / 2 + font * 0.36, v, stroke, font, code=True))


def _bracket(x1, x2, y, color):
    """方格下方的方括号形括线。"""
    return line([(x1, y - 8), (x1, y), (x2, y), (x2, y - 8)], color, 3)


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    lab = s.layer(rough=False)

    # ---------- 主行：一次分区的结果 ----------
    _row(art, lab, VALUES, X0, TOP, SIZE, 36, lambda i: _style(i))
    left_mid = X0 + (3 * PITCH - 12) / 2      # 左半（下标 0~2）的中心
    right_mid = X0 + 4 * PITCH + (4 * PITCH - 12) / 2  # 右半（下标 4~7）的中心
    art.add(_bracket(X0 + 6, X0 + 3 * PITCH - 18, TOP + SIZE + 14, BLUE))
    art.add(_bracket(X0 + 4 * PITCH + 6, X0 + 8 * PITCH - 18, TOP + SIZE + 14, AMBER))
    lab.add(rich(left_mid, 428, [("都 ", "", BLUE), ("≤", "code", BLUE), (" 基准", "", BLUE)], 24))
    lab.add(rich(right_mid, 428, [("都 ", "", AMBER), ("≥", "code", AMBER), (" 基准", "", AMBER)], 24))
    art.add(tag(_cx(PIVOT), 420, "pivot", PURPLE, 24, fill=PURPLE_BG))

    # ---------- 三个小黑 ----------
    h = 104
    cy = TOP - 0.615 * h
    # 左：站在方格上，面朝左，把小元素往左推
    art.add(xiaohei(_cx(1), cy, h, pose="push", gaze=(-0.9, 0.5), mouth="o"))
    art.add(arrow(_cx(1) - 0.72 * h, cy + 0.27 * h, _cx(0) - 28, cy + 0.27 * h, BLUE, 4.4))
    # 右：面朝右，把大元素往右推
    art.add(xiaohei(_cx(5), cy, h, pose="push", gaze=(0.9, 0.5), mouth="o", flip=True))
    art.add(arrow(_cx(5) + 0.72 * h, cy + 0.27 * h, _cx(7) + 28, cy + 0.27 * h, AMBER, 4.4))
    # 中：站在基准格上，双脚踩着格子、双手按在格子顶边——把它按在最终位置
    hm = 100
    mid_cx, mid_cy = _cx(PIVOT), TOP + 16 - 0.615 * hm
    art.add(xiaohei(mid_cx, mid_cy, hm, pose="down", gaze=(0, 0.9), mouth="flat"))
    art.add(sweat(mid_cx + 0.30 * hm, mid_cy - 0.50 * hm, size=8))

    # ---------- 第二层：左右两半各自再分区 ----------
    y2, s2 = 490.0, 60.0
    sub_left = [1, 2, 3]
    # 右半 [9, 5, 7, 8] 以 8 为基准再分区一次 → [5, 7, 8, 9]；左半 [3, 1, 2] 以 2 为基准 → [1, 2, 3]
    sub_right = [5, 7, 8, 9]
    xl = left_mid - len(sub_left) * s2 / 2
    xr = right_mid - len(sub_right) * s2 / 2

    def style2(values):
        return lambda i: (PURPLE, PURPLE_BG) if values[i] in (2, 8) else (GRAY, PAPER)

    _row(art, lab, sub_left, xl, y2, s2, 26, style2(sub_left))
    _row(art, lab, sub_right, xr, y2, s2, 26, style2(sub_right))
    # 已归位的 4 留在原地不动（淡显）
    art.add(cell(_cx(PIVOT) - s2 / 2, y2, s2, s2, "", fill=PAPER, stroke=PURPLE, width=2.6))
    lab.add(text(_cx(PIVOT), y2 + s2 / 2 + 26 * 0.36, 4, PURPLE, 26, code=True, opacity=0.5))

    art.add(arrow(left_mid, 446, left_mid, y2 - 10, GRAY, 3.6))
    art.add(arrow(right_mid, 446, right_mid, y2 - 10, GRAY, 3.6))
    lab.add(text(left_mid - 26, 474, "递归左半", GRAY, 24, anchor="end"))
    lab.add(text(right_mid + 26, 474, "递归右半", GRAY, 24, anchor="start"))
    lab.add(text(xl - 14, y2 + s2 / 2 + 9, "两半各自再分区", GRAY, 24, anchor="end"))
    lab.add(text(xr + len(sub_right) * s2 + 14, y2 + s2 / 2 + 9, "新基准 2、8 也归位", GRAY, 24, anchor="start"))
    lab.add(text(_cx(PIVOT), y2 + s2 + 26, "已归位，不再动", PURPLE, 22))

    # ---------- 第三层：全部有序 ----------
    y3, s3 = 596.0, 50.0
    final = [1, 2, 3, 4, 5, 7, 8, 9]
    xf = 688 - len(final) * s3 / 2
    art.add(cell(xf, y3, len(final) * s3, s3, "", fill=GREEN_BG, stroke=GREEN))
    for i, v in enumerate(final):
        lab.add(text(xf + i * s3 + s3 / 2, y3 + s3 / 2 + 24 * 0.36, v, GREEN, 24, code=True))
        if i:
            art.add(line([(xf + i * s3, y3 + 8), (xf + i * s3, y3 + s3 - 8)], GREEN, 2))
    lab.add(text(xf - 20, y3 + s3 / 2 + 9, "继续递归，直到每段只剩 0～1 个 →", GRAY, 24, anchor="end"))
    art.add(check(xf + len(final) * s3 + 36, y3 + s3 / 2, 15, GREEN))
    lab.add(text(xf + len(final) * s3 + 62, y3 + s3 / 2 + 9, "全部有序", GREEN, 24, anchor="start"))

    # ---------- 文字 ----------
    lab.add(text(60, 72, "快速排序的分区：一次扫描，基准归位", BLUE, 38, anchor="start"))
    lab.add(rich(688, 134, [
        ("一次扫描：基准归位，", "", INK), ("左边", "", BLUE), (" ≤ ", "", INK),
        ("基准", "", PURPLE), (" ≤ ", "", INK), ("右边", "", AMBER),
    ], 28))
    lab.add(rich(688, 702, [
        ("分区：每次让一个元素落到最终位置；分得均衡时 ", "", INK), ("O(n log n)", "code", BLUE),
    ], 32))
    lab.add(rich(688, 742, [
        ("反例：输入已经有序又固定取末尾当基准 → 每次只切下 1 个 → ", "", GRAY), ("O(n²)", "code", GRAY),
    ], 24))
    return s
