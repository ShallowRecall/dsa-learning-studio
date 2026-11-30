#!/usr/bin/env python3
"""第 4 张：栈与括号匹配——左括号入栈，右括号只跟栈顶比（对应第 04 课与“括号匹配”实验室）。"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    BLUE, GRAY, GREEN, INK, PAPER, RED, Scene, arrow, burst, check, cross, ellipse, ground, line, path, rect, rich, sweat, text,
    xiaohei,
)

NAME = "04-stack-brackets"

CELL, STEP, TOP = 46.0, 54.0, 180.0  # 字符方格边长 / 间距 / 顶边
TABLE_Y, BASE = 442.0, 512.0  # 台面 / 地面线
SNAP_BASE, SNAP_PITCH = 420.0, 24.0  # 小盘子堆的底 / 层间距
BAD_FILL = "#fdecec"


def _string(x0: float, value: str, hot: int = -1) -> str:
    """把字符串画成一排方格；hot 是读到的那一刻出问题的下标，它后面的字符还没读到，调淡。"""
    out = []
    for i, ch in enumerate(value):
        color, fill, width = (RED, BAD_FILL, 4.2) if i == hot else (INK, PAPER, 3.2)
        alpha = 0.35 if hot >= 0 and i > hot else 1.0
        out.append(rect(x0 + STEP * i, TOP, CELL, CELL, fill=fill, stroke=color, width=width, rx=8))
        out.append(text(x0 + STEP * i + CELL / 2, TOP + CELL / 2 + 11, ch, color, 32, code=True, opacity=alpha))
    return "".join(out)


def _plate(cx: float, cy: float, label: object = "", tilt: float = 0, color: str = INK) -> str:
    """盘子（栈里的一层）；tilt 是倾斜角度。"""
    plate = ellipse(cx, cy, 56, 17, fill=PAPER, stroke=color, width=3.4, rotate=tilt)
    if label != "":
        plate += text(cx, cy + 9, label, color, 26, code=True, rotate=tilt)
    return plate


def _table(x1: float, x2: float) -> str:
    """放盘子的台面（带两条腿，立在地面上）。"""
    return path(f"M{x1:.0f},{TABLE_Y:.0f} L{x2:.0f},{TABLE_Y:.0f}", "none", INK, 4) + line(
        [(x1 + 2, TABLE_Y), (x1 + 2, BASE), (x2 - 2, BASE), (x2 - 2, TABLE_Y)], INK, 4
    )


def _pair(x1: float, x2: float, lift: float, y0: float) -> str:
    """配对弧线 + 对勾：连接 x1、x2 两个字符，弧顶比 y0 高 lift。"""
    mid, apex = (x1 + x2) / 2, y0 - lift
    d = f"M{x1:.0f},{y0:.0f} Q{mid:.0f},{apex - lift:.0f} {x2:.0f},{y0:.0f}"
    return path(d, "none", GREEN, 3.6) + check(mid, apex - 9, size=11)


def draw() -> Scene:
    s = Scene()
    art = s.layer()

    # ---------- 左（红）：读到 {[(])} 的 ] 时，栈顶是 ( ----------
    lx = 250.0
    hot_x = lx + STEP * 3 + CELL / 2  # 读到的 ]
    art.add(_string(lx, "{[(])}", hot=3))
    art.add(ground(70, 660, BASE))
    art.add(_table(84, 216))
    art.add(_plate(150, 420, "{"))
    art.add(_plate(150, 384, "["))
    art.add(_plate(158, 347, "(", tilt=-9, color=RED))  # 栈顶：配不上，气得跳起来
    # 读到的 ] 想跟栈顶配对 → 失败
    art.add(arrow(hot_x - 26, TOP + CELL + 8, 206, 330, RED, 4, dashed=True))
    art.add(cross(318, 276, size=14))
    # 塌下来摔在地上的盘子，把小黑绊倒了
    art.add(ellipse(452, 503, 50, 15, fill=PAPER, stroke=INK, width=3.4, rotate=-26))
    art.add(ellipse(504, 507, 50, 15, fill=PAPER, stroke=INK, width=3.4, rotate=12))
    art.add(burst(486, 482, RED, size=13, count=6, span=300))
    art.add(xiaohei(562, 430, 132, pose="trip", gaze=(-0.9, 0.6), mouth="o", rotate=-28))
    art.add(sweat(520, 356, size=10))

    # ---------- 右（蓝）：{[()]} 全部配上 ----------
    rx = 915.0
    art.add(_string(rx, "{[()]}"))
    y0 = TOP - 8
    art.add(_pair(rx + CELL / 2 + STEP * 2, rx + CELL / 2 + STEP * 3, 22, y0))  # ( )
    art.add(_pair(rx + CELL / 2 + STEP * 1, rx + CELL / 2 + STEP * 4, 48, y0))  # [ ]
    art.add(_pair(rx + CELL / 2, rx + CELL / 2 + STEP * 5, 74, y0))  # { }
    art.add(ground(724, 1332, BASE))
    art.add(_table(764, 896))
    art.add(_plate(830, 420, "{", color=BLUE))
    art.add(_plate(830, 384, "[", color=BLUE))
    art.add(_plate(830, 348, "(", color=BLUE))
    art.add(arrow(928, 242, 880, 328, BLUE, 4))  # 左括号：入栈
    art.add(arrow(786, 330, 746, 268, BLUE, 4, dashed=True))  # 配对成功：出栈
    # 读完第 ①~⑥ 个字符后，栈里的盘子：依次放入，再依次取走
    steps = (("{",), ("{", "["), ("{", "[", "("), ("{", "["), ("{",), ())
    for j, stack in enumerate(steps):
        cx = rx + CELL / 2 + STEP * j
        if stack:
            for k, ch in enumerate(stack):
                cy = SNAP_BASE - SNAP_PITCH * k
                art.add(ellipse(cx, cy, 22, 9, fill=PAPER, stroke=BLUE, width=3))
                art.add(text(cx, cy + 8, ch, BLUE, 22, code=True))
        else:
            art.add(path(f"M{cx - 22:.0f},{SNAP_BASE:.0f} a22,9 0 1 0 44,0 a22,9 0 1 0 -44,0", "none", GRAY, 2.4, "6 6"))
            art.add(check(cx, SNAP_BASE - 26, size=11))
    art.add(xiaohei(1286, 438, 120, pose="cheer", gaze=(-0.6, -0.7), mouth="smile"))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "括号匹配：用栈记住还没配上的左括号", BLUE, 38, anchor="start"))
    lab.add(text(60, 150, "括号交叉了：配不上", RED, 28, anchor="start"))
    lab.add(text(724, 150, "由内向外，逐对配上", BLUE, 28, anchor="start"))
    lab.add(text(hot_x, 150, "读到这里", RED, 24))
    lab.add(text(150, 316, "栈顶", RED, 24))
    lab.add(text(830, 316, "栈顶", BLUE, 24))
    lab.add(text(944, 288, "入栈", BLUE, 24, anchor="start"))
    lab.add(text(738, 264, "出栈", BLUE, 24, anchor="end"))
    for j, mark in enumerate("①②③④⑤⑥"):
        lab.add(text(rx + CELL / 2 + STEP * j, SNAP_BASE + 36, mark, GRAY, 22))
    lab.add(text(rx, SNAP_BASE - 82, "读完每个字符后，栈里的盘子：", GRAY, 24, anchor="start"))
    lab.add(text(rx, SNAP_BASE + 72, "最后栈空 = 全部配上", BLUE, 24, anchor="start"))

    lab.add(text(366, 592, "栈顶是 (，却读到了 ] → 不匹配", RED, 26))
    lab.add(text(1010, 598, "左括号入栈，右括号与栈顶配对后出栈", BLUE, 26))

    lab.add(rich(688, 700, [("栈：后进先出。", "", INK), ("最近的左括号最先被匹配", "", BLUE)], 32))
    lab.add(rich(688, 742, [("每个字符最多入栈、出栈各一次 → 时间 ", "", GRAY), ("O(n)", "code", GRAY), ("，栈最深 ", "", GRAY),
                            ("O(n)", "code", GRAY)], 24))
    return s
