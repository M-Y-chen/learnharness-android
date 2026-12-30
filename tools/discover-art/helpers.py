"""Shared drawing helpers for the Discover illustration set."""

from __future__ import annotations

import math
import random

import numpy as np
from PIL import Image, ImageChops

from artkit import *  # noqa: F401,F403
from artkit import (
    W, H, S, INK, INK_SOFT, INDIGO, INDIGO_DEEP, VIOLET, PURPLE, LAVENDER, TEAL,
    TEAL_DEEP, TEAL_LIGHT, MINT, AMBER, AMBER_DEEP, AMBER_LIGHT, HONEY, CORAL,
    ROSE, PINK_LIGHT, CREAM, WHITE, SKY, SKY_LIGHT, GREEN, LEAF_LIGHT,
    mix, lighten, darken, alpha, unit, clamp,
    bez, bez2, catmull, ellipse_pts, rot_pt, star_pts, resample, dash_segments,
    blob_pts,
)

SHADOW = (34, 27, 86)


# ----------------------------------------------------------------------------
# Background sprinkles
# ----------------------------------------------------------------------------
def dot_grid(art, x0, y0, x1, y1, step=44, r=2.0, color=INK, a=22):
    pts = []
    y = y0
    while y <= y1:
        x = x0
        while x <= x1:
            pts.append((x, y))
            x += step
        y += step
    col = (color[0], color[1], color[2], a)
    if pts:
        art.draw(lambda p: [p.disc(x, y, r, fill=col) for x, y in pts])


def starfield(art, n=50, seed=1, colors=(WHITE,), rmin=1.0, rmax=2.8, amin=50, amax=160,
              avoid=None, x0=20, y0=20, x1=1180, y1=780):
    rng = random.Random(seed)
    pts = []
    tries = 0
    while len(pts) < n and tries < n * 20:
        tries += 1
        x = rng.uniform(x0, x1)
        y = rng.uniform(y0, y1)
        if avoid and any((x - ax) ** 2 + (y - ay) ** 2 < ar ** 2 for ax, ay, ar in avoid):
            continue
        rr = rng.uniform(rmin, rmax)
        col = rng.choice(colors)
        aa = rng.randint(amin, amax)
        pts.append((x, y, rr, col, aa))
    # chunk to keep layers reasonable
    for i in range(0, len(pts), 40):
        chunk = pts[i:i + 40]
        art.draw(lambda p: [p.disc(x, y, rr, fill=(c[0], c[1], c[2], aa)) for x, y, rr, c, aa in chunk])


def sparkle(art, cx, cy, r, color=AMBER_LIGHT, a=255, rot=0, glow=0, inner=0.24, glow_color=None):
    if glow:
        art.glow(cx, cy, r * 2.8, glow_color or color, glow, power=2.2)
    art.gshape(lambda p: p.poly(star_pts(cx, cy, r, inner=inner, rot=rot), fill=255), color, a)


def soft_disc(art, cx, cy, r, color=(255, 255, 255), a=140, blur=30, shadow=None):
    m = art.mask(lambda p: p.disc(cx, cy, r, fill=255))
    if shadow:
        art.shadow(m, *shadow)
    art.glow_mask(m, color, a, blur=blur)


def soft_dots(art, items):
    """items: list of (x, y, r, color, alpha)."""
    for i in range(0, len(items), 40):
        chunk = items[i:i + 40]
        art.draw(lambda p: [p.disc(x, y, r, fill=(c[0], c[1], c[2], a)) for x, y, r, c, a in chunk])


def plus_sign(art, cx, cy, size, color, a=255, rot=0, width=None):
    w = width or size * 0.34
    h = size
    v = [rot_pt(cx, cy - h, cx, cy, rot), rot_pt(cx, cy + h, cx, cy, rot)]
    hz = [rot_pt(cx - h, cy, cx, cy, rot), rot_pt(cx + h, cy, cx, cy, rot)]
    col = (color[0], color[1], color[2], a)
    art.draw(lambda p: (p.line(v, col, w), p.line(hz, col, w)))


