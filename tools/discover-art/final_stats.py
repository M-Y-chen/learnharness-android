"""Final QA stats for the Discover art set (preview PNGs + WebP size estimate)."""
import io
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
PREVIEW = os.path.join(HERE, "preview")
KEYS = ["probability", "triangle", "growth", "force", "wave", "leaf", "cell", "dna", "atom", "flask",
        "periodic", "moon", "earth", "water", "balance", "supply", "memory", "focus", "binary", "logic"]

tot_png = 0
tot_webp = 0
rows = []
for k in KEYS:
    p = os.path.join(PREVIEW, f"discover_{k}.png")
    if not os.path.exists(p):
        rows.append((k, "MISSING", "-", "-"))
        continue
    im = Image.open(p)
    png_kb = os.path.getsize(p) / 1024
    tot_png += png_kb
    w900 = im.convert("RGB").resize((900, 600), Image.LANCZOS)
    b = io.BytesIO()
    w900.save(b, "WEBP", quality=82, method=6)
    webp_kb = len(b.getvalue()) / 1024
    tot_webp += webp_kb
    rows.append((k, f"{im.size[0]}x{im.size[1]}", f"{png_kb:.0f} KB", f"{webp_kb:.0f} KB"))
    # basic sanity: no full-white / full-black frames, mean luminance
    g = im.convert("L").resize((60, 40))
    vals = list(g.getdata())
    mean = sum(vals) / len(vals)
    if mean < 20 or mean > 240:
        print("  WARN luminance", k, round(mean, 1))

print(f"{'key':<12}{'preview':<12}{'PNG':>9}{'900x600 WebP q82':>20}")
for r in rows:
    print(f"{r[0]:<12}{r[1]:<12}{r[2]:>9}{r[3]:>20}")
print(f"TOTAL previews: {len([r for r in rows if r[1] != 'MISSING'])}/20, PNG {tot_png/1024:.1f} MB, 900x600 WebP q82 {tot_webp/1024:.2f} MB (avg {tot_webp/20:.0f} KB)")
