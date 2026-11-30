#!/usr/bin/env python3
"""小黑手绘插图生成库（纯标准库）。

每个插图场景生成一张 1376x768 的 SVG，再由 render_png() 调无头 Chrome 栅格化成 PNG。
坐标约定：画布左上角为原点，单位 px。
"""
from __future__ import annotations

import html
import json
import math
import os
import re
import subprocess
import tempfile
from pathlib import Path

W, H = 1376, 768

INK = "#0a0a0a"  # 线稿 / 小黑
RED = "#b42318"  # 坑 / 错误做法
BLUE = "#2456a6"  # 正确做法（Python 蓝的加深版，保证白底可读）
AMBER = "#d9860c"  # 中性强调
GREEN = "#1b7a3d"
GRAY = "#8c8c8c"
PAPER = "#ffffff"
SHADE = "#f1f1f1"  # 立方体的侧面

FONT = "Hannotate SC"  # 手札体：中文与拉丁字母都是马克笔手写风
CODE_FONT = "Menlo"  # 代码记号用等宽字体，避免 l / I / 1 混淆
CODE_SCALE = 1.08  # 等宽字体的字面偏小，略放大以匹配手写字的视觉大小

CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"


# ----------------------------------------------------------------------------
# 基础工具
# ----------------------------------------------------------------------------


def esc(value: object) -> str:
    return html.escape(str(value), quote=True)


def f(value: float) -> str:
    """数字格式化：去掉多余的 0，缩短 SVG。"""
    text = f"{value:.2f}".rstrip("0").rstrip(".")
    return "0" if text in ("-0", "") else text


def pt(x: float, y: float) -> str:
    return f"{f(x)},{f(y)}"


def _smooth_path(points: list, closed: bool) -> str:
    """Catmull-Rom 样条 -> 三次贝塞尔路径。"""
    pts = [(float(x), float(y)) for x, y in points]
    if closed:
        ext = [pts[-1]] + pts + [pts[0], pts[1]]
    else:
        ext = [pts[0]] + pts + [pts[-1]]
    path = [f"M{pt(*pts[0])}"]
    for i in range(1, len(ext) - 2):
        p0, p1, p2, p3 = ext[i - 1], ext[i], ext[i + 1], ext[i + 2]
        c1 = (p1[0] + (p2[0] - p0[0]) / 6, p1[1] + (p2[1] - p0[1]) / 6)
        c2 = (p2[0] - (p3[0] - p1[0]) / 6, p2[1] - (p3[1] - p1[1]) / 6)
        path.append(f"C{pt(*c1)} {pt(*c2)} {pt(*p2)}")
    if closed:
        path.append("Z")
    return " ".join(path)


class Layer:
    """一层绘制内容；rough=True 的层整体套用“手绘抖动”滤镜（文字不加）。"""

    def __init__(self, rough: bool):
        self.rough = rough
        self.parts: list[str] = []

    def add(self, *svgs: str) -> None:
        self.parts.extend(svgs)

    def build(self) -> str:
        attrs = ' filter="url(#rough)"' if self.rough else ""
        return f"<g{attrs}>" + "".join(self.parts) + "</g>"


class Scene:
    def __init__(self) -> None:
        self.layers: list[Layer] = []

    def layer(self, rough: bool = True) -> Layer:
        """新建一层并返回；之后的绘制都加到这一层。"""
        lay = Layer(rough)
        self.layers.append(lay)
        return lay

    def svg(self) -> str:
        defs = (
            '<filter id="rough" filterUnits="userSpaceOnUse" x="-20" y="-20" '
            f'width="{W + 40}" height="{H + 40}" color-interpolation-filters="sRGB">'
            '<feTurbulence type="fractalNoise" baseFrequency="0.026" numOctaves="3" seed="11" result="noise"/>'
            '<feDisplacementMap in="SourceGraphic" in2="noise" scale="3.4" '
            'xChannelSelector="R" yChannelSelector="G"/>'
            "</filter>"
        )
        body = "".join(lay.build() for lay in self.layers)
        for content, x1, x2, y in _TEXT_BOXES:
            if x1 < 24 or x2 > W - 24 or y < 24 or y > H - 12:
                print(f"  [越界] y={y:.0f} x={x1:.0f}~{x2:.0f}: {content}")
        _TEXT_BOXES.clear()
        return (
            f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" '
            f'viewBox="0 0 {W} {H}"><defs>{defs}</defs>'
            f'<rect width="{W}" height="{H}" fill="{PAPER}"/>{body}</svg>'
        )


# ----------------------------------------------------------------------------
# 文字
# ----------------------------------------------------------------------------