# ----------------------------------------------------------------------------
# Rings, cards, generic shapes
# ----------------------------------------------------------------------------
def gradient_ring(art, cx, cy, r, width, stops, angle=90, span=None, a=255, shadow=None,
                  glow=0, glow_color=None, blur=0):
    m = art.mask(lambda p: p.ring(cx, cy, r, width, fill=255))
    if shadow:
        art.shadow(m, *shadow)
    if glow:
        art.glow_mask(m, glow_color or stops[0][1], glow, blur=blur or 14)
    art.fill(m, art.grad(stops, angle=angle, span=span), a)


def ring(art, cx, cy, r, width, color, a=255, glow=0, shadow=None, blur=0):
    m = art.mask(lambda p: p.ring(cx, cy, r, width, fill=255))
    if shadow:
        art.shadow(m, *shadow)
    if glow:
        art.glow_mask(m, color[:3], glow, blur=blur or 12)
    art.fill(m, color, a)


def rounded_card(art, x0, y0, x1, y1, r=30, fill=(255, 255, 255, 236), shadow=(0, 18, 36, SHADOW, 50),
                 outline=None, ow=0, a=255):
    m = art.mask(lambda p: p.rr(x0, y0, x1, y1, r, fill=255))
    if shadow:
        art.shadow(m, *shadow)
    art.fill(m, fill, a)
    if outline is not None:
        ocol, oa = outline
        mo = art.mask(lambda p: (p.rr(x0, y0, x1, y1, r, fill=255), p.rr(x0 + ow, y0 + ow, x1 - ow, y1 - ow, max(r - ow, 0), fill=0)))
        art.fill(mo, ocol, oa)
    return m


def clip_mask(m1, m2):
    return ImageChops.multiply(m1, m2)


def hex_pts(cx, cy, r, rot=0.0, flat=True):
    pts = []
    for i in range(6):
        a = math.radians((0 if flat else 30) + 60 * i + rot)
        pts.append((cx + r * math.cos(a), cy + r * math.sin(a)))
    return pts


def rounded_poly_mask_fn(pts, corner=10):
    """Return fn(pen) that fills a convex polygon with softly rounded corners.

    A thick round-joined outline is stroked on top of the filled polygon, so
    the vertices are rounded off cleanly instead of getting "knobs".
    """
    def fn(p):
        p.poly(pts, fill=255)
        # start/end on the middle of the first edge so the round-join seam never
        # lands on a vertex (that used to leave a tiny notch)
        mid = ((pts[0][0] + pts[1][0]) / 2.0, (pts[0][1] + pts[1][1]) / 2.0)
        loop = [mid] + list(pts[1:]) + [pts[0], mid]
        p.line(loop, 255, corner * 2, cap="round", joint="curve")
    return fn


# ----------------------------------------------------------------------------
# Lines, curves, arrows
# ----------------------------------------------------------------------------
def _arrow_pen(p, pts, width, head, dash=None, gap=12):
    pts = [tuple(q) for q in pts]
    tip = pts[-1]
    # find a stable direction from the last ~18px of curve
    ux, uy = unit(tip[0] - pts[-2][0], tip[1] - pts[-2][1])
    for q in reversed(pts[:-1]):
        if math.hypot(tip[0] - q[0], tip[1] - q[1]) > head * 0.45:
            ux, uy = unit(tip[0] - q[0], tip[1] - q[1])
            break
    cut = head * 0.58
    trimmed = []
    for q in pts:
        d = (tip[0] - q[0]) * ux + (tip[1] - q[1]) * uy
        if d > cut:
            trimmed.append(q)
    trimmed.append((tip[0] - ux * cut, tip[1] - uy * cut))
    if len(trimmed) < 2:
        trimmed = [pts[0], (tip[0] - ux * cut, tip[1] - uy * cut)]
    if dash:
        for seg in dash_segments(trimmed, dash, gap):
            p.line(seg, fill=255, width=width, cap="round")
    else:
        p.line(trimmed, fill=255, width=width, cap="round")
    base = (tip[0] - ux * head, tip[1] - uy * head)
    px, py = -uy, ux
    hw = head * 0.54
    tri = [tip, (base[0] + px * hw, base[1] + py * hw), (base[0] - px * hw, base[1] - py * hw)]
    p.poly(tri, fill=255)
    p.disc(tip[0], tip[1], head * 0.035, fill=255)


def arrow(art, pts, color=None, grad=None, width=18, head=48, a=255, glow=0,
          glow_color=None, shadow=None, dash=None, gap=12):
    m = art.mask(lambda p: _arrow_pen(p, pts, width, head, dash=dash, gap=gap))
    if shadow:
        art.shadow(m, *shadow)
    if glow:
        art.glow_mask(m, glow_color or (color if color is not None else AMBER), glow, blur=14)
    art.fill(m, grad if grad is not None else color, a)
    return m


