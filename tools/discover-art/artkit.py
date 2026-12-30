"""artkit.py - small vector-flavoured drawing toolkit on top of Pillow.

Everything is authored in a 1200x800 "design space" and rendered at
SUPERSAMPLE x resolution, then downsampled with Lanczos and finished with a
whisper of grain.  Only Pillow + numpy are required.
"""

from __future__ import annotations

import math
import os
import random

import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFilter

W, H = 1200, 800
S = 2  # supersampling factor

# ----------------------------------------------------------------------------
# Palette (shared by all 20 illustrations)
# ----------------------------------------------------------------------------
INK = (36, 31, 77)
INK_SOFT = (71, 66, 112)
INDIGO = (76, 84, 214)
INDIGO_DEEP = (43, 44, 140)
VIOLET = (124, 102, 240)
PURPLE = (157, 107, 244)
LAVENDER = (196, 184, 255)
TEAL = (20, 184, 166)
TEAL_DEEP = (12, 138, 132)
TEAL_LIGHT = (110, 231, 216)
MINT = (168, 243, 226)
AMBER = (245, 166, 35)
AMBER_DEEP = (217, 126, 22)
AMBER_LIGHT = (255, 206, 116)
HONEY = (255, 228, 168)
CORAL = (242, 109, 109)
ROSE = (244, 114, 182)
PINK_LIGHT = (255, 196, 214)
CREAM = (255, 248, 236)
WHITE = (255, 255, 255)
SKY = (96, 165, 250)
SKY_LIGHT = (180, 214, 255)
GREEN = (52, 183, 122)
LEAF_LIGHT = (150, 232, 170)


def clamp(v, lo, hi):
    return max(lo, min(hi, v))


def mix(c1, c2, t):
    return tuple(int(round(c1[i] + (c2[i] - c1[i]) * t)) for i in range(3))


def lighten(c, t):
    return mix(c, (255, 255, 255), t)


def darken(c, t):
    return mix(c, (8, 6, 26), t)


def alpha(c, a=255):
    return (c[0], c[1], c[2], a)


# ----------------------------------------------------------------------------
# Geometry helpers
# ----------------------------------------------------------------------------
def bez(p0, p1, p2, p3, n=140):
    """Cubic bezier sampled at n points."""
    out = []
    for i in range(n + 1):
        t = i / n
        mt = 1 - t
        x = mt**3 * p0[0] + 3 * mt**2 * t * p1[0] + 3 * mt * t**2 * p2[0] + t**3 * p3[0]
        y = mt**3 * p0[1] + 3 * mt**2 * t * p1[1] + 3 * mt * t**2 * p2[1] + t**3 * p3[1]
        out.append((x, y))
    return out


def bez2(p0, p1, p2, n=100):
    out = []
    for i in range(n + 1):
        t = i / n
        mt = 1 - t
        out.append((mt * mt * p0[0] + 2 * mt * t * p1[0] + t * t * p2[0],
                    mt * mt * p0[1] + 2 * mt * t * p1[1] + t * t * p2[1]))
    return out


def catmull(points, samples=18, closed=False):
    """Smooth Catmull-Rom curve through points."""
    pts = list(points)
    if closed:
        ext = [pts[-1]] + pts + [pts[0], pts[1]]
    else:
        ext = [pts[0]] + pts + [pts[-1]]
    out = []
    for i in range(1, len(ext) - 2):
        p0, p1, p2, p3 = ext[i - 1], ext[i], ext[i + 1], ext[i + 2]
        for s in range(samples):
            t = s / samples
            t2, t3 = t * t, t * t * t
            x = 0.5 * ((2 * p1[0]) + (-p0[0] + p2[0]) * t + (2 * p0[0] - 5 * p1[0] + 4 * p2[0] - p3[0]) * t2 + (-p0[0] + 3 * p1[0] - 3 * p2[0] + p3[0]) * t3)
            y = 0.5 * ((2 * p1[1]) + (-p0[1] + p2[1]) * t + (2 * p0[1] - 5 * p1[1] + 4 * p2[1] - p3[1]) * t2 + (-p0[1] + 3 * p1[1] - 3 * p2[1] + p3[1]) * t3)
            out.append((x, y))
    if not closed:
        out.append(pts[-1])
    return out


