"""Compare current previews with the WebP files already in res (read-only).

Grain + lossy WebP create lots of tiny pixel differences, so we compare
Gaussian-blurred versions: compression noise averages out, while real content
changes (re-drawn dart, rounded hexagon, moved markers...) stay visible.

Run after `build_art.py --no-write` and `convert_to_webp.py`; it must print
`STALE: []` (exit code 0). Missing previews/res files count as stale.
"""

import os

import numpy as np
from PIL import Image, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
PREVIEW = os.path.join(HERE, "preview")
REPO_ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
RES = os.path.join(REPO_ROOT, "app", "src", "main", "res", "drawable-nodpi")
KEYS = ["probability", "triangle", "growth", "force", "wave", "leaf", "cell", "dna", "atom", "flask",
        "periodic", "moon", "earth", "water", "balance", "supply", "memory", "focus", "binary", "logic"]


def main() -> None:
    stale = []
    for k in KEYS:
        rp = os.path.join(RES, f"discover_{k}.webp")
        pp = os.path.join(PREVIEW, f"discover_{k}.png")
        if not os.path.exists(rp):
            print(k, "res MISSING")
            stale.append(k)
            continue
        if not os.path.exists(pp):
            print(k, "preview MISSING (run build_art.py --no-write first)")
            stale.append(k)
            continue
        rim = Image.open(rp).convert("RGB")
        pim = Image.open(pp).convert("RGB").resize(rim.size, Image.LANCZOS)
        ra = np.asarray(rim.filter(ImageFilter.GaussianBlur(4))).astype(np.float32)
        pa = np.asarray(pim.filter(ImageFilter.GaussianBlur(4))).astype(np.float32)
        d = np.abs(ra - pa).max(axis=2)
        mae = float(np.abs(ra - pa).mean())
        big = int((d > 10).sum())
        frac = big / d.size * 100.0
        flag = "STALE" if frac > 0.02 else "ok"
        if flag == "STALE":
            stale.append(k)
        print(f"{k:<12} blur-mae={mae:5.2f} max={d.max():5.1f} px>10={big:6d} ({frac:5.2f}%) {flag}")
    print("STALE:", stale)
    if stale:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