def line_path(art, pts, color=None, grad=None, width=12, a=255, glow=0, glow_color=None,
              shadow=None, dash=None, gap=12, cap="round", blur=0):
    def fn(p):
        if dash:
            for seg in dash_segments(pts, dash, gap):
                p.line(seg, fill=255, width=width, cap=cap)
        else:
            p.line(pts, fill=255, width=width, cap=cap)
    m = art.mask(fn)
    if shadow:
        art.shadow(m, *shadow)
    if glow:
        art.glow_mask(m, glow_color or (color if color is not None else AMBER), glow, blur=blur or 14)
    art.fill(m, grad if grad is not None else color, a)
    return m


def dashed(art, pts, color, width=3, dash=14, gap=11, a=255, cap="round"):
    art.draw(lambda p: [p.line(seg, fill=(color[0], color[1], color[2], a), width=width, cap=cap)
                        for seg in dash_segments(pts, dash, gap)])


# ----------------------------------------------------------------------------
# Misc motifs
# ----------------------------------------------------------------------------
def teardrop(art, cx, cy, r, fill=(150, 230, 245, 235), glow=0, shadow=None, a=255, tip=1.55):
    def fn(p):
        p.disc(cx, cy + r * 0.25, r, fill=255)
        p.poly([(cx, cy - r * tip), (cx - r * 0.82, cy + r * 0.12), (cx + r * 0.82, cy + r * 0.12)], fill=255)
    m = art.mask(fn)
    if shadow:
        art.shadow(m, *shadow)
    if glow:
        art.glow_mask(m, fill[:3], glow, blur=14)
    art.fill(m, fill, a)
    # gloss
    art.gshape(lambda p: p.ell(cx - r * 0.30, cy + r * 0.02, r * 0.22, r * 0.34, fill=255, rot=-25), WHITE, 130)


def cloud(art, cx, cy, w, a=245, shadow=(0, 14, 24, SHADOW, 32), grad=None, alpha=255):
    """Fluffy flat cloud centred at (cx, cy); w = overall width."""
    def fn(p):
        p.disc(cx - 0.28 * w, cy - 0.02 * w, 0.17 * w, fill=255)
        p.disc(cx - 0.06 * w, cy - 0.14 * w, 0.24 * w, fill=255)
        p.disc(cx + 0.17 * w, cy - 0.07 * w, 0.20 * w, fill=255)
        p.disc(cx + 0.35 * w, cy + 0.02 * w, 0.12 * w, fill=255)
        p.rr(cx - 0.45 * w, cy + 0.0 * w, cx + 0.46 * w, cy + 0.17 * w, 0.085 * w, fill=255)
    m = art.mask(fn)
    if shadow:
        art.shadow(m, *shadow)
    if grad is None:
        grad = art.grad([(0, (255, 255, 255)), (0.6, (250, 250, 255)), (1, (226, 230, 255))], angle=90,
                        span=(cx - w / 2, cy - 0.4 * w, cx + w / 2, cy + 0.2 * w))
    art.fill(m, grad, alpha)
    return m


def coin_stack(art, cx, base_y, n, rx=36, ry=13, thick=15, shadow=True, a=255):
    def stack_fn(p):
        for i in range(n):
            y = base_y - i * thick
            p.rr(cx - rx, y - thick, cx + rx, y, r=ry, fill=255)
            p.ell(cx, y - thick, rx, ry, fill=255)
    m = art.mask(stack_fn)
    if shadow:
        art.shadow(m, *(0, 9, 14, (70, 45, 10), 55))
    for i in range(n):
        y = base_y - i * thick
        # rim
        rim = art.grad([(0, (255, 196, 96)), (0.5, AMBER), (1, (204, 118, 20))], angle=90,
                       span=(0, y - thick, 0, y + ry))
        art.fill(art.mask(lambda p: p.rr(cx - rx, y - thick, cx + rx, y, r=ry, fill=255)), rim, a)
        # top face
        top = art.grad([(0, (255, 238, 178)), (0.5, (255, 208, 112)), (1, (245, 166, 35))], angle=115,
                       span=(cx - rx, y - thick - ry, cx + rx, y - thick + ry))
        art.fill(art.mask(lambda p: p.ell(cx, y - thick, rx, ry, fill=255)), top, a)
        # inner ring
        art.fill(art.mask(lambda p: (p.ell(cx, y - thick, rx * 0.70, ry * 0.70, fill=255),
                                     p.ell(cx, y - thick, rx * 0.56, ry * 0.56, fill=0))),
                 (190, 110, 18), 110)
        # gloss
        art.fill(art.mask(lambda p: p.ell(cx - rx * 0.34, y - thick - ry * 0.25, rx * 0.28, ry * 0.30, fill=255, rot=-18)),
                 WHITE, 120)


