#!/usr/bin/env python3
"""第 2 张：动态数组扩容——装满了，就把 8 个元素搬进两倍大的新数组（对应第 02 课与“动态数组扩容”实验室）。"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, RED, Scene, arrow, box3d, bubble, cell, cross, ground, rich, sweat, tag, text,
    xiaohei,
)

NAME = "02-dynamic-array-resize"

OLD_X, NEW_X, ROW_Y, ROW_H = 70.0, 700.0, 290.0, 56.0  # 旧数组左端 / 新数组左端 / 方格顶边 / 方格高
OLD_W, NEW_W = 50.0, 38.0  # 旧数组每格 50px（8 格），新数组每格 38px（16 格）
FULL = "#fdecec"  # 已占用的格子（旧数组）
COPIED = "#eef4fc"  # 搬过来的元素
NEWLY = "#fdf3e3"  # 刚放进去的第 9 个


def draw() -> Scene:
    s = Scene()
    art = s.layer()

    # ---------- 旧数组（左）：8 格全满 ----------
    for i in range(8):
        art.add(cell(OLD_X + OLD_W * i, ROW_Y, OLD_W, ROW_H, f"e{i + 1}", fill=FULL))
    # ---------- 新数组（右）：16 格，前 8 格是搬来的，第 9 个放进下标 8 ----------
    for i in range(16):
        if i < 8:
            art.add(cell(NEW_X + NEW_W * i, ROW_Y, NEW_W, ROW_H, f"e{i + 1}", fill=COPIED, size=22))
        elif i == 8:
            art.add(cell(NEW_X + NEW_W * i, ROW_Y, NEW_W, ROW_H, "e9", fill=NEWLY, size=22, label_color=AMBER))
        else:
            art.add(cell(NEW_X + NEW_W * i, ROW_Y, NEW_W, ROW_H, "", fill="#ffffff", stroke=GRAY, width=2.4))

    # ---------- 搬家箭头（只画 4 根示意）----------
    for i in (0, 2, 5, 7):
        art.add(arrow(OLD_X + OLD_W * (i + 0.5), ROW_Y - 4, NEW_X + NEW_W * (i + 0.5), ROW_Y - 4, BLUE, 4, bend=-100))

    # ---------- 小黑 ①：抱着第 9 个箱子 e9，没地方放 ----------
    art.add(ground(430, 690, 627))
    art.add(box3d(481, 552, 60, 48, depth=12, label="e9"))
    art.add(xiaohei(600, 545, 130, pose="hold", gaze=(-0.9, -0.8), mouth="o"))
    art.add(sweat(648, 492, size=10))
    # 想把 e9 接在数组末尾 → 不行
    art.add(arrow(511, 532, 484, 342, RED, 4, dashed=True))
    art.add(cross(487, 318, size=13))
    art.add(bubble(230, 452, 240, 56, "满了，装不下", RED, 28, tail="br"))

    # ---------- 小黑 ②：搬家后，第 9 个箱子有了位置 ----------
    art.add(ground(1090, 1300, 627))
    art.add(arrow(1046, 230, 1046, 285, AMBER, 4))
    art.add(xiaohei(1195, 545, 130, pose="cheer", gaze=(-0.6, -0.8), mouth="smile"))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "动态数组扩容：装满了，就搬去两倍大的新家", BLUE, 38, anchor="start"))
    lab.add(text(OLD_X, 160, "旧数组：8 格全满", RED, 28, anchor="start"))
    lab.add(text(NEW_X, 160, "新数组：容量翻倍，整体搬家", BLUE, 28, anchor="start"))
    lab.add(rich(640, 205, [("把 8 个元素搬过来", "", BLUE), ("  O(n)", "code", RED)], 24))

    for i in range(8):
        lab.add(text(OLD_X + OLD_W * (i + 0.5), 368, i, GRAY, 22))
    for i in range(16):
        lab.add(text(NEW_X + NEW_W * (i + 0.5), 368, i, GRAY, 22))

    lab.add(tag(150, 404, "size = 8", RED, 24, fill="#fdecec"))
    lab.add(tag(343, 404, "capacity = 8", RED, 24, fill="#fdecec"))
    lab.add(tag(775, 404, "size = 9", BLUE, 24))
    lab.add(tag(972, 404, "capacity = 16", BLUE, 24))
    lab.add(text(1064, 222, "第 9 个箱子 e9", AMBER, 24, anchor="start"))
    lab.add(text(1064, 252, "放进下标 8", AMBER, 24, anchor="start"))

    lab.add(text(1004, 455, "扩容：搬 8 个元素，换来后面 8 次便宜的追加", BLUE, 26))

    lab.add(rich(700, 700, [("偶尔搬一次家的 ", "", INK), ("O(n)", "code", RED), ("，被后面很多次 ", "", INK), ("O(1)", "code", GREEN),
                            (" 的追加摊平 → 均摊 ", "", INK), ("O(1)", "code", GREEN)], 32))
    lab.add(rich(700, 742, [("反例：每次只多留 1 格 → 每次追加都要搬家 → 均摊 ", "", GRAY), ("O(n)", "code", GRAY)], 24))
    return s
