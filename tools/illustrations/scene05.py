#!/usr/bin/env python3
"""第 5 张：环形队列——头尾指针沿同一个方向绕圈走，故意空一格区分空与满（对应第 05 课与“环形队列”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, PAPER, Scene, arrow, curve, ellipse, ground, rect, rich, tag, text, xiaohei,
)

NAME = "05-circular-queue"

CX, CY, RX, RY = 530.0, 420.0, 250.0, 160.0  # 跑道椭圆的中心与半轴
SLOT_W, SLOT_H = 84.0, 56.0
LINE_X, LINE_STEP, LINE_Y = 890.0, 50.0, 580.0  # 线性视图：左端 / 间距 / 顶边
ITEMS = ("a", "b", "c", "d", "e", "", "", "")  # head = 0（队首元素），tail = 5（下一个可写的空位），7 号格留空
TRACK = "#f4f4f4"
FILL = "#eef4fc"


def _pt(theta: float, rx: float = RX, ry: float = RY) -> tuple:
    """跑道上的点；theta 以度为单位，沿屏幕上的顺时针方向增大。"""
    t = math.radians(theta)
    return CX + rx * math.cos(t), CY + ry * math.sin(t)


def _track_arrow(t1: float, t2: float, color: str, width: float = 4.4, dashed: bool = False, steps: int = 10) -> str:
    """沿跑道从 t1 画到 t2 的弧线箭头。"""
    pts = [_pt(t1 + (t2 - t1) * i / steps) for i in range(steps + 1)]
    return curve(pts[:-2], color, width, dashed) + arrow(pts[-3][0], pts[-3][1], pts[-1][0], pts[-1][1], color, width, 0, dashed)


def draw() -> Scene:
    s = Scene()
    art = s.layer()

    # ---------- 跑道 ----------
    art.add(ellipse(CX, CY, RX + 30, RY + 30, fill=TRACK, stroke=GRAY, width=2.4))
    art.add(ellipse(CX, CY, RX - 30, RY - 30, fill=PAPER, stroke=GRAY, width=2.4))

    # ---------- 方向箭头（先画，格子盖在上面）：head 和 tail 都沿顺时针往前走 ----------
    art.add(_track_arrow(280, 298, BLUE))  # head：出队，往前走
    art.add(_track_arrow(152, 167, AMBER))  # tail：入队，往前走
    art.add(_track_arrow(193, 257, AMBER, dashed=True))  # 空位：tail 追着 head 跑

    # ---------- 8 个格子 ----------
    for i, item in enumerate(ITEMS):
        x, y = _pt(270 + 45 * i)  # 0 号格在正上方，下标顺时针递增
        left, top = x - SLOT_W / 2, y - SLOT_H / 2
        if item:
            art.add(rect(left, top, SLOT_W, SLOT_H, fill=FILL, stroke=INK, width=3.4, rx=10))
            art.add(text(x, y + 11, item, INK, 32, code=True))
        elif i == 7:  # head 的前一格：只靠两个指针时必须留空
            art.add(rect(left, top, SLOT_W, SLOT_H, fill=PAPER, stroke=GRAY, width=2.6, rx=10, dash="9 7"))
            art.add(text(x, y + 8, "留空", GRAY, 22))
        else:
            art.add(rect(left, top, SLOT_W, SLOT_H, fill=PAPER, stroke=INK, width=3.4, rx=10))

    # ---------- 右下：拉直了看，就是一个普通数组 ----------
    for i, item in enumerate(ITEMS):
        left = LINE_X + LINE_STEP * i
        if item:
            art.add(rect(left, LINE_Y, 46, 44, fill=FILL, stroke=INK, width=3, rx=8))
            art.add(text(left + 23, LINE_Y + 30, item, INK, 26, code=True))
        elif i == 7:
            art.add(rect(left, LINE_Y, 46, 44, fill=PAPER, stroke=GRAY, width=2.4, rx=8, dash="8 6"))
        else:
            art.add(rect(left, LINE_Y, 46, 44, fill=PAPER, stroke=INK, width=3, rx=8))

    # ---------- 小黑：一个站在 head，一个站在 tail ----------
    art.add(xiaohei(510, 156, 118, pose="up", gaze=(0.3, 0.9), mouth="smile"))
    art.add(ground(190, 340, 654))
    art.add(xiaohei(262, 584, 110, pose="point_l", gaze=(-0.5, -0.8), mouth="flat"))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "环形队列：头尾指针绕圈走，谁也不用搬", BLUE, 38, anchor="start"))

    for i in range(8):  # 下标写在格子内侧
        x, y = _pt(270 + 45 * i, RX - 66, RY - 66)
        lab.add(text(x, y + 8, i, GRAY, 22))
    lab.add(tag(440, 226, "head", BLUE, 26))
    lab.add(tag(353, 594, "tail", AMBER, 26, fill="#fdf3e3"))
    lab.add(text(690, 206, "出队：head 往前走", BLUE, 24))
    lab.add(text(42, 474, "入队：tail 往前走", AMBER, 24, anchor="start"))
    lab.add(text(42, 506, "追着 head 跑", AMBER, 24, anchor="start"))

    lab.add(text(CX, 390, "长度 8，最多放 7 个", GRAY, 24))
    lab.add(rich(CX, 430, [("队空：", "", INK), ("head == tail", "code", INK)], 24))

    lab.add(text(890, 200, "头尾同向，绕圈走", BLUE, 28, anchor="start"))
    lab.add(rich(890, 254, [("队满：", "", INK), ("tail", "code", INK), (" 再走一步就追上 ", "", INK), ("head", "code", INK)], 24, anchor="start"))
    lab.add(text(890, 298, "(tail + 1) % capacity == head", BLUE, 24, anchor="start", code=True))
    lab.add(text(890, 354, "故意空着一个格子，", AMBER, 26, anchor="start"))
    lab.add(text(890, 390, "才能区分队空和队满", AMBER, 26, anchor="start"))
    lab.add(rich(890, 436, [("8 格全填满时 ", "", GRAY), ("head", "code", GRAY), ("、", "", GRAY), ("tail", "code", GRAY), (" 也会重合，", "", GRAY)], 24, anchor="start"))
    lab.add(text(890, 470, "和队空长得一样 → 所以留 1 格", GRAY, 24, anchor="start"))

    lab.add(text(LINE_X, 528, "拉直了看就是普通数组（下标 0 在左）：", GRAY, 24, anchor="start"))
    lab.add(tag(LINE_X + LINE_STEP * 0 + 23, 557, "head", BLUE, 22))
    lab.add(tag(LINE_X + LINE_STEP * 5 + 23, 557, "tail", AMBER, 22, fill="#fdf3e3"))
    for i in range(8):
        lab.add(text(LINE_X + LINE_STEP * i + 23, LINE_Y + 68, i, GRAY, 22))

    lab.add(rich(688, 700, [("环形队列：", "", INK), ("头尾指针绕圈走", "", BLUE), ("，入队出队都是 ", "", INK), ("O(1)", "code", GREEN),
                            ("，不用搬移元素", "", INK)], 32))
    lab.add(rich(688, 742, [("约定：", "", GRAY), ("head", "code", GRAY), (" 指向队首元素，", "", GRAY), ("tail", "code", GRAY),
                            (" 指向下一个可写的空位；长度 8 的数组最多放 7 个元素", "", GRAY)], 24))
    return s