_MEASURE_CACHE: dict[str, float] = {}
_PID = os.getpid()  # 每个进程用自己的临时文件名与 Chrome 配置目录：多个代理并行画图时互不干扰
_MEASURE_PATH = Path(tempfile.gettempdir()) / "dsa-illu-cache" / "measure_cache.json"
_TEXT_BOXES: list[tuple[str, float, float, float]] = []  # (内容, x1, x2, y)


def measure(content: object, size: float, code: bool) -> float:
    """用无头 Chrome 量出文字的真实像素宽度（结果缓存到 json）。"""
    key = f"{code}|{size:.1f}|{content}"
    if key not in _MEASURE_CACHE:
        _measure_batch([(str(content), code, size)])
    return _MEASURE_CACHE[key]


def _measure_batch(items: list) -> None:
    _MEASURE_PATH.parent.mkdir(parents=True, exist_ok=True)
    try:
        _MEASURE_CACHE.update(json.loads(_MEASURE_PATH.read_text(encoding="utf-8")))
    except (OSError, ValueError):
        pass
    todo = [it for it in items if f"{it[1]}|{it[2]:.1f}|{it[0]}" not in _MEASURE_CACHE]
    if not todo:
        return
    spans = "".join(
        f'<span style="font-family:{CODE_FONT if code else FONT};font-weight:{700 if code else 800};'
        f'font-size:{size * (CODE_SCALE if code else 1):.2f}px;white-space:pre">{html.escape(t)}</span>'
        for t, code, size in todo
    )
    page = _MEASURE_PATH.with_name(f"measure-{_PID}.html")
    page.write_text(
        f'<!doctype html><meta charset="utf-8"><body>{spans}<pre id="out"></pre>'
        '<script>document.getElementById("out").textContent = JSON.stringify('
        '[...document.querySelectorAll("span")].map((s) => Math.round(s.getBoundingClientRect().width * 10) / 10));</script></body>',
        encoding="utf-8",
    )
    profile = _MEASURE_PATH.with_name(f"chrome-profile-measure-{_PID}")
    profile.mkdir(parents=True, exist_ok=True)
    dom = subprocess.run(
        [
            CHROME,
            "--headless=new",
            "--disable-gpu",
            "--no-first-run",
            "--disable-extensions",
            "--disable-background-networking",
            "--disable-sync",
            f"--user-data-dir={profile}",
            "--virtual-time-budget=3000",
            "--dump-dom",
            page.resolve().as_uri(),
        ],
        capture_output=True,
        text=True,
        timeout=60,
        check=True,
    ).stdout
    found = re.search(r'<pre id="out">(.*?)</pre>', dom, re.S)
    widths = json.loads(found.group(1)) if found else []
    if len(widths) != len(todo):
        raise RuntimeError(f"文字测量失败: 期望 {len(todo)} 项，得到 {len(widths)}")
    for (t, code, size), width in zip(todo, widths):
        _MEASURE_CACHE[f"{code}|{size:.1f}|{t}"] = width
    _write_atomic(_MEASURE_PATH, json.dumps(_MEASURE_CACHE, ensure_ascii=False))


def _write_atomic(path: Path, text: str) -> None:
    """先写临时文件再改名，别的进程不会读到写了一半的缓存。"""
    tmp = path.with_name(f"{path.name}.{_PID}.tmp")
    tmp.write_text(text, encoding="utf-8")
    os.replace(tmp, path)


def _record_box(content: str, x: float, width: float, anchor: str, y: float) -> None:
    """记录一行文字的水平范围，供 Scene.svg() 检查是否越出画布。"""
    x1 = x - width / 2 if anchor == "middle" else x - width if anchor == "end" else x
    _TEXT_BOXES.append((content, x1, x1 + width, y))


def text(x: float, y: float, content: object, color: str = INK, size: float = 36, anchor: str = "middle", rotate: float = 0, code: bool = False, opacity: float = 1) -> str:
    """单段文字；(x, y) 是基线锚点。code=True 用等宽字体（代码记号）。"""
    family = CODE_FONT if code else FONT
    weight = 700 if code else 800
    if not rotate:
        _record_box(str(content), x, measure(content, size, code), anchor, y)
    transform = f' transform="rotate({f(rotate)} {f(x)} {f(y)})"' if rotate else ""
    alpha = f' opacity="{opacity}"' if opacity != 1 else ""
    return (
        f'<text x="{f(x)}" y="{f(y)}" font-family="{family}" font-weight="{weight}" '
        f'font-size="{f(size)}" fill="{color}" text-anchor="{anchor}"{transform}{alpha}>'
        f"{esc(content)}</text>"
    )


