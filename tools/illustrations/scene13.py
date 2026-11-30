#!/usr/bin/env python3
"""第 13 张：图的 BFS（像水波一圈圈扩散）与 DFS（拉着绳子走迷宫）（对应第 13 课与“图遍历”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, INK, PAPER, Scene, arrow, badge, circle, curve, ellipse, ground, line, path, pt, rect, rich,
    sweat, text, text_width, xiaohei,
)

NAME = "13-graph-bfs-dfs"
WATER = "#e8f1fc"  # 水面（蓝色极淡）

EDGES = [(0, 1), (0, 2), (1, 3), (1, 4), (2, 5), (2, 6), (3, 7), (4, 7), (5, 7)]
LAYER = {0: 0, 1: 1, 2: 1, 3: 2, 4: 2, 5: 2, 6: 2, 7: 3}
R = 22  # 顶点圆的半径

# ---------- 左图 BFS：起点 0 在圆心，同一层的顶点落在同一圈涟漪（椭圆）上 ----------
BC = (372.0, 372.0)  # 起点即涟漪圆心
RIPPLE = ((112.0, 72.0), (212.0, 150.0), (300.0, 205.0))  # 第 1~3 层涟漪的半轴
BFS_ANGLE = {1: 180, 2: 52, 3: 222, 4: 158, 5: 352, 6: 78, 7: 265}  # 各顶点在所在涟漪上的参数角
BFS = {0: BC}
for _v, _deg in BFS_ANGLE.items():
    _rx, _ry = RIPPLE[LAYER[_v] - 1]
    BFS[_v] = (BC[0] + _rx * math.cos(math.radians(_deg)), BC[1] + _ry * math.sin(math.radians(_deg)))
# 号码牌贴在哪一侧：避开所有的边
BFS_BADGE = {0: (-21, 25), 1: (21, -21), 2: (21, 21), 3: (-24, -14), 4: (-21, 21), 5: (21, -21), 6: (21, 20), 7: (21, -21)}

# ---------- 右图 DFS：同一张图换一种摆法，让“一条路走到黑”的 0→1→3→7→4 一眼看清 ----------
DFS = {
    0: (860, 290), 1: (860, 402), 3: (1018, 402), 7: (1176, 402), 4: (1018, 520),
    5: (1176, 290), 2: (1018, 198), 6: (896, 176),
}
# 邻居按编号从小到大：先沿 0→1→3→7→4 走到头，退回 7，再换 5→2→6
WALKED = [(0, 1), (1, 3), (3, 7), (7, 4)]
DETOUR = [(7, 5), (5, 2), (2, 6)]
BACK_BEND = -70  # “回退”虚线从 4 弯到 7 的外侧
HEI = (1132, 540)  # DFS 的小黑：站在死路 4 旁边


def _node(pos, label, r=R, fill=PAPER, color=INK):
    x, y = pos
    return circle(x, y, r, fill=fill, stroke=INK, width=3.6) + text(x, y + 9, label, color, 26, code=True)


def _edges(pos):
    return "".join(line([pos[u], pos[v]], GRAY, 3.2) for u, v in EDGES)


def _hop(pos, a, b, color, width=5.4, dashed=False, bend=0):
    """从 a 的圆边画到 b 的圆边的箭头；返回 (svg, 起终点坐标)。"""
    (x1, y1), (x2, y2) = pos[a], pos[b]
    length = math.hypot(x2 - x1, y2 - y1)
    ux, uy = (x2 - x1) / length, (y2 - y1) / length
    pad = R + 4
    x1, y1, x2, y2 = x1 + ux * pad, y1 + uy * pad, x2 - ux * (pad + 2), y2 - uy * (pad + 2)
    return arrow(x1, y1, x2, y2, color, width, bend=bend, dashed=dashed, head=16), (x1, y1, x2, y2)


def _at(pos, a, b, t, off=0.0):
    """a→b 连线上占 t 的点，再沿法线偏移 off。水平边 off>0 偏向下，竖直向下的边 off>0 偏向左。"""
    (x1, y1), (x2, y2) = pos[a], pos[b]
    dx, dy = x2 - x1, y2 - y1
    length = math.hypot(dx, dy)
    return (x1 + dx * t - dy / length * off, y1 + dy * t + dx / length * off)


def _bent_mid(x1, y1, x2, y2, bend, t=0.5):
    """带 bend 的箭头曲线上 t 处的点（与 illu.arrow 的画法一致）。"""
    mx, my = (x1 + x2) / 2, (y1 + y2) / 2
    dx, dy = x2 - x1, y2 - y1
    length = math.hypot(dx, dy)
    cx, cy = mx - dy / length * bend, my + dx / length * bend
    return ((1 - t) ** 2 * x1 + 2 * (1 - t) * t * cx + t * t * x2, (1 - t) ** 2 * y1 + 2 * (1 - t) * t * cy + t * t * y2)


def _lerp(p, q, t):
    return (p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t)


def _pill(cx, cy, label, color, size=22):
    """写在曲线上的一小块白底标签（把线断开）。"""
    w = text_width(label, size) + 16
    return rect(cx - w / 2, cy - size * 0.72, w, size * 1.44, fill=PAPER, stroke=color, width=2.2, rx=size * 0.72) + text(
        cx, cy + size * 0.36, label, color, size
    )


def draw() -> Scene:
    s = Scene()
    art = s.layer()

    # ================= 左图：BFS 水波扩散 =================
    art.add(ellipse(BC[0], BC[1], RIPPLE[2][0], RIPPLE[2][1], fill=WATER, stroke="", width=0))
    for rx, ry in RIPPLE:
        pts = [(BC[0] + rx * math.cos(2 * math.pi * i / 48), BC[1] + ry * math.sin(2 * math.pi * i / 48)) for i in range(48)]
        art.add(curve(pts, BLUE, 3.2, dashed=True, closed=True))
    art.add(_edges(BFS))
    for v in range(1, 8):
        art.add(_node(BFS[v], v))
    art.add(_node(BFS[0], 0, r=24, fill=BLUE, color=PAPER))  # 起点

    # 小黑站在起点旁，往水里丢石子：石子正落向 0，溅起两滴水花
    art.add(xiaohei(434, 306, 100, pose="up", gaze=(-0.6, 0.6), mouth="o"))
    art.add(line([(388, 284), (378, 338)], GRAY, 2.2, dashed=True))
    art.add(circle(381, 318, 6, fill=INK))
    art.add(sweat(339, 353, BLUE, size=7))
    art.add(sweat(405, 351, BLUE, size=7))

    # ================= 右图：DFS 拉着绳子走迷宫 =================
    art.add(_edges(DFS))
    # 绳子：从起点沿走过的路一直牵到小黑手里（画在箭头旁边，顶点压住拐弯处）
    rope = [DFS[0], _at(DFS, 0, 1, 0.5, -18), DFS[1], _at(DFS, 1, 3, 0.5, -27), DFS[3], _at(DFS, 3, 7, 0.5, -27), DFS[7]]
    art.add(curve(rope, INK, 2.6))
    art.add(curve([DFS[7], _at(DFS, 7, 4, 0.5, -36), DFS[4]], INK, 2.6))
    hand = (HEI[0] - 0.44 * 90, HEI[1] + 0.22 * 90)  # 小黑前面的那只手
    ctrl = (_lerp(DFS[4], hand, 0.55)[0], DFS[4][1] + 36)  # 绳子从 4 垂到手上
    art.add(path(f"M{pt(*DFS[4])} Q{pt(*ctrl)} {pt(*hand)}", "none", INK, 2.6))

    # 走到头：退回去（灰色虚线）
    back, (bx1, by1, bx2, by2) = _hop(DFS, 4, 7, GRAY, 3.6, dashed=True, bend=BACK_BEND)
    art.add(back)
    # 已经走过的四步（实线）+ 退回来之后换的路（虚线）
    mids = []
    for a, b in WALKED:
        svg, (x1, y1, x2, y2) = _hop(DFS, a, b, AMBER)
        art.add(svg)
        mids.append(_lerp((x1, y1), (x2, y2), 0.5))
    for a, b in DETOUR:
        svg, (x1, y1, x2, y2) = _hop(DFS, a, b, AMBER, dashed=True)
        art.add(svg)
        mids.append(_lerp((x1, y1), (x2, y2), 0.5))
    # ④ 的牌子挪向 7 一侧，给“回退”留位置
    (x1, y1), (x2, y2) = DFS[4], DFS[7]
    ux, uy = (x2 - x1) / math.hypot(x2 - x1, y2 - y1), (y2 - y1) / math.hypot(x2 - x1, y2 - y1)
    mids[3] = _lerp((x1 + ux * (R + 4), y1 + uy * (R + 4)), (x2 - ux * (R + 6), y2 - uy * (R + 6)), 0.62)
    for v in DFS:
        art.add(_node(DFS[v], v))
    art.add(xiaohei(HEI[0], HEI[1], 90, pose="hold", gaze=(-0.6, -0.6), mouth="o"))
    art.add(ground(HEI[0] - 70, HEI[0] + 80, HEI[1] + 58))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "图的遍历：BFS 像水波，DFS 像走迷宫", BLUE, 38, anchor="start"))

    # 左图
    lab.add(text(60, 128, "BFS 广度优先", BLUE, 28, anchor="start"))
    lab.add(text(60, 162, "号码 = 离起点的层数", GRAY, 22, anchor="start"))
    for v in range(8):
        dx, dy = BFS_BADGE[v]
        lab.add(badge(BFS[v][0] + dx, BFS[v][1] + dy, LAYER[v], BLUE, r=16, size=22))
    lab.add(text(372, 626, "用队列，一层一层向外扩散", BLUE, 26))
    lab.add(rich(372, 654, [("无权图的最短路径", "", BLUE), ("：第一次到达就是最少步数", "", INK)], 24))

    # 右图
    lab.add(text(720, 128, "DFS 深度优先", AMBER, 28, anchor="start"))
    for i, (mx, my) in enumerate(mids, 1):
        lab.add(badge(mx, my, i, AMBER, r=16, size=22))
    lab.add(_pill(*_bent_mid(bx1, by1, bx2, by2, BACK_BEND, 0.4), "回退", GRAY))
    lab.add(text(1018, 626, "用栈 / 递归，走到头再退回来换一条路", AMBER, 26))
    lab.add(rich(1004, 654, [("邻居小编号优先：", "", INK), ("0 → 1 → 3 → 7 → 4 → 5 → 2 → 6", "code", AMBER)], 24))
    lab.add(text(1018, 296, "绳子记下走过的路", GRAY, 22))
    lab.add(text(1018, 324, "顺着它就能退回来", GRAY, 22))

    # 底部结论
    lab.add(rich(688, 702, [("BFS", "code", BLUE), (" 像水波扩散（队列），", "", INK), ("DFS", "code", AMBER), (" 像走迷宫（栈）", "", INK)], 32))
    lab.add(rich(688, 742, [("每个顶点、每条边只处理一次：", "", GRAY), ("O(V + E)", "code", GRAY)], 24))
    return s
