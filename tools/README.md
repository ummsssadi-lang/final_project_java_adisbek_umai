# Tools

`pixelize_photo.py` turns a portrait photo into a pixel-art sprite
(cut out the person, crop, flatten colors, shrink, reduce the palette,
add an outline). The photos themselves are NOT stored in this repository.

```
pip install "rembg[cpu]" opencv-python-headless pillow
python pixelize_photo.py photo.jpg umi.png left top right bottom 128
```