def ellipse_pts(cx, cy, rx, ry, rot=0.0, a0=0.0, a1=360.0, n=180):
    """Ellipse (or elliptical arc) points; angles in degrees, screen-space clockwise."""
    r = math.radians(rot)
    cr, sr = math.cos(r), math.sin(r)
    out = []
    for i in range(n + 1):
        a = math.radians(a0 + (a1 - a0) * i / n)
        x, y = rx * math.cos(a), ry * math.sin(a)
        out.append((cx + x * cr - y * sr, cy + x * sr + y * cr))
    return out


def rot_pt(x, y, cx, cy, deg):
    """Rotate (x, y) around (cx, cy) in screen space (positive = clockwise)."""
    r = math.radians(deg)
    cr, sr = math.cos(r), math.sin(r)
    dx, dy = x - cx, y - cy
    return (cx + dx * cr - dy * sr, cy + dx * sr + dy * cr)


def star_pts(cx, cy, r, inner=0.26, rot=0.0, n=4):
    out = []
    for i in range(n * 2):
        a = math.radians(rot - 90) + i * math.pi / n
        rad = r if i % 2 == 0 else r * inner
        out.append((cx + rad * math.cos(a), cy + rad * math.sin(a)))
    return out


def unit(dx, dy):
    d = math.hypot(dx, dy) or 1.0
    return (dx / d, dy / d)


def resample(points, spacing):
    """Evenly resample an open polyline; returns points at ~spacing intervals."""
    if len(points) < 2:
        return list(points)
    out = [points[0]]
    acc = 0.0
    prev = points[0]
    for p in points[1:]:
        seg = math.hypot(p[0] - prev[0], p[1] - prev[1])
        if seg <= 1e-9:
            continue
        d = spacing - acc
        while d <= seg:
            t = d / seg
            q = (prev[0] + (p[0] - prev[0]) * t, prev[1] + (p[1] - prev[1]) * t)
            out.append(q)
            d += spacing
        acc = seg - (d - spacing)
        prev = p
    return out


def dash_segments(points, dash=14.0, gap=12.0, phase=0.0):
    """Split a polyline into dash segments."""
    dense = resample(points, 1.0)
    if not dense:
        return []
    segs = []
    cur = []
    period = dash + gap
    i = 0.0
    for p in dense:
        in_dash = ((i + phase) % period) < dash
        if in_dash:
            cur.append(p)
        else:
            if len(cur) > 1:
                segs.append(cur)
            cur = []
        i += 1.0
    if len(cur) > 1:
        segs.append(cur)
    return segs


def blob_pts(cx, cy, r, wobble=((3, 0.07, 0.6), (5, 0.045, 2.1)), n=200, sx=1.0, sy=1.0, rot=0.0):
    """Organic closed blob from a polar radius function."""
    out = []
    for i in range(n):
        a = 2 * math.pi * i / n
        rr = 1.0
        for k, amp, ph in wobble:
            rr += amp * math.sin(k * a + ph)
        x, y = r * rr * math.cos(a) * sx, r * rr * math.sin(a) * sy
        if rot:
            r_, c_ = math.radians(rot), None
            cr, sr = math.cos(r_), math.sin(r_)
            x, y = x * cr - y * sr, x * sr + y * cr
        out.append((cx + x, cy + y))
    return out