def rich(x: float, y: float, runs: list, size: float = 36, anchor: str = "middle", rotate: float = 0) -> str:
    """一行混排：runs 是 (文字, 类型, 颜色)，类型为 ""（手写）或 "code"（等宽）。

    交给 SVG 自己排版（tspan），不需要估算文字宽度。
    """
    spans = []
    for content, kind, color in runs:
        if kind == "code":
            spans.append(f'<tspan font-family="{CODE_FONT}" font-size="{f(size * CODE_SCALE)}" fill="{color}">{esc(content)}</tspan>')
        else:
            spans.append(f'<tspan fill="{color}">{esc(content)}</tspan>')
    transform = f' transform="rotate({f(rotate)} {f(x)} {f(y)})"' if rotate else ""
    if not rotate:
        _record_box("".join(c for c, _, _ in runs), x, sum(measure(c, size, k == "code") for c, k, _ in runs), anchor, y)
    return (
        f'<text x="{f(x)}" y="{f(y)}" font-family="{FONT}" font-weight="800" '
        f'font-size="{f(size)}" text-anchor="{anchor}"{transform}>{"".join(spans)}</text>'
    )


def text_width(content: object, size: float, code: bool = False) -> float:
    """文字的真实像素宽度（贴纸 / 底衬留空用）。"""
    return measure(content, size, code)


# ----------------------------------------------------------------------------
# 基础形状
# ----------------------------------------------------------------------------


def path(d: str, fill: str = "none", stroke: str = INK, width: float = 3.6, dash: str = "") -> str:
    stroke_attr = f' stroke="{stroke}" stroke-width="{f(width)}"' if stroke and width else ""
    dash_attr = f' stroke-dasharray="{dash}"' if dash else ""
    return f'<path d="{d}" fill="{fill}"{stroke_attr} stroke-linecap="round" stroke-linejoin="round"{dash_attr}/>'


def line(points: list, color: str = INK, width: float = 3.6, dashed: bool = False, closed: bool = False) -> str:
    tag = "polygon" if closed else "polyline"
    dash = ' stroke-dasharray="10 9"' if dashed else ""
    coords = " ".join(pt(x, y) for x, y in points)
    return f'<{tag} points="{coords}" fill="none" stroke="{color}" stroke-width="{f(width)}" stroke-linecap="round" stroke-linejoin="round"{dash}/>'


def curve(points: list, color: str = INK, width: float = 3.6, dashed: bool = False, closed: bool = False) -> str:
    dash = "10 9" if dashed else ""
    return path(_smooth_path(points, closed), "none", color, width, dash)


def shape(points: list, fill: str = PAPER, stroke: str = INK, width: float = 3.6, smooth: bool = False) -> str:
    """闭合形状；smooth=True 用样条平滑成有机轮廓。"""
    stroke_attr = f' stroke="{stroke}" stroke-width="{f(width)}"' if stroke and width else ""
    d = _smooth_path(points, True) if smooth else "M" + " L".join(pt(x, y) for x, y in points) + " Z"
    return f'<path d="{d}" fill="{fill}"{stroke_attr} stroke-linejoin="round"/>'


def rect(x: float, y: float, w: float, h: float, fill: str = PAPER, stroke: str = INK, width: float = 3.6, rx: float = 0, dash: str = "") -> str:
    stroke_attr = f' stroke="{stroke}" stroke-width="{f(width)}"' if stroke and width else ""
    radius = f' rx="{f(rx)}"' if rx else ""
    dash_attr = f' stroke-dasharray="{dash}"' if dash else ""
    return f'<rect x="{f(x)}" y="{f(y)}" width="{f(w)}" height="{f(h)}"{radius} fill="{fill}"{stroke_attr} stroke-linejoin="round"{dash_attr}/>'


def ellipse(cx: float, cy: float, rx: float, ry: float, fill: str = PAPER, stroke: str = INK, width: float = 3.6, rotate: float = 0) -> str:
    stroke_attr = f' stroke="{stroke}" stroke-width="{f(width)}"' if stroke and width else ""
    transform = f' transform="rotate({f(rotate)} {f(cx)} {f(cy)})"' if rotate else ""
    return f'<ellipse cx="{f(cx)}" cy="{f(cy)}" rx="{f(rx)}" ry="{f(ry)}" fill="{fill}"{stroke_attr}{transform}/>'


def circle(cx: float, cy: float, r: float, fill: str = INK, stroke: str = "", width: float = 0) -> str:
    stroke_attr = f' stroke="{stroke}" stroke-width="{f(width)}"' if stroke and width else ""
    return f'<circle cx="{f(cx)}" cy="{f(cy)}" r="{f(r)}" fill="{fill}"{stroke_attr}/>'


