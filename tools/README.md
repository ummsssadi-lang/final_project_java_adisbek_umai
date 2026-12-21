# Tools

Our own pixel art is drawn by code, so it can be changed and redrawn any time.

`draw_chibi_sprites.py` draws the full-body walking sprites of Umi and Donya
(5 frames: stand + 4-step walk). `draw_street.py` draws the night street with
the lyceum, the dorm and the mall. Both need only Pillow.

```
python draw_chibi_sprites.py ../src/main/resources/kg/ecla/album/sprites
python draw_street.py PressStart2P-Regular.ttf ../src/main/resources/kg/ecla/album/sprites
```