# ----------------------------------------------------------------------------
# Pen: scaled ImageDraw wrapper
# ----------------------------------------------------------------------------
class Pen:
    def __init__(self, img, s=S):
        self.img = img
        self.S = s
        self.d = ImageDraw.Draw(img)

    def _w(self, width):
        return max(1, int(round(width * self.S)))

    def rr(self, x0, y0, x1, y1, r=0, fill=None, outline=None, width=0):
        x0, x1 = min(x0, x1), max(x0, x1)
        y0, y1 = min(y0, y1), max(y0, y1)
        r = max(0.0, min(r, (x1 - x0) / 2, (y1 - y0) / 2))
        self.d.rounded_rectangle(
            [x0 * self.S, y0 * self.S, x1 * self.S, y1 * self.S],
            radius=r * self.S,
            fill=fill,
            outline=outline,
            width=self._w(width) if outline is not None else 0,
        )

    def disc(self, cx, cy, r, fill=None, outline=None, width=0):
        self.d.ellipse(
            [(cx - r) * self.S, (cy - r) * self.S, (cx + r) * self.S, (cy + r) * self.S],
            fill=fill,
            outline=outline,
            width=self._w(width) if outline is not None else 0,
        )

    def ell(self, cx, cy, rx, ry, fill=None, outline=None, width=0, rot=0.0):
        if rot % 180 == 0:
            self.d.ellipse(
                [(cx - rx) * self.S, (cy - ry) * self.S, (cx + rx) * self.S, (cy + ry) * self.S],
                fill=fill,
                outline=outline,
                width=self._w(width) if outline is not None else 0,
            )
        else:
            pts = ellipse_pts(cx, cy, rx, ry, rot=rot, n=120)
            if fill is not None:
                self.d.polygon([(x * self.S, y * self.S) for x, y in pts], fill=fill)
            if outline is not None:
                self.line(pts + [pts[0]], fill=outline, width=width, cap="none")

    def poly(self, pts, fill=None, outline=None, width=0, closed=True):
        sp = [(x * self.S, y * self.S) for x, y in pts]
        if fill is not None:
            self.d.polygon(sp, fill=fill)
        if outline is not None:
            loop = sp + ([sp[0]] if closed else [])
            w = self._w(width)
            self.d.line(loop, fill=outline, width=w, joint="curve")
            if not closed:
                for p in (loop[0], loop[-1]):
                    rr = w / 2
                    self.d.ellipse([p[0] - rr, p[1] - rr, p[0] + rr, p[1] + rr], fill=outline)

    def line(self, pts, fill, width, cap="round", joint="curve"):
        if len(pts) < 2:
            return
        sp = [(x * self.S, y * self.S) for x, y in pts]
        w = self._w(width)
        if joint == "curve":
            self.d.line(sp, fill=fill, width=w, joint="curve")
        else:
            for a, b in zip(sp[:-1], sp[1:]):
                self.d.line([a, b], fill=fill, width=w)
        if cap == "round":
            rr = w / 2
            seen = []
            for p in (sp[0], sp[-1]):
                if not seen or seen[-1] != p:
                    self.d.ellipse([p[0] - rr, p[1] - rr, p[0] + rr, p[1] + rr], fill=fill)
                    seen.append(p)

    def arc(self, cx, cy, r, a0, a1, fill, width, cap="round"):
        pts = ellipse_pts(cx, cy, r, r, a0=a0, a1=a1, n=max(16, int(abs(a1 - a0) / 3)))
        if cap == "round":
            self.line(pts, fill=fill, width=width, cap="round")
        else:
            w = self._w(width)
            self.d.line([(x * self.S, y * self.S) for x, y in pts], fill=fill, width=w, joint="curve")

    def ring(self, cx, cy, r, width, fill=None, alpha=None):
        if alpha is not None:
            fill = fill[:3] + (alpha,) if len(fill) == 3 else fill
        pts = ellipse_pts(cx, cy, r, r, n=180)
        self.line(pts + [pts[0]], fill=fill, width=width, cap="none")

    def arc_ellipse(self, cx, cy, rx, ry, a0, a1, fill, width, rot=0.0, cap="round"):
        pts = ellipse_pts(cx, cy, rx, ry, rot=rot, a0=a0, a1=a1, n=max(20, int(abs(a1 - a0) / 2.5)))
        self.line(pts, fill=fill, width=width, cap=cap)


# ----------------------------------------------------------------------------
# Layer
# ----------------------------------------------------------------------------
class Layer:
    def __init__(self, art):
        self.art = art
        self.S = art.S
        self.img = Image.new("RGBA", art.size, (0, 0, 0, 0))
        self.p = Pen(self.img, self.S)

    def rotate(self, deg, cx, cy):
        self.img = self.img.rotate(-deg, resample=Image.BICUBIC, center=(cx * self.S, cy * self.S))
        self.p = Pen(self.img, self.S)
        return self


