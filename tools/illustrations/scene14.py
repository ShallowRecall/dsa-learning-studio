#!/usr/bin/env python3
"""第 14 张：Dijkstra 最短路径——离起点最近的点先“定稿”，再用它更新邻居（对应第 14 课与“最短路径”实验室）。"""
import heapq
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, PAPER, RED, Scene, arrow, badge, burst, check, circle, line, rect, rich, sparkles,
    text, text_width, xiaohei,
)

NAME = "14-dijkstra"
R = 26  # 顶点圆的半径

POS = {"A": (170, 412), "B": (390, 235), "C": (390, 590), "D": (620, 235), "E": (620, 590), "F": (802, 405)}
WEIGHT = {
    ("A", "B"): 4, ("A", "C"): 2, ("B", "C"): 1, ("B", "D"): 5, ("C", "D"): 8,
    ("C", "E"): 10, ("D", "E"): 2, ("D", "F"): 6, ("E", "F"): 3,
}
DIST = {"A": 0, "C": 2, "B": 3, "D": 8, "E": 10, "F": 13}  # 最终最短距离
ORDER = {"A": 1, "C": 2, "B": 3, "D": 4, "E": 5, "F": 6}  # 被定为最终结果的先后
TREE = [("A", "C"), ("C", "B"), ("B", "D"), ("D", "E"), ("E", "F")]  # 最短路径树：恰好是一条链
ASK = {"A", "C", "B", "D"}  # 题目问的 A → D 这一段画得更粗


def _dijkstra():
    """用堆自己算一遍，保证图上的数字是对的（邻居按字母序，结果可复现）。"""
    graph = {v: {} for v in POS}
    for (u, v), w in WEIGHT.items():
        graph[u][v] = w
        graph[v][u] = w
    dist, done, heap = {"A": 0}, [], [(0, "A")]
    while heap:
        d, u = heapq.heappop(heap)
        if u in done:
            continue
        done.append(u)
        for v, w in graph[u].items():
            if v not in dist or d + w < dist[v]:
                dist[v] = d + w
                heapq.heappush(heap, (dist[v], v))
    return dist, done


_calc_dist, _calc_order = _dijkstra()
assert _calc_dist == DIST and _calc_order == list(ORDER), (_calc_dist, _calc_order)


def _hop(a, b, width, head):
    """从 a 的圆边画到 b 的圆边的蓝色箭头。"""
    (x1, y1), (x2, y2) = POS[a], POS[b]
    length = math.hypot(x2 - x1, y2 - y1)
    ux, uy = (x2 - x1) / length, (y2 - y1) / length
    pad = R + 3
    return arrow(x1 + ux * pad, y1 + uy * pad, x2 - ux * (pad + 3), y2 - uy * (pad + 3), BLUE, width, head=head)


def _at(a, b, t, off=0.0):
    """a→b 连线上占 t 的点，再沿法线偏移 off。"""
    (x1, y1), (x2, y2) = POS[a], POS[b]
    dx, dy = x2 - x1, y2 - y1
    length = math.hypot(dx, dy)
    return (x1 + dx * t - dy / length * off, y1 + dy * t + dx / length * off)


def _weight(a, b, off, color=INK):
    """边上的权重：贴在线旁的小白圆里。"""
    x, y = _at(a, b, 0.5, off)
    return circle(x, y, 15, fill=PAPER, stroke="", width=0) + text(x, y + 9, WEIGHT[(a, b)] if (a, b) in WEIGHT else WEIGHT[(b, a)], color, 26, code=True)


def _pill_width(v):
    return 12 + 30 + 6 + text_width(f"最短 {DIST[v]}", 22) + 14


def _dist_pill(cx, cy, v):
    """顶点旁的牌子：左边圆号码 = 被定为最终结果的先后，右边 = 最终最短距离。

    cx < 0 表示“贴着顶点右侧放”：以顶点圆的右边缘为牌子的左端（F 用，避免牌子伸到右边的便签上）。
    """
    label = f"最短 {DIST[v]}"
    w = _pill_width(v)
    x = POS[v][0] + R + 8 if cx < 0 else cx - w / 2
    return (
        rect(x, cy - 19, w, 38, fill="#f7faff", stroke=BLUE, width=2.6, rx=19)
        + badge(x + 12 + 15, cy, ORDER[v], AMBER, r=15, size=22)
        + text(x + 12 + 30 + 6, cy + 8, label, BLUE, 22, anchor="start")
    )


