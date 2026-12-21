"""Draws the pixel-art backgrounds of the places where our memories happened.
Each picture is 300 x 150 pixels; the floor line is at y = 135.

usage: draw_locations.py fontfile outdir
"""
import random
import sys

from PIL import Image, ImageDraw, ImageFont

W, H, FLOOR = 300, 150, 135
font = ImageFont.truetype(sys.argv[1], 8)
OUT = sys.argv[2]
INK = (40, 26, 36)


def new(wall, floor):
    img = Image.new("RGB", (W, H), wall)
    d = ImageDraw.Draw(img)
    d.rectangle((0, FLOOR, W, H), fill=floor)
    d.line((0, FLOOR, W, FLOOR), fill=INK)
    return img, d


def planks(d, color, step=12):
    for y in range(FLOOR + 4, H, 5):
        d.line((0, y, W, y), fill=color)
    for x in range(0, W, step * 3):
        for k, y in enumerate(range(FLOOR + 1, H, 5)):
            d.line((x + (k % 2) * step, y, x + (k % 2) * step, y + 4), fill=color)


def window(d, x, y, w, h, night=True, moon=True):
    d.rectangle((x - 2, y - 2, x + w + 2, y + h + 2), fill=(230, 226, 220), outline=INK)
    sky = (24, 30, 68) if night else (150, 200, 240)
    d.rectangle((x, y, x + w, y + h), fill=sky)
    if night:
        rnd = random.Random(x)
        for _ in range(10):
            d.point((x + rnd.randrange(w), y + rnd.randrange(h)), fill=(230, 230, 255))
        if moon:
            d.ellipse((x + w - 14, y + 4, x + w - 4, y + 14), fill=(250, 244, 214))
    else:
        d.ellipse((x + w - 16, y + 4, x + w - 4, y + 16), fill=(255, 236, 150))
    d.line((x + w // 2, y, x + w // 2, y + h), fill=(230, 226, 220), width=2)
    d.line((x, y + h // 2, x + w, y + h // 2), fill=(230, 226, 220), width=2)


def bunk(d, x, w=58, blanket=(120, 150, 200), sleeper=None):
    """A two-level bunk bed; sleeper = hair color of someone under the blanket."""
    metal = (90, 96, 120)
    d.rectangle((x, 60, x + 3, FLOOR), fill=metal)
    d.rectangle((x + w, 60, x + w + 3, FLOOR), fill=metal)
    for y in (88, 122):
        d.rectangle((x, y, x + w + 3, y + 4), fill=metal)                       # frame
        d.rectangle((x + 4, y - 8, x + w - 1, y), fill=(240, 240, 236))         # mattress
        d.rectangle((x + 16, y - 9, x + w - 1, y - 1), fill=blanket)            # blanket
        d.rectangle((x + 5, y - 10, x + 15, y - 5), fill=(250, 250, 250), outline=(200, 200, 210))  # pillow
    if sleeper:
        d.ellipse((x + 7, 106, x + 17, 116), fill=sleeper)
    for y in range(64, 88, 6):
        d.line((x + w - 8, y, x + w, y), fill=metal)                            # ladder


def save(img, name):
    img.save(f"{OUT}/loc_{name}.png")


def dorm_room():
    img, d = new((60, 64, 104), (88, 70, 64))
    planks(d, (70, 56, 52))
    d.rectangle((0, 20, W, 24), fill=(70, 76, 120))
    window(d, 128, 30, 44, 44)
    for i, x in enumerate((8, 76, 186, 240)):
        bunk(d, x, 50, blanket=[(120, 150, 200), (200, 120, 140), (130, 180, 140), (200, 170, 110)][i],
             sleeper=(30, 24, 30))
    # moonlight on the floor
    d.polygon([(128, FLOOR), (172, FLOOR), (190, H), (110, H)], fill=(104, 90, 96))
    # the open door with light from the corridor, where Abla stands
    d.rectangle((292, 50, W, FLOOR), fill=(255, 220, 150))
    save(img, "dorm_room")


def dorm_bed():
    img, d = new((50, 54, 92), (80, 64, 60))
    planks(d, (64, 52, 48))
    window(d, 20, 22, 40, 40)
    metal = (90, 96, 120)
    # one big lower bunk, close up
    d.rectangle((70, 40, 76, FLOOR), fill=metal)
    d.rectangle((270, 40, 276, FLOOR), fill=metal)
    d.rectangle((70, 40, 276, 48), fill=metal)                     # upper bunk above
    d.rectangle((70, 110, 276, 118), fill=metal)
    d.rectangle((78, 96, 268, 110), fill=(240, 240, 236))
    d.rounded_rectangle((120, 84, 268, 108), 6, fill=(150, 110, 190))   # blanket with someone under it
    d.rounded_rectangle((140, 80, 200, 100), 8, fill=(170, 130, 210))
    d.rectangle((80, 88, 112, 100), fill=(250, 250, 250), outline=(200, 200, 210))
    d.ellipse((92, 78, 108, 94), fill=(30, 24, 30))                # Umi's head on the pillow
    d.text((210, 60), "Zz", font=font, fill=(200, 200, 240))
    # corridor light under the door
    d.rectangle((282, 30, 296, FLOOR), fill=(70, 60, 70))
    d.rectangle((282, FLOOR - 2, 296, FLOOR), fill=(255, 220, 150))
    save(img, "dorm_bed")


def lounge():
    img, d = new((206, 170, 140), (150, 110, 84))
    planks(d, (130, 94, 72))
    d.rectangle((0, 100, W, FLOOR), fill=(190, 152, 124))                      # wall panel
    window(d, 30, 24, 50, 46, night=False)
    # sofa
    d.rounded_rectangle((100, 92, 220, 128), 6, fill=(170, 60, 70))
    d.rectangle((110, 104, 210, 118), fill=(200, 80, 90))
    d.rounded_rectangle((96, 100, 110, 130), 4, fill=(150, 48, 60))
    d.rounded_rectangle((210, 100, 224, 130), 4, fill=(150, 48, 60))
    # little table with Abla's phone recording
    d.rectangle((240, 110, 286, 114), fill=(110, 76, 56))
    d.rectangle((244, 114, 248, FLOOR), fill=(110, 76, 56)); d.rectangle((278, 114, 282, FLOOR), fill=(110, 76, 56))
    d.rectangle((258, 94, 268, 110), fill=(30, 30, 40)); d.rectangle((260, 96, 266, 106), fill=(120, 200, 240))
    d.ellipse((261, 97, 263, 99), fill=(240, 60, 60))                         # REC
    # poster
    d.rectangle((150, 30, 190, 70), fill=(250, 230, 180), outline=INK)
    d.text((153, 44), "REC", font=font, fill=(220, 40, 60))
    save(img, "lounge")


def washroom():
    img, d = new((236, 200, 214), (210, 206, 214))
    for x in range(0, W, 10):                                                   # pink tiles
        d.line((x, 0, x, FLOOR), fill=(222, 182, 198))
    for y in range(0, FLOOR, 10):
        d.line((0, y, W, y), fill=(222, 182, 198))
    for x in range(0, W, 14):
        d.line((x, FLOOR, x - 10, H), fill=(190, 186, 196))
    for mx in (40, 130, 220):
        d.rounded_rectangle((mx, 26, mx + 50, 76), 10, fill=(200, 224, 236), outline=(200, 160, 80), width=2)
        d.line((mx + 12, 34, mx + 22, 44), fill=(240, 250, 255))
        d.rectangle((mx - 4, 92, mx + 54, 100), fill=(250, 250, 252), outline=(190, 190, 200))
        d.rectangle((mx + 22, 84, mx + 26, 92), fill=(190, 160, 90))           # tap
    # makeup things on the sink: lipstick, blush, a brush
    d.rectangle((150, 86, 153, 92), fill=(230, 60, 120)); d.rectangle((150, 84, 153, 86), fill=(250, 120, 170))
    d.ellipse((158, 87, 168, 92), fill=(250, 150, 180))
    d.line((172, 92, 182, 84), fill=(90, 60, 50))
    save(img, "washroom")


def classroom():
    img, d = new((222, 214, 190), (160, 120, 90))
    planks(d, (140, 104, 78))
    d.rectangle((0, 100, W, FLOOR), fill=(120, 150, 130))                      # green wall panel
    d.rectangle((60, 22, 220, 72), fill=(44, 84, 66), outline=(120, 84, 60), width=3)   # blackboard
    d.text((96, 30), "БЧТ", font=font, fill=(240, 240, 230))
    d.text((70, 46), "1) А Б В Г", font=font, fill=(240, 240, 230))
    window(d, 240, 24, 46, 50, night=False)
    for x in (10, 110, 210):                                                    # desks
        d.rectangle((x, 104, x + 70, 108), fill=(176, 120, 76))
        d.rectangle((x + 4, 108, x + 8, FLOOR), fill=(120, 80, 50))
        d.rectangle((x + 62, 108, x + 66, FLOOR), fill=(120, 80, 50))
        d.rectangle((x + 20, 100, x + 34, 104), fill=(250, 250, 250))           # exam paper
    d.ellipse((20, 6, 34, 20), fill=(250, 250, 250), outline=INK)               # clock
    d.line((27, 13, 27, 8), fill=INK); d.line((27, 13, 31, 13), fill=INK)
    save(img, "classroom")


def salon():
    img, d = new((250, 214, 226), (200, 180, 190))
    for y in range(FLOOR + 3, H, 4):
        d.line((0, y, W, y), fill=(186, 166, 178))
    # neon sign
    d.text((100, 12), "BROW & LASH", font=font, fill=(255, 90, 160))
    # two salon chairs with mirrors
    for cx in (60, 200):
        d.rounded_rectangle((cx, 28, cx + 50, 80), 6, fill=(220, 236, 244), outline=(240, 200, 120), width=3)
        for k in range(6):
            d.ellipse((cx - 3 + k * 10, 24, cx + 1 + k * 10, 28), fill=(255, 250, 200))  # mirror bulbs
        d.rounded_rectangle((cx + 4, 92, cx + 46, 118), 6, fill=(240, 120, 160))
        d.rectangle((cx + 22, 118, cx + 28, FLOOR - 2), fill=(160, 160, 170))
        d.rectangle((cx + 10, FLOOR - 3, cx + 40, FLOOR), fill=(160, 160, 170))
    # TV on the wall with "Twilight"
    d.rectangle((126, 40, 176, 72), fill=(30, 30, 40))
    d.rectangle((129, 43, 173, 69), fill=(70, 90, 80))
    d.text((132, 52), "TWI", font=font, fill=(220, 230, 210))
    save(img, "salon")


if __name__ == "__main__":
    for draw in (dorm_room, dorm_bed, lounge, washroom, classroom, salon):
        draw()