# ----------------------------------------------------------------------------
# Art: the canvas
# ----------------------------------------------------------------------------
class Art:
    def __init__(self, seed=0, bg=None, grain=2.8):
        self.S = S
        self.size = (W * S, H * S)
        self.seed = seed
        self.grain = grain
        self.rng = random.Random(seed)
        self.img = Image.new("RGBA", self.size, (255, 255, 255, 255))
        self._gc = {}
        self.dark = False

    # -- background ---------------------------------------------------------
    def background(self, mode="light", stops=None, angle=118, glows=None):
        self.dark = mode == "dark"
        if stops is None:
            if mode == "dark":
                stops = [(0.0, (16, 13, 40)), (0.48, (24, 19, 58)), (1.0, (41, 29, 88))]
            else:
                stops = [(0.0, (255, 252, 246)), (0.46, (252, 246, 238)), (1.0, (242, 237, 250))]
        g = self.grad(stops, angle=angle)
        self.img = g
        if glows:
            for gx, gy, gr, col, a, pwr in glows:
                self.glow(gx, gy, gr, col, a, power=pwr)
        return self

    # -- gradients ----------------------------------------------------------
    def grad(self, stops, angle=90, span=None):
        """Linear gradient image (RGBA, opaque).  angle: 0 = left->right, 90 = top->bottom."""
        key = (tuple(stops), float(angle), span)
        hit = self._gc.get(key)
        if hit is not None:
            return hit
        w, h = self.size
        if span is None:
            span = (0, 0, W, H)
        a = math.radians(angle)
        ca, sa = math.cos(a), math.sin(a)
        xs = np.linspace(span[0] * S, span[2] * S, w, dtype=np.float32)
        ys = np.linspace(span[1] * S, span[3] * S, h, dtype=np.float32)
        X, Y = np.meshgrid(xs, ys)
        proj = X * ca + Y * sa
        corners = [span[0] * S * ca + span[1] * S * sa, span[2] * S * ca + span[1] * S * sa,
                   span[0] * S * ca + span[3] * S * sa, span[2] * S * ca + span[3] * S * sa]
        tmin, tmax = min(corners), max(corners)
        t = np.clip((proj - tmin) / max(1e-6, (tmax - tmin)), 0, 1)
        pos = np.array([s[0] for s in stops], dtype=np.float32)
        arr = np.empty((h, w, 4), dtype=np.uint8)
        for ci in range(3):
            vals = np.array([s[1][ci] for s in stops], dtype=np.float32)
            arr[..., ci] = np.clip(np.interp(t, pos, vals), 0, 255).astype(np.uint8)
        if any(len(s[1]) == 4 for s in stops):
            vals = np.array([(s[1][3] if len(s[1]) == 4 else 255) for s in stops], dtype=np.float32)
            arr[..., 3] = np.clip(np.interp(t, pos, vals), 0, 255).astype(np.uint8)
        else:
            arr[..., 3] = 255
        img = Image.fromarray(arr, "RGBA")
        if len(self._gc) > 6:
            self._gc.pop(next(iter(self._gc)))
        self._gc[key] = img
        return img

    def radial_alpha(self, cx, cy, rx, ry, power=2.0):
        """L mask with a soft radial falloff (for glows)."""
        w, h = self.size
        xs = (np.arange(w, dtype=np.float32) / S - cx) / max(rx, 1e-3)
        ys = (np.arange(h, dtype=np.float32) / S - cy) / max(ry, 1e-3)
        d = np.sqrt(xs[None, :] ** 2 + ys[:, None] ** 2)
        v = np.clip(1.0 - d, 0, 1) ** power
        return Image.fromarray((v * 255).astype(np.uint8), "L")

    # -- masks / fills / shadows -------------------------------------------
    def mask(self, fn):
        m = Image.new("L", self.size, 0)
        fn(Pen(m, self.S))
        return m

    def fill(self, mask, fill, alpha=255):
        if isinstance(fill, Image.Image):
            layer = fill if fill.mode == "RGBA" else fill.convert("RGBA")
            layer = layer.copy()
            m = mask if alpha == 255 else mask.point(lambda v: v * alpha // 255)
            layer.putalpha(ImageChops.multiply(m, layer.getchannel("A")))
        else:
            a = alpha
            if len(fill) == 4:
                a = a * fill[3] // 255
                fill = fill[:3]
            m = mask if a == 255 else mask.point(lambda v: v * a // 255)
            layer = Image.new("RGBA", self.size, (fill[0], fill[1], fill[2], 255))
            layer.putalpha(m)
        self.img = Image.alpha_composite(self.img, layer)

    def shadow(self, mask, dx=0, dy=12, blur=20, color=(32, 25, 84), alpha=60):
        if alpha <= 0:
            return
        m = Image.new("L", self.size, 0)
        m.paste(mask, (int(round(dx * S)), int(round(dy * S))))
        if blur > 0:
            m = m.filter(ImageFilter.GaussianBlur(blur * S))
        m = m.point(lambda v: v * alpha // 255)
        self.fill(m, color)

    def glow(self, cx, cy, rx, color, alpha=70, ry=None, power=2.0):
        ry = rx if ry is None else ry
        m = self.radial_alpha(cx, cy, rx, ry, power)
        self.fill(m, color, alpha)

    def glow_mask(self, mask, color, alpha=70, blur=24):
        m = mask.filter(ImageFilter.GaussianBlur(blur * S))
        self.fill(m, color, alpha)

    # -- direct drawing -----------------------------------------------------
    def draw(self, fn, shadow=None):
        """Draw on a transparent layer and composite (alpha-safe)."""
        L = Layer(self)
        fn(L.p)
        if shadow:
            self.shadow(L.img.getchannel("A"), *shadow)
        self.img = Image.alpha_composite(self.img, L.img)
        return L

    def gshape(self, fn, fill, alpha=255, shadow=None):
        """Gradient/solid shape from a mask builder: fn(pen) with fill=255."""
        m = self.mask(fn)
        if shadow:
            self.shadow(m, *shadow)
        self.fill(m, fill, alpha)
        return m

    def stroke(self, fn, color, alpha=255, blur=0, glow=0):
        """Stroke mask built with fn(pen); optional blur and glow."""
        m = self.mask(fn)
        if glow:
            self.glow_mask(m, color, glow, blur=blur or 16)
        else:
            if blur:
                m = m.filter(ImageFilter.GaussianBlur(blur * S))
            self.fill(m, color, alpha)
        return m

    def paste(self, layer, shadow=None, rotate=None, center=None):
        img = layer.img
        if shadow:
            self.shadow(img.getchannel("A"), *shadow)
        if rotate:
            if center is None:
                center = (W / 2, H / 2)
            a = img.getchannel("A").rotate(-rotate, resample=Image.BICUBIC, center=(center[0] * S, center[1] * S))
            c = img.convert("RGB").rotate(-rotate, resample=Image.BICUBIC, center=(center[0] * S, center[1] * S))
            img = c.convert("RGBA")
            img.putalpha(a)
        self.img = Image.alpha_composite(self.img, img)

    # -- save ---------------------------------------------------------------
    def save(self, path, grain=None):
        grain = self.grain if grain is None else grain
        out = self.img.convert("RGB").resize((W, H), Image.LANCZOS)
        arr = np.asarray(out).astype(np.float32)
        rng = np.random.default_rng(self.seed * 7919 + 17)
        if grain > 0:
            mono = rng.normal(0.0, grain, (H, W, 1)).astype(np.float32)
            chroma = rng.normal(0.0, grain * 0.32, (H, W, 3)).astype(np.float32)
            # gentle low-frequency paper mottling
            low = rng.normal(0.0, 1.0, (H // 10 + 2, W // 10 + 2)).astype(np.float32)
            low_img = Image.fromarray(((low - low.min()) / (low.max() - low.min() + 1e-6) * 255).astype(np.uint8), "L")
            low_img = low_img.resize((W, H), Image.BICUBIC).filter(ImageFilter.GaussianBlur(10))
            mott = (np.asarray(low_img).astype(np.float32) - 127.5) * (grain * 0.022)
            arr = arr + mono + chroma + mott[..., None]
        arr = np.clip(arr, 0, 255).astype(np.uint8)
        os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
        Image.fromarray(arr, "RGB").save(path, "PNG", optimize=True)
        return path
