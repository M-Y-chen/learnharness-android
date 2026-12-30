"""Physics illustrations: force, wave."""

from __future__ import annotations

import math

from artkit import *
from helpers import *


# ----------------------------------------------------------------------------
# force - a mass on the ground with a free-body set of arrows + motion trail
# ----------------------------------------------------------------------------
def force():
    art = Art(seed=201, grain=2.6)
    art.background("light", glows=[
        (120, 90, 430, (188, 172, 255), 62, 2.0),
        (1080, 160, 470, (255, 206, 138), 60, 2.2),
        (130, 730, 430, (112, 228, 214), 44, 2.2),
        (1030, 720, 440, (150, 134, 246), 40, 2.2),
    ])
    dot_grid(art, 46, 46, 1154, 754, 52, 2.0, INK, 15)

    soft_disc(art, 600, 420, 300, WHITE, 88, blur=46)
    dashed(art, ellipse_pts(600, 410, 344, 344, n=160), LAVENDER, 3, 7, 11, 150)

    # motion trail ghosts (behind the block)
    for i, (x0, y0, x1, y1, al) in enumerate([
        (362, 424, 444, 578, 44), (332, 438, 398, 566, 30), (306, 450, 362, 556, 18),
    ]):
        art.draw(lambda p, a=(x0, y0, x1, y1, al): p.rr(*a[:4], r=24, fill=(104, 108, 240, a[4])))

    # ground
    gm = art.mask(lambda p: p.rr(150, 588, 1050, 612, r=12, fill=255))
    art.shadow(gm, 0, 10, 14, SHADOW, 55)
    art.fill(gm, art.grad([(0, (58, 62, 168)), (0.5, INDIGO), (1, VIOLET)], angle=0, span=(150, 0, 1050, 0)))
    art.draw(lambda p: p.rr(176, 592, 1024, 597, r=3, fill=(255, 255, 255, 70)))
    art.glow(600, 588, 255, (22, 16, 54), 95, ry=20, power=2.4)

    # block: top face + front face
    top = art.mask(lambda p: p.rr(478, 382, 722, 434, r=24, fill=255))
    art.shadow(top, 0, 10, 14, SHADOW, 45)
    art.fill(top, art.grad([(0, (226, 218, 255)), (0.5, (158, 144, 250)), (1, (118, 102, 240))], angle=90,
                           span=(478, 382, 722, 434)))
    front = art.mask(lambda p: p.rr(478, 410, 722, 591, r=28, fill=255))
    art.shadow(front, 0, 16, 24, SHADOW, 72)
    art.fill(front, art.grad([(0, (108, 112, 248)), (0.45, (76, 84, 214)), (1, (44, 46, 146))], angle=112,
                             span=(478, 410, 722, 591)))
    art.draw(lambda p: p.rr(486, 417, 714, 424, r=3.5, fill=(255, 255, 255, 80)))
    art.draw(lambda p: p.ell(528, 448, 36, 9, fill=(255, 255, 255, 70), rot=-8))
    # emblem on the block
    art.gshape(lambda p: p.ring(600, 506, 32, 9, fill=255), (255, 255, 255), 125)
    art.gshape(lambda p: p.disc(600, 506, 11, fill=255), (255, 255, 255), 140)
    art.gshape(lambda p: p.ring(600, 506, 32, 2.5, fill=255), (36, 31, 77), 45)

    # arrows: up (normal), right (push), down (weight), left (friction)
    arrow(art, [(600, 378), (600, 150)], grad=art.grad([(0, (140, 244, 230)), (1, TEAL)], angle=90, span=(0, 150, 0, 378)),
          width=22, head=58, glow=75, glow_color=TEAL, shadow=(0, 10, 14, (18, 50, 60), 55))
    arrow(art, [(744, 486), (1014, 486)], grad=art.grad([(0, (255, 234, 170)), (0.45, (255, 194, 84)), (1, (232, 148, 28))],
                                                        angle=0, span=(744, 0, 1014, 0)),
          width=25, head=64, glow=85, glow_color=AMBER, shadow=(0, 12, 16, (80, 50, 10), 55))
    arrow(art, [(600, 602), (600, 740)], grad=art.grad([(0, (255, 164, 150)), (1, (226, 86, 96))], angle=90, span=(0, 602, 0, 740)),
          width=21, head=54, glow=60, glow_color=CORAL, shadow=(0, 10, 14, (70, 25, 35), 60))
    arrow(art, [(456, 522), (248, 522)], grad=art.grad([(0, (190, 170, 255)), (1, (118, 96, 236))], angle=0, span=(248, 0, 456, 0)),
          width=19, head=50, glow=60, glow_color=VIOLET, shadow=(0, 10, 14, (40, 28, 90), 55))

    # small speed dashes behind the push arrow
    for i, (y, x0, x1, al) in enumerate([(452, 760, 812, 95), (452, 842, 930, 95), (524, 760, 880, 80), (524, 910, 962, 80)]):
        art.gshape(lambda p, a=(x0, y, x1, y): p.line([(a[0], a[1]), (a[2], a[3])], 255, 7), AMBER_LIGHT, al)

    # floating accents
    art.gshape(lambda p: p.disc(178, 160, 28, fill=255),
               art.grad([(0, (255, 228, 156)), (1, (243, 160, 36))], angle=120, span=(150, 132, 206, 188)),
               shadow=(0, 12, 14, (60, 40, 20), 50))
    art.gshape(lambda p: p.disc(170, 152, 8, fill=255), WHITE, 150)
    art.gshape(lambda p: p.rr(986, 636, 1046, 696, r=18, fill=255),
               art.grad([(0, (130, 236, 222)), (1, (16, 168, 154))], angle=120, span=(986, 636, 1046, 696)),
               shadow=(0, 14, 16, (40, 32, 100), 55))
    art.gshape(lambda p: p.disc(1016, 666, 9, fill=255), CREAM, 235)

    sparkle(art, 862, 292, 17, AMBER_LIGHT, 245, glow=80, glow_color=AMBER)
    sparkle(art, 352, 208, 13, LAVENDER, 235, glow=65, glow_color=VIOLET)
    sparkle(art, 962, 166, 11, TEAL_LIGHT, 235, glow=60, glow_color=TEAL)
    sparkle(art, 252, 384, 10, AMBER_LIGHT, 225, glow=50)
    sparkle(art, 1088, 372, 9, VIOLET, 225, glow=45)
    sparkle(art, 106, 628, 10, TEAL_LIGHT, 225, glow=50)
    soft_dots(art, [(300, 128, 8, AMBER, 155), (880, 700, 7, TEAL, 140), (90, 330, 6, VIOLET, 130),
                    (700, 128, 6, TEAL, 140), (1080, 520, 7, AMBER, 150), (86, 460, 5, AMBER, 140)])
    return art