def floating_coin(art, cx, cy, r=36, rot=0, shadow=True):
    if shadow:
        art.shadow(art.mask(lambda p: p.disc(cx, cy, r, fill=255)), *(0, 12, 16, (70, 45, 10), 55))
    g = art.grad([(0, (255, 240, 186)), (0.5, (255, 206, 108)), (1, (240, 158, 32))], angle=125,
                 span=(cx - r, cy - r, cx + r, cy + r))
    art.fill(art.mask(lambda p: p.disc(cx, cy, r, fill=255)), g)
    art.fill(art.mask(lambda p: (p.disc(cx, cy, r * 0.80, fill=255), p.disc(cx, cy, r * 0.68, fill=0))), (200, 120, 22), 120)
    # inner emblem: four point star
    art.fill(art.mask(lambda p: p.poly(star_pts(cx, cy, r * 0.44, inner=0.34, rot=rot), fill=255)), (255, 247, 220), 235)
    art.fill(art.mask(lambda p: p.ell(cx - r * 0.38, cy - r * 0.42, r * 0.22, r * 0.12, fill=255, rot=-35)), WHITE, 130)


def bolt(art, cx, cy, s=1.0, rot=0, color=AMBER_LIGHT, a=255, glow=0, glow_color=None):
    base = [(0, -27), (14, -27), (4, -5), (17, -5), (-4, 29), (3, 6), (-10, 6)]
    pts = [rot_pt(cx + x * s, cy + y * s, cx, cy, rot) for x, y in base]
    if glow:
        art.glow(cx, cy, 38 * s + 14, glow_color or color, glow, power=2.0)
    g = art.grad([(0, lighten(color, 0.55)), (0.55, color), (1, darken(color, 0.18))], angle=95,
                 span=(cx - 18 * s, cy - 28 * s, cx + 18 * s, cy + 30 * s))
    m = art.mask(lambda p: rounded_poly_mask_fn(pts, 3.5 * s)(p))
    art.fill(m, g, a)


def blob(art, cx, cy, r, fill, wobble=((3, 0.06, 0.6), (5, 0.04, 2.1)), sx=1.0, sy=1.0, rot=0.0,
         shadow=None, glow=0, glow_color=None):
    m = art.mask(lambda p: p.poly(blob_pts(cx, cy, r, wobble=wobble, sx=sx, sy=sy, rot=rot), fill=255))
    if shadow:
        art.shadow(m, *shadow)
    if glow:
        art.glow_mask(m, glow_color or fill[:3], glow, blur=18)
    art.fill(m, fill)
    return m


def moon_phase_mask(art, cx, cy, r, p):
    """L mask (full canvas) of the illuminated part of a moon at phase p (0=new, .5=full)."""
    w, h = art.size
    xs = (np.arange(w, dtype=np.float32) / art.S - cx) / r
    ys = (np.arange(h, dtype=np.float32) / art.S - cy) / r
    nx = xs[None, :]
    ny = ys[:, None]
    inside = (nx * nx + ny * ny) <= 1.0
    k = math.cos(2 * math.pi * p)
    term = k * np.sqrt(np.clip(1 - ny * ny, 0, 1))
    lit = (nx > term) if p <= 0.5 else (nx < term)
    v = (inside & lit).astype(np.uint8) * 255
    return Image.fromarray(v, "L")


def crescent_mask(art, cx, cy, r, dx=0.42, dy=-0.20, r2=0.86):
    """Crescent (lit on lower-left) = disc minus offset disc."""
    def fn(p):
        p.disc(cx, cy, r, fill=255)
        p.disc(cx + dx * r, cy + dy * r, r2 * r, fill=0)
    return art.mask(fn)
