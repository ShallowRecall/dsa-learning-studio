#!/usr/bin/env python3
"""第 6 张：哈希冲突与扩容——键挤进同一个桶就挂成链表，表太满就扩容重新散列（对应第 06 课与“哈希冲突与扩容”实验室）。"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    BLUE, GRAY, GREEN, INK, PAPER, RED, Scene, arrow, circle, ground, path, rect, rich, shape, sweat, text, xiaohei,
)

NAME = "06-hash-collision"

KEYS = (1, 9, 17)
BUCKET_Y, BUCKET_H = 356.0, 50.0  # 桶的顶边 / 高
NODE_H = 32.0  # 链表节点的高


def _machine(cx: float, formula: str) -> str:
    """哈希机：上面是漏斗（键倒进去），下面是写公式的机身。"""
    out = [shape([(cx - 70, 210), (cx + 70, 210), (cx + 130, 240), (cx - 130, 240)], fill="#f4f4f4", stroke=INK, width=3.4)]
    out.append(rect(cx - 130, 240, 260, 60, fill=PAPER, stroke=INK, width=3.6, rx=8))
    out.append(text(cx, 279, formula, INK, 26, code=True))
    for kx, key in zip((cx - 60, cx, cx + 60), KEYS):
        out.append(arrow(kx, 199, kx, 207, INK, 3.4, head=8))
        out.append(circle(kx, 176, 17, fill=PAPER, stroke=INK, width=3.2))
        out.append(text(kx, 184, key, INK, 22, code=True))
    return "".join(out)


def _table(x0: float, pitch: float, width: float, count: int) -> str:
    """一排开口朝上的桶，下标写在桶底。"""
    out = []
    for i in range(count):
        x = x0 + pitch * i
        out.append(path(f"M{x:.0f},{BUCKET_Y + BUCKET_H:.0f} L{x:.0f},{BUCKET_Y:.0f} L{x + width:.0f},{BUCKET_Y:.0f} L{x + width:.0f},{BUCKET_Y + BUCKET_H:.0f}", "none", INK, 3.4))
        out.append(text(x + width / 2, BUCKET_Y + BUCKET_H - 9, i, GRAY, 22))
    return "".join(out)


def _chain(x0: float, width: float, values: tuple, color: str = INK, size: float = 26) -> str:
    """挂在桶下面的链表：一个节点一个键，自上而下用箭头串起来。"""
    cx, y = x0 + width / 2, BUCKET_Y + BUCKET_H
    out = []
    for value in values:
        out.append(arrow(cx, y + 2, cx, y + 12, color, 3.4, head=8))
        y += 12
        out.append(rect(x0, y, width, NODE_H, fill=PAPER, stroke=color, width=3.2, rx=7))
        out.append(text(cx, y + NODE_H / 2 + 8, value, color, size, code=True))
        y += NODE_H + 10
    return "".join(out)


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    drop = BUCKET_Y - 6  # 落桶箭头的终点高度

    # ---------- 左（红）：容量 8，1、9、17 都落进 1 号桶 ----------
    left_b1 = 150.0  # 1 号桶的左边缘
    art.add(_machine(180, "hash = key % 8"))
    art.add(_table(90, 60, 56, 8))
    art.add(arrow(180, 304, left_b1 + 28, drop, RED, 4))
    art.add(_chain(left_b1, 56, KEYS, color=RED))
    art.add(ground(300, 660, 565))
    art.add(xiaohei(410, 489, 120, pose="shrug", gaze=(-0.9, 0.4), mouth="o"))
    art.add(sweat(452, 436, size=10))

    # ---------- 右（蓝）：容量翻倍到 16，重新散列：1、17 → 1 号桶，9 → 9 号桶 ----------
    pitch, width = 37.5, 35.0
    right_b1, right_b9 = 716.0, 716.0 + pitch * 9
    art.add(_machine(840, "hash = key % 16"))
    art.add(_table(716, pitch, width, 16))
    art.add(arrow(826, 304, right_b1 + width / 2, drop, BLUE, 4))
    art.add(arrow(854, 304, right_b9 + width / 2, drop, BLUE, 4))
    art.add(_chain(right_b1, width, (1, 17), color=BLUE, size=22))
    art.add(_chain(right_b9, width, (9,), color=BLUE, size=22))
    art.add(ground(1190, 1320, 550))
    art.add(xiaohei(1255, 482, 108, pose="cheer", gaze=(-0.6, -0.6), mouth="smile"))
    art.add(rect(1000, 200, 330, 100, fill="#eef4fc", stroke=BLUE, width=2.8, rx=12))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "哈希冲突与扩容：链太长，就换张更大的表", BLUE, 38, anchor="start"))
    lab.add(text(60, 144, "容量 8：3 个键挤进 1 号桶", RED, 28, anchor="start"))
    lab.add(text(720, 144, "容量 16：重新散列，链变短了", BLUE, 28, anchor="start"))
    lab.add(text(198, 338, "1、9、17", RED, 22, anchor="start"))
    lab.add(text(760, 338, "1、17", BLUE, 22, anchor="end"))
    lab.add(text(right_b9 + width / 2 + 8, 338, "9", BLUE, 22, anchor="start"))

    lab.add(rich(1165, 240, [("负载因子 = ", "", BLUE), ("元素数 / 容量", "code", BLUE)], 24))
    lab.add(rich(1165, 280, [("> 0.75 → ", "code", BLUE), ("扩容 ×2", "", BLUE)], 24))

    lab.add(text(360, 600, "冲突：不同的键落进同一个桶 → 挂成链表", RED, 26))
    lab.add(text(360, 638, "链长 3，查 17 最多要比 3 次", GRAY, 24))
    lab.add(text(1023, 600, "重新散列后：1、17 在 1 号桶，9 在 9 号桶", BLUE, 26))
    lab.add(rich(1023, 638, [("17 % 16 = 1", "code", BLUE), ("，仍与 1 冲突 —— 正常现象", "", BLUE)], 26))

    lab.add(rich(688, 700, [("装得太满就", "", INK), ("扩容并重新散列", "", BLUE), ("，让每条链保持很短 → ", "", INK), ("平均 O(1)", "code", GREEN)], 32))
    lab.add(text(688, 742, "图中只画 3 个键示意：容量 8 时，装到第 7 个元素（7 > 8 × 0.75）才扩容", GRAY, 24))
    return s
