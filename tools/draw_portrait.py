"""Draws Donya's big face for the makeup mini game: 64 x 64 pixels, shown 6 times bigger.

Run from the project root:  python tools/draw_portrait.py
Writes src/main/resources/kg/ecla/album/sprites/donya_face.png.
Look (from the reference photo, drawn as original pixel art): shoulder-length
voluminous dark hair, round black glasses, pouting lips, cream tank top, thin necklace.
The skin uses exactly two colours; the game counts these pixels as "face".
"""
import os
from PIL import Image, ImageDraw

WALL = (247, 198, 212)
HAIR = (43, 29, 26)
HAIR_LIGHT = (74, 52, 44)
SKIN = (242, 201, 168)          # the game finds the face by these two colours
SKIN_SHADE = (227, 176, 143)
FRAME = (20, 20, 24)
EYE = (40, 28, 24)
WHITE = (255, 255, 255)
LIPS = (217, 102, 122)
LIPS_DARK = (184, 72, 96)
TOP = (244, 234, 210)
TOP_SHADE = (222, 208, 180)
GOLD = (212, 175, 55)
BROW = (60, 40, 32)

img = Image.new("RGB", (64, 64), WALL)
d = ImageDraw.Draw(img)

# hair behind the head: big, voluminous, down to the shoulders
d.ellipse((8, 3, 56, 46), fill=HAIR)
d.rectangle((9, 24, 55, 52), fill=HAIR)
d.ellipse((5, 34, 21, 56), fill=HAIR)
d.ellipse((43, 34, 59, 56), fill=HAIR)

# neck and shoulders
d.rectangle((27, 44, 37, 54), fill=SKIN)
d.rectangle((27, 44, 29, 50), fill=SKIN_SHADE)
d.ellipse((12, 50, 52, 72), fill=SKIN)
# tank top with straps
d.rectangle((16, 57, 48, 63), fill=TOP)
d.rectangle((19, 51, 21, 57), fill=TOP)
d.rectangle((43, 51, 45, 57), fill=TOP)
d.line((16, 60, 48, 60), fill=TOP_SHADE)
# thin necklace
for x in range(25, 40):
    y = 53 + (1 if 28 <= x <= 36 else 0)
    img.putpixel((x, y), GOLD)
img.putpixel((32, 55), GOLD)

# face
d.ellipse((18, 13, 46, 47), fill=SKIN)
d.rectangle((18, 26, 19, 36), fill=SKIN_SHADE)
d.rectangle((45, 26, 46, 36), fill=SKIN_SHADE)
# ears
d.rectangle((16, 28, 18, 33), fill=SKIN)
d.rectangle((46, 28, 48, 33), fill=SKIN)

# curtain bangs over the forehead
d.polygon([(17, 12), (32, 9), (47, 12), (47, 18), (40, 15), (33, 13), (31, 13), (24, 15), (17, 19)], fill=HAIR)
d.line((24, 12, 31, 10), fill=HAIR_LIGHT)
d.line((36, 11, 42, 13), fill=HAIR_LIGHT)
# hair falling at the sides of the face
d.rectangle((14, 20, 18, 46), fill=HAIR)
d.rectangle((46, 20, 50, 46), fill=HAIR)

# eyebrows (normal ones; the giant ones come later, in the mall)
d.line((21, 19, 28, 18), fill=BROW)
d.line((36, 18, 43, 19), fill=BROW)

# eyes behind round glasses
for cx in (25, 39):
    d.rectangle((cx - 2, 27, cx + 1, 29), fill=WHITE)
    d.rectangle((cx - 1, 27, cx, 29), fill=EYE)
    d.ellipse((cx - 6, 22, cx + 6, 34), outline=FRAME, width=1)
d.line((31, 27, 33, 27), fill=FRAME)
d.line((14, 27, 19, 27), fill=FRAME)
d.line((45, 27, 50, 27), fill=FRAME)

# nose
img.putpixel((32, 33), SKIN_SHADE)
img.putpixel((31, 34), SKIN_SHADE)
img.putpixel((33, 34), SKIN_SHADE)

# pouting lips
d.rectangle((29, 38, 35, 41), fill=LIPS)
d.rectangle((28, 39, 36, 40), fill=LIPS)
d.line((29, 39, 35, 39), fill=LIPS_DARK)
d.point((32, 38), fill=LIPS_DARK)

out = os.path.join("src", "main", "resources", "kg", "ecla", "album", "sprites", "donya_face.png")
img.save(out)
img.resize((384, 384), Image.NEAREST).save("/tmp/donya_face_big.png")
print("saved", out)