def arrow(x1: float, y1: float, x2: float, y2: float, color: str = INK, width: float = 4, bend: float = 0, dashed: bool = False, head: float = 17) -> str:
    """手绘箭头；bend 是中点向垂直方向的偏移（正值偏向行进方向左侧）。"""
    mx, my = (x1 + x2) / 2, (y1 + y2) / 2
    dx, dy = x2 - x1, y2 - y1
    length = math.hypot(dx, dy) or 1
    cx, cy = mx - dy / length * bend, my + dx / length * bend
    angle = math.atan2(y2 - cy, x2 - cx)
    left = (x2 - head * math.cos(angle - 0.48), y2 - head * math.sin(angle - 0.48))
    right = (x2 - head * math.cos(angle + 0.48), y2 - head * math.sin(angle + 0.48))
    dash = "10 9" if dashed else ""
    return path(f"M{pt(x1, y1)} Q{pt(cx, cy)} {pt(x2, y2)}", "none", color, width, dash) + path(
        f"M{pt(*left)} L{pt(x2, y2)} L{pt(*right)}", "none", color, width
    )


def cross(x: float, y: float, size: float = 16, color: str = RED, width: float = 5) -> str:
    return line([(x - size, y - size), (x + size, y + size)], color, width) + line([(x - size, y + size), (x + size, y - size)], color, width)


def check(x: float, y: float, size: float = 18, color: str = GREEN, width: float = 5) -> str:
    return line([(x - size, y + size * 0.05), (x - size * 0.3, y + size * 0.75), (x + size, y - size * 0.8)], color, width)


def burst(x: float, y: float, color: str = RED, size: float = 18, count: int = 7, width: float = 3.4, start: float = 0.0, span: float = 360.0) -> str:
    """放射短线（响 / 炸 / 震动）。"""
    parts = []
    for i in range(count):
        angle = math.radians(start + (span * i / (count - 1) if count > 1 else 0))
        r1 = size * 0.75
        r2 = size * (1.25 if i % 2 == 0 else 1.0)
        parts.append(line([(x + math.cos(angle) * r1, y + math.sin(angle) * r1), (x + math.cos(angle) * r2, y + math.sin(angle) * r2)], color, width))
    return "".join(parts)


def zigzag(x: float, y: float, color: str = RED, size: float = 16, count: int = 5, width: float = 3.4, vertical: bool = True) -> str:
    """手绘锯齿线（裂开 / 短路）。"""
    pts = []
    for i in range(count):
        if vertical:
            pts.append((x + (size * 0.55 if i % 2 else -size * 0.55), y + i * size * 0.55))
        else:
            pts.append((x + i * size * 0.55, y + (size * 0.55 if i % 2 else -size * 0.55)))
    return line(pts, color, width)


def lightning(x: float, y: float, color: str = AMBER, size: float = 40) -> str:
    """闪电（异常 / 突发事件）。"""
    pts = [(x, y - size), (x - size * 0.35, y + size * 0.05), (x + size * 0.05, y), (x - size * 0.25, y + size), (x + size * 0.45, y - size * 0.15), (x + size * 0.08, y - size * 0.1), (x + size * 0.4, y - size)]
    return path("M" + " L".join(pt(*p) for p in pts) + " Z", fill=color, stroke=INK, width=2.6)


def sparkles(points: list, color: str = AMBER, size: float = 9, width: float = 3) -> str:
    parts = []
    for x, y in points:
        parts.append(line([(x - size, y), (x + size, y)], color, width))
        parts.append(line([(x, y - size), (x, y + size)], color, width))
    return "".join(parts)


def sweat(x: float, y: float, color: str = BLUE, size: float = 9) -> str:
    return path(
        f"M{pt(x, y - size * 1.6)} C{pt(x + size * 0.2, y - size * 0.4)} {pt(x + size, y)} {pt(x, y + size * 0.7)} "
        f"C{pt(x - size, y)} {pt(x - size * 0.2, y - size * 0.4)} {pt(x, y - size * 1.6)} Z",
        fill=color,
        stroke="",
        width=0,
    )


def zzz(x: float, y: float, color: str = BLUE, size: float = 22) -> str:
    return text(x, y, "Z", color, size, rotate=-12) + text(x + size * 0.75, y - size * 0.7, "Z", color, size * 0.8, rotate=10) + text(x + size * 1.3, y - size * 1.25, "z", color, size * 0.6, rotate=-8)


def bubble(x: float, y: float, w: float, h: float, content: object, color: str = INK, size: float = 32, tail: str = "bl", fill: str = PAPER, code: bool = False) -> str:
    """对话气泡；tail 是尾巴所在的角（tl / tr / bl / br）。"""
    r = 16
    d = (
        f"M{pt(x + r, y)} L{pt(x + w - r, y)} Q{pt(x + w, y)} {pt(x + w, y + r)} "
        f"L{pt(x + w, y + h - r)} Q{pt(x + w, y + h)} {pt(x + w - r, y + h)} "
        f"L{pt(x + r, y + h)} Q{pt(x, y + h)} {pt(x, y + h - r)} "
        f"L{pt(x, y + r)} Q{pt(x, y)} {pt(x + r, y)} Z"
    )
    tx, ty = {"tl": (x + 24, y), "tr": (x + w - 24, y), "bl": (x + 24, y + h), "br": (x + w - 24, y + h)}[tail]
    ox = -16 if tail.endswith("l") else 16
    oy = -20 if tail.startswith("t") else 20
    tail_path = f"M{pt(tx - 11, ty)} L{pt(tx + ox, ty + oy)} L{pt(tx + 13, ty)}"
    return path(tail_path, fill=fill, stroke=color, width=3.2) + path(d, fill=fill, stroke=color, width=3.2) + text(x + w / 2, y + h / 2 + size * 0.36, content, color, size, code=code)


