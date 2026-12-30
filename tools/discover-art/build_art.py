"""Render the original "Discover" illustration set.

Usage (from this directory):
    python build_art.py                      # render all 20 -> android drawable-nodpi
    python build_art.py --only probability   # render a subset
    python build_art.py --contact            # also build a contact sheet in preview/
"""

from __future__ import annotations

import argparse
import importlib
import os
import sys
import time

from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

import artkit  # noqa: E402
from artkit import W, H  # noqa: E402

REPO_ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
DEFAULT_OUT = os.path.join(REPO_ROOT, "app", "src", "main", "res", "drawable-nodpi")
PREVIEW_DIR = os.path.join(HERE, "preview")

MODULES = ["comps_math", "comps_physics", "comps_bio", "comps_chem_earth", "comps_econ_learn_tech"]
ORDER = [
    "probability", "triangle", "growth", "force", "wave", "leaf", "cell", "dna", "atom", "flask",
    "periodic", "moon", "earth", "water", "balance", "supply", "memory", "focus", "binary", "logic",
]


def load_registry():
    reg = {}
    for m in MODULES:
        try:
            mod = importlib.import_module(m)
        except ModuleNotFoundError as exc:
            if exc.name == m:
                continue
            raise
        reg.update(getattr(mod, "COMPOSITIONS", {}))
    return reg


def contact_sheet(paths, out_path, cols=4, tw=480, th=320, gap=18):
    rows = (len(paths) + cols - 1) // cols
    sheet = Image.new("RGB", (cols * tw + (cols + 1) * gap, rows * (th + 30) + (rows + 1) * gap), (243, 240, 234))
    d = ImageDraw.Draw(sheet)
    try:
        font = ImageFont.truetype(r"C:\Windows\Fonts\segoeui.ttf", 17)
    except Exception:
        font = ImageFont.load_default()
    for i, p in enumerate(paths):
        im = Image.open(p).convert("RGB").resize((tw, th), Image.LANCZOS)
        r, c = divmod(i, cols)
        x = gap + c * (tw + gap)
        y = gap + r * (th + 30 + gap)
        sheet.paste(im, (x, y))
        d.text((x + 4, y + th + 4), os.path.basename(p).replace("discover_", "").replace(".png", ""), fill=(50, 44, 80), font=font)
    sheet.save(out_path, "PNG", optimize=True)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--only", default="")
    ap.add_argument("--out", default=DEFAULT_OUT)
    ap.add_argument("--contact", action="store_true")
    ap.add_argument("--no-write", "--preview-only", dest="no_write", action="store_true", default=True,
                    help="只渲染 preview（默认）")
    ap.add_argument("--write-res", dest="no_write", action="store_false",
                    help="同时写入 res（1000×667 WebP q86；提交的 res 由 convert_to_webp.py 生成）")
    args = ap.parse_args()

    reg = load_registry()
    keys = [k.strip() for k in args.only.split(",") if k.strip()] or ORDER
    missing = [k for k in keys if k not in reg]
    if missing:
        print("MISSING compositions:", missing)
        sys.exit(1)

    os.makedirs(PREVIEW_DIR, exist_ok=True)
    if not args.no_write:
        os.makedirs(args.out, exist_ok=True)
    t_all = time.time()
    made = []
    for k in keys:
        t0 = time.time()
        art = reg[k]()
        preview = os.path.join(PREVIEW_DIR, f"discover_{k}.png")
        art.save(preview)
        if not args.no_write:
            # res asset: 1000x667 WebP (q86) - keeps each file well under 150 KB
            res_path = os.path.join(args.out, f"discover_{k}.webp")
            im = Image.open(preview).convert("RGB").resize((1000, 667), Image.LANCZOS)
            im.save(res_path, "WEBP", quality=86, method=6)
            made.append(res_path)
            stale = os.path.join(args.out, f"discover_{k}.png")
            if os.path.exists(stale):
                os.remove(stale)
        print(f"  {k:<12} {time.time() - t0:5.1f}s")
    print(f"rendered {len(keys)} in {time.time() - t_all:.1f}s")

    if args.contact:
        all_keys = [k for k in ORDER if os.path.exists(os.path.join(PREVIEW_DIR, f"discover_{k}.png"))]
        if all_keys:
            contact_sheet([os.path.join(PREVIEW_DIR, f"discover_{k}.png") for k in all_keys],
                          os.path.join(PREVIEW_DIR, "contact_sheet.png"))
            print("contact sheet ->", os.path.join(PREVIEW_DIR, "contact_sheet.png"))


if __name__ == "__main__":
    main()
