#!/usr/bin/env python3
"""第 10 张：二叉树的三种遍历——同一条绕树路线，三种“访问根”的时机（对应第 10 课与“二叉树遍历”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, INK, PAPER, Scene, badge, circle, line, rich, text, xiaohei,
)

NAME = "10-tree-traversal"
TEAL = "#0891b2"
PRE, IN, POST = BLUE, TEAL, AMBER      # 三种遍历各自的路线颜色

# 7 个节点的完全二叉树（层序 4 2 6 1 3 5 7），每个节点都是左右孩子的中点
R = 30.0                               # 节点半径
DY, DX = 128.0, 80.0
ROOT = (430.0, 270.0)
POS = {
    4: ROOT,
    2: (ROOT[0] - 2 * DX, ROOT[1] + DY), 6: (ROOT[0] + 2 * DX, ROOT[1] + DY),
    1: (ROOT[0] - 3 * DX, ROOT[1] + 2 * DY), 3: (ROOT[0] - DX, ROOT[1] + 2 * DY),
    5: (ROOT[0] + DX, ROOT[1] + 2 * DY), 7: (ROOT[0] + 3 * DX, ROOT[1] + 2 * DY),
}
EDGES = [(4, 2), (4, 6), (2, 1), (2, 3), (6, 5), (6, 7)]
PAD_R, PAD_W = R + 26.0, 10.0          # 路线离节点边缘 / 离边的距离


def _outline(r_pad: float, w_pad: float, step: float = 2.0) -> list:
    """树骨架（节点圆 + 边条）向外撑开后的外轮廓：一条闭合折线（marching squares 求等值线）。"""
    xs = [p[0] for p in POS.values()]
    ys = [p[1] for p in POS.values()]
    m = r_pad + 8
    x0, y0 = min(xs) - m, min(ys) - m
    nx = int((max(xs) - min(xs) + 2 * m) / step) + 1
    ny = int((max(ys) - min(ys) + 2 * m) / step) + 1
    segs = [(POS[a], POS[b]) for a, b in EDGES]

    def field(x: float, y: float) -> float:
        best = min(math.hypot(x - cx, y - cy) - r_pad for cx, cy in POS.values())
        for (ax, ay), (bx, by) in segs:
            dx, dy = bx - ax, by - ay
            t = ((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy)
            t = 0.0 if t < 0.0 else (1.0 if t > 1.0 else t)
            d = math.hypot(x - ax - t * dx, y - ay - t * dy) - w_pad
            if d < best:
                best = d
        return best

    g = [[field(x0 + i * step, y0 + j * step) for i in range(nx)] for j in range(ny)]
    # 16 种情形下等值线穿过单元格的哪两条边（方向统一：图形在行进方向的同一侧）
    corners = [(0, 0), (1, 0), (1, 1), (0, 1)]
    edge_pts = {0: ((0, 0), (1, 0)), 1: ((1, 0), (1, 1)), 2: ((0, 1), (1, 1)), 3: ((0, 0), (0, 1))}
    table = {1: [(3, 0)], 2: [(0, 1)], 3: [(3, 1)], 4: [(1, 2)], 5: [(3, 0), (1, 2)], 6: [(0, 2)], 7: [(3, 2)],
             8: [(2, 3)], 9: [(2, 0)], 10: [(0, 1), (2, 3)], 11: [(2, 1)], 12: [(1, 3)], 13: [(1, 0)], 14: [(0, 3)]}

    def cross(i: int, j: int, e: int):
        (ax, ay), (bx, by) = edge_pts[e]
        va, vb = g[j + ay][i + ax], g[j + by][i + bx]
        t = va / (va - vb)
        return (x0 + (i + ax + (bx - ax) * t) * step, y0 + (j + ay + (by - ay) * t) * step)

    nxt: dict = {}
    for j in range(ny - 1):
        for i in range(nx - 1):
            case = sum((1 << k) for k, (cx, cy) in enumerate(corners) if g[j + cy][i + cx] < 0)
            for e1, e2 in table.get(case, ()):
                p, q = cross(i, j, e1), cross(i, j, e2)
                nxt.setdefault((round(p[0], 3), round(p[1], 3)), []).append(q)

    loops = []
    while nxt:
        start = next(iter(nxt))
        loop, cur = [], start
        while cur in nxt:
            q = nxt[cur].pop()
            if not nxt[cur]:
                del nxt[cur]
            loop.append(cur)
            cur = (round(q[0], 3), round(q[1], 3))
        loops.append(loop)
    loop = max(loops, key=len)
    return [(x, y) for x, y in loop]


def _simplify(points: list, tol: float) -> list:
    """Douglas-Peucker 抽稀（迭代实现）。"""
    keep = [False] * len(points)
    keep[0] = keep[-1] = True
    stack = [(0, len(points) - 1)]
    while stack:
        a, b = stack.pop()
        if b - a < 2:
            continue
        (x1, y1), (x2, y2) = points[a], points[b]
        dx, dy = x2 - x1, y2 - y1
        norm = math.hypot(dx, dy) or 1e-9
        best, idx = 0.0, -1
        for k in range(a + 1, b):
            d = abs((points[k][0] - x1) * dy - (points[k][1] - y1) * dx) / norm
            if d > best:
                best, idx = d, k
        if best > tol:
            keep[idx] = True
            stack.append((a, idx))
            stack.append((idx, b))
    return [p for p, k in zip(points, keep) if k]


def _nearest(points: list, target):
    return min(range(len(points)), key=lambda k: (points[k][0] - target[0]) ** 2 + (points[k][1] - target[1]) ** 2)


def _route():
    """绕树路线：从根的正上方出发，先向左，贴着树逆时针绕一圈；返回 (路线点, 根的三个时刻在下标上的位置)。"""
    pts = _simplify(_outline(PAD_R, PAD_W), 1.2)
    i0 = _nearest(pts, (ROOT[0], ROOT[1] - PAD_R))
    pts = pts[i0:] + pts[: i0 + 1]
    if pts[1][0] > pts[0][0]:
        pts = pts[::-1]
        i0 = 0
    rx, ry = ROOT
    i_l = _nearest(pts, (rx - PAD_R, ry))       # 从左边经过根 → 前序在这里记下根
    i_b = _nearest(pts, (rx, ry + PAD_R))       # 从下面经过根 → 中序
    i_r = _nearest(pts, (rx + PAD_R, ry))       # 从右边经过根 → 后序
    return pts, i_l, i_b, i_r


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    lab = s.layer(rough=False)

    # ---------- 树 ----------
    for a, b in EDGES:
        art.add(line([POS[a], POS[b]], INK, 3.6))

    # ---------- 绕树路线：一条线，按“走到哪儿才记下根”染成三段 ----------
    pts, i_l, i_b, i_r = _route()
    art.add(line(pts[i_r:], GRAY, 3.2, dashed=True))
    art.add(line(pts[i_b:i_r + 1], POST, 4.2, dashed=True))
    art.add(line(pts[i_l:i_b + 1], IN, 4.2, dashed=True))
    art.add(line(pts[: i_l + 1], PRE, 4.2, dashed=True))

    for v, (cx, cy) in POS.items():
        art.add(circle(cx, cy, R, fill=PAPER, stroke=INK, width=3.6))
        lab.add(text(cx, cy + 28 * 0.36, v, INK, 28, code=True))

    # 根以外每个节点的三个“经过时刻”：左侧（蓝点）、下方（青点）、右侧（橙点）
    for v, (cx, cy) in POS.items():
        if v == 4:
            continue
        for color, target in ((PRE, (cx - PAD_R, cy)), (IN, (cx, cy + PAD_R)), (POST, (cx + PAD_R, cy))):
            k = _nearest(pts, target)
            art.add(circle(pts[k][0], pts[k][1], 6.5, fill=color))
    # 根的三个时刻直接写上“它是第几个被记下的”
    for color, idx, num in ((PRE, i_l, "1"), (IN, i_b, "4"), (POST, i_r, "7")):
        art.add(badge(pts[idx][0], pts[idx][1], num, color, r=18, size=24))

    # 小黑站在路线起点（根的正上方），指着前方：沿路线往左走
    hx = ROOT[0] - 26
    art.add(xiaohei(hx, ROOT[1] - PAD_R + 3 - 0.615 * 100, 100, pose="point_l", gaze=(-0.9, 0.6), mouth="smile"))

    # ---------- 右侧：三种遍历 ----------
    x0 = 800.0
    rows = [
        (236, PRE, "前序", "4 2 1 3 6 5 7", "", "刚走到根就记下（根 → 左 → 右）", BLUE),
        (356, IN, "中序", "1 2 3 4 5 6 7", "（升序！）", "逛完左子树回来记（左 → 根 → 右）", TEAL),
        (476, POST, "后序", "1 3 2 5 7 6 4", "", "左右都逛完才记（左 → 右 → 根）", AMBER),
    ]
    for y, color, name, seq, tail, note, ink in rows:
        art.add(badge(x0 - 18, y - 10, {"前序": "1", "中序": "4", "后序": "7"}[name], color, r=18, size=24))
        runs = [(name, "", ink), ("  " + seq, "code", ink)] + ([(tail, "", ink)] if tail else [])
        lab.add(rich(x0 + 16, y, runs, 30, anchor="start"))
        lab.add(text(x0 - 18, y + 36, note, GRAY, 24, anchor="start"))

    # ---------- 文字 ----------
    lab.add(text(60, 72, "二叉树遍历：同一条绕树路线，三种“访问根”的时机", BLUE, 38, anchor="start"))
    lab.add(text(60, 614, "虚线 = 贴着树绕一圈的路线：从根的左上方出发，先往左下走，再绕回来", GRAY, 24, anchor="start"))
    lab.add(text(60, 648, "彩色圆点 = 路线经过每个节点的三个时刻（左侧 · 下方 · 右侧）；同色点按路线顺序读，就是那种遍历", GRAY, 24, anchor="start"))
    lab.add(rich(688, 702, [
        ("三种遍历只是“访问根”的时机不同：", "", INK), ("根在前", "", PRE), ("、", "", INK),
        ("根在中间", "", IN), ("、", "", INK), ("根在最后", "", POST),
    ], 32))
    return s