# ----------------------------------------------------------------------------
# wave - glowing superimposed sine waves, ripples, bar magnet and field loops
# ----------------------------------------------------------------------------
def _sine(x0, x1, base, amp, freq, phase, n=260):
    return [(x0 + (x1 - x0) * i / n, base + amp * math.sin(2 * math.pi * freq * (i / n) + phase)) for i in range(n + 1)]


def wave():
    art = Art(seed=202, grain=2.8)
    art.background("dark", glows=[
        (200, 150, 500, (104, 84, 240), 66, 2.2),
        (1000, 640, 520, (18, 168, 168), 46, 2.2),
        (860, 150, 380, (255, 168, 70), 30, 2.2),
        (620, 470, 380, (92, 72, 226), 36, 2.2),
    ])
    starfield(art, 60, seed=5, colors=(WHITE, TEAL_LIGHT, LAVENDER, HONEY), rmin=1.0, rmax=2.7, amin=35, amax=150,
              avoid=[(600, 320, 300), (840, 165, 200), (250, 170, 130)])

    # ripples (behind the waves)
    for r, w, col, al in [(78, 7, TEAL_LIGHT, 190), (136, 6, TEAL, 140), (198, 5, LAVENDER, 110),
                          (262, 4.5, VIOLET, 85), (328, 3.5, LAVENDER, 58)]:
        ring(art, 600, 322, r, w, col, al)
    art.glow(600, 322, 210, (140, 230, 230), 52, power=2.2)
    art.gshape(lambda p: p.disc(600, 322, 24, fill=255),
               art.grad([(0, (255, 250, 232)), (1, (255, 206, 120))], angle=120, span=(576, 298, 624, 346)),
               shadow=(0, 8, 16, (0, 0, 0), 90))
    ring(art, 600, 322, 44, 3, AMBER_LIGHT, 120)

    # bar magnet with field loops (top-right)
    cxm, cym = 846, 160
    for rx, ry, al, w in [(148, 58, 100, 3.6), (208, 88, 72, 3.2), (268, 118, 48, 2.8)]:
        pts = ellipse_pts(cxm, cym, rx, ry, rot=-10, n=160)
        line_path(art, pts + [pts[0]], color=LAVENDER, width=w, a=al)
    art.glow(786, 166, 130, AMBER, 62)
    art.glow(906, 166, 130, TEAL, 66)
    L = Layer(art)
    p = L.p
    amber = (255, 202, 104, 255)
    teal = (90, 226, 212, 255)
    p.poly([(770, 134), (842, 134), (842, 192), (770, 192)], fill=amber)
    p.disc(770, 163, 29, fill=amber)
    p.poly([(842, 134), (916, 134), (916, 192), (842, 192)], fill=teal)
    p.disc(916, 163, 29, fill=teal)
    p.rr(756, 141, 930, 151, r=5, fill=(255, 255, 255, 62))
    p.rr(770, 180, 930, 185, r=2.5, fill=(15, 12, 45, 55))
    p.rr(836, 134, 848, 192, r=3, fill=(15, 12, 45, 60))
    art.paste(L, shadow=(0, 16, 22, (0, 0, 0), 110), rotate=-10, center=(cxm, cym))

    # small waveform bars (top-left)
    bars = [(190, 44), (226, 78), (262, 118), (298, 82), (334, 50)]
    for i, (bx, bh) in enumerate(bars):
        col = [(0, (160, 244, 232)), (1, (18, 170, 166))] if i != 2 else [(0, (255, 234, 170)), (1, (240, 152, 28))]
        m = art.mask(lambda p, bb=(bx, bh): p.rr(bb[0] - 10, 170 - bb[1] / 2, bb[0] + 10, 170 + bb[1] / 2, r=10, fill=255))
        art.glow_mask(m, col[1][1], 60, blur=12)
        art.fill(m, art.grad(col, angle=90, span=(0, 170 - bh / 2, 0, 170 + bh / 2)))

    # waves
    wv = _sine(96, 1104, 440, 38, 2.4, 1.1)
    line_path(art, wv, color=(170, 158, 255), width=7, a=105)
    wt = _sine(96, 1104, 500, 64, 1.6, math.pi)
    line_path(art, wt, color=TEAL_LIGHT, width=9, a=170, glow=45, glow_color=TEAL, blur=16)
    wa = _sine(96, 1104, 520, 85, 1.6, 0.0)
    arrow(art, wa, grad=art.grad([(0, (255, 236, 176)), (0.5, (255, 190, 76)), (1, (246, 156, 30))], angle=0, span=(96, 0, 1104, 0)),
          width=15, head=44, glow=95, glow_color=AMBER, shadow=(0, 8, 14, (0, 0, 0), 110))
    # crest sparks
    for xc, yc in [(253.5, 435.0), (883.5, 435.0)]:
        art.glow(xc, yc, 46, AMBER_LIGHT, 110, power=2.2)
        art.gshape(lambda p: p.disc(xc, yc, 8, fill=255), (255, 250, 236), 240)
        ring(art, xc, yc, 20, 2.5, AMBER_LIGHT, 130)
    # trough markers
    for xc, yc in [(568.5, 605.0)]:
        art.glow(xc, yc, 40, TEAL_LIGHT, 70, power=2.2)
        art.gshape(lambda p: p.disc(xc, yc, 6, fill=255), (200, 250, 244), 230)

    # sparkles + dots
    sparkle(art, 248, 286, 15, AMBER_LIGHT, 240, glow=80, glow_color=AMBER)
    sparkle(art, 1004, 330, 13, TEAL_LIGHT, 235, glow=70, glow_color=TEAL)
    sparkle(art, 932, 706, 11, LAVENDER, 230, glow=60, glow_color=VIOLET)
    sparkle(art, 448, 708, 10, AMBER_LIGHT, 225, glow=50)
    sparkle(art, 112, 536, 10, LAVENDER, 225, glow=50, glow_color=VIOLET)
    sparkle(art, 684, 236, 9, TEAL_LIGHT, 220, glow=50, glow_color=TEAL)
    soft_dots(art, [(150, 704, 8, AMBER, 160), (1048, 470, 7, TEAL, 160), (96, 300, 7, LAVENDER, 140),
                    (742, 716, 6, TEAL, 140), (1070, 590, 6, AMBER, 150), (430, 250, 6, LAVENDER, 130),
                    (1000, 120, 7, AMBER_LIGHT, 140)])
    return art


COMPOSITIONS = {
    "force": force,
    "wave": wave,
}