def draw() -> Scene:
    s = Scene()
    art = s.layer()

    # ---------- 图：不在最短路径树上的边画细灰线 ----------
    for (u, v), w in WEIGHT.items():
        if (u, v) not in TREE and (v, u) not in TREE:
            art.add(line([POS[u], POS[v]], GRAY, 3.2))
    # 最短路径树（蓝）；题目问的 A → C → B → D 更粗
    for u, v in TREE:
        if u in ASK and v in ASK:
            art.add(_hop(u, v, 7, 21))
        else:
            art.add(_hop(u, v, 4.6, 17))

    # 权重
    art.add(_weight("A", "B", -22))
    art.add(_weight("A", "C", 22, BLUE))
    art.add(_weight("B", "C", 24, BLUE))
    art.add(_weight("B", "D", -26, BLUE))
    art.add(_weight("C", "D", -24))
    art.add(_weight("C", "E", 28))
    art.add(_weight("D", "E", 26, BLUE))
    art.add(_weight("D", "F", -24))
    art.add(_weight("E", "F", 24, BLUE))

    # 顶点
    for v, (x, y) in POS.items():
        art.add(circle(x, y, R, fill=PAPER, stroke=INK, width=3.6) + text(x, y + 9, v, INK, 26, code=True))

    # 小黑 A：站在起点旁举着灯（照亮从 A 出发的路）
    art.add(xiaohei(92, 385, 92, pose="up", gaze=(-0.5, 0.6), mouth="smile", flip=True))
    lamp = (137, 328)
    art.add(line([(134, 350), (lamp[0], lamp[1] + 11)], INK, 3))
    art.add(burst(lamp[0], lamp[1], AMBER, size=24, count=8, width=3))
    art.add(circle(lamp[0], lamp[1], 10, fill=AMBER))
    # 小黑 B：在 D 旁边欢呼（A 到 D 的最短路算出来了）
    art.add(xiaohei(737, 205, 96, pose="cheer", gaze=(-0.6, 0.5), mouth="smile"))
    art.add(sparkles([(700, 128), (776, 136), (738, 112)], AMBER, size=9, width=3))

    # 右侧两张便签（便签 2 比较高：下半截是粗 / 细箭头的图例）
    art.add(rect(1000, 150, 336, 186, fill="#f7faff", stroke=BLUE, width=3, rx=16))
    art.add(rect(1000, 356, 336, 300, fill=PAPER, stroke=BLUE, width=3, rx=16))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "Dijkstra：离起点最近的点，先定为最终结果", BLUE, 38, anchor="start"))

    # 牌子
    lab.add(_dist_pill(152, 477, "A"))
    lab.add(_dist_pill(390, 182, "B"))
    lab.add(_dist_pill(390, 643, "C"))
    lab.add(_dist_pill(620, 182, "D"))
    lab.add(_dist_pill(620, 643, "E"))
    lab.add(_dist_pill(-1, 405, "F"))  # 贴在 F 的右侧

    # 便签 1：每一轮做什么
    lab.add(text(1020, 186, "每一轮：", INK, 24, anchor="start"))
    lab.add(text(1020, 222, "取“当前距离最小”", BLUE, 24, anchor="start"))
    lab.add(text(1020, 254, "的点定为最终结果，", BLUE, 24, anchor="start"))
    lab.add(text(1020, 286, "再更新它的邻居", BLUE, 24, anchor="start"))
    lab.add(text(1020, 320, "O((V + E) log V)", INK, 24, anchor="start", code=True))
    # 便签 2：A 到 D 怎么走最短；末尾两行灰字说明粗 / 细两种蓝箭头各是什么
    lab.add(text(1020, 394, "A 到 D 最短怎么走？", INK, 24, anchor="start"))
    lab.add(text(1020, 434, "A → C → B → D", BLUE, 26, anchor="start", code=True))
    lab.add(text(1020, 474, "2 + 1 + 5 = 8", BLUE, 26, anchor="start", code=True))
    art.add(check(1020 + text_width("2 + 1 + 5 = 8", 26, True) + 26, 466, size=13, color=GREEN, width=4.5))
    lab.add(rich(1020, 514, [("比直走 ", "", INK), ("A → B → D", "code", GRAY), (" 更短：", "", INK)], 24, anchor="start"))
    lab.add(text(1020, 550, "4 + 5 = 9", GRAY, 24, anchor="start", code=True))
    lab.add(rich(1020, 590, [("粗箭头：题目问的 ", "", GRAY), ("A → D", "code", GRAY)], 22, anchor="start"))
    lab.add(rich(1020, 624, [("细箭头：到 ", "", GRAY), ("E、F", "code", GRAY), (" 的最短路", "", GRAY)], 22, anchor="start"))

    # 底部结论
    lab.add(rich(688, 702, [("Dijkstra", "code", INK), (" 是贪心：离起点最近的点先确定；", "", INK), ("边权不能为负", "", RED)], 32))
    lab.add(rich(688, 742, [
        ("F", "code", GRAY), (" 先被 ", "", GRAY), ("D", "code", GRAY), (" 更新成 ", "", GRAY), ("8 + 6 = 14", "code", GRAY),
        ("，等 ", "", GRAY), ("E", "code", GRAY), (" 确定后又改成 ", "", GRAY), ("10 + 3 = 13", "code", GRAY),
        ("：暂定的距离会被更短的路改写", "", GRAY),
    ], 24))
    return s
