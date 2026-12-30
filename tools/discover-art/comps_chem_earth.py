"""Chemistry, astronomy and earth-science illustrations: atom, flask, periodic, moon, earth, water."""

from __future__ import annotations

import math

from artkit import *
from helpers import *


# ----------------------------------------------------------------------------
# atom - nucleus, three electron orbits, glowing electrons
# ----------------------------------------------------------------------------
def atom():
    art = Art(seed=401, grain=2.8)
    art.background("dark", glows=[
        (600, 390, 430, (108, 88, 244), 68, 2.2),
        (990, 610, 470, (18, 168, 168), 46, 2.2),
        (210, 560, 390, (255, 168, 78), 28, 2.2),
        (290, 160, 390, (128, 100, 240), 40, 2.2),
    ])
    starfield(art, 64, seed=13, colors=(WHITE, TEAL_LIGHT, LAVENDER, HONEY), rmin=1.0, rmax=2.6, amin=35, amax=150,
              avoid=[(600, 400, 300)])
    ring(art, 600, 400, 332, 2.5, LAVENDER, 34)
    dashed(art, ellipse_pts(600, 400, 368, 368, n=160), LAVENDER, 2.5, 6, 12, 62)
    art.glow(600, 400, 290, (120, 92, 244), 52, power=2.0)

    # electron cloud specks
    import random as _r
    rng = _r.Random(5)
    specks = []
    for _ in range(34):
        a = rng.uniform(0, 2 * math.pi)
        rr = rng.uniform(120, 250)
        specks.append((600 + rr * math.cos(a), 400 + rr * math.sin(a) * 0.82, rng.uniform(1.4, 2.8),
                       rng.choice([LAVENDER, TEAL_LIGHT, AMBER_LIGHT]), rng.randint(40, 95)))
    soft_dots(art, specks)

    orbits = [
        (-28, [(0, (196, 182, 255)), (0.5, (150, 136, 250)), (1, (96, 84, 230))]),
        (32, [(0, (168, 248, 234)), (0.5, (64, 214, 196)), (1, (14, 154, 148))]),
        (92, [(0, (255, 232, 166)), (0.5, (255, 190, 84)), (1, (232, 146, 28))]),
    ]
    rx, ry = 314, 112
    for rot, stops in orbits:
        pts = ellipse_pts(600, 400, rx, ry, rot=rot, n=200)
        m = art.mask(lambda p, pp=pts: p.line(pp + [pp[0]], 255, 9.5, cap="none"))
        art.glow_mask(m, stops[0][1], 55, blur=16)
        art.fill(m, art.grad(stops, angle=rot, span=(600 - rx, 400 - rx, 600 + rx, 400 + rx)))

    # nucleus
    art.glow(600, 400, 172, (255, 194, 96), 95, power=2.2)
    cluster = [
        (-42, -12, 19, AMBER_LIGHT), (-30, 18, 21, TEAL), (34, -24, 22, AMBER),
        (34, 22, 22, VIOLET), (-8, -36, 23, AMBER_LIGHT), (-10, 36, 22, CORAL),
        (-24, -18, 24, VIOLET), (22, -14, 26, AMBER), (6, -8, 28, (255, 180, 70)),
        (4, 26, 24, PURPLE), (-20, 8, 25, (255, 150, 104)), (22, 16, 24, INDIGO),
    ]
    SC = 1.12
    for ox, oy, rr, col in cluster:
        cx0, cy0, rr = 600 + ox * SC, 400 + oy * SC, rr * SC
        art.shadow(art.mask(lambda p, a=(cx0, cy0, rr): p.disc(a[0], a[1], a[2], fill=255)), 0, 5, 7, (0, 0, 0), 110)
        art.gshape(lambda p, a=(cx0, cy0, rr): p.disc(a[0], a[1], a[2], fill=255),
                   art.grad([(0, lighten(col, 0.55)), (0.55, col), (1, darken(col, 0.22))], angle=125,
                            span=(cx0 - rr, cy0 - rr, cx0 + rr, cy0 + rr)))
        art.gshape(lambda p, a=(cx0, cy0, rr): p.disc(a[0] - rr * 0.32, a[1] - rr * 0.36, rr * 0.22, fill=255), WHITE, 140)

    # electrons
    electrons = [
        (-28, 26, 16, AMBER_LIGHT), (-28, 204, 14, TEAL_LIGHT),
        (32, 146, 15, LAVENDER), (32, 330, 14, HONEY),
        (92, -58, 14, CORAL), (92, 122, 13, TEAL_LIGHT),
    ]
    for rot, ang, rr, col in electrons:
        ex, ey = ellipse_pts(600, 400, rx, ry, rot=rot, a0=ang, a1=ang, n=1)[0]
        art.glow(ex, ey, 58, col, 150, power=2.2)
        art.gshape(lambda p, a=(ex, ey, rr): p.disc(a[0], a[1], a[2], fill=255),
                   art.grad([(0, lighten(col, 0.70)), (0.55, col), (1, darken(col, 0.20))], angle=125,
                            span=(ex - rr, ey - rr, ex + rr, ey + rr)),
                   shadow=(0, 4, 8, (0, 0, 0), 100))
        art.gshape(lambda p, a=(ex, ey, rr): p.disc(a[0] - rr * 0.30, a[1] - rr * 0.32, rr * 0.28, fill=255), WHITE, 200)
        ring(art, ex, ey, rr + 9, 2.2, col, 100)

    sparkle(art, 248, 190, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 964, 246, 13, TEAL_LIGHT, 235, glow=65, glow_color=TEAL)
    sparkle(art, 906, 646, 11, LAVENDER, 230, glow=55, glow_color=VIOLET)
    sparkle(art, 300, 652, 10, AMBER_LIGHT, 225, glow=50)
    sparkle(art, 764, 118, 10, LAVENDER, 225, glow=50, glow_color=VIOLET)
    sparkle(art, 150, 478, 9, TEAL_LIGHT, 220, glow=45)
    soft_dots(art, [(112, 286, 8, AMBER, 155), (1090, 420, 7, TEAL, 150), (1080, 660, 7, LAVENDER, 140),
                    (400, 730, 6, TEAL, 140), (90, 660, 7, VIOLET, 130), (944, 100, 6, HONEY, 140),
                    (500, 96, 6, LAVENDER, 130)])
    return art


