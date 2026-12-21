"""Draws the two night streets of the walk (side view, 480 x 180 pixels, scaled
up 3x in the game). They are different places in real life, so they are two
separate pictures, connected by a bus stop:

  street_lyceum.png - the lyceum "Aichurek" and the dorm next to it
  street_mall.png   - the square in front of Asia Mall

Also writes the x-positions of the doors and bus stops to doors.txt.
usage: draw_street.py fontfile outdir
"""
import random
import sys

from PIL import Image, ImageDraw, ImageFilter, ImageFont

W, H = 480, 180
GROUND = 150          # y of the sidewalk where the heroes stand
font = ImageFont.truetype(sys.argv[1], 8)
out = sys.argv[2]
rnd = random.Random(21)
img = d = None
doors = {}


def begin():
    """New empty picture with the night sky and the far-away city."""
    global img, d
    img = Image.new("RGBA", (W, H))
    d = ImageDraw.Draw(img)
    # ---- sky: vertical gradient in 6 bands (pixel-art style, no smooth gradient)
    sky = [(16, 18, 44), (20, 24, 56), (26, 32, 70), (32, 42, 86), (40, 52, 100), (48, 62, 112)]
    for i, c in enumerate(sky):
        d.rectangle((0, i * 18, W, i * 18 + 18), fill=c)
    for _ in range(70):
        x, y = rnd.randrange(W), rnd.randrange(80)
        d.point((x, y), fill=(220, 226, 255) if rnd.random() < .5 else (150, 160, 210))
    d.ellipse((410, 14, 426, 30), fill=(250, 244, 214)); d.ellipse((415, 13, 430, 28), fill=sky[0])  # moon

    # ---- distant city silhouettes with small lit windows
    x = 0
    while x < W:
        w, h = rnd.randint(18, 40), rnd.randint(40, 90)
        d.rectangle((x, GROUND - h, x + w, GROUND), fill=(38, 44, 78))
        for wy in range(GROUND - h + 4, GROUND - 6, 6):
            for wx in range(x + 3, x + w - 3, 5):
                if rnd.random() < .3:
                    d.rectangle((wx, wy, wx + 1, wy + 2), fill=(250, 200, 110))
                elif rnd.random() < .5:
                    d.rectangle((wx, wy, wx + 1, wy + 2), fill=(56, 64, 104))
        x += w + rnd.randint(0, 6)