def box3d(x: float, y: float, w: float, h: float, depth: float = 18, label: object = "", fill: str = PAPER, size: float = 34, label_color: str = INK, stroke: str = INK, code: bool = False) -> str:
    """手绘立方体（正面 + 顶面 + 右侧面）；(x, y) 是正面左上角。"""
    d = depth
    top = shape([(x, y), (x + d * 0.9, y - d * 0.8), (x + w + d * 0.9, y - d * 0.8), (x + w, y)], fill=fill, stroke=stroke, width=3.4)
    side = shape([(x + w, y), (x + w + d * 0.9, y - d * 0.8), (x + w + d * 0.9, y + h - d * 0.8), (x + w, y + h)], fill=SHADE, stroke=stroke, width=3.4)
    label_svg = text(x + w / 2, y + h / 2 + size * 0.36, label, label_color, size, code=code) if label != "" else ""
    return top + side + rect(x, y, w, h, fill=fill, stroke=stroke, width=3.6) + label_svg


def cell(x: float, y: float, w: float, h: float, label: object = "", fill: str = PAPER, stroke: str = INK, size: float = 28, label_color: str = INK, code: bool = True, width: float = 3.4) -> str:
    """带标签的方格（数组槽位 / 字节块）。"""
    label_svg = text(x + w / 2, y + h / 2 + size * 0.36, label, label_color, size, code=code) if label != "" else ""
    return rect(x, y, w, h, fill=fill, stroke=stroke, width=width) + label_svg


def tag(x: float, y: float, label: object, color: str = BLUE, size: float = 28, fill: str = "#eef4fc", rotate: float = 0, code: bool = True) -> str:
    """名字贴纸，以 (x, y) 为中心。"""
    width = text_width(label, size, code) + 24
    transform = f' transform="rotate({f(rotate)} {f(x)} {f(y)})"' if rotate else ""
    return f"<g{transform}>" + rect(x - width / 2, y - size * 0.8, width, size * 1.52, fill=fill, stroke=color, width=2.8, rx=8) + text(x, y + size * 0.36, label, color, size, code=code) + "</g>"


def sign(x: float, y: float, w: float, h: float, label: object, color: str = INK, fill: str = PAPER, size: float = 28, rotate: float = 0, code: bool = False, stroke: str = "") -> str:
    """告示牌（以中心定位，可倾斜）。"""
    transform = f' transform="rotate({f(rotate)} {f(x)} {f(y)})"' if rotate else ""
    return (
        f"<g{transform}>"
        + rect(x - w / 2, y - h / 2, w, h, fill=fill, stroke=stroke or color, width=3.2, rx=6)
        + text(x, y + size * 0.36, label, color, size, code=code)
        + "</g>"
    )


def scissors(x: float, y: float, angle: float, size: float = 70, color: str = INK, open_angle: float = 0.2) -> str:
    """剪刀：刀尖朝向 angle 方向，(x, y) 是转轴；size 是刀刃长度。"""
    parts = []
    for side in (-1, 1):
        a = angle + side * open_angle / 2
        tip = (x + math.cos(a) * size, y + math.sin(a) * size)
        nx, ny = -math.sin(a), math.cos(a)
        blade_w = size * 0.13
        parts.append(shape([(x + nx * blade_w, y + ny * blade_w), tip, (x - nx * blade_w, y - ny * blade_w)], fill="#e4e4e4", stroke=color, width=3))
        back = angle + math.pi + side * 0.40
        ring = (x + math.cos(back) * size * 0.60, y + math.sin(back) * size * 0.60)
        parts.append(path(f"M{pt(x, y)} L{pt(*ring)}", "none", color, 5.5))
        parts.append(circle(ring[0], ring[1], size * 0.17, fill="none", stroke=color, width=5.5))
    parts.append(circle(x, y, 4.5, fill=color))
    return "".join(parts)


