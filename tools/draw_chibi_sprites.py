"""Draws full-body pixel sprites of Umi and Donya (side view, facing right)
with a standing frame and a 4-frame walk cycle, based on our mirror photo:

  Umi   - taller, long dark hair, white oversized shirt, dark wide jeans
  Donya - shoulder-length dark hair, black round glasses, cream tank top,
          a thin necklace, light grey wide pants

Saves one sprite sheet per hero: 5 frames in a row, each FW x FH pixels.
usage: draw_chibi_sprites.py outdir
"""
import sys

from PIL import Image, ImageChops, ImageDraw

FW, FH = 56, 100
FEET = 97                       # y of the soles inside a frame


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
    """Pixels of the mask that vanish when it moves by (dx, dy): an edge band."""
    return ImageChops.subtract(m, shift(m, dx, dy))


def part(draw, colors, dark_w=2, light=True):
    """One body part with soft shading: light comes from the front-top (right, up)."""
    base, dark, lite = colors
    l = layer()
    draw(ImageDraw.Draw(l), base)
    m = mask_of(l)
    l.alpha_composite(fill_mask(band(m, dark_w, 0), dark))          # back side in shadow
    l.alpha_composite(fill_mask(band(m, 0, -1), dark))              # underside
    if light:
        l.alpha_composite(fill_mask(ImageChops.multiply(band(m, -1, 1), m), lite))
    return l


def outline(img, color=(42, 26, 36, 255)):
    m = mask_of(img)
    grown = m
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        grown = ImageChops.lighter(grown, shift(m, dx, dy))
    out = fill_mask(ImageChops.subtract(grown, m), color)
    out.alpha_composite(img)
    return out


SKIN = ((255, 223, 198, 255), (234, 180, 152, 255), (255, 238, 224, 255))
BLUSH = (247, 156, 156, 255)
SHOE = ((246, 246, 250, 255), (196, 196, 210, 255), (255, 255, 255, 255))

# walk cycle: (front foot dx, back foot dx, body bob, arm swing)
FRAMES = [(0, 0, 0, 0), (4, -4, -1, -2), (0, 0, 0, 0), (-4, 4, -1, 2), (1, -1, 0, -1)]


def paste_y(dst, src, dy):
    """Pastes src onto dst moved down by dy pixels (dy may be negative)."""
    if dy >= 0:
        dst.alpha_composite(src.crop((0, 0, FW, FH - dy)), (0, dy))
    else:
        dst.alpha_composite(src.crop((0, -dy, FW, FH)), (0, 0))


def skirt_legs(img, look, fl, bl, hip):
    """School uniform: thin legs in dark tights, black shoes, a plaid skirt over the hips."""
    tights = ((48, 44, 60, 255), (30, 28, 40, 255), (70, 66, 86, 255))
    shoes = ((34, 30, 36, 255), (20, 18, 22, 255), (70, 66, 74, 255))
    for front, dx in ((False, bl), (True, fl)):
        x0 = 28 if front else 22
        img.alpha_composite(part(lambda d, c: d.polygon([(x0, hip + 10), (x0 + 5, hip + 10), (x0 + 5 + dx, FEET - 3),
                                                         (x0 + dx, FEET - 3)], fill=c), tights))
        img.alpha_composite(part(lambda d, c: d.rounded_rectangle((x0 - 1 + dx, FEET - 4, x0 + 8 + dx, FEET), 2,
                                                                  fill=c), shoes))
    base, dark, red = (150, 148, 160, 255), (100, 98, 112, 255), (180, 50, 60, 255)
    sk = part(lambda d, c: d.polygon([(17, hip - 2), (39, hip - 2), (42, hip + 16), (14, hip + 16)], fill=c),
              (base, dark, (190, 188, 198, 255)))
    d = ImageDraw.Draw(sk)
    for x in range(16, 42, 6):                       # plaid: vertical and horizontal lines
        d.line((x, hip - 1, x - 1, hip + 15), fill=dark)
    for y in (hip + 3, hip + 9):
        d.line((15, y, 41, y), fill=red)
    for x in range(18, 40, 6):
        d.line((x, hip + 2, x, hip + 14), fill=(170, 168, 178, 255))
    img.alpha_composite(sk)


