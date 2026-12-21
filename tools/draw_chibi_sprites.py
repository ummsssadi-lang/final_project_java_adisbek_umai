"""Draws full-body chibi pixel sprites of Umi and Donya (side view, facing right)
with an idle frame and a 4-frame walk cycle. Saves one sprite sheet per hero:
5 frames in a row, each FW x FH pixels.

usage: chibi.py outdir
"""
import sys
from PIL import Image, ImageDraw, ImageChops

FW, FH = 40, 76
TOP = 3   # empty rows above the head, so the bun and outline fit


def layer():
    return Image.new("RGBA", (FW, FH), (0, 0, 0, 0))


def mask_of(img):
    return img.split()[3].point(lambda a: 255 if a > 0 else 0)


def shift(m, dx, dy):
    out = Image.new("L", m.size, 0)
    out.paste(m, (dx, dy))
    return out


def fill_mask(m, color):
    out = layer()
    out.paste(Image.new("RGBA", (FW, FH), color), (0, 0), m)
    return out


def band(m, dx, dy):
    """Edge band of a mask: pixels that disappear when the mask moves by (dx, dy)."""
    return ImageChops.subtract(m, shift(m, dx, dy))


def shaded(draw_fn, base, dark, light):
    """Draws a shape with a shadow on the right/back edge and light on the left/top."""
    l = layer()
    draw_fn(ImageDraw.Draw(l), base)
    m = mask_of(l)
    l.alpha_composite(fill_mask(band(m, -2, -1), dark))
    l.alpha_composite(fill_mask(ImageChops.multiply(band(m, 1, 1), m), light))
    return l


def outline(img, color=(36, 24, 34, 255)):
    m = mask_of(img)
    grown = m
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        grown = ImageChops.lighter(grown, shift(m, dx, dy))
    out = fill_mask(ImageChops.subtract(grown, m), color)
    out.alpha_composite(img)
    return out


SKIN = ((255, 224, 200, 255), (236, 186, 160, 255), (255, 238, 222, 255))
BLUSH = (246, 160, 160, 255)

# walk cycle: (front leg dx, back leg dx, body bob, arm swing)
FRAMES = [(0, 0, 0, 0), (3, -3, -1, -2), (0, 0, 0, 0), (-3, 3, -1, 2), (0, 0, 0, 0)]
FRAMES = [FRAMES[0], FRAMES[1], FRAMES[2], FRAMES[3], (1, -1, 0, -1)]


def hero(look, frame):
    fl, bl, bob, arm = frame
    img = layer()
    H, Hd, Hl = look["hair"]
    T, Td, Tl = look["top"]
    P, Pd, Pl = look["pants"]

    def place(l, dy=bob):
        out = layer(); out.alpha_composite(l, (0, dy) if dy >= 0 else (0, 0),
                                           (0, -dy) if dy < 0 else (0, 0))
        return out

    # ---- back leg, back arm (darker, behind the body)
    img.alpha_composite(shaded(lambda d, c: d.rectangle((15 + bl, 47, 19 + bl, 66), fill=c), Pd, Pd, P))
    img.alpha_composite(shaded(lambda d, c: d.rounded_rectangle((13 + bl, 65, 20 + bl, 69), 1, fill=c),
                               (225, 225, 232, 255), (180, 180, 192, 255), (255, 255, 255, 255)))
    # ---- long back hair (behind the body)
    hair_back = shaded(lambda d, c: (d.ellipse((6, 1, 33, 27), fill=c),
                                     d.rounded_rectangle((7, 12, 21, look["hair_len"]), 4, fill=c)),
                       H, Hd, Hl)
    img.alpha_composite(place(hair_back))
    # ---- front leg
    img.alpha_composite(shaded(lambda d, c: d.rectangle((20 + fl, 47, 24 + fl, 66), fill=c), P, Pd, Pl))
    img.alpha_composite(shaded(lambda d, c: d.rounded_rectangle((19 + fl, 65, 27 + fl, 69), 1, fill=c),
                               (244, 244, 248, 255), (190, 190, 200, 255), (255, 255, 255, 255)))
    # ---- torso
    torso = shaded(lambda d, c: d.rounded_rectangle((12, 28, 28, 49), 4, fill=c), T, Td, Tl)
    look["torso_detail"](ImageDraw.Draw(torso))
    img.alpha_composite(place(torso))
    # ---- neck + head
    head = layer(); hd = ImageDraw.Draw(head)
    hd.rectangle((18, 25, 22, 29), fill=SKIN[1])
    face = shaded(lambda d, c: d.ellipse((11, 5, 33, 28), fill=c), SKIN[0], SKIN[1], SKIN[2])
    head.alpha_composite(face)
    hd = ImageDraw.Draw(head)
    # eyes: near eye big, far eye narrow (3/4 view, looking right)
    for x0, w in ((24, 4), (17, 2)):
        hd.rectangle((x0, 15, x0 + w - 1, 19), fill=(54, 34, 34, 255))
        hd.rectangle((x0, 18, x0 + w - 1, 19), fill=(120, 76, 60, 255))
        hd.point((x0, 15), fill=(255, 255, 255, 255))
        hd.line((x0 - 1, 14, x0 + w, 14), fill=(36, 24, 34, 255))     # lashes
    hd.line((23, 12, 28, 12), fill=look["brow"]); hd.line((16, 12, 18, 12), fill=look["brow"])
    hd.point((30, 19), fill=SKIN[1]); hd.point((31, 20), fill=SKIN[1])  # nose
    hd.line((26, 23, 28, 23), fill=(176, 80, 88, 255))                  # mouth
    hd.rectangle((21, 20, 22, 21), fill=BLUSH); hd.rectangle((30, 21, 31, 21), fill=BLUSH)
    # front hair: bangs and the lock in front of the ear
    bangs = shaded(look["bangs"], H, Hd, Hl)
    head.alpha_composite(bangs)
    look["glasses"](ImageDraw.Draw(head))
    img.alpha_composite(place(head))
    # ---- front arm, swinging
    arm_l = shaded(lambda d, c: d.polygon([(18, 31), (22, 31), (23 + arm, 44), (19 + arm, 44)], fill=c),
                   T, Td, Tl)
    ImageDraw.Draw(arm_l).rounded_rectangle((19 + arm, 43, 23 + arm, 47), 1, fill=SKIN[0])
    img.alpha_composite(place(arm_l))
    moved = layer(); moved.alpha_composite(img.crop((0, 0, FW, FH - TOP)), (0, TOP))
    return outline(moved)


