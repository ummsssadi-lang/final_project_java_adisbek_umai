"""Generates shaded pixel-art portraits of Umi and Donya (waist-up, 96x112).
Everything is drawn without anti-aliasing, so the result is true pixel art."""
import sys
from PIL import Image, ImageDraw, ImageChops

W, H = 96, 112
CX = 48


def layer():
    return Image.new("RGBA", (W, H), (0, 0, 0, 0))


def mask_of(img):
    return img.split()[3].point(lambda a: 255 if a > 0 else 0)


def shift(m, dx, dy):
    """Move a mask by (dx, dy) WITHOUT wrapping around the edges."""
    out = Image.new("L", m.size, 0)
    out.paste(m, (dx, dy))
    return out


def fill_mask(m, color):
    out = layer()
    out.paste(Image.new("RGBA", (W, H), color), (0, 0), m)
    return out


def shade(base_mask, color, dx, dy):
    """Pixels of base_mask that are NOT in base_mask shifted by (dx,dy): an edge band."""
    shifted = shift(base_mask, dx, dy)
    band = ImageChops.subtract(base_mask, shifted)
    return fill_mask(band, color)


def outline(img, color):
    m = mask_of(img)
    grown = m.copy()
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        grown = ImageChops.lighter(grown, shift(m, dx, dy))
    ring = ImageChops.subtract(grown, m)
    out = fill_mask(ring, color)
    out.alpha_composite(img)
    return out


SKIN = [(255, 222, 196), (246, 200, 170), (224, 168, 138), (190, 132, 108)]
OUT = (40, 22, 30, 255)


def head_and_body(c, shirt, shirt_dark, shirt_light, collar):
    img = layer()
    # ---- torso
    t = layer(); d = ImageDraw.Draw(t)
    d.polygon([(40, 74), (56, 74), (70, 80), (78, 88), (82, 112), (14, 112), (18, 88), (26, 80)],
              fill=shirt)
    tm = mask_of(t)
    img.alpha_composite(t)
    img.alpha_composite(shade(tm, shirt_dark, -3, -2))
    img.alpha_composite(shade(tm, shirt_light, 2, 3).crop((0, 0, W, H)))
    d = ImageDraw.Draw(img)
    # arm creases
    d.line((25, 90, 24, 112), fill=shirt_dark)
    d.line((71, 90, 72, 112), fill=shirt_dark)
    # ---- neck
    d.rectangle((42, 64, 54, 80), fill=SKIN[1])
    d.rectangle((42, 72, 54, 76), fill=SKIN[2])
    collar(d)
    # ---- head
    h = layer(); hd = ImageDraw.Draw(h)
    hd.ellipse((30, 26, 66, 72), fill=SKIN[0])
    hd.rectangle((34, 50, 62, 60), fill=SKIN[0])
    hm = mask_of(h)
    img.alpha_composite(h)
    img.alpha_composite(shade(hm, SKIN[1], -3, -1))
    img.alpha_composite(shade(hm, SKIN[2], -1, 0))
    # ears
    d.ellipse((28, 46, 33, 55), fill=SKIN[1]); d.point((30, 50), fill=SKIN[2])
    d.ellipse((63, 46, 68, 55), fill=SKIN[2]); d.point((65, 50), fill=SKIN[3])
    return img


def face(img, mood="smile", brows=(70, 40, 35)):
    d = ImageDraw.Draw(img)
    # eyebrows
    d.line((36, 41, 44, 40), fill=brows); d.line((36, 42, 40, 41), fill=brows)
    d.line((52, 40, 60, 41), fill=brows); d.line((56, 41, 60, 42), fill=brows)
    # eyes: almond shape, dark iris with a highlight
    for ex in (37, 52):
        d.line((ex - 1, 45, ex + 7, 45), fill=(40, 25, 30))          # upper lash line
        d.point((ex - 1, 46), fill=(40, 25, 30)); d.point((ex + 7, 46), fill=(40, 25, 30))
        d.rectangle((ex, 46, ex + 6, 49), fill=(250, 246, 240))      # white
        d.rectangle((ex + 1, 46, ex + 5, 49), fill=(92, 58, 46))     # iris
        d.rectangle((ex + 2, 47, ex + 4, 49), fill=(45, 26, 24))     # pupil
        d.rectangle((ex + 1, 46, ex + 2, 47), fill=(255, 255, 255))  # shine
        d.line((ex, 50, ex + 6, 50), fill=SKIN[2])                   # lower lid
    # nose
    d.point((48, 54), fill=SKIN[2]); d.line((47, 56, 49, 56), fill=SKIN[2])
    # blush
    for bx in (36, 57):
        d.rectangle((bx, 54, bx + 3, 55), fill=(244, 170, 165))
    # mouth
    if mood == "smile":
        d.line((44, 60, 52, 60), fill=(150, 60, 70))
        d.point((43, 59), fill=(150, 60, 70)); d.point((53, 59), fill=(150, 60, 70))
        d.line((45, 61, 51, 61), fill=(220, 120, 120))
    else:
        d.line((45, 60, 51, 60), fill=(170, 80, 85))