def legs(img, look, fl, bl, hip):
    """Wide trousers: each leg widens towards the floor and swings at the bottom."""
    if look.get("skirt"):
        skirt_legs(img, look, fl, bl, hip)
        return
    P = look["pants"]
    for front, dx in ((False, bl), (True, fl)):
        x0 = 27 if front else 20
        colors = P if front else (P[1], P[1], P[0])
        leg = part(lambda d, c: d.polygon([(x0, hip), (x0 + 9, hip), (x0 + 11 + dx, FEET - 3),
                                           (x0 - 3 + dx, FEET - 3)], fill=c), colors)
        ld = ImageDraw.Draw(leg)
        ld.line((x0 + 4, hip + 4, x0 + 4 + dx // 2, FEET - 4), fill=look["pants_seam"])   # crease
        img.alpha_composite(leg)
        shoe = part(lambda d, c: d.rounded_rectangle((x0 - 2 + dx, FEET - 4, x0 + 11 + dx, FEET), 2,
                                                     fill=c), SHOE)
        img.alpha_composite(shoe)


def head(look):
    """Head in a 3/4 front view: both eyes visible, turned a little to the right."""
    h = layer()
    H = look["hair"]
    ImageDraw.Draw(h).rectangle((24, 31, 31, 38), fill=SKIN[1])                    # neck
    h.alpha_composite(part(lambda d, c: (d.ellipse((14, 6, 42, 33), fill=c),
                                         d.polygon([(19, 26), (37, 26), (30, 36), (26, 36)], fill=c)),
                           SKIN))
    d = ImageDraw.Draw(h)
    # eyes: dark top with lashes, warm brown bottom, a white shine
    for x0 in (20, 31):
        d.line((x0 - 1, 18, x0 + 4, 18), fill=(36, 22, 30, 255))
        d.point((x0 + 4 if x0 > 25 else x0 - 1, 17), fill=(36, 22, 30, 255))   # outer lash
        d.rectangle((x0, 19, x0 + 3, 24), fill=(66, 38, 34, 255))
        d.rectangle((x0, 22, x0 + 3, 24), fill=(132, 82, 62, 255))
        d.rectangle((x0, 19, x0 + 1, 20), fill=(255, 255, 255, 255))
        d.point((x0 + 3, 23), fill=(255, 236, 220, 255))
    d.line((19, 15, 24, 15), fill=look["brow"]); d.line((31, 15, 36, 15), fill=look["brow"])
    d.point((28, 26), fill=SKIN[1]); d.point((29, 27), fill=(214, 150, 126, 255))    # nose
    d.rectangle((17, 27, 19, 28), fill=BLUSH); d.rectangle((36, 27, 38, 28), fill=BLUSH)
    look["mouth"](d)
    front = part(look["bangs"], H, dark_w=2)
    fd = ImageDraw.Draw(front)
    for (x, y, l) in look["shine"]:
        fd.line((x, y, x + l, y - 1), fill=H[2])
    h.alpha_composite(front)
    look["glasses"](ImageDraw.Draw(h))
    return h


def hero(look, frame):
    fl, bl, bob, arm = frame
    oy = look["shorter"]                    # Donya is a bit shorter: her upper body sits lower
    hip = 64 + oy
    img = layer()
    H = look["hair"]

    # 1. hair that hangs behind the body
    upper = layer()
    upper.alpha_composite(part(look["back_hair"], (H[1], H[1], H[0])))
    paste_y(img, upper, oy + bob)
    # 2. legs and shoes
    legs(img, look, fl, bl, hip)
    # 3. body (top), head, front arm
    body = layer()
    body.alpha_composite(look["arm"](-arm, 13, True))     # far arm, in shadow
    body.alpha_composite(look["torso"]())
    body.alpha_composite(look["arm"](arm, 37, False))     # near arm
    body.alpha_composite(head(look))
    paste_y(img, body, oy + bob)
    return outline(img)


# ---------------------------------------------------------------- Umi
UMI_HAIR = ((34, 28, 34, 255), (18, 13, 20, 255), (92, 78, 92, 255))
WHITE = ((246, 245, 242, 255), (204, 204, 214, 255), (255, 255, 255, 255))


def umi_back_hair(d, c):
    d.ellipse((12, 2, 43, 32), fill=c)
    d.rounded_rectangle((11, 14, 46, 58), 6, fill=c)                  # long hair down the back
    d.polygon([(11, 54), (15, 62), (20, 56), (26, 62), (32, 56), (38, 62), (42, 56), (46, 60), (46, 52)],
              fill=c)


def umi_bangs(d, c):
    d.pieslice((12, 2, 44, 26), 180, 360, fill=c)
    d.polygon([(24, 3), (16, 10), (14, 16), (19, 12), (24, 9)], fill=c)                 # side part, left
    d.polygon([(24, 3), (42, 8), (44, 16), (38, 11), (30, 10), (26, 8)], fill=c)        # sweep to the right
    d.polygon([(12, 12), (17, 12), (18, 30), (16, 50), (11, 54), (11, 30)], fill=c)     # lock on the left
    d.polygon([(39, 12), (44, 12), (46, 30), (46, 52), (41, 56), (40, 32)], fill=c)     # lock on the right


def umi_mouth(d):
    d.line((25, 29, 31, 29), fill=(150, 56, 70, 255))          # big smile
    d.line((26, 30, 30, 30), fill=(255, 255, 255, 255))
    d.line((26, 31, 30, 31), fill=(200, 90, 100, 255))
    d.point((24, 28), fill=(150, 56, 70, 255)); d.point((32, 28), fill=(150, 56, 70, 255))


def umi_torso():
    t = part(lambda d, c: d.polygon([(20, 37), (36, 37), (40, 41), (41, 66), (15, 66), (16, 41)], fill=c),
             WHITE)
    d = ImageDraw.Draw(t)
    d.polygon([(24, 37), (28, 41), (24, 44)], fill=WHITE[2], outline=WHITE[1])   # collar
    d.polygon([(32, 37), (28, 41), (32, 44)], fill=WHITE[2], outline=WHITE[1])
    d.line((28, 41, 29, 65), fill=WHITE[1])                                     # button line
    for y in (47, 53, 59):
        d.point((30, y), fill=(190, 190, 200, 255))
    d.line((15, 65, 42, 65), fill=WHITE[1])                                     # hem
    return t


def umi_arm(swing, x, far):
    colors = (WHITE[1], WHITE[1], WHITE[0]) if far else WHITE
    a = part(lambda d, c: d.polygon([(x - 3, 39), (x + 3, 39), (x + 4 + swing, 58), (x - 2 + swing, 58)],
                                    fill=c), colors)
    d = ImageDraw.Draw(a)
    d.line((x - 2 + swing, 57, x + 4 + swing, 57), fill=WHITE[1])               # cuff
    a.alpha_composite(part(lambda d, c: d.ellipse((x - 2 + swing, 57, x + 3 + swing, 62), fill=c), SKIN))
    return a


UMI = dict(hair=UMI_HAIR, back_hair=umi_back_hair, bangs=umi_bangs,
           shine=[(20, 9, 6), (30, 7, 6)], brow=(40, 26, 30, 255), mouth=umi_mouth,
           glasses=lambda d: None, torso=umi_torso, arm=umi_arm, shorter=0,
           pants=((46, 50, 66, 255), (30, 32, 46, 255), (70, 76, 98, 255)),
           pants_seam=(84, 92, 118, 255))

# ---------------------------------------------------------------- Donya
DONYA_HAIR = ((44, 30, 28, 255), (24, 16, 16, 255), (104, 74, 62, 255))
CREAM = ((242, 234, 216, 255), (210, 198, 176, 255), (255, 250, 238, 255))


def donya_back_hair(d, c):
    d.ellipse((12, 2, 43, 32), fill=c)
    d.rounded_rectangle((11, 14, 45, 40), 6, fill=c)                  # shoulder length
    d.polygon([(11, 36), (13, 45), (18, 39), (24, 44), (32, 39), (38, 45), (42, 39), (45, 44), (45, 36)],
              fill=c)


def donya_bangs(d, c):
    d.pieslice((12, 2, 44, 26), 180, 360, fill=c)
    d.polygon([(30, 3), (16, 9), (14, 18), (20, 13), (26, 12), (30, 9)], fill=c)        # messy fringe
    d.polygon([(30, 3), (42, 9), (44, 15), (37, 11)], fill=c)
    d.polygon([(12, 12), (17, 12), (18, 28), (16, 40), (11, 42), (11, 26)], fill=c)     # side locks
    d.polygon([(39, 12), (44, 12), (46, 26), (45, 40), (41, 38), (40, 26)], fill=c)
    d.line((14, 3, 18, 0), fill=c); d.line((24, 2, 26, 0), fill=c)                           # flyaways


def donya_mouth(d):
    d.ellipse((26, 28, 30, 31), fill=(214, 108, 120, 255))      # "duck lips" pout from the photo
    d.point((27, 29), fill=(240, 150, 160, 255))


def donya_glasses(d):
    k = (20, 16, 20, 255)
    d.rounded_rectangle((17, 16, 26, 26), 3, outline=k, width=1)
    d.rounded_rectangle((29, 16, 38, 26), 3, outline=k, width=1)
    d.line((26, 19, 29, 19), fill=k)
    d.point((37, 17), fill=(210, 236, 246, 255)); d.point((25, 17), fill=(210, 236, 246, 255))  # glint


def donya_torso():
    t = layer()
    # bare shoulders
    t.alpha_composite(part(lambda d, c: d.rounded_rectangle((18, 36, 38, 46), 4, fill=c), SKIN))
    t.alpha_composite(part(lambda d, c: d.polygon([(19, 42), (37, 42), (38, 56), (39, 66), (17, 66),
                                                   (18, 56)], fill=c), CREAM))
    d = ImageDraw.Draw(t)
    d.rectangle((20, 36, 21, 42), fill=CREAM[0]); d.rectangle((35, 36, 36, 42), fill=CREAM[0])  # straps
    d.line((25, 38, 28, 41), fill=(214, 214, 228, 255)); d.line((31, 38, 28, 41), fill=(214, 214, 228, 255))
    d.point((28, 42), fill=(250, 250, 255, 255))                                        # necklace
    d.line((16, 65, 40, 65), fill=CREAM[1])
    return t


def donya_arm(swing, x, far):
    colors = (SKIN[1], SKIN[1], SKIN[0]) if far else SKIN
    a = part(lambda d, c: d.polygon([(x - 2, 39), (x + 2, 39), (x + 3 + swing, 60), (x - 1 + swing, 60)],
                                    fill=c), colors)
    d = ImageDraw.Draw(a)
    if not far:
        d.line((x - 1 + swing, 56, x + 3 + swing, 56), fill=(30, 30, 36, 255))   # black bracelet
    return a


DONYA = dict(hair=DONYA_HAIR, back_hair=donya_back_hair, bangs=donya_bangs,
             shine=[(19, 9, 5), (29, 7, 7)], brow=(52, 34, 30, 255), mouth=donya_mouth,
             glasses=donya_glasses, torso=donya_torso, arm=donya_arm, shorter=5,
             pants=((196, 204, 216, 255), (156, 164, 182, 255), (226, 232, 240, 255)),
             pants_seam=(170, 178, 196, 255))


# ---------------------------------------------------------------- school uniforms
RED_TOP = ((196, 34, 64, 255), (140, 20, 46, 255), (226, 76, 100, 255))
TRIM = (250, 250, 250, 255)


def polo_uniform():
    """White polo with red trim on the collar and the sleeves."""
    t = part(lambda d, c: d.polygon([(19, 37), (37, 37), (40, 41), (40, 64), (16, 64), (16, 41)], fill=c), WHITE)
    d = ImageDraw.Draw(t)
    d.polygon([(23, 37), (28, 41), (23, 43)], fill=WHITE[2], outline=(196, 34, 64, 255))
    d.polygon([(33, 37), (28, 41), (33, 43)], fill=WHITE[2], outline=(196, 34, 64, 255))
    d.line((28, 41, 28, 48), fill=WHITE[1])
    d.rectangle((31, 46, 33, 48), fill=(196, 34, 64, 255))          # school logo
    return t


def polo_arm(swing, x, far):
    colors = (WHITE[1], WHITE[1], WHITE[0]) if far else WHITE
    a = part(lambda d, c: d.polygon([(x - 3, 39), (x + 3, 39), (x + 3 + swing, 48), (x - 2 + swing, 48)], fill=c),
             colors)
    ImageDraw.Draw(a).line((x - 2 + swing, 47, x + 3 + swing, 47), fill=(196, 34, 64, 255))   # red cuff
    skin = (SKIN[1], SKIN[1], SKIN[0]) if far else SKIN
    a.alpha_composite(part(lambda d, c: d.polygon([(x - 2 + swing, 48), (x + 2 + swing, 48), (x + 3 + swing, 60),
                                                   (x - 1 + swing, 60)], fill=c), skin))
    return a


def cardigan_uniform():
    """Red cardigan with white trim over a white shirt."""
    t = part(lambda d, c: d.polygon([(19, 37), (37, 37), (40, 41), (40, 64), (16, 64), (16, 41)], fill=c), RED_TOP)
    d = ImageDraw.Draw(t)
    d.polygon([(24, 37), (32, 37), (28, 50)], fill=WHITE[0])         # shirt in the V-neck
    d.line((24, 37, 28, 50), fill=TRIM); d.line((32, 37, 28, 50), fill=TRIM)
    d.line((28, 50, 28, 63), fill=TRIM)
    d.line((16, 63, 40, 63), fill=TRIM)
    d.rectangle((31, 53, 33, 55), fill=TRIM)                          # school logo
    return t


def cardigan_arm(swing, x, far):
    colors = (RED_TOP[1], RED_TOP[1], RED_TOP[0]) if far else RED_TOP
    a = part(lambda d, c: d.polygon([(x - 3, 39), (x + 3, 39), (x + 4 + swing, 58), (x - 2 + swing, 58)], fill=c),
             colors)
    ImageDraw.Draw(a).line((x - 2 + swing, 57, x + 4 + swing, 57), fill=TRIM)
    a.alpha_composite(part(lambda d, c: d.ellipse((x - 2 + swing, 57, x + 3 + swing, 62), fill=c), SKIN))
    return a


UMI_SCHOOL = dict(UMI, torso=polo_uniform, arm=polo_arm, skirt=True)
DONYA_SCHOOL = dict(DONYA, torso=cardigan_uniform, arm=cardigan_arm, skirt=True)


def sheet(look):
    s = Image.new("RGBA", (FW * len(FRAMES), FH), (0, 0, 0, 0))
    for i, f in enumerate(FRAMES):
        s.alpha_composite(hero(look, f), (i * FW, 0))
    return s


if __name__ == "__main__":
    out = sys.argv[1]
    sheet(UMI).save(f"{out}/umi_walk.png")
    sheet(DONYA).save(f"{out}/donya_walk.png")
    sheet(UMI_SCHOOL).save(f"{out}/umi_school.png")
    sheet(DONYA_SCHOOL).save(f"{out}/donya_school.png")
    prev = Image.new("RGBA", (FW * 5, FH * 4 + 12), (30, 40, 70, 255))
    for i, n in enumerate(("umi_walk", "donya_walk", "umi_school", "donya_school")):
        prev.alpha_composite(Image.open(f"{out}/{n}.png"), (0, i * (FH + 4)))
    prev.resize((prev.width * 4, prev.height * 4), Image.NEAREST).save(f"{out}/chibi_preview.png")
