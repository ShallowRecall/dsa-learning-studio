#!/usr/bin/env python3
"""第 7 张：递归树——朴素递归算 fib(5) 时把子问题重复算了很多遍（对应第 07 课与“递归调用栈”实验室）。"""
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from illu import (  # noqa: E402
    AMBER, BLUE, GRAY, GREEN, INK, PAPER, RED, Scene, arrow, bubble, circle, ellipse, ground, line, rect, rich, sweat, text,
    xiaohei, zigzag,
)

NAME = "07-recursion-tree"

R = 34.0  # 树节点半径
LEVEL_Y = (150.0, 250.0, 350.0, 450.0, 550.0)  # 第 0~4 层的纵坐标
SLOT0, SLOT = 330.0, 75.0  # 叶子槽位：最左一片叶子的横坐标 / 间距
RED_FILL, GRAY_FILL = "#fdecec", "#f4f4f4"
STACK_X = 205.0  # 小黑扛着的调用栈的中心（再往右，举起的手臂会压住最左那片 fib(1) 叶子）
CHAIN = ("fib(5)", "fib(4)", "fib(3)", "fib(2)", "fib(1)")  # 记忆化后只剩的那条链


def _layout(n: int, level: int, slot: int) -> tuple:
    """递归树的中序布局：叶子从左到右各占一个槽位，父节点居子节点中间。返回 (节点, 下一个空槽位)。"""
    node = {"n": n, "level": level, "x": 0.0, "children": []}
    if n <= 1:
        node["x"] = SLOT0 + SLOT * slot
        return node, slot + 1
    left, slot = _layout(n - 1, level + 1, slot)
    right, slot = _layout(n - 2, level + 1, slot)
    node["children"] = [left, right]
    node["x"] = (left["x"] + right["x"]) / 2
    return node, slot


def _walk(node: dict, out: list) -> None:
    out.append(node)
    for child in node["children"]:
        _walk(child, out)


def _edge(parent: dict, child: dict, color: str, width: float) -> str:
    """父节点圆周到子节点圆周的连线。"""
    px, py = parent["x"], LEVEL_Y[parent["level"]]
    cx, cy = child["x"], LEVEL_Y[child["level"]]
    length = math.hypot(cx - px, cy - py)
    ux, uy = (cx - px) / length, (cy - py) / length
    return line([(px + ux * (R + 1), py + uy * (R + 1)), (cx - ux * (R + 5), cy - uy * (R + 5))], color, width)


def _style(node: dict) -> tuple:
    """节点配色：红 = 重复出现的子问题，灰 = 边界情况，白 = 只出现一次的。"""
    if node["n"] in (2, 3):
        return RED_FILL, RED, RED
    if node["n"] <= 1:
        return GRAY_FILL, GRAY, INK
    return PAPER, INK, INK


def _node_label(x: float, y: float, n: int, color: str) -> str:
    """圆内的两行标签：fib / (n)。"""
    return text(x, y - 3, "fib", color, 22, code=True) + text(x, y + 19, f"({n})", color, 22, code=True)


