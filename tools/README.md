# Tools

`pixelize_photo.py` turns a portrait photo into a pixel-art sprite
(cut out the person, crop, flatten colors, shrink, reduce the palette,
add an outline). The photos themselves are NOT stored in this repository.

```
pip install "rembg[cpu]" opencv-python-headless pillow
python pixelize_photo.py photo.jpg umi.png left top right bottom 128
```

`draw_chibi_sprites.py` draws the full-body walking sprites of Umi and Donya
(5 frames: stand + 4-step walk). `draw_street.py` draws the night street with
the lyceum, the dorm and the mall. Both need only Pillow.

```
python draw_chibi_sprites.py ../src/main/resources/kg/ecla/album/sprites
python draw_street.py PressStart2P-Regular.ttf ../src/main/resources/kg/ecla/album/sprites
```