# ----------------------------------------------------------------------------
# flask - Erlenmeyer flask with warm liquid, bubbles and a pH colour scale
# ----------------------------------------------------------------------------
def flask():
    art = Art(seed=402, grain=2.6)
    art.background("light", glows=[
        (130, 240, 440, (190, 172, 255), 60, 2.0),
        (1050, 130, 460, (255, 212, 150), 56, 2.2),
        (1040, 720, 470, (108, 228, 214), 46, 2.2),
        (100, 740, 390, (168, 240, 220), 36, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    soft_disc(art, 500, 420, 295, WHITE, 150, blur=34, shadow=(0, 20, 40, (48, 40, 112), 36))
    dashed(art, ellipse_pts(500, 420, 340, 340, n=160), LAVENDER, 3, 7, 11, 150)

    # --- small test tube (left) ---
    tube = lambda p: p.rr(150, 468, 222, 648, r=36, fill=255)
    mt = art.mask(tube)
    art.shadow(mt, 0, 14, 18, (44, 36, 110), 52)
    art.fill(mt, art.grad([(0, (255, 255, 255, 232)), (1, (236, 240, 255, 175))], angle=110, span=(150, 468, 222, 648)))
    liq = clip_mask(mt, art.mask(lambda p: p.rr(150, 538, 222, 650, r=36, fill=255)))
    art.fill(liq, art.grad([(0, (150, 244, 226)), (0.5, (34, 196, 178)), (1, (10, 142, 142))], angle=90, span=(0, 538, 0, 650)))
    art.gshape(lambda p: p.ell(186, 538, 36, 9, fill=255),
               art.grad([(0, (196, 250, 240)), (1, (120, 230, 214))], angle=90, span=(150, 529, 222, 547)))
    tube_path = [(150 + 36 * math.cos(math.radians(a)), 468 + 36 + 36 * math.sin(math.radians(a))) for a in range(180, 181)]
    # glass outline
    mo = art.mask(lambda p: (p.rr(150, 468, 222, 648, r=36, fill=255), p.rr(158, 476, 214, 640, r=29, fill=0)))
    art.fill(mo, art.grad([(0, INDIGO_DEEP), (0.6, INDIGO), (1, TEAL_DEEP)], angle=110, span=(150, 468, 222, 648)))
    art.draw(lambda p: p.rr(158, 490, 166, 598, r=4, fill=(255, 255, 255, 150)))
    # bubbles in test tube
    for bx, by, br in [(172, 600, 6), (200, 576, 8), (188, 622, 4)]:
        art.gshape(lambda p, a=(bx, by, br): p.ring(a[0], a[1], a[2], 2.2, fill=255), WHITE, 180)
        art.gshape(lambda p, a=(bx, by, br): p.disc(a[0], a[1], a[2] * 0.55, fill=255), WHITE, 70)
    # rim
    art.gshape(lambda p: p.rr(137, 454, 235, 478, r=12, fill=255),
               art.grad([(0, (255, 255, 255)), (1, (226, 232, 255))], angle=90, span=(137, 454, 235, 478)),
               shadow=(0, 6, 9, (40, 32, 100), 55))
    art.gshape(lambda p: p.rr(144, 459, 228, 473, r=7, fill=255), art.grad([(0, WHITE), (1, (210, 222, 255))], angle=90,
                                                                          span=(144, 459, 228, 473)))
    art.draw(lambda p: (p.rr(137, 454, 235, 478, r=12, outline=(INDIGO_DEEP[0], INDIGO_DEEP[1], INDIGO_DEEP[2], 235), width=5),
                        p.rr(150, 468, 222, 648, r=36, outline=(INDIGO_DEEP[0], INDIGO_DEEP[1], INDIGO_DEEP[2], 0), width=0)))

    # --- main flask ---
    cx = 540
    left_inner = bez2((498, 300), (482, 430), (380, 600), n=40)
    corner_l = bez2((380, 600), (380, 642), (422, 642), n=18)
    base = [(422, 642), (658, 642)]
    corner_r = bez2((658, 642), (700, 642), (700, 600), n=18)
    right_side = list(reversed(bez2((700, 600), (618, 430), (582, 300), n=40)))
    path = [(498, 140), (498, 300)] + left_inner + corner_l + base + corner_r + right_side + [(582, 300), (582, 140)]

    mg = art.mask(lambda p: p.poly(path, fill=255))
    art.shadow(mg, 0, 24, 42, (46, 36, 110), 62)
    art.fill(mg, art.grad([(0, (255, 255, 255, 240)), (0.5, (255, 252, 246, 205)), (1, (238, 236, 255, 185))],
                          angle=112, span=(360, 130, 730, 650)))
    # liquid
    ml = clip_mask(mg, art.mask(lambda p: (p.rr(340, 480, 750, 660, r=0, fill=255), p.ell(cx, 480, 96, 15, fill=255))))
    art.fill(ml, art.grad([(0, (255, 214, 132)), (0.45, (252, 174, 76)), (1, (236, 110, 98))], angle=90, span=(0, 480, 0, 650)))
    art.gshape(lambda p: p.ell(cx, 480, 96, 15, fill=255),
               art.grad([(0, (255, 236, 180)), (1, (255, 198, 104))], angle=90, span=(444, 465, 636, 495)))
    # liquid inner shadow near walls
    art.fill(clip_mask(mg, art.mask(lambda p: (p.rr(340, 480, 750, 660, fill=255), p.rr(356, 496, 740, 660, r=40, fill=0)))),
             (214, 94, 70), 28)
    # gloss
    line_path(art, [(512, 318), (505, 378), (480, 448), (446, 520), (412, 588)], color=WHITE, width=11, a=155, blur=1.5)
    art.draw(lambda p: p.rr(507, 162, 517, 262, r=5, fill=(255, 255, 255, 130)))
    line_path(art, [(668, 470), (690, 530), (684, 590)], color=WHITE, width=7, a=95, blur=1.2)
    # bubbles
    for bx, by, br in [(505, 592, 13), (572, 552, 17), (532, 614, 9), (612, 506, 10), (466, 522, 8), (588, 602, 7),
                       (552, 422, 11), (520, 352, 7), (545, 292, 5)]:
        art.gshape(lambda p, a=(bx, by, br): p.ring(a[0], a[1], a[2], max(2.4, br * 0.22), fill=255), WHITE, 185)
        art.gshape(lambda p, a=(bx, by, br): p.disc(a[0], a[1], a[2] * 0.62, fill=255), WHITE, 70)
        art.gshape(lambda p, a=(bx, by, br): p.disc(a[0] - a[2] * 0.32, a[1] - a[2] * 0.36, a[2] * 0.20, fill=255), WHITE, 210)
    # glass outline
    line_path(art, path + [(498, 140)], grad=art.grad([(0, (50, 54, 166)), (0.55, (76, 84, 214)), (1, (10, 142, 142))],
                                                     angle=108, span=(360, 130, 730, 650)), width=9.5)
    # rim
    art.gshape(lambda p: p.rr(480, 122, 600, 156, r=17, fill=255),
               art.grad([(0, (255, 255, 255)), (0.6, (246, 248, 255)), (1, (220, 228, 255))], angle=100, span=(480, 122, 600, 156)),
               shadow=(0, 8, 12, (40, 32, 100), 60))
    art.gshape(lambda p: p.rr(489, 128, 591, 141, r=6, fill=255), WHITE, 200)
    mo2 = art.mask(lambda p: (p.rr(480, 122, 600, 156, r=17, fill=255), p.rr(489, 131, 591, 147, r=10, fill=0)))
    art.fill(mo2, INDIGO_DEEP, 235)

    # --- pH scale pill ---
    rounded_card(art, 884, 190, 1002, 656, r=59, fill=(255, 255, 255, 208), shadow=(0, 18, 34, (48, 40, 112), 44),
                 outline=((255, 255, 255, 255), 0))
    ph_cols = [(242, 109, 109), (247, 146, 78), (250, 196, 66), (82, 196, 120), (20, 184, 166), (76, 84, 214), (124, 102, 240)]
    ph_r = [26, 27, 29, 33, 29, 27, 26]
    for i, (col, rr0) in enumerate(zip(ph_cols, ph_r)):
        px, py = 943, 238 + i * 60
        art.glow(px, py, rr0 * 2.4, col, 45)
        art.gshape(lambda p, a=(px, py, rr0): p.disc(a[0], a[1], a[2], fill=255),
                   art.grad([(0, lighten(col, 0.55)), (0.5, col), (1, darken(col, 0.16))], angle=125,
                            span=(px - rr0, py - rr0, px + rr0, py + rr0)),
                   shadow=(0, 7, 10, (40, 30, 90), 55))
        art.gshape(lambda p, a=(px, py, rr0): p.disc(a[0] - a[2] * 0.32, a[1] - a[2] * 0.34, a[2] * 0.25, fill=255), WHITE, 170)
        if i == 3:
            ring(art, px, py, rr0 + 9, 3, (62, 180, 110), 100)
    # little drop above the scale
    teardrop(art, 943, 148, 13, fill=(255, 190, 90), a=255, glow=50)
    art.gshape(lambda p: p.disc(939, 152, 3.5, fill=255), WHITE, 190)

    # floating bubbles outside
    for bx, by, br, al in [(332, 420, 11, 170), (786, 566, 8, 160), (304, 572, 6, 150), (838, 306, 7, 150), (356, 214, 8, 160)]:
        art.gshape(lambda p, a=(bx, by, br): p.ring(a[0], a[1], a[2], 2.6, fill=255), TEAL_DEEP if br > 8 else AMBER, al)
        art.gshape(lambda p, a=(bx, by, br): p.disc(a[0] - a[2] * 0.3, a[1] - a[2] * 0.3, a[2] * 0.28, fill=255), WHITE, 160)

    sparkle(art, 706, 182, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 824, 352, 12, TEAL_LIGHT, 235, glow=60, glow_color=TEAL)
    sparkle(art, 330, 300, 12, LAVENDER, 230, glow=55, glow_color=VIOLET)
    sparkle(art, 902, 696, 10, AMBER_LIGHT, 225, glow=50)
    sparkle(art, 290, 704, 10, TEAL_LIGHT, 225, glow=50, glow_color=TEAL)
    sparkle(art, 108, 350, 10, AMBER_LIGHT, 225, glow=50)
    sparkle(art, 1086, 430, 10, VIOLET, 225, glow=45)
    soft_dots(art, [(600, 88, 8, AMBER, 155), (820, 108, 7, TEAL, 140), (1106, 250, 7, LAVENDER, 140),
                    (640, 710, 7, TEAL, 140), (92, 600, 6, AMBER, 140), (390, 720, 7, VIOLET, 140)])
    return art


# ----------------------------------------------------------------------------
# periodic - miniature periodic table of colour blocks + one featured tile
# ----------------------------------------------------------------------------
def periodic():
    art = Art(seed=403, grain=2.6)
    art.background("light", glows=[
        (130, 110, 440, (188, 172, 255), 62, 2.0),
        (1070, 150, 470, (255, 210, 146), 54, 2.2),
        (1040, 720, 470, (108, 228, 214), 46, 2.2),
        (100, 740, 390, (176, 200, 255), 38, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    rounded_card(art, 150, 140, 1050, 680, r=44, fill=(255, 255, 255, 238), shadow=(0, 22, 44, (44, 36, 104), 52),
                 outline=((196, 184, 255, 110), 2.2))
    art.glow(600, 400, 390, (160, 148, 255), 32, power=2.0)

    cs, gp = 36, 6
    x0, y0 = 225, 218
    f_y0 = y0 + 7 * (cs + gp) + 18

    def box(r, c, ybase=y0):
        x = x0 + c * (cs + gp)
        y = ybase + r * (cs + gp)
        return (x, y, x + cs, y + cs)

    s_cells, d_cells, p_cells, f_cells = [], [], [], []
    for r in range(7):
        for c in range(18):
            if r == 0 and c not in (0, 17):
                continue
            if r in (1, 2, 6) and not (c in (0, 1) or 12 <= c <= 17):
                continue
            if c <= 1:
                s_cells.append(box(r, c))
            elif c <= 11:
                d_cells.append(box(r, c))
            else:
                p_cells.append(box(r, c))
    for fr in range(2):
        for c in range(2, 16):
            f_cells.append(box(fr, c, ybase=f_y0))

    def cells_mask(cells):
        return art.mask(lambda p: [p.rr(x0_, y0_, x1_, y1_, r=9, fill=255) for x0_, y0_, x1_, y1_ in cells])

    allm = cells_mask(s_cells + d_cells + p_cells + f_cells)
    art.shadow(allm, 0, 15, 20, (40, 32, 100), 52)

    def fill_cells(cells, stops):
        m = cells_mask(cells)
        art.fill(m, art.grad(stops, angle=112, span=(x0, y0, x0 + 18 * (cs + gp), f_y0 + 2 * (cs + gp) + cs)))

    fill_cells(s_cells, [(0, (255, 228, 156)), (0.5, (247, 178, 64)), (1, (226, 140, 30))])
    fill_cells(d_cells, [(0, (160, 150, 255)), (0.5, (104, 98, 238)), (1, (62, 64, 198))])
    fill_cells(p_cells, [(0, (128, 240, 224)), (0.5, (26, 188, 170)), (1, (10, 140, 130))])
    fill_cells(f_cells, [(0, (255, 186, 206)), (0.5, (240, 130, 180)), (1, (192, 120, 232))])

    all_cells = s_cells + d_cells + p_cells + f_cells
    art.draw(lambda p: [p.rr(x0_ + 5, y0_ + 4, x1_ - 5, y0_ + 10, r=3, fill=(255, 255, 255, 58)) for x0_, y0_, x1_, y1_ in all_cells])
    art.draw(lambda p: [p.rr(x0_ + 5, y1_ - 9, x1_ - 5, y1_ - 4, r=2.5, fill=(20, 15, 60, 26)) for x0_, y0_, x1_, y1_ in all_cells])

    # featured element tile (no text, atom glyph)
    hx, hy, hs = 924, 560, 152
    art.glow(hx, hy, 150, (128, 110, 250), 80, power=2.2)
    art.gshape(lambda p: p.rr(hx - hs / 2, hy - hs / 2, hx + hs / 2, hy + hs / 2, r=38, fill=255),
               art.grad([(0, (170, 160, 255)), (0.45, (108, 100, 240)), (1, (58, 56, 190))], angle=120,
                        span=(hx - hs / 2, hy - hs / 2, hx + hs / 2, hy + hs / 2)),
               shadow=(0, 20, 28, (30, 24, 90), 82))
    art.gshape(lambda p: p.rr(hx - hs / 2 + 10, hy - hs / 2 + 10, hx + hs / 2 - 10, hy + hs / 2 - 10, r=30, fill=255),
               (255, 255, 255), 0)
    for inset, wd, al in [(11, 3, 115), (18, 1.6, 55)]:
        mo = art.mask(lambda p, ins=inset: (p.rr(hx - hs / 2 + ins, hy - hs / 2 + ins, hx + hs / 2 - ins, hy + hs / 2 - ins, r=32, fill=255),
                                             p.rr(hx - hs / 2 + ins + wd, hy - hs / 2 + ins + wd, hx + hs / 2 - ins - wd, hy + hs / 2 - ins - wd, r=30, fill=0)))
        art.fill(mo, CREAM, al)
    icx, icy = hx, hy + 2
    for rot in (-30, 30, 90):
        pts = ellipse_pts(icx, icy, 46, 17, rot=rot, n=90)
        line_path(art, pts + [pts[0]], color=(255, 250, 236), width=5.2, a=235)
    art.glow(icx, icy, 34, AMBER_LIGHT, 170)
    art.gshape(lambda p: p.disc(icx, icy, 11, fill=255),
               art.grad([(0, (255, 246, 208)), (1, (245, 168, 40))], angle=120, span=(icx - 11, icy - 11, icx + 11, icy + 11)))
    for rot, ang in [(-30, 28), (30, 150), (90, -62)]:
        ex, ey = ellipse_pts(icx, icy, 46, 17, rot=rot, a0=ang, a1=ang, n=1)[0]
        art.gshape(lambda p, a=(ex, ey): p.disc(a[0], a[1], 5.2, fill=255), (255, 232, 160))
    art.draw(lambda p: p.rr(hx - hs / 2 + 26, hy - hs / 2 + 22, hx - hs / 2 + 72, hy - hs / 2 + 31, r=5, fill=(255, 255, 255, 75)))

    # floating little tiles
    art.gshape(lambda p: p.rr(76, 78, 132, 134, r=16, fill=255),
               art.grad([(0, (140, 240, 226)), (1, (16, 168, 154))], angle=120, span=(76, 78, 132, 134)),
               shadow=(0, 14, 16, (40, 32, 100), 55))
    art.gshape(lambda p: p.disc(104, 106, 9, fill=255), CREAM, 235)
    art.gshape(lambda p: p.rr(58, 632, 112, 686, r=16, fill=255),
               art.grad([(0, (255, 228, 156)), (1, (243, 162, 36))], angle=120, span=(58, 632, 112, 686)),
               shadow=(0, 14, 16, (70, 45, 16), 50))
    art.gshape(lambda p: p.rr(72, 646, 98, 672, r=7, fill=255), (255, 255, 255), 150)
    art.gshape(lambda p: p.rr(1080, 600, 1132, 652, r=15, fill=255),
               art.grad([(0, (186, 174, 255)), (1, (112, 98, 238))], angle=120, span=(1080, 600, 1132, 652)),
               shadow=(0, 14, 16, (40, 32, 100), 55))
    art.gshape(lambda p: p.disc(1106, 626, 9, fill=255), CREAM, 230)

    sparkle(art, 996, 478, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 172, 112, 13, LAVENDER, 235, glow=60, glow_color=VIOLET)
    sparkle(art, 1082, 108, 13, AMBER_LIGHT, 235, glow=60)
    sparkle(art, 86, 410, 11, TEAL_LIGHT, 230, glow=50, glow_color=TEAL)
    sparkle(art, 1110, 470, 10, LAVENDER, 225, glow=45)
    sparkle(art, 146, 724, 10, AMBER_LIGHT, 225, glow=45)
    soft_dots(art, [(640, 100, 8, AMBER, 155), (860, 110, 7, TEAL, 140), (330, 112, 6, VIOLET, 140),
                    (1000, 722, 7, TEAL, 140), (300, 724, 7, AMBER, 140), (1130, 330, 7, LAVENDER, 140)])
    return art


# ----------------------------------------------------------------------------
# moon - big full moon, crescent, phase sequence and orbit
# ----------------------------------------------------------------------------
def moon():
    art = Art(seed=404, grain=2.8)
    art.background("dark", glows=[
        (855, 270, 480, (255, 214, 150), 58, 2.2),
        (230, 280, 450, (108, 88, 240), 58, 2.2),
        (760, 700, 470, (18, 168, 168), 36, 2.2),
        (300, 720, 430, (138, 108, 250), 36, 2.2),
    ])
    starfield(art, 90, seed=21, colors=(WHITE, HONEY, TEAL_LIGHT, LAVENDER), rmin=1.0, rmax=2.8, amin=35, amax=160,
              avoid=[(795, 295, 260), (215, 185, 120), (600, 660, 380)])
    ring(art, 795, 295, 248, 2.5, LAVENDER, 42)
    dashed(art, ellipse_pts(795, 295, 280, 280, n=160), LAVENDER, 2.5, 6, 12, 72)

    # big full moon
    MX, MY, MR = 795, 295, 150
    art.glow(MX, MY, 360, (255, 212, 146), 80, power=2.2)
    art.glow(MX, MY, 225, (255, 230, 176), 68, power=2.0)
    mm = art.mask(lambda p: p.disc(MX, MY, MR, fill=255))
    art.fill(mm, art.grad([(0, (255, 252, 238)), (0.5, (255, 240, 204)), (1, (246, 206, 148))], angle=125,
                          span=(MX - MR, MY - MR, MX + MR, MY + MR)))
    # craters
    for cx0, cy0, rx0, ry0, rot0 in [(742, 256, 36, 30, -20), (838, 238, 23, 20, 15), (860, 332, 44, 37, -10),
                                     (774, 366, 28, 23, 20), (690, 322, 18, 16, 0), (806, 300, 14, 12, 10),
                                     (862, 268, 12, 10, 0)]:
        art.fill(art.mask(lambda p, a=(cx0, cy0, rx0, ry0, rot0): p.ell(a[0], a[1], a[2], a[3], fill=255, rot=a[4])),
                 (196, 138, 66), 58)
        art.fill(art.mask(lambda p, a=(cx0, cy0, rx0, ry0, rot0): p.ell(a[0] - a[2] * 0.22, a[1] - a[3] * 0.24,
                                                                           a[2] * 0.72, a[3] * 0.70, fill=255, rot=a[4])),
                 (255, 248, 226), 52)
    # spherical shade + rim light
    art.fill(mm, art.grad([(0, (126, 82, 24, 0)), (0.55, (126, 82, 24, 0)), (1, (120, 74, 18, 82))], angle=128,
                          span=(MX - MR, MY - MR, MX + MR, MY + MR)))
    art.glow_mask(clip_mask(mm, art.mask(lambda p: p.disc(MX - 62, MY - 70, 70, fill=255))), (255, 250, 232), 85, blur=26)
    art.gshape(lambda p: p.arc(MX, MY, MR - 8, 192, 262, fill=255, width=5), WHITE, 95)

    # big crescent top-left
    cm = crescent_mask(art, 215, 185, 62, dx=0.42, dy=-0.20, r2=0.86)
    art.glow(215, 190, 140, (255, 222, 164), 78, power=2.2)
    art.fill(cm, art.grad([(0, (255, 252, 238)), (0.55, (255, 232, 180)), (1, (246, 190, 112))], angle=110,
                          span=(153, 123, 277, 247)))
    sparkle(art, 322, 132, 13, AMBER_LIGHT, 238, glow=65, glow_color=AMBER)
    sparkle(art, 140, 260, 9, LAVENDER, 220, glow=45, glow_color=VIOLET)

    # phase sequence on a dashed arc
    def y_arc(x):
        return 675 - 55 * ((x - 600) / 330) ** 2

    arc_pts = [(200 + i * 10, y_arc(200 + i * 10)) for i in range(81)]
    dashed(art, arc_pts, LAVENDER, 3, 7, 9, 105)
    phases = [(300, 0.12), (450, 0.25), (600, 0.40), (750, 0.50), (900, 0.72)]
    for px, p in phases:
        py = y_arc(px)
        pr = 40
        art.glow(px, py, pr * 2.9, (255, 224, 164), 44, power=2.2)
        art.fill(art.mask(lambda q, a=(px, py, pr): q.disc(a[0], a[1], a[2], fill=255)), (40, 33, 86), 238)
        lit = moon_phase_mask(art, px, py, pr, p)
        art.fill(lit, art.grad([(0, (255, 252, 238)), (0.55, (255, 234, 188)), (1, (250, 204, 134))], angle=90,
                               span=(px - pr, py - pr, px + pr, py + pr)))
        ring(art, px, py, pr + 1, 3.2, LAVENDER, 105)
        if p < 0.5:
            art.glow(px + pr * 0.35, py, pr * 1.6, (255, 226, 170), 34, power=2.0)

    # shooting star
    line_path(art, [(352, 96), (430, 66)], grad=art.grad([(0, (255, 240, 200, 0)), (1, (255, 240, 200, 230))], angle=0,
                                                         span=(352, 66, 430, 96)), width=5)
    sparkle(art, 440, 62, 10, (255, 248, 224), 240, glow=60, glow_color=HONEY)

    sparkle(art, 936, 136, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 632, 170, 11, TEAL_LIGHT, 230, glow=55, glow_color=TEAL)
    sparkle(art, 1050, 350, 10, LAVENDER, 225, glow=45, glow_color=VIOLET)
    sparkle(art, 148, 380, 10, AMBER_LIGHT, 225, glow=45)
    sparkle(art, 968, 622, 10, HONEY, 225, glow=45)
    sparkle(art, 372, 726, 9, TEAL_LIGHT, 220, glow=45, glow_color=TEAL)
    soft_dots(art, [(110, 120, 8, AMBER, 150), (1080, 220, 7, TEAL, 150), (480, 220, 6, LAVENDER, 140),
                    (1080, 504, 7, HONEY, 150), (250, 520, 6, TEAL, 130), (500, 744, 6, LAVENDER, 140),
                    (690, 84, 6, HONEY, 140)])
    return art


# ----------------------------------------------------------------------------
# earth - sun, tilted earth, orbit, moon and four season markers
# ----------------------------------------------------------------------------
def earth():
    art = Art(seed=405, grain=2.8)
    art.background("dark", glows=[
        (390, 412, 400, (255, 178, 78), 66, 2.2),
        (940, 250, 500, (110, 90, 240), 58, 2.2),
        (1000, 700, 460, (18, 168, 180), 40, 2.2),
        (600, 600, 400, (84, 70, 220), 32, 2.2),
    ])
    starfield(art, 76, seed=27, colors=(WHITE, TEAL_LIGHT, LAVENDER, HONEY), rmin=1.0, rmax=2.7, amin=35, amax=155,
              avoid=[(390, 412, 250), (709, 336, 230), (853, 227, 60)])
    ring(art, 709, 336, 300, 2.2, LAVENDER, 26)

    SX, SY, SR = 390, 412, 90
    EX, EY, ER = 709, 336, 148

    def orbit_pt(a_deg, rx=330, ry=185, rot=-9, cx=SX, cy=SY):
        a = math.radians(a_deg)
        return rot_pt(cx + rx * math.cos(a), cy + ry * math.sin(a), cx, cy, rot)

    # orbit (dashed) + season markers
    orbit = ellipse_pts(SX, SY, 330, 185, rot=-9, n=200)
    dashed(art, orbit + [orbit[0]], LAVENDER, 3.4, 11, 10, 92)
    season_cols = [AMBER_LIGHT, TEAL_LIGHT, LAVENDER, ROSE]
    for a, col in zip([60, 160, 250, 300], season_cols):
        px, py = orbit_pt(a)
        art.glow(px, py, 42, col, 110)
        art.gshape(lambda q, a_=(px, py): q.disc(a_[0], a_[1], 9, fill=255), col, 245)
        ring(art, px, py, 17, 2.6, col, 130)

    # sun
    art.glow(SX, SY, 340, (255, 190, 88), 88, power=2.2)
    art.glow(SX, SY, 190, (255, 224, 144), 82, power=2.0)
    art.gshape(lambda p: p.ring(SX, SY, 120, 4, fill=255), AMBER_LIGHT, 80)
    art.gshape(lambda p: p.ring(SX, SY, 148, 3, fill=255), AMBER, 55)
    art.gshape(lambda p: p.disc(SX, SY, SR, fill=255),
               art.grad([(0, (255, 252, 220)), (0.45, (255, 216, 122)), (1, (242, 154, 36))], angle=122,
                        span=(SX - SR, SY - SR, SX + SR, SY + SR)),
               shadow=(0, 10, 20, (120, 60, 0), 70))
    art.gshape(lambda p: p.arc(SX, SY, SR * 0.66, 198, 262, fill=255, width=10), WHITE, 105)
    art.gshape(lambda p: p.disc(SX - 28, SY - 34, 12, fill=255), WHITE, 60)

    # earth's axis (tilted) behind the globe
    ax_u = (math.sin(math.radians(23.5)), -math.cos(math.radians(23.5)))
    a_top = (EX + ax_u[0] * 208, EY + ax_u[1] * 208)
    a_bot = (EX - ax_u[0] * 208, EY - ax_u[1] * 208)
    dashed(art, [a_top, a_bot], (255, 238, 200), 4, 11, 8, 190)
    for ex_, ey_ in (a_top, a_bot):
        art.glow(ex_, ey_, 26, AMBER_LIGHT, 90)
        art.gshape(lambda q, a_=(ex_, ey_): q.disc(a_[0], a_[1], 7.5, fill=255), HONEY, 245)
    # tilt angle helper arc + vertical reference
    dashed(art, [(EX, 116), (EX, 158)], (255, 238, 200), 2.6, 7, 6, 110)
    arc = ellipse_pts(EX, EY, 206, 206, a0=-90, a1=-66.5, n=24)
    line_path(art, arc, color=AMBER_LIGHT, width=4.5, a=205)

    # earth's own moon orbit
    mo_pts = ellipse_pts(EX, EY, 215, 72, rot=-24, n=140)
    dashed(art, mo_pts + [mo_pts[0]], LAVENDER, 3, 9, 8, 82)
    mx, my = rot_pt(EX + 215 * math.cos(math.radians(-36)), EY + 72 * math.sin(math.radians(-36)), EX, EY, -24)
    art.glow(mx, my, 58, (255, 240, 212), 115)
    art.gshape(lambda p: p.disc(mx, my, 17, fill=255),
               art.grad([(0, (255, 252, 240)), (0.6, (246, 234, 210)), (1, (212, 194, 160))], angle=122,
                        span=(mx - 17, my - 17, mx + 17, my + 17)),
               shadow=(0, 5, 8, (0, 0, 0), 80))
    art.fill(art.mask(lambda p: p.ell(mx - 4, my - 3, 5, 4, fill=255, rot=-20)), (160, 136, 100), 110)
    art.fill(art.mask(lambda p: p.disc(mx - 6, my - 7, 3.5, fill=255)), WHITE, 170)

    # earth atmosphere + sphere
    art.glow(EX, EY, 235, (110, 222, 232), 78, power=2.2)
    art.gshape(lambda p: p.disc(EX, EY, ER + 9, fill=255),
               art.grad([(0, (170, 240, 244, 120)), (1, (70, 150, 240, 90))], angle=125,
                        span=(EX - ER, EY - ER, EX + ER, EY + ER)))
    sphere = art.mask(lambda p: p.disc(EX, EY, ER, fill=255))
    art.fill(sphere, art.grad([(0, (104, 222, 220)), (0.35, (44, 170, 206)), (0.7, (40, 102, 182)), (1, (30, 40, 124))],
                              angle=125, span=(EX - ER, EY - ER, EX + ER, EY + ER)))
    ocean_mask = sphere

    # continents (clipped to the globe)
    green_grad = art.grad([(0, (178, 244, 188)), (0.45, (74, 208, 148)), (1, (22, 152, 126))], angle=118,
                          span=(EX - ER, EY - ER, EX + ER, EY + ER))
    conts = [(-46, -28, 58, 1.24, 0.82, -30), (52, 44, 44, 0.86, 1.26, 16), (-20, 70, 30, 1.22, 0.70, -12),
             (66, -62, 30, 1.05, 0.72, 22), (-82, 34, 22, 0.84, 0.94, 4), (0, -80, 20, 1.1, 0.6, 0)]
    for ox, oy, rr, sx, sy, rot in conts:
        bm = art.mask(lambda p, a=(ox, oy, rr, sx, sy, rot): p.poly(
            blob_pts(EX + a[0], EY + a[1], a[2], wobble=((3, 0.09, 0.6), (5, 0.06, 2.0)), sx=a[3], sy=a[4], rot=a[5]), fill=255))
        art.fill(clip_mask(ocean_mask, bm), green_grad)
    # polar caps
    art.fill(clip_mask(ocean_mask, art.mask(lambda p: p.ell(EX - 34, EY - 128, 40, 17, fill=255, rot=-24))), (250, 252, 255), 205)
    art.fill(clip_mask(ocean_mask, art.mask(lambda p: p.ell(EX + 14, EY + 134, 32, 13, fill=255, rot=-16))), (250, 252, 255), 165)

    # clouds (clipped)
    for pts, wd, al in [
        (ellipse_pts(EX - 18, EY - 34, 88, 27, rot=-18, a0=196, a1=332, n=40), 8.5, 150),
        (ellipse_pts(EX + 44, EY + 56, 70, 22, rot=-14, a0=186, a1=326, n=40), 7.5, 125),
        (ellipse_pts(EX - 62, EY + 44, 42, 14, rot=-10, a0=190, a1=330, n=30), 6, 110),
    ]:
        cmask = art.mask(lambda p, pp=pts, w=wd: p.line(pp, 255, w))
        art.fill(clip_mask(ocean_mask, cmask), (255, 255, 255), al)

    # shading, rim light, gloss
    art.fill(sphere, art.grad([(0, (16, 10, 50, 0)), (0.5, (16, 10, 50, 0)), (1, (16, 10, 50, 122))], angle=122,
                              span=(EX - ER, EY - ER, EX + ER, EY + ER)))
    art.glow_mask(clip_mask(sphere, art.mask(lambda p: p.disc(EX - 58, EY - 74, 80, fill=255))), (255, 255, 255), 105, blur=26)
    art.gshape(lambda p: p.arc(EX, EY, ER - 5, 188, 262, fill=255, width=5.5), (190, 248, 250), 165)
    art.gshape(lambda p: p.arc(EX, EY, ER - 3, 20, 80, fill=255, width=3.5), (170, 232, 255), 80)

    sparkle(art, 152, 148, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 566, 128, 12, TEAL_LIGHT, 235, glow=60, glow_color=TEAL)
    sparkle(art, 1044, 644, 12, LAVENDER, 232, glow=55, glow_color=VIOLET)
    sparkle(art, 1102, 380, 10, AMBER_LIGHT, 225, glow=50)
    sparkle(art, 160, 654, 10, LAVENDER, 225, glow=50, glow_color=VIOLET)
    sparkle(art, 984, 502, 10, TEAL_LIGHT, 225, glow=45, glow_color=TEAL)
    sparkle(art, 184, 332, 9, HONEY, 220, glow=45)
    soft_dots(art, [(86, 232, 8, AMBER, 150), (1160, 230, 7, TEAL, 150), (1140, 560, 7, LAVENDER, 140),
                    (520, 690, 7, TEAL, 140), (140, 744, 7, AMBER, 140), (900, 92, 7, HONEY, 140),
                    (640, 748, 6, VIOLET, 140)])
    return art


# ----------------------------------------------------------------------------
# water - the water cycle: clouds, rain, sun, mountains, river, lake, evaporation
# ----------------------------------------------------------------------------
def water():
    art = Art(seed=406, grain=2.6)
    art.background("light", glows=[
        (140, 120, 440, (255, 214, 146), 58, 2.0),
        (1060, 110, 460, (255, 208, 140), 56, 2.2),
        (1030, 700, 500, (100, 226, 214), 48, 2.2),
        (120, 720, 430, (172, 210, 255), 44, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)

    # sun
    art.glow(1030, 146, 215, (255, 214, 130), 100, power=2.2)
    ray_pts = []
    for k in range(8):
        a = math.radians(k * 45 + 22.5)
        ray_pts.append(((1030 + math.cos(a) * 68, 146 + math.sin(a) * 68), (1030 + math.cos(a) * 97, 146 + math.sin(a) * 97)))
    rm = art.mask(lambda p: [p.line([a, b], 255, 10) for a, b in ray_pts])
    art.fill(rm, art.grad([(0, (255, 228, 152)), (1, (243, 160, 36))], angle=120, span=(930, 46, 1130, 246)))
    art.gshape(lambda p: p.disc(1030, 146, 48, fill=255),
               art.grad([(0, (255, 248, 210)), (0.5, (255, 214, 116)), (1, (243, 160, 36))], angle=120, span=(982, 98, 1078, 194)),
               shadow=(0, 12, 18, (130, 80, 16), 60))
    art.gshape(lambda p: p.arc(1030, 146, 31, 198, 262, fill=255, width=7), WHITE, 105)

    # clouds
    cloud(art, 350, 196, 300, a=252)
    cloud(art, 796, 212, 200, a=240)
    cloud(art, 128, 262, 96, a=165, shadow=(0, 8, 12, SHADOW, 22))
    # cloud drift arrow (right cloud -> left cloud)
    arrow(art, bez((688, 182), (642, 150), (584, 146), (516, 166), n=40), grad=art.grad([(0, (176, 160, 250)), (1, (112, 96, 236))],
                                                                                      angle=0, span=(516, 140, 688, 190)),
          width=6.5, head=21, glow=40, glow_color=VIOLET, dash=9, gap=8, a=235)

    # birds
    line_path(art, [(576, 112), (588, 102), (600, 110)], color=INK, width=4.2, a=105)
    line_path(art, [(604, 96), (613, 87), (622, 94)], color=INK, width=3.8, a=90)

    # rain drops from the big cloud
    drops = [(244, 298, 10), (300, 330, 9), (356, 300, 10), (414, 334, 10), (468, 312, 8),
             (268, 372, 7), (330, 388, 8), (398, 372, 8), (452, 394, 7)]
    for dx_, dy_, dr in drops:
        teardrop(art, dx_, dy_, dr, fill=(120, 208, 250, 240), glow=35, shadow=(0, 5, 6, (30, 80, 150), 55))

    # ground hill
    ground_pts = [(0, 706), (100, 680), (220, 664), (360, 660), (500, 678), (640, 700), (820, 708), (1000, 696),
                  (1120, 684), (1200, 690), (1200, 800), (0, 800)]
    gmask = art.mask(lambda p: p.poly(ground_pts, fill=255))
    art.shadow(gmask, 0, 12, 22, (20, 80, 70), 40)
    art.fill(gmask, art.grad([(0, (178, 234, 194)), (0.45, (92, 200, 162)), (1, (28, 146, 128))], angle=90,
                             span=(0, 660, 0, 800)))
    line_path(art, [(0, 706), (100, 680), (220, 664), (360, 660), (500, 678), (640, 700), (820, 708)],
              color=(255, 255, 255), width=4, a=70, blur=1.2)

    # mountain A (back, violet)
    mA = bez2((120, 692), (262, 560), (332, 420), n=34) + bez2((332, 420), (430, 560), (592, 692), n=34)
    mAm = art.mask(lambda p: p.poly(mA, fill=255))
    art.shadow(mAm, 0, 14, 22, (30, 30, 86), 50)
    art.fill(mAm, art.grad([(0, (176, 164, 255)), (0.42, (112, 104, 236)), (1, (56, 56, 170))], angle=102,
                           span=(120, 420, 592, 692)))
    snowA = [(332, 420), (272, 505), (298, 490), (317, 514), (338, 486), (360, 506), (384, 486), (398, 512), (430, 460)]
    art.fill(clip_mask(mAm, art.mask(lambda p: p.poly(snowA, fill=255))),
             art.grad([(0, (255, 255, 255)), (1, (222, 228, 255))], angle=95, span=(330, 420, 340, 520)), 242)
    # ridge highlight / shade on mountain A
    art.fill(clip_mask(mAm, art.mask(lambda p: p.poly([(332, 420), (430, 560), (592, 692), (420, 692), (360, 560)], fill=255))),
             (34, 28, 110), 32)

    # mountain B (front, teal)
    mB = bez2((350, 702), (450, 612), (548, 500), n=32) + bez2((548, 500), (642, 612), (764, 702), n=32)
    mBm = art.mask(lambda p: p.poly(mB, fill=255))
    art.shadow(mBm, 0, 14, 20, (16, 70, 70), 55)
    art.fill(mBm, art.grad([(0, (150, 240, 224)), (0.45, (46, 194, 178)), (1, (10, 126, 130))], angle=102,
                           span=(350, 500, 764, 702)))
    snowB = [(548, 500), (504, 554), (527, 545), (544, 568), (563, 545), (584, 560), (594, 548), (616, 536)]
    art.fill(clip_mask(mBm, art.mask(lambda p: p.poly(snowB, fill=255))),
             art.grad([(0, (255, 255, 255)), (1, (224, 252, 246))], angle=95, span=(520, 500, 560, 572)), 240)
    art.fill(clip_mask(mBm, art.mask(lambda p: p.poly([(548, 500), (642, 612), (764, 702), (610, 702), (580, 600)], fill=255))),
             (8, 80, 86), 30)

    # lake (bottom-right) - soft rounded basin
    lake_ctrl = [(552, 682), (600, 668), (700, 650), (795, 644), (890, 650), (985, 660), (1080, 668), (1136, 680),
                 (1152, 704), (1140, 730), (1096, 748), (1000, 757), (880, 761), (745, 757), (640, 748), (584, 734),
                 (558, 712)]
    lake_pts = catmull(lake_ctrl, samples=12, closed=True)
    lmask = art.mask(lambda p: p.poly(lake_pts, fill=255))
    art.shadow(lmask, 0, 10, 16, (16, 56, 110), 60)
    art.fill(lmask, art.grad([(0, (178, 240, 248)), (0.4, (92, 196, 240)), (0.8, (60, 128, 226)), (1, (52, 86, 204))],
                             angle=98, span=(552, 640, 1152, 762)))
    # lake rim light + waves
    line_path(art, [(590, 672), (680, 654), (770, 646), (860, 646), (950, 652), (1040, 662), (1120, 672)],
              color=(255, 255, 255), width=5, a=110, blur=1.2)
    for pts, wd, al in [
        ([(640, 700), (680, 694), (724, 700), (760, 706)], 5.5, 150),
        ([(826, 714), (876, 706), (930, 714), (972, 720)], 5.5, 135),
        ([(986, 692), (1030, 686), (1078, 692), (1112, 696)], 5, 130),
        ([(700, 732), (750, 726), (806, 734)], 4.5, 100),
        ([(920, 742), (980, 736), (1040, 742)], 4.5, 90),
    ]:
        line_path(art, catmull(pts, samples=10), color=(255, 255, 255), width=wd, a=al)

    # river from the mountains into the lake
    river = bez((470, 666), (530, 664), (588, 688), (648, 696), n=40)
    line_path(art, river, grad=art.grad([(0, (150, 240, 232)), (1, (84, 186, 240))], angle=0, span=(460, 0, 660, 0)),
              width=22, shadow=(0, 5, 8, (20, 60, 110), 55))
    line_path(art, [(486, 662), (530, 660), (576, 678), (620, 690)], color=(255, 255, 255), width=4.5, a=140)

    # evaporation arrows (lake -> cloud)
    arrow(art, bez((792, 630), (700, 524), (688, 404), (742, 286), n=70),
          grad=art.grad([(0, AMBER), (0.55, (255, 202, 96)), (1, (255, 234, 170))], angle=90, span=(0, 286, 0, 630)),
          width=10.5, head=32, glow=55, glow_color=AMBER, shadow=(0, 8, 10, (90, 55, 16), 45), dash=14, gap=10)
    arrow(art, bez((1016, 632), (954, 540), (904, 432), (894, 302), n=70),
          grad=art.grad([(0, AMBER), (0.55, (255, 202, 96)), (1, (255, 234, 170))], angle=90, span=(0, 302, 0, 632)),
          width=10.5, head=32, glow=55, glow_color=AMBER, shadow=(0, 8, 10, (90, 55, 16), 45), dash=14, gap=10)

    # bushes bottom-left
    for bx, by, br, c1, c2 in [(96, 700, 36, (150, 232, 184), (44, 170, 132)), (142, 716, 28, (178, 242, 196), (64, 188, 146)),
                               (58, 724, 28, (128, 224, 176), (32, 156, 128))]:
        art.gshape(lambda p, a=(bx, by, br): p.disc(a[0], a[1], a[2], fill=255),
                   art.grad([(0, c1), (1, c2)], angle=120, span=(bx - br, by - br, bx + br, by + br)),
                   shadow=(0, 8, 12, (16, 70, 60), 55))
        art.gshape(lambda p, a=(bx, by, br): p.disc(a[0] - a[2] * 0.3, a[1] - a[2] * 0.34, a[2] * 0.28, fill=255), WHITE, 80)
    soft_dots(art, [(110, 672, 6, CORAL, 230), (174, 688, 5, AMBER, 230), (138, 664, 5, ROSE, 220), (64, 690, 5, AMBER, 220)])

    sparkle(art, 604, 286, 14, TEAL_LIGHT, 238, glow=65, glow_color=TEAL)
    sparkle(art, 930, 420, 12, AMBER_LIGHT, 235, glow=60, glow_color=AMBER)
    sparkle(art, 268, 470, 12, AMBER_LIGHT, 230, glow=55)
    sparkle(art, 150, 520, 10, VIOLET, 225, glow=50)
    sparkle(art, 1132, 500, 10, TEAL_LIGHT, 225, glow=50, glow_color=TEAL)
    sparkle(art, 490, 560, 9, LAVENDER, 220, glow=45, glow_color=VIOLET)
    soft_dots(art, [(596, 86, 8, TEAL, 150), (880, 96, 7, AMBER, 150), (690, 720, 7, TEAL, 140),
                    (1010, 590, 6, TEAL, 150), (430, 470, 6, VIOLET, 130), (745, 370, 6, TEAL_LIGHT, 140),
                    (200, 386, 7, AMBER, 150)])
    return art


COMPOSITIONS = {
    "atom": atom,
    "flask": flask,
    "periodic": periodic,
    "moon": moon,
    "earth": earth,
    "water": water,
}