def draw() -> Scene:
    s = Scene()
    art = s.layer()
    root, _ = _layout(5, 0, 0)
    nodes: list = []
    _walk(root, nodes)
    spine = []  # 最左边那条深路径：fib(5) → fib(4) → fib(3) → fib(2) → fib(1)
    cur = root
    while cur["children"]:
        spine.append(cur)
        cur = cur["children"][0]
    spine.append(cur)

    # ---------- 树的边 ----------
    for node in nodes:
        for child in node["children"]:
            on_spine = node in spine and child in spine
            art.add(_edge(node, child, AMBER if on_spine else INK, 5.6 if on_spine else 3.2))

    # ---------- 树的节点 ----------
    for node in nodes:
        fill, stroke, color = _style(node)
        x, y = node["x"], LEVEL_Y[node["level"]]
        art.add(circle(x, y, R, fill=fill, stroke=stroke, width=3.4))
        if node["n"] in (2, 3):  # 重复的子问题：加一个感叹号
            art.add(text(x + R + 15, y - R + 8, "!", RED, 34))

    # ---------- 小黑：扛着 5 层调用栈，走在最深的那条路径旁 ----------
    art.add(ground(105, 277, 605))
    art.add(xiaohei(STACK_X, 530, 118, pose="up", gaze=(0.7, -0.9), mouth="o"))
    for k, name in enumerate(CHAIN):  # 自下而上：fib(5) 在栈底，fib(1) 在栈顶
        py = 470.0 - 26.0 * k
        art.add(ellipse(STACK_X, py, 64, 12, fill="#fdf3e3", stroke=AMBER, width=3))
        art.add(text(STACK_X, py + 8, name, AMBER, 22, code=True))
    art.add(zigzag(133, 500, RED, size=12, count=4))
    art.add(sweat(259, 496, size=9))
    art.add(bubble(900, 168, 180, 60, "重复计算！", RED, 26, tail="bl"))

    # ---------- 右下：备忘录 + 记忆化后的“树”只剩一条链 ----------
    for row, top in enumerate((334.0, 368.0)):
        for j in range(6):
            art.add(rect(1050 + 46 * j, top, 46, 34, fill="#f7faff" if row else PAPER, stroke=BLUE if row else INK, width=2.6, rx=6))
    for k in range(len(CHAIN)):
        top = 446.0 + 42.0 * k
        art.add(rect(1240, top, 92, 30, fill="#eef4fc", stroke=BLUE, width=3, rx=14))
        if k < len(CHAIN) - 1:
            art.add(arrow(1286, top + 31, 1286, top + 41, BLUE, 3, head=8))

    # ---------- 文字 ----------
    lab = s.layer(rough=False)
    lab.add(text(60, 72, "递归树：fib(5) 把同一个子问题算了一遍又一遍", BLUE, 38, anchor="start"))

    for node in nodes:
        lab.add(_node_label(node["x"], LEVEL_Y[node["level"]], node["n"], _style(node)[2]))

    lab.add(text(STACK_X, 340, "调用栈 5 层", AMBER, 24))
    lab.add(rich(700, 556, [("朴素递归：", "", RED), ("fib(5)", "code", RED), (" 一共调用 ", "", RED), ("15", "code", RED), (" 次", "", RED)], 26))
    lab.add(rich(700, 594, [("调用次数指数级增长，上界 ", "", RED), ("O(2ⁿ)", "code", RED)], 24))

    lab.add(text(960, 284, "记忆化：把算过的结果记下来", BLUE, 26, anchor="start"))
    lab.add(text(1050, 318, "备忘录：算过的存进数组", GRAY, 24, anchor="start"))
    lab.add(text(1038, 357, "n", INK, 22, anchor="end", code=True))
    lab.add(text(1038, 391, "fib(n)", INK, 22, anchor="end", code=True))
    for j, value in enumerate((0, 1, 1, 2, 3, 5)):
        lab.add(text(1050 + 46 * j + 23, 357, j, INK, 22, code=True))
        lab.add(text(1050 + 46 * j + 23, 391, value, BLUE, 22, code=True))
    lab.add(text(1332, 430, "记忆化后，只剩一条链：", GRAY, 24, anchor="end"))
    for k, name in enumerate(CHAIN):
        lab.add(text(1286, 446 + 42 * k + 22, name, BLUE, 22, code=True))
    lab.add(text(960, 484, "每个子问题只算一次", BLUE, 24, anchor="start"))
    lab.add(text(960, 516, "再用到就直接查表", BLUE, 24, anchor="start"))
    lab.add(rich(960, 566, [("共 ", "", GREEN), ("n + 1", "code", GREEN), (" 个 → ", "", GREEN), ("O(n)", "code", GREEN)], 26, anchor="start"))

    lab.add(rich(688, 700, [("递归的代价 = 递归树的节点数 × 每个节点的工作量；", "", INK), ("记住算过的结果，树就缩小成一条链", "", BLUE)], 30))
    lab.add(rich(688, 742, [("红色 = 重复的子问题：", "", GRAY), ("fib(3)", "code", GRAY), (" 算 ", "", GRAY), ("2", "code", GRAY), (" 次、", "", GRAY),
                            ("fib(2)", "code", GRAY), (" 算 ", "", GRAY), ("3", "code", GRAY), (" 次、", "", GRAY), ("fib(1)", "code", GRAY),
                            (" 算 ", "", GRAY), ("5", "code", GRAY), (" 次、", "", GRAY), ("fib(0)", "code", GRAY), (" 算 ", "", GRAY),
                            ("3", "code", GRAY), (" 次", "", GRAY)], 24))
    return s
