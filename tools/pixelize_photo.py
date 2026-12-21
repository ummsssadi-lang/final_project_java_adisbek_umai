"""Turns a portrait photo into a pixel-art sprite.

Steps: cut out the person (rembg), crop to head and shoulders, flatten the
colors (mean-shift filter), shrink to sprite size, reduce to a small palette
and add a dark 1-pixel outline.

usage: pixelize.py photo.jpg out.png left top right bottom [height]
"""
import sys

import cv2
import numpy as np
from PIL import Image, ImageEnhance
from rembg import new_session, remove

src, out = sys.argv[1], sys.argv[2]
box = tuple(int(v) for v in sys.argv[3:7])
height = int(sys.argv[7]) if len(sys.argv) > 7 else 128
colors = 24

photo = Image.open(src).convert("RGB")
cut = remove(photo, session=new_session("u2net_human_seg")).crop(box)   # RGBA

rgb = np.array(cut.convert("RGB"))
alpha = np.array(cut.split()[3])
# flatten skin, hair and cloth into painterly patches before shrinking
flat = cv2.pyrMeanShiftFiltering(rgb, sp=10, sr=22)
flat = cv2.bilateralFilter(flat, 9, 40, 9)

w = round(cut.width * height / cut.height)
small = cv2.resize(flat, (w, height), interpolation=cv2.INTER_AREA)
small_a = cv2.resize(alpha, (w, height), interpolation=cv2.INTER_AREA)

img = Image.fromarray(small)
img = ImageEnhance.Color(img).enhance(1.25)
img = ImageEnhance.Contrast(img).enhance(1.12)
img = img.quantize(colors=colors, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE).convert("RGB")

mask = small_a > 128
rgba = np.dstack([np.array(img), np.where(mask, 255, 0).astype(np.uint8)])

# 1-pixel dark outline around the figure
grown = mask.copy()
grown[1:, :] |= mask[:-1, :]    # neighbor above
grown[:-1, :] |= mask[1:, :]    # neighbor below
grown[:, 1:] |= mask[:, :-1]    # neighbor left
grown[:, :-1] |= mask[:, 1:]    # neighbor right
ring = grown & ~mask
rgba[ring] = (40, 22, 30, 255)
# no outline along the bottom edge (the figure is cut there)
rgba[-1][~mask[-1]] = (0, 0, 0, 0)

Image.fromarray(rgba, "RGBA").save(out)
print(out, rgba.shape)
