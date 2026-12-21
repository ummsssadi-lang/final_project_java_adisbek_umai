"""Makes the short 8-bit style sound effects of the game (all synthesized, no samples).

Run from the project root:  python tools/make_sounds.py
Writes WAV files to src/main/resources/kg/ecla/album/sounds/.
"""
import math
import os
import random
import struct
import wave

RATE = 22050
OUT = os.path.join("src", "main", "resources", "kg", "ecla", "album", "sounds")


def square(freq, secs, vol=0.25, decay=True):
    n = int(RATE * secs)
    out = []
    for i in range(n):
        v = vol if math.sin(2 * math.pi * freq * i / RATE) >= 0 else -vol
        if decay:
            v *= 1 - i / n
        out.append(v)
    return out


def noise(secs, vol=0.3):
    n = int(RATE * secs)
    return [random.uniform(-vol, vol) * (1 - i / n) for i in range(n)]


def save(name, samples):
    os.makedirs(OUT, exist_ok=True)
    with wave.open(os.path.join(OUT, name + ".wav"), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 32000)) for s in samples))


random.seed(7)
save("blip", square(880, 0.035, 0.15))                                     # one letter of dialog
save("step", noise(0.06, 0.25))                                            # footstep in the corridor
save("alarm", square(660, 0.12) + square(990, 0.12) + square(660, 0.12))   # Abla on the radar
save("error", square(196, 0.18) + square(147, 0.25))                       # mistake / reprimand
save("win", square(523, 0.1) + square(659, 0.1) + square(784, 0.1) + square(1047, 0.3))
save("ok", square(784, 0.06) + square(1047, 0.1))                          # right answer
save("laugh", sum((square(400 + 60 * k, 0.09) + [0.0] * 600 for k in (0, 1, 0, 2, 1, 3)), []))
save("brush", noise(0.05, 0.12))                                           # makeup brush
print("sounds written to", OUT)
