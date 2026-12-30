"""Mathematics illustrations: probability, triangle, growth."""

from __future__ import annotations

import math
from math import exp

from artkit import *
from helpers import *


# ----------------------------------------------------------------------------
# probability - Venn diagram + scatter + dice chips
# ----------------------------------------------------------------------------
def _die_chip(art, cx, cy, size, rot, pips, colors):
    L = Layer(art)
    p = L.p
    p.rr(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2, r=size * 0.26,
         fill=(255, 253, 248, 252), outline=(LAVENDER[0], LAVENDER[1], LAVENDER[2], 220), width=2.6)
    p.rr(cx - size / 2 + 9, cy - size / 2 + 9, cx + size / 2 - 9, cy - size / 2 + size * 0.30,
         r=size * 0.15, fill=(255, 255, 255, 110))
    off = size * 0.225
    r = size * 0.086
    layout = {
        1: [(0, 0)],
        2: [(-off, -off), (off, off)],
        3: [(-off, -off), (0, 0), (off, off)],
        4: [(-off, -off), (off, -off), (-off, off), (off, off)],
        5: [(-off, -off), (off, -off), (0, 0), (-off, off), (off, off)],
        6: [(-off, -off), (off, -off), (-off, 0), (off, 0), (-off, off), (off, off)],
    }[len(pips)]
    for (ox, oy), c in zip(layout, colors):
        p.disc(cx + ox, cy + oy, r, fill=(c[0], c[1], c[2], 255))
        p.disc(cx + ox - r * 0.30, cy + oy - r * 0.32, r * 0.30, fill=(255, 255, 255, 150))
    art.paste(L, shadow=(0, 12, 16, (40, 32, 100), 62), rotate=rot, center=(cx, cy))