def bell(cx: float, cy: float, size: float = 20, color: str = INK) -> str:
    """铃铛（以铃口中心上方一点定位）。"""
    dome = (
        f"M{pt(cx - size, cy + size * 0.7)} "
        f"C{pt(cx - size * 0.9, cy - size * 0.2)} {pt(cx - size * 0.5, cy - size * 1.1)} {pt(cx, cy - size * 1.1)} "
        f"C{pt(cx + size * 0.5, cy - size * 1.1)} {pt(cx + size * 0.9, cy - size * 0.2)} {pt(cx + size, cy + size * 0.7)} Z"
    )
    return path(dome, fill=PAPER, stroke=color, width=3.4) + line([(cx - size * 1.15, cy + size * 0.7), (cx + size * 1.15, cy + size * 0.7)], color, 4.2) + circle(cx, cy + size * 0.98, size * 0.22, fill=color)


def cylinder(cx: float, top_y: float, rx: float, h: float, fill: str = "#f4f4f4", stroke: str = INK) -> str:
    """数据库圆柱（top_y 是顶面椭圆中心的 y）。"""
    ry = rx * 0.42
    return (
        path(f"M{pt(cx - rx, top_y)} L{pt(cx - rx, top_y + h)} A{pt(rx, ry)} 0 0 0 {pt(cx + rx, top_y + h)} L{pt(cx + rx, top_y)}", fill=fill, stroke=stroke, width=3.4)
        + ellipse(cx, top_y, rx, ry, fill="#e4e4e4", stroke=stroke, width=3.4)
        + path(f"M{pt(cx - rx, top_y + h * 0.45)} A{pt(rx, ry)} 0 0 0 {pt(cx + rx, top_y + h * 0.45)}", "none", stroke, 2.4)
    )


def basket(cx: float, bottom_y: float, w: float = 120, h: float = 70, fill: str = "#fdf3e3") -> str:
    """手提篮（以底边中心定位）。"""
    top = bottom_y - h
    return (
        path(f"M{pt(cx - w * 0.32, top)} Q{pt(cx, top - h * 0.95)} {pt(cx + w * 0.32, top)}", "none", INK, 3.8)
        + shape([(cx - w / 2, top), (cx + w / 2, top), (cx + w * 0.38, bottom_y), (cx - w * 0.38, bottom_y)], fill=fill, stroke=INK, width=3.4)
        + line([(cx - w * 0.445, top + h * 0.38), (cx + w * 0.445, top + h * 0.38)], INK, 2.2)
        + line([(cx - w * 0.41, top + h * 0.7), (cx + w * 0.41, top + h * 0.7)], INK, 2.2)
    )


def badge(cx: float, cy: float, label: object, color: str = BLUE, r: float = 17, size: float = 24) -> str:
    """圆形编号徽章。"""
    return circle(cx, cy, r, fill=color) + text(cx, cy + size * 0.36, label, PAPER, size, code=True)


def door(x: float, y: float, w: float, h: float, label: object = "", open_right: bool = True, size: float = 26, stroke: str = INK) -> str:
    """门框 + 半开的门；label 写在门楣上。(x, y) 是门框左上角。"""
    parts = [
        rect(x, y, w, h, fill="#fafafa", stroke=stroke, width=4),  # 门框
        path(f"M{pt(x + 12, y + 12)} L{pt(x + w - 12, y + 12)} L{pt(x + w - 12, y + h)} M{pt(x + 12, y + 12)} L{pt(x + 12, y + h)}", "none", stroke, 2.4),  # 门洞
    ]
    # 门板：绕一侧铰链打开
    hinge_x = x + 10 if open_right else x + w - 10
    free_x = hinge_x + (w * 0.42 if open_right else -w * 0.42)
    parts.append(path(f"M{pt(hinge_x, y + 12)} L{pt(free_x, y + h * 0.2)} L{pt(free_x, y + h)} L{pt(hinge_x, y + h)}", fill="#e4e4e4", stroke=stroke, width=3.4))
    knob_x = free_x + (-10 if open_right else 10)
    parts.append(circle(knob_x, y + h * 0.58, 5, fill=stroke))
    if label != "":
        parts.append(rect(x - 6, y - 40, w + 12, 40, fill=stroke, stroke=stroke, width=3))
        parts.append(text(x + w / 2, y - 10, label, PAPER, size, code=True))
    return "".join(parts)


def mic(x: float, y: float, h: float = 70, color: str = INK) -> str:
    """话筒（以底端中心定位）。"""
    return (
        rect(x - h * 0.17, y - h * 0.62, h * 0.34, h * 0.5, fill=color, stroke=color, width=3, rx=h * 0.17)
        + path(f"M{pt(x - h * 0.3, y - h * 0.5)} C{pt(x - h * 0.3, y - h * 0.1)} {pt(x + h * 0.3, y - h * 0.1)} {pt(x + h * 0.3, y - h * 0.5)}", "none", color, 4)
        + line([(x, y - h * 0.12), (x, y)], color, 5)
        + line([(x - h * 0.2, y), (x + h * 0.2, y)], color, 5)
    )


