#!/usr/bin/env python3
"""第 17 张：0-1 背包填表——每一格由上一行的两个格子推出来（对应第 17 课与“0-1 背包”实验室）。"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, PAPER, Scene, arrow, badge, basket, ground, rect, rich, tag, text, xiaohei,
)

NAME = "17-dp-knapsack"

WEIGHT, VALUE, CAP = (2, 3, 4), (3, 4, 5), 7  # 三件物品（重 w，值 v），背包容量 7
# dp[i][c] = 只考虑前 i 件物品、容量为 c 时的最大价值；第 0 行与第 0 列全是 0。表在这里按转移方程现算
DP = [[0] * (CAP + 1) for _ in range(4)]
for _i in (1, 2, 3):
    for _c in range(CAP + 1):
        DP[_i][_c] = DP[_i - 1][_c]  # 不放第 i 件
        if _c >= WEIGHT[_i - 1]:
            DP[_i][_c] = max(DP[_i][_c], DP[_i - 1][_c - WEIGHT[_i - 1]] + VALUE[_i - 1])  # 放第 i 件

CUR = (3, CAP)  # 正在填的格子：第 3 行、容量 7（整张表最后一个格子，也是答案）
UP = (CUR[0] - 1, CUR[1])  # 正上方一格：不放这件，沿用上一行
LEFT = (CUR[0] - 1, CUR[1] - WEIGHT[CUR[0] - 1])  # 上一行往左 w 格：放这件，那格的价值 + 这件的价值

X0, HW, CW = 60.0, 160.0, 80.0  # 表格左边缘 / 行头列宽 / 数据列宽
YH, HH, RH, GAP = 140.0, 42.0, 90.0, 24.0  # 表头行顶边 / 表头行高 / 数据行高 / 行间空隙
AMBER_BG, GREEN_BG, BLUE_BG = "#fff7e8", "#eaf6ee", "#eef4fc"


def _row_y(i: int) -> float:
    return YH + HH + GAP + i * (RH + GAP)


def _col_x(c: int) -> float:
    return X0 + HW + c * CW


def _style(i: int, c: int) -> tuple:
    """格子的（填充色, 边框色, 数字色）。两个依赖格与当前格用箭头的同色标出。"""
    if (i, c) == UP:
        return AMBER_BG, AMBER, AMBER
    if (i, c) == LEFT:
        return GREEN_BG, GREEN, GREEN
    if (i, c) == CUR:
        return BLUE_BG, BLUE, BLUE
    return PAPER, INK, GRAY if i == 0 or c == 0 else INK  # 第 0 行、第 0 列是边界，全是 0


def _table(art, lab) -> None:
    """手绘 DP 表：表头一行 + 四条数据行（行与行之间留缝，给依赖箭头走）。"""
    lab.add(text(X0 + HW / 2, YH + HH / 2 + 9, "物品＼容量", INK, 24))
    for c in range(CAP + 1):
        lab.add(text(_col_x(c) + CW / 2, YH + HH / 2 + 10, c, INK, 26, code=True))
    art.add(rect(X0, YH, HW + (CAP + 1) * CW, HH, fill="none", stroke=INK, width=3.6))
    for c in range(CAP + 1):
        art.add(rect(_col_x(c), YH, CW, HH, fill=PAPER, stroke=INK, width=2.2))

    heads = ("没有物品", "重2 值3", "重3 值4", "重4 值5")
    for i in range(4):
        y = _row_y(i)
        for c in range(CAP + 1):
            fill, stroke, ink = _style(i, c)
            x = _col_x(c)
            art.add(rect(x, y, CW, RH, fill=fill, stroke=stroke, width=2.4))
            if (i, c) == CUR:  # 当前格：小黑站在格子里，刚写上 9
                h = 56.0
                art.add(xiaohei(x + 28, y + RH - 6 - 0.615 * h, h, pose="point", gaze=(0.9, 0.4), mouth="smile"))
                lab.add(text(x + 68, y + RH / 2 + 2, DP[i][c], ink, 28, code=True))
            else:
                lab.add(text(x + CW / 2, y + RH / 2 + 10, DP[i][c], ink, 28, code=True))
        art.add(rect(X0, y, HW, RH, fill=PAPER, stroke=INK, width=2.4))
        art.add(rect(X0, y, HW + (CAP + 1) * CW, RH, fill="none", stroke=INK, width=3.6))
        # 行头：圆牌里的数字就是行号 i（也是物品编号）
        color = BLUE if i == CUR[0] else (GRAY if i == 0 else INK)
        art.add(badge(X0 + 28, y + RH / 2, i, color, r=16, size=22))
        lab.add(text(X0 + 54, y + RH / 2 + 9, heads[i], GRAY if i == 0 else INK, 24, anchor="start"))


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    lab = s.layer(rough=False)

    # ---------- 左：DP 表 ----------
    _table(art, lab)
    cx0, cy0 = _col_x(CUR[1]), _row_y(CUR[0])
    # 两根箭头从当前格出发，指向它依赖的两个格子（琥珀色箭头靠右一点，箭头头部不挤着格子里的 7）
    art.add(arrow(cx0 + 68, cy0, cx0 + 68, _row_y(UP[0]) + RH - 26, AMBER, 4.2, head=16))
    art.add(arrow(cx0 + 12, cy0, _col_x(LEFT[1]) + 60, _row_y(LEFT[0]) + RH - 8, GREEN, 4.2, bend=14, head=18))

    # ---------- 右上：转移方程（两项与两根箭头同色） ----------
    ex = 900.0
    lab.add(text(ex, 152, "转移方程：每一格只看上一行", GRAY, 22, anchor="start"))
    lab.add(text(ex, 186, "dp[i][c] =", INK, 24, code=True, anchor="start"))
    lab.add(rich(ex, 218, [("max(", "code", INK), ("dp[i-1][c]", "code", AMBER), (",", "code", INK)], 24, anchor="start"))
    lab.add(rich(ex + 52, 250, [("dp[i-1][c - w]", "code", GREEN), (" + v)", "code", INK)], 24, anchor="start"))

    # ---------- 右中：背包（篮子）与三件物品 ----------
    art.add(ground(884, 1316, 424))
    art.add(basket(956, 424, w=150, h=84))
    lab.add(text(956, 284, "背包：容量 7", GRAY, 22))
    for k, (w, v) in enumerate(zip(WEIGHT, VALUE)):
        color = BLUE if k == CUR[0] - 1 else INK  # 当前正在考虑的是物品 3
        art.add(tag(1112, 300 + k * 44, f"(重{w}, 值{v})", color, 24, fill=BLUE_BG if color == BLUE else PAPER, code=False))
    # 小黑指着物品，正在盘算这一件放不放
    art.add(xiaohei(1262, 424 - 0.615 * 110, 110, pose="point_l", gaze=(-0.9, -0.1), mouth="flat"))

    # ---------- 右下：两根箭头各是什么意思 ----------
    right = _col_x(CAP) + CW  # 表格右边缘
    for color, y in ((AMBER, _row_y(UP[0]) + RH / 2), (GREEN, _row_y(UP[0]) + RH + GAP / 2), (BLUE, cy0 + 58)):
        art.add(arrow(right + 38, y, right + 7, y, color, 3.4, head=13))  # 三句说明各有一根短箭头指回表里
    tx = right + 46
    gy = _row_y(UP[0]) + RH + GAP / 2  # 行间空隙的高度：绿色箭头沿着这里走
    lab.add(text(tx, _row_y(UP[0]) + RH / 2 + 8, "不放这件：沿用上一行", AMBER, 24, anchor="start"))
    lab.add(rich(tx, gy + 6, [("放这件：上一行往左 ", "", GREEN), ("w", "code", GREEN), (" 格", "", GREEN)], 24, anchor="start"))
    lab.add(rich(tx, gy + 38, [("那格的价值 + 这件的价值", "", GREEN), (" = 4 + 5 = 9", "code", GREEN)], 22, anchor="start"))
    lab.add(rich(tx, cy0 + 66, [("正在填 ", "", BLUE), ("dp[3][7]", "code", BLUE), (" = max(7, 9) = 9", "code", BLUE)], 22, anchor="start"))

    # ---------- 文字 ----------
    lab.add(text(60, 72, "0-1 背包：一行一行填表，每格只看上一行", BLUE, 38, anchor="start"))
    lab.add(rich(60, 124, [
        ("dp[i][c]", "code", GRAY), (" = 只考虑前 i 件、容量为 c 时的最大价值；行 = 物品 i，列 = 容量 c", "", GRAY),
    ], 22, anchor="start"))
    lab.add(rich(688, 700, [
        ("动态规划：大问题的答案由几个小问题的答案推出来；", "", INK), ("按顺序填表，保证依赖的格子先算好", "", BLUE),
    ], 32))
    lab.add(text(688, 742, "本例 3 件物品、容量 7：右下角 dp[3][7] = 9，选物品 2 和 3（重 3 + 4 = 7，值 4 + 5 = 9），恰好装满", GRAY, 24))
    return s