def hair_strands(img, m, dark, light, top):
    """Darker strand lines and a light shine band, clipped to the hair mask."""
    s = layer(); d = ImageDraw.Draw(s)
    import random
    rnd = random.Random(7)
    for x in range(16, 82, 4):
        sway = (x - CX) // 6
        length = rnd.randint(30, 90)
        start = top + abs(x - CX) // 2 + rnd.randint(4, 12)
        pts = [(x + sway * k // 4 + (k % 2), start + k * length // 8) for k in range(9)]
        d.line(pts, fill=dark)
    d.arc((30, top + 3, 66, top + 23), 200, 340, fill=light)
    d.arc((31, top + 4, 65, top + 22), 210, 330, fill=light)
    clipped = layer(); clipped.paste(s, (0, 0), ImageChops.multiply(m, mask_of(s)))
    img.alpha_composite(clipped)


def umi():
    HAIR, HAIR_D, HAIR_L = (34, 30, 38, 255), (18, 15, 22, 255), (78, 70, 90, 255)
    RED, RED_D, RED_L = (200, 36, 52, 255), (140, 20, 38, 255), (232, 80, 90, 255)

    def collar(d):
        # red cardigan with a V-neck over a dark top
        d.polygon([(40, 78), (48, 92), (56, 78)], fill=(40, 34, 44))
        d.line((40, 78, 48, 92), fill=RED_D); d.line((56, 78, 48, 92), fill=RED_D)
        for y in (96, 104):
            d.point((48, y), fill=(250, 230, 200))   # buttons
        # knit texture
        for y in range(84, 112, 4):
            for x in range(20, 78, 6):
                d.point((x + (y // 4) % 2 * 3, y), fill=RED_D)

    back = layer(); bd = ImageDraw.Draw(back)
    bd.ellipse((24, 18, 72, 66), fill=HAIR)
    bd.rectangle((24, 42, 72, 104), fill=HAIR)            # long hair, below the chest
    bd.polygon([(24, 100), (30, 108), (36, 100), (42, 106), (48, 100), (54, 106), (60, 100),
                (66, 108), (72, 100)], fill=HAIR)
    bm = mask_of(back)
    hair_strands(back, bm, HAIR_D, HAIR_L, 18)
    back.alpha_composite(shade(bm, HAIR_D, -5, 0))

    img = layer(); img.alpha_composite(back)
    img.alpha_composite(head_and_body(None, RED, RED_D, RED_L, collar))
    face(img)

    front = layer(); fd = ImageDraw.Draw(front)
    # middle part: two curtains of hair framing the face
    fd.polygon([(48, 20), (40, 26), (35, 34), (32, 44), (31, 58), (30, 70), (25, 74), (25, 40),
                (30, 26), (40, 19)], fill=HAIR)
    fd.polygon([(48, 20), (56, 26), (61, 34), (64, 44), (65, 58), (66, 70), (71, 74), (71, 40),
                (66, 26), (56, 19)], fill=HAIR)
    fd.polygon([(47, 20), (49, 20), (44, 28), (38, 34)], fill=HAIR)
    # side locks falling over the shoulders, in front of the cardigan
    fd.polygon([(25, 56), (33, 56), (32, 96), (27, 102), (22, 92)], fill=HAIR)
    fd.polygon([(63, 56), (71, 56), (74, 92), (69, 102), (64, 96)], fill=HAIR)
    fm = mask_of(front)
    hair_strands(front, fm, HAIR_D, HAIR_L, 20)
    front.alpha_composite(shade(fm, HAIR_L, 0, 2))
    img.alpha_composite(front)

    # thin silver rectangular glasses
    d = ImageDraw.Draw(img)
    G = (200, 205, 215)
    d.rectangle((36, 44, 45, 51), outline=G)
    d.rectangle((51, 44, 60, 51), outline=G)
    d.line((45, 46, 51, 46), fill=G)
    d.point((37, 45), fill=(255, 255, 255)); d.point((52, 45), fill=(255, 255, 255))
    return outline(img, OUT)


def donya():
    HAIR, HAIR_D, HAIR_L = (52, 36, 32, 255), (30, 20, 20, 255), (104, 74, 62, 255)
    WH, WH_D, WH_L = (244, 244, 248, 255), (196, 198, 214, 255), (255, 255, 255, 255)

    def collar(d):
        # white polo: collar flaps and a placket with buttons
        d.polygon([(38, 76), (47, 80), (44, 86)], fill=WH_L, outline=WH_D)
        d.polygon([(58, 76), (49, 80), (52, 86)], fill=WH_L, outline=WH_D)
        d.line((48, 82, 48, 96), fill=WH_D)
        d.point((48, 88), fill=(150, 150, 170)); d.point((48, 93), fill=(150, 150, 170))
        # small number print on the chest (like on her polo)
        d.text((60, 88), "8", fill=(90, 96, 120))
        # thin necklace
        d.line((43, 79, 48, 83), fill=(220, 220, 230)); d.line((53, 79, 48, 83), fill=(220, 220, 230))

    back = layer(); bd = ImageDraw.Draw(back)
    bd.ellipse((24, 18, 72, 66), fill=HAIR)
    bd.rectangle((24, 42, 72, 84), fill=HAIR)            # shoulder length
    bd.polygon([(24, 80), (28, 90), (34, 82), (40, 88), (46, 80), (52, 88), (58, 82), (66, 90),
                (72, 80)], fill=HAIR)
    bm = mask_of(back)
    hair_strands(back, bm, HAIR_D, HAIR_L, 18)
    back.alpha_composite(shade(bm, HAIR_D, -5, 0))

    img = layer(); img.alpha_composite(back)
    img.alpha_composite(head_and_body(None, WH, WH_D, WH_L, collar))
    face(img, brows=(60, 40, 36))

    front = layer(); fd = ImageDraw.Draw(front)
    # side-swept bangs: heavy on the left, short on the right
    fd.polygon([(58, 20), (50, 26), (42, 32), (36, 38), (33, 44), (31, 56), (30, 66), (25, 70),
                (25, 38), (30, 26), (42, 19)], fill=HAIR)
    fd.polygon([(58, 20), (62, 28), (65, 40), (66, 56), (67, 66), (71, 70), (71, 38), (66, 24)],
               fill=HAIR)
    fd.polygon([(56, 22), (52, 30), (44, 34), (48, 28)], fill=HAIR)
    # little bun / clip on top
    fd.ellipse((56, 14, 66, 24), fill=HAIR)
    fm = mask_of(front)
    hair_strands(front, fm, HAIR_D, HAIR_L, 20)
    front.alpha_composite(shade(fm, HAIR_L, 0, 2))
    img.alpha_composite(front)

    # thick round black glasses
    d = ImageDraw.Draw(img)
    K = (20, 18, 22)
    d.ellipse((35, 43, 46, 53), outline=K, width=2)
    d.ellipse((50, 43, 61, 53), outline=K, width=2)
    d.line((46, 47, 50, 47), fill=K)
    d.point((38, 45), fill=(200, 230, 240)); d.point((53, 45), fill=(200, 230, 240))
    # glasses re-cover eyes partially, redraw iris centers on top of frame interior
    return outline(img, OUT)


if __name__ == "__main__":
    outdir = sys.argv[1]
    umi().save(f"{outdir}/umi.png")
    donya().save(f"{outdir}/donya.png")
    # preview: both side by side, scaled x5 on a teal background
    prev = Image.new("RGBA", (W * 2 + 16, H), (34, 70, 78, 255))
    prev.alpha_composite(Image.open(f"{outdir}/donya.png"), (0, 0))
    prev.alpha_composite(Image.open(f"{outdir}/umi.png"), (W + 16, 0))
    prev.resize((prev.width * 5, prev.height * 5), Image.NEAREST).save(f"{outdir}/preview.png")
