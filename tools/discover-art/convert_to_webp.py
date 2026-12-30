"""Convert previews (1200×800 PNG) into the committed Android resources.

Output: app/src/main/res/drawable-nodpi/discover_<key>.webp
        (900×600 WebP, quality 83, method 6)

Run after `python build_art.py --no-write --contact` so preview/ is current.
Then run `python compare_res.py` — it must report `STALE: []`.
"""

from __future__ import annotations

import os

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
REPO_ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
PREVIEW = os.path.join(HERE, "preview")
RES = os.path.join(REPO_ROOT, "app", "src", "main", "res", "drawable-nodpi")

KEYS = [
    "probability", "triangle", "growth", "force", "wave", "leaf", "cell", "dna", "atom", "flask",
    "periodic", "moon", "earth", "water", "balance", "supply", "memory", "focus", "binary", "logic",
]


def main() -> None:
    os.makedirs(RES, exist_ok=True)
    sizes: list[tuple[str, int]] = []
    for key in KEYS:
        src = os.path.join(PREVIEW, f"discover_{key}.png")
        if not os.path.exists(src):
            print("MISSING preview:", key)
            continue
        image = Image.open(src).convert("RGB").resize((900, 600), Image.LANCZOS)
        dst = os.path.join(RES, f"discover_{key}.webp")
        image.save(dst, "WEBP", quality=83, method=6)
        # 同一资源名不能同时存在 PNG 与 WebP（会 duplicate resource）。
        stale_png = os.path.join(RES, f"discover_{key}.png")
        if os.path.exists(stale_png):
            os.remove(stale_png)
        sizes.append((key, os.path.getsize(dst)))
    total = sum(size for _, size in sizes)
    print(f"files: {len(sizes)}  total: {total} bytes  max: {max((s for _, s in sizes), default=0)} bytes")
    for key, size in sizes:
        print(f"  {key:<12} {size}")


if __name__ == "__main__":
    main()
