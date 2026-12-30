"""Economics, learning and CS/logic illustrations: balance, supply, memory, focus, binary, logic."""

from __future__ import annotations

import math

from artkit import *
from helpers import *


# ----------------------------------------------------------------------------
# balance - a tilted scale: coins on one pan, a clock on the other (trade-off)
# ----------------------------------------------------------------------------
def balance():
    art = Art(seed=501, grain=2.6)
    art.background("light", glows=[
        (120, 110, 440, (255, 214, 146), 60, 2.0),
        (1070, 150, 470, (150, 134, 246), 54, 2.2),
        (1030, 720, 470, (108, 228, 214), 44, 2.2),
        (100, 740, 400, (190, 176, 255), 38, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    soft_disc(art, 600, 410, 300, WHITE, 150, blur=34, shadow=(0, 20, 40, (48, 40, 112), 34))
    dashed(art, ellipse_pts(600, 410, 340, 340, n=160), LAVENDER, 3, 7, 11, 150)
    dashed(art, ellipse_pts(600, 300, 168, 168, a0=202, a1=338, n=60), LAVENDER, 3, 7, 10, 140)

    # ground shadow, base, pillar
    art.glow(600, 730, 160, (32, 26, 88), 85, ry=17, power=2.4)
    bm = art.mask(lambda p: p.rr(488, 698, 712, 728, r=15, fill=255))
    art.shadow(bm, 0, 10, 14, SHADOW, 60)
    art.fill(bm, art.grad([(0, (112, 100, 240)), (0.5, INDIGO), (1, (42, 44, 144))], angle=100, span=(488, 698, 712, 728)))
    art.draw(lambda p: p.rr(508, 704, 692, 710, r=3, fill=(255, 255, 255, 75)))
    art.gshape(lambda p: p.rr(538, 678, 662, 704, r=13, fill=255),
               art.grad([(0, (150, 138, 250)), (1, (64, 62, 190))], angle=100, span=(538, 678, 662, 704)),
               shadow=(0, 8, 10, SHADOW, 50))
    pm = art.mask(lambda p: p.rr(588, 292, 612, 690, r=12, fill=255))
    art.shadow(pm, 0, 8, 14, SHADOW, 55)
    art.fill(pm, art.grad([(0, (196, 184, 255)), (0.4, VIOLET), (1, (52, 52, 168))], angle=90, span=(0, 292, 0, 690)))
    art.draw(lambda p: p.rr(594, 330, 599, 560, r=2.5, fill=(255, 255, 255, 95)))

    # beam (midpoint = pivot)
    left_end, right_end = (318, 320), (882, 280)
    beam_pts = [left_end, right_end]
    bm2 = art.mask(lambda p: p.line(beam_pts, 255, 21))
    art.shadow(bm2, 0, 12, 16, (80, 50, 16), 60)
    art.fill(bm2, art.grad([(0, (255, 230, 156)), (0.5, (250, 184, 68)), (1, (230, 144, 26))], angle=0, span=(300, 0, 900, 0)))

    # cords
    for (ex, ey), pys in [((318, 320), 524), ((882, 280), 458)]:
        for dx_ in (-84, 84):
            line_path(art, [(ex, ey), (ex + dx_, pys - 4)], color=INDIGO_DEEP, width=5.2, a=190, shadow=(0, 4, 6, SHADOW, 35))
        art.gshape(lambda p, a=(ex, ey): p.disc(a[0], a[1], 11, fill=255), AMBER_DEEP, shadow=(0, 4, 6, (60, 36, 12), 60))
        art.gshape(lambda p, a=(ex, ey): p.disc(a[0], a[1], 4.5, fill=255), CREAM, 235)

    def pan(cx, py):
        pts = ellipse_pts(cx, py, 87, 52, a0=0, a1=180, n=60)
        pmm = art.mask(lambda p: p.line(pts, 255, 15))
        art.shadow(pmm, 0, 10, 14, (80, 50, 16), 55)
        art.fill(pmm, art.grad([(0, (255, 224, 144)), (0.5, (247, 178, 62)), (1, (214, 126, 20))], angle=90,
                               span=(cx - 90, py, cx + 90, py + 56)))
        art.gshape(lambda p: p.ell(cx, py, 93, 19, fill=255),
                   art.grad([(0, (255, 240, 184)), (0.5, (255, 202, 104)), (1, (232, 148, 32))], angle=90,
                            span=(cx - 93, py - 19, cx + 93, py + 19)),
                   shadow=(0, 7, 10, (80, 50, 16), 55))
        art.gshape(lambda p: p.arc(cx, py, 76, 200, 250, fill=255, width=5), WHITE, 115)

    # left pan + coin stack
    pan(318, 524)
    coin_stack(art, 318, 520, 3, rx=32, ry=11, thick=14)
    # right pan + clock (time as the opportunity cost)
    pan(882, 458)
    ccx, ccy, cr = 882, 414, 41
    art.shadow(art.mask(lambda p: p.disc(ccx, ccy, cr, fill=255)), 0, 10, 14, (70, 44, 14), 62)
    art.gshape(lambda p: p.disc(ccx, ccy, cr, fill=255),
               art.grad([(0, (255, 255, 252)), (0.6, (255, 246, 226)), (1, (245, 222, 184))], angle=125,
                        span=(ccx - cr, ccy - cr, ccx + cr, ccy + cr)))
    art.gshape(lambda p: p.ring(ccx, ccy, cr - 2.5, 7.5, fill=255),
               art.grad([(0, (150, 138, 250)), (0.5, VIOLET), (1, (60, 58, 190))], angle=125,
                        span=(ccx - cr, ccy - cr, ccx + cr, ccy + cr)))
    for a in (0, 90, 180, 270):
        ex = ccx + math.cos(math.radians(a)) * 27
        ey = ccy + math.sin(math.radians(a)) * 27
        ex2 = ccx + math.cos(math.radians(a)) * 32
        ey2 = ccy + math.sin(math.radians(a)) * 32
        art.draw(lambda p, a1=(ex, ey), a2=(ex2, ey2): p.line([a1, a2], fill=(54, 48, 110, 150), width=4))
    art.draw(lambda p: (p.line([(ccx, ccy), (ccx, ccy - 21)], fill=(54, 48, 110, 245), width=6.5),
                        p.line([(ccx, ccy), (ccx + 15, ccy - 8)], fill=(240, 154, 32, 250), width=5.5),
                        p.disc(ccx, ccy, 5.5, fill=(240, 154, 32, 255))))
    art.draw(lambda p: p.arc(ccx, ccy, 28, 200, 250, fill=(255, 255, 255, 150), width=5))
    art.gshape(lambda p: p.rr(874, 360, 890, 375, r=7, fill=255),
               art.grad([(0, (255, 226, 150)), (1, (238, 152, 30))], angle=110, span=(874, 360, 890, 375)),
               shadow=(0, 4, 6, (70, 44, 14), 55))
    art.gshape(lambda p: p.rr(866, 449, 898, 463, r=7, fill=255), AMBER, shadow=(0, 4, 6, (70, 44, 14), 55))

    # pivot cap
    art.gshape(lambda p: p.disc(600, 300, 29, fill=255),
               art.grad([(0, (255, 240, 184)), (0.5, (250, 182, 62)), (1, (222, 136, 22))], angle=125,
                        span=(571, 271, 629, 329)),
               shadow=(0, 10, 14, (70, 44, 14), 70))
    art.gshape(lambda p: p.ring(600, 300, 18, 3.5, fill=255), CREAM, 150)
    art.gshape(lambda p: p.disc(600, 300, 7, fill=255), AMBER_DEEP, 235)

    floating_coin(art, 1008, 610, r=25)
    sparkle(art, 248, 190, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 962, 164, 13, LAVENDER, 235, glow=60, glow_color=VIOLET)
    sparkle(art, 1036, 490, 11, TEAL_LIGHT, 230, glow=55, glow_color=TEAL)
    sparkle(art, 160, 610, 11, TEAL_LIGHT, 228, glow=55, glow_color=TEAL)
    sparkle(art, 1084, 350, 10, AMBER_LIGHT, 225, glow=48)
    sparkle(art, 712, 700, 10, LAVENDER, 225, glow=48, glow_color=VIOLET)
    soft_dots(art, [(90, 300, 8, AMBER, 155), (1096, 236, 7, VIOLET, 145), (180, 430, 6, TEAL, 140),
                    (900, 690, 7, TEAL, 140), (110, 510, 6, LAVENDER, 140), (470, 120, 7, AMBER, 140),
                    (740, 100, 6, TEAL, 130)])
    return art


# ----------------------------------------------------------------------------
# supply - supply & demand curves meeting at an equilibrium point
# ----------------------------------------------------------------------------
def supply():
    art = Art(seed=502, grain=2.6)
    art.background("light", glows=[
        (130, 110, 440, (188, 172, 255), 60, 2.0),
        (1060, 140, 470, (255, 210, 146), 56, 2.2),
        (1040, 720, 480, (108, 228, 214), 46, 2.2),
        (100, 740, 400, (190, 176, 255), 38, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    rounded_card(art, 140, 104, 1060, 700, r=46, fill=(255, 255, 255, 226), shadow=(0, 22, 46, (44, 36, 104), 52),
                 outline=((196, 184, 255, 110), 2.2))
    dot_grid(art, 192, 150, 1008, 656, 46, 2.1, INK, 20)

    # axes
    line_path(art, [(255, 610), (988, 610)], color=INK, a=68, width=4)
    line_path(art, [(255, 610), (255, 190)], color=INK, a=68, width=4)
    art.draw(lambda p: (p.poly([(994, 610), (977, 602), (977, 618)], fill=(36, 31, 77, 85)),
                        p.poly([(255, 184), (247, 201), (263, 201)], fill=(36, 31, 77, 85))))
    for x in (255, 400, 545, 690, 835, 980):
        art.draw(lambda p, xx=x: p.line([(xx, 610), (xx, 621)], fill=(36, 31, 77, 48), width=3.5))
    for y in (610, 505, 400, 295, 190):
        art.draw(lambda p, yy=y: p.line([(244, yy), (255, yy)], fill=(36, 31, 77, 48), width=3.5))

    def sup(t):
        return (310 + 630 * t, 585 - 365 * (t ** 1.6))

    def dem(t):
        return (310 + 630 * t, 250 + 320 * (t ** 1.6))

    ti = (335.0 / 685.0) ** (1.0 / 1.6)
    ex, ey = sup(ti)

    # shaded regions between the curves
    ts = [i / 80.0 for i in range(81)]
    left_poly = [sup(t) for t in ts if t <= ti] + [dem(t) for t in reversed(ts) if t <= ti]
    right_poly = [sup(t) for t in ts if t >= ti] + [dem(t) for t in reversed(ts) if t >= ti]
    art.fill(art.mask(lambda p: p.poly(left_poly, fill=255)),
             art.grad([(0, (130, 116, 246, 54)), (1, (130, 116, 246, 16))], angle=90, span=(300, 250, 720, 600)))
    art.fill(art.mask(lambda p: p.poly(right_poly, fill=255)),
             art.grad([(0, (250, 176, 62, 46)), (1, (250, 176, 62, 12))], angle=90, span=(700, 220, 950, 570)))

    s_pts = [sup(i / 120.0) for i in range(121)]
    d_pts = [dem(i / 120.0) for i in range(121)]
    line_path(art, s_pts, grad=art.grad([(0, (86, 228, 210)), (0.5, TEAL), (1, (62, 94, 226))], angle=0, span=(310, 0, 940, 0)),
              width=15, glow=70, glow_color=TEAL, shadow=(0, 8, 12, (24, 60, 80), 50))
    line_path(art, d_pts, grad=art.grad([(0, (255, 220, 136)), (0.5, AMBER), (1, (238, 110, 104))], angle=0, span=(310, 0, 940, 0)),
              width=15, glow=70, glow_color=AMBER, shadow=(0, 8, 12, (90, 55, 16), 50))
    # end points
    for (px, py), col in [((940, 220), TEAL), ((940, 570), AMBER)]:
        art.gshape(lambda p, a=(px, py): p.disc(a[0], a[1], 10, fill=255), CREAM, shadow=(0, 5, 7, (40, 30, 90), 55))
        art.gshape(lambda p, a=(px, py): p.ring(a[0], a[1], 10, 4.5, fill=255), col, 245)

    # dashed guides to the axes
    dashed(art, [(ex, ey + 20), (ex, 610)], AMBER_DEEP, 3.8, 9, 8, 150)
    dashed(art, [(255, ey), (ex - 20, ey)], AMBER_DEEP, 3.8, 9, 8, 150)
    art.gshape(lambda p: p.disc(ex, 610, 7, fill=255), AMBER, shadow=(0, 4, 6, (80, 50, 16), 55))
    art.gshape(lambda p: p.disc(255, ey, 7, fill=255), AMBER, shadow=(0, 4, 6, (80, 50, 16), 55))

    # equilibrium marker
    art.glow(ex, ey, 120, AMBER_LIGHT, 105, power=2.2)
    art.glow(ex, ey, 70, (255, 250, 230), 85, power=2.0)
    for rr0, al, wd in [(74, 42, 2.5), (52, 80, 3), (33, 175, 3.6)]:
        ring(art, ex, ey, rr0, wd, AMBER, al)
    art.gshape(lambda p: p.disc(ex, ey, 18, fill=255), WHITE, shadow=(0, 6, 9, (70, 44, 14), 60))
    art.gshape(lambda p: p.ring(ex, ey, 18, 7, fill=255),
               art.grad([(0, (255, 236, 168)), (1, (236, 146, 26))], angle=120, span=(ex - 18, ey - 18, ex + 18, ey + 18)))
    art.gshape(lambda p: p.disc(ex, ey, 7, fill=255), AMBER_DEEP, 240)

    # hang tag (top-right) with a little string
    tag_cx, tag_cy, tag_rot, tag_h = 922, 160, 15, 33
    base_pts = [(-tag_h, -tag_h), (tag_h, -tag_h), (tag_h, tag_h), (-tag_h, tag_h)]
    tag_pts = [rot_pt(tag_cx + x, tag_cy + y, tag_cx, tag_cy, tag_rot) for x, y in base_pts]
    tm = art.mask(lambda p: rounded_poly_mask_fn(tag_pts, 13)(p))
    art.shadow(tm, 0, 12, 14, (80, 50, 16), 58)
    art.fill(tm, art.grad([(0, (255, 234, 164)), (0.5, (250, 186, 70)), (1, (226, 138, 24))], angle=115,
                          span=(tag_cx - 42, tag_cy - 44, tag_cx + 42, tag_cy + 44)))
    art.draw(lambda p: p.rr(tag_cx - 20, tag_cy + 1, tag_cx + 12, tag_cy + 7, r=3, fill=(255, 255, 255, 120)))
    art.draw(lambda p: p.rr(tag_cx - 20, tag_cy + 13, tag_cx - 1, tag_cy + 17, r=2, fill=(255, 255, 255, 85)))
    hx, hy = rot_pt(tag_cx + 13, tag_cy - 15, tag_cx, tag_cy, tag_rot)
    art.gshape(lambda p: p.disc(hx, hy, 8.5, fill=255), (255, 250, 238), 245)
    art.gshape(lambda p: p.disc(hx, hy, 3.8, fill=255), (150, 90, 20), 200)
    string = bez((hx - 3, hy - 7), (898, 112), (864, 108), (838, 114), n=30)
    line_path(art, string, color=LAVENDER, width=3.4, a=190)
    art.gshape(lambda p: p.disc(838, 114, 5, fill=255), VIOLET, 210)

    coin_stack(art, 936, 676, 3, rx=28, ry=10, thick=12.5)

    sparkle(art, 604, 300, 12, LAVENDER, 232, glow=55, glow_color=VIOLET)
    sparkle(art, 424, 452, 10, TEAL_LIGHT, 225, glow=50, glow_color=TEAL)
    sparkle(art, 898, 624, 10, AMBER_LIGHT, 225, glow=50)
    sparkle(art, 114, 160, 15, AMBER_LIGHT, 242, glow=75, glow_color=AMBER)
    sparkle(art, 1104, 264, 11, LAVENDER, 230, glow=55, glow_color=VIOLET)
    sparkle(art, 94, 650, 11, TEAL_LIGHT, 228, glow=55, glow_color=TEAL)
    sparkle(art, 1102, 630, 10, AMBER_LIGHT, 225, glow=48)
    art.gshape(lambda p: p.disc(100, 392, 26, fill=255),
               art.grad([(0, (255, 228, 156)), (1, (243, 160, 36))], angle=120, span=(74, 366, 126, 418)),
               shadow=(0, 12, 14, (60, 40, 20), 50))
    art.gshape(lambda p: p.disc(93, 384, 7.5, fill=255), WHITE, 150)
    art.gshape(lambda p: p.rr(1092, 420, 1138, 466, r=14, fill=255),
               art.grad([(0, (140, 240, 226)), (1, (16, 168, 154))], angle=120, span=(1092, 420, 1138, 466)),
               shadow=(0, 12, 14, (40, 32, 100), 55))
    art.gshape(lambda p: p.disc(1115, 443, 8, fill=255), CREAM, 235)
    soft_dots(art, [(640, 90, 8, AMBER, 155), (860, 100, 7, TEAL, 140), (350, 116, 6, VIOLET, 140),
                    (1010, 722, 7, TEAL, 140), (300, 722, 7, AMBER, 140), (1046, 360, 7, LAVENDER, 140)])
    return art


# ----------------------------------------------------------------------------
# memory - forgetting curve with spaced-review spikes
# ----------------------------------------------------------------------------
def memory():
    art = Art(seed=503, grain=2.6)
    art.background("light", glows=[
        (130, 100, 440, (190, 172, 255), 60, 2.0),
        (1060, 140, 470, (255, 210, 146), 54, 2.2),
        (1040, 720, 480, (108, 228, 214), 46, 2.2),
        (100, 740, 400, (255, 206, 150), 38, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    rounded_card(art, 140, 104, 1060, 700, r=46, fill=(255, 255, 255, 226), shadow=(0, 22, 46, (44, 36, 104), 52),
                 outline=((196, 184, 255, 110), 2.2))
    dot_grid(art, 192, 150, 1008, 656, 46, 2.1, INK, 20)

    line_path(art, [(248, 618), (996, 618)], color=INK, a=68, width=4)
    line_path(art, [(248, 618), (248, 190)], color=INK, a=68, width=4)
    art.draw(lambda p: (p.poly([(1002, 618), (985, 610), (985, 626)], fill=(36, 31, 77, 85)),
                        p.poly([(248, 184), (240, 201), (256, 201)], fill=(36, 31, 77, 85))))
    for x in (248, 420, 592, 764, 936):
        art.draw(lambda p, xx=x: p.line([(xx, 618), (xx, 629)], fill=(36, 31, 77, 48), width=3.5))
    for y in (618, 520, 422, 324, 226):
        art.draw(lambda p, yy=y: p.line([(237, yy), (248, yy)], fill=(36, 31, 77, 48), width=3.5))

    def decay(x0, x1, y0, y1, rate=3.0, n=44):
        out = []
        denom = 1 - math.exp(-rate)
        for i in range(n + 1):
            u = i / n
            yy = y0 + (y1 - y0) * (1 - math.exp(-rate * u)) / denom
            out.append((x0 + (x1 - x0) * u, yy))
        return out

    def rise(x0, y0, x1, y1, n=22):
        return bez((x0, y0), (x0 + 5, y0 - 44), (x0 + 12, y1 + 44), (x1, y1), n=n)

    segs = [
        decay(280, 452, 268, 520, rate=3.2),
        rise(452, 520, 488, 286),
        decay(488, 652, 286, 470, rate=2.8),
        rise(652, 470, 688, 290),
        decay(688, 832, 290, 436, rate=2.6),
        rise(832, 436, 866, 302),
        decay(866, 978, 302, 388, rate=2.4),
    ]
    curve = []
    for seg in segs:
        for q in seg:
            if not curve or math.hypot(q[0] - curve[-1][0], q[1] - curve[-1][1]) > 0.5:
                curve.append(q)

    markers = [(488, 286), (688, 290), (866, 302)]
    for mx, my in markers:
        dashed(art, [(mx, my + 18), (mx, 618)], AMBER_DEEP, 3.6, 8, 8, 125)
        art.gshape(lambda p, a=(mx,): p.disc(a[0], 618, 6, fill=255), AMBER, shadow=(0, 4, 6, (80, 50, 16), 55))

    area = curve + [(978, 618), (280, 618)]
    am = art.mask(lambda p: p.poly(area, fill=255))
    art.fill(am, art.grad([(0, (124, 100, 240, 100)), (0.55, (110, 120, 240, 40)), (1, (90, 190, 220, 0))], angle=90,
                          span=(0, 260, 0, 618)))
    line_path(art, curve, grad=art.grad([(0, VIOLET), (0.4, INDIGO), (1, TEAL)], angle=0, span=(280, 0, 978, 0)),
              width=14, glow=70, glow_color=VIOLET, shadow=(0, 9, 13, (30, 28, 90), 55))
    for mx, my in markers:
        art.glow(mx, my, 72, AMBER_LIGHT, 120, power=2.2)
        ring(art, mx, my, 42, 2.8, AMBER, 62)
        ring(art, mx, my, 27, 3.4, AMBER, 155)
        art.gshape(lambda p, a=(mx, my): p.disc(a[0], a[1], 15, fill=255),
                   art.grad([(0, (255, 248, 214)), (0.55, (255, 208, 110)), (1, (238, 152, 30))], angle=125,
                            span=(mx - 15, my - 15, mx + 15, my + 15)),
                   shadow=(0, 6, 8, (80, 50, 16), 62))
        art.gshape(lambda p, a=(mx, my): p.disc(a[0] - 4, a[1] - 5, 4.5, fill=255), WHITE, 190)
    art.gshape(lambda p: p.disc(280, 268, 9, fill=255), VIOLET, shadow=(0, 5, 7, (40, 30, 90), 55))
    art.gshape(lambda p: p.disc(280, 268, 4, fill=255), CREAM, 235)
    sparkle(art, 984, 384, 19, AMBER_LIGHT, 248, glow=90, glow_color=AMBER)
    sparkle(art, 486, 250, 11, (255, 248, 220), 235, glow=55, glow_color=AMBER)
    sparkle(art, 686, 254, 10, (255, 248, 220), 228, glow=50, glow_color=AMBER)

    # two little flashcards
    L2 = Layer(art)
    L2.p.rr(804, 172, 882, 236, r=12, fill=(132, 120, 248, 245))
    L2.p.disc(824, 204, 11, fill=(255, 248, 230, 240))
    L2.p.rr(842, 195, 868, 201, r=3, fill=(255, 255, 255, 150))
    L2.p.rr(842, 207, 860, 213, r=3, fill=(255, 255, 255, 110))
    art.paste(L2, shadow=(0, 14, 18, (40, 32, 100), 60), rotate=-9, center=(843, 204))
    L1 = Layer(art)
    L1.p.rr(864, 158, 956, 228, r=13, fill=(255, 253, 247, 252), outline=(LAVENDER[0], LAVENDER[1], LAVENDER[2], 230), width=2.6)
    L1.p.poly(star_pts(886, 193, 13, inner=0.28), fill=(245, 166, 35, 245))
    L1.p.rr(908, 183, 942, 190, r=3.5, fill=(196, 190, 228, 240))
    L1.p.rr(908, 197, 930, 204, r=3.5, fill=(214, 210, 236, 220))
    art.paste(L1, shadow=(0, 14, 18, (40, 32, 100), 62), rotate=8, center=(910, 193))

    sparkle(art, 632, 168, 12, LAVENDER, 232, glow=55, glow_color=VIOLET)
    sparkle(art, 260, 200, 10, VIOLET, 225, glow=48)
    sparkle(art, 114, 200, 14, AMBER_LIGHT, 238, glow=68, glow_color=AMBER)
    sparkle(art, 1088, 300, 11, TEAL_LIGHT, 230, glow=55, glow_color=TEAL)
    sparkle(art, 94, 620, 11, LAVENDER, 228, glow=50, glow_color=VIOLET)
    sparkle(art, 1102, 590, 10, AMBER_LIGHT, 225, glow=48)
    sparkle(art, 760, 640, 10, TEAL_LIGHT, 222, glow=48, glow_color=TEAL)
    soft_dots(art, [(320, 120, 8, AMBER, 155), (1010, 110, 7, TEAL, 140), (1100, 180, 7, VIOLET, 140),
                    (200, 690, 7, TEAL, 140), (380, 690, 7, AMBER, 140), (1010, 670, 7, LAVENDER, 140)])
    return art


# ----------------------------------------------------------------------------
# focus - bullseye, dart, feedback loop arcs and practice bars
# ----------------------------------------------------------------------------
def _dart(art, tip=(480, 410), tail=(838, 150)):
    dx, dy = tip[0] - tail[0], tip[1] - tail[1]
    ln = math.hypot(dx, dy)
    ux, uy = dx / ln, dy / ln
    px, py = -uy, ux

    def P(s, off=0.0):
        return (tail[0] + ux * s + px * off, tail[1] + uy * s + py * off)

    head_len = 58.0
    hb = ln - head_len
    dart_tri = [tip, P(hb, 17), P(hb, -17)]
    ang = math.degrees(math.atan2(uy, ux))
    full_span = (tip[0], tip[1], tail[0], tail[1])
    head_span = (tip[0], tip[1], P(hb)[0], P(hb)[1])

    # overall mask for a soft shadow
    def dart_mask(p):
        p.line([P(2), P(hb)], fill=255, width=13)
        p.poly(dart_tri, fill=255)

    art.shadow(art.mask(dart_mask), 8, 16, 16, (34, 28, 86), 72)

    # fletching: two swept fins + a centre feather
    fin_plus = [P(2, 2), P(12, 44), P(70, 36), P(80, 3)]
    fin_minus = [P(2, -2), P(12, -44), P(70, -36), P(80, -3)]
    for pts, stops in [(fin_minus, [(0, (255, 172, 152)), (1, (236, 104, 104))]),
                       (fin_plus, [(0, (255, 242, 190)), (0.5, (255, 200, 92)), (1, (232, 148, 28))])]:
        m = art.mask(lambda p, pp=pts: rounded_poly_mask_fn(pp, 5)(p))
        art.glow_mask(m, stops[0][1], 35, blur=10)
        art.fill(m, art.grad(stops, angle=90, span=(tail[0] - 30, tail[1] - 30, tail[0] + 40, tail[1] + 40)))
    art.fill(art.mask(lambda p: rounded_poly_mask_fn([P(0, 0), P(2, 10), P(76, 9), P(84, 0), P(76, -9), P(2, -10)], 4)(p)),
             CREAM, 230)
    # shaft
    shaft = art.mask(lambda p: p.line([P(0), P(hb)], fill=255, width=12))
    art.fill(shaft, art.grad([(0, (200, 188, 255)), (0.45, VIOLET), (1, (66, 64, 208))], angle=ang, span=full_span))
    line_path(art, [P(hb - 12, 2.6), P(ln - 100, 2.6)], color=WHITE, width=3, a=125)
    # dart head (slightly metallic cream), tip lands on the bullseye
    hm = art.mask(lambda p: rounded_poly_mask_fn(dart_tri, 4.5)(p))
    art.fill(hm, art.grad([(0, (255, 252, 242)), (0.5, (242, 234, 214)), (1, (164, 154, 190))], angle=ang, span=head_span))
    art.draw(lambda p: p.line([P(hb + 8, 0), P(ln - 9, 0)], fill=(255, 255, 255, 95), width=3))


def focus():
    art = Art(seed=504, grain=2.6)
    art.background("light", glows=[
        (120, 130, 440, (255, 214, 146), 60, 2.0),
        (1070, 150, 470, (150, 134, 246), 54, 2.2),
        (1040, 720, 480, (108, 228, 214), 46, 2.2),
        (100, 740, 400, (190, 176, 255), 38, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    soft_disc(art, 480, 410, 300, WHITE, 150, blur=34, shadow=(0, 20, 40, (48, 40, 112), 34))
    dashed(art, ellipse_pts(480, 410, 340, 340, n=160), LAVENDER, 3, 7, 11, 150)

    CX, CY = 480, 410
    # target rings (outer -> inner)
    layers = [
        (190, [(0, (168, 158, 255)), (0.45, (112, 98, 238)), (1, (56, 56, 188))], 125, (0, 22, 38, SHADOW, 64)),
        (152, [(0, (255, 255, 253)), (0.6, (255, 248, 236)), (1, (250, 236, 212))], 125, (0, 8, 14, SHADOW, 34)),
        (114, [(0, (140, 244, 228)), (0.45, (30, 194, 176)), (1, (8, 138, 132))], 125, (0, 7, 12, (10, 70, 70), 55)),
        (76, [(0, (255, 255, 253)), (0.6, (255, 248, 236)), (1, (250, 236, 212))], 125, (0, 6, 10, SHADOW, 38)),
        (38, [(0, (255, 240, 178)), (0.5, (250, 178, 60)), (1, (228, 128, 22))], 125, (0, 6, 10, (90, 50, 10), 55)),
    ]
    for rr0, stops, ang, sh in layers:
        art.gshape(lambda p, r0=rr0: p.disc(CX, CY, r0, fill=255),
                   art.grad(stops, angle=ang, span=(CX - rr0, CY - rr0, CX + rr0, CY + rr0)), shadow=sh)
    art.glow(CX, CY, 86, (255, 214, 120), 85, power=2.2)
    # glossy arcs
    art.gshape(lambda p: p.arc(CX, CY, 170, 202, 250, fill=255, width=8), WHITE, 95)
    art.gshape(lambda p: p.arc(CX, CY, 133, 204, 246, fill=255, width=6.5), WHITE, 90)
    art.gshape(lambda p: p.arc(CX, CY, 95, 203, 242, fill=255, width=6), (220, 255, 246), 85)
    art.gshape(lambda p: p.arc(CX, CY, 57, 204, 244, fill=255, width=5), WHITE, 90)
    art.gshape(lambda p: p.disc(CX - 13, CY - 14, 9, fill=255), WHITE, 150)
    for a in (0, 90, 180, 270):
        px = CX + math.cos(math.radians(a)) * 208
        py = CY + math.sin(math.radians(a)) * 208
        qx = CX + math.cos(math.radians(a)) * 224
        qy = CY + math.sin(math.radians(a)) * 224
        art.draw(lambda p, a1=(px, py), a2=(qx, qy): p.line([a1, a2], fill=(255, 255, 255, 190), width=6))
    ring(art, CX, CY, 190, 2, (255, 255, 255), 60)

    # feedback loop arcs
    R = 236
    a1 = ellipse_pts(CX, CY, R, R, a0=203, a1=300, n=80)
    arrow(art, a1, grad=art.grad([(0, (176, 250, 236)), (0.5, TEAL_LIGHT), (1, TEAL)], angle=0, span=(CX - R, 0, CX + 60, 0)),
          width=10.5, head=32, glow=55, glow_color=TEAL, shadow=(0, 8, 12, (20, 70, 70), 50))
    a2 = ellipse_pts(CX, CY, R, R, a0=34, a1=150, n=80)
    arrow(art, a2, grad=art.grad([(0, (255, 236, 172)), (0.5, (255, 196, 84)), (1, AMBER)], angle=0, span=(CX + 40, 0, CX + R, 0)),
          width=10.5, head=32, glow=55, glow_color=AMBER, shadow=(0, 8, 12, (90, 55, 16), 50))
    ns = [(CX + math.cos(math.radians(a)) * R, CY + math.sin(math.radians(a)) * R, a) for a in (242, 76)]
    for nx, ny, a in ns:
        col = TEAL if a > 180 else AMBER
        art.glow(nx, ny, 34, col, 85)
        art.gshape(lambda p, q=(nx, ny): p.disc(q[0], q[1], 8, fill=255), WHITE, 245)
        ring(art, nx, ny, 8, 3, col, 220)

    # dart
    _dart(art, tip=(480, 410), tail=(838, 150))

    # rising practice bars (bottom-right)
    for i, (bx, bh) in enumerate([(820, 30), (862, 52), (904, 76), (946, 102)]):
        art.gshape(lambda p, a=(bx, bh): p.rr(a[0] - 13, 690 - a[1], a[0] + 13, 690, r=13, fill=255),
                   art.grad([(0, (206, 196, 255)), (0.5, (140, 126, 248)), (1, (76, 76, 216))], angle=90,
                            span=(0, 690 - bh, 0, 690)),
                   shadow=(0, 8, 10, (40, 32, 100), 52))
        art.draw(lambda p, a=(bx, bh): p.rr(a[0] - 7, 690 - a[1] + 7, a[0] + 7, 690 - a[1] + 14, r=3.5, fill=(255, 255, 255, 80)))
    line_path(art, [(790, 690), (976, 690)], color=INK, a=45, width=4)
    arrow(art, bez((796, 594), (848, 576), (918, 544), (990, 502), n=40), color=AMBER, width=7, head=23, glow=50,
          glow_color=AMBER, shadow=(0, 6, 8, (90, 55, 16), 45))

    sparkle(art, 200, 172, 15, TEAL_LIGHT, 240, glow=68, glow_color=TEAL)
    sparkle(art, 950, 318, 13, AMBER_LIGHT, 235, glow=62, glow_color=AMBER)
    sparkle(art, 168, 548, 11, LAVENDER, 230, glow=52, glow_color=VIOLET)
    sparkle(art, 1016, 660, 10, AMBER_LIGHT, 225, glow=48)
    sparkle(art, 704, 712, 10, TEAL_LIGHT, 222, glow=48, glow_color=TEAL)
    sparkle(art, 1048, 384, 10, LAVENDER, 225, glow=48, glow_color=VIOLET)
    sparkle(art, 640, 128, 10, AMBER_LIGHT, 225, glow=48)
    soft_dots(art, [(108, 700, 8, AMBER, 155), (680, 110, 7, TEAL, 140), (1102, 560, 7, VIOLET, 140),
                    (360, 720, 7, TEAL, 140), (1080, 250, 7, AMBER, 140), (756, 660, 6, LAVENDER, 140)])
    return art


# ----------------------------------------------------------------------------
# binary - bit tiles (bar = 1, ring = 0) above a big toggle switch
# ----------------------------------------------------------------------------
def binary():
    art = Art(seed=505, grain=2.8)
    art.background("dark", glows=[
        (230, 170, 490, (108, 88, 240), 64, 2.2),
        (980, 570, 510, (18, 170, 170), 50, 2.2),
        (600, 440, 380, (255, 160, 70), 22, 2.2),
        (1010, 160, 390, (120, 90, 240), 36, 2.2),
    ])
    starfield(art, 60, seed=33, colors=(WHITE, TEAL_LIGHT, LAVENDER, HONEY), rmin=1.0, rmax=2.6, amin=35, amax=150,
              avoid=[(600, 190, 440), (600, 565, 340), (600, 300, 240)])
    ring(art, 600, 400, 332, 2.5, LAVENDER, 28)
    dashed(art, ellipse_pts(600, 400, 368, 368, n=160), LAVENDER, 2.5, 6, 12, 58)

    def bit_tile(cx, cy, size, bit, alpha=255, glow=True):
        r0 = size * 0.28
        m = art.mask(lambda p: p.rr(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2, r=r0, fill=255))
        if bit == 1:
            if glow:
                art.glow(cx, cy, size * 1.25, AMBER, 48)
            art.shadow(m, 0, 12, 16, (0, 0, 0), 105)
            art.fill(m, art.grad([(0, (255, 240, 184)), (0.45, (255, 198, 88)), (1, (230, 142, 24))], angle=125,
                                 span=(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2)), alpha)
            bw = size * 0.145
            bh = size * 0.56
            art.gshape(lambda p, a=(cx, cy, bw, bh): p.rr(a[0] - a[2] / 2, a[1] - a[3] / 2, a[0] + a[2] / 2, a[1] + a[3] / 2, r=a[2] / 2, fill=255),
                       (255, 252, 240), alpha)
            art.gshape(lambda p, a=(cx, cy, bw, bh): p.rr(a[0] - a[2] / 2 - a[2] * 0.62, a[1] - a[3] / 2 + a[2] * 0.3, a[0] - a[2] / 2 + a[2] * 0.2, a[1] - a[3] / 2 + a[2] * 0.78, r=a[2] * 0.3, fill=255),
                       WHITE, int(120 * alpha / 255))
            bar_col = (255, 250, 232, alpha)
            # the bar is drawn as a cream pill; add a highlight on the tile
            art.draw(lambda p, a=(cx, cy, size): p.rr(a[0] - a[2] * 0.36, a[1] - a[2] * 0.40, a[0] - a[2] * 0.05, a[1] - a[2] * 0.345, r=a[2] * 0.035, fill=(255, 255, 255, 110)))
        else:
            if glow:
                art.glow(cx, cy, size * 1.2, TEAL, 34)
            art.shadow(m, 0, 12, 16, (0, 0, 0), 95)
            art.fill(m, art.grad([(0, (74, 72, 168, alpha)), (0.55, (44, 46, 128, alpha)), (1, (28, 30, 92, alpha))], angle=125,
                                 span=(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2)))
            mo = art.mask(lambda p, a=(cx, cy, size): (p.rr(a[0] - a[2] / 2, a[1] - a[2] / 2, a[0] + a[2] / 2, a[1] + a[2] / 2, r=a[2] * 0.28, fill=255),
                                                      p.rr(a[0] - a[2] / 2 + 3.2, a[1] - a[2] / 2 + 3.2, a[0] + a[2] / 2 - 3.2, a[1] + a[2] / 2 - 3.2, r=a[2] * 0.28 - 3.2, fill=0)))
            art.fill(mo, TEAL_LIGHT, alpha)
            art.gshape(lambda p, a=(cx, cy, size): p.ring(a[0], a[1], a[2] * 0.225, a[2] * 0.105, fill=255), TEAL_LIGHT, alpha)

    bits = [1, 0, 1, 1, 0, 1, 0, 1]
    xs = [600 + (i - 3.5) * 98 for i in range(8)]
    for x, b in zip(xs, bits):
        bit_tile(x, 190, 78, b)

    # small trailing bit row
    bits2 = [0, 1, 0, 1, 1, 0]
    xs2 = [600 + (i - 2.5) * 68 for i in range(6)]
    L = Layer(art)
    for x, b in zip(xs2, bits2):
        cx, cy, s2 = x, 294, 50
        L.p.rr(cx - s2 / 2, cy - s2 / 2, cx + s2 / 2, cy + s2 / 2, r=13, fill=(255, 255, 255, 16),
               outline=(LAVENDER[0], LAVENDER[1], LAVENDER[2], 105), width=2.4)
        if b == 1:
            L.p.rr(cx - 3.6, cy - 14, cx + 3.6, cy + 14, r=3.6, fill=(255, 202, 100, 210))
        else:
            L.p.ring(cx, cy, 11, 5.4, fill=(120, 236, 222, 200))
    art.paste(L)

    # toggle switch
    tx0, tx1, ty0, ty1, tr = 400, 800, 478, 650, 86
    tm = art.mask(lambda p: p.rr(tx0, ty0, tx1, ty1, r=tr, fill=255))
    art.glow(600, 564, 260, (22, 190, 180), 68, power=2.2)
    art.shadow(tm, 0, 26, 40, (0, 0, 0), 130)
    art.fill(tm, art.grad([(0, (40, 42, 124)), (0.38, (52, 82, 200)), (0.72, TEAL), (1, (96, 234, 216))], angle=0,
                          span=(tx0, 0, tx1, 0)))
    # inner rim highlight + top gloss
    mo = art.mask(lambda p: (p.rr(tx0, ty0, tx1, ty1, r=tr, fill=255), p.rr(tx0 + 7, ty0 + 7, tx1 - 7, ty1 - 7, r=tr - 7, fill=0)))
    art.fill(mo, (255, 255, 255), 72)
    art.fill(clip_mask(tm, art.mask(lambda p: p.rr(tx0 + 24, ty0 + 16, tx1 - 24, ty0 + 62, r=24, fill=255))), WHITE, 42)
    art.fill(art.mask(lambda p: p.ell(486, 564, 26, 26, fill=255)), (0, 0, 0), 0)
    # "0" glyph on the left side of the track
    art.gshape(lambda p: p.ring(486, 564, 26, 9.5, fill=255), (255, 255, 255), 120)
    art.gshape(lambda p: p.ring(486, 564, 26, 3, fill=255), (12, 130, 130), 70)
    # signal arcs on the right
    for rr0, al, wd in [(32, 190, 6.5), (48, 130, 6)]:
        pts = ellipse_pts(800, 564, rr0, rr0, a0=-48, a1=48, n=24)
        line_path(art, pts, color=AMBER_LIGHT, width=wd, a=al, glow=35, glow_color=AMBER, blur=10)
    # knob
    kx, ky, kr = 708, 564, 68
    art.glow(kx, ky, 140, AMBER_LIGHT, 82, power=2.2)
    art.shadow(art.mask(lambda p: p.disc(kx, ky, kr, fill=255)), 0, 16, 24, (0, 0, 0), 145)
    art.gshape(lambda p: p.disc(kx, ky, kr, fill=255),
               art.grad([(0, (255, 255, 255)), (0.5, (255, 250, 240)), (1, (255, 220, 162))], angle=125,
                        span=(kx - kr, ky - kr, kx + kr, ky + kr)))
    art.gshape(lambda p: p.arc(kx, ky, kr - 15, 200, 252, fill=255, width=8), WHITE, 170)
    art.gshape(lambda p: p.disc(kx, ky, 17, fill=255),
               art.grad([(0, (255, 242, 184)), (0.5, (250, 180, 62)), (1, (226, 134, 22))], angle=125,
                        span=(kx - 17, ky - 17, kx + 17, ky + 17)))
    art.gshape(lambda p: p.disc(kx - 5, ky - 6, 5, fill=255), WHITE, 170)
    ring(art, kx, ky, 40, 2.6, (255, 255, 255), 85)

    # circuit traces
    traces = [
        ([(436, 654), (436, 712), (300, 712), (300, 748)], TEAL_LIGHT, 130, (300, 748)),
        ([(764, 654), (764, 716), (900, 716), (900, 748)], AMBER_LIGHT, 130, (900, 748)),
    ]
    for pts, col, al, node in traces:
        art.draw(lambda p, a=pts: p.line(a, fill=(col[0], col[1], col[2], al), width=4.5))
        art.draw(lambda p, a=node, c=col: (p.disc(a[0], a[1], 7, fill=(c[0], c[1], c[2], 230)),
                                           p.disc(a[0], a[1], 3, fill=(255, 255, 255, 230))))
    for pts in [[(600, 478), (600, 430)], [(600, 430), (548, 430)], [(600, 430), (652, 430)]]:
        art.draw(lambda p, a=pts: p.line(a, fill=(190, 180, 255, 105), width=4))
    for nx, ny in [(548, 430), (652, 430)]:
        art.draw(lambda p, a=(nx, ny): (p.disc(a[0], a[1], 5.5, fill=(190, 180, 255, 200))))

    # faint 0 and 1 at the sides
    art.glow(152, 420, 80, TEAL, 55)
    art.gshape(lambda p: p.ring(152, 420, 30, 10, fill=255), TEAL_LIGHT, 130)
    art.glow(1048, 420, 80, AMBER, 55)
    art.gshape(lambda p: p.rr(1038, 384, 1058, 456, r=10, fill=255), AMBER_LIGHT, 145)

    sparkle(art, 168, 120, 16, AMBER_LIGHT, 242, glow=78, glow_color=AMBER)
    sparkle(art, 1032, 250, 13, TEAL_LIGHT, 232, glow=60, glow_color=TEAL)
    sparkle(art, 1120, 500, 10, LAVENDER, 225, glow=48, glow_color=VIOLET)
    sparkle(art, 140, 640, 11, LAVENDER, 228, glow=52, glow_color=VIOLET)
    sparkle(art, 1044, 700, 10, AMBER_LIGHT, 225, glow=48)
    sparkle(art, 336, 372, 10, TEAL_LIGHT, 222, glow=48, glow_color=TEAL)
    sparkle(art, 852, 366, 10, AMBER_LIGHT, 222, glow=46)
    sparkle(art, 600, 100, 10, LAVENDER, 222, glow=46, glow_color=VIOLET)
    soft_dots(art, [(92, 280, 8, TEAL, 150), (1100, 180, 7, AMBER, 150), (88, 520, 7, LAVENDER, 140),
                    (1020, 620, 7, TEAL, 140), (350, 110, 6, LAVENDER, 140), (870, 110, 6, HONEY, 140),
                    (220, 430, 6, AMBER, 130)])
    return art


# ----------------------------------------------------------------------------
# logic - syllogism: two premise nodes converge onto a conclusion node
# ----------------------------------------------------------------------------
def logic():
    art = Art(seed=506, grain=2.6)
    art.background("light", glows=[
        (120, 130, 440, (188, 172, 255), 60, 2.0),
        (1070, 140, 470, (255, 210, 146), 54, 2.2),
        (1040, 720, 480, (108, 228, 214), 46, 2.2),
        (100, 740, 400, (190, 176, 255), 38, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)
    soft_disc(art, 600, 400, 310, WHITE, 150, blur=34, shadow=(0, 20, 40, (48, 40, 112), 34))
    dashed(art, ellipse_pts(600, 410, 345, 345, n=160), LAVENDER, 3, 7, 11, 150)
    dashed(art, ellipse_pts(600, 390, 330, 232, a0=198, a1=342, n=60), LAVENDER, 3, 7, 11, 140)

    # arrow A -> C
    a_start = (426, 360)
    c_end_l = (514, 464)
    p1 = bez2(a_start, (452, 428), c_end_l, n=50)
    arrow(art, p1, grad=art.grad([(0, (150, 136, 250)), (0.55, (106, 98, 236)), (1, (255, 190, 80))], angle=0, span=(420, 0, 540, 0)),
          width=12, head=36, glow=52, glow_color=VIOLET, shadow=(0, 8, 12, (34, 28, 90), 55))
    # arrow B -> C
    b_start = (782, 348)
    c_end_r = (686, 464)
    p2 = bez2(b_start, (750, 422), c_end_r, n=50)
    arrow(art, p2, grad=art.grad([(0, (110, 234, 218)), (0.5, (36, 184, 180)), (1, (255, 190, 80))], angle=0, span=(675, 0, 790, 0)),
          width=12, head=36, glow=52, glow_color=TEAL, shadow=(0, 8, 12, (20, 60, 70), 55))

    # node A: rounded square with three dots (a set)
    ax, ay = 350, 268
    am = art.mask(lambda p: p.rr(ax - 84, ay - 84, ax + 84, ay + 84, r=48, fill=255))
    art.shadow(am, 0, 20, 32, (40, 30, 100), 72)
    art.glow(ax, ay, 140, VIOLET, 45)
    art.fill(am, art.grad([(0, (176, 166, 255)), (0.45, (112, 98, 238)), (1, (62, 60, 192))], angle=125,
                          span=(ax - 84, ay - 84, ax + 84, ay + 84)))
    art.draw(lambda p: p.rr(ax - 62, ay - 68, ax + 30, ay - 59, r=4.5, fill=(255, 255, 255, 85)))
    art.gshape(lambda p: p.poly([(ax, ay - 44), (ax - 34, ay + 14), (ax + 34, ay + 14)], fill=255), (255, 255, 255), 30)
    for dx_, dy_ in [(0, -27), (-24, 22), (24, 22)]:
        art.gshape(lambda p, a=(ax + dx_, ay + dy_): p.disc(a[0], a[1], 15, fill=255), (255, 250, 238), 242,
                   shadow=(0, 5, 7, (40, 28, 110), 55))
    art.gshape(lambda p: p.disc(ax, ay, 16, fill=255), (255, 250, 238), 0)

    # node B: circle with a triangle
    bx, by, br = 850, 268, 88
    bm = art.mask(lambda p: p.disc(bx, by, br, fill=255))
    art.shadow(bm, 0, 20, 32, (20, 60, 70), 72)
    art.glow(bx, by, 140, TEAL, 45)
    art.fill(bm, art.grad([(0, (150, 248, 232)), (0.45, (38, 200, 182)), (1, (8, 136, 130))], angle=125,
                          span=(bx - br, by - br, bx + br, by + br)))
    art.gshape(lambda p: p.arc(bx, by, 72, 200, 252, fill=255, width=8), WHITE, 95)
    tri_pts = [(bx, by - 36), (bx + 38, by + 26), (bx - 38, by + 26)]
    art.gshape(lambda p: p.poly(tri_pts, fill=255), (255, 255, 255), 34)
    line_path(art, tri_pts + [tri_pts[0]], color=(255, 252, 240), width=9.5, a=240, shadow=(0, 4, 6, (8, 80, 80), 65))
    art.gshape(lambda p: p.disc(bx, by + 6, 5.5, fill=255), (255, 250, 238), 235)

    # node C: rounded hexagon with check mark
    cx0, cy0, hr = 600, 566, 98
    hp = hex_pts(cx0, cy0, hr, rot=0)
    cm = art.mask(lambda p: rounded_poly_mask_fn(hp, 12)(p))
    art.shadow(cm, 0, 22, 34, (40, 30, 100), 80)
    art.glow(cx0, cy0, 170, AMBER, 65)
    art.fill(cm, art.grad([(0, (255, 238, 172)), (0.45, (250, 180, 64)), (1, (224, 130, 22))], angle=125,
                          span=(cx0 - hr, cy0 - hr, cx0 + hr, cy0 + hr)))
    inner = hex_pts(cx0, cy0, hr - 13, rot=0)
    mo = art.mask(lambda p: (rounded_poly_mask_fn(hp, 12)(p), p.poly(inner, fill=0)))
    art.fill(mo, CREAM, 55)
    art.draw(lambda p: p.rr(cx0 - 62, cy0 - 74, cx0 + 10, cy0 - 66, r=4, fill=(255, 255, 255, 95)))
    check_pts = [(cx0 - 34, cy0 + 2), (cx0 - 9, cy0 + 28), (cx0 + 39, cy0 - 28)]
    line_path(art, [(x + 1, y + 6) for x, y in check_pts], color=(140, 80, 10), width=15, a=60, blur=2)
    line_path(art, check_pts, color=(255, 252, 242), width=15, a=250)

    # little satellite nodes / chain
    art.glow(196, 640, 50, VIOLET, 60)
    ring(art, 196, 640, 17, 5, VIOLET, 220)
    art.gshape(lambda p: p.disc(196, 640, 5.5, fill=255), VIOLET, 230)
    ring(art, 248, 662, 11, 4, TEAL, 210)
    art.gshape(lambda p: p.disc(248, 662, 3.5, fill=255), TEAL, 230)
    dashed(art, [(213, 640), (238, 654)], INK_SOFT, 3, 5, 5, 110)
    dp = [(1012, 612), (1040, 640), (1012, 668), (984, 640)]
    art.glow(1012, 640, 65, AMBER, 60)
    art.gshape(lambda p: rounded_poly_mask_fn(dp, 8)(p),
               art.grad([(0, (255, 234, 166)), (1, (238, 150, 30))], angle=125, span=(984, 612, 1040, 668)),
               shadow=(0, 12, 16, (80, 50, 16), 55))
    art.gshape(lambda p: p.disc(1012, 640, 9, fill=255), WHITE, 200)

    sparkle(art, 600, 122, 16, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 244, 468, 12, TEAL_LIGHT, 232, glow=58, glow_color=TEAL)
    sparkle(art, 984, 438, 13, LAVENDER, 235, glow=60, glow_color=VIOLET)
    sparkle(art, 1008, 190, 11, AMBER_LIGHT, 228, glow=52)
    sparkle(art, 152, 318, 10, VIOLET, 225, glow=48)
    sparkle(art, 772, 706, 11, TEAL_LIGHT, 228, glow=52, glow_color=TEAL)
    sparkle(art, 426, 706, 10, AMBER_LIGHT, 225, glow=48)
    sparkle(art, 1102, 330, 9, TEAL_LIGHT, 220, glow=45)
    soft_dots(art, [(152, 112, 8, AMBER, 155), (1066, 104, 7, TEAL, 140), (1106, 560, 7, VIOLET, 140),
                    (330, 716, 7, TEAL, 140), (600, 716, 6, LAVENDER, 140), (104, 720, 7, AMBER, 140),
                    (520, 88, 6, VIOLET, 140)])
    return art


COMPOSITIONS = {
    "balance": balance,
    "supply": supply,
    "memory": memory,
    "focus": focus,
    "binary": binary,
    "logic": logic,
}
