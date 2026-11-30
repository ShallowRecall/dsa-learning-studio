#!/usr/bin/env python3
"""构建驱动：python3 tools/illustrations/build.py [scene01 scene02 ...]（不带参数 = 全部）。

每个 sceneNN.py 暴露 NAME（文件名主体）和 draw() -> Scene；
输出到 <工作区根>/assets/dsa-learning-illustrations/NAME.png（2752x1536）。
"""
import importlib
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from illu import render_png  # noqa: E402

OUT = HERE.parent.parent / "assets" / "dsa-learning-illustrations"
SCALE = 2  # 2 倍渲染：网页里缩放显示更锐利，灯箱放大也不发虚
targets = [arg for arg in sys.argv[1:] if arg.startswith("scene")]

modules = sorted(p.stem for p in HERE.glob("scene[0-9][0-9].py")) if not targets else targets
OUT.mkdir(parents=True, exist_ok=True)
for name in modules:
    mod = importlib.import_module(name)
    svg_text = mod.draw().svg()
    png = OUT / f"{mod.NAME}.png"
    render_png(svg_text, png, scale=SCALE)
    print(f"{name} -> {png.name}  ({png.stat().st_size / 1024:.0f} KB)")