def probability():
    art = Art(seed=101, grain=2.6)
    art.background("light", glows=[
        (130, 80, 430, (255, 210, 150), 62, 2.0),
        (1080, 140, 480, (152, 136, 246), 52, 2.2),
        (1060, 740, 480, (110, 228, 214), 42, 2.2),
        (80, 780, 360, (188, 172, 255), 42, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)

    # stage: big soft circle + dashed orbit
    art.gshape(lambda p: p.disc(500, 340, 292, fill=255), WHITE, 196, shadow=(0, 22, 44, (50, 42, 120), 42))
    ring(art, 500, 340, 292, 2.5, LAVENDER, 95)
    dashed(art, ellipse_pts(500, 340, 324, 324, n=140) + [ellipse_pts(500, 340, 324, 324, n=140)[0]],
           LAVENDER, 3, 7, 11, 150)

    A, B, R = (445, 340), (600, 340), 152
    mA = art.mask(lambda p: p.disc(A[0], A[1], R, fill=255))
    mB = art.mask(lambda p: p.disc(B[0], B[1], R, fill=255))
    art.fill(mA, art.grad([(0, (126, 130, 252)), (1, (76, 84, 214))], angle=120, span=(A[0] - R, A[1] - R, A[0] + R, A[1] + R)), 150)
    art.fill(mB, art.grad([(0, (120, 236, 222)), (1, (18, 176, 160))], angle=120, span=(B[0] - R, B[1] - R, B[0] + R, B[1] + R)), 142)
    inter = clip_mask(mA, mB)
    art.fill(inter, art.grad([(0, (255, 222, 142)), (0.55, (250, 178, 58)), (1, (236, 140, 32))], angle=115,
                             span=(A[0], A[1] - R, B[0] + R, A[1] + R)), 240)

    # ring strokes
    gradient_ring(art, A[0], A[1], R, 9, [(0, (150, 140, 255)), (1, (76, 84, 214))], angle=110,
                  span=(A[0] - R, A[1] - R, A[0] + R, A[1] + R))
    gradient_ring(art, B[0], B[1], R, 9, [(0, (110, 236, 220)), (1, (12, 156, 146))], angle=110,
                  span=(B[0] - R, B[1] - R, B[0] + R, B[1] + R))

    # dots inside the three regions
    soft_dots(art, [
        (370, 300, 7, VIOLET, 220), (345, 372, 6, VIOLET, 190), (398, 400, 8, INDIGO, 200),
        (340, 330, 4.5, INDIGO, 170), (405, 282, 5, AMBER, 210), (394, 346, 4.5, TEAL, 170),
    ])
    soft_dots(art, [
        (676, 292, 7, TEAL_DEEP, 210), (700, 366, 6, TEAL, 210), (652, 396, 8, TEAL_LIGHT, 200),
        (672, 330, 5, INDIGO, 170), (642, 292, 4.5, AMBER, 200), (712, 304, 4.5, VIOLET, 180),
    ])
    # stars in the intersection
    sparkle(art, 520, 318, 15, (255, 250, 232), 245, glow=45, glow_color=AMBER)
    soft_dots(art, [(505, 368, 5.5, WHITE, 210), (538, 372, 4.5, WHITE, 180), (540, 322, 4, (255, 248, 230), 210)])

    # scatter panel
    rounded_card(art, 795, 468, 1090, 692, r=30, fill=(255, 255, 255, 234), shadow=(0, 16, 32, (45, 38, 110), 48),
                 outline=((255, 255, 255, 255), 0))
    soft_dots(art, [(822, 492, 5.5, CORAL, 230), (842, 492, 5.5, AMBER, 230), (862, 492, 5.5, TEAL, 230)])
    line_path(art, [(835, 520), (1058, 520)], color=INK, a=26, width=2)
    import random as _r
    rng = _r.Random(77)
    pts = []
    for i in range(25):
        x = 828 + i * 9.6 + rng.uniform(-5, 5)
        yy = 650 - 0.56 * (x - 828) + rng.uniform(-16, 16)
        pts.append((x, yy, rng.uniform(4.2, 7.4), rng.choice([INDIGO, VIOLET, TEAL, AMBER, ROSE]), rng.randint(170, 240)))
    soft_dots(art, pts)
    arrow(art, [(832, 652), (1058, 522)], color=AMBER, width=4.5, head=17, a=230, dash=9, gap=7)

    # dice chips
    _die_chip(art, 170, 150, 96, -10, [0, 0, 0], [INDIGO, TEAL, AMBER])
    _die_chip(art, 930, 170, 108, 9, [0, 0, 0, 0, 0], [AMBER, VIOLET, TEAL, CORAL, INDIGO])
    _die_chip(art, 1040, 288, 82, -14, [0, 0], [TEAL, AMBER])

    # small "tokens" bottom-left
    for i, (col, cx0) in enumerate([(INDIGO, 213), (TEAL, 253), (AMBER, 293)]):
        art.gshape(lambda p, c=cx0: p.disc(c, 694, 23, fill=255),
                   art.grad([(0, lighten(col, 0.45)), (1, col)], angle=120, span=(cx0 - 23, 671, cx0 + 23, 717)),
                   shadow=(0, 8, 10, (40, 32, 100), 50))
        art.gshape(lambda p, c=cx0: p.disc(c - 7, 686, 6, fill=255), WHITE, 130)

    # sparkles & orbs
    sparkle(art, 830, 392, 16, AMBER_LIGHT, 245, glow=75, glow_color=AMBER)
    sparkle(art, 262, 598, 12, LAVENDER, 235, glow=60, glow_color=VIOLET)
    sparkle(art, 1084, 404, 10, TEAL_LIGHT, 235, glow=55, glow_color=TEAL)
    sparkle(art, 160, 388, 9, AMBER_LIGHT, 225, glow=45)
    sparkle(art, 718, 664, 10, VIOLET, 220, glow=45)
    soft_dots(art, [(332, 232, 8, AMBER, 150), (772, 240, 7, TEAL, 140), (120, 520, 6, VIOLET, 130),
                    (1120, 560, 7, AMBER, 140), (60, 700, 8, TEAL, 110)])
    return art


# ----------------------------------------------------------------------------
# triangle - right triangle with squares on its three sides
# ----------------------------------------------------------------------------
def triangle():
    art = Art(seed=102, grain=2.6)
    art.background("light", glows=[
        (110, 110, 430, (255, 204, 140), 58, 2.0),
        (1080, 160, 470, (126, 142, 250), 52, 2.2),
        (1030, 720, 460, (112, 228, 212), 44, 2.2),
        (90, 740, 380, (198, 180, 255), 40, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)

    # backdrop
    soft_disc(art, 603, 403, 300, WHITE, 85, blur=46)
    dashed(art, ellipse_pts(603, 403, 340, 340, n=150), LAVENDER, 3, 7, 11, 150)

    A, B, C = (522.0, 484.0), (752.0, 484.0), (522.0, 254.0)
    L = 230.0
    n = (L / math.sqrt(2), -L / math.sqrt(2))
    sq_bottom = [(522, 484), (752, 484), (752, 714), (522, 714)]
    sq_left = [(522, 484), (522, 254), (292, 254), (292, 484)]
    sq_hyp = [(752, 484), (522, 254), (C[0] + n[0], C[1] + n[1]), (B[0] + n[0], B[1] + n[1])]

    mb = art.mask(lambda p: p.poly(sq_bottom, fill=255))
    ml = art.mask(lambda p: p.poly(sq_left, fill=255))
    mh = art.mask(lambda p: p.poly(sq_hyp, fill=255))
    allsq = art.mask(lambda p: (p.poly(sq_bottom, fill=255), p.poly(sq_left, fill=255), p.poly(sq_hyp, fill=255)))
    art.shadow(allsq, 0, 22, 30, SHADOW, 52)

    art.fill(mb, art.grad([(0, (255, 226, 152)), (0.5, (247, 179, 64)), (1, (224, 138, 28))], angle=118,
                          span=(522, 484, 752, 714)))
    art.fill(ml, art.grad([(0, (134, 238, 224)), (0.5, (28, 190, 172)), (1, (10, 138, 130))], angle=110,
                          span=(292, 254, 522, 484)))
    art.fill(mh, art.grad([(0, (164, 154, 255)), (0.5, (112, 98, 238)), (1, (64, 70, 204))], angle=100,
                          span=(522, 91, 915, 484)))

    # patterns
    pat_b = art.mask(lambda p: [p.disc(x, y, 4.6, fill=255) for x in range(548, 735, 28) for y in range(510, 700, 28)])
    art.fill(clip_mask(pat_b, mb), CREAM, 105)
    pat_l = art.mask(lambda p: [p.line([(x0, 486), (x0 + 236, 250)], 255, 9) for x0 in range(266, 470, 34)])
    art.fill(clip_mask(pat_l, ml), CREAM, 66)
    # circle motif in the hypotenuse square
    gradient_ring(art, 719, 288, 56, 9, [(0, (255, 244, 214)), (1, (255, 214, 140))], angle=110, a=120)
    art.gshape(lambda p: p.disc(719, 288, 24, fill=255), (255, 246, 220), 105)
    sparkle(art, 719, 288, 17, (255, 252, 240), 235, glow=30, glow_color=AMBER)

    # triangle face
    tri = [A, B, C]
    mt = art.mask(lambda p: p.poly(tri, fill=255))
    art.shadow(mt, 0, 16, 18, (40, 32, 96), 60)
    art.fill(mt, art.grad([(0, (255, 253, 248)), (1, (255, 243, 226))], angle=110, span=(522, 254, 752, 484)))
    mto = art.mask(lambda p: (p.poly(tri, fill=255), p.poly([(522 + 5, 484 - 9), (752 - 10, 484 - 9), (522 + 6, 254 + 12)], fill=0)))
    art.fill(mto, (54, 47, 108), 240)
    # right-angle marker
    line_path(art, [(551, 477), (551, 455), (522, 455)], color=AMBER_DEEP, width=5.5, a=240)
    # small vertices
    for (vx, vy), col in [(B, INDIGO), (C, INDIGO)]:
        art.gshape(lambda p, x=vx, y=vy: p.disc(x, y, 9, fill=255), (255, 250, 240), shadow=(0, 5, 8, (40, 30, 90), 60))
        art.gshape(lambda p, x=vx, y=vy: p.ring(x, y, 9, 4.2, fill=255), col, 235)

    # floating accents
    art.gshape(lambda p: p.rr(982, 575, 1046, 639, r=18, fill=255),
               art.grad([(0, (120, 234, 220)), (1, (16, 168, 154))], angle=120, span=(982, 575, 1046, 639)),
               shadow=(0, 14, 16, (40, 32, 100), 55))
    art.gshape(lambda p: p.disc(1014, 607, 10, fill=255), CREAM, 235)
    art.gshape(lambda p: p.disc(172, 156, 26, fill=255),
               art.grad([(0, (255, 226, 150)), (1, (243, 160, 36))], angle=120, span=(146, 130, 198, 182)),
               shadow=(0, 12, 14, (60, 40, 20), 50))
    art.gshape(lambda p: p.disc(165, 148, 7, fill=255), WHITE, 150)

    sparkle(art, 976, 186, 17, AMBER_LIGHT, 245, glow=75, glow_color=AMBER)
    sparkle(art, 186, 610, 13, TEAL_LIGHT, 235, glow=60, glow_color=TEAL)
    sparkle(art, 946, 668, 11, LAVENDER, 230, glow=55, glow_color=VIOLET)
    sparkle(art, 1090, 380, 9, AMBER_LIGHT, 220, glow=40)
    sparkle(art, 108, 420, 9, VIOLET, 220, glow=40)
    soft_dots(art, [(884, 120, 7, AMBER, 160), (1062, 720, 7, TEAL, 140), (70, 300, 6, VIOLET, 130),
                    (760, 738, 6, AMBER, 150), (330, 150, 7, TEAL, 140)])
    return art


# ----------------------------------------------------------------------------
# growth - exponential curve with rising coin stacks
# ----------------------------------------------------------------------------
def growth():
    art = Art(seed=103, grain=2.6)
    art.background("light", glows=[
        (140, 90, 430, (255, 212, 150), 60, 2.0),
        (1080, 150, 470, (140, 128, 245), 50, 2.2),
        (1040, 730, 480, (100, 228, 208), 48, 2.2),
        (90, 720, 380, (190, 176, 255), 38, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    rounded_card(art, 140, 96, 1060, 704, r=46, fill=(255, 255, 255, 226), shadow=(0, 22, 46, (44, 36, 104), 52),
                 outline=((196, 184, 255, 110), 2.2))
    dot_grid(art, 192, 152, 1008, 656, 46, 2.1, INK, 20)

    # axes
    line_path(art, [(252, 615), (1000, 615)], color=INK, a=62, width=4)
    line_path(art, [(252, 615), (252, 188)], color=INK, a=62, width=4)
    line_path(art, [(252, 188), (252, 176)], color=INK, a=62, width=4)
    for x in (252, 438, 624, 810, 996):
        line_path(art, [(x, 615), (x, 626)], color=INK, a=50, width=4)
    for y in (615, 518, 421, 324, 227):
        line_path(art, [(240, y), (252, y)], color=INK, a=50, width=4)

    def f(t):
        x = 300.0 + 650.0 * t
        y = 600.0 - 360.0 * (exp(3.1 * t) - 1.0) / (exp(3.1) - 1.0)
        return (x, y)

    curve = [f(i / 140.0) for i in range(141)]
    area = [(300, 600)] + curve + [(950.0, 608.0), (300.0, 608.0)]
    ma = art.mask(lambda p: p.poly(area, fill=255))
    art.fill(ma, art.grad([(0, (28, 186, 168, 118)), (0.55, (40, 170, 220, 46)), (1, (80, 120, 240, 0))], angle=90,
                          span=(0, 235, 0, 610)))

    arrow(art, curve, grad=art.grad([(0, VIOLET), (0.45, INDIGO), (1.0, TEAL)], angle=0, span=(300, 0, 950, 0)),
          width=14, head=48, glow=75, glow_color=TEAL, shadow=(0, 8, 12, (30, 30, 90), 50))
    art.gshape(lambda p: p.disc(300, 600, 10, fill=255), VIOLET, shadow=(0, 6, 8, (40, 30, 100), 50))
    art.gshape(lambda p: p.disc(300, 600, 4.5, fill=255), CREAM, 235)

    for t, n in [(0.36, 2), (0.60, 4), (0.80, 6)]:
        x, y = f(t)
        coin_stack(art, x, y - 3, n, rx=34, ry=12.5, thick=15, shadow=True)

    floating_coin(art, 204, 210, r=38)
    floating_coin(art, 980, 570, r=27)

    sparkle(art, 978, 198, 20, AMBER_LIGHT, 248, glow=90, glow_color=AMBER)
    sparkle(art, 760, 178, 12, LAVENDER, 235, glow=60, glow_color=VIOLET)
    sparkle(art, 916, 538, 11, TEAL_LIGHT, 235, glow=60, glow_color=TEAL)
    sparkle(art, 1064, 432, 10, AMBER_LIGHT, 230, glow=50)
    sparkle(art, 1108, 160, 12, AMBER_LIGHT, 235, glow=55)
    sparkle(art, 106, 660, 11, TEAL_LIGHT, 230, glow=55, glow_color=TEAL)
    sparkle(art, 92, 258, 10, LAVENDER, 230, glow=50, glow_color=VIOLET)
    soft_dots(art, [(228, 128, 8, AMBER, 160), (312, 670, 7, TEAL, 150), (1088, 566, 7, VIOLET, 140),
                    (78, 468, 6, AMBER, 140), (600, 84, 7, TEAL, 130)])
    return art


COMPOSITIONS = {
    "probability": probability,
    "triangle": triangle,
    "growth": growth,
}
