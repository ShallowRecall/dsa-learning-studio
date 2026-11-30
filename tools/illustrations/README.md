# 小黑手绘插图的生成器

`assets/dsa-learning-illustrations/` 里的插图不是 AI 生成的，而是用**纯标准库 Python 画出来的 SVG**，
再由无头 Chrome 栅格化成 PNG（2752x1536）。所以每一笔、每一行字都可以改。

| 文件 | 对应课程 | 用途 |
| :--- | :--- | :--- |
| `scene01.py` ~ `scene18.py` | 第 01 ~ 18 课 | 每张图对应一课：讲义配图 + 对应实验室的插图卡片 |

## 重新生成

```bash
python3 tools/illustrations/build.py            # 全部
python3 tools/illustrations/build.py scene03    # 只重画某一张
```

- 依赖：**macOS**（中文手写体 `Hannotate SC`、等宽体 `Menlo`）+ **Google Chrome**（无头渲染）。
  换字体或换系统后画面会有差异，所以请只在需要改图时重新生成。
- 文字宽度由 Chrome 实测后缓存（系统临时目录下的 `dsa-illu-cache/`），越出画布会在构建时打印 `[越界]`。
- 多个进程可以同时画图：临时文件与 Chrome 配置目录按进程号隔离。
- 配色约定：红色 = 坑 / 错误做法，蓝色 = 正确做法，橙色 = 中性强调。

## 结构

- `illu.py`：组件库——画布、文字、线条、箭头、立方体、方格、贴纸、小黑 `xiaohei()` 等。
- `sceneNN.py`：每张图的构图，`draw()` 返回一个 `Scene`。
- 图片在哪里被引用：
  - 实验室卡片：`studio/web/labs/*.js` 里 `register` 的 `sketch.src`
  - 讲义配图：各课 `README.md` 里的 `![...](../../assets/dsa-learning-illustrations/...)`
  - `./jw check` 会校验这两处引用的文件是否存在
