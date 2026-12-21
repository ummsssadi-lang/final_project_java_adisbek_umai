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


def checks(d, box, a, b, step=3):
    """Checkered fabric (bedding, carpet): two colors in small squares."""
    x0, y0, x1, y1 = box
    d.rectangle(box, fill=a)
    for y in range(y0, y1 + 1, step):
        for x in range(x0 + ((y - y0) // step % 2) * step, x1 + 1, step * 2):
            d.rectangle((x, y, min(x + step - 1, x1), min(y + step - 1, y1)), fill=b)


PINK_WALL, PINK_DARK = (246, 190, 206), (226, 160, 182)
BED_PINK, BED_PINK2 = (214, 50, 130), (236, 96, 166)


def bunk(d, x, w=58, sleeper=None, cabinet=False):
    """A pink two-level bunk bed like in our dorm: dark metal frame, white boards, pink checked bedding."""
    metal = (52, 46, 56)
    d.rectangle((x, 52, x + 2, FLOOR), fill=metal)
    d.rectangle((x + w, 52, x + w + 2, FLOOR), fill=metal)
    d.arc((x, 46, x + 14, 60), 180, 270, fill=metal)
    for y in (84, 122):
        d.rectangle((x, y, x + w + 2, y + 5), fill=(246, 240, 244))            # white board
        d.line((x, y + 5, x + w + 2, y + 5), fill=(200, 190, 198))
        checks(d, (x + 3, y - 9, x + w - 1, y - 1), BED_PINK, BED_PINK2)        # bedding
        d.rectangle((x + 4, y - 11, x + 14, y - 6), fill=(250, 214, 230))       # pillow
    if cabinet:
        d.rectangle((x + w - 18, 56, x + w, 75), fill=(240, 170, 196), outline=metal)   # pink locker
    if sleeper:
        d.ellipse((x + 6, 104, x + 15, 113), fill=sleeper)


def save(img, name):
    img.save(f"{OUT}/loc_{name}.png")


def pink_room(img, d):
    d.rectangle((0, 0, W, FLOOR), fill=PINK_WALL)
    d.rectangle((0, 18, W, 20), fill=PINK_DARK)
    checks(d, (0, FLOOR + 1, W, H), (200, 176, 150), (150, 140, 160), step=4)  # checkered carpet


def dorm_room():
    img, d = new(PINK_WALL, (200, 176, 150))
    pink_room(img, d)
    window(d, 124, 26, 52, 52)
    d.rectangle((112, 22, 124, 100), fill=(212, 40, 110)); d.rectangle((176, 22, 188, 100), fill=(212, 40, 110))
    d.rectangle((0, 0, W, 135), fill=None)
    # night: darken the room with a blue tint by drawing beds after a dark overlay
    for i, x in enumerate((6, 64, 196, 252)):
        bunk(d, x, 44, sleeper=(30, 24, 30), cabinet=i % 2 == 1)
    d.polygon([(124, FLOOR), (176, FLOOR), (196, H), (104, H)], fill=(230, 214, 190))   # moonlight
    d.rectangle((292, 40, W, FLOOR), fill=(255, 226, 160))                              # open door
    night = Image.new("RGB", (W, H), (30, 34, 90))
    img = Image.blend(img, night, 0.35)
    save(img, "dorm_room")


def dorm_day():
    """The same pink room in the daytime: a table with a mirror and makeup (the makeup story)."""
    img, d = new(PINK_WALL, (200, 176, 150))
    pink_room(img, d)
    window(d, 124, 26, 52, 52, night=False)
    d.rectangle((112, 22, 124, 100), fill=(212, 40, 110)); d.rectangle((176, 22, 188, 100), fill=(212, 40, 110))
    d.polygon([(124, FLOOR), (176, FLOOR), (196, H), (104, H)], fill=(250, 226, 190))    # sunlight
    for x in (6, 252):
        bunk(d, x, 44, cabinet=True)
    # table with a round mirror and makeup
    d.rectangle((200, 104, 246, 108), fill=(246, 240, 244))
    d.rectangle((204, 108, 207, FLOOR), fill=(200, 190, 198)); d.rectangle((239, 108, 242, FLOOR), fill=(200, 190, 198))
    d.ellipse((210, 76, 234, 100), fill=(200, 226, 240), outline=(230, 180, 90), width=2)
    d.rectangle((220, 100, 224, 104), fill=(230, 180, 90))
    d.rectangle((204, 98, 206, 104), fill=(230, 60, 120)); d.rectangle((204, 96, 206, 98), fill=(255, 130, 180))
    d.ellipse((238, 100, 245, 104), fill=(250, 150, 180))
    save(img, "dorm_day")


def dorm_bed():
    img, d = new(PINK_WALL, (200, 176, 150))
    pink_room(img, d)
    window(d, 16, 22, 40, 40)
    metal = (52, 46, 56)
    d.rectangle((70, 34, 74, FLOOR), fill=metal)
    d.rectangle((272, 34, 276, FLOOR), fill=metal)
    d.rectangle((70, 34, 276, 44), fill=(246, 240, 244))                          # upper bunk board
    d.rectangle((70, 110, 276, 118), fill=(246, 240, 244))
    checks(d, (78, 98, 268, 110), BED_PINK, BED_PINK2)
    checks(d, (120, 84, 268, 108), BED_PINK, BED_PINK2, step=4)                    # blanket with Donya under it
    d.rounded_rectangle((150, 78, 210, 96), 8, fill=BED_PINK2)
    d.rectangle((80, 88, 112, 100), fill=(250, 214, 230))
    d.ellipse((92, 78, 108, 94), fill=(30, 24, 30))
    d.text((214, 58), "Zz", font=font, fill=(120, 80, 160))
    d.rectangle((282, 30, 296, FLOOR), fill=(150, 110, 120))
    d.rectangle((282, FLOOR - 2, 296, FLOOR), fill=(255, 220, 150))                # light under the door
    night = Image.new("RGB", (W, H), (30, 34, 90))
    img = Image.blend(img, night, 0.4)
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
    img, d = new((236, 236, 230), (180, 150, 120))
    planks(d, (160, 132, 104))
    # tall blue curtains along the back wall
    for x in range(0, W, 8):
        d.rectangle((x, 0, x + 7, 112), fill=(62, 110, 150))
        d.line((x + 2, 0, x + 2, 112), fill=(84, 136, 176))
        d.line((x + 6, 0, x + 6, 112), fill=(44, 84, 120))
    d.rectangle((0, 0, W, 4), fill=(200, 200, 200))
    d.rectangle((110, 10, 190, 40), fill=(44, 84, 66), outline=(150, 120, 90), width=2)   # small board
    d.text((124, 20), "БЧТ", font=font, fill=(240, 240, 230))
    for x in (8, 108, 208):                                                   # light wooden desks
        d.rectangle((x, 102, x + 80, 107), fill=(226, 204, 164))
        d.line((x, 107, x + 80, 107), fill=(180, 156, 120))
        d.rectangle((x + 6, 107, x + 9, FLOOR), fill=(170, 170, 176))
        d.rectangle((x + 71, 107, x + 74, FLOOR), fill=(170, 170, 176))
        d.rectangle((x + 24, 98, x + 40, 102), fill=(255, 255, 255))         # exam paper
        d.rounded_rectangle((x + 50, 108, x + 66, 116), 2, fill=(244, 240, 226))      # white chair seat
        d.rectangle((x + 52, 96, x + 64, 108), fill=(244, 240, 226), outline=(210, 204, 190))
        d.rectangle((x + 52, 116, x + 54, FLOOR), fill=(200, 196, 186))
        d.rectangle((x + 62, 116, x + 64, FLOOR), fill=(200, 196, 186))
    save(img, "classroom")


def foodcourt():
    img, d = new((244, 244, 246), (226, 226, 228))
    for x in range(0, W, 20):
        d.line((x, FLOOR, x - 14, H), fill=(206, 206, 210))
    d.rectangle((0, 0, W, 12), fill=(250, 250, 252))
    for x in range(20, W, 60):                                                 # ceiling vents and lights
        d.rectangle((x, 4, x + 18, 8), fill=(170, 174, 180))
        d.ellipse((x + 34, 5, x + 38, 9), fill=(255, 250, 210))
    d.rectangle((0, 40, W, 96), fill=(120, 190, 230))                          # glass wall to the outside
    for x in range(0, W, 30):
        d.line((x, 40, x, 96), fill=(60, 70, 90), width=2)
    for cx in (60, 150, 240):                                                  # white columns
        pass
    d.rectangle((96, 14, 112, FLOOR), fill=(250, 250, 250), outline=(214, 214, 220))
    d.rectangle((206, 14, 222, FLOOR), fill=(250, 250, 250), outline=(214, 214, 220))
    for cx in (40, 150, 262):                                                  # white round tables, blue chairs
        d.ellipse((cx - 22, 104, cx + 22, 112), fill=(252, 252, 252), outline=(200, 200, 206))
        d.rectangle((cx - 2, 112, cx + 2, FLOOR), fill=(190, 190, 196))
        for side in (-1, 1):
            sx = cx + side * 30
            d.rounded_rectangle((sx - 9, 96, sx + 9, 120), 4, fill=(40, 130, 220))
            d.rectangle((sx - 7, 120, sx - 5, FLOOR), fill=(220, 220, 226))
            d.rectangle((sx + 5, 120, sx + 7, FLOOR), fill=(220, 220, 226))
        d.rectangle((cx - 8, 98, cx - 4, 104), fill=(230, 60, 60))             # drinks
        d.rectangle((cx + 4, 99, cx + 8, 104), fill=(250, 200, 60))
    for px in (8, 180, 290):                                                   # plants
        d.polygon([(px, FLOOR), (px - 8, 112), (px, 120), (px + 8, 110), (px + 6, FLOOR)], fill=(60, 140, 80))
    save(img, "foodcourt")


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
    for draw in (dorm_room, dorm_day, dorm_bed, lounge, washroom, classroom, salon, foodcourt):
        draw()