def bin(x: float, y: float, w: float = 64, h: float = 70, color: str = INK) -> str:
    """垃圾桶（以底端中心定位）。"""
    return (
        shape([(x - w * 0.45, y - h * 0.82), (x + w * 0.45, y - h * 0.82), (x + w * 0.38, y), (x - w * 0.38, y)], fill="#fafafa", stroke=color, width=3.4)
        + line([(x - w * 0.55, y - h * 0.84), (x + w * 0.55, y - h * 0.84)], color, 5)
        + path(f"M{pt(x - w * 0.16, y - h * 0.84)} Q{pt(x, y - h * 1.06)} {pt(x + w * 0.16, y - h * 0.84)}", "none", color, 4)
        + line([(x - w * 0.16, y - h * 0.66), (x - w * 0.13, y - h * 0.16)], color, 2.6)
        + line([(x, y - h * 0.66), (x, y - h * 0.16)], color, 2.6)
        + line([(x + w * 0.16, y - h * 0.66), (x + w * 0.13, y - h * 0.16)], color, 2.6)
    )


# ----------------------------------------------------------------------------
# 小黑
# ----------------------------------------------------------------------------

# 姿势 -> (左手, 右手) 的位置（单位：身体高度；原点在身体中心；默认朝左）
POSES = {
    "down": ((-0.43, 0.40), (0.43, 0.40)),
    "front": ((-0.52, 0.12), (-0.46, 0.28)),  # 双手伸向前方（左侧）
    "carry": ((-0.44, 0.10), (-0.34, 0.22)),
    "up": ((-0.46, -0.38), (0.46, -0.38)),
    "pull": ((-0.07, -0.60), (0.07, -0.56)),
    "point": ((-0.44, 0.40), (0.64, 0.12)),  # 右手（身后那只）指向右侧
    "point_l": ((-0.66, 0.12), (0.44, 0.40)),  # 左手（身前那只）指向前方
    "shrug": ((-0.52, 0.24), (0.52, 0.24)),
    "hold": ((-0.44, 0.22), (-0.40, 0.36)),
    "push": ((-0.58, 0.16), (-0.52, 0.32)),
    "trip": ((-0.58, -0.12), (0.56, -0.26)),
    "cheer": ((-0.40, -0.52), (0.40, -0.52)),
    "cut": ((-0.67, 0.38), (-0.545, 0.013)),  # 双手一上一下握住剪刀柄（刀尖朝前上方）
}
POINTING = {"point": 1, "point_l": 0}  # 哪只手伸出食指


