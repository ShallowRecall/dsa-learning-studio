#!/usr/bin/env python3
"""第 1 张：六种增长阶的对比曲线（对应第 01 课与“增长曲线”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, RED, Scene, arrow, bubble, curve, rich, sweat, text, xiaohei, zigzag,
)

NAME = "01-growth-orders"
PURPLE = "#7c3aed"
TEAL = "#0891b2"

X0, X1, BASE, HEIGHT = 160.0, 1120.0, 600.0, 470.0


def _points(shape):
    """把 0~1 的“高度比例”函数画成曲线上的点。"""
    points = []
    for i in range(41):
        x = X0 + (X1 - X0) * i / 40
        t = i / 40
        points.append((x, BASE - HEIGHT * shape(t)))
    return points


def draw() -> Scene:
    s = Scene()
    art = s.layer()

    # 坐标轴
    art.add(arrow(120, 600, 1290, 600, INK, 3.6))
    art.add(arrow(120, 600, 120, 120, INK, 3.6))

    log10 = math.log(10)
    curves = [
        ("O(1)", GREEN, _points(lambda t: 0.06)),
        ("O(log n)", TEAL, _points(lambda t: 0.06 + 0.09 * math.log(1 + 9 * t) / log10)),
        ("O(n)", BLUE, _points(lambda t: 0.06 + 0.20 * t)),
        ("O(n log n)", AMBER, _points(lambda t: 0.06 + 0.38 * t ** 1.5)),
        ("O(n²)", PURPLE, _points(lambda t: 0.06 + 0.58 * t * t)),
        ("O(2ⁿ)", RED, _points(lambda t: 0.06 + 0.90 * (2 ** (6 * t) - 1) / 63)),
    ]
    for _, color, points in curves:
        art.add(curve(points, color, 4.4))

    # 小黑 A：站在原点附近看图；小黑 B：正在爬最陡的指数曲线
    art.add(xiaohei(430, 505, 150, pose="point", gaze=(0.8, -0.6), mouth="o"))
    art.add(xiaohei(1040, 250, 110, pose="up", gaze=(-0.3, -0.8), mouth="o", rotate=-32))
    art.add(sweat(1078, 215, size=9))
    art.add(zigzag(985, 300, RED, size=14, count=4))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "增长阶：n 变大时，步数涨得多快", BLUE, 38, anchor="start"))
    lab.add(text(700, 646, "输入规模 n →", GRAY, 26))
    lab.add(text(100, 142, "步数", GRAY, 24, anchor="end"))
    for name, color, points in curves:
        lab.add(text(1140, points[-1][1] + 10, name, color, 30, anchor="start", code=True))

    art.add(bubble(190, 150, 370, 150, "", BLUE, 26, tail="br", fill="#f7faff"))
    lab.add(rich(210, 192, [("n 翻倍：", "", INK), ("O(n)", "code", BLUE), (" 步数 ×2", "", INK)], 26, anchor="start"))
    lab.add(rich(210, 232, [("n 翻倍：", "", INK), ("O(n²)", "code", PURPLE), (" 步数 ×4", "", INK)], 26, anchor="start"))
    lab.add(rich(210, 272, [("n 加 1：", "", INK), ("O(2ⁿ)", "code", RED), (" 步数直接 ×2", "", INK)], 26, anchor="start"))

    lab.add(rich(700, 700, [("指数阶有多可怕：", "", RED), ("n = 20", "code", RED), (" 就要 100 万步，", "", RED), ("n = 30", "code", RED), (" 就要 10 亿步", "", RED)], 32))
    lab.add(text(700, 742, "同样输入规模下，O(n²) 只有 400 步 / 900 步，O(n log n) 才 86 步 / 147 步", GRAY, 24))
    return s
