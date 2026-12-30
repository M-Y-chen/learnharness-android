"""Biology illustrations: leaf, cell, dna."""

from __future__ import annotations

import math

from artkit import *
from helpers import *


# ----------------------------------------------------------------------------
# leaf - photosynthesis: stylised leaf, sun, dewdrops
# ----------------------------------------------------------------------------
def _dewdrop(art, cx, cy, r, falling=False):
    def fn(p):
        p.disc(cx, cy + r * 0.22, r, fill=255)
        p.poly([(cx, cy - r * 1.45), (cx - r * 0.78, cy + r * 0.15), (cx + r * 0.78, cy + r * 0.15)], fill=255)
    m = art.mask(fn)
    art.shadow(m, 0, 7, 8, (10, 70, 66), 85)
    g = art.grad([(0, (245, 254, 255)), (0.45, (168, 235, 250)), (1, (64, 164, 228))], angle=112,
                 span=(cx - r, cy - r * 1.2, cx + r, cy + r * 1.2))
    art.fill(m, g)
    # lower rim light + highlight
    art.fill(art.mask(lambda p: (p.arc(cx, cy + r * 0.22, r * 0.74, 20, 140, fill=255, width=r * 0.14))), WHITE, 110)
    art.fill(art.mask(lambda p: p.ell(cx - r * 0.32, cy + r * 0.02, r * 0.22, r * 0.34, fill=255, rot=-24)), WHITE, 190)
    art.fill(art.mask(lambda p: p.disc(cx + r * 0.34, cy + r * 0.46, r * 0.10, fill=255)), WHITE, 110)


