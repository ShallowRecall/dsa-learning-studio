#!/usr/bin/env python3
"""第 16 张：N 皇后回溯——此路不通就退回上一行换一列（对应第 16 课与“N 皇后回溯”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    BLUE, GRAY, GREEN, INK, PAPER, RED, SHADE, Scene, arrow, bubble, check, circle, cross, ground, line, rect, rich,
    shape, sweat, text, xiaohei,
)

NAME = "16-backtracking-nqueens"

N = 4
DEAD = [0, 2]  # 左：前两行的皇后放在第 0、2 列 → 第 2 行四格都被攻击
SOL = [1, 3, 0, 2]  # 右：一组解，SOL[row] 是第 row 行皇后所在的列
CELL, TOP = 58.0, 214.0  # 棋盘格边长 / 棋盘顶边
BAD_FILL = "#fdecec"
GOOD_FILL = "#eef4fc"


def _crown(cx: float, cy: float, w: float, color: str = INK) -> str:
    """皇后棋子（一顶小皇冠）；(cx, cy) 是棋子中心，w 是宽度。"""
    k = w / 2
    pts = [
        (cx - k, cy + k * 0.56), (cx - k, cy - k * 0.6), (cx - k * 0.48, cy - k * 0.04),
        (cx, cy - k * 0.8), (cx + k * 0.48, cy - k * 0.04), (cx + k, cy - k * 0.6), (cx + k, cy + k * 0.56),
    ]
    out = [shape(pts, fill=color, stroke=color, width=2)]
    out.append(rect(cx - k * 1.12, cy + k * 0.62, k * 2.24, k * 0.32, fill=color, stroke=color, width=1.6, rx=2))
    for dx, dy in ((-1, -0.72), (0, -0.94), (1, -0.72)):
        out.append(circle(cx + dx * k, cy + dy * k, k * 0.14, fill=color))
    return "".join(out)


def _center(x0: float, r: int, c: int) -> tuple:
    return x0 + c * CELL + CELL / 2, TOP + r * CELL + CELL / 2


def _board(art, lab, x0: float, queens: list, dead_row: int = -1, color: str = INK) -> None:
    """4×4 棋盘：queens[r] 是第 r 行皇后所在的列；dead_row 是四格都被攻击的那一行（打叉）。"""
    for r in range(N):
        for c in range(N):
            fill, stroke = (SHADE, INK) if (r + c) % 2 else (PAPER, INK)
            if r == dead_row:
                fill, stroke = BAD_FILL, RED
            art.add(rect(x0 + c * CELL, TOP + r * CELL, CELL, CELL, fill=fill, stroke=stroke, width=2.4))
    art.add(rect(x0, TOP, N * CELL, N * CELL, fill="none", stroke=INK, width=4))
    for c in range(N):
        lab.add(text(x0 + c * CELL + CELL / 2, TOP - 8, c, GRAY, 22, code=True))
        lab.add(text(x0 - 10, TOP + c * CELL + CELL / 2 + 8, c, GRAY, 22, code=True))
    for r, c in enumerate(queens):
        if c >= 0:
            art.add(_crown(*_center(x0, r, c), 36, color))
    if dead_row >= 0:
        for c in range(N):
            art.add(cross(*_center(x0, dead_row, c), 13, RED, 4.5))


def _attack(art, x0: float, fr: int, fc: int, tr: int, tc: int) -> None:
    """从皇后 (fr, fc) 画一条细虚线，指向它在第 tr 行攻击到的格子 (tr, tc)。"""
    x1, y1 = _center(x0, fr, fc)
    x2, y2 = _center(x0, tr, tc)
    dx, dy = x2 - x1, y2 - y1
    length = math.hypot(dx, dy)
    art.add(line([(x1 + dx / length * 21, y1 + dy / length * 21), (x2 - dx / length * 14, y2 - dy / length * 14)],
                 RED, 2.2, dashed=True))


def _chip(art, lab, cx: float, y: float, label: str, fill: str = PAPER, w: float = 150) -> None:
    """回溯模板的一步：圆角方框 + 等宽文字。"""
    art.add(rect(cx - w / 2, y, w, 46, fill=fill, stroke=BLUE, width=3.2, rx=10))
    lab.add(text(cx, y + 23 + 26 * 0.36, label, BLUE, 26, code=True))


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    lab = s.layer(rough=False)

    # ---------- 左（红）：(0,0) (1,2) 之后，第 2 行四格都被攻击 ----------
    lx = 74.0
    _board(art, lab, lx, DEAD, dead_row=2)
    for fr, fc, tc in ((0, 0, 0), (0, 0, 2), (1, 2, 2), (1, 2, 1), (1, 2, 3)):  # 每个叉是哪个皇后攻击到的
        _attack(art, lx, fr, fc, 2, tc)
    # 回退箭头：从走不通的第 2 行，退回上一行
    edge = lx + N * CELL + 8
    art.add(arrow(edge, TOP + 2.5 * CELL + 4, edge, TOP + 1.5 * CELL - 4, BLUE, 4, bend=30))
    # 小黑挠头：这一行没地方放了
    art.add(ground(60, 586, 640))
    art.add(xiaohei(150, 572, 110, pose="shrug", gaze=(0.7, -0.8), mouth="sad"))
    art.add(sweat(180, 528, size=9))
    art.add(bubble(226, 468, 270, 88, "", RED, 24, tail="bl", fill="#fffafa"))

    # ---------- 中：回溯三步，撤销之后回到循环试下一个候选 ----------
    cx = 663.0
    _chip(art, lab, cx, 240, "做选择")
    art.add(arrow(cx, 290, cx, 310, BLUE, 3.4, head=13))
    _chip(art, lab, cx, 314, "递归")
    art.add(arrow(cx, 364, cx, 384, BLUE, 3.4, head=13))
    _chip(art, lab, cx, 388, "撤销选择", fill=GOOD_FILL)
    art.add(arrow(cx + 75, 411, cx + 75, 263, BLUE, 3.4, bend=26, head=13))

    # ---------- 右（蓝）：一组解 cols = [1, 3, 0, 2] ----------
    rx = 806.0
    _board(art, lab, rx, SOL, color=BLUE)
    art.add(check(1066, 238, 24, GREEN))
    art.add(ground(rx + N * CELL - 2, 1316, TOP + N * CELL))
    art.add(xiaohei(1126, 372, 120, pose="cheer", gaze=(-0.6, -0.7), mouth="smile", flip=True))
    art.add(bubble(1146, 236, 190, 70, "找到一组解！", BLUE, 24, tail="bl", fill="#f7faff"))
    # cols 数组：下标是行号，值是这一行皇后所在的列
    for c, col in enumerate(SOL):
        art.add(rect(rx + c * CELL, 532, CELL, CELL, fill=PAPER, stroke=BLUE, width=3.2))
        lab.add(text(rx + c * CELL + CELL / 2, 532 + CELL / 2 + 10, col, BLUE, 28, code=True))
        lab.add(text(rx + c * CELL + CELL / 2, 622, c, GRAY, 22, code=True))

    # ---------- 文字 ----------
    lab.add(text(60, 72, "N 皇后回溯：一行一行试，走不通就退回来", BLUE, 38, anchor="start"))
    lab.add(text(60, 140, "此路不通：第 2 行四格都被攻击", RED, 28, anchor="start"))
    lab.add(text(60, 174, "皇后：第 0 行在第 0 列、第 1 行在第 2 列", GRAY, 24, anchor="start"))
    lab.add(text(806, 140, "一组解：每行皇后在第 1、3、0、2 列", BLUE, 28, anchor="start"))
    lab.add(text(806, 174, "任意两个皇后：不同列、不同斜线", GRAY, 24, anchor="start"))

    lab.add(text(346, 304, "回退：", BLUE, 24, anchor="start"))
    lab.add(text(346, 334, "拿走上一行的皇后，", BLUE, 24, anchor="start"))
    lab.add(text(346, 364, "换下一列再试", BLUE, 24, anchor="start"))
    lab.add(text(cx, 224, "回溯三步", INK, 24))
    lab.add(text(cx, 458, "撤销后回到循环", GRAY, 22))
    lab.add(text(cx, 484, "再试下一个候选", GRAY, 22))

    lab.add(text(361, 504, "四格都被攻击，", RED, 24))
    lab.add(text(361, 536, "这一行放不下啦…", RED, 24))
    lab.add(rich(rx, 514, [("cols[row]", "code", BLUE), ("：第 row 行的皇后放在第几列", "", GRAY)], 24, anchor="start"))
    lab.add(text(1050, 622, "← 行号 row", GRAY, 22, anchor="start"))

    lab.add(rich(688, 700, [("回溯 = 深度优先搜索 + 撤销：", "", INK), ("这条路走不通，就退回上一步换一个选择", "", BLUE)], 32))
    lab.add(text(688, 742, "本例：第 1 行换成第 3 列仍是死路，一路退到第 0 行改放第 1 列，才得到右边的解；4 皇后一共 2 个解", GRAY, 24))
    return s