def windows(x0, y0, x1, y1, cols, rows, lit=0.55, ww=6, wh=8):
    """A grid of windows; most of them glow warm yellow."""
    sx = (x1 - x0 - cols * ww) // (cols + 1)
    sy = (y1 - y0 - rows * wh) // (rows + 1)
    for r in range(rows):
        for c in range(cols):
            wx = x0 + sx + c * (ww + sx)
            wy = y0 + sy + r * (wh + sy)
            on = rnd.random() < lit
            d.rectangle((wx - 1, wy - 1, wx + ww, wy + wh), fill=(52, 40, 44))
            d.rectangle((wx, wy, wx + ww - 1, wy + wh - 1), fill=(255, 196, 92) if on else (44, 56, 92))
            if on:
                d.rectangle((wx, wy, wx + ww - 1, wy + 1), fill=(255, 232, 160))
                d.line((wx + ww // 2, wy, wx + ww // 2, wy + wh - 1), fill=(214, 140, 60))
            d.line((wx - 1, wy + wh, wx + ww, wy + wh), fill=(160, 150, 150))   # sill


def building(x0, x1, top, wall, wall_dark, roof):
    d.rectangle((x0, top, x1, GROUND), fill=wall)
    d.rectangle((x1 - 4, top, x1, GROUND), fill=wall_dark)            # shadow side
    d.rectangle((x0 - 2, top - 4, x1 + 2, top), fill=roof)
    d.line((x0 - 2, top - 4, x1 + 2, top - 4), fill=(240, 244, 255))  # snow on the roof


def sign(text, cx, y, bg, fg=(255, 236, 200)):
    tw = d.textlength(text, font=font)
    d.rectangle((cx - tw / 2 - 4, y - 2, cx + tw / 2 + 3, y + 9), fill=bg, outline=(255, 214, 140))
    d.text((cx - tw / 2, y), text, font=font, fill=fg)


def door(cx, color=(255, 210, 120)):
    d.rectangle((cx - 7, GROUND - 18, cx + 7, GROUND), fill=(60, 40, 36))
    d.rectangle((cx - 5, GROUND - 16, cx + 5, GROUND), fill=color)
    d.line((cx, GROUND - 16, cx, GROUND), fill=(200, 140, 70))



def lamps(xs):
    # ---- street lamps with a warm cone of light
    glow = Image.new("RGBA", (W, H))
    gd = ImageDraw.Draw(glow)
    for lx in xs:
        d.rectangle((lx, 100, lx + 1, GROUND), fill=(40, 40, 52))
        d.line((lx, 100, lx + 6, 100), fill=(40, 40, 52))
        d.rectangle((lx + 5, 101, lx + 8, 103), fill=(255, 236, 170))
        gd.polygon([(lx + 4, 104), (lx + 9, 104), (lx + 22, GROUND + 6), (lx - 9, GROUND + 6)],
                   fill=(255, 200, 110, 60))
        gd.ellipse((lx - 2, 94, lx + 15, 110), fill=(255, 220, 140, 90))
    glow = glow.filter(ImageFilter.BoxBlur(2))
    # keep the glow "pixel" by snapping its alpha to 3 levels
    a = glow.split()[3].point(lambda v: 0 if v < 15 else 40 if v < 45 else 80)
    glow.putalpha(a)
    img.alpha_composite(glow)



def ground_road():
    # ---- ground: sidewalk with snow, road
    d.rectangle((0, GROUND, W, GROUND + 8), fill=(220, 226, 240))
    d.line((0, GROUND, W, GROUND), fill=(255, 255, 255))
    for _ in range(60):
        x = rnd.randrange(W)
        d.line((x, GROUND + rnd.randint(2, 7), x + rnd.randint(2, 6), GROUND + rnd.randint(2, 7)),
               fill=(190, 198, 220))
    d.rectangle((0, GROUND + 9, W, H), fill=(52, 54, 72))
    for x in range(0, W, 24):
        d.rectangle((x, 168, x + 11, 169), fill=(200, 196, 170))



def bus_stop(x, where):
    """A small bus stop shelter; standing here and pressing E takes the bus."""
    d.rectangle((x - 16, 112, x + 16, 115), fill=(60, 140, 150))             # roof
    d.rectangle((x - 15, 115, x - 14, GROUND), fill=(70, 74, 90))
    d.rectangle((x + 14, 115, x + 15, GROUND), fill=(70, 74, 90))
    d.rectangle((x - 13, 117, x + 13, 138), fill=(150, 200, 220))            # glass
    d.rectangle((x - 12, 136, x + 12, 139), fill=(110, 80, 60))              # bench
    d.rectangle((x + 20, 96, x + 21, GROUND), fill=(70, 74, 90))             # sign pole
    d.ellipse((x + 15, 90, x + 27, 102), fill=(250, 250, 250), outline=(40, 120, 200))
    d.text((x + 18, 92), "A", font=font, fill=(40, 120, 200))
    sign(where, x, 80, (40, 120, 200))


def poplars(xs):
    for tx in xs:
        d.polygon([(tx, 70), (tx - 6, 120), (tx, 140), (tx + 6, 120)], fill=(46, 40, 54))
        d.line((tx, 100, tx, GROUND), fill=(214, 214, 220))
        d.line((tx - 3, 96, tx + 3, 90), fill=(240, 244, 255))               # snow on branches


def finish(name):
    img.convert("RGB").save(f"{out}/{name}.png")


# ================= street 1: lyceum and dorm
begin()
# ---- 1. Lyceum "Aichurek": white walls with red sections, crimson pitched roof
ROOF, ROOF_D, RED = (176, 34, 74), (130, 22, 54), (184, 42, 46)
WHITE, WHITE_D = (236, 232, 228), (196, 190, 190)
d.rectangle((14, 64, 160, GROUND), fill=WHITE)
d.rectangle((156, 64, 160, GROUND), fill=WHITE_D)
for x0, x1 in ((40, 58), (112, 128)):                      # red wall sections
    d.rectangle((x0, 64, x1, GROUND), fill=RED)
d.rectangle((14, GROUND - 4, 160, GROUND), fill=RED)       # red base
d.polygon([(8, 64), (166, 64), (150, 44), (24, 44)], fill=ROOF)
d.polygon([(8, 64), (166, 64), (162, 60), (12, 60)], fill=ROOF_D)
d.line((24, 44, 150, 44), fill=(240, 244, 255))            # snow on the ridge
for dx in (40, 80, 120):                                   # small dormer windows in the roof
    d.polygon([(dx, 56), (dx + 10, 56), (dx + 5, 49)], fill=ROOF_D)
    d.rectangle((dx + 3, 52, dx + 7, 56), fill=(255, 196, 92))
windows(14, 66, 160, 144, 10, 4, lit=.5, ww=5, wh=7)
d.rectangle((123, 70, 158, 91), fill=WHITE, outline=RED)   # sign plate
d.text((125, 72), "AICH", font=font, fill=RED)
d.text((125, 81), "UREK", font=font, fill=RED)
d.polygon([(72, 128), (98, 128), (102, 133), (68, 133)], fill=(150, 28, 40))   # red canopy
sign("ЛИЦЕЙ", 85, 33, (150, 28, 40))
door(85); doors["LYCEUM"] = 85

# ---- 2. Dorm (behind the lyceum in real life): light walls, crimson roof
d.rectangle((182, 44, 278, GROUND), fill=(228, 222, 220))
d.rectangle((274, 44, 278, GROUND), fill=(190, 182, 184))
d.rectangle((182, GROUND - 4, 278, GROUND), fill=RED)
d.rectangle((182, 44, 196, GROUND), fill=RED)              # red corner section
d.polygon([(176, 44), (284, 44), (270, 28), (190, 28)], fill=ROOF)
d.polygon([(176, 44), (284, 44), (281, 41), (179, 41)], fill=ROOF_D)
d.line((190, 28, 270, 28), fill=(240, 244, 255))
windows(196, 48, 276, 132, 5, 6, lit=.65, ww=6, wh=7)
sign("ОБЩАГА", 230, 15, (60, 56, 110))
door(230); doors["DORM"] = 230


poplars((170, 296, 330, 364))
lamps((8, 165, 300, 470))
bus_stop(420, "-> АЗИЯ МОЛЛ"); doors["LYCEUM_BUS"] = 420
ground_road()
finish("street_lyceum")

# ================= street 2: the square in front of Asia Mall
begin()
# ---- 3. Asia Mall: wide white facade with a teal pattern and a big colorful mural
d.rectangle((306, 58, 466, GROUND), fill=(236, 240, 244))
d.rectangle((462, 58, 466, GROUND), fill=(196, 204, 212))
for x in range(306, 466, 8):                                     # teal geometric pattern
    for y in range(62, 128, 8):
        if (x // 8 + y // 8) % 2 == 0:
            d.polygon([(x, y + 4), (x + 4, y), (x + 8, y + 4), (x + 4, y + 8)], fill=(60, 170, 170))
# mural in the middle: sun, red and blue waves, mountains
d.rectangle((336, 66, 436, 124), fill=(250, 200, 80))
d.ellipse((346, 70, 370, 94), fill=(250, 130, 40))
d.polygon([(336, 124), (336, 96), (372, 80), (396, 100), (436, 76), (436, 124)], fill=(220, 50, 60))
d.polygon([(336, 124), (360, 104), (390, 116), (420, 98), (436, 106), (436, 124)], fill=(40, 120, 200))
d.polygon([(380, 66), (400, 66), (408, 90), (372, 90)], fill=(170, 30, 50))          # figure with a red hat
d.ellipse((382, 74, 398, 92), fill=(250, 214, 180))
d.rectangle((376, 92, 404, 124), fill=(240, 240, 240))
# white zigzag roof line, like the mountains on the real facade
d.polygon([(306, 58), (330, 46), (352, 58), (386, 40), (420, 58), (444, 48), (466, 58)], fill=(244, 246, 250))
d.line((306, 58, 466, 58), fill=(200, 206, 214))
d.rectangle((316, 128, 456, 136), fill=(60, 70, 90))                               # shop windows
for x in range(320, 456, 14):
    d.rectangle((x, 129, x + 9, 135), fill=(255, 214, 150))
sign("АЗИЯ МОЛЛ", 386, 30, (40, 140, 150))
door(386, (190, 230, 255)); doors["MALL"] = 386

# the square: little fir trees in pots and a bench
for fx in (140, 190, 240, 290):
    d.rectangle((fx - 4, GROUND - 6, fx + 4, GROUND), fill=(120, 80, 60))
    d.polygon([(fx, GROUND - 26), (fx - 7, GROUND - 6), (fx + 7, GROUND - 6)], fill=(40, 100, 70))
    d.line((fx - 3, GROUND - 16, fx + 2, GROUND - 19), fill=(240, 244, 255))
d.rectangle((206, GROUND - 10, 226, GROUND - 8), fill=(110, 80, 60))
d.rectangle((208, GROUND - 8, 209, GROUND), fill=(70, 74, 90)); d.rectangle((223, GROUND - 8, 224, GROUND), fill=(70, 74, 90))
lamps((100, 165, 300, 472))
bus_stop(60, "-> ЛИЦЕЙ"); doors["MALL_BUS"] = 60
ground_road()
# stone square instead of a road in front of the mall
d.rectangle((0, GROUND + 9, W, H), fill=(110, 100, 104))
for x in range(0, W, 16):
    for y in range(GROUND + 9, H, 8):
        d.rectangle((x + (y // 8 % 2) * 8, y, x + (y // 8 % 2) * 8 + 14, y + 6), fill=(126, 116, 120))
finish("street_mall")

with open(f"{out}/doors.txt", "w") as f:
    for k, v in doors.items():
        f.write(f"{k}={v}\n")
