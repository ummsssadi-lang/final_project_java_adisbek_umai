"""Draws the app icon: a pink pixel photo album with a heart (32 x 32, scaled up without blur).

Run from the project root:  python tools/draw_icon.py
Writes src/main/resources/app.ico (installer, all Windows sizes) and
src/main/resources/kg/ecla/album/app-icon.png (window icon).
"""
import os
from PIL import Image, ImageDraw

INK = (27, 29, 58, 255)
PINK = (239, 71, 111, 255)
PINK_DARK = (190, 40, 80, 255)
CREAM = (244, 241, 222, 255)
YELLOW = (255, 209, 102, 255)
RED = (220, 30, 60, 255)

img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
d.rectangle((3, 4, 28, 28), fill=INK)              # outline of the album
d.rectangle((4, 5, 27, 27), fill=PINK)             # cover
d.rectangle((4, 5, 6, 27), fill=PINK_DARK)         # spine
d.rectangle((9, 8, 24, 24), fill=CREAM)            # photo on the cover
d.rectangle((9, 8, 24, 9), fill=YELLOW)
# pixel heart in the photo
heart = ["..##.##..", ".#######.", ".#######.", "..#####..", "...###...", "....#...."]
for y, row in enumerate(heart):
    for x, ch in enumerate(row):
        if ch == "#":
            img.putpixel((12 + x, 12 + y), RED)
# two tiny stars
for (x, y) in ((25, 2), (2, 29)):
    d.point((x, y), fill=YELLOW)
    d.point((x - 1, y), fill=YELLOW)
    d.point((x + 1, y), fill=YELLOW)
    d.point((x, y - 1), fill=YELLOW)
    d.point((x, y + 1), fill=YELLOW)

big = img.resize((256, 256), Image.NEAREST)
big.save(os.path.join("src", "main", "resources", "app.ico"),
         sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)])
img.resize((128, 128), Image.NEAREST).save(os.path.join("src", "main", "resources", "kg", "ecla", "album", "app-icon.png"))
big.save("/tmp/icon_preview.png")
print("icon written")
