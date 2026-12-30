# 「发现」原创插图库（程序化绘制）

App 内置的 20 幅「发现」插图（`app/src/main/res/drawable-nodpi/discover_<key>.webp`）
由本目录的 Python 脚本用 Pillow 程序化绘制，不依赖外部图片素材、AI 生图或版权图库。

## 成品

| 用途 | 路径 | 规格 |
| --- | --- | --- |
| Android 资源（入库） | `app/src/main/res/drawable-nodpi/discover_<key>.webp` | 900×600 WebP，q83，20 张合计 429,410 字节（约 0.41 MB） |
| 预览/源图（不入库） | `tools/discover-art/preview/discover_<key>.png` | 1200×800 PNG，由 `build_art.py` 生成 |
| 联系表（不入库） | `tools/discover-art/preview/contact_sheet.png` | 4×5 预览拼图 |

20 个键（与 `DiscoverArt` 一致）：
`probability, triangle, growth, force, wave, leaf, cell, dna, atom, flask, periodic, moon, earth, water, balance, supply, memory, focus, binary, logic`。

## 重新生成

需要 Python 3 + Pillow + numpy：

```powershell
cd tools/discover-art
python build_art.py --no-write --contact   # 只渲染 preview/ 与联系表（默认即不写 res）
python convert_to_webp.py                   # preview -> 900×600 WebP 写入 res
python compare_res.py                       # 校验 res 与 preview 一致，应输出 STALE: []
```

单独重绘某几张：`python build_art.py --only focus,logic --no-write`（再跑后两步）。
`python build_art.py --write-res` 可跳过转换脚本直接写 1000×667 WebP（q86），但入库成品以
`convert_to_webp.py` 的 900×600 / q83 为准；同一资源名不能同时存在 PNG 与 WebP。

## 脚本

| 文件 | 作用 |
| --- | --- |
| `artkit.py` | 画布、渐变、蒙版、投影、光晕、2× 超采样、颗粒基础库 |
| `helpers.py` | 星芒、卡片、箭头、硬币、云、水滴、月相蒙版、圆角多边形等 |
| `comps_math.py` | probability、triangle、growth |
| `comps_physics.py` | force、wave |
| `comps_bio.py` | leaf、cell、dna |
| `comps_chem_earth.py` | atom、flask、periodic、moon、earth、water |
| `comps_econ_learn_tech.py` | balance、supply、memory、focus、binary、logic |
| `build_art.py` | 渲染入口（默认只写 preview） |
| `convert_to_webp.py` | 将 preview 转为入库的 900×600 WebP，并清理同名 PNG |
| `compare_res.py` | 只读比对 res 与 preview（高斯模糊后比较），检测过期转换 |
| `final_stats.py` | 预览数量/尺寸/体积与 WebP 体积估算 |

## 视觉规范

- 6 张深底（`wave, dna, atom, moon, earth, binary`）：深靛 `#100D28 → #291D58` 底 + 紫/青绿/琥珀光晕与星点；
  其余 14 张为暖白 `#FFFCF6 → #F2EDFA` 浅底。
- 主色：靛蓝 `#4C54D6`、紫 `#7C66F0`、青绿 `#14B8A6`、琥珀 `#F5A623`，辅以玫瑰/珊瑚。
- 统一元素：柔和渐变、圆角几何、彩色柔和投影、四角星芒、微颗粒、细虚线轨道；图中**无文字**。
- 主题示例：probability=韦恩图+骰子+散点；triangle=三边方块；growth=指数曲线+硬币；
  force=四向受力+运动残影；wave=三相正弦波+磁铁磁场线；leaf=叶片+阳光+水珠；cell=细胞核/线粒体/ATP；
  dna=双螺旋+碱基对；atom=原子核+电子轨道；flask=锥形瓶+pH 色点；periodic=周期表色块；
  moon=满月+月相序列；earth=太阳/地轴/轨道/四季点；water=云雨山水循环；balance=天平硬币 vs 时钟；
  supply=供需曲线+均衡点；memory=遗忘曲线+复习峰；focus=靶心+飞镖+反馈弧；binary=1/0 位块+开关；
  logic=三段论节点→结论。

## 验证记录（2026-12-30）

- 20/20 张均逐张 `read_image` 检查并迭代；联系表整体风格统一。
- 最终 12 张预览有更新（force、wave、growth、cell、atom、periodic、moon、earth、water、supply、focus、logic）；
  res 已全部从最终 preview 重新转换，`compare_res.py` 输出 `STALE: []`。
- res：20 个 WebP、无同名 PNG，合计 429,410 字节；上游预览 PNG 合计约 27.7 MB，仅用于检查，不入库。