def leaf():
    art = Art(seed=301, grain=2.6)
    art.background("light", glows=[
        (110, 100, 450, (255, 214, 146), 62, 2.0),
        (1070, 130, 470, (180, 238, 196), 52, 2.2),
        (1040, 730, 480, (104, 230, 214), 48, 2.2),
        (90, 740, 400, (190, 176, 255), 38, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    soft_disc(art, 548, 418, 300, WHITE, 92, blur=46)
    dashed(art, ellipse_pts(548, 418, 344, 344, n=160), LAVENDER, 3, 7, 11, 150)

    B, T = (332.0, 660.0), (850.0, 160.0)
    L = math.hypot(T[0] - B[0], T[1] - B[1])
    u = ((T[0] - B[0]) / L, (T[1] - B[1]) / L)
    n = (-u[1], u[0])

    def axis(s):
        bow = 18.0 * math.sin(math.pi * s)
        return (B[0] + u[0] * L * s + n[0] * bow, B[1] + u[1] * L * s + n[1] * bow)

    def width(s):
        s = clamp(s, 0.0, 1.0)
        return 152.0 * (math.sin(math.pi * s) ** 0.84) * (1.0 + 0.05 * math.sin(3 * math.pi * s + 0.3))

    ss = [i / 90.0 for i in range(91)]
    side_a = [(axis(s)[0] + n[0] * width(s), axis(s)[1] + n[1] * width(s)) for s in ss]
    side_b = [(axis(s)[0] - n[0] * width(s), axis(s)[1] - n[1] * width(s)) for s in ss]

    # stem behind the leaf
    stem = bez2((346, 650), (318, 702), (276, 722), n=30)
    line_path(art, stem, grad=art.grad([(0, (44, 186, 132)), (1, (10, 136, 128))], angle=90, span=(276, 640, 350, 724)),
              width=13, shadow=(0, 8, 10, (16, 66, 60), 60))

    leaf_pts = side_a + list(reversed(side_b))
    ml = art.mask(lambda p: p.poly(leaf_pts, fill=255))
    art.shadow(ml, 0, 24, 34, (14, 64, 60), 78)
    art.fill(ml, art.grad([(0, (8, 140, 130)), (0.4, (34, 178, 138)), (0.75, (84, 204, 138)), (1, (160, 228, 152))],
                          angle=-44, span=(292, 160, 862, 676)))

    # shade the lower half, highlight the upper half
    lower = [(axis(s)[0], axis(s)[1]) for s in ss] + [(axis(s)[0] + n[0] * width(s), axis(s)[1] + n[1] * width(s)) for s in reversed(ss)]
    m_low = clip_mask(ml, art.mask(lambda p: p.poly(lower, fill=255)))
    art.fill(m_low, (6, 104, 96), 42)
    upper = [(axis(s)[0], axis(s)[1]) for s in ss] + [(axis(s)[0] - n[0] * width(s), axis(s)[1] - n[1] * width(s)) for s in reversed(ss)]
    m_up = clip_mask(ml, art.mask(lambda p: p.poly(upper, fill=255)))
    art.fill(m_up, (232, 255, 214), 34)

    # soft gloss streak
    gloss = [(axis(s)[0] - n[0] * width(s) * 0.58, axis(s)[1] - n[1] * width(s) * 0.58) for s in [i / 40.0 for i in range(12, 36)]]
    line_path(art, gloss, color=(240, 255, 226), width=15, a=58, blur=7)

    # veins
    vein_col = (218, 250, 214)
    for s in [0.13, 0.25, 0.37, 0.49, 0.61, 0.73, 0.84]:
        p0 = axis(s)
        for sgn in (1, -1):
            se = min(s + 0.17, 0.985)
            end = (axis(se)[0] + sgn * n[0] * width(se) * 0.88, axis(se)[1] + sgn * n[1] * width(se) * 0.88)
            ctrl = (axis(s + 0.06)[0] + sgn * n[0] * width(s + 0.04) * 0.58, axis(s + 0.06)[1] + sgn * n[1] * width(s + 0.04) * 0.58)
            pts = bez2(p0, ctrl, end, n=26)
            line_path(art, pts, color=vein_col, width=5.2, a=185 - (60 if sgn > 0 else 0))
    mid = [axis(s) for s in [i / 60.0 for i in range(2, 59)]]
    line_path(art, mid, grad=art.grad([(0, (210, 250, 206)), (1, (250, 252, 224))], angle=-44, span=(300, 160, 860, 660)),
              width=9.5, a=235, shadow=(0, 3, 5, (6, 86, 76), 70))

    # sun
    art.glow(968, 168, 205, (255, 214, 130), 92, power=2.2)
    art.glow(968, 168, 120, (255, 230, 160), 70, power=2.0)
    ray_pts = []
    for k in range(8):
        a = math.radians(k * 45 + 22.5)
        ray_pts.append(((968 + math.cos(a) * 82, 168 + math.sin(a) * 82), (968 + math.cos(a) * 112, 168 + math.sin(a) * 112)))
    rm = art.mask(lambda p: [p.line([a, b], 255, 11) for a, b in ray_pts])
    art.fill(rm, art.grad([(0, (255, 226, 150)), (1, (243, 160, 36))], angle=120, span=(856, 56, 1080, 280)))
    art.gshape(lambda p: p.disc(968, 168, 60, fill=255),
               art.grad([(0, (255, 247, 208)), (0.5, (255, 214, 116)), (1, (243, 160, 36))], angle=120, span=(908, 108, 1028, 228)),
               shadow=(0, 14, 20, (130, 80, 16), 70))
    art.gshape(lambda p: p.arc(968, 168, 38, 195, 260, fill=255, width=8), WHITE, 95)

    # dewdrops
    _dewdrop(art, 592, 424, 20)
    _dewdrop(art, 676, 352, 14)
    _dewdrop(art, 884, 592, 15, falling=True)
    dashed(art, [(870, 536), (868, 552)], SKY, 4, 5, 8, 150)
    dashed(art, [(896, 546), (893, 562)], SKY, 4, 5, 8, 110)

    sparkle(art, 412, 196, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 936, 562, 13, TEAL_LIGHT, 235, glow=65, glow_color=TEAL)
    sparkle(art, 246, 556, 11, LAVENDER, 230, glow=55, glow_color=VIOLET)
    sparkle(art, 748, 130, 10, AMBER_LIGHT, 225, glow=50)
    sparkle(art, 1088, 430, 10, TEAL_LIGHT, 225, glow=50)
    sparkle(art, 92, 470, 9, AMBER_LIGHT, 220, glow=45)
    soft_dots(art, [(700, 640, 8, AMBER, 160), (822, 260, 7, TEAL, 150), (238, 250, 7, AMBER_LIGHT, 160),
                    (1060, 640, 7, VIOLET, 140), (140, 640, 6, TEAL, 140), (520, 682, 6, AMBER, 150)])
    return art


# ----------------------------------------------------------------------------
# cell - animal cell with nucleus, mitochondria, Golgi and ATP sparks
# ----------------------------------------------------------------------------
def _capsule_pts(cx, cy, w, h, rot=0.0):
    r = h / 2.0
    half = w / 2.0 - r
    pts = []
    for i in range(13):
        a = math.radians(-90 + 180 * i / 12)
        pts.append((half + r * math.cos(a), r * math.sin(a)))
    for i in range(13):
        a = math.radians(90 + 180 * i / 12)
        pts.append((-half + r * math.cos(a), r * math.sin(a)))
    return [rot_pt(cx + x, cy + y, cx, cy, rot) for x, y in pts]


def _mito(art, cx, cy, w, h, rot, thick=7.0):
    m = art.mask(lambda p: p.poly(_capsule_pts(cx, cy, w, h, rot), fill=255))
    art.shadow(m, 0, 10, 12, (86, 42, 36), 78)
    ang = -18 + rot
    art.fill(m, art.grad([(0, (255, 232, 164)), (0.5, (255, 174, 90)), (1, (238, 108, 100))], angle=ang,
                         span=(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2)))
    mo = art.mask(lambda p: (p.poly(_capsule_pts(cx, cy, w, h, rot), fill=255),
                             p.poly(_capsule_pts(cx, cy, w - 7, h - 7, rot), fill=0)))
    art.fill(mo, (198, 88, 72), 95)
    base = [(-w * 0.33, h * 0.18), (-w * 0.24, -h * 0.20), (-w * 0.15, h * 0.20), (-w * 0.05, -h * 0.20),
            (w * 0.06, h * 0.20), (w * 0.16, -h * 0.20), (w * 0.26, h * 0.17), (w * 0.35, -h * 0.06)]
    pts = [rot_pt(cx + x, cy + y, cx, cy, rot) for x, y in base]
    line_path(art, pts, color=(255, 245, 218), width=thick, a=220)
    hx, hy = rot_pt(cx - w * 0.20, cy - h * 0.27, cx, cy, rot)
    art.gshape(lambda p: p.ell(hx, hy, w * 0.17, h * 0.10, fill=255, rot=rot), WHITE, 110)


def cell():
    art = Art(seed=302, grain=2.6)
    art.background("light", glows=[
        (140, 300, 460, (190, 172, 255), 62, 2.0),
        (1050, 150, 460, (255, 200, 170), 56, 2.2),
        (1040, 730, 460, (104, 230, 214), 46, 2.2),
        (100, 760, 400, (255, 206, 150), 40, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    soft_disc(art, 558, 412, 300, WHITE, 92, blur=46)
    dashed(art, ellipse_pts(558, 412, 344, 344, n=160), LAVENDER, 3, 7, 11, 150)

    wob = ((3, 0.034, 0.5), (5, 0.022, 1.8), (7, 0.010, 0.2))
    outer = blob_pts(560, 408, 252, wobble=wob, n=220)
    mo = art.mask(lambda p: p.poly(outer, fill=255))
    art.shadow(mo, 0, 24, 40, (50, 34, 104), 66)
    art.fill(mo, art.grad([(0, (190, 170, 255)), (0.45, (128, 108, 244)), (0.8, (84, 96, 228)), (1, (48, 170, 190))],
                          angle=125, span=(308, 156, 812, 660)))
    inner = blob_pts(560, 408, 239, wobble=wob, n=220)
    mi = art.mask(lambda p: p.poly(inner, fill=255))
    art.fill(mi, art.grad([(0, (255, 249, 240)), (0.5, (255, 241, 234)), (1, (243, 234, 255))], angle=125,
                          span=(321, 169, 799, 647)))
    # membrane gloss + inner highlight
    line_path(art, ellipse_pts(560, 408, 244, 244, a0=196, a1=238, n=26), color=(255, 255, 255), width=8, a=150)
    art.glow(470, 300, 120, (255, 255, 255), 110, ry=70, power=2.2)

    # ribosomes
    import random as _r
    rng = _r.Random(42)
    dots = []
    while len(dots) < 20:
        x = rng.uniform(350, 780)
        y = rng.uniform(210, 620)
        if (x - 560) ** 2 + (y - 408) ** 2 > 210 ** 2:
            continue
        if (x - 500) ** 2 + (y - 365) ** 2 < 100 ** 2:
            continue
        dots.append((x, y, rng.uniform(2.8, 5.0), rng.choice([INDIGO, VIOLET, AMBER, TEAL_DEEP]), rng.randint(90, 160)))
    soft_dots(art, dots)

    # Golgi apparatus (top-right)
    for i, (col, wd) in enumerate([(TEAL_LIGHT, 8.5), (TEAL, 8), (TEAL_DEEP, 7.5), (TEAL, 7)]):
        pts = ellipse_pts(676, 296 + i * 15, 42 - i * 5, 22 - i * 2.5, rot=-28, a0=205, a1=338, n=34)
        line_path(art, pts, color=col, width=wd, a=225)
    art.gshape(lambda p: p.disc(640, 356, 7, fill=255), TEAL, 220)
    art.gshape(lambda p: p.disc(708, 340, 6, fill=255), TEAL_LIGHT, 220)

    # nucleus
    nx, ny, nr = 500, 365, 85
    mn = art.mask(lambda p: p.disc(nx, ny, nr, fill=255))
    art.glow(nx, ny, 130, VIOLET, 55)
    art.shadow(mn, 0, 10, 16, (40, 24, 90), 85)
    art.fill(mn, art.grad([(0, (138, 124, 252)), (0.5, (96, 88, 236)), (1, (58, 52, 188))], angle=125,
                          span=(nx - nr, ny - nr, nx + nr, ny + nr)))
    # chromatin squiggles
    for pts in [
        bez2((446, 344), (466, 314), (506, 320), n=24),
        bez2((476, 400), (500, 420), (538, 400), n=24),
        bez2((532, 342), (552, 360), (546, 388), n=24),
        bez2((450, 376), (462, 392), (478, 388), n=20),
    ]:
        line_path(art, pts, color=(188, 178, 255), width=6.5, a=115)
    art.gshape(lambda p: p.ell(nx - 32, ny - 38, 34, 16, fill=255, rot=-28), WHITE, 85)
    # nucleolus
    art.gshape(lambda p: p.disc(521, 386, 27, fill=255),
               art.grad([(0, (255, 232, 160)), (1, (243, 158, 32))], angle=120, span=(494, 359, 548, 413)),
               shadow=(0, 5, 8, (70, 40, 10), 70))
    art.gshape(lambda p: p.disc(513, 378, 8, fill=255), WHITE, 150)

    # mitochondria
    _mito(art, 684, 488, 148, 64, -24, thick=7.2)
    _mito(art, 470, 550, 116, 52, 14, thick=6.6)

    # vesicles
    for vx, vy, vr, c1, c2 in [(676, 584, 14, MINT, TEAL), (434, 610, 10, LAVENDER, VIOLET), (620, 226, 12, AMBER_LIGHT, AMBER)]:
        art.gshape(lambda p, a=(vx, vy, vr): p.disc(a[0], a[1], a[2], fill=255),
                   art.grad([(0, c1), (1, c2)], angle=120, span=(vx - vr, vy - vr, vx + vr, vy + vr)),
                   shadow=(0, 5, 7, (40, 30, 90), 60))
        art.gshape(lambda p, a=(vx, vy, vr): p.disc(a[0] - a[2] * 0.32, a[1] - a[2] * 0.34, a[2] * 0.26, fill=255), WHITE, 160)

    # energy (ATP) bolts outside the cell
    bolt(art, 884, 316, s=1.16, rot=12, color=AMBER_LIGHT, glow=115, glow_color=AMBER)
    bolt(art, 904, 506, s=0.82, rot=-10, color=AMBER, glow=90, glow_color=AMBER)
    bolt(art, 320, 228, s=0.74, rot=-16, color=AMBER_LIGHT, glow=90, glow_color=AMBER)

    # a small neighbouring cell (bottom-left)
    small = blob_pts(210, 648, 48, wobble=((3, 0.05, 0.8), (5, 0.03, 2.0)), n=80)
    ms = art.mask(lambda p: p.poly(small, fill=255))
    art.shadow(ms, 0, 14, 18, (46, 34, 96), 55)
    art.fill(ms, art.grad([(0, (255, 250, 242)), (1, (230, 248, 244))], angle=120, span=(160, 598, 260, 698)))
    art.fill(art.mask(lambda p: (p.poly(small, fill=255), p.poly(blob_pts(210, 648, 41, wobble=((3, 0.05, 0.8), (5, 0.03, 2.0)), n=80), fill=0))),
             art.grad([(0, (104, 232, 218)), (1, (18, 172, 160))], angle=120, span=(160, 598, 260, 698)))
    art.gshape(lambda p: p.disc(200, 642, 14, fill=255), VIOLET, 220)
    art.gshape(lambda p: p.disc(226, 660, 7, fill=255), AMBER, 220)

    sparkle(art, 250, 176, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 968, 176, 13, TEAL_LIGHT, 235, glow=65, glow_color=TEAL)
    sparkle(art, 1002, 664, 11, AMBER_LIGHT, 230, glow=55)
    sparkle(art, 142, 486, 10, LAVENDER, 230, glow=50, glow_color=VIOLET)
    sparkle(art, 768, 692, 10, VIOLET, 225, glow=50)
    soft_dots(art, [(112, 180, 8, AMBER, 160), (1008, 424, 7, TEAL, 150), (836, 226, 6, LAVENDER, 150),
                    (360, 736, 7, TEAL, 140), (116, 560, 6, AMBER, 140), (1000, 560, 7, VIOLET, 140)])
    return art


# ----------------------------------------------------------------------------
# dna - glowing double helix with base-pair rungs
# ----------------------------------------------------------------------------
def dna():
    art = Art(seed=303, grain=2.8)
    art.background("dark", glows=[
        (280, 590, 500, (18, 160, 168), 46, 2.2),
        (920, 260, 520, (112, 88, 244), 66, 2.2),
        (640, 430, 400, (150, 112, 255), 44, 2.2),
        (220, 140, 360, (255, 168, 76), 24, 2.2),
    ])
    starfield(art, 62, seed=9, colors=(WHITE, TEAL_LIGHT, LAVENDER, HONEY), rmin=1.0, rmax=2.6, amin=35, amax=150,
              avoid=[(560, 400, 250), (700, 250, 160)])
    ring(art, 600, 400, 336, 2.5, LAVENDER, 32)
    dashed(art, ellipse_pts(600, 400, 372, 372, n=160), LAVENDER, 2.5, 6, 12, 70)
    ring(art, 600, 400, 268, 2, TEAL_LIGHT, 28)

    A, Bp = (330.0, 695.0), (860.0, 115.0)
    LL = math.hypot(Bp[0] - A[0], Bp[1] - A[1])
    u = ((Bp[0] - A[0]) / LL, (Bp[1] - A[1]) / LL)
    n = (-u[1], u[0])
    turns, phase, amp = 2.35, 0.5, 108.0

    def strands(t):
        ax = A[0] + u[0] * LL * t
        ay = A[1] + u[1] * LL * t
        off = amp * math.sin(2 * math.pi * turns * t + phase)
        return (ax + n[0] * off, ay + n[1] * off), (ax - n[0] * off, ay - n[1] * off), off

    ts = [i / 220.0 for i in range(221)]
    s1 = [strands(t)[0] for t in ts]
    s2 = [strands(t)[1] for t in ts]

    # base-pair rungs
    rung_cols = [(255, 216, 140), (255, 150, 186), (255, 248, 230), (130, 236, 222)]
    rung_geo = []
    t = 0.045
    i = 0
    while t < 0.965:
        p1, p2, off = strands(t)
        if abs(off) > 24:
            rung_geo.append((p1, p2, rung_cols[i % 4]))
            i += 1
        t += 0.036
    rm = art.mask(lambda p: [(p.line([a, b], 255, 8.5), p.disc(a[0], a[1], 8.0, fill=255), p.disc(b[0], b[1], 8.0, fill=255))
                             for a, b, c in rung_geo])
    art.glow_mask(rm, VIOLET, 55, blur=16)
    L = Layer(art)
    for a, b, c in rung_geo:
        col = (c[0], c[1], c[2], 205)
        L.p.line([a, b], fill=col, width=8.5, cap="round")
        lighter = (min(255, c[0] + 20), min(255, c[1] + 20), min(255, c[2] + 20), 245)
        L.p.disc(a[0], a[1], 8.4, fill=lighter)
        L.p.disc(b[0], b[1], 8.4, fill=lighter)
    art.paste(L)

    # strands with glow + gradient
    ang = math.degrees(math.atan2(u[1], u[0]))
    span = (300, 700, 890, 100)
    m1 = art.mask(lambda p: p.line(s1, fill=255, width=17))
    art.glow_mask(m1, TEAL, 75, blur=18)
    art.fill(m1, art.grad([(0, (140, 246, 230)), (0.45, (36, 204, 186)), (0.78, (40, 150, 210)), (1, (96, 112, 246))],
                          angle=ang, span=span))
    m2 = art.mask(lambda p: p.line(s2, fill=255, width=17))
    art.glow_mask(m2, VIOLET, 85, blur=18)
    art.fill(m2, art.grad([(0, (255, 228, 168)), (0.32, (255, 190, 96)), (0.62, (255, 140, 176)), (0.85, (190, 130, 250)), (1, (150, 110, 244))],
                          angle=ang, span=span))
    # specular highlights
    line_path(art, [(x - 1.5, y - 3.0) for x, y in s1], color=WHITE, width=4.2, a=105)
    line_path(art, [(x - 1.5, y - 3.0) for x, y in s2], color=WHITE, width=4.2, a=110)

    # crossing sparkles
    sparkle(art, 657, 338, 15, (255, 252, 240), 245, glow=80, glow_color=AMBER)
    sparkle(art, 541, 464, 11, (255, 250, 236), 230, glow=60, glow_color=TEAL_LIGHT)
    sparkle(art, 600, 400, 9, LAVENDER, 220, glow=50, glow_color=VIOLET)

    # floating hex "nucleotide" tiles
    for hx, hy, hr, col, al, wd in [(244, 206, 40, LAVENDER, 150, 5.5), (988, 610, 46, TEAL_LIGHT, 150, 5.5),
                                    (1014, 196, 24, AMBER_LIGHT, 190, 0), (170, 568, 19, TEAL_LIGHT, 150, 0)]:
        if wd:
            pts = hex_pts(hx, hy, hr, rot=12)
            line_path(art, pts + [pts[0]], color=col, width=wd, a=al, glow=35, glow_color=col, blur=12)
            pts2 = hex_pts(hx, hy, hr * 0.46, rot=12)
            line_path(art, pts2 + [pts2[0]], color=col, width=3.2, a=al - 30)
        else:
            pts = hex_pts(hx, hy, hr, rot=12)
            art.glow(hx, hy, hr * 2.4, col, 50)
            art.gshape(lambda p, pp=pts: p.poly(pp, fill=255), col, al)

    sparkle(art, 246, 160, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 1004, 420, 13, TEAL_LIGHT, 235, glow=65, glow_color=TEAL)
    sparkle(art, 958, 692, 11, LAVENDER, 230, glow=55, glow_color=VIOLET)
    sparkle(art, 196, 650, 10, TEAL_LIGHT, 225, glow=50, glow_color=TEAL)
    sparkle(art, 782, 92, 10, AMBER_LIGHT, 225, glow=50)
    soft_dots(art, [(120, 340, 8, AMBER, 150), (1080, 340, 8, TEAL, 150), (880, 678, 7, LAVENDER, 140),
                    (380, 130, 7, TEAL_LIGHT, 140), (1120, 520, 6, AMBER, 150), (94, 700, 7, LAVENDER, 130)])
    return art


COMPOSITIONS = {
    "leaf": leaf,
    "cell": cell,
    "dna": dna,
}