def umi_bangs(d, c):
    d.pieslice((7, 1, 34, 24), 180, 360, fill=c)
    d.polygon([(20, 3), (33, 10), (34, 15), (30, 11), (26, 9)], fill=c)   # middle part, sweeps right
    d.polygon([(9, 8), (14, 8), (14, 30), (10, 34)], fill=c)             # lock by the ear


def donya_bangs(d, c):
    d.pieslice((7, 1, 34, 24), 180, 360, fill=c)
    d.polygon([(12, 6), (33, 9), (34, 17), (29, 13), (22, 13), (16, 12)], fill=c)  # side-swept fringe
    d.polygon([(9, 8), (14, 8), (14, 26), (10, 28)], fill=c)
    d.ellipse((8, 0, 16, 7), fill=c)                                            # little bun


def umi_glasses(d):
    g = (210, 214, 222, 255)
    d.rectangle((23, 14, 28, 20), outline=g)
    d.line((16, 15, 19, 15), fill=g); d.line((19, 15, 23, 15), fill=g)


def donya_glasses(d):
    k = (24, 20, 24, 255)
    d.ellipse((22, 13, 29, 21), outline=k, width=1)
    d.rectangle((15, 14, 19, 20), outline=k)
    d.line((19, 16, 22, 16), fill=k)


def cardigan(d):
    d.line((20, 30, 20, 48), fill=(130, 18, 36, 255))
    d.polygon([(18, 28), (22, 28), (20, 33)], fill=(44, 36, 48, 255))
    for y in (36, 42):
        d.point((21, y), fill=(255, 232, 200, 255))


def polo(d):
    d.polygon([(16, 28), (20, 31), (18, 33)], fill=(255, 255, 255, 255), outline=(190, 192, 206, 255))
    d.polygon([(24, 28), (20, 31), (22, 33)], fill=(255, 255, 255, 255), outline=(190, 192, 206, 255))
    d.line((20, 32, 20, 37), fill=(190, 192, 206, 255))


UMI = dict(hair=((30, 26, 34, 255), (16, 12, 20, 255), (74, 66, 86, 255)), hair_len=50,
           top=((204, 36, 54, 255), (142, 20, 40, 255), (236, 88, 96, 255)),
           pants=((60, 62, 80, 255), (40, 40, 56, 255), (84, 88, 110, 255)),
           brow=(40, 28, 32, 255), bangs=umi_bangs, glasses=umi_glasses, torso_detail=cardigan)
DONYA = dict(hair=((58, 38, 32, 255), (34, 22, 20, 255), (110, 78, 62, 255)), hair_len=33,
             top=((244, 244, 248, 255), (196, 198, 214, 255), (255, 255, 255, 255)),
             pants=((34, 32, 40, 255), (20, 18, 26, 255), (56, 54, 66, 255)),
             brow=(52, 34, 30, 255), bangs=donya_bangs, glasses=donya_glasses, torso_detail=polo)


def sheet(look):
    s = Image.new("RGBA", (FW * len(FRAMES), FH), (0, 0, 0, 0))
    for i, f in enumerate(FRAMES):
        s.alpha_composite(hero(look, f), (i * FW, 0))
    return s


if __name__ == "__main__":
    out = sys.argv[1]
    sheet(UMI).save(f"{out}/umi_walk.png")
    sheet(DONYA).save(f"{out}/donya_walk.png")
    prev = Image.new("RGBA", (FW * 5, FH * 2 + 4), (30, 40, 70, 255))
    prev.alpha_composite(Image.open(f"{out}/umi_walk.png"), (0, 0))
    prev.alpha_composite(Image.open(f"{out}/donya_walk.png"), (0, FH + 4))
    prev.resize((prev.width * 5, prev.height * 5), Image.NEAREST).save(f"{out}/chibi_preview.png")