def xiaohei(cx: float, cy: float, h: float = 150, pose: str = "down", gaze=(0.6, 0.15), mouth: str = "flat", eyes: str = "open", flip: bool = False, rotate: float = 0) -> str:
    """黑色小豆人“小黑”。(cx, cy) 是身体中心，h 是身体高度（不含腿）；默认面朝左。"""
    sign = -1 if flip else 1

    def P(x: float, y: float) -> str:
        return pt(cx + x * h * sign, cy + y * h)

    def X(x: float) -> float:
        return cx + x * h * sign

    def Y(y: float) -> float:
        return cy + y * h

    lw = h * 0.034
    parts = []
    transform = f' transform="rotate({f(rotate)} {f(cx)} {f(cy)})"' if rotate else ""

    # 腿和脚
    for sx, fx in ((-0.10, -0.15), (0.10, 0.15)):
        parts.append(path(f"M{P(sx, 0.46)} L{P(fx, 0.60)}", "none", INK, lw))
        parts.append(ellipse(X(fx + (0.02 if fx > 0 else -0.02)), Y(0.615), h * 0.05, h * 0.019, fill=INK, stroke="", width=0))

    # 手臂（画在身体下层，只露出身体外的部分）
    for index, ((sx, sy), (hx, hy)) in enumerate(zip(((-0.33, 0.12), (0.33, 0.12)), POSES[pose])):
        c1 = (sx + (-0.08 if sx < 0 else 0.08), sy - 0.05)
        c2 = (hx + (0.10 if hx < 0 else -0.10) * 0.5, hy - 0.12 if hy < sy else hy + 0.05)
        parts.append(path(f"M{P(sx, sy)} C{P(*c1)} {P(*c2)} {P(hx, hy)}", "none", INK, lw))
        angle = math.atan2(hy - sy, hx - sx)
        if POINTING.get(pose) == index:
            parts.append(path(f"M{P(hx, hy)} L{P(hx + math.cos(angle) * 0.085, hy + math.sin(angle) * 0.085)}", "none", INK, lw))
        else:
            for offset in (-0.42, 0.42):
                parts.append(path(f"M{P(hx, hy)} L{P(hx + math.cos(angle + offset) * 0.055, hy + math.sin(angle + offset) * 0.055)}", "none", INK, lw * 0.9))
        parts.append(circle(X(hx), Y(hy), h * 0.030, fill=INK))

    # 身体
    body = (
        f"M{P(0, -0.5)} "
        f"C{P(0.22, -0.5)} {P(0.365, -0.28)} {P(0.365, 0.03)} "
        f"C{P(0.365, 0.33)} {P(0.22, 0.5)} {P(0, 0.5)} "
        f"C{P(-0.23, 0.5)} {P(-0.365, 0.34)} {P(-0.365, 0.02)} "
        f"C{P(-0.365, -0.29)} {P(-0.22, -0.5)} {P(0, -0.5)} Z"
    )
    parts.append(f"<g{transform}>" + path(body, fill=INK, stroke=INK, width=2))

    # 眼睛
    gx, gy = gaze
    for ex in (-0.105, 0.105):
        if eyes == "open":
            parts.append(ellipse(X(ex), Y(-0.165), h * 0.076, h * 0.098, fill=PAPER, stroke="", width=0, rotate=-6 * sign))
            parts.append(ellipse(X(ex + gx * 0.032), Y(-0.165 + gy * 0.038), h * 0.032, h * 0.038, fill=INK, stroke="", width=0))
        else:
            parts.append(path(f"M{P(ex - 0.055, -0.17)} Q{P(ex, -0.115)} {P(ex + 0.055, -0.17)}", "none", PAPER, lw * 0.75))
    # 嘴
    if mouth == "flat":
        parts.append(path(f"M{P(-0.022, 0.0)} L{P(0.028, 0.0)}", "none", PAPER, lw * 0.7))
    elif mouth == "o":
        parts.append(ellipse(X(0.0), Y(0.012), h * 0.018, h * 0.024, fill=PAPER, stroke="", width=0))
    elif mouth == "smile":
        parts.append(path(f"M{P(-0.04, 0.0)} Q{P(0.0, 0.045)} {P(0.04, 0.0)}", "none", PAPER, lw * 0.7))
    elif mouth == "sad":
        parts.append(path(f"M{P(-0.04, 0.03)} Q{P(0.0, -0.01)} {P(0.04, 0.03)}", "none", PAPER, lw * 0.7))
    parts.append("</g>")
    return "".join(parts)


def ground(x1: float, x2: float, y: float, color: str = GRAY, width: float = 2.4) -> str:
    """淡色地面线。"""
    return line([(x1, y), (x2, y)], color, width)


# ----------------------------------------------------------------------------
# 渲染
# ----------------------------------------------------------------------------


def _recompress_png(png: bytes, level: int = 9) -> bytes:
    """解出 IDAT 后用最高压缩级别重新打包（Chrome 导出的 PNG 压缩率偏低）。"""
    import struct
    import zlib

    assert png[:8] == b"\x89PNG\r\n\x1a\n"
    out = [png[:8]]
    pos = 8
    idat = b""
    while pos < len(png):
        (length,) = struct.unpack(">I", png[pos : pos + 4])
        kind = png[pos + 4 : pos + 8]
        body = png[pos + 8 : pos + 8 + length]
        if kind == b"IDAT":
            idat += body
        else:
            if idat:
                out.append(_chunk(b"IDAT", zlib.compress(zlib.decompress(idat), level)))
                idat = b""
            out.append(png[pos : pos + 12 + length])
        pos += 12 + length
    return b"".join(out)


def _chunk(kind: bytes, body: bytes) -> bytes:
    import struct
    import zlib

    return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body) & 0xFFFFFFFF)


def render_png(svg_text: str, png: Path, scale: float = 1.0) -> None:
    """用无头 Chrome 把 SVG 栅格化成 PNG。

    scale=2 时输出 2752x1536：网页里缩放显示更锐利，灯箱放大也不发虚。
    """
    _MEASURE_PATH.parent.mkdir(parents=True, exist_ok=True)
    svg_path = _MEASURE_PATH.with_name(f"render-{_PID}.svg")
    svg_path.write_text(svg_text, encoding="utf-8")
    profile = _MEASURE_PATH.with_name(f"chrome-profile-{_PID}")
    profile.mkdir(parents=True, exist_ok=True)
    subprocess.run(
        [
            CHROME,
            "--headless=new",
            "--disable-gpu",
            "--hide-scrollbars",
            "--no-first-run",
            "--no-default-browser-check",
            "--disable-extensions",
            "--disable-background-networking",
            "--disable-sync",
            f"--user-data-dir={profile}",
            f"--force-device-scale-factor={scale}",
            f"--window-size={W},{H}",
            f"--screenshot={png}",
            svg_path.resolve().as_uri(),
        ],
        check=True,
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
        timeout=60,
    )
    png.write_bytes(_recompress_png(png.read_bytes()))
